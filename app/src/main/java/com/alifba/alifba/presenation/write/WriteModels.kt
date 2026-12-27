package com.alifba.alifba.presenation.write

import android.content.Context
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import com.alifba.alifba.R
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import kotlin.math.atan2
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.min

/**
 * The Write tab's 28 letters, the little marks, the joined letters and the long sounds after them, read from write/write_letters.json (made by content/write/build.py; the same file in both
 * apps). iOS: WriteModels.swift.
 */
@Serializable
data class WriteBook(val about: String = "", val voice: WriteVoice? = null, val units: List<WriteUnit>, val letters: List<WriteLetter>, val marks: List<WriteMark> = emptyList(),
    /** Unit 6: how joined letters are written, the first words, and its lessons */
    val shapes: Map<String, WriteJoinedShape> = emptyMap(), val words: Map<String, WriteWord> = emptyMap(), val joins: List<WriteJoin> = emptyList(),
    /** Unit 7 on: lessons about sounds, from the long ones */
    val sounds: List<WriteSoundLesson> = emptyList(),
    /** Unit 8: Shadda and the doubled marks, and the marks' signs as pen strokes round (0, 0) */
    val doubles: List<WriteDoubleLesson> = emptyList(), val signs: Map<String, List<WriteStroke>> = emptyMap(),
    /** Unit 9: tied Taa and Hamza, the word "the", little words, and the first sentence */
    val firsts: List<WriteFirstLesson> = emptyList()
) {
    fun letter(order: Int) = letters[order - 1]
    fun lettersOf(unit: Int) = letters.filter { it.unit == unit }
    fun mark(order: Int) = marks[order - marks[0].order]
    fun marksOf(unit: Int) = marks.filter { it.unit == unit }
    fun join(order: Int) = joins[order - joins[0].order]
    fun joinsOf(unit: Int) = joins.filter { it.unit == unit }
    fun sound(order: Int) = sounds[order - sounds[0].order]
    fun soundsOf(unit: Int) = sounds.filter { it.unit == unit }
    fun double(order: Int) = doubles[order - doubles[0].order]
    fun doublesOf(unit: Int) = doubles.filter { it.unit == unit }
    fun first(order: Int) = firsts[order - firsts[0].order]
    fun firstsOf(unit: Int) = firsts.filter { it.unit == unit }
    fun word(name: String) = words.getValue(name)
    fun shape(name: String) = shapes.getValue(name)
    /** Every step of the path in order: each unit's letters, marks, joining or sound lessons, then its review */
    val spots: List<WriteSpot> by lazy { units.flatMap { u -> lettersOf(u.id).map { WriteSpot.Letter(it.order) } + marksOf(u.id).map { WriteSpot.Mark(it.order) } + joinsOf(u.id).map { WriteSpot.Join(it.order) } + soundsOf(u.id).map { WriteSpot.Sound(it.order) } + doublesOf(u.id).map { WriteSpot.Double(it.order) } + firstsOf(u.id).map { WriteSpot.First(it.order) } + WriteSpot.Review(u.id) } }
    /** False for a step whose lesson isn't made yet; it stands on the path as "soon" */
    fun isMade(spot: WriteSpot) = when (spot) {
        is WriteSpot.Letter, is WriteSpot.Join, is WriteSpot.Sound, is WriteSpot.Double, is WriteSpot.First -> true
        is WriteSpot.Mark -> mark(spot.order).lesson != null
        is WriteSpot.Review -> units[spot.unit - 1].review.isNotEmpty()
    }
    fun unitOf(spot: WriteSpot) = when (spot) {
        is WriteSpot.Letter -> letter(spot.order).unit
        is WriteSpot.Mark -> mark(spot.order).unit
        is WriteSpot.Join -> join(spot.order).unit
        is WriteSpot.Sound -> sound(spot.order).unit
        is WriteSpot.Double -> double(spot.order).unit
        is WriteSpot.First -> first(spot.order).unit
        is WriteSpot.Review -> spot.unit
    }

    companion object {
        private val json = Json { ignoreUnknownKeys = true }
        @Volatile private var book: WriteBook? = null
        fun get(context: Context): WriteBook = book ?: json.decodeFromString(serializer(), context.applicationContext.assets.open("write/write_letters.json").bufferedReader().use { it.readText() }).also { book = it }
    }
}

/** The spoken lines in Storage: [clips] are at [path]audio/<clip>.mp3. A letter not in it yet stays quiet. */
@Serializable data class WriteVoice(val path: String, val version: Int, val clips: List<String>)

