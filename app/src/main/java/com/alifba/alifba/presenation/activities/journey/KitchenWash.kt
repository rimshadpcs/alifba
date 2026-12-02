package com.alifba.alifba.presenation.activities.journey

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.VectorConverter
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin

// ---------------------------------------------------------------------------------------------
// wash: the kitchen sink
// ---------------------------------------------------------------------------------------------

/**
 * Where the sink and its things are, in pixels, on a screen [width] by [height] with the kitchen's room from [top] to
 * [bottom] round [cx] ([dp] is one dp). The basin is set into the counter top right against the wall (the counter's
 * back edge is 57.4 % down the counter scene, drawn the screen's width wide and centred), as wide as the counter's
 * depth allows; the tap stands behind it against the wall, its gooseneck bending over the drain, with its lever on the
 * column. The item waits in a basket to the left (see WashStep); once clean it lies on a tea towel to the right.
 * iOS: SinkLayout.
 */
internal class SinkLayout(width: Float, height: Float, top: Float, bottom: Float, val cx: Float, dp: Float) {
    private val tall = bottom - top
    /** The counter's back edge, where it meets the wall */
    val counter = height / 2 + width * (9f / 16f) * (0.574f - 0.5f)
    /** The basin's width at its front */
    val b = minOf(width * 0.5f, tall * 1.45f, (bottom - counter - 6 * dp) / 0.2f).coerceAtLeast(120 * dp)
    val back = counter + 6 * dp
    val front = back + b * 0.2f
    /** The gooseneck's bend, and the tap's column */
    val r = b * 0.14f
    val fx = cx + 2 * r
    val column = minOf(back - top - r - 8 * dp, b * 0.5f).coerceAtLeast(b * 0.25f)
    val topY = back - b * 0.02f - column
    /** Where the water comes out, and where it lands */
    val nozzle = topY + column * 0.2f
    val floorY = back + (front - back) * 0.62f
    val pipe = b * 0.05f
    val item = minOf(b * 0.38f, tall * 0.42f)
    val towel = Offset(cx + b * 0.5f + item * 0.66f, front - item * 0.3f)
    val lever = Offset(fx, back - b * 0.02f - column * 0.42f)
    val leverLength = b * 0.13f
    /** Where a tap turns the water on or off: the whole tap and its lever, generously */
    val tapArea = Rect(cx - b * 0.1f, topY - r - pipe, fx + b * 0.22f, back + b * 0.03f)
    /** The water's top, where it leaves the nozzle */
    val waterTop = nozzle + pipe * 0.4f

    /** The item, centred at [at], is in the running water */
    fun underWater(at: Offset) = abs(at.x - cx) < item * 0.42f && at.y > waterTop + item * 0.15f && at.y < floorY + item * 0.1f
    /** The end of the lever, at [degrees] */
    fun leverEnd(degrees: Float): Offset {
        val a = degrees * PI.toFloat() / 180f
        return Offset(lever.x + leverLength * cos(a), lever.y + leverLength * sin(a))
    }
}

private val steel = Color(0xFFDCE3EC)
private val steelWall = Color(0xFF7F8A9C)
private val steelFloor = Color(0xFFAAB5C4)
private val chrome = Color(0xFFC9D2DE)
private val chromeEdge = Color(0xFF9AA6B8)
private val chromeShine = Color(0xFFF4F7FB)
private val water = Color(0xFFA8DBF5)
private val dirt = Color(0xFF8A6A44)

/** A trapezoid with rounded corners: its back edge [w0] either side of [cx] at [y0], its front edge [w1] at [y1] */
internal fun roundedTrapezoid(cx: Float, y0: Float, y1: Float, w0: Float, w1: Float, radius: Float): Path {
    val corners = listOf(Offset(cx - w0, y0), Offset(cx + w0, y0), Offset(cx + w1, y1), Offset(cx - w1, y1))
    return Path().apply {
        corners.forEachIndexed { i, p ->
            val before = corners[(i + 3) % 4]
            val after = corners[(i + 1) % 4]
            val a = (before - p).let { it / it.getDistance() } * radius
            val b = (after - p).let { it / it.getDistance() } * radius
            if (i == 0) moveTo(p.x + a.x, p.y + a.y) else lineTo(p.x + a.x, p.y + a.y)
            quadraticTo(p.x, p.y, p.x + b.x, p.y + b.y)
        }
        close()
    }
}

