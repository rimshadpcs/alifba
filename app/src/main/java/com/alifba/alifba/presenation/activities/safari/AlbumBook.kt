package com.alifba.alifba.presenation.activities.safari

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.alifba.alifba.R
import com.alifba.alifba.presenation.activities.CloseButton
import com.alifba.alifba.presenation.activities.activityInk
import com.alifba.alifba.presenation.activities.journey.JourneyEffect
import com.alifba.alifba.presenation.activities.journey.JourneySounds
import com.alifba.alifba.presenation.activities.voyage.Voyage
import kotlinx.coroutines.launch
import kotlin.math.abs

// The albums: each activity keeps an album book of polaroids, one for every animal, plant or wonder, in colour
// once it's found and a grey "?" until then. The book opens flat across the screen, two pages at a time, and its
// pages turn like a real book's. Each book opens from inside its own activity ("My album"). The
// colouring album is drawn by the same book, and also opens from the hub ("My colouring"). iOS: AlbumBook.swift.

/** One polaroid: its picture (a bundled drawable, or drawn by its book's [AlbumBookData.picture]), its name, and whether it has been found yet */
internal data class AlbumItem(val id: String, val name: String, val art: String, val found: Boolean)

/** A habitat, bed, zone or the like: a title over its polaroids */
internal data class AlbumGroup(val title: String, val items: List<AlbumItem>)

/**
 * A whole album book. Most books are things to find, counted "3 / 12 found". A book of the child's own pictures (the
 * colouring album) sets [count] in place of that, [perRow] and [aspect] for its wide pictures, what its last page says,
 * and [picture] to draw each one.
 */
internal data class AlbumBookData(
    val id: String, val title: String, val theme: CardTheme, val groups: List<AlbumGroup>,
    /** Shown in place of "found / total", with no bar of how full the book is */
    val count: String? = null,
    val perRow: Int = PER_ROW,
    /** The pictures' width over their height */
    val aspect: Float = 1f,
    val endText: String = AlbumCopy.THE_END,
    /** Draws an item's picture, in place of its bundled art */
    val picture: (@Composable (AlbumItem, Modifier) -> Unit)? = null
) {
    val total: Int get() = groups.sumOf { it.items.size }
    val found: Int get() = groups.sumOf { g -> g.items.count { it.found } }
    val countText: String get() = count ?: AlbumCopy.found(found, total)
}

internal object AlbumCopy {
    const val THE_END = "More to find!"
    fun found(found: Int, of: Int) = "$found / $of found"
}

/** Polaroids on a page: three across and two down */
private const val PER_ROW = 3
private const val ROWS = 2
private const val FLIP_MS = 520
private val paper = Color(0xFFFFFBF1)
private val paperEdge = Color(0xFFEDE3CC)
private val notFound = Color(0xFFE9E4DA)

// ---- the books, made from each activity and what the child has done in it ----

internal fun Safari.albumBook(found: Set<String>) = AlbumBookData(id, title, CardTheme.ZOO, habitats.map { h ->
    AlbumGroup(h.title, animalsIn(h.id).map { AlbumItem(it.id, it.nameEn.removePrefix("The ").replaceFirstChar { c -> c.uppercase() }, it.sprite, it.id in found) })
})

internal fun Garden.albumBook(grown: Set<String>) = AlbumBookData(id, title, CardTheme.GARDEN, beds.map { b ->
    AlbumGroup(b.title, plantsIn(b.id).map { AlbumItem(it.id, it.nameEn, it.grown, it.id in grown) })
})

internal fun Voyage.albumBook(found: Set<String>) = AlbumBookData(id, title, CardTheme.SEA, zones.map { z ->
    AlbumGroup(z.title, wondersIn(z.id).map { AlbumItem(it.id, it.title, it.sticker, it.id in found) })
})

// ---- the open book ----

/** A page of the book: the title page, a page of polaroids from one group, or the closing page */
private sealed interface AlbumPage {
    data object Title : AlbumPage
    data class Photos(val title: String, val items: List<AlbumItem>) : AlbumPage
    data object End : AlbumPage
}

