package com.doraeffectz.editor.ui.editor

import com.doraeffectz.editor.engine.CaptionTextLayoutPolicy
import com.doraeffectz.editor.engine.KeyframeEngine
import com.doraeffectz.editor.model.TextAnimation
import com.doraeffectz.editor.model.TextOverlay
import kotlin.math.PI
import kotlin.math.sin

/**
 * Evaluated visual state for a text overlay at the current playhead.
 *
 * This mirrors the export-time animation semantics in `StrokedTextBitmapOverlay`
 * and `ExportTextOverlay` so the preview shows the same entrance/exit motion,
 * typewriter reveal, word stagger, and keyframed transforms that the exported
 * file will contain.
 */
internal data class PreviewTextAnimationState(
    val displayText: String,
    val alpha: Float,
    val offsetX: Float,
    val offsetY: Float,
    val scaleMultiplier: Float,
    val rotationDelta: Float,
    val positionX: Float,
    val positionY: Float,
    val scaleX: Float,
    val scaleY: Float,
    val rotation: Float,
)

internal const val PREVIEW_TEXT_ANIMATION_DURATION_MS = 500L

internal fun evaluatePreviewTextAnimation(
    overlay: TextOverlay,
    playheadMs: Long,
    animationDurationMs: Long = PREVIEW_TEXT_ANIMATION_DURATION_MS,
): PreviewTextAnimationState {
    val safeDuration = animationDurationMs.coerceAtLeast(1L)
    val elapsed = (playheadMs - overlay.startTimeMs).coerceAtLeast(0L)
    val remaining = (overlay.endTimeMs - playheadMs).coerceAtLeast(0L)

    val inProgress = if (overlay.animationIn != TextAnimation.NONE) {
        (elapsed.toFloat() / safeDuration).coerceIn(0f, 1f)
    } else {
        1f
    }
    val outProgress = if (overlay.animationOut != TextAnimation.NONE) {
        (remaining.toFloat() / safeDuration).coerceIn(0f, 1f)
    } else {
        1f
    }

    var alpha = 1f
    var offsetX = 0f
    var offsetY = 0f
    var scaleMultiplier = 1f
    var rotationDelta = 0f

    when (overlay.animationIn) {
        TextAnimation.FADE -> alpha *= easeOutCubicPreview(inProgress)
        TextAnimation.SLIDE_UP -> offsetY -= (1f - easeOutCubicPreview(inProgress)) * 0.3f
        TextAnimation.SLIDE_DOWN -> offsetY += (1f - easeOutCubicPreview(inProgress)) * 0.3f
        TextAnimation.SLIDE_LEFT -> offsetX -= (1f - easeOutCubicPreview(inProgress)) * 0.3f
        TextAnimation.SLIDE_RIGHT -> offsetX += (1f - easeOutCubicPreview(inProgress)) * 0.3f
        TextAnimation.SCALE -> scaleMultiplier *= easeOutCubicPreview(inProgress)
        TextAnimation.SPIN -> rotationDelta += (1f - easeOutCubicPreview(inProgress)) * 360f
        TextAnimation.BOUNCE -> offsetY -= (1f - bounceEasePreview(easeOutCubicPreview(inProgress))) * 0.3f
        TextAnimation.TYPEWRITER -> { /* handled when resolving displayText */ }
        TextAnimation.NONE -> Unit
        TextAnimation.BLUR_IN -> alpha *= easeOutCubicPreview(inProgress)
        TextAnimation.GLITCH -> offsetX += (1f - easeOutCubicPreview(inProgress)) * 0.05f *
            sin(inProgress * 30f)
        TextAnimation.WAVE -> offsetY -= sin(inProgress * 6.28f) * 0.05f
        TextAnimation.ELASTIC -> {
            val t = easeOutCubicPreview(inProgress)
            scaleMultiplier *= if (t < 1f) {
                1f + 0.3f * sin(t * PI.toFloat() * 3f) * (1f - t)
            } else {
                1f
            }
        }
        TextAnimation.FLIP -> rotationDelta += (1f - easeOutCubicPreview(inProgress)) * 180f
    }

    when (overlay.animationOut) {
        TextAnimation.FADE -> alpha *= easeOutCubicPreview(outProgress)
        TextAnimation.SLIDE_UP -> offsetY += (1f - easeOutCubicPreview(outProgress)) * 0.3f
        TextAnimation.SLIDE_DOWN -> offsetY -= (1f - easeOutCubicPreview(outProgress)) * 0.3f
        TextAnimation.SLIDE_LEFT -> offsetX += (1f - easeOutCubicPreview(outProgress)) * 0.3f
        TextAnimation.SLIDE_RIGHT -> offsetX -= (1f - easeOutCubicPreview(outProgress)) * 0.3f
        TextAnimation.SCALE -> scaleMultiplier *= easeOutCubicPreview(outProgress)
        TextAnimation.SPIN -> rotationDelta -= (1f - easeOutCubicPreview(outProgress)) * 360f
        TextAnimation.BOUNCE -> offsetY += (1f - bounceEasePreview(easeOutCubicPreview(outProgress))) * 0.3f
        TextAnimation.TYPEWRITER -> alpha *= outProgress
        TextAnimation.NONE -> Unit
        TextAnimation.BLUR_IN -> alpha *= easeOutCubicPreview(outProgress)
        TextAnimation.GLITCH -> offsetX -= (1f - easeOutCubicPreview(outProgress)) * 0.05f *
            sin(outProgress * 30f)
        TextAnimation.WAVE -> offsetY += sin(outProgress * 6.28f) * 0.05f
        TextAnimation.ELASTIC -> scaleMultiplier *= easeOutCubicPreview(outProgress)
        TextAnimation.FLIP -> rotationDelta -= (1f - easeOutCubicPreview(outProgress)) * 180f
    }

    val displayText = when {
        overlay.animationIn == TextAnimation.TYPEWRITER ->
            CaptionTextLayoutPolicy.visiblePrefix(
                overlay.text,
                elapsed.toFloat() / safeDuration,
            )

        overlay.wordStaggerMs > 0L -> {
            val words = overlay.text.split(" ")
            val visibleWordCount = ((elapsed / overlay.wordStaggerMs) + 1)
                .toInt()
                .coerceIn(0, words.size)
            words.take(visibleWordCount).joinToString(" ")
        }

        else -> overlay.text
    }

    var positionX = overlay.positionX
        .finitePreviewFloat(PreviewManipulationBounds.TEXT_DEFAULT_POSITION)
        .coerceIn(
            PreviewManipulationBounds.TEXT_POSITION_MIN,
            PreviewManipulationBounds.TEXT_POSITION_MAX,
        )
    var positionY = overlay.positionY
        .finitePreviewFloat(PreviewManipulationBounds.TEXT_DEFAULT_POSITION)
        .coerceIn(
            PreviewManipulationBounds.TEXT_POSITION_MIN,
            PreviewManipulationBounds.TEXT_POSITION_MAX,
        )
    var baseScaleX = overlay.scaleX
        .finitePreviewFloat(1f)
        .coerceIn(
            PreviewManipulationBounds.TEXT_SCALE_MIN,
            PreviewManipulationBounds.TEXT_SCALE_MAX,
        )
    var baseScaleY = overlay.scaleY
        .finitePreviewFloat(1f)
        .coerceIn(
            PreviewManipulationBounds.TEXT_SCALE_MIN,
            PreviewManipulationBounds.TEXT_SCALE_MAX,
        )
    var baseRotation = overlay.rotation.finitePreviewFloat(0f)

    if (overlay.keyframes.isNotEmpty()) {
        val animated = KeyframeEngine.getAnimatedState(overlay.keyframes, elapsed)
        animated.positionX?.takeIf { it.isFinite() }?.let {
            positionX = it.coerceIn(
                PreviewManipulationBounds.TEXT_POSITION_MIN,
                PreviewManipulationBounds.TEXT_POSITION_MAX,
            )
        }
        animated.positionY?.takeIf { it.isFinite() }?.let {
            positionY = it.coerceIn(
                PreviewManipulationBounds.TEXT_POSITION_MIN,
                PreviewManipulationBounds.TEXT_POSITION_MAX,
            )
        }
        animated.scaleX?.takeIf { it.isFinite() }?.let {
            baseScaleX = it.coerceIn(
                PreviewManipulationBounds.TEXT_SCALE_MIN,
                PreviewManipulationBounds.TEXT_SCALE_MAX,
            )
        }
        animated.scaleY?.takeIf { it.isFinite() }?.let {
            baseScaleY = it.coerceIn(
                PreviewManipulationBounds.TEXT_SCALE_MIN,
                PreviewManipulationBounds.TEXT_SCALE_MAX,
            )
        }
        animated.rotation?.takeIf { it.isFinite() }?.let {
            baseRotation = it.coerceIn(
                -PreviewManipulationBounds.ROTATION_LIMIT,
                PreviewManipulationBounds.ROTATION_LIMIT,
            )
        }
        animated.opacity?.takeIf { it.isFinite() }?.let {
            alpha *= it.coerceIn(0f, 1f)
        }
    }

    return PreviewTextAnimationState(
        displayText = displayText,
        alpha = alpha.coerceIn(0f, 1f),
        offsetX = offsetX,
        offsetY = offsetY,
        scaleMultiplier = scaleMultiplier.coerceAtLeast(0f),
        rotationDelta = rotationDelta,
        positionX = positionX,
        positionY = positionY,
        scaleX = baseScaleX,
        scaleY = baseScaleY,
        rotation = baseRotation,
    )
}

private fun easeOutCubicPreview(t: Float): Float = 1f - (1f - t) * (1f - t)

private fun bounceEasePreview(t: Float): Float = when {
    t < 0.3636f -> 7.5625f * t * t
    t < 0.7273f -> 7.5625f * (t - 0.5455f) * (t - 0.5455f) + 0.75f
    t < 0.9091f -> 7.5625f * (t - 0.8182f) * (t - 0.8182f) + 0.9375f
    else -> 7.5625f * (t - 0.9545f) * (t - 0.9545f) + 0.984375f
}
