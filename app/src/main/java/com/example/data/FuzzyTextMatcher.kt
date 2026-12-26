package com.example.data

import kotlin.math.abs
import kotlin.math.min

/**
 * High-speed multilingual text normalization, Hangul Jamo decomposition,
 * Nepali Devanagari equivalence folding, and bounded Damerau-Levenshtein
 * fuzzy matching shared across DeepSearchIndex, SearchIntelligence, and HighlightedText.
 */
object FuzzyTextMatcher {

    private val INITIAL_JAMO = charArrayOf(
        'ㄱ', 'ㄲ', 'ㄴ', 'ㄷ', 'ㄸ', 'ㄹ', 'ㅁ', 'ㅂ', 'ㅃ',
        'ㅅ', 'ㅆ', 'ㅇ', 'ㅈ', 'ㅉ', 'ㅊ', 'ㅋ', 'ㅌ', 'ㅍ', 'ㅎ'
    )

    private val MEDIAL_JAMO_STRINGS = arrayOf(
        "ㅏ", "ㅐ", "ㅑ", "ㅒ", "ㅓ", "ㅔ", "ㅕ", "ㅖ", "ㅗ", "ㅗㅏ",
        "ㅗㅐ", "ㅗㅣ", "ㅛ", "ㅜ", "ㅜㅓ", "ㅜㅔ", "ㅜㅣ", "ㅠ", "ㅡ", "ㅡㅣ", "ㅣ"
    )

    private val FINAL_JAMO_STRINGS = arrayOf(
        "", "ㄱ", "ㄲ", "ㄱㅅ", "ㄴ", "ㄴㅈ", "ㄴㅎ", "ㄷ", "ㄹ", "ㄹㄱ",
        "ㄹㅁ", "ㄹㅂ", "ㄹㅅ", "ㄹㅌ", "ㄹㅍ", "ㄹㅎ", "ㅁ", "ㅂ", "ㅂㅅ", "ㅅ",
        "ㅆ", "ㅇ", "ㅈ", "ㅊ", "ㅋ", "ㅌ", "ㅍ", "ㅎ"
    )

    private val TOKEN_SPLIT_REGEX = Regex("[\\s,/;|•·()\\[\\]{}\"':!?~→↔\\-_.+]+")

    fun hasHangulOrJamo(text: String): Boolean {
        for (i in 0 until text.length) {
            val c = text[i].code
            if (c in 0xAC00..0xD7A3 || c in 0x3131..0x3163) return true
        }
        return false
    }

    fun hasDevanagari(text: String): Boolean {
        for (i in 0 until text.length) {
            if (text[i].code in 0x0900..0x097F) return true
        }
        return false
    }

    fun isStandaloneJamo(ch: Char): Boolean = ch.code in 0x3131..0x3163

    private fun appendCompatibilityJamo(ch: Char, out: StringBuilder) {
        when (ch) {
            'ㅘ' -> out.append("ㅗㅏ")
            'ㅙ' -> out.append("ㅗㅐ")
            'ㅚ' -> out.append("ㅗㅣ")
            'ㅝ' -> out.append("ㅜㅓ")
            'ㅞ' -> out.append("ㅜㅔ")
            'ㅟ' -> out.append("ㅜㅣ")
            'ㅢ' -> out.append("ㅡㅣ")
            'ㄳ' -> out.append("ㄱㅅ")
            'ㄵ' -> out.append("ㄴㅈ")
            'ㄶ' -> out.append("ㄴㅎ")
            'ㄺ' -> out.append("ㄹㄱ")
            'ㄻ' -> out.append("ㄹㅁ")
            'ㄼ' -> out.append("ㄹㅂ")
            'ㄽ' -> out.append("ㄹㅅ")
            'ㄾ' -> out.append("ㄹㅌ")
            'ㄿ' -> out.append("ㄹㅍ")
            'ㅀ' -> out.append("ㄹㅎ")
            'ㅄ' -> out.append("ㅂㅅ")
            else -> out.append(ch)
        }
    }

