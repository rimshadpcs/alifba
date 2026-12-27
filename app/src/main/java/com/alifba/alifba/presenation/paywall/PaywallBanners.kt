package com.alifba.alifba.presenation.paywall

import androidx.compose.foundation.layout.Row
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import com.alifba.alifba.ui_components.widgets.LessonTheme
import androidx.annotation.DrawableRes
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsTopHeight
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.res.imageResource
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.foundation.layout.aspectRatio
import kotlin.math.roundToInt
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.alifba.alifba.R
import com.alifba.alifba.presenation.chapters.layout.MeadowGrass

// Every banner is drawn on the 390-wide design grid, centred, so it keeps its composition from
// small phones up. The banner's background runs the full width; on tablets the grid grows a
// little (up to 1.35x, as on iPad) so the art doesn't sit tiny in the middle.

/** 1 on phones; on tablets (600dp and wider) up to 1.35 */
@Composable
private fun bannerScale(): Float {
    val width = LocalConfiguration.current.screenWidthDp
    return if (width >= 600) minOf(width / 390f, 1.35f) else 1f
}

/** The banner's height on the design grid, before [bannerScale] */
private val LocalBannerHeight = staticCompositionLocalOf { 236.dp }

private val BannerShape = RoundedCornerShape(bottomStart = 32.dp, bottomEnd = 32.dp)

/** Status-bar band in the banner's own colour, then the banner */
@Composable
private fun BannerFrame(
    height: Dp,
    top: Color,
    background: Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth().clearAndSetSemantics { }) {
        Spacer(Modifier.fillMaxWidth().windowInsetsTopHeight(WindowInsets.statusBars).background(top))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(height * bannerScale())
                .clip(BannerShape)
                .then(background),
            contentAlignment = Alignment.TopCenter
        ) {
            CompositionLocalProvider(LocalBannerHeight provides height) {
                content()
            }
        }
    }
}

/** The 390-wide design canvas inside a banner, for absolutely placed art */
@Composable
private fun BoxScope.DesignGrid(content: @Composable BoxScope.() -> Unit) {
    val scale = bannerScale()
    Box(
        modifier = Modifier
            .align(Alignment.BottomCenter)
            .requiredSize(390.dp, LocalBannerHeight.current)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
                transformOrigin = TransformOrigin(0.5f, 1f)
            },
        content = content
    )
}

/** Soft white cloud pill */
@Composable
private fun BoxScope.Cloud(x: Int, y: Int, w: Int, h: Int) {
    Box(
        Modifier
            .offset(x.dp, y.dp)
            .size(w.dp, h.dp)
            .background(Color.White.copy(alpha = 0.9f), RoundedCornerShape(h.dp / 2))
    )
}

/**
 * Green hill: the top half of an oval at least 510 wide (as on the 390 grid) and 1.3 times the
 * banner's width, so it reaches both edges however wide the banner. [top] is on the design grid.
 */
@Composable
private fun Hill(top: Dp, ovalHeight: Dp) {
    val scale = bannerScale()
    val gridHeight = LocalBannerHeight.current
    Canvas(modifier = Modifier.fillMaxSize()) {
        val ovalH = ovalHeight.toPx() * scale
        val w = maxOf(510.dp.toPx() * scale, size.width * 1.3f)
        val left = (size.width - w) / 2f
        // Measured up from the banner bottom, so it lines up with the scaled grid
        val t = size.height - (gridHeight - top).toPx() * scale
        drawOval(Color(0xFF96D48A), topLeft = Offset(left, t), size = Size(w, ovalH))
        drawRect(Color(0xFF96D48A), topLeft = Offset(left, t + ovalH / 2f), size = Size(w, size.height))
    }
}

/** Image placed by its left edge and bottom distance, scaled to [height] */
@Composable
private fun BoxScope.Character(@DrawableRes res: Int, left: Int, bottom: Int, height: Int, aspect: Float) {
    Image(
        painter = painterResource(res),
        contentDescription = null,
        contentScale = ContentScale.Fit,
        modifier = Modifier
            .align(Alignment.BottomStart)
            .offset(x = left.dp, y = (-bottom).dp)
            .size((height * aspect).dp, height.dp)
    )
}

