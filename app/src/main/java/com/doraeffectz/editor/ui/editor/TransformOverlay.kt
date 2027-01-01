package com.doraeffectz.editor.ui.editor

import com.doraeffectz.editor.ui.theme.DoraeffectzAccents
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.calculateCentroidSize
import androidx.compose.foundation.gestures.calculatePan
import androidx.compose.foundation.gestures.calculateRotation
import androidx.compose.foundation.gestures.calculateZoom
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.input.pointer.PointerInputScope
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import com.doraeffectz.editor.R
import kotlin.math.*

/**
 * On-screen transform handles overlaid on the video preview.
 * Supports drag-to-move, corner-drag-to-scale, rotation handle, and anchor point.
 */
@Composable
fun TransformOverlay(
    positionX: Float,
    positionY: Float,
    scaleX: Float,
    scaleY: Float,
    rotation: Float,
    anchorX: Float,
    anchorY: Float,
    opacity: Float,
    previewWidth: Float,
    previewHeight: Float,
    onPositionChanged: (Float, Float) -> Unit,
    onScaleChanged: (Float, Float) -> Unit,
    onRotationChanged: (Float) -> Unit,
    onAnchorChanged: (Float, Float) -> Unit,
    onTransformStarted: () -> Unit,
    onTransformEnded: () -> Unit = {},
    modifier: Modifier = Modifier,
    interactive: Boolean = true
) {
    val density = LocalDensity.current
    val handleRadiusPx = with(density) { PreviewManipulationBounds.HANDLE_RADIUS.toPx() }
    val rotateHandleDistancePx = with(density) {
        PreviewManipulationBounds.ROTATE_HANDLE_DISTANCE.toPx()
    }
    var isDragging by remember { mutableStateOf(false) }
    var activeHandle by remember { mutableStateOf(HandleType.NONE) }
    var dragStartOffset by remember { mutableStateOf(Offset.Zero) }
    var dragStartCenter by remember { mutableStateOf(Offset.Zero) }
    var startScaleX by remember { mutableFloatStateOf(1f) }
    var startScaleY by remember { mutableFloatStateOf(1f) }
    var startRotation by remember { mutableFloatStateOf(0f) }

    val accessibilityState = stringResource(
        R.string.transform_accessibility_state,
        positionX,
        positionY,
        scaleX,
        scaleY,
        rotation,
        anchorX,
        anchorY,
        opacity,
    )
    fun runAccessibilityTransform(change: () -> Unit): Boolean {
        onTransformStarted()
        change()
        onTransformEnded()
        return true
    }
    val bounds = PreviewManipulationBounds
    val panDelta = bounds.CLIP_ACCESSIBILITY_PAN_DELTA
    val scaleStep = bounds.CLIP_ACCESSIBILITY_SCALE_STEP
    val rotationStep = bounds.CLIP_ACCESSIBILITY_ROTATION_STEP
    val positionLimit = bounds.CLIP_POSITION_RANGE
    val scaleMin = bounds.CLIP_SCALE_MIN
    val scaleMax = bounds.CLIP_SCALE_MAX
    val anchorMin = bounds.ANCHOR_MIN
    val anchorMax = bounds.ANCHOR_MAX
    val accessibilityActions = listOf(
        CustomAccessibilityAction(stringResource(R.string.accessibility_move_left)) {
            runAccessibilityTransform {
                onPositionChanged(
                    (positionX - panDelta).coerceIn(-positionLimit, positionLimit),
                    positionY,
                )
            }
        },
        CustomAccessibilityAction(stringResource(R.string.accessibility_move_right)) {
            runAccessibilityTransform {
                onPositionChanged(
                    (positionX + panDelta).coerceIn(-positionLimit, positionLimit),
                    positionY,
                )
            }
        },
        CustomAccessibilityAction(stringResource(R.string.accessibility_move_up)) {
            runAccessibilityTransform {
                onPositionChanged(
                    positionX,
                    (positionY - panDelta).coerceIn(-positionLimit, positionLimit),
                )
            }
        },
        CustomAccessibilityAction(stringResource(R.string.accessibility_move_down)) {
            runAccessibilityTransform {
                onPositionChanged(
                    positionX,
                    (positionY + panDelta).coerceIn(-positionLimit, positionLimit),
                )
            }
        },
        CustomAccessibilityAction(stringResource(R.string.accessibility_increase_scale)) {
            runAccessibilityTransform {
                onScaleChanged(
                    (scaleX + scaleStep).coerceIn(scaleMin, scaleMax),
                    (scaleY + scaleStep).coerceIn(scaleMin, scaleMax),
                )
            }
        },
        CustomAccessibilityAction(stringResource(R.string.accessibility_decrease_scale)) {
            runAccessibilityTransform {
                onScaleChanged(
                    (scaleX - scaleStep).coerceIn(scaleMin, scaleMax),
                    (scaleY - scaleStep).coerceIn(scaleMin, scaleMax),
                )
            }
        },
        CustomAccessibilityAction(stringResource(R.string.accessibility_widen)) {
            runAccessibilityTransform {
                onScaleChanged((scaleX + scaleStep).coerceIn(scaleMin, scaleMax), scaleY)
            }
        },
        CustomAccessibilityAction(stringResource(R.string.accessibility_narrow)) {
            runAccessibilityTransform {
                onScaleChanged((scaleX - scaleStep).coerceIn(scaleMin, scaleMax), scaleY)
            }
        },
        CustomAccessibilityAction(stringResource(R.string.accessibility_make_taller)) {
            runAccessibilityTransform {
                onScaleChanged(scaleX, (scaleY + scaleStep).coerceIn(scaleMin, scaleMax))
            }
        },
        CustomAccessibilityAction(stringResource(R.string.accessibility_make_shorter)) {
            runAccessibilityTransform {
                onScaleChanged(scaleX, (scaleY - scaleStep).coerceIn(scaleMin, scaleMax))
            }
        },
        CustomAccessibilityAction(stringResource(R.string.accessibility_rotate_counterclockwise)) {
            runAccessibilityTransform {
                onRotationChanged(
                    (rotation - rotationStep).coerceIn(-bounds.CLIP_ROTATION_LIMIT, bounds.CLIP_ROTATION_LIMIT)
                )
            }
        },
        CustomAccessibilityAction(stringResource(R.string.accessibility_rotate_clockwise)) {
            runAccessibilityTransform {
                onRotationChanged(
                    (rotation + rotationStep).coerceIn(-bounds.CLIP_ROTATION_LIMIT, bounds.CLIP_ROTATION_LIMIT)
                )
            }
        },
        CustomAccessibilityAction(stringResource(R.string.accessibility_move_anchor_left)) {
            runAccessibilityTransform {
                onAnchorChanged((anchorX - panDelta).coerceIn(anchorMin, anchorMax), anchorY)
            }
        },
        CustomAccessibilityAction(stringResource(R.string.accessibility_move_anchor_right)) {
            runAccessibilityTransform {
                onAnchorChanged((anchorX + panDelta).coerceIn(anchorMin, anchorMax), anchorY)
            }
        },
        CustomAccessibilityAction(stringResource(R.string.accessibility_move_anchor_up)) {
            runAccessibilityTransform {
                onAnchorChanged(anchorX, (anchorY - panDelta).coerceIn(anchorMin, anchorMax))
            }
        },
        CustomAccessibilityAction(stringResource(R.string.accessibility_move_anchor_down)) {
            runAccessibilityTransform {
                onAnchorChanged(anchorX, (anchorY + panDelta).coerceIn(anchorMin, anchorMax))
            }
        },
    )
    val gestureModifier = if (interactive) {
        Modifier
            .pointerInput(positionX, positionY, scaleX, scaleY, rotation, previewWidth, previewHeight) {
                detectTransformGesturesWithLifecycle(
                    onGestureStart = {
                        isDragging = true
                        activeHandle = HandleType.TRANSFORM
                        onTransformStarted()
                    },
                    onGesture = { pan, zoom, gestureRotation, pointerCount ->
                        if (!shouldHandleTransformGesture(pointerCount, zoom, gestureRotation, pan)) {
                            return@detectTransformGesturesWithLifecycle
                        }
                        val (dx, dy) = transformOverlayPanToNormalizedDelta(
                            pan = pan,
                            width = size.width.toFloat(),
                            height = size.height.toFloat()
                        )
                        if (dx != 0f || dy != 0f) {
                            onPositionChanged(
                                (positionX + dx).coerceIn(-positionLimit, positionLimit),
                                (positionY + dy).coerceIn(-positionLimit, positionLimit)
                            )
                        }
                        if (abs(zoom - 1f) > 0.001f) {
                            onScaleChanged(
                                (scaleX * zoom).coerceIn(scaleMin, scaleMax),
                                (scaleY * zoom).coerceIn(scaleMin, scaleMax)
                            )
                        }
                        if (abs(gestureRotation) > 0.1f) {
                            onRotationChanged(rotation + gestureRotation)
                        }
                    },
                    onGestureEnd = {
                        isDragging = false
                        activeHandle = HandleType.NONE
                        onTransformEnded()
                    }
                )
            }
            .pointerInput(positionX, positionY, scaleX, scaleY, rotation, previewWidth, previewHeight) {
                var dragStarted = false
                detectDragGestures(
                    orientationLock = null,
                    onDragStart = { down, _, _ ->
                        val offset = down.position
                        dragStartOffset = offset
                        startScaleX = scaleX
                        startScaleY = scaleY
                        startRotation = rotation

                        val geometry = transformOverlayGeometry(
                            positionX = positionX,
                            positionY = positionY,
                            scaleX = scaleX,
                            scaleY = scaleY,
                            actualWidth = size.width.toFloat(),
                            actualHeight = size.height.toFloat(),
                            previewWidthFallback = previewWidth,
                            previewHeightFallback = previewHeight
                        )
                        val hw = geometry.halfWidth
                        val hh = geometry.halfHeight
                        val centerX = geometry.centerX
                        val centerY = geometry.centerY
                        dragStartCenter = Offset(centerX, centerY)
                        val corners = listOf(
                            Offset(centerX - hw, centerY - hh), // TL
                            Offset(centerX + hw, centerY - hh), // TR
                            Offset(centerX + hw, centerY + hh), // BR
                            Offset(centerX - hw, centerY + hh), // BL
                        )
                        val rotatePos = Offset(centerX, centerY - hh - rotateHandleDistancePx)
                        val hitRadius = handleRadiusPx * bounds.HANDLE_HIT_RADIUS_FACTOR

                        activeHandle = when {
                            offset.distTo(corners[0]) < hitRadius -> HandleType.SCALE_TL
                            offset.distTo(corners[1]) < hitRadius -> HandleType.SCALE_TR
                            offset.distTo(corners[2]) < hitRadius -> HandleType.SCALE_BR
                            offset.distTo(corners[3]) < hitRadius -> HandleType.SCALE_BL
                            offset.distTo(rotatePos) < hitRadius -> HandleType.ROTATE
                            offset.distTo(Offset(centerX, centerY)) < hitRadius -> HandleType.ANCHOR
                            isInsideBounds(offset, centerX, centerY, hw, hh) -> HandleType.MOVE
                            else -> HandleType.NONE
                        }
                        dragStarted = activeHandle != HandleType.NONE
                        if (dragStarted) {
                            isDragging = true
                            onTransformStarted()
                        }
                    },
                    onDrag = { change, dragAmount ->
                        if (!dragStarted) return@detectDragGestures
                        when (activeHandle) {
                            HandleType.MOVE -> {
                                val dx = dragAmount.x / (size.width / 2f)
                                val dy = dragAmount.y / (size.height / 2f)
                                onPositionChanged(
                                    (positionX + dx).coerceIn(-positionLimit, positionLimit),
                                    (positionY + dy).coerceIn(-positionLimit, positionLimit)
                                )
                            }
                            HandleType.SCALE_TL, HandleType.SCALE_TR,
                            HandleType.SCALE_BR, HandleType.SCALE_BL -> {
                                val dx = (change.position.x - dragStartOffset.x) / size.width
                                val dy = (change.position.y - dragStartOffset.y) / size.height
                                val dragGain = bounds.CLIP_SCALE_DRAG_GAIN
                                val scaleFactor = when (activeHandle) {
                                    HandleType.SCALE_BR, HandleType.SCALE_TR -> 1f + dx * dragGain
                                    HandleType.SCALE_TL, HandleType.SCALE_BL -> 1f - dx * dragGain
                                    else -> 1f
                                }
                                val scaleFactorY = when (activeHandle) {
                                    HandleType.SCALE_BR, HandleType.SCALE_BL -> 1f + dy * dragGain
                                    HandleType.SCALE_TL, HandleType.SCALE_TR -> 1f - dy * dragGain
                                    else -> 1f
                                }
                                onScaleChanged(
                                    (startScaleX * scaleFactor).coerceIn(scaleMin, scaleMax),
                                    (startScaleY * scaleFactorY).coerceIn(scaleMin, scaleMax)
                                )
                            }
                            HandleType.ROTATE -> {
                                // Rotate by the delta from where the handle was grabbed,
                                // not the absolute finger angle — otherwise the clip snaps
                                // to the finger position on the first drag frame.
                                val startAngle = atan2(
                                    dragStartOffset.x - dragStartCenter.x,
                                    -(dragStartOffset.y - dragStartCenter.y)
                                ) * 180f / PI.toFloat()
                                val currentAngle = atan2(
                                    change.position.x - dragStartCenter.x,
                                    -(change.position.y - dragStartCenter.y)
                                ) * 180f / PI.toFloat()
                                onRotationChanged(startRotation + (currentAngle - startAngle))
                            }
                            HandleType.ANCHOR -> {
                                val nx = (change.position.x / size.width).coerceIn(anchorMin, anchorMax)
                                val ny = (change.position.y / size.height).coerceIn(anchorMin, anchorMax)
                                onAnchorChanged(nx, ny)
                            }
                            HandleType.NONE,
                            HandleType.TRANSFORM -> {}
                        }
                    },
                    onDragEnd = { _ ->
                        isDragging = false
                        activeHandle = HandleType.NONE
                        if (dragStarted) {
                            dragStarted = false
                            onTransformEnded()
                        }
                    },
                    onDragCancel = {
                        isDragging = false
                        activeHandle = HandleType.NONE
                        if (dragStarted) {
                            dragStarted = false
                            onTransformEnded()
                        }
                    }
                )
            }
    } else {
        Modifier
    }
    Canvas(
        modifier = modifier
            .fillMaxSize()
            .then(gestureModifier)
            .semantics {
                stateDescription = accessibilityState
                customActions = accessibilityActions
            }
    ) {
        val geometry = transformOverlayGeometry(
            positionX = positionX,
            positionY = positionY,
            scaleX = scaleX,
            scaleY = scaleY,
            actualWidth = size.width,
            actualHeight = size.height,
            previewWidthFallback = previewWidth,
            previewHeightFallback = previewHeight
        )
        val baseWidth = geometry.width
        val baseHeight = geometry.height
        val centerX = geometry.centerX
        val centerY = geometry.centerY
        val hw = baseWidth / 2f
        val hh = baseHeight / 2f

        // Center guides (crosshair when near center)
        if (abs(positionX) < 0.02f) {
            drawLine(DoraeffectzAccents.Green.copy(alpha = 0.4f), Offset(size.width / 2f, 0f), Offset(size.width / 2f, size.height), 1f)
        }
        if (abs(positionY) < 0.02f) {
            drawLine(DoraeffectzAccents.Green.copy(alpha = 0.4f), Offset(0f, size.height / 2f), Offset(size.width, size.height / 2f), 1f)
        }

        // Draw within rotation context
        rotate(rotation, pivot = Offset(centerX, centerY)) {
            // Bounding box
            drawRect(
                DoraeffectzAccents.Mauve.copy(alpha = 0.6f),
                topLeft = Offset(centerX - hw, centerY - hh),
                size = androidx.compose.ui.geometry.Size(baseWidth, baseHeight),
                style = Stroke(width = 1.5f)
            )

            // Dashed diagonals (when scaling)
            if (activeHandle.isScale()) {
                drawLine(
                    DoraeffectzAccents.Mauve.copy(alpha = 0.2f),
                    Offset(centerX - hw, centerY - hh),
                    Offset(centerX + hw, centerY + hh),
                    1f
                )
                drawLine(
                    DoraeffectzAccents.Mauve.copy(alpha = 0.2f),
                    Offset(centerX + hw, centerY - hh),
                    Offset(centerX - hw, centerY + hh),
                    1f
                )
            }

            // Corner handles
            val corners = listOf(
                Offset(centerX - hw, centerY - hh),
                Offset(centerX + hw, centerY - hh),
                Offset(centerX + hw, centerY + hh),
                Offset(centerX - hw, centerY + hh),
            )
            corners.forEach { corner ->
                drawCircle(Color.White, handleRadiusPx + 1.5f, corner)
                drawCircle(DoraeffectzAccents.Mauve, handleRadiusPx, corner)
            }

            // Edge midpoint handles
            val midpoints = listOf(
                Offset(centerX, centerY - hh),
                Offset(centerX + hw, centerY),
                Offset(centerX, centerY + hh),
                Offset(centerX - hw, centerY),
            )
            midpoints.forEach { mid ->
                drawCircle(Color.White, handleRadiusPx * 0.6f + 1.5f, mid)
                drawCircle(DoraeffectzAccents.Mauve.copy(alpha = 0.7f), handleRadiusPx * 0.6f, mid)
            }

            // Rotation handle (line + circle above top center)
            val rotateStart = Offset(centerX, centerY - hh)
            val rotateEnd = Offset(centerX, centerY - hh - rotateHandleDistancePx)
            drawLine(DoraeffectzAccents.Mauve.copy(alpha = 0.6f), rotateStart, rotateEnd, 1.5f)
            drawCircle(Color.White, handleRadiusPx + 1.5f, rotateEnd)
            drawCircle(DoraeffectzAccents.Mauve, handleRadiusPx, rotateEnd)
            // Rotation arrow icon
            val arrowSize = handleRadiusPx * 0.5f
            val arrowPath = Path().apply {
                moveTo(rotateEnd.x - arrowSize, rotateEnd.y - arrowSize * 0.4f)
                lineTo(rotateEnd.x, rotateEnd.y - arrowSize * 1.2f)
                lineTo(rotateEnd.x + arrowSize, rotateEnd.y - arrowSize * 0.4f)
            }
            drawPath(arrowPath, DoraeffectzAccents.Mauve, style = Stroke(1.5f))

            // Anchor point (center crosshair)
            val anchorPos = Offset(
                centerX - hw + anchorX * baseWidth,
                centerY - hh + anchorY * baseHeight
            )
            drawCircle(DoraeffectzAccents.Peach.copy(alpha = 0.5f), 4f, anchorPos)
            drawLine(DoraeffectzAccents.Peach.copy(alpha = 0.5f), Offset(anchorPos.x - 8f, anchorPos.y), Offset(anchorPos.x + 8f, anchorPos.y), 1f)
            drawLine(DoraeffectzAccents.Peach.copy(alpha = 0.5f), Offset(anchorPos.x, anchorPos.y - 8f), Offset(anchorPos.x, anchorPos.y + 8f), 1f)
        }

        // Info label
        if (isDragging) {
            val infoText = when (activeHandle) {
                HandleType.MOVE -> "X:%.2f Y:%.2f".format(positionX, positionY)
                HandleType.ROTATE -> "%.1f°".format(rotation)
                HandleType.SCALE_TL, HandleType.SCALE_TR, HandleType.SCALE_BR, HandleType.SCALE_BL ->
                    "%.0f%% x %.0f%%".format(scaleX * 100, scaleY * 100)
                HandleType.TRANSFORM -> "%.0f%% / %.1f deg".format(scaleX * 100, rotation)
                else -> ""
            }
            // Info rendered via drawContext if needed (keeping simple for now)
        }
    }
}

