package com.example.data

import com.example.model.AntonymPair
import com.example.model.EverydayWord
import com.example.model.ExtendedVerb
import com.example.model.GrammarItem
import com.example.model.SynonymGroup
import com.example.model.VocabularyWord
import kotlin.math.abs
import kotlin.math.min
import kotlin.random.Random

data class SearchHistoryEntry(
    val query: String,
    val searchCount: Int = 1,
    val lastSearchedAt: Long = System.currentTimeMillis()
)

enum class DynamicSuggestionSource(val label: String) {
    LEARNING("Learning"),
    RECENT_RELATED("Related"),
    SAVED("Saved"),
    GRAMMAR("Grammar"),
    EVERYDAY("Everyday"),
    VOCAB("Word"),
    VERB("Verb")
}

data class DynamicSuggestion(
    val query: String,
    val meaningHint: String,
    val badge: String,
    val source: DynamicSuggestionSource
)

enum class InstantHitType(val label: String) {
    GRAMMAR("Grammar"),
    VOCAB("Word"),
    EVERYDAY("Everyday"),
    VERB("Verb"),
    ANTONYM("Antonym"),
    SYNONYM("Synonym")
}

data class InstantSearchHit(
    val id: String,
    val titleKorean: String,
    val subtitleMeaning: String,
    val type: InstantHitType,
    val score: Int,
    val matchReason: String,
    val isSaved: Boolean = false,
    val queryToCommit: String = titleKorean,
    val grammarItem: GrammarItem? = null,
    val vocabWord: VocabularyWord? = null
)

data class InstantSearchSnapshot(
    val query: String = "",
    val detectedScript: String = "",
    val savedMatches: List<InstantSearchHit> = emptyList(),
    val topMatches: List<InstantSearchHit> = emptyList(),
    val completions: List<DynamicSuggestion> = emptyList()
)

object SearchIntelligence {

    private val CHOSEONG_CHARS = charArrayOf(
        'ㄱ', 'ㄲ', 'ㄴ', 'ㄷ', 'ㄸ', 'ㄹ', 'ㅁ', 'ㅂ', 'ㅃ',
        'ㅅ', 'ㅆ', 'ㅇ', 'ㅈ', 'ㅉ', 'ㅊ', 'ㅋ', 'ㅌ', 'ㅍ', 'ㅎ'
    )

    private val COMPATIBILITY_JAMO_SET = hashSetOf(
        'ㄱ', 'ㄲ', 'ㄴ', 'ㄷ', 'ㄸ', 'ㄹ', 'ㅁ', 'ㅂ', 'ㅃ',
        'ㅅ', 'ㅆ', 'ㅇ', 'ㅈ', 'ㅉ', 'ㅊ', 'ㅋ', 'ㅌ', 'ㅍ', 'ㅎ',
        'ㅏ', 'ㅐ', 'ㅑ', 'ㅒ', 'ㅓ', 'ㅔ', 'ㅕ', 'ㅖ', 'ㅗ', 'ㅘ', 'ㅙ', 'ㅚ', 'ㅛ',
        'ㅜ', 'ㅝ', 'ㅞ', 'ㅟ', 'ㅠ', 'ㅡ', 'ㅢ', 'ㅣ'
    )

    fun extractChoseong(text: String): String {
        if (text.isEmpty()) return ""
        val sb = StringBuilder(text.length)
        for (ch in text) {
            val code = ch.code
            if (code in 0xAC00..0xD7A3) {
                val initialIndex = (code - 0xAC00) / (21 * 28)
                sb.append(CHOSEONG_CHARS[initialIndex])
            } else if (ch in CHOSEONG_CHARS) {
                sb.append(ch)
            }
        }
        return sb.toString()
    }

    fun isPureChoseongQuery(query: String): Boolean {
        val cleaned = query.replace(" ", "")
        return cleaned.isNotEmpty() && cleaned.all { it in CHOSEONG_CHARS }
    }

