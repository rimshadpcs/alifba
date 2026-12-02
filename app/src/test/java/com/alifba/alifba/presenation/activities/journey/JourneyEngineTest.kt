package com.alifba.alifba.presenation.activities.journey

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

// Walks the step-runner the way a child would, on a small journey shaped like the Hajj one (two
// parts, each ending in a stamp step). The iOS engine is a line-for-line port of the one tested here.
class JourneyEngineTest {

    private val spots = listOf(
        JourneyHotspot("kaaba-door", "Door", JourneyAnchor(0.4f, 0.5f), "The door."),
        JourneyHotspot("black-stone", "Black Stone", JourneyAnchor(0.3f, 0.6f), "The stone.")
    )
    private val phrases = listOf(JourneyPhrase("ا", "a", "first"), JourneyPhrase("ب", "b", "second"))

    private val journey = Journey(
        id = "test", version = 3, premium = false, storagePath = "activities/test/v1/",
        introLines = listOf("Intro 1", "Intro 2"),
        parts = listOf(JourneyPart("one", 1, "Part one", "stamp_one"), JourneyPart("two", 2, "Part two", "stamp_two")),
        stops = listOf(
            JourneyStop("a", 1, "one", "scenes/a.webp", "A", "First", listOf(
                JourneyStep.Explain("a-1", listOf("Line 1", "Line 2")),
                JourneyStep.Explore("a-2", "Look around", spots),
                JourneyStep.Say("a-3", "Say it", phrases, "Well said"),
                JourneyStep.NotBuilt("a-4", "drag", "Drag it"),
                JourneyStep.Stamp("a-5", "stamp_one", "Stamp one!")
            )),
            JourneyStop("b", 2, "two", "scenes/b.webp", "B", "Second", listOf(
                JourneyStep.TraceLoop("b-1", "kaaba", "black-stone", 3, "scenes/a.webp", "Walk", "Keep going", "Done walking"),
                JourneyStep.Explain("b-2", listOf("Only line"))
            )),
            JourneyStop("c", 3, "two", "scenes/c.webp", "C", "Third", listOf(
                JourneyStep.Stamp("c-1", "stamp_two", "Stamp two!")
            ))
        )
    )

    private val events = mutableListOf<JourneyEvent>()

    /** Progress without the saved place, for checks that are about what was earned. */
    private fun JourneyProgress.earned() = copy(resumeStop = "", resumeStep = "")
    private fun List<JourneyEvent>.earned() = map { if (it is JourneyEvent.ProgressChanged) JourneyEvent.ProgressChanged(it.progress.earned()) else it }
    private fun engine(progress: JourneyProgress = JourneyProgress()) = JourneyEngine(journey, progress, onEvent = { events += it })

    /** Reads the two intro lines. */
    private fun JourneyEngine.passIntro() = repeat(2) { onNext() }

    @Test
    fun `a new journey opens on its intro, and the first stop starts after it`() {
        val e = engine()
        assertEquals(0, e.state.introLine)
        assertEquals(JourneyDialog(text = "Intro 1", waiting = true), e.dialog)
        assertTrue(e.canGoNext)
        assertFalse(events.any { it is JourneyEvent.StopStarted })

        e.onDialogTap()
        assertEquals("Intro 2", e.dialog.text)
        e.onNext()
        assertNull(e.state.introLine)
        assertEquals(JourneyDialog(text = "Line 1", waiting = true), e.dialog)
        assertEquals(listOf(JourneyEvent.JourneyOpened("a", false), JourneyEvent.StopStarted("a")), events.filter { it !is JourneyEvent.ProgressChanged })
        assertEquals("the place is saved once the first stop starts", "a", e.state.progress.resumeStop)
    }

    @Test
    fun `explain reads line by line and then moves to the next step`() {
        val e = engine().apply { passIntro() }
        e.onNext()
        assertEquals("Line 2", e.dialog.text)
        e.onNext()
        assertTrue(e.step is JourneyStep.Explore)
        assertTrue(JourneyEvent.StepCompleted("a", "a-1") in events)
    }

    @Test
    fun `explore keeps the arrow off until every hotspot has been opened`() {
        val e = engine().apply { passIntro(); onNext(); onNext() }
        assertEquals(JourneyDialog(text = "Look around"), e.dialog)
        assertFalse(e.canGoNext)
        e.onNext()
        assertTrue("the arrow did nothing", e.step is JourneyStep.Explore)

        e.onHotspot("black-stone")
        assertEquals(JourneyDialog(heading = "Black Stone", text = "The stone."), e.dialog)
        assertFalse(e.canGoNext)
        e.onHotspot("black-stone")
        e.onHotspot("nowhere")
        assertEquals(listOf("black-stone"), e.state.seen)

        e.onHotspot("kaaba-door")
        assertTrue(e.canGoNext)
        assertEquals(1, events.count { it == JourneyEvent.StepCompleted("a", "a-2") })
        // Looking again at one already opened is fine and changes nothing
        e.onHotspot("black-stone")
        assertEquals("The stone.", e.dialog.text)
        assertEquals(1, events.count { it == JourneyEvent.StepCompleted("a", "a-2") })
    }

    @Test
    fun `say takes the phrases in order and then shows the outro`() {
        val e = engine().apply { passIntro(); onNext(); onNext(); onHotspot("kaaba-door"); onHotspot("black-stone"); onNext() }
        assertEquals("Say it", e.dialog.text)
        e.onPhrase(1)
        assertEquals("out of order: ignored", 0, e.state.count)
        e.onPhrase(0)
        e.onPhrase(0)
        assertEquals(1, e.state.count)
        assertFalse(e.canGoNext)
        e.onPhrase(1)
        assertTrue(e.canGoNext)
        assertEquals("Well said", e.dialog.text)
    }

    /** Plays stop "a" up to its stamp step. */
    private fun JourneyEngine.toStampOfA() {
        passIntro(); onNext(); onNext()
        onHotspot("kaaba-door"); onHotspot("black-stone"); onNext()
        onPhrase(0); onPhrase(1); onNext()
        onNext() // the not-built step is passed with the arrow
    }

    @Test
    fun `a step that is not built yet names itself and can be passed`() {
        val e = engine().apply { passIntro(); onNext(); onNext(); onHotspot("kaaba-door"); onHotspot("black-stone"); onNext(); onPhrase(0); onPhrase(1); onNext() }
        assertEquals(JourneyDialog(heading = "Not built yet: drag", text = "Drag it"), e.dialog)
        assertTrue(e.canGoNext)
    }

