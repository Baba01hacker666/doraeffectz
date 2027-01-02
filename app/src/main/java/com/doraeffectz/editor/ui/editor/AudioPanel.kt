package com.doraeffectz.editor.ui.editor

import com.doraeffectz.editor.ui.theme.DoraeffectzAccents
import com.doraeffectz.editor.ui.theme.DoraeffectzFilterChip
import com.doraeffectz.editor.ui.theme.LocalDoraeffectzColors
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import com.doraeffectz.editor.ui.icons.Icons
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.doraeffectz.editor.R
import com.doraeffectz.editor.engine.ProceduralSound
import com.doraeffectz.editor.engine.ProceduralSoundKind
import com.doraeffectz.editor.engine.ProceduralSoundLibrary
import com.doraeffectz.editor.model.AudioChannelMapping
import com.doraeffectz.editor.model.Clip

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AudioPanel(
    clip: Clip?,
    waveform: List<Float>?,
    onVolumeChanged: (Float) -> Unit,
    modifier: Modifier = Modifier,
    onVolumeDragStarted: () -> Unit = {},
    onVolumeDragEnded: () -> Unit = {},
    onFadeInChanged: (Long) -> Unit,
    onFadeOutChanged: (Long) -> Unit,
    onFadeDragStarted: () -> Unit = {},
    onFadeDragEnded: () -> Unit = {},
    onStartVoiceover: () -> Unit,
    onClose: () -> Unit,
    channelMapping: AudioChannelMapping = AudioChannelMapping.PASS_THROUGH,
    onChannelMappingChanged: (AudioChannelMapping) -> Unit = {},
    onSplitChannelsToMono: () -> Unit = {},
    onAddProceduralSound: (ProceduralSound) -> Unit = {}
) {
    val semanticColors = LocalDoraeffectzColors.current
    PremiumEditorPanel(
        title = stringResource(R.string.audio_title),
        subtitle = stringResource(R.string.panel_audio_subtitle),
        icon = Icons.Default.GraphicEq,
        accent = DoraeffectzAccents.Green,
        onClose = onClose,
        closeContentDescription = stringResource(R.string.cd_close_audio_panel),
        modifier = modifier,
        scrollable = true
    ) {
        ProceduralSoundLibraryCard(onAddProceduralSound = onAddProceduralSound)
        Spacer(modifier = Modifier.height(12.dp))

        if (clip == null) {
            PremiumPanelCard(accent = DoraeffectzAccents.Sapphire) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(semanticColors.panel),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Default.LibraryMusic,
                            contentDescription = stringResource(R.string.audio_select_clip),
                            tint = DoraeffectzAccents.Sapphire,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Text(
                        text = stringResource(R.string.audio_select_clip),
                        color = semanticColors.text,
                        style = MaterialTheme.typography.titleMedium
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = stringResource(R.string.audio_select_clip_description),
                        color = semanticColors.subtext,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
            return@PremiumEditorPanel
        }

        val clipDuration = clip.durationMs.toFloat().coerceAtLeast(100f)
        val fadeOutMs = clip.fadeOutMs.toFloat()
        val fadeInMs = clip.fadeInMs.toFloat()
        val fadeInMax = (clipDuration - fadeOutMs).coerceAtLeast(0f)
        val fadeOutMax = (clipDuration - fadeInMs).coerceAtLeast(0f)

        PremiumPanelCard(accent = DoraeffectzAccents.Green) {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                PremiumPanelPill(
                    text = stringResource(R.string.audio_clip_duration, formatTimestamp(clip.durationMs)),
                    accent = DoraeffectzAccents.Sapphire
                )
                PremiumPanelPill(
                    text = "${(clip.volume * 100).toInt()}%",
                    accent = DoraeffectzAccents.Rosewater
                )
                PremiumPanelPill(
                    text = if (!waveform.isNullOrEmpty()) {
                        stringResource(R.string.audio_waveform_ready)
                    } else {
                        stringResource(R.string.audio_waveform_pending)
                    },
                    accent = if (!waveform.isNullOrEmpty()) DoraeffectzAccents.Green else semanticColors.overlayStrong
                )
            }

            if (waveform != null && waveform.isNotEmpty()) {
                Text(
                    text = stringResource(R.string.audio_waveform_label),
                    color = DoraeffectzAccents.Rosewater,
                    style = MaterialTheme.typography.labelLarge
                )
                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(88.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(semanticColors.panel)
                        .padding(horizontal = 8.dp, vertical = 10.dp)
                ) {
                    drawWaveform(waveform, DoraeffectzAccents.Green)
                    if (clip.fadeInMs > 0 || clip.fadeOutMs > 0) {
                        drawFadeEnvelope(clip.fadeInMs, clip.fadeOutMs, clip.durationMs.coerceAtLeast(1L), DoraeffectzAccents.Mauve)
                    }
                }
            } else {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    color = semanticColors.panelRaised,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, semanticColors.cardStroke)
                ) {
                    Text(
                        text = stringResource(R.string.audio_waveform_pending_description),
                        color = semanticColors.subtext,
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        PremiumPanelCard(accent = DoraeffectzAccents.Mauve) {
            EffectSlider(
                label = stringResource(R.string.audio_volume),
                value = clip.volume,
                min = 0f,
                max = 2f,
                onDragStarted = onVolumeDragStarted,
                onDragEnded = onVolumeDragEnded,
                onValueChange = onVolumeChanged
            )
            EffectSlider(
                label = stringResource(R.string.audio_fade_in),
                value = fadeInMs,
                min = 0f,
                max = fadeInMax,
                onDragStarted = onFadeDragStarted,
                onDragEnded = onFadeDragEnded,
                onValueChange = { onFadeInChanged(it.toLong()) }
            )
            EffectSlider(
                label = stringResource(R.string.audio_fade_out),
                value = fadeOutMs,
                min = 0f,
                max = fadeOutMax,
                onDragStarted = onFadeDragStarted,
                onDragEnded = onFadeDragEnded,
                onValueChange = { onFadeOutChanged(it.toLong()) }
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        AudioChannelRoutingCard(
            mapping = channelMapping,
            onMappingChanged = onChannelMappingChanged,
            onSplitToMono = onSplitChannelsToMono
        )

        Spacer(modifier = Modifier.height(12.dp))

        PremiumPanelCard(accent = DoraeffectzAccents.Rosewater) {
            Text(
                text = stringResource(R.string.audio_voiceover),
                style = MaterialTheme.typography.titleMedium,
                color = semanticColors.text
            )
            Text(
                text = stringResource(R.string.audio_voiceover_description),
                style = MaterialTheme.typography.bodyMedium,
                color = semanticColors.subtext
            )

            Button(
                onClick = onStartVoiceover,
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = DoraeffectzAccents.Rosewater,
                    contentColor = semanticColors.background
                ),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(
                    Icons.Default.Mic,
                    contentDescription = stringResource(R.string.audio_record_voiceover),
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = stringResource(R.string.audio_record_voiceover),
                    style = MaterialTheme.typography.titleSmall
                )
            }
        }
    }
}

private fun DrawScope.drawFadeEnvelope(fadeInMs: Long, fadeOutMs: Long, durationMs: Long, color: Color) {
    if (durationMs <= 10) return // Guard against tiny durations causing extreme path values
    val path = Path()
    val w = size.width
    val h = size.height

    path.moveTo(0f, h) // bottom-left

    // Fade-in: ramp up
    if (fadeInMs > 0) {
        val fadeInX = (fadeInMs.toFloat() / durationMs) * w
        path.lineTo(0f, h) // start at full fade (bottom = full volume shown inverted for overlay)
        path.lineTo(fadeInX, 0f) // ramp to top
    } else {
        path.lineTo(0f, 0f)
    }

    // Fade-out: ramp down
    if (fadeOutMs > 0) {
        val fadeOutStartX = ((durationMs - fadeOutMs).toFloat() / durationMs) * w
        path.lineTo(fadeOutStartX, 0f)
        path.lineTo(w, h)
    } else {
        path.lineTo(w, 0f)
        path.lineTo(w, h)
    }

    path.close()

    // Draw the envelope line (not filled, just the envelope shape)
    val strokePath = Path()
    if (fadeInMs > 0) {
        val fadeInX = (fadeInMs.toFloat() / durationMs) * w
        strokePath.moveTo(0f, h)
        strokePath.lineTo(fadeInX, 0f)
    }
    if (fadeOutMs > 0) {
        val fadeOutStartX = ((durationMs - fadeOutMs).toFloat() / durationMs) * w
        if (fadeInMs <= 0) strokePath.moveTo(fadeOutStartX, 0f)
        else strokePath.lineTo(fadeOutStartX, 0f)
        strokePath.lineTo(w, h)
    }

    drawPath(
        path = strokePath,
        color = color,
        style = androidx.compose.ui.graphics.drawscope.Stroke(width = 2f)
    )
    // Dim region outside envelope
    drawPath(
        path = path,
        color = color.copy(alpha = 0.1f)
    )
}

private fun DrawScope.drawWaveform(waveform: List<Float>, color: Color) {
    val centerY = size.height / 2f
    val barWidth = size.width / waveform.size
    val maxBarHeight = size.height * 0.8f

    for (i in waveform.indices) {
        val x = i * barWidth
        val amplitude = waveform[i].coerceIn(0f, 1f)
        val barHeight = amplitude * maxBarHeight
        val top = centerY - barHeight / 2f

        drawRect(
            color = color.copy(alpha = 0.4f + amplitude * 0.6f),
            topLeft = Offset(x, top),
            size = Size(barWidth * 0.7f, barHeight)
        )
    }
}

@Composable
fun VoiceoverRecorder(
    isRecording: Boolean,
    recordingDurationMs: Long,
    onStartRecording: () -> Unit,
    onStopRecording: () -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
    permissionNotice: MicPermissionNotice? = null,
    onPermissionNoticeAction: () -> Unit = {}
) {
    val semanticColors = LocalDoraeffectzColors.current
    val recordingControlDescription = if (isRecording) {
        stringResource(R.string.audio_tap_to_stop)
    } else {
        stringResource(R.string.audio_tap_to_record)
    }
    PremiumEditorPanel(
        title = stringResource(R.string.audio_voiceover),
        subtitle = stringResource(R.string.panel_voiceover_subtitle),
        icon = Icons.Default.Mic,
        accent = if (isRecording) DoraeffectzAccents.Red else DoraeffectzAccents.Sapphire,
        onClose = onClose,
        closeContentDescription = stringResource(R.string.audio_voiceover_close_cd),
        modifier = modifier,
        scrollable = true
    ) {
        PremiumPanelCard(accent = if (isRecording) DoraeffectzAccents.Red else DoraeffectzAccents.Sapphire) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                PremiumPanelPill(
                    text = if (isRecording) {
                        stringResource(R.string.audio_status_recording)
                    } else {
                        stringResource(R.string.audio_status_ready)
                    },
                    accent = if (isRecording) DoraeffectzAccents.Red else DoraeffectzAccents.Sapphire
                )

                Text(
                    text = formatTimestamp(recordingDurationMs),
                    color = if (isRecording) DoraeffectzAccents.Rosewater else semanticColors.text,
                    style = MaterialTheme.typography.displayMedium
                )

                Box(
                    modifier = Modifier
                        .size(112.dp)
                        .clip(CircleShape)
                        .background(
                            if (isRecording) DoraeffectzAccents.Red.copy(alpha = 0.14f)
                            else semanticColors.panel
                        )
                        .border(
                            width = 2.dp,
                            color = if (isRecording) DoraeffectzAccents.Red.copy(alpha = 0.7f) else semanticColors.cardStrokeStrong,
                            shape = CircleShape
                        )
                        .semantics {
                            contentDescription = recordingControlDescription
                        }
                        .clickable {
                            if (isRecording) onStopRecording() else onStartRecording()
                        },
                    contentAlignment = Alignment.Center
                ) {
                    if (isRecording) {
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(DoraeffectzAccents.Red)
                        )
                    } else {
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .clip(CircleShape)
                                .background(DoraeffectzAccents.Red)
                        )
                    }
                }

                Text(
                    text = if (isRecording) stringResource(R.string.audio_tap_to_stop) else stringResource(R.string.audio_tap_to_record),
                    color = semanticColors.subtext,
                    style = MaterialTheme.typography.bodyMedium
                )

                if (permissionNotice != null && !isRecording) {
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = stringResource(
                            if (permissionNotice == MicPermissionNotice.EXPLAIN) {
                                R.string.voiceover_mic_explain
                            } else {
                                R.string.voiceover_mic_blocked
                            }
                        ),
                        color = semanticColors.text,
                        style = MaterialTheme.typography.bodyMedium,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedButton(
                        onClick = onPermissionNoticeAction,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, DoraeffectzAccents.Sapphire.copy(alpha = 0.5f))
                    ) {
                        Text(
                            text = stringResource(
                                if (permissionNotice == MicPermissionNotice.EXPLAIN) {
                                    R.string.voiceover_mic_allow
                                } else {
                                    R.string.voiceover_mic_open_settings
                                }
                            ),
                            color = DoraeffectzAccents.Sapphire,
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedButton(
            onClick = onClose,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(1.dp, semanticColors.cardStroke),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = semanticColors.subtext)
        ) {
            Text(
                text = stringResource(R.string.audio_cancel),
                color = semanticColors.subtext,
                style = MaterialTheme.typography.labelLarge
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ProceduralSoundLibraryCard(
    onAddProceduralSound: (ProceduralSound) -> Unit
) {
    val semanticColors = LocalDoraeffectzColors.current
    PremiumPanelCard(accent = DoraeffectzAccents.Mauve) {
        Text(
            text = stringResource(R.string.audio_sound_library_title),
            color = semanticColors.text,
            style = MaterialTheme.typography.titleMedium
        )
        Text(
            text = stringResource(R.string.audio_sound_library_description),
            color = semanticColors.subtext,
            style = MaterialTheme.typography.bodyMedium
        )
        ProceduralSoundGroup(
            title = stringResource(R.string.audio_sound_section_music),
            sounds = ProceduralSoundLibrary.ofKind(ProceduralSoundKind.MUSIC),
            accent = DoraeffectzAccents.Teal,
            onAddProceduralSound = onAddProceduralSound
        )
        ProceduralSoundGroup(
            title = stringResource(R.string.audio_sound_section_sfx),
            sounds = ProceduralSoundLibrary.ofKind(ProceduralSoundKind.SFX),
            accent = DoraeffectzAccents.Peach,
            onAddProceduralSound = onAddProceduralSound
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ProceduralSoundGroup(
    title: String,
    sounds: List<ProceduralSound>,
    accent: Color,
    onAddProceduralSound: (ProceduralSound) -> Unit
) {
    val semanticColors = LocalDoraeffectzColors.current
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(
            text = title,
            color = semanticColors.subtextStrong,
            style = MaterialTheme.typography.labelLarge
        )
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            sounds.forEach { sound ->
                DoraeffectzFilterChip(
                    text = stringResource(sound.labelRes),
                    selected = false,
                    onClick = { onAddProceduralSound(sound) },
                    accent = accent,
                    icon = Icons.Default.Add
                )
            }
        }
    }
}
