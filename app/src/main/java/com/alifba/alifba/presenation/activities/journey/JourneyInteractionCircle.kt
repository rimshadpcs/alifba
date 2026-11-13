package com.alifba.alifba.presenation.activities.journey

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.RotateLeft
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin

/**
 * The "trace" step with path "loop": tawaf. A dotted ellipse around [center], and a footstep
 * marker the child drags round it ANTI-CLOCKWISE (so the Kaaba stays on the child's left). A lap
 * starts and ends on the side of the ellipse facing [start] (the Black Stone corner).
 *
 * How it counts, the same on iOS (JourneyInteractionCircle.swift):
 * - The finger's angle around the centre comes from atan2, measured in the ellipse's own
 *   proportions so the squashed shape doesn't distort it.
 * - Each drag event adds the change in angle since the last one, unwrapped across ±180°.
 * - Only anti-clockwise change adds to the lap. Clockwise change adds nothing and, once it adds up
 *   to [WRONG_WAY] radians, shows a gentle arrow hint.
 * - A lap is 360° of anti-clockwise movement in total. It doesn't have to be one unbroken drag,
 *   and it doesn't matter where on the screen the finger is, so small hands can't miss, except
 *   that touches within [DEAD_ZONE] of the centre are ignored (the angle is meaningless there).
 * - Each lap is one step: haptic, sound, a pop, and the counter goes up. After [repeat] laps
 *   nothing more is counted.
 */
private const val TWO_PI = (2 * PI).toFloat()
/** Touches closer to the centre than this fraction of the ellipse radius are ignored */
private const val DEAD_ZONE = 0.15f
/** Clockwise movement (radians) before the wrong-way arrow shows: about 20 degrees */
private const val WRONG_WAY = 0.35f
private val MARKER = 64.dp

