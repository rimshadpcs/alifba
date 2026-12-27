package com.alifba.alifba.presenation.write

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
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
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.PathMeasure
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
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
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import com.alifba.alifba.R
import com.alifba.alifba.ui_components.widgets.LessonCircleButton
import com.alifba.alifba.ui_components.widgets.LessonTheme
import com.alifba.alifba.ui_components.widgets.buttons.SoundEffectManager
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.ceil
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.min

/*
 * The "Long sounds" review chest, the end of unit 7: a caterpillar for a progress bar, one letter with all three long sounds, a word with its long letter missing, leaves to feed
 * to the short or the long caterpillar, words to join to their pictures, and the caterpillar that comes out as a butterfly (WriteFeedPlay and WriteOutPlay are in WritePlay.kt).
 * The lantern and the whole word are shared. The plan: iosApp/write-letters/shapes/long_chest.py. iOS: WriteSoundReview.swift.
 */

/** The lesson's top bar for this chest: the caterpillar walks along a twig and is two rounds longer after each question */
@Composable
fun WriteCatHeader(done: Int, dark: Boolean, showBack: Boolean, onBack: () -> Unit, onClose: () -> Unit) {
    val k = LessonTheme.scale(); val rounds by animateFloatAsState(1f + done * 2, spring(0.7f, 80f), label = "cat"); val twig = if (dark) Color.White.copy(alpha = 0.25f) else LessonTheme.line
    Row(Modifier.fillMaxWidth().padding(start = 20.dp, end = 20.dp, top = 12.dp, bottom = 8.dp), verticalAlignment = Alignment.CenterVertically) {
        LessonCircleButton(iconRes = R.drawable.backarrow, contentDescription = "Previous Segment", hidden = !showBack, onClick = onBack)
        Canvas(Modifier.weight(1f).padding(horizontal = 12.dp).height((44 * k).dp).semantics { contentDescription = "$done questions done" }) {
            // The plan's own numbers: a bar 196 wide. Its tail stays, its head goes on to the right.
            val s = min(size.width / 196, size.height / 38); val y = size.height - 5 * s; val u = 0.4f * s; val n = max(1, ceil(rounds).toInt())
            drawLine(twig, Offset(3 * s, y), Offset(size.width - 3 * s, y), 6 * s, StrokeCap.Round)
            withTransform({ translate(22 * s + rounds * 23 * u, y - 12 * s); scale(-1f, 1f, Offset.Zero) }) { WriteCat.draw(this, Offset.Zero, n, u, max(12f, 23 * rounds / n)) }
        }
        LessonCircleButton(iconRes = R.drawable.close, contentDescription = "Cancel Session", onClick = onClose)
    }
}

/** She says one, and the child picks it: the same letter with each of the three long letters */
@Composable
fun WriteSoundThreeStep(book: WriteBook, rounds: List<WriteSound>, modifier: Modifier = Modifier, onDone: () -> Unit) {
    val k = LessonTheme.scale(); var round by remember { mutableIntStateOf(0) }; val right = rounds[round]
    LaunchedEffect(round) { if (round == 0) WriteSounds.say("29-hear", right.clip(book)) else WriteSounds.say(right.clip(book)) }
    BoxWithConstraints(modifier.fillMaxSize()) {
        val card = min(128 * k, (maxHeight.value - 290 * k) / 3)
        Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy((14 * k).dp)) {
            WriteHeading("Which one do you hear?")
            Rounds(round, rounds.size, k)
            HearAgain(right.clip(book), k)
            key(round) {
                WriteChoices(remember { book.sounds.map { it.stretched(right.letter) } }, right, card, { if (round == rounds.lastIndex) onDone() else round++ }, { WriteSounds.say(right.clip(book)) }, across = 1) { sound, _ -> WriteSoundText(book, sound, 62 * k) }
            }
        }
    }
}

