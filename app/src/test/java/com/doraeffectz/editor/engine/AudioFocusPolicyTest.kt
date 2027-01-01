package com.doraeffectz.editor.engine

import android.media.AudioAttributes
import android.media.AudioManager
import androidx.media3.common.C
import org.junit.Assert.assertEquals
import org.junit.Test

class AudioFocusPolicyTest {

    @Test
    fun previewPlayback_usesMediaMovieAttributes() {
        val attributes = DoraeffectzAudioFocusPolicy.buildPreviewAttributes()

        assertEquals(C.USAGE_MEDIA, DoraeffectzAudioFocusPolicy.PREVIEW_USAGE)
        assertEquals(C.AUDIO_CONTENT_TYPE_MOVIE, DoraeffectzAudioFocusPolicy.PREVIEW_CONTENT_TYPE)
        assertEquals(C.USAGE_MEDIA, attributes.usage)
        assertEquals(C.AUDIO_CONTENT_TYPE_MOVIE, attributes.contentType)
    }

    @Test
    fun ttsPreview_usesTransientDuckFocus() {
        assertEquals(
            AudioManager.AUDIOFOCUS_GAIN_TRANSIENT_MAY_DUCK,
            DoraeffectzAudioFocusPolicy.TTS_PREVIEW_FOCUS_GAIN,
        )
        assertEquals(
            AudioAttributes.USAGE_ASSISTANCE_ACCESSIBILITY,
            DoraeffectzAudioFocusPolicy.TTS_PREVIEW_USAGE,
        )
        assertEquals(
            AudioAttributes.CONTENT_TYPE_SPEECH,
            DoraeffectzAudioFocusPolicy.TTS_PREVIEW_CONTENT_TYPE,
        )
    }

    @Test
    fun voiceover_usesExclusiveTransientFocus() {
        assertEquals(
            AudioManager.AUDIOFOCUS_GAIN_TRANSIENT_EXCLUSIVE,
            DoraeffectzAudioFocusPolicy.VOICEOVER_FOCUS_GAIN,
        )
        assertEquals(
            AudioAttributes.USAGE_VOICE_COMMUNICATION,
            DoraeffectzAudioFocusPolicy.VOICEOVER_USAGE,
        )
        assertEquals(
            AudioAttributes.CONTENT_TYPE_SPEECH,
            DoraeffectzAudioFocusPolicy.VOICEOVER_CONTENT_TYPE,
        )
    }
}
