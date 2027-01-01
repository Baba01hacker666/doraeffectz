package com.doraeffectz.editor.ui.editor

import com.doraeffectz.editor.engine.captionTrackIds
import com.doraeffectz.editor.engine.normalizeSubtitleTracks
import com.doraeffectz.editor.engine.resolveSubtitleTrack
import com.doraeffectz.editor.model.DEFAULT_SUBTITLE_TRACK_ID
import com.doraeffectz.editor.model.SubtitleTrack
import com.doraeffectz.editor.model.Track

internal val DEFAULT_SUBTITLE_TRACKS = listOf(SubtitleTrack(id = DEFAULT_SUBTITLE_TRACK_ID, name = "", isDefault = true))

/**
 * These subtitle tracks, made well formed against the captions on [tracks], with the
 * active track kept when it still exists and moved to the default track otherwise.
 */
internal fun EditorCaptionState.withSubtitleTracks(
    subtitleTracks: List<SubtitleTrack>,
    tracks: List<Track>,
): EditorCaptionState {
    val normalized = normalizeSubtitleTracks(subtitleTracks, tracks.captionTrackIds())
    val active = normalized.resolveSubtitleTrack(activeSubtitleTrackId)?.id ?: DEFAULT_SUBTITLE_TRACK_ID
    return copy(subtitleTracks = normalized, activeSubtitleTrackId = active)
}
