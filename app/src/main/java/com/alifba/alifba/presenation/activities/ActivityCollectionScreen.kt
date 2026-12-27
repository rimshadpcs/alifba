package com.alifba.alifba.presenation.activities

import android.app.Application
import android.content.Context
import android.content.pm.ActivityInfo
import android.net.Uri
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.ui.graphics.drawscope.rotate
import kotlinx.coroutines.delay
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.MoreHoriz
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.compose.ui.layout.ContentScale
import coil.compose.AsyncImage
import coil.decode.SvgDecoder
import coil.request.ImageRequest
import com.alifba.alifba.presenation.SubscriptionViewModel
import com.alifba.alifba.presenation.activities.journey.JourneyAchievements
import com.alifba.alifba.presenation.activities.journey.JourneyProgressStore
import com.alifba.alifba.presenation.paywall.Paywall
import com.alifba.alifba.presenation.paywall.PaywallVariant
import com.alifba.alifba.ui_components.widgets.buttons.SoundEffectManager
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await
import kotlin.math.PI
import kotlin.math.sin
import com.alifba.alifba.ui_components.widgets.BadgeRays
import androidx.compose.foundation.layout.requiredSize

// A collection: several journeys ("chapters") played in order, each giving a badge, with one
// final badge for all of them. activities/{collectionId} lists the chapters; each chapter is its
// own journey at activities/{chapterId}. iOS mirrors this file in ActivityCollectionScreen.swift.

/** One chapter of a collection, as the collection's document lists it. */
data class CollectionChapter(
    val id: String,
    val order: Int,
    val title: String,
    val subtitle: String,
    val count: Int,
    val premium: Boolean,
    val badgeId: String,
    val badgeLabel: String,
    /** The card's picture, as a download address. Empty when the chapter has none. */
    val cardArt: String = ""
)

data class ActivityCollection(
    val id: String,
    val title: String,
    val intro: String,
    /** What a chapter's count is a count of: "prophets". "stops" when the content doesn't say. */
    val countLabel: String,
    val finalBadgeId: String,
    val finalBadgeLabel: String,
    val chapters: List<CollectionChapter>
) {
    companion object {
        /** Null when the document isn't a collection or has no chapters. */
        fun fromFirestore(id: String, data: Map<String, Any?>): ActivityCollection? {
            if (data["type"] != "collection") return null
            val chapters = (data["chapters"] as? List<*>).orEmpty().mapNotNull { raw ->
                val m = raw as? Map<*, *> ?: return@mapNotNull null
                val chapterId = m["id"] as? String ?: return@mapNotNull null
                val badge = m["badge"] as? Map<*, *>
                CollectionChapter(
                    id = chapterId,
                    order = (m["order"] as? Number)?.toInt() ?: 0,
                    title = m["title"] as? String ?: "",
                    subtitle = m["subtitle"] as? String ?: "",
                    count = (m["count"] as? Number)?.toInt() ?: 0,
                    premium = m["premium"] == true,
                    badgeId = badge?.get("id") as? String ?: "",
                    badgeLabel = badge?.get("label") as? String ?: "",
                    cardArt = (m["cardArt"] as? String)?.takeIf { it.isNotBlank() }?.let(::storageFileUrl).orEmpty()
                )
            }.sortedBy { it.order }
            if (chapters.isEmpty()) return null
            val finalBadge = data["finalBadge"] as? Map<*, *>
            return ActivityCollection(
                id = id,
                title = data["title"] as? String ?: "",
                intro = data["intro"] as? String ?: "",
                countLabel = data["countLabel"] as? String ?: "stops",
                finalBadgeId = finalBadge?.get("id") as? String ?: "",
                finalBadgeLabel = finalBadge?.get("label") as? String ?: "",
                chapters = chapters
            )
        }
    }
}

enum class ChapterState { Done, Current, Locked, ComingSoon }

/**
 * Each chapter's state, in order. A chapter whose journey isn't in [existing] yet is coming soon;
 * one whose badge is in [earned] is done; the first other one is the current chapter, as long as
 * every chapter before it is done; the rest are locked. The same rule on iOS.
 */
fun chapterStates(chapters: List<CollectionChapter>, existing: Set<String>, earned: Set<String>): List<ChapterState> {
    var open = true
    return chapters.map { chapter ->
        when {
            chapter.id !in existing -> { open = false; ChapterState.ComingSoon }
            chapter.badgeId in earned -> ChapterState.Done
            open -> { open = false; ChapterState.Current }
            else -> ChapterState.Locked
        }
    }
}

