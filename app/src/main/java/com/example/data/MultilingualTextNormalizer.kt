package com.example.data

import java.text.Normalizer

/**
 * Shared multilingual text normalization, tokenization, Hangul Choseong extraction,
 * and character n-gram generation reused by BOTH the Dictionary indexer and Deep Search
 * persistent indexer so expensive preprocessing runs once during indexing rather than
 * on every search query.
 */
object MultilingualTextNormalizer {

    private val CHOSEONG_CHARS = charArrayOf(
        'ㄱ', 'ㄲ', 'ㄴ', 'ㄷ', 'ㄸ', 'ㄹ', 'ㅁ', 'ㅂ', 'ㅃ',
        'ㅅ', 'ㅆ', 'ㅇ', 'ㅈ', 'ㅉ', 'ㅊ', 'ㅋ', 'ㅌ', 'ㅍ', 'ㅎ'
    )

    private val COMPAT_JAMO_MIN = 0x3131
    private val COMPAT_JAMO_MAX = 0x3163
    private val HANGUL_MIN = 0xAC00
    private val HANGUL_MAX = 0xD7A3
    private val DEVANAGARI_MIN = 0x0900
    private val DEVANAGARI_MAX = 0x097F

    private val SEPARATORS_REGEX = Regex("[\\s,./;:!?·•|()\\[\\]{}\"'<>~`@#$%^&*+=\\\\_\\-\t\n\r।॥]+")

    /**
     * Produces a canonical lowercase NFC-normalized string across Korean, English, and Nepali.
     */
    fun normalize(raw: String): String {
        if (raw.isEmpty()) return ""
        val nfc = Normalizer.normalize(raw, Normalizer.Form.NFC)
        val sb = StringBuilder(nfc.length)
        var lastSpace = true
        for (ch in nfc) {
            val code = ch.code
            val mapped = when {
                ch.isWhitespace() || ch == '\u00A0' || ch == '\u200B' || ch == '\u200C' || ch == '\u200D' -> ' '
                ch == '।' || ch == '॥' || ch == '·' || ch == '•' || ch == ',' || ch == ';' || ch == ':' ||
                    ch == '!' || ch == '?' || ch == '.' ||
                    ch == '/' || ch == '|' || ch == '(' || ch == ')' || ch == '[' || ch == ']' -> ' '
                code in 0x0900..0x097F -> normalizeDevanagariChar(ch)
                else -> ch.lowercaseChar()
            }
            if (mapped == ' ') {
                if (!lastSpace) {
                    sb.append(' ')
                    lastSpace = true
                }
            } else {
                sb.append(mapped)
                lastSpace = false
            }
        }
        val len = sb.length
        if (len > 0 && sb[len - 1] == ' ') sb.setLength(len - 1)
        return sb.toString()
    }

    /**
     * Lightweight Nepali/Devanagari orthographic folding so minor vowel/sibilant spelling
     * differences (e.g. ई/इ, ऊ/उ, व/ब, श/ष/स, ण/न) match consistently.
     */
    fun normalizeDevanagariChar(ch: Char): Char = when (ch) {
        'ई' -> 'इ'
        'ी' -> 'ि'
        'ऊ' -> 'उ'
        'ू' -> 'ु'
        'श', 'ष' -> 'स'
        'व' -> 'ब'
        'ण' -> 'न'
        else -> ch
    }

    /**
     * Extracts Korean initial consonants (Choseong) from precomposed Hangul syllables
     * and standalone compatibility Choseong characters.
     */
    fun extractChoseong(text: String): String {
        if (text.isEmpty()) return ""
        val sb = StringBuilder(text.length)
        for (ch in text) {
            val code = ch.code
            if (code in HANGUL_MIN..HANGUL_MAX) {
                val initialIndex = (code - HANGUL_MIN) / (21 * 28)
                sb.append(CHOSEONG_CHARS[initialIndex])
            } else if (ch in CHOSEONG_CHARS) {
                sb.append(ch)
            }
        }
        return sb.toString()
    }

