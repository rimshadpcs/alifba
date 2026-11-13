package com.alifba.alifba.presenation.activities.journey

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp

// Simple drawn shapes used by the interactions until the final sprite art arrives. Every sprite is
// drawn inside a box from fractions of its width and height, and iOS's JourneySprites.swift uses
// the same numbers, so the two platforms match. To swap one for real art, replace its drawing here.

enum class JourneySprite { Cloth, Sandals, Jacket, Perfume, Bag, Meat, Basket, Pouch, Pebble, Pillar, Hill }

private val spriteWood = Color(0xFFB07A4A)
private val spriteWoodDark = Color(0xFF8F5F36)
private val spriteStone = Color(0xFFA7ADB5)
private val spriteStoneDark = Color(0xFF8D939B)
private val spritePebble = Color(0xFF8B7B6B)
private val spritePebbleLight = Color(0xFFA99A8A)
private val spriteSand = Color(0xFFD9B77E)
private val spriteSandDark = Color(0xFFC9A56A)
private val spriteFold = Color(0xFFD5D9E0)
private val spriteMeat = Color(0xFFD9534F)
private val spriteMeatLight = Color(0xFFE98A7E)
private val spritePurple = Color(0xFF9B7BD6)

/** A sprite drawn at a fixed size. */
@Composable
internal fun SpriteView(sprite: JourneySprite, width: Dp, height: Dp, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.size(width, height)) { drawSprite(sprite, Rect(Offset.Zero, size)) }
}

/** Draws [sprite] to fill [box]. */
internal fun DrawScope.drawSprite(sprite: JourneySprite, box: Rect) {
    val w = box.width
    val h = box.height
    fun at(x: Float, y: Float) = Offset(box.left + w * x, box.top + h * y)
    fun rect(x: Float, y: Float, rw: Float, rh: Float, color: Color, corner: Float = 0f) =
        drawRoundRect(color, at(x, y), Size(w * rw, h * rh), CornerRadius(minOf(w, h) * corner))
    fun oval(x: Float, y: Float, rw: Float, rh: Float, color: Color) = drawOval(color, at(x, y), Size(w * rw, h * rh))
    fun poly(color: Color, vararg points: Pair<Float, Float>) = drawPath(
        Path().apply {
            points.forEachIndexed { i, (x, y) -> at(x, y).let { if (i == 0) moveTo(it.x, it.y) else lineTo(it.x, it.y) } }
            close()
        },
        color
    )

    when (sprite) {
        // A folded white cloth with two fold lines
        JourneySprite.Cloth -> {
            rect(0.1f, 0.22f, 0.8f, 0.56f, Color.White, 0.12f)
            rect(0.1f, 0.4f, 0.8f, 0.04f, spriteFold)
            rect(0.1f, 0.58f, 0.8f, 0.04f, spriteFold)
        }
        // Two soles side by side, each with a strap
        JourneySprite.Sandals -> {
            rect(0.14f, 0.12f, 0.3f, 0.76f, spriteWood, 0.15f)
            rect(0.56f, 0.12f, 0.3f, 0.76f, spriteWood, 0.15f)
            rect(0.14f, 0.34f, 0.3f, 0.1f, spriteWoodDark)
            rect(0.56f, 0.34f, 0.3f, 0.1f, spriteWoodDark)
        }
        // A blue jacket: body, two sleeves, and a zip
        JourneySprite.Jacket -> {
            poly(Color(0xFF3A66B8), 0.3f to 0.16f, 0.04f to 0.52f, 0.2f to 0.62f, 0.34f to 0.4f)
            poly(Color(0xFF3A66B8), 0.7f to 0.16f, 0.96f to 0.52f, 0.8f to 0.62f, 0.66f to 0.4f)
            rect(0.28f, 0.14f, 0.44f, 0.72f, Color(0xFF4A7FE0), 0.08f)
            rect(0.485f, 0.14f, 0.03f, 0.72f, Color.White)
        }
        // A perfume bottle: purple body, neck, gold cap
        JourneySprite.Perfume -> {
            rect(0.26f, 0.38f, 0.48f, 0.5f, spritePurple, 0.12f)
            rect(0.42f, 0.26f, 0.16f, 0.14f, spriteFold)
            rect(0.36f, 0.12f, 0.28f, 0.16f, Color(0xFFE8B33A), 0.06f)
            rect(0.34f, 0.48f, 0.08f, 0.26f, Color.White.copy(alpha = 0.55f), 0.04f)
        }
        // A travel bag: handle, body, darker flap
        JourneySprite.Bag -> {
            drawOval(spriteWoodDark, at(0.3f, 0.06f), Size(w * 0.4f, h * 0.4f), style = Stroke(minOf(w, h) * 0.07f))
            rect(0.08f, 0.28f, 0.84f, 0.62f, spriteWood, 0.14f)
            rect(0.08f, 0.28f, 0.84f, 0.2f, spriteWoodDark, 0.14f)
            rect(0.45f, 0.42f, 0.1f, 0.12f, Color(0xFFE8B33A), 0.03f)
        }
        // A portion of meat with a bone end
        JourneySprite.Meat -> {
            oval(0.1f, 0.2f, 0.7f, 0.6f, spriteMeat)
            oval(0.22f, 0.32f, 0.36f, 0.3f, spriteMeatLight)
            rect(0.7f, 0.44f, 0.2f, 0.12f, Color.White, 0.05f)
            oval(0.84f, 0.36f, 0.14f, 0.14f, Color.White)
            oval(0.84f, 0.5f, 0.14f, 0.14f, Color.White)
        }
        // A woven basket with a rim
        JourneySprite.Basket -> {
            poly(spriteWood, 0.08f to 0.3f, 0.92f to 0.3f, 0.78f to 0.92f, 0.22f to 0.92f)
            rect(0.2f, 0.5f, 0.6f, 0.05f, spriteWoodDark)
            rect(0.23f, 0.7f, 0.54f, 0.05f, spriteWoodDark)
            rect(0.04f, 0.22f, 0.92f, 0.14f, spriteWoodDark, 0.06f)
        }
        // A small drawstring pouch
        JourneySprite.Pouch -> {
            oval(0.1f, 0.3f, 0.8f, 0.66f, spriteWood)
            poly(spriteWood, 0.34f to 0.36f, 0.66f to 0.36f, 0.74f to 0.08f, 0.26f to 0.08f)
            rect(0.3f, 0.28f, 0.4f, 0.09f, spriteWoodDark, 0.04f)
        }
        // A small rounded stone with a highlight
        JourneySprite.Pebble -> {
            oval(0f, 0.06f, 1f, 0.88f, spritePebble)
            oval(0.22f, 0.2f, 0.34f, 0.28f, spritePebbleLight)
        }
        // A tall stone pillar on a base, shaded down its left side
        JourneySprite.Pillar -> {
            rect(0.18f, 0f, 0.64f, 0.94f, spriteStone, 0.16f)
            rect(0.18f, 0f, 0.22f, 0.94f, spriteStoneDark, 0.16f)
            rect(0f, 0.86f, 1f, 0.14f, spriteStoneDark, 0.05f)
        }
        // A rounded hill: the top half of an oval, shaded on its left
        JourneySprite.Hill -> {
            drawArc(spriteSand, 180f, 180f, true, at(0f, 0f), Size(w, h * 2))
            drawArc(spriteSandDark, 180f, 70f, true, at(0f, 0f), Size(w, h * 2))
        }
    }
}

