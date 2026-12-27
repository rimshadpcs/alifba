package com.alifba.alifba.presenation.activities.workshop

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.AnimationVector1D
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
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import coil.compose.AsyncImage
import com.alifba.alifba.presenation.activities.books.TapHand
import com.alifba.alifba.presenation.activities.journey.JourneyEffect
import com.alifba.alifba.presenation.activities.journey.JourneySounds
import com.alifba.alifba.presenation.activities.safari.safariGold
import com.alifba.alifba.presenation.activities.safari.safariGreen
import kotlinx.coroutines.Job
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.ceil
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.roundToInt
import kotlin.math.sin

// The workshop's eleven mini-games, each played in the panel that zooms out of its bench. Every size and place is a
// share of the panel's content box. Each shows its success, then calls [onDone] (the screen waits a moment more before
// the card). Pictures come from the workshop's art (art/{name}.webp); what moves, fills or shines is drawn here. Drags
// spring back when dropped anywhere but their place; a pick-up and a snap click. iOS: WorkshopGames.swift.

private val ink = Color(0xFF2B2B33)
private val cream = Color(0xFFFCF6E8)
private val sunny = Color(0xFFFFF1B8)
private val lightRay = Color(0xFFFFD54A)
private val greyBlue = Color(0xFF7C93B5)
private val mystery = Color(0xFF7B5CD6)
private val water = Color(0xFF8FD3F4)
private val tickGreen = safariGreen

/** The mini-game for [bench]: [art] gives a picture's address by its name */
@Composable
internal fun WorkshopGame(bench: WorkshopDiscoverer, art: (String) -> String, alifbaFont: FontFamily, onDone: () -> Unit) {
    var finished by remember { mutableStateOf(false) }
    val currentOnDone by rememberUpdatedState(onDone)
    // Every game's success twinkles (the screen twinkles again as it keeps the bench)
    val done = { if (!finished) { finished = true; JourneySounds.play(JourneyEffect.Twinkle); currentOnDone() } }
    val x = bench.interaction
    Box(Modifier.fillMaxSize().padding(top = 48.dp, bottom = 16.dp, start = 16.dp, end = 16.dp)) {
        when (x.type) {
            "pinhole" -> Pinhole(x, art, done)
            "balance" -> Balance(x, art, alifbaFont, done)
            "build" -> Build(x, art, alifbaFont, done)
            "assemble" -> Assemble(x, art, done)
            "rotate" -> Rotate(x, art, done)
            "route" -> Route(x, art, alifbaFont, done)
            "glider" -> Glider(x, art, alifbaFont, done)
            "distill" -> Distill(art, done)
            "site-test" -> SiteTest(x, art, alifbaFont, done)
            "doctor-match" -> DoctorMatch(x, art, alifbaFont, done)
            "tusi-spin" -> TusiSpin(done)
            // A game this build doesn't know: nothing to do, so the bench is done
            else -> LaunchedEffect(Unit) { done() }
        }
    }
}

// ---- shared pieces ----

/** A picture centred on ([cx], [cy]) in the box, [w] by [h], fitted */
@Composable
private fun Pic(url: String, cx: Dp, cy: Dp, w: Dp, h: Dp, modifier: Modifier = Modifier, colorFilter: ColorFilter? = null, scale: ContentScale = ContentScale.Fit) {
    AsyncImage(url, contentDescription = null, contentScale = scale, colorFilter = colorFilter, modifier = Modifier.offset(cx - w / 2, cy - h / 2).size(w, h).then(modifier))
}

/**
 * The width of a picture [aspect] wide for its height, fitted in [w] by [h] (its height is that over [aspect]): on a
 * phone's long, low panel a fitted picture is much narrower than its share of the width, so what goes on it is placed
 * from this, not from the panel. iOS: fitted.
 */
private fun fittedWidth(aspect: Float, w: Dp, h: Dp): Dp = minOf(w, h * aspect)

/**
 * Something to drag, centred on ([cx], [cy]) in the box, [w] by [h]. When let go, [onDrop] is given where its middle is
 * (pixels in the box): true keeps it there (the caller moves it), false springs it back. [onTap] if it can be tapped too.
 */
@Composable
internal fun DragPiece(
    cx: Dp, cy: Dp, w: Dp, h: Dp,
    enabled: Boolean = true,
    onTap: (() -> Unit)? = null,
    onDrop: (Offset) -> Boolean,
    content: @Composable BoxScope.() -> Unit
) {
    val density = LocalDensity.current
    val scope = rememberCoroutineScope()
    var off by remember { mutableStateOf(Offset.Zero) }
    var dragging by remember { mutableStateOf(false) }
    val back = remember { arrayOfNulls<Job>(1) }
    val home by rememberUpdatedState(with(density) { Offset(cx.toPx(), cy.toPx()) })
    val drop by rememberUpdatedState(onDrop)
    val tap by rememberUpdatedState(onTap)
    fun springBack() {
        val from = off
        back[0] = scope.launch { Animatable(from, Offset.VectorConverter).animateTo(Offset.Zero, spring(dampingRatio = 0.55f, stiffness = 320f)) { off = value } }
    }
    Box(
        Modifier.zIndex(if (dragging) 10f else 1f).offset(cx - w / 2, cy - h / 2).offset { IntOffset(off.x.roundToInt(), off.y.roundToInt()) }.size(w, h)
            .pointerInput(enabled) {
                if (!enabled) return@pointerInput
                detectDragGestures(
                    onDragStart = { back[0]?.cancel(); dragging = true; JourneySounds.play(JourneyEffect.Click) },
                    onDragEnd = { dragging = false; if (drop(home + off)) off = Offset.Zero else springBack() },
                    onDragCancel = { dragging = false; springBack() }
                ) { change, amount -> change.consume(); off += amount }
            }
            .pointerInput(enabled, onTap != null) { if (enabled && onTap != null) detectTapGestures { tap?.invoke() } },
        contentAlignment = Alignment.Center,
        content = content
    )
}

/** A gold pill to press (Launch, Wait), breathing gently */
@Composable
private fun GoPill(text: String, alifbaFont: FontFamily, modifier: Modifier, onClick: () -> Unit) {
    val beat by rememberInfiniteTransition(label = "wsPill").animateFloat(0f, 1f, infiniteRepeatable(tween(900), RepeatMode.Reverse), label = "wsPillT")
    Text(
        text, fontFamily = alifbaFont, fontWeight = FontWeight.Bold, fontSize = 18.sp, color = Color.White, maxLines = 1,
        modifier = modifier.scale(1f + 0.05f * beat).shadow(5.dp, CircleShape).clip(CircleShape).background(safariGold).border(3.dp, Color.White, CircleShape)
            .clickable { JourneySounds.play(JourneyEffect.Click); onClick() }.padding(horizontal = 24.dp, vertical = 10.dp)
    )
}

/** A small white label */
@Composable
private fun Tag(text: String, alifbaFont: FontFamily, modifier: Modifier = Modifier, size: Int = 13) {
    Text(
        text, fontFamily = alifbaFont, fontWeight = FontWeight.Bold, fontSize = size.sp, color = ink, maxLines = 1,
        modifier = modifier.shadow(2.dp, CircleShape).background(Color.White, CircleShape).padding(horizontal = 9.dp, vertical = 2.dp)
    )
}

/** A green tick in a circle */
@Composable
private fun Tick(modifier: Modifier) {
    Box(modifier.size(22.dp).background(tickGreen, CircleShape).border(2.dp, Color.White, CircleShape), contentAlignment = Alignment.Center) {
        Icon(Icons.Rounded.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(15.dp))
    }
}

/** Distance between two points as shares of the box, both ways */
private fun shareDistance(a: Offset, b: Offset) = hypot(a.x - b.x, a.y - b.y)

