package com.alifba.alifba.presenation.onboarding

import android.graphics.BitmapFactory
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import coil.compose.AsyncImage
import com.alifba.alifba.presenation.paywall.Marquee
import com.alifba.alifba.presenation.write.WriteBook
import com.alifba.alifba.presenation.write.WriteMeetStep
import com.alifba.alifba.presenation.write.WriteTraceStep
import android.Manifest
import android.annotation.SuppressLint
import android.app.Activity
import android.app.TimePickerDialog
import android.content.Context
import android.content.ContextWrapper
import android.content.pm.PackageManager
import android.os.Build
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.only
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
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import com.alifba.alifba.presenation.write.writeWiggle
import com.alifba.alifba.presenation.write.writeTap
import com.alifba.alifba.presenation.write.writeCard
import com.alifba.alifba.presenation.write.WriteWord
import com.alifba.alifba.presenation.write.WriteTheme
import com.alifba.alifba.presenation.write.WriteSoundButton
import kotlinx.coroutines.launch
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.animation.core.Animatable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.DisposableEffect
import com.alifba.alifba.presenation.write.WriteSounds
import com.alifba.alifba.presenation.write.WriteDarkBar
import com.alifba.alifba.presenation.write.WriteArabic
import androidx.compose.material.icons.rounded.FormatQuote
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.BiasAlignment
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.hilt.navigation.compose.hiltViewModel
import com.alifba.alifba.R
import com.alifba.alifba.data.models.Story
import com.alifba.alifba.presenation.home.layout.settings.SettingsDivider
import com.alifba.alifba.presenation.home.layout.settings.SettingsGroup
import com.alifba.alifba.presenation.stories.AudioPlayerViewModel
import com.alifba.alifba.service.LessonReminderReceiver
import com.alifba.alifba.ui_components.widgets.AnswerCard
import com.alifba.alifba.ui_components.widgets.AnswerState
import com.alifba.alifba.ui_components.widgets.AuthTextField
import com.alifba.alifba.ui_components.widgets.AuthTheme
import com.alifba.alifba.ui_components.widgets.DotLottieView
import com.alifba.alifba.ui_components.widgets.LessonButtonKind
import com.alifba.alifba.ui_components.widgets.LessonCircleButton
import com.alifba.alifba.ui_components.widgets.LessonPrimaryButton
import com.alifba.alifba.ui_components.widgets.LessonTheme
import com.alifba.alifba.ui_components.widgets.buttons.SoundEffectManager
import com.alifba.alifba.utils.ReminderPreferences
import kotlinx.coroutines.delay

enum class OnboardingQuestionType {
    PictureMcq,
    TextMcq,
    FillBlank
}

data class OnboardingQuestion(
    val id: String,
    val type: OnboardingQuestionType,
    val speech: String? = null,
    val prompt: String? = null,
    val options: List<String>,
    val correctAnswer: String,
    val valueBanner: String,
    val showAudioHint: Boolean = false,
    val pictureResources: List<Int> = emptyList(),
    /** One picture above the answers (the picture question has one on each answer instead) */
    val picture: Int? = null
)

data class HabitTimeOption(
    val label: String,
    val hour: Int,
    val minute: Int
)

data class Testimonial(val quote: String, val author: String)

enum class PlayKind(val text: String, val ink: Color) {
    Journey("Journey", Color(0xFF2F48B8)),
    Game("Mini game", Color(0xFF146C38)),
    Colouring("Colouring", Color(0xFF5B3BB8))
}

data class PlayTile(val kind: PlayKind, val image: Int, val title: String)

// title doubles as the stored selection key (OnboardingUiState.selectedMotivations), so keep
// the wording stable even if the icon or description changes.
data class MotivationOption(val title: String, val description: String, val picture: OnboardingPicture)

/**
 * The small picture at the start of a row: a drawable, or one of the garden's own files. No [tile] colour behind a round
 * sticker, which brings its own. [fills]: a photo-like picture that covers its tile, instead of sitting inside it.
 */
data class OnboardingPicture(val image: Int = 0, val garden: String? = null, val tile: Color? = null, val fills: Boolean = false)

object OnboardingCopy {
    // 16 screens in all, the same order as iOS (OnboardingView.swift)
    const val lastStepIndex = 15
    const val howItWorksStep = 2
    const val baaStep = 6
    const val storiesStep = 7
    const val playStep = 8
    const val gardenStep = 9
    const val testimonialStep = 10
    const val loadingStep = 11
    const val planStep = 12
    const val quoteStep = 13
    const val habitStep = 14
    const val notificationStep = 15

    // The three quiz questions are screens 4 to 6
    val quizStepToQuestionIndex: Map<Int, Int> = mapOf(3 to 0, 4 to 1, 5 to 2)

    /**
     * Nine of the Write tab's words with their pictures, right to left, so each row is listed from its left end.
     * iOS: arabicWords.
     */
    val arabicWords: List<List<Pair<String, Int>>> = listOf(
        listOf("shams" to R.drawable.write_join_sun, "masjid" to R.drawable.write_join_masjid, "kitaab" to R.drawable.write_join_book),
        listOf("samak" to R.drawable.write_join_fish, "tuffaah" to R.drawable.write_join_apple, "qamar" to R.drawable.write_join_moon),
        listOf("qittah" to R.drawable.write_join_cat, "qalb" to R.drawable.write_join_heart, "feel" to R.drawable.write_join_elephant)
    )

    /** The Arabic step's pages: meet Baa, trace it, the letters, build a word, the words */
    const val arabicPages = 5

    /** The Play cards on the "Play and learn" screen, two rows drifting in opposite directions */
    val playRows: List<List<PlayTile>> = listOf(
        listOf(
            PlayTile(PlayKind.Journey, R.drawable.onboarding_play_hajj, "Hajj walk-through"),
            PlayTile(PlayKind.Game, R.drawable.onboarding_play_kitchen, "Sunnah kitchen"),
            PlayTile(PlayKind.Journey, R.drawable.onboarding_play_seerah, "Seerah river"),
            PlayTile(PlayKind.Game, R.drawable.onboarding_play_nature, "Signs in nature"),
            PlayTile(PlayKind.Colouring, R.drawable.onboarding_play_holy_places, "Colour holy places"),
            PlayTile(PlayKind.Game, R.drawable.onboarding_play_gates, "Gates of Jannah")
        ),
        listOf(
            PlayTile(PlayKind.Game, R.drawable.onboarding_play_zoo, "Quran zoo"),
            PlayTile(PlayKind.Game, R.drawable.onboarding_play_water, "Wonders of water"),
            PlayTile(PlayKind.Journey, R.drawable.onboarding_play_umrah, "Umrah walk-through"),
            PlayTile(PlayKind.Game, R.drawable.onboarding_play_discoverers, "Muslim discoverers"),
            PlayTile(PlayKind.Colouring, R.drawable.onboarding_play_kind_hearts, "Colour kind hearts"),
            PlayTile(PlayKind.Journey, R.drawable.onboarding_play_prophets, "Prophets' trail")
        )
    )

    /** The plan on screen 13, under the big Arabic card: everything else the app offers, with no dates or promises */
    fun planRows(childName: String): List<Triple<OnboardingPicture, String, String>> = listOf(
        Triple(OnboardingPicture(R.drawable.sticker_quran), "Short daily lessons", "Islamic lessons in a few minutes a day"),
        Triple(OnboardingPicture(R.drawable.onboarding_story_ark, fills = true), "Audio stories", "Stories of the Prophets, perfect for bedtime"),
        Triple(OnboardingPicture(R.drawable.zoo_elephant, tile = Color(0xFFDFF1FB)), "Mini games", "Journeys, games and colouring"),
        Triple(OnboardingPicture(garden = "garden_tulip", tile = Color(0xFFE6F7EC)), "$childName's garden", "It grows with every lesson")
    )

    const val bedtimeHadith = "The Prophet ﷺ said: 'Whoever recites the last two verses of " +
        "Surat al-Baqarah at night, they will be sufficient for him.'"
    const val bedtimeHadithAttribution = "Sahih al-Bukhari 5009, Sahih Muslim 807"

    val testimonialSarah = Testimonial(
        quote = "My kids actually ask for their \"Alifba time\" before bed. The audio stories " +
            "about the Prophets are their favourite.",
        author = "Sarah K., parent of two"
    )

    val quoteScreenAttribution = "Qur'an 31:17"
    const val quoteScreenVerse = "O my dear son! Establish prayer, encourage what is good and " +
        "forbid what is evil, and endure patiently whatever befalls you. Surely this is a " +
        "resolve to aspire to."

    val motivationOptions: List<MotivationOption> = listOf(
        MotivationOption(
            title = "Build a daily Islamic routine",
            description = "Make a little learning part of every day",
            picture = OnboardingPicture(R.drawable.sticker_lantern)
        ),
        MotivationOption(
            title = "Build better Islamic habits",
            description = "Kindness, gratitude and good manners",
            picture = OnboardingPicture(R.drawable.dish_iftar_dates, tile = Color(0xFFFFF3D6))
        ),
        MotivationOption(
            title = "Read and write Arabic",
            description = "Letters, real words, then a first sentence",
            picture = OnboardingPicture(R.drawable.write_shape_02, tile = Color(0xFFFFF3D6))
        ),
        MotivationOption(
            title = "Teach Prophets' stories",
            description = "Audio stories they'll remember",
            picture = OnboardingPicture(R.drawable.sticker_ark)
        ),
        MotivationOption(
            title = "Reduce passive screen time",
            description = "Swap mindless scrolling for learning",
            picture = OnboardingPicture(garden = "garden_kite", tile = Color(0xFFDFF1FB))
        ),
        MotivationOption(
            title = "All of the above",
            description = "Show me everything Alifba offers",
            picture = OnboardingPicture(garden = "garden_tulip", tile = Color(0xFFE6F7EC))
        )
    )

    val questions: List<OnboardingQuestion> = listOf(
        OnboardingQuestion(
            id = "yunus_whale",
            type = OnboardingQuestionType.PictureMcq,
            speech = "What swallowed Prophet Yunus (AS)?",
            options = listOf("Whale", "Snake", "Elephant", "Camel"),
            correctAnswer = "Whale",
            valueBanner = "Visual learning helps kids remember Islamic concepts more easily.",
            pictureResources = listOf(
                R.drawable.whale,
                R.drawable.snake,
                R.drawable.elephant,
                R.drawable.camel
            )
        ),
        OnboardingQuestion(
            id = "nuh_ark",
            type = OnboardingQuestionType.TextMcq,
            speech = "Which Prophet was commanded to build the Ark?",
            options = listOf("Musa (AS)", "Nuh (AS)", "Isa (AS)"),
            correctAnswer = "Nuh (AS)",
            valueBanner = "Kids learn through memorable Islamic audio stories.",
            showAudioHint = true,
            picture = R.drawable.onboarding_story_ark
        ),
        OnboardingQuestion(
            id = "eid_adha",
            type = OnboardingQuestionType.FillBlank,
            speech = "Complete the sentence!",
            prompt = "We celebrate Eid ul-Adha in the month of [ ______ ].",
            options = listOf("Ramadan", "Dhul Hijjah", "Muharram"),
            correctAnswer = "Dhul Hijjah",
            valueBanner = "Interactive activities keep little learners focused and engaged.",
            picture = R.drawable.sticker_kaaba
        )
    )

    val loadingMessages: List<String> = listOf(
        "Personalising bite-sized Islamic lessons...",
        "Preparing audio stories they'll remember...",
        "Choosing quizzes that make learning fun...",
        "Setting up a gentle daily habit...",
        "Finding lessons that match your goals...",
        "Adding Prophet stories to the path...",
        "Getting a garden ready to grow...",
        "Making the first week easy to start..."
    )

    val habitOptions: List<HabitTimeOption> = listOf(
        HabitTimeOption("After School - 6:00 PM", 18, 0),
        HabitTimeOption("Before Bedtime - 9:00 PM", 21, 0),
        HabitTimeOption("Custom Time", 18, 30)
    )
}

