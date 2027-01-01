package com.doraeffectz.editor.engine

import android.graphics.Color
import android.graphics.Typeface
import androidx.compose.ui.text.font.FontFamily
import androidx.media3.common.util.UnstableApi
import com.doraeffectz.editor.model.DrawingPath
import com.doraeffectz.editor.ui.editor.previewFontFamily
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Headless functional checks for the freehand-drawing export overlay and the
 * custom-font editor preview. Runs under Robolectric native graphics so real
 * bitmap rasterisation and Typeface resolution are exercised on the JVM.
 */
@UnstableApi
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class ExportDrawingOverlayRobolectricTest {

    @Test
    fun rendersRecordedDrawingPathScaledToOutputFrame() {
        val path = DrawingPath(
            points = listOf(0f to 0f, 200f to 100f),
            color = 0xFFFF0000,
            strokeWidth = 12f,
            canvasWidth = 200f,
            canvasHeight = 100f,
        )

        val bitmap = ExportDrawingOverlay.render(200, 100, listOf(path))

        assertEquals(200, bitmap.width)
        assertEquals(100, bitmap.height)
        assertTrue(Color.alpha(bitmap.getPixel(100, 50)) > 0)
        assertEquals(0, Color.alpha(bitmap.getPixel(10, 90)))
        bitmap.recycle()
    }

    @Test
    fun createReturnsNullWhenThereAreNoDrawingPaths() {
        assertNull(ExportDrawingOverlay.create(emptyList(), 200, 100))
    }

    @Test
    fun customFontPreviewUsesResolvedTypefaceInsteadOfGenericFallback() {
        val customTypeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        var requestedFamily: String? = null

        val resolved = previewFontFamily("custom:display.ttf") { family ->
            requestedFamily = family
            customTypeface
        }

        assertEquals("custom:display.ttf", requestedFamily)
        assertNotEquals(FontFamily.SansSerif, resolved)
        assertEquals(FontFamily.SansSerif, previewFontFamily("custom:missing.ttf") { null })
        assertEquals(FontFamily.Serif, previewFontFamily("serif") { null })
    }
}
