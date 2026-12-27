package com.alifba.alifba.presenation.activities.journey

import androidx.compose.ui.unit.Density
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.runtime.CompositionLocalProvider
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
import androidx.compose.animation.animateContentSize
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.foundation.layout.offset
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Close
import androidx.compose.animation.core.tween
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.togetherWith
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
import kotlinx.coroutines.delay
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.geometry.Rect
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
import com.alifba.alifba.R
import com.alifba.alifba.ui_components.widgets.buttons.SoundEffectManager
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.TransformOrigin
import com.alifba.alifba.presenation.activities.ScenePicture
import com.alifba.alifba.presenation.activities.activityInk
import com.alifba.alifba.presenation.activities.safari.CardTheme
import com.alifba.alifba.presenation.activities.safari.SafariConfirm
import com.alifba.alifba.presenation.activities.safari.cardButtonInk
import com.alifba.alifba.presenation.activities.safari.safariGold
import com.alifba.alifba.ui_components.widgets.BadgeRays
import kotlinx.coroutines.launch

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
    val BOTTOM = 6.dp
    /** Gap between the dialog and the arrow */
    val GAP = 12.dp
    val PROGRESS_HEIGHT = 14.dp
    val CLOSE = 44.dp
    /** Room kept clear at the top-right for the close and start-again buttons */
    val TOP_BUTTONS = SIDE + CLOSE * 2 + GAP * 2
    /** Room kept clear at the top-left for the back button */
    val TOP_BACK = SIDE + CLOSE + GAP
    /** The arrow: a primary action for small hands */
    val NEXT = 56.dp
    val COMPACT_HEIGHT = 360.dp
    val DIALOG_MAX_WIDTH = 760.dp
    /** The dialog never grows past this share of the screen's height; longer text scrolls */
    const val DIALOG_MAX_HEIGHT = 0.3f
    val DIALOG_CORNER = 20.dp
}

/**
 * The journey player: one stop screen, reused for every stop and step. Landscape, opened from the
 * hub. All behaviour lives in [JourneyEngine]; this only draws its state and passes taps to it.
 */
/** How long the finished scene stays before a collection's last chapter goes back to the chapter screen */
private const val RETURN_AFTER_MS = 900L

@Composable
fun JourneyPlayerScreen(
    activityId: String,
    alifbaFont: FontFamily,
    onClose: () -> Unit,
    /** Opens another activity from a step's link button, in place of this one */
    onOpenActivity: (String) -> Unit = {},
    /** Debug builds only: open straight at this stop (and step) */
    startStop: String? = null,
    startStep: String? = null,
    /** A journey made on the device (a Sunnah kitchen recipe) to run in place of loading [activityId] */
    local: LocalJourneyRun? = null,
    viewModel: JourneyPlayerViewModel = viewModel()
) {
    SpriteImages.init(androidx.compose.ui.platform.LocalContext.current) // the sprites are bundled pictures: ready before the first scene is drawn
    val screen by viewModel.screen.collectAsState()
    LaunchedEffect(activityId, local?.key) { if (local != null) viewModel.openLocal(local) else viewModel.open(activityId, startStop, startStep) }
    DisposableEffect(Unit) { onDispose { viewModel.close(); LandPictures.clear() } }
    BackHandler { onClose() }
    // A collection's last chapter goes straight back to the chapter screen once it is finished
    val returnNow by viewModel.returnNow.collectAsState()
    LaunchedEffect(returnNow) {
        if (returnNow) {
            delay(RETURN_AFTER_MS)
            onClose()
        }
    }
    var askRestart by remember { mutableStateOf(false) }
    // The cards wear the kitchen's colours for a recipe, otherwise the journeys' gold
    val theme = if (local != null) CardTheme.KITCHEN else CardTheme.JOURNEY

    // On a tablet everything in the journey is drawn bigger, by one factor: sizes, touch targets,
    // gaps and text alike. It is done by telling this screen its pixels are that much denser, so
    // the layout sees a phone-sized space and fills the tablet with it. iOS: JourneyScale.
    val configuration = LocalConfiguration.current
    val scale = journeyScale(minOf(configuration.screenWidthDp, configuration.screenHeightDp).toFloat())
    val density = LocalDensity.current
    CompositionLocalProvider(LocalDensity provides Density(density.density * scale, density.fontScale)) {
    Box(modifier = Modifier.fillMaxSize().background(sceneSky)) {
        when (val s = screen) {
            JourneyScreenState.Loading ->
                CircularProgressIndicator(color = journeyInk, modifier = Modifier.align(Alignment.Center))

            is JourneyScreenState.Unavailable ->
                Text(
                    text = if (s.needsUpdate) JourneyCopy.NEEDS_UPDATE else JourneyCopy.UNAVAILABLE,
                    fontFamily = alifbaFont, fontWeight = FontWeight.Bold, fontSize = 20.sp, color = journeyInk,
                    modifier = Modifier.align(Alignment.Center)
                )

            is JourneyScreenState.Playing -> StopScreen(s, alifbaFont, viewModel, theme, onOpenActivity)
        }

        // Close stays top-right in every state, same place as on the hub
        Box(modifier = Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.safeDrawing)) {
            RoundButton(
                modifier = Modifier.align(Alignment.TopEnd).padding(top = JourneyLayout.TOP, end = JourneyLayout.SIDE),
                color = journeyInk,
                size = JourneyLayout.CLOSE,
                onClick = onClose
            ) { Icon(Icons.Rounded.Close, contentDescription = "Close", tint = Color.White, modifier = Modifier.size(22.dp)) }
            // Back, top-left of the progress bar: one step (or line) back
            (screen as? JourneyScreenState.Playing)?.let { s ->
                RoundButton(
                    modifier = Modifier.align(Alignment.TopStart).padding(top = JourneyLayout.TOP, start = JourneyLayout.SIDE),
                    color = if (s.canGoBack) Color.White else journeyDisabled,
                    enabled = s.canGoBack && !s.player.showCompletion,
                    size = JourneyLayout.CLOSE,
                    onClick = viewModel::onBack
                ) {
                    Icon(
                        Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back",
                        tint = if (s.canGoBack) journeyInk else Color.White, modifier = Modifier.size(24.dp)
                    )
                }
            }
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
            if (returnNow) {
                // Nothing over the scene: the chapter screen celebrates
            } else if (s.player.showCompletion) {
                CompletionCard(theme, alifbaFont, s.journey.virtueStops.map { it.virtueLabel }, s.journey.hasStickers, onPlayAgain = viewModel::restart, onClose = onClose)
            } else if (askRestart) {
                // The same "Start again?" as every other activity
                SafariConfirm(
                    alifbaFont, onKeep = { askRestart = false }, body = JourneyCopy.RESTART_BODY, icon = Icons.Rounded.Replay, theme = theme,
                    onRestart = { askRestart = false; viewModel.restart() }
                )
            }
        }
    }
    }
}