    @Test
    fun `the stamp is earned and saved when pressed, and the stop is recorded when the arrow leaves it`() {
        val e = engine().apply { toStampOfA() }
        assertTrue(e.step is JourneyStep.Stamp)
        assertTrue(e.isLastStepOfStop)
        assertFalse("not until it is pressed", e.canGoNext)
        e.onNext()
        assertEquals(0, e.state.stopIndex)

        events.clear()
        e.onStampPressed()
        e.onStampPressed()
        val stamped = JourneyProgress(stamps = listOf("stamp_one"), contentVersion = 3)
        assertEquals(
            listOf(JourneyEvent.StepCompleted("a", "a-5"), JourneyEvent.StampEarned("stamp_one"), JourneyEvent.ProgressChanged(stamped)),
            events.earned()
        )
        assertTrue(e.canGoNext)

        events.clear()
        e.onNext()
        val done = stamped.copy(completedStops = listOf("a"), lastStop = "a")
        assertEquals(listOf(JourneyEvent.StopCompleted("a"), JourneyEvent.ProgressChanged(done), JourneyEvent.StopStarted("b")), events.earned())
        assertEquals("the place to carry on from is the next stop", "b", e.state.progress.resumeStop)
        assertEquals(1, e.state.stopIndex)
        assertEquals(0, e.state.stepIndex)
    }

    @Test
    fun `trace counts laps, changes its text, shows its own scene and stops at repeat`() {
        val e = engine(JourneyProgress(completedStops = listOf("a")))
        assertNull("no intro when resuming past the first stop", e.state.introLine)
        assertEquals("scenes/a.webp", e.scene)
        assertEquals("Walk", e.dialog.text)
        e.onLap()
        assertEquals("Keep going", e.dialog.text)
        assertFalse(e.canGoNext)
        e.onLap(); e.onLap(); e.onLap()
        assertEquals(3, e.state.count)
        assertEquals("Done walking", e.dialog.text)
        assertTrue(e.canGoNext)
        e.onNext()
        assertEquals("the next step is back on the stop's own scene", "scenes/b.webp", e.scene)
    }

    @Test
    fun `tapping the dialog never leaves a stop`() {
        val e = engine(JourneyProgress(completedStops = listOf("a")))
        repeat(3) { e.onLap() }
        e.onDialogTap()
        assertTrue("the dialog does nothing on a trace step", e.step is JourneyStep.TraceLoop)
        e.onNext()
        assertEquals("Only line", e.dialog.text)
        e.onDialogTap()
        assertEquals("still on the last step of stop b", 1, e.state.stopIndex)
        e.onNext()
        assertEquals(2, e.state.stopIndex)
    }

    @Test
    fun `finishing the last stop shows the completion card and reports the journey once`() {
        val e = engine(JourneyProgress(completedStops = listOf("a", "b"), stamps = listOf("stamp_one")))
        e.onStampPressed()
        events.clear()
        e.onNext()
        assertTrue(e.state.showCompletion)
        assertFalse(e.canGoNext)
        assertEquals(listOf("a", "b", "c"), e.state.progress.completedStops)
        assertEquals(listOf("stamp_one", "stamp_two"), e.state.progress.stamps)
        assertEquals(JourneyEvent.JourneyCompleted, events.last())
        e.onNext()
        assertEquals(1, events.count { it == JourneyEvent.JourneyCompleted })
    }

    @Test
    fun `a finished journey replays from the start with the same rules and earns nothing twice`() {
        val all = JourneyProgress(completedStops = listOf("a", "b", "c"), stamps = listOf("stamp_one", "stamp_two"))
        val e = engine(all)
        assertTrue(e.state.isReplay)
        assertEquals(0, e.state.introLine)
        e.toStampOfA()
        events.clear()
        e.onStampPressed()
        assertEquals(listOf<JourneyEvent>(JourneyEvent.StepCompleted("a", "a-5")), events)
        events.clear()
        e.onNext()
        // Only where the replay has got to is saved; nothing is earned or completed again
        assertEquals(listOf<JourneyEvent>(JourneyEvent.StopStarted("b")), events.filter { it !is JourneyEvent.ProgressChanged })
        assertTrue(events.filterIsInstance<JourneyEvent.ProgressChanged>().all { it.progress.earned() == all.copy(contentVersion = 3) })
    }

    @Test
    fun `the real document shape parses, and old or unknown shapes do not play as something else`() {
        val doc = mapOf(
            "type" to "journey", "version" to 3L, "premium" to false, "storagePath" to "activities/x/v1/",
            "intro" to mapOf("lines" to listOf("Hello")),
            "parts" to listOf(mapOf("id" to "p", "order" to 1L, "title" to "P", "stamp" to "s")),
            "stops" to listOf(
                mapOf("id" to "old", "order" to 2L, "part" to "p", "interaction" to "tap", "scene" to "scenes/old.webp", "title" to "Old", "subtitle" to ""),
                mapOf(
                    "id" to "tawaf", "order" to 1L, "part" to "p", "scene" to "scenes/tawaf.webp", "title" to "Tawaf", "subtitle" to "Seven",
                    "steps" to listOf(
                        mapOf("id" to "t-1", "type" to "explore", "intro" to "Look", "hotspots" to listOf(
                            mapOf("id" to "black-stone", "label" to "Black Stone", "anchor" to mapOf("x" to 0.3, "y" to 0.7), "text" to "Here")
                        )),
                        mapOf("id" to "t-2", "type" to "trace", "path" to "loop", "around" to "kaaba", "start" to "black-stone", "direction" to "anticlockwise", "repeat" to 7L, "intro" to "Walk", "doneText" to "Done"),
                        mapOf("id" to "t-3", "type" to "trace", "path" to "line", "from" to "safa", "to" to "marwah", "repeat" to 7L, "intro" to "Walk the line", "doneText" to "Done"),
                        mapOf("id" to "t-4", "type" to "dance", "intro" to "Dance"),
                        mapOf("id" to "t-5", "type" to "say", "intro" to "Say", "phrases" to listOf(mapOf("arabic" to "ا", "transliteration" to "a", "meaning" to "m")))
                    )
                )
            )
        )
        val j = Journey.fromFirestore("x", doc)!!
        assertEquals(listOf("Hello"), j.introLines)
        assertEquals("the stop without steps is dropped", listOf("tawaf"), j.stops.map { it.id })
        val steps = j.stops[0].steps
        assertEquals(JourneyStep.TraceLoop("t-2", "kaaba", "black-stone", 7, "", "Walk", "", "Done", direction = "anticlockwise"), steps[1])
        assertEquals(JourneyStep.TraceLine("t-3", "safa", "marwah", 7, "", "Walk the line", "Done"), steps[2])
        assertEquals(JourneyStep.NotBuilt("t-4", "dance", "Dance"), steps[3])
        assertEquals("", (steps[4] as JourneyStep.Say).outro)
        // A place comes from the stop's own hotspot when it has one, else from the usual positions
        assertEquals(JourneyAnchor(0.3f, 0.7f), j.stops[0].place("black-stone"))
        assertEquals(JourneyAnchor(0.5f, 0.45f), j.stops[0].place("kaaba"))
        assertEquals("Black Stone", j.stops[0].placeLabel("black-stone"))
        assertEquals("Safa", j.stops[0].placeLabel("safa"))
    }

