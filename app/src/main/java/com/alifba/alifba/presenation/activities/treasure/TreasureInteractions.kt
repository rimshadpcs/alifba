package com.alifba.alifba.presenation.activities.treasure

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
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
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.alifba.alifba.presenation.activities.activityInk
import com.alifba.alifba.presenation.activities.books.TapHand
import com.alifba.alifba.presenation.activities.journey.JourneyEffect
import com.alifba.alifba.presenation.activities.journey.JourneySounds
import com.alifba.alifba.presenation.activities.safari.safariGold
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.text.NumberFormat
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.roundToInt
import kotlin.math.sin

// The treasure room's nine interactions, each played in the panel under the dialog. Each calls [onDone] once it is
// complete (after a moment, so its last change is seen). Pictures come from the room's art (art/{name}.webp); what
// moves or fills is drawn here. iOS: TreasureInteractions.swift.

private val ink = Color(0xFF2B2B33)
private val light = Color(0xFFFFE08A)
private val cream = Color(0xFFFCF6E8)
private val verseLine = Color(0xFFC8BAA0)

/** Written by the app, not drawn in the pictures: the art can't join Arabic letters */
private const val BISMILLAH = "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ"
/** The same, on three lines to fit a narrow page card */
private const val BISMILLAH_LINES = "بِسْمِ اللَّهِ\nالرَّحْمَٰنِ\nالرَّحِيمِ"

/** The interaction for [gem]: [art] gives a picture's address by its name */
@Composable
internal fun GemInteraction(gem: TreasureGem, art: (String) -> String, alifbaFont: FontFamily, isTablet: Boolean, onDone: () -> Unit) {
    var finished by remember { mutableStateOf(false) }
    val currentOnDone by rememberUpdatedState(onDone)
    LaunchedEffect(finished) {
        if (!finished) return@LaunchedEffect
        JourneySounds.play(JourneyEffect.Sparkle)
        delay(1100)
        currentOnDone()
    }
    val done = { if (!finished) finished = true }
    val x = gem.interaction
    Box(Modifier.fillMaxSize().padding(top = 48.dp, bottom = 16.dp, start = 16.dp, end = 16.dp)) {
        when (x.type) {
            "tap-glow" -> TapGlow(x, art, alifbaFont, done)
            "timeline" -> Timeline(x, art, alifbaFont, done)
            "counter" -> if (x.steps.isNotEmpty()) StepCounter(x, art, alifbaFont, done) else TapCounter(x, art, alifbaFont, done)
            "slice" -> Slice(x, alifbaFont, done)
            "compare" -> Compare(x, art, alifbaFont, done)
            "fill" -> Fill(x, art, done)
            "find-card" -> FindOddCard(x, art, done)
            "find-hidden" -> FindHidden(x, art, done)
            "world-lights" -> WorldLights(x, art, done)
            // A type this build doesn't know: nothing to do, so the fact is given
            else -> LaunchedEffect(Unit) { done() }
        }
    }
}

/** A big number, or words, counted up */
@Composable
private fun CountText(text: String, alifbaFont: FontFamily, modifier: Modifier = Modifier, size: Int = 34) {
    Text(text, fontFamily = alifbaFont, fontWeight = FontWeight.Bold, fontSize = size.sp, color = ink, textAlign = TextAlign.Center, modifier = modifier)
}

private fun grouped(n: Int): String = NumberFormat.getIntegerInstance().format(n)

