package com.alifba.alifba.presenation.write

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.VectorConverter
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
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
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import com.alifba.alifba.ui_components.widgets.LessonTheme
import com.alifba.alifba.ui_components.widgets.buttons.SoundEffectManager
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/*
 * The pages of "Doubles" (lessons 43 to 46): push twin chicks together and two letters become one with Shadda, hear once from twice, write Shadda, put Kasra under it, double a
 * mark and hear the bell ring, and one word with three endings. Finding, building, reading, writing and matching words are the earlier lessons' pages, and the games are shared.
 * The plan: iosApp/write-letters/shapes/doubles.py. iOS: WriteDoubleSteps.swift.
 */

/** Pushed this far, of 0 to 1, is far enough */
private const val ENOUGH = 0.86f
/** How near its place the mark must be let go, in dp */
private const val SNAP = 84f

/** Two chicks, two Baas: slide one to its twin. They hug, and the Baas turn into one with Shadda on top. */
@Composable
fun WriteTwinsStep(book: WriteBook, lesson: WriteDoubleLesson, modifier: Modifier = Modifier, onDone: () -> Unit) {
    val k = LessonTheme.scale(); val calm = rememberCalm(); val scope = rememberCoroutineScope(); val density = LocalDensity.current.density; val done by rememberUpdatedState(onDone)
    val sound = lesson.badge; val letter = book.letter(sound.letter)
    // How far the left chick has come, 0 to 1
    val push = remember { Animatable(0f) }
    var held by remember { mutableStateOf(false) }; var landed by remember { mutableStateOf(false) }; var joined by remember { mutableStateOf(false) }
    val nudge by rememberInfiniteTransition(label = "nudge").animateFloat(0f, if (calm) 0f else 0.05f, infiniteRepeatable(tween(800, easing = FastOutSlowInEasing), RepeatMode.Reverse), label = "nudge")
    fun land() {
        if (landed) return
        landed = true; held = false
        SoundEffectManager.tapHaptic(); WriteSounds.play(WriteSounds.Effect.Snap); WriteSounds.say(sound.clip(book))
        scope.launch { push.animateTo(1f, spring(0.6f, 430f)) }
    }
    LaunchedEffect(Unit) { WriteSounds.say(lesson.clip("twins")) }
    LaunchedEffect(landed) { if (landed) { delay(400); joined = true; SoundEffectManager.tapHaptic(); delay(2200); done() } }
    Column(modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy((18 * k).dp)) {
        WriteHeading("Push the twins together!")
        BoxWithConstraints(Modifier.weight(1f, fill = false).fillMaxWidth().heightIn(max = (370 * k).dp).boardCard()) {
            val w = maxWidth.value; val h = maxHeight.value
            val size = min(1.35f * k, w / 230); val twin = w - 62 * k; val home = 62 * k; val way = twin - 46 * size - home; val ground = h - 42 * k; val middle = ground - 37 * size
            fun at() = home + way * (push.value + if (held || landed) 0f else nudge)
            @Composable fun place(x: Float, y: Float, modifier: Modifier = Modifier, what: @Composable () -> Unit) =
                Box(Modifier.offset((x - 150 * k).dp, (y - 110 * k).dp).size((300 * k).dp, (220 * k).dp).then(modifier), contentAlignment = Alignment.Center) { what() }
            Box(
                Modifier.fillMaxSize().semantics { contentDescription = "Two chicks, each with a ${letter.name}"; onClick("Push them together") { land(); true } }.pointerInput(w, h) {
                    awaitEachGesture {
                        val down = awaitFirstDown(); down.consume()
                        // The chick or its letter
                        if (landed || abs(down.position.x / density - at()) > 70 * k) return@awaitEachGesture
                        held = true; SoundEffectManager.tapHaptic()
                        val from = push.value; var moved = 0f
                        while (true) {
                            val change = awaitPointerEvent().changes.firstOrNull { it.id == down.id } ?: break
                            moved += change.positionChange().x / density; change.consume()
                            val to = (from + moved / way).coerceIn(0f, 1f)
                            if (to >= ENOUGH) { land(); return@awaitEachGesture }
                            scope.launch { if (!landed) push.snapTo(to) }
                            if (!change.pressed) break
                        }
                        held = false
                        scope.launch { if (!landed) push.animateTo(0f, spring(0.7f, 160f)) }
                    }
                }
            ) {
                Canvas(Modifier.fillMaxSize()) {
                    fun px(x: Float, y: Float) = Offset(x * density, y * density)
                    drawLine(Color(0xFFE3D3AE), px(25 * k, ground), px(w - 25 * k, ground), 7 * k * density, StrokeCap.Round)
                    if (landed || push.value > 0.35f) return@Canvas
                    // Which way to push
                    val x = at() + 44 * size; val p = Path()
                    fun line(at: List<Offset>) = at.forEachIndexed { i, o -> if (i == 0) p.moveTo(o.x, o.y) else p.lineTo(o.x, o.y) }
                    line(listOf(px(x, middle), px(x + 30 * k, middle))); line(listOf(px(x + 20 * k, middle - 10 * k), px(x + 31 * k, middle), px(x + 20 * k, middle + 10 * k)))
                    drawPath(p, LessonTheme.primary, style = Stroke(5 * k * density, cap = StrokeCap.Round, join = StrokeJoin.Round))
                }
                if (joined) {
                    val pop = remember { Animatable(0.7f) }
                    LaunchedEffect(Unit) { pop.animateTo(1f, spring(0.6f, 320f)) }
                    place(w / 2, h * 0.3f, Modifier.graphicsLayer { scaleX = pop.value; scaleY = pop.value }) { WriteSoundText(book, sound, 124 * k, ink = WriteTheme.black) }
                    place(w / 2, h * 0.3f) { WriteBurst(Modifier.fillMaxSize(), 160 * k) }
                } else {
                    val still = book.mark(32); val moves = book.mark(sound.mark)
                    place(twin, h * 0.27f) { WriteMarked(letter.letter, still.mark, 92 * k, still.tint, ink = WriteTheme.black) }
                    place(home, h * 0.27f, Modifier.graphicsLayer { translationX = (at() - home) * density }) { WriteMarked(letter.letter, moves.mark, 92 * k, moves.tint, ink = WriteTheme.black) }
                }
                place(twin, middle - 2 * size) { WritePicture("chick", chickBox, 88 * size) }
                place(home, middle - 2 * size, Modifier.graphicsLayer { translationX = (at() - home) * density }) { WritePicture("chick_back", chickBox, 88 * size) }
            }
        }
        JoinSays("Two ${letter.name}s, side by side", "Slide one to its twin", k)
    }
}

