package com.alifba.alifba.presenation.write

import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.alifba.alifba.R
import com.alifba.alifba.ui_components.widgets.LessonCircleButton
import com.alifba.alifba.ui_components.widgets.LessonTheme
import com.alifba.alifba.ui_components.widgets.buttons.SoundEffectManager
import kotlinx.coroutines.delay
import kotlinx.serialization.Serializable
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin

/*
 * The "Doubles" review chest, the end of unit 8: an egg for a progress bar, one letter once, twice and with its bell, a word with its doubled letter missing, twin cards to find, kind
 * words used for real, and the egg, which hatches into two chicks and a bell that opens the chest (WriteHatchPlay). The frog, the missing letter and the whole word are shared.
 * The plan: iosApp/write-letters/shapes/doubles_chest.py. iOS: WriteDoubleReview.swift.
 */

/** Three sounds, and which one she says */
@Serializable data class WriteOneOf(val sounds: List<WriteSound>, val right: Int)
/** What happens (its picture, its line and that line written out), and the kind word for it */
/** [means]: the clip with the word's English, when the word's own clip hasn't got it */
@Serializable data class WriteSay(val scene: String, val line: String, val text: String, val word: String, val means: String? = null)
/** A word with its doubled letter missing: which one, and the three to choose from */
@Serializable data class WriteGapData(val word: String, val letters: List<String>, val at: Int, val sounds: List<WriteSound>, val right: Int)

/** The same, with letters that aren't one of the 28: Hamza on its seats, and tied Taa (unit 9) */
@Serializable data class WriteBlank(val word: String, val letters: List<String>, val at: Int, val tiles: List<String>, val right: Int)

/** A word with one of its letters missing, and the tiles to choose from: long letters (unit 7), or a letter once, twice and with its bell (unit 8) */
class WriteGap(val word: String, val letters: List<String>, val at: Int, val tiles: List<Tile>, val right: Int) {
    sealed interface Tile {
        class Letter(val letter: WriteLetter) : Tile
        class Sound(val sound: WriteSound) : Tile
        class Text(val text: String) : Tile
        fun name(book: WriteBook) = when (this) { is Letter -> letter.name; is Sound -> sound.text(book); is Text -> text }
    }

    companion object {
        fun of(blank: WriteBlank) = WriteGap(blank.word, blank.letters, blank.at, blank.tiles.map(Tile::Text), blank.right)
        fun of(gap: WriteGapData) = WriteGap(gap.word, gap.letters, gap.at, gap.sounds.map(Tile::Sound), gap.right)
        fun of(book: WriteBook, tap: WriteSoundTap, from: List<Int>) = WriteGap(tap.word, tap.letters, tap.at, from.map { Tile.Letter(book.letter(it)) }, from.indexOfFirst { book.letter(it).letter == tap.letters[tap.at] })
    }
}

/** The lesson's top bar for this chest: the egg rolls along, and gets one more crack every two questions */
@Composable
fun WriteEggHeader(done: Int, showBack: Boolean, onBack: () -> Unit, onClose: () -> Unit) {
    val k = LessonTheme.scale(); val context = LocalContext.current; val art = remember { WriteArt.get(context) }; val rolled by animateFloatAsState(done.toFloat(), spring(0.75f, 80f), label = "egg"); val cracks = min(3, (done + 1) / 2)
    Row(Modifier.fillMaxWidth().padding(start = 20.dp, end = 20.dp, top = 12.dp, bottom = 8.dp), verticalAlignment = Alignment.CenterVertically) {
        LessonCircleButton(iconRes = R.drawable.backarrow, contentDescription = "Previous Segment", hidden = !showBack, onClick = onBack)
        Canvas(Modifier.weight(1f).padding(horizontal = 12.dp).height((44 * k).dp).semantics { contentDescription = "$done questions done" }) {
            // The plan's own numbers: a bar 196 wide, with the egg standing on it
            val s = min(size.width / 196, size.height / 40); val y = size.height - 5 * s; val x = 14 * s + rolled * (size.width - 36 * s) / 6; val turn = rolled * 24 - 14
            drawLine(LessonTheme.line, Offset(4 * s, y), Offset(size.width - 4 * s, y), 6 * s, StrokeCap.Round)
            drawLine(WriteTheme.gold, Offset(4 * s, y), Offset(max(4 * s, x), y), 6 * s, StrokeCap.Round)
            art.paint(this, WriteCel.art("egg", x, y - 19 * s, 0.36f * s, turn), 0f)
            if (cracks > 0) art.paint(this, WriteCel.art("egg_crack_$cracks", x, y - 19 * s, 0.36f * s, turn), 0f)
        }
        LessonCircleButton(iconRes = R.drawable.close, contentDescription = "Cancel Session", onClick = onClose)
    }
}

