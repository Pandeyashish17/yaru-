package com.example.util

import android.content.Context

/**
 * Thin screen-friendly wrapper delegating all pronunciation requests to [KoreanVoiceRuntime].
 * Automatically uses the active offline neural Korean voice saved inside the app whenever downloaded.
 */
class KoreanTTS(context: Context) {
    private val appContext = context.applicationContext

    init {
        KoreanVoiceRuntime.init(appContext)
    }

    fun speak(text: String) {
        KoreanVoiceRuntime.speak(appContext, text)
    }

    fun shutdown() {
        // Runtime manages shared engine lifecycle across screens; stop any in-progress utterance on leave
        KoreanVoiceRuntime.stopAudio()
    }
}
