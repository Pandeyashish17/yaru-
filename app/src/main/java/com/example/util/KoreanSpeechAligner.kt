package com.example.util

import java.nio.ByteBuffer
import java.nio.ByteOrder
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sqrt

data class SentenceChunk(
    val text: String,
    val startOffset: Int,
    val endOffset: Int
)

data class WordSpan(
    val text: String,
    val startIndex: Int,
    val endIndex: Int,
    val acousticWeight: Float,
    val pauseAfterWeight: Float,
    val isPhraseBreakAfter: Boolean
)

data class TimedWordSpan(
    val startIndex: Int,
    val endIndex: Int,
    val startMs: Long,
    val endMs: Long
)

/**
 * Offline acoustic aligner that maps Korean sentences and words onto the REAL PCM energy
 * envelope of TTS-synthesized WAV audio.
 *
 * Why this beats naive fixed timers:
 * 1. Trims real leading TTS silence so Word 1 highlights at the exact moment audio starts.
 * 2. Detects real interior pause valleys (commas/clauses) and snaps phrase boundaries to them.
 * 3. Uses cumulative active-energy weighting so highlights follow actual speech cadence.
 * 4. Trims real trailing silence so the final word ends right when the voice finishes.
 */
object KoreanSpeechAligner {

    private val NON_SPACE_REGEX = Regex("\\S+")
    private val SENTENCE_SPLIT_REGEX = Regex("(?<=[.!?。！？])\\s+|\\n+")
    private val PHRASE_BREAK_CHARS = setOf(',', ';', ':', '—', '–', '，', '；', '：')
    private val TERMINAL_CHARS = setOf('.', '!', '?', '。', '！', '？')
    private val BATCHIM_CHECK: (Char) -> Boolean = { ch ->
        ch in '\uAC00'..'\uD7A3' && ((ch.code - 0xAC00) % 28 != 0)
    }

    /**
     * Splits text into natural sentences while preserving exact [startOffset] and [endOffset]
     * inside the input string so highlights map directly back to the full passage.
     */
    fun splitIntoSentencesWithOffsets(text: String): List<SentenceChunk> {
        if (text.isBlank()) return emptyList()
        val result = mutableListOf<SentenceChunk>()
        var cursor = 0
        val matches = SENTENCE_SPLIT_REGEX.findAll(text).toList()

        for (m in matches) {
            val rawStart = cursor
            val rawEnd = m.range.first
            addTrimmedChunk(text, rawStart, rawEnd, result)
            cursor = m.range.last + 1
        }
        addTrimmedChunk(text, cursor, text.length, result)
        return result
    }

    private fun addTrimmedChunk(
        source: String,
        rawStart: Int,
        rawEnd: Int,
        out: MutableList<SentenceChunk>
    ) {
        var s = rawStart.coerceIn(0, source.length)
        var e = rawEnd.coerceIn(s, source.length)
        while (s < e && source[s].isWhitespace()) s++
        while (e > s && source[e - 1].isWhitespace()) e--
        if (e > s) {
            out.add(SentenceChunk(source.substring(s, e), s, e))
        }
    }

    /**
     * Extracts words with exact character indices inside [sentence] and realistic Korean
     * acoustic duration weights (syllable count, batchim length, numbers, and punctuation pauses).
     */
    fun tokenizeWordsWithWeights(sentence: String): List<WordSpan> {
        val matches = NON_SPACE_REGEX.findAll(sentence).toList()
        if (matches.isEmpty()) return emptyList()

        return matches.mapIndexed { idx, m ->
            val word = m.value
            val isLast = idx == matches.lastIndex
            val trimmedEnd = word.trimEnd { it in "\"')]}~”’" }
            val lastChar = trimmedEnd.lastOrNull()
            val isPhraseBreak = !isLast && lastChar != null && lastChar in PHRASE_BREAK_CHARS
            val isTerminal = lastChar != null && lastChar in TERMINAL_CHARS

            val acousticWeight = estimateWordAcousticWeight(word)
            val pauseAfterWeight = when {
                isTerminal -> 0f // trailing silence trimmed separately
                isPhraseBreak -> 1.6f
                isLast -> 0f
                else -> 0.14f
            }
            WordSpan(
                text = word,
                startIndex = m.range.first,
                endIndex = m.range.last + 1,
                acousticWeight = acousticWeight,
                pauseAfterWeight = pauseAfterWeight,
                isPhraseBreakAfter = isPhraseBreak
            )
        }
    }