/**
 * How much bigger than on a phone the journey is drawn, from the screen's shorter side in dp:
 * 1 up to [JOURNEY_PHONE_SIDE] (every phone), then growing in step with the screen, up to
 * [JOURNEY_MAX_SCALE] on a large tablet. The same numbers as iOS.
 */
internal fun journeyScale(shortSideDp: Float): Float = (shortSideDp / JOURNEY_PHONE_SIDE).coerceIn(1f, JOURNEY_MAX_SCALE)

internal const val JOURNEY_PHONE_SIDE = 440f
internal const val JOURNEY_MAX_SCALE = 1.6f

/** How long the kitchen takes to slide to another room */
private const val SCENE_SLIDE_MS = 650

/** Virtue labels per row on the completion card */
private const val CHIPS_PER_ROW = 4

@Composable
private fun StopScreen(s: JourneyScreenState.Playing, alifbaFont: FontFamily, viewModel: JourneyPlayerViewModel, theme: CardTheme, onOpenActivity: (String) -> Unit = {}) {
    val stop = s.stop
    val step = s.step

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val compact = maxHeight < JourneyLayout.COMPACT_HEIGHT
        val dialogMaxHeight = maxHeight * JourneyLayout.DIALOG_MAX_HEIGHT
        // Step views cover the whole screen, so they are told where the safe area starts on the left
        val insets = WindowInsets.safeDrawing.asPaddingValues()
        val leftInset = insets.calculateLeftPadding(LayoutDirection.Ltr)
        // Throwing and walking round the Kaaba need the room: the title is hidden and the dialog
        // is kept to two lines until the step is done
        val roomy = step is JourneyStep.Throw || step is JourneyStep.TraceLoop || step is JourneyStep.Tap || step is JourneyStep.Sail || step is JourneyStep.Walk ||
            step is JourneyStep.Chop || step is JourneyStep.Wash || step is JourneyStep.Pour || step is JourneyStep.Cook || step is JourneyStep.Serve ||
            (step is JourneyStep.Drag && s.journey.sceneVariant == KITCHEN_VARIANT)
        val throwing = roomy && !s.isStepDone

        // Scene, full screen: the drawn placeholder, covered by the real image once it is in Storage
        // The Seerah journey is one green riverside all the way: the same river in every step
        // The Sunnah kitchen: a warm wall and a wooden counter, under the counter scene once it has loaded
        // The Prophets' trail and the Seerah river: the next stop's painted land is unpacked while the child plays this one, so the way there starts at once
        if (s.journey.hasWay && s.journey.isDiorama) LaunchedEffect(stop.id) {
            val next = s.journey.stops.getOrNull(s.journey.stops.indexOfFirst { it.id == stop.id } + 1)?.land ?: return@LaunchedEffect
            kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) { LandPictures.get(next) }
        }
        if (s.journey.sceneVariant == KITCHEN_VARIANT) KitchenScenePlaceholder()
        else ScenePlaceholder(stop, nightJourney = s.journey.sceneVariant == "night", riverside = s.journey.hasWay, trail = s.journey.isTrail, step = step, diorama = s.journey.isDiorama)
        // The kitchen moves to another room (Grandma's room, the neighbours' street) and back by
        // sliding: the new place comes in from the right as the child goes there, from the left as they
        // come back, and the step's things slide in with it
        val kitchen = s.journey.sceneVariant == KITCHEN_VARIANT
        val goingBack = s.scene == stop.scene
        val slide = remember { Animatable(0f) }
        var shownScene by remember { mutableStateOf(s.scene) }
        LaunchedEffect(s.scene) {
            if (!kitchen || shownScene == s.scene) { shownScene = s.scene; return@LaunchedEffect }
            shownScene = s.scene
            slide.snapTo(if (goingBack) -1f else 1f)
            slide.animateTo(0f, tween(SCENE_SLIDE_MS, easing = FastOutSlowInEasing))
        }
        /** The scene whose picture is still on its way: its step's things wait with it */
        var waitingScene by remember { mutableStateOf<String?>(null) }
        fun sceneWaits(scene: String, on: Boolean) { if (on) waitingScene = scene else if (waitingScene == scene) waitingScene = null }
        // A diorama is drawn by the app in layers: it has no scene image
        if (kitchen) androidx.compose.animation.AnimatedContent(
            targetState = s.scene,
            transitionSpec = {
                val back = targetState == stop.scene
                (androidx.compose.animation.slideInHorizontally(tween(SCENE_SLIDE_MS, easing = FastOutSlowInEasing)) { if (back) -it else it }) togetherWith
                    androidx.compose.animation.slideOutHorizontally(tween(SCENE_SLIDE_MS, easing = FastOutSlowInEasing)) { if (back) it else -it }
            },
            label = "kitchenScene"
        ) { scene ->
            Box(Modifier.fillMaxSize()) {
                KitchenScenePlaceholder()
                ScenePicture(viewModel.storageUrl(s.journey, scene), ContentScale.FillWidth, Modifier.fillMaxSize()) { on -> sceneWaits(scene, on) }
            }
        } else if (!s.journey.isDiorama && s.scene.isNotEmpty()) s.scene.let { scene ->
            ScenePicture(viewModel.storageUrl(s.journey, scene), ContentScale.FillWidth, Modifier.fillMaxSize()) { on -> sceneWaits(scene, on) }
        }
        // A trail journey's pictures show only the land: the trail is drawn over them
        if (s.journey.isTrail && !s.journey.isDiorama && s.scene.isNotEmpty()) TrailOverScene(stop, step)
        // Steps that place themselves by scene anchors cover the whole screen, under the bar,
        // dialog and buttons. Keyed by step, so each one starts fresh.
        Box(Modifier.fillMaxSize().graphicsLayer { translationX = slide.value * size.width }) {
        if (waitingScene != s.scene) key(step?.id) {
            when (step) {
                is JourneyStep.Explore -> ExploreStep(
                    step, s.player.seen, s.player.selected, stop.place("kaaba"), stop.place("black-stone"), alifbaFont, viewModel::onHotspot,
                    // Hajj and Umrah: sand under a sky. A river or trail journey has ground all the way down.
                    groundY = if (s.journey.hasWay) 0f else GROUND_LINE
                )
                is JourneyStep.TraceLoop -> if (step.isStir) StirStep(
                    step, s.player.count, insets.calculateTopPadding(), insets.calculateBottomPadding(), alifbaFont, viewModel::onLap
                ) else TraceLoopStep(
                    center = stop.place(step.around),
                    start = stop.place(step.start),
                    count = s.player.count,
                    repeat = step.repeat,
                    topInset = insets.calculateTopPadding(),
                    bottomInset = insets.calculateBottomPadding(),
                    alifbaFont = alifbaFont,
                    onLap = viewModel::onLap
                )
                is JourneyStep.TraceLine -> TraceLineStep(
                    from = stop.place(step.from),
                    to = stop.place(step.to),
                    fromLabel = stop.placeLabel(step.from),
                    toLabel = stop.placeLabel(step.to),
                    marker = step.marker,
                    backdrop = step.backdrop,
                    fromSprite = stop.placeSprite(step.from),
                    toSprite = stop.placeSprite(step.to),
                    count = s.player.count,
                    repeat = step.repeat,
                    alifbaFont = alifbaFont,
                    onWalk = viewModel::onLap
                )
                is JourneyStep.Throw -> ThrowStep(
                    step, s.player.placed, insets.calculateTopPadding(), insets.calculateBottomPadding(), alifbaFont, viewModel::onThrow
                )
                is JourneyStep.Tap -> TapStep(step, s.player.seen, insets.calculateTopPadding(), insets.calculateBottomPadding(), viewModel::onTapSpot)
                is JourneyStep.Hold -> HoldStep(step, s.isStepDone, viewModel::onHeld)
                is JourneyStep.Sail -> SailStep(
                    step.fromAge to step.toAge, false, s.isStepDone, stop.land, s.journey.landBefore(stop, step), alifbaFont, viewModel::onSailed,
                    diorama = s.journey.isDiorama, mode = step.mode
                )
                is JourneyStep.Walk -> SailStep(
                    null, true, s.isStepDone, stop.land, s.journey.landBefore(stop, step), alifbaFont, viewModel::onSailed,
                    diorama = s.journey.isDiorama, mode = step.mode
                )
                is JourneyStep.Drag -> DragStep(step, s.player.placed, leftInset, alifbaFont, viewModel::onDrop, diorama = s.journey.isDiorama && s.journey.isTrail,
                    roomy = s.journey.sceneVariant == KITCHEN_VARIANT,
                    // At the counter, the ingredients wait in a basket
                    basket = s.journey.sceneVariant == KITCHEN_VARIANT && s.scene == stop.scene,
                    // Finished dishes wait on a serving tray
                    tray = s.journey.sceneVariant == KITCHEN_VARIANT)
                is JourneyStep.Dress -> DressStep(step, s.player.placed, leftInset, alifbaFont, viewModel::onDress)
                is JourneyStep.Chop -> ChopStep(step, s.player.count, insets.calculateTopPadding(), insets.calculateBottomPadding(), alifbaFont, viewModel::onCut)
                is JourneyStep.Wash -> WashStep(step, s.player.count, insets.calculateTopPadding(), insets.calculateBottomPadding(), viewModel::onWashStage)
                is JourneyStep.Pour -> PourStep(step, s.isStepDone, insets.calculateTopPadding(), insets.calculateBottomPadding(), viewModel::onFinished)
                is JourneyStep.Cook -> CookStep(step, s.isStepDone, insets.calculateTopPadding(), insets.calculateBottomPadding(), viewModel::onFinished)
                is JourneyStep.Serve -> ServeStep(step, s.isStepDone, insets.calculateTopPadding(), insets.calculateBottomPadding(), alifbaFont, viewModel::onFinished)
                else -> Unit
            }
        }
        }

        Column(modifier = Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.safeDrawing)) {
            // Top: progress bar, then the stop's title. Both stop short of the close button.
            // A journey with a route shows its places, and where the pilgrim is among them, in place of the bar
            if (s.journey.hasRoute) JourneyRouteStrip(
                journey = s.journey,
                stopIndex = s.player.stopIndex,
                alifbaFont = alifbaFont,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = JourneyLayout.TOP_BACK, end = JourneyLayout.TOP_BUTTONS, top = JourneyLayout.TOP)
            ) else JourneyProgressBar(
                journey = s.journey,
                progress = s.player.progress,
                fraction = s.fraction,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = JourneyLayout.TOP_BACK, end = JourneyLayout.TOP_BUTTONS, top = JourneyLayout.TOP)
            )
            if (step != null && !roomy) {
                // The title shows for a few seconds at each new stop, then folds away to its chevron.
                // Once the child has opened or closed it, it stays as they left it until the next stop.
                var titleOpen by remember(stop.id) { mutableStateOf(true) }
                var titleTouched by remember(stop.id) { mutableStateOf(false) }
                LaunchedEffect(stop.id) {
                    delay(TITLE_SHOWN_MS)
                    if (!titleTouched) titleOpen = false
                }
                StopPill(
                    stop = stop,
                    // A one-stop journey (a kitchen recipe) has no "1 of 1"
                    position = if (s.journey.stops.size > 1) "${s.player.stopIndex + 1} of ${s.journey.stops.size}" else "",
                    alifbaFont = alifbaFont,
                    day = s.journey.dayOf(stop.id),
                    open = titleOpen,
                    onToggle = {
                        titleTouched = true
                        titleOpen = !titleOpen
                    },
                    modifier = Modifier.padding(
                        start = JourneyLayout.TOP_BACK, top = JourneyLayout.TOP,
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
                        is JourneyStep.Say -> SayStep(step, s.player.count, s.speaking, compact, alifbaFont, viewModel::onPhrase, viewModel::onMore)
                        is JourneyStep.Sort -> SortStep(step, s.player.placed, alifbaFont, viewModel::onSort)
                        is JourneyStep.Stamp -> StampStep(s.player.count >= 1, compact, alifbaFont, com.alifba.alifba.presenation.garden.MyGardenNews.run { gift(step.stamp) ?: newGift(step.stamp) }, viewModel::onStampPressed)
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
                    val linked = (step as? JourneyStep.Explain)?.takeIf { it.linkActivity.isNotEmpty() }
                    DialogCard(
                        s.dialog, dialogMaxHeight, oneLine = throwing, theme, alifbaFont, viewModel::onDialogTap,
                        link = linked?.linkLabel.orEmpty(),
                        onLink = {
                            viewModel.saveHere()
                            linked?.let { onOpenActivity(it.linkActivity) }
                        }
                    )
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

        // A virtue just collected: its badge pops in near the top for a moment
        if (s.virtueToast.isNotEmpty()) {
            key(s.virtueToast) {
                VirtueBadge(
                    s.virtueToast, s.toastSprite, alifbaFont,
                    Modifier.align(Alignment.TopCenter).windowInsetsPadding(WindowInsets.safeDrawing).padding(top = JourneyLayout.TOP + 34.dp)
                )
            }
        }
    }
}

/** A collected virtue: a gold star and the virtue's name on a white pill. A sticker shows its picture in place of the star. */
@Composable
private fun VirtueBadge(label: String, sprite: String, alifbaFont: FontFamily, modifier: Modifier = Modifier) {
    var shown by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { shown = true }
    val scale by animateFloatAsState(
        targetValue = if (shown) 1f else 0.4f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessLow),
        label = "virtueBadge"
    )
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        modifier = modifier
            .scale(scale)
            .shadow(6.dp, CircleShape)
            .background(Color.White, CircleShape)
            .border(2.dp, journeyGold, CircleShape)
            .padding(horizontal = 16.dp, vertical = 8.dp)
    ) {
        if (sprite.isEmpty()) Icon(Icons.Rounded.Star, contentDescription = null, tint = journeyGold, modifier = Modifier.size(22.dp))
        else Canvas(Modifier.size(44.dp)) { drawNamedSprite(sprite, Rect(Offset.Zero, size)) }
        Text(label, fontFamily = alifbaFont, fontWeight = FontWeight.Bold, fontSize = 18.sp, color = journeyInk)
    }
}

