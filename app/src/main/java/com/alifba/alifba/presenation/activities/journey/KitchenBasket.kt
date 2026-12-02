package com.alifba.alifba.presenation.activities.journey

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

// ---------------------------------------------------------------------------------------------
// The Sunnah kitchen's basket and tray: what a drag step hands over waits in one
// ---------------------------------------------------------------------------------------------

/** A thing that goes in the basket: an ingredient from the pantry (not a finished dish), or the honey dipper */
internal fun inBasket(sprite: String): Boolean = sprite.startsWith("food_") || sprite == "honey_dipper"

/**
 * Where a food's body is in its picture, top and bottom, as shares of it (the pictures leave room round it, and have a
 * shadow under it), so each sits in the basket with only its base inside. Measured from the bundled pictures.
 * iOS: basketBody.
 */
private fun basketBody(sprite: String): Pair<Float, Float> = when (sprite) {
    "food_cucumber" -> 0.445f to 0.724f
    "food_gourd" -> 0.203f to 0.885f
    "food_onion" -> 0.182f to 0.812f
    "food_dates" -> 0.38f to 0.77f
    "food_date" -> 0.32f to 0.84f
    "food_cucumber_slices" -> 0.47f to 0.84f
    "food_barley", "food_lentils" -> 0.37f to 0.86f
    "food_milk", "food_water" -> 0.25f to 0.88f
    "food_honey" -> 0.33f to 0.86f
    "food_salt" -> 0.29f to 0.86f
    "food_candy" -> 0.38f to 0.73f
    "food_bread_pieces" -> 0.49f to 0.82f
    "food_gourd_pieces" -> 0.49f to 0.81f
    "food_meat" -> 0.36f to 0.74f
    "food_bread" -> 0.35f to 0.82f
    "food_onion_chopped" -> 0.54f to 0.76f
    "honey_dipper" -> 0.09f to 0.91f
    "dish_talbina", "dish_broth" -> 0.22f to 0.86f
    "dish_guest_meal" -> 0.42f to 0.82f
    else -> 0.3f to 0.86f
}

/**
 * A low woven basket (or, for finished dishes, a wooden serving tray: [tray]) standing at the left, holding [count]
 * kinds of thing in one row. It stands from [left] with its foot at [bottom], and keeps clear of [roomRight]: with many
 * kinds the things huddle closer rather than reach the target. Everything grows a little on a tall screen ([height]).
 * In the basket the things stand with their base inside; on the tray they stand on it. iOS: KitchenBasketLayout.
 */
internal class KitchenBasketLayout(val count: Int, left: Dp, val bottom: Dp, roomRight: Dp, height: Dp, val tray: Boolean = false,
    /** Each thing's picture, in place of the usual size (the sink's basket holds its one thing at the sink's size) */
    pieceSize: Dp? = null) {
    /** How much bigger than on a phone */
    val k = (height.value / 400f).coerceIn(1f, 1.35f)
    /** Each thing's picture */
    val piece = pieceSize ?: (84.dp * k)
    /** How far apart the things are */
    val slot = minOf(piece * 0.88f, (roomRight - left - 28.dp * k) / count).coerceAtLeast(50.dp * k)
    val width = maxOf(slot * count + (if (tray) 40.dp else 28.dp) * k, if (pieceSize != null) pieceSize * 1.5f else 150.dp * k)
    /** It fits beside the target (a tray that wouldn't is left out, and the things wait as usual) */
    val fits = left + width <= roomRight + 20.dp
    val cx = left + width / 2
    val left = left
    /** The front wall's height, and the front rim's line */
    val wall = piece * 0.44f
    val rim = bottom - wall
    /** How far back the opening reaches above the rim */
    val open = width * 0.11f
    /** The tray: its front edge's height, how deep its top looks, and the line the things stand on */
    val edge = 12.dp * k
    val depth = 34.dp * k
    val trayFoot = bottom - edge - depth * 0.45f

    /** The middle of thing [i]'s picture, its base just inside the rim */
    fun slot(i: Int, sprite: String): Pair<Dp, Dp> {
        val (top, foot) = basketBody(sprite)
        val x = cx + slot * (i - (count - 1) / 2f)
        if (tray) return x to (trayFoot - piece * (foot - 0.5f))
        val hidden = piece * ((foot - top) * 0.2f)
        return x to (rim + hidden - piece * (foot - 0.5f))
    }

    /** Where thing [i]'s name tag hangs on the front: in one line, or every other one lower when the names are wider than the slots */
    fun tagY(i: Int, staggered: Boolean): Dp =
        if (tray) bottom + 10.dp * k + (if (staggered && i % 2 == 1) 20.dp * k else 0.dp)
        else rim + wall * (if (!staggered) 0.5f else if (i % 2 == 0) 0.3f else 0.78f)
}

