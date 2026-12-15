package com.example.model

enum class VoiceSourceMode {
    OFFLINE_FEMALE,
    PHONE_DEFAULT
}

enum class VoiceDownloadStatus {
    NOT_DOWNLOADED,
    DOWNLOADING,
    DOWNLOADED,
    ERROR
}

data class VoiceSettingsUiState(
    val sourceMode: VoiceSourceMode = VoiceSourceMode.OFFLINE_FEMALE,
    val isModelDownloaded: Boolean = false,
    val downloadStatus: VoiceDownloadStatus = VoiceDownloadStatus.NOT_DOWNLOADED,
    val downloadProgress: Float = 0f,
    val downloadedBytes: Long = 0L,
    val totalBytes: Long = 53_500_000L,
    val modelBytesOnDisk: Long = 0L,
    val speakingSpeed: Float = 1.0f,
    val isSpeaking: Boolean = false,
    val showStartupPrompt: Boolean = false,
    val pendingSpeakerPromptText: String? = null,
    val statusMessage: String? = null,
    val errorMessage: String? = null
) {
    val isUsingOfflineVoice: Boolean
        get() = sourceMode == VoiceSourceMode.OFFLINE_FEMALE && isModelDownloaded

    val isDownloading: Boolean
        get() = downloadStatus == VoiceDownloadStatus.DOWNLOADING
}
