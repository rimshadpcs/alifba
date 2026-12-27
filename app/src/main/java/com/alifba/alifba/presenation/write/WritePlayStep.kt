package com.alifba.alifba.presenation.write

import android.content.Context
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
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.MutableFloatState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.unit.dp
import com.alifba.alifba.ui_components.widgets.LessonTheme
import com.alifba.alifba.ui_components.widgets.buttons.SoundEffectManager
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlin.math.max
import kotlin.math.min

/*
 * The page for the five games of WritePlay.kt: it draws the scene from write_plays.json (iosApp/write-letters/shapes/plays_art.py), puts the letters' tags over it, and passes
 * the finger on. iOS: WritePlayStep.swift.
 */

/** "Catch every ب", the button that says it, how many so far, and what to look for */
@Composable
fun WriteHuntHeader(hunt: WriteHunt, verb: String, count: String, dark: Boolean = false) {
    val k = LessonTheme.scale()
    // "Catch every long sound" is the longest, and has to fit a narrow phone
    val big = if (hunt is WriteHunt.Sounds) 24 * k else 28 * k
    Column(verticalArrangement = Arrangement.spacedBy((6 * k).dp)) {
        Row(Modifier.fillMaxWidth().height((60 * k).dp).padding(horizontal = LessonTheme.margin), verticalAlignment = Alignment.CenterVertically) {
            Text(verb, style = writeBold(big, if (dark) Color.White else LessonTheme.ink))
            WriteHuntSign(hunt, k, if (hunt is WriteHunt.Sounds) Modifier else Modifier.weight(1f), if (dark) WriteTheme.gold else LessonTheme.primary)
            // Three different sounds have no one name to say
            if (hunt is WriteHunt.Sounds) Text("sound", Modifier.padding(start = (10 * k).dp), style = writeBold(big, if (dark) Color.White else LessonTheme.ink), maxLines = 1) else WriteSoundButton(hunt.button, hunt.clip("name"))
        }
        Row(Modifier.fillMaxWidth().padding(horizontal = LessonTheme.margin), horizontalArrangement = Arrangement.spacedBy((8 * k).dp), verticalAlignment = Alignment.CenterVertically) {
            Text(count, Modifier.background(LessonTheme.sky, RoundedCornerShape((12 * k).dp)).padding(horizontal = (12 * k).dp, vertical = (5 * k).dp), style = writeBold(16 * k, LessonTheme.primaryEdge), maxLines = 1)
            Spacer(Modifier.weight(1f))
            hunt.look?.let {
                Text(it, Modifier.weight(1f, fill = false).background(Color.White, RoundedCornerShape((14 * k).dp)).border(2.dp, LessonTheme.line, RoundedCornerShape((14 * k).dp)).padding(horizontal = (10 * k).dp, vertical = (5 * k).dp), style = writeBold(14 * k))
            }
        }
    }
}

/** [opening]: said as the page opens */
@Composable
fun WritePlayStep(kind: WritePlayKind, hunt: WriteHunt, opening: String, modifier: Modifier = Modifier, onDone: () -> Unit) {
    val k = LessonTheme.scale(); val calm = rememberCalm(); val play = remember { WritePlay.make(kind, hunt, calm) }; val clock = remember { mutableFloatStateOf(0f) }
    Column(modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy((6 * k).dp)) {
        // The clock is read here too, so the count keeps up with the game
        WriteHuntHeader(hunt, kind.verb, "${clock.floatValue.let { play.count }} of ${WritePlay.NEED} ${kind.counted}", kind.dark)
        WriteStageView(play, clock, hunt.wide, opening, Modifier.weight(1f), onDone) { t ->
            (play as? WriteCarsPlay)?.let { cars -> AwayButton(clock.floatValue.let { cars.pressed > 0 }, t.s, Modifier.offset(t.x(cars.button.x - 84), t.y(cars.button.y - 25))) { cars.driveAway() } }
            (play as? WriteBellsPlay)?.let { bells ->
                for (n in clock.floatValue.let { bells.notes }) key(n.id) { Text("n", Modifier.offset(t.x(n.at.x - 8), t.y(n.at.y - 14)).clearAndSetSemantics { }, style = writeBold(n.size * t.s, Color(0xFFF2862E).copy(alpha = n.alpha))) }
            }
        }
    }
}

/** The stage on this screen: [s] dp for one of its own numbers, [side] dp from the page's edge to where it starts */
class WriteStageAt(val s: Float, private val side: Float) { fun x(v: Float) = (side + v * s).dp; fun y(v: Float) = (v * s).dp }

/**
 * A play's stage under its page's header: it runs the clock, draws the scene, passes the finger on, and does what the play tells. [clock]: the game's own; what is drawn follows it.
 * [wide]: two letters need a bigger tag. [opening]: said as the page opens, and [then] after it. [extra]: what stands between the scene and the letters' tags.
 */