// ---------------------------------------------------------------------------------------------
// Onboarding: sky, hill and four kids; the title sits in the sky
// ---------------------------------------------------------------------------------------------

@Composable
internal fun OnboardingBanner(title: @Composable () -> Unit, onRestore: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxWidth().hillArtBackground().statusBarsPadding(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(Modifier.fillMaxWidth().height(46.dp)) {
            Text(
                "Restore",
                style = pwText(16.sp, color = PW.link),
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(top = 2.dp, end = 12.dp)
                    .heightIn(min = 44.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .clickable(onClick = onRestore)
                    .padding(horizontal = 8.dp, vertical = 10.dp)
            )
        }
        title()
        // Room for the hill and the kids: the bottom 100 of the 390 x 206 art
        Spacer(
            Modifier
                .padding(top = 6.dp)
                .fillMaxWidth()
                .aspectRatio(390f / 100f)
                .clearAndSetSemantics { }
        )
    }
}

/**
 * Plain sky with the hill, clouds and four kids art pinned to the bottom at full width, behind
 * the Why Alifba hero and the onboarding paywall header, edge to edge on tablets too.
 * Leave room at the bottom (an aspectRatio spacer of about 390:96) so text stays above the kids.
 */
@Composable
internal fun Modifier.hillArtBackground(): Modifier {
    val art = ImageBitmap.imageResource(R.drawable.paywall_hero_hill)
    return drawBehind {
        val artHeight = size.width * art.height / art.width
        // The sky reaches halfway into the art (whose top half is the same sky) so no hairline
        // shows at the join; the art's transparent corners stay clear
        drawRect(Color(0xFFC9EDFD), size = Size(size.width, size.height - artHeight / 2f))
        drawImage(
            art,
            dstOffset = IntOffset(0, (size.height - artHeight).roundToInt()),
            dstSize = IntSize(size.width.roundToInt(), artHeight.roundToInt()),
            filterQuality = FilterQuality.High
        )
    }
}

// ---------------------------------------------------------------------------------------------
// A: adding another child
// ---------------------------------------------------------------------------------------------

@Composable
internal fun AddProfileBanner() {
    BannerFrame(236.dp, Color(0xFFC9EDFD), Modifier.background(Color(0xFFC9EDFD))) {
        DesignGrid {
            Cloud(28, 34, 84, 30)
            Cloud(290, 58, 70, 24)
        }
        Hill(top = 136.dp, ovalHeight = 250.dp)
        DesignGrid {
            Character(R.drawable.paywall_kid_boy_blue_cap, 36, 8, 150, 187f / 297f)
            Character(R.drawable.paywall_kid_girl_pink, 118, 4, 150, 220f / 295f)
            Character(R.drawable.paywall_kid_girl_white_hijab, 206, 8, 150, 188f / 317f)
            // The empty slot waiting for the next child
            Box(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .offset(x = 284.dp, y = (-30).dp)
                    .size(74.dp, 112.dp)
                    .background(Color.White.copy(alpha = 0.55f), RoundedCornerShape(37.dp))
                    .drawBehind {
                        drawRoundRect(
                            color = Color(0xFF2F48B8).copy(alpha = 0.55f),
                            cornerRadius = CornerRadius(37.dp.toPx()),
                            style = Stroke(width = 3.dp.toPx(), pathEffect = PathEffect.dashPathEffect(floatArrayOf(9f, 7f)))
                        )
                    },
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .drawBehind { drawCircle(PW.blueEdge, center = Offset(size.width / 2f, size.height / 2f + 4.dp.toPx())) }
                        .background(PW.blue, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Filled.Add, contentDescription = null, tint = Color.White, modifier = Modifier.size(24.dp))
                }
            }
        }
    }
}

// ---------------------------------------------------------------------------------------------
// B: a locked lesson on the meadow path
// ---------------------------------------------------------------------------------------------

