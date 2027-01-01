package com.doraeffectz.editor.ui.editor

import android.net.Uri
import com.doraeffectz.editor.engine.ColorRenderPlanner
import com.doraeffectz.editor.model.Clip
import com.doraeffectz.editor.model.SourceColorMetadata
import com.doraeffectz.editor.model.Track
import com.doraeffectz.editor.model.TrackType
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class AudioProbeClipsTest {

    private fun clip(id: String, uri: String, mimeType: String? = null) = Clip(
        id = id,
        sourceUri = Uri.parse(uri),
        timelineStartMs = 0L,
        sourceDurationMs = 1_000L,
        trimEndMs = 1_000L,
        sourceColorMetadata = SourceColorMetadata(mimeType = mimeType, inspectedAtMs = if (mimeType != null) 1L else 0L),
    )

    @Test
    fun photosAreLeftOutBeforeAnyExtractorOpens() {
        val video = clip("video", "file:///clip.mp4")
        val photoByName = clip("photo-name", "file:///holiday.jpg")
        val photoByType = clip("photo-type", "content://media/external/images/media/42", mimeType = "image/jpeg")
        val tracks = listOf(
            Track(type = TrackType.VIDEO, index = 0, clips = listOf(photoByName, video, photoByType)),
        )

        val probed = audioProbeClips(tracks, ColorRenderPlanner::looksLikeStill)

        assertEquals(listOf("video"), probed.map { it.id })
    }
}
