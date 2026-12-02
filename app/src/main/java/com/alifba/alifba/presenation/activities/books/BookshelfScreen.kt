package com.alifba.alifba.presenation.activities.books

import com.alifba.alifba.presenation.activities.ActivityFreeBadge
import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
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
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.alifba.alifba.R
import com.alifba.alifba.presenation.activities.CardArt
import com.alifba.alifba.presenation.activities.CloseButton
import com.alifba.alifba.presenation.activities.HubItem
import com.alifba.alifba.presenation.activities.activityInk
import com.alifba.alifba.presenation.activities.journey.JourneyEffect
import com.alifba.alifba.presenation.activities.journey.JourneySounds
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch

// The Bookshelf: every book of the hub's Bookshelf section standing on wooden shelves with its cover facing out, as in
// a children's library. A finished book wears a gold ribbon; a free book says "FREE" to a child without premium,
// and a premium one opens the paywall. The section's cards that aren't books yet stand there too, dimmed, "Coming soon".
// Tapping a book lifts it into the middle and swings its cover open into the reader. iOS: BookshelfScreen.swift.

internal object BookCopy {
    const val TITLE = "Bookshelf"
    const val SOON = "Coming soon"
    const val UNAVAILABLE = "This book isn't ready yet. Check the internet and try again."
}

internal val wallColour = Color(0xFFF6E7D3)
internal val woodColour = Color(0xFFA7744A)
internal val woodEdge = Color(0xFF7E5232)
internal val paperColour = Color(0xFFFFFBF1)
internal val ribbonGold = Color(0xFFE8B33A)
private const val LIFT_MS = 420
private const val SWING_MS = 650

/** A spot on the shelf: a hub card, and its book once loaded (null for a card that isn't a book yet) */
private data class ShelfBook(val item: HubItem, val book: Book?, val isBook: Boolean)

/**
 * The Bookshelf. [items] are the Bookshelf section's cards; those of type "book" open, the rest wait "Coming soon".
 * [isPremium] and [onPaywall] lock premium books for a child without premium.
 */
