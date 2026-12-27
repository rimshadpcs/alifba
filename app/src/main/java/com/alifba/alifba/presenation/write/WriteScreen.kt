package com.alifba.alifba.presenation.write

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.alifba.alifba.R
import com.alifba.alifba.presenation.SubscriptionViewModel
import com.alifba.alifba.presenation.garden.GardenRewardCard
import com.alifba.alifba.presenation.garden.MyGardenNews
import com.alifba.alifba.presenation.home.layout.ProfileViewModel
import com.alifba.alifba.presenation.home.layout.getAvatarImages
import com.alifba.alifba.presenation.paywall.Paywall
import com.alifba.alifba.presenation.paywall.PaywallVariant
import com.alifba.alifba.ui_components.dialogs.DailyLessonLimitDialog
import com.alifba.alifba.ui_components.widgets.LessonTheme
import com.alifba.alifba.ui_components.widgets.buttons.SoundEffectManager
import com.alifba.alifba.utils.QaMode
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.first
import kotlin.math.floor
import kotlin.math.min

private const val ROW = 112f
private const val TOP_ROOM = 150f
private const val BOTTOM_ROOM = 90f
private val noteInk = Color(0xFF8F7444)

/** Across the 390-wide page */
private fun spotX(i: Int) = listOf(195f, 275f, 195f, 115f)[Math.floorMod(i, 4)]

/**
 * TEMPORARY, for testing by hand: every writing lesson opens, in any order and without premium. Debug and QA builds only, so it
 * can't reach the Play Store. Set it to false to see the locks and the paywall again. iOS: WriteTesting in WriteDebug.swift.
 */
private val WRITE_OPEN_ALL = com.alifba.alifba.BuildConfig.DEBUG

/** The Write tab in the app: the notebook, a lesson over it, the paywall, and the garden's new flower */
@Composable
fun WriteScreen(profileViewModel: ProfileViewModel, navController: NavController, onShowBottomNav: (Boolean) -> Unit, onGarden: () -> Unit) {
    val context = LocalContext.current
    val progress = remember { WriteProgress(context) }
    val child by profileViewModel.currentChildProfile.collectAsState()
    val subscription: SubscriptionViewModel = hiltViewModel()
    val premium by subscription.isPremium.collectAsState()
    var open by remember { mutableStateOf<WriteSpot?>(null) }
    var paying by remember { mutableStateOf<WriteSpot?>(null) }
    // Today's new lessons are done
    var enoughToday by remember { mutableStateOf(false) }
    val scroll = remember { ScrollState(0) }
    // The children this visit was sent to PostHog for
    val told = remember { mutableSetOf<String>() }
    LaunchedEffect(child?.profileId) {
        progress.open(child?.profileId)
        // A moment later, so a quick pass through the tabs isn't a visit, and the child is known
        delay(1000)
        if (told.add(child?.profileId.orEmpty())) com.alifba.alifba.utils.AppEvents.send("write_tab_opened",
            mapOf("steps_done" to progress.book.spots.count(progress::isDone), "premium" to premium) + progress.current?.facts(progress.book).orEmpty())
    }
    LaunchedEffect(open != null || paying != null) { onShowBottomNav(open == null && paying == null) }
    androidx.compose.runtime.DisposableEffect(Unit) { onDispose { onShowBottomNav(true) } }

    paying?.let { spot ->
        Paywall(
            variant = PaywallVariant.Letters, legacySource = "write",
            onPurchased = { paying = null; open = spot },
            onDismiss = { paying = null; if (subscription.recordStandardPaywallSkip()) navController.navigate("discountPaywall") },
            onGateCancelled = { paying = null }
        )
        return
    }
    open?.let { spot -> WriteLessonScreen(spot, progress) { open = null }; return }
    Box(Modifier.fillMaxSize().background(WriteTheme.paper)) {
        if (progress.ready) WriteNotebook(progress, scroll) { spot ->
            // The first three letters are free; the rest, and the reviews, are premium
            val free = premium || QaMode.enabled || WRITE_OPEN_ALL || (spot is WriteSpot.Letter && progress.book.letter(spot.order).free)
            if (!free) paying = spot
            else if (!progress.isDone(spot) && progress.isDoneForToday && !WRITE_OPEN_ALL) enoughToday = true
            else open = spot
        }
        if (enoughToday) DailyLessonLimitDialog(
            onDismiss = { enoughToday = false },
            avatarRes = getAvatarImages(child?.avatar.orEmpty()),
            maxPerDay = WriteProgress.DAILY_LIMIT,
            message = "Come back tomorrow for a new one.\nPractise the ones you know!"
        )
        WriteParentTip(Modifier.align(Alignment.TopCenter))
        MyGardenNews.items.firstOrNull { com.alifba.alifba.presenation.garden.MyGardenTable.tab(it.id) == com.alifba.alifba.presenation.garden.MyGardenTable.Tab.Write }?.let { item ->
            androidx.activity.compose.BackHandler { MyGardenNews.seen(item.id) }
            GardenRewardCard(item, onPlace = { MyGardenNews.placeNow = true; MyGardenNews.seen(item.id); onGarden() }, onDone = { MyGardenNews.seen(item.id) })
        }
    }
}

