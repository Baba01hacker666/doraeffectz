package com.doraeffectz.editor.engine

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class AccentColorHexTest {

    @Test
    fun normalizesValidSixDigitColors() {
        assertEquals("#4C8DFF", AccentColorHex.normalize("4c8dff"))
        assertEquals("#4C8DFF", AccentColorHex.normalize(" #4C8DFF "))
        assertEquals("#000000", AccentColorHex.normalize("#000000"))
        assertEquals("#FFFFFF", AccentColorHex.normalize("ffffff"))
    }

    @Test
    fun rejectsMalformedColors() {
        listOf("", "#", "12345", "1234567", "#GGGGGG", "#4C8D-F", "blue", "0x4C8DFF").forEach { input ->
            assertNull("Should reject: $input", AccentColorHex.normalize(input))
        }
    }

    @Test
    fun storageValueClearsInvalidInputAndCanonicalizesValidInput() {
        assertEquals("", AccentColorHex.storageValue("not-a-color"))
        assertEquals("", AccentColorHex.storageValue("   "))
        assertEquals("#4C8DFF", AccentColorHex.storageValue("4c8dff"))
        assertTrue(AccentColorHex.isBlankOrValid(""))
        assertTrue(AccentColorHex.isBlankOrValid("#4c8dff"))
        assertFalse(AccentColorHex.isBlankOrValid("#12"))
    }
}