// ---- 1. pinhole: slide the tiny hole into the light; the object appears upside down inside the dark box ----
@Composable
private fun Pinhole(x: WorkshopInteraction, art: (String) -> String, done: () -> Unit) {
    var hole by remember { mutableFloatStateOf(0.27f) }
    var touched by remember { mutableStateOf(false) }
    var finished by remember { mutableStateOf(false) }
    val show = remember { Animatable(0f) }
    val aligned = abs(hole - 0.55f) <= 0.05f
    LaunchedEffect(aligned) {
        if (!aligned) { show.snapTo(0f); return@LaunchedEffect }
        show.animateTo(1f, tween(600))
        delay(600)
        finished = true
        done()
    }
    BoxWithConstraints(Modifier.fillMaxSize()) {
        val W = maxWidth
        val H = maxHeight
        // The dark box as drawn (600 × 512): the slider stands at its front, the picture and the rays end inside it
        val boxW = fittedWidth(600f / 512f, W * 0.48f, H * 0.6f)
        val boxL = W * 0.68f - boxW / 2
        val front = boxL + boxW * 0.02f
        val backWall = boxL + boxW * 0.958f
        // The object in the sun
        Box(Modifier.offset(W * 0.22f - H * 0.31f, H * 0.55f - H * 0.31f).size(H * 0.62f).background(sunny, CircleShape))
        Pic(art(x.objectName), W * 0.22f, H * 0.55f, H * 0.45f, H * 0.45f)
        // The dark box, and inside it, on its back wall, the object upside down
        Pic(art("pinhole_box"), W * 0.68f, H * 0.55f, boxW, H * 0.6f)
        val k = (backWall - W * 0.22f) / (front - W * 0.22f)
        if (show.value > 0f) Pic(art(x.objectName), boxL + boxW * 0.667f, H * 0.55f, H * 0.3f, H * 0.3f, Modifier.rotate(180f).alpha(show.value))
        // The two rays from the object's top and bottom, crossing at the hole, to the back wall
        if (aligned) Canvas(Modifier.fillMaxSize()) {
            val hx = front.toPx()
            val hy = size.height * hole
            for (fromY in listOf(0.55f - 0.225f, 0.55f + 0.225f)) {
                val from = Offset(size.width * 0.22f, size.height * fromY)
                val to = Offset(backWall.toPx(), from.y + (hy - from.y) * k)
                drawLine(lightRay.copy(alpha = 0.9f), from, Offset(hx, hy), strokeWidth = 2.dp.toPx(), cap = StrokeCap.Round)
                drawLine(lightRay.copy(alpha = 0.9f), Offset(hx, hy), to, strokeWidth = 2.dp.toPx(), cap = StrokeCap.Round)
            }
        }
        // The slider on the box's front: a track, and the dark plate with its hole
        Box(Modifier.offset(front - 3.dp, H * 0.25f).size(6.dp, H * 0.6f).background(ink.copy(alpha = 0.3f), RoundedCornerShape(3.dp)))
        val plateW = minOf(26.dp, maxOf(boxW * 0.12f, 20.dp))
        val plateH = H * 0.12f
        Box(
            Modifier.offset(front - plateW / 2, H * hole - plateH / 2).size(plateW, plateH).shadow(3.dp, RoundedCornerShape(6.dp)).background(Color(0xFF3A3340), RoundedCornerShape(6.dp))
                .pointerInput(H) {
                    val hpx = H.toPx()
                    detectDragGestures(onDragStart = { touched = true; JourneySounds.play(JourneyEffect.Click) }) { change, amount ->
                        change.consume()
                        if (!finished) hole = (hole + amount.y / hpx).coerceIn(0.25f, 0.85f)
                    }
                },
            contentAlignment = Alignment.Center
        ) { Box(Modifier.size(8.dp).background(Color.White, CircleShape)) }
        if (!touched) TapHand(Modifier.offset(front - 10.dp, H * 0.3f))
    }
}

// ---- 2. balance: add weights to the right pan until it balances the left; the mystery weight shows its answer ----
@Composable
private fun Balance(x: WorkshopInteraction, art: (String) -> String, alifbaFont: FontFamily, done: () -> Unit) {
    /** The tray's weights moved onto the right pan, by their place in the tray */
    val onRight = remember { mutableStateListOf<Int>() }
    val leftSum = x.left.sumOf { it.value }
    val rightSum = x.rightStart.sumOf { it.value } + onRight.sumOf { x.weights.getOrElse(it) { 0 } }
    val balanced = leftSum == rightSum
    val tilt by animateFloatAsState(((leftSum - rightSum) * 4f).coerceIn(-16f, 16f), spring(dampingRatio = 0.45f, stiffness = 90f), label = "wsTilt")
    val flip = remember { Animatable(0f) }
    LaunchedEffect(balanced) {
        if (!balanced) return@LaunchedEffect
        flip.animateTo(1f, tween(500))
        delay(1000)
        done()
    }
    BoxWithConstraints(Modifier.fillMaxSize()) {
        val W = maxWidth
        val H = maxHeight
        val wpx = constraints.maxWidth.toFloat()
        val hpx = constraints.maxHeight.toFloat()
        val bs = minOf(W * 0.07f, H * 0.11f)
        val trayTop = H * 0.83f
        // The stand, its top at the beam's middle
        Pic(art("balance_scale"), W * 0.5f, H - H * 0.31f, W * 0.6f, H * 0.62f)
        // The beam, tilted to the heavier side (left down when the left is heavier), with a pan hanging from each end
        val a = Math.toRadians(tilt.toDouble()).toFloat()
        val px = W * 0.5f
        val py = H * 0.38f
        val hl = W * 0.32f
        val leftEnd = Pair(px - hl * cos(a), py + hl * sin(a))
        val rightEnd = Pair(px + hl * cos(a), py - hl * sin(a))
        val drop = H * 0.16f
        val panW = W * 0.22f
        if (flip.value > 0f) Box(
            Modifier.offset(px - H * 0.35f, py - H * 0.35f).size(H * 0.7f).alpha(flip.value)
                .background(Brush.radialGradient(listOf(safariGold.copy(alpha = 0.55f), safariGold.copy(alpha = 0f))), CircleShape)
        )
        Canvas(Modifier.fillMaxSize()) {
            val l = Offset(leftEnd.first.toPx(), leftEnd.second.toPx())
            val r = Offset(rightEnd.first.toPx(), rightEnd.second.toPx())
            val pw = panW.toPx()
            for (e in listOf(l, r)) {
                val panY = e.y + drop.toPx()
                drawLine(ink.copy(alpha = 0.7f), e, Offset(e.x - pw / 2, panY), strokeWidth = 2.dp.toPx())
                drawLine(ink.copy(alpha = 0.7f), e, Offset(e.x + pw / 2, panY), strokeWidth = 2.dp.toPx())
                drawArc(Color(0xFFC9A44C), 0f, 180f, true, Offset(e.x - pw / 2, panY - pw * 0.12f), Size(pw, pw * 0.24f))
                drawArc(ink, 0f, 180f, true, Offset(e.x - pw / 2, panY - pw * 0.12f), Size(pw, pw * 0.24f), style = Stroke(2.dp.toPx()))
            }
            drawLine(Color(0xFF8A5A2B), l, r, strokeWidth = 9.dp.toPx(), cap = StrokeCap.Round)
            drawLine(ink, l, r, strokeWidth = 2.dp.toPx(), cap = StrokeCap.Round)
            drawCircle(safariGold, 9.dp.toPx(), Offset(px.toPx(), py.toPx()))
            drawCircle(ink, 9.dp.toPx(), Offset(px.toPx(), py.toPx()), style = Stroke(2.dp.toPx()))
        }
        // A block's place on a pan: rows of three, from the bottom
        fun onPan(end: Pair<Dp, Dp>, j: Int, n: Int): Pair<Dp, Dp> {
            val row = j / 3
            val inRow = minOf(3, n - row * 3)
            val col = j % 3
            return Pair(end.first + (bs + 4.dp) * (col - (inRow - 1) / 2f), end.second + drop - bs / 2 - (bs + 2.dp) * row)
        }
        x.left.forEachIndexed { j, w ->
            val (cx, cy) = onPan(leftEnd, j, x.left.size)
            val isMystery = w.label == "?"
            val shown = if (isMystery && flip.value >= 0.5f) "${x.answer}" else w.label
            Box(
                Modifier.offset(cx - bs / 2, cy - bs / 2).size(bs).graphicsLayer { if (isMystery) scaleX = abs(cos(PI.toFloat() * flip.value)) }
                    .shadow(2.dp, RoundedCornerShape(8.dp)).background(if (isMystery) mystery else greyBlue, RoundedCornerShape(8.dp)),
                contentAlignment = Alignment.Center
            ) { Text(shown, fontFamily = alifbaFont, fontWeight = FontWeight.Bold, fontSize = (bs.value * 0.45f).sp, color = Color.White) }
        }
        val right = x.rightStart.map { it.label to null } + onRight.map { "${x.weights.getOrElse(it) { 0 }}" to it }
        right.forEachIndexed { j, (label, tray) ->
            val (cx, cy) = onPan(rightEnd, j, right.size)
            Box(
                Modifier.offset(cx - bs / 2, cy - bs / 2).size(bs).shadow(2.dp, RoundedCornerShape(8.dp))
                    .background(if (tray != null) safariGold else greyBlue, RoundedCornerShape(8.dp))
                    // One from the tray goes back to it when tapped
                    .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null, enabled = tray != null && !balanced) {
                        JourneySounds.play(JourneyEffect.Click)
                        tray?.let { onRight.remove(it) }
                    },
                contentAlignment = Alignment.Center
            ) { Text(label, fontFamily = alifbaFont, fontWeight = FontWeight.Bold, fontSize = (bs.value * 0.45f).sp, color = Color.White) }
        }
        // The tray of weights at the bottom
        val slot = bs + 14.dp
        val trayW = slot * x.weights.size + 14.dp
        Box(
            Modifier.offset(W * 0.5f - trayW / 2, trayTop).size(trayW, H - trayTop).background(cream, RoundedCornerShape(14.dp))
                .border(2.dp, Color(0xFFD8C8A0), RoundedCornerShape(14.dp))
        )
        x.weights.forEachIndexed { i, w ->
            if (i in onRight) return@forEachIndexed
            key(i) {
                DragPiece(W * 0.5f - trayW / 2 + 7.dp + slot * (i + 0.5f), trayTop + (H - trayTop) / 2, bs, bs, enabled = !balanced, onDrop = { c ->
                    if (c.x > wpx / 2 && c.y < trayTop.value / H.value * hpx) { onRight += i; JourneySounds.play(JourneyEffect.Click); true } else false
                }) {
                    Box(Modifier.fillMaxSize().shadow(2.dp, RoundedCornerShape(8.dp)).background(safariGold, RoundedCornerShape(8.dp)), contentAlignment = Alignment.Center) {
                        Text("$w", fontFamily = alifbaFont, fontWeight = FontWeight.Bold, fontSize = (bs.value * 0.45f).sp, color = Color.White)
                    }
                }
            }
        }
        if (onRight.isEmpty() && !balanced) TapHand(Modifier.offset(W * 0.5f - trayW / 2 + slot * 0.5f, trayTop - 10.dp))
    }
}

