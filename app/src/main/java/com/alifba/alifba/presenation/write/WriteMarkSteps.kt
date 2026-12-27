package com.alifba.alifba.presenation.write

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.VectorConverter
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
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.AwaitPointerEventScope
import androidx.compose.ui.input.pointer.PointerId
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChange
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import com.alifba.alifba.ui_components.widgets.LessonPrimaryButton
import com.alifba.alifba.ui_components.widgets.LessonTheme
import com.alifba.alifba.ui_components.widgets.buttons.SoundEffectManager
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.serialization.Serializable
import kotlin.math.max
import kotlin.math.min

/*
 * A little mark's lesson: hear one letter with all four marks (Fatha), slide the line they know to its new place (Kasra), shrink big
 * Waaw onto Baa (Damma) or make a hopping Baa stop (Sukoon), meet this mark, hear it on other letters, tell it from another mark by ear, put it on three letters, write only the mark, find it on the
 * bubbles or the koi (WriteBubblesStep, WriteKoiStep), pick what they hear, and read a first word. A mark is taught once, on a mix of
 * letters, never letter by letter. The plans: iosApp/write-letters/shapes/fatha_open.py, fatha.py, kasra.py, damma.py and sukoon.py. iOS: WriteMarkSteps.swift.
 */

/** Arabic text with its mark in the mark's own colour: the marked text below, the bare text exactly over it (a mark takes no width) */
@Composable
fun WriteMarked(letter: String, mark: String, size: Float, tint: Color, modifier: Modifier = Modifier, ink: Color = LessonTheme.ink) =
    Box(modifier.clearAndSetSemantics { contentDescription = letter + mark }, contentAlignment = Alignment.Center) {
        if (mark.isNotEmpty()) WriteArabic(letter + mark, size, tint)
        WriteArabic(letter, size, ink)
    }

/** A mark on its own, on a dashed ring that stands for any letter */
@Composable
fun WriteMarkRing(mark: WriteMark, modifier: Modifier = Modifier, tint: Color = mark.tint, ring: Color = WriteTheme.dash, shade: Color? = null) {
    Canvas(modifier) {
        if (shade != null) { drawContext.transform.translate(0f, 4.dp.toPx()); markRing(mark, shade, shade); drawContext.transform.translate(0f, -4.dp.toPx()) }
        markRing(mark, tint, ring)
    }
}

private fun DrawScope.markRing(mark: WriteMark, tint: Color, ring: Color) {
    val s = min(size.width, size.height) / 100
    fun at(x: Float, y: Float) = Offset((size.width - 100 * s) / 2 + x * s, (size.height - 100 * s) / 2 + y * s)
    fun pen(w: Float) = Stroke(w * s, cap = StrokeCap.Round, join = StrokeJoin.Round)
    drawCircle(ring, 23 * s, at(50f, if (mark.kind == WriteMark.Kind.Kasra) 42f else 58f), style = Stroke(5 * s, pathEffect = PathEffect.dashPathEffect(floatArrayOf(7 * s, 7.45f * s))))
    when (mark.kind) {
        WriteMark.Kind.Fatha -> drawLine(tint, at(61f, 13f), at(39f, 21f), 7.5f * s, StrokeCap.Round)
        WriteMark.Kind.Kasra -> drawLine(tint, at(61f, 80f), at(39f, 88f), 7.5f * s, StrokeCap.Round)
        WriteMark.Kind.Damma -> {
            drawCircle(tint, 6 * s, at(51f, 14f), style = pen(6f))
            val a = at(57f, 14f); val b = at(58f, 27f); val c = at(43f, 28f)
            drawPath(Path().apply { moveTo(a.x, a.y); quadraticTo(b.x, b.y, c.x, c.y) }, tint, style = pen(6f))
        }
        WriteMark.Kind.Sukoon -> drawCircle(tint, 8 * s, at(50f, 15f), style = pen(6f))
    }
}

internal fun DrawScope.ink(letter: WriteLetter, fit: WriteFit) {
    letter.lines.forEach { writeStroke(it, it.length, fit, WriteTheme.black) }
    letter.dots.forEach { writeDot(it, fit, WriteTheme.black) }
}

/** Which of a page's letters the child is on */
@Composable
internal fun Rounds(done: Int, all: Int, k: Float) =
    Row(Modifier.clearAndSetSemantics { contentDescription = "$done of $all done" }, horizontalArrangement = Arrangement.spacedBy((10 * k).dp)) {
        for (i in 0 until all) Box(Modifier.size((13 * k).dp).background(if (i < done) LessonTheme.correct else LessonTheme.line, CircleShape))
    }

@Composable
internal fun rememberPulse(): Float {
    val calm = rememberCalm()
    val pulse by rememberInfiniteTransition(label = "pulse").animateFloat(0f, if (calm) 0f else 1f, infiniteRepeatable(tween(600, easing = FastOutSlowInEasing), RepeatMode.Reverse), label = "pulse")
    return pulse
}

/** One letter with one mark (their orders): a sound the child can hear and tell from another. [long]: the letter after it that stretches it, as Alif does in بَا. */
@Serializable
data class WriteSound(
    val letter: Int, val mark: Int, val long: Int? = null,
    /** Unit 8. 2 is a letter with Shadda, said twice ("abba"); 1 the same letter once ("aba"). [bell]: its mark is doubled, so it ends in "n". [said]: its clip. */
    val times: Int? = null, val bell: Boolean? = null, val said: String? = null,
    /** Unit 9: what it looks like when it isn't a letter and its mark, in pieces (writePieces): كَة, or ال with a quiet Laam */
    val shown: List<List<String>>? = null
) {
    /** 29-s02 is ba; the long ones are named after their lesson, so 40-s02 is baa */
    fun clip(book: WriteBook) = said ?: book.sounds.firstOrNull { long != null && it.mark == mark && it.long == long }?.clip("s%02d".format(java.util.Locale.ROOT, letter)) ?: book.mark(mark).clip(book.letter(letter))
}

/** A child's face with its mouth the way the mark sounds */
@Composable
internal fun Face(mark: WriteMark, size: Float, modifier: Modifier = Modifier) = Image(painterResource(mark.face), null, modifier.size(size.dp))

/** "Fatha says a", the sound in the mark's colour */
private fun says(mark: WriteMark, says: String) = buildAnnotatedString { append("${mark.name} $says "); withStyle(SpanStyle(color = mark.tint)) { append(mark.sound) } }

/**
 * [same]: the letter they know with all four marks, so the child hears that the mark is what changes the sound. Otherwise this mark
 * on three letters: the letter changes and its sound stays. She says each row as it lights up; a tap says one again.
 */
@Composable
fun WriteMarkSoundsStep(book: WriteBook, mark: WriteMark, lesson: WriteMarkLesson, same: Boolean, modifier: Modifier = Modifier, onDone: () -> Unit) {
    val k = LessonTheme.scale()
    val rows = remember { if (same) book.marks.filter { it.unit == mark.unit }.map { WriteSound(lesson.meet, it.order) } else lesson.every.map { WriteSound(it, mark.order) } }
    var lit by remember { mutableStateOf<Int?>(null) }
    // The child has tapped a row: she lets that one finish, then goes on with the rest
    var taken by remember { mutableStateOf(false) }; var read by remember { mutableStateOf(false) }
    suspend fun letFinish() { while (taken) { taken = false; delay(800); WriteSounds.quiet() } }
    LaunchedEffect(Unit) {
        writeAtLeast(800, mark.clip(if (same) "four" else "every"))
        rows.forEachIndexed { i, r -> letFinish(); lit = i; writeAtLeast(1100, r.clip(book)) }
        letFinish(); lit = null; read = true
    }
    Column(modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy((14 * k).dp)) {
        if (same) WriteHeading("Same letter, ${rows.size} sounds!", size = 28f)
        else { Text(if (mark.kind == WriteMark.Kind.Sukoon) AnnotatedString("Sukoon stops every letter") else says(mark, "always says"), style = writeBold(28 * k), maxLines = 1); Face(mark, 96 * k) }
        BoxWithConstraints(Modifier.weight(1f).fillMaxWidth()) {
            val gap = 16 * k; val height = min(104 * k, (maxHeight.value - 6 - gap * (rows.size - 1)) / rows.size).coerceAtLeast(40f)
            Column(verticalArrangement = Arrangement.spacedBy(gap.dp)) {
                rows.forEachIndexed { i, r ->
                    SoundRow(book.letter(r.letter), book.mark(r.mark), same, lit == i, height, k) { taken = true; lit = i; SoundEffectManager.tapHaptic(); WriteSounds.say(r.clip(book)) }
                }
            }
        }
        if (same) Text("The little mark changes the sound", style = writeBold(17 * k, WriteTheme.soft))
        WriteContinue(ready = read, after = 100, onClick = onDone)
    }
}

