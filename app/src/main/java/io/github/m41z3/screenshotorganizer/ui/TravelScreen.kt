// SPDX-FileCopyrightText: 2026 m41z3
// SPDX-License-Identifier: GPL-3.0-or-later

package io.github.m41z3.screenshotorganizer.ui

import android.content.Intent
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChange
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import io.github.m41z3.screenshotorganizer.OrganizerApp
import io.github.m41z3.screenshotorganizer.R
import io.github.m41z3.screenshotorganizer.data.MediaRepository
import io.github.m41z3.screenshotorganizer.data.Screenshot
import io.github.m41z3.screenshotorganizer.data.TimeAxis
import io.github.m41z3.screenshotorganizer.data.towards
import kotlinx.coroutines.delay
import kotlin.math.abs
import kotlin.random.Random

/** Ein Bild groß. Seitlich geht es durch die [session], hoch und runter durch [similar] Bilder anderer Zeiten. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TravelScreen(
    travel: Travel,
    start: Screenshot?,
    current: Screenshot,
    session: List<Screenshot>,
    similar: List<Screenshot>,
    selected: Boolean,
    onToggle: () -> Unit,
    onBack: () -> Unit,
) {
    val context = LocalContext.current
    val haptics = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()
    val settings = (context.applicationContext as OrganizerApp).settings
    var hint by remember { mutableStateOf(!settings.travelHintSeen) }
    val motion = remember(travel) {
        TravelMotion(scope) { shot, axis ->
            travel.visit(shot.id)
            if (axis == Axis.Time) {
                haptics.performHapticFeedback(HapticFeedbackType.SegmentTick)
                settings.travelHintSeen = true
                hint = false
            }
        }
    }
    val column = session.indexOfFirst { it.id == current.id }
    val row = similar.indexOfFirst { it.id == current.id }
    val neighbours = Neighbours(
        previous = session.getOrNull(column - 1),
        next = session.getOrNull(column + 1),
        newer = similar.getOrNull(row + 1),
        older = similar.getOrNull(row - 1),
    )
    SideEffect { motion.neighbours = neighbours }

    Scaffold(
        topBar = {
            TopAppBar(
                navigationIcon = { BackButton(onBack) },
                title = { Text(stringResource(R.string.image_position, column + 1, session.size)) },
                actions = {
                    IconButton(onClick = {
                        val intent = Intent(Intent.ACTION_VIEW)
                            .setDataAndType(MediaRepository.imageUri(current.id), "image/*")
                            .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                        context.open(intent)
                    }) { Icon(painterResource(R.drawable.ic_expand), stringResource(R.string.open_in_gallery)) }
                    val label = stringResource(R.string.select_image, column + 1)
                    Checkbox(
                        checked = selected,
                        onCheckedChange = { onToggle() },
                        modifier = Modifier.semantics { contentDescription = label },
                    )
                },
            )
        },
    ) { padding ->
        val stage = @Composable { modifier: Modifier ->
            val description = description(current, column + 1, session.size)
            Stage(motion, current, neighbours, description, hint && similar.size > 1, modifier)
        }
        val console = @Composable { modifier: Modifier ->
            Surface(modifier, tonalElevation = 3.dp) {
                Console(travel, motion, start, current, similar, row, neighbours)
            }
        }
        BoxWithConstraints(Modifier.padding(top = padding.calculateTopPadding()).fillMaxSize()) {
            if (maxWidth > maxHeight) {
                Row {
                    stage(Modifier.weight(1f).fillMaxHeight())
                    console(Modifier.weight(1f).fillMaxHeight().verticalScroll(rememberScrollState()))
                }
            } else {
                Column {
                    stage(Modifier.weight(1f).fillMaxWidth())
                    console(Modifier.fillMaxWidth())
                }
            }
        }
    }
}

// --- Bühne ---

@Composable
private fun Stage(
    motion: TravelMotion,
    current: Screenshot,
    neighbours: Neighbours,
    description: String,
    hint: Boolean,
    modifier: Modifier,
) {
    val calm = reduceMotion()
    val rtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    val older = stringResource(R.string.travel_older)
    val newer = stringResource(R.string.travel_newer)
    Box(
        modifier.clipToBounds()
            .pointerInput(motion, rtl) { detectTravel(motion, rtl) }
            // Der Screenreader bekommt ein einziges Element mit Aktionen statt Wischgesten.
            .semantics {
                contentDescription = description
                liveRegion = LiveRegionMode.Polite
                customActions = listOfNotNull(
                    neighbours.older?.let { CustomAccessibilityAction(older) { motion.travelTo(it, Axis.Time, 1f); true } },
                    neighbours.newer?.let { CustomAccessibilityAction(newer) { motion.travelTo(it, Axis.Time, -1f); true } },
                )
            },
    ) {
        Tunnel(motion, calm)
        val shots = (listOfNotNull(current, motion.jump) + neighbours.all).distinctBy { it.id }
        for (shot in shots) key(shot.id) {
            val isCurrent = shot.id == current.id
            TravelImage(
                shot.id,
                Modifier.fillMaxSize().clearAndSetSemantics { }.layout { measurable, constraints ->
                    val placeable = measurable.measure(constraints)
                    layout(placeable.width, placeable.height) {
                        val visible = isCurrent || (motion.progress != 0f && motion.destination?.id == shot.id)
                        // Näheres liegt vorn, alles liegt vor dem Tunnel.
                        placeable.placeWithLayer(0, 0, if (visible) 2 + motion.depth(isCurrent) else 0f) {
                            if (visible) place(motion, isCurrent, calm, rtl) else alpha = 0f
                        }
                    }
                },
            )
        }
        if (hint) Hint(Modifier.align(Alignment.BottomCenter).zIndex(4f))
    }
}

@Composable
private fun Hint(modifier: Modifier) {
    Surface(
        modifier.padding(16.dp),
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.inverseSurface,
    ) {
        Text(
            stringResource(R.string.travel_hint),
            Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
            textAlign = TextAlign.Center,
            style = MaterialTheme.typography.bodyMedium,
        )
    }
}

private class Star(random: Random) {
    val x = random.nextFloat() * 2 - 1
    val y = random.nextFloat() * 2 - 1
    val offset = random.nextFloat()
    val bright = random.nextInt(3) == 0
}

private val stars = Random(7).let { random -> List(90) { Star(random) } }
private const val RINGS = 6

/** Sternenfeld hinter den Bildern. Beim Reisen zieht es sich zu Streifen, und Rahmen fliegen durch die Zeit. */
@Composable
private fun Tunnel(motion: TravelMotion, calm: Boolean) {
    val colors = MaterialTheme.colorScheme
    val glow = colors.primary
    Canvas(Modifier.fillMaxSize()) {
        val center = size.center()
        val reach = size.maxDimension * 0.75f
        drawRect(Color.Black)
        val warp = if (calm) 0f else motion.warp
        val distance = if (calm) 0f else motion.distance
        drawRect(Brush.radialGradient(listOf(glow.copy(alpha = 0.20f + 0.15f * warp), Color.Transparent), center, reach))
        for (star in stars) {
            val depth = (star.offset + distance * 0.5f).mod(1f)
            val far = depth * depth * reach * 1.4f
            val near = far * (1 - 0.45f * warp)
            val direction = Offset(star.x, star.y)
            val alpha = (depth * (0.35f + 0.65f * warp)).coerceIn(0f, 1f)
            drawLine(
                (if (star.bright) Color.White else glow).copy(alpha = alpha),
                center + direction * near, center + direction * (far + 1f),
                (0.8f + 1.8f * depth).dp.toPx(), StrokeCap.Round,
            )
        }
        if (warp > 0f) for (i in 0 until RINGS) {
            val depth = (i / RINGS.toFloat() + distance * 0.5f).mod(1f)
            val scale = depth * depth * 1.6f
            val ring = Size(size.height * SCREEN_RATIO * scale, size.height * scale)
            drawRoundRect(
                glow.copy(alpha = warp * depth * 0.5f),
                center - Offset(ring.width / 2, ring.height / 2), ring,
                CornerRadius(28.dp.toPx() * scale), style = Stroke((1 + 2 * depth).dp.toPx()),
            )
        }
    }
}