    private fun estimateWordAcousticWeight(word: String): Float {
        var weight = 0f
        var digitRun = 0

        fun flushDigits() {
            if (digitRun > 0) {
                // Korean numbers take roughly 1.25–1.6 syllables per digit (e.g. 2024 = 이천이십사 ~ 5)
                weight += when {
                    digitRun == 1 -> 1.0f
                    digitRun == 2 -> 2.1f
                    digitRun == 3 -> 3.4f
                    else -> digitRun * 1.35f
                }
                digitRun = 0
            }
        }

        for (ch in word) {
            when {
                ch.isDigit() -> digitRun++
                ch in '\uAC00'..'\uD7A3' -> {
                    flushDigits()
                    // Hangul syllable: slight extra duration for closed (batchim) syllables
                    weight += if (BATCHIM_CHECK(ch)) 1.15f else 0.95f
                }
                ch in 'A'..'Z' || ch in 'a'..'z' -> {
                    flushDigits()
                    weight += 0.55f
                }
                ch == '%' -> {
                    flushDigits()
                    weight += 2.6f // 퍼센트
                }
                else -> {
                    flushDigits()
                }
            }
        }
        flushDigits()
        return weight.coerceAtLeast(0.55f)
    }

    private data class SilenceGap(val startMs: Long, val endMs: Long) {
        val midMs: Long get() = (startMs + endMs) / 2L
        val durationMs: Long get() = (endMs - startMs).coerceAtLeast(0L)
    }

    private data class WavPcmData(
        val sampleRate: Int,
        val channels: Int,
        val bitsPerSample: Int,
        val dataOffset: Int,
        val dataSize: Int
    ) {
        val bytesPerSample: Int get() = (bitsPerSample / 8).coerceAtLeast(1)
        val frameSize: Int get() = bytesPerSample * channels.coerceAtLeast(1)
        val totalFrames: Int get() = if (frameSize > 0) dataSize / frameSize else 0
        val durationMs: Long
            get() = if (sampleRate > 0) (totalFrames * 1000L) / sampleRate else 0L
    }

    /**
     * Parses a RIFF/WAVE header cleanly, handling optional metadata chunks (LIST, fact, etc.).
     */
    private fun parseWavHeader(bytes: ByteArray): WavPcmData? {
        if (bytes.size < 44) return null
        if (bytes[0] != 'R'.code.toByte() || bytes[1] != 'I'.code.toByte() ||
            bytes[2] != 'F'.code.toByte() || bytes[3] != 'F'.code.toByte()
        ) return null
        if (bytes[8] != 'W'.code.toByte() || bytes[9] != 'A'.code.toByte() ||
            bytes[10] != 'V'.code.toByte() || bytes[11] != 'E'.code.toByte()
        ) return null

        val bb = ByteBuffer.wrap(bytes).order(ByteOrder.LITTLE_ENDIAN)
        var pos = 12
        var sampleRate = 0
        var channels = 0
        var bitsPerSample = 0
        var audioFormat = 0
        var dataOffset = -1
        var dataSize = 0

        while (pos + 8 <= bytes.size) {
            val id0 = bytes[pos]
            val id1 = bytes[pos + 1]
            val id2 = bytes[pos + 2]
            val id3 = bytes[pos + 3]
            val chunkSize = bb.getInt(pos + 4).coerceAtLeast(0)
            val chunkDataStart = pos + 8

            if (id0 == 'f'.code.toByte() && id1 == 'm'.code.toByte() &&
                id2 == 't'.code.toByte() && id3 == ' '.code.toByte() && chunkSize >= 16 &&
                chunkDataStart + 16 <= bytes.size
            ) {
                audioFormat = bb.getShort(chunkDataStart).toInt() and 0xFFFF
                channels = bb.getShort(chunkDataStart + 2).toInt() and 0xFFFF
                sampleRate = bb.getInt(chunkDataStart + 4)
                bitsPerSample = bb.getShort(chunkDataStart + 14).toInt() and 0xFFFF
            } else if (id0 == 'd'.code.toByte() && id1 == 'a'.code.toByte() &&
                id2 == 't'.code.toByte() && id3 == 'a'.code.toByte()
            ) {
                dataOffset = chunkDataStart
                dataSize = min(chunkSize, bytes.size - chunkDataStart).coerceAtLeast(0)
                break
            }

            // Chunks are word-aligned (even byte boundary)
            val padded = if (chunkSize % 2 == 1) chunkSize + 1 else chunkSize
            val nextPos = chunkDataStart + padded
            if (nextPos <= pos) break
            pos = nextPos
        }

        if (audioFormat != 1 || sampleRate <= 0 || channels <= 0 || bitsPerSample !in listOf(8, 16) || dataOffset < 0 || dataSize <= 0) {
            return null
        }
        return WavPcmData(sampleRate, channels, bitsPerSample, dataOffset, dataSize)
    }

