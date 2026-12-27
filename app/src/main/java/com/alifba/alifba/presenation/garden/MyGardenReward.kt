package com.alifba.alifba.presenation.garden

import android.content.res.Configuration
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.alifba.alifba.ui_components.widgets.BadgeRays
import com.alifba.alifba.ui_components.widgets.LessonTheme
import com.alifba.alifba.ui_components.widgets.buttons.SoundEffectManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/*
 * What a finished task has just given the child's garden, and the moment that shows it: after a lesson on the Learn
 * tab (in place of the old badge screen), on a game's end card, after a colouring page, and, in place of a stamp's
 * picture, in the activities. iOS: MyGardenReward.swift.
 */

/** News from the garden, from the moment a task is counted until the child has seen it. Only touched on the main thread. */
object MyGardenNews {
    /**
     * [id]: the task, "lesson:101" or "game:memory-hajj". [kinds]: what it gave, its own thing first, then any
     * the garden had missed. [guest]: one it brought. [saved]: it saved a thirsty garden.
     */
    data class Item(val id: String, val title: String, val kinds: List<String>, val guest: String?, val saved: Boolean)

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    var items by mutableStateOf<List<Item>>(emptyList()); private set
    /** A finished lesson is still being counted */
    var waiting by mutableStateOf(false); private set
    /** "Put in my garden" was pressed: the garden goes straight to placing it */
    var placeNow = false
    private var waitEnds: Job? = null

    val lesson get() = items.firstOrNull { it.id.startsWith("lesson:") }

    /**
     * A lesson has just been finished. Whatever comes after it on the Learn tab waits for the news, but not for long:
     * without internet there may be none.
     */
    fun expectLesson() {
        scope.launch {
            waiting = true
            waitEnds?.cancel()
            waitEnds = scope.launch { delay(6000); waiting = false }
        }
    }

    fun arrived(item: Item?, id: String) {
        scope.launch {
            if (item != null && items.none { it.id == item.id }) items = items + item
            if (id.startsWith("lesson:")) waiting = false
        }
    }

    fun seen(id: String) { items = items.filter { it.id != id } }

    /** The garden itself shows everything new */
    fun gardenOpened() { items = emptyList(); placeNow = false }

    /** What a stamp gives. [have]: the stamps the child has now, this one too, for a thing that takes any two of them. */
    fun gift(stamp: String, have: Set<String> = emptySet(), table: MyGardenTable = MyGardenKeeper.table): String? =
        (table.tasks.firstOrNull { it.id == "stamp:$stamp" } ?: table.tasks.firstOrNull { t -> stamp in t.of && t.of.count { it in have } == t.need })?.kind

    /** What a stamp newer than this app has just given: known a moment after it is earned, once it has been counted */
    fun newGift(stamp: String): String? = items.firstOrNull { it.id == "stamp:$stamp" && MyGardenKeeper.table.isNewPlay(it.id) }?.kinds?.firstOrNull()

    /** The badges to show from those just earned. One that gives nothing isn't shown right before another that does. */
    fun toShow(new: List<String>, have: Set<String>, table: MyGardenTable = MyGardenKeeper.table): List<String> = new.filterIndexed { i, id ->
        val later = new.drop(i + 1)
        fun gives(stamp: String, have: Set<String>) = gift(stamp, have, table) != null || table.isNewPlay("stamp:$stamp")
        gives(id, have - later.toSet()) || later.none { gives(it, have) }
    }

    /** What changed in the garden between [before] and [after], because of [id] */
    fun between(id: String, before: MyGardenState, after: MyGardenState): Item? {
        val task = after.task(id) ?: return null
        val kinds = after.owned - before.owned.toSet()
        val guests = after.guests - before.guests.toSet()
        val saved = after.record.rain && !before.record.rain
        if (kinds.isEmpty() && !(saved && task.kind in after.owned)) return null
        // Its own thing first; after a replay that saves the garden there is only that
        val mine = if (task.kind in kinds || kinds.isEmpty()) listOf(task.kind) else emptyList()
        return Item(id, task.title, mine + (kinds - task.kind), if ("ducks" in guests) "ducks" else guests.lastOrNull(), saved)
    }
}