@Composable
internal fun LessonsBanner() {
    BannerFrame(236.dp, Color(0xFF7CC77A), Modifier) {
        MeadowGrass(modifier = Modifier.matchParentSize())
        Image(
            painter = painterResource(R.drawable.paywall_meadow_path),
            contentDescription = null,
            contentScale = ContentScale.FillBounds,
            modifier = Modifier.align(Alignment.TopCenter).offset(y = (-60).dp).requiredWidth(390.dp).height(440.dp)
        )
        DesignGrid {
            PathNode(40, 128, done = true)
            PathNode(112, 92, done = true)
            Box(
                Modifier.offset(178.dp, 42.dp).size(92.dp).background(Color.White.copy(alpha = 0.45f), CircleShape)
            )
            StoryBookNode(Modifier.offset(185.dp, 46.dp))
            PathNode(292, 96, done = false)
            Image(
                painter = painterResource(R.drawable.paywall_moon),
                contentDescription = null,
                contentScale = ContentScale.Fit,
                modifier = Modifier.offset(258.dp, 22.dp).size(44.dp, 56.dp).rotate(10f)
            )
            Text(
                "Next lesson",
                style = pwText(14.sp),
                modifier = Modifier
                    .offset(166.dp, 142.dp)
                    .drawBehind {
                        drawRoundRect(
                            PW.ink.copy(alpha = 0.14f),
                            topLeft = Offset(0f, 3.dp.toPx()),
                            size = size,
                            cornerRadius = CornerRadius(12.dp.toPx())
                        )
                    }
                    .background(Color.White, RoundedCornerShape(12.dp))
                    .padding(horizontal = 12.dp, vertical = 5.dp)
            )
        }
    }
}

@Composable
private fun BoxScope.PathNode(x: Int, y: Int, done: Boolean) {
    val face = if (done) PW.gold else Color(0xFFD9CFC3)
    val edge = if (done) Color(0xFFE9A81A) else Color(0xFFBFB2A3)
    Box(
        modifier = Modifier
            .offset(x.dp, y.dp)
            .size(58.dp, 54.dp)
            .drawBehind {
                drawRoundRect(edge, topLeft = Offset(0f, 5.dp.toPx()), size = size, cornerRadius = CornerRadius(29.dp.toPx()))
            }
            .background(face, RoundedCornerShape(29.dp)),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            if (done) Icons.Filled.Check else Icons.Filled.Lock,
            contentDescription = null,
            tint = Color.White,
            modifier = Modifier.size(26.dp)
        )
    }
}

@Composable
private fun StoryBookNode(modifier: Modifier) {
    Box(modifier = modifier.size(78.dp, 86.dp).rotate(-6f)) {
        // Pages under the cover
        Box(
            Modifier
                .offset(7.dp, 70.dp)
                .size(68.dp, 9.dp)
                .drawBehind { drawRect(Color(0xFFE6D9D9), topLeft = Offset(0f, 2.dp.toPx()), size = size) }
                .background(Color.White, RoundedCornerShape(bottomStart = 8.dp, bottomEnd = 8.dp))
        )
        // Cover
        Box(
            Modifier
                .size(78.dp, 74.dp)
                .drawBehind {
                    drawRoundRect(Color(0xFFC93A41), topLeft = Offset(0f, 5.dp.toPx()), size = size, cornerRadius = CornerRadius(12.dp.toPx()))
                }
                .background(Color(0xFFF2545B), RoundedCornerShape(topStart = 14.dp, topEnd = 14.dp, bottomStart = 10.dp, bottomEnd = 10.dp))
        )
        // Bookmark ribbon
        Canvas(Modifier.offset(16.dp, 66.dp).size(11.dp, 20.dp)) {
            val p = Path().apply {
                moveTo(0f, 0f); lineTo(size.width, 0f); lineTo(size.width, size.height)
                lineTo(size.width / 2f, size.height * 0.75f); lineTo(0f, size.height); close()
            }
            drawPath(p, PW.blue)
        }
        // Play badge
        Box(
            Modifier.offset(15.dp, 11.dp).size(48.dp).background(PW.gold, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Filled.PlayArrow, contentDescription = null, tint = Color.White, modifier = Modifier.size(30.dp))
        }
    }
}

// ---------------------------------------------------------------------------------------------
// C: a locked audio story — night sky and a scrolling row of covers
// ---------------------------------------------------------------------------------------------

private data class StoryCover(@DrawableRes val res: Int, val title: String, val tilt: Float)