@Composable
private fun SoundRow(letter: WriteLetter, mark: WriteMark, face: Boolean, on: Boolean, height: Float, k: Float, onTap: () -> Unit) {
    val grow by animateFloatAsState(if (on) 1.03f else 1f, spring(0.65f, 320f), label = "row"); val corner = 22.dp
    Row(
        Modifier.fillMaxWidth().height(height.dp).graphicsLayer { scaleX = grow; scaleY = grow }
            .drawBehind { drawRoundRect(if (on) mark.tint else LessonTheme.lineEdge, Offset(0f, 5.dp.toPx()), size, CornerRadius(corner.toPx())) }
            .background(if (on) WriteTheme.paper else Color.White, RoundedCornerShape(corner))
            .drawBehind { drawRoundRect(if (on) mark.tint else LessonTheme.line, cornerRadius = CornerRadius(corner.toPx()), style = Stroke(2.dp.toPx())) }
            .writeTap("Play", onClick = onTap).clearAndSetSemantics { contentDescription = "${letter.name} with ${mark.name}"; onClick("Play") { onTap(); true } }
            .padding(horizontal = (12 * k).dp),
        horizontalArrangement = Arrangement.spacedBy((16 * k).dp), verticalAlignment = Alignment.CenterVertically
    ) {
        if (face) Face(mark, height * 0.84f)
        Box(Modifier.width((96 * k).dp), contentAlignment = Alignment.Center) { WriteMarked(letter.letter, mark.mark, height * 0.62f, mark.tint) }
        Spacer(Modifier.weight(1f))
        Text(buildAnnotatedString { append(letter.sound.substringBefore(" (")); withStyle(SpanStyle(color = mark.tint)) { append(mark.sound) } }, style = writeBold(28 * k))
        Box(
            Modifier.size((42 * k).dp).drawBehind { drawRoundRect(LessonTheme.primaryEdge, Offset(0f, 3.dp.toPx()), size, CornerRadius(14 * k * density)) }.background(LessonTheme.primary, RoundedCornerShape((14 * k).dp)),
            contentAlignment = Alignment.Center
        ) { Icon(Icons.AutoMirrored.Filled.VolumeUp, null, Modifier.size((22 * k).dp), tint = Color.White) }
    }
}

/** The card under a letter: a child's face, how the mouth goes, and what is said */
@Composable
private fun SaysCard(tip: String, says: AnnotatedString, k: Float, face: @Composable () -> Unit) =
    Row(Modifier.fillMaxWidth().writeCard(RoundedCornerShape(22.dp)).padding((16 * k).dp, (10 * k).dp), horizontalArrangement = Arrangement.spacedBy((14 * k).dp), verticalAlignment = Alignment.CenterVertically) {
        face()
        Column(verticalArrangement = Arrangement.spacedBy((4 * k).dp)) {
            Text(tip, style = writeBold(17 * k, WriteTheme.soft))
            Text(says, style = writeBold(22 * k))
        }
    }

/** A hand with its finger out, to show what to drag; its fingertip is just above [at] */
private fun DrawScope.hand(at: Offset, s: Float) {
    val p = Path().apply {
        fun to(x: Int, y: Int) = lineTo(at.x + x * s, at.y + y * s)
        fun bend(cx: Int, cy: Int, x: Int, y: Int) = quadraticTo(at.x + cx * s, at.y + cy * s, at.x + x * s, at.y + y * s)
        moveTo(at.x, at.y); bend(8, -9, 15, 0); to(15, 24); bend(15, 17, 23, 18); bend(29, 19, 29, 26); bend(31, 21, 37, 23); bend(42, 25, 42, 32); bend(45, 29, 49, 32)
        bend(53, 35, 52, 43); to(50, 61); bend(48, 74, 33, 74); to(24, 74); bend(13, 74, 7, 64); to(-8, 41); bend(-12, 33, -4, 31); bend(1, 30, 5, 36); close()
    }
    drawPath(p, Color.White); drawPath(p, LessonTheme.ink, style = Stroke(3 * s, join = StrokeJoin.Round))
}

