package com.alifba.alifba.presenation.activities.journey

// A journey as stored in Firestore at activities/{activityId} (see scripts/content-seed and
// content/activities/hajj/hajj.json). A journey is a list of stops; a stop is a list of steps.
// iOS mirrors every type and name in this package under Features/Activities/Journey.

data class JourneyPart(
    val id: String,
    val order: Int,
    val title: String,
    /** Stamp awarded by a "stamp" step in this part */
    val stamp: String
)

/** A position in the scene image, as a fraction of its width and height (0,0 is the top-left corner). */
data class JourneyAnchor(val x: Float, val y: Float)

data class JourneyHotspot(val id: String, val label: String, val anchor: JourneyAnchor, val text: String)

data class JourneyPhrase(val arabic: String, val transliteration: String, val meaning: String)

/** drag: something the child carries. [count] copies are in the scene. */
data class JourneyDragItem(
    val id: String,
    val label: String,
    val sprite: String,
    val count: Int,
    /** No target takes it; trying shows [tip] */
    val reject: Boolean,
    val tip: String
)

/** drag: somewhere items are carried to. It is drawn as [figure], or [sprite], or just a marked spot. */
data class JourneyDragTarget(
    val id: String,
    val anchor: JourneyAnchor,
    val accepts: List<String>,
    val label: String,
    val figure: String,
    val sprite: String,
    /** How many items fill it. Null: one of each item it accepts. */
    val needed: Int?,
    /** Shown when the target has everything it needs; may be empty */
    val text: String
)

/** One item delivered to a drag target, or one item put on a dress slot. */
data class JourneyPlaced(val item: String, val target: String)

/** dress: something that can be tried on the figure. Correct items have a [slot]. */
data class JourneyDressItem(
    val id: String,
    val label: String,
    val sprite: String,
    val correct: Boolean,
    /** Where it goes on the figure: head, shoulders, body, waist or feet. Empty for wrong items. */
    val slot: String,
    /** Shown when it is put on; may be empty */
    val text: String,
    /** Shown when a wrong item is tried */
    val tip: String
)

/** sort: a pile the cards are sorted into. */
data class JourneySortBin(val id: String, val label: String)

/** sort: a card, and the id of the bin it belongs in. [tip] shows when it is dropped in the wrong one. */
data class JourneySortCard(val id: String, val label: String, val bin: String, val tip: String = "")

/** throw: a pillar that takes [count] pebbles. [size] is small, medium or large. */
data class JourneyThrowTarget(
    val id: String,
    val label: String,
    val anchor: JourneyAnchor,
    /** Name of the pillar's art; empty in older content */
    val sprite: String,
    val size: String,
    val count: Int,
    /** Shown when this target is finished; may be empty */
    val afterText: String
)

/** One thing the child does or reads inside a stop. One subtype per value of a step's `type`. */
sealed interface JourneyStep {
    val id: String

    /** Lines the guide says, one at a time. */
    data class Explain(override val id: String, val lines: List<String>) : JourneyStep

    /** Glowing spots in the scene; tapping one shows its text. Done when all have been opened. */
    data class Explore(override val id: String, val intro: String, val hotspots: List<JourneyHotspot>) : JourneyStep

    /** Phrases the child taps to say, in order. */
    data class Say(override val id: String, val intro: String, val phrases: List<JourneyPhrase>, val outro: String) : JourneyStep

    /** Awards one of the parts' stamps when the child presses it. */
    data class Stamp(override val id: String, val stamp: String, val text: String) : JourneyStep

    /** Walking round a place [repeat] times (tawaf). [around] and [start] name places in the scene. */
    data class TraceLoop(
        override val id: String,
        val around: String,
        val start: String,
        val repeat: Int,
        /** Scene to show for this step when it isn't the stop's own; empty otherwise */
        val scene: String,
        val intro: String,
        /** Shown while the child is partway through; empty when there is none */
        val lapText: String,
        val doneText: String
    ) : JourneyStep

