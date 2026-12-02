package com.alifba.alifba.presenation.activities.voyage

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.Icon
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.alifba.alifba.presenation.activities.activityInk
import com.alifba.alifba.presenation.activities.journey.HintHandIcon
import com.alifba.alifba.presenation.activities.journey.JourneyEffect
import com.alifba.alifba.presenation.activities.journey.JourneySounds
import com.alifba.alifba.presenation.activities.safari.safariGold
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.roundToInt
import kotlin.math.sin

// The wonders' actions, played in the scene over the route while the card steps aside. Some play by
// themselves; the others wait for the child (a swipe, taps, a finger following, the lantern). Each
// calls onDone when it has finished, and the card comes back with the action's text. iOS:
// VoyageActions.swift, the same timings and shapes.

/** How long the actions that play by themselves take */
private const val PLAY_MS = 2800
/** How far a swipe must go, and how close a finger must stay to the fish it follows */
private val SWIPE = 70.dp
private val FOLLOW_NEAR = 80.dp

private fun easeOutBack(t: Float): Float {
    val c = 1.70158f
    val x = t - 1f
    return 1f + (c + 1f) * x * x * x + c * x * x
}

private val waterBlue = Color(0xFF6FB3E0)

/**
 * The action of [w], centred where it stands ([at], screen pixels). [unit] is the screen's height and [screenW]
 * its width; [waterY] the waterline; [lantern] where the lantern is (for the deep). While it waits for the child, a
 * close button next to the prompt calls [onCancel], so a child is never stuck in an action.
 */