/** [letter]: what a letters' review asks about. A marks' review has [rounds] (each one's right answer), [pop] and [look] for the koi, and [on] for giving a letter its mark.
 * The joined letters' review (content/write/joins.py) has the rest. [will]: pairs in reading order. [hero], [look] and [swim]: the koi. [word] and [pen]: the word to write and its
 * letters' shapes in place. [read]: words to read, each round's right one first.
 * The long sounds' review (content/write/sounds.py) also uses rounds, look and read. [fits]: words with their long letter missing, one of [from].
 * The doubles' review (content/write/doubles.py) also uses rounds, look, word, pen and read. [cards]: three sounds and which one she says. [gaps]: words with a doubled letter missing, and three to
 * choose from. [twins]: each round's pairs. [says]: what happens, and the kind word for it, one of [words]. [ends]: the marks written last, in turn.
 * The first words' review (content/write/firsts.py) is mostly pages of its lessons, [page]. [blanks]: words with a letter missing that isn't one of the 28. [sky]: what the balloon flies past, a screen each.
 * [clips]: every line it says. */
@Serializable
data class WriteQuestion(
    val kind: String, val letter: Int? = null, val mark: Int? = null, val rounds: List<WriteSound> = emptyList(),
    val pop: List<WriteMarkPop> = emptyList(), val look: String = "", val on: List<WriteMarkOn> = emptyList(),
    val which: List<WriteJoinWhich> = emptyList(), val will: List<List<Int>> = emptyList(), val hero: Int? = null, val swim: List<WriteForm> = emptyList(), val dots: List<WriteJoinDots> = emptyList(),
    val pieces: List<Int> = emptyList(), val word: String? = null, val pen: List<WriteJoinedShape> = emptyList(), val read: List<List<String>> = emptyList(),
    val fits: List<WriteSoundTap> = emptyList(), val from: List<Int> = emptyList(),
    val cards: List<WriteOneOf> = emptyList(), val gaps: List<WriteGapData> = emptyList(), val twins: List<List<WriteSound>> = emptyList(), val says: List<WriteSay> = emptyList(), val words: List<String> = emptyList(),
    val ends: List<WriteDoubleLast> = emptyList(),
    val page: WriteFirstPage? = null, val blanks: List<WriteBlank> = emptyList(), val sky: List<List<String>> = emptyList(), val clips: List<String> = emptyList()
)
@Serializable data class WriteUnit(val id: Int, val label: String, val title: String, val review: List<WriteQuestion>)
@Serializable data class WriteStroke(val d: String, val width: Float)
@Serializable data class WriteSlot(val id: String, val x: Float, val y: Float) { val at get() = Offset(x, y) }
@Serializable data class WriteMember(val letter: String, val label: String)

/**
 * [answer]: the slot this letter's dots go in, null for a letter with no dots. [pieces]: the dot pieces to choose from, by how
 * many dots each has. [extraDots]: for a letter with no dots, its sibling's dots, for the child to take away.
 */
@Serializable
data class WriteDetective(
    val slots: List<WriteSlot>, val answer: String? = null, val pieces: List<Int>, val extraDots: List<List<Float>> = emptyList(),
    @SerialName("from") val sibling: String? = null, val family: List<WriteMember>, val box: List<Float>, val done: String
)

/**
 * [free]: open to a child without premium. [shape]: what the letter's picture is ("a boat with a fish below"). [span]: the
 * picture's square, centred on the letter, in the letter's own numbers. [reach]: how wide and how
 * tall the picture itself is, both ways from the letter's middle. [dots]: x, y, radius. [box]: what the ink covers (left, top,
 * right, bottom).
 */
@Serializable
data class WriteLetter(
    val order: Int, val unit: Int, val letter: String, val name: String, val sound: String, val free: Boolean, val shape: String, val span: Float, val reach: List<Float>,
    val strokes: List<WriteStroke>, val dots: List<List<Float>>, val box: List<Float>, val detective: WriteDetective? = null,
    val look: String? = null, val lookalikes: List<String>, val otherPictures: List<Int>,
    /** Its lesson's two games: after tracing, and after the pictures (WritePlay.kt) */
    val plays: List<WritePlayKind> = emptyList()
) {
    /** One of this letter's spoken lines: clip("meet") is 05-meet ("This is jeem. It says ja, ja.") */
    fun clip(line: String) = "%02d-%s".format(java.util.Locale.ROOT, order, line)
    /** The letter's name alone */
    val letterClip get() = clip("name")
    val lines: List<WriteLine> by lazy { strokes.map { WriteLine(it) } }
}

/** The mark's line on one letter, in that letter's own numbers. [box]: what the letter and the mark cover together. */
@Serializable data class WriteMarkOn(val letter: Int, val stroke: WriteStroke, val box: List<Float>) { val line by lazy { WriteLine(stroke) } }
@Serializable data class WriteMarkPop(val letter: Int, val mark: String)
/** The first word they read: its letters with their marks, and the drawable that shows what it means */
@Serializable data class WriteMarkWord(val sounds: List<WriteSound>, val text: String, val say: String, val means: String, val picture: String)