    /**
     * Carrying items to targets. A target with `needed` is full after that many items; otherwise it
     * wants one of each item it accepts. A delivered copy is used up, but an item that is still
     * wanted somewhere always has a copy to drag (the water jug goes to both pilgrims).
     */
    data class Drag(
        override val id: String,
        val intro: String,
        val items: List<JourneyDragItem>,
        val targets: List<JourneyDragTarget>,
        val doneText: String
    ) : JourneyStep {
        /** How many items [target] has, and how many it wants. */
        fun progress(placed: List<JourneyPlaced>, target: JourneyDragTarget): Pair<Int, Int> {
            val got = placed.count { it.target == target.id }
            return got to (target.needed ?: target.accepts.size)
        }

        fun isFull(placed: List<JourneyPlaced>, target: JourneyDragTarget): Boolean =
            progress(placed, target).let { (got, wanted) -> got >= wanted }

        /** True if dropping [itemId] on [targetId] counts. */
        fun accepts(placed: List<JourneyPlaced>, itemId: String, targetId: String): Boolean {
            val target = targets.firstOrNull { it.id == targetId } ?: return false
            if (itemId !in target.accepts || isFull(placed, target)) return false
            // Without `needed`, each accepted item is wanted once
            return target.needed != null || placed.none { it.target == targetId && it.item == itemId }
        }

        /** True while some target would still take [itemId]. */
        fun isWanted(placed: List<JourneyPlaced>, itemId: String): Boolean =
            targets.any { accepts(placed, itemId, it.id) }

        /** Copies of [item] to show: those not yet delivered, and always one while it is still wanted. */
        fun copiesLeft(placed: List<JourneyPlaced>, item: JourneyDragItem): Int =
            maxOf(item.count - placed.count { it.item == item.id }, if (isWanted(placed, item.id)) 1 else 0)

        fun isDone(placed: List<JourneyPlaced>): Boolean = targets.all { isFull(placed, it) }
    }

    /** Putting the right things on [figure]. Done when every correct item is on. */
    data class Dress(
        override val id: String,
        val figure: String,
        val intro: String,
        val items: List<JourneyDressItem>,
        val doneText: String
    ) : JourneyStep {
        /** Slots that have their item on. */
        fun worn(placed: List<JourneyPlaced>): Set<String> = placed.map { it.target }.toSet()

        fun isDone(placed: List<JourneyPlaced>): Boolean =
            items.filter { it.correct }.all { item -> placed.any { it.item == item.id } }
    }

    /**
     * Walking between two places [repeat] times (sa'i). Each way counts as one, so an odd count
     * ends at [to]. [from] and [to] name places in the scene.
     */
    data class TraceLine(
        override val id: String,
        val from: String,
        val to: String,
        val repeat: Int,
        /** Scene to show for this step when it isn't the stop's own; empty otherwise */
        val scene: String,
        val intro: String,
        val doneText: String
    ) : JourneyStep

    /** Putting each card in the bin it belongs to, one card at a time. Done when none are left. */
    data class Sort(
        override val id: String,
        val intro: String,
        val bins: List<JourneySortBin>,
        val cards: List<JourneySortCard>,
        val doneText: String
    ) : JourneyStep {
        /**
         * The cards in the order they are dealt: mixed up, so the bins don't come in runs, but the
         * same way every time and on both platforms (a small fixed-seed shuffle keyed by the step id).
         */
        val deck: List<JourneySortCard> = run {
            var seed = id.sumOf { it.code }.toLong()
            cards.map { card ->
                seed = (seed * 1103515245L + 12345L) and 0x7fffffffL
                seed to card
            }.sortedBy { it.first }.map { it.second }
        }

        /** Cards not sorted yet, next one first. */
        fun left(placed: List<JourneyPlaced>): List<JourneySortCard> = deck.filter { card -> placed.none { it.item == card.id } }

        /** Cards already in [binId], in the order they were sorted. */
        fun inBin(placed: List<JourneyPlaced>, binId: String): List<JourneySortCard> =
            placed.filter { it.target == binId }.mapNotNull { p -> cards.firstOrNull { it.id == p.item } }

        fun isDone(placed: List<JourneyPlaced>): Boolean = left(placed).isEmpty()
    }

    /**
     * Throwing pebbles at pillars. Each target takes its `count`. With [sequence] the targets are
     * done in the order listed; without it any unfinished target counts.
     */
    data class Throw(
        override val id: String,
        val intro: String,
        /** Words that float up with each throw */
        val callout: String,
        val sequence: Boolean,
        val targets: List<JourneyThrowTarget>,
        val doneText: String
    ) : JourneyStep {
        fun hits(placed: List<JourneyPlaced>, target: JourneyThrowTarget): Int = placed.count { it.target == target.id }

        fun isFull(placed: List<JourneyPlaced>, target: JourneyThrowTarget): Boolean = hits(placed, target) >= target.count

        /** The target being thrown at: the first one that isn't finished. Null when all are. */
        fun current(placed: List<JourneyPlaced>): JourneyThrowTarget? = targets.firstOrNull { !isFull(placed, it) }

        /** True if a pebble that lands on [targetId] counts. */
        fun accepts(placed: List<JourneyPlaced>, targetId: String): Boolean {
            val target = targets.firstOrNull { it.id == targetId } ?: return false
            return if (sequence) current(placed)?.id == targetId else !isFull(placed, target)
        }

        fun isDone(placed: List<JourneyPlaced>): Boolean = current(placed) == null
    }

