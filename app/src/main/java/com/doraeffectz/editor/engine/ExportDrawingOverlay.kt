package com.doraeffectz.editor.engine

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Path
import androidx.media3.common.OverlaySettings
import androidx.media3.common.util.UnstableApi
import androidx.media3.effect.BitmapOverlay
import androidx.media3.effect.StaticOverlaySettings
import com.doraeffectz.editor.model.DrawingPath

/**
 * Full-frame Media3 bitmap overlay that draws the timeline's freehand strokes
 * on top of every exported frame.
 *
 * Coordinates come from the editor drawing canvas and are mapped through
 * [DrawingExportPolicy], which scales both points and stroke width to the
 * output frame. The bitmap is rendered once and reused for every frame, then
 * recycled when Media3 releases the overlay.
 */
@UnstableApi
internal class ExportDrawingOverlay private constructor(
    private val bitmap: Bitmap,
    private val settings: OverlaySettings,
) : BitmapOverlay() {

    override fun getBitmap(presentationTimeUs: Long): Bitmap = bitmap

    override fun getOverlaySettings(presentationTimeUs: Long): OverlaySettings = settings

    override fun release() {
        super.release()
        try {
            if (!bitmap.isRecycled) bitmap.recycle()
        } catch (_: Exception) {
            // Already detached by the platform.
        }
    }

    companion object {
        fun create(
            drawingPaths: List<DrawingPath>,
            outputWidth: Int,
            outputHeight: Int,
        ): ExportDrawingOverlay? {
            if (drawingPaths.isEmpty()) return null
            val width = outputWidth.coerceAtLeast(1)
            val height = outputHeight.coerceAtLeast(1)
            val bitmap = render(width, height, drawingPaths)
            val settings = StaticOverlaySettings.Builder()
                .setOverlayFrameAnchor(0f, 0f)
                .setBackgroundFrameAnchor(0f, 0f)
                .build()
            return ExportDrawingOverlay(bitmap, settings)
        }

        internal fun render(
            width: Int,
            height: Int,
            drawingPaths: List<DrawingPath>,
        ): Bitmap {
            val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
            val canvas = Canvas(bitmap)
            val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.STROKE
                strokeCap = Paint.Cap.ROUND
                strokeJoin = Paint.Join.ROUND
            }
            drawingPaths.forEach { drawingPath ->
                val points = DrawingExportPolicy.scaledPoints(drawingPath, width, height)
                if (points.size < 2) return@forEach
                val path = Path().apply {
                    moveTo(points[0].first, points[0].second)
                    for (index in 1 until points.size) {
                        lineTo(points[index].first, points[index].second)
                    }
                }
                paint.color = drawingPath.color.toInt()
                paint.strokeWidth = DrawingExportPolicy.scaledStrokeWidth(drawingPath, width)
                canvas.drawPath(path, paint)
            }
            return straightAlphaReplacement(bitmap)
        }
    }
}