/**
 * A notebook with the path of letters, from Alif at the bottom up to Yaa, then the little marks, the joined letters and the long sounds, a chest after each unit. It opens at the letter to
 * learn next. Learned letters are picture stickers to practise, the next one is the blue tile, the rest are dotted.
 * iOS: WriteScreen.swift.
 */
@Composable
fun WriteNotebook(progress: WriteProgress, scroll: ScrollState, onOpen: (WriteSpot) -> Unit) {
    val book = progress.book; val spots = book.spots; val calm = rememberCalm(); val density = LocalDensity.current.density
    // Where the Moon stands: it hops to the next letter a moment after a lesson has closed
    var here by remember { mutableStateOf(lastSeen ?: progress.current) }
    val shakes = remember { mutableStateMapOf<WriteSpot, Int>() }
    val bob by rememberInfiniteTransition(label = "bob").animateFloat(0f, if (calm) 0f else -5f, infiniteRepeatable(tween(1200, easing = FastOutSlowInEasing), RepeatMode.Reverse), label = "bob")
    BoxWithConstraints(Modifier.fillMaxSize().background(WriteTheme.paper)) {
        val k = min(maxWidth.value / 390, 1.45f); val tall = maxHeight.value
        fun target(spot: WriteSpot?): Int {
            val i = spots.indexOf(spot ?: spots.last(book::isMade)).coerceAtLeast(0)
            return ((TOP_ROOM + (spots.size - 1 - i + 0.5f) * ROW) * k * density - tall * 0.54f * density).toInt()
        }
        LaunchedEffect(tall) {
            androidx.compose.runtime.snapshotFlow { scroll.maxValue }.filter { it in 1 until Int.MAX_VALUE }.first()
            // Back from a lesson it stays where it was, so the hop can be seen
            if (scroll.value == 0 || here == progress.current) scroll.scrollTo(target(here))
        }
        LaunchedEffect(progress.current) {
            if (here == progress.current) { lastSeen = here; return@LaunchedEffect }
            // The sticker lands first, then the Moon hops on
            delay(if (here == null) 0 else 600)
            here = progress.current; lastSeen = here
            if (calm) scroll.scrollTo(target(here)) else scroll.animateScrollTo(target(here), tween(600))
        }
        val unit by remember(tall, k) {
            derivedStateOf {
                val down = floor((scroll.value / density + tall * 0.5f - TOP_ROOM * k) / (ROW * k)).toInt()
                book.units[book.unitOf(spots[spots.size - 1 - down.coerceIn(0, spots.size - 1)]) - 1]
            }
        }
        Paper(k, scroll)
        Column(Modifier.fillMaxSize().verticalScroll(scroll), horizontalAlignment = Alignment.CenterHorizontally) {
            Spacer(Modifier.height((TOP_ROOM * k).dp))
            for (i in spots.indices.reversed()) {
                val spot = spots[i]; val done = progress.isDone(spot); val now = spot == progress.current
                Cell(book, i, spots.size, spot, done, now, spot == here, book.isMade(spot), progress.learned, k, bob, shakes[spot] ?: 0) {
                    SoundEffectManager.playClickSound()
                    if (done || now || (WRITE_OPEN_ALL && progress.book.isMade(spot))) onOpen(spot) else shakes[spot] = (shakes[spot] ?: 0) + 1
                }
            }
            Spacer(Modifier.height((BOTTOM_ROOM * k).dp))
        }
        val marks = book.marksOf(unit.id); val joins = book.joinsOf(unit.id); val sounds = book.soundsOf(unit.id).map { it.order } + book.doublesOf(unit.id).map { it.order } + book.firstsOf(unit.id).map { it.order }
        if (sounds.isNotEmpty()) Heading(unit, sounds.count { it in progress.sounds }, sounds.size, "lessons", k) else if (joins.isNotEmpty()) Heading(unit, progress.joins.size, joins.size, "lessons", k) else if (marks.isEmpty()) Heading(unit, progress.learned.size, 28, "letters", k) else Heading(unit, progress.marks.size, marks.size, "marks", k)
    }
}