    // ---- drag and dress ----

    private fun item(id: String, count: Int = 1, reject: Boolean = false, tip: String = "") = JourneyDragItem(id, id, id, count, reject, tip)
    private fun target(id: String, accepts: List<String>, needed: Int? = null, text: String = "") =
        JourneyDragTarget(id, JourneyAnchor(0.5f, 0.5f), accepts, id, "", "", needed, text)

    private fun single(vararg steps: JourneyStep) = JourneyEngine(
        Journey("t", 3, false, "activities/t/v1/", emptyList(), listOf(JourneyPart("p", 1, "P", "s")),
            listOf(JourneyStop("only", 1, "p", "scenes/only.webp", "Only", "", steps.toList()))),
        JourneyProgress(),
        onEvent = { events += it }
    )

    @Test
    fun `drag - each target wants one of each item it accepts, and a wanted item always has a copy`() {
        val wash = JourneyStep.Drag("d", "Wash", listOf(item("water"), item("clippers")),
            listOf(target("man", listOf("water", "clippers"), text = "Man is clean"), target("woman", listOf("water", "clippers"))), "All clean")
        val e = single(wash)
        assertEquals("Wash", e.dialog.text)
        assertFalse(e.onDrop("water", null))
        assertEquals("letting go in the open says nothing", "Wash", e.dialog.text)

        assertTrue(e.onDrop("water", "man"))
        assertFalse("he has had the water", e.onDrop("water", "man"))
        assertEquals("the jug is still wanted by the woman", 1, wash.copiesLeft(e.state.placed, wash.items[0]))
        assertTrue(e.onDrop("clippers", "man"))
        assertEquals(JourneyDialog(text = "Man is clean"), e.dialog)
        assertFalse(e.canGoNext)

        assertTrue(e.onDrop("water", "woman"))
        assertEquals("a new drop clears the old line", "Wash", e.dialog.text)
        assertEquals(0, wash.copiesLeft(e.state.placed, wash.items[0]))
        assertTrue(e.onDrop("clippers", "woman"))
        assertEquals("All clean", e.dialog.text)
        assertTrue(e.canGoNext)
        assertFalse("nothing more is taken once done", e.onDrop("water", "man"))
    }

    @Test
    fun `drag - a needed count fills up, rejects show their tip, spare copies stay`() {
        val collect = JourneyStep.Drag("d", "Collect", listOf(item("pebble", count = 4), item("rock", count = 2, reject = true, tip = "Too big")),
            listOf(target("pouch", listOf("pebble"), needed = 3)), "Collected")
        val e = single(collect)
        assertFalse(e.onDrop("rock", "pouch"))
        assertEquals("Too big", e.dialog.text)
        assertFalse(e.onDrop("rock", null))
        repeat(2) { assertTrue(e.onDrop("pebble", "pouch")) }
        assertEquals(2 to 3, collect.progress(e.state.placed, collect.targets[0]))
        assertEquals(2, collect.copiesLeft(e.state.placed, collect.items[0]))
        assertTrue(e.onDrop("pebble", "pouch"))
        assertTrue(e.canGoNext)
        assertEquals("Collected", e.dialog.text)
        assertEquals("one pebble is left lying there", 1, collect.copiesLeft(e.state.placed, collect.items[0]))
        assertEquals(2, collect.copiesLeft(e.state.placed, collect.items[1]))
    }

    @Test
    fun `drag - the last target's line is read before the done text`() {
        val trim = JourneyStep.Drag("d", "Trim", listOf(item("scissors")),
            listOf(target("man", listOf("scissors"), text = "Men shave"), target("woman", listOf("scissors"), text = "Women trim")), "Done")
        val e = single(trim, JourneyStep.Explain("x", listOf("After")))
        e.onDrop("scissors", "man")
        assertEquals(JourneyDialog(text = "Men shave"), e.dialog)
        e.onDrop("scissors", "woman")
        assertEquals(JourneyDialog(text = "Women trim", waiting = true), e.dialog)
        assertTrue(e.canGoNext)
        e.onDialogTap()
        assertEquals(JourneyDialog(text = "Done"), e.dialog)
        assertTrue("still on the drag step", e.step is JourneyStep.Drag)
        e.onNext()
        assertEquals("After", e.dialog.text)
        assertTrue(e.state.placed.isEmpty())
    }

    @Test
    fun `dress - correct items go to their slots, wrong ones bounce with a tip`() {
        val dress = JourneyStep.Dress("d", "man", "Dress him", listOf(
            JourneyDressItem("izar", "Izar", "izar", true, "waist", "Round the waist", ""),
            JourneyDressItem("rida", "Rida", "rida", true, "shoulders", "", ""),
            JourneyDressItem("shirt", "Shirt", "shirt", false, "", "", "No shirts")
        ), "Dressed")
        val e = single(dress)
        assertFalse(e.onDress("shirt"))
        assertEquals("No shirts", e.dialog.text)
        assertTrue(e.onDress("izar"))
        assertEquals("Round the waist", e.dialog.text)
        assertFalse("already on", e.onDress("izar"))
        assertEquals(setOf("waist"), dress.worn(e.state.placed))
        assertFalse(e.canGoNext)
        assertTrue(e.onDress("rida"))
        assertEquals("an item with no line of its own leaves the done text", JourneyDialog(text = "Dressed"), e.dialog)
        assertTrue(e.canGoNext)
        assertFalse(e.onDress("shirt"))
        assertEquals("Dressed", e.dialog.text)
    }

    // ---- line trace, sort, throw, restart ----

