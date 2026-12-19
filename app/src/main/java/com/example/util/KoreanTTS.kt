package com.example.util

import android.content.Context

/**
 * Thin screen-friendly wrapper delegating Korean pronunciation requests to [KoreanVoiceRuntime]
 * using the device's built-in TTS voice and user-selected speaking speed.
 */
class KoreanTTS(context: Context) {
    private val appContext = context.applicationContext

    init {
        KoreanVoiceRuntime.init(appContext)
    }

    fun speak(text: String) {
        KoreanVoiceRuntime.speak(appContext, text)
    }

    fun speakAtSpeed(text: String, speed: Float) {
        KoreanVoiceRuntime.speakAtSpeed(appContext, text, speedOverride = speed)
    }

    fun shutdown() {
        KoreanVoiceRuntime.stopAudio()
    }
}