/** The Moon's place when the notebook was last on screen, so it can hop on from there after a lesson */
private var lastSeen: WriteSpot? = null

@Composable
private fun Paper(k: Float, scroll: ScrollState) = Canvas(Modifier.fillMaxSize()) {
    val gap = 39 * k * density; var y = -(scroll.value % gap) - gap
    while (y < size.height + gap) { drawRect(Color(0xFFF2E5CB), Offset(0f, y + gap - 2.dp.toPx()), Size(size.width, 2.dp.toPx())); y += gap }
    drawRect(Color(0xFFF4BDBD), Offset(40 * k * density, 0f), Size(2.dp.toPx(), size.height))
    val holes = 180 * k * density; var h = -(scroll.value % holes) - holes; val r = 8 * k * density
    while (h < size.height + holes) {
        drawCircle(Color(0xFFEFE2C8), r, Offset(18 * k * density, h + r)); drawCircle(Color(0xFFE2D1B0), r, Offset(18 * k * density, h + r), style = Stroke(1.5.dp.toPx())); h += holes
    }
}

@Composable
private fun Heading(unit: WriteUnit, learned: Int, all: Int, what: String, k: Float) {
    Box(
        // The path slides away under the heading
        Modifier.fillMaxWidth().background(Brush.verticalGradient(0f to WriteTheme.paper, 0.82f to WriteTheme.paper, 1f to WriteTheme.paper.copy(alpha = 0f))).statusBarsPadding().padding(bottom = (14 * k).dp),
        contentAlignment = Alignment.TopCenter
    ) {
        Canvas(Modifier.fillMaxWidth().height((30 * k).dp)) {
            val d = k * density; val n = (size.width / (24 * d)).toInt().coerceAtLeast(1); val gap = size.width / n
            for (i in 0 until n) {
                val x = (i + 0.5f) * gap
                drawCircle(Color(0xFFE2D3B5), 5 * d, Offset(x, size.height - 10 * d))
                drawRoundRect(Color(0xFF9CA0B6), Offset(x - 3.5f * d, 0f), Size(7 * d, size.height - 8 * d), CornerRadius(3.5f * d))
                drawRoundRect(Color(0xFFC9CCDA), Offset(x - 1.5f * d, 0f), Size(2 * d, size.height - 14 * d), CornerRadius(d))
            }
        }
        Row(Modifier.padding(top = (34 * k).dp).width((390 * k).dp).padding(start = (48 * k).dp, end = (18 * k).dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size((218 * k).dp, (50 * k).dp).graphicsLayer { rotationZ = -2f }) {
                Image(painterResource(R.drawable.write_tape), null, Modifier.fillMaxSize(), contentScale = ContentScale.FillBounds)
                AnimatedContent(unit, transitionSpec = { fadeIn(tween(200)) togetherWith fadeOut(tween(120)) }, label = "unit") { u ->
                    Column(Modifier.fillMaxSize().padding(horizontal = (16 * k).dp), verticalArrangement = Arrangement.Center) {
                        Text(u.label, style = writeBold(12.5f * k, Color(0xFF8A6A2E)).copy(letterSpacing = 0.8.sp, lineHeight = (14 * k).sp), maxLines = 1)
                        Text(u.title, style = writeBold(20 * k, Color(0xFF5A3D00)).copy(lineHeight = (22 * k).sp), maxLines = 1)
                    }
                }
            }
            Spacer(Modifier.weight(1f))
            Column(Modifier.graphicsLayer { rotationZ = 3f }.clearAndSetSemantics { contentDescription = "$learned of $all $what learned" }, horizontalAlignment = Alignment.CenterHorizontally) {
                Text(buildAnnotatedString { append("$learned / $all "); withStyle(SpanStyle(fontSize = (15.5f * k).sp)) { append(what) } }, style = hand(22 * k, Color(0xFF5E627D)), maxLines = 1, softWrap = false)
                Box(Modifier.size((84 * k).dp, 3.dp).background(Color(0x809CA0B6), CircleShape))
            }
        }
    }
}

