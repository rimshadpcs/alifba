package com.alifba.alifba.presenation.write

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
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
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChange
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import com.alifba.alifba.ui_components.widgets.LessonPrimaryButton
import com.alifba.alifba.ui_components.widgets.LessonTheme
import com.alifba.alifba.ui_components.widgets.buttons.SoundEffectManager
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.max
import kotlin.math.min

/*
 * The pages of "Letters join up" (lessons 33 to 39): slide a letter to its friends, see what changed, its places in a word, the group's
 * joined shapes, pick the letter, find it in real words, give it its dots, write it joined, build a word. The koi (WriteKoiStep) and
 * "Read them together" (WriteMarkReadStep) are shared. The plan: iosApp/write-letters/shapes/join.py. iOS: WriteJoinSteps.swift.
 */

private val slotLine = Color(0xFFCDB98F)

/** A word's picture, by its name in the data (all write_* pictures are kept: res/raw/keep.xml) */
@Composable
internal fun WordPicture(name: String, modifier: Modifier = Modifier) {
    val context = LocalContext.current; val id = remember(name) { context.resources.getIdentifier(name, "drawable", context.packageName) }
    if (id != 0) Image(painterResource(id), null, modifier, contentScale = ContentScale.Fit)
}

/** A small line and a bold one under a picture */
@Composable
internal fun JoinSays(small: String, big: String, k: Float) =
    Column(Modifier.fillMaxWidth().writeCard(RoundedCornerShape(22.dp)).padding(horizontal = (18 * k).dp, vertical = (12 * k).dp), verticalArrangement = Arrangement.spacedBy((3 * k).dp)) {
        Text(small, style = writeBold(17 * k, WriteTheme.soft)); Text(big, style = writeBold(20 * k))
    }

/** A white card with an edge. [on]: the one just tapped */
internal fun Modifier.joinCard(on: Boolean = false, right: Boolean = false) = writeCard(
    RoundedCornerShape(22.dp), if (right) Color(0xFFE5F7EB) else if (on) Color(0xFFF1F5FF) else Color.White, if (right) LessonTheme.correct else if (on) LessonTheme.primary else LessonTheme.line, 5.dp
)

internal fun Modifier.boardCard(face: Color = WriteTheme.paper, line: Color = WriteTheme.paperLine) = writeCard(RoundedCornerShape(LessonTheme.imageRadius), face, line, 6.dp)

/** The word pushed together, its letter in blue */
private fun WriteJoinPush.whole(book: WriteBook): AnnotatedString = buildAnnotatedString {
    withStyle(SpanStyle(WriteTheme.black)) { append(before) }
    withStyle(SpanStyle(LessonTheme.primary)) { append(book.letter(letter).letter) }
    withStyle(SpanStyle(WriteTheme.black)) { append(after) }
}