/** Everything the chapter screen shows. */
class CollectionLoaded(
    val collection: ActivityCollection,
    val states: List<ChapterState>,
    /** True the first time every chapter badge is found earned: the final badge was just awarded */
    val justCompleted: Boolean
)

/**
 * Reads a collection and how far the child is through it, and keeps the collection's own
 * progress (chapter badges earned, and the final badge) at users/{uid}/activity_progress/{collectionId}.
 */
class CollectionStore(private val context: Context) {
    private val firestore = FirebaseFirestore.getInstance()
    private val progressStore = JourneyProgressStore(context)
    private val prefs = context.applicationContext.getSharedPreferences("collection_progress", Context.MODE_PRIVATE)

    suspend fun load(collectionId: String): CollectionLoaded? {
        val collection = try {
            val doc = firestore.collection("activities").document(collectionId).get().await()
            doc.data?.let { ActivityCollection.fromFirestore(doc.id, it) }
        } catch (e: Exception) {
            Log.w(TAG, "Couldn't load activities/$collectionId", e)
            null
        } ?: return null

        val existing = collection.chapters.filter { chapter ->
            try { firestore.collection("activities").document(chapter.id).get().await().exists() } catch (e: Exception) { false }
        }.map { it.id }.toSet()
        // A chapter's badge is earned when its own journey's progress has the stamp
        val earned = collection.chapters.filter { chapter ->
            val local = progressStore.loadLocal(chapter.id)
            val progress = progressStore.loadRemote(chapter.id)?.let(local::mergedWith) ?: local
            chapter.badgeId.isNotEmpty() && chapter.badgeId in progress.stamps
        }.map { it.badgeId }.toSet()
        val all = collection.chapters.all { it.badgeId in earned }

        val uid = FirebaseAuth.getInstance().currentUser?.uid
        val key = "${uid ?: "signed_out"}/$collectionId/final"
        var alreadyAwarded = prefs.getBoolean(key, false)
        if (uid != null) {
            val ref = firestore.document("users/$uid/activity_progress/$collectionId")
            try {
                if (!alreadyAwarded) alreadyAwarded = ref.get().await().getBoolean("finalBadge") == true
                ref.set(mapOf("badges" to earned.toList(), "finalBadge" to all, "updatedAt" to FieldValue.serverTimestamp())).await()
            } catch (e: Exception) {
                Log.w(TAG, "Couldn't sync progress for $collectionId", e)
            }
        }
        if (all) {
            prefs.edit().putBoolean(key, true).apply()
            if (collection.finalBadgeId.isNotEmpty()) {
                (context.applicationContext as? Application)?.let { JourneyAchievements(it).award(listOf(collection.finalBadgeId), collection.title) }
            }
        }
        return CollectionLoaded(collection, chapterStates(collection.chapters, existing, earned), justCompleted = all && !alreadyAwarded)
    }

    private companion object {
        const val TAG = "ActivityCollection"
    }
}

/** The words the chapter screen itself shows. The same on iOS (CollectionCopy). */
object CollectionCopy {
    const val PLAY_AGAIN = "Play again"
    const val START = "Start"
    const val LOCKED = "Locked"
    const val COMING_SOON = "Coming soon"
    const val UNAVAILABLE = "This isn't ready yet."
    const val COMPLETE_TITLE = "Masha'Allah!"
    const val COMPLETE_BODY = "You finished every chapter and earned:"
    const val COMPLETE_BUTTON = "Wonderful!"
}

private val collectionGold = Color(0xFFE8B33A)
private val collectionSubtle = Color(0xFF6B7385)
private val collectionTrail = Color(0xFFFFFFFF)

private fun badgeUrl(badgeId: String): String = storageFileUrl("activities/badges/$badgeId.png")

/** The download address of a file in the project's Storage bucket. */
private fun storageFileUrl(path: String): String {
    val bucket = runCatching { FirebaseApp.getInstance().options.storageBucket }.getOrNull() ?: "alifba-app.appspot.com"
    return "https://firebasestorage.googleapis.com/v0/b/$bucket/o/${Uri.encode(path)}?alt=media"
}

