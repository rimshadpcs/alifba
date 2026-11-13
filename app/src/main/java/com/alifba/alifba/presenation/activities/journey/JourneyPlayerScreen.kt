package com.alifba.alifba.presenation.activities.journey

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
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
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Close
import androidx.compose.animation.core.tween
import androidx.compose.foundation.border
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.alifba.alifba.R
import com.alifba.alifba.ui_components.widgets.buttons.SoundEffectManager

internal val journeyInk = Color(0xFF1F2A44)
internal val journeySubtle = Color(0xFF7A8499)
internal val journeyBlue = Color(0xFF4A7FE0)
internal val journeyGold = Color(0xFFE8B33A)
internal val journeyChip = Color(0xFFFFF1C7)
internal val journeyDisabled = Color(0xFFB9C0CC)

/**
 * Layout numbers for the stop screen, in dp. iOS uses the same names and values (JourneyLayout
 * in JourneyPlayerScreen.swift), in points.
 */
internal object JourneyLayout {
    /** Gap between the safe area and the screen's contents, left and right */
    val SIDE = 16.dp
    val TOP = 8.dp
    val BOTTOM = 12.dp
    /** Gap between the dialog and the arrow */
    val GAP = 12.dp
    val PROGRESS_HEIGHT = 14.dp
    val CLOSE = 44.dp
    /** Room kept clear at the top-right for the close and start-again buttons */
    val TOP_BUTTONS = SIDE + CLOSE * 2 + GAP * 2
    /** The arrow: a primary action for small hands */
    val NEXT = 56.dp
    val COMPACT_HEIGHT = 360.dp
    val DIALOG_MAX_WIDTH = 560.dp
    /** The dialog never grows past this share of the screen's height; longer text scrolls */
    const val DIALOG_MAX_HEIGHT = 0.38f
    val DIALOG_CORNER = 20.dp
}

/**
 * The journey player: one stop screen, reused for every stop and step. Landscape, opened from the
 * hub. All behaviour lives in [JourneyEngine]; this only draws its state and passes taps to it.
 */
@Composable
fun JourneyPlayerScreen(
    activityId: String,
    alifbaFont: FontFamily,
    onClose: () -> Unit,
    /** Debug builds only: open straight at this stop (and step) */
    startStop: String? = null,
    startStep: String? = null,
    viewModel: JourneyPlayerViewModel = viewModel()
) {
    val screen by viewModel.screen.collectAsState()
    LaunchedEffect(activityId) { viewModel.open(activityId, startStop, startStep) }
    DisposableEffect(Unit) { onDispose { viewModel.close() } }
    BackHandler { onClose() }
    var askRestart by remember { mutableStateOf(false) }

    Box(modifier = Modifier.fillMaxSize().background(sceneSky)) {
        when (val s = screen) {
            JourneyScreenState.Loading ->
                CircularProgressIndicator(color = journeyInk, modifier = Modifier.align(Alignment.Center))

            JourneyScreenState.Unavailable ->
                Text(
                    text = JourneyCopy.UNAVAILABLE,
                    fontFamily = alifbaFont, fontWeight = FontWeight.Bold, fontSize = 20.sp, color = journeyInk,
                    modifier = Modifier.align(Alignment.Center)
                )

            is JourneyScreenState.Playing -> StopScreen(s, alifbaFont, viewModel)
        }

        // Close stays top-right in every state, same place as on the hub
        Box(modifier = Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.safeDrawing)) {
            RoundButton(
                modifier = Modifier.align(Alignment.TopEnd).padding(top = JourneyLayout.TOP, end = JourneyLayout.SIDE),
                color = journeyInk,
                size = JourneyLayout.CLOSE,
                onClick = onClose
            ) { Icon(Icons.Rounded.Close, contentDescription = "Close", tint = Color.White, modifier = Modifier.size(22.dp)) }
            // Start again sits beside it while a journey is playing. It asks first.
            if (screen is JourneyScreenState.Playing) {
                RoundButton(
                    modifier = Modifier.align(Alignment.TopEnd)
                        .padding(top = JourneyLayout.TOP, end = JourneyLayout.SIDE + JourneyLayout.CLOSE + JourneyLayout.GAP),
                    color = Color.White,
                    size = JourneyLayout.CLOSE,
                    onClick = { askRestart = true }
                ) { Icon(Icons.Rounded.Replay, contentDescription = JourneyCopy.RESTART, tint = journeyInk, modifier = Modifier.size(24.dp)) }
            }
        }

        (screen as? JourneyScreenState.Playing)?.let { s ->
            if (s.player.showCompletion) {
                CompletionCard(alifbaFont, onPlayAgain = viewModel::restart, onClose = onClose)
            } else if (askRestart) {
                ChoiceCard(
                    title = JourneyCopy.RESTART_TITLE, body = JourneyCopy.RESTART_BODY,
                    primary = JourneyCopy.RESTART_CANCEL, onPrimary = { askRestart = false },
                    secondary = JourneyCopy.RESTART, onSecondary = { askRestart = false; viewModel.restart() },
                    alifbaFont = alifbaFont
                )
            }
        }
    }
}

