package com.doraeffectz.editor.ui.projects

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.doraeffectz.editor.R
import com.doraeffectz.editor.engine.UserTemplate
import com.doraeffectz.editor.model.AspectRatio
import com.doraeffectz.editor.ui.DoraeffectzTestTags
import com.doraeffectz.editor.ui.icons.Icons
import com.doraeffectz.editor.ui.theme.DoraeffectzAccents
import com.doraeffectz.editor.ui.theme.DoraeffectzChromeIconButton
import com.doraeffectz.editor.ui.theme.DoraeffectzDialogIcon
import com.doraeffectz.editor.ui.theme.DoraeffectzPrimaryButton
import com.doraeffectz.editor.ui.theme.DoraeffectzSecondaryButton
import com.doraeffectz.editor.ui.theme.LocalDoraeffectzColors
import com.doraeffectz.editor.ui.theme.Radius
import com.doraeffectz.editor.ui.theme.Spacing

private const val NEW_PROJECT_NAME_MAX_CHARS = 80

private val NewProjectAspectRatios = listOf(
    AspectRatio.RATIO_9_16,
    AspectRatio.RATIO_16_9,
    AspectRatio.RATIO_1_1,
    AspectRatio.RATIO_4_3,
    AspectRatio.RATIO_2_1,
    AspectRatio.RATIO_2_35_1,
    AspectRatio.RATIO_1_85_1,
    AspectRatio.RATIO_5_8,
    AspectRatio.RATIO_3_4,
    AspectRatio.RATIO_4_5,
    AspectRatio.RATIO_21_9,
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ProjectTemplateSheet(
    onCreateProject: (String, AspectRatio) -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    onUserTemplateSelected: (UserTemplate) -> Unit = {},
    onDeleteUserTemplate: (String) -> Unit = {},
    onShareTemplate: (String) -> Unit = {},
    onImportTemplate: () -> Unit = {},
    userTemplates: List<UserTemplate> = emptyList(),
    initialAspectRatio: AspectRatio = AspectRatio.RATIO_16_9,
) {
    val colors = LocalDoraeffectzColors.current
    var pendingDeleteTemplate by remember { mutableStateOf<UserTemplate?>(null) }
    var projectName by remember { mutableStateOf("") }
    var selectedAspectRatio by remember(initialAspectRatio) { mutableStateOf(initialAspectRatio) }
    val sheetShape = RoundedCornerShape(topStart = Radius.xxl, topEnd = Radius.xxl)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .fillMaxHeight(0.94f)
            .testTag(DoraeffectzTestTags.TEMPLATE_SHEET)
            .background(colors.panel, sheetShape)
            .border(1.dp, colors.cardStroke, sheetShape)
            .navigationBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = Spacing.lg, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(Spacing.md)
    ) {
        Box(
            modifier = Modifier
                .align(Alignment.CenterHorizontally)
                .width(36.dp)
                .height(3.dp)
                .clip(RoundedCornerShape(Radius.sm))
                .background(colors.cardStrokeStrong)
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(Spacing.sm),
            verticalAlignment = Alignment.Top
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    stringResource(R.string.template_new_project),
                    color = colors.text,
                    style = MaterialTheme.typography.titleLarge,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    stringResource(R.string.template_subtitle),
                    color = colors.subtext,
                    style = MaterialTheme.typography.bodyMedium,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
            DoraeffectzChromeIconButton(
                icon = Icons.Default.Close,
                contentDescription = stringResource(R.string.close),
                onClick = onDismiss
            )
        }

        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(
                stringResource(R.string.template_name_label),
                color = colors.subtext,
                style = MaterialTheme.typography.labelMedium
            )
            OutlinedTextField(
                value = projectName,
                onValueChange = { projectName = it.take(NEW_PROJECT_NAME_MAX_CHARS) },
                placeholder = {
                    Text(
                        stringResource(R.string.template_name_placeholder),
                        color = colors.overlayStrong,
                        style = MaterialTheme.typography.bodyMedium
                    )
                },
                singleLine = true,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                keyboardActions = KeyboardActions(
                    onDone = { onCreateProject(projectName, selectedAspectRatio) }
                ),
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(Radius.md),
                textStyle = MaterialTheme.typography.bodyLarge.copy(color = colors.text),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = colors.text,
                    unfocusedTextColor = colors.text,
                    cursorColor = colors.accent,
                    focusedBorderColor = colors.accent.copy(alpha = 0.65f),
                    unfocusedBorderColor = colors.cardStroke,
                    focusedContainerColor = colors.panelRaised,
                    unfocusedContainerColor = colors.panelRaised,
                    focusedPlaceholderColor = colors.overlayStrong,
                    unfocusedPlaceholderColor = colors.overlayStrong
                )
            )
        }

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                stringResource(R.string.template_canvas_label),
                color = colors.subtext,
                style = MaterialTheme.typography.labelMedium
            )
            FlowRow(
                modifier = Modifier.selectableGroup(),
                horizontalArrangement = Arrangement.spacedBy(Spacing.sm),
                verticalArrangement = Arrangement.spacedBy(Spacing.sm)
            ) {
                NewProjectAspectRatios.forEach { ratio ->
                    val selected = ratio == selectedAspectRatio
                    val optionShape = RoundedCornerShape(Radius.md)
                    Column(
                        modifier = Modifier
                            .width(74.dp)
                            .heightIn(min = 72.dp)
                            .clip(optionShape)
                            .background(if (selected) colors.selectedSurface else colors.panelRaised)
                            .border(
                                1.dp,
                                if (selected) colors.accent else colors.cardStroke,
                                optionShape
                            )
                            .selectable(
                                selected = selected,
                                onClick = { selectedAspectRatio = ratio },
                                role = Role.RadioButton
                            )
                            .padding(horizontal = 4.dp, vertical = 8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterVertically)
                    ) {
                        AspectRatioGlyph(
                            aspectRatio = ratio,
                            selected = selected
                        )
                        Text(
                            text = ratio.label,
                            color = if (selected) colors.text else colors.subtext,
                            style = MaterialTheme.typography.labelMedium,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }

        DoraeffectzPrimaryButton(
            text = stringResource(R.string.template_create_action),
            icon = Icons.Default.Add,
            onClick = { onCreateProject(projectName, selectedAspectRatio) },
            modifier = Modifier
                .fillMaxWidth()
                .testTag(DoraeffectzTestTags.TEMPLATE_BLANK)
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.Top
        ) {
            Icon(
                imageVector = Icons.Default.Info,
                contentDescription = null,
                tint = colors.overlayStrong,
                modifier = Modifier
                    .padding(top = 2.dp)
                    .size(14.dp)
            )
            Text(
                text = stringResource(R.string.template_honest_note),
                color = colors.subtext,
                style = MaterialTheme.typography.bodySmall
            )
        }

        HorizontalDivider(color = colors.cardStroke)

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(Spacing.sm),
            verticalAlignment = Alignment.Top
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    stringResource(R.string.template_my_templates),
                    color = colors.text,
                    style = MaterialTheme.typography.titleMedium
                )
                Text(
                    stringResource(R.string.template_my_templates_description),
                    color = colors.subtext,
                    style = MaterialTheme.typography.bodySmall
                )
            }
            if (userTemplates.isNotEmpty()) {
                TemplateBadge(
                    text = stringResource(R.string.template_saved_count, userTemplates.size),
                    accent = colors.accent
                )
            }
        }

        if (userTemplates.isNotEmpty()) {
            BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                val columns = if (maxWidth < 420.dp) 1 else 2
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    userTemplates.chunked(columns).forEach { rowTemplates ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            rowTemplates.forEach { userTemplate ->
                                UserTemplateCard(
                                    template = userTemplate,
                                    onClick = { onUserTemplateSelected(userTemplate) },
                                    onDelete = { pendingDeleteTemplate = userTemplate },
                                    onShare = { onShareTemplate(userTemplate.id) },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            repeat(columns - rowTemplates.size) {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }
            }
        } else {
            EmptyTemplateStateCard()
        }

        Surface(
            onClick = onImportTemplate,
            modifier = Modifier.fillMaxWidth(),
            color = colors.panelRaised,
            shape = RoundedCornerShape(Radius.xl),
            border = BorderStroke(1.dp, colors.cardStroke)
        ) {
            Row(
                modifier = Modifier
                    .defaultMinSize(minHeight = 64.dp)
                    .padding(horizontal = Spacing.md, vertical = Spacing.md),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(RoundedCornerShape(Radius.md))
                        .background(colors.panelHighest),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Default.FileOpen,
                        contentDescription = null,
                        tint = colors.subtextStrong,
                        modifier = Modifier.size(18.dp)
                    )
                }

                Spacer(Modifier.width(Spacing.md))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        stringResource(R.string.template_import),
                        color = colors.text,
                        style = MaterialTheme.typography.titleSmall,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        stringResource(R.string.template_import_description),
                        color = colors.subtext,
                        style = MaterialTheme.typography.bodySmall,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }

    pendingDeleteTemplate?.let { template ->
        DeleteUserTemplateDialog(
            templateName = template.name,
            onDismissRequest = { pendingDeleteTemplate = null },
            onConfirm = {
                pendingDeleteTemplate = null
                onDeleteUserTemplate(template.id)
            }
        )
    }
}

