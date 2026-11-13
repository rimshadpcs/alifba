package com.alifba.alifba.presenation.activities.journey

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.atan2
import kotlin.math.hypot

/**
 * The "trace" step with path "line": sa'i. A dotted line between two places and a footstep
 * marker the child walks from one end to the other and back. Each way counts as one, so seven
 * walks that start at [from] end at [to].
 *
 * How it counts, the same on iOS (JourneyTraceLine.swift), and the same idea as the loop:
 * - Each drag event adds how far the finger moved along the line, toward the far end.
 * - Only movement toward the far end adds to the walk. Movement the other way adds nothing and,
 *   once it adds up to [WRONG_WAY] of the line, shows a gentle arrow.
 * - It doesn't matter where on the screen the finger is, and the walk doesn't have to be one
 *   unbroken drag, so small hands can't miss.
 * - Reaching the far end is one step: haptic, sound, a pop, the counter goes up, and the walk
 *   turns round. The rest of that same drag is not counted as going the wrong way.
 */
/** Share of the line walked the wrong way before the arrow shows */
private const val WRONG_WAY = 0.15f
private val LINE_MARKER = 64.dp

@Composable
internal fun TraceLineStep(
    from: JourneyAnchor,
    to: JourneyAnchor,
    fromLabel: String,
    toLabel: String,
    count: Int,
    repeat: Int,
    alifbaFont: FontFamily,
    onWalk: () -> Unit
) {
    val feedback = rememberStepFeedback()
    val hint = rememberIdleHint()
    val scope = rememberCoroutineScope()
    val pop = remember { Pop() }
    /** Walks finished. Kept here as well as in the engine so the marker turns round without a flicker. */
    var walks by remember { mutableIntStateOf(count) }
    /** How far along the current walk the marker is, 0 to 1 */
    var walked by remember { mutableFloatStateOf(0f) }
    var wrongWay by remember { mutableStateOf(false) }
    var dragging by remember { mutableStateOf(false) }
    val currentOnWalk by rememberUpdatedState(onWalk)

    LaunchedEffect(wrongWay) {
        if (wrongWay) {
            delay(1500)
            wrongWay = false
        }
    }

    InteractionScene { width, height ->
        val frame = SceneFrame(width, height)
        val (top, bottom) = band(height)
        // Both ends sit inside the free band, with room under them for their names
        fun y(anchor: JourneyAnchor): Dp = frame.y(anchor).coerceIn(top + LINE_MARKER / 2, bottom - LINE_MARKER / 2 - 18.dp)
        val ax = frame.x(from)
        val ay = y(from)
        val bx = frame.x(to)
        val by = y(to)
        val density = LocalDensity.current
        val a = with(density) { Offset(ax.toPx(), ay.toPx()) }
        val b = with(density) { Offset(bx.toPx(), by.toPx()) }
        val done = walks >= repeat
        // Even walks go from -> to, odd walks come back
        val outward = walks % 2 == 0
        val startX = if (outward) ax else bx
        val startY = if (outward) ay else by
        val endX = if (outward) bx else ax
        val endY = if (outward) by else ay

        Box(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(a, b, repeat) {
                    val length = hypot(b.x - a.x, b.y - a.y).coerceAtLeast(1f)
                    val along = Offset((b.x - a.x) / length, (b.y - a.y) / length)
                    var backward = 0f
                    // True from arriving at an end until the finger next moves the new right way
                    var arrived = false
                    detectDragGestures(
                        onDragStart = { hint.poke(); dragging = true; backward = 0f; arrived = false },
                        onDragEnd = { dragging = false; hint.poke() },
                        onDragCancel = { dragging = false; hint.poke() },
                        onDrag = { _, delta ->
                            if (walks >= repeat) return@detectDragGestures
                            val direction = if (walks % 2 == 0) 1f else -1f
                            val step = (delta.x * along.x + delta.y * along.y) * direction / length
                            if (step > 0f) {
                                backward = 0f
                                arrived = false
                                wrongWay = false
                                walked += step
                                if (walked >= 1f) {
                                    walked = 0f
                                    walks += 1
                                    arrived = true
                                    feedback.play()
                                    scope.launch { pop.play() }
                                    currentOnWalk()
                                }
                            } else if (!arrived) {
                                backward -= step
                                if (backward > WRONG_WAY) wrongWay = true
                            }
                        }
                    )
                }
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                // Dotted track
                drawLine(
                    Color.White, a, b, strokeWidth = 6.dp.toPx(), cap = StrokeCap.Round,
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(1f, 16.dp.toPx()))
                )
                // Gold trail: this walk so far
                if (walked > 0f) {
                    val s = if (outward) a else b
                    val e = if (outward) b else a
                    drawLine(interactionGold, s, s + (e - s) * walked, strokeWidth = 9.dp.toPx(), cap = StrokeCap.Round)
                }
                // The two ends
                listOf(a, b).forEach { end ->
                    drawCircle(interactionGold, 9.dp.toPx(), end)
                    drawCircle(Color.White, 4.dp.toPx(), end)
                }
            }

            // The places' names, under each end
            listOf(Triple(ax, ay, fromLabel), Triple(bx, by, toLabel)).forEach { (x, yy, label) ->
                if (label.isNotEmpty()) {
                    Box(
                        modifier = Modifier.offset(x = x - 70.dp, y = yy + LINE_MARKER / 2).width(140.dp),
                        contentAlignment = Alignment.Center
                    ) { PieceLabel(label, alifbaFont) }
                }
            }

            // Footstep marker
            Box(
                modifier = Modifier
                    .offset(
                        x = startX + (endX - startX) * walked - LINE_MARKER / 2,
                        y = startY + (endY - startY) * walked - LINE_MARKER / 2
                    )
                    .size(LINE_MARKER)
                    .scale(pop.scale.value)
                    .shadow(6.dp, CircleShape)
                    .background(Color.White, CircleShape),
                contentAlignment = Alignment.Center
            ) { FootstepsSprite() }

            // Wrong way: a gentle arrow in the middle of the line, pointing at the end to walk to
            if (wrongWay && !done) {
                val degrees = Math.toDegrees(atan2((endY - startY).value, (endX - startX).value).toDouble()).toFloat() + 90f
                Icon(
                    Icons.Rounded.ArrowUpward, contentDescription = "Go the other way", tint = interactionBlue,
                    modifier = Modifier
                        .offset(x = (ax + bx) / 2 - 30.dp, y = (ay + by) / 2 - 30.dp - LINE_MARKER)
                        .size(60.dp)
                        .shadow(4.dp, CircleShape)
                        .background(Color.White, CircleShape)
                        .rotate(degrees)
                )
            }

            // Idle hint: the hand walks the line the right way
            if (hint.visible && !dragging && !done) TravelHint(startX, startY, endX, endY)
        }

        InteractionCounter(walks, repeat, alifbaFont)
    }
}