/** She says a word whose long or doubled letter is missing: drag or tap it in */
@Composable
fun WriteSoundFitsStep(book: WriteBook, rounds: List<WriteGap>, modifier: Modifier = Modifier, onDone: () -> Unit) {
    val k = LessonTheme.scale(); val scope = rememberCoroutineScope(); val density = LocalDensity.current.density; val done by rememberUpdatedState(onDone)
    var round by remember { mutableIntStateOf(0) }; var solved by remember { mutableStateOf(false) }
    var held by remember { mutableStateOf<Int?>(null) }; val drag = remember { Animatable(Offset.Zero, Offset.VectorConverter) }
    val tries = remember { mutableStateMapOf<Int, Int>() }; var board by remember { mutableStateOf<LayoutCoordinates?>(null) }
    val now = rounds[round]; val word = book.word(now.word); val missing = now.letters[now.at]
    fun home() { scope.launch { drag.animateTo(Offset.Zero, spring(0.72f, 250f)); held = null } }
    fun choose(order: Int) {
        if (solved) return
        // Read afresh: a tile's gesture keeps the round it was made in
        val asked = rounds[round]; val clip = book.word(asked.word).clip
        SoundEffectManager.tapHaptic()
        if (order == asked.right) { solved = true; held = null; WriteSounds.play(WriteSounds.Effect.Snap); WriteSounds.say(clip) }
        else { home(); tries[order] = (tries[order] ?: 0) + 1; WriteSounds.play(WriteSounds.Effect.Miss); WriteSounds.say("again", clip) }
    }
    LaunchedEffect(round) { if (round == 0) WriteSounds.say("long-fits", word.clip) else WriteSounds.say(word.clip) }
    LaunchedEffect(solved) { if (solved) { delay(2100); if (round == rounds.lastIndex) done() else { drag.snapTo(Offset.Zero); tries.clear(); round++; solved = false } } }
    Column(modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy((14 * k).dp)) {
        WriteHeading("Which one fits?")
        Rounds(round + if (solved) 1 else 0, rounds.size, k)
        WriteSoundButton(word.say, word.clip)
        Box(Modifier.fillMaxWidth().boardCard().onGloballyPositioned { board = it }, contentAlignment = Alignment.Center) {
            Column(Modifier.fillMaxWidth().padding(top = (14 * k).dp, bottom = (6 * k).dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy((4 * k).dp)) {
                WordPicture(word.picture, Modifier.height((130 * k).dp))
                Box(Modifier.fillMaxWidth().height((150 * k).dp), contentAlignment = Alignment.Center) {
                    if (solved) {
                        val pop = remember { Animatable(0.85f) }
                        LaunchedEffect(Unit) { pop.animateTo(1f, spring(0.55f, 380f)) }
                        WriteArabic(buildAnnotatedString { now.letters.forEachIndexed { i, l -> withStyle(SpanStyle(if (i == now.at) LessonTheme.primary else LessonTheme.ink)) { append(l) } } }, 88 * k, Modifier.graphicsLayer { scaleX = pop.value; scaleY = pop.value })
                    } else Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy((10 * k).dp)) {
                        // Read from the right: what comes before it, its place, and what comes after
                        WriteArabic((if (WriteForm.joins(missing) && now.at < now.letters.lastIndex) "ـ" else "") + now.letters.drop(now.at + 1).joinToString(""), 82 * k, LessonTheme.ink)
                        Canvas(Modifier.size((82 * k).dp, (104 * k).dp)) {
                            val c = CornerRadius(22 * k * density)
                            drawRoundRect(if (held == null) Color.White.copy(alpha = 0.6f) else LessonTheme.primary.copy(alpha = 0.1f), cornerRadius = c)
                            drawRoundRect(if (held == null) Color(0xFFCDB98F) else LessonTheme.primary, cornerRadius = c, style = Stroke(3.dp.toPx(), pathEffect = PathEffect.dashPathEffect(floatArrayOf(8.dp.toPx(), 7.dp.toPx()))))
                        }
                        WriteArabic(now.letters.take(now.at).joinToString("").let { it + WriteForm.line(it, missing) }, 82 * k, LessonTheme.ink)
                    }
                }
            }
            if (solved) WriteBurst(Modifier.matchParentSize(), 170 * k)
        }
        Row(Modifier.padding(top = (10 * k).dp).zIndex(3f), horizontalArrangement = Arrangement.spacedBy((12 * k).dp)) {
            for (order in now.tiles.indices.reversed()) key(round, order) {
                val mine = held == order; val on = now.tiles[order]; val gone = solved && order == now.right; var tile by remember { mutableStateOf<LayoutCoordinates?>(null) }
                Box(
                    Modifier.weight(1f).zIndex(if (mine) 1f else 0f).height((105 * k).dp).writeWiggle(tries[order] ?: 0)
                        .then(if (gone) Modifier.padding(bottom = 5.dp).drawBehind { drawRoundRect(Color(0xFFDCE1EE), cornerRadius = CornerRadius(22 * k * density), style = Stroke(2.5.dp.toPx(), pathEffect = PathEffect.dashPathEffect(floatArrayOf(8.dp.toPx(), 7.dp.toPx())))) } else Modifier.joinCard())
                        .onGloballyPositioned { tile = it }
                        .semantics { contentDescription = on.name(book); onClick { choose(order); true } }
                        .pointerInput(Unit) {
                            awaitEachGesture {
                                val down = awaitFirstDown(); down.consume()
                                if (solved || held != null) return@awaitEachGesture
                                held = order; SoundEffectManager.tapHaptic()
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
                                if (far.getDistance() < 12 * density || on) choose(order) else home()
                            }
                        },
                    contentAlignment = Alignment.Center
                ) {
                    if (!gone) {
                        val moved = Modifier.graphicsLayer { if (mine) { translationX = drag.value.x; translationY = drag.value.y; scaleX = 1.2f; scaleY = 1.2f } }
                        when (on) { is WriteGap.Tile.Letter -> WriteArabic(on.letter.letter, 54 * k, if (mine) LessonTheme.primary else LessonTheme.ink, moved); is WriteGap.Tile.Sound -> WriteSoundText(book, on.sound, 46 * k, moved); is WriteGap.Tile.Text -> WriteArabic(on.text, 44 * k, if (mine) LessonTheme.primary else LessonTheme.ink, moved) }
                    }
                }
            }
        }
    }
}

