package com.alifba.alifba.presenation.activities

import androidx.compose.foundation.Image
import com.alifba.alifba.ui_components.widgets.LessonTheme
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.layout
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.runtime.withFrameMillis
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material.icons.rounded.Timeline
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.Place
import androidx.compose.material.icons.rounded.Pets
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Gesture
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Eco
import androidx.compose.material.icons.rounded.DoorFront
import androidx.compose.material.icons.rounded.Brush
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.Canvas
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.LinearEasing
import kotlinx.coroutines.launch
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.draw.scale
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.remember
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.getValue
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarBorder
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.decode.SvgDecoder
import coil.request.ImageRequest
import com.alifba.alifba.presenation.activities.matchlines.MATCH_LINES_TYPE
import com.alifba.alifba.presenation.activities.memory.MEMORY_TYPE
import com.alifba.alifba.presenation.activities.ordertimeline.ORDER_TIMELINE_TYPE
import com.alifba.alifba.ui_components.widgets.buttons.SoundEffectManager

internal val activitySky = Color(0xFFCDE8F7)
internal val activityInk = Color(0xFF1F2A44)
private val activityGold = Color(0xFFE8B33A)
private val activityNewBadge = Color(0xFFE5484D)
private val activityArtPlaceholder = Color(0xFFD6ECF8)

/** The key of the room left under the last section, so its tab can bring it to the top like the others */
private const val LIST_END = "hub-list-end"

/**
 * The whole Activities (Play) tab, laid out for landscape on a plain sky-blue background. A bar pinned along the top
 * holds a tab for each section, then "My colouring" and the close button. Under it the sections scroll vertically, each
 * a pill header over its cards (a sideways-scrolling row, or a grid). Tapping a tab scrolls to its section, and the
 * tab of the section at the top lights up as the child scrolls. While [isLoading] it shows a spinner.
 * Tapping a card reports it through [onItemClick]; the caller decides what opens.
 */
