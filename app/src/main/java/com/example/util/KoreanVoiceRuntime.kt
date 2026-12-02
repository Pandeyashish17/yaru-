package com.example.util

import android.content.Context
import android.speech.tts.TextToSpeech
import com.example.data.VoiceLibraryRepository
import com.example.model.KoreanVoiceProfile
import com.example.model.VoiceDownloadState
import com.example.model.VoiceDownloadStatus
import com.example.model.VoiceLibraryUiState
import com.example.model.VoiceQualityMode
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.Locale

/**
 * Process-wide offline Korean neural voice runtime shared across all screens and ViewModels.
 * When any offline voice is downloaded and selected, ALL pronunciation buttons across the app
 * synthesize and play speech 100% offline inside the app via ONNX Runtime + AudioTrack.
 */
object KoreanVoiceRuntime {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val onnxEngine = SupertonicOnnxEngine()
    private val onlinePreviewClient = OnlineVoicePreviewClient()

    @Volatile
    private var repository: VoiceLibraryRepository? = null

    @Volatile
    private var fallbackSystemTts: TextToSpeech? = null

    @Volatile
    private var fallbackTtsReady = false

    private var downloadJob: Job? = null
    private var speakJob: Job? = null

    private val _uiState = MutableStateFlow(VoiceLibraryUiState())
    val uiState: StateFlow<VoiceLibraryUiState> = _uiState.asStateFlow()

    fun init(context: Context) {
        val appContext = context.applicationContext
        if (repository == null) {
            synchronized(this) {
                if (repository == null) {
                    repository = VoiceLibraryRepository(appContext)
                }
            }
        }
        refreshState()
        ensureFallbackTtsInitialized(appContext)
    }

    private fun ensureFallbackTtsInitialized(appContext: Context) {
        if (fallbackSystemTts != null) return
        try {
            fallbackSystemTts = TextToSpeech(appContext) { status ->
                if (status == TextToSpeech.SUCCESS) {
                    val res = fallbackSystemTts?.setLanguage(Locale.KOREAN)
                    if (res == TextToSpeech.LANG_MISSING_DATA || res == TextToSpeech.LANG_NOT_SUPPORTED) {
                        fallbackSystemTts?.setLanguage(Locale.US)
                    }
                    fallbackTtsReady = true
                }
            }
        } catch (_: Throwable) {
            fallbackTtsReady = false
        }
    }

    fun refreshState() {
        val repo = repository ?: return
        val downloaded = repo.getDownloadedVoiceIds()
        val activeId = repo.getActiveVoiceId()
        val storage = repo.computeStorageInfo()
        val existingStates = _uiState.value.downloadStates
        val mergedStates = repo.voiceCatalog.associate { voice ->
            val current = existingStates[voice.id]
            val state = when {
                current?.status == VoiceDownloadStatus.DOWNLOADING -> current
                downloaded.contains(voice.id) -> VoiceDownloadState(
                    voiceId = voice.id,
                    status = VoiceDownloadStatus.DOWNLOADED,
                    progress = 1f,
                    currentStage = "Ready offline"
                )
                current?.status == VoiceDownloadStatus.ERROR -> current
                else -> VoiceDownloadState(
                    voiceId = voice.id,
                    status = VoiceDownloadStatus.NOT_DOWNLOADED
                )
            }
            voice.id to state
        }

        _uiState.update {
            it.copy(
                voices = repo.voiceCatalog,
                downloadedVoiceIds = downloaded,
                activeVoiceId = activeId,
                downloadStates = mergedStates,
                speakingSpeed = repo.getSpeakingSpeed(),
                qualityMode = repo.getQualityMode(),
                storageInfo = storage
            )
        }
    }

    fun speak(context: Context, text: String) {
        init(context)
        val repo = repository ?: return
        val cleanText = KoreanTextNormalizer.normalizeKoreanForSpeech(text)
        if (cleanText.isEmpty()) return

        val activeId = repo.getActiveVoiceId()
        if (activeId != null && repo.isVoiceDownloaded(activeId)) {
            val styleFile = repo.getVoiceStyleFile(activeId)
            val speed = repo.getSpeakingSpeed()
            val steps = repo.getQualityMode().steps
            speakJob?.cancel()
            onnxEngine.stopPlayback()
            try {
                fallbackSystemTts?.stop()
            } catch (_: Exception) {
            }
            speakJob = scope.launch {
                onnxEngine.speak(
                    text = cleanText,
                    engineDir = repo.engineDir(),
                    styleFile = styleFile,
                    speed = speed,
                    steps = steps,
                    onPlaybackStarted = {
                        _uiState.update { it.copy(isSpeaking = true) }
                    },
                    onPlaybackFinished = {
                        _uiState.update { it.copy(isSpeaking = false, activePreviewVoiceId = null) }
                    }
                )
            }
            return
        }

        // Fallback when no offline voice has been downloaded yet
        if (fallbackTtsReady) {
            val speed = repo.getSpeakingSpeed()
            fallbackSystemTts?.setSpeechRate(speed)
            fallbackSystemTts?.speak(cleanText, TextToSpeech.QUEUE_FLUSH, null, "yaru_tts_fallback")
        }
    }

