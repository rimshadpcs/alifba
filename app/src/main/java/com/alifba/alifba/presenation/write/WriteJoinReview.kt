package com.alifba.alifba.presenation.write

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutLinearInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import com.alifba.alifba.ui_components.widgets.LessonTheme
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.min

/*
 * The new questions of the "Letters join up" review chest, the end of unit 6: will these two join, write a whole word in one go, read a
 * word and find its picture. The other three are lesson pages (WriteJoinSteps, WriteKoiStep) with the groups mixed.
 * The plan: iosApp/write-letters/shapes/join_chest.py. iOS: WriteJoinReview.swift.
 */

/** Every line this question says, to be fetched ahead */
fun WriteQuestion.joinClips(book: WriteBook): List<String> {
    if (clips.isNotEmpty()) return clips
    val letters = which.map { it.right } + will.flatten() + swim.map { it.letter } + dots.map { it.letter } + pen.map { it.letter }
    val named = if (kind == "sound_match") read.flatten() else read.map { it[0] }
    // What the doubles' review says beside its sounds and words
    val lines = when (kind) {
        "double_hear" -> listOf("29-hear"); "double_fits" -> listOf("long-fits"); "double_catch" -> listOf("43-catch", "43-caught", "43-name"); "double_twins" -> listOf("double-twins"); "double_say" -> listOf("double-say")
        "double_out" -> listOf("double-egg", "double-chicks", "double-chest"); else -> emptyList()
    }
    return lines + (cards.map { it.sounds[it.right] } + twins.flatten()).map { it.clip(book) } + (gaps.map { it.word } + says.map { it.word }).map { book.word(it).clip } + says.flatMap { listOfNotNull(it.line, it.means) } + ends.map { it.line } +
        rounds.map { it.clip(book) } + (if (kind == "sound_hear") listOf("29-hear") else emptyList()) + letters.distinct().map { book.letter(it).letterClip } + (named + fits.map { it.word } + listOfNotNull(word)).map { book.word(it).clip } + hero?.let { h -> book.letter(h).let { listOf(it.clip("catch"), it.clip("caught")) } }.orEmpty()
}

/** Two letters side by side, in reading order. The one on the right decides: it holds on to the next, or it is one of the six that let go. */
@Composable
fun WriteJoinWillStep(book: WriteBook, rounds: List<List<Int>>, modifier: Modifier = Modifier, onDone: () -> Unit) {
    val k = LessonTheme.scale(); val scope = rememberCoroutineScope()
    var round by remember { mutableIntStateOf(0) }; var solved by remember { mutableStateOf(false) }; var clicked by remember { mutableStateOf(false) }
    // How far each letter stands from the middle, in dp
    val apart = remember { Animatable(84f) }
    val first = book.letter(rounds[round][0]); val second = book.letter(rounds[round][1]); val joins = WriteForm.joins(first.letter)
    LaunchedEffect(round) { if (round == 0) WriteSounds.say("join-will", first.letterClip, second.letterClip) else WriteSounds.say(first.letterClip, second.letterClip) }
    BoxWithConstraints(modifier.fillMaxSize()) {
        val card = min(210 * k, maxHeight.value * 0.31f)
        Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy((14 * k).dp)) {
            WriteHeading("Will they join?")
            Rounds(round + if (solved) 1 else 0, rounds.size, k)
            Box(Modifier.fillMaxWidth().height((card + 6).dp).boardCard(), contentAlignment = Alignment.Center) {
                val size = 116 * k; val lead = if (solved) LessonTheme.correct else WriteTheme.black
                if (clicked) {
                    val pop = remember { Animatable(0.85f) }
                    LaunchedEffect(Unit) { pop.animateTo(1f, spring(0.5f, 380f)) }
                    WriteArabic(buildAnnotatedString { withStyle(SpanStyle(lead)) { append(first.letter) }; withStyle(SpanStyle(WriteTheme.black)) { append(second.letter) } }, size, Modifier.graphicsLayer { scaleX = pop.value; scaleY = pop.value })
                } else {
                    WriteArabic(first.letter, size, lead, Modifier.graphicsLayer { translationX = apart.value * k * density })
                    WriteArabic(second.letter, size, WriteTheme.black, Modifier.graphicsLayer { translationX = -apart.value * k * density })
                }
                if (solved) WriteBurst(Modifier.matchParentSize(), 150 * k)
            }
            key(round) {
                WriteChoices(listOf(true, false), joins, 128 * k, {
                    scope.launch {
                        // A little longer than the other questions, to read what happened
                        delay(900)
                        if (round == rounds.lastIndex) onDone() else { clicked = false; solved = false; apart.snapTo(84f); round++ }
                    }
                }, {
                    solved = true; WriteSounds.say(if (joins) "join-yes" else "join-gap")
                    scope.launch {
                        apart.animateTo(if (joins) 34f else 40f, tween(220, easing = FastOutLinearInEasing))
                        WriteSounds.play(if (joins) WriteSounds.Effect.Snap else WriteSounds.Effect.Miss, mistake = false)
                        // They click into one shape, or meet and spring back to a gap
                        if (joins) clicked = true else apart.animateTo(56f, spring(0.5f, 320f))
                    }
                }) { join, right ->
                    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy((10 * k).dp)) {
                        JoinSign(join, if (right) LessonTheme.correct else LessonTheme.primary, Modifier.size((128 * k).dp, (44 * k).dp))
                        Text(if (join) "They join" else "A little gap", style = writeBold(19 * k))
                    }
                }
            }
            JoinSays(if (!solved) "Look at the one on the right" else if (joins) "${first.name} holds on" else "${first.name} lets go", if (!solved) "Does ${first.name} hold on?" else if (joins) "The next letter joins it" else "The next letter starts again", k)
        }
    }
}

