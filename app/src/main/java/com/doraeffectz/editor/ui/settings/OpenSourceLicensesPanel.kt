package com.doraeffectz.editor.ui.settings

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Link
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.doraeffectz.editor.R
import com.doraeffectz.editor.engine.OpenSourceLicenseNotice
import com.doraeffectz.editor.engine.OpenSourceLicenses
import com.doraeffectz.editor.ui.theme.DoraeffectzAccents
import com.doraeffectz.editor.ui.theme.LocalDoraeffectzColors
import com.doraeffectz.editor.ui.theme.Radius

@Composable
fun OpenSourceLicensesPanel(
    modifier: Modifier = Modifier,
    notices: List<OpenSourceLicenseNotice> = OpenSourceLicenses.noticesForDisplay(),
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Header(count = notices.size)
        notices.forEach { notice ->
            NoticeCard(notice = notice)
        }
    }
}

@Composable
private fun Header(count: Int) {
    Column {
        Text(
            text = stringResource(R.string.opensource_licenses_title),
            color = LocalDoraeffectzColors.current.text,
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.SemiBold,
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = stringResource(R.string.opensource_licenses_subtitle, count),
            color = LocalDoraeffectzColors.current.subtext,
            style = MaterialTheme.typography.bodyMedium,
        )
    }
}

@Composable
private fun NoticeCard(notice: OpenSourceLicenseNotice) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .border(BorderStroke(1.dp, LocalDoraeffectzColors.current.cardStrokeStrong.copy(alpha = 0.55f)), RoundedCornerShape(Radius.lg))
            .background(LocalDoraeffectzColors.current.panelHighest.copy(alpha = 0.55f), RoundedCornerShape(Radius.lg))
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(7.dp),
    ) {
        Text(
            text = "${notice.name} ${notice.version}",
            color = LocalDoraeffectzColors.current.text,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.SemiBold,
        )
        MetaLine(
            icon = Icons.Default.Code,
            label = stringResource(R.string.opensource_licenses_artifact_label),
            value = notice.artifact,
            accent = DoraeffectzAccents.Sapphire,
        )
        MetaLine(
            icon = Icons.Default.Description,
            label = stringResource(R.string.opensource_licenses_license_label),
            value = notice.licenseName,
            accent = DoraeffectzAccents.Mauve,
        )
        Text(
            text = notice.licenseText,
            color = LocalDoraeffectzColors.current.subtext,
            style = MaterialTheme.typography.bodySmall,
        )
        notice.complianceNote?.let {
            MetaBlock(
                label = stringResource(R.string.opensource_licenses_notice_label),
                value = it,
                accent = DoraeffectzAccents.Peach,
            )
        }
        notice.sourceOfferText?.let {
            MetaBlock(
                label = stringResource(R.string.opensource_licenses_source_offer_label),
                value = it,
                accent = DoraeffectzAccents.Green,
            )
        }
        MetaLine(
            icon = Icons.Default.Link,
            label = stringResource(R.string.opensource_licenses_project_label),
            value = notice.projectUrl,
            accent = DoraeffectzAccents.Teal,
        )
        MetaLine(
            icon = Icons.Default.Description,
            label = stringResource(R.string.opensource_licenses_full_text_label),
            value = notice.licenseUrl,
            accent = DoraeffectzAccents.Sky,
        )
    }
}

@Composable
private fun MetaLine(
    icon: ImageVector,
    label: String,
    value: String,
    accent: Color,
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.Top,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = accent,
        )
        Column {
            Text(
                text = label,
                color = accent,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.SemiBold,
            )
            Text(
                text = value,
                color = LocalDoraeffectzColors.current.subtext,
                style = MaterialTheme.typography.labelSmall,
            )
        }
    }
}

@Composable
private fun MetaBlock(
    label: String,
    value: String,
    accent: Color,
) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(
            text = label,
            color = accent,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.SemiBold,
        )
        Text(
            text = value,
            color = LocalDoraeffectzColors.current.subtext,
            style = MaterialTheme.typography.bodySmall,
        )
    }
}
