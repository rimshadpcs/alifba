package com.alifba.alifba.presenation.activities.journey

import com.alifba.alifba.presenation.activities.PictureVersions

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

/** A spot to find in the scene. Its lantern turns into [sprite] when tapped; empty in older content. */
data class JourneyHotspot(
    val id: String, val label: String, val anchor: JourneyAnchor, val text: String, val sprite: String = "",
    /** The thing itself stands at the spot from the start, in place of a lantern */
    val shown: Boolean = false
)

/**
 * The newest content format this build understands. A journey marked with a higher "format" needs code this build
 * hasn't got, and the player asks for the app to be updated in place of trying it. Keep it the same as CONTENT_FORMAT
 * (scripts/content-seed/activities.schema.mjs) and journeyFormat on iOS.
 */
const val JOURNEY_FORMAT = 4

/** A place on a journey's route, and where and when a stop is on it */
data class JourneyRoutePlace(val id: String, val label: String)
data class JourneyRouteStop(val place: String, val day: String)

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
    val text: String,
    /** In the kitchen: what earlier steps put in it (oldest first, see kitchenContent), and what it is ("pot", "bowl", "dish", "cup"; empty when it holds nothing) */
    val holds: List<String> = emptyList(),
    val pourTo: String = ""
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

/** tap: one thing in the scene that changes when tapped. */
data class JourneyTapSpot(val id: String, val anchor: JourneyAnchor)

/** One thing the child does or reads inside a stop. One subtype per value of a step's `type`. */
sealed interface JourneyStep {
    val id: String

    /** Lines the guide says, one at a time. */
    data class Explain(
        override val id: String, val lines: List<String>,
        /** A button under the dialog that opens another activity: its id and the button's words. Empty for none. */
        val linkActivity: String = "", val linkLabel: String = ""
    ) : JourneyStep

    /** Glowing spots in the scene; tapping one shows its text. Done when all have been opened. */
    data class Explore(
        override val id: String,
        val intro: String,
        val hotspots: List<JourneyHotspot>,
        /** "top": seen from above (the floor round the Kaaba) instead of the stop's scene; empty otherwise */
        val view: String = "",
        /** "sea_split": the sea lies across the scene and splits apart when the spot is tapped; empty otherwise */
        val effect: String = ""
    ) : JourneyStep