/**
 * A cup with a handle, [fill] full of water (0 to 1). The glass tapers towards its base, so the
 * water's top edge is narrower lower down.
 */
internal fun DrawScope.drawCup(fill: Float) {
    val w = size.width
    val h = size.height
    val top = h * 0.06f
    val bottom = h * 0.94f
    // Glass: wide at the top (x 0.05-0.75), narrower at the base (x 0.15-0.65)
    fun leftAt(y: Float) = w * (0.05f + 0.1f * (y - top) / (bottom - top))
    fun rightAt(y: Float) = w * (0.75f - 0.1f * (y - top) / (bottom - top))
    fun glass(fromY: Float) = Path().apply {
        moveTo(leftAt(fromY), fromY); lineTo(rightAt(fromY), fromY); lineTo(rightAt(bottom), bottom); lineTo(leftAt(bottom), bottom); close()
    }
    // Handle first, so the glass covers its inner half
    drawOval(interactionBlue, Offset(w * 0.56f, h * 0.24f), Size(w * 0.4f, h * 0.44f), style = Stroke(w * 0.07f))
    drawPath(glass(top), Color.White)
    if (fill > 0f) drawPath(glass(bottom - (bottom - top) * 0.9f * fill), interactionWater)
    drawPath(glass(top), interactionBlue, style = Stroke(w * 0.06f))
}

// ---------------------------------------------------------------------------------------------
// Placeholders by asset name (docs/activities-style-guide.md, section 7)
// ---------------------------------------------------------------------------------------------

private val figureSkin = Color(0xFFE3C99A)
private val figureManBody = Color(0xFFC9C5BD)
private val figureWomanBody = Color(0xFF7FA6EE)
private val figureDress = Color(0xFF4A7FE0)
private val figureScarf = Color(0xFF2B3A67)
private val tokenColours = listOf(Color(0xFF4A7FE0), Color(0xFFA8D88A), Color(0xFF2B3A67), Color(0xFF9A958C), Color(0xFFB07A4A))

/** How big a named sprite is drawn, against the usual piece size. Pebbles are small, rocks big. */
internal fun spriteScale(name: String): Float = when (name) {
    "pebble" -> 0.62f
    "rock" -> 1.15f
    else -> 1f
}

/**
 * Draws the placeholder for the sprite called [name] to fill [box]. Names with a drawing of
 * their own use it; every other name gets a plain token (a white rounded tile with a coloured
 * disc, the colour picked from the name so it is the same on iOS). Real art replaces these.
 */