    fun detectScriptHint(query: String): String {
        val trimmed = query.trim()
        if (trimmed.isEmpty()) return ""
        if (isPureChoseongQuery(trimmed)) return "Hangul Initials (초성)"
        var hasHangul = false
        var hasDevanagari = false
        var hasLatin = false
        for (ch in trimmed) {
            val code = ch.code
            when {
                code in 0xAC00..0xD7A3 || ch in COMPATIBILITY_JAMO_SET -> hasHangul = true
                code in 0x0900..0x097F -> hasDevanagari = true
                ch in 'A'..'Z' || ch in 'a'..'z' -> hasLatin = true
            }
        }
        return when {
            hasHangul && (hasLatin || hasDevanagari) -> "Mixed Script"
            hasHangul -> "Korean (한국어)"
            hasDevanagari -> "Nepali (नेपाली)"
            hasLatin -> "English / Roman"
            else -> "General Query"
        }
    }

    fun cleanKoreanTerm(raw: String): String {
        return raw
            .replace(Regex("^(N\\s*\\+|V/A\\s*\\+|V\\s*\\+|A\\s*\\+)\\s*"), "")
            .replace(Regex("\\([^)]*\\)"), "")
            .trim()
    }

    fun levenshteinBounded(a: String, b: String, maxDistance: Int = 2): Int {
        if (a == b) return 0
        if (abs(a.length - b.length) > maxDistance) return maxDistance + 1
        if (a.isEmpty()) return b.length
        if (b.isEmpty()) return a.length

        var prev = IntArray(b.length + 1) { it }
        var curr = IntArray(b.length + 1)

        for (i in 1..a.length) {
            curr[0] = i
            var rowMin = curr[0]
            val ca = a[i - 1]
            for (j in 1..b.length) {
                val cost = if (ca == b[j - 1]) 0 else 1
                curr[j] = min(
                    min(curr[j - 1] + 1, prev[j] + 1),
                    prev[j - 1] + cost
                )
                if (curr[j] < rowMin) rowMin = curr[j]
            }
            if (rowMin > maxDistance) return maxDistance + 1
            val tmp = prev
            prev = curr
            curr = tmp
        }
        return prev[b.length]
    }

