package com.doraeffectz.editor.ui.projects

import com.doraeffectz.editor.model.Track
import com.doraeffectz.editor.model.TrackType
import com.doraeffectz.editor.ui.editor.ensureEditorTracks
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ProjectTemplatesTest {

    @Test
    fun slideshowOpensWithOnlyTheCollapsedTextLane() {
        // #54: photos dropped into Slideshow shouldn't come with a text row to delete.
        val slideshow = projectTemplates.single { it.id == "slideshow" }
        assertFalse(TrackType.TEXT in slideshow.tracks)

        val created = slideshow.tracks.mapIndexed { index, type -> Track(type = type, index = index) }
        val textLanes = ensureEditorTracks(created).filter { it.type == TrackType.TEXT }

        assertEquals(1, textLanes.size)
        assertTrue(textLanes.single().isCollapsed)
    }
}
