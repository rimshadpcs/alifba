package com.alifba.alifba.presenation.write

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import com.alifba.alifba.ui_components.widgets.LessonTheme
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/*
 * Unit 7, "Long sounds": the data of lessons 40 to 42, one a long letter (content/write/sounds.py), and the caterpillar that shows how long a sound is.
 * iOS: WriteSoundLesson.swift.
 */

/** The pages a sound lesson is made of; each lesson lists its own, in order */
@Serializable
enum class WriteSoundPage {
    @SerialName("pull") Pull, @SerialName("made") Made, @SerialName("pairs") Pairs, @SerialName("hear") Hear, @SerialName("which") Which, @SerialName("play") Play, @SerialName("tap") Tap,
    @SerialName("build") Build, @SerialName("read") Read, @SerialName("write") Write
}

/** "Which one fits?": the sound without its long letter, and the letters to choose [from]. [say]: "see", for its button */
@Serializable data class WriteSoundWhich(val sound: WriteSound, val say: String, val from: List<Int>)
/** A word letter by letter, and which one is the long letter */
@Serializable data class WriteSoundTap(val word: String, val letters: List<String>, val at: Int)

/**
 * [say]: "aa". [mark]: the little mark it stretches, and [long] the letter that does it. [letter]: the letter it is met on, said [short] and [stretched] ("ba", "baa"). [pairs]: letters
 * heard short, then long. [hear]: each round's right answer. [play]: its one game, with the sounds in [pop]. [write]: the word it ends with, and [pen] its letters' shapes in place.
 */
@Serializable
data class WriteSoundLesson(
    val order: Int, val unit: Int, val name: String, val say: String, val mark: Int, val long: Int, val letter: Int, val short: String, val stretched: String, val pages: List<WriteSoundPage>,
    val pairs: List<Int>, val hear: List<WriteSound>, val which: List<WriteSoundWhich> = emptyList(), val play: WritePlayKind, val look: String, val pop: List<WriteSound>, val tap: List<WriteSoundTap>,
    val build: String, val read: String, val write: String, val pen: List<WriteJoinedShape>
) {
    fun clip(line: String) = "$order-$line"
    /** A letter with this lesson's mark, short and long */
    fun short(letter: Int) = WriteSound(letter, mark)
    fun stretched(letter: Int) = WriteSound(letter, mark, long)

    /** What stands for it on the path and beside "Find every": ـَا */
    fun badge(book: WriteBook, line: Color, ink: Color): AnnotatedString = buildAnnotatedString {
        withStyle(SpanStyle(line)) { append("ـ" + book.mark(mark).mark) }
        withStyle(SpanStyle(ink)) { append(book.letter(long).letter) }
    }

    /** Every word it teaches: the one read, the one built, and those tapped */
    val words get() = (listOf(read, build) + tap.map { it.word }).distinct()

    /** Every line it says that isn't named after it, to be fetched ahead */
    fun otherClips(book: WriteBook): List<String> {
        val sounds = (pairs + letter).map { short(it) } + hear + which.map { it.sound } + pop + listOf(build, read).flatMap { book.word(it).sounds }
        return (sounds.map { it.clip(book) } + (tap.map { it.word } + build + read + write).map { book.word(it).clip } + pen.map { book.letter(it.letter).letterClip } + "29-read").distinct()
    }
}

/** The letter, its mark, and the long letter after it. A little line stands before Yaa: the font draws بي as one picture, and Yaa couldn't have its own colour. */
internal fun WriteSound.near(book: WriteBook) = book.letter(letter).letter + (if (bell == true) book.mark(mark).twice else if (mark != 32) book.mark(mark).mark else "") + (if (times == 2) SHADDA else "") + if (long == 28) "ـ" else ""
internal fun WriteSound.far(book: WriteBook) = if (bell == true && mark == 29) "ا" else long?.let { book.letter(it).letter }.orEmpty()
internal fun WriteSound.text(book: WriteBook) = shown?.joinToString("") { it[0] } ?: (near(book) + far(book))