@Composable
fun OnboardingScreen(
    onComplete: (childName: String) -> Unit,
    onExit: () -> Unit,
    /** QA only: open the flow at this screen, for screenshots */
    startStep: Int = 0,
    viewModel: OnboardingViewModel = hiltViewModel(),
    audioPlayerViewModel: AudioPlayerViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsState()
    val currentStory by audioPlayerViewModel.currentStory.collectAsState()
    val isAudioPlaying by audioPlayerViewModel.isPlaying.collectAsState()
    val isAudioLoading by audioPlayerViewModel.isLoading.collectAsState()
    val audioError by audioPlayerViewModel.error.collectAsState()

    LaunchedEffect(Unit) {
        if (startStep > 0) viewModel.jumpTo(startStep)
    }

    Box(modifier = Modifier.fillMaxSize()) {
        // One place on every screen, by day; the bedtime screen is the same place at night
        val night = state.stepIndex == OnboardingCopy.storiesStep
        // On leaving a page with the story: also when it is still loading, so it can't start on a later one
        val quietStory: () -> Unit = {
            if (audioPlayerViewModel.isPlaying.value) audioPlayerViewModel.pause()
            else if (audioPlayerViewModel.isLoading.value) audioPlayerViewModel.stopAndClearAudio()
        }
        var arabicPage by rememberSaveable { mutableIntStateOf(0) }
        val arabicNow = if (state.stepIndex == OnboardingCopy.baaStep) arabicPage else 0
        LaunchedEffect(state.stepIndex, arabicNow) { viewModel.stepViewed(state.stepIndex, arabicNow) }
        // The voice for the Arabic pages, fetched while the first screens are filled in
        val appContext = LocalContext.current.applicationContext
        LaunchedEffect(Unit) {
            val book = WriteBook.get(appContext)
            WriteSounds.load(appContext, book.voice)
            val bayt = book.word("bayt")
            val words = listOf(bayt, book.word("moonsentence")) + OnboardingCopy.arabicWords.flatten().map { book.word(it.first) }
            WriteSounds.prefetch(listOf(book.letter(2)), others = words.map { it.clip } + bayt.letters(book).map { it.letterClip })
        }
        WriteDarkBar(night)
        Crossfade(
            targetState = night,
            animationSpec = tween(durationMillis = 350),
            label = "onboardingBackground"
        ) { OnboardingBackground(night = it) }
        Column(
            modifier = Modifier
                .fillMaxSize()
                // Top and sides only: each screen handles the bottom inset (and the keyboard) itself so
                // its pinned button and the feedback sheet can reach the screen edge.
                .windowInsetsPadding(
                    WindowInsets.safeDrawing.only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal)
                )
        ) {
            val quizQuestionIndex = OnboardingCopy.quizStepToQuestionIndex[state.stepIndex]
            // Round back button and a plain progress bar.
            OnboardingTopBar(
                current = state.stepIndex + 1,
                total = OnboardingCopy.lastStepIndex + 1,
                within = if (state.stepIndex == OnboardingCopy.baaStep) arabicPage.toFloat() / OnboardingCopy.arabicPages else 0f,
                onBack = {
                    if (state.stepIndex == OnboardingCopy.baaStep && arabicPage > 0) {
                        WriteSounds.stop()
                        arabicPage -= 1
                    } else if (!viewModel.previousStep()) {
                        onExit()
                    }
                }
            )
            Box(modifier = Modifier.weight(1f)) {
                when {
                    state.stepIndex == 0 -> ChildNameOnboardingScreen(
                        childName = state.childName,
                        onChildNameChange = viewModel::setChildName,
                        onContinue = viewModel::nextStep
                    )
                    state.stepIndex == 1 -> MotivationOnboardingScreen(
                        selectedMotivations = state.selectedMotivations,
                        onMotivationSelected = viewModel::toggleMotivation,
                        onContinue = viewModel::nextStep
                    )
                    state.stepIndex == OnboardingCopy.howItWorksStep -> HowItWorksScreen(
                        childName = state.childName,
                        onContinue = viewModel::nextStep
                    )
                    quizQuestionIndex != null -> {
                        val question = OnboardingCopy.questions[quizQuestionIndex]
                        if (question.showAudioHint) {
                            LaunchedEffect(question.id) {
                                viewModel.loadAudioPreviewStory()
                            }
                            DisposableEffect(question.id) { onDispose(quietStory) }
                        }
                        OnboardingQuizScreen(
                            question = question,
                            questionNumber = quizQuestionIndex + 1,
                            childName = state.childName,
                            audioPreviewStory = state.audioPreviewStory,
                            isAudioPreviewLoading = state.isAudioPreviewLoading ||
                                (isAudioLoading && currentStory?.documentId == state.audioPreviewStory?.documentId),
                            isAudioPreviewPlaying = isAudioPlaying && currentStory?.documentId == state.audioPreviewStory?.documentId,
                            audioPreviewError = state.audioPreviewError ?: audioError,
                            onAudioPreviewClick = { story ->
                                if (currentStory?.documentId == story.documentId) {
                                    if (isAudioPlaying) {
                                        audioPlayerViewModel.pause()
                                    } else {
                                        audioPlayerViewModel.play()
                                    }
                                } else {
                                    audioPlayerViewModel.loadStory(story, autoPlay = true)
                                }
                            },
                            onAudioPreviewRetry = viewModel::loadAudioPreviewStory,
                            onAnswered = { isCorrect ->
                                viewModel.answerQuestion(question.id, isCorrect)
                            },
                            onNext = {
                                viewModel.nextStep()
                            }
                        )
                    }
                    state.stepIndex == OnboardingCopy.baaStep -> BaaScreen(
                        childName = state.childName,
                        page = arabicPage,
                        onPage = { arabicPage = it },
                        onContinue = viewModel::nextStep
                    )
                    state.stepIndex == OnboardingCopy.storiesStep -> {
                        LaunchedEffect(Unit) { viewModel.loadAudioPreviewStory() }
                        DisposableEffect(Unit) { onDispose(quietStory) }
                        val current = currentStory?.documentId == state.audioPreviewStory?.documentId
                        OnboardingStoriesScreen(
                            story = state.audioPreviewStory,
                            isLoading = state.isAudioPreviewLoading || (isAudioLoading && current),
                            isPlaying = isAudioPlaying && current,
                            error = state.audioPreviewError ?: if (current) audioError else null,
                            onPlay = { story ->
                                if (currentStory?.documentId == story.documentId) {
                                    if (isAudioPlaying) audioPlayerViewModel.pause() else audioPlayerViewModel.play()
                                } else {
                                    audioPlayerViewModel.loadStory(story, autoPlay = true)
                                }
                            },
                            onRetry = viewModel::loadAudioPreviewStory,
                            onContinue = {
                                if (isAudioPlaying) audioPlayerViewModel.pause()
                                viewModel.nextStep()
                            }
                        )
                    }
                    state.stepIndex == OnboardingCopy.playStep -> OnboardingPlayScreen(
                        onContinue = viewModel::nextStep
                    )
                    state.stepIndex == OnboardingCopy.gardenStep -> OnboardingGardenScreen(
                        childName = state.childName,
                        onContinue = viewModel::nextStep
                    )
                    state.stepIndex == OnboardingCopy.testimonialStep -> TestimonialScreen(
                        testimonial = OnboardingCopy.testimonialSarah,
                        onContinue = viewModel::nextStep
                    )
                    state.stepIndex == OnboardingCopy.loadingStep -> OnboardingLoadingScreen(
                        childName = state.childName,
                        onFinished = viewModel::nextStep
                    )
                    state.stepIndex == OnboardingCopy.planStep -> PlanScreen(
                        childName = state.childName,
                        onContinue = viewModel::nextStep
                    )
                    state.stepIndex == OnboardingCopy.quoteStep -> QuoteScreen(
                        childName = state.childName,
                        onContinue = viewModel::nextStep
                    )
                    state.stepIndex == OnboardingCopy.habitStep -> HabitBuilderScreen(
                        childName = state.childName,
                        selectedHabitTime = state.selectedHabitTime,
                        selectedReminderHour = state.selectedReminderHour,
                        selectedReminderMinute = state.selectedReminderMinute,
                        onHabitSelected = viewModel::selectHabitTime,
                        onContinue = viewModel::nextStep
                    )
                    state.stepIndex == OnboardingCopy.notificationStep -> NotificationPrePromptScreen(
                        childName = state.childName,
                        reminderHour = state.selectedReminderHour,
                        reminderMinute = state.selectedReminderMinute,
                        // Onboarding ends here and goes straight to sign-up. Why Alifba and the
                        // paywall come after sign-up, from Home (HomeScreenGate)
                        onRemindMe = {
                            viewModel.finished(remind = true)
                            onComplete(state.childName)
                        },
                        onSkip = {
                            viewModel.finished(remind = false)
                            // No permission prompt and no reminder scheduled
                            onComplete(state.childName)
                        }
                    )
                }
            }
        }
    }
}

// ---------------------------------------------------------------------------------------------
// Shell: top bar, scaffold, shared pieces
// ---------------------------------------------------------------------------------------------

@Composable
private fun OnboardingBackground(night: Boolean) {
    val screen = LocalConfiguration.current
    // The wide pictures are for tablets, where the phone ones would be nearly all meadow
    val wide = screen.screenWidthDp.toFloat() / screen.screenHeightDp > 0.62f
    Image(
        painter = painterResource(
            id = when {
                night && wide -> R.drawable.onboarding_bg_night_wide
                night -> R.drawable.onboarding_bg_night
                wide -> R.drawable.onboarding_bg_day_wide
                else -> R.drawable.onboarding_bg_day
            }
        ),
        contentDescription = null,
        contentScale = ContentScale.Crop,
        // From the bottom, so the meadow always shows and only sky is cut off
        alignment = Alignment.BottomCenter,
        modifier = Modifier.fillMaxSize()
    )
}

@Composable
private fun OnboardingTopBar(
    current: Int,
    total: Int,
    /** How far through a step of several pages, 0 to 1 */
    within: Float = 0f,
    onBack: () -> Unit
) {
    val k = LessonTheme.scale()
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 20.dp, end = 20.dp, top = 12.dp, bottom = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        LessonCircleButton(
            iconRes = R.drawable.backarrow,
            contentDescription = "Back",
            onClick = onBack
        )
        val part by animateFloatAsState((current + within) / total.coerceAtLeast(1), tween(350), label = "onboardingProgress")
        Box(
            modifier = Modifier
                .weight(1f)
                .height((14 * k).dp)
                .clip(CircleShape)
                .background(LessonTheme.track)
                .clearAndSetSemantics { contentDescription = "Step $current of $total" }
        ) {
            Box(Modifier.fillMaxWidth(part).fillMaxHeight().background(LessonTheme.primary, CircleShape))
        }
    }
}

/**
 * Scrolling content with the primary action pinned underneath (above the nav bar / keyboard).
 * Content shorter than the screen is centred vertically, as on iOS; [centered] = false pins it
 * to the top. On tablets the column stops at 720dp, on phones at 560dp, also as on iOS.
 */
@Composable
private fun OnboardingScaffold(
    // Centred by default, as on iOS: short screens sit in the middle, not at the top
    centered: Boolean = true,
    bottom: @Composable ColumnScope.() -> Unit = {},
    content: @Composable ColumnScope.() -> Unit
) {
    BoxWithConstraints(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        val isTablet = maxWidth > 600.dp
        Column(
            modifier = Modifier
                .fillMaxHeight()
                .fillMaxWidth()
                .widthIn(max = if (isTablet) 720.dp else 560.dp)
                .padding(horizontal = LessonTheme.margin)
        ) {
            BoxWithConstraints(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                val minHeight = maxHeight
                val focusManager = LocalFocusManager.current
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = minHeight)
                        .verticalScroll(rememberScrollState())
                        // Tapping empty space drops the keyboard
                        .pointerInput(Unit) { detectTapGestures { focusManager.clearFocus() } },
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = if (centered) Arrangement.Center else Arrangement.Top,
                    content = content
                )
            }
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Bottom))
                    .padding(top = 8.dp, bottom = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                content = bottom
            )
        }
    }
}

/**
 * The size for a big picture that is [height] tall on a 912dp phone: smaller on short phones, so the words and the button
 * still fit, and bigger on tablets. iOS: OnboardingFit.
 */
@Composable
private fun fitTall(height: Float, least: Float = 0.5f): Float {
    val k = LessonTheme.scale()
    val room = (LocalConfiguration.current.screenHeightDp / k - 330f) / 582f
    return height * k * maxOf(room, least).coerceAtMost(1.05f)
}

/** The Moon beside a speech bubble; narrower phones leave more of the row for the words */
@Composable
private fun moonSize(): Float {
    val k = LessonTheme.scale()
    return (LocalConfiguration.current.screenWidthDp / k - 308f).coerceIn(84f, 112f) * k
}

/** One of the garden's own pictures */
@Composable
private fun gardenPicture(name: String): ImageBitmap? {
    val context = LocalContext.current
    return remember(name) {
        runCatching { context.assets.open("garden/$name.webp").use { BitmapFactory.decodeStream(it)?.asImageBitmap() } }.getOrNull()
    }
}

/** White frame and raised edge round a big picture */
private fun Modifier.pictureFrame(radius: Dp = 28.dp): Modifier {
    val shape = RoundedCornerShape(radius)
    return this
        .drawBehind {
            drawRoundRect(
                color = LessonTheme.lineEdge,
                topLeft = Offset(0f, LessonTheme.answerEdge.toPx()),
                cornerRadius = CornerRadius(radius.toPx())
            )
        }
        .clip(shape)
        .border(5.dp, Color.White, shape)
}

