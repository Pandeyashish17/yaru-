package com.example.util

import android.content.Context
import android.speech.tts.TextToSpeech
import android.util.Log
import java.util.Locale

class KoreanTTS(context: Context) : TextToSpeech.OnInitListener {
    private var tts: TextToSpeech? = TextToSpeech(context.applicationContext, this)
    private var isReady = false

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            val result = tts?.setLanguage(Locale.KOREAN)
            if (result == TextToSpeech.LANG_MISSING_DATA || result == TextToSpeech.LANG_NOT_SUPPORTED) {
                Log.w("KoreanTTS", "Korean language is not supported or missing data, falling back to US")
                tts?.setLanguage(Locale.US)
            } else {
                isReady = true
            }
        } else {
            Log.e("KoreanTTS", "TTS Initialization failed")
        }
    }

    fun speak(text: String) {
        val cleanText = text.replace("/", " ").trim()
        tts?.speak(cleanText, TextToSpeech.QUEUE_FLUSH, null, "korean_tts_id")
    }

    fun shutdown() {
        tts?.stop()
        tts?.shutdown()
        tts = null
    }
}
