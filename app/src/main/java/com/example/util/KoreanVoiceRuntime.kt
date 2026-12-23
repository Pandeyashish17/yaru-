package com.example.util

import android.content.Context
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import com.example.data.VoiceLibraryRepository
import com.example.model.VoiceSettingsUiState
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.Locale

/**
 * Shared Korean voice runtime across the app using the phone's built-in TTS voice
 * with persistent user-controlled speaking speed (0.50x to 1.50x).
 */
object KoreanVoiceRuntime {

    private const val SAMPLE_TEST_PHRASE = "안녕하세요! 오늘도 한국어를 같이 공부해 볼까요?"
    private const val UTTERANCE_ID = "yaru_phone_tts"

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    @Volatile
    private var repository: VoiceLibraryRepository? = null

    @Volatile
    private var phoneTts: TextToSpeech? = null

    @Volatile
    private var phoneTtsReady = false

    @Volatile
    private var pendingPhoneTtsText: String? = null

    @Volatile
    private var pendingPhoneTtsSpeed: Float? = null

    private val _uiState = MutableStateFlow(VoiceSettingsUiState())
    val uiState: StateFlow<VoiceSettingsUiState> = _uiState.asStateFlow()

    @Volatile
    private var speedLoaded = false

    fun loadSavedSpeedOnly(context: Context) {
        if (speedLoaded) return
        val appContext = context.applicationContext
        scope.launch {
            if (repository == null) {
                synchronized(this@KoreanVoiceRuntime) {
                    if (repository == null) {
                        repository = VoiceLibraryRepository(appContext)
                    }
                }
            }
            speedLoaded = true
            refreshState()
        }
    }

    fun init(context: Context) {
        if (speedLoaded && repository != null && phoneTts != null) return
        val appContext = context.applicationContext
        if (repository == null) {
            synchronized(this) {
                if (repository == null) {
                    val repo = VoiceLibraryRepository(appContext)
                    repository = repo
                    scope.launch {
                        repo.cleanupLegacyVoiceDownloads()
                    }
                }
            }
        }
        if (!speedLoaded) {
            speedLoaded = true
            refreshState()
        }
        ensurePhoneTtsInitialized(appContext)
    }

    private fun ensurePhoneTtsInitialized(appContext: Context) {
        if (phoneTts != null) return
        try {
            phoneTts = TextToSpeech(appContext) { status ->
                if (status == TextToSpeech.SUCCESS) {
                    val tts = phoneTts ?: return@TextToSpeech
                    tts.setLanguage(Locale.KOREAN)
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
                    val queuedSpeed = pendingPhoneTtsSpeed
                    pendingPhoneTtsText = null
                    pendingPhoneTtsSpeed = null
                    if (!queued.isNullOrBlank()) {
                        val speed = queuedSpeed ?: repository?.getSpeakingSpeed() ?: 1.0f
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
        val speed = repo.getSpeakingSpeed()
        _uiState.update { it.copy(speakingSpeed = speed) }
    }

    fun speak(context: Context, text: String) {
        speakAtSpeed(context, text, speedOverride = null)
    }

    fun speakAtSpeed(context: Context, text: String, speedOverride: Float? = null) {
        init(context)
        val cleanText = KoreanTextNormalizer.normalizeKoreanForSpeech(text)
        if (cleanText.isEmpty()) return
        val speed = speedOverride ?: repository?.getSpeakingSpeed() ?: _uiState.value.speakingSpeed
        speakWithPhoneVoice(cleanText, speed)
    }

    fun testVoice(context: Context) {
        init(context)
        if (_uiState.value.isSpeaking) {
            stopAudio()
            return
        }
        val speed = repository?.getSpeakingSpeed() ?: _uiState.value.speakingSpeed
        speakWithPhoneVoice(SAMPLE_TEST_PHRASE, speed)
    }

    private fun speakWithPhoneVoice(cleanText: String, speed: Float) {
        val tts = phoneTts
        if (!phoneTtsReady || tts == null) {
            pendingPhoneTtsText = cleanText
            pendingPhoneTtsSpeed = speed
            return
        }
        try {
            tts.setPitch(1.0f)
            tts.setSpeechRate(speed.coerceIn(VoiceLibraryRepository.MIN_SPEED, VoiceLibraryRepository.MAX_SPEED))
            val result = tts.speak(cleanText, TextToSpeech.QUEUE_FLUSH, null, UTTERANCE_ID)
            if (result != TextToSpeech.SUCCESS) {
                _uiState.update { it.copy(isSpeaking = false) }
            }
        } catch (_: Exception) {
            _uiState.update { it.copy(isSpeaking = false) }
        }
    }

    fun setSpeakingSpeed(context: Context, speed: Float) {
        init(context)
        val repo = repository ?: return
        repo.setSpeakingSpeed(speed)
        val saved = repo.getSpeakingSpeed()
        _uiState.update { it.copy(speakingSpeed = saved) }
        try {
            phoneTts?.setSpeechRate(saved)
        } catch (_: Exception) {
        }
    }

    fun stopAudio() {
        pendingPhoneTtsText = null
        pendingPhoneTtsSpeed = null
        try {
            phoneTts?.stop()
        } catch (_: Exception) {
        }
        _uiState.update { it.copy(isSpeaking = false) }
    }
}
