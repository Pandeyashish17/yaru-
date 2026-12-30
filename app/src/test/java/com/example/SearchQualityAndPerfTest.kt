package com.example

import android.content.Context
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.test.core.app.ApplicationProvider
import com.example.data.DeepSearchEngine
import com.example.data.PersistentSearchIndex
import com.example.data.SearchContentClass
import com.example.data.SearchPreparationCoordinator
import com.example.data.SearchSortMode
import com.example.data.SearchTextMatcher
import com.example.data.SearchUsageStore
import com.example.data.StudyProgressStore
import com.example.data.UnifiedSearchResult
import com.example.data.VocabularyData
import com.example.ui.components.rememberPersistentLazyListState
import com.example.ui.screens.CultureInfoListScreen
import com.example.ui.theme.KoreanGrammarTheme
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class SearchQualityAndPerfTest {

    @get:Rule
    val composeRule = createComposeRule()

    private lateinit var context: Context

    @Before
    fun setUp() {
        context = ApplicationProvider.getApplicationContext()
        SearchUsageStore.clearForTest(context)
    }

    @Test
    fun buildTimeFingerprint_isValidSha256Hex() {
        val fp = BuildConfig.SEARCH_ASSETS_FINGERPRINT
        assertEquals("SEARCH_ASSETS_FINGERPRINT must be 64-char SHA-256 hex", 64, fp.length)
        assertTrue(fp.all { it in '0'..'9' || it in 'a'..'f' })
        val stamp = PersistentSearchIndex.getBuildTimeStamp()
        assertTrue(stamp.startsWith("${PersistentSearchIndex.INDEX_SCHEMA_VERSION}_"))
        assertTrue(stamp.endsWith(fp))
    }

    @Test
    fun coldRestartAndWarmInit_persistsPhrasesAndBookWordsAndMeasuresTimings() = runBlocking {
        // 1. Delete existing DB file to measure a genuine cold build from scratch
        context.deleteDatabase("global_search_index.db")
        SearchPreparationCoordinator.resetForRestartTest()
        val rebuildsBefore = PersistentSearchIndex.rebuildExecutionCount.get()

        val coldStartNs = System.nanoTime()
        val results = (1..4).map {
            async { SearchPreparationCoordinator.ensurePrepared(context) }
        }.awaitAll()
        val coldMs = (System.nanoTime() - coldStartNs) / 1_000_000.0
        val coldRebuilds = PersistentSearchIndex.rebuildExecutionCount.get() - rebuildsBefore

        assertTrue(results.all { it })
        assertEquals("Concurrent cold callers must coalesce to 1 rebuild", 1, coldRebuilds)
        assertTrue(PersistentSearchIndex.hasPersistedSource(context, PersistentSearchIndex.SRC_PHRASE))
        assertTrue(PersistentSearchIndex.hasPersistedSource(context, PersistentSearchIndex.SRC_BOOK_WORD))
        assertTrue(PersistentSearchIndex.getPersistedSourceCount(context, PersistentSearchIndex.SRC_PHRASE) > 100)
        assertTrue(PersistentSearchIndex.getPersistedSourceCount(context, PersistentSearchIndex.SRC_BOOK_WORD) > 1000)

        // 2. Simulate process restart keeping SQLite DB on disk
        SearchPreparationCoordinator.resetForRestartTest()
        val warmRebuildsBefore = PersistentSearchIndex.rebuildExecutionCount.get()
        val warmStartNs = System.nanoTime()
        val warmReady = SearchPreparationCoordinator.isReady(context)
        val warmMs = (System.nanoTime() - warmStartNs) / 1_000_000.0
        val warmRebuilds = PersistentSearchIndex.rebuildExecutionCount.get() - warmRebuildsBefore

        assertTrue("Warm restart must reuse existing SQLite index", warmReady)
        assertEquals("Warm restart must execute 0 rebuilds", 0, warmRebuilds)
        assertTrue(PersistentSearchIndex.hasPersistedSource(context, PersistentSearchIndex.SRC_PHRASE))
        assertTrue(PersistentSearchIndex.hasPersistedSource(context, PersistentSearchIndex.SRC_BOOK_WORD))

        // 3. Measure first cold-after-restart search + repeated warm queries across KO/NE/EN
        val queries = listOf("yes", "culture", "물", "पानी", "ㄱㅅ")
        for (q in queries) {
            val qStart = System.nanoTime()
            val res = DeepSearchEngine.search(
                context = context,
                rawQuery = q,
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
            val qMs = (System.nanoTime() - qStart) / 1_000_000.0
            println(
                "PERF_QUERY_FIRST query='$q' timeMs=${"%.2f".format(qMs)} " +
                    "refCount=${res.allRankedResults.size} practiceCount=${res.practiceRankedResults.size} " +
                    "genCount=${res.generatedRankedResults.size} phrases=${res.phrases.size} bookWords=${res.bookWords.size}"
            )
        }
        // Repeated warm pass
        for (q in queries) {
            val qStart = System.nanoTime()
            val res = DeepSearchEngine.search(
                context = context,
                rawQuery = q,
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
            val qMs = (System.nanoTime() - qStart) / 1_000_000.0
            println(
                "PERF_QUERY_WARM query='$q' timeMs=${"%.2f".format(qMs)} " +
                    "refCount=${res.allRankedResults.size} practiceCount=${res.practiceRankedResults.size} " +
                    "genCount=${res.generatedRankedResults.size}"
            )
        }
        println(
            "PERF_INIT coldBuildMs=${"%.2f".format(coldMs)} coldRebuilds=$coldRebuilds " +
                "warmCheckMs=${"%.2f".format(warmMs)} warmRebuilds=$warmRebuilds " +
                "phrases=${PersistentSearchIndex.getPersistedSourceCount(context, PersistentSearchIndex.SRC_PHRASE)} " +
                "bookWords=${PersistentSearchIndex.getPersistedSourceCount(context, PersistentSearchIndex.SRC_BOOK_WORD)}"
        )
    }

    @Test
    fun searchCulture_excludesAgricultureCategoryWordsAndSnippets() = runBlocking {
        assertTrue(SearchPreparationCoordinator.ensurePrepared(context))
        val res = DeepSearchEngine.search(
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

        val forbiddenAgricultureNoise = setOf(
            "콤바인", "착유기", "거두다", "집어등", "양망기",
            "쇠사슬", "도르래", "바늘대", "돼지우리", "파종상자"
        )
        val badVocab = res.vocabularyWords.filter { it.koreanRaw in forbiddenAgricultureNoise }
        assertTrue(
            "Vocabulary search must never match categoryId 'agriculture' for 'culture', found: ${badVocab.map { it.koreanRaw }}",
            badVocab.isEmpty()
        )
        val badCategorySnippets = res.vocabMatchSnippets.values.filter {
            it.contains("Category:", ignoreCase = true) || it.contains("agriculture", ignoreCase = true)
        }
        assertTrue(
            "Vocab snippets must never display Category labels, found: $badCategorySnippets",
            badCategorySnippets.isEmpty()
        )
        assertTrue(
            "Exact book word '문화' (culture) must remain present",
            res.bookWords.any { it.word.korean == "문화" && it.word.english.equals("culture", ignoreCase = true) }
        )
        assertEquals(
            "Exact 'culture' match must rank above partial matches at top of All Results",
            "문화",
            (res.allRankedResults.firstOrNull() as? UnifiedSearchResult.BookWord)?.hit?.word?.korean
        )
    }

    @Test
    fun searchYes_excludesCategoryOnlyReplyNoise() = runBlocking {
        assertTrue(SearchPreparationCoordinator.ensurePrepared(context))
        val res = DeepSearchEngine.search(
            context = context,
            rawQuery = "yes",
            allVocabulary = emptyList(),
            allGrammar = emptyList(),
            everydayWordsInput = emptyList(),
            antonymsInput = emptyList(),
            synonymsInput = emptyList(),
            homonymsInput = emptyList(),
            multiMeaningsInput = emptyList(),
            extendedVerbsInput = emptyList(),
            sortMode = SearchSortMode.RELEVANCE
        )
        val forbiddenKorean = setOf(
            "30분 정도요.",
            "설마 정말요.",
            "물론이요 품질 먼저요.",
            "싸움도 드라마도 없이요."
        )
        val badPhrases = res.phrases.filter { it.phrase.korean in forbiddenKorean }
        assertTrue(
            "Unrelated phrases from 03_yes_no_and_basic_replies.json must not match 'yes', found: ${badPhrases.map { it.phrase.korean }}",
            badPhrases.isEmpty()
        )
        val badUnified = res.allRankedResults
            .filterIsInstance<UnifiedSearchResult.Phrase>()
            .filter { it.hit.phrase.korean in forbiddenKorean }
        assertTrue(badUnified.isEmpty())

        for (p in res.phrases) {
            val vis = "${p.phrase.korean} ${p.phrase.english}".lowercase()
            assertTrue(
                "Phrase '${p.phrase.korean}' / '${p.phrase.english}' does not contain 'yes' match",
                vis.contains("yes")
            )
        }
    }

    @Test
    fun searchAllTabIncludesEveryCategoryGloballyRankedAndPreventsDuplicates() = runBlocking {
        assertTrue(SearchPreparationCoordinator.awaitFullWarmUp(context))
        val res = DeepSearchEngine.search(
            context = context,
            rawQuery = "가다",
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

        assertTrue(
            "practiceRankedResults must contain ONLY PRACTICE content",
            res.practiceRankedResults.all { it.contentClass == SearchContentClass.PRACTICE }
        )
        assertTrue(
            "generatedRankedResults must contain ONLY GENERATED content",
            res.generatedRankedResults.all { it.contentClass == SearchContentClass.GENERATED }
        )

        val allKeys = res.allRankedResults.map { it.stableKey }.toSet()
        val practiceKeys = res.practiceRankedResults.map { it.stableKey }.toSet()
        val genKeys = res.generatedRankedResults.map { it.stableKey }.toSet()
        val refKeys = res.allRankedResults
            .filter { it.contentClass == SearchContentClass.REFERENCE }
            .map { it.stableKey }
            .toSet()

        assertEquals("allRankedResults must have no duplicate stableKeys", res.allRankedResults.size, allKeys.size)
        assertEquals("practiceRankedResults must have no duplicate stableKeys", res.practiceRankedResults.size, practiceKeys.size)
        assertEquals("generatedRankedResults must have no duplicate stableKeys", res.generatedRankedResults.size, genKeys.size)
        assertTrue("All tab must include every PRACTICE result", allKeys.containsAll(practiceKeys))
        assertTrue("All tab must include every GENERATED result", allKeys.containsAll(genKeys))
        assertEquals(
            "All tab must equal union of REFERENCE + PRACTICE + GENERATED unique items",
            refKeys.size + practiceKeys.size + genKeys.size,
            allKeys.size
        )
        assertTrue("Disjoint classes: ref vs practice", refKeys.intersect(practiceKeys).isEmpty())
        assertTrue("Disjoint classes: ref vs generated", refKeys.intersect(genKeys).isEmpty())
        assertTrue("Disjoint classes: practice vs generated", practiceKeys.intersect(genKeys).isEmpty())

        assertTrue("Expected removed practice hits to be empty for '가다'", res.practiceRankedResults.isEmpty())
        assertTrue("Expected generated hits (verb transformer) for '가다'", res.generatedRankedResults.isNotEmpty())
        assertTrue(
            "Removed sections must not appear in All tab",
            res.allRankedResults.none {
                it is UnifiedSearchResult.VoiceShadowing ||
                    it is UnifiedSearchResult.SentenceBuilding ||
                    it is UnifiedSearchResult.GrammarQuiz ||
                    it is UnifiedSearchResult.EarTraining ||
                    it is UnifiedSearchResult.RealLifeLabel ||
                    it is UnifiedSearchResult.Helpline ||
                    it is UnifiedSearchResult.Batchim ||
                    it is UnifiedSearchResult.Hangul
            }
        )
        assertTrue(
            "All tab must still contain kept generated items like VerbTransformer",
            res.allRankedResults.any { it is UnifiedSearchResult.VerbTransformer }
        )

        for (i in 0 until res.allRankedResults.lastIndex) {
            val a = res.allRankedResults[i]
            val b = res.allRankedResults[i + 1]
            assertTrue(
                "Global ranking violation at $i: $a before $b",
                UnifiedSearchResult.GLOBAL_COMPARATOR.compare(a, b) <= 0
            )
            assertTrue(
                "GlobalRankBucket inverted at $i: ${a.globalRankBucket} before ${b.globalRankBucket}",
                a.globalRankBucket.priority >= b.globalRankBucket.priority
            )
        }
        // Practice and generated items must appear strictly after all reference items
        val firstNonRefIdx = res.allRankedResults.indexOfFirst { it.contentClass != SearchContentClass.REFERENCE }
        assertTrue("Expected non-reference items in All tab for '가다'", firstNonRefIdx > 0)
        assertTrue(
            "No REFERENCE item may appear after a PRACTICE/GENERATED item in All tab",
            res.allRankedResults.drop(firstNonRefIdx).all { it.contentClass != SearchContentClass.REFERENCE }
        )
        for (i in 0 until res.practiceRankedResults.lastIndex) {
            assertTrue(
                res.practiceRankedResults[i].matchTier.priority >= res.practiceRankedResults[i + 1].matchTier.priority
            )
        }
        for (i in 0 until res.generatedRankedResults.lastIndex) {
            assertTrue(
                res.generatedRankedResults[i].matchTier.priority >= res.generatedRankedResults[i + 1].matchTier.priority
            )
        }
    }

    @Test
    fun searchPreparationCoordinator_singleFlightWarmsSqliteAndReusableMemoryIndexes() = runBlocking {
        SearchPreparationCoordinator.resetForRestartTest()
        val startsBefore = SearchPreparationCoordinator.warmUpStartCount.get()
        val results = (1..4).map {
            async { SearchPreparationCoordinator.awaitFullWarmUp(context) }
        }.awaitAll()
        val startsDelta = SearchPreparationCoordinator.warmUpStartCount.get() - startsBefore

        assertTrue("All concurrent warm-up callers must succeed", results.all { it })
        assertEquals("Concurrent warm-up calls must coalesce into one single-flight job", 1, startsDelta)
        assertTrue("Persistent SQLite index must be ready", SearchPreparationCoordinator.isReady(context))
        assertTrue("Reusable in-memory indexes must be warmed", SearchPreparationCoordinator.isInMemoryWarmUpComplete())
        assertTrue("Core in-memory indexes must report warm", DeepSearchEngine.areCoreInMemoryIndexesWarm())

        // Calling startBackgroundWarmUp again after completion must reuse the completed job
        val secondResult = SearchPreparationCoordinator.startBackgroundWarmUp(context).await()
        assertTrue(secondResult)
        assertEquals(
            "Completed warm-up must be reused without starting a duplicate job",
            1,
            SearchPreparationCoordinator.warmUpStartCount.get() - startsBefore
        )
    }

    @Test
    fun globalRankHierarchy_ordersExactWordAboveExactSentenceAbovePartialAboveFuzzyAbovePracticeGenerated() {
        val sampleWord = VocabularyData.allWords.first()
        val exactKoreanWord = UnifiedSearchResult.Vocab(
            word = sampleWord,
            matchSnippet = null,
            stableKey = "w_exact_ko",
            matchTier = com.example.data.SearchMatchTier.EXACT_KOREAN,
            score = 1000,
            originalOrder = 0
        )
        val exactEnglishWord = UnifiedSearchResult.BookWord(
            hit = com.example.data.BookWordSearchHit(
                word = com.example.model.BookWord(id = 1, korean = "문화", english = "culture", nepali = "संस्कृति"),
                chapterNumber = 1,
                chapterTitle = "Lesson 1"
            ),
            stableKey = "bw_exact_en",
            matchTier = com.example.data.SearchMatchTier.EXACT_ENGLISH,
            score = 965,
            originalOrder = 1
        )
        val exactSentence = UnifiedSearchResult.SentenceLibrary(
            hit = com.example.data.SentenceLibrarySearchHit(
                id = "s1",
                level = "Beginner",
                korean = "안녕하세요",
                english = "Hello",
                nepali = "नमस्ते"
            ),
            stableKey = "sent_exact",
            matchTier = com.example.data.SearchMatchTier.EXACT_KOREAN,
            score = 1040,
            originalOrder = 2
        )
        val strongPartialRef = UnifiedSearchResult.Vocab(
            word = sampleWord,
            matchSnippet = null,
            stableKey = "w_partial",
            matchTier = com.example.data.SearchMatchTier.STRONG_PARTIAL,
            score = 780,
            originalOrder = 3
        )
        val fuzzyRef = UnifiedSearchResult.Vocab(
            word = sampleWord,
            matchSnippet = null,
            stableKey = "w_fuzzy",
            matchTier = com.example.data.SearchMatchTier.FUZZY,
            score = 320,
            originalOrder = 4
        )
        val practiceExact = UnifiedSearchResult.VoiceShadowing(
            hit = com.example.data.VoiceShadowingSearchHit(
                passage = com.example.data.ShadowingPassage(
                    id = "sh1",
                    number = 1,
                    category = com.example.data.ShadowingCategory.DAILY_LIFE,
                    title = "Greeting",
                    difficulty = "Beginner",
                    korean = "안녕하세요",
                    english = "Hello",
                    nepali = "नमस्ते"
                ),
                snippet = "안녕하세요"
            ),
            stableKey = "sh_exact",
            matchTier = com.example.data.SearchMatchTier.EXACT_KOREAN,
            score = 1200,
            originalOrder = 5
        )
        val sampleVerb = com.example.data.VerbTransformerRepository.verbs.first()
        val generatedExact = UnifiedSearchResult.VerbTransformer(
            hit = com.example.data.VerbTransformerSearchHit(
                verbIndex = 0,
                verb = sampleVerb,
                matchedEnding = com.example.data.VerbEndingType.entries.first(),
                matchedForm = com.example.data.VerbFormDisplay(
                    fullForm = sampleVerb.presentKo,
                    nepali = sampleVerb.nePresent,
                    exampleKo = "",
                    exampleNe = "",
                    grammarNoteNe = ""
                )
            ),
            stableKey = "vt_exact",
            matchTier = com.example.data.SearchMatchTier.EXACT_KOREAN,
            score = 1250,
            originalOrder = 6
        )

        val sorted = listOf(
            generatedExact,
            practiceExact,
            fuzzyRef,
            strongPartialRef,
            exactSentence,
            exactEnglishWord,
            exactKoreanWord
        ).sortedWith(UnifiedSearchResult.GLOBAL_COMPARATOR)

        assertEquals(
            listOf("w_exact_ko", "bw_exact_en", "sent_exact", "w_partial", "w_fuzzy", "vt_exact", "sh_exact"),
            sorted.map { it.stableKey }
        )
        assertEquals(com.example.data.GlobalRankBucket.EXACT_WORD_MEANING, sorted[0].globalRankBucket)
        assertEquals(com.example.data.GlobalRankBucket.EXACT_WORD_MEANING, sorted[1].globalRankBucket)
        assertEquals(com.example.data.GlobalRankBucket.EXACT_SENTENCE, sorted[2].globalRankBucket)
        assertEquals(com.example.data.GlobalRankBucket.STRONG_PARTIAL, sorted[3].globalRankBucket)
        assertEquals(com.example.data.GlobalRankBucket.FUZZY, sorted[4].globalRankBucket)
        assertEquals(com.example.data.GlobalRankBucket.PRACTICE_GENERATED, sorted[5].globalRankBucket)
        assertEquals(com.example.data.GlobalRankBucket.PRACTICE_GENERATED, sorted[6].globalRankBucket)
    }

    @Test
    fun realSearch_exactSentenceRanksInSentenceBucketAbovePartialAndPractice() = runBlocking {
        assertTrue(SearchPreparationCoordinator.awaitFullWarmUp(context))
        val targetSentence = PersistentSearchIndex.loadSentenceSummaries(context)
            ?.firstOrNull { it.korean.contains(" ") && it.korean.length in 8..30 }
        assertTrue("Expected a multi-word sentence in SentenceLibrary", targetSentence != null)

        val res = DeepSearchEngine.search(
            context = context,
            rawQuery = targetSentence!!.korean,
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

        val exactSentenceIdx = res.allRankedResults.indexOfFirst {
            it is UnifiedSearchResult.SentenceLibrary &&
                it.globalRankBucket == com.example.data.GlobalRankBucket.EXACT_SENTENCE &&
                it.hit.korean == targetSentence.korean
        }
        assertTrue(
            "Exact SentenceLibrary match '${targetSentence.korean}' must appear in EXACT_SENTENCE bucket",
            exactSentenceIdx >= 0
        )
        val firstPartialIdx = res.allRankedResults.indexOfFirst {
            it.globalRankBucket == com.example.data.GlobalRankBucket.STRONG_PARTIAL ||
                it.globalRankBucket == com.example.data.GlobalRankBucket.FUZZY
        }
        if (firstPartialIdx >= 0) {
            assertTrue(
                "Exact sentence must rank above partial/fuzzy matches",
                exactSentenceIdx < firstPartialIdx
            )
        }
        val firstPracticeIdx = res.allRankedResults.indexOfFirst {
            it.globalRankBucket == com.example.data.GlobalRankBucket.PRACTICE_GENERATED
        }
        if (firstPracticeIdx >= 0) {
            assertTrue(
                "Exact sentence must rank above practice/generated matches",
                exactSentenceIdx < firstPracticeIdx
            )
        }
    }

    @Test
    fun sectionProgressPersists_whilePersistentLazyListStateOpensAtTop() {
        StudyProgressStore.clearLastVisitedSection(context, "test_scope")
        assertNull(StudyProgressStore.getLastVisitedSection(context, "test_scope"))
        StudyProgressStore.saveLastVisitedSection(context, "test_scope", "chapter_12")
        assertEquals("chapter_12", StudyProgressStore.getLastVisitedSection(context, "test_scope"))

        // Seed an exact scroll position and prove rememberPersistentLazyListState ignores it
        StudyProgressStore.saveScrollPosition(context, "no_restore_key", 15, 120)
        var initialFirstVisible = -1
        var initialOffset = -1
        var show by mutableStateOf(true)
        composeRule.setContent {
            if (show) {
                val state = rememberPersistentLazyListState(key = "no_restore_key", isReady = true, itemCount = 50)
                LaunchedEffect(state) {
                    initialFirstVisible = state.firstVisibleItemIndex
                    initialOffset = state.firstVisibleItemScrollOffset
                }
                LazyColumn(state = state) {
                    items(50) { }
                }
            }
        }
        composeRule.waitForIdle()
        assertEquals("Must open at item 0", 0, initialFirstVisible)
        assertEquals("Must open at offset 0", 0, initialOffset)
        show = false
        composeRule.waitForIdle()
        // Disposing must NOT overwrite or write scroll offsets
        assertEquals(15 to 120, StudyProgressStore.getScrollPosition(context, "no_restore_key"))
    }

    @Test
    fun searchTextMatcher_singlePassNormalizationMatchesPunctuationVariants() {
        assertEquals("은 는", SearchTextMatcher.normalizeGeneral("은/는"))
        assertEquals("은 는", SearchTextMatcher.normalizeGeneral("은   는"))
        assertEquals("culture", SearchTextMatcher.normalizeEnglish("culture,"))
        assertEquals("art culture", SearchTextMatcher.normalizeEnglish("art/culture!"))
        assertTrue(SearchTextMatcher.matchesExactNormalizedSegment("art/culture", "culture", isEnglish = true))
        assertTrue(SearchTextMatcher.matchesExactNormalizedSegment("은/는", "은 는"))
        assertTrue(SearchTextMatcher.matchesExactNormalizedSegment("은 는", "은/는"))
        assertTrue(SearchTextMatcher.matchesWholeWordToken("learn Korean culture today", "culture", isEnglish = true))
        assertFalse(SearchTextMatcher.matchesWholeWordToken("agriculture", "culture", isEnglish = true))
        assertTrue(SearchTextMatcher.matchesExactNormalizedSegment("नेपाल।", "नेपाल", isNepali = true))
    }

    @Test
    fun sentenceSummaries_doNotLeakTopicIntoGrammarField() = runBlocking {
        assertTrue(SearchPreparationCoordinator.ensurePrepared(context))
        val summaries = PersistentSearchIndex.loadSentenceSummaries(context)
        assertTrue(!summaries.isNullOrEmpty())
        assertTrue(
            "Sentence grammar field must not contain trailing pipe separator",
            summaries!!.none { it.grammar.contains('|') }
        )
    }

    @Test
    fun cultureInfoListScreen_hasNoSortButton() {
        composeRule.setContent {
            KoreanGrammarTheme(darkTheme = true) {
                CultureInfoListScreen(
                    onBackClick = {},
                    onSelectChapter = {}
                )
            }
        }
        composeRule.onNodeWithTag("culture_info_list_back_btn").assertIsDisplayed()
        composeRule.onAllNodesWithTag("culture_sort_btn").assertCountEquals(0)
    }
}
