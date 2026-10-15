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
            tts?.setSpeechRate(0.75f)
        } else {
            Log.e("KoreanTTS", "TTS Initialization failed")
        }
    }

    fun speak(text: String) {
        val cleanText = text.replace("/", " ").trim()
        val textToSpeak = when (cleanText) {
            "ㄱ" -> "그"
            "ㄴ" -> "느"
            "ㄷ" -> "드"
            "ㄹ" -> "르"
            "ㅁ" -> "므"
            "ㅂ" -> "브"
            "ㅅ" -> "스"
            "ㅇ" -> "으"
            "ㅈ" -> "즈"
            "ㅊ" -> "츠"
            "ㅋ" -> "크"
            "ㅌ" -> "트"
            "ㅍ" -> "프"
            "ㅎ" -> "흐"
            "ㄲ" -> "끄"
            "ㄸ" -> "뜨"
            "ㅃ" -> "쁘"
            "ㅆ" -> "쓰"
            "ㅉ" -> "쯔"
            else -> cleanText
        }
        tts?.setSpeechRate(0.75f)
        tts?.speak(textToSpeak, TextToSpeech.QUEUE_FLUSH, null, "korean_tts_id")
    }

    fun shutdown() {
        tts?.stop()
        tts?.shutdown()
        tts = null
    }
}
