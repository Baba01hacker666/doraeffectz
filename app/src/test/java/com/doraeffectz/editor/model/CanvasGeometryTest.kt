package com.doraeffectz.editor.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class CanvasGeometryTest {

    @Test
    fun parsesIntegerAndFractionalRatioLabels() {
        assertEquals(AspectRatio.RATIO_16_9, CanvasGeometry.parseRatio("16:9"))
        assertEquals(AspectRatio.RATIO_9_16, CanvasGeometry.parseRatio(" 9 : 16 "))
        assertEquals(AspectRatio.RATIO_2_1, CanvasGeometry.parseRatio("2:1"))
        assertEquals(AspectRatio.RATIO_2_35_1, CanvasGeometry.parseRatio("2.35:1"))
        assertEquals(AspectRatio.RATIO_1_85_1, CanvasGeometry.parseRatio("1.85:1"))
        assertEquals(AspectRatio.RATIO_21_9, CanvasGeometry.parseRatio("21:9"))
        assertEquals(AspectRatio.RATIO_5_8, CanvasGeometry.parseRatio("375:812"))
    }

    @Test
    fun rejectsMalformedRatioLabels() {
        listOf("", "16", "16:9:1", "0:9", "-4:3", "abc:def", "16:x", "NaN:1", "16:9 ").forEachIndexed { index, input ->
            if (input == "16:9 ") {
                // Trailing whitespace is intentionally trimmed and accepted.
                assertEquals(AspectRatio.RATIO_16_9, CanvasGeometry.parseRatio(input))
            } else {
                assertNull("Input $index should be rejected: $input", CanvasGeometry.parseRatio(input))
            }
        }
        assertNull(CanvasGeometry.parseRatio("16:9:extra"))
        assertNull(CanvasGeometry.parseRatio("100001:1"))
    }

    @Test
    fun resolvesDecodedDimensionsToSupportedRatios() {
        assertEquals(AspectRatio.RATIO_16_9, CanvasGeometry.fromDimensions(1920, 1080))
        assertEquals(AspectRatio.RATIO_9_16, CanvasGeometry.fromDimensions(1080, 1920))
        assertEquals(AspectRatio.RATIO_2_35_1, CanvasGeometry.fromDimensions(2350, 1000))
        assertEquals(AspectRatio.RATIO_5_8, CanvasGeometry.fromDimensions(375, 812))
    }

    @Test
    fun extremeDimensionsClampToFourToOneBeforeSnapping() {
        val ultraWide = CanvasGeometry.fromDimensions(10_000, 1000)
        val ultraTall = CanvasGeometry.fromDimensions(1000, 10_000)
        assertEquals(AspectRatio.RATIO_2_35_1, ultraWide)
        assertEquals(AspectRatio.RATIO_5_8, ultraTall)
        assertTrue(ultraWide.toFloat() > ultraTall.toFloat())
    }

    @Test
    fun canvasSizesAreEvenAndRespectEncoderLongSideLimit() {
        val landscape = CanvasGeometry.canvasSize(AspectRatio.RATIO_16_9, 1080)
        assertEquals(1920 to 1080, landscape)

        val cinematic = CanvasGeometry.canvasSize(AspectRatio.RATIO_2_35_1, 1080)
        assertTrue(cinematic.first % 2 == 0 && cinematic.second % 2 == 0)
        assertEquals(1080, cinematic.second)
        assertEquals(2538, cinematic.first)

        val square = CanvasGeometry.canvasSize(AspectRatio.RATIO_1_1, 1080)
        assertEquals(1080 to 1080, square)

        val tall = CanvasGeometry.canvasSize(AspectRatio.RATIO_5_8, 1080)
        assertTrue(tall.first % 2 == 0 && tall.second % 2 == 0)
        assertEquals(1080, tall.first)
        assertTrue(tall.second <= CanvasGeometry.MAX_LONG_SIDE)
        assertTrue(tall.second >= 2000)
    }

    @Test
    fun extensionHelpersDelegateToCanvasGeometry() {
        assertEquals(AspectRatio.RATIO_2_1, AspectRatio.parse("2:1"))
        assertEquals(AspectRatio.RATIO_4_5, AspectRatio.fromDimensions(1080, 1350))
        assertEquals(1920 to 1080, AspectRatio.RATIO_16_9.canvasSize(1080))
    }
}
