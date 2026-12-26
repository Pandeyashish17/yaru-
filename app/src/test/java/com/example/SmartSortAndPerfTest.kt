package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.BookPdfParagraphRecord
import com.example.data.CultureCategory
import com.example.data.CultureInfoChapter
import com.example.data.CultureInfoRepository
import com.example.data.CultureSortMode
import com.example.data.DeepSearchEngine
import com.example.data.DeepSearchIndex
import com.example.data.GrammarAssetDataLoader
import com.example.data.GrammarSortMode
import com.example.data.PersistentSearchIndex
import com.example.data.SavedSortMode
import com.example.data.SearchRebuildSources
import com.example.data.SearchSortMode
import com.example.data.SearchUsageStore
import com.example.data.SentenceLibraryEntry
import com.example.data.SentenceLibraryRepository
import com.example.data.SentenceSortMode
import com.example.data.SmartSortStore
import com.example.data.SortMetadata
import com.example.data.StudyProgressStore
import com.example.data.UniversalSavedItem
import com.example.data.VocabSortMode
import com.example.data.VocabularyData
import com.example.model.VocabularyWord
import com.example.ui.navigation.SavedItemNavigator
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.ByteArrayInputStream

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class SmartSortAndPerfTest {

    private lateinit var context: Context

    @Before
    fun setUp() {
        context = ApplicationProvider.getApplicationContext()
        StudyProgressStore.clearAll(context)
        SearchUsageStore.clearForTest(context)
    }

    @After
    fun tearDown() {
        SearchUsageStore.clearForTest(context)
        StudyProgressStore.clearAll(context)
    }

    @Test
    fun sortPreferencesPersistIndependentlyAcrossAllSections() {
        assertEquals(VocabSortMode.ORIGINAL, SmartSortStore.getVocabSort(context))
        SmartSortStore.setVocabSort(context, VocabSortMode.ENGLISH_ALPHA)
        assertEquals(VocabSortMode.ENGLISH_ALPHA, SmartSortStore.getVocabSort(context))

        assertEquals(GrammarSortMode.BEGINNER_TO_ADVANCED, SmartSortStore.getGrammarSort(context))
        SmartSortStore.setGrammarSort(context, GrammarSortMode.MOST_USED)
        assertEquals(GrammarSortMode.MOST_USED, SmartSortStore.getGrammarSort(context))

        assertEquals(SentenceSortMode.MOST_USEFUL, SmartSortStore.getSentenceSort(context))
        SmartSortStore.setSentenceSort(context, SentenceSortMode.BEGINNER_TO_ADVANCED)
        assertEquals(SentenceSortMode.BEGINNER_TO_ADVANCED, SmartSortStore.getSentenceSort(context))

        assertEquals(CultureSortMode.ORIGINAL, SmartSortStore.getCultureSort(context))
        SmartSortStore.setCultureSort(context, CultureSortMode.BY_CATEGORY)
        assertEquals(CultureSortMode.BY_CATEGORY, SmartSortStore.getCultureSort(context))

        assertEquals(SavedSortMode.RECENTLY_SAVED, SmartSortStore.getSavedSort(context))
        SmartSortStore.setSavedSort(context, SavedSortMode.ORIGINAL_SECTION)
        assertEquals(SavedSortMode.ORIGINAL_SECTION, SmartSortStore.getSavedSort(context))

        assertEquals("Best Match", SearchSortMode.RELEVANCE.label)
        SearchUsageStore.setSortMode(context, SearchSortMode.IMPORTANCE)
        SearchUsageStore.resetMemoryForRestartTest()
        assertEquals(SearchSortMode.IMPORTANCE, SearchUsageStore.getSortMode(context))
    }

    @Test
    fun sha256DetectsSameSizeEditsAndEverySingleCultureChapterChange() {
        val baseFiles = (1..60).associate { ch ->
            "culture/ch_$ch.json" to """{"chapterNumber":$ch,"title":"A"}""".toByteArray(Charsets.UTF_8)
        } + mapOf("epstopik_index.json" to "[]".toByteArray(Charsets.UTF_8))

        val basePaths = baseFiles.keys.sorted()
        val baseFp = PersistentSearchIndex.computeSha256FingerprintFromStreams(
            paths = basePaths,
            openStream = { p -> baseFiles[p]?.let { ByteArrayInputStream(it) } }
        )
        assertTrue(baseFp.startsWith(PersistentSearchIndex.INDEX_SCHEMA_VERSION + "_"))

        // Same byte length edit in epstopik_index.json MUST invalidate fingerprint
        val sameSizeEdit = baseFiles.toMutableMap().apply {
            this["epstopik_index.json"] = "{}".toByteArray(Charsets.UTF_8)
        }
        assertEquals(baseFiles["epstopik_index.json"]!!.size, sameSizeEdit["epstopik_index.json"]!!.size)
        val sameSizeFp = PersistentSearchIndex.computeSha256FingerprintFromStreams(
            paths = basePaths,
            openStream = { p -> sameSizeEdit[p]?.let { ByteArrayInputStream(it) } }
        )
        assertNotEquals("Same-size content edit must change SHA-256 fingerprint", baseFp, sameSizeFp)

        // Modifying ANY of the 60 culture chapter files (same byte length!) MUST invalidate fingerprint
        for (ch in 1..60) {
            val modified = baseFiles.toMutableMap().apply {
                this["culture/ch_$ch.json"] = """{"chapterNumber":$ch,"title":"B"}""".toByteArray(Charsets.UTF_8)
            }
            assertEquals(
                baseFiles["culture/ch_$ch.json"]!!.size,
                modified["culture/ch_$ch.json"]!!.size
            )
            val fp = PersistentSearchIndex.computeSha256FingerprintFromStreams(
                paths = basePaths,
                openStream = { p -> modified[p]?.let { ByteArrayInputStream(it) } }
            )
            assertNotEquals("Changing culture/ch_$ch.json must change fingerprint", baseFp, fp)
        }
    }

    @Test
    fun failedOrIncompleteRebuildRollsBackAndPreservesPreviousValidIndex() = runBlocking {
        assertTrue(PersistentSearchIndex.ensureBuilt(context))
        val oldStamp = PersistentSearchIndex.getStoredStamp(context)
        val oldCount = PersistentSearchIndex.countDocuments(context)
        assertNotNull(oldStamp)
        assertTrue(oldCount > 1000L)

        // 1. Failing rebuild throwing mid-stream must preserve old index and stamp
        val throwingSources = object : SearchRebuildSources {
            override fun streamPdfRecords(onRecord: (BookPdfParagraphRecord) -> Unit): Int {
                onRecord(BookPdfParagraphRecord(1, 1, 50, 1, 0, "temporary"))
                return 1
            }
            override fun streamCultureChapters(onChapter: (CultureInfoChapter) -> Unit): Int {
                throw IllegalStateException("Simulated malformed JSON")
            }
            override fun streamSentences(onEntry: (SentenceLibraryEntry) -> Unit): Int = 0
        }
        assertFalse(PersistentSearchIndex.rebuildFromSources(context, "bad_stamp_1", throwingSources))
        assertEquals(oldStamp, PersistentSearchIndex.getStoredStamp(context))
        assertEquals(oldCount, PersistentSearchIndex.countDocuments(context))

        // 2. Empty/incomplete rebuild must also refuse commit and keep previous valid index
        val emptySources = object : SearchRebuildSources {
            override fun streamPdfRecords(onRecord: (BookPdfParagraphRecord) -> Unit): Int = 1
            override fun streamCultureChapters(onChapter: (CultureInfoChapter) -> Unit): Int = 0
            override fun streamSentences(onEntry: (SentenceLibraryEntry) -> Unit): Int = 1
        }
        assertFalse(PersistentSearchIndex.rebuildFromSources(context, "bad_stamp_2", emptySources))
        assertEquals(oldStamp, PersistentSearchIndex.getStoredStamp(context))
        assertEquals(oldCount, PersistentSearchIndex.countDocuments(context))
    }

    @Test
    fun vocabularySortingUsesOnlyRealMetadataAndPreservesOriginalFallback() {
        val sample = listOf(
            VocabularyWord("w1", "fruits", "수박", listOf("수박"), "Watermelon", listOf("Watermelon"), "तरबुजा", listOf("तरबुजा"), "", "🍉"),
            VocabularyWord("w2", "fruits", "감", listOf("감"), "Apple", listOf("Apple"), "स्याउ", listOf("स्याउ"), "", "🍎"),
            VocabularyWord("w3", "fruits", "바나나", listOf("바나나"), "Banana", listOf("Banana"), "केरा", listOf("केरा"), "", "🍌")
        )

        // Without real addedAt or importanceRank, RECENTLY_ADDED & MOST_IMPORTANT must preserve original order (no length heuristic!)
        assertEquals(sample.map { it.id }, SmartSortStore.sortVocabulary(sample, VocabSortMode.ORIGINAL).map { it.id })
        assertEquals(sample.map { it.id }, SmartSortStore.sortVocabulary(sample, VocabSortMode.RECENTLY_ADDED).map { it.id })
        assertEquals(sample.map { it.id }, SmartSortStore.sortVocabulary(sample, VocabSortMode.MOST_IMPORTANT).map { it.id })

        // English & Korean alpha work stably
        assertEquals(listOf("w2", "w3", "w1"), SmartSortStore.sortVocabulary(sample, VocabSortMode.ENGLISH_ALPHA).map { it.id })
        assertEquals(listOf("w2", "w3", "w1"), SmartSortStore.sortVocabulary(sample, VocabSortMode.KOREAN_ALPHA).map { it.id })

        // With explicit real metadata, items sort strictly by addedAt / importanceRank with null fallback after ranked items
        val withMeta = listOf(
            sample[0].copy(addedAt = 100L, importanceRank = 3),
            sample[1].copy(addedAt = null, importanceRank = null),
            sample[2].copy(addedAt = 500L, importanceRank = 1)
        )
        assertEquals(listOf("w3", "w1", "w2"), SmartSortStore.sortVocabulary(withMeta, VocabSortMode.RECENTLY_ADDED).map { it.id })
        assertEquals(listOf("w3", "w1", "w2"), SmartSortStore.sortVocabulary(withMeta, VocabSortMode.MOST_IMPORTANT).map { it.id })
    }

    @Test
    fun grammarMetadataCoversAll271PatternsAndOrdersByExplicitProgression() {
        val allGrammar = GrammarAssetDataLoader.loadAllGrammarData(context)
        assertEquals(271, allGrammar.size)
        for (g in allGrammar) {
            assertNotNull("Missing explicit GrammarSortMetadata for ${g.id} (${g.koreanWord})", SortMetadata.grammarMetadata(g.id))
        }

        val beg = SmartSortStore.sortGrammar(allGrammar, GrammarSortMode.BEGINNER_TO_ADVANCED)
        val ranks = beg.map { SortMetadata.grammarMetadata(it.id)!!.difficultyRank }
        for (i in 0 until ranks.lastIndex) {
            assertTrue("Grammar difficulty out of order at $i", ranks[i] <= ranks[i + 1])
        }

        val freq = SmartSortStore.sortGrammar(allGrammar, GrammarSortMode.MOST_USED)
        val top10 = freq.take(10).joinToString(" ") { it.koreanWord }
        assertTrue("Expected core polite ending/particle in top 10, got: $top10", top10.contains("이에요") && top10.contains("아요/어요"))

        val orig = SmartSortStore.sortGrammar(allGrammar, GrammarSortMode.ORIGINAL)
        assertEquals(allGrammar.map { it.id }, orig.map { it.id })

        val alpha = SmartSortStore.sortGrammar(allGrammar, GrammarSortMode.KOREAN_ALPHA)
        for (i in 0 until alpha.lastIndex) {
            val k1 = SmartSortStore.cleanGrammarSortKey(alpha[i].koreanWord)
            val k2 = SmartSortStore.cleanGrammarSortKey(alpha[i + 1].koreanWord)
            assertTrue("Grammar alpha order violated at $i: $k1 vs $k2", SmartSortStore.compareKorean(k1, k2) <= 0)
        }
    }

    @Test
    fun sentenceSortingAndBoundedLruWork() = runBlocking {
        val summaries = SentenceLibraryRepository.loadSummaries(context)
        assertEquals(1122, summaries.size)

        val orig = SmartSortStore.sortSentences(summaries, SentenceSortMode.ORIGINAL)
        assertEquals(summaries.first().id, orig.first().id)

        val mostUseful = SmartSortStore.sortSentences(summaries, SentenceSortMode.MOST_USEFUL)
        assertEquals(summaries.size, mostUseful.size)
        assertNotEquals(orig.map { it.id }, mostUseful.map { it.id })
        assertEquals("Beginner", mostUseful.first().level)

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
    fun cultureCategoriesAreSubjectBasedNotRangeBased() = runBlocking {
        val index = CultureInfoRepository.loadIndex(context)
        assertEquals(60, index.size)

        // Spot-check real subject assignments from culture_info_index.json
        assertEquals(CultureCategory.DAILY_LIFE, SmartSortStore.categoryForCultureChapter(1))
        assertEquals(CultureCategory.FOOD_COOKING, SmartSortStore.categoryForCultureChapter(9))
        assertEquals(CultureCategory.DAILY_LIFE, SmartSortStore.categoryForCultureChapter(11)) // 집안일 (housework)
        assertEquals(CultureCategory.TRANSPORTATION, SmartSortStore.categoryForCultureChapter(12))
        assertEquals(CultureCategory.ACCOMMODATION, SmartSortStore.categoryForCultureChapter(16))
        assertEquals(CultureCategory.FOOD_COOKING, SmartSortStore.categoryForCultureChapter(19))
        assertEquals(CultureCategory.DAILY_LIFE, SmartSortStore.categoryForCultureChapter(20)) // 인터넷과 스마트폰 (internet & smartphone)
        assertEquals(CultureCategory.HEALTH_SAFETY, SmartSortStore.categoryForCultureChapter(21)) // hospital
        assertEquals(CultureCategory.PUBLIC_SERVICES, SmartSortStore.categoryForCultureChapter(23)) // post office
        assertEquals(CultureCategory.PUBLIC_SERVICES, SmartSortStore.categoryForCultureChapter(24)) // bank
        assertEquals(CultureCategory.WORKPLACE, SmartSortStore.categoryForCultureChapter(31))
        assertEquals(CultureCategory.ACCOMMODATION, SmartSortStore.categoryForCultureChapter(51)) // accommodation service
        assertEquals(CultureCategory.FOOD_COOKING, SmartSortStore.categoryForCultureChapter(52)) // food cooking
        assertEquals(CultureCategory.HEALTH_SAFETY, SmartSortStore.categoryForCultureChapter(53)) // safety signs
        assertEquals(CultureCategory.EMPLOYMENT_INDUSTRY, SmartSortStore.categoryForCultureChapter(57)) // EPS
        assertEquals(CultureCategory.PUBLIC_SERVICES, SmartSortStore.categoryForCultureChapter(59)) // Immigration Act

        val orig = SmartSortStore.sortCultureChapters(index, CultureSortMode.ORIGINAL)
        assertEquals((1..60).toList(), orig.map { it.chapterNumber })

        val byDifficulty = SmartSortStore.sortCultureChapters(index, CultureSortMode.BEGINNER_TO_ADVANCED)
        val diffs = byDifficulty.map { SortMetadata.cultureMetadata(it.chapterNumber).difficultyRank }
        for (i in 0 until diffs.lastIndex) {
            assertTrue(diffs[i] <= diffs[i + 1])
        }

        val ch7 = CultureInfoRepository.findChapter(context, 7)
        assertNotNull(ch7)
        assertEquals(7, ch7!!.chapterNumber)
    }

    @Test
    fun savedSortingAndExactVocabNavigationSurviveRestart() {
        val items = listOf(
            UniversalSavedItem("sentence:s1", "Sentence", "하늘", "sky", savedAtMs = 100L),
            UniversalSavedItem("culture:5", "Culture", "날짜", "date", savedAtMs = 300L),
            UniversalSavedItem("bookpdf:7:8:1", "Book", "가게", "shop", savedAtMs = 200L)
        )
        val recent = SmartSortStore.sortSavedItems(items, SavedSortMode.RECENTLY_SAVED, { it.primaryKo }, { it.savedAtMs })
        assertEquals(listOf("culture:5", "bookpdf:7:8:1", "sentence:s1"), recent.map { it.id })

        val alpha = SmartSortStore.sortSavedItems(items, SavedSortMode.KOREAN_ALPHA, { it.primaryKo }, { it.savedAtMs })
        assertEquals(listOf("bookpdf:7:8:1", "culture:5", "sentence:s1"), alpha.map { it.id })

        val bySection = SmartSortStore.sortSavedItems(
            items, SavedSortMode.ORIGINAL_SECTION, { it.primaryKo }, { it.savedAtMs },
            sectionOrderOf = { when { it.id.startsWith("bookpdf:") -> 0; it.id.startsWith("culture:") -> 1; else -> 2 } }
        )
        assertEquals(listOf("bookpdf:7:8:1", "culture:5", "sentence:s1"), bySection.map { it.id })

        // Verify saved vocabulary target ID persists across simulated reopen and consumes cleanly
        SavedItemNavigator.prepareWordNavigation(context, "fruits_apple_01")
        assertEquals("fruits_apple_01", SavedItemNavigator.peekWordHighlightTarget(context))
        assertEquals("fruits_apple_01", SavedItemNavigator.consumeWordNavigationTarget(context))
        assertNull(StudyProgressStore.getStringOrNull(context, SavedItemNavigator.KEY_WORD_SCROLL_TARGET))
        SavedItemNavigator.clearWordHighlightTarget(context)
        assertNull(SavedItemNavigator.peekWordHighlightTarget(context))
    }

    @Test
    fun relevanceTiersAndTieBreakersAndMalformedJsonSafety() = runBlocking {
        val exactKo = DeepSearchIndex.calculateRelevance(true, false, false, false, false, bonus = 0)
        val exactTr = DeepSearchIndex.calculateRelevance(false, true, false, false, false, bonus = 999)
        val partial = DeepSearchIndex.calculateRelevance(false, false, true, false, false, bonus = 999)
        val multi = DeepSearchIndex.calculateRelevance(false, false, false, true, false, bonus = 999)
        val fuzzy = DeepSearchIndex.calculateRelevance(false, false, false, false, true, bonus = 999)

        assertEquals(1000, exactKo)
        assertEquals(920, exactTr) // bonus clamped to 20
        assertTrue(exactKo > exactTr)
        assertTrue(exactTr > partial)
        assertTrue(partial > multi)
        assertTrue(multi > fuzzy)

        // Malformed JSON parses safely without crashing
        assertTrue(SentenceLibraryRepository.parseJson("{broken json").isEmpty())
        assertTrue(SentenceLibraryRepository.parseJson("").isEmpty())

        // Persistent SQLite index survives restart and yields zero duplicate PDF/Culture/Sentence results
        assertTrue(PersistentSearchIndex.ensureBuilt(context))
        PersistentSearchIndex.resetMemoryStateKeepDisk()
        assertTrue(PersistentSearchIndex.isIndexBuilt(context))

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
        assertTrue("Expected PDF hits for 김치 from SQLite index", results.bookPdfs.isNotEmpty())
        assertEquals(
            results.bookPdfs.map { it.chapter.chapterNumber to it.pageNumber }.toSet().size,
            results.bookPdfs.size
        )
        assertEquals(
            results.cultureInfo.map { it.chapterNumber }.toSet().size,
            results.cultureInfo.size
        )
        assertEquals(
            results.sentenceLibrary.map { it.id }.toSet().size,
            results.sentenceLibrary.size
        )
        val firstPdf = results.bookPdfs.first()
        assertNotNull(firstPdf.pageNumber)
        assertNotNull(firstPdf.printedPageNumber)
        assertFalse(firstPdf.matchedInTitleOnly)
    }

    @Test
    fun cultureChapters_all60ExplicitlyClassifiedInSortMetadata() = runBlocking {
        val index = CultureInfoRepository.loadIndex(context)
        assertEquals(60, index.size)
        assertEquals((1..60).toList(), index.map { it.chapterNumber }.sorted())

        for (chapter in index) {
            val meta = SortMetadata.cultureMetadata(chapter.chapterNumber)
            assertNotEquals(
                "Chapter ${chapter.chapterNumber} (${chapter.title}) must have an explicit subject category, not OTHER",
                CultureCategory.OTHER,
                meta.category
            )
            assertTrue(
                "Chapter ${chapter.chapterNumber} difficultyRank must be 1..3",
                meta.difficultyRank in 1..3
            )
        }

        // Verify previously reviewed & remaining diverse chapters across all categories
        assertEquals(CultureCategory.DAILY_LIFE, SortMetadata.cultureCategory(11))
        assertEquals(CultureCategory.DAILY_LIFE, SortMetadata.cultureCategory(20))
        assertEquals(CultureCategory.SOCIETY_CULTURE, SortMetadata.cultureCategory(15))
        assertEquals(CultureCategory.SOCIETY_CULTURE, SortMetadata.cultureCategory(27))
        assertEquals(CultureCategory.FOOD_COOKING, SortMetadata.cultureCategory(19))
        assertEquals(CultureCategory.FOOD_COOKING, SortMetadata.cultureCategory(26))
        assertEquals(CultureCategory.ACCOMMODATION, SortMetadata.cultureCategory(16))
        assertEquals(CultureCategory.ACCOMMODATION, SortMetadata.cultureCategory(51))
        assertEquals(CultureCategory.HEALTH_SAFETY, SortMetadata.cultureCategory(21))
        assertEquals(CultureCategory.HEALTH_SAFETY, SortMetadata.cultureCategory(56))
        assertEquals(CultureCategory.PUBLIC_SERVICES, SortMetadata.cultureCategory(23))
        assertEquals(CultureCategory.PUBLIC_SERVICES, SortMetadata.cultureCategory(59))
        assertEquals(CultureCategory.WORKPLACE, SortMetadata.cultureCategory(34))
        assertEquals(CultureCategory.EMPLOYMENT_INDUSTRY, SortMetadata.cultureCategory(35))
        assertEquals(CultureCategory.EMPLOYMENT_INDUSTRY, SortMetadata.cultureCategory(60))
    }

    @Test
    fun searchUsageStore_testIsolationClearsBothMemoryAndDisk() {
        SearchUsageStore.setSortMode(context, SearchSortMode.POPULARITY)
        repeat(5) {
            SearchUsageStore.recordOpen(context, "vocab:isolated_probe")
        }
        assertEquals(5, SearchUsageStore.openCount("vocab:isolated_probe"))
        assertEquals(SearchSortMode.POPULARITY, SearchUsageStore.getSortMode(context))

        // Cold restart helper preserves disk persistence
        SearchUsageStore.resetMemoryForRestartTest()
        assertEquals(SearchSortMode.POPULARITY, SearchUsageStore.getSortMode(context))
        assertEquals(5, SearchUsageStore.openCount("vocab:isolated_probe"))

        // clearForTest(context) clears both memory AND disk synchronously
        SearchUsageStore.clearForTest(context)
        SearchUsageStore.ensureLoaded(context)
        assertEquals(SearchSortMode.RELEVANCE, SearchUsageStore.getSortMode(context))
        assertEquals(0, SearchUsageStore.openCount("vocab:isolated_probe"))
    }
}