/** The little blue square with a speaker on it */
@Composable
private fun SpeakerBox(k: Float) = Box(Modifier.size((38 * k).dp).background(LessonTheme.primary, RoundedCornerShape((13 * k).dp)), contentAlignment = Alignment.Center) {
    Icon(Icons.AutoMirrored.Filled.VolumeUp, null, Modifier.size((22 * k).dp), tint = Color.White)
}

/** The letter doubled, big, and once and twice under it to hear */
@Composable
fun WriteDoubleMadeStep(book: WriteBook, lesson: WriteDoubleLesson, made: WriteDoubleRows, modifier: Modifier = Modifier, onDone: () -> Unit) {
    val k = LessonTheme.scale(); val both = made.sounds; val reader = remember { WriteReader() }; val come = remember { Animatable(0.7f) }
    LaunchedEffect(Unit) { launch { come.animateTo(1f, spring(0.55f, 195f)) }; reader.read(book, lesson.clip("made"), both) }
    Column(modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy((14 * k).dp)) {
        WriteHeading(made.title)
        Column(Modifier.fillMaxWidth().boardCard().padding(bottom = (14 * k).dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Box(Modifier.height((176 * k).dp), contentAlignment = Alignment.Center) { WriteSoundText(book, both[1], 108 * k, Modifier.graphicsLayer { scaleX = come.value; scaleY = come.value }, WriteTheme.black) }
            WriteSoundButton(made.says[1], both[1].clip(book))
        }
        for (i in both.indices) Row(
            Modifier.fillMaxWidth().height((73 * k).dp).joinCard(reader.lit == i).writeTap("Hear ${made.says[i]}") { reader.tap(i, both[i].clip(book)) }.padding(horizontal = (18 * k).dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(made.says[i], Modifier.width((76 * k).dp), style = writeBold(21 * k))
            WriteDoubleArt(both[i], 50 * k, reader.lit == i)
            Spacer(Modifier.weight(1f)); SpeakerBox(k)
        }
        JoinSays(made.small, made.big, k)
        Spacer(Modifier.weight(1f))
        WriteContinue(ready = reader.finished, after = 300, onClick = onDone)
    }
}

/** Three letters, each plain and then doubled, side by side */
@Composable
fun WriteDoublePairsStep(book: WriteBook, lesson: WriteDoubleLesson, pairs: WriteDoublePairs, modifier: Modifier = Modifier, onDone: () -> Unit) {
    val k = LessonTheme.scale(); val all = remember { pairs.sounds.flatten() }; val reader = remember { WriteReader() }
    LaunchedEffect(Unit) { reader.read(book, lesson.clip("pairs"), all) }
    Column(modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy((18 * k).dp)) {
        WriteHeading(pairs.title)
        for (row in pairs.sounds.indices) Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy((14 * k).dp)) {
            // Read from the right: the plain one first
            for (i in listOf(row * 2 + 1, row * 2)) Column(
                Modifier.weight(1f).joinCard(reader.lit == i).writeTap("Hear it") { reader.tap(i, all[i].clip(book)) }.padding(bottom = (8 * k).dp),
                horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy((2 * k).dp)
            ) {
                Box(Modifier.height((84 * k).dp), contentAlignment = Alignment.Center) { WriteSoundText(book, all[i], 48 * k) }
                Row(horizontalArrangement = Arrangement.spacedBy((10 * k).dp), verticalAlignment = Alignment.CenterVertically) {
                    // What she says: the voice starts with a little "a" that isn't written on the card
                    pairs.says?.let { Text(it[row][i % 2], style = writeBold(18 * k, WriteTheme.soft)) }
                    WriteDoubleArt(all[i], 36 * k, reader.lit == i)
                }
            }
        }
        Spacer(Modifier.weight(1f))
        WriteContinue(ready = reader.finished, after = 300, onClick = onDone)
    }
}

/** She says one; the child picks the plain one or the doubled one */
@Composable
fun WriteDoubleHearStep(book: WriteBook, lesson: WriteDoubleLesson, hear: WriteDoubleHear, modifier: Modifier = Modifier, onDone: () -> Unit) {
    val k = LessonTheme.scale(); var round by remember { mutableIntStateOf(0) }; val now = hear.rounds[round]; val right = now[0]
    LaunchedEffect(round) { if (round == 0) WriteSounds.say(lesson.clip("hear"), right.clip(book)) else WriteSounds.say(right.clip(book)) }
    BoxWithConstraints(modifier.fillMaxSize()) {
        val h = maxHeight.value
        Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy((14 * k).dp)) {
            WriteHeading(hear.title)
            HearAgain(right.clip(book), k)
            Rounds(round, hear.rounds.size, k)
            key(round) {
                // The doubled one always stands on the left
                WriteChoices(now.sortedByDescending { it.doubled }, right, min(230 * k, h - 285 * k), { if (round == hear.rounds.lastIndex) onDone() else round++ }, { WriteSounds.say(right.clip(book)) }) { sound, solved ->
                    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy((6 * k).dp)) {
                        Box(Modifier.height((126 * k).dp), contentAlignment = Alignment.Center) { WriteSoundText(book, sound, 72 * k) }
                        WriteDoubleArt(sound, 46 * k, solved)
                    }
                }
            }
        }
    }
}

