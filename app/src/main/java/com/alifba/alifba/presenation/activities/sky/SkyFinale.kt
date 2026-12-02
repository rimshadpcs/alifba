package com.alifba.alifba.presenation.activities.sky

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.drag
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.Icon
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
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChange
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.alifba.alifba.presenation.activities.activityInk
import com.alifba.alifba.presenation.activities.books.Book
import com.alifba.alifba.presenation.activities.books.BookInteraction
import com.alifba.alifba.presenation.activities.books.PageStage
import com.alifba.alifba.presenation.activities.books.SayLine
import com.alifba.alifba.presenation.activities.books.WuduPanel
import com.alifba.alifba.presenation.activities.journey.JourneyEffect
import com.alifba.alifba.presenation.activities.journey.JourneySounds
import com.alifba.alifba.presenation.activities.safari.SafariCopy
import com.alifba.alifba.presenation.activities.safari.safariGold
import kotlinx.coroutines.Job
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

// The night sky's finale, a scene of its own: a caravan lost in the night desert, looking north to a far town gate under
// the Plough and the Pole Star. First the Plough's pointers show the way to the Pole Star, which is tapped; then the
// caravan is dragged north towards it (it only moves while dragged towards the gate) until it reaches the gate. Dawn
// comes, the stars fade, and the words to say follow in the panel Amazing Quran's finale uses (WuduPanel with
// WuduThenSay), then the outro, until Done. Leaving early keeps nothing. iOS: SkyFinale.swift.

/** The finale, in turn: its intro, the steps (with the prompt), dawn with its lines, the words to say, then the outro */
private enum class Caravan { INTRO, PLAY, DAWN, SAY, OUTRO }

private const val FIND_POLE_STAR = "find-pole-star"
private const val LEAD_CARAVAN = "lead-caravan"

private val dawnSky = Color(0xFF8FB8E8)
private val dawnLow = Color(0xFFFFB38A)
private val dawnHigh = Color(0xFFFFE3B0)
private val sandDark = Color(0xFF6B4E2E)
private val gateLight = Color(0xFFFFD27A)

/** The horizon, the Pole Star and the gate's bottom, and where the caravan starts (shares of the width, and of the height u) */
private const val HORIZON = 0.40f
private val POLE = Offset(0.5f, 0.10f)
private val GATE_BOTTOM = Offset(0.5f, 0.42f)
private val CARAVAN_START = Offset(0.28f, 0.86f)

/** The Plough's seven stars, the connect shape's points mapped into x 0.62–0.92 of the width and y 0.06–0.30u */
private val PLOUGH = shapePoints("plough", 7).map { Offset(0.62f + 0.30f * it.x, 0.06f + 0.24f * it.y) }

/** The finale sky's stars: where (shares of the width, and of u), their radius in dp, and their twinkle (seconds a cycle, phase in radians) */
private class NightStar(val x: Float, val y: Float, val r: Float, val period: Float, val phase: Float)

/** 40 stars from the shared generator (seed 7), each drawn x, y, radius, period, phase, as the panorama's are */
private val NIGHT_STARS = SkyRandom(7).let { rnd ->
    List(40) { NightStar(rnd.next(), 0.02f + 0.36f * rnd.next(), 1f + rnd.next(), 2f + 2f * rnd.next(), 2 * PI.toFloat() * rnd.next()) }
}

