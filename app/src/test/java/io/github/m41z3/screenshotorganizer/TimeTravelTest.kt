// SPDX-FileCopyrightText: 2026 m41z3
// SPDX-License-Identifier: GPL-3.0-or-later

package io.github.m41z3.screenshotorganizer

import io.github.m41z3.screenshotorganizer.data.BarUnit
import io.github.m41z3.screenshotorganizer.data.Folder
import io.github.m41z3.screenshotorganizer.data.Screenshot
import io.github.m41z3.screenshotorganizer.data.TimeAxis
import io.github.m41z3.screenshotorganizer.data.similarFolders
import io.github.m41z3.screenshotorganizer.data.similarTo
import io.github.m41z3.screenshotorganizer.data.towards
import io.github.m41z3.screenshotorganizer.ui.Selection
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.time.LocalDateTime

class TimeTravelTest {
    private fun shot(id: Long, date: String, app: String? = "Chrome", folder: String = "DCIM/Screenshots/") =
        Screenshot(id, folder, LocalDateTime.parse("${date}T12:00"), app)

    private fun axis(first: String, last: String) = TimeAxis(LocalDate.parse(first), LocalDate.parse(last))

    @Test
    fun `aehnlich ist dieselbe App`() {
        val all = listOf(shot(1, "2026-01-01"), shot(2, "2026-01-02", "Maps"), shot(3, "2026-01-03", "chrome"), shot(4, "2026-01-04", null), shot(5, "2026-01-05", null))
        assertEquals(listOf(1L, 3L), similarTo(all[0], all).map { it.id })
        assertEquals(listOf(4L), similarTo(all[3], all).map { it.id })
    }

    @Test
    fun `Achse waehlt die passende Einteilung`() {
        assertEquals(BarUnit.Day to 7, axis("2026-12-15", "2026-12-15").run { unit to size })
        assertEquals(BarUnit.Day to 31, axis("2026-12-01", "2026-12-31").run { unit to size })
        assertEquals(BarUnit.Week, axis("2026-06-01", "2026-12-15").unit)
        assertEquals(BarUnit.Month to 25, axis("2024-12-31", "2026-12-01").run { unit to size })
        assertEquals(BarUnit.Year to 11, axis("2016-12-31", "2026-01-01").run { unit to size })
    }

    @Test
    fun `Achse zaehlt und misst richtig`() {
        val shots = listOf(shot(1, "2025-01-31"), shot(2, "2025-03-01"), shot(3, "2025-03-31"), shot(4, "2026-02-14"))
        val axis = TimeAxis.of(shots)
        assertEquals(BarUnit.Month, axis.unit)
        assertArrayEquals(intArrayOf(1, 0, 2, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 1), axis.counts(shots))
        assertEquals(shots.size, axis.counts(shots).sum())
        val positions = shots.map { axis.position(it.takenAt) }
        assertEquals(positions.sorted(), positions)
        assertTrue(positions.all { it in 0f..axis.size.toFloat() })
        for (shot in shots) assertEquals(axis.index(shot.takenAt.toLocalDate()), axis.position(shot.takenAt).toInt())
    }

    @Test
    fun `Datum laeuft beim Reisen mit`() {
        val start = LocalDateTime.parse("2026-12-15T12:00")
        val target = LocalDateTime.parse("2026-12-05T12:00")
        assertEquals(LocalDateTime.parse("2026-12-10T12:00"), start.towards(target, 0.5f))
        assertEquals(target, start.towards(target, 1f))
    }

    @Test
    fun `schlaegt Ordner mit derselben App vor`() {
        val folders = listOf("A", "B", "C").map { Folder("DCIM/$it/", 1, 1) }
        val all = listOf(
            shot(1, "2026-01-01", folder = "DCIM/A/"), shot(2, "2026-01-01", folder = "DCIM/B/"), shot(3, "2026-01-01", folder = "DCIM/B/"),
            shot(4, "2026-01-01", "Maps", "DCIM/C/"), shot(5, "2026-01-01"),
        )
        assertEquals(listOf("B", "A"), similarFolders(listOf(all[4]), all, folders).map { it.name })
        assertEquals(listOf("A"), similarFolders(listOf(all[1]), all, folders).map { it.name })
        assertTrue(similarFolders(listOf(shot(6, "2026-01-01", null)), all, folders).isEmpty())
    }

    @Test
    fun `Einsortiertes ist anfangs nicht ausgewaehlt`() {
        val fresh = shot(1, "2026-01-01")
        val sorted = shot(2, "2026-01-01", folder = "DCIM/A/")
        val selection = Selection()
        assertTrue(fresh in selection)
        assertFalse(sorted in selection)
        selection.set(listOf(fresh, sorted), true)
        assertTrue(fresh in selection && sorted in selection)
        selection.set(listOf(fresh, sorted), false)
        assertFalse(fresh in selection || sorted in selection)
        selection.toggle(sorted)
        selection.forgetSorted(listOf(fresh, sorted).associateBy { it.id })
        assertFalse(fresh in selection || sorted in selection)
    }
}
