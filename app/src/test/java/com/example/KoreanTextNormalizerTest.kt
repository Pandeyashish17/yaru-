package com.example

import com.example.util.KoreanTextNormalizer
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.text.Normalizer

class KoreanTextNormalizerTest {

    @Test
    fun normalizeAndChunkKorean_handlesJamoPunctuationAndLongSentences() {
        assertEquals("그", KoreanTextNormalizer.normalizeKoreanForSpeech("ㄱ"))
        assertEquals("입니다, 습니다", KoreanTextNormalizer.normalizeKoreanForSpeech("입니다/습니다"))

        val chunks = KoreanTextNormalizer.chunkKoreanText("안녕하세요! 오늘 한국어 문법을 공부해요", maxChunkLength = 15)
        assertTrue(chunks.size >= 2)
        assertTrue(chunks.all { it.endsWith(".") || it.endsWith("!") || it.endsWith("?") })
    }

    @Test
    fun koreanPhonology_handlesLiaisonAspirationAndNasalization() {
        // 먹어요 -> 머거요 (liaison)
        assertEquals("머거요", KoreanTextNormalizer.applyKoreanPhonology("먹어요"))
        // 축하 -> 추카 (ㅎ aspiration)
        assertEquals("추카", KoreanTextNormalizer.applyKoreanPhonology("축하"))
        // 국민 -> 궁민 (nasalization)
        assertEquals("궁민", KoreanTextNormalizer.applyKoreanPhonology("국민"))
    }

    @Test
    fun meloConfigSymbolsAndEncoder_buildInterspersedKoreanSequence() {
        val cfgJson = """
            {
              "data": {
                "sampling_rate": 44100,
                "add_blank": true
              }
            }
        """.trimIndent()
        val cfg = KoreanTextNormalizer.parseMeloConfig(cfgJson)
        assertEquals(44100, cfg.sampleRate)
        assertTrue(cfg.addBlank)

        val nfdGa = Normalizer.normalize("가", Normalizer.Form.NFKD)
        val choG = nfdGa.substring(0, 1)
        val jungA = nfdGa.substring(1, 2)
        val symbolsJson = """
            {
              "symbol_to_id": {
                "_": 0,
                "$choG": 10,
                "$jungA": 11,
                ".": 3
              },
              "language_id_map": {"KR": 4},
              "language_tone_start_map": {"KR": 11}
            }
        """.trimIndent()
        val symbols = KoreanTextNormalizer.parseMeloSymbols(symbolsJson)
        assertEquals(4, symbols.languageIdMap["KR"])
        assertEquals(11, symbols.languageToneStartMap["KR"])

        val encoded = KoreanTextNormalizer.encodeMeloKoreanChunk("가", symbols, cfg)
        assertNotNull(encoded)
        val seq = encoded!!
        // phones without blank: [_, choG, jungA, ., _] = 5 items -> interspersed: 11 items
        assertEquals(11, seq.phoneIds.size)
        assertEquals(11, seq.toneIds.size)
        assertEquals(11, seq.languageIds.size)
        // Interspersed blank at even indices, real values at odd indices
        assertEquals(0L, seq.phoneIds[0])
        assertEquals(10L, seq.phoneIds[3])
        assertEquals(11L, seq.phoneIds[5])
        assertEquals(4L, seq.languageIds[3])
        assertEquals(11L, seq.toneIds[3])
    }

    @Test
    fun formatBytesReadable_formatsKbMbAndGb() {
        assertEquals("0 KB", KoreanTextNormalizer.formatBytesReadable(0L))
        assertEquals("512 KB", KoreanTextNormalizer.formatBytesReadable(512L * 1024L))
        assertEquals("1.5 MB", KoreanTextNormalizer.formatBytesReadable((1.5 * 1024 * 1024).toLong()))
    }
}