    fun isPureChoseong(query: String): Boolean {
        val cleaned = query.replace(" ", "")
        return cleaned.isNotEmpty() && cleaned.all { it in CHOSEONG_CHARS }
    }

    fun isHangulOrJamo(ch: Char): Boolean {
        val code = ch.code
        return code in HANGUL_MIN..HANGUL_MAX || code in COMPAT_JAMO_MIN..COMPAT_JAMO_MAX
    }

    fun hasHangulOrJamo(text: String): Boolean = text.any { isHangulOrJamo(it) }

    fun hasDevanagari(text: String): Boolean = text.any { it.code in DEVANAGARI_MIN..DEVANAGARI_MAX }

    /**
     * Splits normalized text into unique searchable tokens across Korean, English, and Nepali.
     */
    fun tokenize(text: String, maxTokens: Int = 64): List<String> {
        val norm = normalize(text)
        if (norm.isEmpty()) return emptyList()
        val seen = LinkedHashSet<String>(16)
        val parts = norm.split(SEPARATORS_REGEX)
        for (p in parts) {
            if (p.isEmpty()) continue
            if (seen.size >= maxTokens) break
            seen.add(p)
        }
        return seen.toList()
    }

    /**
     * Extracts compact character n-grams (bigrams for 2-char Korean/Devanagari tokens or short words,
     * trigrams for tokens length >= 3) for fast persistent inverted-index fuzzy & partial retrieval.
     *
     * Capped per document to keep the SQLite index compact and fast to build.
     */
    fun extractSearchNgrams(
        text: String,
        maxGrams: Int = 40
    ): Set<String> {
        val norm = normalize(text)
        if (norm.isEmpty()) return emptySet()
        val out = LinkedHashSet<String>(24)
        val tokens = norm.split(' ')
        for (tok in tokens) {
            if (out.size >= maxGrams) break
            val len = tok.length
            if (len < 2) continue
            val isCjkOrDeva = tok.any { isHangulOrJamo(it) || it.code in DEVANAGARI_MIN..DEVANAGARI_MAX }
            if (isCjkOrDeva || len <= 3) {
                for (i in 0..len - 2) {
                    if (out.size >= maxGrams) break
                    out.add(tok.substring(i, i + 2))
                }
            }
            if (len >= 3) {
                for (i in 0..len - 3) {
                    if (out.size >= maxGrams) break
                    out.add(tok.substring(i, i + 3))
                }
            }
        }
        return out
    }

    /**
     * Extracts query n-grams for looking up candidates in `search_ngrams`.
     * Returns most selective (longest, non-duplicate) grams first.
     */
    fun extractQueryNgrams(rawQuery: String, maxGrams: Int = 6): List<String> {
        val norm = normalize(rawQuery)
        if (norm.isEmpty()) return emptyList()
        val trigrams = LinkedHashSet<String>(8)
        val bigrams = LinkedHashSet<String>(8)
        for (tok in norm.split(' ')) {
            val len = tok.length
            if (len < 2) continue
            if (len >= 3) {
                for (i in 0..len - 3) {
                    trigrams.add(tok.substring(i, i + 3))
                }
            } else {
                bigrams.add(tok)
            }
        }
        val combined = ArrayList<String>(maxGrams)
        for (g in trigrams) {
            if (combined.size >= maxGrams) break
            combined.add(g)
        }
        if (combined.isEmpty()) {
            for (g in bigrams) {
                if (combined.size >= maxGrams) break
                combined.add(g)
            }
        }
        return combined
    }

    /**
     * Computes exclusive upper bound string for B-tree prefix range scans:
     * `col >= prefix AND col < nextPrefixBound(prefix)`.
     */
    fun nextPrefixBound(prefix: String): String? {
        if (prefix.isEmpty()) return null
        val chars = prefix.toCharArray()
        for (i in chars.indices.reversed()) {
            if (chars[i] < Char.MAX_VALUE) {
                chars[i] = (chars[i].code + 1).toChar()
                return String(chars, 0, i + 1)
            }
        }
        return null
    }
}