private fun hand(size: Float, colour: Color) = TextStyle(fontFamily = WriteTheme.hand, fontSize = size.sp, lineHeight = (size * 1.1f).sp, color = colour)

/** One row of the path: its half of the trail, the spot, and what stands beside it */
@Composable
private fun Cell(book: WriteBook, i: Int, count: Int, spot: WriteSpot, done: Boolean, now: Boolean, moon: Boolean, made: Boolean, learned: Set<Int>, k: Float, bob: Float, shakes: Int, onTap: () -> Unit) {
    val x = spotX(i); val up = i > 0 && spotX(i - 1) < x
    val letter = (spot as? WriteSpot.Letter)?.let { book.letter(it.order) }
    val mark = (spot as? WriteSpot.Mark)?.let { book.mark(it.order) }
    val join = (spot as? WriteSpot.Join)?.let { book.join(it.order) }
    val sound = (spot as? WriteSpot.Sound)?.let { book.sound(it.order) }
    val double = (spot as? WriteSpot.Double)?.let { book.double(it.order) }
    val first = (spot as? WriteSpot.First)?.let { book.first(it.order) }
    Box(Modifier.zIndex(if (now || moon) 2f else 0f).size((390 * k).dp, (ROW * k).dp)) {
        Canvas(Modifier.fillMaxSize()) {
            val p = Path(); val mid = size.height / 2
            fun at(a: Float, b: Float, t: Float) = Offset((a + (b - a) * t * t * (3 - 2 * t)) * k * density, mid - t * size.height)
            if (i > 0) for (n in 0..10) at(spotX(i - 1), x, 0.5f + n / 20f).let { if (n == 0) p.moveTo(it.x, it.y + size.height) else p.lineTo(it.x, it.y + size.height) }
            if (i < count - 1) for (n in 0..10) at(x, spotX(i + 1), n / 20f).let { if (n == 0) p.moveTo(it.x, it.y) else p.lineTo(it.x, it.y) }
            drawPath(p, Color(0xCCA3A7BC), style = Stroke(3.dp.toPx(), cap = StrokeCap.Round, pathEffect = PathEffect.dashPathEffect(floatArrayOf(10.dp.toPx(), 9.dp.toPx()))))
        }
        Beside(book, i, spot, now || moon, made, learned, k)
        val name = when {
            letter != null -> if (done) "${letter.name}, learned. Tap to practise" else if (now) "Start: learn ${letter.name}" else "${letter.name}, locked"
            mark != null -> if (done) "${mark.name}, learned. Tap to practise" else if (now) "Start: learn ${mark.name}" else if (made) "${mark.name}, locked" else "${mark.name}, coming soon"
            join != null -> if (done) "${join.name}, joined. Tap to practise" else if (now) "Start: ${join.name}" else "${join.name}, locked"
            sound != null -> if (done) "${sound.name}, learned. Tap to practise" else if (now) "Start: ${sound.name}" else "${sound.name}, locked"
            double != null -> if (done) "${double.name}, learned. Tap to practise" else if (now) "Start: ${double.name}" else "${double.name}, locked"
            first != null -> if (done) "${first.name}, learned. Tap to practise" else if (now) "Start: ${first.name}" else "${first.name}, locked"
            else -> "Unit ${(spot as WriteSpot.Review).unit} review" + if (done) ", done" else if (now) "" else if (made) ", locked" else ", coming soon"
        }
        Box(
            Modifier.offset((x - 68).times(k).dp, (ROW / 2 - 68).times(k).dp).size((136 * k).dp).writeWiggle(shakes),
            contentAlignment = Alignment.Center
        ) {
            if (now) Box(Modifier.fillMaxSize().background(LessonTheme.primary.copy(alpha = 0.14f), CircleShape))
            Box(Modifier.semantics(mergeDescendants = true) { contentDescription = name }.writeTap(onClick = onTap), contentAlignment = Alignment.Center) {
                when {
                    mark != null -> if (done) MarkSticker(mark, k, if (i % 2 == 0) 4f else -5f) else if (now) MarkTile(mark, k, bob) else MarkDotted(mark, k)
                    join != null -> if (done) JoinSticker(book, join, k, if (i % 2 == 0) 4f else -5f) else if (now) JoinTile(book, join, k, bob) else JoinDotted(book, join, k)
                    sound != null -> if (done) SignSticker(sound.badge(book, Color(0xFFC5CBDC), LessonTheme.primary), 46f, book.letter(sound.long).letter, k, if (i % 2 == 0) 4f else -5f)
                        else if (now) SignTile(sound.badge(book, Color(0xFFC9D4FF), Color.White), k, bob) else SignDotted(sound.badge(book, Color(0xFFDCCBA8), Color(0xFFB9A57C)), 38f, k)
                    // The doubled letter in its colours, and ×2 on the gold badge
                    double != null -> if (done) SignSticker("×2", k, if (i % 2 == 0) 4f else -5f) { WriteSoundText(book, double.badge, 46 * k) }
                        else if (now) SignTile(AnnotatedString(double.badge.text(book), SpanStyle(Color.White)), k, bob) else SignDotted(AnnotatedString(double.badge.text(book), SpanStyle(Color(0xFFB9A57C))), 36f, k)
                    first != null -> if (done) SignSticker(AnnotatedString(first.sign, SpanStyle(LessonTheme.primary)), first.badgeSize, first.corner, k, if (i % 2 == 0) 4f else -5f)
                        else if (now) SignTile(AnnotatedString(first.sign, SpanStyle(Color.White)), k, bob, first.badgeSize) else SignDotted(AnnotatedString(first.sign, SpanStyle(Color(0xFFB9A57C))), first.badgeSize * 0.8f, k)
                    letter == null -> Chest(done, now, k, bob)
                    done -> Sticker(letter, k, if (i % 2 == 0) 4f else -5f)
                    now -> Tile(letter, k, bob)
                    else -> Dotted(letter, k)
                }
            }
        }
        if (moon) {
            val hop = remember { Animatable(0.4f) }
            LaunchedEffect(Unit) { hop.animateTo(1f, spring(0.55f, 260f)) }
            // Stands on the page beside the tile, pencil towards the letter
            Image(
                painterResource(R.drawable.write_moon_pencil), null,
                Modifier.offset(((x + if (up) 76 else -76) - 36).times(k).dp, (ROW / 2 + 26 - 46).times(k).dp).size((72 * k).dp, (92 * k).dp).graphicsLayer { scaleX = if (up) -hop.value else hop.value; scaleY = hop.value }
            )
        }
        // A chest is wide: with the moon on its right, the bubble goes on its left
        val left = x > 200 || (up && letter == null && mark == null && join == null && sound == null && double == null && first == null)
        if (now) Column(
            Modifier.offset((if (left) x - 184 else x + 72).times(k).dp, (ROW / 2 - 26 + if (left) -22 else if (up) -20 else 0).times(k).dp).width((124 * k).dp)
                .clearAndSetSemantics { },
        ) {
            Column(
                Modifier.drawBehind { drawRoundRect(Color(0xFFEADCC0), Offset(0f, 3.dp.toPx()), size, CornerRadius(16 * k * density)) }.background(Color.White, RoundedCornerShape((16 * k).dp)).padding(horizontal = (13 * k).dp, vertical = (8 * k).dp)
            ) {
                Text("Start", style = writeBold(17 * k, LessonTheme.primaryEdge))
                Text(if (letter != null) "Learn ${letter.name}" else if (mark != null) "Learn ${mark.name}" else join?.name ?: sound?.name ?: double?.name ?: first?.note ?: "Unit review", style = writeBold(14 * k, WriteTheme.soft), maxLines = 1)
            }
        }
    }
}

