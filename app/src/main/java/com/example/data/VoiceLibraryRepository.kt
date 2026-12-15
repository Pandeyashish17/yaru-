package com.example.data

import android.content.Context
import com.example.model.VoiceSourceMode
import com.example.util.KoreanTextNormalizer
import com.example.util.MeloOnnxEngine
import okhttp3.Call
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.File
import java.io.IOException
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicReference

/**
 * Manages storage and preferences for the single lightweight offline Korean female voice
 * (MeloTTS-Korean INT8, ~53 MB) inside `filesDir/korean_voices/melo_kr/`,
 * alongside Phone Default Voice fallback & speaking speed preferences.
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

    fun rootDir(): File {
        val dir = File(appContext.filesDir, "korean_voices")
        if (!dir.exists()) dir.mkdirs()
        return dir
    }

    fun modelDir(): File {
        val dir = File(rootDir(), "melo_kr")
        if (!dir.exists()) dir.mkdirs()
        return dir
    }

    /**
     * Removes any leftover files from the previous multi-voice (~185 MB) engine so storage stays small.
     */
    fun cleanupLegacyMultiVoiceAssets() {
        val root = rootDir()
        listOf("engine", "styles", "preview_cache", "preview_audio").forEach { name ->
            val dir = File(root, name)
            if (dir.exists()) {
                dir.deleteRecursively()
            }
        }
    }

    fun isModelDownloaded(): Boolean {
        val dir = modelDir()
        return MODEL_ASSETS.all { spec ->
            val f = File(dir, spec.fileName)
            f.exists() && f.length() >= spec.minValidBytes
        }
    }

    fun computeModelBytesOnDisk(): Long {
        val dir = modelDir()
        if (!dir.exists()) return 0L
        return dir.listFiles().orEmpty()
            .filter { it.isFile && !it.name.endsWith(".part") }
            .sumOf { it.length() }
    }

    fun getSourceMode(): VoiceSourceMode {
        val raw = prefs.getString(KEY_SOURCE_MODE, VoiceSourceMode.OFFLINE_FEMALE.name)
        return VoiceSourceMode.entries.firstOrNull { it.name == raw } ?: VoiceSourceMode.OFFLINE_FEMALE
    }

    fun setSourceMode(mode: VoiceSourceMode) {
        prefs.edit().putString(KEY_SOURCE_MODE, mode.name).apply()
    }

    fun getSpeakingSpeed(): Float = prefs.getFloat(KEY_SPEAKING_SPEED, 1.0f).coerceIn(0.50f, 1.50f)

    fun setSpeakingSpeed(speed: Float) {
        prefs.edit().putFloat(KEY_SPEAKING_SPEED, speed.coerceIn(0.50f, 1.50f)).apply()
    }

    fun isStartupPromptDismissed(): Boolean = prefs.getBoolean(KEY_STARTUP_PROMPT_DISMISSED, false)

    fun setStartupPromptDismissed(dismissed: Boolean) {
        prefs.edit().putBoolean(KEY_STARTUP_PROMPT_DISMISSED, dismissed).apply()
    }

    fun isSpeakerPromptHandled(): Boolean = prefs.getBoolean(KEY_SPEAKER_PROMPT_HANDLED, false)

    fun setSpeakerPromptHandled(handled: Boolean) {
        prefs.edit().putBoolean(KEY_SPEAKER_PROMPT_HANDLED, handled).apply()
    }

    fun cancelActiveDownload() {
        activeCallRef.getAndSet(null)?.cancel()
    }

    fun downloadOfflineFemaleModel(
        onProgress: (progress: Float, downloadedBytes: Long, totalBytes: Long) -> Unit
    ): Result<File> {
        cleanupLegacyMultiVoiceAssets()
        val dir = modelDir()
        val missingAssets = MODEL_ASSETS.filter { spec ->
            val f = File(dir, spec.fileName)
            !f.exists() || f.length() < spec.minValidBytes
        }

        val totalEstimated = MODEL_ASSETS.sumOf { it.estimatedBytes }
        var completedBytes = MODEL_ASSETS
            .filterNot { it in missingAssets }
            .sumOf { File(dir, it.fileName).length().coerceAtLeast(it.estimatedBytes) }

        return try {
            for (asset in missingAssets) {
                val dest = File(dir, asset.fileName)
                downloadSingleUrl(
                    url = asset.url,
                    destFile = dest,
                    minValidBytes = asset.minValidBytes
                ) { fileRead, fileTotal ->
                    val effectiveTotal = if (fileTotal > 0L) {
                        maxOf(totalEstimated, completedBytes + fileTotal)
                    } else {
                        totalEstimated
                    }
                    val overallRead = completedBytes + fileRead
                    val progress = (overallRead.toFloat() / effectiveTotal.toFloat()).coerceIn(0f, 0.99f)
                    onProgress(progress, overallRead, effectiveTotal)
                }

                // Validate JSON resources right after download
                if (asset.fileName == MeloOnnxEngine.CONFIG_FILE_NAME) {
                    KoreanTextNormalizer.parseMeloConfig(dest.readText())
                } else if (asset.fileName == MeloOnnxEngine.SYMBOLS_FILE_NAME) {
                    val parsed = KoreanTextNormalizer.parseMeloSymbols(dest.readText())
                    if (parsed.symbolToId.isEmpty()) {
                        dest.delete()
                        throw IOException("Downloaded symbols file was empty")
                    }
                }
                completedBytes += dest.length().coerceAtLeast(asset.estimatedBytes)
            }

            // Use the downloaded female voice model by default once saved
            setSourceMode(VoiceSourceMode.OFFLINE_FEMALE)
            setStartupPromptDismissed(true)
            setSpeakerPromptHandled(true)
            val actualTotal = computeModelBytesOnDisk().coerceAtLeast(totalEstimated)
            onProgress(1f, actualTotal, actualTotal)
            Result.success(dir)
        } catch (e: Exception) {
            Result.failure(e)
        }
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
                val body = response.body ?: throw IOException("Empty response for ${destFile.name}")
                val totalBytes = body.contentLength()
                val buffer = ByteArray(16 * 1024)
                var totalRead = 0L
                var lastEmit = 0L
                body.byteStream().use { input ->
                    tempFile.outputStream().use { output ->
                        while (true) {
                            val read = input.read(buffer)
                            if (read <= 0) break
                            output.write(buffer, 0, read)
                            totalRead += read
                            if (totalRead - lastEmit >= 64 * 1024L || (totalBytes > 0 && totalRead == totalBytes)) {
                                lastEmit = totalRead
                                onBytes(totalRead, totalBytes)
                            }
                        }
                        output.flush()
                    }
                }
                onBytes(totalRead, totalBytes)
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

    fun deleteOfflineModel() {
        cancelActiveDownload()
        modelDir().listFiles().orEmpty().forEach { it.delete() }
        cleanupLegacyMultiVoiceAssets()
        setSpeakerPromptHandled(false)
    }

    private data class ModelAssetSpec(
        val fileName: String,
        val url: String,
        val estimatedBytes: Long,
        val minValidBytes: Long
    )

    companion object {
        private const val PREFS_NAME = "yaru_voice_library_prefs"
        private const val KEY_SOURCE_MODE = "voice_source_mode"
        private const val KEY_SPEAKING_SPEED = "speaking_speed"
        private const val KEY_STARTUP_PROMPT_DISMISSED = "startup_voice_prompt_dismissed"
        private const val KEY_SPEAKER_PROMPT_HANDLED = "speaker_voice_prompt_handled"

        const val ESTIMATED_MODEL_BYTES = 53_513_000L
        private const val MELO_KR_BASE = "https://huggingface.co/gnyong/melotts-kr-onnx/resolve/main"

        private val MODEL_ASSETS = listOf(
            ModelAssetSpec(
                fileName = MeloOnnxEngine.CONFIG_FILE_NAME,
                url = "$MELO_KR_BASE/${MeloOnnxEngine.CONFIG_FILE_NAME}",
                estimatedBytes = 3_500L,
                minValidBytes = 100L
            ),
            ModelAssetSpec(
                fileName = MeloOnnxEngine.SYMBOLS_FILE_NAME,
                url = "$MELO_KR_BASE/${MeloOnnxEngine.SYMBOLS_FILE_NAME}",
                estimatedBytes = 9_600L,
                minValidBytes = 200L
            ),
            ModelAssetSpec(
                fileName = MeloOnnxEngine.MODEL_FILE_NAME,
                url = "$MELO_KR_BASE/${MeloOnnxEngine.MODEL_FILE_NAME}",
                estimatedBytes = 53_500_000L,
                minValidBytes = 20_000_000L
            )
        )
    }
}
