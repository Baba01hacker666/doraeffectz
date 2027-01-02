package com.doraeffectz.editor.ui.theme

import androidx.annotation.StringRes
import androidx.compose.material3.ColorScheme
import androidx.compose.ui.graphics.Color
import com.doraeffectz.editor.R
import com.doraeffectz.editor.engine.AccentColorHex
import kotlin.math.roundToInt

/**
 * Ready-to-use accent presets. The first entry keeps the Doraeffectz brand
 * accent; the rest are neutral studio-safe hues tuned by [AccentPalettePolicy]
 * so every text-on-surface and on-accent pair keeps WCAG AA contrast.
 */
enum class AccentPreset(
    val id: String,
    val hex: String,
    @StringRes val labelRes: Int,
) {
    BRAND("brand", "", R.string.accent_preset_brand),
    BLUE("blue", "#4C8DFF", R.string.accent_preset_blue),
    INDIGO("indigo", "#7C83FF", R.string.accent_preset_indigo),
    PURPLE("purple", "#B06CF5", R.string.accent_preset_purple),
    ROSE("rose", "#F0609E", R.string.accent_preset_rose),
    ORANGE("orange", "#F58A3C", R.string.accent_preset_orange),
    YELLOW("yellow", "#EBC02F", R.string.accent_preset_yellow),
    GREEN("green", "#4CC26A", R.string.accent_preset_green);

    fun matches(storedHex: String): Boolean {
        val normalized = AccentColorHex.normalize(storedHex)
        return if (hex.isEmpty()) normalized == null else normalized == hex
    }
}

/**
 * Applies a custom accent to Doraeffectz's dark semantic tokens. Derived from
 * CanCut's accent contrast policy idea (lighten the accent until it reads on
 * every panel, then pick black/white on-accent text), independently written.
 */
object AccentPalettePolicy {
    const val MIN_TEXT_CONTRAST = 4.5
    private val White = Color(0xFFFFFFFF)
    private val Black = Color(0xFF000000)

    fun normalizeHex(input: String?): String? =
        input?.takeIf { it.isNotBlank() }?.let(AccentColorHex::normalize)

    fun parseColor(hex: String?): Color? {
        val normalized = normalizeHex(hex) ?: return null
        val rgb = normalized.removePrefix("#").toLong(16)
        val red = ((rgb shr 16) and 0xFF).toInt()
        val green = ((rgb shr 8) and 0xFF).toInt()
        val blue = (rgb and 0xFF).toInt()
        return Color(
            red = red / 255f,
            green = green / 255f,
            blue = blue / 255f,
            alpha = 1f,
        )
    }

    fun contrast(foreground: Color, background: Color): Double =
        DoraeffectzThemeDefaults.contrastRatio(foreground, background)

    fun onAccentColor(accent: Color): Color =
        if (contrast(accent, Black) >= contrast(accent, White)) Black else White

    /**
     * Lighten [hex] toward white in 1% steps until it reaches AA text contrast
     * on every supplied dark surface. Returns null when [hex] is invalid.
     */
    fun accessibleAccent(hex: String, surfaces: List<Color>): Color? {
        val base = parseColor(hex) ?: return null
        for (step in 0..100) {
            val candidate = mix(base, White, step / 100f)
            if (surfaces.all { contrast(candidate, it) >= MIN_TEXT_CONTRAST }) {
                return candidate
            }
        }
        return White
    }

    fun apply(colors: DoraeffectzSemanticColors, accentHex: String?): DoraeffectzSemanticColors {
        val normalized = normalizeHex(accentHex) ?: return colors
        val surfaces = listOf(
            colors.panel,
            colors.panelRaised,
            colors.panelHighest,
            colors.background,
            colors.backgroundMid,
        )
        val accent = accessibleAccent(normalized, surfaces) ?: return colors
        return colors.copy(
            accent = accent,
            accentSecondary = mix(accent, White, 0.28f),
            focusRing = accent,
            onAccent = onAccentColor(accent),
            selectedSurface = if (colors.highContrast) accent else accent.copy(alpha = 0.14f),
        )
    }

    fun applyToColorScheme(
        scheme: ColorScheme,
        colors: DoraeffectzSemanticColors,
    ): ColorScheme = scheme.copy(
        primary = colors.accent,
        onPrimary = colors.onAccent,
        primaryContainer = if (colors.highContrast) colors.accent else colors.accent.copy(alpha = 0.12f),
        onPrimaryContainer = if (colors.highContrast) colors.onAccent else colors.accent,
        inversePrimary = colors.accent,
    )

    private fun mix(from: Color, to: Color, fraction: Float): Color {
        val k = fraction.coerceIn(0f, 1f)
        return Color(
            red = mixChannel(from.red, to.red, k),
            green = mixChannel(from.green, to.green, k),
            blue = mixChannel(from.blue, to.blue, k),
            alpha = 1f,
        )
    }

    private fun mixChannel(from: Float, to: Float, k: Float): Float =
        ((from + (to - from) * k) * 255f).roundToInt().coerceIn(0, 255) / 255f
}