    /**
     * Decomposes Hangul syllables and compatibility Jamo (including compound vowels/finals)
     * into a flat Jamo string. Non-Hangul chars are preserved lowercased.
     */
    fun decomposeHangulToJamo(text: String): String {
        if (text.isEmpty() || !hasHangulOrJamo(text)) return ""
        val sb = StringBuilder(text.length * 3)
        for (i in 0 until text.length) {
            val ch = text[i]
            val code = ch.code
            when {
                code in 0xAC00..0xD7A3 -> {
                    val offset = code - 0xAC00
                    val ini = offset / (21 * 28)
                    val med = (offset % (21 * 28)) / 28
                    val fin = offset % 28
                    sb.append(INITIAL_JAMO[ini])
                    sb.append(MEDIAL_JAMO_STRINGS[med])
                    if (fin > 0) sb.append(FINAL_JAMO_STRINGS[fin])
                }
                code in 0x3131..0x3163 -> appendCompatibilityJamo(ch, sb)
                !ch.isWhitespace() -> sb.append(ch.lowercaseChar())
            }
        }
        return sb.toString()
    }

    /**
     * Extracts Jamo per Hangul run (word/clause of Hangul syllables + standalone Jamo) along with
     * syllable-start boundaries inside the Jamo string so incomplete queries like "감ㅅ" match
     * "감사합니다" only at genuine syllable starts (zero mid-syllable noise).
     */
    fun extractHangulRunJamo(hangulRun: String): Pair<String, IntArray> {
        val sb = StringBuilder(hangulRun.length * 3)
        val boundaries = IntArray(hangulRun.length)
        var bCount = 0
        for (i in 0 until hangulRun.length) {
            val ch = hangulRun[i]
            val code = ch.code
            when {
                code in 0xAC00..0xD7A3 -> {
                    boundaries[bCount++] = sb.length
                    val offset = code - 0xAC00
                    val ini = offset / (21 * 28)
                    val med = (offset % (21 * 28)) / 28
                    val fin = offset % 28
                    sb.append(INITIAL_JAMO[ini])
                    sb.append(MEDIAL_JAMO_STRINGS[med])
                    if (fin > 0) sb.append(FINAL_JAMO_STRINGS[fin])
                }
                code in 0x3131..0x3163 -> {
                    boundaries[bCount++] = sb.length
                    appendCompatibilityJamo(ch, sb)
                }
            }
        }
        return sb.toString() to boundaries.copyOf(bCount)
    }

    /**
     * Checks if an incomplete Hangul query ending in standalone Jamo (e.g. "감ㅅ", "한ㄱ", "먹ㄱ")
     * matches any syllable-aligned position in [text].
     */
    fun matchesIncompleteHangulJamo(text: String, qJamo: String): Boolean {
        if (qJamo.length < 2 || !hasHangulOrJamo(text)) return false
        var i = 0
        val n = text.length
        while (i < n) {
            val c = text[i].code
            if (c in 0xAC00..0xD7A3 || c in 0x3131..0x3163) {
                val start = i
                i++
                while (i < n) {
                    val c2 = text[i].code
                    if (c2 in 0xAC00..0xD7A3 || c2 in 0x3131..0x3163) i++ else break
                }
                val (runJamo, boundaries) = extractHangulRunJamo(text.substring(start, i))
                for (bIdx in boundaries) {
                    if (bIdx + qJamo.length <= runJamo.length &&
                        runJamo.regionMatches(bIdx, qJamo, 0, qJamo.length)
                    ) {
                        return true
                    }
                }
            } else {
                i++
            }
        }
        return false
    }

