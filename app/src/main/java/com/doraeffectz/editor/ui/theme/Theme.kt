package com.doraeffectz.editor.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.doraeffectz.editor.R
import com.doraeffectz.editor.engine.AppearanceMode

// Doraeffectz palette - deep ink layers with a hot coral-pink, warm amber and aqua signature.
object DoraPalette {
    // Neutral creator-workspace layers. Footage stays the focal point while brand accents
    // live in the controls, chips and highlights.
    val Midnight = Color(0xFF07060D)
    val Crust = Color(0xFF05040A)
    val Mantle = Color(0xFF0A0813)
    val Base = Color(0xFF0D0A18)
    val Panel = Color(0xFF100C1C)
    val PanelRaised = Color(0xFF161024)
    val PanelHighest = Color(0xFF1F1733)
    val CardStroke = Color(0xFF2B2245)
    val CardStrokeStrong = Color(0xFF47376E)
    val Glow = Color(0x66B36BFF)
    val GlowSoft = Color(0x334BE3F2)
    val GlowWarm = Color(0x33FFB86B)
    val Surface0 = Color(0xFF1B142C)
    val Surface1 = Color(0xFF281F3D)
    val Surface2 = Color(0xFF3A2E57)
    val Overlay0 = Color(0xFF5F537C)
    val Overlay1 = Color(0xFF8174A1)
    val Overlay2 = Color(0xFFA295C2)
    val Subtext0 = Color(0xFFA89CC4)
    val Subtext1 = Color(0xFFCFC4E8)
    val Text = Color(0xFFF8F4FF)
    val Lavender = Color(0xFFC7B3FF)
    val Blue = Color(0xFF7BB8FF)
    val Sapphire = Color(0xFF58C7F5)
    val Sky = Color(0xFF4BE3F2)
    val Teal = Color(0xFF45E0C8)
    val Green = Color(0xFF6FE3A1)
    val Yellow = Color(0xFFFFE08A)
    val Peach = Color(0xFFFFB86B)
    val Maroon = Color(0xFFFF8FA3)
    val Red = Color(0xFFFF6B7A)
    val Mauve = Color(0xFFB36BFF)
    val Pink = Color(0xFFFF5C93)
    val Flamingo = Color(0xFFFF9EC4)
    val Rosewater = Color(0xFFFFD8E6)
}

/**
 * Stable media/category accents. Feature surfaces may use these to preserve
 * identity, but structural chrome and readable content must use
 * [LocalDoraeffectzColors] so High Contrast Dark can strengthen them.
 */
object DoraeffectzAccents {
    /** Stable neutral accent for content that is defined outside composition. */
    val Neutral = DoraPalette.Subtext0
    val Lavender = DoraPalette.Lavender
    val Blue = DoraPalette.Blue
    val Sapphire = DoraPalette.Sapphire
    val Sky = DoraPalette.Sky
    val Teal = DoraPalette.Teal
    val Green = DoraPalette.Green
    val Yellow = DoraPalette.Yellow
    val Peach = DoraPalette.Peach
    val Maroon = DoraPalette.Maroon
    val Red = DoraPalette.Red
    val Mauve = DoraPalette.Mauve
    val Pink = DoraPalette.Pink
    val Flamingo = DoraPalette.Flamingo
    val Rosewater = DoraPalette.Rosewater
}