@Composable
fun ActivitySectionsScreen(
    sections: List<HubSection>,
    isLoading: Boolean,
    alifbaFont: FontFamily,
    isTablet: Boolean,
    onItemClick: (HubSection, HubItem) -> Unit,
    onClose: () -> Unit,
    /** Opens "My colouring"; null hides the button */
    onColouringAlbum: (() -> Unit)? = null,
    /** Best stars (1 to 3) of each memory game by its card's id; a game never finished has none */
    memoryStars: Map<String, Int> = emptyMap(),
    /** Draw-the-line and put-in-order games finished, by their card's id: a small gold tick on the card */
    completedGames: Set<String> = emptySet(),
    /** A child with premium sees no "FREE" marks */
    isPremium: Boolean = false
) {
    val sidePadding = if (isTablet) 40.dp else 24.dp
    val cardGap = 16.dp
    val listTop = if (isTablet) 10.dp else 6.dp
    val listBottom = if (isTablet) 32.dp else 20.dp
    val sectionGap = if (isTablet) 28.dp else 18.dp
    val density = LocalDensity.current
    val scope = rememberCoroutineScope()
    val listState = rememberLazyListState()
    val tabsState = rememberLazyListState()

    /** The section whose tab is lit: the one at the top of the list */
    var current by remember { mutableStateOf<String?>(null) }
    /** When a tab was last tapped; while its scroll runs, the list doesn't move the lit tab */
    var tappedAt by remember { mutableLongStateOf(0L) }
    /** The last section's height, so the room under it lets it reach the top */
    var lastHeight by remember { mutableIntStateOf(0) }
    val shown = current ?: sections.firstOrNull()?.id

    // The lit tab follows the list: the last section whose top has reached the top of the list
    val litLine = with(density) { (if (isTablet) 70.dp else 50.dp).roundToPx() }
    LaunchedEffect(sections) {
        snapshotFlow { listState.layoutInfo.visibleItemsInfo.map { it.key to it.offset } }.collect { items ->
            sections.lastOrNull()?.let { last ->
                listState.layoutInfo.visibleItemsInfo.firstOrNull { it.key == last.id }?.let { lastHeight = it.size }
            }
            if (System.currentTimeMillis() - tappedAt < 600) return@collect
            val reached = items.lastOrNull { (key, offset) -> key != LIST_END && offset <= litLine }?.first as? String
            val id = reached ?: sections.firstOrNull()?.id
            if (id != current) current = id
        }
    }
    // The lit tab stays in view when the tabs don't all fit
    LaunchedEffect(shown) {
        val i = sections.indexOfFirst { it.id == shown }
        if (i < 0) return@LaunchedEffect
        val seen = tabsState.layoutInfo.visibleItemsInfo
        val whole = seen.any { it.index == i && it.offset >= 0 && it.offset + it.size <= tabsState.layoutInfo.viewportEndOffset }
        if (!whole) tabsState.animateScrollToItem((i - 1).coerceAtLeast(0))
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(activitySky)
    ) {
        HubSky(Modifier.fillMaxSize())
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                // Keeps the tabs and cards clear of the status bar, nav bar and camera cutout
                .windowInsetsPadding(WindowInsets.safeDrawing)
        ) {
            // A medium card is a quarter of the row, so four fit across a landscape screen
            val baseCardWidth = (maxWidth - sidePadding * 2 - cardGap * 3) / 4

            Column(Modifier.fillMaxSize()) {
                // Pinned, so the tabs, "My colouring" and the close button are reachable from any section
                // "My colouring" and close sit 28dp from the screen's right edge when that side's inset is only the camera
                // cutout (the bar is above the camera). A navigation bar there is kept clear. iOS: topBar.
                val barEndPull = with(LocalDensity.current) {
                    val safeEnd = WindowInsets.safeDrawing.getRight(this, androidx.compose.ui.unit.LayoutDirection.Ltr).toDp()
                    val barsEnd = WindowInsets.systemBars.getRight(this, androidx.compose.ui.unit.LayoutDirection.Ltr).toDp()
                    if (safeEnd > barsEnd) (safeEnd + sidePadding - (barsEnd + 28.dp)).coerceAtLeast(0.dp) else 0.dp
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .reachEnd(barEndPull)
                        .padding(start = sidePadding - 4.dp, end = sidePadding, top = if (isTablet) 18.dp else 10.dp, bottom = if (isTablet) 8.dp else 4.dp)
                ) {
                    // The tabs reach the screen's left edge (the first tab still starts in line with the cards) and
                    // fade out just before "My colouring", so a tab is never sliced off by a hard edge. iOS: topBar.
                    val tabsReach = sidePadding - 4.dp + with(LocalDensity.current) { WindowInsets.safeDrawing.getLeft(this, androidx.compose.ui.unit.LayoutDirection.Ltr).toDp() }
                    val tabsFade = if (isTablet) 24.dp else 18.dp
                    LazyRow(
                        state = tabsState,
                        modifier = Modifier
                            .weight(1f)
                            .reachStart(tabsReach)
                            .fadeEnd(tabsFade),
                        contentPadding = PaddingValues(start = tabsReach + 4.dp, end = tabsFade, top = 6.dp, bottom = 6.dp),
                        horizontalArrangement = Arrangement.spacedBy(if (isTablet) 12.dp else 8.dp)
                    ) {
                        items(sections, key = { it.id }) { section ->
                            SectionTab(section, on = section.id == shown, alifbaFont = alifbaFont, isTablet = isTablet) {
                                SoundEffectManager.playClickSound()
                                tappedAt = System.currentTimeMillis()
                                current = section.id
                                val index = sections.indexOf(section)
                                scope.launch { listState.animateScrollToItem(index) }
                            }
                        }
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    if (onColouringAlbum != null) {
                        ColouringAlbumButton(isTablet = isTablet, alifbaFont = alifbaFont, onClick = onColouringAlbum)
                        Spacer(modifier = Modifier.width(10.dp))
                    }
                    CloseButton(isTablet = isTablet, onClose = onClose)
                }

                Box(Modifier.weight(1f).fillMaxWidth()) {
                    if (isLoading) {
                        CircularProgressIndicator(
                            color = activityInk,
                            modifier = Modifier.align(Alignment.Center)
                        )
                    } else {
                        LazyColumn(
                            state = listState,
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(top = listTop, bottom = listBottom),
                            verticalArrangement = Arrangement.spacedBy(sectionGap)
                        ) {
                            items(sections, key = { it.id }) { section ->
                                val cardWidth = (baseCardWidth * section.style.cardSize.widthScale).coerceIn(150.dp, 380.dp)
                                Column {
                                    SectionHeader(
                                        section = section,
                                        alifbaFont = alifbaFont,
                                        isTablet = isTablet,
                                        modifier = Modifier.padding(horizontal = sidePadding)
                                    )
                                    Spacer(modifier = Modifier.height(if (isTablet) 12.dp else 6.dp))
                                    SectionCards(
                                        section = section,
                                        cardWidth = cardWidth,
                                        cardGap = cardGap,
                                        sidePadding = sidePadding,
                                        alifbaFont = alifbaFont,
                                        isTablet = isTablet,
                                        memoryStars = memoryStars,
                                        completedGames = completedGames,
                                        isPremium = isPremium,
                                        onItemClick = { item -> onItemClick(section, item) }
                                    )
                                }
                            }
                            // Room under the last section, so its tab can bring it to the top like the others
                            item(key = LIST_END) {
                                val viewport = listState.layoutInfo.viewportSize.height
                                val room = with(density) { (viewport - lastHeight).toDp() } - sectionGap - listBottom - listTop
                                Spacer(Modifier.height(room.coerceAtLeast(0.dp)))
                            }
                        }
                    }
                }
            }
        }
    }
}