private val cane = Color(0xFFE3B670)
private val caneDark = Color(0xFFC08A45)
private val caneLight = Color(0xFFF2D29A)
private val caneInside = Color(0xFF9C6A34)
private val caneRim = Color(0xFFB97A36)

/** The back of the basket, drawn behind the things in it: its shadow on the counter, the far rim and the dark inside. iOS: drawBasketBack. */
internal fun DrawScope.drawBasketBack(b: KitchenBasketLayout) {
    val cx = b.cx.toPx(); val w = b.width.toPx(); val rim = b.rim.toPx(); val open = b.open.toPx(); val foot = b.bottom.toPx()
    val k = b.k * density
    drawOval(Color(0xFF3C1E0A).copy(alpha = 0.12f), Offset(cx - w / 2 - 8 * k, foot - 8 * k), Size(w + 16 * k, 18 * k))
    drawOval(Color(0xFF3C1E0A).copy(alpha = 0.14f), Offset(cx - w / 2, foot - 5 * k), Size(w, 11 * k))
    drawOval(caneRim, Offset(cx - w / 2, rim - open), Size(w, open * 2))
    drawOval(caneInside, Offset(cx - w / 2 + 7 * k, rim + 2 * k - (open - 6 * k)), Size(w - 14 * k, (open - 6 * k) * 2))
    for (n in 1..3) {
        val y = rim - open + 6 * k + n * (open - 6 * k) * 0.45f
        drawLine(Color(0xFF8A5C2C), Offset(cx - w / 2 + (14 + n * 4) * k, y), Offset(cx + w / 2 - (14 + n * 4) * k, y), strokeWidth = 2 * k)
    }
}

/**
 * The front of the basket, drawn over the things resting in it (a thing being dragged goes over it): its woven front
 * wall, a little narrower at its foot, the rolled rim with its twists, and a little handle at each side.
 * iOS: drawBasketFront.
 */
internal fun DrawScope.drawBasketFront(b: KitchenBasketLayout) {
    val cx = b.cx.toPx(); val w = b.width.toPx(); val top = b.rim.toPx(); val bot = b.bottom.toPx()
    val k = b.k * density
    val inset = w * 0.06f
    val wallPath = Path().apply {
        moveTo(cx - w / 2, top); lineTo(cx + w / 2, top)
        lineTo(cx + w / 2 - inset, bot - 6 * k); lineTo(cx + w / 2 - inset - 6 * k, bot)
        lineTo(cx - w / 2 + inset + 6 * k, bot); lineTo(cx - w / 2 + inset, bot - 6 * k); close()
    }
    drawPath(wallPath, cane)
    // The weave: rows of cane strips, every other one offset, with a dark line between rows
    val rows = 4
    val h = (bot - top) / rows
    for (r in 0 until rows) {
        val y0 = top + r * h; val y1 = y0 + h
        val l0 = cx - w / 2 + inset * r / rows; val r0 = cx + w / 2 - inset * r / rows
        val l1 = cx - w / 2 + inset * (r + 1) / rows; val r1 = cx + w / 2 - inset * (r + 1) / rows
        val strips = 9
        for (s in 0 until strips) {
            if ((s + r) % 2 == 1) continue
            val a = s / strips.toFloat(); val c = (s + 1) / strips.toFloat()
            drawPath(Path().apply {
                moveTo(l0 + (r0 - l0) * a, y0 + 1); lineTo(l0 + (r0 - l0) * c, y0 + 1)
                lineTo(l1 + (r1 - l1) * c, y1 - 1); lineTo(l1 + (r1 - l1) * a, y1 - 1); close()
            }, caneLight)
        }
        drawLine(caneDark, Offset(l1, y1), Offset(r1, y1), strokeWidth = 1.6f * k)
    }
    // The rim: a thick rolled band with a light top edge, twisted
    drawRoundRect(caneRim, Offset(cx - w / 2 - 3 * k, top - 6 * k), Size(w + 6 * k, 12 * k), androidx.compose.ui.geometry.CornerRadius(6 * k))
    drawLine(caneLight, Offset(cx - w / 2 + 2 * k, top - 3 * k), Offset(cx + w / 2 - 2 * k, top - 3 * k), strokeWidth = 2 * k)
    for (n in 0 until 14) {
        val x = cx - w / 2 + 4 * k + n * (w - 8 * k) / 13
        drawLine(caneDark, Offset(x - 3 * k, top - 5 * k), Offset(x + 3 * k, top + 5 * k), strokeWidth = 1.4f * k)
    }
    // A little handle at each side
    for (side in listOf(-1f, 1f)) {
        val hx = cx + side * (w / 2 + 2 * k)
        drawArc(caneRim, startAngle = if (side > 0) -90f else 90f, sweepAngle = 180f, useCenter = false,
            topLeft = Offset(hx - 10 * k, top - 2 * k), size = Size(20 * k, 20 * k), style = Stroke(5 * k, cap = StrokeCap.Round))
    }
}

