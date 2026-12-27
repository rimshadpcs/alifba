package com.alifba.alifba.presenation.activities.colouring

import com.alifba.alifba.presenation.activities.ActivityFreeBadge
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.animation.togetherWith
import androidx.compose.animation.scaleIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.fadeIn
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.Undo
import androidx.compose.material.icons.rounded.Add
import androidx.compose.runtime.key
import com.alifba.alifba.presenation.activities.safari.safariBlue
import androidx.compose.material.icons.rounded.FormatColorReset
import androidx.compose.material.icons.rounded.RestartAlt
import com.alifba.alifba.presenation.activities.safari.CardTheme
import com.alifba.alifba.presenation.activities.safari.SafariConfirm
import androidx.compose.material.icons.rounded.AutoFixNormal
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.alifba.alifba.R
import com.alifba.alifba.presenation.activities.CloseButton
import com.alifba.alifba.presenation.activities.activityInk
import com.alifba.alifba.presenation.activities.activitySky
import com.alifba.alifba.presenation.activities.journey.JourneyEffect
import com.alifba.alifba.presenation.garden.GardenColouringReward
import com.alifba.alifba.presenation.garden.MyGardenKeeper
import com.alifba.alifba.presenation.activities.journey.JourneySounds
import com.alifba.alifba.presenation.activities.safari.safariGold
import com.alifba.alifba.presenation.activities.voyage.sparkle
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.sin

// A colouring book: its pages as thumbnails (in the child's own colours so far), and the colouring screen, where a
// tap fills an area with the chosen colour. Calm on purpose: soft colours, a gentle spreading fill, no timers, and a
// finished page always looks pretty. iOS: ColouringScreen.swift.

private val OUTLINE = Color(0xFF2B2B33)
/** The page's paper */
internal val PAPER = Color(0xFFFFFDF7)
private const val FILL_MS = 700
private const val UNDO_STEPS = 50
/** How long after the last fill the progress goes to the account */
private const val SYNC_AFTER_MS = 1500L
/** Fills are counted for analytics and sent this often, not on every tap */
private const val FILLS_EVERY_MS = 30_000L
private const val MAX_ZOOM = 4f

/** Sends a page's last fills to the account after its screen has gone */
private val leftoverScope = kotlinx.coroutines.CoroutineScope(kotlinx.coroutines.Dispatchers.IO + kotlinx.coroutines.SupervisorJob())

internal object ColouringCopy {
    const val PAGES = "pages"
    const val LOADING_FAILED = "This book isn't ready yet. Check the internet and try again."
    const val NEXT = "Next page"
    const val UNDO = "Undo"
    const val ERASER = "Eraser"
    const val RESET = "Start again"
    const val RESET_BODY = "The whole page goes back to white, ready to colour again."
    const val KEEP = "Keep colouring"
}

/**
 * A colouring book, from the hub: the row of its pages, and the page being coloured over it. [isPremium] and
 * [onPaywall] lock the premium pages for a child without premium.
 */
