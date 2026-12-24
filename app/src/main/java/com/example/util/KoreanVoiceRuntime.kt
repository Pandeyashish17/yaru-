package com.example.util

import android.content.Context
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import com.example.data.VoiceLibraryRepository
import com.example.model.VoiceSettingsUiState
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.Locale

/**
 * Shared Korean TTS runtime using the phone's built-in TextToSpeech engine.
 * Tracks only which sentence/item tag is currently speaking (`activeSpeechTag`)
 * so the UI highlights the entire active sentence cleanly without word-level timing guesses.
 */
object KoreanVoiceRuntime {

    private const val SAMPLE_TEST_PHRASE = "안녕하세요! 오늘도 한국어를 같이 공부해 볼까요?"

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    @Volatile
    private var repository: VoiceLibraryRepository? = null

    @Volatile
    private var phoneTts: TextToSpeech? = null

    @Volatile
    private var phoneTtsReady = false

    @Volatile
    private var pendingText: String? = null

    @Volatile
    private var pendingSpeed: Float? = null

    @Volatile
    private var pendingTag: String = ""

    @Volatile
    private var activeUtteranceId: String = ""

    @Volatile
    private var activeText: String = ""

    @Volatile
    private var activeTagInternal: String = ""

    @Volatile
    private var activeSpeechSpeed: Float = 1.0f

    @Volatile
    private var activeLoop: Boolean = false

    @Volatile
    private var activeGeneration: Long = 0L

    @Volatile
    private var onCompleteCallback: (() -> Unit)? = null

    private val _uiState = MutableStateFlow(VoiceSettingsUiState())
    val uiState: StateFlow<VoiceSettingsUiState> = _uiState.asStateFlow()