    /**
     * Aligns [words] of a single sentence onto the real spoken PCM audio inside [wavBytes].
     * All returned timestamps are relative to the start of the WAV (`0..durationMs`),
     * directly matching `MediaPlayer.currentPosition`.
     */
    fun analyzeWavPcmAndAlign(
        wavBytes: ByteArray,
        words: List<WordSpan>,
        fallbackDurationMs: Long = 0L
    ): List<TimedWordSpan> {
        if (words.isEmpty()) return emptyList()
        val wav = parseWavHeader(wavBytes)
        if (wav == null || wav.durationMs <= 0L) {
            val dur = fallbackDurationMs.coerceAtLeast(words.size * 260L)
            return distributeLinearly(words, 0L, dur)
        }

        val hopMs = 10
        val hopFrames = (wav.sampleRate * hopMs / 1000).coerceAtLeast(1)
        val numBins = (wav.totalFrames / hopFrames).coerceAtLeast(1)
        val rms = FloatArray(numBins)
        var peakRms = 0f

        for (bin in 0 until numBins) {
            val startFrame = bin * hopFrames
            val endFrame = min(wav.totalFrames, startFrame + hopFrames)
            var sumSq = 0.0
            var count = 0
            var f = startFrame
            while (f < endFrame) {
                val byteIdx = wav.dataOffset + f * wav.frameSize
                val sample = if (wav.bitsPerSample == 16 && byteIdx + 1 < wavBytes.size) {
                    val lo = wavBytes[byteIdx].toInt() and 0xFF
                    val hi = wavBytes[byteIdx + 1].toInt()
                    ((hi shl 8) or lo).toFloat() / 32768f
                } else if (byteIdx < wavBytes.size) {
                    ((wavBytes[byteIdx].toInt() and 0xFF) - 128).toFloat() / 128f
                } else {
                    0f
                }
                sumSq += (sample * sample).toDouble()
                count++
                f += 2 // 2x stride keeps accuracy high while halving CPU time
            }
            val valRms = if (count > 0) sqrt(sumSq / count).toFloat() else 0f
            rms[bin] = valRms
            if (valRms > peakRms) peakRms = valRms
        }

        if (peakRms < 0.004f) {
            return distributeLinearly(words, 0L, wav.durationMs)
        }

        // Smooth RMS slightly over 30ms so tiny consonant closures don't look like pauses
        val smooth = FloatArray(numBins)
        for (i in 0 until numBins) {
            val a = rms[(i - 1).coerceAtLeast(0)]
            val b = rms[i]
            val c = rms[(i + 1).coerceAtMost(numBins - 1)]
            smooth[i] = (a + 2f * b + c) / 4f
        }

        // Adaptive noise floor from quietest 15% of bins + small fraction of peak
        val sorted = smooth.copyOf().also { it.sort() }
        val floor = sorted[(sorted.size * 0.15f).toInt().coerceIn(0, sorted.lastIndex)]
        val activeThreshold = max(floor * 2.2f, peakRms * 0.065f)
        val pauseThreshold = max(floor * 1.8f, peakRms * 0.045f)

        val firstVoicedBin = smooth.indexOfFirst { it >= activeThreshold }.takeIf { it >= 0 } ?: 0
        val lastVoicedBin = smooth.indexOfLast { it >= activeThreshold }.takeIf { it >= firstVoicedBin } ?: smooth.lastIndex

        // Slight anticipation (-15ms) feels perceptually dead-on to human ears
        val speechStartMs = ((firstVoicedBin * hopMs) - 15L).coerceAtLeast(0L)
        val speechEndMs = min(wav.durationMs, (lastVoicedBin * hopMs) + 35L).coerceAtLeast(speechStartMs + 80L)

        // Detect real interior silence gaps (>= 80ms) inside voiced range
        val gaps = mutableListOf<SilenceGap>()
        var inGap = false
        var gapStartBin = 0
        for (i in firstVoicedBin..lastVoicedBin) {
            if (smooth[i] < pauseThreshold) {
                if (!inGap) {
                    inGap = true
                    gapStartBin = i
                }
            } else if (inGap) {
                val gapLenMs = (i - gapStartBin) * hopMs.toLong()
                if (gapLenMs >= 80L) {
                    gaps.add(SilenceGap(gapStartBin * hopMs.toLong(), i * hopMs.toLong()))
                }
                inGap = false
            }
        }

        val phraseBreakWordIndices = words.indices.filter { words[it].isPhraseBreakAfter }

        // If we have both phrase breaks AND real detected pause valleys, snap phrase breaks to the valleys!
        if (phraseBreakWordIndices.isNotEmpty() && gaps.isNotEmpty()) {
            val snapped = alignSegmentsWithGaps(
                words = words,
                breakIndices = phraseBreakWordIndices,
                gaps = gaps,
                speechStartMs = speechStartMs,
                speechEndMs = speechEndMs,
                smooth = smooth,
                hopMs = hopMs
            )
            if (snapped != null) return snapped
        }

        // Default: align strictly across real voiced range using cumulative active-energy weighting
        return distributeByActiveEnergy(words, speechStartMs, speechEndMs, smooth, hopMs, activeThreshold)
    }