    @Test
    fun `trace line - each way counts as one and it has its own scene`() {
        val e = single(JourneyStep.TraceLine("l", "safa", "marwah", 3, "scenes/sai.webp", "Walk", "At Marwah"), JourneyStep.Explain("x", listOf("After")))
        assertEquals("scenes/sai.webp", e.scene)
        assertEquals("Walk", e.dialog.text)
        e.onLap(); e.onLap()
        assertFalse(e.canGoNext)
        e.onLap(); e.onLap()
        assertEquals("nothing is counted past repeat", 3, e.state.count)
        assertEquals("At Marwah", e.dialog.text)
        e.onNext()
        assertEquals("scenes/only.webp", e.scene)
    }

    private val sort = JourneyStep.Sort("ihram-8", "Sort them", listOf(JourneySortBin("yes", "Yes"), JourneySortBin("no", "No")), listOf(
        JourneySortCard("pray", "Pray", "yes"), JourneySortCard("kind", "Be kind", "yes"),
        JourneySortCard("perfume", "Perfume", "no"), JourneySortCard("argue", "Argue", "no")
    ), "Sorted")

    @Test
    fun `sort - the deck is mixed the same way every time and holds every card once`() {
        assertEquals(sort.cards.map { it.id }.sorted(), sort.deck.map { it.id }.sorted())
        assertEquals(sort.deck, sort.copy().deck)
        assertEquals("the order iOS must deal too", listOf("argue", "kind", "perfume", "pray"), sort.deck.map { it.id })
    }

    @Test
    fun `sort - only the top card counts, and only in its own bin`() {
        val e = single(sort)
        val deck = sort.deck
        val wrong = { c: JourneySortCard -> if (c.bin == "yes") "no" else "yes" }
        assertFalse("not the top card", e.onSort(deck[1].id, deck[1].bin))
        assertFalse("the wrong bin", e.onSort(deck[0].id, wrong(deck[0])))
        assertFalse("dropped on nothing", e.onSort(deck[0].id, null))
        assertEquals("Sort them", e.dialog.text)
        assertTrue(e.state.placed.isEmpty())
        deck.dropLast(1).forEach { assertTrue(e.onSort(it.id, it.bin)) }
        assertFalse(e.canGoNext)
        assertEquals(listOf(deck.last()), sort.left(e.state.placed))
        assertTrue(e.onSort(deck.last().id, deck.last().bin))
        assertEquals("Sorted", e.dialog.text)
        assertTrue(e.canGoNext)
        assertEquals(2, sort.inBin(e.state.placed, "yes").size)
        assertTrue(events.contains(JourneyEvent.StepCompleted("only", "ihram-8")))
    }

    private fun pillar(id: String, count: Int, after: String = "") = JourneyThrowTarget(id, id, JourneyAnchor(0.5f, 0.4f), "pillar_large", "large", count, after)

    @Test
    fun `throw - in sequence the pillars are done in order and each after-text stays until the next`() {
        val t = JourneyStep.Throw("t", "Throw", "Allahu Akbar", true, listOf(pillar("small", 2, "Dua after small"), pillar("middle", 1, "Dua after middle"), pillar("big", 2)), "All done")
        val e = single(t)
        assertFalse("not its turn yet", e.onThrow("big"))
        assertTrue(e.onThrow("small"))
        assertEquals("Throw", e.dialog.text)
        assertTrue(e.onThrow("small"))
        assertFalse("full", e.onThrow("small"))
        assertEquals(JourneyDialog(text = "Dua after small"), e.dialog)
        assertEquals("middle", t.current(e.state.placed)?.id)
        assertTrue(e.onThrow("middle"))
        assertEquals("Dua after middle", e.dialog.text)
        assertTrue(e.onThrow("big"))
        assertEquals("the line stays while the next pillar is thrown at", "Dua after middle", e.dialog.text)
        assertFalse(e.canGoNext)
        assertTrue(e.onThrow("big"))
        assertEquals(JourneyDialog(text = "All done"), e.dialog)
        assertTrue(e.canGoNext)
        assertFalse(e.onThrow("big"))
        assertEquals(5, e.state.placed.size)
    }

    @Test
    fun `throw - a last pillar's after-text is read before the done text, and without sequence any pillar counts`() {
        val t = JourneyStep.Throw("t", "Throw", "", false, listOf(pillar("a", 1), pillar("b", 1, "After b")), "All done")
        val e = single(t)
        assertTrue("any order", e.onThrow("b"))
        assertEquals("After b", e.dialog.text)
        assertTrue(e.onThrow("a"))
        assertEquals("the earlier line is not shown again at the end", JourneyDialog(text = "All done"), e.dialog)

        val last = single(JourneyStep.Throw("t", "Throw", "", true, listOf(pillar("a", 1, "After a")), "All done"))
        assertTrue(last.onThrow("a"))
        assertEquals(JourneyDialog(text = "After a", waiting = true), last.dialog)
        last.onDialogTap()
        assertEquals("All done", last.dialog.text)
    }

    @Test
    fun `restart clears the finished stops for good, keeps the stamps, and starts at the intro`() {
        val e = engine(JourneyProgress(completedStops = listOf("a"), lastStop = "a", stamps = listOf("s1")))
        assertEquals(1, e.state.stopIndex)
        e.onLap()
        events.clear()
        e.restart()
        assertEquals(0, e.state.introLine)
        assertEquals(0, e.state.stopIndex)
        assertEquals(0, e.state.stepIndex)
        assertEquals(0, e.state.count)
        assertFalse(e.state.showCompletion)
        assertFalse(e.state.isReplay)
        val cleared = JourneyProgress(completedStops = emptyList(), lastStop = "", stamps = listOf("s1"), contentVersion = e.journey.version)
        assertEquals(cleared, e.state.progress)
        assertEquals(listOf(JourneyEvent.JourneyRestarted("b"), JourneyEvent.ProgressChanged(cleared)), events)
        // Opening again from what was saved starts at the beginning too
        val reopened = engine(cleared)
        assertEquals(0, reopened.state.stopIndex)
        assertEquals(0, reopened.state.introLine)
    }

    @Test
    fun `the progress bar moves with every step and is full at the end`() {
        val e = single(JourneyStep.Explain("x", listOf("One", "Two")), JourneyStep.Explain("y", listOf("Three")))
        assertEquals(0f, e.fraction, 0f)
        e.onNext()
        assertEquals("reading on inside a step doesn't move it", 0f, e.fraction, 0f)
        e.onNext()
        assertEquals(0.5f, e.fraction, 0f)
        e.onNext()
        assertTrue(e.state.showCompletion)
        assertEquals(1f, e.fraction, 0f)
        e.restart()
        assertEquals(0f, e.fraction, 0f)
    }