/** The line they know, on top of a letter, slides below it and back: the same line in a new place makes a new sound */
@Composable
fun WriteMarkSlideStep(book: WriteBook, mark: WriteMark, lesson: WriteMarkLesson, modifier: Modifier = Modifier, onDone: () -> Unit) {
    val k = LessonTheme.scale(); val scope = rememberCoroutineScope(); val calm = rememberCalm(); val pulse = rememberPulse(); val dens = LocalDensity.current.density
    val known = remember { book.marks.firstOrNull { it.kind == WriteMark.Kind.Fatha } ?: mark }
    val letter = book.letter(lesson.meet); val top = (known.lesson ?: lesson).on(lesson.meet); val under = lesson.on(lesson.meet)
    // Resting below the letter, as this mark; on top it is the one they know
    var low by remember { mutableStateOf(false) }
    var held by remember { mutableStateOf(false) }
    // It has been below once, so they can go on
    var found by remember { mutableStateOf(false) }
    // How far it is from its place on top
    val at = remember { Animatable(Offset.Zero, Offset.VectorConverter) }
    val now = if (low) mark else known
    fun fit(size: Size) = WriteFit(listOf(min(top.box[0], under.box[0]), min(top.box[1], under.box[1]), max(top.box[2], under.box[2]), max(top.box[3], under.box[3])), size, 8 * k * dens, 0.95f * k * dens)
    fun rest(to: Boolean, way: Offset) {
        val new = to != low
        low = to; held = false
        scope.launch { at.animateTo(if (to) way else Offset.Zero, if (calm) tween(200) else spring(0.68f, 250f)) }
        if (!new) return
        SoundEffectManager.tapHaptic(); WriteSounds.play(WriteSounds.Effect.Snap)
        if (to && !found) { found = true; WriteSounds.say(mark.clip(letter), mark.clip("slid")) } else WriteSounds.say((if (to) mark else known).clip(letter))
    }
    LaunchedEffect(Unit) { WriteSounds.say(known.clip(letter), mark.clip("slide")) }
    Column(modifier.fillMaxSize()) {
        Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy((18 * k).dp)) {
            Text(
                if (!found) AnnotatedString("Slide the line down!")
                else buildAnnotatedString { append(if (low) "Now it says " else "On top it says "); withStyle(SpanStyle(color = now.tint)) { append(letter.sound + now.sound) }; append("!") },
                style = writeBold(30 * k), maxLines = 1
            )
            Column(
                Modifier.weight(1f, fill = false).fillMaxWidth().heightIn(max = (430 * k).dp).writeCard(RoundedCornerShape(LessonTheme.imageRadius), WriteTheme.paper, WriteTheme.paperLine, 6.dp).padding((12 * k).dp, (16 * k).dp),
                horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy((8 * k).dp)
            ) {
                var area by remember { mutableStateOf(Size.Zero) }
                fun way(): Offset { val f = fit(area); return f.point(under.line.point(under.line.length / 2)) - f.point(top.line.point(top.line.length / 2)) }
                Canvas(
                    Modifier.weight(1f).fillMaxWidth().onSizeChanged { area = Size(it.width.toFloat(), it.height.toFloat()) }
                        .semantics { contentDescription = "The line is ${now.place} ${letter.name}"; onClick("Move it") { rest(!low, way()); true } }
                        .pointerInput(Unit) {
                            awaitEachGesture {
                                val down = awaitFirstDown(); down.consume()
                                val a = fit(area).point(top.line.point(top.line.length / 2)); val way = way(); val from = if (low) way else Offset.Zero
                                if ((a + from - down.position).getDistance() > 90 * k * density) return@awaitEachGesture
                                held = true; SoundEffectManager.tapHaptic()
                                var far = Offset.Zero
                                while (true) {
                                    val change = awaitPointerEvent().changes.firstOrNull { it.id == down.id } ?: break
                                    far += change.positionChange(); change.consume()
                                    val to = from + far
                                    scope.launch { at.snapTo(to) }
                                    if (!change.pressed) break
                                }
                                // A tap moves it too; else it goes to whichever place is nearer
                                rest(if (far.getDistance() < 8 * density) !low else (from + far - way).getDistance() < (from + far).getDistance(), way)
                            }
                        }
                ) {
                    val fit = fit(size); val wide = top.line.width * fit.scale; val a = fit.point(top.line.point(top.line.length / 2)); val b = fit.point(under.line.point(under.line.length / 2))
                    val path = top.line.path(top.line.length, fit)
                    ink(letter, fit)
                    drawPath(path, known.tint.copy(alpha = 0.24f), style = Stroke(wide * 1.1f, cap = StrokeCap.Round))
                    drawPath(under.line.path(under.line.length, fit), mark.tint.copy(alpha = 0.24f), style = Stroke(wide * (if (found) 1.1f else 1.1f + 0.25f * pulse), cap = StrokeCap.Round))
                    if (!found && !held) {
                        // The way down, round the letter's right side
                        val u = k * density; val x = min(size.width - 12 * u, fit.point(Offset(letter.box[2], 0f)).x + 62 * u); val from = Offset(a.x + 40 * u, a.y); val to = Offset(b.x + 42 * u, b.y)
                        drawPath(Path().apply { moveTo(from.x, from.y); cubicTo(x, a.y + 14 * u, x, b.y - 14 * u, to.x, to.y) }, mark.tint, style = Stroke(4 * u, cap = StrokeCap.Round, pathEffect = PathEffect.dashPathEffect(floatArrayOf(0.1f, 9 * u))))
                        drawPath(Path().apply { moveTo(to.x + 11 * u, to.y - 13 * u); lineTo(to.x - 2 * u, to.y); lineTo(to.x + 14 * u, to.y + 7 * u) }, mark.tint, style = Stroke(4.5f * u, cap = StrokeCap.Round, join = StrokeJoin.Round))
                    }
                    val near = if (held) (at.value - (b - a)).getDistance() < at.value.getDistance() else low
                    val grow = if (held) 1.12f else if (found) 1f else 1 + 0.06f * pulse
                    withTransform({ translate(at.value.x, at.value.y); scale(grow, grow, a) }) { drawPath(path, if (near) mark.tint else known.tint, style = Stroke(wide, cap = StrokeCap.Round)) }
                    if (!found && !held) hand(a + Offset(4 * fit.scale, 12 * fit.scale + 8 * k * density * pulse), 1.55f * fit.scale)
                }
                WriteSoundButton(letter.sound + now.sound, now.clip(letter))
            }
            SaysCard(if (low) "Below" else "On top", buildAnnotatedString { append("It says "); withStyle(SpanStyle(color = now.tint)) { append(now.sound) } }, k) { Face(now, 84 * k) }
        }
        // Its room is kept, so nothing moves when it comes
        LessonPrimaryButton("Continue", Modifier.padding(top = 12.dp).graphicsLayer { alpha = if (found) 1f else 0f }.then(if (found) Modifier else Modifier.clearAndSetSemantics { }), onClick = { if (found) onDone() })
    }
}

/** How much bigger Waaw is than the mark it turns into */
private const val BIG = 2.38f

/** Big Waaw, a letter they know, goes up onto Baa and shrinks on the way: the tiny Waaw is Damma. It can be taken off again. */
@Composable
fun WriteMarkShrinkStep(book: WriteBook, mark: WriteMark, lesson: WriteMarkLesson, modifier: Modifier = Modifier, onDone: () -> Unit) {
    val k = LessonTheme.scale(); val scope = rememberCoroutineScope(); val calm = rememberCalm(); val pulse = rememberPulse(); val dens = LocalDensity.current.density
    val letter = book.letter(lesson.meet); val waaw = book.letter(27); val on = lesson.on(lesson.meet); val line = on.line
    // On the letter, as the mark; else it is big Waaw below
    var tiny by remember { mutableStateOf(false) }
    var held by remember { mutableStateOf(false) }
    // It has been on the letter once, so they can go on
    var found by remember { mutableStateOf(false) }
    // How far it is from its place on the letter, in letter units; it starts at its big place below
    val foot = letter.box[3] + 345
    val below = remember { Offset(0f, foot - (line.bounds[3] - line.bounds[1] + line.width) / 2 * BIG - line.middle.y) }
    val at = remember { Animatable(below, Offset.VectorConverter) }
    // 1 on the letter, 0 where big Waaw stands: it shrinks as it comes near
    fun near(p: Offset) = (1 - p.getDistance() / below.getDistance()).coerceIn(0f, 1f)
    fun fit(size: Size) = WriteFit(listOf(on.box[0] - 60, on.box[1] - 10, on.box[2] + 60, foot), size, 4 * k * dens)
    fun rest(to: Boolean) {
        val new = to != tiny
        tiny = to; held = false
        scope.launch { at.animateTo(if (to) Offset.Zero else below, if (calm) tween(200) else spring(0.68f, 250f)) }
        if (!new) return
        SoundEffectManager.tapHaptic(); WriteSounds.play(WriteSounds.Effect.Snap)
        if (to && !found) { found = true; WriteSounds.say(mark.clip(letter), mark.clip("shrunk")) } else WriteSounds.say(if (to) mark.clip(letter) else letter.letterClip)
    }
    LaunchedEffect(Unit) { WriteSounds.say(waaw.letterClip, mark.clip("shrink")) }
    Column(modifier.fillMaxSize()) {
        Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy((18 * k).dp)) {
            Text(
                if (!found) AnnotatedString("Make Waaw tiny!") else if (!tiny) AnnotatedString("Big Waaw again!")
                else buildAnnotatedString { append("Now it says "); withStyle(SpanStyle(color = mark.tint)) { append(letter.sound + mark.sound) }; append("!") },
                style = writeBold(30 * k), maxLines = 1
            )
            Column(
                Modifier.weight(1f, fill = false).fillMaxWidth().heightIn(max = (450 * k).dp).writeCard(RoundedCornerShape(LessonTheme.imageRadius), WriteTheme.paper, WriteTheme.paperLine, 6.dp).padding((12 * k).dp, (16 * k).dp),
                horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy((8 * k).dp)
            ) {
                Canvas(
                    Modifier.weight(1f).fillMaxWidth()
                        .semantics { contentDescription = if (tiny) "Tiny Waaw is on top of ${letter.name}" else "Big Waaw is under ${letter.name}"; onClick("Move it") { rest(!tiny); true } }
                        .pointerInput(Unit) {
                            awaitEachGesture {
                                val down = awaitFirstDown(); down.consume()
                                val f = fit(Size(size.width.toFloat(), size.height.toFloat())); val from = if (tiny) Offset.Zero else below
                                if ((f.point(line.middle + from) - down.position).getDistance() > 90 * k * density) return@awaitEachGesture
                                held = true; SoundEffectManager.tapHaptic()
                                var far = Offset.Zero
                                while (true) {
                                    val change = awaitPointerEvent().changes.firstOrNull { it.id == down.id } ?: break
                                    far += change.positionChange(); change.consume()
                                    val to = from + far / f.scale
                                    scope.launch { at.snapTo(to) }
                                    if (!change.pressed) break
                                }
                                // A tap moves it too; else it goes to whichever place is nearer
                                rest(if (far.getDistance() < 8 * density) !tiny else near(from + far / f.scale) > 0.5f)
                            }
                        }
                ) {
                    val f = fit(size); val u = k * density; val path = line.path(line.length, f); val pen = Stroke(line.width * f.scale, cap = StrokeCap.Round, join = StrokeJoin.Round)
                    val a = f.point(line.middle); val b = f.point(line.middle + below)
                    fun waaw(move: Offset, grow: Float, alpha: Float) = withTransform({ translate(move.x, move.y); scale(grow, grow, a) }) { drawPath(path, mark.tint.copy(alpha = alpha), style = pen) }
                    ink(letter, f)
                    // Its two places
                    waaw(Offset.Zero, if (found) 1f else 1 + 0.14f * pulse, 0.22f); waaw(b - a, BIG, 0.12f)
                    if (!found && !held) {
                        // The way up, round the letter's right side
                        val x = min(size.width - 6 * u, f.point(Offset(letter.box[2], 0f)).x + 74 * u); val to = Offset(a.x + 24 * u, a.y)
                        drawPath(Path().apply { moveTo(b.x + 46 * u, b.y - 20 * u); cubicTo(x, b.y - 60 * u, x, a.y + 10 * u, to.x, to.y) }, mark.tint, style = Stroke(4 * u, cap = StrokeCap.Round, pathEffect = PathEffect.dashPathEffect(floatArrayOf(0.1f, 9 * u))))
                        drawPath(Path().apply { moveTo(to.x + 13 * u, to.y - 8 * u); lineTo(to.x - 2 * u, to.y); lineTo(to.x + 10 * u, to.y + 12 * u) }, mark.tint, style = Stroke(4.5f * u, cap = StrokeCap.Round, join = StrokeJoin.Round))
                    }
                    waaw(at.value * f.scale, (BIG + (1 - BIG) * near(at.value)) * (if (held) 1.06f else if (found) 1f else 1 + 0.04f * pulse), 1f)
                    if (!found && !held) hand(b + Offset(4 * u, (14 - 8 * pulse) * u), 0.82f * u)
                }
                WriteSoundButton(if (tiny) letter.sound + mark.sound else "waaw", if (tiny) mark.clip(letter) else waaw.letterClip)
            }
            SaysCard(
                if (tiny) "On top" else "You know Waaw",
                if (tiny) buildAnnotatedString { append("It says "); withStyle(SpanStyle(color = mark.tint)) { append(mark.sound) } } else AnnotatedString("Put it on top of ${letter.name}"), k
            ) { if (tiny) Face(mark, 84 * k) else Box(Modifier.size((84 * k).dp), contentAlignment = Alignment.Center) { WriteArabic(waaw.letter, 58 * k, mark.tint) } }
        }
        // Its room is kept, so nothing moves when it comes
        LessonPrimaryButton("Continue", Modifier.padding(top = 12.dp).graphicsLayer { alpha = if (found) 1f else 0f }.then(if (found) Modifier else Modifier.clearAndSetSemantics { }), onClick = { if (found) onDone() })
    }
}