// ---- tap-glow: tap the target; it glows, and the reveal appears over it ----
@Composable
private fun TapGlow(x: TreasureInteraction, art: (String) -> String, alifbaFont: FontFamily, done: () -> Unit) {
    val glow = remember { Animatable(0f) }
    val reveal = remember { Animatable(0f) }
    val scope = rememberCoroutineScope()
    var tapped by remember { mutableStateOf(false) }
    BoxWithConstraints(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        val box = minOf(maxWidth * 0.9f, maxHeight * 1.2f)
        val bw = box
        val bh = minOf(maxHeight, box * 0.75f)
        val crossfade = x.reveal == "petals_open"
        Box(
            Modifier.size(bw, bh).clickable(interactionSource = remember { MutableInteractionSource() }, indication = null, enabled = !tapped) {
                tapped = true
                JourneySounds.play(JourneyEffect.Twinkle)
                scope.launch {
                    glow.animateTo(1f, tween(350))
                    reveal.animateTo(1f, tween(700, easing = FastOutSlowInEasing))
                    done()
                }
            },
            contentAlignment = Alignment.Center
        ) {
            if (glow.value > 0f) Box(Modifier.size(bh * 1.1f).alpha(glow.value).background(Brush.radialGradient(listOf(light, light.copy(alpha = 0f))), CircleShape))
            AsyncImage(art(x.target), contentDescription = null, contentScale = ContentScale.Fit,
                modifier = Modifier.fillMaxSize().scale(1f + 0.06f * glow.value * (1f - reveal.value)).alpha(if (crossfade) 1f - reveal.value else 1f))
            if (reveal.value > 0f) when (x.reveal) {
                // The word over the cave: its banner, with "Iqra" written on it by the app (no lettering in the art)
                "word_iqra" -> Box(Modifier.offset(y = -bh * 0.3f).size(bw * 0.55f, bw * 0.2f).scale(0.6f + 0.4f * reveal.value).alpha(reveal.value), contentAlignment = Alignment.Center) {
                    AsyncImage(art(x.reveal), contentDescription = null, contentScale = ContentScale.Fit, modifier = Modifier.fillMaxSize())
                    Text("Iqra", fontFamily = alifbaFont, fontWeight = FontWeight.Bold, fontSize = (bw.value * 0.055f).coerceIn(18f, 40f).sp, color = Color(0xFF6B4A00))
                }
                "bright_star" -> AsyncImage(art(x.reveal), contentDescription = null, contentScale = ContentScale.Fit,
                    modifier = Modifier.offset(x = -bw * 0.15f, y = -bh * 0.2f).size(bh * 0.4f).scale(0.3f + 0.7f * reveal.value).alpha(reveal.value))
                "soft_light" -> AsyncImage(art(x.reveal), contentDescription = null, contentScale = ContentScale.Fit,
                    modifier = Modifier.offset(y = -bh * 0.15f).size(bh * 1.1f).alpha(reveal.value))
                else -> AsyncImage(art(x.reveal), contentDescription = null, contentScale = ContentScale.Fit, modifier = Modifier.fillMaxSize().alpha(reveal.value))
            }
            if (!tapped) TapHand(Modifier.align(Alignment.Center).offset(x = bh * 0.1f, y = bh * 0.15f))
        }
    }
}

// ---- timeline: drag the marker along the path; the counter runs up to countTo ----

/** The path in timeline_path's picture, a cubic curve in shares of it (placeholders.py CURVE) */
private val CURVE = listOf(Offset(0.10f, 0.78f), Offset(0.40f, 1.00f), Offset(0.55f, 0.05f), Offset(0.90f, 0.34f))

private fun curveAt(t: Float): Offset {
    val u = 1 - t
    return CURVE[0] * (u * u * u) + CURVE[1] * (3 * u * u * t) + CURVE[2] * (3 * u * t * t) + CURVE[3] * (t * t * t)
}

@Composable
private fun Timeline(x: TreasureInteraction, art: (String) -> String, alifbaFont: FontFamily, done: () -> Unit) {
    var t by remember { mutableFloatStateOf(0f) }
    var touched by remember { mutableStateOf(false) }
    val density = LocalDensity.current
    BoxWithConstraints(Modifier.fillMaxSize(), contentAlignment = Alignment.BottomCenter) {
        val pw = minOf(maxWidth, (maxHeight - 56.dp) * 2f)
        val ph = pw / 2
        CountText("${(t * x.countTo).roundToInt()} ${x.unit}", alifbaFont, Modifier.align(Alignment.TopCenter))
        Box(
            Modifier.size(pw, ph).pointerInput(pw) {
                val wpx = pw.toPx(); val hpx = ph.toPx()
                detectDragGestures(onDragStart = { touched = true }) { change, _ ->
                    change.consume()
                    // The point on the path nearest the finger; the marker only goes forward
                    val p = change.position
                    var best = t; var bestD = Float.MAX_VALUE
                    for (k in 0..100) {
                        val c = curveAt(k / 100f)
                        val d = hypot(c.x * wpx - p.x, c.y * hpx - p.y)
                        if (d < bestD) { bestD = d; best = k / 100f }
                    }
                    if (best > t && best - t < 0.25f) t = best
                    if (t >= 0.97f && t < 1f) { t = 1f; done() }
                }
            }
        ) {
            AsyncImage(art("timeline_path"), contentDescription = null, contentScale = ContentScale.FillBounds, modifier = Modifier.fillMaxSize().clip(RoundedCornerShape(16.dp)))
            // The path already walked, in gold
            Canvas(Modifier.fillMaxSize()) {
                val pts = (0..60).map { curveAt(it / 60f * t) }.map { Offset(it.x * size.width, it.y * size.height) }
                for (k in 0 until pts.size - 1) drawLine(safariGold, pts[k], pts[k + 1], strokeWidth = 10.dp.toPx(), cap = StrokeCap.Round)
            }
            val start = curveAt(0f); val end = curveAt(1f)
            Label(x.from, alifbaFont, Modifier.offset(pw * start.x - 40.dp, ph * start.y + 14.dp))
            Label(x.to, alifbaFont, Modifier.offset(pw * end.x - 40.dp, ph * end.y + 18.dp))
            val m = curveAt(t)
            Box(Modifier.offset(pw * m.x - 18.dp, ph * m.y - 18.dp).size(36.dp).shadow(4.dp, CircleShape).background(safariGold, CircleShape).border(3.dp, Color.White, CircleShape))
            if (!touched) {
                val move by rememberInfiniteTransition(label = "tlHint").animateFloat(0f, 1f, infiniteRepeatable(tween(1800), RepeatMode.Restart), label = "tlHintT")
                val h = curveAt(move * 0.6f)
                TapHand(Modifier.offset(pw * h.x - 8.dp, ph * h.y - 4.dp))
            }
        }
    }
}