private fun pagesOf(book: AlbumBookData): List<AlbumPage> {
    val pages = mutableListOf<AlbumPage>(AlbumPage.Title)
    book.groups.forEach { g -> g.items.chunked(book.perRow * ROWS).forEach { pages += AlbumPage.Photos(g.title, it) } }
    // Pages come in pairs; the last right-hand page is the closing one
    if (pages.size % 2 == 1) pages += AlbumPage.End
    return pages
}

/**
 * An album book, open: two pages at a time, turned with a swipe or the arrows, each page turning over at the spine.
 * Tapping a found polaroid calls [onOpen] with its id (inside an activity, to open its card again); null does nothing.
 */
@Composable
internal fun AlbumBookView(book: AlbumBookData, alifbaFont: FontFamily, isTablet: Boolean, onOpen: ((String) -> Unit)?, onClose: () -> Unit) {
    val pages = remember(book) { pagesOf(book) }
    val spreads = pages.size / 2
    var spread by remember(book) { mutableIntStateOf(0) }
    /** The page turning now: +1 forward, -1 back, 0 none; and how far it has turned, 0 to 1 */
    var turning by remember { mutableIntStateOf(0) }
    val turn = remember { Animatable(0f) }
    val scope = rememberCoroutineScope()
    val density = LocalDensity.current

    fun flip(dir: Int) {
        if (turning != 0) return
        val to = spread + dir
        if (to < 0 || to >= spreads) return
        JourneySounds.play(JourneyEffect.Click)
        turning = dir
        scope.launch {
            turn.snapTo(0f)
            turn.animateTo(1f, tween(FLIP_MS, easing = FastOutSlowInEasing))
            spread = to
            turning = 0
            turn.snapTo(0f)
        }
    }

    Box(
        Modifier.fillMaxSize().background(Color(0xFF1F2A44).copy(alpha = 0.55f))
            .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null, onClick = {})
    ) {
        Column(Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.safeDrawing)) {
            AlbumTopBar(book.title, book.countText, isTablet, alifbaFont, onBack = onClose, light = true)
            Row(Modifier.fillMaxWidth().weight(1f).padding(bottom = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                PageArrow(Icons.AutoMirrored.Rounded.KeyboardArrowLeft, enabled = spread > 0) { flip(-1) }
                BoxWithConstraints(
                    Modifier.weight(1f).fillMaxHeight().pointerInput(spread, spreads) {
                        var dragged = 0f
                        detectHorizontalDragGestures(onDragStart = { dragged = 0f }, onDragEnd = {
                            if (dragged < -40f) flip(1) else if (dragged > 40f) flip(-1)
                        }) { _, amount -> dragged += amount }
                    },
                    contentAlignment = Alignment.Center
                ) {
                    // Two pages side by side, as big as fits, a little taller than wide each
                    val pageW = minOf(maxWidth / 2, maxHeight * 0.9f)
                    val pageH = minOf(maxHeight, pageW * 1.12f)
                    Box(Modifier.size(pageW * 2, pageH).shadow(10.dp, RoundedCornerShape(10.dp))) {
                        val left = pages.getOrNull(spread * 2 + if (turning < 0) -2 else 0)
                        val right = pages.getOrNull(spread * 2 + 1 + if (turning > 0) 2 else 0)
                        Row {
                            PageView(left, true, book, pageW, pageH, alifbaFont, onOpen)
                            PageView(right, false, book, pageW, pageH, alifbaFont, onOpen)
                        }
                        // The page being turned, over at the spine: its front, then once past halfway, its back
                        if (turning != 0) {
                            val f = turn.value
                            val forward = turning > 0
                            val front = pages.getOrNull(spread * 2 + if (forward) 1 else 0)
                            val back = pages.getOrNull(if (forward) spread * 2 + 2 else spread * 2 - 1)
                            val pastHalf = f >= 0.5f
                            Box(
                                Modifier.offset(x = if (forward) pageW else 0.dp).size(pageW, pageH).graphicsLayer {
                                    transformOrigin = TransformOrigin(if (forward) 0f else 1f, 0.5f)
                                    rotationY = (if (forward) -180f else 180f) * f
                                    cameraDistance = 14f * density.density
                                }
                            ) {
                                Box(Modifier.fillMaxSize().graphicsLayer { if (pastHalf) scaleX = -1f }) {
                                    // Seen from the back, the page is the other side of the leaf: the far page of the next spread
                                    PageView(if (pastHalf) back else front, if (pastHalf) forward else !forward, book, pageW, pageH, alifbaFont, null)
                                }
                                // A little shade as it stands up
                                Box(Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.18f * (1f - abs(1f - 2f * f)))))
                            }
                        }
                        // The spine down the middle
                        Box(
                            Modifier.offset(x = pageW - 9.dp).size(18.dp, pageH).background(
                                Brush.horizontalGradient(0f to Color.Transparent, 0.5f to Color.Black.copy(alpha = 0.16f), 1f to Color.Transparent)
                            )
                        )
                    }
                }
                PageArrow(Icons.AutoMirrored.Rounded.KeyboardArrowRight, enabled = spread < spreads - 1) { flip(1) }
            }
        }
    }
}

