package com.alifba.alifba.presenation.garden

import android.os.SystemClock
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.calculateCentroid
import androidx.compose.foundation.gestures.calculatePan
import androidx.compose.foundation.gestures.calculateZoom
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChange
import androidx.compose.ui.input.pointer.util.VelocityTracker
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.navigation.NavController
import com.alifba.alifba.R
import com.alifba.alifba.presenation.home.layout.ProfileViewModel
import com.alifba.alifba.presenation.home.layout.profile.EditProfileSheetContent
import com.alifba.alifba.ui_components.dialogs.ParentGate
import com.alifba.alifba.ui_components.navigation.BottomNavDestination
import com.alifba.alifba.ui_components.widgets.LessonTheme
import com.alifba.alifba.ui_components.widgets.buttons.SoundEffectManager
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.roundToInt

private val soft = Color(0xFF6D6A63)
private val cream = Color(0xFFFFF8ED)
private val outline = Color(0xFFEADFCB)
private val leaf = Color(0xFFCFE6B4)
private val paper = Color(0xFFFFFDF7)
private val edge = Color(0x471E3C22)
private val scrim = Color(0x801C3A24)
private val sheetShape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)

object MyGardenLinks {
    /** A lesson the child asked to replay from their garden; the Learn tab opens it with the same checks as a tap there */
    var lesson by mutableStateOf<Int?>(null)
    /** The garden's notification was tapped: Home goes to the Me tab */
    var garden by mutableStateOf(false)
}

/**
 * The Me tab: the child's garden fills the screen, with their picture at the top left (a sheet with Edit profile,
 * Switch child and the last 7 days), settings at the top right and Decorate at the bottom. [open] goes to another tab,
 * [showTabs] hides the tab bar while decorating. iOS: MyGardenScreen.swift.
 */
@Composable
fun MyGardenScreen(
    navController: NavController,
    profileViewModel: ProfileViewModel,
    open: (BottomNavDestination) -> Unit,
    showTabs: (Boolean) -> Unit
) {
    val context = LocalContext.current
    val model = remember { MyGardenModel.shared(context) }
    val visit = remember { Any() }
    val child by profileViewModel.currentChildProfile.collectAsState()
    var editing by remember { mutableStateOf(false) }

    DisposableEffect(Unit) {
        profileViewModel.startProfileListener()
        onDispose { profileViewModel.stopProfileListener(); model.close(visit) }
    }
    // Another child, or another way of finding the child once the profile has loaded
    LaunchedEffect(child?.profileId) { model.open(visit, child?.profileId) }

    MyGardenContent(
        model = model,
        name = child?.childName.orEmpty(),
        age = child?.age ?: 0,
        avatar = com.alifba.alifba.presenation.home.layout.profile.getAvatarHeadShots(child?.avatar.orEmpty()),
        open = open,
        showTabs = showTabs,
        onSettings = { navController.navigate("parentGate") { launchSingleTop = true } },
        onEditProfile = { editing = true },
        onSwitchChild = { navController.navigate("profileSelection") { launchSingleTop = true } }
    )
    if (editing) EditProfile(navController, profileViewModel) { editing = false }
}

