package com.doraeffectz.editor.ui.editor

import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.calculateCentroidSize
import androidx.compose.foundation.gestures.calculatePan
import androidx.compose.foundation.gestures.calculateRotation
import androidx.compose.foundation.gestures.calculateZoom
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.pointer.PointerInputScope
import kotlin.math.PI
import kotlin.math.abs

/**
 * Central gesture loop for direct manipulation inside the preview frame.
 *
 * Targets are resolved once on pointer down from the latest composition
 * snapshot, then all updates are computed from that gesture-start state. That
 * keeps drag/scale/rotate bounded and avoids feedback loops while the state
 * flow recomposes the preview mid-gesture.
 */
internal suspend fun PointerInputScope.detectPreviewManipulationGestures(
    latestSnapshot: () -> PreviewManipulationSnapshot,
) {
    val handleRadiusPx = PreviewManipulationBounds.HANDLE_RADIUS.toPx()
    val rotateDistancePx = PreviewManipulationBounds.ROTATE_HANDLE_DISTANCE.toPx()
    val handleHitRadiusPx = handleRadiusPx * PreviewManipulationBounds.HANDLE_HIT_RADIUS_FACTOR
    val overlayPaddingPx = PreviewManipulationBounds.OVERLAY_HIT_PADDING.toPx()
    val angleThresholdPx = PreviewManipulationBounds.ANGLE_EPSILON_DISTANCE.toPx()
    val touchSlop = viewConfiguration.touchSlop

    awaitEachGesture {
        val down = awaitFirstDown(requireUnconsumed = false)
        val initialSnapshot = latestSnapshot()
        val resolved = resolvePreviewTouch(
            snapshot = initialSnapshot,
            point = down.position,
            handleHitRadius = handleHitRadiusPx,
            rotateDistance = rotateDistancePx,
            overlayPadding = overlayPaddingPx,
        )
        val target = resolved.target
        val handle = resolved.handle
        val start = target?.startState()
        val frameWidth = sanitizeFrameDimension(initialSnapshot.frameWidthPx)
        val frameHeight = sanitizeFrameDimension(initialSnapshot.frameHeightPx)
        val startCenter = start?.center ?: down.position
        val startDistance = distanceBetween(down.position, startCenter).coerceAtLeast(1f)

        var started = false
        var canceled = false
        var multiMode = false
        var singleRotationDelta = 0f
        var lastAngle = angleDegrees(startCenter, down.position)

        var currentPosX = start?.positionX ?: 0f
        var currentPosY = start?.positionY ?: 0f
        var currentScale = start?.scale ?: 1f
        var currentScaleX = start?.scaleX ?: 1f
        var currentScaleY = start?.scaleY ?: 1f
        var currentRotation = start?.rotation ?: 0f

        var basePosX = currentPosX
        var basePosY = currentPosY
        var baseScale = currentScale
        var baseScaleX = currentScaleX
        var baseScaleY = currentScaleY
        var baseRotation = currentRotation
        var multiPan = Offset.Zero
        var multiZoom = 1f
        var multiRotation = 0f
        var preSlopZoom = 1f
        var preSlopRotation = 0f
        var preSlopPan = Offset.Zero

        fun emitValues(
            positionX: Float,
            positionY: Float,
            scale: Float,
            scaleX: Float,
            scaleY: Float,
            rotation: Float,
        ) {
            when (val activeTarget = target) {
                is PreviewManipulationTarget.ClipTarget -> {
                    val px = positionX.coerceIn(
                        -PreviewManipulationBounds.CLIP_POSITION_RANGE,
                        PreviewManipulationBounds.CLIP_POSITION_RANGE,
                    )
                    val py = positionY.coerceIn(
                        -PreviewManipulationBounds.CLIP_POSITION_RANGE,
                        PreviewManipulationBounds.CLIP_POSITION_RANGE,
                    )
                    val sx = scaleX.coerceIn(
                        PreviewManipulationBounds.CLIP_SCALE_MIN,
                        PreviewManipulationBounds.CLIP_SCALE_MAX,
                    )
                    val sy = scaleY.coerceIn(
                        PreviewManipulationBounds.CLIP_SCALE_MIN,
                        PreviewManipulationBounds.CLIP_SCALE_MAX,
                    )
                    val rot = rotation.coerceIn(
                        -PreviewManipulationBounds.CLIP_ROTATION_LIMIT,
                        PreviewManipulationBounds.CLIP_ROTATION_LIMIT,
                    )
                    currentPosX = px
                    currentPosY = py
                    currentScale = 1f
                    currentScaleX = sx
                    currentScaleY = sy
                    currentRotation = rot
                    latestSnapshot().onClipTransformChanged(
                        activeTarget.id,
                        px,
                        py,
                        sx,
                        sy,
                        rot,
                    )
                }
                is PreviewManipulationTarget.ImageTarget -> {
                    val px = positionX.coerceIn(
                        -PreviewManipulationBounds.IMAGE_POSITION_RANGE,
                        PreviewManipulationBounds.IMAGE_POSITION_RANGE,
                    )
                    val py = positionY.coerceIn(
                        -PreviewManipulationBounds.IMAGE_POSITION_RANGE,
                        PreviewManipulationBounds.IMAGE_POSITION_RANGE,
                    )
                    val sc = scale.coerceIn(
                        PreviewManipulationBounds.IMAGE_SCALE_MIN,
                        PreviewManipulationBounds.IMAGE_SCALE_MAX,
                    )
                    val rot = rotation.coerceIn(
                        -PreviewManipulationBounds.ROTATION_LIMIT,
                        PreviewManipulationBounds.ROTATION_LIMIT,
                    )
                    currentPosX = px
                    currentPosY = py
                    currentScale = sc
                    currentScaleX = sc
                    currentScaleY = sc
                    currentRotation = rot
                    latestSnapshot().onImageTransform(
                        activeTarget.id,
                        px,
                        py,
                        sc,
                        rot,
                    )
                }
                is PreviewManipulationTarget.TextTarget -> {
                    val px = positionX.coerceIn(
                        PreviewManipulationBounds.TEXT_POSITION_MIN,
                        PreviewManipulationBounds.TEXT_POSITION_MAX,
                    )
                    val py = positionY.coerceIn(
                        PreviewManipulationBounds.TEXT_POSITION_MIN,
                        PreviewManipulationBounds.TEXT_POSITION_MAX,
                    )
                    val sx = scaleX.coerceIn(
                        PreviewManipulationBounds.TEXT_SCALE_MIN,
                        PreviewManipulationBounds.TEXT_SCALE_MAX,
                    )
                    val sy = scaleY.coerceIn(
                        PreviewManipulationBounds.TEXT_SCALE_MIN,
                        PreviewManipulationBounds.TEXT_SCALE_MAX,
                    )
                    val rot = rotation.coerceIn(
                        -PreviewManipulationBounds.ROTATION_LIMIT,
                        PreviewManipulationBounds.ROTATION_LIMIT,
                    )
                    currentPosX = px
                    currentPosY = py
                    currentScale = 1f
                    currentScaleX = sx
                    currentScaleY = sy
                    currentRotation = rot
                    latestSnapshot().onTextTransform(
                        activeTarget.id,
                        px,
                        py,
                        sx,
                        sy,
                        rot,
                    )
                }
                null -> Unit
            }
        }

        fun beginGesture() {
            val activeTarget = target ?: return
            val latest = latestSnapshot()
            when (activeTarget) {
                is PreviewManipulationTarget.ClipTarget -> {
                    if (latest.selectedOverlay != null) latest.onSelectOverlay(null)
                    if (!latest.clipSelected) latest.onSelectClip(activeTarget.id)
                    latest.onClipTransformStarted()
                }
                is PreviewManipulationTarget.ImageTarget -> {
                    val selection = PreviewOverlaySelection.Image(activeTarget.id)
                    if (latest.selectedOverlay != selection) latest.onSelectOverlay(selection)
                    latest.onBeginImageAdjust()
                }
                is PreviewManipulationTarget.TextTarget -> {
                    val selection = PreviewOverlaySelection.Text(activeTarget.id)
                    if (latest.selectedOverlay != selection) latest.onSelectOverlay(selection)
                    latest.onBeginTextAdjust()
                }
            }
            started = true
        }

        fun endGesture() {
            if (!started) return
            val latest = latestSnapshot()
            when (target) {
                is PreviewManipulationTarget.ClipTarget -> latest.onClipTransformEnded()
                is PreviewManipulationTarget.ImageTarget -> latest.onEndImageAdjust()
                is PreviewManipulationTarget.TextTarget -> latest.onEndTextAdjust()
                null -> Unit
            }
        }

        fun applySingle(pointer: Offset) {
            val gestureStart = start ?: return
            val dx = pointer.x - down.position.x
            val dy = pointer.y - down.position.y
            when (handle) {
                ManipulationHandle.MOVE -> when (target) {
                    is PreviewManipulationTarget.ClipTarget -> emitValues(
                        gestureStart.positionX + dx / (frameWidth / 2f),
                        gestureStart.positionY + dy / (frameHeight / 2f),
                        1f,
                        gestureStart.scaleX,
                        gestureStart.scaleY,
                        gestureStart.rotation,
                    )
                    is PreviewManipulationTarget.ImageTarget -> emitValues(
                        gestureStart.positionX + dx / (frameWidth / 2f),
                        gestureStart.positionY + dy / (frameHeight / 2f),
                        gestureStart.scale,
                        gestureStart.scaleX,
                        gestureStart.scaleY,
                        gestureStart.rotation,
                    )
                    is PreviewManipulationTarget.TextTarget -> emitValues(
                        gestureStart.positionX + dx / frameWidth,
                        gestureStart.positionY + dy / frameHeight,
                        1f,
                        gestureStart.scaleX,
                        gestureStart.scaleY,
                        gestureStart.rotation,
                    )
                }
                ManipulationHandle.SCALE_TL,
                ManipulationHandle.SCALE_TR,
                ManipulationHandle.SCALE_BR,
                ManipulationHandle.SCALE_BL,
                -> when (target) {
                    is PreviewManipulationTarget.ClipTarget -> {
                        val dxNorm = dx / frameWidth
                        val dyNorm = dy / frameHeight
                        val dragGain = PreviewManipulationBounds.CLIP_SCALE_DRAG_GAIN
                        val expandsRight = handle == ManipulationHandle.SCALE_BR ||
                            handle == ManipulationHandle.SCALE_TR
                        val expandsDown = handle == ManipulationHandle.SCALE_BR ||
                            handle == ManipulationHandle.SCALE_BL
                        val factorX = 1f + (if (expandsRight) dxNorm else -dxNorm) * dragGain
                        val factorY = 1f + (if (expandsDown) dyNorm else -dyNorm) * dragGain
                        emitValues(
                            gestureStart.positionX,
                            gestureStart.positionY,
                            gestureStart.scale,
                            gestureStart.scaleX * factorX,
                            gestureStart.scaleY * factorY,
                            gestureStart.rotation,
                        )
                    }
                    is PreviewManipulationTarget.ImageTarget -> {
                        val ratio = distanceBetween(pointer, gestureStart.center) / startDistance
                        emitValues(
                            gestureStart.positionX,
                            gestureStart.positionY,
                            gestureStart.scale * ratio,
                            gestureStart.scaleX,
                            gestureStart.scaleY,
                            gestureStart.rotation,
                        )
                    }
                    is PreviewManipulationTarget.TextTarget -> {
                        val ratio = distanceBetween(pointer, gestureStart.center) / startDistance
                        emitValues(
                            gestureStart.positionX,
                            gestureStart.positionY,
                            1f,
                            gestureStart.scaleX * ratio,
                            gestureStart.scaleY * ratio,
                            gestureStart.rotation,
                        )
                    }
                }
                ManipulationHandle.ROTATE -> {
                    if (distanceBetween(pointer, gestureStart.center) > angleThresholdPx) {
                        val angle = angleDegrees(gestureStart.center, pointer)
                        singleRotationDelta += normalizeDeltaAngle(angle - lastAngle)
                        lastAngle = angle
                    }
                    val rotation = gestureStart.rotation + singleRotationDelta
                    when (target) {
                        is PreviewManipulationTarget.ClipTarget -> emitValues(
                            gestureStart.positionX,
                            gestureStart.positionY,
                            gestureStart.scale,
                            gestureStart.scaleX,
                            gestureStart.scaleY,
                            rotation,
                        )
                        is PreviewManipulationTarget.ImageTarget -> emitValues(
                            gestureStart.positionX,
                            gestureStart.positionY,
                            gestureStart.scale,
                            gestureStart.scaleX,
                            gestureStart.scaleY,
                            rotation,
                        )
                        is PreviewManipulationTarget.TextTarget -> emitValues(
                            gestureStart.positionX,
                            gestureStart.positionY,
                            gestureStart.scale,
                            gestureStart.scaleX,
                            gestureStart.scaleY,
                            rotation,
                        )
                    }
                }
                ManipulationHandle.ANCHOR -> if (target is PreviewManipulationTarget.ClipTarget) {
                    // Map the pointer into the clip's local box so the stored
                    // anchor matches where TransformOverlay draws it.
                    val local = target.box.toLocal(pointer)
                    val nx = ((local.x + target.box.halfWidth) / target.box.width.coerceAtLeast(1f))
                        .coerceIn(
                            PreviewManipulationBounds.ANCHOR_MIN,
                            PreviewManipulationBounds.ANCHOR_MAX,
                        )
                    val ny = ((local.y + target.box.halfHeight) / target.box.height.coerceAtLeast(1f))
                        .coerceIn(
                            PreviewManipulationBounds.ANCHOR_MIN,
                            PreviewManipulationBounds.ANCHOR_MAX,
                        )
                    latestSnapshot().onClipAnchorChanged(nx, ny)
                }
                ManipulationHandle.NONE -> Unit
            }
        }

        fun applyMulti() {
            when (target) {
                is PreviewManipulationTarget.ClipTarget -> emitValues(
                    basePosX + multiPan.x / (frameWidth / 2f),
                    basePosY + multiPan.y / (frameHeight / 2f),
                    1f,
                    baseScaleX * multiZoom,
                    baseScaleY * multiZoom,
                    baseRotation + multiRotation,
                )
                is PreviewManipulationTarget.ImageTarget -> emitValues(
                    basePosX + multiPan.x / (frameWidth / 2f),
                    basePosY + multiPan.y / (frameHeight / 2f),
                    baseScale * multiZoom,
                    baseScale,
                    baseScale,
                    baseRotation + multiRotation,
                )
                is PreviewManipulationTarget.TextTarget -> emitValues(
                    basePosX + multiPan.x / frameWidth,
                    basePosY + multiPan.y / frameHeight,
                    1f,
                    baseScaleX * multiZoom,
                    baseScaleY * multiZoom,
                    baseRotation + multiRotation,
                )
                null -> Unit
            }
        }

        try {
            while (true) {
                val event = awaitPointerEvent()
                val pressed = event.changes.filter { it.pressed }
                if (pressed.isEmpty()) break
                if (!started && event.changes.any { it.isConsumed }) {
                    canceled = true
                    break
                }
                val pointerCount = pressed.size
                if (pointerCount >= 2) {
                    val zoomChange = event.calculateZoom()
                    val rotationChange = event.calculateRotation()
                    val panChange = event.calculatePan()
                    if (!started) {
                        if (target == null) {
                            canceled = true
                            event.changes.forEach { it.consume() }
                            break
                        }
                        preSlopZoom *= zoomChange
                        preSlopRotation += rotationChange
                        preSlopPan += panChange
                        val centroidSize = event.calculateCentroidSize(useCurrent = false)
                        val zoomMotion = abs(1f - preSlopZoom) * centroidSize
                        val rotationMotion = abs(
                            preSlopRotation * PI.toFloat() * centroidSize /
                                PreviewManipulationBounds.HALF_TURN_DEGREES
                        )
                        val panMotion = preSlopPan.getDistance()
                        if (zoomMotion > touchSlop ||
                            rotationMotion > touchSlop ||
                            panMotion > touchSlop
                        ) {
                            beginGesture()
                            multiMode = true
                            multiPan = preSlopPan
                            multiZoom = preSlopZoom
                            multiRotation = preSlopRotation
                            applyMulti()
                            event.changes.forEach { it.consume() }
                        }
                    } else if (!multiMode) {
                        multiMode = true
                        basePosX = currentPosX
                        basePosY = currentPosY
                        baseScale = currentScale
                        baseScaleX = currentScaleX
                        baseScaleY = currentScaleY
                        baseRotation = currentRotation
                        multiPan = Offset.Zero
                        multiZoom = 1f
                        multiRotation = 0f
                        event.changes.forEach { it.consume() }
                    } else {
                        multiZoom *= zoomChange
                        multiRotation += rotationChange
                        multiPan += panChange
                        applyMulti()
                        event.changes.forEach { it.consume() }
                    }
                } else {
                    val pointer = pressed[0].position
                    if (multiMode) {
                        event.changes.forEach { it.consume() }
                    } else if (!started) {
                        val delta = pointer - down.position
                        if (delta.getDistance() > touchSlop) {
                            if (target != null && handle != ManipulationHandle.NONE) {
                                beginGesture()
                                applySingle(pointer)
                                event.changes.forEach { it.consume() }
                            } else {
                                canceled = true
                                event.changes.forEach { it.consume() }
                                break
                            }
                        }
                    } else {
                        applySingle(pointer)
                        event.changes.forEach { it.consume() }
                    }
                }
            }
        } finally {
            if (started) {
                endGesture()
            } else if (!canceled) {
                val latest = latestSnapshot()
                when (val tapped = target) {
                    is PreviewManipulationTarget.ImageTarget -> {
                        latest.onSelectOverlay(PreviewOverlaySelection.Image(tapped.id))
                    }
                    is PreviewManipulationTarget.TextTarget -> {
                        latest.onSelectOverlay(PreviewOverlaySelection.Text(tapped.id))
                    }
                    is PreviewManipulationTarget.ClipTarget -> {
                        if (latest.selectedOverlay != null) latest.onSelectOverlay(null)
                        if (!latest.clipSelected) latest.onSelectClip(tapped.id)
                    }
                    null -> {
                        if (latest.selectedOverlay != null) latest.onSelectOverlay(null)
                        val clip = latest.clipTarget
                        if (clip != null && !latest.clipSelected) latest.onSelectClip(clip.id)
                    }
                }
            }
        }
    }
}