/** A section's tab: its icon and short name on a white pill; the lit one fills with the section's colour */
@Composable
private fun SectionTab(section: HubSection, on: Boolean, alifbaFont: FontFamily, isTablet: Boolean, onClick: () -> Unit) {
    val fill by animateColorAsState(if (on) section.style.accentColor else Color.White, label = "tab")
    val ink by animateColorAsState(if (on) Color.White else activityInk, label = "tabInk")
    val grow by animateFloatAsState(if (on) 1.04f else 1f, label = "tabGrow")
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .scale(grow)
            .height(if (isTablet) 56.dp else 44.dp)
            .shadow(elevation = 3.dp, shape = CircleShape)
            .clip(CircleShape)
            .background(fill)
            .clickable(onClickLabel = section.title, onClick = onClick)
            .semantics { selected = on }
            .padding(start = if (isTablet) 6.dp else 5.dp, end = if (isTablet) 18.dp else 14.dp)
    ) {
        Image(
            painter = painterResource(id = section.icon),
            contentDescription = null,
            modifier = Modifier
                .background(if (on) Color.White else Color.Transparent, CircleShape)
                .padding(if (isTablet) 5.dp else 4.dp)
                .size(if (isTablet) 32.dp else 26.dp)
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = section.tabTitle,
            fontFamily = alifbaFont,
            fontWeight = FontWeight.Bold,
            fontSize = if (isTablet) 19.sp else 15.sp,
            color = ink,
            maxLines = 1
        )
    }
}

