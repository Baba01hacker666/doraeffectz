package com.doraeffectz.editor.engine

import java.io.File
import org.junit.Assert.assertTrue
import org.junit.Test

class PreviewPlayerPreparedGuardTest {

    @Test
    fun transportAndScrubCallsWaitForAPreparedComposition() {
        val source = locate("app/src/main/java/com/doraeffectz/editor/engine/VideoEngine.kt").readText()

        assertTrue(source.contains("private var previewCompositionPrepared = false"))

        val setScrubbing = source
            .substringAfter("fun setScrubbingMode(enabled: Boolean) {")
            .substringBefore("\n    }")
        assertTrue(setScrubbing.contains("if (previewCompositionPrepared)"))
        assertTrue(setScrubbing.contains("setScrubbingModeEnabled(enabled)"))

        val seekTo = source
            .substringAfter("fun seekTo(positionMs: Long) {")
            .substringBefore("\n    }")
        assertTrue(seekTo.contains("if (!previewCompositionPrepared) return"))
        assertTrue(
            seekTo.indexOf("if (!previewCompositionPrepared) return") <
                seekTo.indexOf("player?.seekTo")
        )

        assertTrue(
            source.contains(
                "fun playFromTimelinePosition(positionMs: Long, restartSession: Boolean = false) {\n" +
                    "        if (!previewCompositionPrepared) return"
            )
        )
        assertTrue(
            source.contains("fun play() {\n        if (!previewCompositionPrepared) return")
        )
        assertTrue(
            source.contains("fun pause() {\n        if (!previewCompositionPrepared) return")
        )
    }

    @Test
    fun prepareTimelineMarksCompositionReadyOnlyAfterSetComposition() {
        val source = locate("app/src/main/java/com/doraeffectz/editor/engine/VideoEngine.kt").readText()
        val prepare = source.substringAfter("fun prepareTimeline(").substringBefore("fun seekTo(")

        val resetIndex = prepare.indexOf("previewCompositionPrepared = false\n        p.setComposition")
        val readyIndex = prepare.indexOf("previewCompositionPrepared = true")
        assertTrue("prepareTimeline must reset prepared state before setComposition", resetIndex >= 0)
        assertTrue("prepareTimeline must mark prepared after setComposition", readyIndex > resetIndex)
        assertTrue(
            "scrubbing mode must be reapplied once a fresh composition is ready",
            prepare.indexOf("p.setScrubbingModeEnabled(true)") > readyIndex
        )
    }

    private fun locate(relative: String): File {
        var current = File(requireNotNull(System.getProperty("user.dir"))).absoluteFile
        repeat(8) {
            val candidate = File(current, relative)
            if (candidate.isFile) return candidate
            current = current.parentFile ?: return@repeat
        }
        error("Could not locate $relative")
    }
}
