package com.doraeffectz.editor.engine

import com.doraeffectz.editor.model.DrawingPath

/**
 * Pure coordinate mapping from the editor drawing canvas into export frames.
 *
 * Freehand paths are captured in canvas pixels. Paths recorded after the
 * canvas-size fields were added carry the exact editor canvas dimensions so
 * the strokes land proportionally on any output resolution or aspect ratio.
 * Legacy paths (canvas fields zero) fall back to a nominal 16:9 reference
 * canvas so they still appear in roughly the same place instead of being
 * dropped from export.
 */
internal object DrawingExportPolicy {
    const val DEFAULT_REFERENCE_CANVAS_WIDTH = 1080f
    const val DEFAULT_REFERENCE_CANVAS_HEIGHT = 607.5f
    const val DEFAULT_STROKE_WIDTH = 4f

    fun canvasSize(path: DrawingPath): Pair<Float, Float> {
        val width = path.canvasWidth
            .takeIf { it.isFinite() && it > 0f }
            ?: DEFAULT_REFERENCE_CANVAS_WIDTH
        val height = path.canvasHeight
            .takeIf { it.isFinite() && it > 0f }
            ?: (width * 9f / 16f)
        return width to height
    }

    fun scaledPoints(
        path: DrawingPath,
        outputWidth: Int,
        outputHeight: Int,
    ): List<Pair<Float, Float>> {
        val safeWidth = outputWidth.coerceAtLeast(1).toFloat()
        val safeHeight = outputHeight.coerceAtLeast(1).toFloat()
        val (canvasWidth, canvasHeight) = canvasSize(path)
        return path.points.mapNotNull { (x, y) ->
            if (!x.isFinite() || !y.isFinite()) return@mapNotNull null
            (x / canvasWidth * safeWidth) to (y / canvasHeight * safeHeight)
        }
    }

    fun scaledStrokeWidth(path: DrawingPath, outputWidth: Int): Float {
        val safeWidth = outputWidth.coerceAtLeast(1).toFloat()
        val (canvasWidth, _) = canvasSize(path)
        val raw = path.strokeWidth.takeIf { it.isFinite() && it > 0f } ?: DEFAULT_STROKE_WIDTH
        return (raw / canvasWidth * safeWidth).coerceAtLeast(0.5f)
    }
}