    @Test
    fun `sort - a wrong bin shows the card's tip until the card is sorted`() {
        val tipped = sort.copy(cards = sort.cards.map { it.copy(tip = "Tip for ${it.id}") })
        val e = single(tipped)
        val top = tipped.deck[0]
        val other = if (top.bin == "yes") "no" else "yes"
        assertFalse(e.onSort(top.id, null))
        assertEquals("letting go in the open earns no tip", "Sort them", e.dialog.text)
        assertFalse(e.onSort(top.id, other))
        assertEquals(JourneyDialog(text = "Tip for ${top.id}"), e.dialog)
        assertTrue(e.onSort(top.id, top.bin))
        assertEquals("Sort them", e.dialog.text)
    }

    @Test
    fun `a finished journey played again picks up at the stop it had reached`() {
        val all = journey.stops.map { it.id }
        val e = engine(JourneyProgress(completedStops = all, stamps = listOf("s1")))
        assertTrue(e.state.isReplay)
        assertEquals(0, e.state.stopIndex)
        e.passIntro()
        events.clear()
        // Through the whole first stop
        while (e.state.stopIndex == 0) {
            when (val s = e.step) {
                is JourneyStep.Explore -> s.hotspots.forEach { e.onHotspot(it.id) }
                is JourneyStep.Say -> s.phrases.indices.forEach { e.onPhrase(it) }
                is JourneyStep.Stamp -> e.onStampPressed()
                else -> Unit
            }
            e.onNext()
        }
        val saved = (events.last { it is JourneyEvent.ProgressChanged } as JourneyEvent.ProgressChanged).progress
        assertEquals(journey.stops[1].id, saved.resumeStop)
        assertEquals(all, saved.completedStops)

        val reopened = engine(saved)
        assertEquals(1, reopened.state.stopIndex)
        assertNull(reopened.state.introLine)
        assertTrue(reopened.state.isReplay)

    }

    @Test
    fun `leaving and coming back carries on from the same stop and step`() {
        val e = engine()
        e.passIntro()
        assertEquals("a" to journey.stops[0].steps[0].id, e.state.progress.resumeStop to e.state.progress.resumeStep)
        e.onNext(); e.onNext()   // through the first step's lines, onto the second step
        assertEquals(1, e.state.stepIndex)
        val saved = (events.last { it is JourneyEvent.ProgressChanged } as JourneyEvent.ProgressChanged).progress
        assertEquals(journey.stops[0].steps[1].id, saved.resumeStep)
        assertTrue("nothing is finished yet", saved.completedStops.isEmpty())

        val back = engine(saved)
        assertNull("no intro when carrying on", back.state.introLine)
        assertEquals(0, back.state.stopIndex)
        assertEquals(1, back.state.stepIndex)
        assertEquals("the step itself starts afresh", 0, back.state.count)

        // A place that no longer exists falls back to the first unfinished stop
        val gone = engine(JourneyProgress(completedStops = listOf("a"), resumeStop = "removed", resumeStep = "x"))
        assertEquals(1, gone.state.stopIndex)
        // A step that no longer exists falls back to its stop's first step
        assertEquals(0, engine(JourneyProgress(resumeStop = "b", resumeStep = "removed")).state.stepIndex)
    }

    @Test
    fun `nothing is carried on from after the journey is finished or started again`() {
        val e = single(JourneyStep.Explain("x", listOf("One")), JourneyStep.Explain("y", listOf("Two")))
        e.onNext()
        assertEquals("y", e.state.progress.resumeStep)
        e.onNext()
        assertTrue(e.state.showCompletion)
        assertEquals("" to "", e.state.progress.resumeStop to e.state.progress.resumeStep)
        val again = engine()
        again.passIntro()
        again.restart()
        assertEquals("", again.state.progress.resumeStop)
    }

    @Test
    fun `debug start opens at the given stop and step without the intro`() {
        val second = journey.stops[1]
        val e = JourneyEngine(journey, JourneyProgress(), second.id, second.steps.last().id) { events += it }
        assertNull(e.state.introLine)
        assertEquals(1, e.state.stopIndex)
        assertEquals(second.steps.lastIndex, e.state.stepIndex)
        val unknown = JourneyEngine(journey, JourneyProgress(), "nowhere", null) { events += it }
        assertEquals(0, unknown.state.stopIndex)
        assertEquals(0, unknown.state.introLine)
    }

    @Test
    fun `back goes one line or one step back, across stops and into the intro, and changes nothing saved`() {
        val e = engine()
        assertFalse("nothing before the first intro line", e.canGoBack)
        e.onNext()
        assertTrue(e.canGoBack)
        e.onBack()
        assertEquals(0, e.state.introLine)
        e.passIntro()
        assertEquals(0, e.state.stepIndex)
        e.onBack()
        assertEquals("from the first step, back to the last intro line", journey.introLines.lastIndex, e.state.introLine)
        e.onNext()

        // Through the whole first stop, then back into it
        while (e.state.stopIndex == 0) {
            when (val s = e.step) {
                is JourneyStep.Explore -> s.hotspots.forEach { e.onHotspot(it.id) }
                is JourneyStep.Say -> s.phrases.indices.forEach { e.onPhrase(it) }
                is JourneyStep.Stamp -> e.onStampPressed()
                else -> Unit
            }
            e.onNext()
        }
        val saved = e.state.progress
        events.clear()
        e.onBack()
        assertEquals(0, e.state.stopIndex)
        assertEquals(journey.stops[0].steps.lastIndex, e.state.stepIndex)
        assertEquals("the step starts afresh", 0, e.state.count)
        assertEquals(saved.earned(), e.state.progress.earned())
        assertEquals("only the place is saved", journey.stops[0].steps.last().id, e.state.progress.resumeStep)
        assertTrue(events.all { it is JourneyEvent.ProgressChanged })
    }

    @Test
    fun `back inside an explain step reads the line before`() {
        val e = single(JourneyStep.Explain("x", listOf("One", "Two")), JourneyStep.Explain("y", listOf("Three")))
        e.onNext()
        assertEquals("Two", e.dialog.text)
        e.onBack()
        assertEquals("One", e.dialog.text)
        e.onNext(); e.onNext()
        assertEquals("Three", e.dialog.text)
        e.onBack()
        assertEquals("One", e.dialog.text)
        e.onBack()
        assertEquals("no intro and no step before: stays put", "One", e.dialog.text)
    }

