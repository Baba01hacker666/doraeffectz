package com.doraeffectz.editor.ui.export

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.doraeffectz.editor.R
import com.doraeffectz.editor.model.ExportConfig
import com.doraeffectz.editor.ui.theme.DoraeffectzAccents
import com.doraeffectz.editor.ui.theme.LocalDoraeffectzColors

/**
 * Keyframe spacing for rendered video. Automatic keeps the encoder default and lets Fast
 * Trim reuse the source's keyframes. A fixed choice re-encodes the whole picture. A
 * platform preset hides choices longer than its stream-safe cap.
 */
@Composable
@OptIn(ExperimentalLayoutApi::class)
internal fun ExportKeyframeIntervalChoice(config: ExportConfig, onConfigChanged: (ExportConfig) -> Unit) {
    val semanticColors = LocalDoraeffectzColors.current
    val defaultText = secondsText(ExportConfig.DEFAULT_KEYFRAME_INTERVAL_SECONDS)
    ExportChoiceGroup(
        title = stringResource(R.string.export_keyframe_interval_title),
        accent = DoraeffectzAccents.Teal,
    ) {
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            FilterChip(
                onClick = { onConfigChanged(config.copy(keyframeIntervalSeconds = null)) },
                label = {
                    Text(
                        stringResource(R.string.export_keyframe_interval_auto, defaultText),
                        style = MaterialTheme.typography.labelMedium,
                    )
                },
                selected = config.keyframeIntervalSeconds == null,
                colors = exportChipColors(DoraeffectzAccents.Teal),
            )
            ExportConfig.KEYFRAME_INTERVAL_CHOICES.filter(config::allowsKeyframeInterval).forEach { seconds ->
                FilterChip(
                    onClick = { onConfigChanged(config.copy(keyframeIntervalSeconds = seconds)) },
                    label = {
                        Text(
                            stringResource(R.string.export_contract_seconds, secondsText(seconds)),
                            style = MaterialTheme.typography.labelMedium,
                        )
                    },
                    selected = config.keyframeIntervalSeconds == seconds,
                    colors = exportChipColors(DoraeffectzAccents.Teal),
                )
            }
        }
        Text(
            text = stringResource(R.string.export_keyframe_interval_description, defaultText),
            color = semanticColors.subtext,
            style = MaterialTheme.typography.bodySmall,
        )
        config.platformPreset?.let { preset ->
            Text(
                text = stringResource(
                    R.string.export_keyframe_interval_preset_cap,
                    secondsText(preset.maxKeyframeIntervalSeconds),
                ),
                color = semanticColors.subtext,
                style = MaterialTheme.typography.bodySmall,
            )
        }
    }
}
