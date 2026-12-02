package com.alifba.alifba.ui_components.widgets

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private val raysGold = Color(0xFFE8B33A)
private val raysLight = Color(0xFFFFE7A0)

/**
 * The sun beams behind every badge and stamp the child earns: a soft gold glow with 12 rays of light turning slowly
 * round it. Size it with [modifier] (the beams reach its edge) and put the badge on top. iOS: BadgeRays.
 */
@Composable
fun BadgeRays(modifier: Modifier = Modifier, turnMillis: Int = 14000) {
    val spin by rememberInfiniteTransition(label = "badgeRays").animateFloat(0f, 360f, infiniteRepeatable(tween(turnMillis, easing = LinearEasing)), label = "badgeRaysSpin")
    Canvas(modifier.rotate(spin)) {
        val c = center
        val r = size.minDimension / 2f
        drawCircle(Brush.radialGradient(0f to raysGold.copy(alpha = 0.55f), 1f to Color.Transparent, center = c, radius = r), r, c)
        for (k in 0 until 12) {
            val a0 = (k * 30f) * (PI.toFloat() / 180f)
            val a1 = a0 + 12f * (PI.toFloat() / 180f)
            val ray = Path().apply {
                moveTo(c.x, c.y)
                lineTo(c.x + cos(a0) * r, c.y + sin(a0) * r)
                lineTo(c.x + cos(a1) * r, c.y + sin(a1) * r)
                close()
            }
            drawPath(ray, Brush.radialGradient(0f to raysLight.copy(alpha = 0.7f), 1f to Color.Transparent, center = c, radius = r))
        }
    }
}
