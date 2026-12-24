package com.example.util

import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.os.Build
import android.os.Bundle
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import com.example.data.VoiceLibraryRepository
import com.example.model.VoiceSettingsUiState
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import java.io.File
import java.util.Locale
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.atomic.AtomicReferenceArray

data class SpeechWordHighlight(
    val activeTag: String = "",
    val text: String = "",
    val startIndex: Int = -1,
    val endIndex: Int = -1,
    val isSpeaking: Boolean = false
)

/**
 * Shared Korean voice runtime with EXACT word-by-word audio synchronization.
 *
 * Primary path:
 * - Synthesizes natural full-sentence Korean audio offline with the device's built-in TTS
 *   engine (`TextToSpeech.synthesizeToFile`) into a temporary WAV cache.
 * - Aligns every word onto the REAL PCM audio envelope using [KoreanSpeechAligner]
 *   (trims leading/trailing TTS silence and snaps phrase breaks to real pauses).
 * - Drives word highlights directly from `MediaPlayer.currentPosition` polled every 20ms,
 *   guaranteeing zero drift, instant looping, and seamless sentence-by-sentence lookahead
 *   pre-synthesis on long passages.
 *
 * Fallback path (only if an OEM TTS engine blocks `synthesizeToFile`):
 * - Uses live `TextToSpeech.speak` with a UNIQUE per-utterance ID so stale callbacks can
 *   never corrupt a new highlight, preferring native `onRangeStart` whenever available.
 */
object KoreanVoiceRuntime {

    private const val SAMPLE_TEST_PHRASE = "안녕하세요! 오늘도 한국어를 같이 공부해 볼까요?"
    private const val SYNTH_CACHE_DIR = "yaru_tts_sync"
    private const val SYNTH_TIMEOUT_MS = 6500L
    private const val HIGHLIGHT_POLL_MS = 20L
    private val WHITESPACE_REGEX = Regex("\\s+")

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    @Volatile
    private var repository: VoiceLibraryRepository? = null

    @Volatile
    private var phoneTts: TextToSpeech? = null

    @Volatile
    private var phoneTtsReady = false

    @Volatile
    private var ttsInitDeferred: CompletableDeferred<Boolean>? = null

    @Volatile
    private var activeLoop: Boolean = false

    @Volatile
    private var activeSpeechSpeed: Float = 1.0f

    @Volatile
    private var activeGeneration = 0L

    @Volatile
    private var activePlaybackJob: Job? = null

    @Volatile
    private var fallbackHighlightJob: Job? = null

    @Volatile
    private var currentMediaPlayer: MediaPlayer? = null

    @Volatile
    private var liveUtteranceId: String = ""

    @Volatile
    private var liveUtteranceText: String = ""

    @Volatile
    private var liveUtteranceTag: String = ""

    @Volatile
    private var liveReceivedRangeStart: Boolean = false

    @Volatile
    private var liveOnComplete: (() -> Unit)? = null

    private val pendingSyntheses = ConcurrentHashMap<String, CompletableDeferred<Boolean>>()
    private val synthLock = Any()

    private val _uiState = MutableStateFlow(VoiceSettingsUiState())
    val uiState: StateFlow<VoiceSettingsUiState> = _uiState.asStateFlow()

    private val _wordHighlight = MutableStateFlow(SpeechWordHighlight())
    val wordHighlight: StateFlow<SpeechWordHighlight> = _wordHighlight.asStateFlow()

    @Volatile
    private var speedLoaded = false