@Composable
private fun Label(text: String, alifbaFont: FontFamily, modifier: Modifier) {
    Box(modifier.size(80.dp, 26.dp), contentAlignment = Alignment.Center) {
        Text(text, fontFamily = alifbaFont, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = ink, maxLines = 1,
            modifier = Modifier.shadow(2.dp, CircleShape).background(Color.White, CircleShape).padding(horizontal = 10.dp, vertical = 2.dp))
    }
}

// ---- counter, by taps: each tap adds a share and fills the visual; a big count runs up quickly ----
@Composable
private fun TapCounter(x: TreasureInteraction, art: (String) -> String, alifbaFont: FontFamily, done: () -> Unit) {
    val needed = minOf(x.countTo, 6)
    var taps by remember { mutableIntStateOf(0) }
    val shown = remember { Animatable(0f) }
    val fill = remember { Animatable(0f) }
    val scope = rememberCoroutineScope()
    val complete = taps >= needed
    BoxWithConstraints(
        Modifier.fillMaxSize().clickable(interactionSource = remember { MutableInteractionSource() }, indication = null, enabled = !complete) {
            taps += 1
            JourneySounds.play(JourneyEffect.Twinkle, pitch = 1f + taps * 0.05f)
            val to = if (taps >= needed) x.countTo.toFloat() else (x.countTo * taps / needed).toFloat()
            scope.launch { shown.animateTo(to, tween(450, easing = LinearEasing)) }
            scope.launch { fill.animateTo(taps / needed.toFloat(), tween(450)) }
            if (taps >= needed) scope.launch { delay(500); done() }
        },
        contentAlignment = Alignment.Center
    ) {
        val text = if (complete && shown.value >= x.countTo) x.displayText ?: grouped(x.countTo) else grouped(shown.value.roundToInt())
        CountText(text, alifbaFont, Modifier.align(Alignment.TopCenter))
        val vh = maxHeight - 52.dp
        Box(Modifier.align(Alignment.BottomCenter).size(minOf(maxWidth, vh * 1.5f), vh)) {
            when (x.visual) {
                "shelf_books" -> ShelfBooks(art, fill.value)
                "stars" -> SkyStars(art, fill.value)
                else -> StaffSparkles(art, x.visual, fill.value)
            }
        }
        if (taps == 0) TapHand(Modifier.align(Alignment.Center).offset(x = 30.dp, y = 30.dp))
    }
}

/** The bookcase, its three shelves filling with book spines from the left */
@Composable
private fun ShelfBooks(art: (String) -> String, fill: Float) {
    BoxWithConstraints(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        val w = minOf(maxWidth, maxHeight * 1.5f)
        val h = w / 1.5f
        Box(Modifier.size(w, h)) {
            AsyncImage(art("shelf_books"), contentDescription = null, contentScale = ContentScale.FillBounds, modifier = Modifier.fillMaxSize())
            Canvas(Modifier.fillMaxSize()) {
                val rows = listOf(0.10f to 0.35f, 0.383f to 0.633f, 0.667f to 0.917f)
                val perRow = 18
                val count = (fill * perRow * rows.size).roundToInt()
                val colours = listOf(Color(0xFFC96058), Color(0xFF588CC4), Color(0xFF7EB070), Color(0xFFE2AA56), Color(0xFF9C74BA), Color(0xFF60AAA8))
                val x0 = size.width * 0.085f; val x1 = size.width * 0.915f
                val bw = (x1 - x0) / perRow
                for (n in 0 until count) {
                    val (top, bottom) = rows[n / perRow]
                    val k = n % perRow
                    val hh = (bottom - top) * size.height * (0.72f + 0.2f * ((n * 37) % 10) / 10f)
                    val left = x0 + k * bw + 2f
                    val yb = bottom * size.height - 3f
                    drawRoundRect(colours[n % colours.size], Offset(left, yb - hh), Size(bw - 4f, hh), CornerRadius(4f))
                    drawRoundRect(ink, Offset(left, yb - hh), Size(bw - 4f, hh), CornerRadius(4f), style = Stroke(2f))
                }
            }
        }
    }
}

