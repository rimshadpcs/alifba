package com.alifba.alifba.presenation.write

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.VectorConverter
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChange
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import com.alifba.alifba.ui_components.widgets.LessonTheme
import com.alifba.alifba.ui_components.widgets.buttons.SoundEffectManager
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min

/*
 * The pages of unit 9, "First words" (the plan: iosApp/write-letters/shapes/words.py): tying Taa up, Hamza and its seats, "the" with its loud and quiet Laam, a cat that is in, on or under, and
 * the first sentence. Its games are in WriteFirstPlay. iOS: WriteFirstSteps.swift.
 */

/** One page of a first words lesson. [ink]: what the finger drew, by shape. [praise]: the sheet over the page: a title, what they did, and what she says. */
@Composable
fun WriteFirstPageView(book: WriteBook, lesson: WriteFirstLesson, page: WriteFirstPage, ink: MutableMap<Int, List<List<Offset>>>, praise: (String, String, String) -> Unit, onDone: () -> Unit) {
    val side = Modifier.padding(horizontal = LessonTheme.margin); val low = side.padding(bottom = 16.dp)
    val cheer = { page.done?.let { praise(it.title, it.text, it.clip) } ?: onDone() }
    when (page.kind) {
        "tie" -> page.shape?.let { WriteTieStep(book, page, it, side, onDone) }
        "show" -> WriteShowStep(page, low, onDone)
        "pairs" -> WriteTeamsStep(page, low, onDone)
        "trace" -> page.shape?.let { shape ->
            WriteTraceStep(remember { shape.traced(book) }, side, plain = true, hint = page.big, onDone = cheer)
            LaunchedEffect(Unit) { WriteSounds.say(page.line) }
        }
        "stop" -> WriteUhOhStep(page, low, onDone)
        "seats" -> WriteSeatsStep(page, side, onDone)
        "tap" -> WriteFirstTapStep(book, page, side, onDone)
        "read" -> WriteReadStep(book, book.word(page.word), "29-read", true, low, onDone)
        "build" -> WriteJoinBuildStep(book, book.word(page.word), side, onDone)
        "whole" -> page.write.firstOrNull()?.let { w -> book.word(w.word).let { word -> WriteJoinWholeStep(book, word, w.pen, side, w.last) { praise("Masha’Allah!", "You wrote ${word.say}, ${word.means.lowercase()}.", word.clip) } } }
        "words" -> WriteWordsStep(book, page, ink, side, cheer)
        "add" -> WriteAddStep(page, side, onDone)
        "rise" -> WriteRiseStep(page, low, onDone)
        "choose" -> WriteWhichStep(page, side, onDone)
        "cat" -> WriteCatStep(page, side, onDone)
        "two" -> WriteSentenceStep(page, low, onDone)
        "swap" -> WriteSwapStep(page, low, onDone)
        "slide" -> WriteSlideStep(page, low, onDone)
        "keep" -> WriteKeepStep(page, remember { lesson.pages.firstOrNull { it.kind == "words" }?.write.orEmpty().map { it.pen } }, ink, low, onDone)
        "train" -> WriteTrainStep(page, cheer)
        else -> WriteFirstGame(page, cheer)
    }
}

/** A page: its heading and what stands under it, and Continue at the bottom if it has one. One thing in it may shrink (weight, not filled) on a short phone. */
@Composable
private fun WritePage(title: String, modifier: Modifier, gap: Float = 14f, next: (@Composable () -> Unit)? = null, content: @Composable ColumnScope.() -> Unit) = Column(modifier.fillMaxSize()) {
    Column(Modifier.weight(1f).fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy((gap * LessonTheme.scale()).dp)) { WriteHeading(title); content() }
    next?.invoke()
}

/** Waits for the voice to finish, but at least this long */
private suspend fun writeAfterVoice(least: Long) { delay(least); WriteSounds.quiet(8_000) }

private fun DrawScope.dashedBox(fill: Color, line: Color, corner: Float) {
    val c = CornerRadius(corner.dp.toPx())
    drawRoundRect(fill, cornerRadius = c); drawRoundRect(line, cornerRadius = c, style = Stroke(3.dp.toPx(), pathEffect = PathEffect.dashPathEffect(floatArrayOf(8.dp.toPx(), 7.dp.toPx()))))
}

/** Something to drag. [at]: told where its place is, whichever way it has gone. [onHold], [onMove] and [onDrop] are given how far the finger has come. */
@Composable
private fun WriteDragTile(name: String, width: Float, height: Float, held: Boolean, drag: Animatable<Offset, *>, at: (LayoutCoordinates) -> Unit, onHold: () -> Unit, onMove: (Offset, Offset) -> Unit, onDrop: (Offset, Offset) -> Unit, onPress: () -> Unit, face: @Composable BoxScope.() -> Unit) {
    val k = LessonTheme.scale(); val pulse = rememberPulse()
    val hold by rememberUpdatedState(onHold); val move by rememberUpdatedState(onMove); val drop by rememberUpdatedState(onDrop); val press by rememberUpdatedState(onPress)
    Box(Modifier.zIndex(3f).size((width * k).dp, (height * k).dp).onGloballyPositioned(at)) {
        Box(
            Modifier.fillMaxSize().clearAndSetSemantics { contentDescription = name; onClick { press(); true } }
                .pointerInput(Unit) {
                    awaitEachGesture {
                        val down = awaitFirstDown(); down.consume(); hold()
                        var far = Offset.Zero
                        while (true) {
                            val change = awaitPointerEvent().changes.firstOrNull { it.id == down.id } ?: break
                            far += change.positionChange(); change.consume(); move(down.position, far)
                            if (!change.pressed) break
                        }
                        drop(down.position, far)
                    }
                }
                .graphicsLayer { val d = drag.value; translationX = d.x; translationY = d.y; scaleX = if (held) 1.1f else 1 + 0.05f * pulse; scaleY = scaleX }
                .writeCard(RoundedCornerShape((24 * k).dp), edge = 5.dp),
            contentAlignment = Alignment.Center, content = face
        )
    }
}

// ---- 47: tie Taa up

/** Taa's line on its way to tied Taa's: 0 is ت, 1 is ة. Both are taken as the same number of points, right end first, and each point goes straight across. */
class WriteTie(taa: WriteLetter, tied: WriteLetter) {
    val from: List<Offset>; private val to: List<Offset>; private val fromDots: List<List<Float>>; private val toDots: List<List<Float>>; val wide = taa.lines[0].width to tied.lines[0].width

    init {
        fun middle(l: WriteLetter) = Offset((l.box[0] + l.box[2]) / 2, (l.box[1] + l.box[3]) / 2)
        fun dots(l: WriteLetter) = middle(l).let { m -> l.dots.sortedByDescending { it[0] }.map { listOf(it[0] - m.x, it[1] - m.y, it[2]) } }
        val bowl = taa.lines[0]; val ring = tied.lines[0]
        val open = (0..STEPS).map { bowl.point(bowl.length * it / STEPS) - middle(taa) }
        // The ring from its top, going the way the bowl goes: right, bottom, left
        var loop = (0 until STEPS).map { ring.point(ring.length * it / STEPS) - middle(tied) }
        val area = loop.indices.sumOf { i -> val p = loop[i]; val q = loop[(i + 1) % STEPS]; (p.x * q.y - q.x * p.y).toDouble() }
        if (area < 0) loop = loop.reversed()
        val top = loop.indices.minBy { loop[it].y }
        from = if (open.first().x < open.last().x) open.reversed() else open
        to = (0..STEPS).map { loop[(it + top) % STEPS] }
        fromDots = dots(taa); toDots = dots(tied)
    }

    fun points(t: Float) = from.zip(to) { a, b -> a + (b - a) * t }