@Composable
private fun StopScreen(s: JourneyScreenState.Playing, alifbaFont: FontFamily, viewModel: JourneyPlayerViewModel) {
    val stop = s.stop
    val step = s.step

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val compact = maxHeight < JourneyLayout.COMPACT_HEIGHT
        val dialogMaxHeight = maxHeight * JourneyLayout.DIALOG_MAX_HEIGHT
        // Step views cover the whole screen, so they are told where the safe area starts on the left
        val insets = WindowInsets.safeDrawing.asPaddingValues()
        val leftInset = insets.calculateLeftPadding(LayoutDirection.Ltr)
        // While throwing, the title is hidden and the dialog is one line, so the pillars get more room
        val throwing = step is JourneyStep.Throw && !s.isStepDone

        // Scene, full screen: the drawn placeholder, covered by the real image once it is in Storage
        ScenePlaceholder(stop)
        AsyncImage(
            model = viewModel.storageUrl(s.journey, s.scene),
            contentDescription = null,
            contentScale = ContentScale.FillWidth,
            modifier = Modifier.fillMaxSize()
        )

        // Steps that place themselves by scene anchors cover the whole screen, under the bar,
        // dialog and buttons. Keyed by step, so each one starts fresh.
        key(step?.id) {
            when (step) {
                is JourneyStep.Explore -> ExploreStep(step, s.player.seen, s.player.selected, viewModel::onHotspot)
                is JourneyStep.TraceLoop -> TraceLoopStep(
                    center = stop.place(step.around),
                    start = stop.place(step.start),
                    count = s.player.count,
                    repeat = step.repeat,
                    alifbaFont = alifbaFont,
                    onLap = viewModel::onLap
                )
                is JourneyStep.TraceLine -> TraceLineStep(
                    from = stop.place(step.from),
                    to = stop.place(step.to),
                    fromLabel = stop.placeLabel(step.from),
                    toLabel = stop.placeLabel(step.to),
                    count = s.player.count,
                    repeat = step.repeat,
                    alifbaFont = alifbaFont,
                    onWalk = viewModel::onLap
                )
                is JourneyStep.Throw -> ThrowStep(
                    step, s.player.placed, insets.calculateTopPadding(), insets.calculateBottomPadding(), alifbaFont, viewModel::onThrow
                )
                is JourneyStep.Drag -> DragStep(step, s.player.placed, leftInset, alifbaFont, viewModel::onDrop)
                is JourneyStep.Dress -> DressStep(step, s.player.placed, leftInset, alifbaFont, viewModel::onDress)
                else -> Unit
            }
        }

        Column(modifier = Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.safeDrawing)) {
            // Top: progress bar, then the stop's title. Both stop short of the close button.
            JourneyProgressBar(
                journey = s.journey,
                progress = s.player.progress,
                fraction = s.fraction,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = JourneyLayout.SIDE, end = JourneyLayout.TOP_BUTTONS, top = JourneyLayout.TOP)
            )
            if (step != null && step !is JourneyStep.Throw) {
                StopPill(
                    stop = stop,
                    position = "${s.player.stopIndex + 1} of ${s.journey.stops.size}",
                    alifbaFont = alifbaFont,
                    modifier = Modifier.padding(
                        start = JourneyLayout.SIDE, top = JourneyLayout.TOP,
                        end = JourneyLayout.TOP_BUTTONS
                    )
                )
            }

            // Middle: steps that are a panel rather than part of the scene sit here, so they can
            // never run under the title or the dialog. Otherwise it is empty and touches pass through.
            Box(
                modifier = Modifier.weight(1f).fillMaxWidth().padding(horizontal = JourneyLayout.SIDE, vertical = 6.dp),
                contentAlignment = Alignment.Center
            ) {
                key(step?.id) {
                    when (step) {
                        is JourneyStep.Say -> SayStep(step, s.player.count, compact, alifbaFont, viewModel::onPhrase)
                        is JourneyStep.Sort -> SortStep(step, s.player.placed, alifbaFont, viewModel::onSort)
                        is JourneyStep.Stamp -> StampStep(s.player.count >= 1, compact, alifbaFont, viewModel::onStampPressed)
                        else -> Unit
                    }
                }
            }

            // Bottom: dialog and arrow side by side in one row, so the dialog can't cover the arrow
            // whatever its text.
            Row(
                modifier = Modifier.fillMaxWidth().padding(start = JourneyLayout.SIDE, end = JourneyLayout.SIDE, bottom = JourneyLayout.BOTTOM),
                verticalAlignment = Alignment.Bottom
            ) {
                // The same width as the arrow, so the dialog stays centred on the screen
                Spacer(Modifier.width(JourneyLayout.NEXT + JourneyLayout.GAP))
                Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.BottomCenter) {
                    DialogCard(s.dialog, dialogMaxHeight, oneLine = throwing, alifbaFont, viewModel::onDialogTap)
                }
                Spacer(Modifier.width(JourneyLayout.GAP))
                RoundButton(
                    color = if (s.canGoNext) journeyBlue else journeyDisabled,
                    enabled = s.canGoNext,
                    size = JourneyLayout.NEXT,
                    onClick = viewModel::onNext
                ) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = "Next", tint = Color.White, modifier = Modifier.size(28.dp))
                }
            }
        }
    }
}