/** Small picture at the start of a row */
@Composable
private fun PictureTile(picture: OnboardingPicture, size: Float = 50f) {
    val k = LessonTheme.scale()
    val shape = if (picture.tile == null && !picture.fills) CircleShape else RoundedCornerShape(15.dp)
    val modifier = Modifier.fillMaxSize().padding(if (picture.tile == null) 0.dp else 3.dp)
    Box(Modifier.size((size * k).dp).clip(shape).background(picture.tile ?: Color.Transparent), contentAlignment = Alignment.Center) {
        if (picture.garden != null) {
            gardenPicture(picture.garden)?.let { Image(bitmap = it, contentDescription = null, modifier = modifier) }
        } else {
            Image(
                painter = painterResource(id = picture.image),
                contentDescription = null,
                contentScale = if (picture.fills) ContentScale.Crop else ContentScale.Fit,
                alignment = BiasAlignment(0f, if (picture.fills) -0.24f else 0f),
                modifier = modifier
            )
        }
    }
}

/** The empty or ticked circle at the end of a card */
@Composable
private fun ChoiceMark(selected: Boolean, ticks: Boolean = true) {
    val k = LessonTheme.scale()
    Box(
        modifier = Modifier
            .size((28 * k).dp)
            .background(if (selected) LessonTheme.primary else Color.White, CircleShape)
            .border(2.5.dp, if (selected) LessonTheme.primary else Color(0xFFB7C3DC), CircleShape),
        contentAlignment = Alignment.Center
    ) {
        if (selected && ticks) {
            Icon(Icons.Default.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size((17 * k).dp))
        } else if (selected) {
            Box(Modifier.size((10 * k).dp).background(Color.White, CircleShape))
        }
    }
}

/** White card with a 2dp border and a raised bottom edge */
@Composable
private fun RaisedPanel(
    modifier: Modifier = Modifier,
    radius: Dp = 24.dp,
    content: @Composable ColumnScope.() -> Unit
) {
    val shape = RoundedCornerShape(radius)
    val edge = LessonTheme.answerEdge
    Box(modifier = modifier.padding(bottom = edge)) {
        Box(modifier = Modifier.fillMaxWidth()) {
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .offset(y = edge)
                    .background(LessonTheme.lineEdge, shape)
            )
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color.White, shape)
                    .border(2.dp, LessonTheme.line, shape),
                content = content
            )
        }
    }
}

/** Padded raised card used for lists, quotes and the like */
@Composable
private fun OnboardingCard(
    modifier: Modifier = Modifier,
    padding: Dp = 18.dp,
    content: @Composable ColumnScope.() -> Unit
) {
    RaisedPanel(modifier = modifier.fillMaxWidth(), radius = LessonTheme.radius + 4.dp) {
        Column(modifier = Modifier.padding(padding), content = content)
    }
}

/** The Moon (animated) beside a white speech bubble with a small tail */
@Composable
private fun MascotSpeech(
    mascotName: String?,
    text: String,
    compact: Boolean = false
) {
    val k = LessonTheme.scale()
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (mascotName != null) {
            DotLottieView(
                name = mascotName,
                modifier = Modifier.size(moonSize().dp)
            )
        }
        Box(modifier = Modifier.weight(1f)) {
            RaisedPanel(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = text,
                    style = LessonTheme.question().copy(
                        fontSize = ((if (compact) 22 else 26) * k).sp,
                        textAlign = TextAlign.Start
                    ),
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 18.dp)
                )
            }
            if (mascotName != null) {
                BubbleTail(
                    modifier = Modifier
                        .align(Alignment.CenterStart)
                        .offset(x = (-11).dp)
                )
            }
        }
    }
}

/** Left-pointing notch on the speech bubble */
@Composable
private fun BubbleTail(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.size(width = 14.dp, height = 26.dp)) {
        val path = Path().apply {
            moveTo(size.width, 0f)
            lineTo(0f, size.height / 2f)
            lineTo(size.width, size.height)
        }
        drawPath(path, Color.White)
        drawPath(path, LessonTheme.line, style = Stroke(width = 2.dp.toPx(), join = StrokeJoin.Round))
        // Hides the bubble's own border where the tail joins it
        drawRect(
            color = Color.White,
            topLeft = Offset(size.width - 2.dp.toPx(), 4.dp.toPx()),
            size = Size(4.dp.toPx(), size.height - 8.dp.toPx())
        )
    }
}

/** Blue CONTINUE-style button; greyed out until the screen has what it needs */
@Composable
private fun PrimaryOnboardingButton(
    text: String,
    enabled: Boolean = true,
    onClick: () -> Unit
) {
    LessonPrimaryButton(
        title = text,
        kind = if (enabled) LessonButtonKind.Primary else LessonButtonKind.Disabled,
        onClick = onClick
    )
}

/** Small secondary action under the primary button ("Not now") */
@Composable
private fun OnboardingGhostButton(text: String, onClick: () -> Unit) {
    val k = LessonTheme.scale()
    Box(
        modifier = Modifier
            .padding(top = 14.dp)
            .height((52 * k).dp)
            .clip(CircleShape)
            .background(Color.White.copy(alpha = 0.85f))
            .clickable {
                SoundEffectManager.playClickSound()
                onClick()
            }
            .padding(horizontal = 44.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            style = LessonTheme.answer().copy(fontSize = (20 * k).sp, color = LessonTheme.primaryEdge)
        )
    }
}

/** Centred pill above a quiz question ("Question 2 of 5") */
@Composable
private fun QuestionPill(text: String) {
    val k = LessonTheme.scale()
    Text(
        text = text,
        style = LessonTheme.answer().copy(fontSize = (17 * k).sp, color = AuthTheme.badgeInk),
        modifier = Modifier
            .background(Color(0xFFFFF3D6), CircleShape)
            .padding(horizontal = 18.dp, vertical = 8.dp)
    )
}

// ---------------------------------------------------------------------------------------------
// Screens
// ---------------------------------------------------------------------------------------------

@Composable
fun ChildNameOnboardingScreen(
    childName: String,
    onChildNameChange: (String) -> Unit,
    onContinue: () -> Unit
) {
    val k = LessonTheme.scale()
    OnboardingScaffold(
        bottom = {
            PrimaryOnboardingButton(text = "Continue", enabled = childName.isNotBlank(), onClick = onContinue)
        }
    ) {
        Spacer(modifier = Modifier.height(10.dp))
        MascotSpeech(
            mascotName = "moonwave",
            text = "Assalamu alaikum! What's your child's name?"
        )
        Spacer(modifier = Modifier.height((36 * k).dp))
        AuthTextField(
            value = childName,
            onValueChange = onChildNameChange,
            label = "Child's name",
            placeholder = "Your child's name",
            icon = Icons.Outlined.Person,
            capitalization = KeyboardCapitalization.Words,
            imeAction = ImeAction.Done
        )
        Text(
            text = "You can add more children later.",
            style = LessonTheme.answer().copy(fontSize = (17 * k).sp, textAlign = TextAlign.Start),
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 10.dp, start = 4.dp)
        )
    }
}

@Composable
fun MotivationOnboardingScreen(
    selectedMotivations: Set<String>,
    onMotivationSelected: (String) -> Unit,
    onContinue: () -> Unit
) {
    OnboardingScaffold(
        bottom = {
            PrimaryOnboardingButton(
                text = "Continue",
                enabled = selectedMotivations.isNotEmpty(),
                onClick = onContinue
            )
        }
    ) {
        Spacer(modifier = Modifier.height(10.dp))
        MascotSpeech(
            mascotName = "moon_thinking",
            text = "What are you hoping to achieve with Alifba for your little one?",
            compact = true
        )
        Spacer(modifier = Modifier.height(18.dp))
        OnboardingCopy.motivationOptions.forEach { option ->
            MotivationOptionCard(
                option = option,
                selected = option.title in selectedMotivations,
                onToggle = { onMotivationSelected(option.title) }
            )
            Spacer(modifier = Modifier.height(5.dp))
        }
        Spacer(modifier = Modifier.height(8.dp))
    }
}

@Composable
private fun FeatureRow(picture: OnboardingPicture?, text: String) {
    val k = LessonTheme.scale()
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        if (picture != null) {
            PictureTile(picture)
        } else {
            Box(
                modifier = Modifier.size((50 * k).dp).background(Color(0xFFFFF3D6), RoundedCornerShape(15.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Filled.Star, contentDescription = null, tint = Color(0xFFF5B800), modifier = Modifier.size((34 * k).dp))
            }
        }
        Text(
            text = text,
            style = LessonTheme.answer().copy(fontSize = (19 * k).sp, textAlign = TextAlign.Start),
            modifier = Modifier.weight(1f)
        )
    }
}

// ---------------------------------------------------------------------------------------------
// Quiz
// ---------------------------------------------------------------------------------------------

@SuppressLint("UnusedBoxWithConstraintsScope")
@Composable
fun OnboardingQuizScreen(
    question: OnboardingQuestion,
    questionNumber: Int,
    childName: String,
    audioPreviewStory: Story? = null,
    isAudioPreviewLoading: Boolean = false,
    isAudioPreviewPlaying: Boolean = false,
    audioPreviewError: String? = null,
    onAudioPreviewClick: (Story) -> Unit = {},
    onAudioPreviewRetry: () -> Unit = {},
    onAnswered: (Boolean) -> Unit,
    onNext: () -> Unit
) {
    val context = LocalContext.current
    val k = LessonTheme.scale()
    val isPreview = LocalInspectionMode.current
    // What's picked but not checked yet, and what's locked in after CHECK
    var selectedAnswer by remember(question.id) { mutableStateOf<String?>(null) }
    var checkedAnswer by remember(question.id) { mutableStateOf<String?>(null) }
    val isChecked = checkedAnswer != null

    if (!isPreview) {
        LaunchedEffect(Unit) {
            SoundEffectManager.initialize(context)
        }
    }

    val pillText = buildString {
        append("Question $questionNumber of ${OnboardingCopy.questions.size}")
        if (question.type == OnboardingQuestionType.FillBlank) append(" · Fill the gap")
    }

    Box(modifier = Modifier.fillMaxSize()) {
        OnboardingScaffold(
            bottom = {
                // The feedback sheet takes this slot once the answer is checked
                Box(modifier = Modifier.alpha(if (isChecked) 0f else 1f)) {
                    PrimaryOnboardingButton(
                        text = "Check",
                        enabled = selectedAnswer != null && !isChecked,
                        onClick = {
                            val answer = selectedAnswer ?: return@PrimaryOnboardingButton
                            checkedAnswer = answer
                            val isCorrect = answer == question.correctAnswer
                            onAnswered(isCorrect)
                            if (!isPreview) {
                                if (isCorrect) SoundEffectManager.playCorrectSound() else SoundEffectManager.playWrongSound()
                            }
                        }
                    )
                }
            }
        ) {
            Spacer(modifier = Modifier.height(16.dp))
            QuestionPill(pillText)

            if (question.type != OnboardingQuestionType.FillBlank) {
                question.speech?.let {
                    Text(
                        text = it,
                        style = LessonTheme.question().copy(fontSize = (29 * k).sp, lineHeight = 1.3.em),
                        modifier = Modifier.padding(top = 14.dp, start = 4.dp, end = 4.dp)
                    )
                }
            }

            if (question.picture != null) {
                if (question.type == OnboardingQuestionType.FillBlank) {
                    // A round sticker
                    Image(
                        painter = painterResource(id = question.picture),
                        contentDescription = null,
                        modifier = Modifier.padding(top = 16.dp).size(fitTall(176f).dp)
                    )
                } else {
                    Image(
                        painter = painterResource(id = question.picture),
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        alignment = BiasAlignment(0f, -0.24f),
                        modifier = Modifier
                            .padding(top = 18.dp)
                            .size(fitTall(280f, least = 0.75f).dp, fitTall(184f).dp)
                            .pictureFrame(24.dp)
                    )
                }
            }

            if (question.showAudioHint) {
                AudioHintButton(
                    story = audioPreviewStory,
                    isLoading = isAudioPreviewLoading,
                    isPlaying = isAudioPreviewPlaying,
                    error = audioPreviewError,
                    onClick = { if (audioPreviewStory != null) onAudioPreviewClick(audioPreviewStory) else onAudioPreviewRetry() }
                )
            }

            Spacer(
                modifier = Modifier.height(
                    if (question.picture != null) 22.dp else if (question.type == OnboardingQuestionType.FillBlank) 18.dp else 26.dp
                )
            )

            val onSelected: (String?) -> Unit = { if (!isChecked) selectedAnswer = it }
            when (question.type) {
                OnboardingQuestionType.PictureMcq -> PictureQuestionOptions(
                    question = question,
                    selected = selectedAnswer,
                    checked = checkedAnswer,
                    onSelected = onSelected
                )
                OnboardingQuestionType.TextMcq -> TextQuestionOptions(
                    question = question,
                    selected = selectedAnswer,
                    checked = checkedAnswer,
                    onSelected = onSelected
                )
                OnboardingQuestionType.FillBlank -> FillBlankQuestion(
                    question = question,
                    selected = selectedAnswer,
                    checked = checkedAnswer,
                    onSelected = onSelected
                )
            }
            Spacer(modifier = Modifier.height(16.dp))
        }

        AnimatedVisibility(
            visible = isChecked,
            modifier = Modifier.align(Alignment.BottomCenter),
            enter = slideInVertically { it } + fadeIn(),
            exit = slideOutVertically { it } + fadeOut()
        ) {
            val correct = checkedAnswer == question.correctAnswer
            OnboardingFeedbackSheet(
                isCorrect = correct,
                title = if (correct) "Masha'Allah, $childName!" else "Good try, $childName!",
                message = if (correct) {
                    question.valueBanner
                } else {
                    "The answer is ${question.correctAnswer}. ${question.valueBanner}"
                },
                onContinue = onNext
            )
        }
    }
}

