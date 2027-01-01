package com.doraeffectz.editor.ui.editor

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.doraeffectz.editor.R
import com.doraeffectz.editor.ui.icons.Icons
import com.doraeffectz.editor.ui.theme.DoraeffectzAccents
import com.doraeffectz.editor.ui.theme.LocalDoraeffectzColors
import com.doraeffectz.editor.ui.theme.Radius

@Composable
internal fun PreviewGapState(
    nextClipStartMs: Long?,
    jumpToContentMs: Long?,
    onJumpToContent: (Long) -> Unit
) {
    val semanticColors = LocalDoraeffectzColors.current
    Card(
        colors = CardDefaults.cardColors(containerColor = semanticColors.panel.copy(alpha = 0.9f)),
        border = androidx.compose.foundation.BorderStroke(1.dp, semanticColors.cardStroke.copy(alpha = 0.9f)),
        shape = RoundedCornerShape(Radius.xl)
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 24.dp, vertical = 22.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Surface(
                color = DoraeffectzAccents.Mauve.copy(alpha = 0.14f),
                shape = CircleShape,
                border = androidx.compose.foundation.BorderStroke(1.dp, DoraeffectzAccents.Mauve.copy(alpha = 0.22f))
            ) {
                Icon(
                    Icons.Default.Timeline,
                    contentDescription = stringResource(R.string.preview_gap_title),
                    tint = DoraeffectzAccents.Rosewater,
                    modifier = Modifier
                        .padding(16.dp)
                        .size(24.dp)
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = stringResource(R.string.preview_gap_title),
                color = semanticColors.text,
                style = MaterialTheme.typography.titleMedium,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = if (nextClipStartMs != null) {
                    stringResource(R.string.preview_resume_at, formatTimecode(nextClipStartMs))
                } else {
                    stringResource(R.string.preview_gap_body)
                },
                color = semanticColors.subtext,
                style = MaterialTheme.typography.bodyMedium,
                textAlign = TextAlign.Center
            )
            if (jumpToContentMs != null) {
                Spacer(modifier = Modifier.height(14.dp))
                Button(
                    onClick = { onJumpToContent(jumpToContentMs) },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = DoraeffectzAccents.Rosewater,
                        contentColor = semanticColors.background
                    ),
                    shape = RoundedCornerShape(Radius.xl)
                ) {
                    Icon(
                        Icons.Default.PlayArrow,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(stringResource(R.string.preview_jump_to_content))
                }
            }
        }
    }
}

@Composable
internal fun PreviewUnavailableState() {
    val semanticColors = LocalDoraeffectzColors.current
    Card(
        colors = CardDefaults.cardColors(containerColor = semanticColors.panel.copy(alpha = 0.9f)),
        border = androidx.compose.foundation.BorderStroke(1.dp, semanticColors.cardStroke.copy(alpha = 0.9f)),
        shape = RoundedCornerShape(Radius.xl)
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 24.dp, vertical = 22.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Surface(
                color = DoraeffectzAccents.Mauve.copy(alpha = 0.14f),
                shape = CircleShape,
                border = androidx.compose.foundation.BorderStroke(1.dp, DoraeffectzAccents.Mauve.copy(alpha = 0.22f))
            ) {
                Icon(
                    Icons.Default.BrokenImage,
                    contentDescription = stringResource(R.string.preview_unavailable_title),
                    tint = DoraeffectzAccents.Rosewater,
                    modifier = Modifier
                        .padding(16.dp)
                        .size(24.dp)
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = stringResource(R.string.preview_unavailable_title),
                color = semanticColors.text,
                style = MaterialTheme.typography.titleMedium,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = stringResource(R.string.preview_unavailable_body),
                color = semanticColors.subtext,
                style = MaterialTheme.typography.bodyMedium,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
internal fun PreviewPlaybackErrorState(onOpenMediaManager: () -> Unit) {
    val semanticColors = LocalDoraeffectzColors.current
    Card(
        modifier = Modifier.padding(16.dp),
        colors = CardDefaults.cardColors(containerColor = semanticColors.panel.copy(alpha = 0.96f)),
        border = androidx.compose.foundation.BorderStroke(1.dp, DoraeffectzAccents.Red.copy(alpha = 0.7f)),
        shape = RoundedCornerShape(Radius.xl),
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 18.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Icon(
                Icons.Default.BrokenImage,
                contentDescription = null,
                tint = DoraeffectzAccents.Red,
                modifier = Modifier.size(26.dp),
            )
            Text(
                text = stringResource(R.string.preview_playback_error_title),
                color = semanticColors.text,
                style = MaterialTheme.typography.titleMedium,
                textAlign = TextAlign.Center,
            )
            Text(
                text = stringResource(R.string.preview_playback_error_body),
                color = semanticColors.subtext,
                style = MaterialTheme.typography.bodyMedium,
                textAlign = TextAlign.Center,
            )
            Button(
                onClick = onOpenMediaManager,
                colors = ButtonDefaults.buttonColors(
                    containerColor = DoraeffectzAccents.Sky,
                    contentColor = semanticColors.background,
                ),
                shape = RoundedCornerShape(Radius.xl),
            ) {
                Text(stringResource(R.string.preview_open_media_manager))
            }
        }
    }
}