@Composable
fun MyGardenContent(
    model: MyGardenModel, name: String, age: Int, avatar: Int,
    open: (BottomNavDestination) -> Unit, showTabs: (Boolean) -> Unit,
    onSettings: () -> Unit, onEditProfile: () -> Unit, onSwitchChild: () -> Unit
) {
    val k = LessonTheme.scale()
    val density = LocalDensity.current
    var profileOpen by remember { mutableStateOf(false) }
    var sheetHeight by remember { mutableStateOf(0.dp) }

    val lifecycle = LocalLifecycleOwner.current.lifecycle
    DisposableEffect(lifecycle) {
        val watch = LifecycleEventObserver { _, event -> if (event == Lifecycle.Event.ON_RESUME) model.refreshIfNewDay() else if (event == Lifecycle.Event.ON_PAUSE) model.keep() }
        lifecycle.addObserver(watch)
        onDispose { lifecycle.removeObserver(watch); model.decorate(false); model.keep(); showTabs(true) }
    }
    LaunchedEffect(model.decorating) { showTabs(!model.decorating) }
    BackHandler(model.decorating || profileOpen || model.card != null) { if (profileOpen) profileOpen = false else if (model.decorating) model.decorate(false) else model.hideCard() }

    val card = model.card
    val covered = model.decorating || card != null
    // The tab bar's rounded top covers a little of the garden
    SideEffect { model.view?.bottomCover = if (covered) maxOf(0f, sheetHeight.value - 20) else 14f }
    LaunchedEffect(card, sheetHeight) { if (card != null) model.view?.reveal(card.kind) }

    Box(Modifier.fillMaxSize().background(Color(0xFF8DBF72))) {
        val view = model.view
        if (view != null) MyGardenCanvas(view) else MyGardenFirstLook()
        if (model.failed) {
            Column(
                Modifier.align(Alignment.Center).padding(32.dp).widthIn(max = 420.dp).raised(RoundedCornerShape((28 * k).dp), edge, 4.dp).background(paper, RoundedCornerShape((28 * k).dp)).padding((24 * k).dp),
                horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Words("Your garden couldn't open. Check the internet and try again.", bold(20 * k), align = TextAlign.Center)
                Pill("Try again", k, fill = LessonTheme.primary, ink = Color.White, under = LessonTheme.primaryEdge) { model.open() }
            }
        }

        // ---- top ----
        Row(Modifier.fillMaxWidth().statusBarsPadding().padding(horizontal = (14 * k).dp).padding(top = (8 * k).dp), horizontalArrangement = Arrangement.SpaceBetween) {
            if (model.decorating) {
                Spacer(Modifier)
                Pill("Done", k, fill = LessonTheme.primary, ink = Color.White, under = LessonTheme.primaryEdge) { model.decorate(false) }
            } else {
                Face(avatar, (60 * k).dp, 3.dp, Modifier.raised(CircleShape, edge, 3.dp).tap("${name.ifEmpty { "My" }} profile") { model.hideCard(); profileOpen = true })
                Box(Modifier.raised(CircleShape, edge, 3.dp).size((60 * k).dp).clip(CircleShape).background(paper).border(3.dp, Color.Black, CircleShape).tap("Settings", onSettings), contentAlignment = Alignment.Center) {
                    Image(painterResource(R.drawable.setting), null, Modifier.size((30 * k).dp), colorFilter = ColorFilter.tint(Color.Black))
                }
            }
        }

        val now = model.state
        if (now != null && now.thirsty && !model.decorating && !model.raining && card == null && !profileOpen && model.gift.isEmpty() && model.toast == null) Thirsty(now.dying, k) { open(BottomNavDestination.Home) }

        AnimatedVisibility(model.toast != null, Modifier.align(Alignment.TopCenter).statusBarsPadding().padding(top = (82 * k).dp, start = 24.dp, end = 24.dp), enter = fadeIn(), exit = fadeOut()) {
            var last by remember { mutableStateOf("") }
            model.toast?.let { last = it }
            Words(last, bold(16 * k, Color.White), Modifier.semantics { liveRegion = LiveRegionMode.Polite }.background(LessonTheme.ink, RoundedCornerShape((20 * k).dp)).padding(horizontal = (18 * k).dp, vertical = (11 * k).dp), align = TextAlign.Center)
        }

        // ---- bottom ----
        AnimatedVisibility(model.slow, Modifier.align(Alignment.BottomCenter).padding(bottom = (34 * k).dp), enter = fadeIn(), exit = fadeOut()) {
            Words("Your garden is waking up", bold(18 * k), Modifier.semantics { liveRegion = LiveRegionMode.Polite }.raised(CircleShape, edge, 3.dp).background(paper, CircleShape).padding(horizontal = (20 * k).dp, vertical = (13 * k).dp))
        }
        if (now != null && !covered) Row(Modifier.align(Alignment.BottomEnd).padding(end = (14 * k).dp, bottom = (30 * k).dp)) {
            Pill("Decorate", k, count = model.tray.size) { model.decorate(true) }
        }
        Sheet(model.decorating, k, { sheetHeight = with(density) { it.toDp() } }) { Tray(model, k) }
        Sheet(card != null && !model.decorating, k, { sheetHeight = with(density) { it.toDp() } }) {
            var last by remember { mutableStateOf(card) }
            if (card != null) last = card
            last?.let { shown ->
                CardContent(model, shown, k) { task ->
                    model.hideCard()
                    // A lesson opens the way it does on the Learn tab. Games are on the Play tab.
                    if (task.id.startsWith("lesson:")) { MyGardenLinks.lesson = task.id.removePrefix("lesson:").toIntOrNull(); open(BottomNavDestination.Home) }
                    else open(if (MyGardenTable.tab(task.id) == MyGardenTable.Tab.Write) BottomNavDestination.Write else BottomNavDestination.Activities)
                }
            }
        }

        // ---- the child's sheet ----
        AnimatedVisibility(profileOpen, enter = fadeIn(), exit = fadeOut()) { Box(Modifier.fillMaxSize().background(scrim).quiet { profileOpen = false }) }
        Sheet(profileOpen, k, {}) {
            Row(horizontalArrangement = Arrangement.spacedBy((16 * k).dp)) {
                Face(avatar, (88 * k).dp, 4.dp)
                Column(Modifier.weight(1f).heightIn(min = (88 * k).dp), verticalArrangement = Arrangement.Center) {
                    Words(name, bold(30 * k), maxLines = 2)
                    if (age > 0) Words("Age $age", plain(17 * k))
                }
                CloseButton(k) { profileOpen = false }
            }
            Spacer(Modifier.height((12 * k).dp))
            if (now != null) Week(now, k)
            for ((icon, text, action) in listOf(Triple(Icons.Filled.Edit, "Edit profile", onEditProfile), Triple(Icons.Filled.Person, "Switch child", onSwitchChild))) {
                val shape = RoundedCornerShape((20 * k).dp)
                Row(
                    Modifier.padding(top = (12 * k).dp).fillMaxWidth().heightIn(min = (58 * k).dp).clip(shape).background(Color.White).border(2.dp, outline, shape).tap(null) { profileOpen = false; action() }.padding(horizontal = (16 * k).dp),
                    verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy((14 * k).dp)
                ) {
                    Icon(icon, null, Modifier.size((26 * k).dp), tint = LessonTheme.primary)
                    Words(text, bold(18 * k))
                }
            }
        }
        if (model.gift.isNotEmpty()) Gift(model, k)
    }
}