    /**
     * A step type this build doesn't know (content newer than the app).
     * It shows the step's intro and can be passed with the arrow, so the stops after it can be reached.
     */
    data class NotBuilt(override val id: String, val type: String, val intro: String) : JourneyStep
}

data class JourneyStop(
    val id: String,
    val order: Int,
    /** Id of the [JourneyPart] this stop belongs to */
    val part: String,
    /** Scene image, relative to [Journey.storagePath] */
    val scene: String,
    val title: String,
    val subtitle: String,
    val steps: List<JourneyStep>
) {
    private fun hotspot(name: String): JourneyHotspot? =
        steps.asSequence().filterIsInstance<JourneyStep.Explore>()
            .flatMap { it.hotspots.asSequence() }
            .firstOrNull { it.id == name }

    /**
     * Where a named place is in this stop's scene: a hotspot of one of its explore steps with that
     * id, or else the usual position from [JourneyPlaces].
     */
    fun place(name: String): JourneyAnchor = hotspot(name)?.anchor ?: JourneyPlaces.anchor(name)

    /** What a named place is called on screen: its hotspot's label, or else the name itself, tidied ("black-stone" is "Black stone"). */
    fun placeLabel(name: String): String =
        hotspot(name)?.label?.takeIf { it.isNotEmpty() } ?: name.replace('-', ' ').replaceFirstChar { it.uppercase() }
}

/**
 * Where the places that trace steps name ("around": "kaaba", "start": "black-stone") sit in a
 * scene, when the stop has no hotspot giving the position. Scene art has to put them here.
 */
object JourneyPlaces {
    private val known = mapOf(
        "kaaba" to JourneyAnchor(0.5f, 0.45f),
        "black-stone" to JourneyAnchor(0.44f, 0.5f),
        "safa" to JourneyAnchor(0.12f, 0.5f),
        "marwah" to JourneyAnchor(0.88f, 0.5f)
    )

    fun anchor(name: String): JourneyAnchor = known[name] ?: JourneyAnchor(0.5f, 0.45f)
}