/** The letter slides up to the rest of the word and they click together */
@Composable
fun WriteJoinPushStep(book: WriteBook, lesson: WriteJoin, modifier: Modifier = Modifier, onDone: () -> Unit) {
    val k = LessonTheme.scale(); val calm = rememberCalm(); val scope = rememberCoroutineScope(); val density = LocalDensity.current.density
    val done by rememberUpdatedState(onDone)
    val p = lesson.push; val letter = book.letter(p.letter)
    // In dp from where the letter waits
    val drag = remember { Animatable(Offset.Zero, Offset.VectorConverter) }
    var held by remember { mutableStateOf(false) }
    var joined by remember { mutableStateOf(false) }
    val nudge by rememberInfiniteTransition(label = "nudge").animateFloat(0f, if (calm) 0f else 0.16f, infiniteRepeatable(tween(800, easing = FastOutSlowInEasing), RepeatMode.Reverse), label = "nudge")
    fun snap() { if (!joined) { joined = true; SoundEffectManager.tapHaptic(); WriteSounds.play(WriteSounds.Effect.Snap) } }
    LaunchedEffect(Unit) { WriteSounds.say(lesson.clip("push")) }
    LaunchedEffect(joined) { if (joined) { delay(1300); done() } }
    Column(modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy((18 * k).dp)) {
        WriteHeading("Push them together!")
        BoxWithConstraints(Modifier.weight(1f, fill = false).fillMaxWidth().heightIn(max = (340 * k).dp).boardCard()) {
            val w = maxWidth.value; val h = maxHeight.value
            // Arabic runs from the right: what comes before stands on the right
            val middle = p.before.isNotEmpty() && p.after.isNotEmpty(); val first = p.before.isEmpty(); val size = min((if (middle) 92 else 112) * k, w * 0.3f)
            val home = if (middle) Offset(w * 0.5f, h * 0.76f) else Offset(w * (if (first) 0.8f else 0.2f), h * 0.48f)
            val goal = if (middle) Offset(w * 0.5f, h * 0.36f) else Offset(w * (if (first) 0.56f else 0.44f), h * 0.48f)
            @Composable fun at(x: Float, y: Float, modifier: Modifier = Modifier, what: @Composable () -> Unit) =
                Box(Modifier.offset((x - 150 * k).dp, (y - 110 * k).dp).size((300 * k).dp, (220 * k).dp).then(modifier), contentAlignment = Alignment.Center) { what() }
            Box(
                Modifier.fillMaxSize().semantics { contentDescription = "${letter.name} and its friends"; onClick("Join them") { snap(); true } }.pointerInput(w, h) {
                    awaitEachGesture {
                        val down = awaitFirstDown(); down.consume()
                        if (joined || (down.position / density - home).getDistance() > 84 * k) return@awaitEachGesture
                        held = true; SoundEffectManager.tapHaptic()
                        var far = Offset.Zero
                        while (true) {
                            val change = awaitPointerEvent().changes.firstOrNull { it.id == down.id } ?: break
                            far += change.positionChange() / density; change.consume()
                            val to = far
                            scope.launch { drag.snapTo(to) }
                            // It clicks in as soon as it is close, like a magnet
                            if ((home + far - goal).getDistance() < 44 * k) { snap(); return@awaitEachGesture }
                            if (!change.pressed) break
                        }
                        scope.launch { drag.animateTo(Offset.Zero, spring(0.72f, 250f)); held = false }
                    }
                }
            ) {
                if (joined) {
                    val pop = remember { Animatable(0.85f) }
                    LaunchedEffect(Unit) { pop.animateTo(1f, spring(0.5f, 380f)) }
                    at(w / 2, h * 0.48f, Modifier.graphicsLayer { scaleX = pop.value; scaleY = pop.value }) { WriteArabic(p.whole(book), size) }
                    WriteBurst(Modifier.fillMaxSize(), 160 * k)
                } else {
                    if (p.after.isNotEmpty()) at(w * if (middle) 0.2f else 0.29f, goal.y) { WriteArabic(p.after, size, WriteTheme.black) }
                    if (p.before.isNotEmpty()) at(w * if (middle) 0.8f else 0.71f, goal.y) { WriteArabic(p.before, size, WriteTheme.black) }
                    Canvas(Modifier.fillMaxSize()) {
                        fun px(x: Float, y: Float) = Offset(x * density, y * density)
                        if (middle) drawRoundRect(slotLine, px(goal.x - 39 * k, goal.y - 43 * k), Size(78 * k * density, 86 * k * density), CornerRadius(24 * k * density), Stroke(2.5.dp.toPx(), pathEffect = PathEffect.dashPathEffect(floatArrayOf(8.dp.toPx(), 7.dp.toPx()))))
                        if (held) return@Canvas
                        // The way to push: under the letter, or beside it when it goes up
                        val t = 11 * k; val way = Path()
                        fun line(at: List<Offset>) = at.forEachIndexed { i, o -> px(o.x, o.y).let { if (i == 0) way.moveTo(it.x, it.y) else way.lineTo(it.x, it.y) } }
                        if (middle) { val s = Offset(home.x + 62 * k, home.y); val e = Offset(goal.x + 62 * k, goal.y + 66 * k); line(listOf(s, e)); line(listOf(e + Offset(-t, t), e, e + Offset(t, t))) }
                        else { val d = if (first) -1 else 1; val s = home + Offset(0f, 92 * k); val e = goal + Offset(d * 8 * k, 92 * k); line(listOf(s, e)); line(listOf(e + Offset(-d * t, -t), e, e + Offset(-d * t, t))) }
                        drawPath(way, LessonTheme.primary.copy(alpha = 0.7f), style = Stroke(5 * k * density, cap = StrokeCap.Round, join = StrokeJoin.Round))
                    }
                    at(home.x, home.y, Modifier.graphicsLayer {
                        val move = if (held) drag.value else (goal - home) * nudge
                        translationX = move.x * density; translationY = move.y * density; if (held) { scaleX = 1.08f; scaleY = 1.08f }
                    }) { WriteArabic(letter.letter, size, LessonTheme.primary) }
                }
            }
        }
        JoinSays(p.title, p.tip, k)
    }
}