/** A night sky filling with stars */
@Composable
private fun SkyStars(art: (String) -> String, fill: Float) {
    BoxWithConstraints(Modifier.fillMaxSize().clip(RoundedCornerShape(20.dp)).background(Brush.verticalGradient(listOf(Color(0xFF18204A), Color(0xFF3A4C8E))))) {
        val count = (fill * 48).roundToInt()
        for (n in 0 until count) {
            val sx = ((n * 0.6180339f) % 1f) * 0.92f + 0.04f
            val sy = ((n * 0.3819660f + (n % 3) * 0.17f) % 1f) * 0.86f + 0.06f
            val sz = (14 + (n % 4) * 6).dp
            AsyncImage(art("stars"), contentDescription = null, contentScale = ContentScale.Fit, modifier = Modifier.offset(maxWidth * sx - sz / 2, maxHeight * sy - sz / 2).size(sz))
        }
    }
}

/** The staff, sparkles gathering round it */
@Composable
private fun StaffSparkles(art: (String) -> String, visual: String, fill: Float) {
    BoxWithConstraints(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        val h = maxHeight
        AsyncImage(art(visual), contentDescription = null, contentScale = ContentScale.Fit, modifier = Modifier.size(h * 0.43f, h))
        val count = (fill * 24).roundToInt()
        for (n in 0 until count) {
            val a = n * 2.39996f
            val r = h * (0.18f + 0.22f * ((n * 0.37f) % 1f))
            val sz = (12 + (n % 3) * 6).dp
            AsyncImage(art("stars"), contentDescription = null, contentScale = ContentScale.Fit,
                modifier = Modifier.offset(r * cos(a), h * 0.42f * sin(a)).size(sz))
        }
    }
}

// ---- counter, by steps: each labelled step is tapped once to add its amount ----
@Composable
private fun StepCounter(x: TreasureInteraction, art: (String) -> String, alifbaFont: FontFamily, done: () -> Unit) {
    val tapped = remember { mutableStateListOf<Int>() }
    val shown = remember { Animatable(0f) }
    val scope = rememberCoroutineScope()
    val total = tapped.sumOf { x.steps[it].add }
    BoxWithConstraints(Modifier.fillMaxSize()) {
        CountText(if (tapped.size == x.steps.size && x.displayText != null) x.displayText else grouped(shown.value.roundToInt()), alifbaFont, Modifier.align(Alignment.TopCenter))
        val stripW = minOf(maxWidth, (maxHeight - 120.dp) * 3.33f)
        Column(Modifier.align(Alignment.Center).padding(top = 30.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            AsyncImage(art(x.visual), contentDescription = null, contentScale = ContentScale.Fit, modifier = Modifier.size(stripW, stripW * 0.3f))
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.padding(top = 8.dp)) {
                x.steps.forEachIndexed { i, step ->
                    val on = i in tapped
                    Column(
                        Modifier.size((stripW - 24.dp) / x.steps.size, 58.dp).clip(RoundedCornerShape(14.dp)).background(if (on) safariGold else Color.White)
                            .border(2.dp, if (on) safariGold else Color(0xFFC9C5BC), RoundedCornerShape(14.dp))
                            .clickable(enabled = !on, onClickLabel = step.label) {
                                tapped += i
                                JourneySounds.play(JourneyEffect.Twinkle, pitch = 1f + tapped.size * 0.06f)
                                val to = tapped.sumOf { x.steps[it].add }.toFloat()
                                scope.launch { shown.animateTo(to, tween(400)) }
                                if (tapped.size == x.steps.size) scope.launch { delay(450); done() }
                            },
                        horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center
                    ) {
                        Text(step.label, fontFamily = alifbaFont, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = if (on) Color.White else ink, maxLines = 1)
                        Text("+${step.add}", fontFamily = alifbaFont, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = if (on) Color.White else ink.copy(alpha = 0.6f))
                    }
                }
            }
            // A dot for every one counted so far
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp), modifier = Modifier.padding(top = 10.dp)) {
                for (n in 0 until x.countTo) Box(Modifier.size(10.dp).background(if (n < total) safariGold else Color(0xFFE2DED4), CircleShape))
            }
        }
        if (tapped.isEmpty()) TapHand(Modifier.align(Alignment.Center).offset(x = -stripW * 0.4f, y = 60.dp))
    }
}