@Composable
internal fun WriteStageView(play: WritePlay, clock: MutableFloatState, wide: Boolean, opening: String, modifier: Modifier = Modifier, onDone: () -> Unit, then: String = "", extra: @Composable BoxScope.(WriteStageAt) -> Unit = {}) {
    val scope = rememberCoroutineScope(); val context = LocalContext.current; val screen = LocalConfiguration.current.screenWidthDp
    val done by rememberUpdatedState(onDone)
    val art = remember { WriteArt.get(context) }
    var now by clock
    var bursts by remember { mutableStateOf(emptyList<Pair<Int, Offset>>()) }

    fun hear(e: WritePlay.Event) {
        when (e) {
            is WritePlay.Event.Right -> {
                SoundEffectManager.tapHaptic(); WriteSounds.play(WriteSounds.Effect.Pop); if (e.clip.isNotEmpty()) WriteSounds.say(e.clip)
                val b = play.count to e.at; bursts = bursts + b
                scope.launch { delay(850); bursts = bursts - b }
            }
            WritePlay.Event.Wrong -> { SoundEffectManager.tapHaptic(); WriteSounds.play(WriteSounds.Effect.Miss) }
            WritePlay.Event.Touch -> SoundEffectManager.tapHaptic()
            is WritePlay.Event.Sound -> WriteSounds.play(e.effect)
            is WritePlay.Event.Say -> WriteSounds.say(*e.clips.toTypedArray())
            WritePlay.Event.Done -> done()
        }
    }

    BoxWithConstraints(modifier.fillMaxWidth()) {
        // As wide as fits, but never under 430 tall in the stage's own numbers, so a garage or a pond has room on a small phone. s: dp for one of them.
        val w = maxWidth.value; val h = maxHeight.value; val s = max(0.01f, min(w / WritePlay.WIDTH, h / 430)); val side = (w - WritePlay.WIDTH * s) / 2; val over = side + max(0f, (screen - w) / 2)
        remember(w, h) { play.fit(h / s, -over / s, WritePlay.WIDTH + over / s) }
        LaunchedEffect(Unit) {
            WriteSounds.say(opening, then)
            var last = 0L
            while (true) withFrameNanos { frame ->
                play.tick(if (last == 0L) 0f else ((frame - last) / 1e9f).coerceAtMost(0.05f)); last = frame
                now = play.clock
                play.take().forEach(::hear)
            }
        }
        Box(Modifier.fillMaxSize().pointerInput(w, h) {
            fun at(p: Offset) = Offset((p.x / density - side) / s, p.y / density / s)
            awaitEachGesture {
                val first = awaitFirstDown(); first.consume(); play.press(at(first.position))
                var p = first.position
                while (true) {
                    val change = awaitPointerEvent().changes.firstOrNull { it.id == first.id } ?: break
                    p = change.position; change.consume()
                    if (!change.pressed) break
                    play.drag(at(p))
                }
                play.lift(at(p))
            }
        }) {
            // Not clipped: it runs on to the sides of a wide screen and down behind the navigation bar
            Canvas(Modifier.fillMaxSize()) {
                now.let { stage(s * density, side * density) { for (cel in play.cels()) art.paint(this, cel, play.h) } }
            }
            extra(WriteStageAt(s, side))
            for (t in now.let { play.tags() }) key(t.id) { Tag(t, s, side, wide) { play.choose(t.id) } }
            for ((id, at) in bursts) key("burst$id") { WriteBurst(Modifier.offset((side + (at.x - 65) * s).dp, ((at.y - 65) * s).dp).size((130 * s).dp), 52 * s) }
            Canvas(Modifier.fillMaxSize()) {
                now.let { stage(s * density, side * density) { for (cel in play.top()) art.paint(this, cel, play.h) } }
                now.let { play.hand?.let { (at, alpha) -> stage(s * density, side * density) { art.paint(this, WriteCel.art("hand", at.x, at.y, alpha = alpha), play.h) } } }
            }
        }
    }
}

internal inline fun DrawScope.stage(s: Float, x: Float, crossinline draw: DrawScope.() -> Unit) = withTransform({ translate(x, 0f); scale(s, s, Offset.Zero) }) { draw() }

@Composable
private fun Tag(t: WriteTag, s: Float, side: Float, wide: Boolean, onClick: () -> Unit) {
    // Laid out at one size and scaled, so the letter isn't measured again at each step
    val r = 18 * s; val ring = when (t.ring) { 1 -> LessonTheme.correct; -1 -> LessonTheme.wrong; else -> Color.White }
    Box(
        Modifier.size((r * 2).dp)
            .graphicsLayer { translationX = (side + t.x * s - r) * density; translationY = (t.y * s - r) * density; scaleX = t.r / 18 * if (wide && !t.plain) 1.28f else 1f; scaleY = scaleX; alpha = t.alpha }
            .then(if (t.plain) Modifier else Modifier.background(Color.White, CircleShape).border((3.5f * s).dp, ring, CircleShape))
            .clearAndSetSemantics { if (t.id >= 0) { contentDescription = t.letter; onClick { onClick(); true } } },
        contentAlignment = Alignment.Center
    ) { if (t.plain) WriteArabic(t.letter, 25 * s, LessonTheme.ink) else WriteDiscLetter(t.letter, "", 22.5f * s, 14.4f * s, LessonTheme.ink) }
}

