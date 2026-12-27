package com.alifba.alifba.presenation.activities.kitchen

import android.app.Application
import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Kitchen
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Star
import com.alifba.alifba.presenation.activities.ScenePictures
import com.alifba.alifba.presenation.activities.scenes
import com.alifba.alifba.presenation.activities.safari.SafariCopy
import com.alifba.alifba.presenation.activities.safari.SafariConfirm
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.alifba.alifba.presenation.activities.CloseButton
import com.alifba.alifba.presenation.activities.activityInk
import com.alifba.alifba.presenation.activities.journey.JourneyAchievements
import com.alifba.alifba.presenation.activities.journey.JourneyAudio
import com.alifba.alifba.presenation.activities.journey.JOURNEY_FORMAT
import com.alifba.alifba.presenation.activities.journey.JourneyEffect
import com.alifba.alifba.presenation.activities.journey.JourneyPlayerScreen
import com.alifba.alifba.presenation.activities.journey.JourneyProgress
import com.alifba.alifba.presenation.activities.journey.JourneySounds
import com.alifba.alifba.presenation.activities.journey.KitchenScenePlaceholder
import com.alifba.alifba.presenation.activities.journey.LocalJourneyRun
import com.alifba.alifba.presenation.activities.journey.SpriteImages
import com.alifba.alifba.presenation.activities.safari.GardenStore
import com.alifba.alifba.presenation.activities.safari.RoundIcon
import com.alifba.alifba.presenation.activities.safari.SafariBadge
import com.alifba.alifba.presenation.activities.safari.ZooArt
import com.alifba.alifba.presenation.activities.safari.gardenTeal
import com.alifba.alifba.presenation.activities.safari.safariBlue
import com.alifba.alifba.presenation.activities.safari.safariGold
import com.alifba.alifba.presenation.activities.safari.safariGreen
import com.alifba.alifba.presenation.activities.safari.storageFileUrl
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import androidx.compose.material.icons.rounded.SoupKitchen
import com.alifba.alifba.presenation.activities.safari.CardTheme

private val kitchenCream = Color(0xFFFFF7EA)
private val kitchenSubtle = Color(0xFF7A8499)

/** What the kitchen is running in the player: the rules, or one recipe */
private sealed interface KitchenRun {
    data class Rules(val withIntro: Boolean) : KitchenRun
    data class Recipe(val id: String) : KitchenRun
}

/**
 * The Sunnah kitchen: a cosy kitchen with the recipe book open on it. The first time, the intro and
 * the kitchen rules play; after that the rules are a button away. Every recipe is open from the
 * start. A recipe plays in the journeys' player, then comes back here with its card ticked; cooking
 * 4, 8 and 12 gives a badge. The pantry shows what the child grew in the Sunnah garden.
 */