/**
 * The sink: its shadow on the counter, the steel rim, the basin's walls and floor, a pool of water round the drain
 * while it runs ([pool] 0 to 1, [ripple] going round), and the drain. iOS: drawSink.
 */
internal fun DrawScope.drawSink(k: SinkLayout, pool: Float, ripple: Float) {
    val b = k.b
    val depth = k.front - k.back
    drawPath(roundedTrapezoid(k.cx, k.back - b * 0.02f, k.front + b * 0.03f, b * 0.47f, b * 0.54f, b * 0.05f), Color.Black.copy(alpha = 0.16f))
    drawPath(roundedTrapezoid(k.cx, k.back - b * 0.03f, k.front + b * 0.012f, b * 0.47f, b * 0.53f, b * 0.05f), steel)
    drawPath(roundedTrapezoid(k.cx, k.back, k.front - b * 0.015f, b * 0.43f, b * 0.49f, b * 0.04f), steelWall)
    drawPath(roundedTrapezoid(k.cx, k.back + depth * 0.38f, k.front - b * 0.03f, b * 0.37f, b * 0.45f, b * 0.035f), steelFloor)
    if (pool > 0f) {
        drawOval(water.copy(alpha = 0.75f * pool), Offset(k.cx - b * 0.13f, k.floorY - b * 0.03f), Size(b * 0.26f, b * 0.06f))
        // Rings spreading from where the water lands
        for (n in 0 until 2) {
            val t = (ripple + n * 0.5f) % 1f
            val w = b * (0.05f + 0.1f * t)
            drawOval(Color.White.copy(alpha = 0.55f * (1 - t) * pool), Offset(k.cx - w, k.floorY - w * 0.25f), Size(w * 2, w * 0.5f), style = Stroke(1.5f * density))
        }
    }
    drawOval(Color(0xFFC9D1DC), Offset(k.cx - b * 0.045f, k.floorY - b * 0.016f), Size(b * 0.09f, b * 0.032f))
    drawOval(Color(0xFF5E6A7E), Offset(k.cx - b * 0.03f, k.floorY - b * 0.01f), Size(b * 0.06f, b * 0.02f))
    drawLine(Color.White.copy(alpha = 0.6f), Offset(k.cx - b * 0.49f, k.front + b * 0.004f), Offset(k.cx + b * 0.49f, k.front + b * 0.004f), strokeWidth = b * 0.006f)
}

/** The tap: a chrome column behind the basin bending over into a spout above the drain, and its lever at [lever] degrees (up when the water runs). iOS: drawTap. */
internal fun DrawScope.drawTap(k: SinkLayout, lever: Float) {
    val b = k.b
    val base = k.back - b * 0.02f
    drawOval(chromeEdge, Offset(k.fx - b * 0.06f, base - b * 0.02f), Size(b * 0.12f, b * 0.04f))
    val pipe = Path().apply {
        moveTo(k.fx, base)
        lineTo(k.fx, k.topY)
        // Over the top in a half circle, to the spout
        arcTo(Rect(k.cx, k.topY - k.r, k.fx, k.topY + k.r), 0f, -180f, false)
        lineTo(k.cx, k.nozzle)
    }
    drawPath(pipe, chromeEdge, style = Stroke(k.pipe + 3 * density, cap = StrokeCap.Round, join = StrokeJoin.Round))
    drawPath(pipe, chrome, style = Stroke(k.pipe, cap = StrokeCap.Round, join = StrokeJoin.Round))
    val shine = Path().apply {
        moveTo(k.fx - k.pipe * 0.18f, base - b * 0.03f)
        lineTo(k.fx - k.pipe * 0.18f, k.topY)
        arcTo(Rect(k.cx - k.pipe * 0.18f, k.topY - k.r - k.pipe * 0.12f, k.fx - k.pipe * 0.18f, k.topY + k.r - k.pipe * 0.12f), 0f, -150f, false)
    }
    drawPath(shine, chromeShine.copy(alpha = 0.85f), style = Stroke(k.pipe * 0.28f, cap = StrokeCap.Round))
    // The nozzle
    drawRoundRect(chromeEdge, Offset(k.cx - k.pipe * 0.75f, k.nozzle - k.pipe * 0.5f), Size(k.pipe * 1.5f, k.pipe * 0.95f), CornerRadius(k.pipe * 0.3f))
    // The lever: a chrome arm with a blue knob
    val end = k.leverEnd(lever)
    drawCircle(chromeEdge, k.pipe * 0.7f, k.lever)
    drawLine(chromeEdge, k.lever, end, strokeWidth = b * 0.034f + 3 * density, cap = StrokeCap.Round)
    drawLine(chrome, k.lever, end, strokeWidth = b * 0.034f, cap = StrokeCap.Round)
    drawCircle(Color(0xFF5BA8E8), b * 0.024f, end)
    drawCircle(Color.White.copy(alpha = 0.7f), b * 0.008f, end - Offset(b * 0.007f, b * 0.007f))
}