@Composable
internal fun VoyageActionLayer(w: VoyageWonder, at: Offset, unit: Float, screenW: Float, waterY: Float, lantern: Offset, alifbaFont: FontFamily, onCancel: () -> Unit, onDone: () -> Unit) {
    val scope = rememberCoroutineScope()
    val currentOnDone by rememberUpdatedState(onDone)
    val t = remember { Animatable(0f) }
    /** Waiting for the child: a swipe, the shells, the fish, the light */
    var waiting by remember { mutableStateOf(w.action.type in INTERACTIVE) }
    var opened by remember { mutableStateOf(setOf<Int>()) }
    var follow by remember { mutableFloatStateOf(0f) }
    var light by remember { mutableStateOf(lantern) }
    var lit by remember { mutableStateOf(setOf<Int>()) }
    val size = unit * layerSize(w.layer)
    val density = LocalDensity.current
    val swipePx = with(density) { SWIPE.toPx() }
    val nearPx = with(density) { FOLLOW_NEAR.toPx() }

    suspend fun play(ms: Int) {
        t.snapTo(0f)
        t.animateTo(1f, tween(ms, easing = LinearEasing))
        delay(250)
        currentOnDone()
    }
    LaunchedEffect(w.id) {
        when (w.action.type) {
            "tap-bloom", "rain", "springs", "tap-flow", "tap", "two-seas", "ink" -> {
                JourneySounds.play(if (w.action.type == "tap") JourneyEffect.Sparkle else JourneyEffect.Pour)
                play(if (w.action.type == "ink") 3600 else if (w.action.type == "two-seas") 3600 else PLAY_MS)
            }
        }
    }
    fun go(ms: Int) {
        if (!waiting) return
        waiting = false
        JourneySounds.play(JourneyEffect.Sparkle)
        scope.launch { play(ms) }
    }

    // What the child touches always stays on screen, even when the wonder is near an edge: the shells and the
    // creatures gather round a middle pulled in from the edges
    val cx = at.x.coerceIn(minOf(size * 1.8f, screenW / 2f), maxOf(screenW - size * 1.8f, screenW / 2f))
    // Shells along the seabed: where each is, for the taps
    val shells = listOf(-1.1f, 0f, 1.1f).map { k -> Offset(cx + size * k, unit * 0.86f) }
    // The fish's path, for following: it slips away in waves towards the roomier side of the screen, never off it
    val margin = size * 0.6f
    val followDir = if (screenW - margin - at.x >= at.x - margin) 1f else -1f
    val followRun = (if (followDir > 0f) screenW - margin - at.x else at.x - margin).coerceIn(size, screenW * 0.6f)
    fun fishAt(s: Float) = Offset(at.x + followDir * s * followRun, at.y + sin(s * 2f * PI.toFloat()) * unit * 0.08f)
    // The glowing creatures in the deep, around the wonder
    val creatures = listOf(Offset(cx - size * 1.3f, at.y - size * 0.4f), Offset(cx + size * 1.4f, at.y - size * 0.2f), Offset(cx + size * 0.1f, at.y + size * 0.9f))

    Box(
        Modifier
            .fillMaxSize()
            .pointerInput(w.id) {
                when (w.action.type) {
                    "wind", "split" -> {
                        var travel = Offset.Zero
                        detectDragGestures(onDragStart = { travel = Offset.Zero }) { change, amount ->
                            change.consume()
                            travel += amount
                            if (hypot(travel.x, travel.y) > swipePx) go(if (w.action.type == "wind") 2600 else 2800)
                        }
                    }
                    "open-shells" -> detectTapGestures { p ->
                        val i = shells.indexOfFirst { hypot(it.x - p.x, it.y - p.y) < size * 0.6f }
                        if (i >= 0 && i !in opened) {
                            opened = opened + i
                            JourneySounds.play(JourneyEffect.Twinkle)
                            if (opened.size == shells.size) go(1200)
                        }
                    }
                    "follow" -> detectDragGestures { change, amount ->
                        change.consume()
                        val fish = fishAt(follow)
                        // The fish only moves on while the finger is with it
                        if (waiting && hypot(change.position.x - fish.x, change.position.y - fish.y) < nearPx) {
                            follow = (follow + ((amount.x * followDir).coerceAtLeast(0f) + abs(amount.y) * 0.3f) / followRun).coerceAtMost(1f)
                            if (follow >= 1f) go(1400)
                        }
                    }
                    "lantern" -> detectDragGestures { change, _ ->
                        change.consume()
                        light = change.position
                        creatures.forEachIndexed { i, c ->
                            if (i !in lit && hypot(c.x - light.x, c.y - light.y) < unit * LIGHT * 0.7f) {
                                lit = lit + i
                                JourneySounds.play(JourneyEffect.Twinkle)
                                if (lit.size == creatures.size) go(1400)
                            }
                        }
                    }
                }
            }
    ) {
        val p = t.value
        Canvas(Modifier.fillMaxSize()) {
            when (w.action.type) {
                "tap-bloom" -> bloom(at, size, p, waterY)
                "rain" -> rain(at, size, p, waterY)
                "springs" -> springs(at, size, p, waterY)
                "tap-flow" -> flow(w, at, size, p, waterY)
                "tap" -> hop(w, at, size, p)
                "wind" -> wind(w, at, size, if (waiting) 0f else p)
                "split" -> split(at, size, if (waiting) 0f else p, waterY)
                "open-shells" -> openShells(w, at, size, shells, opened, if (waiting) 0f else p)
                "two-seas" -> twoSeas(at, size, p, waterY)
                "follow" -> followFish(fishAt(follow), size, if (waiting) 0f else p, followDir)
                "lantern" -> deepLight(w, at, size, creatures, lit, light, unit, waterY)
                "ink" -> ink(at, size, p, waterY, unit)
            }
        }
        // While it waits: what to do, and a hand showing how
        if (waiting) {
            // The prompt, and a close button beside it: back to the card, to try again later
            Row(Modifier.align(Alignment.TopCenter).padding(top = 70.dp), verticalAlignment = Alignment.CenterVertically) {
                Text(
                    w.action.prompt, fontFamily = alifbaFont, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = activityInk,
                    modifier = Modifier.shadow(4.dp, CircleShape).background(Color.White, CircleShape).padding(horizontal = 18.dp, vertical = 8.dp)
                )
                Spacer(Modifier.width(10.dp))
                Box(
                    Modifier
                        .size(40.dp)
                        .shadow(4.dp, CircleShape)
                        .background(activityInk, CircleShape)
                        .clickable(onClickLabel = "Close") { JourneySounds.play(JourneyEffect.Click); onCancel() },
                    contentAlignment = Alignment.Center
                ) { Icon(Icons.Rounded.Close, contentDescription = "Close", tint = Color.White, modifier = Modifier.size(22.dp)) }
            }
            val sweep by androidx.compose.animation.core.rememberInfiniteTransition(label = "voyageHint").animateFloat(
                0f, 1f, androidx.compose.animation.core.infiniteRepeatable(tween(1400, easing = FastOutSlowInEasing)), label = "voyageSweep"
            )
            val hand = when (w.action.type) {
                "wind" -> at + Offset(size * 0.8f * sweep - size * 0.4f, 0f)
                "split" -> at + Offset(0f, -size * 0.3f + size * 0.6f * sweep)
                "open-shells" -> shells.firstOrNull { shells.indexOf(it) !in opened } ?: at
                "follow" -> fishAt(follow)
                "lantern" -> creatures.firstOrNull { creatures.indexOf(it) !in lit } ?: at
                else -> at
            }
            HintHandIcon(Modifier.offset { IntOffset((hand.x - 24.dp.toPx()).roundToInt(), (hand.y + size * 0.2f).roundToInt()) })
        }
    }
}