// ---- slice: swipes across the circle cut it; then it falls into equal slices ----
@Composable
private fun Slice(x: TreasureInteraction, alifbaFont: FontFamily, done: () -> Unit) {
    val cutsNeeded = 3
    val cuts = remember { mutableStateListOf<Float>() }
    val split = remember { Animatable(0f) }
    val scope = rememberCoroutineScope()
    BoxWithConstraints(Modifier.fillMaxSize()) {
        val r = minOf(maxWidth, maxHeight - 50.dp) * 0.42f
        val parts = (split.value * x.slices).toInt()
        CountText(if (split.value >= 1f) "${x.slices} parts" else if (cuts.isEmpty()) "" else "${cuts.size * 2} parts", alifbaFont, Modifier.align(Alignment.TopCenter))
        Canvas(
            Modifier.align(Alignment.BottomCenter).size(r * 2.2f).pointerInput(Unit) {
                var from = Offset.Zero
                var to = Offset.Zero
                detectDragGestures(
                    onDragStart = { from = it; to = it },
                    onDragEnd = {
                        if (cuts.size >= cutsNeeded) return@detectDragGestures
                        val c = Offset(size.width / 2f, size.height / 2f)
                        val d = to - from
                        val len = d.getDistance()
                        if (len < size.width * 0.35f) return@detectDragGestures
                        // Through the middle, more or less: the cut goes across at the swipe's angle
                        val cross = abs((c.x - from.x) * d.y - (c.y - from.y) * d.x) / len
                        if (cross > size.width * 0.3f) return@detectDragGestures
                        cuts += atan2(d.y, d.x)
                        JourneySounds.play(JourneyEffect.Snip)
                        if (cuts.size >= cutsNeeded) scope.launch {
                            delay(300)
                            split.animateTo(1f, tween(1400, easing = LinearEasing))
                            done()
                        }
                    }
                ) { change, _ -> change.consume(); to = change.position }
            }
        ) {
            val c = center
            val rp = r.toPx()
            if (split.value < 1f) {
                drawCircle(Color(0xFFE9B860), rp, c)
                drawCircle(Color(0xFFF2CF84), rp * 0.86f, c)
                drawCircle(ink, rp, c, style = Stroke(3.dp.toPx()))
                cuts.forEach { a ->
                    val v = Offset(cos(a), sin(a)) * rp
                    drawLine(ink, c - v, c + v, strokeWidth = 3.dp.toPx(), cap = StrokeCap.Round)
                }
                // Falling into equal slices, one line after another
                for (k in 0 until parts) {
                    val a = (2 * PI * k / x.slices).toFloat()
                    drawLine(ink, c, c + Offset(cos(a), sin(a)) * rp, strokeWidth = 2.dp.toPx())
                }
            } else {
                // The equal slices, drawn a little apart
                val sweep = 360f / x.slices
                for (k in 0 until x.slices) {
                    val mid = (k + 0.5f) * sweep * PI.toFloat() / 180f
                    val o = Offset(cos(mid), sin(mid)) * 4.dp.toPx()
                    drawArc(if (k % 2 == 0) Color(0xFFE9B860) else Color(0xFFF2CF84), k * sweep, sweep - 1.5f, true, c - Offset(rp, rp) + o, Size(rp * 2, rp * 2))
                }
            }
        }
        if (cuts.isEmpty()) {
            val move by rememberInfiniteTransition(label = "slHint").animateFloat(0f, 1f, infiniteRepeatable(tween(1400), RepeatMode.Restart), label = "slHintT")
            TapHand(Modifier.align(Alignment.BottomCenter).offset(x = r * (2 * move - 1), y = -r * 1.1f + r * 0.4f * move))
        }
    }
}

