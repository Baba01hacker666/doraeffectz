package com.doraeffectz.editor.ui.theme

import com.doraeffectz.editor.engine.AppearanceMode
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class DoraeffectzAppearancePolicyTest {

    @Test
    fun theAppearanceMenuOffersOnlySchemesThatExist() {
        // "System" used to sit in this list and resolve to DARK in both branches --
        // a control that read the platform preference and ignored it.
        assertEquals(
            listOf(AppearanceMode.DARK, AppearanceMode.HIGH_CONTRAST_DARK),
            AppearanceMode.entries.toList(),
        )
        AppearanceMode.entries.forEach { mode ->
            assertEquals(mode, DoraeffectzThemeDefaults.resolveMode(mode))
        }
    }

    @Test
    fun highContrastSemanticTextMeetsWcagAa() {
        val colors = DoraeffectzThemeDefaults.colorsFor(AppearanceMode.HIGH_CONTRAST_DARK)

        listOf(
            colors.background,
            colors.backgroundMid,
            colors.panel,
            colors.panelRaised,
            colors.panelHighest,
            colors.surfaceBase,
            colors.surfaceLow,
            colors.surface,
            colors.surfaceHigh,
        ).forEach { surface ->
            assertTrue(DoraeffectzThemeDefaults.contrastRatio(colors.text, surface) >= 4.5)
            assertTrue(DoraeffectzThemeDefaults.contrastRatio(colors.subtext, surface) >= 4.5)
        }
        assertTrue(DoraeffectzThemeDefaults.contrastRatio(colors.disabledText, colors.disabledSurface) >= 4.5)
    }

    @Test
    fun highContrastSemanticStrokesMeetNonTextFloor() {
        val colors = DoraeffectzThemeDefaults.colorsFor(AppearanceMode.HIGH_CONTRAST_DARK)

        assertTrue(DoraeffectzThemeDefaults.contrastRatio(colors.cardStroke, colors.panel) >= 3.0)
        assertTrue(DoraeffectzThemeDefaults.contrastRatio(colors.cardStrokeStrong, colors.panel) >= 3.0)
        assertTrue(DoraeffectzThemeDefaults.contrastRatio(colors.cardStrokeStrong, colors.panelHighest) >= 3.0)
    }

    @Test
    fun lowEmphasisMochaTokensStayBelowSemanticIndicatorFloor() {
        val overlayOnPanel = DoraeffectzThemeDefaults.contrastRatio(DoraPalette.Overlay0, DoraPalette.PanelHighest)
        val strokeOnPanel = DoraeffectzThemeDefaults.contrastRatio(DoraPalette.CardStrokeStrong, DoraPalette.Panel)
        val highContrast = DoraeffectzThemeDefaults.colorsFor(AppearanceMode.HIGH_CONTRAST_DARK)

        assertTrue(overlayOnPanel < 3.0)
        assertTrue(strokeOnPanel < 3.0)
        assertTrue(DoraeffectzThemeDefaults.contrastRatio(highContrast.cardStrokeStrong, highContrast.panel) >= 3.0)
    }

    @Test
    fun selectedHighContrastChipHasReadableLabelForCommonAccents() {
        listOf(
            DoraeffectzAccents.Lavender,
            DoraeffectzAccents.Blue,
            DoraeffectzAccents.Sapphire,
            DoraeffectzAccents.Sky,
            DoraeffectzAccents.Teal,
            DoraeffectzAccents.Green,
            DoraeffectzAccents.Yellow,
            DoraeffectzAccents.Peach,
            DoraeffectzAccents.Maroon,
            DoraeffectzAccents.Red,
            DoraeffectzAccents.Mauve,
            DoraeffectzAccents.Pink,
            DoraeffectzAccents.Flamingo,
            DoraeffectzAccents.Rosewater,
        ).forEach { accent ->
            assertTrue(
                "Chip label contrast failed for $accent",
                DoraeffectzThemeDefaults.contrastRatio(
                    DoraeffectzThemeDefaults.colorsFor(AppearanceMode.HIGH_CONTRAST_DARK).onAccent,
                    accent,
                ) >= 4.5,
            )
        }
    }

    @Test
    fun highContrastIndicatorsMeetNonTextFloor() {
        val colors = DoraeffectzThemeDefaults.colorsFor(AppearanceMode.HIGH_CONTRAST_DARK)

        listOf(colors.overlay, colors.overlayStrong, colors.focusRing).forEach { indicator ->
            assertTrue(DoraeffectzThemeDefaults.contrastRatio(indicator, colors.panel) >= 3.0)
            assertTrue(DoraeffectzThemeDefaults.contrastRatio(indicator, colors.panelHighest) >= 3.0)
        }
    }

    @Test
    fun darkModeKeepsPrimaryTextReadable() {
        val colors = DoraeffectzThemeDefaults.colorsFor(AppearanceMode.DARK)

        assertTrue(DoraeffectzThemeDefaults.contrastRatio(colors.text, colors.panel) >= 4.5)
        assertTrue(DoraeffectzThemeDefaults.contrastRatio(colors.subtext, colors.panel) >= 4.5)
    }

    @Test
    fun radiusTokensStayWithinProfessionalGeometryCap() {
        listOf(Radius.xs, Radius.sm, Radius.md, Radius.lg, Radius.xl, Radius.xxl).forEach { radius ->
            assertTrue("Radius token exceeded 12dp: $radius", radius.value <= 12f)
        }
    }
}
