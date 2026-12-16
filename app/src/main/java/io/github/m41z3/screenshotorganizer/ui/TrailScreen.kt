// SPDX-FileCopyrightText: 2026 m41z3
// SPDX-License-Identifier: GPL-3.0-or-later

package io.github.m41z3.screenshotorganizer.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RangeSlider
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberRangeSliderState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.inset
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.m41z3.screenshotorganizer.R
import io.github.m41z3.screenshotorganizer.data.Screenshot
import io.github.m41z3.screenshotorganizer.data.TimeAxis
import io.github.m41z3.screenshotorganizer.data.folderName
import io.github.m41z3.screenshotorganizer.data.similarTo
import io.github.m41z3.screenshotorganizer.data.sorted
import kotlin.math.roundToInt

/**
 * Alle besuchten Bilder untereinander. Jede Zeile trägt den Barplot ihrer App, und der rote Faden verbindet
 * die Zeitpunkte über alle Zeilen hinweg. Verschoben wird, was sichtbar und ausgewählt ist.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TrailScreen(
    shots: List<Screenshot>,
    all: List<Screenshot>,
    moving: Boolean,
    selection: Selection,
    missing: List<Screenshot>,
    onAdd: (List<Screenshot>) -> Unit,
    onVisit: (Screenshot) -> Unit,
    onMove: (List<Screenshot>) -> Unit,
    onBack: () -> Unit,
) {
    val apps = remember(shots) { shots.mapNotNull { it.app }.distinctBy { it.lowercase() } }
    // Eine gemeinsame Achse für alle Zeilen, sonst ergäbe der Faden keinen Sinn.
    val similar = remember(apps, all) { apps.associateWith { app -> similarTo(shots.first { it.app == app }, all) } }
    val axis = remember(similar, shots) { TimeAxis.of(similar.values.flatten() + shots) }
    val counts = remember(similar, axis) { similar.map { (app, list) -> app.lowercase() to axis.counts(list) }.toMap() }

    var app by rememberSaveable { mutableStateOf<String?>(null) }
    var from by rememberSaveable(axis.size) { mutableFloatStateOf(0f) }
    var to by rememberSaveable(axis.size) { mutableFloatStateOf(axis.size.toFloat()) }
    val shown = shots.filter {
        (app == null || it.app.equals(app, ignoreCase = true)) &&
            axis.index(it.takenAt.toLocalDate()) in from.roundToInt() until to.roundToInt()
    }
    val selected = shown.filter { it in selection }

    Scaffold(
        topBar = {
            TopAppBar(
                navigationIcon = { BackButton(onBack) },
                title = { Text(stringResource(R.string.trail), Modifier.semantics { heading() }) },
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
        LazyColumn(Modifier.padding(padding), contentPadding = PaddingValues(bottom = 24.dp)) {
            item(key = "filter") {
                Column(Modifier.padding(horizontal = 16.dp)) {
                    if (axis.size > 1) {
                        Text(
                            stringResource(R.string.trail_range),
                            color = MaterialTheme.colorScheme.primary,
                            style = MaterialTheme.typography.titleSmall,
                        )
                        TimeDirection {
                            PeriodFilter(axis, axis.counts(shots), from, to) { start, end ->
                                from = start
                                to = end
                            }
                        }
                    }
                    if (apps.size > 1) AppFilter(apps, app) { app = it }
                    if (missing.isNotEmpty()) {
                        TextButton(onClick = { onAdd(missing.asReversed()) }) {
                            Icon(painterResource(R.drawable.ic_add), null, Modifier.padding(end = 8.dp))
                            Text(stringResource(R.string.trail_add, missing.first().app.orEmpty(), missing.size))
                        }
                    }
                    if (shown.isEmpty()) {
                        Text(stringResource(R.string.trail_empty), Modifier.padding(8.dp))
                    } else {
                        SelectionBar(selected.size, shown.size) { selection.set(shown, it) }
                    }
                }
            }
            itemsIndexed(shown, key = { _, shot -> shot.id }) { index, shot ->
                fun position(i: Int) = shown.getOrNull(i)?.let { axis.position(it.takenAt) / axis.size }
                TrailRow(
                    shot = shot,
                    number = index + 1,
                    counts = shot.app?.let { counts[it.lowercase()] } ?: axis.counts(listOf(shot)),
                    bar = axis.index(shot.takenAt.toLocalDate()),
                    previous = position(index - 1),
                    position = position(index) ?: 0f,
                    next = position(index + 1),
                    selected = shot in selection,
                    onToggle = { selection.toggle(shot) },
                    onVisit = { onVisit(shot) },
                )
            }
        }
    }
}

/** Barplot der besuchten Bilder, darunter der Regler für Anfang und Ende. Er rastet auf ganzen Balken ein. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PeriodFilter(axis: TimeAxis, counts: IntArray, from: Float, to: Float, onChange: (Float, Float) -> Unit) {
    val first = from.roundToInt()
    val last = (to.roundToInt() - 1).coerceAtLeast(first)
    val label = stringResource(R.string.trail_range)
    val color = MaterialTheme.colorScheme.primary
    Column {
        Canvas(Modifier.fillMaxWidth().height(48.dp)) {
            bars(counts, size.height) { if (it in first..last) color else color.copy(alpha = 0.25f) }
        }
        key(axis.size) {
            val state = rememberRangeSliderState(from, to, trackRange = 0f..axis.size.toFloat())
            state.endValue = to
            state.startValue = from
            RangeSlider(
                state,
                { range ->
                    val start = range.start.roundToInt()
                    val end = range.endInclusive.roundToInt()
                    if (end > start) onChange(start.toFloat(), end.toFloat())
                },
                modifier = Modifier.semantics { contentDescription = label },
            )
        }
        TimeLabels(axis, first, last)
    }
}

@Composable
private fun AppFilter(apps: List<String>, selected: String?, onSelect: (String?) -> Unit) {
    Row(
        Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        FilterChip(selected == null, { onSelect(null) }, { Text(stringResource(R.string.trail_all_apps)) })
        for (app in apps) FilterChip(selected == app, { onSelect(app) }, { Text(app) })
    }
}

/** Positionen sind Anteile der Breite zwischen 0 und 1. */
@Composable
private fun TrailRow(
    shot: Screenshot,
    number: Int,
    counts: IntArray,
    bar: Int,
    previous: Float?,
    position: Float,
    next: Float?,
    selected: Boolean,
    onToggle: () -> Unit,
    onVisit: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    // Alle Zeilen sind gleich hoch, damit der Faden an den Rändern nahtlos weiterläuft.
    // Bei großer Schrift bekommt das Datum eine zweite Zeile.
    val height = with(LocalDensity.current) {
        val dateLines = if (fontScale > 1.3f) 2 else 1
        maxOf(96.dp, 20.sp.toDp() * dateLines + 16.sp.toDp() * 2 + 20.dp)
    }
    val label = stringResource(R.string.select_image, number)
    Row(Modifier.fillMaxWidth().height(height).padding(start = 8.dp), verticalAlignment = Alignment.CenterVertically) {
        Canvas(Modifier.weight(1.1f).fillMaxHeight().clipToBounds()) {
            // Platz am Rand, damit die Knoten dort nicht abgeschnitten werden.
            inset(horizontal = 12.dp.toPx()) {
                bars(counts, size.height * 0.6f) { colors.primary.copy(alpha = if (it == bar) 0.8f else 0.28f) }
                thread(previous, position, next)
                node(position, selected, colors.background)
            }
        }
        Row(
            Modifier.weight(1.5f).fillMaxHeight()
                .clickable(onClickLabel = stringResource(R.string.trail_visit), onClick = onVisit)
                .padding(start = 12.dp).alpha(if (selected) 1f else 0.55f)
                .semantics(mergeDescendants = true) { },
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Thumbnail(shot.id, null, Modifier.width(44.dp).height(78.dp).clip(MaterialTheme.shapes.small))
            Column(Modifier.padding(start = 12.dp)) {
                Text(dateText(shot.takenAt.toLocalDate(), weekday = false), style = MaterialTheme.typography.titleSmall)
                TrailDetail(listOfNotNull(timeText(shot.takenAt), shot.app?.let { isolated(it) }).joinToString(" · "), colors.onSurfaceVariant)
                if (shot.sorted) TrailDetail(stringResource(R.string.trail_folder, folderName(shot.folder)), colors.primary)
            }
        }
        Checkbox(selected, { onToggle() }, Modifier.semantics { contentDescription = label })
    }
}