/** Top-left pill: the stop's title and subtitle on one line, then "N of 14". */
@Composable
private fun StopPill(stop: JourneyStop, position: String, alifbaFont: FontFamily, modifier: Modifier = Modifier) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier
            .shadow(4.dp, CircleShape)
            .background(Color.White, CircleShape)
            .padding(horizontal = 16.dp, vertical = 8.dp)
    ) {
        Text(stop.title, fontFamily = alifbaFont, fontWeight = FontWeight.Bold, fontSize = 18.sp, color = journeyInk, maxLines = 1)
        if (stop.subtitle.isNotBlank()) {
            Text(
                text = "  ·  ${stop.subtitle}",
                fontFamily = alifbaFont, fontSize = 15.sp, color = journeySubtle,
                maxLines = 1, overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f, fill = false)
            )
        }
        Spacer(Modifier.width(12.dp))
        Text(position, fontFamily = alifbaFont, fontSize = 15.sp, color = journeySubtle, maxLines = 1)
    }
}

/** Thin bar across the top: how far the child is, with a marker where each stamp is earned. */
@Composable
private fun JourneyProgressBar(journey: Journey, progress: JourneyProgress, fraction: Float, modifier: Modifier = Modifier) {
    val total = journey.stops.size
    // Slides along as each step is passed
    val filled by animateFloatAsState(fraction.coerceIn(0f, 1f), tween(350), label = "journeyProgress")
    // A marker sits just after the last stop of each part
    val markers = journey.parts.map { part ->
        val lastIndex = journey.stops.indexOfLast { it.part == part.id }
        (lastIndex + 1).toFloat() / total to (part.stamp in progress.stamps)
    }
    Canvas(modifier = modifier.height(JourneyLayout.PROGRESS_HEIGHT)) {
        val barHeight = 6.dp.toPx()
        val markerRadius = 7.dp.toPx()
        val width = size.width - markerRadius * 2
        val top = (size.height - barHeight) / 2
        val radius = CornerRadius(barHeight / 2)
        drawRoundRect(Color.White.copy(alpha = 0.85f), Offset(markerRadius, top), Size(width, barHeight), radius)
        if (filled > 0f) {
            drawRoundRect(journeyBlue, Offset(markerRadius, top), Size(maxOf(width * filled, barHeight), barHeight), radius)
        }
        markers.forEach { (fraction, earned) ->
            val centre = Offset(markerRadius + width * fraction, size.height / 2)
            drawCircle(Color.White, markerRadius, centre)
            drawCircle(if (earned) journeyGold else journeyDisabled, markerRadius - 2.dp.toPx(), centre)
        }
    }
}

/**
 * The white card at the bottom. It shows what the engine says; tapping it reads on when the text
 * is only waiting to be read. Text longer than [maxHeight] scrolls inside the card.
 */
@Composable
private fun DialogCard(dialog: JourneyDialog, maxHeight: Dp, oneLine: Boolean, alifbaFont: FontFamily, onTap: () -> Unit) {
    // Collapsed to a single line while the scene needs the room (throwing)
    if (oneLine) {
        Text(
            text = dialog.text,
            fontFamily = alifbaFont, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = journeyInk,
            maxLines = 1, overflow = TextOverflow.Ellipsis,
            modifier = Modifier
                .widthIn(max = JourneyLayout.DIALOG_MAX_WIDTH)
                .shadow(6.dp, CircleShape)
                .background(Color.White, CircleShape)
                .padding(horizontal = 18.dp, vertical = 10.dp)
        )
        return
    }
    val shape = RoundedCornerShape(JourneyLayout.DIALOG_CORNER)
    Column(
        modifier = Modifier
            .widthIn(max = JourneyLayout.DIALOG_MAX_WIDTH)
            .fillMaxWidth()
            .heightIn(max = maxHeight)
            .shadow(6.dp, shape)
            .clip(shape)
            .background(Color.White)
            .clickable(
                enabled = dialog.waiting,
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onTap
            )
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 18.dp, vertical = 12.dp),
        horizontalAlignment = Alignment.Start
    ) {
        if (dialog.heading.isNotBlank()) {
            Text(
                text = dialog.heading,
                fontFamily = alifbaFont, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = journeyInk,
                modifier = Modifier.background(journeyChip, CircleShape).padding(horizontal = 12.dp, vertical = 4.dp)
            )
            Spacer(Modifier.height(6.dp))
        }
        Text(dialog.text, fontFamily = alifbaFont, fontWeight = FontWeight.Bold, fontSize = 17.sp, lineHeight = 22.sp, color = journeyInk)
        if (dialog.waiting) {
            Text(
                text = JourneyCopy.TAP_TO_CONTINUE,
                fontFamily = alifbaFont, fontSize = 13.sp, color = journeySubtle,
                textAlign = TextAlign.End,
                modifier = Modifier.fillMaxWidth().padding(top = 4.dp)
            )
        }
    }
}