/** She says one, and the child picks it: the same letter once, twice, or with its bell */
@Composable
fun WriteDoubleCardsStep(book: WriteBook, rounds: List<WriteOneOf>, modifier: Modifier = Modifier, onDone: () -> Unit) {
    val k = LessonTheme.scale(); var round by remember { mutableIntStateOf(0) }; val now = rounds[round]; val right = now.sounds[now.right]
    LaunchedEffect(round) { if (round == 0) WriteSounds.say("29-hear", right.clip(book)) else WriteSounds.say(right.clip(book)) }
    BoxWithConstraints(modifier.fillMaxSize()) {
        val card = min(128 * k, (maxHeight.value - 290 * k) / 3)
        Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy((14 * k).dp)) {
            WriteHeading("Which one do you hear?")
            Rounds(round, rounds.size, k)
            HearAgain(right.clip(book), k)
            key(round) { WriteChoices(now.sounds, right, card, { if (round == rounds.lastIndex) onDone() else round++ }, { WriteSounds.say(right.clip(book)) }, across = 1) { sound, _ -> WriteSoundText(book, sound, 60 * k) } }
        }
    }
}

private val eggBox = Rect(-44f, -56f, 44f, 52f)

/** Six cards face down, three pairs: turn two over, and twins stay open. [rounds]: each one's three sounds; every one is on two cards. */
@Composable
fun WriteTwinCardsStep(book: WriteBook, rounds: List<List<WriteSound>>, modifier: Modifier = Modifier, onDone: () -> Unit) {
    val k = LessonTheme.scale(); val done by rememberUpdatedState(onDone)
    var round by remember { mutableIntStateOf(0) }; var cards by remember { mutableStateOf((rounds[0] + rounds[0]).shuffled()) }; var dealing by remember { mutableStateOf(false) }
    // Face up and not yet a pair, the pairs found, and the last two of those, for the sparkle
    var up by remember { mutableStateOf(emptyList<Int>()) }; var found by remember { mutableStateOf(emptySet<Int>()) }; var fresh by remember { mutableStateOf(emptyList<Int>()) }
    fun turn(i: Int) {
        if (dealing || up.size > 1 || i in up || i in found) return
        SoundEffectManager.tapHaptic(); WriteSounds.say(cards[i].clip(book)); up = up + i
    }
    LaunchedEffect(Unit) { WriteSounds.say("double-twins") }
    LaunchedEffect(up) {
        if (up.size < 2) return@LaunchedEffect
        // Time to see and hear the second one first
        if (cards[up[0]] == cards[up[1]]) { delay(750); SoundEffectManager.tapHaptic(); WriteSounds.play(WriteSounds.Effect.Snap); found = found + up; fresh = up; up = emptyList() }
        else { delay(1500); WriteSounds.play(WriteSounds.Effect.Miss, mistake = false); up = emptyList() }
    }
    LaunchedEffect(fresh) { if (fresh.isNotEmpty()) { delay(850); fresh = emptyList() } }
    LaunchedEffect(found) {
        if (found.size < cards.size) return@LaunchedEffect
        delay(1500)
        // All face down first, so the new ones don't show as they turn
        if (round == rounds.lastIndex) done() else { dealing = true; fresh = emptyList(); round++; found = emptySet() }
    }
    LaunchedEffect(round) { if (round > 0) { delay(400); cards = (rounds[round] + rounds[round]).shuffled(); dealing = false } }
    BoxWithConstraints(modifier.fillMaxSize()) {
        val tall = min(140 * k, (maxHeight.value - 225 * k) / 3)
        Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy((14 * k).dp)) {
            WriteHeading("Find the twins!")
            Rounds(round + if (found.size == cards.size) 1 else 0, rounds.size, k)
            val hug by animateFloatAsState(if (fresh.isEmpty()) 1f else 1.12f, spring(0.5f, 400f), label = "hug")
            WritePicture("twins", twinsBox, 58 * k, Modifier.graphicsLayer { scaleX = hug; scaleY = hug })
            Column(verticalArrangement = Arrangement.spacedBy((11 * k).dp)) {
                for (row in cards.indices.chunked(2)) Row(horizontalArrangement = Arrangement.spacedBy((14 * k).dp)) {
                    for (i in row) TwinCard(book, cards[i], i, i in up || i in found, i in found, i in fresh, tall, k, Modifier.weight(1f)) { turn(i) }
                }
            }
        }
    }
}

