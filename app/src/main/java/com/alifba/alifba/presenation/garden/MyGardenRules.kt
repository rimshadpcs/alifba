package com.alifba.alifba.presenation.garden

import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import java.util.Calendar
import java.util.GregorianCalendar
import java.util.TimeZone
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow
import kotlin.math.round
import kotlin.math.sin
import kotlin.math.sqrt

/*
 * What the child's garden on the Me tab is made of and how it behaves, with no drawing: what each task
 * gives, which guests come, when plants need water, and where things may stand. The table is garden.json,
 * the same file in both apps, made from the playable mock (garden-mock/export-rules.mjs).
 * Checked by MyGardenRulesTest. iOS: MyGardenRules.swift.
 */

@Serializable
class MyGardenTable(
    val thirstyDays: Int,
    val dyingDays: Int,
    val tasks: List<Task>,
    /** What lessons newer than this app give, in this order: each takes the next one when a child finishes it */
    val spares: List<String>,
    /** The same for a game, colouring book or stamp newer than this app: its own list, so neither tab uses up the other's */
    val playSpares: List<String>,
    /** Stamps that are no task at all: they come together with another one */
    val nothing: Set<String>,
    /** Stamps that give nothing themselves, but are still a new task for the week and bring the rain */
    val plain: Set<String>,
    /** Tasks that are open without premium, only to count what a free child has left */
    val free: Set<String> = emptySet(),
    val guests: List<Guest>,
    val names: Map<String, String>,
    val petals: Map<String, List<String>>,
    /** The room a thing needs: width, height */
    val size: Map<String, List<Float>>,
    /** How high a butterfly or bird sits on it */
    val perch: Map<String, Float>,
    /** Floats on the pond */
    val wet: Set<String>,
    /** Needs water */
    val living: Set<String>,
    /** Not a plant */
    val items: Set<String>,
    /** Colouring page id to its book */
    val pages: Map<String, String>,
    /** The middle of the stream, and half its width there */
    val stream: List<List<Float>>,
    val buildings: List<Building>
) {
    /** With [of]: finished with any [need] of these stamps, instead of a task of its own */
    @Serializable data class Task(val id: String, val kind: String, val title: String, val of: List<String> = emptyList(), val need: Int = 0)
    /** A guest comes after [week] new tasks in the last 7 days, and late guests also wait for [total] tasks in all */
    @Serializable class Guest(val kind: String, val week: Int, val total: Int)
    /** Always there. [box] is the ground it takes up or hides: centre x, centre y, half width, half height */
    @Serializable class Building(val kind: String, val x: Float, val y: Float, val box: List<Float>)

    fun name(kind: String) = names[kind].orEmpty()
    /** What this gives, or the thing this stamp counts towards. Null for a lesson newer than this app: see [MyGardenState.task]. */
    fun task(id: String) = tasks.firstOrNull { it.id == id } ?: tasks.firstOrNull { id.startsWith("stamp:") && id.removePrefix("stamp:") in it.of }
    /** Whether finishing this changes a garden */
    fun counts(id: String) = id.startsWith("lesson:") || id in plain || tasks.any { it.id == id } || isNewPlay(id)
    /** A game, colouring book or stamp that came from the server after this app was made */
    fun isNewPlay(id: String) = listOf("game:", "colouring:", "stamp:").any { id.startsWith(it) && id.length > it.length } &&
        id !in plain && id !in nothing && tasks.none { it.id == id }

    /** Which tab a task is on */
    enum class Tab { Learn, Write, Colour, Play }

    companion object {
        private val json = Json { ignoreUnknownKeys = true }
        fun read(text: String): MyGardenTable = json.decodeFromString(serializer(), text)

        /** Koi and the frog look after themselves in the pond; the balloon floats over the garden */
        val pondFriends = setOf("koi", "koi2", "frog")
        val sky = setOf("balloon")
        fun placesItself(kind: String) = kind in pondFriends || kind in sky

        /** The tab's name in PostHog; colouring is on the Play tab */
        fun source(id: String) = when (tab(id)) { Tab.Learn -> "learn"; Tab.Write -> "write"; Tab.Colour, Tab.Play -> "play" }

        fun tab(id: String) = when (id.substringBefore(':')) {
            "lesson" -> Tab.Learn
            "letter", "mark", "join", "sound", "review" -> Tab.Write
            "colouring" -> Tab.Colour
            else -> Tab.Play
        }
    }
}