    private data class PreparedSentence(
        val chunk: SentenceChunk,
        val wavFile: File,
        val timeline: List<TimedWordSpan>
    )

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
            val deferred = CompletableDeferred<Boolean>()
            ttsInitDeferred = deferred
            try {
                phoneTts = TextToSpeech(appContext) { status ->
                    if (status == TextToSpeech.SUCCESS) {
                        val tts = phoneTts
                        if (tts != null) {
                            tts.setLanguage(Locale.KOREAN)
                            tts.setOnUtteranceProgressListener(buildListener())
                            phoneTtsReady = true
                            deferred.complete(true)
                        } else {
                            phoneTtsReady = false
                            deferred.complete(false)
                        }
                    } else {
                        phoneTtsReady = false
                        deferred.complete(false)
                    }
                }
            } catch (_: Throwable) {
                phoneTtsReady = false
                deferred.complete(false)
            }
        }
    }

    private fun buildListener(): UtteranceProgressListener = object : UtteranceProgressListener() {
        override fun onStart(utteranceId: String?) {
            if (utteranceId == null) return
            if (utteranceId.startsWith("synth_")) return
            if (utteranceId != liveUtteranceId) return

            _uiState.update { it.copy(isSpeaking = true) }
            val tag = liveUtteranceTag
            val txt = liveUtteranceText
            if (txt.isNotEmpty() && tag.isNotEmpty()) {
                val words = KoreanSpeechAligner.tokenizeWordsWithWeights(txt)
                if (words.isNotEmpty()) {
                    _wordHighlight.value = SpeechWordHighlight(
                        activeTag = tag,
                        text = txt,
                        startIndex = words.first().startIndex,
                        endIndex = words.first().endIndex,
                        isSpeaking = true
                    )
                    // Wait slightly longer (350ms) so native onRangeStart takes priority cleanly
                    startLiveFallbackTicker(utteranceId, activeGeneration, tag, txt, activeSpeechSpeed)
                }
            }
        }

        override fun onRangeStart(utteranceId: String?, start: Int, end: Int, frame: Int) {
            if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
            if (utteranceId == null || utteranceId != liveUtteranceId) return

            liveReceivedRangeStart = true
            fallbackHighlightJob?.cancel()
            val txt = liveUtteranceText
            if (txt.isEmpty() || start !in 0..txt.length) return

            val safeEnd = end.coerceIn(start, txt.length)
            // Expand to full word token if engine reported a sub-word or handle multi-word span smoothly
            val spanText = if (safeEnd > start) txt.substring(start, safeEnd) else ""
            val hasMultipleWords = WHITESPACE_REGEX.containsMatchIn(spanText.trim())

            if (!hasMultipleWords) {
                _wordHighlight.value = SpeechWordHighlight(
                    activeTag = liveUtteranceTag,
                    text = txt,
                    startIndex = start,
                    endIndex = safeEnd,
                    isSpeaking = true
                )
            } else {
                // Some Korean engines fire onRangeStart per phrase instead of per word;
                // smoothly walk individual words strictly inside the engine-anchored span.
                val subWords = KoreanSpeechAligner.tokenizeWordsWithWeights(spanText)
                    .map { it.copy(startIndex = start + it.startIndex, endIndex = start + it.endIndex) }
                if (subWords.isEmpty()) {
                    _wordHighlight.value = SpeechWordHighlight(liveUtteranceTag, txt, start, safeEnd, true)
                } else {
                    val expectedGen = activeGeneration
                    val tag = liveUtteranceTag
                    fallbackHighlightJob = scope.launch {
                        val timeline = KoreanSpeechAligner.buildCalibratedFallbackTimeline(subWords, activeSpeechSpeed)
                        val t0 = System.currentTimeMillis()
                        while (activeGeneration == expectedGen && liveUtteranceId == utteranceId) {
                            val elapsed = System.currentTimeMillis() - t0
                            val w = KoreanSpeechAligner.findActiveWord(timeline, elapsed) ?: break
                            _wordHighlight.value = SpeechWordHighlight(tag, txt, w.startIndex, w.endIndex, true)
                            if (elapsed >= timeline.last().endMs) break
                            delay(HIGHLIGHT_POLL_MS)
                        }
                    }
                }
            }
        }

        override fun onDone(utteranceId: String?) {
            if (utteranceId == null) return
            pendingSyntheses.remove(utteranceId)?.complete(true)
            if (utteranceId != liveUtteranceId) return

            fallbackHighlightJob?.cancel()
            val expectedGen = activeGeneration
            if (activeLoop && liveUtteranceText.isNotEmpty()) {
                val txt = liveUtteranceText
                val tag = liveUtteranceTag
                val spd = activeSpeechSpeed
                scope.launch {
                    delay(260L)
                    if (activeLoop && activeGeneration == expectedGen) {
                        speakLiveFallback(txt, spd, tag, expectedGen, liveOnComplete)
                    }
                }
                return
            }
            liveUtteranceId = ""
            _uiState.update { it.copy(isSpeaking = false) }
            _wordHighlight.value = SpeechWordHighlight()
            val cb = liveOnComplete
            liveOnComplete = null
            if (cb != null) {
                scope.launch(Dispatchers.Main) {
                    if (activeGeneration == expectedGen) cb()
                }
            }
        }

        @Deprecated("Deprecated in Java")
        override fun onError(utteranceId: String?) {
            handleUtteranceError(utteranceId)
        }

        override fun onError(utteranceId: String?, errorCode: Int) {
            handleUtteranceError(utteranceId)
        }

        private fun handleUtteranceError(utteranceId: String?) {
            if (utteranceId != null) {
                pendingSyntheses.remove(utteranceId)?.complete(false)
            }
            if (utteranceId != null && utteranceId != liveUtteranceId) return
            fallbackHighlightJob?.cancel()
            liveUtteranceId = ""
            liveOnComplete = null
            _uiState.update { it.copy(isSpeaking = false) }
            _wordHighlight.value = SpeechWordHighlight()
        }
    }

    private fun startLiveFallbackTicker(
        utteranceId: String,
        generation: Long,
        tag: String,
        text: String,
        speed: Float
    ) {
        fallbackHighlightJob?.cancel()
        val words = KoreanSpeechAligner.tokenizeWordsWithWeights(text)
        if (words.isEmpty()) return
        fallbackHighlightJob = scope.launch {
            delay(350L)
            if (liveReceivedRangeStart || activeGeneration != generation || liveUtteranceId != utteranceId) {
                return@launch
            }
            val timeline = KoreanSpeechAligner.buildCalibratedFallbackTimeline(words, speed)
            val startWallMs = System.currentTimeMillis() - 350L
            while (activeGeneration == generation && liveUtteranceId == utteranceId && !liveReceivedRangeStart) {
                val elapsed = System.currentTimeMillis() - startWallMs
                val active = KoreanSpeechAligner.findActiveWord(timeline, elapsed) ?: break
                _wordHighlight.value = SpeechWordHighlight(
                    activeTag = tag,
                    text = text,
                    startIndex = active.startIndex,
                    endIndex = active.endIndex,
                    isSpeaking = true
                )
                if (elapsed >= timeline.last().endMs) break
                delay(HIGHLIGHT_POLL_MS)
            }
        }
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
        val appContext = context.applicationContext
        init(appContext)
        val cleanText = KoreanTextNormalizer.normalizeKoreanForSpeech(text)
        if (cleanText.isEmpty()) return

        val speed = (speedOverride ?: repository?.getSpeakingSpeed() ?: _uiState.value.speakingSpeed)
            .coerceIn(VoiceLibraryRepository.MIN_SPEED, VoiceLibraryRepository.MAX_SPEED)

        // Cancel any previous playback cleanly before incrementing generation
        stopInternal(resetLoop = false)
        val gen = activeGeneration
        activeSpeechSpeed = speed
        activeLoop = loop

        if (highlightTag.isEmpty()) {
            // Simple short button click without word highlighting: live TTS is zero-latency
            speakLiveFallback(cleanText, speed, "", gen, onComplete)
            return
        }

        // Exact audio-clock word-by-word sync path
        activePlaybackJob = scope.launch {
            playSynchronizedPassage(
                appContext = appContext,
                fullText = cleanText,
                speed = speed,
                highlightTag = highlightTag,
                generation = gen,
                onComplete = onComplete
            )
        }
    }

    private suspend fun playSynchronizedPassage(
        appContext: Context,
        fullText: String,
        speed: Float,
        highlightTag: String,
        generation: Long,
        onComplete: (() -> Unit)?
    ) {
        val ready = if (phoneTtsReady) true else withTimeoutOrNull(4500L) {
            ttsInitDeferred?.await()
        } == true

        if (!ready || activeGeneration != generation) {
            if (activeGeneration == generation) {
                speakLiveFallback(fullText, speed, highlightTag, generation, onComplete)
            }
            return
        }

        val sentences = KoreanSpeechAligner.splitIntoSentencesWithOffsets(fullText)
        if (sentences.isEmpty()) {
            if (activeGeneration == generation) finishPlayback(generation, onComplete)
            return
        }

        val cacheDir = File(appContext.cacheDir, SYNTH_CACHE_DIR).apply { mkdirs() }
        pruneOldWavFiles(cacheDir)

        _uiState.update { it.copy(isSpeaking = true) }

        do {
            val preparedCache = AtomicReferenceArray<PreparedSentence?>(sentences.size)

            // Kick off sentence 0 immediately
            var nextPrefetchJob: Job? = null
            var synthFailed = false

            for (idx in sentences.indices) {
                if (activeGeneration != generation) {
                    nextPrefetchJob?.cancel()
                    return
                }

                val currentPrepared: PreparedSentence = preparedCache.get(idx) ?: run {
                    // Wait for prefetch if already running for this index
                    nextPrefetchJob?.join()
                    preparedCache.get(idx) ?: synthesizeAndAlignSentence(
                        cacheDir = cacheDir,
                        chunk = sentences[idx],
                        speed = speed,
                        generation = generation,
                        index = idx
                    )?.also { preparedCache.set(idx, it) }
                } ?: run {
                    synthFailed = true
                    break
                }

                // Pre-synthesize the NEXT sentence in parallel while current sentence plays!
                if (idx + 1 < sentences.size && preparedCache.get(idx + 1) == null) {
                    val nextIdx = idx + 1
                    nextPrefetchJob = scope.launch {
                        if (activeGeneration == generation) {
                            val p = synthesizeAndAlignSentence(
                                cacheDir = cacheDir,
                                chunk = sentences[nextIdx],
                                speed = speed,
                                generation = generation,
                                index = nextIdx
                            )
                            if (p != null) {
                                preparedCache.set(nextIdx, p)
                            }
                        }
                    }
                }

                val playedOk = playPreparedSentenceWithExactSync(
                    prepared = currentPrepared,
                    fullText = fullText,
                    highlightTag = highlightTag,
                    generation = generation
                )
                if (!playedOk || activeGeneration != generation) {
                    nextPrefetchJob?.cancel()
                    if (!playedOk && activeGeneration == generation) {
                        speakLiveFallback(fullText, speed, highlightTag, generation, onComplete)
                    }
                    return
                }

                // Brief natural pause between sentences
                if (idx < sentences.lastIndex && activeGeneration == generation) {
                    delay(110L)
                }
            }

            if (synthFailed) {
                if (activeGeneration == generation) {
                    speakLiveFallback(fullText, speed, highlightTag, generation, onComplete)
                }
                return
            }

            if (activeLoop && activeGeneration == generation) {
                delay(280L)
            }
        } while (activeLoop && activeGeneration == generation)

        finishPlayback(generation, onComplete)
    }

    private suspend fun synthesizeAndAlignSentence(
        cacheDir: File,
        chunk: SentenceChunk,
        speed: Float,
        generation: Long,
        index: Int
    ): PreparedSentence? = withContext(Dispatchers.IO) {
        val tts = phoneTts ?: return@withContext null
        val outFile = File(cacheDir, "s_${generation}_$index.wav")
        val uid = "synth_${generation}_$index"
        val done = CompletableDeferred<Boolean>()
        pendingSyntheses[uid] = done

        val queued = synchronized(synthLock) {
            if (activeGeneration != generation) {
                pendingSyntheses.remove(uid)
                return@withContext null
            }
            try {
                tts.setPitch(1.0f)
                tts.setSpeechRate(speed)
                val params = Bundle()
                val res = tts.synthesizeToFile(chunk.text, params, outFile, uid)
                res == TextToSpeech.SUCCESS
            } catch (_: Exception) {
                false
            }
        }

        if (!queued) {
            pendingSyntheses.remove(uid)
            outFile.delete()
            return@withContext null
        }

        val ok = withTimeoutOrNull(SYNTH_TIMEOUT_MS) { done.await() } == true
        pendingSyntheses.remove(uid)
        if (!ok || !outFile.exists() || outFile.length() < 200L || activeGeneration != generation) {
            outFile.delete()
            return@withContext null
        }

        val wavBytes = try {
            outFile.readBytes()
        } catch (_: Exception) {
            outFile.delete()
            return@withContext null
        }

        val localWords = KoreanSpeechAligner.tokenizeWordsWithWeights(chunk.text)
        val localTimeline = KoreanSpeechAligner.analyzeWavPcmAndAlign(wavBytes, localWords)
        // Shift local character indices into full passage character offsets
        val globalTimeline = localTimeline.map {
            it.copy(
                startIndex = chunk.startOffset + it.startIndex,
                endIndex = chunk.startOffset + it.endIndex
            )
        }
        PreparedSentence(chunk, outFile, globalTimeline)
    }

    private suspend fun playPreparedSentenceWithExactSync(
        prepared: PreparedSentence,
        fullText: String,
        highlightTag: String,
        generation: Long
    ): Boolean {
        val completed = CompletableDeferred<Boolean>()
        var mp: MediaPlayer? = null

        val preparedOk = withContext(Dispatchers.Main) {
            if (activeGeneration != generation) return@withContext false
            try {
                val player = MediaPlayer().apply {
                    setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_MEDIA)
                            .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                            .build()
                    )
                    setDataSource(prepared.wavFile.absolutePath)
                    setOnCompletionListener {
                        if (!completed.isCompleted) completed.complete(true)
                    }
                    setOnErrorListener { _, _, _ ->
                        if (!completed.isCompleted) completed.complete(false)
                        true
                    }
                    prepare()
                    start()
                }
                mp = player
                currentMediaPlayer = player
                true
            } catch (_: Exception) {
                false
            }
        }

        if (!preparedOk || mp == null) {
            releaseMediaPlayer(mp)
            return false
        }

        var lastStart = -1
        var lastEnd = -1
        val timeline = prepared.timeline

        try {
            while (activeGeneration == generation && !completed.isCompleted) {
                val posMs = try {
                    mp?.currentPosition?.toLong() ?: 0L
                } catch (_: Exception) {
                    break
                }
                val active = KoreanSpeechAligner.findActiveWord(timeline, posMs)
                if (active != null && (active.startIndex != lastStart || active.endIndex != lastEnd)) {
                    lastStart = active.startIndex
                    lastEnd = active.endIndex
                    _wordHighlight.value = SpeechWordHighlight(
                        activeTag = highlightTag,
                        text = fullText,
                        startIndex = active.startIndex,
                        endIndex = active.endIndex,
                        isSpeaking = true
                    )
                }
                delay(HIGHLIGHT_POLL_MS)
            }
            return if (activeGeneration != generation) true else (completed.isCompleted && completed.await())
        } finally {
            releaseMediaPlayer(mp)
        }
    }

    private fun releaseMediaPlayer(mp: MediaPlayer?) {
        if (mp == null) return
        if (currentMediaPlayer === mp) {
            currentMediaPlayer = null
        }
        try {
            if (mp.isPlaying) mp.stop()
        } catch (_: Exception) {
        }
        try {
            mp.release()
        } catch (_: Exception) {
        }
    }

    private fun finishPlayback(generation: Long, onComplete: (() -> Unit)?) {
        if (activeGeneration != generation) return
        _uiState.update { it.copy(isSpeaking = false) }
        _wordHighlight.value = SpeechWordHighlight()
        if (onComplete != null) {
            scope.launch(Dispatchers.Main) {
                if (activeGeneration == generation) onComplete()
            }
        }
    }

    private fun speakLiveFallback(
        cleanText: String,
        speed: Float,
        highlightTag: String,
        generation: Long,
        onComplete: (() -> Unit)?
    ) {
        val tts = phoneTts
        if (!phoneTtsReady || tts == null || activeGeneration != generation) {
            if (activeGeneration == generation) {
                _uiState.update { it.copy(isSpeaking = false) }
                _wordHighlight.value = SpeechWordHighlight()
            }
            return
        }
        val uid = "live_${generation}_${System.nanoTime()}"
        liveUtteranceId = uid
        liveUtteranceText = cleanText
        liveUtteranceTag = highlightTag
        liveReceivedRangeStart = false
        liveOnComplete = onComplete
        fallbackHighlightJob?.cancel()

        try {
            tts.setPitch(1.0f)
            tts.setSpeechRate(speed)
            val result = tts.speak(cleanText, TextToSpeech.QUEUE_FLUSH, null, uid)
            if (result != TextToSpeech.SUCCESS) {
                _uiState.update { it.copy(isSpeaking = false) }
                _wordHighlight.value = SpeechWordHighlight()
            }
        } catch (_: Exception) {
            _uiState.update { it.copy(isSpeaking = false) }
            _wordHighlight.value = SpeechWordHighlight()
        }
    }

    private fun pruneOldWavFiles(cacheDir: File) {
        try {
            val files = cacheDir.listFiles() ?: return
            if (files.size > 16) {
                files.sortedBy { it.lastModified() }
                    .take(files.size - 8)
                    .forEach { it.delete() }
            }
        } catch (_: Exception) {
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

    private fun stopInternal(resetLoop: Boolean) {
        activeGeneration += 1L
        if (resetLoop) activeLoop = false
        liveUtteranceId = ""
        liveUtteranceText = ""
        liveUtteranceTag = ""
        liveOnComplete = null
        activePlaybackJob?.cancel()
        activePlaybackJob = null
        fallbackHighlightJob?.cancel()
        fallbackHighlightJob = null
        pendingSyntheses.values.forEach { it.complete(false) }
        pendingSyntheses.clear()
        releaseMediaPlayer(currentMediaPlayer)
        try {
            phoneTts?.stop()
        } catch (_: Exception) {
        }
        _uiState.update { it.copy(isSpeaking = false) }
        _wordHighlight.value = SpeechWordHighlight()
    }

    fun stopAudio() {
        stopInternal(resetLoop = true)
    }
}
