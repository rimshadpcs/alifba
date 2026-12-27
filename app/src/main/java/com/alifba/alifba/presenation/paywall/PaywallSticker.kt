package com.alifba.alifba.presenation.paywall

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import com.alifba.alifba.ui_components.widgets.LessonTheme
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.cos
import kotlin.math.sin

private val StickerInk = Color(0xFF16171D)

/**
 * The big word in the paywall picture's corner: "FREE!", "START TODAY", "YOURS FOREVER", "20% OFF".
 * White rounded letters with a thick black outline and a dropped black shadow, and a black tag
 * underneath. On first show a burst of light flashes, the letters pop in one by one, the tag slides
 * in, then the sticker breathes gently. [calm] (Reduce Motion) shows it still. iOS: PaywallSticker.swift.
 */
@Composable
fun PaywallSticker(word: String, tag: String, modifier: Modifier = Modifier, size: TextUnit = 46.sp, calm: Boolean = reduceMotion()) {
    val lines = word.split("\n")
    // Two-line words come out smaller, so they stay clear of the picture
    val letterSize = if (lines.size > 1) size * 0.62f else size
    val count = lines.sumOf { it.length }
    val letters = remember(word) { List(count) { Animatable(if (calm) 1f else 0f) } }
    val tagIn = remember(word, tag) { Animatable(if (calm) 1f else 0f) }
    val burst = remember(word) { Animatable(if (calm) 1f else 0f) }
    var breathing by remember(word) { mutableStateOf(false) }
    LaunchedEffect(word, tag) {
        if (calm) return@LaunchedEffect
        launch { delay(50); burst.animateTo(1f, tween(700, easing = FastOutSlowInEasing)) }
        letters.forEachIndexed { i, a ->
            launch { delay(180L + i * 80L); a.animateTo(1f, spring(dampingRatio = 0.5f, stiffness = Spring.StiffnessMediumLow)) }
        }
        launch { delay(850); tagIn.animateTo(1f, spring(dampingRatio = 0.55f, stiffness = Spring.StiffnessMediumLow)) }
        delay(1600)
        breathing = true
    }
    val loop = rememberInfiniteTransition(label = "breathe")
    val wave by loop.animateFloat(0f, 1f, infiniteRepeatable(tween(1100, easing = LinearEasing), RepeatMode.Reverse), label = "wave")
    val b = if (breathing) wave else 0f

    Column(
        modifier = modifier
            .graphicsLayer { rotationZ = -7f + 2f * b; scaleX = 1f + 0.04f * b; scaleY = 1f + 0.04f * b }
            .clearAndSetSemantics { contentDescription = "${word.replace('\n', ' ')}, $tag" },
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Burst(burst.value, calm)
            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy((-letterSize.value * 0.16f).dp)) {
                var index = 0
                lines.forEach { line ->
                    Row {
                        line.forEach { ch ->
                            val p = letters[index++].value
                            OutlinedLetter(
                                ch.toString(), letterSize,
                                Modifier.graphicsLayer {
                                    alpha = (p * 3f).coerceAtMost(1f)
                                    val s = p.coerceAtLeast(0.05f)
                                    scaleX = s; scaleY = s
                                    rotationZ = (1f - p) * -50f
                                    translationY = (1f - p) * 26.dp.toPx()
                                }
                            )
                        }
                    }
                }
            }
        }
        Text(
            tag,
            style = TextStyle(fontFamily = LessonTheme.font, fontWeight = FontWeight.Bold, fontSize = 14.sp, letterSpacing = 0.07.em, color = Color.White),
            modifier = Modifier
                .graphicsLayer {
                    val p = tagIn.value
                    alpha = (p * 3f).coerceAtMost(1f)
                    translationX = (1f - p) * 70.dp.toPx()
                    val s = 0.5f + 0.5f * p
                    scaleX = s; scaleY = s
                }
                .background(StickerInk, CircleShape)
                .padding(horizontal = 14.dp, vertical = 5.dp)
        )
    }
}

/** One letter: white, with a thick black outline (the letter drawn black around it) and a black shadow */
@Composable
private fun OutlinedLetter(letter: String, size: TextUnit, modifier: Modifier) {
    val density = LocalDensity.current
    val width: Dp = with(density) { (size.toPx() * 0.11f).toDp() }
    val style = TextStyle(fontFamily = LessonTheme.font, fontWeight = FontWeight.Bold, fontSize = size, lineHeight = size)
    Box(modifier.padding(horizontal = width * 0.6f)) {
        for (shadow in listOf(true, false)) {
            for (i in 0 until 16) {
                val a = i / 16.0 * 2 * Math.PI
                Text(
                    letter, style = style.copy(color = StickerInk),
                    modifier = Modifier.graphicsLayer {
                        translationX = (cos(a) * width.toPx()).toFloat()
                        translationY = (sin(a) * width.toPx()).toFloat() + if (shadow) size.toPx() * 0.11f else 0f
                    }
                )
            }
        }
        Text(letter, style = style.copy(color = Color.White))
    }
}

/** White rays that flash out from behind the letters once */
@Composable
private fun Burst(p: Float, calm: Boolean) {
    if (calm || p <= 0f || p >= 1f) {
        Box(Modifier.size(1.dp))
        return
    }
    Canvas(
        Modifier
            .size(220.dp)
            .graphicsLayer {
                val s = 0.1f + 1.5f * p
                scaleX = s; scaleY = s
                rotationZ = 25f * p
                alpha = 1f - p
                transformOrigin = TransformOrigin.Center
            }
    ) {
        val c = center
        val r = size.minDimension / 2f
        val path = Path()
        for (i in 0 until 16) {
            val a = i / 16.0 * 2 * Math.PI
            val w = Math.PI / 16 * 0.45
            path.moveTo(c.x, c.y)
            path.lineTo(c.x + (r * cos(a - w)).toFloat(), c.y + (r * sin(a - w)).toFloat())
            path.lineTo(c.x + (r * cos(a + w)).toFloat(), c.y + (r * sin(a + w)).toFloat())
            path.close()
        }
        drawPath(path, Brush.radialGradient(listOf(Color.White.copy(alpha = 0.95f), Color.Transparent), center = c, radius = r))
    }
}

/** Fades and lifts a part of the paywall into place, in turn after the sticker */
fun Modifier.paywallRise(shown: Boolean, delayMillis: Int): Modifier = composed {
    val calm = reduceMotion()
    val p = remember { Animatable(if (shown && calm) 1f else 0f) }
    LaunchedEffect(shown) {
        if (shown) {
            if (calm) p.snapTo(1f) else { delay(delayMillis.toLong()); p.animateTo(1f, tween(450, easing = FastOutSlowInEasing)) }
        }
    }
    graphicsLayer {
        alpha = p.value
        translationY = (1f - p.value) * 22.dp.toPx()
    }
}

