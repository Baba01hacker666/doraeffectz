package com.doraeffectz.editor.ui.editor

import com.doraeffectz.editor.model.TimelineMarker

/**
 * Pure marker navigation helpers shared by the editor view model and the
 * marker panel buttons. Keeps sorting/tolerance rules out of UI code.
 */
internal object MarkerNavigation {
    /** Ignore markers sitting within this window of the playhead so repeat taps advance. */
    const val SAME_POSITION_TOLERANCE_MS = 50L

    fun nextMarker(markers: List<TimelineMarker>, currentMs: Long): TimelineMarker? =
        markers
            .asSequence()
            .filter { it.timeMs > currentMs + SAME_POSITION_TOLERANCE_MS }
            .minByOrNull { it.timeMs }

    fun previousMarker(markers: List<TimelineMarker>, currentMs: Long): TimelineMarker? =
        markers
            .asSequence()
            .filter { it.timeMs < currentMs - SAME_POSITION_TOLERANCE_MS }
            .maxByOrNull { it.timeMs }
}