private val INTERACTIVE = setOf("wind", "split", "open-shells", "follow", "lantern")

/** tap-bloom: the shore fills with flowers, a tree, a rabbit and a bird, one after another, on fresh green */
private fun DrawScope.bloom(at: Offset, size: Float, p: Float, waterY: Float) {
    val green = (p * 1.6f).coerceAtMost(1f)
    drawOval(Color(0xFF7FC060).copy(alpha = 0.9f), Offset(at.x - size * 2.6f * green, waterY - size * 0.22f), Size(size * 5.2f * green, size * 0.3f))
    val things = listOf("water_flowers" to -2.1f, "water_tree" to -1.1f, "water_rabbit" to 0.9f, "water_flowers" to 1.9f, "water_flowers" to -0.1f)
    things.forEachIndexed { i, (name, dx) ->
        val k = ((p - 0.1f - i * 0.12f) / 0.35f).coerceIn(0f, 1f)
        if (k <= 0f) return@forEachIndexed
        val s = size * (if (name == "water_tree") 1.2f else 0.8f) * easeOutBack(k)
        drawArt(name, Rect(Offset(at.x + size * dx - s / 2, waterY - s * 0.92f), Size(s, s)))
    }
    // The bird flies up over it all
    val b = ((p - 0.5f) / 0.5f).coerceIn(0f, 1f)
    if (b > 0f) drawArt("water_bird", Rect(Offset(at.x - size * 0.4f + size * 1.4f * b, waterY - size * (1.0f + 1.2f * b)), Size(size * 0.6f, size * 0.6f)), alpha = 1f - b * 0.3f)
}

/** rain: grey clouds gather over the shore, rain falls, and the dry land turns green */
private fun DrawScope.rain(at: Offset, size: Float, p: Float, waterY: Float) {
    val gather = (p / 0.3f).coerceIn(0f, 1f)
    listOf(-1.2f, 0f, 1.2f).forEachIndexed { i, dx ->
        val x = at.x + size * dx * (0.5f + 0.5f * gather)
        drawArt("water_rain", Rect(Offset(x - size * 0.7f, at.y - size * 0.6f + i % 2 * size * 0.1f), Size(size * 1.4f, size * 1.0f)), alpha = gather)
    }
    if (p > 0.25f) for (k in 0 until 36) {
        val f = ((p * 3f + k * 0.137f) % 1f)
        val x = at.x + size * (-1.8f + 3.6f * ((k * 53) % 36) / 36f)
        val y = at.y + size * 0.2f + (waterY - at.y) * f
        drawLine(waterBlue.copy(alpha = 0.85f), Offset(x, y), Offset(x - size * 0.02f, y + size * 0.1f), strokeWidth = size * 0.025f, cap = StrokeCap.Round)
    }
    // The land below turns green
    val g = ((p - 0.45f) / 0.5f).coerceIn(0f, 1f)
    drawOval(Color(0xFF7FC060).copy(alpha = g), Offset(at.x - size * 2.2f, waterY - size * 0.24f), Size(size * 4.4f, size * 0.3f))
    if (g > 0.3f) listOf(-1.4f, -0.4f, 0.7f, 1.6f).forEachIndexed { i, dx ->
        val s = size * 0.55f * ((g - 0.3f) / 0.7f) * (0.8f + 0.2f * (i % 2))
        drawArt(if (i % 2 == 0) "water_flowers" else "water_tree", Rect(Offset(at.x + size * dx - s / 2, waterY - s * 0.95f), Size(s, s)))
    }
}

