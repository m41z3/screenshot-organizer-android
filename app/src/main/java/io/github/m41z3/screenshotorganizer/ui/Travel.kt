// SPDX-FileCopyrightText: 2026 m41z3
// SPDX-License-Identifier: GPL-3.0-or-later

package io.github.m41z3.screenshotorganizer.ui

import android.provider.Settings.Global
import androidx.activity.compose.LocalActivity
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.core.view.WindowCompat
import io.github.m41z3.screenshotorganizer.data.Settings

/** Der rote Faden, der die besuchten Bilder verbindet. */
internal val ThreadColor = Color(0xFFFF5964)

/** Eine Reise durch die Screenshots: wo sie begann, wo sie gerade steht und welche Bilder auf dem Weg lagen. */
@Stable
class Travel(
    val startId: Long,
    currentId: Long = startId,
    trail: List<Long> = listOf(startId),
    showTrail: Boolean = false,
    fromTrail: Boolean = false,
) {
    var currentId by mutableLongStateOf(currentId)
        private set
    var trail by mutableStateOf(trail)
        private set
    var showTrail by mutableStateOf(showTrail)

    /** Wahr, wenn das Bild aus dem Reiseverlauf geöffnet wurde. Zurück führt dann wieder dorthin. */
    var fromTrail by mutableStateOf(fromTrail)

    /** Zeigt ein Bild nur im Vorbeifahren. */
    fun pass(id: Long) {
        currentId = id
    }

    fun visit(id: Long) {
        currentId = id
        add(listOf(id))
    }

    fun add(ids: List<Long>) {
        trail = (trail + ids).distinct()
    }

    companion object {
        val Saver = Saver<Travel?, LongArray>(
            save = {
                it?.run { longArrayOf(startId, currentId, (if (showTrail) 1L else 0L) or (if (fromTrail) 2L else 0L)) + trail }
            },
            restore = { Travel(it[0], it[1], it.drop(3), it[2] and 1L != 0L, it[2] and 2L != 0L) },
        )
    }
}

/** Die Zeitreise ist immer dunkel, auch die Symbole der Statusleiste passen sich an. */
@Composable
fun TravelTheme(settings: Settings, content: @Composable () -> Unit) {
    val window = LocalActivity.current?.window
    DisposableEffect(window) {
        val controller = window?.let { WindowCompat.getInsetsController(it, it.decorView) }
        val status = controller?.isAppearanceLightStatusBars
        val navigation = controller?.isAppearanceLightNavigationBars
        controller?.isAppearanceLightStatusBars = false
        controller?.isAppearanceLightNavigationBars = false
        onDispose {
            if (status != null) controller.isAppearanceLightStatusBars = status
            if (navigation != null) controller.isAppearanceLightNavigationBars = navigation
        }
    }
    OrganizerTheme(settings, dark = true, content)
}

/** Wahr, wenn Animationen in Android abgeschaltet sind. Dann entfallen Tunnel und Zoom. */
@Composable
internal fun reduceMotion(): Boolean {
    val resolver = LocalContext.current.contentResolver
    return remember(resolver) { Global.getFloat(resolver, Global.ANIMATOR_DURATION_SCALE, 1f) == 0f }
}