data class GardenSpot(val x: Float, val y: Float, val flip: Boolean = false) {
    /** The garden grew by a fifth after version 1, so what was placed before that moves out with it */
    fun saved(version: Int) = if (version < 2) copy(x = round(x * 1.2f), y = round(y * 1.2f)) else this

    companion object { const val VERSION = 2 }
}
/** [kind] is empty when there was nothing left to give; an update that brings more fills it */
data class GardenGift(val kind: String, val title: String)

/** One child's garden, as it is saved. Days are numbers (days since 1970), the child's own calendar day. */
data class MyGardenRecord(
    /** False until the first visit, when everything already earned is laid out */
    val arranged: Boolean = false,
    val placed: Map<String, GardenSpot> = emptyMap(),
    /** Kinds the child has been shown */
    val seen: Set<String> = emptySet(),
    /** Tasks that have been counted */
    val known: Set<String> = emptySet(),
    /** Games and colouring books this child finished (lessons and stamps are in the profile) */
    val done: Set<String> = emptySet(),
    /**
     * What each lesson, game, colouring book or stamp newer than the app gave this child: "lesson:126" to its plant.
     * Kept, so it never changes.
     */
    val gifts: Map<String, GardenGift> = emptyMap(),
    /** New tasks on each of the last days */
    val days: Map<Int, Int> = emptyMap(),
    /** The last day with a new task, or the day the garden started for a child with past progress */
    val lastDay: Int? = null,
    val lampLit: Boolean = true,
    /** A task has just saved a thirsty garden, and the child hasn't seen the rain yet */
    val rain: Boolean = false
) {
    /**
     * Lessons, games, colouring books and stamps come from the server, so a child can finish one this app has nothing
     * for. It takes the next spare of its tab. Of the lessons in the profile only those numbered after the app's own
     * count, so very old ones don't use them up; of the stamps only one just earned, as old badges are kept there too.
     */
    fun withNewTasks(table: MyGardenTable, chapters: List<String>, justFinished: String? = null, title: String? = null): MyGardenRecord {
        val own = table.tasks.map { it.id }.toSet()
        val last = own.filter { it.startsWith("lesson:") }.mapNotNull { it.removePrefix("lesson:").toIntOrNull() }.maxOrNull() ?: 0
        val new = chapters.mapNotNull { it.toIntOrNull() }.filter { it > last }.distinct().sorted().map { "lesson:$it" }.filter { it != justFinished } +
            listOfNotNull(justFinished?.takeIf { it.startsWith("lesson:") && it !in own }) +
            done.filter { table.isNewPlay(it) && !it.startsWith("stamp:") && it != justFinished }.sorted() +
            listOfNotNull(justFinished?.takeIf(table::isNewPlay))
        if (new.isEmpty()) return this
        val all = gifts.toMutableMap()
        for (id in new) {
            var gift = all[id] ?: GardenGift("", newTitle(id))
            if (id == justFinished && !title.isNullOrEmpty()) gift = gift.copy(title = title)
            if (gift.kind.isEmpty()) {
                val given = all.values.map { it.kind }.toSet()
                gift = gift.copy(kind = (if (id.startsWith("lesson:")) table.spares else table.playSpares).firstOrNull { it !in given }.orEmpty())
            }
            all[id] = gift
        }
        return copy(gifts = all)
    }

    /** Until its own title is known */
    private fun newTitle(id: String) = when (id.substringBefore(':')) {
        "lesson" -> "A new lesson"
        "game" -> "A new game"
        "colouring" -> "A new colouring book"
        else -> "A new adventure"
    }
}

/** [finished]: every finished task */
data class MyGardenState(val table: MyGardenTable, val record: MyGardenRecord, val finished: Set<String>, val today: Int) {
    constructor(table: MyGardenTable, record: MyGardenRecord, chapters: List<String>, stamps: List<String>, today: Int = today()) :
        this(table, record, tasks(table, chapters, stamps, record.done) + record.gifts.keys, today)

    val total get() = finished.size
    val freeTasksLeft get() = (table.free - finished).size
    /** For PostHog. A free child with 0 left can't water the garden any more. */
    fun facts(premium: Boolean): Map<String, Any> =
        mapOf("tasks" to total, "days_without_task" to daysWithoutTask, "premium" to premium) + if (premium) emptyMap() else mapOf("free_tasks_left" to freeTasksLeft)

