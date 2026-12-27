package com.alifba.alifba.presenation.home.layout

import com.alifba.alifba.presenation.stories.loadPaywallChildName
import com.alifba.alifba.presenation.paywall.WhyAlifbaScreen
import android.content.Context
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.DisposableEffect
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.foundation.Canvas
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.res.imageResource
import android.graphics.BitmapShader
import android.graphics.Shader
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.size
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.LocalConfiguration
import androidx.work.WorkManager
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.workDataOf
import androidx.work.WorkInfo
import androidx.lifecycle.LiveData
import androidx.compose.runtime.livedata.observeAsState
import android.util.Log
import com.alifba.alifba.R
import com.alifba.alifba.data.db.DatabaseProvider
import java.util.UUID
import com.alifba.alifba.presenation.chapters.layout.LazyChapterColumn
import com.alifba.alifba.ui_components.theme.black
import com.alifba.alifba.ui_components.theme.lightNavyBlue
import com.alifba.alifba.ui_components.theme.navyBlue
import com.alifba.alifba.ui_components.theme.white
import com.alifba.alifba.ui_components.theme.lightRed
import com.alifba.alifba.ui_components.widgets.DotLottieView
import com.alifba.alifba.ui_components.widgets.buttons.CommonButton
import com.alifba.alifba.utils.DownloadLessonWorker
import com.alifba.alifba.presenation.lessonScreens.domain.repository.LessonCacheRepository
import com.alifba.alifba.presenation.chapters.models.Chapter
import com.alifba.alifba.presenation.home.HomeViewModel
import com.alifba.alifba.presenation.home.layout.settings.NotificationDialog
import com.alifba.alifba.presenation.home.layout.ProfileViewModel
import com.alifba.alifba.presenation.stories.AudioPlayerViewModel
import com.alifba.alifba.ui_components.dialogs.DailyLessonLimitDialog
import com.alifba.alifba.utils.ReminderPreferences
import com.alifba.alifba.presenation.garden.MyGardenKeeper
import com.alifba.alifba.presenation.garden.MyGardenLinks
import com.alifba.alifba.presenation.garden.MyGardenNews
import com.alifba.alifba.utils.QaMode
import com.alifba.alifba.presenation.paywall.LessonProgressPrompt
import com.alifba.alifba.presenation.paywall.LessonProgressSummary
import com.alifba.alifba.presenation.paywall.current
import kotlinx.coroutines.launch
import androidx.hilt.navigation.compose.hiltViewModel
import com.alifba.alifba.presenation.SubscriptionViewModel
import com.alifba.alifba.presenation.paywall.Paywall
import com.alifba.alifba.presenation.paywall.PaywallVariant
import com.alifba.alifba.utils.ReviewPromptManager

// TEMP-DEV: set back to false before shipping — disables the paywall (HomeScreenGate),
// the parent gate, and the discount banner (both in HomeScreenWithNavigation.kt) so Home
// testing doesn't get interrupted during development. Search "DEV_DISABLE_PAYWALL_AND_GATE"
// for every usage; there are three (this file + HomeScreenWithNavigation.kt).
@Composable
fun HomeScreenBackground(modifier: Modifier = Modifier) {
    // Same meadow grass as the chapter path (chaptersList.kt), for the loading/empty states
    com.alifba.alifba.presenation.chapters.layout.MeadowGrass(modifier = modifier)
}

const val DEV_DISABLE_PAYWALL_AND_GATE = false