// ---- compare: two scrolls pulled open; their length matches their value ----
@Composable
private fun Compare(x: TreasureInteraction, art: (String) -> String, alifbaFont: FontFamily, done: () -> Unit) {
    val most = x.items.maxOf { it.value }.coerceAtLeast(1)
    val pulled = remember { x.items.map { Animatable(0f) } }
    val opened = remember { mutableStateListOf<Int>() }
    val scope = rememberCoroutineScope()
    BoxWithConstraints(Modifier.fillMaxSize()) {
        val rowH = maxHeight / x.items.size
        val handle = minOf(rowH * 0.8f, 90.dp)
        val longest = maxWidth - handle * 0.67f - 8.dp
        x.items.forEachIndexed { i, item ->
            val full = maxOf(longest * (item.value.toFloat() / most), 18.dp)
            val density = LocalDensity.current
            Box(
                Modifier.offset(y = rowH * i).size(maxWidth, rowH).pointerInput(i) {
                    val fullPx = with(density) { full.toPx() }
                    detectDragGestures { change, amount ->
                        change.consume()
                        if (i in opened) return@detectDragGestures
                        val now = (pulled[i].value + amount.x / fullPx).coerceIn(0f, 1f)
                        scope.launch { pulled[i].snapTo(now) }
                        if (now >= 0.98f) {
                            scope.launch { pulled[i].animateTo(1f) }
                            opened += i
                            JourneySounds.play(JourneyEffect.Page)
                            if (opened.size == x.items.size) scope.launch { delay(400); done() }
                        }
                    }
                }
            ) {
                // The paper pulled from the roll, lined, with its end rolled
                val paper = full * pulled[i].value
                Box(Modifier.offset(handle * 0.5f, rowH * 0.18f).size(paper, rowH * 0.5f).background(cream).border(2.dp, Color(0xFFD8C8A0)))
                if (paper > 6.dp) Box(Modifier.offset(handle * 0.5f + paper - 6.dp, rowH * 0.14f).size(12.dp, rowH * 0.58f).clip(RoundedCornerShape(6.dp)).background(Color(0xFFE8D7AE)).border(2.dp, ink, RoundedCornerShape(6.dp)))
                AsyncImage(art("scroll"), contentDescription = null, contentScale = ContentScale.Fit, modifier = Modifier.offset(y = rowH * 0.02f).size(handle * 0.67f, rowH * 0.8f))
                if (i in opened) Text(
                    "${item.label} · ${item.value}", fontFamily = alifbaFont, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = ink, maxLines = 1,
                    modifier = Modifier.offset(handle * 0.75f, rowH * 0.7f)
                ) else Text(item.label, fontFamily = alifbaFont, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = ink.copy(alpha = 0.55f), modifier = Modifier.offset(handle * 0.75f, rowH * 0.7f))
                if (i == (0 until x.items.size).firstOrNull { it !in opened } && pulled[i].value == 0f) {
                    val move by rememberInfiniteTransition(label = "cpHint$i").animateFloat(0f, 1f, infiniteRepeatable(tween(1400), RepeatMode.Restart), label = "cpHintT$i")
                    TapHand(Modifier.offset(handle * 0.5f + 60.dp * move, rowH * 0.25f))
                }
            }
        }
    }
}

// ---- fill: each tap fills the jar a share of the way with soft light ----
@Composable
private fun Fill(x: TreasureInteraction, art: (String) -> String, done: () -> Unit) {
    var taps by remember { mutableIntStateOf(0) }
    val level = remember { Animatable(0f) }
    val scope = rememberCoroutineScope()
    val full = taps >= x.taps
    BoxWithConstraints(
        Modifier.fillMaxSize().clickable(interactionSource = remember { MutableInteractionSource() }, indication = null, enabled = !full) {
            taps += 1
            JourneySounds.play(JourneyEffect.Twinkle, pitch = 1f + taps * 0.08f)
            scope.launch { level.animateTo(taps / x.taps.toFloat(), spring(dampingRatio = 0.6f, stiffness = 120f)) }
            if (taps >= x.taps) scope.launch { delay(700); done() }
        },
        contentAlignment = Alignment.Center
    ) {
        val h = maxHeight
        val w = h * 0.667f
        Box(Modifier.size(w, h)) {
            if (full) Box(Modifier.requiredSize(h * 1.2f).align(Alignment.Center).alpha(0.7f).background(Brush.radialGradient(listOf(light, light.copy(alpha = 0f))), CircleShape))
            // The light inside the jar: 0.2 to 0.8 across, 0.32 to 0.9 down its picture
            Canvas(Modifier.fillMaxSize()) {
                val left = size.width * 0.2f; val right = size.width * 0.8f
                val top = size.height * 0.32f; val bottom = size.height * 0.9f
                val lh = (bottom - top) * level.value
                if (lh > 0f) drawRoundRect(Brush.verticalGradient(listOf(Color(0xFFFFF2B8), Color(0xFFFFCC55)), startY = bottom - lh, endY = bottom), Offset(left, bottom - lh), Size(right - left, lh), CornerRadius(18.dp.toPx()))
                for (k in 1 until x.taps) {
                    val y = bottom - (bottom - top) * k / x.taps
                    drawLine(Color.White.copy(alpha = 0.7f), Offset(right - 16.dp.toPx(), y), Offset(right - 4.dp.toPx(), y), strokeWidth = 2.dp.toPx())
                }
            }
            AsyncImage(art(x.visual), contentDescription = null, contentScale = ContentScale.FillBounds, modifier = Modifier.fillMaxSize())
        }
        if (taps == 0) TapHand(Modifier.offset(x = w * 0.2f, y = h * 0.15f))
    }
}

