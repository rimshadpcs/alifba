package com.alifba.alifba.presenation.write

import android.content.Context
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.asComposePath
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import com.alifba.alifba.R
import com.alifba.alifba.ui_components.widgets.LessonTheme
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin

/*
 * Unit 8, "Doubles": the data of lessons 43 to 46 (content/write/doubles.py). Shadda is a letter said twice, so twin chicks stand for it; a doubled mark (tanween) ends
 * in "n", so a bell rings for it. Their drawings are in write_plays.json, like the games'. iOS: WriteDoubleLesson.swift.
 */

internal const val SHADDA = "\u0651"

/** The pages a lesson about doubles is made of; each lesson lists its own, in order */
@Serializable
enum class WriteDoublePage {
    @SerialName("twins") Twins, @SerialName("made") Made, @SerialName("pairs") Pairs, @SerialName("hear") Hear, @SerialName("shadda") Shadda, @SerialName("rows") Rows, @SerialName("put") Put,
    @SerialName("three") Three, @SerialName("add") Add, @SerialName("play") Play, @SerialName("tap") Tap, @SerialName("build") Build, @SerialName("read") Read, @SerialName("write") Write,
    @SerialName("endings") Endings, @SerialName("match") Match
}

/** The pill that says what the lesson is about: "shadda", "an" */
@Serializable data class WriteDoubleButton(val say: String, val clip: String)
/** Sounds under one another, how each is spelled in English, and what to notice */
@Serializable data class WriteDoubleRows(val title: String, val sounds: List<WriteSound>, val says: List<String>, val small: String, val big: String)
@Serializable data class WriteDoublePairs(val title: String, val sounds: List<List<WriteSound>>, val says: List<List<String>>? = null)
/** Each round's two cards, the right one first */
@Serializable data class WriteDoubleHear(val title: String, val rounds: List<List<WriteSound>>)
/** A stroke in its own colour */
@Serializable data class WriteDoubleInk(val d: String, val width: Float, val colour: String? = null) { val line by lazy { WriteLine(WriteStroke(d, width)) } }
/** A mark to drag onto a letter: what is on it already, the mark in its place, and that place (left, top, width, height), all in the letter's numbers */
@Serializable data class WriteDoublePut(val letter: Int, val mark: Int, val sign: String, val there: List<WriteDoubleInk>, val second: WriteDoubleInk, val slot: List<Float>, val box: List<Float>, val sound: WriteSound, val say: String? = null)
@Serializable data class WriteDoubleAdd(val title: String, val rounds: List<WriteDoublePut>, val small: String, val big: String)
@Serializable data class WriteDoubleTap(val title: String, val line: String, val list: List<WriteSoundTap>)
/** The mark that ends a whole word. [faint]: the word's other marks, which come by themselves. */
@Serializable data class WriteDoubleLast(val line: String, val sign: String, val small: String, val big: String, val faint: List<WriteStroke>, val pen: WriteJoinedShape)
@Serializable data class WriteDoubleEnd(val title: String, val note: String, val words: List<String>)

/**
 * [badge]: what stands for it on the path, بَّ. [sign]: its sign in WriteBook.signs. [shadda]: Shadda to write on each of these letters. [three]: "Which one do you hear?", each round's right answer.
 * [play]: its one game, with what comes by in [pop], and [found] said at its end. [endings]: one word with three endings; [match]: words to match with their pictures. [pen]: the shapes of the
 * word it ends with, and [last] the mark on it.
 */