// ---- 3. build: tap the pile (or drag from it) and each piece flies to its place: the walls, then the shelves ----
private class Placed(val stage: Int, val index: Int, val from: Offset, val fly: Animatable<Float, AnimationVector1D>)

@Composable
private fun Build(x: WorkshopInteraction, art: (String) -> String, alifbaFont: FontFamily, done: () -> Unit) {
    val stages = remember(x) { x.stages.filter { it.count > 0 } }
    var stage by remember { mutableIntStateOf(0) }
    var inStage by remember { mutableIntStateOf(0) }
    val placed = remember { mutableStateListOf<Placed>() }
    val scope = rememberCoroutineScope()
    LaunchedEffect(stages) { if (stages.isEmpty()) done() }
    fun place(from: Offset) {
        if (stage >= stages.size) return
        val p = Placed(stage, inStage, from, Animatable(0f))
        placed += p
        JourneySounds.play(JourneyEffect.Click)
        scope.launch { p.fly.animateTo(1f, tween(300, easing = FastOutSlowInEasing)) }
        if (inStage + 1 >= stages[stage].count) {
            stage += 1
            inStage = 0
            if (stage >= stages.size) scope.launch { delay(700); done() }
        } else inStage += 1
    }
    BoxWithConstraints(Modifier.fillMaxSize()) {
        val W = maxWidth
        val H = maxHeight
        val wpx = constraints.maxWidth.toFloat()
        val hpx = constraints.maxHeight.toFloat()
        // The building as drawn (800 × 900) and its inside, as shares of the box, so the bricks and books land on its wall
        // and shelves
        val fx = 0.5f; val fy = 0.48f
        val fw = fittedWidth(800f / 900f, W * 0.62f, H * 0.78f) / W
        val fh = W * fw / (H * (800f / 900f))
        val inL = fx - fw / 2 + fw * 0.05f
        val inT = fy - fh / 2 + fh * 0.08f
        val inW = fw * 0.9f
        val inH = fh * 0.84f
        /** Each stage's band of the frame, top and bottom as shares of its inside: the lower half, the upper half, the middle */
        fun band(s: Int) = when (s) { 0 -> 0.5f to 1f; 1 -> 0f to 0.5f; else -> 0.3f to 0.7f }
        fun cols(s: Int) = ceil(stages[s].count / 2f).toInt().coerceAtLeast(1)
        /** Where piece [j] of stage [s] goes, as shares of the box: two rows, the bottom row first */
        fun slotOf(s: Int, j: Int): Offset {
            val (b0, b1) = band(s)
            val c = cols(s)
            val rowH = (b1 - b0) / 2
            return Offset(inL + inW * ((j % c) + 0.5f) / c, inT + inH * (b1 - ((j / c) + 0.5f) * rowH))
        }
        val complete = stage >= stages.size
        if (complete) Box(
            Modifier.offset(W * (fx - fw * 0.6f), H * (fy - fh * 0.6f)).size(W * fw * 1.2f, H * fh * 1.2f)
                .background(Brush.radialGradient(listOf(safariGold.copy(alpha = 0.45f), safariGold.copy(alpha = 0f))))
        )
        Pic(art("library_frame"), W * fx, H * fy, W * fw, H * fh)
        placed.forEach { p ->
            val c = cols(p.stage)
            val (b0, b1) = band(p.stage)
            val pw = W * (inW / c * 0.92f)
            val ph = H * (inH * (b1 - b0) / 2 * 0.92f)
            val to = slotOf(p.stage, p.index)
            val t = p.fly.value
            Pic(art(stages[p.stage].item), W * (p.from.x + (to.x - p.from.x) * t), H * (p.from.y + (to.y - p.from.y) * t), pw, ph)
        }
        // The pile of this stage's pieces, and how many are placed
        if (!complete) {
            val item = art(stages[stage].item)
            val ps = H * 0.13f
            for (k in 2 downTo 1) Pic(item, W * 0.86f + 5.dp * k, H * 0.82f - 5.dp * k, ps, ps)
            Tag("$inStage / ${stages[stage].count}", alifbaFont, Modifier.align(Alignment.TopStart).offset(W * 0.86f - 24.dp, H * 0.82f - ps - 28.dp))
            key(stage, inStage) {
                DragPiece(W * 0.86f, H * 0.82f, ps, ps, onTap = { place(Offset(0.86f, 0.82f)) }, onDrop = { c ->
                    // Anywhere on the building or near it
                    val sx = c.x / wpx
                    val sy = c.y / hpx
                    if (abs(sx - fx) <= 0.31f && abs(sy - fy) <= fh / 2) { place(Offset(sx, sy)); true } else false
                }) { AsyncImage(item, contentDescription = null, contentScale = ContentScale.Fit, modifier = Modifier.fillMaxSize()) }
            }
            if (placed.isEmpty()) TapHand(Modifier.offset(W * 0.86f - 10.dp, H * 0.82f - 6.dp))
        }
    }
}

// ---- 4. assemble: drag each part to its place, from the bottom up; then the machine runs ----
@Composable
private fun Assemble(x: WorkshopInteraction, art: (String) -> String, done: () -> Unit) {
    val n = x.parts.size
    val placed = remember { mutableStateListOf<Int>() }
    val bob = remember { Animatable(0f) }
    val wiggle = remember { Animatable(0f) }
    val all = n > 0 && placed.size == n
    LaunchedEffect(all) {
        if (!all) return@LaunchedEffect
        delay(250)
        coroutineScope {
            launch { repeat(3) { bob.animateTo(1f, tween(220)); bob.animateTo(0f, tween(220)) } }
            launch { repeat(3) { wiggle.animateTo(10f, tween(110)); wiggle.animateTo(-10f, tween(220)); wiggle.animateTo(0f, tween(110)) } }
        }
        done()
    }
    LaunchedEffect(n) { if (n == 0) done() }
    if (n == 0) return
    BoxWithConstraints(Modifier.fillMaxSize()) {
        val W = maxWidth
        val H = maxHeight
        val wpx = constraints.maxWidth.toFloat()
        val hpx = constraints.maxHeight.toFloat()
        // The target area: a slot per part, stacked from the bottom, each a little narrower than the one under it
        val aw = 0.5f
        val ah = 0.85f
        val sh = ah / n
        fun slotY(i: Int) = 0.5f + ah / 2 - (i + 0.5f) * sh
        fun slotW(i: Int) = (1 - i * 0.12f) * aw
        Canvas(Modifier.fillMaxSize()) {
            val dash = PathEffect.dashPathEffect(floatArrayOf(10.dp.toPx(), 7.dp.toPx()))
            for (i in 0 until n) if (i !in placed) {
                val w = slotW(i) * size.width
                val h = sh * size.height
                drawRoundRect(ink.copy(alpha = 0.35f), Offset(0.62f * size.width - w / 2, slotY(i) * size.height - h / 2), Size(w, h), CornerRadius(10.dp.toPx()),
                    style = Stroke(2.dp.toPx(), pathEffect = dash))
            }
        }
        for (i in 0 until n) {
            val got = i in placed
            val mod = when {
                got && i == 1 && i != n - 1 -> Modifier.offset(y = H * sh * 0.12f * bob.value)
                got && i == n - 1 -> Modifier.rotate(wiggle.value)
                else -> Modifier
            }
            Pic(art(x.parts[i]), W * 0.62f, H * slotY(i), W * slotW(i), H * sh, mod.alpha(if (got) 1f else 0.18f))
        }
        // The tray: the parts in a column on the left, the top part first
        val order = (0 until n).reversed().toList()
        val th = H * (0.9f / n) * 0.9f
        order.forEachIndexed { k, part ->
            if (part in placed) return@forEachIndexed
            key(part) {
                DragPiece(W * 0.17f, H * (0.05f + 0.9f * (k + 0.5f) / n), W * 0.24f, th, enabled = !all, onDrop = { c ->
                    val sx = c.x / wpx
                    val sy = c.y / hpx
                    if (abs(sx - 0.62f) <= slotW(part) / 2 + 0.03f && abs(sy - slotY(part)) <= sh * 0.65f) {
                        placed += part
                        JourneySounds.play(JourneyEffect.Click)
                        true
                    } else false
                }) { AsyncImage(art(x.parts[part]), contentDescription = null, contentScale = ContentScale.Fit, modifier = Modifier.fillMaxSize()) }
            }
        }
        if (placed.isEmpty()) TapHand(Modifier.offset(W * 0.17f, H * (0.05f + 0.9f * (n - 0.5f) / n)))
    }
}

