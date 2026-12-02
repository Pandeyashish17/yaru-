package com.example.data

import android.content.Context
import com.example.model.EngineStorageInfo
import com.example.model.KoreanVoiceProfile
import com.example.model.VoiceDownloadState
import com.example.model.VoiceDownloadStatus
import com.example.model.VoiceGender
import com.example.model.VoiceQualityMode
import com.example.model.VoiceStyleSource
import com.example.util.KoreanTextNormalizer
import okhttp3.Call
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.File
import java.io.IOException
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicReference

/**
 * Manages the catalog, local file storage inside `filesDir/korean_voices/`,
 * streaming OkHttp downloads with fallback mirrors & cancellation, and user voice preferences.
 * Completely independent of Android system TTS engines or OS voice settings.
 */
class VoiceLibraryRepository(context: Context) {

    private val appContext = context.applicationContext
    private val prefs = appContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    private val activeCallRef = AtomicReference<Call?>(null)

    private val httpClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(25, TimeUnit.SECONDS)
            .readTimeout(90, TimeUnit.SECONDS)
            .writeTimeout(30, TimeUnit.SECONDS)
            .followRedirects(true)
            .followSslRedirects(true)
            .build()
    }

    val voiceCatalog: List<KoreanVoiceProfile> = listOf(
        KoreanVoiceProfile(
            id = "kr_f1_minji",
            badgeCode = "F1",
            displayName = "Minji",
            koreanName = "민지",
            gender = VoiceGender.FEMALE,
            toneTag = "Warm",
            speakingStyle = "Friendly & Natural",
            description = "Warm everyday Korean voice ideal for daily phrases and dialogues.",
            samplePhraseKorean = "안녕하세요! 오늘도 한국어 공부를 함께 시작해 볼까요?",
            samplePhraseEnglish = "Hello! Shall we start studying Korean together today?",
            recommendedSpeed = 0.95f,
            styleSource = VoiceStyleSource.Direct("F1")
        ),
        KoreanVoiceProfile(
            id = "kr_f2_seoyeon",
            badgeCode = "F2",
            displayName = "Seo-yeon",
            koreanName = "서연",
            gender = VoiceGender.FEMALE,
            toneTag = "Calm",
            speakingStyle = "Gentle Tutor",
            description = "Soft, unhurried pronunciation great for grammar drills and beginners.",
            samplePhraseKorean = "천천히 듣고 따라 해 보세요. 발음이 아주 좋아요.",
            samplePhraseEnglish = "Listen slowly and repeat after me. Your pronunciation is great.",
            recommendedSpeed = 0.90f,
            styleSource = VoiceStyleSource.Direct("F2")
        ),
        KoreanVoiceProfile(
            id = "kr_f3_jiwoo",
            badgeCode = "F3",
            displayName = "Ji-woo",
            koreanName = "지우",
            gender = VoiceGender.FEMALE,
            toneTag = "Bright",
            speakingStyle = "Crisp & Energetic",
            description = "Lively, articulate voice suited for vocabulary and flashcards.",
            samplePhraseKorean = "새 단어를 하나씩 소리 내어 읽으면 훨씬 오래 기억할 수 있어요.",
            samplePhraseEnglish = "Reading new words aloud helps you remember them much longer.",
            recommendedSpeed = 1.0f,
            styleSource = VoiceStyleSource.Direct("F3")
        ),
        KoreanVoiceProfile(
            id = "kr_f4_haeun",
            badgeCode = "F4",
            displayName = "Ha-eun",
            koreanName = "하은",
            gender = VoiceGender.FEMALE,
            toneTag = "Clear",
            speakingStyle = "Broadcast Standard",
            description = "Clean Seoul intonation crafted for textbooks and listening practice.",
            samplePhraseKorean = "정확한 서울 억양으로 교과서 문장을 들려드릴게요.",
            samplePhraseEnglish = "I will read textbook sentences with clear Seoul intonation.",
            recommendedSpeed = 0.95f,
            styleSource = VoiceStyleSource.Direct("F4")
        ),
        KoreanVoiceProfile(
            id = "kr_f5_sujin",
            badgeCode = "F5",
            displayName = "Su-jin",
            koreanName = "수진",
            gender = VoiceGender.FEMALE,
            toneTag = "Expressive",
            speakingStyle = "Storyteller",
            description = "Rich expressive phrasing for dialogues, stories, and polite speech.",
            samplePhraseKorean = "한국에서는 상대방에 따라 높임말을 자연스럽게 사용해요.",
            samplePhraseEnglish = "In Korea, honorific speech is used naturally depending on who you speak with.",
            recommendedSpeed = 0.95f,
            styleSource = VoiceStyleSource.Direct("F5")
        ),
        KoreanVoiceProfile(
            id = "kr_f_yuna_blend",
            badgeCode = "F+",
            displayName = "Yu-na",
            koreanName = "유나",
            gender = VoiceGender.FEMALE,
            toneTag = "Soft & Clear",
            speakingStyle = "Polite Coach",
            description = "Balanced blend of calm rhythm and clear consonant articulation.",
            samplePhraseKorean = "받침 소리에 집중하면서 한 문장씩 연습해 봅시다.",
            samplePhraseEnglish = "Let's practice one sentence at a time while focusing on batchim sounds.",
            recommendedSpeed = 0.92f,
            styleSource = VoiceStyleSource.Blend("F2", "F4", 0.52f),
            styleSizeKb = 48
        ),
        KoreanVoiceProfile(
            id = "kr_m1_minjun",
            badgeCode = "M1",
            displayName = "Min-jun",
            koreanName = "민준",
            gender = VoiceGender.MALE,
            toneTag = "Balanced",
            speakingStyle = "Clear & Natural",
            description = "Natural everyday male Korean voice for general study and sentences.",
            samplePhraseKorean = "반갑습니다! 오늘 배울 표현은 일상생활에서 자주 쓰여요.",
            samplePhraseEnglish = "Nice to meet you! Today's expressions are used often in daily life.",
            recommendedSpeed = 0.95f,
            styleSource = VoiceStyleSource.Direct("M1")
        ),
        KoreanVoiceProfile(
            id = "kr_m2_dohyun",
            badgeCode = "M2",
            displayName = "Do-hyun",
            koreanName = "도현",
            gender = VoiceGender.MALE,
            toneTag = "Deep",
            speakingStyle = "Steady Narrator",
            description = "Deep, composed baritone ideal for grammar explanations and focus.",
            samplePhraseKorean = "문법의 핵심 구조를 이해하면 문장을 쉽게 만들 수 있습니다.",
            samplePhraseEnglish = "Once you understand grammar structure, making sentences becomes easy.",
            recommendedSpeed = 0.92f,
            styleSource = VoiceStyleSource.Direct("M2")
        ),
        KoreanVoiceProfile(
            id = "kr_m3_jihoon",
            badgeCode = "M3",
            displayName = "Ji-hoon",
            koreanName = "지훈",
            gender = VoiceGender.MALE,
            toneTag = "Casual",
            speakingStyle = "Conversational",
            description = "Relaxed conversational male voice for everyday expressions and chats.",
            samplePhraseKorean = "요즘 한국어 실력이 정말 많이 늘었네요! 계속 화이팅!",
            samplePhraseEnglish = "Your Korean has improved so much lately! Keep going!",
            recommendedSpeed = 1.0f,
            styleSource = VoiceStyleSource.Direct("M3")
        ),
        KoreanVoiceProfile(
            id = "kr_m4_junseo",
            badgeCode = "M4",
            displayName = "Jun-seo",
            koreanName = "준서",
            gender = VoiceGender.MALE,
            toneTag = "Crisp",
            speakingStyle = "News Announcer",
            description = "Formal, authoritative male delivery tailored for formal endings (-습니다).",
            samplePhraseKorean = "지금부터 제십과 핵심 어휘와 듣기 연습을 시작하겠습니다.",
            samplePhraseEnglish = "Now we will begin Chapter 10 key vocabulary and listening practice.",
            recommendedSpeed = 0.96f,
            styleSource = VoiceStyleSource.Direct("M4")
        ),
        KoreanVoiceProfile(
            id = "kr_m5_hyunwoo",
            badgeCode = "M5",
            displayName = "Hyun-woo",
            koreanName = "현우",
            gender = VoiceGender.MALE,
            toneTag = "Soft",
            speakingStyle = "Warm Companion",
            description = "Gentle, approachable male tone comfortable for longer study sessions.",
            samplePhraseKorean = "어려운 단어가 나와도 걱정하지 마세요. 같이 반복해 볼게요.",
            samplePhraseEnglish = "Don't worry if you meet difficult words. Let's repeat them together.",
            recommendedSpeed = 0.92f,
            styleSource = VoiceStyleSource.Direct("M5")
        ),
        KoreanVoiceProfile(
            id = "kr_m_taeoh_blend",
            badgeCode = "M+",
            displayName = "Tae-oh",
            koreanName = "태오",
            gender = VoiceGender.MALE,
            toneTag = "Studio",
            speakingStyle = "Guided Instructor",
            description = "Custom blend of deep tone and warm pacing for exam & book review.",
            samplePhraseKorean = "문맥 속에서 의미를 파악하면 한국어가 훨씬 쉬워집니다.",
            samplePhraseEnglish = "Understanding meaning in context makes Korean much easier.",
            recommendedSpeed = 0.94f,
            styleSource = VoiceStyleSource.Blend("M2", "M5", 0.55f),
            styleSizeKb = 48
        )
    )

    fun rootDir(): File {
        val dir = File(appContext.filesDir, "korean_voices")
        if (!dir.exists()) dir.mkdirs()
        return dir
    }

    fun engineDir(): File {
        val dir = File(rootDir(), "engine")
        if (!dir.exists()) dir.mkdirs()
        return dir
    }

    fun stylesDir(): File {
        val dir = File(rootDir(), "styles")
        if (!dir.exists()) dir.mkdirs()
        return dir
    }

    fun previewCacheDir(): File {
        val dir = File(rootDir(), "preview_cache")
        if (!dir.exists()) dir.mkdirs()
        return dir
    }

    fun previewAudioDir(): File {
        val dir = File(rootDir(), "preview_audio")
        if (!dir.exists()) dir.mkdirs()
        return dir
    }

    fun getVoiceStyleFile(voiceId: String): File = File(stylesDir(), "$voiceId.json")

    fun getPreviewStyleFile(voiceId: String): File = File(previewCacheDir(), "$voiceId.json")

    fun isEngineDownloaded(): Boolean {
        val dir = engineDir()
        return ENGINE_ASSETS.all { spec ->
            val f = File(dir, spec.fileName)
            f.exists() && f.length() >= spec.minValidBytes
        }
    }

    fun isVoiceDownloaded(voiceId: String): Boolean {
        val file = getVoiceStyleFile(voiceId)
        return isEngineDownloaded() && file.exists() && file.length() > 1024L
    }

    fun getDownloadedVoiceIds(): Set<String> {
        if (!isEngineDownloaded()) return emptySet()
        return voiceCatalog
            .filter { voice ->
                val f = getVoiceStyleFile(voice.id)
                f.exists() && f.length() > 1024L
            }
            .map { it.id }
            .toSet()
    }

    fun getActiveVoiceId(): String? {
        val saved = prefs.getString(KEY_ACTIVE_VOICE_ID, null)
        val downloaded = getDownloadedVoiceIds()
        if (saved != null && downloaded.contains(saved)) return saved
        return downloaded.firstOrNull()
    }

    fun setActiveVoiceId(voiceId: String?) {
        if (voiceId == null) {
            prefs.edit().remove(KEY_ACTIVE_VOICE_ID).apply()
        } else {
            prefs.edit().putString(KEY_ACTIVE_VOICE_ID, voiceId).apply()
        }
    }

    fun getSpeakingSpeed(): Float = prefs.getFloat(KEY_SPEAKING_SPEED, 0.95f).coerceIn(0.65f, 1.35f)

    fun setSpeakingSpeed(speed: Float) {
        prefs.edit().putFloat(KEY_SPEAKING_SPEED, speed.coerceIn(0.65f, 1.35f)).apply()
    }

    fun getQualityMode(): VoiceQualityMode {
        val saved = prefs.getString(KEY_QUALITY_MODE, VoiceQualityMode.FAST.name)
        return VoiceQualityMode.entries.firstOrNull { it.name == saved } ?: VoiceQualityMode.FAST
    }

    fun setQualityMode(mode: VoiceQualityMode) {
        prefs.edit().putString(KEY_QUALITY_MODE, mode.name).apply()
    }

    fun computeStorageInfo(): EngineStorageInfo {
        val engBytes = directorySizeBytes(engineDir())
        val styleFiles = stylesDir().listFiles().orEmpty().filter { it.isFile && !it.name.endsWith(".part") }
        val voicesBytes = styleFiles.sumOf { it.length() } +
            directorySizeBytes(previewCacheDir()) +
            directorySizeBytes(previewAudioDir())
        return EngineStorageInfo(
            isEngineDownloaded = isEngineDownloaded(),
            engineBytes = engBytes,
            voicesBytes = voicesBytes,
            downloadedVoiceCount = getDownloadedVoiceIds().size
        )
    }

    private fun directorySizeBytes(dir: File): Long {
        if (!dir.exists()) return 0L
        return dir.listFiles().orEmpty()
            .filter { it.isFile && !it.name.endsWith(".part") }
            .sumOf { it.length() }
    }

    fun cancelActiveDownload() {
        activeCallRef.getAndSet(null)?.cancel()
    }

    fun downloadVoiceAndEngineIfNeeded(
        voice: KoreanVoiceProfile,
        onProgress: (VoiceDownloadState) -> Unit
    ): Result<File> {
        val engDir = engineDir()
        val missingAssets = ENGINE_ASSETS.filter { spec ->
            val f = File(engDir, spec.fileName)
            !f.exists() || f.length() < spec.minValidBytes
        }

        val totalEstimatedBytes = missingAssets.sumOf { it.estimatedBytes } + (voice.styleSizeKb * 1024L)
        var completedBytesBeforeCurrent = 0L

        try {
            for ((idx, asset) in missingAssets.withIndex()) {
                val dest = File(engDir, asset.fileName)
                val stageText = "Downloading neural engine (${idx + 1}/${missingAssets.size})…"
                downloadWithMirrors(
                    urls = asset.urls,
                    destFile = dest,
                    minValidBytes = asset.minValidBytes
                ) { fileRead, fileTotal ->
                    val effectiveTotal = totalEstimatedBytes.coerceAtLeast(1L)
                    val overallRead = completedBytesBeforeCurrent + fileRead
                    val progress = (overallRead.toFloat() / effectiveTotal.toFloat()).coerceIn(0f, 0.97f)
                    onProgress(
                        VoiceDownloadState(
                            voiceId = voice.id,
                            status = VoiceDownloadStatus.DOWNLOADING,
                            progress = progress,
                            downloadedBytes = overallRead,
                            totalBytes = if (fileTotal > 0L) maxOf(effectiveTotal, completedBytesBeforeCurrent + fileTotal) else effectiveTotal,
                            currentStage = stageText
                        )
                    )
                }
                completedBytesBeforeCurrent += dest.length().coerceAtLeast(asset.estimatedBytes)
            }

            onProgress(
                VoiceDownloadState(
                    voiceId = voice.id,
                    status = VoiceDownloadStatus.DOWNLOADING,
                    progress = 0.98f,
                    downloadedBytes = completedBytesBeforeCurrent,
                    totalBytes = totalEstimatedBytes.coerceAtLeast(completedBytesBeforeCurrent),
                    currentStage = "Saving ${voice.displayName} offline…"
                )
            )

            val styleDest = getVoiceStyleFile(voice.id)
            materializeVoiceStyle(voice, styleDest)

            // Auto-select as active if user has no active downloaded voice yet
            if (getActiveVoiceId() == null) {
                setActiveVoiceId(voice.id)
            }

            onProgress(
                VoiceDownloadState(
                    voiceId = voice.id,
                    status = VoiceDownloadStatus.DOWNLOADED,
                    progress = 1f,
                    downloadedBytes = totalEstimatedBytes,
                    totalBytes = totalEstimatedBytes,
                    currentStage = "Ready offline"
                )
            )
            return Result.success(styleDest)
        } catch (e: Exception) {
            return Result.failure(e)
        }
    }

    /**
     * Resolves an offline style file ready for immediate synthesis:
     * - If permanently downloaded, returns `styles/<id>.json`.
     * - Otherwise, if shared engine is already installed, fetches into `preview_cache/<id>.json`.
     */
    fun fetchStyleForPreview(voice: KoreanVoiceProfile): Result<File> {
        val permanent = getVoiceStyleFile(voice.id)
        if (permanent.exists() && permanent.length() > 1024L) {
            return Result.success(permanent)
        }
        val cached = getPreviewStyleFile(voice.id)
        if (cached.exists() && cached.length() > 1024L) {
            return Result.success(cached)
        }
        return try {
            materializeVoiceStyle(voice, cached)
            Result.success(cached)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private fun materializeVoiceStyle(voice: KoreanVoiceProfile, destFile: File) {
        when (val src = voice.styleSource) {
            is VoiceStyleSource.Direct -> {
                val url = "$SUPERTONE_BASE/voice_styles/${src.styleCode}.json"
                downloadWithMirrors(listOf(url), destFile, minValidBytes = 1024L)
                // Validate JSON structure right away
                KoreanTextNormalizer.parseVoiceStyleJson(destFile.readText())
            }
            is VoiceStyleSource.Blend -> {
                val tmpA = File(previewCacheDir(), "${src.primaryStyleCode}_raw.json")
                val tmpB = File(previewCacheDir(), "${src.secondaryStyleCode}_raw.json")
                if (!tmpA.exists() || tmpA.length() < 1024L) {
                    downloadWithMirrors(
                        listOf("$SUPERTONE_BASE/voice_styles/${src.primaryStyleCode}.json"),
                        tmpA,
                        minValidBytes = 1024L
                    )
                }
                if (!tmpB.exists() || tmpB.length() < 1024L) {
                    downloadWithMirrors(
                        listOf("$SUPERTONE_BASE/voice_styles/${src.secondaryStyleCode}.json"),
                        tmpB,
                        minValidBytes = 1024L
                    )
                }
                val blendedJson = KoreanTextNormalizer.blendVoiceStyleJson(
                    primaryJson = tmpA.readText(),
                    secondaryJson = tmpB.readText(),
                    primaryWeight = src.primaryWeight
                )
                val part = File(destFile.parentFile, "${destFile.name}.part")
                part.writeText(blendedJson)
                if (destFile.exists()) destFile.delete()
                if (!part.renameTo(destFile)) {
                    part.copyTo(destFile, overwrite = true)
                    part.delete()
                }
            }
        }
    }

    private fun downloadWithMirrors(
        urls: List<String>,
        destFile: File,
        minValidBytes: Long,
        onBytes: (read: Long, total: Long) -> Unit = { _, _ -> }
    ) {
        var lastError: Exception? = null
        for (url in urls) {
            try {
                downloadSingleUrl(url, destFile, minValidBytes, onBytes)
                return
            } catch (e: Exception) {
                lastError = e
                // If user cancelled explicitly, stop trying mirrors immediately
                if (activeCallRef.get() == null && e.message?.contains("cancel", ignoreCase = true) == true) {
                    throw e
                }
            }
        }
        throw lastError ?: IOException("Failed to download ${destFile.name}")
    }

    private fun downloadSingleUrl(
        url: String,
        destFile: File,
        minValidBytes: Long,
        onBytes: (read: Long, total: Long) -> Unit
    ) {
        destFile.parentFile?.mkdirs()
        val tempFile = File(destFile.parentFile, "${destFile.name}.part")
        if (tempFile.exists()) tempFile.delete()

        val request = Request.Builder()
            .url(url)
            .header("User-Agent", "YaruKoreanStudy/1.0")
            .build()

        val call = httpClient.newCall(request)
        activeCallRef.set(call)
        try {
            call.execute().use { response ->
                if (!response.isSuccessful) {
                    throw IOException("HTTP ${response.code} downloading ${destFile.name}")
                }
                val body = response.body ?: throw IOException("Empty response body for ${destFile.name}")
                val totalBytes = body.contentLength()
                val buffer = ByteArray(16 * 1024)
                var totalRead = 0L
                body.byteStream().use { input ->
                    tempFile.outputStream().use { output ->
                        while (true) {
                            val read = input.read(buffer)
                            if (read <= 0) break
                            output.write(buffer, 0, read)
                            totalRead += read
                            onBytes(totalRead, totalBytes)
                        }
                        output.flush()
                    }
                }
            }

            if (!tempFile.exists() || tempFile.length() < minValidBytes) {
                tempFile.delete()
                throw IOException("Downloaded ${destFile.name} was incomplete")
            }
            if (destFile.exists()) destFile.delete()
            if (!tempFile.renameTo(destFile)) {
                tempFile.copyTo(destFile, overwrite = true)
                tempFile.delete()
            }
        } catch (e: Exception) {
            if (tempFile.exists()) tempFile.delete()
            throw e
        } finally {
            activeCallRef.compareAndSet(call, null)
        }
    }

    fun deleteVoice(voiceId: String): Boolean {
        val file = getVoiceStyleFile(voiceId)
        val deleted = !file.exists() || file.delete()
        if (getActiveVoiceId() == voiceId || prefs.getString(KEY_ACTIVE_VOICE_ID, null) == voiceId) {
            val next = getDownloadedVoiceIds().firstOrNull()
            setActiveVoiceId(next)
        }
        return deleted
    }

    fun clearPreviewCache() {
        previewCacheDir().listFiles().orEmpty().forEach { it.delete() }
        previewAudioDir().listFiles().orEmpty().forEach { it.delete() }
    }

    fun deleteAllOfflineAssets() {
        cancelActiveDownload()
        stylesDir().listFiles().orEmpty().forEach { it.delete() }
        previewCacheDir().listFiles().orEmpty().forEach { it.delete() }
        previewAudioDir().listFiles().orEmpty().forEach { it.delete() }
        engineDir().listFiles().orEmpty().forEach { it.delete() }
        setActiveVoiceId(null)
    }

    private data class EngineAssetSpec(
        val fileName: String,
        val urls: List<String>,
        val estimatedBytes: Long,
        val minValidBytes: Long
    )

    companion object {
        private const val PREFS_NAME = "yaru_voice_library_prefs"
        private const val KEY_ACTIVE_VOICE_ID = "active_voice_id"
        private const val KEY_SPEAKING_SPEED = "speaking_speed"
        private const val KEY_QUALITY_MODE = "quality_mode"

        private const val SUPERTONE_BASE = "https://huggingface.co/Supertone/supertonic-3/resolve/main"
        private const val INT8_BASE = "https://huggingface.co/robbiemed/supertonic-3-int8/resolve/main"

        private val ENGINE_ASSETS = listOf(
            EngineAssetSpec(
                fileName = "tts.json",
                urls = listOf("$SUPERTONE_BASE/onnx/tts.json"),
                estimatedBytes = 9_000L,
                minValidBytes = 100L
            ),
            EngineAssetSpec(
                fileName = "unicode_indexer.json",
                urls = listOf("$SUPERTONE_BASE/onnx/unicode_indexer.json"),
                estimatedBytes = 265_000L,
                minValidBytes = 10_000L
            ),
            EngineAssetSpec(
                fileName = "duration_predictor.onnx",
                urls = listOf("$SUPERTONE_BASE/onnx/duration_predictor.onnx"),
                estimatedBytes = 1_550_000L,
                minValidBytes = 200_000L
            ),
            EngineAssetSpec(
                fileName = "text_encoder.onnx",
                urls = listOf(
                    "$INT8_BASE/text_encoder.onnx",
                    "$INT8_BASE/onnx/text_encoder.onnx",
                    "$SUPERTONE_BASE/onnx/text_encoder.onnx"
                ),
                estimatedBytes = 16_500_000L,
                minValidBytes = 1_000_000L
            ),
            EngineAssetSpec(
                fileName = "vector_estimator.onnx",
                urls = listOf(
                    "$INT8_BASE/vector_estimator.onnx",
                    "$INT8_BASE/onnx/vector_estimator.onnx",
                    "$SUPERTONE_BASE/onnx/vector_estimator.onnx"
                ),
                estimatedBytes = 66_000_000L,
                minValidBytes = 5_000_000L
            ),
            EngineAssetSpec(
                fileName = "vocoder.onnx",
                urls = listOf("$SUPERTONE_BASE/onnx/vocoder.onnx"),
                estimatedBytes = 101_000_000L,
                minValidBytes = 10_000_000L
            )
        )
    }
}
