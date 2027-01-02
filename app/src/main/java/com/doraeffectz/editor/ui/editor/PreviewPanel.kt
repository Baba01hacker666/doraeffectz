package com.doraeffectz.editor.ui.editor

import com.doraeffectz.editor.ui.theme.LocalDoraeffectzColors
import android.os.Build
import android.view.SurfaceView
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import com.doraeffectz.editor.ui.icons.Icons
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.media3.common.Player
import androidx.media3.common.PlaybackException
import androidx.media3.common.util.UnstableApi
import androidx.media3.ui.PlayerView
import com.doraeffectz.editor.R
import com.doraeffectz.editor.engine.Android15MediaPolicy
import com.doraeffectz.editor.engine.VideoEngine
import com.doraeffectz.editor.model.AspectRatio
import com.doraeffectz.editor.model.Caption
import com.doraeffectz.editor.model.Clip
import com.doraeffectz.editor.model.ImageOverlay
import com.doraeffectz.editor.model.Resolution
import com.doraeffectz.editor.model.TextOverlay
import com.doraeffectz.editor.ui.DoraeffectzTestTags
import com.doraeffectz.editor.ui.theme.DoraeffectzAccents
import com.doraeffectz.editor.ui.theme.Radius
import java.util.Locale

@Composable
internal fun Modifier.previewTransformAccessibilityModifier(
    canTransformPreview: Boolean,
    positionX: Float,
    positionY: Float,
    scaleX: Float,
    scaleY: Float,
    rotation: Float,
    onPreviewTransformStarted: () -> Unit,
    onPreviewTransformEnded: () -> Unit,
    onPreviewTransformChanged: (dx: Float, dy: Float, scaleChange: Float, rotationChange: Float) -> Unit,
): Modifier {
    val accessibilityState = if (canTransformPreview) {
        stringResource(
            R.string.preview_accessibility_state,
            positionX,
            positionY,
            scaleX,
            scaleY,
            rotation,
        )
    } else {
        stringResource(R.string.preview_accessibility_unavailable)
    }
    fun runAccessibilityTransform(
        dx: Float = 0f,
        dy: Float = 0f,
        scaleChange: Float = 1f,
        rotationChange: Float = 0f,
    ): Boolean {
        if (!canTransformPreview) return false
        onPreviewTransformStarted()
        onPreviewTransformChanged(dx, dy, scaleChange, rotationChange)
        onPreviewTransformEnded()
        return true
    }
    val accessibilityActions = if (canTransformPreview) {
        listOf(
            CustomAccessibilityAction(stringResource(R.string.accessibility_move_left)) {
                runAccessibilityTransform(
                    dx = -PreviewManipulationBounds.CLIP_ACCESSIBILITY_PAN_DELTA
                )
            },
            CustomAccessibilityAction(stringResource(R.string.accessibility_move_right)) {
                runAccessibilityTransform(
                    dx = PreviewManipulationBounds.CLIP_ACCESSIBILITY_PAN_DELTA
                )
            },
            CustomAccessibilityAction(stringResource(R.string.accessibility_move_up)) {
                runAccessibilityTransform(
                    dy = -PreviewManipulationBounds.CLIP_ACCESSIBILITY_PAN_DELTA
                )
            },
            CustomAccessibilityAction(stringResource(R.string.accessibility_move_down)) {
                runAccessibilityTransform(
                    dy = PreviewManipulationBounds.CLIP_ACCESSIBILITY_PAN_DELTA
                )
            },
            CustomAccessibilityAction(stringResource(R.string.accessibility_zoom_in)) {
                runAccessibilityTransform(scaleChange = 1.1f)
            },
            CustomAccessibilityAction(stringResource(R.string.accessibility_zoom_out)) {
                runAccessibilityTransform(scaleChange = 0.9f)
            },
            CustomAccessibilityAction(stringResource(R.string.accessibility_rotate_counterclockwise)) {
                runAccessibilityTransform(rotationChange = -5f)
            },
            CustomAccessibilityAction(stringResource(R.string.accessibility_rotate_clockwise)) {
                runAccessibilityTransform(rotationChange = 5f)
            },
        )
    } else {
        emptyList()
    }

    return semantics {
        stateDescription = accessibilityState
        customActions = accessibilityActions
    }
}