// ---- Feed them

@Composable
fun WriteSoundFeedStep(book: WriteBook, rounds: List<WriteSound>, modifier: Modifier = Modifier, onDone: () -> Unit) {
    val k = LessonTheme.scale(); val calm = rememberCalm(); val context = LocalContext.current; val art = remember { WriteArt.get(context) }
    val play = remember { WriteFeedPlay(WriteHunt.Sounds(book, "", rounds), calm) }; val clock = remember { mutableFloatStateOf(0f) }
    Column(modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy((8 * k).dp)) {
        WriteHeading("Feed them!")
        RoundedCornerShape((16 * k).dp).let { Text("Is it short, or long?", Modifier.background(Color.White, it).border(2.dp, LessonTheme.line, it).padding(horizontal = (14 * k).dp, vertical = (6 * k).dp), style = writeBold(17 * k)) }
        WriteStageView(play, clock, false, "long-feed", Modifier.weight(1f), onDone) { t ->
            for (long in listOf(false, true)) clock.floatValue.let {
                Box(
                    Modifier.offset(t.x(if (long) 167f else 17f), t.y(play.h - 51)).size((78 * t.s).dp, (34 * t.s).dp).background(Color.White, CircleShape)
                        .clearAndSetSemantics { contentDescription = "Give it to the ${if (long) "long" else "short"} caterpillar"; onClick { play.feed(long); true } },
                    contentAlignment = Alignment.Center
                ) { Text(if (long) "long" else "short", style = writeBold(18 * t.s)) }
            }
            // Here and not on the stage's own canvas, so a leaf and its letter pass over the others together
            for (f in clock.floatValue.let { play.items }) key(f.id) {
                val w = 100 * t.s; val h = 120 * t.s; val ring = if (f.red > 0) LessonTheme.wrong else if (f.id == play.picked) LessonTheme.primary else Color.White; val x = t.x(f.x); val y = t.y(f.y); val big = play.size(f); val lean = play.turn(f)
                Box(
                    Modifier.size(w.dp, h.dp).graphicsLayer { translationX = x.toPx() - size.width / 2; translationY = y.toPx() - size.height / 2; scaleX = big; scaleY = big; rotationZ = lean }
                        .clearAndSetSemantics { contentDescription = f.find.letter; onClick { play.choose(f.id); true } },
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(Modifier.fillMaxSize()) { val z = t.s * density; withTransform({ translate(size.width / 2, size.height / 2); scale(z, z, Offset.Zero) }) { art.paint(this, WriteCel.art("leaf"), 0f) } }
                    Box(Modifier.offset(y = (2 * t.s).dp).size((50 * t.s).dp).background(Color.White, CircleShape).border((3.5f * t.s).dp, ring, CircleShape)) { WriteDiscLetter(f.find.letter, "", 31 * t.s, 20.5f * t.s, LessonTheme.ink) }
                }
            }
        }
    }
}

