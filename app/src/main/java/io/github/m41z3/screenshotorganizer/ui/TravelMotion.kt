// SPDX-FileCopyrightText: 2026 m41z3
// SPDX-License-Identifier: GPL-3.0-or-later

package io.github.m41z3.screenshotorganizer.ui

import androidx.compose.animation.core.AnimationSpec
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animate
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.GraphicsLayerScope
import androidx.compose.ui.input.pointer.PointerInputScope
import androidx.compose.ui.input.pointer.util.VelocityTracker
import io.github.m41z3.screenshotorganizer.data.Screenshot
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.sign
import kotlin.math.sin
import kotlin.math.sqrt

/** Waagerecht durch die Sitzung, senkrecht durch die Zeit. */
internal enum class Axis { Session, Time }

/** Die Bilder rund um das aktuelle. Vorwärts heißt: nächstes der Sitzung oder älteres ähnliches. */
internal data class Neighbours(
    val previous: Screenshot? = null,
    val next: Screenshot? = null,
    val newer: Screenshot? = null,
    val older: Screenshot? = null,
) {
    fun at(axis: Axis, progress: Float): Screenshot? = when {
        progress == 0f -> null
        axis == Axis.Session -> if (progress > 0) next else previous
        else -> if (progress > 0) older else newer
    }

    val all: List<Screenshot> get() = listOfNotNull(previous, next, newer, older)
}

/** Steuert, wie weit die Reise zum Nachbarbild fortgeschritten ist: 0 ist Ruhe, 1 und -1 sind am Ziel. */
@Stable
internal class TravelMotion(private val scope: CoroutineScope, private val onArrive: (Screenshot, Axis) -> Unit) {
    var axis by mutableStateOf(Axis.Time)
        private set
    var progress by mutableFloatStateOf(0f)
        private set
    var neighbours by mutableStateOf(Neighbours())

    /** Ziel eines Sprungs, das kein direkter Nachbar sein muss. */
    var jump by mutableStateOf<Screenshot?>(null)
        private set

    /** Gesamter Weg durch die Zeit, damit die Sterne nach jeder Etappe dort weiterfliegen, wo sie waren. */
    private var travelled by mutableFloatStateOf(0f)
    private var job: Job? = null
    private var goal = 0f

    val destination: Screenshot? get() = jump ?: neighbours.at(axis, progress)
    val distance: Float get() = travelled + if (axis == Axis.Time) progress else 0f

    /** Stärke des Tunneleffekts, am höchsten auf halbem Weg. */
    val warp: Float get() = if (axis == Axis.Time) sin(PI.toFloat() * abs(progress)) else 0f

    fun begin(axis: Axis) {
        finish()
        this.axis = axis
    }

    fun drag(delta: Float) {
        val next = (progress + delta).coerceIn(-1f, 1f)
        // Am Ende der Reihe gibt das Bild nur ein wenig nach.
        progress = if (neighbours.at(axis, next) == null) next.coerceIn(-EDGE, EDGE) else next
    }

    /** [velocity] in Wegen pro Sekunde. */
    fun release(velocity: Float) {
        val direction = sign(progress)
        val speed = velocity * direction
        val go = destination != null && (speed > FLING || (abs(progress) > HALFWAY && speed > -FLING))
        settle(if (go) direction else 0f, velocity, spring(stiffness = Spring.StiffnessMediumLow))
    }

    fun travelTo(shot: Screenshot, axis: Axis, direction: Float, far: Boolean = false) {
        begin(axis)
        jump = shot
        settle(direction, 0f, tween(if (far) 900 else 450, easing = FastOutSlowInEasing))
    }

    /** Beim Ziehen über den Barplot gibt es keine Etappen, nur die Sterne ziehen mit. */
    fun glide(delta: Float) {
        travelled += delta
    }

    /** Beendet eine laufende Etappe sofort, damit schnelles Wischen nicht warten muss. */
    fun finish() {
        job?.cancel()
        if (goal != 0f) arrive() else rest()
    }

    private fun settle(goal: Float, velocity: Float, spec: AnimationSpec<Float>) {
        this.goal = goal
        job = scope.launch {
            animate(progress, goal, velocity, spec) { value, _ -> progress = value.coerceIn(-1f, 1f) }
            if (goal != 0f) arrive() else rest()
        }
    }

    private fun arrive() {
        val shot = jump ?: neighbours.at(axis, goal)
        if (axis == Axis.Time) travelled += goal
        rest()
        if (shot != null) onArrive(shot, axis)
    }

    private fun rest() {
        goal = 0f
        progress = 0f
        jump = null
    }

    private companion object {
        const val EDGE = 0.12f
        const val HALFWAY = 0.35f
        const val FLING = 1.2f
    }
}

/** Anteil der Höhe, den der Finger für eine ganze Etappe zurücklegt. */
private const val TRAVEL_LENGTH = 0.6f

/**
 * Die erste Bewegung legt die Richtung fest, danach bleibt sie bis zum Loslassen. Bei Schrift von rechts nach
 * links ([rtl]) liegt das nächste Bild der Sitzung links.
 */
internal suspend fun PointerInputScope.detectTravel(motion: TravelMotion, rtl: Boolean) {
    val tracker = VelocityTracker()
    var axis: Axis? = null
    val forward = if (rtl) 1 else -1
    fun progress(offset: Offset) =
        if (axis == Axis.Session) forward * offset.x / size.width else -offset.y / (size.height * TRAVEL_LENGTH)
    detectDragGestures(
        onDragStart = {
            tracker.resetTracking()
            axis = null
        },
        onDragEnd = { if (axis != null) motion.release(tracker.calculateVelocity().let { progress(Offset(it.x, it.y)) }) },
        onDragCancel = { if (axis != null) motion.release(0f) },
    ) { change, amount ->
        tracker.addPosition(change.uptimeMillis, change.position)
        change.consume()
        if (axis == null && amount != Offset.Zero) {
            axis = if (abs(amount.x) > abs(amount.y)) Axis.Session else Axis.Time
            motion.begin(axis!!)
        }
        if (axis != null) motion.drag(progress(amount))
    }
}

/**
 * Lage in der Tiefe: 0 ist vor dem Betrachter, 1 schon an ihm vorbei, -1 noch fern in der Vergangenheit.
 * Auf dem Weg zurück fliegt das aktuelle Bild also vorbei, und das ältere kommt aus der Tiefe.
 */
internal fun TravelMotion.depth(isCurrent: Boolean): Float = if (isCurrent) progress else progress - sign(progress)

internal fun GraphicsLayerScope.place(motion: TravelMotion, isCurrent: Boolean, calm: Boolean, rtl: Boolean) {
    val depth = motion.depth(isCurrent)
    when {
        motion.axis == Axis.Session -> translationX = (if (rtl) depth else -depth) * size.width
        calm -> translationY = -depth * size.height
        else -> {
            val scale = if (depth > 0) 1 + 0.6f * depth else 1 + 0.65f * depth
            scaleX = scale
            scaleY = scale
            rotationX = -10f * depth
            translationY = -0.3f * depth * size.height
            // Das Vorbeifliegende verblasst schnell, das Auftauchende ist früh zu erkennen.
            alpha = (1 - abs(depth)).let { if (depth > 0) it * it else sqrt(it) }
        }
    }
}
