package com.example.model

enum class VoiceGender(val label: String) {
    FEMALE("Female"),
    MALE("Male")
}

enum class VoiceQualityMode(val label: String, val steps: Int, val subtitle: String) {
    FAST("Balanced", 5, "Quick response"),
    STUDIO("Studio", 8, "Richer clarity")
}

/**
 * Defines how a voice style file in `filesDir/korean_voices/styles/<id>.json` is acquired.
 * Base presets download directly from Supertone Supertonic-3 `voice_styles/{code}.json`.
 * Blended presets download two real speaker style embeddings and linearly interpolate their
 * `style_ttl` and `style_dp` tensors into a genuine standalone offline style file.
 */
sealed class VoiceStyleSource {
    data class Direct(val styleCode: String) : VoiceStyleSource()
    data class Blend(
        val primaryStyleCode: String,
        val secondaryStyleCode: String,
        val primaryWeight: Float
    ) : VoiceStyleSource()
}

data class KoreanVoiceProfile(
    val id: String,
    val badgeCode: String,
    val displayName: String,
    val koreanName: String,
    val gender: VoiceGender,
    val toneTag: String,
    val speakingStyle: String,
    val description: String,
    val samplePhraseKorean: String,
    val samplePhraseEnglish: String,
    val recommendedSpeed: Float,
    val styleSource: VoiceStyleSource,
    val styleSizeKb: Int = 34
)

enum class VoiceDownloadStatus {
    NOT_DOWNLOADED,
    DOWNLOADING,
    DOWNLOADED,
    ERROR
}

data class VoiceDownloadState(
    val voiceId: String,
    val status: VoiceDownloadStatus = VoiceDownloadStatus.NOT_DOWNLOADED,
    val progress: Float = 0f,
    val downloadedBytes: Long = 0L,
    val totalBytes: Long = 0L,
    val currentStage: String = "",
    val errorMessage: String? = null
)

data class EngineStorageInfo(
    val isEngineDownloaded: Boolean = false,
    val engineBytes: Long = 0L,
    val voicesBytes: Long = 0L,
    val downloadedVoiceCount: Int = 0
) {
    val totalBytes: Long get() = engineBytes + voicesBytes
}

data class VoiceLibraryUiState(
    val voices: List<KoreanVoiceProfile> = emptyList(),
    val downloadedVoiceIds: Set<String> = emptySet(),
    val activeVoiceId: String? = null,
    val downloadStates: Map<String, VoiceDownloadState> = emptyMap(),
    val activeDownloadVoiceId: String? = null,
    val activePreviewVoiceId: String? = null,
    val isPreparingPreview: Boolean = false,
    val isSpeaking: Boolean = false,
    val speakingSpeed: Float = 0.95f,
    val qualityMode: VoiceQualityMode = VoiceQualityMode.FAST,
    val storageInfo: EngineStorageInfo = EngineStorageInfo(),
    val statusMessage: String? = null,
    val errorMessage: String? = null
) {
    val activeVoice: KoreanVoiceProfile?
        get() = voices.firstOrNull { it.id == activeVoiceId && downloadedVoiceIds.contains(it.id) }
            ?: voices.firstOrNull { downloadedVoiceIds.contains(it.id) }
}