// ---- find-card: a row of surah first pages, each opening with the Bismillah but one: tap that one ----
@Composable
private fun FindOddCard(x: TreasureInteraction, art: (String) -> String, done: () -> Unit) {
    var found by remember { mutableStateOf(false) }
    val wobble = remember { x.let { List(it.cards) { Animatable(0f) } } }
    val scope = rememberCoroutineScope()
    BoxWithConstraints(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        val gap = 10.dp
        val cw = minOf((maxWidth - gap * (x.cards - 1)) / x.cards, maxHeight * 0.714f)
        val ch = cw * 1.4f
        Row(horizontalArrangement = Arrangement.spacedBy(gap), verticalAlignment = Alignment.CenterVertically) {
            for (i in 0 until x.cards) {
                val odd = i == x.odd
                Box(
                    Modifier.size(cw, ch).rotate(wobble[i].value).scale(if (found && odd) 1.12f else 1f)
                        .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null, enabled = !found) {
                            if (odd) {
                                found = true
                                JourneySounds.play(JourneyEffect.Twinkle)
                                done()
                            } else {
                                JourneySounds.play(JourneyEffect.Thud)
                                scope.launch { for (a in listOf(-8f, 7f, -5f, 3f, 0f)) wobble[i].animateTo(a, tween(60)) }
                            }
                        }
                ) {
                    // A surah's first page: the Bismillah above its verses. At-Tawbah's (the odd one) has none: its
                    // verses start at the top. page_card leaves rows 60 to 200 of its 420 blank for either.
                    AsyncImage(art("page_card"), contentDescription = null, contentScale = ContentScale.FillBounds, modifier = Modifier.fillMaxSize())
                    if (odd) {
                        Canvas(Modifier.fillMaxSize()) {
                            for (row in listOf(80f, 112f, 144f, 176f, 208f)) {
                                val y = size.height * row / 420f
                                drawLine(verseLine, Offset(size.width * 70f / 300f, y), Offset(size.width * 230f / 300f, y), size.height * 6f / 420f)
                            }
                        }
                        if (found) Box(Modifier.fillMaxSize().padding(cw * 0.03f).border(4.dp, safariGold, RoundedCornerShape(14.dp)))
                    } else Box(Modifier.fillMaxWidth().padding(top = ch * 56f / 420f).height(ch * 148f / 420f), contentAlignment = Alignment.Center) {
                        Text(
                            BISMILLAH_LINES, fontSize = (cw.value * 0.1f).sp, lineHeight = (cw.value * 0.145f).sp, fontWeight = FontWeight.Bold,
                            color = Color(0xFF1E5C46), textAlign = TextAlign.Center, maxLines = 3
                        )
                    }
                }
            }
        }
    }
}

// ---- find-hidden: tap the wax seal; the letter opens on its glowing decoration ----
@Composable
private fun FindHidden(x: TreasureInteraction, art: (String) -> String, done: () -> Unit) {
    val open = remember { Animatable(0f) }
    val scope = rememberCoroutineScope()
    var tapped by remember { mutableStateOf(false) }
    BoxWithConstraints(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        val w = minOf(maxWidth, maxHeight * 1.4f)
        val h = w / 1.4f
        Box(
            Modifier.size(w, h).clickable(interactionSource = remember { MutableInteractionSource() }, indication = null, enabled = !tapped) {
                tapped = true
                JourneySounds.play(JourneyEffect.Page)
                scope.launch { open.animateTo(1f, tween(800)); done() }
            }
        ) {
            AsyncImage(art(x.visual), contentDescription = null, contentScale = ContentScale.Fit, modifier = Modifier.fillMaxSize().alpha(1f - open.value))
            AsyncImage(art("letter_read"), contentDescription = null, contentScale = ContentScale.Fit, modifier = Modifier.fillMaxSize().alpha(open.value))
            if (open.value >= 1f) {
                val pulse by rememberInfiniteTransition(label = "fhGlow").animateFloat(0.4f, 0.9f, infiniteRepeatable(tween(700), RepeatMode.Reverse), label = "fhGlowT")
                Box(Modifier.offset(w * 0.5f - h * 0.22f, h * 0.28f - h * 0.22f).size(h * 0.44f).alpha(pulse).background(Brush.radialGradient(listOf(light, light.copy(alpha = 0f))), CircleShape))
            }
            // The Bismillah in the letter's glow, at its top
            Box(Modifier.fillMaxWidth().height(h * 0.56f).alpha(open.value), contentAlignment = Alignment.Center) {
                Text(BISMILLAH, fontSize = (h.value * 0.075f).sp, lineHeight = (h.value * 0.12f).sp, fontWeight = FontWeight.Bold, color = Color(0xFF8A5A00), textAlign = TextAlign.Center, maxLines = 1)
            }
            if (!tapped) TapHand(Modifier.offset(w * 0.5f, h * 0.58f))
        }
    }
}