@Serializable
data class WriteDoubleLesson(
    val order: Int, val unit: Int, val name: String, val badge: WriteSound, val sign: String, val button: WriteDoubleButton, val pages: List<WriteDoublePage>,
    val made: WriteDoubleRows? = null, val rows: WriteDoubleRows? = null, val pairs: WriteDoublePairs? = null, val hear: WriteDoubleHear? = null, val shadda: List<WriteJoinedShape> = emptyList(),
    val put: List<WriteDoublePut> = emptyList(), val add: WriteDoubleAdd? = null, val three: List<WriteSound> = emptyList(),
    val play: WritePlayKind, val look: String, val pop: List<WriteSound>, val found: String, val tap: WriteDoubleTap? = null, val build: String? = null,
    val endings: List<String> = emptyList(), val match: List<String> = emptyList(), val read: String, val write: String, val pen: List<WriteJoinedShape>, val last: WriteDoubleLast, val end: WriteDoubleEnd
) {
    fun clip(line: String) = "$order-$line"
    /** What its game is after: a letter with Shadda, or in the later lessons any doubled mark */
    fun wants(s: WriteSound) = if (sign == "shadda") s.times == 2 else s.doubled

    /** Every line it says that isn't named after it, to be fetched ahead */
    fun otherClips(book: WriteBook): List<String> {
        val words = (end.words + tap?.list.orEmpty().map { it.word } + endings + match + listOfNotNull(build, read, write)).distinct().map(book::word)
        val sounds = pop + made?.sounds.orEmpty() + rows?.sounds.orEmpty() + pairs?.sounds.orEmpty().flatten() + hear?.rounds.orEmpty().flatten() + (put + add?.rounds.orEmpty()).map { it.sound } + three + words.flatMap { it.sounds }
        return (sounds.map { it.clip(book) } + words.map { it.clip } + pen.map { book.letter(it.letter).letterClip } + listOfNotNull(button.clip, tap?.line, last.line, "29-hear", "29-read")).distinct()
    }
}

/** The mark written twice */
internal val WriteMark.twice get() = when (kind) { WriteMark.Kind.Fatha -> "\u064B"; WriteMark.Kind.Kasra -> "\u064D"; WriteMark.Kind.Damma -> "\u064C"; WriteMark.Kind.Sukoon -> mark }
/** It has Shadda, or its mark is doubled */
internal val WriteSound.doubled get() = times == 2 || bell == true
/** The same letter with another mark, doubled in the same way */
internal fun WriteSound.with(order: Int) = if (order == mark) this else copy(mark = order, said = null)

/** The Alif that comes with two Fathas, as it says nothing */
private val quiet = Color(0xFFB9C0D6)

/** The outlines of a letter with Shadda and a vowel, which the font draws as one picture: everything, only Shadda, the bare letters, and the long letter's own part */
private class WriteTwinInk(val whole: Path, val twin: Path, val bare: Path, val far: Path?, val width: Float, val up: Float, val height: Float) {
    companion object {
        private val known = mutableMapOf<String, WriteTwinInk>()
        private var paint: android.graphics.Paint? = null

        /** At 100 a line, its baseline at 0 */
        fun of(context: Context, letter: String, vowel: String, far: String, low: Boolean) = known.getOrPut("$letter|$vowel|$far") {
            val pen = paint ?: android.graphics.Paint().apply { textSize = 100f; typeface = androidx.core.content.res.ResourcesCompat.getFont(context, R.font.baloo_bhaijaan_bold) }.also { paint = it }
            fun outline(text: String) = android.graphics.Path().also { pen.getTextPath(text, 0, text.length, 0f, 0f, it) }
            val whole = outline(letter + vowel + SHADDA + far); val bare = outline(letter + far)
            val mine = parts(bare); val marks = parts(whole).filter { p -> mine.none { near(it.second, p.second) } }
            // Shadda is the piece nearest the letter, but over a Kasra
            val twin = (if (low) marks.minByOrNull { it.second.top } else marks.maxByOrNull { it.second.top })?.first ?: android.graphics.Path()
            val end = if (far.isEmpty()) null else mine.minByOrNull { it.second.left }?.first
            val m = pen.fontMetrics
            WriteTwinInk(whole.asComposePath(), twin.asComposePath(), bare.asComposePath(), end?.asComposePath(), pen.measureText(letter + far), -m.ascent, m.descent - m.ascent)
        }

        /** The separate outlines, each with what it covers */
        private fun parts(path: android.graphics.Path): List<Pair<android.graphics.Path, android.graphics.RectF>> {
            val way = android.graphics.PathMeasure(path, true); val all = mutableListOf<Pair<android.graphics.Path, android.graphics.RectF>>()
            do { if (way.length > 0) { val p = android.graphics.Path(); way.getSegment(0f, way.length, p, true); p.close(); all += p to android.graphics.RectF().also { p.computeBounds(it, true) } } } while (way.nextContour())
            return all
        }
        private fun near(a: android.graphics.RectF, b: android.graphics.RectF) = abs(a.left - b.left) + abs(a.top - b.top) + abs(a.right - b.right) + abs(a.bottom - b.bottom) < 4
    }
}

