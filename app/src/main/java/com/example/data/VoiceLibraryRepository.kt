package com.example.data

import android.content.Context
import java.io.File

/**
 * Persists phone TTS speaking speed preference (`0.50f`..`1.50f`)
 * and removes any leftover legacy offline voice model directories.
 */
class VoiceLibraryRepository(context: Context) {

    private val appContext = context.applicationContext
    private val prefs = appContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun getSpeakingSpeed(): Float =
        prefs.getFloat(KEY_SPEAKING_SPEED, 1.0f).coerceIn(MIN_SPEED, MAX_SPEED)

    fun setSpeakingSpeed(speed: Float) {
        prefs.edit().putFloat(KEY_SPEAKING_SPEED, speed.coerceIn(MIN_SPEED, MAX_SPEED)).apply()
    }

    fun cleanupLegacyVoiceDownloads() {
        val legacyDir = File(appContext.filesDir, "korean_voices")
        if (legacyDir.exists()) {
            legacyDir.deleteRecursively()
        }
    }

    companion object {
        private const val PREFS_NAME = "yaru_voice_library_prefs"
        private const val KEY_SPEAKING_SPEED = "speaking_speed"
        const val MIN_SPEED = 0.50f
        const val MAX_SPEED = 1.50f
    }
}