// ---- world-lights: spin the globe; small lights appear across every continent ----

/** Where the lights are on the globe's map strip, as shares of it (on the continents of globe_lights) */
private val LIGHTS = listOf(
    Offset(0.17f, 0.30f), Offset(0.22f, 0.45f), Offset(0.26f, 0.62f), Offset(0.25f, 0.80f), Offset(0.48f, 0.22f), Offset(0.51f, 0.48f),
    Offset(0.52f, 0.66f), Offset(0.63f, 0.25f), Offset(0.72f, 0.30f), Offset(0.78f, 0.42f), Offset(0.68f, 0.40f), Offset(0.85f, 0.70f), Offset(0.44f, 0.30f)
)

@Composable
private fun WorldLights(x: TreasureInteraction, art: (String) -> String, done: () -> Unit) {
    var turn by remember { mutableFloatStateOf(0f) }
    var spun by remember { mutableFloatStateOf(0f) }
    var complete by remember { mutableStateOf(false) }
    val density = LocalDensity.current
    BoxWithConstraints(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        val d = minOf(maxWidth, maxHeight) * 0.92f
        val dpx = with(density) { d.toPx() }
        // One full turn is the strip's whole width: twice the globe's
        val lit = ((spun / (2 * dpx)) * LIGHTS.size).toInt().coerceAtMost(LIGHTS.size)
        Box(
            Modifier.size(d).shadow(8.dp, CircleShape).clip(CircleShape).pointerInput(Unit) {
                detectDragGestures { change, amount ->
                    change.consume()
                    turn -= amount.x
                    spun += abs(amount.x)
                    if (!complete && spun >= 2 * dpx) { complete = true; done() }
                }
            }
        ) {
            val off = ((turn % (2 * dpx)) + 2 * dpx) % (2 * dpx)
            val offDp = with(density) { off.toDp() }
            AsyncImage(art(x.visual), contentDescription = null, contentScale = ContentScale.FillBounds, modifier = Modifier.offset(x = -offDp).requiredSize(d * 2, d))
            AsyncImage(art(x.visual), contentDescription = null, contentScale = ContentScale.FillBounds, modifier = Modifier.offset(x = d * 2 - offDp).requiredSize(d * 2, d))
            // The lights lit so far, wherever they are on the side facing us
            Canvas(Modifier.fillMaxSize()) {
                LIGHTS.take(lit).forEach { p ->
                    var lx = p.x * 2 * size.width - off
                    if (lx < -size.width) lx += 2 * size.width
                    if (lx > size.width * 1.0f) lx -= 2 * size.width
                    if (lx in 0f..size.width) {
                        val c = Offset(lx, p.y * size.height)
                        drawCircle(Brush.radialGradient(listOf(light, light.copy(alpha = 0f)), c, 22.dp.toPx()), 22.dp.toPx(), c)
                        drawCircle(Color(0xFFFFF6D0), 5.dp.toPx(), c)
                    }
                }
                // A ball, not a flat map: light on its left, shade on its right
                drawCircle(Brush.radialGradient(listOf(Color.White.copy(alpha = 0.25f), Color.Transparent, Color(0x55102040)), Offset(size.width * 0.35f, size.height * 0.3f), size.width * 0.8f))
            }
        }
        if (spun == 0f) {
            val move by rememberInfiniteTransition(label = "wlHint").animateFloat(0f, 1f, infiniteRepeatable(tween(1300), RepeatMode.Restart), label = "wlHintT")
            TapHand(Modifier.offset(x = d * 0.25f - d * 0.5f * move, y = d * 0.1f))
        }
    }
}