@Composable
private fun PageView(page: AlbumPage?, isLeft: Boolean, book: AlbumBookData, w: Dp, h: Dp, alifbaFont: FontFamily, onOpen: ((String) -> Unit)?) {
    val shape = if (isLeft) RoundedCornerShape(topStart = 10.dp, bottomStart = 10.dp) else RoundedCornerShape(topEnd = 10.dp, bottomEnd = 10.dp)
    Box(Modifier.size(w, h).clip(shape).background(paper).border(1.dp, paperEdge, shape).padding(horizontal = 14.dp, vertical = 12.dp)) {
        when (page) {
            AlbumPage.Title -> Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                Image(painterResource(R.drawable.activity_icon_albums), contentDescription = null, modifier = Modifier.size(h * 0.28f))
                Spacer(Modifier.height(10.dp))
                Text(book.title, fontFamily = alifbaFont, fontWeight = FontWeight.Bold, fontSize = 22.sp, lineHeight = 26.sp, color = book.theme.ink, textAlign = TextAlign.Center)
                Spacer(Modifier.height(8.dp))
                Text(
                    book.countText, fontFamily = alifbaFont, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = book.theme.ink,
                    modifier = Modifier.background(book.theme.header, CircleShape).padding(horizontal = 14.dp, vertical = 5.dp)
                )
                // How full the book is, for a book of things to find
                if (book.count == null) {
                    Spacer(Modifier.height(10.dp))
                    Box(Modifier.fillMaxWidth(0.7f).height(10.dp).background(paperEdge, CircleShape)) {
                        Box(Modifier.fillMaxWidth(if (book.total == 0) 0f else book.found.toFloat() / book.total).fillMaxHeight().background(safariGold, CircleShape))
                    }
                }
            }
            AlbumPage.End -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text(book.endText, fontFamily = alifbaFont, fontWeight = FontWeight.Bold, fontSize = 18.sp, color = book.theme.ink.copy(alpha = 0.5f), textAlign = TextAlign.Center)
            }
            is AlbumPage.Photos -> Column(Modifier.fillMaxSize()) {
                Text(
                    page.title, fontFamily = alifbaFont, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = book.theme.ink, maxLines = 1, overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.background(book.theme.header, CircleShape).padding(horizontal = 12.dp, vertical = 3.dp)
                )
                Spacer(Modifier.height(6.dp))
                // Each polaroid as big as fits its place in the grid (3 by 2, or 2 by 2 for wide pictures), leaving room
                // for the caption: a polaroid stands 0.38 of its width plus its picture's height
                val cellW = (w - 28.dp) / book.perRow
                val cellH = (h - 24.dp - 34.dp) / ROWS
                val size = minOf(cellW - 8.dp, (cellH - 6.dp) / (0.38f + 0.86f / book.aspect))
                // Rows from the top, so a page with only a few polaroids still starts where a full one does
                Column(Modifier.fillMaxSize().padding(top = 4.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    page.items.chunked(book.perRow).forEach { row ->
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                            row.forEach { item ->
                                val tilt = ((item.id.hashCode() % 7) - 3) * 1.3f
                                Polaroid(item, book, alifbaFont, size, tilt, showName = true, onTap = if (item.found && onOpen != null) ({ onOpen(item.id) }) else null)
                            }
                            repeat(book.perRow - row.size) { Spacer(Modifier.width(size)) }
                        }
                    }
                }
            }
            null -> {}
        }
    }
}