/**
 * The chapter screen of a collection: the hub's landscape layout, background and close button,
 * the collection's intro line, and its chapters as cards along a winding dotted trail. A done
 * chapter shows its badge and can be played again; the current one glows; a locked one is greyed
 * with a lock; one with no journey yet says "Coming soon". A premium chapter opens the paywall
 * for a child without premium. When every chapter badge is earned the final badge is awarded,
 * with a celebration the first time.
 */
@Composable
fun ActivityCollectionScreen(
    collectionId: String,
    alifbaFont: FontFamily,
    isTablet: Boolean,
    onOpenChapter: (String) -> Unit,
    onClose: () -> Unit
) {
    val context = LocalContext.current
    val subscriptionViewModel: SubscriptionViewModel = hiltViewModel()
    val paid by subscriptionViewModel.isPremium.collectAsState()
    val isPremium = paid || PLAY_OPEN_ALL
    var loaded by remember(collectionId) { mutableStateOf<CollectionLoaded?>(null) }
    var failed by remember(collectionId) { mutableStateOf(false) }
    var celebrate by remember(collectionId) { mutableStateOf(false) }
    var showPaywall by remember { mutableStateOf(false) }
    var paywallChapterId by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(collectionId) {
        val result = CollectionStore(context).load(collectionId)
        if (result == null) failed = true else {
            loaded = result
            celebrate = result.justCompleted
        }
    }

    if (showPaywall) {
        // The paywall is a portrait screen; the hub is turned back to landscape when it closes
        DisposableEffect(Unit) {
            val activity = context as? ComponentActivity
            activity?.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
            onDispose { activity?.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE }
        }
        Paywall(
            variant = PaywallVariant.Games,
            legacySource = "activity_chapter",
            onPurchased = {
                showPaywall = false
                paywallChapterId?.let(onOpenChapter)
                paywallChapterId = null
            },
            onDismiss = {
                showPaywall = false
                paywallChapterId = null
            }
        )
        return
    }

    BackHandler { onClose() }
    val sidePadding = if (isTablet) 40.dp else 24.dp
    val topPadding = if (isTablet) 28.dp else 18.dp

    Box(modifier = Modifier.fillMaxSize().background(activitySky)) {
        BoxWithConstraints(modifier = Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.safeDrawing)) {
            val state = loaded
            if (state == null) {
                if (failed) {
                    Text(CollectionCopy.UNAVAILABLE, fontFamily = alifbaFont, fontWeight = FontWeight.Bold, fontSize = 18.sp, color = activityInk, modifier = Modifier.align(Alignment.Center))
                } else CircularProgressIndicator(color = activityInk, modifier = Modifier.align(Alignment.Center))
            } else {
                val collection = state.collection
                val header = if (isTablet) 120.dp else 84.dp
                val count = collection.chapters.size
                // The cards share the width, with room between them for the trail to show
                val gap = if (isTablet) 48.dp else 28.dp
                val cardWidth = ((maxWidth - sidePadding * 2 - gap * (count - 1)) / count).coerceIn(120.dp, if (isTablet) 240.dp else 176.dp)
                val row = cardWidth * count + gap * (count - 1)
                val first = (maxWidth - row) / 2 + cardWidth / 2
                val middle = header + (maxHeight - header) / 2
                val cardHeight = (maxHeight - header - 28.dp).coerceIn(150.dp, if (isTablet) 300.dp else 210.dp)
                val swing = ((maxHeight - header - cardHeight) / 2 - 6.dp).coerceIn(0.dp, 34.dp)
                fun cardX(i: Int): Dp = first + (cardWidth + gap) * i
                fun cardY(i: Int): Dp = middle + if (i % 2 == 0) -swing else swing

                // The trail: a dotted line winding through the middle of every card, edge to edge
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val step = (cardWidth + gap).toPx()
                    val path = Path()
                    val from = -step
                    val to = size.width + step
                    var x = from
                    var started = false
                    while (x <= to) {
                        // One bend for every two cards, level with each card's middle
                        val along = (x - first.toPx()) / step
                        val y = middle.toPx() - swing.toPx() * kotlin.math.cos(along * PI.toFloat())
                        if (!started) { path.moveTo(x, y); started = true } else path.lineTo(x, y)
                        x += 6f
                    }
                    drawPath(path, collectionTrail.copy(alpha = 0.55f), style = Stroke(22.dp.toPx(), cap = StrokeCap.Round))
                    drawPath(
                        path, collectionGold,
                        style = Stroke(4.dp.toPx(), cap = StrokeCap.Round, pathEffect = PathEffect.dashPathEffect(floatArrayOf(2.dp.toPx(), 12.dp.toPx())))
                    )
                }

                Column(modifier = Modifier.padding(start = sidePadding, top = topPadding, end = sidePadding + 64.dp)) {
                    Text(collection.title, fontFamily = alifbaFont, fontWeight = FontWeight.Bold, fontSize = if (isTablet) 28.sp else 22.sp, color = activityInk, maxLines = 1)
                    Text(
                        collection.intro, fontFamily = alifbaFont, fontSize = if (isTablet) 17.sp else 14.sp, lineHeight = if (isTablet) 22.sp else 18.sp,
                        color = activityInk, maxLines = 2, overflow = TextOverflow.Ellipsis
                    )
                }

                collection.chapters.forEachIndexed { i, chapter ->
                    val chapterState = state.states[i]
                    ChapterCard(
                        chapter = chapter, state = chapterState, countLabel = collection.countLabel, alifbaFont = alifbaFont,
                        showFree = !chapter.premium && !isPremium && chapterState != ChapterState.ComingSoon,
                        modifier = Modifier.offset(x = cardX(i) - cardWidth / 2, y = cardY(i) - cardHeight / 2).size(cardWidth, cardHeight)
                    ) {
                        if (chapterState == ChapterState.Done || chapterState == ChapterState.Current) {
                            SoundEffectManager.playClickSound()
                            if (chapter.premium && !isPremium) { paywallChapterId = chapter.id; showPaywall = true } else onOpenChapter(chapter.id)
                        }
                    }
                }

                if (celebrate) CollectionCelebration(collection, alifbaFont) { celebrate = false }
            }

            CloseButton(
                isTablet = isTablet,
                onClose = onClose,
                modifier = Modifier.align(Alignment.TopEnd).padding(top = topPadding, end = sidePadding)
            )
        }
    }
}