/** The word they made, and what happened to the letter */
@Composable
fun WriteJoinMadeStep(book: WriteBook, lesson: WriteJoin, modifier: Modifier = Modifier, onDone: () -> Unit) {
    val k = LessonTheme.scale(); val p = lesson.push; val word = book.word(p.word); val come = remember { Animatable(0.6f) }
    LaunchedEffect(Unit) { WriteSounds.say(word.clip, lesson.clip("made")); come.animateTo(1f, spring(0.55f, 195f)) }
    Column(modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy((18 * k).dp)) {
        WriteHeading("They made a word!")
        Column(Modifier.fillMaxWidth().boardCard().padding(vertical = (18 * k).dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy((4 * k).dp)) {
            WordPicture(word.picture, Modifier.height((150 * k).dp).graphicsLayer { scaleX = come.value; scaleY = come.value })
            Box(Modifier.height((156 * k).dp), contentAlignment = Alignment.Center) { WriteArabic(p.whole(book), 100 * k) }
            WriteSoundButton("${word.say}, ${word.means.lowercase()}", word.clip)
        }
        JoinSays("Look what changed", p.made, k)
        Spacer(Modifier.weight(1f))
        WriteContinue(onClick = onDone)
    }
}

/** Start, middle and end, with a little square for where it stands */
@Composable
private fun Places(book: WriteBook, letter: Int, k: Float) {
    val glyph = book.letter(letter); var on by remember { mutableStateOf<String?>(null) }
    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy((12 * k).dp)) {
        Row(Modifier.height((70 * k).dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy((12 * k).dp)) {
            Text("On its own", style = writeBold(17 * k, WriteTheme.soft)); WriteArabic(glyph.letter, 48 * k, WriteTheme.black)
        }
        for ((form, name, place) in listOf(Triple("s", "Start", 2), Triple("m", "Middle", 1), Triple("e", "End", 0))) Row(
            Modifier.fillMaxWidth().height((110 * k).dp).joinCard(on == form).semantics { contentDescription = "${glyph.name}, $name" }.writeTap("Hear it") { on = form; SoundEffectManager.tapHaptic(); WriteSounds.say(glyph.letterClip) }.padding(horizontal = (18 * k).dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(Modifier.width((92 * k).dp), verticalArrangement = Arrangement.spacedBy((7 * k).dp)) {
                Text(name, style = writeBold(20 * k))
                Row(horizontalArrangement = Arrangement.spacedBy((5 * k).dp)) { for (i in 0..2) Box(Modifier.size((16 * k).dp).background(if (i == place) LessonTheme.primary else LessonTheme.line, RoundedCornerShape((5 * k).dp))) }
            }
            Box(Modifier.weight(1f), contentAlignment = Alignment.Center) { WriteArabic(WriteForm(letter, form).text(book, LessonTheme.primary), 60 * k) }
            Box(Modifier.size((38 * k).dp).background(LessonTheme.primary, RoundedCornerShape((13 * k).dp)), contentAlignment = Alignment.Center) { Icon(Icons.AutoMirrored.Filled.VolumeUp, null, Modifier.size((20 * k).dp), tint = Color.White) }
        }
    }
}

/** The letter in its places: three rows, four shapes, or a letter that lets go of the next */
@Composable
fun WriteJoinPlaceStep(book: WriteBook, lesson: WriteJoin, modifier: Modifier = Modifier, onDone: () -> Unit) {
    val k = LessonTheme.scale(); val p = lesson.place
    LaunchedEffect(Unit) { WriteSounds.say(lesson.clip("place")) }
    Column(modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy((16 * k).dp)) {
        WriteHeading(p.title)
        when (p.kind) {
            WriteJoinKind.Rows -> Places(book, p.letter, k)
            WriteJoinKind.Grid -> {
                val glyph = book.letter(p.letter); var on by remember { mutableStateOf<String?>(null) }
                for (pair in listOf(listOf("i" to "On its own", "s" to "Start"), listOf("m" to "Middle", "e" to "End"))) Row(horizontalArrangement = Arrangement.spacedBy((14 * k).dp)) {
                    for ((form, name) in pair) Column(
                        Modifier.weight(1f).joinCard(on == form).semantics { contentDescription = "${glyph.name}, $name" }.writeTap("Hear it") { on = form; SoundEffectManager.tapHaptic(); WriteSounds.say(glyph.letterClip) }.padding(bottom = (12 * k).dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(Modifier.height((124 * k).dp), contentAlignment = Alignment.Center) { WriteArabic(WriteForm(p.letter, form).text(book, if (form == "i") WriteTheme.black else LessonTheme.primary), 72 * k) }
                        Text(name, style = writeBold(16 * k, WriteTheme.soft))
                    }
                }
                JoinSays(p.say, p.tip, k)
            }
            WriteJoinKind.Free -> {
                val word = book.word(p.word ?: "shariba")
                Column(Modifier.fillMaxWidth().boardCard().padding(vertical = (14 * k).dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy((2 * k).dp)) {
                    WordPicture(word.picture, Modifier.height((110 * k).dp))
                    Box(Modifier.height((132 * k).dp), contentAlignment = Alignment.Center) { WriteArabic(word.text(word.sounds.indexOfFirst { it.letter == p.letter }, LessonTheme.primary), 84 * k) }
                    WriteSoundButton(word.say, word.clip)
                    Text(p.say, Modifier.padding(top = (6 * k).dp), style = writeBold(17 * k, WriteTheme.soft))
                }
                Column(Modifier.fillMaxWidth().boardCard(Color.White, LessonTheme.line).padding(bottom = (12 * k).dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(Modifier.height((104 * k).dp), contentAlignment = Alignment.Center) { WriteArabic(p.apart.orEmpty(), 68 * k, LessonTheme.primary) }
                    Text(p.tip, style = writeBold(17 * k, WriteTheme.soft))
                }
            }
        }
        Spacer(Modifier.weight(1f))
        WriteContinue(onClick = onDone)
    }
}

/** The group side by side: each joined shape and the letter it is */
@Composable
fun WriteJoinRowsStep(book: WriteBook, lesson: WriteJoin, modifier: Modifier = Modifier, onDone: () -> Unit) {
    val k = LessonTheme.scale(); val rows = lesson.rows; var on by remember { mutableIntStateOf(-1) }
    LaunchedEffect(Unit) { WriteSounds.say(rows.clip) }
    BoxWithConstraints(modifier.fillMaxSize()) {
        val height = min(92 * k, (maxHeight.value - 150 * k) / rows.list.size - 13 * k); val size = min(52 * k, height * 0.6f)
        Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy((13 * k).dp)) {
            WriteHeading(rows.title)
            if (rows.list.map { it.letter }.toSet().size == 1) Places(book, rows.list[0].letter, k) else rows.list.forEachIndexed { i, f ->
                val glyph = book.letter(f.letter)
                Row(
                    Modifier.fillMaxWidth().height(height.dp).joinCard(on == i).semantics { contentDescription = "${glyph.name}, ${f.label.orEmpty()}" }.writeTap("Hear it") { on = i; SoundEffectManager.tapHaptic(); WriteSounds.say(glyph.letterClip) }.padding(horizontal = (18 * k).dp),
                    verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy((10 * k).dp)
                ) {
                    Text(f.label.orEmpty(), Modifier.weight(1f), style = writeBold(18 * k, WriteTheme.soft))
                    Box(Modifier.width((92 * k).dp), contentAlignment = Alignment.Center) { WriteArabic(f.text(book, LessonTheme.primary), size) }
                    Text("=", style = writeBold(22 * k, Color(0xFFA3A9C6)))
                    Box(Modifier.width((66 * k).dp), contentAlignment = Alignment.Center) { WriteArabic(glyph.letter, size * 0.8f, WriteTheme.black) }
                }
            }
            Spacer(Modifier.weight(1f))
            WriteContinue(onClick = onDone)
        }
    }
}

/** A joined shape; the child picks the letter they know */
@Composable
fun WriteJoinWhichStep(book: WriteBook, rounds: List<WriteJoinWhich>, modifier: Modifier = Modifier, onDone: () -> Unit) {
    val k = LessonTheme.scale()
    var round by remember { mutableIntStateOf(0) }; var solved by remember { mutableStateOf(false) }
    val items = remember { rounds.map { it.from.shuffled() } }; val now = rounds[round]
    LaunchedEffect(Unit) { WriteSounds.say("join-which") }
    BoxWithConstraints(modifier.fillMaxSize()) {
        val height = min(140 * k, (maxHeight.value - 340 * k) / 2)
        Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy((14 * k).dp)) {
            WriteHeading("Which letter is it?")
            Rounds(round + if (solved) 1 else 0, rounds.size, k)
            Box(Modifier.fillMaxWidth().height((196 * k).dp).boardCard(), contentAlignment = Alignment.Center) { WriteArabic(now.show.text(book, LessonTheme.primary), 108 * k) }
            key(round) {
                WriteChoices(items[round], now.right, height, { if (round == rounds.lastIndex) onDone() else { solved = false; round++ } }, { solved = true; WriteSounds.say(book.letter(now.right).letterClip) }) { order, _ ->
                    WriteArabic(book.letter(order).letter, 60 * k, LessonTheme.ink)
                }
            }
        }
    }
}

/**
 * Where each letter of a word stands, from the right. [edge]: where the text layout puts the gap before a character. Only gaps inside
 * the word are asked for: Android lays the word out as left-to-right text, so it gives the word's start as its left end and its end as
 * its right one.
 */
internal fun wordRanges(parts: List<String>, width: Float, edge: (Int) -> Float): List<ClosedFloatingPointRange<Float>> {
    var at = 0; var right = width
    return parts.mapIndexed { i, part -> at += part.length; val left = if (i == parts.lastIndex) 0f else edge(at); (min(left, right)..max(left, right)).also { right = left } }
}

/** Whether what is written so far reaches for the next letter: a sound may end in a long letter, and Alif and Waaw let go */
private fun joinsOn(part: String) = WriteForm.joins(part.last { Character.getType(it) != Character.NON_SPACING_MARK.toInt() }.toString())

/** The letter under a finger, from where each letter stands; the one asked for has a little more room */
internal fun wordHit(ranges: List<ClosedFloatingPointRange<Float>>, x: Float, wanted: Int, room: Float): Int {
    if (x >= ranges[wanted].start - room && x <= ranges[wanted].endInclusive + room) return wanted
    return ranges.indices.minBy { i -> maxOf(ranges[i].start - x, x - ranges[i].endInclusive, 0f) }
}

/** One word to find something in. [word]: its parts are its letters. [line]: what she asks before the name */
class WriteFindRound(val word: WriteWord, val at: Int, val title: String, val label: String, val line: String, val clip: String)

@Composable
fun WriteJoinFindStep(book: WriteBook, rounds: List<WriteJoinFind>, modifier: Modifier = Modifier, onDone: () -> Unit) = WriteFindStep(remember {
    rounds.map { r -> val word = book.word(r.word); val l = book.letter(word.sounds[r.at].letter); WriteFindRound(word, r.at, "Tap ${l.name} in the word", l.name.lowercase(), "join-find", l.letterClip) }
}, modifier, onDone)

/** The same word taken letter by letter: its long letter is a letter too */
@Composable
fun WriteSoundTapStep(book: WriteBook, lesson: WriteSoundLesson, modifier: Modifier = Modifier, onDone: () -> Unit) = WriteFindStep(remember {
    lesson.tap.map { WriteFindRound(book.word(it.word).copy(parts = it.letters), it.at, "Tap the long sound", lesson.say, "long-tap", lesson.clip("name")) }
}, modifier, onDone)

/** The letter with the doubled mark */
@Composable
fun WriteDoubleTapStep(book: WriteBook, lesson: WriteDoubleLesson, tap: WriteDoubleTap, modifier: Modifier = Modifier, onDone: () -> Unit) = WriteFindStep(remember {
    tap.list.map { WriteFindRound(book.word(it.word).copy(parts = it.letters), it.at, tap.title, lesson.button.say, tap.line, lesson.button.clip) }
}, modifier, onDone)

/** Hamza, or a quiet Laam, in the words of unit 9 */
@Composable
fun WriteFirstTapStep(book: WriteBook, page: WriteFirstPage, modifier: Modifier = Modifier, onDone: () -> Unit) = WriteFindStep(remember {
    page.tap.map { WriteFindRound(book.word(it.word).copy(parts = it.letters), it.at, page.title, page.button?.say.orEmpty(), page.line, page.button?.clip.orEmpty()) }
}, modifier, onDone)

/** She names a letter, or a long sound, and the child taps it inside a real word, three words one after another */
@Composable
private fun WriteFindStep(rounds: List<WriteFindRound>, modifier: Modifier, onDone: () -> Unit) {
    val k = LessonTheme.scale(); val done by rememberUpdatedState(onDone)
    var round by remember { mutableIntStateOf(0) }; var found by remember { mutableIntStateOf(0) }
    var wrong by remember { mutableIntStateOf(-1) }; val tries = remember { mutableStateMapOf<Int, Int>() }
    fun tap(i: Int, at: Int) {
        if (round != i || found != i) return
        SoundEffectManager.tapHaptic()
        if (at == rounds[i].at) { wrong = -1; found = i + 1; SoundEffectManager.playCorrectSound(); WriteSounds.say(rounds[i].word.clip) }
        else { wrong = at; tries[i] = (tries[i] ?: 0) + 1; WriteSounds.play(WriteSounds.Effect.Miss); WriteSounds.say("again", rounds[i].clip) }
    }
    LaunchedEffect(round) { WriteSounds.say(rounds[round].line, rounds[round].clip) }
    LaunchedEffect(found) { if (found > 0) { delay(1900); if (found == rounds.size) done() else round = found } }
    LaunchedEffect(wrong, tries.values.sum()) { if (wrong >= 0) { delay(700); wrong = -1 } }
    val now = rounds[round]
    Column(modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy((14 * k).dp)) {
        WriteHeading(now.title)
        Rounds(found, rounds.size, k)
        WriteSoundButton(now.label, now.clip)
        rounds.forEachIndexed { i, r ->
            val word = r.word; val got = found > i; val mine = round == i
            val show by animateFloatAsState(if (mine || got) 1f else 0.45f, tween(200), label = "card")
            var layout by remember { mutableStateOf<TextLayoutResult?>(null) }
            Row(
                Modifier.fillMaxWidth().alpha(show).height((129 * k).dp).joinCard(mine && !got, got).semantics { contentDescription = "${word.say}, ${word.means}"; onClick { tap(i, r.at); true } }.padding(start = (16 * k).dp, end = (4 * k).dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                WordPicture(word.picture, Modifier.size((84 * k).dp))
                Spacer(Modifier.weight(1f))
                Box(
                    Modifier.fillMaxHeight().writeWiggle(tries[i] ?: 0).pointerInput(Unit) {
                        detectTapGestures { p ->
                            val l = layout ?: return@detectTapGestures
                            val ranges = wordRanges(word.parts, l.size.width.toFloat()) { l.getHorizontalPosition(it, true) }
                            tap(i, wordHit(ranges, p.x - 20 * k * density, r.at, 9 * k * density))
                        }
                    }.padding(horizontal = (20 * k).dp),
                    contentAlignment = Alignment.Center
                ) { WriteArabic(word.text(if (got) r.at else if (mine) wrong else -1, if (got) LessonTheme.correct else LessonTheme.wrong), 74 * k, onLayout = { layout = it }) }
            }
        }
    }
}

/** Where one, two or three dots sit round their middle, in letter units */
internal fun joinDots(n: Int, at: List<Float>): List<List<Float>> = when (n) {
    1 -> listOf(listOf(at[0], at[1], 27f))
    2 -> listOf(listOf(at[0] + 33, at[1], 27f), listOf(at[0] - 33, at[1], 27f))
    else -> listOf(listOf(at[0] + 33, at[1] + 20, 27f), listOf(at[0] - 33, at[1] + 20, 27f), listOf(at[0], at[1] - 30, 27f))
}
/** The shape with room for both places */
internal fun joinDotsBox(d: WriteJoinDots, shape: WriteJoinedShape) = shape.box.let { b -> listOf(min(b[0], d.above[0] - 90), d.above[1] - 70, max(b[2], d.above[0] + 90), d.below[1] + 62) }

/** A joined shape without its dots: drag the right ones to the right side */
@Composable
fun WriteJoinDotsStep(book: WriteBook, rounds: List<WriteJoinDots>, pieces: List<Int>, modifier: Modifier = Modifier, onDone: () -> Unit) {
    val k = LessonTheme.scale(); val scope = rememberCoroutineScope(); val density = LocalDensity.current.density; val done by rememberUpdatedState(onDone)
    var round by remember { mutableIntStateOf(0) }; var solved by remember { mutableStateOf(false) }
    var held by remember { mutableStateOf<Int?>(null) }; val drag = remember { Animatable(Offset.Zero, Offset.VectorConverter) }
    var missed by remember { mutableStateOf<String?>(null) }; val tries = remember { mutableStateMapOf<Int, Int>() }
    var board by remember { mutableStateOf<LayoutCoordinates?>(null) }
    val now = rounds[round]; val glyph = book.letter(now.letter)
    fun home() { scope.launch { drag.animateTo(Offset.Zero, spring(0.72f, 250f)); held = null } }
    fun fit(d: WriteJoinDots, size: Size) = WriteFit(joinDotsBox(d, book.shape(d.shape)), size, 12 * k * density, 1.05f * k * density)
    fun put(n: Int, place: String) {
        if (solved) return
        SoundEffectManager.tapHaptic(); val d = rounds[round]; val clip = book.letter(d.letter).letterClip
        if (place == d.answer && n == d.count) { solved = true; held = null; WriteSounds.play(WriteSounds.Effect.Snap); WriteSounds.say(clip) }
        else { home(); missed = place; tries[n] = (tries[n] ?: 0) + 1; WriteSounds.play(WriteSounds.Effect.Miss); WriteSounds.say("again", clip) }
    }
    LaunchedEffect(round) { if (round == 0) WriteSounds.say("join-give", glyph.letterClip) else WriteSounds.say(glyph.letterClip) }
    LaunchedEffect(missed) { if (missed != null) { delay(700); missed = null } }
    LaunchedEffect(solved) { if (solved) { delay(1400); if (round == rounds.lastIndex) done() else { drag.snapTo(Offset.Zero); round++; solved = false } } }
    Column(modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy((12 * k).dp)) {
        WriteHeading("Give it the right dots")
        Rounds(round + if (solved) 1 else 0, rounds.size, k)
        WriteSoundButton(glyph.name.lowercase(), glyph.letterClip)
        Box(Modifier.weight(1f, fill = false).fillMaxWidth().heightIn(max = (380 * k).dp).boardCard().onGloballyPositioned { board = it }) {
            val fade = remember(round) { Animatable(0f) }
            LaunchedEffect(round) { fade.animateTo(1f, tween(250)) }
            val shape = book.shape(now.shape); val lines = remember(now.shape) { shape.strokes.map { WriteLine(it) } }
            Canvas(Modifier.fillMaxSize().graphicsLayer { alpha = fade.value }) {
                val fit = fit(now, size); val wide = lines[0].width * fit.scale
                if (shape.place.before) fit.point(lines[0].points[0]).let { drawLine(WriteTheme.paperLine, it, Offset(size.width, it.y), wide) }
                if (shape.place.after(book)) fit.point(lines[0].points.last()).let { drawLine(WriteTheme.paperLine, it, Offset(0f, it.y), wide) }
                lines.forEach { writeStroke(it, it.length, fit, WriteTheme.black) }
                if (solved) joinDots(now.count, if (now.answer == "above") now.above else now.below).forEach { writeDot(it, fit, LessonTheme.primary) }
                else for ((id, at) in listOf("above" to now.above, "below" to now.below)) {
                    val slot = Size(150 * fit.scale, 92 * fit.scale); val p = fit.point(Offset(at[0], at[1])) - Offset(slot.width / 2, slot.height / 2); val corner = CornerRadius(34 * fit.scale)
                    drawRoundRect(if (held == null) Color.White.copy(alpha = 0.6f) else LessonTheme.primary.copy(alpha = 0.1f), p, slot, corner)
                    drawRoundRect(if (missed == id) LessonTheme.wrong else if (held == null) slotLine else LessonTheme.primary, p, slot, corner, Stroke(2.5.dp.toPx(), pathEffect = PathEffect.dashPathEffect(floatArrayOf(7.dp.toPx(), 6.dp.toPx()))))
                }
            }
            if (solved) WriteBurst(Modifier.matchParentSize(), 150 * k)
        }
        Row(Modifier.padding(top = (12 * k).dp, bottom = 16.dp).zIndex(3f), horizontalArrangement = Arrangement.spacedBy((14 * k).dp)) {
            for (n in pieces) key(n) {
                val mine = held == n; var tile by remember { mutableStateOf<LayoutCoordinates?>(null) }
                Box(
                    Modifier.zIndex(if (mine) 1f else 0f).size((100 * k).dp, (89 * k).dp).writeWiggle(tries[n] ?: 0).writeCard(RoundedCornerShape((22 * k).dp), edge = 5.dp).onGloballyPositioned { tile = it }
                        .semantics { contentDescription = if (n == 1) "One dot" else "$n dots"; onClick("Give the letter these dots") { put(n, rounds[round].answer); true } }
                        .pointerInput(Unit) {
                            awaitEachGesture {
                                val down = awaitFirstDown(); down.consume()
                                if (solved || held != null) return@awaitEachGesture
                                held = n; SoundEffectManager.tapHaptic()
                                var far = Offset.Zero
                                scope.launch { drag.snapTo(Offset.Zero) }
                                while (true) {
                                    val change = awaitPointerEvent().changes.firstOrNull { it.id == down.id } ?: break
                                    far += change.positionChange(); change.consume()
                                    val to = far
                                    scope.launch { drag.snapTo(to) }
                                    if (!change.pressed) break
                                }
                                val b = board; val t = tile
                                if (b == null || t == null || !b.isAttached || !t.isAttached) { home(); return@awaitEachGesture }
                                val at = b.localPositionOf(t, down.position + far); val d = rounds[round]; val f = fit(d, Size(b.size.width.toFloat(), b.size.height.toFloat()))
                                val near = listOf("above" to d.above, "below" to d.below).map { (id, p) -> id to (f.point(Offset(p[0], p[1])) - at).getDistance() }.minBy { it.second }
                                if (near.second < 84 * k * density) put(n, near.first) else home()
                            }
                        },
                    contentAlignment = Alignment.Center
                ) {
                    if (!(solved && now.count == n)) Canvas(Modifier.fillMaxSize().graphicsLayer { if (mine) { translationX = drag.value.x; translationY = drag.value.y; scaleX = 1.35f; scaleY = 1.35f } }) {
                        val s = 0.48f * k * density
                        for (d in joinDots(n, listOf(0f, if (n == 3) 5f else 0f))) drawCircle(LessonTheme.primary, d[2] * s, center + Offset(d[0] * s, d[1] * s))
                    }
                }
            }
        }
    }
}

internal val joinPlaces = mapOf("s" to "at the start", "m" to "in the middle", "e" to "at the end", "i" to "on its own")

/** The joined shapes traced one after another, with the line where the next letter joins */
@Composable
fun WriteJoinWriteStep(book: WriteBook, shapes: List<WriteJoinedShape>, modifier: Modifier = Modifier, onDone: () -> Unit) {
    val k = LessonTheme.scale(); var round by remember { mutableIntStateOf(0) }
    val now = shapes[round]; val letter = book.letter(now.letter)
    LaunchedEffect(Unit) { WriteSounds.say("join-write", book.letter(shapes[0].letter).letterClip) }
    Column(modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy((14 * k).dp)) {
        key(round) {
            WriteTraceStep(
                remember { now.traced(book) }, Modifier.weight(1f, fill = false), 1, true, "Write ${letter.name} ${joinPlaces[now.form].orEmpty()}",
                now.how + when (now.dots.size) { 0 -> ""; 1 -> ". Then the dot"; else -> ". Then the dots" }, now.place.before, now.place.after(book)
            ) {
                // She names the letter on the page now, not the one just written
                if (round == shapes.lastIndex) onDone() else { round++; WriteSounds.say(book.letter(shapes[round].letter).letterClip) }
            }
        }
        Row(Modifier.padding(bottom = 16.dp).clearAndSetSemantics { contentDescription = "${round + 1} of ${shapes.size}" }, horizontalArrangement = Arrangement.spacedBy((10 * k).dp)) {
            // Read from the right, like the word
            for (i in shapes.indices.reversed()) Box(Modifier.weight(1f).height((89 * k).dp).joinCard(i == round, i < round), contentAlignment = Alignment.Center) {
                WriteArabic(shapes[i].place.text(book, if (i < round) LessonTheme.correct else if (i == round) LessonTheme.primary else Color(0xFFA3A9C6), LessonTheme.line), 38 * k)
            }
        }
    }
}

/** She says a word; its letters are dragged or tapped in, in order, and join as they land */
@Composable
fun WriteJoinBuildStep(book: WriteBook, word: WriteWord, modifier: Modifier = Modifier, onDone: () -> Unit) {
    val k = LessonTheme.scale(); val scope = rememberCoroutineScope(); val density = LocalDensity.current.density; val done by rememberUpdatedState(onDone)
    val letters = remember { word.letters(book) }
    // Never already in order, read from the right
    val tiles = remember { val order = word.parts.indices.toList(); generateSequence { order.shuffled() }.first { t -> t.reversed().map { letters[it].order } != letters.map { it.order } } }
    // The tiles put in, in the word's order. A word can have a letter twice: either tile will do.
    var used by remember { mutableStateOf(emptySet<Int>()) }; val placed = used.size; val whole = placed == word.parts.size
    var held by remember { mutableStateOf<Int?>(null) }; val drag = remember { Animatable(Offset.Zero, Offset.VectorConverter) }
    val tries = remember { mutableStateMapOf<Int, Int>() }; var board by remember { mutableStateOf<LayoutCoordinates?>(null) }
    fun home() { scope.launch { drag.animateTo(Offset.Zero, spring(0.72f, 250f)); held = null } }
    fun choose(i: Int) {
        if (used.size == word.parts.size || i in used) return
        SoundEffectManager.tapHaptic()
        if (letters[i].order != letters[used.size].order) { home(); tries[i] = (tries[i] ?: 0) + 1; WriteSounds.play(WriteSounds.Effect.Miss); WriteSounds.say("again"); return }
        held = null; used = used + i; WriteSounds.play(WriteSounds.Effect.Snap)
        WriteSounds.say(if (used.size == word.parts.size) word.clip else if (word.isLong || word.isDouble) word.sounds[i].clip(book) else letters[i].letterClip)
    }
    LaunchedEffect(Unit) { WriteSounds.say("join-build", word.clip) }
    LaunchedEffect(whole) { if (whole) { delay(2200); done() } }
    Column(modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy((14 * k).dp)) {
        WriteHeading("Build the word", if (whole) word.means else "Start from the right")
        WriteSoundButton(word.say, word.clip)
        Box(Modifier.fillMaxWidth().boardCard().onGloballyPositioned { board = it }) {
            Column(Modifier.fillMaxWidth().padding(top = (14 * k).dp, bottom = (6 * k).dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy((6 * k).dp)) {
                val grow by animateFloatAsState(if (whole) 1.08f else 1f, spring(0.55f, 300f), label = "grow")
                WordPicture(word.picture, Modifier.height((150 * k).dp).graphicsLayer { scaleX = grow; scaleY = grow })
                Row(Modifier.height((150 * k).dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy((12 * k).dp)) {
                    if (!whole) Box(Modifier.size((84 * k).dp, (96 * k).dp).drawBehind {
                        val corner = CornerRadius(20 * k * density)
                        drawRoundRect(if (held == null) Color.White.copy(alpha = 0.6f) else LessonTheme.primary.copy(alpha = 0.1f), cornerRadius = corner)
                        drawRoundRect(if (held == null) slotLine else LessonTheme.primary, cornerRadius = corner, style = Stroke(2.5.dp.toPx(), pathEffect = PathEffect.dashPathEffect(floatArrayOf(8.dp.toPx(), 7.dp.toPx()))))
                    })
                    // What is built, its last letter already reaching for the next
                    if (placed > 0) WriteArabic(buildAnnotatedString {
                        withStyle(SpanStyle(LessonTheme.ink)) { append(word.parts.take(placed).joinToString("")) }
                        if (!whole && joinsOn(word.parts[placed - 1])) withStyle(SpanStyle(Color(0xFFC5CBDC))) { append("ـ") }
                    }, 92 * k)
                }
            }
            if (whole) WriteBurst(Modifier.matchParentSize(), 170 * k)
        }
        Row(Modifier.padding(top = (12 * k).dp).zIndex(3f), horizontalArrangement = Arrangement.spacedBy((12 * k).dp)) {
            for (i in tiles) key(i) {
                val mine = held == i; val gone = i in used; var tile by remember { mutableStateOf<LayoutCoordinates?>(null) }
                Box(
                    Modifier.weight(1f).zIndex(if (mine) 1f else 0f).height((105 * k).dp).writeWiggle(tries[i] ?: 0)
                        .then(if (gone) Modifier.padding(bottom = 5.dp).drawBehind { drawRoundRect(Color(0xFFDCE1EE), cornerRadius = CornerRadius(22 * k * density), style = Stroke(2.5.dp.toPx(), pathEffect = PathEffect.dashPathEffect(floatArrayOf(8.dp.toPx(), 7.dp.toPx())))) } else Modifier.writeCard(RoundedCornerShape((22 * k).dp), edge = 5.dp))
                        .onGloballyPositioned { tile = it }
                        .semantics { contentDescription = if (gone) "Used" else if (word.isDouble) word.parts[i] else if (word.isLong) word.sounds[i].text(book) else letters[i].name; onClick { if (!gone) choose(i); true } }
                        .pointerInput(Unit) {
                            awaitEachGesture {
                                val down = awaitFirstDown(); down.consume()
                                if (i in used || held != null) return@awaitEachGesture
                                held = i; SoundEffectManager.tapHaptic()
                                var far = Offset.Zero
                                scope.launch { drag.snapTo(Offset.Zero) }
                                while (true) {
                                    val change = awaitPointerEvent().changes.firstOrNull { it.id == down.id } ?: break
                                    far += change.positionChange(); change.consume()
                                    val to = far
                                    scope.launch { drag.snapTo(to) }
                                    if (!change.pressed) break
                                }
                                val b = board; val t = tile; val room = 12 * k * density
                                val at = if (b != null && t != null && b.isAttached && t.isAttached) b.localPositionOf(t, down.position + far) else null
                                val on = at != null && at.x in -room..b!!.size.width + room && at.y in -room..b.size.height + room
                                if (far.getDistance() < 12 * density || on) choose(i) else home()
                            }
                        },
                    contentAlignment = Alignment.Center
                ) {
                    val ink = if (mine) LessonTheme.primary else LessonTheme.ink; val moved = Modifier.graphicsLayer { if (mine) { translationX = drag.value.x; translationY = drag.value.y; scaleX = 1.2f; scaleY = 1.2f } }
                    // The tiles of a long word are its sounds
                    if (!gone) { if (word.isDouble) WriteArabic(word.parts[i], 46 * k, ink, moved) else if (word.isLong) WriteSoundText(book, word.sounds[i], 46 * k, moved, ink) else WriteArabic(letters[i].letter, 54 * k, ink, moved) }
                }
            }
        }
    }
}
