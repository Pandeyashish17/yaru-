package com.example.data

import android.content.Context
import com.example.model.GrammarItem
import com.example.model.VocabularyWord
import java.text.Collator
import java.util.Locale

enum class VocabSortMode(val label: String) {
    MOST_IMPORTANT("Most Important"),
    KOREAN_ALPHA("Korean A–Z (가→하)"),
    NEWEST_ADDED("Newest Added")
}

enum class GrammarSortMode(val label: String) {
    BEGINNER_TO_ADVANCED("Beginner → Advanced"),
    MOST_FREQUENT("Most Used First"),
    KOREAN_ALPHA("Korean A–Z (가→하)")
}

enum class SentenceSortMode(val label: String) {
    EVERYDAY_FIRST("Everyday First"),
    BEGINNER_TO_ADVANCED("Beginner → Advanced"),
    KOREAN_ALPHA("Korean A–Z (가→하)")
}

enum class CultureSortMode(val label: String) {
    BEGINNER_FRIENDLY("Beginner-Friendly"),
    BY_CATEGORY("By Category"),
    KOREAN_ALPHA("Korean A–Z (가→하)")
}

enum class SavedSortMode(val label: String) {
    RECENTLY_SAVED("Recently Saved"),
    KOREAN_ALPHA("Korean A–Z (가→하)")
}

enum class CultureCategory(val title: String, val beginnerOrder: Int) {
    DAILY_LIFE("Daily Life & Basics", 0),
    CULTURE_ETIQUETTE("Culture & Etiquette", 1),
    LIVING_SERVICES("Living & Services", 2),
    SAFETY_LAW("Safety & EPS Law", 3),
    WORKPLACE_INDUSTRY("Workplace & Industry", 4)
}

/**
 * Centralized, persistent smart sorting preferences and fast CPU-side comparators.
 * All sorting functions are pure and safe to run on Dispatchers.Default.
 */
object SmartSortStore {

    private const val KEY_VOCAB_SORT = "sort_pref_vocab"
    private const val KEY_GRAMMAR_SORT = "sort_pref_grammar"
    private const val KEY_SENTENCE_SORT = "sort_pref_sentence"
    private const val KEY_CULTURE_SORT = "sort_pref_culture"
    private const val KEY_SAVED_SORT = "sort_pref_saved"
    private const val KEY_GRAMMAR_BM_AT_PREFIX = "grammar_bm_at_"

    private val koreanCollator: Collator
        get() = Collator.getInstance(Locale.KOREAN).apply {
            strength = Collator.PRIMARY
        }

    // Core high-frequency grammar pattern tokens prioritized in "Most Used First" mode
    private val HIGH_FREQ_GRAMMAR_TOKENS = arrayOf(
        "이에요", "예요", "입니다", "입니까", "이/가", "은/는", "을/를", "에서", "에게",
        "부터", "까지", "하고", "와/과", "도", "만", "의", "로/으로", "보다",
        "아요/어요", "해요", "ㅂ니다/습니다", "았/었어요", "겠", "고 있다", "고 싶다",
        "수 있다", "수 없다", "아/어서", "으)면", "으)세요", "지 않다", "지 말다",
        "으)ㄹ 거예요", "으)니까", "지만", "는데", "아/어도", "으)러", "아/어야",
        "으)ㄹ 때", "기 전에", "후에", "거나", "고", "못"
    )

    private val CORE_VOCAB_CATEGORIES = setOf(
        "greetings", "questions", "pronouns", "family", "time", "directions", "places", "body"
    )

    fun getVocabSort(context: Context): VocabSortMode =
        readEnum(context, KEY_VOCAB_SORT, VocabSortMode.entries, VocabSortMode.MOST_IMPORTANT)

    fun setVocabSort(context: Context, mode: VocabSortMode) =
        StudyProgressStore.putString(context, KEY_VOCAB_SORT, mode.name)

    fun getGrammarSort(context: Context): GrammarSortMode =
        readEnum(context, KEY_GRAMMAR_SORT, GrammarSortMode.entries, GrammarSortMode.BEGINNER_TO_ADVANCED)

    fun setGrammarSort(context: Context, mode: GrammarSortMode) =
        StudyProgressStore.putString(context, KEY_GRAMMAR_SORT, mode.name)

    fun getSentenceSort(context: Context): SentenceSortMode =
        readEnum(context, KEY_SENTENCE_SORT, SentenceSortMode.entries, SentenceSortMode.EVERYDAY_FIRST)

