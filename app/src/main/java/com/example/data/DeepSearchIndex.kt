package com.example.data

import com.example.model.GrammarItem
import com.example.model.VocabularyWord
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive

/**
 * Precomputed query plan built once per search to avoid repeated splitting,
 * Choseong extraction, Hangul Jamo decomposition, and Nepali folding per item.
 */
internal class SearchQueryPlan(rawQuery: String) {
    val qRaw: String = rawQuery.trim()
    val qLower: String = qRaw.lowercase()
    val qGeneralNorm: String = SearchTextMatcher.normalizeGeneral(qRaw)
    val qChoseong: String = if (SearchIntelligence.isPureChoseongQuery(qRaw)) qRaw.replace(" ", "") else ""
    val hasHangul: Boolean = FuzzyTextMatcher.hasHangulOrJamo(qLower)
    val hasDevanagari: Boolean = FuzzyTextMatcher.hasDevanagari(qLower)
    val hasIncompleteJamo: Boolean = hasHangul && qChoseong.isEmpty() && qLower.any { FuzzyTextMatcher.isStandaloneJamo(it) }
    val qJamo: String = if (hasHangul && qChoseong.isEmpty()) FuzzyTextMatcher.decomposeHangulToJamo(qLower) else ""
    // Initial consonants of incomplete Jamo query (e.g. "감ㅅ" -> "ㄱㅅ") for O(1) choseong pruning
    val qJamoChoseong: String = if (hasIncompleteJamo) SearchIntelligence.extractChoseong(qRaw) else ""
    val qNepaliNorm: String = if (hasDevanagari) FuzzyTextMatcher.normalizeNepaliPreservingLength(qLower) else ""
    val qEnglishNorm: String = if (!hasHangul && !hasDevanagari) SearchTextMatcher.normalizeEnglish(qRaw) else ""
    val qNepaliClean: String = if (hasDevanagari) SearchTextMatcher.normalizeNepaliMeaning(qRaw) else ""
    val isLatinOnlyQuery: Boolean = !hasHangul && !hasDevanagari && qEnglishNorm.isNotEmpty()
    val tokens: List<String> = qGeneralNorm
        .split(DeepSearchIndex.WHITESPACE_REGEX)
        .filter { it.isNotBlank() }
        .distinct()
        .ifEmpty { qLower.split(DeepSearchIndex.WHITESPACE_REGEX).filter { it.isNotBlank() }.distinct() }
    val qSingleFuzzyToken: String = if (tokens.size == 1) tokens[0] else qLower
    val qLen: Int = qSingleFuzzyToken.length
    val qFirstChar: Char = if (qLower.isNotEmpty()) qLower[0] else '\u0000'
    val tokenJamos: Array<String> = Array(tokens.size) { i ->
        val t = tokens[i]
        if (FuzzyTextMatcher.hasHangulOrJamo(t)) FuzzyTextMatcher.decomposeHangulToJamo(t) else ""
    }
    val tokenNepaliNorms: Array<String> = Array(tokens.size) { i ->
        val t = tokens[i]
        if (FuzzyTextMatcher.hasDevanagari(t)) FuzzyTextMatcher.normalizeNepaliPreservingLength(t) else ""
    }
    val allowEditFuzzy: Boolean = qChoseong.isEmpty() && !hasIncompleteJamo &&
        ((tokens.size > 1 && tokens.any { it.length >= 2 }) || qSingleFuzzyToken.length >= 3)
    val maxLenDelta: Int = if (qLen >= 8) 2 else 1
}

/**
 * Reusable precomputed lowercase & fuzzy-tokenized entry so deep search avoids
 * repeated lowercase/join/choseong/token allocations on every query.
 */
