package com.example.util

import com.squareup.moshi.JsonReader
import okio.Buffer
import java.io.StringWriter
import java.text.Normalizer
import kotlin.math.ceil

data class TtsModelConfig(
    val sampleRate: Int = 44100,
    val baseChunkSize: Int = 512,
    val chunkCompressFactor: Int = 6,
    val latentDim: Int = 24
)

data class ParsedStyleTensor(
    val dims: LongArray,
    val data: FloatArray
) {
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is ParsedStyleTensor) return false
        return dims.contentEquals(other.dims) && data.contentEquals(other.data)
    }

    override fun hashCode(): Int {
        var result = dims.contentHashCode()
        result = 31 * result + data.contentHashCode()
        return result
    }
}

data class VoiceStyleTensors(
    val styleTtl: ParsedStyleTensor,
    val styleDp: ParsedStyleTensor
)

/**
 * Pure-Kotlin helper implementing Supertonic-3 Unicode NFKD preprocessing, Korean text chunking,
 * unicode indexer mapping, and streaming Moshi JsonReader style JSON parsing/blending.
 */
object KoreanTextNormalizer {

    private val SINGLE_JAMO_PRONUNCIATIONS = mapOf(
        "ㄱ" to "그",
        "ㄴ" to "느",
        "ㄷ" to "드",
        "ㄹ" to "르",
        "ㅁ" to "므",
        "ㅂ" to "브",
        "ㅅ" to "스",
        "ㅇ" to "으",
        "ㅈ" to "즈",
        "ㅊ" to "츠",
        "ㅋ" to "크",
        "ㅌ" to "트",
        "ㅍ" to "프",
        "ㅎ" to "흐",
        "ㄲ" to "끄",
        "ㄸ" to "뜨",
        "ㅃ" to "쁘",
        "ㅆ" to "쓰",
        "ㅉ" to "쯔",
        "ㅏ" to "아",
        "ㅑ" to "야",
        "ㅓ" to "어",
        "ㅕ" to "여",
        "ㅗ" to "오",
        "ㅛ" to "요",
        "ㅜ" to "우",
        "ㅠ" to "유",
        "ㅡ" to "으",
        "ㅣ" to "이",
        "ㅐ" to "애",
        "ㅔ" to "에",
        "ㅒ" to "얘",
        "ㅖ" to "예",
        "ㅘ" to "와",
        "ㅙ" to "왜",
        "ㅚ" to "외",
        "ㅝ" to "워",
        "ㅞ" to "웨",
        "ㅟ" to "위",
        "ㅢ" to "의"
    )

    private val MULTI_SPACE_REGEX = Regex("\\s+")
    private val SENTENCE_SPLIT_REGEX = Regex("(?<=[.!?。！？])\\s+")
    private val END_PUNCTUATION_CHARS = setOf('.', '!', '?', ';', ':', '—', '"', '\'', ')', ']', '}')

    fun normalizeKoreanForSpeech(rawText: String): String {
        val cleaned = rawText
            .replace("~", " ")
            .replace("/", ", ")
            .replace("·", " ")
            .replace(MULTI_SPACE_REGEX, " ")
            .trim()
        if (cleaned.isEmpty()) return ""
        return SINGLE_JAMO_PRONUNCIATIONS[cleaned] ?: cleaned
    }

    fun chunkKoreanText(rawText: String, maxChunkLength: Int = 115): List<String> {
        val normalizedInput = normalizeKoreanForSpeech(rawText)
        if (normalizedInput.isEmpty()) return emptyList()

        val rawSentences = normalizedInput
            .split(SENTENCE_SPLIT_REGEX)
            .map { it.trim() }
            .filter { it.isNotEmpty() }

        val chunks = mutableListOf<String>()
        val current = StringBuilder()

        fun flushCurrent() {
            val built = current.toString().trim()
            if (built.isNotEmpty()) {
                chunks.add(ensureTerminalPunctuation(built))
            }
            current.clear()
        }

        for (sentence in rawSentences) {
            if (sentence.length > maxChunkLength) {
                if (current.isNotEmpty()) flushCurrent()
                val subParts = splitLongClause(sentence, maxChunkLength)
                subParts.forEach { part ->
                    chunks.add(ensureTerminalPunctuation(part))
                }
            } else {
                val nextLen = if (current.isEmpty()) sentence.length else current.length + 1 + sentence.length
                if (nextLen > maxChunkLength) {
                    flushCurrent()
                }
                if (current.isNotEmpty()) current.append(' ')
                current.append(sentence)
            }
        }
        flushCurrent()
        return chunks
    }

