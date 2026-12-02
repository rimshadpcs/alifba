package com.alifba.alifba.presenation.activities.journey

// The journey player's state machine: the step-runner. No UI, no Firebase, no Android: it turns
// taps into state and reports what happened as JourneyEvents. iOS has the same machine, name for
// name, in JourneyEngine.swift; change both together.
//
// A journey opens on its intro lines (when it starts from the first stop), then runs each stop's
// steps in order. The arrow moves on only when the current step is done, so it can never leave a
// stop before that stop's last step is done.
//
//   explain    done from the start; the arrow (or a tap on the dialog) reads through its lines
//   explore    done when every hotspot has been opened
//   say        done when every phrase has been tapped, in order
//   stamp      done when the stamp has been pressed
//   trace loop done after `repeat` laps
//   trace line done after `repeat` walks from one end to the other
//   drag       done when every target has what it needs
//   dress      done when every correct item is on the figure
//   sort       done when every card is in its bin
//   throw      done when every target has had its pebbles
//   tap        done when every spot has been tapped
//   hold       done when the thing has been held long enough
//   sail       done when the boat has reached the next dock
//   chop       done after `cuts` - 1 swipes (the item is in `cuts` pieces)
//   pour, cook done when the target is full, or the food cooked
//   serve      done when the bite has been taken (the Sunnah kitchen adds it after each recipe)
//   not built  done from the start (a step type newer than this build)

data class JourneyPlayerState(
    /** Line of the journey intro on screen, or null once the stops have started */
    val introLine: Int?,
    val stopIndex: Int,
    val stepIndex: Int,
    /** explain: which line is showing */
    val line: Int = 0,
    /** explore: ids of the hotspots opened so far, in the order they were opened */
    val seen: List<String> = emptyList(),
    /** explore: the hotspot whose text is showing, or null while the step's intro is */
    val selected: String? = null,
    /** say: phrases said. trace: laps or one-way walks done. stamp: 1 once pressed. hold, sail: 1 once done. */
    val count: Int = 0,
    /** drag: items delivered, as (item, target). dress: items put on, as (item, slot). sort: cards sorted, as (card, bin). throw: one ("pebble", target) per hit. */
    val placed: List<JourneyPlaced> = emptyList(),
    /** drag, dress, sort, throw: the line the last drop or hit earned (a target's text, an item's text or tip); empty for none */
    val message: String = "",
    /** The narration key of [message] ("tip_2", "text_0"); empty when it has none */
    val messageKey: String = "",
    val progress: JourneyProgress,
    /** The journey was already finished when it was opened. It plays the same way. */
    val isReplay: Boolean,
    /** The completion card is on screen */
    val showCompletion: Boolean = false
)

/** What the dialog shows. [waiting] is true when it is only waiting to be read (tap to continue). */
data class JourneyDialog(
    val heading: String = "",
    val text: String,
    val waiting: Boolean = false,
    /** The recorded clip of [text], relative to the journey's storage path; empty when there is none */
    val audio: String = ""
)

/** What the engine reports, for analytics and saving. Names match the analytics events. */
sealed interface JourneyEvent {
    data class JourneyOpened(val stopId: String, val isReplay: Boolean) : JourneyEvent
    data class StopStarted(val stopId: String) : JourneyEvent
    data class StepCompleted(val stopId: String, val stepId: String) : JourneyEvent
    data class StopCompleted(val stopId: String) : JourneyEvent
    data class StampEarned(val stamp: String) : JourneyEvent
    /** The stop [stopId] was finished and gave its virtue. */
    data class VirtueEarned(val stopId: String, val virtue: String) : JourneyEvent
    data object JourneyCompleted : JourneyEvent
    /** The child chose to start again from the first stop. [stopId] is where they were. */
    data class JourneyRestarted(val stopId: String) : JourneyEvent

    /** Progress changed and should be saved. */
    data class ProgressChanged(val progress: JourneyProgress) : JourneyEvent
}

/** Narration keys of the two lines nearly every step has */
private const val INTRO = "intro_0"
private const val DONE = "doneText_0"

