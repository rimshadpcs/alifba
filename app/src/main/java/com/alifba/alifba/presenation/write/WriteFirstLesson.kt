package com.alifba.alifba.presenation.write

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.dp
import com.alifba.alifba.ui_components.widgets.LessonTheme
import kotlinx.serialization.Serializable
import kotlin.math.max
import kotlin.math.min

/* Unit 9, "First words": the data of lessons 47 to 50 (content/write/firsts.py). A lesson is a list of pages, and each page has only what its kind needs. iOS: WriteFirstLesson.swift. */

/**
 * Something to look at and hear: a word in pieces, a picture, or both. [text]: [letters, colour], where "" is ink, b blue, g quiet, y gold, o orange, w white. [right]: in a game, one to find, or a
 * sun word. [sky]: the card it stands on, "day" or "night". [seat], [full] and [name]: the letter Hamza sits on (empty: none), the two together, and what to call it.
 */
@Serializable
data class WriteFirstItem(
    val text: List<List<String>>? = null, val picture: String? = null, val clip: String? = null, val say: String? = null, val note: String? = null, val right: Boolean? = null, val sky: String? = null,
    val seat: String? = null, val full: String? = null, val name: String? = null
) {
    val bare get() = text.orEmpty().joinToString("") { it[0] }
}

/** [clip]: said first. [cards] and [right]: what there is to choose from. [picture], [text]: shown to go by. [after]: said once it is chosen. [place]: where the cat goes: in, on or under. */
@Serializable
data class WriteFirstRound(
    val clip: String? = null, val right: Int = 0, val cards: List<WriteFirstItem> = emptyList(), val picture: String? = null, val text: List<List<String>>? = null, val after: String? = null,
    val place: String = "", val say: String? = null
)

/** A sentence of two words */
@Serializable
data class WriteSentence(val words: List<WriteFirstItem>, val clip: String, val say: String, val means: String, val meansClip: String, val picture: String) {
    /** Both words, with the space between them */
    val bare get() = words.joinToString(" ") { it.bare }
}

/** The sheet at a page's end: a title, what they did, and what she says */
@Serializable data class WriteFirstDone(val title: String, val text: String, val clip: String)
@Serializable data class WriteFirstWrite(val word: String, val pen: List<WriteJoinedShape>, val last: List<WriteDoubleLast> = emptyList())

/** [line]: what she says as it opens. [cells]: two side by side, the one on the right first. [piece]: to drag into a word, with what stands [before] and [after] it, in reading order. */
@Serializable
data class WriteFirstPage(
    val kind: String, val title: String = "", val line: String = "", val small: String = "", val big: String = "", val button: WriteDoubleButton? = null, val done: WriteFirstDone? = null,
    val shape: WriteJoinedShape? = null, val hero: WriteFirstItem? = null, val rows: List<WriteFirstItem> = emptyList(), val tall: Boolean = false,
    val cells: List<List<WriteFirstItem>> = emptyList(), val heads: List<String> = emptyList(), val game: String? = null, val pop: List<WriteFirstItem> = emptyList(), val seats: List<WriteFirstItem> = emptyList(),
    val tap: List<WriteSoundTap> = emptyList(), val word: String = "", val write: List<WriteFirstWrite> = emptyList(),
    val piece: String = "", val before: String = "", val after: String = "", val joined: List<List<String>> = emptyList(), val pictures: List<String> = emptyList(), val clip: String = "",
    val rounds: List<WriteFirstRound> = emptyList(), val across: Int = 2, val says: List<WriteSentence> = emptyList()
) {
    /** A game's own sky, up to the top of the screen */
    val sky: Long? get() = when (game ?: kind) { "feed" -> 0xFFCDE8F6; "home" -> 0xFFDDF0FB; "lantern" -> WritePlayKind.Lantern.sky; "train" -> 0xFFD7EEFA; else -> null }
}

@Serializable data class WriteFirstEnd(val title: String, val note: String, val gold: List<String>, val name: String, val art: List<String>, val words: List<String>)

/** [badge]: what stands for it on the path, and [corner] on its sticker's gold badge. [note]: beside it on the path. [clips]: every line it says, to be fetched ahead. */
@Serializable
data class WriteFirstLesson(
    val order: Int, val unit: Int, val name: String, val badge: List<List<String>>, val corner: String, val note: String, val pages: List<WriteFirstPage>, val end: WriteFirstEnd, val clips: List<String>
) {
    val sign get() = badge.joinToString("") { it[0] }
    /** A whole word on the path stands smaller than a letter */
    val badgeSize get() = if (sign.length > 4) 32f else 46f
}