private enum class HandleType {
    NONE, MOVE, SCALE_TL, SCALE_TR, SCALE_BR, SCALE_BL, ROTATE, ANCHOR, TRANSFORM;

    fun isScale() = this == SCALE_TL || this == SCALE_TR || this == SCALE_BR || this == SCALE_BL
}

internal data class TransformOverlayGeometry(
    val width: Float,
    val height: Float,
    val centerX: Float,
    val centerY: Float
) {
    val halfWidth: Float = width / 2f
    val halfHeight: Float = height / 2f
}

internal fun transformOverlayGeometry(
    positionX: Float,
    positionY: Float,
    scaleX: Float,
    scaleY: Float,
    actualWidth: Float,
    actualHeight: Float,
    previewWidthFallback: Float,
    previewHeightFallback: Float
): TransformOverlayGeometry {
    val width = actualWidth.takeIf { it > 0f } ?: previewWidthFallback.coerceAtLeast(1f)
    val height = actualHeight.takeIf { it > 0f } ?: previewHeightFallback.coerceAtLeast(1f)
    return TransformOverlayGeometry(
        width = width * PreviewManipulationBounds.CLIP_WIDTH_FRACTION * scaleX,
        height = height * PreviewManipulationBounds.CLIP_HEIGHT_FRACTION * scaleY,
        centerX = width / 2f + positionX * width / 2f,
        centerY = height / 2f + positionY * height / 2f
    )
}