// ---- the garden itself ----

/** A small still of the garden, in the same place as the garden that takes over from it a moment later */
@Composable
private fun MyGardenFirstLook() {
    val context = LocalContext.current
    val still = remember { runCatching { context.assets.open("garden/garden_first.webp").use { android.graphics.BitmapFactory.decodeStream(it) } }.getOrNull()?.asImageBitmap() } ?: return
    Canvas(Modifier.fillMaxSize()) {
        val z = MyGardenView.firstZoom(size.width / density, size.height / density) * density
        drawImage(
            still, filterQuality = FilterQuality.Medium,
            dstOffset = IntOffset((size.width / 2 - MyGardenView.FIRST_X * z).roundToInt(), (size.height / 2 - MyGardenView.FIRST_Y * z).roundToInt()),
            dstSize = IntSize((MyGardenGround.WIDTH * z).roundToInt(), (MyGardenGround.HEIGHT * z).roundToInt())
        )
    }
}

/** One finger looks around or carries, two zoom, a tap says hello */
@Composable
private fun MyGardenCanvas(view: MyGardenView) {
    var frame by remember { mutableLongStateOf(0L) }
    LaunchedEffect(view) {
        var last = 0L
        while (true) withFrameNanos { time ->
            view.step(((time - last) / 1e9f).coerceIn(0f, 0.05f))
            last = time
            frame = time
        }
    }
    Canvas(
        Modifier.fillMaxSize()
            .semantics { contentDescription = "Your garden. Drag to look around, tap things to see what you learned, and hold something to move it." }
            .pointerInput(view) {
                awaitEachGesture {
                    val down = awaitFirstDown()
                    val speed = VelocityTracker()
                    speed.addPosition(down.uptimeMillis, down.position)
                    var dragging = false
                    var pinching = false
                    // Holding still on a placed thing lifts it; the same finger then carries it
                    var lifted = false
                    var holdTried = false
                    val start = SystemClock.uptimeMillis()
                    var at = down.position
                    while (true) {
                        val waiting = !dragging && !pinching && !holdTried
                        val event = if (waiting) withTimeoutOrNull(max(1L, 350L - (SystemClock.uptimeMillis() - start))) { awaitPointerEvent() } else awaitPointerEvent()
                        if (event == null) {
                            holdTried = true
                            lifted = view.holdStarted(at.x / density, at.y / density)
                            continue
                        }
                        val fingers = event.changes.filter { it.pressed }
                        if (lifted) {
                            fingers.firstOrNull()?.let { at = it.position; view.holdMoved(it.position.x / density, it.position.y / density) }
                        } else if (fingers.size >= 2) {
                            if (dragging && !pinching) view.dragEnded(0f, 0f)
                            pinching = true
                            dragging = false
                            val c = event.calculateCentroid()
                            val pan = event.calculatePan()
                            if (c != Offset.Unspecified) view.pinched(c.x / density, c.y / density, pan.x / density, pan.y / density, event.calculateZoom())
                        } else if (fingers.size == 1 && !pinching) {
                            val p = fingers[0]
                            speed.addPosition(p.uptimeMillis, p.position)
                            if (!dragging && hypot(p.position.x - down.position.x, p.position.y - down.position.y) > viewConfiguration.touchSlop) {
                                holdTried = true
                                dragging = true
                                view.dragStarted(down.position.x / density, down.position.y / density)
                                view.dragged(p.position.x / density, p.position.y / density, (p.position.x - down.position.x) / density, (p.position.y - down.position.y) / density)
                            } else if (dragging) {
                                val move = p.positionChange()
                                view.dragged(p.position.x / density, p.position.y / density, move.x / density, move.y / density)
                            }
                            at = p.position
                        }
                        event.changes.forEach { if (it.position != it.previousPosition) it.consume() }
                        if (fingers.isEmpty()) break
                    }
                    if (lifted) view.dragEnded(0f, 0f)
                    else if (dragging) { val v = speed.calculateVelocity(); view.dragEnded(v.x / density, v.y / density) } else if (!pinching) view.tap(at.x / density, at.y / density)
                }
            }
    ) {
        frame
        drawIntoCanvas { view.draw(it.nativeCanvas, size.width, size.height, density) }
    }
}