@Composable
fun BookshelfScreen(items: List<HubItem>, alifbaFont: FontFamily, isTablet: Boolean, isPremium: Boolean, onPaywall: () -> Unit, onClose: () -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val store = remember { BookStore(context) }
    var shelf by remember { mutableStateOf<List<ShelfBook>?>(null) }
    val progress = remember { mutableStateMapOf<String, BookProgress>() }
    /** The book being lifted off the shelf and opened, from where its cover was */
    var opening by remember { mutableStateOf<Pair<Book, Rect>?>(null) }
    var reading by remember { mutableStateOf<Book?>(null) }
    val bounds = remember { mutableStateMapOf<String, Rect>() }

    LaunchedEffect(items) {
        JourneySounds.load(context)
        shelf = coroutineScope {
            items.sortedBy { it.order }.map { item ->
                async { ShelfBook(item, if (item.type == BOOK_TYPE) Book.load(item.id) else null, item.type == BOOK_TYPE) }
            }.awaitAll()
        }
        shelf.orEmpty().filter { it.book != null }.forEach { progress[it.item.id] = store.load(it.item.id) }
    }

    reading?.let { book ->
        BookReaderScreen(book, alifbaFont, isTablet, onClose = {
            reading = null
            // The ribbon may have changed
            scope.launch { progress[book.id] = store.load(book.id) }
        })
        return
    }

    BackHandler { onClose() }
    Box(Modifier.fillMaxSize().background(wallColour)) {
        Column(Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.safeDrawing)) {
            // The title, and close
            Row(Modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = if (isTablet) 24.dp else 14.dp), verticalAlignment = Alignment.CenterVertically) {
                Row(
                    Modifier.shadow(4.dp, CircleShape).background(Color.White, CircleShape).padding(start = 10.dp, end = 18.dp, top = 8.dp, bottom = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Image(painterResource(R.drawable.activity_icon_bookshelf), contentDescription = null, modifier = Modifier.size(if (isTablet) 44.dp else 34.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(BookCopy.TITLE, fontFamily = alifbaFont, fontWeight = FontWeight.Bold, fontSize = if (isTablet) 26.sp else 20.sp, color = activityInk, maxLines = 1)
                }
                Spacer(Modifier.weight(1f))
                CloseButton(isTablet = isTablet, onClose = onClose)
            }
            BoxWithConstraints(Modifier.fillMaxWidth().weight(1f).padding(horizontal = 24.dp).padding(bottom = 12.dp), contentAlignment = Alignment.Center) {
                val list = shelf
                if (list == null) {
                    CircularProgressIndicator(color = activityInk)
                    return@BoxWithConstraints
                }
                // Two shelves at most on a phone; each cover as tall as fits, a little taller than wide
                val rows = if (list.size > 4 && !isTablet) 2 else if (list.size > 5) 2 else 1
                val perRow = (list.size + rows - 1) / rows
                val coverH = minOf((maxHeight - 34.dp * rows) / rows * 0.86f, if (isTablet) 300.dp else 210.dp)
                val coverW = coverH * 0.75f
                Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.SpaceEvenly) {
                    list.chunked(perRow.coerceAtLeast(1)).forEach { row ->
                        Shelf {
                            row.forEach { spot ->
                                val book = spot.book
                                val locked = (book?.premium == true || spot.item.premium) && !isPremium
                                BookCover(
                                    spot, book, progress[spot.item.id]?.finished == true, spot.isBook && !locked && !isPremium, coverW, coverH, alifbaFont,
                                    modifier = Modifier.onGloballyPositioned { bounds[spot.item.id] = it.boundsInRoot() }
                                ) {
                                    JourneySounds.play(JourneyEffect.Click)
                                    when {
                                        locked -> onPaywall()
                                        book != null && opening == null -> opening = book to (bounds[spot.item.id] ?: Rect.Zero)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
        opening?.let { (book, from) -> OpeningBook(book, from, alifbaFont) { opening = null; reading = book } }
    }
}

/** A shelf: its books standing on a wooden plank with a darker front edge */
@Composable
private fun Shelf(books: @Composable () -> Unit) {
    Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
        Row(horizontalArrangement = Arrangement.spacedBy(26.dp), verticalAlignment = Alignment.Bottom, modifier = Modifier.padding(horizontal = 30.dp)) { books() }
        Box(Modifier.fillMaxWidth().height(14.dp).shadow(5.dp, RoundedCornerShape(4.dp)).background(woodColour, RoundedCornerShape(4.dp)))
        Box(Modifier.fillMaxWidth(0.98f).height(8.dp).background(woodEdge, RoundedCornerShape(bottomStart = 4.dp, bottomEnd = 4.dp)))
    }
}

/**
 * A book standing with its cover out: the cover picture, a darker spine down its left edge, its title on a little
 * plate, a gold ribbon once finished, a lock when it's premium and the child isn't, and "Coming soon" for a card
 * that isn't a book yet.
 */
@Composable
private fun BookCover(
    spot: ShelfBook, book: Book?, finished: Boolean, showFree: Boolean, w: Dp, h: Dp, alifbaFont: FontFamily,
    modifier: Modifier = Modifier, onTap: () -> Unit
) {
    val soon = !spot.isBook
    val shape = RoundedCornerShape(topStart = 3.dp, bottomStart = 3.dp, topEnd = 9.dp, bottomEnd = 9.dp)
    Box(modifier.size(w, h + 20.dp)) {
        Box(
            Modifier.size(w, h).shadow(8.dp, shape).clip(shape).background(Color(0xFFCDE8F7))
                .then(if (soon) Modifier else Modifier.clickable(interactionSource = remember { MutableInteractionSource() }, indication = null, onClick = onTap))
        ) {
            when {
                book != null -> AsyncImage(book.coverUrl, contentDescription = book.title, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
                spot.item.art is CardArt.Bundled -> Image(painterResource((spot.item.art as CardArt.Bundled).res), null, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
                spot.item.art is CardArt.Remote -> AsyncImage((spot.item.art as CardArt.Remote).url, null, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
            }
            // The spine
            Box(Modifier.fillMaxHeight().width(w * 0.07f).background(Brush.horizontalGradient(listOf(Color.Black.copy(alpha = 0.28f), Color.Transparent))))
            // The title on its plate
            Text(
                spot.item.title, fontFamily = alifbaFont, fontWeight = FontWeight.Bold, fontSize = (h.value * 0.075f).coerceIn(12f, 19f).sp, lineHeight = (h.value * 0.09f).coerceIn(14f, 22f).sp,
                color = activityInk, textAlign = TextAlign.Center, maxLines = 2, overflow = TextOverflow.Ellipsis,
                modifier = Modifier.align(Alignment.BottomCenter).padding(start = w * 0.1f, end = 8.dp, bottom = 10.dp).fillMaxWidth()
                    .background(paperColour.copy(alpha = 0.94f), RoundedCornerShape(10.dp)).border(2.dp, ribbonGold, RoundedCornerShape(10.dp)).padding(horizontal = 6.dp, vertical = 5.dp)
            )
            if (soon) {
                Box(Modifier.fillMaxSize().background(Color.White.copy(alpha = 0.55f)))
                Text(
                    BookCopy.SOON, fontFamily = alifbaFont, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Color.White, maxLines = 1,
                    modifier = Modifier.align(Alignment.Center).background(activityInk.copy(alpha = 0.8f), CircleShape).padding(horizontal = 12.dp, vertical = 5.dp)
                )
            }
            if (showFree) ActivityFreeBadge(modifier = Modifier.align(Alignment.TopStart).padding(start = w * 0.1f, top = 8.dp))
        }
        // The gold ribbon of a finished book, hanging from its top past the bottom
        if (finished) Canvas(Modifier.offset(x = w - w * 0.26f).size(w * 0.16f, h + 20.dp)) {
            val path = Path().apply {
                moveTo(0f, 0f); lineTo(size.width, 0f); lineTo(size.width, size.height); lineTo(size.width / 2, size.height - size.width * 0.6f); lineTo(0f, size.height); close()
            }
            drawPath(path, ribbonGold)
            drawPath(path, Color(0xFF2B2B33), style = androidx.compose.ui.graphics.drawscope.Stroke(width = 2.dp.toPx()))
        }
    }
}

/**
 * The book lifting off the shelf into the middle of the screen, then its cover swinging open on its left edge to
 * show the first page, after which the reader takes over.
 */
@Composable
private fun OpeningBook(book: Book, from: Rect, alifbaFont: FontFamily, onOpened: () -> Unit) {
    val lift = remember { Animatable(0f) }
    val swing = remember { Animatable(0f) }
    val density = LocalDensity.current
    LaunchedEffect(book.id) {
        lift.animateTo(1f, tween(LIFT_MS, easing = FastOutSlowInEasing))
        JourneySounds.play(JourneyEffect.Cloth)
        swing.animateTo(1f, tween(SWING_MS, easing = FastOutSlowInEasing))
        onOpened()
    }
    BoxWithConstraints(
        Modifier.fillMaxSize().background(Color(0xFF1F2A44).copy(alpha = 0.55f * lift.value))
            .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) {}
    ) {
        val screenW = with(density) { maxWidth.toPx() }
        val screenH = with(density) { maxHeight.toPx() }
        val toH = screenH * 0.82f
        val toW = toH * 0.75f
        val k = lift.value
        val w = from.width + (toW - from.width) * k
        val hh = from.height + (toH - from.height) * k
        // The cover's left edge ends just left of the middle, so the open book is centred
        val x = from.left + ((screenW / 2) - from.left) * k
        val y = from.top + ((screenH - toH) / 2 - from.top) * k
        val xDp = with(density) { x.toDp() }
        val yDp = with(density) { y.toDp() }
        val wDp = with(density) { w.toDp() }
        val hDp = with(density) { hh.toDp() }
        // The first page under the cover, appearing as it swings
        Box(Modifier.offset(xDp, yDp).size(wDp, hDp).shadow(10.dp, RoundedCornerShape(8.dp)).background(paperColour, RoundedCornerShape(8.dp)))
        val angle = -180f * swing.value
        Box(
            Modifier.offset(xDp, yDp).size(wDp, hDp).graphicsLayer {
                transformOrigin = TransformOrigin(0f, 0.5f)
                rotationY = angle
                cameraDistance = 16f * density.density
                alpha = if (angle < -90f) 0f else 1f
            }.shadow(10.dp, RoundedCornerShape(8.dp)).clip(RoundedCornerShape(8.dp))
        ) {
            AsyncImage(book.coverUrl, contentDescription = book.title, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
        }
        // The inside of the cover, on the left once it has swung past halfway
        if (angle < -90f) Box(
            Modifier.offset(xDp - wDp, yDp).size(wDp, hDp).graphicsLayer {
                transformOrigin = TransformOrigin(1f, 0.5f)
                rotationY = angle + 180f
                cameraDistance = 16f * density.density
            }.shadow(10.dp, RoundedCornerShape(8.dp)).background(paperColour, RoundedCornerShape(8.dp))
        )
    }
}
