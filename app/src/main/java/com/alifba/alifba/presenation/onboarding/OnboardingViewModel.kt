package com.alifba.alifba.presenation.onboarding

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.alifba.alifba.data.models.Story
import com.alifba.alifba.utils.AppEvents
import com.alifba.alifba.presenation.stories.domain.repository.StoryRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class OnboardingUiState(
    val stepIndex: Int = 0,
    val childName: String = "",
    val selectedMotivations: Set<String> = emptySet(),
    val score: Int = 0,
    val answeredQuestionIds: Set<String> = emptySet(),
    val selectedHabitTime: String? = null,
    val selectedReminderHour: Int = 18,
    val selectedReminderMinute: Int = 30,
    val audioPreviewStory: Story? = null,
    val isAudioPreviewLoading: Boolean = false,
    val audioPreviewError: String? = null
)

@HiltViewModel
class OnboardingViewModel @Inject constructor(
    private val storyRepository: StoryRepository
) : ViewModel() {
    private val _uiState = MutableStateFlow(OnboardingUiState())
    val uiState: StateFlow<OnboardingUiState> = _uiState

    // The same events as iOS (OnboardingView.swift), so both platforms share one chart
    init { AppEvents.send("onboarding_started") }

    private var lastSent: String? = null

    /** Every screen, and every [page] of the Arabic one, so PostHog shows where people stop */
    fun stepViewed(step: Int, page: Int) {
        val name = if (step == OnboardingCopy.baaStep) ARABIC_PAGES[page.coerceIn(ARABIC_PAGES.indices)] else STEP_NAMES[step.coerceIn(STEP_NAMES.indices)]
        // The screen is made again when the phone turns
        if (name == lastSent) return
        lastSent = name
        AppEvents.send("onboarding_step_viewed", mapOf("step" to name, "number" to step + 1))
    }

    fun nextStep() {
        val now = _uiState.value
        when (now.stepIndex) {
            OnboardingCopy.baaStep - 1 -> AppEvents.send("onboarding_challenge_completed", mapOf("score" to now.score))
            OnboardingCopy.testimonialStep -> AppEvents.send("onboarding_loading_viewed")
            OnboardingCopy.loadingStep -> AppEvents.send("onboarding_results_viewed", mapOf("score" to now.score))
        }
        _uiState.update { state ->
            state.copy(stepIndex = (state.stepIndex + 1).coerceAtMost(OnboardingCopy.lastStepIndex))
        }
    }

    fun previousStep(): Boolean {
        var movedBack = false
        _uiState.update { state ->
            if (state.stepIndex > 0) {
                movedBack = true
                state.copy(stepIndex = state.stepIndex - 1)
            } else {
                state
            }
        }
        return movedBack
    }

    /** QA screenshots only: opens the flow at [step] with a made-up name */
    fun jumpTo(step: Int) {
        _uiState.update { it.copy(stepIndex = step.coerceIn(0, OnboardingCopy.lastStepIndex), childName = it.childName.ifBlank { "Amina" }) }
    }

    fun setChildName(name: String) {
        _uiState.update { it.copy(childName = name) }
    }

    fun toggleMotivation(motivation: String) {
        _uiState.update { state ->
            state.copy(
                selectedMotivations = if (motivation in state.selectedMotivations) {
                    state.selectedMotivations - motivation
                } else {
                    state.selectedMotivations + motivation
                }
            )
        }
        AppEvents.send("onboarding_motivation_selected", mapOf("motivation" to motivation, "selected_count" to _uiState.value.selectedMotivations.size))
    }

    fun answerQuestion(questionId: String, isCorrect: Boolean) {
        if (questionId !in _uiState.value.answeredQuestionIds) AppEvents.send("onboarding_quiz_answered", mapOf("question_id" to questionId, "is_correct" to isCorrect))
        _uiState.update { state ->
            if (questionId in state.answeredQuestionIds) {
                state
            } else {
                state.copy(
                    score = state.score + if (isCorrect) 1 else 0,
                    answeredQuestionIds = state.answeredQuestionIds + questionId
                )
            }
        }
    }

    fun selectHabitTime(habitTime: String, hour: Int, minute: Int) {
        AppEvents.send("onboarding_habit_time_selected", mapOf("label" to habitTime, "hour" to hour, "minute" to minute))
        _uiState.update {
            it.copy(
                selectedHabitTime = habitTime,
                selectedReminderHour = hour,
                selectedReminderMinute = minute
            )
        }
    }

    /** The last screen: [remind] when the parent chose the reminder */
    fun finished(remind: Boolean) {
        val now = _uiState.value
        val time = mapOf("hour" to now.selectedReminderHour, "minute" to now.selectedReminderMinute)
        if (remind) AppEvents.send("onboarding_notification_prompt_tapped", time) else AppEvents.send("onboarding_notification_skipped")
        AppEvents.send("onboarding_completed", mapOf("score" to now.score, "selected_motivations" to now.selectedMotivations.toList(),
            "reminder_hour" to now.selectedReminderHour, "reminder_minute" to now.selectedReminderMinute))
    }

    private companion object {
        val STEP_NAMES = listOf("child_name", "motivation", "how_it_works", "quiz_1", "quiz_2", "quiz_3", "arabic", "stories", "play", "garden", "testimonial", "loading", "plan", "quote", "habit", "notification")
        val ARABIC_PAGES = listOf("arabic_meet", "arabic_trace", "arabic_letters", "arabic_build_word", "arabic_words")
    }

    fun loadAudioPreviewStory() {
        val state = _uiState.value
        if (state.audioPreviewStory != null || state.isAudioPreviewLoading) return

        _uiState.update { it.copy(isAudioPreviewLoading = true, audioPreviewError = null) }
        viewModelScope.launch {
            try {
                val storiesOfProphets = storyRepository.getStories()
                // Nuh and the ark: the story the onboarding shows on its bedtime screen
                val story = storiesOfProphets.firstOrNull {
                    it.audio.isNotBlank() &&
                        (it.name.contains("nuh", ignoreCase = true) ||
                            it.name.contains("ark", ignoreCase = true))
                }
                    ?: storiesOfProphets.getOrNull(2)?.takeIf { it.audio.isNotBlank() }
                    ?: storiesOfProphets.firstOrNull { it.audio.isNotBlank() }

                _uiState.update {
                    it.copy(
                        audioPreviewStory = story,
                        isAudioPreviewLoading = false,
                        audioPreviewError = if (story == null) "No audio preview available yet." else null
                    )
                }
            } catch (e: Exception) {
                Log.e("OnboardingViewModel", "Failed to load onboarding audio preview", e)
                _uiState.update {
                    it.copy(
                        isAudioPreviewLoading = false,
                        audioPreviewError = "Audio preview unavailable."
                    )
                }
            }
        }
    }
}
