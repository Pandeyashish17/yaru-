package com.example.data

import android.content.Context
import com.example.model.GrammarItem
import com.example.model.VocabularyWord
import java.text.Collator
import java.util.Locale

enum class VocabSortMode(val label: String) {
    ORIGINAL("Original Order"),
    KOREAN_ALPHA("Korean A–Z (가→하)"),
    ENGLISH_ALPHA("English A–Z"),
    RECENTLY_ADDED("Recently Added"),
    MOST_IMPORTANT("Most Important")
}

enum class GrammarSortMode(val label: String) {
    BEGINNER_TO_ADVANCED("Beginner → Advanced"),
    MOST_USED("Most Used"),
    KOREAN_ALPHA("Korean A–Z (가→하)"),
    ORIGINAL("Original Order")
}

enum class SentenceSortMode(val label: String) {
    MOST_USEFUL("Most Useful"),
    BEGINNER_TO_ADVANCED("Beginner → Advanced"),
    KOREAN_ALPHA("Korean A–Z (가→하)"),
    ORIGINAL("Original Order")
}

enum class CultureSortMode(val label: String) {
    ORIGINAL("Original Chapter Order"),
    BY_CATEGORY("Category"),
    BEGINNER_TO_ADVANCED("Beginner → Advanced"),
    KOREAN_ALPHA("Korean A–Z (가→하)")
}

enum class SavedSortMode(val label: String) {
    RECENTLY_SAVED("Recently Saved"),
    KOREAN_ALPHA("Korean A–Z (가→하)"),
    ORIGINAL_SECTION("Original Section Order")
}