/** A folded tea towel lying on the counter, centred at [at] for an item [item] big: cream, with two blue stripes at each end. iOS: drawTeaTowel. */
internal fun DrawScope.drawTeaTowel(at: Offset, item: Float) {
    val tw = item * 0.6f
    val th = item * 0.2f
    val y = at.y + item * 0.22f
    val lean = th * 0.35f
    fun q(fx: Float, fy: Float) = Offset(at.x - tw + 2 * tw * fx + lean * (1 - 2 * fy), y - th + 2 * th * fy)
    fun quad(a: Offset, b: Offset, c: Offset, d: Offset) = Path().apply { moveTo(a.x, a.y); lineTo(b.x, b.y); lineTo(c.x, c.y); lineTo(d.x, d.y); close() }
    drawPath(quad(q(0f, 1f), q(1f, 1f), q(1f, 1.18f), q(0f, 1.18f)), Color(0xFFD9CDB4))
    drawPath(quad(q(0f, 0f), q(1f, 0f), q(1f, 1f), q(0f, 1f)), Color(0xFFFBF6EC))
    for (f in listOf(0.16f, 0.24f, 0.76f, 0.84f)) drawPath(quad(q(f - 0.025f, 0f), q(f + 0.025f, 0f), q(f + 0.025f, 1f), q(f - 0.025f, 1f)), Color(0xFF6FA8DC))
}

/** Where the dirt sits on an item's picture (as shares of it), so it is on the food and not round it */
private fun dirtSpots(sprite: String): List<Offset> = when (sprite) {
    "food_cucumber" -> {
        val a = -12f * PI.toFloat() / 180f
        listOf(-0.55f to 0.02f, -0.3f to -0.03f, -0.05f to 0.03f, 0.2f to -0.02f, 0.42f to 0.03f, 0.6f to -0.01f).map { (t, o) ->
            Offset(0.5f + 0.37f * t * cos(a) - o * sin(a) * 0.37f, 0.586f + 0.37f * t * sin(a) + o * cos(a) * 1.1f)
        }
    }
    "food_gourd" -> listOf(Offset(0.42f, 0.66f), Offset(0.58f, 0.72f), Offset(0.5f, 0.82f), Offset(0.38f, 0.79f), Offset(0.62f, 0.61f), Offset(0.5f, 0.47f))
    else -> List(6) { n -> Offset(0.5f + 0.16f * cos(n * 1.05f), 0.6f + 0.1f * sin(n * 1.05f)) }
}

/**
 * The item at [at] (its middle), [size] big, tilted by [tilt] degrees, with its dirt fading as [clean] goes 0 to 1. Its
 * picture's own shadow (drawn well below it) is cut off: it sits in the basket or on the towel, or is in the hand.
 * iOS: drawWashItem.
 */
