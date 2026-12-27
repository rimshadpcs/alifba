package com.alifba.alifba.presenation.activities.journey

import com.alifba.alifba.presenation.activities.ScenePictures
import com.alifba.alifba.presenation.activities.scenes
import com.alifba.alifba.presenation.activities.PictureVersions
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
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

/** How long a collected virtue's badge stays over the scene */
private const val VIRTUE_TOAST_MS = 2600L

/** The words the player itself shows. Kept in one place, and the same on iOS (JourneyCopy in JourneyPlayerViewModel.swift). */
object JourneyCopy {
    const val TAP_TO_CONTINUE = "Tap to continue"
    const val STAMP_EARNED = "Stamp earned!"
    const val COMPLETION_TITLE = "Journey complete!"
    const val COMPLETION_BODY = "You finished every stop."
    const val COMPLETION_VIRTUES = "You collected every quality:"
    const val COMPLETION_STICKERS = "You collected every sticker:"
    const val BACK_TO_ACTIVITIES = "Back to activities"
    const val PLAY_AGAIN = "Play again"
    const val RESTART = "Start again"
    const val RESTART_TITLE = "Start again?"
    const val RESTART_BODY = "You'll go back to the very beginning. Your stamps are safe."
    const val RESTART_CANCEL = "Keep playing"
    const val UNAVAILABLE = "This journey isn't ready yet."
    const val NEEDS_UPDATE = "This journey is new! Please update Alifba to play it."
}

sealed interface JourneyScreenState {
    data object Loading : JourneyScreenState

    /** No such journey, or it couldn't be loaded. [needsUpdate]: it is there, but made for a newer build than this one. */
    data class Unavailable(val needsUpdate: Boolean = false) : JourneyScreenState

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
        val canGoBack: Boolean,
        /** say: the phrase just tapped is still being spoken, so its card stays up */
        val speaking: Boolean,
        /** How far through the journey the child is, 0 to 1 */
        val fraction: Float,
        /** The name of the virtue just collected, shown for a moment over the scene; empty for none */
        val virtueToast: String = "",
        /** The picture of the sticker just collected, shown with [virtueToast]; empty for a virtue */
        val toastSprite: String = ""
    ) : JourneyScreenState
}

/**
 * A journey made on the device rather than loaded from activities/{id}: a Sunnah kitchen recipe, or
 * its rules. Its progress goes to [onProgress] instead of the journey store, and [onCompleted] is
 * called once its last step is done. [key] tells one run from another.
 */
class LocalJourneyRun(
    val key: String,
    val journey: Journey,
    val progress: JourneyProgress,
    val onProgress: (JourneyProgress) -> Unit,
    val onCompleted: () -> Unit
)

/**
 * Loads a journey from activities/{activityId}, runs it through [JourneyEngine], and does the
 * engine's side effects: saving progress, analytics and the audio hook.
 */
class JourneyPlayerViewModel(application: Application) : AndroidViewModel(application) {

    private val firestore = FirebaseFirestore.getInstance()
    private val progressStore = JourneyProgressStore(application)

    private val _screen = MutableStateFlow<JourneyScreenState>(JourneyScreenState.Loading)
    val screen: StateFlow<JourneyScreenState> = _screen

    private val achievements = JourneyAchievements(application)
    private var activityId = ""
    private var engine: JourneyEngine? = null
    /** True once a collection's last chapter has just been finished: the screen closes itself, back to the chapter screen */
    private val _returnNow = kotlinx.coroutines.flow.MutableStateFlow(false)
    val returnNow: kotlinx.coroutines.flow.StateFlow<Boolean> = _returnNow
    private var audio: JourneyAudio? = null