// ---- 5. rotate: turn each ring of the astrolabe until it lines up with the pointer ----
private val RING_START = listOf(120f, -150f, 75f)

/** Each ring's marker colour (ring 1, the outermost, first); iOS: ringMarker */
private val RING_MARKER = listOf(Color(0xFFE5484D), Color(0xFF3A86FF), Color(0xFF2BB673))

/** An angle in degrees, brought to -180..180 */
private fun norm(a: Float): Float {
    var d = a % 360f
    if (d > 180f) d -= 360f
    if (d < -180f) d += 360f
    return d
}

@Composable
private fun Rotate(x: WorkshopInteraction, art: (String) -> String, done: () -> Unit) {
    val n = x.rings.coerceIn(1, 3)
    val angles = remember { mutableStateListOf(*RING_START.take(n).toTypedArray()) }
    val locked = remember { mutableStateListOf(*Array(n) { false }) }
    val scope = rememberCoroutineScope()
    val all = locked.all { it }
    var dragging by remember { mutableStateOf(false) }
    // The first ring still to line up (the outermost first)
    val next = if (all) -1 else (0 until n).firstOrNull { !locked[it] } ?: -1
    val glowT = rememberInfiniteTransition(label = "wsRingGlow")
    val glow by glowT.animateFloat(0f, 1f, infiniteRepeatable(tween(900), RepeatMode.Reverse), label = "wsRingGlowT")
    val move by glowT.animateFloat(0f, 1f, infiniteRepeatable(tween(1800, easing = LinearEasing), RepeatMode.Restart), label = "wsRingMoveT")
    LaunchedEffect(all) {
        if (!all) return@LaunchedEffect
        delay(1000)
        done()
    }
    BoxWithConstraints(Modifier.fillMaxSize()) {
        val W = maxWidth
        val H = maxHeight
        val S = minOf(W, H) * 0.8f
        val cx = W * 0.5f
        val cy = H * 0.5f
        fun radius(k: Int) = 0.45f - 0.13f * k
        Pic(art("astrolabe_base"), cx, cy, S, S)
        val pulse by rememberInfiniteTransition(label = "wsStar").animateFloat(0f, 1f, infiniteRepeatable(tween(600), RepeatMode.Reverse), label = "wsStarT")
        for (k in 0 until n) {
            val r = S * radius(k)
            Box(Modifier.offset(cx - r, cy - r).size(r * 2).rotate(angles[k])) {
                AsyncImage(
                    art("astrolabe_ring_${k + 1}"), contentDescription = null, contentScale = ContentScale.Fit, modifier = Modifier.fillMaxSize(),
                    colorFilter = if (locked[k]) ColorFilter.tint(safariGold.copy(alpha = 0.45f), BlendMode.SrcAtop) else null
                )
                // The ring's marker at its twelve o'clock, which has to come round to the pointer; it glows when close
                val ms = S * 0.055f
                val warm = !locked[k] && abs(norm(angles[k])) < 30f
                Box(
                    Modifier.align(Alignment.TopCenter).offset(y = r * 0.1f - ms / 2).size(ms).scale(if (warm) 1.35f else 1f)
                        .shadow(if (warm) 8.dp else 2.dp, CircleShape, ambientColor = if (warm) Color(0xFFFFE08A) else Color.Black, spotColor = if (warm) Color(0xFFFFE08A) else Color.Black)
                        .background(RING_MARKER[k % RING_MARKER.size], CircleShape).border(2.5.dp, Color.White, CircleShape)
                )
                // The star rides on the innermost ring, at its twelve o'clock
                if (k == n - 1) {
                    val ts = S * 0.12f
                    Box(Modifier.align(Alignment.TopCenter).padding(top = r * 0.06f).size(ts), contentAlignment = Alignment.Center) {
                        if (all) Box(Modifier.size(ts * 2f).scale(0.8f + 0.4f * pulse).background(Brush.radialGradient(listOf(Color(0xFFFFF2B8), Color(0x00FFF2B8))), CircleShape))
                        AsyncImage(art(x.target), contentDescription = null, contentScale = ContentScale.Fit, modifier = Modifier.fillMaxSize().scale(if (all) 1f + 0.15f * pulse else 1f))
                    }
                }
            }
        }
        // The ring to turn next glows softly; a dashed gold line shows where every marker has to go; and dots along
        // the next ring lead from its marker to the pointer
        Canvas(Modifier.fillMaxSize()) {
            val c = Offset(cx.toPx(), cy.toPx())
            if (next >= 0 && !dragging) {
                val rr = S.toPx() * radius(next) * 0.9f
                drawCircle(Color(0xFFFFE08A).copy(alpha = 0.25f + 0.5f * glow), rr, c, style = Stroke(S.toPx() * 0.07f))
            }
            drawLine(
                safariGold.copy(alpha = 0.6f), Offset(c.x, c.y - S.toPx() * 0.5f), c, strokeWidth = 3.dp.toPx(),
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(8.dp.toPx(), 6.dp.toPx()))
            )
            if (next >= 0 && !dragging) {
                val rr = S.toPx() * radius(next) * 0.9f
                val from = norm(angles[next])
                val steps = maxOf((abs(from) / 9f).toInt(), 1)
                for (i in 0..steps) {
                    val t = Math.toRadians((from * (1f - i / steps.toFloat())).toDouble())
                    drawCircle(safariGold, 3.5.dp.toPx(), Offset(c.x + rr * sin(t).toFloat(), c.y - rr * cos(t).toFloat()))
                }
            }
        }
        // A hand moving along those dots, towards the pointer
        if (next >= 0 && !dragging) {
            val rr = S * radius(next) * 0.9f
            val t = Math.toRadians((norm(angles[next]) * (1f - minOf(move * 1.25f, 1f))).toDouble())
            TapHand(Modifier.offset(cx + rr * sin(t).toFloat(), cy - rr * cos(t).toFloat()))
        }
        // The fixed pointer at twelve o'clock, above the base
        Canvas(Modifier.fillMaxSize()) {
            val tip = Offset(cx.toPx(), (cy - S * 0.46f).toPx())
            val w = S.toPx() * 0.04f
            val tri = Path().apply { moveTo(tip.x, tip.y); lineTo(tip.x - w, tip.y - w * 1.6f); lineTo(tip.x + w, tip.y - w * 1.6f); close() }
            drawPath(tri, safariGold)
            drawPath(tri, ink, style = Stroke(2.dp.toPx()))
        }
        // Turning: the ring under the finger turns by how far the finger goes round the middle
        Box(Modifier.fillMaxSize().pointerInput(S) {
            val c = Offset(cx.toPx(), cy.toPx())
            val spx = S.toPx()
            var ring = -1
            var last = 0f
            fun angleOf(p: Offset) = Math.toDegrees(atan2((p.y - c.y).toDouble(), (p.x - c.x).toDouble())).toFloat()
            detectDragGestures(
                onDragStart = { p ->
                    val d = (p - c).getDistance() / spx
                    ring = (0 until n).firstOrNull { k ->
                        val outer = radius(k) + if (k == 0) 0.06f else 0f
                        val inner = if (k == n - 1) 0f else radius(k + 1)
                        d > inner && d <= outer
                    }?.takeIf { !locked[it] } ?: -1
                    last = angleOf(p)
                    dragging = ring >= 0
                },
                onDragCancel = { ring = -1; dragging = false },
                onDragEnd = {
                    val k = ring
                    ring = -1
                    dragging = false
                    if (k < 0) return@detectDragGestures
                    val now = norm(angles[k])
                    angles[k] = now
                    if (abs(now) <= 12f) {
                        locked[k] = true
                        JourneySounds.play(JourneyEffect.Click)
                        scope.launch { Animatable(now).animateTo(0f, tween(200)) { angles[k] = value } }
                    }
                }
            ) { change, _ ->
                change.consume()
                if (ring < 0) return@detectDragGestures
                val a = angleOf(change.position)
                angles[ring] += norm(a - last)
                last = a
            }
        })
    }
}

// ---- 6. route: drag the traveller along the path, stop to stop; the counter runs up to countTo ----
private val ROUTE_STOPS = mapOf(
    "Tangier" to Offset(0.40f, 0.38f), "Cairo" to Offset(0.53f, 0.42f), "Makkah" to Offset(0.58f, 0.50f),
    "Delhi" to Offset(0.71f, 0.45f), "China" to Offset(0.82f, 0.38f)
)