/** How high Baa hops, in letter units */
private const val HOP = 40f

/** Baa hops with Fatha, "ba, ba, ba"; the little circle on top makes it stand still and just say b. Taken off, Baa hops again. */
@Composable
fun WriteMarkStopStep(book: WriteBook, mark: WriteMark, lesson: WriteMarkLesson, modifier: Modifier = Modifier, onDone: () -> Unit) {
    val k = LessonTheme.scale(); val scope = rememberCoroutineScope(); val calm = rememberCalm(); val pulse = rememberPulse(); val dens = LocalDensity.current.density
    val letter = book.letter(lesson.meet); val on = lesson.on(lesson.meet); val line = on.line; val fatha = book.mark(29); val bar = fatha.lesson?.on(letter.order)?.line ?: line; val ba = fatha.clip(letter)
    // The circle is on the letter; else it lies in the tray
    var still by remember { mutableStateOf(false) }
    var held by remember { mutableStateOf(false) }
    // It has been on the letter once, so they can go on
    var found by remember { mutableStateOf(false) }
    var board by remember { mutableStateOf<LayoutCoordinates?>(null) }
    var home by remember { mutableStateOf<LayoutCoordinates?>(null) }
    // How far the circle is from the tray, in pixels
    val at = remember { Animatable(Offset.Zero, Offset.VectorConverter) }
    val beat by rememberInfiniteTransition(label = "hop").animateFloat(0f, if (calm) 0f else 1f, infiniteRepeatable(tween(340, easing = LinearOutSlowInEasing), RepeatMode.Reverse), label = "hop")
    // 1 while Baa hops, 0 when it stands still
    val air by animateFloatAsState(if (still) 0f else 1f, tween(160), label = "air")
    val up = beat * air
    // Room above the letter to hop, and its shadow below
    fun fit(size: Size) = WriteFit(listOf(on.box[0] - 95, letter.box[1] - 98 - HOP, on.box[2] + 95, letter.box[3] + 32), size, 0f, 0.95f * k * dens)
    fun goal(): Offset {
        val b = board; val h = home
        if (b == null || h == null || !b.isAttached || !h.isAttached) return Offset.Zero
        return h.localPositionOf(b, fit(Size(b.size.width.toFloat(), b.size.height.toFloat())).point(line.middle)) - Offset(h.size.width / 2f, h.size.height / 2f)
    }
    fun rest(to: Boolean) {
        val new = to != still
        still = to; held = false
        scope.launch { at.animateTo(if (to) goal() else Offset.Zero, if (calm) tween(200) else spring(0.68f, 250f)) }
        if (!new) return
        SoundEffectManager.tapHaptic(); WriteSounds.play(WriteSounds.Effect.Snap)
        if (!to) WriteSounds.say(ba, ba, ba) else if (found) WriteSounds.say(mark.clip(letter)) else { found = true; WriteSounds.say(mark.clip(letter), mark.clip("still")) }
    }
    /** Follows a finger from where the circle is. A tap moves it too; else anywhere on the letter's card counts. */
    suspend fun AwaitPointerEventScope.carry(id: PointerId) {
        val from = if (still) goal() else Offset.Zero
        held = true; SoundEffectManager.tapHaptic()
        var far = Offset.Zero
        while (true) {
            val change = awaitPointerEvent().changes.firstOrNull { it.id == id } ?: break
            far += change.positionChange(); change.consume()
            val to = from + far
            scope.launch { at.snapTo(to) }
            if (!change.pressed) break
        }
        val b = board; val h = home
        val p = if (b != null && h != null && b.isAttached && h.isAttached) b.localPositionOf(h, Offset(h.size.width / 2f, h.size.height / 2f) + from + far) else null
        rest(if (far.getDistance() < 8 * density) !still else p != null && b != null && p.x in 0f..b.size.width.toFloat() && p.y in 0f..b.size.height.toFloat())
    }
    LaunchedEffect(Unit) { WriteSounds.say(ba, ba, ba, mark.clip("stop")) }
    Column(modifier.fillMaxSize()) {
        Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy((14 * k).dp)) {
            Text(
                if (still) buildAnnotatedString { append("Now it just says "); withStyle(SpanStyle(color = mark.tint)) { append(letter.sound) }; append("!") }
                else AnnotatedString(if (found) "${letter.name} is hopping again!" else "Make ${letter.name} stop!"),
                style = writeBold(30 * k), maxLines = 1
            )
            Column(
                Modifier.weight(1f, fill = false).fillMaxWidth().heightIn(max = (360 * k).dp).writeCard(RoundedCornerShape(LessonTheme.imageRadius), WriteTheme.paper, WriteTheme.paperLine, 6.dp).padding((12 * k).dp),
                horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy((6 * k).dp)
            ) {
                Canvas(
                    Modifier.weight(1f).fillMaxWidth().onGloballyPositioned { board = it }
                        .semantics { contentDescription = if (still) "${letter.name} stands still with ${mark.name}" else "${letter.name} hops with Fatha" }
                        // The circle on the letter can be taken off again
                        .pointerInput(Unit) {
                            awaitEachGesture {
                                val down = awaitFirstDown()
                                val f = fit(Size(size.width.toFloat(), size.height.toFloat()))
                                if (!still || (f.point(line.middle) - down.position).getDistance() > 60 * k * density) return@awaitEachGesture
                                down.consume(); carry(down.id)
                            }
                        }
                ) {
                    val f = fit(size); val u = k * density; val floor = f.point(Offset((letter.box[0] + letter.box[2]) / 2, letter.box[3] + 18)); val rx = 115 * f.scale * (1 - 0.22f * up); val ry = 11 * f.scale * (1 - 0.22f * up)
                    drawOval(WriteTheme.paperLine, floor - Offset(rx, ry), Size(rx * 2, ry * 2))
                    val near = letter.box[0]; val side = letter.box[2]
                    for ((x, y, out, long) in listOf(listOf(near - 41, 330f, -1f, 76f), listOf(near - 75, 300f, -1f, 46f), listOf(side + 31, 330f, 1f, 76f), listOf(side + 65, 300f, 1f, 46f))) {
                        val a = f.point(Offset(x, y)); val b = f.point(Offset(x + out * 24, y - long / 2)); val c = f.point(Offset(x + out * 8, y - long))
                        drawPath(Path().apply { moveTo(a.x, a.y); quadraticTo(b.x, b.y, c.x, c.y) }, fatha.tint.copy(alpha = air * (0.35f + 0.65f * up)), style = Stroke(9 * f.scale, cap = StrokeCap.Round))
                    }
                    withTransform({ translate(0f, -HOP * f.scale * up) }) {
                        ink(letter, f)
                        // Fatha pops off when the circle comes
                        withTransform({ translate(40 * u * (1 - air), -46 * u * (1 - air)) }) { writeStroke(bar, bar.length, f, fatha.tint.copy(alpha = air)) }
                    }
                }
                Box(Modifier.height((50 * k).dp), contentAlignment = Alignment.Center) {
                    if (still) WriteSoundButton(letter.sound, mark.clip(letter))
                    // "ba ba ba", louder and louder; a tap says it again
                    else Row(Modifier.clearAndSetSemantics { contentDescription = "ba ba ba" }.writeTap("Play") { SoundEffectManager.tapHaptic(); WriteSounds.say(ba, ba, ba) }.padding(horizontal = (12 * k).dp), horizontalArrangement = Arrangement.spacedBy((16 * k).dp)) {
                        for (i in 0..2) Text(letter.sound + fatha.sound, Modifier.alignByBaseline().graphicsLayer { translationY = -4 * k * density * up }, style = writeBold(listOf(22f, 27f, 34f)[i] * k, fatha.tint.copy(alpha = listOf(0.5f, 0.75f, 1f)[i])))
                    }
                }
            }
            Box(
                Modifier.padding(top = (4 * k).dp).zIndex(3f).size((168 * k).dp, (88 * k).dp).onGloballyPositioned { home = it }.drawBehind {
                    val c = CornerRadius(24 * k * density)
                    drawRoundRect(WriteTheme.paper, cornerRadius = c)
                    drawRoundRect(Color(0xFFDCCBA8), cornerRadius = c, style = Stroke(2.5.dp.toPx(), pathEffect = PathEffect.dashPathEffect(floatArrayOf(8.dp.toPx(), 6.dp.toPx()))))
                }
                    .semantics { contentDescription = mark.name; onClick(if (still) "Take it off the letter" else "Put it on the letter") { rest(!still); true } }
                    .pointerInput(Unit) { awaitEachGesture { val down = awaitFirstDown(); if (!still) { down.consume(); carry(down.id) } } }
            ) {
                Canvas(Modifier.fillMaxSize()) {
                    val b = board?.takeIf { it.isAttached } ?: return@Canvas
                    val f = fit(Size(b.size.width.toFloat(), b.size.height.toFloat())); val pen = Stroke(line.width * f.scale); val r = (line.bounds[2] - line.bounds[0]) / 2 * f.scale; val u = k * density
                    drawCircle(WriteTheme.paperLine, r, style = pen)
                    drawCircle(mark.tint, r * (if (held) 1.1f else if (found) 1f else 1 + 0.07f * pulse), center + at.value, style = pen)
                    if (!found && !held) hand(center + Offset(4 * u, (10 - 8 * pulse) * u), 0.82f * u)
                }
            }
            SaysCard(if (still) "On top" else "${letter.name} won’t stop hopping", AnnotatedString(if (still) "${letter.name} stands still" else "Put the little circle on top"), k) { Face(if (still) mark else fatha, 84 * k) }
        }
        // Its room is kept, so nothing moves when it comes
        LessonPrimaryButton("Continue", Modifier.padding(top = 12.dp).graphicsLayer { alpha = if (found) 1f else 0f }.then(if (found) Modifier else Modifier.clearAndSetSemantics { }), onClick = { if (found) onDone() })
    }
}