    /** What the child has earned, in the table's order */
    val owned: List<String> by lazy {
        val given = record.gifts.filterKeys { it in finished }.values.map { it.kind }.toSet()
        table.tasks.filter { it.id in finished }.map { it.kind } + (table.spares + table.playSpares).filter { it in given }
    }

    /** The task that gave this */
    fun taskFor(kind: String) = table.tasks.firstOrNull { it.kind == kind }
        ?: record.gifts.entries.firstOrNull { it.value.kind == kind }?.let { MyGardenTable.Task(it.key, kind, it.value.title) }
    /** What finishing this gave, or counts towards */
    fun task(id: String) = record.gifts[id]?.let { MyGardenTable.Task(id, it.kind, it.title) } ?: table.task(id)

    val daysWithoutTask get() = record.lastDay?.let { max(0, today - it) } ?: 0
    val tasksThisWeek get() = record.days.filter { it.key > today - 7 && it.key <= today }.values.sum()
    val thirsty get() = daysWithoutTask >= table.thirstyDays
    val dying get() = daysWithoutTask >= table.dyingDays
    val guests get() = if (dying) emptyList() else table.guests.filter { tasksThisWeek >= it.week && total >= it.total }.map { it.kind }
    /** The next guests more tasks this week would bring */
    val nextGuest get() = table.guests.firstOrNull { it.week > tasksThisWeek && it.total == 0 }

    /** Earned, but not in the garden, the newest first */
    val tray: List<String> get() = owned.filter { !MyGardenTable.placesItself(it) && it !in record.placed }.sortedBy { it in record.seen }
    val unseen get() = owned.filter { it !in record.seen }

    /**
     * With the tasks that haven't been counted yet counted, or null if there are none. Only new tasks water the
     * garden; a replay does so once there is nothing new left at all.
     */
    fun counted(replay: Boolean = false): MyGardenState? {
        // A thing for several stamps comes with the last of them, which is the task
        val new = (finished - record.known).count { !it.startsWith("stamps:") }
        if (new == 0 && !(replay && table.tasks.all { it.id in finished })) return null
        val days = record.days + (today to (record.days[today] ?: 0) + max(new, 1))
        return copy(record = record.copy(
            rain = record.rain || thirsty, known = record.known + finished, lastDay = today, days = days.filterKeys { it > today - 14 }
        ))
    }

    companion object {
        /** java.time needs Android 8, so the child's calendar day is counted by hand */
        fun today(): Int {
            val now = Calendar.getInstance()
            val day = GregorianCalendar(TimeZone.getTimeZone("UTC"))
            day.clear()
            day.set(now.get(Calendar.YEAR), now.get(Calendar.MONTH), now.get(Calendar.DAY_OF_MONTH))
            return Math.floorDiv(day.timeInMillis, 86_400_000L).toInt()
        }

        fun tasks(table: MyGardenTable, chapters: List<String>, stamps: List<String>, done: Set<String>): Set<String> {
            val all = chapters.map { "lesson:$it" }.toSet() + stamps.map { "stamp:$it" } + done
            val some = table.tasks.filter { t -> t.need > 0 && t.of.count { "stamp:$it" in all } >= t.need }.map { it.id }
            return (table.tasks.map { it.id } + table.plain).filter { it in all }.toSet() + some
        }

        /** A child's first garden: what they earned before it existed is theirs already, and the days start today */
        fun start(table: MyGardenTable, chapters: List<String>, stamps: List<String>, done: Set<String>, justFinished: String? = null, today: Int = today()): MyGardenRecord {
            // As it was just before the task that has now been finished
            val chaptersBefore = chapters.filter { "lesson:$it" != justFinished }
            val given = MyGardenRecord(done = done - setOfNotNull(justFinished)).withNewTasks(table, chaptersBefore)
            val before = tasks(table, chaptersBefore, stamps.filter { "stamp:$it" != justFinished }, given.done) + given.gifts.keys
            val record = given.copy(done = done, known = before, lastDay = if (before.isEmpty()) null else today)
            return record.copy(seen = MyGardenState(table, record, before, today).owned.toSet())
        }
    }
}

