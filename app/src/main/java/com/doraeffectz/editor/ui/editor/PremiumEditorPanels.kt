package com.doraeffectz.editor.ui.editor

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.paneTitle
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.doraeffectz.editor.R
import com.doraeffectz.editor.ui.icons.Icons
import com.doraeffectz.editor.ui.theme.DoraeffectzChromeIconButton
import com.doraeffectz.editor.ui.theme.LocalDoraeffectzColors
import com.doraeffectz.editor.ui.theme.Radius
import com.doraeffectz.editor.ui.theme.Spacing
import com.doraeffectz.editor.ui.theme.TouchTarget

/**
 * Shared bottom-sheet surface matching the Cut Room preview: panel layer, hairline
 * rule, centered 34x3 handle, a plain 24sp title over a muted single-line subtitle,
 * and a quiet close icon. No icon badge, no accent tint, no animated re-measure.
 */
@Suppress("UNUSED_PARAMETER")
@Composable
fun PremiumEditorPanel(
    title: String,
    subtitle: String,
    icon: ImageVector,
    accent: Color,
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
    scrollable: Boolean = false,
    closeContentDescription: String? = null,
    closeButtonTestTag: String? = null,
    headerActions: @Composable RowScope.() -> Unit = {},
    content: @Composable ColumnScope.() -> Unit
) {
    val colors = LocalDoraeffectzColors.current
    val sheetShape = RoundedCornerShape(topStart = Radius.xxl, topEnd = Radius.xxl)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(sheetShape)
            .background(colors.panel)
            .semantics { paneTitle = title }
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(1.dp)
                .background(colors.cardStrokeStrong)
        )
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    start = Spacing.xl,
                    end = Spacing.xl,
                    top = 10.dp,
                    bottom = 22.dp
                )
        ) {
            Box(
                modifier = Modifier
                    .align(Alignment.CenterHorizontally)
                    .width(34.dp)
                    .height(3.dp)
                    .background(colors.cardStrokeStrong, RoundedCornerShape(Radius.sm))
            )

            Spacer(modifier = Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = title,
                        color = colors.text,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.SemiBold,
                        lineHeight = 25.sp,
                        letterSpacing = (-0.7).sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (subtitle.isNotBlank()) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = subtitle,
                            color = colors.subtext,
                            fontSize = 12.5.sp,
                            lineHeight = 17.5.sp
                        )
                    }
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    headerActions()
                    DoraeffectzChromeIconButton(
                        icon = Icons.Default.Close,
                        contentDescription = closeContentDescription ?: stringResource(R.string.tool_close),
                        onClick = onClose,
                        modifier = closeButtonTestTag?.let { Modifier.testTag(it) } ?: Modifier,
                        tint = colors.subtextStrong,
                        containerColor = Color.Transparent,
                        borderColor = Color.Transparent,
                        size = TouchTarget.minimum,
                        iconSize = 19.dp
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            if (scrollable) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f, fill = false)
                        .verticalScroll(rememberScrollState()),
                    content = content
                )
            } else {
                content()
            }
        }
    }
}

@Suppress("UNUSED_PARAMETER")
@Composable
fun PremiumPanelCard(
    accent: Color,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    val colors = LocalDoraeffectzColors.current
    val cardShape = RoundedCornerShape(Radius.lg)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(cardShape)
            .background(colors.background)
            .border(1.dp, colors.cardStroke, cardShape)
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(Spacing.sm),
        content = content
    )
}

@Composable
fun PremiumHairlineDivider(
    modifier: Modifier = Modifier,
    color: Color = Color.Unspecified
) {
    val colors = LocalDoraeffectzColors.current
    val resolvedColor = if (color == Color.Unspecified) colors.cardStroke else color

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(1.dp)
            .background(resolvedColor.copy(alpha = if (colors.highContrast) 0.9f else 0.6f))
    )
}

@Composable
fun PremiumPanelPill(
    text: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    val colors = LocalDoraeffectzColors.current
    val pillShape = RoundedCornerShape(Radius.xs)

    Box(
        modifier = modifier
            .defaultMinSize(minHeight = 28.dp)
            .clip(pillShape)
            .background(accent.copy(alpha = if (colors.highContrast) 0.22f else 0.12f))
            .border(1.dp, accent.copy(alpha = if (colors.highContrast) 0.48f else 0.24f), pillShape)
            .padding(horizontal = 9.dp, vertical = 5.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            color = accent,
            fontSize = 10.5.sp,
            fontWeight = FontWeight.Medium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun PremiumPanelIconButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    tint: Color = Color.Unspecified,
    containerColor: Color = Color.Unspecified,
    enabled: Boolean = true
) {
    val colors = LocalDoraeffectzColors.current
    val resolvedContainer = if (containerColor == Color.Unspecified) Color.Transparent else containerColor
    val resolvedTint = if (tint == Color.Unspecified) colors.subtextStrong else tint

    DoraeffectzChromeIconButton(
        icon = icon,
        contentDescription = contentDescription,
        onClick = onClick,
        modifier = modifier,
        tint = resolvedTint,
        containerColor = resolvedContainer,
        borderColor = Color.Transparent,
        iconSize = 19.dp,
        enabled = enabled
    )
}