@Composable
fun KitchenScreen(activityId: String, alifbaFont: FontFamily, isTablet: Boolean, onClose: () -> Unit) {
    val context = LocalContext.current
    val store = remember { KitchenStore(context) }
    val scope = rememberCoroutineScope()
    var kitchen by remember { mutableStateOf<Kitchen?>(null) }
    var failed by remember { mutableStateOf(false) }
    var needsUpdate by remember { mutableStateOf(false) }
    var progress by remember { mutableStateOf(KitchenProgress()) }
    var harvest by remember { mutableStateOf<Set<String>>(emptySet()) }
    var run by remember { mutableStateOf<KitchenRun?>(null) }
    var pantryOpen by remember { mutableStateOf(false) }
    /** The recipe just cooked: its card celebrates when the book comes back */
    var justCooked by remember { mutableStateOf("") }
    /** Badges earned and not yet shown */
    var celebrate by remember { mutableStateOf<List<String>>(emptyList()) }
    /** The recipes someone has knocked for on this visit: once each */
    var knocked by remember { mutableStateOf<Set<String>>(emptySet()) }
    var askRestart by remember { mutableStateOf(false) }
    SpriteImages.init(context)

    LaunchedEffect(activityId) {
        val data = try {
            FirebaseFirestore.getInstance().collection("activities").document(activityId).get().await().data
        } catch (e: Exception) {
            null
        }
        // Content that needs a newer build than this one asks for the update in place of breaking
        if (((data?.get("format") as? Number)?.toInt() ?: 1) > JOURNEY_FORMAT) { needsUpdate = true; failed = true; return@LaunchedEffect }
        val loaded = data?.let { Kitchen.fromFirestore(activityId, it) }
        if (loaded == null) { failed = true; return@LaunchedEffect }
        // The counter (and the kitchen, for the rules) first, behind the spinner; then the recipes' other rooms
        fun file(path: String) = storageFileUrl(if (path.startsWith("activities/")) path else loaded.storagePath + path)
        ScenePictures.ready(context, listOf(file(KITCHEN_COUNTER_SCENE), file(KITCHEN_HOME_SCENE)))
        ScenePictures.fetchAhead(context, loaded.recipes.flatMap { loaded.recipeJourney(it, fullDua = true).scenes() }.map(::file))
        progress = store.load(activityId)
        harvest = runCatching { GardenStore(context).load(GARDEN_ID).harvest }.getOrDefault(emptySet())
        kitchen = loaded
        // The first time: the intro, then the rules
        if (!progress.rulesDone && loaded.rules != null) run = KitchenRun.Rules(withIntro = true)
    }

    val audio = remember(kitchen) { kitchen?.let { kk -> JourneyAudio(context, scope, kk.storagePath, kk.version) { storageFileUrl(kk.storagePath + it) } } }
    DisposableEffect(audio) { onDispose { audio?.stop() } }

    fun save(next: KitchenProgress) {
        progress = next
        scope.launch { store.save(activityId, next) }
    }

    val k = kitchen
    val current = run
    if (k != null && current != null) {
        val journeyRun = remember(current) {
            when (current) {
                is KitchenRun.Rules -> k.rulesJourney(current.withIntro)?.let { journey ->
                    LocalJourneyRun("${k.id}-rules-${System.nanoTime()}", journey, JourneyProgress(), onProgress = {}, onCompleted = {
                        if (!progress.rulesDone) save(progress.copy(rulesDone = true))
                    })
                }
                is KitchenRun.Recipe -> k.recipes.firstOrNull { it.id == current.id }?.let { recipe ->
                    val fullDua = progress.cooked.count { it != recipe.id } < FULL_DUA_RECIPES
                    val resume = if (progress.currentRecipe == recipe.id) JourneyProgress(resumeStop = recipe.id, resumeStep = progress.currentStep) else JourneyProgress()
                    LocalJourneyRun("${k.id}-${recipe.id}-${System.nanoTime()}", k.recipeJourney(recipe, fullDua), resume,
                        onProgress = { p ->
                            // Where the recipe is, to carry on from; cleared once it is finished
                            if (p.resumeStop.isNotEmpty()) save(progress.copy(currentRecipe = p.resumeStop, currentStep = p.resumeStep))
                        },
                        onCompleted = {
                            val cooked = (progress.cooked + recipe.id).distinct()
                            val earned = k.badgesFor(cooked.size).filter { it !in progress.badges }
                            save(progress.copy(cooked = cooked, badges = progress.badges + earned, currentRecipe = "", currentStep = ""))
                            justCooked = recipe.id
                            celebrate = celebrate + earned
                            if (earned.isNotEmpty()) scope.launch { (context.applicationContext as? Application)?.let { JourneyAchievements(it).award(earned, k.title) } }
                        })
                }
            }
        }
        if (journeyRun != null) {
            JourneyPlayerScreen(activityId = journeyRun.key, alifbaFont = alifbaFont, onClose = {
                // Closing the first rules before they are done still lets the child into the kitchen
                if (current is KitchenRun.Rules && !progress.rulesDone) save(progress.copy(rulesDone = true))
                run = null
            }, local = journeyRun)
            return
        }
        run = null
    }

    BackHandler { if (askRestart) askRestart = false else if (pantryOpen) pantryOpen = false else onClose() }

    Box(Modifier.fillMaxSize().background(kitchenCream)) {
        // The drawn kitchen only stands behind the kitchen itself: while it loads, a plain warm wall and the spinner
        if (k != null) {
            KitchenScenePlaceholder()
            val density = LocalDensity.current
            val direction = androidx.compose.ui.platform.LocalLayoutDirection.current
            val topClear = with(density) { WindowInsets.safeDrawing.getTop(this).toDp() } + if (isTablet) 76.dp else 62.dp
            val sideClear = with(density) { maxOf(WindowInsets.safeDrawing.getLeft(this, direction), WindowInsets.safeDrawing.getRight(this, direction)).toDp() }
            KitchenHome(
                kitchen = k, progress = progress, justCooked = justCooked, topClear = topClear, sideClear = sideClear, isTablet = isTablet, alifbaFont = alifbaFont,
                knocked = knocked, catAwake = celebrate.isNotEmpty(),
                onKnocked = { knocked = knocked + it },
                onSay = { clips -> clips.filter { it.isNotEmpty() }.takeIf { it.isNotEmpty() }?.let { audio?.play(it) } },
                onOpen = { id -> audio?.stop(); justCooked = ""; run = KitchenRun.Recipe(id) }
            )
        }

        when {
            failed -> Text(if (needsUpdate) KitchenCopy.NEEDS_UPDATE else KitchenCopy.UNAVAILABLE, fontFamily = alifbaFont, fontWeight = FontWeight.Bold, fontSize = 20.sp, color = activityInk, modifier = Modifier.align(Alignment.Center))
            k == null -> CircularProgressIndicator(color = activityInk, modifier = Modifier.align(Alignment.Center))
            else -> Column(Modifier.fillMaxSize()) {
                // Top bar: back, the title and the count, the pantry, the rules, close
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth().windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Top + WindowInsetsSides.End)).padding(start = 12.dp, end = 16.dp, top = 10.dp)
                ) {
                    RoundIcon(isTablet, "Back", { Icon(Icons.AutoMirrored.Rounded.ArrowBack, null, tint = activityInk, modifier = Modifier.size(if (isTablet) 30.dp else 24.dp)) }) { onClose() }
                    Spacer(Modifier.width(10.dp))
                    Text(k.title, fontFamily = alifbaFont, fontWeight = FontWeight.Bold, fontSize = 18.sp, color = activityInk, maxLines = 1,
                        modifier = Modifier.shadow(3.dp, CircleShape).background(Color.White, CircleShape).padding(horizontal = 14.dp, vertical = 7.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(KitchenCopy.cooked(progress.cooked.count { id -> k.recipes.any { it.id == id } }, k.recipes.size), fontFamily = alifbaFont, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Color.White, maxLines = 1,
                        modifier = Modifier.shadow(3.dp, CircleShape).background(safariGold, CircleShape).padding(horizontal = 14.dp, vertical = 7.dp))
                    Spacer(Modifier.weight(1f))
                    PillButton(KitchenCopy.PANTRY, alifbaFont) { pantryOpen = true }
                    Spacer(Modifier.width(8.dp))
                    if (k.rules != null) {
                        PillButton(KitchenCopy.RULES, alifbaFont) { run = KitchenRun.Rules(withIntro = false) }
                        Spacer(Modifier.width(8.dp))
                    }
                    RoundIcon(isTablet, SafariCopy.RESTART, { Icon(Icons.Rounded.Replay, null, tint = activityInk, modifier = Modifier.size(if (isTablet) 30.dp else 24.dp)) }) { askRestart = true }
                    Spacer(Modifier.width(8.dp))
                    CloseButton(isTablet = isTablet, onClose = onClose)
                }
            }
        }

        // The kitchen's own bar has the close button; until it is in, one stands here
        if (k == null) CloseButton(
            isTablet = isTablet, onClose = onClose,
            modifier = Modifier.align(Alignment.TopEnd).windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Top + WindowInsetsSides.End)).padding(end = 16.dp, top = 10.dp)
        )

        if (k != null && pantryOpen) PantryPanel(k, harvest, alifbaFont) { pantryOpen = false }
        // Start again, as in the garden: the shelf empties, the dish under way is forgotten and the
        // welcome and the rules play again. The badges stay.
        if (k != null && askRestart) SafariConfirm(alifbaFont, onKeep = { askRestart = false }, body = KitchenCopy.RESTART_BODY, icon = Icons.Rounded.SoupKitchen, theme = CardTheme.KITCHEN) {
            askRestart = false
            audio?.stop()
            justCooked = ""
            knocked = emptySet()
            save(progress.copy(rulesDone = false, cooked = emptyList(), currentRecipe = "", currentStep = ""))
            run = if (k.rules != null) KitchenRun.Rules(withIntro = true) else null
        }
        if (k != null) celebrate.firstOrNull()?.let { badgeId ->
            // The badge waits for the recipe card's own moment
            var ready by remember(badgeId) { mutableStateOf(false) }
            LaunchedEffect(badgeId) { delay(900); ready = true }
            if (ready) SafariBadge(badgeId, k.badgeLabel(badgeId), alifbaFont) { celebrate = celebrate.drop(1) }
        }
    }
}