private val DoraeffectzDarkColorScheme = darkColorScheme(
    primary = DoraPalette.Pink,
    onPrimary = DoraPalette.Crust,
    primaryContainer = DoraPalette.Pink.copy(alpha = 0.18f),
    onPrimaryContainer = DoraPalette.Pink,
    secondary = DoraPalette.Peach,
    onSecondary = DoraPalette.Crust,
    secondaryContainer = DoraPalette.Peach.copy(alpha = 0.16f),
    onSecondaryContainer = DoraPalette.Peach,
    tertiary = DoraPalette.Sky,
    onTertiary = DoraPalette.Crust,
    tertiaryContainer = DoraPalette.Sky.copy(alpha = 0.16f),
    onTertiaryContainer = DoraPalette.Sky,
    error = DoraPalette.Red,
    onError = DoraPalette.Crust,
    errorContainer = DoraPalette.Red.copy(alpha = 0.3f),
    onErrorContainer = DoraPalette.Red,
    background = DoraPalette.Midnight,
    onBackground = DoraPalette.Text,
    surface = DoraPalette.Panel,
    onSurface = DoraPalette.Text,
    surfaceVariant = DoraPalette.PanelRaised,
    onSurfaceVariant = DoraPalette.Subtext1,
    outline = DoraPalette.CardStrokeStrong,
    outlineVariant = DoraPalette.CardStroke,
    inverseSurface = DoraPalette.Text,
    inverseOnSurface = DoraPalette.Base,
    inversePrimary = DoraPalette.Lavender,
    surfaceDim = DoraPalette.Crust,
    surfaceBright = DoraPalette.PanelHighest,
    surfaceContainerLowest = DoraPalette.Midnight,
    surfaceContainerLow = DoraPalette.Panel,
    surfaceContainer = DoraPalette.Mantle,
    surfaceContainerHigh = DoraPalette.PanelRaised,
    surfaceContainerHighest = DoraPalette.PanelHighest
)

private val DoraeffectzHighContrastColorScheme = darkColorScheme(
    primary = DoraPalette.Pink,
    onPrimary = DoraPalette.Crust,
    primaryContainer = DoraPalette.Pink,
    onPrimaryContainer = DoraPalette.Crust,
    secondary = DoraPalette.Green,
    onSecondary = DoraPalette.Crust,
    secondaryContainer = DoraPalette.Green,
    onSecondaryContainer = DoraPalette.Crust,
    tertiary = DoraPalette.Peach,
    onTertiary = DoraPalette.Crust,
    tertiaryContainer = DoraPalette.Peach,
    onTertiaryContainer = DoraPalette.Crust,
    error = DoraPalette.Red,
    onError = DoraPalette.Crust,
    errorContainer = DoraPalette.Red,
    onErrorContainer = DoraPalette.Crust,
    background = Color(0xFF050409),
    onBackground = Color(0xFFFFFFFF),
    surface = Color(0xFF09070F),
    onSurface = Color(0xFFFFFFFF),
    surfaceVariant = Color(0xFF120E1F),
    onSurfaceVariant = Color(0xFFF8F4FF),
    outline = Color(0xFFF8F4FF),
    outlineVariant = Color(0xFFCFC4E8),
    inverseSurface = Color(0xFFFFFFFF),
    inverseOnSurface = Color(0xFF050409),
    inversePrimary = DoraPalette.Pink,
    surfaceDim = Color(0xFF050409),
    surfaceBright = Color(0xFF1B1430),
    surfaceContainerLowest = Color(0xFF050409),
    surfaceContainerLow = Color(0xFF09070F),
    surfaceContainer = Color(0xFF0D0A18),
    surfaceContainerHigh = Color(0xFF120E1F),
    surfaceContainerHighest = Color(0xFF1B1430)
)

data class DoraeffectzSemanticColors(
    val mode: AppearanceMode,
    val highContrast: Boolean,
    val background: Color,
    val backgroundMid: Color,
    val panel: Color,
    val panelRaised: Color,
    val panelHighest: Color,
    val cardStroke: Color,
    val cardStrokeStrong: Color,
    val text: Color,
    val subtext: Color,
    val subtextStrong: Color,
    val disabledText: Color,
    val accent: Color,
    val accentSecondary: Color,
    val success: Color,
    val warning: Color,
    val danger: Color,
    val focusRing: Color,
    val canvas: Color,
    val selectedSurface: Color,
    val disabledSurface: Color,
    val surfaceBase: Color,
    val surfaceLow: Color,
    val surface: Color,
    val surfaceHigh: Color,
    val overlay: Color,
    val overlayStrong: Color,
    val onAccent: Color,
)