// ---- pieces ----

@Composable private fun bold(size: Float, color: Color = LessonTheme.ink): TextStyle = LessonTheme.answer().copy(fontSize = size.sp, lineHeight = (size * 1.2f).sp, color = color)
@Composable private fun plain(size: Float, color: Color = soft): TextStyle = LessonTheme.story().copy(fontSize = size.sp, lineHeight = (size * 1.3f).sp, color = color)

@Composable
private fun Words(text: String, style: TextStyle, modifier: Modifier = Modifier, align: TextAlign = TextAlign.Start, maxLines: Int = Int.MAX_VALUE) =
    Text(text, modifier, style = style, textAlign = align, maxLines = maxLines, overflow = TextOverflow.Ellipsis)

private fun Modifier.quiet(action: () -> Unit): Modifier = clickable(MutableInteractionSource(), null, onClick = action)
private fun Modifier.tap(label: String?, action: () -> Unit): Modifier =
    (if (label != null) semantics { contentDescription = label } else this).clickable(MutableInteractionSource(), null) { SoundEffectManager.playClickSound(); action() }

/** The app's solid edge under a button */
private fun Modifier.raised(shape: Shape, color: Color, by: Dp): Modifier = drawBehind {
    val radius = if (shape == CircleShape) size.minDimension / 2 else minOf(size.minDimension / 2, 20.dp.toPx())
    drawRoundRect(color, topLeft = Offset(0f, by.toPx()), size = size, cornerRadius = CornerRadius(radius))
}