    /** [startStop] and [startStep] are for debug builds: open straight at that stop (and step). */
    fun open(activityId: String, startStop: String? = null, startStep: String? = null) {
        if (this.activityId == activityId && engine != null) return
        this.activityId = activityId
        engine = null
        local = null
        _returnNow.value = false
        _screen.value = JourneyScreenState.Loading

        viewModelScope.launch {
            var needsUpdate = false
            val journey = try {
                val doc = firestore.collection("activities").document(activityId).get().await()
                // Content made for a newer build is not tried: it would be read wrongly, or not at all
                needsUpdate = (doc.getLong("format") ?: 1L) > JOURNEY_FORMAT
                if (needsUpdate) null
                else doc.data?.let { Journey.fromFirestore(doc.id, it) }.also {
                    if (it == null) Log.w(TAG, "activities/$activityId is ${if (doc.exists()) "not a journey this build can read (type ${doc.getString("type")})" else "missing"}")
                }
            } catch (e: Exception) {
                Log.w(TAG, "Couldn't load activities/$activityId", e)
                null
            }
            if (journey == null) {
                _screen.value = JourneyScreenState.Unavailable(needsUpdate)
                return@launch
            }

            // This device's progress, joined with the server's copy when there is one
            val remote = async { progressStore.loadRemote(activityId) }
            val progress = progressStore.loadLocal(activityId).let { local ->
                remote.await()?.let(local::mergedWith) ?: local
            }

            audio = JourneyAudio(getApplication(), viewModelScope, journey.storagePath, journey.version) { storageUrl(journey, it) }
            val opened = JourneyEngine(journey, progress, startStop, startStep, ::handle)
            engine = opened
            // Stamps earned before, or while there was no profile to keep them in, join the achievements now
            launch { achievements.award(progress.stamps) }
            begin(opened)
        }
    }

    /** Runs a journey made on the device (see [LocalJourneyRun]). */
    fun openLocal(run: LocalJourneyRun) {
        if (activityId == run.key && engine != null) return
        activityId = run.key
        local = run
        _returnNow.value = false
        audio?.stop()
        spoken = ""
        audio = JourneyAudio(getApplication(), viewModelScope, run.journey.storagePath, run.journey.version) { storageUrl(run.journey, it) }
        val opened = JourneyEngine(run.journey, run.progress, null, null, ::handle)
        engine = opened
        // Its scene is usually in already, fetched as the kitchen opened
        if (run.journey.isDiorama || opened.scene.isEmpty() || ScenePictures.inHand(getApplication(), storageUrl(run.journey, opened.scene))) publish()
        else viewModelScope.launch { begin(opened) }
    }

    /** Shows the journey once its first scene is in, then fetches the scenes after it */
    private suspend fun begin(opened: JourneyEngine) {
        val journey = opened.journey
        val context: Application = getApplication()
        if (!journey.isDiorama && opened.scene.isNotEmpty()) ScenePictures.ready(context, listOf(storageUrl(journey, opened.scene)))
        // Closed, or another journey opened, while waiting
        if (engine !== opened) return
        publish()
        if (!journey.isDiorama) ScenePictures.fetchAhead(context, journey.scenes(opened.state.stopIndex).map { storageUrl(journey, it) })
    }

    /** The run in hand when it is a journey made on the device; null for one loaded from Firestore */
    private var local: LocalJourneyRun? = null

    fun onCut() = act { it.onCut() }
    fun onWashStage(stage: Int) = act { it.onWashStage(stage) }
    fun onFinished() = act { it.onFinished() }

    /** say: the phrases opened from the link under the card ("See the full dua") are read out. */
    fun onMore() {
        val engine = engine ?: return
        val s = engine.step as? JourneyStep.Say ?: return
        val clips = listOf("moreArabic_0", "moreMeaning_0").mapNotNull { engine.stop.narration[s.id]?.get(it) }
        if (clips.isNotEmpty()) audio?.play(clips)
    }

    fun onDialogTap() = act { it.onDialogTap() }
    fun onNext() = act { it.onNext() }

    /** Saves the place now, before the child leaves for another activity. */
    fun saveHere() { engine?.saveHere() }
    fun onBack() {
        audio?.stop()
        spoken = ""
        act { it.onBack() }
    }
    fun onHotspot(id: String) = act { it.onHotspot(id) }
    fun onLap() = act { it.onLap() }
    fun onTapSpot(id: String) = act { it.onTapSpot(id) }
    fun onHeld() = act { it.onHeld() }
    fun onSailed() = act { it.onSailed() }

    /** The virtue badge on screen, and the timer that takes it down */
    private var virtueToast = ""
    private var toastSprite = ""
    private var virtueJob: Job? = null

