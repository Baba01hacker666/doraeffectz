package com.doraeffectz.editor.ui.editor

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.doraeffectz.editor.ui.theme.Motion

/**
 * Bottom-mounted editor surface motion.
 *
 * One full-height GPU transform, one curve each way. No partial `it / 3` offset stacked
 * under a simultaneous fade -- that combination read as a stutter rather than a slide.
 */
@Composable
fun BottomSheetSlot(
    visible: Boolean,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    AnimatedVisibility(
        visible = visible,
        enter = slideInVertically(
            animationSpec = tween(Motion.DurationMedium, easing = Motion.DecelerateEasing),
            initialOffsetY = { it }
        ),
        exit = slideOutVertically(
            animationSpec = tween(Motion.DurationStandard, easing = Motion.AccelerateEasing),
            targetOffsetY = { it }
        ),
        modifier = modifier
    ) {
        content()
    }
}

/**
 * Side-mounted (desktop/tablet) panel motion. Full-width single slide, matching the
 * bottom sheet timing so panels feel like they belong to the same physical surface.
 */
@Composable
fun SidePanelSlot(
    visible: Boolean,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    AnimatedVisibility(
        visible = visible,
        enter = slideInHorizontally(
            animationSpec = tween(Motion.DurationMedium, easing = Motion.DecelerateEasing),
            initialOffsetX = { it }
        ),
        exit = slideOutHorizontally(
            animationSpec = tween(Motion.DurationStandard, easing = Motion.AccelerateEasing),
            targetOffsetX = { it }
        ),
        modifier = modifier
    ) {
        content()
    }
}
