package com.example.util

import ai.onnxruntime.OnnxJavaType
import ai.onnxruntime.OnnxTensor
import ai.onnxruntime.OrtEnvironment
import ai.onnxruntime.OrtSession
import ai.onnxruntime.TensorInfo
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.util.Log
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import java.io.File
import java.nio.FloatBuffer
import java.nio.LongBuffer
import java.util.concurrent.atomic.AtomicLong
import kotlin.coroutines.coroutineContext
import kotlin.math.abs
import kotlin.math.max

/**
 * Pure in-app offline Korean female TTS engine powered by MeloTTS-Korean INT8 (~53 MB)
 * via ONNX Runtime + AudioTrack. Independent of phone TTS settings.
 */
class MeloOnnxEngine {

    private val engineMutex = Mutex()
    private val activePlaybackGen = AtomicLong(0L)

    @Volatile
    private var currentTrack: AudioTrack? = null

    private var env: OrtEnvironment? = null
    private var session: OrtSession? = null
    private var meloConfig: MeloModelConfig? = null
    private var meloSymbols: MeloSymbolsData? = null
    private var loadedDirPath: String? = null

    fun isLoaded(): Boolean = session != null && meloConfig != null && meloSymbols != null

    suspend fun unload() {
        stopPlayback()
        engineMutex.withLock {
            closeSessionLocked()
        }
    }

    fun stopPlayback() {
        activePlaybackGen.incrementAndGet()
        val track = currentTrack
        currentTrack = null
        if (track != null) {
            try {
                if (track.playState == AudioTrack.PLAYSTATE_PLAYING) {
                    track.pause()
                    track.flush()
                }
                track.stop()
            } catch (_: Exception) {
            } finally {
                try {
                    track.release()
                } catch (_: Exception) {
                }
            }
        }
    }

    private fun closeSessionLocked() {
        try {
            session?.close()
        } catch (_: Exception) {
        }
        session = null
        meloConfig = null
        meloSymbols = null
        loadedDirPath = null
    }

    suspend fun ensureLoaded(modelDir: File): Boolean = withContext(Dispatchers.IO) {
        engineMutex.withLock {
            val targetPath = modelDir.absolutePath
            if (isLoaded() && loadedDirPath == targetPath) {
                return@withContext true
            }
            closeSessionLocked()

            val modelFile = File(modelDir, MODEL_FILE_NAME)
            val configFile = File(modelDir, CONFIG_FILE_NAME)
            val symbolsFile = File(modelDir, SYMBOLS_FILE_NAME)
            if (!modelFile.exists() || !configFile.exists() || !symbolsFile.exists()) {
                return@withContext false
            }

            return@withContext try {
                val ortEnv = env ?: OrtEnvironment.getEnvironment().also { env = it }
                val threads = max(2, Runtime.getRuntime().availableProcessors() / 2).coerceAtMost(4)
                val opts = OrtSession.SessionOptions().apply {
                    setIntraOpNumThreads(threads)
                    setOptimizationLevel(OrtSession.SessionOptions.OptLevel.ALL_OPT)
                }
                meloConfig = KoreanTextNormalizer.parseMeloConfig(configFile.readText())
                meloSymbols = KoreanTextNormalizer.parseMeloSymbols(symbolsFile.readText())
                session = ortEnv.createSession(modelFile.absolutePath, opts)
                loadedDirPath = targetPath
                opts.close()
                true
            } catch (t: Throwable) {
                Log.e(TAG, "Failed to load MeloTTS-Korean ONNX model", t)
                closeSessionLocked()
                false
            }
        }
    }

    suspend fun speak(
        text: String,
        modelDir: File,
        speed: Float = 1.0f,
        onPlaybackStarted: () -> Unit = {},
        onPlaybackFinished: () -> Unit = {}
    ): Boolean = withContext(Dispatchers.IO) {
        stopPlayback()
        val generation = activePlaybackGen.incrementAndGet()

        val pcmAudio = try {
            synthesizeWaveform(
                text = text,
                modelDir = modelDir,
                speed = speed.coerceIn(0.5f, 1.5f),
                generation = generation
            )
        } catch (ce: CancellationException) {
            throw ce
        } catch (t: Throwable) {
            Log.e(TAG, "MeloTTS synthesis failed for '$text'", t)
            null
        }

        if (pcmAudio == null || pcmAudio.isEmpty() || activePlaybackGen.get() != generation) {
            return@withContext false
        }

        val sampleRate = meloConfig?.sampleRate ?: 44100
        return@withContext playFloatPcm(
            samples = pcmAudio,
            sampleRate = sampleRate,
            generation = generation,
            onStarted = onPlaybackStarted,
            onFinished = onPlaybackFinished
        )
    }

