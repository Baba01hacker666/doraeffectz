package com.doraeffectz.editor.ui.theme

import com.doraeffectz.editor.engine.AppearanceMode
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class AccentPaletteTest {

    @Test
    fun presetsProvideUniqueIdsAndEightChoices() {
        assertEquals(8, AccentPreset.entries.size)
        assertEquals(8, AccentPreset.entries.map { it.id }.toSet().size)
        assertEquals(8, AccentPreset.entries.map { it.labelRes }.toSet().size)
        assertEquals(AccentPreset.BRAND, AccentPreset.entries.first())
        AccentPreset.entries.forEach { preset ->
            if (preset.hex.isNotEmpty()) {
                assertNotNull("Preset ${preset.id} must be a valid hex color", AccentPalettePolicy.parseColor(preset.hex))
            }
        }
    }

    @Test
    fun customAccentStaysReadableOnEveryDarkSurface() {
        val extremeColors = AccentPreset.entries.map { it.hex }.filter { it.isNotEmpty() } +
            listOf("#000000", "#777777", "#FFFFFF", "#FF0000", "#00FF00", "#0000FF")
        listOf(AppearanceMode.DARK, AppearanceMode.HIGH_CONTRAST_DARK).forEach { mode ->
            val base = DoraeffectzThemeDefaults.colorsFor(mode)
            extremeColors.forEach { hex ->
                val themed = AccentPalettePolicy.apply(base, hex)
                listOf(
                    themed.background,
                    themed.backgroundMid,
                    themed.panel,
                    themed.panelRaised,
                    themed.panelHighest,
                ).forEach { surface ->
                    assertTrue(
                        "Accent $hex on $mode fell below AA: ${AccentPalettePolicy.contrast(themed.accent, surface)}",
                        AccentPalettePolicy.contrast(themed.accent, surface) >= AccentPalettePolicy.MIN_TEXT_CONTRAST,
                    )
                }
                assertTrue(
                    "On-accent text for $hex on $mode must stay readable",
                    AccentPalettePolicy.contrast(themed.onAccent, themed.accent) >= AccentPalettePolicy.MIN_TEXT_CONTRAST,
                )
            }
        }
    }

    @Test
    fun blankOrInvalidAccentLeavesThemeUntouched() {
        val base = DoraeffectzThemeDefaults.colorsFor(AppearanceMode.DARK)
        assertEquals(base, AccentPalettePolicy.apply(base, null))
        assertEquals(base, AccentPalettePolicy.apply(base, ""))
        assertEquals(base, AccentPalettePolicy.apply(base, "not-a-color"))
    }

    @Test
    fun highContrastSelectedSurfaceUsesSolidAccessibleAccent() {
        val base = DoraeffectzThemeDefaults.colorsFor(AppearanceMode.HIGH_CONTRAST_DARK)
        val themed = AccentPalettePolicy.apply(base, "#4C8DFF")
        assertEquals(themed.accent, themed.selectedSurface)
        assertTrue(AccentPalettePolicy.contrast(themed.onAccent, themed.selectedSurface) >= 4.5)
    }

    @Test
    fun presetMatchingNormalizesStoredHex() {
        assertTrue(AccentPreset.BLUE.matches("4c8dff"))
        assertTrue(AccentPreset.BRAND.matches(""))
        assertTrue(AccentPreset.BRAND.matches("garbage"))
        assertEquals(false, AccentPreset.BLUE.matches("#000000"))
        assertNull(AccentPalettePolicy.parseColor("garbage"))
    }
}
