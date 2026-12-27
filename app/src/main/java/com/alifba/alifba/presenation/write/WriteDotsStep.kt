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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChange
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import com.alifba.alifba.ui_components.widgets.LessonTheme
import com.alifba.alifba.ui_components.widgets.buttons.SoundEffectManager
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/** How near a place a piece must be let go, and how far dots must be pulled to come off, in dp */
private const val SNAP = 60f
private const val OFF = 66f

/**
 * Dot detective, for letters whose family differs only by its dots: drag the right dots to the right place. A letter with no
 * dots starts with its sibling's, to be taken away. iOS: WriteDotsStep.swift.
 */
@Composable
fun WriteDotsStep(letter: WriteLetter, modifier: Modifier = Modifier, onDone: () -> Unit) {
    val game = letter.detective ?: return
    val k = LessonTheme.scale(); val context = LocalContext.current; val scope = rememberCoroutineScope(); val density = LocalDensity.current.density
    val done by rememberUpdatedState(onDone)
    var held by remember { mutableStateOf<Int?>(null) }
    var missed by remember { mutableStateOf<String?>(null) }
    var solved by remember { mutableStateOf(false) }
    var board by remember { mutableStateOf<LayoutCoordinates?>(null) }
    val drag = remember { Animatable(Offset.Zero, Offset.VectorConverter) }
    val calm = rememberCalm()
    val pulse by rememberInfiniteTransition(label = "pulse").animateFloat(0f, if (calm) 0f else 1f, infiniteRepeatable(tween(600, easing = FastOutSlowInEasing), RepeatMode.Reverse), label = "pulse")
    fun fit(size: Size) = WriteFit(game.box, size, 22 * k * density, 1.1f * k * density)
    fun solve() {
        if (solved) return
        solved = true
        SoundEffectManager.tapHaptic(); WriteSounds.play(WriteSounds.Effect.Done); WriteSounds.say(letter.letterClip)
    }
    LaunchedEffect(Unit) { WriteSounds.say(letter.clip("make")) }
    LaunchedEffect(solved) { if (solved) { delay(600); done() } }
    LaunchedEffect(missed) { if (missed != null) { delay(700); missed = null } }

    /** Follows one finger from its first touch; [onEnd] gets how far it went and where it was, inside this piece */
    fun Modifier.pull(id: Int, onEnd: (Offset, Offset) -> Unit) = pointerInput(id) {
        awaitEachGesture {
            val down = awaitFirstDown()
            if (solved || (held != null && held != id)) return@awaitEachGesture
            down.consume()
            held = id
            SoundEffectManager.tapHaptic()
            var far = Offset.Zero; var at = down.position
            scope.launch { drag.snapTo(Offset.Zero) }
            while (true) {
                val change = awaitPointerEvent().changes.firstOrNull { it.id == down.id } ?: break
                far += change.positionChange(); at = change.position
                change.consume()
                scope.launch { drag.snapTo(far) }
                if (!change.pressed) break
            }
            onEnd(far, at)
        }
    }
    fun home(id: Int) { scope.launch { drag.animateTo(Offset.Zero, spring(0.72f, 250f)); if (held == id) held = null } }

    val help = when {
        game.answer == null -> if (game.extraDots.size > 1) "Take the dots away" else "Take the dot away"
        game.pieces.size > 1 -> "Drag the right dots to the right place"
        letter.dots.size > 1 -> "Drag the dots to the right place"
        else -> "Drag the dot to the right place"
    }
    Column(modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy((14 * k).dp)) {
        WriteHeading("Make ${letter.name}", help)
        Box(
            Modifier.weight(1f, fill = false).fillMaxWidth().heightIn(max = (406 * k).dp).zIndex(if (game.answer == null) 2f else 0f)
                .writeCard(RoundedCornerShape(LessonTheme.imageRadius), WriteTheme.paper, WriteTheme.paperLine, 6.dp).onGloballyPositioned { board = it }
        ) {
            Canvas(Modifier.fillMaxSize()) {
                val f = fit(size)
                letter.lines.forEach { writeStroke(it, it.length, f, LessonTheme.ink) }
                if (solved) letter.dots.forEach { writeDot(it, f, LessonTheme.ink) }
                else if (game.answer != null) game.slots.forEach { slot ->
                    val r = 42 * f.scale * (if (held != null) 1 + 0.14f * pulse else 1f)
                    drawCircle(Color.White, r, f.point(slot.at))
                    drawCircle(if (missed == slot.id) LessonTheme.wrong else Color(0xFFC9BA9C), r, f.point(slot.at), style = Stroke(3.dp.toPx(), pathEffect = PathEffect.dashPathEffect(floatArrayOf(6.dp.toPx(), 6.dp.toPx()))))
                }
            }
            if (game.answer == null && !solved) BoxWithConstraints(Modifier.fillMaxSize()) {
                // The sibling's dots, pulled off or tapped away
                val f = fit(Size(maxWidth.value * density, maxHeight.value * density)); val r = game.extraDots[0][2]
                val area = Rect(game.extraDots.minOf { it[0] } - r, game.extraDots.minOf { it[1] } - r, game.extraDots.maxOf { it[0] } + r, game.extraDots.maxOf { it[1] } + r)
                val room = 24 * k; val corner = f.point(area.topLeft)
                Canvas(
                    Modifier.offset((corner.x / density - room).dp, (corner.y / density - room).dp).size((area.width * f.scale / density + 2 * room).dp, (area.height * f.scale / density + 2 * room).dp)
                        .graphicsLayer { translationX = if (held == 0) drag.value.x else 0f; translationY = if (held == 0) drag.value.y else 0f; val g = if (held == null) 1 + 0.1f * pulse else 1f; scaleX = g; scaleY = g }
                        .semantics { contentDescription = if (game.extraDots.size > 1) "Dots. Take them away" else "Dot. Take it away"; onClick { solve(); true } }
                        .pull(0) { far, _ -> if (far.getDistance() < 8 * density || far.getDistance() > OFF * k * density) solve() else home(0) }
                ) { game.extraDots.forEach { d -> drawCircle(LessonTheme.primary, d[2] * f.scale, Offset((d[0] - area.left) * f.scale + room * density, (d[1] - area.top) * f.scale + room * density)) } }
            }
            if (solved) WriteBurst(Modifier.matchParentSize(), 150 * k)
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy((14 * k).dp, Alignment.CenterHorizontally), verticalAlignment = Alignment.CenterVertically) {
            for (m in game.family) Row(Modifier.weight(1f, fill = false), verticalAlignment = Alignment.CenterVertically) {
                WriteArabic(m.letter, 30 * k, if (m.letter == letter.letter) LessonTheme.primary else Color(0xFFB9A57C))
                Text(m.label, Modifier.padding(start = (6 * k).dp), style = writeBold((if (game.family.size > 2) 14 else 15) * k, Color(0xFF8A744A)).copy(lineHeight = (17 * k).sp), maxLines = 3)
            }
        }
        if (game.answer != null) Row(Modifier.height((84 * k).dp).graphicsLayer { alpha = if (solved) 0f else 1f }.zIndex(3f), horizontalArrangement = Arrangement.spacedBy((22 * k).dp), verticalAlignment = Alignment.CenterVertically) {
            for (n in game.pieces) {
                var place by remember { mutableStateOf<LayoutCoordinates?>(null) }
                Box(
                    Modifier.zIndex(if (held == n) 1f else 0f).size((78 * k).dp, (72 * k).dp).onGloballyPositioned { place = it }
                        .semantics { contentDescription = if (n == 1) "One dot" else "$n dots"; onClick { if (n == letter.dots.size) solve(); true } }
                        .pull(n) { _, at ->
                            val b = board; val p = place
                            val near = if (b == null || p == null) null else {
                                val on = b.localPositionOf(p, at); val f = fit(Size(b.size.width.toFloat(), b.size.height.toFloat()))
                                game.slots.map { it.id to (f.point(it.at) - on).getDistance() }.minByOrNull { it.second }?.takeIf { it.second < SNAP * k * density }
                            }
                            if (near != null && near.first == game.answer && n == letter.dots.size) { held = null; solve() } else {
                                if (near != null) { missed = near.first; SoundEffectManager.tapHaptic(); WriteSounds.play(WriteSounds.Effect.Miss) }
                                home(n)
                            }
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        Modifier.graphicsLayer { if (held == n) { translationX = drag.value.x; translationY = drag.value.y; scaleX = 1.1f; scaleY = 1.1f } },
                        horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(1.dp)
                    ) {
                        val d = (if (n == 1) 50 else if (n == 2) 36 else 31) * k
                        if (n == 3) PieceDot(d)
                        Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) { PieceDot(d); if (n > 1) PieceDot(d) }
                    }
                }
            }
        }
        Spacer(Modifier.height((16 * k).dp))
    }
}

@Composable
private fun PieceDot(d: Float) = Box(Modifier.size(d.dp).drawBehind { drawCircle(LessonTheme.primaryEdge, size.width / 2, center + Offset(0f, 4.dp.toPx())) }.background(LessonTheme.primary, CircleShape))