    fun setSentenceSort(context: Context, mode: SentenceSortMode) =
        StudyProgressStore.putString(context, KEY_SENTENCE_SORT, mode.name)

    fun getCultureSort(context: Context): CultureSortMode =
        readEnum(context, KEY_CULTURE_SORT, CultureSortMode.entries, CultureSortMode.BEGINNER_FRIENDLY)

    fun setCultureSort(context: Context, mode: CultureSortMode) =
        StudyProgressStore.putString(context, KEY_CULTURE_SORT, mode.name)

    fun getSavedSort(context: Context): SavedSortMode =
        readEnum(context, KEY_SAVED_SORT, SavedSortMode.entries, SavedSortMode.RECENTLY_SAVED)

    fun setSavedSort(context: Context, mode: SavedSortMode) =
        StudyProgressStore.putString(context, KEY_SAVED_SORT, mode.name)

    fun recordGrammarBookmarkTime(context: Context, grammarId: String, nowMs: Long = System.currentTimeMillis()) {
        StudyProgressStore.putLong(context, "$KEY_GRAMMAR_BM_AT_PREFIX$grammarId", nowMs)
    }

    fun removeGrammarBookmarkTime(context: Context, grammarId: String) {
        StudyProgressStore.remove(context, "$KEY_GRAMMAR_BM_AT_PREFIX$grammarId")
    }

    fun getGrammarBookmarkTime(context: Context, grammarId: String, fallbackMs: Long = 0L): Long {
        val stored = StudyProgressStore.getLong(context, "$KEY_GRAMMAR_BM_AT_PREFIX$grammarId", 0L)
        return if (stored > 0L) stored else fallbackMs
    }

    private fun <T : Enum<T>> readEnum(
        context: Context,
        key: String,
        entries: List<T>,
        default: T
    ): T {
        val raw = StudyProgressStore.getStringOrNull(context, key) ?: return default
        return entries.firstOrNull { it.name == raw } ?: default
    }

    fun compareKorean(a: String, b: String): Int =
        koreanCollator.compare(a.trim(), b.trim())

    fun cleanGrammarSortKey(raw: String): String {
        return raw
            .removePrefix("V/A + ")
            .removePrefix("V/A+")
            .removePrefix("N + ")
            .removePrefix("N+")
            .removePrefix("V + ")
            .removePrefix("A + ")
            .removePrefix("N(")
            .removePrefix("-")
            .trim()
    }

    fun sortVocabulary(
        words: List<VocabularyWord>,
        mode: VocabSortMode,
        usageBoost: (String) -> Int = { SearchUsageStore.openCount("vocab:$it") }
    ): List<VocabularyWord> {
        if (words.size <= 1) return words
        return when (mode) {
            VocabSortMode.KOREAN_ALPHA -> {
                val collator = koreanCollator
                words.sortedWith { a, b ->
                    val c = collator.compare(a.primaryKoreanWord, b.primaryKoreanWord)
                    if (c != 0) c else a.id.compareTo(b.id)
                }
            }
            VocabSortMode.NEWEST_ADDED -> {
                // VocabularyData is ordered oldest -> newest; reversing puts newest additions first
                words.asReversed()
            }
            VocabSortMode.MOST_IMPORTANT -> {
                words.withIndex().sortedWith(
                    compareByDescending<IndexedValue<VocabularyWord>> { iv ->
                        vocabImportanceScore(iv.value, usageBoost(iv.value.id))
                    }.thenBy { it.index }
                ).map { it.value }
            }
        }
    }

    private fun vocabImportanceScore(word: VocabularyWord, opens: Int): Int {
        var score = 0
        if (word.categoryId in CORE_VOCAB_CATEGORIES) score += 20
        val koLen = word.primaryKoreanWord.length
        score += when {
            koLen <= 2 -> 18
            koLen == 3 -> 12
            koLen == 4 -> 6
            else -> 0
        }
        if (word.hasMultipleKoreanWords) score += 4
        if (word.isBookmarked) score += 8
        score += opens.coerceAtMost(15) * 2
        return score
    }