/** The mark comes onto the letter, and the child's mouth opens the way it sounds */
@Composable
fun WriteMarkMeetStep(book: WriteBook, mark: WriteMark, lesson: WriteMarkLesson, modifier: Modifier = Modifier, onDone: () -> Unit) {
    val k = LessonTheme.scale(); val calm = rememberCalm(); val letter = book.letter(lesson.meet); val on = lesson.on(lesson.meet)
    val shown = remember { Animatable(0.6f) }
    // 0: away from the letter and unseen, 1: landed
    val drop = remember { Animatable(0f) }; val seen = remember { Animatable(0f) }
    var round by remember { mutableIntStateOf(0) }
    LaunchedEffect(Unit) { shown.animateTo(1f, spring(0.6f, 195f)) }
    LaunchedEffect(round) {
        WriteSounds.say(mark.clip("meet"), mark.clip("mouth"))
        seen.snapTo(0f); drop.snapTo(if (calm) 1f else 0f)
        delay(700)
        launch { seen.animateTo(1f, tween(if (calm) 300 else 150)) }
        launch { delay(250); SoundEffectManager.tapHaptic(); WriteSounds.play(WriteSounds.Effect.Snap) }
        drop.animateTo(1f, spring(0.55f, 158f))
    }
    Column(modifier.fillMaxSize()) {
        Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy((18 * k).dp)) {
            WriteHeading("Meet ${mark.name}")
            Column(
                Modifier.weight(1f, fill = false).fillMaxWidth().heightIn(max = (400 * k).dp).writeCard(RoundedCornerShape(LessonTheme.imageRadius), WriteTheme.paper, WriteTheme.paperLine, 6.dp).padding((12 * k).dp, (16 * k).dp),
                horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy((8 * k).dp)
            ) {
                Canvas(
                    Modifier.weight(1f).fillMaxWidth().graphicsLayer { scaleX = shown.value; scaleY = shown.value }
                        .semantics { contentDescription = "${letter.name} with ${mark.name}" }
                        .writeTap("Play again") { SoundEffectManager.tapHaptic(); round += 1 }
                ) {
                    val fit = WriteFit(on.box, size, 14 * k * density, 0.95f * k * density); val up = (if (mark.kind == WriteMark.Kind.Kasra) 70 else -110) * k * density * (1 - drop.value)
                    ink(letter, fit)
                    drawContext.transform.translate(0f, up); writeStroke(on.line, on.line.length, fit, mark.tint.copy(alpha = seen.value)); drawContext.transform.translate(0f, -up)
                }
                WriteSoundButton(letter.sound + mark.sound, mark.clip(letter))
            }
            SaysCard(lesson.tip, if (mark.kind == WriteMark.Kind.Sukoon) AnnotatedString("No a, no i, no u") else says(mark, "says"), k) {
                Box {
                    Face(book.marks.firstOrNull { it.kind == WriteMark.Kind.Sukoon } ?: mark, 84 * k, Modifier.graphicsLayer { alpha = 1 - seen.value })
                    Face(mark, 84 * k, Modifier.graphicsLayer { alpha = seen.value })
                }
            }
        }
        WriteContinue(Modifier.padding(top = 12.dp), onClick = onDone)
    }
}

