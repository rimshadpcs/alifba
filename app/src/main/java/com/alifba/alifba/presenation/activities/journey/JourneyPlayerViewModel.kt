package com.alifba.alifba.presenation.activities.journey

import android.app.Application
import android.net.Uri
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.FirebaseApp
import com.google.firebase.firestore.FirebaseFirestore
import com.posthog.PostHog
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

/** The words the player itself shows. Kept in one place, and the same on iOS (JourneyCopy in JourneyPlayerViewModel.swift). */
object JourneyCopy {
    const val TAP_TO_CONTINUE = "Tap to continue"
    const val STAMP_EARNED = "Stamp earned!"
    const val COMPLETION_TITLE = "Journey complete!"
    const val COMPLETION_BODY = "You finished every stop."
    const val BACK_TO_ACTIVITIES = "Back to activities"
    const val PLAY_AGAIN = "Play again"
    const val RESTART = "Start again"
    const val RESTART_TITLE = "Start again?"
    const val RESTART_BODY = "You'll go back to the very beginning. Your stamps are safe."
    const val RESTART_CANCEL = "Keep playing"
    const val UNAVAILABLE = "This journey isn't ready yet."
}

sealed interface JourneyScreenState {
    data object Loading : JourneyScreenState

    /** No such journey, or it couldn't be loaded. */
    data object Unavailable : JourneyScreenState

    data class Playing(
        val journey: Journey,
        val stop: JourneyStop,
        /** The step on screen, or null while the journey's intro is being read */
        val step: JourneyStep?,
        val player: JourneyPlayerState,
        val dialog: JourneyDialog,
        /** Scene image to show, relative to the journey's storage path */
        val scene: String,
        val isStepDone: Boolean,
        val canGoNext: Boolean,
        /** How far through the journey the child is, 0 to 1 */
        val fraction: Float
    ) : JourneyScreenState
}

/**
 * Loads a journey from activities/{activityId}, runs it through [JourneyEngine], and does the
 * engine's side effects: saving progress, analytics and the audio hook.
 */
class JourneyPlayerViewModel(application: Application) : AndroidViewModel(application) {

    private val firestore = FirebaseFirestore.getInstance()
    private val progressStore = JourneyProgressStore(application)

    private val _screen = MutableStateFlow<JourneyScreenState>(JourneyScreenState.Loading)
    val screen: StateFlow<JourneyScreenState> = _screen

    private var activityId = ""
    private var engine: JourneyEngine? = null
    private var audio: JourneyAudio? = null

    /** [startStop] and [startStep] are for debug builds: open straight at that stop (and step). */
    fun open(activityId: String, startStop: String? = null, startStep: String? = null) {
        if (this.activityId == activityId && engine != null) return
        this.activityId = activityId
        engine = null
        _screen.value = JourneyScreenState.Loading

        viewModelScope.launch {
            val journey = try {
                val doc = firestore.collection("activities").document(activityId).get().await()
                doc.data?.let { Journey.fromFirestore(doc.id, it) }
            } catch (e: Exception) {
                Log.w(TAG, "Couldn't load activities/$activityId", e)
                null
            }
            if (journey == null) {
                _screen.value = JourneyScreenState.Unavailable
                return@launch
            }

            // This device's progress, joined with the server's copy when there is one
            val remote = async { progressStore.loadRemote(activityId) }
            val progress = progressStore.loadLocal(activityId).let { local ->
                remote.await()?.let(local::mergedWith) ?: local
            }

            audio = JourneyAudio(getApplication(), journey.storagePath)
            engine = JourneyEngine(journey, progress, startStop, startStep, ::handle)
            publish()
        }
    }

    fun onDialogTap() = act { it.onDialogTap() }
    fun onNext() = act { it.onNext() }
    fun onHotspot(id: String) = act { it.onHotspot(id) }
    fun onLap() = act { it.onLap() }
    fun onStampPressed() = act { it.onStampPressed() }