@Composable
private fun Route(x: WorkshopInteraction, art: (String) -> String, alifbaFont: FontFamily, done: () -> Unit) {
    val n = x.stops.size
    val pts = remember(x) { x.stops.mapIndexed { i, s -> ROUTE_STOPS[s] ?: Offset(0.15f + 0.7f * i / (n - 1).coerceAtLeast(1), 0.5f) } }
    /** The stop reached last, and how far along the way to the next */
    var seg by remember { mutableIntStateOf(0) }
    var t by remember { mutableFloatStateOf(0f) }
    var touched by remember { mutableStateOf(false) }
    val arrived = seg >= n - 1
    LaunchedEffect(arrived) { if (arrived) { delay(600); done() } }
    BoxWithConstraints(Modifier.fillMaxSize().clip(RoundedCornerShape(16.dp))) {
        val W = maxWidth
        val H = maxHeight
        val wpx = constraints.maxWidth.toFloat()
        val hpx = constraints.maxHeight.toFloat()
        val px = pts.map { Offset(it.x * wpx, it.y * hpx) }
        val lens = (0 until (n - 1).coerceAtLeast(0)).map { (px[it + 1] - px[it]).getDistance() }
        val total = lens.sum().coerceAtLeast(1f)
        val covered = if (arrived) total else lens.take(seg).sum() + t * lens.getOrElse(seg) { 0f }
        AsyncImage(art("world_map"), contentDescription = null, contentScale = ContentScale.FillBounds, modifier = Modifier.fillMaxSize())
        Canvas(Modifier.fillMaxSize().pointerInput(wpx, hpx) {
            var onTraveller = false
            detectDragGestures(onDragStart = { start ->
                // Only a drag that starts on the traveller moves it
                val now = if (seg >= n - 1) px.last() else px[seg] + (px[seg + 1] - px[seg]) * t
                val middle = now - Offset(0f, 0.05f * hpx)
                onTraveller = (start - middle).getDistance() <= maxOf(0.1f * hpx, 40.dp.toPx())
                if (onTraveller) touched = true
            }) { change, _ ->
                change.consume()
                if (!onTraveller || seg >= n - 1) return@detectDragGestures
                // The finger brought onto the way to the next stop; the traveller only goes forward, one stop at a time
                val a = px[seg]
                val b = px[seg + 1]
                val ab = b - a
                val len2 = (ab.x * ab.x + ab.y * ab.y).coerceAtLeast(1f)
                val p = change.position - a
                val proj = ((p.x * ab.x + p.y * ab.y) / len2).coerceIn(0f, 1f)
                if (proj > t) t = proj
                if (t >= 0.97f) {
                    seg += 1
                    t = 0f
                    JourneySounds.play(JourneyEffect.Click)
                }
            }
        }) {
            val dash = PathEffect.dashPathEffect(floatArrayOf(10.dp.toPx(), 8.dp.toPx()))
            for (i in 0 until n - 1) drawLine(ink.copy(alpha = 0.6f), px[i], px[i + 1], strokeWidth = 3.dp.toPx(), cap = StrokeCap.Round, pathEffect = dash)
            // The way already travelled, in gold
            for (i in 0 until minOf(seg, n - 1)) drawLine(safariGold, px[i], px[i + 1], strokeWidth = 5.dp.toPx(), cap = StrokeCap.Round)
            if (!arrived) drawLine(safariGold, px[seg], px[seg] + (px[seg + 1] - px[seg]) * t, strokeWidth = 5.dp.toPx(), cap = StrokeCap.Round)
            px.forEachIndexed { i, p ->
                drawCircle(if (i <= seg) safariGold else Color.White, 7.dp.toPx(), p)
                drawCircle(ink, 7.dp.toPx(), p, style = Stroke(2.dp.toPx()))
            }
        }
        x.stops.forEachIndexed { i, s ->
            Box(Modifier.offset(W * pts[i].x - 50.dp, H * pts[i].y + 9.dp).size(100.dp, 22.dp), contentAlignment = Alignment.Center) { Tag(s, alifbaFont, size = 11) }
        }
        val at = if (arrived) pts.last() else pts[seg] + (pts[seg + 1] - pts[seg]) * t
        val ts = H * 0.1f
        Pic(art("traveller"), W * at.x, H * at.y - ts / 2, ts, ts)
        Tag("${(covered / total * x.countTo).roundToInt()} ${x.unit}", alifbaFont, Modifier.align(Alignment.TopStart).padding(8.dp), size = 16)
        if (!touched && n > 1) {
            val move by rememberInfiniteTransition(label = "wsRoute").animateFloat(0f, 1f, infiniteRepeatable(tween(1400), RepeatMode.Restart), label = "wsRouteT")
            val h = pts[0] + (pts[1] - pts[0]) * move
            TapHand(Modifier.offset(W * h.x - 10.dp, H * h.y - 4.dp))
        }
    }
}

// ---- 7. glider: put the wings on and launch (a wobbly landing); add the tail and launch again (a smooth one) ----
private enum class GliderPhase { WINGS, READY, FLYING, TAIL, READY_AGAIN, FLYING_AGAIN, LANDED }

/** The flight, from [p0] over the hilltop down to the ground on the right, as shares of the box */
private fun flightAt(p0: Offset, t: Float): Offset {
    val p1 = Offset(0.55f, 0.42f)
    val p2 = Offset(0.8f, 0.88f)
    val u = 1 - t
    return p0 * (u * u) + p1 * (2 * u * t) + p2 * (t * t)
}