    @Test
    fun `tap - each spot counts once and the step is done when all have been tapped`() {
        val tap = JourneyStep.Tap("t", "Tap the tents", "tent", listOf(JourneyTapSpot("one", JourneyAnchor(0.2f, 0.5f)), JourneyTapSpot("two", JourneyAnchor(0.6f, 0.5f))), "All up")
        val e = single(tap)
        e.onTapSpot("nowhere")
        e.onTapSpot("one"); e.onTapSpot("one")
        assertEquals(listOf("one"), e.state.seen)
        assertEquals("Tap the tents", e.dialog.text)
        assertFalse(e.canGoNext)
        e.onTapSpot("two")
        assertEquals("All up", e.dialog.text)
        assertTrue(e.canGoNext)
        assertEquals(1, events.count { it == JourneyEvent.StepCompleted("only", "t") })
    }

    @Test
    fun `hold - done once the cup has been held long enough`() {
        val e = single(JourneyStep.Hold("h", "Hold to fill", "fill", "zamzam_cup", JourneyAnchor(0.5f, 0.45f), "Full"))
        assertEquals("Hold to fill", e.dialog.text)
        assertFalse(e.canGoNext)
        e.onHeld(); e.onHeld()
        assertEquals("Full", e.dialog.text)
        assertTrue(e.canGoNext)
        assertEquals(1, events.count { it is JourneyEvent.StepCompleted })
    }

    @Test
    fun `narration - each dialog line carries its clip, and a phrase has its Arabic and meaning`() {
        val doc = mapOf(
            "type" to "journey", "version" to 7L, "premium" to false, "storagePath" to "activities/x/v1/",
            "intro" to mapOf("lines" to listOf("Hello"), "narration" to mapOf("lines_0" to mapOf("tts" to "Hello", "audio" to "audio/intro_lines_0.mp3"))),
            "parts" to listOf(mapOf("id" to "p", "order" to 1L, "title" to "P", "stamp" to "s")),
            "stops" to listOf(mapOf(
                "id" to "one", "order" to 1L, "part" to "p", "scene" to "scenes/one.webp", "title" to "One", "subtitle" to "",
                "steps" to listOf(
                    mapOf("id" to "o-1", "type" to "explain", "lines" to listOf("A", "B"), "narration" to mapOf(
                        "lines_0" to mapOf("tts" to "A", "audio" to "audio/o-1_lines_0.mp3"),
                        "lines_1" to mapOf("tts" to "B")   // text made, clip not generated yet
                    )),
                    mapOf("id" to "o-2", "type" to "say", "intro" to "Say", "outro" to "Said",
                        "phrases" to listOf(mapOf("arabic" to "ا", "transliteration" to "a", "meaning" to "m")),
                        "narration" to mapOf(
                            "intro_0" to mapOf("tts" to "Say", "audio" to "audio/o-2_intro_0.mp3"),
                            "arabic_0" to mapOf("tts" to "ا", "audio" to "audio/o-2_arabic_0.mp3"),
                            "meaning_0" to mapOf("tts" to "m", "audio" to "audio/o-2_meaning_0.mp3"),
                            "outro_0" to mapOf("tts" to "Said", "audio" to "audio/o-2_outro_0.mp3")
                        )),
                    mapOf("id" to "o-3", "type" to "sort", "intro" to "Sort", "doneText" to "Sorted",
                        "bins" to listOf(mapOf("id" to "yes", "label" to "Yes"), mapOf("id" to "no", "label" to "No")),
                        "cards" to listOf(mapOf("id" to "c", "label" to "C", "bin" to "yes", "tip" to "Not there")),
                        "narration" to mapOf("tip_0" to mapOf("tts" to "Not there", "audio" to "audio/o-3_tip_0.mp3")))
                )
            ))
        )
        val e = JourneyEngine(Journey.fromFirestore("x", doc)!!, JourneyProgress()) { events += it }
        assertEquals("audio/intro_lines_0.mp3", e.dialog.audio)
        e.onNext()
        assertEquals("audio/o-1_lines_0.mp3", e.dialog.audio)
        e.onNext()
        assertEquals("a line with no clip yet has none", "", e.dialog.audio)
        e.onNext()
        assertEquals("audio/o-2_intro_0.mp3", e.dialog.audio)
        assertEquals(listOf("audio/o-2_arabic_0.mp3", "audio/o-2_meaning_0.mp3"), e.phraseClips(0))
        e.onPhrase(0)
        assertEquals("audio/o-2_outro_0.mp3", e.dialog.audio)
        e.onNext()
        assertEquals("", e.dialog.audio)
        assertFalse(e.onSort("c", "no"))
        assertEquals(JourneyDialog(text = "Not there", audio = "audio/o-3_tip_0.mp3"), e.dialog)
        assertTrue(e.onSort("c", "yes"))
        assertEquals("Sorted", e.dialog.text)
    }

