package com.doraeffectz.editor.ui.editor

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import com.doraeffectz.editor.ui.theme.DoraeffectzSemanticColors
import com.doraeffectz.editor.ui.theme.LocalDoraeffectzColors

private val SELECTION_OUTER_STROKE = 3.dp
private val SELECTION_INNER_STROKE = 1.5.dp
private const val SELECTION_INNER_HANDLE_SCALE = 0.35f
private const val SELECTION_DARK_ALPHA = 0.92f

@Composable
internal fun PreviewManipulationLayer(
    snapshot: PreviewManipulationSnapshot,
    modifier: Modifier = Modifier,
) {
    val latestSnapshot = rememberUpdatedState(snapshot)
    val semanticColors = LocalDoraeffectzColors.current
    Canvas(
        modifier = modifier.pointerInput(Unit) {
            detectPreviewManipulationGestures { latestSnapshot.value }
        }
    ) {
        val selectedBox = when (val selected = snapshot.selectedOverlay) {
            is PreviewOverlaySelection.Image ->
                snapshot.imageTargets.firstOrNull { it.id == selected.id }?.box
            is PreviewOverlaySelection.Text ->
                snapshot.textTargets.firstOrNull { it.id == selected.id }?.box
            null -> null
        }
        if (selectedBox != null) {
            drawOverlaySelectionChrome(
                box = selectedBox,
                semanticColors = semanticColors,
            )
        }
    }
}

private fun DrawScope.drawOverlaySelectionChrome(
    box: ManipulableBox,
    semanticColors: DoraeffectzSemanticColors,
) {
    val handleRadius = PreviewManipulationBounds.HANDLE_RADIUS.toPx()
    val rotateDistance = PreviewManipulationBounds.ROTATE_HANDLE_DISTANCE.toPx()
    val outerStroke = SELECTION_OUTER_STROKE.toPx()
    val innerStroke = SELECTION_INNER_STROKE.toPx()
    val dark = semanticColors.background.copy(alpha = SELECTION_DARK_ALPHA)
    val light = semanticColors.text

    rotate(degrees = box.rotation, pivot = box.center) {
        val left = box.center.x - box.halfWidth
        val top = box.center.y - box.halfHeight
        val boxSize = Size(box.width, box.height)
        drawRect(
            color = dark,
            topLeft = Offset(left, top),
            size = boxSize,
            style = Stroke(width = outerStroke),
        )
        drawRect(
            color = light,
            topLeft = Offset(left, top),
            size = boxSize,
            style = Stroke(width = innerStroke),
        )

        val corners = listOf(
            Offset(left, top),
            Offset(left + box.width, top),
            Offset(left + box.width, top + box.height),
            Offset(left, top + box.height),
        )
        corners.forEach { corner ->
            drawHandle(corner, handleRadius, dark, light, innerStroke)
        }

        val rotateStart = Offset(box.center.x, top)
        val rotateEnd = Offset(box.center.x, top - rotateDistance)
        drawLine(color = dark, start = rotateStart, end = rotateEnd, strokeWidth = outerStroke)
        drawLine(color = light, start = rotateStart, end = rotateEnd, strokeWidth = innerStroke)
        drawHandle(rotateEnd, handleRadius, dark, light, innerStroke)
    }
}

private fun DrawScope.drawHandle(
    center: Offset,
    radius: Float,
    dark: androidx.compose.ui.graphics.Color,
    light: androidx.compose.ui.graphics.Color,
    innerStroke: Float,
) {
    drawCircle(color = dark, radius = radius + innerStroke, center = center)
    drawCircle(color = light, radius = radius, center = center)
    drawCircle(
        color = dark,
        radius = radius * SELECTION_INNER_HANDLE_SCALE,
        center = center,
    )
}