/** Card state for an option, given what's selected / checked */
private fun optionState(option: String, selected: String?, checked: String?, correct: String): AnswerState {
    if (checked != null) {
        if (option == correct) return AnswerState.Correct
        if (option == checked) return AnswerState.Wrong
    }
    return if (checked == null && option == selected) AnswerState.Selected else AnswerState.Normal
}

@Composable
private fun ResultBadge(state: AnswerState, modifier: Modifier = Modifier) {
    val k = LessonTheme.scale()
    Box(
        modifier = modifier
            .size((28 * k).dp)
            .background(if (state == AnswerState.Correct) LessonTheme.correct else LessonTheme.wrong, CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = if (state == AnswerState.Correct) Icons.Filled.Check else Icons.Filled.Close,
            contentDescription = null,
            tint = Color.White,
            modifier = Modifier.size((17 * k).dp)
        )
    }
}

@Composable
private fun PictureQuestionOptions(
    question: OnboardingQuestion,
    selected: String?,
    checked: String?,
    onSelected: (String?) -> Unit
) {
    val k = LessonTheme.scale()
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        question.options.chunked(2).forEachIndexed { rowIndex, rowOptions ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                rowOptions.forEachIndexed { itemIndex, option ->
                    val imageIndex = rowIndex * 2 + itemIndex
                    val state = optionState(option, selected, checked, question.correctAnswer)
                    // The weight has to sit on the Row's direct child, so the card gets a wrapper
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .alpha(if (checked != null && state == AnswerState.Normal) 0.5f else 1f)
                    ) {
                        AnswerCard(
                            state = state,
                            modifier = Modifier.fillMaxWidth().height((168 * k).dp),
                            enabled = checked == null,
                            onClick = { onSelected(option) }
                        ) { labelColor ->
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Image(
                                    painter = painterResource(
                                        id = question.pictureResources.getOrElse(imageIndex) { R.drawable.qna }
                                    ),
                                    contentDescription = option,
                                    contentScale = ContentScale.Fit,
                                    modifier = Modifier.height((100 * k).dp)
                                )
                                Text(
                                    text = option,
                                    style = LessonTheme.answer().copy(fontSize = (22 * k).sp, color = labelColor),
                                    maxLines = 1
                                )
                            }
                            if (checked != null && (state == AnswerState.Correct || state == AnswerState.Wrong)) {
                                ResultBadge(
                                    state = state,
                                    modifier = Modifier.align(Alignment.TopEnd).padding(8.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TextQuestionOptions(
    question: OnboardingQuestion,
    selected: String?,
    checked: String?,
    onSelected: (String?) -> Unit
) {
    val k = LessonTheme.scale()
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        question.options.forEach { option ->
            val state = optionState(option, selected, checked, question.correctAnswer)
            Box(modifier = Modifier.alpha(if (checked != null && state == AnswerState.Normal) 0.5f else 1f)) {
                AnswerCard(
                    state = state,
                    modifier = Modifier.fillMaxWidth().heightIn(min = (66 * k).dp),
                    enabled = checked == null,
                    onClick = { onSelected(option) }
                ) { labelColor ->
                    Text(
                        text = option,
                        style = LessonTheme.answer().copy(fontSize = (22 * k).sp, color = labelColor),
                        modifier = Modifier.padding(horizontal = 48.dp, vertical = 14.dp)
                    )
                    if (checked != null && (state == AnswerState.Correct || state == AnswerState.Wrong)) {
                        ResultBadge(
                            state = state,
                            modifier = Modifier.align(Alignment.CenterEnd).padding(end = 14.dp)
                        )
                    }
                }
            }
        }
    }
}

/** Sentence card with an inline blank, plus the answer chips underneath */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun FillBlankQuestion(
    question: OnboardingQuestion,
    selected: String?,
    checked: String?,
    onSelected: (String?) -> Unit
) {
    val k = LessonTheme.scale()
    val pieces = (question.prompt ?: "").split("[ ______ ]")
    val before = pieces.firstOrNull().orEmpty().split(" ").filter { it.isNotBlank() }
    val rest = pieces.getOrNull(1).orEmpty().split(" ").filter { it.isNotBlank() }
    // A full stop right after the blank stays on the blank's line instead of wrapping alone
    val stop = rest.firstOrNull()?.takeIf { word -> word.none { it.isLetterOrDigit() } }
    val after = if (stop == null) rest else rest.drop(1)
    val rowHeight = (46 * k).dp
    val blankState = when {
        checked == null -> AnswerState.Selected
        checked == question.correctAnswer -> AnswerState.Correct
        else -> AnswerState.Wrong
    }

    Column(verticalArrangement = Arrangement.spacedBy(22.dp)) {
        OnboardingCard(padding = 20.dp) {
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                @Composable
                fun Word(word: String) {
                    Box(modifier = Modifier.height(rowHeight), contentAlignment = Alignment.Center) {
                        Text(text = word, style = LessonTheme.question().copy(fontSize = (27 * k).sp))
                    }
                }
                before.forEach { Word(it) }
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    if (selected != null) {
                        // The chosen chip sits in the sentence; tap it to take it back
                        Box(
                            modifier = Modifier
                                .height(rowHeight)
                                .clip(RoundedCornerShape(14.dp))
                                .background(
                                    when (blankState) {
                                        AnswerState.Correct -> LessonTheme.correctTint
                                        AnswerState.Wrong -> LessonTheme.wrongTint
                                        else -> LessonTheme.sky
                                    }
                                )
                                .border(2.dp, blankState.border, RoundedCornerShape(14.dp))
                                .clickable(enabled = checked == null) { onSelected(null) }
                                .padding(horizontal = 14.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = selected,
                                style = LessonTheme.question().copy(fontSize = (27 * k).sp, color = blankState.text)
                            )
                        }
                    } else {
                        Box(
                            modifier = Modifier.height(rowHeight).width((100 * k).dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Box(
                                modifier = Modifier
                                    .offset(y = (13 * k).dp)
                                    .fillMaxWidth()
                                    .height(4.dp)
                                    .background(LessonTheme.blankLine, RoundedCornerShape(2.dp))
                            )
                        }
                    }
                    stop?.let { Word(it) }
                }
                after.forEach { Word(it) }
            }
        }

        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterHorizontally),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            question.options.forEach { option ->
                if (selected == option) {
                    // The chip has moved into the sentence; leave a dashed slot behind
                    Box(
                        modifier = Modifier
                            .padding(bottom = LessonTheme.answerEdge)
                            .height((56 * k).dp)
                            .clip(RoundedCornerShape(18.dp))
                            .background(LessonTheme.track.copy(alpha = 0.6f))
                            .drawBehind {
                                drawRoundRect(
                                    color = Color(0xFFC4CADB),
                                    cornerRadius = CornerRadius(18.dp.toPx()),
                                    style = Stroke(
                                        width = 2.dp.toPx(),
                                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(16f, 12f))
                                    )
                                )
                            }
                            .padding(horizontal = 24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = option,
                            style = LessonTheme.answer().copy(fontSize = (22 * k).sp, color = Color(0xFFA3A9BC))
                        )
                    }
                } else {
                    Box(modifier = Modifier.alpha(if (checked != null) 0.5f else 1f)) {
                        AnswerCard(
                            state = AnswerState.Normal,
                            modifier = Modifier.height((56 * k).dp),
                            enabled = checked == null,
                            onClick = { onSelected(option) }
                        ) { labelColor ->
                            Text(
                                text = option,
                                style = LessonTheme.answer().copy(fontSize = (22 * k).sp, color = labelColor),
                                modifier = Modifier.padding(horizontal = 24.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

/** Bottom sheet after CHECK: the Moon, a personal line and one sentence about why it matters */
@Composable
private fun OnboardingFeedbackSheet(
    isCorrect: Boolean,
    title: String,
    message: String,
    onContinue: () -> Unit
) {
    val k = LessonTheme.scale()
    val ink = if (isCorrect) LessonTheme.correctText else LessonTheme.wrongText
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                if (isCorrect) LessonTheme.correctTint else LessonTheme.wrongTint,
                RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
            )
            .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Bottom))
            .padding(start = LessonTheme.margin, end = LessonTheme.margin, top = 22.dp, bottom = 14.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
            Image(
                painter = painterResource(id = R.drawable.moon_progress_thumb),
                contentDescription = null,
                modifier = Modifier
                    .size((70 * k).dp)
                    .background(LessonTheme.sky, RoundedCornerShape(18.dp))
                    .padding(8.dp)
            )
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = title,
                    style = LessonTheme.question().copy(
                        fontSize = (29 * k).sp,
                        color = ink,
                        textAlign = TextAlign.Start
                    )
                )
                Text(
                    text = message,
                    style = LessonTheme.story().copy(
                        fontSize = (18 * k).sp,
                        color = ink.copy(alpha = 0.85f),
                        textAlign = TextAlign.Start,
                        lineHeight = 1.3.em
                    )
                )
            }
        }
        LessonPrimaryButton(
            title = "Continue",
            kind = if (isCorrect) LessonButtonKind.Correct else LessonButtonKind.Wrong,
            onClick = onContinue
        )
    }
}

@Composable
private fun AudioHintButton(
    story: Story?,
    isLoading: Boolean,
    isPlaying: Boolean,
    error: String?,
    onClick: () -> Unit
) {
    val k = LessonTheme.scale()
    Row(
        modifier = Modifier
            .padding(top = 14.dp)
            .clip(CircleShape)
            .background(Color.White.copy(alpha = 0.92f))
            .border(2.dp, LessonTheme.line, CircleShape)
            .clickable(enabled = !isLoading, onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        if (isLoading) {
            CircularProgressIndicator(
                color = LessonTheme.primary,
                strokeWidth = 2.dp,
                modifier = Modifier.size(20.dp)
            )
        } else {
            Icon(
                imageVector = if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                contentDescription = null,
                tint = LessonTheme.primary,
                modifier = Modifier.size((22 * k).dp)
            )
        }
        Text(
            text = when {
                isLoading -> "Loading story preview..."
                error != null -> error
                isPlaying -> "Pause audio story preview"
                story != null -> "Play audio story preview"
                else -> "Audio story preview"
            },
            style = LessonTheme.answer().copy(fontSize = (16 * k).sp, color = LessonTheme.primaryEdge)
        )
    }
}

// ---------------------------------------------------------------------------------------------
// Content screens
// ---------------------------------------------------------------------------------------------

/** Three audio story covers, fanned out behind the quote */
@Composable
private fun FannedCovers() {
    val s = fitTall(1f, least = 0.6f)
    @Composable
    fun Cover(image: Int, width: Float, modifier: Modifier = Modifier) {
        val shape = RoundedCornerShape((20 * s).dp)
        Image(
            painter = painterResource(id = image),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = modifier
                .size((width * s).dp, (width * 1.4f * s).dp)
                .shadow(8.dp, shape)
                .clip(shape)
                .border(5.dp, Color.White, shape)
        )
    }
    // Shorter than the covers, so the card sits over their lower edge
    Box(
        modifier = Modifier.fillMaxWidth().height((200 * s).dp).wrapContentHeight(Alignment.Top, unbounded = true),
        contentAlignment = Alignment.TopCenter
    ) {
        Cover(R.drawable.onboarding_story_night, 138f, Modifier.offset((-97 * s).dp, (32 * s).dp).rotate(-11f))
        Cover(R.drawable.onboarding_story_elephant, 138f, Modifier.offset((97 * s).dp, (32 * s).dp).rotate(11f))
        Cover(R.drawable.onboarding_story_ark, 156f)
    }
}

@Composable
fun TestimonialScreen(testimonial: Testimonial, onContinue: () -> Unit) {
    val k = LessonTheme.scale()
    OnboardingScaffold(
        centered = true,
        bottom = { PrimaryOnboardingButton(text = "Continue", onClick = onContinue) }
    ) {
        Spacer(modifier = Modifier.height(12.dp))
        FannedCovers()
        Box {
            OnboardingCard(padding = 24.dp) {
                Text(
                    text = testimonial.quote,
                    style = LessonTheme.answer().copy(
                        fontSize = (23 * k).sp,
                        textAlign = TextAlign.Start,
                        lineHeight = 1.35.em
                    ),
                    modifier = Modifier.padding(top = 8.dp)
                )
                Text(
                    text = testimonial.author,
                    style = LessonTheme.answer().copy(
                        fontSize = (18 * k).sp,
                        color = AuthTheme.secondaryText,
                        textAlign = TextAlign.Start
                    ),
                    modifier = Modifier.padding(top = 14.dp)
                )
            }
            Box(
                modifier = Modifier
                    .offset(x = 22.dp, y = (-22 * k).dp)
                    .size((50 * k).dp)
                    .background(Color.White, CircleShape)
                    .padding(5.dp)
                    .background(LessonTheme.primary, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                // The icon is a closing mark, so it is turned round to open the quote
                Icon(
                    Icons.Rounded.FormatQuote,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size((30 * k).dp).rotate(180f)
                )
            }
        }
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier
                .padding(top = fitTall(40f).dp, bottom = 12.dp)
                .background(Color.White, CircleShape)
                .border(2.dp, LessonTheme.line, CircleShape)
                .padding(horizontal = 18.dp, vertical = 12.dp)
                .clearAndSetSemantics { contentDescription = "Rated 4.7 out of 5 on Google Play" }
        ) {
            Text("★★★★★", style = LessonTheme.answer().copy(fontSize = (19 * k).sp, color = Color(0xFFF5B800)), maxLines = 1)
            Text("4.7 on Google Play", style = LessonTheme.answer().copy(fontSize = (17 * k).sp), maxLines = 1)
        }
    }
}

@Composable
fun OnboardingLoadingScreen(
    childName: String,
    onFinished: () -> Unit
) {
    val k = LessonTheme.scale()
    val isPreview = LocalInspectionMode.current
    var progress by remember { mutableFloatStateOf(if (isPreview) 0.62f else 0f) }
    val transition = rememberInfiniteTransition(label = "loadingScale")
    val scale by transition.animateFloat(
        initialValue = 0.95f,
        targetValue = 1.05f,
        animationSpec = infiniteRepeatable(tween(700), RepeatMode.Reverse),
        label = "mascotScale"
    )

    if (!isPreview) {
        LaunchedEffect(Unit) {
            // TODO analytics: onboarding_loading_viewed
            val totalDurationMs = 12_000L
            val tickMs = 100L
            var elapsedMs = 0L
            while (elapsedMs <= totalDurationMs) {
                val movingElapsedMs = when {
                    elapsedMs < 3_500L -> elapsedMs
                    elapsedMs < 4_500L -> 3_500L
                    elapsedMs < 7_500L -> elapsedMs - 1_000L
                    elapsedMs < 8_500L -> 6_500L
                    else -> elapsedMs - 2_000L
                }.coerceIn(0L, 10_000L)
                progress = movingElapsedMs / 10_000f
                delay(tickMs)
                elapsedMs += tickMs
            }
            onFinished()
        }
    }

    val steps = listOf(
        "28 letters and 40+ Arabic words",
        "Bite-sized lessons for $childName",
        "Bedtime stories and duas",
        "Fun quizzes to practise",
        "A garden that grows as they learn"
    )
    val doneUpTo = (progress.coerceIn(0f, 1f) * steps.size).toInt()

    OnboardingScaffold {
        Spacer(modifier = Modifier.height(8.dp))
        DotLottieView(
            name = "moon_thinking",
            modifier = Modifier
                .height(fitTall(212f).dp)
                .fillMaxWidth(0.6f)
                .scale(scale)
        )
        Text(
            text = "Building $childName's learning path...",
            style = LessonTheme.question().copy(fontSize = (29 * k).sp, lineHeight = 1.3.em),
            modifier = Modifier.padding(top = 6.dp, start = 6.dp, end = 6.dp)
        )

        // Plain track + fill
        Box(
            modifier = Modifier
                .padding(top = 22.dp)
                .fillMaxWidth()
                .height((14 * k).dp)
                .clip(CircleShape)
                .background(Color.White.copy(alpha = 0.7f))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(progress.coerceIn(0.03f, 1f))
                    .height((14 * k).dp)
                    .clip(CircleShape)
                    .background(LessonTheme.primary)
            )
        }

        OnboardingCard(modifier = Modifier.padding(top = 22.dp), padding = 6.dp) {
            steps.forEachIndexed { index, text ->
                if (index > 0) SettingsDivider()
                LoadingStepRow(
                    text = text,
                    done = index < doneUpTo,
                    working = index == doneUpTo
                )
            }
        }
    }
}

@Composable
private fun LoadingStepRow(text: String, done: Boolean, working: Boolean) {
    val k = LessonTheme.scale()
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp, vertical = 13.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Box(modifier = Modifier.size((30 * k).dp), contentAlignment = Alignment.Center) {
            when {
                done -> {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(LessonTheme.correct, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Check,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size((18 * k).dp)
                        )
                    }
                }
                working -> CircularProgressIndicator(
                    color = LessonTheme.primary,
                    trackColor = LessonTheme.track,
                    strokeWidth = 3.dp,
                    modifier = Modifier.fillMaxSize()
                )
                else -> Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .border(3.dp, LessonTheme.track, CircleShape)
                )
            }
        }
        Text(
            text = text,
            style = LessonTheme.answer().copy(
                fontSize = (19 * k).sp,
                textAlign = TextAlign.Start,
                color = if (done) LessonTheme.ink else AuthTheme.secondaryText
            ),
            modifier = Modifier.weight(1f)
        )
    }
}

// ---------------------------------------------------------------------------------------------
// The app, one part at a time (same screens as iOS)
// ---------------------------------------------------------------------------------------------

/** "Just 5 minutes a day": the real Learn path, and what a lesson holds */
@Composable
fun HowItWorksScreen(childName: String, onContinue: () -> Unit) {
    OnboardingScaffold(
        bottom = { PrimaryOnboardingButton(text = "Continue", onClick = onContinue) }
    ) {
        Spacer(modifier = Modifier.height(10.dp))
        MascotSpeech(mascotName = "moon_waiting", text = "Just 5 minutes a day!")
        Image(
            painter = painterResource(id = R.drawable.onboarding_learn_path),
            contentDescription = "$childName's path of lessons, one step at a time",
            contentScale = ContentScale.Crop,
            alignment = BiasAlignment(0f, -0.28f),
            modifier = Modifier
                .padding(top = 20.dp, bottom = LessonTheme.answerEdge)
                .fillMaxWidth()
                .height(fitTall(330f).dp)
                .pictureFrame()
        )
        Spacer(modifier = Modifier.height(14.dp))
        SettingsGroup {
            FeatureRow(picture = OnboardingPicture(R.drawable.sticker_quran), text = "A short lesson each day")
            SettingsDivider()
            FeatureRow(picture = null, text = "Quizzes inside every lesson")
        }
        Spacer(modifier = Modifier.height(12.dp))
    }
}

/**
 * Meet Baa, then trace it, with the Write tab's own steps. Continue comes once Baa is traced, and leads to what comes after
 * it: the other letters, a word to build with Baa, and more words with a sentence. All one step of the bar, which moves a
 * little with each page.
 */
@Composable
fun BaaScreen(childName: String, page: Int, onPage: (Int) -> Unit, onContinue: () -> Unit) {
    val context = LocalContext.current
    // The voice is turned on here too, as the first page speaks at once
    val baa = remember { WriteBook.get(context).let { WriteSounds.load(context, it.voice); it.letter(2) } }
    var traced by remember { mutableStateOf(false) }
    DisposableEffect(Unit) { onDispose { WriteSounds.stop() } }
    // Stopped first, so one page's voice doesn't run on into the next
    val next = { WriteSounds.stop(); onPage(page + 1) }
    when (page) {
        2 -> { LettersAheadPage(childName, next); return }
        3 -> { BuildWordPage(childName, next); return }
        4 -> { ArabicWordsPage(onContinue); return }
    }
    BoxWithConstraints(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        Column(
            modifier = Modifier
                .fillMaxHeight()
                .widthIn(max = if (maxWidth > 600.dp) 720.dp else 560.dp)
                .padding(horizontal = LessonTheme.margin)
                .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Bottom))
                .padding(top = 14.dp, bottom = 8.dp)
        ) {
            if (page == 0) {
                WriteMeetStep(baa, Modifier.weight(1f), title = "Learn to read and write Arabic", onDone = next)
            } else {
                WriteTraceStep(baa, Modifier.weight(1f), rounds = 1) {
                    // The trace step plays the right-answer sound itself
                    traced = true
                }
                PrimaryOnboardingButton(
                    text = if (traced) "Continue" else "Trace Baa to continue",
                    enabled = traced,
                    onClick = { if (traced) next() }
                )
            }
        }
    }
}

