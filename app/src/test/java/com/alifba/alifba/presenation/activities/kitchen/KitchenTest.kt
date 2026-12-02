package com.alifba.alifba.presenation.activities.kitchen

import com.alifba.alifba.presenation.activities.journey.JourneyEngine
import com.alifba.alifba.presenation.activities.journey.JourneyEvent
import com.alifba.alifba.presenation.activities.journey.JourneyProgress
import com.alifba.alifba.presenation.activities.journey.JourneyStep
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.booleanOrNull
import kotlinx.serialization.json.doubleOrNull
import kotlinx.serialization.json.longOrNull
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/** The Sunnah kitchen's real content file, read the way the app reads its Firestore document, and a recipe played through the step-runner. */
class KitchenTest {
    private fun plain(e: JsonElement): Any? = when (e) {
        is JsonNull -> null
        is JsonObject -> e.mapValues { plain(it.value) }
        is JsonArray -> e.map { plain(it) }
        is JsonPrimitive -> if (e.isString) e.content else e.booleanOrNull ?: e.longOrNull ?: e.doubleOrNull
    }

    private fun kitchen(): Kitchen {
        val file = listOf(File("../content/activities/sunnah-kitchen/sunnah-kitchen.json"), File("content/activities/sunnah-kitchen/sunnah-kitchen.json")).first { it.exists() }
        @Suppress("UNCHECKED_CAST")
        val k = Kitchen.fromFirestore("sunnah-kitchen", plain(Json.parseToJsonElement(file.readText())) as Map<String, Any?>)
        assertNotNull("the Sunnah kitchen can't be read", k)
        return k!!
    }

    @Test
    fun `the kitchen has eleven recipes in order, every step playable, and badges at 4, 8 and 11`() {
        val k = kitchen()
        assertEquals(11, k.recipes.size)
        assertEquals((1..11).toList(), k.recipes.map { it.order })
        assertTrue(k.recipes.flatMap { it.steps }.none { it is JourneyStep.NotBuilt })
        assertEquals(8, k.rules?.cards?.size)
        assertEquals(listOf(4, 8, 11), k.badges.map { it.after })
        assertEquals(emptyList<String>(), k.badgesFor(3))
        assertEquals(listOf("little_chef_1", "little_chef_2"), k.badgesFor(8))
        assertEquals(5, k.pantry.count { it.harvest.isNotEmpty() } - 1)
    }

    @Test
    fun `every recipe lives in a place in the kitchen home, and three knock at the door`() {
        val k = kitchen()
        val places = setOf(KitchenPlace.DOOR, KitchenPlace.CUPBOARD, KitchenPlace.STOVE, KitchenPlace.OVEN, KitchenPlace.FRUIT, KitchenPlace.BREAD)
        for (r in k.recipes) assertTrue("${r.id} is in \"${r.place}\"", r.place in places)
        for (p in places) assertTrue("nothing in $p", k.recipes.any { it.place == p })
        val knocks = k.recipes.filter { it.knock.isNotEmpty() }
        assertEquals(listOf("talbina", "guest-meal", "neighbour-broth"), knocks.map { it.id })
        for (r in knocks) assertEquals("audio/${r.id}_knock_0.mp3", r.knockAudio)
        // Every recipe invites the child in the home, in order, one at a time
        for (r in k.recipes) {
            assertTrue("${r.id} has no invitation", r.invite.isNotEmpty())
            assertEquals("audio/${r.id}_invite_0.mp3", r.inviteAudio)
        }
    }

    @Test
    fun `what goes into a pot, bowl or dish stays in it for the steps after`() {
        val k = kitchen()
        // Oil and vinegar: the vinegar goes in on the oil, and the dipping dish shows both
        val ov = k.recipes.first { it.id == "oil-vinegar" }
        val pours = ov.steps.filterIsInstance<JourneyStep.Pour>()
        assertEquals(emptyList<String>(), pours[0].before)
        assertEquals(listOf("liquid:olive-oil"), pours[1].before)
        val dish = ov.steps.filterIsInstance<JourneyStep.Drag>().last().targets.first { it.sprite == "small_dish" }
        assertEquals(listOf("liquid:olive-oil", "liquid:vinegar"), dish.holds)
        assertEquals("dish", dish.pourTo)
        // Tharid: the broth is poured over the four bread pieces in the bowl
        val tharid = k.recipes.first { it.id == "tharid" }.steps.filterIsInstance<JourneyStep.Pour>().single()
        assertEquals(List(4) { "piece:food_bread_pieces" }, tharid.before)
        // Talbina: barley tipped in, milk and honey poured; the stirring and the cooking pot show them
        val talbina = k.recipes.first { it.id == "talbina" }.steps
        val pot = listOf("grains:barley", "liquid:milk", "liquid:honey")
        assertEquals(pot, talbina.filterIsInstance<JourneyStep.TraceLoop>().single().contents)
        assertEquals(pot, talbina.filterIsInstance<JourneyStep.Cook>().single().contents)
        // Lentil soup: lentils and onion, then the water goes in with them
        val lentil = k.recipes.first { it.id == "lentil-soup" }.steps.filterIsInstance<JourneyStep.Pour>().first { it.from == "water" }
        assertEquals(listOf("grains:lentils", "piece:food_onion_chopped"), lentil.before)
        // Each soup is poured from its pot into a bowl once it is cooked, with all that was cooked in it
        val bowl = talbina.filterIsInstance<JourneyStep.Pour>().single { it.from == "pot" }
        assertEquals("bowl", bowl.to)
        assertEquals("pot", bowl.fromSprite)
        assertEquals(pot, bowl.fromContents)
        for (id in listOf("talbina", "gourd-stew", "lentil-soup", "neighbour-broth")) {
            val steps = k.recipes.first { it.id == id }.steps
            val at = steps.indexOfFirst { it is JourneyStep.Pour && it.from == "pot" }
            assertTrue("$id has no pour from the pot", at > 0)
            assertTrue("$id pours before it is cooked or stirred", steps.take(at).any { it is JourneyStep.Cook || it is JourneyStep.TraceLoop })
        }
        // The guest meal goes in the oven: nothing is drawn in a pot
        assertEquals(emptyList<String>(), k.recipes.first { it.id == "guest-meal" }.steps.filterIsInstance<JourneyStep.Cook>().single().contents)
    }