/**
 * Continue, hidden until the voice has finished, so the child hears all of it. It comes with the sound off or no internet too.
 * [ready]: the page has started its last line. [after]: by then the voice has begun, if it can.
 */
@Composable
internal fun WriteContinue(modifier: Modifier = Modifier, ready: Boolean = true, after: Long = 1600, onClick: () -> Unit) {
    var heard by remember { mutableStateOf(false) }; val seen by animateFloatAsState(if (heard) 1f else 0f, tween(300), label = "continue")
    LaunchedEffect(ready) { if (ready) { delay(after); WriteSounds.quiet(); heard = true } }
    LessonPrimaryButton("Continue", modifier.graphicsLayer { alpha = seen }.then(if (heard) Modifier else Modifier.clearAndSetSemantics { }), onClick = { if (heard) onClick() })
}

/** Says [clip] and waits for it, and never less than [ms], so a line that can't be said doesn't rush the page */
internal suspend fun writeAtLeast(ms: Long, clip: String) { val from = System.nanoTime(); WriteSounds.sayFirst(clip); delay(ms - (System.nanoTime() - from) / 1_000_000) }

/** How near its place the mark must be let go, in dp. Wide: a small line under a small finger. */
private const val PUT_SNAP = 84f

/** Drag the mark from the tray onto three letters; each one speaks when it lands */
@Composable
fun WriteMarkPutStep(book: WriteBook, mark: WriteMark, lesson: WriteMarkLesson, modifier: Modifier = Modifier, onDone: () -> Unit) {
    val k = LessonTheme.scale(); val scope = rememberCoroutineScope(); val density = LocalDensity.current.density; val pulse = rememberPulse()
    val done by rememberUpdatedState(onDone)
    var round by remember { mutableIntStateOf(0) }
    var solved by remember { mutableStateOf(false) }
    var held by remember { mutableStateOf(false) }
    var missed by remember { mutableStateOf(false) }
    var board by remember { mutableStateOf<LayoutCoordinates?>(null) }
    var home by remember { mutableStateOf<LayoutCoordinates?>(null) }
    val drag = remember { Animatable(Offset.Zero, Offset.VectorConverter) }
    val letter = book.letter(lesson.put[round]); val on = lesson.on(letter.order)
    fun fit(on: WriteMarkOn, size: Size) = WriteFit(on.box, size, 26 * k * density, 0.95f * k * density)
    fun solve() {
        if (solved) return
        solved = true; held = false; missed = false
        SoundEffectManager.tapHaptic(); WriteSounds.play(WriteSounds.Effect.Snap); WriteSounds.say(mark.clip(book.letter(lesson.put[round])))
    }
    fun drop(moved: Offset) {
        val b = board; val h = home
        if (b != null && h != null && b.isAttached && h.isAttached) {
            val here = lesson.on(lesson.put[round])
            val at = b.localPositionOf(h, Offset(h.size.width / 2f, h.size.height / 2f)) + moved
            val size = Size(b.size.width.toFloat(), b.size.height.toFloat())
            if ((fit(here, size).point(here.line.middle) - at).getDistance() < PUT_SNAP * k * density) { solve(); return }
            // Let go somewhere on the letter: the place blinks, and the mark goes home
            if (at.x in 0f..size.width && at.y in 0f..size.height) { missed = true; WriteSounds.play(WriteSounds.Effect.Miss) }
        }
        held = false
        scope.launch { drag.animateTo(Offset.Zero, spring(0.72f, 250f)) }
    }
    LaunchedEffect(Unit) { WriteSounds.say(mark.clip("put")) }
    LaunchedEffect(missed) { if (missed) { delay(700); missed = false } }
    LaunchedEffect(solved) {
        if (!solved) return@LaunchedEffect
        delay(1400)
        if (round == lesson.put.lastIndex) done() else { drag.snapTo(Offset.Zero); round++; solved = false }
    }
    Column(modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy((14 * k).dp)) {
        WriteHeading("Put ${mark.name} ${mark.place}", "Drag the ${mark.look} onto ${letter.name}")
        Rounds(round + if (solved) 1 else 0, lesson.put.size, k)
        Box(
            Modifier.weight(1f, fill = false).fillMaxWidth().heightIn(max = (406 * k).dp)
                .writeCard(RoundedCornerShape(LessonTheme.imageRadius), WriteTheme.paper, WriteTheme.paperLine, 6.dp).onGloballyPositioned { board = it }
        ) {
            val fade = remember(round) { Animatable(0f) }
            LaunchedEffect(round) { fade.animateTo(1f, tween(250)) }
            Canvas(Modifier.fillMaxSize().graphicsLayer { alpha = fade.value }) {
                val f = fit(on, size); val path = on.line.path(on.line.length, f); val w = on.line.width * f.scale
                ink(letter, f)
                if (solved) drawPath(path, mark.tint, style = Stroke(w, cap = StrokeCap.Round))
                else drawPath(path, if (missed) LessonTheme.wrong.copy(alpha = 0.5f) else mark.tint.copy(alpha = if (held) 0.42f else 0.22f), style = Stroke(w * (if (held) 1.12f + 0.23f * pulse else 1.12f), cap = StrokeCap.Round))
            }
            if (solved) WriteBurst(Modifier.matchParentSize(), 150 * k)
        }
        Box(
            Modifier.padding(top = (8 * k).dp).zIndex(3f).size((168 * k).dp, (88 * k).dp).onGloballyPositioned { home = it }.drawBehind {
                val c = CornerRadius(24 * k * density)
                drawRoundRect(WriteTheme.paper, cornerRadius = c)
                drawRoundRect(Color(0xFFDCCBA8), cornerRadius = c, style = Stroke(2.5.dp.toPx(), pathEffect = PathEffect.dashPathEffect(floatArrayOf(8.dp.toPx(), 6.dp.toPx()))))
                piece(WriteTheme.paperLine, k, mark, on)
            }
        ) {
            if (!solved) Canvas(
                Modifier.fillMaxSize()
                    .semantics { contentDescription = mark.name; onClick("Put it on the letter") { solve(); true } }
                    .pointerInput(round) {
                        awaitEachGesture {
                            val down = awaitFirstDown(); down.consume()
                            if (solved) return@awaitEachGesture
                            held = true; SoundEffectManager.tapHaptic()
                            var far = Offset.Zero
                            scope.launch { drag.snapTo(Offset.Zero) }
                            while (true) {
                                val change = awaitPointerEvent().changes.firstOrNull { it.id == down.id } ?: break
                                far += change.positionChange(); change.consume()
                                val to = far
                                scope.launch { drag.snapTo(to) }
                                if (!change.pressed) break
                            }
                            drop(far)
                        }
                    }
                    .graphicsLayer { translationX = drag.value.x; translationY = drag.value.y; val g = if (held) 1.1f else 1 + 0.07f * pulse; scaleX = g; scaleY = g }
            ) {
                if (held) { drawContext.transform.translate(0f, 8 * k * density); piece(LessonTheme.ink.copy(alpha = 0.16f), k, mark, on); drawContext.transform.translate(0f, -8 * k * density) }
                piece(mark.tint, k, mark, on)
            }
        }
        Spacer(Modifier.height((16 * k).dp))
    }
}

