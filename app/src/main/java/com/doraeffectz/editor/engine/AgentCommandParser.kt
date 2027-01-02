package com.doraeffectz.editor.engine

import kotlin.math.abs

/** Structured editing actions accepted from the local editing-agent command bar. */
sealed interface AgentAction {
    data class SetSpeed(val speed: Float) : AgentAction
    data class SetVolume(val volume: Float) : AgentAction
    data class SetFadeIn(val durationMs: Long) : AgentAction
    data class SetFadeOut(val durationMs: Long) : AgentAction
    data class Trim(val startMs: Long?, val endMs: Long?) : AgentAction
    data class AddMarker(val label: String) : AgentAction
    data object Split : AgentAction
    data object Duplicate : AgentAction
    data object Delete : AgentAction
}

enum class AgentCommandFailure { EMPTY, UNKNOWN_COMMAND, INVALID_ARGUMENT, MISSING_ARGUMENT }

sealed interface AgentCommandParseResult {
    data class Success(val action: AgentAction) : AgentCommandParseResult
    data class Failure(val reason: AgentCommandFailure) : AgentCommandParseResult
}

/**
 * Pure parser for the editing-agent command DSL inspired by CanCut's agent
 * command surface. Commands are local, deterministic timeline operations that
 * map onto the same editor mutations as the manual controls, so every action
 * remains undoable and never requires a network model.
 */
object AgentCommandParser {
    const val MIN_SPEED = 0.1f
    const val MAX_SPEED = 100f
    const val MIN_VOLUME = 0f
    const val MAX_VOLUME = 2f
    const val MAX_FADE_MS = 60_000L
    const val MAX_TRIM_MS = 86_400_000L
    const val MAX_MARKER_LABEL = 80

    fun parse(input: String): AgentCommandParseResult {
        val trimmed = input.trim()
        if (trimmed.isEmpty()) return AgentCommandParseResult.Failure(AgentCommandFailure.EMPTY)
        val tokens = trimmed.split(Regex("\\s+"))
        val verb = tokens.first().lowercase()
        val args = tokens.drop(1)
        return when (verb) {
            "speed" -> parseSpeed(args)
            "volume", "vol" -> parseVolume(args)
            "fadein", "fade-in" -> parseFade(args, isIn = true)
            "fadeout", "fade-out" -> parseFade(args, isIn = false)
            "trim" -> parseTrim(args)
            "marker" -> parseMarker(args)
            "split" -> if (args.isEmpty()) success(AgentAction.Split) else invalid()
            "duplicate", "dup" -> if (args.isEmpty()) success(AgentAction.Duplicate) else invalid()
            "delete", "remove" -> if (args.isEmpty()) success(AgentAction.Delete) else invalid()
            else -> AgentCommandParseResult.Failure(AgentCommandFailure.UNKNOWN_COMMAND)
        }
    }

    /** Parses a batch of newline- or semicolon-separated commands in order. */
    fun parseBatch(input: String): List<AgentCommandParseResult> =
        input.split('\n', ';')
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .map(::parse)

    fun syntaxHints(): List<String> = listOf(
        "speed 1.5",
        "volume 80%",
        "fadein 500ms",
        "fadeout 1s",
        "trim 0-5000ms",
        "trim start 500ms",
        "marker Intro",
        "split",
        "duplicate",
        "delete",
    )

    private fun parseSpeed(args: List<String>): AgentCommandParseResult {
        if (args.isEmpty()) return missing()
        if (args.size > 1) return invalid()
        val raw = args.first().removeSuffix("x").removeSuffix("X")
        val percent = raw.endsWith("%")
        val number = (if (percent) raw.dropLast(1) else raw).toFloatOrNull() ?: return invalid()
        if (!number.isFinite()) return invalid()
        val speed = if (percent) number / 100f else number
        if (speed !in MIN_SPEED..MAX_SPEED) return invalid()
        return success(AgentAction.SetSpeed(speed))
    }

    private fun parseVolume(args: List<String>): AgentCommandParseResult {
        if (args.isEmpty()) return missing()
        if (args.size > 1) return invalid()
        val raw = args.first()
        val percent = raw.endsWith("%")
        val number = (if (percent) raw.dropLast(1) else raw).toFloatOrNull() ?: return invalid()
        if (!number.isFinite()) return invalid()
        val volume = if (percent) number / 100f else number
        if (volume !in MIN_VOLUME..MAX_VOLUME) return invalid()
        return success(AgentAction.SetVolume(volume))
    }

    private fun parseFade(args: List<String>, isIn: Boolean): AgentCommandParseResult {
        if (args.isEmpty()) return missing()
        if (args.size > 1) return invalid()
        val millis = parseDurationMs(args.first()) ?: return invalid()
        if (millis > MAX_FADE_MS) return invalid()
        return success(
            if (isIn) AgentAction.SetFadeIn(millis) else AgentAction.SetFadeOut(millis)
        )
    }

    private fun parseTrim(args: List<String>): AgentCommandParseResult {
        if (args.isEmpty()) return missing()
        if (args.size == 1) {
            val range = args.first()
            val parts = range.split('-')
            if (parts.size != 2) return invalid()
            val start = parseDurationMs(parts[0]) ?: return invalid()
            val end = parseDurationMs(parts[1]) ?: return invalid()
            if (start < 0 || end <= start || end > MAX_TRIM_MS) return invalid()
            return success(AgentAction.Trim(start, end))
        }
        if (args.size == 2) {
            val edge = args[0].lowercase()
            val millis = parseDurationMs(args[1]) ?: return invalid()
            if (millis < 0 || millis > MAX_TRIM_MS) return invalid()
            return when (edge) {
                "start", "in" -> success(AgentAction.Trim(millis, null))
                "end", "out" -> success(AgentAction.Trim(null, millis))
                else -> invalid()
            }
        }
        return invalid()
    }

    private fun parseMarker(args: List<String>): AgentCommandParseResult {
        if (args.isEmpty()) return missing()
        val label = args.joinToString(" ").trim()
        if (label.isEmpty() || label.length > MAX_MARKER_LABEL) return invalid()
        return success(AgentAction.AddMarker(label))
    }

    /**
     * Duration grammar: bare numbers are milliseconds; `ms`, `s`, `m` suffixes
     * are accepted. Negative values are rejected.
     */
    fun parseDurationMs(raw: String): Long? {
        val token = raw.trim().lowercase()
        if (token.isEmpty() || token.startsWith("-")) return null
        val (numberPart, multiplier) = when {
            token.endsWith("ms") -> token.dropLast(2) to 1.0
            token.endsWith("s") -> token.dropLast(1) to 1_000.0
            token.endsWith("m") -> token.dropLast(1) to 60_000.0
            else -> token to 1.0
        }
        val number = numberPart.toDoubleOrNull() ?: return null
        if (!number.isFinite() || number < 0.0) return null
        val millis = number * multiplier
        if (!millis.isFinite() || millis > MAX_TRIM_MS.toDouble()) return null
        if (abs(millis - millis.toLong().toDouble()) > 1e-6) return null
        return millis.toLong()
    }

    private fun success(action: AgentAction): AgentCommandParseResult =
        AgentCommandParseResult.Success(action)

    private fun missing(): AgentCommandParseResult =
        AgentCommandParseResult.Failure(AgentCommandFailure.MISSING_ARGUMENT)

    private fun invalid(): AgentCommandParseResult =
        AgentCommandParseResult.Failure(AgentCommandFailure.INVALID_ARGUMENT)
}
