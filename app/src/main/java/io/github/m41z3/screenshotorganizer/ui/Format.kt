// SPDX-FileCopyrightText: 2026 m41z3
// SPDX-License-Identifier: GPL-3.0-or-later

package io.github.m41z3.screenshotorganizer.ui

import android.icu.text.MeasureFormat
import android.icu.text.RelativeDateTimeFormatter
import android.icu.util.Measure
import android.icu.util.MeasureUnit
import android.text.BidiFormatter
import android.text.format.DateFormat
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import io.github.m41z3.screenshotorganizer.R
import io.github.m41z3.screenshotorganizer.data.BarUnit
import io.github.m41z3.screenshotorganizer.data.Session
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.time.format.DecimalStyle
import java.time.temporal.ChronoUnit

private const val MAX_APPS = 3

/** Datum in der Sprache der App, das Jahr nur, wenn es nicht das laufende ist. */
@Composable
fun dayText(date: LocalDate, today: LocalDate = LocalDate.now()): String = when (date) {
    today -> stringResource(R.string.today)
    today.minusDays(1) -> stringResource(R.string.yesterday)
    // Manche Sprachen schreiben Wochentage klein, am Zeilenanfang steht trotzdem ein Großbuchstabe.
    else -> formatter(if (date.year == today.year) "EEEEdMMMM" else "EEEEdMMMMy").format(date)
        .replaceFirstChar { it.titlecase() }
}

/** Uhrzeit nach der 12- oder 24-Stunden-Einstellung des Handys. */
@Composable
fun timeText(session: Session): String {
    val start = timeText(session.start)
    val end = timeText(session.end)
    return if (start == end) start else "$start – $end"
}

@Composable
fun timeText(time: LocalDateTime): String =
    isolated(formatter(if (DateFormat.is24HourFormat(LocalContext.current)) "Hm" else "hm").format(time))

/** Hält lateinischen Text wie „9:02 AM“ oder „DCIM“ zwischen arabischer Schrift in der richtigen Reihenfolge. */
@Composable
fun isolated(text: String): String {
    val locale = LocalConfiguration.current.locales[0]
    return remember(text, locale) { BidiFormatter.getInstance(locale).unicodeWrap(text) }
}

/** Immer mit Jahr, zum Beispiel „Di., 15. Dez. 2026“. */
@Composable
fun dateText(date: LocalDate, weekday: Boolean = true): String =
    formatter(if (weekday) "EEEdMMMy" else "dMMMy").format(date)

/** Beschriftung eines Balkens, je nach Einteilung Tag, Monat oder Jahr. */
@Composable
fun barText(date: LocalDate, unit: BarUnit): String = formatter(
    when (unit) {
        BarUnit.Day, BarUnit.Week -> "dMMMy"
        BarUnit.Month -> "MMMy"
        BarUnit.Year -> "y"
    }
).format(date)

/** Abstand zu heute, zum Beispiel „vor 9 Monaten“. Android kennt die Formulierung in jeder Sprache. */
@Composable
fun agoText(date: LocalDate, today: LocalDate = LocalDate.now()): String {
    val days = ChronoUnit.DAYS.between(date, today)
    if (days <= 0) return stringResource(R.string.today)
    if (days == 1L) return stringResource(R.string.yesterday)
    val (count, unit) = when {
        days < 14 -> days to RelativeDateTimeFormatter.RelativeUnit.DAYS
        days < 61 -> days / 7 to RelativeDateTimeFormatter.RelativeUnit.WEEKS
        days < 731 -> ChronoUnit.MONTHS.between(date, today) to RelativeDateTimeFormatter.RelativeUnit.MONTHS
        else -> ChronoUnit.YEARS.between(date, today) to RelativeDateTimeFormatter.RelativeUnit.YEARS
    }
    val locale = LocalConfiguration.current.locales[0]
    return remember(count, unit, locale) {
        RelativeDateTimeFormatter.getInstance(locale)
            .format(count.toDouble(), RelativeDateTimeFormatter.Direction.LAST, unit)
    }
}

/** Zum Beispiel „30 Minuten“ oder „2 Stunden“. Android kennt die Einheiten in jeder Sprache. */
@Composable
fun durationText(minutes: Int): String {
    val locale = LocalConfiguration.current.locales[0]
    return remember(minutes, locale) {
        val measure = if (minutes % 60 == 0) Measure(minutes / 60, MeasureUnit.HOUR) else Measure(minutes, MeasureUnit.MINUTE)
        MeasureFormat.getInstance(locale, MeasureFormat.FormatWidth.WIDE).format(measure)
    }
}

@Composable
private fun formatter(skeleton: String): DateTimeFormatter {
    val locale = LocalConfiguration.current.locales[0]
    return remember(skeleton, locale) {
        // Android schreibt Zahlen in Arabisch oder Bengalisch mit eigenen Ziffern, das Datum soll dazu passen.
        DateTimeFormatter.ofPattern(DateFormat.getBestDateTimePattern(locale, skeleton), locale)
            .withDecimalStyle(DecimalStyle.of(locale))
    }
}

@Composable
fun detailText(session: Session): String {
    val count = imageCount(session.screenshots.size)
    val apps = session.apps
    if (apps.isEmpty()) return count
    val more = if (apps.size > MAX_APPS) " …" else ""
    return "$count · ${isolated(apps.take(MAX_APPS).joinToString() + more)}"
}

/** Zahl mit den Ziffern der eingestellten Sprache. */
@Composable
fun numberText(number: Int): String = "%d".format(LocalConfiguration.current.locales[0], number)

@Composable
fun imageCount(count: Int): String = pluralStringResource(R.plurals.image_count, count, count)
