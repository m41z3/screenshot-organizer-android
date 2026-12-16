// SPDX-FileCopyrightText: 2026 m41z3
// SPDX-License-Identifier: GPL-3.0-or-later

package io.github.m41z3.screenshotorganizer.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.github.m41z3.screenshotorganizer.R
import io.github.m41z3.screenshotorganizer.data.PreviewSize
import io.github.m41z3.screenshotorganizer.data.Screenshot
import io.github.m41z3.screenshotorganizer.ocr.TextRecognition
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext

/** Runde Schaltfläche mit Lupe. Nimmt wenig Platz weg und ist mit dem Daumen schnell erreichbar. */
@Composable
fun SearchBubble(onClick: () -> Unit) {
    FloatingActionButton(onClick = onClick, shape = CircleShape) {
        Icon(painterResource(R.drawable.ic_search), stringResource(R.string.search))
    }
}

/** Sucht Text in allen Screenshots, auch in schon einsortierten. Ein Tipp öffnet das Bild groß. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SearchScreen(
    query: String,
    onQueryChange: (String) -> Unit,
    all: List<Screenshot>,
    recognition: TextRecognition,
    previewSize: PreviewSize,
    onOpen: (Screenshot) -> Unit,
    onBack: () -> Unit,
) {
    val texts by recognition.index.texts.collectAsStateWithLifecycle()
    val read = remember(texts, all) { all.count { it.id in texts } }
    val results by produceState<List<Screenshot>?>(null, query, texts, all) {
        // Beim Tippen erst suchen, wenn kurz nichts mehr kommt.
        if (value != null) delay(150)
        value = withContext(Dispatchers.Default) { recognition.search(query, all) }
    }
    val focus = remember { FocusRequester() }
    LaunchedEffect(Unit) { if (query.isEmpty()) focus.requestFocus() }

    Scaffold(
        topBar = {
            TopAppBar(
                navigationIcon = { BackButton(onBack) },
                title = {
                    TextField(
                        value = query,
                        onValueChange = onQueryChange,
                        modifier = Modifier.fillMaxWidth().focusRequester(focus),
                        placeholder = { Text(stringResource(R.string.search_hint)) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                        trailingIcon = if (query.isEmpty()) null else {
                            {
                                IconButton({ onQueryChange("") }) {
                                    Icon(painterResource(R.drawable.ic_close), stringResource(R.string.search_clear))
                                }
                            }
                        },
                        colors = TextFieldDefaults.colors(
                            focusedContainerColor = Color.Transparent,
                            unfocusedContainerColor = Color.Transparent,
                        ),
                    )
                },
            )
        },
    ) { padding ->
        LazyVerticalGrid(
            columns = GridCells.Adaptive(previewSize.gridWidth.dp),
            modifier = Modifier.padding(padding),
            contentPadding = PaddingValues(start = 8.dp, end = 8.dp, top = 8.dp, bottom = 88.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            if (read < all.size) {
                item(key = "progress", span = { GridItemSpan(maxLineSpan) }) { Progress(read, all.size) }
            }
            item(key = "status", span = { GridItemSpan(maxLineSpan) }) {
                val found = results
                val text = when {
                    query.isBlank() -> stringResource(R.string.search_start)
                    found == null -> ""
                    found.isEmpty() -> stringResource(R.string.search_none)
                    else -> pluralStringResource(R.plurals.search_results, found.size, found.size)
                }
                Text(
                    text,
                    Modifier.padding(horizontal = 8.dp, vertical = 4.dp).semantics { liveRegion = LiveRegionMode.Polite },
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            if (query.isNotBlank()) {
                items(results.orEmpty(), key = { it.id }) { shot ->
                    Result(shot, onOpen = { onOpen(shot) })
                }
            }
        }
    }
}

@Composable
private fun Progress(read: Int, total: Int) {
    Column(Modifier.padding(horizontal = 8.dp, vertical = 4.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            stringResource(R.string.search_progress, numberText(read), numberText(total)),
            style = MaterialTheme.typography.bodyMedium,
        )
        LinearProgressIndicator(
            progress = { if (total == 0) 0f else read.toFloat() / total },
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

@Composable
private fun Result(shot: Screenshot, onOpen: () -> Unit) {
    val details = listOfNotNull(dayText(shot.takenAt.toLocalDate()), timeText(shot.takenAt), shot.app).joinToString()
    Column {
        Thumbnail(
            shot.id, details,
            Modifier.fillMaxWidth().aspectRatio(SCREEN_RATIO).clip(MaterialTheme.shapes.small)
                .clickable(onClickLabel = stringResource(R.string.open_image), onClick = onOpen),
        )
        Text(
            dayText(shot.takenAt.toLocalDate()),
            Modifier.padding(top = 4.dp, start = 2.dp),
            maxLines = 1,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}