@Composable
private fun TwinCard(book: WriteBook, sound: WriteSound, i: Int, open: Boolean, pair: Boolean, fresh: Boolean, tall: Float, k: Float, modifier: Modifier, onClick: () -> Unit) {
    val turn by animateFloatAsState(if (open) 180f else 0f, tween(350, easing = FastOutSlowInEasing), label = "turn"); val front = turn >= 90; val shape = RoundedCornerShape(22.dp)
    Box(modifier.height((tall + 5).dp).clickable(remember { MutableInteractionSource() }, null, onClick = onClick).semantics { contentDescription = if (open) sound.text(book) else "Card ${i + 1}" }, contentAlignment = Alignment.Center) {
        Box(Modifier.fillMaxSize().graphicsLayer { rotationY = if (front) turn - 180 else turn; cameraDistance = 12 * density }, contentAlignment = Alignment.Center) {
            if (front) Box(Modifier.fillMaxSize().joinCard(true, pair), contentAlignment = Alignment.Center) { WriteSoundText(book, sound, 54 * k) }
            else Box(Modifier.fillMaxSize().background(LessonTheme.primaryEdge, shape).padding(bottom = 5.dp).background(Brush.linearGradient(listOf(Color(0xFF7C9BF2), LessonTheme.primary)), shape), contentAlignment = Alignment.Center) { WritePicture("egg", eggBox, tall * 0.58f) }
        }
        if (fresh) WriteBurst(Modifier.matchParentSize(), 70 * k)
    }
}

private val sceneBox = Rect(0f, 0f, 264f, 154f)

/** A little scene, and three kind words: which one do you say? Every card says its word and what it means, right or wrong. */
@Composable
fun WriteSayStep(book: WriteBook, rounds: List<WriteSay>, words: List<String>, modifier: Modifier = Modifier, onDone: () -> Unit) {
    val k = LessonTheme.scale(); var round by remember { mutableIntStateOf(0) }; var solved by remember { mutableStateOf(false) }; val now = rounds[round]
    fun says(word: String) = listOfNotNull(book.word(word).clip, rounds.firstOrNull { it.word == word }?.means).toTypedArray()
    LaunchedEffect(round) { if (round == 0) WriteSounds.say("double-say", now.line) else WriteSounds.say(now.line) }
    BoxWithConstraints(modifier.fillMaxSize()) {
        val h = maxHeight.value; val scene = min(170 * k, h * 0.27f); val shape = RoundedCornerShape(24.dp)
        Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy((12 * k).dp)) {
            WriteHeading("What do you say?")
            Rounds(round + if (solved) 1 else 0, rounds.size, k)
            Crossfade(now.scene, Modifier.fillMaxWidth().clip(shape).background(Color(0xFFEAF6FC)).border(2.dp, LessonTheme.line, shape).padding(top = (12 * k).dp), label = "scene") { name ->
                Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) { WritePicture(name, sceneBox, scene) }
            }
            WriteSoundButton(now.text, now.line)
            key(round) {
                WriteChoices(words, now.word, min(92 * k, (h - scene - 275 * k) / 3), { if (round == rounds.lastIndex) onDone() else { solved = false; round++ } }, { solved = true; WriteSounds.say(*says(now.word)) }, across = 1, onWrong = { WriteSounds.say(*says(it), "again") }, waits = true) { w, right ->
                    WriteArabic(book.word(w).text, 42 * k, if (right) LessonTheme.correct else LessonTheme.ink)
                }
            }
        }
    }
}