// ---- Match them

/** Tap a word and its picture, in either order, and a line joins them */
@Composable
fun WriteSoundMatchStep(book: WriteBook, rounds: List<List<String>>, modifier: Modifier = Modifier, title: String = "Match them!", line: String = "long-match", onDone: () -> Unit) {
    val k = LessonTheme.scale(); var round by remember { mutableIntStateOf(0) }
    LaunchedEffect(Unit) { WriteSounds.say(line) }
    Column(modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy((14 * k).dp)) {
        WriteHeading(title)
        if (rounds.size > 1) Rounds(round, rounds.size, k)
        key(round) { MatchBoard(book, rounds[round], Modifier.weight(1f).padding(top = (6 * k).dp)) { if (round == rounds.lastIndex) onDone() else round++ } }
    }
}

@Composable
private fun MatchBoard(book: WriteBook, names: List<String>, modifier: Modifier, onDone: () -> Unit) {
    val k = LessonTheme.scale(); val done by rememberUpdatedState(onDone)
    val words = remember { names.shuffled() }
    // No word stands straight across from its own picture
    val pictures = remember { generateSequence { names.shuffled() }.first { p -> p.zip(words).none { (a, b) -> a == b } } }
    var word by remember { mutableStateOf<String?>(null) }; var picture by remember { mutableStateOf<String?>(null) }; var matched by remember { mutableStateOf(emptyList<String>()) }
    val tries = remember { mutableStateMapOf<String, Int>() }
    LaunchedEffect(matched.size) { if (matched.size == names.size) { delay(2000); done() } }

    fun tap(name: String, isWord: Boolean) {
        if (name in matched) { WriteSounds.say(book.word(name).clip); return }
        SoundEffectManager.tapHaptic()
        if (isWord) word = name.takeIf { word != it } else picture = name.takeIf { picture != it }
        val w = word ?: return; val p = picture ?: return
        word = null; picture = null
        if (w == p) { matched = matched + w; WriteSounds.play(WriteSounds.Effect.Snap); WriteSounds.say(book.word(w).clip) }
        else { WriteSounds.play(WriteSounds.Effect.Miss); WriteSounds.say("again"); for (key in listOf("w$w", "p$p")) tries[key] = (tries[key] ?: 0) + 1 }
    }

    BoxWithConstraints(modifier.fillMaxWidth()) {
        val gap = 52 * k; val wide = (maxWidth.value - gap) / 2; val high = min(128 * k, (maxHeight.value - 50 * k) / 3); val row = high + 18 * k
        for (isWord in listOf(false, true)) for ((i, name) in (if (isWord) words else pictures).withIndex()) {
            val w = book.word(name); val on = (if (isWord) word else picture) == name; val right = name in matched
            Box(
                Modifier.offset((if (isWord) wide + gap else 0f).dp, (i * row).dp).size(wide.dp, (high + 5).dp).writeWiggle(tries[(if (isWord) "w" else "p") + name] ?: 0).joinCard(on, right)
                    .semantics { contentDescription = if (isWord) w.text else w.means; selected = on }.writeTap { tap(name, isWord) },
                contentAlignment = Alignment.Center
            ) { if (isWord) WriteArabic(w.text, 52 * k, LessonTheme.ink) else WordPicture(w.picture, Modifier.fillMaxSize().padding((12 * k).dp)) }
        }
        fun middle(i: Int) = i * row + high / 2
        for (name in matched) key(name) { MatchLine(Offset(wide + gap, middle(words.indexOf(name))), Offset(wide, middle(pictures.indexOf(name))), k) }
        val a = words.indexOf(word); val b = pictures.indexOf(picture)
        Canvas(Modifier.fillMaxSize()) {
            if (a >= 0) drawCircle(LessonTheme.primary, 8.5f * k * density, Offset(wide + gap, middle(a)) * density)
            if (b >= 0) drawCircle(LessonTheme.primary, 8.5f * k * density, Offset(wide, middle(b)) * density)
        }
    }
}