private val soft = Color(0xFF6D6A63)
const val FOR_GARDEN = "New for your garden!"

/** A garden thing on its own, outside the garden */
@Composable
fun GardenThingPicture(kind: String, modifier: Modifier = Modifier) =
    AsyncImage("file:///android_asset/garden/garden_${portraits[kind]?.let { "${it.first}_${it.second}" } ?: kind}.webp", null, modifier, contentScale = ContentScale.Fit)

/** The card that shows it. [onPlace] is null in the activities, where the child carries on playing. */
@Composable
fun GardenRewardCard(item: MyGardenNews.Item, onPlace: (() -> Unit)? = null, onDone: () -> Unit) {
    val k = LessonTheme.scale()
    val screen = LocalConfiguration.current
    // A phone on its side: the picture goes next to the words
    val wide = screen.orientation == Configuration.ORIENTATION_LANDSCAPE && screen.screenHeightDp < 520
    val shown = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        MyGardenSounds.gift()
        SoundEffectManager.tapHaptic()
        shown.animateTo(1f, spring(dampingRatio = 0.7f, stiffness = 320f))
    }
    Box(
        Modifier.fillMaxSize().background(Color(0xA81C3A24)).clickable(remember { MutableInteractionSource() }, null) {}.windowInsetsPadding(WindowInsets.safeDrawing).padding(16.dp),
        contentAlignment = Alignment.Center
    ) {
        val card = Modifier
            .graphicsLayer { scaleX = 0.8f + 0.2f * shown.value; scaleY = scaleX; alpha = shown.value.coerceIn(0f, 1f) }
            .widthIn(max = if (wide) 560.dp else (370 * k).dp).background(Color(0xFFFFF8ED), RoundedCornerShape((32 * k).dp)).padding((22 * k).dp)
        if (wide) Row(card, verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(18.dp)) {
            Things(item, true, k)
            Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(14.dp)) { Words(item, k); Buttons(item, true, k, onPlace, onDone) }
        } else Column(card.verticalScroll(rememberScrollState()), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy((14 * k).dp)) {
            Words(item, k)
            Things(item, false, k)
            Buttons(item, false, k, onPlace, onDone)
        }
    }
}

@Composable
private fun Words(item: MyGardenNews.Item, k: Float) {
    val title = if (item.kinds.size > 1) "Look what you earned!" else if (item.id.startsWith("lesson:") && item.kinds.first() !in MyGardenKeeper.table.items) "A new plant for you!" else FOR_GARDEN
    val note = when {
        item.saved -> "You saved your garden! The rain is on its way."
        item.guest != null -> "A ${MyGardenKeeper.table.name(item.guest).lowercase()} came to visit, too!"
        else -> "You finished “${item.title}”."
    }
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(title, style = LessonTheme.answer().copy(fontSize = (28 * k).sp, lineHeight = (33 * k).sp), textAlign = TextAlign.Center)
        Text(note, Modifier.padding(top = (5 * k).dp), style = LessonTheme.story().copy(fontSize = (17 * k).sp, lineHeight = (22 * k).sp, color = soft), textAlign = TextAlign.Center)
    }
}