/** A learned letter: its picture as a sticker, with the letter itself on a gold badge */
@Composable
private fun Sticker(letter: WriteLetter, k: Float, tilt: Float) = Box(Modifier.size((100 * k).dp).graphicsLayer { rotationZ = tilt }) {
    WriteShape(
        letter,
        Modifier.fillMaxSize().drawBehind { drawRoundRect(Color(0xFFE4D6B6), Offset(0f, 4 * k * density), size, CornerRadius(26 * k * density)) }.background(Color.White, RoundedCornerShape((26 * k).dp)).padding((8 * k).dp),
        ink = false
    )
    Box(Modifier.align(Alignment.BottomEnd).offset((10 * k).dp, (10 * k).dp).size((40 * k).dp).background(Color.White, CircleShape).padding((3.5f * k).dp).background(WriteTheme.gold, CircleShape), contentAlignment = Alignment.Center) {
        WriteArabic(letter.letter, 21 * k, Color(0xFF5C3D00))
    }
}

@Composable
private fun Tile(letter: WriteLetter, k: Float, bob: Float) {
    val shape = RoundedCornerShape((32 * k).dp)
    Box(Modifier.graphicsLayer { translationY = bob * density }.size((104 * k).dp, (100 * k).dp).drawBehind { drawRoundRect(LessonTheme.primaryEdge, Offset(0f, 7 * k * density), size, CornerRadius(32 * k * density)) }.background(LessonTheme.primary, shape)) {
        WriteInk(letter, Color.White, Modifier.fillMaxSize(), padding = 17 * k)
        Canvas(Modifier.fillMaxSize()) {
            val fit = WriteFit(letter.box, size, 17 * k * density); val line = letter.lines[0]; val p = fit.point(line.point(0f)); val r = 11 * k * density
            drawCircle(LessonTheme.correct, r, p); drawCircle(Color.White, r, p, style = Stroke(2.5f * k * density))
            rotate(line.angle(0f), p) {
                val a = Path().apply { moveTo(p.x - r * 0.45f, p.y); lineTo(p.x + r * 0.45f, p.y); moveTo(p.x + r * 0.05f, p.y - r * 0.4f); lineTo(p.x + r * 0.45f, p.y); lineTo(p.x + r * 0.05f, p.y + r * 0.4f) }
                drawPath(a, Color.White, style = Stroke(2 * k * density, cap = StrokeCap.Round))
            }
        }
    }
}

