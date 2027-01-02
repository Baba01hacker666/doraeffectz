package com.doraeffectz.editor.ui.editor

import androidx.annotation.StringRes
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import com.doraeffectz.editor.ui.icons.Icons
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import com.doraeffectz.editor.R
import com.doraeffectz.editor.engine.AgentCommandParser
import com.doraeffectz.editor.ui.theme.DoraeffectzPrimaryButton
import com.doraeffectz.editor.ui.theme.DoraeffectzSecondaryButton
import com.doraeffectz.editor.ui.theme.LocalDoraeffectzColors
import com.doraeffectz.editor.ui.theme.Radius

data class CommandEntry(
    val actionId: String,
    val icon: ImageVector,
    @StringRes val labelRes: Int,
    val category: String,
    val requiresClip: Boolean = false
)

object CommandRegistry {

    fun allCommands(): List<CommandEntry> = buildList {
        addTextCommands()
        addEditCommands()
        addMotionCommands()
        addColorCommands()
        addAiCommands()
        addToolCommands()
        addProjectCommands()
    }

    private fun MutableList<CommandEntry>.addTextCommands() {
        val cat = "Text"
        add(CommandEntry("add_text", Icons.Default.Title, R.string.tool_add_text, cat))
        add(CommandEntry("text_templates", Icons.Default.Dashboard, R.string.tool_text_templates, cat))
        add(CommandEntry("captions", Icons.Default.ClosedCaption, R.string.tool_captions, cat, requiresClip = true))
        add(CommandEntry("caption_styles", Icons.Default.Subtitles, R.string.tool_caption_styles, cat))
        add(CommandEntry("stickers", Icons.Default.EmojiEmotions, R.string.tool_stickers, cat))
        add(CommandEntry("tts", Icons.Default.RecordVoiceOver, R.string.tool_text_to_speech, cat))
    }

    private fun MutableList<CommandEntry>.addEditCommands() {
        val cat = "Edit"
        add(CommandEntry("split", Icons.AutoMirrored.Filled.CallSplit, R.string.tool_split, cat, requiresClip = true))
        add(CommandEntry("trim", Icons.Default.ContentCut, R.string.tool_trim, cat, requiresClip = true))
        add(CommandEntry("merge", Icons.Default.Compress, R.string.tool_merge_next, cat, requiresClip = true))
        add(CommandEntry("duplicate", Icons.Default.ContentCopy, R.string.tool_duplicate, cat, requiresClip = true))
        add(CommandEntry("freeze", Icons.Default.AcUnit, R.string.tool_freeze_frame, cat, requiresClip = true))
        add(CommandEntry("copy_fx", Icons.Default.FileCopy, R.string.tool_copy_effects, cat, requiresClip = true))
        add(CommandEntry("paste_fx", Icons.Default.ContentPaste, R.string.tool_paste_effects, cat, requiresClip = true))
        add(CommandEntry("effect_library", Icons.Default.CollectionsBookmark, R.string.effect_library_title, cat))
        add(CommandEntry("speed_presets", Icons.Default.Speed, R.string.tool_speed_presets, cat, requiresClip = true))
        add(CommandEntry("group", Icons.Default.GroupWork, R.string.tool_group, cat, requiresClip = true))
        add(CommandEntry("ungroup", Icons.Default.Workspaces, R.string.tool_ungroup, cat, requiresClip = true))
        add(CommandEntry("draw", Icons.Default.Draw, R.string.tool_draw, cat))
    }

    private fun MutableList<CommandEntry>.addMotionCommands() {
        val cat = "Motion"
        add(CommandEntry("transform", Icons.Default.Transform, R.string.tool_submenu_transform, cat, requiresClip = true))
        add(CommandEntry("keyframes", Icons.Default.Timeline, R.string.tool_keyframes, cat, requiresClip = true))
        add(CommandEntry("pip", Icons.Default.PictureInPicture, R.string.tool_pip, cat, requiresClip = true))
        add(CommandEntry("chroma_key", Icons.Default.Deblur, R.string.tool_chroma_key, cat, requiresClip = true))
    }

    private fun MutableList<CommandEntry>.addColorCommands() {
        val cat = "Color"
        add(CommandEntry("color_grade", Icons.Default.Palette, R.string.tool_color_grade, cat, requiresClip = true))
        add(CommandEntry("audio_norm", Icons.AutoMirrored.Filled.VolumeUp, R.string.tool_normalize_audio, cat, requiresClip = true))
    }

