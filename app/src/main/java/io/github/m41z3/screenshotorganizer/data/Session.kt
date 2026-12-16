// SPDX-FileCopyrightText: 2026 m41z3
// SPDX-License-Identifier: GPL-3.0-or-later

package io.github.m41z3.screenshotorganizer.data

import java.time.Duration
import java.time.Instant
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.DateTimeParseException

/** Ein Screenshot, wie er in Androids Mediendatenbank steht. */
data class Screenshot(
    val id: Long,
    val folder: String,
    val takenAt: LocalDateTime,
    val app: String?,
)

/** Zusammenhängende Screenshots, zeitlich aufsteigend sortiert und nie leer. */
data class Session(val screenshots: List<Screenshot>) {
    /** Bleibt gleich, solange das erste Bild der Sitzung nicht verschoben wird. */
    val id: Long get() = screenshots.first().id
    val start: LocalDateTime get() = screenshots.first().takenAt
    val end: LocalDateTime get() = screenshots.last().takenAt

    /** Die häufigsten Apps zuerst. */
    val apps: List<String> by lazy {
        screenshots.mapNotNull { it.app }
            .groupingBy { it }.eachCount().entries
            .sortedWith(compareByDescending<Map.Entry<String, Int>> { it.value }.thenBy { it.key })
            .map { it.key }
    }
}

/** Fasst Screenshots zu Sitzungen zusammen, die neueste zuerst. Mehr als [gap] Pause beginnt eine neue. */
fun groupIntoSessions(screenshots: List<Screenshot>, gap: Duration): List<Session> {
    val groups = mutableListOf<MutableList<Screenshot>>()
    for (shot in screenshots.sortedWith(compareBy({ it.takenAt }, { it.id }))) {
        val previous = groups.lastOrNull()?.last()
        if (previous == null || Duration.between(previous.takenAt, shot.takenAt) > gap) {
            groups += mutableListOf(shot)
        } else {
            groups.last() += shot
        }
    }
    return groups.asReversed().map(::Session)
}

// Samsung: Screenshot_20261215_120500_Chrome.jpg, andere Hersteller: Screenshot_20261215-120500.png
private val FILE_NAME = Regex("""^Screenshot_(\d{8})[_-](\d{6})(?:_(.+))?\.\w+$""")
private val FILE_TIME = DateTimeFormatter.ofPattern("uuuuMMddHHmmss")

fun isScreenshotName(fileName: String): Boolean = FILE_NAME.matches(fileName)

/** Liest Zeitpunkt und App aus dem Dateinamen, sonst gilt der Zeitpunkt aus der Mediendatenbank. */
fun parseScreenshot(
    id: Long,
    fileName: String,
    folder: String,
    fallbackMillis: Long,
    zone: ZoneId = ZoneId.systemDefault(),
): Screenshot {
    val match = FILE_NAME.find(fileName)
    val fromName = match?.let {
        try {
            LocalDateTime.parse(it.groupValues[1] + it.groupValues[2], FILE_TIME)
        } catch (_: DateTimeParseException) {
            null
        }
    }
    return Screenshot(
        id = id,
        folder = folder,
        takenAt = fromName ?: LocalDateTime.ofInstant(Instant.ofEpochMilli(fallbackMillis), zone),
        app = match?.groupValues?.get(3)?.trim()?.takeIf { it.isNotEmpty() },
    )
}