private val trayFace = Color(0xFFE2AE6E)
private val trayRim = Color(0xFFC98A4A)
private val trayEdge = Color(0xFFA86F3C)

/**
 * A wooden serving tray, all of it behind the dishes standing on it: its shadow, the front edge, the top with a raised
 * rim round a lighter floor and a little grain, and a tall end wall at each side with a handle slot. iOS: drawTray.
 */
internal fun DrawScope.drawTray(b: KitchenBasketLayout) {
    val left = (b.cx - b.width / 2).toPx(); val w = b.width.toPx(); val cx = b.cx.toPx(); val foot = b.bottom.toPx()
    val k = b.k * density
    val e = b.edge.toPx(); val depth = b.depth.toPx()
    val top = foot - e - depth; val front = foot - e
    val inset = w * 0.04f; val r = 5 * k; val ew = 14 * k
    drawOval(Color(0xFF3C1E0A).copy(alpha = 0.12f), Offset(left - 8 * k, foot - 8 * k), Size(w + 16 * k, 18 * k))
    drawOval(Color(0xFF3C1E0A).copy(alpha = 0.14f), Offset(left, foot - 5 * k), Size(w, 11 * k))
    drawRoundRect(trayEdge, Offset(left, front - 3 * k), Size(w, e + 3 * k), androidx.compose.ui.geometry.CornerRadius(4 * k))
    fun quad(a: Offset, b2: Offset, c: Offset, d: Offset) = Path().apply { moveTo(a.x, a.y); lineTo(b2.x, b2.y); lineTo(c.x, c.y); lineTo(d.x, d.y); close() }
    drawPath(quad(Offset(cx - w / 2 + inset, top), Offset(cx + w / 2 - inset, top), Offset(cx + w / 2, front), Offset(cx - w / 2, front)), trayRim)
    val floorTop = top + r * 0.8f; val floorFront = front - r * 0.6f
    drawPath(quad(Offset(cx - w / 2 + inset + r * 1.4f, floorTop), Offset(cx + w / 2 - inset - r * 1.4f, floorTop), Offset(cx + w / 2 - r * 1.4f, floorFront), Offset(cx - w / 2 + r * 1.4f, floorFront)), trayFace)
    for (f in listOf(0.35f, 0.65f)) {
        val y = floorTop + (floorFront - floorTop) * f
        drawLine(trayRim.copy(alpha = 0.35f), Offset(cx - w / 2 + inset + r * 2, y), Offset(cx + w / 2 - inset - r * 2, y), strokeWidth = 1.2f * k)
    }
    drawLine(Color(0xFFF0C792), Offset(left + 3 * k, front - 2 * k), Offset(left + w - 3 * k, front - 2 * k), strokeWidth = 1.5f * k)
    for (side in listOf(-1, 1)) {
        val x0 = if (side < 0) left else left + w - ew
        drawRoundRect(trayEdge, Offset(x0, top - 10 * k), Size(ew, foot - top + 10 * k), androidx.compose.ui.geometry.CornerRadius(6 * k))
        drawRoundRect(trayRim, Offset(x0 + 2 * k, top - 8 * k), Size(ew - 4 * k, front - top + 8 * k), androidx.compose.ui.geometry.CornerRadius(5 * k))
        drawRoundRect(Color(0xFF6E4424), Offset(x0 + 4.5f * k, top - 3 * k), Size(ew - 9 * k, 12 * k), androidx.compose.ui.geometry.CornerRadius(3 * k))
    }
}
