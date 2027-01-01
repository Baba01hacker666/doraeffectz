package com.doraeffectz.editor.ui.editor

import com.doraeffectz.editor.ui.theme.DoraeffectzAccents
import com.doraeffectz.editor.ui.theme.LocalDoraeffectzColors
import android.os.Build
import android.view.SurfaceView
import androidx.compose.foundation.background
import androidx.compose.ui.geometry.Size
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import com.doraeffectz.editor.ui.icons.Icons
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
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
import com.doraeffectz.editor.model.TextOverlay
import com.doraeffectz.editor.ui.theme.DoraeffectzChromeIconButton
import com.doraeffectz.editor.ui.theme.Radius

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
    frameRate: Int = 30,
    onTogglePlayback: () -> Unit,
    onToggleLoop: () -> Unit = {},
    onSeek: (Long) -> Unit,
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

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(semanticColors.background),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            colors = CardDefaults.cardColors(containerColor = semanticColors.onAccent),
            border = androidx.compose.foundation.BorderStroke(1.dp, semanticColors.cardStroke.copy(alpha = 0.72f)),
            shape = RoundedCornerShape(0.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(semanticColors.onAccent)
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
                        PreviewManipulationTarget.ClipTarget(
                            id = clip.id,
                            clip = clip,
                            box = clipPreviewBox(clip, frameWidthPx, frameHeightPx),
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
                        onClipTransformStarted = onPreviewTransformStarted,
                        onClipTransformChanged = onPreviewClipTransform,
                        onClipTransformEnded = onPreviewTransformEnded,
                        onClipAnchorChanged = onPreviewAnchorChanged,
                        onImageTransform = onImageOverlayTransform,
                        onBeginImageAdjust = onBeginImageOverlayAdjust,
                        onEndImageAdjust = onEndImageOverlayAdjust,
                        onTextTransform = onTextOverlayTransform,
                        onBeginTextAdjust = onBeginTextOverlayAdjust,
                        onEndTextAdjust = onEndTextOverlayAdjust,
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
                                    frameWidth = frameWidth,
                                    frameHeight = frameHeight,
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
                                TransformOverlay(
                                    positionX = clip.positionX,
                                    positionY = clip.positionY,
                                    scaleX = clip.scaleX,
                                    scaleY = clip.scaleY,
                                    rotation = clip.rotation,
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
                                            clip.scaleX,
                                            clip.scaleY,
                                            clip.rotation,
                                        )
                                    },
                                    onScaleChanged = { sx, sy ->
                                        onPreviewClipTransform(
                                            clip.id,
                                            clip.positionX,
                                            clip.positionY,
                                            sx,
                                            sy,
                                            clip.rotation,
                                        )
                                    },
                                    onRotationChanged = { rotation ->
                                        onPreviewClipTransform(
                                            clip.id,
                                            clip.positionX,
                                            clip.positionY,
                                            clip.scaleX,
                                            clip.scaleY,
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

                        if (totalDurationMs > 0 && !showGapState) {
                            Column(
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .padding(10.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                DoraeffectzChromeIconButton(
                                    icon = if (isFullscreenPreview) {
                                        Icons.Default.FullscreenExit
                                    } else {
                                        Icons.Default.Fullscreen
                                    },
                                    contentDescription = stringResource(
                                        if (isFullscreenPreview) {
                                            R.string.preview_exit_fullscreen
                                        } else {
                                            R.string.preview_enter_fullscreen
                                        }
                                    ),
                                    onClick = onToggleFullscreenPreview,
                                    tint = semanticColors.subtext.copy(alpha = 0.9f),
                                    containerColor = semanticColors.background.copy(alpha = 0.72f),
                                    borderColor = semanticColors.cardStroke,
                                    shape = RoundedCornerShape(Radius.md),
                                )
                                if (showScopesButton) {
                                    DoraeffectzChromeIconButton(
                                        icon = Icons.Default.Insights,
                                        contentDescription = stringResource(R.string.preview_scopes),
                                        onClick = onToggleScopes,
                                        tint = semanticColors.subtext.copy(alpha = 0.9f),
                                        containerColor = semanticColors.background.copy(alpha = 0.72f),
                                        borderColor = semanticColors.cardStroke,
                                        shape = RoundedCornerShape(Radius.md)
                                    )
                                }
                                DoraeffectzChromeIconButton(
                                    icon = Icons.Default.GridOn,
                                    contentDescription = stringResource(R.string.preview_composition_guides),
                                    onClick = onToggleCompositionGuides,
                                    tint = if (showCompositionGuides) DoraeffectzAccents.Sky else semanticColors.subtext.copy(alpha = 0.9f),
                                    containerColor = if (showCompositionGuides) DoraeffectzAccents.Sky.copy(alpha = 0.22f) else semanticColors.background.copy(alpha = 0.72f),
                                    borderColor = if (showCompositionGuides) DoraeffectzAccents.Sky.copy(alpha = 0.6f) else semanticColors.cardStroke,
                                    shape = RoundedCornerShape(Radius.md),
                                )
                                if (hasActiveEffects) {
                                    DoraeffectzChromeIconButton(
                                        icon = Icons.Default.Compare,
                                        contentDescription = stringResource(R.string.preview_compare),
                                        onClick = onToggleSplitPreview,
                                        tint = if (isSplitPreviewEnabled) DoraeffectzAccents.Teal else semanticColors.subtext.copy(alpha = 0.9f),
                                        containerColor = if (isSplitPreviewEnabled) DoraeffectzAccents.Teal.copy(alpha = 0.3f) else semanticColors.background.copy(alpha = 0.72f),
                                        borderColor = if (isSplitPreviewEnabled) DoraeffectzAccents.Teal.copy(alpha = 0.6f) else semanticColors.cardStroke,
                                        shape = RoundedCornerShape(Radius.md),
                                    )
                                }
                            }
                        }

                        if (isBuffering && isPlaybackRequested && totalDurationMs > 0 && !showGapState) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(36.dp),
                                color = DoraeffectzAccents.Sky,
                                strokeWidth = 3.dp
                            )
                        }

                        if (totalDurationMs > 0L && !showGapState) {
                            Surface(
                                modifier = Modifier
                                    .align(Alignment.BottomStart)
                                    .padding(8.dp),
                                color = semanticColors.background.copy(alpha = 0.82f),
                                shape = RoundedCornerShape(Radius.sm),
                                border = androidx.compose.foundation.BorderStroke(
                                    1.dp,
                                    semanticColors.cardStroke.copy(alpha = 0.82f),
                                ),
                            ) {
                                Text(
                                    text = "${formatTimecode(playheadMs)} / ${formatTimecode(totalDurationMs)}",
                                    color = semanticColors.text,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Medium,
                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 6.dp),
                                )
                            }
                        }

                        if (!isPlaying && totalDurationMs == 0L) {
                            Card(
                                colors = CardDefaults.cardColors(containerColor = semanticColors.panel.copy(alpha = 0.86f)),
                                border = androidx.compose.foundation.BorderStroke(1.dp, semanticColors.cardStroke.copy(alpha = 0.9f)),
                                shape = RoundedCornerShape(Radius.xl)
                            ) {
                                Column(
                                    modifier = Modifier.padding(horizontal = 22.dp, vertical = 20.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Center
                                ) {
                                    Surface(
                                        color = DoraeffectzAccents.Sky.copy(alpha = 0.12f),
                                        shape = RoundedCornerShape(Radius.md),
                                        border = androidx.compose.foundation.BorderStroke(1.dp, DoraeffectzAccents.Sky.copy(alpha = 0.22f))
                                    ) {
                                        Icon(
                                            Icons.Default.VideoLibrary,
                                            contentDescription = stringResource(R.string.cd_preview_empty),
                                            tint = DoraeffectzAccents.Sky,
                                            modifier = Modifier
                                                .padding(16.dp)
                                                .size(24.dp)
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(10.dp))
                                    Text(
                                        stringResource(R.string.preview_add_media),
                                        color = semanticColors.text,
                                        style = MaterialTheme.typography.titleSmall
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        HorizontalDivider(color = semanticColors.cardStroke.copy(alpha = 0.72f))

        Surface(
            color = semanticColors.background,
            shape = RoundedCornerShape(0.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                DoraeffectzChromeIconButton(
                    icon = Icons.Default.Repeat,
                    contentDescription = stringResource(
                        if (isLooping) R.string.preview_disable_loop else R.string.preview_enable_loop
                    ),
                    onClick = onToggleLoop,
                    tint = if (isLooping) DoraeffectzAccents.Sky else semanticColors.subtext,
                    containerColor = if (isLooping) DoraeffectzAccents.Sky.copy(alpha = 0.14f) else Color.Transparent,
                    borderColor = Color.Transparent,
                    shape = RoundedCornerShape(Radius.sm),
                    size = 40.dp,
                    iconSize = 19.dp,
                )
                Spacer(modifier = Modifier.weight(1f))
                DoraeffectzChromeIconButton(
                    icon = Icons.Default.SkipPrevious,
                    contentDescription = stringResource(R.string.preview_previous_frame),
                    onClick = { onSeek((playheadMs - frameDurationMs).coerceAtLeast(0L)) },
                    tint = semanticColors.text,
                    containerColor = Color.Transparent,
                    borderColor = Color.Transparent,
                    shape = RoundedCornerShape(Radius.sm),
                    size = 40.dp,
                    iconSize = 20.dp,
                )
                DoraeffectzChromeIconButton(
                    icon = if (isPlaybackRequested) Icons.Default.Pause else Icons.Default.PlayArrow,
                    contentDescription = if (isPlaybackRequested) {
                        stringResource(R.string.preview_pause)
                    } else {
                        stringResource(R.string.preview_play)
                    },
                    onClick = onTogglePlayback,
                    tint = semanticColors.background,
                    containerColor = DoraeffectzAccents.Sky,
                    borderColor = DoraeffectzAccents.Sky.copy(alpha = 0.72f),
                    shape = RoundedCornerShape(Radius.sm),
                    size = 44.dp,
                    iconSize = 22.dp,
                )
                DoraeffectzChromeIconButton(
                    icon = Icons.Default.SkipNext,
                    contentDescription = stringResource(R.string.preview_next_frame),
                    onClick = { onSeek((playheadMs + frameDurationMs).coerceAtMost(totalDurationMs)) },
                    tint = semanticColors.text,
                    containerColor = Color.Transparent,
                    borderColor = Color.Transparent,
                    shape = RoundedCornerShape(Radius.sm),
                    size = 40.dp,
                    iconSize = 20.dp,
                )
                Spacer(modifier = Modifier.weight(1f))
                Text(
                    text = "${formatTimecode(playheadMs)} / ${formatTimecode(totalDurationMs)}",
                    color = semanticColors.subtext,
                    style = MaterialTheme.typography.labelSmall,
                    maxLines = 1,
                )
            }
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