    private suspend fun synthesizeWaveform(
        text: String,
        modelDir: File,
        speed: Float,
        generation: Long
    ): FloatArray? {
        if (!ensureLoaded(modelDir)) return null
        coroutineContext.ensureActive()
        if (activePlaybackGen.get() != generation) return null

        val cfg = meloConfig ?: return null
        val symbols = meloSymbols ?: return null
        val chunks = KoreanTextNormalizer.chunkKoreanText(text, maxChunkLength = 80)
        if (chunks.isEmpty()) return null

        val silenceSamples = (cfg.sampleRate * 0.14f).toInt()
        val segments = ArrayList<FloatArray>(chunks.size)
        var totalSamples = 0

        for ((index, chunk) in chunks.withIndex()) {
            coroutineContext.ensureActive()
            if (activePlaybackGen.get() != generation) return null

            val encoded = KoreanTextNormalizer.encodeMeloKoreanChunk(chunk, symbols, cfg) ?: continue
            val pcm = synthesizeSingleChunk(encoded, speed) ?: continue
            if (pcm.isEmpty()) continue

            segments.add(pcm)
            totalSamples += pcm.size
            if (index < chunks.lastIndex) {
                totalSamples += silenceSamples
            }
        }

        if (segments.isEmpty() || totalSamples <= 0) return null
        val combined = FloatArray(totalSamples)
        var cursor = 0
        for ((idx, seg) in segments.withIndex()) {
            System.arraycopy(seg, 0, combined, cursor, seg.size)
            cursor += seg.size
            if (idx < segments.lastIndex) {
                cursor += silenceSamples
            }
        }
        return normalizePeakIfNeeded(combined)
    }

    private suspend fun synthesizeSingleChunk(
        encoded: MeloEncodedSequence,
        speed: Float
    ): FloatArray? = engineMutex.withLock {
        val ortEnv = env ?: return@withLock null
        val sess = session ?: return@withLock null
        val seqLen = encoded.phoneIds.size
        if (seqLen <= 0) return@withLock null

        val inputNames = sess.inputNames
        val tensorsToClose = ArrayList<OnnxTensor>(11)
        val inputs = LinkedHashMap<String, OnnxTensor>(11)

        try {
            fun addInput(name: String, creator: () -> OnnxTensor) {
                if (inputNames.contains(name)) {
                    val t = creator()
                    tensorsToClose.add(t)
                    inputs[name] = t
                }
            }

            addInput("x") {
                OnnxTensor.createTensor(
                    ortEnv,
                    LongBuffer.wrap(encoded.phoneIds),
                    longArrayOf(1L, seqLen.toLong())
                )
            }
            addInput("x_lengths") {
                createInt64TensorForInput(ortEnv, sess, "x_lengths", longArrayOf(seqLen.toLong()))
            }
            addInput("sid") {
                createInt64TensorForInput(ortEnv, sess, "sid", longArrayOf(0L))
            }
            addInput("tone") {
                OnnxTensor.createTensor(
                    ortEnv,
                    LongBuffer.wrap(encoded.toneIds),
                    longArrayOf(1L, seqLen.toLong())
                )
            }
            addInput("language") {
                OnnxTensor.createTensor(
                    ortEnv,
                    LongBuffer.wrap(encoded.languageIds),
                    longArrayOf(1L, seqLen.toLong())
                )
            }
            addInput("bert") {
                OnnxTensor.createTensor(
                    ortEnv,
                    FloatBuffer.wrap(FloatArray(1024 * seqLen)),
                    longArrayOf(1L, 1024L, seqLen.toLong())
                )
            }
            addInput("ja_bert") {
                OnnxTensor.createTensor(
                    ortEnv,
                    FloatBuffer.wrap(FloatArray(768 * seqLen)),
                    longArrayOf(1L, 768L, seqLen.toLong())
                )
            }
            addInput("noise_scale") {
                createScalarFloatTensor(ortEnv, sess, "noise_scale", 0.6f)
            }
            addInput("length_scale") {
                createScalarFloatTensor(ortEnv, sess, "length_scale", (1.0f / speed).coerceIn(0.6f, 2.0f))
            }
            addInput("noise_scale_w") {
                createScalarFloatTensor(ortEnv, sess, "noise_scale_w", 0.8f)
            }
            addInput("sdp_ratio") {
                createScalarFloatTensor(ortEnv, sess, "sdp_ratio", 0.2f)
            }

            sess.run(inputs).use { out ->
                val audioTensor = out[0] as? OnnxTensor ?: return@withLock null
                val buf = audioTensor.floatBuffer
                val samples = FloatArray(buf.remaining())
                buf.get(samples)
                return@withLock samples
            }
        } finally {
            tensorsToClose.forEach { t ->
                try {
                    t.close()
                } catch (_: Exception) {
                }
            }
        }
    }