/** How long a stop's title shows before it folds away by itself */
private const val TITLE_SHOWN_MS = 4000L

/**
 * Top-left pill: the stop's title and subtitle on one line, then "N of 14", then a chevron that
 * folds it away. Folded, only the chevron is left, pointing the other way, so the child can see
 * where to tap to bring the title back.
 */
@Composable
private fun StopPill(stop: JourneyStop, position: String, alifbaFont: FontFamily, open: Boolean, onToggle: () -> Unit, modifier: Modifier = Modifier, day: String = "") {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier
            .shadow(4.dp, CircleShape)
            .clip(CircleShape)
            .background(Color.White)
            .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null, onClickLabel = if (open) "Hide the title" else "Show the title", onClick = onToggle)
            .animateContentSize()
            .padding(start = if (day.isNotEmpty()) 6.dp else if (open) 16.dp else 6.dp, end = 6.dp, top = 6.dp, bottom = 6.dp)
    ) {
        // The stop's day, which stays when the title is folded away
        if (day.isNotEmpty()) {
            Text(
                day, fontFamily = alifbaFont, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Color.White, maxLines = 1,
                modifier = Modifier.background(journeyBlue, CircleShape).padding(horizontal = 10.dp, vertical = 4.dp)
            )
            Spacer(Modifier.width(if (open) 10.dp else 6.dp))
        }
        if (open) {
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
        if (position.isNotEmpty()) Text(position, fontFamily = alifbaFont, fontSize = 15.sp, color = journeySubtle, maxLines = 1)
        Spacer(Modifier.width(6.dp))
        }
        Icon(
            imageVector = if (open) Icons.AutoMirrored.Rounded.KeyboardArrowLeft else Icons.AutoMirrored.Rounded.KeyboardArrowRight,
            contentDescription = null, tint = journeyInk,
            modifier = Modifier.size(28.dp).background(journeyChip, CircleShape)
        )
    }
}