/** After Baa is traced: some of the letters still to come */
@Composable
private fun LettersAheadPage(childName: String, onContinue: () -> Unit) {
    val book = WriteBook.get(LocalContext.current)
    OnboardingScaffold(
        bottom = { PrimaryOnboardingButton(text = "Continue", onClick = onContinue) }
    ) {
        Spacer(modifier = Modifier.height(6.dp))
        MascotSpeech(mascotName = "moon_victory", text = "$childName wrote Baa! 27 more letters to go", compact = true)
        Column(
            modifier = Modifier
                // Room for the last badge, which sticks out of its tile
                .padding(top = 30.dp, end = 8.dp)
                .clearAndSetSemantics { contentDescription = "The Arabic letters, each with its own picture. Baa is done." },
            verticalArrangement = Arrangement.spacedBy(fitTall(28f, least = 0.7f).dp)
        ) {
            // Right to left, as Arabic is read, so each row is listed from its left end
            listOf(
                listOf(14 to R.drawable.write_shape_14, 8 to R.drawable.write_shape_08, 5 to R.drawable.write_shape_05, 2 to R.drawable.write_shape_02),
                listOf(21 to R.drawable.write_shape_21, 20 to R.drawable.write_shape_20, 18 to R.drawable.write_shape_18, 16 to R.drawable.write_shape_16),
                listOf(28 to R.drawable.write_shape_28, 25 to R.drawable.write_shape_25, 24 to R.drawable.write_shape_24, 23 to R.drawable.write_shape_23)
            ).forEach { row ->
                Row(horizontalArrangement = Arrangement.spacedBy(13.dp)) {
                    row.forEach { (order, image) -> LetterTile(book.letter(order).letter, image, done = order == 2, Modifier.weight(1f)) }
                }
            }
        }
        Spacer(modifier = Modifier.height(16.dp))
    }
}