    fun sortGrammar(
        items: List<GrammarItem>,
        mode: GrammarSortMode,
        usageCount: (String) -> Int = { SearchUsageStore.openCount("grammar:$it") }
    ): List<GrammarItem> {
        if (items.size <= 1) return items
        return when (mode) {
            GrammarSortMode.BEGINNER_TO_ADVANCED -> items // JSON is already ordered foundational -> advanced
            GrammarSortMode.KOREAN_ALPHA -> {
                val collator = koreanCollator
                items.sortedWith { a, b ->
                    collator.compare(cleanGrammarSortKey(a.koreanWord), cleanGrammarSortKey(b.koreanWord))
                }
            }
            GrammarSortMode.MOST_FREQUENT -> {
                items.withIndex().sortedWith(
                    compareByDescending<IndexedValue<GrammarItem>> { iv ->
                        grammarFrequencyScore(iv.value, iv.index, usageCount(iv.value.id))
                    }.thenBy { it.index }
                ).map { it.value }
            }
        }
    }

    private fun grammarFrequencyScore(item: GrammarItem, originalIndex: Int, opens: Int): Int {
        var score = 0
        val kw = item.koreanWord
        for (i in HIGH_FREQ_GRAMMAR_TOKENS.indices) {
            if (kw.contains(HIGH_FREQ_GRAMMAR_TOKENS[i])) {
                score += 60 - (i / 2).coerceAtMost(20)
                break
            }
        }
        // Mild preference for earlier curriculum patterns + user review/open frequency
        score += (30 - (originalIndex / 6)).coerceAtLeast(0)
        score += (item.timesReviewed.coerceAtMost(10) * 3)
        score += (opens.coerceAtMost(10) * 3)
        if (item.isBookmarked) score += 6
        return score
    }

    fun sentenceLevelRank(level: String): Int = when (level.trim().lowercase()) {
        "beginner" -> 0
        "intermediate" -> 1
        "advanced" -> 2
        else -> 3
    }

    fun sortSentences(
        entries: List<SentenceLibrarySummary>,
        mode: SentenceSortMode
    ): List<SentenceLibrarySummary> {
        if (entries.size <= 1) return entries
        return when (mode) {
            SentenceSortMode.EVERYDAY_FIRST -> entries // sentence_library.json is pre-ordered everyday first
            SentenceSortMode.BEGINNER_TO_ADVANCED -> {
                entries.withIndex().sortedWith(
                    compareBy<IndexedValue<SentenceLibrarySummary>> { sentenceLevelRank(it.value.level) }
                        .thenBy { it.index }
                ).map { it.value }
            }
            SentenceSortMode.KOREAN_ALPHA -> {
                val collator = koreanCollator
                entries.sortedWith { a, b -> collator.compare(a.korean, b.korean) }
            }
        }
    }

    fun categoryForCultureChapter(chapterNumber: Int): CultureCategory = when (chapterNumber) {
        in 1..10 -> CultureCategory.DAILY_LIFE
        in 11..25 -> CultureCategory.LIVING_SERVICES
        in 26..30 -> CultureCategory.CULTURE_ETIQUETTE
        in 53..60 -> CultureCategory.SAFETY_LAW
        else -> CultureCategory.WORKPLACE_INDUSTRY
    }

    fun sortCultureChapters(
        chapters: List<CultureChapterSummary>,
        mode: CultureSortMode
    ): List<CultureChapterSummary> {
        if (chapters.size <= 1) return chapters
        return when (mode) {
            CultureSortMode.BEGINNER_FRIENDLY -> {
                chapters.sortedWith(
                    compareBy<CultureChapterSummary> { categoryForCultureChapter(it.chapterNumber).beginnerOrder }
                        .thenBy { it.chapterNumber }
                )
            }
            CultureSortMode.BY_CATEGORY -> {
                chapters.sortedWith(
                    compareBy<CultureChapterSummary> { categoryForCultureChapter(it.chapterNumber).ordinal }
                        .thenBy { it.chapterNumber }
                )
            }
            CultureSortMode.KOREAN_ALPHA -> {
                val collator = koreanCollator
                chapters.sortedWith { a, b ->
                    val c = collator.compare(a.title, b.title)
                    if (c != 0) c else a.chapterNumber.compareTo(b.chapterNumber)
                }
            }
        }
    }

    fun <T> sortSavedItems(
        items: List<T>,
        mode: SavedSortMode,
        titleOf: (T) -> String,
        savedAtOf: (T) -> Long
    ): List<T> {
        if (items.size <= 1) return items
        return when (mode) {
            SavedSortMode.RECENTLY_SAVED -> {
                items.sortedWith(
                    compareByDescending<T> { savedAtOf(it) }
                        .thenBy { titleOf(it) }
                )
            }
            SavedSortMode.KOREAN_ALPHA -> {
                val collator = koreanCollator
                items.sortedWith { a, b -> collator.compare(titleOf(a), titleOf(b)) }
            }
        }
    }
}
