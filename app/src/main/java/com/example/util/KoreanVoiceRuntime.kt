package com.example.util

import android.content.Context
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import com.example.data.VoiceLibraryRepository
import com.example.model.VoiceDownloadStatus
import com.example.model.VoiceSettingsUiState
import com.example.model.VoiceSourceMode
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.io.File
import java.util.Locale

/**
 * Shared Korean voice runtime across the entire app:
 * - Uses the downloaded ~53 MB offline Korean female voice model (MeloTTS-Korean INT8) by default once downloaded.
 * - Falls back automatically to the mobile phone's built-in TTS whenever the offline voice fails or isn't downloaded.
 * - Prompts the user to download the offline voice on first speaker tap or via Voice Settings / Home prompt.
 */
object KoreanVoiceRuntime {

    private const val SAMPLE_TEST_PHRASE = "안녕하세요! 오늘도 한국어를 같이 공부해 볼까요?"
    private const val UTTERANCE_ID = "yaru_phone_tts"

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val meloEngine = MeloOnnxEngine()

    @Volatile
    private var repository: VoiceLibraryRepository? = null

    @Volatile
    private var phoneTts: TextToSpeech? = null

    @Volatile
    private var phoneTtsReady = false

    @Volatile
    private var phoneKoreanAvailable = false

    @Volatile
    private var pendingPhoneTtsText: String? = null

    private var speakJob: Job? = null

    private val _uiState = MutableStateFlow(VoiceSettingsUiState())
    val uiState: StateFlow<VoiceSettingsUiState> = _uiState.asStateFlow()

    fun init(context: Context) {
        val appContext = context.applicationContext
        if (repository == null) {
            synchronized(this) {
                if (repository == null) {
                    repository = VoiceLibraryRepository(appContext).also {
                        it.cleanupLegacyMultiVoiceAssets()
                    }
                }
            }
        }
        refreshState()
        ensurePhoneTtsInitialized(appContext)
    }

