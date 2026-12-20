package com.example.util

import android.content.Context
import android.media.MediaPlayer
import android.media.MediaRecorder
import android.os.Build
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.io.File

data class ShadowingRecorderState(
    val isRecording: Boolean = false,
    val isPlaying: Boolean = false,
    val hasRecording: Boolean = false,
    val recordingDurationMs: Long = 0L,
    val playbackPositionMs: Long = 0L,
    val playbackDurationMs: Long = 0L,
    val amplitudeLevel: Float = 0f,
    val errorMessage: String? = null
)

/**
 * Self-contained voice recorder & player for Voice Shadowing Check.
 * Saves the temporary take inside context.cacheDir (zero storage permissions needed).
 */
class VoiceShadowingRecorder(context: Context) {

    private val appContext = context.applicationContext
    private val recordingFile = File(appContext.cacheDir, "voice_shadowing_take.m4a")
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    private var mediaRecorder: MediaRecorder? = null
    private var mediaPlayer: MediaPlayer? = null
    private var meterJob: Job? = null
    private var playbackJob: Job? = null
    private var recordingStartMs: Long = 0L

    private val _state = MutableStateFlow(
        ShadowingRecorderState(hasRecording = recordingFile.exists() && recordingFile.length() > 512L)
    )
    val state: StateFlow<ShadowingRecorderState> = _state.asStateFlow()

    fun startRecording(): Boolean {
        stopPlayback()
        KoreanVoiceRuntime.stopAudio()
        releaseRecorder()

        return try {
            if (recordingFile.exists()) recordingFile.delete()
            val recorder = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                MediaRecorder(appContext)
            } else {
                @Suppress("DEPRECATION")
                MediaRecorder()
            }
            recorder.apply {
                setAudioSource(MediaRecorder.AudioSource.MIC)
                setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
                setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
                setAudioSamplingRate(44100)
                setAudioEncodingBitRate(96000)
                setOutputFile(recordingFile.absolutePath)
                prepare()
                start()
            }
            mediaRecorder = recorder
            recordingStartMs = System.currentTimeMillis()
            _state.update {
                it.copy(
                    isRecording = true,
                    isPlaying = false,
                    recordingDurationMs = 0L,
                    playbackPositionMs = 0L,
                    amplitudeLevel = 0f,
                    errorMessage = null
                )
            }
            startMeterLoop()
            true
        } catch (e: Exception) {
            releaseRecorder()
            _state.update {
                it.copy(
                    isRecording = false,
                    amplitudeLevel = 0f,
                    errorMessage = "Could not start microphone. Please try again."
                )
            }
            false
        }
    }

    fun stopRecording() {
        meterJob?.cancel()
        meterJob = null
        val elapsed = (System.currentTimeMillis() - recordingStartMs).coerceAtLeast(0L)
        val recorder = mediaRecorder
        mediaRecorder = null
        if (recorder != null) {
            try {
                recorder.stop()
            } catch (_: Exception) {
                if (recordingFile.exists()) recordingFile.delete()
            } finally {
                try {
                    recorder.release()
                } catch (_: Exception) {
                }
            }
        }
        val valid = recordingFile.exists() && recordingFile.length() > 512L
        _state.update {
            it.copy(
                isRecording = false,
                hasRecording = valid,
                recordingDurationMs = if (valid) elapsed else 0L,
                playbackDurationMs = if (valid) elapsed else 0L,
                playbackPositionMs = 0L,
                amplitudeLevel = 0f
            )
        }
    }

    fun togglePlayback() {
        if (_state.value.isPlaying) {
            stopPlayback()
        } else {
            startPlayback()
        }
    }

    fun startPlayback() {
        if (_state.value.isRecording) stopRecording()
        if (!recordingFile.exists() || recordingFile.length() <= 512L) {
            _state.update { it.copy(hasRecording = false, errorMessage = "Record your voice first.") }
            return
        }
        KoreanVoiceRuntime.stopAudio()
        stopPlayback()

        try {
            val player = MediaPlayer().apply {
                setDataSource(recordingFile.absolutePath)
                setOnCompletionListener {
                    stopPlayback()
                }
                setOnErrorListener { _, _, _ ->
                    stopPlayback()
                    _state.update { it.copy(errorMessage = "Could not play your recording.") }
                    true
                }
                prepare()
                start()
            }
            mediaPlayer = player
            val duration = player.duration.toLong().coerceAtLeast(_state.value.recordingDurationMs)
            _state.update {
                it.copy(
                    isPlaying = true,
                    playbackPositionMs = 0L,
                    playbackDurationMs = duration,
                    errorMessage = null
                )
            }
            startPlaybackLoop()
        } catch (_: Exception) {
            stopPlayback()
            _state.update { it.copy(errorMessage = "Could not play your recording.") }
        }
    }

    fun stopPlayback() {
        playbackJob?.cancel()
        playbackJob = null
        val player = mediaPlayer
        mediaPlayer = null
        if (player != null) {
            try {
                if (player.isPlaying) player.stop()
            } catch (_: Exception) {
            }
            try {
                player.release()
            } catch (_: Exception) {
            }
        }
        _state.update { it.copy(isPlaying = false, playbackPositionMs = 0L) }
    }

    fun deleteRecording() {
        stopPlayback()
        if (_state.value.isRecording) stopRecording()
        if (recordingFile.exists()) recordingFile.delete()
        _state.update {
            it.copy(
                hasRecording = false,
                recordingDurationMs = 0L,
                playbackDurationMs = 0L,
                playbackPositionMs = 0L,
                amplitudeLevel = 0f,
                errorMessage = null
            )
        }
    }

    fun clearError() {
        _state.update { it.copy(errorMessage = null) }
    }

    fun release() {
        meterJob?.cancel()
        playbackJob?.cancel()
        releaseRecorder()
        stopPlayback()
    }

    private fun releaseRecorder() {
        val recorder = mediaRecorder
        mediaRecorder = null
        if (recorder != null) {
            try {
                recorder.reset()
            } catch (_: Exception) {
            }
            try {
                recorder.release()
            } catch (_: Exception) {
            }
        }
    }

    private fun startMeterLoop() {
        meterJob?.cancel()
        meterJob = scope.launch {
            while (isActive && mediaRecorder != null) {
                val amp = try {
                    (mediaRecorder?.maxAmplitude ?: 0).toFloat() / 24000f
                } catch (_: Exception) {
                    0f
                }.coerceIn(0f, 1f)
                val elapsed = (System.currentTimeMillis() - recordingStartMs).coerceAtLeast(0L)
                _state.update {
                    it.copy(
                        amplitudeLevel = amp,
                        recordingDurationMs = elapsed
                    )
                }
                delay(70L)
            }
        }
    }

    private fun startPlaybackLoop() {
        playbackJob?.cancel()
        playbackJob = scope.launch {
            while (isActive && mediaPlayer != null) {
                val pos = try {
                    mediaPlayer?.currentPosition?.toLong() ?: 0L
                } catch (_: Exception) {
                    0L
                }
                val dur = try {
                    mediaPlayer?.duration?.toLong() ?: _state.value.playbackDurationMs
                } catch (_: Exception) {
                    _state.value.playbackDurationMs
                }
                _state.update {
                    it.copy(
                        playbackPositionMs = pos.coerceAtLeast(0L),
                        playbackDurationMs = dur.coerceAtLeast(pos)
                    )
                }
                delay(60L)
            }
        }
    }
}
