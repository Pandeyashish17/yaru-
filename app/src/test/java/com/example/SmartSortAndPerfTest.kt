package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.CultureInfoRepository
import com.example.data.CultureSortMode
import com.example.data.DeepSearchEngine
import com.example.data.GrammarAssetDataLoader
import com.example.data.GrammarSortMode
import com.example.data.PersistentSearchIndex
import com.example.data.SavedSortMode
import com.example.data.SearchSortMode
import com.example.data.SearchUsageStore
import com.example.data.SentenceLibraryRepository
import com.example.data.SentenceSortMode
import com.example.data.SmartSortStore
import com.example.data.StudyProgressStore
import com.example.data.UniversalSavedItem
import com.example.data.VocabSortMode
import com.example.data.VocabularyData
import com.example.ui.navigation.SavedItemNavigator
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class SmartSortAndPerfTest {

    private lateinit var context: Context

    @Before
    fun setUp() {
        context = ApplicationProvider.getApplicationContext()
        StudyProgressStore.clearAll(context)
        SearchUsageStore.clearForTest()
    }

    @Test
    fun sortPreferencesPersistAcrossReads() {
        assertEquals(VocabSortMode.MOST_IMPORTANT, SmartSortStore.getVocabSort(context))
        SmartSortStore.setVocabSort(context, VocabSortMode.KOREAN_ALPHA)
        assertEquals(VocabSortMode.KOREAN_ALPHA, SmartSortStore.getVocabSort(context))

        assertEquals(GrammarSortMode.BEGINNER_TO_ADVANCED, SmartSortStore.getGrammarSort(context))
        SmartSortStore.setGrammarSort(context, GrammarSortMode.MOST_FREQUENT)
        assertEquals(GrammarSortMode.MOST_FREQUENT, SmartSortStore.getGrammarSort(context))

        assertEquals(SentenceSortMode.EVERYDAY_FIRST, SmartSortStore.getSentenceSort(context))
        SmartSortStore.setSentenceSort(context, SentenceSortMode.BEGINNER_TO_ADVANCED)
        assertEquals(SentenceSortMode.BEGINNER_TO_ADVANCED, SmartSortStore.getSentenceSort(context))

        assertEquals(CultureSortMode.BEGINNER_FRIENDLY, SmartSortStore.getCultureSort(context))
        SmartSortStore.setCultureSort(context, CultureSortMode.BY_CATEGORY)
        assertEquals(CultureSortMode.BY_CATEGORY, SmartSortStore.getCultureSort(context))

        assertEquals(SavedSortMode.RECENTLY_SAVED, SmartSortStore.getSavedSort(context))
        SmartSortStore.setSavedSort(context, SavedSortMode.KOREAN_ALPHA)
        assertEquals(SavedSortMode.KOREAN_ALPHA, SmartSortStore.getSavedSort(context))

        assertEquals("Best Match", SearchSortMode.RELEVANCE.label)
        SearchUsageStore.setSortMode(context, SearchSortMode.IMPORTANCE)
        SearchUsageStore.clearForTest()
        assertEquals(SearchSortMode.IMPORTANCE, SearchUsageStore.getSortMode(context))
    }

    @Test
    fun vocabularySortingModesWorkCorrectly() {
        val fruits = VocabularyData.allWords.filter { it.categoryId == "fruits" }
        assertTrue(fruits.size >= 10)

        val newest = SmartSortStore.sortVocabulary(fruits, VocabSortMode.NEWEST_ADDED)
        assertEquals(fruits.last().id, newest.first().id)
        assertEquals(fruits.first().id, newest.last().id)

        val alpha = SmartSortStore.sortVocabulary(fruits, VocabSortMode.KOREAN_ALPHA)
        for (i in 0 until alpha.lastIndex) {
            assertTrue(
                SmartSortStore.compareKorean(alpha[i].primaryKoreanWord, alpha[i + 1].primaryKoreanWord) <= 0
            )
        }

        val target = fruits.last()
        val important = SmartSortStore.sortVocabulary(
            words = fruits,
            mode = VocabSortMode.MOST_IMPORTANT,
            usageBoost = { id -> if (id == target.id) 15 else 0 }
        )
        assertTrue("Opened word should be promoted in Most Important mode", important.indexOf(target) < 5)
    }

    @Test
    fun grammarSortingModesWorkCorrectly() {
        val allGrammar = GrammarAssetDataLoader.loadAllGrammarData(context)
        assertTrue(allGrammar.size > 200)

        val beg = SmartSortStore.sortGrammar(allGrammar, GrammarSortMode.BEGINNER_TO_ADVANCED)
        assertEquals(allGrammar.first().id, beg.first().id)

        val freq = SmartSortStore.sortGrammar(allGrammar, GrammarSortMode.MOST_FREQUENT)
        val top10 = freq.take(10).joinToString(" ") { it.koreanWord }
        assertTrue("Expected foundational ending/particle in top 10, got: $top10", top10.contains("이에요") || top10.contains("아요/어요") || top10.contains("입니다"))

        val alpha = SmartSortStore.sortGrammar(allGrammar, GrammarSortMode.KOREAN_ALPHA)
        for (i in 0 until alpha.lastIndex) {
            val k1 = SmartSortStore.cleanGrammarSortKey(alpha[i].koreanWord)
            val k2 = SmartSortStore.cleanGrammarSortKey(alpha[i + 1].koreanWord)
            assertTrue("Grammar alpha order violated at $i: $k1 vs $k2", SmartSortStore.compareKorean(k1, k2) <= 0)
        }
    }

    @Test
    fun sentenceSortingAndLazyLoadingWork() = runBlocking {
        val summaries = SentenceLibraryRepository.loadSummaries(context)
        assertEquals(1122, summaries.size)

        val everyday = SmartSortStore.sortSentences(summaries, SentenceSortMode.EVERYDAY_FIRST)
        assertEquals(summaries.first().id, everyday.first().id)

        val byLevel = SmartSortStore.sortSentences(summaries, SentenceSortMode.BEGINNER_TO_ADVANCED)
        for (i in 0 until byLevel.lastIndex) {
            assertTrue(
                SmartSortStore.sentenceLevelRank(byLevel[i].level) <= SmartSortStore.sentenceLevelRank(byLevel[i + 1].level)
            )
        }

        val alpha = SmartSortStore.sortSentences(summaries, SentenceSortMode.KOREAN_ALPHA)
        for (i in 0 until alpha.lastIndex) {
            assertTrue(SmartSortStore.compareKorean(alpha[i].korean, alpha[i + 1].korean) <= 0)
        }
    }

    @Test
    fun cultureLazyLoadingAndSortingWork() = runBlocking {
        val index = CultureInfoRepository.loadIndex(context)
        assertEquals(60, index.size)

        val ch7 = CultureInfoRepository.findChapter(context, 7)
        assertNotNull(ch7)
        assertEquals(7, ch7!!.chapterNumber)
        assertTrue(ch7.words.isNotEmpty())

        val beginner = SmartSortStore.sortCultureChapters(index, CultureSortMode.BEGINNER_FRIENDLY)
        assertTrue(beginner.first().chapterNumber in 1..10)
        assertTrue(beginner.last().chapterNumber in 31..52)

        val byCat = SmartSortStore.sortCultureChapters(index, CultureSortMode.BY_CATEGORY)
        assertEquals(60, byCat.size)

        val alpha = SmartSortStore.sortCultureChapters(index, CultureSortMode.KOREAN_ALPHA)
        for (i in 0 until alpha.lastIndex) {
            assertTrue(SmartSortStore.compareKorean(alpha[i].title, alpha[i + 1].title) <= 0)
        }
    }

    @Test
    fun savedSortingAndExactNavigationWork() {
        val items = listOf(
            UniversalSavedItem("sentence:s1", "Sentence", "하늘", "sky", savedAtMs = 100L),
            UniversalSavedItem("culture:5", "Culture", "날짜", "date", savedAtMs = 300L),
            UniversalSavedItem("bookpdf:7:8:1", "Book", "가게", "shop", savedAtMs = 200L)
        )
        val recent = SmartSortStore.sortSavedItems(items, SavedSortMode.RECENTLY_SAVED, { it.primaryKo }, { it.savedAtMs })
        assertEquals(listOf("culture:5", "bookpdf:7:8:1", "sentence:s1"), recent.map { it.id })

        val alpha = SmartSortStore.sortSavedItems(items, SavedSortMode.KOREAN_ALPHA, { it.primaryKo }, { it.savedAtMs })
        assertEquals(listOf("bookpdf:7:8:1", "culture:5", "sentence:s1"), alpha.map { it.id })

        assertEquals("culture_info_detail/5", SavedItemNavigator.resolveRouteForItem(items[1]))
        assertEquals("pdf_viewer/7?page=8", SavedItemNavigator.resolveRouteForItem(items[2]))
        assertEquals("sentence_detail/s1", SavedItemNavigator.resolveRouteForItem(items[0]))
    }

    @Test
    fun persistentIndexReopenAndPdfSearchMetadataWork() = runBlocking {
        assertTrue(PersistentSearchIndex.ensureBuilt(context))
        PersistentSearchIndex.resetMemoryStateKeepDisk()
        assertTrue("Content-fingerprinted index must survive app reopen", PersistentSearchIndex.isIndexBuilt(context))

        val results = DeepSearchEngine.search(
            context = context,
            rawQuery = "김치",
            allVocabulary = emptyList(),
            allGrammar = emptyList(),
            everydayWordsInput = emptyList(),
            antonymsInput = emptyList(),
            synonymsInput = emptyList(),
            homonymsInput = emptyList(),
            multiMeaningsInput = emptyList(),
            extendedVerbsInput = emptyList()
        )
        assertTrue("Expected EPS-TOPIK 60-book JSON hits for 김치", results.bookPdfs.isNotEmpty())
        val firstPdf = results.bookPdfs.first()
        assertTrue(firstPdf.chapter.chapterNumber in 1..60)
        assertNotNull(firstPdf.pageNumber)
        assertNotNull(firstPdf.printedPageNumber)
        assertFalse(firstPdf.matchedInTitleOnly)

        // Popularity tie-breaker invariant: bounded 0..8
        repeat(80) { SearchUsageStore.recordOpen(context, "vocab:hot") }
        val boost = SearchUsageStore.tieBreakBoost("vocab:hot")
        assertTrue(boost in 0..8)
        assertTrue(140 > 118 + boost)
        assertTrue(118 > 108 + boost)
        assertTrue(108 > 92 + boost)
        assertTrue(92 > 80 + boost)
        assertTrue(80 > 64 + boost)
        assertTrue(64 > 38 + boost)
        assertTrue(38 > 28 + boost)
        assertTrue(28 > 18 + boost)
    }
}