    private val _activeSpeechTag = MutableStateFlow("")
    val activeSpeechTag: StateFlow<String> = _activeSpeechTag.asStateFlow()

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
        synchronized(this) {
            if (phoneTts != null) return
            try {
                phoneTts = TextToSpeech(appContext) { status ->
                    if (status == TextToSpeech.SUCCESS) {
                        val tts = phoneTts ?: return@TextToSpeech
                        tts.setLanguage(Locale.KOREAN)
                        tts.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                            override fun onStart(utteranceId: String?) {
                                if (utteranceId == null || utteranceId != activeUtteranceId) return
                                _uiState.update { it.copy(isSpeaking = true) }
                                _activeSpeechTag.value = activeTagInternal
                            }

                            override fun onDone(utteranceId: String?) {
                                if (utteranceId == null || utteranceId != activeUtteranceId) return
                                val expectedGen = activeGeneration

                                if (activeLoop && activeText.isNotEmpty()) {
                                    val replayText = activeText
                                    val replaySpeed = activeSpeechSpeed
                                    val replayTag = activeTagInternal
                                    val replayCallback = onCompleteCallback
                                    scope.launch {
                                        delay(260L)
                                        if (activeLoop && activeGeneration == expectedGen) {
                                            speakWithEngine(replayText, replaySpeed, replayTag, expectedGen, replayCallback)
                                        }
                                    }
                                    return
                                }

                                activeUtteranceId = ""
                                activeTagInternal = ""
                                _activeSpeechTag.value = ""
                                _uiState.update { it.copy(isSpeaking = false) }
                                val cb = onCompleteCallback
                                onCompleteCallback = null
                                if (cb != null) {
                                    scope.launch(Dispatchers.Main) {
                                        if (activeGeneration == expectedGen) cb()
                                    }
                                }
                            }

                            @Deprecated("Deprecated in Java")
                            override fun onError(utteranceId: String?) {
                                if (utteranceId != null && utteranceId != activeUtteranceId) return
                                clearActiveState()
                            }

                            override fun onError(utteranceId: String?, errorCode: Int) {
                                if (utteranceId != null && utteranceId != activeUtteranceId) return
                                clearActiveState()
                            }
                        })
                        phoneTtsReady = true
                        val queued = pendingText
                        val queuedSpeed = pendingSpeed
                        val queuedTag = pendingTag
                        pendingText = null
                        pendingSpeed = null
                        pendingTag = ""
                        if (!queued.isNullOrBlank()) {
                            val speed = queuedSpeed ?: repository?.getSpeakingSpeed() ?: 1.0f
                            speakWithEngine(queued, speed, queuedTag, activeGeneration, onCompleteCallback)
                        }
                    } else {
                        phoneTtsReady = false
                    }
                }
            } catch (_: Throwable) {
                phoneTtsReady = false
            }
        }
    }

    private fun clearActiveState() {
        activeUtteranceId = ""
        activeTagInternal = ""
        onCompleteCallback = null
        _activeSpeechTag.value = ""
        _uiState.update { it.copy(isSpeaking = false) }
    }

    fun refreshState() {
        val repo = repository ?: return
        val speed = repo.getSpeakingSpeed()
        activeSpeechSpeed = speed
        _uiState.update { it.copy(speakingSpeed = speed) }
    }

    fun speak(context: Context, text: String) {
        speakAtSpeed(context, text, speedOverride = null)
    }

    fun speakAtSpeed(
        context: Context,
        text: String,
        speedOverride: Float? = null,
        highlightTag: String = "",
        loop: Boolean = false,
        onComplete: (() -> Unit)? = null
    ) {
        init(context)
        val cleanText = KoreanTextNormalizer.normalizeKoreanForSpeech(text)
        if (cleanText.isEmpty()) return

        val speed = (speedOverride ?: repository?.getSpeakingSpeed() ?: _uiState.value.speakingSpeed)
            .coerceIn(VoiceLibraryRepository.MIN_SPEED, VoiceLibraryRepository.MAX_SPEED)

        activeGeneration += 1L
        val gen = activeGeneration
        activeLoop = loop
        activeSpeechSpeed = speed
        activeText = cleanText
        activeTagInternal = highlightTag
        onCompleteCallback = onComplete
        _activeSpeechTag.value = highlightTag

        if (!phoneTtsReady || phoneTts == null) {
            pendingText = cleanText
            pendingSpeed = speed
            pendingTag = highlightTag
            return
        }
        speakWithEngine(cleanText, speed, highlightTag, gen, onComplete)
    }

    private fun speakWithEngine(
        cleanText: String,
        speed: Float,
        highlightTag: String,
        generation: Long,
        onComplete: (() -> Unit)?
    ) {
        val tts = phoneTts ?: return
        if (activeGeneration != generation) return

        val uid = "yaru_tts_${generation}_${System.nanoTime()}"
        activeUtteranceId = uid
        activeText = cleanText
        activeTagInternal = highlightTag
        activeSpeechSpeed = speed
        onCompleteCallback = onComplete
        _activeSpeechTag.value = highlightTag

        try {
            tts.setPitch(1.0f)
            tts.setSpeechRate(speed)
            val result = tts.speak(cleanText, TextToSpeech.QUEUE_FLUSH, null, uid)
            if (result != TextToSpeech.SUCCESS) {
                clearActiveState()
            }
        } catch (_: Exception) {
            clearActiveState()
        }
    }

    fun setLooping(enabled: Boolean) {
        activeLoop = enabled
    }

    fun testVoice(context: Context) {
        init(context)
        if (_uiState.value.isSpeaking) {
            stopAudio()
            return
        }
        val speed = repository?.getSpeakingSpeed() ?: _uiState.value.speakingSpeed
        speakAtSpeed(
            context = context,
            text = SAMPLE_TEST_PHRASE,
            speedOverride = speed,
            highlightTag = "sample",
            loop = false
        )
    }

    fun setSpeakingSpeed(context: Context, speed: Float) {
        init(context)
        val repo = repository ?: return
        repo.setSpeakingSpeed(speed)
        val saved = repo.getSpeakingSpeed()
        activeSpeechSpeed = saved
        _uiState.update { it.copy(speakingSpeed = saved) }
        try {
            phoneTts?.setSpeechRate(saved)
        } catch (_: Exception) {
        }
    }

    fun stopAudio() {
        activeGeneration += 1L
        activeLoop = false
        pendingText = null
        pendingSpeed = null
        pendingTag = ""
        activeUtteranceId = ""
        activeText = ""
        activeTagInternal = ""
        onCompleteCallback = null
        try {
            phoneTts?.stop()
        } catch (_: Exception) {
        }
        _activeSpeechTag.value = ""
        _uiState.update { it.copy(isSpeaking = false) }
    }
}