@Composable
private fun Glider(x: WorkshopInteraction, art: (String) -> String, alifbaFont: FontFamily, done: () -> Unit) {
    var phase by remember { mutableStateOf(GliderPhase.WINGS) }
    val wings = remember { mutableStateListOf<Int>() }
    val flight = remember { Animatable(0f) }
    val hop = remember { Animatable(0f) }
    val dust = remember { Animatable(0f) }
    val fade = remember { Animatable(1f) }
    val sparkle = remember { Animatable(0f) }
    var hopHeight by remember { mutableFloatStateOf(0f) }
    val scope = rememberCoroutineScope()
    val glow by rememberInfiniteTransition(label = "wsTail").animateFloat(0f, 1f, infiniteRepeatable(tween(800), RepeatMode.Reverse), label = "wsTailT")

    fun takeOff() {
        val first = phase == GliderPhase.READY
        phase = if (first) GliderPhase.FLYING else GliderPhase.FLYING_AGAIN
        scope.launch {
            flight.snapTo(0f)
            if (first) {
                flight.animateTo(1f, tween(2400, easing = LinearEasing))
                // The bump: two small hops, and a puff of dust
                JourneySounds.play(JourneyEffect.Thud)
                launch { dust.snapTo(0f); dust.animateTo(1f, tween(700)) }
                for (h in listOf(0.05f, 0.025f)) { hopHeight = h; hop.animateTo(1f, tween(120)); hop.animateTo(0f, tween(120)) }
                delay(800)
                fade.animateTo(0f, tween(300))
                flight.snapTo(0f)
                dust.snapTo(0f)
                fade.animateTo(1f, tween(300))
                phase = GliderPhase.TAIL
            } else {
                flight.animateTo(1f, tween(2400, easing = FastOutSlowInEasing))
                phase = GliderPhase.LANDED
                sparkle.animateTo(1f, tween(700))
                done()
            }
        }
    }

    BoxWithConstraints(Modifier.fillMaxSize()) {
        val W = maxWidth
        val H = maxHeight
        val wpx = constraints.maxWidth.toFloat()
        val hpx = constraints.maxHeight.toFloat()
        // The hill as drawn (700 × 520), in the bottom left corner; the glider waits over the stand on its top
        val hillW = fittedWidth(700f / 520f, W * 0.45f, H * 0.45f)
        val hillH = hillW * (520f / 700f)
        // What the glider's widths are shares of: the panel's width, or less on a phone's low panel, so that its body
        // stays in step with its wings and the hill
        val span = minOf(W, H * 1.6f)
        // Same sizes and places as iOS: wings on top of the body, their inner roots meeting its top edge
        val bodyW = span * 0.24f
        val bodyH = bodyW * 0.4f
        val wingW = span * 0.2f
        val wingH = H * 0.13f
        val tailW = span * 0.1f
        val tailH = H * 0.1f
        val home = Offset(hillW * (342f / 700f) / W, 0.5f)
        Pic(art("hill"), hillW / 2, H - hillH / 2, hillW, hillH)
        // The glider: the body, the wings on its sides, the tail at its back; flying, it follows the curve
        val t = flight.value
        val at = flightAt(home, t)
        val rotation = when (phase) {
            GliderPhase.FLYING -> sin(t * PI.toFloat() * 7f) * 18f * t
            GliderPhase.FLYING_AGAIN, GliderPhase.LANDED -> 8f * sin(t * PI.toFloat())
            else -> 0f
        }
        val gw = span * 0.5f
        val gh = H * 0.24f
        val gx = W * at.x
        val gy = H * at.y - H * hopHeight * hop.value
        Box(Modifier.offset(gx - gw / 2, gy - gh / 2).size(gw, gh).graphicsLayer { rotationZ = rotation; alpha = fade.value }) {
            val mid = gw / 2
            val tailOn = phase == GliderPhase.READY_AGAIN || phase == GliderPhase.FLYING_AGAIN || phase == GliderPhase.LANDED
            if (tailOn) Pic(art(x.fix), mid - span * 0.14f, gh / 2 + H * 0.025f, tailW, tailH)
            Pic(art("glider_body"), mid, gh / 2, bodyW, bodyH)
            if (0 in wings) Pic(art(x.parts.getOrElse(0) { "" }), mid - span * 0.09f, gh / 2 - H * 0.035f, wingW, wingH)
            if (1 in wings) Pic(art(x.parts.getOrElse(1) { "" }), mid + span * 0.09f, gh / 2 - H * 0.035f, wingW, wingH)
        }
        // The dust where it bumped down
        if (dust.value > 0f && dust.value < 1f) Canvas(Modifier.fillMaxSize()) {
            val ground = Offset(0.8f * size.width, 0.88f * size.height + bodyH.toPx() / 2)
            for (k in -1..1) {
                val c = ground + Offset(k * 18.dp.toPx() * (1 + dust.value), -4.dp.toPx() * dust.value)
                drawCircle(Color(0xFF9A948A).copy(alpha = 0.6f * (1 - dust.value)), (0.02f + 0.04f * dust.value) * size.height, c)
            }
        }
        // Sparkles round a gentle landing
        if (sparkle.value > 0f) for (k in 0 until 6) {
            val a = k * PI.toFloat() / 3f
            val r = H * (0.06f + 0.1f * sparkle.value)
            Icon(Icons.Rounded.Star, contentDescription = null, tint = safariGold, modifier = Modifier.offset(W * 0.8f + r * cos(a) - 10.dp, H * 0.88f + r * sin(a) - 10.dp).size(20.dp).alpha(1f - 0.5f * sparkle.value))
        }
        // The tray on the right: the wings, then the tail
        val trayX = 0.84f
        if (phase == GliderPhase.WINGS) x.parts.take(2).forEachIndexed { i, part ->
            if (i in wings) return@forEachIndexed
            key(i) {
                DragPiece(W * trayX, H * (0.24f + 0.26f * i), wingW, wingH, onDrop = { c ->
                    if (shareDistance(Offset(c.x / wpx, c.y / hpx), home) <= 0.15f) {
                        wings += i
                        JourneySounds.play(JourneyEffect.Click)
                        if (wings.size >= 2) phase = GliderPhase.READY
                        true
                    } else false
                }) { AsyncImage(art(part), contentDescription = null, contentScale = ContentScale.Fit, modifier = Modifier.fillMaxSize()) }
            }
        }
        if (phase == GliderPhase.TAIL) {
            Box(Modifier.offset(W * trayX - tailW, H * 0.76f - tailW).size(tailW * 2).alpha(0.4f + 0.5f * glow).background(Brush.radialGradient(listOf(Color(0xFFFFF2B8), Color(0x00FFF2B8))), CircleShape))
            DragPiece(W * trayX, H * 0.76f, tailW, tailH, onDrop = { c ->
                val back = Offset(home.x - span * 0.12f / W, home.y)
                if (shareDistance(Offset(c.x / wpx, c.y / hpx), back) <= 0.15f) {
                    JourneySounds.play(JourneyEffect.Click)
                    phase = GliderPhase.READY_AGAIN
                    true
                } else false
            }) { AsyncImage(art(x.fix), contentDescription = null, contentScale = ContentScale.Fit, modifier = Modifier.fillMaxSize()) }
            TapHand(Modifier.offset(W * trayX - 10.dp, H * 0.76f))
        }
        if (phase == GliderPhase.WINGS && wings.isEmpty()) TapHand(Modifier.offset(W * trayX - 10.dp, H * 0.24f))
        if (phase == GliderPhase.READY || phase == GliderPhase.READY_AGAIN) {
            Box(Modifier.offset(W * 0.6f - 80.dp, H * 0.12f - 30.dp).size(160.dp, 60.dp), contentAlignment = Alignment.Center) {
                GoPill(WorkshopCopy.LAUNCH, alifbaFont, Modifier) { takeOff() }
            }
        }
    }
}

// ---- 8. distill: warm the muddy flask; steam runs through the tube and clean drops fill the jar ----

/** The jar picture's width over its height */
private const val JAR_ASPECT = 300f / 420f
@Composable
private fun Distill(art: (String) -> String, done: () -> Unit) {
    var lit by remember { mutableStateOf(false) }
    val level = remember { Animatable(0f) }
    LaunchedEffect(lit) {
        if (!lit) return@LaunchedEffect
        level.animateTo(1f, tween(5000, easing = LinearEasing))
        delay(900)
        done()
    }
    val clock by rememberInfiniteTransition(label = "wsDistill").animateFloat(0f, 1f, infiniteRepeatable(tween(1200, easing = LinearEasing), RepeatMode.Restart), label = "wsDistillT")
    val beat by rememberInfiniteTransition(label = "wsBurner").animateFloat(0f, 1f, infiniteRepeatable(tween(700), RepeatMode.Reverse), label = "wsBurnerT")
    BoxWithConstraints(Modifier.fillMaxSize()) {
        val W = maxWidth
        val H = maxHeight
        Pic(
            art("burner"), W * 0.22f, H * 0.82f, W * 0.2f, H * 0.2f,
            Modifier.scale(if (lit) 1f else 1f + 0.06f * beat).clickable(interactionSource = remember { MutableInteractionSource() }, indication = null, enabled = !lit) {
                lit = true
                JourneySounds.play(JourneyEffect.Click)
            }
        )
        // The flask as drawn (400 × 520): the tube starts at its beak
        val flaskW = fittedWidth(400f / 520f, W * 0.25f, H * 0.4f)
        val flaskH = flaskW * (520f / 400f)
        val beakX = W * 0.22f + flaskW * 0.4f
        val beakY = H * 0.55f - flaskH * (0.5f - 0.088f)
        Pic(art("flask_muddy"), W * 0.22f, H * 0.55f, flaskW, flaskH)
        // The jar is sized from its picture's shape (300 × 420), centred at (0.8, 0.7), so the water and the drops land
        // inside the glass; the tube runs from the flask's beak to just over its mouth (as on iOS)
        val jarH = minOf(H * 0.3f, W * 0.2f / JAR_ASPECT)
        val jarW = jarH * JAR_ASPECT
        val endY = H * 0.7f - jarH / 2 - H * 0.04f
        // The tube picture's line runs from 20% to 80% of its height
        val tubeH = maxOf(endY - beakY, 0.dp) / 0.6f
        AsyncImage(
            art("cooling_tube"), contentDescription = null, contentScale = ContentScale.FillBounds,
            modifier = Modifier.offset(beakX, beakY - tubeH * 0.2f).size(W * 0.8f - beakX, tubeH)
        )
        Pic(art("jar"), W * 0.8f, H * 0.7f, jarW, jarH)
        Canvas(Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            // The jar and its glass, in pixels: 15% in from its sides, 8% up from its bottom, below its 20% rim
            val jh = minOf(0.3f * h, 0.2f * w / JAR_ASPECT)
            val jw = jh * JAR_ASPECT
            val jarTop = 0.7f * h - jh / 2
            val glassH = jh * 0.72f
            val glassBottom = jarTop + jh * 0.92f
            val mouthY = jarTop - 0.04f * h
            if (lit) {
                // The flame, flickering, under the flask
                val fc = Offset(0.22f * w, 0.775f * h)
                val fh = 0.08f * h * (0.85f + 0.15f * sin(clock * 2 * PI.toFloat() * 3))
                val fw = minOf(0.03f * w, 0.14f * flaskW.toPx())
                fun drop(c: Offset, hh: Float, ww: Float) = Path().apply {
                    moveTo(c.x, c.y - hh / 2)
                    quadraticTo(c.x + ww, c.y + hh * 0.1f, c.x, c.y + hh / 2)
                    quadraticTo(c.x - ww, c.y + hh * 0.1f, c.x, c.y - hh / 2)
                    close()
                }
                drawPath(drop(fc, fh, fw), Color(0xFFFF8A2B))
                drawPath(drop(fc + Offset(0f, fh * 0.15f), fh * 0.55f, fw * 0.5f), Color(0xFFFFD54A))
                // Bubbles rising in the flask
                for (k in 0 until 6) {
                    val u = (clock + k / 6f) % 1f
                    val bx = 0.22f * w + sin((k * 1.7f + u * 6f)) * 0.137f * flaskW.toPx()
                    val by = (0.7f - 0.15f * u) * h
                    drawCircle(Color.White.copy(alpha = 0.8f * (1 - u)), minOf((3 + k % 3).dp.toPx(), 0.06f * flaskW.toPx()), Offset(bx, by), style = Stroke(1.5.dp.toPx()))
                }
                // Steam along the tube
                val s0 = Offset(beakX.toPx(), beakY.toPx())
                val s1 = Offset(0.8f * w, mouthY)
                for (k in 0 until 4) {
                    val u = (clock + k / 4f) % 1f
                    drawCircle(Color.White.copy(alpha = 0.85f * (1 - u * 0.6f)), minOf((6 + 4 * u).dp.toPx(), (0.02f + 0.013f * u) * h), s0 + (s1 - s0) * u)
                }
                // Clean drops falling into the jar
                if (level.value < 1f) for (k in 0 until 2) {
                    val u = (clock * 2 + k / 2f) % 1f
                    val top = mouthY + 0.02f * h
                    val bottom = glassBottom - glassH * level.value
                    drawCircle(Color(0xFF4AA8E0), 4.dp.toPx(), Offset(0.8f * w, top + (bottom - top) * u))
                }
            }
            // The clean water rising in the jar's glass
            val left = 0.8f * w - jw * 0.35f
            val right = 0.8f * w + jw * 0.35f
            val top = glassBottom - glassH
            val bottom = glassBottom
            val lh = (bottom - top) * level.value
            if (lh > 0f) drawRoundRect(water.copy(alpha = 0.7f), Offset(left, bottom - lh), Size(right - left, lh), CornerRadius(6.dp.toPx()))
            if (level.value >= 1f) for (k in 0 until 5) {
                val c = Offset(left + (right - left) * ((k * 0.37f + 0.1f) % 1f), top + (bottom - top) * ((k * 0.53f + 0.2f) % 1f))
                val r = 5.dp.toPx() * (0.5f + 0.5f * sin((clock + k * 0.2f) * 2 * PI.toFloat()))
                drawLine(Color.White, c - Offset(r, 0f), c + Offset(r, 0f), strokeWidth = 2.dp.toPx(), cap = StrokeCap.Round)
                drawLine(Color.White, c - Offset(0f, r), c + Offset(0f, r), strokeWidth = 2.dp.toPx(), cap = StrokeCap.Round)
            }
        }
        if (!lit) TapHand(Modifier.offset(W * 0.22f, H * 0.78f))
    }
}

