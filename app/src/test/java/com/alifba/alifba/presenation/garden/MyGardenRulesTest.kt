package com.alifba.alifba.presenation.garden

import kotlinx.serialization.Serializable
import com.alifba.alifba.presenation.write.WriteSpot
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.int
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import kotlin.math.abs

/**
 * The garden's rules against the playable mock's own answers (garden_cases.json, made by
 * garden-mock/export-rules.mjs). iOS checks the same file: MyGardenTests.swift.
 */
class MyGardenRulesTest {
    @Serializable private class Rule(val total: Int, val day: Int, val log: List<Int>, val idle: Int, val week: Int, val dying: Boolean, val guests: List<String>)
    @Serializable private class Grass(val k: String, val x: Float, val y: Float, val to: List<Float>)
    @Serializable private class Cases(val rules: List<Rule>, val grass: List<Grass>)

    private val table = MyGardenTable.read(File("src/main/assets/garden/garden.json").readText())
    private val ground = MyGardenGround(table)
    private val cases = Json.decodeFromString(Cases.serializer(), File("src/test/resources/garden_cases.json").readText())

    private fun state(total: Int, record: MyGardenRecord = MyGardenRecord(), day: Int = 100) =
        MyGardenState(table, record, table.tasks.take(total).map { it.id }.toSet(), day)

    @Test fun `guests and days match the mock`() {
        for (c in cases.rules) {
            val s = state(c.total, MyGardenRecord(days = c.log.groupingBy { it }.eachCount(), lastDay = c.log.maxOrNull()), c.day)
            assertEquals(c.idle, s.daysWithoutTask)
            assertEquals(c.week, s.tasksThisWeek)
            assertEquals(c.dying, s.dying)
            assertEquals(c.guests, s.guests)
            assertEquals(c.total, s.owned.size)
        }
    }

    @Test fun `things stand where the mock puts them`() {
        for (c in cases.grass) {
            val p = ground.place(c.k, c.x, c.y)
            assertTrue("${c.k} at ${c.x}, ${c.y} went to $p, not ${c.to}", abs(p.x - c.to[0]) < 0.6f && abs(p.y - c.to[1]) < 0.6f)
        }
    }

    @Test fun `every task gives something with a name`() {
        val kinds = table.tasks.map { it.kind } + table.spares + table.playSpares
        assertEquals(table.tasks.size, table.tasks.map { it.id }.toSet().size)
        assertEquals("one thing is given twice", kinds.size, kinds.toSet().size)
        for (k in kinds + table.guests.map { it.kind }) assertTrue(k, table.name(k).isNotEmpty())
        for (k in kinds) assertTrue("no picture of $k", MyGardenTable.placesItself(k) || File("src/main/assets/garden/garden_$k.webp").exists())
        for (k in table.living) assertTrue("no dry $k", File("src/main/assets/garden/garden_${k}_dry.webp").exists())
    }

    @Test fun `every step of the Write tab gives something`() {
        val book = Json.parseToJsonElement(File("src/main/assets/write/write_letters.json").readText()).jsonObject
        fun orders(list: String, id: String) = book.getValue(list).jsonArray.map { it.jsonObject.getValue(id).jsonPrimitive.int }
        val steps = orders("letters", "order").map { WriteSpot.Letter(it) } + orders("marks", "order").map { WriteSpot.Mark(it) } + orders("joins", "order").map { WriteSpot.Join(it) } + orders("sounds", "order").map { WriteSpot.Sound(it) } + orders("doubles", "order").map { WriteSpot.Double(it) } + orders("firsts", "order").map { WriteSpot.First(it) } + orders("units", "id").map { WriteSpot.Review(it) }
        assertEquals("add new steps to garden-mock/tasks.js", steps.map { it.gardenTask }.toSet(), table.tasks.map { it.id }.filter { MyGardenTable.tab(it) == MyGardenTable.Tab.Write }.toSet())
    }

    @Test fun `one task gives one thing`() {
        val single = table.tasks.filter { it.of.isEmpty() }
        for (tasks in listOf(single, single.reversed())) tasks.indices.forEach { i ->
            val s = MyGardenState(table, MyGardenRecord(done = tasks.take(i + 1).map { it.id }.toSet()), emptyList(), emptyList(), 100)
            assertEquals(tasks[i].id, i + 1, s.owned.size)
        }
    }