// A section's cards: one sideways-scrolling row, or a grid that wraps onto more rows
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SectionCards(
    section: HubSection,
    cardWidth: Dp,
    cardGap: Dp,
    sidePadding: Dp,
    alifbaFont: FontFamily,
    isTablet: Boolean,
    memoryStars: Map<String, Int>,
    completedGames: Set<String>,
    isPremium: Boolean,
    onItemClick: (HubItem) -> Unit
) {
    when (section.style.layout) {
        HubLayout.Row -> LazyRow(
            contentPadding = PaddingValues(horizontal = sidePadding, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(cardGap)
        ) {
            items(section.items, key = { it.id }) { item ->
                ActivityCard(item, section, alifbaFont, isTablet, cardWidth, memoryStars[item.id] ?: 0, (item.type == MATCH_LINES_TYPE || item.type == ORDER_TIMELINE_TYPE) && item.id in completedGames, showFree = !item.premium && item.type != COLOURING_TYPE && !isPremium) { onItemClick(item) }
            }
        }

        HubLayout.Grid -> FlowRow(
            modifier = Modifier.padding(horizontal = sidePadding, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(cardGap),
            verticalArrangement = Arrangement.spacedBy(cardGap)
        ) {
            section.items.forEach { item ->
                ActivityCard(item, section, alifbaFont, isTablet, cardWidth, memoryStars[item.id] ?: 0, (item.type == MATCH_LINES_TYPE || item.type == ORDER_TIMELINE_TYPE) && item.id in completedGames, showFree = !item.premium && item.type != COLOURING_TYPE && !isPremium) { onItemClick(item) }
            }
        }
    }
}

// Pill with the section's icon and name, in the section's header colour
@Composable
private fun SectionHeader(
    section: HubSection,
    alifbaFont: FontFamily,
    isTablet: Boolean,
    modifier: Modifier = Modifier
) {
    Box(modifier = modifier) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .shadow(elevation = 4.dp, shape = CircleShape)
                .background(section.style.headerColor, CircleShape)
                .padding(
                    start = if (isTablet) 14.dp else 10.dp,
                    end = if (isTablet) 22.dp else 16.dp,
                    top = if (isTablet) 11.dp else 8.dp,
                    bottom = if (isTablet) 11.dp else 8.dp
                )
        ) {
            // Full-colour illustrated icon, so it's drawn as an image and not tinted
            Image(
                painter = painterResource(id = section.icon),
                contentDescription = null,
                modifier = Modifier.size(if (isTablet) 44.dp else 34.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = section.title,
                fontFamily = alifbaFont,
                fontWeight = FontWeight.Bold,
                fontSize = if (isTablet) 26.sp else 20.sp,
                color = activityInk
            )
        }
    }
}

/** "My colouring": the albums icon and its name on a white pill, opening the colouring album */
@Composable
private fun ColouringAlbumButton(isTablet: Boolean, alifbaFont: FontFamily, onClick: () -> Unit) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .height(if (isTablet) 56.dp else 44.dp)
            .shadow(elevation = 4.dp, shape = CircleShape)
            .clip(CircleShape)
            .background(Color.White)
            .clickable {
                SoundEffectManager.playClickSound()
                onClick()
            }
            .padding(start = if (isTablet) 8.dp else 6.dp, end = if (isTablet) 18.dp else 14.dp)
    ) {
        Image(
            painter = painterResource(id = com.alifba.alifba.R.drawable.activity_icon_albums),
            contentDescription = null,
            modifier = Modifier.size(if (isTablet) 42.dp else 34.dp)
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = com.alifba.alifba.presenation.activities.colouring.ColouringAlbumCopy.TITLE,
            fontFamily = alifbaFont,
            fontWeight = FontWeight.Bold,
            fontSize = if (isTablet) 20.sp else 16.sp,
            color = activityInk
        )
    }
}

@Composable
internal fun CloseButton(
    isTablet: Boolean,
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
    /** false: no click (the memory games play only their own four sounds) */
    clickSound: Boolean = true
) {
    Box(
        modifier = modifier
            .size(if (isTablet) 56.dp else 44.dp)
            .shadow(elevation = 4.dp, shape = CircleShape)
            .clip(CircleShape)
            .background(activityInk)
            .clickable {
                if (clickSound) SoundEffectManager.playClickSound()
                onClose()
            },
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = Icons.Rounded.Close,
            contentDescription = "Close",
            tint = Color.White,
            modifier = Modifier.size(if (isTablet) 28.dp else 22.dp)
        )
    }
}

// The card's illustration, always 3:2: bundled, downloaded, or a plain placeholder
@Composable
private fun CardArtImage(art: CardArt) {
    val modifier = Modifier
        .fillMaxWidth()
        .aspectRatio(1.5f)
        .background(activityArtPlaceholder)
    when (art) {
        is CardArt.Bundled -> Image(
            painter = painterResource(id = art.res),
            contentDescription = null,
            contentScale = ContentScale.FillWidth,
            modifier = modifier
        )

        is CardArt.Remote -> AsyncImage(
            // The app's image loader has no SVG support by default, so the decoder is named here.
            // It's only used for SVG files; PNG and WebP go through the usual decoders.
            model = ImageRequest.Builder(LocalContext.current)
                .data(art.url)
                .decoderFactory(SvgDecoder.Factory())
                .build(),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = modifier
        )

        CardArt.Missing -> Box(modifier = modifier)
    }
}