@Composable
private fun Things(item: MyGardenNews.Item, wide: Boolean, k: Float) {
    val many = item.kinds.size > 1
    val side: Dp = if (many) (if (wide) 84 else (100 * k).toInt()).dp else if (wide) 150.dp else (176 * k).dp
    // It grows up from the ground
    val grown = remember { Animatable(0.05f) }
    LaunchedEffect(Unit) { delay(200); grown.animateTo(1f, spring(dampingRatio = 0.55f, stiffness = 160f)) }
    Row(horizontalArrangement = Arrangement.spacedBy((6 * k).dp, Alignment.CenterHorizontally)) {
        for (kind in item.kinds.take(3)) Column(Modifier.widthIn(max = side * 1.1f), horizontalAlignment = Alignment.CenterHorizontally) {
            Box(Modifier.size(side), contentAlignment = Alignment.Center) {
                BadgeRays(Modifier.requiredSize(side * 1.3f))
                GardenThingPicture(kind, Modifier.size(side * 0.86f).graphicsLayer { scaleX = grown.value; scaleY = grown.value; transformOrigin = TransformOrigin(0.5f, 1f) })
            }
            Text(MyGardenKeeper.table.name(kind), Modifier.padding(top = 4.dp), style = LessonTheme.answer().copy(fontSize = ((if (many) 15 else 20) * k).sp, lineHeight = (24 * k).sp), textAlign = TextAlign.Center)
        }
    }
}

@Composable
private fun Buttons(item: MyGardenNews.Item, wide: Boolean, k: Float, onPlace: (() -> Unit)?, onDone: () -> Unit) {
    val shape = RoundedCornerShape((20 * k).dp)
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            Modifier.drawBehind { drawRoundRect(LessonTheme.primaryEdge, topLeft = Offset(0f, 6.dp.toPx()), size = size, cornerRadius = CornerRadius((20 * k).dp.toPx())) }
                .fillMaxWidth().heightIn(min = ((if (wide) 48 else 56) * k).dp).clip(shape).background(LessonTheme.primary)
                .clickable { SoundEffectManager.playClickSound(); (onPlace ?: onDone)() },
            contentAlignment = Alignment.Center
        ) { Text(if (onPlace == null) "Yay!" else if (item.kinds.all { MyGardenTable.placesItself(it) }) "Say hello" else "Put in my garden", style = LessonTheme.answer().copy(fontSize = (20 * k).sp, color = Color.White)) }
        Spacer(Modifier.height(8.dp))
        if (onPlace != null) Box(
            Modifier.fillMaxWidth().heightIn(min = (44 * k).dp).clip(shape).clickable { SoundEffectManager.playClickSound(); onDone() }, contentAlignment = Alignment.Center
        ) { Text("Later", style = LessonTheme.answer().copy(fontSize = (18 * k).sp, color = soft)) }
    }
}

/** On a game's end card: the thing it gave, the first time it is finished */
@Composable
fun GardenRewardRow(task: String) {
    var item by remember { mutableStateOf<MyGardenNews.Item?>(null) }
    val new = MyGardenNews.items.firstOrNull { it.id == task }
    LaunchedEffect(new) { if (new != null && item == null) { item = new; MyGardenSounds.gift(); MyGardenNews.seen(task) } }
    AnimatedVisibility(item != null, enter = fadeIn() + scaleIn(spring(dampingRatio = 0.6f, stiffness = 300f), initialScale = 0.6f)) {
        val shown = item ?: return@AnimatedVisibility
        Row(
            Modifier.padding(end = 10.dp).background(Color(0xFFDDEFC8), RoundedCornerShape(16.dp)).padding(start = 6.dp, end = 12.dp, top = 3.dp, bottom = 3.dp),
            verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            GardenThingPicture(shown.kinds.first(), Modifier.size(44.dp))
            Column {
                Text("For your garden", style = LessonTheme.story().copy(fontSize = 13.sp, lineHeight = 16.sp, color = Color(0xFF4D6339)))
                Text(shown.kinds.joinToString(" and ") { MyGardenKeeper.table.name(it) }, style = LessonTheme.answer().copy(fontSize = 16.sp, lineHeight = 19.sp), maxLines = 2)
            }
        }
    }
}

/** Shows what a colouring book gave, once [ready] (the picture has landed in the album) */
@Composable
fun GardenColouringReward(book: String, ready: Boolean) {
    val item = MyGardenNews.items.firstOrNull { it.id == "colouring:$book" }
    if (ready && item != null) GardenRewardCard(item) { MyGardenNews.seen(item.id) }
}