/** springs: the staff strikes the rock on its own, and twelve streams pour down the cliff */
private fun DrawScope.springs(at: Offset, size: Float, p: Float, waterY: Float) {
    drawArt("water_rock", Rect(Offset(at.x - size / 2, at.y - size / 2), Size(size, size)))
    // The staff swings down and strikes, then lifts away
    val swing = when { p < 0.25f -> p / 0.25f; p < 0.4f -> 1f; else -> 1f - ((p - 0.4f) / 0.2f).coerceIn(0f, 1f) }
    val staffAlpha = if (p < 0.6f) 1f else 1f - ((p - 0.6f) / 0.1f).coerceIn(0f, 1f)
    if (staffAlpha > 0f) rotate(-50f + 50f * swing, Offset(at.x + size * 0.6f, at.y + size * 0.3f)) {
        drawArt("water_staff", Rect(Offset(at.x + size * 0.1f, at.y - size * 0.9f), Size(size, size * 1.2f)), staffAlpha)
    }
    if (p in 0.25f..0.45f) for (k in 0 until 6) sparkle(at + Offset(cos(k * 1.05f) * size * 0.35f, sin(k * 1.05f) * size * 0.25f), size * 0.04f, Color.White)
    // Twelve streams, one after another, from the rock's face down to the sea
    for (k in 0 until 12) {
        val start = 0.35f + k * 0.035f
        val f = ((p - start) / 0.25f).coerceIn(0f, 1f)
        if (f <= 0f) continue
        val x0 = at.x - size * 0.42f + size * 0.84f * k / 11f
        val y0 = at.y - size * 0.1f + abs(k - 5.5f) * size * 0.03f
        val y1 = y0 + (waterY + size * 0.05f - y0) * f
        val path = Path().apply { moveTo(x0, y0); quadraticBezierTo(x0 + size * 0.06f, (y0 + y1) / 2, x0 + size * 0.02f, y1) }
        drawPath(path, waterBlue, style = Stroke(size * 0.035f, cap = StrokeCap.Round))
        drawPath(path, Color.White.copy(alpha = 0.6f), style = Stroke(size * 0.012f, cap = StrokeCap.Round))
        if (f >= 1f) drawCircle(Color.White.copy(alpha = 0.6f), size * 0.04f, Offset(x0 + size * 0.02f, waterY + size * 0.05f))
    }
}

/** tap-flow: a little stream of fresh water appears from the ground and runs down to the sea */
private fun DrawScope.flow(w: VoyageWonder, at: Offset, size: Float, p: Float, waterY: Float) {
    drawArt(w.sprite, Rect(Offset(at.x - size / 2, at.y - size / 2), Size(size, size)))
    val f = (p / 0.8f).coerceIn(0f, 1f)
    val from = Offset(at.x - size * 0.1f, at.y + size * 0.36f)
    val to = Offset(at.x + size * 0.9f, waterY + size * 0.05f)
    val path = Path()
    val steps = 24
    for (k in 0..(steps * f).toInt()) {
        val s = k / steps.toFloat()
        val pt = Offset(from.x + (to.x - from.x) * s + sin(s * 7f) * size * 0.06f, from.y + (to.y - from.y) * s)
        if (k == 0) path.moveTo(pt.x, pt.y) else path.lineTo(pt.x, pt.y)
    }
    drawPath(path, waterBlue, style = Stroke(size * 0.07f, cap = StrokeCap.Round))
    drawPath(path, Color.White.copy(alpha = 0.55f), style = Stroke(size * 0.02f, cap = StrokeCap.Round))
    // A spring bubbling up where it starts
    for (k in 0 until 4) {
        val b = ((p * 2.5f + k * 0.25f) % 1f)
        drawCircle(Color.White.copy(alpha = (1f - b) * 0.8f), size * (0.02f + 0.03f * b), from + Offset(size * 0.05f * (k - 1.5f), -size * 0.15f * b))
    }
    if (p > 0.7f) sparkle(from + Offset(0f, -size * 0.2f), size * 0.05f, safariGold, (p - 0.7f) / 0.3f)
}