/** She says one, and the child picks it: the same letter doubled with each of the three marks */
@Composable
fun WriteDoubleThreeStep(book: WriteBook, rounds: List<WriteSound>, modifier: Modifier = Modifier, onDone: () -> Unit) {
    val k = LessonTheme.scale(); var round by remember { mutableIntStateOf(0) }; val right = rounds[round]
    LaunchedEffect(round) { if (round == 0) WriteSounds.say("29-hear", right.clip(book)) else WriteSounds.say(right.clip(book)) }
    BoxWithConstraints(modifier.fillMaxSize()) {
        val h = maxHeight.value
        Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy((14 * k).dp)) {
            WriteHeading("Which one do you hear?")
            HearAgain(right.clip(book), k)
            Rounds(round, rounds.size, k)
            key(round) {
                WriteChoices(remember { listOf(29, 30, 31).map { right.with(it) } }, right, min(170 * k, h - 285 * k), { if (round == rounds.lastIndex) onDone() else round++ }, { WriteSounds.say(right.clip(book)) }, across = 3) { sound, _ -> WriteSoundText(book, sound, 50 * k) }
            }
        }
    }
}

/** Only Shadda, on letters already there */
@Composable
fun WriteShaddaStep(book: WriteBook, lesson: WriteDoubleLesson, modifier: Modifier = Modifier, onDone: () -> Unit) {
    val k = LessonTheme.scale(); var round by remember { mutableIntStateOf(0) }; val shapes = lesson.shadda; val now = shapes[round]; val signs = remember { shapes.map { it.traced(book) } }
    LaunchedEffect(Unit) { WriteSounds.say(lesson.clip("write")) }
    Column(modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy((14 * k).dp)) {
        WriteHeading("Write ${lesson.name}")
        Rounds(round, shapes.size, k)
        key(round) {
            WriteTraceStep(signs[round], Modifier.weight(1f, fill = false), 1, true, "", written = listOf(book.letter(now.letter)), mark = true) {
                if (round == shapes.lastIndex) onDone() else { round++; WriteSounds.say(lesson.button.clip) }
            }
        }
        Box(Modifier.padding(bottom = 12.dp)) { JoinSays("Like a tiny w", now.how, k) }
    }
}