/** The shape of the garden, in garden points: the lawn inside the hedge, the pond, the stream and the buildings */
class MyGardenGround(val table: MyGardenTable) {
    // Full precision, so both apps and the mock put a thing in exactly the same place
    private val streamX = DoubleArray(table.stream.size) { table.stream[it][0].toString().toDouble() }
    private val streamY = DoubleArray(table.stream.size) { table.stream[it][1].toString().toDouble() }
    private val streamW = DoubleArray(table.stream.size) { table.stream[it][2].toString().toDouble() }

    /** Distance to the water's edge: negative in the water */
    fun shore(x: Float, y: Float) = shore(x.toDouble(), y.toDouble()).toFloat()
    fun toBuilding(x: Float, y: Float) = toBuilding(x.toDouble(), y.toDouble()).toFloat()

    private fun shore(x: Double, y: Double): Double {
        val a = atan2((y - POND_Y) / POND_RY, (x - POND_X) / POND_RX)
        val shape = 1 + 0.07 * sin(2 * a + 0.8) + 0.05 * sin(3 * a + 2)
        var d = (hypot((x - POND_X) / POND_RX, (y - POND_Y) / POND_RY) / shape - 1) * (POND_RY + (POND_RX - POND_RY) * abs(cos(a)))
        // sqrt, not hypot: this runs millions of times while a garden is arranged, and hypot is many times slower
        for (i in streamX.indices) {
            val dx = streamX[i] - x
            val dy = streamY[i] - y
            d = min(d, sqrt(dx * dx + dy * dy) - streamW[i])
        }
        return d
    }

    private val boxes = Array(table.buildings.size) { b -> DoubleArray(4) { table.buildings[b].box[it].toDouble() } }

    private fun toBuilding(x: Double, y: Double): Double {
        var d = 1e9
        for (b in boxes) {
            val dx = abs(x - b[0]) - b[2]
            val dy = abs(y - b[1]) - b[3]
            d = min(d, hypot(max(0.0, dx), max(0.0, dy)) + min(0.0, max(dx, dy)))
        }
        return d
    }

    /** The nearest place to ([x], [y]) where this may stand: on the grass, on the pond, or (the bridge) over the stream */
    fun place(kind: String, x: Float, y: Float): GardenSpot {
        if (kind == "bridge") {
            val p = table.stream.filter { it[1] > 252 && it[1] < 840 }.minBy { hypot(it[0] - x, it[1] + 12 - y) }
            return GardenSpot(p[0], p[1] + 12)
        }
        if (kind in table.wet) {
            val dx = (x - POND_X) / (POND_RX * 0.6f)
            val dy = (y - POND_Y - 6) / (POND_RY * 0.66f)
            val d = hypot(dx, dy)
            return if (d > 1) GardenSpot(POND_X + dx / d * POND_RX * 0.6f, POND_Y + 6 + dy / d * POND_RY * 0.66f) else GardenSpot(x, y)
        }
        val width = (table.size[kind]?.get(0) ?: 60f).toString().toDouble()
        val rx = LAWN_X - min(60.0, width * 0.62)
        val ry = LAWN_Y - 48.0
        val cy = MIDDLE_Y + 22.0
        var px = x.toDouble()
        var py = y.toDouble()
        fun keepOnLawn() {
            // Well inside: no need to find the hedge
            if (abs(px - MIDDLE_X) < rx * 0.6 && abs(py - cy) < ry * 0.6) return
            val a = atan2((py - cy) / ry, (px - MIDDLE_X) / rx)
            val e = edge(a) * 0.97
            if (hypot((px - MIDDLE_X) / rx, (py - cy) / ry) > e) { px = MIDDLE_X + cos(a) * rx * e; py = cy + sin(a) * ry * e }
        }
        // The whole patch stays dry: its front edge, and the flowers at the back
        fun dry(x: Double, y: Double) = min(min(shore(x, y), toBuilding(x, y) + 14), min(shore(x, y - 30) + 22, shore(x, y - 52) + 30))
        keepOnLawn()
        val need = min(40.0, width * 0.45)
        for (i in 0 until 60) {
            val s = dry(px, py)
            if (s >= need) break
            val gx = dry(px + 4, py) - dry(px - 4, py)
            val gy = dry(px, py + 4) - dry(px, py - 4)
            val m = hypot(gx, gy).let { if (it == 0.0) 1.0 else it }
            val t = max(5.0, need - s)
            px += gx / m * t
            py += gy / m * t
            keepOnLawn()
        }
        return GardenSpot(px.toFloat(), py.toFloat())
    }

