package com.doraeffectz.editor.ui.editor

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.unit.dp
import com.doraeffectz.editor.model.Clip
import com.doraeffectz.editor.model.ImageOverlay
import com.doraeffectz.editor.model.TextOverlay
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin

/**
 * Bounds and fallbacks shared by preview direct-manipulation geometry.
 *
 * Keeping these in one place prevents the gesture layer and the view model
 * update path from drifting apart on clamp limits or fallback sizes.
 */
internal object PreviewManipulationBounds {
    const val CLIP_WIDTH_FRACTION = 0.6f
    const val CLIP_HEIGHT_FRACTION = 0.6f
    const val CLIP_POSITION_RANGE = 1f
    const val CLIP_SCALE_MIN = 0.1f
    const val CLIP_SCALE_MAX = 5f
    const val CLIP_ROTATION_LIMIT = 3600f

    const val IMAGE_POSITION_RANGE = 5f
    const val IMAGE_SCALE_MIN = 0.01f
    const val IMAGE_SCALE_MAX = 2f
    const val IMAGE_DEFAULT_SCALE = 0.3f
    const val IMAGE_FALLBACK_HEIGHT_RATIO = 0.75f

    const val TEXT_POSITION_MIN = 0f
    const val TEXT_POSITION_MAX = 1f
    const val TEXT_DEFAULT_POSITION = 0.5f
    const val TEXT_SCALE_MIN = 0.1f
    const val TEXT_SCALE_MAX = 10f
    const val TEXT_FALLBACK_WIDTH_FRACTION = 0.35f
    const val TEXT_FALLBACK_HEIGHT_FRACTION = 0.12f

    const val ROTATION_LIMIT = 3600f
    const val CLIP_SCALE_DRAG_GAIN = 2f
    const val FULL_TURN_DEGREES = 360f
    const val HALF_TURN_DEGREES = 180f

    const val ANCHOR_MIN = 0f
    const val ANCHOR_MAX = 1f
    const val CLIP_ACCESSIBILITY_PAN_DELTA = 0.05f
    const val CLIP_ACCESSIBILITY_SCALE_STEP = 0.1f
    const val CLIP_ACCESSIBILITY_ROTATION_STEP = 5f

    val HANDLE_RADIUS = 8.dp
    val ROTATE_HANDLE_DISTANCE = 32.dp
    val OVERLAY_HIT_PADDING = 6.dp
    val ANGLE_EPSILON_DISTANCE = 2.dp
    const val HANDLE_HIT_RADIUS_FACTOR = 3f
}

internal sealed interface PreviewOverlaySelection {
    val id: String

    data class Image(override val id: String) : PreviewOverlaySelection
    data class Text(override val id: String) : PreviewOverlaySelection
}

internal data class ManipulableBox(
    val center: Offset,
    val width: Float,
    val height: Float,
    val rotation: Float,
) {
    val halfWidth: Float get() = width / 2f
    val halfHeight: Float get() = height / 2f

    fun toFrame(localX: Float, localY: Float): Offset {
        val radians = rotation * (PI / 180.0)
        val c = cos(radians).toFloat()
        val s = sin(radians).toFloat()
        return Offset(
            center.x + localX * c - localY * s,
            center.y + localX * s + localY * c,
        )
    }

    fun toLocal(point: Offset): Offset {
        val radians = rotation * (PI / 180.0)
        val c = cos(radians).toFloat()
        val s = sin(radians).toFloat()
        val dx = point.x - center.x
        val dy = point.y - center.y
        return Offset(dx * c + dy * s, -dx * s + dy * c)
    }

    fun corners(): List<Offset> = listOf(
        toFrame(-halfWidth, -halfHeight),
        toFrame(halfWidth, -halfHeight),
        toFrame(halfWidth, halfHeight),
        toFrame(-halfWidth, halfHeight),
    )

    fun containsPoint(point: Offset, padding: Float = 0f): Boolean {
        val local = toLocal(point)
        return abs(local.x) <= halfWidth + padding && abs(local.y) <= halfHeight + padding
    }

    fun rotateHandlePoint(distance: Float): Offset = toFrame(0f, -halfHeight - distance)
}

internal sealed interface PreviewManipulationTarget {
    val id: String
    val box: ManipulableBox

