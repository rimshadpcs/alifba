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
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

/*
 * The pages of "Long sounds" (lessons 40 to 42): pull a caterpillar and the sound stretches with it, see which letter did it, hear letters short and
 * long, tell the two apart by ear, and pick the long letter that goes with a mark. Finding it in a word, building, reading and writing a word are the
 * joining lessons' pages (WriteJoinSteps, WriteReadStep, WriteJoinWholeStep), and the games are shared. The plan: iosApp/write-letters/shapes/long.py.
 * iOS: WriteSoundLessonSteps.swift.
 */

private val slot = Color(0xFFCDB98F)
/** Pulled this far, of 0 to 1, is far enough */
private const val ENOUGH = 0.86f

/** Pull the caterpillar to the left: it grows, more of the sound shows, and at the end the long letter clicks in */
@Composable
fun WriteSoundPullStep(book: WriteBook, lesson: WriteSoundLesson, modifier: Modifier = Modifier, onDone: () -> Unit) {
    val k = LessonTheme.scale(); val calm = rememberCalm(); val scope = rememberCoroutineScope(); val density = LocalDensity.current.density; val done by rememberUpdatedState(onDone)
    val short = lesson.short(lesson.letter); val long = lesson.stretched(lesson.letter); val far = book.letter(lesson.long).letter
    // How far it is pulled, 0 to 1
    val pull = remember { Animatable(0f) }
    var held by remember { mutableStateOf(false) }; var landed by remember { mutableStateOf(false) }; var joined by remember { mutableStateOf(false) }
    val nudge by rememberInfiniteTransition(label = "nudge").animateFloat(0f, if (calm) 0f else 0.05f, infiniteRepeatable(tween(800, easing = FastOutSlowInEasing), RepeatMode.Reverse), label = "nudge")
    fun land() {
        if (landed) return
        landed = true; held = false
        SoundEffectManager.tapHaptic(); WriteSounds.play(WriteSounds.Effect.Snap); WriteSounds.say(long.clip(book))
        scope.launch { pull.animateTo(1f, spring(0.6f, 430f)) }
    }
    LaunchedEffect(Unit) { WriteSounds.say(short.clip(book), "long-pull") }
    LaunchedEffect(landed) { if (landed) { delay(450); joined = true; SoundEffectManager.tapHaptic(); delay(2150); done() } }
    Column(modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy((18 * k).dp)) {
        WriteHeading("Pull it long!")
        BoxWithConstraints(Modifier.weight(1f, fill = false).fillMaxWidth().heightIn(max = (370 * k).dp).boardCard()) {
            val w = maxWidth.value; val h = maxHeight.value
            val tail = w - 46 * k; val home = tail - 34 * k; val way = home - 62 * k; val track = h - 38 * k
            fun at() = pull.value + if (held || landed) 0f else nudge
            @Composable fun place(x: Float, y: Float, modifier: Modifier = Modifier, what: @Composable () -> Unit) =
                Box(Modifier.offset((x - 150 * k).dp, (y - 110 * k).dp).size((300 * k).dp, (220 * k).dp).then(modifier), contentAlignment = Alignment.Center) { what() }
            Box(
                Modifier.fillMaxSize().semantics { contentDescription = "A caterpillar. ${lesson.short}"; onClick("Pull it long") { land(); true } }.pointerInput(w, h) {
                    awaitEachGesture {
                        val down = awaitFirstDown(); down.consume()
                        // Anywhere on its row, so a small finger needn't be exact
                        if (landed || down.position.y < h * 0.55f * density) return@awaitEachGesture
                        held = true; SoundEffectManager.tapHaptic()
                        val from = pull.value; var moved = 0f; var last = (from * 5).toInt()
                        while (true) {
                            val change = awaitPointerEvent().changes.firstOrNull { it.id == down.id } ?: break
                            moved += change.positionChange().x / density; change.consume()
                            val to = (from - moved / way).coerceIn(0f, 1f)
                            if ((to * 5).toInt() != last) { last = (to * 5).toInt(); SoundEffectManager.tapHaptic() }
                            if (to >= ENOUGH) { land(); return@awaitEachGesture }
                            scope.launch { if (!landed) pull.snapTo(to) }
                            if (!change.pressed) break
                        }
                        held = false
                        // It springs back, like something stretchy
                        scope.launch { if (!landed) pull.animateTo(0f, spring(0.6f, 160f)) }
                    }
                }
            ) {
                if (joined) {
                    val pop = remember { Animatable(0.8f) }
                    LaunchedEffect(Unit) { pop.animateTo(1f, spring(0.6f, 320f)) }
                    place(w / 2, h * 0.3f, Modifier.graphicsLayer { scaleX = pop.value; scaleY = pop.value }) { WriteSoundText(book, long, 124 * k, ink = WriteTheme.black) }
                    place(w / 2, h * 0.3f) { WriteBurst(Modifier.fillMaxSize(), 160 * k) }
                } else {
                    place(w * 0.74f, h * 0.27f) { WriteSoundText(book, short, 108 * k, ink = WriteTheme.black) }
                    val grow by animateFloatAsState(if (landed) 1.12f else 1f, spring(0.6f, 430f), label = "grow")
                    place(w * 0.25f, h * 0.27f) {
                        Canvas(Modifier.size((90 * k).dp, (116 * k).dp)) {
                            val c = CornerRadius(24 * k * density)
                            if (landed) drawRoundRect(LessonTheme.primary.copy(alpha = 0.08f), cornerRadius = c)
                            drawRoundRect(if (landed) LessonTheme.primary else slot, cornerRadius = c, style = Stroke(3.dp.toPx(), pathEffect = if (landed) null else PathEffect.dashPathEffect(floatArrayOf(8.dp.toPx(), 7.dp.toPx()))))
                        }
                        WriteArabic(far, 74 * k, if (landed) LessonTheme.primary else Color(0xFFD9CBA8), Modifier.graphicsLayer { scaleX = grow; scaleY = grow })
                    }
                }
                // The sound: one more letter for each part pulled, each a little bigger
                for (i in 0 until 4) {
                    val on = i == 0 || at() > i * 0.25f; val seen by animateFloatAsState(if (on) 1f else 0f, spring(0.55f, 630f), label = "sound")
                    place(w * (0.72f - i * 0.15f), h * 0.605f, Modifier.graphicsLayer { alpha = seen.coerceIn(0f, 1f); scaleX = 0.3f + 0.7f * seen; scaleY = scaleX }) {
                        Text(lesson.say.take(1), style = writeBold((26 + i * 5) * k, book.mark(lesson.mark).tint))
                    }
                }
                Canvas(Modifier.fillMaxSize()) {
                    fun px(x: Float, y: Float) = Offset(x * density, y * density)
                    val head = home - way * at(); val y = track - 34 * k
                    drawLine(Color(0xFFE3D3AE), px(25 * k, track), px(w - 25 * k, track), 7 * k * density, StrokeCap.Round)
                    // As many rounds as fit between its head and where its tail stays
                    val room = (tail - head) / k - 10; val n = max(1, (room / 25).roundToInt())
                    WriteCat.draw(this, px(head, y), n, k * density, max(23f, room / n))
                    if (landed || at() >= 0.8f) return@Canvas
                    // Which way to pull
                    val x = head - 30 * k; val p = Path()
                    fun line(at: List<Offset>) = at.forEachIndexed { i, o -> if (i == 0) p.moveTo(o.x, o.y) else p.lineTo(o.x, o.y) }
                    line(listOf(px(x, y), px(x - 26 * k, y))); line(listOf(px(x - 16 * k, y - 10 * k), px(x - 27 * k, y), px(x - 16 * k, y + 10 * k)))
                    drawPath(p, LessonTheme.primary, style = Stroke(5 * k * density, cap = StrokeCap.Round, join = StrokeJoin.Round))
                }
            }
        }
        JoinSays("Pull the caterpillar", "Make “${lesson.short}” long", k)
    }
}