/**
 * The journey's route across the top, in place of the progress bar: its places as dots on a line,
 * in the order they lie on the ground, each with its name under it. Places already visited are
 * blue; a gold marker stands on the place of the stop at [stopIndex] and slides along the line
 * when the next stop is somewhere else, so the child sees the way out and the way back.
 */
@Composable
private fun JourneyRouteStrip(journey: Journey, stopIndex: Int, alifbaFont: FontFamily, modifier: Modifier = Modifier) {
    val places = journey.routePlaces
    val stop = journey.stops.getOrNull(stopIndex)
    val here = journey.placeOf(stop?.id.orEmpty()).coerceAtLeast(0)
    val visited = journey.stops.take(stopIndex + 1).map { journey.placeOf(it.id) }.toSet()
    val at by animateFloatAsState(here.toFloat(), tween(800), label = "routeMarker")
    BoxWithConstraints(modifier = modifier.height(38.dp)) {
        val pad = 22.dp
        val span = maxWidth - pad * 2
        fun x(i: Float): Dp = pad + span * (i / (places.size - 1).coerceAtLeast(1))
        Canvas(modifier = Modifier.fillMaxWidth().height(20.dp)) {
            val y = size.height / 2f
            drawLine(Color.White.copy(alpha = 0.85f), Offset(x(0f).toPx(), y), Offset(x(places.size - 1f).toPx(), y), strokeWidth = 6.dp.toPx(), cap = StrokeCap.Round)
            places.indices.forEach { i ->
                val c = Offset(x(i.toFloat()).toPx(), y)
                drawCircle(Color.White, 7.dp.toPx(), c)
                drawCircle(if (i in visited) journeyBlue else journeyDisabled, 4.5.dp.toPx(), c)
            }
            val marker = Offset(x(at).toPx(), y)
            drawCircle(interactionGold, 10.dp.toPx(), marker)
            drawCircle(Color.White, 4.dp.toPx(), marker)
        }
        places.forEachIndexed { i, place ->
            Text(
                place.label, fontFamily = alifbaFont, fontWeight = if (i == here) FontWeight.Bold else FontWeight.Normal, fontSize = 11.sp,
                color = journeyInk, maxLines = 1, textAlign = TextAlign.Center, overflow = TextOverflow.Visible, softWrap = false,
                modifier = Modifier.offset(x = x(i.toFloat()) - 45.dp, y = 21.dp).width(90.dp)
            )
        }
    }
}