@Composable
private fun LetterTile(letter: String, image: Int, done: Boolean, modifier: Modifier) {
    val k = LessonTheme.scale()
    val shape = RoundedCornerShape(20.dp)
    val height = fitTall(128f, least = 0.7f)
    val badge = maxOf(height * 0.29f, 28f * k)
    Box(modifier.height(height.dp)) {
        Box(Modifier.matchParentSize().offset(y = 4.dp).background(if (done) LessonTheme.primaryEdge else LessonTheme.lineEdge, shape))
        Image(
            painter = painterResource(id = image),
            contentDescription = null,
            modifier = Modifier
                .matchParentSize()
                .background(if (done) LessonTheme.sky else Color(0xFFF1F8FE), shape)
                .border(2.dp, if (done) LessonTheme.primary else LessonTheme.line, shape)
                .padding(start = 6.dp, end = 6.dp, top = (height * 0.16f).dp, bottom = (height * 0.08f).dp)
        )
        Box(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .offset(x = 6.dp, y = (-9).dp)
                .size((badge + 4).dp)
                .background(Color.White, CircleShape)
                .padding(3.dp)
                .background(if (done) LessonTheme.correct else Color(0xFFFFC83D), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            WriteArabic(letter, badge * 0.6f, if (done) Color.White else Color(0xFF5B3B00))
        }
    }
}

/**
 * Baa, just traced, starts a word. The other two letters are tapped into place, then the word joins up, its picture appears
 * and it is said aloud.
 */
@Composable
private fun BuildWordPage(childName: String, onContinue: () -> Unit) {
    val book = WriteBook.get(LocalContext.current)
    val word = remember { book.word("bayt") }
    var placed by remember { mutableIntStateOf(1) }
    var built by remember { mutableStateOf(false) }
    LaunchedEffect(placed) {
        if (placed < word.parts.size || built) return@LaunchedEffect
        // Long enough to see the last letter land and hear its name
        delay(1000)
        SoundEffectManager.tapHaptic()
        WriteSounds.play(WriteSounds.Effect.Done)
        WriteSounds.say(word.clip)
        built = true
    }
    OnboardingScaffold(
        bottom = {
            PrimaryOnboardingButton(
                text = if (built) "Continue" else "Build the word to continue",
                enabled = built,
                onClick = { if (built) onContinue() }
            )
        }
    ) {
        Spacer(modifier = Modifier.height(6.dp))
        MascotSpeech(
            mascotName = if (built) "moon_victory" else "moon_waiting",
            text = if (built) "$childName built a word! It means ${word.means.lowercase()}" else "Baa starts a word! Build it with me",
            compact = true
        )
        Spacer(modifier = Modifier.height(26.dp))
        if (built) {
            BuiltWord(word)
        } else {
            WordPuzzle(word, word.letters(book).map { it.name }, placed) { i ->
                WriteSounds.play(WriteSounds.Effect.Snap)
                WriteSounds.say(book.letter(word.sounds[i].letter).letterClip)
                placed += 1
            }
        }
        Spacer(modifier = Modifier.height(16.dp))
    }
}

@Composable
private fun WordPuzzle(word: WriteWord, names: List<String>, placed: Int, onPlaced: (Int) -> Unit) {
    val k = LessonTheme.scale()
    val slot = fitTall(116f, least = 0.75f)
    val tile = fitTall(104f, least = 0.75f)
    val shape = RoundedCornerShape(22.dp)
    val wrong = remember { mutableStateMapOf<Int, Int>() }
    // Arabic starts on the right, so the last letter comes first here
    val order = word.parts.indices.reversed().toList()
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .writeCard(RoundedCornerShape(LessonTheme.imageRadius), WriteTheme.paper, WriteTheme.paperLine, 5.dp)
            .padding(horizontal = 20.dp, vertical = fitTall(44f).dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy((18 * k).dp, Alignment.CenterHorizontally), modifier = Modifier.fillMaxWidth()) {
            order.forEach { i ->
                val filled = i < placed
                val dashes = LessonTheme.blankLine
                Box(
                    modifier = Modifier
                        .weight(1f, fill = false)
                        .widthIn(max = (110 * k).dp)
                        .fillMaxWidth()
                        .height(slot.dp)
                        .then(
                            if (filled) {
                                Modifier
                                    .drawBehind {
                                        drawRoundRect(LessonTheme.primaryEdge, topLeft = Offset(0f, 5.dp.toPx()), cornerRadius = CornerRadius(22.dp.toPx()))
                                    }
                                    .background(Color.White, shape)
                                    .border(2.dp, LessonTheme.primary, shape)
                            } else {
                                Modifier.drawBehind {
                                    drawRoundRect(
                                        dashes,
                                        cornerRadius = CornerRadius(22.dp.toPx()),
                                        style = Stroke(3.dp.toPx(), pathEffect = PathEffect.dashPathEffect(floatArrayOf(8.dp.toPx(), 6.dp.toPx())))
                                    )
                                }
                            }
                        )
                        .clearAndSetSemantics { contentDescription = if (filled) "${names[i]}, in its place" else "Empty, for ${names[i]}" },
                    contentAlignment = Alignment.Center
                ) {
                    WriteArabic(word.parts[i], slot * 0.48f, if (filled) LessonTheme.primaryEdge else Color(0xFFD3DAF8))
                }
            }
        }
        Text(
            "Tap the letters, starting on the right",
            style = LessonTheme.answer().copy(fontSize = (19 * k).sp, color = AuthTheme.secondaryText),
            modifier = Modifier.padding(top = fitTall(40f).dp)
        )
    }
    Row(
        horizontalArrangement = Arrangement.spacedBy((28 * k).dp),
        modifier = Modifier.padding(top = fitTall(36f).dp)
    ) {
        order.dropLast(1).forEach { i ->
            // Its place stays, so the other tile doesn't move under a finger
            if (i < placed) {
                Spacer(Modifier.size(tile.dp))
            } else {
                Box(
                    modifier = Modifier
                        .writeWiggle(wrong[i] ?: 0)
                        .writeTap("Put it in place") {
                            SoundEffectManager.tapHaptic()
                            if (i == placed) {
                                onPlaced(i)
                            } else {
                                WriteSounds.play(WriteSounds.Effect.Miss)
                                wrong[i] = (wrong[i] ?: 0) + 1
                            }
                        }
                        .semantics { contentDescription = names[i] }
                        .writeCard(shape, edge = 5.dp)
                        .size(tile.dp),
                    contentAlignment = Alignment.Center
                ) {
                    WriteArabic(word.parts[i], tile * 0.5f, LessonTheme.ink)
                }
            }
        }
    }
}

/** The finished word with its picture and voice, popping in */
@Composable
private fun BuiltWord(word: WriteWord) {
    val k = LessonTheme.scale()
    val pop = remember { Animatable(0.85f) }
    LaunchedEffect(Unit) { pop.animateTo(1f, spring(dampingRatio = 0.6f, stiffness = 260f)) }
    Column(
        modifier = Modifier
            .graphicsLayer { scaleX = pop.value; scaleY = pop.value }
            .fillMaxWidth()
            .writeCard(RoundedCornerShape(LessonTheme.imageRadius), WriteTheme.paper, WriteTheme.paperLine, 5.dp)
            .padding(vertical = fitTall(26f).dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Image(
            painter = painterResource(id = R.drawable.write_join_house),
            contentDescription = word.means,
            modifier = Modifier.height(fitTall(196f).dp)
        )
        Box(Modifier.height(fitTall(118f, least = 0.7f).dp), contentAlignment = Alignment.Center) {
            // One text in one colour, so the letters stay joined
            WriteArabic(word.text, fitTall(80f, least = 0.65f), LessonTheme.primary)
        }
        WriteSoundButton(word.say, word.clip, Modifier.padding(top = (10 * k).dp))
    }
}

/**
 * Real words from the lessons, each with its picture and voice, then the first sentence. The Write tab teaches 48 different
 * words.
 */
@Composable
private fun ArabicWordsPage(onContinue: () -> Unit) {
    val k = LessonTheme.scale()
    val book = WriteBook.get(LocalContext.current)
    val sentence = remember { book.word("moonsentence") }
    OnboardingScaffold(
        bottom = { PrimaryOnboardingButton(text = "Continue", onClick = onContinue) }
    ) {
        Spacer(modifier = Modifier.height(6.dp))
        MascotSpeech(mascotName = "moonwave", text = "Over 40 real words to read and hear", compact = true)
        Column(modifier = Modifier.padding(top = 20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            OnboardingCopy.arabicWords.forEach { row ->
                Row(horizontalArrangement = Arrangement.spacedBy(13.dp)) {
                    row.forEach { (name, picture) -> WordTile(book.word(name), picture, Modifier.weight(1f)) }
                }
            }
        }
        Row(
            modifier = Modifier
                .padding(top = 16.dp)
                .fillMaxWidth()
                .writeTap("Hear it") { SoundEffectManager.tapHaptic(); WriteSounds.say(sentence.clip) }
                .semantics(mergeDescendants = true) {}
                .writeCard(RoundedCornerShape(24.dp), LessonTheme.sky, LessonTheme.blankLine)
                .heightIn(min = (72 * k).dp)
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text("Then a first sentence", style = LessonTheme.answer().copy(fontSize = (14 * k).sp, color = AuthTheme.secondaryText, textAlign = TextAlign.Start))
                Text(sentence.means, style = LessonTheme.answer().copy(fontSize = (18 * k).sp, color = LessonTheme.skyText, textAlign = TextAlign.Start))
            }
            WriteArabic(sentence.text, 28f * k, LessonTheme.primaryEdge)
        }
        Spacer(modifier = Modifier.height(14.dp))
    }
}

/** One word: its picture, the Arabic and what it means. A tap says it. */
@Composable
private fun WordTile(word: WriteWord, picture: Int, modifier: Modifier) {
    val k = LessonTheme.scale()
    val scope = rememberCoroutineScope()
    val pop = remember { Animatable(1f) }
    val height = fitTall(126f, least = 0.8f)
    Box(
        modifier = modifier
            .graphicsLayer { scaleX = pop.value; scaleY = pop.value }
            .writeTap("Hear it") {
                SoundEffectManager.tapHaptic()
                WriteSounds.say(word.clip)
                scope.launch { pop.snapTo(1.08f); pop.animateTo(1f, spring(dampingRatio = 0.45f, stiffness = 440f)) }
            }
            .clearAndSetSemantics { contentDescription = "${word.say}, ${word.means}" }
            .writeCard(RoundedCornerShape(20.dp))
            .fillMaxWidth()
            .height(height.dp)
    ) {
        Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
            Image(painter = painterResource(id = picture), contentDescription = null, modifier = Modifier.height((height * 0.41f).dp))
            Box(Modifier.height((height * 0.29f).dp), contentAlignment = Alignment.Center) {
                WriteArabic(word.text, height * 0.22f, LessonTheme.primaryEdge)
            }
            // The lessons say "A cat"; beside the others it is "Cat"
            Text(word.means.removePrefix("A ").replaceFirstChar { it.uppercase() }, style = LessonTheme.answer().copy(fontSize = (13.5f * k).sp, color = AuthTheme.secondaryText), maxLines = 1)
        }
        Box(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(6.dp)
                .size((24 * k).dp)
                .background(LessonTheme.sky, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = null, tint = LessonTheme.primary, modifier = Modifier.size((14 * k).dp))
        }
    }
}

/** Bedtime: the Nuh and the ark audio story, with its cover and a play button */
@Composable
fun OnboardingStoriesScreen(
    story: Story?,
    isLoading: Boolean,
    isPlaying: Boolean,
    error: String?,
    onPlay: (Story) -> Unit,
    onContinue: () -> Unit,
    /** The play button when the story couldn't be found, such as with no internet */
    onRetry: () -> Unit = {}
) {
    val k = LessonTheme.scale()
    val shape = RoundedCornerShape(30.dp)
    val moon = moonSize()
    OnboardingScaffold(
        bottom = { PrimaryOnboardingButton(text = "Continue", onClick = onContinue) }
    ) {
        Spacer(modifier = Modifier.height(14.dp))
        Box {
            MascotSpeech(mascotName = "moon_thinking", text = "Bedtime is the perfect time for faith", compact = true)
            Box(Modifier.offset(x = (moon * 0.82f).dp, y = (-8).dp).clearAndSetSemantics {}) {
                val z = LessonTheme.answer().copy(color = Color(0xFFFFE9A8))
                Text("z", style = z.copy(fontSize = (19 * k).sp), modifier = Modifier.offset(y = (15 * k).dp).rotate(-8f))
                Text("z", style = z.copy(fontSize = (25 * k).sp), modifier = Modifier.offset(x = (13 * k).dp).rotate(6f))
            }
        }
        Box(
            modifier = Modifier
                .padding(top = 18.dp)
                .fillMaxWidth()
                .height(fitTall(432f).dp)
                .shadow(14.dp, shape)
                .clip(shape)
        ) {
            // The ark's cover is in the app, so it is there at once. Should the server ever give another story, that one's
            // own cover goes on top.
            Image(
                painter = painterResource(id = R.drawable.onboarding_story_ark),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                alignment = BiasAlignment(0f, -0.2f),
                modifier = Modifier.matchParentSize()
            )
            if (story != null && !story.name.contains("ark", ignoreCase = true) && !story.name.contains("nuh", ignoreCase = true)) {
                AsyncImage(
                    model = story.thumbnail.ifBlank { story.background },
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.matchParentSize()
                )
            }
            Box(
                Modifier
                    .matchParentSize()
                    .background(Brush.verticalGradient(0.5f to Color.Transparent, 0.9f to Color(0xE61A2055), 1f to Color(0xE61A2055)))
                    .border(4.dp, Color.White, shape)
            )
            Row(
                modifier = Modifier.align(Alignment.BottomCenter).fillMaxWidth().padding(20.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = error ?: "Audio story",
                        style = LessonTheme.answer().copy(fontSize = (15 * k).sp, color = Color(0xFFFFE9A8), textAlign = TextAlign.Start),
                        maxLines = 2
                    )
                    Text(
                        text = story?.name ?: "Nuh and the ark",
                        style = LessonTheme.answer().copy(fontSize = (26 * k).sp, color = Color.White, textAlign = TextAlign.Start, lineHeight = 1.15.em),
                        maxLines = 2
                    )
                }
                StoryPlayButton(isLoading, isPlaying) { if (story != null) onPlay(story) else onRetry() }
            }
        }
        Text(
            text = "Calm audio stories of the Prophets, told for children.",
            style = LessonTheme.answer().copy(fontSize = (18 * k).sp, color = Color.White, lineHeight = 1.3.em),
            modifier = Modifier.padding(top = 18.dp, bottom = 10.dp, start = 20.dp, end = 20.dp)
        )
    }
}