    private fun showVirtue(label: String, sprite: String = "") {
        if (label.isEmpty()) return
        virtueToast = label
        toastSprite = sprite
        virtueJob?.cancel()
        virtueJob = viewModelScope.launch {
            delay(VIRTUE_TOAST_MS)
            virtueToast = ""
            publish(speak = false)
        }
    }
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
        spoken = ""
        act { it.restart() }
    }

    /**
     * say: a phrase was tapped. Its Arabic is spoken, then its meaning, and then the dialog's new
     * line if the tap changed it (the outro, after the last phrase).
     */
    fun onPhrase(index: Int) {
        val engine = engine ?: return
        val counts = engine.step is JourneyStep.Say && !engine.isInIntro && index == engine.state.count
        val clips = if (counts) engine.phraseClips(index) else emptyList()
        engine.onPhrase(index)
        publish(speak = false)
        if (!counts) return
        val line = engine.dialog.audio
        // The card stays on this phrase until its Arabic and meaning have been heard
        speaking = clips.isNotEmpty()
        publish(speak = false)
        audio?.play(if (line != spoken) clips + line else clips, first = clips.size) {
            speaking = false
            publish(speak = false)
        }
        spoken = line
    }

    /** say: the phrase just tapped is still being spoken */
    private var speaking = false

    /** The dialog clip last started, so a line is spoken once, when it comes up */
    private var spoken = ""
    private var prefetchedStop = ""

    private fun act(action: (JourneyEngine) -> Unit) {
        val engine = engine ?: return
        action(engine)
        publish()
    }

    private fun publish(speak: Boolean = true) {
        val engine = engine ?: return
        val dialog = engine.dialog
        if (speak && dialog.audio != spoken) {
            // A new line: say it. A line with no recording stops whatever was being said.
            spoken = dialog.audio
            if (dialog.audio.isEmpty()) audio?.stop() else audio?.play(dialog.audio)
        }
        if (engine.stop.id != prefetchedStop) {
            prefetchedStop = engine.stop.id
            audio?.prefetch(engine.stop.narration.values.flatMap { it.values })
        }
        _screen.value = JourneyScreenState.Playing(
            journey = engine.journey,
            stop = engine.stop,
            step = if (engine.isInIntro) null else engine.step,
            player = engine.state,
            dialog = dialog,
            scene = engine.scene,
            isStepDone = engine.isStepDone,
            canGoNext = engine.canGoNext,
            canGoBack = engine.canGoBack,
            speaking = speaking,
            fraction = engine.fraction,
            virtueToast = virtueToast,
            toastSprite = toastSprite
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
            is JourneyEvent.StampEarned -> {
                track("stamp_earned", "stamp" to event.stamp)
                viewModelScope.launch { achievements.award(listOf(event.stamp), engine?.journey?.parts?.firstOrNull { it.stamp == event.stamp }?.title) }
            }
            is JourneyEvent.VirtueEarned -> {
                track("virtue_earned", "stop_id" to event.stopId, "virtue" to event.virtue)
                val earnedAt = engine?.journey?.stops?.firstOrNull { it.id == event.stopId }
                showVirtue(earnedAt?.virtueLabel.orEmpty(), earnedAt?.stickerSprite.orEmpty())
            }
            JourneyEvent.JourneyCompleted -> {
                track("journey_completed")
                local?.onCompleted?.invoke()
                if (engine?.journey?.returnToCollection == true) _returnNow.value = true
            }
            is JourneyEvent.ProgressChanged -> {
                local?.let { it.onProgress(event.progress); return }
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
        // A file shared between journeys is given by its full path in the bucket; a journey's own
        // is relative to its storage path
        val path = if (relativePath.startsWith("activities/")) relativePath else journey.storagePath + relativePath
        return "https://firebasestorage.googleapis.com/v0/b/$bucket/o/${Uri.encode(path)}?alt=media${PictureVersions.suffix(path)}"
    }

    override fun onCleared() {
        audio?.stop()
    }

    /** Called when the player is closed, so the next open starts from saved progress again. */
    fun close() {
        audio?.stop()
        spoken = ""
        prefetchedStop = ""
        engine = null
        activityId = ""
        local = null
        _screen.value = JourneyScreenState.Loading
    }

    private companion object {
        const val TAG = "JourneyPlayer"
    }
}