    /**
     * 1-to-1 Nepali Devanagari character folding for common spelling variations:
     * श/ष -> स, व -> ब, ी -> ि, ई -> इ, ू -> ु, ऊ -> उ, ँ -> ं.
     * Preserves 1-to-1 string indices when there are no nukta/ZWJ removals so HighlightedText
     * aligns directly onto the original text. Returns empty string if input has no Devanagari.
     */
    fun normalizeNepaliPreservingLength(text: String): String {
        if (text.isEmpty() || !hasDevanagari(text)) return ""
        val sb = StringBuilder(text.length)
        for (i in 0 until text.length) {
            val ch = text[i]
            val mapped = when (ch) {
                'श', 'ष' -> 'स'
                'व' -> 'ब'
                'ी' -> 'ि'
                'ई' -> 'इ'
                'ू' -> 'ु'
                'ऊ' -> 'उ'
                'ँ' -> 'ं'
                else -> ch.lowercaseChar()
            }
            sb.append(mapped)
        }
        return sb.toString()
    }

    /**
     * Extracts clean unique searchable word tokens from text (for fast pre-indexed fuzzy lookup).
     * Includes Hangul words, English/Latin words, and normalized Nepali words (>= 3 chars).
     */
    fun extractFuzzyTokens(vararg sources: String, maxTokens: Int = 18): Array<String> {
        val seen = LinkedHashSet<String>(maxTokens)
        for (src in sources) {
            if (src.isBlank()) continue
            val parts = src.lowercase().split(TOKEN_SPLIT_REGEX)
            for (raw in parts) {
                val clean = if (hasDevanagari(raw)) {
                    normalizeNepaliPreservingLength(raw).ifEmpty { raw }
                } else {
                    raw
                }
                if (clean.length >= 2) {
                    val keep = if (hasHangulOrJamo(clean)) clean.length >= 2 else clean.length >= 3
                    if (keep) {
                        seen.add(clean)
                        if (seen.size >= maxTokens) return seen.toTypedArray()
                    }
                }
            }
        }
        return if (seen.isEmpty()) emptyArray() else seen.toTypedArray()
    }

    /**
     * Bounded Damerau-Levenshtein (Optimal String Alignment) distance supporting adjacent
     * character transpositions (e.g. "appel" <-> "apple", "dgo" <-> "dog") in O(lenA * lenB)
     * with early exit when row minimum exceeds [maxDistance].
     */
    fun damerauLevenshteinBounded(a: String, b: String, maxDistance: Int): Int {
        if (a == b) return 0
        val lenA = a.length
        val lenB = b.length
        if (abs(lenA - lenB) > maxDistance) return maxDistance + 1
        if (lenA == 0) return if (lenB <= maxDistance) lenB else maxDistance + 1
        if (lenB == 0) return if (lenA <= maxDistance) lenA else maxDistance + 1

        var prevPrev = IntArray(lenB + 1)
        var prev = IntArray(lenB + 1) { it }
        var curr = IntArray(lenB + 1)

        for (i in 1..lenA) {
            curr[0] = i
            var rowMin = i
            val ca = a[i - 1]
            val prevCa = if (i > 1) a[i - 2] else '\u0000'
            for (j in 1..lenB) {
                val cb = b[j - 1]
                val cost = if (ca == cb) 0 else 1
                var best = min(
                    min(curr[j - 1] + 1, prev[j] + 1),
                    prev[j - 1] + cost
                )
                if (i > 1 && j > 1 && ca == b[j - 2] && prevCa == cb) {
                    val trans = prevPrev[j - 2] + 1
                    if (trans < best) best = trans
                }
                curr[j] = best
                if (best < rowMin) rowMin = best
            }
            if (rowMin > maxDistance) return maxDistance + 1
            val tmp = prevPrev
            prevPrev = prev
            prev = curr
            curr = tmp
        }
        return prev[lenB]
    }

