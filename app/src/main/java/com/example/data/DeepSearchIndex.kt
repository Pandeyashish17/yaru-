package com.example.data

import com.example.model.GrammarItem
import com.example.model.VocabularyWord

/**
 * Reusable precomputed lowercase entry so deep search avoids repeated
 * lowercase/join/choseong allocations on every query.
 */
internal class IndexedEntry<T>(
    val item: T,
    val primaryLower: String,
    val secondaryLower: String,
    val allLower: String,
    val primaryLength: Int = primaryLower.length,
    val choseongLower: String = "",
    val boost: Int = 0
)

internal class ScoredHit<T>(
    val score: Int,
    val tieLen: Int,
    val item: T
)

internal object DeepSearchIndex {

    val WHITESPACE_REGEX = Regex("\\s+")
    private val MD_NOISE_REGEX = Regex("(\\*\\*|`|#+\\s*|\\|)")
    private val MULTI_SPACE_REGEX = Regex("[ \\t]{2,}")

    /** Fast check for whether [tokens] (size >= 2) are all present inside [haystackLower]. */
    fun allTokensPresent(haystackLower: String, tokens: List<String>): Boolean {
        for (i in tokens.indices) {
            if (!haystackLower.contains(tokens[i])) return false
        }
        return true
    }

    /** Fast check for whether [qLower], [qChoseong], or all [tokens] match inside a single [field]. */
    fun fieldMatchesLower(
        fieldLower: String,
        qLower: String,
        tokens: List<String>,
        qChoseong: String = "",
        fieldChoseong: String = ""
    ): Boolean {
        if (fieldLower.isEmpty()) return false
        if (fieldLower.contains(qLower)) return true
        if (qChoseong.isNotEmpty() && fieldChoseong.contains(qChoseong)) return true
        if (tokens.size > 1 && allTokensPresent(fieldLower, tokens)) return true
        return false
    }

    /**
     * Computes a relevance score for [entry] once (never inside a sort comparator).
     * Returns 0 if the entry does not match.
     */
    fun <T> scoreEntry(
        entry: IndexedEntry<T>,
        qLower: String,
        tokens: List<String>,
        qChoseong: String
    ): Int {
        val p = entry.primaryLower
        val s = entry.secondaryLower
        val a = entry.allLower

        // Fast reject on combined pre-lowercased blob unless pure Choseong query
        val directInAll = a.contains(qLower)
        if (!directInAll) {
            if (qChoseong.isNotEmpty()) {
                val ch = entry.choseongLower
                if (ch.isNotEmpty()) {
                    if (ch == qChoseong) return 96 + entry.boost
                    if (ch.startsWith(qChoseong)) return 86 + entry.boost
                    if (ch.contains(qChoseong)) return 68 + entry.boost
                }
            }
            if (tokens.size > 1 && allTokensPresent(a, tokens)) {
                return (if (allTokensPresent(p, tokens)) 56 else if (allTokensPresent(s, tokens)) 40 else 22) + entry.boost
            }
            return 0
        }

        // Exact & prefix matches in primary (Korean / title)
        if (p == qLower) return 140 + entry.boost
        if (p.startsWith(qLower)) return 108 + entry.boost

        // Exact / prefix segment match in secondary meanings (comma / slash / semicolon separated)
        if (s.isNotEmpty() && s.contains(qLower)) {
            if (matchesMeaningSegmentExact(s, qLower)) return 118 + entry.boost
            if (matchesMeaningSegmentPrefix(s, qLower)) return 94 + entry.boost
        }

        // Word-boundary or substring match in primary
        if (p.contains(qLower)) {
            return (if (isWordBoundaryMatch(p, qLower)) 86 else 72) + entry.boost
        }

        // Word-boundary or substring match in secondary (visible meanings)
        if (s.contains(qLower)) {
            return (if (isWordBoundaryMatch(s, qLower)) 66 else 52) + entry.boost
        }

        // Match inside deep/hidden field (explanation, literal meaning, note, example, option, etc.)
        return (if (isWordBoundaryMatch(a, qLower)) 36 else 26) + entry.boost
    }