@Composable
private fun Dotted(letter: WriteLetter, k: Float) {
    val context = LocalContext.current
    val id = remember(letter) { context.resources.getIdentifier("write_dotted_%02d".format(java.util.Locale.ROOT, letter.order), "drawable", context.packageName) }
    Box {
        Image(painterResource(id), null, Modifier.size((84 * k).dp).drawBehind {
            val c = CornerRadius(26 * k * density)
            drawRoundRect(Color(0xFFF1E5CC), Offset(0f, 4.dp.toPx()), size, c); drawRoundRect(Color(0xFFFFFDF7), cornerRadius = c)
            drawRoundRect(Color(0xFFDCCBA8), cornerRadius = c, style = Stroke(2.5.dp.toPx(), pathEffect = PathEffect.dashPathEffect(floatArrayOf(8.dp.toPx(), 6.dp.toPx()))))
        })
        Lock(k, Modifier.align(Alignment.TopEnd).offset((8 * k).dp, (-8 * k).dp))
    }
}

/** A learned mark, in its own colour, with it on Baa on the gold badge */
@Composable
private fun MarkSticker(mark: WriteMark, k: Float, tilt: Float) = Box(Modifier.size((100 * k).dp).graphicsLayer { rotationZ = tilt }) {
    WriteMarkRing(mark, Modifier.fillMaxSize().drawBehind { drawRoundRect(Color(0xFFE4D6B6), Offset(0f, 4 * k * density), size, CornerRadius(26 * k * density)) }.background(Color.White, RoundedCornerShape((26 * k).dp)).padding((10 * k).dp))
    Box(Modifier.align(Alignment.BottomEnd).offset((10 * k).dp, (10 * k).dp).size((40 * k).dp).background(Color.White, CircleShape).padding((3.5f * k).dp).background(WriteTheme.gold, CircleShape), contentAlignment = Alignment.Center) {
        WriteArabic("ب" + mark.mark, 19 * k, Color(0xFF5C3D00))
    }
}