/**
 * Thin bar across the top: how far the child is, with a marker where each stamp is earned. A
 * journey with virtues has one slot per virtue instead, which fills when its stop is finished.
 */
@Composable
private fun JourneyProgressBar(journey: Journey, progress: JourneyProgress, fraction: Float, modifier: Modifier = Modifier) {
    val total = journey.stops.size
    // Slides along as each step is passed
    val filled by animateFloatAsState(fraction.coerceIn(0f, 1f), tween(350), label = "journeyProgress")
    // A marker sits just after the last stop of each part
    val virtues = journey.virtueStops.isNotEmpty()
    val markers = if (virtues) {
        journey.stops.mapIndexedNotNull { i, stop ->
            if (stop.virtueId.isEmpty()) null else (i + 1).toFloat() / total to (stop.id in progress.completedStops)
        }
    } else journey.parts.map { part ->
        val lastIndex = journey.stops.indexOfLast { it.part == part.id }
        (lastIndex + 1).toFloat() / total to (part.stamp in progress.stamps)
    }
    Canvas(modifier = modifier.height(JourneyLayout.PROGRESS_HEIGHT)) {
        val barHeight = 6.dp.toPx()
        // Virtue slots are many, so they are a little smaller than stamp markers
        val markerRadius = (if (virtues) 5.5f else 7f).dp.toPx()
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
 * The card at the bottom, in the activity's colours like every other card: a coloured band with who is speaking (when
 * someone is), the words, and a gold button when a step opens another activity. Tapping it reads on when the text is
 * only waiting to be read. It grows up into place when it first shows. Text longer than [maxHeight] scrolls inside
 * the card. iOS: DialogCard in JourneyPlayerScreen.swift.
 */
@Composable
private fun DialogCard(
    dialog: JourneyDialog, maxHeight: Dp, oneLine: Boolean, theme: CardTheme, alifbaFont: FontFamily, onTap: () -> Unit,
    /** The words on a button under the text that opens another activity; empty for none */
    link: String = "", onLink: () -> Unit = {}
) {
    val shown = remember { Animatable(0f) }
    LaunchedEffect(Unit) { shown.animateTo(1f, spring(dampingRatio = 0.72f, stiffness = 380f)) }
    val grow = Modifier.graphicsLayer {
        val k = shown.value
        scaleX = 0.85f + 0.15f * k
        scaleY = 0.85f + 0.15f * k
        alpha = k.coerceIn(0f, 1f)
        transformOrigin = TransformOrigin(0.5f, 1f)
    }
    val shape = RoundedCornerShape(JourneyLayout.DIALOG_CORNER)
    // Kept to two small lines while the scene needs the room (throwing, walking round the Kaaba)
    if (oneLine) {
        Text(
            text = dialog.text,
            fontFamily = alifbaFont, fontWeight = FontWeight.Bold, fontSize = 15.sp, lineHeight = 19.sp, color = activityInk,
            maxLines = 2, overflow = TextOverflow.Ellipsis,
            modifier = grow
                .widthIn(max = JourneyLayout.DIALOG_MAX_WIDTH)
                .shadow(6.dp, shape)
                .background(Color.White, shape)
                .border(2.dp, theme.ring, shape)
                .padding(horizontal = 18.dp, vertical = 9.dp)
        )
        return
    }
    Column(
        modifier = grow
            .widthIn(max = JourneyLayout.DIALOG_MAX_WIDTH)
            .fillMaxWidth()
            .heightIn(max = maxHeight)
            .shadow(8.dp, shape)
            .clip(shape)
            .background(Color.White)
            .border(2.dp, theme.ring, shape)
            .clickable(
                enabled = dialog.waiting,
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onTap
            )
    ) {
        // Who is speaking, on the activity's coloured band
        if (dialog.heading.isNotBlank()) {
            Text(
                text = dialog.heading,
                fontFamily = alifbaFont, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = theme.ink, maxLines = 1,
                modifier = Modifier.fillMaxWidth().background(theme.header).padding(horizontal = 18.dp, vertical = 5.dp)
            )
        }
        Column(Modifier.verticalScroll(rememberScrollState()).padding(start = 18.dp, end = 18.dp, top = 8.dp, bottom = 8.dp)) {
            Text(dialog.text, fontFamily = alifbaFont, fontWeight = FontWeight.Bold, fontSize = 16.sp, lineHeight = 21.sp, color = activityInk)
            if (dialog.waiting) {
                Row(Modifier.fillMaxWidth().padding(top = 2.dp), horizontalArrangement = Arrangement.End, verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.TouchApp, contentDescription = null, tint = theme.ink.copy(alpha = 0.7f), modifier = Modifier.size(15.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(JourneyCopy.TAP_TO_CONTINUE, fontFamily = alifbaFont, fontSize = 13.sp, color = theme.ink.copy(alpha = 0.7f))
                }
            }
            if (link.isNotEmpty()) {
                Row(
                    Modifier
                        .padding(top = 6.dp, bottom = 2.dp)
                        .heightIn(min = 44.dp)
                        .shadow(3.dp, CircleShape)
                        .clip(CircleShape)
                        .background(safariGold)
                        .clickable { JourneySounds.play(JourneyEffect.Click); onLink() }
                        .padding(horizontal = 20.dp, vertical = 9.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(link, fontFamily = alifbaFont, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = cardButtonInk, maxLines = 1)
                    Spacer(Modifier.width(6.dp))
                    Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null, tint = cardButtonInk, modifier = Modifier.size(20.dp))
                }
            }
        }
    }
}

/**
 * Shown after the last stop, made like the other cards: a gold star on a white tile popping out of the corner with
 * soft rays turning behind it, the title on the activity's coloured band with the X, what was collected, and the
 * buttons: "Play again" and the big gold "Back to activities". It grows in from the middle and shrinks away.
 */
@Composable
private fun CompletionCard(theme: CardTheme, alifbaFont: FontFamily, virtues: List<String>, stickers: Boolean, onPlayAgain: () -> Unit, onClose: () -> Unit) {
    val scope = rememberCoroutineScope()
    val shown = remember { Animatable(0f) }
    val star = remember { Animatable(0f) }
    var leaving by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        JourneySounds.play(JourneyEffect.Stamp)
        shown.animateTo(1f, spring(dampingRatio = 0.72f, stiffness = 380f))
    }
    LaunchedEffect(Unit) { delay(220); star.animateTo(1f, spring(dampingRatio = 0.45f, stiffness = 260f)) }
    fun leave(then: () -> Unit) {
        if (leaving) return
        leaving = true
        JourneySounds.play(JourneyEffect.Click)
        scope.launch { shown.animateTo(0f, tween(200)); then() }
    }
    val body = if (virtues.isEmpty()) JourneyCopy.COMPLETION_BODY else if (stickers) JourneyCopy.COMPLETION_STICKERS else JourneyCopy.COMPLETION_VIRTUES
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(activityInk.copy(alpha = 0.6f * shown.value.coerceIn(0f, 1f)))
            // Swallows taps, so nothing underneath can be pressed
            .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) {},
        contentAlignment = Alignment.Center
    ) {
        Box(
            Modifier
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(start = 16.dp, end = 16.dp, top = 30.dp, bottom = 12.dp)
                .widthIn(max = 520.dp)
                .graphicsLayer {
                    val k = shown.value
                    scaleX = 0.35f + 0.65f * k
                    scaleY = 0.35f + 0.65f * k
                    alpha = k.coerceIn(0f, 1f)
                }
        ) {
            Column(Modifier.shadow(12.dp, RoundedCornerShape(24.dp)).clip(RoundedCornerShape(24.dp)).background(Color.White)) {
                // The title on the coloured band, and the X
                Row(
                    Modifier.fillMaxWidth().heightIn(min = 66.dp).background(theme.header).padding(start = 116.dp, end = 10.dp, top = 10.dp, bottom = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(JourneyCopy.COMPLETION_TITLE, fontFamily = alifbaFont, fontWeight = FontWeight.Bold, fontSize = 21.sp, color = theme.ink, maxLines = 2, modifier = Modifier.weight(1f))
                    Spacer(Modifier.width(8.dp))
                    Box(
                        Modifier.size(36.dp).clip(CircleShape).background(activityInk).clickable(onClickLabel = "Close") { leave(onClose) },
                        contentAlignment = Alignment.Center
                    ) { Icon(Icons.Rounded.Close, contentDescription = "Close", tint = Color.White, modifier = Modifier.size(20.dp)) }
                }
                Column(Modifier.fillMaxWidth().padding(start = 18.dp, end = 18.dp, top = 14.dp, bottom = 14.dp)) {
                    Text(body, fontFamily = alifbaFont, fontSize = 17.sp, lineHeight = 23.sp, color = activityInk)
                    // What was collected, on little tags in the activity's colours
                    if (virtues.isNotEmpty()) {
                        Spacer(Modifier.height(6.dp))
                        virtues.chunked(CHIPS_PER_ROW).forEach { row ->
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.padding(vertical = 2.dp)) {
                                row.forEach { chip ->
                                    Text(
                                        chip, fontFamily = alifbaFont, fontWeight = FontWeight.Bold, fontSize = 12.sp, color = theme.ink, maxLines = 1,
                                        modifier = Modifier.background(theme.header, CircleShape).border(1.5.dp, theme.ring, CircleShape).padding(horizontal = 9.dp, vertical = 3.dp)
                                    )
                                }
                            }
                        }
                    }
                    Spacer(Modifier.height(14.dp))
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End, verticalAlignment = Alignment.CenterVertically) {
                        Row(
                            Modifier.heightIn(min = 48.dp).clip(CircleShape).background(Color.White).border(2.dp, theme.ring, CircleShape)
                                .clickable { leave(onPlayAgain) }.padding(horizontal = 18.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Rounded.Replay, contentDescription = null, tint = theme.ink, modifier = Modifier.size(20.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(JourneyCopy.PLAY_AGAIN, fontFamily = alifbaFont, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = theme.ink, maxLines = 1)
                        }
                        Spacer(Modifier.width(10.dp))
                        Row(
                            Modifier.heightIn(min = 48.dp).shadow(3.dp, CircleShape).clip(CircleShape).background(safariGold)
                                .clickable { leave(onClose) }.padding(horizontal = 22.dp, vertical = 11.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(JourneyCopy.BACK_TO_ACTIVITIES, fontFamily = alifbaFont, fontWeight = FontWeight.Bold, fontSize = 17.sp, color = cardButtonInk, maxLines = 1)
                        }
                    }
                }
            }
            // The star on its tile, popping out of the top corner, a little tilted, with rays turning behind it
            Box(
                Modifier.offset(x = 12.dp, y = (-26).dp).rotate(-6f).size(96.dp).shadow(6.dp, RoundedCornerShape(22.dp))
                    .clip(RoundedCornerShape(22.dp)).background(Color.White).border(3.dp, theme.ring, RoundedCornerShape(22.dp)),
                contentAlignment = Alignment.Center
            ) {
                BadgeRays(Modifier.fillMaxSize())
                Icon(
                    Icons.Rounded.Star, contentDescription = null, tint = journeyGold,
                    modifier = Modifier.size(62.dp).graphicsLayer {
                        val s = star.value
                        scaleX = 0.3f + 0.7f * s
                        scaleY = 0.3f + 0.7f * s
                        rotationZ = -20f * (1f - s)
                        alpha = s.coerceIn(0f, 1f)
                    }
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