/** The green line from a word to its picture, drawn as they are joined. In dp. */
@Composable
private fun MatchLine(from: Offset, to: Offset, k: Float) {
    val drawn = remember { Animatable(0f) }
    LaunchedEffect(Unit) { drawn.animateTo(1f, tween(350)) }
    Canvas(Modifier.fillMaxSize()) {
        val a = from * density; val b = to * density; val bend = 38 * k * density; val r = 8.5f * k * density
        val way = PathMeasure().apply { setPath(Path().apply { moveTo(a.x, a.y); cubicTo(a.x - bend, a.y, b.x + bend, b.y, b.x, b.y) }, false) }
        val part = Path(); way.getSegment(0f, way.length * drawn.value, part, true)
        drawPath(part, LessonTheme.correct, style = Stroke(7 * k * density, cap = StrokeCap.Round))
        drawCircle(LessonTheme.correct, r, a); drawCircle(LessonTheme.correct, r * drawn.value, b)
    }
}

// ---- Who is inside?

@Composable
fun WriteSoundOutStep(book: WriteBook, modifier: Modifier = Modifier, onDone: () -> Unit) {
    val k = LessonTheme.scale(); val calm = rememberCalm(); val play = remember { WriteOutPlay(WriteHunt.Sounds(book, "", emptyList()), calm) }; val clock = remember { mutableFloatStateOf(0f) }
    val out = clock.floatValue.let { play.open >= 0 }
    Column(modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy((8 * k).dp)) {
        Column(Modifier.fillMaxWidth().padding(top = (34 * k).dp).height((84 * k).dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy((10 * k).dp)) {
            WriteHeading(if (out) "A butterfly!" else "Who is inside?", if (out) "It flies down to the chest" else null)
            if (!out) Rounds(clock.floatValue.let { play.count }, WritePlay.NEED, k)
        }
        WriteStageView(play, clock, false, "long-inside", Modifier.weight(1f), onDone) { t ->
            val (seen, dip) = clock.floatValue.let { play.chest to play.dip }
            Image(painterResource(R.drawable.write_chest), null, Modifier.offset(t.x(89f), t.y(play.h - 130)).size((116 * t.s).dp, (104 * t.s).dp).graphicsLayer { transformOrigin = TransformOrigin(0.5f, 1f); alpha = seen; scaleX = 2 - dip; scaleY = dip },
                alignment = Alignment.BottomCenter, contentScale = ContentScale.Fit)
            if (!out) Box(Modifier.offset(t.x(82f), t.y(55f)).size((130 * t.s).dp, (220 * t.s).dp).clearAndSetSemantics { contentDescription = "Someone is wrapped up in leaves. Tap three times."; onClick { play.tap(); true } })
        }
    }
}

/** The butterfly on its own, for the end screen */
@Composable
internal fun WriteFly(modifier: Modifier = Modifier) {
    val context = LocalContext.current; val art = remember { WriteArt.get(context) }; val calm = rememberCalm()
    val beat by rememberInfiniteTransition(label = "fly").animateFloat(0f, 2 * PI.toFloat(), infiniteRepeatable(tween(1250, easing = LinearEasing)), label = "beat")
    Canvas(modifier) {
        val open = if (calm) 1f else 0.8f + 0.2f * cos(beat)
        withTransform({ translate(size.width / 2, size.height / 2); scale(size.width / 170, size.width / 170, Offset.Zero) }) {
            for (side in listOf(open, -open)) art.paint(this, WriteCel(WriteCel.Shape.Art("fly_wing"), sx = side), 0f)
            art.paint(this, WriteCel.art("fly_body"), 0f)
        }
    }
}
