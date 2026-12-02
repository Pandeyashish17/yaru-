package com.example.util

import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.util.Log
import com.example.model.KoreanVoiceProfile
import com.example.model.VoiceStyleSource
import com.squareup.moshi.JsonReader
import com.squareup.moshi.JsonWriter
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import okhttp3.Call
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import okio.Buffer
import java.io.File
import java.io.IOException
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicReference
import kotlin.coroutines.resume

/**
 * Streams lightweight (~100 KB) Korean voice preview audio clips on-demand from the
 * public Supertonic Gradio Spaces so users can immediately preview any voice BEFORE
 * downloading the ~185 MB offline neural engine.
 */
class OnlineVoicePreviewClient {

    private val httpClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(20, TimeUnit.SECONDS)
            .readTimeout(45, TimeUnit.SECONDS)
            .writeTimeout(20, TimeUnit.SECONDS)
            .followRedirects(true)
            .followSslRedirects(true)
            .build()
    }

    private val activeCallRef = AtomicReference<Call?>(null)
    private val activePlayerRef = AtomicReference<MediaPlayer?>(null)

    fun stop() {
        activeCallRef.getAndSet(null)?.cancel()
        val player = activePlayerRef.getAndSet(null)
        if (player != null) {
            try {
                if (player.isPlaying) {
                    player.stop()
                }
            } catch (_: Exception) {
            } finally {
                try {
                    player.release()
                } catch (_: Exception) {
                }
            }
        }
    }

    suspend fun fetchPreviewAudioFile(
        voice: KoreanVoiceProfile,
        previewAudioDir: File
    ): Result<File> = withContext(Dispatchers.IO) {
        if (!previewAudioDir.exists()) previewAudioDir.mkdirs()
        val cachedFile = File(previewAudioDir, "${voice.id}_preview.wav")
        if (cachedFile.exists() && cachedFile.length() > 2048L) {
            return@withContext Result.success(cachedFile)
        }

        val voiceCode = when (val src = voice.styleSource) {
            is VoiceStyleSource.Direct -> src.styleCode
            is VoiceStyleSource.Blend -> src.primaryStyleCode
        }

        var lastError: Exception? = null
        for (spaceBase in SPACE_BASE_URLS) {
            try {
                val downloaded = tryFetchFromSpace(
                    spaceBase = spaceBase,
                    text = voice.samplePhraseKorean,
                    voiceCode = voiceCode,
                    speed = voice.recommendedSpeed,
                    destFile = cachedFile
                )
                return@withContext Result.success(downloaded)
            } catch (ce: CancellationException) {
                throw ce
            } catch (e: Exception) {
                Log.w(TAG, "Preview via $spaceBase failed: ${e.message}")
                lastError = e
            }
        }
        Result.failure(lastError ?: IOException("Preview unavailable right now"))
    }

    private fun tryFetchFromSpace(
        spaceBase: String,
        text: String,
        voiceCode: String,
        speed: Float,
        destFile: File
    ): File {
        val infoJson = httpGetString("$spaceBase/gradio_api/info")
        val endpoint = selectEndpointAndBuildPayload(
            infoJson = infoJson,
            text = text,
            voiceCode = voiceCode,
            language = "ko",
            speed = speed,
            steps = 6
        ) ?: throw IOException("Could not find TTS endpoint in $spaceBase")

        val postBody = endpoint.payloadJson.toRequestBody(JSON_MEDIA_TYPE)
        val postReq = Request.Builder()
            .url("$spaceBase/gradio_api/call/${endpoint.endpointName}")
            .post(postBody)
            .header("User-Agent", "YaruKoreanStudy/1.0")
            .build()

        val eventId = executeCall(postReq) { bodyStr ->
            parseEventId(bodyStr)
        } ?: throw IOException("Missing event_id from $spaceBase")

        val sseReq = Request.Builder()
            .url("$spaceBase/gradio_api/call/${endpoint.endpointName}/$eventId")
            .header("Accept", "text/event-stream")
            .header("User-Agent", "YaruKoreanStudy/1.0")
            .build()

        val audioUrl = executeSseForAudioUrl(sseReq, spaceBase)
            ?: throw IOException("No audio clip returned from $spaceBase")

        val tempFile = File(destFile.parentFile, "${destFile.name}.part")
        if (tempFile.exists()) tempFile.delete()

        val dlReq = Request.Builder()
            .url(audioUrl)
            .header("User-Agent", "YaruKoreanStudy/1.0")
            .build()
        val call = httpClient.newCall(dlReq)
        activeCallRef.set(call)
        try {
            call.execute().use { resp ->
                if (!resp.isSuccessful) {
                    throw IOException("HTTP ${resp.code} fetching preview clip")
                }
                val body = resp.body ?: throw IOException("Empty preview audio body")
                body.byteStream().use { input ->
                    tempFile.outputStream().use { output ->
                        input.copyTo(output)
                    }
                }
            }
            if (!tempFile.exists() || tempFile.length() < 2048L) {
                tempFile.delete()
                throw IOException("Preview clip was incomplete")
            }
            if (destFile.exists()) destFile.delete()
            if (!tempFile.renameTo(destFile)) {
                tempFile.copyTo(destFile, overwrite = true)
                tempFile.delete()
            }
            return destFile
        } finally {
            activeCallRef.compareAndSet(call, null)
            if (tempFile.exists()) tempFile.delete()
        }
    }

    private fun httpGetString(url: String): String {
        val req = Request.Builder()
            .url(url)
            .header("User-Agent", "YaruKoreanStudy/1.0")
            .build()
        return executeCall(req) { it }
    }

    private fun <T> executeCall(request: Request, transform: (String) -> T): T {
        val call = httpClient.newCall(request)
        activeCallRef.set(call)
        return try {
            call.execute().use { resp ->
                val str = resp.body?.string().orEmpty()
                if (!resp.isSuccessful) {
                    throw IOException("HTTP ${resp.code}: ${str.take(200)}")
                }
                transform(str)
            }
        } finally {
            activeCallRef.compareAndSet(call, null)
        }
    }

    private fun executeSseForAudioUrl(request: Request, spaceBase: String): String? {
        val call = httpClient.newCall(request)
        activeCallRef.set(call)
        return try {
            call.execute().use { resp ->
                if (!resp.isSuccessful) {
                    throw IOException("SSE HTTP ${resp.code}")
                }
                val source = resp.body?.source() ?: throw IOException("Empty SSE stream")
                var currentEvent = ""
                while (!source.exhausted()) {
                    val line = source.readUtf8Line() ?: break
                    when {
                        line.startsWith("event:") -> {
                            currentEvent = line.removePrefix("event:").trim()
                        }
                        line.startsWith("data:") -> {
                            val dataPayload = line.removePrefix("data:").trim()
                            if (currentEvent == "error") {
                                throw IOException("Preview server error: $dataPayload")
                            }
                            if (currentEvent == "complete") {
                                return extractAudioUrlFromCompleteData(dataPayload, spaceBase)
                            }
                        }
                    }
                }
                null
            }
        } finally {
            activeCallRef.compareAndSet(call, null)
        }
    }

    suspend fun playAudioFile(
        context: Context,
        audioFile: File,
        onStarted: () -> Unit,
        onFinished: () -> Unit
    ): Boolean {
        stop()
        if (!audioFile.exists() || audioFile.length() < 1024L) return false

        return suspendCancellableCoroutine { cont ->
            val player = MediaPlayer()
            activePlayerRef.set(player)
            var finishedSignaled = false

            fun cleanupAndFinish(success: Boolean) {
                if (!finishedSignaled) {
                    finishedSignaled = true
                    if (activePlayerRef.get() === player) {
                        activePlayerRef.set(null)
                    }
                    try {
                        player.release()
                    } catch (_: Exception) {
                    }
                    onFinished()
                    if (cont.isActive) {
                        cont.resume(success)
                    }
                }
            }

            cont.invokeOnCancellation {
                try {
                    if (player.isPlaying) player.stop()
                } catch (_: Exception) {
                }
                cleanupAndFinish(false)
            }

            try {
                player.setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                        .build()
                )
                player.setDataSource(audioFile.absolutePath)
                player.setOnPreparedListener { mp ->
                    if (activePlayerRef.get() !== mp) {
                        cleanupAndFinish(false)
                        return@setOnPreparedListener
                    }
                    onStarted()
                    mp.start()
                }
                player.setOnCompletionListener {
                    cleanupAndFinish(true)
                }
                player.setOnErrorListener { _, _, _ ->
                    cleanupAndFinish(false)
                    true
                }
                player.prepareAsync()
            } catch (e: Exception) {
                Log.e(TAG, "MediaPlayer failed for preview", e)
                cleanupAndFinish(false)
            }
        }
    }

    data class GradioEndpointCall(
        val endpointName: String,
        val payloadJson: String
    )

    internal data class GradioParamSpec(
        val name: String,
        val label: String,
        val pythonType: String,
        val defaultValue: Any?
    )

    companion object {
        private const val TAG = "OnlineVoicePreview"
        private val JSON_MEDIA_TYPE = "application/json; charset=utf-8".toMediaType()
        private val SPACE_BASE_URLS = listOf(
            "https://supertone-supertonic-3.hf.space",
            "https://supertone-supertonic-2.hf.space"
        )

        internal fun parseEventId(jsonString: String): String? {
            if (jsonString.isBlank()) return null
            return try {
                val reader = JsonReader.of(Buffer().writeUtf8(jsonString))
                reader.use { r ->
                    var eventId: String? = null
                    r.beginObject()
                    while (r.hasNext()) {
                        when (r.nextName()) {
                            "event_id" -> eventId = nextStringOrNull(r)
                            else -> r.skipValue()
                        }
                    }
                    r.endObject()
                    eventId
                }
            } catch (_: Exception) {
                null
            }
        }

        internal fun selectEndpointAndBuildPayload(
            infoJson: String,
            text: String,
            voiceCode: String,
            language: String,
            speed: Float,
            steps: Int
        ): GradioEndpointCall? {
            if (infoJson.isBlank()) return null
            val endpoints = mutableMapOf<String, List<GradioParamSpec>>()
            try {
                val reader = JsonReader.of(Buffer().writeUtf8(infoJson))
                reader.use { r ->
                    r.beginObject()
                    while (r.hasNext()) {
                        when (r.nextName()) {
                            "named_endpoints" -> {
                                r.beginObject()
                                while (r.hasNext()) {
                                    val epName = r.nextName().removePrefix("/")
                                    endpoints[epName] = readEndpointParams(r)
                                }
                                r.endObject()
                            }
                            else -> r.skipValue()
                        }
                    }
                    r.endObject()
                }
            } catch (e: Exception) {
                Log.w(TAG, "Failed to parse /gradio_api/info", e)
                return null
            }

            if (endpoints.isEmpty()) return null

            // Prefer synthesize/generate/predict endpoints or first endpoint taking text + voice
            val chosenEntry = endpoints.entries.firstOrNull { (name, params) ->
                val lower = name.lowercase()
                (lower.contains("synth") || lower.contains("tts") || lower.contains("gen") || lower == "predict") &&
                    params.any { isTextParam(it) }
            } ?: endpoints.entries.firstOrNull { (_, params) ->
                params.any { isTextParam(it) } && params.any { isVoiceParam(it) }
            } ?: endpoints.entries.firstOrNull { (_, params) ->
                params.any { isTextParam(it) }
            } ?: return null

            val values = chosenEntry.value.map { param ->
                val pName = param.name.lowercase()
                val pLabel = param.label.lowercase()
                when {
                    isTextParam(param) -> text
                    isVoiceParam(param) -> voiceCode
                    pName.contains("lang") || pLabel.contains("language") -> language
                    pName.contains("speed") || pLabel.contains("speed") || pName.contains("rate") -> speed.toDouble()
                    pName.contains("step") || pLabel.contains("step") -> steps
                    pName.contains("style_file") || pName.contains("custom_style") ||
                        param.pythonType.contains("filepath", ignoreCase = true) ||
                        param.pythonType.contains("FileData", ignoreCase = true) -> null
                    param.defaultValue != null -> param.defaultValue
                    param.pythonType.contains("bool", ignoreCase = true) -> false
                    param.pythonType.contains("int", ignoreCase = true) -> 0
                    param.pythonType.contains("float", ignoreCase = true) -> 1.0
                    else -> null
                }
            }

            val buf = Buffer()
            JsonWriter.of(buf).use { w ->
                w.beginObject()
                w.name("data")
                w.beginArray()
                values.forEach { v -> writeAnyValue(w, v) }
                w.endArray()
                w.endObject()
            }
            return GradioEndpointCall(chosenEntry.key, buf.readUtf8())
        }

        private fun isTextParam(param: GradioParamSpec): Boolean {
            val n = param.name.lowercase()
            val l = param.label.lowercase()
            return n == "text" || n.contains("input_text") || n.contains("prompt") || l.contains("text")
        }

        private fun isVoiceParam(param: GradioParamSpec): Boolean {
            val n = param.name.lowercase()
            val l = param.label.lowercase()
            return n.contains("voice") || n.contains("speaker") || l.contains("voice") || l.contains("speaker")
        }

        private fun readEndpointParams(r: JsonReader): List<GradioParamSpec> {
            val list = mutableListOf<GradioParamSpec>()
            r.beginObject()
            while (r.hasNext()) {
                when (r.nextName()) {
                    "parameters" -> {
                        r.beginArray()
                        while (r.hasNext()) {
                            list.add(readSingleParam(r))
                        }
                        r.endArray()
                    }
                    else -> r.skipValue()
                }
            }
            r.endObject()
            return list
        }

        private fun readSingleParam(r: JsonReader): GradioParamSpec {
            var name = ""
            var label = ""
            var pythonType = ""
            var defaultVal: Any? = null
            r.beginObject()
            while (r.hasNext()) {
                when (r.nextName()) {
                    "parameter_name" -> name = nextStringOrNull(r).orEmpty()
                    "label" -> label = nextStringOrNull(r).orEmpty()
                    "parameter_default" -> defaultVal = readAnyValue(r)
                    "python_type" -> {
                        if (r.peek() == JsonReader.Token.BEGIN_OBJECT) {
                            r.beginObject()
                            while (r.hasNext()) {
                                when (r.nextName()) {
                                    "type" -> pythonType = nextStringOrNull(r).orEmpty()
                                    else -> r.skipValue()
                                }
                            }
                            r.endObject()
                        } else {
                            r.skipValue()
                        }
                    }
                    else -> r.skipValue()
                }
            }
            r.endObject()
            return GradioParamSpec(name, label, pythonType, defaultVal)
        }

        private fun readAnyValue(r: JsonReader): Any? {
            return when (r.peek()) {
                JsonReader.Token.STRING -> r.nextString()
                JsonReader.Token.NUMBER -> {
                    val d = r.nextDouble()
                    if (d % 1.0 == 0.0 && d in Int.MIN_VALUE.toDouble()..Int.MAX_VALUE.toDouble()) {
                        d.toInt()
                    } else {
                        d
                    }
                }
                JsonReader.Token.BOOLEAN -> r.nextBoolean()
                JsonReader.Token.NULL -> {
                    r.nextNull<Any>()
                    null
                }
                else -> {
                    r.skipValue()
                    null
                }
            }
        }

        private fun writeAnyValue(w: JsonWriter, v: Any?) {
            when (v) {
                null -> w.nullValue()
                is String -> w.value(v)
                is Boolean -> w.value(v)
                is Int -> w.value(v.toLong())
                is Long -> w.value(v)
                is Float -> w.value(v.toDouble())
                is Double -> w.value(v)
                else -> w.value(v.toString())
            }
        }

        private fun nextStringOrNull(r: JsonReader): String? {
            return if (r.peek() == JsonReader.Token.NULL) {
                r.nextNull<String>()
                null
            } else {
                r.nextString()
            }
        }

        internal fun extractAudioUrlFromCompleteData(dataJson: String, spaceBase: String): String? {
            if (dataJson.isBlank()) return null
            val cleanBase = spaceBase.trimEnd('/')
            return try {
                val reader = JsonReader.of(Buffer().writeUtf8(dataJson))
                reader.use { r ->
                    if (r.peek() != JsonReader.Token.BEGIN_ARRAY) return null
                    r.beginArray()
                    while (r.hasNext()) {
                        val candidate = extractUrlFromElement(r, cleanBase)
                        if (candidate != null) return candidate
                    }
                    r.endArray()
                    null
                }
            } catch (_: Exception) {
                null
            }
        }

        private fun extractUrlFromElement(r: JsonReader, cleanBase: String): String? {
            return when (r.peek()) {
                JsonReader.Token.STRING -> {
                    val s = r.nextString()
                    if (s.endsWith(".wav", true) || s.endsWith(".mp3", true) || s.contains("/file=")) {
                        resolveUrl(s, cleanBase)
                    } else {
                        null
                    }
                }
                JsonReader.Token.BEGIN_OBJECT -> {
                    var url: String? = null
                    var path: String? = null
                    r.beginObject()
                    while (r.hasNext()) {
                        when (r.nextName()) {
                            "url" -> url = nextStringOrNull(r)
                            "path" -> path = nextStringOrNull(r)
                            else -> r.skipValue()
                        }
                    }
                    r.endObject()
                    when {
                        !url.isNullOrBlank() -> resolveUrl(url, cleanBase)
                        !path.isNullOrBlank() -> "$cleanBase/gradio_api/file=$path"
                        else -> null
                    }
                }
                else -> {
                    r.skipValue()
                    null
                }
            }
        }

        private fun resolveUrl(raw: String, cleanBase: String): String {
            return when {
                raw.startsWith("http://") || raw.startsWith("https://") -> raw
                raw.startsWith("/") -> "$cleanBase$raw"
                else -> "$cleanBase/gradio_api/file=$raw"
            }
        }
    }
}