    private fun MutableList<CommandEntry>.addAiCommands() {
        val cat = "AI"
        add(CommandEntry("ai_hub", Icons.Default.AutoAwesome, R.string.tool_ai_hub, cat))
        add(CommandEntry("cut_assistant", Icons.Default.ContentCut, R.string.tool_cut_assistant, cat))
        add(CommandEntry("scene_detect", Icons.Default.ContentCut, R.string.tool_scene_detect, cat, requiresClip = true))
        add(CommandEntry("remove_bg", Icons.Default.Wallpaper, R.string.tool_remove_bg, cat, requiresClip = true))
        add(CommandEntry("bg_replace", Icons.Default.PhotoFilter, R.string.tool_replace_bg, cat, requiresClip = true))
        add(CommandEntry("face_track", Icons.Default.Face, R.string.tool_face_track, cat, requiresClip = true))
        add(CommandEntry("smart_crop", Icons.Default.Crop, R.string.tool_smart_crop, cat, requiresClip = true))
        add(CommandEntry("smart_reframe", Icons.Default.CropRotate, R.string.tool_smart_reframe, cat, requiresClip = true))
        add(CommandEntry("stabilize", Icons.Default.Straighten, R.string.tool_stabilize, cat, requiresClip = true))
        add(CommandEntry("denoise", Icons.AutoMirrored.Filled.VolumeOff, R.string.tool_denoise, cat, requiresClip = true))
        add(CommandEntry("auto_captions", Icons.Default.ClosedCaption, R.string.tool_auto_captions, cat, requiresClip = true))
        add(CommandEntry("auto_color", Icons.Default.Palette, R.string.tool_auto_color, cat, requiresClip = true))
        add(CommandEntry("style_transfer", Icons.Default.Style, R.string.tool_style_transfer, cat, requiresClip = true))
        add(CommandEntry("object_remove", Icons.Default.HideImage, R.string.tool_object_remove, cat, requiresClip = true))
        add(CommandEntry("upscale", Icons.Default.ZoomIn, R.string.tool_upscale_4k, cat, requiresClip = true))
        add(CommandEntry("frame_interp", Icons.Default.SlowMotionVideo, R.string.tool_frame_interp, cat, requiresClip = true))
        add(CommandEntry("filler_removal", Icons.Default.ContentCut, R.string.tool_remove_fillers, cat, requiresClip = true))
        add(CommandEntry("noise_reduction", Icons.Default.GraphicEq, R.string.tool_reduce_noise, cat, requiresClip = true))
        add(CommandEntry("auto_edit", Icons.Default.AutoFixHigh, R.string.tool_auto_edit, cat))
        add(CommandEntry("beat_sync", Icons.Default.MusicNote, R.string.tool_beat_sync, cat))
        add(CommandEntry("agent_command", Icons.Default.Code, R.string.tool_ai_agent_command, cat))
    }

    private fun MutableList<CommandEntry>.addToolCommands() {
        val cat = "Tools"
        add(CommandEntry("audio_mixer", Icons.Default.Equalizer, R.string.tool_audio_mixer, cat))
        add(CommandEntry("beat_detect", Icons.Default.GraphicEq, R.string.tool_beat_detect, cat))
        add(CommandEntry("auto_duck", Icons.Default.RecordVoiceOver, R.string.tool_auto_duck, cat))
        add(CommandEntry("scopes", Icons.Default.Insights, R.string.tool_video_scopes, cat))
        add(CommandEntry("chapters", Icons.Default.Bookmarks, R.string.tool_chapters, cat))
        add(CommandEntry("media_manager", Icons.Default.FolderOpen, R.string.tool_media_manager, cat))
        add(CommandEntry("batch_export", Icons.Default.DynamicFeed, R.string.tool_batch_export, cat))
        add(CommandEntry("archive", Icons.Default.Archive, R.string.tool_project_archive, cat))
        add(CommandEntry("multi_cam", Icons.Default.Videocam, R.string.tool_multi_cam, cat))
        add(CommandEntry("marker_list", Icons.Default.BookmarkBorder, R.string.tool_marker_list, cat))
    }

    private fun MutableList<CommandEntry>.addProjectCommands() {
        val cat = "Project"
        add(CommandEntry("add_media", Icons.Default.Add, R.string.tool_add_media, cat))
        add(CommandEntry("export", Icons.Default.Upload, R.string.tool_export, cat))
        add(CommandEntry("undo", Icons.AutoMirrored.Filled.Undo, R.string.tool_undo, cat))
        add(CommandEntry("redo", Icons.AutoMirrored.Filled.Redo, R.string.tool_redo, cat))
        add(CommandEntry("multi_delete", Icons.Default.Delete, R.string.editor_delete, "Batch", requiresClip = true))
        add(CommandEntry("multi_paste_fx", Icons.Default.ContentPaste, R.string.editor_paste_fx, "Batch", requiresClip = true))
    }

    fun fuzzyMatch(query: String, label: String): Boolean {
        if (query.isBlank()) return true
        val q = query.lowercase()
        val l = label.lowercase()
        if (l.contains(q)) return true
        var qi = 0
        for (c in l) {
            if (qi < q.length && c == q[qi]) qi++
        }
        return qi >= q.length
    }
}