@Composable
private fun PillButton(text: String, alifbaFont: FontFamily, onClick: () -> Unit) {
    Text(
        text, fontFamily = alifbaFont, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = activityInk, maxLines = 1,
        modifier = Modifier.shadow(3.dp, CircleShape).clip(CircleShape).background(Color.White)
            .clickable { JourneySounds.play(JourneyEffect.Click); onClick() }
            .padding(horizontal = 14.dp, vertical = 9.dp)
    )
}

/** A recipe in the book: its picture, title and subtitle, where it is from, and a gold tick once it has been cooked. */
@Composable
internal fun RecipeCard(recipe: KitchenRecipe, cooked: Boolean, underWay: Boolean, fresh: Boolean, isTablet: Boolean, alifbaFont: FontFamily, onOpen: () -> Unit) {
    val pop = remember(recipe.id) { Animatable(1f) }
    LaunchedEffect(fresh) {
        if (!fresh) return@LaunchedEffect
        delay(350)
        JourneySounds.play(JourneyEffect.Sparkle)
        pop.snapTo(1.18f)
        pop.animateTo(1f, spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessLow))
    }
    val shape = RoundedCornerShape(22.dp)
    val width = if (isTablet) 210.dp else 168.dp
    Box(Modifier.width(width).scale(pop.value)) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .fillMaxWidth()
                .shadow(6.dp, shape)
                .clip(shape)
                .background(Color.White)
                .then(if (fresh) Modifier.border(3.dp, safariGold, shape) else Modifier)
                .clickable { JourneySounds.play(JourneyEffect.Click); onOpen() }
                .padding(10.dp)
        ) {
            Box(Modifier.fillMaxWidth().aspectRatio(1.25f).clip(RoundedCornerShape(16.dp)).background(kitchenCream), contentAlignment = Alignment.Center) {
                ZooArt(recipe.card, Modifier.fillMaxSize())
            }
            Spacer(Modifier.height(8.dp))
            Text(recipe.title, fontFamily = alifbaFont, fontWeight = FontWeight.Bold, fontSize = 16.sp, lineHeight = 19.sp, color = activityInk, textAlign = TextAlign.Center, maxLines = 2, overflow = TextOverflow.Ellipsis,
                modifier = Modifier.heightIn(min = 38.dp))
            Text(recipe.subtitle, fontFamily = alifbaFont, fontSize = 13.sp, lineHeight = 16.sp, color = kitchenSubtle, textAlign = TextAlign.Center, maxLines = 2, overflow = TextOverflow.Ellipsis,
                modifier = Modifier.heightIn(min = 32.dp))
            Spacer(Modifier.height(6.dp))
            val quran = recipe.source == "quran"
            Text(if (quran) KitchenCopy.QURAN else KitchenCopy.HADITH, fontFamily = alifbaFont, fontWeight = FontWeight.Bold, fontSize = 12.sp, color = Color.White, maxLines = 1,
                modifier = Modifier.background(if (quran) safariBlue else gardenTeal, CircleShape).padding(horizontal = 12.dp, vertical = 3.dp))
        }
        // The recipe's number, and a gold tick once cooked
        Text("${recipe.order}", fontFamily = alifbaFont, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = activityInk,
            modifier = Modifier.align(Alignment.TopStart).padding(start = 16.dp, top = 16.dp).background(Color.White.copy(alpha = 0.9f), CircleShape).padding(horizontal = 8.dp, vertical = 2.dp))
        if (cooked) Box(
            Modifier.align(Alignment.TopEnd).padding(top = 6.dp, end = 6.dp).size(34.dp).shadow(4.dp, CircleShape).background(safariGold, CircleShape).border(2.dp, Color.White, CircleShape),
            contentAlignment = Alignment.Center
        ) { Icon(Icons.Rounded.Check, contentDescription = "Cooked", tint = Color.White, modifier = Modifier.size(22.dp)) }
        else if (underWay) Text(KitchenCopy.CARRY_ON, fontFamily = alifbaFont, fontWeight = FontWeight.Bold, fontSize = 11.sp, color = Color.White, maxLines = 1,
            modifier = Modifier.align(Alignment.TopEnd).padding(top = 14.dp, end = 14.dp).background(safariBlue, CircleShape).padding(horizontal = 8.dp, vertical = 2.dp))
    }
}

