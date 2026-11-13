package com.alifba.alifba.presenation.activities

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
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
import com.alifba.alifba.ui_components.widgets.buttons.SoundEffectManager

private val activitySky = Color(0xFFCDE8F7)
private val activityInk = Color(0xFF1F2A44)
private val activitySubtitle = Color(0xFF7A8499)
private val activityGold = Color(0xFFE8B33A)
private val activityNewBadge = Color(0xFFE5484D)
private val activityArtPlaceholder = Color(0xFFD6ECF8)

/**
 * The whole Activities (Play) tab, laid out for landscape on a plain sky-blue background. It
 * scrolls vertically through [sections], each a pill header over its cards (a sideways-scrolling
 * row, or a grid). The close button stays pinned top-right. While [isLoading] it shows a spinner.
 * Tapping a card reports it through [onItemClick]; the caller decides what opens.
 */
@Composable
fun ActivitySectionsScreen(
    sections: List<HubSection>,
    isLoading: Boolean,
    alifbaFont: FontFamily,
    isTablet: Boolean,
    onItemClick: (HubSection, HubItem) -> Unit,
    onClose: () -> Unit
) {
    val sidePadding = if (isTablet) 40.dp else 24.dp
    val cardGap = 16.dp
    val topPadding = if (isTablet) 28.dp else 18.dp

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(activitySky)
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                // Keeps the headers and cards clear of the status bar, nav bar and camera cutout
                .windowInsetsPadding(WindowInsets.safeDrawing)
        ) {
            // A medium card is a quarter of the row, so four fit across a landscape screen
            val baseCardWidth = (maxWidth - sidePadding * 2 - cardGap * 3) / 4

            if (isLoading) {
                CircularProgressIndicator(
                    color = activityInk,
                    modifier = Modifier.align(Alignment.Center)
                )
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(top = topPadding, bottom = if (isTablet) 32.dp else 20.dp),
                    verticalArrangement = Arrangement.spacedBy(if (isTablet) 28.dp else 18.dp)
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
                            Spacer(modifier = Modifier.height(if (isTablet) 14.dp else 8.dp))
                            SectionCards(
                                section = section,
                                cardWidth = cardWidth,
                                cardGap = cardGap,
                                sidePadding = sidePadding,
                                alifbaFont = alifbaFont,
                                isTablet = isTablet,
                                onItemClick = { item -> onItemClick(section, item) }
                            )
                        }
                    }
                }
            }

            // Pinned, so it's reachable from any section (and while loading). Level with the first header.
            CloseButton(
                isTablet = isTablet,
                onClose = onClose,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(top = topPadding, end = sidePadding)
            )
        }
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
    onItemClick: (HubItem) -> Unit
) {
    when (section.style.layout) {
        HubLayout.Row -> LazyRow(
            contentPadding = PaddingValues(horizontal = sidePadding, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(cardGap)
        ) {
            items(section.items, key = { it.id }) { item ->
                ActivityCard(item, section.titleLines, alifbaFont, isTablet, cardWidth) { onItemClick(item) }
            }
        }

        HubLayout.Grid -> FlowRow(
            modifier = Modifier.padding(horizontal = sidePadding, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(cardGap),
            verticalArrangement = Arrangement.spacedBy(cardGap)
        ) {
            section.items.forEach { item ->
                ActivityCard(item, section.titleLines, alifbaFont, isTablet, cardWidth) { onItemClick(item) }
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

@Composable
private fun CloseButton(isTablet: Boolean, onClose: () -> Unit, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .size(if (isTablet) 56.dp else 44.dp)
            .shadow(elevation = 4.dp, shape = CircleShape)
            .clip(CircleShape)
            .background(activityInk)
            .clickable {
                SoundEffectManager.playClickSound()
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
    titleLines: Int,
    alifbaFont: FontFamily,
    isTablet: Boolean,
    width: Dp,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .width(width)
            .clip(RoundedCornerShape(16.dp))
            .clickable {
                SoundEffectManager.playClickSound()
                onClick()
            },
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Box {
            CardArtImage(item.art)
            if (item.isNew) {
                Text(
                    text = "NEW",
                    fontFamily = alifbaFont,
                    fontWeight = FontWeight.Bold,
                    fontSize = if (isTablet) 13.sp else 11.sp,
                    color = Color.White,
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(10.dp)
                        .clip(CircleShape)
                        .background(activityNewBadge)
                        .padding(horizontal = 10.dp, vertical = 3.dp)
                )
            }
            // Premium item: small round white lock badge
            if (item.premium) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(10.dp)
                        .size(if (isTablet) 32.dp else 26.dp)
                        .shadow(elevation = 2.dp, shape = CircleShape)
                        .background(Color.White, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Lock,
                        contentDescription = "Premium",
                        tint = activityInk,
                        modifier = Modifier.size(if (isTablet) 18.dp else 15.dp)
                    )
                }
            }
        }

        Column(
            modifier = Modifier.padding(
                start = if (isTablet) 16.dp else 12.dp,
                end = if (isTablet) 16.dp else 12.dp,
                top = if (isTablet) 14.dp else 8.dp,
                bottom = if (isTablet) 16.dp else 10.dp
            )
        ) {
            Text(
                text = item.title,
                fontFamily = alifbaFont,
                fontWeight = FontWeight.Bold,
                fontSize = if (isTablet) 22.sp else 16.sp,
                lineHeight = if (isTablet) 26.sp else 19.sp,
                color = activityInk,
                minLines = titleLines,
                maxLines = titleLines,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(if (isTablet) 4.dp else 2.dp))
            // Always two lines tall so every card in the section ends up the same height
            Text(
                text = item.subtitle,
                fontFamily = alifbaFont,
                fontSize = if (isTablet) 16.sp else 12.sp,
                lineHeight = if (isTablet) 21.sp else 16.sp,
                color = activitySubtitle,
                minLines = 2,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(if (isTablet) 10.dp else 6.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Rounded.Star,
                    contentDescription = null,
                    tint = activityGold,
                    modifier = Modifier.size(if (isTablet) 20.dp else 16.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = item.countLabel,
                    fontFamily = alifbaFont,
                    fontWeight = FontWeight.Bold,
                    fontSize = if (isTablet) 16.sp else 13.sp,
                    color = activityInk
                )
            }
        }
    }
}