/** A doubled sound, each part in its own colour: Shadda blue, the mark in its own, and the Alif that comes with two Fathas grey */
@Composable
internal fun WriteDoubleText(book: WriteBook, sound: WriteSound, size: Float, modifier: Modifier, ink: Color, tint: Color) {
    val mark = book.mark(sound.mark); val letter = book.letter(sound.letter).letter; val far = sound.far(book); val all = sound.text(book)
    if (sound.bell == true) {
        // The marked letter below, the bare one exactly over it (a mark takes no width). Laam and Alif are one picture, so there the Alif can't be grey.
        val one = far.isNotEmpty() && sound.letter == 23
        fun inks(first: String, a: Color, b: Color) = buildAnnotatedString { withStyle(SpanStyle(a)) { append(first); if (one) append(far) }; if (!one) withStyle(SpanStyle(b)) { append(far) } }
        Box(modifier.clearAndSetSemantics { contentDescription = all }, contentAlignment = Alignment.Center) {
            WriteArabic(inks(letter + mark.twice, mark.tint, quiet), size); WriteArabic(inks(letter, ink, Color.Transparent), size)
        }
        return
    }
    val context = LocalContext.current; val shape = remember(sound) { WriteTwinInk.of(context, letter, if (sound.mark == 32) "" else mark.mark, far, mark.kind == WriteMark.Kind.Kasra) }
    // As big as the same words in WriteArabic
    Canvas(modifier.wrapContentHeight(unbounded = true).size((shape.width * size / 100).dp, (shape.height * size / 100).dp).clearAndSetSemantics { contentDescription = all }) {
        val s = size * density / 100
        withTransform({ translate(0f, shape.up * s); scale(s, s, Offset.Zero) }) {
            drawPath(shape.whole, mark.tint); drawPath(shape.twin, LessonTheme.primary); drawPath(shape.bare, ink); shape.far?.let { drawPath(it, tint) }
        }
    }
}

/** The word with what is doubled in its colour: a letter with Shadda blue, an ending that rings in its mark's */
internal fun WriteWord.coloured(book: WriteBook): AnnotatedString = buildAnnotatedString {
    for ((part, s) in parts.zip(sounds)) {
        if (s.shown != null) { append(part.takeWhile { it == ' ' }); append(writePieces(s.shown)); continue }
        val far = if (s.times == 2) s.long?.let { book.letter(it).letter }.orEmpty() else ""
        withStyle(SpanStyle(if (s.bell == true) book.mark(s.mark).tint else if (s.times == 2) LessonTheme.primary else LessonTheme.ink)) { append(part.removeSuffix(far)) }
        if (far.isNotEmpty()) withStyle(SpanStyle(LessonTheme.ink)) { append(far) }
    }
}

/** A mark's sign as the pen writes it, as big as fits */
@Composable
internal fun WriteSign(book: WriteBook, name: String, colour: Color, modifier: Modifier = Modifier) {
    val lines = remember(name) { book.signs[name].orEmpty().map { WriteLine(it) } }
    Canvas(modifier) { sign(lines, Rect(Offset.Zero, size), colour) }
}