/** The same letter with each of the three marks, doubled: she says each as it lights up */
@Composable
fun WriteDoubleRowsStep(book: WriteBook, lesson: WriteDoubleLesson, rows: WriteDoubleRows, modifier: Modifier = Modifier, onDone: () -> Unit) {
    val k = LessonTheme.scale(); val reader = remember { WriteReader() }
    LaunchedEffect(Unit) { reader.read(book, lesson.clip("rows"), rows.sounds) }
    Column(modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy((16 * k).dp)) {
        WriteHeading(rows.title)
        rows.sounds.forEachIndexed { i, s ->
            Row(
                Modifier.fillMaxWidth().height((113 * k).dp).joinCard(reader.lit == i).writeTap("Hear ${rows.says[i]}") { reader.tap(i, s.clip(book)) }.padding(horizontal = (18 * k).dp),
                verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy((18 * k).dp)
            ) {
                Box(Modifier.width((84 * k).dp), contentAlignment = Alignment.Center) { WriteSoundText(book, s, 58 * k) }
                Text(rows.says[i], style = writeBold(24 * k))
                Spacer(Modifier.weight(1f)); SpeakerBox(k)
            }
        }
        JoinSays(rows.small, rows.big, k)
        Spacer(Modifier.weight(1f))
        WriteContinue(ready = reader.finished, after = 300, onClick = onDone)
    }
}