    data class ClipTarget(
        override val id: String,
        val clip: Clip,
        override val box: ManipulableBox,
    ) : PreviewManipulationTarget {
        /** Anchor handle position in frame coordinates: normalized inside the clip box. */
        val anchorPoint: Offset
            get() {
                val normalizedX = clip.anchorX.finitePreviewFloat(0.5f)
                    .coerceIn(PreviewManipulationBounds.ANCHOR_MIN, PreviewManipulationBounds.ANCHOR_MAX)
                val normalizedY = clip.anchorY.finitePreviewFloat(0.5f)
                    .coerceIn(PreviewManipulationBounds.ANCHOR_MIN, PreviewManipulationBounds.ANCHOR_MAX)
                return box.toFrame(
                    localX = -box.halfWidth + normalizedX * box.width,
                    localY = -box.halfHeight + normalizedY * box.height,
                )
            }
    }

    data class ImageTarget(
        override val id: String,
        val overlay: ImageOverlay,
        override val box: ManipulableBox,
    ) : PreviewManipulationTarget

    data class TextTarget(
        override val id: String,
        val overlay: TextOverlay,
        override val box: ManipulableBox,
    ) : PreviewManipulationTarget
}

internal data class PreviewManipulationSnapshot(
    val frameWidthPx: Float,
    val frameHeightPx: Float,
    val clipTarget: PreviewManipulationTarget.ClipTarget?,
    val clipSelected: Boolean,
    val selectedOverlay: PreviewOverlaySelection?,
    val imageTargets: List<PreviewManipulationTarget.ImageTarget>,
    val textTargets: List<PreviewManipulationTarget.TextTarget>,
    val onSelectClip: (String) -> Unit,
    val onSelectOverlay: (PreviewOverlaySelection?) -> Unit,
    val onClipTransformStarted: () -> Unit,
    val onClipTransformChanged: (String, Float, Float, Float, Float, Float) -> Unit,
    val onClipTransformEnded: () -> Unit,
    val onClipAnchorChanged: (Float, Float) -> Unit,
    val onImageTransform: (String, Float, Float, Float, Float) -> Unit,
    val onBeginImageAdjust: () -> Unit,
    val onEndImageAdjust: () -> Unit,
    val onTextTransform: (String, Float, Float, Float, Float, Float) -> Unit,
    val onBeginTextAdjust: () -> Unit,
    val onEndTextAdjust: () -> Unit,
)

internal enum class ManipulationHandle {
    NONE, MOVE, SCALE_TL, SCALE_TR, SCALE_BR, SCALE_BL, ROTATE, ANCHOR
}

internal data class PreviewResolvedTouch(
    val target: PreviewManipulationTarget?,
    val handle: ManipulationHandle,
)

internal data class PreviewTargetStartState(
    val positionX: Float,
    val positionY: Float,
    val scaleX: Float,
    val scaleY: Float,
    val scale: Float,
    val rotation: Float,
    val center: Offset,
)

internal fun Float.finitePreviewFloat(default: Float): Float = if (isFinite()) this else default

internal fun sanitizeFrameDimension(value: Float): Float =
    value.finitePreviewFloat(1f).coerceAtLeast(1f)

internal fun clipPreviewBox(
    clip: Clip,
    frameWidthPx: Float,
    frameHeightPx: Float,
): ManipulableBox {
    val width = sanitizeFrameDimension(frameWidthPx)
    val height = sanitizeFrameDimension(frameHeightPx)
    val scaleX = clip.scaleX.finitePreviewFloat(1f)
    val scaleY = clip.scaleY.finitePreviewFloat(1f)
    val positionX = clip.positionX.finitePreviewFloat(0f)
    val positionY = clip.positionY.finitePreviewFloat(0f)
    return ManipulableBox(
        center = Offset(
            width / 2f + positionX * width / 2f,
            height / 2f + positionY * height / 2f,
        ),
        width = width * PreviewManipulationBounds.CLIP_WIDTH_FRACTION * scaleX,
        height = height * PreviewManipulationBounds.CLIP_HEIGHT_FRACTION * scaleY,
        rotation = clip.rotation.finitePreviewFloat(0f),
    )
}