internal class IndexedEntry<T>(
    val item: T,
    val primaryLower: String,
    val secondaryLower: String,
    val allLower: String,
    val primaryLength: Int = primaryLower.length,
    val choseongLower: String = "",
    val boost: Int = 0,
    val primaryRaw: String = primaryLower,
    val secondaryRaw: String = secondaryLower,
    val allRaw: String = allLower,
    val englishRaw: String = "",
    val nepaliRaw: String = "",
    maxFuzzyTokens: Int = 18,
    val nepaliNormSecondary: String = FuzzyTextMatcher.normalizeNepaliPreservingLength(secondaryLower),
    val nepaliNormAll: String = FuzzyTextMatcher.normalizeNepaliPreservingLength(allLower),
    val primaryNorm: String = SearchTextMatcher.normalizeGeneral(primaryLower),
    val secondaryNorm: String = SearchTextMatcher.normalizeGeneral(secondaryLower),
    val allNorm: String = SearchTextMatcher.normalizeGeneral(allLower),
    val fuzzyTokens: Array<String> = FuzzyTextMatcher.extractFuzzyTokens(primaryLower, secondaryLower, maxTokens = maxFuzzyTokens)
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
    private val WORD_SPAN_REGEX = Regex("[\\p{L}\\p{M}\\p{N}]+")

    private val SCORE_COMPARATOR = Comparator<ScoredHit<*>> { a, b ->
        val cmp = b.score.compareTo(a.score)
        if (cmp != 0) cmp else a.tieLen.compareTo(b.tieLen)
    }

    private val TIE_COMPARATOR = Comparator<ScoredHit<*>> { a, b ->
        a.tieLen.compareTo(b.tieLen)
    }

    fun <T> buildIndexedEntry(
        item: T,
        primaryRaw: String,
        secondaryRaw: String,
        extraAllRaw: String = "",
        primaryLength: Int = primaryRaw.length,
        choseongSource: String = primaryRaw,
        boost: Int = 0,
        maxFuzzyTokens: Int = 18,
        englishRaw: String = "",
        nepaliRaw: String = ""
    ): IndexedEntry<T> {
        val pL = primaryRaw.lowercase()
        val sL = secondaryRaw.lowercase()
        val allRawJoined = if (extraAllRaw.isEmpty()) {
            if (sL.isEmpty()) primaryRaw else "$primaryRaw\n$secondaryRaw"
        } else {
            buildString(primaryRaw.length + secondaryRaw.length + extraAllRaw.length + 2) {
                append(primaryRaw)
                if (secondaryRaw.isNotEmpty()) append('\n').append(secondaryRaw)
                append('\n').append(extraAllRaw)
            }
        }
        val allL = if (extraAllRaw.isEmpty()) {
            if (sL.isEmpty()) pL else "$pL\n$sL"
        } else {
            "$pL\n$sL\n${extraAllRaw.lowercase()}"
        }
        return IndexedEntry(
            item = item,
            primaryLower = pL,
            secondaryLower = sL,
            allLower = allL,
            primaryLength = primaryLength,
            choseongLower = SearchIntelligence.extractChoseong(choseongSource),
            boost = boost,
            primaryRaw = primaryRaw,
            secondaryRaw = secondaryRaw,
            allRaw = allRawJoined,
            englishRaw = englishRaw,
            nepaliRaw = nepaliRaw,
            maxFuzzyTokens = maxFuzzyTokens
        )
    }

    /** Fast check for whether [tokens] (size >= 2) are all present inside [haystackLower] or [haystackNorm]. */
    fun allTokensPresent(haystackLower: String, tokens: List<String>, haystackNorm: String = ""): Boolean {
        for (i in tokens.indices) {
            val tok = tokens[i]
            val found = if (tok.length == 1) {
                isWordBoundaryMatch(haystackLower, tok) ||
                    (haystackNorm.isNotEmpty() && isWordBoundaryMatch(haystackNorm, tok))
            } else {
                haystackLower.contains(tok) || (haystackNorm.isNotEmpty() && haystackNorm.contains(tok))
            }
            if (!found) return false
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
        if (FuzzyTextMatcher.hasDevanagari(qLower)) {
            val qNep = FuzzyTextMatcher.normalizeNepaliPreservingLength(qLower)
            val fNep = FuzzyTextMatcher.normalizeNepaliPreservingLength(fieldLower)
            if (qNep.isNotEmpty() && fNep.isNotEmpty() && fNep.contains(qNep)) return true
        }
        return false
    }

    /** Overload kept for call-site compatibility; delegates to [SearchQueryPlan] scoring. */
    fun <T> scoreEntry(
        entry: IndexedEntry<T>,
        qLower: String,
        tokens: List<String>,
        qChoseong: String
    ): Int {
        val raw = qChoseong.ifEmpty { qLower }
        return scoreEntry(entry, SearchQueryPlan(raw))
    }

    /**
     * Explicit tier-based relevance calculation:
     * 1. Exact Korean match (1000)
     * 2. Exact English/Nepali translation match (900)
     * 3. Strong partial match (700)
     * 4. Multi-word match (500)
     * 5. Fuzzy match (250)
     * Popularity/importance/recency bonuses are strictly bounded to 0..20 so they can
     * never promote a weaker match tier above a stronger one.
     */
    fun calculateRelevance(
        exactKorean: Boolean,
        exactTranslation: Boolean,
        strongPartial: Boolean,
        multiWordMatch: Boolean,
        fuzzyMatch: Boolean,
        bonus: Int = 0
    ): Int {
        val base = when {
            exactKorean -> 1000
            exactTranslation -> 900
            strongPartial -> 700
            multiWordMatch -> 500
            fuzzyMatch -> 250
            else -> 0
        }
        return if (base > 0) base + bonus.coerceIn(0, 20) else 0
    }

    /**
     * Computes a strict 7-tier relevance score for [entry] once (never inside a sort comparator).
     * Tier invariants (with tie-break bonus strictly bounded to 0..8):
     * 1. Exact Korean word/phrase: 1000
     * 2. Exact English meaning: 950
     * 3. Exact Nepali meaning: 900
     * 4. Exact whole-word/token match inside longer phrase: 840..860
     * 5. Strong partial (prefix / substring / choseong / incomplete Jamo): 645..760
     * 6. Multi-word match: 500..540
     * 7. Fuzzy typo match: 200..250
     * Returns 0 if the entry does not match.
     */
    fun <T> scoreEntry(
        entry: IndexedEntry<T>,
        plan: SearchQueryPlan
    ): Int {
        val qLower = plan.qLower
        if (qLower.isEmpty()) return 0
        val p = entry.primaryLower
        val s = entry.secondaryLower
        val a = entry.allLower
        val boundedBoost = entry.boost.coerceIn(0, 8)
        val qEnNorm = plan.qEnglishNorm
        val qGenNorm = plan.qGeneralNorm
        val qNepClean = plan.qNepaliClean
        val normQuery = qEnNorm.ifEmpty { qNepClean.ifEmpty { qGenNorm } }

        val maybeDirectLiteral = a.contains(qLower) ||
            (normQuery.isNotEmpty() && entry.allNorm.contains(normQuery)) ||
            (qGenNorm.isNotEmpty() && (a.contains(qGenNorm) || entry.allNorm.contains(qGenNorm)))

        // 1. Direct literal & exact-tier classification
        if (maybeDirectLiteral) {
            // Tier 1: Exact Korean match
            if (p == qLower ||
                (plan.hasHangul && qGenNorm.isNotEmpty() &&
                    (entry.primaryNorm == qGenNorm ||
                        SearchTextMatcher.matchesExactNormalizedSegment(entry.primaryRaw, qGenNorm)))
            ) {
                return 1000 + boundedBoost
            }

            // Tier 2: Exact English meaning match (full field beats multi-meaning comma segment)
            if (qEnNorm.isNotEmpty()) {
                if (entry.englishRaw.isNotEmpty() &&
                    SearchTextMatcher.matchesExactNormalizedSegment(entry.englishRaw, qEnNorm, isEnglish = true)
                ) {
                    val fullMatch = SearchTextMatcher.normalizeEnglish(entry.englishRaw) == qEnNorm
                    return (if (fullMatch) 965 else 950) + boundedBoost
                }
                if (entry.englishRaw.isEmpty() && entry.nepaliRaw.isEmpty() && s.isNotEmpty() &&
                    SearchTextMatcher.matchesExactNormalizedSegment(entry.secondaryRaw, qEnNorm, isEnglish = true)
                ) {
                    val fullMatch = SearchTextMatcher.normalizeEnglish(entry.secondaryRaw) == qEnNorm
                    return (if (fullMatch) 965 else 950) + boundedBoost
                }
            }

            // Tier 3: Exact Nepali meaning match (full field beats multi-meaning comma segment)
            if (qNepClean.isNotEmpty()) {
                if (entry.nepaliRaw.isNotEmpty() &&
                    SearchTextMatcher.matchesExactNormalizedSegment(entry.nepaliRaw, qNepClean, isNepali = true)
                ) {
                    val fullMatch = SearchTextMatcher.normalizeNepaliMeaning(entry.nepaliRaw) == qNepClean
                    return (if (fullMatch) 915 else 900) + boundedBoost
                }
                if (entry.nepaliRaw.isEmpty() && entry.englishRaw.isEmpty() && s.isNotEmpty() &&
                    SearchTextMatcher.matchesExactNormalizedSegment(entry.secondaryRaw, qNepClean, isNepali = true)
                ) {
                    val fullMatch = SearchTextMatcher.normalizeNepaliMeaning(entry.secondaryRaw) == qNepClean
                    return (if (fullMatch) 915 else 900) + boundedBoost
                }
            }

            // Tier 4: Exact whole-word / whole-phrase token match inside longer meaning or phrase
            if (plan.hasHangul && qGenNorm.isNotEmpty() &&
                SearchTextMatcher.matchesWholeWordToken(entry.primaryRaw, qGenNorm)
            ) {
                return 860 + boundedBoost
            }
            if (qEnNorm.isNotEmpty() && entry.englishRaw.isNotEmpty() &&
                SearchTextMatcher.matchesWholeWordToken(entry.englishRaw, qEnNorm, isEnglish = true)
            ) {
                return 855 + boundedBoost
            }
            if (qNepClean.isNotEmpty() && entry.nepaliRaw.isNotEmpty() &&
                SearchTextMatcher.matchesWholeWordToken(entry.nepaliRaw, qNepClean, isNepali = true)
            ) {
                return 850 + boundedBoost
            }
            val tokenCheckTerm = when {
                qEnNorm.isNotEmpty() -> qEnNorm
                qNepClean.isNotEmpty() -> qNepClean
                else -> qGenNorm
            }
            if (tokenCheckTerm.isNotEmpty() && entry.secondaryRaw.isNotEmpty() &&
                SearchTextMatcher.matchesWholeWordToken(
                    entry.secondaryRaw,
                    tokenCheckTerm,
                    isEnglish = qEnNorm.isNotEmpty(),
                    isNepali = qNepClean.isNotEmpty()
                )
            ) {
                return 848 + boundedBoost
            }
            if (tokenCheckTerm.length >= 2 &&
                SearchTextMatcher.matchesWholeWordToken(
                    entry.allRaw,
                    tokenCheckTerm,
                    isEnglish = qEnNorm.isNotEmpty(),
                    isNepali = qNepClean.isNotEmpty()
                )
            ) {
                return 840 + boundedBoost
            }

            // Tier 5: Strong partial matches (prefix / substring — never promoted to exact)
            if (p.startsWith(qLower) || (qGenNorm.isNotEmpty() && entry.primaryNorm.startsWith(qGenNorm))) {
                return 760 + boundedBoost
            }
            if (s.isNotEmpty() && s.contains(qLower) && matchesMeaningSegmentPrefix(s, qLower)) {
                return 740 + boundedBoost
            }
            if (normQuery.isNotEmpty() && entry.secondaryNorm.contains(normQuery) &&
                matchesMeaningSegmentPrefix(entry.secondaryNorm, normQuery)
            ) {
                return 740 + boundedBoost
            }
            if (p.contains(qLower)) {
                return (if (isWordBoundaryMatch(p, qLower)) 720 else 700) + boundedBoost
            }
            if (qGenNorm.isNotEmpty() && entry.primaryNorm.contains(qGenNorm)) {
                return (if (isWordBoundaryMatch(entry.primaryNorm, qGenNorm)) 720 else 700) + boundedBoost
            }
            if (s.contains(qLower)) {
                return (if (isWordBoundaryMatch(s, qLower)) 690 else 670) + boundedBoost
            }
            if (normQuery.isNotEmpty() && entry.secondaryNorm.contains(normQuery)) {
                return (if (isWordBoundaryMatch(entry.secondaryNorm, normQuery)) 690 else 670) + boundedBoost
            }
            if (a.contains(qLower)) {
                return (if (isWordBoundaryMatch(a, qLower)) 660 else 650) + boundedBoost
            }
            if (normQuery.isNotEmpty() && entry.allNorm.contains(normQuery)) {
                return (if (isWordBoundaryMatch(entry.allNorm, normQuery)) 660 else 650) + boundedBoost
            }
            val normFallback = qEnNorm.ifEmpty { qGenNorm }
            if (normFallback.isNotEmpty() && a.contains(normFallback)) {
                return 650 + boundedBoost
            }
        }

        // 2. Pure Hangul Initials (Choseong) query: e.g. "ㄱㅅ" -> "감사" (Tier 5: Strong partial)
        val qChoseong = plan.qChoseong
        if (qChoseong.isNotEmpty()) {
            val ch = entry.choseongLower
            if (ch.isNotEmpty()) {
                if (ch == qChoseong) return 755 + boundedBoost
                if (ch.startsWith(qChoseong)) return 730 + boundedBoost
                if (ch.contains(qChoseong)) return 700 + boundedBoost
            }
            return 0
        }

        // 3. Multi-word exact token AND match across pre-lowercased/normalized fields (Tier 6)
        val tokens = plan.tokens
        if (tokens.size > 1 && allTokensPresent(a, tokens, entry.allNorm)) {
            return (if (allTokensPresent(p, tokens, entry.primaryNorm)) 540 else if (allTokensPresent(s, tokens, entry.secondaryNorm)) 520 else 500) + boundedBoost
        }

        // 4. Incomplete Hangul Jamo prefix/syllable match: e.g. "감ㅅ" -> "감사" (Tier 5: Strong partial)
        if (plan.hasIncompleteJamo && plan.qJamo.length >= 2) {
            val reqCho = plan.qJamoChoseong
            if (reqCho.isEmpty() || entry.choseongLower.isEmpty() || entry.choseongLower.contains(reqCho)) {
                if (FuzzyTextMatcher.matchesIncompleteHangulJamo(entry.primaryRaw, plan.qJamo)) {
                    return 725 + boundedBoost
                }
                if (FuzzyTextMatcher.matchesIncompleteHangulJamo(entry.secondaryRaw, plan.qJamo)) {
                    return 685 + boundedBoost
                }
                if (entry.allRaw !== entry.primaryRaw && entry.allRaw !== entry.secondaryRaw &&
                    FuzzyTextMatcher.matchesIncompleteHangulJamo(entry.allRaw, plan.qJamo)
                ) {
                    return 655 + boundedBoost
                }
            }
        }

        // 5. Nepali Devanagari spelling normalization (श/ष/स, व/ब, ि/ी, ु/ू, ँ/ं)
        val qNep = plan.qNepaliNorm
        if (qNep.isNotEmpty() && entry.nepaliNormAll.isNotEmpty()) {
            val nepTarget = entry.nepaliRaw.takeIf { it.isNotEmpty() } ?: entry.secondaryRaw
            val nepTargetNorm = if (entry.nepaliRaw.isNotEmpty()) {
                FuzzyTextMatcher.normalizeNepaliPreservingLength(entry.nepaliRaw.lowercase())
            } else {
                entry.nepaliNormSecondary
            }
            if (nepTargetNorm.contains(qNep)) {
                if (qNepClean.isNotEmpty() && SearchTextMatcher.matchesExactNormalizedSegment(nepTarget, qNepClean, isNepali = true)) {
                    return 900 + boundedBoost
                }
                if (qNepClean.isNotEmpty() && SearchTextMatcher.matchesWholeWordToken(nepTarget, qNepClean, isNepali = true)) {
                    return 850 + boundedBoost
                }
                if (matchesMeaningSegmentPrefix(nepTargetNorm, qNep)) return 735 + boundedBoost
                return (if (isWordBoundaryMatch(nepTargetNorm, qNep)) 695 else 675) + boundedBoost
            }
            if (entry.nepaliNormAll.contains(qNep)) {
                if (qNepClean.length >= 2 && SearchTextMatcher.matchesWholeWordToken(entry.allRaw, qNepClean, isNepali = true)) {
                    return 840 + boundedBoost
                }
                return (if (isWordBoundaryMatch(entry.nepaliNormAll, qNep)) 665 else 645) + boundedBoost
            }
        }

        // 6. Fuzzy typo & spelling-mistake tolerance on concise primary/meaning tokens (Tier 7)
        if (plan.allowEditFuzzy && entry.fuzzyTokens.isNotEmpty()) {
            if (tokens.size <= 1) {
                val candTokens = entry.fuzzyTokens
                val qLen = plan.qLen
                val maxDelta = plan.maxLenDelta
                val qHangul = plan.hasHangul
                val qDeva = plan.hasDevanagari
                var bestQuality = 0
                val qFuzzySingle = plan.qSingleFuzzyToken
                for (i in candTokens.indices) {
                    val ct = candTokens[i]
                    val cLen = ct.length
                    if (!qHangul) {
                        val diff = cLen - qLen
                        if (diff < -maxDelta || (diff > maxDelta && !(qLen >= 3 && ct.startsWith(qFuzzySingle)))) {
                            continue
                        }
                        if (qDeva && !FuzzyTextMatcher.hasDevanagari(ct)) continue
                        if (!qDeva && FuzzyTextMatcher.hasHangulOrJamo(ct)) continue
                    } else if (!FuzzyTextMatcher.hasHangulOrJamo(ct)) {
                        continue
                    }
                    val q = FuzzyTextMatcher.fuzzyTokenQuality(qFuzzySingle, ct)
                    if (q == 1) {
                        bestQuality = 1
                        break
                    } else if (q == 2 && bestQuality == 0) {
                        bestQuality = 2
                    }
                }
                if (bestQuality == 1) return 250 + boundedBoost
                if (bestQuality == 2) return 200 + boundedBoost
            } else {
                var directCount = 0
                var allMatched = true
                for (i in tokens.indices) {
                    val m = FuzzyTextMatcher.tokenMatchesAnySmart(
                        qToken = tokens[i],
                        qJamo = plan.tokenJamos[i],
                        qNepaliNorm = plan.tokenNepaliNorms[i],
                        candTokens = entry.fuzzyTokens,
                        allLower = entry.allNorm.ifEmpty { a },
                        nepaliAllNorm = entry.nepaliNormAll
                    )
                    if (m == 0) {
                        allMatched = false
                        break
                    }
                    if (m == 2) directCount++
                }
                if (allMatched) {
                    return (210 + directCount.coerceAtMost(4) * 10) + boundedBoost
                }
            }
        }

        return 0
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
        var pos = textLower.indexOf(qLower)
        while (pos >= 0) {
            val beforeOk = pos == 0 || !textLower[pos - 1].isLetterOrDigit()
            val end = pos + qLower.length
            val afterOk = end >= textLower.length || !textLower[end].isLetterOrDigit()
            if (beforeOk && afterOk) return true
            pos = textLower.indexOf(qLower, pos + 1)
        }
        return false
    }

    /**
     * Sorts pre-scored hits descending by score, then ascending by tieLen, returning unwrapped items.
     * Uses O(N + K) score-bucket distribution for large result sets (>= 64 items) and zero-copy
     * in-place sorting for smaller lists, keeping tie-order 100% deterministic and stable.
     */
    fun <T> unwrapSorted(hits: MutableList<ScoredHit<T>>): List<T> {
        val size = hits.size
        if (size == 0) return emptyList()
        if (size == 1) return listOf(hits[0].item)
        if (size < 64) {
            hits.sortWith(SCORE_COMPARATOR)
            return ArrayList<T>(size).apply {
                for (i in 0 until size) add(hits[i].item)
            }
        }

        var minScore = Int.MAX_VALUE
        var maxScore = Int.MIN_VALUE
        for (i in 0 until size) {
            val s = hits[i].score
            if (s < minScore) minScore = s
            if (s > maxScore) maxScore = s
        }
        val range = maxScore - minScore + 1
        if (range <= 0 || range > 1100) {
            hits.sortWith(SCORE_COMPARATOR)
            return ArrayList<T>(size).apply {
                for (i in 0 until size) add(hits[i].item)
            }
        }

        val buckets = arrayOfNulls<ArrayList<ScoredHit<T>>>(range)
        for (i in 0 until size) {
            val h = hits[i]
            val idx = maxScore - h.score
            var b = buckets[idx]
            if (b == null) {
                b = ArrayList(4)
                buckets[idx] = b
            }
            b.add(h)
        }

        val out = ArrayList<T>(size)
        for (bIdx in 0 until range) {
            val bucket = buckets[bIdx] ?: continue
            val bSize = bucket.size
            if (bSize == 1) {
                out.add(bucket[0].item)
            } else {
                bucket.sortWith(TIE_COMPARATOR)
                for (j in 0 until bSize) {
                    out.add(bucket[j].item)
                }
            }
        }
        return out
    }

    /**
     * Convenience helper that scores an indexed list against [plan], optionally checking
     * coroutine cancellation every 512 items, and caps pure fuzzy-only fallback tails if needed.
     */
    suspend inline fun <T, R> scoreAndUnwrap(
        indexed: List<IndexedEntry<T>>,
        plan: SearchQueryPlan,
        crossinline mapItem: (IndexedEntry<T>, Int) -> R
    ): List<R> {
        val scored = ArrayList<ScoredHit<R>>(32)
        val fuzzyThreshold = 300
        var directCount = 0
        var fuzzyCount = 0
        for (i in indexed.indices) {
            if ((i and 511) == 0) currentCoroutineContext().ensureActive()
            val entry = indexed[i]
            val sc = scoreEntry(entry, plan)
            if (sc > 0) {
                if (sc >= fuzzyThreshold) {
                    directCount++
                } else {
                    fuzzyCount++
                }
                scored.add(ScoredHit(sc, entry.primaryLength, mapItem(entry, sc)))
            }
        }
        // Keep exact/direct matches untouched; if direct matches are abundant, prevent a flood
        // of low-confidence fuzzy tail noise beyond top 18 fuzzy additions while keeping everything
        // when fuzzy is the primary match path.
        if (directCount >= 5 && fuzzyCount > 18) {
            val trimmed = ArrayList<ScoredHit<R>>(directCount + 18)
            var keptFuzzy = 0
            for (h in scored) {
                if (h.score >= fuzzyThreshold) {
                    trimmed.add(h)
                } else if (keptFuzzy < 18) {
                    trimmed.add(h)
                    keptFuzzy++
                }
            }
            return unwrapSorted(trimmed)
        }
        return unwrapSorted(scored)
    }

    /**
     * Extracts the exact sentence or line from [rawText] that contains [qLower],
     * matching tokens, Nepali normalized text, or the closest fuzzy word span.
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

        if (idx < 0 && FuzzyTextMatcher.hasDevanagari(qLower)) {
            val qNep = FuzzyTextMatcher.normalizeNepaliPreservingLength(qLower)
            val tNep = FuzzyTextMatcher.normalizeNepaliPreservingLength(lower)
            if (qNep.isNotEmpty() && tNep.isNotEmpty()) {
                val ni = tNep.indexOf(qNep)
                if (ni >= 0) {
                    idx = ni
                    matchLen = qNep.length
                }
            }
        }

        if (idx < 0 && tokens.isNotEmpty()) {
            for (t in tokens) {
                val ti = if (t.length == 1) {
                    var found = -1
                    var pos = lower.indexOf(t)
                    while (pos >= 0) {
                        val leftOk = pos == 0 || !lower[pos - 1].isLetterOrDigit()
                        val rightOk = pos + 1 >= lower.length || !lower[pos + 1].isLetterOrDigit()
                        if (leftOk && rightOk) {
                            found = pos
                            break
                        }
                        pos = lower.indexOf(t, pos + 1)
                    }
                    found
                } else {
                    lower.indexOf(t)
                }
                if (ti >= 0) {
                    idx = ti
                    matchLen = t.length
                    break
                }
            }
        }

        if (idx < 0 && FuzzyTextMatcher.hasHangulOrJamo(qLower) && qLower.any { FuzzyTextMatcher.isStandaloneJamo(it) }) {
            val jamo = FuzzyTextMatcher.decomposeHangulToJamo(qLower)
            if (jamo.length >= 2) {
                for (m in WORD_SPAN_REGEX.findAll(lower)) {
                    if (FuzzyTextMatcher.matchesIncompleteHangulJamo(m.value, jamo)) {
                        idx = m.range.first
                        matchLen = m.value.length
                        break
                    }
                }
            }
        }

        if (idx < 0 && SearchIntelligence.isPureChoseongQuery(qLower)) {
            val qLen = qLower.length
            var pos = 0
            while (pos + qLen <= lower.length) {
                var ok = true
                for (j in 0 until qLen) {
                    val ch = lower[pos + j]
                    if (ch.code !in 0xAC00..0xD7A3) {
                        ok = false
                        break
                    }
                    val cho = SearchIntelligence.extractChoseong(ch.toString())
                    if (cho.length != 1 || cho[0] != qLower[j]) {
                        ok = false
                        break
                    }
                }
                if (ok) {
                    idx = pos
                    matchLen = qLen
                    break
                }
                pos++
            }
        }

        if (idx < 0) {
            val qNorm = SearchTextMatcher.normalizeGeneral(qLower)
            if (qNorm.isNotEmpty() && qNorm != qLower) {
                val ni = lower.indexOf(qNorm)
                if (ni >= 0) {
                    idx = ni
                    matchLen = qNorm.length
                } else {
                    val tNorm = SearchTextMatcher.normalizeGeneral(lower)
                    val qFirstTok = qNorm.substringBefore(' ')
                    if (tNorm.contains(qNorm) && qFirstTok.isNotEmpty()) {
                        val fi = lower.indexOf(qFirstTok)
                        if (fi >= 0) {
                            idx = fi
                            matchLen = qFirstTok.length
                        }
                    }
                }
            }
        }

        if (idx < 0 && qLower.length >= 2) {
            // Locate closest fuzzy word inside cleanedFull
            for (m in WORD_SPAN_REGEX.findAll(lower)) {
                val w = m.value
                if (FuzzyTextMatcher.fuzzyTokenQuality(qLower, w) > 0 ||
                    (tokens.size > 1 && tokens.any { it.length >= 2 && FuzzyTextMatcher.fuzzyTokenQuality(it, w) > 0 })
                ) {
                    idx = m.range.first
                    matchLen = w.length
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

        val relIdx = sentence.lowercase().indexOf(qLower).takeIf { it >= 0 }
            ?: tokens.firstNotNullOfOrNull { sentence.lowercase().indexOf(it).takeIf { p -> p >= 0 } }
            ?: (idx - sentStart).coerceIn(0, (sentence.length - 1).coerceAtLeast(0))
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
     * Checks whether the match is already visible inside [visibleText].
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
            val vLower = visibleText.lowercase()
            if (vLower.contains(qLower)) return null
            if (FuzzyTextMatcher.containsSmartMatch(visibleText, qLower, tokens)) {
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
        // Pass 2: multi-token literal match in a single candidate field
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
        }
        // Pass 3: smart match (Nepali orthographic equivalence, incomplete Hangul Jamo, fuzzy typo)
        for ((label, text) in candidates) {
            if (text.isBlank()) continue
            if (FuzzyTextMatcher.containsSmartMatch(text, qLower, tokens)) {
                val sentence = extractExactSentence(text, qLower, tokens)
                if (sentence.isNotEmpty()) {
                    return if (label.isNotEmpty()) "$label: $sentence" else sentence
                }
            }
        }
        // Pass 4: multi-token partial fallback (any single token match)
        if (tokens.size > 1) {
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
            val sRaw = buildString {
                if (item.primaryNepaliMeaning.isNotEmpty()) append(item.primaryNepaliMeaning)
                if (item.primaryEnglishMeaning.isNotEmpty()) {
                    if (isNotEmpty()) append('\n')
                    append(item.primaryEnglishMeaning)
                }
            }
            val allEnglish = buildString {
                if (item.primaryEnglishMeaning.isNotEmpty()) append(item.primaryEnglishMeaning)
                for (m in item.meanings) {
                    if (m.englishMeaning.isNotEmpty()) {
                        if (isNotEmpty()) append('\n')
                        append(m.englishMeaning)
                    }
                }
            }
            val allNepali = buildString {
                if (item.primaryNepaliMeaning.isNotEmpty()) append(item.primaryNepaliMeaning)
                for (m in item.meanings) {
                    if (m.nepaliMeaning.isNotEmpty()) {
                        if (isNotEmpty()) append('\n')
                        append(m.nepaliMeaning)
                    }
                }
            }
            val extraRaw = buildString(256) {
                if (item.category.isNotEmpty()) append(item.category)
                if (item.topic.isNotEmpty()) append('\n').append(item.topic)
                if (item.primaryNepaliDefinition.isNotEmpty()) append('\n').append(item.primaryNepaliDefinition)
                if (item.explanation.isNotEmpty()) append('\n').append(item.explanation)
                for (syn in item.synonyms) append('\n').append(syn)
                for (ant in item.antonyms) append('\n').append(ant)
                for (rel in item.allRelatedWords) append('\n').append(rel)
                for (m in item.meanings) {
                    if (m.englishMeaning.isNotEmpty()) append('\n').append(m.englishMeaning)
                    if (m.nepaliMeaning.isNotEmpty()) append('\n').append(m.nepaliMeaning)
                    if (m.nepaliDefinition.isNotEmpty()) append('\n').append(m.nepaliDefinition)
                }
                for (ex in item.examples) {
                    append('\n').append(ex.korean).append(' ').append(ex.nepali)
                }
            }
            out.add(
                buildIndexedEntry(
                    item = item,
                    primaryRaw = item.koreanWord,
                    secondaryRaw = sRaw,
                    extraAllRaw = extraRaw,
                    primaryLength = item.koreanWord.length,
                    choseongSource = item.koreanWord,
                    boost = if (item.isBookmarked) 6 else 0,
                    englishRaw = allEnglish,
                    nepaliRaw = allNepali
                )
            )
        }
        return out
    }

    /** Builds indexed entries for vocabulary words. */
    fun buildVocabIndex(words: List<VocabularyWord>): List<IndexedEntry<VocabularyWord>> {
        val out = ArrayList<IndexedEntry<VocabularyWord>>(words.size)
        for (w in words) {
            val englishJoined = buildString {
                if (w.englishMeaning.isNotEmpty()) append(w.englishMeaning)
                for (em in w.englishMeanings) {
                    if (em.isNotEmpty() && em != w.englishMeaning) {
                        if (isNotEmpty()) append('\n')
                        append(em)
                    }
                }
            }
            val nepaliJoined = buildString {
                if (w.nepaliMeaning.isNotEmpty()) append(w.nepaliMeaning)
                for (nm in w.nepaliMeanings) {
                    if (nm.isNotEmpty() && nm != w.nepaliMeaning) {
                        if (isNotEmpty()) append('\n')
                        append(nm)
                    }
                }
            }
            val sRaw = buildString {
                if (w.englishMeaning.isNotEmpty()) append(w.englishMeaning)
                if (w.nepaliMeaning.isNotEmpty()) {
                    if (isNotEmpty()) append('\n')
                    append(w.nepaliMeaning)
                }
            }
            val primaryVariants = if (w.koreanWords.size > 1) {
                w.koreanRaw
            } else {
                w.koreanRaw
            }
            val extraRaw = buildString(128) {
                if (w.romanization.isNotEmpty()) append(w.romanization)
                if (w.notes.isNotEmpty()) append('\n').append(w.notes)
                if (w.categoryId.isNotEmpty()) append('\n').append(w.categoryId)
                for (kw in w.koreanWords) append('\n').append(kw)
                for (em in w.englishMeanings) append('\n').append(em)
                for (nm in w.nepaliMeanings) append('\n').append(nm)
            }
            out.add(
                buildIndexedEntry(
                    item = w,
                    primaryRaw = primaryVariants,
                    secondaryRaw = sRaw,
                    extraAllRaw = extraRaw,
                    primaryLength = w.koreanRaw.length,
                    choseongSource = w.koreanRaw,
                    boost = if (w.isBookmarked) 6 else 0,
                    englishRaw = englishJoined,
                    nepaliRaw = nepaliJoined
                )
            )
        }
        return out
    }
}