/**
 * Centralized, persistent smart sorting preferences and pure metadata-driven comparators.
 *
 * Principles:
 * - Never mutates source lists.
 * - Always stable (tie-breaks by original list position).
 * - Uses explicit metadata from [SortMetadata] / model fields — never word length,
 *   arbitrary substring matching, chapter-number ranges, or fabricated timestamps.
 * - Falls back cleanly to Original Order when optional metadata is absent.
 * - Safe to run on Dispatchers.Default.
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

    fun getVocabSort(context: Context): VocabSortMode =
        readEnum(context, KEY_VOCAB_SORT, VocabSortMode.entries, VocabSortMode.ORIGINAL)

    fun setVocabSort(context: Context, mode: VocabSortMode) =
        StudyProgressStore.putString(context, KEY_VOCAB_SORT, mode.name)

    fun getGrammarSort(context: Context): GrammarSortMode =
        readEnum(context, KEY_GRAMMAR_SORT, GrammarSortMode.entries, GrammarSortMode.BEGINNER_TO_ADVANCED)

    fun setGrammarSort(context: Context, mode: GrammarSortMode) =
        StudyProgressStore.putString(context, KEY_GRAMMAR_SORT, mode.name)

    fun getSentenceSort(context: Context): SentenceSortMode =
        readEnum(context, KEY_SENTENCE_SORT, SentenceSortMode.entries, SentenceSortMode.MOST_USEFUL)

    fun setSentenceSort(context: Context, mode: SentenceSortMode) =
        StudyProgressStore.putString(context, KEY_SENTENCE_SORT, mode.name)

    fun getCultureSort(context: Context): CultureSortMode =
        readEnum(context, KEY_CULTURE_SORT, CultureSortMode.entries, CultureSortMode.ORIGINAL)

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

    /**
     * Sorts vocabulary using only real metadata:
     * - [VocabSortMode.ORIGINAL]: original dataset order.
     * - [VocabSortMode.KOREAN_ALPHA]: Korean primary collator order (stable).
     * - [VocabSortMode.ENGLISH_ALPHA]: English alphabetical order (stable).
     * - [VocabSortMode.RECENTLY_ADDED]: real `addedAt` descending; items with `null` keep Original Order after dated items.
     * - [VocabSortMode.MOST_IMPORTANT]: real `importanceRank` ascending (smaller = more important); items with `null` keep Original Order after ranked items.
     */
    fun sortVocabulary(
        words: List<VocabularyWord>,
        mode: VocabSortMode
    ): List<VocabularyWord> {
        if (words.size <= 1) return words
        return when (mode) {
            VocabSortMode.ORIGINAL -> words
            VocabSortMode.KOREAN_ALPHA -> {
                val collator = koreanCollator
                words.withIndex().sortedWith { a, b ->
                    val c = collator.compare(a.value.primaryKoreanWord, b.value.primaryKoreanWord)
                    if (c != 0) c else a.index.compareTo(b.index)
                }.map { it.value }
            }
            VocabSortMode.ENGLISH_ALPHA -> {
                words.withIndex().sortedWith { a, b ->
                    val ea = a.value.englishMeaning.trim().lowercase()
                    val eb = b.value.englishMeaning.trim().lowercase()
                    val c = ea.compareTo(eb)
                    if (c != 0) c else a.index.compareTo(b.index)
                }.map { it.value }
            }
            VocabSortMode.RECENTLY_ADDED -> {
                if (words.none { it.addedAt != null }) return words
                words.withIndex().sortedWith { a, b ->
                    val ta = a.value.addedAt
                    val tb = b.value.addedAt
                    when {
                        ta != null && tb != null -> {
                            val c = tb.compareTo(ta)
                            if (c != 0) c else a.index.compareTo(b.index)
                        }
                        ta != null -> -1
                        tb != null -> 1
                        else -> a.index.compareTo(b.index)
                    }
                }.map { it.value }
            }
            VocabSortMode.MOST_IMPORTANT -> {
                if (words.none { it.importanceRank != null }) return words
                words.withIndex().sortedWith { a, b ->
                    val ra = a.value.importanceRank
                    val rb = b.value.importanceRank
                    when {
                        ra != null && rb != null -> {
                            val c = ra.compareTo(rb)
                            if (c != 0) c else a.index.compareTo(b.index)
                        }
                        ra != null -> -1
                        rb != null -> 1
                        else -> a.index.compareTo(b.index)
                    }
                }.map { it.value }
            }
        }
    }

    /**
     * Sorts grammar items strictly using explicit [SortMetadata.grammarMetadata] entries
     * (never estimating difficulty by position, title length, or substring heuristics).
     */
    fun sortGrammar(
        items: List<GrammarItem>,
        mode: GrammarSortMode
    ): List<GrammarItem> {
        if (items.size <= 1) return items
        return when (mode) {
            GrammarSortMode.ORIGINAL -> items
            GrammarSortMode.BEGINNER_TO_ADVANCED -> {
                items.withIndex().sortedWith { a, b ->
                    val ma = SortMetadata.grammarMetadata(a.value.id)?.difficultyRank ?: Int.MAX_VALUE
                    val mb = SortMetadata.grammarMetadata(b.value.id)?.difficultyRank ?: Int.MAX_VALUE
                    val c = ma.compareTo(mb)
                    if (c != 0) c else {
                        val fa = SortMetadata.grammarMetadata(a.value.id)?.frequencyRank ?: Int.MAX_VALUE
                        val fb = SortMetadata.grammarMetadata(b.value.id)?.frequencyRank ?: Int.MAX_VALUE
                        val cf = fa.compareTo(fb)
                        if (cf != 0) cf else a.index.compareTo(b.index)
                    }
                }.map { it.value }
            }
            GrammarSortMode.MOST_USED -> {
                items.withIndex().sortedWith { a, b ->
                    val fa = SortMetadata.grammarMetadata(a.value.id)?.frequencyRank ?: Int.MAX_VALUE
                    val fb = SortMetadata.grammarMetadata(b.value.id)?.frequencyRank ?: Int.MAX_VALUE
                    val c = fa.compareTo(fb)
                    if (c != 0) c else a.index.compareTo(b.index)
                }.map { it.value }
            }
            GrammarSortMode.KOREAN_ALPHA -> {
                val collator = koreanCollator
                items.withIndex().sortedWith { a, b ->
                    val c = collator.compare(
                        cleanGrammarSortKey(a.value.koreanWord),
                        cleanGrammarSortKey(b.value.koreanWord)
                    )
                    if (c != 0) c else a.index.compareTo(b.index)
                }.map { it.value }
            }
        }
    }

    fun sentenceLevelRank(level: String): Int = SortMetadata.sentenceLevelRank(level)

    /**
     * Sorts Sentence Library entries using explicit difficulty/usefulness metadata (never sentence length).
     */
    fun sortSentences(
        entries: List<SentenceLibrarySummary>,
        mode: SentenceSortMode
    ): List<SentenceLibrarySummary> {
        if (entries.size <= 1) return entries
        return when (mode) {
            SentenceSortMode.ORIGINAL -> entries
            SentenceSortMode.MOST_USEFUL -> {
                entries.withIndex().sortedWith { a, b ->
                    val ua = SortMetadata.sentenceMetadata(a.value, a.index).usefulnessRank
                    val ub = SortMetadata.sentenceMetadata(b.value, b.index).usefulnessRank
                    val c = ua.compareTo(ub)
                    if (c != 0) c else a.index.compareTo(b.index)
                }.map { it.value }
            }
            SentenceSortMode.BEGINNER_TO_ADVANCED -> {
                entries.withIndex().sortedWith { a, b ->
                    val ma = SortMetadata.sentenceMetadata(a.value, a.index)
                    val mb = SortMetadata.sentenceMetadata(b.value, b.index)
                    val c = ma.difficultyRank.compareTo(mb.difficultyRank)
                    if (c != 0) c else {
                        val uc = ma.usefulnessRank.compareTo(mb.usefulnessRank)
                        if (uc != 0) uc else a.index.compareTo(b.index)
                    }
                }.map { it.value }
            }
            SentenceSortMode.KOREAN_ALPHA -> {
                val collator = koreanCollator
                entries.withIndex().sortedWith { a, b ->
                    val c = collator.compare(a.value.korean, b.value.korean)
                    if (c != 0) c else a.index.compareTo(b.index)
                }.map { it.value }
            }
        }
    }

    fun categoryForCultureChapter(chapterNumber: Int): CultureCategory =
        SortMetadata.cultureCategory(chapterNumber)

    /**
     * Sorts Culture & Information chapters using explicit subject-based metadata
     * in [SortMetadata] (never hardcoded chapter-number ranges).
     */
    fun sortCultureChapters(
        chapters: List<CultureChapterSummary>,
        mode: CultureSortMode
    ): List<CultureChapterSummary> {
        if (chapters.size <= 1) return chapters
        return when (mode) {
            CultureSortMode.ORIGINAL -> chapters.sortedBy { it.chapterNumber }
            CultureSortMode.BY_CATEGORY -> {
                chapters.withIndex().sortedWith { a, b ->
                    val ca = SortMetadata.cultureMetadata(a.value.chapterNumber).category.sortOrder
                    val cb = SortMetadata.cultureMetadata(b.value.chapterNumber).category.sortOrder
                    val c = ca.compareTo(cb)
                    if (c != 0) c else a.value.chapterNumber.compareTo(b.value.chapterNumber)
                }.map { it.value }
            }
            CultureSortMode.BEGINNER_TO_ADVANCED -> {
                chapters.withIndex().sortedWith { a, b ->
                    val ma = SortMetadata.cultureMetadata(a.value.chapterNumber)
                    val mb = SortMetadata.cultureMetadata(b.value.chapterNumber)
                    val c = ma.difficultyRank.compareTo(mb.difficultyRank)
                    if (c != 0) c else {
                        val catCmp = ma.category.sortOrder.compareTo(mb.category.sortOrder)
                        if (catCmp != 0) catCmp else a.value.chapterNumber.compareTo(b.value.chapterNumber)
                    }
                }.map { it.value }
            }
            CultureSortMode.KOREAN_ALPHA -> {
                val collator = koreanCollator
                chapters.withIndex().sortedWith { a, b ->
                    val c = collator.compare(a.value.title, b.value.title)
                    if (c != 0) c else a.value.chapterNumber.compareTo(b.value.chapterNumber)
                }.map { it.value }
            }
        }
    }

    /**
     * Sorts Saved items stably using real saved timestamps, Korean alpha, or original section order.
     */
    fun <T> sortSavedItems(
        items: List<T>,
        mode: SavedSortMode,
        titleOf: (T) -> String,
        savedAtOf: (T) -> Long,
        sectionOrderOf: (T) -> Int = { 0 }
    ): List<T> {
        if (items.size <= 1) return items
        return when (mode) {
            SavedSortMode.RECENTLY_SAVED -> {
                items.withIndex().sortedWith { a, b ->
                    val c = savedAtOf(b.value).compareTo(savedAtOf(a.value))
                    if (c != 0) c else a.index.compareTo(b.index)
                }.map { it.value }
            }
            SavedSortMode.KOREAN_ALPHA -> {
                val collator = koreanCollator
                items.withIndex().sortedWith { a, b ->
                    val c = collator.compare(titleOf(a.value), titleOf(b.value))
                    if (c != 0) c else a.index.compareTo(b.index)
                }.map { it.value }
            }
            SavedSortMode.ORIGINAL_SECTION -> {
                items.withIndex().sortedWith { a, b ->
                    val c = sectionOrderOf(a.value).compareTo(sectionOrderOf(b.value))
                    if (c != 0) c else a.index.compareTo(b.index)
                }.map { it.value }
            }
        }
    }
}