internal fun imagePreviewBox(
    overlay: ImageOverlay,
    measuredHeightPx: Float?,
    frameWidthPx: Float,
    frameHeightPx: Float,
): ManipulableBox {
    val width = sanitizeFrameDimension(frameWidthPx)
    val height = sanitizeFrameDimension(frameHeightPx)
    val scale = overlay.scale.finitePreviewFloat(PreviewManipulationBounds.IMAGE_DEFAULT_SCALE)
        .coerceIn(PreviewManipulationBounds.IMAGE_SCALE_MIN, PreviewManipulationBounds.IMAGE_SCALE_MAX)
    val boxWidth = width * scale
    val boxHeight = measuredHeightPx
        ?.takeIf { it.isFinite() && it > 0f }
        ?: (boxWidth * PreviewManipulationBounds.IMAGE_FALLBACK_HEIGHT_RATIO).coerceAtMost(height)
    val positionX = overlay.positionX.finitePreviewFloat(0f)
        .coerceIn(-PreviewManipulationBounds.IMAGE_POSITION_RANGE, PreviewManipulationBounds.IMAGE_POSITION_RANGE)
    val positionY = overlay.positionY.finitePreviewFloat(0f)
        .coerceIn(-PreviewManipulationBounds.IMAGE_POSITION_RANGE, PreviewManipulationBounds.IMAGE_POSITION_RANGE)
    return ManipulableBox(
        center = Offset(
            width / 2f + positionX * width / 2f,
            height / 2f + positionY * height / 2f,
        ),
        width = boxWidth,
        height = boxHeight,
        rotation = overlay.rotation.finitePreviewFloat(0f),
    )
}

internal fun textPreviewBox(
    overlay: TextOverlay,
    measuredSize: Size?,
    frameWidthPx: Float,
    frameHeightPx: Float,
): ManipulableBox {
    val width = sanitizeFrameDimension(frameWidthPx)
    val height = sanitizeFrameDimension(frameHeightPx)
    val positionX = overlay.positionX.finitePreviewFloat(PreviewManipulationBounds.TEXT_DEFAULT_POSITION)
        .coerceIn(PreviewManipulationBounds.TEXT_POSITION_MIN, PreviewManipulationBounds.TEXT_POSITION_MAX)
    val positionY = overlay.positionY.finitePreviewFloat(PreviewManipulationBounds.TEXT_DEFAULT_POSITION)
        .coerceIn(PreviewManipulationBounds.TEXT_POSITION_MIN, PreviewManipulationBounds.TEXT_POSITION_MAX)
    val scaleX = overlay.scaleX.finitePreviewFloat(1f)
        .coerceIn(PreviewManipulationBounds.TEXT_SCALE_MIN, PreviewManipulationBounds.TEXT_SCALE_MAX)
    val scaleY = overlay.scaleY.finitePreviewFloat(1f)
        .coerceIn(PreviewManipulationBounds.TEXT_SCALE_MIN, PreviewManipulationBounds.TEXT_SCALE_MAX)
    val contentSize = measuredSize
        ?.takeIf { it.width.isFinite() && it.height.isFinite() && it.width > 0f && it.height > 0f }
        ?: Size(
            width * PreviewManipulationBounds.TEXT_FALLBACK_WIDTH_FRACTION,
            height * PreviewManipulationBounds.TEXT_FALLBACK_HEIGHT_FRACTION,
        )
    return ManipulableBox(
        center = Offset(positionX * width, positionY * height),
        width = contentSize.width * scaleX,
        height = contentSize.height * scaleY,
        rotation = overlay.rotation.finitePreviewFloat(0f),
    )
}

internal fun PreviewManipulationTarget.startState(): PreviewTargetStartState = when (this) {
    is PreviewManipulationTarget.ClipTarget -> PreviewTargetStartState(
        positionX = clip.positionX.finitePreviewFloat(0f),
        positionY = clip.positionY.finitePreviewFloat(0f),
        scaleX = clip.scaleX.finitePreviewFloat(1f),
        scaleY = clip.scaleY.finitePreviewFloat(1f),
        scale = 1f,
        rotation = clip.rotation.finitePreviewFloat(0f),
        center = box.center,
    )
    is PreviewManipulationTarget.ImageTarget -> {
        val scale = overlay.scale.finitePreviewFloat(PreviewManipulationBounds.IMAGE_DEFAULT_SCALE)
            .coerceIn(PreviewManipulationBounds.IMAGE_SCALE_MIN, PreviewManipulationBounds.IMAGE_SCALE_MAX)
        PreviewTargetStartState(
            positionX = overlay.positionX.finitePreviewFloat(0f),
            positionY = overlay.positionY.finitePreviewFloat(0f),
            scaleX = scale,
            scaleY = scale,
            scale = scale,
            rotation = overlay.rotation.finitePreviewFloat(0f),
            center = box.center,
        )
    }
    is PreviewManipulationTarget.TextTarget -> PreviewTargetStartState(
        positionX = overlay.positionX.finitePreviewFloat(PreviewManipulationBounds.TEXT_DEFAULT_POSITION),
        positionY = overlay.positionY.finitePreviewFloat(PreviewManipulationBounds.TEXT_DEFAULT_POSITION),
        scaleX = overlay.scaleX.finitePreviewFloat(1f)
            .coerceIn(PreviewManipulationBounds.TEXT_SCALE_MIN, PreviewManipulationBounds.TEXT_SCALE_MAX),
        scaleY = overlay.scaleY.finitePreviewFloat(1f)
            .coerceIn(PreviewManipulationBounds.TEXT_SCALE_MIN, PreviewManipulationBounds.TEXT_SCALE_MAX),
        scale = 1f,
        rotation = overlay.rotation.finitePreviewFloat(0f),
        center = box.center,
    )
}

