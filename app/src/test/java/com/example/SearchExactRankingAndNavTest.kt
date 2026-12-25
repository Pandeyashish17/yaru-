package com.example

import android.app.Application
import android.content.Context
import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.test.core.app.ApplicationProvider
import com.example.data.CultureCategory
import com.example.data.DeepSearchEngine
import com.example.data.DeepSearchIndex
import com.example.data.IndexedEntry
import com.example.data.PersistentSearchIndex
import com.example.data.SearchMatchTier
import com.example.data.SearchQueryPlan
import com.example.data.SearchSortMode
import com.example.data.SearchTextMatcher
import com.example.data.SearchUsageStore
import com.example.data.SentenceLibraryRepository
import com.example.data.SentenceSortMode
import com.example.data.SmartSortStore
import com.example.data.StudyProgressStore
import com.example.data.UnifiedSearchResult
import com.example.data.VocabSortMode
import com.example.data.VocabularyData
import com.example.ui.GrammarViewModel
import com.example.ui.navigation.SavedItemNavigator
import com.example.ui.screens.WordListScreen
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class SearchExactRankingAndNavTest {

    @get:Rule
    val composeRule = createComposeRule()

    private lateinit var app: Application
    private lateinit var context: Context

    @Before
    fun setUp() {
        app = ApplicationProvider.getApplicationContext()
        context = app
        StudyProgressStore.clearAll(context)
        SearchUsageStore.clearForTest()
    }

    @Test
    fun textMatcher_stripsPunctuationAndPreventsSubstringFalseExacts() {
        assertTrue(SearchTextMatcher.matchesExactNormalizedSegment("culture", "culture"))
        assertTrue(SearchTextMatcher.matchesExactNormalizedSegment("(culture)", "culture"))
        assertTrue(SearchTextMatcher.matchesExactNormalizedSegment("culture.", "culture"))
        assertTrue(SearchTextMatcher.matchesExactNormalizedSegment("art, culture", "culture"))
        assertFalse(SearchTextMatcher.matchesExactNormalizedSegment("traditional culture", "culture"))
        assertFalse(SearchTextMatcher.matchesExactNormalizedSegment("agriculture", "culture"))
        assertFalse(SearchTextMatcher.matchesExactNormalizedSegment("aquaculture industry", "culture"))

        assertTrue(SearchTextMatcher.matchesWholeWordToken("traditional culture", "culture"))
        assertTrue(SearchTextMatcher.matchesWholeWordToken("Korean culture and history", "culture"))
        assertFalse(SearchTextMatcher.matchesWholeWordToken("agriculture", "culture"))
        assertFalse(SearchTextMatcher.matchesWholeWordToken("aquaculture industry", "culture"))
    }

    @Test
    fun deepSearchIndex_enforcesStrictSevenTierHierarchy() {
        val entries = listOf(
            IndexedEntry("e_ko", "문화", "culture", "문화 culture संस्कृति", englishRaw = "culture", nepaliRaw = "संस्कृति"),
            IndexedEntry("e_en", "전통예절", "culture", "전통예절 culture परम्परा", englishRaw = "culture", nepaliRaw = "परम्परा"),
            IndexedEntry("e_ne", "관습", "custom", "관습 custom संस्कृति", englishRaw = "custom", nepaliRaw = "संस्कृति"),
            IndexedEntry("e_tok", "전통문화", "traditional culture", "전통문화 traditional culture", englishRaw = "traditional culture", nepaliRaw = "परम्परागत संस्कृति"),
            IndexedEntry("e_part", "농업", "agriculture", "농업 agriculture कृषि", englishRaw = "agriculture", nepaliRaw = "कृषि"),
            IndexedEntry("e_multi", "한국사", "korean heritage", "한국사 korean heritage culture", englishRaw = "korean heritage", nepaliRaw = "कोरियाली इतिहास"),
            IndexedEntry("e_fuzzy", "문명", "cultrue", "문명 cultrue सभ्यता", englishRaw = "cultrue", nepaliRaw = "सभ्यता")
        )

        val sKo = DeepSearchIndex.scoreEntry(entries[0], SearchQueryPlan("문화"))
        val sEn = DeepSearchIndex.scoreEntry(entries[1], SearchQueryPlan("culture"))
        val sNe = DeepSearchIndex.scoreEntry(entries[2], SearchQueryPlan("संस्कृति"))
        val sTok = DeepSearchIndex.scoreEntry(entries[3], SearchQueryPlan("culture"))
        val sPart = DeepSearchIndex.scoreEntry(entries[4], SearchQueryPlan("culture"))
        val sMulti = DeepSearchIndex.scoreEntry(entries[5], SearchQueryPlan("korean culture"))
        val sFuzzy = DeepSearchIndex.scoreEntry(entries[6], SearchQueryPlan("culture"))

        assertEquals(SearchMatchTier.EXACT_KOREAN, SearchMatchTier.fromBaseScore(sKo))
        assertEquals(SearchMatchTier.EXACT_ENGLISH, SearchMatchTier.fromBaseScore(sEn))
        assertEquals(SearchMatchTier.EXACT_NEPALI, SearchMatchTier.fromBaseScore(sNe))
        assertEquals(SearchMatchTier.EXACT_TOKEN, SearchMatchTier.fromBaseScore(sTok))
        assertEquals(SearchMatchTier.STRONG_PARTIAL, SearchMatchTier.fromBaseScore(sPart))
        assertEquals(SearchMatchTier.MULTI_WORD, SearchMatchTier.fromBaseScore(sMulti))
        assertEquals(SearchMatchTier.FUZZY, SearchMatchTier.fromBaseScore(sFuzzy))

        assertTrue(sKo > sEn)
        assertTrue(sEn > sNe)
        assertTrue(sNe > sTok)
        assertTrue(sTok > sPart)
        assertTrue(sPart > sMulti)
        assertTrue(sMulti > sFuzzy)
    }

    @Test
    fun allTabSearchForCulture_ranksExactEnglishAboveTokensAndAgricultureInBothSortModes() = runBlocking {
        assertTrue(PersistentSearchIndex.ensureBuilt(context))

        val relevanceResults = DeepSearchEngine.search(
            context = context,
            rawQuery = "culture",
            allVocabulary = VocabularyData.allWords,
            allGrammar = emptyList(),
            everydayWordsInput = emptyList(),
            antonymsInput = emptyList(),
            synonymsInput = emptyList(),
            homonymsInput = emptyList(),
            multiMeaningsInput = emptyList(),
            extendedVerbsInput = emptyList(),
            sortMode = SearchSortMode.RELEVANCE
        )

        val ranked = relevanceResults.allRankedResults
        assertTrue("Expected unified global results for 'culture'", ranked.isNotEmpty())

        // Zero duplicates
        assertEquals(ranked.map { it.stableKey }.toSet().size, ranked.size)

        // Exact English match 문화 — culture must be #1 in All Results
        val first = ranked.first()
        assertEquals(SearchMatchTier.EXACT_ENGLISH, first.matchTier)
        assertTrue("Expected top hit to be BookWord 문화, got $first", first is UnifiedSearchResult.BookWord && first.hit.word.korean == "문화")

        // All exact English matches must appear before any EXACT_TOKEN, and all EXACT_TOKEN before any STRONG_PARTIAL (e.g. agriculture)
        for (i in 0 until ranked.lastIndex) {
            assertTrue(
                "Tier inversion at $i: ${ranked[i].matchTier} (${ranked[i].stableKey}) before ${ranked[i + 1].matchTier} (${ranked[i + 1].stableKey})",
                ranked[i].matchTier.priority >= ranked[i + 1].matchTier.priority
            )
        }

        val munhwaIdx = ranked.indexOfFirst { it is UnifiedSearchResult.BookWord && it.hit.word.korean == "문화" }
        val tokenIdx = ranked.indexOfFirst { it.matchTier == SearchMatchTier.EXACT_TOKEN }
        val agriIdx = ranked.indexOfFirst {
            (it is UnifiedSearchResult.BookWord && it.hit.word.english.contains("agriculture", ignoreCase = true)) ||
                (it is UnifiedSearchResult.Vocab && it.word.englishMeaning.contains("agriculture", ignoreCase = true))
        }
        assertEquals(0, munhwaIdx)
        if (tokenIdx >= 0) assertTrue(munhwaIdx < tokenIdx)
        if (agriIdx >= 0) {
            assertTrue("Exact match must outrank agriculture", munhwaIdx < agriIdx)
            if (tokenIdx >= 0) {
                assertTrue("Exact token match must outrank agriculture", tokenIdx < agriIdx)
            }
            assertTrue(
                "agriculture must never be classified as exact",
                ranked[agriIdx].matchTier.priority <= SearchMatchTier.STRONG_PARTIAL.priority
            )
        }

        // Even under POPULARITY sort with heavy boost on a partial item, exact English match stays first
        if (agriIdx >= 0) {
            repeat(20) {
                SearchUsageStore.recordOpen(context, ranked[agriIdx].stableKey)
            }
        }
        val popResults = DeepSearchEngine.search(
            context = context,
            rawQuery = "culture",
            allVocabulary = VocabularyData.allWords,
            allGrammar = emptyList(),
            everydayWordsInput = emptyList(),
            antonymsInput = emptyList(),
            synonymsInput = emptyList(),
            homonymsInput = emptyList(),
            multiMeaningsInput = emptyList(),
            extendedVerbsInput = emptyList(),
            sortMode = SearchSortMode.POPULARITY
        )
        assertTrue(popResults.allRankedResults.first().matchTier == SearchMatchTier.EXACT_ENGLISH)
    }

    @Test
    fun persistentSearchIndex_retrievesExactCandidateFirst() = runBlocking {
        assertTrue(PersistentSearchIndex.ensureBuilt(context))
        val exactSentenceEn = "What time do you close today?"
        val hits = PersistentSearchIndex.querySource(context, PersistentSearchIndex.SRC_SENTENCE, exactSentenceEn, limit = 15)
        assertTrue(hits.isNotEmpty())
        assertTrue(
            "Expected exact sentence match within SQLite exact-first candidates",
            hits.any { it.title == "오늘 몇 시에 문을 닫아요?" }
        )

        val cultureHits = PersistentSearchIndex.querySource(context, PersistentSearchIndex.SRC_CULTURE, "culture", limit = 20)
        assertTrue(cultureHits.isNotEmpty())
    }

    @Test
    fun sentenceUsefulnessAndCultureCategoriesAreAccurate() = runBlocking {
        val summaries = SentenceLibraryRepository.loadSummaries(context)
        val orig = SmartSortStore.sortSentences(summaries, SentenceSortMode.ORIGINAL)
        val useful = SmartSortStore.sortSentences(summaries, SentenceSortMode.MOST_USEFUL)
        assertEquals(orig.size, useful.size)
        assertNotEquals(orig.take(20).map { it.id }, useful.take(20).map { it.id })
        assertTrue(useful.take(15).all { it.level.equals("Beginner", ignoreCase = true) })

        assertEquals(CultureCategory.DAILY_LIFE, SmartSortStore.categoryForCultureChapter(11))
        assertEquals(CultureCategory.DAILY_LIFE, SmartSortStore.categoryForCultureChapter(20))
    }

    @Test
    fun wordListScreen_waitsForSortSettlement_scrollsExpandsHighlightsAndClears() {
        val targetCat = VocabularyData.categories.first { cat ->
            VocabularyData.allWords.count { it.categoryId == cat.id } >= 25
        }
        val rawWords = VocabularyData.allWords.filter { it.categoryId == targetCat.id }
        val sortedAlpha = SmartSortStore.sortVocabulary(rawWords, VocabSortMode.KOREAN_ALPHA)
        val offscreenTarget = sortedAlpha.last()

        SmartSortStore.setVocabSort(context, VocabSortMode.KOREAN_ALPHA)
        StudyProgressStore.putBoolean(context, "word_show_all_${targetCat.id}", false)
        SavedItemNavigator.prepareWordNavigation(context, offscreenTarget.id)

        val viewModel = GrammarViewModel(app)

        composeRule.setContent {
            MaterialTheme {
                WordListScreen(
                    categoryId = targetCat.id,
                    viewModel = viewModel,
                    onNavigateToFlashcards = {},
                    onNavigateToSearch = {},
                    onBackClick = {}
                )
            }
        }

        // Wait for Dispatchers.Default sort + animateScrollToItem + highlight
        composeRule.waitUntil(timeoutMillis = 8000L) {
            runCatching {
                composeRule.onNodeWithTag("word_item_${offscreenTarget.id}").assertIsDisplayed()
                true
            }.getOrDefault(false)
        }

        val targetNode = composeRule.onNodeWithTag("word_item_${offscreenTarget.id}")
        targetNode.assertIsDisplayed()
        val semanticsNode = targetNode.fetchSemanticsNode()
        assertEquals("Highlighted", semanticsNode.config[SemanticsProperties.StateDescription])

        // Target word was forced expanded even though showAllMeanings = false
        composeRule.onNodeWithText("English: ${offscreenTarget.englishMeaning}", substring = true)
            .assertIsDisplayed()

        // Pending storage keys were consumed only once target resolved
        assertNull(SavedItemNavigator.peekWordHighlightTarget(context))
        assertNull(StudyProgressStore.getStringOrNull(context, SavedItemNavigator.KEY_WORD_SCROLL_TARGET))

        // Advance past 2600ms delay -> highlight clears cleanly
        composeRule.mainClock.advanceTimeBy(2800L)
        composeRule.waitForIdle()
        val afterClear = composeRule.onNodeWithTag("word_item_${offscreenTarget.id}").fetchSemanticsNode()
        assertFalse(afterClear.config.contains(SemanticsProperties.StateDescription))
    }
}