    @Test
    fun `kitchen steps get the pantry's pictures, and the guest meal cooks in the oven`() {
        val k = kitchen()
        val chop = k.recipes.first { it.id == "dates-cucumber" }.steps.filterIsInstance<JourneyStep.Chop>().single()
        assertEquals("food_cucumber", chop.sprite)
        assertEquals(7, chop.swipes)
        val pour = k.recipes.first { it.id == "oil-vinegar" }.steps.filterIsInstance<JourneyStep.Pour>().first()
        assertEquals("food_olive_oil", pour.fromSprite)
        assertEquals("oven", k.recipes.first { it.id == "guest-meal" }.steps.filterIsInstance<JourneyStep.Cook>().single().vessel)
        assertEquals("pot", k.recipes.first { it.id == "talbina" }.steps.filterIsInstance<JourneyStep.Cook>().single().vessel)
        val stir = k.recipes.first { it.id == "talbina" }.steps.filterIsInstance<JourneyStep.TraceLoop>().single()
        assertTrue(stir.isStir)
        assertEquals("any", stir.direction)
        // The cucumber and the gourd are washed at the sink, before they are chopped
        for ((recipe, sprite) in listOf("dates-cucumber" to "food_cucumber", "gourd-stew" to "food_gourd")) {
            val steps = k.recipes.first { it.id == recipe }.steps
            val wash = steps.filterIsInstance<JourneyStep.Wash>().single()
            assertEquals(sprite, wash.sprite)
            assertTrue(wash.scrubText.isNotEmpty() && wash.offText.isNotEmpty())
            assertTrue(steps.indexOf(wash) < steps.indexOfFirst { it is JourneyStep.Chop })
        }
    }

    @Test
    fun `a recipe ends with the meal, and the whole dua only for the first two`() {
        val k = kitchen()
        val recipe = k.recipes.first { it.id == "iftar-dates" }
        val full = k.recipeJourney(recipe, fullDua = true).stops.single().steps
        assertTrue(full[full.size - 2] is JourneyStep.Serve)
        val say = full.last() as JourneyStep.Say
        assertEquals(k.dua, say.phrases.single())
        assertTrue(say.more.isEmpty())
        val short = k.recipeJourney(recipe, fullDua = false).stops.single().steps.last() as JourneyStep.Say
        assertEquals(ALHAMDULILLAH, short.phrases.single())
        assertEquals(k.dua, short.more.single())
    }

    @Test
    fun `cooking a recipe runs every step in the step-runner and finishes the journey`() {
        val k = kitchen()
        val recipe = k.recipes.first { it.id == "tharid" }
        val events = mutableListOf<JourneyEvent>()
        val engine = JourneyEngine(k.recipeJourney(recipe, fullDua = true), JourneyProgress(), onEvent = { events += it })
        while (!engine.state.showCompletion) {
            when (val s = engine.step) {
                is JourneyStep.Chop -> { assertFalse(engine.canGoNext); repeat(s.swipes) { engine.onCut() } }
                is JourneyStep.Drag -> s.targets.forEach { t -> repeat(t.needed ?: 1) { engine.onDrop(s.items.first().id, t.id) } }
                is JourneyStep.Pour, is JourneyStep.Cook, is JourneyStep.Serve -> { assertFalse(engine.canGoNext); engine.onFinished() }
                is JourneyStep.Say -> engine.onPhrase(0)
                else -> Unit
            }
            assertTrue("stuck on ${engine.step.id}", engine.canGoNext)
            engine.onNext()
        }
        assertTrue(events.any { it is JourneyEvent.JourneyCompleted })
    }
}
