package com.example

import com.example.util.KoreanTextNormalizer
import com.example.util.TtsModelConfig
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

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
    fun unicodeIndexerAndNfkdEncoding_handlesJsonArrayAndObjectMaps() {
        val codeA = '<'.code
        val maxNeeded = 0x1200
        val arrBuilder = StringBuilder("[")
        for (i in 0..maxNeeded) {
            if (i > 0) arrBuilder.append(',')
            arrBuilder.append(if (i == codeA) 5 else if (i in 0x1100..0x11FF) i - 0x1000 else i % 50)
        }
        arrBuilder.append("]")

        val indexer = KoreanTextNormalizer.parseUnicodeIndexer(arrBuilder.toString())
        assertEquals(5, indexer[codeA])

        val ids = KoreanTextNormalizer.encodeTextToIds("가", indexer)
        assertTrue(ids.isNotEmpty())

        val cfg = TtsModelConfig(sampleRate = 44100, baseChunkSize = 512, chunkCompressFactor = 6, latentDim = 24)
        assertEquals(1, KoreanTextNormalizer.computeLatentLength(1000L, cfg))
        assertEquals(15, KoreanTextNormalizer.computeLatentLength(44100L, cfg))
    }

    @Test
    fun parseAndBlendVoiceStyleJson_flattensNestedTensorsAndNormalizesDims() {
        val voiceA = """
            {
              "style_ttl": {"dims": [2, 2], "data": [[1.0, 2.0], [3.0, 4.0]]},
              "style_dp": {"dims": [1, 1, 2], "data": [[[10.0, 20.0]]]}
            }
        """.trimIndent()
        val voiceB = """
            {
              "style_ttl": {"dims": [1, 2, 2], "data": [[[5.0, 6.0], [7.0, 8.0]]]},
              "style_dp": {"dims": [1, 1, 2], "data": [[[0.0, 10.0]]]}
            }
        """.trimIndent()

        val parsedA = KoreanTextNormalizer.parseVoiceStyleJson(voiceA)
        assertTrue(parsedA.styleTtl.dims.contentEquals(longArrayOf(1L, 2L, 2L)))
        assertTrue(parsedA.styleTtl.data.contentEquals(floatArrayOf(1f, 2f, 3f, 4f)))

        val blendedJson = KoreanTextNormalizer.blendVoiceStyleJson(voiceA, voiceB, primaryWeight = 0.5f)
        val blended = KoreanTextNormalizer.parseVoiceStyleJson(blendedJson)
        assertEquals(3f, blended.styleTtl.data[0], 0.001f)
        assertEquals(4f, blended.styleTtl.data[1], 0.001f)
        assertEquals(5f, blended.styleDp.data[0], 0.001f)
        assertEquals(15f, blended.styleDp.data[1], 0.001f)
    }

    @Test
    fun formatBytesReadable_formatsKbMbAndGb() {
        assertEquals("0 KB", KoreanTextNormalizer.formatBytesReadable(0L))
        assertEquals("512 KB", KoreanTextNormalizer.formatBytesReadable(512L * 1024L))
        assertEquals("1.5 MB", KoreanTextNormalizer.formatBytesReadable((1.5 * 1024 * 1024).toLong()))
    }

    @Test
    fun onlineVoicePreviewClient_buildsGradioPayloadAndExtractsSseAudioUrl() {
        val sampleInfo = """
            {
              "named_endpoints": {
                "/synthesize": {
                  "parameters": [
                    {"parameter_name": "text", "label": "Text", "python_type": {"type": "str"}, "parameter_default": "Hello"},
                    {"parameter_name": "voice", "label": "Voice", "python_type": {"type": "str"}, "parameter_default": "M3"},
                    {"parameter_name": "language", "label": "Language", "python_type": {"type": "str"}, "parameter_default": "en"},
                    {"parameter_name": "total_steps", "label": "Steps", "python_type": {"type": "int"}, "parameter_default": 8},
                    {"parameter_name": "speed", "label": "Speed", "python_type": {"type": "float"}, "parameter_default": 1.0},
                    {"parameter_name": "custom_style_file", "label": "Style", "python_type": {"type": "filepath | None"}, "parameter_default": null}
                  ]
                }
              }
            }
        """.trimIndent()

        val call = com.example.util.OnlineVoicePreviewClient.selectEndpointAndBuildPayload(
            infoJson = sampleInfo,
            text = "안녕하세요!",
            voiceCode = "F1",
            language = "ko",
            speed = 0.95f,
            steps = 6
        )
        assertEquals("synthesize", call?.endpointName)
        assertTrue(call?.payloadJson?.contains("\"F1\"") == true)
        assertTrue(call?.payloadJson?.contains("\"ko\"") == true)
        assertTrue(call?.payloadJson?.contains("안녕하세요!") == true)

        assertEquals(
            "abc123",
            com.example.util.OnlineVoicePreviewClient.parseEventId("""{"event_id":"abc123"}""")
        )

        val audioUrl = com.example.util.OnlineVoicePreviewClient.extractAudioUrlFromCompleteData(
            dataJson = """[{"path":"/tmp/out.wav","url":"/gradio_api/file=/tmp/out.wav"}]""",
            spaceBase = "https://supertone-supertonic-3.hf.space"
        )
        assertEquals(
            "https://supertone-supertonic-3.hf.space/gradio_api/file=/tmp/out.wav",
            audioUrl
        )
    }
}
