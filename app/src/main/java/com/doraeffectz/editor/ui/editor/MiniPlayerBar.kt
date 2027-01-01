package com.doraeffectz.editor.ui.editor

import com.doraeffectz.editor.ui.theme.DoraeffectzAccents
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.doraeffectz.editor.R
import com.doraeffectz.editor.ui.theme.DoraeffectzChromeIconButton
import com.doraeffectz.editor.ui.theme.LocalDoraeffectzColors
import com.doraeffectz.editor.ui.theme.Radius
import com.doraeffectz.editor.ui.theme.TouchTarget

@Composable
fun MiniPlayerBar(
    isPlaying: Boolean,
    playheadMs: Long,
    totalDurationMs: Long,
    onTogglePlayback: () -> Unit,
    onSeek: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    val semanticColors = LocalDoraeffectzColors.current
    val colors = LocalDoraeffectzColors.current
    val progress = if (totalDurationMs > 0L) {
        (playheadMs.toFloat() / totalDurationMs.toFloat()).coerceIn(0f, 1f)
    } else {
        0f
    }

    Surface(
        modifier = modifier.fillMaxWidth(),
        color = colors.panel,
        shape = RoundedCornerShape(topStart = Radius.lg, topEnd = Radius.lg),
        border = androidx.compose.foundation.BorderStroke(
            1.dp,
            if (colors.highContrast) colors.cardStrokeStrong else colors.cardStroke.copy(alpha = 0.9f)
        )
    ) {
        Row(
            modifier = Modifier
                .background(
                    Brush.horizontalGradient(
                        listOf(
                            colors.panelHighest.copy(alpha = 0.94f),
                            colors.panel.copy(alpha = 0.98f)
                        )
                    )
                )
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(2.dp), verticalAlignment = Alignment.CenterVertically) {
                DoraeffectzChromeIconButton(
                    icon = Icons.Default.Replay5,
                    contentDescription = stringResource(R.string.mini_player_back_5),
                    onClick = { onSeek((playheadMs - JUMP_MS).coerceAtLeast(0L)) },
                    shape = RoundedCornerShape(Radius.md)
                )
                DoraeffectzChromeIconButton(
                    icon = if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                    contentDescription = stringResource(
                        if (isPlaying) R.string.preview_pause else R.string.preview_play
                    ),
                    onClick = onTogglePlayback,
                    tint = DoraeffectzAccents.Rosewater,
                    containerColor = DoraeffectzAccents.Rosewater.copy(alpha = 0.14f),
                    borderColor = DoraeffectzAccents.Rosewater.copy(alpha = 0.22f),
                    shape = RoundedCornerShape(Radius.md)
                )
                DoraeffectzChromeIconButton(
                    icon = Icons.Default.Forward5,
                    contentDescription = stringResource(R.string.mini_player_forward_5),
                    onClick = { onSeek((playheadMs + JUMP_MS).coerceAtMost(totalDurationMs.coerceAtLeast(0L))) },
                    shape = RoundedCornerShape(Radius.md)
                )
            }

            val position = stringResource(
                R.string.mini_player_position, formatTimecode(playheadMs), formatTimecode(totalDurationMs)
            )
            Slider(
                value = progress,
                onValueChange = { fraction ->
                    if (totalDurationMs > 0L) {
                        onSeek((fraction * totalDurationMs).toLong())
                    }
                },
                modifier = Modifier
                    .weight(1f)
                    .height(TouchTarget.minimum)
                    .semantics { stateDescription = position },
                colors = SliderDefaults.colors(
                    thumbColor = DoraeffectzAccents.Sky,
                    activeTrackColor = DoraeffectzAccents.Sky,
                    inactiveTrackColor = semanticColors.surface,
                    activeTickColor = DoraeffectzAccents.Sky,
                    inactiveTickColor = semanticColors.surface
                )
            )

            // Stacked so the jump buttons leave the slider room on a narrow phone. The
            // slider already reads both times to TalkBack.
            Column(modifier = Modifier.width(46.dp).clearAndSetSemantics {}) {
                Text(
                    text = formatTimecode(playheadMs),
                    color = colors.text,
                    style = MaterialTheme.typography.labelMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = formatTimecode(totalDurationMs),
                    color = colors.subtext,
                    style = MaterialTheme.typography.labelSmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

private const val JUMP_MS = 5_000L
