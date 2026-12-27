package com.alifba.alifba.presenation.write

import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.VectorConverter
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChange
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import com.alifba.alifba.ui_components.widgets.LessonTheme
import com.alifba.alifba.ui_components.widgets.buttons.SoundEffectManager
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.max
import kotlin.math.min

/*
 * The three questions only the little marks' review chest has: which face says it, give the letter the right mark, and which word
 * is it. Its koi, listening and writing are the lessons' own pages, with all four marks mixed. iOS: WriteMarkReview.swift.
 */

/** This one first, then the same letter with each of the other marks */
internal fun WriteSound.withEveryMark(book: WriteBook) = listOf(this) + book.marks.filter { it.order != mark }.map { WriteSound(letter, it.order) }

/** The child reads the letter without help and picks the mouth that says it. Only then does she say it. */
@Composable
fun WriteMarkFacesStep(book: WriteBook, rounds: List<WriteSound>, modifier: Modifier = Modifier, onDone: () -> Unit) {
    val k = LessonTheme.scale()
    var round by remember { mutableIntStateOf(0) }
    val items = remember { rounds.map { book.marks.map { m -> m.order }.shuffled() } }
    val now = rounds[round]; val sign = book.mark(now.mark)
    LaunchedEffect(Unit) { WriteSounds.say("review-faces") }
    BoxWithConstraints(modifier.fillMaxSize()) {
        // The card and the two rows of faces share what is left
        val left = maxHeight.value - 150 * k; val face = min(150 * k, left * 0.31f)
        Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy((14 * k).dp)) {
            WriteHeading("Which face says it?")
            Rounds(round, rounds.size, k)
            Box(Modifier.fillMaxWidth().height(min(190 * k, left * 0.36f).dp).writeCard(RoundedCornerShape(LessonTheme.imageRadius), WriteTheme.paper, WriteTheme.paperLine, 6.dp), contentAlignment = Alignment.Center) {
                val come = remember(round) { Animatable(0f) }
                LaunchedEffect(round) { come.animateTo(1f, tween(250)) }
                WriteMarked(book.letter(now.letter).letter, sign.mark, 110 * k, sign.tint, Modifier.graphicsLayer { alpha = come.value; scaleX = 0.8f + 0.2f * come.value; scaleY = scaleX })
            }
            key(round) {
                WriteChoices(items[round], now.mark, face, { if (round == rounds.lastIndex) onDone() else round++ }, { WriteSounds.say(now.clip(book)) }) { order, _ ->
                    val mark = book.mark(order)
                    Face(mark, face - 30 * k, Modifier.semantics { contentDescription = mark.lesson?.tip ?: mark.name })
                }
            }
        }
    }
}

/** The letter with room above and below, the same whichever mark is asked for, so the picture gives nothing away */
internal fun giveBox(letter: WriteLetter): List<Float> {
    val b = letter.box; val x = (b[0] + b[2]) / 2
    return listOf(min(b[0], x - 110), b[1] - 145, max(b[2], x + 110), b[3] + 118)
}

/**
 * She says a letter with a mark; the child gives the bare letter that mark. Fatha and Kasra are the same line, so each piece has
 * its little ring, which shows whether it goes above or below. Dragged onto the card or tapped, it goes to its own place.
 * [on]: each round's mark on its letter.
 */