private fun Size.center() = Offset(width / 2, height / 2)

/** Zeigt sofort das Vorschaubild und danach das scharfe. Beim schnellen Durchfahren wird es gar nicht erst geladen. */
@Composable
private fun TravelImage(id: Long, modifier: Modifier) {
    val repository = repository()
    val window = LocalWindowInfo.current.containerSize
    val preview by rememberThumbnail(id)
    val full by produceState<ImageResult>(ImageResult.Loading, id) {
        delay(FULL_IMAGE_DELAY)
        value = ImageResult.Done(repository.image(id, maxOf(window.width, window.height))?.asImageBitmap())
    }
    val bitmap = (full as? ImageResult.Done)?.bitmap ?: preview
    Box(modifier.padding(8.dp), contentAlignment = Alignment.Center) {
        when {
            bitmap != null -> Image(
                bitmap, null,
                Modifier.aspectRatio(bitmap.width / bitmap.height.toFloat()).clip(RoundedCornerShape(12.dp)),
            )
            full == ImageResult.Loading -> LoadingIndicator()
            else -> Text(stringResource(R.string.load_failed), color = Color.White)
        }
    }
}

private const val FULL_IMAGE_DELAY = 120L

private sealed interface ImageResult {
    data object Loading : ImageResult
    data class Done(val bitmap: ImageBitmap?) : ImageResult
}

// --- Anzeige ---

