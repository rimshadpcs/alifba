package com.alifba.alifba.presenation.write

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.alifba.alifba.ui_components.widgets.LessonCircleButton
import com.alifba.alifba.ui_components.widgets.LessonTheme
import com.alifba.alifba.ui_components.widgets.buttons.SoundEffectManager
import kotlinx.coroutines.delay
import kotlin.math.max
import kotlin.math.min

/** The numbers are the same in WriteTraceStep.swift: dp on the screen, before the tablet scale */
object WriteTraceRules {
    const val ROUNDS = 3
    /** How near the arrow a drag must start, how far off the line it may wander, how near a dot a tap must be */
    const val GRAB = 56f; const val FOLLOW = 46f; const val DOT = 52f
    /** How far ahead on the line the finger may pull it at once, in the letter's own units */
    const val AHEAD = 62f
    /** The last bit of a line (letter units), where a finger this near its end (dp) has finished it */
    const val END_RUN = 46f; const val END = 32f
    /** The pen's speed when the letter writes itself, in the letter's units a second */
    const val PEN = 330f
    /** A whole word stands smaller, so it has the card's edges, and the finger must stay nearer its line (letter units) or it could skip a small loop */
    const val WORD_EDGE = 14f; const val WORD_FOLLOW = 80f
    /** How far off a doubled mark's line the finger may wander, in dp */
    const val MARK_FOLLOW = 24f
    /** How strong the letter's picture is behind each try */
    val PICTURE = listOf(0.5f, 0.22f, 0f)

    /** As big as the card allows, with room for the whole picture. [k] is the tablet scale in pixels. */
    fun fit(letter: WriteLetter, size: Size, k: Float, word: Boolean = false) = WriteFit(letter.box, size, (if (word) WORD_EDGE else 34f) * k, minOf(1.15f * k, (size.width - 12 * k) / letter.reach[0], (size.height - 12 * k) / letter.reach[1]))

    /** [FOLLOW] in letter units for a mark's line. Nearer on a little circle: from its middle a finger would reach all of it at once. */
    fun follow(line: WriteLine, scale: Float, k: Float) = min(FOLLOW * k / scale, if (line.closed) (line.bounds[2] - line.bounds[0]) * 0.35f else Float.MAX_VALUE)

    /** Where on [line] a finger at [q] (letter units) pulls the pen, from [s]. [follow] is in letter units too. */
    fun pull(line: WriteLine, s: Float, q: Offset, follow: Float): Float {
        var best = follow; var to = s
        for (i in line.at.indices) {
            val at = line.at[i]
            if (at <= s) continue
            if (at > s + AHEAD) break
            val far = (line.points[i] - q).getDistance()
            if (far < best) { best = far; to = at }
        }
        return to
    }

    fun ends(line: WriteLine, s: Float, q: Offset, near: Float) = s >= line.length - 14 || (s >= line.length - END_RUN && (line.points.last() - q).getDistance() < near)
}

private enum class TracePhase { Watch, Line, Dot, Cheer }

/**
 * Tracing a letter: it writes itself once, then the child traces it three times. Help fades: the letter's picture behind it
 * with arrows and dots, then a paler picture with dots, then only the letter's pale shape. The finger pulls an arrow along each stroke in order, then taps the dots on.
 * [plain]: the lesson's last page. No picture and no writing-itself first; the dotted line and arrows stay every try, and at the end
 * the three tries stand side by side (plan: iosApp/write-letters/shapes/closing.py). iOS: WriteTraceStep.swift.
 * [written] and [ahead]: the other letters of a whole word (WriteJoinWholeStep), in this one's box: those already written, and those still to come. An empty [title]: the page has its own heading.
 * [mark]: a little mark on letters already written (unit 8), which stand in black; [faint]: the other marks, in grey. A mark is small, so the finger stays nearer it and goes all the way.
 * [onInk]: told what the finger drew once it is written, a line a stroke, in the letter's own numbers. A pen of dots alone has no line to trace.
 * [title] and [hint]: a joined letter's own words (WriteJoinWriteStep), with no counting of tries. [before] and [after]: where its neighbours join, a pale line runs on to the edge.
 */