@Composable
fun WriteMarkGiveStep(book: WriteBook, rounds: List<WriteSound>, on: List<WriteMarkOn>, modifier: Modifier = Modifier, onDone: () -> Unit) {
    val k = LessonTheme.scale(); val scope = rememberCoroutineScope(); val density = LocalDensity.current.density
    val done by rememberUpdatedState(onDone)
    var round by remember { mutableIntStateOf(0) }
    var solved by remember { mutableStateOf(false) }
    var held by remember { mutableStateOf<Int?>(null) }
    val drag = remember { Animatable(Offset.Zero, Offset.VectorConverter) }
    val tries = remember { mutableStateMapOf<Int, Int>() }
    var board by remember { mutableStateOf<LayoutCoordinates?>(null) }
    val now = rounds[round]; val letter = book.letter(now.letter); val sign = book.mark(now.mark)
    fun home() { scope.launch { drag.animateTo(Offset.Zero, spring(0.72f, 250f)); held = null } }
    fun choose(mark: Int) {
        if (solved) return
        SoundEffectManager.tapHaptic()
        val want = rounds[round]
        if (mark == want.mark) { solved = true; held = null; WriteSounds.play(WriteSounds.Effect.Snap); WriteSounds.say(want.clip(book)) }
        else { home(); tries[mark] = (tries[mark] ?: 0) + 1; WriteSounds.play(WriteSounds.Effect.Miss); WriteSounds.say("again", want.clip(book)) }
    }
    LaunchedEffect(round) { if (round == 0) WriteSounds.say("review-give", now.clip(book)) else WriteSounds.say(now.clip(book)) }
    LaunchedEffect(solved) {
        if (!solved) return@LaunchedEffect
        delay(1400)
        if (round == rounds.lastIndex) done() else { drag.snapTo(Offset.Zero); round++; solved = false }
    }
    Column(modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy((12 * k).dp)) {
        WriteHeading("Give it the right mark", size = 28f)
        Rounds(round + if (solved) 1 else 0, rounds.size, k)
        HearAgain(now.clip(book), 0.66f * k)
        Box(
            Modifier.weight(1f, fill = false).fillMaxWidth().heightIn(max = (376 * k).dp)
                .writeCard(RoundedCornerShape(LessonTheme.imageRadius), WriteTheme.paper, WriteTheme.paperLine, 6.dp).onGloballyPositioned { board = it }
        ) {
            val fade = remember(round) { Animatable(0f) }
            LaunchedEffect(round) { fade.animateTo(1f, tween(250)) }
            Canvas(Modifier.fillMaxSize().graphicsLayer { alpha = fade.value }) {
                val fit = WriteFit(giveBox(letter), size, 14 * k * density, 0.9f * k * density); val line = on[round].line
                ink(letter, fit)
                if (solved) drawPath(line.path(line.length, fit), sign.tint, style = Stroke(line.width * fit.scale, cap = StrokeCap.Round, join = StrokeJoin.Round))
                else for (y in listOf(letter.box[1] - 72, letter.box[3] + 66)) {
                    val slot = Size(104 * fit.scale, 78 * fit.scale); val at = fit.point(Offset((letter.box[0] + letter.box[2]) / 2, y)) - Offset(slot.width / 2, slot.height / 2); val round = CornerRadius(28 * fit.scale)
                    drawRoundRect(if (held == null) Color.White.copy(alpha = 0.5f) else LessonTheme.primary.copy(alpha = 0.1f), at, slot, round)
                    drawRoundRect(if (held == null) Color(0xFFCDB98F) else LessonTheme.primary, at, slot, round, Stroke(2.5.dp.toPx(), pathEffect = PathEffect.dashPathEffect(floatArrayOf(7.dp.toPx(), 6.dp.toPx()))))
                }
            }
            if (solved) WriteBurst(Modifier.matchParentSize(), 150 * k)
        }
        Row(Modifier.padding(top = (12 * k).dp, bottom = 16.dp).zIndex(3f), horizontalArrangement = Arrangement.spacedBy((10 * k).dp)) {
            for (m in book.marks) {
                val mine = held == m.order; var tile by remember { mutableStateOf<LayoutCoordinates?>(null) }
                Box(
                    Modifier.weight(1f).zIndex(if (mine) 1f else 0f).height((84 * k).dp).writeWiggle(tries[m.order] ?: 0).writeCard(RoundedCornerShape((22 * k).dp), edge = 5.dp).onGloballyPositioned { tile = it }
                        .semantics { contentDescription = m.name; onClick("Give the letter this mark") { choose(m.order); true } }
                        .pointerInput(Unit) {
                            awaitEachGesture {
                                val down = awaitFirstDown(); down.consume()
                                if (solved || held != null) return@awaitEachGesture
                                held = m.order; SoundEffectManager.tapHaptic()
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
                                if (far.getDistance() < 12 * density || on) choose(m.order) else home()
                            }
                        },
                    contentAlignment = Alignment.Center
                ) {
                    // Off its tile, only the mark is held, without its ring
                    val off = mine && drag.value != Offset.Zero
                    if (!(solved && now.mark == m.order)) WriteMarkRing(m, Modifier.size((72 * k).dp).graphicsLayer { if (mine) { translationX = drag.value.x; translationY = drag.value.y; scaleX = 1.35f; scaleY = 1.35f } }, ring = if (off) Color.Transparent else WriteTheme.dash)
                }
            }
        }
    }
}

/** The first word from each mark's lesson (only each round's mark is used). She says one; the right card shows its picture, and it stays, so by the end all have one. */
@Composable
fun WriteMarkWordsStep(book: WriteBook, rounds: List<WriteSound>, modifier: Modifier = Modifier, onDone: () -> Unit) {
    val k = LessonTheme.scale(); val context = LocalContext.current
    var round by remember { mutableIntStateOf(0) }
    val items = remember { rounds.map { it.mark }.shuffled() }
    var found by remember { mutableStateOf(emptySet<Int>()) }
    val now = book.mark(rounds[round].mark)
    LaunchedEffect(round) { if (round == 0) WriteSounds.say("review-words", now.clip("word")) else WriteSounds.say(now.clip("word")) }
    BoxWithConstraints(modifier.fillMaxSize()) {
        val height = min(176 * k, (maxHeight.value - 250 * k) / 2)
        Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy((14 * k).dp)) {
            WriteHeading("Which word is it?")
            Rounds(found.size, rounds.size, k)
            HearAgain(now.clip("word"), 0.85f * k)
            WriteChoices(items, now.order, height, { if (round == rounds.lastIndex) onDone() else round++ }, { found = found + now.order }) { order, _ ->
                book.mark(order).lesson?.word?.let { word ->
                    val has = order in found; val picture = remember(order) { context.resources.getIdentifier(word.picture, "drawable", context.packageName) }
                    Column(Modifier.animateContentSize(), horizontalAlignment = Alignment.CenterHorizontally) {
                        if (has && picture != 0) Image(painterResource(picture), null, Modifier.height((height * 0.42f).dp))
                        WriteArabic(word.text, (if (has) 40 else 50) * k, LessonTheme.ink)
                    }
                }
            }
        }
    }
}