@Composable
private fun ActivityCard(
    item: HubItem,
    section: HubSection,
    alifbaFont: FontFamily,
    isTablet: Boolean,
    width: Dp,
    /** A memory game's best stars, 1 to 3; 0 when never finished (or not a memory game) */
    bestStars: Int,
    /** A draw-the-line game once finished: a small gold tick on the card */
    completed: Boolean,
    /** A free card, for a child without premium. A colouring book is part free (its first page), so it has none. */
    showFree: Boolean = false,
    onClick: () -> Unit
) {
    // The card's own colour, or a pale version of the section's; a deeper shade of it for the edge under the card
    val tint = item.tint ?: lerp(section.style.accentColor, Color.White, 0.74f)
    val edge = tint.edgeShade
    val shape = RoundedCornerShape(if (isTablet) 22.dp else 18.dp)
    val depth = if (isTablet) 7.dp else 5.dp
    val inset = if (isTablet) 8.dp else 6.dp
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    // Pressing sinks the card onto its edge, like a toy block
    val sink by animateDpAsState(if (pressed) depth - 1.dp else 0.dp, spring(dampingRatio = 0.6f, stiffness = Spring.StiffnessHigh), label = "sink")

    Box(Modifier.width(width).padding(bottom = depth)) {
        Box(
            Modifier
                .matchParentSize()
                .offset(y = depth)
                .shadow(4.dp, shape)
                .background(edge, shape)
        )
        Column(
            Modifier
                .offset(y = sink)
                .clip(shape)
                .background(tint)
                .clickable(interactionSource = interaction, indication = null) {
                    SoundEffectManager.playClickSound()
                    onClick()
                }
        ) {
            // The picture, framed inside the card
            Box(Modifier.padding(start = inset, end = inset, top = inset).clip(RoundedCornerShape(if (isTablet) 16.dp else 13.dp))) {
                CardArtImage(item.art)
                if (item.isNew) NewBadge(alifbaFont, isTablet, Modifier.align(Alignment.TopStart).padding(if (isTablet) 9.dp else 7.dp))
                // A finished draw-the-line or put-in-order game: a small round gold tick, bottom right of the picture
                if (completed) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(if (isTablet) 9.dp else 7.dp)
                            .size(if (isTablet) 30.dp else 24.dp)
                            .shadow(elevation = 2.dp, shape = CircleShape)
                            .background(activityGold, CircleShape)
                            .border(2.dp, Color.White, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Check,
                            contentDescription = "Finished",
                            tint = Color.White,
                            modifier = Modifier.size(if (isTablet) 18.dp else 15.dp)
                        )
                    }
                }
                // Free cards say so to a child without premium; premium cards carry no mark
                if (showFree) ActivityFreeBadge(isTablet, Modifier.align(Alignment.TopEnd).padding(if (isTablet) 9.dp else 7.dp))
            }

            Column(
                modifier = Modifier.fillMaxWidth().padding(
                    start = if (isTablet) 14.dp else 10.dp,
                    end = if (isTablet) 14.dp else 10.dp,
                    top = if (isTablet) 10.dp else 7.dp,
                    bottom = if (isTablet) 14.dp else 10.dp
                )
            ) {
                Text(
                    text = item.title,
                    fontFamily = alifbaFont,
                    fontWeight = FontWeight.Bold,
                    fontSize = if (isTablet) 22.sp else 16.sp,
                    lineHeight = if (isTablet) 26.sp else 19.sp,
                    color = activityInk,
                    minLines = section.titleLines,
                    maxLines = section.titleLines,
                    overflow = TextOverflow.Ellipsis
                )
                // The line under the title only on tablets; on a phone the picture and title say enough
                if (isTablet) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = item.subtitle,
                        fontFamily = alifbaFont,
                        fontSize = 15.sp,
                        lineHeight = 20.sp,
                        color = activityInk.copy(alpha = 0.6f),
                        minLines = 2,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Spacer(modifier = Modifier.height(if (isTablet) 8.dp else 5.dp))
                // The count on a little pill, with an icon for what's inside
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .background(Color.White.copy(alpha = 0.7f), CircleShape)
                        .padding(horizontal = if (isTablet) 10.dp else 8.dp, vertical = if (isTablet) 4.dp else 3.dp)
                ) {
                    Icon(
                        imageVector = hubCountIcon(item),
                        contentDescription = null,
                        tint = section.style.accentColor,
                        modifier = Modifier.size(if (isTablet) 16.dp else 13.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = item.countLabel,
                        fontFamily = alifbaFont,
                        fontWeight = FontWeight.Bold,
                        fontSize = if (isTablet) 15.sp else 12.sp,
                        color = activityInk
                    )
                    // A memory game once finished: its best stars, small gold ones earned and faint outlines not
                    if (item.type == MEMORY_TYPE && bestStars in 1..3) {
                        Spacer(modifier = Modifier.width(4.dp))
                        for (i in 1..3) {
                            Icon(
                                imageVector = if (i <= bestStars) Icons.Rounded.Star else Icons.Rounded.StarBorder,
                                contentDescription = null,
                                tint = if (i <= bestStars) activityGold else activityGold.copy(alpha = 0.4f),
                                modifier = Modifier.size(if (isTablet) 15.dp else 12.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

/** The icon on a card's count pill, for what's inside */
private fun hubCountIcon(item: HubItem): ImageVector = when (item.type) {
    "" -> Icons.Rounded.Place
    "collection" -> Icons.Rounded.Groups
    "gates" -> Icons.Rounded.DoorFront
    "kitchen" -> Icons.Rounded.Restaurant
    "safari" -> Icons.Rounded.Pets
    "garden" -> Icons.Rounded.Eco
    "voyage" -> Icons.Rounded.WaterDrop
    "playground" -> Icons.Rounded.WbSunny
    "treasure-room" -> Icons.Rounded.AutoAwesome
    "workshop" -> Icons.Rounded.Lightbulb
    "sky" -> Icons.Rounded.Star
    "body" -> Icons.Rounded.Favorite
    "colouring" -> Icons.Rounded.Brush
    MEMORY_TYPE -> Icons.Rounded.GridView
    MATCH_LINES_TYPE -> Icons.Rounded.Gesture
    ORDER_TIMELINE_TYPE -> Icons.Rounded.Timeline
    else -> Icons.Rounded.Star
}

/** "FREE" on something a child without premium can open, the same green pill as the audio stories list */
@Composable
internal fun ActivityFreeBadge(isTablet: Boolean = false, modifier: Modifier = Modifier) {
    Text(
        text = "FREE",
        style = LessonTheme.answer().copy(fontSize = if (isTablet) 14.sp else 12.sp, color = Color.White, letterSpacing = 0.5.sp),
        modifier = modifier
            .background(LessonTheme.correct, CircleShape)
            .padding(horizontal = if (isTablet) 12.dp else 10.dp, vertical = 4.dp)
            .semantics { contentDescription = "Free" }
    )
}

/** "NEW", tilted a little, with a shine sweeping across it every few seconds */
@Composable
private fun NewBadge(alifbaFont: FontFamily, isTablet: Boolean, modifier: Modifier) {
    val t by rememberInfiniteTransition(label = "new").animateFloat(
        0f, 3f, infiniteRepeatable(tween(3000, easing = LinearEasing)), label = "shine"
    )
    // A 3-second cycle: the shine crosses in the first 0.8 s, then rests
    val p = (t / 0.8f).coerceAtMost(1f)
    Text(
        text = "NEW",
        fontFamily = alifbaFont,
        fontWeight = FontWeight.Bold,
        fontSize = if (isTablet) 13.sp else 11.sp,
        color = Color.White,
        modifier = modifier
            .rotate(-8f)
            .clip(CircleShape)
            .background(activityNewBadge)
            .drawWithContent {
                drawContent()
                if (!reduceMotion()) {
                    val w = size.width * 0.35f
                    val x = -size.width * 0.5f + p * size.width * 1.6f
                    rotate(20f, pivot = Offset(x + w / 2, size.height / 2)) {
                        drawRect(Color.White.copy(alpha = 0.55f), topLeft = Offset(x, -size.height), size = Size(w, size.height * 3))
                    }
                }
            }
            .padding(horizontal = if (isTablet) 10.dp else 8.dp, vertical = 3.dp)
    )
}

/** Whether the device has animations turned off */
private fun reduceMotion(): Boolean = android.animation.ValueAnimator.areAnimatorsEnabled().not()

/** Each cloud: its height on the screen (0 to 1), its size, its speed in dp a second and where it starts */
private val hubClouds = listOf(
    floatArrayOf(0.16f, 1.0f, 9f, 0.1f), floatArrayOf(0.42f, 1.3f, 6f, 0.55f),
    floatArrayOf(0.68f, 0.8f, 7.5f, 0.85f), floatArrayOf(0.3f, 0.7f, 11f, 0.35f)
)

/**
 * The hub's background: a sky, deeper at the top, with a few clouds drifting slowly across, and low green hills
 * along the bottom that the cards scroll over
 */
@Composable
private fun HubSky(modifier: Modifier) {
    var seconds by remember { mutableFloatStateOf(0f) }
    LaunchedEffect(Unit) {
        if (reduceMotion()) return@LaunchedEffect
        val start = withFrameMillis { it }
        while (true) withFrameMillis { seconds = (it - start) / 1000f }
    }
    Canvas(modifier) {
        val w = size.width
        val h = size.height
        drawRect(Brush.verticalGradient(listOf(Color(0xFFA6D3F2), Color(0xFFC4E3F7), Color(0xFFD6EDFA))))
        for (c in hubClouds) {
            val cw = 120.dp.toPx() * c[1]
            val span = w + cw * 2
            val x = (c[3] * span + seconds * c[2].dp.toPx()) % span - cw
            drawCloud(x, h * c[0], cw)
        }
        // Two low hills along the bottom
        drawOval(Color(0xFFA8D69A), topLeft = Offset(-w * 0.12f, h * 0.86f), size = Size(w * 0.62f, h * 0.34f))
        drawOval(Color(0xFF93CB86), topLeft = Offset(w * 0.36f, h * 0.88f), size = Size(w * 0.8f, h * 0.32f))
    }
}

/** A flat cloud: a rounded base with three puffs on top */
private fun DrawScope.drawCloud(x: Float, y: Float, w: Float) {
    val white = Color.White.copy(alpha = 0.85f)
    val base = w * 0.3f
    drawRoundRect(white, topLeft = Offset(x, y), size = Size(w, base), cornerRadius = CornerRadius(base / 2))
    drawOval(white, topLeft = Offset(x + w * 0.14f, y - base * 0.55f), size = Size(base * 1.2f, base * 1.2f))
    drawOval(white, topLeft = Offset(x + w * 0.38f, y - base * 0.95f), size = Size(base * 1.6f, base * 1.6f))
    drawOval(white, topLeft = Offset(x + w * 0.64f, y - base * 0.4f), size = Size(base, base))
}

/** Widens a view out past its start edge by [reach], keeping the room it takes in its row the same */
private fun Modifier.reachStart(reach: Dp) = layout { measurable, constraints ->
    val r = reach.roundToPx()
    val placeable = measurable.measure(constraints.copy(minWidth = constraints.minWidth + r, maxWidth = if (constraints.hasBoundedWidth) constraints.maxWidth + r else constraints.maxWidth))
    layout((placeable.width - r).coerceAtLeast(0), placeable.height) { placeable.place(-r, 0) }
}

/** Widens a view out past its end edge by [reach], keeping the room it takes the same */
private fun Modifier.reachEnd(reach: Dp) = layout { measurable, constraints ->
    val r = reach.roundToPx()
    val placeable = measurable.measure(constraints.copy(minWidth = constraints.minWidth + r, maxWidth = if (constraints.hasBoundedWidth) constraints.maxWidth + r else constraints.maxWidth))
    layout((placeable.width - r).coerceAtLeast(0), placeable.height) { placeable.place(0, 0) }
}

/** Fades a view's content out over its last [fade] at the end */
private fun Modifier.fadeEnd(fade: Dp) = graphicsLayer(compositingStrategy = CompositingStrategy.Offscreen)
    .drawWithContent {
        drawContent()
        val f = fade.toPx().coerceAtMost(size.width)
        drawRect(
            Brush.horizontalGradient(0f to Color.Black, (size.width - f) / size.width to Color.Black, 1f to Color.Transparent),
            blendMode = BlendMode.DstIn
        )
    }

