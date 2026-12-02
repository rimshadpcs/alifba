package com.alifba.alifba.presenation.activities.journey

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
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/**
 * Reads the real content files the way the app reads their Firestore documents, so that a field
 * the app can't read is caught here and not on a child's phone as "This journey isn't ready yet."
 * Only journeys whose files are complete in themselves (no shared stops) are read.
 */
class JourneyContentTest {
    private fun plain(e: JsonElement): Any? = when (e) {
        is JsonNull -> null
        is JsonObject -> e.mapValues { plain(it.value) }
        is JsonArray -> e.map { plain(it) }
        is JsonPrimitive -> if (e.isString) e.content else e.booleanOrNull ?: e.longOrNull ?: e.doubleOrNull
    }

    private fun load(path: String): Journey? {
        val file = listOf(File("../content/activities/$path"), File("content/activities/$path")).first { it.exists() }
        @Suppress("UNCHECKED_CAST")
        val data = plain(Json.parseToJsonElement(file.readText())) as Map<String, Any?>
        return Journey.fromFirestore(file.nameWithoutExtension, data)
    }

    @Test
    fun `every chapter of the Prophets' trail and the Seerah river can be read and played from the start`() {
        val files = mapOf("prophets/prophets-1.json" to 5, "prophets/prophets-2.json" to 6, "prophets/prophets-3.json" to 7, "prophets/prophets-4.json" to 7, "seerah/seerah.json" to 14)
        files.forEach { (path, stops) ->
            val journey = load(path)
            assertNotNull("$path can't be read", journey)
            assertEquals("$path stops", stops, journey!!.stops.size)
            assertTrue("$path has a step the app doesn't know", journey.stops.all { stop -> stop.steps.none { it is JourneyStep.NotBuilt } })
            // The engine starts, and can show its first dialog
            val engine = JourneyEngine(journey, JourneyProgress()) { }
            assertTrue("$path says nothing at the start", engine.dialog.text.isNotEmpty())
        }
    }
}