@Composable
private fun Face(avatar: Int, size: Dp, ring: Dp, modifier: Modifier = Modifier) =
    Image(painterResource(avatar), null, modifier.size(size).clip(CircleShape).background(Color.White).border(ring, Color.Black, CircleShape), contentScale = ContentScale.Crop)

@Composable
private fun Pill(text: String, k: Float, count: Int = 0, fill: Color = paper, ink: Color = LessonTheme.ink, under: Color = edge, onClick: () -> Unit) {
    Row(
        Modifier.raised(CircleShape, under, 4.dp).heightIn(min = (50 * k).dp).clip(CircleShape).background(fill).tap(if (count > 0) "$text, $count things to place" else text, onClick).padding(horizontal = (20 * k).dp),
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy((8 * k).dp)
    ) {
        Words(text, bold(18 * k, ink))
        if (count > 0) Words("$count", bold(14 * k, Color.White), Modifier.background(LessonTheme.wrong, CircleShape).widthIn(min = (24 * k).dp).padding(horizontal = (6 * k).dp, vertical = (3 * k).dp), align = TextAlign.Center)
    }
}

@Composable
private fun CloseButton(k: Float, onClick: () -> Unit) = Box(Modifier.size((44 * k).dp).clip(CircleShape).background(Color(0xFFF2E9D8)).tap("Close", onClick), contentAlignment = Alignment.Center) {
    Icon(Icons.Filled.Close, null, Modifier.size((24 * k).dp), tint = LessonTheme.ink)
}

@Composable
private fun BoxScope.Sheet(visible: Boolean, k: Float, measured: (Int) -> Unit, content: @Composable ColumnScope.() -> Unit) {
    AnimatedVisibility(visible, Modifier.align(Alignment.BottomCenter), enter = slideInVertically { it }, exit = slideOutVertically { it }) {
        Column(
            // The extra room at the bottom sits behind the tab bar's rounded corners
            Modifier.fillMaxWidth().onSizeChanged { measured(it.height) }.clip(sheetShape).background(cream).quiet {}.padding(start = (16 * k).dp, end = (16 * k).dp, top = (14 * k).dp, bottom = (30 * k).dp),
            content = content
        )
    }
}

@Composable
private fun BoxScope.Thirsty(dying: Boolean, k: Float, onWater: () -> Unit) {
    val shape = RoundedCornerShape((22 * k).dp)
    Row(
        Modifier.align(Alignment.TopCenter).statusBarsPadding().padding(top = (82 * k).dp, start = (14 * k).dp, end = (14 * k).dp).widthIn(max = 560.dp).fillMaxWidth().raised(shape, edge, 3.dp).clip(shape).background(paper).padding((12 * k).dp),
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy((12 * k).dp)
    ) {
        Canvas(Modifier.size((32 * k).dp)) {
            val w = size.width
            drawPath(Path().apply { moveTo(w * 0.5f, w * 0.06f); cubicTo(w * 0.67f, w * 0.27f, w * 0.8f, w * 0.43f, w * 0.8f, w * 0.6f); cubicTo(w * 0.8f, w * 0.78f, w * 0.67f, w * 0.92f, w * 0.5f, w * 0.92f); cubicTo(w * 0.33f, w * 0.92f, w * 0.2f, w * 0.78f, w * 0.2f, w * 0.6f); cubicTo(w * 0.2f, w * 0.43f, w * 0.33f, w * 0.27f, w * 0.5f, w * 0.06f) }, Color(0xFF5FB3E6))
        }
        Column(Modifier.weight(1f)) {
            Words(if (dying) "Your plants are dying!" else "Your garden is thirsty", bold(17 * k))
            Words(if (dying) "One new task brings life and guests back." else "Finish a new task before your guests leave.", plain(14 * k))
        }
        val button = RoundedCornerShape((15 * k).dp)
        Box(Modifier.raised(button, LessonTheme.primaryEdge, 4.dp).heightIn(min = (44 * k).dp).clip(button).background(LessonTheme.primary).tap(null, onWater).padding(horizontal = (14 * k).dp), contentAlignment = Alignment.Center) {
            Words("Water it", bold(16 * k, Color.White), Modifier.padding(vertical = (11 * k).dp))
        }
    }
}

