// SPDX-FileCopyrightText: 2026 m41z3
// SPDX-License-Identifier: GPL-3.0-or-later

package io.github.m41z3.screenshotorganizer.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import io.github.m41z3.screenshotorganizer.R
import io.github.m41z3.screenshotorganizer.data.PreviewSize
import io.github.m41z3.screenshotorganizer.data.Screenshot
import io.github.m41z3.screenshotorganizer.data.Session

/** Alle Bilder einer Sitzung. Ein Tipp auf ein Bild beginnt dort eine Zeitreise. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SessionScreen(
    session: Session,
    previewSize: PreviewSize,
    moving: Boolean,
    selection: Selection,
    onBack: () -> Unit,
    onOpen: (Screenshot) -> Unit,
    onMove: (List<Screenshot>) -> Unit,
) {
    val selected = session.screenshots.filter { it in selection }

    Scaffold(
        topBar = {
            TopAppBar(
                navigationIcon = { BackButton(onBack) },
                title = {
                    Text(
                        "${dayText(session.start.toLocalDate())}, ${timeText(session)}",
                        Modifier.semantics { heading() },
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        style = MaterialTheme.typography.titleMedium,
                    )
                },
            )
        },
        bottomBar = {
            Surface(tonalElevation = 3.dp) {
                Button(
                    onClick = { onMove(selected) },
                    enabled = selected.isNotEmpty() && !moving,
                    modifier = Modifier.fillMaxWidth().navigationBarsPadding().padding(16.dp),
                ) { Text(pluralStringResource(R.plurals.move_count, selected.size, selected.size)) }
            }
        },
    ) { padding ->
        LazyVerticalGrid(
            columns = GridCells.Adaptive(previewSize.gridWidth.dp),
            modifier = Modifier.padding(padding),
            contentPadding = PaddingValues(8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            item(key = "selection", span = { GridItemSpan(maxLineSpan) }) {
                SelectionBar(selected.size, session.screenshots.size) { all ->
                    selection.set(session.screenshots, all)
                }
            }
            itemsIndexed(session.screenshots, key = { _, shot -> shot.id }) { index, shot ->
                SelectableImage(
                    id = shot.id,
                    number = index + 1,
                    description = description(shot, index + 1, session.screenshots.size),
                    selected = shot in selection,
                    onToggle = { selection.toggle(shot) },
                    onOpen = { onOpen(shot) },
                )
            }
        }
    }
}

/** Anzahl und „alle oder keine“. Bei großer Schrift rutscht die Schaltfläche in die nächste Zeile. */
@Composable
internal fun SelectionBar(selected: Int, total: Int, onSelectAll: (Boolean) -> Unit) {
    val all = selected == total
    FlowRow(
        Modifier.fillMaxWidth().padding(start = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        itemVerticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            stringResource(R.string.selected_of, selected, total),
            Modifier.semantics { liveRegion = LiveRegionMode.Polite },
        )
        TextButton(onClick = { onSelectAll(!all) }) {
            Text(stringResource(if (all) R.string.select_none else R.string.select_all))
        }
    }
}

/** Zum Beispiel „Bild 3 von 7, 20:08, Chrome“. */
@Composable
internal fun description(shot: Screenshot, number: Int, total: Int): String {
    val details = listOfNotNull(timeText(shot.takenAt), shot.app).joinToString()
    return stringResource(R.string.image_description, number, total, details)
}

/** Tippen öffnet das Bild, das Häkchen in der Ecke wählt es aus oder ab. */
@Composable
private fun SelectableImage(
    id: Long,
    number: Int,
    description: String,
    selected: Boolean,
    onToggle: () -> Unit,
    onOpen: () -> Unit,
) {
    val label = stringResource(R.string.select_image, number)
    val colors = MaterialTheme.colorScheme
    Box(Modifier.aspectRatio(SCREEN_RATIO).clip(MaterialTheme.shapes.small)) {
        Thumbnail(
            id, description,
            Modifier.fillMaxSize().alpha(if (selected) 1f else 0.4f)
                .clickable(onClickLabel = stringResource(R.string.open_image), onClick = onOpen),
        )
        Box(
            Modifier.align(Alignment.TopEnd).size(48.dp)
                .toggleable(selected, role = Role.Checkbox, onValueChange = { onToggle() })
                .semantics { contentDescription = label },
            contentAlignment = Alignment.Center,
        ) {
            Box(
                Modifier.size(28.dp)
                    .background(if (selected) colors.primary else colors.surface.copy(alpha = 0.7f), CircleShape)
                    .border(2.dp, if (selected) colors.onPrimary else colors.outline, CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                if (selected) {
                    Icon(painterResource(R.drawable.ic_check), null, Modifier.size(18.dp), colors.onPrimary)
                }
            }
        }
    }
}