/** tap: the wonder hops twice with a squash, sparkles all round; the whale swims a loop and spouts */
private fun DrawScope.hop(w: VoyageWonder, at: Offset, size: Float, p: Float) {
    val whale = w.id == "whale"
    val jump = abs(sin(p * 2f * PI.toFloat())) * size * (if (whale) 0.15f else 0.3f)
    val squash = 1f + 0.08f * sin(p * 4f * PI.toFloat())
    val dx = if (whale) sin(p * 2f * PI.toFloat()) * size * 0.6f else 0f
    withTransform({ scale(squash, 2f - squash, at) }) {
        drawArt(w.sprite, Rect(Offset(at.x - size / 2 + dx, at.y - size / 2 - jump), Size(size, size)))
    }
    if (whale && p > 0.3f) for (k in 0 until 5) {
        val b = ((p * 2f + k * 0.2f) % 1f)
        drawCircle(Color.White.copy(alpha = 1f - b), size * 0.04f, Offset(at.x + dx - size * 0.1f + (k - 2) * size * 0.05f, at.y - size * 0.4f - b * size * 0.5f))
    }
    for (k in 0 until 6) {
        val a = p * 4f + k * (2f * PI.toFloat() / 6f)
        sparkle(at + Offset(cos(a) * size * 0.75f, sin(a) * size * 0.55f), size * 0.045f, safariGold, sin(p * PI.toFloat()))
    }
}

/** wind: a swipe fills the sails with wind, and the ships glide off to the right */
private fun DrawScope.wind(w: VoyageWonder, at: Offset, size: Float, p: Float) {
    val go = (p * p) * size * 4f
    val lean = if (p > 0f) 6f * sin(minOf(p * 4f, 1f) * PI.toFloat() / 2f) else 0f
    rotate(lean, at) { drawArt(w.sprite, Rect(Offset(at.x - size / 2 + go, at.y - size / 2), Size(size, size)), alpha = 1f - (p - 0.75f).coerceAtLeast(0f) * 4f) }
    if (p > 0f) for (k in 0 until 6) {
        val f = ((p * 2.5f + k / 6f) % 1f)
        val y = at.y - size * 0.45f + k * size * 0.14f
        val x = at.x - size * 1.4f + f * size * 3f
        drawLine(Color.White.copy(alpha = 0.8f * (1f - f)), Offset(x, y), Offset(x + size * 0.45f, y - size * 0.03f), strokeWidth = size * 0.02f, cap = StrokeCap.Round)
    }
}

/** split: a swipe opens the sea into two walls of water on the horizon, with a dry path between */
private fun DrawScope.split(at: Offset, size: Float, p: Float, waterY: Float) {
    val rise = (p / 0.6f).coerceIn(0f, 1f)
    val apart = size * (0.15f + 0.55f * ((p - 0.2f) / 0.6f).coerceIn(0f, 1f))
    val tall = size * 1.4f * easeOutBack(rise)
    val wallW = size * 0.7f
    // The dry path, then the two walls standing up on either side of it
    drawPath(Path().apply { moveTo(at.x - apart * 0.6f, waterY + 6f); lineTo(at.x + apart * 0.6f, waterY + 6f); lineTo(at.x + apart * 0.2f, waterY - size * 0.05f); lineTo(at.x - apart * 0.2f, waterY - size * 0.05f); close() }, Color(0xFFE8D2A0).copy(alpha = rise))
    for (side in listOf(-1f, 1f)) {
        val inner = at.x + side * apart
        val outer = inner + side * wallW
        val top = waterY - tall
        val wall = Path().apply {
            moveTo(inner, waterY + 4f); lineTo(inner, top + size * 0.1f)
            quadraticBezierTo(inner, top, (inner + outer) / 2, top)
            quadraticBezierTo(outer, top, outer, top + size * 0.2f)
            lineTo(outer, waterY + 4f); close()
        }
        drawPath(wall, Brush.verticalGradient(0f to Color(0xFF8FD0F0), 1f to Color(0xFF2F7FB8), startY = top, endY = waterY))
        drawLine(Color.White.copy(alpha = 0.7f), Offset(inner + side * 4f, top + size * 0.12f), Offset(inner + side * 4f, waterY), strokeWidth = size * 0.02f)
        for (k in 0 until 4) drawCircle(Color.White.copy(alpha = 0.8f * rise), size * 0.04f, Offset(inner + side * (k * wallW / 4f + size * 0.06f), top + size * 0.04f))
    }
}

