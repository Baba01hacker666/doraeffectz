package com.doraeffectz.editor.engine

/**
 * Validation and canonical formatting for the optional custom accent color.
 *
 * Settings persist `#RRGGBB`; an empty value selects the Doraeffectz brand
 * accent. Anything malformed is rejected at the storage boundary so corrupt
 * preferences can never leak into the theme.
 */
object AccentColorHex {
    private const val HEX_LENGTH = 6

    fun normalize(input: String): String? {
        val trimmed = input.trim().removePrefix("#").removePrefix("＃")
        if (trimmed.length != HEX_LENGTH) return null
        if (!trimmed.all { it.isDigit() || it.lowercaseChar() in 'a'..'f' }) return null
        return "#${trimmed.uppercase()}"
    }

    fun isBlankOrValid(input: String): Boolean = input.isBlank() || normalize(input) != null

    /** Persisted form: blank clears the override, valid colors are canonical uppercase. */
    fun storageValue(input: String): String = normalize(input) ?: ""
}