/** The mark as a piece to hold, in the middle of the tray */
private fun DrawScope.piece(colour: Color, k: Float, mark: WriteMark, on: WriteMarkOn) {
    val d = k * density
    if (mark.kind == WriteMark.Kind.Damma || mark.kind == WriteMark.Kind.Sukoon) {
        val line = on.line; val r = line.width / 2; val b = line.bounds
        val fit = WriteFit(listOf(b[0] - r, b[1] - r, b[2] + r, b[3] + r), size, max(0f, (size.height - (if (line.closed) 60 else 72) * d) / 2))
        drawPath(line.path(line.length, fit), colour, style = Stroke(line.width * fit.scale, cap = StrokeCap.Round, join = StrokeJoin.Round))
    } else drawLine(colour, center + Offset(23 * d, -8 * d), center + Offset(-23 * d, 8 * d), 17 * d, StrokeCap.Round)
}

/** The letter is already there; the child writes only its mark. [rounds]: each one's letter and mark, one mark in its own lesson and all four in the review. [line]: what she says first. Same finger rules as tracing (WriteTraceRules). */
@OptIn(androidx.compose.ui.ExperimentalComposeUiApi::class)
@Composable
fun WriteMarkWriteStep(book: WriteBook, rounds: List<WriteSound>, line: String, modifier: Modifier = Modifier, onDone: () -> Unit) {
    val k = LessonTheme.scale(); val pulse = rememberPulse()
    val done by rememberUpdatedState(onDone)
    var round by remember { mutableIntStateOf(0) }
    var s by remember { mutableFloatStateOf(0f) }
    var solved by remember { mutableStateOf(false) }
    val now = rounds[round]; val mark = book.mark(now.mark); val lesson = mark.lesson ?: return
    // More than one mark: she names each as its turn comes
    val mixed = remember { rounds.map { it.mark }.toSet().size > 1 }
    val letter = book.letter(now.letter); val on = remember(round) { lesson.writing(letter.order) }; val stroke = on.line
    // Less room round it when the mark is drawn bigger here, so both the mark and the whole letter stay large
    val edge = if (lesson.writeOn == null) 30f else 18f
    LaunchedEffect(round) { val name = if (mixed) mark.clip("name") else null; if (round == 0) WriteSounds.say(*listOfNotNull(line, name).toTypedArray()) else if (name != null) WriteSounds.say(name) }
    LaunchedEffect(solved) {
        if (!solved) return@LaunchedEffect
        SoundEffectManager.tapHaptic(); SoundEffectManager.playCorrectSound(); WriteSounds.say(mark.clip(letter))
        delay(1400)
        if (round == rounds.lastIndex) done() else { s = 0f; round++; solved = false }
    }
    Column(modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy((14 * k).dp)) {
        WriteHeading("Write ${mark.name}", mark.how)
        Rounds(round + if (solved) 1 else 0, rounds.size, k)
        Box(
            Modifier.weight(1f, fill = false).fillMaxWidth().heightIn(max = (446 * k).dp).writeCard(RoundedCornerShape(LessonTheme.imageRadius), edge = 6.dp)
                .semantics { contentDescription = "Writing area for ${mark.name} on ${letter.name}" }
        ) {
            val fade = remember(round) { Animatable(0f) }
            LaunchedEffect(round) { fade.animateTo(1f, tween(250)) }
            Canvas(
                Modifier.fillMaxSize().graphicsLayer { alpha = fade.value }.pointerInput(round) {
                    awaitEachGesture {
                        val down = awaitFirstDown(); down.consume()
                        if (solved) return@awaitEachGesture
                        val fit = WriteFit(on.box, Size(size.width.toFloat(), size.height.toFloat()), edge * k * density, 1.05f * k * density)
                        if ((fit.point(stroke.point(s)) - down.position).getDistance() > WriteTraceRules.GRAB * k * density) return@awaitEachGesture
                        while (true) {
                            val change = awaitPointerEvent().changes.firstOrNull { it.id == down.id } ?: break
                            if (!change.pressed) break
                            change.consume()
                            for (p in change.historical.map { it.position } + change.position) {
                                s = WriteTraceRules.pull(stroke, s, fit.back(p), WriteTraceRules.follow(stroke, fit.scale, k * density))
                                // The line is short, so it must be pulled nearly to its end, not only touched
                                if (s >= stroke.length - 14) { solved = true; return@awaitEachGesture }
                            }
                        }
                    }
                }
            ) {
                val fit = WriteFit(on.box, size, edge * k * density, 1.05f * k * density); val whole = stroke.path(stroke.length, fit); val w = stroke.width * fit.scale
                ink(letter, fit)
                drawPath(whole, WriteTheme.guide, style = Stroke(w * 1.3f, cap = StrokeCap.Round))
                drawPath(whole, WriteTheme.dash, style = Stroke(3.5.dp.toPx(), cap = StrokeCap.Round, pathEffect = PathEffect.dashPathEffect(floatArrayOf(0.1f, 9.dp.toPx()))))
                if (solved || s > 0) writeStroke(stroke, if (solved) stroke.length else s, fit, mark.tint)
                if (!solved) {
                    val at = fit.point(stroke.point(s)); val r = 17 * k * density; val moving = s > 2
                    drawCircle(if (moving) Color.White else LessonTheme.correct, if (moving) r else r * (1 + 0.16f * pulse), at)
                    if (moving) drawCircle(mark.tint, r, at, style = Stroke(4.dp.toPx()))
                    val a = r * 0.46f
                    rotate(stroke.angle(s), at) {
                        drawPath(Path().apply { moveTo(at.x - a, at.y); lineTo(at.x + a, at.y); moveTo(at.x + a * 0.1f, at.y - a * 0.85f); lineTo(at.x + a, at.y); lineTo(at.x + a * 0.1f, at.y + a * 0.85f) },
                            if (moving) mark.tint else Color.White, style = Stroke((3.4f * k).dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round))
                    }
                }
            }
            if (solved) WriteBurst(Modifier.matchParentSize(), 165 * k)
        }
        Spacer(Modifier.height((16 * k).dp))
    }
}

/** The big blue speaker: says [clip] again. [k]: the screen's scale, or less where there is less room. */
@Composable
internal fun HearAgain(clip: String, k: Float) {
    val scope = rememberCoroutineScope(); val pop = remember { Animatable(1f) }
    Box(
        Modifier.padding(bottom = 6.dp).size((118 * k).dp, (104 * k).dp).graphicsLayer { scaleX = pop.value; scaleY = pop.value }
            .drawBehind { drawRoundRect(LessonTheme.primaryEdge, Offset(0f, 6.dp.toPx()), size, CornerRadius(32 * k * density)) }
            .background(LessonTheme.primary, RoundedCornerShape((32 * k).dp))
            .writeTap("Hear it again") {
                SoundEffectManager.tapHaptic(); WriteSounds.say(clip)
                scope.launch { pop.snapTo(1.08f); pop.animateTo(1f, spring(0.45f, 440f)) }
            },
        contentAlignment = Alignment.Center
    ) { Icon(Icons.AutoMirrored.Filled.VolumeUp, "Hear it again", Modifier.size((58 * k).dp), tint = Color.White) }
}

