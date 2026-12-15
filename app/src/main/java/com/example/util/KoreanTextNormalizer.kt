package com.example.util

import com.squareup.moshi.JsonReader
import okio.Buffer
import java.text.Normalizer
import java.util.Locale

data class MeloModelConfig(
    val sampleRate: Int = 44100,
    val addBlank: Boolean = true
)

data class MeloSymbolsData(
    val symbolToId: Map<String, Int>,
    val languageIdMap: Map<String, Int>,
    val languageToneStartMap: Map<String, Int>
)

data class MeloEncodedSequence(
    val phoneIds: LongArray,
    val toneIds: LongArray,
    val languageIds: LongArray
)

/**
 * Pure-Kotlin helper implementing Korean text normalization, basic Korean phonological G2P rules,
 * Unicode NFD Jamo decomposition, MeloTTS symbols/config JSON parsing, and blank-token interspersing.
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

    private val CHOSEONG = charArrayOf(
        'ㄱ', 'ㄲ', 'ㄴ', 'ㄷ', 'ㄸ', 'ㄹ', 'ㅁ', 'ㅂ', 'ㅃ', 'ㅅ',
        'ㅆ', 'ㅇ', 'ㅈ', 'ㅉ', 'ㅊ', 'ㅋ', 'ㅌ', 'ㅍ', 'ㅎ'
    )
    private val JUNGSEONG = charArrayOf(
        'ㅏ', 'ㅐ', 'ㅑ', 'ㅒ', 'ㅓ', 'ㅔ', 'ㅕ', 'ㅖ', 'ㅗ', 'ㅘ',
        'ㅙ', 'ㅚ', 'ㅛ', 'ㅜ', 'ㅝ', 'ㅞ', 'ㅟ', 'ㅠ', 'ㅡ', 'ㅢ', 'ㅣ'
    )
    private val JONGSEONG = charArrayOf(
        '\u0000', 'ㄱ', 'ㄲ', 'ㄳ', 'ㄴ', 'ㄵ', 'ㄶ', 'ㄷ', 'ㄹ', 'ㄺ',
        'ㄻ', 'ㄼ', 'ㄽ', 'ㄾ', 'ㄿ', 'ㅀ', 'ㅁ', 'ㅂ', 'ㅄ', 'ㅅ',
        'ㅆ', 'ㅇ', 'ㅈ', 'ㅊ', 'ㅋ', 'ㅌ', 'ㅍ', 'ㅎ'
    )

    private val COMPLEX_FINAL_FIRST = mapOf(
        'ㄳ' to 'ㄱ', 'ㄵ' to 'ㄴ', 'ㄶ' to 'ㄴ', 'ㄺ' to 'ㄹ',
        'ㄻ' to 'ㄹ', 'ㄼ' to 'ㄹ', 'ㄽ' to 'ㄹ', 'ㄾ' to 'ㄹ',
        'ㄿ' to 'ㄹ', 'ㅀ' to 'ㄹ', 'ㅄ' to 'ㅂ'
    )

    private val COMPLEX_FINAL_SECOND = mapOf(
        'ㄳ' to 'ㅅ', 'ㄵ' to 'ㅈ', 'ㄶ' to 'ㅎ', 'ㄺ' to 'ㄱ',
        'ㄻ' to 'ㅁ', 'ㄼ' to 'ㅂ', 'ㄽ' to 'ㅅ', 'ㄾ' to 'ㅌ',
        'ㄿ' to 'ㅍ', 'ㅀ' to 'ㅎ', 'ㅄ' to 'ㅅ'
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

    fun chunkKoreanText(rawText: String, maxChunkLength: Int = 80): List<String> {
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

    /**
     * Lightweight Korean phonological rules (liaison, aspiration, nasalization, liquid assimilation,
     * and batchim neutralization) applied across adjacent Hangul syllables before NFD Jamo decomposition.
     */
    fun applyKoreanPhonology(text: String): String {
        if (text.isEmpty()) return text
        val chars = text.toCharArray()
        for (i in 0 until chars.lastIndex) {
            val c1 = chars[i]
            val c2 = chars[i + 1]
            if (c1 !in '\uAC00'..'\uD7A3' || c2 !in '\uAC00'..'\uD7A3') continue

            val s1 = c1.code - 0xAC00
            var cho1 = s1 / (21 * 28)
            var jung1 = (s1 % (21 * 28)) / 28
            var jong1 = s1 % 28

            val s2 = c2.code - 0xAC00
            var cho2 = s2 / (21 * 28)
            val jung2 = (s2 % (21 * 28)) / 28
            val jong2 = s2 % 28

            if (jong1 == 0) continue

            val finalChar = JONGSEONG[jong1]
            val nextInit = CHOSEONG[cho2]

            // 1. ㅎ-final aspiration & drop before ㅇ
            if (finalChar == 'ㅎ' || finalChar == 'ㄶ' || finalChar == 'ㅀ') {
                val remainingFinal = when (finalChar) {
                    'ㄶ' -> 'ㄴ'
                    'ㅀ' -> 'ㄹ'
                    else -> '\u0000'
                }
                val aspirated = when (nextInit) {
                    'ㄱ' -> 'ㅋ'
                    'ㄷ' -> 'ㅌ'
                    'ㅂ' -> 'ㅍ'
                    'ㅈ' -> 'ㅊ'
                    'ㅅ' -> 'ㅆ'
                    'ㅇ' -> if (finalChar == 'ㅎ') 'ㅇ' else if (finalChar == 'ㄶ') 'ㄴ' else 'ㄹ'
                    else -> nextInit
                }
                if (nextInit == 'ㅇ' && (finalChar == 'ㄶ' || finalChar == 'ㅀ')) {
                    jong1 = jongIdx(if (finalChar == 'ㄶ') 'ㄴ' else 'ㄹ')
                } else if (aspirated != nextInit || nextInit == 'ㅇ') {
                    jong1 = jongIdx(remainingFinal)
                    cho2 = choIdx(aspirated)
                }
            } else if (nextInit == 'ㅇ' && finalChar != 'ㅇ') {
                // 2. Liaison (연음): move single or second complex final consonant to next syllable's ㅇ
                val second = COMPLEX_FINAL_SECOND[finalChar]
                if (second != null) {
                    val first = COMPLEX_FINAL_FIRST[finalChar] ?: '\u0000'
                    jong1 = jongIdx(first)
                    cho2 = choIdx(if (second == 'ㅅ') 'ㅆ' else second)
                } else {
                    jong1 = 0
                    cho2 = choIdx(finalChar)
                }
            } else if (nextInit == 'ㅎ') {
                // 3. Aspiration (거센소리되기): ㄱ/ㄷ/ㅂ/ㅈ + ㅎ -> ㅋ/ㅌ/ㅍ/ㅊ
                val asp = when (finalChar) {
                    'ㄱ', 'ㅋ', 'ㄲ', 'ㄺ' -> 'ㅋ'
                    'ㄷ', 'ㅌ', 'ㅅ', 'ㅆ', 'ㅈ', 'ㅊ' -> 'ㅌ'
                    'ㅂ', 'ㅍ', 'ㄼ' -> 'ㅍ'
                    'ㅈ', 'ㄵ' -> 'ㅊ'
                    else -> '\u0000'
                }
                if (asp != '\u0000') {
                    jong1 = when (finalChar) {
                        'ㄺ' -> jongIdx('ㄹ')
                        'ㄼ' -> jongIdx('ㄹ')
                        'ㄵ' -> jongIdx('ㄴ')
                        else -> 0
                    }
                    cho2 = choIdx(asp)
                }
            } else {
                val baseFinal = neutralizeFinal(finalChar)
                // 4. Liquid assimilation (유음화)
                if (baseFinal == 'ㄴ' && nextInit == 'ㄹ') {
                    jong1 = jongIdx('ㄹ')
                } else if (baseFinal == 'ㄹ' && nextInit == 'ㄴ') {
                    cho2 = choIdx('ㄹ')
                } else if (nextInit == 'ㄴ' || nextInit == 'ㅁ') {
                    // 5. Nasalization (비음화)
                    when (baseFinal) {
                        'ㄱ' -> jong1 = jongIdx('ㅇ')
                        'ㄷ' -> jong1 = jongIdx('ㄴ')
                        'ㅂ' -> jong1 = jongIdx('ㅁ')
                    }
                } else if (nextInit == 'ㄹ' && (baseFinal == 'ㄱ' || baseFinal == 'ㅂ' || baseFinal == 'ㅁ' || baseFinal == 'ㅇ')) {
                    // 6. ㄱ/ㅂ/ㅁ/ㅇ + ㄹ -> ㅇ/ㅁ/ㅁ/ㅇ + ㄴ
                    if (baseFinal == 'ㄱ') jong1 = jongIdx('ㅇ')
                    if (baseFinal == 'ㅂ') jong1 = jongIdx('ㅁ')
                    cho2 = choIdx('ㄴ')
                } else if (baseFinal in charArrayOf('ㄱ', 'ㄷ', 'ㅂ') &&
                    nextInit in charArrayOf('ㄱ', 'ㄷ', 'ㅂ', 'ㅅ', 'ㅈ')
                ) {
                    // 7. Tensification (경음화)
                    jong1 = jongIdx(baseFinal)
                    cho2 = choIdx(
                        when (nextInit) {
                            'ㄱ' -> 'ㄲ'
                            'ㄷ' -> 'ㄸ'
                            'ㅂ' -> 'ㅃ'
                            'ㅅ' -> 'ㅆ'
                            'ㅈ' -> 'ㅉ'
                            else -> nextInit
                        }
                    )
                }
            }

            chars[i] = (0xAC00 + (cho1 * 21 + jung1) * 28 + jong1).toChar()
            chars[i + 1] = (0xAC00 + (cho2 * 21 + jung2) * 28 + jong2).toChar()
        }
        return String(chars)
    }

    private fun neutralizeFinal(ch: Char): Char = when (ch) {
        'ㄱ', 'ㄲ', 'ㅋ', 'ㄳ', 'ㄺ' -> 'ㄱ'
        'ㄴ', 'ㄵ', 'ㄶ' -> 'ㄴ'
        'ㄷ', 'ㅌ', 'ㅅ', 'ㅆ', 'ㅈ', 'ㅊ', 'ㅎ' -> 'ㄷ'
        'ㄹ', 'ㄼ', 'ㄽ', 'ㄾ', 'ㄿ', 'ㅀ' -> 'ㄹ'
        'ㅁ', 'ㄻ' -> 'ㅁ'
        'ㅂ', 'ㅍ', 'ㅄ' -> 'ㅂ'
        'ㅇ' -> 'ㅇ'
        else -> ch
    }

    private fun choIdx(c: Char): Int = CHOSEONG.indexOf(c).coerceAtLeast(0)
    private fun jongIdx(c: Char): Int = if (c == '\u0000') 0 else JONGSEONG.indexOf(c).coerceAtLeast(0)

    fun koreanToNfdJamo(text: String): String {
        val phonologized = applyKoreanPhonology(text)
        return Normalizer.normalize(phonologized, Normalizer.Form.NFKD)
    }

    fun parseMeloConfig(jsonString: String): MeloModelConfig {
        var sampleRate = 44100
        var addBlank = true
        val reader = JsonReader.of(Buffer().writeUtf8(jsonString))
        reader.use { r ->
            r.beginObject()
            while (r.hasNext()) {
                when (r.nextName()) {
                    "data" -> {
                        r.beginObject()
                        while (r.hasNext()) {
                            when (r.nextName()) {
                                "sampling_rate" -> sampleRate = r.nextInt()
                                "add_blank" -> addBlank = r.nextBoolean()
                                else -> r.skipValue()
                            }
                        }
                        r.endObject()
                    }
                    "sampling_rate" -> sampleRate = r.nextInt()
                    "add_blank" -> addBlank = r.nextBoolean()
                    else -> r.skipValue()
                }
            }
            r.endObject()
        }
        return MeloModelConfig(sampleRate = sampleRate, addBlank = addBlank)
    }

    fun parseMeloSymbols(jsonString: String): MeloSymbolsData {
        val symbolToId = LinkedHashMap<String, Int>(256)
        val languageIdMap = LinkedHashMap<String, Int>(16)
        val toneStartMap = LinkedHashMap<String, Int>(16)

        val reader = JsonReader.of(Buffer().writeUtf8(jsonString))
        reader.use { r ->
            if (r.peek() == JsonReader.Token.BEGIN_ARRAY) {
                var idx = 0
                r.beginArray()
                while (r.hasNext()) {
                    if (r.peek() == JsonReader.Token.STRING) {
                        symbolToId[r.nextString()] = idx++
                    } else {
                        r.skipValue()
                        idx++
                    }
                }
                r.endArray()
            } else {
                r.beginObject()
                while (r.hasNext()) {
                    when (r.nextName()) {
                        "symbols", "phones" -> readSymbolsCollection(r, symbolToId)
                        "symbol_to_id", "token_to_id", "vocab" -> readStringIntMap(r, symbolToId)
                        "language_id_map", "lang_id_map" -> readStringIntMap(r, languageIdMap)
                        "language_tone_start_map", "tone_start_map" -> readStringIntMap(r, toneStartMap)
                        else -> r.skipValue()
                    }
                }
                r.endObject()
            }
        }

        if (languageIdMap.isEmpty()) {
            languageIdMap["KR"] = 4
        }
        return MeloSymbolsData(
            symbolToId = symbolToId,
            languageIdMap = languageIdMap,
            languageToneStartMap = toneStartMap
        )
    }

    private fun readSymbolsCollection(r: JsonReader, out: MutableMap<String, Int>) {
        when (r.peek()) {
            JsonReader.Token.BEGIN_ARRAY -> {
                var idx = 0
                r.beginArray()
                while (r.hasNext()) {
                    if (r.peek() == JsonReader.Token.STRING) {
                        out[r.nextString()] = idx++
                    } else {
                        r.skipValue()
                        idx++
                    }
                }
                r.endArray()
            }
            JsonReader.Token.BEGIN_OBJECT -> readStringIntMap(r, out)
            else -> r.skipValue()
        }
    }

    private fun readStringIntMap(r: JsonReader, out: MutableMap<String, Int>) {
        if (r.peek() != JsonReader.Token.BEGIN_OBJECT) {
            r.skipValue()
            return
        }
        r.beginObject()
        while (r.hasNext()) {
            val key = r.nextName()
            if (r.peek() == JsonReader.Token.NUMBER) {
                out[key] = r.nextInt()
            } else {
                r.skipValue()
            }
        }
        r.endObject()
    }

    fun intersperse(items: LongArray, blankValue: Long = 0L): LongArray {
        val out = LongArray(items.size * 2 + 1) { blankValue }
        for (i in items.indices) {
            out[i * 2 + 1] = items[i]
        }
        return out
    }

    fun encodeMeloKoreanChunk(
        chunk: String,
        symbols: MeloSymbolsData,
        config: MeloModelConfig
    ): MeloEncodedSequence? {
        val jamoText = koreanToNfdJamo(ensureTerminalPunctuation(chunk))
        val symMap = symbols.symbolToId
        if (symMap.isEmpty()) return null

        val padId = symMap["_"] ?: 0
        val spaceToken = when {
            symMap.containsKey(" ") -> " "
            symMap.containsKey("_") -> "_"
            else -> null
        }

        val rawIds = ArrayList<Long>(jamoText.length + 4)
        rawIds.add(padId.toLong())

        var offset = 0
        while (offset < jamoText.length) {
            val cp = jamoText.codePointAt(offset)
            val chStr = String(Character.toChars(cp))
            val mapped = when {
                symMap.containsKey(chStr) -> symMap[chStr]
                chStr == " " && spaceToken != null -> symMap[spaceToken]
                else -> null
            }
            if (mapped != null) {
                rawIds.add(mapped.toLong())
            }
            offset += Character.charCount(cp)
        }
        rawIds.add(padId.toLong())

        if (rawIds.size <= 2) return null

        val langId = (symbols.languageIdMap["KR"] ?: 4).toLong()
        val toneOffset = (symbols.languageToneStartMap["KR"] ?: 0).toLong()

        val phonesBase = rawIds.toLongArray()
        val tonesBase = LongArray(phonesBase.size) { toneOffset }
        val langsBase = LongArray(phonesBase.size) { langId }

        return if (config.addBlank) {
            MeloEncodedSequence(
                phoneIds = intersperse(phonesBase, 0L),
                toneIds = intersperse(tonesBase, 0L),
                languageIds = intersperse(langsBase, 0L)
            )
        } else {
            MeloEncodedSequence(
                phoneIds = phonesBase,
                toneIds = tonesBase,
                languageIds = langsBase
            )
        }
    }

    fun formatBytesReadable(bytes: Long): String {
        if (bytes <= 0L) return "0 KB"
        val kb = bytes / 1024.0
        if (kb < 1024.0) return String.format(Locale.US, "%.0f KB", kb)
        val mb = kb / 1024.0
        if (mb < 1024.0) return String.format(Locale.US, "%.1f MB", mb)
        val gb = mb / 1024.0
        return String.format(Locale.US, "%.2f GB", gb)
    }
}