/**
 * [pages]: the lesson's pages, in order. [look]: the hint beside the bubbles or the koi. [tip]: how the mouth goes. [meet]: the letter the mark is met on, after hearing it with all
 * four marks; [every]: those it is heard on; [put] and [write]: those it is put on and written on. [tell] and
 * [hear]: each round's cards, the right one first: one letter with two marks, then four to tell apart. [pop]: the bubbles or koi in the
 * order they come, right when the mark is this one.
 */
@Serializable
data class WriteMarkLesson(
    val pages: List<WriteMarkPage>, val look: String, val tip: String, val meet: Int, val every: List<Int>, val tell: List<List<WriteSound>>, val on: List<WriteMarkOn>, val put: List<Int>, val write: List<Int>,
    val pop: List<WriteMarkPop>, val hear: List<List<WriteSound>>, val word: WriteMarkWord,
    /** The mark drawn bigger for the writing page, when it is too small for a finger; null when [on] will do */
    val writeOn: List<WriteMarkOn>? = null
) {
    fun on(letter: Int) = on.firstOrNull { it.letter == letter } ?: on[0]
    fun writing(letter: Int) = writeOn?.firstOrNull { it.letter == letter } ?: on(letter)
}

/**
 * A little mark that gives a letter its short vowel. Its [order] carries on from the letters (Fatha is 29). [lesson] is null
 * until it is made: the path shows it as "soon".
 */
@Serializable
data class WriteMark(val order: Int, val unit: Int, val name: String, val mark: String, val sound: String, val colour: String, val lesson: WriteMarkLesson? = null) {
    enum class Kind { Fatha, Kasra, Damma, Sukoon }
    val kind get() = when (mark) { "\u0650" -> Kind.Kasra; "\u064F" -> Kind.Damma; "\u0652" -> Kind.Sukoon; else -> Kind.Fatha }
    val tint get() = Color(0xFF000000 or colour.toLong(16))
    /** A child's face with its mouth the way this mark sounds */
    val face get() = when (kind) { Kind.Fatha -> R.drawable.write_mouth_29; Kind.Kasra -> R.drawable.write_mouth_30; Kind.Damma -> R.drawable.write_mouth_31; Kind.Sukoon -> R.drawable.write_mouth_32 }
    /** What it looks like, for "Drag the line onto Taa" */
    val look get() = when (kind) { Kind.Damma -> "tiny Waaw"; Kind.Sukoon -> "little circle"; else -> "line" }
    /** How it is written */
    val how get() = when (kind) {
        Kind.Damma -> "Round, then a little tail. Start at the green dot"
        Kind.Sukoon -> "All the way round. Start at the green dot"
        else -> "Only the little line. Start at the green dot"
    }
    /** Where it goes on a letter */
    val place get() = if (kind == Kind.Kasra) "below" else "on top"
    /** One of this mark's spoken lines: clip("meet") is 29-meet */
    fun clip(line: String) = "$order-$line"
    /** A letter said with this mark: Fatha on Taa, 29-s03, is "ta" */
    fun clip(letter: WriteLetter) = clip("s%02d".format(java.util.Locale.ROOT, letter.order))
}

sealed interface WriteSpot {
    data class Letter(val order: Int) : WriteSpot
    data class Mark(val order: Int) : WriteSpot
    /** A group of letters to join up (33 to 39) */
    data class Join(val order: Int) : WriteSpot
    /** A lesson about sounds (40 on) */
    data class Sound(val order: Int) : WriteSpot
    /** A lesson about Shadda or the doubled marks (43 to 46) */
    data class Double(val order: Int) : WriteSpot
    /** A lesson of first words (47 to 50) */
    data class First(val order: Int) : WriteSpot
    data class Review(val unit: Int) : WriteSpot

    /** Its name in the garden's table */
    val gardenTask get() = when (this) {
        is Letter -> "letter:$order"
        is Mark -> "mark:$order"
        is Join -> "join:$order"
        is Sound -> "sound:$order"
        // Saved with the sounds, and the garden reads that list back as "sound:43"
        is Double -> "sound:$order"
        is First -> "sound:$order"
        is Review -> "review:$unit"
    }

    /** For PostHog: the same names on every step, so the whole path fits in one chart */
    fun facts(book: WriteBook): Map<String, Any> {
        val (kind, number) = when (this) {
            is Letter -> "letter" to order
            is Mark -> "mark" to order
            is Join -> "join" to order
            is Sound -> "sound" to order
            is Double -> "double" to order
            is First -> "first" to order
            is Review -> "review" to null
        }
        return mapOf("unit" to book.unitOf(this), "path_step" to book.spots.indexOf(this) + 1, "lesson_kind" to kind) + if (number != null) mapOf("lesson_number" to number) else emptyMap()
    }
}

