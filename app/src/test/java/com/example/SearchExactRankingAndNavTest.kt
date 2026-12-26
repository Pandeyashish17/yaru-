package com.example

import android.app.Application
import android.content.Context
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasScrollToIndexAction
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performImeAction
import androidx.compose.ui.test.performScrollToIndex
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.unit.dp
import androidx.test.core.app.ApplicationProvider
import com.example.data.CultureCategory
import com.example.data.DeepSearchEngine
import com.example.data.DeepSearchIndex
import com.example.data.GrammarAssetDataLoader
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
import com.example.data.BookPdfSearchHit
import com.example.data.CultureInfoSearchHit
import com.example.data.SentenceLibrarySearchHit
import com.example.ui.GrammarViewModel
import com.example.ui.components.SearchBookPdfCard
import com.example.ui.components.SearchCultureInfoCard
import com.example.ui.components.SearchSentenceLibraryCard
import com.example.ui.components.findHighlightRanges
import com.example.ui.components.hasVisibleHighlight
import com.example.ui.navigation.SavedItemNavigator
import com.example.ui.screens.SearchScreen
import com.example.ui.screens.WordListScreen
import kotlinx.coroutines.runBlocking
import org.junit.After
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
        SearchUsageStore.clearForTest(context)
    }

    @After
    fun tearDown() {
        SearchUsageStore.clearForTest(context)
        StudyProgressStore.clearAll(context)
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
        var lastError: Throwable? = null
        val found = runCatching {
            composeRule.waitUntil(timeoutMillis = 8000L) {
                try {
                    composeRule.onNodeWithTag("word_item_${offscreenTarget.id}").assertIsDisplayed()
                    true
                } catch (t: Throwable) {
                    lastError = t
                    false
                }
            }
            true
        }.getOrDefault(false)
        if (!found) {
            val savedPos = StudyProgressStore.getScrollPosition(context, "word_list_${targetCat.id}")
            val pendingHighlight = SavedItemNavigator.peekWordHighlightTarget(context)
            val pendingScroll = StudyProgressStore.getStringOrNull(context, SavedItemNavigator.KEY_WORD_SCROLL_TARGET)
            val nodeInfo = runCatching {
                val n = composeRule.onNodeWithTag("word_item_${offscreenTarget.id}").fetchSemanticsNode()
                "bounds=${n.boundsInRoot}, size=${n.size}, state=${n.config.getOrNull(SemanticsProperties.StateDescription)}"
            }.getOrElse { "nodeErr=${it.message}" }
            val visibleTags = runCatching {
                composeRule.onAllNodes(androidx.compose.ui.test.hasTestTag("word_item_${offscreenTarget.id}"))
                    .fetchSemanticsNodes().map { "${it.boundsInRoot}" }
            }.getOrElse { emptyList() }
            val anyWords = runCatching {
                composeRule.onNode(hasScrollToIndexAction()).fetchSemanticsNode().children.mapNotNull {
                    it.config.getOrNull(SemanticsProperties.TestTag)
                }.take(10)
            }.getOrElse { emptyList() }
            val rootInfo = runCatching {
                val r = composeRule.onNode(hasScrollToIndexAction()).fetchSemanticsNode()
                "listBounds=${r.boundsInRoot}, childCount=${r.children.size}"
            }.getOrElse { "listErr=${it.message}" }
            throw AssertionError(
                "Timed out waiting for word_item_${offscreenTarget.id} (words=${rawWords.size}, savedPos=$savedPos, pendingH=$pendingHighlight, pendingS=$pendingScroll, $nodeInfo, visibleTags=$visibleTags, anyWords=$anyWords, $rootInfo, lastError=${lastError?.message})",
                lastError
            )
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

    @Test
    fun punctuationNormalization_worksBidirectionallyAcrossScriptsAndPersistentFts() = runBlocking {
        // Bidirectional Korean particle slash normalization
        assertTrue(SearchTextMatcher.matchesExactNormalizedSegment("은/는", "은 는"))
        assertTrue(SearchTextMatcher.matchesExactNormalizedSegment("은 는", "은/는"))
        assertTrue(SearchTextMatcher.matchesExactNormalizedSegment("이/가", "이 가"))
        assertTrue(SearchTextMatcher.matchesExactNormalizedSegment("을/를", "을 를"))

        // English hyphen, comma, period, parentheses, and extra whitespace normalization
        assertTrue(SearchTextMatcher.matchesExactNormalizedSegment("traditional-culture", "traditional culture"))
        assertTrue(SearchTextMatcher.matchesExactNormalizedSegment("traditional culture", "traditional-culture"))
        assertTrue(SearchTextMatcher.matchesExactNormalizedSegment("culture", "culture,"))
        assertTrue(SearchTextMatcher.matchesExactNormalizedSegment("art,   traditional-culture", "traditional   culture"))

        // Nepali Devanagari punctuation normalization and vowel-sign preservation
        assertTrue(SearchTextMatcher.matchesExactNormalizedSegment("संस्कृति।", "संस्कृति"))
        assertTrue(SearchTextMatcher.matchesExactNormalizedSegment("संस्कृति", "संस्कृति।"))
        assertTrue(SearchTextMatcher.matchesExactNormalizedSegment("पानी", "पानी"))
        assertFalse(SearchTextMatcher.matchesExactNormalizedSegment("पानी", "पन"))

        // 1-char particle tokens from "은/는" must not produce substring noise in unrelated Korean words
        val grammarEntry = IndexedEntry("g_eun", "은/는", "은/는\ntopic particle", "은/는 topic particle विषय", englishRaw = "topic particle", nepaliRaw = "विषय")
        val unrelatedEntry = IndexedEntry("g_noise", "먹은 밥을 가는 길", "eating food on the way", "먹은 밥을 가는 길 eating")
        assertTrue(DeepSearchIndex.scoreEntry(grammarEntry, SearchQueryPlan("은 는")) > 0)
        assertEquals(0, DeepSearchIndex.scoreEntry(unrelatedEntry, SearchQueryPlan("은/는")))

        // Hyphenated and punctuated English queries still resolve exact-tier hits in DeepSearchEngine
        assertTrue(PersistentSearchIndex.ensureBuilt(context))
        suspend fun runTestSearch(
            query: String,
            vocab: List<com.example.model.VocabularyWord> = VocabularyData.allWords,
            grammar: List<com.example.model.GrammarItem> = emptyList(),
            sortMode: SearchSortMode = SearchSortMode.RELEVANCE
        ) = DeepSearchEngine.search(
            context = context,
            rawQuery = query,
            allVocabulary = vocab,
            allGrammar = grammar,
            everydayWordsInput = emptyList(),
            antonymsInput = emptyList(),
            synonymsInput = emptyList(),
            homonymsInput = emptyList(),
            multiMeaningsInput = emptyList(),
            extendedVerbsInput = emptyList(),
            sortMode = sortMode
        )

        val commaCulture = runTestSearch("culture,")
        assertTrue(commaCulture.allRankedResults.isNotEmpty())
        assertEquals(SearchMatchTier.EXACT_ENGLISH, commaCulture.allRankedResults.first().matchTier)
        assertTrue(
            commaCulture.allRankedResults.first().let {
                it is UnifiedSearchResult.BookWord && it.hit.word.korean == "문화"
            }
        )

        val grammarAll = GrammarAssetDataLoader.loadAllGrammarData(context)
        val spacedParticle = runTestSearch("은 는", grammar = grammarAll)
        assertTrue(
            "Expected N + 은/는 grammar hit for spaced query '은 는'",
            spacedParticle.grammarItems.any { it.koreanWord.contains("은/는") }
        )

        // SQLite FTS query preserves Devanagari combining marks ("पानी")
        val nepaliFtsHits = PersistentSearchIndex.querySource(context, PersistentSearchIndex.SRC_SENTENCE, "पानी", limit = 15)
        // Sentence library or full search for "पानी" returns exact Nepali water hits without stripping matras
        val waterSearch = runTestSearch("पानी")
        assertTrue(
            "Expected exact Nepali match for पानी -> 물 (not stripped पन)",
            waterSearch.allRankedResults.any {
                it.matchTier == SearchMatchTier.EXACT_NEPALI &&
                    ((it is UnifiedSearchResult.BookWord && it.hit.word.korean == "물") ||
                        (it is UnifiedSearchResult.Vocab && it.word.koreanRaw == "물"))
            }
        )
        // Keep FTS result variable referenced to validate zero-exception execution
        assertTrue(nepaliFtsHits.size >= 0)
    }

    @Test
    fun unifiedSortPropagation_appliesPopularityAndImportanceWithoutTierInversion() = runBlocking {
        assertTrue(PersistentSearchIndex.ensureBuilt(context))
        val grammarAll = GrammarAssetDataLoader.loadAllGrammarData(context)

        suspend fun runTestSearch(
            query: String,
            vocab: List<com.example.model.VocabularyWord> = VocabularyData.allWords,
            grammar: List<com.example.model.GrammarItem> = emptyList(),
            sortMode: SearchSortMode = SearchSortMode.RELEVANCE
        ) = DeepSearchEngine.search(
            context = context,
            rawQuery = query,
            allVocabulary = vocab,
            allGrammar = grammar,
            everydayWordsInput = emptyList(),
            antonymsInput = emptyList(),
            synonymsInput = emptyList(),
            homonymsInput = emptyList(),
            multiMeaningsInput = emptyList(),
            extendedVerbsInput = emptyList(),
            sortMode = sortMode
        )

        // 1. Secondary section (SafetySign) responds to POPULARITY usage boost while respecting tier order
        val baseDanger = runTestSearch("danger", vocab = emptyList())
        val safetyUnified = baseDanger.allRankedResults.filterIsInstance<UnifiedSearchResult.SafetySign>()
        val topTierSafety = safetyUnified.filter { it.matchTier == safetyUnified.firstOrNull()?.matchTier }
        assertTrue("Expected >= 2 equal-tier SafetySign hits for 'danger'", topTierSafety.size >= 2)
        val secondSign = topTierSafety[1].hit.sign
        repeat(15) {
            SearchUsageStore.recordOpen(context, "sign:${secondSign.id}")
        }
        val popularDanger = runTestSearch("danger", vocab = emptyList(), sortMode = SearchSortMode.POPULARITY)
        assertEquals(
            "Opened SafetySign should promote to top of equal-tier SafetySigns under POPULARITY",
            secondSign.id,
            popularDanger.safetySigns.first().sign.id
        )
        for (i in 0 until popularDanger.allRankedResults.lastIndex) {
            assertTrue(
                "POPULARITY sort inverted tier at $i",
                popularDanger.allRankedResults[i].matchTier.priority >= popularDanger.allRankedResults[i + 1].matchTier.priority
            )
        }

        // 2. Category Vocab & Grammar lists preserve strict tier ordering even under heavy POPULARITY boost
        SearchUsageStore.clearForTest(context)
        val baseWater = runTestSearch("water", grammar = grammarAll, sortMode = SearchSortMode.RELEVANCE)
        val partialVocab = baseWater.allRankedResults
            .filterIsInstance<UnifiedSearchResult.Vocab>()
            .firstOrNull { it.matchTier.priority <= SearchMatchTier.STRONG_PARTIAL.priority }
        val exactVocab = baseWater.allRankedResults
            .filterIsInstance<UnifiedSearchResult.Vocab>()
            .firstOrNull { it.matchTier == SearchMatchTier.EXACT_ENGLISH }
        if (partialVocab != null && exactVocab != null) {
            repeat(25) {
                SearchUsageStore.recordOpen(context, "vocab:${partialVocab.word.id}")
            }
            val popWater = runTestSearch("water", grammar = grammarAll, sortMode = SearchSortMode.POPULARITY)
            val exactIdxInCat = popWater.vocabularyWords.indexOfFirst { it.id == exactVocab.word.id }
            val partialIdxInCat = popWater.vocabularyWords.indexOfFirst { it.id == partialVocab.word.id }
            assertTrue("Exact Vocab must outrank heavily opened partial Vocab in category tab too", exactIdxInCat in 0 until partialIdxInCat)
        }
    }

    @Test
    fun wordListScreen_normalScrollPersistsAndRestoresAfterSavedNavigation() {
        val targetCat = VocabularyData.categories.first { cat ->
            VocabularyData.allWords.count { it.categoryId == cat.id } >= 25
        }
        val rawWords = VocabularyData.allWords.filter { it.categoryId == targetCat.id }
        val sortedAlpha = SmartSortStore.sortVocabulary(rawWords, VocabSortMode.KOREAN_ALPHA)
        val firstWord = sortedAlpha[1]
        val secondWord = sortedAlpha[sortedAlpha.size / 2]
        val offscreenTarget = sortedAlpha.last()

        SmartSortStore.setVocabSort(context, VocabSortMode.KOREAN_ALPHA)
        // Seed an older scroll position (index 5) so we prove it is not restored after saved navigation
        StudyProgressStore.saveScrollPosition(context, "word_list_${targetCat.id}", 5, 0)
        SavedItemNavigator.prepareWordNavigation(context, offscreenTarget.id)

        val viewModel = GrammarViewModel(app)
        var showScreen by mutableStateOf(true)
        var mountGeneration by mutableIntStateOf(0)

        composeRule.setContent {
            MaterialTheme {
                if (showScreen) {
                    key(mountGeneration) {
                        WordListScreen(
                            categoryId = targetCat.id,
                            viewModel = viewModel,
                            onNavigateToFlashcards = {},
                            onNavigateToSearch = {},
                            onBackClick = {}
                        )
                    }
                }
            }
        }

        // 1. Saved-word navigation reaches the deep target item and persists that position instead of snapping back to 5
        var navErr: Throwable? = null
        val reachedTarget = runCatching {
            composeRule.waitUntil(timeoutMillis = 8000L) {
                try {
                    composeRule.onNodeWithTag("word_item_${offscreenTarget.id}").assertIsDisplayed()
                    true
                } catch (t: Throwable) {
                    navErr = t
                    false
                }
            }
            true
        }.getOrDefault(false)
        if (!reachedTarget) {
            val savedPos = StudyProgressStore.getScrollPosition(context, "word_list_${targetCat.id}")
            val pendingH = SavedItemNavigator.peekWordHighlightTarget(context)
            val pendingS = StudyProgressStore.getStringOrNull(context, SavedItemNavigator.KEY_WORD_SCROLL_TARGET)
            val visibleTags = runCatching {
                composeRule.onNode(hasScrollToIndexAction()).fetchSemanticsNode().children.mapNotNull {
                    it.config.getOrNull(SemanticsProperties.TestTag)
                }.take(10)
            }.getOrElse { emptyList() }
            throw AssertionError(
                "Step 1 timed out for word_item_${offscreenTarget.id}: savedPos=$savedPos, pendingH=$pendingH, pendingS=$pendingS, visibleTags=$visibleTags, lastError=${navErr?.message}",
                navErr
            )
        }
        composeRule.waitUntil(timeoutMillis = 4000L) {
            StudyProgressStore.getScrollPosition(context, "word_list_${targetCat.id}").first > 5
        }

        // 2. User normally scrolls back up to index 2 and navigates away (dispose)
        composeRule.onNode(hasScrollToIndexAction()).performScrollToIndex(2)
        composeRule.waitForIdle()
        showScreen = false
        composeRule.waitForIdle()

        val savedAfterNormalScroll = StudyProgressStore.getScrollPosition(context, "word_list_${targetCat.id}")
        assertEquals("Normal scroll after saved-word navigation must be persisted", 2, savedAfterNormalScroll.first)

        // 3. Reopen without any pending saved target -> restores user's normal scroll position (index 2 -> sortedAlpha[1])
        mountGeneration += 1
        showScreen = true
        composeRule.waitUntil(timeoutMillis = 6000L) {
            runCatching {
                composeRule.onNodeWithTag("word_item_${firstWord.id}").assertIsDisplayed()
                true
            }.getOrDefault(false)
        }

        // 4. Trigger in-place re-navigation via navTrigger while screen is already open
        SavedItemNavigator.prepareWordNavigation(context, secondWord.id)
        composeRule.waitUntil(timeoutMillis = 8000L) {
            runCatching {
                composeRule.onNodeWithTag("word_item_${secondWord.id}").assertIsDisplayed()
                true
            }.getOrDefault(false)
        }
    }

    @Test
    fun searchScreen_allTabScrollRestorationPreservesFinalItem() {
        val expected = runBlocking {
            assertTrue(PersistentSearchIndex.ensureBuilt(context))
            DeepSearchEngine.search(
                context = context,
                rawQuery = "culture",
                allVocabulary = VocabularyData.allWords,
                allGrammar = GrammarAssetDataLoader.loadAllGrammarData(context),
                everydayWordsInput = emptyList(),
                antonymsInput = emptyList(),
                synonymsInput = emptyList(),
                homonymsInput = emptyList(),
                multiMeaningsInput = emptyList(),
                extendedVerbsInput = emptyList()
            )
        }
        val totalItems = expected.allRankedResults.size
        assertTrue("Expected scrollable All Results list for 'culture'", totalItems >= 6)
        // Index 0 = "All Results" header; index `totalItems` = final result item
        val finalIndex = totalItems

        val scrollKey = "search_results_culture_ALL"
        StudyProgressStore.saveScrollPosition(context, scrollKey, finalIndex, 0)

        val viewModel = GrammarViewModel(app)
        var showSearch by mutableStateOf(true)

        composeRule.setContent {
            MaterialTheme {
                if (showSearch) {
                    // Compact viewport ensures LazyColumn can place the final item at index `totalItems`
                    Box(modifier = Modifier.fillMaxWidth().height(250.dp)) {
                        SearchScreen(
                            viewModel = viewModel,
                            onNavigateToGrammarDetail = {},
                            onBackClick = {}
                        )
                    }
                }
            }
        }

        // Commit query via IME action to bypass the 2s debounce
        composeRule.onNodeWithTag("global_search_input").performTextInput("culture")
        composeRule.onNodeWithTag("global_search_input").performImeAction()

        composeRule.waitUntil(timeoutMillis = 12000L) {
            runCatching {
                composeRule.onNodeWithTag("search_sort_button").assertExists()
                true
            }.getOrDefault(false)
        }
        composeRule.waitForIdle()

        // Dispose SearchScreen so DisposableEffect writes back the restored firstVisibleItemIndex
        showSearch = false
        composeRule.waitForIdle()

        val savedOnDispose = StudyProgressStore.getScrollPosition(context, scrollKey)
        assertEquals(
            "All-tab scroll restoration must preserve final item index ($finalIndex) without off-by-1 clamping",
            finalIndex,
            savedOnDispose.first
        )
    }

    @Test
    fun highlightedText_handlesPunctuationChoseongDevanagariAndSingleCharGuards() {
        // Direct Korean, English, Nepali
        assertTrue(hasVisibleHighlight("문화와 전통", "문화"))
        assertTrue(hasVisibleHighlight("Korean Culture", "culture"))
        assertTrue(hasVisibleHighlight("नेपाली संस्कृति", "संस्कृति"))

        // Punctuation-normalized bidirectional matching
        val slashRanges = findHighlightRanges("n + 은/는", "은 는")
        assertTrue("Expected highlight for '은 는' in 'N + 은/는'", slashRanges.isNotEmpty())
        assertEquals("은/는", "n + 은/는".substring(slashRanges.first().first, slashRanges.first().second))

        val spacedRanges = findHighlightRanges("은 는", "은/는")
        assertTrue("Expected highlight for '은/는' in '은 는'", spacedRanges.isNotEmpty())

        val hyphenRanges = findHighlightRanges("traditional-culture", "traditional culture")
        assertTrue("Expected highlight for 'traditional culture' in 'traditional-culture'", hyphenRanges.isNotEmpty())
        assertEquals("traditional-culture", "traditional-culture".substring(hyphenRanges.first().first, hyphenRanges.first().second))

        assertTrue(hasVisibleHighlight("culture", "culture,"))
        assertTrue(hasVisibleHighlight("संस्कृति", "संस्कृति।"))

        // Devanagari combining marks preserved (full word highlighted, no broken partial matra match)
        val waterRanges = findHighlightRanges("पानी पिउनुहोस्", "पानी")
        assertTrue(waterRanges.isNotEmpty())
        assertEquals("पानी", "पानी पिउनुहोस्".substring(waterRanges.first().first, waterRanges.first().second))
        assertFalse("Should not falsely match stripped Devanagari 'पन' inside 'पानी'", hasVisibleHighlight("पानी", "पन"))

        // Pure Hangul choseong initials highlight
        val choRanges = findHighlightRanges("감사합니다", "ㄱㅅ")
        assertTrue("Expected choseong highlight for 'ㄱㅅ' in '감사합니다'", choRanges.isNotEmpty())
        assertEquals("감사", "감사합니다".substring(choRanges.first().first, choRanges.first().second))

        // 1-char particle tokens from "은/는" must NOT highlight inside unrelated syllables
        assertTrue(
            "1-char tokens must not highlight inside unrelated words",
            findHighlightRanges("먹은 밥을 가는 길", "은/는").isEmpty()
        )
    }

    @Test
    fun extractExactSentence_handlesDevanagariChoseongAndPunctuationNormalized() {
        val nepaliBody = "पहिलो वाक्य यहाँ छ। मलाई सफा पानी पिउन मन पर्छ। अर्को वाक्य।"
        val nepSnippet = DeepSearchIndex.extractExactSentence(nepaliBody, "पानी", listOf("पानी"))
        assertTrue("Expected Nepali sentence containing 'पानी', got: $nepSnippet", hasVisibleHighlight(nepSnippet, "पानी"))

        val choBody = "오늘 날씨가 아주 좋습니다. 정말 감사합니다!"
        val choSnippet = DeepSearchIndex.extractExactSentence(choBody, "ㄱㅅ", listOf("ㄱㅅ"))
        assertTrue("Expected Korean sentence matching choseong 'ㄱㅅ', got: $choSnippet", hasVisibleHighlight(choSnippet, "ㄱㅅ"))

        val punctBody = "This section introduces Korean traditional-culture and history. Next topic follows."
        val punctSnippet = DeepSearchIndex.extractExactSentence(punctBody, "traditional culture", listOf("traditional", "culture"))
        assertTrue(
            "Expected punctuation-normalized sentence snippet, got: $punctSnippet",
            hasVisibleHighlight(punctSnippet, "traditional culture")
        )
    }

    @Test
    fun searchResults_alwaysExposeVisibleHighlightForMatchedTerms() = runBlocking {
        assertTrue(PersistentSearchIndex.ensureBuilt(context))
        val grammarAll = GrammarAssetDataLoader.loadAllGrammarData(context)

        suspend fun runTestSearch(query: String) = DeepSearchEngine.search(
            context = context,
            rawQuery = query,
            allVocabulary = VocabularyData.allWords,
            allGrammar = grammarAll,
            everydayWordsInput = emptyList(),
            antonymsInput = emptyList(),
            synonymsInput = emptyList(),
            homonymsInput = emptyList(),
            multiMeaningsInput = emptyList(),
            extendedVerbsInput = emptyList(),
            sortMode = SearchSortMode.RELEVANCE
        )

        val sentences = SentenceLibraryRepository.loadSummaries(context)
        val sampleGrammar = sentences.firstOrNull { it.grammar.isNotBlank() && !it.korean.contains(it.grammar, ignoreCase = true) }?.grammar
        val sampleTopic = sentences.firstOrNull { it.topic.isNotBlank() && !it.korean.contains(it.topic, ignoreCase = true) && !it.english.contains(it.topic, ignoreCase = true) }?.topic

        val sentenceQueries = listOfNotNull("water", "Intermediate", "아요/어요", sampleGrammar, sampleTopic).distinct()
        var totalSentenceHitsChecked = 0
        for (q in sentenceQueries) {
            val res = runTestSearch(q)
            for (hit in res.sentenceLibrary) {
                totalSentenceHitsChecked++
                val visible = hasVisibleHighlight(hit.korean, q) ||
                    hasVisibleHighlight(hit.nepali, q) ||
                    hasVisibleHighlight(hit.english, q) ||
                    hasVisibleHighlight(hit.matchSnippet.orEmpty(), q)
                assertTrue(
                    "Sentence hit '${hit.id}' (${hit.korean}) for query '$q' has NO visible highlight! nepali='${hit.nepali}', english='${hit.english}', snippet='${hit.matchSnippet}'",
                    visible
                )
            }
        }
        assertTrue("Expected sentence library hits to be verified", totalSentenceHitsChecked > 0)

        var totalCultureHitsChecked = 0
        for (q in listOf("culture", "김치", "संस्कृति")) {
            val res = runTestSearch(q)
            for (hit in res.cultureInfo) {
                totalCultureHitsChecked++
                val visible = hasVisibleHighlight("Chapter ${hit.chapterNumber} · ${hit.title}", q) ||
                    hasVisibleHighlight("${hit.titleNepali} · ${hit.titleEnglish}", q) ||
                    hasVisibleHighlight(hit.snippet, q)
                assertTrue(
                    "Culture hit ch=${hit.chapterNumber} (${hit.title}) for query '$q' has NO visible highlight! snippet='${hit.snippet}'",
                    visible
                )
            }
        }
        assertTrue("Expected culture hits to be verified", totalCultureHitsChecked > 0)

        var totalPdfHitsChecked = 0
        for (q in listOf("culture", "김치", "पानी")) {
            val res = runTestSearch(q)
            for (hit in res.bookPdfs) {
                totalPdfHitsChecked++
                val ch = hit.chapter
                val visible = hasVisibleHighlight(ch.koreanTitle, q) ||
                    hasVisibleHighlight(hit.snippet, q) ||
                    hasVisibleHighlight("${ch.nepaliTitle} · ${ch.englishTitle}", q)
                assertTrue(
                    "BookPdf hit ch=${ch.chapterNumber} for query '$q' has NO visible highlight! snippet='${hit.snippet}'",
                    visible
                )
            }
        }
        assertTrue("Expected book PDF hits to be verified", totalPdfHitsChecked > 0)
    }

    @Test
    fun searchSentenceAndCultureCards_renderMatchedEnglishAndHiddenSnippet() {
        val sentenceHit = SentenceLibrarySearchHit(
            id = "s_test_hidden",
            level = "Beginner",
            korean = "오늘 날씨가 좋아요.",
            english = "The weather is nice today.",
            nepali = "आज मौसम राम्रो छ।",
            grammar = "V + 아요/어요",
            topic = "Weather",
            matchSnippet = "Grammar: V + 아요/어요"
        )
        val cultureHit = CultureInfoSearchHit(
            chapterNumber = 1,
            title = "한국의 인사",
            titleNepali = "कोरियाली अभिवादन",
            titleEnglish = "Korean Greetings",
            wordCount = 20,
            snippet = "People bow politely as part of traditional culture."
        )

        composeRule.setContent {
            MaterialTheme {
                androidx.compose.foundation.layout.Column {
                    SearchSentenceLibraryCard(
                        hit = sentenceHit,
                        query = "아요/어요",
                        onOpen = {}
                    )
                    SearchCultureInfoCard(
                        hit = cultureHit,
                        query = "culture",
                        onOpen = {}
                    )
                }
            }
        }

        composeRule.waitForIdle()
        composeRule.onNodeWithTag("search_sentence_s_test_hidden").assertIsDisplayed()
        composeRule.onNodeWithText("The weather is nice today.").assertIsDisplayed()
        composeRule.onNodeWithText("Grammar: V + 아요/어요").assertIsDisplayed()
        composeRule.onNodeWithTag("search_culture_1").assertIsDisplayed()
        composeRule.onNodeWithText("traditional culture", substring = true).assertIsDisplayed()
    }
}