    /** Phrases the child taps to say, in order. */
    data class Say(
        override val id: String, val intro: String, val phrases: List<JourneyPhrase>, val outro: String,
        /** Phrases that can be opened to read with a link under the card ("See the full dua"), but needn't be said; empty for none */
        val more: List<JourneyPhrase> = emptyList(),
        val moreLabel: String = ""
    ) : JourneyStep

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
        val doneText: String,
        /** "any": a lap counts whichever way round it goes (stirring); empty or another value: anticlockwise only */
        val direction: String = "",
        /** The sprite the finger moves round in place of the footsteps (the wooden spoon round the pot); empty for footsteps */
        val marker: String = "",
        /** In the kitchen: what is in the pot being stirred (see kitchenContent) */
        val contents: List<String> = emptyList()
    ) : JourneyStep {
        /** Stirring a pot (the Sunnah kitchen), not walking round the Kaaba */
        val isStir: Boolean get() = marker.isNotEmpty()
    }

    /**
     * chop: [item] (drawn as [sprite]) lies on a chopping board. Each swipe across it is one cut, and
     * it is done once it is in [cuts] pieces, so it takes cuts - 1 swipes. The Sunnah kitchen.
     */
    data class Chop(override val id: String, val item: String, val sprite: String, val cuts: Int, val intro: String, val doneText: String) : JourneyStep {
        val swipes: Int get() = (cuts - 1).coerceAtLeast(1)
    }

    /**
     * pour: drag the [from] container (drawn as [fromSprite]) over [to] (cup, bowl, pot, dish or
     * bread) and tilt it until that is full. Honey pours slowly. The Sunnah kitchen.
     */
    /** [before]: what is already in the target from earlier steps of the same recipe, oldest first (see kitchenContent); it stays there with this one */
    /** [fromContents]: pouring from the pot ("from": "pot"), what was cooked in it, which pours into the target with it */
    data class Pour(override val id: String, val from: String, val fromSprite: String, val to: String, val intro: String, val doneText: String, val before: List<String> = emptyList(), val fromContents: List<String> = emptyList()) : JourneyStep {
        val slow: Boolean get() = from == "honey"
    }

    /**
     * wash: [item] (drawn as [sprite]) is washed at the sink. The tap is turned on, the item rubbed under the running
     * water until it is clean, and the tap turned off again so no water is wasted. Its count is how far it has got: 1
     * the water is running, 2 the item is clean, 3 the tap is off (done). Each has its own line: [intro] (turn the tap
     * on), [scrubText] (wash it), [offText] (turn it off), then [doneText]. The Sunnah kitchen. Content format 4.
     */
    data class Wash(override val id: String, val item: String, val sprite: String, val intro: String, val scrubText: String, val offText: String, val doneText: String) : JourneyStep

    /** cook: the [vessel] ("pot" or "oven") bubbles or glows for [seconds], with a ring filling. It can't be skipped. */
    /** [contents]: what is in the pot (see kitchenContent); empty in the oven */
    data class Cook(override val id: String, val seconds: Int, val vessel: String, val intro: String, val doneText: String, val contents: List<String> = emptyList()) : JourneyStep

    /**
     * serve: the finished [dish] comes out; tapping it takes a bite (with Bismillah). Added by the
     * Sunnah kitchen after a recipe's last step; never in content.
     */
    data class Serve(override val id: String, val dish: String, val intro: String, val doneText: String) : JourneyStep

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
        val doneText: String,
        /** A sprite drawn behind the targets, stretched from the first target to the last (a cloak held by its corners); empty for none */
        val backdrop: String = "",
        /** "rows": the targets stand in one row with the pieces in a row beneath them, instead of targets at their anchors and a tray at the left; empty otherwise */
        val layout: String = "",
        /** Scene to show for this step when it isn't the stop's own (the neighbours' street); empty otherwise */
        val scene: String = ""
    ) : JourneyStep {
        val inRows: Boolean get() = layout == "rows"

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
        val doneText: String,
        /** The sprite that travels along the line in place of the footsteps (a lantern); empty for footsteps. A line with a marker is a plain path: no hills' green lights, and its ends are drawn as their places' own sprites. */
        val marker: String = "",
        /** What the line runs along, drawn under it: "river" or "split_sea"; empty for none. A line with one is a plain path too. */
        val backdrop: String = ""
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
     * Things in the scene that change when tapped: tents go up, stars light. [sprite] says which
     * ("tent" or "star"). Done when every spot has been tapped.
     */
    data class Tap(
        override val id: String,
        val intro: String,
        val sprite: String,
        val spots: List<JourneyTapSpot>,
        val doneText: String
    ) : JourneyStep

    /** Pressing and holding one thing until it is done: [action] "fill" fills the cup, "drink" empties it. */
    data class Hold(
        override val id: String,
        val intro: String,
        val action: String,
        val sprite: String,
        val anchor: JourneyAnchor,
        val doneText: String
    ) : JourneyStep {
        val isDrink: Boolean get() = action == "drink"
    }

    /**
     * Sailing the boat along the river to the next dock (the Seerah journey). The age shown on the
     * boat counts from [fromAge] to [toAge] on the way. [intro] may be empty.
     */
    data class Sail(
        override val id: String, val fromAge: Int, val toAge: Int, val intro: String,
        /** The stretch is travelled another way, as on a walk step ("caravan": by camel over sand); empty for the boat */
        val mode: String = ""
    ) : JourneyStep

    /** Walking along the trail to the next stop (the Prophets' trail): the sail step on land, with no age. */
    data class Walk(
        override val id: String, val intro: String,
        /** How the child travels in place of walking: "ark", "basket", "whale" (by water), "wind", "star" (through the sky); empty for walking */
        val mode: String = ""
    ) : JourneyStep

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
    val steps: List<JourneyStep>,
    /**
     * Recorded narration: for each step id, the clip of each of its lines, keyed "{field}_{index}"
     * ("lines_0", "intro_0", "tip_2") and given relative to [Journey.storagePath]. Lines without a
     * clip yet are simply absent.
     */
    val narration: Map<String, Map<String, String>> = emptyMap(),
    /** How old the Prophet ﷺ is at this stop (the Seerah journey); -1 for a stop with no age */
    val age: Int = -1,
    /** The quality the child collects by finishing the stop: its id and its name. Empty for none. */
    val virtueId: String = "",
    val virtueLabel: String = "",
    /** The picture of the sticker the stop gives (the Prophets' trail). A sticker's id and name are kept in [virtueId] and [virtueLabel]. Empty for none. */
    val stickerSprite: String = "",
    /** The land the river runs through here (the Seerah journey): "valley", "desert", "mountain", "green", "oasis", "plain", "night". Empty for a meadow. */
    val land: String = "",
    /** Named places in this stop's scene that no explore step gives ("anchors" in the content): where a trace line starts and ends */
    val places: List<JourneyHotspot> = emptyList(),
    /** The time of day over the stop, for a journey with no river or trail: "dawn", "day", "sunset" or "night"; empty for day */
    val sky: String = ""
) {
    private fun hotspot(name: String): JourneyHotspot? =
        places.firstOrNull { it.id == name } ?: steps.asSequence().filterIsInstance<JourneyStep.Explore>()
            .flatMap { it.hotspots.asSequence() }
            .firstOrNull { it.id == name }

    /**
     * Where a named place is in this stop's scene: a hotspot of one of its explore steps with that
     * id, or else the usual position from [JourneyPlaces].
     */
    fun place(name: String): JourneyAnchor = hotspot(name)?.anchor ?: JourneyPlaces.anchor(name)

    /** What a named place is called on screen: its hotspot's label, or else the name itself, tidied ("black-stone" is "Black stone"). */
    /** The sprite drawn at a named place, when the stop gives it one; empty otherwise. */
    fun placeSprite(name: String): String = places.firstOrNull { it.id == name }?.sprite.orEmpty()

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
    val stops: List<JourneyStop>,
    /** Clips of the intro lines, keyed "lines_0", "lines_1", ... */
    val introNarration: Map<String, String> = emptyMap(),
    /** "night" for a journey that happens at night, so the drawn stand-in scenes match; empty otherwise */
    val sceneVariant: String = "",
    /** "river" for a journey drawn along a river, with a boat that sails between stops; empty otherwise */
    val theme: String = "",
    /** A collection's last chapter: finishing it goes straight back to the chapter screen, with no completion card */
    val returnToCollection: Boolean = false,
    /** "diorama": a trail journey seen from the side, in layers; empty otherwise */
    val view: String = "",
    /** The places the journey moves between, in the order they lie on the ground. Empty for a journey with no route. */
    val routePlaces: List<JourneyRoutePlace> = emptyList(),
    /** Where and when each stop is, by stop id */
    val routeStops: Map<String, JourneyRouteStop> = emptyMap()
) {
    val hasRoute: Boolean get() = routePlaces.size >= 2
    /** Where [stopId] is along the route (an index into [routePlaces]), or -1 */
    fun placeOf(stopId: String): Int = routePlaces.indexOfFirst { it.id == routeStops[stopId]?.place }
    /** The stop's day ("9th Dhul Hijjah"), or empty */
    fun dayOf(stopId: String): String = routeStops[stopId]?.day.orEmpty()
    /** The stops that give a virtue, in order. Empty for a journey without virtues. */
    val virtueStops: List<JourneyStop> get() = stops.filter { it.virtueId.isNotEmpty() }

    /** True when what the stops give are stickers (the Prophets' trail) and not virtues. */
    val hasStickers: Boolean get() = stops.any { it.stickerSprite.isNotEmpty() }

    /** A river or a trail runs through every scene, and the child travels along it between stops. */
    val isTrail: Boolean get() = theme == "trail"
    /** Seen from the side, in layers, with a sky: drawn by the app, with no scene images */
    val isDiorama: Boolean get() = view == "diorama"
    val hasWay: Boolean get() = theme == "river" || isTrail

    /** The land the boat is leaving when [step] of [stop] is a sail: the stop before's when the sail opens the stop, else the stop's own. */
    fun landBefore(stop: JourneyStop, step: JourneyStep): String {
        val previous = stops.getOrNull(stops.indexOfFirst { it.id == stop.id } - 1)
        return if (previous != null && stop.steps.firstOrNull() === step) previous.land else stop.land
    }

    fun part(id: String): JourneyPart? = parts.firstOrNull { it.id == id }

    companion object {
        /** Builds a journey from the Firestore document's data, or null if it isn't a usable journey. */
        fun fromFirestore(id: String, data: Map<String, Any?>): Journey? {
            PictureVersions.note(data)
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
                    age = (m["age"] as? Number)?.toInt() ?: -1,
                    virtueId = ((m["virtue"] ?: m["sticker"]) as? Map<*, *>)?.get("id") as? String ?: "",
                    virtueLabel = ((m["virtue"] ?: m["sticker"]) as? Map<*, *>)?.get("label") as? String ?: "",
                    stickerSprite = (m["sticker"] as? Map<*, *>)?.get("sprite") as? String ?: "",
                    land = m["land"] as? String ?: "",
                    sky = m["sky"] as? String ?: "",
                    places = (m["anchors"] as? List<*>).orEmpty().mapNotNull { raw ->
                        val p = raw as? Map<*, *> ?: return@mapNotNull null
                        val at = p["anchor"] as? Map<*, *> ?: return@mapNotNull null
                        JourneyHotspot(
                            id = p["id"] as? String ?: return@mapNotNull null,
                            label = p["label"] as? String ?: "",
                            anchor = JourneyAnchor((at["x"] as? Number)?.toFloat() ?: 0.5f, (at["y"] as? Number)?.toFloat() ?: 0.5f),
                            text = "",
                            sprite = p["sprite"] as? String ?: ""
                        )
                    },
                    steps = steps,
                    narration = (m["steps"] as? List<*>).orEmpty().mapNotNull { raw ->
                        val sm = raw as? Map<*, *> ?: return@mapNotNull null
                        val stepId = sm["id"] as? String ?: return@mapNotNull null
                        clips(sm["narration"]).takeIf { it.isNotEmpty() }?.let { stepId to it }
                    }.toMap()
                )
            }.sortedBy { it.order }

            if (stops.isEmpty()) return null
            val intro = data["intro"] as? Map<*, *>
            return Journey(
                id = id,
                version = (data["version"] as? Number)?.toInt() ?: 1,
                premium = data["premium"] == true,
                returnToCollection = data["returnToCollection"] == true,
                view = data["view"] as? String ?: "",
                routePlaces = ((data["route"] as? Map<*, *>)?.get("places") as? List<*>).orEmpty().mapNotNull { p ->
                    val pm = p as? Map<*, *> ?: return@mapNotNull null
                    JourneyRoutePlace(pm["id"] as? String ?: return@mapNotNull null, pm["label"] as? String ?: "")
                },
                routeStops = ((data["route"] as? Map<*, *>)?.get("stops") as? Map<*, *>).orEmpty().mapNotNull { (stopId, at) ->
                    val am = at as? Map<*, *> ?: return@mapNotNull null
                    (stopId as? String ?: return@mapNotNull null) to JourneyRouteStop(am["place"] as? String ?: "", am["day"] as? String ?: "")
                }.toMap(),
                storagePath = data["storagePath"] as? String ?: "",
                introLines = strings(intro?.get("lines")),
                introNarration = clips(intro?.get("narration")),
                sceneVariant = data["sceneVariant"] as? String ?: "",
                theme = data["theme"] as? String ?: "",
                parts = parts,
                stops = stops
            )
        }

        /** One step from its Firestore map; null when it can't be played. The Sunnah kitchen reads its recipes' steps with it. */
        internal fun step(raw: Any?): JourneyStep? {
            val m = raw as? Map<*, *> ?: return null
            val id = m["id"] as? String ?: return null
            val type = m["type"] as? String ?: return null
            fun text(key: String) = m[key] as? String ?: ""
            return when (type) {
                "explain" -> (m["link"] as? Map<*, *>).let { link ->
                    JourneyStep.Explain(id, strings(m["lines"]), link?.get("activity") as? String ?: "", link?.get("label") as? String ?: "")
                        .takeIf { it.lines.isNotEmpty() }
                }

                "explore" -> JourneyStep.Explore(
                    id = id,
                    intro = text("intro"),
                    hotspots = (m["hotspots"] as? List<*>).orEmpty().mapNotNull { h ->
                        val hm = h as? Map<*, *> ?: return@mapNotNull null
                        JourneyHotspot(
                            id = hm["id"] as? String ?: return@mapNotNull null,
                            label = hm["label"] as? String ?: "",
                            anchor = anchor(hm["anchor"]) ?: return@mapNotNull null,
                            text = hm["text"] as? String ?: "",
                            sprite = hm["sprite"] as? String ?: "",
                            shown = hm["shown"] == true
                        )
                    },
                    view = text("view"),
                    effect = text("effect")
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
                        doneText = text("doneText"),
                        direction = text("direction"),
                        marker = text("marker")
                    )
                } else {
                    JourneyStep.TraceLine(
                        id = id,
                        from = text("from"),
                        to = text("to"),
                        repeat = ((m["repeat"] as? Number)?.toInt() ?: 1).coerceAtLeast(1),
                        scene = text("scene"),
                        intro = text("intro"),
                        doneText = text("doneText"),
                        marker = text("marker"),
                        backdrop = text("backdrop")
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
                    doneText = text("doneText"),
                    backdrop = text("backdrop"),
                    layout = text("layout"),
                    scene = text("scene")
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

                "tap" -> JourneyStep.Tap(
                    id = id,
                    intro = text("intro"),
                    sprite = text("sprite"),
                    spots = (m["spots"] as? List<*>).orEmpty().mapNotNull { x ->
                        val sm = x as? Map<*, *> ?: return@mapNotNull null
                        JourneyTapSpot(id = sm["id"] as? String ?: return@mapNotNull null, anchor = anchor(sm["anchor"]) ?: return@mapNotNull null)
                    },
                    doneText = text("doneText")
                ).takeIf { it.spots.isNotEmpty() }

                "hold" -> anchor(m["anchor"])?.let {
                    JourneyStep.Hold(id, text("intro"), text("action"), text("sprite"), it, text("doneText"))
                }

                "walk" -> JourneyStep.Walk(id, text("intro"), text("mode"))

                // The Sunnah kitchen's steps. Their sprites are the pantry's, filled in by the kitchen.
                "chop" -> JourneyStep.Chop(id, text("item"), "", ((m["cuts"] as? Number)?.toInt() ?: 2).coerceAtLeast(2), text("intro"), text("doneText"))
                "pour" -> JourneyStep.Pour(id, text("from"), "", text("to"), text("intro"), text("doneText"))
                "wash" -> JourneyStep.Wash(id, text("item"), "", text("intro"), text("scrubText"), text("offText"), text("doneText"))
                "cook" -> JourneyStep.Cook(id, ((m["seconds"] as? Number)?.toInt() ?: 3).coerceIn(1, 10), "pot", text("intro"), text("doneText"))

                "sail" -> JourneyStep.Sail(
                    id,
                    fromAge = (m["fromAge"] as? Number)?.toInt() ?: 0,
                    toAge = (m["toAge"] as? Number)?.toInt() ?: 0,
                    intro = text("intro"),
                    mode = text("mode")
                )

                // Every other type is named on screen rather than played as something else
                else -> JourneyStep.NotBuilt(id, type, text("intro"))
            }
        }

        /** The audio paths of a "narration" block, by line key. Entries with no clip yet are left out. */
        internal fun clips(value: Any?): Map<String, String> =
            (value as? Map<*, *>).orEmpty().mapNotNull { (key, entry) ->
                val audio = (entry as? Map<*, *>)?.get("audio") as? String
                if (key is String && !audio.isNullOrBlank()) key to audio else null
            }.toMap()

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
    /** Virtue ids collected (the Seerah journey). Kept, like stamps, when the journey is started again. */
    val virtues: List<String> = emptyList(),
    /** Sticker ids collected (the Prophets' trail). Kept like virtues. */
    val stickers: List<String> = emptyList(),
    /** Journey.version the progress was made against */
    val contentVersion: Int = 1,
    /**
     * Where the child is: the stop and step on screen when they last moved, so leaving and coming
     * back carries on from there. Empty before the first stop has started, after the journey is
     * finished, and after starting again.
     */
    val resumeStop: String = "",
    val resumeStep: String = ""
) {
    /** Combines two copies of the same journey's progress (this device's and the server's). */
    fun mergedWith(other: JourneyProgress): JourneyProgress = JourneyProgress(
        completedStops = (completedStops + other.completedStops).distinct(),
        lastStop = lastStop.ifEmpty { other.lastStop },
        stamps = (stamps + other.stamps).distinct(),
        virtues = (virtues + other.virtues).distinct(),
        stickers = (stickers + other.stickers).distinct(),
        contentVersion = maxOf(contentVersion, other.contentVersion),
        // This device's place wins; the server's is used only when this device has none
        resumeStop = resumeStop.ifEmpty { other.resumeStop },
        resumeStep = if (resumeStop.isEmpty()) other.resumeStep else resumeStep
    )
}