    private fun matchesMeaningSegmentExact(textLower: String, qLower: String): Boolean {
        val qLen = qLower.length
        var start = 0
        val n = textLower.length
        while (start < n) {
            var end = start
            while (end < n) {
                val c = textLower[end]
                if (c == ',' || c == '/' || c == ';' || c == '·' || c == '•' || c == '\n') break
                end++
            }
            var s = start
            var e = end
            while (s < e && textLower[s] == ' ') s++
            while (e > s && textLower[e - 1] == ' ') e--
            if (e - s == qLen && textLower.regionMatches(s, qLower, 0, qLen)) return true
            start = end + 1
        }
        return false
    }

    private fun matchesMeaningSegmentPrefix(textLower: String, qLower: String): Boolean {
        val qLen = qLower.length
        var start = 0
        val n = textLower.length
        while (start < n) {
            var end = start
            while (end < n) {
                val c = textLower[end]
                if (c == ',' || c == '/' || c == ';' || c == '·' || c == '•' || c == '\n') break
                end++
            }
            var s = start
            while (s < end && textLower[s] == ' ') s++
            if (end - s >= qLen && textLower.regionMatches(s, qLower, 0, qLen)) return true
            start = end + 1
        }
        return false
    }

    private fun isWordBoundaryMatch(textLower: String, qLower: String): Boolean {
        val idx = textLower.indexOf(qLower)
        if (idx < 0) return false
        val beforeOk = idx == 0 || !textLower[idx - 1].isLetterOrDigit()
        val end = idx + qLower.length
        val afterOk = end >= textLower.length || !textLower[end].isLetterOrDigit()
        return beforeOk && afterOk
    }

    /** Sorts pre-scored hits descending by score, then ascending by title length, returning unwrapped items. */
    fun <T> unwrapSorted(hits: List<ScoredHit<T>>): List<T> {
        if (hits.size <= 1) return hits.map { it.item }
        val sorted = hits.toMutableList()
        sorted.sortWith(
            Comparator { a, b ->
                val cmp = b.score.compareTo(a.score)
                if (cmp != 0) cmp else a.tieLen.compareTo(b.tieLen)
            }
        )
        return ArrayList<T>(sorted.size).apply {
            for (h in sorted) add(h.item)
        }
    }