    @Test fun `the second bed gives the trellis and the last the wheelbarrow`() {
        val beds = listOf("garden_herbs", "garden_trees", "garden_field", "garden_vines")
        var r = MyGardenState.start(table, emptyList(), emptyList(), emptySet(), today = 100)
        val gave = (beds + "sunnah_gardener").indices.map { i ->
            val stamps = (beds + "sunnah_gardener").take(i + 1)
            val day = 100 + i * 3
            val before = MyGardenState(table, r, emptyList(), stamps.dropLast(1), day).owned
            // A bed that gives nothing is still a new task: it waters the garden
            val s = MyGardenState(table, r, emptyList(), stamps, day).counted()!!
            assertTrue(stamps.last(), !s.dying && s.record.days[day] == 1)
            r = s.record
            s.owned - before.toSet()
        }
        assertEquals(listOf(emptyList(), listOf("trellis"), emptyList(), emptyList(), listOf("barrow")), gave)
        assertNull(MyGardenNews.gift("garden_herbs", setOf("garden_herbs"), table))
        assertEquals("trellis", MyGardenNews.gift("garden_trees", setOf("garden_herbs", "garden_trees"), table))
        assertNull(MyGardenNews.gift("garden_field", beds.take(3).toSet(), table))
        assertEquals(listOf("sunnah_gardener"), MyGardenNews.toShow(listOf("garden_vines", "sunnah_gardener"), beds.toSet() + "sunnah_gardener", table))
        assertEquals(listOf("garden_trees"), MyGardenNews.toShow(listOf("garden_trees"), beds.take(2).toSet(), table))
        assertEquals(listOf("zoo_sky", "quran_zoo_keeper"), MyGardenNews.toShow(listOf("zoo_sky", "quran_zoo_keeper"), setOf("zoo_sky", "quran_zoo_keeper"), table))
    }

    @Test fun `a lesson newer than the app gives the next spare`() {
        val r = MyGardenState.start(table, listOf("101"), emptyList(), emptySet(), today = 100).withNewTasks(table, listOf("101", "126"), "lesson:126", "Prophet Yunus")
        val s = MyGardenState(table, r, listOf("101", "126"), emptyList(), 100).counted()!!
        assertEquals(listOf(table.spares[0]), s.unseen)
        assertEquals(MyGardenTable.Task("lesson:126", table.spares[0], "Prophet Yunus"), s.taskFor(table.spares[0]))
        // Again, and out of order: nothing changes hands
        val more = s.record.withNewTasks(table, listOf("101", "130", "126"))
        assertEquals(GardenGift(table.spares[0], "Prophet Yunus"), more.gifts["lesson:126"])
        assertEquals(table.spares[1], more.gifts["lesson:130"]?.kind)
        // Very old lessons, and the app's own, take none
        assertEquals(2, more.withNewTasks(table, listOf("7", "abc", "101", "125")).gifts.size)
    }

    @Test fun `after the spares a lesson still counts, and an update fills it`() {
        val last = 126 + table.spares.size
        val r = MyGardenRecord().withNewTasks(table, (126..last).map { "$it" })
        assertEquals("", r.gifts["lesson:$last"]?.kind)
        val s = MyGardenState(table, r, emptyList(), emptyList(), 100)
        assertEquals(table.spares, s.owned)
        assertTrue("lesson:$last" in s.finished)
        assertEquals(table.spares[0], r.copy(gifts = r.gifts - "lesson:126").withNewTasks(table, listOf("$last")).gifts["lesson:$last"]?.kind)
    }

    @Test fun `new play from the server gives the play spares`() {
        val toys = table.playSpares
        val start = MyGardenState.start(table, listOf("101"), listOf("seven_days"), emptySet(), today = 100)
        val farm = start.copy(done = setOf("game:memory-farm")).withNewTasks(table, listOf("101"), "game:memory-farm", "Memory: Little farm")
        val s = MyGardenState(table, farm, listOf("101"), listOf("seven_days"), 100).counted()!!
        assertEquals(listOf(toys[0]), s.unseen)
        assertEquals(1, s.tasksThisWeek)
        assertEquals(MyGardenTable.Task("game:memory-farm", toys[0], "Memory: Little farm"), s.taskFor(toys[0]))
        // A stamp when it is earned, a book, and a lesson from its own list; nothing changes hands
        var r = s.record.withNewTasks(table, listOf("101"), "stamp:new_journey")
        r = r.copy(done = r.done + "colouring:animals").withNewTasks(table, listOf("101", "126"))
        assertEquals(toys.take(3), listOf("game:memory-farm", "stamp:new_journey", "colouring:animals").map { r.gifts[it]?.kind })
        assertEquals(table.spares[0], r.gifts["lesson:126"]?.kind)
        assertEquals(listOf(table.spares[0]) + toys.take(3), MyGardenState(table, r, emptyList(), emptyList(), 100).owned)
        // What the app knows, what gives nothing, and an empty name take none
        for (id in listOf("game:memory-hajj", "colouring:nature", "stamp:umrah_done", "stamp:garden_trees", "stamp:prophets_ch3", "stamp:quran_zoo_keeper", "stamp:", "game:")) {
            assertFalse(id, table.isNewPlay(id))
            r = r.withNewTasks(table, emptyList(), id)
        }
        assertEquals(4, r.gifts.size)
        assertTrue(!table.counts("stamp:quran_zoo_keeper") && table.counts("stamp:new_journey"))
        assertEquals(listOf("new_a", "new_b"), MyGardenNews.toShow(listOf("new_a", "new_b"), setOf("new_a", "new_b"), table))
        // A garden made by the very game that gives the toy: it was not there before
        val made = MyGardenState.start(table, emptyList(), emptyList(), setOf("game:memory-farm", "game:old-new"), "game:memory-farm", 100)
        assertEquals(setOf("game:old-new"), made.gifts.keys)
        assertEquals(2, made.done.size)
    }