    /** Round [at], [s] pixels to one of the letter's numbers */
    fun draw(d: DrawScope, at: Offset, s: Float, t: Float, colour: Color) {
        val p = Path(); points(t).forEachIndexed { i, o -> val q = at + o * s; if (i == 0) p.moveTo(q.x, q.y) else p.lineTo(q.x, q.y) }
        if (t >= 1) p.close()
        d.drawPath(p, colour, style = Stroke((wide.first + (wide.second - wide.first) * t) * s, cap = StrokeCap.Round, join = StrokeJoin.Round))
        fromDots.zip(toDots) { a, b -> a.zip(b) { x, y -> x + (y - x) * t } }.forEach { (x, y, r) -> d.drawCircle(colour, r * s, at + Offset(x, y) * s) }
    }

    companion object { const val STEPS = 72 }
}

/** Pull one end of ت over to the other, and it curls up into ة */
@Composable
fun WriteTieStep(book: WriteBook, page: WriteFirstPage, shape: WriteJoinedShape, modifier: Modifier = Modifier, onDone: () -> Unit) {
    val k = LessonTheme.scale(); val scope = rememberCoroutineScope(); val done by rememberUpdatedState(onDone); val pulse = rememberPulse()
    val letter = remember { shape.traced(book) }; val tie = remember { WriteTie(book.letter(3), letter) }
    val t = remember { Animatable(0f) }; val grow = remember { Animatable(1f) }; var held by remember { mutableStateOf(false) }; var tied by remember { mutableStateOf(false) }
    fun solve() {
        if (tied) return
        held = false; tied = true
        SoundEffectManager.tapHaptic(); WriteSounds.play(WriteSounds.Effect.Snap); WriteSounds.say(page.button?.clip.orEmpty())
        scope.launch { t.animateTo(1f, spring(0.8f, 250f)); t.snapTo(1f) }; scope.launch { grow.animateTo(1.12f, spring(0.55f, 250f)) }
    }
    LaunchedEffect(Unit) { WriteSounds.say(page.line) }
    LaunchedEffect(tied) { if (tied) { writeAfterVoice(2_000); done() } }
    /** The middle of the card, and how big Taa is on it */
    fun place(size: Size, d: Float): Pair<Offset, Float> {
        val wide = tie.from.maxOf { it.x } - tie.from.minOf { it.x } + tie.wide.first
        return Offset(size.width / 2, size.height / 2) to max(0.01f, minOf((size.width - 90 * k * d) / wide, (size.height - 40 * k * d) / 420, 0.8f * k * d))
    }
    WritePage(page.title, modifier, 18f) {
        Column(
            Modifier.weight(1f, fill = false).fillMaxWidth().boardCard().clearAndSetSemantics { contentDescription = "Taa"; onClick("Tie it up") { solve(); true } }.padding(bottom = (18 * k).dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(Modifier.weight(1f, fill = false).fillMaxWidth().height((330 * k).dp)) {
                Canvas(Modifier.fillMaxSize().pointerInput(Unit) {
                    awaitEachGesture {
                        val down = awaitFirstDown(); down.consume()
                        if (tied) return@awaitEachGesture
                        val (mid, s) = place(Size(size.width.toFloat(), size.height.toFloat()), density); val a = mid + tie.from.last() * s; val b = mid + tie.from.first() * s
                        if ((down.position - (mid + tie.points(t.value).last() * s)).getDistance() > 74 * k * density) return@awaitEachGesture
                        held = true; SoundEffectManager.tapHaptic()
                        while (true) {
                            val change = awaitPointerEvent().changes.firstOrNull { it.id == down.id } ?: break
                            change.consume()
                            if (!change.pressed) break
                            val now = ((change.position.x - a.x) / max(1f, b.x - a.x)).coerceIn(0f, 1f)
                            if (now > 0.8f) { solve(); return@awaitEachGesture }
                            scope.launch { if (!tied) t.snapTo(now) }
                        }
                        held = false
                        scope.launch { t.animateTo(0f, spring(0.7f, 250f)) }
                    }
                }) {
                    val (mid, s) = place(size, density); val d = k * density
                    if (!held && !tied) {
                        // Over the top, from one end to the other
                        val a = mid + tie.from.last() * s + Offset(14 * d, -40 * d); val b = mid + tie.from.first() * s + Offset(-8 * d, -40 * d)
                        val p = Path().apply { moveTo(a.x, a.y); quadraticTo((a.x + b.x) / 2, a.y - 120 * d, b.x, b.y); moveTo(b.x - 20 * d, b.y - 5 * d); lineTo(b.x, b.y); lineTo(b.x + 3 * d, b.y - 21 * d) }
                        drawPath(p, LessonTheme.primary.copy(alpha = 0.7f), style = Stroke(5 * d, cap = StrokeCap.Round, join = StrokeJoin.Round))
                    }
                    tie.draw(this, mid, s * grow.value, t.value, if (tied) LessonTheme.primary else WriteTheme.black)
                    if (!tied) {
                        val end = mid + tie.points(t.value).last() * s; val r = 18 * d * (if (held) 1.15f else 1 + 0.14f * pulse)
                        drawCircle(LessonTheme.correct, r, end)
                        val p = Path().apply { moveTo(end.x - 0.45f * r, end.y); lineTo(end.x + 0.45f * r, end.y); moveTo(end.x + 0.05f * r, end.y - 0.4f * r); lineTo(end.x + 0.45f * r, end.y); lineTo(end.x + 0.05f * r, end.y + 0.4f * r) }
                        drawPath(p, Color.White, style = Stroke(3.5f * d, cap = StrokeCap.Round, join = StrokeJoin.Round))
                    }
                }
                if (tied) WriteBurst(Modifier.matchParentSize(), 170 * k)
            }
            // What it will be
            WriteInk(letter, if (tied) LessonTheme.correct else Color(0xFFDCCBA8), Modifier.size((92 * k).dp).drawBehind {
                drawRoundRect(if (tied) LessonTheme.correct else Color(0xFFCDB98F), cornerRadius = CornerRadius(24 * k * density), style = Stroke(2.5.dp.toPx(), pathEffect = if (tied) null else PathEffect.dashPathEffect(floatArrayOf(8.dp.toPx(), 7.dp.toPx()))))
            }, padding = 14 * k)
        }
        JoinSays(page.small, page.big, k)
    }
}

// ---- Look and listen

/** A big word on a card, and rows to hear one by one */
@Composable
fun WriteShowStep(page: WriteFirstPage, modifier: Modifier = Modifier, onDone: () -> Unit) {
    val k = LessonTheme.scale(); val rows = page.rows; val reader = remember { WriteReader() }; val come = remember { Animatable(0.7f) }
    LaunchedEffect(Unit) {
        launch { come.animateTo(1f, spring(0.55f, 195f)) }
        WriteSounds.sayFirst(page.line)
        reader.read(page.hero?.clip.orEmpty(), rows.map { it.clip.orEmpty() }, 1_000)
    }
    WritePage(page.title, modifier, next = { WriteContinue(ready = reader.finished, after = 300, onClick = onDone) }) {
        page.hero?.let { hero ->
            if (hero.sky == "night") {
                Box(Modifier.fillMaxWidth().height((176 * k).dp).graphicsLayer { scaleX = 0.7f + 0.3f * come.value; scaleY = scaleX }.clip(RoundedCornerShape(LessonTheme.imageRadius)), contentAlignment = Alignment.BottomCenter) {
                    WriteMoonScene(Modifier.fillMaxSize(), 1.25f, 0.32f)
                    Box(Modifier.height((104 * k).dp).padding(horizontal = (14 * k).dp), contentAlignment = Alignment.Center) { WriteFirstLine(hero.word(), 76 * k, Modifier.fillMaxWidth()) }
                }
                WriteSoundButton(hero.say.orEmpty(), hero.clip.orEmpty())
            } else Column(Modifier.fillMaxWidth().boardCard().padding(bottom = (12 * k).dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Box(Modifier.height((146 * k).dp).padding(horizontal = (12 * k).dp), contentAlignment = Alignment.Center) {
                    WriteFirstLine(hero.word(WriteTheme.black), 92 * k, Modifier.fillMaxWidth().graphicsLayer { scaleX = come.value; scaleY = come.value })
                }
                WriteSoundButton(hero.say.orEmpty(), hero.clip.orEmpty())
            }
        }
        rows.forEachIndexed { i, r ->
            Row(
                Modifier.fillMaxWidth().height(((if (page.tall) 124 else 76) * k).dp).joinCard(reader.lit == i).writeTap("Hear ${r.note ?: r.bare}") { reader.tap(i, r.clip.orEmpty()) }.padding(horizontal = (16 * k).dp),
                horizontalArrangement = Arrangement.spacedBy((12 * k).dp), verticalAlignment = Alignment.CenterVertically
            ) {
                if (r.picture != null && page.tall) {
                    WordPicture(r.picture, Modifier.size((150 * k).dp, (100 * k).dp)); Spacer(Modifier.weight(1f))
                    Column(horizontalAlignment = Alignment.End) {
                        Box(Modifier.height((66 * k).dp), contentAlignment = Alignment.Center) { WriteArabic(r.word(), 50 * k) }
                        Text(r.note.orEmpty(), style = writeBold(18 * k, WriteTheme.soft))
                    }
                } else if (r.picture != null) {
                    WordPicture(r.picture, Modifier.size((56 * k).dp)); Text(r.note.orEmpty(), style = writeBold(17 * k, WriteTheme.soft))
                    Spacer(Modifier.weight(1f)); WriteArabic(r.word(), 42 * k)
                } else {
                    Box(Modifier.width((64 * k).dp), contentAlignment = Alignment.Center) { WriteArabic(r.word(), 42 * k) }
                    Text(r.say.orEmpty(), Modifier.width((46 * k).dp), style = writeBold(21 * k)); Text(r.note.orEmpty(), style = writeBold(17 * k, WriteTheme.soft))
                    Spacer(Modifier.weight(1f)); Speaker(k)
                }
            }
        }
        if (page.small.isNotEmpty()) JoinSays(page.small, page.big, k)
    }
}

@Composable
private fun Speaker(k: Float) = Box(Modifier.size((36 * k).dp).background(LessonTheme.primary, RoundedCornerShape((12 * k).dp)), contentAlignment = Alignment.Center) {
    Icon(Icons.AutoMirrored.Filled.VolumeUp, null, Modifier.size((21 * k).dp), tint = Color.White)
}

/** Two columns of words to hear: many and just one, or the moon's words and the sun's */
@Composable
fun WriteTeamsStep(page: WriteFirstPage, modifier: Modifier = Modifier, onDone: () -> Unit) {
    val k = LessonTheme.scale(); val all = remember { page.cells.flatten() }; val reader = remember { WriteReader() }
    LaunchedEffect(Unit) { reader.read(page.line, all.map { it.clip.orEmpty() }, 1_000) }
    WritePage(page.title, modifier, next = { WriteContinue(ready = reader.finished, after = 300, onClick = onDone) }) {
        if (page.heads.isNotEmpty()) Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy((14 * k).dp)) { for (name in page.heads.reversed()) WordPicture(name, Modifier.weight(1f).height((58 * k).dp)) }
        for (row in page.cells.indices) Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy((14 * k).dp)) {
            // The first one stands on the right
            for (i in listOf(row * 2 + 1, row * 2)) {
                val item = all[i]; val on = reader.lit == i; val tap = Modifier.writeTap("Hear ${item.bare}") { reader.tap(i, item.clip.orEmpty()) }
                if (item.sky != null) {
                    val night = item.sky == "night"; val shape = RoundedCornerShape((20 * k).dp)
                    Box(
                        Modifier.weight(1f).height((80 * k).dp).background(Color(if (night) 0xFF2D3F86 else 0xFFFFF1C9), shape).then(if (on) Modifier.border(3.5.dp, if (night) WriteTheme.gold else LessonTheme.primary, shape) else Modifier).then(tap).padding(horizontal = (8 * k).dp),
                        contentAlignment = Alignment.Center
                    ) { WriteFirstLine(item.word(), 44 * k, Modifier.fillMaxWidth()) }
                } else Column(Modifier.weight(1f).joinCard(on).then(tap).padding(start = (6 * k).dp, end = (6 * k).dp, top = (10 * k).dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    WordPicture(item.picture.orEmpty(), Modifier.height((58 * k).dp))
                    Box(Modifier.height((66 * k).dp), contentAlignment = Alignment.Center) { WriteFirstLine(item.word(), 42 * k, Modifier.fillMaxWidth()) }
                }
            }
        }
        if (page.small.isNotEmpty()) JoinSays(page.small, page.big, k)
    }
}

// ---- 47: Hamza

/** "Uh-oh" has a tiny stop in the middle: that is Hamza */
@Composable
fun WriteUhOhStep(page: WriteFirstPage, modifier: Modifier = Modifier, onDone: () -> Unit) {
    val k = LessonTheme.scale(); var said by remember { mutableIntStateOf(0) }; var lit by remember { mutableIntStateOf(-1) }; var met by remember { mutableStateOf(false) }
    val come by animateFloatAsState(if (met) 1f else 0f, spring(0.5f, 380f), label = "hamza")
    LaunchedEffect(Unit) {
        WriteSounds.sayFirst(page.line)
        // Not over a tap that came first
        if (said == 0) { WriteSounds.say(page.button?.clip.orEmpty()); said++ }
    }
    LaunchedEffect(said) { if (said > 0) { for (i in 0..2) { lit = i; if (i == 1) met = true; delay(380) }; lit = -1 } }
    @Composable fun grow(on: Boolean, to: Float) = animateFloatAsState(if (on) to else 1f, spring(0.5f, 630f), label = "grow")
    @Composable fun bubble(text: String, on: Boolean, modifier: Modifier) {
        val big by grow(on, 1.08f); val shape = RoundedCornerShape((20 * k).dp)
        Box(modifier.height((84 * k).dp).graphicsLayer { scaleX = big; scaleY = big }.background(LessonTheme.sky, shape).border(((if (on) 4f else 2.5f) * k).dp, if (on) LessonTheme.primary else Color(0xFF7C9BF2), shape), contentAlignment = Alignment.Center) { Text(text, style = writeBold(36 * k)) }
    }
    WritePage(page.title, modifier, 18f, next = { WriteContinue(ready = met, after = 1_000, onClick = onDone) }) {
        Column(Modifier.fillMaxWidth().boardCard().padding((18 * k).dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy((16 * k).dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                bubble("uh", lit == 0, Modifier.weight(1f))
                Canvas(Modifier.size((26 * k).dp, (96 * k).dp)) { drawLine(Color(0xFFF0708C), Offset(size.width / 2, 0f), Offset(size.width / 2, size.height), 5 * k * density, StrokeCap.Round, PathEffect.dashPathEffect(floatArrayOf(0.1f, 12 * k * density))) }
                bubble("oh", lit == 2, Modifier.weight(1f))
            }
            Canvas(Modifier.size((24 * k).dp).alpha(come.coerceIn(0f, 1f))) {
                val d = k * density; val x = size.width / 2; val p = Path().apply { moveTo(x, 2 * d); lineTo(x, 21 * d); moveTo(x - 8 * d, 13 * d); lineTo(x, 21 * d); lineTo(x + 8 * d, 13 * d) }
                drawPath(p, LessonTheme.primary, style = Stroke(4 * d, cap = StrokeCap.Round, join = StrokeJoin.Round))
            }
            val beat by grow(lit == 1, 1.12f)
            Box(
                Modifier.size((118 * k).dp).graphicsLayer { alpha = come.coerceIn(0f, 1f); scaleX = (0.3f + 0.7f * come) * beat; scaleY = scaleX }.background(Color.White, CircleShape).border((5 * k).dp, LessonTheme.primary, CircleShape).clearAndSetSemantics { contentDescription = "Hamza" },
                contentAlignment = Alignment.Center
            ) { WriteDiscLetter("ء", "", 92 * k, 40 * k, LessonTheme.ink) }
        }
        // The same blue pill as a word's, but the bubbles light up with it
        Row(
            Modifier.padding(bottom = 4.dp).drawBehind { drawRoundRect(LessonTheme.primaryEdge, Offset(0f, 4.dp.toPx()), size, CornerRadius(size.height / 2)) }.background(LessonTheme.primary, CircleShape)
                .writeTap("Hear ${page.button?.say}") { SoundEffectManager.tapHaptic(); WriteSounds.say(page.button?.clip.orEmpty()); said++ }.height((46 * k).dp).padding(horizontal = (16 * k).dp),
            horizontalArrangement = Arrangement.spacedBy((8 * k).dp), verticalAlignment = Alignment.CenterVertically
        ) { Icon(Icons.AutoMirrored.Filled.VolumeUp, null, Modifier.size((24 * k).dp), tint = Color.White); Text(page.button?.say.orEmpty(), style = writeBold(19 * k, Color.White)) }
        JoinSays(page.small, page.big, k)
    }
}

/** Four seats: drag Hamza onto each, or tap one, in any order, and the word it makes is said. The sound never changes. */
@Composable
fun WriteSeatsStep(page: WriteFirstPage, modifier: Modifier = Modifier, onDone: () -> Unit) {
    val k = LessonTheme.scale(); val scope = rememberCoroutineScope(); val density = LocalDensity.current.density; val done by rememberUpdatedState(onDone); val seats = page.seats
    var full by remember { mutableStateOf(emptySet<Int>()) }; var last by remember { mutableIntStateOf(-1) }; var held by remember { mutableStateOf(false) }; var over by remember { mutableIntStateOf(-1) }
    val drag = remember { Animatable(Offset.Zero, Offset.VectorConverter) }; val places = remember { mutableMapOf<Int, LayoutCoordinates>() }; var tray by remember { mutableStateOf<LayoutCoordinates?>(null) }
    /** The empty seat under the finger */
    fun seat(finger: Offset): Int {
        val t = tray?.takeIf { it.isAttached } ?: return -1; val room = 6 * k * density
        return places.filter { (i, c) -> i !in full && c.isAttached }.mapValues { (_, c) -> c.localPositionOf(t, finger) to c.size }
            .filterValues { (p, s) -> p.x in -room..s.width + room && p.y in -room..s.height + room }.minByOrNull { (_, v) -> (v.first - Offset(v.second.width / 2f, v.second.height / 2f)).getDistance() }?.key ?: -1
    }
    fun fill(i: Int) {
        if (i in full) return
        full = full + i; last = i; SoundEffectManager.tapHaptic(); WriteSounds.play(WriteSounds.Effect.Snap); WriteSounds.say(seats[i].clip.orEmpty())
    }
    LaunchedEffect(Unit) { WriteSounds.say(page.line) }
    LaunchedEffect(full.size) { if (full.size == seats.size) { writeAfterVoice(1_800); done() } }
    WritePage(page.title, modifier, 16f) {
        for (row in seats.indices.chunked(2)) Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy((14 * k).dp)) {
            for (i in row) key(i) {
                val s = seats[i]; val on = i in full; val none = s.seat.isNullOrEmpty()
                val grow by animateFloatAsState(if (last == i) 1.12f else 1f, spring(0.5f, 440f), label = "seat")
                Box(Modifier.weight(1f).onGloballyPositioned { places[i] = it }.joinCard(over == i, on).writeTap("Hamza ${s.name}") { if (on) { SoundEffectManager.tapHaptic(); WriteSounds.say(s.clip.orEmpty()) } else fill(i) }) {
                    Column(Modifier.fillMaxWidth().padding(vertical = (8 * k).dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Box(Modifier.height((86 * k).dp).graphicsLayer { scaleX = grow; scaleY = grow }, contentAlignment = Alignment.Center) {
                            WriteArabic(if (on) s.full.orEmpty() else if (none) "ء" else s.seat.orEmpty(), 60 * k, if (on) LessonTheme.correct else if (none) Color(0xFFD5DAE8) else LessonTheme.ink)
                        }
                        Row(Modifier.height((52 * k).dp), horizontalArrangement = Arrangement.spacedBy((6 * k).dp), verticalAlignment = Alignment.CenterVertically) {
                            WordPicture(s.picture.orEmpty(), Modifier.size((42 * k).dp)); WriteArabic(s.word(tint = if (on) LessonTheme.correct else LessonTheme.primary), 34 * k)
                        }
                        Text(s.name.orEmpty(), style = writeBold(16 * k, WriteTheme.soft))
                    }
                    if (last == i) WriteBurst(Modifier.matchParentSize(), 90 * k)
                }
            }
        }
        Spacer(Modifier.height((4 * k).dp))
        // It comes back each time, until every seat is full
        if (full.size < seats.size) WriteDragTile("Hamza", 100f, 95f, held, drag, { tray = it }, {
            held = true; SoundEffectManager.tapHaptic(); scope.launch { drag.snapTo(Offset.Zero) }
        }, { from, far -> scope.launch { drag.snapTo(far) }; over = seat(from + far) }, { from, far ->
            val i = seat(from + far); held = false; over = -1
            if (far.getDistance() < 10 * density) WriteSounds.say(page.button?.clip.orEmpty())
            scope.launch { if (i >= 0) drag.snapTo(Offset.Zero) else drag.animateTo(Offset.Zero, spring(0.72f, 250f)) }
            if (i >= 0) fill(i)
        }, { WriteSounds.say(page.button?.clip.orEmpty()) }) { WriteArabic("ء", 66 * k, LessonTheme.primary) }
    }
}

// ---- Put it in the word

/** ال to the front of قَمَر, or وَ between two words: drag it in, or tap it */
@Composable
fun WriteAddStep(page: WriteFirstPage, modifier: Modifier = Modifier, onDone: () -> Unit) {
    val k = LessonTheme.scale(); val scope = rememberCoroutineScope(); val density = LocalDensity.current.density; val done by rememberUpdatedState(onDone)
    val front = page.before.isEmpty(); val size = (if (front) 84 else 58) * k
    var held by remember { mutableStateOf(false) }; var solved by remember { mutableStateOf(false) }; val drag = remember { Animatable(Offset.Zero, Offset.VectorConverter) }
    var board by remember { mutableStateOf<LayoutCoordinates?>(null) }; var tray by remember { mutableStateOf<LayoutCoordinates?>(null) }
    val grow by animateFloatAsState(if (solved) 1f else 0f, spring(0.55f, 380f), label = "joined")
    fun solve() {
        if (solved) return
        held = false; solved = true; SoundEffectManager.tapHaptic(); WriteSounds.play(WriteSounds.Effect.Snap); WriteSounds.say(page.clip)
    }
    LaunchedEffect(Unit) { WriteSounds.say(page.line) }
    LaunchedEffect(solved) { if (solved) { writeAfterVoice(2_400); done() } }
    WritePage(page.title, modifier) {
        Box(Modifier.fillMaxWidth().onGloballyPositioned { board = it }.boardCard()) {
            Column(Modifier.fillMaxWidth().padding(start = (10 * k).dp, end = (10 * k).dp, top = (18 * k).dp, bottom = (6 * k).dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy((10 * k).dp)) {
                Row(Modifier.clearAndSetSemantics { }, horizontalArrangement = Arrangement.spacedBy((20 * k).dp), verticalAlignment = Alignment.CenterVertically) {
                    page.pictures.reversed().forEachIndexed { i, name ->
                        if (i > 0) Text("+", style = writeBold(40 * k, LessonTheme.primary))
                        WordPicture(name, Modifier.height(((if (front) 122 else 100) * k).dp).graphicsLayer { scaleX = 1 + 0.08f * grow; scaleY = scaleX })
                    }
                }
                Box(Modifier.fillMaxWidth().height((140 * k).dp), contentAlignment = Alignment.Center) {
                    if (solved) WriteFirstLine(writePieces(page.joined), size, Modifier.fillMaxWidth().graphicsLayer { scaleX = 0.85f + 0.15f * grow; scaleY = scaleX })
                    else Row(horizontalArrangement = Arrangement.spacedBy((8 * k).dp), verticalAlignment = Alignment.CenterVertically) {
                        WriteArabic(page.after, size, LessonTheme.ink)
                        Box(Modifier.size(((if (front) 84 else 50) * k).dp, ((if (front) 96 else 84) * k).dp).drawBehind { dashedBox(if (held) LessonTheme.primary.copy(alpha = 0.1f) else Color.White.copy(alpha = 0.6f), if (held) LessonTheme.primary else Color(0xFFCDB98F), 22 * k) })
                        if (!front) WriteArabic(page.before, size, LessonTheme.ink)
                    }
                }
            }
            if (solved) WriteBurst(Modifier.matchParentSize(), 170 * k)
        }
        Box(Modifier.zIndex(3f).padding(top = (8 * k).dp).height((100 * k).dp), contentAlignment = Alignment.Center) {
            if (solved) WriteSoundButton(page.button?.say.orEmpty(), page.button?.clip.orEmpty())
            else WriteDragTile(page.piece, 116f, 97f, held, drag, { tray = it }, { held = true; SoundEffectManager.tapHaptic(); scope.launch { drag.snapTo(Offset.Zero) } }, { _, far -> scope.launch { drag.snapTo(far) } }, { from, far ->
                val b = board; val t = tray; val room = 10 * k * density
                val on = b != null && t != null && b.isAttached && t.isAttached && b.localPositionOf(t, from + far).let { it.x in -room..b.size.width + room && it.y in -room..b.size.height + room }
                if (far.getDistance() < 12 * density || on) solve() else { held = false; scope.launch { drag.animateTo(Offset.Zero, spring(0.72f, 250f)) } }
            }, ::solve) { WriteArabic(page.piece, 56 * k, LessonTheme.primary) }
        }
        JoinSays(page.small, page.big, k)
    }
}

// ---- 48: push the sun up

/** Push the sun up: Laam goes quiet, and the next letter gets a Shadda */
@Composable
fun WriteRiseStep(page: WriteFirstPage, modifier: Modifier = Modifier, onDone: () -> Unit) {
    val k = LessonTheme.scale(); val scope = rememberCoroutineScope(); val context = LocalContext.current; val art = remember { WriteArt.get(context) }; val pulse = rememberPulse()
    // 0 is down at the hill, 1 is up
    val up = remember { Animatable(0f) }; var held by remember { mutableStateOf(false) }; var day by remember { mutableStateOf(false) }
    val come by animateFloatAsState(if (day) 1f else 0f, spring(0.55f, 260f), label = "twins")
    fun rise() {
        if (day) return
        held = false; day = true; SoundEffectManager.tapHaptic(); WriteSounds.play(WriteSounds.Effect.Done); WriteSounds.say(page.hero?.clip.orEmpty(), page.clip)
        scope.launch { up.animateTo(1f, spring(0.6f, 195f)) }
    }
    LaunchedEffect(Unit) { WriteSounds.say(page.line) }
    WritePage(page.title, modifier, next = { WriteContinue(ready = day, onClick = onDone) }) {
        BoxWithConstraints(Modifier.weight(1f, fill = false).fillMaxWidth().height((380 * k).dp).clip(RoundedCornerShape(LessonTheme.imageRadius)).clearAndSetSemantics { contentDescription = "The sun"; onClick("Push it up") { rise(); true } }) {
            val w = maxWidth.value; val h = maxHeight.value; val low = h * 0.6f; val high = h * 0.24f; val x = w * 0.27f
            Canvas(Modifier.fillMaxSize().pointerInput(w, h) {
                awaitEachGesture {
                    val down = awaitFirstDown(); down.consume(); val from = up.value
                    if (day || (down.position / density - Offset(x, low + (high - low) * from)).getDistance() > 96 * k) return@awaitEachGesture
                    held = true; SoundEffectManager.tapHaptic(); var now = from
                    while (true) {
                        val change = awaitPointerEvent().changes.firstOrNull { it.id == down.id } ?: break
                        change.consume()
                        if (!change.pressed) break
                        now = (from + (down.position.y - change.position.y) / density / max(1f, low - high)).coerceIn(0f, 1f)
                        if (now > 0.86f) { rise(); return@awaitEachGesture }
                        val to = now; scope.launch { if (!day) up.snapTo(to) }
                    }
                    held = false
                    if (now < 0.4f) scope.launch { up.animateTo(0f, spring(0.75f, 250f)) }
                }
            }) {
                val d = density; val v = up.value
                drawRect(Color(0xFFFFDDB8)); drawRect(Color(0xFFC6E9FA).copy(alpha = v.coerceIn(0f, 1f)))
                if (!day && !held) {
                    val ax = (x + 74 * k) * d; val a = (low - 6 * k) * d; val b = (high + 10 * k) * d; val e = 13 * k * d
                    drawPath(Path().apply { moveTo(ax, a); lineTo(ax, b); moveTo(ax - e, b + e); lineTo(ax, b); lineTo(ax + e, b + e) }, LessonTheme.primary.copy(alpha = 0.7f), style = Stroke(5 * k * d, cap = StrokeCap.Round, join = StrokeJoin.Round))
                }
                val s = 1.275f * k * d * (if (held) 1.08f else if (day) 1f else 1 + 0.06f * pulse)
                withTransform({ translate(x * d, (low + (high - low) * v) * d); scale(s, s, Offset.Zero) }) { art.paint(this, WriteCel.art("sun"), 0f) }
                val full = size
                drawPath(Path().apply { moveTo(0f, full.height); lineTo(0f, full.height * 0.83f); cubicTo(full.width * 0.3f, full.height * 0.72f, full.width * 0.6f, full.height * 0.92f, full.width, full.height * 0.8f); lineTo(full.width, full.height); close() }, Color(0xFFB9DF9A))
            }
            if (day) {
                WritePicture("twins", twinsBox, 92 * k, Modifier.align(Alignment.TopStart).offset((w * 0.74f - 61.5f * k).dp, (h * 0.24f - 46 * k).dp).graphicsLayer { alpha = come.coerceIn(0f, 1f); scaleX = 0.2f + 0.8f * come; scaleY = scaleX })
                WriteBurst(Modifier.matchParentSize(), 170 * k)
            }
            Box(Modifier.align(Alignment.TopCenter).offset(y = (h * 0.75f - 70 * k).dp).fillMaxWidth().height((140 * k).dp).padding(horizontal = (12 * k).dp), contentAlignment = Alignment.Center) {
                WriteFirstLine(if (day) writePieces(page.joined) else page.hero?.word() ?: AnnotatedString(""), 84 * k, Modifier.fillMaxWidth())
            }
        }
        Box(Modifier.height((50 * k).dp)) { if (day) WriteSoundButton(page.button?.say.orEmpty(), page.button?.clip.orEmpty()) }
        Box(Modifier.alpha(if (day) 1f else 0f).then(if (day) Modifier else Modifier.clearAndSetSemantics { })) { JoinSays(page.small, page.big, k) }
    }
}

// ---- Which one?

/** By ear, by its picture, or by reading it: one of a few cards */
@Composable
fun WriteWhichStep(page: WriteFirstPage, modifier: Modifier = Modifier, onDone: () -> Unit) {
    val k = LessonTheme.scale(); val tablet = LessonTheme.isTablet(); val scope = rememberCoroutineScope(); val done by rememberUpdatedState(onDone); val rounds = page.rounds
    var round by remember { mutableIntStateOf(0) }; var solved by remember { mutableStateOf(false) }; val now = rounds[round]
    fun next() {
        scope.launch {
            WriteSounds.quiet(6_000)
            if (round == rounds.lastIndex) { done(); return@launch }
            solved = false; round++
            rounds[round].clip?.let { WriteSounds.say(it) }
        }
    }
    LaunchedEffect(Unit) { WriteSounds.say(page.line, rounds[0].clip.orEmpty()) }
    BoxWithConstraints(modifier.fillMaxSize()) {
        val h = maxHeight.value; val height = if (page.across == 1) min((if (tablet) 158 else 118) * k, (h - 330 * k) / 3) else if (page.across == 3) 124 * k else min(200 * k, h - 290 * k)
        Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy((14 * k).dp)) {
            WriteHeading(page.title)
            Rounds(round + if (solved) 1 else 0, rounds.size, k)
            now.clip?.let { HearAgain(it, k) }
            now.picture?.let { name -> Box(Modifier.fillMaxWidth().height(min(230 * k, h * 0.4f).dp).boardCard().padding((16 * k).dp), contentAlignment = Alignment.Center) { WordPicture(name, Modifier.fillMaxSize()) } }
            now.text?.let { text -> Box(Modifier.fillMaxWidth().height((134 * k).dp).boardCard().padding(horizontal = (12 * k).dp), contentAlignment = Alignment.Center) { WriteFirstLine(writePieces(text), 64 * k, Modifier.fillMaxWidth()) } }
            key(round) {
                WriteChoices(now.cards.indices.toList(), now.right, height, ::next, { solved = true; WriteSounds.say(now.after ?: now.clip ?: now.cards[now.right].clip.orEmpty()) }, page.across) { i, _ ->
                    val item = now.cards[i]
                    Column(Modifier.padding(horizontal = (4 * k).dp).semantics { contentDescription = item.note ?: item.bare }, horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy((6 * k).dp)) {
                        item.picture?.let { WordPicture(it, Modifier.height((height * if (item.note == null) 0.74f else 0.56f).dp)) }
                        if (item.text != null) WriteFirstLine(item.word(), 44 * k)
                        item.note?.let { Text(it, style = writeBold(20 * k)) }
                    }
                }
            }
        }
    }
}

// ---- 49: where is the cat?

private val room = Size(272f, 262f)
/** The room, and under its card the cat's own place */
private const val CAT_TALL = 386f
private val catHome = Offset(136f, 334f)
private val catSpots = listOf("on" to Offset(205f, 62f), "under" to Offset(205f, 178f), "in" to Offset(72f, 172f))

/** She says where; the child drags the cat up into the room, from below its card, or taps the place. The room is 272 by 262, and the cat's middle is what counts. */
@Composable
fun WriteCatStep(page: WriteFirstPage, modifier: Modifier = Modifier, onDone: () -> Unit) {
    val k = LessonTheme.scale(); val scope = rememberCoroutineScope(); val context = LocalContext.current; val art = remember { WriteArt.get(context) }; val done by rememberUpdatedState(onDone); val pulse = rememberPulse()
    val rounds = page.rounds; var round by remember { mutableIntStateOf(0) }; var solved by remember { mutableStateOf(false) }; var held by remember { mutableStateOf(false) }; var tries by remember { mutableIntStateOf(0) }
    val cat = remember { Animatable(catHome, Offset.VectorConverter) }; val now = rounds[round]
    fun back() { scope.launch { cat.animateTo(catHome, spring(0.7f, 195f)) } }
    fun put(place: String) {
        if (solved) return
        SoundEffectManager.tapHaptic()
        if (place != rounds[round].place) { WriteSounds.play(WriteSounds.Effect.Miss); WriteSounds.say("again", rounds[round].clip.orEmpty()); tries++; back(); return }
        solved = true; SoundEffectManager.playCorrectSound(); WriteSounds.say(rounds[round].clip.orEmpty())
    }
    LaunchedEffect(Unit) { WriteSounds.say(page.line, rounds[0].clip.orEmpty()) }
    LaunchedEffect(solved) {
        if (!solved) return@LaunchedEffect
        writeAfterVoice(1_900)
        if (round == rounds.lastIndex) { done(); return@LaunchedEffect }
        cat.snapTo(catHome); round++; WriteSounds.say(rounds[round].clip.orEmpty()); solved = false
    }
    WritePage(page.title, modifier) {
        Rounds(round + if (solved) 1 else 0, rounds.size, k)
        Row(Modifier.height((84 * k).dp), horizontalArrangement = Arrangement.spacedBy((14 * k).dp), verticalAlignment = Alignment.CenterVertically) {
            WriteArabic(writePieces(now.text.orEmpty()), 56 * k); WriteSoundButton(now.say.orEmpty(), now.clip.orEmpty())
        }
        BoxWithConstraints(
            Modifier.weight(1f, fill = false).aspectRatio(room.width / CAT_TALL)
                .clearAndSetSemantics { contentDescription = "The cat, a box and a table"; customActions = listOf("in" to "Put it in the box", "on" to "Put it on the table", "under" to "Put it under the table").map { (place, says) -> CustomAccessibilityAction(says) { put(place); true } } }
                .pointerInput(Unit) {
                    awaitEachGesture {
                        val down = awaitFirstDown(); down.consume()
                        if (solved) return@awaitEachGesture
                        val s = size.width / room.width; val from = down.position / s; val grip = cat.value - from; var at = from; var moved = false
                        if (grip.getDistance() < 62) { held = true; SoundEffectManager.tapHaptic() }
                        while (true) {
                            val change = awaitPointerEvent().changes.firstOrNull { it.id == down.id } ?: break
                            change.consume(); val finger = change.position / s
                            if ((change.position - down.position).getDistance() > 12 * density) moved = true
                            if (held) { at = Offset((finger.x + grip.x).coerceIn(20f, room.width - 20), (finger.y + grip.y).coerceIn(30f, CAT_TALL - 50)); val to = at; scope.launch { if (!solved) cat.snapTo(to) } } else at = finger
                            if (!change.pressed) break
                        }
                        val was = held; held = false
                        // A tap on a place sends it there; dragged, it must be let go near one
                        val near = catSpots.minBy { (it.second - at).getDistance() }
                        if ((moved || !was) && (near.second - at).getDistance() < 74 && (catHome - at).getDistance() > 40) put(near.first) else back()
                    }
                }
        ) {
            val s = maxWidth.value / room.width; val place = if (solved) now.place else ""
            Canvas(Modifier.fillMaxWidth().boardCard(Color(0xFFEAF6FC), Color(0xFFCFE3F1)).aspectRatio(room.width / room.height)) {
                scale(s * density, s * density, Offset.Zero) {
                    fun art(name: String, x: Float, y: Float, k: Float = 1f) = art.paint(this, WriteCel.art(name, x, y, k), 0f)
                    art("floor", -22f, 202f); art("box_back", 72f, 224f, 0.95f)
                    if (place == "in") art("kitty_box", 72f, 216f, 0.82f)
                    art("box_front", 72f, 224f, 0.95f)
                    if (place == "under") art("kitty", 205f, 222f, 0.8f)
                    art("table", 144f, 106f)
                    if (place == "on") art("kitty", 205f, 110f, 0.9f)
                }
                // Where it could go
                if (!solved) for ((name, at) in catSpots) {
                    val c = Offset(at.x, if (name == "in") 172f else at.y + 42) * (s * density); val r = Size(70 * s * density, 16 * s * density)
                    drawOval(LessonTheme.primary.copy(alpha = if (held) 0.7f else 0.25f), Offset(c.x - r.width / 2, c.y - r.height / 2), r, style = Stroke(2.5f * k * density, pathEffect = PathEffect.dashPathEffect(floatArrayOf(6.dp.toPx(), 6.dp.toPx()))))
                }
            }
            if (!solved) Canvas(Modifier.fillMaxSize().writeWiggle(tries)) {
                val g = s * density * (if (held) 1.06f else 1 + 0.03f * pulse); val c = cat.value * (s * density)
                val y = c.y + 45 * s * density
                withTransform({ translate(c.x, y); scale(g, g, Offset.Zero) }) { art.paint(this, WriteCel.art("kitty"), 0f) }
            } else catSpots.firstOrNull { it.first == place }?.second?.let { to -> WriteBurst(Modifier.offset((to.x * s - 120 * k).dp, (to.y * s - 120 * k).dp).size((240 * k).dp), 110 * k) }
        }
    }
}

// ---- Writing two words

/** One word, a finger's gap, then the next */
@Composable
fun WriteWordsStep(book: WriteBook, page: WriteFirstPage, ink: MutableMap<Int, List<List<Offset>>>, modifier: Modifier = Modifier, onDone: () -> Unit) {
    var at by remember { mutableIntStateOf(0) }; val names = remember { book.word(page.word).text.split(" ") }
    key(at) {
        val now = page.write[at]
        WriteJoinWholeStep(
            book, book.word(now.word), now.pen, modifier, now.last, page.title, { WriteTwoWords(names, at) }, listOf(if (at == 0) page.line else "49-gap", now.pen[0].clip(book)), if (at == 0) null else page.small to page.big, { id, lines -> ink[id] = lines }
        ) { if (at == page.write.lastIndex) onDone() else at++ }
    }
}

// ---- 50: the first sentence

/** Two words side by side, and what they say together */
@Composable
fun WriteSentenceStep(page: WriteFirstPage, modifier: Modifier = Modifier, onDone: () -> Unit) {
    val k = LessonTheme.scale(); val says = page.says.firstOrNull() ?: return; val reader = remember { WriteReader() }
    LaunchedEffect(Unit) { reader.read(page.line, says.words.map { it.clip.orEmpty() } + says.clip + says.meansClip, 1_000) }
    WritePage(page.title, modifier, 16f, next = { WriteContinue(ready = reader.finished, after = 300, onClick = onDone) }) {
        WriteMoonScene(Modifier.weight(1f, fill = false).fillMaxWidth().height((230 * k).dp).clip(RoundedCornerShape(LessonTheme.imageRadius)), 2.1f)
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy((14 * k).dp)) {
            // Read from the right
            for (i in listOf(1, 0)) {
                val w = says.words[i]; val on = reader.lit == i || (reader.lit ?: 0) > 1
                Column(
                    Modifier.weight(1f).writeCard(RoundedCornerShape(22.dp), if (on) Color(0xFFFFF9E6) else Color.White, if (on) WriteTheme.gold else LessonTheme.line, 5.dp).writeTap("Hear ${w.say}") { reader.tap(i, w.clip.orEmpty()) }.padding(start = (8 * k).dp, end = (8 * k).dp, bottom = (12 * k).dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(Modifier.height((78 * k).dp), contentAlignment = Alignment.Center) { WriteFirstLine(w.word(), 48 * k, Modifier.fillMaxWidth()) }
                    Text(w.say.orEmpty(), style = writeBold(18 * k, WriteTheme.soft))
                }
            }
        }
        WriteSoundButton(says.means, says.clip)
        JoinSays(page.small, page.big, k)
    }
}

/** The first word changes, and it is a new sentence. Continue comes once all three have been read. */
@Composable
fun WriteSwapStep(page: WriteFirstPage, modifier: Modifier = Modifier, onDone: () -> Unit) {
    val k = LessonTheme.scale(); val all = page.says; var at by remember { mutableIntStateOf(0) }; var seen by remember { mutableStateOf(setOf(0)) }; val now = all[at]
    LaunchedEffect(Unit) { WriteSounds.say(page.line) }
    WritePage(page.title, modifier, 18f, next = { WriteContinue(ready = seen.size == all.size, onClick = onDone) }) {
        Column(Modifier.fillMaxWidth().boardCard().padding((16 * k).dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy((10 * k).dp)) {
            key(at) {
                val come = remember { Animatable(if (seen.size == 1) 1f else 0.7f) }
                LaunchedEffect(Unit) { come.animateTo(1f, spring(0.6f, 320f)) }
                WordPicture(now.picture, Modifier.height((130 * k).dp).graphicsLayer { scaleX = come.value; scaleY = come.value })
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy((10 * k).dp), verticalAlignment = Alignment.CenterVertically) {
                    val shape = RoundedCornerShape((20 * k).dp)
                    Box(Modifier.weight(1f).height((86 * k).dp), contentAlignment = Alignment.Center) { WriteFirstLine(now.words[1].word(), 52 * k, Modifier.fillMaxWidth()) }
                    Box(Modifier.weight(1f).height((86 * k).dp).graphicsLayer { scaleX = come.value; scaleY = come.value }.background(LessonTheme.sky, shape).border(2.5.dp, LessonTheme.primary, shape).padding(horizontal = (8 * k).dp), contentAlignment = Alignment.Center) {
                        WriteFirstLine(now.words[0].word(LessonTheme.primary), 52 * k, Modifier.fillMaxWidth())
                    }
                }
            }
            WriteSoundButton(now.means, now.clip)
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy((12 * k).dp)) {
            for (i in all.indices.reversed()) Column(
                Modifier.weight(1f).joinCard(i == at).writeTap(all[i].words[0].say) {
                    SoundEffectManager.tapHaptic(); if (i != at) WriteSounds.play(WriteSounds.Effect.Snap)
                    seen = seen + i; at = i; WriteSounds.say(all[i].clip, all[i].meansClip)
                }.padding(start = (6 * k).dp, end = (6 * k).dp, top = (12 * k).dp, bottom = (4 * k).dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                WordPicture(all[i].picture, Modifier.height((56 * k).dp))
                Box(Modifier.height((54 * k).dp), contentAlignment = Alignment.Center) { WriteFirstLine(all[i].words[0].word(if (i == at) LessonTheme.primary else LessonTheme.ink), 34 * k, Modifier.fillMaxWidth()) }
            }
        }
    }
}

/** A finger slides under the words from the right: they light up as they are read, and the moon grows */
@Composable
fun WriteSlideStep(page: WriteFirstPage, modifier: Modifier = Modifier, onDone: () -> Unit) {
    val k = LessonTheme.scale(); val says = page.says.firstOrNull() ?: return; val pulse = rememberPulse()
    var far by remember { mutableFloatStateOf(0f) }; var said by remember { mutableIntStateOf(0) }; var held by remember { mutableStateOf(false) }; var read by remember { mutableStateOf(false) }; var told by remember { mutableStateOf(false) }
    val moon by animateFloatAsState(1.1f + 1.2f * far, spring(0.7f, 300f), label = "moon")
    /** Only onwards. Each word is said as the finger comes to it, and the whole sentence at its end. */
    fun slide(to: Float) {
        if (read) return
        far = max(far, to).coerceIn(0f, 1f)
        if (said == 0 && far > 0.03f) { said = 1; WriteSounds.say(says.words[0].clip.orEmpty()) }
        if (said == 1 && far > 0.54f) { said = 2; SoundEffectManager.tapHaptic(); WriteSounds.say(says.words[1].clip.orEmpty()) }
        if (far > 0.95f) { held = false; far = 1f; read = true; SoundEffectManager.tapHaptic(); WriteSounds.play(WriteSounds.Effect.Done) }
    }
    LaunchedEffect(Unit) { WriteSounds.say(page.line) }
    LaunchedEffect(read) { if (read) { WriteSounds.quiet(3_000); WriteSounds.say(says.clip, says.meansClip); told = true } }
    WritePage(page.title, modifier, 16f, next = { WriteContinue(ready = told, onClick = onDone) }) {
        BoxWithConstraints(Modifier.weight(1f, fill = false).fillMaxWidth().height((400 * k).dp).clip(RoundedCornerShape(LessonTheme.imageRadius)).clearAndSetSemantics { contentDescription = says.say; onClick("Read it") { slide(1f); true } }) {
            val w = maxWidth.value; val h = maxHeight.value; val edge = 26 * k; val long = w - 2 * edge
            WriteMoonScene(Modifier.fillMaxSize(), moon, 0.32f)
            Box(Modifier.align(Alignment.TopCenter).offset(y = (h * 0.7f - 60 * k).dp).fillMaxWidth().height((120 * k).dp).padding(horizontal = (12 * k).dp), contentAlignment = Alignment.Center) {
                WriteFirstLine(AnnotatedString(says.bare, SpanStyle(Color(0xFF8E9BD6))), 62 * k, Modifier.fillMaxWidth())
                WriteFirstLine(AnnotatedString(says.bare, SpanStyle(WriteTheme.gold)), 62 * k, Modifier.fillMaxWidth().drawWithContent {
                    val content = this; clipRect(left = size.width * (1 - min(1f, far * 1.04f)), top = -size.height, bottom = 2 * size.height) { content.drawContent() }
                })
            }
            Canvas(Modifier.fillMaxSize().pointerInput(w, h) {
                awaitEachGesture {
                    val down = awaitFirstDown(); down.consume(); val from = down.position / density
                    // Low on the card, and near where the last slide stopped
                    if (read || from.y < h * 0.5f || abs(from.x - (w - edge - long * far)) > 80 * k) return@awaitEachGesture
                    held = true; SoundEffectManager.tapHaptic()
                    while (true) {
                        val change = awaitPointerEvent().changes.firstOrNull { it.id == down.id } ?: break
                        change.consume()
                        if (!change.pressed) break
                        slide((w - edge - change.position.x / density) / long)
                    }
                    held = false
                }
            }) {
                val d = density; val y = (h - 30 * k) * d; val x = (w - edge - long * far) * d; val end = (w - edge) * d
                drawLine(Color.White.copy(alpha = 0.22f), Offset(edge * d, y), Offset(end, y), 8 * k * d, StrokeCap.Round)
                drawLine(WriteTheme.gold, Offset(x, y), Offset(end, y), 8 * k * d, StrokeCap.Round)
                if (!read && !held && far == 0f) {
                    val a = x - 58 * k * d; val e = 9 * k * d
                    drawPath(Path().apply { moveTo(a + 26 * k * d, y); lineTo(a, y); moveTo(a + e, y - e); lineTo(a, y); lineTo(a + e, y + e) }, Color.White, style = Stroke(4.5f * k * d, cap = StrokeCap.Round, join = StrokeJoin.Round))
                }
                val r = 17 * k * d * (if (held) 1.2f else if (read) 1f else 1 + 0.12f * pulse)
                drawCircle(WriteTheme.gold, r, Offset(x, y)); drawCircle(Color.White, r, Offset(x, y), style = Stroke(4 * k * d))
            }
            if (read) WriteBurst(Modifier.matchParentSize(), 180 * k)
        }
        WriteSoundButton(says.say, says.clip)
        JoinSays(page.small, page.big, k)
    }
}

/** A page of their notebook, with the letters as their own finger drew them. [words]: the words' letters, in reading order. */
@Composable
fun WriteKeepStep(page: WriteFirstPage, words: List<List<WriteJoinedShape>>, ink: Map<Int, List<List<Offset>>>, modifier: Modifier = Modifier, onDone: () -> Unit) {
    val k = LessonTheme.scale(); val says = page.says.firstOrNull() ?: return; val shown = remember { Animatable(0f) }
    LaunchedEffect(Unit) { WriteSounds.say(page.line, says.clip); shown.animateTo(1f, spring(0.6f, 130f)) }
    WritePage(page.title, modifier, 22f, next = { WriteContinue(onClick = onDone) }) {
        val shape = RoundedCornerShape((10 * k).dp)
        Box(Modifier.weight(1f, fill = false).padding(horizontal = (6 * k).dp).graphicsLayer { val v = shown.value; rotationZ = 7 - 9 * v; scaleX = 0.7f + 0.3f * v; scaleY = scaleX; alpha = v.coerceIn(0f, 1f) }, contentAlignment = Alignment.TopCenter) {
            Column(
                Modifier.fillMaxWidth().shadow(10.dp, shape).background(Color(0xFFFFFDF7), shape).border(2.dp, WriteTheme.paperLine, shape).padding((18 * k).dp),
                horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy((12 * k).dp)
            ) {
                WriteMoonScene(Modifier.weight(1f, fill = false).fillMaxWidth().height((200 * k).dp).clip(RoundedCornerShape((22 * k).dp)), 2.1f)
                Canvas(Modifier.fillMaxWidth().height((104 * k).dp).semantics { contentDescription = says.bare }) { own(words, ink) }
                Text(says.means, style = writeBold(19 * k, WriteTheme.soft))
            }
            Box(Modifier.offset(y = (-14 * k).dp).size((92 * k).dp, (28 * k).dp).background(Color(0xEBFBE7A8)))
        }
        WriteSoundButton(says.say, says.clip)
        JoinSays(page.small, page.big, k)
    }
}

private fun DrawScope.own(words: List<List<WriteJoinedShape>>, ink: Map<Int, List<List<Offset>>>) {
    val a = words.getOrNull(0)?.firstOrNull()?.box ?: return; val b = words.getOrNull(1)?.firstOrNull()?.box ?: return; val blue = Color(0xFF3E5BDB)
    // The first word on the right, a finger's gap, then the second, all on one line
    val gap = 90f; val second = b[2] - b[0]; val fit = WriteFit(listOf(0f, min(a[1], b[1]), second + gap + a[2] - a[0], max(a[3], b[3])), size, 4 * density)
    for ((word, dx) in listOf(words[0] to second + gap - a[0], words[1] to -b[0])) for (shape in word) writeOwn(shape, ink[shape.id].orEmpty(), fit, dx, blue)
}

/** A letter as their own finger drew it, [mine], or as it should be where a line is missing */
internal fun DrawScope.writeOwn(shape: WriteJoinedShape, mine: List<List<Offset>>, fit: WriteFit, dx: Float, colour: Color) {
    shape.strokes.forEachIndexed { i, stroke ->
        val line = WriteLine(stroke); val drawn = mine.getOrNull(i)?.takeIf { it.size > 5 }?.let { listOf(line.points.first()) + it + line.points.last() } ?: line.points
        val at = drawn.map { fit.point(Offset(it.x + dx, it.y)) }
        // Through the middle of each two points, so a quick finger's corners are round
        val path = Path().apply {
            moveTo(at[0].x, at[0].y)
            for (n in 1 until at.size) quadraticTo(at[n - 1].x, at[n - 1].y, (at[n - 1].x + at[n].x) / 2, (at[n - 1].y + at[n].y) / 2)
            lineTo(at.last().x, at.last().y)
        }
        drawPath(path, colour, style = Stroke(line.width * fit.scale * 0.8f, cap = StrokeCap.Round, join = StrokeJoin.Round))
    }
    for (d in shape.dots) writeDot(listOf(d[0] + dx, d[1], d[2]), fit, colour)
}
