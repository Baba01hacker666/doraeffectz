package com.doraeffectz.editor.ui.editor

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.SubcomposeAsyncImage
import com.doraeffectz.editor.R
import com.doraeffectz.editor.model.ImageOverlay
import com.doraeffectz.editor.model.TextAlignment
import com.doraeffectz.editor.model.TextOverlay
import com.doraeffectz.editor.ui.icons.Icons
import com.doraeffectz.editor.ui.theme.DoraeffectzAccents
import com.doraeffectz.editor.ui.theme.LocalDoraeffectzColors
import com.doraeffectz.editor.ui.theme.Radius

@Composable
internal fun BoxScope.PreviewImageOverlay(
    overlay: ImageOverlay,
    frameWidth: androidx.compose.ui.unit.Dp,
    frameHeight: androidx.compose.ui.unit.Dp,
    onHeightMeasured: (Float) -> Unit = {},
) {
    val semanticColors = LocalDoraeffectzColors.current
    val safeScale = overlay.scale
        .finitePreviewFloat(PreviewManipulationBounds.IMAGE_DEFAULT_SCALE)
        .coerceIn(
            PreviewManipulationBounds.IMAGE_SCALE_MIN,
            PreviewManipulationBounds.IMAGE_SCALE_MAX,
        )
    val width = frameWidth * safeScale
    val density = LocalDensity.current
    val frameWidthPx = with(density) { frameWidth.toPx() }
    val frameHeightPx = with(density) { frameHeight.toPx() }
    SubcomposeAsyncImage(
        model = overlay.sourceUri,
        contentDescription = stringResource(R.string.cd_preview_image_overlay),
        contentScale = ContentScale.Fit,
        modifier = Modifier
            .align(Alignment.Center)
            .width(width)
            .heightIn(max = frameHeight)
            .onGloballyPositioned { coordinates ->
                onHeightMeasured(coordinates.size.height.toFloat())
            }
            .graphicsLayer {
                translationX = overlay.positionX
                    .finitePreviewFloat(0f)
                    .coerceIn(
                        -PreviewManipulationBounds.IMAGE_POSITION_RANGE,
                        PreviewManipulationBounds.IMAGE_POSITION_RANGE,
                    ) * frameWidthPx / 2f
                translationY = overlay.positionY
                    .finitePreviewFloat(0f)
                    .coerceIn(
                        -PreviewManipulationBounds.IMAGE_POSITION_RANGE,
                        PreviewManipulationBounds.IMAGE_POSITION_RANGE,
                    ) * frameHeightPx / 2f
                rotationZ = overlay.rotation.finitePreviewFloat(0f)
                alpha = overlay.opacity.finitePreviewFloat(1f).coerceIn(0f, 1f)
            },
        loading = {
            Box(Modifier.size(32.dp), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(
                    modifier = Modifier.size(22.dp),
                    color = DoraeffectzAccents.Mauve,
                    strokeWidth = 2.dp,
                )
            }
        },
        error = {
            Surface(
                color = semanticColors.background.copy(alpha = 0.72f),
                shape = RoundedCornerShape(10.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, semanticColors.cardStroke),
            ) {
                Icon(
                    Icons.Default.BrokenImage,
                    contentDescription = stringResource(R.string.cd_preview_image_overlay_missing),
                    tint = DoraeffectzAccents.Rosewater,
                    modifier = Modifier
                        .padding(10.dp)
                        .size(22.dp),
                )
            }
        },
    )
}

@Composable
internal fun BoxScope.PreviewTextOverlay(
    overlay: TextOverlay,
    frameWidth: androidx.compose.ui.unit.Dp,
    frameHeight: androidx.compose.ui.unit.Dp,
    onSizeMeasured: (Size) -> Unit = {},
) {
    val density = LocalDensity.current
    val frameWidthPx = with(density) { frameWidth.toPx() }
    val frameHeightPx = with(density) { frameHeight.toPx() }
    val previewFontSize = (overlay.fontSize * frameHeight.value / 1_080f)
        .coerceIn(10f, 72f)
    val positionX = overlay.positionX
        .finitePreviewFloat(PreviewManipulationBounds.TEXT_DEFAULT_POSITION)
        .coerceIn(
            PreviewManipulationBounds.TEXT_POSITION_MIN,
            PreviewManipulationBounds.TEXT_POSITION_MAX,
        )
    val positionY = overlay.positionY
        .finitePreviewFloat(PreviewManipulationBounds.TEXT_DEFAULT_POSITION)
        .coerceIn(
            PreviewManipulationBounds.TEXT_POSITION_MIN,
            PreviewManipulationBounds.TEXT_POSITION_MAX,
        )
    val horizontal = (positionX - PreviewManipulationBounds.TEXT_DEFAULT_POSITION) * frameWidthPx
    val vertical = (positionY - PreviewManipulationBounds.TEXT_DEFAULT_POSITION) * frameHeightPx
    val fontFamily = when (overlay.fontFamily.lowercase()) {
        "serif" -> FontFamily.Serif
        "monospace" -> FontFamily.Monospace
        "cursive" -> FontFamily.Cursive
        else -> FontFamily.SansSerif
    }
    val textAlign = when (overlay.alignment) {
        TextAlignment.LEFT -> TextAlign.Left
        TextAlignment.RIGHT -> TextAlign.Right
        TextAlignment.CENTER -> TextAlign.Center
    }

    Text(
        text = overlay.text,
        color = Color(overlay.color),
        textAlign = textAlign,
        fontFamily = fontFamily,
        fontWeight = if (overlay.bold) FontWeight.Bold else FontWeight.Normal,
        fontStyle = if (overlay.italic) FontStyle.Italic else FontStyle.Normal,
        fontSize = previewFontSize.sp,
        letterSpacing = (overlay.letterSpacing * previewFontSize / 48f).sp,
        lineHeight = (previewFontSize * overlay.lineHeight.coerceIn(0.8f, 3f)).sp,
        style = TextStyle(
            shadow = Shadow(
                color = Color(overlay.shadowColor),
                offset = Offset(overlay.shadowOffsetX, overlay.shadowOffsetY),
                blurRadius = overlay.shadowBlur.coerceAtLeast(0f),
            ),
            textDecoration = TextDecoration.None,
        ),
        modifier = Modifier
            .align(Alignment.Center)
            .onGloballyPositioned { coordinates ->
                onSizeMeasured(
                    Size(
                        coordinates.size.width.toFloat(),
                        coordinates.size.height.toFloat(),
                    )
                )
            }
            .graphicsLayer {
                translationX = horizontal
                translationY = vertical
                rotationZ = overlay.rotation.finitePreviewFloat(0f)
                scaleX = overlay.scaleX
                    .finitePreviewFloat(1f)
                    .coerceIn(
                        PreviewManipulationBounds.TEXT_SCALE_MIN,
                        PreviewManipulationBounds.TEXT_SCALE_MAX,
                    )
                scaleY = overlay.scaleY
                    .finitePreviewFloat(1f)
                    .coerceIn(
                        PreviewManipulationBounds.TEXT_SCALE_MIN,
                        PreviewManipulationBounds.TEXT_SCALE_MAX,
                    )
            }
            .background(Color(overlay.backgroundColor), RoundedCornerShape(Radius.xs))
            .padding(horizontal = 4.dp, vertical = 2.dp),
    )
}