/** Big round play button on the cover: play, pause, or a spinner while the story loads */
@Composable
private fun StoryPlayButton(isLoading: Boolean, isPlaying: Boolean, onClick: () -> Unit) {
    val k = LessonTheme.scale()
    Box(
        modifier = Modifier
            .size((80 * k).dp)
            .background(Color.White.copy(alpha = 0.25f), CircleShape)
            .padding(5.dp)
            .clip(CircleShape)
            .clickable(enabled = !isLoading, onClick = onClick)
            .semantics { contentDescription = if (isLoading) "Loading the story" else if (isPlaying) "Pause the story" else "Play the story" }
            .background(LessonTheme.primaryEdge)
            .padding(bottom = 5.dp)
            .background(LessonTheme.primary, CircleShape),
        contentAlignment = Alignment.Center
    ) {
        if (isLoading) {
            CircularProgressIndicator(color = Color.White, strokeWidth = 3.dp, modifier = Modifier.size((28 * k).dp))
        } else {
            Icon(
                imageVector = if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size((46 * k).dp)
            )
        }
    }
}

/** One Play card: the activity's own picture with its kind on it, and its name below */
@Composable
private fun PlayTileView(t: PlayTile) {
    val s = fitTall(1f, least = 0.7f)
    val shape = RoundedCornerShape((24 * s).dp)
    Box(modifier = Modifier.padding(top = 4.dp, bottom = 10.dp)) {
        Box(Modifier.matchParentSize().offset(y = 5.dp).background(LessonTheme.lineEdge, shape))
        Column(
            modifier = Modifier
                .background(Color.White, shape)
                .border(2.dp, LessonTheme.line, shape)
                .padding((8 * s).dp)
        ) {
            Box {
                Image(
                    painter = painterResource(id = t.image),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.size((190 * s).dp, (148 * s).dp).clip(RoundedCornerShape((18 * s).dp))
                )
                Text(
                    t.kind.text,
                    style = LessonTheme.answer().copy(fontSize = maxOf(13 * s, 11f).sp, color = t.kind.ink),
                    maxLines = 1,
                    modifier = Modifier
                        .padding((8 * s).dp)
                        .background(Color.White, CircleShape)
                        .padding(horizontal = (10 * s).dp, vertical = (4 * s).dp)
                )
            }
            Box(Modifier.size((190 * s).dp, (44 * s).dp).padding(horizontal = (6 * s).dp), contentAlignment = Alignment.CenterStart) {
                Text(t.title, style = LessonTheme.answer().copy(fontSize = maxOf(17 * s, 14f).sp, textAlign = TextAlign.Start), maxLines = 1)
            }
        }
    }
}

/**
 * "Learning that feels like play": two rows of Play cards drifting past, from one edge of the
 * screen to the other. Its own layout, as the scaffold keeps everything inside the centred column.
 */
@Composable
fun OnboardingPlayScreen(onContinue: () -> Unit) {
    val k = LessonTheme.scale()
    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val column = Modifier
            .widthIn(max = if (maxWidth > 600.dp) 720.dp else 560.dp)
            .fillMaxWidth()
            .padding(horizontal = LessonTheme.margin)
        Column(modifier = Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Column(modifier = column, horizontalAlignment = Alignment.CenterHorizontally) {
                    Spacer(modifier = Modifier.height(10.dp))
                    MascotSpeech(mascotName = "moon_excited_jump", text = "Learning that feels like play", compact = true)
                    Text(
                        text = "Walk through Hajj, cook in the Sunnah kitchen, colour holy places and more.",
                        style = LessonTheme.story().copy(fontSize = (18 * k).sp, lineHeight = 1.3.em),
                        modifier = Modifier.padding(top = 14.dp, start = 4.dp, end = 4.dp)
                    )
                }
                Column(
                    modifier = Modifier
                        .padding(top = 12.dp)
                        .fillMaxWidth()
                        .semantics { contentDescription = "Journeys, mini games and colouring: Hajj walk-through, Sunnah kitchen, Seerah river and more" },
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Marquee(durationMillis = 38_000, spacing = 14.dp) {
                        OnboardingCopy.playRows[0].forEach { PlayTileView(it) }
                    }
                    Marquee(durationMillis = 32_000, spacing = 14.dp, reverse = true) {
                        OnboardingCopy.playRows[1].forEach { PlayTileView(it) }
                    }
                }
            }
            Column(
                modifier = column
                    .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Bottom))
                    .padding(top = 8.dp, bottom = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                PrimaryOnboardingButton(text = "Continue", onClick = onContinue)
            }
        }
    }
}

/** The child's own garden, with a new plant popping in */
@Composable
fun OnboardingGardenScreen(childName: String, onContinue: () -> Unit) {
    val k = LessonTheme.scale()
    var planted by remember { mutableStateOf(false) }
    val grow by animateFloatAsState(if (planted) 1f else 0.2f, spring(dampingRatio = 0.55f, stiffness = 260f), label = "tulip")
    LaunchedEffect(Unit) {
        delay(700)
        planted = true
    }
    OnboardingScaffold(
        bottom = { PrimaryOnboardingButton(text = "Continue", onClick = onContinue) }
    ) {
        Spacer(modifier = Modifier.height(10.dp))
        MascotSpeech(mascotName = "moonwave", text = "Every lesson grows $childName's garden", compact = true)
        BoxWithConstraints(
            modifier = Modifier
                .padding(top = 20.dp, bottom = LessonTheme.answerEdge)
                .fillMaxWidth()
                .height(fitTall(400f).dp)
                .pictureFrame()
                .clearAndSetSemantics { contentDescription = "$childName's garden, with a cabin, flowers, a pond and a cat. A new tulip appears." }
        ) {
            Image(
                painter = painterResource(id = R.drawable.onboarding_garden),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                alignment = BiasAlignment(-0.7f, 0f),
                modifier = Modifier.matchParentSize()
            )
            // Just above the garden's own tulips, wherever the 1216 x 816 picture is cut
            val fill = maxOf(maxWidth / 1216f, maxHeight / 816f)
            val x = fill * 1216f * 0.18f + (maxWidth - fill * 1216f) * 0.15f
            val y = fill * 816f * 0.71f + (maxHeight - fill * 816f) * 0.5f
            Box(
                Modifier.offset(x - 80.dp * k, y - 30.dp * k).size(160.dp * k, 60.dp * k),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    "+1 tulip",
                    style = LessonTheme.answer().copy(fontSize = (18 * k).sp, color = Color.White),
                    maxLines = 1,
                    modifier = Modifier
                        .graphicsLayer {
                            scaleX = grow; scaleY = grow
                            alpha = if (planted) 1f else 0f
                        }
                        .background(LessonTheme.correctEdge, CircleShape)
                        .padding(bottom = 4.dp)
                        .background(LessonTheme.correct, CircleShape)
                        .padding(horizontal = 15.dp, vertical = 7.dp)
                )
            }
        }
        OnboardingCard(modifier = Modifier.padding(top = 18.dp), padding = 14.dp) {
            Text(
                text = "New plants with each lesson, and animals come to visit as $childName keeps learning.",
                style = LessonTheme.answer().copy(fontSize = (17 * k).sp, lineHeight = 1.3.em),
                modifier = Modifier.fillMaxWidth()
            )
        }
        Spacer(modifier = Modifier.height(8.dp))
    }
}

/**
 * The child's plan: everything Alifba offers, Arabic first, on a sheet in front of their garden. Follows the "building the
 * plan" screen.
 */
@Composable
fun PlanScreen(childName: String, onContinue: () -> Unit) {
    val k = LessonTheme.scale()
    val top = fitTall(158f)
    BoxWithConstraints(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        val column = Modifier
            .widthIn(max = if (maxWidth > 600.dp) 720.dp else 560.dp)
            .fillMaxWidth()
            .padding(horizontal = LessonTheme.margin)
        // How far down the 1216 x 816 picture to start, so Rumi (whose feet are 430 down) sits just above the sheet on every
        // screen. Wide and short screens need it lower than tall phones.
        val height = top + 80f * k
        val fill = maxOf(maxWidth.value / 1216f, height / 816f)
        val hidden = 816f * fill - height
        val gardenY = if (hidden > 0f) ((430f * fill - 22f - (top - 14f)) / hidden).coerceIn(0.1f, 1f) else 0.1f
        // Starts behind the progress bar, where it fades into the sky
        Image(
            painter = painterResource(id = R.drawable.onboarding_garden),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            alignment = BiasAlignment(-0.8f, gardenY * 2f - 1f),
            modifier = Modifier
                .offset(y = (-22).dp)
                .fillMaxWidth()
                .height(height.dp)
                // The fade needs the picture on a layer of its own
                .graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }
                .drawWithContent {
                    drawContent()
                    drawRect(Brush.verticalGradient(0f to Color.Transparent, 0.2f to Color.Black), blendMode = BlendMode.DstIn)
                }
        )
        Box(modifier = column.padding(top = (top * 0.14f).dp), contentAlignment = Alignment.TopEnd) {
            DotLottieView(name = "moon_victory", modifier = Modifier.size((top * 0.95f).dp))
        }
        val sheet = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp)
        Column(
            modifier = Modifier
                .padding(top = top.dp)
                .fillMaxSize()
                .shadow(14.dp, sheet)
                .background(Color.White, sheet)
                .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Bottom)),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Column(
                modifier = Modifier.weight(1f).verticalScroll(rememberScrollState()).then(column),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = buildAnnotatedString {
                        append("$childName's plan is ")
                        withStyle(SpanStyle(color = LessonTheme.primary)) { append("ready") }
                    },
                    style = LessonTheme.question().copy(fontSize = (28 * k).sp),
                    modifier = Modifier.padding(top = 18.dp, bottom = 14.dp)
                )
                ArabicPlanCard()
                Spacer(modifier = Modifier.height(6.dp))
                OnboardingCopy.planRows(childName).forEachIndexed { index, (picture, title, detail) ->
                    if (index > 0) SettingsDivider()
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 7.dp)
                            .semantics(mergeDescendants = true) {},
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        PictureTile(picture)
                        Column(modifier = Modifier.weight(1f)) {
                            Text(title, style = LessonTheme.answer().copy(fontSize = (18 * k).sp, textAlign = TextAlign.Start))
                            Text(detail, style = LessonTheme.story().copy(fontSize = (15 * k).sp, color = AuthTheme.secondaryText, textAlign = TextAlign.Start))
                        }
                    }
                }
            }
            Box(modifier = column.padding(vertical = 8.dp)) {
                PrimaryOnboardingButton(text = "Continue", onClick = onContinue)
            }
        }
    }
}

/** The first and biggest thing in the plan */
@Composable
private fun ArabicPlanCard() {
    val k = LessonTheme.scale()
    val shape = RoundedCornerShape(22.dp)
    val book = WriteBook.get(LocalContext.current)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(LessonTheme.sky, shape)
            .border(2.dp, LessonTheme.blankLine, shape)
            .padding(14.dp)
            .clearAndSetSemantics { contentDescription = "Read and write Arabic. 28 letters, 40+ words and a first sentence" },
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Text("Read and write Arabic", style = LessonTheme.answer().copy(fontSize = (20 * k).sp, color = LessonTheme.skyText, textAlign = TextAlign.Start))
        Text(
            "28 letters, 40+ words and a first sentence",
            style = LessonTheme.story().copy(fontSize = (15 * k).sp, color = AuthTheme.secondaryText, textAlign = TextAlign.Start, lineHeight = 1.25.em)
        )
        // Right to left: Baa, then words
        Row(modifier = Modifier.padding(top = 6.dp), horizontalArrangement = Arrangement.spacedBy(9.dp)) {
            listOf(
                R.drawable.write_join_moon to book.word("qamar").text,
                R.drawable.write_join_book to book.word("kitaab").text,
                R.drawable.write_join_house to book.word("bayt").text,
                R.drawable.write_shape_02 to book.letter(2).letter
            ).forEach { (picture, text) ->
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .background(Color.White, RoundedCornerShape(16.dp))
                        .border(2.dp, LessonTheme.blankLine, RoundedCornerShape(16.dp))
                        .padding(vertical = 6.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Image(painter = painterResource(id = picture), contentDescription = null, modifier = Modifier.height((38 * k).dp))
                    Box(Modifier.height((32 * k).dp), contentAlignment = Alignment.Center) { WriteArabic(text, 23f * k, LessonTheme.primaryEdge) }
                }
            }
        }
    }
}

