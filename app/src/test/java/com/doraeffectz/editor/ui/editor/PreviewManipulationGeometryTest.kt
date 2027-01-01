package com.doraeffectz.editor.ui.editor

import android.net.FakeUri
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import com.doraeffectz.editor.model.Clip
import com.doraeffectz.editor.model.TextOverlay
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class PreviewManipulationGeometryTest {

    @Test
    fun `invalid preview floats and frame sizes fall back safely`() {
        assertEquals(0.5f, Float.NaN.finitePreviewFloat(0.5f), 0f)
        assertEquals(-1f, Float.POSITIVE_INFINITY.finitePreviewFloat(-1f), 0f)
        assertEquals(1f, sanitizeFrameDimension(Float.NaN), 0f)
        assertEquals(1f, sanitizeFrameDimension(0f), 0f)
        assertEquals(1920f, sanitizeFrameDimension(1920f), 0f)
    }

    @Test
    fun `text preview box clamps non-finite and out-of-range transforms`() {
        val overlay = TextOverlay(
            text = "Title",
            positionX = Float.NaN,
            positionY = 2f,
            scaleX = 100f,
            scaleY = -5f,
        )

        val box = textPreviewBox(
            overlay = overlay,
            measuredSize = Size(200f, 50f),
            frameWidthPx = 1000f,
            frameHeightPx = 500f,
        )

        assertEquals(500f, box.center.x, 0.001f)
        assertEquals(500f, box.center.y, 0.001f)
        assertEquals(2000f, box.width, 0.001f)
        assertEquals(5f, box.height, 0.001f)
    }

    @Test
    fun `selected text handles win over overlapping image and empty background returns none`() {
        val text = TextOverlay(id = "text", text = "Selected")
        val textBox = ManipulableBox(
            center = Offset(100f, 100f),
            width = 100f,
            height = 50f,
            rotation = 0f,
        )
        val imageBox = ManipulableBox(
            center = Offset(400f, 300f),
            width = 80f,
            height = 80f,
            rotation = 0f,
        )
        val snapshot = snapshot(
            selectedOverlay = PreviewOverlaySelection.Text(text.id),
            textTargets = listOf(
                PreviewManipulationTarget.TextTarget(id = text.id, overlay = text, box = textBox)
            ),
            imageTargets = listOf(
                PreviewManipulationTarget.ImageTarget(
                    id = "image",
                    overlay = imageOverlayFixture(),
                    box = imageBox,
                )
            ),
        )

        val handle = resolvePreviewTouch(
            snapshot = snapshot,
            point = Offset(150f, 75f), // top-right corner
            handleHitRadius = 20f,
            rotateDistance = 32f,
            overlayPadding = 6f,
        )
        assertEquals(text.id, handle.target?.id)
        assertEquals(ManipulationHandle.SCALE_TR, handle.handle)

        val image = resolvePreviewTouch(
            snapshot = snapshot,
            point = Offset(400f, 300f),
            handleHitRadius = 20f,
            rotateDistance = 32f,
            overlayPadding = 6f,
        )
        assertEquals("image", image.target?.id)
        assertEquals(ManipulationHandle.MOVE, image.handle)

        val background = resolvePreviewTouch(
            snapshot = snapshot,
            point = Offset(900f, 450f),
            handleHitRadius = 20f,
            rotateDistance = 32f,
            overlayPadding = 6f,
        )
        assertNull(background.target)
        assertEquals(ManipulationHandle.NONE, background.handle)
    }

    @Test
    fun `clip anchor hit testing follows the normalized anchor position`() {
        val clip = Clip(
            id = "clip",
            sourceUri = FakeUri,
            sourceDurationMs = 1_000L,
            timelineStartMs = 0L,
            anchorX = 0.25f,
            anchorY = 0.25f,
        )
        val box = clipPreviewBox(clip, frameWidthPx = 1000f, frameHeightPx = 500f)
        val target = PreviewManipulationTarget.ClipTarget(id = clip.id, clip = clip, box = box)
        val snapshot = snapshot(clipTarget = target, clipSelected = true)

        val anchor = resolvePreviewTouch(
            snapshot = snapshot,
            point = Offset(350f, 175f),
            handleHitRadius = 20f,
            rotateDistance = 32f,
            overlayPadding = 6f,
        )
        assertEquals(ManipulationHandle.ANCHOR, anchor.handle)

        val center = resolvePreviewTouch(
            snapshot = snapshot,
            point = Offset(500f, 250f),
            handleHitRadius = 20f,
            rotateDistance = 32f,
            overlayPadding = 6f,
        )
        assertEquals(ManipulationHandle.MOVE, center.handle)
    }

    @Test
    fun `rotation deltas wrap across the half turn boundary`() {
        assertEquals(-10f, normalizeDeltaAngle(350f), 0.001f)
        assertEquals(10f, normalizeDeltaAngle(-350f), 0.001f)
        assertEquals(90f, normalizeDeltaAngle(90f), 0.001f)
    }

    @Test
    fun `rotated local coordinates round trip through frame space`() {
        val box = ManipulableBox(
            center = Offset(100f, 100f),
            width = 80f,
            height = 40f,
            rotation = 30f,
        )
        val local = Offset(10f, -5f)
        val roundTripped = box.toLocal(box.toFrame(local.x, local.y))
        assertEquals(local.x, roundTripped.x, 0.001f)
        assertEquals(local.y, roundTripped.y, 0.001f)
        assertTrue(box.containsPoint(box.toFrame(local.x, local.y)))
    }

    private fun imageOverlayFixture() = com.doraeffectz.editor.model.ImageOverlay(
        id = "image",
        sourceUri = FakeUri,
        startTimeMs = 0L,
        endTimeMs = 1_000L,
        scale = 0.3f,
    )

    private fun snapshot(
        clipTarget: PreviewManipulationTarget.ClipTarget? = null,
        clipSelected: Boolean = false,
        selectedOverlay: PreviewOverlaySelection? = null,
        imageTargets: List<PreviewManipulationTarget.ImageTarget> = emptyList(),
        textTargets: List<PreviewManipulationTarget.TextTarget> = emptyList(),
    ) = PreviewManipulationSnapshot(
        frameWidthPx = 1000f,
        frameHeightPx = 500f,
        clipTarget = clipTarget,
        clipSelected = clipSelected,
        selectedOverlay = selectedOverlay,
        imageTargets = imageTargets,
        textTargets = textTargets,
        onSelectClip = {},
        onSelectOverlay = {},
        onClipTransformStarted = {},
        onClipTransformChanged = { _, _, _, _, _, _ -> },
        onClipTransformEnded = {},
        onClipAnchorChanged = { _, _ -> },
        onImageTransform = { _, _, _, _, _ -> },
        onBeginImageAdjust = {},
        onEndImageAdjust = {},
        onTextTransform = { _, _, _, _, _, _ -> },
        onBeginTextAdjust = {},
        onEndTextAdjust = {},
    )
}
