// SPDX-FileCopyrightText: 2026 m41z3
// SPDX-License-Identifier: GPL-3.0-or-later

package io.github.m41z3.screenshotorganizer.ui

import android.content.Intent
import android.os.Build
import android.provider.MediaStore
import android.provider.Settings as SystemSettings
import androidx.annotation.RequiresApi
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberSliderState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.LifecycleResumeEffect
import io.github.m41z3.screenshotorganizer.R
import io.github.m41z3.screenshotorganizer.UiState
import io.github.m41z3.screenshotorganizer.data.PreviewSize
import io.github.m41z3.screenshotorganizer.data.SESSION_GAPS
import io.github.m41z3.screenshotorganizer.data.Session
import io.github.m41z3.screenshotorganizer.data.Settings
import kotlin.math.roundToInt

/** Platz für die Meldung am unteren Rand, damit sie keine Schaltfläche verdeckt. */
private val BottomSpace = 88.dp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SessionsScreen(
    state: UiState,
    listState: LazyListState,
    settings: Settings,
    onGapChange: (Int) -> Unit,
    onSettings: () -> Unit,
    onOpen: (Session) -> Unit,
    onMove: (Session) -> Unit,
    onRetry: () -> Unit,
    onDismissHint: () -> Unit,
    onSearch: (() -> Unit)? = null,
) {
    val showHint = state.showManageMediaHint && !canManageMedia()
    val scroll = TopAppBarDefaults.pinnedScrollBehavior()
    Scaffold(
        modifier = Modifier.nestedScroll(scroll.nestedScrollConnection),
        topBar = {
            TopAppBar(
                title = {
                    Text(stringResource(R.string.sessions_title), Modifier.semantics { heading() }, maxLines = 1)
                },
                actions = {
                    IconButton(onSettings) {
                        Icon(painterResource(R.drawable.ic_settings), stringResource(R.string.settings))
                    }
                },
                scrollBehavior = scroll,
            )
        },
        floatingActionButton = { if (onSearch != null && !state.loading) SearchBubble(onSearch) },
    ) { padding ->
        when {
            state.loading -> Centered(padding) { LoadingIndicator() }
            state.failed -> Centered(padding) {
                Text(stringResource(R.string.load_failed), textAlign = TextAlign.Center)
                Button(onClick = onRetry) { Text(stringResource(R.string.retry)) }
            }
            state.sessions.isEmpty() -> Centered(padding) {
                Text(stringResource(R.string.empty_title), Modifier.semantics { heading() }, style = MaterialTheme.typography.headlineSmall)
                Text(stringResource(R.string.empty_text), textAlign = TextAlign.Center)
            }
            else -> LazyColumn(
                state = listState,
                contentPadding = PaddingValues(
                    start = 16.dp, end = 16.dp, top = padding.calculateTopPadding() + 8.dp,
                    bottom = padding.calculateBottomPadding() + BottomSpace,
                ),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                item(key = "summary") {
                    Text(
                        summary(state.sessions), Modifier.padding(horizontal = 4.dp),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                item(key = "gap") { GapSlider(settings.sessionGapMinutes, onGapChange) }
                if (showHint && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                    item(key = "hint") { ManageMediaHint(onDismissHint) }
                }
                items(state.sessions, key = { it.id }) { session ->
                    SessionCard(
                        session, settings.previewSize, state.moving, { onOpen(session) }, { onMove(session) },
                        Modifier.animateItem(),
                    )
                }
            }
        }
    }
}

@Composable
private fun summary(sessions: List<Session>): String {
    val images = imageCount(sessions.sumOf { it.screenshots.size })
    return stringResource(
        R.string.count_summary, images,
        pluralStringResource(R.plurals.session_count, sessions.size, sessions.size),
    )
}

/** Regler für die Pause zwischen zwei Sitzungen, mit festen Stufen. */
@Composable
private fun GapSlider(minutes: Int, onChange: (Int) -> Unit) {
    val label = stringResource(R.string.session_gap)
    val value = durationText(minutes)
    val state = rememberSliderState(
        steps = SESSION_GAPS.size - 2,
        trackRange = 0f..SESSION_GAPS.lastIndex.toFloat(),
    )
    state.value = SESSION_GAPS.indexOf(minutes).toFloat()
    Column(Modifier.fillMaxWidth().padding(horizontal = 4.dp)) {
        // Screenreader lesen Bezeichnung und Wert am Regler selbst.
        FlowRow(
            Modifier.fillMaxWidth().clearAndSetSemantics { },
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(label)
            Text(value, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Medium)
        }
        Slider(
            state,
            { position ->
                val gap = SESSION_GAPS[position.roundToInt()]
                if (gap != minutes) onChange(gap)
            },
            modifier = Modifier.semantics {
                contentDescription = label
                stateDescription = value
            },
        )
    }
}

@Composable
private fun SessionCard(
    session: Session,
    previewSize: PreviewSize,
    moving: Boolean,
    onOpen: () -> Unit,
    onMove: () -> Unit,
    modifier: Modifier,
) {
    val title = "${dayText(session.start.toLocalDate())}, ${timeText(session)}"
    val openLabel = stringResource(R.string.open_session)
    val moveLabel = stringResource(R.string.move_session, title)
    Card(
        onClick = onOpen,
        modifier = modifier.fillMaxWidth().semantics { onClick(openLabel) { onOpen(); true } },
    ) {
        Column(Modifier.padding(start = 16.dp, end = 16.dp, top = 12.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium)
            Text(
                detailText(session),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        // Für Screenreader ist die Karte ein einziges Element, die Bilder beschreibt erst die Sitzung selbst.
        LazyRow(
            modifier = Modifier.clearAndSetSemantics { },
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            items(session.screenshots, key = { it.id }) {
                Thumbnail(
                    it.id, null,
                    Modifier.height(previewSize.listHeight.dp).aspectRatio(SCREEN_RATIO)
                        .clip(MaterialTheme.shapes.small).clickable(onClick = onOpen),
                )
            }
        }
        FilledTonalButton(
            onClick = onMove,
            enabled = !moving,
            modifier = Modifier.align(Alignment.End).padding(end = 16.dp, bottom = 12.dp)
                .semantics { contentDescription = moveLabel },
        ) { Text(stringResource(R.string.move)) }
    }
}

/** Ob Verschieben ohne Rückfrage erlaubt ist, auch nach einer Änderung in den Einstellungen. */
@Composable
internal fun canManageMedia(): Boolean {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) return false
    val context = LocalContext.current
    var allowed by remember { mutableStateOf(MediaStore.canManageMedia(context)) }
    LifecycleResumeEffect(context) {
        allowed = MediaStore.canManageMedia(context)
        onPauseOrDispose { }
    }
    return allowed
}

@RequiresApi(Build.VERSION_CODES.S)
@Composable
private fun ManageMediaHint(onDismiss: () -> Unit) {
    val context = LocalContext.current
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(stringResource(R.string.manage_title), style = MaterialTheme.typography.titleMedium)
            Text(stringResource(R.string.manage_text), style = MaterialTheme.typography.bodyMedium)
            Row(Modifier.align(Alignment.End)) {
                TextButton(onClick = onDismiss) { Text(stringResource(R.string.manage_dismiss)) }
                TextButton(onClick = {
                    context.startActivity(Intent(SystemSettings.ACTION_REQUEST_MANAGE_MEDIA, packageUri(context)))
                }) { Text(stringResource(R.string.manage_allow)) }
            }
        }
    }
}

@Composable
private fun Centered(padding: PaddingValues, content: @Composable () -> Unit) {
    Box(Modifier.fillMaxSize().padding(padding).padding(24.dp), contentAlignment = Alignment.Center) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) { content() }
    }
}