    fun previewVoice(context: Context, voice: KoreanVoiceProfile) {
        init(context)
        val repo = repository ?: return

        // Tapping Stop while previewing the same voice stops it cleanly
        if (_uiState.value.activePreviewVoiceId == voice.id &&
            (_uiState.value.isSpeaking || _uiState.value.isPreparingPreview)
        ) {
            stopAudio()
            return
        }

        stopAudio()

        speakJob?.cancel()
        _uiState.update {
            it.copy(
                activePreviewVoiceId = voice.id,
                isPreparingPreview = true,
                errorMessage = null
            )
        }

        // Case 1 & 2: Offline engine already downloaded -> synthesize directly locally (zero big download)
        if (repo.isEngineDownloaded()) {
            speakJob = scope.launch {
                val styleResult = repo.fetchStyleForPreview(voice)
                styleResult.fold(
                    onSuccess = { styleFile ->
                        val speed = repo.getSpeakingSpeed()
                        val steps = repo.getQualityMode().steps
                        val played = onnxEngine.speak(
                            text = voice.samplePhraseKorean,
                            engineDir = repo.engineDir(),
                            styleFile = styleFile,
                            speed = speed,
                            steps = steps,
                            onPlaybackStarted = {
                                _uiState.update {
                                    it.copy(
                                        isPreparingPreview = false,
                                        isSpeaking = true,
                                        activePreviewVoiceId = voice.id
                                    )
                                }
                            },
                            onPlaybackFinished = {
                                _uiState.update {
                                    it.copy(
                                        isPreparingPreview = false,
                                        isSpeaking = false,
                                        activePreviewVoiceId = null
                                    )
                                }
                            }
                        )
                        if (!played) {
                            _uiState.update {
                                it.copy(
                                    isPreparingPreview = false,
                                    isSpeaking = false,
                                    activePreviewVoiceId = null
                                )
                            }
                        }
                    },
                    onFailure = { err ->
                        _uiState.update {
                            it.copy(
                                isPreparingPreview = false,
                                isSpeaking = false,
                                activePreviewVoiceId = null,
                                errorMessage = "Could not load ${voice.displayName} preview: ${err.localizedMessage ?: "check internet"}"
                            )
                        }
                    }
                )
            }
            return
        }

        // Case 3: Offline engine NOT downloaded yet -> fetch lightweight ~100 KB sample audio clip only!
        speakJob = scope.launch {
            val clipResult = onlinePreviewClient.fetchPreviewAudioFile(
                voice = voice,
                previewAudioDir = repo.previewAudioDir()
            )
            clipResult.fold(
                onSuccess = { audioFile ->
                    refreshState()
                    val played = onlinePreviewClient.playAudioFile(
                        context = context,
                        audioFile = audioFile,
                        onStarted = {
                            _uiState.update {
                                it.copy(
                                    isPreparingPreview = false,
                                    isSpeaking = true,
                                    activePreviewVoiceId = voice.id
                                )
                            }
                        },
                        onFinished = {
                            _uiState.update {
                                it.copy(
                                    isPreparingPreview = false,
                                    isSpeaking = false,
                                    activePreviewVoiceId = null
                                )
                            }
                        }
                    )
                    if (!played) {
                        _uiState.update {
                            it.copy(
                                isPreparingPreview = false,
                                isSpeaking = false,
                                activePreviewVoiceId = null
                            )
                        }
                    }
                },
                onFailure = { err ->
                    _uiState.update {
                        it.copy(
                            isPreparingPreview = false,
                            isSpeaking = false,
                            activePreviewVoiceId = null,
                            errorMessage = "Preview unavailable: ${err.localizedMessage ?: "check internet connection"}"
                        )
                    }
                }
            )
        }
    }