    /**
     * Checks whether [qToken] and [candToken] match via strict, noise-safe fuzzy rules
     * tailored per script (Hangul Jamo, Devanagari, Latin).
     * Returns match quality tier: 0 = no match, 1 = high confidence (dist 1 / prefix / transposition),
     * 2 = medium confidence (dist 2 on longer words).
     */
    fun fuzzyTokenQuality(qToken: String, candToken: String): Int {
        if (qToken == candToken) return 1
        val qHangul = hasHangulOrJamo(qToken)
        val cHangul = hasHangulOrJamo(candToken)
        if (qHangul || cHangul) {
            if (!(qHangul && cHangul)) return 0
            val qJ = decomposeHangulToJamo(qToken)
            val cJ = decomposeHangulToJamo(candToken)
            if (qJ.length < 4 || cJ.length < 4) return 0
            if (cJ.startsWith(qJ)) return 1
            if (qJ.length <= 5) {
                // 2-syllable words: require shared first consonant+vowel (at least 2 Jamo prefix)
                // so "감서"->"감사" & "사가"->"사과" match while "가다" never pollutes with "거다"/"고다".
                if (qJ[0] != cJ[0] || qJ[1] != cJ[1]) return 0
                val d = damerauLevenshteinBounded(qJ, cJ, 1)
                return if (d <= 1) 1 else 0
            }
            if (qJ[0] != cJ[0]) return 0
            val maxD = if (qJ.length >= 8 && cJ.length >= 8) 2 else 1
            val d = damerauLevenshteinBounded(qJ, cJ, maxD)
            return when {
                d == 1 -> 1
                d == 2 && maxD == 2 -> 2
                else -> 0
            }
        }

        // Devanagari or Latin
        val qDeva = hasDevanagari(qToken)
        val cDeva = hasDevanagari(candToken)
        if (qDeva != cDeva) return 0

        val qNorm = if (qDeva) normalizeNepaliPreservingLength(qToken).ifEmpty { qToken } else qToken
        val cNorm = if (cDeva) normalizeNepaliPreservingLength(candToken).ifEmpty { candToken } else candToken
        if (qNorm == cNorm) return 1
        if (cNorm.startsWith(qNorm) && qNorm.length >= 3) return 1

        val qLen = qNorm.length
        val cLen = cNorm.length
        if (qLen < 3 || cLen < 3) return 0

        if (qLen == 3) {
            // 3-char queries: allow adjacent transposition (e.g. "dgo"->"dog") or 4-char insertion ("fod"->"food")
            if (cLen == 3) {
                val isTranspose = (qNorm[0] == cNorm[0] && qNorm[1] == cNorm[2] && qNorm[2] == cNorm[1]) ||
                    (qNorm[0] == cNorm[1] && qNorm[1] == cNorm[0] && qNorm[2] == cNorm[2])
                return if (isTranspose) 1 else 0
            }
            if (cLen == 4 && qNorm[0] == cNorm[0]) {
                return if (damerauLevenshteinBounded(qNorm, cNorm, 1) == 1) 1 else 0
            }
            return 0
        }

        if (qLen == 4) {
            val d = damerauLevenshteinBounded(qNorm, cNorm, 1)
            if (d > 1) return 0
            // Allow insertion/deletion/transposition cleanly (aple->apple, doog->dog, wrok->work);
            // for same-length substitution require matching first AND last char (avoids book->look/cook/took/boot)
            if (cLen != 4) return 1
            if (isSingleAdjacentTransposition(qNorm, cNorm)) return 1
            return if (qNorm[0] == cNorm[0] && qNorm[3] == cNorm[3]) 1 else 0
        }

        // qLen >= 5
        val maxD = if (qLen >= 8 && cLen >= 7) 2 else 1
        val d = damerauLevenshteinBounded(qNorm, cNorm, maxD)
        if (d > maxD) return 0
        if (qLen == 5 && cLen == 5 && d == 1 && !isSingleAdjacentTransposition(qNorm, cNorm)) {
            // Same-length 5-char pure substitution must share first char (avoids stray unrelated 5-char substitutions)
            if (qNorm[0] != cNorm[0]) return 0
        }
        if (d == 2 && qNorm[0] != cNorm[0]) return 0
        return if (d <= 1) 1 else 2
    }