    private fun splitLongClause(text: String, maxLen: Int): List<String> {
        val result = mutableListOf<String>()
        val words = text.split(" ").filter { it.isNotEmpty() }
        val buf = StringBuilder()
        for (word in words) {
            if (word.length > maxLen) {
                if (buf.isNotEmpty()) {
                    result.add(buf.toString().trim())
                    buf.clear()
                }
                var start = 0
                while (start < word.length) {
                    val end = (start + maxLen).coerceAtMost(word.length)
                    result.add(word.substring(start, end))
                    start = end
                }
            } else {
                val nextLen = if (buf.isEmpty()) word.length else buf.length + 1 + word.length
                if (nextLen > maxLen) {
                    result.add(buf.toString().trim())
                    buf.clear()
                }
                if (buf.isNotEmpty()) buf.append(' ')
                buf.append(word)
            }
        }
        if (buf.isNotEmpty()) {
            result.add(buf.toString().trim())
        }
        return result
    }

    fun ensureTerminalPunctuation(text: String): String {
        val trimmed = text.trim()
        if (trimmed.isEmpty()) return ""
        val last = trimmed.last()
        return if (last in END_PUNCTUATION_CHARS) trimmed else "$trimmed."
    }

    fun wrapKoreanTagAndNormalizeNfkd(chunk: String): String {
        val tagged = "<ko>${ensureTerminalPunctuation(chunk)}</ko>"
        return Normalizer.normalize(tagged, Normalizer.Form.NFKD)
    }

    fun parseUnicodeIndexer(jsonString: String): IntArray {
        val reader = JsonReader.of(Buffer().writeUtf8(jsonString))
        return reader.use { r ->
            if (r.peek() == JsonReader.Token.BEGIN_ARRAY) {
                val list = ArrayList<Int>(4096)
                r.beginArray()
                while (r.hasNext()) {
                    if (r.peek() == JsonReader.Token.NUMBER) {
                        list.add(r.nextInt())
                    } else {
                        r.skipValue()
                        list.add(-1)
                    }
                }
                r.endArray()
                IntArray(list.size) { idx -> list[idx] }
            } else {
                var maxCp = 0
                val pairs = ArrayList<Pair<Int, Int>>(4096)
                r.beginObject()
                while (r.hasNext()) {
                    val key = r.nextName()
                    val cp = key.toIntOrNull()
                    if (cp != null && cp >= 0 && r.peek() == JsonReader.Token.NUMBER) {
                        if (cp > maxCp) maxCp = cp
                        pairs.add(cp to r.nextInt())
                    } else {
                        r.skipValue()
                    }
                }
                r.endObject()
                val arr = IntArray(maxCp + 1) { -1 }
                for ((cp, idx) in pairs) {
                    arr[cp] = idx
                }
                arr
            }
        }
    }

    fun encodeTextToIds(chunk: String, indexer: IntArray): LongArray {
        val normalized = wrapKoreanTagAndNormalizeNfkd(chunk)
        val ids = ArrayList<Long>(normalized.length)
        var offset = 0
        while (offset < normalized.length) {
            val cp = normalized.codePointAt(offset)
            val mapped = if (cp in indexer.indices) indexer[cp] else -1
            if (mapped >= 0) {
                ids.add(mapped.toLong())
            }
            offset += Character.charCount(cp)
        }
        return ids.toLongArray()
    }

    fun parseTtsConfig(jsonString: String): TtsModelConfig {
        var sampleRate = 44100
        var baseChunkSize = 512
        var chunkCompressFactor = 6
        var latentDim = 24

        val reader = JsonReader.of(Buffer().writeUtf8(jsonString))
        reader.use { r ->
            r.beginObject()
            while (r.hasNext()) {
                when (r.nextName()) {
                    "ae" -> {
                        r.beginObject()
                        while (r.hasNext()) {
                            when (r.nextName()) {
                                "sample_rate" -> sampleRate = r.nextInt()
                                "base_chunk_size" -> baseChunkSize = r.nextInt()
                                else -> r.skipValue()
                            }
                        }
                        r.endObject()
                    }
                    "ttl" -> {
                        r.beginObject()
                        while (r.hasNext()) {
                            when (r.nextName()) {
                                "chunk_compress_factor" -> chunkCompressFactor = r.nextInt()
                                "latent_dim" -> latentDim = r.nextInt()
                                else -> r.skipValue()
                            }
                        }
                        r.endObject()
                    }
                    else -> r.skipValue()
                }
            }
            r.endObject()
        }
        return TtsModelConfig(
            sampleRate = sampleRate,
            baseChunkSize = baseChunkSize,
            chunkCompressFactor = chunkCompressFactor,
            latentDim = latentDim
        )
    }