/** What the dialog says on a sail step that has no intro of its own */
private const val SAIL_HINT = "Drag the boat to the next dock."
/** What a walk step says when the content gives it no words of its own, by how the child travels */
internal fun walkHint(mode: String): String = when (mode) {
    "ark" -> "Sail the ark to the next stop."
    "basket" -> "Float the basket to the next stop."
    "whale" -> "Swim with the whale to the next stop."
    "wind" -> "Ride the wind to the next stop."
    "star" -> "Follow the star to the next stop."
    "birds" -> "Fly with the birds to the next stop."
    "lantern" -> "Carry the lantern to the next stop."
    "caravan" -> "Travel with the caravan to the next stop."
    else -> "Walk along the trail to the next stop."
}

class JourneyEngine(
    val journey: Journey,
    savedProgress: JourneyProgress,
    /** Debug builds only: open straight at this stop (and, with [startStep], this step of it) */
    startStop: String? = null,
    startStep: String? = null,
    private val onEvent: (JourneyEvent) -> Unit
) {
    var state: JourneyPlayerState
        private set

    val stop: JourneyStop get() = journey.stops[state.stopIndex]
    val step: JourneyStep get() = stop.steps[state.stepIndex]
    val isInIntro: Boolean get() = state.introLine != null
    val isLastStepOfStop: Boolean get() = state.stepIndex == stop.steps.lastIndex

    init {
        val done = savedProgress.completedStops.toSet()
        val firstUnfinished = journey.stops.indexOfFirst { it.id !in done }
        val isReplay = firstUnfinished == -1
        val forced = journey.stops.indexOfFirst { it.id == startStop }
        // Carry on from the stop and step the child was on when they left, if that is still there
        val resumed = journey.stops.indexOfFirst { it.id == savedProgress.resumeStop }
        val startIndex = when {
            forced >= 0 -> forced
            resumed >= 0 -> resumed
            !isReplay -> firstUnfinished
            else -> 0
        }
        // The intro is read whenever the journey starts from its beginning
        val showIntro = startIndex == 0 && forced < 0 && resumed < 0 && journey.introLines.isNotEmpty()
        val forcedStep = when {
            forced >= 0 -> journey.stops[forced].steps.indexOfFirst { it.id == startStep }
            resumed >= 0 -> journey.stops[resumed].steps.indexOfFirst { it.id == savedProgress.resumeStep }
            else -> -1
        }
        state = JourneyPlayerState(
            introLine = if (showIntro) 0 else null,
            stopIndex = startIndex,
            stepIndex = maxOf(forcedStep, 0),
            progress = savedProgress.copy(contentVersion = journey.version),
            isReplay = isReplay
        )
        onEvent(JourneyEvent.JourneyOpened(stop.id, isReplay))
        if (!showIntro) onEvent(JourneyEvent.StopStarted(stop.id))
    }

    /** True when the current step asks nothing more of the child. */
    val isStepDone: Boolean
        get() = isInIntro || when (val s = step) {
            is JourneyStep.Explain, is JourneyStep.NotBuilt -> true
            is JourneyStep.Explore -> s.hotspots.all { it.id in state.seen }
            is JourneyStep.Say -> state.count >= s.phrases.size
            is JourneyStep.Stamp -> state.count >= 1
            is JourneyStep.TraceLoop -> state.count >= s.repeat
            is JourneyStep.TraceLine -> state.count >= s.repeat
            is JourneyStep.Drag -> s.isDone(state.placed)
            is JourneyStep.Dress -> s.isDone(state.placed)
            is JourneyStep.Sort -> s.isDone(state.placed)
            is JourneyStep.Throw -> s.isDone(state.placed)
            is JourneyStep.Tap -> s.spots.all { it.id in state.seen }
            is JourneyStep.Hold -> state.count >= 1
            is JourneyStep.Sail -> state.count >= 1
            is JourneyStep.Walk -> state.count >= 1
            is JourneyStep.Chop -> state.count >= s.swipes
            is JourneyStep.Wash -> state.count >= 3
            is JourneyStep.Pour, is JourneyStep.Cook, is JourneyStep.Serve -> state.count >= 1
        }

    /**
     * How far through the journey the child is, 0 to 1, for the progress bar: the stops before
     * this one, plus the steps already passed in this one. It moves with every step.
     */
    val fraction: Float
        get() = when {
            state.showCompletion -> 1f
            isInIntro -> state.stopIndex.toFloat() / journey.stops.size
            else -> (state.stopIndex + state.stepIndex.toFloat() / stop.steps.size) / journey.stops.size
        }

    /** The arrow is lit only when the current step is done. */
    val canGoNext: Boolean get() = isStepDone && !state.showCompletion

    /** What the dialog says right now. */
    val dialog: JourneyDialog
        get() {
            state.introLine?.let {
                return JourneyDialog(text = journey.introLines[it], waiting = true, audio = journey.introNarration["lines_$it"].orEmpty())
            }
            return when (val s = step) {
                is JourneyStep.Explain -> JourneyDialog(text = s.lines[state.line], waiting = true, audio = clip("lines_${state.line}"))
                is JourneyStep.Explore -> s.hotspots.indexOfFirst { it.id == state.selected }.takeIf { it >= 0 }
                    ?.let { JourneyDialog(heading = s.hotspots[it].label, text = s.hotspots[it].text, audio = clip("text_$it")) }
                    ?: JourneyDialog(text = s.intro, audio = clip(INTRO))
                is JourneyStep.Say ->
                    if (isStepDone && s.outro.isNotEmpty()) JourneyDialog(text = s.outro, audio = clip("outro_0"))
                    else JourneyDialog(text = s.intro, audio = clip(INTRO))
                is JourneyStep.Stamp -> JourneyDialog(text = s.text, audio = clip("text_0"))
                is JourneyStep.TraceLoop -> when {
                    isStepDone && s.doneText.isNotEmpty() -> JourneyDialog(text = s.doneText, audio = clip(DONE))
                    isStepDone -> JourneyDialog(text = s.intro, audio = clip(INTRO))
                    state.count > 0 && s.lapText.isNotEmpty() -> JourneyDialog(text = s.lapText, audio = clip("lapText_0"))
                    else -> JourneyDialog(text = s.intro, audio = clip(INTRO))
                }
                is JourneyStep.TraceLine -> plainDialog(s.intro, s.doneText)
                is JourneyStep.Drag -> dropDialog(s.intro, s.doneText)
                is JourneyStep.Dress -> dropDialog(s.intro, s.doneText)
                // A wrong drop's tip shows until the next card is sorted
                is JourneyStep.Sort -> when {
                    isStepDone -> JourneyDialog(text = s.doneText, audio = clip(DONE))
                    state.message.isNotEmpty() -> JourneyDialog(text = state.message, audio = clip(state.messageKey))
                    else -> JourneyDialog(text = s.intro, audio = clip(INTRO))
                }
                is JourneyStep.Throw -> dropDialog(s.intro, s.doneText)
                is JourneyStep.Tap -> plainDialog(s.intro, s.doneText)
                is JourneyStep.Hold -> plainDialog(s.intro, s.doneText)
                is JourneyStep.Sail -> JourneyDialog(text = s.intro.ifEmpty { SAIL_HINT }, audio = clip(INTRO))
                is JourneyStep.Walk -> JourneyDialog(text = s.intro.ifEmpty { walkHint(s.mode) }, audio = clip(INTRO))
                is JourneyStep.NotBuilt -> JourneyDialog(heading = "Not built yet: ${s.type}", text = s.intro, audio = clip(INTRO))
                is JourneyStep.Chop -> plainDialog(s.intro, s.doneText)
                // Each stage at the sink has its own line: turn the tap on, wash it, turn the tap off
                is JourneyStep.Wash -> when {
                    isStepDone && s.doneText.isNotEmpty() -> JourneyDialog(text = s.doneText, audio = clip(DONE))
                    state.count >= 2 -> JourneyDialog(text = s.offText, audio = clip("offText_0"))
                    state.count == 1 -> JourneyDialog(text = s.scrubText, audio = clip("scrubText_0"))
                    else -> JourneyDialog(text = s.intro, audio = clip(INTRO))
                }
                is JourneyStep.Pour -> plainDialog(s.intro, s.doneText)
                is JourneyStep.Cook -> plainDialog(s.intro, s.doneText)
                is JourneyStep.Serve -> plainDialog(s.intro, s.doneText)
            }
        }

    /** The recorded clip of one of the current step's lines, by its narration key; empty if there is none. */
    private fun clip(key: String): String = if (key.isEmpty()) "" else stop.narration[step.id]?.get(key).orEmpty()

    /** say: the clips to play when phrase [index] is tapped: the Arabic, then its meaning. */
    fun phraseClips(index: Int): List<String> =
        if (isInIntro || step !is JourneyStep.Say) emptyList()
        else listOf(clip("arabic_$index"), clip("meaning_$index")).filter { it.isNotEmpty() }

    /** The done text once the step is done, the intro until then. */
    /** A step with no done text keeps its intro up once it is done. */
    private fun plainDialog(intro: String, doneText: String): JourneyDialog =
        if (isStepDone && doneText.isNotEmpty()) JourneyDialog(text = doneText, audio = clip(DONE)) else JourneyDialog(text = intro, audio = clip(INTRO))

    /**
     * drag, dress and throw: the line the last drop or hit earned, else the done text, else the intro. A line
     * earned by the very last drop is read first (tap to continue), then the done text shows.
     */
    private fun dropDialog(intro: String, doneText: String): JourneyDialog = when {
        state.message.isNotEmpty() -> JourneyDialog(text = state.message, waiting = isStepDone, audio = clip(state.messageKey))
        isStepDone && doneText.isNotEmpty() -> JourneyDialog(text = doneText, audio = clip(DONE))
        else -> JourneyDialog(text = intro, audio = clip(INTRO))
    }

    /** The scene image to show, relative to the journey's storage path. */
    val scene: String
        get() {
            val own = when (val s = step) {
                is JourneyStep.TraceLoop -> s.scene
                is JourneyStep.TraceLine -> s.scene
                is JourneyStep.Drag -> s.scene
                else -> ""
            }
            return own.takeIf { it.isNotEmpty() && !isInIntro } ?: stop.scene
        }

    /**
     * The dialog was tapped: reads on through text that is only waiting to be read (the intro and
     * explain lines). It never leaves a stop; that takes the arrow.
     */
    fun onDialogTap() {
        if (isInIntro) return onNext()
        if (hasUnreadDropLine) return onNext()
        val s = step as? JourneyStep.Explain ?: return
        if (state.line < s.lines.lastIndex || !isLastStepOfStop) onNext()
    }

    /** explore: a hotspot was tapped. */
    fun onHotspot(id: String) {
        val s = step as? JourneyStep.Explore ?: return
        if (isInIntro || s.hotspots.none { it.id == id }) return
        val wasDone = isStepDone
        state = state.copy(selected = id, seen = if (id in state.seen) state.seen else state.seen + id)
        if (!wasDone && isStepDone) onEvent(JourneyEvent.StepCompleted(stop.id, s.id))
    }

    /** tap: a spot was tapped for the first time. */
    fun onTapSpot(id: String) {
        val s = step as? JourneyStep.Tap ?: return
        if (isInIntro || id in state.seen || s.spots.none { it.id == id }) return
        state = state.copy(seen = state.seen + id)
        if (isStepDone) onEvent(JourneyEvent.StepCompleted(stop.id, s.id))
    }

    /** hold: the thing was held long enough (the cup is full, or empty). */
    fun onHeld() {
        val s = step as? JourneyStep.Hold ?: return
        if (isInIntro || state.count >= 1) return
        state = state.copy(count = 1)
        onEvent(JourneyEvent.StepCompleted(stop.id, s.id))
    }

    /** chop: one swipe across the item cut it once more. */
    fun onCut() {
        val s = step as? JourneyStep.Chop ?: return
        if (isInIntro || state.count >= s.swipes) return
        state = state.copy(count = state.count + 1)
        if (isStepDone) onEvent(JourneyEvent.StepCompleted(stop.id, s.id))
    }

    /** wash: the sink reached [stage]: 1 the tap is on, 2 the item is clean, 3 the tap is off. Only the next stage counts. */
    fun onWashStage(stage: Int) {
        val s = step as? JourneyStep.Wash ?: return
        if (isInIntro || stage != state.count + 1 || stage > 3) return
        state = state.copy(count = stage)
        if (isStepDone) onEvent(JourneyEvent.StepCompleted(stop.id, s.id))
    }

    /** pour, cook, serve: the target is full, the food is cooked, or the bite was taken. */
    fun onFinished() {
        val s = step.takeIf { it is JourneyStep.Pour || it is JourneyStep.Cook || it is JourneyStep.Serve } ?: return
        if (isInIntro || state.count >= 1) return
        state = state.copy(count = 1)
        onEvent(JourneyEvent.StepCompleted(stop.id, s.id))
    }

    /** sail, walk: the boat reached the next dock, or the walker the next stop. */
    fun onSailed() {
        val s = step.takeIf { it is JourneyStep.Sail || it is JourneyStep.Walk } ?: return
        if (isInIntro || state.count >= 1) return
        state = state.copy(count = 1)
        onEvent(JourneyEvent.StepCompleted(stop.id, s.id))
    }

    /** say: phrase [index] was tapped. Only the next unsaid phrase counts. */
    fun onPhrase(index: Int) {
        val s = step as? JourneyStep.Say ?: return
        if (isInIntro || index != state.count || index >= s.phrases.size) return
        state = state.copy(count = state.count + 1)
        if (isStepDone) onEvent(JourneyEvent.StepCompleted(stop.id, s.id))
    }

    /** trace: one lap was walked (loop), or one walk from end to end (line). */
    fun onLap() {
        val s = step
        val repeat = when (s) {
            is JourneyStep.TraceLoop -> s.repeat
            is JourneyStep.TraceLine -> s.repeat
            else -> return
        }
        if (isInIntro || state.count >= repeat) return
        state = state.copy(count = state.count + 1)
        if (isStepDone) onEvent(JourneyEvent.StepCompleted(stop.id, s.id))
    }

    /** A finished drag, dress or throw step whose last drop earned a line that hasn't been read past yet. */
    private val hasUnreadDropLine: Boolean
        get() = !isInIntro && (step is JourneyStep.Drag || step is JourneyStep.Dress || step is JourneyStep.Throw) &&
            isStepDone && state.message.isNotEmpty()

    /**
     * sort: [cardId] was let go over [binId] (null: over nothing). Returns true if that is the
     * card's bin, so the view can drop it in; false means it goes back to the pile, and a drop
     * in the wrong bin shows the card's tip. Only the card on top of the pile can be sorted.
     */
    fun onSort(cardId: String, binId: String?): Boolean {
        val s = step as? JourneyStep.Sort ?: return false
        if (isInIntro) return false
        val card = s.left(state.placed).firstOrNull()?.takeIf { it.id == cardId } ?: return false
        if (card.bin != binId) {
            if (binId != null && card.tip.isNotEmpty()) state = state.copy(message = card.tip, messageKey = "tip_${s.cards.indexOf(card)}")
            return false
        }
        state = state.copy(placed = state.placed + JourneyPlaced(cardId, card.bin), message = "", messageKey = "")
        if (isStepDone) onEvent(JourneyEvent.StepCompleted(stop.id, s.id))
        return true
    }

    /**
     * throw: a pebble landed on [targetId]. Returns true if it counted. A target's after-text
     * shows when it is finished and stays until the next one is.
     */
    fun onThrow(targetId: String): Boolean {
        val s = step as? JourneyStep.Throw ?: return false
        if (isInIntro || !s.accepts(state.placed, targetId)) return false
        val placed = state.placed + JourneyPlaced("pebble", targetId)
        val target = s.targets.first { it.id == targetId }
        val message = when {
            s.isFull(placed, target) && target.afterText.isNotEmpty() -> target.afterText
            s.isDone(placed) -> ""
            else -> state.message
        }
        val key = when (message) {
            "" -> ""
            target.afterText -> "afterText_${s.targets.indexOf(target)}"
            else -> state.messageKey
        }
        state = state.copy(placed = placed, message = message, messageKey = key)
        if (isStepDone) onEvent(JourneyEvent.StepCompleted(stop.id, s.id))
        return true
    }

    /**
     * drag: [itemId] was let go over [targetId] (null: over nothing). Returns true if the target took
     * it, so the view can snap it in; false means it goes back where it was. An item no target
     * takes shows its tip.
     */
    fun onDrop(itemId: String, targetId: String?): Boolean {
        val s = step as? JourneyStep.Drag ?: return false
        val item = s.items.firstOrNull { it.id == itemId } ?: return false
        if (isInIntro || isStepDone) return false
        if (targetId == null || !s.accepts(state.placed, itemId, targetId)) {
            // Only a drop on a target earns the tip; letting go in the open just puts the item back
            if (targetId != null && item.tip.isNotEmpty()) state = state.copy(message = item.tip, messageKey = "tip_${s.items.indexOf(item)}")
            return false
        }
        val placed = state.placed + JourneyPlaced(itemId, targetId)
        val target = s.targets.first { it.id == targetId }
        val full = s.isFull(placed, target) && target.text.isNotEmpty()
        state = state.copy(placed = placed, message = if (full) target.text else "", messageKey = if (full) "text_${s.targets.indexOf(target)}" else "")
        if (isStepDone) onEvent(JourneyEvent.StepCompleted(stop.id, s.id))
        return true
    }

    /**
     * dress: [itemId] was let go over the figure. Returns true if it goes on (the view moves it to
     * its slot); false means it goes back, and a wrong item shows its tip.
     */
    fun onDress(itemId: String): Boolean {
        val s = step as? JourneyStep.Dress ?: return false
        val item = s.items.firstOrNull { it.id == itemId } ?: return false
        if (isInIntro || isStepDone || state.placed.any { it.item == itemId }) return false
        if (!item.correct || item.slot.isEmpty()) {
            state = state.copy(message = item.tip, messageKey = "tip_${s.items.indexOf(item)}")
            return false
        }
        state = state.copy(placed = state.placed + JourneyPlaced(itemId, item.slot), message = item.text, messageKey = if (item.text.isEmpty()) "" else "text_${s.items.indexOf(item)}")
        if (isStepDone) onEvent(JourneyEvent.StepCompleted(stop.id, s.id))
        return true
    }

    /** stamp: the stamp was pressed. It is earned, and saved, straight away. */
    fun onStampPressed() {
        val s = step as? JourneyStep.Stamp ?: return
        if (isInIntro || state.count >= 1) return
        var progress = state.progress
        val earned = s.stamp !in progress.stamps
        if (earned) progress = progress.copy(stamps = progress.stamps + s.stamp)
        state = state.copy(count = 1, progress = progress)
        onEvent(JourneyEvent.StepCompleted(stop.id, s.id))
        if (earned) {
            onEvent(JourneyEvent.StampEarned(s.stamp))
            onEvent(JourneyEvent.ProgressChanged(progress))
        }
    }

    /** The arrow. Does nothing until the current step is done. */
    fun onNext() {
        if (!canGoNext) return
        val introLine = state.introLine
        if (introLine != null) {
            if (introLine < journey.introLines.lastIndex) {
                state = state.copy(introLine = introLine + 1)
            } else {
                state = state.copy(introLine = null)
                onEvent(JourneyEvent.StopStarted(stop.id))
                savePlace()
            }
            return
        }
        if (hasUnreadDropLine) {
            state = state.copy(message = "", messageKey = "")
            return
        }
        val current = step
        if (current is JourneyStep.Explain && state.line < current.lines.lastIndex) {
            state = state.copy(line = state.line + 1)
            return
        }
        // Explain and not-built steps have nothing to do, so they are complete when they are left
        if (current is JourneyStep.Explain || current is JourneyStep.NotBuilt) {
            onEvent(JourneyEvent.StepCompleted(stop.id, current.id))
        }
        if (!isLastStepOfStop) {
            state = atStep(state.stopIndex, state.stepIndex + 1)
            savePlace()
        } else {
            completeStop()
        }
    }

    /**
     * Remembers the stop and step now on screen, so the journey can be carried on from here after
     * it is closed. What was done inside a step (three of seven laps) is not kept: it starts afresh.
     */
    /** Saves the place now, before the child leaves for another activity. */
    fun saveHere() = savePlace()

    private fun savePlace() {
        val here = if (isInIntro || state.showCompletion) "" to "" else stop.id to step.id
        val progress = state.progress.copy(resumeStop = here.first, resumeStep = here.second)
        if (progress == state.progress) return
        state = state.copy(progress = progress)
        onEvent(JourneyEvent.ProgressChanged(progress))
    }

    /** The back button is lit everywhere except the very beginning and the completion card. */
    val canGoBack: Boolean
        get() = !state.showCompletion && when (val introLine = state.introLine) {
            null -> true
            else -> introLine > 0
        }

    /**
     * The back button: one segment back. Inside an explain step (or the intro) that is the line
     * before; otherwise it is the step before, started afresh, which may be the last step of the
     * stop before. From the first step of the journey it goes back to the intro. Nothing saved
     * changes: finished stops and stamps stay as they are.
     */
    fun onBack() {
        if (!canGoBack) return
        val introLine = state.introLine
        if (introLine != null) {
            state = state.copy(introLine = introLine - 1)
            return
        }
        if (step is JourneyStep.Explain && state.line > 0) {
            state = state.copy(line = state.line - 1)
            return
        }
        state = when {
            state.stepIndex > 0 -> atStep(state.stopIndex, state.stepIndex - 1)
            state.stopIndex > 0 -> atStep(state.stopIndex - 1, journey.stops[state.stopIndex - 1].steps.lastIndex)
            journey.introLines.isNotEmpty() -> atStep(0, 0).copy(introLine = journey.introLines.lastIndex)
            else -> return
        }
        savePlace()
    }

    /**
     * Start again from the first stop (and the intro), for good: the finished stops are cleared and
     * saved, so the progress bar goes back to empty and the next open starts from the beginning
     * too. Stamps already earned are kept and are not earned a second time.
     */
    fun restart() {
        val from = stop.id
        val showIntro = journey.introLines.isNotEmpty()
        val progress = state.progress.copy(completedStops = emptyList(), lastStop = "", resumeStop = "", resumeStep = "")
        state = atStep(0, 0).copy(
            introLine = if (showIntro) 0 else null,
            progress = progress,
            isReplay = false,
            showCompletion = false
        )
        onEvent(JourneyEvent.JourneyRestarted(from))
        onEvent(JourneyEvent.ProgressChanged(progress))
        if (!showIntro) onEvent(JourneyEvent.StopStarted(stop.id))
    }

    private fun atStep(stopIndex: Int, stepIndex: Int) =
        state.copy(stopIndex = stopIndex, stepIndex = stepIndex, line = 0, seen = emptyList(), selected = null, count = 0, placed = emptyList(), message = "", messageKey = "")

    /** The stop's last step is done and the arrow was pressed: record it and move to the next stop. */
    private fun completeStop() {
        val finished = stop
        var progress = state.progress
        val newlyCompleted = finished.id !in progress.completedStops
        if (newlyCompleted) {
            progress = progress.copy(completedStops = progress.completedStops + finished.id, lastStop = finished.id)
        }
        // The stop's virtue is shown each time the stop is finished, and kept the first time
        val virtue = finished.virtueId.takeIf { it.isNotEmpty() && newlyCompleted }
        if (virtue != null) {
            // A stop with a sticker picture gives a sticker; any other, a virtue
            progress = if (finished.stickerSprite.isNotEmpty()) progress.copy(stickers = (progress.stickers + virtue).distinct())
            else progress.copy(virtues = (progress.virtues + virtue).distinct())
        }
        val isLastStop = state.stopIndex == journey.stops.lastIndex
        // The place to carry on from is the next stop's first step; none once the journey is finished
        val next = if (isLastStop) null else journey.stops[state.stopIndex + 1]
        progress = progress.copy(resumeStop = next?.id.orEmpty(), resumeStep = next?.steps?.first()?.id.orEmpty())
        state = if (isLastStop) {
            state.copy(progress = progress, showCompletion = true)
        } else {
            atStep(state.stopIndex + 1, 0).copy(progress = progress)
        }
        if (newlyCompleted) onEvent(JourneyEvent.StopCompleted(finished.id))
        if (virtue != null) onEvent(JourneyEvent.VirtueEarned(finished.id, virtue))
        onEvent(JourneyEvent.ProgressChanged(progress))
        if (isLastStop) {
            if (!state.isReplay) onEvent(JourneyEvent.JourneyCompleted)
        } else {
            onEvent(JourneyEvent.StopStarted(stop.id))
        }
    }
}