@Composable
private fun ChapterCard(
    chapter: CollectionChapter,
    state: ChapterState,
    countLabel: String,
    alifbaFont: FontFamily,
    modifier: Modifier = Modifier,
    /** A free chapter, for a child without premium: a small "FREE" tag. A premium chapter has no mark; tapping it shows the paywall. */
    showFree: Boolean = false,
    onClick: () -> Unit
) {
    val shape = RoundedCornerShape(22.dp)
    val quiet = state == ChapterState.Locked || state == ChapterState.ComingSoon
    // The current chapter glows: its gold edge breathes
    val glow by rememberInfiniteTransition(label = "chapterGlow").animateFloat(
        initialValue = 0.35f, targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(900), RepeatMode.Reverse), label = "chapterGlowAlpha"
    )
    Box(modifier = modifier) {
        if (state == ChapterState.Current) {
            Box(Modifier.fillMaxSize().scale(1.04f).background(collectionGold.copy(alpha = glow * 0.5f), RoundedCornerShape(26.dp)))
        }
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier
                .fillMaxSize()
                .shadow(if (quiet) 1.dp else 5.dp, shape)
                .clip(shape)
                .background(if (quiet) Color(0xFFEFF3F8) else Color.White)
                .then(if (state == ChapterState.Current) Modifier.border(3.dp, collectionGold, shape) else Modifier)
                .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null, enabled = !quiet, onClick = onClick)
                .padding(horizontal = 10.dp, vertical = 10.dp)
        ) {
            if (chapter.cardArt.isNotEmpty()) {
                // The chapter's picture fills the top of the card; its state sits on the picture
                Box(
                    modifier = Modifier.weight(1f).fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(Color(0xFFDDE6F0)),
                    contentAlignment = Alignment.Center
                ) {
                    AsyncImage(
                        model = ImageRequest.Builder(LocalContext.current).data(chapter.cardArt).decoderFactory(SvgDecoder.Factory()).crossfade(true).build(),
                        contentDescription = null, contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize().alpha(if (quiet) 0.4f else 1f)
                    )
                    when (state) {
                        // The chapter's badge, once earned, in the picture's corner
                        ChapterState.Done -> AsyncImage(
                            model = badgeUrl(chapter.badgeId), contentDescription = chapter.badgeLabel,
                            modifier = Modifier.align(Alignment.BottomEnd).padding(4.dp).size(40.dp)
                        )
                        ChapterState.Current -> Icon(
                            Icons.Rounded.PlayArrow, contentDescription = null, tint = Color.White,
                            modifier = Modifier.size(40.dp).shadow(3.dp, CircleShape).background(collectionGold, CircleShape).padding(5.dp)
                        )
                        ChapterState.Locked -> Icon(
                            Icons.Rounded.Lock, contentDescription = null, tint = Color.White,
                            modifier = Modifier.size(36.dp).background(activityInk.copy(alpha = 0.6f), CircleShape).padding(8.dp)
                        )
                        ChapterState.ComingSoon -> Icon(
                            Icons.Rounded.MoreHoriz, contentDescription = null, tint = Color.White,
                            modifier = Modifier.size(36.dp).background(activityInk.copy(alpha = 0.6f), CircleShape).padding(6.dp)
                        )
                    }
                }
            } else Box(modifier = Modifier.size(58.dp), contentAlignment = Alignment.Center) {
                when (state) {
                    // The chapter's badge, once earned
                    ChapterState.Done -> AsyncImage(model = badgeUrl(chapter.badgeId), contentDescription = chapter.badgeLabel, modifier = Modifier.fillMaxSize())
                    ChapterState.Current -> Icon(
                        Icons.Rounded.PlayArrow, contentDescription = null, tint = Color.White,
                        modifier = Modifier.size(46.dp).background(collectionGold, CircleShape).padding(6.dp)
                    )
                    ChapterState.Locked -> Icon(Icons.Rounded.Lock, contentDescription = null, tint = collectionSubtle, modifier = Modifier.size(34.dp))
                    ChapterState.ComingSoon -> Icon(Icons.Rounded.MoreHoriz, contentDescription = null, tint = collectionSubtle, modifier = Modifier.size(38.dp))
                }
            }
            Spacer(Modifier.height(4.dp))
            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.alpha(if (quiet) 0.6f else 1f)) {
                Text(
                    chapter.title, fontFamily = alifbaFont, fontWeight = FontWeight.Bold, fontSize = 15.sp, lineHeight = 18.sp, color = activityInk,
                    textAlign = TextAlign.Center, maxLines = 2, overflow = TextOverflow.Ellipsis
                )
                Text(
                    chapter.subtitle, fontFamily = alifbaFont, fontSize = 11.sp, lineHeight = 14.sp, color = collectionSubtle,
                    textAlign = TextAlign.Center, maxLines = 2, overflow = TextOverflow.Ellipsis
                )
                Text("${chapter.count} $countLabel", fontFamily = alifbaFont, fontWeight = FontWeight.Bold, fontSize = 11.sp, color = collectionSubtle, maxLines = 1)
            }
            Spacer(Modifier.height(6.dp))
            Text(
                text = when (state) {
                    ChapterState.Done -> CollectionCopy.PLAY_AGAIN
                    ChapterState.Current -> CollectionCopy.START
                    ChapterState.Locked -> CollectionCopy.LOCKED
                    ChapterState.ComingSoon -> CollectionCopy.COMING_SOON
                },
                fontFamily = alifbaFont, fontWeight = FontWeight.Bold, fontSize = 12.sp, maxLines = 1,
                color = if (state == ChapterState.Current) Color.White else activityInk,
                modifier = Modifier
                    .background(if (state == ChapterState.Current) collectionGold else Color(0xFFE3E9F2), CircleShape)
                    .padding(horizontal = 12.dp, vertical = 4.dp)
            )
        }
        if (showFree) ActivityFreeBadge(modifier = Modifier.align(Alignment.TopEnd).offset(x = 6.dp, y = (-8).dp))
        // The chapter's number, on the card's top-left corner
        Text(
            "${chapter.order}", fontFamily = alifbaFont, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = Color.White, textAlign = TextAlign.Center,
            modifier = Modifier
                .offset(x = (-8).dp, y = (-8).dp)
                .size(30.dp)
                .shadow(3.dp, CircleShape)
                .background(if (quiet) collectionSubtle else activityInk, CircleShape)
                .padding(top = 4.dp)
        )
    }
}