internal fun distanceBetween(a: Offset, b: Offset): Float = hypot(a.x - b.x, a.y - b.y)

internal fun angleDegrees(center: Offset, point: Offset): Float =
    (atan2((point.y - center.y).toDouble(), (point.x - center.x).toDouble()) * 180.0 / PI).toFloat()

internal fun normalizeDeltaAngle(degrees: Float): Float {
    val fullTurn = PreviewManipulationBounds.FULL_TURN_DEGREES
    val halfTurn = PreviewManipulationBounds.HALF_TURN_DEGREES
    var delta = degrees
    while (delta > halfTurn) delta -= fullTurn
    while (delta < -halfTurn) delta += fullTurn
    return delta
}

private fun hitScaleRotateHandles(
    box: ManipulableBox,
    point: Offset,
    hitRadius: Float,
    rotateDistance: Float,
): ManipulationHandle? {
    val corners = box.corners()
    return when {
        distanceBetween(point, corners[0]) <= hitRadius -> ManipulationHandle.SCALE_TL
        distanceBetween(point, corners[1]) <= hitRadius -> ManipulationHandle.SCALE_TR
        distanceBetween(point, corners[2]) <= hitRadius -> ManipulationHandle.SCALE_BR
        distanceBetween(point, corners[3]) <= hitRadius -> ManipulationHandle.SCALE_BL
        distanceBetween(point, box.rotateHandlePoint(rotateDistance)) <= hitRadius ->
            ManipulationHandle.ROTATE
        else -> null
    }
}

private fun hitClipHandles(
    target: PreviewManipulationTarget.ClipTarget,
    point: Offset,
    hitRadius: Float,
    rotateDistance: Float,
): ManipulationHandle? {
    val box = target.box
    hitScaleRotateHandles(box, point, hitRadius, rotateDistance)?.let { return it }
    return when {
        distanceBetween(point, target.anchorPoint) <= hitRadius -> ManipulationHandle.ANCHOR
        box.containsPoint(point) -> ManipulationHandle.MOVE
        else -> null
    }
}

internal fun resolvePreviewTouch(
    snapshot: PreviewManipulationSnapshot,
    point: Offset,
    handleHitRadius: Float,
    rotateDistance: Float,
    overlayPadding: Float,
): PreviewResolvedTouch {
    val selected = snapshot.selectedOverlay
    if (selected != null) {
        val selectedTarget = when (selected) {
            is PreviewOverlaySelection.Image ->
                snapshot.imageTargets.firstOrNull { it.id == selected.id }
            is PreviewOverlaySelection.Text ->
                snapshot.textTargets.firstOrNull { it.id == selected.id }
        }
        if (selectedTarget != null) {
            val handle = hitScaleRotateHandles(
                selectedTarget.box,
                point,
                handleHitRadius,
                rotateDistance,
            )
            if (handle != null) return PreviewResolvedTouch(selectedTarget, handle)
        }
    }

    for (target in snapshot.textTargets.asReversed()) {
        if (target.box.containsPoint(point, overlayPadding)) {
            return PreviewResolvedTouch(target, ManipulationHandle.MOVE)
        }
    }
    for (target in snapshot.imageTargets.asReversed()) {
        if (target.box.containsPoint(point, overlayPadding)) {
            return PreviewResolvedTouch(target, ManipulationHandle.MOVE)
        }
    }

    val clipTarget = snapshot.clipTarget
    if (selected == null && clipTarget != null) {
        if (snapshot.clipSelected) {
            val handle = hitClipHandles(
                clipTarget,
                point,
                handleHitRadius,
                rotateDistance,
            )
            if (handle != null) return PreviewResolvedTouch(clipTarget, handle)
        } else if (clipTarget.box.containsPoint(point, overlayPadding)) {
            return PreviewResolvedTouch(clipTarget, ManipulationHandle.MOVE)
        }
    }
    return PreviewResolvedTouch(null, ManipulationHandle.NONE)
}