@Composable
private fun MarkTile(mark: WriteMark, k: Float, bob: Float) = WriteMarkRing(
    mark,
    Modifier.graphicsLayer { translationY = bob * density }.size((104 * k).dp, (100 * k).dp).drawBehind { drawRoundRect(LessonTheme.primaryEdge, Offset(0f, 7 * k * density), size, CornerRadius(32 * k * density)) }
        .background(LessonTheme.primary, RoundedCornerShape((32 * k).dp)).padding((8 * k).dp),
    Color.White, Color(0xFFC9D4FF)
)

@Composable
private fun MarkDotted(mark: WriteMark, k: Float) = Box {
    WriteMarkRing(mark, Modifier.size((84 * k).dp).drawBehind {
        val c = CornerRadius(26 * k * density)
        drawRoundRect(Color(0xFFF1E5CC), Offset(0f, 4.dp.toPx()), size, c); drawRoundRect(Color(0xFFFFFDF7), cornerRadius = c)
        drawRoundRect(Color(0xFFDCCBA8), cornerRadius = c, style = Stroke(2.5.dp.toPx(), pathEffect = PathEffect.dashPathEffect(floatArrayOf(8.dp.toPx(), 6.dp.toPx()))))
    }.padding((7 * k).dp), Color(0xFFB9A57C), Color(0xFFDCCBA8))
    Lock(k, Modifier.align(Alignment.TopEnd).offset((8 * k).dp, (-8 * k).dp))
}

/** A joining lesson done: its letter reaching for the next, with the letter itself on the gold badge */
@Composable
private fun JoinSticker(book: WriteBook, join: WriteJoin, k: Float, tilt: Float) = SignSticker(join.sign.text(book, LessonTheme.primary), 44f, book.letter(join.sign.letter).letter, k, tilt)

@Composable
private fun SignSticker(sign: AnnotatedString, letters: Float, badge: String, k: Float, tilt: Float) = SignSticker(badge, k, tilt) { WriteArabic(sign, letters * k) }

@Composable
private fun SignSticker(badge: String, k: Float, tilt: Float, sign: @Composable () -> Unit) = Box(Modifier.size((100 * k).dp).graphicsLayer { rotationZ = tilt }) {
    Box(Modifier.fillMaxSize().drawBehind { drawRoundRect(Color(0xFFE4D6B6), Offset(0f, 4 * k * density), size, CornerRadius(26 * k * density)) }.background(Color.White, RoundedCornerShape((26 * k).dp)), contentAlignment = Alignment.Center) { sign() }
    Box(Modifier.align(Alignment.BottomEnd).offset((10 * k).dp, (10 * k).dp).size((40 * k).dp).background(Color.White, CircleShape).padding((3.5f * k).dp).background(WriteTheme.gold, CircleShape), contentAlignment = Alignment.Center) {
        WriteArabic(badge, 21 * k, Color(0xFF5C3D00))
    }
}

@Composable
private fun JoinTile(book: WriteBook, join: WriteJoin, k: Float, bob: Float) = SignTile(join.sign.text(book, Color.White, Color(0xFFC9D4FF)), k, bob)

@Composable
private fun SignTile(sign: AnnotatedString, k: Float, bob: Float, letters: Float = 48f) = Box(
    Modifier.graphicsLayer { translationY = bob * density }.size((104 * k).dp, (100 * k).dp).drawBehind { drawRoundRect(LessonTheme.primaryEdge, Offset(0f, 7 * k * density), size, CornerRadius(32 * k * density)) }.background(LessonTheme.primary, RoundedCornerShape((32 * k).dp)),
    contentAlignment = Alignment.Center
) { WriteArabic(sign, letters * k) }

@Composable
private fun JoinDotted(book: WriteBook, join: WriteJoin, k: Float) = SignDotted(join.sign.text(book, Color(0xFFB9A57C), Color(0xFFDCCBA8)), 37f, k)