/** A sound as it is written: a short one with its mark in the mark's colour, a long one with its long letter in blue */
@Composable
internal fun WriteSoundText(book: WriteBook, sound: WriteSound, size: Float, modifier: Modifier = Modifier, ink: Color = LessonTheme.ink, tint: Color = LessonTheme.primary) {
    if (sound.shown != null) { WriteArabic(writePieces(sound.shown, ink, tint), size, modifier); return }
    if (sound.doubled) { WriteDoubleText(book, sound, size, modifier, ink, tint); return }
    if (sound.long == null) { WriteMarked(book.letter(sound.letter).letter, if (sound.mark == 32) "" else book.mark(sound.mark).mark, size, book.mark(sound.mark).tint, modifier, ink); return }
    WriteArabic(buildAnnotatedString { withStyle(SpanStyle(ink)) { append(sound.near(book)) }; withStyle(SpanStyle(tint)) { append(sound.far(book)) } }, size, modifier)
}

/** A caterpillar crawling left, some rounds long: a short sound is a short one, a long sound a long one (the plan's `cat`) */
object WriteCat {
    const val SHORT = 1
    const val LONG = 5
    private val leg = Color(0xFF6E9A2E); private val edge = Color(0xFF7BA834); private val ball = Color(0xFFFFC93C); private val ink = Color(0xFF2E3350); private val pink = Color(0xFFF9B9C8)

    /** [at]: its head's middle, in pixels. [k]: how big. [gap]: from one round to the next. */
    fun draw(s: DrawScope, at: Offset, rounds: Int, k: Float, gap: Float = 23f) = s.withTransform({ translate(at.x, at.y); scale(k, k, Offset.Zero) }) {
        fun pen(w: Float) = Stroke(w, cap = StrokeCap.Round, join = StrokeJoin.Round)
        for (i in rounds downTo 1) {
            val c = Offset(10 + i * gap, 5 + (if (i % 2 == 1) -3f else 3f) * 0.8f)
            for (x in listOf(-5f, 6f)) drawLine(leg, c + Offset(x, 13f), c + Offset(x, 21f), 4.5f, StrokeCap.Round)
            drawCircle(if (i % 2 == 1) Color(0xFFB5DB57) else Color(0xFF9CCB3F), 16f, c); drawCircle(edge, 16f, c, style = Stroke(2.2f))
        }
        drawPath(Path().apply { moveTo(-7f, -18f); quadraticTo(-11f, -32f, -19f, -34f); moveTo(7f, -19f); quadraticTo(8f, -33f, 15f, -37f) }, edge, style = pen(3.5f))
        drawCircle(ball, 4.5f, Offset(-20f, -35f)); drawCircle(ball, 4.5f, Offset(16f, -38f))
        drawCircle(Color(0xFFC4E46C), 21f, Offset.Zero); drawCircle(edge, 21f, Offset.Zero, style = Stroke(2.2f))
        for (x in listOf(-10f, 6f)) { drawCircle(ink, 3.8f, Offset(x, -3f)); drawCircle(Color.White, 1.3f, Offset(x - 1.2f, -4.3f)) }
        drawPath(Path().apply { moveTo(-8f, 6f); quadraticTo(-2f, 12f, 4f, 6f) }, ink, style = pen(2.6f))
        drawCircle(pink, 3.5f, Offset(-15f, 4f)); drawCircle(pink, 3.5f, Offset(12f, 4f))
    }
}

/** A caterpillar [height] dp tall, standing still. How long it is says how long the sound is. */
@Composable
internal fun WriteCrawl(rounds: Int, height: Float, modifier: Modifier = Modifier) = Canvas(modifier.size(((60 + rounds * 23) * height / 74).dp, height.dp)) {
    val k = size.height / 74
    WriteCat.draw(this, Offset(28 * k, 44 * k), rounds, k)
}