    /**
     * Extracts the exact sentence or line from [rawText] that contains [qLower]
     * (or the first matching token in [tokens] for multi-word queries).
     */
    fun extractExactSentence(
        rawText: String,
        qLower: String,
        tokens: List<String>,
        maxChars: Int = 220
    ): String {
        if (rawText.isBlank()) return ""
        val cleanedFull = cleanForSnippet(rawText)
        val lower = cleanedFull.lowercase()
        var idx = lower.indexOf(qLower)
        var matchLen = qLower.length
        if (idx < 0 && tokens.isNotEmpty()) {
            for (t in tokens) {
                val ti = lower.indexOf(t)
                if (ti >= 0) {
                    idx = ti
                    matchLen = t.length
                    break
                }
            }
        }
        if (idx < 0) {
            return cleanedFull.replace('\n', ' ').trim().let {
                if (it.length > maxChars) it.take(maxChars).trimEnd() + "…" else it
            }
        }

        // Expand backwards to sentence boundary
        var sentStart = idx
        while (sentStart > 0) {
            val ch = cleanedFull[sentStart - 1]
            if (ch == '\n' || ch == '।' || ch == '!' || ch == '?' ||
                (ch == '.' && (sentStart < cleanedFull.length && cleanedFull[sentStart] == ' '))
            ) {
                break
            }
            sentStart--
        }
        // Expand forwards to sentence boundary (include terminal punctuation)
        var sentEnd = (idx + matchLen).coerceAtMost(cleanedFull.length)
        while (sentEnd < cleanedFull.length) {
            val ch = cleanedFull[sentEnd]
            if (ch == '\n') break
            if (ch == '।' || ch == '!' || ch == '?') {
                sentEnd++
                break
            }
            if (ch == '.' && (sentEnd + 1 >= cleanedFull.length || cleanedFull[sentEnd + 1] == ' ' || cleanedFull[sentEnd + 1] == '\n')) {
                sentEnd++
                break
            }
            sentEnd++
        }

        var sentence = cleanedFull.substring(sentStart, sentEnd).replace('\n', ' ').trim()
        if (sentence.startsWith("- ") || sentence.startsWith("* ")) {
            sentence = sentence.drop(2).trim()
        }
        if (sentence.length <= maxChars) return sentence

        // Sentence is longer than maxChars: take a clean word-boundary window centered on the match
        val relIdx = sentence.lowercase().indexOf(qLower).takeIf { it >= 0 }
            ?: tokens.firstNotNullOfOrNull { sentence.lowercase().indexOf(it).takeIf { p -> p >= 0 } }
            ?: 0
        var winStart = (relIdx - 65).coerceAtLeast(0)
        var winEnd = (relIdx + matchLen + 120).coerceAtMost(sentence.length)
        if (winStart > 0) {
            val nextSpace = sentence.indexOf(' ', winStart)
            if (nextSpace in winStart..(relIdx - 10)) winStart = nextSpace + 1
        }
        if (winEnd < sentence.length) {
            val prevSpace = sentence.lastIndexOf(' ', winEnd)
            if (prevSpace > relIdx + matchLen) winEnd = prevSpace
        }
        val prefix = if (winStart > 0) "…" else ""
        val suffix = if (winEnd < sentence.length) "…" else ""
        return prefix + sentence.substring(winStart, winEnd).trim() + suffix
    }

    private fun cleanForSnippet(raw: String): String {
        if (!raw.contains('*') && !raw.contains('`') && !raw.contains('#') && !raw.contains('|')) {
            return raw
        }
        val noMd = MD_NOISE_REGEX.replace(raw, " ")
        return MULTI_SPACE_REGEX.replace(noMd, " ")
    }

    /**
     * Checks whether the match is already visible inside [visibleParts].
     * If NOT visible on the card face, searches [candidates] (label to text) and returns
     * the exact matching sentence so every result card always shows where the query matched.
     */
    fun findHiddenMatchSnippet(
        visibleText: String,
        qLower: String,
        tokens: List<String>,
        candidates: List<Pair<String, String>>,
        forceShowEvenIfVisible: Boolean = false
    ): String? {
        if (!forceShowEvenIfVisible && visibleText.isNotEmpty()) {
            val visLower = visibleText.lowercase()
            if (visLower.contains(qLower) || (tokens.size > 1 && allTokensPresent(visLower, tokens))) {
                return null
            }
        }
        // Pass 1: exact phrase match in a candidate field
        for ((label, text) in candidates) {
            if (text.isBlank()) continue
            if (text.lowercase().contains(qLower)) {
                val sentence = extractExactSentence(text, qLower, tokens)
                if (sentence.isNotEmpty()) {
                    return if (label.isNotEmpty()) "$label: $sentence" else sentence
                }
            }
        }
        // Pass 2: multi-token match in a single candidate field
        if (tokens.size > 1) {
            for ((label, text) in candidates) {
                if (text.isBlank()) continue
                val tLower = text.lowercase()
                if (allTokensPresent(tLower, tokens)) {
                    val sentence = extractExactSentence(text, qLower, tokens)
                    if (sentence.isNotEmpty()) {
                        return if (label.isNotEmpty()) "$label: $sentence" else sentence
                    }
                }
            }
            // Pass 3: any single token match so user still sees relevant context
            for ((label, text) in candidates) {
                if (text.isBlank()) continue
                val tLower = text.lowercase()
                if (tokens.any { tLower.contains(it) }) {
                    val sentence = extractExactSentence(text, qLower, tokens)
                    if (sentence.isNotEmpty()) {
                        return if (label.isNotEmpty()) "$label: $sentence" else sentence
                    }
                }
            }
        }
        return null
    }

