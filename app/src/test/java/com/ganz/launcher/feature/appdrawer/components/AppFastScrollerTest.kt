package com.ganz.launcher.feature.appdrawer.components

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class AppFastScrollerTest {

    private val alphabet = listOf("#") + ('A'..'Z').map { it.toString() }

    @Test
    fun resolveLetterAtY_mapsTopMiddleBottomAndOutOfBoundsCleanly() {
        assertNull(resolveLetterAtY(10f, 0, alphabet))
        assertEquals("#", resolveLetterAtY(-20f, 270, alphabet))
        assertEquals("#", resolveLetterAtY(0f, 270, alphabet))
        assertEquals("A", resolveLetterAtY(15f, 270, alphabet))
        assertEquals("M", resolveLetterAtY(135f, 270, alphabet))
        assertEquals("Z", resolveLetterAtY(269f, 270, alphabet))
        assertEquals("Z", resolveLetterAtY(500f, 270, alphabet))
    }

    @Test
    fun resolveAlphabetTargetIndex_usesExactMatchAndNearestFallback() {
        val letterIndexMap = mapOf(
            "#" to 0,
            "A" to 0,
            "C" to 5,
            "M" to 12,
            "W" to 20
        )

        assertEquals(0, resolveAlphabetTargetIndex("#", alphabet, letterIndexMap, itemCount = 25))
        assertEquals(5, resolveAlphabetTargetIndex("C", alphabet, letterIndexMap, itemCount = 25))
        // Letter without apps falls back to nearest preceding letter
        assertEquals(5, resolveAlphabetTargetIndex("D", alphabet, letterIndexMap, itemCount = 25))
        assertEquals(12, resolveAlphabetTargetIndex("Q", alphabet, letterIndexMap, itemCount = 25))
        assertEquals(20, resolveAlphabetTargetIndex("Z", alphabet, letterIndexMap, itemCount = 25))
        assertEquals(-1, resolveAlphabetTargetIndex("A", alphabet, letterIndexMap, itemCount = 0))
    }
}