/** She says one, and the child picks it: the same letter with two marks (only the mark's sound can tell), or four to tell apart. [rounds]: each one's cards, the right one first. */
@Composable
fun WriteMarkHearStep(book: WriteBook, mark: WriteMark, rounds: List<List<WriteSound>>, modifier: Modifier = Modifier, onDone: () -> Unit) {
    val k = LessonTheme.scale()
    val items = remember { rounds.map { it.shuffled() } }
    var round by remember { mutableIntStateOf(0) }
    val right = rounds[round][0]; val pair = rounds[round].size == 2
    LaunchedEffect(round) { if (round == 0) WriteSounds.say(mark.clip("hear"), right.clip(book)) else WriteSounds.say(right.clip(book)) }
    BoxWithConstraints(modifier.fillMaxSize()) {
        val h = maxHeight.value
        Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy((14 * k).dp)) {
            WriteHeading("Which one do you hear?", size = 28f)
            HearAgain(right.clip(book), k)
            Rounds(round, rounds.size, k)
            key(round) {
                WriteChoices(items[round], right, if (pair) min(220 * k, h - 285 * k) else min(170 * k, (h - 285 * k) / 2), { if (round == rounds.lastIndex) onDone() else round++ }, { WriteSounds.say(right.clip(book)) }) { sound, _ ->
                    val sign = book.mark(sound.mark)
                    WriteMarked(book.letter(sound.letter).letter, sign.mark, (if (pair) 84 else 62) * k, sign.tint)
                }
            }
        }
    }
}

/** Three marked letters light up one by one, from the right, then join into the first word the child reads */
@Composable
fun WriteMarkReadStep(book: WriteBook, mark: WriteMark, lesson: WriteMarkLesson, modifier: Modifier = Modifier, onDone: () -> Unit) =
    lesson.word.let { WriteReadStep(book, WriteWord(mark.clip("word"), it.text, emptyList(), it.say, it.means, it.picture, it.sounds), mark.clip("read"), false, modifier, onDone) }

/** [first]: said before the letters. [bare]: the last letter shows no mark, as the voice stops there. */
@Composable
fun WriteReadStep(book: WriteBook, word: WriteWord, first: String, bare: Boolean, modifier: Modifier = Modifier, onDone: () -> Unit) {
    val k = LessonTheme.scale(); val context = LocalContext.current; val letters = word.sounds
    // How many letters have been read
    var read by remember { mutableIntStateOf(0) }
    var joined by remember { mutableStateOf(false) }
    val come by animateFloatAsState(if (joined) 1f else 0f, spring(0.6f, 195f), label = "word")
    // A long sound has a wider tile
    fun room(l: WriteSound) = if (l.long == null && l.said != "33-word") 1f else 1.5f
    val picture = remember { context.resources.getIdentifier(word.picture, "drawable", context.packageName) }
    LaunchedEffect(Unit) {
        writeAtLeast(600, first)
        letters.forEachIndexed { i, l -> read = i + 1; writeAtLeast(800, l.clip(book)) }
        joined = true
        SoundEffectManager.tapHaptic(); WriteSounds.say(word.clip)
    }
    Column(modifier.fillMaxSize()) {
        Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy((14 * k).dp)) {
            WriteHeading("Read them together")
            Row(horizontalArrangement = Arrangement.spacedBy((10 * k).dp)) {
                // The first letter stands on the right
                for (i in letters.indices.reversed()) {
                    val on = read > i; val grow by animateFloatAsState(if (read == i + 1 && !joined) 1.05f else 1f, spring(0.65f, 320f), label = "grow")
                    Box(
                        Modifier.weight(room(letters[i])).graphicsLayer { scaleX = grow; scaleY = grow }.padding(bottom = 5.dp).height((108 * k).dp)
                            .drawBehind { drawRoundRect(if (on) Color(0xFFE9B32A) else LessonTheme.lineEdge, Offset(0f, 5.dp.toPx()), size, CornerRadius(20.dp.toPx())) }
                            .background(if (on) Color(0xFFFFF9E6) else Color.White, RoundedCornerShape(20.dp))
                            .drawBehind { drawRoundRect(if (on) WriteTheme.gold else LessonTheme.line, cornerRadius = CornerRadius(20.dp.toPx()), style = Stroke(2.dp.toPx())) }
                            .writeTap("Hear it") { SoundEffectManager.tapHaptic(); WriteSounds.say(letters[i].clip(book)) },
                        contentAlignment = Alignment.Center
                    ) { val sign = book.mark(letters[i].mark); if (letters[i].long != null || letters[i].doubled || letters[i].shown != null) WriteSoundText(book, letters[i], (if (letters[i].long != null && letters[i].doubled) 46 else if (letters[i].shown != null && letters.size > 3) 44 else 52) * k) else WriteMarked(book.letter(letters[i].letter).letter, if (bare && i == letters.lastIndex) "" else sign.mark, 52 * k, sign.tint) }
                }
            }
            // The way to read: an arrow from the right, with a dot under each letter as it is read, and a line under a long sound
            Canvas(Modifier.fillMaxWidth().height((30 * k).dp)) {
                val d = k * density; val y = size.height / 2; val n = letters.size; val all = letters.map(::room).sum()
                drawPath(Path().apply { moveTo(size.width - 14 * d, y); lineTo(8 * d, y); moveTo(19 * d, y - 10 * d); lineTo(8 * d, y); lineTo(19 * d, y + 10 * d) }, LessonTheme.primary, style = Stroke(5 * d, cap = StrokeCap.Round, join = StrokeJoin.Round))
                for (i in 0 until n) {
                    val x = size.width * (1 - (letters.take(i).map(::room).sum() + room(letters[i]) / 2) / all); val far = if (letters[i].long == null) 9 * d else size.width * 0.15f
                    val from = Offset(x - far, y - 9 * d); val dot = Size(2 * far, 18 * d); val c = CornerRadius(9 * d)
                    if (letters[i].times == 2) {
                        // Two dots side by side: said twice. Then the line, if it is long too.
                        val r = 9 * d; val right = if (letters[i].long == null) x + r * 1.1f else x + far
                        for (cx in listOf(right - r, right - 3.2f * r)) { val at = Offset(cx, y); drawCircle(if (read > i) WriteTheme.gold else Color.White, r, at); drawCircle(if (read > i) Color.White else LessonTheme.primary, r, at, style = Stroke(3 * d)) }
                        if (letters[i].long == null) continue
                        val bar = Size(max(2 * r, 2 * far - 4.6f * r), 2 * r)
                        drawRoundRect(if (read > i) WriteTheme.gold else Color.White, from, bar, c); drawRoundRect(if (read > i) Color.White else LessonTheme.primary, from, bar, c, style = Stroke(3 * d))
                        continue
                    }
                    drawRoundRect(if (read > i) WriteTheme.gold else Color.White, from, dot, c); drawRoundRect(if (read > i) Color.White else LessonTheme.primary, from, dot, c, style = Stroke(3 * d))
                }
            }
            Box(Modifier.weight(1f, fill = false).fillMaxWidth().heightIn(max = (330 * k).dp).writeCard(RoundedCornerShape(LessonTheme.imageRadius), WriteTheme.paper, WriteTheme.paperLine, 6.dp), contentAlignment = Alignment.Center) {
                Column(
                    Modifier.graphicsLayer { alpha = come.coerceIn(0f, 1f); scaleX = 0.8f + 0.2f * come; scaleY = scaleX }.padding(vertical = (14 * k).dp),
                    horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy((6 * k).dp)
                ) {
                    Image(painterResource(picture), null, Modifier.weight(1f, fill = false).heightIn(max = (110 * k).dp), contentScale = ContentScale.Fit)
                    if (word.isDouble) WriteArabic(word.coloured(book), 64 * k) else if (word.isLong) WriteArabic(buildAnnotatedString {
                        for (l in letters) { withStyle(SpanStyle(LessonTheme.ink)) { append(book.letter(l.letter).letter + if (l.mark == 32) "" else book.mark(l.mark).mark) }; withStyle(SpanStyle(LessonTheme.primary)) { append(l.far(book)) } }
                    }, 64 * k) else WriteArabic(word.text, 64 * k, LessonTheme.ink)
                    Text(word.means, style = writeBold(21 * k))
                    WriteSoundButton(word.say, word.clip, Modifier.padding(top = 2.dp))
                }
                if (joined) WriteBurst(Modifier.matchParentSize(), 160 * k)
            }
        }
        WriteContinue(Modifier.padding(top = 12.dp), ready = joined, onClick = onDone)
    }
}