    /** drag: an item was let go over a target (or nothing). True if the target took it. */
    fun onDrop(itemId: String, targetId: String?): Boolean {
        val accepted = engine?.onDrop(itemId, targetId) ?: return false
        publish()
        return accepted
    }

    /** dress: an item was let go over the figure. True if it goes on. */
    fun onDress(itemId: String): Boolean {
        val accepted = engine?.onDress(itemId) ?: return false
        publish()
        return accepted
    }

    /** sort: a card was let go over a bin (or nothing). True if it belongs there. */
    fun onSort(cardId: String, binId: String?): Boolean {
        val accepted = engine?.onSort(cardId, binId) ?: return false
        publish()
        return accepted
    }

    /** throw: a pebble landed on a target. True if it counted. */
    fun onThrow(targetId: String): Boolean {
        val accepted = engine?.onThrow(targetId) ?: return false
        publish()
        return accepted
    }

    /** Start the journey again from its first stop. */
    fun restart() {
        audio?.stop()
        act { it.restart() }
    }

    /** say: a phrase was tapped. Its recording plays if there is one. */
    fun onPhrase(index: Int) {
        val engine = engine ?: return
        val step = engine.step
        if (step is JourneyStep.Say && !engine.isInIntro && index == engine.state.count) {
            audio?.playIfCached("audio/${step.id}-${index + 1}.mp3")
        }
        act { it.onPhrase(index) }
    }

    private fun act(action: (JourneyEngine) -> Unit) {
        val engine = engine ?: return
        action(engine)
        publish()
    }

    private fun publish() {
        val engine = engine ?: return
        _screen.value = JourneyScreenState.Playing(
            journey = engine.journey,
            stop = engine.stop,
            step = if (engine.isInIntro) null else engine.step,
            player = engine.state,
            dialog = engine.dialog,
            scene = engine.scene,
            isStepDone = engine.isStepDone,
            canGoNext = engine.canGoNext,
            fraction = engine.fraction
        )
    }

    private fun handle(event: JourneyEvent) {
        when (event) {
            is JourneyEvent.JourneyOpened ->
                track("journey_opened", "stop_id" to event.stopId, "replay" to event.isReplay)
            is JourneyEvent.JourneyRestarted -> track("journey_restarted", "stop_id" to event.stopId)
            is JourneyEvent.StopStarted -> track("stop_started", "stop_id" to event.stopId)
            is JourneyEvent.StepCompleted -> track("step_completed", "stop_id" to event.stopId, "step_id" to event.stepId)
            is JourneyEvent.StopCompleted -> track("stop_completed", "stop_id" to event.stopId)
            is JourneyEvent.StampEarned -> track("stamp_earned", "stamp" to event.stamp)
            JourneyEvent.JourneyCompleted -> track("journey_completed")
            is JourneyEvent.ProgressChanged -> {
                val id = activityId
                viewModelScope.launch { progressStore.save(id, event.progress) }
            }
        }
    }

    private fun track(event: String, vararg properties: Pair<String, Any>) {
        PostHog.capture(event = event, properties = mapOf("activity_id" to activityId) + properties)
    }

    /** Download address of a file of this journey (a scene image) in the Storage bucket. */
    fun storageUrl(journey: Journey, relativePath: String): String {
        val bucket = FirebaseApp.getInstance().options.storageBucket ?: "alifba-app.appspot.com"
        return "https://firebasestorage.googleapis.com/v0/b/$bucket/o/${Uri.encode(journey.storagePath + relativePath)}?alt=media"
    }

    override fun onCleared() {
        audio?.stop()
    }

    /** Called when the player is closed, so the next open starts from saved progress again. */
    fun close() {
        audio?.stop()
        engine = null
        activityId = ""
        _screen.value = JourneyScreenState.Loading
    }

    private companion object {
        const val TAG = "JourneyPlayer"
    }
}
