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
import java.util.Random
import java.util.concurrent.atomic.AtomicLong
import kotlin.coroutines.coroutineContext
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.ln
import kotlin.math.max
import kotlin.math.sqrt

/**
 * Pure in-app neural Korean TTS synthesis engine backed by ONNX Runtime and AudioTrack.
 * Runs 100% offline against files stored inside `filesDir/korean_voices/`, with zero
 * dependency on device TTS engines or Android system voice settings.
 */
class SupertonicOnnxEngine {

    private val engineMutex = Mutex()
    private val activePlaybackGen = AtomicLong(0L)

    @Volatile
    private var currentTrack: AudioTrack? = null

    private var env: OrtEnvironment? = null
    private var dpSession: OrtSession? = null
    private var encoderSession: OrtSession? = null
    private var vectorSession: OrtSession? = null
    private var vocoderSession: OrtSession? = null
    private var ttsConfig: TtsModelConfig? = null
    private var unicodeIndexer: IntArray? = null
    private var loadedEnginePath: String? = null

    private val random = Random()

    fun isLoaded(): Boolean =
        dpSession != null && encoderSession != null && vectorSession != null && vocoderSession != null

    suspend fun unload() {
        stopPlayback()
        engineMutex.withLock {
            closeSessionsLocked()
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

    private fun closeSessionsLocked() {
        try {
            dpSession?.close()
            encoderSession?.close()
            vectorSession?.close()
            vocoderSession?.close()
        } catch (_: Exception) {
        }
        dpSession = null
        encoderSession = null
        vectorSession = null
        vocoderSession = null
        ttsConfig = null
        unicodeIndexer = null
        loadedEnginePath = null
    }

    suspend fun ensureLoaded(engineDir: File): Boolean = withContext(Dispatchers.IO) {
        engineMutex.withLock {
            val targetPath = engineDir.absolutePath
            if (isLoaded() && loadedEnginePath == targetPath) {
                return@withContext true
            }
            closeSessionsLocked()
            val configFile = File(engineDir, "tts.json")
            val indexerFile = File(engineDir, "unicode_indexer.json")
            val dpFile = File(engineDir, "duration_predictor.onnx")
            val encFile = File(engineDir, "text_encoder.onnx")
            val vecFile = File(engineDir, "vector_estimator.onnx")
            val vocFile = File(engineDir, "vocoder.onnx")

            if (!configFile.exists() || !indexerFile.exists() ||
                !dpFile.exists() || !encFile.exists() ||
                !vecFile.exists() || !vocFile.exists()
            ) {
                return@withContext false
            }

            return@withContext try {
                val ortEnv = env ?: OrtEnvironment.getEnvironment().also { env = it }
                val threads = max(2, Runtime.getRuntime().availableProcessors() / 2).coerceAtMost(4)
                val opts = OrtSession.SessionOptions().apply {
                    setIntraOpNumThreads(threads)
                    setOptimizationLevel(OrtSession.SessionOptions.OptLevel.ALL_OPT)
                }
                ttsConfig = KoreanTextNormalizer.parseTtsConfig(configFile.readText())
                unicodeIndexer = KoreanTextNormalizer.parseUnicodeIndexer(indexerFile.readText())
                dpSession = ortEnv.createSession(dpFile.absolutePath, opts)
                encoderSession = ortEnv.createSession(encFile.absolutePath, opts)
                vectorSession = ortEnv.createSession(vecFile.absolutePath, opts)
                vocoderSession = ortEnv.createSession(vocFile.absolutePath, opts)
                loadedEnginePath = targetPath
                opts.close()
                true
            } catch (t: Throwable) {
                Log.e(TAG, "Failed to load Supertonic ONNX sessions", t)
                closeSessionsLocked()
                false
            }
        }
    }

    suspend fun speak(
        text: String,
        engineDir: File,
        styleFile: File,
        speed: Float = 0.95f,
        steps: Int = 5,
        onPlaybackStarted: () -> Unit = {},
        onPlaybackFinished: () -> Unit = {}
    ): Boolean = withContext(Dispatchers.IO) {
        stopPlayback()
        val generation = activePlaybackGen.incrementAndGet()

        val pcmAudio = try {
            synthesizeWaveform(
                text = text,
                engineDir = engineDir,
                styleFile = styleFile,
                speed = speed.coerceIn(0.65f, 1.35f),
                steps = steps.coerceIn(2, 12),
                generation = generation
            )
        } catch (ce: CancellationException) {
            throw ce
        } catch (t: Throwable) {
            Log.e(TAG, "Neural synthesis failed for '$text'", t)
            null
        }

        if (pcmAudio == null || pcmAudio.isEmpty() || activePlaybackGen.get() != generation) {
            return@withContext false
        }

        val sampleRate = ttsConfig?.sampleRate ?: 44100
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
        engineDir: File,
        styleFile: File,
        speed: Float,
        steps: Int,
        generation: Long
    ): FloatArray? {
        if (!styleFile.exists()) return null
        if (!ensureLoaded(engineDir)) return null
        coroutineContext.ensureActive()
        if (activePlaybackGen.get() != generation) return null

        val styleTensors = KoreanTextNormalizer.parseVoiceStyleJson(styleFile.readText())
        val chunks = KoreanTextNormalizer.chunkKoreanText(text)
        if (chunks.isEmpty()) return null

        val cfg = ttsConfig ?: return null
        val indexer = unicodeIndexer ?: return null
        val silenceSamples = (cfg.sampleRate * 0.18f).toInt()
        val segments = ArrayList<FloatArray>(chunks.size)
        var totalSamples = 0

        for ((index, chunk) in chunks.withIndex()) {
            coroutineContext.ensureActive()
            if (activePlaybackGen.get() != generation) return null
            val tokenIds = KoreanTextNormalizer.encodeTextToIds(chunk, indexer)
            if (tokenIds.isEmpty()) continue

            val pcm = synthesizeSingleChunk(
                tokenIds = tokenIds,
                styleTensors = styleTensors,
                cfg = cfg,
                speed = speed,
                totalSteps = steps
            ) ?: continue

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
        tokenIds: LongArray,
        styleTensors: VoiceStyleTensors,
        cfg: TtsModelConfig,
        speed: Float,
        totalSteps: Int
    ): FloatArray? = engineMutex.withLock {
        val ortEnv = env ?: return@withLock null
        val dp = dpSession ?: return@withLock null
        val enc = encoderSession ?: return@withLock null
        val vec = vectorSession ?: return@withLock null
        val voc = vocoderSession ?: return@withLock null

        val seqLen = tokenIds.size
        val textMaskData = FloatArray(seqLen) { 1.0f }

        var textIdsTensor: OnnxTensor? = null
        var textMaskTensor: OnnxTensor? = null
        var styleDpTensor: OnnxTensor? = null
        var styleTtlTensor: OnnxTensor? = null
        var textEmbTensor: OnnxTensor? = null
        var latentMaskTensor: OnnxTensor? = null
        var totalStepTensor: OnnxTensor? = null
        var currentLatentTensor: OnnxTensor? = null

        try {
            textIdsTensor = OnnxTensor.createTensor(
                ortEnv,
                LongBuffer.wrap(tokenIds),
                longArrayOf(1L, seqLen.toLong())
            )
            textMaskTensor = OnnxTensor.createTensor(
                ortEnv,
                FloatBuffer.wrap(textMaskData),
                longArrayOf(1L, 1L, seqLen.toLong())
            )
            styleDpTensor = createStyleTensor(ortEnv, dp, "style_dp", styleTensors.styleDp)
            styleTtlTensor = createStyleTensor(ortEnv, enc, "style_ttl", styleTensors.styleTtl)

            // Step 1: Duration prediction
            val rawDurationSec: Float = dp.run(
                mapOf(
                    "text_ids" to textIdsTensor,
                    "style_dp" to styleDpTensor,
                    "text_mask" to textMaskTensor
                )
            ).use { dpOut ->
                val tensor = dpOut[0] as OnnxTensor
                val buf = tensor.floatBuffer
                if (buf.remaining() > 0) buf.get(0) else 1.0f
            }
            val adjustedDurationSec = (rawDurationSec / speed).coerceIn(0.18f, 30.0f)

            // Step 2: Text encoder
            val encOut = enc.run(
                mapOf(
                    "text_ids" to textIdsTensor,
                    "style_ttl" to styleTtlTensor,
                    "text_mask" to textMaskTensor
                )
            )
            val encTensor = encOut[0] as OnnxTensor
            val encShape = (encTensor.info as TensorInfo).shape
            val encFloats = extractFloatArray(encTensor)
            encOut.close()
            textEmbTensor = OnnxTensor.createTensor(ortEnv, FloatBuffer.wrap(encFloats), encShape)

            // Step 3: Latent noise initialization
            val wavLen = (adjustedDurationSec * cfg.sampleRate).toLong().coerceAtLeast(1L)
            val latentLen = KoreanTextNormalizer.computeLatentLength(wavLen, cfg)
            val latentDimFull = (cfg.latentDim * cfg.chunkCompressFactor).coerceAtLeast(1)

            val noisyLatentData = FloatArray(latentDimFull * latentLen) {
                nextGaussian().toFloat()
            }
            val latentShape = longArrayOf(1L, latentDimFull.toLong(), latentLen.toLong())
            val latentMaskData = FloatArray(latentLen) { 1.0f }

            currentLatentTensor = OnnxTensor.createTensor(
                ortEnv,
                FloatBuffer.wrap(noisyLatentData),
                latentShape
            )
            latentMaskTensor = OnnxTensor.createTensor(
                ortEnv,
                FloatBuffer.wrap(latentMaskData),
                longArrayOf(1L, 1L, latentLen.toLong())
            )
            val vecStyleTtlTensor = createStyleTensor(ortEnv, vec, "style_ttl", styleTensors.styleTtl)
            totalStepTensor = createStepScalarTensor(ortEnv, vec, "total_step", totalSteps)

            // Step 4: Flow-matching denoising loop
            try {
                for (stepIdx in 0 until totalSteps) {
                    val curStepTensor = createStepScalarTensor(ortEnv, vec, "current_step", stepIdx)
                    val vecOut = vec.run(
                        mapOf(
                            "noisy_latent" to currentLatentTensor!!,
                            "text_emb" to textEmbTensor,
                            "style_ttl" to vecStyleTtlTensor,
                            "latent_mask" to latentMaskTensor,
                            "text_mask" to textMaskTensor,
                            "current_step" to curStepTensor,
                            "total_step" to totalStepTensor
                        )
                    )
                    val nextTensor = vecOut[0] as OnnxTensor
                    val nextShape = (nextTensor.info as TensorInfo).shape
                    val nextFloats = extractFloatArray(nextTensor)
                    vecOut.close()
                    curStepTensor.close()
                    currentLatentTensor.close()
                    currentLatentTensor = OnnxTensor.createTensor(
                        ortEnv,
                        FloatBuffer.wrap(nextFloats),
                        nextShape
                    )
                }
            } finally {
                vecStyleTtlTensor.close()
            }

            // Step 5: Vocoder -> PCM audio
            val vocInputName = voc.inputNames.firstOrNull() ?: "latent"
            val pcmFloats = voc.run(mapOf(vocInputName to currentLatentTensor!!)).use { vocOut ->
                val wavTensor = vocOut[0] as OnnxTensor
                extractFloatArray(wavTensor)
            }

            val trimCount = wavLen.toInt().coerceIn(1, pcmFloats.size)
            return@withLock if (trimCount == pcmFloats.size) pcmFloats else pcmFloats.copyOf(trimCount)
        } finally {
            currentLatentTensor?.close()
            totalStepTensor?.close()
            latentMaskTensor?.close()
            textEmbTensor?.close()
            styleTtlTensor?.close()
            styleDpTensor?.close()
            textMaskTensor?.close()
            textIdsTensor?.close()
        }
    }

    private fun createStyleTensor(
        env: OrtEnvironment,
        session: OrtSession,
        inputName: String,
        parsed: ParsedStyleTensor
    ): OnnxTensor {
        val expectedShape = (session.inputInfo[inputName]?.info as? TensorInfo)?.shape
        val dims = if (expectedShape != null && expectedShape.size == 2 && parsed.dims.size == 3) {
            longArrayOf(parsed.dims[1], parsed.dims[2])
        } else {
            parsed.dims
        }
        return OnnxTensor.createTensor(env, FloatBuffer.wrap(parsed.data), dims)
    }

    private fun createStepScalarTensor(
        env: OrtEnvironment,
        session: OrtSession,
        inputName: String,
        value: Int
    ): OnnxTensor {
        val tensorInfo = session.inputInfo[inputName]?.info as? TensorInfo
        val javaType = tensorInfo?.type ?: OnnxJavaType.FLOAT
        val dims = if (tensorInfo != null && tensorInfo.shape.isEmpty()) longArrayOf() else longArrayOf(1L)
        return if (javaType == OnnxJavaType.INT64) {
            OnnxTensor.createTensor(env, LongBuffer.wrap(longArrayOf(value.toLong())), dims)
        } else {
            OnnxTensor.createTensor(env, FloatBuffer.wrap(floatArrayOf(value.toFloat())), dims)
        }
    }

    private fun extractFloatArray(tensor: OnnxTensor): FloatArray {
        val buf = tensor.floatBuffer
        val arr = FloatArray(buf.remaining())
        buf.get(arr)
        return arr
    }

    private fun nextGaussian(): Double {
        var u1: Double
        do {
            u1 = random.nextDouble()
        } while (u1 <= 1e-12)
        val u2 = random.nextDouble()
        return sqrt(-2.0 * ln(u1)) * cos(2.0 * Math.PI * u2)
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
            // Allow buffered samples to finish gently if still same generation
            if (activePlaybackGen.get() == generation) {
                val tailWaitMs = ((samples.size.toLong() * 1000L) / sampleRate).coerceIn(120L, 650L)
                kotlinx.coroutines.delay(tailWaitMs.coerceAtMost(240L))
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
        private const val TAG = "SupertonicOnnxEngine"
    }
}