// ---- 9. site-test: hang the meat round the city, wait a day; tap where it stayed freshest, and the hospital is built ----
private val HOOKS = mapOf("market" to Offset(0.25f, 0.32f), "river" to Offset(0.72f, 0.28f), "garden" to Offset(0.28f, 0.70f), "hill" to Offset(0.74f, 0.66f))
private val HOOK_GRID = listOf(Offset(0.25f, 0.30f), Offset(0.75f, 0.30f), Offset(0.25f, 0.68f), Offset(0.75f, 0.68f))

private enum class SitePhase { HANG, WAIT, DAY, CHOOSE, BUILT }

@Composable
private fun SiteTest(x: WorkshopInteraction, art: (String) -> String, alifbaFont: FontFamily, done: () -> Unit) {
    val n = x.spots.size
    val hooks = remember(x) {
        var other = 0
        x.spots.map { HOOKS[it] ?: HOOK_GRID[other++ % HOOK_GRID.size] }
    }
    val hung = remember { mutableStateListOf<Int>() }
    /** The pieces still in the tray, by their place in it */
    val tray = remember { mutableStateListOf(*(0 until n).toList().toTypedArray()) }
    var phase by remember { mutableStateOf(SitePhase.HANG) }
    val day = remember { Animatable(0f) }
    val hospital = remember { Animatable(0f) }
    var built by remember { mutableIntStateOf(-1) }
    var wrong by remember { mutableIntStateOf(-1) }
    var wrongTick by remember { mutableIntStateOf(0) }
    val shake = remember { Animatable(0f) }
    val scope = rememberCoroutineScope()
    val clock by rememberInfiniteTransition(label = "wsFlies").animateFloat(0f, 1f, infiniteRepeatable(tween(900, easing = LinearEasing), RepeatMode.Restart), label = "wsFliesT")
    LaunchedEffect(phase) {
        if (phase != SitePhase.DAY) return@LaunchedEffect
        day.animateTo(1f, tween(2000, easing = LinearEasing))
        phase = SitePhase.CHOOSE
    }
    LaunchedEffect(wrongTick) {
        if (wrong < 0) return@LaunchedEffect
        delay(2000)
        wrong = -1
    }
    BoxWithConstraints(Modifier.fillMaxSize().clip(RoundedCornerShape(16.dp))) {
        val W = maxWidth
        val H = maxHeight
        val wpx = constraints.maxWidth.toFloat()
        val hpx = constraints.maxHeight.toFloat()
        val ms = H * 0.12f
        AsyncImage(art("city_map"), contentDescription = null, contentScale = ContentScale.FillBounds, modifier = Modifier.fillMaxSize())
        // The hooks: a ring and a line down to the hook
        Canvas(Modifier.fillMaxSize()) {
            hooks.forEach { p ->
                val hp = Offset(p.x * size.width, p.y * size.height)
                val top = hp - Offset(0f, 0.06f * size.height)
                drawLine(ink, top, hp, strokeWidth = 2.dp.toPx(), cap = StrokeCap.Round)
                drawCircle(ink, 5.dp.toPx(), top, style = Stroke(2.dp.toPx()))
                drawArc(ink, 0f, 180f, false, hp - Offset(5.dp.toPx(), 5.dp.toPx()), Size(10.dp.toPx(), 10.dp.toPx()), style = Stroke(2.dp.toPx(), cap = StrokeCap.Round))
            }
        }
        x.spots.forEachIndexed { i, s ->
            val p = hooks[i]
            Box(Modifier.offset(W * p.x - 50.dp, H * p.y - H * 0.06f - 30.dp).size(100.dp, 22.dp), contentAlignment = Alignment.Center) {
                Tag(s.replaceFirstChar { it.uppercase() }, alifbaFont, size = 11)
            }
        }
        // The pieces hung up: after the day, all but the best have spoiled, with flies round them
        hung.forEach { i ->
            val p = hooks[i]
            val revealed = phase == SitePhase.CHOOSE || phase == SitePhase.BUILT
            val best = x.spots[i] == x.best
            val cx = W * p.x + if (wrong == i) (shake.value * 6).dp else 0.dp
            val cy = H * p.y + ms / 2
            Box(
                Modifier.offset(cx - ms / 2, cy - ms / 2).size(ms)
                    .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null, enabled = phase == SitePhase.CHOOSE, onClickLabel = x.spots[i]) {
                        if (best) {
                            built = i
                            phase = SitePhase.BUILT
                            JourneySounds.play(JourneyEffect.Click)
                            scope.launch { hospital.animateTo(1f, tween(500)); delay(600); done() }
                        } else {
                            wrong = i
                            wrongTick += 1
                            JourneySounds.play(JourneyEffect.Thud)
                            scope.launch { for (v in listOf(-1f, 1f, -0.7f, 0.5f, 0f)) shake.animateTo(v, tween(60)) }
                        }
                    }
            ) {
                AsyncImage(art(if (revealed && !best) "meat_spoiled" else "meat_fresh"), contentDescription = null, contentScale = ContentScale.Fit, modifier = Modifier.fillMaxSize())
                if (revealed && best) Icon(Icons.Rounded.Star, contentDescription = null, tint = safariGold, modifier = Modifier.align(Alignment.TopEnd).size(18.dp).scale(0.7f + 0.5f * sin(clock * PI.toFloat())))
            }
            if (revealed && !best) Canvas(Modifier.offset(cx - ms, cy - ms).size(ms * 2)) {
                for (k in 0 until 3) {
                    val a = (clock + k / 3f) * 2 * PI.toFloat()
                    val c = center + Offset(cos(a) * size.width * 0.32f, sin(a * 2 + k) * size.height * 0.16f)
                    drawCircle(Color(0xFF2B2B33), 3.dp.toPx(), c)
                    drawCircle(Color.White.copy(alpha = 0.7f), 2.dp.toPx(), c + Offset(0f, -3.dp.toPx()))
                }
            }
        }
        // The tray of fresh pieces
        tray.forEach { k ->
            key(k) {
                DragPiece(W * (0.2f + 0.6f * (k + 0.5f) / n), H * 0.9f, ms, ms, onDrop = { c ->
                    val at = Offset(c.x / wpx, c.y / hpx)
                    // Near the hook, or near where its meat would hang
                    fun near(i: Int) = minOf(shareDistance(hooks[i], at), shareDistance(hooks[i] + Offset(0f, 0.06f), at))
                    val free = (0 until n).filter { it !in hung }.minByOrNull { near(it) }
                    if (free != null && near(free) <= 0.12f) {
                        hung += free
                        tray.remove(k)
                        JourneySounds.play(JourneyEffect.Click)
                        if (hung.size == n) phase = SitePhase.WAIT
                        true
                    } else false
                }) { AsyncImage(art("meat_fresh"), contentDescription = null, contentScale = ContentScale.Fit, modifier = Modifier.fillMaxSize()) }
            }
        }
        if (hung.isEmpty()) TapHand(Modifier.offset(W * (0.2f + 0.6f * 0.5f / n.coerceAtLeast(1)), H * 0.85f))
        // The day passing: dark to night and back, the sun then the moon across the top
        if (phase == SitePhase.DAY) {
            val d = day.value
            Box(Modifier.fillMaxSize().background(Color(0xFF0B1240).copy(alpha = 0.55f * sin(PI.toFloat() * d))))
            Canvas(Modifier.fillMaxSize()) {
                val u = if (d < 0.5f) d / 0.5f else (d - 0.5f) / 0.5f
                val c = Offset((0.1f + 0.8f * u) * size.width, (0.16f - 0.1f * sin(PI.toFloat() * u)) * size.height)
                if (d < 0.5f) drawCircle(Color(0xFFFFD54A), 0.05f * size.height, c)
                else {
                    drawCircle(Color(0xFFF4F1DE), 0.045f * size.height, c)
                    drawCircle(Color(0xFF3A4170), 0.04f * size.height, c + Offset(0.02f * size.height, -0.01f * size.height))
                }
            }
        }
        if (built >= 0) {
            val p = hooks[built]
            Pic(art("hospital"), W * p.x, H * p.y, H * 0.3f, H * 0.3f, Modifier.scale(hospital.value))
        }
        if (phase == SitePhase.WAIT) GoPill(WorkshopCopy.WAIT, alifbaFont, Modifier.align(Alignment.BottomCenter).padding(bottom = 10.dp)) { phase = SitePhase.DAY }
        if (wrong >= 0) Text(
            WorkshopCopy.LOOK_AGAIN, fontFamily = alifbaFont, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = ink, textAlign = TextAlign.Center,
            modifier = Modifier.align(Alignment.TopCenter).padding(top = 8.dp).shadow(4.dp, RoundedCornerShape(16.dp)).background(Color.White, RoundedCornerShape(16.dp))
                .padding(horizontal = 16.dp, vertical = 8.dp)
        )
    }
}