    private fun alignSegmentsWithGaps(
        words: List<WordSpan>,
        breakIndices: List<Int>,
        gaps: List<SilenceGap>,
        speechStartMs: Long,
        speechEndMs: Long,
        smooth: FloatArray,
        hopMs: Int
    ): List<TimedWordSpan>? {
        val totalWeight = words.sumOf { (it.acousticWeight + it.pauseAfterWeight).toDouble() }.toFloat().coerceAtLeast(1f)
        val totalDur = (speechEndMs - speechStartMs).coerceAtLeast(1L)

        // Greedily pick best monotonic real gap matching each expected phrase break fraction
        val chosenGaps = mutableListOf<SilenceGap>()
        var lastGapIdx = -1
        for (breakIdx in breakIndices) {
            val cumWeight = (0..breakIdx).sumOf { (words[it].acousticWeight + words[it].pauseAfterWeight).toDouble() }.toFloat()
            val expectedMs = speechStartMs + (totalDur * (cumWeight / totalWeight)).toLong()
            val maxDriftMs = max(350L, (totalDur * 0.24f).toLong())

            var bestIdx = -1
            var bestScore = Float.MAX_VALUE
            for (gIdx in (lastGapIdx + 1) until gaps.size) {
                val g = gaps[gIdx]
                val dist = abs(g.midMs - expectedMs).toFloat()
                if (dist <= maxDriftMs) {
                    // Prefer closer + clearly audible pause
                    val score = dist - (g.durationMs.coerceAtMost(450L) * 0.35f)
                    if (score < bestScore) {
                        bestScore = score
                        bestIdx = gIdx
                    }
                }
            }
            if (bestIdx < 0) return null
            chosenGaps.add(gaps[bestIdx])
            lastGapIdx = bestIdx
        }

        val out = mutableListOf<TimedWordSpan>()
        var segWordStart = 0
        var segTimeStart = speechStartMs

        for (i in breakIndices.indices) {
            val breakIdx = breakIndices[i]
            val gap = chosenGaps[i]
            val segWords = words.subList(segWordStart, breakIdx + 1)
            val segTimeEnd = gap.startMs.coerceAtLeast(segTimeStart + segWords.size * 50L)
            out.addAll(
                distributeByActiveEnergy(
                    segWords, segTimeStart, segTimeEnd, smooth, hopMs, 0.02f
                )
            )
            segWordStart = breakIdx + 1
            segTimeStart = gap.endMs.coerceAtLeast(segTimeEnd)
        }

        if (segWordStart < words.size) {
            val tailWords = words.subList(segWordStart, words.size)
            val tailEnd = speechEndMs.coerceAtLeast(segTimeStart + tailWords.size * 50L)
            out.addAll(
                distributeByActiveEnergy(
                    tailWords, segTimeStart, tailEnd, smooth, hopMs, 0.02f
                )
            )
        }
        return out
    }