@OptIn(androidx.compose.ui.ExperimentalComposeUiApi::class)
@Composable
fun WriteTraceStep(letter: WriteLetter, modifier: Modifier = Modifier, rounds: Int = WriteTraceRules.ROUNDS, plain: Boolean = false, title: String? = null, hint: String? = null, before: Boolean = false, after: Boolean = false, written: List<WriteLetter> = emptyList(), ahead: List<WriteLetter> = emptyList(), faint: List<WriteStroke> = emptyList(), mark: Boolean = false, onInk: ((Int, List<List<Offset>>) -> Unit)? = null, onDone: () -> Unit) {
    val k = LessonTheme.scale(); val context = LocalContext.current; val calm = rememberCalm()
    val done by rememberUpdatedState(onDone)
    val others = remember(faint) { faint.map { WriteLine(it) } }
    val lines = letter.lines; val word = written.isNotEmpty() || ahead.isNotEmpty()
    var phase by remember { mutableStateOf(if (!plain) TracePhase.Watch else if (lines.isEmpty()) TracePhase.Dot else TracePhase.Line) }
    // The plain page's end: every try side by side
    var all by remember { mutableStateOf(false) }
    var round by remember { mutableIntStateOf(0) }
    var stroke by remember { mutableIntStateOf(0) }
    var s by remember { mutableFloatStateOf(0f) }
    var dotted by remember { mutableStateOf(emptySet<Int>()) }
    val pop = remember { Animatable(1f) }
    val pulse by rememberInfiniteTransition(label = "pulse").animateFloat(0f, if (calm) 0f else 1f, infiniteRepeatable(tween(600, easing = FastOutSlowInEasing), RepeatMode.Reverse), label = "pulse")

    val art = remember(letter) { context.resources.getIdentifier("write_shape_%02d".format(java.util.Locale.ROOT, letter.order), "drawable", context.packageName) }
    val picture by animateFloatAsState(if (plain) 0f else WriteTraceRules.PICTURE[round.coerceAtMost(2)], tween(500), label = "picture")
    // How much help the guide gives: the plain page keeps the first try's dotted line and arrows
    val help = if (plain) 0 else round
    LaunchedEffect(Unit) { if (plain) WriteSounds.say(letter.clip("trace")) }

    val ink = remember { mutableListOf<MutableList<Offset>>() }; val drawn by rememberUpdatedState(onInk)
    fun clear() { stroke = 0; s = 0f; dotted = emptySet(); ink.clear() }
    fun yourTurn() { clear(); phase = if (lines.isEmpty()) TracePhase.Dot else TracePhase.Line }
    fun cheer() { phase = TracePhase.Cheer; drawn?.invoke(letter.order, ink.map { it.toList() }) }
    fun finishStroke() {
        stroke++; s = 0f
        SoundEffectManager.tapHaptic()
        if (stroke < lines.size) { WriteSounds.play(WriteSounds.Effect.Snap); return }
        if (letter.dots.isEmpty()) cheer() else { WriteSounds.play(WriteSounds.Effect.Snap); phase = TracePhase.Dot }
    }

    LaunchedEffect(phase, round) {
        when (phase) {
            // The letter writes itself, dots last, then it is the child's turn
            TracePhase.Watch -> {
                WriteSounds.say(letter.clip("trace"))
                clear(); delay(500)
                for (line in lines) {
                    var last = 0L
                    while (s < line.length) withFrameNanos { now ->
                        if (last != 0L) s += WriteTraceRules.PEN * ((now - last) / 1e9f).coerceAtMost(0.05f) * (if (line.width < 40) 0.6f else 1f)
                        last = now
                    }
                    stroke++; s = 0f; delay(250)
                }
                for (i in letter.dots.indices) { dotted = dotted + i; delay(300) }
                yourTurn()
            }
            TracePhase.Cheer -> {
                SoundEffectManager.tapHaptic()
                // The same "right answer" sound as the quizzes
                SoundEffectManager.playCorrectSound()
                val end = round + 1 >= rounds
                // The name, then what to do next. After the last try the praise says it.
                if (!end) WriteSounds.say(letter.letterClip, "trace-${round + 2}")
                if (!calm) { pop.animateTo(1.05f, spring(0.5f, 630f)); pop.animateTo(1f, spring(0.6f, 440f)) }
                delay(if (end) 450 else 850)
                if (end && plain && rounds > 1) { all = true; delay(1100) }
                if (end) done() else { round++; yourTurn() }
            }
            else -> Unit
        }
    }

    Column(modifier.then(if (title == null) Modifier.fillMaxSize() else Modifier.fillMaxWidth()), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy((16 * k).dp)) {
        if (title == "") Unit
        else if (plain) WriteHeading(title ?: "Write ${letter.name}", hint ?: "Start at the green dot and follow the dots")
        else WriteHeading("Trace ${letter.name}", listOf("Start at the green dot and follow the arrows", "Start at the green dot and follow the line", "Now all by yourself!")[round.coerceAtMost(2)])
        Box(
            Modifier.weight(1f, fill = false).fillMaxWidth().heightIn(max = (466 * k).dp)
                .writeCard(RoundedCornerShape(LessonTheme.imageRadius), edge = 6.dp)
                .semantics { contentDescription = "Tracing area for the letter ${letter.name}" }
        ) {
            if (!plain) Image(
                painterResource(art), null,
                Modifier.fillMaxSize().graphicsLayer {
                    // The picture's square is as wide as the letter's own numbers say, in the middle of the card
                    val zoom = WriteTraceRules.fit(letter, size, k * density).scale * letter.span / min(size.width, size.height) * pop.value
                    scaleX = zoom; scaleY = zoom; alpha = picture
                }
            )
            Canvas(
                Modifier.fillMaxSize().graphicsLayer { scaleX = pop.value; scaleY = pop.value }
                    .pointerInput(letter) {
                        awaitEachGesture {
                            val down = awaitFirstDown(); down.consume()
                            val fit = WriteTraceRules.fit(letter, Size(size.width.toFloat(), size.height.toFloat()), k * density, word)
                            if (phase == TracePhase.Watch) yourTurn()
                            if (phase == TracePhase.Dot) {
                                val near = letter.dots.indices.filter { it !in dotted }.map { it to (fit.point(Offset(letter.dots[it][0], letter.dots[it][1])) - down.position).getDistance() }.minByOrNull { it.second }
                                if (near != null && near.second < WriteTraceRules.DOT * k * density) {
                                    dotted = dotted + near.first
                                    SoundEffectManager.tapHaptic(); WriteSounds.play(WriteSounds.Effect.Snap)
                                    if (dotted.size == letter.dots.size) cheer()
                                }
                                return@awaitEachGesture
                            }
                            if (phase != TracePhase.Line) return@awaitEachGesture
                            val line = lines[stroke]
                            if ((fit.point(line.point(s)) - down.position).getDistance() > WriteTraceRules.GRAB * k * density) return@awaitEachGesture
                            while (true) {
                                val change = awaitPointerEvent().changes.firstOrNull { it.id == down.id } ?: break
                                if (!change.pressed) break
                                change.consume()
                                // Every place the finger passed, not only where it is now
                                for (p in change.historical.map { it.position } + change.position) {
                                    val q = fit.back(p)
                                    while (ink.size <= stroke) ink += mutableListOf<Offset>()
                                    ink[stroke] += q
                                    s = WriteTraceRules.pull(line, s, q, if (mark) WriteTraceRules.MARK_FOLLOW * k * density / fit.scale else min(WriteTraceRules.FOLLOW * k * density / fit.scale, if (word) WriteTraceRules.WORD_FOLLOW else Float.MAX_VALUE))
                                    if (if (mark) s >= line.length - 14 else WriteTraceRules.ends(line, s, q, WriteTraceRules.END * k * density / fit.scale)) { finishStroke(); return@awaitEachGesture }
                                }
                            }
                        }
                    }
            ) {
                val fit = WriteTraceRules.fit(letter, size, k * density, word)
                if (all) {
                    // The three tries, side by side in the child's ink
                    val third = Size(size.width / 3, size.height); val small = WriteTraceRules.fit(letter, third, k * density)
                    for (i in 0 until rounds.coerceAtMost(3)) withTransform({ translate(left = third.width * i) }) {
                        lines.forEach { writeStroke(it, it.length, small, LessonTheme.primary) }; letter.dots.forEach { writeDot(it, small, LessonTheme.primary) }
                    }
                    return@Canvas
                }
                if (before) fit.point(lines[0].points[0]).let { drawLine(Color(0xFFF1F3F9), it, Offset(size.width - 2, it.y), lines[0].width * fit.scale) }
                if (after) lines.firstOrNull { it.width > 40 }?.let { line -> fit.point(line.points.last()).let { drawLine(Color(0xFFF1F3F9), it, Offset(2f, it.y), lines[0].width * fit.scale) } }
                traceGuide(letter, fit, help, plain, stroke, s, dotted, written, ahead, others, mark)
                if (stroke < lines.size && (phase == TracePhase.Line || phase == TracePhase.Watch)) {
                    val line = lines[stroke]; val r = (if (line.width < 40) 17 else 22) * k * density; val at = fit.point(line.point(s))
                    if (s > 2 || phase == TracePhase.Watch) {
                        drawCircle(Color.White, r, at); drawCircle(LessonTheme.primary, r, at, style = Stroke(5.dp.toPx())); arrow(at, r * 0.42f, line.angle(s), LessonTheme.primary, 3.4f * k)
                    } else {
                        drawCircle(LessonTheme.correct, r * (1 + 0.16f * pulse), at); arrow(at, r * 0.5f, line.angle(0f), Color.White, 4f * k)
                    }
                }
                if (phase == TracePhase.Dot) letter.dots.forEachIndexed { i, d ->
                    if (i !in dotted) fit.point(Offset(d[0], d[1])).let { c ->
                        val r = d[2] * fit.scale * (0.96f + 0.18f * pulse)
                        drawCircle(LessonTheme.correct.copy(alpha = 0.3f), r, c); drawCircle(LessonTheme.correct, r, c, style = Stroke(3.dp.toPx()))
                    }
                }
            }
            if (phase == TracePhase.Cheer && !all) WriteBurst(Modifier.matchParentSize(), 165 * k)
            Text(
                when (phase) {
                    TracePhase.Watch -> "Watch me first"
                    TracePhase.Line -> "Trace the line"
                    TracePhase.Dot -> if (letter.dots.size - dotted.size > 1) "Now tap to add the dots" else "Now tap to add the dot"
                    TracePhase.Cheer -> if (all) "You wrote it ${rounds.coerceAtMost(3)} times!" else "Perfect!"
                },
                Modifier.padding((14 * k).dp).background(LessonTheme.sky, RoundedCornerShape((12 * k).dp)).padding(horizontal = (12 * k).dp, vertical = (6 * k).dp),
                style = writeBold(16 * k, LessonTheme.primaryEdge)
            )
            LessonCircleButton(Modifier.align(Alignment.TopEnd).padding((12 * k).dp), onClick = { if (phase != TracePhase.Cheer) yourTurn() }) {
                Icon(Icons.Rounded.Replay, "Start again", Modifier.size((24 * k).dp), tint = LessonTheme.primary)
            }
        }
        if (title == null) Row(Modifier.semantics(mergeDescendants = true) { contentDescription = "Try ${round + 1} of $rounds" }, horizontalArrangement = Arrangement.spacedBy((10 * k).dp), verticalAlignment = Alignment.CenterVertically) {
            Text("Try", style = writeBold(16 * k, WriteTheme.soft))
            for (i in 0 until rounds) Box(Modifier.size((13 * k).dp).background(if (i < round || (i == round && phase != TracePhase.Watch)) LessonTheme.primary else LessonTheme.line, CircleShape))
        }
        if (title == null) Spacer(Modifier.padding(bottom = (30 * k).dp))
    }
}