@Composable
internal fun TraceLoopStep(
    center: JourneyAnchor,
    start: JourneyAnchor,
    count: Int,
    repeat: Int,
    alifbaFont: FontFamily,
    onLap: () -> Unit
) {
        val onStep = onLap
        val feedback = rememberStepFeedback()
        val hint = rememberIdleHint()
        val scope = rememberCoroutineScope()
        val pop = remember { Pop() }
        /** Anti-clockwise radians covered in the current lap, 0 to 2π */
        var lap by remember { mutableFloatStateOf(0f) }
        var wrongWay by remember { mutableStateOf(false) }
        var dragging by remember { mutableStateOf(false) }
        val currentOnStep by rememberUpdatedState(onStep)

        // The arrow fades after a moment, once the child stops going the wrong way
        LaunchedEffect(wrongWay) {
            if (wrongWay) {
                delay(1500)
                wrongWay = false
            }
        }

        InteractionScene { width, height ->
            val frame = SceneFrame(width, height)
            val cx = frame.x(center)
            val cy = frame.y(center)
            // Wide, flat ellipse that fits between the top bar and the dialog on a phone
            val ry = height * 0.2f
            val rx = minOf(width * 0.22f, ry * 2.2f)
            val density = LocalDensity.current
            val cxPx = with(density) { cx.toPx() }
            val cyPx = with(density) { cy.toPx() }
            val rxPx = with(density) { rx.toPx() }
            val ryPx = with(density) { ry.toPx() }
            // Where a lap starts and ends: the direction of the start place from the centre, in the
            // ellipse's own proportions (angles run clockwise from the right, y down)
            val START = atan2((frame.y(start) - cy) / ry, (frame.x(start) - cx) / rx)
            val done = count >= repeat
            val currentDone by rememberUpdatedState(done)

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    // The whole scene takes the drag: only the angle matters, not where the finger is
                    .pointerInput(cxPx, cyPx, rxPx, ryPx) {
                        /** Angle of a touch around the centre, or null inside the dead zone. */
                        fun angleOf(p: Offset): Float? {
                            val nx = (p.x - cxPx) / rxPx
                            val ny = (p.y - cyPx) / ryPx
                            return if (hypot(nx, ny) < DEAD_ZONE) null else atan2(ny, nx)
                        }

                        var last: Float? = null
                        var clockwise = 0f
                        detectDragGestures(
                            onDragStart = { position ->
                                hint.poke()
                                dragging = true
                                last = angleOf(position)
                                clockwise = 0f
                            },
                            onDragEnd = { dragging = false; last = null; hint.poke() },
                            onDragCancel = { dragging = false; last = null; hint.poke() },
                            onDrag = { change, _ ->
                                val angle = angleOf(change.position)
                                val previous = last
                                last = angle
                                if (angle == null || previous == null || currentDone) return@detectDragGestures

                                // Change in angle since the last event, unwrapped across ±180°
                                var delta = angle - previous
                                if (delta > PI) delta -= TWO_PI
                                if (delta < -PI) delta += TWO_PI

                                // y points down, so anti-clockwise on screen is a falling angle
                                if (delta < 0f) {
                                    clockwise = 0f
                                    wrongWay = false
                                    lap += -delta
                                    while (lap >= TWO_PI) {
                                        lap -= TWO_PI
                                        feedback.play()
                                        scope.launch { pop.play() }
                                        currentOnStep()
                                    }
                                } else {
                                    clockwise += delta
                                    if (clockwise > WRONG_WAY) wrongWay = true
                                }
                            }
                        )
                    }
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    // Dotted track
                    drawOval(
                        color = Color.White,
                        topLeft = Offset(cxPx - rxPx, cyPx - ryPx),
                        size = Size(rxPx * 2, ryPx * 2),
                        style = Stroke(
                            width = 6.dp.toPx(), cap = StrokeCap.Round,
                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(1f, 16.dp.toPx()))
                        )
                    )
                    // Gold trail: this lap so far, from the start marker round anti-clockwise
                    if (lap > 0f) {
                        val trail = Path()
                        val steps = (lap / TWO_PI * 96).toInt().coerceAtLeast(1)
                        for (i in 0..steps) {
                            val a = START - lap * i / steps
                            val x = cxPx + rxPx * cos(a)
                            val y = cyPx + ryPx * sin(a)
                            if (i == 0) trail.moveTo(x, y) else trail.lineTo(x, y)
                        }
                        drawPath(trail, interactionGold, style = Stroke(9.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round))
                    }
                    // Start and finish line of a lap
                    val startAt = Offset(cxPx + rxPx * cos(START), cyPx + ryPx * sin(START))
                    drawCircle(interactionGold, 9.dp.toPx(), startAt)
                    drawCircle(Color.White, 4.dp.toPx(), startAt)
                }

                // Footstep marker, at how far round this lap has got
                val markerAngle = START - lap
                Box(
                    modifier = Modifier
                        .offset(
                            x = cx + rx * cos(markerAngle) - MARKER / 2,
                            y = cy + ry * sin(markerAngle) - MARKER / 2
                        )
                        .size(MARKER)
                        .scale(pop.scale.value)
                        .shadow(6.dp, CircleShape)
                        .background(Color.White, CircleShape),
                    contentAlignment = androidx.compose.ui.Alignment.Center
                ) {
                    FootstepsSprite()
                }

                // Wrong way: a gentle arrow in the middle, showing which way to go
                if (wrongWay) {
                    Icon(
                        Icons.Rounded.RotateLeft, contentDescription = "Go the other way", tint = interactionBlue,
                        modifier = Modifier
                            .offset(x = cx - 30.dp, y = cy - 30.dp)
                            .size(60.dp)
                            .shadow(4.dp, CircleShape)
                            .background(Color.White, CircleShape)
                    )
                }

                // Idle hint: the pointer hand goes round the track the right way
                if (hint.visible && !dragging && !done) {
                    val turn by rememberInfiniteTransition(label = "circleHint").animateFloat(
                        initialValue = 0f,
                        targetValue = TWO_PI,
                        animationSpec = infiniteRepeatable(tween(3200, easing = LinearEasing), RepeatMode.Restart),
                        label = "circleHintAngle"
                    )
                    val a = START - turn
                    HintHandIcon(Modifier.offset(x = cx + rx * cos(a) - 24.dp, y = cy + ry * sin(a) - 24.dp))
                }
            }

            InteractionCounter(count, repeat, alifbaFont)
        }
}

/** A pair of footprints: two soles, each with a heel. Drawn, so it is the same on iOS. */
@Composable
internal fun FootstepsSprite() {
    Canvas(modifier = Modifier.size(36.dp).rotate(-20f)) {
        val w = size.width
        val h = size.height
        fun foot(x: Float, y: Float) {
            drawOval(interactionGold, topLeft = Offset(x, y), size = Size(w * 0.3f, h * 0.42f))
            drawCircle(interactionGold, w * 0.11f, Offset(x + w * 0.15f, y + h * 0.56f))
        }
        foot(w * 0.14f, h * 0.02f)
        foot(w * 0.56f, h * 0.3f)
    }
}