    private fun isSingleAdjacentTransposition(a: String, b: String): Boolean {
        if (a.length != b.length) return false
        var diffIdx = -1
        var i = 0
        while (i < a.length) {
            if (a[i] != b[i]) {
                if (diffIdx != -1) return false
                if (i + 1 < a.length && a[i] == b[i + 1] && a[i + 1] == b[i]) {
                    diffIdx = i
                    i += 2
                    continue
                }
                return false
            }
            i++
        }
        return diffIdx != -1
    }

    /**
     * Checks whether any token in [candTokens] matches [qToken] directly (substring) or fuzzily.
     * Used for multi-word queries like "korean gramar".
     */
    fun tokenMatchesAnySmart(qToken: String, qJamo: String, qNepaliNorm: String, candTokens: Array<String>, allLower: String, nepaliAllNorm: String): Int {
        if (qToken.length == 1) {
            if (hasBoundedToken(allLower, qToken)) return 2
        } else {
            if (allLower.contains(qToken)) return 2
        }
        if (qNepaliNorm.isNotEmpty() && nepaliAllNorm.contains(qNepaliNorm)) return 2
        if (qJamo.isNotEmpty() && qToken.any { isStandaloneJamo(it) } && matchesIncompleteHangulJamo(allLower, qJamo)) return 2
        for (c in candTokens) {
            if (fuzzyTokenQuality(qToken, c) > 0) return 1
        }
        return 0
    }

    private fun hasBoundedToken(haystackLower: String, tok: String): Boolean {
        var pos = haystackLower.indexOf(tok)
        val tLen = tok.length
        while (pos >= 0) {
            val beforeOk = pos == 0 || !haystackLower[pos - 1].isLetterOrDigit()
            val end = pos + tLen
            val afterOk = end >= haystackLower.length || !haystackLower[end].isLetterOrDigit()
            if (beforeOk && afterOk) return true
            pos = haystackLower.indexOf(tok, pos + 1)
        }
        return false
    }

    /**
     * Lightweight smart check for arbitrary visible or candidate text strings (used in HighlightedText & snippets).
     */
    fun containsSmartMatch(text: String, qLower: String, tokens: List<String>): Boolean {
        if (text.isEmpty() || qLower.isEmpty()) return false
        val tLower = text.lowercase()
        if (tLower.contains(qLower)) return true
        val nepQ = normalizeNepaliPreservingLength(qLower)
        val nepT = if (nepQ.isNotEmpty()) normalizeNepaliPreservingLength(tLower) else ""
        if (nepQ.isNotEmpty() && nepT.contains(nepQ)) return true

        val hasIncompleteJamo = hasHangulOrJamo(qLower) && qLower.any { isStandaloneJamo(it) }
        val qJamo = if (hasIncompleteJamo) decomposeHangulToJamo(qLower) else ""
        if (hasIncompleteJamo && qJamo.length >= 2 && matchesIncompleteHangulJamo(tLower, qJamo)) return true

        val candTokens = extractFuzzyTokens(tLower, maxTokens = 48)
        if (tokens.size <= 1) {
            return candTokens.any { fuzzyTokenQuality(qLower, it) > 0 }
        }
        return tokens.all { tok ->
            val tokNep = normalizeNepaliPreservingLength(tok)
            val tokJ = if (hasHangulOrJamo(tok) && tok.any { isStandaloneJamo(it) }) decomposeHangulToJamo(tok) else ""
            tLower.contains(tok) ||
                (tokNep.isNotEmpty() && nepT.contains(tokNep)) ||
                (tokJ.length >= 2 && matchesIncompleteHangulJamo(tLower, tokJ)) ||
                candTokens.any { fuzzyTokenQuality(tok, it) > 0 }
        }
    }
}
