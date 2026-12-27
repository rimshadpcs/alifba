package com.alifba.alifba.presenation.write

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.alifba.alifba.R
import com.alifba.alifba.ui_components.widgets.LessonCircleButton
import com.alifba.alifba.ui_components.widgets.LessonTheme
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin

/*
 * The top bar of a Write lesson: each unit has its own icon in the moon's place. In a lesson it moves along the line; in the unit's review chest it does something special with
 * each question (the frog leaves flowers, a friend joins the koi, flags light up, buds open, lanterns light, the train gets a wagon). The chests of units 7 to 9 have bars of
 * their own: WriteCatHeader, WriteEggHeader and WriteBalloonHeader. The plan: iosApp/write-letters/shapes/bars.py. iOS: WriteUnitBar.swift.
 */

enum class WriteBarPage { White, Coloured, Night }

/** [done]: steps done, [of] how many */
@Composable
fun WriteUnitHeader(unit: Int, done: Int, of: Int, chest: Boolean, page: WriteBarPage, showBack: Boolean, onBack: () -> Unit, onClose: () -> Unit) {
    val k = LessonTheme.scale(); val context = LocalContext.current; val art = remember { WriteArt.get(context) }; val calm = rememberCalm(); val balloon = if (unit == 9) rememberBalloon() else null
    val gone by animateFloatAsState(done.toFloat(), tween(500, easing = FastOutSlowInEasing), label = "bar"); val count = max(1, of)
    Row(Modifier.fillMaxWidth().padding(start = 20.dp, end = 20.dp, top = 12.dp, bottom = 8.dp), verticalAlignment = Alignment.CenterVertically) {
        LessonCircleButton(iconRes = R.drawable.backarrow, contentDescription = "Previous Segment", hidden = !showBack, onClick = onBack)
        Canvas(Modifier.weight(1f).padding(horizontal = 12.dp).height((44 * k).dp).semantics { contentDescription = "Lesson progress"; progressBarRangeInfo = ProgressBarRangeInfo(done / count.toFloat(), 0f..1f) }) {
            val s = min(size.width / 216, size.height / 40); val w = size.width / s
            withTransform({ translate(0f, size.height - 40 * s); scale(s, s, Offset.Zero) }) { WriteUnitBar(this, art, balloon, unit, gone, count, page, calm).draw(chest, w) }
        }
        LessonCircleButton(iconRes = R.drawable.close, contentDescription = "Cancel Session", onClick = onClose)
    }
}

/** In the plan's own numbers: a bar 216 wide and 40 high, its line at 33. A wing or an ear may stand out above it. */
private class WriteUnitBar(val d: DrawScope, val art: WriteArt, val balloon: ImageBitmap?, val unit: Int, val done: Float, val of: Int, val page: WriteBarPage, calm: Boolean) {
    private val y = 33f
    private val colours = longArrayOf(0xFF7DC25F, 0xFF6DB8E0, 0xFFF5A04A, 0xFF5A7BF6, 0xFFFFC93C, 0xFF6F7BD9, 0xFFA9D14B, 0xFFFFC93C, 0xFFFFC93C)
    private val flags = longArrayOf(0xFFFFC93C, 0xFF5A7BF6, 0xFF4FBF6B)
    private val track = when (page) { WriteBarPage.White -> LessonTheme.line; WriteBarPage.Coloured -> Color.White; WriteBarPage.Night -> Color.White.copy(alpha = 0.25f) }
    /** 0 on a step, 1 halfway to the next */
    private val hop = if (calm) 0f else abs(sin(done * PI.toFloat()))

    private fun line(a: Float, b: Float, colour: Color, width: Float = 6f, at: Float = y) = d.drawLine(colour, Offset(a, at), Offset(max(a, b), at), width, StrokeCap.Round)
    private fun post(x: Float, from: Float, to: Float, colour: Color, width: Float) = d.drawLine(colour, Offset(x, from), Offset(x, to), width, StrokeCap.Round)
    /** [flip]: the drawing looks left, and here everything goes right */
    private fun paint(name: String, x: Float, y: Float, k: Float, flip: Boolean = false, alpha: Float = 1f) = art.paint(d, WriteCel(WriteCel.Shape.Art(name), x, y, if (flip) -k else k, k, 0f, alpha), 0f)
    // It draws itself in the middle of the page
    private fun koi(id: Int, x: Float, y: Float, k: Float) = d.withTransform({ translate(x - size.width / 2, y - size.height / 2) }) { WriteStream.koi(this, id, 1, k, sin(done * 2 * PI.toFloat()) * 12) }

    fun draw(chest: Boolean, w: Float) {
        if (chest) return review(w)
        val x = 28 + done / of * (w - 56)
        line(4f, w - 4, track); line(4f, x, Color(colours[unit - 1])); icon(x)
    }