/** Reads sounds out one by one and says which it is on. A tap takes over: that one is said, and the rest are left to the child. */
internal class WriteReader {
    var lit by mutableStateOf<Int?>(null); private set
    var finished by mutableStateOf(false); private set
    private var taken = false

    suspend fun read(book: WriteBook, first: String, sounds: List<WriteSound>) {
        WriteSounds.sayFirst(first)
        sounds.forEachIndexed { i, s -> if (taken) return; lit = i; writeAtLeast(if (s.long == null) 900 else 1300, s.clip(book)) }
        if (!taken) finished = true
    }

    /** Whole words, or anything else that is one clip */
    suspend fun read(first: String, clips: List<String>, each: Long) {
        WriteSounds.sayFirst(first)
        clips.forEachIndexed { i, c -> if (taken) return; lit = i; writeAtLeast(each, c) }
        if (!taken) finished = true
    }

    fun tap(i: Int, clip: String) { taken = true; lit = i; SoundEffectManager.tapHaptic(); WriteSounds.say(clip); finished = true }
}

/** بَا with its long letter in blue, and the short and the long one to hear */
@Composable
fun WriteSoundMadeStep(book: WriteBook, lesson: WriteSoundLesson, modifier: Modifier = Modifier, onDone: () -> Unit) {
    val k = LessonTheme.scale(); val name = book.letter(lesson.long).name; val both = remember { listOf(lesson.short(lesson.letter), lesson.stretched(lesson.letter)) }
    val reader = remember { WriteReader() }; val come = remember { Animatable(0.7f) }
    LaunchedEffect(Unit) { launch { come.animateTo(1f, spring(0.55f, 195f)) }; reader.read(book, lesson.clip("made"), both) }
    Column(modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy((16 * k).dp)) {
        WriteHeading("$name makes it long!")
        Column(Modifier.fillMaxWidth().boardCard().padding(bottom = (14 * k).dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Box(Modifier.height((176 * k).dp), contentAlignment = Alignment.Center) { WriteSoundText(book, both[1], 112 * k, Modifier.graphicsLayer { scaleX = come.value; scaleY = come.value }, WriteTheme.black) }
            WriteSoundButton(lesson.stretched, both[1].clip(book))
        }
        for (i in 0..1) {
            val say = if (i == 0) lesson.short else lesson.stretched
            Row(
                Modifier.fillMaxWidth().height((77 * k).dp).joinCard(reader.lit == i).writeTap("Hear $say") { reader.tap(i, both[i].clip(book)) }.padding(horizontal = (18 * k).dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(say, Modifier.width((66 * k).dp), style = writeBold(21 * k))
                WriteCrawl(if (i == 0) WriteCat.SHORT else WriteCat.LONG, 50 * k)
                Spacer(Modifier.weight(1f))
                Box(Modifier.size((38 * k).dp).background(LessonTheme.primary, RoundedCornerShape((13 * k).dp)), contentAlignment = Alignment.Center) {
                    Icon(Icons.AutoMirrored.Filled.VolumeUp, null, Modifier.size((22 * k).dp), tint = Color.White)
                }
            }
        }
        JoinSays("$name has no mark here", "It only stretches the sound", k)
        Spacer(Modifier.weight(1f))
        WriteContinue(ready = reader.finished, after = 300, onClick = onDone)
    }
}

/** Three letters, each short and then long, side by side */
@Composable
fun WriteSoundPairsStep(book: WriteBook, lesson: WriteSoundLesson, modifier: Modifier = Modifier, onDone: () -> Unit) {
    val k = LessonTheme.scale(); val all = remember { lesson.pairs.flatMap { listOf(lesson.short(it), lesson.stretched(it)) } }; val reader = remember { WriteReader() }
    LaunchedEffect(Unit) { reader.read(book, "long-pairs", all) }
    Column(modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy((18 * k).dp)) {
        WriteHeading("Short and long")
        for (row in lesson.pairs.indices) Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy((14 * k).dp)) {
            // Read from the right: short first
            for (i in listOf(row * 2 + 1, row * 2)) {
                val s = all[i]
                Column(
                    Modifier.weight(1f).joinCard(reader.lit == i).writeTap(if (s.long == null) "Hear it short" else "Hear it long") { reader.tap(i, s.clip(book)) }.padding(bottom = (8 * k).dp),
                    horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy((2 * k).dp)
                ) {
                    Box(Modifier.height((84 * k).dp), contentAlignment = Alignment.Center) { WriteSoundText(book, s, 50 * k) }
                    WriteCrawl(if (s.long == null) WriteCat.SHORT else WriteCat.LONG, 36 * k)
                }
            }
        }
        Spacer(Modifier.weight(1f))
        WriteContinue(ready = reader.finished, after = 300, onClick = onDone)
    }
}

/** She says one; the child picks the short or the long */
@Composable
fun WriteSoundHearStep(book: WriteBook, lesson: WriteSoundLesson, modifier: Modifier = Modifier, onDone: () -> Unit) {
    val k = LessonTheme.scale(); var round by remember { mutableIntStateOf(0) }; val right = lesson.hear[round]
    LaunchedEffect(round) { if (round == 0) WriteSounds.say("long-hear", right.clip(book)) else WriteSounds.say(right.clip(book)) }
    BoxWithConstraints(modifier.fillMaxSize()) {
        val h = maxHeight.value
        Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy((14 * k).dp)) {
            WriteHeading("Short or long?")
            HearAgain(right.clip(book), k)
            Rounds(round, lesson.hear.size, k)
            key(round) {
                WriteChoices(listOf(lesson.stretched(right.letter), lesson.short(right.letter)), right, min(230 * k, h - 285 * k), { if (round == lesson.hear.lastIndex) onDone() else round++ }, { WriteSounds.say(right.clip(book)) }) { sound, _ ->
                    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy((6 * k).dp)) {
                        Box(Modifier.height((126 * k).dp), contentAlignment = Alignment.Center) { WriteSoundText(book, sound, 74 * k) }
                        WriteCrawl(if (sound.long == null) WriteCat.SHORT else WriteCat.LONG, 44 * k)
                    }
                }
            }
        }
    }
}

