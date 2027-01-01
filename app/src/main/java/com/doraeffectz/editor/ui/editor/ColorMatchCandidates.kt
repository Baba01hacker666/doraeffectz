package com.doraeffectz.editor.ui.editor

import com.doraeffectz.editor.model.Track
import com.doraeffectz.editor.model.TrackType

/**
 * One reference clip offered in the color-match picker.
 *
 * [name] is the clip's stored display name when it has one; otherwise the UI
 * falls back to a numbered label so the control always has readable text.
 */
data class ColorMatchCandidate(
    val clipId: String,
    val name: String?,
)

internal const val MAX_COLOR_MATCH_CANDIDATES = 8

/**
 * Reference clips a selected clip can be matched against.
 *
 * Only visible video/overlay tracks can supply a frame for [ColorMatchEngine],
 * the selected clip is excluded so a clip cannot match itself, and duplicates
 * are dropped in timeline order. The list is bounded so a long timeline cannot
 * blow up the picker.
 */
internal fun colorMatchCandidates(
    tracks: List<Track>,
    selectedClipId: String?,
    limit: Int = MAX_COLOR_MATCH_CANDIDATES,
): List<ColorMatchCandidate> {
    if (limit <= 0) return emptyList()
    val seen = mutableSetOf<String>()
    val candidates = mutableListOf<ColorMatchCandidate>()
    for (track in tracks.sortedBy { it.index }) {
        if (track.type != TrackType.VIDEO && track.type != TrackType.OVERLAY) continue
        if (!track.isVisible) continue
        for (clip in track.clips.sortedBy { it.timelineStartMs }) {
            if (clip.id == selectedClipId) continue
            if (clip.durationMs <= 0L) continue
            if (!seen.add(clip.id)) continue
            candidates += ColorMatchCandidate(
                clipId = clip.id,
                name = clip.name?.trim()?.takeIf { it.isNotEmpty() },
            )
            if (candidates.size >= limit) return candidates
        }
    }
    return candidates
}
