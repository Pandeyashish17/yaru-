package com.example

import com.example.util.KoreanSpeechAligner
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.ByteArrayOutputStream
import java.nio.ByteBuffer
import java.nio.ByteOrder
import kotlin.math.PI
import kotlin.math.sin

class KoreanSpeechAlignerTest {

    private fun buildSyntheticWav(segments: List<Pair<Int, Boolean>>, sampleRate: Int = 16000): ByteArray {
        val samples = mutableListOf<Short>()
        for ((ms, isVoiced) in segments) {
            val count = sampleRate * ms / 1000
            for (i in 0 until count) {
                if (isVoiced) {
                    val s = (sin(2.0 * PI * 320.0 * i / sampleRate) * 14000.0).toInt().toShort()
                    samples.add(s)
                } else {
                    samples.add(0)
                }
            }
        }
        val dataBytes = samples.size * 2
        val header = ByteBuffer.allocate(44).order(ByteOrder.LITTLE_ENDIAN)
        header.put("RIFF".toByteArray())
        header.putInt(36 + dataBytes)
        header.put("WAVE".toByteArray())
        header.put("fmt ".toByteArray())
        header.putInt(16)
        header.putShort(1) // PCM
        header.putShort(1) // Mono
        header.putInt(sampleRate)
        header.putInt(sampleRate * 2)
        header.putShort(2)
        header.putShort(16)
        header.put("data".toByteArray())
        header.putInt(dataBytes)

        val pcm = ByteBuffer.allocate(dataBytes).order(ByteOrder.LITTLE_ENDIAN)
        samples.forEach { pcm.putShort(it) }

        return ByteArrayOutputStream().apply {
            write(header.array())
            write(pcm.array())
        }.toByteArray()
    }

    @Test
    fun aligner_trimsLeadingAndTrailingSilenceAndSnapsToCommaPause() {
        // 250ms leading silence -> 600ms speech ("안녕하세요,") -> 220ms pause -> 800ms speech ("저는 민수예요.") -> 300ms trailing silence
        val wav = buildSyntheticWav(
            listOf(
                250 to false,
                600 to true,
                220 to false,
                800 to true,
                300 to false
            )
        )
        val sentence = "안녕하세요, 저는 민수예요."
        val words = KoreanSpeechAligner.tokenizeWordsWithWeights(sentence)
        assertEquals(3, words.size)

        val timeline = KoreanSpeechAligner.analyzeWavPcmAndAlign(wav, words)
        assertEquals(3, timeline.size)

        // Word 1 must NOT start during leading silence (0..200ms)
        assertTrue("Expected Word 1 start near 235ms, got ${timeline[0].startMs}", timeline[0].startMs in 200L..290L)
        assertNull("Highlight should stay off during leading silence", KoreanSpeechAligner.findActiveWord(timeline, 100L))

        // Word 2 ("저는") must snap after the real comma silence gap (~1070ms)
        assertTrue("Expected Word 2 start near 1070ms, got ${timeline[1].startMs}", timeline[1].startMs in 980L..1160L)

        // Final word must finish around real speech end (~1870ms), NOT trailing silence (2170ms)
        assertTrue("Expected final word end near 1870ms, got ${timeline[2].endMs}", timeline[2].endMs in 1820L..1950L)

        // Lookup hits exact right word at key timestamps
        assertEquals(words[0].startIndex, KoreanSpeechAligner.findActiveWord(timeline, 400L)?.startIndex)
        assertEquals(words[1].startIndex, KoreanSpeechAligner.findActiveWord(timeline, 1150L)?.startIndex)
        assertEquals(words[2].startIndex, KoreanSpeechAligner.findActiveWord(timeline, 1750L)?.startIndex)
    }

    @Test
    fun splitIntoSentences_preservesExactOffsetsAcrossMultiSentencePassage() {
        val passage = "안녕하세요! 저는 한국어를 공부해요. 같이 연습할까요?"
        val chunks = KoreanSpeechAligner.splitIntoSentencesWithOffsets(passage)
        assertEquals(3, chunks.size)
        for (c in chunks) {
            assertEquals(c.text, passage.substring(c.startOffset, c.endOffset))
        }
    }
}