/** Three gold stars that pop in. */
@Composable
private fun SmallCelebration() {
    var shown by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { shown = true }
    val scale by animateFloatAsState(
        targetValue = if (shown) 1f else 0f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessLow),
        label = "successStars"
    )
    Row(modifier = Modifier.padding(bottom = 4.dp), horizontalArrangement = Arrangement.spacedBy(2.dp)) {
        repeat(3) {
            Icon(Icons.Rounded.Star, contentDescription = null, tint = journeyGold, modifier = Modifier.size(26.dp).scale(scale))
        }
    }
}

/** Shown after the last stop: back to the hub, or play the journey again. */
@Composable
private fun CompletionCard(alifbaFont: FontFamily, onPlayAgain: () -> Unit, onClose: () -> Unit) {
    ChoiceCard(
        title = JourneyCopy.COMPLETION_TITLE, body = JourneyCopy.COMPLETION_BODY,
        primary = JourneyCopy.BACK_TO_ACTIVITIES, onPrimary = onClose,
        secondary = JourneyCopy.PLAY_AGAIN, onSecondary = onPlayAgain,
        alifbaFont = alifbaFont, celebrate = true
    )
}

/**
 * A card over the dimmed screen with a title, a line of text and two buttons: [primary] (blue,
 * the safe choice) and [secondary] (outlined).
 */
@Composable
private fun ChoiceCard(
    title: String, body: String,
    primary: String, onPrimary: () -> Unit,
    secondary: String, onSecondary: () -> Unit,
    alifbaFont: FontFamily, celebrate: Boolean = false
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(journeyInk.copy(alpha = 0.6f))
            // Swallows taps, so nothing underneath can be pressed
            .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) {},
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .padding(horizontal = 24.dp)
                .shadow(8.dp, RoundedCornerShape(24.dp))
                .background(Color.White, RoundedCornerShape(24.dp))
                .padding(horizontal = 32.dp, vertical = 22.dp)
        ) {
            if (celebrate) SmallCelebration()
            Text(title, fontFamily = alifbaFont, fontWeight = FontWeight.Bold, fontSize = 26.sp, color = journeyInk)
            Text(body, fontFamily = alifbaFont, fontSize = 16.sp, color = journeySubtle, textAlign = TextAlign.Center)
            Spacer(Modifier.height(16.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = secondary,
                    fontFamily = alifbaFont, fontWeight = FontWeight.Bold, fontSize = 18.sp, color = journeyInk,
                    modifier = Modifier
                        .clip(CircleShape)
                        .border(2.dp, journeyDisabled, CircleShape)
                        .clickable {
                            SoundEffectManager.playClickSound()
                            onSecondary()
                        }
                        .padding(horizontal = 24.dp, vertical = 12.dp)
                )
                Text(
                    text = primary,
                    fontFamily = alifbaFont, fontWeight = FontWeight.Bold, fontSize = 18.sp, color = Color.White,
                    modifier = Modifier
                        .shadow(4.dp, CircleShape)
                        .clip(CircleShape)
                        .background(journeyBlue)
                        .clickable {
                            SoundEffectManager.playClickSound()
                            onPrimary()
                        }
                        .padding(horizontal = 28.dp, vertical = 12.dp)
                )
            }
        }
    }
}

@Composable
private fun RoundButton(
    modifier: Modifier = Modifier,
    color: Color,
    enabled: Boolean = true,
    size: Dp,
    onClick: () -> Unit,
    content: @Composable () -> Unit
) {
    Box(
        modifier = modifier
            .size(size)
            .shadow(4.dp, CircleShape)
            .clip(CircleShape)
            .background(color)
            .clickable(enabled = enabled) {
                SoundEffectManager.playClickSound()
                onClick()
            },
        contentAlignment = Alignment.Center
    ) { content() }
}
