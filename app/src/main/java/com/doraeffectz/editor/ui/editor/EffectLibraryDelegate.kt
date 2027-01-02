package com.doraeffectz.editor.ui.editor

import android.graphics.Bitmap
import com.doraeffectz.editor.engine.EffectPreviewRenderer
import com.doraeffectz.editor.engine.SettingsRepository
import com.doraeffectz.editor.model.Clip
import com.doraeffectz.editor.model.EffectType
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * Owns FX browser clip thumbnails and persisted favorite/recent effects.
 * Lives outside EditorViewModel so the editor coordinator stays within its
 * reviewed ownership budget.
 */
class EffectLibraryDelegate(
    private val scope: CoroutineScope,
    private val settingsRepo: SettingsRepository,
    private val getSelectedClip: () -> Clip?,
    private val extractThumbnail: (Clip) -> Bitmap?
) {
    private val _previews = MutableStateFlow<Map<EffectType, Bitmap>>(emptyMap())
    val previews: StateFlow<Map<EffectType, Bitmap>> = _previews.asStateFlow()
    private var previewJob: Job? = null
    private var previewClipId: String? = null
    private val _favorites = MutableStateFlow<Set<EffectType>>(emptySet())
    val favorites: StateFlow<Set<EffectType>> = _favorites.asStateFlow()
    private val _recents = MutableStateFlow<List<EffectType>>(emptyList())
    val recents: StateFlow<List<EffectType>> = _recents.asStateFlow()

    fun loadSaved() {
        scope.launch {
            _favorites.value = settingsRepo.getFavoriteEffects()
                .mapNotNull { stored -> runCatching { EffectType.valueOf(stored) }.getOrNull() }
                .toSet()
            _recents.value = settingsRepo.getRecentEffects()
                .mapNotNull { stored -> runCatching { EffectType.valueOf(stored) }.getOrNull() }
                .take(20)
        }
    }

    fun generatePreviews() {
        val clip = getSelectedClip() ?: return
        if (previewClipId == clip.id && _previews.value.isNotEmpty()) return
        previewJob?.cancel()
        previewClipId = clip.id
        _previews.value = emptyMap()
        previewJob = scope.launch(Dispatchers.Default) {
            // VideoEngine caches this Bitmap; never recycle it here.
            val sourceFrame = extractThumbnail(clip) ?: return@launch
            val previews = mutableMapOf<EffectType, Bitmap>()
            for (effectType in EffectPreviewRenderer.PREVIEWABLE_EFFECTS) {
                ensureActive()
                val preview = EffectPreviewRenderer.renderPreview(sourceFrame, effectType)
                if (preview != null) previews[effectType] = preview
            }
            if (getSelectedClip()?.id == clip.id) {
                _previews.value = previews
            }
        }
    }

    fun toggleFavorite(effectType: EffectType) {
        _favorites.update { current ->
            if (effectType in current) current - effectType else current + effectType
        }
        scope.launch { settingsRepo.toggleFavoriteEffect(effectType.name) }
    }

    fun trackUsage(effectType: EffectType) {
        _recents.update { current ->
            (listOf(effectType) + current.filterNot { it == effectType }).take(20)
        }
        scope.launch { settingsRepo.addRecentEffect(effectType.name) }
    }
}

val EditorViewModel.effectPreviews: StateFlow<Map<EffectType, Bitmap>>
    get() = effectLibraryDelegate.previews
val EditorViewModel.favoriteEffects: StateFlow<Set<EffectType>>
    get() = effectLibraryDelegate.favorites
val EditorViewModel.recentEffects: StateFlow<List<EffectType>>
    get() = effectLibraryDelegate.recents

fun EditorViewModel.generateEffectPreviews() =
    effectLibraryDelegate.generatePreviews()
fun EditorViewModel.toggleEffectFavorite(effectType: EffectType) =
    effectLibraryDelegate.toggleFavorite(effectType)
fun EditorViewModel.trackEffectUsage(effectType: EffectType) =
    effectLibraryDelegate.trackUsage(effectType)