@Composable
private fun SignDotted(sign: AnnotatedString, letters: Float, k: Float) = Box {
    Box(Modifier.size((84 * k).dp).drawBehind {
        val c = CornerRadius(26 * k * density)
        drawRoundRect(Color(0xFFF1E5CC), Offset(0f, 4.dp.toPx()), size, c); drawRoundRect(Color(0xFFFFFDF7), cornerRadius = c)
        drawRoundRect(Color(0xFFDCCBA8), cornerRadius = c, style = Stroke(2.5.dp.toPx(), pathEffect = PathEffect.dashPathEffect(floatArrayOf(8.dp.toPx(), 6.dp.toPx()))))
    }, contentAlignment = Alignment.Center) { WriteArabic(sign, letters * k) }
    Lock(k, Modifier.align(Alignment.TopEnd).offset((8 * k).dp, (-8 * k).dp))
}

@Composable
private fun Lock(k: Float, modifier: Modifier) = Box(modifier.size((27 * k).dp).background(WriteTheme.paper, CircleShape).padding(2.5.dp).background(Color(0xFFB9A57C), CircleShape), contentAlignment = Alignment.Center) {
    Icon(Icons.Rounded.Lock, null, Modifier.size((14 * k).dp), tint = Color.White)
}

@Composable
private fun Chest(done: Boolean, now: Boolean, k: Float, bob: Float) = Box(Modifier.graphicsLayer { rotationZ = -5f; translationY = if (now) bob * density else 0f }) {
    Image(painterResource(if (done) R.drawable.write_chest_open else R.drawable.write_chest), null, Modifier.size((112 * k).dp, (104 * k).dp), contentScale = ContentScale.Fit)
    if (!done && !now) Lock(k, Modifier.align(Alignment.TopEnd).offset((2 * k).dp, (20 * k).dp))
}

/** The doodles and notes beside the path, on the empty side of a row */
@Composable
private fun Beside(book: WriteBook, i: Int, spot: WriteSpot, near: Boolean, made: Boolean, learned: Set<Int>, k: Float) {
    val x = spotX(i)
    @Composable fun note(text: String, size: Float, cx: Float, cy: Float, tilt: Float) = Box(Modifier.offset((cx - 75).times(k).dp, (cy - 30).times(k).dp).size((150 * k).dp, (60 * k).dp), contentAlignment = Alignment.Center) {
        Text(text, Modifier.graphicsLayer { rotationZ = tilt }, style = hand(size * k, noteInk))
    }
    when {
        spot is WriteSpot.Review -> if (!near) note(if (!made) "unit review:\nsoon" else if (book.firstsOf(spot.unit).isNotEmpty()) "the last chest:\neverything!${if (x > 160) " →" else ""}" else "unit review:\nall ${book.doublesOf(spot.unit).size.let { if (it > 0) "$it doubles" else null } ?: book.soundsOf(spot.unit).size.let { if (it > 0) "$it long sounds" else null } ?: book.joinsOf(spot.unit).size.let { if (it > 0) "$it groups" else null } ?: book.marksOf(spot.unit).size.let { if (it > 0) "$it marks" else "${book.lettersOf(spot.unit).size} letters" }}${if (x > 160) " →" else ""}", 20f, if (x > 160) x - 118 else x + 130, 50f, -6f)
        // The Moon and the Start bubble take this side while the child is here
        spot is WriteSpot.Mark -> if (!near) note(book.mark(spot.order).name + if (made) "" else "\nsoon", 20f, if (x > 160) x - 104 else x + 104, 56f, -4f)
        spot is WriteSpot.Join -> if (!near) note(book.join(spot.order).name, 20f, if (x > 160) x - 104 else x + 108, 56f, -4f)
        spot is WriteSpot.Sound -> if (!near) note(book.sound(spot.order).name, 20f, if (x > 160) x - 104 else x + 104, 56f, -4f)
        spot is WriteSpot.Double -> if (!near) note(book.double(spot.order).name, 20f, if (x > 160) x - 108 else x + 108, 56f, -4f)
        spot is WriteSpot.First -> if (!near) note(book.first(spot.order).note, 20f, if (x > 160) x - 108 else x + 108, 56f, -4f)
        i == 1 && 2 in learned -> note("tap a sticker\nto practise →", 19f, 130f, 60f, -5f)
    }
}