@Composable
fun ColouringBookScreen(bookId: String, alifbaFont: FontFamily, isTablet: Boolean, isPremium: Boolean, onPaywall: () -> Unit, onClose: () -> Unit) {
    val context = LocalContext.current
    val store = remember { ColouringStore(context) }
    var book by remember { mutableStateOf<ColouringBook?>(null) }
    var failed by remember { mutableStateOf(false) }
    val pages = remember { mutableStateMapOf<String, ColouringPage>() }
    val progress = remember { mutableStateMapOf<String, ColouringProgress>() }
    var openAt by remember { mutableIntStateOf(-1) }
    var albumOpen by remember { mutableStateOf(false) }

    LaunchedEffect(bookId) {
        // The fill's twinkle and the other effects, ready before the first tap
        JourneySounds.load(context)
        val b = ColouringBook.load(bookId)
        if (b == null) { failed = true; return@LaunchedEffect }
        book = b
        ColouringAnalytics.capture("colouring_book_opened", mapOf("book_id" to bookId))
        b.pages.forEach { progress[it.id] = store.load(it.id) }
        pages.putAll(ColouringCache(context).pages(b))
        if (pages.isEmpty()) failed = true
    }

    val b = book
    val open = b?.pages?.getOrNull(openAt)
    val openPage = open?.let { pages[it.id] }
    if (b != null && open != null && openPage != null) {
        BackHandler { openAt = -1 }
        // The next page that can be opened, if any
        val next = (openAt + 1 until b.pages.size).firstOrNull { pages[b.pages[it].id] != null }
        ColouringPageScreen(
            book = b, info = open, page = openPage, start = progress[open.id] ?: ColouringProgress(), store = store,
            alifbaFont = alifbaFont, isTablet = isTablet,
            onProgress = { progress[open.id] = it },
            onNext = next?.let { n -> { if (b.pages[n].premium && !isPremium) onPaywall() else openAt = n } },
            onBack = { openAt = -1 }
        )
        return
    }

    BackHandler { onClose() }
    Box(Modifier.fillMaxSize().background(activitySky)) {
        Column(Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.safeDrawing)) {
            // The title, "My album", and close
            Row(Modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = if (isTablet) 28.dp else 18.dp), verticalAlignment = Alignment.CenterVertically) {
                Row(
                    Modifier.shadow(4.dp, CircleShape).background(Color.White, CircleShape).padding(start = 10.dp, end = 18.dp, top = 8.dp, bottom = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Image(painterResource(R.drawable.activity_icon_colouring), contentDescription = null, modifier = Modifier.size(if (isTablet) 44.dp else 34.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(b?.title ?: "", fontFamily = alifbaFont, fontWeight = FontWeight.Bold, fontSize = if (isTablet) 26.sp else 20.sp, color = activityInk, maxLines = 1)
                }
                b?.let {
                    Spacer(Modifier.width(10.dp))
                    Text(
                        "${it.pages.size} ${ColouringCopy.PAGES}", fontFamily = alifbaFont, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Color.White,
                        modifier = Modifier.shadow(3.dp, CircleShape).background(Color(0xFFE87A90), CircleShape).padding(horizontal = 14.dp, vertical = 7.dp)
                    )
                }
                Spacer(Modifier.weight(1f))
                // The pictures added to the album, as in the other activities
                Text(
                    ColouringAlbumCopy.MY_ALBUM, fontFamily = alifbaFont, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Color.White, maxLines = 1,
                    modifier = Modifier.shadow(4.dp, CircleShape).clip(CircleShape).background(safariBlue)
                        .clickable { JourneySounds.play(JourneyEffect.Click); albumOpen = true }
                        .padding(horizontal = 20.dp, vertical = 10.dp)
                )
                Spacer(Modifier.width(12.dp))
                CloseButton(isTablet = isTablet, onClose = onClose)
            }
            Box(Modifier.fillMaxWidth().weight(1f), contentAlignment = Alignment.Center) {
                when {
                    failed && pages.isEmpty() -> Text(ColouringCopy.LOADING_FAILED, fontFamily = alifbaFont, fontWeight = FontWeight.Bold, fontSize = 18.sp, color = activityInk, textAlign = TextAlign.Center, modifier = Modifier.padding(24.dp))
                    b == null || (pages.isEmpty() && !failed) -> CircularProgressIndicator(color = activityInk)
                    else -> BoxWithConstraints(Modifier.fillMaxSize()) {
                        // The pages, as big as fits two and a bit across
                        val thumbW = minOf((maxWidth - 48.dp) / 2.6f, (maxHeight - 60.dp) * (16f / 9f), if (isTablet) 380.dp else 300.dp)
                        LazyRow(
                            Modifier.align(Alignment.Center),
                            contentPadding = PaddingValues(horizontal = 24.dp),
                            horizontalArrangement = Arrangement.spacedBy(if (isTablet) 24.dp else 18.dp)
                        ) {
                            itemsIndexed(b.pages, key = { _, p -> p.id }) { i, info ->
                                PageThumb(info, pages[info.id], progress[info.id] ?: ColouringProgress(), showFree = !info.premium && !isPremium, width = thumbW, alifbaFont = alifbaFont) {
                                    JourneySounds.play(JourneyEffect.Click)
                                    if (info.premium && !isPremium) onPaywall() else if (pages[info.id] != null) openAt = i
                                }
                            }
                        }
                    }
                }
            }
        }
        // The album, over the book's pages
        if (albumOpen) ColouringAlbumScreen(alifbaFont, isTablet, onClose = { albumOpen = false })
    }
}

/**
 * A page in the book's row: the page in the child's colours so far, its title, a tick once finished, and "FREE" on a free
 * page for a child without premium. A premium page looks like any other; tapping it shows the paywall.
 */
@Composable
private fun PageThumb(info: ColouringPageInfo, page: ColouringPage?, progress: ColouringProgress, showFree: Boolean, width: androidx.compose.ui.unit.Dp, alifbaFont: FontFamily, onOpen: () -> Unit) {
    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.width(width).clickable(onClick = onOpen)) {
        Box(Modifier.fillMaxWidth().aspectRatio(16f / 9f).shadow(6.dp, RoundedCornerShape(16.dp)).clip(RoundedCornerShape(16.dp)).background(PAPER)) {
            if (page != null) PageDrawing(page, progress.fills, Modifier.fillMaxSize(), lineBoost = 1.8f)
            if (progress.done) Box(
                Modifier.align(Alignment.TopEnd).padding(8.dp).size(30.dp).shadow(3.dp, CircleShape).background(safariGold, CircleShape),
                contentAlignment = Alignment.Center
            ) { Icon(Icons.Rounded.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(20.dp)) }
            if (showFree) ActivityFreeBadge(modifier = Modifier.align(Alignment.TopStart).padding(8.dp))
        }
        Spacer(Modifier.height(10.dp))
        Text(info.title, fontFamily = alifbaFont, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = activityInk, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

/** A fill spreading across an area from where it was tapped */
internal data class FillAnim(val regionId: String, val from: Color, val to: Color, val at: Offset, val radius: Float)

/**
 * Draws [page] filling its box: every area in its colour from [fills] (white when empty, its own colour when
 * locked), then the outlines over them. [anim] is a fill still spreading, [p] how far (0 to 1). [lineBoost] thickens
 * the outlines for small copies, like the book's thumbnails.
 */
@Composable
internal fun PageDrawing(page: ColouringPage, fills: Map<String, String>, modifier: Modifier, anim: FillAnim? = null, p: Float = 1f, lineBoost: Float = 1f) {
    Canvas(modifier) { drawPage(page, fills, anim, p, lineBoost) }
}

internal fun DrawScope.drawPage(page: ColouringPage, fills: Map<String, String>, anim: FillAnim?, p: Float, lineBoost: Float) {
    val s = size.width / PAGE_W
    withTransform({ scale(s, s, Offset.Zero) }) {
        for (r in page.regions) {
            val colour = r.lockedColour ?: swatch(fills[r.id])?.colour ?: Color.White
            if (anim != null && anim.regionId == r.id && p < 1f) {
                drawPath(r.drawPath, anim.from)
                clipPath(r.drawPath) { drawCircle(anim.to, anim.radius * p, anim.at) }
            } else drawPath(r.drawPath, colour)
        }
        for (line in page.lines) drawPath(line.path, OUTLINE, style = Stroke(line.width * lineBoost, cap = StrokeCap.Round, join = StrokeJoin.Round))
        // A few soft sparkles where the fill began
        if (anim != null && p < 1f) for (k in 0 until 6) {
            val a = k * (2 * PI.toFloat() / 6) + 0.4f
            val d = 26f + 70f * p
            sparkle(anim.at + Offset(cos(a) * d, sin(a) * d), 7f * (1f - p * 0.5f), if (k % 2 == 0) safariGold else Color.White, alpha = 1f - p)
        }
    }
}

/**
 * Colouring one page. Tap an area to fill it with the chosen colour; the eraser makes it white again; undo steps
 * back. Pinch to zoom in on small areas, drag to move, double-tap to see the whole page again. A locked area gives a
 * gentle wobble and says what it is. Every fill is kept on the device straight away and sent to the account soon after.
 */
@Composable
private fun ColouringPageScreen(
    book: ColouringBook, info: ColouringPageInfo, page: ColouringPage, start: ColouringProgress, store: ColouringStore,
    alifbaFont: FontFamily, isTablet: Boolean, onProgress: (ColouringProgress) -> Unit, onNext: (() -> Unit)?, onBack: () -> Unit
) {
    val scope = rememberCoroutineScope()
    val density = LocalDensity.current
    val context = LocalContext.current
    val album = remember { ColouringAlbumStore(context) }
    var progress by remember(info.id) { mutableStateOf(start) }
    /** The chosen swatch's id, or null for the eraser */
    var tool by remember { mutableStateOf<String?>(SOLID_SWATCHES.first().id) }
    /** The colour family whose shades are showing */
    var family by remember { mutableStateOf(swatchFamily(SOLID_SWATCHES.first().id)?.id ?: "blue") }
    val undo = remember(info.id) { mutableStateListOf<Pair<String, String?>>() }
    var anim by remember(info.id) { mutableStateOf<FillAnim?>(null) }
    val fill = remember(info.id) { Animatable(1f) }
    val wobble = remember(info.id) { Animatable(0f) }
    var note by remember(info.id) { mutableStateOf<String?>(null) }
    var zoom by remember(info.id) { mutableFloatStateOf(1f) }
    var pan by remember(info.id) { mutableStateOf(Offset.Zero) }
    var sync by remember { mutableStateOf<Job?>(null) }
    /** Asking before the page is wiped clean */
    var askReset by remember(info.id) { mutableStateOf(false) }
    /** The picture just added to the album, popping up and flying into it */
    var added by remember(info.id) { mutableStateOf<Map<String, String>?>(null) }
    /** This page's latest progress and fills not yet counted, kept apart so they reach this page even as the next opens */
    val latest = remember(info.id) { PageTally(start) }

    LaunchedEffect(info.id) { ColouringAnalytics.capture("colouring_page_opened", mapOf("book_id" to book.id, "page_id" to info.id)) }
    // Fills are counted and sent every half minute, not one event per tap
    fun sendFills(tally: PageTally = latest, pageId: String = info.id) {
        if (tally.filled > 0) ColouringAnalytics.capture("colouring_region_filled", mapOf("book_id" to book.id, "page_id" to pageId, "count" to tally.filled))
        tally.filled = 0
    }
    LaunchedEffect(info.id) { while (true) { delay(FILLS_EVERY_MS); sendFills() } }
    DisposableEffect(info.id) {
        val tally = latest
        val pageId = info.id
        onDispose {
            sendFills(tally, pageId)
            // Anything not yet sent to the account goes now
            sync?.cancel()
            val last = tally.progress
            leftoverScope.launch { store.saveRemote(pageId, last) }
        }
    }

    fun keep(next: ColouringProgress) {
        progress = next
        latest.progress = next
        onProgress(next)
        store.saveLocal(info.id, next)
        sync?.cancel()
        sync = scope.launch { delay(SYNC_AFTER_MS); store.saveRemote(info.id, next) }
    }

    /** Fills [region] with [to] (a swatch id, or null for white), spreading from [at] (page units) */
    fun paint(region: ColouringRegion, to: String?, at: Offset, record: Boolean = true) {
        val before = progress.fills[region.id]
        if (before == to) return
        val fromColour = swatch(before)?.colour ?: Color.White
        val toColour = swatch(to)?.colour ?: Color.White
        val b = region.bounds
        val radius = listOf(Offset(b.left, b.top), Offset(b.right, b.top), Offset(b.left, b.bottom), Offset(b.right, b.bottom)).maxOf { hypot(it.x - at.x, it.y - at.y) }
        anim = FillAnim(region.id, fromColour, toColour, at, radius)
        scope.launch { fill.snapTo(0f); fill.animateTo(1f, tween(FILL_MS, easing = FastOutSlowInEasing)) }
        if (record) {
            undo.add(region.id to before)
            if (undo.size > UNDO_STEPS) undo.removeAt(0)
        }
        val fills = if (to == null) progress.fills - region.id else progress.fills + (region.id to to)
        keep(progress.copy(fills = fills, updatedAt = System.currentTimeMillis()))
        latest.filled += 1
        // Every area coloured: the book's painted pot is earned
        if (to != null && before == null && page.regions.all { it.locked || it.id in fills }) MyGardenKeeper.finishedPage(info.id, book.id, book.title)
        JourneySounds.play(JourneyEffect.Fill)
    }

    /** Every area white again, as a fresh page: nothing to undo, not finished, and the whole page in view */
    fun reset() {
        undo.clear()
        anim = null
        zoom = 1f
        pan = Offset.Zero
        keep(progress.copy(fills = emptyMap(), done = false, doneAt = 0L, updatedAt = System.currentTimeMillis()))
        JourneySounds.play(JourneyEffect.Sparkle)
        ColouringAnalytics.capture("colouring_page_reset", mapOf("book_id" to book.id, "page_id" to info.id))
    }

    /** Keeps a copy of the picture as it is now in the album, once; the page itself carries on as it is */
    fun addToAlbum() {
        val fills = progress.fills
        val kept = album.local()
        when {
            kept.lastOrNull { it.pageId == info.id }?.fills == fills -> { JourneySounds.play(JourneyEffect.Click); note = ColouringAlbumCopy.ALREADY }
            kept.size >= ALBUM_MAX -> { JourneySounds.play(JourneyEffect.Click); note = ColouringAlbumCopy.FULL }
            else -> {
                val now = System.currentTimeMillis()
                val entry = ColouringAlbumEntry("${info.id}-$now", book.id, info.id, fills, now)
                album.addLocal(entry)
                leftoverScope.launch { album.saveRemote(entry) }
                MyGardenKeeper.finishedPage(info.id, book.id, book.title)
                added = fills
                JourneySounds.play(JourneyEffect.Stamp)
                ColouringAnalytics.capture("colouring_album_added", mapOf("book_id" to book.id, "page_id" to info.id, "count" to kept.size + 1))
            }
        }
    }

    fun tap(region: ColouringRegion?, at: Offset) {
        region ?: return
        if (region.locked) {
            // It never changes colour: a gentle wobble, and what it is
            JourneySounds.play(JourneyEffect.Click)
            note = region.note
            scope.launch { wobble.snapTo(0f); wobble.animateTo(1f, tween(520, easing = LinearEasing)) }
            return
        }
        paint(region, tool, at)
    }

    // The note shows for a little while
    LaunchedEffect(note) { if (note != null) { delay(3200); note = null } }

    BackHandler { if (askReset) askReset = false else onBack() }
    Box(Modifier.fillMaxSize().background(activitySky)) {
        Row(Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.safeDrawing).padding(vertical = 12.dp)) {
            // Left: back to the book and start again at the top, the next page at the bottom
            Column(Modifier.fillMaxHeight().padding(start = 14.dp, end = 10.dp), verticalArrangement = Arrangement.SpaceBetween) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    RoundTool(Icons.AutoMirrored.Rounded.ArrowBack, "Back", isTablet, onClick = onBack)
                    // Only once something has been coloured; it asks first
                    RoundTool(Icons.Rounded.RestartAlt, ColouringCopy.RESET, isTablet, enabled = progress.fills.isNotEmpty()) {
                        JourneySounds.play(JourneyEffect.Click)
                        askReset = true
                    }
                }
                // At the bottom: add to the album, then the next page
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    AlbumButton(isTablet, enabled = progress.fills.isNotEmpty(), onClick = ::addToAlbum)
                    if (onNext != null) RoundTool(Icons.AutoMirrored.Rounded.ArrowForward, ColouringCopy.NEXT, isTablet, tint = Color.White, background = Color(0xFF4A7FE0), onClick = onNext)
                }
            }
            // The page, as large as fits
            BoxWithConstraints(Modifier.weight(1f).fillMaxHeight(), contentAlignment = Alignment.Center) {
                val pageW = minOf(maxWidth, maxHeight * (16f / 9f))
                val pageH = pageW * (9f / 16f)
                val w = with(density) { pageW.toPx() }
                val h = with(density) { pageH.toPx() }
                val wob = wobble.value
                Box(
                    Modifier.size(pageW, pageH)
                        .graphicsLayer { translationX = sin(wob * PI.toFloat() * 6f) * 7.dp.toPx() * (1f - wob) }
                        .shadow(10.dp, RoundedCornerShape(22.dp)).clip(RoundedCornerShape(22.dp)).background(PAPER)
                        .pointerInput(info.id) {
                            detectTransformGestures { centroid, panChange, zoomChange, _ ->
                                val z = (zoom * zoomChange).coerceIn(1f, MAX_ZOOM)
                                val moved = centroid - (centroid - pan) * (z / zoom) + panChange
                                zoom = z
                                pan = Offset(moved.x.coerceIn(w - w * z, 0f), moved.y.coerceIn(h - h * z, 0f))
                            }
                        }
                        .pointerInput(info.id, zoom > 1f) {
                            detectTapGestures(
                                // Double-tap only when zoomed in, so a single tap fills straight away otherwise
                                onDoubleTap = if (zoom > 1f) ({ zoom = 1f; pan = Offset.Zero }) else null,
                                onTap = { t ->
                                    val s = w / PAGE_W
                                    val q = (t - pan) / zoom
                                    val at = Offset(q.x / s, q.y / s)
                                    tap(page.regionAt(at.x, at.y), at)
                                }
                            )
                        }
                ) {
                    PageDrawing(
                        page, progress.fills,
                        Modifier.fillMaxSize().graphicsLayer {
                            transformOrigin = TransformOrigin(0f, 0f)
                            scaleX = zoom
                            scaleY = zoom
                            translationX = pan.x
                            translationY = pan.y
                        },
                        anim = anim, p = fill.value
                    )
                    // What a locked area is
                    note?.let {
                        Text(
                            it, fontFamily = alifbaFont, fontWeight = FontWeight.Bold, fontSize = 17.sp, color = activityInk, textAlign = TextAlign.Center,
                            modifier = Modifier.align(Alignment.BottomCenter).padding(14.dp).shadow(4.dp, RoundedCornerShape(18.dp))
                                .background(Color.White, RoundedCornerShape(18.dp)).padding(horizontal = 18.dp, vertical = 10.dp)
                        )
                    }
                }
            }
            // Right: undo and the eraser, then the colours
            Column(Modifier.fillMaxHeight().padding(start = 12.dp, end = 14.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    RoundTool(Icons.AutoMirrored.Rounded.Undo, ColouringCopy.UNDO, isTablet, enabled = undo.isNotEmpty()) {
                        val (rid, before) = undo.removeAt(undo.lastIndex)
                        page.regions.firstOrNull { it.id == rid }?.let { r -> paint(r, before, Offset(r.bounds.centerX(), r.bounds.centerY()), record = false) }
                    }
                    RoundTool(Icons.Rounded.AutoFixNormal, ColouringCopy.ERASER, isTablet, selected = tool == null) {
                        JourneySounds.play(JourneyEffect.Click)
                        tool = null
                    }
                }
                Spacer(Modifier.height(12.dp))
                FamilyPalette(
                    tool = tool, family = family, size = if (isTablet) 58.dp else 44.dp,
                    modifier = Modifier.weight(1f),
                    onFamily = { family = it },
                    onTool = { tool = it }
                )
            }
        }
        added?.let { fills -> key(fills) { AddedToAlbum(page, fills, alifbaFont) { added = null } } }
        GardenColouringReward(book.id, ready = added == null)
        if (askReset) SafariConfirm(
            alifbaFont, onKeep = { askReset = false }, body = ColouringCopy.RESET_BODY, icon = Icons.Rounded.FormatColorReset,
            theme = CardTheme.COLOURING, keep = ColouringCopy.KEEP
        ) { askReset = false; reset() }
    }
}

