package com.doraeffectz.editor.ui.export

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.doraeffectz.editor.R
import com.doraeffectz.editor.engine.ExportHistoryEntry
import com.doraeffectz.editor.engine.ExportHistoryStatus
import com.doraeffectz.editor.engine.keepsResumablePartial
import com.doraeffectz.editor.ui.theme.DoraeffectzAccents
import com.doraeffectz.editor.ui.theme.LocalDoraeffectzColors
import com.doraeffectz.editor.ui.theme.Radius
import java.text.DateFormat
import java.util.Date

@Composable
internal fun ExportHistorySection(
    entries: List<ExportHistoryEntry>,
    onResumeExport: (ExportHistoryEntry) -> Unit,
    onStartAgain: () -> Unit = {},
) {
    val semanticColors = LocalDoraeffectzColors.current
    val dateFormat = remember {
        DateFormat.getDateTimeInstance(DateFormat.SHORT, DateFormat.SHORT)
    }
    ExportSectionCard(
        title = stringResource(R.string.export_history_title),
        description = stringResource(R.string.export_history_description),
        accent = DoraeffectzAccents.Teal
    ) {
        entries.forEachIndexed { index, entry ->
            ExportHistoryRow(
                entry = entry,
                dateFormat = dateFormat,
                onResumeExport = onResumeExport,
                onStartAgain = onStartAgain,
            )
            if (index < entries.lastIndex) {
                HorizontalDivider(color = semanticColors.cardStroke.copy(alpha = 0.7f))
            }
        }
    }
}

@Composable
internal fun ExportHistoryRow(
    entry: ExportHistoryEntry,
    dateFormat: DateFormat,
    onResumeExport: (ExportHistoryEntry) -> Unit,
    onStartAgain: () -> Unit = {},
) {
    val semanticColors = LocalDoraeffectzColors.current
    val statusColor = when (entry.status) {
        ExportHistoryStatus.COMPLETE -> DoraeffectzAccents.Green
        ExportHistoryStatus.FAILED -> DoraeffectzAccents.Red
        ExportHistoryStatus.CANCELLED -> DoraeffectzAccents.Peach
        ExportHistoryStatus.BLOCKED -> DoraeffectzAccents.Yellow
        ExportHistoryStatus.INTERRUPTED -> DoraeffectzAccents.Peach
    }
    val statusLabel = when (entry.status) {
        ExportHistoryStatus.COMPLETE -> stringResource(R.string.export_history_status_complete)
        ExportHistoryStatus.FAILED -> stringResource(R.string.export_history_status_failed)
        ExportHistoryStatus.CANCELLED -> stringResource(R.string.export_history_status_cancelled)
        ExportHistoryStatus.BLOCKED -> stringResource(R.string.export_history_status_blocked)
        ExportHistoryStatus.INTERRUPTED -> stringResource(R.string.export_history_status_interrupted)
    }
    val detail = stringResource(
        R.string.export_history_detail_format,
        dateFormat.format(Date(entry.finishedAtEpochMs)),
        entry.outputBytes?.let(::formatHistoryBytes) ?: entry.resolutionLabel,
        formatEtaSeconds((entry.elapsedMs / 1000L).coerceAtLeast(0L))
    )
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.Top
        ) {
            Surface(
                color = statusColor.copy(alpha = 0.16f),
                shape = RoundedCornerShape(Radius.md),
                border = BorderStroke(1.dp, statusColor.copy(alpha = 0.32f))
            ) {
                Text(
                    text = statusLabel,
                    color = statusColor,
                    style = MaterialTheme.typography.labelMedium,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                )
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = entry.outputName ?: entry.projectName,
                    color = semanticColors.text,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = detail,
                    color = semanticColors.subtext,
                    style = MaterialTheme.typography.bodySmall
                )
                if (entry.rangeStartMs != null && entry.rangeEndMs != null) {
                    Text(
                        text = stringResource(
                            R.string.export_range_summary,
                            formatEtaSeconds((entry.rangeStartMs / 1000L).coerceAtLeast(0L)),
                            formatEtaSeconds((entry.rangeEndMs / 1000L).coerceAtLeast(0L)),
                            formatEtaSeconds(((entry.rangeEndMs - entry.rangeStartMs) / 1000L).coerceAtLeast(0L)),
                        ),
                        color = DoraeffectzAccents.Teal,
                        style = MaterialTheme.typography.bodySmall,
                    )
                }
                ExportContractLines(entry)
                entry.requestedColor?.let { requested ->
                    val observed = entry.observedColor
                    Text(
                        text = if (observed == null || observed == requested) {
                            stringResource(R.string.export_history_color, requested.name)
                        } else {
                            stringResource(R.string.export_history_color_mismatch, requested.name, observed.name)
                        },
                        color = if (observed == null || observed == requested) semanticColors.subtext else DoraeffectzAccents.Yellow,
                        style = MaterialTheme.typography.bodySmall,
                    )
                }
                entry.diagnosticSummary?.let { diagnostic ->
                    Text(
                        text = diagnostic,
                        color = if (entry.status == ExportHistoryStatus.COMPLETE) semanticColors.subtext else DoraeffectzAccents.Yellow,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
                if (entry.mediaBlockingCount > 0 || entry.mediaWarningCount > 0) {
                    Text(
                        text = stringResource(
                            R.string.export_history_media_issues_format,
                            entry.mediaBlockingCount,
                            entry.mediaWarningCount
                        ),
                        color = DoraeffectzAccents.Peach,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
                if (entry.status.keepsResumablePartial && entry.resumePartialPath != null) {
                    TextButton(
                        onClick = { onResumeExport(entry) },
                        contentPadding = PaddingValues(horizontal = 0.dp, vertical = 0.dp),
                    ) {
                        Text(
                            text = stringResource(R.string.export_resume),
                            color = DoraeffectzAccents.Teal,
                        )
                    }
                } else if (entry.status == ExportHistoryStatus.INTERRUPTED) {
                    // Nothing to resume from, so the honest way back is a new render.
                    TextButton(
                        onClick = onStartAgain,
                        contentPadding = PaddingValues(horizontal = 0.dp, vertical = 0.dp),
                    ) {
                        Text(
                            text = stringResource(R.string.export_start_again),
                            color = DoraeffectzAccents.Teal,
                        )
                    }
                }
            }
        }
    }
}

internal fun formatEtaSeconds(seconds: Long): String = when {
    seconds >= 3600 -> "%dh %dm".format(seconds / 3600, (seconds % 3600) / 60)
    seconds >= 60 -> "%dm %02ds".format(seconds / 60, seconds % 60)
    else -> "${seconds}s"
}

private fun formatHistoryBytes(bytes: Long): String = when {
    bytes >= 1_073_741_824L -> "%.1f GB".format(bytes / 1_073_741_824.0)
    bytes >= 1_048_576L -> "%.0f MB".format(bytes / 1_048_576.0)
    bytes >= 1024L -> "%.0f KB".format(bytes / 1024.0)
    else -> "$bytes B"
}

