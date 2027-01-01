package com.doraeffectz.editor

import android.net.FakeUri
import com.doraeffectz.editor.engine.DrawingExportPolicy
import com.doraeffectz.editor.engine.ExportResumePolicy
import com.doraeffectz.editor.engine.Media3TrimOptimizationPolicy
import com.doraeffectz.editor.engine.TrimEdgePlanner
import com.doraeffectz.editor.model.Clip
import com.doraeffectz.editor.model.DrawingPath
import com.doraeffectz.editor.model.ExportConfig
import com.doraeffectz.editor.model.TimelineMarker
import com.doraeffectz.editor.model.Track
import com.doraeffectz.editor.model.TrackType
import com.doraeffectz.editor.ui.editor.MAX_COLOR_MATCH_CANDIDATES
import com.doraeffectz.editor.ui.editor.MarkerNavigation
import com.doraeffectz.editor.ui.editor.colorMatchCandidates
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Headless functional checks for editing flows that do not need a device.
 *
 * Each test exercises the pure policy/selection layer behind a reachable UI
 * feature (color-match picker, marker navigation, freehand drawing export,
 * export fast-path gating) so regressions fail in the fast JVM lane.
 */
class HeadlessFeatureFlowTest {

    @Test
    fun colorMatchCandidatesIncludeOnlyOtherVisibleVisualClipsInTimelineOrder() {
        val selected = clip("selected", start = 0L, name = "Target")
        val tracks = listOf(
            Track(type = TrackType.AUDIO, index = 0, clips = listOf(clip("audio", name = "Music"))),
            Track(
                type = TrackType.VIDEO,
                index = 1,
                clips = listOf(
                    selected,
                    clip("second", start = 2_000L, name = "  Second clip  "),
                    clip("zero", start = 500L, duration = 0L, name = "Zero length"),
                ),
            ),
            Track(
                type = TrackType.OVERLAY,
                index = 2,
                isVisible = false,
                clips = listOf(clip("hidden", name = "Hidden")),
            ),
            Track(
                type = TrackType.OVERLAY,
                index = 3,
                clips = listOf(
                    clip("second", name = "Duplicate wins first"),
                    clip("third", start = 1_000L, name = "   "),
                ),
            ),
        )

        val candidates = colorMatchCandidates(tracks, selected.id)

        assertEquals(listOf("second", "third"), candidates.map { it.clipId })
        assertEquals("Second clip", candidates[0].name)
        assertNull(candidates[1].name)
    }

    @Test
    fun colorMatchCandidatesRespectRequestedLimit() {
        val clips = (0 until 12).map { index ->
            clip("clip-$index", start = index * 1_000L, name = "Clip $index")
        }
        val tracks = listOf(Track(type = TrackType.VIDEO, index = 0, clips = clips))

        assertEquals(4, colorMatchCandidates(tracks, selectedClipId = null, limit = 4).size)
        assertEquals(MAX_COLOR_MATCH_CANDIDATES, colorMatchCandidates(tracks, selectedClipId = null).size)
        assertTrue(colorMatchCandidates(tracks, selectedClipId = null, limit = 0).isEmpty())
    }

    @Test
    fun markerNavigationSkipsCurrentPositionAndHandlesUnsortedMarkers() {
        val markers = listOf(
            TimelineMarker(timeMs = 3_000L, label = "c"),
            TimelineMarker(timeMs = 1_000L, label = "a"),
            TimelineMarker(timeMs = 2_000L, label = "b"),
        )

        assertEquals(1_000L, MarkerNavigation.nextMarker(markers, 0L)?.timeMs)
        assertEquals(1_000L, MarkerNavigation.nextMarker(markers, 940L)?.timeMs)
        assertEquals(2_000L, MarkerNavigation.nextMarker(markers, 955L)?.timeMs)
        assertEquals(3_000L, MarkerNavigation.previousMarker(markers, 4_000L)?.timeMs)
        assertEquals(1_000L, MarkerNavigation.previousMarker(markers, 2_050L)?.timeMs)
        assertEquals(2_000L, MarkerNavigation.previousMarker(markers, 2_060L)?.timeMs)
        assertNull(MarkerNavigation.nextMarker(emptyList(), 0L))
        assertNull(MarkerNavigation.previousMarker(markers, 500L))
    }

    @Test
    fun drawingExportPolicyScalesCanvasPixelsIntoOutputFrame() {
        val path = DrawingPath(
            points = listOf(
                0f to 0f,
                100f to 50f,
                Float.NaN to 10f,
                200f to 100f,
            ),
            color = 0xFFFF0000,
            strokeWidth = 4f,
            canvasWidth = 200f,
            canvasHeight = 100f,
        )

        assertEquals(
            listOf(0f to 0f, 500f to 250f, 1000f to 500f),
            DrawingExportPolicy.scaledPoints(path, outputWidth = 1000, outputHeight = 500),
        )
        assertEquals(20f, DrawingExportPolicy.scaledStrokeWidth(path, outputWidth = 1000), 0.001f)
    }

    @Test
    fun drawingExportPolicyFallsBackForLegacyPathsAndDerivesMissingHeight() {
        val legacy = DrawingPath(
            points = listOf(540f to 303.75f),
            color = 0xFFFFFFFF,
            strokeWidth = 4f,
        )
        assertEquals(
            DrawingExportPolicy.DEFAULT_REFERENCE_CANVAS_WIDTH to
                DrawingExportPolicy.DEFAULT_REFERENCE_CANVAS_HEIGHT,
            DrawingExportPolicy.canvasSize(legacy),
        )

        val widthOnly = DrawingPath(
            points = emptyList(),
            color = 0xFFFFFFFF,
            strokeWidth = 0f,
            canvasWidth = 400f,
        )
        assertEquals(400f to 225f, DrawingExportPolicy.canvasSize(widthOnly))
        assertEquals(4f, DrawingExportPolicy.scaledStrokeWidth(widthOnly, outputWidth = 400), 0.001f)
    }

    @Test
    fun drawingPathsDisableStreamCopyTrimAndResumeFastPaths() {
        val clip = clip("video", start = 0L, name = "Video")
        val tracks = listOf(Track(type = TrackType.VIDEO, index = 0, clips = listOf(clip)))

        assertTrue(TrimEdgePlanner.fastCopyAllowed(ExportConfig(), 0, 0, resumeRequested = false))
        assertFalse(
            TrimEdgePlanner.fastCopyAllowed(
                ExportConfig(), 0, 0, resumeRequested = false, drawingPathCount = 1,
            )
        )
        assertTrue(ExportResumePolicy.evaluate(tracks = tracks, config = ExportConfig()).eligible)
        assertEquals(
            ExportResumePolicy.Reason.OVERLAYS_OR_AUTOMATION,
            ExportResumePolicy.evaluate(
                tracks = tracks,
                config = ExportConfig(),
                drawingPathCount = 1,
            ).reason,
        )
        assertFalse(
            Media3TrimOptimizationPolicy.evaluate(
                tracks = tracks,
                config = ExportConfig(),
                inputMimeType = "video/mp4",
                drawingPathCount = 1,
            ).eligible
        )
    }

    private fun clip(
        id: String,
        start: Long = 0L,
        duration: Long = 1_000L,
        name: String? = null,
    ) = Clip(
        id = id,
        sourceUri = FakeUri,
        sourceDurationMs = duration,
        trimStartMs = 0L,
        trimEndMs = duration,
        timelineStartMs = start,
        name = name,
    )
}
