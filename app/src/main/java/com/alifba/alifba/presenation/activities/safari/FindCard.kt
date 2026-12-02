package com.alifba.alifba.presenation.activities.safari

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.PointerInputScope
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.alifba.alifba.presenation.activities.activityInk
import com.alifba.alifba.presenation.activities.journey.JourneyEffect
import com.alifba.alifba.presenation.activities.journey.JourneySounds
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

// The card that opens for a found animal, a grown plant or a found wonder: the same card in every activity, in
// that activity's colours. A coloured header with the title and where it's from, the sticker popping out of its
// corner, the story a sentence or two at a time with the sentence being read lit up, a speaker to hear it again,
// one big button for what to do next, and an X to close. It grows out of what was tapped and shrinks back when it
// goes. iOS: FindCard.swift.

/**
 * Each activity's colours: the card's header band, the ink on it, the ring round the sticker, and the tint behind a
 * polaroid's picture in its album (stronger than the header, so it stands out from the album's cream pages).
 * iOS: CardTheme.
 */
internal data class CardTheme(val header: Color, val ink: Color, val ring: Color, val photo: Color) {
    companion object {
        val SEA = CardTheme(Color(0xFFCFE8F7), Color(0xFF0C447C), Color(0xFF9CC9E6), Color(0xFFB9DDF3))
        val GARDEN = CardTheme(Color(0xFFDDF0CF), Color(0xFF27500A), Color(0xFFA9D48A), Color(0xFFC6E5B0))
        val ZOO = CardTheme(Color(0xFFF6E3C0), Color(0xFF633806), Color(0xFFE3C48A), Color(0xFFEDCF94))
        val KITCHEN = CardTheme(Color(0xFFFBE7D3), Color(0xFF712B13), Color(0xFFEFB98F), Color(0xFFF5C3A4))
        /** Journeys and the Play games: the story player's cards */
        val JOURNEY = CardTheme(Color(0xFFFFF1C7), Color(0xFF5C3D00), Color(0xFFF2D38A), Color(0xFFF5DDA0))
        /** Colouring: the pink of its hub section */
        val COLOURING = CardTheme(Color(0xFFFBE0E6), Color(0xFF7A2338), Color(0xFFF2A7B6), Color(0xFFF6C2CD))
        /** Gates of Jannah: cream and gold, like its doors */
        val GATES = CardTheme(Color(0xFFFBF1DA), Color(0xFF6B4A00), Color(0xFFE8C77A), Color(0xFFF3DFA8))
        /** Signs in nature, in the Wonder section: a soft sky blue */
        val SKY = CardTheme(Color(0xFFD9ECFA), Color(0xFF1E4F7A), Color(0xFF9CC9EC), Color(0xFFBFDDF4))
        /** Amazing Quran, in the Wonder section: the green and gold of the Mushaf in its treasure room */
        val TREASURE = CardTheme(Color(0xFFE3F1E8), Color(0xFF1E5C46), Color(0xFF9ED0B4), Color(0xFFC2E3CF))
        /** Muslim discoverers, in the Wonder section: the warm wood and brass of its workshop */
        val WORKSHOP = CardTheme(Color(0xFFFBE3C4), Color(0xFF6A3A12), Color(0xFFE8B57C), Color(0xFFF2CDA0))
        /** The night sky, in the Wonder section: a soft night blue */
        val NIGHT = CardTheme(Color(0xFFDCE3F5), Color(0xFF1E2A55), Color(0xFF9FB0E0), Color(0xFFC3CEEE))
        /** My amazing body, in the Wonder section: a soft, warm pink */
        val BODY = CardTheme(Color(0xFFFDE2E4), Color(0xFF7A2E3B), Color(0xFFF4A9B8), Color(0xFFF9C9D2))
    }
}

/** A small tag in the header: where it's from in the Quran or the hadith, and so on */
internal data class CardTag(val text: String, val icon: ImageVector)