/** Datum, Barplot und Knöpfe. Das Datum zählt beim Wischen bis zum Ziel mit. */
@Composable
private fun Console(
    travel: Travel,
    motion: TravelMotion,
    start: Screenshot?,
    current: Screenshot,
    similar: List<Screenshot>,
    row: Int,
    neighbours: Neighbours,
) {
    val time by remember(current) {
        derivedStateOf {
            motion.destination?.let { current.takenAt.towards(it.takenAt, abs(motion.progress)) } ?: current.takenAt
        }
    }
    val axis = remember(similar) { TimeAxis.of(similar) }
    val counts = remember(axis) { axis.counts(similar) }
    Column(Modifier.navigationBarsPadding().padding(vertical = 12.dp)) {
        Column(Modifier.padding(horizontal = 20.dp)) {
            val date = time.toLocalDate()
            Text(
                dateText(date),
                color = MaterialTheme.colorScheme.primary,
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.titleLarge,
            )
            Text("${timeText(time)} · ${agoText(date)}", style = MaterialTheme.typography.bodyMedium)
            Text(
                current.app?.let { stringResource(R.string.travel_similar, it, row + 1, similar.size) }
                    ?: stringResource(R.string.travel_no_app),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.bodyMedium,
            )
        }
        TimeDirection {
            Row(Modifier.padding(horizontal = 4.dp, vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                TravelButton(R.drawable.ic_older, R.string.travel_older, neighbours.older) { motion.travelTo(it, Axis.Time, 1f) }
                Column(Modifier.weight(1f)) {
                    val label = stringResource(
                        R.string.travel_chart, imageCount(similar.size),
                        barText(axis.barStart(0), axis.unit), barText(axis.barStart(axis.size - 1), axis.unit),
                    )
                    TimeChart(
                        counts = counts,
                        marker = { axis.position(time).coerceIn(0f, axis.size.toFloat()) },
                        modifier = Modifier.fillMaxWidth().height(60.dp).semantics { contentDescription = label }
                            .scrub(travel, motion, current, similar, axis),
                    )
                    TimeLabels(axis, modifier = Modifier.padding(top = 2.dp))
                }
                TravelButton(R.drawable.ic_newer, R.string.travel_newer, neighbours.newer) { motion.travelTo(it, Axis.Time, -1f) }
            }
        }
        FlowRow(
            Modifier.fillMaxWidth().padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            if (start != null && start.id != current.id) {
                OutlinedButton(onClick = {
                    val direction = if (start.takenAt < current.takenAt) 1f else -1f
                    motion.travelTo(start, Axis.Time, direction, far = true)
                }) {
                    Icon(painterResource(R.drawable.ic_return), null, Modifier.padding(end = 8.dp).size(18.dp))
                    Text(stringResource(R.string.travel_home))
                }
            }
            FilledTonalButton(onClick = { motion.finish(); travel.showTrail = true }) {
                Icon(painterResource(R.drawable.ic_trail), null, Modifier.padding(end = 8.dp).size(18.dp))
                Text("${stringResource(R.string.trail)} (${numberText(travel.trail.size)})")
            }
        }
    }
}

@Composable
private fun TravelButton(icon: Int, label: Int, target: Screenshot?, onClick: (Screenshot) -> Unit) {
    IconButton(onClick = { target?.let(onClick) }, enabled = target != null) {
        Icon(painterResource(icon), stringResource(label))
    }
}

/** Tippen reist zum nächstgelegenen Bild, Ziehen fährt stufenlos durch die Zeit. */
@Composable
private fun Modifier.scrub(
    travel: Travel,
    motion: TravelMotion,
    current: Screenshot,
    similar: List<Screenshot>,
    axis: TimeAxis,
): Modifier {
    val latest by rememberUpdatedState(current)
    return pointerInput(travel, motion, similar) {
        fun nearest(x: Float): Screenshot {
            val position = x / size.width * axis.size
            return similar.minBy { abs(axis.position(it.takenAt) - position) }
        }
        awaitEachGesture {
            val down = awaitFirstDown()
            down.consume()
            var moved = 0f
            var dragging = false
            while (true) {
                val change = awaitPointerEvent().changes.find { it.id == down.id } ?: break
                if (!change.pressed) {
                    change.consume()
                    if (dragging) {
                        // Nicht „latest“: Das kennt die letzte Bewegung noch nicht, wenn der Finger gleich danach loslässt.
                        travel.visit(travel.currentId)
                    } else {
                        val shot = nearest(change.position.x)
                        if (shot.id != latest.id) {
                            motion.travelTo(shot, Axis.Time, if (shot.takenAt < latest.takenAt) 1f else -1f, far = true)
                        }
                    }
                    break
                }
                val step = change.positionChange().x
                moved += step
                change.consume()
                if (!dragging && abs(moved) > viewConfiguration.touchSlop) {
                    dragging = true
                    motion.finish()
                }
                if (dragging) {
                    motion.glide(-step / size.width * SCRUB_SPEED)
                    travel.pass(nearest(change.position.x).id)
                }
            }
        }
    }
}

private const val SCRUB_SPEED = 3f