    /** Builds indexed entries for grammar items (preserving exact item references for bookmark state). */
    fun buildGrammarIndex(items: List<GrammarItem>): List<IndexedEntry<GrammarItem>> {
        val out = ArrayList<IndexedEntry<GrammarItem>>(items.size)
        for (item in items) {
            val pLower = item.koreanWord.lowercase()
            val sLower = buildString {
                if (item.primaryNepaliMeaning.isNotEmpty()) append(item.primaryNepaliMeaning.lowercase())
                if (item.primaryEnglishMeaning.isNotEmpty()) {
                    if (isNotEmpty()) append('\n')
                    append(item.primaryEnglishMeaning.lowercase())
                }
            }
            val aLower = buildString(256) {
                append(pLower)
                if (sLower.isNotEmpty()) append('\n').append(sLower)
                if (item.category.isNotEmpty()) append('\n').append(item.category.lowercase())
                if (item.topic.isNotEmpty()) append('\n').append(item.topic.lowercase())
                if (item.primaryNepaliDefinition.isNotEmpty()) append('\n').append(item.primaryNepaliDefinition.lowercase())
                if (item.explanation.isNotEmpty()) append('\n').append(item.explanation.lowercase())
                for (syn in item.synonyms) append('\n').append(syn.lowercase())
                for (ant in item.antonyms) append('\n').append(ant.lowercase())
                for (rel in item.allRelatedWords) append('\n').append(rel.lowercase())
                for (m in item.meanings) {
                    if (m.englishMeaning.isNotEmpty()) append('\n').append(m.englishMeaning.lowercase())
                    if (m.nepaliMeaning.isNotEmpty()) append('\n').append(m.nepaliMeaning.lowercase())
                    if (m.nepaliDefinition.isNotEmpty()) append('\n').append(m.nepaliDefinition.lowercase())
                }
                for (ex in item.examples) {
                    append('\n').append(ex.korean.lowercase()).append(' ').append(ex.nepali.lowercase())
                }
            }
            out.add(
                IndexedEntry(
                    item = item,
                    primaryLower = pLower,
                    secondaryLower = sLower,
                    allLower = aLower,
                    primaryLength = item.koreanWord.length,
                    choseongLower = SearchIntelligence.extractChoseong(item.koreanWord),
                    boost = if (item.isBookmarked) 6 else 0
                )
            )
        }
        return out
    }

    /** Builds indexed entries for vocabulary words. */
    fun buildVocabIndex(words: List<VocabularyWord>): List<IndexedEntry<VocabularyWord>> {
        val out = ArrayList<IndexedEntry<VocabularyWord>>(words.size)
        for (w in words) {
            val pLower = w.koreanRaw.lowercase()
            val sLower = buildString {
                if (w.englishMeaning.isNotEmpty()) append(w.englishMeaning.lowercase())
                if (w.nepaliMeaning.isNotEmpty()) {
                    if (isNotEmpty()) append('\n')
                    append(w.nepaliMeaning.lowercase())
                }
            }
            val aLower = buildString(128) {
                append(pLower)
                if (sLower.isNotEmpty()) append('\n').append(sLower)
                if (w.romanization.isNotEmpty()) append('\n').append(w.romanization.lowercase())
                if (w.notes.isNotEmpty()) append('\n').append(w.notes.lowercase())
                if (w.categoryId.isNotEmpty()) append('\n').append(w.categoryId.lowercase())
                for (kw in w.koreanWords) append('\n').append(kw.lowercase())
            }
            out.add(
                IndexedEntry(
                    item = w,
                    primaryLower = pLower,
                    secondaryLower = sLower,
                    allLower = aLower,
                    primaryLength = w.koreanRaw.length,
                    choseongLower = SearchIntelligence.extractChoseong(w.koreanRaw),
                    boost = if (w.isBookmarked) 6 else 0
                )
            )
        }
        return out
    }
}