/** Every chapter is done: the final badge, shown once over the chapter screen. */
/** The chapter badges' flight in from the corners, and the pause before the final badge arrives */
private const val FLY_MS = 1200
private const val FLY_HOLD_MS = 350L

/**
 * The collection is complete: its chapter badges fly in from the four corners and meet in the
 * middle, then give way to the final badge, which arrives on its card with rays turning behind it.
 */
@Composable
private fun CollectionCelebration(collection: ActivityCollection, alifbaFont: FontFamily, onDone: () -> Unit) {
    val fly = remember { Animatable(0f) }
    val arrive = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        SoundEffectManager.playClickSound()
        fly.animateTo(1f, tween(FLY_MS, easing = FastOutSlowInEasing))
        delay(FLY_HOLD_MS)
        SoundEffectManager.playClickSound()
        arrive.animateTo(1f, spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessLow))
    }
    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0x991F2A44))
            .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null, onClick = {}),
        contentAlignment = Alignment.Center
    ) {
        val arrived = arrive.value.coerceIn(0f, 1f)
        val gift = remember(collection.finalBadgeId) { com.alifba.alifba.presenation.garden.MyGardenNews.gift(collection.finalBadgeId) } ?: com.alifba.alifba.presenation.garden.MyGardenNews.newGift(collection.finalBadgeId)
        if (arrive.value > 0f) Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .scale(0.5f + 0.5f * arrive.value)
                .alpha(arrived)
                .widthIn(max = 380.dp)
                .shadow(10.dp, RoundedCornerShape(26.dp))
                .background(Color.White, RoundedCornerShape(26.dp))
                .border(3.dp, collectionGold, RoundedCornerShape(26.dp))
                .padding(horizontal = 24.dp, vertical = 14.dp)
        ) {
            Text(CollectionCopy.COMPLETE_TITLE, fontFamily = alifbaFont, fontWeight = FontWeight.Bold, fontSize = 24.sp, color = activityInk)
            Text(CollectionCopy.COMPLETE_BODY, fontFamily = alifbaFont, fontSize = 15.sp, color = activityInk, textAlign = TextAlign.Center)
            Box(modifier = Modifier.padding(vertical = 2.dp).size(128.dp), contentAlignment = Alignment.Center) {
                // The sun beams turning behind it, as on every badge the child earns
                BadgeRays(Modifier.requiredSize(180.dp))
                // What it gives the child's garden, in the badge's place
                if (gift != null) com.alifba.alifba.presenation.garden.GardenThingPicture(gift, Modifier.size(118.dp))
                else AsyncImage(model = badgeUrl(collection.finalBadgeId), contentDescription = collection.finalBadgeLabel, modifier = Modifier.size(100.dp))
            }
            Text(gift?.let { "For your garden: " + com.alifba.alifba.presenation.garden.MyGardenKeeper.table.name(it) } ?: collection.finalBadgeLabel, fontFamily = alifbaFont, fontWeight = FontWeight.Bold, fontSize = 18.sp, color = activityInk, textAlign = TextAlign.Center)
            Spacer(Modifier.height(8.dp))
            Text(
                CollectionCopy.COMPLETE_BUTTON, fontFamily = alifbaFont, fontWeight = FontWeight.Bold, fontSize = 17.sp, color = Color.White,
                modifier = Modifier
                    .clip(CircleShape)
                    .background(Color(0xFF4A7FE0))
                    .clickable {
                        SoundEffectManager.playClickSound()
                        onDone()
                    }
                    .padding(horizontal = 28.dp, vertical = 10.dp)
            )
        }
        // The chapter badges: in from the corners to a row in the middle, then they fade as the final badge arrives
        val badge = 76.dp
        collection.chapters.take(4).forEachIndexed { i, chapter ->
            val fromX = (maxWidth / 2 + badge) * (if (i % 2 == 0) -1f else 1f)
            val fromY = (maxHeight / 2 + badge) * (if (i < 2) -1f else 1f)
            val toX = (badge + 10.dp) * (i - 1.5f)
            AsyncImage(
                model = badgeUrl(chapter.badgeId), contentDescription = chapter.badgeLabel,
                modifier = Modifier
                    .offset(x = fromX + (toX - fromX) * fly.value, y = fromY * (1f - fly.value))
                    .size(badge)
                    .scale(1f - 0.6f * arrived)
                    .alpha(1f - arrived)
            )
        }
    }
}
