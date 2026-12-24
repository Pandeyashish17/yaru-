package com.example.model

data class BookAudioTrack(
    val chapterNumber: Int,
    val trackNumber: Int,
    val title: String,
    val url: String
)

data class AudioPlayerUiState(
    val currentTrack: BookAudioTrack? = null,
    val playlist: List<BookAudioTrack> = emptyList(),
    val currentIndex: Int = -1,
    val isPlaying: Boolean = false,
    val isBuffering: Boolean = false,
    val isOfflinePlayback: Boolean = false,
    val currentPositionMs: Long = 0L,
    val durationMs: Long = 0L,
    val playbackSpeed: Float = 1.0f,
    val isLooping: Boolean = false,
    val errorMessage: String? = null
) {
    val hasPrevious: Boolean
        get() = currentIndex > 0

    val hasNext: Boolean
        get() = currentIndex >= 0 && currentIndex < playlist.lastIndex
}