@Composable
private fun Tray(model: MyGardenModel, k: Float) {
    val table = model.table
    Row(Modifier.fillMaxWidth().heightIn(min = (44 * k).dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy((8 * k).dp)) {
        Words(model.picked?.let { table.name(it) } ?: if (model.tray.isEmpty()) "Drag things to move them" else "Tap something to place it", bold(17 * k), Modifier.weight(1f), maxLines = 2)
        if (model.picked != null) for ((text, action) in listOf("Flip" to model::flip, "Put away" to model::putAway)) {
            val shape = RoundedCornerShape((14 * k).dp)
            Box(Modifier.heightIn(min = (44 * k).dp).clip(shape).background(Color.White).border(2.dp, outline, shape).clickable { SoundEffectManager.tapHaptic(); action() }.padding(horizontal = (14 * k).dp), contentAlignment = Alignment.Center) {
                Words(text, bold(15 * k), Modifier.padding(vertical = (12 * k).dp))
            }
        }
    }
    if (model.tray.isEmpty()) Box(Modifier.fillMaxWidth().height((124 * k).dp), contentAlignment = Alignment.Center) { Words("Everything is in your garden. Finish a task to get more.", plain(16 * k), align = TextAlign.Center) }
    else LazyRow(Modifier.fillMaxWidth().height((124 * k).dp), contentPadding = PaddingValues(top = 4.dp), horizontalArrangement = Arrangement.spacedBy((10 * k).dp)) {
        items(model.tray, key = { it }) { kind ->
            Column(Modifier.width((92 * k).dp).quiet { model.plant(kind) }, horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy((5 * k).dp)) {
                Box {
                    Box(Modifier.fillMaxWidth().height((84 * k).dp).background(leaf, RoundedCornerShape((20 * k).dp)).padding((7 * k).dp), contentAlignment = Alignment.Center) { Picture(model, kind) }
                    if (model.isNew(kind)) Words("New", bold(12 * k, Color.White), Modifier.align(Alignment.TopEnd).offset(2.dp, (-2).dp).background(LessonTheme.wrong, CircleShape).padding(horizontal = (7 * k).dp, vertical = (3 * k).dp))
                }
                Words(table.name(kind), bold(13 * k), align = TextAlign.Center, maxLines = 2)
            }
        }
    }
}

@Composable
private fun CardContent(model: MyGardenModel, card: MyGardenModel.Card, k: Float, again: (MyGardenTable.Task) -> Unit) {
    Row(horizontalArrangement = Arrangement.spacedBy((14 * k).dp)) {
        Box(Modifier.size((92 * k).dp).background(leaf, RoundedCornerShape((22 * k).dp)).padding((6 * k).dp), contentAlignment = Alignment.Center) { Picture(model, card.kind) }
        Column(Modifier.weight(1f).heightIn(min = (92 * k).dp), verticalArrangement = Arrangement.Center) {
            Words(model.table.name(card.kind), bold(24 * k))
            Words(card.text, plain(16 * k), Modifier.padding(top = (4 * k).dp))
        }
        CloseButton(k) { model.hideCard() }
    }
    card.task?.let { task ->
        val shape = RoundedCornerShape((16 * k).dp)
        Row(
            Modifier.padding(top = (10 * k).dp).fillMaxWidth().heightIn(min = (50 * k).dp).clip(shape).background(Color.White).border(BorderStroke(2.dp, outline), shape).tap(null) { again(task) }.padding(horizontal = (12 * k).dp, vertical = (8 * k).dp),
            verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy((10 * k).dp)
        ) {
            Box(Modifier.size((26 * k).dp).background(LessonTheme.primary, CircleShape), contentAlignment = Alignment.Center) { Icon(Icons.Filled.PlayArrow, null, Modifier.size((20 * k).dp), tint = Color.White) }
            Words(task.title, bold(16 * k), Modifier.weight(1f))
            Words(if (task.id.startsWith("lesson:")) "Replay" else if (MyGardenTable.tab(task.id) == MyGardenTable.Tab.Write) "Write" else "Play", bold(15 * k, LessonTheme.primaryEdge))
        }
    }
}

@Composable
private fun Week(now: MyGardenState, k: Float) {
    val n = now.tasksThisWeek
    val green = LessonTheme.correct
    Column(Modifier.fillMaxWidth().background(Color(0xFFE9F3DB), RoundedCornerShape((20 * k).dp)).padding((16 * k).dp), verticalArrangement = Arrangement.spacedBy((10 * k).dp)) {
        Words(if (n == 0) "No new tasks in the last 7 days" else "$n new ${if (n == 1) "task" else "tasks"} in the last 7 days", bold(18 * k))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            for (i in 0 until 7) {
                val done = (now.record.days[now.today - 6 + i] ?: 0) > 0
                Box(Modifier.border(3.dp, if (i == 6) green.copy(alpha = 0.35f) else Color.Transparent, CircleShape).padding(4.dp).size((34 * k).dp).background(if (done) green else Color.White, CircleShape).border(2.dp, if (done) green else Color(0xFFCBDCB4), CircleShape), contentAlignment = Alignment.Center) {
                    if (done) Icon(Icons.Filled.Check, null, Modifier.size((22 * k).dp), tint = Color.White)
                }
            }
        }
        val next = now.nextGuest
        Words(if (next == null) "Your garden is buzzing!" else "${next.week - n} more and " + if (next.kind == "hoopoe") "a rare bird may visit" else "new visitors will come", plain(16 * k, Color(0xFF4D6339)))
    }
}