internal fun DrawScope.drawNamedSprite(name: String, box: Rect) {
    val drawn = when (name) {
        "izar", "rida" -> JourneySprite.Cloth
        "ihram_sandals" -> JourneySprite.Sandals
        "shirt" -> JourneySprite.Jacket
        "perfume" -> JourneySprite.Perfume
        "meat_portion" -> JourneySprite.Meat
        "basket_house", "basket_heart", "basket_hands" -> JourneySprite.Basket
        "pouch" -> JourneySprite.Pouch
        "pebble", "rock" -> JourneySprite.Pebble
        "pillar_small", "pillar_medium", "pillar_large" -> JourneySprite.Pillar
        else -> null
    }
    if (drawn != null) return drawSprite(drawn, box)
    val w = box.width
    val h = box.height
    drawRoundRect(Color.White, Offset(box.left + w * 0.08f, box.top + h * 0.08f), Size(w * 0.84f, h * 0.84f), CornerRadius(minOf(w, h) * 0.2f))
    val colour = tokenColours[name.sumOf { it.code } % tokenColours.size]
    drawCircle(colour, minOf(w, h) * 0.24f, box.center)
    drawCircle(Color.White.copy(alpha = 0.35f), minOf(w, h) * 0.08f, Offset(box.center.x + w * 0.08f, box.center.y - h * 0.08f))
}

/** Where a dress slot's item sits on a figure, as fractions of the figure's box. */
internal fun figureSlot(slot: String): Pair<Float, Float> = when (slot) {
    "head" -> 0.5f to 0.14f
    "shoulders" -> 0.5f to 0.38f
    "body" -> 0.5f to 0.55f
    "waist" -> 0.5f to 0.68f
    "feet" -> 0.5f to 0.95f
    else -> 0.5f to 0.5f
}

/**
 * Draws the placeholder figure called [name] ("man", "woman", "man_ihram", "woman_ihram") in
 * [box], which is twice as tall as it is wide, wearing the dress slots in [worn]. Faceless: a
 * rounded head and body, nothing on the face. The "_ihram" figures come fully dressed.
 */
internal fun DrawScope.drawFigure(name: String, worn: Set<String>, box: Rect) {
    val woman = name.startsWith("woman")
    val on = if (name.endsWith("_ihram")) (if (woman) setOf("body", "head", "feet") else setOf("waist", "shoulders", "feet")) else worn
    val w = box.width
    val h = box.height
    fun at(x: Float, y: Float) = Offset(box.left + w * x, box.top + h * y)
    fun rect(x: Float, y: Float, rw: Float, rh: Float, color: Color, corner: Float = 0.5f) =
        drawRoundRect(color, at(x, y), Size(w * rw, h * rh), CornerRadius(minOf(w * rw, h * rh) * corner))
    val body = if (woman) figureWomanBody else figureManBody

    // Legs and feet
    rect(0.33f, 0.7f, 0.14f, 0.27f, figureSkin)
    rect(0.53f, 0.7f, 0.14f, 0.27f, figureSkin)
    if ("feet" in on) {
        val shoe = if (woman) figureScarf else spriteWood
        rect(0.27f, 0.94f, 0.22f, 0.05f, shoe)
        rect(0.51f, 0.94f, 0.22f, 0.05f, shoe)
    }
    // Arms, then the body over them
    rect(0.1f, 0.3f, 0.16f, 0.32f, body)
    rect(0.74f, 0.3f, 0.16f, 0.32f, body)
    rect(0.24f, 0.27f, 0.52f, 0.48f, body, corner = 0.3f)
    if ("waist" in on) {
        // Izar: white wrap from the waist down, one fold line
        rect(0.2f, 0.5f, 0.6f, 0.38f, Color.White, corner = 0.18f)
        rect(0.2f, 0.56f, 0.6f, 0.015f, spriteFold, corner = 0f)
    }
    if ("body" in on) {
        // Long dress: covers arms and body down to the ankles
        rect(0.1f, 0.3f, 0.16f, 0.32f, figureDress)
        rect(0.74f, 0.3f, 0.16f, 0.32f, figureDress)
        rect(0.2f, 0.27f, 0.6f, 0.66f, figureDress, corner = 0.22f)
    }
    if ("shoulders" in on) {
        // Rida: white drape over shoulders and upper arms
        rect(0.08f, 0.27f, 0.84f, 0.24f, Color.White, corner = 0.35f)
        rect(0.08f, 0.44f, 0.84f, 0.015f, spriteFold, corner = 0f)
    }
    // Head; a headscarf goes round it and down to the shoulders, leaving the face area blank
    val head = at(0.5f, 0.14f)
    if ("head" in on) {
        drawCircle(figureScarf, w * 0.27f, head)
        rect(0.24f, 0.18f, 0.52f, 0.16f, figureScarf, corner = 0.4f)
        drawCircle(figureSkin, w * 0.17f, Offset(head.x, head.y + w * 0.02f))
    } else {
        drawCircle(figureSkin, w * 0.22f, head)
    }
}