/** open-shells: three shells on the seabed; each one tapped opens, with a pearl inside */
private fun DrawScope.openShells(w: VoyageWonder, at: Offset, size: Float, shells: List<Offset>, opened: Set<Int>, p: Float) {
    shells.forEachIndexed { i, c ->
        val s = size * 0.9f
        drawArt(if (i in opened) "water_shell_open" else "water_shell_closed", Rect(Offset(c.x - s / 2, c.y - s * 0.7f), Size(s, s)))
        if (i in opened) for (k in 0 until 4) sparkle(c + Offset(cos(k * 1.57f + p * 6f) * s * 0.4f, -s * 0.25f + sin(k * 1.57f) * s * 0.2f), s * 0.035f, Color.White)
    }
}

/**
 * two-seas: the barrier flares, and two fish from each sea swim up to it and turn back, because they can't cross.
 * The seas themselves are always there in the route (twoSeasWater); this only plays over them.
 */
private fun DrawScope.twoSeas(at: Offset, size: Float, p: Float, waterY: Float) {
    val glow = sin(p * PI.toFloat()).coerceAtLeast(0f)
    twoSeasBarrier(at.x, this.size.width, waterY, p * 6f, glow)
    // Two fish on each side: each swims up to the line, bumps it, and turns back home
    val fishes = listOf(Triple(-1f, -0.3f, "water_fish_3"), Triple(-1f, 0.35f, "water_fish_2"), Triple(1f, -0.1f, "water_fish_4"), Triple(1f, 0.5f, "water_fish_1"))
    fishes.forEachIndexed { i, (side, dy, name) ->
        val s = size * 0.5f
        val far = at.x + side * size * (2.0f + 0.4f * (i % 2))
        val near = at.x + side * s * 0.62f
        val q = ((p - (i % 2) * 0.06f) / 0.94f).coerceIn(0f, 1f)
        val x = when {
            q < 0.45f -> far + (near - far) * easeInOut(q / 0.45f)
            q < 0.55f -> near + side * sin((q - 0.45f) / 0.1f * PI.toFloat()) * s * 0.12f
            else -> near + (far - near) * easeInOut((q - 0.55f) / 0.45f)
        }
        val y = at.y + dy * size + sin(q * 9f + i) * s * 0.06f
        // Facing the line on the way in, home on the way back
        val facingRight = (side < 0f) == (q < 0.5f)
        val box = Rect(Offset(x - s / 2, y - s / 2), Size(s, s))
        val fade = if (q > 0.85f) 1f - (q - 0.85f) / 0.15f else if (q < 0.1f) q / 0.1f else 1f
        if (facingRight) drawArt(name, box, fade) else withTransform({ scale(-1f, 1f, box.center) }) { drawArt(name, box, fade) }
        // A little bump of light where it meets the line
        if (q in 0.45f..0.58f) sparkle(Offset(at.x, y), s * 0.07f, Color.White, 1f - abs(q - 0.5f) / 0.08f)
    }
}

private fun easeInOut(t: Float) = if (t < 0.5f) 2f * t * t else 1f - (-2f * t + 2f).let { it * it } / 2f

/** The sweet sea: fresh water, a clear green-blue */
private val SWEET_SEA = Color(0xFF8FE3C6)
/** The salty sea: deep blue */
private val SALTY_SEA = Color(0xFF1C5596)

