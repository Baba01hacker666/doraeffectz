package com.doraeffectz.editor.ui.editor

import android.graphics.Bitmap
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import com.doraeffectz.editor.R
import com.doraeffectz.editor.engine.VideoEngine
import com.doraeffectz.editor.model.Clip
import com.doraeffectz.editor.ui.theme.DoraeffectzAccents
import com.doraeffectz.editor.ui.theme.LocalDoraeffectzColors
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@Composable
internal fun CompositionGuidesOverlay() {
    val guideColor = androidx.compose.ui.graphics.Color.White.copy(alpha = 0.3f)
    val safeZoneColor = DoraeffectzAccents.Yellow.copy(alpha = 0.25f)
    androidx.compose.foundation.Canvas(modifier = Modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height

        // Rule of thirds
        val thirdX1 = w / 3f
        val thirdX2 = w * 2f / 3f
        val thirdY1 = h / 3f
        val thirdY2 = h * 2f / 3f
        drawLine(guideColor, Offset(thirdX1, 0f), Offset(thirdX1, h), strokeWidth = 1f)
        drawLine(guideColor, Offset(thirdX2, 0f), Offset(thirdX2, h), strokeWidth = 1f)
        drawLine(guideColor, Offset(0f, thirdY1), Offset(w, thirdY1), strokeWidth = 1f)
        drawLine(guideColor, Offset(0f, thirdY2), Offset(w, thirdY2), strokeWidth = 1f)

        // Title safe zone (80% inner area)
        val titleInset = 0.1f
        drawRect(
            safeZoneColor,
            topLeft = Offset(w * titleInset, h * titleInset),
            size = androidx.compose.ui.geometry.Size(w * (1 - 2 * titleInset), h * (1 - 2 * titleInset)),
            style = androidx.compose.ui.graphics.drawscope.Stroke(width = 1f)
        )

        // Action safe zone (90% inner area)
        val actionInset = 0.05f
        drawRect(
            guideColor.copy(alpha = 0.15f),
            topLeft = Offset(w * actionInset, h * actionInset),
            size = androidx.compose.ui.geometry.Size(w * (1 - 2 * actionInset), h * (1 - 2 * actionInset)),
            style = androidx.compose.ui.graphics.drawscope.Stroke(width = 1f)
        )

        // Center crosshair
        val cx = w / 2f
        val cy = h / 2f
        val crossSize = minOf(w, h) * 0.02f
        drawLine(guideColor, Offset(cx - crossSize, cy), Offset(cx + crossSize, cy), strokeWidth = 1f)
        drawLine(guideColor, Offset(cx, cy - crossSize), Offset(cx, cy + crossSize), strokeWidth = 1f)
    }
}

@Composable
internal fun BoxScope.SplitPreviewOverlay(
    engine: VideoEngine,
    clip: Clip,
    playheadMs: Long,
    frameWidthDp: androidx.compose.ui.unit.Dp,
    frameHeightDp: androidx.compose.ui.unit.Dp,
) {
    val semanticColors = LocalDoraeffectzColors.current
    val density = LocalDensity.current
    val frameWidthPx = with(density) { frameWidthDp.toPx() }
    val frameHeightPx = with(density) { frameHeightDp.toPx() }

    var wipePosition by remember { mutableFloatStateOf(0.5f) }
    var originalBitmap by remember { mutableStateOf<Bitmap?>(null) }

    val sourceUri = clip.sourceUri
    val timelineOffsetMs = (playheadMs - clip.timelineStartMs)
        .coerceIn(0L, clip.durationMs.coerceAtLeast(0L))
    val sourceTimeUs = clip.timelineOffsetToSourceMs(timelineOffsetMs) * 1000L

    LaunchedEffect(sourceUri, sourceTimeUs / 100_000) {
        originalBitmap = withContext(Dispatchers.IO) {
            engine.extractThumbnail(
                sourceUri,
                sourceTimeUs,
                frameWidthPx.toInt().coerceAtLeast(64),
                frameHeightPx.toInt().coerceAtLeast(36)
            )
        }
    }

    val bmp = originalBitmap
    if (bmp != null && !bmp.isRecycled) {
        val imageBitmap = remember(bmp) { bmp.asImageBitmap() }
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .clipToBounds()
                .pointerInput(Unit) {
                    detectDragGestures { change, _ ->
                        change.consume()
                        wipePosition = (change.position.x / size.width).coerceIn(0.05f, 0.95f)
                    }
                }
        ) {
            val wipeX = size.width * wipePosition
            clipRect(right = wipeX) {
                drawImage(
                    imageBitmap,
                    srcSize = IntSize(bmp.width, bmp.height),
                    dstSize = IntSize(size.width.toInt(), size.height.toInt()),
                )
            }

            drawLine(
                color = semanticColors.text,
                start = Offset(wipeX, 0f),
                end = Offset(wipeX, size.height),
                strokeWidth = 3f
            )

            val handleRadius = 10f
            drawCircle(
                color = semanticColors.text,
                radius = handleRadius,
                center = Offset(wipeX, size.height / 2f)
            )
            drawCircle(
                color = semanticColors.onAccent,
                radius = handleRadius - 3f,
                center = Offset(wipeX, size.height / 2f)
            )
        }

        Row(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(8.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Surface(
                color = semanticColors.background.copy(alpha = 0.72f),
                shape = RoundedCornerShape(6.dp),
            ) {
                Text(
                    stringResource(R.string.preview_compare_original),
                    color = DoraeffectzAccents.Teal,
                    style = MaterialTheme.typography.labelSmall,
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                )
            }
            Surface(
                color = semanticColors.background.copy(alpha = 0.72f),
                shape = RoundedCornerShape(6.dp),
            ) {
                Text(
                    stringResource(R.string.preview_compare_edited),
                    color = DoraeffectzAccents.Rosewater,
                    style = MaterialTheme.typography.labelSmall,
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                )
            }
        }

        Slider(
            value = wipePosition,
            onValueChange = { wipePosition = it.coerceIn(0.05f, 0.95f) },
            valueRange = 0.05f..0.95f,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .padding(horizontal = 48.dp, vertical = 0.dp)
                .height(24.dp),
            colors = SliderDefaults.colors(
                thumbColor = semanticColors.text,
                activeTrackColor = DoraeffectzAccents.Teal.copy(alpha = 0.5f),
                inactiveTrackColor = DoraeffectzAccents.Rosewater.copy(alpha = 0.5f)
            )
        )
    }
}