/** What Why Alifba leads to when it opens by itself on launch */
private enum class WhyAlifbaNext {
    /** First Home visit after sign-up: the paywall; a skip queues the gift for the next launch */
    PostSignupPaywall,
    /** The launch after that skip: the 20% gift */
    Gift,
    /** Every 3rd app open: the paywall (the gift instead while the 24 hours run) */
    Paywall
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreenGate(
    viewModel: HomeViewModel,
    navController: NavController,
    isUserLoggedIn: Boolean,
    profileViewModel: ProfileViewModel,
    chaptersViewModel: com.alifba.alifba.presenation.chapters.ChaptersViewModel,
    onPaywallVisibilityChanged: (Boolean) -> Unit = {}
) {
    val subscriptionViewModel: SubscriptionViewModel = hiltViewModel()
    val isPremium by subscriptionViewModel.isPremium.collectAsState()
    val appOpenCount by viewModel.appOpenCount.collectAsState()
    val lastPaywallOpenCount by viewModel.lastPaywallOpenCount.collectAsState()
    val hasShownHomePaywall by viewModel.hasShownHomePaywall.collectAsState()
    var showPaywall by remember { mutableStateOf<Boolean?>(null) }
    // Set by the paywall's onPurchased — NOT read from isPremium.value in onDismiss below,
    // since setPremium() writes to DataStore asynchronously and onClose() fires essentially
    // immediately after, before that value has propagated (same reasoning as MainActivity's
    // onboardingPaywall). Without this, a user who just bought could be shown the discount
    // downsell right after paying full price.
    var justPurchased by remember { mutableStateOf(false) }
    // Every paywall that opens by itself on launch has Why Alifba in front of it: "See plan"
    // (after its parent gate) opens the paywall or gift; "Not now" goes Home, a skip counted.
    // whyAlifbaNext is what it leads to this time; non-null while it shows.
    var whyAlifbaNext by remember { mutableStateOf<WhyAlifbaNext?>(null) }
    // Which Why Alifba the open paywall came from, so its skip follows that flow's rules
    var paywallFlow by remember { mutableStateOf<WhyAlifbaNext?>(null) }
    var whyAlifbaChildName by remember { mutableStateOf<String?>(null) }
    // Whether this launch opens the gift queued by a post-sign-up skip; null until checked
    var giftThisLaunch by remember { mutableStateOf<Boolean?>(null) }
    val context = LocalContext.current

    // TEMP-DEV: paywall disabled for dev/testing convenience — REMEMBER TO SET false BACK
    // BEFORE SHIPPING. Short-circuits the whole gating LaunchedEffect below so showPaywall
    // always resolves to false (i.e. straight to HomeScreen), without touching the real logic.
    LaunchedEffect(Unit) {
        if (DEV_DISABLE_PAYWALL_AND_GATE || QaMode.enabled) {
            showPaywall = false
        }
    }

    LaunchedEffect(appOpenCount, isPremium, hasShownHomePaywall, lastPaywallOpenCount) {
        if (DEV_DISABLE_PAYWALL_AND_GATE || QaMode.enabled) return@LaunchedEffect
        if (isPremium) {
            showPaywall = false
            return@LaunchedEffect
        }

        suspend fun openWhyAlifba(next: WhyAlifbaNext) {
            whyAlifbaChildName = loadPaywallChildName(context)
            whyAlifbaNext = next
            showPaywall = false
        }

        // The launch after a post-sign-up skip: the 20% gift, instead of any other paywall
        if (giftThisLaunch == null) giftThisLaunch = subscriptionViewModel.takeGiftForThisLaunch()
        if (giftThisLaunch == true) {
            if (showPaywall == null) openWhyAlifba(WhyAlifbaNext.Gift)
            return@LaunchedEffect
        }

        // Something is already showing
        if (whyAlifbaNext != null || showPaywall == true) return@LaunchedEffect

        val shouldShowInitial = !hasShownHomePaywall
        val shouldShowEveryThird =
            appOpenCount > 0 && appOpenCount % 3 == 0 && lastPaywallOpenCount != appOpenCount

        when {
            // Once to each parent, after sign-up
            shouldShowInitial -> {
                viewModel.markHomePaywallShown()
                if (shouldShowEveryThird) viewModel.markPaywallShownForOpen(appOpenCount)
                openWhyAlifba(WhyAlifbaNext.PostSignupPaywall)
            }
            // Every 3rd app open
            shouldShowEveryThird -> {
                viewModel.markPaywallShownForOpen(appOpenCount)
                openWhyAlifba(WhyAlifbaNext.Paywall)
            }
            else -> showPaywall = false
        }
    }

    LaunchedEffect(showPaywall, whyAlifbaNext) {
        onPaywallVisibilityChanged(showPaywall == true || whyAlifbaNext != null)
    }

    whyAlifbaNext?.let { next ->
        WhyAlifbaScreen(
            childName = whyAlifbaChildName,
            // Runs after Why Alifba's own parent gate is passed, so what follows doesn't ask again
            onSeePlan = {
                whyAlifbaNext = null
                if (next == WhyAlifbaNext.Gift) {
                    showPaywall = false
                    navController.navigate("discountPaywall?gated=true")
                } else {
                    paywallFlow = next
                    showPaywall = true
                }
            },
            // Counts as a skip
            onNotNow = {
                whyAlifbaNext = null
                showPaywall = false
                when (next) {
                    // Home on the free plan, and the 20% gift queued for the next launch
                    WhyAlifbaNext.PostSignupPaywall -> subscriptionViewModel.recordPostSignupSkip()
                    WhyAlifbaNext.Gift -> subscriptionViewModel.incrementStandardSkipCount()
                    // Same as closing the paywall: the usual discount-after-skip rules
                    WhyAlifbaNext.Paywall -> if (subscriptionViewModel.recordStandardPaywallSkip()) {
                        navController.navigate("discountPaywall")
                    }
                }
            }
        )
        return
    }

    when (showPaywall) {
        null -> Box(modifier = Modifier.fillMaxSize())
        true -> Paywall(
            variant = PaywallVariant.Onboarding,
            legacySource = "home_entry",
            // Why Alifba's "See plan" has just passed the parent gate
            alreadyGated = paywallFlow != null,
            // Backing out of the gate isn't a skip: just close
            onGateCancelled = {
                showPaywall = false
                paywallFlow = null
            },
            onPurchased = {
                justPurchased = true
                showPaywall = false
            },
            onDismiss = {
                showPaywall = false
                val flow = paywallFlow
                paywallFlow = null
                if (flow == WhyAlifbaNext.PostSignupPaywall) {
                    // The paywall after sign-up: Home on the free plan, the skip counted,
                    // and the 20% gift queued for the next launch
                    if (!justPurchased) subscriptionViewModel.recordPostSignupSkip()
                } else if (!justPurchased && subscriptionViewModel.recordStandardPaywallSkip()) {
                    // Discount-after-skip: one shared rule (see recordStandardPaywallSkip)
                    navController.navigate("discountPaywall")
                }
                justPurchased = false
            }
        )
        false -> HomeScreen(
            viewModel = viewModel,
            navController = navController,
            isUserLoggedIn = isUserLoggedIn,
            profileViewModel = profileViewModel,
            chaptersViewModel = chaptersViewModel,
            onPaywallVisibilityChanged = onPaywallVisibilityChanged
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    viewModel: HomeViewModel,
    navController: NavController,
    isUserLoggedIn: Boolean,
    profileViewModel: ProfileViewModel,
    chaptersViewModel: com.alifba.alifba.presenation.chapters.ChaptersViewModel,
    onPaywallVisibilityChanged: (Boolean) -> Unit = {}
) {
    val coroutineScope = rememberCoroutineScope()
    val sheetState = rememberModalBottomSheetState()
    val context = LocalContext.current

    // OLD: window.statusBarColor DisposableEffect hack to tint the status bar green — turned
    // out to be a silent no-op on Android 15+ (targetSdk 35 enforces edge-to-edge, where
    // statusBarColor is ignored). Replaced with true edge-to-edge (WindowCompat.setDecorFits
    // SystemWindows(window, false), set once in MainActivity.onCreate) plus the grass background
    // below extending fillMaxSize() under the status bar itself — no per-screen color needed.
    val audioPlayerViewModel: AudioPlayerViewModel = hiltViewModel()
    val subscriptionViewModel: SubscriptionViewModel = hiltViewModel()
    val isPremium by subscriptionViewModel.isPremium.collectAsState()
    val currentChildProfile by profileViewModel.currentChildProfile.collectAsState()
    val avatarRes = currentChildProfile?.avatar?.let { getAvatarImages(it) } ?: R.drawable.avatar9

    // Read the user's preferred reminder time.
    var reminderTime by remember {
        mutableStateOf(ReminderPreferences.getReminderTime(context))
    }

    // Show the reminder dialog only if notifications haven't been "handled" yet.
    var showReminderDialog by remember {
        mutableStateOf(!QaMode.enabled && !ReminderPreferences.isNotificationPermissionHandled(context))
    }

    // If the dialog should show, display it. The user decides to skip or enable.
    if (showReminderDialog) {
        NotificationDialog(
            showDialog = showReminderDialog,
            onDismiss = {
                showReminderDialog = false
            },
            context = context
        )
    }

    // Track loading state
    var isLoading by remember { mutableStateOf(true) }

    // Observe chapters from ViewModel
    val chapters by viewModel.chapters.observeAsState(initial = emptyList())

    // Stop showing the spinner as soon as real chapters arrive, however long that takes —
    // the previous version force-cleared isLoading after a blind 1s timeout even when chapters
    // was still empty, which showed the "no lessons" empty state as a false negative whenever
    // the first-launch Firestore listener (right after onboarding, before the auth token has
    // fully propagated) took longer than 1s to deliver data. That listener now retries itself
    // on failure, so this only needs a generous fallback in case chapters genuinely never
    // arrive, instead of racing the ViewModel's own retry backoff.
    LaunchedEffect(chapters) {
        if (chapters.isNotEmpty()) {
            kotlinx.coroutines.delay(300)
            isLoading = false
        }
    }
    LaunchedEffect(Unit) {
        kotlinx.coroutines.delay(20000)
        isLoading = false
    }

    // Observe badges from ChaptersViewModel (where badge awarding logic exists)
    val earnedBadges by chaptersViewModel.badgeEarnedEvent.collectAsState()

    // Track the currently selected chapter (for the bottom sheet)
    var selectedChapter by remember { mutableStateOf<Chapter?>(null) }
    var showPremiumUnlock by remember { mutableStateOf(false) }
    var showDailyLimitDialog by remember { mutableStateOf(false) }
    // The locked lesson the child tapped, opened after a purchase
    var lockedChapter by remember { mutableStateOf<Chapter?>(null) }

    // The progress pre-paywall after each of the first three lessons, on the free plan
    var lessonProgress by remember { mutableStateOf<LessonProgressSummary?>(null) }
    // "Unlock every lesson" has just passed the parent gate, so the paywall doesn't ask again
    var unlockAlreadyGated by remember { mutableStateOf(false) }

    LaunchedEffect(showPremiumUnlock, lessonProgress) {
        onPaywallVisibilityChanged(showPremiumUnlock || lessonProgress != null)
    }

    // In-app review: fired only at real value moments (first lesson completed, first 7-day
    // streak, first badge earned), detected in ChaptersViewModel and signaled here for the
    // Activity reference Play's In-App Review API needs. ReviewPromptManager itself owns the
    // per-milestone one-shot gating and the weekly attempt cooldown — this just forwards the
    // event and clears it.
    val reviewPromptMilestone by chaptersViewModel.reviewPromptTrigger.collectAsState()
    LaunchedEffect(reviewPromptMilestone) {
        val milestone = reviewPromptMilestone ?: return@LaunchedEffect
        ReviewPromptManager.notify(context, milestone)
        chaptersViewModel.clearReviewPromptTrigger()
    }

    // Back from a lesson: the progress page, after the garden's new plant has been shown. If the
    // child goes to the garden with it, this runs when they come back to the Learn tab.
    val parentAccountForProgress by profileViewModel.parentAccountState.collectAsState()
    val pendingProgressChapter = LessonProgressPrompt.pendingChapterId
    val completionInFlight by chaptersViewModel.completionInFlight.collectAsState()
    LaunchedEffect(pendingProgressChapter, earnedBadges, chapters, completionInFlight, MyGardenNews.waiting, MyGardenNews.lesson) {
        val chapterId = pendingProgressChapter ?: return@LaunchedEffect
        // Wait until the lesson is saved and its new plant has been seen
        if (completionInFlight || MyGardenNews.waiting || MyGardenNews.lesson != null || earnedBadges.isNotEmpty() || chapters.isEmpty() || lessonProgress != null) return@LaunchedEffect
        // Let the profile listener catch up with the new badges, quizzes and XP
        kotlinx.coroutines.delay(600)
        if (MyGardenNews.waiting || MyGardenNews.lesson != null || chaptersViewModel.completionInFlight.value || chaptersViewModel.badgeEarnedEvent.value.isNotEmpty()) return@LaunchedEffect
        // Read before the chapter is cleared: clearing it ends this effect at its next wait
        val child = profileViewModel.currentChildProfile.value
        val garden = child?.let { MyGardenKeeper.earned(it.profileId, it.chaptersCompleted, it.earnedBadges) }.orEmpty()
        LessonProgressPrompt.pendingChapterId = null
        if (DEV_DISABLE_PAYWALL_AND_GATE || QaMode.enabled || isPremium) return@LaunchedEffect
        if (com.google.firebase.auth.FirebaseAuth.getInstance().currentUser?.isAnonymous != false) return@LaunchedEffect
        val profile = child ?: return@LaunchedEffect
        val summary = LessonProgressPrompt.summary(
            chapterId = chapterId,
            chapters = chapters,
            completedIds = profile.chaptersCompleted,
            parentName = parentAccountForProgress?.parentName,
            childName = profile.childName,
            garden = garden,
            quizzes = profile.quizzesAttended,
            xp = profile.xp
        ) ?: return@LaunchedEffect
        if (LessonProgressPrompt.wasShown(context, profile.profileId, summary.step)) return@LaunchedEffect
        LessonProgressPrompt.markShown(context, profile.profileId, summary.step)
        lessonProgress = summary
    }

    // Badges are still earned and saved, but what the child is shown is their garden's new plant
    LaunchedEffect(earnedBadges) { if (earnedBadges.isNotEmpty()) chaptersViewModel.clearBadgeEvent() }

    // A lesson the child asked to replay from their garden opens as if it was tapped here
    LaunchedEffect(MyGardenLinks.lesson, chapters) {
        val id = MyGardenLinks.lesson ?: return@LaunchedEffect
        val index = chapters.indexOfFirst { it.id == id }
        if (index < 0) return@LaunchedEffect
        MyGardenLinks.lesson = null
        if (!isPremium && index > 2) {
            lockedChapter = chapters[index]
            showPremiumUnlock = true
        } else selectedChapter = chapters[index]
    }

    // If a chapter is selected, show a bottom sheet
    if (selectedChapter != null) {
        ModalBottomSheet(
            onDismissRequest = {
                coroutineScope.launch {
                    sheetState.hide()
                    selectedChapter = null
                }
            },
            sheetState = sheetState,
            shape = RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp),
            containerColor = Color.White,
            modifier = Modifier.fillMaxWidth()
        ) {
            selectedChapter?.let { chapter ->
                ChapterDownloadBottomSheetContent(
                    chapter = chapter,
                    context = context,
                    levelId = "level1", // Fixed to level1 since we're only showing level1 chapters
                    navController = navController,
                    lessonCacheRepository = viewModel.lessonCacheRepository,
                    profileViewModel = profileViewModel,
                    audioPlayerViewModel = audioPlayerViewModel,
                    onDownloadCompleted = {
                        selectedChapter = null
                        coroutineScope.launch { sheetState.hide() }
                    }
                )
            }
        }
    }

    // Main UI
    Box(modifier = Modifier.fillMaxSize()) {
        HomeScreenBackground(modifier = Modifier.fillMaxSize())

        Column {
            // Content area - Display chapters directly. No top spacer: the chapter path runs
            // edge to edge and clears the status bar inside its own scroll content, so its
            // bottom-anchored meadow never meets this static grass at a visible seam.
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .weight(1f)
            ) {
                when {
                    isLoading -> LoadingAnimation()
                    chapters.isEmpty() -> EmptyChaptersState()
                    else -> LazyChapterColumn(
                        lessons = chapters,
                        modifier = Modifier.fillMaxSize(),
                        onChapterClick = { index, chapter ->
                            // Gate access beyond first three when not premium (index-based)
                            val isBeyondFreeLimit = index > 2
                            if (!isPremium && isBeyondFreeLimit) {
                                lockedChapter = chapter
                                // The child's progress on the free lessons first, then (from
                                // "Unlock every lesson", past the parent gate) the paywall.
                                // Straight to the paywall before any free lesson is done.
                                val profile = profileViewModel.currentChildProfile.value
                                coroutineScope.launch {
                                    val summary = profile?.let {
                                        LessonProgressPrompt.current(
                                            chapters = chapters,
                                            completedIds = it.chaptersCompleted,
                                            parentName = parentAccountForProgress?.parentName,
                                            childName = it.childName,
                                            garden = MyGardenKeeper.earned(it.profileId, it.chaptersCompleted, it.earnedBadges),
                                            quizzes = it.quizzesAttended,
                                            xp = it.xp
                                        )
                                    }
                                    if (summary != null) lessonProgress = summary else showPremiumUnlock = true
                                }
                            } else if (chapter.isUnlocked || chapter.isCompleted) {
                                coroutineScope.launch {
                                    // Only "new" lesson/story chapters count toward the daily limit.
                                    val typeKey = chapter.chapterType.lowercase()
                                    val isLimitedChapter =
                                        (typeKey == "lesson" || typeKey == "story") &&
                                                !chapter.isCompleted

                                    val limitResult = if (isLimitedChapter) {
                                        profileViewModel.getDailyLessonStatus()
                                    } else {
                                        null
                                    }

                                    if (isLimitedChapter && limitResult != null && !limitResult.allowed) {
                                        showDailyLimitDialog = true
                                        return@launch
                                    }

                                    selectedChapter = chapter
                                    sheetState.show()
                                }
                            }
                        }
                    )
                }
            }
        }
    }

    lessonProgress?.let { summary ->
        WhyAlifbaScreen(
            childName = summary.childName,
            progress = summary,
            onSeePlan = {
                lessonProgress = null
                unlockAlreadyGated = true
                showPremiumUnlock = true
            },
            onNotNow = {
                lessonProgress = null
                lockedChapter = null
            }
        )
    }

    // Show Premium Unlock overlay when gated
    if (showPremiumUnlock) {
        Paywall(
            variant = PaywallVariant.Lessons,
            legacySource = "chapter",
            alreadyGated = unlockAlreadyGated,
            onPurchased = {
                showPremiumUnlock = false
                unlockAlreadyGated = false
                // Open the lesson they tapped, now that it's unlocked
                lockedChapter?.takeIf { it.isUnlocked || it.isCompleted }?.let { chapter ->
                    selectedChapter = chapter
                    coroutineScope.launch { sheetState.show() }
                }
                lockedChapter = null
            },
            onDismiss = {
                showPremiumUnlock = false
                unlockAlreadyGated = false
                lockedChapter = null
                if (subscriptionViewModel.recordStandardPaywallSkip()) {
                    navController.navigate("discountPaywall")
                }
            },
            onGateCancelled = {
                showPremiumUnlock = false
                unlockAlreadyGated = false
                lockedChapter = null
            }
        )
    }

    if (showDailyLimitDialog) {
        DailyLessonLimitDialog(
            onDismiss = { showDailyLimitDialog = false },
            avatarRes = avatarRes
        )
    }
    
}

/**
 * Loading animation for chapters
 */
@Composable
fun LoadingAnimation() {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // Same as iOS: the Moon mascot thinking while the lessons load
            DotLottieView(
                name = "moon_thinking",
                modifier = Modifier.size(120.dp)
            )

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "Loading lessons...",
                color = white,
                // faint shadow keeps white text readable on the light-green grass
                style = androidx.compose.ui.text.TextStyle(
                    shadow = androidx.compose.ui.graphics.Shadow(
                        color = androidx.compose.ui.graphics.Color.Black.copy(alpha = 0.25f),
                        offset = androidx.compose.ui.geometry.Offset(0f, 2f),
                        blurRadius = 2f
                    )
                ),
                fontSize = 20.sp,
                fontFamily = FontFamily(
                    Font(R.font.vag_round, FontWeight.Normal),
                    Font(R.font.vag_round_boldd, FontWeight.Bold)
                ),
                fontWeight = FontWeight.Bold
            )
        }
    }
}

