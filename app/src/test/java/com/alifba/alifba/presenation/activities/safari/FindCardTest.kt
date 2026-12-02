package com.alifba.alifba.presenation.activities.safari

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class FindCardTest {
    @Test
    fun `each line's share of the clip follows its length, and the last ends the clip`() {
        val ends = lineEnds(listOf("A short one.", "A much longer sentence that takes the voice a good while to read out loud."))
        assertEquals(2, ends.size)
        assertEquals(1f, ends.last(), 0.0001f)
        // The short line is read first and quickly
        assertTrue(ends.first() < 0.35f)
    }

    @Test
    fun `no lines, no shares`() {
        assertTrue(lineEnds(emptyList()).isEmpty())
    }
}
