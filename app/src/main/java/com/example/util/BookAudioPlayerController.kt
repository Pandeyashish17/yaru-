package com.example.util

import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.os.Build
import com.example.data.BookAudioRepository
import com.example.model.AudioPlayerUiState
import com.example.model.BookAudioTrack
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.io.FileInputStream

class BookAudioPlayerController(
    private val context: Context,
    private val scope: CoroutineScope
) {
    private val appContext = context.applicationContext

    private val _uiState = MutableStateFlow(AudioPlayerUiState())
    val uiState: StateFlow<AudioPlayerUiState> = _uiState.asStateFlow()

    private var mediaPlayer: MediaPlayer? = null
    private var progressJob: Job? = null
    private var activeRequestToken: Long = 0L

    fun playTrack(track: BookAudioTrack, chapterPlaylist: List<BookAudioTrack>) {
        val current = _uiState.value
        if (current.currentTrack?.trackNumber == track.trackNumber &&
            mediaPlayer != null &&
            !current.isBuffering &&
            current.errorMessage == null
        ) {
            togglePlayPause()
            return
        }

        val playlist = chapterPlaylist.ifEmpty { listOf(track) }
        val index = playlist.indexOfFirst { it.trackNumber == track.trackNumber }
            .let { if (it >= 0) it else 0 }

        startPlayback(track = track, playlist = playlist, index = index)
    }

    private fun startPlayback(
        track: BookAudioTrack,
        playlist: List<BookAudioTrack>,
        index: Int
    ) {
        val token = ++activeRequestToken
        stopProgressTicker()
        releaseMediaPlayerOnly()

        val localFile = BookAudioRepository.getLocalAudioFile(appContext, track)
        val isOffline = BookAudioRepository.isTrackDownloaded(appContext, track)

        _uiState.update {
            it.copy(
                currentTrack = track,
                playlist = playlist,
                currentIndex = index,
                isPlaying = false,
                isBuffering = true,
                isOfflinePlayback = isOffline,
                currentPositionMs = 0L,
                durationMs = 0L,
                errorMessage = null
            )
        }

        val player = MediaPlayer()
        mediaPlayer = player

        try {
            player.setAudioAttributes(
                AudioAttributes.Builder()
                    .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                    .setUsage(AudioAttributes.USAGE_MEDIA)
                    .build()
            )

            player.setOnPreparedListener { mp ->
                if (token != activeRequestToken) {
                    runCatching { mp.release() }
                    return@setOnPreparedListener
                }
                applySpeedSafely(mp, _uiState.value.playbackSpeed)
                val dur = mp.duration.toLong().coerceAtLeast(0L)
                mp.start()
                _uiState.update {
                    it.copy(
                        isPlaying = true,
                        isBuffering = false,
                        durationMs = dur,
                        currentPositionMs = 0L,
                        errorMessage = null
                    )
                }
                startProgressTicker(token)
            }

            player.setOnCompletionListener {
                if (token != activeRequestToken) return@setOnCompletionListener
                val state = _uiState.value
                if (state.isLooping) {
                    try {
                        player.seekTo(0)
                        applySpeedSafely(player, state.playbackSpeed)
                        player.start()
                        _uiState.update { it.copy(isPlaying = true, currentPositionMs = 0L) }
                    } catch (_: Exception) {
                        stopProgressTicker()
                        startPlayback(
                            track = state.playlist.getOrElse(state.currentIndex) { track },
                            playlist = state.playlist,
                            index = state.currentIndex.coerceAtLeast(0)
                        )
                    }
                    return@setOnCompletionListener
                }
                stopProgressTicker()
                if (state.hasNext) {
                    val nextIndex = state.currentIndex + 1
                    startPlayback(
                        track = state.playlist[nextIndex],
                        playlist = state.playlist,
                        index = nextIndex
                    )
                } else {
                    _uiState.update {
                        it.copy(
                            isPlaying = false,
                            currentPositionMs = it.durationMs
                        )
                    }
                }
            }

            player.setOnErrorListener { _, _, _ ->
                if (token != activeRequestToken) return@setOnErrorListener true
                stopProgressTicker()
                releaseMediaPlayerOnly()
                _uiState.update {
                    it.copy(
                        isPlaying = false,
                        isBuffering = false,
                        errorMessage = "Could not play audio. Check internet or download offline."
                    )
                }
                true
            }

            if (isOffline) {
                FileInputStream(localFile).use { fis ->
                    player.setDataSource(fis.fd)
                }
            } else {
                player.setDataSource(track.url)
            }
            player.prepareAsync()
        } catch (e: Exception) {
            e.printStackTrace()
            releaseMediaPlayerOnly()
            _uiState.update {
                it.copy(
                    isPlaying = false,
                    isBuffering = false,
                    errorMessage = "Playback failed: ${e.localizedMessage ?: "Unknown error"}"
                )
            }
        }
    }

    fun togglePlayPause() {
        val mp = mediaPlayer
        val state = _uiState.value
        val track = state.currentTrack ?: return

        if (state.errorMessage != null || mp == null) {
            startPlayback(track, state.playlist, state.currentIndex.coerceAtLeast(0))
            return
        }
        if (state.isBuffering) return

        try {
            if (mp.isPlaying) {
                mp.pause()
                stopProgressTicker()
                _uiState.update {
                    it.copy(
                        isPlaying = false,
                        currentPositionMs = mp.currentPosition.toLong().coerceAtLeast(0L)
                    )
                }
            } else {
                if (state.durationMs > 0L && state.currentPositionMs >= state.durationMs - 300L) {
                    mp.seekTo(0)
                }
                applySpeedSafely(mp, state.playbackSpeed)
                mp.start()
                _uiState.update { it.copy(isPlaying = true) }
                startProgressTicker(activeRequestToken)
            }
        } catch (e: Exception) {
            e.printStackTrace()
            startPlayback(track, state.playlist, state.currentIndex.coerceAtLeast(0))
        }
    }

    fun playNext() {
        val state = _uiState.value
        if (!state.hasNext) return
        val nextIndex = state.currentIndex + 1
        startPlayback(state.playlist[nextIndex], state.playlist, nextIndex)
    }

    fun playPrevious() {
        val state = _uiState.value
        if (state.currentPositionMs > 3000L && mediaPlayer != null && !state.isBuffering) {
            seekTo(0L)
            return
        }
        if (!state.hasPrevious) return
        val prevIndex = state.currentIndex - 1
        startPlayback(state.playlist[prevIndex], state.playlist, prevIndex)
    }

    fun toggleLoop() {
        _uiState.update { it.copy(isLooping = !it.isLooping) }
    }

    fun seekTo(positionMs: Long) {
        val mp = mediaPlayer ?: return
        val state = _uiState.value
        if (state.isBuffering) return
        val clamped = positionMs.coerceIn(0L, state.durationMs.coerceAtLeast(0L))
        try {
            mp.seekTo(clamped.toInt())
            _uiState.update { it.copy(currentPositionMs = clamped) }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun skipBy(deltaMs: Long) {
        val state = _uiState.value
        if (state.durationMs <= 0L || state.isBuffering) return
        seekTo(state.currentPositionMs + deltaMs)
    }

    fun setPlaybackSpeed(speed: Float) {
        val targetSpeed = speed.coerceIn(0.75f, 1.25f)
        _uiState.update { it.copy(playbackSpeed = targetSpeed) }
        val mp = mediaPlayer ?: return
        if (!_uiState.value.isBuffering) {
            applySpeedSafely(mp, targetSpeed)
        }
    }

    fun cyclePlaybackSpeed() {
        val current = _uiState.value.playbackSpeed
        val nextSpeed = when {
            current < 0.9f -> 1.0f
            current < 1.15f -> 1.25f
            else -> 0.75f
        }
        setPlaybackSpeed(nextSpeed)
    }

    fun stopAndDismiss() {
        activeRequestToken++
        stopProgressTicker()
        releaseMediaPlayerOnly()
        _uiState.value = AudioPlayerUiState(playbackSpeed = _uiState.value.playbackSpeed)
    }

    fun release() {
        stopAndDismiss()
    }

    private fun applySpeedSafely(mp: MediaPlayer, speed: Float) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            try {
                val wasPlaying = mp.isPlaying
                val params = mp.playbackParams
                params.speed = speed
                mp.playbackParams = params
                if (!wasPlaying && mp.isPlaying) {
                    mp.pause()
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    private fun startProgressTicker(token: Long) {
        stopProgressTicker()
        progressJob = scope.launch(Dispatchers.Main) {
            while (isActive && token == activeRequestToken) {
                val mp = mediaPlayer
                if (mp != null) {
                    try {
                        if (mp.isPlaying) {
                            val pos = mp.currentPosition.toLong().coerceAtLeast(0L)
                            val dur = mp.duration.toLong().coerceAtLeast(_uiState.value.durationMs)
                            _uiState.update {
                                it.copy(
                                    currentPositionMs = pos,
                                    durationMs = dur
                                )
                            }
                        }
                    } catch (_: IllegalStateException) {
                        break
                    }
                }
                delay(250L)
            }
        }
    }

    private fun stopProgressTicker() {
        progressJob?.cancel()
        progressJob = null
    }

    private fun releaseMediaPlayerOnly() {
        mediaPlayer?.let { mp ->
            runCatching {
                if (mp.isPlaying) mp.stop()
            }
            runCatching {
                mp.reset()
            }
            runCatching {
                mp.release()
            }
        }
        mediaPlayer = null
    }
}
