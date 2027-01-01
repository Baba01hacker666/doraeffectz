package com.doraeffectz.editor.ui.editor

import com.doraeffectz.editor.ui.theme.DoraeffectzAccents
import androidx.compose.ui.graphics.Color
import com.doraeffectz.editor.model.TrackType

internal fun trackAccentColor(trackType: TrackType): Color = when (trackType) {
    TrackType.VIDEO -> DoraeffectzAccents.Blue
    TrackType.AUDIO -> DoraeffectzAccents.Green
    TrackType.OVERLAY -> DoraeffectzAccents.Peach
    TrackType.TEXT -> DoraeffectzAccents.Mauve
    TrackType.ADJUSTMENT -> DoraeffectzAccents.Yellow
}