/**
 * The two seas, painted into the route around the two-seas wonder (the barrier at [bx]): the sea turns sweet for a
 * stretch before it and salty after it, then back to the open sea, with a line of light where they meet. [span] is
 * the screen's width, [time] in seconds. iOS: drawTwoSeasWater.
 */
internal fun DrawScope.twoSeasWater(bx: Float, span: Float, waterY: Float, time: Float) {
    val reach = span * 0.62f
    val fade = 0.45f
    val top = waterY + 6f
    val layer = Rect(bx - reach, top, bx + reach, size.height)
    drawContext.canvas.saveLayer(layer, Paint())
    drawRect(Brush.horizontalGradient(0f to SWEET_SEA.copy(alpha = 0f), fade to SWEET_SEA.copy(alpha = 0.5f), 1f to SWEET_SEA.copy(alpha = 0.5f), startX = bx - reach, endX = bx),
        Offset(bx - reach, top), Size(reach, size.height - top))
    drawRect(Brush.horizontalGradient(0f to SALTY_SEA.copy(alpha = 0.42f), 1f - fade to SALTY_SEA.copy(alpha = 0.42f), 1f to SALTY_SEA.copy(alpha = 0f), startX = bx, endX = bx + reach),
        Offset(bx, top), Size(reach, size.height - top))
    // Down at the seabed the tint fades away, so the sand stays sand
    drawRect(Brush.verticalGradient(0f to Color.Black, 0.78f to Color.Black, 0.92f to Color.Transparent, startY = 0f, endY = size.height),
        layer.topLeft, layer.size, blendMode = BlendMode.DstIn)
    drawContext.canvas.restore()
    twoSeasBarrier(bx, span, waterY, time, 0f)
}

/** The barrier between the two seas: a soft band of light, wavering, with bubbles rising along it. [glow] brightens it. */
private fun DrawScope.twoSeasBarrier(bx: Float, span: Float, waterY: Float, time: Float, glow: Float) {
    val top = waterY + 6f
    val bottom = size.height * 0.9f
    val band = span * (0.03f + 0.03f * glow)
    val shine = 0.18f + 0.06f * sin(time * 2f) + 0.4f * glow
    drawRect(Brush.horizontalGradient(0f to Color.White.copy(alpha = 0f), 0.5f to Color.White.copy(alpha = shine), 1f to Color.White.copy(alpha = 0f), startX = bx - band, endX = bx + band),
        Offset(bx - band, top), Size(band * 2, bottom - top))
    val line = Path().apply {
        moveTo(bx, top)
        for (k in 1..24) lineTo(bx + sin(k * 0.7f + time * 3f) * span * 0.005f, top + (bottom - top) * k / 24f)
    }
    drawPath(line, Color.White.copy(alpha = (0.65f + 0.35f * glow).coerceAtMost(1f)), style = Stroke(span * 0.0035f + 2f, cap = StrokeCap.Round))
    for (k in 0 until 7) {
        val f = (time * 0.22f + k / 7f) % 1f
        drawCircle(Color.White.copy(alpha = 0.6f * (1f - f)), span * (0.004f + 0.002f * (k % 3)), Offset(bx + sin(f * 12f + k) * span * 0.008f, bottom - (bottom - top) * f))
    }
}

/** follow: the fish slips away along its path while the finger follows it; at the end it swims off */
private fun DrawScope.followFish(fish: Offset, size: Float, p: Float, dir: Float) {
    val s = size * 0.8f
    val away = p * size * 3f * dir
    val box = Rect(Offset(fish.x - s / 2 + away, fish.y - s / 2), Size(s, s))
    // It faces the way it swims
    if (dir > 0f) drawArt("water_musa_fish", box, alpha = 1f - p) else withTransform({ scale(-1f, 1f, box.center) }) { drawArt("water_musa_fish", box, alpha = 1f - p) }
    for (k in 0 until 4) drawCircle(Color.White.copy(alpha = 0.5f), s * (0.03f + 0.01f * k), Offset(fish.x - dir * s * (0.5f + 0.15f * k), fish.y - s * 0.1f * k))
}