@Composable
fun AgentCommandSheet(
    hasSelectedClip: Boolean,
    onRunCommand: (String) -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalDoraeffectzColors.current
    var command by rememberSaveable { mutableStateOf("") }
    val examples = remember { AgentCommandParser.syntaxHints() }

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(topStart = 12.dp, topEnd = 12.dp),
        color = colors.panel
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.Code,
                    contentDescription = null,
                    tint = colors.accent,
                    modifier = Modifier.size(22.dp)
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.agent_command_title),
                        style = MaterialTheme.typography.titleMedium,
                        color = colors.text,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = stringResource(R.string.agent_command_subtitle),
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.subtext,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            OutlinedTextField(
                value = command,
                onValueChange = { command = it.take(200) },
                modifier = Modifier.fillMaxWidth(),
                label = { Text(stringResource(R.string.agent_command_input_label)) },
                placeholder = { Text(stringResource(R.string.agent_command_input_hint)) },
                singleLine = true,
                shape = RoundedCornerShape(Radius.sm),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = colors.text,
                    unfocusedTextColor = colors.text,
                    cursorColor = colors.accent,
                    focusedBorderColor = colors.accent,
                    unfocusedBorderColor = colors.cardStroke,
                    focusedContainerColor = colors.panelRaised,
                    unfocusedContainerColor = colors.panelRaised,
                    focusedLabelColor = colors.accent,
                    unfocusedLabelColor = colors.subtext,
                    focusedPlaceholderColor = colors.overlayStrong,
                    unfocusedPlaceholderColor = colors.overlayStrong
                )
            )
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = stringResource(R.string.agent_command_help_title),
                    style = MaterialTheme.typography.labelMedium,
                    color = colors.subtext
                )
                Text(
                    text = examples.joinToString("  ·  "),
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.overlayStrong,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis
                )
            }
            if (!hasSelectedClip) {
                Text(
                    text = stringResource(R.string.agent_command_needs_clip_hint),
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.subtext
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                DoraeffectzSecondaryButton(
                    text = stringResource(R.string.agent_command_close),
                    onClick = onDismiss,
                    modifier = Modifier.weight(1f)
                )
                DoraeffectzPrimaryButton(
                    text = stringResource(R.string.agent_command_run),
                    icon = Icons.Default.PlayArrow,
                    onClick = {
                        val trimmed = command.trim()
                        if (trimmed.isNotEmpty()) {
                            onRunCommand(trimmed)
                            command = ""
                        }
                    },
                    enabled = command.isNotBlank(),
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
fun CommandPaletteSheet(
    hasSelectedClip: Boolean,
    onAction: (String) -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    val allCommands = remember { CommandRegistry.allCommands() }
    var query by remember { mutableStateOf("") }
    val focusRequester = remember { FocusRequester() }

    val resolved = allCommands.map { cmd ->
        cmd to stringResource(cmd.labelRes)
    }
    val filtered = remember(query, hasSelectedClip, resolved) {
        if (query.isBlank()) {
            resolved
        } else {
            resolved.filter { (cmd, label) ->
                CommandRegistry.fuzzyMatch(query, label) ||
                    CommandRegistry.fuzzyMatch(query, cmd.category) ||
                    CommandRegistry.fuzzyMatch(query, cmd.actionId)
            }
        }
    }

    LaunchedEffect(Unit) {
        focusRequester.requestFocus()
    }

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(topStart = 12.dp, topEnd = 12.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
        tonalElevation = 4.dp
    ) {
        Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
            TextField(
                value = query,
                onValueChange = { query = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .focusRequester(focusRequester),
                placeholder = { Text(stringResource(R.string.command_palette_search_hint)) },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                singleLine = true,
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = Color.Transparent,
                    unfocusedContainerColor = Color.Transparent,
                    focusedIndicatorColor = MaterialTheme.colorScheme.primary,
                    unfocusedIndicatorColor = Color.Transparent
                )
            )
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 320.dp)
                    .padding(top = 4.dp)
            ) {
                items(filtered, key = { it.first.actionId }) { (cmd, label) ->
                    val enabled = !cmd.requiresClip || hasSelectedClip
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable(enabled = enabled) {
                                onAction(cmd.actionId)
                                onDismiss()
                            }
                            .padding(vertical = 10.dp, horizontal = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = cmd.icon,
                            contentDescription = null,
                            modifier = Modifier.size(22.dp),
                            tint = if (enabled) MaterialTheme.colorScheme.onSurface
                                   else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.35f)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.bodyMedium,
                                color = if (enabled) MaterialTheme.colorScheme.onSurface
                                        else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.35f)
                            )
                            Text(
                                text = cmd.category,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                            )
                        }
                        if (cmd.requiresClip && !hasSelectedClip) {
                            Text(
                                text = "Select clip",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                            )
                        }
                    }
                }
            }
        }
    }
}