    fun parseVoiceStyleJson(jsonString: String): VoiceStyleTensors {
        var styleTtl: ParsedStyleTensor? = null
        var styleDp: ParsedStyleTensor? = null
        val reader = JsonReader.of(Buffer().writeUtf8(jsonString))
        reader.use { r ->
            r.beginObject()
            while (r.hasNext()) {
                when (r.nextName()) {
                    "style_ttl" -> styleTtl = readTensorBlock(r)
                    "style_dp" -> styleDp = readTensorBlock(r)
                    else -> r.skipValue()
                }
            }
            r.endObject()
        }
        return VoiceStyleTensors(
            styleTtl = requireNotNull(styleTtl) { "Missing style_ttl tensor in voice style JSON" },
            styleDp = requireNotNull(styleDp) { "Missing style_dp tensor in voice style JSON" }
        )
    }

    private fun readTensorBlock(r: JsonReader): ParsedStyleTensor {
        val rawDims = mutableListOf<Long>()
        val flat = ArrayList<Float>(1024)
        r.beginObject()
        while (r.hasNext()) {
            when (r.nextName()) {
                "dims" -> {
                    r.beginArray()
                    while (r.hasNext()) {
                        rawDims.add(r.nextLong())
                    }
                    r.endArray()
                }
                "data" -> flattenNestedFloatArray(r, flat)
                else -> r.skipValue()
            }
        }
        r.endObject()
        val floatArr = FloatArray(flat.size) { idx -> flat[idx] }
        return ParsedStyleTensor(
            dims = normalizeBatchDims(rawDims.toLongArray(), floatArr.size),
            data = floatArr
        )
    }

    private fun flattenNestedFloatArray(r: JsonReader, out: MutableList<Float>) {
        when (r.peek()) {
            JsonReader.Token.BEGIN_ARRAY -> {
                r.beginArray()
                while (r.hasNext()) {
                    flattenNestedFloatArray(r, out)
                }
                r.endArray()
            }
            JsonReader.Token.NUMBER -> out.add(r.nextDouble().toFloat())
            else -> r.skipValue()
        }
    }

    fun normalizeBatchDims(rawDims: LongArray, totalElements: Int): LongArray {
        return when {
            rawDims.isEmpty() -> longArrayOf(1L, totalElements.toLong())
            rawDims.size == 2 -> longArrayOf(1L, rawDims[0], rawDims[1])
            rawDims.size >= 3 -> longArrayOf(1L, rawDims[rawDims.size - 2], rawDims[rawDims.size - 1])
            else -> longArrayOf(1L, totalElements.toLong())
        }
    }

    fun blendVoiceStyleJson(
        primaryJson: String,
        secondaryJson: String,
        primaryWeight: Float
    ): String {
        val a = parseVoiceStyleJson(primaryJson)
        val b = parseVoiceStyleJson(secondaryJson)
        val w1 = primaryWeight.coerceIn(0f, 1f)
        val w2 = 1f - w1

        val blendedTtl = FloatArray(minOf(a.styleTtl.data.size, b.styleTtl.data.size)) { idx ->
            a.styleTtl.data[idx] * w1 + b.styleTtl.data[idx] * w2
        }
        val blendedDp = FloatArray(minOf(a.styleDp.data.size, b.styleDp.data.size)) { idx ->
            a.styleDp.data[idx] * w1 + b.styleDp.data[idx] * w2
        }

        val sb = StringBuilder(blendedTtl.size * 10 + 256)
        sb.append("{\"style_ttl\":{\"dims\":[")
        sb.append(a.styleTtl.dims.joinToString(","))
        sb.append("],\"data\":[")
        for (i in blendedTtl.indices) {
            if (i > 0) sb.append(',')
            sb.append(blendedTtl[i])
        }
        sb.append("]},\"style_dp\":{\"dims\":[")
        sb.append(a.styleDp.dims.joinToString(","))
        sb.append("],\"data\":[")
        for (i in blendedDp.indices) {
            if (i > 0) sb.append(',')
            sb.append(blendedDp[i])
        }
        sb.append("]}}")
        return sb.toString()
    }

    fun computeLatentLength(wavLengthSamples: Long, config: TtsModelConfig): Int {
        val chunkSize = (config.baseChunkSize * config.chunkCompressFactor).coerceAtLeast(1)
        return ceil(wavLengthSamples.toDouble() / chunkSize.toDouble()).toInt().coerceAtLeast(1)
    }

    fun formatBytesReadable(bytes: Long): String {
        if (bytes <= 0L) return "0 KB"
        val kb = bytes / 1024.0
        if (kb < 1024.0) return String.format(java.util.Locale.US, "%.0f KB", kb)
        val mb = kb / 1024.0
        if (mb < 1024.0) return String.format(java.util.Locale.US, "%.1f MB", mb)
        val gb = mb / 1024.0
        return String.format(java.util.Locale.US, "%.2f GB", gb)
    }
}
