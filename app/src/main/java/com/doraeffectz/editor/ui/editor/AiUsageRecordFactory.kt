package com.doraeffectz.editor.ui.editor

import com.doraeffectz.editor.engine.AiUsageLedger
import com.doraeffectz.editor.model.Clip

internal object AiUsageRecordFactory {
    fun forClip(
        clip: Clip,
        effectKind: AiUsageLedger.EffectKind,
        modelName: String,
        recordedAtEpochMs: Long = System.currentTimeMillis()
    ): AiUsageLedger.Entry {
        val startMs = clip.timelineStartMs.coerceAtLeast(0L)
        return AiUsageLedger.Entry(
            clipId = clip.id,
            effectKind = effectKind,
            modelName = modelName.trim().ifBlank { effectKind.name },
            rangeStartMs = startMs,
            rangeEndMs = maxOf(startMs, clip.timelineEndMs),
            recordedAtEpochMs = recordedAtEpochMs.coerceAtLeast(0L)
        )
    }
}