    /**
     * Distributes words over [startMs]..[endMs] using the real active-energy cumulative density
     * inside the WAV so voiced bursts advance proportionally while brief breaths naturally hold.
     */
    private fun distributeByActiveEnergy(
        words: List<WordSpan>,
        startMs: Long,
        endMs: Long,
        smooth: FloatArray,
        hopMs: Int,
        activeThreshold: Float
    ): List<TimedWordSpan> {
        if (words.isEmpty()) return emptyList()
        val startBin = (startMs / hopMs).toInt().coerceIn(0, smooth.lastIndex)
        val endBin = (endMs / hopMs).toInt().coerceIn(startBin, smooth.lastIndex)
        val count = (endBin - startBin + 1).coerceAtLeast(1)

        // Blend voiced binary activity with light raw energy so soft consonants still count
        val cdf = FloatArray(count)
        var acc = 0f
        for (i in 0 until count) {
            val e = smooth[startBin + i]
            val activity = if (e >= activeThreshold) 1.0f else 0.22f
            acc += activity
            cdf[i] = acc
        }
        if (acc <= 0.001f) {
            return distributeLinearly(words, startMs, endMs)
        }

        val totalWeight = words.sumOf { (it.acousticWeight + it.pauseAfterWeight).toDouble() }.toFloat().coerceAtLeast(1f)
        val out = ArrayList<TimedWordSpan>(words.size)
        var cumW = 0f
        var prevTime = startMs

        words.forEachIndexed { idx, w ->
            val wordStartMs = prevTime
            cumW += w.acousticWeight
            val frac = (cumW / totalWeight).coerceIn(0f, 1f)
            val targetActivity = frac * acc
            var binIdx = cdf.binarySearch(targetActivity)
            if (binIdx < 0) binIdx = (-binIdx - 1).coerceIn(0, count - 1)
            val mappedEnd = if (idx == words.lastIndex) {
                endMs
            } else {
                ((startBin + binIdx + 1) * hopMs.toLong()).coerceIn(wordStartMs + 30L, endMs)
            }
            out.add(
                TimedWordSpan(
                    startIndex = w.startIndex,
                    endIndex = w.endIndex,
                    startMs = wordStartMs,
                    endMs = mappedEnd.coerceAtLeast(wordStartMs + 1L)
                )
            )
            cumW += w.pauseAfterWeight
            val nextFrac = (cumW / totalWeight).coerceIn(0f, 1f)
            val nextTarget = nextFrac * acc
            var nextBin = cdf.binarySearch(nextTarget)
            if (nextBin < 0) nextBin = (-nextBin - 1).coerceIn(0, count - 1)
            prevTime = if (idx == words.lastIndex) {
                endMs
            } else {
                ((startBin + nextBin + 1) * hopMs.toLong()).coerceIn(mappedEnd, endMs)
            }
        }
        return out
    }

    private fun distributeLinearly(
        words: List<WordSpan>,
        startMs: Long,
        endMs: Long
    ): List<TimedWordSpan> {
        val totalDur = (endMs - startMs).coerceAtLeast(words.size * 80L)
        val totalWeight = words.sumOf { (it.acousticWeight + it.pauseAfterWeight).toDouble() }.toFloat().coerceAtLeast(1f)
        var acc = 0f
        return words.mapIndexed { idx, w ->
            val wStart = startMs + (totalDur * (acc / totalWeight)).toLong()
            acc += w.acousticWeight
            val wEnd = if (idx == words.lastIndex) {
                startMs + totalDur
            } else {
                startMs + (totalDur * (acc / totalWeight)).toLong()
            }
            acc += w.pauseAfterWeight
            TimedWordSpan(
                startIndex = w.startIndex,
                endIndex = w.endIndex,
                startMs = wStart,
                endMs = wEnd.coerceAtLeast(wStart + 1L)
            )
        }
    }

    /**
     * Calibrated fallback timeline used only if an OEM TTS engine refuses `synthesizeToFile`.
     */
    fun buildCalibratedFallbackTimeline(words: List<WordSpan>, speed: Float): List<TimedWordSpan> {
        val safeSpeed = speed.coerceIn(0.5f, 1.5f)
        // Average natural Korean TTS pace ~ 180–210ms per Hangul syllable at 1.0x
        val msPerWeight = 195f / safeSpeed
        var cursorMs = 0L
        return words.map { w ->
            val speakMs = (w.acousticWeight * msPerWeight).toLong().coerceIn(130L, 1400L)
            val pauseMs = (w.pauseAfterWeight * msPerWeight).toLong().coerceIn(0L, 650L)
            val span = TimedWordSpan(
                startIndex = w.startIndex,
                endIndex = w.endIndex,
                startMs = cursorMs,
                endMs = cursorMs + speakMs
            )
            cursorMs += speakMs + pauseMs
            span
        }
    }

    /**
     * Finds the exact active word at [positionMs] for real-time highlighting.
     * Between words during short pauses, keeps the current word gently lit until the next begins.
     */
    fun findActiveWord(timeline: List<TimedWordSpan>, positionMs: Long): TimedWordSpan? {
        if (timeline.isEmpty()) return null
        if (positionMs < timeline.first().startMs) return null
        for (i in timeline.indices) {
            val cur = timeline[i]
            val nextStart = if (i < timeline.lastIndex) timeline[i + 1].startMs else Long.MAX_VALUE
            if (positionMs in cur.startMs until nextStart) {
                return cur
            }
        }
        return timeline.last()
    }
}
