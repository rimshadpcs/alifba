package com.alifba.alifba.presenation.write

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle
import com.alifba.alifba.ui_components.widgets.LessonTheme
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/* Unit 6, "Letters join up": the data of lessons 33 to 39, one a group of letters (content/write/joins.py). iOS: WriteJoin.swift. */

/** A letter in one of its places: s at the start of a word, m in the middle, e at the end, i on its own */
@Serializable
data class WriteForm(val letter: Int, val form: String, val label: String? = null) {
    val before get() = form == "m" || form == "e"
    fun after(book: WriteBook) = (form == "s" || form == "m") && joins(book.letter(letter).letter)
    /** With the little lines where its neighbours join */
    fun text(book: WriteBook) = (if (before) "ـ" else "") + book.letter(letter).letter + (if (after(book)) "ـ" else "")
    fun text(book: WriteBook, ink: Color, line: Color = Color(0xFFC5CBDC)): AnnotatedString = buildAnnotatedString {
        if (before) withStyle(SpanStyle(line)) { append("ـ") }
        withStyle(SpanStyle(ink)) { append(book.letter(letter).letter) }
        if (after(book)) withStyle(SpanStyle(line)) { append("ـ") }
    }

    companion object {
        /** Six letters join the one before them and never the one after; so do Hamza on them, tied Taa and Alif maqsura. Hamza alone joins nothing. */
        fun joins(letter: String) = letter.first() !in "ادذرزوأإآؤءةى"
        /** The line after [before] when the next letter, [next], holds on to it */
        fun line(before: String, next: String) = if (next.first() != 'ء' && before.lastOrNull { it in 'ء'..'ي' }?.let { joins(it.toString()) } == true) "ـ" else ""
    }
}

/** A first word. [parts]: its letters with their marks; the last one shows no mark, as the voice stops there. [sounds]: each part said alone. */
@Serializable
data class WriteWord(val clip: String, val text: String, val parts: List<String>, val say: String, val means: String, val picture: String, val sounds: List<WriteSound>) {
    fun letters(book: WriteBook) = sounds.map { book.letter(it.letter) }
    /** Its parts are sounds, some of them long, not single letters (unit 7) */
    val isLong get() = sounds.any { it.long != null }
    /** It has a doubled letter or mark (unit 8), so every little mark on it shows */
    val isDouble get() = sounds.any { it.doubled || it.shown != null }
    /** The word with one of its letters in a colour */
    fun text(at: Int, colour: Color, ink: Color = LessonTheme.ink): AnnotatedString = buildAnnotatedString { parts.forEachIndexed { i, p -> withStyle(SpanStyle(if (i == at) colour else ink)) { append(p) } } }
}

/** How a joined letter is written */
@Serializable
data class WriteJoinedShape(val id: Int, val letter: Int, val form: String, val strokes: List<WriteStroke>, val dots: List<List<Float>>, val box: List<Float>, val how: String,
    /** Unit 9: tied Taa isn't one of the 28 letters, so it brings its own name, the clip that says it, and how it looks */
    val name: String? = null, val said: String? = null, val shown: String? = null
) {
    val place get() = WriteForm(letter, form)
    fun title(book: WriteBook) = name ?: book.letter(letter).name
    fun clip(book: WriteBook) = said ?: book.letter(letter).letterClip
    /** On its tile, with the little lines where its neighbours join */
    fun text(book: WriteBook, ink: Color, line: Color): AnnotatedString = if (shown == null) place.text(book, ink, line) else buildAnnotatedString { if (place.before) withStyle(SpanStyle(line)) { append("ـ") }; withStyle(SpanStyle(ink)) { append(shown) } }
    /** As a letter of its own, for the tracing page */
    fun traced(book: WriteBook) = book.letter(letter).let { l ->
        WriteLetter(id, 6, shown ?: l.letter, title(book), l.sound, false, "", 0f, listOf(box[2] - box[0], box[3] - box[1]), strokes, dots, box, lookalikes = emptyList(), otherPictures = emptyList())
    }
}

/** The pages a joining lesson is made of; each lesson lists its own, in order */
@Serializable
enum class WriteJoinPage {
    @SerialName("push") Push, @SerialName("made") Made, @SerialName("place") Place, @SerialName("rows") Rows, @SerialName("which") Which, @SerialName("find") Find, @SerialName("dots") Dots,
    @SerialName("write") Write, @SerialName("play") Play, @SerialName("build") Build, @SerialName("read") Read
}

/** The letter slides between what stands [before] and [after] it (in reading order; either can be empty) */
@Serializable data class WriteJoinPush(val before: String, val letter: Int, val after: String, val word: String, val title: String, val tip: String, val made: String)

@Serializable
enum class WriteJoinKind { @SerialName("rows") Rows, @SerialName("grid") Grid, @SerialName("free") Free }
/** Rows: start, middle and end one under another; Grid: all four shapes; Free: a letter that lets go of the next */
@Serializable data class WriteJoinPlace(val kind: WriteJoinKind, val letter: Int, val title: String, val say: String, val tip: String, val word: String? = null, val apart: String? = null)
@Serializable data class WriteJoinRows(val title: String, val clip: String, val list: List<WriteForm>)
@Serializable data class WriteJoinWhich(val show: WriteForm, val right: Int, val from: List<Int>)
@Serializable data class WriteJoinFind(val word: String, val at: Int)
/** A shape without its dots, and the two places they could go. [answer]: "above" or "below" */
@Serializable data class WriteJoinDots(val letter: Int, val form: String, val shape: String, val count: Int, val answer: String, val above: List<Float>, val below: List<Float>)

/**
 * [sign]: what stands for it on the path. [hero]: the letter it is mostly about. [pieces]: the dot pieces to choose from, by how many
 * dots each has. [play]: its one game, with the shapes in [pop]. [build] and [read]: its two words.
 */
@Serializable
data class WriteJoin(
    val order: Int, val unit: Int, val name: String, val sign: WriteForm, val letters: List<Int>, val hero: Int, val pages: List<WriteJoinPage>, val play: WritePlayKind, val look: String,
    val push: WriteJoinPush, val place: WriteJoinPlace, val rows: WriteJoinRows, val which: List<WriteJoinWhich>, val find: List<WriteJoinFind>, val dots: List<WriteJoinDots>, val pieces: List<Int>,
    val write: List<String>, val pop: List<WriteForm>, val build: String, val read: String
) {
    fun clip(line: String) = "$order-$line"
    /** Every line it says that isn't named after it, to be fetched ahead */
    fun otherClips(book: WriteBook): List<String> {
        val words = (find.map { it.word } + build + read + push.word + listOfNotNull(place.word)).map(book::word); val mine = book.letter(hero)
        val named = letters + which.flatMap { it.from } + pop.map { it.letter } + words.flatMap { w -> w.sounds.map { it.letter } }
        return named.distinct().map { book.letter(it).letterClip } + words.map { it.clip } + book.word(read).sounds.map { it.clip(book) } + mine.clip("name") + mine.clip(play.opens) + mine.clip(play.closes) + "29-read"
    }
}