    /** An open place near ([x], [y]) */
    fun freeSpot(kind: String, x: Float, y: Float, placed: Map<String, GardenSpot>): GardenSpot {
        val wet = kind in table.wet
        // Off the kitten's cushion too
        val others = placed.filterKeys { (it in table.wet) == wet }.values + GardenSpot(BED_X, BED_Y)
        var best = GardenSpot(x, y)
        var score = Float.NEGATIVE_INFINITY
        for (i in 0 until 520) {
            val r = sqrt(i.toFloat()) * 27
            val p = place(kind, x + cos(i * 2.4f) * r, y + sin(i * 2.4f) * r)
            val near = others.minOfOrNull { hypot((it.x - p.x) * 0.9f, (it.y - p.y) * 1.25f) } ?: 999f
            val s = min(near, 122f) * 9 - hypot(p.x - x, p.y - y)
            if (s > score) { score = s; best = p }
        }
        return best.copy(x = round(best.x), y = round(best.y))
    }

    /** Lays things out so nothing hides anything else: big ones first, plants in between */
    fun arrange(kinds: List<String>): Map<String, GardenSpot> {
        var seed = 23L
        fun random(): Float { seed = seed * 48271 % 2147483647; return seed / 2147483647f }
        fun width(k: String): Float { val w = table.size[k]?.get(0) ?: 40f; return if (k in table.items) w else min(62f, w) }
        fun tall(k: String) = max(0f, (table.size[k]?.get(1) ?: 0f) - 105) * 0.35f
        class Put(val x: Float, val y: Float, val w: Float, val h: Float)

        val water = mapOf("waterlily" to GardenSpot(941f, 1082f), "boat" to GardenSpot(1061f, 1065f), "paperboat" to GardenSpot(1138f, 1159f))
        val mine = kinds.filterNot { MyGardenTable.placesItself(it) }
        val reach = min(0.97f, 0.4f + 0.6f * mine.size / 138)
        val out = mutableListOf(Put(BED_X, BED_Y, 40f, 0f))
        val spots = LinkedHashMap<String, GardenSpot>()
        for (k in mine.sortedWith(compareByDescending<String> { width(it) + tall(it) }.thenBy { it })) {
            val w = width(k)
            val h = tall(k)
            var best = water[k] ?: place(k, 1200f, 564f)
            var score = -1f
            if (k !in water && k != "bridge") for (i in 0 until 420) {
                if (score >= 1) break
                val x = MIDDLE_X + (random() * 2 - 1) * LAWN_X * reach
                val y = MIDDLE_Y + 30 + (random() * 2 - 1) * LAWN_Y * reach
                val p = place(k, x, y)
                if (hypot(p.x - x, p.y - y) > 26) continue
                val s = out.minOf { hypot((p.x - it.x) / ((w + it.w) * 0.72f), (p.y - it.y) / (60 + if (p.y > it.y) h else it.h)) }
                if (s > score) { score = s; best = p }
            }
            out += Put(best.x, best.y, w, h)
            spots[k] = GardenSpot(round(best.x), round(best.y), k !in table.items && random() < 0.5f)
        }
        return spots
    }

    companion object {
        const val WIDTH = 2064f
        const val HEIGHT = 2246f
        const val MIDDLE_X = 1032f
        const val MIDDLE_Y = 1123f
        const val LAWN_X = 958f
        const val LAWN_Y = 1027f
        const val POND_X = 1032f
        const val POND_Y = 1099f
        const val POND_RX = 214f
        const val POND_RY = 137f
        /** The kitten's cushion */
        const val BED_X = 763f
        const val BED_Y = 914f

        /** How far the hedge is at this angle: a soft rectangle with a little wobble */
        fun edge(a: Float) = edge(a.toDouble()).toFloat()
        fun edge(a: Double): Double = (abs(cos(a)).pow(4.4) + abs(sin(a)).pow(4.4)).pow(-1 / 4.4) * (1 + 0.014 * sin(3 * a + 1) + 0.012 * sin(7 * a + 0.6))
    }
}