@Composable
private fun AspectRatioGlyph(
    aspectRatio: AspectRatio,
    selected: Boolean,
) {
    val colors = LocalDoraeffectzColors.current
    val ratio = aspectRatio.toFloat()
    val maxDimension = 28f
    val glyphWidth = if (ratio >= 1f) maxDimension else (maxDimension * ratio).coerceAtLeast(8f)
    val glyphHeight = if (ratio >= 1f) (maxDimension / ratio).coerceAtLeast(8f) else maxDimension
    Box(
        modifier = Modifier.size(30.dp),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .width(glyphWidth.dp)
                .height(glyphHeight.dp)
                .border(
                    1.5.dp,
                    if (selected) colors.accent else colors.subtext,
                    RoundedCornerShape(Radius.xs)
                )
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun UserTemplateCard(
    template: UserTemplate,
    onClick: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier,
    onShare: () -> Unit = {}
) {
    val colors = LocalDoraeffectzColors.current
    val templateDescription = stringResource(
        R.string.template_user_card_cd,
        template.name,
        template.aspectRatio.label
    )

    Column(
        modifier = modifier
            .heightIn(min = 168.dp)
            .clip(RoundedCornerShape(Radius.xl))
            .background(colors.panelRaised)
            .border(1.dp, colors.cardStroke, RoundedCornerShape(Radius.xl))
            .clickable(role = Role.Button, onClick = onClick)
            .semantics { contentDescription = templateDescription }
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp)
                .background(colors.panelHighest),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                Icons.Default.Bookmark,
                null,
                tint = colors.accent,
                modifier = Modifier.size(20.dp)
            )
        }
        Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    template.name,
                    color = colors.text,
                    style = MaterialTheme.typography.titleSmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    TemplateActionButton(
                        icon = Icons.Default.Share,
                        contentDescription = stringResource(R.string.template_share_cd_format, template.name),
                        tint = DoraeffectzAccents.Blue,
                        onClick = onShare
                    )
                    TemplateActionButton(
                        icon = Icons.Default.Delete,
                        contentDescription = stringResource(R.string.template_delete_cd_format, template.name),
                        tint = DoraeffectzAccents.Red,
                        onClick = onDelete
                    )
                }
            }
            Text(
                if (template.textOverlayCount > 0) stringResource(R.string.template_tracks_texts_format, template.trackTypes.size, template.textOverlayCount)
                else stringResource(R.string.template_tracks_format, template.trackTypes.size),
                color = colors.subtext,
                style = MaterialTheme.typography.bodySmall,
                maxLines = 1
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                TemplateBadge(text = template.aspectRatio.label, accent = DoraeffectzAccents.Mauve)
                if (template.compatibility.slotCount > 0) {
                    TemplateBadge(
                        text = stringResource(R.string.template_slots_format, template.compatibility.slotCount),
                        accent = DoraeffectzAccents.Sapphire
                    )
                }
            }
        }
    }
}