/** lantern: the light follows the finger in the dark; three glowing creatures show as it finds them */
private fun DrawScope.deepLight(w: VoyageWonder, at: Offset, size: Float, creatures: List<Offset>, lit: Set<Int>, light: Offset, unit: Float, waterY: Float) {
    val r = unit * LIGHT * 1.1f
    // The dark over the whole sea, with the light's circle in it
    drawRect(Brush.radialGradient(0f to Color.Transparent, 0.55f to Color.Transparent, 1f to DEEP, center = light, radius = r), Offset(0f, waterY + 6f), Size(this.size.width, this.size.height - waterY))
    drawRect(DEEP, Offset(0f, waterY + 6f), Size(maxOf(0f, light.x - r), this.size.height - waterY))
    drawRect(DEEP, Offset(light.x + r, waterY + 6f), Size(maxOf(0f, this.size.width - light.x - r), this.size.height - waterY))
    drawRect(DEEP, Offset(light.x - r, waterY + 6f), Size(r * 2, maxOf(0f, light.y - r - waterY - 6f)))
    drawRect(DEEP, Offset(light.x - r, light.y + r), Size(r * 2, maxOf(0f, this.size.height - light.y - r)))
    creatures.forEachIndexed { i, c ->
        val s = size * 0.7f
        if (i in lit) {
            drawCircle(Color(0xFFFFE7A0).copy(alpha = 0.3f), s * 0.6f, c)
            drawArt(listOf("water_jelly", "water_fish_2", "water_fish_3")[i], Rect(Offset(c.x - s / 2, c.y - s / 2), Size(s, s)))
        }
    }
    drawArt("water_lantern", Rect(light - Offset(unit * 0.08f, unit * 0.09f), Size(unit * 0.16f, unit * 0.18f)))
}

/** ink: the pen dips into the sea; the sea drains away while a page in the sky keeps filling with gentle light */
private fun DrawScope.ink(at: Offset, size: Float, p: Float, waterY: Float, unit: Float) {
    val dip = (p / 0.25f).coerceIn(0f, 1f)
    val penY = at.y + (waterY - at.y - size * 0.3f) * sin(dip * PI.toFloat() / 2f) * (if (p < 0.35f) 1f else 1f - ((p - 0.35f) / 0.15f).coerceIn(0f, 1f))
    // The sea draining: dry seabed showing from the waterline down as the water goes
    val drain = ((p - 0.3f) / 0.6f).coerceIn(0f, 1f)
    drawRect(Brush.verticalGradient(0f to Color(0xFFE8D7B0), 1f to Color(0xFFD2B98A), startY = waterY, endY = this.size.height), Offset(0f, waterY + 4f), Size(this.size.width, (this.size.height - waterY) * drain))
    // The page, filling line by line with light
    val page = Rect(Offset(at.x + size * 0.5f, at.y - size * 0.7f), Size(size * 1.1f, size * 1.3f))
    drawRoundRect(Color(0xFFFFE7A0).copy(alpha = 0.25f + 0.25f * drain), page.topLeft - Offset(size * 0.1f, size * 0.1f), Size(page.width + size * 0.2f, page.height + size * 0.2f), androidx.compose.ui.geometry.CornerRadius(size * 0.1f))
    drawRoundRect(Color(0xFFFBF6E9), page.topLeft, page.size, androidx.compose.ui.geometry.CornerRadius(size * 0.06f))
    val lines = (drain * 14f).toInt()
    for (k in 0 until lines) {
        val y = page.top + page.height * (0.1f + 0.06f * k)
        if (y > page.bottom - page.height * 0.05f) break
        drawLine(Color(0xFFE8B33A).copy(alpha = 0.85f), Offset(page.left + page.width * 0.1f, y), Offset(page.right - page.width * (0.1f + 0.15f * (k % 3)), y), strokeWidth = size * 0.025f, cap = StrokeCap.Round)
    }
    drawArt("water_pen", Rect(Offset(at.x - size * 0.4f, penY - size * 0.6f), Size(size * 0.8f, size * 0.8f)))
    if (p in 0.22f..0.4f) for (k in 0 until 5) drawCircle(Color(0xFF3E4E7A).copy(alpha = 0.5f), size * 0.03f, Offset(at.x - size * 0.2f + k * size * 0.1f, waterY + size * 0.04f))
}