private fun DrawScope.drawWashItem(sprite: String, at: Offset, size: Float, tilt: Float, clean: Float) {
    rotate(tilt, pivot = at) {
        val box = Rect(at.x - size / 2, at.y - size / 2, at.x + size / 2, at.y + size / 2)
        clipRect(box.left - size, box.top - size, box.right + size, box.top + size * foodFoot(sprite).first + 1f) { drawNamedSprite(sprite, box) }
        dirtSpots(sprite).forEachIndexed { i, p ->
            val a = ((1 - clean) * 1.5f - i * 0.08f).coerceIn(0f, 1f)
            if (a <= 0f) return@forEachIndexed
            val r = size * (0.035f + 0.012f * (i % 3))
            drawOval(dirt.copy(alpha = 0.8f * a), Offset(box.left + p.x * size - r, box.top + p.y * size - r * 0.75f), Size(2 * r, 1.5f * r))
        }
    }
}

/** How long the item takes to come clean held still under the water; rubbing it to and fro makes it quicker */
private const val WASH_STILL_SECONDS = 2.6f

/**
 * "wash": the Sunnah kitchen's sink. The item waits on the counter beside it, with dirt on it. Tapping the tap lifts
 * its lever and the water runs, splashing in a pool round the drain. The item is dragged under the water, which
 * splashes off it and runs down it; held there it comes clean, quicker when rubbed to and fro, its dirt fading. Once
 * clean it sparkles and goes to lie on a tea towel, and the lever waits to be tapped down: the water stops, so none is
 * wasted. Let go too soon and it goes back to the counter. [count] is the step's stage: 1 on, 2 clean, 3 off.
 * iOS: WashStep.
 */