    private fun scoreTextMatch(
        qLower: String,
        qChoseong: String,
        isJamoQuery: Boolean,
        koreanPrimary: String,
        englishPrimary: String,
        nepaliPrimary: String,
        extraFields: List<String> = emptyList()
    ): Pair<Int, String> {
        val krLower = koreanPrimary.lowercase().trim()
        val krClean = cleanKoreanTerm(koreanPrimary).lowercase()
        val enLower = englishPrimary.lowercase().trim()
        val npLower = nepaliPrimary.lowercase().trim()

        // 1. Exact Korean match
        if (krLower == qLower || (krClean.isNotEmpty() && krClean == qLower)) {
            return 140 to "Exact Korean"
        }

        // 2. Korean prefix match
        if (krLower.startsWith(qLower) || (krClean.isNotEmpty() && krClean.startsWith(qLower))) {
            return 100 to "Prefix"
        }

        // 3. Hangul Jamo Initial Consonant (Choseong) match (e.g., ㄱㅅ -> 감사)
        if (isJamoQuery && qChoseong.isNotEmpty()) {
            val targetChoseong = extractChoseong(koreanPrimary)
            if (targetChoseong == qChoseong) return 96 to "Jamo Exact"
            if (targetChoseong.startsWith(qChoseong)) return 84 to "Jamo Initial"
            if (targetChoseong.contains(qChoseong)) return 68 to "Jamo Match"
        }

        // 3b. Incomplete Hangul Jamo (e.g. "감ㅅ" -> "감사")
        if (!isJamoQuery && FuzzyTextMatcher.hasHangulOrJamo(qLower) && qLower.any { FuzzyTextMatcher.isStandaloneJamo(it) }) {
            val qJ = FuzzyTextMatcher.decomposeHangulToJamo(qLower)
            if (qJ.length >= 2) {
                if (FuzzyTextMatcher.matchesIncompleteHangulJamo(koreanPrimary, qJ)) return 82 to "Hangul Prefix"
                if (FuzzyTextMatcher.matchesIncompleteHangulJamo(nepaliPrimary, qJ)) return 52 to "Hangul Prefix"
            }
        }

        // 4. Exact English or Nepali meaning (zero-allocation segment scan + Nepali folding)
        if (matchesMeaningSegExact(enLower, qLower) || matchesMeaningSegExact(npLower, qLower)) {
            return 92 to "Exact Meaning"
        }
        if (matchesMeaningSegPrefix(enLower, qLower) || matchesMeaningSegPrefix(npLower, qLower)) {
            return 74 to "Meaning Prefix"
        }
        if (FuzzyTextMatcher.hasDevanagari(qLower)) {
            val qNepNorm = FuzzyTextMatcher.normalizeNepaliPreservingLength(qLower)
            if (qNepNorm.isNotEmpty() && npLower.isNotEmpty() && FuzzyTextMatcher.hasDevanagari(npLower)) {
                val fullNpNorm = FuzzyTextMatcher.normalizeNepaliPreservingLength(npLower)
                if (matchesMeaningSegExact(fullNpNorm, qNepNorm)) return 88 to "Nepali Meaning"
                if (matchesMeaningSegPrefix(fullNpNorm, qNepNorm)) return 70 to "Nepali Prefix"
                if (fullNpNorm.contains(qNepNorm)) return 50 to "Nepali Match"
            }
        }

        // 5. Direct substring matches
        if (krLower.contains(qLower)) {
            return 66 to "Korean Match"
        }
        if (enLower.contains(qLower) || npLower.contains(qLower)) {
            return 54 to "Meaning"
        }

        // 6. Extra fields (notes, examples, romanization, synonyms)
        for (i in extraFields.indices) {
            val extra = extraFields[i]
            if (extra.isNotEmpty() && extra.lowercase().contains(qLower)) {
                return 34 to "Context"
            }
        }

        // 7. Multi-token AND match across primary text (supports mixed exact + fuzzy tokens)
        if (qLower.indexOf(' ') >= 0) {
            val tokens = qLower.split(DeepSearchIndex.WHITESPACE_REGEX).filter { it.isNotBlank() }.distinct()
            if (tokens.size > 1) {
                val combined = buildString {
                    append(krLower).append(' ').append(enLower).append(' ').append(npLower)
                    for (ex in extraFields) {
                        if (ex.isNotEmpty()) append(' ').append(ex.lowercase())
                    }
                }
                if (tokens.all { combined.contains(it) }) {
                    return 48 to "Multi-Term"
                }
                if (FuzzyTextMatcher.containsSmartMatch(combined, qLower, tokens)) {
                    return 32 to "Fuzzy Multi-Term"
                }
            }
        }

        // 8. Fuzzy Damerau-Levenshtein & Jamo typo tolerance (fast length/script pre-prune)
        if (qLower.length >= 3 && !isJamoQuery) {
            val qLen = qLower.length
            val qDeva = FuzzyTextMatcher.hasDevanagari(qLower)
            val qHangul = FuzzyTextMatcher.hasHangulOrJamo(qLower)
            val maxD = if (qLen >= 8) 2 else 1
            val candidates = FuzzyTextMatcher.extractFuzzyTokens(krClean, enLower, npLower)
            var bestQuality = 0
            for (cand in candidates) {
                if (!qHangul) {
                    val diff = cand.length - qLen
                    if (diff < -maxD || (diff > maxD && !(qLen >= 3 && cand.startsWith(qLower)))) continue
                    if (qDeva && !FuzzyTextMatcher.hasDevanagari(cand)) continue
                    if (!qDeva && FuzzyTextMatcher.hasHangulOrJamo(cand)) continue
                } else if (!FuzzyTextMatcher.hasHangulOrJamo(cand)) {
                    continue
                }
                val quality = FuzzyTextMatcher.fuzzyTokenQuality(qLower, cand)
                if (quality == 1) {
                    bestQuality = 1
                    break
                } else if (quality == 2) {
                    bestQuality = 2
                }
            }
            if (bestQuality == 1) return 30 to "Fuzzy"
            if (bestQuality == 2) return 22 to "Fuzzy"
        }

        return 0 to ""
    }