private val storyCovers = listOf(
    StoryCover(R.drawable.paywall_story_creation_of_adam, "The Creation of Adam", -4f),
    StoryCover(R.drawable.paywall_story_test_in_jannah, "The Test in Jannah", 3f),
    StoryCover(R.drawable.paywall_story_idris, "Idris, the Wise Prophet", -2f),
    StoryCover(R.drawable.paywall_story_year_of_the_elephant, "The Year of the Elephant", 4f),
    StoryCover(R.drawable.paywall_story_birth_of_our_prophet, "The Birth of our Prophet", -3f),
    StoryCover(R.drawable.paywall_story_abu_bakrs_friendship, "Abu Bakr's Friendship", 2f)
)

// Star positions from the design: (x, y, size, alpha)
private val nightStars = listOf(
    floatArrayOf(8f, 14f, 3f, .55f), floatArrayOf(75f, 55f, 4f, .67f), floatArrayOf(142f, 96f, 5f, .79f),
    floatArrayOf(209f, 137f, 3f, .91f), floatArrayOf(276f, 178f, 4f, .55f), floatArrayOf(343f, 49f, 5f, .67f),
    floatArrayOf(40f, 90f, 3f, .79f), floatArrayOf(107f, 131f, 4f, .91f), floatArrayOf(174f, 172f, 5f, .55f),
    floatArrayOf(241f, 43f, 3f, .67f), floatArrayOf(308f, 84f, 4f, .79f), floatArrayOf(375f, 125f, 5f, .91f),
    floatArrayOf(72f, 166f, 3f, .55f), floatArrayOf(139f, 37f, 4f, .67f), floatArrayOf(206f, 78f, 5f, .79f),
    floatArrayOf(273f, 119f, 3f, .91f), floatArrayOf(340f, 160f, 4f, .55f), floatArrayOf(24f, 200f, 3f, .67f)
)