/** Only its look: the stage hears the finger. TalkBack presses it here. */
@Composable
private fun AwayButton(down: Boolean, s: Float, modifier: Modifier, onClick: () -> Unit) {
    val shape = RoundedCornerShape((20 * s).dp)
    Box(modifier.size((168 * s).dp, (56 * s).dp).clearAndSetSemantics { contentDescription = "Drive away"; onClick { onClick(); true } }) {
        Box(Modifier.offset(y = (6 * s).dp).size((168 * s).dp, (50 * s).dp).background(LessonTheme.primaryEdge, shape))
        Row(
            Modifier.offset(y = (if (down) 5 * s else 0f).dp).size((168 * s).dp, (50 * s).dp).background(LessonTheme.primary, shape),
            horizontalArrangement = Arrangement.spacedBy((6 * s).dp, Alignment.CenterHorizontally), verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, null, Modifier.size((26 * s).dp), tint = Color.White)
            Text("Drive away", style = writeBold(20 * s, Color.White), maxLines = 1)
        }
    }
}

/** The pictures of the play pages, as paths */
class WriteArt(json: String) {
    /** [d]: a path of M, L, C and Z only. Colours are AARRGGBB, or none. */
    class Piece(val d: String, val fill: Color?, val line: Color?, val width: Float) {
        val path by lazy { Path().also { p -> commands(d) { c, n -> when (c) { 'M' -> p.moveTo(n[0], n[1]); 'L' -> p.lineTo(n[0], n[1]); 'C' -> p.cubicTo(n[0], n[1], n[2], n[3], n[4], n[5]); 'Z' -> p.close() } } } }
        val stroke by lazy { Stroke(width, cap = StrokeCap.Round, join = StrokeJoin.Round) }
    }

    val book: Map<String, List<Piece>> = Json.parseToJsonElement(json).jsonObject.getValue("art").jsonObject.mapValues { (_, pieces) ->
        pieces.jsonArray.map { p -> p.jsonArray.map { it.jsonPrimitive.content }.let { (d, fill, line, width) -> Piece(d, colour(fill), colour(line), width.toFloat()) } }
    }

    private fun draw(s: DrawScope, name: String, alpha: Float = 1f) {
        for (p in book[name].orEmpty()) {
            if (p.fill != null) s.drawPath(p.path, p.fill, alpha)
            if (p.line != null) s.drawPath(p.path, p.line, alpha, p.stroke)
        }
    }

    fun paint(s: DrawScope, cel: WriteCel, h: Float) {
        if (cel.alpha <= 0) return
        val alpha = min(1f, cel.alpha)
        when (val shape = cel.shape) {
            is WriteCel.Shape.Art -> {
                val art: DrawScope.() -> Unit = { withTransform({ translate(cel.x, cel.y); if (cel.turn != 0f) rotate(cel.turn, Offset.Zero); scale(cel.sx, cel.sy, Offset.Zero) }) { draw(this, shape.name, alpha) } }
                if (cel.clip != null) s.clipRect(cel.clip.left, cel.clip.top, cel.clip.right, cel.clip.bottom) { art() } else s.art()
            }
            is WriteCel.Shape.Dot -> s.drawCircle(Color(shape.colour), shape.r, Offset(cel.x, cel.y), alpha)
            is WriteCel.Shape.Line -> s.drawPath(Path().apply { moveTo(cel.x, cel.y); quadraticTo(shape.bend.x, shape.bend.y, shape.to.x, shape.to.y) }, Color(shape.colour), alpha, Stroke(shape.width, cap = StrokeCap.Round))
            is WriteCel.Shape.Lit -> if (shape.r > 1) {
                // The daytime picture on a layer of its own, kept only where the light falls
                val at = Offset(cel.x, cel.y); val r = shape.r; val box = Rect(at, r)
                s.clipRect(box.left, box.top, box.right, box.bottom) {
                    drawContext.canvas.saveLayer(box, Paint())
                    translate(0f, h) { draw(this, shape.name) }
                    drawRect(Brush.radialGradient(0f to Color.White, 0.72f to Color.White, 1f to Color.Transparent, center = at, radius = r), box.topLeft, box.size, blendMode = BlendMode.DstIn)
                    drawContext.canvas.restore()
                }
            }
        }
    }

    companion object {
        private var art: WriteArt? = null
        fun get(context: Context) = art ?: WriteArt(context.applicationContext.assets.open("write/write_plays.json").bufferedReader().use { it.readText() }).also { art = it }

        fun colour(hex: String) = if (hex.length == 8) Color(hex.toLong(16)) else null

        /** Each command with its numbers */
        fun commands(d: String, each: (Char, FloatArray) -> Unit) {
            var i = 0
            while (i < d.length) {
                val c = d[i]; var j = i + 1
                while (j < d.length && !d[j].isLetter()) j++
                each(c, d.substring(i + 1, j).split(' ').filter { it.isNotEmpty() }.map { it.toFloat() }.toFloatArray()); i = j
            }
        }
    }
}