    private fun ensurePhoneTtsInitialized(appContext: Context) {
        if (phoneTts != null) return
        try {
            phoneTts = TextToSpeech(appContext) { status ->
                if (status == TextToSpeech.SUCCESS) {
                    val tts = phoneTts ?: return@TextToSpeech
                    val res = tts.setLanguage(Locale.KOREAN)
                    phoneKoreanAvailable = res != TextToSpeech.LANG_MISSING_DATA &&
                        res != TextToSpeech.LANG_NOT_SUPPORTED
                    tts.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                        override fun onStart(utteranceId: String?) {
                            _uiState.update { it.copy(isSpeaking = true) }
                        }

                        override fun onDone(utteranceId: String?) {
                            _uiState.update { it.copy(isSpeaking = false) }
                        }

                        @Deprecated("Deprecated in Java")
                        override fun onError(utteranceId: String?) {
                            _uiState.update { it.copy(isSpeaking = false) }
                        }

                        override fun onError(utteranceId: String?, errorCode: Int) {
                            _uiState.update { it.copy(isSpeaking = false) }
                        }
                    })
                    phoneTtsReady = true
                    val queued = pendingPhoneTtsText
                    pendingPhoneTtsText = null
                    if (!queued.isNullOrBlank()) {
                        val speed = repository?.getSpeakingSpeed() ?: 1.0f
                        speakWithPhoneVoice(queued, speed)
                    }
                }
            }
        } catch (_: Throwable) {
            phoneTtsReady = false
        }
    }

    fun refreshState() {
        val repo = repository ?: return
        val isDownloaded = repo.isModelDownloaded()
        val sourceMode = repo.getSourceMode()
        val speed = repo.getSpeakingSpeed()
        val bytesOnDisk = repo.computeModelBytesOnDisk()
        val currentStatus = _uiState.value.downloadStatus

        val resolvedStatus = when {
            currentStatus == VoiceDownloadStatus.DOWNLOADING -> VoiceDownloadStatus.DOWNLOADING
            isDownloaded -> VoiceDownloadStatus.DOWNLOADED
            currentStatus == VoiceDownloadStatus.ERROR -> VoiceDownloadStatus.ERROR
            else -> VoiceDownloadStatus.NOT_DOWNLOADED
        }

        val shouldShowStartupPrompt = !isDownloaded &&
            resolvedStatus != VoiceDownloadStatus.DOWNLOADING &&
            sourceMode != VoiceSourceMode.PHONE_DEFAULT &&
            !repo.isStartupPromptDismissed()

        _uiState.update {
            it.copy(
                sourceMode = sourceMode,
                isModelDownloaded = isDownloaded,
                downloadStatus = resolvedStatus,
                downloadProgress = if (isDownloaded) 1f else if (resolvedStatus == VoiceDownloadStatus.DOWNLOADING) it.downloadProgress else 0f,
                modelBytesOnDisk = bytesOnDisk,
                speakingSpeed = speed,
                showStartupPrompt = shouldShowStartupPrompt
            )
        }
    }

    fun speak(context: Context, text: String) {
        init(context)
        val repo = repository ?: return
        val cleanText = KoreanTextNormalizer.normalizeKoreanForSpeech(text)
        if (cleanText.isEmpty()) return

        val isDownloaded = repo.isModelDownloaded()
        val mode = repo.getSourceMode()
        val speed = repo.getSpeakingSpeed()

        if (isDownloaded && mode == VoiceSourceMode.OFFLINE_FEMALE) {
            speakOfflineOrFallback(cleanText, repo.modelDir(), speed)
            return
        }

        if (mode == VoiceSourceMode.PHONE_DEFAULT || _uiState.value.isDownloading) {
            speakWithPhoneVoice(cleanText, speed)
            return
        }

        // Model is NOT downloaded and user hasn't responded to prompt yet -> prompt user!
        if (!repo.isSpeakerPromptHandled()) {
            _uiState.update { it.copy(pendingSpeakerPromptText = cleanText) }
            return
        }

        // User already dismissed earlier without downloading -> use phone default voice
        speakWithPhoneVoice(cleanText, speed)
    }

    fun testVoice(context: Context) {
        init(context)
        val repo = repository ?: return
        if (_uiState.value.isSpeaking) {
            stopAudio()
            return
        }
        val speed = repo.getSpeakingSpeed()
        if (repo.isModelDownloaded() && repo.getSourceMode() == VoiceSourceMode.OFFLINE_FEMALE) {
            speakOfflineOrFallback(SAMPLE_TEST_PHRASE, repo.modelDir(), speed)
        } else {
            speakWithPhoneVoice(SAMPLE_TEST_PHRASE, speed)
        }
    }

    private fun speakOfflineOrFallback(cleanText: String, modelDir: File, speed: Float) {
        speakJob?.cancel()
        meloEngine.stopPlayback()
        try {
            phoneTts?.stop()
        } catch (_: Exception) {
        }
        speakJob = scope.launch {
            val played = meloEngine.speak(
                text = cleanText,
                modelDir = modelDir,
                speed = speed,
                onPlaybackStarted = {
                    _uiState.update { it.copy(isSpeaking = true) }
                },
                onPlaybackFinished = {
                    _uiState.update { it.copy(isSpeaking = false) }
                }
            )
            if (!played) {
                // Automatic mobile phone voice fallback if offline synthesis ever fails
                speakWithPhoneVoice(cleanText, speed)
            }
        }
    }

    private fun speakWithPhoneVoice(cleanText: String, speed: Float) {
        val tts = phoneTts
        if (!phoneTtsReady || tts == null) {
            pendingPhoneTtsText = cleanText
            return
        }
        try {
            meloEngine.stopPlayback()
            tts.setPitch(1.0f)
            tts.setSpeechRate(speed.coerceIn(0.5f, 1.5f))
            val result = tts.speak(cleanText, TextToSpeech.QUEUE_FLUSH, null, UTTERANCE_ID)
            if (result != TextToSpeech.SUCCESS || !phoneKoreanAvailable) {
                if (!phoneKoreanAvailable) {
                    _uiState.update {
                        it.copy(
                            isSpeaking = false,
                            statusMessage = "Phone Korean TTS unavailable — download the offline voice model."
                        )
                    }
                }
            }
        } catch (_: Exception) {
            _uiState.update { it.copy(isSpeaking = false) }
        }
    }

    fun startBackgroundDownload(context: Context) {
        init(context)
        val repo = repository ?: return
        repo.setStartupPromptDismissed(true)
        repo.setSpeakerPromptHandled(true)
        val pendingText = _uiState.value.pendingSpeakerPromptText
        _uiState.update {
            it.copy(
                showStartupPrompt = false,
                pendingSpeakerPromptText = null,
                errorMessage = null,
                statusMessage = "Downloading Korean voice in background…"
            )
        }
        if (!pendingText.isNullOrBlank()) {
            speakWithPhoneVoice(pendingText, repo.getSpeakingSpeed())
        }
        VoiceDownloadService.start(context.applicationContext)
    }

    fun cancelDownload(context: Context) {
        init(context)
        VoiceDownloadService.cancel(context.applicationContext)
    }

    internal fun cancelDownloadInternal() {
        repository?.cancelActiveDownload()
        onBackgroundDownloadCancelled()
    }

    internal fun onBackgroundDownloadStarted() {
        _uiState.update {
            it.copy(
                downloadStatus = VoiceDownloadStatus.DOWNLOADING,
                downloadProgress = 0.01f,
                downloadedBytes = 0L,
                totalBytes = VoiceLibraryRepository.ESTIMATED_MODEL_BYTES,
                showStartupPrompt = false,
                errorMessage = null
            )
        }
    }

    internal fun executeModelDownload(
        onProgress: (progress: Float, downloadedBytes: Long, totalBytes: Long) -> Unit
    ): Result<File> {
        val repo = repository ?: return Result.failure(IllegalStateException("Repository not initialized"))
        return repo.downloadOfflineFemaleModel { progress, read, total ->
            _uiState.update {
                it.copy(
                    downloadStatus = VoiceDownloadStatus.DOWNLOADING,
                    downloadProgress = progress,
                    downloadedBytes = read,
                    totalBytes = total
                )
            }
            onProgress(progress, read, total)
        }
    }

    internal fun onBackgroundDownloadSucceeded() {
        refreshState()
        _uiState.update {
            it.copy(
                downloadStatus = VoiceDownloadStatus.DOWNLOADED,
                downloadProgress = 1f,
                sourceMode = VoiceSourceMode.OFFLINE_FEMALE,
                statusMessage = "Korean voice downloaded and active",
                errorMessage = null
            )
        }
    }

    internal fun onBackgroundDownloadFailed(err: Throwable) {
        refreshState()
        _uiState.update {
            it.copy(
                downloadStatus = VoiceDownloadStatus.ERROR,
                errorMessage = "Download failed: ${err.localizedMessage ?: "check internet connection"}",
                statusMessage = null
            )
        }
    }

    internal fun onBackgroundDownloadCancelled() {
        refreshState()
        _uiState.update {
            it.copy(
                downloadStatus = if (repository?.isModelDownloaded() == true) {
                    VoiceDownloadStatus.DOWNLOADED
                } else {
                    VoiceDownloadStatus.NOT_DOWNLOADED
                },
                downloadProgress = 0f,
                statusMessage = "Download cancelled"
            )
        }
    }

    fun selectSourceMode(context: Context, mode: VoiceSourceMode) {
        init(context)
        val repo = repository ?: return
        repo.setSourceMode(mode)
        if (mode == VoiceSourceMode.PHONE_DEFAULT) {
            repo.setStartupPromptDismissed(true)
            repo.setSpeakerPromptHandled(true)
        }
        val pendingText = _uiState.value.pendingSpeakerPromptText
        _uiState.update {
            it.copy(
                showStartupPrompt = false,
                pendingSpeakerPromptText = null,
                statusMessage = if (mode == VoiceSourceMode.PHONE_DEFAULT) {
                    "Switched to phone default voice"
                } else {
                    "Switched to offline Korean female voice"
                }
            )
        }
        refreshState()
        if (!pendingText.isNullOrBlank()) {
            speakWithPhoneVoice(pendingText, repo.getSpeakingSpeed())
        }
    }

    fun dismissStartupPrompt(context: Context) {
        init(context)
        repository?.setStartupPromptDismissed(true)
        _uiState.update { it.copy(showStartupPrompt = false) }
    }

    fun dismissSpeakerPrompt(context: Context, speakWithPhone: Boolean = true) {
        init(context)
        val repo = repository ?: return
        repo.setSpeakerPromptHandled(true)
        val pending = _uiState.value.pendingSpeakerPromptText
        _uiState.update { it.copy(pendingSpeakerPromptText = null) }
        if (speakWithPhone && !pending.isNullOrBlank()) {
            speakWithPhoneVoice(pending, repo.getSpeakingSpeed())
        }
    }

    fun setSpeakingSpeed(context: Context, speed: Float) {
        init(context)
        val repo = repository ?: return
        repo.setSpeakingSpeed(speed)
        _uiState.update { it.copy(speakingSpeed = repo.getSpeakingSpeed()) }
    }

    fun deleteOfflineModel(context: Context) {
        init(context)
        val repo = repository ?: return
        stopAudio()
        scope.launch {
            meloEngine.unload()
            repo.deleteOfflineModel()
            refreshState()
            _uiState.update {
                it.copy(
                    downloadStatus = VoiceDownloadStatus.NOT_DOWNLOADED,
                    downloadProgress = 0f,
                    statusMessage = "Offline Korean voice removed"
                )
            }
        }
    }

    fun stopAudio() {
        speakJob?.cancel()
        meloEngine.stopPlayback()
        try {
            phoneTts?.stop()
        } catch (_: Exception) {
        }
        _uiState.update { it.copy(isSpeaking = false) }
    }

    fun clearMessages() {
        _uiState.update { it.copy(statusMessage = null, errorMessage = null) }
    }
}