    @Test fun `a child with past progress starts healthy with everything`() {
        val chapters = listOf("101", "102", "103", "9")
        val stamps = listOf("umrah_done", "seven_days")
        val s = MyGardenState(table, MyGardenState.start(table, chapters, stamps, setOf("game:memory-hajj"), today = 100), chapters, stamps, 100)
        assertEquals(5, s.total)
        assertTrue(s.unseen.isEmpty() && !s.thirsty && s.guests.isEmpty())
        assertTrue(s.copy(today = 103).dying)
    }

    @Test fun `a new child's garden never dies before the first task`() {
        val r = MyGardenState.start(table, emptyList(), emptyList(), emptySet(), today = 100)
        assertFalse(MyGardenState(table, r, emptyList(), emptyList(), 400).thirsty)
    }

    @Test fun `only a new task saves a dying garden`() {
        val r = MyGardenState.start(table, listOf("101"), emptyList(), emptySet(), today = 100)
        val dying = MyGardenState(table, r, listOf("101"), emptyList(), 104)
        assertTrue(dying.dying)
        assertNull(dying.counted(replay = true))
        val saved = MyGardenState(table, r, listOf("101", "102"), emptyList(), 104).counted()!!
        assertTrue(!saved.dying && saved.record.rain)
        assertEquals(listOf("bee"), saved.guests)
        assertEquals(listOf("poppy"), saved.unseen)
        assertTrue("poppy" in saved.tray)
        assertNull(saved.counted())
    }

    @Test fun `a replay counts once nothing is new`() {
        val s = state(table.tasks.size, MyGardenRecord(known = table.tasks.map { it.id }.toSet(), lastDay = 90))
        assertTrue(s.dying)
        assertFalse(s.counted(replay = true)!!.dying)
    }

    @Test fun `the first task of a new garden is new`() {
        val r = MyGardenState.start(table, listOf("101"), emptyList(), emptySet(), justFinished = "lesson:101", today = 100)
        val s = MyGardenState(table, r, listOf("101"), emptyList(), 100).counted()!!
        assertEquals(listOf("daisy"), s.unseen)
        assertEquals(listOf("bee"), s.guests)
    }

    @Test fun `the garden takes over the reminder on days 2 and 3 only`() {
        val messages = (100..110).map { MyGardenReminder.messageOn(it, 100, table) }
        assertEquals(listOf(null, null, MyGardenReminder.Message.Thirsty, MyGardenReminder.Message.Dying) + List(7) { null }, messages)
        assertNull(MyGardenReminder.messageOn(100, null, table))
        assertEquals("Raisha’s plants are dying 🥀", MyGardenReminder.Message.Dying.title("raisha"))
        assertEquals("Your garden is thirsty 💧", MyGardenReminder.Message.Thirsty.title(""))
    }

    @Test fun `a full garden has nothing in water or under buildings`() {
        val kinds = table.tasks.map { it.kind } + table.spares + table.playSpares
        val began = System.nanoTime()
        val spots = ground.arrange(kinds)
        println("GARDEN arranged in ${(System.nanoTime() - began) / 1_000_000} ms")
        assertEquals(kinds.count { !MyGardenTable.placesItself(it) }, spots.size)
        // Small things may touch a building's edge, as in the mock
        for ((k, s) in spots) if (k !in table.wet && k != "bridge") assertTrue("$k at $s", ground.shore(s.x, s.y) > 5 && ground.toBuilding(s.x, s.y) > -10)
    }

    /** Version 1 was a fifth smaller, with the pond and the buildings in the same places on it */
    @Test fun `things placed before the garden grew stay dry and on the lawn`() {
        assertEquals(GardenSpot(1200f, 606f, true), GardenSpot(1000f, 505f, true).saved(1))
        assertEquals(GardenSpot(1000f, 505f, true), GardenSpot(1000f, 505f, true).saved(GardenSpot.VERSION))
        // Beside the old pond, stream, cabin and tree, and near the old hedge
        for ((x, y) in listOf(1070 to 930, 650 to 930, 860 to 1070, 1060 to 450, 520 to 690, 1160 to 470, 860 to 1690, 150 to 900, 1570 to 900)) {
            val s = GardenSpot(x.toFloat(), y.toFloat()).saved(1)
            val p = ground.place("pot1", s.x, s.y)
            assertTrue("$x, $y", kotlin.math.hypot(p.x - s.x, p.y - s.y) < 1)
        }
    }

    @Test fun `the kitten's meow can be read`() {
        val file = File("src/main/assets/garden/garden_meow.wav").readBytes()
        assertEquals("data", String(file, 36, 4))
        val sound = MyGardenSounds.samples(file)
        assertEquals((file.size - 44) / 2, sound.size)
        assertTrue("silent", sound.maxOf { kotlin.math.abs(it.toInt()) } > 3000)
    }
}