/** Two blocks holding on to each other, or standing apart */
@Composable
private fun JoinSign(join: Boolean, colour: Color, modifier: Modifier = Modifier) = Canvas(modifier) {
    val s = size.height; val gap = s * if (join) 0.42f else 0.8f; val x = (size.width - 2 * s - gap) / 2; val mid = size.width / 2; val line = Color(0xFFC5CBDC)
    if (join) drawLine(line, Offset(mid - gap / 2 - 2.dp.toPx(), s / 2), Offset(mid + gap / 2 + 2.dp.toPx(), s / 2), s * 0.28f)
    else drawLine(line, Offset(mid, 0f), Offset(mid, s), 4.dp.toPx(), StrokeCap.Round, PathEffect.dashPathEffect(floatArrayOf(5.dp.toPx(), 8.dp.toPx())))
    for (left in listOf(x, x + s + gap)) drawRoundRect(colour, Offset(left, 0f), Size(s, s), CornerRadius(s * 0.3f))
}

/** A whole word traced letter by letter: each starts where the last one stopped, so it joins up as it is written. [last]: the doubled mark that is written once its letters are (unit 8).
 * Unit 9 writes two words, one after the other: its own [title], the two words over the page in place of the picture ([strip]), what is said first ([opening]) and what to do first ([first]).
 * [onInk]: each letter as the finger drew it, by its shape's id. */