    fun downloadVoice(
        context: Context,
        voice: KoreanVoiceProfile,
        autoPreviewAfterDownload: Boolean = false
    ) {
        init(context)
        val repo = repository ?: return
        if (downloadJob?.isActive == true && _uiState.value.activeDownloadVoiceId == voice.id) {
            return
        }
        downloadJob?.cancel()
        repo.cancelActiveDownload()

        _uiState.update { state ->
            val updatedMap = state.downloadStates.toMutableMap()
            updatedMap[voice.id] = VoiceDownloadState(
                voiceId = voice.id,
                status = VoiceDownloadStatus.DOWNLOADING,
                progress = 0.02f,
                currentStage = "Preparing download…"
            )
            state.copy(
                downloadStates = updatedMap,
                activeDownloadVoiceId = voice.id,
                errorMessage = null,
                statusMessage = null
            )
        }

        downloadJob = scope.launch {
            try {
                val res = repo.downloadVoiceAndEngineIfNeeded(voice) { progressState ->
                    _uiState.update { state ->
                        val updatedMap = state.downloadStates.toMutableMap()
                        updatedMap[voice.id] = progressState
                        state.copy(downloadStates = updatedMap)
                    }
                }

                res.fold(
                    onSuccess = {
                        refreshState()
                        _uiState.update {
                            it.copy(
                                activeDownloadVoiceId = null,
                                statusMessage = "${voice.displayName} (${voice.koreanName}) saved offline"
                            )
                        }
                        if (autoPreviewAfterDownload) {
                            previewVoice(context, voice)
                        }
                    },
                    onFailure = { err ->
                        _uiState.update { state ->
                            val updatedMap = state.downloadStates.toMutableMap()
                            updatedMap[voice.id] = VoiceDownloadState(
                                voiceId = voice.id,
                                status = VoiceDownloadStatus.ERROR,
                                errorMessage = err.localizedMessage ?: "Download failed"
                            )
                            state.copy(
                                downloadStates = updatedMap,
                                activeDownloadVoiceId = null,
                                errorMessage = "Download failed for ${voice.displayName}: ${err.localizedMessage ?: "check connection"}"
                            )
                        }
                    }
                )
            } catch (ce: CancellationException) {
                refreshState()
                _uiState.update { it.copy(activeDownloadVoiceId = null) }
            }
        }
    }

    fun cancelDownload() {
        val repo = repository ?: return
        downloadJob?.cancel()
        repo.cancelActiveDownload()
        val cancellingId = _uiState.value.activeDownloadVoiceId
        _uiState.update { state ->
            val updated = state.downloadStates.toMutableMap()
            if (cancellingId != null) {
                updated[cancellingId] = VoiceDownloadState(
                    voiceId = cancellingId,
                    status = if (repo.isVoiceDownloaded(cancellingId)) VoiceDownloadStatus.DOWNLOADED else VoiceDownloadStatus.NOT_DOWNLOADED
                )
            }
            state.copy(
                downloadStates = updated,
                activeDownloadVoiceId = null,
                statusMessage = "Download cancelled"
            )
        }
        refreshState()
    }

    fun selectVoice(context: Context, voiceId: String) {
        init(context)
        val repo = repository ?: return
        if (!repo.isVoiceDownloaded(voiceId)) return
        repo.setActiveVoiceId(voiceId)
        val voice = repo.voiceCatalog.firstOrNull { it.id == voiceId }
        refreshState()
        _uiState.update {
            it.copy(statusMessage = voice?.let { v -> "Switched voice to ${v.displayName} (${v.koreanName})" })
        }
    }

    fun setSpeakingSpeed(context: Context, speed: Float) {
        init(context)
        val repo = repository ?: return
        repo.setSpeakingSpeed(speed)
        refreshState()
    }

    fun setQualityMode(context: Context, mode: VoiceQualityMode) {
        init(context)
        val repo = repository ?: return
        repo.setQualityMode(mode)
        refreshState()
    }

    fun deleteVoice(context: Context, voiceId: String) {
        init(context)
        val repo = repository ?: return
        stopAudio()
        repo.deleteVoice(voiceId)
        val voice = repo.voiceCatalog.firstOrNull { it.id == voiceId }
        refreshState()
        _uiState.update {
            it.copy(statusMessage = voice?.let { v -> "Removed ${v.displayName} from offline storage" })
        }
    }

    fun clearPreviewCache(context: Context) {
        init(context)
        val repo = repository ?: return
        repo.clearPreviewCache()
        refreshState()
        _uiState.update { it.copy(statusMessage = "Cleared temporary voice preview cache") }
    }

    fun deleteAllOfflineVoices(context: Context) {
        init(context)
        val repo = repository ?: return
        stopAudio()
        downloadJob?.cancel()
        scope.launch {
            onnxEngine.unload()
            repo.deleteAllOfflineAssets()
            refreshState()
            _uiState.update {
                it.copy(
                    activeDownloadVoiceId = null,
                    statusMessage = "Removed all offline voices & voice engine"
                )
            }
        }
    }

    fun stopAudio() {
        speakJob?.cancel()
        onnxEngine.stopPlayback()
        onlinePreviewClient.stop()
        try {
            fallbackSystemTts?.stop()
        } catch (_: Exception) {
        }
        _uiState.update {
            it.copy(
                isSpeaking = false,
                isPreparingPreview = false,
                activePreviewVoiceId = null
            )
        }
    }

    fun clearMessages() {
        _uiState.update { it.copy(statusMessage = null, errorMessage = null) }
    }
}
