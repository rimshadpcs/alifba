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
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin

/**
 * The "trace" step with path "loop": tawaf, seen from above. The whole screen becomes the white
 * floor round the Kaaba, the Kaaba is a square in the middle, and a dotted circle on the floor
 * is the path. The child drags a footstep marker round it ANTI-CLOCKWISE (so the Kaaba stays on
 * their left). A lap starts and ends on the side facing [start] from [center] (the Black Stone
 * corner). Looking down means the finger moves over the ground, not through the sky.
 *
 * The view is drawn here until real art arrives (a top-down scene; see the style guide).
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

private val matafFloor = Color(0xFFF1EEE6)
private val matafPaving = Color(0xFFE2DCCF)
private val matafShadow = Color(0x33000000)
private val matafSilver = Color(0xFFD5D9E0)
private val matafTrack = Color(0xFF9A958C)
private val kaabaBlack = Color(0xFF1F1F24)
private val kaabaRoof = Color(0xFF2E2E36)
private val pilgrimHead = Color(0xFFE3C99A)
/** Other pilgrims on the floor, and the rings they walk on (as shares of the path's radius; the path itself is 1) */
private const val PILGRIMS = 14
private val PILGRIM_RINGS = listOf(0.66f, 1.22f, 0.8f, 1.38f)

@Composable
internal fun TraceLoopStep(
    center: JourneyAnchor,
    start: JourneyAnchor,
    count: Int,
    repeat: Int,
    topInset: Dp,
    bottomInset: Dp,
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
        /** All the anti-clockwise turning done in this step, in radians: the other pilgrims walk by it */
        var turned by remember { mutableFloatStateOf(0f) }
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
            // The path is a circle in the middle of the room left by the top buttons and the
            // two-line dialog (the title is hidden while tracing, as it is while throwing)
            val top = topInset + ThrowLayout.TOP_CLEAR
            val bottom = height - bottomInset - ThrowLayout.BOTTOM_CLEAR
            val cx = width / 2
            val cy = (top + bottom) / 2
            val ry = minOf((bottom - top) / 2 - MARKER / 2 - 4.dp, width * 0.3f).coerceAtLeast(MARKER)
            val rx = ry
            val density = LocalDensity.current
            val cxPx = with(density) { cx.toPx() }
            val cyPx = with(density) { cy.toPx() }
            val rxPx = with(density) { rx.toPx() }
            val ryPx = with(density) { ry.toPx() }
            // Where a lap starts and ends: the direction of the start place from the centre, in the
            // ellipse's own proportions (angles run clockwise from the right, y down)
            val START = atan2((frame.y(start) - frame.y(center)).value, (frame.x(start) - frame.x(center)).value)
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
                                    turned += -delta
                                    while (lap >= TWO_PI) {
                                        lap -= TWO_PI
                                        feedback.play(JourneyEffect.Click)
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
                    drawMataf(Offset(cxPx, cyPx), rxPx * 0.62f, rxPx * 0.55f, START)
                    // Other pilgrims, seen from above (white ihram, a head), walking round with the
                    // child: they only move when the child does, each at a pace of their own
                    for (i in 0 until PILGRIMS) {
                        val ring = PILGRIM_RINGS[i % PILGRIM_RINGS.size]
                        val angle = i * 2.4f - turned * (0.45f + 0.12f * (i % 4))
                        val at = Offset(cxPx + rxPx * ring * cos(angle), cyPx + ryPx * ring * sin(angle))
                        drawCircle(matafShadow, 8.dp.toPx(), at + Offset(1.5.dp.toPx(), 1.5.dp.toPx()))
                        drawCircle(Color.White, 7.dp.toPx(), at)
                        drawCircle(pilgrimHead, 3.5.dp.toPx(), at)
                    }
                    // Dotted track
                    drawOval(
                        color = matafTrack,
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

/**
 * The floor round the Kaaba, seen from above, filling the canvas: pale stone with rings of paving,
 * the Kaaba as a black square of [side] with its gold band, the Black Stone in the corner facing
 * [start] (an angle; 0 is right, y down), Hijr Isma'il as a low curved wall against the next wall
 * but one going round anti-clockwise, and Maqam Ibrahim as a small gold dot off the wall between.
 * Used by the tawaf trace and by a look-around step with view "top". iOS: drawMataf.
 */
internal fun DrawScope.drawMataf(centre: Offset, side: Float, ring: Float, start: Float) {
    drawRect(matafFloor)
    for (n in 1..7) drawCircle(matafPaving, ring * (1f + 0.82f * n), centre, style = Stroke(2.dp.toPx()))
    // The corner with the Black Stone, and the two corners after it going anti-clockwise
    val sx = if (cos(start) < 0f) -1f else 1f
    val sy = if (sin(start) < 0f) -1f else 1f
    val c0 = Offset(sx, sy)
    val c1 = Offset(sy, -sx)
    val c2 = Offset(-sx, -sy)
    val doorWall = (c0 + c1) / 2f
    val hijrWall = (c1 + c2) / 2f
    // Hijr Isma'il: half a ring, open towards the Kaaba's wall
    val hijrAt = centre + hijrWall * (side / 2)
    val facing = Math.toDegrees(atan2(hijrWall.y, hijrWall.x).toDouble()).toFloat()
    val reach = side * 0.42f
    drawArc(Color.White, facing - 90f, 180f, false, hijrAt - Offset(reach, reach), Size(reach * 2, reach * 2), style = Stroke(side * 0.09f))
    // The Kaaba: a black square with its gold band, a little lighter on top
    val corner = centre - Offset(side / 2, side / 2)
    drawRect(matafShadow, corner + Offset(side * 0.08f, side * 0.08f), Size(side, side))
    drawRect(kaabaBlack, corner, Size(side, side))
    drawRect(interactionGold, corner + Offset(side * 0.1f, side * 0.1f), Size(side * 0.8f, side * 0.8f), style = Stroke(side * 0.07f))
    drawRect(kaabaRoof, corner + Offset(side * 0.2f, side * 0.2f), Size(side * 0.6f, side * 0.6f))
    val stoneAt = centre + c0 * (side / 2)
    drawCircle(matafSilver, side * 0.14f, stoneAt)
    drawCircle(kaabaBlack, side * 0.08f, stoneAt)
    // Maqam Ibrahim, a little way off the wall with the door
    val maqamAt = centre + doorWall * (side / 2 + side * 0.4f) + (c0 - c1) * (side * 0.08f)
    drawCircle(matafShadow, side * 0.1f, maqamAt + Offset(side * 0.03f, side * 0.03f))
    drawCircle(interactionGold, side * 0.09f, maqamAt)
}