private fun DrawScope.arrow(at: Offset, r: Float, degrees: Float, colour: Color, width: Float) = rotate(degrees, at) {
    val p = Path().apply { moveTo(at.x - r, at.y); lineTo(at.x + r, at.y); moveTo(at.x + r * 0.1f, at.y - r * 0.85f); lineTo(at.x + r, at.y); lineTo(at.x + r * 0.1f, at.y + r * 0.85f) }
    drawPath(p, colour, style = Stroke(width.dp.toPx(), cap = StrokeCap.Round, join = androidx.compose.ui.graphics.StrokeJoin.Round))
}

private fun DrawScope.traceGuide(letter: WriteLetter, fit: WriteFit, round: Int, plain: Boolean, stroke: Int, s: Float, dotted: Set<Int>, written: List<WriteLetter>, ahead: List<WriteLetter>, faint: List<WriteLine>, mark: Boolean) {
    val lines = letter.lines; val base = fit.point(Offset(0f, 360f)).y
    // Over the picture the way to go is a white mist on it; without one, a pale letter on a writing line
    val over = !plain && WriteTraceRules.PICTURE[round.coerceAtMost(2)] > 0; val dash = if (over) Color(0xFF8C9BD0) else WriteTheme.dash
    if (!over && base < size.height) drawLine(WriteTheme.guide, Offset(2f, base), Offset(size.width - 2, base), 3.dp.toPx(), pathEffect = PathEffect.dashPathEffect(floatArrayOf(10.dp.toPx(), 10.dp.toPx())))
    for (line in ahead.flatMap { it.lines }) {
        writeStroke(line, line.length, fit, WriteTheme.guide)
        drawPath(line.path(line.length, fit), dash, style = Stroke(3.5.dp.toPx(), cap = StrokeCap.Round, pathEffect = PathEffect.dashPathEffect(floatArrayOf(0.1f, 11.dp.toPx()))))
    }
    lines.forEach { writeStroke(it, it.length, fit, if (over) Color.White.copy(alpha = 0.58f) else WriteTheme.guide) }
    letter.dots.forEach { writeDot(it, fit, Color.White.copy(alpha = if (over) 0.55f else 1f)) }
    lines.forEachIndexed { i, line ->
        if (i < stroke) return@forEachIndexed
        if (round < 2) drawPath(line.path(line.length, fit), dash, style = Stroke(3.5.dp.toPx(), cap = StrokeCap.Round, pathEffect = PathEffect.dashPathEffect(floatArrayOf(0.1f, 11.dp.toPx()))))
        if (round == 0 && line.width > 40) {
            val n = max(2, (line.length / 130).toInt())
            for (a in 0 until n) {
                val at = line.length * (a + 0.62f) / n; val p = fit.point(line.point(at))
                rotate(line.angle(at), p) { drawPath(Path().apply { moveTo(p.x - 6.dp.toPx(), p.y - 8.dp.toPx()); lineTo(p.x + 8.dp.toPx(), p.y); lineTo(p.x - 6.dp.toPx(), p.y + 8.dp.toPx()); close() }, if (over) Color(0xFF7C8CC8) else Color(0xFF93A3D6)) }
            }
        }
    }
    val ink = if (mark) WriteTheme.black else LessonTheme.primary
    for (l in written) { l.lines.forEach { writeStroke(it, it.length, fit, ink) }; l.dots.forEach { writeDot(it, fit, ink) } }
    for (line in faint) writeStroke(line, line.length, fit, Color(0xFFC9CFDF))
    lines.forEachIndexed { i, line -> if (i < stroke) writeStroke(line, line.length, fit, LessonTheme.primary) else if (i == stroke && s > 0) writeStroke(line, s, fit, LessonTheme.primary) }
    letter.dots.forEachIndexed { i, d ->
        if (i in dotted) writeDot(d, fit, LessonTheme.primary)
        else drawCircle(dash, d[2] * fit.scale * 0.94f, fit.point(Offset(d[0], d[1])), style = Stroke(3.dp.toPx(), pathEffect = PathEffect.dashPathEffect(floatArrayOf(5.dp.toPx(), 5.dp.toPx()))))
    }
}
