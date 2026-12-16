// SPDX-FileCopyrightText: 2026 m41z3
// SPDX-License-Identifier: GPL-3.0-or-later

package io.github.m41z3.screenshotorganizer

import io.github.m41z3.screenshotorganizer.data.Screenshot
import io.github.m41z3.screenshotorganizer.data.groupIntoSessions
import io.github.m41z3.screenshotorganizer.data.newFolderPath
import io.github.m41z3.screenshotorganizer.data.parseScreenshot
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.time.Duration
import java.time.LocalDateTime
import java.time.ZoneOffset

class SessionTest {
    private fun shot(id: Long, name: String) =
        parseScreenshot(id, name, "DCIM/Screenshots/", fallbackMillis = 0, zone = ZoneOffset.UTC)

    private fun groupIntoSessions(shots: List<Screenshot>, minutes: Long = 30) =
        groupIntoSessions(shots, Duration.ofMinutes(minutes))

    @Test
    fun `laengere Pause fasst Sitzungen zusammen`() {
        val shots = listOf(
            shot(1, "Screenshot_20261214_100000_A.jpg"),
            shot(2, "Screenshot_20261214_100400_A.jpg"),
            shot(3, "Screenshot_20261214_110000_A.jpg"),
        )
        assertEquals(listOf(3, 2, 1), listOf(1L, 5L, 60L).map { groupIntoSessions(shots, it).size })
    }

    @Test
    fun `liest Zeit und App aus dem Dateinamen`() {
        val shot = shot(1, "Screenshot_20261214_201005_One UI Home.jpg")
        assertEquals(LocalDateTime.of(2026, 12, 14, 20, 10, 5), shot.takenAt)
        assertEquals("One UI Home", shot.app)
        assertNull(shot(2, "Screenshot_20261214_201005.png").app)
        assertEquals(20, shot(3, "Screenshot_20261214-201005.png").takenAt.hour)
    }

    @Test
    fun `nutzt bei fremden oder unsinnigen Namen die Mediendatenbank`() {
        val expected = LocalDateTime.of(1970, 1, 1, 0, 0)
        assertEquals(expected, shot(1, "foto.jpg").takenAt)
        assertEquals(expected, shot(2, "Screenshot_20269999_999999_X.jpg").takenAt)
    }

    @Test
    fun `trennt erst bei mehr als 30 Minuten Pause`() {
        val sessions = groupIntoSessions(
            listOf(
                shot(3, "Screenshot_20261214_204001_B.jpg"),
                shot(1, "Screenshot_20261214_194000_A.jpg"),
                shot(2, "Screenshot_20261214_201000_A.jpg"),
            )
        )
        assertEquals(listOf(listOf(3L), listOf(1L, 2L)), sessions.map { s -> s.screenshots.map { it.id } })
    }

    @Test
    fun `Sitzung laeuft ueber Mitternacht und Jahreswechsel`() {
        val sessions = groupIntoSessions(
            listOf(shot(1, "Screenshot_20261231_235500_A.jpg"), shot(2, "Screenshot_20270101_000500_A.jpg"))
        )
        assertEquals(1, sessions.size)
    }

    @Test
    fun `haeufigste App steht vorn`() {
        val sessions = groupIntoSessions(
            listOf("B", "A", "A").mapIndexed { i, app -> shot(i.toLong(), "Screenshot_20261214_20100${i}_$app.jpg") }
        )
        assertEquals(listOf("A", "B"), sessions.single().apps)
    }

    @Test
    fun `prueft neue Ordnernamen`() {
        assertEquals("DCIM/Küche Umbau/", newFolderPath("  Küche Umbau "))
        for (name in listOf("", "  ", "a/b", "..", ".versteckt", "Ende.", "screenshots", "a:b", "x".repeat(101))) {
            assertNull(name, newFolderPath(name))
        }
    }
}