/**
 * A polaroid: a white frame, a picture (the thing in colour on the activity's tint once found, a grey "?" until then;
 * square, or as wide as the book's [AlbumBookData.aspect]), and its name written underneath. [size] is the frame's width.
 */
@Composable
private fun Polaroid(item: AlbumItem, book: AlbumBookData, alifbaFont: FontFamily, size: Dp, tilt: Float, showName: Boolean, onTap: (() -> Unit)? = null) {
    val theme = book.theme
    val pad = size * 0.07f
    Column(
        Modifier.rotate(tilt).width(size).shadow(3.dp, RoundedCornerShape(3.dp)).background(Color.White, RoundedCornerShape(3.dp))
            .then(if (onTap != null) Modifier.clickable { JourneySounds.play(JourneyEffect.Click); onTap() } else Modifier)
            .padding(start = pad, end = pad, top = pad, bottom = if (showName) pad * 0.5f else pad * 2.2f),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(Modifier.fillMaxWidth().aspectRatio(book.aspect).background(if (item.found) theme.photo else notFound), contentAlignment = Alignment.Center) {
            val draw = book.picture
            if (item.found && draw != null) draw(item, Modifier.fillMaxSize())
            else if (item.found && item.art.isNotEmpty()) ZooArt(item.art, Modifier.fillMaxSize().padding(size * 0.06f))
            else Text("?", fontFamily = alifbaFont, fontWeight = FontWeight.Bold, fontSize = (size.value * 0.3f).sp, color = Color(0xFFBDB5A6))
        }
        if (showName) Text(
            if (item.found) item.name else "?", fontFamily = alifbaFont, fontWeight = FontWeight.Bold, fontSize = (size.value * 0.105f).coerceIn(10f, 15f).sp,
            color = if (item.found) activityInk else Color(0xFFBDB5A6), maxLines = 1, overflow = TextOverflow.Ellipsis, textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth().padding(top = pad * 0.6f)
        )
    }
}

@Composable
private fun PageArrow(icon: androidx.compose.ui.graphics.vector.ImageVector, enabled: Boolean, onClick: () -> Unit) {
    Box(Modifier.padding(horizontal = 8.dp).size(46.dp), contentAlignment = Alignment.Center) {
        if (enabled) Box(
            Modifier.size(46.dp).shadow(4.dp, CircleShape).background(Color.White, CircleShape).clickable(onClick = onClick),
            contentAlignment = Alignment.Center
        ) { Icon(icon, contentDescription = null, tint = activityInk, modifier = Modifier.size(30.dp)) }
    }
}

/** The bar over the open book, and over the colouring album while it loads: back, the title (and count), and close */
@Composable
internal fun AlbumTopBar(title: String, count: String?, isTablet: Boolean, alifbaFont: FontFamily, onBack: () -> Unit, light: Boolean = false) {
    Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
        Box(
            Modifier.size(if (isTablet) 56.dp else 44.dp).shadow(4.dp, CircleShape).background(Color.White, CircleShape).clickable { JourneySounds.play(JourneyEffect.Click); onBack() },
            contentAlignment = Alignment.Center
        ) { Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = activityInk, modifier = Modifier.size(if (isTablet) 30.dp else 24.dp)) }
        Spacer(Modifier.width(12.dp))
        Row(
            Modifier.shadow(4.dp, CircleShape).background(Color.White, CircleShape).padding(start = 8.dp, end = 16.dp, top = 5.dp, bottom = 5.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Image(painterResource(R.drawable.activity_icon_albums), contentDescription = null, modifier = Modifier.size(if (isTablet) 38.dp else 30.dp))
            Spacer(Modifier.width(6.dp))
            Text(title, fontFamily = alifbaFont, fontWeight = FontWeight.Bold, fontSize = if (isTablet) 22.sp else 18.sp, color = activityInk, maxLines = 1)
        }
        count?.let {
            Spacer(Modifier.width(8.dp))
            Text(it, fontFamily = alifbaFont, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Color.White, maxLines = 1,
                modifier = Modifier.shadow(3.dp, CircleShape).background(safariGold, CircleShape).padding(horizontal = 14.dp, vertical = 7.dp))
        }
        Spacer(Modifier.weight(1f))
        CloseButton(isTablet = isTablet, onClose = onBack)
    }
}