/** One stroke's middle line as points close together, so a place on it is just a distance from its start */
class WriteLine(stroke: WriteStroke) {
    val points: List<Offset>
    val at: FloatArray
    val width = stroke.width
    val length get() = at.last()

    init {
        // d has only M and C, in absolute numbers
        val n = Regex("-?[0-9.]+").findAll(stroke.d).map { it.value.toFloat() }.toList()
        val out = mutableListOf(Offset(n[0], n[1]))
        var i = 2
        while (i + 5 < n.size) {
            val a = out.last(); val b = Offset(n[i], n[i + 1]); val c = Offset(n[i + 2], n[i + 3]); val e = Offset(n[i + 4], n[i + 5])
            val steps = max(4, (hypot(e.x - a.x, e.y - a.y) / 3).toInt())
            for (k in 1..steps) {
                val t = k / steps.toFloat(); val u = 1 - t
                out += a * (u * u * u) + b * (3 * t * u * u) + c * (3 * t * t * u) + e * (t * t * t)
            }
            i += 6
        }
        points = out
        at = FloatArray(out.size)
        for (k in 1 until out.size) at[k] = at[k - 1] + (out[k] - out[k - 1]).getDistance()
    }

    /** What the line covers (left, top, right, bottom), and its middle */
    val bounds by lazy { listOf(points.minOf { it.x }, points.minOf { it.y }, points.maxOf { it.x }, points.maxOf { it.y }) }
    val middle get() = Offset((bounds[0] + bounds[2]) / 2, (bounds[1] + bounds[3]) / 2)
    /** It ends where it began, like Sukoon's circle */
    val closed get() = (points.first() - points.last()).getDistance() < 1

    fun point(s: Float): Offset {
        if (s <= 0) return points[0]
        val k = at.indexOfFirst { it >= s }
        if (k <= 0) return points.last()
        return points[k - 1] + (points[k] - points[k - 1]) * ((s - at[k - 1]) / max(at[k] - at[k - 1], 0.001f))
    }

    /** Which way the pen moves here, in degrees. At the very end, the way it came. */
    fun angle(s: Float): Float {
        val from = s.coerceIn(0f, length - 6); val a = point(from); val b = point(from + 6)
        return Math.toDegrees(atan2(b.y - a.y, b.x - a.x).toDouble()).toFloat()
    }

    fun path(to: Float, fit: WriteFit) = Path().apply {
        fit.point(points[0]).let { moveTo(it.x, it.y) }
        for (k in 1 until points.size) if (at[k] <= to) fit.point(points[k]).let { lineTo(it.x, it.y) }
        if (to < length) fit.point(point(to)).let { lineTo(it.x, it.y) }
    }
}

/** Where a letter's own numbers land in a view, in pixels: centred, as big as fits */
class WriteFit(box: List<Float>, size: Size, padding: Float = 0f, most: Float = Float.MAX_VALUE) {
    val scale = max(0.01f, min(min((size.width - 2 * padding) / (box[2] - box[0]), (size.height - 2 * padding) / (box[3] - box[1])), most))
    private val dx = size.width / 2 - (box[0] + box[2]) / 2 * scale
    private val dy = size.height / 2 - (box[1] + box[3]) / 2 * scale
    fun point(p: Offset) = Offset(p.x * scale + dx, p.y * scale + dy)
    fun back(p: Offset) = Offset((p.x - dx) / scale, (p.y - dy) / scale)
}

fun DrawScope.writeStroke(line: WriteLine, to: Float, fit: WriteFit, colour: Color) =
    drawPath(line.path(to, fit), colour, style = Stroke(line.width * fit.scale, cap = StrokeCap.Round, join = StrokeJoin.Round))

fun DrawScope.writeDot(d: List<Float>, fit: WriteFit, colour: Color) = drawCircle(colour, d[2] * fit.scale, fit.point(Offset(d[0], d[1])))

/** A whole letter drawn from its strokes. [padding] and [most] are in dp. [shade] is a solid edge below it. */
@Composable
fun WriteInk(letter: WriteLetter, colour: Color, modifier: Modifier = Modifier, dots: Boolean = true, box: List<Float> = letter.box, padding: Float = 0f, most: Float = 100f, shade: Color? = null) {
    Canvas(modifier) {
        fun all(fit: WriteFit, c: Color) {
            letter.lines.forEach { writeStroke(it, it.length, fit, c) }
            if (dots) letter.dots.forEach { writeDot(it, fit, c) }
        }
        val fit = WriteFit(box, size, padding * density, most * density)
        if (shade != null) { drawContext.transform.translate(0f, 5 * density); all(fit, shade); drawContext.transform.translate(0f, -5 * density) }
        all(fit, colour)
    }
}
