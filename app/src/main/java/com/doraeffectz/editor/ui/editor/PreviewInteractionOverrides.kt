package com.doraeffectz.editor.ui.editor

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

/**
 * Per-gesture transform overrides for direct manipulation in the preview.
 *
 * The gesture loop can emit transforms at display refresh rate. Writing every
 * event into the view model's state flow recomposes the entire editor (preview,
 * timeline, sheets), which reads as laggy dragging. These overrides are read
 * inside `graphicsLayer` / draw lambdas so the dragged item follows the finger
 * without recomposition, then the final transform commits once on pointer up.
 */
internal data class PreviewClipTransformOverride(
    val id: String,
    val positionX: Float,
    val positionY: Float,
    val scaleX: Float,
    val scaleY: Float,
    val rotation: Float,
)

internal data class PreviewImageTransformOverride(
    val id: String,
    val positionX: Float,
    val positionY: Float,
    val scale: Float,
    val rotation: Float,
)

internal data class PreviewTextTransformOverride(
    val id: String,
    val positionX: Float,
    val positionY: Float,
    val scaleX: Float,
    val scaleY: Float,
    val rotation: Float,
)

internal class PreviewDragOverrides {
    var clip by mutableStateOf<PreviewClipTransformOverride?>(null)
    var image by mutableStateOf<PreviewImageTransformOverride?>(null)
    var text by mutableStateOf<PreviewTextTransformOverride?>(null)

    fun clearAll() {
        clip = null
        image = null
        text = null
    }
}

internal fun PreviewDragOverrides.matches(overlay: com.doraeffectz.editor.model.TextOverlay): Boolean {
    val o = text ?: return false
    return o.id == overlay.id &&
        o.positionX == overlay.positionX &&
        o.positionY == overlay.positionY &&
        o.scaleX == overlay.scaleX &&
        o.scaleY == overlay.scaleY &&
        o.rotation == overlay.rotation
}

internal fun PreviewDragOverrides.matches(overlay: com.doraeffectz.editor.model.ImageOverlay): Boolean {
    val o = image ?: return false
    return o.id == overlay.id &&
        o.positionX == overlay.positionX &&
        o.positionY == overlay.positionY &&
        o.scale == overlay.scale &&
        o.rotation == overlay.rotation
}

internal fun PreviewDragOverrides.matches(clip: com.doraeffectz.editor.model.Clip): Boolean {
    val o = this.clip ?: return false
    return o.id == clip.id &&
        o.positionX == clip.positionX &&
        o.positionY == clip.positionY &&
        o.scaleX == clip.scaleX &&
        o.scaleY == clip.scaleY &&
        o.rotation == clip.rotation
}