/** Drag a mark to its place: Kasra in under Shadda, or a mark's twin beside it, which makes the bell ring. [line]: what she says first. */
@Composable
fun WriteDoublePutStep(book: WriteBook, title: String, rounds: List<WriteDoublePut>, small: String, big: String, line: String, modifier: Modifier = Modifier, onDone: () -> Unit) {
    val k = LessonTheme.scale(); val scope = rememberCoroutineScope(); val density = LocalDensity.current.density; val pulse = rememberPulse(); val done by rememberUpdatedState(onDone)
    var round by remember { mutableIntStateOf(0) }; var solved by remember { mutableStateOf(false) }; var held by remember { mutableStateOf(false) }; var missed by remember { mutableStateOf(false) }
    var board by remember { mutableStateOf<LayoutCoordinates?>(null) }; var home by remember { mutableStateOf<LayoutCoordinates?>(null) }
    val drag = remember { Animatable(Offset.Zero, Offset.VectorConverter) }
    val now = rounds[round]; val rings = now.sound.bell == true
    fun fit(p: WriteDoublePut, size: Size) = WriteFit(p.box, size, 20 * k * density, 0.95f * k * density)
    fun solve() {
        if (solved) return
        solved = true; held = false; missed = false
        SoundEffectManager.tapHaptic(); WriteSounds.play(if (rings) WriteSounds.Effect.Bell else WriteSounds.Effect.Snap); WriteSounds.say(rounds[round].sound.clip(book))
    }
    fun drop(moved: Offset) {
        val b = board; val t = home
        if (b != null && t != null && b.isAttached && t.isAttached) {
            val here = rounds[round]; val size = Size(b.size.width.toFloat(), b.size.height.toFloat()); val goal = fit(here, size).point(Offset(here.slot[0] + here.slot[2] / 2, here.slot[1] + here.slot[3] / 2))
            val at = b.localPositionOf(t, Offset(t.size.width / 2f, t.size.height / 2f)) + moved
            if ((goal - at).getDistance() < SNAP * k * density) { solve(); return }
            // Let go somewhere else on the letter: the place blinks, and the mark goes home
            if (at.x in 0f..size.width && at.y in 0f..size.height) { missed = true; WriteSounds.play(WriteSounds.Effect.Miss) }
        }
        held = false
        scope.launch { drag.animateTo(Offset.Zero, spring(0.72f, 250f)) }
    }
    LaunchedEffect(Unit) { WriteSounds.say(line) }
    LaunchedEffect(missed) { if (missed) { delay(700); missed = false } }
    LaunchedEffect(solved) { if (solved) { delay(2200); if (round == rounds.lastIndex) done() else { drag.snapTo(Offset.Zero); round++; solved = false } } }
    Column(modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy((14 * k).dp)) {
        WriteHeading(title)
        if (rounds.size > 1) Rounds(round + if (solved) 1 else 0, rounds.size, k)
        // Two to double: the one done stays above, its bell rung
        for (i in (if (rings) 0 else round)..round) key(i) {
            val p = rounds[i]; val tint = book.mark(p.mark).tint; val on = i == round; val over = i < round || solved; val letter = book.letter(p.letter)
            Row(Modifier.weight(1f, fill = false).fillMaxWidth().heightIn(max = ((if (rings && rounds.size > 1) 184 else 346) * k).dp).boardCard(), verticalAlignment = Alignment.CenterVertically) {
                if (rings) Column(Modifier.width((142 * k).dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy((2 * k).dp)) {
                    WriteBell(over, (if (rounds.size > 1) 78 else 92) * k, Modifier.alpha(if (over) 1f else 0.45f))
                    Text("${p.say.orEmpty()}!", Modifier.alpha(if (over) 1f else 0f), style = writeBold(26 * k, tint))
                    if (rounds.size == 1) Text("n n n", Modifier.alpha(if (over) 1f else 0f), style = writeBold(24 * k, Color(0xFFF2862E)))
                }
                Box(Modifier.weight(1f).fillMaxHeight().onGloballyPositioned { if (on) board = it }) {
                    Canvas(Modifier.fillMaxSize()) {
                        val f = fit(p, size)
                        fun stroke(s: WriteDoubleInk, colour: Color) = drawPath(s.line.path(s.line.length, f), colour, style = Stroke(s.width * f.scale, cap = StrokeCap.Round, join = StrokeJoin.Round))
                        ink(letter, f)
                        for (s in p.there) stroke(s, s.colour?.let { Color(0xFF000000 or it.toLong(16)) } ?: tint)
                        if (over) { stroke(p.second, tint); return@Canvas }
                        val grow = if (held) 4 * pulse * density else 0f; val a = f.point(Offset(p.slot[0], p.slot[1])) - Offset(grow, grow); val slot = Size(p.slot[2] * f.scale + 2 * grow, p.slot[3] * f.scale + 2 * grow); val c = CornerRadius(min(slot.width, slot.height) * 0.38f)
                        drawRoundRect(if (missed) LessonTheme.wrong.copy(alpha = 0.2f) else tint.copy(alpha = if (held) 0.16f else 0.06f), a, slot, c)
                        drawRoundRect(if (missed) LessonTheme.wrong else if (held) tint else Color(0xFFCDB98F), a, slot, c, Stroke(3.dp.toPx(), pathEffect = PathEffect.dashPathEffect(floatArrayOf(8.dp.toPx(), 6.dp.toPx()))))
                    }
                    if (over && on) WriteBurst(Modifier.matchParentSize(), 150 * k)
                }
            }
        }
        Box(
            Modifier.padding(top = (6 * k).dp).zIndex(3f).size((116 * k).dp, (87 * k).dp).onGloballyPositioned { home = it }.drawBehind {
                drawRoundRect(Color(0xFFDCE1EE), size = Size(size.width, size.height - 5 * density), cornerRadius = CornerRadius(24 * k * density), style = Stroke(2.5.dp.toPx(), pathEffect = PathEffect.dashPathEffect(floatArrayOf(8.dp.toPx(), 6.dp.toPx()))))
            }
        ) {
            if (!solved) Box(
                Modifier.fillMaxSize()
                    .semantics { contentDescription = book.mark(now.mark).name; onClick("Put it in its place") { solve(); true } }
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
                    .graphicsLayer { translationX = drag.value.x; translationY = drag.value.y; val g = if (held) 1.06f else 1 + 0.04f * pulse; scaleX = g; scaleY = g }
                    .writeCard(RoundedCornerShape((24 * k).dp), edge = 5.dp).padding((12 * k).dp)
            ) { WriteSign(book, now.sign, book.mark(now.mark).tint, Modifier.fillMaxSize()) }
        }
        if (rounds.size == 1 || !rings) JoinSays(small, big, k)
    }
}

/** One word with each of its three endings: it means the same, only the end changes */
@Composable
fun WriteEndingsStep(book: WriteBook, lesson: WriteDoubleLesson, modifier: Modifier = Modifier, onDone: () -> Unit) {
    val k = LessonTheme.scale(); val words = remember { lesson.endings.map(book::word) }; val reader = remember { WriteReader() }
    LaunchedEffect(Unit) { reader.read(lesson.clip("ends"), words.map { it.clip }, 1200) }
    Column(modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy((14 * k).dp)) {
        WriteHeading("Three endings")
        WordPicture(words[0].picture, Modifier.weight(1f, fill = false).heightIn(max = (130 * k).dp))
        words.forEachIndexed { i, w ->
            Row(
                Modifier.fillMaxWidth().height((105 * k).dp).joinCard(reader.lit == i).writeTap("Hear ${w.say}") { reader.tap(i, w.clip) }.padding(horizontal = (18 * k).dp),
                verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy((14 * k).dp)
            ) {
                SpeakerBox(k); Text(w.say, style = writeBold(21 * k))
                Spacer(Modifier.weight(1f)); WriteArabic(w.coloured(book), 52 * k)
            }
        }
        Spacer(Modifier.weight(1f))
        WriteContinue(ready = reader.finished, after = 300, onClick = onDone)
    }
}