@Composable
internal fun WashStep(step: JourneyStep.Wash, count: Int, topInset: Dp, bottomInset: Dp, onStage: (Int) -> Unit) {
    val feedback = rememberStepFeedback()
    val hint = rememberIdleHint()
    val haptics = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()
    val currentCount by rememberUpdatedState(count)
    val currentOnStage by rememberUpdatedState(onStage)
    val sprite = step.sprite.ifEmpty { "food_${step.item}" }
    val running = count == 1 || count == 2
    val lever by animateFloatAsState(if (running) -58f else -8f, spring(dampingRatio = 0.5f, stiffness = 500f), label = "lever")
    /** The water: 0 to 1 it falls from the nozzle to the basin as it is turned on; 1 to 2 its tail runs away as it is turned off */
    val flow = remember { Animatable(if (running) 1f else 0f) }
    LaunchedEffect(running) {
        if (running && flow.value < 1f) { flow.snapTo(0f); flow.animateTo(1f, tween(320, easing = LinearEasing)) }
        else if (!running && flow.value in 0.01f..1.99f) flow.animateTo(2f, tween(380, easing = LinearEasing))
    }
    val clock by rememberInfiniteTransition(label = "sink").animateFloat(0f, 1f, infiniteRepeatable(tween(700, easing = LinearEasing), RepeatMode.Restart), label = "sinkClock")
    var clean by remember { mutableFloatStateOf(if (count >= 2) 1f else 0f) }
    /** It has come clean (so it is only made clean once, and doesn't go back to the counter) */
    var washed by remember { mutableStateOf(count >= 2) }
    var dragging by remember { mutableStateOf(false) }
    var held by remember { mutableStateOf(false) }
    val tilt = remember { Animatable(0f) }
    val sparkle = remember { Animatable(if (count >= 2) 1f else 0f) }

    InteractionScene { width, height ->
        val room = KitchenRoom(width, height, topInset, bottomInset)
        val density = LocalDensity.current
        val k = with(density) { SinkLayout(width.toPx(), height.toPx(), room.top.toPx(), room.bottom.toPx(), room.cx.toPx(), density.density) }
        // The item waits in a basket on the counter to the left of the sink, with only its base inside
        val basket = with(density) {
            val item = k.item.toDp()
            val left = (k.cx - k.b * 0.5f).toDp() - item * 0.15f - item * 1.5f
            KitchenBasketLayout(1, left, bottom = k.front.toDp(), roomRight = left + item * 3, height = height, pieceSize = item)
        }
        val home = with(density) { basket.slot(0, sprite).let { (x, y) -> Offset(x.toPx(), y.toPx()) } }
        val pos = remember(k.b, k.cx) { Animatable(if (count >= 2) k.towel else home, Offset.VectorConverter) }

        /** Clean: a sparkle, and it goes to lie on the towel */
        fun cleaned() {
            if (currentCount != 1 || washed) return
            washed = true
            clean = 1f
            held = false
            feedback.play(JourneyEffect.Sparkle)
            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
            currentOnStage(2)
            scope.launch { tilt.animateTo(0f) }
            scope.launch { sparkle.snapTo(0f); sparkle.animateTo(1f, tween(900)) }
            scope.launch { pos.animateTo(k.towel, spring(dampingRatio = 0.7f, stiffness = 220f)) }
        }
        // Held under the running water, it comes clean as time goes
        LaunchedEffect(held, k.b) {
            if (!held) return@LaunchedEffect
            var last = 0L
            while (held && currentCount == 1) {
                withFrameNanos { t ->
                    if (last != 0L && k.underWater(pos.value)) clean = (clean + (t - last) / 1e9f / WASH_STILL_SECONDS).coerceAtMost(1f)
                    last = t
                }
                if (clean >= 1f) cleaned()
            }
        }

        Box(
            Modifier
                .fillMaxSize()
                .pointerInput(k.b, k.cx) {
                    detectTapGestures { p ->
                        hint.poke()
                        if (!k.tapArea.contains(p)) return@detectTapGestures
                        when (currentCount) {
                            0 -> { feedback.play(JourneyEffect.Pour); haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove); currentOnStage(1) }
                            2 -> { feedback.play(JourneyEffect.Click); haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove); currentOnStage(3) }
                        }
                    }
                }
                .pointerInput(k.b, k.cx) {
                    detectDragGestures(
                        onDragStart = { p ->
                            hint.poke()
                            // Only once the water runs, and only the item itself
                            dragging = currentCount == 1 && (p - pos.value).getDistance() < k.item * 0.7f
                            held = dragging
                        },
                        onDragEnd = {
                            dragging = false; held = false; hint.poke()
                            // Not clean yet: back to the counter
                            if (currentCount == 1 && !washed) {
                                scope.launch { tilt.animateTo(0f) }
                                scope.launch { pos.animateTo(home, spring(dampingRatio = 0.65f, stiffness = 300f)) }
                            }
                        },
                        onDragCancel = { dragging = false; held = false; if (currentCount == 1 && !washed) scope.launch { pos.animateTo(home) } },
                        onDrag = { change, amount ->
                            if (!dragging || currentCount != 1 || washed) return@detectDragGestures
                            change.consume()
                            scope.launch { pos.snapTo(pos.value + amount) }
                            // It rocks as it is rubbed to and fro, and rubbing under the water cleans it quicker
                            scope.launch { tilt.animateTo((amount.x * 1.6f).coerceIn(-14f, 14f), tween(90)) }
                            if (k.underWater(pos.value)) {
                                clean = (clean + amount.getDistance() / (k.item * 5f)).coerceAtMost(1f)
                                if (clean >= 1f) cleaned()
                            }
                        }
                    )
                }
        ) {
            Canvas(Modifier.fillMaxSize()) {
                val at = pos.value
                val f = flow.value
                val streaming = f > 0f && f < 2f
                // The water reaches the basin once it has fallen all the way, and drains away when turned off
                drawSink(k, pool = if (f <= 1f) ((f - 0.85f) / 0.15f).coerceIn(0f, 1f) else (2f - f), ripple = clock)
                drawTeaTowel(k.towel, k.item)
                drawTap(k, lever)
                // The stream: from the nozzle down to the drain, or to the item held in it
                val under = streaming && count == 1 && k.underWater(at)
                val itemTop = at.y - k.item * 0.1f
                if (streaming) {
                    val fall = k.floorY - k.waterTop
                    val start = k.waterTop + fall * (f - 1f).coerceAtLeast(0f)
                    var end = k.waterTop + fall * f.coerceAtMost(1f)
                    if (under) end = minOf(end, itemTop)
                    if (end > start) {
                        val w = k.pipe * 0.62f
                        val x = k.cx + sin(clock * 2 * PI.toFloat()) * k.pipe * 0.04f
                        drawRoundRect(water.copy(alpha = 0.9f), Offset(x - w / 2, start), Size(w, end - start), CornerRadius(w / 2))
                        drawLine(Color.White.copy(alpha = 0.65f), Offset(x - w * 0.15f, start + w * 0.4f), Offset(x - w * 0.15f, end - w * 0.4f), strokeWidth = w * 0.22f, cap = StrokeCap.Round)
                    }
                }
                // In the basket, the basket's front goes over it; in the hand or on its way to the towel, it goes over the basket
                drawBasketBack(basket)
                val inBasket = !dragging && !washed
                if (!inBasket) drawBasketFront(basket)
                if (washed && (at - k.towel).getDistance() < k.item * 0.3f) {
                    // Sitting on the towel: its own soft shadow there
                    val (foot, l, r) = foodFoot(sprite)
                    val y = at.y + k.item * (foot - 0.5f)
                    drawOval(Color(0xFF462808).copy(alpha = 0.18f), Offset(at.x + k.item * (l - 0.5f - 0.02f), y - k.item * 0.03f), Size(k.item * (r - l + 0.04f), k.item * 0.06f))
                }
                drawWashItem(sprite, at, k.item, tilt.value, clean)
                if (inBasket) drawBasketFront(basket)
                if (under) {
                    // Water splashing off the item, and running down off it into the basin
                    for (n in 0 until 10) {
                        val t = (clock + n * 0.1f) % 1f
                        val side = if (n % 2 == 0) -1f else 1f
                        val spread = k.item * (0.12f + 0.05f * (n % 3)) * t
                        val p = Offset(k.cx + side * spread * 1.6f, itemTop - k.item * 0.12f * sin(PI.toFloat() * t) + k.item * 0.06f * t)
                        drawOval(water.copy(alpha = 1f - t), Offset(p.x - k.pipe * 0.12f, p.y - k.pipe * 0.16f), Size(k.pipe * 0.24f, k.pipe * 0.32f))
                    }
                    for ((dx, w) in listOf(-0.12f to 0.3f, 0.15f to 0.22f)) {
                        val x = at.x + k.item * dx
                        if (k.floorY > at.y + k.item * 0.15f)
                            drawLine(water.copy(alpha = 0.8f), Offset(x, at.y + k.item * 0.15f), Offset(x, k.floorY), strokeWidth = k.pipe * w, cap = StrokeCap.Round)
                    }
                }
                // Clean: little stars round it
                if (sparkle.value in 0.001f..0.999f) {
                    val t = sparkle.value
                    for (n in 0 until 6) {
                        val a = n * PI.toFloat() / 3f + 0.4f
                        val c = at + Offset(cos(a), sin(a)) * (k.item * (0.45f + 0.25f * t))
                        val r = k.item * 0.06f * (1 - t * 0.6f)
                        val star = Path().apply {
                            moveTo(c.x, c.y - r); quadraticTo(c.x, c.y, c.x + r, c.y); quadraticTo(c.x, c.y, c.x, c.y + r)
                            quadraticTo(c.x, c.y, c.x - r, c.y); quadraticTo(c.x, c.y, c.x, c.y - r); close()
                        }
                        drawPath(star, interactionGold.copy(alpha = 1f - t))
                    }
                }
            }
            if (hint.visible && count < 3 && !dragging) {
                val move by rememberInfiniteTransition(label = "washHint").animateFloat(0f, 1f, infiniteRepeatable(tween(1500, easing = FastOutSlowInEasing), RepeatMode.Restart), label = "washHintMove")
                val at = if (count == 1) {
                    val to = Offset(k.cx, k.waterTop + k.item * 0.6f)
                    home + (to - home) * move
                } else k.leverEnd(lever)
                with(density) { HintHandIcon(Modifier.offset((at.x - 24.dp.toPx()).toDp(), (at.y - 14.dp.toPx()).toDp())) }
            }
        }
    }
}