data class Journey(
    val id: String,
    val version: Int,
    val premium: Boolean,
    /** Folder in the Storage bucket holding this journey's scenes and audio */
    val storagePath: String,
    val introLines: List<String>,
    val parts: List<JourneyPart>,
    val stops: List<JourneyStop>
) {
    fun part(id: String): JourneyPart? = parts.firstOrNull { it.id == id }

    companion object {
        /** Builds a journey from the Firestore document's data, or null if it isn't a usable journey. */
        fun fromFirestore(id: String, data: Map<String, Any?>): Journey? {
            if (data["type"] != "journey") return null
            val parts = (data["parts"] as? List<*>).orEmpty().mapNotNull { raw ->
                val m = raw as? Map<*, *> ?: return@mapNotNull null
                JourneyPart(
                    id = m["id"] as? String ?: return@mapNotNull null,
                    order = (m["order"] as? Number)?.toInt() ?: 0,
                    title = m["title"] as? String ?: "",
                    stamp = m["stamp"] as? String ?: ""
                )
            }.sortedBy { it.order }

            val stops = (data["stops"] as? List<*>).orEmpty().mapNotNull { raw ->
                val m = raw as? Map<*, *> ?: return@mapNotNull null
                val steps = (m["steps"] as? List<*>).orEmpty().mapNotNull(::step)
                // A stop from the old, pre-steps format has no steps and can't be played
                if (steps.isEmpty()) return@mapNotNull null
                JourneyStop(
                    id = m["id"] as? String ?: return@mapNotNull null,
                    order = (m["order"] as? Number)?.toInt() ?: 0,
                    part = m["part"] as? String ?: "",
                    scene = m["scene"] as? String ?: "",
                    title = m["title"] as? String ?: "",
                    subtitle = m["subtitle"] as? String ?: "",
                    steps = steps
                )
            }.sortedBy { it.order }

            if (stops.isEmpty()) return null
            val intro = data["intro"] as? Map<*, *>
            return Journey(
                id = id,
                version = (data["version"] as? Number)?.toInt() ?: 1,
                premium = data["premium"] == true,
                storagePath = data["storagePath"] as? String ?: "",
                introLines = strings(intro?.get("lines")),
                parts = parts,
                stops = stops
            )
        }

        private fun step(raw: Any?): JourneyStep? {
            val m = raw as? Map<*, *> ?: return null
            val id = m["id"] as? String ?: return null
            val type = m["type"] as? String ?: return null
            fun text(key: String) = m[key] as? String ?: ""
            return when (type) {
                "explain" -> JourneyStep.Explain(id, strings(m["lines"])).takeIf { it.lines.isNotEmpty() }

                "explore" -> JourneyStep.Explore(
                    id = id,
                    intro = text("intro"),
                    hotspots = (m["hotspots"] as? List<*>).orEmpty().mapNotNull { h ->
                        val hm = h as? Map<*, *> ?: return@mapNotNull null
                        JourneyHotspot(
                            id = hm["id"] as? String ?: return@mapNotNull null,
                            label = hm["label"] as? String ?: "",
                            anchor = anchor(hm["anchor"]) ?: return@mapNotNull null,
                            text = hm["text"] as? String ?: ""
                        )
                    }
                ).takeIf { it.hotspots.isNotEmpty() }

                "say" -> JourneyStep.Say(
                    id = id,
                    intro = text("intro"),
                    phrases = (m["phrases"] as? List<*>).orEmpty().mapNotNull { p ->
                        val pm = p as? Map<*, *> ?: return@mapNotNull null
                        JourneyPhrase(
                            arabic = pm["arabic"] as? String ?: return@mapNotNull null,
                            transliteration = pm["transliteration"] as? String ?: "",
                            meaning = pm["meaning"] as? String ?: ""
                        )
                    },
                    outro = text("outro")
                ).takeIf { it.phrases.isNotEmpty() }

                "stamp" -> JourneyStep.Stamp(id, stamp = text("stamp"), text = text("text")).takeIf { it.stamp.isNotEmpty() }

                "trace" -> if (m["path"] == "loop") {
                    JourneyStep.TraceLoop(
                        id = id,
                        around = text("around"),
                        start = text("start"),
                        repeat = ((m["repeat"] as? Number)?.toInt() ?: 1).coerceAtLeast(1),
                        scene = text("scene"),
                        intro = text("intro"),
                        lapText = text("lapText"),
                        doneText = text("doneText")
                    )
                } else {
                    JourneyStep.TraceLine(
                        id = id,
                        from = text("from"),
                        to = text("to"),
                        repeat = ((m["repeat"] as? Number)?.toInt() ?: 1).coerceAtLeast(1),
                        scene = text("scene"),
                        intro = text("intro"),
                        doneText = text("doneText")
                    ).takeIf { m["path"] == "line" && it.from.isNotEmpty() && it.to.isNotEmpty() }
                        ?: JourneyStep.NotBuilt(id, "trace ${text("path")}", text("intro"))
                }

                "drag" -> JourneyStep.Drag(
                    id = id,
                    intro = text("intro"),
                    items = (m["items"] as? List<*>).orEmpty().mapNotNull { i ->
                        val im = i as? Map<*, *> ?: return@mapNotNull null
                        JourneyDragItem(
                            id = im["id"] as? String ?: return@mapNotNull null,
                            label = im["label"] as? String ?: "",
                            sprite = im["sprite"] as? String ?: "",
                            count = ((im["count"] as? Number)?.toInt() ?: 1).coerceAtLeast(1),
                            reject = im["reject"] == true,
                            tip = im["tip"] as? String ?: ""
                        )
                    },
                    targets = (m["targets"] as? List<*>).orEmpty().mapNotNull { x ->
                        val tm = x as? Map<*, *> ?: return@mapNotNull null
                        JourneyDragTarget(
                            id = tm["id"] as? String ?: return@mapNotNull null,
                            anchor = anchor(tm["anchor"]) ?: return@mapNotNull null,
                            accepts = strings(tm["accepts"]),
                            label = tm["label"] as? String ?: "",
                            figure = tm["figure"] as? String ?: "",
                            sprite = tm["sprite"] as? String ?: "",
                            needed = (tm["needed"] as? Number)?.toInt()?.coerceAtLeast(1),
                            text = tm["text"] as? String ?: ""
                        )
                    },
                    doneText = text("doneText")
                ).takeIf { it.items.isNotEmpty() && it.targets.isNotEmpty() }

                "dress" -> JourneyStep.Dress(
                    id = id,
                    figure = text("figure"),
                    intro = text("intro"),
                    items = (m["items"] as? List<*>).orEmpty().mapNotNull { i ->
                        val im = i as? Map<*, *> ?: return@mapNotNull null
                        JourneyDressItem(
                            id = im["id"] as? String ?: return@mapNotNull null,
                            label = im["label"] as? String ?: "",
                            sprite = im["sprite"] as? String ?: "",
                            correct = im["correct"] == true,
                            slot = im["slot"] as? String ?: "",
                            text = im["text"] as? String ?: "",
                            tip = im["tip"] as? String ?: ""
                        )
                    },
                    doneText = text("doneText")
                ).takeIf { step -> step.items.any { it.correct && it.slot.isNotEmpty() } }

                "sort" -> JourneyStep.Sort(
                    id = id,
                    intro = text("intro"),
                    bins = (m["bins"] as? List<*>).orEmpty().mapNotNull { b ->
                        val bm = b as? Map<*, *> ?: return@mapNotNull null
                        JourneySortBin(id = bm["id"] as? String ?: return@mapNotNull null, label = bm["label"] as? String ?: "")
                    },
                    cards = (m["cards"] as? List<*>).orEmpty().mapNotNull { c ->
                        val cm = c as? Map<*, *> ?: return@mapNotNull null
                        JourneySortCard(
                            id = cm["id"] as? String ?: return@mapNotNull null,
                            label = cm["label"] as? String ?: "",
                            bin = cm["bin"] as? String ?: return@mapNotNull null,
                            tip = cm["tip"] as? String ?: ""
                        )
                    },
                    doneText = text("doneText")
                ).takeIf { step -> step.bins.size >= 2 && step.cards.isNotEmpty() && step.cards.all { c -> step.bins.any { it.id == c.bin } } }

                "throw" -> JourneyStep.Throw(
                    id = id,
                    intro = text("intro"),
                    callout = text("callout"),
                    sequence = m["sequence"] == true,
                    targets = (m["targets"] as? List<*>).orEmpty().mapNotNull { x ->
                        val tm = x as? Map<*, *> ?: return@mapNotNull null
                        JourneyThrowTarget(
                            id = tm["id"] as? String ?: return@mapNotNull null,
                            label = tm["label"] as? String ?: "",
                            anchor = anchor(tm["anchor"]) ?: return@mapNotNull null,
                            sprite = tm["sprite"] as? String ?: "",
                            size = tm["size"] as? String ?: "large",
                            count = ((tm["count"] as? Number)?.toInt() ?: 1).coerceAtLeast(1),
                            afterText = tm["afterText"] as? String ?: ""
                        )
                    },
                    doneText = text("doneText")
                ).takeIf { it.targets.isNotEmpty() }

                // Every other type is named on screen rather than played as something else
                else -> JourneyStep.NotBuilt(id, type, text("intro"))
            }
        }

        private fun anchor(value: Any?): JourneyAnchor? {
            val m = value as? Map<*, *> ?: return null
            val x = (m["x"] as? Number)?.toFloat() ?: return null
            val y = (m["y"] as? Number)?.toFloat() ?: return null
            return JourneyAnchor(x.coerceIn(0f, 1f), y.coerceIn(0f, 1f))
        }

        private fun strings(value: Any?): List<String> =
            (value as? List<*>).orEmpty().filterIsInstance<String>().filter { it.isNotBlank() }
    }
}

/**
 * A child's progress through one journey. Saved on the device first, then synced to
 * users/{uid}/activity_progress/{activityId}.
 */
data class JourneyProgress(
    /** Stop ids, in the order they were finished */
    val completedStops: List<String> = emptyList(),
    /** Id of the stop most recently finished */
    val lastStop: String = "",
    /** Stamp ids earned */
    val stamps: List<String> = emptyList(),
    /** Journey.version the progress was made against */
    val contentVersion: Int = 1,
    /**
     * Playing a finished journey again: the stop reached this time round, so it can be picked up
     * there. Empty when the journey isn't being replayed.
     */
    val replayStop: String = ""
) {
    /** Combines two copies of the same journey's progress (this device's and the server's). */
    fun mergedWith(other: JourneyProgress): JourneyProgress = JourneyProgress(
        completedStops = (completedStops + other.completedStops).distinct(),
        lastStop = lastStop.ifEmpty { other.lastStop },
        stamps = (stamps + other.stamps).distinct(),
        contentVersion = maxOf(contentVersion, other.contentVersion),
        replayStop = replayStop.ifEmpty { other.replayStop }
    )
}