@Composable
fun WriteJoinWholeStep(book: WriteBook, word: WriteWord, pen: List<WriteJoinedShape>, modifier: Modifier = Modifier, last: List<WriteDoubleLast> = emptyList(), title: String = "Write a whole word", strip: (@Composable () -> Unit)? = null, opening: List<String>? = null, first: Pair<String, String>? = null, onInk: ((Int, List<List<Offset>>) -> Unit)? = null, onDone: () -> Unit) {
    val k = LessonTheme.scale(); var round by remember { mutableIntStateOf(0) }
    val now = pen[round.coerceAtMost(pen.lastIndex)]; val letters = remember { pen.map { it.traced(book) } }; val signs = remember { last.map { it.pen.traced(book) } }; val mark = last.getOrNull(round - pen.size)
    LaunchedEffect(Unit) { WriteSounds.say(*(opening ?: listOf("join-whole", word.clip)).toTypedArray()) }
    Column(modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy((12 * k).dp)) {
        WriteHeading(title)
        if (strip != null) strip() else Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy((14 * k).dp)) {
            WordPicture(word.picture, Modifier.size((62 * k).dp)); WriteSoundButton(word.say, word.clip)
        }
        key(round) {
            WriteTraceStep((letters + signs)[round], Modifier.weight(1f, fill = false), 1, true, "", written = (letters + signs).take(round), ahead = letters.drop(round + 1), faint = mark?.faint.orEmpty(), mark = mark != null, onInk = onInk) {
                if (round >= pen.lastIndex + last.size) onDone() else { round++; WriteSounds.say(if (round < pen.size) pen[round].clip(book) else last[round - pen.size].line) }
            }
        }
        Row(Modifier.clearAndSetSemantics { contentDescription = mark?.small ?: "Letter ${round + 1} of ${pen.size}" }, horizontalArrangement = Arrangement.spacedBy(((if (last.isEmpty()) 10 else 8) * k).dp)) {
            for (i in last.indices.reversed()) (pen.size + i).let { at ->
                Box(Modifier.weight(1f).height((81 * k).dp).joinCard(round == at, round > at).padding((6 * k).dp)) { WriteSign(book, last[i].sign, if (round < at) Color(0xFFA3A9C6) else if (round == at) LessonTheme.primary else LessonTheme.correct, Modifier.fillMaxSize()) }
            }
            // Read from the right, like the word
            for (i in pen.indices.reversed()) Box(Modifier.weight(1f).height((81 * k).dp).joinCard(i == round, i < round), contentAlignment = Alignment.Center) {
                WriteArabic(pen[i].text(book, if (i < round) LessonTheme.correct else if (i == round) LessonTheme.primary else Color(0xFFA3A9C6), LessonTheme.line), (if (last.isEmpty()) 36 else 31) * k)
            }
        }
        Box(Modifier.padding(bottom = 12.dp)) {
            if (mark != null) JoinSays(mark.small, mark.big, k) else if (round == 0 && first != null) JoinSays(first.first, first.second, k) else JoinSays("${if (round == 0) "First" else "Now"} ${letters[round].name} ${joinPlaces[now.form].orEmpty()}", now.how, k)
        }
    }
}

/** The child reads a word with no help from her, and finds what it means. [rounds]: each round's words, the right one first. */
@Composable
fun WriteJoinPictureStep(book: WriteBook, rounds: List<List<String>>, modifier: Modifier = Modifier, onDone: () -> Unit) {
    val k = LessonTheme.scale(); val scope = rememberCoroutineScope()
    var round by remember { mutableIntStateOf(0) }; var solved by remember { mutableStateOf(false) }
    val items = remember { rounds.map { it.shuffled() } }; val word = book.word(rounds[round][0])
    LaunchedEffect(Unit) { WriteSounds.say("join-picture") }
    BoxWithConstraints(modifier.fillMaxSize()) {
        val height = min(150 * k, (maxHeight.value - 340 * k) / 2)
        Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy((14 * k).dp)) {
            WriteHeading("Read it. Which picture?")
            Rounds(round + if (solved) 1 else 0, rounds.size, k)
            Column(Modifier.fillMaxWidth().height((196 * k).dp).boardCard(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                val means by animateFloatAsState(if (solved) 1f else 0f, tween(200), label = "means")
                Box(Modifier.height((142 * k).dp), contentAlignment = Alignment.Center) { WriteArabic(word.text, 96 * k, LessonTheme.ink) }
                Text(word.means, Modifier.alpha(means).then(if (solved) Modifier else Modifier.clearAndSetSemantics {}), style = writeBold(20 * k, LessonTheme.correct))
            }
            key(round) {
                WriteChoices(items[round], rounds[round][0], height, { scope.launch { delay(400); if (round == rounds.lastIndex) onDone() else { solved = false; round++ } } }, { solved = true; WriteSounds.say(word.clip) }) { name, _ ->
                    WordPicture(book.word(name).picture, Modifier.height((height * 0.72f).dp).semantics { contentDescription = book.word(name).means })
                }
            }
        }
    }
}