    @Test
    fun `a sail step is done when the boat arrives, and a finished stop gives its virtue once`() {
        val doc = mapOf(
            "type" to "journey", "version" to 1, "storagePath" to "activities/r/v1/", "theme" to "river", "finalStamp" to "river_done",
            "intro" to mapOf("lines" to emptyList<String>()),
            "parts" to listOf(mapOf("id" to "p", "order" to 1, "title" to "P")),
            "stops" to listOf(
                mapOf("id" to "one", "order" to 1, "part" to "p", "scene" to "scenes/one.webp", "title" to "One", "subtitle" to "", "age" to 4,
                    "virtue" to mapOf("id" to "patience", "label" to "Patience"),
                    "steps" to listOf(
                        mapOf("id" to "one-1", "type" to "sail", "fromAge" to 0, "toAge" to 4, "intro" to "Set sail!"),
                        mapOf("id" to "one-2", "type" to "sail", "fromAge" to 4, "toAge" to 8)
                    )),
                mapOf("id" to "two", "order" to 2, "part" to "p", "scene" to "scenes/two.webp", "title" to "Two", "subtitle" to "",
                    "virtue" to mapOf("id" to "honesty", "label" to "Honesty"),
                    "steps" to listOf(mapOf("id" to "two-1", "type" to "stamp", "stamp" to "river_done", "text" to "Done!")))
            )
        )
        val river = Journey.fromFirestore("r", doc)!!
        assertEquals("river", river.theme)
        assertEquals(listOf("Patience", "Honesty"), river.virtueStops.map { it.virtueLabel })
        assertEquals(4, river.stops[0].age)

        val e = JourneyEngine(river, JourneyProgress()) { events += it }
        assertEquals(JourneyStep.Sail("one-1", 0, 4, "Set sail!"), e.step)
        assertEquals("Set sail!", e.dialog.text)
        assertFalse(e.canGoNext)
        e.onSailed()
        assertTrue(e.canGoNext)
        e.onSailed()
        assertEquals("arriving twice counts once", 1, events.count { it == JourneyEvent.StepCompleted("one", "one-1") })
        e.onNext()
        assertTrue("a sail step with no intro still says what to do", e.dialog.text.isNotEmpty())
        e.onSailed()
        e.onNext()
        assertEquals(listOf("patience"), e.state.progress.virtues)
        assertTrue(JourneyEvent.VirtueEarned("one", "patience") in events)

        e.onStampPressed()
        e.onNext()
        assertTrue(e.state.showCompletion)
        assertEquals(listOf("patience", "honesty"), e.state.progress.virtues)
        assertEquals(listOf("river_done"), e.state.progress.stamps)

        // Starting again clears the finished stops but keeps what was collected; the virtue is
        // shown again when its stop is finished again, and is not saved twice
        e.restart()
        assertEquals(emptyList<String>(), e.state.progress.completedStops)
        assertEquals(listOf("patience", "honesty"), e.state.progress.virtues)
        events.clear()
        e.onSailed(); e.onNext(); e.onSailed(); e.onNext()
        assertTrue(JourneyEvent.VirtueEarned("one", "patience") in events)
        assertEquals(listOf("patience", "honesty"), e.state.progress.virtues)
        assertEquals(listOf("patience", "honesty"), JourneyProgress(virtues = listOf("patience")).mergedWith(JourneyProgress(virtues = listOf("patience", "honesty"))).virtues)
    }

    @Test
    fun `a walk step is done on arriving, a finished stop gives its sticker, and the last stamp is the chapter badge`() {
        val doc = mapOf(
            "type" to "journey", "version" to 1, "storagePath" to "activities/t-1/v1/", "theme" to "trail",
            "collection" to "t", "chapter" to 1, "chapterBadge" to "t_ch1",
            "intro" to mapOf("lines" to emptyList<String>()),
            "parts" to listOf(mapOf("id" to "p", "order" to 1, "title" to "P")),
            "stops" to listOf(
                mapOf("id" to "one", "order" to 1, "part" to "p", "scene" to "scenes/one.webp", "title" to "One", "subtitle" to "",
                    "sticker" to mapOf("id" to "one", "label" to "The tree", "sprite" to "sticker_tree"),
                    "steps" to listOf(mapOf("id" to "one-1", "type" to "walk", "intro" to "Off we go!"), mapOf("id" to "one-2", "type" to "walk"))),
                mapOf("id" to "two", "order" to 2, "part" to "p", "scene" to "scenes/two.webp", "title" to "Two", "subtitle" to "",
                    "sticker" to mapOf("id" to "two", "label" to "The ark", "sprite" to "sticker_ark"),
                    "steps" to listOf(mapOf("id" to "two-1", "type" to "stamp", "stamp" to "t_ch1", "text" to "Done!")))
            )
        )
        val trail = Journey.fromFirestore("t-1", doc)!!
        assertTrue(trail.isTrail)
        assertTrue(trail.hasWay)
        assertTrue(trail.hasStickers)
        assertEquals(listOf("The tree", "The ark"), trail.virtueStops.map { it.virtueLabel })
        assertEquals("sticker_tree", trail.stops[0].stickerSprite)

        val e = JourneyEngine(trail, JourneyProgress()) { events += it }
        assertEquals(JourneyStep.Walk("one-1", "Off we go!"), e.step)
        assertEquals("Off we go!", e.dialog.text)
        assertFalse(e.canGoNext)
        e.onSailed()
        assertTrue(e.canGoNext)
        e.onNext()
        assertTrue("a walk step with no intro still says what to do", e.dialog.text.isNotEmpty())
        e.onSailed()
        e.onNext()
        assertEquals(listOf("one"), e.state.progress.stickers)
        assertEquals("a sticker is not a virtue", emptyList<String>(), e.state.progress.virtues)
        assertTrue(JourneyEvent.VirtueEarned("one", "one") in events)

        e.onStampPressed()
        e.onNext()
        assertTrue(e.state.showCompletion)
        assertEquals(listOf("one", "two"), e.state.progress.stickers)
        assertEquals(listOf("t_ch1"), e.state.progress.stamps)

        e.restart()
        assertEquals(listOf("one", "two"), e.state.progress.stickers)
        assertEquals(listOf("one", "two"), JourneyProgress(stickers = listOf("one")).mergedWith(JourneyProgress(stickers = listOf("one", "two"))).stickers)
    }

    @Test
    fun `a stop's anchors place a trace line's ends, and the line can carry a marker`() {
        val doc = mapOf(
            "type" to "journey", "version" to 1, "storagePath" to "activities/t-2/v1/", "theme" to "trail", "chapterBadge" to "t_ch2",
            "intro" to mapOf("lines" to emptyList<String>()),
            "parts" to listOf(mapOf("id" to "a-family", "order" to 1, "title" to "P")),
            "stops" to listOf(
                mapOf("id" to "lut", "order" to 1, "part" to "a-family", "scene" to "scenes/lut.webp", "title" to "Lut", "subtitle" to "",
                    "anchors" to listOf(
                        mapOf("id" to "town", "label" to "The town", "sprite" to "makkan_house", "anchor" to mapOf("x" to 0.15, "y" to 0.5)),
                        mapOf("id" to "hills", "label" to "The hills", "anchor" to mapOf("x" to 0.85, "y" to 0.45))
                    ),
                    "steps" to listOf(
                        mapOf("id" to "lut-1", "type" to "trace", "path" to "line", "from" to "town", "to" to "hills", "repeat" to 1,
                            "marker" to "lantern_marker", "intro" to "Go!", "doneText" to "Safe!"),
                        mapOf("id" to "lut-2", "type" to "stamp", "stamp" to "t_ch2", "text" to "Done!")
                    ))
            )
        )
        val journey = Journey.fromFirestore("t-2", doc)!!
        val stop = journey.stops[0]
        assertEquals(JourneyAnchor(0.15f, 0.5f), stop.place("town"))
        assertEquals(JourneyAnchor(0.85f, 0.45f), stop.place("hills"))
        assertEquals("The town", stop.placeLabel("town"))
        assertEquals("makkan_house", stop.placeSprite("town"))
        assertEquals("", stop.placeSprite("hills"))
        assertEquals("lantern_marker", (stop.steps[0] as JourneyStep.TraceLine).marker)

        val e = JourneyEngine(journey, JourneyProgress()) { events += it }
        assertFalse(e.canGoNext)
        e.onLap()
        assertTrue(e.canGoNext)
    }

