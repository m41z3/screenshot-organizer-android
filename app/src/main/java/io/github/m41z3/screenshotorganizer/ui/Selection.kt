// SPDX-FileCopyrightText: 2026 m41z3
// SPDX-License-Identifier: GPL-3.0-or-later

package io.github.m41z3.screenshotorganizer.ui

import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.setValue
import io.github.m41z3.screenshotorganizer.data.Screenshot
import io.github.m41z3.screenshotorganizer.data.sorted

/**
 * Was verschoben werden soll. Anfangs ist alles Unsortierte ausgewählt und alles, was schon in einem
 * Ordner liegt, nicht. Gemerkt werden nur die Abweichungen davon.
 */
@Stable
class Selection(changed: Set<Long> = emptySet()) {
    private var changed by mutableStateOf(changed)

    operator fun contains(shot: Screenshot): Boolean = shot.sorted == (shot.id in changed)

    fun toggle(shot: Screenshot) = set(listOf(shot), shot !in this)

    fun set(shots: List<Screenshot>, selected: Boolean) {
        val ids = shots.filter { (it in this) != selected }.map { it.id }.toSet()
        changed = (changed - ids) + (ids - changed)
    }

    fun clear() {
        changed = emptySet()
    }

    /** Einsortierte Bilder gelten wieder als nicht ausgewählt. */
    fun forgetSorted(shots: Map<Long, Screenshot>) {
        changed = changed.filterNot { shots[it]?.sorted == true }.toSet()
    }

    companion object {
        val Saver = Saver<Selection, LongArray>(
            save = { it.changed.toLongArray() },
            restore = { Selection(it.toSet()) },
        )
    }
}