    private fun matchesMeaningSegExact(text: String, q: String): Boolean {
        val qLen = q.length
        val n = text.length
        if (n < qLen) return false
        var start = 0
        while (start < n) {
            var end = start
            while (end < n) {
                val c = text[end]
                if (c == ',' || c == '/' || c == ';' || c == '·' || c == '•') break
                end++
            }
            var s = start
            var e = end
            while (s < e && text[s] == ' ') s++
            while (e > s && text[e - 1] == ' ') e--
            if (e - s == qLen && text.regionMatches(s, q, 0, qLen)) return true
            start = end + 1
        }
        return false
    }

    private fun matchesMeaningSegPrefix(text: String, q: String): Boolean {
        val qLen = q.length
        val n = text.length
        if (n < qLen) return false
        var start = 0
        while (start < n) {
            var end = start
            while (end < n) {
                val c = text[end]
                if (c == ',' || c == '/' || c == ';' || c == '·' || c == '•') break
                end++
            }
            var s = start
            while (s < end && text[s] == ' ') s++
            if (end - s >= qLen && text.regionMatches(s, q, 0, qLen)) return true
            start = end + 1
        }
        return false
    }

    fun computeInstantMatches(
        rawQuery: String,
        allVocabulary: List<VocabularyWord>,
        allGrammar: List<GrammarItem>,
        everydayWords: List<EverydayWord>,
        antonyms: List<AntonymPair>,
        synonyms: List<SynonymGroup>,
        extendedVerbs: List<ExtendedVerb>,
        recentSearches: List<SearchHistoryEntry>,
        maxResults: Int = 24
    ): InstantSearchSnapshot {
        val trimmed = rawQuery.trim()
        if (trimmed.isEmpty()) return InstantSearchSnapshot()

        val qLower = trimmed.lowercase()
        val isJamoQuery = isPureChoseongQuery(trimmed)
        val qChoseong = if (isJamoQuery) trimmed.replace(" ", "") else ""
        val detectedScript = detectScriptHint(trimmed)
        val recentSet = recentSearches.map { it.query.lowercase() }.toSet()

        val allHits = ArrayList<InstantSearchHit>(48)

        // 1. Vocabulary Words (prioritize saved words cleanly)
        for (word in allVocabulary) {
            val (baseScore, reason) = scoreTextMatch(
                qLower = qLower,
                qChoseong = qChoseong,
                isJamoQuery = isJamoQuery,
                koreanPrimary = word.koreanRaw,
                englishPrimary = word.englishMeaning,
                nepaliPrimary = word.nepaliMeaning,
                extraFields = listOf(word.romanization, word.notes, word.categoryId)
            )
            if (baseScore > 0) {
                var finalScore = baseScore
                if (word.isBookmarked) finalScore += 45
                if (recentSet.contains(word.primaryKoreanWord.lowercase()) || recentSet.contains(word.koreanRaw.lowercase())) {
                    finalScore += 20
                }
                val finalReason = if (word.isBookmarked && baseScore < 100) "Saved • $reason" else reason
                allHits.add(
                    InstantSearchHit(
                        id = "voc_${word.id}",
                        titleKorean = word.koreanRaw,
                        subtitleMeaning = "${word.englishMeaning} • ${word.nepaliMeaning}",
                        type = InstantHitType.VOCAB,
                        score = finalScore,
                        matchReason = finalReason,
                        isSaved = word.isBookmarked,
                        queryToCommit = word.primaryKoreanWord,
                        vocabWord = word
                    )
                )
            }
        }

        // 2. Grammar Items
        for (item in allGrammar) {
            val extraFields = buildList {
                add(item.topic)
                add(item.category)
                add(item.primaryNepaliDefinition)
                addAll(item.synonyms)
                addAll(item.antonyms)
                item.examples.forEach {
                    add(it.korean)
                    add(it.nepali)
                }
            }
            val (baseScore, reason) = scoreTextMatch(
                qLower = qLower,
                qChoseong = qChoseong,
                isJamoQuery = isJamoQuery,
                koreanPrimary = item.koreanWord,
                englishPrimary = item.primaryEnglishMeaning,
                nepaliPrimary = item.primaryNepaliMeaning,
                extraFields = extraFields
            )
            if (baseScore > 0) {
                var finalScore = baseScore
                if (item.isBookmarked) finalScore += 45
                if (item.isLearning) finalScore += 22
                if (recentSet.contains(item.koreanWord.lowercase())) finalScore += 20
                val finalReason = when {
                    item.isBookmarked && baseScore < 100 -> "Saved • $reason"
                    item.isLearning && baseScore < 90 -> "Learning • $reason"
                    else -> reason
                }
                allHits.add(
                    InstantSearchHit(
                        id = "grm_${item.id}",
                        titleKorean = item.koreanWord,
                        subtitleMeaning = listOf(item.primaryEnglishMeaning, item.primaryNepaliMeaning)
                            .filter { it.isNotBlank() }
                            .joinToString(" • "),
                        type = InstantHitType.GRAMMAR,
                        score = finalScore,
                        matchReason = finalReason,
                        isSaved = item.isBookmarked,
                        queryToCommit = cleanKoreanTerm(item.koreanWord).ifEmpty { item.koreanWord },
                        grammarItem = item
                    )
                )
            }
        }

        // 3. Everyday Words
        for (ev in everydayWords) {
            val (baseScore, reason) = scoreTextMatch(
                qLower = qLower,
                qChoseong = qChoseong,
                isJamoQuery = isJamoQuery,
                koreanPrimary = ev.korean,
                englishPrimary = ev.english,
                nepaliPrimary = ev.nepali
            )
            if (baseScore > 0) {
                allHits.add(
                    InstantSearchHit(
                        id = "ev_${ev.id}_${ev.korean}",
                        titleKorean = ev.korean,
                        subtitleMeaning = "${ev.english} • ${ev.nepali}",
                        type = InstantHitType.EVERYDAY,
                        score = baseScore + 4,
                        matchReason = reason,
                        queryToCommit = ev.korean
                    )
                )
            }
        }

        // 4. Verbs
        for (verb in extendedVerbs) {
            val (baseScore, reason) = scoreTextMatch(
                qLower = qLower,
                qChoseong = qChoseong,
                isJamoQuery = isJamoQuery,
                koreanPrimary = verb.korean,
                englishPrimary = verb.english,
                nepaliPrimary = verb.nepali
            )
            if (baseScore > 0) {
                allHits.add(
                    InstantSearchHit(
                        id = "verb_${verb.korean}_${verb.english}",
                        titleKorean = verb.korean,
                        subtitleMeaning = "${verb.english} • ${verb.nepali}",
                        type = InstantHitType.VERB,
                        score = baseScore,
                        matchReason = reason,
                        queryToCommit = verb.korean
                    )
                )
            }
        }

        // 5. Antonyms & Synonyms
        for (ant in antonyms) {
            val (baseScore, reason) = scoreTextMatch(
                qLower = qLower,
                qChoseong = qChoseong,
                isJamoQuery = isJamoQuery,
                koreanPrimary = "${ant.firstWord} ↔ ${ant.secondWord}",
                englishPrimary = "${ant.firstEnglish} / ${ant.secondEnglish}",
                nepaliPrimary = "${ant.firstNepali} / ${ant.secondNepali}"
            )
            if (baseScore > 0) {
                val bestQuery = if (ant.secondWord.lowercase().contains(qLower) || ant.secondEnglish.lowercase().contains(qLower)) {
                    ant.secondWord
                } else {
                    ant.firstWord
                }
                allHits.add(
                    InstantSearchHit(
                        id = "ant_${ant.id}_${ant.firstWord}",
                        titleKorean = "${ant.firstWord} ↔ ${ant.secondWord}",
                        subtitleMeaning = "${ant.firstEnglish} ↔ ${ant.secondEnglish} • ${ant.firstNepali}",
                        type = InstantHitType.ANTONYM,
                        score = baseScore - 2,
                        matchReason = reason,
                        queryToCommit = bestQuery
                    )
                )
            }
        }

        for (syn in synonyms) {
            val joined = syn.synonyms.joinToString(", ")
            val (baseScore, reason) = scoreTextMatch(
                qLower = qLower,
                qChoseong = qChoseong,
                isJamoQuery = isJamoQuery,
                koreanPrimary = joined,
                englishPrimary = syn.english,
                nepaliPrimary = syn.nepali
            )
            if (baseScore > 0) {
                allHits.add(
                    InstantSearchHit(
                        id = "syn_${syn.id}_${syn.english}",
                        titleKorean = joined,
                        subtitleMeaning = "${syn.english} • ${syn.nepali}",
                        type = InstantHitType.SYNONYM,
                        score = baseScore - 2,
                        matchReason = reason,
                        queryToCommit = syn.synonyms.firstOrNull() ?: joined
                    )
                )
            }
        }

        val sorted = allHits.sortedWith(
            compareByDescending<InstantSearchHit> { it.score }
                .thenByDescending { it.isSaved }
                .thenBy { it.titleKorean.length }
        )

        val savedMatches = sorted.filter { it.isSaved }.distinctBy { it.id }.take(8)
        val topMatches = sorted.distinctBy { it.id }.take(maxResults)

        // Autocomplete completions (distinct Korean queries that help complete what the user started typing)
        val seenQueries = HashSet<String>()
        val completions = buildList {
            for (hit in sorted) {
                val cand = hit.queryToCommit.trim()
                val key = cand.lowercase()
                if (cand.isNotEmpty() && key != qLower && seenQueries.add(key)) {
                    add(
                        DynamicSuggestion(
                            query = cand,
                            meaningHint = hit.subtitleMeaning,
                            badge = if (hit.isSaved) "Saved" else hit.type.label,
                            source = if (hit.isSaved) DynamicSuggestionSource.SAVED else when (hit.type) {
                                InstantHitType.GRAMMAR -> DynamicSuggestionSource.GRAMMAR
                                InstantHitType.VOCAB -> DynamicSuggestionSource.VOCAB
                                InstantHitType.EVERYDAY -> DynamicSuggestionSource.EVERYDAY
                                InstantHitType.VERB -> DynamicSuggestionSource.VERB
                                else -> DynamicSuggestionSource.VOCAB
                            }
                        )
                    )
                    if (size >= 8) break
                }
            }
        }

        return InstantSearchSnapshot(
            query = trimmed,
            detectedScript = detectedScript,
            savedMatches = savedMatches,
            topMatches = topMatches,
            completions = completions
        )
    }