    private fun createInt64TensorForInput(
        env: OrtEnvironment,
        session: OrtSession,
        name: String,
        values: LongArray
    ): OnnxTensor {
        val info = session.inputInfo[name]?.info as? TensorInfo
        val dims = if (info != null && info.shape.isEmpty()) longArrayOf() else longArrayOf(values.size.toLong())
        return if (info?.type == OnnxJavaType.INT32) {
            val ints = IntArray(values.size) { values[it].toInt() }
            OnnxTensor.createTensor(env, java.nio.IntBuffer.wrap(ints), dims)
        } else {
            OnnxTensor.createTensor(env, LongBuffer.wrap(values), dims)
        }
    }

    private fun createScalarFloatTensor(
        env: OrtEnvironment,
        session: OrtSession,
        name: String,
        value: Float
    ): OnnxTensor {
        val info = session.inputInfo[name]?.info as? TensorInfo
        val dims = if (info != null && info.shape.isEmpty()) longArrayOf() else longArrayOf(1L)
        return OnnxTensor.createTensor(env, FloatBuffer.wrap(floatArrayOf(value)), dims)
    }

    private fun normalizePeakIfNeeded(samples: FloatArray): FloatArray {
        var peak = 0f
        for (s in samples) {
            val a = abs(s)
            if (a > peak) peak = a
        }
        if (peak > 0.98f && peak > 0f) {
            val scale = 0.95f / peak
            for (i in samples.indices) {
                samples[i] *= scale
            }
        }
        return samples
    }

    private suspend fun playFloatPcm(
        samples: FloatArray,
        sampleRate: Int,
        generation: Long,
        onStarted: () -> Unit,
        onFinished: () -> Unit
    ): Boolean {
        if (activePlaybackGen.get() != generation) return false
        val minBuf = AudioTrack.getMinBufferSize(
            sampleRate,
            AudioFormat.CHANNEL_OUT_MONO,
            AudioFormat.ENCODING_PCM_FLOAT
        ).coerceAtLeast(8192)

        val audioTrack = AudioTrack.Builder()
            .setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_MEDIA)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                    .build()
            )
            .setAudioFormat(
                AudioFormat.Builder()
                    .setSampleRate(sampleRate)
                    .setEncoding(AudioFormat.ENCODING_PCM_FLOAT)
                    .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                    .build()
            )
            .setBufferSizeInBytes(minBuf * 2)
            .setTransferMode(AudioTrack.MODE_STREAM)
            .build()

        currentTrack = audioTrack
        return try {
            audioTrack.play()
            onStarted()
            var offset = 0
            val chunkFloats = 2048
            while (offset < samples.size && activePlaybackGen.get() == generation) {
                coroutineContext.ensureActive()
                val toWrite = (samples.size - offset).coerceAtMost(chunkFloats)
                val written = audioTrack.write(samples, offset, toWrite, AudioTrack.WRITE_BLOCKING)
                if (written < 0) break
                offset += written
            }
            if (activePlaybackGen.get() == generation) {
                val tailWaitMs = ((samples.size.toLong() * 1000L) / sampleRate).coerceIn(100L, 450L)
                kotlinx.coroutines.delay(tailWaitMs.coerceAtMost(220L))
            }
            true
        } catch (ce: CancellationException) {
            throw ce
        } catch (t: Throwable) {
            Log.e(TAG, "AudioTrack playback failed", t)
            false
        } finally {
            if (currentTrack === audioTrack) {
                currentTrack = null
            }
            try {
                audioTrack.stop()
            } catch (_: Exception) {
            }
            try {
                audioTrack.release()
            } catch (_: Exception) {
            }
            onFinished()
        }
    }

    companion object {
        private const val TAG = "MeloOnnxEngine"
        const val MODEL_FILE_NAME = "melotts_kr_int8.onnx"
        const val CONFIG_FILE_NAME = "melotts_kr_config.json"
        const val SYMBOLS_FILE_NAME = "symbols.json"
    }
}
