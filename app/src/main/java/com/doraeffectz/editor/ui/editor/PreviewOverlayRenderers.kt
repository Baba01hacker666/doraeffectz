package com.doraeffectz.editor.ui.editor

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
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
    dragOverrides: PreviewDragOverrides? = null,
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
                val override = dragOverrides?.image?.takeIf { it.id == overlay.id }
                val positionX = (override?.positionX ?: overlay.positionX)
                    .finitePreviewFloat(0f)
                    .coerceIn(
                        -PreviewManipulationBounds.IMAGE_POSITION_RANGE,
                        PreviewManipulationBounds.IMAGE_POSITION_RANGE,
                    )
                val positionY = (override?.positionY ?: overlay.positionY)
                    .finitePreviewFloat(0f)
                    .coerceIn(
                        -PreviewManipulationBounds.IMAGE_POSITION_RANGE,
                        PreviewManipulationBounds.IMAGE_POSITION_RANGE,
                    )
                val scale = (override?.scale ?: overlay.scale)
                    .finitePreviewFloat(PreviewManipulationBounds.IMAGE_DEFAULT_SCALE)
                    .coerceIn(
                        PreviewManipulationBounds.IMAGE_SCALE_MIN,
                        PreviewManipulationBounds.IMAGE_SCALE_MAX,
                    )
                val rotation = (override?.rotation ?: overlay.rotation).finitePreviewFloat(0f)
                translationX = positionX * frameWidthPx / 2f
                translationY = positionY * frameHeightPx / 2f
                rotationZ = rotation
                alpha = overlay.opacity.finitePreviewFloat(1f).coerceIn(0f, 1f)
                // SubcomposeAsyncImage width is derived from overlay.scale; scale the
                // layer relative to that width so live drag scaling follows the finger.
                val scaleRatio = if (safeScale > 0.0001f) scale / safeScale else 1f
                scaleX = scaleRatio
                scaleY = scaleRatio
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
    playheadMs: Long,
    frameWidth: androidx.compose.ui.unit.Dp,
    frameHeight: androidx.compose.ui.unit.Dp,
    dragOverrides: PreviewDragOverrides? = null,
    onSizeMeasured: (Size) -> Unit = {},
) {
    val density = LocalDensity.current
    val frameWidthPx = with(density) { frameWidth.toPx() }
    val frameHeightPx = with(density) { frameHeight.toPx() }
    val previewFontSize = (overlay.fontSize * frameHeight.value / 1_080f)
        .coerceIn(10f, 72f)
    val animation = evaluatePreviewTextAnimation(overlay, playheadMs)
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
    val baseColor = Color(overlay.color)
    val backgroundColor = Color(overlay.backgroundColor)
    val shadowColor = Color(overlay.shadowColor)
    val glowColor = Color(overlay.glowColor)
    val glowRadius = overlay.glowRadius.coerceAtLeast(0f) * previewFontSize / 48f
    val resolvedShadow = if (glowColor.alpha > 0f && glowRadius > 0f) {
        Shadow(
            color = glowColor,
            offset = Offset.Zero,
            blurRadius = glowRadius,
        )
    } else {
        Shadow(
            color = shadowColor,
            offset = Offset(
                overlay.shadowOffsetX * previewFontSize / 48f,
                overlay.shadowOffsetY * previewFontSize / 48f,
            ),
            blurRadius = overlay.shadowBlur.coerceAtLeast(0f) * previewFontSize / 48f,
        )
    }
    val baseStyle = TextStyle(
        fontFamily = fontFamily,
        fontWeight = if (overlay.bold) FontWeight.Bold else FontWeight.Normal,
        fontStyle = if (overlay.italic) FontStyle.Italic else FontStyle.Normal,
        fontSize = previewFontSize.sp,
        letterSpacing = (overlay.letterSpacing * previewFontSize / 48f).sp,
        lineHeight = (previewFontSize * overlay.lineHeight.coerceIn(0.8f, 3f)).sp,
        textAlign = textAlign,
        shadow = resolvedShadow,
        textDecoration = TextDecoration.None,
    )
    val strokeWidthPx = with(density) {
        (overlay.strokeWidth.coerceAtLeast(0f) * frameHeight.value / 1_080f).dp.toPx()
    }
    val strokeColor = Color(overlay.strokeColor)

    Box(
        modifier = Modifier
            .align(Alignment.Center)
            .widthIn(max = frameWidth)
            .onGloballyPositioned { coordinates ->
                onSizeMeasured(
                    Size(
                        coordinates.size.width.toFloat(),
                        coordinates.size.height.toFloat(),
                    )
                )
            }
            .graphicsLayer {
                val override = dragOverrides?.text?.takeIf { it.id == overlay.id }
                val positionX = override?.positionX ?: animation.positionX
                val positionY = override?.positionY ?: animation.positionY
                val scaleX = override?.scaleX ?: animation.scaleX
                val scaleY = override?.scaleY ?: animation.scaleY
                val rotation = override?.rotation ?: animation.rotation
                translationX = (positionX - PreviewManipulationBounds.TEXT_DEFAULT_POSITION) *
                    frameWidthPx + animation.offsetX * frameWidthPx / 2f
                translationY = (positionY - PreviewManipulationBounds.TEXT_DEFAULT_POSITION) *
                    frameHeightPx - animation.offsetY * frameHeightPx / 2f
                rotationZ = rotation + animation.rotationDelta
                this.scaleX = scaleX * animation.scaleMultiplier
                this.scaleY = scaleY * animation.scaleMultiplier
                alpha = animation.alpha
            }
            .background(backgroundColor, RoundedCornerShape(Radius.xs))
            .padding(horizontal = 4.dp, vertical = 2.dp),
        contentAlignment = Alignment.Center,
    ) {
        if (animation.displayText != overlay.text) {
            // Keep the measured bounds anchored to the full text so typewriter and
            // word-stagger reveals do not churn layout or selection box size each frame.
            Text(
                text = overlay.text,
                color = Color.Transparent,
                textAlign = textAlign,
                style = baseStyle,
                softWrap = true,
                modifier = Modifier
                    .widthIn(max = frameWidth)
                    .alpha(0f)
                    .clearAndSetSemantics { },
            )
        }
        if (overlay.strokeWidth > 0f && animation.displayText.isNotEmpty()) {
            Text(
                text = animation.displayText,
                color = strokeColor,
                textAlign = textAlign,
                style = baseStyle.copy(
                    shadow = null,
                    drawStyle = Stroke(
                        width = strokeWidthPx,
                        join = StrokeJoin.Round,
                    ),
                ),
                softWrap = true,
                modifier = Modifier.widthIn(max = frameWidth),
            )
        }
        Text(
            text = animation.displayText,
            color = baseColor,
            textAlign = textAlign,
            style = baseStyle,
            softWrap = true,
            modifier = Modifier.widthIn(max = frameWidth),
        )
    }
}