/**
 * The colours: one column of colour families and, beside it, the chosen family's shades, light to dark. A family's
 * button always shows its main colour, and tapping it paints with that colour; a shade beside it changes only the
 * colour in use, never the family's button.
 */
@Composable
private fun FamilyPalette(
    tool: String?, family: String, size: androidx.compose.ui.unit.Dp,
    modifier: Modifier, onFamily: (String) -> Unit, onTool: (String) -> Unit
) {
    val shown = SWATCH_FAMILIES.firstOrNull { it.id == family } ?: SWATCH_FAMILIES.first()
    Row(modifier, horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.Top) {
        // The families
        Column(
            Modifier.width(size + 8.dp).fillMaxHeight().verticalScroll(rememberScrollState()).padding(4.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            SWATCH_FAMILIES.forEach { f ->
                SwatchDot(f.start, chosen = f.id == family && tool != null, size) {
                    JourneySounds.play(JourneyEffect.Click)
                    onFamily(f.id)
                    onTool(f.start.id)
                }
            }
        }
        // The chosen family's shades, on a soft tray so they read as one group
        AnimatedContent(
            targetState = shown,
            transitionSpec = {
                (fadeIn(tween(180)) + scaleIn(tween(220), initialScale = 0.85f, transformOrigin = TransformOrigin(0.5f, 0f)))
                    .togetherWith(fadeOut(tween(120)))
            },
            modifier = Modifier.width(size + 8.dp).fillMaxHeight(),
            contentAlignment = Alignment.TopCenter,
            label = "shades"
        ) { fam ->
            Column(Modifier.fillMaxHeight().verticalScroll(rememberScrollState()).padding(vertical = 4.dp)) {
                Column(
                    Modifier.background(Color.White.copy(alpha = 0.6f), RoundedCornerShape(size / 2 + 8.dp))
                        .padding(vertical = 8.dp, horizontal = 4.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    fam.shades.forEach { sw ->
                        SwatchDot(sw, chosen = tool == sw.id, size) {
                            JourneySounds.play(JourneyEffect.Click)
                            onTool(sw.id)
                        }
                    }
                }
            }
        }
    }
}

/** A round swatch; the chosen one is ringed in ink and a little bigger */
@Composable
private fun SwatchDot(sw: Swatch, chosen: Boolean, size: androidx.compose.ui.unit.Dp, onClick: () -> Unit) {
    val grow by animateFloatAsState(if (chosen) 1.14f else 1f, label = "swatch")
    Box(
        Modifier.size(size).scale(grow).shadow(if (chosen) 5.dp else 2.dp, CircleShape)
            .background(sw.colour, CircleShape)
            .border(if (chosen) 4.dp else 1.5.dp, if (chosen) activityInk else Color(0x332B2B33), CircleShape)
            .clickable(onClick = onClick)
    )
}

/** "Add to album": the albums' polaroid picture on a white button, with a small gold plus */
@Composable
private fun AlbumButton(isTablet: Boolean, enabled: Boolean, onClick: () -> Unit) {
    val size = if (isTablet) 56.dp else 46.dp
    Box(Modifier.size(size).graphicsLayer { alpha = if (enabled) 1f else 0.4f }) {
        Box(
            Modifier.fillMaxSize().shadow(4.dp, CircleShape).background(Color.White, CircleShape)
                .clickable(enabled = enabled, onClickLabel = ColouringAlbumCopy.ADD, onClick = onClick),
            contentAlignment = Alignment.Center
        ) { Image(painterResource(R.drawable.activity_icon_albums), contentDescription = ColouringAlbumCopy.ADD, modifier = Modifier.size(size * 0.66f)) }
        Box(
            Modifier.align(Alignment.TopEnd).offset(x = 4.dp, y = (-4).dp).size(20.dp).background(safariGold, CircleShape).border(2.dp, Color.White, CircleShape),
            contentAlignment = Alignment.Center
        ) { Icon(Icons.Rounded.Add, contentDescription = null, tint = Color.White, modifier = Modifier.size(14.dp)) }
    }
}

/**
 * The picture just added: a polaroid of it pops up in the middle with "Added to your album!", then flies down to the
 * album button at the bottom left and is gone.
 */
@Composable
private fun AddedToAlbum(page: ColouringPage, fills: Map<String, String>, alifbaFont: FontFamily, onDone: () -> Unit) {
    val pop = remember { Animatable(0f) }
    val fly = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        pop.animateTo(1f, spring(dampingRatio = 0.6f, stiffness = 320f))
        delay(900)
        fly.animateTo(1f, tween(480, easing = FastOutSlowInEasing))
        onDone()
    }
    BoxWithConstraints(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        val w = minOf(maxWidth * 0.42f, 420.dp)
        val toX = with(LocalDensity.current) { (-maxWidth / 2 + 40.dp).toPx() }
        val toY = with(LocalDensity.current) { (maxHeight / 2 - 90.dp).toPx() }
        Column(
            Modifier.graphicsLayer {
                val p = pop.value
                val f = fly.value
                val s = (0.3f + 0.7f * p) * (1f - 0.85f * f)
                scaleX = s
                scaleY = s
                rotationZ = -4f + 10f * f
                translationX = toX * f
                translationY = toY * f
                alpha = p.coerceIn(0f, 1f) * (1f - f * f)
            }.shadow(10.dp, RoundedCornerShape(4.dp)).background(Color.White, RoundedCornerShape(4.dp)).padding(start = 10.dp, end = 10.dp, top = 10.dp, bottom = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            PageDrawing(page, fills, Modifier.width(w).aspectRatio(PAGE_W / PAGE_H).background(PAPER), lineBoost = 1.4f)
            Text(ColouringAlbumCopy.ADDED, fontFamily = alifbaFont, fontWeight = FontWeight.Bold, fontSize = 17.sp, color = activityInk, maxLines = 1, modifier = Modifier.padding(top = 6.dp))
        }
    }
}

/** A page's latest progress and how many fills haven't been counted yet */
private class PageTally(var progress: ColouringProgress, var filled: Int = 0)

/** A round white button with an icon; [selected] rings it, as for the eraser */
@Composable
private fun RoundTool(
    icon: androidx.compose.ui.graphics.vector.ImageVector, label: String, isTablet: Boolean, enabled: Boolean = true, selected: Boolean = false,
    tint: Color = activityInk, background: Color = Color.White, onClick: () -> Unit
) {
    val size = if (isTablet) 56.dp else 46.dp
    Box(
        Modifier.size(size).shadow(4.dp, CircleShape).background(background, CircleShape)
            .border(if (selected) 4.dp else 0.dp, if (selected) activityInk else Color.Transparent, CircleShape)
            .clickable(enabled = enabled, onClickLabel = label, onClick = onClick),
        contentAlignment = Alignment.Center
    ) { Icon(icon, contentDescription = label, tint = if (enabled) tint else tint.copy(alpha = 0.3f), modifier = Modifier.size(size * 0.5f)) }
}
