package com.doraeffectz.editor.ui.editor

import com.doraeffectz.editor.engine.CaptionTranslationEngine
import com.doraeffectz.editor.model.TranscriptionSegment
import com.doraeffectz.editor.model.WordTimestamp
import com.doraeffectz.editor.model.Caption

internal fun captionsToTranslationSegments(
    captions: List<Caption>
): List<TranscriptionSegment> = captions
    .filter { it.text.isNotBlank() && it.endTimeMs >= it.startTimeMs }
    .sortedBy { it.startTimeMs }
    .map { caption ->
        TranscriptionSegment(
            text = caption.text,
            startTimeMs = caption.startTimeMs,
            endTimeMs = caption.endTimeMs,
            words = caption.words.map { word ->
                WordTimestamp(
                    text = word.text,
                    startMs = word.startTimeMs,
                    endMs = word.endTimeMs,
                    confidence = word.confidence,
                )
            },
        )
    }

internal fun translatedSegmentToTranscriptionSegment(
    segment: CaptionTranslationEngine.TranslatedSegment
): TranscriptionSegment = TranscriptionSegment(
    text = segment.sourceText,
    startTimeMs = segment.startTimeMs,
    endTimeMs = segment.endTimeMs,
    words = segment.words,
)
