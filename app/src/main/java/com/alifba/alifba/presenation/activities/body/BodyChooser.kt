package com.alifba.alifba.presenation.activities.body

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.alifba.alifba.presenation.activities.activityInk
import com.alifba.alifba.presenation.activities.journey.JourneyEffect
import com.alifba.alifba.presenation.activities.journey.JourneySounds
import com.alifba.alifba.presenation.activities.safari.SafariCopy
import com.alifba.alifba.presenation.activities.safari.cardButtonInk
import com.alifba.alifba.presenation.activities.safari.safariGold

// "Choose your explorer": over the room, under a soft white veil. First the boy and the girl, big, side by side;
// tapping one picks it (a gold border) and they shrink into a column on the left (still there to switch), with a
// large picture of the picked one in the middle, a round swatch for each skin tone under it (recolouring it as they're
// tapped), and a gold "Let's go!" on the right that keeps the choice. With an explorer already chosen it opens on the
// first step with that one picked, and its X closes without keeping anything; before one is chosen, the X leaves the
// activity. iOS: BodyChooser.swift.

/** The explorer [kind] in skin [tone], filling [modifier]: the skin areas tinted with the tone, the clothes and face over them */
@Composable
internal fun ExplorerArt(body: Body, kind: String, tone: String, modifier: Modifier) {
    val colour = parseTone(tone) ?: Color.White
    Box(modifier) {
        AsyncImage(
            body.art("char_${kind}_skin"), contentDescription = null, contentScale = ContentScale.Fit,
            colorFilter = ColorFilter.tint(colour, BlendMode.Modulate), modifier = Modifier.fillMaxSize()
        )
        AsyncImage(body.art("char_$kind"), contentDescription = null, contentScale = ContentScale.Fit, modifier = Modifier.fillMaxSize())
    }
}

@Composable
internal fun BodyChooser(
    body: Body,
    current: BodyCharacter?,
    alifbaFont: FontFamily,
    isTablet: Boolean,
    say: (String?) -> Unit,
    litWord: (String?) -> Int?,
    /** Whether the skin tones are showing (the second step); kept by the screen, so its back button can step back */
    skinStep: Boolean,
    onSkinStep: (Boolean) -> Unit,
    onSave: (BodyCharacter) -> Unit,
    /** The X (and back): closes it when there's already an explorer; before one is chosen, leaves the activity */
    onClose: () -> Unit
) {
    val setup = body.character
    /** The explorer picked (gold border) */
    var kind by remember { mutableStateOf(current?.kind) }
    var tone by remember { mutableStateOf(current?.skinTone ?: setup.defaultTone) }
    // The kind clip on opening; the skin clip only on entering the skin step (not when switching explorer there)
    LaunchedEffect(skinStep) { say(if (skinStep) setup.clip("skin") else setup.clip("kind")) }
    BackHandler { onClose() }

    BoxWithConstraints(
        Modifier.fillMaxSize().background(Color.White.copy(alpha = 0.85f))
            .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) {}
    ) {
        val H = maxHeight
        Column(
            Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.safeDrawing).padding(start = 72.dp, end = 72.dp, top = 14.dp, bottom = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // The title: which explorer, then which skin colour
            val (line, clip) = if (skinStep) setup.skinLine to setup.clip("skin") else setup.kindLine to setup.clip("kind")
            Text(
                bodyLitLines(listOf(line.ifBlank { BodyCopy.CHOOSE }), litWord(clip)), fontFamily = alifbaFont, fontWeight = FontWeight.Bold,
                fontSize = if (isTablet) 24.sp else 19.sp, lineHeight = if (isTablet) 30.sp else 24.sp, color = activityInk, textAlign = TextAlign.Center,
                modifier = Modifier.clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) { say(clip) }
            )
            Spacer(Modifier.height(10.dp))
            if (!skinStep) {
                // The two (or one) explorers, big, in the middle tone
                val cardH = (H * 0.62f).coerceAtMost(420.dp)
                Row(Modifier.weight(1f), horizontalArrangement = Arrangement.spacedBy(28.dp), verticalAlignment = Alignment.CenterVertically) {
                    setup.choose.forEach { k -> KindCard(body, k, kind == k, cardH) { kind = k; onSkinStep(true) } }
                }
            } else {
                val k = kind ?: setup.choose.first()
                Row(Modifier.weight(1f).fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    // Left: the explorers, small, still there to switch
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        setup.choose.forEach { c -> KindCard(body, c, k == c, (H * 0.3f).coerceAtMost(200.dp)) { kind = c } }
                    }
                    // Middle: the picked explorer, large, recolouring as the tones are tapped, the swatches under it
                    Column(Modifier.weight(1f).fillMaxHeight(), horizontalAlignment = Alignment.CenterHorizontally) {
                        Box(Modifier.weight(1f).heightIn(min = 60.dp), contentAlignment = Alignment.Center) {
                            ExplorerArt(body, k, tone, Modifier.fillMaxHeight().aspectRatio(0.5f))
                        }
                        Spacer(Modifier.height(10.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                            setup.skinTones.forEach { t ->
                                val on = t == tone
                                Box(
                                    Modifier.size(52.dp).shadow(3.dp, CircleShape).clip(CircleShape).background(parseTone(t) ?: Color.White)
                                        .border(if (on) 4.dp else 3.dp, if (on) safariGold else Color.White, CircleShape)
                                        .clickable(onClickLabel = t) { JourneySounds.play(JourneyEffect.Click); tone = t }
                                )
                            }
                        }
                    }
                    // Right: keep it
                    Text(
                        BodyCopy.LETS_GO, fontFamily = alifbaFont, fontWeight = FontWeight.Bold, fontSize = 18.sp, color = cardButtonInk,
                        modifier = Modifier.shadow(4.dp, CircleShape).clip(CircleShape).background(safariGold)
                            .clickable { JourneySounds.play(JourneyEffect.Click); onSave(BodyCharacter(k, tone)) }
                            .padding(horizontal = 30.dp, vertical = 11.dp)
                    )
                }
            }
        }
        Box(
            Modifier.align(Alignment.TopEnd).windowInsetsPadding(WindowInsets.safeDrawing).padding(end = 16.dp, top = 10.dp)
                .size(36.dp).shadow(3.dp, CircleShape).clip(CircleShape).background(activityInk)
                .clickable(onClickLabel = SafariCopy.CLOSE) { JourneySounds.play(JourneyEffect.Click); onClose() },
            contentAlignment = Alignment.Center
        ) { Icon(Icons.Rounded.Close, contentDescription = SafariCopy.CLOSE, tint = Color.White, modifier = Modifier.size(20.dp)) }
    }
}

/** A rounded card with explorer [kind] in the middle tone, [h] tall; a gold border when [picked] */
@Composable
private fun KindCard(body: Body, kind: String, picked: Boolean, h: Dp, onPick: () -> Unit) {
    Box(
        Modifier.size(h * 0.7f, h).shadow(6.dp, RoundedCornerShape(22.dp)).clip(RoundedCornerShape(22.dp)).background(Color.White)
            .border(if (picked) 5.dp else 2.dp, if (picked) safariGold else Color(0xFFE6D9DC), RoundedCornerShape(22.dp))
            .clickable(onClickLabel = kind.replaceFirstChar { it.uppercase() }) { JourneySounds.play(JourneyEffect.Click); onPick() }
            .padding(10.dp)
    ) { ExplorerArt(body, kind, body.character.defaultTone, Modifier.fillMaxSize()) }
}