@androidx.annotation.OptIn(UnstableApi::class)
@Composable
fun PreviewPanel(
    engine: VideoEngine,
    playheadMs: Long,
    totalDurationMs: Long,
    isPlaying: Boolean,
    isPlaybackRequested: Boolean,
    modifier: Modifier = Modifier,
    isLooping: Boolean = false,
    aspectRatio: AspectRatio = AspectRatio.RATIO_16_9,
    resolution: Resolution = Resolution.FHD_1080P,
    frameRate: Int = 30,
    onTogglePlayback: () -> Unit,
    onToggleLoop: () -> Unit = {},
    onSeek: (Long) -> Unit,
    onAddAudio: () -> Unit = {},
    onAddMedia: () -> Unit = {},
    onPlayerViewReady: (PlayerView) -> Unit = {},
    selectedClipId: String? = null,
    currentTimelineClip: Clip? = null,
    nextTimelineClip: Clip? = null,
    imageOverlays: List<ImageOverlay> = emptyList(),
    textOverlays: List<TextOverlay> = emptyList(),
    captions: List<Caption> = emptyList(),
    onOpenMediaManager: () -> Unit = {},
    jumpToContentMs: Long? = null,
    onJumpToContent: (Long) -> Unit = {},
    onPreviewTransformStarted: () -> Unit = {},
    onPreviewTransformEnded: () -> Unit = {},
    onPreviewTransformChanged: (dx: Float, dy: Float, scaleChange: Float, rotationChange: Float) -> Unit = { _, _, _, _ -> },
    onPreviewClipTransform: (
        clipId: String,
        positionX: Float,
        positionY: Float,
        scaleX: Float,
        scaleY: Float,
        rotation: Float
    ) -> Unit = { _, _, _, _, _, _ -> },
    onPreviewAnchorChanged: (Float, Float) -> Unit = { _, _ -> },
    onSelectClip: (String) -> Unit = {},
    onImageOverlayTransform: (
        id: String,
        positionX: Float,
        positionY: Float,
        scale: Float,
        rotation: Float
    ) -> Unit = { _, _, _, _, _ -> },
    onBeginImageOverlayAdjust: () -> Unit = {},
    onEndImageOverlayAdjust: () -> Unit = {},
    onTextOverlayTransform: (
        id: String,
        positionX: Float,
        positionY: Float,
        scaleX: Float,
        scaleY: Float,
        rotation: Float
    ) -> Unit = { _, _, _, _, _, _ -> },
    onBeginTextOverlayAdjust: () -> Unit = {},
    onEndTextOverlayAdjust: () -> Unit = {},
    showScopesButton: Boolean = false,
    onToggleScopes: () -> Unit = {},
    showCompositionGuides: Boolean = false,
    onToggleCompositionGuides: () -> Unit = {},
    isFullscreenPreview: Boolean = false,
    onToggleFullscreenPreview: () -> Unit = {},
    isSplitPreviewEnabled: Boolean = false,
    onToggleSplitPreview: () -> Unit = {},
    hasActiveEffects: Boolean = false
) {
    val semanticColors = LocalDoraeffectzColors.current
    val canTransformPreview = selectedClipId != null && currentTimelineClip?.id == selectedClipId
    val showGapState = totalDurationMs > 0L && currentTimelineClip == null && !isPlaying
    val showGapPlaybackFrame = totalDurationMs > 0L && currentTimelineClip == null && isPlaying
    val isStageEmpty = totalDurationMs == 0L
    val activeImageOverlays = remember(imageOverlays, playheadMs) {
        imageOverlays.filter { overlay ->
            playheadMs >= overlay.startTimeMs && playheadMs <= overlay.endTimeMs
        }
    }
    val activeTextOverlays = remember(textOverlays, playheadMs) {
        activePreviewTextOverlays(textOverlays, playheadMs)
    }
    val imageOverlayHeights = remember { mutableStateMapOf<String, Float>() }
    val textOverlaySizes = remember { mutableStateMapOf<String, Size>() }
    val dragOverrides = remember { PreviewDragOverrides() }
    LaunchedEffect(
        dragOverrides.clip,
        currentTimelineClip?.positionX,
        currentTimelineClip?.positionY,
        currentTimelineClip?.scaleX,
        currentTimelineClip?.scaleY,
        currentTimelineClip?.rotation,
    ) {
        val pending = dragOverrides.clip
        val clip = currentTimelineClip
        if (pending == null || clip == null) return@LaunchedEffect
        if (pending.id == clip.id &&
            pending.positionX == clip.positionX &&
            pending.positionY == clip.positionY &&
            pending.scaleX == clip.scaleX &&
            pending.scaleY == clip.scaleY &&
            pending.rotation == clip.rotation
        ) {
            dragOverrides.clip = null
        }
    }
    LaunchedEffect(dragOverrides.image, imageOverlays) {
        val pending = dragOverrides.image ?: return@LaunchedEffect
        val base = imageOverlays.firstOrNull { it.id == pending.id } ?: return@LaunchedEffect
        if (base.positionX == pending.positionX &&
            base.positionY == pending.positionY &&
            base.scale == pending.scale &&
            base.rotation == pending.rotation
        ) {
            dragOverrides.image = null
        }
    }
    LaunchedEffect(dragOverrides.text, textOverlays) {
        val pending = dragOverrides.text ?: return@LaunchedEffect
        val base = textOverlays.firstOrNull { it.id == pending.id } ?: return@LaunchedEffect
        if (base.positionX == pending.positionX &&
            base.positionY == pending.positionY &&
            base.scaleX == pending.scaleX &&
            base.scaleY == pending.scaleY &&
            base.rotation == pending.rotation
        ) {
            dragOverrides.text = null
        }
    }
    var selectedPreviewOverlay by remember { mutableStateOf<PreviewOverlaySelection?>(null) }
    val effectiveSelectedOverlay = when (val selected = selectedPreviewOverlay) {
        is PreviewOverlaySelection.Image -> selected.takeIf { current ->
            activeImageOverlays.any { it.id == current.id }
        }
        is PreviewOverlaySelection.Text -> selected.takeIf { current ->
            activeTextOverlays.any { it.id == current.id }
        }
        null -> null
    }
    LaunchedEffect(selectedClipId) {
        if (selectedClipId != null) selectedPreviewOverlay = null
    }
    LaunchedEffect(effectiveSelectedOverlay) {
        if (selectedPreviewOverlay != null && effectiveSelectedOverlay == null) {
            selectedPreviewOverlay = null
        }
    }
    val previewAccessibilityModifier = Modifier.previewTransformAccessibilityModifier(
        canTransformPreview = canTransformPreview,
        positionX = currentTimelineClip?.positionX ?: 0f,
        positionY = currentTimelineClip?.positionY ?: 0f,
        scaleX = currentTimelineClip?.scaleX ?: 1f,
        scaleY = currentTimelineClip?.scaleY ?: 1f,
        rotation = currentTimelineClip?.rotation ?: 0f,
        onPreviewTransformStarted = onPreviewTransformStarted,
        onPreviewTransformEnded = onPreviewTransformEnded,
        onPreviewTransformChanged = onPreviewTransformChanged,
    )

    val frameDurationMs = remember(frameRate) {
        (1_000L / frameRate.coerceAtLeast(1)).coerceAtLeast(1L)
    }
    val desiredPreviewHdrHeadroom = Android15MediaPolicy.desiredHdrHeadroom(
        sdkInt = Build.VERSION.SDK_INT,
        hasHdrContent = currentTimelineClip?.sourceColorMetadata?.hasHdr == true,
    )

    val stageTagText = stringResource(
        R.string.editor_meta_pair,
        aspectRatio.label,
        resolution.label.uppercase(Locale.ROOT),
    )
    val currentTimeText = formatPreviewTimecode(playheadMs)
    val totalTimeText = formatPreviewTimecode(totalDurationMs)
    val transportTimeText = stringResource(
        R.string.timeline_playhead_total,
        currentTimeText,
        totalTimeText,
    )
    val playContentDescription = stringResource(
        if (isPlaybackRequested) R.string.preview_pause else R.string.preview_play
    )
    var showMoreMenu by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(semanticColors.background)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .padding(start = 14.dp, end = 14.dp, top = 12.dp),
            contentAlignment = Alignment.Center
        ) {
            BoxWithConstraints(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                val stageRatio = 16f / 9f
                val stageWidth = if (maxHeight * stageRatio <= maxWidth) {
                    maxHeight * stageRatio
                } else {
                    maxWidth
                }
                val stageHeight = (stageWidth / stageRatio).coerceAtLeast(1.dp)
                val stageShape = RoundedCornerShape(Radius.md)

                Box(
                    modifier = Modifier
                        .size(stageWidth.coerceAtLeast(1.dp), stageHeight)
                        .clip(stageShape)
                        .background(semanticColors.canvas)
                        .border(1.dp, semanticColors.cardStroke, stageShape)
                ) {
                    BoxWithConstraints(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        val previewRatio = aspectRatio.toFloat().coerceAtLeast(0.1f)
                        val frameWidth = if (maxHeight * previewRatio <= maxWidth) {
                            maxHeight * previewRatio
                        } else {
                            maxWidth
                        }
                        val frameHeight = (frameWidth / previewRatio).coerceAtLeast(1.dp)
                        val density = LocalDensity.current
                        val frameWidthPx = sanitizeFrameDimension(with(density) { frameWidth.toPx() })
                        val frameHeightPx = sanitizeFrameDimension(with(density) { frameHeight.toPx() })
                        val clipTarget = currentTimelineClip?.let { clip ->
                            val override = dragOverrides.clip?.takeIf { it.id == clip.id }
                            val effectiveClip = if (override != null) {
                                clip.copy(
                                    positionX = override.positionX,
                                    positionY = override.positionY,
                                    scaleX = override.scaleX,
                                    scaleY = override.scaleY,
                                    rotation = override.rotation,
                                )
                            } else {
                                clip
                            }
                            PreviewManipulationTarget.ClipTarget(
                                id = clip.id,
                                clip = effectiveClip,
                                box = clipPreviewBox(effectiveClip, frameWidthPx, frameHeightPx),
                            )
                        }
                        val imageTargets = activeImageOverlays.map { overlay ->
                            PreviewManipulationTarget.ImageTarget(
                                id = overlay.id,
                                overlay = overlay,
                                box = imagePreviewBox(
                                    overlay = overlay,
                                    measuredHeightPx = imageOverlayHeights[overlay.id],
                                    frameWidthPx = frameWidthPx,
                                    frameHeightPx = frameHeightPx,
                                ),
                            )
                        }
                        val textTargets = activeTextOverlays.map { overlay ->
                            PreviewManipulationTarget.TextTarget(
                                id = overlay.id,
                                overlay = overlay,
                                box = textPreviewBox(
                                    overlay = overlay,
                                    measuredSize = textOverlaySizes[overlay.id],
                                    frameWidthPx = frameWidthPx,
                                    frameHeightPx = frameHeightPx,
                                ),
                            )
                        }
                        val previewInteractionSnapshot = PreviewManipulationSnapshot(
                            frameWidthPx = frameWidthPx,
                            frameHeightPx = frameHeightPx,
                            clipTarget = clipTarget,
                            clipSelected = canTransformPreview,
                            selectedOverlay = effectiveSelectedOverlay,
                            imageTargets = imageTargets,
                            textTargets = textTargets,
                            onSelectClip = onSelectClip,
                            onSelectOverlay = { selectedPreviewOverlay = it },
                            onClipTransformStarted = {
                                dragOverrides.clip = null
                                onPreviewTransformStarted()
                            },
                            onClipTransformChanged = { id, px, py, sx, sy, rot ->
                                dragOverrides.clip = PreviewClipTransformOverride(id, px, py, sx, sy, rot)
                            },
                            onClipTransformEnded = {
                                val pending = dragOverrides.clip
                                if (pending != null) {
                                    onPreviewClipTransform(
                                        pending.id,
                                        pending.positionX,
                                        pending.positionY,
                                        pending.scaleX,
                                        pending.scaleY,
                                        pending.rotation,
                                    )
                                }
                                onPreviewTransformEnded()
                            },
                            onClipAnchorChanged = onPreviewAnchorChanged,
                            onImageTransform = { id, px, py, scale, rot ->
                                dragOverrides.image = PreviewImageTransformOverride(id, px, py, scale, rot)
                            },
                            onBeginImageAdjust = {
                                dragOverrides.image = null
                                onBeginImageOverlayAdjust()
                            },
                            onEndImageAdjust = {
                                val pending = dragOverrides.image
                                if (pending != null) {
                                    onImageOverlayTransform(
                                        pending.id,
                                        pending.positionX,
                                        pending.positionY,
                                        pending.scale,
                                        pending.rotation,
                                    )
                                }
                                onEndImageOverlayAdjust()
                            },
                            onTextTransform = { id, px, py, sx, sy, rot ->
                                dragOverrides.text = PreviewTextTransformOverride(id, px, py, sx, sy, rot)
                            },
                            onBeginTextAdjust = {
                                dragOverrides.text = null
                                onBeginTextOverlayAdjust()
                            },
                            onEndTextAdjust = {
                                val pending = dragOverrides.text
                                if (pending != null) {
                                    onTextOverlayTransform(
                                        pending.id,
                                        pending.positionX,
                                        pending.positionY,
                                        pending.scaleX,
                                        pending.scaleY,
                                        pending.rotation,
                                    )
                                }
                                onEndTextOverlayAdjust()
                            },
                        )

                        Box(
                            modifier = Modifier
                                .size(frameWidth, frameHeight)
                                .clip(RoundedCornerShape(Radius.xs))
                                .background(semanticColors.onAccent)
                                .then(previewAccessibilityModifier),
                            contentAlignment = Alignment.Center
                        ) {
                            var isBuffering by remember { mutableStateOf(false) }
                            var hasPlaybackError by remember { mutableStateOf(false) }
                            // The engine replaces a player whose compositor has ended (issue #54),
                            // so the listener and the PlayerView follow the current instance.
                            val playerGeneration by engine.previewPlayerGeneration.collectAsState()
                            val previewPlayer = remember(engine, playerGeneration) { engine.getPlayer() }
                            DisposableEffect(previewPlayer) {
                                // Capture the player reference once; reuse on dispose to avoid
                                // attaching/removing on different player instances if engine state changes.
                                val capturedPlayer = previewPlayer
                                hasPlaybackError = false
                                val listener = object : Player.Listener {
                                    override fun onPlaybackStateChanged(state: Int) {
                                        isBuffering = state == Player.STATE_BUFFERING
                                        if (state == Player.STATE_READY) hasPlaybackError = false
                                    }

                                    override fun onPlayerError(error: PlaybackException) {
                                        isBuffering = false
                                        hasPlaybackError = !isRecoverablePreviewRuntimeFailure(error)
                                    }
                                }
                                capturedPlayer.addListener(listener)
                                onDispose {
                                    try { capturedPlayer.removeListener(listener) } catch (_: Exception) { /* player released */ }
                                }
                            }

                            // Keep one PlayerView mounted for the lifetime of the preview. Removing
                            // the AndroidView for a timeline gap, still image, or transient error
                            // destroys its SurfaceView while the hardware codec is active. On some
                            // Samsung/Qualcomm devices that detach blocks until Media3 raises
                            // TIMEOUT_OPERATION_DETACH_SURFACE and the preview becomes unrecoverable.
                            AndroidView(
                                factory = { ctx ->
                                    PlayerView(ctx).apply {
                                        useController = false
                                        setShowBuffering(PlayerView.SHOW_BUFFERING_NEVER)
                                        onPlayerViewReady(this)
                                    }
                                },
                                update = { playerView ->
                                    if (playerView.player !== previewPlayer) playerView.player = previewPlayer
                                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.VANILLA_ICE_CREAM) {
                                        (playerView.videoSurfaceView as? SurfaceView)
                                            ?.setDesiredHdrHeadroom(desiredPreviewHdrHeadroom)
                                    }
                                },
                                modifier = Modifier.fillMaxSize()
                            )

                            when {
                                hasPlaybackError -> {
                                    PreviewPlaybackErrorState(onOpenMediaManager = onOpenMediaManager)
                                }

                                showGapState -> {
                                    PreviewGapState(
                                        nextClipStartMs = nextTimelineClip?.timelineStartMs,
                                        jumpToContentMs = jumpToContentMs,
                                        onJumpToContent = onJumpToContent
                                    )
                                }

                                showGapPlaybackFrame -> {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .background(semanticColors.onAccent)
                                    )
                                }

                                else -> Unit
                            }

                            if (!hasPlaybackError) {
                                activeImageOverlays.forEach { overlay ->
                                    PreviewImageOverlay(
                                        overlay = overlay,
                                        frameWidth = frameWidth,
                                        frameHeight = frameHeight,
                                        dragOverrides = dragOverrides,
                                        onHeightMeasured = { heightPx ->
                                            if (heightPx.isFinite() && heightPx > 0f &&
                                                imageOverlayHeights[overlay.id] != heightPx) {
                                                imageOverlayHeights[overlay.id] = heightPx
                                            }
                                        },
                                    )
                                }
                                activeTextOverlays.forEach { overlay ->
                                    PreviewTextOverlay(
                                        overlay = overlay,
                                        playheadMs = playheadMs,
                                        frameWidth = frameWidth,
                                        frameHeight = frameHeight,
                                        dragOverrides = dragOverrides,
                                        onSizeMeasured = { measuredSize ->
                                            if (measuredSize.width.isFinite() && measuredSize.height.isFinite() &&
                                                measuredSize.width > 0f && measuredSize.height > 0f &&
                                                textOverlaySizes[overlay.id] != measuredSize) {
                                                textOverlaySizes[overlay.id] = measuredSize
                                            }
                                        },
                                    )
                                }
                                CaptionPreviewOverlay(
                                    captions = captions,
                                    currentTimeMs = playheadMs,
                                    frameWidth = frameWidth,
                                    frameHeight = frameHeight,
                                )

                                val clip = currentTimelineClip
                                if (clip != null && canTransformPreview && effectiveSelectedOverlay == null) {
                                    val clipOverride = dragOverrides.clip?.takeIf { it.id == clip.id }
                                    val effectivePositionX = clipOverride?.positionX ?: clip.positionX
                                    val effectivePositionY = clipOverride?.positionY ?: clip.positionY
                                    val effectiveScaleX = clipOverride?.scaleX ?: clip.scaleX
                                    val effectiveScaleY = clipOverride?.scaleY ?: clip.scaleY
                                    val effectiveRotation = clipOverride?.rotation ?: clip.rotation
                                    TransformOverlay(
                                        positionX = effectivePositionX,
                                        positionY = effectivePositionY,
                                        scaleX = effectiveScaleX,
                                        scaleY = effectiveScaleY,
                                        rotation = effectiveRotation,
                                        anchorX = clip.anchorX,
                                        anchorY = clip.anchorY,
                                        opacity = clip.opacity,
                                        previewWidth = frameWidthPx,
                                        previewHeight = frameHeightPx,
                                        onPositionChanged = { x, y ->
                                            onPreviewClipTransform(
                                                clip.id,
                                                x,
                                                y,
                                                effectiveScaleX,
                                                effectiveScaleY,
                                                effectiveRotation,
                                            )
                                        },
                                        onScaleChanged = { sx, sy ->
                                            onPreviewClipTransform(
                                                clip.id,
                                                effectivePositionX,
                                                effectivePositionY,
                                                sx,
                                                sy,
                                                effectiveRotation,
                                            )
                                        },
                                        onRotationChanged = { rotation ->
                                            onPreviewClipTransform(
                                                clip.id,
                                                effectivePositionX,
                                                effectivePositionY,
                                                effectiveScaleX,
                                                effectiveScaleY,
                                                rotation,
                                            )
                                        },
                                        onAnchorChanged = onPreviewAnchorChanged,
                                        onTransformStarted = onPreviewTransformStarted,
                                        onTransformEnded = onPreviewTransformEnded,
                                        modifier = Modifier.fillMaxSize(),
                                        interactive = false,
                                    )
                                }

                                if (showCompositionGuides && totalDurationMs > 0 && !showGapState) {
                                    CompositionGuidesOverlay()
                                }

                                if (clip != null || activeImageOverlays.isNotEmpty() || activeTextOverlays.isNotEmpty()) {
                                    PreviewManipulationLayer(
                                        snapshot = previewInteractionSnapshot,
                                        dragOverrides = dragOverrides,
                                        modifier = Modifier.fillMaxSize(),
                                    )
                                }

                                if (isSplitPreviewEnabled && hasActiveEffects && currentTimelineClip != null && !showGapState) {
                                    SplitPreviewOverlay(
                                        engine = engine,
                                        clip = currentTimelineClip,
                                        playheadMs = playheadMs,
                                        frameWidthDp = frameWidth,
                                        frameHeightDp = frameHeight,
                                    )
                                }
                            }

                            if (isBuffering && isPlaybackRequested && totalDurationMs > 0 && !showGapState) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(36.dp),
                                    color = DoraeffectzAccents.Sky,
                                    strokeWidth = 3.dp
                                )
                            }
                        }
                    }

                    if (isStageEmpty) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(semanticColors.surfaceBase),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .verticalScroll(rememberScrollState())
                                    .heightIn(min = stageHeight)
                                    .padding(horizontal = 16.dp, vertical = 8.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterVertically)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.VideoLibrary,
                                    contentDescription = stringResource(R.string.cd_preview_empty),
                                    tint = semanticColors.overlayStrong,
                                    modifier = Modifier.size(26.dp)
                                )
                                Text(
                                    text = stringResource(R.string.editor_empty_title),
                                    color = semanticColors.text,
                                    fontSize = 13.5.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    textAlign = androidx.compose.ui.text.style.TextAlign.Center
                                )
                                Text(
                                    text = stringResource(R.string.editor_empty_body),
                                    color = semanticColors.subtext,
                                    fontSize = 11.5.sp,
                                    lineHeight = 16.sp,
                                    textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                                    modifier = Modifier.widthIn(max = 280.dp)
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                val emptyActionLabel = stringResource(R.string.editor_add_media)
                                val emptyActionShape = RoundedCornerShape(Radius.md)
                                Box(
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .clip(emptyActionShape)
                                        .clickable(role = Role.Button, onClick = onAddMedia)
                                        .testTag(DoraeffectzTestTags.EDITOR_EMPTY_ADD_MEDIA)
                                        .semantics { contentDescription = emptyActionLabel },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .heightIn(min = 34.dp)
                                            .clip(emptyActionShape)
                                            .background(semanticColors.panelRaised)
                                            .border(1.dp, semanticColors.cardStrokeStrong, emptyActionShape)
                                            .padding(horizontal = 12.dp, vertical = 8.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = emptyActionLabel,
                                            color = semanticColors.text,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            maxLines = 1
                                        )
                                    }
                                }
                            }
                        }
                    }

                    if (!isStageEmpty) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopStart)
                                .padding(8.dp)
                                .clip(RoundedCornerShape(Radius.xs))
                                .background(semanticColors.background.copy(alpha = 0.72f))
                                .border(
                                    1.dp,
                                    semanticColors.text.copy(alpha = 0.12f),
                                    RoundedCornerShape(Radius.xs)
                                )
                                .padding(horizontal = 6.dp, vertical = 3.dp)
                        ) {
                            Text(
                                text = stageTagText,
                                color = semanticColors.text,
                                fontFamily = FontFamily.Monospace,
                                fontSize = 8.5.sp,
                                letterSpacing = 0.5.sp,
                                maxLines = 1
                            )
                        }
                    }

                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(8.dp)
                            .clip(RoundedCornerShape(Radius.xs))
                            .background(semanticColors.background.copy(alpha = 0.72f))
                            .padding(horizontal = 6.dp, vertical = 3.dp)
                    ) {
                        Text(
                            text = currentTimeText,
                            color = semanticColors.text,
                            fontFamily = FontFamily.Monospace,
                            fontSize = 9.sp,
                            letterSpacing = 0.3.sp,
                            maxLines = 1
                        )
                    }
                }
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            val playShape = RoundedCornerShape(Radius.md)
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(playShape)
                    .clickable(role = Role.Button, onClick = onTogglePlayback)
                    .semantics { contentDescription = playContentDescription },
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(playShape)
                        .background(semanticColors.panel)
                        .border(1.dp, semanticColors.cardStrokeStrong, playShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (isPlaybackRequested) Icons.Default.Pause else Icons.Default.PlayArrow,
                        contentDescription = null,
                        tint = semanticColors.text,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = buildAnnotatedString {
                    append(transportTimeText)
                    if (currentTimeText.length < transportTimeText.length) {
                        addStyle(
                            style = SpanStyle(color = semanticColors.overlayStrong),
                            start = currentTimeText.length,
                            end = transportTimeText.length
                        )
                    }
                },
                modifier = Modifier.weight(1f),
                color = semanticColors.text,
                fontFamily = FontFamily.Monospace,
                fontSize = 10.5.sp,
                letterSpacing = 0.2.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            PreviewMiniAction(
                icon = Icons.Default.MusicNote,
                contentDescription = stringResource(R.string.radial_action_add_audio),
                onClick = onAddAudio
            )
            Box {
                PreviewMiniAction(
                    icon = Icons.Default.MoreHoriz,
                    contentDescription = stringResource(R.string.editor_more),
                    onClick = { showMoreMenu = true }
                )
                DropdownMenu(
                    expanded = showMoreMenu,
                    onDismissRequest = { showMoreMenu = false },
                    containerColor = semanticColors.panelHighest
                ) {
                    DropdownMenuItem(
                        text = {
                            Text(
                                stringResource(
                                    if (isLooping) R.string.preview_disable_loop else R.string.preview_enable_loop
                                )
                            )
                        },
                        leadingIcon = {
                            Icon(
                                Icons.Default.Repeat,
                                contentDescription = null,
                                tint = if (isLooping) semanticColors.accent else semanticColors.subtext
                            )
                        },
                        onClick = {
                            showMoreMenu = false
                            onToggleLoop()
                        }
                    )
                    DropdownMenuItem(
                        text = { Text(stringResource(R.string.preview_previous_frame)) },
                        leadingIcon = { Icon(Icons.Default.SkipPrevious, contentDescription = null) },
                        onClick = {
                            showMoreMenu = false
                            onSeek((playheadMs - frameDurationMs).coerceAtLeast(0L))
                        }
                    )
                    DropdownMenuItem(
                        text = { Text(stringResource(R.string.preview_next_frame)) },
                        leadingIcon = { Icon(Icons.Default.SkipNext, contentDescription = null) },
                        onClick = {
                            showMoreMenu = false
                            onSeek((playheadMs + frameDurationMs).coerceAtMost(totalDurationMs))
                        }
                    )
                    DropdownMenuItem(
                        text = {
                            Text(
                                stringResource(
                                    if (isFullscreenPreview) {
                                        R.string.preview_exit_fullscreen
                                    } else {
                                        R.string.preview_enter_fullscreen
                                    }
                                )
                            )
                        },
                        leadingIcon = {
                            Icon(
                                if (isFullscreenPreview) Icons.Default.FullscreenExit else Icons.Default.Fullscreen,
                                contentDescription = null
                            )
                        },
                        onClick = {
                            showMoreMenu = false
                            onToggleFullscreenPreview()
                        }
                    )
                    if (showScopesButton) {
                        DropdownMenuItem(
                            text = { Text(stringResource(R.string.preview_scopes)) },
                            leadingIcon = { Icon(Icons.Default.Insights, contentDescription = null) },
                            onClick = {
                                showMoreMenu = false
                                onToggleScopes()
                            }
                        )
                    }
                    DropdownMenuItem(
                        text = { Text(stringResource(R.string.preview_composition_guides)) },
                        leadingIcon = {
                            Icon(
                                Icons.Default.GridOn,
                                contentDescription = null,
                                tint = if (showCompositionGuides) DoraeffectzAccents.Sky else semanticColors.subtext
                            )
                        },
                        onClick = {
                            showMoreMenu = false
                            onToggleCompositionGuides()
                        }
                    )
                    if (hasActiveEffects) {
                        DropdownMenuItem(
                            text = { Text(stringResource(R.string.preview_compare)) },
                            leadingIcon = {
                                Icon(
                                    Icons.Default.Compare,
                                    contentDescription = null,
                                    tint = if (isSplitPreviewEnabled) DoraeffectzAccents.Teal else semanticColors.subtext
                                )
                            },
                            onClick = {
                                showMoreMenu = false
                                onToggleSplitPreview()
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PreviewMiniAction(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit
) {
    val colors = LocalDoraeffectzColors.current
    Box(
        modifier = Modifier
            .size(48.dp)
            .clip(RoundedCornerShape(Radius.md))
            .clickable(role = Role.Button, onClick = onClick)
            .semantics { this.contentDescription = contentDescription },
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .size(34.dp)
                .clip(RoundedCornerShape(Radius.md)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = colors.subtext,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

fun formatTimecode(ms: Long): String {
    val totalSeconds = ms / 1000
    val hours = totalSeconds / 3600
    val minutes = (totalSeconds % 3600) / 60
    val seconds = totalSeconds % 60
    return if (hours > 0) "%d:%02d:%02d".format(hours, minutes, seconds)
    else "%02d:%02d".format(minutes, seconds)
}

internal fun formatPreviewTimecode(ms: Long): String {
    val clamped = ms.coerceAtLeast(0L)
    val totalTenths = clamped / 100
    val tenths = totalTenths % 10
    val totalSeconds = totalTenths / 10
    val hours = totalSeconds / 3600
    val minutes = (totalSeconds % 3600) / 60
    val seconds = totalSeconds % 60
    return if (hours > 0) {
        "%d:%02d:%02d.%d".format(hours, minutes, seconds, tenths)
    } else {
        "%02d:%02d.%d".format(minutes, seconds, tenths)
    }
}

internal fun activePreviewTextOverlays(overlays: List<TextOverlay>, playheadMs: Long): List<TextOverlay> {
    return overlays.filter { overlay ->
        playheadMs >= overlay.startTimeMs && playheadMs < overlay.endTimeMs
    }
}

fun formatTimestamp(ms: Long): String {
    val totalSeconds = ms / 1000
    val hours = totalSeconds / 3600
    val minutes = (totalSeconds % 3600) / 60
    val seconds = totalSeconds % 60
    val millis = (ms % 1000) / 10

    return if (hours > 0) {
        "%d:%02d:%02d.%02d".format(hours, minutes, seconds, millis)
    } else {
        "%02d:%02d.%02d".format(minutes, seconds, millis)
    }
}