/**
 * The pantry: everything the recipes use, made like the other cards: the title and a note on the kitchen's coloured
 * band with the dark X, and the things on cream tiles ringed in the kitchen's colour. What the child grew in the
 * Sunnah garden has a green star. It grows in from the middle and shrinks away. iOS: PantryPanel.
 */
@Composable
private fun PantryPanel(kitchen: Kitchen, harvest: Set<String>, alifbaFont: FontFamily, onClose: () -> Unit) {
    val theme = CardTheme.KITCHEN
    val scope = rememberCoroutineScope()
    val shown = remember { Animatable(0f) }
    var leaving by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { shown.animateTo(1f, spring(dampingRatio = 0.72f, stiffness = 380f)) }
    fun leave() {
        if (leaving) return
        leaving = true
        scope.launch { shown.animateTo(0f, tween(200)); onClose() }
    }
    Box(
        Modifier.fillMaxSize().background(activityInk.copy(alpha = 0.6f * shown.value.coerceIn(0f, 1f)))
            .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) { leave() },
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 680.dp)
                .fillMaxWidth(0.86f)
                .fillMaxSize(0.86f)
                .graphicsLayer {
                    val k = shown.value
                    scaleX = 0.35f + 0.65f * k
                    scaleY = 0.35f + 0.65f * k
                    alpha = k.coerceIn(0f, 1f)
                }
                .shadow(12.dp, RoundedCornerShape(24.dp))
                .clip(RoundedCornerShape(24.dp))
                .background(Color.White)
                .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) {}
        ) {
            // The title and its note on the kitchen's band, and the X
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth().heightIn(min = 58.dp).background(theme.header).padding(start = 18.dp, end = 10.dp, top = 8.dp, bottom = 8.dp)
            ) {
                Icon(Icons.Rounded.Kitchen, contentDescription = null, tint = theme.ink, modifier = Modifier.size(24.dp))
                Spacer(Modifier.width(8.dp))
                Text(KitchenCopy.PANTRY, fontFamily = alifbaFont, fontWeight = FontWeight.Bold, fontSize = 20.sp, color = theme.ink)
                Spacer(Modifier.width(10.dp))
                Text(KitchenCopy.PANTRY_NOTE, fontFamily = alifbaFont, fontSize = 13.sp, color = theme.ink.copy(alpha = 0.8f), modifier = Modifier.weight(1f), maxLines = 2)
                Spacer(Modifier.width(8.dp))
                Box(
                    Modifier.size(36.dp).clip(CircleShape).background(activityInk)
                        .clickable(onClickLabel = SafariCopy.CLOSE) { JourneySounds.play(JourneyEffect.Click); leave() },
                    contentAlignment = Alignment.Center
                ) { Icon(Icons.Rounded.Close, contentDescription = SafariCopy.CLOSE, tint = Color.White, modifier = Modifier.size(20.dp)) }
            }
            LazyVerticalGrid(
                columns = GridCells.Adaptive(96.dp), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth().padding(start = 14.dp, end = 14.dp, top = 12.dp, bottom = 12.dp)
            ) {
                items(kitchen.pantry, key = { it.id }) { item ->
                    val grown = item.harvest.isNotEmpty() && item.harvest in harvest
                    Box {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.fillMaxWidth().background(kitchenCream, RoundedCornerShape(16.dp)).border(2.dp, theme.ring, RoundedCornerShape(16.dp)).padding(6.dp)
                        ) {
                            ZooArt(item.sprite, Modifier.size(64.dp))
                            Text(item.label, fontFamily = alifbaFont, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = activityInk, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            if (grown) Text(KitchenCopy.GROWN, fontFamily = alifbaFont, fontWeight = FontWeight.Bold, fontSize = 10.sp, color = safariGreen, maxLines = 1)
                        }
                        if (grown) Box(
                            Modifier.align(Alignment.TopEnd).padding(4.dp).size(24.dp).background(safariGreen, CircleShape).border(2.dp, Color.White, CircleShape),
                            contentAlignment = Alignment.Center
                        ) { Icon(Icons.Rounded.Star, contentDescription = KitchenCopy.GROWN, tint = Color.White, modifier = Modifier.size(15.dp)) }
                    }
                }
            }
        }
    }
}