/** A letter with its mark waits for its long letter. The mark tells which one: drag or tap it in. */
@Composable
fun WriteSoundWhichStep(book: WriteBook, rounds: List<WriteSoundWhich>, modifier: Modifier = Modifier, onDone: () -> Unit) {
    val k = LessonTheme.scale(); val scope = rememberCoroutineScope(); val density = LocalDensity.current.density; val done by rememberUpdatedState(onDone)
    var round by remember { mutableIntStateOf(0) }; var solved by remember { mutableStateOf(false) }
    var held by remember { mutableStateOf<Int?>(null) }; val drag = remember { Animatable(Offset.Zero, Offset.VectorConverter) }
    val tries = remember { mutableStateMapOf<Int, Int>() }; var board by remember { mutableStateOf<LayoutCoordinates?>(null) }
    val now = rounds[round]; val sound = now.sound
    fun home() { scope.launch { drag.animateTo(Offset.Zero, spring(0.72f, 250f)); held = null } }
    fun choose(order: Int) {
        if (solved) return
        SoundEffectManager.tapHaptic(); val asked = rounds[round].sound
        if (order == asked.long) { solved = true; held = null; WriteSounds.play(WriteSounds.Effect.Snap); WriteSounds.say(asked.clip(book)) }
        else { home(); tries[order] = (tries[order] ?: 0) + 1; WriteSounds.play(WriteSounds.Effect.Miss); WriteSounds.say("again", asked.clip(book)) }
    }
    LaunchedEffect(round) { if (round == 0) WriteSounds.say("long-fits", sound.clip(book)) else WriteSounds.say(sound.clip(book)) }
    LaunchedEffect(solved) { if (solved) { delay(1900); if (round == rounds.lastIndex) done() else { drag.snapTo(Offset.Zero); tries.clear(); round++; solved = false } } }
    Column(modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy((14 * k).dp)) {
        WriteHeading("Which one fits?")
        Rounds(round + if (solved) 1 else 0, rounds.size, k)
        WriteSoundButton(now.say, sound.clip(book))
        Box(Modifier.fillMaxWidth().height((242 * k).dp).boardCard().onGloballyPositioned { board = it }, contentAlignment = Alignment.Center) {
            if (solved) {
                val pop = remember { Animatable(0.85f) }
                LaunchedEffect(Unit) { pop.animateTo(1f, spring(0.55f, 380f)) }
                WriteSoundText(book, sound, 124 * k, Modifier.graphicsLayer { scaleX = pop.value; scaleY = pop.value }, WriteTheme.black)
                WriteBurst(Modifier.matchParentSize(), 160 * k)
            } else Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy((18 * k).dp)) {
                Canvas(Modifier.size((100 * k).dp, (128 * k).dp)) {
                    val c = CornerRadius(24 * k * density)
                    drawRoundRect(if (held == null) Color.White.copy(alpha = 0.6f) else LessonTheme.primary.copy(alpha = 0.1f), cornerRadius = c)
                    drawRoundRect(if (held == null) slot else LessonTheme.primary, cornerRadius = c, style = Stroke(3.dp.toPx(), pathEffect = PathEffect.dashPathEffect(floatArrayOf(8.dp.toPx(), 7.dp.toPx()))))
                }
                WriteSoundText(book, WriteSound(sound.letter, sound.mark), 108 * k, ink = WriteTheme.black)
            }
        }
        Row(Modifier.padding(top = (10 * k).dp).zIndex(3f), horizontalArrangement = Arrangement.spacedBy((12 * k).dp)) {
            for (order in now.from) key(round, order) {
                val mine = held == order; val gone = solved && order == sound.long; var tile by remember { mutableStateOf<LayoutCoordinates?>(null) }; val letter = book.letter(order)
                Box(
                    Modifier.weight(1f).zIndex(if (mine) 1f else 0f).height((105 * k).dp).writeWiggle(tries[order] ?: 0)
                        .then(if (gone) Modifier.padding(bottom = 5.dp).drawBehind { drawRoundRect(Color(0xFFDCE1EE), cornerRadius = CornerRadius(22 * k * density), style = Stroke(2.5.dp.toPx(), pathEffect = PathEffect.dashPathEffect(floatArrayOf(8.dp.toPx(), 7.dp.toPx())))) } else Modifier.joinCard())
                        .onGloballyPositioned { tile = it }
                        .semantics { contentDescription = letter.name; onClick { choose(order); true } }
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
                    if (!gone) WriteArabic(letter.letter, 54 * k, if (mine) LessonTheme.primary else LessonTheme.ink, Modifier.graphicsLayer { if (mine) { translationX = drag.value.x; translationY = drag.value.y; scaleX = 1.2f; scaleY = 1.2f } })
                }
            }
        }
        JoinSays("Look at the little mark", "${book.mark(sound.mark).name} goes with ${book.letter(sound.long ?: 1).name}", k)
    }
}