    /** The unit's icon, standing on the line at [x] */
    private fun icon(x: Float) {
        when (unit) {
            1 -> paint("frog", x, y - 10 - 6 * hop, 0.42f)
            2 -> koi(0, x, y - 13, 0.44f)
            3 -> paint("car_0", x, y - 13, 0.36f, true)
            4 -> { paint("dragon_0", x + 6, y - 6, 0.62f, true); paint("wings", x + 6, y - 6, 0.62f, true) }
            5 -> paint("firefly", x, y - 17, 0.48f)
            6 -> paint("engine_bar", x + 14, y - 9, 0.29f, true)
            7 -> d.withTransform({ translate(x + 8, 21f); scale(-1f, 1f, Offset.Zero) }) { WriteCat.draw(this, Offset.Zero, 2, 0.4f) }
            8 -> paint("egg", x, y - 19, 0.36f)
            else -> if (balloon != null) d.writeBalloon(balloon, Offset(x, 32f), 34f)
        }
    }

    /** How far question [i] is done, 0 to 1 */
    private fun part(i: Int) = (done - i).coerceIn(0f, 1f)

    private fun review(w: Float) {
        val side = if (unit == 1) 28f else 18f; val gap = (w - 2 * side) / of; val x = side + done * gap
        /** Halfway between two questions */
        fun mid(i: Int) = side + (i + 0.5f) * gap
        when (unit) {
            1 -> {
                for (i in 0..of) {
                    val p = side + i * gap; val r = min(14f, gap * 0.47f)
                    d.drawOval(Color(if (i < done + 0.5f) 0xFF6DB45C else 0xFFC9DFC4), Offset(p - r, y - 5.5f), Size(2 * r, 11f))
                    if (i < of && part(i) > 0) paint("lily", p, y - 2, 0.42f * part(i))
                }
                icon(x)
            }
            2 -> {
                line(4f, w - 4, if (page == WriteBarPage.White) Color(0xFFD5ECF8) else track, 12f); line(4f, x, Color(0xFF8ACAEB), 12f)
                // The newest friend swims last, and grows as it comes
                for (i in of downTo 1) if (part(i - 1) > 0) koi(i, x - 8 - i * 26, y - 10 + i % 2 * 3, 0.25f * part(i - 1))
                icon(x)
            }
            3 -> {
                line(4f, w - 4, Color(0xFFB9BFD0), 9f)
                d.drawLine(Color.White, Offset(8f, y), Offset(w - 6, y), 1.6f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(6f, 6f)))
                for (i in 0 until of) {
                    val p = mid(i); post(p, y - 4, y - 22, Color(0xFF8A5A33), 2f)
                    d.drawPath(Path().apply { moveTo(p + 1, y - 23); lineTo(p + 12, y - 19); lineTo(p + 1, y - 15); close() }, if (part(i) > 0.5f) Color(flags[i % 3]) else track)
                }
                icon(x)
            }
            4 -> {
                line(4f, w - 4, if (page == WriteBarPage.White) Color(0xFFCFE5C2) else track); line(4f, x, Color(0xFF7DC25F))
                for (i in 0 until of) {
                    val p = mid(i)
                    if (part(i) < 1) { post(p, y, y - 8, Color(0xFF7DC25F), 2.2f); d.drawCircle(Color(0xFFA9D79A), 3.2f, Offset(p, y - 10)) }
                    if (part(i) > 0) paint("flower_${i % 3}", p, y - 1, 0.3f * part(i))
                }
                paint("dragon_0", x + 5, 17f, 0.5f, true); paint("wings", x + 5, 17f, 0.5f, true)
            }
            5 -> {
                line(4f, w - 4, track); line(4f, x, WriteTheme.gold)
                for (i in 0 until of) {
                    val p = mid(i)
                    if (part(i) > 0) d.drawCircle(Color(0xFFFFD866), 13f, Offset(p, y - 14), 0.4f * part(i))
                    paint("lantern", p, y - 12, 0.38f, alpha = 0.4f + 0.6f * part(i))
                }
                icon(x)
            }
            6 -> {
                line(4f, w - 4, Color(0xFF8A90AD), 3f, y + 2)
                for (i in 0 until ((w - 10) / 12).toInt()) d.drawRoundRect(Color(0xFFA56B3C), Offset(6f + i * 12, y + 3), Size(5f, 4f), CornerRadius(1f))
                // The engine goes on by a wagon's length, and the next wagon rolls in behind the last
                val long = 27.5f; val head = 30 + done * long
                for (i in 0 until of) if (part(i) > 0) paint("wagon_${i % 2}", head - 26 - i * long, y - 6, 0.27f, true, part(i))
                paint("engine_bar", head, y - 6, 0.27f, true)
            }
            else -> { line(4f, w - 4, track); line(4f, x, Color(colours[unit - 1])); icon(x) }
        }
    }
}