    @Test
    fun `a trace line can run along a backdrop, and a look-around step can carry the sea effect`() {
        val doc = mapOf(
            "type" to "journey", "version" to 1, "storagePath" to "activities/t-3/v1/", "theme" to "trail", "chapterBadge" to "t_ch3",
            "intro" to mapOf("lines" to emptyList<String>()),
            "parts" to listOf(mapOf("id" to "p", "order" to 1, "title" to "P")),
            "stops" to listOf(
                mapOf("id" to "musa", "order" to 1, "part" to "p", "scene" to "scenes/musa.webp", "title" to "Musa", "subtitle" to "",
                    "anchors" to listOf(
                        mapOf("id" to "shore", "label" to "The shore", "anchor" to mapOf("x" to 0.1, "y" to 0.55)),
                        mapOf("id" to "far-shore", "label" to "The far shore", "anchor" to mapOf("x" to 0.9, "y" to 0.55))
                    ),
                    "steps" to listOf(
                        mapOf("id" to "musa-1", "type" to "explore", "effect" to "sea_split", "intro" to "Tap!",
                            "hotspots" to listOf(mapOf("id" to "staff", "label" to "The staff", "sprite" to "staff", "anchor" to mapOf("x" to 0.5, "y" to 0.6), "text" to "It split!"))),
                        mapOf("id" to "musa-2", "type" to "trace", "path" to "line", "from" to "shore", "to" to "far-shore", "repeat" to 1,
                            "backdrop" to "split_sea", "intro" to "Walk!", "doneText" to "Safe!"),
                        mapOf("id" to "musa-3", "type" to "stamp", "stamp" to "t_ch3", "text" to "Done!")
                    ))
            )
        )
        val journey = Journey.fromFirestore("t-3", doc)!!
        val stop = journey.stops[0]
        assertEquals("sea_split", (stop.steps[0] as JourneyStep.Explore).effect)
        val line = stop.steps[1] as JourneyStep.TraceLine
        assertEquals("split_sea", line.backdrop)
        assertEquals("a line across the sea keeps the footsteps", "", line.marker)
        assertEquals(JourneyAnchor(0.9f, 0.55f), stop.place("far-shore"))

        val e = JourneyEngine(journey, JourneyProgress()) { events += it }
        assertFalse(e.canGoNext)
        e.onHotspot("staff")
        assertTrue(e.canGoNext)
        e.onNext()
        assertFalse(e.canGoNext)
        e.onLap()
        assertTrue(e.canGoNext)
    }

    @Test
    fun `an explain step can link to another activity, and a last chapter says to return to its collection`() {
        val doc = mapOf(
            "type" to "journey", "version" to 1, "storagePath" to "activities/t-4/v1/", "theme" to "trail", "chapterBadge" to "t_ch4",
            "returnToCollection" to true,
            "intro" to mapOf("lines" to emptyList<String>()),
            "parts" to listOf(mapOf("id" to "p", "order" to 1, "title" to "P")),
            "stops" to listOf(
                mapOf("id" to "last", "order" to 1, "part" to "p", "scene" to "scenes/last.webp", "title" to "Last", "subtitle" to "",
                    "steps" to listOf(
                        mapOf("id" to "last-1", "type" to "explain", "lines" to listOf("One.", "Two."),
                            "link" to mapOf("activity" to "seerah", "label" to "Open the Seerah river")),
                        mapOf("id" to "last-2", "type" to "explore", "intro" to "Tap!",
                            "hotspots" to listOf(mapOf("id" to "whale", "label" to "The whale", "sprite" to "whale", "shown" to true, "anchor" to mapOf("x" to 0.5, "y" to 0.5), "text" to "Safe!"))),
                        mapOf("id" to "last-3", "type" to "stamp", "stamp" to "t_ch4", "text" to "Done!")
                    ))
            )
        )
        val journey = Journey.fromFirestore("t-4", doc)!!
        assertTrue(journey.returnToCollection)
        val explain = journey.stops[0].steps[0] as JourneyStep.Explain
        assertEquals("seerah", explain.linkActivity)
        assertEquals("Open the Seerah river", explain.linkLabel)
        assertTrue((journey.stops[0].steps[1] as JourneyStep.Explore).hotspots[0].shown)

        val e = JourneyEngine(journey, JourneyProgress()) { events += it }
        e.onDialogTap()
        assertTrue("the link never blocks the arrow", e.canGoNext)
        events.clear()
        e.saveHere()
        e.onNext()
        assertTrue(events.any { it is JourneyEvent.ProgressChanged && it.progress.resumeStep == "last-2" })
        e.onHotspot("whale")
        e.onNext()
        e.onStampPressed()
        e.onNext()
        assertTrue(e.state.showCompletion)
        assertTrue(JourneyEvent.JourneyCompleted in events)
    }

    @Test
    fun `wash goes tap on, clean, tap off, each stage in order with its own line`() {
        val wash = JourneyStep.Wash("w-1", "cucumber", "food_cucumber", "Turn it on", "Rub it", "Turn it off", "Well done")
        val sink = Journey(
            id = "sink", version = 1, premium = false, storagePath = "activities/sink/v1/", introLines = emptyList(),
            parts = listOf(JourneyPart("one", 1, "Part one", "")),
            stops = listOf(JourneyStop("s", 1, "one", "scenes/s.webp", "S", "Sink", listOf(wash, JourneyStep.Explain("s-2", listOf("After")))))
        )
        val e = JourneyEngine(sink, JourneyProgress(), onEvent = { events += it })
        assertEquals("Turn it on", e.dialog.text)
        e.onWashStage(2)
        assertEquals("a stage can't be skipped", 0, e.state.count)
        e.onWashStage(1)
        assertEquals("Rub it", e.dialog.text)
        e.onWashStage(1)
        assertEquals("a stage counts once", 1, e.state.count)
        e.onWashStage(2)
        assertEquals("Turn it off", e.dialog.text)
        assertFalse(e.isStepDone)
        e.onWashStage(3)
        assertTrue(e.isStepDone)
        assertEquals("Well done", e.dialog.text)
        assertTrue(JourneyEvent.StepCompleted("s", "w-1") in events)
    }
}