/**
 * Empty state display when no chapters are available
 */
@Composable
fun EmptyChaptersState() {
    val alifbaFont = FontFamily(
        Font(R.font.vag_round, FontWeight.Normal),
        Font(R.font.vag_round_boldd, FontWeight.Bold)
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(white),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        // Construction worker or similar image
        Image(
            painter = painterResource(id = R.drawable.qna),
            contentDescription = "Under Construction",
            modifier = Modifier
                .size(350.dp)
                .padding(bottom = 24.dp),
            contentScale = ContentScale.Fit
        )

        // Message text with animation
        AnimatedVisibility(
            visible = true,
            enter = fadeIn() + expandVertically()
        ) {
            Text(
                text = "Our lesson builders are hard at work! 🏗️",
                fontFamily = FontFamily(
                    Font(R.font.vag_round, FontWeight.Normal),
                    Font(R.font.vag_round_boldd, FontWeight.Bold)
                ),
                fontWeight = FontWeight.Bold,
                fontSize = 24.sp,
                color = navyBlue,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(bottom = 16.dp)
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        AnimatedVisibility(
            visible = true,
            enter = fadeIn(initialAlpha = 0f, animationSpec = tween(delayMillis = 300)) +
                    expandVertically(animationSpec = tween(delayMillis = 300))
        ) {
            Text(
                text = "More lessons are coming soon!",
                fontFamily = alifbaFont,
                fontWeight = FontWeight.Bold,
                fontSize = 22.sp,
                letterSpacing = 0.8.sp,
                color = lightRed,
                textAlign = TextAlign.Center
            )
        }
    }
}

/**
 * Bottom sheet that does the actual "Download and Start"
 */
@Composable
fun ChapterDownloadBottomSheetContent(
    chapter: Chapter,
    context: android.content.Context,
    levelId: String,
    navController: NavController,
    profileViewModel: ProfileViewModel,
    lessonCacheRepository: LessonCacheRepository,
    audioPlayerViewModel: AudioPlayerViewModel,
    onDownloadCompleted: () -> Unit
) {
    val currentChildProfile by profileViewModel.currentChildProfile.collectAsState()
    val parentAccount by profileViewModel.parentAccountState.collectAsState()
    val configuration = LocalConfiguration.current
    val isTablet = configuration.screenWidthDp > 600

    val avatarRes = currentChildProfile?.avatar?.let { getAvatarImages(it) } ?: R.drawable.avatar9
    LaunchedEffect(currentChildProfile) {
        Log.d("BottomSheetContent", "Updated currentChildProfile: $currentChildProfile")
        Log.d("BottomSheetContent", "Avatar resolved to: $avatarRes")
    }

    val alifbaFont = FontFamily(
        Font(R.font.vag_round, FontWeight.Normal),
        Font(R.font.vag_round_boldd, FontWeight.Bold)
    )
    val coroutineScope = rememberCoroutineScope()

    // Track the UI state (Initial, Downloading, Cached, Downloaded, Error)
    var downloadState by remember { mutableStateOf<DownloadState>(DownloadState.Initial) }

    // Daily lesson limit dialog state
    var showDailyLimitDialog by remember { mutableStateOf(false) }

    // Keep track of the workerId so we can observe its progress
    var workerId by remember { mutableStateOf<UUID?>(null) }
    val workManager = WorkManager.getInstance(context)

    // Observe worker progress if we have an ID
    val workInfo by if (workerId != null) {
        workManager.getWorkInfoByIdLiveData(workerId!!).observeAsState()
    } else {
        remember { mutableStateOf(null) }
    }

    // Each time workInfo changes, update downloadState
    LaunchedEffect(workInfo) {
        workInfo?.let { info ->
            when (info.state) {
                WorkInfo.State.ENQUEUED, WorkInfo.State.BLOCKED, WorkInfo.State.RUNNING -> {
                    downloadState = DownloadState.Downloading
                }
                WorkInfo.State.SUCCEEDED -> {
                    downloadState = DownloadState.Downloaded
                }
                WorkInfo.State.FAILED -> {
                    downloadState = DownloadState.Error
                }
                else -> { /* CANCELLED or other states */ }
            }
        }
    }

    LaunchedEffect(Unit) {
        val uiDb = DatabaseProvider.getInstance(context)
        Log.d("HomeScreen", "UI DB instance hash: ${uiDb.hashCode()}")
    }

    // Check if already cached
    LaunchedEffect(chapter.id, levelId) {
        kotlinx.coroutines.delay(1000)
        val cachedLesson = lessonCacheRepository.getLessonCache(chapter.id, levelId)
        Log.d("HomeScreen", "After delay, cachedLesson: $cachedLesson")
        if (cachedLesson != null) {
            downloadState = DownloadState.Cached
        }
    }

    suspend fun startLessonIfAllowed() {
        // Only "new" lesson/story chapters count toward the daily limit.
        val typeKey = chapter.chapterType.lowercase()
        val isLimitedChapter = (typeKey == "lesson" || typeKey == "story") &&
                !chapter.isCompleted

        val limitResult = if (isLimitedChapter) {
            profileViewModel.getDailyLessonStatus()
        } else {
            null
        }

        if (isLimitedChapter && limitResult != null && !limitResult.allowed) {
            showDailyLimitDialog = true
            return
        }

        // Stop any playing audio before navigating to lessons
        audioPlayerViewModel.stopAndClearAudio()
        navController.navigate("lessonScreen/${chapter.id}/$levelId")
        onDownloadCompleted()
    }

    // UI
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = chapter.title,
            fontFamily = alifbaFont,
            fontWeight = FontWeight.Bold,
            fontSize = if (isTablet) 30.sp else 23.sp,
            modifier = Modifier
                .align(Alignment.CenterHorizontally)
                .padding(bottom = if (isTablet) 20.dp else 16.dp)
        )

        // The Moon mascot reacts to the sheet's state instead of showing the profile avatar. The
        // key() recreates the animation view when the state (and so the animation) changes.
        val mascotName = when (downloadState) {
            DownloadState.Initial -> "moonwave"
            DownloadState.Downloading -> "moon_waiting"
            DownloadState.Cached, DownloadState.Downloaded ->
                if (chapter.isCompleted) "moon_victory" else "moon_excited_jump"
            DownloadState.Error -> "moon_thinking"
        }
        key(mascotName) {
            DotLottieView(
                name = mascotName,
                modifier = Modifier.size(if (isTablet) 200.dp else 150.dp)
            )
        }

        Spacer(modifier = Modifier.height(if (isTablet) 32.dp else 24.dp))

        when (downloadState) {
            DownloadState.Initial -> {
                CommonButton(
                    buttonText = "Download lesson",
                    mainColor = lightNavyBlue,
                    shadowColor = navyBlue,
                    textColor = white,
                    onClick = {
                        val request = OneTimeWorkRequestBuilder<DownloadLessonWorker>()
                            .setInputData(
                                workDataOf(
                                    "chapter_id" to chapter.id,
                                    "level_id" to levelId
                                )
                            )
                            .build()

                        workManager.enqueue(request)
                        workerId = request.id
                        downloadState = DownloadState.Downloading
                    }
                )
            }

            DownloadState.Downloading -> {
                // Same as iOS: a plain "Downloading..." label, no spinner
                Text(
                    text = "Downloading...",
                    color = navyBlue,
                    fontSize = if (isTablet) 20.sp else 16.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }

            DownloadState.Cached -> {
                CommonButton(
                    buttonText = "Start lesson",
                    mainColor = lightNavyBlue,
                    textColor = white,
                    shadowColor = navyBlue,
                    onClick = {
                        coroutineScope.launch {
                            startLessonIfAllowed()
                        }
                    }
                )
            }

            DownloadState.Downloaded -> {
                LaunchedEffect(Unit) {
                    startLessonIfAllowed()
                }
            }

            DownloadState.Error -> {
                Text(
                    text = "Download Failed", 
                    color = Color.Red,
                    fontSize = if (isTablet) 20.sp else 16.sp,
                    fontFamily = alifbaFont,
                    fontWeight = FontWeight.Bold
                )
                CommonButton(
                    buttonText = "Retry",
                    mainColor = lightNavyBlue,
                    textColor = white,
                    shadowColor = navyBlue,
                    onClick = {
                        downloadState = DownloadState.Initial
                        workerId = null
                    }
                )
            }
        }

        if (showDailyLimitDialog) {
            DailyLessonLimitDialog(
                onDismiss = { showDailyLimitDialog = false },
                avatarRes = avatarRes
            )
        }
    }
}

fun getAvatarImages(avatarName: String): Int {
    return when (avatarName) {
        "Deenasaur" -> R.drawable.deenasaur
        "Duallama" -> R.drawable.duallama
        "Firdawsaur" -> R.drawable.firdawsaur
        "Ihsaninguin" -> R.drawable.ihsaninguin
        "Imamoth" -> R.drawable.imamoth
        "Khilafox" -> R.drawable.khilafox
        "Shukraf" -> R.drawable.shukraf
        "Jannah Bee", "Jannahbee" -> R.drawable.jannahbee
        "Qadragon" -> R.drawable.qadragon
        "Sabracorn" -> R.drawable.sabracorn
        "Sadiqling" -> R.drawable.sadiqling
        "Sidqhog" -> R.drawable.sidqhog
        else -> R.drawable.avatar9
    }
}

sealed class DownloadState {
    data object Initial : DownloadState()
    data object Downloading : DownloadState()
    data object Cached : DownloadState()
    object Downloaded : DownloadState()
    object Error : DownloadState()
}

