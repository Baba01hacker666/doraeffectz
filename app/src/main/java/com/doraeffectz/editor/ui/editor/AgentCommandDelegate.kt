package com.doraeffectz.editor.ui.editor

import android.content.Context
import com.doraeffectz.editor.R
import com.doraeffectz.editor.engine.AgentAction
import com.doraeffectz.editor.engine.AgentCommandFailure
import com.doraeffectz.editor.engine.AgentCommandParseResult
import com.doraeffectz.editor.engine.AgentCommandParser

/**
 * Runs local editing-agent commands through the same undo-safe editor
 * mutations as the manual controls. Lives outside EditorViewModel so the
 * coordinator stays within its reviewed ownership budget.
 */
class AgentCommandDelegate(
    private val viewModel: EditorViewModel,
    private val context: Context
) {
    fun execute(raw: String): Boolean {
        return when (val result = AgentCommandParser.parse(raw)) {
            is AgentCommandParseResult.Failure -> {
                viewModel.showToast(context.getString(failureMessage(result.reason)))
                false
            }
            is AgentCommandParseResult.Success -> {
                if (apply(result.action)) {
                    viewModel.showToast(context.getString(R.string.agent_command_applied_toast))
                    true
                } else {
                    viewModel.showToast(context.getString(R.string.agent_command_needs_clip_toast))
                    false
                }
            }
        }
    }

    private fun failureMessage(reason: AgentCommandFailure): Int = when (reason) {
        AgentCommandFailure.EMPTY -> R.string.agent_command_empty_toast
        AgentCommandFailure.UNKNOWN_COMMAND -> R.string.agent_command_unknown_toast
        AgentCommandFailure.INVALID_ARGUMENT -> R.string.agent_command_invalid_toast
        AgentCommandFailure.MISSING_ARGUMENT -> R.string.agent_command_missing_toast
    }

    private fun apply(action: AgentAction): Boolean {
        val selectedClipId = viewModel.state.value.selectedClipId
        return when (action) {
            is AgentAction.AddMarker -> {
                viewModel.addTimelineMarker(action.label)
                true
            }
            AgentAction.Split -> withSelectedClip(selectedClipId) {
                viewModel.splitClipAtPlayhead()
            }
            AgentAction.Duplicate -> withSelectedClip(selectedClipId) {
                viewModel.duplicateSelectedClip()
            }
            AgentAction.Delete -> withSelectedClip(selectedClipId) {
                viewModel.deleteSelectedClip()
            }
            is AgentAction.SetSpeed -> withSelectedClip(selectedClipId) {
                viewModel.beginSpeedChange()
                viewModel.setClipSpeed(selectedClipId!!, action.speed)
                viewModel.endSpeedChange()
            }
            is AgentAction.SetVolume -> withSelectedClip(selectedClipId) {
                viewModel.beginVolumeChange()
                viewModel.setClipVolume(selectedClipId!!, action.volume)
                viewModel.endVolumeChange()
            }
            is AgentAction.SetFadeIn -> withSelectedClip(selectedClipId) {
                viewModel.beginFadeAdjust()
                viewModel.setClipFadeIn(selectedClipId!!, action.durationMs)
                viewModel.endFadeAdjust()
            }
            is AgentAction.SetFadeOut -> withSelectedClip(selectedClipId) {
                viewModel.beginFadeAdjust()
                viewModel.setClipFadeOut(selectedClipId!!, action.durationMs)
                viewModel.endFadeAdjust()
            }
            is AgentAction.Trim -> withSelectedClip(selectedClipId) {
                viewModel.beginTrim()
                viewModel.trimClip(selectedClipId!!, action.startMs, action.endMs)
                viewModel.endTrim()
            }
        }
    }

    private inline fun withSelectedClip(clipId: String?, block: () -> Unit): Boolean {
        if (clipId == null) return false
        block()
        return true
    }
}

fun EditorViewModel.showAgentCommand() = showPanel(PanelId.AGENT_COMMAND)
fun EditorViewModel.hideAgentCommand() = hidePanel(PanelId.AGENT_COMMAND)
fun EditorViewModel.executeAgentCommand(raw: String): Boolean = agentDelegate.execute(raw)