/** The egg from the top of the pages, in a nest. Three taps crack it, and two chicks come out: it looked like one, like a letter with Shadda. Then the bell opens the chest. */
class WriteHatchPlay(hunt: WriteHunt, calm: Boolean) : WritePlay(hunt, calm) {
    /** Seconds since it opened, and since the bell was rung, or -1 */
    var open = -1f; private set
    var rung = -1f; private set
    private var shake = 0f

    private val nest get() = Offset(147 - 51 * smooth((open - 0.5f) / 0.7f), h - 134)
    /** How far the post still has to come in from the right */
    private val away get() = 190 * (1 - smooth((open - 0.6f) / 0.8f))
    private val turn get() = if (rung < 0) (if (calm) 0f else 1.2f) * sin(clock * 1.6f) else (if (calm) 5 else 16) * sin(rung * 11) * max(0f, 1 - rung / 1.8f)

    override fun begin() {}
    override fun step(dt: Float) {
        shake = max(0f, shake - dt)
        if (open >= 0) open += dt
        if (rung >= 0) {
            if (rung < 0.7f && rung + dt >= 0.7f) { tell(Event.Sound(WriteSounds.Effect.Done)); tell(Event.Touch) }
            rung += dt
        }
    }
    override fun down(p: Offset) { if (open < 0) tap() else if (p.x > 160) ring() }
    fun tap() {
        if (open >= 0 || shake >= 0.3f) return
        count++; shake = 0.65f
        tell(Event.Right(if (count == NEED) "double-chicks" else "", Offset(147f, h - 230)))
        if (count == NEED) { open = 0f; tell(Event.Sound(WriteSounds.Effect.Snap)) }
    }
    fun ring() {
        if (open <= READY || rung >= 0) return
        rung = 0f
        tell(Event.Touch); tell(Event.Sound(WriteSounds.Effect.Bell)); finish(2.1f)
    }
    override fun choose(id: Int) { if (open < 0) tap() else ring() }

    override val learning get() = count == 0 || (open > READY && rung < 0)
    override val patience get() = if (open > READY) 1.2f else super.patience
    override fun hint() = (if (open < 0) Offset(160f, h - 206) else Offset(226f, 248f)).let { it to it }

    override fun tags() = emptyList<WriteTag>()
    override fun cels() = buildList {
        add(WriteCel.art("hatch_low", 0f, h))
        val n = nest
        if (open >= 0) {
            val x = 222 + away; val swing = turn * PI.toFloat() / 180; val pull = if (rung >= 0) 12 * sin(min(1f, rung / 0.35f) * PI.toFloat()) else 0f
            val from = Offset(x - 80 * sin(swing), 74 + 82 * cos(swing)); val to = Offset(x - 6 - 110 * sin(swing), 240 + pull)
            add(WriteCel.art("bellpost", 286 + away, 70f)); add(WriteCel.line(from, Offset(from.x - 7, (from.y + to.y) / 2), to, 5f, 0xFFD9506F)); add(WriteCel.dot(to.x, to.y, 9.5f, 0xFFD9506F)); add(WriteCel.dot(to.x, to.y, 7f, 0xFFF0708C))
            if (rung >= 0) add(WriteCel.art("bell_waves", x, 74f, 1.05f, alpha = ((1.8f - rung) * 2).coerceIn(0f, 1f)))
            add(WriteCel.art("clapper_0", x, 74f, 1.05f, turn * 1.35f)); add(WriteCel.art("bell_0", x, 74f, 1.05f, turn))
        }
        add(WriteCel.art("nest_back", n.x, n.y))
        if (open < 0) {
            val t = (if (calm) 0.6f else 1.8f) * sin(clock * 1.7f) + if (shake > 0) 17 * shake * sin(shake * 30) else 0f
            add(WriteCel.art("egg", n.x, n.y - 86, 1.95f, t))
            if (count > 0) add(WriteCel.art("egg_crack_${min(3, count)}", n.x, n.y - 86, 1.95f, t))
        } else {
            val hop = if (calm) 0f else if (rung >= 0) abs(sin(rung * 8)) * 12 * max(0f, 1 - rung / 2) else abs(sin(open * 2.4f)) * 3
            for (i in 0..1) add(WriteCel.art(if (i == 0) "chick_back" else "chick", n.x + if (i == 0) -30 else 30, n.y - 60 + 70 * (1 - bounce((open - 0.08f - i * 0.22f) / 0.55f)) - if (i == 0) hop else hop * 0.7f, 1.25f))
        }
        add(WriteCel.art("nest", n.x, n.y))
    }