val LocalDoraeffectzColors = staticCompositionLocalOf {
    DoraeffectzThemeDefaults.colorsFor(AppearanceMode.DARK)
}

object DoraeffectzThemeDefaults {
    /**
     * Doraeffectz intentionally ships dark schemes only. Each selectable appearance mode
     * resolves to its own implemented scheme; there is no unsupported system-following
     * or light-mode branch hidden behind the settings control.
     */
    fun resolveMode(mode: AppearanceMode): AppearanceMode = mode

    fun colorSchemeFor(resolvedMode: AppearanceMode) = when (resolvedMode) {
        AppearanceMode.HIGH_CONTRAST_DARK -> DoraeffectzHighContrastColorScheme
        AppearanceMode.DARK -> DoraeffectzDarkColorScheme
    }

    fun colorsFor(resolvedMode: AppearanceMode): DoraeffectzSemanticColors = when (resolvedMode) {
        AppearanceMode.HIGH_CONTRAST_DARK -> DoraeffectzSemanticColors(
            mode = resolvedMode,
            highContrast = true,
            background = Color(0xFF05070D),
            backgroundMid = Color(0xFF070A12),
            panel = Color(0xFF070A12),
            panelRaised = Color(0xFF0C111D),
            panelHighest = Color(0xFF172033),
            cardStroke = Color(0xFFBAC2DE),
            cardStrokeStrong = Color(0xFFF4F7FF),
            text = Color(0xFFFFFFFF),
            subtext = Color(0xFFF4F7FF),
            subtextStrong = Color(0xFFFFFFFF),
            disabledText = Color(0xFFBAC2DE),
            accent = DoraPalette.Pink,
            accentSecondary = DoraPalette.Peach,
            success = DoraPalette.Green,
            warning = DoraPalette.Peach,
            danger = DoraPalette.Red,
            focusRing = Color(0xFFFFFFFF),
            canvas = Color(0xFF000000),
            selectedSurface = DoraPalette.Pink,
            disabledSurface = Color(0xFF111827),
            surfaceBase = Color(0xFF0C111D),
            surfaceLow = Color(0xFF172033),
            surface = Color(0xFF24324A),
            surfaceHigh = Color(0xFF24324A),
            overlay = Color(0xFFBAC2DE),
            overlayStrong = Color(0xFFF4F7FF),
            onAccent = Color(0xFF05070D),
        )
        AppearanceMode.DARK -> DoraeffectzSemanticColors(
            mode = AppearanceMode.DARK,
            highContrast = false,
            background = DoraPalette.Midnight,
            backgroundMid = DoraPalette.Mantle,
            panel = DoraPalette.Panel,
            panelRaised = DoraPalette.PanelRaised,
            panelHighest = DoraPalette.PanelHighest,
            cardStroke = DoraPalette.CardStroke,
            cardStrokeStrong = DoraPalette.CardStrokeStrong,
            text = DoraPalette.Text,
            subtext = DoraPalette.Subtext0,
            subtextStrong = DoraPalette.Subtext1,
            disabledText = DoraPalette.Subtext0,
            accent = DoraPalette.Pink,
            accentSecondary = DoraPalette.Peach,
            success = DoraPalette.Green,
            warning = DoraPalette.Peach,
            danger = DoraPalette.Red,
            focusRing = DoraPalette.Pink,
            canvas = Color(0xFF000000),
            selectedSurface = DoraPalette.Pink.copy(alpha = 0.16f),
            disabledSurface = DoraPalette.PanelHighest.copy(alpha = 0.48f),
            surfaceBase = DoraPalette.Base,
            surfaceLow = DoraPalette.Surface0,
            surface = DoraPalette.Surface1,
            surfaceHigh = DoraPalette.Surface2,
            overlay = DoraPalette.Overlay0,
            overlayStrong = DoraPalette.Overlay1,
            onAccent = DoraPalette.Crust,
        )
    }