// ---- 10. doctor-match: drag each healthy habit onto the patient it helps ----
@Composable
private fun DoctorMatch(x: WorkshopInteraction, art: (String) -> String, alifbaFont: FontFamily, done: () -> Unit) {
    val n = x.pairs.size
    val matched = remember { mutableStateListOf<Int>() }
    val all = n > 0 && matched.size == n
    LaunchedEffect(all) { if (all) { delay(700); done() } }
    LaunchedEffect(n) { if (n == 0) done() }
    if (n == 0) return
    BoxWithConstraints(Modifier.fillMaxSize()) {
        val W = maxWidth
        val H = maxHeight
        val wpx = constraints.maxWidth.toFloat()
        val hpx = constraints.maxHeight.toFloat()
        val rowH = H / n
        val cardH = rowH * 0.86f
        @Composable
        fun PairCard(picture: String, label: String, tint: Color, ticked: Boolean, modifier: Modifier) {
            Box(modifier) {
                Row(
                    Modifier.fillMaxSize().shadow(2.dp, RoundedCornerShape(12.dp)).background(tint, RoundedCornerShape(12.dp))
                        .border(2.dp, if (ticked) tickGreen else ink.copy(alpha = 0.15f), RoundedCornerShape(12.dp)).padding(4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    AsyncImage(art(picture), contentDescription = null, contentScale = ContentScale.Fit, modifier = Modifier.size(cardH - 8.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(label, fontFamily = alifbaFont, fontWeight = FontWeight.Bold, fontSize = (cardH.value * 0.2f).coerceIn(11f, 16f).sp, lineHeight = (cardH.value * 0.24f).coerceIn(13f, 19f).sp, color = ink, maxLines = 2)
                }
                if (ticked) Tick(Modifier.align(Alignment.TopEnd).offset(6.dp, (-6).dp))
            }
        }
        // The patients, in order, and beside each the habit matched to it
        x.pairs.forEachIndexed { i, p ->
            PairCard("patient_${i + 1}", p.problem, cream, i in matched, Modifier.offset(0.dp, rowH * i + (rowH - cardH) / 2).size(W * 0.36f, cardH))
            if (i in matched) PairCard("habit_${i + 1}", p.habit, Color.White, true, Modifier.offset(W * 0.38f, rowH * i + (rowH - cardH) / 2).size(W * 0.26f, cardH))
        }
        // The habits on the right, the other way round
        (0 until n).reversed().forEachIndexed { k, i ->
            if (i in matched) return@forEachIndexed
            key(i) {
                DragPiece(W * 0.83f, rowH * (k + 0.5f), W * 0.34f, cardH, onDrop = { c ->
                    val row = (c.y / (hpx / n)).toInt()
                    when {
                        c.x >= wpx * 0.66f || row !in 0 until n -> false
                        row == i -> { matched += i; JourneySounds.play(JourneyEffect.Click); true }
                        // A wrong patient: the soft "not this one"
                        else -> { JourneySounds.play(JourneyEffect.Thud); false }
                    }
                }) { PairCard("habit_${i + 1}", x.pairs[i].habit, Color.White, false, Modifier.fillMaxSize()) }
            }
        }
        if (matched.isEmpty()) TapHand(Modifier.offset(W * 0.8f, rowH * 0.5f))
    }
}

// ---- 11. tusi-spin: roll the small circle round inside the big one; the red dot draws a straight line ----
@Composable
private fun TusiSpin(done: () -> Unit) {
    var theta by remember { mutableFloatStateOf(0f) }
    var total by remember { mutableFloatStateOf(0f) }
    var touched by remember { mutableStateOf(false) }
    var complete by remember { mutableStateOf(false) }
    val trail = remember { mutableStateListOf<Offset>() }
    LaunchedEffect(complete) { if (complete) { delay(900); done() } }
    Canvas(Modifier.fillMaxSize().pointerInput(Unit) {
        var last = 0f
        fun angleOf(p: Offset) = atan2(p.y - size.height / 2f, p.x - size.width / 2f)
        detectDragGestures(onDragStart = { p -> touched = true; last = angleOf(p) }) { change, _ ->
            change.consume()
            if (complete) return@detectDragGestures
            val a = angleOf(change.position)
            var d = a - last
            while (d > PI) d -= (2 * PI).toFloat()
            while (d < -PI) d += (2 * PI).toFloat()
            last = a
            theta += d
            total += abs(d)
            // The red dot's place: always on the big circle's middle line
            val r = 0.42f * minOf(size.width, size.height)
            val p = Offset(size.width / 2f + r * cos(theta), size.height / 2f)
            if (trail.isEmpty() || (trail.last() - p).getDistance() > 2f) trail += p
            if (total >= 2 * PI) complete = true
        }
    }) {
        val o = center
        val r = 0.42f * size.minDimension
        val stroke = 3.dp.toPx()
        drawCircle(cream, r, o)
        drawCircle(ink, r, o, style = Stroke(stroke))
        val c = o + Offset(cos(theta), sin(theta)) * (r / 2)
        drawCircle(Color(0xFFBFE3F7), r / 2, c)
        drawCircle(ink, r / 2, c, style = Stroke(stroke))
        // The trail it has drawn: a straight line
        val trailColour = if (complete) safariGold else Color(0xFFE5484D).copy(alpha = 0.8f)
        for (k in 0 until trail.size - 1) drawLine(trailColour, trail[k], trail[k + 1], strokeWidth = 4.dp.toPx(), cap = StrokeCap.Round)
        val p = c + Offset(cos(-theta), sin(-theta)) * (r / 2)
        drawCircle(Color(0xFFE5484D), 7.dp.toPx(), p)
        drawCircle(Color.White, 7.dp.toPx(), p, style = Stroke(2.dp.toPx()))
        // A faint curved arrow, until the first turn: go round
        if (!touched) {
            val ar = r * 1.12f
            val from = -110f
            val sweep = 80f
            drawArc(ink.copy(alpha = 0.3f), from, sweep, false, o - Offset(ar, ar), Size(ar * 2, ar * 2), style = Stroke(4.dp.toPx(), cap = StrokeCap.Round))
            val end = Math.toRadians((from + sweep).toDouble()).toFloat()
            val tip = o + Offset(cos(end), sin(end)) * ar
            val along = Offset(-sin(end), cos(end))
            val out = Offset(cos(end), sin(end))
            val s = 12.dp.toPx()
            drawLine(ink.copy(alpha = 0.3f), tip, tip - along * s + out * (s * 0.6f), strokeWidth = 4.dp.toPx(), cap = StrokeCap.Round)
            drawLine(ink.copy(alpha = 0.3f), tip, tip - along * s - out * (s * 0.6f), strokeWidth = 4.dp.toPx(), cap = StrokeCap.Round)
        }
    }
}
