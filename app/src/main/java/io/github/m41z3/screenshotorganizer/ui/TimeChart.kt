// SPDX-FileCopyrightText: 2026 m41z3
// SPDX-License-Identifier: GPL-3.0-or-later

package io.github.m41z3.screenshotorganizer.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import io.github.m41z3.screenshotorganizer.data.TimeAxis

/** Die Zeit läuft in jeder Sprache von links nach rechts, auch Regler und Beschriftung der Achse. */
@Composable
internal fun TimeDirection(content: @Composable () -> Unit) =
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr, content)

/** Barplot: wie viele ähnliche Bilder in welchem Zeitraum entstanden. [marker] ist die Position auf der Achse. */
@Composable
internal fun TimeChart(counts: IntArray, marker: () -> Float, modifier: Modifier = Modifier) {
    val color = MaterialTheme.colorScheme.primary
    Canvas(modifier) {
        val position = marker()
        val current = position.toInt().coerceIn(counts.indices)
        bars(counts, size.height) { if (it == current) color else color.copy(alpha = 0.45f) }
        val x = position / counts.size * size.width
        line(Offset(x, 4.dp.toPx()), Offset(x, size.height))
        drawCircle(ThreadColor, 4.dp.toPx(), Offset(x, 4.dp.toPx()))
    }
}

/** Zeichnet die Balken am unteren Rand. Leere Zeiträume bleiben als Punkte sichtbar. */
internal fun DrawScope.bars(counts: IntArray, maxHeight: Float, color: (Int) -> Color) {
    val most = counts.max().coerceAtLeast(1)
    val slot = size.width / counts.size
    val width = (slot * TimeAxis.BAR_SHARE).coerceAtLeast(1f)
    for ((i, count) in counts.withIndex()) {
        val center = (i + 0.5f) * slot
        if (count == 0) {
            drawCircle(color(i).copy(alpha = 0.25f), 1.dp.toPx(), Offset(center, size.height - 1.dp.toPx()))
            continue
        }
        val height = (maxHeight * count / most).coerceAtLeast(4.dp.toPx())
        val radius = CornerRadius(minOf(width / 2, 4.dp.toPx()))
        drawRoundRect(color(i), Offset(center - width / 2, size.height - height), Size(width, height), radius)
    }
}

/** Leuchtende Linie in der Farbe des roten Fadens. */
private fun DrawScope.line(from: Offset, to: Offset) {
    drawLine(ThreadColor.copy(alpha = 0.25f), from, to, 8.dp.toPx(), StrokeCap.Round)
    drawLine(ThreadColor, from, to, 2.dp.toPx(), StrokeCap.Round)
}

/** Anfang und Ende unter dem Barplot. Der Screenreader liest sie schon in der Beschreibung. */
@Composable
internal fun TimeLabels(axis: TimeAxis, first: Int = 0, last: Int = axis.size - 1, modifier: Modifier = Modifier) {
    val color = MaterialTheme.colorScheme.onSurfaceVariant
    val style = MaterialTheme.typography.labelSmall
    Row(
        modifier.fillMaxWidth().clearAndSetSemantics { },
        horizontalArrangement = if (first == last) Arrangement.Center else Arrangement.SpaceBetween,
    ) {
        Text(barText(axis.barStart(first), axis.unit), color = color, style = style)
        if (first != last) Text(barText(axis.barStart(last), axis.unit), color = color, style = style)
    }
}
