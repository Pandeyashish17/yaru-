package com.example

import android.content.Context
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.test.core.app.ApplicationProvider
import com.example.data.DeepSearchEngine
import com.example.data.PersistentSearchIndex
import com.example.data.SearchContentClass
import com.example.data.SearchSortMode
import com.example.data.SearchTextMatcher
import com.example.data.SearchUsageStore
import com.example.data.UnifiedSearchResult
import com.example.ui.screens.CultureInfoListScreen
import com.example.ui.theme.KoreanGrammarTheme
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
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
    fun coldAndWarmInit_singleFlightCoalescesAndMeasuresTimings() = runBlocking {
        // Delete existing DB file to measure a genuine cold build from scratch
        context.deleteDatabase("global_search_index.db")
        PersistentSearchIndex.resetMemoryStateKeepDisk()
        val rebuildsBefore = PersistentSearchIndex.rebuildExecutionCount.get()

        val coldStartNs = System.nanoTime()
        val results = (1..4).map {
            async { PersistentSearchIndex.ensureBuilt(context) }
        }.awaitAll()
        val coldMs = (System.nanoTime() - coldStartNs) / 1_000_000.0
        val coldRebuilds = PersistentSearchIndex.rebuildExecutionCount.get() - rebuildsBefore

        assertTrue(results.all { it })
        assertEquals("Concurrent cold callers must coalesce to 1 rebuild", 1, coldRebuilds)

        // Simulate process restart keeping SQLite DB on disk
        PersistentSearchIndex.resetMemoryStateKeepDisk()
        val warmRebuildsBefore = PersistentSearchIndex.rebuildExecutionCount.get()
        val warmStartNs = System.nanoTime()
        val warmReady = PersistentSearchIndex.isIndexBuilt(context)
        val warmMs = (System.nanoTime() - warmStartNs) / 1_000_000.0
        val warmRebuilds = PersistentSearchIndex.rebuildExecutionCount.get() - warmRebuildsBefore

        assertTrue("Warm restart must reuse existing SQLite index", warmReady)
        assertEquals("Warm restart must execute 0 rebuilds", 0, warmRebuilds)

        // Measure real query execution times after cold/warm setup
        val queries = listOf("yes", "culture", "물", "पानी", "ㄱㅅ")
        val timings = linkedMapOf<String, Double>()
        for (q in queries) {
            val qStart = System.nanoTime()
            val res = DeepSearchEngine.search(
                context = context,
                rawQuery = q,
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
            val qMs = (System.nanoTime() - qStart) / 1_000_000.0
            timings[q] = qMs
            println(
                "PERF_QUERY query='$q' timeMs=${"%.2f".format(qMs)} " +
                    "refCount=${res.allRankedResults.size} practiceCount=${res.practiceRankedResults.size} " +
                    "phrases=${res.phrases.size}"
            )
        }
        println(
            "PERF_INIT coldBuildMs=${"%.2f".format(coldMs)} coldRebuilds=$coldRebuilds " +
                "warmCheckMs=${"%.2f".format(warmMs)} warmRebuilds=$warmRebuilds"
        )
    }

    @Test
    fun searchYes_excludesCategoryOnlyReplyNoise() = runBlocking {
        assertTrue(PersistentSearchIndex.ensureBuilt(context))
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

        // Every returned phrase for "yes" must match in its own visible Korean/English text
        for (p in res.phrases) {
            val vis = "${p.phrase.korean} ${p.phrase.english}".lowercase()
            assertTrue(
                "Phrase '${p.phrase.korean}' / '${p.phrase.english}' does not contain 'yes' match",
                vis.contains("yes")
            )
        }
    }

    @Test
    fun searchSeparatesReferenceFromPracticeAndPreventsDuplicates() = runBlocking {
        assertTrue(PersistentSearchIndex.ensureBuilt(context))
        val res = DeepSearchEngine.search(
            context = context,
            rawQuery = "가다",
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

        // All tab must contain zero PRACTICE items
        assertTrue(
            "allRankedResults must exclude PRACTICE content",
            res.allRankedResults.none { it.contentClass == SearchContentClass.PRACTICE }
        )
        // Practice tab must contain only PRACTICE items
        assertTrue(
            "practiceRankedResults must contain only PRACTICE content",
            res.practiceRankedResults.all { it.contentClass == SearchContentClass.PRACTICE }
        )
        // No duplicate stable keys across reference and practice lists
        val refKeys = res.allRankedResults.map { it.stableKey }
        val practiceKeys = res.practiceRankedResults.map { it.stableKey }
        assertEquals(refKeys.size, refKeys.toSet().size)
        assertEquals(practiceKeys.size, practiceKeys.toSet().size)
        assertTrue(refKeys.intersect(practiceKeys.toSet()).isEmpty())

        // Ensure strict relevance tier ordering in both lists
        for (i in 0 until res.allRankedResults.lastIndex) {
            assertTrue(
                res.allRankedResults[i].matchTier.priority >= res.allRankedResults[i + 1].matchTier.priority
            )
        }
        for (i in 0 until res.practiceRankedResults.lastIndex) {
            assertTrue(
                res.practiceRankedResults[i].matchTier.priority >= res.practiceRankedResults[i + 1].matchTier.priority
            )
        }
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
        assertTrue(PersistentSearchIndex.ensureBuilt(context))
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