    fun contrastRatio(foreground: Color, background: Color): Double {
        val fg = relativeLuminance(foreground)
        val bg = relativeLuminance(background)
        val lighter = maxOf(fg, bg)
        val darker = minOf(fg, bg)
        return (lighter + 0.05) / (darker + 0.05)
    }

    private fun relativeLuminance(color: Color): Double {
        val r = linearizedChannel(color.red)
        val g = linearizedChannel(color.green)
        val b = linearizedChannel(color.blue)
        return 0.2126 * r + 0.7152 * g + 0.0722 * b
    }

    private fun linearizedChannel(channel: Float): Double {
        val srgb = channel.toDouble()
        return if (srgb <= 0.03928) {
            srgb / 12.92
        } else {
            Math.pow((srgb + 0.055) / 1.055, 2.4)
        }
    }
}

private val OutfitFontFamily = FontFamily(
    Font(R.font.outfit_regular, FontWeight.Normal),
    Font(R.font.outfit_medium, FontWeight.Medium),
    Font(R.font.outfit_semibold, FontWeight.SemiBold),
    Font(R.font.outfit_bold, FontWeight.Bold)
)

private val DoraeffectzTypography = Typography(
    displayLarge = TextStyle(
        fontFamily = OutfitFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 36.sp,
        lineHeight = 40.sp,
        letterSpacing = 0.sp
    ),
    displayMedium = TextStyle(
        fontFamily = OutfitFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 30.sp,
        lineHeight = 34.sp,
        letterSpacing = 0.sp
    ),
    headlineLarge = TextStyle(
        fontFamily = OutfitFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 24.sp,
        lineHeight = 28.sp,
        letterSpacing = 0.sp
    ),
    headlineMedium = TextStyle(
        fontFamily = OutfitFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 20.sp,
        lineHeight = 24.sp
    ),
    titleLarge = TextStyle(
        fontFamily = OutfitFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 18.sp,
        lineHeight = 22.sp
    ),
    titleMedium = TextStyle(
        fontFamily = OutfitFontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 16.sp,
        lineHeight = 20.sp
    ),
    titleSmall = TextStyle(
        fontFamily = OutfitFontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 14.sp,
        lineHeight = 18.sp
    ),
    bodyLarge = TextStyle(
        fontFamily = OutfitFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 15.sp,
        lineHeight = 21.sp
    ),
    bodyMedium = TextStyle(
        fontFamily = OutfitFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 20.sp
    ),
    bodySmall = TextStyle(
        fontFamily = OutfitFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 12.sp,
        lineHeight = 17.sp
    ),
    labelLarge = TextStyle(
        fontFamily = OutfitFontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 13.sp,
        lineHeight = 16.sp
    ),
    labelMedium = TextStyle(
        fontFamily = OutfitFontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 12.sp,
        lineHeight = 14.sp
    ),
    labelSmall = TextStyle(
        fontFamily = OutfitFontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 11.sp,
        lineHeight = 13.sp,
        letterSpacing = 0.2.sp
    )
)

private val DoraeffectzShapes = Shapes(
    extraSmall = RoundedCornerShape(Radius.xs),
    small = RoundedCornerShape(Radius.sm),
    medium = RoundedCornerShape(Radius.md),
    large = RoundedCornerShape(Radius.xl),
    extraLarge = RoundedCornerShape(Radius.xxl),
)

@Composable
fun DoraeffectzTheme(
    appearanceMode: AppearanceMode = AppearanceMode.DARK,
    content: @Composable () -> Unit
) {
    val resolvedMode = DoraeffectzThemeDefaults.resolveMode(appearanceMode)
    CompositionLocalProvider(LocalDoraeffectzColors provides DoraeffectzThemeDefaults.colorsFor(resolvedMode)) {
        MaterialTheme(
            colorScheme = DoraeffectzThemeDefaults.colorSchemeFor(resolvedMode),
            typography = DoraeffectzTypography,
            shapes = DoraeffectzShapes,
            content = content
        )
    }
}