internal fun transformOverlayPanToNormalizedDelta(
    pan: Offset,
    width: Float,
    height: Float
): Pair<Float, Float> {
    val safeWidth = width.coerceAtLeast(1f)
    val safeHeight = height.coerceAtLeast(1f)
    return (pan.x / (safeWidth / 2f)) to (pan.y / (safeHeight / 2f))
}

internal fun shouldHandleTransformGesture(
    pointerCount: Int,
    zoom: Float,
    rotation: Float,
    pan: Offset
): Boolean {
    return pointerCount >= 2 &&
        (abs(zoom - 1f) > 0.001f || abs(rotation) > 0.1f || pan.getDistance() > 0.001f)
}

private suspend fun PointerInputScope.detectTransformGesturesWithLifecycle(
    onGestureStart: () -> Unit,
    onGesture: (pan: Offset, zoom: Float, rotation: Float, pointerCount: Int) -> Unit,
    onGestureEnd: () -> Unit
) {
    awaitEachGesture {
        awaitFirstDown(requireUnconsumed = false)
        var pastTouchSlop = false
        var accumulatedZoom = 1f
        var accumulatedRotation = 0f
        var accumulatedPan = Offset.Zero
        val touchSlop = viewConfiguration.touchSlop
        var pressed = true
        while (pressed) {
            val event = awaitPointerEvent()
            pressed = event.changes.any { it.pressed }
            val pointerCount = event.changes.count { it.pressed }
            if (pointerCount < 2) {
                continue
            }
            val zoomChange = event.calculateZoom()
            val rotationChange = event.calculateRotation()
            val panChange = event.calculatePan()
            if (!pastTouchSlop) {
                accumulatedZoom *= zoomChange
                accumulatedRotation += rotationChange
                accumulatedPan += panChange
                val centroidSize = event.calculateCentroidSize(useCurrent = false)
                val zoomMotion = abs(1f - accumulatedZoom) * centroidSize
                val rotationMotion = abs(
                    accumulatedRotation * PI.toFloat() * centroidSize /
                        PreviewManipulationBounds.HALF_TURN_DEGREES
                )
                val panMotion = accumulatedPan.getDistance()
                pastTouchSlop = zoomMotion > touchSlop ||
                    rotationMotion > touchSlop ||
                    panMotion > touchSlop
                if (pastTouchSlop) {
                    onGestureStart()
                }
            }
            if (pastTouchSlop) {
                onGesture(panChange, zoomChange, rotationChange, pointerCount)
                event.changes.forEach { change ->
                    if (change.positionChanged()) {
                        change.consume()
                    }
                }
            }
        }
        if (pastTouchSlop) {
            onGestureEnd()
        }
    }
}

private fun Offset.distTo(other: Offset): Float {
    val dx = x - other.x
    val dy = y - other.y
    return sqrt(dx * dx + dy * dy)
}

private fun isInsideBounds(point: Offset, cx: Float, cy: Float, hw: Float, hh: Float): Boolean {
    return point.x in (cx - hw)..(cx + hw) && point.y in (cy - hh)..(cy + hh)
}
