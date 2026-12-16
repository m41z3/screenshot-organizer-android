// SPDX-FileCopyrightText: 2026 m41z3
// SPDX-License-Identifier: GPL-3.0-or-later

package io.github.m41z3.screenshotorganizer.data

import java.time.DayOfWeek
import java.time.Duration
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.temporal.ChronoUnit
import java.time.temporal.TemporalAdjusters

/** Liegt schon in einem anderen Ordner als „Screenshots“. */
val Screenshot.sorted: Boolean get() = !isScreenshotFolder(folder)

/**
 * Ähnlich sind vorerst alle Screenshots derselben App, die Reihenfolge von [all] bleibt erhalten.
 * Ohne App im Dateinamen fehlt der Vergleich, dann ist ein Bild nur sich selbst ähnlich.
 */
fun similarTo(shot: Screenshot, all: List<Screenshot>): List<Screenshot> =
    if (shot.app == null) listOf(shot) else all.filter { it.app.equals(shot.app, ignoreCase = true) }

/** Ordner, in denen schon Screenshots derselben Apps liegen, die häufigsten zuerst. */
fun similarFolders(shots: List<Screenshot>, all: List<Screenshot>, folders: List<Folder>): List<Folder> {
    val apps = shots.mapNotNull { it.app?.lowercase() }.toSet()
    val origins = shots.map { it.folder }.toSet()
    val counts = all.filter { it.sorted && it.folder !in origins && it.app?.lowercase() in apps }
        .groupingBy { it.folder }.eachCount()
    return folders.filter { it.path in counts }.sortedByDescending { counts[it.path] }.take(MAX_SIMILAR_FOLDERS)
}

private const val MAX_SIMILAR_FOLDERS = 3

/** Ein Zeitpunkt auf dem Weg von [this] nach [target], [fraction] liegt zwischen 0 und 1. */
fun LocalDateTime.towards(target: LocalDateTime, fraction: Float): LocalDateTime =
    plusSeconds((Duration.between(this, target).seconds * fraction.toDouble()).toLong())

enum class BarUnit(val unit: ChronoUnit) {
    Day(ChronoUnit.DAYS), Week(ChronoUnit.WEEKS), Month(ChronoUnit.MONTHS), Year(ChronoUnit.YEARS);

    fun start(date: LocalDate): LocalDate = when (this) {
        Day -> date
        Week -> date.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
        Month -> date.withDayOfMonth(1)
        Year -> date.withDayOfYear(1)
    }
}

/** Zeitachse für den Barplot. Sie wählt die feinste Einteilung, die noch lesbar viele Balken ergibt. */
class TimeAxis(first: LocalDate, last: LocalDate) {
    val unit: BarUnit = BarUnit.entries.first {
        it == BarUnit.Year || it.unit.between(it.start(first), it.start(last)) < MAX_BARS
    }

    /** Anzahl der Balken. Kurze Zeiträume beginnen früher, damit ein einzelner Balken nicht verloren wirkt. */
    val size: Int = (unit.unit.between(unit.start(first), unit.start(last)).toInt() + 1).coerceAtLeast(MIN_BARS)
    private val origin = unit.start(last).minus(size - 1L, unit.unit)

    fun barStart(index: Int): LocalDate = origin.plus(index.toLong(), unit.unit)

    fun index(date: LocalDate): Int = unit.unit.between(origin, unit.start(date)).toInt()

    /** Position zwischen 0 und [size]. Jeder Balken füllt [BAR_SHARE] seines Platzes, die Zeit läuft über diese Breite. */
    fun position(time: LocalDateTime): Float {
        val index = index(time.toLocalDate())
        val start = barStart(index).atStartOfDay()
        val length = Duration.between(start, barStart(index + 1).atStartOfDay()).seconds
        val fraction = Duration.between(start, time).seconds / length.toFloat()
        return index + 0.5f + (fraction - 0.5f) * BAR_SHARE
    }

    fun counts(shots: List<Screenshot>): IntArray {
        val counts = IntArray(size)
        for (shot in shots) index(shot.takenAt.toLocalDate()).let { if (it in counts.indices) counts[it]++ }
        return counts
    }

    companion object {
        const val BAR_SHARE = 0.7f
        private const val MAX_BARS = 40
        private const val MIN_BARS = 7

        fun of(shots: List<Screenshot>): TimeAxis =
            TimeAxis(shots.minOf { it.takenAt }.toLocalDate(), shots.maxOf { it.takenAt }.toLocalDate())
    }
}