    fun buildDynamicSuggestions(
        allVocabulary: List<VocabularyWord>,
        allGrammar: List<GrammarItem>,
        everydayWords: List<EverydayWord>,
        extendedVerbs: List<ExtendedVerb>,
        recentSearches: List<SearchHistoryEntry>,
        seed: Int = 0,
        limit: Int = 12
    ): List<DynamicSuggestion> {
        val random = Random(seed.toLong() * 2654435761L + recentSearches.size * 31L)
        val suggestions = mutableListOf<DynamicSuggestion>()
        val seenKeys = HashSet<String>()

        fun addUnique(s: DynamicSuggestion): Boolean {
            val key = cleanKoreanTerm(s.query).lowercase().ifEmpty { s.query.lowercase() }
            if (key.isEmpty() || !seenKeys.add(key)) return false
            suggestions.add(s)
            return true
        }

        // 1. Contextual recommendations related to recent searches (same topic/category/synonyms/overlapping chars)
        val recentTerms = recentSearches.take(3).map { it.query.trim().lowercase() }.filter { it.isNotEmpty() }
        if (recentTerms.isNotEmpty()) {
            val relatedGrammar = allGrammar.filter { g ->
                val text = "${g.koreanWord} ${g.primaryEnglishMeaning} ${g.primaryNepaliMeaning} ${g.topic} ${g.synonyms.joinToString(" ")}".lowercase()
                recentTerms.any { rt ->
                    val notIdentical = g.koreanWord.lowercase() != rt && cleanKoreanTerm(g.koreanWord).lowercase() != rt
                    notIdentical && (text.contains(rt) || g.synonyms.any { it.lowercase().contains(rt) })
                }
            }.shuffled(random).take(2)

            for (g in relatedGrammar) {
                addUnique(
                    DynamicSuggestion(
                        query = cleanKoreanTerm(g.koreanWord).ifEmpty { g.koreanWord },
                        meaningHint = listOf(g.primaryEnglishMeaning, g.primaryNepaliMeaning).filter { it.isNotBlank() }.joinToString(" • "),
                        badge = "Related",
                        source = DynamicSuggestionSource.RECENT_RELATED
                    )
                )
            }

            // Also grab vocabulary from the same category as a recently searched vocab word
            val matchedCategories = allVocabulary
                .filter { v ->
                    recentTerms.any { rt ->
                        v.koreanRaw.lowercase().contains(rt) || v.englishMeaning.lowercase().contains(rt)
                    }
                }
                .map { it.categoryId }
                .distinct()

            if (matchedCategories.isNotEmpty()) {
                val relatedVocab = allVocabulary
                    .filter { v ->
                        v.categoryId in matchedCategories &&
                            recentTerms.none { rt -> v.koreanRaw.lowercase() == rt || v.primaryKoreanWord.lowercase() == rt }
                    }
                    .shuffled(random)
                    .take(2)
                for (v in relatedVocab) {
                    addUnique(
                        DynamicSuggestion(
                            query = v.primaryKoreanWord,
                            meaningHint = "${v.englishMeaning} • ${v.nepaliMeaning}",
                            badge = "Related",
                            source = DynamicSuggestionSource.RECENT_RELATED
                        )
                    )
                }
            }
        }

        // 2. Active Learning / Review Grammar Picks
        val learningGrammar = allGrammar
            .filter { it.isLearning }
            .shuffled(random)
            .take(3)
        for (g in learningGrammar) {
            addUnique(
                DynamicSuggestion(
                    query = cleanKoreanTerm(g.koreanWord).ifEmpty { g.koreanWord },
                    meaningHint = listOf(g.primaryEnglishMeaning, g.primaryNepaliMeaning).filter { it.isNotBlank() }.joinToString(" • "),
                    badge = "Learning",
                    source = DynamicSuggestionSource.LEARNING
                )
            )
        }

        // 3. Saved Review Picks (one or two bookmarked items to reinforce memory)
        val savedPickGrammar = allGrammar.filter { it.isBookmarked }.shuffled(random).take(1)
        for (g in savedPickGrammar) {
            addUnique(
                DynamicSuggestion(
                    query = cleanKoreanTerm(g.koreanWord).ifEmpty { g.koreanWord },
                    meaningHint = listOf(g.primaryEnglishMeaning, g.primaryNepaliMeaning).filter { it.isNotBlank() }.joinToString(" • "),
                    badge = "Saved",
                    source = DynamicSuggestionSource.SAVED
                )
            )
        }
        val savedPickVocab = allVocabulary.filter { it.isBookmarked }.shuffled(random).take(1)
        for (v in savedPickVocab) {
            addUnique(
                DynamicSuggestion(
                    query = v.primaryKoreanWord,
                    meaningHint = "${v.englishMeaning} • ${v.nepaliMeaning}",
                    badge = "Saved",
                    source = DynamicSuggestionSource.SAVED
                )
            )
        }

        // 4. Balanced dynamic draw across Everyday Words, Grammar, Verbs, and Vocabulary
        val everydayPool = everydayWords.shuffled(random)
        val grammarPool = allGrammar.filter { !it.isKnown }.ifEmpty { allGrammar }.shuffled(random)
        val verbPool = extendedVerbs.shuffled(random)
        val vocabPool = allVocabulary.shuffled(random)

        var idx = 0
        while (suggestions.size < limit && (idx < everydayPool.size || idx < grammarPool.size || idx < verbPool.size || idx < vocabPool.size)) {
            if (idx < everydayPool.size && suggestions.size < limit) {
                val ev = everydayPool[idx]
                addUnique(
                    DynamicSuggestion(
                        query = ev.korean,
                        meaningHint = "${ev.english} • ${ev.nepali}",
                        badge = "Everyday",
                        source = DynamicSuggestionSource.EVERYDAY
                    )
                )
            }
            if (idx < grammarPool.size && suggestions.size < limit) {
                val g = grammarPool[idx]
                addUnique(
                    DynamicSuggestion(
                        query = cleanKoreanTerm(g.koreanWord).ifEmpty { g.koreanWord },
                        meaningHint = listOf(g.primaryEnglishMeaning, g.primaryNepaliMeaning).filter { it.isNotBlank() }.joinToString(" • "),
                        badge = "Grammar",
                        source = DynamicSuggestionSource.GRAMMAR
                    )
                )
            }
            if (idx < verbPool.size && suggestions.size < limit) {
                val vb = verbPool[idx]
                addUnique(
                    DynamicSuggestion(
                        query = vb.korean,
                        meaningHint = "${vb.english} • ${vb.nepali}",
                        badge = "Verb",
                        source = DynamicSuggestionSource.VERB
                    )
                )
            }
            if (idx < vocabPool.size && suggestions.size < limit) {
                val vc = vocabPool[idx]
                addUnique(
                    DynamicSuggestion(
                        query = vc.primaryKoreanWord,
                        meaningHint = "${vc.englishMeaning} • ${vc.nepaliMeaning}",
                        badge = "Word",
                        source = DynamicSuggestionSource.VOCAB
                    )
                )
            }
            idx++
        }

        // Fallback in case async assets haven't finished loading yet
        if (suggestions.isEmpty()) {
            val fallbacks = listOf(
                DynamicSuggestion("은/는", "topic marker • विषय चिन्ह", "Grammar", DynamicSuggestionSource.GRAMMAR),
                DynamicSuggestion("감사", "gratitude • धन्यवाद", "Word", DynamicSuggestionSource.VOCAB),
                DynamicSuggestion("먹다", "to eat • खानु", "Verb", DynamicSuggestionSource.VERB),
                DynamicSuggestion("사과", "apple • स्याउ", "Word", DynamicSuggestionSource.VOCAB),
                DynamicSuggestion("기 때문에", "because • को कारणले", "Grammar", DynamicSuggestionSource.GRAMMAR),
                DynamicSuggestion("정도", "about, degree • लगभग", "Everyday", DynamicSuggestionSource.EVERYDAY)
            )
            fallbacks.forEach { addUnique(it) }
        }

        return suggestions.take(limit)
    }
}
