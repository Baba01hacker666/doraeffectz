package com.doraeffectz.editor.ui.editor

import android.graphics.Typeface
import androidx.compose.ui.text.font.FontFamily

/**
 * Resolves a text overlay's stored font family into a Compose [FontFamily]
 * for the live editor preview.
 *
 * Imported fonts are keyed as `custom:<file>` and resolved through
 * [resolveTypeface] so the preview matches the exported glyphs instead of
 * falling back to sans-serif. Missing or non-custom families fall back to the
 * closest system family.
 */
internal fun previewFontFamily(
    family: String,
    resolveTypeface: (String) -> Typeface? = { null },
): FontFamily {
    resolveTypeface(family)?.let { return FontFamily(it) }
    return when (family) {
        "serif" -> FontFamily.Serif
        "monospace" -> FontFamily.Monospace
        "cursive" -> FontFamily.Cursive
        "sans-serif-condensed", "sans-serif-medium" ->
            FontFamily(Typeface.create(family, Typeface.NORMAL))
        else -> FontFamily.SansSerif
    }
}
