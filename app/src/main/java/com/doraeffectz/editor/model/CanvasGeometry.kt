package com.doraeffectz.editor.model

import kotlin.math.abs
import kotlin.math.ln
import kotlin.math.roundToInt

/**
 * Canvas-ratio parsing and even-dimension math inspired by CanCut's ratio model.
 *
 * The app stores ratios as [AspectRatio] enum values so projects stay schema
 * stable, but user input and decoded media dimensions arrive as free-form
 * values. This helper maps them back to the closest supported ratio and
 * computes encoder-safe even canvas sizes.
 */
object CanvasGeometry {
    const val MAX_LONG_SIDE = 4096
    private const val MAX_SOURCE_DIMENSION = 1 shl 20
    private const val MIN_RATIO_TERM = 0.01
    private const val MAX_RATIO_TERM = 100_000.0

    /**
     * Parse a ratio such as `16:9`, `2.35:1`, or `9:16`. Fractional terms are
     * supported and rounded to hundredths so `2.35:1` maps to 235:100 -> 47:20.
     * Returns null for malformed, zero, negative, or non-finite input.
     */
    fun parseRatio(input: String): AspectRatio? {
        val trimmed = input.trim()
        if (trimmed.isEmpty()) return null
        val parts = trimmed.split(':')
        if (parts.size != 2) return null
        val rawWidth = parts[0].trim().toDoubleOrNull() ?: return null
        val rawHeight = parts[1].trim().toDoubleOrNull() ?: return null
        if (!rawWidth.isFinite() || !rawHeight.isFinite()) return null
        if (rawWidth !in MIN_RATIO_TERM..MAX_RATIO_TERM || rawHeight !in MIN_RATIO_TERM..MAX_RATIO_TERM) {
            return null
        }
        val width: Int
        val height: Int
        if (rawWidth % 1.0 == 0.0 && rawHeight % 1.0 == 0.0) {
            width = rawWidth.toInt()
            height = rawHeight.toInt()
        } else {
            width = (rawWidth * 100.0).roundToInt()
            height = (rawHeight * 100.0).roundToInt()
        }
        if (width <= 0 || height <= 0) return null
        return fromDimensions(width, height)
    }

    /**
     * Resolve pixel dimensions to a supported ratio. Extreme panoramas and tall
     * images are clamped to 4:1 (matching CanCut) before snapping to the
     * nearest supported ratio.
     */
    fun fromDimensions(width: Int, height: Int): AspectRatio {
        val safeWidth = width.coerceIn(1, MAX_SOURCE_DIMENSION)
        val safeHeight = height.coerceIn(1, MAX_SOURCE_DIMENSION)
        val boundedWidth = safeWidth.coerceAtMost(safeHeight * 4)
        val boundedHeight = safeHeight.coerceAtMost(safeWidth * 4)
        val targetAspect = boundedWidth.toDouble() / boundedHeight.toDouble()

        AspectRatio.entries.firstOrNull { ratio ->
            ratio.widthRatio.toLong() * boundedHeight.toLong() ==
                ratio.heightRatio.toLong() * boundedWidth.toLong()
        }?.let { return it }

        return AspectRatio.entries.minByOrNull { ratio ->
            abs(ln(targetAspect) - ln(ratio.widthRatio.toDouble() / ratio.heightRatio.toDouble()))
        } ?: AspectRatio.RATIO_16_9
    }

    /**
     * Build an even-width/even-height canvas whose short side matches
     * [shortSide]. Wide ratios keep the short side as height; tall ratios cap
     * the long side at [maxLongSide] so encoder limits are never exceeded.
     */
    fun canvasSize(
        aspect: AspectRatio,
        shortSide: Int,
        maxLongSide: Int = MAX_LONG_SIDE,
    ): Pair<Int, Int> {
        val evenShort = evenAtLeastTwo(shortSide)
        val evenMaxLong = evenAtLeastTwo(maxLongSide)
        val longFromSixteenNine = evenAtLeastTwo((evenShort.toLong() * 16L / 9L).toInt())
        val width = aspect.widthRatio.toLong()
        val height = aspect.heightRatio.toLong()
        return if (width >= height) {
            if (width * 9L > height * 16L) {
                val widthOut = evenAtLeastTwo(longFromSixteenNine)
                val heightOut = evenAtLeastTwo((widthOut.toLong() * height / width).toInt())
                widthOut to heightOut
            } else {
                val widthOut = evenAtLeastTwo((evenShort.toLong() * width / height).toInt())
                widthOut to evenShort
            }
        } else {
            val tallHeight = evenAtLeastTwo((evenShort.toLong() * height / width).toInt())
            val longLimit = maxOf(longFromSixteenNine, evenMaxLong)
            if (tallHeight > longLimit) {
                val widthOut = evenAtLeastTwo((longLimit.toLong() * width / height).toInt())
                widthOut to longLimit
            } else {
                evenShort to tallHeight
            }
        }
    }

    private fun evenAtLeastTwo(value: Int): Int {
        val rounded = (value + 1) and 1.inv()
        return rounded.coerceAtLeast(2)
    }
}

/** Even-dimension canvas size for this ratio. See [CanvasGeometry.canvasSize]. */
fun AspectRatio.canvasSize(
    shortSide: Int,
    maxLongSide: Int = CanvasGeometry.MAX_LONG_SIDE,
): Pair<Int, Int> = CanvasGeometry.canvasSize(this, shortSide, maxLongSide)

/** Parse a user-entered ratio label into a supported [AspectRatio]. */
fun AspectRatio.Companion.parse(label: String): AspectRatio? = CanvasGeometry.parseRatio(label)

/** Resolve decoded media dimensions to the nearest supported [AspectRatio]. */
fun AspectRatio.Companion.fromDimensions(width: Int, height: Int): AspectRatio =
    CanvasGeometry.fromDimensions(width, height)
