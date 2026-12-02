package com.alifba.alifba.presenation.activities.journey

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope

/**
 * The Quran zoo's drawings: its animals, their album stickers, the things they hide behind and
 * the props of their actions. Stand-ins until the art arrives; the same shapes on iOS. Kept apart
 * from [drawSprite], which sends them here, because one function can only be so big.
 */
internal fun DrawScope.drawZooSprite(sprite: JourneySprite, box: Rect) {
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
        // Quran zoo: a camel
        JourneySprite.ZooCamel -> {
            rect(0.22f, 0.624f, 0.07f, 0.316f, Color(0xFFA9824F), 0.03f)
            rect(0.34f, 0.624f, 0.07f, 0.316f, Color(0xFFA9824F), 0.03f)
            rect(0.52f, 0.624f, 0.07f, 0.316f, Color(0xFFA9824F), 0.03f)
            rect(0.64f, 0.624f, 0.07f, 0.316f, Color(0xFFA9824F), 0.03f)
            poly(Color(0xFFA9824F), 0.16f to 0.5f, 0.08f to 0.7f, 0.11f to 0.72f, 0.19f to 0.54f)
            oval(0.14f, 0.4f, 0.62f, 0.32f, Color(0xFFC9A56A))
            poly(Color(0xFFC9A56A), 0.56f to 0.46f, 0.75f to 0.16f, 0.86f to 0.208f, 0.74f to 0.576f)
            poly(Color(0xFFA9824F), 0.74f to 0.13f, 0.77f to 0f, 0.82f to 0.11f)
            oval(0.72f, 0.08f, 0.2f, 0.16f, Color(0xFFC9A56A))
            oval(0.83f, 0.12f, 0.05f, 0.05f, Color(0xFFFFFFFF))
            oval(0.845f, 0.135f, 0.025f, 0.025f, Color(0xFF2B2F3A))
            oval(0.892f, 0.168f, 0.03f, 0.03f, Color(0xFF2B2F3A))
            oval(0.3f, 0.24f, 0.3f, 0.26f, Color(0xFFC9A56A))
        }
        // Quran zoo: a she-camel with a red cloth
        JourneySprite.ZooSheCamel -> {
            rect(0.22f, 0.624f, 0.07f, 0.316f, Color(0xFFC9A56A), 0.03f)
            rect(0.34f, 0.624f, 0.07f, 0.316f, Color(0xFFC9A56A), 0.03f)
            rect(0.52f, 0.624f, 0.07f, 0.316f, Color(0xFFC9A56A), 0.03f)
            rect(0.64f, 0.624f, 0.07f, 0.316f, Color(0xFFC9A56A), 0.03f)
            poly(Color(0xFFC9A56A), 0.16f to 0.5f, 0.08f to 0.7f, 0.11f to 0.72f, 0.19f to 0.54f)
            oval(0.14f, 0.4f, 0.62f, 0.32f, Color(0xFFE3C99A))
            poly(Color(0xFFE3C99A), 0.56f to 0.46f, 0.75f to 0.16f, 0.86f to 0.208f, 0.74f to 0.576f)
            poly(Color(0xFFC9A56A), 0.74f to 0.13f, 0.77f to 0f, 0.82f to 0.11f)
            oval(0.72f, 0.08f, 0.2f, 0.16f, Color(0xFFE3C99A))
            oval(0.83f, 0.12f, 0.05f, 0.05f, Color(0xFFFFFFFF))
            oval(0.845f, 0.135f, 0.025f, 0.025f, Color(0xFF2B2F3A))
            oval(0.892f, 0.168f, 0.03f, 0.03f, Color(0xFF2B2F3A))
            oval(0.3f, 0.24f, 0.3f, 0.26f, Color(0xFFE3C99A))
            rect(0.3f, 0.4f, 0.3f, 0.07f, Color(0xFFD9534F), 0.02f)
        }
        // Quran zoo: an elephant
        JourneySprite.ZooElephant -> {
            rect(0.18f, 0.594f, 0.07f, 0.346f, Color(0xFF7F8894), 0.03f)
            rect(0.3f, 0.594f, 0.07f, 0.346f, Color(0xFF7F8894), 0.03f)
            rect(0.5f, 0.594f, 0.07f, 0.346f, Color(0xFF7F8894), 0.03f)
            rect(0.62f, 0.594f, 0.07f, 0.346f, Color(0xFF7F8894), 0.03f)
            poly(Color(0xFF7F8894), 0.12f to 0.4f, 0.04f to 0.6f, 0.07f to 0.62f, 0.15f to 0.44f)
            oval(0.1f, 0.3f, 0.64f, 0.42f, Color(0xFF9AA3AE))
            oval(0.62f, 0.2f, 0.3f, 0.3f, Color(0xFF9AA3AE))
            oval(0.785f, 0.275f, 0.05f, 0.05f, Color(0xFFFFFFFF))
            oval(0.8f, 0.29f, 0.025f, 0.025f, Color(0xFF2B2F3A))
            oval(0.878f, 0.365f, 0.03f, 0.03f, Color(0xFF2B2F3A))
            oval(0.5f, 0.2f, 0.2f, 0.32f, Color(0xFF7F8894))
            poly(Color(0xFF9AA3AE), 0.84f to 0.36f, 0.94f to 0.4f, 0.94f to 0.74f, 0.86f to 0.76f, 0.86f to 0.5f, 0.8f to 0.46f)
            poly(Color(0xFFFFFFFF), 0.78f to 0.46f, 0.9f to 0.52f, 0.8f to 0.5f)
        }
        // Quran zoo: a horse
        JourneySprite.ZooHorse -> {
            rect(0.22f, 0.624f, 0.07f, 0.316f, Color(0xFF5E3D22), 0.03f)
            rect(0.34f, 0.624f, 0.07f, 0.316f, Color(0xFF5E3D22), 0.03f)
            rect(0.52f, 0.624f, 0.07f, 0.316f, Color(0xFF5E3D22), 0.03f)
            rect(0.64f, 0.624f, 0.07f, 0.316f, Color(0xFF5E3D22), 0.03f)
            poly(Color(0xFF5E3D22), 0.17f to 0.46f, 0.04f to 0.6f, 0.06f to 0.9f, 0.12f to 0.9f, 0.11f to 0.62f, 0.2f to 0.52f)
            oval(0.14f, 0.4f, 0.62f, 0.32f, Color(0xFF8F5F36))
            poly(Color(0xFF8F5F36), 0.56f to 0.46f, 0.73f to 0.23f, 0.854f to 0.284f, 0.74f to 0.576f)
            poly(Color(0xFF5E3D22), 0.72f to 0.19f, 0.75f to 0.06f, 0.8f to 0.17f)
            oval(0.7f, 0.14f, 0.22f, 0.18f, Color(0xFF8F5F36))
            oval(0.821f, 0.185f, 0.05f, 0.05f, Color(0xFFFFFFFF))
            oval(0.836f, 0.2f, 0.025f, 0.025f, Color(0xFF2B2F3A))
            oval(0.889f, 0.239f, 0.03f, 0.03f, Color(0xFF2B2F3A))
            poly(Color(0xFF5E3D22), 0.6f to 0.3f, 0.7f to 0.14f, 0.76f to 0.16f, 0.66f to 0.4f)
        }
        // Quran zoo: a friendly coiled snake
        JourneySprite.ZooSnake -> {
            oval(0.14f, 0.5f, 0.66f, 0.36f, Color(0xFF5FAE57))
            oval(0.26f, 0.58f, 0.42f, 0.2f, Color(0xFF8FD07A))
            oval(0.36f, 0.62f, 0.22f, 0.1f, Color(0xFF5FAE57))
            poly(Color(0xFF5FAE57), 0.62f to 0.56f, 0.6f to 0.34f, 0.74f to 0.34f, 0.78f to 0.6f)
            oval(0.54f, 0.2f, 0.3f, 0.22f, Color(0xFF5FAE57))
            oval(0.62f, 0.24f, 0.06f, 0.06f, Color(0xFFFFFFFF))
            oval(0.638f, 0.258f, 0.03f, 0.03f, Color(0xFF2B2F3A))
            oval(0.74f, 0.24f, 0.06f, 0.06f, Color(0xFFFFFFFF))
            oval(0.758f, 0.258f, 0.03f, 0.03f, Color(0xFF2B2F3A))
            oval(0.6f, 0.36f, 0.05f, 0.04f, Color(0xFFF2A7B0))
            oval(0.76f, 0.36f, 0.05f, 0.04f, Color(0xFFF2A7B0))
            oval(0.2f, 0.5f, 0.07f, 0.05f, Color(0xFFF6C445))
            oval(0.44f, 0.5f, 0.07f, 0.05f, Color(0xFFF6C445))
            oval(0.66f, 0.66f, 0.07f, 0.05f, Color(0xFFF6C445))
        }
        // Quran zoo: a cow
        JourneySprite.ZooCow -> {
            rect(0.22f, 0.624f, 0.07f, 0.316f, Color(0xFFC6CBD2), 0.03f)
            rect(0.34f, 0.624f, 0.07f, 0.316f, Color(0xFFC6CBD2), 0.03f)
            rect(0.52f, 0.624f, 0.07f, 0.316f, Color(0xFFC6CBD2), 0.03f)
            rect(0.64f, 0.624f, 0.07f, 0.316f, Color(0xFFC6CBD2), 0.03f)
            poly(Color(0xFFC6CBD2), 0.16f to 0.5f, 0.08f to 0.7f, 0.11f to 0.72f, 0.19f to 0.54f)
            oval(0.14f, 0.4f, 0.62f, 0.32f, Color(0xFFF4F6FA))
            poly(Color(0xFFF4F6FA), 0.56f to 0.46f, 0.71f to 0.33f, 0.848f to 0.396f, 0.74f to 0.576f)
            oval(0.66f, 0.24f, 0.09f, 0.16f, Color(0xFFC6CBD2))
            oval(0.68f, 0.22f, 0.24f, 0.22f, Color(0xFFF4F6FA))
            oval(0.812f, 0.275f, 0.05f, 0.05f, Color(0xFFFFFFFF))
            oval(0.827f, 0.29f, 0.025f, 0.025f, Color(0xFF2B2F3A))
            oval(0.886f, 0.341f, 0.03f, 0.03f, Color(0xFF2B2F3A))
            oval(0.26f, 0.44f, 0.16f, 0.14f, Color(0xFF6E4526))
            oval(0.48f, 0.52f, 0.14f, 0.12f, Color(0xFF6E4526))
            oval(0.84f, 0.34f, 0.1f, 0.1f, Color(0xFFF2A7B0))
            poly(Color(0xFFE3D7B0), 0.72f to 0.22f, 0.7f to 0.12f, 0.75f to 0.2f)
            poly(Color(0xFFE3D7B0), 0.84f to 0.22f, 0.88f to 0.12f, 0.88f to 0.22f)
        }
        // Quran zoo: a ram with curled horns
        JourneySprite.ZooRam -> {
            rect(0.22f, 0.624f, 0.07f, 0.316f, Color(0xFF6E4526), 0.03f)
            rect(0.34f, 0.624f, 0.07f, 0.316f, Color(0xFF6E4526), 0.03f)
            rect(0.52f, 0.624f, 0.07f, 0.316f, Color(0xFF6E4526), 0.03f)
            rect(0.64f, 0.624f, 0.07f, 0.316f, Color(0xFF6E4526), 0.03f)
            poly(Color(0xFFD8CFBD), 0.16f to 0.5f, 0.08f to 0.7f, 0.11f to 0.72f, 0.19f to 0.54f)
            oval(0.14f, 0.4f, 0.62f, 0.32f, Color(0xFFF3EDE0))
            poly(Color(0xFFF3EDE0), 0.56f to 0.46f, 0.71f to 0.34f, 0.834f to 0.4f, 0.74f to 0.576f)
            oval(0.68f, 0.24f, 0.22f, 0.2f, Color(0xFFF3EDE0))
            oval(0.801f, 0.29f, 0.05f, 0.05f, Color(0xFFFFFFFF))
            oval(0.816f, 0.305f, 0.025f, 0.025f, Color(0xFF2B2F3A))
            oval(0.869f, 0.35f, 0.03f, 0.03f, Color(0xFF2B2F3A))
            oval(0.64f, 0.2f, 0.18f, 0.18f, Color(0xFF8F5F36))
            oval(0.68f, 0.24f, 0.1f, 0.1f, Color(0xFFC9A56A))
            oval(0.2f, 0.36f, 0.16f, 0.14f, Color(0xFFFFFFFF))
            oval(0.36f, 0.34f, 0.16f, 0.14f, Color(0xFFFFFFFF))
            oval(0.5f, 0.38f, 0.16f, 0.14f, Color(0xFFFFFFFF))
        }
        // Quran zoo: a sheep
        JourneySprite.ZooSheep -> {
            rect(0.36f, 0.62f, 0.07f, 0.26f, Color(0xFF2A2D37), 0.03f)
            rect(0.6f, 0.62f, 0.07f, 0.26f, Color(0xFF2A2D37), 0.03f)
            rect(0.26f, 0.64f, 0.075f, 0.28f, Color(0xFF3B3F4C), 0.03f)
            rect(0.52f, 0.64f, 0.075f, 0.28f, Color(0xFF3B3F4C), 0.03f)
            oval(0.06f, 0.4f, 0.14f, 0.13f, Color(0xFFFFFFFF))
            oval(0.14f, 0.36f, 0.62f, 0.4f, Color(0xFFE3E6EC))
            oval(0.12f, 0.3f, 0.26f, 0.28f, Color(0xFFFFFFFF))
            oval(0.26f, 0.2f, 0.28f, 0.28f, Color(0xFFFFFFFF))
            oval(0.44f, 0.2f, 0.28f, 0.28f, Color(0xFFFFFFFF))
            oval(0.56f, 0.3f, 0.24f, 0.26f, Color(0xFFFFFFFF))
            oval(0.18f, 0.3f, 0.56f, 0.34f, Color(0xFFFFFFFF))
            oval(0.2f, 0.5f, 0.2f, 0.18f, Color(0xFFE3E6EC))
            oval(0.4f, 0.52f, 0.2f, 0.18f, Color(0xFFE3E6EC))
            oval(0.7f, 0.3f, 0.2f, 0.27f, Color(0xFF3B3F4C))
            oval(0.64f, 0.34f, 0.11f, 0.07f, Color(0xFF3B3F4C))
            oval(0.68f, 0.22f, 0.19f, 0.14f, Color(0xFFFFFFFF))
            oval(0.815f, 0.39f, 0.035f, 0.035f, Color(0xFFFFFFFF))
        }
        // Quran zoo: a donkey
        JourneySprite.ZooDonkey -> {
            rect(0.22f, 0.624f, 0.07f, 0.316f, Color(0xFF8D939B), 0.03f)
            rect(0.34f, 0.624f, 0.07f, 0.316f, Color(0xFF8D939B), 0.03f)
            rect(0.52f, 0.624f, 0.07f, 0.316f, Color(0xFF8D939B), 0.03f)
            rect(0.64f, 0.624f, 0.07f, 0.316f, Color(0xFF8D939B), 0.03f)
            poly(Color(0xFF8D939B), 0.16f to 0.5f, 0.08f to 0.7f, 0.11f to 0.72f, 0.19f to 0.54f)
            oval(0.14f, 0.4f, 0.62f, 0.32f, Color(0xFFB4BCC6))
            poly(Color(0xFFB4BCC6), 0.56f to 0.46f, 0.71f to 0.3f, 0.834f to 0.36f, 0.74f to 0.576f)
            poly(Color(0xFF8D939B), 0.7f to 0.26f, 0.68f to 0.02f, 0.74f to 0.02f, 0.78f to 0.23f)
            oval(0.68f, 0.2f, 0.22f, 0.2f, Color(0xFFB4BCC6))
            oval(0.801f, 0.25f, 0.05f, 0.05f, Color(0xFFFFFFFF))
            oval(0.816f, 0.265f, 0.025f, 0.025f, Color(0xFF2B2F3A))
            oval(0.869f, 0.31f, 0.03f, 0.03f, Color(0xFF2B2F3A))
            oval(0.8f, 0.28f, 0.12f, 0.12f, Color(0xFFE9EEF5))
        }
        // Quran zoo: a bee
        JourneySprite.ZooBee -> {
            oval(0.52f, 0.14f, 0.26f, 0.3f, Color(0xFFDCE8FA))
            oval(0.34f, 0.12f, 0.26f, 0.3f, Color(0xFFEEF4FD))
            oval(0.18f, 0.36f, 0.6f, 0.4f, Color(0xFFF6C445))
            rect(0.36f, 0.38f, 0.07f, 0.36f, Color(0xFF2B2F3A), 0.02f)
            rect(0.52f, 0.37f, 0.07f, 0.38f, Color(0xFF2B2F3A), 0.02f)
            oval(0.66f, 0.42f, 0.22f, 0.26f, Color(0xFFF6C445))
            poly(Color(0xFF2B2F3A), 0.18f to 0.52f, 0.06f to 0.56f, 0.18f to 0.6f)
            oval(0.74f, 0.46f, 0.07f, 0.07f, Color(0xFFFFFFFF))
            oval(0.761f, 0.481f, 0.035f, 0.035f, Color(0xFF2B2F3A))
            poly(Color(0xFF2B2F3A), 0.76f to 0.42f, 0.8f to 0.28f, 0.82f to 0.29f, 0.79f to 0.43f)
        }
        // Quran zoo: an ant
        JourneySprite.ZooAnt -> {
            poly(Color(0xFF3A2A22), 0.4f to 0.6f, 0.43f to 0.6f, 0.36f to 0.84f, 0.33f to 0.84f)
            poly(Color(0xFF3A2A22), 0.47f to 0.6f, 0.5f to 0.6f, 0.5f to 0.86f, 0.47f to 0.86f)
            poly(Color(0xFF3A2A22), 0.56f to 0.6f, 0.59f to 0.6f, 0.68f to 0.84f, 0.65f to 0.84f)
            poly(Color(0xFF3A2A22), 0.16f to 0.44f, 0.19f to 0.43f, 0.12f to 0.22f, 0.09f to 0.24f)
            poly(Color(0xFF3A2A22), 0.24f to 0.42f, 0.27f to 0.43f, 0.3f to 0.22f, 0.27f to 0.21f)
            oval(0.08f, 0.4f, 0.26f, 0.24f, Color(0xFF3A2A22))
            oval(0.32f, 0.44f, 0.22f, 0.18f, Color(0xFF3A2A22))
            oval(0.52f, 0.34f, 0.38f, 0.32f, Color(0xFF3A2A22))
            oval(0.13f, 0.46f, 0.06f, 0.06f, Color(0xFFFFFFFF))
        }
        // Quran zoo: a spider
        JourneySprite.ZooSpider -> {
            poly(Color(0xFF4A3B5C), 0.5f to 0.54f, 0.16f to 0.34f, 0.16f to 0.38f, 0.5f to 0.58f)
            poly(Color(0xFF4A3B5C), 0.5f to 0.54f, 0.1f to 0.52f, 0.1f to 0.56f, 0.5f to 0.58f)
            poly(Color(0xFF4A3B5C), 0.5f to 0.54f, 0.12f to 0.7f, 0.12f to 0.74f, 0.5f to 0.58f)
            poly(Color(0xFF4A3B5C), 0.5f to 0.54f, 0.22f to 0.84f, 0.22f to 0.88f, 0.5f to 0.58f)
            poly(Color(0xFF4A3B5C), 0.5f to 0.54f, 0.84f to 0.34f, 0.84f to 0.38f, 0.5f to 0.58f)
            poly(Color(0xFF4A3B5C), 0.5f to 0.54f, 0.9f to 0.52f, 0.9f to 0.56f, 0.5f to 0.58f)
            poly(Color(0xFF4A3B5C), 0.5f to 0.54f, 0.88f to 0.7f, 0.88f to 0.74f, 0.5f to 0.58f)
            poly(Color(0xFF4A3B5C), 0.5f to 0.54f, 0.78f to 0.84f, 0.78f to 0.88f, 0.5f to 0.58f)
            oval(0.3f, 0.38f, 0.4f, 0.4f, Color(0xFF5E4B7A))
            oval(0.38f, 0.24f, 0.24f, 0.22f, Color(0xFF5E4B7A))
            oval(0.42f, 0.28f, 0.06f, 0.06f, Color(0xFFFFFFFF))
            oval(0.438f, 0.298f, 0.03f, 0.03f, Color(0xFF2B2F3A))
            oval(0.52f, 0.28f, 0.06f, 0.06f, Color(0xFFFFFFFF))
            oval(0.538f, 0.298f, 0.03f, 0.03f, Color(0xFF2B2F3A))
            oval(0.44f, 0.5f, 0.12f, 0.1f, Color(0xFF8A75AD))
        }
        // Quran zoo: a fly
        JourneySprite.ZooFly -> {
            oval(0.2f, 0.2f, 0.36f, 0.24f, Color(0xFFDCE8FA))
            oval(0.44f, 0.2f, 0.36f, 0.24f, Color(0xFFEEF4FD))
            oval(0.3f, 0.4f, 0.4f, 0.32f, Color(0xFF6B7280))
            oval(0.6f, 0.42f, 0.2f, 0.22f, Color(0xFF4A4F5A))
            oval(0.66f, 0.44f, 0.09f, 0.1f, Color(0xFFD9534F))
            oval(0.72f, 0.5f, 0.07f, 0.08f, Color(0xFFD9534F))
            rect(0.4f, 0.7f, 0.02f, 0.12f, Color(0xFF2B2F3A))
            rect(0.5f, 0.7f, 0.02f, 0.12f, Color(0xFF2B2F3A))
            rect(0.58f, 0.68f, 0.02f, 0.12f, Color(0xFF2B2F3A))
        }
        // Quran zoo: a gnat
        JourneySprite.ZooGnat -> {
            oval(0.3f, 0.24f, 0.3f, 0.16f, Color(0xFFEEF4FD))
            oval(0.44f, 0.26f, 0.3f, 0.16f, Color(0xFFDCE8FA))
            oval(0.34f, 0.42f, 0.36f, 0.14f, Color(0xFF8D939B))
            oval(0.64f, 0.4f, 0.14f, 0.14f, Color(0xFF6B7280))
            poly(Color(0xFF2B2F3A), 0.76f to 0.46f, 0.92f to 0.5f, 0.76f to 0.49f)
            poly(Color(0xFF2B2F3A), 0.42f to 0.54f, 0.34f to 0.82f, 0.36f to 0.82f, 0.45f to 0.55f)
            poly(Color(0xFF2B2F3A), 0.52f to 0.55f, 0.52f to 0.84f, 0.54f to 0.84f, 0.55f to 0.55f)
            poly(Color(0xFF2B2F3A), 0.6f to 0.54f, 0.7f to 0.82f, 0.72f to 0.81f, 0.63f to 0.53f)
            oval(0.68f, 0.42f, 0.05f, 0.05f, Color(0xFFFFFFFF))
            oval(0.695f, 0.435f, 0.025f, 0.025f, Color(0xFF2B2F3A))
        }
        // Quran zoo: a locust
        JourneySprite.ZooLocust -> {
            poly(Color(0xFF3F8F4A), 0.5f to 0.5f, 0.3f to 0.2f, 0.36f to 0.18f, 0.56f to 0.46f)
            poly(Color(0xFF3F8F4A), 0.3f to 0.2f, 0.2f to 0.62f, 0.25f to 0.63f, 0.36f to 0.22f)
            oval(0.14f, 0.42f, 0.62f, 0.2f, Color(0xFF6FBF5E))
            oval(0.2f, 0.38f, 0.44f, 0.12f, Color(0xFF8FD07A))
            oval(0.68f, 0.36f, 0.2f, 0.22f, Color(0xFF6FBF5E))
            poly(Color(0xFF2B2F3A), 0.8f to 0.38f, 0.9f to 0.2f, 0.92f to 0.21f, 0.83f to 0.4f)
            rect(0.4f, 0.6f, 0.02f, 0.16f, Color(0xFF3F8F4A))
            rect(0.56f, 0.6f, 0.02f, 0.16f, Color(0xFF3F8F4A))
            oval(0.76f, 0.4f, 0.06f, 0.06f, Color(0xFFFFFFFF))
            oval(0.778f, 0.418f, 0.03f, 0.03f, Color(0xFF2B2F3A))
        }
        // Quran zoo: a hoopoe with its crest
        JourneySprite.ZooHoopoe -> {
            rect(0.4f, 0.72f, 0.03f, 0.16f, Color(0xFF8F5F36))
            rect(0.5f, 0.72f, 0.03f, 0.16f, Color(0xFF8F5F36))
            poly(Color(0xFF2B2F3A), 0.26f to 0.5f, 0.06f to 0.42f, 0.1f to 0.62f, 0.3f to 0.62f)
            oval(0.22f, 0.38f, 0.5f, 0.38f, Color(0xFFE8A04A))
            oval(0.56f, 0.22f, 0.26f, 0.26f, Color(0xFFE8A04A))
            poly(Color(0xFF8F5F36), 0.8f to 0.3f, 0.96f to 0.36f, 0.8f to 0.42f)
            poly(Color(0xFF2B2F3A), 0.3f to 0.5f, 0.56f to 0.46f, 0.6f to 0.66f, 0.36f to 0.7f)
            oval(0.66f, 0.28f, 0.06f, 0.06f, Color(0xFFFFFFFF))
            oval(0.678f, 0.298f, 0.03f, 0.03f, Color(0xFF2B2F3A))
            poly(Color(0xFFE8A04A), 0.6f to 0.24f, 0.5f to 0.04f, 0.62f to 0.14f, 0.64f to 0f, 0.7f to 0.14f, 0.78f to 0.04f, 0.76f to 0.24f)
            oval(0.48f, 0.02f, 0.05f, 0.05f, Color(0xFF2B2F3A))
            oval(0.615f, -0.01f, 0.05f, 0.05f, Color(0xFF2B2F3A))
            oval(0.755f, 0.02f, 0.05f, 0.05f, Color(0xFF2B2F3A))
            rect(0.36f, 0.52f, 0.2f, 0.03f, Color(0xFFFFFFFF))
            rect(0.38f, 0.6f, 0.2f, 0.03f, Color(0xFFFFFFFF))
        }
        // Quran zoo: a crow
        JourneySprite.ZooCrow -> {
            rect(0.4f, 0.72f, 0.03f, 0.16f, Color(0xFF6B7280))
            rect(0.5f, 0.72f, 0.03f, 0.16f, Color(0xFF6B7280))
            poly(Color(0xFF2B2F3A), 0.26f to 0.5f, 0.06f to 0.42f, 0.1f to 0.62f, 0.3f to 0.62f)
            oval(0.22f, 0.38f, 0.5f, 0.38f, Color(0xFF3A3F4C))
            oval(0.56f, 0.22f, 0.26f, 0.26f, Color(0xFF3A3F4C))
            poly(Color(0xFF6B7280), 0.8f to 0.3f, 0.96f to 0.36f, 0.8f to 0.42f)
            poly(Color(0xFF2B2F3A), 0.3f to 0.5f, 0.56f to 0.46f, 0.6f to 0.66f, 0.36f to 0.7f)
            oval(0.66f, 0.28f, 0.06f, 0.06f, Color(0xFFFFFFFF))
            oval(0.678f, 0.298f, 0.03f, 0.03f, Color(0xFF2B2F3A))
        }
        // Quran zoo: a flock of three small birds
        JourneySprite.ZooAbabil -> {
            rect(0.22f, 0.44f, 0.015f, 0.08f, Color(0xFFE8B33A))
            rect(0.27f, 0.44f, 0.015f, 0.08f, Color(0xFFE8B33A))
            poly(Color(0xFF3A5A94), 0.15f to 0.33f, 0.05f to 0.29f, 0.07f to 0.39f, 0.17f to 0.39f)
            oval(0.13f, 0.27f, 0.25f, 0.19f, Color(0xFF5E7FB5))
            oval(0.3f, 0.19f, 0.13f, 0.13f, Color(0xFF5E7FB5))
            poly(Color(0xFFE8B33A), 0.42f to 0.23f, 0.5f to 0.26f, 0.42f to 0.29f)
            poly(Color(0xFF3A5A94), 0.17f to 0.33f, 0.3f to 0.31f, 0.32f to 0.41f, 0.2f to 0.43f)
            oval(0.35f, 0.22f, 0.03f, 0.03f, Color(0xFFFFFFFF))
            oval(0.359f, 0.229f, 0.015f, 0.015f, Color(0xFF2B2F3A))
            rect(0.66f, 0.36f, 0.015f, 0.08f, Color(0xFFE8B33A))
            rect(0.71f, 0.36f, 0.015f, 0.08f, Color(0xFFE8B33A))
            poly(Color(0xFF3A5A94), 0.59f to 0.25f, 0.49f to 0.21f, 0.51f to 0.31f, 0.61f to 0.31f)
            oval(0.57f, 0.19f, 0.25f, 0.19f, Color(0xFF5E7FB5))
            oval(0.74f, 0.11f, 0.13f, 0.13f, Color(0xFF5E7FB5))
            poly(Color(0xFFE8B33A), 0.86f to 0.15f, 0.94f to 0.18f, 0.86f to 0.21f)
            poly(Color(0xFF3A5A94), 0.61f to 0.25f, 0.74f to 0.23f, 0.76f to 0.33f, 0.64f to 0.35f)
            oval(0.79f, 0.14f, 0.03f, 0.03f, Color(0xFFFFFFFF))
            oval(0.799f, 0.149f, 0.015f, 0.015f, Color(0xFF2B2F3A))
            rect(0.46f, 0.82f, 0.015f, 0.08f, Color(0xFFE8B33A))
            rect(0.51f, 0.82f, 0.015f, 0.08f, Color(0xFFE8B33A))
            poly(Color(0xFF3A5A94), 0.39f to 0.71f, 0.29f to 0.67f, 0.31f to 0.77f, 0.41f to 0.77f)
            oval(0.37f, 0.65f, 0.25f, 0.19f, Color(0xFF5E7FB5))
            oval(0.54f, 0.57f, 0.13f, 0.13f, Color(0xFF5E7FB5))
            poly(Color(0xFFE8B33A), 0.66f to 0.61f, 0.74f to 0.64f, 0.66f to 0.67f)
            poly(Color(0xFF3A5A94), 0.41f to 0.71f, 0.54f to 0.69f, 0.56f to 0.79f, 0.44f to 0.81f)
            oval(0.59f, 0.6f, 0.03f, 0.03f, Color(0xFFFFFFFF))
            oval(0.599f, 0.609f, 0.015f, 0.015f, Color(0xFF2B2F3A))
        }
        // Quran zoo: a quail
        JourneySprite.ZooQuail -> {
            rect(0.4f, 0.72f, 0.03f, 0.16f, Color(0xFFE8B33A))
            rect(0.5f, 0.72f, 0.03f, 0.16f, Color(0xFFE8B33A))
            poly(Color(0xFF8F5F36), 0.26f to 0.5f, 0.06f to 0.42f, 0.1f to 0.62f, 0.3f to 0.62f)
            oval(0.22f, 0.38f, 0.5f, 0.38f, Color(0xFFB08A62))
            oval(0.56f, 0.22f, 0.26f, 0.26f, Color(0xFFB08A62))
            poly(Color(0xFFE8B33A), 0.8f to 0.3f, 0.96f to 0.36f, 0.8f to 0.42f)
            poly(Color(0xFF8F5F36), 0.3f to 0.5f, 0.56f to 0.46f, 0.6f to 0.66f, 0.36f to 0.7f)
            oval(0.66f, 0.28f, 0.06f, 0.06f, Color(0xFFFFFFFF))
            oval(0.678f, 0.298f, 0.03f, 0.03f, Color(0xFF2B2F3A))
            poly(Color(0xFF8F5F36), 0.68f to 0.22f, 0.72f to 0.08f, 0.78f to 0.1f, 0.74f to 0.24f)
            rect(0.36f, 0.52f, 0.2f, 0.03f, Color(0xFFFFFFFF))
            rect(0.38f, 0.6f, 0.2f, 0.03f, Color(0xFFFFFFFF))
        }
        // Quran zoo: a dog
        JourneySprite.ZooDog -> {
            rect(0.24f, 0.642f, 0.07f, 0.298f, Color(0xFFA9824F), 0.03f)
            rect(0.36f, 0.642f, 0.07f, 0.298f, Color(0xFFA9824F), 0.03f)
            rect(0.5f, 0.642f, 0.07f, 0.298f, Color(0xFFA9824F), 0.03f)
            rect(0.62f, 0.642f, 0.07f, 0.298f, Color(0xFFA9824F), 0.03f)
            poly(Color(0xFFA9824F), 0.19f to 0.54f, 0.12f to 0.32f, 0.16f to 0.31f, 0.23f to 0.5f)
            oval(0.16f, 0.46f, 0.58f, 0.26f, Color(0xFFD9A86C))
            poly(Color(0xFFD9A86C), 0.54f to 0.52f, 0.71f to 0.4f, 0.834f to 0.46f, 0.72f to 0.603f)
            oval(0.66f, 0.32f, 0.09f, 0.16f, Color(0xFFA9824F))
            oval(0.68f, 0.3f, 0.22f, 0.2f, Color(0xFFD9A86C))
            oval(0.801f, 0.35f, 0.05f, 0.05f, Color(0xFFFFFFFF))
            oval(0.816f, 0.365f, 0.025f, 0.025f, Color(0xFF2B2F3A))
            oval(0.869f, 0.41f, 0.03f, 0.03f, Color(0xFF2B2F3A))
        }
        // Quran zoo: a wolf
        JourneySprite.ZooWolf -> {
            rect(0.22f, 0.624f, 0.07f, 0.316f, Color(0xFF6B7280), 0.03f)
            rect(0.34f, 0.624f, 0.07f, 0.316f, Color(0xFF6B7280), 0.03f)
            rect(0.52f, 0.624f, 0.07f, 0.316f, Color(0xFF6B7280), 0.03f)
            rect(0.64f, 0.624f, 0.07f, 0.316f, Color(0xFF6B7280), 0.03f)
            oval(0.02f, 0.42f, 0.2f, 0.14f, Color(0xFF6B7280))
            oval(0.14f, 0.4f, 0.62f, 0.32f, Color(0xFF8D939B))
            poly(Color(0xFF8D939B), 0.56f to 0.46f, 0.71f to 0.36f, 0.848f to 0.42f, 0.74f to 0.576f)
            poly(Color(0xFF6B7280), 0.7f to 0.31f, 0.73f to 0.18f, 0.78f to 0.29f)
            oval(0.68f, 0.26f, 0.24f, 0.2f, Color(0xFF8D939B))
            oval(0.812f, 0.31f, 0.05f, 0.05f, Color(0xFFFFFFFF))
            oval(0.827f, 0.325f, 0.025f, 0.025f, Color(0xFF2B2F3A))
            oval(0.886f, 0.37f, 0.03f, 0.03f, Color(0xFF2B2F3A))
            poly(Color(0xFFE9EEF5), 0.8f to 0.36f, 0.92f to 0.38f, 0.8f to 0.44f)
        }
        // Quran zoo: a termite
        JourneySprite.ZooTermite -> {
            oval(0.12f, 0.46f, 0.3f, 0.24f, Color(0xFFEAD9B0))
            oval(0.36f, 0.48f, 0.22f, 0.2f, Color(0xFFE3CC98))
            oval(0.54f, 0.44f, 0.26f, 0.26f, Color(0xFFD9B77E))
            poly(Color(0xFF8F5F36), 0.76f to 0.5f, 0.9f to 0.44f, 0.78f to 0.56f)
            poly(Color(0xFF8F5F36), 0.76f to 0.6f, 0.9f to 0.66f, 0.76f to 0.64f)
            rect(0.24f, 0.68f, 0.02f, 0.12f, Color(0xFFA9824F))
            rect(0.4f, 0.66f, 0.02f, 0.12f, Color(0xFFA9824F))
            rect(0.5f, 0.66f, 0.02f, 0.12f, Color(0xFFA9824F))
            oval(0.64f, 0.48f, 0.06f, 0.06f, Color(0xFFFFFFFF))
            oval(0.658f, 0.498f, 0.03f, 0.03f, Color(0xFF2B2F3A))
        }
        // Quran zoo album sticker: a camel, in a gold ring
        JourneySprite.ZooStickerCamel -> {
            oval(0.02f, 0.02f, 0.96f, 0.96f, Color(0xFFE8B33A))
            oval(0.07f, 0.07f, 0.86f, 0.86f, Color(0xFFFFFFFF))
            rect(0.326f, 0.577f, 0.043f, 0.196f, Color(0xFFA9824F), 0.019f)
            rect(0.401f, 0.577f, 0.043f, 0.196f, Color(0xFFA9824F), 0.019f)
            rect(0.512f, 0.577f, 0.043f, 0.196f, Color(0xFFA9824F), 0.019f)
            rect(0.587f, 0.577f, 0.043f, 0.196f, Color(0xFFA9824F), 0.019f)
            poly(Color(0xFFA9824F), 0.289f to 0.5f, 0.24f to 0.624f, 0.258f to 0.636f, 0.308f to 0.525f)
            oval(0.277f, 0.438f, 0.384f, 0.198f, Color(0xFFC9A56A))
            poly(Color(0xFFC9A56A), 0.537f to 0.475f, 0.655f to 0.289f, 0.723f to 0.319f, 0.649f to 0.547f)
            poly(Color(0xFFA9824F), 0.649f to 0.271f, 0.667f to 0.19f, 0.698f to 0.258f)
            oval(0.636f, 0.24f, 0.124f, 0.099f, Color(0xFFC9A56A))
            oval(0.705f, 0.264f, 0.031f, 0.031f, Color(0xFFFFFFFF))
            oval(0.714f, 0.274f, 0.015f, 0.015f, Color(0xFF2B2F3A))
            oval(0.743f, 0.294f, 0.019f, 0.019f, Color(0xFF2B2F3A))
            oval(0.376f, 0.339f, 0.186f, 0.161f, Color(0xFFC9A56A))
        }
        // Quran zoo album sticker: a she-camel with a red cloth, in a gold ring
        JourneySprite.ZooStickerSheCamel -> {
            oval(0.02f, 0.02f, 0.96f, 0.96f, Color(0xFFE8B33A))
            oval(0.07f, 0.07f, 0.86f, 0.86f, Color(0xFFFFFFFF))
            rect(0.326f, 0.577f, 0.043f, 0.196f, Color(0xFFC9A56A), 0.019f)
            rect(0.401f, 0.577f, 0.043f, 0.196f, Color(0xFFC9A56A), 0.019f)
            rect(0.512f, 0.577f, 0.043f, 0.196f, Color(0xFFC9A56A), 0.019f)
            rect(0.587f, 0.577f, 0.043f, 0.196f, Color(0xFFC9A56A), 0.019f)
            poly(Color(0xFFC9A56A), 0.289f to 0.5f, 0.24f to 0.624f, 0.258f to 0.636f, 0.308f to 0.525f)
            oval(0.277f, 0.438f, 0.384f, 0.198f, Color(0xFFE3C99A))
            poly(Color(0xFFE3C99A), 0.537f to 0.475f, 0.655f to 0.289f, 0.723f to 0.319f, 0.649f to 0.547f)
            poly(Color(0xFFC9A56A), 0.649f to 0.271f, 0.667f to 0.19f, 0.698f to 0.258f)
            oval(0.636f, 0.24f, 0.124f, 0.099f, Color(0xFFE3C99A))
            oval(0.705f, 0.264f, 0.031f, 0.031f, Color(0xFFFFFFFF))
            oval(0.714f, 0.274f, 0.015f, 0.015f, Color(0xFF2B2F3A))
            oval(0.743f, 0.294f, 0.019f, 0.019f, Color(0xFF2B2F3A))
            oval(0.376f, 0.339f, 0.186f, 0.161f, Color(0xFFE3C99A))
            rect(0.376f, 0.438f, 0.186f, 0.043f, Color(0xFFD9534F), 0.012f)
        }
        // Quran zoo album sticker: an elephant, in a gold ring
        JourneySprite.ZooStickerElephant -> {
            oval(0.02f, 0.02f, 0.96f, 0.96f, Color(0xFFE8B33A))
            oval(0.07f, 0.07f, 0.86f, 0.86f, Color(0xFFFFFFFF))
            rect(0.302f, 0.558f, 0.043f, 0.215f, Color(0xFF7F8894), 0.019f)
            rect(0.376f, 0.558f, 0.043f, 0.215f, Color(0xFF7F8894), 0.019f)
            rect(0.5f, 0.558f, 0.043f, 0.215f, Color(0xFF7F8894), 0.019f)
            rect(0.574f, 0.558f, 0.043f, 0.215f, Color(0xFF7F8894), 0.019f)
            poly(Color(0xFF7F8894), 0.264f to 0.438f, 0.215f to 0.562f, 0.233f to 0.574f, 0.283f to 0.463f)
            oval(0.252f, 0.376f, 0.397f, 0.26f, Color(0xFF9AA3AE))
            oval(0.574f, 0.314f, 0.186f, 0.186f, Color(0xFF9AA3AE))
            oval(0.677f, 0.361f, 0.031f, 0.031f, Color(0xFFFFFFFF))
            oval(0.686f, 0.37f, 0.015f, 0.015f, Color(0xFF2B2F3A))
            oval(0.734f, 0.416f, 0.019f, 0.019f, Color(0xFF2B2F3A))
            oval(0.5f, 0.314f, 0.124f, 0.198f, Color(0xFF7F8894))
            poly(Color(0xFF9AA3AE), 0.711f to 0.413f, 0.773f to 0.438f, 0.773f to 0.649f, 0.723f to 0.661f, 0.723f to 0.5f, 0.686f to 0.475f)
            poly(Color(0xFFFFFFFF), 0.674f to 0.475f, 0.748f to 0.512f, 0.686f to 0.5f)
        }
        // Quran zoo album sticker: a horse, in a gold ring
        JourneySprite.ZooStickerHorse -> {
            oval(0.02f, 0.02f, 0.96f, 0.96f, Color(0xFFE8B33A))
            oval(0.07f, 0.07f, 0.86f, 0.86f, Color(0xFFFFFFFF))
            rect(0.326f, 0.577f, 0.043f, 0.196f, Color(0xFF5E3D22), 0.019f)
            rect(0.401f, 0.577f, 0.043f, 0.196f, Color(0xFF5E3D22), 0.019f)
            rect(0.512f, 0.577f, 0.043f, 0.196f, Color(0xFF5E3D22), 0.019f)
            rect(0.587f, 0.577f, 0.043f, 0.196f, Color(0xFF5E3D22), 0.019f)
            poly(Color(0xFF5E3D22), 0.295f to 0.475f, 0.215f to 0.562f, 0.227f to 0.748f, 0.264f to 0.748f, 0.258f to 0.574f, 0.314f to 0.512f)
            oval(0.277f, 0.438f, 0.384f, 0.198f, Color(0xFF8F5F36))
            poly(Color(0xFF8F5F36), 0.537f to 0.475f, 0.643f to 0.333f, 0.719f to 0.366f, 0.649f to 0.547f)
            poly(Color(0xFF5E3D22), 0.636f to 0.308f, 0.655f to 0.227f, 0.686f to 0.295f)
            oval(0.624f, 0.277f, 0.136f, 0.112f, Color(0xFF8F5F36))
            oval(0.699f, 0.305f, 0.031f, 0.031f, Color(0xFFFFFFFF))
            oval(0.708f, 0.314f, 0.015f, 0.015f, Color(0xFF2B2F3A))
            oval(0.741f, 0.338f, 0.019f, 0.019f, Color(0xFF2B2F3A))
            poly(Color(0xFF5E3D22), 0.562f to 0.376f, 0.624f to 0.277f, 0.661f to 0.289f, 0.599f to 0.438f)
        }
        // Quran zoo album sticker: a friendly coiled snake, in a gold ring
        JourneySprite.ZooStickerSnake -> {
            oval(0.02f, 0.02f, 0.96f, 0.96f, Color(0xFFE8B33A))
            oval(0.07f, 0.07f, 0.86f, 0.86f, Color(0xFFFFFFFF))
            oval(0.277f, 0.5f, 0.409f, 0.223f, Color(0xFF5FAE57))
            oval(0.351f, 0.55f, 0.26f, 0.124f, Color(0xFF8FD07A))
            oval(0.413f, 0.574f, 0.136f, 0.062f, Color(0xFF5FAE57))
            poly(Color(0xFF5FAE57), 0.574f to 0.537f, 0.562f to 0.401f, 0.649f to 0.401f, 0.674f to 0.562f)
            oval(0.525f, 0.314f, 0.186f, 0.136f, Color(0xFF5FAE57))
            oval(0.574f, 0.339f, 0.037f, 0.037f, Color(0xFFFFFFFF))
            oval(0.586f, 0.35f, 0.019f, 0.019f, Color(0xFF2B2F3A))
            oval(0.649f, 0.339f, 0.037f, 0.037f, Color(0xFFFFFFFF))
            oval(0.66f, 0.35f, 0.019f, 0.019f, Color(0xFF2B2F3A))
            oval(0.562f, 0.413f, 0.031f, 0.025f, Color(0xFFF2A7B0))
            oval(0.661f, 0.413f, 0.031f, 0.025f, Color(0xFFF2A7B0))
            oval(0.314f, 0.5f, 0.043f, 0.031f, Color(0xFFF6C445))
            oval(0.463f, 0.5f, 0.043f, 0.031f, Color(0xFFF6C445))
            oval(0.599f, 0.599f, 0.043f, 0.031f, Color(0xFFF6C445))
        }
        // Quran zoo album sticker: a cow, in a gold ring
        JourneySprite.ZooStickerCow -> {
            oval(0.02f, 0.02f, 0.96f, 0.96f, Color(0xFFE8B33A))
            oval(0.07f, 0.07f, 0.86f, 0.86f, Color(0xFFFFFFFF))
            rect(0.326f, 0.577f, 0.043f, 0.196f, Color(0xFFC6CBD2), 0.019f)
            rect(0.401f, 0.577f, 0.043f, 0.196f, Color(0xFFC6CBD2), 0.019f)
            rect(0.512f, 0.577f, 0.043f, 0.196f, Color(0xFFC6CBD2), 0.019f)
            rect(0.587f, 0.577f, 0.043f, 0.196f, Color(0xFFC6CBD2), 0.019f)
            poly(Color(0xFFC6CBD2), 0.289f to 0.5f, 0.24f to 0.624f, 0.258f to 0.636f, 0.308f to 0.525f)
            oval(0.277f, 0.438f, 0.384f, 0.198f, Color(0xFFF4F6FA))
            poly(Color(0xFFF4F6FA), 0.537f to 0.475f, 0.63f to 0.395f, 0.716f to 0.436f, 0.649f to 0.547f)
            oval(0.599f, 0.339f, 0.056f, 0.099f, Color(0xFFC6CBD2))
            oval(0.612f, 0.326f, 0.149f, 0.136f, Color(0xFFF4F6FA))
            oval(0.693f, 0.361f, 0.031f, 0.031f, Color(0xFFFFFFFF))
            oval(0.703f, 0.37f, 0.015f, 0.015f, Color(0xFF2B2F3A))
            oval(0.74f, 0.401f, 0.019f, 0.019f, Color(0xFF2B2F3A))
            oval(0.351f, 0.463f, 0.099f, 0.087f, Color(0xFF6E4526))
            oval(0.488f, 0.512f, 0.087f, 0.074f, Color(0xFF6E4526))
            oval(0.711f, 0.401f, 0.062f, 0.062f, Color(0xFFF2A7B0))
            poly(Color(0xFFE3D7B0), 0.636f to 0.326f, 0.624f to 0.264f, 0.655f to 0.314f)
            poly(Color(0xFFE3D7B0), 0.711f to 0.326f, 0.736f to 0.264f, 0.736f to 0.326f)
        }
        // Quran zoo album sticker: a ram with curled horns, in a gold ring
        JourneySprite.ZooStickerRam -> {
            oval(0.02f, 0.02f, 0.96f, 0.96f, Color(0xFFE8B33A))
            oval(0.07f, 0.07f, 0.86f, 0.86f, Color(0xFFFFFFFF))
            rect(0.326f, 0.577f, 0.043f, 0.196f, Color(0xFF6E4526), 0.019f)
            rect(0.401f, 0.577f, 0.043f, 0.196f, Color(0xFF6E4526), 0.019f)
            rect(0.512f, 0.577f, 0.043f, 0.196f, Color(0xFF6E4526), 0.019f)
            rect(0.587f, 0.577f, 0.043f, 0.196f, Color(0xFF6E4526), 0.019f)
            poly(Color(0xFFD8CFBD), 0.289f to 0.5f, 0.24f to 0.624f, 0.258f to 0.636f, 0.308f to 0.525f)
            oval(0.277f, 0.438f, 0.384f, 0.198f, Color(0xFFF3EDE0))
            poly(Color(0xFFF3EDE0), 0.537f to 0.475f, 0.63f to 0.401f, 0.707f to 0.438f, 0.649f to 0.547f)
            oval(0.612f, 0.339f, 0.136f, 0.124f, Color(0xFFF3EDE0))
            oval(0.687f, 0.37f, 0.031f, 0.031f, Color(0xFFFFFFFF))
            oval(0.696f, 0.379f, 0.015f, 0.015f, Color(0xFF2B2F3A))
            oval(0.729f, 0.407f, 0.019f, 0.019f, Color(0xFF2B2F3A))
            oval(0.587f, 0.314f, 0.112f, 0.112f, Color(0xFF8F5F36))
            oval(0.612f, 0.339f, 0.062f, 0.062f, Color(0xFFC9A56A))
            oval(0.314f, 0.413f, 0.099f, 0.087f, Color(0xFFFFFFFF))
            oval(0.413f, 0.401f, 0.099f, 0.087f, Color(0xFFFFFFFF))
            oval(0.5f, 0.426f, 0.099f, 0.087f, Color(0xFFFFFFFF))
        }
        // Quran zoo album sticker: a sheep, in a gold ring
        JourneySprite.ZooStickerSheep -> {
            oval(0.02f, 0.02f, 0.96f, 0.96f, Color(0xFFE8B33A))
            oval(0.07f, 0.07f, 0.86f, 0.86f, Color(0xFFFFFFFF))
            rect(0.413f, 0.574f, 0.043f, 0.161f, Color(0xFF2A2D37), 0.019f)
            rect(0.562f, 0.574f, 0.043f, 0.161f, Color(0xFF2A2D37), 0.019f)
            rect(0.351f, 0.587f, 0.046f, 0.174f, Color(0xFF3B3F4C), 0.019f)
            rect(0.512f, 0.587f, 0.046f, 0.174f, Color(0xFF3B3F4C), 0.019f)
            oval(0.227f, 0.438f, 0.087f, 0.081f, Color(0xFFFFFFFF))
            oval(0.277f, 0.413f, 0.384f, 0.248f, Color(0xFFE3E6EC))
            oval(0.264f, 0.376f, 0.161f, 0.174f, Color(0xFFFFFFFF))
            oval(0.351f, 0.314f, 0.174f, 0.174f, Color(0xFFFFFFFF))
            oval(0.463f, 0.314f, 0.174f, 0.174f, Color(0xFFFFFFFF))
            oval(0.537f, 0.376f, 0.149f, 0.161f, Color(0xFFFFFFFF))
            oval(0.302f, 0.376f, 0.347f, 0.211f, Color(0xFFFFFFFF))
            oval(0.314f, 0.5f, 0.124f, 0.112f, Color(0xFFE3E6EC))
            oval(0.438f, 0.512f, 0.124f, 0.112f, Color(0xFFE3E6EC))
            oval(0.624f, 0.376f, 0.124f, 0.167f, Color(0xFF3B3F4C))
            oval(0.587f, 0.401f, 0.068f, 0.043f, Color(0xFF3B3F4C))
            oval(0.612f, 0.326f, 0.118f, 0.087f, Color(0xFFFFFFFF))
            oval(0.695f, 0.432f, 0.022f, 0.022f, Color(0xFFFFFFFF))
        }
        // Quran zoo album sticker: a donkey, in a gold ring
        JourneySprite.ZooStickerDonkey -> {
            oval(0.02f, 0.02f, 0.96f, 0.96f, Color(0xFFE8B33A))
            oval(0.07f, 0.07f, 0.86f, 0.86f, Color(0xFFFFFFFF))
            rect(0.326f, 0.577f, 0.043f, 0.196f, Color(0xFF8D939B), 0.019f)
            rect(0.401f, 0.577f, 0.043f, 0.196f, Color(0xFF8D939B), 0.019f)
            rect(0.512f, 0.577f, 0.043f, 0.196f, Color(0xFF8D939B), 0.019f)
            rect(0.587f, 0.577f, 0.043f, 0.196f, Color(0xFF8D939B), 0.019f)
            poly(Color(0xFF8D939B), 0.289f to 0.5f, 0.24f to 0.624f, 0.258f to 0.636f, 0.308f to 0.525f)
            oval(0.277f, 0.438f, 0.384f, 0.198f, Color(0xFFB4BCC6))
            poly(Color(0xFFB4BCC6), 0.537f to 0.475f, 0.63f to 0.376f, 0.707f to 0.413f, 0.649f to 0.547f)
            poly(Color(0xFF8D939B), 0.624f to 0.351f, 0.612f to 0.202f, 0.649f to 0.202f, 0.674f to 0.333f)
            oval(0.612f, 0.314f, 0.136f, 0.124f, Color(0xFFB4BCC6))
            oval(0.687f, 0.345f, 0.031f, 0.031f, Color(0xFFFFFFFF))
            oval(0.696f, 0.354f, 0.015f, 0.015f, Color(0xFF2B2F3A))
            oval(0.729f, 0.382f, 0.019f, 0.019f, Color(0xFF2B2F3A))
            oval(0.686f, 0.364f, 0.074f, 0.074f, Color(0xFFE9EEF5))
        }
        // Quran zoo album sticker: a bee, in a gold ring
        JourneySprite.ZooStickerBee -> {
            oval(0.02f, 0.02f, 0.96f, 0.96f, Color(0xFFE8B33A))
            oval(0.07f, 0.07f, 0.86f, 0.86f, Color(0xFFFFFFFF))
            oval(0.512f, 0.277f, 0.161f, 0.186f, Color(0xFFDCE8FA))
            oval(0.401f, 0.264f, 0.161f, 0.186f, Color(0xFFEEF4FD))
            oval(0.302f, 0.413f, 0.372f, 0.248f, Color(0xFFF6C445))
            rect(0.413f, 0.426f, 0.043f, 0.223f, Color(0xFF2B2F3A), 0.012f)
            rect(0.512f, 0.419f, 0.043f, 0.236f, Color(0xFF2B2F3A), 0.012f)
            oval(0.599f, 0.45f, 0.136f, 0.161f, Color(0xFFF6C445))
            poly(Color(0xFF2B2F3A), 0.302f to 0.512f, 0.227f to 0.537f, 0.302f to 0.562f)
            oval(0.649f, 0.475f, 0.043f, 0.043f, Color(0xFFFFFFFF))
            oval(0.662f, 0.488f, 0.022f, 0.022f, Color(0xFF2B2F3A))
            poly(Color(0xFF2B2F3A), 0.661f to 0.45f, 0.686f to 0.364f, 0.698f to 0.37f, 0.68f to 0.457f)
        }
        // Quran zoo album sticker: an ant, in a gold ring
        JourneySprite.ZooStickerAnt -> {
            oval(0.02f, 0.02f, 0.96f, 0.96f, Color(0xFFE8B33A))
            oval(0.07f, 0.07f, 0.86f, 0.86f, Color(0xFFFFFFFF))
            poly(Color(0xFF3A2A22), 0.438f to 0.562f, 0.457f to 0.562f, 0.413f to 0.711f, 0.395f to 0.711f)
            poly(Color(0xFF3A2A22), 0.481f to 0.562f, 0.5f to 0.562f, 0.5f to 0.723f, 0.481f to 0.723f)
            poly(Color(0xFF3A2A22), 0.537f to 0.562f, 0.556f to 0.562f, 0.612f to 0.711f, 0.593f to 0.711f)
            poly(Color(0xFF3A2A22), 0.289f to 0.463f, 0.308f to 0.457f, 0.264f to 0.326f, 0.246f to 0.339f)
            poly(Color(0xFF3A2A22), 0.339f to 0.45f, 0.357f to 0.457f, 0.376f to 0.326f, 0.357f to 0.32f)
            oval(0.24f, 0.438f, 0.161f, 0.149f, Color(0xFF3A2A22))
            oval(0.388f, 0.463f, 0.136f, 0.112f, Color(0xFF3A2A22))
            oval(0.512f, 0.401f, 0.236f, 0.198f, Color(0xFF3A2A22))
            oval(0.271f, 0.475f, 0.037f, 0.037f, Color(0xFFFFFFFF))
        }
        // Quran zoo album sticker: a spider, in a gold ring
        JourneySprite.ZooStickerSpider -> {
            oval(0.02f, 0.02f, 0.96f, 0.96f, Color(0xFFE8B33A))
            oval(0.07f, 0.07f, 0.86f, 0.86f, Color(0xFFFFFFFF))
            poly(Color(0xFF4A3B5C), 0.5f to 0.525f, 0.289f to 0.401f, 0.289f to 0.426f, 0.5f to 0.55f)
            poly(Color(0xFF4A3B5C), 0.5f to 0.525f, 0.252f to 0.512f, 0.252f to 0.537f, 0.5f to 0.55f)
            poly(Color(0xFF4A3B5C), 0.5f to 0.525f, 0.264f to 0.624f, 0.264f to 0.649f, 0.5f to 0.55f)
            poly(Color(0xFF4A3B5C), 0.5f to 0.525f, 0.326f to 0.711f, 0.326f to 0.736f, 0.5f to 0.55f)
            poly(Color(0xFF4A3B5C), 0.5f to 0.525f, 0.711f to 0.401f, 0.711f to 0.426f, 0.5f to 0.55f)
            poly(Color(0xFF4A3B5C), 0.5f to 0.525f, 0.748f to 0.512f, 0.748f to 0.537f, 0.5f to 0.55f)
            poly(Color(0xFF4A3B5C), 0.5f to 0.525f, 0.736f to 0.624f, 0.736f to 0.649f, 0.5f to 0.55f)
            poly(Color(0xFF4A3B5C), 0.5f to 0.525f, 0.674f to 0.711f, 0.674f to 0.736f, 0.5f to 0.55f)
            oval(0.376f, 0.426f, 0.248f, 0.248f, Color(0xFF5E4B7A))
            oval(0.426f, 0.339f, 0.149f, 0.136f, Color(0xFF5E4B7A))
            oval(0.45f, 0.364f, 0.037f, 0.037f, Color(0xFFFFFFFF))
            oval(0.462f, 0.375f, 0.019f, 0.019f, Color(0xFF2B2F3A))
            oval(0.512f, 0.364f, 0.037f, 0.037f, Color(0xFFFFFFFF))
            oval(0.524f, 0.375f, 0.019f, 0.019f, Color(0xFF2B2F3A))
            oval(0.463f, 0.5f, 0.074f, 0.062f, Color(0xFF8A75AD))
        }
        // Quran zoo album sticker: a fly, in a gold ring
        JourneySprite.ZooStickerFly -> {
            oval(0.02f, 0.02f, 0.96f, 0.96f, Color(0xFFE8B33A))
            oval(0.07f, 0.07f, 0.86f, 0.86f, Color(0xFFFFFFFF))
            oval(0.314f, 0.314f, 0.223f, 0.149f, Color(0xFFDCE8FA))
            oval(0.463f, 0.314f, 0.223f, 0.149f, Color(0xFFEEF4FD))
            oval(0.376f, 0.438f, 0.248f, 0.198f, Color(0xFF6B7280))
            oval(0.562f, 0.45f, 0.124f, 0.136f, Color(0xFF4A4F5A))
            oval(0.599f, 0.463f, 0.056f, 0.062f, Color(0xFFD9534F))
            oval(0.636f, 0.5f, 0.043f, 0.05f, Color(0xFFD9534F))
            rect(0.438f, 0.624f, 0.012f, 0.074f, Color(0xFF2B2F3A))
            rect(0.5f, 0.624f, 0.012f, 0.074f, Color(0xFF2B2F3A))
            rect(0.55f, 0.612f, 0.012f, 0.074f, Color(0xFF2B2F3A))
        }
        // Quran zoo album sticker: a gnat, in a gold ring
        JourneySprite.ZooStickerGnat -> {
            oval(0.02f, 0.02f, 0.96f, 0.96f, Color(0xFFE8B33A))
            oval(0.07f, 0.07f, 0.86f, 0.86f, Color(0xFFFFFFFF))
            oval(0.376f, 0.339f, 0.186f, 0.099f, Color(0xFFEEF4FD))
            oval(0.463f, 0.351f, 0.186f, 0.099f, Color(0xFFDCE8FA))
            oval(0.401f, 0.45f, 0.223f, 0.087f, Color(0xFF8D939B))
            oval(0.587f, 0.438f, 0.087f, 0.087f, Color(0xFF6B7280))
            poly(Color(0xFF2B2F3A), 0.661f to 0.475f, 0.76f to 0.5f, 0.661f to 0.494f)
            poly(Color(0xFF2B2F3A), 0.45f to 0.525f, 0.401f to 0.698f, 0.413f to 0.698f, 0.469f to 0.531f)
            poly(Color(0xFF2B2F3A), 0.512f to 0.531f, 0.512f to 0.711f, 0.525f to 0.711f, 0.531f to 0.531f)
            poly(Color(0xFF2B2F3A), 0.562f to 0.525f, 0.624f to 0.698f, 0.636f to 0.692f, 0.581f to 0.519f)
            oval(0.612f, 0.45f, 0.031f, 0.031f, Color(0xFFFFFFFF))
            oval(0.621f, 0.46f, 0.015f, 0.015f, Color(0xFF2B2F3A))
        }
        // Quran zoo album sticker: a locust, in a gold ring
        JourneySprite.ZooStickerLocust -> {
            oval(0.02f, 0.02f, 0.96f, 0.96f, Color(0xFFE8B33A))
            oval(0.07f, 0.07f, 0.86f, 0.86f, Color(0xFFFFFFFF))
            poly(Color(0xFF3F8F4A), 0.5f to 0.5f, 0.376f to 0.314f, 0.413f to 0.302f, 0.537f to 0.475f)
            poly(Color(0xFF3F8F4A), 0.376f to 0.314f, 0.314f to 0.574f, 0.345f to 0.581f, 0.413f to 0.326f)
            oval(0.277f, 0.45f, 0.384f, 0.124f, Color(0xFF6FBF5E))
            oval(0.314f, 0.426f, 0.273f, 0.074f, Color(0xFF8FD07A))
            oval(0.612f, 0.413f, 0.124f, 0.136f, Color(0xFF6FBF5E))
            poly(Color(0xFF2B2F3A), 0.686f to 0.426f, 0.748f to 0.314f, 0.76f to 0.32f, 0.705f to 0.438f)
            rect(0.438f, 0.562f, 0.012f, 0.099f, Color(0xFF3F8F4A))
            rect(0.537f, 0.562f, 0.012f, 0.099f, Color(0xFF3F8F4A))
            oval(0.661f, 0.438f, 0.037f, 0.037f, Color(0xFFFFFFFF))
            oval(0.672f, 0.449f, 0.019f, 0.019f, Color(0xFF2B2F3A))
        }
        // Quran zoo album sticker: a hoopoe with its crest, in a gold ring
        JourneySprite.ZooStickerHoopoe -> {
            oval(0.02f, 0.02f, 0.96f, 0.96f, Color(0xFFE8B33A))
            oval(0.07f, 0.07f, 0.86f, 0.86f, Color(0xFFFFFFFF))
            rect(0.438f, 0.636f, 0.019f, 0.099f, Color(0xFF8F5F36))
            rect(0.5f, 0.636f, 0.019f, 0.099f, Color(0xFF8F5F36))
            poly(Color(0xFF2B2F3A), 0.351f to 0.5f, 0.227f to 0.45f, 0.252f to 0.574f, 0.376f to 0.574f)
            oval(0.326f, 0.426f, 0.31f, 0.236f, Color(0xFFE8A04A))
            oval(0.537f, 0.326f, 0.161f, 0.161f, Color(0xFFE8A04A))
            poly(Color(0xFF8F5F36), 0.686f to 0.376f, 0.785f to 0.413f, 0.686f to 0.45f)
            poly(Color(0xFF2B2F3A), 0.376f to 0.5f, 0.537f to 0.475f, 0.562f to 0.599f, 0.413f to 0.624f)
            oval(0.599f, 0.364f, 0.037f, 0.037f, Color(0xFFFFFFFF))
            oval(0.61f, 0.375f, 0.019f, 0.019f, Color(0xFF2B2F3A))
            poly(Color(0xFFE8A04A), 0.562f to 0.339f, 0.5f to 0.215f, 0.574f to 0.277f, 0.587f to 0.19f, 0.624f to 0.277f, 0.674f to 0.215f, 0.661f to 0.339f)
            oval(0.488f, 0.202f, 0.031f, 0.031f, Color(0xFF2B2F3A))
            oval(0.571f, 0.184f, 0.031f, 0.031f, Color(0xFF2B2F3A))
            oval(0.658f, 0.202f, 0.031f, 0.031f, Color(0xFF2B2F3A))
            rect(0.413f, 0.512f, 0.124f, 0.019f, Color(0xFFFFFFFF))
            rect(0.426f, 0.562f, 0.124f, 0.019f, Color(0xFFFFFFFF))
        }
        // Quran zoo album sticker: a crow, in a gold ring
        JourneySprite.ZooStickerCrow -> {
            oval(0.02f, 0.02f, 0.96f, 0.96f, Color(0xFFE8B33A))
            oval(0.07f, 0.07f, 0.86f, 0.86f, Color(0xFFFFFFFF))
            rect(0.438f, 0.636f, 0.019f, 0.099f, Color(0xFF6B7280))
            rect(0.5f, 0.636f, 0.019f, 0.099f, Color(0xFF6B7280))
            poly(Color(0xFF2B2F3A), 0.351f to 0.5f, 0.227f to 0.45f, 0.252f to 0.574f, 0.376f to 0.574f)
            oval(0.326f, 0.426f, 0.31f, 0.236f, Color(0xFF3A3F4C))
            oval(0.537f, 0.326f, 0.161f, 0.161f, Color(0xFF3A3F4C))
            poly(Color(0xFF6B7280), 0.686f to 0.376f, 0.785f to 0.413f, 0.686f to 0.45f)
            poly(Color(0xFF2B2F3A), 0.376f to 0.5f, 0.537f to 0.475f, 0.562f to 0.599f, 0.413f to 0.624f)
            oval(0.599f, 0.364f, 0.037f, 0.037f, Color(0xFFFFFFFF))
            oval(0.61f, 0.375f, 0.019f, 0.019f, Color(0xFF2B2F3A))
        }
        // Quran zoo album sticker: a flock of three small birds, in a gold ring
        JourneySprite.ZooStickerAbabil -> {
            oval(0.02f, 0.02f, 0.96f, 0.96f, Color(0xFFE8B33A))
            oval(0.07f, 0.07f, 0.86f, 0.86f, Color(0xFFFFFFFF))
            rect(0.326f, 0.463f, 0.009f, 0.05f, Color(0xFFE8B33A))
            rect(0.357f, 0.463f, 0.009f, 0.05f, Color(0xFFE8B33A))
            poly(Color(0xFF3A5A94), 0.283f to 0.395f, 0.221f to 0.37f, 0.233f to 0.432f, 0.295f to 0.432f)
            oval(0.271f, 0.357f, 0.155f, 0.118f, Color(0xFF5E7FB5))
            oval(0.376f, 0.308f, 0.081f, 0.081f, Color(0xFF5E7FB5))
            poly(Color(0xFFE8B33A), 0.45f to 0.333f, 0.5f to 0.351f, 0.45f to 0.37f)
            poly(Color(0xFF3A5A94), 0.295f to 0.395f, 0.376f to 0.382f, 0.388f to 0.444f, 0.314f to 0.457f)
            oval(0.407f, 0.326f, 0.019f, 0.019f, Color(0xFFFFFFFF))
            oval(0.413f, 0.332f, 0.009f, 0.009f, Color(0xFF2B2F3A))
            rect(0.599f, 0.413f, 0.009f, 0.05f, Color(0xFFE8B33A))
            rect(0.63f, 0.413f, 0.009f, 0.05f, Color(0xFFE8B33A))
            poly(Color(0xFF3A5A94), 0.556f to 0.345f, 0.494f to 0.32f, 0.506f to 0.382f, 0.568f to 0.382f)
            oval(0.543f, 0.308f, 0.155f, 0.118f, Color(0xFF5E7FB5))
            oval(0.649f, 0.258f, 0.081f, 0.081f, Color(0xFF5E7FB5))
            poly(Color(0xFFE8B33A), 0.723f to 0.283f, 0.773f to 0.302f, 0.723f to 0.32f)
            poly(Color(0xFF3A5A94), 0.568f to 0.345f, 0.649f to 0.333f, 0.661f to 0.395f, 0.587f to 0.407f)
            oval(0.68f, 0.277f, 0.019f, 0.019f, Color(0xFFFFFFFF))
            oval(0.685f, 0.282f, 0.009f, 0.009f, Color(0xFF2B2F3A))
            rect(0.475f, 0.698f, 0.009f, 0.05f, Color(0xFFE8B33A))
            rect(0.506f, 0.698f, 0.009f, 0.05f, Color(0xFFE8B33A))
            poly(Color(0xFF3A5A94), 0.432f to 0.63f, 0.37f to 0.605f, 0.382f to 0.667f, 0.444f to 0.667f)
            oval(0.419f, 0.593f, 0.155f, 0.118f, Color(0xFF5E7FB5))
            oval(0.525f, 0.543f, 0.081f, 0.081f, Color(0xFF5E7FB5))
            poly(Color(0xFFE8B33A), 0.599f to 0.568f, 0.649f to 0.587f, 0.599f to 0.605f)
            poly(Color(0xFF3A5A94), 0.444f to 0.63f, 0.525f to 0.618f, 0.537f to 0.68f, 0.463f to 0.692f)
            oval(0.556f, 0.562f, 0.019f, 0.019f, Color(0xFFFFFFFF))
            oval(0.561f, 0.568f, 0.009f, 0.009f, Color(0xFF2B2F3A))
        }
        // Quran zoo album sticker: a quail, in a gold ring
        JourneySprite.ZooStickerQuail -> {
            oval(0.02f, 0.02f, 0.96f, 0.96f, Color(0xFFE8B33A))
            oval(0.07f, 0.07f, 0.86f, 0.86f, Color(0xFFFFFFFF))
            rect(0.438f, 0.636f, 0.019f, 0.099f, Color(0xFFE8B33A))
            rect(0.5f, 0.636f, 0.019f, 0.099f, Color(0xFFE8B33A))
            poly(Color(0xFF8F5F36), 0.351f to 0.5f, 0.227f to 0.45f, 0.252f to 0.574f, 0.376f to 0.574f)
            oval(0.326f, 0.426f, 0.31f, 0.236f, Color(0xFFB08A62))
            oval(0.537f, 0.326f, 0.161f, 0.161f, Color(0xFFB08A62))
            poly(Color(0xFFE8B33A), 0.686f to 0.376f, 0.785f to 0.413f, 0.686f to 0.45f)
            poly(Color(0xFF8F5F36), 0.376f to 0.5f, 0.537f to 0.475f, 0.562f to 0.599f, 0.413f to 0.624f)
            oval(0.599f, 0.364f, 0.037f, 0.037f, Color(0xFFFFFFFF))
            oval(0.61f, 0.375f, 0.019f, 0.019f, Color(0xFF2B2F3A))
            poly(Color(0xFF8F5F36), 0.612f to 0.326f, 0.636f to 0.24f, 0.674f to 0.252f, 0.649f to 0.339f)
            rect(0.413f, 0.512f, 0.124f, 0.019f, Color(0xFFFFFFFF))
            rect(0.426f, 0.562f, 0.124f, 0.019f, Color(0xFFFFFFFF))
        }
        // Quran zoo album sticker: a dog, in a gold ring
        JourneySprite.ZooStickerDog -> {
            oval(0.02f, 0.02f, 0.96f, 0.96f, Color(0xFFE8B33A))
            oval(0.07f, 0.07f, 0.86f, 0.86f, Color(0xFFFFFFFF))
            rect(0.339f, 0.588f, 0.043f, 0.185f, Color(0xFFA9824F), 0.019f)
            rect(0.413f, 0.588f, 0.043f, 0.185f, Color(0xFFA9824F), 0.019f)
            rect(0.5f, 0.588f, 0.043f, 0.185f, Color(0xFFA9824F), 0.019f)
            rect(0.574f, 0.588f, 0.043f, 0.185f, Color(0xFFA9824F), 0.019f)
            poly(Color(0xFFA9824F), 0.308f to 0.525f, 0.264f to 0.388f, 0.289f to 0.382f, 0.333f to 0.5f)
            oval(0.289f, 0.475f, 0.36f, 0.161f, Color(0xFFD9A86C))
            poly(Color(0xFFD9A86C), 0.525f to 0.512f, 0.63f to 0.438f, 0.707f to 0.475f, 0.636f to 0.564f)
            oval(0.599f, 0.388f, 0.056f, 0.099f, Color(0xFFA9824F))
            oval(0.612f, 0.376f, 0.136f, 0.124f, Color(0xFFD9A86C))
            oval(0.687f, 0.407f, 0.031f, 0.031f, Color(0xFFFFFFFF))
            oval(0.696f, 0.416f, 0.015f, 0.015f, Color(0xFF2B2F3A))
            oval(0.729f, 0.444f, 0.019f, 0.019f, Color(0xFF2B2F3A))
        }
        // Quran zoo album sticker: a wolf, in a gold ring
        JourneySprite.ZooStickerWolf -> {
            oval(0.02f, 0.02f, 0.96f, 0.96f, Color(0xFFE8B33A))
            oval(0.07f, 0.07f, 0.86f, 0.86f, Color(0xFFFFFFFF))
            rect(0.326f, 0.577f, 0.043f, 0.196f, Color(0xFF6B7280), 0.019f)
            rect(0.401f, 0.577f, 0.043f, 0.196f, Color(0xFF6B7280), 0.019f)
            rect(0.512f, 0.577f, 0.043f, 0.196f, Color(0xFF6B7280), 0.019f)
            rect(0.587f, 0.577f, 0.043f, 0.196f, Color(0xFF6B7280), 0.019f)
            oval(0.202f, 0.45f, 0.124f, 0.087f, Color(0xFF6B7280))
            oval(0.277f, 0.438f, 0.384f, 0.198f, Color(0xFF8D939B))
            poly(Color(0xFF8D939B), 0.537f to 0.475f, 0.63f to 0.413f, 0.716f to 0.45f, 0.649f to 0.547f)
            poly(Color(0xFF6B7280), 0.624f to 0.382f, 0.643f to 0.302f, 0.674f to 0.37f)
            oval(0.612f, 0.351f, 0.149f, 0.124f, Color(0xFF8D939B))
            oval(0.693f, 0.382f, 0.031f, 0.031f, Color(0xFFFFFFFF))
            oval(0.703f, 0.392f, 0.015f, 0.015f, Color(0xFF2B2F3A))
            oval(0.74f, 0.419f, 0.019f, 0.019f, Color(0xFF2B2F3A))
            poly(Color(0xFFE9EEF5), 0.686f to 0.413f, 0.76f to 0.426f, 0.686f to 0.463f)
        }
        // Quran zoo album sticker: a termite, in a gold ring
        JourneySprite.ZooStickerTermite -> {
            oval(0.02f, 0.02f, 0.96f, 0.96f, Color(0xFFE8B33A))
            oval(0.07f, 0.07f, 0.86f, 0.86f, Color(0xFFFFFFFF))
            oval(0.264f, 0.475f, 0.186f, 0.149f, Color(0xFFEAD9B0))
            oval(0.413f, 0.488f, 0.136f, 0.124f, Color(0xFFE3CC98))
            oval(0.525f, 0.463f, 0.161f, 0.161f, Color(0xFFD9B77E))
            poly(Color(0xFF8F5F36), 0.661f to 0.5f, 0.748f to 0.463f, 0.674f to 0.537f)
            poly(Color(0xFF8F5F36), 0.661f to 0.562f, 0.748f to 0.599f, 0.661f to 0.587f)
            rect(0.339f, 0.612f, 0.012f, 0.074f, Color(0xFFA9824F))
            rect(0.438f, 0.599f, 0.012f, 0.074f, Color(0xFFA9824F))
            rect(0.5f, 0.599f, 0.012f, 0.074f, Color(0xFFA9824F))
            oval(0.587f, 0.488f, 0.037f, 0.037f, Color(0xFFFFFFFF))
            oval(0.598f, 0.499f, 0.019f, 0.019f, Color(0xFF2B2F3A))
        }
        // Quran zoo: a sand dune that an animal hides behind
        JourneySprite.CoverDune -> {
            poly(Color(0xFFE3C08E), 0f to 0.96f, 0.12f to 0.6f, 0.34f to 0.36f, 0.56f to 0.3f, 0.8f to 0.5f, 1f to 0.96f)
            poly(Color(0xFFD9A86C), 0.56f to 0.3f, 0.8f to 0.5f, 1f to 0.96f, 0.62f to 0.96f, 0.5f to 0.6f)
        }
        // Quran zoo: a rock that an animal hides behind
        JourneySprite.CoverRock -> {
            poly(Color(0xFF8D939B), 0.04f to 0.94f, 0.1f to 0.5f, 0.3f to 0.22f, 0.62f to 0.16f, 0.86f to 0.4f, 0.96f to 0.94f)
            poly(Color(0xFFA7ADB5), 0.3f to 0.22f, 0.62f to 0.16f, 0.7f to 0.4f, 0.4f to 0.5f, 0.2f to 0.46f)
        }
        // Quran zoo: a palm that an animal hides behind
        JourneySprite.CoverPalm -> {
            poly(Color(0xFFB07A4A), 0.45f to 0.96f, 0.56f to 0.96f, 0.55f to 0.36f, 0.48f to 0.36f)
            rect(0.46f, 0.56f, 0.09f, 0.03f, Color(0xFF8F5F36))
            rect(0.455f, 0.74f, 0.1f, 0.03f, Color(0xFF8F5F36))
            oval(0.04f, 0.22f, 0.48f, 0.2f, Color(0xFF3FA45B))
            oval(0.5f, 0.22f, 0.48f, 0.2f, Color(0xFF3FA45B))
            oval(0.16f, 0.06f, 0.36f, 0.26f, Color(0xFF4CB868))
            oval(0.5f, 0.06f, 0.36f, 0.26f, Color(0xFF4CB868))
            oval(0.32f, 0.02f, 0.38f, 0.3f, Color(0xFF3FA45B))
            oval(0.43f, 0.34f, 0.08f, 0.08f, Color(0xFF7A4526))
            oval(0.5f, 0.35f, 0.08f, 0.08f, Color(0xFF7A4526))
        }
        // Quran zoo: a bale of hay that an animal hides behind
        JourneySprite.CoverHay -> {
            rect(0.06f, 0.3f, 0.88f, 0.64f, Color(0xFFE3C078), 0.14f)
            rect(0.06f, 0.3f, 0.88f, 0.2f, Color(0xFFEBCB7E), 0.1f)
            rect(0.14f, 0.36f, 0.03f, 0.52f, Color(0xFFC99A55))
            rect(0.3f, 0.36f, 0.03f, 0.52f, Color(0xFFC99A55))
            rect(0.46f, 0.36f, 0.03f, 0.52f, Color(0xFFC99A55))
            rect(0.62f, 0.36f, 0.03f, 0.52f, Color(0xFFC99A55))
            rect(0.78f, 0.36f, 0.03f, 0.52f, Color(0xFFC99A55))
            rect(0.06f, 0.58f, 0.88f, 0.04f, Color(0xFFB07A4A))
        }
        // Quran zoo: a fence that an animal hides behind
        JourneySprite.CoverFence -> {
            rect(0.02f, 0.34f, 0.96f, 0.1f, Color(0xFFB07A4A), 0.03f)
            rect(0.02f, 0.62f, 0.96f, 0.1f, Color(0xFFB07A4A), 0.03f)
            rect(0.08f, 0.16f, 0.12f, 0.8f, Color(0xFF8F5F36), 0.04f)
            rect(0.34f, 0.16f, 0.12f, 0.8f, Color(0xFF8F5F36), 0.04f)
            rect(0.6f, 0.16f, 0.12f, 0.8f, Color(0xFF8F5F36), 0.04f)
            rect(0.86f, 0.16f, 0.12f, 0.8f, Color(0xFF8F5F36), 0.04f)
        }
        // Quran zoo: a bush that an animal hides behind
        JourneySprite.CoverBush -> {
            oval(0.02f, 0.4f, 0.5f, 0.52f, Color(0xFF4E9E4A))
            oval(0.44f, 0.36f, 0.54f, 0.56f, Color(0xFF4E9E4A))
            oval(0.22f, 0.18f, 0.56f, 0.6f, Color(0xFF6BB85E))
            oval(0.3f, 0.26f, 0.2f, 0.16f, Color(0xFF8FD07A))
        }
        // Quran zoo: a big flower that an animal hides behind
        JourneySprite.CoverFlower -> {
            rect(0.47f, 0.5f, 0.06f, 0.46f, Color(0xFF3F934A), 0.02f)
            poly(Color(0xFF5FAE57), 0.5f to 0.8f, 0.24f to 0.66f, 0.3f to 0.84f)
            poly(Color(0xFF5FAE57), 0.5f to 0.72f, 0.76f to 0.6f, 0.72f to 0.78f)
            oval(0.58f, 0.16f, 0.32f, 0.32f, Color(0xFFF28FB1))
            oval(0.46f, 0.368f, 0.32f, 0.32f, Color(0xFFF28FB1))
            oval(0.22f, 0.368f, 0.32f, 0.32f, Color(0xFFF28FB1))
            oval(0.1f, 0.16f, 0.32f, 0.32f, Color(0xFFF28FB1))
            oval(0.22f, -0.048f, 0.32f, 0.32f, Color(0xFFF28FB1))
            oval(0.46f, -0.048f, 0.32f, 0.32f, Color(0xFFF28FB1))
            oval(0.36f, 0.18f, 0.28f, 0.28f, Color(0xFFF6C445))
        }
        // Quran zoo: tall grass that an animal hides behind
        JourneySprite.CoverGrass -> {
            poly(Color(0xFF4E9E4A), 0.06f to 0.96f, 0f to 0.34f, 0.16f to 0.96f)
            poly(Color(0xFF4E9E4A), 0.17f to 0.96f, 0.19f to 0.2f, 0.27f to 0.96f)
            poly(Color(0xFF4E9E4A), 0.28f to 0.96f, 0.22f to 0.2f, 0.38f to 0.96f)
            poly(Color(0xFF4E9E4A), 0.39f to 0.96f, 0.41f to 0.34f, 0.49f to 0.96f)
            poly(Color(0xFF4E9E4A), 0.5f to 0.96f, 0.44f to 0.2f, 0.6f to 0.96f)
            poly(Color(0xFF4E9E4A), 0.61f to 0.96f, 0.63f to 0.2f, 0.71f to 0.96f)
            poly(Color(0xFF4E9E4A), 0.72f to 0.96f, 0.66f to 0.34f, 0.82f to 0.96f)
            poly(Color(0xFF4E9E4A), 0.83f to 0.96f, 0.85f to 0.2f, 0.93f to 0.96f)
            poly(Color(0xFF6BB85E), 0.12f to 0.96f, 0.18f to 0.4f, 0.26f to 0.96f)
            poly(Color(0xFF6BB85E), 0.32f to 0.96f, 0.38f to 0.4f, 0.46f to 0.96f)
            poly(Color(0xFF6BB85E), 0.52f to 0.96f, 0.58f to 0.4f, 0.66f to 0.96f)
            poly(Color(0xFF6BB85E), 0.72f to 0.96f, 0.78f to 0.4f, 0.86f to 0.96f)
        }
        // Quran zoo: a leafy branch that an animal hides behind
        JourneySprite.CoverBranch -> {
            poly(Color(0xFF8F5F36), 0f to 0.5f, 0.96f to 0.4f, 1f to 0.5f, 0f to 0.62f)
            poly(Color(0xFF8F5F36), 0.5f to 0.46f, 0.7f to 0.2f, 0.76f to 0.24f, 0.6f to 0.5f)
            oval(0.1f, 0.3f, 0.24f, 0.16f, Color(0xFF4E9E4A))
            oval(0.3f, 0.24f, 0.24f, 0.16f, Color(0xFF6BB85E))
            oval(0.6f, 0.08f, 0.24f, 0.16f, Color(0xFF4E9E4A))
            oval(0.76f, 0.2f, 0.24f, 0.16f, Color(0xFF6BB85E))
            oval(0.2f, 0.56f, 0.24f, 0.16f, Color(0xFF6BB85E))
            oval(0.56f, 0.56f, 0.24f, 0.16f, Color(0xFF4E9E4A))
            oval(0.78f, 0.5f, 0.24f, 0.16f, Color(0xFF6BB85E))
        }
        // Quran zoo: a big leaf that an animal hides behind
        JourneySprite.CoverLeaf -> {
            poly(Color(0xFF3F934A), 0.04f to 0.6f, 0.2f to 0.24f, 0.56f to 0.08f, 0.96f to 0.2f, 0.84f to 0.6f, 0.5f to 0.9f, 0.2f to 0.86f)
            poly(Color(0xFF5FAE57), 0.1f to 0.6f, 0.24f to 0.3f, 0.56f to 0.16f, 0.86f to 0.24f, 0.76f to 0.56f, 0.48f to 0.8f, 0.24f to 0.78f)
            poly(Color(0xFF3F934A), 0.14f to 0.7f, 0.84f to 0.24f, 0.86f to 0.27f, 0.17f to 0.73f)
        }
        // Quran zoo: a cloud that an animal hides behind
        JourneySprite.CoverCloud -> {
            oval(0.04f, 0.4f, 0.4f, 0.4f, Color(0xFFFFFFFF))
            oval(0.26f, 0.2f, 0.46f, 0.52f, Color(0xFFFFFFFF))
            oval(0.56f, 0.36f, 0.4f, 0.42f, Color(0xFFFFFFFF))
            rect(0.14f, 0.56f, 0.72f, 0.26f, Color(0xFFFFFFFF), 0.13f)
            oval(0.3f, 0.3f, 0.2f, 0.14f, Color(0xFFEEF4FD))
        }
        // Quran zoo: a tree that an animal hides behind
        JourneySprite.CoverTree -> {
            rect(0.44f, 0.58f, 0.12f, 0.38f, Color(0xFF8F5F36), 0.03f)
            oval(0.1f, 0.24f, 0.5f, 0.44f, Color(0xFF4CA85A))
            oval(0.42f, 0.24f, 0.48f, 0.44f, Color(0xFF4CA85A))
            oval(0.24f, 0.06f, 0.52f, 0.48f, Color(0xFF4CA85A))
            oval(0.32f, 0.13f, 0.26f, 0.2f, Color(0xFF6BC074))
        }
        // Quran zoo: a cave mouth that an animal hides behind
        JourneySprite.CoverCave -> {
            poly(Color(0xFF8D939B), 0.02f to 0.96f, 0.06f to 0.5f, 0.26f to 0.2f, 0.6f to 0.12f, 0.9f to 0.34f, 0.98f to 0.96f)
            poly(Color(0xFFA7ADB5), 0.26f to 0.2f, 0.6f to 0.12f, 0.9f to 0.34f, 0.7f to 0.36f, 0.4f to 0.3f)
            oval(0.26f, 0.4f, 0.48f, 0.5f, Color(0xFF2B2F3A))
            rect(0.26f, 0.64f, 0.48f, 0.32f, Color(0xFF2B2F3A))
        }
        // Quran zoo: a log that an animal hides behind
        JourneySprite.CoverLog -> {
            rect(0.06f, 0.4f, 0.84f, 0.4f, Color(0xFF8F5F36), 0.2f)
            rect(0.06f, 0.4f, 0.84f, 0.12f, Color(0xFFA9744A), 0.1f)
            oval(0.74f, 0.4f, 0.2f, 0.4f, Color(0xFFC99A55))
            oval(0.79f, 0.5f, 0.1f, 0.2f, Color(0xFFB07A4A))
            rect(0.2f, 0.56f, 0.2f, 0.03f, Color(0xFF6E4526))
            rect(0.46f, 0.66f, 0.16f, 0.03f, Color(0xFF6E4526))
        }
        // Quran zoo: a water trough
        JourneySprite.ZooTrough -> {
            poly(Color(0xFF8F5F36), 0.04f to 0.44f, 0.96f to 0.44f, 0.86f to 0.9f, 0.14f to 0.9f)
            poly(Color(0xFF5E3D22), 0.1f to 0.48f, 0.9f to 0.48f, 0.84f to 0.6f, 0.16f to 0.6f)
            poly(Color(0xFF7FA6EE), 0.12f to 0.5f, 0.88f to 0.5f, 0.84f to 0.58f, 0.16f to 0.58f)
            rect(0.24f, 0.52f, 0.2f, 0.02f, Color(0xFFB7CEF6))
        }
        // Quran zoo: a sealed letter
        JourneySprite.ZooLetter -> {
            rect(0.1f, 0.26f, 0.8f, 0.52f, Color(0xFFFFF6DC), 0.04f)
            poly(Color(0xFFE8D9A8), 0.1f to 0.28f, 0.5f to 0.58f, 0.9f to 0.28f, 0.9f to 0.26f, 0.1f to 0.26f)
            oval(0.44f, 0.5f, 0.12f, 0.12f, Color(0xFFD9534F))
        }
        else -> Unit
    }
}