@Composable
private fun Gift(model: MyGardenModel, k: Float) {
    val new = model.gift
    val table = model.table
    val task = model.state?.taskFor(new[0])
    val onlyFriends = new.all { MyGardenTable.placesItself(it) }
    Box(Modifier.fillMaxSize().background(Color(0x9E1C3A24)).quiet {}, contentAlignment = Alignment.Center) {
        Column(Modifier.padding(20.dp).widthIn(max = (360 * k).dp).background(cream, RoundedCornerShape((32 * k).dp)).padding((22 * k).dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Words(
                if (new.size > 1) "Look what you earned!" else if (task?.id?.startsWith("lesson:") == true && new[0] !in table.items) "A new plant for you!" else "Something for your garden!",
                bold(28 * k), align = TextAlign.Center
            )
            if (new.size == 1) task?.let { Words("You finished “${it.title}”.", plain(17 * k), Modifier.padding(top = (6 * k).dp), align = TextAlign.Center) }
            Row(Modifier.padding(vertical = (18 * k).dp), horizontalArrangement = Arrangement.spacedBy((12 * k).dp, Alignment.CenterHorizontally)) {
                for (kind in new.takeLast(3).reversed()) Column(Modifier.weight(1f, fill = false).widthIn(max = (150 * k).dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy((7 * k).dp)) {
                    Box(Modifier.fillMaxWidth().height((112 * k).dp).background(Color(0xFF93C178), RoundedCornerShape((24 * k).dp)).padding((8 * k).dp), contentAlignment = Alignment.Center) { Picture(model, kind) }
                    Words(table.name(kind), bold(15 * k), align = TextAlign.Center)
                }
            }
            if (new.size > 3) Words("and ${new.size - 3} more", bold(17 * k, soft), Modifier.padding(bottom = (14 * k).dp))
            val shape = RoundedCornerShape((20 * k).dp)
            Box(Modifier.raised(shape, LessonTheme.primaryEdge, 6.dp).fillMaxWidth().heightIn(min = (56 * k).dp).clip(shape).background(LessonTheme.primary).tap(null) { model.takeGift() }, contentAlignment = Alignment.Center) {
                Words(if (onlyFriends) "Say hello" else "Put in my garden", bold(20 * k, Color.White))
            }
            Spacer(Modifier.height(4.dp))
        }
    }
}

/** The movement that shows a guest or a pond friend at its best, and which picture of it */
internal val portraits = mapOf(
    "bee" to ("bee_fly" to 2), "bee2" to ("bee_fly" to 2), "blue" to ("butterfly_blue" to 3), "pink" to ("butterfly_pink" to 3), "yellow" to ("butterfly_yellow" to 3), "violet" to ("butterfly_violet" to 3),
    "bird" to ("bird_rest" to 0), "hoopoe" to ("hoopoe_rest" to 0), "squirrel" to ("squirrel_sit" to 0), "squirrel2" to ("squirrel_sit" to 0), "rabbit" to ("rabbit_sit" to 0), "ducks" to ("duck" to 0),
    "kitten" to ("kitten_sit" to 0), "koi" to ("koi_swim" to 1), "koi2" to ("koi2_swim" to 1), "frog" to ("frog_sit" to 0)
)

/** A thing or a guest on its own, for the tray and the cards */
@Composable
private fun Picture(model: MyGardenModel, kind: String) {
    val art = model.view?.art ?: return
    val picture = remember(art, kind) { portraits[kind]?.let { (name, step) -> art.steps(name).getOrNull(step) } ?: art.thing(kind) }
    if (picture != null) Image(picture.bitmap.asImageBitmap(), null, Modifier.fillMaxSize(), contentScale = ContentScale.Fit)
    else Canvas(Modifier.size(46.dp)) { for ((x, y, r) in listOf(Triple(0.3f, 0.35f, 0.13f), Triple(0.7f, 0.25f, 0.09f), Triple(0.62f, 0.72f, 0.15f))) drawCircle(Color(0xFFFFF6B0), size.width * r, Offset(size.width * x, size.height * y)) }
}

// ---- Edit profile: the same sheet as before, opened from the garden ----

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun EditProfile(navController: NavController, profileViewModel: ProfileViewModel, onClose: () -> Unit) {
    val child by profileViewModel.currentChildProfile.collectAsState()
    val parent by profileViewModel.parentAccountState.collectAsState()
    var name by remember { mutableStateOf(child?.childName.orEmpty()) }
    var age by remember { mutableStateOf(child?.age?.takeIf { it > 0 }) }
    var error by remember { mutableStateOf<String?>(null) }
    var gate by remember { mutableStateOf(false) }
    var confirm by remember { mutableStateOf(false) }

    // Writes the name and age that changed; the name must not be empty
    fun commit(): Boolean {
        val trimmed = name.trim()
        if (trimmed.isEmpty()) { error = "Please enter a name"; return false }
        val newName = trimmed.takeIf { it != child?.childName.orEmpty() }
        val newAge = age?.takeIf { it != child?.age }
        if (newName != null || newAge != null) profileViewModel.updateChildDetails(newName = newName, newAge = newAge)
        error = null
        return true
    }

    ModalBottomSheet(onDismissRequest = onClose, sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true), containerColor = Color.White) {
        EditProfileSheetContent(
            avatar = child?.avatar, name = name, onNameChange = { name = it.take(20); error = null }, nameError = error, age = age, onAgeChange = { age = it },
            canRemove = (parent?.profiles?.size ?: 0) > 1,
            onChangeBuddy = { if (commit()) { onClose(); navController.navigate("changeAvatar") } },
            onSave = { if (commit()) onClose() }, onClose = onClose, onRemove = { gate = true }, isTablet = LessonTheme.scale() > 1
        )
    }
    if (gate) ParentGate(onVerified = { gate = false; confirm = true }, onDismiss = { gate = false })
    if (confirm) com.alifba.alifba.ui_components.widgets.ConfirmSheet(
        title = "Remove ${child?.childName.orEmpty()}’s profile?",
        message = "This deletes their progress, garden and streak for good. It can’t be undone.",
        primaryTitle = "Keep this profile", destructiveTitle = "Yes, remove it",
        onPrimary = { confirm = false },
        onDestructive = { confirm = false; onClose(); profileViewModel.removeActiveChildProfile() },
        icon = { com.alifba.alifba.ui_components.widgets.ConfirmSheetIcon(imageVector = Icons.Outlined.Delete, tint = LessonTheme.wrongEdge, face = Color(0xFFFCEAEA)) }
    )
}
