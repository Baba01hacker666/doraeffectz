package com.doraeffectz.editor.engine

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class AgentCommandParserTest {

    @Test
    fun parsesSpeedCommandsIncludingPercentAndSuffix() {
        assertEquals(AgentCommandParseResult.Success(AgentAction.SetSpeed(1.5f)), AgentCommandParser.parse("speed 1.5"))
        assertEquals(AgentCommandParseResult.Success(AgentAction.SetSpeed(2f)), AgentCommandParser.parse("  SPEED 2x "))
        assertEquals(AgentCommandParseResult.Success(AgentAction.SetSpeed(0.5f)), AgentCommandParser.parse("speed 50%"))
        assertEquals(AgentCommandParseResult.Success(AgentAction.SetSpeed(0.1f)), AgentCommandParser.parse("speed 0.1"))
        assertEquals(AgentCommandParseResult.Success(AgentAction.SetSpeed(100f)), AgentCommandParser.parse("speed 100"))
        assertFailure(AgentCommandFailure.INVALID_ARGUMENT, "speed 0")
        assertFailure(AgentCommandFailure.INVALID_ARGUMENT, "speed -1")
        assertFailure(AgentCommandFailure.INVALID_ARGUMENT, "speed 101")
        assertFailure(AgentCommandFailure.INVALID_ARGUMENT, "speed abc")
        assertFailure(AgentCommandFailure.MISSING_ARGUMENT, "speed")
    }

    @Test
    fun parsesVolumeCommandsWithBounds() {
        assertEquals(AgentCommandParseResult.Success(AgentAction.SetVolume(0.8f)), AgentCommandParser.parse("volume 80%"))
        assertEquals(AgentCommandParseResult.Success(AgentAction.SetVolume(1.25f)), AgentCommandParser.parse("vol 1.25"))
        assertEquals(AgentCommandParseResult.Success(AgentAction.SetVolume(0f)), AgentCommandParser.parse("volume 0"))
        assertEquals(AgentCommandParseResult.Success(AgentAction.SetVolume(2f)), AgentCommandParser.parse("volume 2"))
        assertFailure(AgentCommandFailure.INVALID_ARGUMENT, "volume 201%")
        assertFailure(AgentCommandFailure.INVALID_ARGUMENT, "volume -0.1")
        assertFailure(AgentCommandFailure.MISSING_ARGUMENT, "volume")
    }

    @Test
    fun parsesFadeDurations() {
        assertEquals(AgentCommandParseResult.Success(AgentAction.SetFadeIn(500)), AgentCommandParser.parse("fadein 500ms"))
        assertEquals(AgentCommandParseResult.Success(AgentAction.SetFadeIn(1_500)), AgentCommandParser.parse("fade-in 1.5s"))
        assertEquals(AgentCommandParseResult.Success(AgentAction.SetFadeOut(60_000)), AgentCommandParser.parse("fadeout 1m"))
        assertEquals(AgentCommandParseResult.Success(AgentAction.SetFadeOut(250)), AgentCommandParser.parse("fade-out 250"))
        assertFailure(AgentCommandFailure.INVALID_ARGUMENT, "fadein 2m")
        assertFailure(AgentCommandFailure.INVALID_ARGUMENT, "fadein 1.0005s")
        assertFailure(AgentCommandFailure.INVALID_ARGUMENT, "fadeout -5")
        assertFailure(AgentCommandFailure.MISSING_ARGUMENT, "fadein")
    }

    @Test
    fun parsesTrimRangesAndEdges() {
        assertEquals(AgentCommandParseResult.Success(AgentAction.Trim(0, 5_000)), AgentCommandParser.parse("trim 0-5000ms"))
        assertEquals(AgentCommandParseResult.Success(AgentAction.Trim(1_000, 2_500)), AgentCommandParser.parse("trim 1s-2.5s"))
        assertEquals(AgentCommandParseResult.Success(AgentAction.Trim(500, null)), AgentCommandParser.parse("trim start 500ms"))
        assertEquals(AgentCommandParseResult.Success(AgentAction.Trim(null, 2_000)), AgentCommandParser.parse("trim out 2s"))
        assertFailure(AgentCommandFailure.INVALID_ARGUMENT, "trim 100-100")
        assertFailure(AgentCommandFailure.INVALID_ARGUMENT, "trim 200-100")
        assertFailure(AgentCommandFailure.INVALID_ARGUMENT, "trim middle 100")
        assertFailure(AgentCommandFailure.MISSING_ARGUMENT, "trim")
    }

    @Test
    fun parsesMarkersAndClipActions() {
        assertEquals(
            AgentCommandParseResult.Success(AgentAction.AddMarker("Intro hook")),
            AgentCommandParser.parse("marker Intro hook"),
        )
        assertEquals(AgentCommandParseResult.Success(AgentAction.Split), AgentCommandParser.parse("split"))
        assertEquals(AgentCommandParseResult.Success(AgentAction.Duplicate), AgentCommandParser.parse("dup"))
        assertEquals(AgentCommandParseResult.Success(AgentAction.Delete), AgentCommandParser.parse("remove"))
        assertFailure(AgentCommandFailure.INVALID_ARGUMENT, "split now")
        assertFailure(AgentCommandFailure.MISSING_ARGUMENT, "marker")
        assertFailure(AgentCommandFailure.INVALID_ARGUMENT, "marker " + "x".repeat(81))
    }

    @Test
    fun rejectsUnknownEmptyAndOversizedInputs() {
        assertFailure(AgentCommandFailure.EMPTY, "   ")
        assertFailure(AgentCommandFailure.UNKNOWN_COMMAND, "explode timeline")
        assertFailure(AgentCommandFailure.INVALID_ARGUMENT, "speed 1 2")
        assertFailure(AgentCommandFailure.INVALID_ARGUMENT, "trim 0-999999999999")
        assertNull(AgentCommandParser.parseDurationMs("abc"))
        assertNull(AgentCommandParser.parseDurationMs("NaN"))
        assertTrue(AgentCommandParser.syntaxHints().isNotEmpty())
    }

    @Test
    fun parsesBatchScriptsInOrder() {
        val results = AgentCommandParser.parseBatch("speed 1.2\nmarker Cut; volume 75%")
        assertEquals(
            listOf(
                AgentCommandParseResult.Success(AgentAction.SetSpeed(1.2f)),
                AgentCommandParseResult.Success(AgentAction.AddMarker("Cut")),
                AgentCommandParseResult.Success(AgentAction.SetVolume(0.75f)),
            ),
            results,
        )
        assertTrue(AgentCommandParser.parseBatch("\n ; \n").isEmpty())
    }

    private fun assertFailure(expected: AgentCommandFailure, input: String) {
        val result = AgentCommandParser.parse(input)
        assertTrue("Expected failure for '$input', got $result", result is AgentCommandParseResult.Failure)
        assertEquals(expected, (result as AgentCommandParseResult.Failure).reason)
    }
}