/** What the card shows, in order; the story is split into pages of a sentence or two */
internal sealed interface CardBlock {
    /** Sentences read by one clip */
    data class Read(val lines: List<String>, val clip: String) : CardBlock
    /** A tip in a gold box, read by its clip */
    data class Tip(val title: String, val text: String, val clip: String) : CardBlock
    /** A dua: the Arabic, how to say it and what it means; tapping it plays [clips] */
    data class Say(val arabic: String, val transliteration: String, val meaning: String, val clips: List<String>) : CardBlock
    /**
     * Something to try at home: a small [header], its title, numbered steps, and a safety note in a yellow box when
     * there is one; read by [clips] (the title, the steps, the safety note)
     */
    data class Steps(val title: String, val steps: List<String>, val safety: String, val clips: List<String>, val header: String = "Try at home") : CardBlock
}

/** The card's one big button */
internal data class CardAction(val text: String, val icon: ImageVector, val onClick: () -> Unit)

/** Two sentences share a page when together they are at most this long */
private const val PAGE_CHARS = 150
/** The pause the voice takes between sentences, counted as this many letters */
private const val PAUSE_CHARS = 10
private val STICKER = 96.dp
/** Room in the header for the sticker that pops out of its corner */
private val STICKER_ROOM = 120.dp
private val readingHighlight = Color(0xFFFFEDB8)

/** One page: some lines of one block */
private data class CardPage(val block: Int, val lines: IntRange)

private fun pagesOf(blocks: List<CardBlock>): List<CardPage> = buildList {
    blocks.forEachIndexed { b, block ->
        if (block is CardBlock.Read) {
            var i = 0
            while (i < block.lines.size) {
                val two = i + 1 < block.lines.size && block.lines[i].length + block.lines[i + 1].length <= PAGE_CHARS
                add(CardPage(b, i..(if (two) i + 1 else i)))
                i += if (two) 2 else 1
            }
        } else add(CardPage(b, 0..0))
    }
}

/**
 * Where each line of a clip's text ends, as a share of the clip (0 to 1). The voice reads at a steady pace, so each
 * line's share is its length, with a little pause after each.
 */
internal fun lineEnds(lines: List<String>): List<Float> {
    val total = lines.sumOf { it.length + PAUSE_CHARS }.toFloat().coerceAtLeast(1f)
    var at = 0f
    return lines.map { at += (it.length + PAUSE_CHARS) / total; at }
}

private fun clipsOf(block: CardBlock): List<String> = when (block) {
    is CardBlock.Read -> listOf(block.clip)
    is CardBlock.Tip -> listOf(block.clip)
    is CardBlock.Say -> block.clips
    is CardBlock.Steps -> block.clips
}.filter { it.isNotBlank() }

/**
 * The card. [from] is where the thing was tapped (screen pixels, in the same space as this full-screen card), for it
 * to grow out of; null grows it from the middle. [progress] says what the narration is playing and how far through
 * it is, to light up the sentence being read and turn the pages with it; [play] plays clips. [action] is the one big
 * button. Both it and the X play the card away first, then call back.
 */
