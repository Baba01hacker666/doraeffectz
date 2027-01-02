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

// Doraeffectz palette - warm ink studio layers, hairline rules, bone text, and
// one coral signal colour. Footage stays the focal point; chrome stays flat and quiet.
object DoraPalette {
    val Midnight = Color(0xFF0A0A0B)
    val Crust = Color(0xFF0A0A0B)
    val Mantle = Color(0xFF0C0C0E)
    val Base = Color(0xFF0E0E10)
    val Panel = Color(0xFF141416)
    val PanelRaised = Color(0xFF1B1B1E)
    val PanelHighest = Color(0xFF222226)
    val CardStroke = Color(0xFF29292E)
    val CardStrokeStrong = Color(0xFF3B3B42)
    val Glow = Color(0x22FFFFFF)
    val GlowSoft = Color(0x14FFFFFF)
    val GlowWarm = Color(0x14FFFFFF)
    val Surface0 = Color(0xFF17171A)
    val Surface1 = Color(0xFF1E1E22)
    val Surface2 = Color(0xFF28282D)
    val Overlay0 = Color(0xFF696973)
    val Overlay1 = Color(0xFF8A8A94)
    val Overlay2 = Color(0xFFA6A6AE)
    val Subtext0 = Color(0xFF9B9BA5)
    val Subtext1 = Color(0xFFC9C9D1)
    val Text = Color(0xFFF2EEE4)
    val Lavender = Color(0xFFC4B5FD)
    val Blue = Color(0xFF7C9EFF)
    val Sapphire = Color(0xFF8AB4F8)
    val Sky = Color(0xFF9BD7FF)
    val Teal = Color(0xFF5FE0C8)
    val Green = Color(0xFF79E6C4)
    val Yellow = Color(0xFFF2B53C)
    val Peach = Color(0xFFF4B860)
    val Maroon = Color(0xFFE0A3A3)
    val Red = Color(0xFFFF6B6B)
    val Mauve = Color(0xFFC9A7EB)
    val Pink = Color(0xFFFF6A4D)
    val Flamingo = Color(0xFFE8B4B8)
    val Rosewater = Color(0xFFF2EEE4)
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
    primaryContainer = DoraPalette.Pink.copy(alpha = 0.12f),
    onPrimaryContainer = DoraPalette.Pink,
    secondary = DoraPalette.Peach,
    onSecondary = DoraPalette.Crust,
    secondaryContainer = DoraPalette.Peach.copy(alpha = 0.12f),
    onSecondaryContainer = DoraPalette.Peach,
    tertiary = DoraPalette.Sky,
    onTertiary = DoraPalette.Crust,
    tertiaryContainer = DoraPalette.Sky.copy(alpha = 0.12f),
    onTertiaryContainer = DoraPalette.Sky,
    error = DoraPalette.Red,
    onError = DoraPalette.Crust,
    errorContainer = DoraPalette.Red.copy(alpha = 0.22f),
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
    onPrimary = Color(0xFF000000),
    primaryContainer = DoraPalette.Pink,
    onPrimaryContainer = Color(0xFF000000),
    secondary = DoraPalette.Green,
    onSecondary = Color(0xFF000000),
    secondaryContainer = DoraPalette.Green,
    onSecondaryContainer = Color(0xFF000000),
    tertiary = DoraPalette.Peach,
    onTertiary = Color(0xFF000000),
    tertiaryContainer = DoraPalette.Peach,
    onTertiaryContainer = Color(0xFF000000),
    error = DoraPalette.Red,
    onError = Color(0xFF000000),
    errorContainer = DoraPalette.Red,
    onErrorContainer = Color(0xFF000000),
    background = Color(0xFF000000),
    onBackground = Color(0xFFFFFFFF),
    surface = Color(0xFF050505),
    onSurface = Color(0xFFFFFFFF),
    surfaceVariant = Color(0xFF121212),
    onSurfaceVariant = Color(0xFFF7F7F7),
    outline = Color(0xFFF7F7F7),
    outlineVariant = Color(0xFFD4D4D4),
    inverseSurface = Color(0xFFFFFFFF),
    inverseOnSurface = Color(0xFF000000),
    inversePrimary = DoraPalette.Pink,
    surfaceDim = Color(0xFF000000),
    surfaceBright = Color(0xFF1C1C1C),
    surfaceContainerLowest = Color(0xFF000000),
    surfaceContainerLow = Color(0xFF050505),
    surfaceContainer = Color(0xFF0A0A0A),
    surfaceContainerHigh = Color(0xFF121212),
    surfaceContainerHighest = Color(0xFF1C1C1C)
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
            background = Color(0xFF000000),
            backgroundMid = Color(0xFF000000),
            panel = Color(0xFF050505),
            panelRaised = Color(0xFF0A0A0A),
            panelHighest = Color(0xFF141414),
            cardStroke = Color(0xFF9C9C9C),
            cardStrokeStrong = Color(0xFFF7F7F7),
            text = Color(0xFFFFFFFF),
            subtext = Color(0xFFF7F7F7),
            subtextStrong = Color(0xFFFFFFFF),
            disabledText = Color(0xFFDFDFDF),
            accent = Color(0xFFF7F7F7),
            accentSecondary = Color(0xFFD4D4D4),
            success = DoraPalette.Green,
            warning = DoraPalette.Yellow,
            danger = DoraPalette.Red,
            focusRing = Color(0xFFFFFFFF),
            canvas = Color(0xFF000000),
            selectedSurface = Color(0xFFF7F7F7),
            disabledSurface = Color(0xFF141414),
            surfaceBase = Color(0xFF050505),
            surfaceLow = Color(0xFF0A0A0A),
            surface = Color(0xFF141414),
            surfaceHigh = Color(0xFF1C1C1C),
            overlay = Color(0xFFB0B0B0),
            overlayStrong = Color(0xFFF7F7F7),
            onAccent = Color(0xFF000000),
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
            warning = DoraPalette.Yellow,
            danger = DoraPalette.Red,
            focusRing = DoraPalette.Pink,
            canvas = Color(0xFF000000),
            selectedSurface = DoraPalette.Pink.copy(alpha = 0.14f),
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
    accentHex: String? = null,
    content: @Composable () -> Unit
) {
    val resolvedMode = DoraeffectzThemeDefaults.resolveMode(appearanceMode)
    val baseColors = DoraeffectzThemeDefaults.colorsFor(resolvedMode)
    val themedColors = AccentPalettePolicy.apply(baseColors, accentHex)
    val baseScheme = DoraeffectzThemeDefaults.colorSchemeFor(resolvedMode)
    val themedScheme = if (themedColors == baseColors) {
        baseScheme
    } else {
        AccentPalettePolicy.applyToColorScheme(baseScheme, themedColors)
    }
    CompositionLocalProvider(LocalDoraeffectzColors provides themedColors) {
        MaterialTheme(
            colorScheme = themedScheme,
            typography = DoraeffectzTypography,
            shapes = DoraeffectzShapes,
            content = content
        )
    }
}