private fun DrawScope.sign(lines: List<WriteLine>, r: Rect, colour: Color, bold: Float = 1f) {
    val fit = WriteFit(listOf(-60f, -56f, 60f, 56f), r.size)
    withTransform({ translate(r.left, r.top) }) { for (line in lines) drawPath(line.path(line.length, fit), colour, style = Stroke(line.width * fit.scale * bold, cap = StrokeCap.Round, join = StrokeJoin.Round)) }
}

/** A doubled mark over a dashed ring that stands for any letter */
@Composable
internal fun WriteSignRing(book: WriteBook, name: String, modifier: Modifier = Modifier) {
    val lines = remember(name) { book.signs[name].orEmpty().map { WriteLine(it) } }
    val colour = when (name) { "shadda" -> LessonTheme.primary; "fathas" -> book.mark(29).tint; "kasras" -> book.mark(30).tint; else -> book.mark(31).tint }
    Canvas(modifier) {
        val s = min(size.width, size.height) / 100; val left = (size.width - 100 * s) / 2; val top = (size.height - 100 * s) / 2
        drawCircle(WriteTheme.dash, 22 * s, Offset(left + 50 * s, top + 68 * s), style = Stroke(5 * s, pathEffect = PathEffect.dashPathEffect(floatArrayOf(7 * s, 6.8f * s))))
        sign(lines, Rect(Offset(left + 18 * s, top - 12 * s), Size(64 * s, 60 * s)), colour, 1.2f)
    }
}

/** One of the drawings in write_plays.json on its own, [height] dp tall. [box]: what it covers, in its own numbers. */
@Composable
internal fun WritePicture(name: String, box: Rect, height: Float, modifier: Modifier = Modifier) {
    val context = LocalContext.current; val art = remember { WriteArt.get(context) }
    Canvas(modifier.size((box.width * height / box.height).dp, height.dp)) {
        val s = size.height / box.height
        withTransform({ scale(s, s, Offset.Zero); translate(-box.left, -box.top) }) { art.paint(this, WriteCel.art(name), 0f) }
    }
}

internal val chickBox = Rect(-36f, -46f, 36f, 42f)
internal val twinsBox = Rect(-59f, -46f, 59f, 42f)

/** The bell that rings for a doubled mark. It swings for a moment each time [ringing] turns on. */
@Composable
internal fun WriteBell(ringing: Boolean, height: Float, modifier: Modifier = Modifier) {
    val context = LocalContext.current; val art = remember { WriteArt.get(context) }; val calm = rememberCalm(); val time = remember { Animatable(2f) }
    LaunchedEffect(ringing) { if (ringing) { time.snapTo(0f); time.animateTo(2f, tween(2000, easing = LinearEasing)) } }
    Canvas(modifier.size((144 * height / 94).dp, height.dp)) {
        val s = size.height / 94; val t = time.value; val left = max(0f, 1 - t / 1.8f); val turn = (if (calm) 5 else 16) * sin(t * 11) * left
        withTransform({ scale(s, s, Offset.Zero); translate(72f, 4f) }) {
            if (left > 0) art.paint(this, WriteCel.art("bell_waves", alpha = min(1f, left * 2.5f)), 0f)
            art.paint(this, WriteCel.art("clapper_0", turn = turn * 1.35f), 0f); art.paint(this, WriteCel.art("bell_0", turn = turn), 0f)
        }
    }
}

/** What stands beside a sound: a chick, twins, a bell, or a long caterpillar. A plain short sound beside a ringing one has nothing. [on]: it is being said. */
@Composable
internal fun WriteDoubleArt(sound: WriteSound, height: Float, on: Boolean = false) = when {
    sound.times == 2 -> WritePicture("twins", twinsBox, height)
    sound.times == 1 -> WritePicture("chick", chickBox, height)
    sound.bell == true -> WriteBell(on, height)
    sound.long != null -> WriteCrawl(WriteCat.LONG, height)
    else -> Spacer(Modifier.width(1.dp).height(height.dp))
}