@Composable
internal fun FindCard(
    theme: CardTheme,
    title: String,
    tags: List<CardTag>,
    blocks: List<CardBlock>,
    alifbaFont: FontFamily,
    from: Offset?,
    progress: () -> Pair<String, Float>?,
    play: (List<String>) -> Unit,
    action: CardAction?,
    onClose: () -> Unit,
    sticker: @Composable (Modifier) -> Unit
) {
    val scope = rememberCoroutineScope()
    val shown = remember { Animatable(0f) }
    var leaving by remember { mutableStateOf(false) }
    val pages = remember(blocks) { pagesOf(blocks) }
    var page by remember(blocks) { mutableIntStateOf(0) }
    /** The block and line being read now */
    var reading by remember(blocks) { mutableStateOf<Pair<Int, Int>?>(null) }
    val currentProgress by rememberUpdatedState(progress)

    LaunchedEffect(Unit) { shown.animateTo(1f, spring(dampingRatio = 0.72f, stiffness = 380f)) }
    // Follow the voice: light up the line it is reading, and turn to that line's page
    LaunchedEffect(blocks) {
        while (true) {
            val now = currentProgress()
            val hit: Pair<Int, Int>? = now?.let { (path, at) ->
                blocks.withIndex().firstNotNullOfOrNull { (b, block) ->
                    when {
                        block is CardBlock.Read && block.clip == path -> b to lineEnds(block.lines).indexOfFirst { at <= it }.coerceAtLeast(0)
                        path in clipsOf(block) -> b to 0
                        else -> null
                    }
                }
            }
            if (hit != reading) {
                reading = hit
                hit?.let { (b, l) -> pages.indexOfFirst { it.block == b && l in it.lines }.takeIf { it >= 0 }?.let { page = it } }
            }
            delay(120)
        }
    }

    fun leave(then: () -> Unit) {
        if (leaving) return
        leaving = true
        scope.launch {
            shown.animateTo(0f, tween(200))
            then()
        }
    }

    BoxWithConstraints(
        Modifier
            .fillMaxSize()
            .background(Color(0xFF1F2A44).copy(alpha = 0.6f * shown.value.coerceIn(0f, 1f)))
            .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null, onClick = {})
    ) {
        val centre = Offset(constraints.maxWidth / 2f, constraints.maxHeight / 2f)
        val shift = (from ?: centre) - centre
        // Room left for the header, the button row, the padding and the system bars, so a tall page (Try at home)
        // scrolls instead of squeezing the button off the card
        val pageMax = (maxHeight - 260.dp).coerceAtLeast(80.dp)
        Box(
            Modifier
                .align(Alignment.Center)
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(start = 16.dp, end = 16.dp, top = 30.dp, bottom = 12.dp)
                .widthIn(max = 600.dp)
                .graphicsLayer {
                    val k = shown.value
                    scaleX = 0.35f + 0.65f * k
                    scaleY = 0.35f + 0.65f * k
                    alpha = k.coerceIn(0f, 1f)
                    translationX = shift.x * (1f - k)
                    translationY = shift.y * (1f - k)
                }
        ) {
            Column(Modifier.shadow(12.dp, RoundedCornerShape(24.dp)).clip(RoundedCornerShape(24.dp)).background(Color.White)) {
                // The header: the title and its tags, and the X
                Row(
                    Modifier.fillMaxWidth().heightIn(min = 66.dp).background(theme.header).padding(start = STICKER_ROOM, end = 10.dp, top = 10.dp, bottom = 10.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Column(Modifier.weight(1f)) {
                        Text(title, fontFamily = alifbaFont, fontWeight = FontWeight.Bold, fontSize = 19.sp, lineHeight = 23.sp, color = theme.ink, maxLines = 2)
                        if (tags.isNotEmpty()) Row(Modifier.padding(top = 5.dp).horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            tags.forEach { tag ->
                                Row(Modifier.background(Color.White, CircleShape).padding(horizontal = 9.dp, vertical = 3.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Icon(tag.icon, contentDescription = null, tint = theme.ink, modifier = Modifier.size(14.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text(tag.text, fontFamily = alifbaFont, fontWeight = FontWeight.Bold, fontSize = 12.sp, color = theme.ink, maxLines = 1)
                                }
                            }
                        }
                    }
                    Spacer(Modifier.width(8.dp))
                    Box(
                        Modifier.size(36.dp).clip(CircleShape).background(activityInk)
                            .clickable(onClickLabel = SafariCopy.CLOSE) { JourneySounds.play(JourneyEffect.Click); leave(onClose) },
                        contentAlignment = Alignment.Center
                    ) { Icon(Icons.Rounded.Close, contentDescription = SafariCopy.CLOSE, tint = Color.White, modifier = Modifier.size(20.dp)) }
                }
                // The page, with a speaker beside it to hear it again
                Row(Modifier.padding(start = 14.dp, end = 18.dp, top = 12.dp), verticalAlignment = Alignment.Top) {
                    Box(
                        Modifier.size(44.dp).clip(CircleShape).background(theme.header)
                            .clickable(onClickLabel = SafariCopy.LISTEN) {
                                JourneySounds.play(JourneyEffect.Click)
                                val b = pages.getOrNull(page)?.block ?: 0
                                play(blocks.drop(b).flatMap { clipsOf(it) })
                            },
                        contentAlignment = Alignment.Center
                    ) { Icon(Icons.AutoMirrored.Rounded.VolumeUp, contentDescription = SafariCopy.LISTEN, tint = theme.ink, modifier = Modifier.size(24.dp)) }
                    Spacer(Modifier.width(12.dp))
                    Box(
                        Modifier.weight(1f).heightIn(max = pageMax).verticalScroll(rememberScrollState())
                            .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) { if (page + 1 < pages.size) page += 1 }
                    ) {
                        AnimatedContent(
                            targetState = page.coerceIn(0, (pages.size - 1).coerceAtLeast(0)),
                            transitionSpec = {
                                val dir = if (targetState > initialState) 1 else -1
                                (slideInHorizontally(tween(260)) { it / 3 * dir } + fadeIn(tween(260))) togetherWith (slideOutHorizontally(tween(200)) { -it / 3 * dir } + fadeOut(tween(160)))
                            },
                            label = "cardPage"
                        ) { p ->
                            pages.getOrNull(p)?.let { pg -> CardPageView(blocks[pg.block], pg.lines, reading?.takeIf { it.first == pg.block }?.second, theme, alifbaFont, play) }
                        }
                    }
                }
                // The dots for the pages, and the one big button
                Row(Modifier.fillMaxWidth().padding(start = 14.dp, end = 14.dp, top = 12.dp, bottom = 14.dp), verticalAlignment = Alignment.CenterVertically) {
                    if (pages.size > 1) Row(verticalAlignment = Alignment.CenterVertically) {
                        pages.indices.forEach { i ->
                            Box(
                                Modifier.clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) { page = i }.padding(5.dp)
                                    .size(if (i == page) 10.dp else 8.dp).background(if (i == page) theme.ink else theme.ring, CircleShape)
                            )
                        }
                    }
                    Spacer(Modifier.weight(1f))
                    action?.let { a ->
                        Row(
                            Modifier.heightIn(min = 48.dp).shadow(3.dp, CircleShape).clip(CircleShape).background(safariGold)
                                .clickable { JourneySounds.play(JourneyEffect.Click); leave(a.onClick) }
                                .padding(horizontal = 22.dp, vertical = 11.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(a.icon, contentDescription = null, tint = cardButtonInk, modifier = Modifier.size(22.dp))
                            Spacer(Modifier.width(8.dp))
                            Text(a.text, fontFamily = alifbaFont, fontWeight = FontWeight.Bold, fontSize = 17.sp, color = cardButtonInk, maxLines = 1)
                        }
                    }
                }
            }
            // The sticker, popping out of the top corner, a little tilted
            sticker(
                Modifier.offset(x = 12.dp, y = (-26).dp).rotate(-6f).size(STICKER).shadow(6.dp, RoundedCornerShape(22.dp))
                    .background(Color.White, RoundedCornerShape(22.dp)).border(3.dp, theme.ring, RoundedCornerShape(22.dp)).padding(6.dp)
            )
        }
    }
}

/** Reports where every touch lands, without taking it from anything; for a card to grow out of what was tapped */
internal suspend fun PointerInputScope.trackTouches(onTouch: (Offset) -> Unit) {
    awaitPointerEventScope {
        while (true) {
            val event = awaitPointerEvent(PointerEventPass.Initial)
            event.changes.firstOrNull { it.pressed && !it.previousPressed }?.let { onTouch(it.position) }
        }
    }
}

/** The dark brown on the gold button */
internal val cardButtonInk = Color(0xFF4A2E00)

@Composable
private fun CardPageView(block: CardBlock, lines: IntRange, reading: Int?, theme: CardTheme, alifbaFont: FontFamily, play: (List<String>) -> Unit) {
    when (block) {
        is CardBlock.Read -> Text(
            buildAnnotatedString {
                lines.forEach { i ->
                    if (i != lines.first) append(" ")
                    if (i == reading) withStyle(SpanStyle(background = readingHighlight)) { append(block.lines.getOrElse(i) { "" }) } else append(block.lines.getOrElse(i) { "" })
                }
            },
            fontFamily = alifbaFont, fontSize = 17.sp, lineHeight = 25.sp, color = activityInk
        )
        is CardBlock.Tip -> Column(
            Modifier.fillMaxWidth().background(Color(0xFFFFF3C4), RoundedCornerShape(16.dp)).border(2.dp, safariGold, RoundedCornerShape(16.dp)).padding(horizontal = 14.dp, vertical = 10.dp)
        ) {
            Text(block.title, fontFamily = alifbaFont, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Color(0xFFA8761E))
            Text(
                block.text, fontFamily = alifbaFont, fontSize = 16.sp, lineHeight = 23.sp, color = activityInk,
                modifier = Modifier.background(if (reading != null) readingHighlight else Color.Transparent, RoundedCornerShape(4.dp))
            )
        }
        is CardBlock.Say -> Column(
            Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(Color(0xFFFFF6DC)).border(2.dp, Color(0xFFF2D38A), RoundedCornerShape(16.dp))
                .clickable { JourneySounds.play(JourneyEffect.Click); play(block.clips.filter { it.isNotBlank() }) }
                .padding(horizontal = 14.dp, vertical = 10.dp)
        ) {
            Text(block.arabic, fontSize = 24.sp, lineHeight = 38.sp, color = activityInk, textAlign = TextAlign.Center,
                style = TextStyle(textDirection = TextDirection.Rtl), modifier = Modifier.fillMaxWidth())
            Text(block.transliteration, fontFamily = alifbaFont, fontStyle = FontStyle.Italic, fontSize = 15.sp, color = safariGreen, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth().padding(top = 4.dp))
            Text(block.meaning, fontFamily = alifbaFont, fontSize = 15.sp, color = activityInk, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth().padding(top = 2.dp))
        }
        // Its own page: the small header, the title, the steps numbered, then the safety note (if any) in yellow
        is CardBlock.Steps -> Column(Modifier.fillMaxWidth()) {
            Text(block.header.uppercase(), fontFamily = alifbaFont, fontWeight = FontWeight.Bold, fontSize = 12.sp, letterSpacing = 1.sp, color = theme.ink.copy(alpha = 0.6f))
            Text(block.title, fontFamily = alifbaFont, fontWeight = FontWeight.Bold, fontSize = 17.sp, lineHeight = 22.sp, color = activityInk, modifier = Modifier.padding(top = 2.dp))
            block.steps.forEachIndexed { i, step ->
                Row(Modifier.padding(top = 5.dp)) {
                    Text("${i + 1}.", fontFamily = alifbaFont, fontWeight = FontWeight.Bold, fontSize = 16.sp, lineHeight = 22.sp, color = theme.ink, modifier = Modifier.width(24.dp))
                    Text(step, fontFamily = alifbaFont, fontSize = 16.sp, lineHeight = 22.sp, color = activityInk)
                }
            }
            if (block.safety.isNotBlank()) Row(
                Modifier.padding(top = 10.dp).fillMaxWidth().background(Color(0xFFFFF4C2), RoundedCornerShape(14.dp)).border(2.dp, Color(0xFFF2C94C), RoundedCornerShape(14.dp))
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Rounded.WarningAmber, contentDescription = null, tint = Color(0xFF7A5A00), modifier = Modifier.size(20.dp))
                Spacer(Modifier.width(8.dp))
                Text(block.safety, fontFamily = alifbaFont, fontSize = 15.sp, lineHeight = 20.sp, color = Color(0xFF7A5A00))
            }
        }
    }
}
