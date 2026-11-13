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
    /** say: phrases said. trace: laps or one-way walks done. stamp: 1 once pressed. */
    val count: Int = 0,
    /** drag: items delivered, as (item, target). dress: items put on, as (item, slot). sort: cards sorted, as (card, bin). throw: one ("pebble", target) per hit. */
    val placed: List<JourneyPlaced> = emptyList(),
    /** drag, dress, sort, throw: the line the last drop or hit earned (a target's text, an item's text or tip); empty for none */
    val message: String = "",
    val progress: JourneyProgress,
    /** The journey was already finished when it was opened. It plays the same way. */
    val isReplay: Boolean,
    /** The completion card is on screen */
    val showCompletion: Boolean = false
)

/** What the dialog shows. [waiting] is true when it is only waiting to be read (tap to continue). */
data class JourneyDialog(val heading: String = "", val text: String, val waiting: Boolean = false)

/** What the engine reports, for analytics and saving. Names match the analytics events. */
sealed interface JourneyEvent {
    data class JourneyOpened(val stopId: String, val isReplay: Boolean) : JourneyEvent
    data class StopStarted(val stopId: String) : JourneyEvent
    data class StepCompleted(val stopId: String, val stepId: String) : JourneyEvent
    data class StopCompleted(val stopId: String) : JourneyEvent
    data class StampEarned(val stamp: String) : JourneyEvent
    data object JourneyCompleted : JourneyEvent
    /** The child chose to start again from the first stop. [stopId] is where they were. */
    data class JourneyRestarted(val stopId: String) : JourneyEvent

    /** Progress changed and should be saved. */
    data class ProgressChanged(val progress: JourneyProgress) : JourneyEvent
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
        // A finished journey being played again picks up at the stop it had reached
        val replayIndex = journey.stops.indexOfFirst { it.id == savedProgress.replayStop }
        val startIndex = when {
            forced >= 0 -> forced
            !isReplay -> firstUnfinished
            replayIndex >= 0 -> replayIndex
            else -> 0
        }
        // The intro is read whenever the journey starts from its first stop
        val showIntro = startIndex == 0 && forced < 0 && journey.introLines.isNotEmpty()
        val forcedStep = if (forced >= 0) journey.stops[forced].steps.indexOfFirst { it.id == startStep } else -1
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
            state.introLine?.let { return JourneyDialog(text = journey.introLines[it], waiting = true) }
            return when (val s = step) {
                is JourneyStep.Explain -> JourneyDialog(text = s.lines[state.line], waiting = true)
                is JourneyStep.Explore -> s.hotspots.firstOrNull { it.id == state.selected }
                    ?.let { JourneyDialog(heading = it.label, text = it.text) }
                    ?: JourneyDialog(text = s.intro)
                is JourneyStep.Say -> JourneyDialog(text = if (isStepDone && s.outro.isNotEmpty()) s.outro else s.intro)
                is JourneyStep.Stamp -> JourneyDialog(text = s.text)
                is JourneyStep.TraceLoop -> JourneyDialog(
                    text = when {
                        isStepDone -> s.doneText
                        state.count > 0 && s.lapText.isNotEmpty() -> s.lapText
                        else -> s.intro
                    }
                )
                is JourneyStep.TraceLine -> JourneyDialog(text = if (isStepDone) s.doneText else s.intro)
                is JourneyStep.Drag -> dropDialog(s.intro, s.doneText)
                is JourneyStep.Dress -> dropDialog(s.intro, s.doneText)
                // A wrong drop's tip shows until the next card is sorted
                is JourneyStep.Sort -> JourneyDialog(
                    text = when {
                        isStepDone -> s.doneText
                        state.message.isNotEmpty() -> state.message
                        else -> s.intro
                    }
                )
                is JourneyStep.Throw -> dropDialog(s.intro, s.doneText)
                is JourneyStep.NotBuilt -> JourneyDialog(heading = "Not built yet: ${s.type}", text = s.intro)
            }
        }

    /**
     * drag, dress and throw: the line the last drop or hit earned, else the done text, else the intro. A line
     * earned by the very last drop is read first (tap to continue), then the done text shows.
     */
    private fun dropDialog(intro: String, doneText: String): JourneyDialog = when {
        state.message.isNotEmpty() -> JourneyDialog(text = state.message, waiting = isStepDone)
        isStepDone -> JourneyDialog(text = doneText)
        else -> JourneyDialog(text = intro)
    }

    /** The scene image to show, relative to the journey's storage path. */
    val scene: String
        get() {
            val own = when (val s = step) {
                is JourneyStep.TraceLoop -> s.scene
                is JourneyStep.TraceLine -> s.scene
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
            if (binId != null && card.tip.isNotEmpty()) state = state.copy(message = card.tip)
            return false
        }
        state = state.copy(placed = state.placed + JourneyPlaced(cardId, card.bin), message = "")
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
        state = state.copy(placed = placed, message = message)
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
            if (targetId != null && item.tip.isNotEmpty()) state = state.copy(message = item.tip)
            return false
        }
        val placed = state.placed + JourneyPlaced(itemId, targetId)
        val target = s.targets.first { it.id == targetId }
        state = state.copy(placed = placed, message = if (s.isFull(placed, target)) target.text else "")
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
            state = state.copy(message = item.tip)
            return false
        }
        state = state.copy(placed = state.placed + JourneyPlaced(itemId, item.slot), message = item.text)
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
            }
            return
        }
        if (hasUnreadDropLine) {
            state = state.copy(message = "")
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
        } else {
            completeStop()
        }
    }

    /**
     * Start again from the first stop (and the intro), for good: the finished stops are cleared and
     * saved, so the progress bar goes back to empty and the next open starts from the beginning
     * too. Stamps already earned are kept and are not earned a second time.
     */
    fun restart() {
        val from = stop.id
        val showIntro = journey.introLines.isNotEmpty()
        val progress = state.progress.copy(completedStops = emptyList(), lastStop = "", replayStop = "")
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
        state.copy(stopIndex = stopIndex, stepIndex = stepIndex, line = 0, seen = emptyList(), selected = null, count = 0, placed = emptyList(), message = "")

    /** The stop's last step is done and the arrow was pressed: record it and move to the next stop. */
    private fun completeStop() {
        val finished = stop
        var progress = state.progress
        val newlyCompleted = finished.id !in progress.completedStops
        if (newlyCompleted) {
            progress = progress.copy(completedStops = progress.completedStops + finished.id, lastStop = finished.id)
        }
        val isLastStop = state.stopIndex == journey.stops.lastIndex
        // Playing a finished journey again: remember the stop reached, until the end is reached again
        val replayStop = if (state.isReplay && !isLastStop) journey.stops[state.stopIndex + 1].id else ""
        val replayMoved = replayStop != progress.replayStop
        progress = progress.copy(replayStop = replayStop)
        state = if (isLastStop) {
            state.copy(progress = progress, showCompletion = true)
        } else {
            atStep(state.stopIndex + 1, 0).copy(progress = progress)
        }
        if (newlyCompleted) onEvent(JourneyEvent.StopCompleted(finished.id))
        if (newlyCompleted || replayMoved) onEvent(JourneyEvent.ProgressChanged(progress))
        if (isLastStop) {
            if (!state.isReplay) onEvent(JourneyEvent.JourneyCompleted)
        } else {
            onEvent(JourneyEvent.StopStarted(stop.id))
        }
    }
}