@Composable
fun QuoteScreen(childName: String, onContinue: () -> Unit) {
    val k = LessonTheme.scale()
    OnboardingScaffold(
        centered = true,
        bottom = { PrimaryOnboardingButton(text = "Continue", onClick = onContinue) }
    ) {
        Image(
            painter = painterResource(id = R.drawable.sticker_quran),
            contentDescription = null,
            modifier = Modifier.padding(top = 8.dp).size(fitTall(154f).dp)
        )
        Text(
            text = "You're doing something beautiful for $childName",
            style = LessonTheme.question().copy(fontSize = (30 * k).sp, lineHeight = 1.3.em),
            modifier = Modifier.padding(top = 18.dp, start = 6.dp, end = 6.dp)
        )
        OnboardingCard(modifier = Modifier.padding(top = 26.dp), padding = 22.dp) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    text = "“${OnboardingCopy.quoteScreenVerse}”",
                    style = LessonTheme.answer().copy(fontSize = (21 * k).sp, lineHeight = 1.4.em)
                )
                Text(
                    text = OnboardingCopy.quoteScreenAttribution,
                    style = LessonTheme.answer().copy(fontSize = (16 * k).sp, color = LessonTheme.correctText),
                    modifier = Modifier
                        .background(LessonTheme.correctTint, CircleShape)
                        .padding(horizontal = 14.dp, vertical = 6.dp)
                )
            }
        }
    }
}

// ---------------------------------------------------------------------------------------------
// Reminder
// ---------------------------------------------------------------------------------------------

@Composable
fun HabitBuilderScreen(
    childName: String,
    selectedHabitTime: String?,
    selectedReminderHour: Int,
    selectedReminderMinute: Int,
    onHabitSelected: (String, Int, Int) -> Unit,
    onContinue: () -> Unit
) {
    val context = LocalContext.current
    val isPreview = LocalInspectionMode.current
    val k = LessonTheme.scale()
    var showCustomTimePicker by remember { mutableStateOf(false) }

    if (showCustomTimePicker && !isPreview) {
        LaunchedEffect(showCustomTimePicker) {
            TimePickerDialog(
                context,
                R.style.CustomTimePickerTheme,
                { _, hourOfDay, minute ->
                    showCustomTimePicker = false
                    onHabitSelected("Custom Time - ${formatReminderTime(hourOfDay, minute)}", hourOfDay, minute)
                },
                selectedReminderHour,
                selectedReminderMinute,
                false
            ).apply {
                setOnCancelListener { showCustomTimePicker = false }
                setOnDismissListener { showCustomTimePicker = false }
            }.show()
        }
    }

    OnboardingScaffold(
        bottom = {
            PrimaryOnboardingButton(
                text = "Continue",
                enabled = selectedHabitTime != null,
                onClick = onContinue
            )
        }
    ) {
        Spacer(modifier = Modifier.height(10.dp))
        MascotSpeech(
            mascotName = "moon_thinking",
            text = "When is the best time for $childName to learn?"
        )
        Spacer(modifier = Modifier.height(28.dp))
        OnboardingCopy.habitOptions.forEach { option ->
            val isCustom = option.label == "Custom Time"
            val optionLabel = if (isCustom && selectedHabitTime?.startsWith("Custom Time") == true) {
                "Custom Time - ${formatReminderTime(selectedReminderHour, selectedReminderMinute)}"
            } else {
                option.label
            }
            val selected = selectedHabitTime == optionLabel ||
                (isCustom && selectedHabitTime?.startsWith("Custom Time") == true)
            RadioOptionRow(
                picture = when (option.label) {
                    "After School - 6:00 PM" -> OnboardingPicture(garden = "garden_kite", tile = Color(0xFFDFF1FB))
                    "Before Bedtime - 9:00 PM" -> OnboardingPicture(R.drawable.sticker_lantern)
                    else -> OnboardingPicture(garden = "garden_sundial", tile = Color(0xFFFFF3D6))
                },
                title = when (option.label) {
                    "After School - 6:00 PM" -> "After school"
                    "Before Bedtime - 9:00 PM" -> "Before bedtime"
                    else -> "Pick a time"
                },
                trailing = when {
                    isCustom && selected -> formatReminderTime(selectedReminderHour, selectedReminderMinute)
                    isCustom -> null
                    else -> formatReminderTime(option.hour, option.minute)
                },
                selected = selected,
                onClick = {
                    if (isCustom) {
                        if (isPreview) {
                            onHabitSelected(
                                "Custom Time - ${formatReminderTime(selectedReminderHour, selectedReminderMinute)}",
                                selectedReminderHour,
                                selectedReminderMinute
                            )
                        } else {
                            showCustomTimePicker = true
                        }
                    } else {
                        onHabitSelected(option.label, option.hour, option.minute)
                    }
                }
            )
            Spacer(modifier = Modifier.height(7.dp))
        }
        OnboardingCard(modifier = Modifier.padding(top = 14.dp), padding = 14.dp) {
            Text(
                text = "We'll send one gentle reminder at this time. You can change it any time in Settings.",
                style = LessonTheme.answer().copy(fontSize = (16 * k).sp, lineHeight = 1.3.em),
                modifier = Modifier.fillMaxWidth()
            )
        }
        Spacer(modifier = Modifier.height(8.dp))
    }
}

@Composable
private fun RadioOptionRow(
    picture: OnboardingPicture,
    title: String,
    trailing: String?,
    selected: Boolean,
    onClick: () -> Unit
) {
    val k = LessonTheme.scale()
    AnswerCard(
        state = if (selected) AnswerState.Selected else AnswerState.Normal,
        modifier = Modifier.fillMaxWidth().heightIn(min = (78 * k).dp),
        onClick = onClick
    ) { labelColor ->
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            PictureTile(picture)
            Text(
                text = title,
                style = LessonTheme.answer().copy(
                    fontSize = (20 * k).sp,
                    textAlign = TextAlign.Start,
                    color = labelColor
                ),
                modifier = Modifier.weight(1f)
            )
            if (trailing != null) {
                Text(
                    text = trailing,
                    style = LessonTheme.answer().copy(
                        fontSize = (18 * k).sp,
                        color = if (selected) labelColor else AuthTheme.secondaryText
                    ),
                    maxLines = 1
                )
            }
            ChoiceMark(selected, ticks = false)
        }
    }
}

@Composable
fun NotificationPrePromptScreen(
    childName: String,
    reminderHour: Int,
    reminderMinute: Int,
    onRemindMe: () -> Unit,
    onSkip: () -> Unit
) {
    val context = LocalContext.current
    val k = LessonTheme.scale()
    val timeText = formatReminderTime(reminderHour, reminderMinute)

    OnboardingScaffold(
        centered = true,
        bottom = {
            PrimaryOnboardingButton(
                text = "Remind me at $timeText",
                onClick = {
                    // TODO analytics: onboarding_notification_prompt_tapped
                    enableOnboardingReminder(context, reminderHour, reminderMinute)
                    onRemindMe()
                }
            )
            OnboardingGhostButton(text = "Not now", onClick = onSkip)
        }
    ) {
        Box(modifier = Modifier.padding(top = 12.dp)) {
            val moon = fitTall(232f)
            val bell = fitTall(84f, least = 0.7f)
            DotLottieView(name = "moonwave", modifier = Modifier.size(moon.dp))
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .offset(x = 14.dp, y = 4.dp)
                    .size((bell + 12).dp)
                    .background(Color.White, CircleShape)
                    .padding(6.dp)
                    .background(LessonTheme.primary, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.Notifications, contentDescription = null, tint = Color.White, modifier = Modifier.size((bell * 0.6f).dp))
            }
        }
        Text(
            text = "Want a gentle reminder for $childName's daily lesson?",
            style = LessonTheme.question().copy(fontSize = (29 * k).sp, lineHeight = 1.3.em),
            modifier = Modifier.padding(top = 18.dp, start = 6.dp, end = 6.dp)
        )
        Text(
            text = "We'll only remind you at the time you choose.",
            style = LessonTheme.story().copy(
                fontSize = (19 * k).sp,
                color = AuthTheme.secondaryText,
                lineHeight = 1.3.em
            ),
            modifier = Modifier.padding(top = 12.dp)
        )
        Text(
            text = timeText,
            style = LessonTheme.answer().copy(fontSize = (24 * k).sp, color = LessonTheme.skyText),
            modifier = Modifier
                .padding(top = 18.dp)
                .background(Color.White.copy(alpha = 0.92f), CircleShape)
                .padding(horizontal = 22.dp, vertical = 10.dp)
        )
    }
}

// ---------------------------------------------------------------------------------------------
// Option cards
// ---------------------------------------------------------------------------------------------

@Composable
private fun MotivationOptionCard(
    option: MotivationOption,
    selected: Boolean,
    onToggle: () -> Unit
) {
    val k = LessonTheme.scale()
    AnswerCard(
        state = if (selected) AnswerState.Selected else AnswerState.Normal,
        modifier = Modifier.fillMaxWidth().heightIn(min = fitTall(70f, least = 0.86f).dp),
        onClick = onToggle
    ) { labelColor ->
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            PictureTile(option.picture)
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = option.title,
                    style = LessonTheme.answer().copy(
                        fontSize = (18 * k).sp,
                        textAlign = TextAlign.Start,
                        color = labelColor
                    )
                )
                Text(
                    text = option.description,
                    style = LessonTheme.story().copy(
                        fontSize = (14 * k).sp,
                        textAlign = TextAlign.Start,
                        color = AuthTheme.secondaryText,
                        lineHeight = 1.25.em
                    )
                )
            }
            ChoiceMark(selected)
        }
    }
}

private fun requestNotificationsIfPossible(context: Context) {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return
    val activity = context.findActivity() ?: return
    val permission = Manifest.permission.POST_NOTIFICATIONS
    if (ContextCompat.checkSelfPermission(context, permission) != PackageManager.PERMISSION_GRANTED) {
        ActivityCompat.requestPermissions(activity, arrayOf(permission), 123)
    }
}

private fun enableOnboardingReminder(context: Context, hour: Int, minute: Int) {
    requestNotificationsIfPossible(context)
    ReminderPreferences.setReminderTime(context, hour, minute)
    ReminderPreferences.setNotificationPermissionHandled(context, true)
    LessonReminderReceiver.cancelReminder(context)
    LessonReminderReceiver.setDailyReminder(context, hour, minute)
}

private fun formatReminderTime(hour: Int, minute: Int): String {
    val amPm = if (hour >= 12) "PM" else "AM"
    val formattedHour = if (hour > 12) hour - 12 else if (hour == 0) 12 else hour
    val formattedMinute = minute.toString().padStart(2, '0')
    return "$formattedHour:$formattedMinute $amPm"
}

private tailrec fun Context.findActivity(): Activity? {
    return when (this) {
        is Activity -> this
        is ContextWrapper -> baseContext.findActivity()
        else -> null
    }
}

// ---------------------------------------------------------------------------------------------
// Previews
// ---------------------------------------------------------------------------------------------

@Preview(showBackground = true, widthDp = 360, heightDp = 800)
@Composable
private fun ChildNamePreview() {
    ChildNameOnboardingScreen(childName = "Rim", onChildNameChange = {}, onContinue = {})
}

@Preview(showBackground = true, widthDp = 360, heightDp = 800)
@Composable
private fun MotivationPreview() {
    MotivationOnboardingScreen(
        selectedMotivations = setOf("Build a daily Islamic routine"),
        onMotivationSelected = {},
        onContinue = {}
    )
}

@Preview(showBackground = true, widthDp = 360, heightDp = 800)
@Composable
private fun PictureQuizPreview() {
    OnboardingQuizScreen(
        question = OnboardingCopy.questions[0],
        questionNumber = 1,
        childName = "Rim",
        onAnswered = {},
        onNext = {}
    )
}

@Preview(showBackground = true, widthDp = 360, heightDp = 800)
@Composable
private fun FillBlankQuizPreview() {
    OnboardingQuizScreen(
        question = OnboardingCopy.questions[2],
        questionNumber = 3,
        childName = "Rim",
        onAnswered = {},
        onNext = {}
    )
}

@Preview(showBackground = true, widthDp = 360, heightDp = 800)
@Composable
private fun LoadingPreview() {
    OnboardingLoadingScreen(childName = "Rim", onFinished = {})
}

@Preview(showBackground = true, widthDp = 360, heightDp = 800)
@Composable
private fun HabitPreview() {
    HabitBuilderScreen(
        childName = "Rim",
        selectedHabitTime = "Before Bedtime - 9:00 PM",
        selectedReminderHour = 21,
        selectedReminderMinute = 0,
        onHabitSelected = { _, _, _ -> },
        onContinue = {}
    )
}

@Preview(showBackground = true, widthDp = 360, heightDp = 800)
@Composable
private fun NotificationPreview() {
    NotificationPrePromptScreen(
        childName = "Rim",
        reminderHour = 21,
        reminderMinute = 0,
        onRemindMe = {},
        onSkip = {}
    )
}
