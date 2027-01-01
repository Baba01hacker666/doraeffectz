package com.doraeffectz.editor.ui.editor

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.doraeffectz.editor.R
import com.doraeffectz.editor.ui.theme.DoraeffectzAccents
import com.doraeffectz.editor.ui.theme.LocalDoraeffectzColors
import com.doraeffectz.editor.ui.theme.Radius

/**
 * Color-match reference picker shown inside [ColorGradingPanel].
 * Renders nothing when the project has no other visual clip to sample.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun ColorMatchTargetCard(
    candidates: List<ColorMatchCandidate>,
    onColorMatch: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    if (candidates.isEmpty()) return
    val semanticColors = LocalDoraeffectzColors.current
    PremiumPanelCard(accent = DoraeffectzAccents.Peach, modifier = modifier) {
        Text(
            text = stringResource(R.string.color_match_title),
            style = MaterialTheme.typography.titleMedium,
            color = semanticColors.text,
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = stringResource(R.string.color_match_subtitle),
            style = MaterialTheme.typography.bodyMedium,
            color = semanticColors.subtext,
        )
        Spacer(modifier = Modifier.height(10.dp))
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            candidates.forEachIndexed { index, candidate ->
                OutlinedButton(
                    onClick = { onColorMatch(candidate.clipId) },
                    shape = RoundedCornerShape(Radius.sm),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                    border = BorderStroke(1.dp, semanticColors.cardStroke),
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = semanticColors.text,
                    ),
                ) {
                    Text(
                        text = candidate.name
                            ?: stringResource(R.string.color_match_candidate_name, index + 1),
                        style = MaterialTheme.typography.labelLarge,
                    )
                }
            }
        }
    }
}