@Composable
internal fun StoriesBanner() {
    BannerFrame(
        236.dp,
        Color(0xFF1E2556),
        Modifier.background(Brush.verticalGradient(listOf(Color(0xFF1E2556), Color(0xFF4A4690))))
    ) {
        DesignGrid {
            Canvas(Modifier.fillMaxSize()) {
                nightStars.forEach { (x, y, d, a) ->
                    val c = Offset(x.dp.toPx() + d.dp.toPx() / 2f, y.dp.toPx() + d.dp.toPx() / 2f)
                    drawCircle(Color(0xFFFFF6C9).copy(alpha = a * 0.35f), radius = d.dp.toPx() * 1.6f, center = c)
                    drawCircle(Color(0xFFFFF6C9).copy(alpha = a), radius = d.dp.toPx() / 2f, center = c)
                }
            }
            Box(
                Modifier
                    .offset(306.dp, 14.dp)
                    .size(68.dp)
                    .background(Brush.radialGradient(listOf(Color(0xB3FFD66E), Color.Transparent)), CircleShape)
            )
            Image(
                painter = painterResource(R.drawable.paywall_moon),
                contentDescription = null,
                contentScale = ContentScale.Fit,
                modifier = Modifier.offset(316.dp, 18.dp).size(48.dp, 62.dp).rotate(14f)
            )
        }
        Marquee(
            durationMillis = 24_000,
            spacing = 14.dp,
            modifier = Modifier.padding(top = 44.dp).height(144.dp)
        ) {
            Spacer(Modifier.width(0.dp))
            storyCovers.forEach { cover ->
                Column(
                    modifier = Modifier.width(88.dp).padding(top = 6.dp).rotate(cover.tilt),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Image(
                        painter = painterResource(cover.res),
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(88.dp)
                            .shadow(9.dp, RoundedCornerShape(18.dp))
                            .clip(RoundedCornerShape(18.dp))
                            .border(3.dp, Color.White, RoundedCornerShape(18.dp))
                    )
                    Text(
                        cover.title,
                        style = pwText(12.sp, color = Color.White, lineHeight = 1.2f, align = TextAlign.Center),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

// ---------------------------------------------------------------------------------------------
// D: a locked mini game — sunburst and a scrolling row of game cards
// ---------------------------------------------------------------------------------------------

private val gameCards = listOf(
    R.drawable.paywall_game_hajj_walk_through to -4f,
    R.drawable.paywall_game_gates_of_jannah to 3f,
    R.drawable.paywall_game_muslim_discoverers to -2f,
    R.drawable.paywall_game_holy_places_colouring to 4f,
    R.drawable.paywall_game_memory_masjid_treasures to -3f,
    R.drawable.paywall_game_umrah_walk_through to 2f,
    R.drawable.paywall_game_sunnah_kitchen to -4f,
    R.drawable.paywall_game_signs_in_nature to 3f,
    R.drawable.paywall_game_kind_hearts_colouring to -2f,
    R.drawable.paywall_game_prophets_in_order to 4f,
    R.drawable.paywall_game_seerah_river to -3f,
    R.drawable.paywall_game_quran_zoo to 2f
)

@Composable
internal fun GamesBanner() {
    BannerFrame(236.dp, Color(0xFFFFF6DE), Modifier.background(Color(0xFFFFF6DE))) {
        DesignGrid {
            Canvas(Modifier.fillMaxSize()) {
                val cx = 195.dp.toPx()
                val cy = 130.dp.toPx()
                val ray = Path().apply {
                    moveTo(0f, 0f); lineTo(-24.dp.toPx(), -330.dp.toPx()); lineTo(24.dp.toPx(), -330.dp.toPx()); close()
                }
                translate(cx, cy) {
                    for (i in 0 until 12) {
                        rotate(i * 30f, pivot = Offset.Zero) { drawPath(ray, Color(0xFFFFE7A3).copy(alpha = 0.8f)) }
                    }
                }
                drawCircle(Color(0xFF5B7BF5), 5.dp.toPx(), Offset(60.dp.toPx(), 40.dp.toPx()))
                drawCircle(Color(0xFFF2545B), 5.dp.toPx(), Offset(340.dp.toPx(), 60.dp.toPx()))
                rotate(20f, pivot = Offset(34.dp.toPx(), 157.dp.toPx())) {
                    drawRoundRect(Color(0xFF21B35B), Offset(30.dp.toPx(), 150.dp.toPx()), Size(9.dp.toPx(), 14.dp.toPx()), CornerRadius(3.dp.toPx()))
                }
                rotate(-20f, pivot = Offset(354.dp.toPx(), 177.dp.toPx())) {
                    drawRoundRect(Color(0xFF8D6BF0), Offset(350.dp.toPx(), 170.dp.toPx()), Size(9.dp.toPx(), 14.dp.toPx()), CornerRadius(3.dp.toPx()))
                }
            }
        }
        Marquee(
            durationMillis = 36_000,
            spacing = 14.dp,
            modifier = Modifier.padding(top = 36.dp).height(190.dp)
        ) {
            Spacer(Modifier.width(0.dp))
            gameCards.forEach { (res, tilt) ->
                Image(
                    painter = painterResource(res),
                    contentDescription = null,
                    contentScale = ContentScale.FillWidth,
                    modifier = Modifier.padding(top = 8.dp).width(118.dp).rotate(tilt)
                )
            }
        }
    }
}

/** The Write tab's cream lined paper, with Alif, Baa, Taa and Thaa and how many more wait behind the lock */
@Composable
internal fun LettersBanner() {
    val paper = Color(0xFFFFF8EC)
    BannerFrame(236.dp, paper, Modifier.background(paper)) {
        Canvas(Modifier.fillMaxSize()) {
            var y = 38.dp.toPx()
            while (y < size.height) {
                drawRect(Color(0xFFF0E2C4), Offset(0f, y), Size(size.width, 2.dp.toPx()))
                y += 38.dp.toPx()
            }
        }
        DesignGrid {
            Row(
                modifier = Modifier.align(Alignment.CenterStart).padding(start = 26.dp, bottom = 46.dp),
                horizontalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                listOf("ث" to 0xFF5B7BF5, "ت" to 0xFF21B35B, "ب" to 0xFFE0563F, "ا" to 0xFFF0A92A).forEach { (letter, colour) ->
                    Text(letter, fontSize = 78.sp, fontWeight = FontWeight.Bold, color = Color(colour))
                }
            }
            Row(
                modifier = Modifier.align(Alignment.TopEnd).padding(top = 14.dp, end = 20.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(Icons.Filled.Lock, contentDescription = null, tint = Color(0xFF8A7A55), modifier = Modifier.size(15.dp))
                Text("24 more letters", style = TextStyle(fontFamily = LessonTheme.font, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = Color(0xFF8A7A55)))
            }
        }
    }
}
