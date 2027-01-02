package com.doraeffectz.editor.ui.editor

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class TextEditorPreviewFitTest {

    @Test
    fun previewFontKeepsRequestedSizeWhenCopyFits() {
        val fitted = fitPreviewFontSize(
            text = "Hi",
            requestedFontSize = 24f,
            lineHeightMultiplier = 1.2f,
            availableWidthDp = 300f,
            availableHeightDp = 110f,
        )

        assertEquals(24f, fitted, 0.001f)
    }

    @Test
    fun previewFontShrinksUntilLongCopyFitsTheBox() {
        val fitted = fitPreviewFontSize(
            text = "A long line of preview copy that would otherwise escape its box",
            requestedFontSize = 120f,
            lineHeightMultiplier = 3f,
            availableWidthDp = 220f,
            availableHeightDp = 110f,
        )

        assertTrue(fitted in 8f..120f)
        assertTrue("Expected preview font to shrink from 120pt, got $fitted", fitted < 120f)
    }

    @Test
    fun previewFontHandlesNonFiniteAndMultilineInput() {
        val fitted = fitPreviewFontSize(
            text = "Line one\nLine two\nLine three",
            requestedFontSize = Float.NaN,
            lineHeightMultiplier = Float.POSITIVE_INFINITY,
            availableWidthDp = 240f,
            availableHeightDp = 110f,
        )

        assertTrue(fitted.isFinite())
        assertTrue(fitted in 8f..120f)
    }
}