@Composable
private fun TrailDetail(text: String, color: Color) {
    Text(text, color = color, maxLines = 1, overflow = TextOverflow.Ellipsis, style = MaterialTheme.typography.bodySmall)
}

/** Der Faden läuft von Zeilenmitte zu Zeilenmitte. Jede Zeile zeichnet die Hälfte, die in ihr liegt. */
private fun DrawScope.thread(previous: Float?, position: Float, next: Float?) {
    val middle = size.height / 2
    val x = position * size.width
    val path = Path()
    if (previous != null) {
        val start = previous * size.width
        path.moveTo(start, -middle)
        path.cubicTo(start, 0f, x, 0f, x, middle)
    }
    if (next != null) {
        val end = next * size.width
        path.moveTo(x, middle)
        path.cubicTo(x, size.height, end, size.height, end, size.height + middle)
    }
    drawPath(path, ThreadColor.copy(alpha = 0.22f), style = Stroke(9.dp.toPx(), cap = StrokeCap.Round))
    drawPath(path, ThreadColor, style = Stroke(2.5.dp.toPx(), cap = StrokeCap.Round))
}

/** Gefüllt heißt ausgewählt, ein leerer Ring heißt besucht, aber abgewählt. */
private fun DrawScope.node(position: Float, selected: Boolean, background: Color) {
    val center = Offset(position * size.width, size.height / 2)
    drawCircle(ThreadColor.copy(alpha = 0.3f), 11.dp.toPx(), center)
    drawCircle(ThreadColor, 7.dp.toPx(), center)
    if (!selected) drawCircle(background, 4.5.dp.toPx(), center)
}