/** Text in pieces, each in its own colour */
internal fun writePieces(text: List<List<String>>, ink: Color = LessonTheme.ink, tint: Color = LessonTheme.primary): AnnotatedString = buildAnnotatedString {
    for ((letters, colour) in text) withStyle(SpanStyle(when (colour) { "b" -> tint; "g" -> Color(0xFFB9C0D6); "y" -> WriteTheme.gold; "o" -> Color(0xFFE07B1A); "w" -> Color.White; else -> ink })) { append(letters) }
}

internal fun WriteFirstItem.word(ink: Color = LessonTheme.ink, tint: Color = LessonTheme.primary) = writePieces(text.orEmpty(), ink, tint)

/** A line of Arabic that shrinks when there is no room for it */
@Composable
internal fun WriteFirstLine(text: AnnotatedString, size: Float, modifier: Modifier = Modifier) = Layout({ WriteArabic(text, size) }, modifier) { inside, room ->
    val line = inside[0].measure(Constraints()); val wide = line.width.coerceIn(room.minWidth, room.maxWidth); val tall = line.height.coerceIn(room.minHeight, room.maxHeight)
    layout(wide, tall) {
        val s = min(1f, wide / max(1f, line.width.toFloat()))
        line.placeWithLayer((wide - line.width) / 2, (tall - line.height) / 2) { scaleX = s; scaleY = s }
    }
}

/** Two words to write: the one done in black, the one being written in blue, and a finger in the gap between them */
@Composable
internal fun WriteTwoWords(words: List<String>, at: Int) {
    val k = LessonTheme.scale(); val size = (if (words.sumOf { it.length } > 12) 38 else 46) * k
    @Composable fun word(i: Int) = WriteArabic(words[i], size, if (i < at) WriteTheme.black else if (i == at) LessonTheme.primary else Color(0xFFC9CFDF))
    Row(
        Modifier.fillMaxWidth().height((84 * k).dp).boardCard().clearAndSetSemantics { contentDescription = "Word ${at + 1} of ${words.size}" },
        horizontalArrangement = Arrangement.spacedBy((8 * k).dp, Alignment.CenterHorizontally), verticalAlignment = Alignment.CenterVertically
    ) {
        // Read from the right
        word(1)
        Box(Modifier.size((30 * k).dp, (54 * k).dp).drawBehind {
            val c = CornerRadius(11 * k * density); val on = at == 1
            drawRoundRect(LessonTheme.primary.copy(alpha = if (on) 0.12f else 0.04f), cornerRadius = c)
            drawRoundRect(LessonTheme.primary.copy(alpha = if (on) 1f else 0.4f), cornerRadius = c, style = Stroke(2.5.dp.toPx(), pathEffect = PathEffect.dashPathEffect(floatArrayOf(6.dp.toPx(), 5.dp.toPx()))))
        }, contentAlignment = Alignment.BottomCenter) {
            // A fingertip with its nail
            Box(Modifier.padding(bottom = (3 * k).dp).alpha(if (at == 1) 1f else 0.5f).size((16 * k).dp, (44 * k).dp).background(Color(0xFFF6C7A0), RoundedCornerShape((8 * k).dp)), contentAlignment = Alignment.TopCenter) {
                Box(Modifier.padding(top = (3 * k).dp).size((10 * k).dp, (13 * k).dp).background(Color(0xFFFCE6DA), RoundedCornerShape((5 * k).dp)))
            }
        }
        word(0)
    }
}

/** The night, its stars, and a moon as big as asked for: at 1 it is a third as tall as the scene. [down]: how far down it stands. */
@Composable
internal fun WriteMoonScene(modifier: Modifier = Modifier, moon: Float = 1f, down: Float = 0.5f) {
    val context = LocalContext.current; val art = remember { WriteArt.get(context) }
    Canvas(modifier) {
        drawRect(Color(0xFF28387A))
        val s = max(size.width / 280, size.height / 212); scale(s, s, Offset.Zero) { art.paint(this, WriteCel.art("stars"), 0f) }
        val r = size.height / 6 * moon / 34; withTransform({ translate(size.width / 2, size.height * down); scale(r, r, Offset.Zero) }) { art.paint(this, WriteCel.art("moon"), 0f) }
    }
}