@Composable
internal fun SkyFinaleScene(
    a: Sky, alifbaFont: FontFamily, isTablet: Boolean,
    say: (List<String?>) -> Unit, sayAndWait: suspend (String?) -> Unit, litWord: (String?) -> Int?,
    onLeave: () -> Unit, onFinish: () -> Unit
) {
    val scope = rememberCoroutineScope()
    val f = a.finale
    val steps = remember(a) { f.steps.filter { it == FIND_POLE_STAR || it == LEAD_CARAVAN }.ifEmpty { listOf(FIND_POLE_STAR, LEAD_CARAVAN) } }
    var phase by remember { mutableStateOf(Caravan.INTRO) }
    var stepAt by remember { mutableIntStateOf(0) }
    var poleFound by remember { mutableStateOf(false) }
    val shine = remember { Animatable(0f) }
    val goldLine = remember { Animatable(0f) }
    var pointerBright by remember { mutableStateOf(false) }
    /** The screen's size and the caravan's middle, in pixels */
    var area by remember { mutableStateOf(Size(1f, 1f)) }
    var caravan by remember { mutableStateOf<Offset?>(null) }
    val prints = remember { mutableStateListOf<Offset>() }
    var walked by remember { mutableFloatStateOf(0f) }
    /** A drag the wrong way: the chevron shows the way for 1.5 s */
    var wrongWay by remember { mutableIntStateOf(0) }
    var chevron by remember { mutableStateOf(false) }
    var arrived by remember { mutableStateOf(false) }
    val caravanAlpha = remember { Animatable(1f) }
    val gateGlow = remember { Animatable(0f) }
    val dawn = remember { Animatable(0f) }
    val time = remember { mutableFloatStateOf(0f) }
    /** Drag movements shorter than this are ignored */
    val minMove = with(LocalDensity.current) { 0.5.dp.toPx() }
    /** What's under way towards the next stage (the wait before dawn, dawn itself): stopped when back steps out of it */
    val stageJobs = remember { mutableListOf<Job>() }
    /** Bumped to play the intro again, and to start the words to say again from their beginning */
    var introRun by remember { mutableIntStateOf(0) }
    var sayRun by remember { mutableIntStateOf(0) }

    LaunchedEffect(Unit) {
        val start = withFrameNanos { it }
        while (true) withFrameNanos { time.floatValue = (it - start) / 1_000_000_000f }
    }
    LaunchedEffect(wrongWay) {
        if (wrongWay == 0) return@LaunchedEffect
        chevron = true
        delay(1500)
        chevron = false
    }

    fun gate() = Offset(GATE_BOTTOM.x * area.width, GATE_BOTTOM.y * area.height)
    fun start() = Offset(CARAVAN_START.x * area.width, CARAVAN_START.y * area.height)
    /** The caravan shrinks from 1 to 0.5 as it goes north, by how far it has come */
    fun scaleAt(c: Offset): Float {
        val whole = (start() - gate()).getDistance()
        val come = if (whole > 0f) 1f - (c - gate()).getDistance() / whole else 0f
        return 1f - 0.5f * come.coerceIn(0f, 1f)
    }

    fun toPrompt() {
        if (phase != Caravan.INTRO) return
        phase = Caravan.PLAY
        say(listOf(f.clip("prompt")))
    }

    /** Dawn: the sky lightens while its lines are said; then the words to say */
    fun startDawn() {
        phase = Caravan.DAWN
        stageJobs += scope.launch {
            val sky = launch { dawn.animateTo(1f, tween(3000)) }
            sayAndWait(f.clip("done"))
            sky.join()
            if (phase == Caravan.DAWN) phase = Caravan.SAY
        }
    }

    fun nextStep() {
        stepAt += 1
        if (stepAt >= steps.size) startDawn()
    }

    fun tapSky(p: Offset) {
        val u = area.height
        val pole = Offset(POLE.x * area.width, POLE.y * u)
        if ((p - pole).getDistance() <= 0.08f * u) {
            poleFound = true
            JourneySounds.play(JourneyEffect.Twinkle)
            scope.launch { shine.animateTo(1f, tween(500)) }
            scope.launch { goldLine.animateTo(1f, tween(600)) }
            // The caravan can be led straight away; with no caravan to lead, dawn comes 1 s later
            if (stepAt + 1 < steps.size) stepAt += 1
            else stageJobs += scope.launch { delay(1000); nextStep() }
        } else if (p.y <= HORIZON * u) {
            JourneySounds.play(JourneyEffect.Thud)
            pointerBright = true
        }
    }

    fun arrive() {
        arrived = true
        JourneySounds.play(JourneyEffect.Twinkle)
        stageJobs += scope.launch {
            coroutineScope {
                launch { caravanAlpha.animateTo(0f, tween(600)) }
                gateGlow.animateTo(1f, tween(600))
            }
            nextStep()
        }
    }

    /** One drag movement [d]: towards the gate (within 40°) it moves by its share along the way; otherwise the chevron shows the way */
    fun moveCaravan(d: Offset) {
        val c = caravan ?: return
        val u = area.height
        val toGate = gate() - c
        val dist = toGate.getDistance()
        val len = d.getDistance()
        if (dist < 1f || len < minMove) return
        val g = toGate / dist
        val along = d.x * g.x + d.y * g.y
        if (along / len >= cos(40f * PI.toFloat() / 180f)) {
            val move = min(along, dist)
            val next = c + g * move
            caravan = next
            walked += move
            while (walked >= 0.03f * u) {
                walked -= 0.03f * u
                // At its feet
                prints += next + Offset(0f, 0.08f * u * scaleAt(next))
            }
            if ((next - gate()).getDistance() <= 0.05f * u) arrive()
        } else wrongWay += 1
    }

    /** The game back to its start: the Pole Star not found, the caravan where it starts, the night back */
    fun resetGame() {
        stageJobs.forEach { it.cancel() }
        stageJobs.clear()
        stepAt = 0
        poleFound = false
        pointerBright = false
        prints.clear()
        walked = 0f
        chevron = false
        arrived = false
        caravan = start()
        scope.launch { shine.snapTo(0f) }
        scope.launch { goldLine.snapTo(0f) }
        scope.launch { caravanAlpha.snapTo(1f) }
        scope.launch { gateGlow.snapTo(0f) }
        scope.launch { dawn.snapTo(0f) }
    }

    /**
     * Back, one checkpoint (as the journeys'): the intro -> the game (from its start) -> dawn's lines -> the words to
     * say -> the outro. From the intro it leaves the finale as its X does.
     */
    fun back() {
        when (phase) {
            Caravan.INTRO -> onLeave()
            Caravan.PLAY -> { resetGame(); phase = Caravan.INTRO; introRun += 1 }
            Caravan.DAWN -> { resetGame(); phase = Caravan.PLAY; say(listOf(f.clip("prompt"))) }
            Caravan.SAY -> { stageJobs.forEach { it.cancel() }; stageJobs.clear(); startDawn() }
            Caravan.OUTRO -> { say(emptyList()); sayRun += 1; phase = Caravan.SAY }
        }
    }

    // The intro is said (and shown for 1.5 s at least), then the prompt; again when back returns to it
    LaunchedEffect(introRun) {
        coroutineScope {
            launch { delay(1500) }
            sayAndWait(f.clip("intro"))
        }
        toPrompt()
    }

    BackHandler { if (phase == Caravan.OUTRO) onFinish() else onLeave() }

    val step = steps.getOrNull(stepAt)
    BoxWithConstraints(
        Modifier.fillMaxSize().background(skyNavy).pointerInput(Unit) {
            awaitEachGesture {
                val down = awaitFirstDown()
                val now = if (phase == Caravan.PLAY) steps.getOrNull(stepAt) else null
                val c = caravan
                if (now == LEAD_CARAVAN && !arrived && c != null && (down.position - c).getDistance() <= 0.15f * area.height) {
                    down.consume()
                    drag(down.id) { change ->
                        if (!arrived) moveCaravan(change.positionChange())
                        change.consume()
                    }
                } else if (awaitSkyTap(down) && now == FIND_POLE_STAR && !poleFound) tapSky(down.position)
            }
        }
    ) {
        val W = maxWidth
        val u = maxHeight
        val wpx = constraints.maxWidth.toFloat()
        val hpx = constraints.maxHeight.toFloat()
        LaunchedEffect(wpx, hpx) {
            area = Size(wpx, hpx)
            if (caravan == null) caravan = Offset(CARAVAN_START.x * wpx, CARAVAN_START.y * hpx)
        }
        AsyncImage(a.art("finale_desert"), contentDescription = null, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
        val pointersOn = step == FIND_POLE_STAR && !poleFound && (phase == Caravan.INTRO || phase == Caravan.PLAY)
        Canvas(Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val d = dawn.value
            val horizon = HORIZON * h
            // The sky band, lightening at dawn, and the dawn's glow rising from the horizon
            drawRect(lerp(skyNavy, dawnSky, d), size = Size(w, horizon))
            if (d > 0f) {
                val top = horizon * (1f - d)
                drawRect(
                    Brush.verticalGradient(listOf(Color.Transparent, dawnHigh.copy(alpha = d), dawnLow.copy(alpha = d)), startY = top, endY = horizon),
                    topLeft = Offset(0f, top), size = Size(w, horizon - top)
                )
            }
            val night = 1f - d
            if (night > 0f) {
                val t = time.floatValue
                for (s in NIGHT_STARS) {
                    val k = 0.6f + 0.3f * sin(2 * PI.toFloat() * t / s.period + s.phase)
                    drawCircle(Color.White.copy(alpha = k * night), s.r.dp.toPx(), Offset(s.x * w, s.y * h))
                }
                val plough = PLOUGH.map { Offset(it.x * w, it.y * h) }
                val pole = Offset(POLE.x * w, POLE.y * h)
                // The pointers (the Plough's last two stars) glow faintly, with a dotted line towards the Pole Star
                if (pointersOn) {
                    val glow = if (pointerBright) 0.85f else 0.3f
                    for (i in 5..6) drawCircle(Brush.radialGradient(listOf(Color.White.copy(alpha = glow), Color.White.copy(alpha = 0f)), plough[i], 0.03f * h), 0.03f * h, plough[i])
                    // Dotted, from point 7 to 0.04u short of the Pole Star
                    val from = plough[6]
                    val gap = (pole - from).getDistance()
                    val dir = (pole - from) / gap
                    var s = 0.025f * h
                    while (s <= gap - 0.04f * h) { drawCircle(Color.White.copy(alpha = glow), 1.5.dp.toPx(), from + dir * s); s += 0.025f * h }
                }
                plough.forEach { drawCircle(Color.White.copy(alpha = night), 3.dp.toPx(), it) }
                // Found: the Pole Star's rays, and a faint gold line from it down to the gate
                if (shine.value > 0f) for (k in 0 until 8) {
                    val ang = k * PI.toFloat() / 4
                    val dir = Offset(cos(ang), sin(ang))
                    drawLine(Color.White.copy(alpha = 0.9f * shine.value * night), pole + dir * (0.03f * h), pole + dir * ((0.03f + 0.04f * shine.value) * h), strokeWidth = 2.dp.toPx(), cap = StrokeCap.Round)
                }
                if (goldLine.value > 0f) {
                    val from = pole
                    val to = Offset(GATE_BOTTOM.x * w, (GATE_BOTTOM.y - 0.20f) * h)
                    drawLine(safariGold.copy(alpha = 0.5f * night), from, from + (to - from) * goldLine.value, strokeWidth = 2.dp.toPx(), cap = StrokeCap.Round)
                }
            }
            // The caravan's footprints in the sand
            prints.forEach { drawCircle(sandDark.copy(alpha = 0.5f), 0.006f * h, it) }
            // The gate glows once the caravan reaches it
            if (gateGlow.value > 0f) {
                val c = Offset(GATE_BOTTOM.x * w, (GATE_BOTTOM.y - 0.10f) * h)
                drawCircle(Brush.radialGradient(listOf(gateLight.copy(alpha = 0.8f * gateGlow.value), gateLight.copy(alpha = 0f)), c, 0.2f * h), 0.2f * h, c)
            }
        }
        // The Pole Star
        AsyncImage(
            a.art("star_bright"), contentDescription = null, contentScale = ContentScale.Fit,
            modifier = Modifier.offset(W * POLE.x - u * 0.025f, u * POLE.y - u * 0.025f).size(u * 0.05f).graphicsLayer {
                val k = 1f + 0.4f * shine.value
                scaleX = k
                scaleY = k
                alpha = 1f - dawn.value
            }
        )
        // The town gate, far away to the north
        AsyncImage(
            a.art("town_gate"), contentDescription = null, contentScale = ContentScale.Fit, alignment = Alignment.BottomCenter,
            modifier = Modifier.offset(W * GATE_BOTTOM.x - u * 0.10f, u * GATE_BOTTOM.y - u * 0.20f).size(u * 0.20f)
        )
        // The caravan (fitted in a 0.4u by 0.16u box), and the chevron showing the way when dragged the wrong way
        val c = caravan
        if (c != null) {
            val ch = 0.16f * hpx
            val cw = 0.4f * hpx
            val k = scaleAt(c)
            AsyncImage(
                a.art("caravan"), contentDescription = null, contentScale = ContentScale.Fit,
                modifier = Modifier.size(W * (cw / wpx), u * (ch / hpx)).graphicsLayer {
                    translationX = c.x - cw / 2
                    translationY = c.y - ch / 2
                    scaleX = k
                    scaleY = k
                    alpha = caravanAlpha.value
                }
            )
            if (chevron && !arrived) Canvas(Modifier.fillMaxSize()) {
                val toGate = gate() - c
                val dist = toGate.getDistance()
                if (dist > 1f) {
                    val g = toGate / dist
                    val n = Offset(-g.y, g.x)
                    val s = 0.03f * size.height
                    val p = c + g * (0.12f * size.height)
                    val arrow = Path().apply {
                        val back = p - g * s
                        moveTo(back.x + n.x * s, back.y + n.y * s)
                        lineTo(p.x, p.y)
                        lineTo(back.x - n.x * s, back.y - n.y * s)
                    }
                    drawPath(arrow, safariGold, style = Stroke(0.012f * size.height, cap = StrokeCap.Round, join = StrokeJoin.Round))
                }
            }
        }

        // ---- the dialog: the intro, the prompt, then dawn's lines ----
        val dialog: Pair<List<String>, String?>? = when (phase) {
            Caravan.INTRO -> listOf(f.intro) to f.clip("intro")
            Caravan.PLAY -> listOf(f.prompt) to f.clip("prompt")
            Caravan.DAWN -> f.doneLines to f.clip("done")
            else -> null
        }
        dialog?.let { (lines, clip) ->
            SkyDialog(lines, litWord(clip), alifbaFont, isTablet, tapHint = phase == Caravan.DAWN, modifier = Modifier.align(Alignment.TopCenter)) {
                when (phase) {
                    Caravan.INTRO -> toPrompt()
                    Caravan.PLAY -> say(listOf(f.clip("prompt")))
                    Caravan.DAWN -> phase = Caravan.SAY
                    else -> Unit
                }
            }
        }
        // Leaving before the end: nothing is kept
        if (phase == Caravan.INTRO || phase == Caravan.PLAY || phase == Caravan.DAWN) Box(
            Modifier.align(Alignment.TopEnd).windowInsetsPadding(WindowInsets.safeDrawing).padding(top = 10.dp, end = 16.dp)
                .size(36.dp).shadow(3.dp, CircleShape).clip(CircleShape).background(activityInk)
                .clickable(onClickLabel = SafariCopy.CLOSE) { JourneySounds.play(JourneyEffect.Click); onLeave() },
            contentAlignment = Alignment.Center
        ) { Icon(Icons.Rounded.Close, contentDescription = SafariCopy.CLOSE, tint = Color.White, modifier = Modifier.size(20.dp)) }

        // ---- the words to say, in Amazing Quran's panel; at their end the outro, and it stays until Done ----
        if (phase == Caravan.SAY || phase == Caravan.OUTRO) {
            val book = remember(a) { Book(a.id, a.version, a.premium, a.storagePath, a.title, "", "", a.badgeId, a.badgeLabel, emptyList(), emptyList()) }
            val stage = remember(sayRun) { PageStage(0, 0) }
            val words = remember(a) { BookInteraction.WuduThenSay("", emptyList(), listOf(SayLine(f.say.arabic, f.say.transliteration, f.say.meaning)), f.outro) }
            val clipOf = { name: String -> f.clip(when (name) { "say_1_arabic" -> "sayArabic"; "say_1_meaning" -> "sayMeaning"; else -> name }) }
            BoxWithConstraints(Modifier.fillMaxSize().background(Color(0x991F2A44)).clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) {}, contentAlignment = Alignment.Center) {
                val textSize = (maxHeight.value * 0.05f).coerceIn(16f, 24f).sp
                Box(
                    Modifier.windowInsetsPadding(WindowInsets.safeDrawing).padding(16.dp).widthIn(max = 620.dp).heightIn(max = maxHeight - 32.dp)
                        .shadow(12.dp, RoundedCornerShape(26.dp)).clip(RoundedCornerShape(26.dp)).background(Color.White).border(3.dp, safariGold, RoundedCornerShape(26.dp))
                ) {
                    WuduPanel(
                        book, words, stage, textSize, alifbaFont,
                        litWord = { name -> litWord(clipOf(name)) },
                        say = { names -> say(names.map { clipOf(it) }) },
                        onDoors = { phase = Caravan.OUTRO }
                    )
                    if (phase == Caravan.OUTRO) Text(
                        SkyCopy.DONE, fontFamily = alifbaFont, fontWeight = FontWeight.Bold, fontSize = 17.sp, color = Color.White,
                        modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 10.dp).shadow(4.dp, CircleShape).clip(CircleShape).background(safariGold)
                            .clickable { JourneySounds.play(JourneyEffect.Click); onFinish() }.padding(horizontal = 28.dp, vertical = 9.dp)
                    )
                    Box(
                        Modifier.align(Alignment.TopEnd).padding(10.dp).size(36.dp).clip(CircleShape).background(activityInk)
                            .clickable(onClickLabel = SafariCopy.CLOSE) {
                                JourneySounds.play(JourneyEffect.Click)
                                if (phase == Caravan.OUTRO) onFinish() else onLeave()
                            },
                        contentAlignment = Alignment.Center
                    ) { Icon(Icons.Rounded.Close, contentDescription = SafariCopy.CLOSE, tint = Color.White, modifier = Modifier.size(20.dp)) }
                }
            }
        }

        // Back, at the top left as on the sky: one stage back (never greyed out: from the intro it leaves the finale)
        CheckpointBack(isTablet, enabled = true) { back() }
    }
}