    /** The top of the shell flies off */
    override fun top(): List<WriteCel> {
        if (open < 0 || open >= 1.6f) return emptyList()
        val t = open / 1.6f
        return listOf(WriteCel.art("shell_half", 147 - 130 * t, h - 240 - 220 * t + 260 * t * t, 1.6f - 0.5f * t, -110 * t, min(1f, (1 - t) * 3)))
    }

    /** The chest comes up beside the nest, and jumps when the bell opens it */
    val chest get() = if (open < 0) 0f else smooth((open - 0.8f) / 0.5f)
    val opened get() = rung >= 0.7f
    val dip get() = if (rung < 0.5f) 1f else if (rung < 0.7f) 0.9f else 1 + 0.12f * sin((rung - 0.7f) * 13) * max(0f, 1 - (rung - 0.7f) * 1.8f)
    val notes get() = if (rung < 0) emptyList() else (0 until 3).mapNotNull { n ->
        val t = (rung - n * 0.28f) / 1.2f
        if (t <= 0 || t >= 1) null else WriteBellsPlay.Note(n, Offset(158f - n % 2 * 16, 158 + 44 * t), 22f + n * 4, min(1f, t * 6) * (1 - t))
    }

    private companion object {
        /** When the bell can be rung, after the chicks have come out */
        const val READY = 1.6f
        fun smooth(t: Float): Float { val x = t.coerceIn(0f, 1f); return x * x * (3 - 2 * x) }
        /** 0 to 1 with a little overshoot */
        fun bounce(t: Float): Float { val x = t.coerceIn(0f, 1f) - 1; return 1 + 3.2f * x * x * x + 2.2f * x * x }
    }
}

@Composable
fun WriteHatchStep(book: WriteBook, modifier: Modifier = Modifier, onDone: () -> Unit) {
    val k = LessonTheme.scale(); val calm = rememberCalm(); val play = remember { WriteHatchPlay(WriteHunt.Sounds(book, "", emptyList()), calm) }; val clock = remember { mutableFloatStateOf(0f) }
    val out = clock.floatValue.let { play.open >= 0 }
    Column(modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy((8 * k).dp)) {
        Column(Modifier.fillMaxWidth().padding(top = (34 * k).dp).height((84 * k).dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy((10 * k).dp)) {
            WriteHeading(if (out) "Two chicks!" else "Just one egg?", if (out) "Ring the bell to open the chest" else null)
            if (!out) Rounds(clock.floatValue.let { play.count }, WritePlay.NEED, k)
        }
        WriteStageView(play, clock, false, "double-egg", Modifier.weight(1f), onDone) { t ->
            val now = clock.floatValue; val seen = now.let { play.chest }; val dip = now.let { play.dip }; val opened = now.let { play.opened }
            Image(painterResource(if (opened) R.drawable.write_chest_open else R.drawable.write_chest), null, Modifier.offset(t.x(182f), t.y(play.h - 140)).size((104 * t.s).dp, (96 * t.s).dp).graphicsLayer { transformOrigin = TransformOrigin(0.5f, 1f); alpha = seen; scaleX = 2 - dip; scaleY = dip },
                alignment = Alignment.BottomCenter, contentScale = ContentScale.Fit)
            for (n in now.let { play.notes }) key(n.id) { Text("n", Modifier.offset(t.x(n.at.x - 8), t.y(n.at.y - 14)).clearAndSetSemantics { }, style = writeBold(n.size * t.s, Color(0xFFF2862E).copy(alpha = n.alpha))) }
            Box(Modifier.offset(t.x(if (out) 166f else 87f), t.y(if (out) 70f else play.h - 320)).size((120 * t.s).dp, (200 * t.s).dp).clearAndSetSemantics { contentDescription = if (out) "The bell. Opens the chest." else "An egg in a nest. Tap three times."; onClick { play.choose(0); true } })
        }
    }
}