@Composable
private fun TemplateBadge(
    text: String,
    accent: Color
) {
    Surface(
        color = accent.copy(alpha = 0.10f),
        shape = RoundedCornerShape(Radius.sm),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.18f))
    ) {
        Text(
            text = text,
            color = accent,
            style = MaterialTheme.typography.labelSmall,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
        )
    }
}

@Composable
private fun EmptyTemplateStateCard() {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = LocalDoraeffectzColors.current.panelRaised,
        shape = RoundedCornerShape(Radius.xl),
        border = BorderStroke(1.dp, LocalDoraeffectzColors.current.cardStroke)
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = stringResource(R.string.template_saved_empty_title),
                color = LocalDoraeffectzColors.current.text,
                style = MaterialTheme.typography.titleSmall
            )
            Text(
                text = stringResource(R.string.template_saved_empty_body),
                color = LocalDoraeffectzColors.current.subtext,
                style = MaterialTheme.typography.bodySmall
            )
        }
    }
}

@Composable
private fun DeleteUserTemplateDialog(
    templateName: String,
    onDismissRequest: () -> Unit,
    onConfirm: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismissRequest,
        icon = {
            DoraeffectzDialogIcon(
                icon = Icons.Default.Delete,
                accent = DoraeffectzAccents.Red
            )
        },
        title = {
            Text(
                text = stringResource(R.string.template_delete_confirm_title),
                color = LocalDoraeffectzColors.current.text,
                style = MaterialTheme.typography.titleLarge
            )
        },
        text = {
            Text(
                text = stringResource(R.string.template_delete_confirm_body, templateName),
                color = LocalDoraeffectzColors.current.subtext,
                style = MaterialTheme.typography.bodyMedium
            )
        },
        confirmButton = {
            DoraeffectzSecondaryButton(
                text = stringResource(R.string.template_delete_confirm_action),
                onClick = onConfirm,
                icon = Icons.Default.Delete,
                contentColor = DoraeffectzAccents.Red
            )
        },
        dismissButton = {
            DoraeffectzSecondaryButton(
                text = stringResource(R.string.cancel),
                onClick = onDismissRequest
            )
        },
        containerColor = LocalDoraeffectzColors.current.panelHighest,
        titleContentColor = LocalDoraeffectzColors.current.text,
        textContentColor = LocalDoraeffectzColors.current.subtext,
        shape = RoundedCornerShape(Radius.xxl)
    )
}

@Composable
private fun TemplateActionButton(
    icon: ImageVector,
    contentDescription: String,
    tint: Color,
    onClick: () -> Unit
) {
    DoraeffectzChromeIconButton(
        icon = icon,
        contentDescription = contentDescription,
        onClick = onClick,
        tint = tint,
        containerColor = Color.Transparent,
        borderColor = Color.Transparent,
        shape = RoundedCornerShape(Radius.md)
    )
}
