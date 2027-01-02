package com.example

import android.app.Application
import android.content.Context
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.test.core.app.ApplicationProvider
import com.example.data.DeepSearchEngine
import com.example.data.GrammarAssetDataLoader
import com.example.data.PersistentSearchIndex
import com.example.data.SearchQueryPlan
import com.example.ui.GrammarViewModel
import com.example.ui.screens.SearchScreen
import com.example.ui.theme.KoreanGrammarTheme
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class SearchHangRegressionTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @After
    fun tearDown() {
        PersistentSearchIndex.forceRebuildingForTest = false
        DeepSearchEngine.testSourceHook = null
    }

    @Test
    fun persistentIndex_bypassesSqliteImmediatelyWhileRebuilding() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        PersistentSearchIndex.forceRebuildingForTest = true
        val plan = SearchQueryPlan("달력")

        assertTrue(PersistentSearchIndex.isRebuilding())
        assertFalse(PersistentSearchIndex.hasPersistedSource(context, PersistentSearchIndex.SRC_GRAMMAR))
        assertNull(PersistentSearchIndex.searchSourceCandidates(context, PersistentSearchIndex.SRC_GRAMMAR, plan))
        assertTrue(PersistentSearchIndex.searchSourceWithFallback(context, PersistentSearchIndex.SRC_BOOK_WORD, plan).isEmpty())
        assertTrue(PersistentSearchIndex.querySource(context, PersistentSearchIndex.SRC_CULTURE, "달력").isEmpty())
        assertNull(PersistentSearchIndex.loadSentenceSummaries(context))
    }

    @Test
    fun deepSearch_dalryeok_returnsResultsViaInMemoryFallbackWhileRebuilding() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val grammar = GrammarAssetDataLoader.loadAllGrammarData(context)
        PersistentSearchIndex.forceRebuildingForTest = true

        val results = DeepSearchEngine.search(
            context = context,
            rawQuery = "달력",
            allVocabulary = emptyList(),
            allGrammar = grammar,
            everydayWordsInput = emptyList(),
            antonymsInput = emptyList(),
            synonymsInput = emptyList(),
            homonymsInput = emptyList(),
            multiMeaningsInput = emptyList(),
            extendedVerbsInput = emptyList()
        )

        assertEquals("달력", results.query)
        assertTrue("Expected Deep Search fallback results for 달력 while rebuilding", results.totalCount > 0)
        assertTrue("Expected Grammar or BookWords matches for 달력", results.grammarItems.isNotEmpty() || results.bookWords.isNotEmpty())
    }

    @Test
    fun searchScreen_imeFlickerDuringInFlightSearch_doesNotOrphanGenerationOrHang() {
        val app = ApplicationProvider.getApplicationContext<Application>()
        val vm = GrammarViewModel(app)
        PersistentSearchIndex.forceRebuildingForTest = true

        val searchStarted = CompletableDeferred<Unit>()
        val releaseSearch = CompletableDeferred<Unit>()
        DeepSearchEngine.testSourceHook = { sourceName ->
            if (sourceName == "vocab") {
                searchStarted.complete(Unit)
                releaseSearch.await()
            }
        }

        vm.updateSearchQuery("달력")
        vm.commitSearchQuery("달력")

        composeTestRule.setContent {
            KoreanGrammarTheme {
                SearchScreen(
                    viewModel = vm,
                    onNavigateToGrammarDetail = {},
                    onBackClick = {}
                )
            }
        }

        composeTestRule.waitUntil(timeoutMillis = 5_000L) {
            searchStarted.isCompleted && vm.searchSession.value.isSearching
        }
        val genBeforeFlicker = vm.currentSearchGeneration()

        // Simulate Samsung Korean handwriting IME flicker: "달력" -> "달력ㅇ" -> "달력" within <1500ms
        composeTestRule.runOnUiThread { vm.updateSearchQuery("달력ㅇ") }
        composeTestRule.mainClock.advanceTimeBy(100L)
        composeTestRule.runOnUiThread { vm.updateSearchQuery("달력") }
        composeTestRule.mainClock.advanceTimeBy(50L)

        assertEquals(
            "Debounce flicker must not bump searchGeneration before committedQuery changes",
            genBeforeFlicker,
            vm.currentSearchGeneration()
        )

        releaseSearch.complete(Unit)

        composeTestRule.waitUntil(timeoutMillis = 10_000L) {
            !vm.searchSession.value.isSearching &&
                vm.searchSession.value.results.query == "달력" &&
                vm.searchSession.value.results.totalCount > 0
        }

        assertFalse(vm.searchSession.value.isSearching)
        assertFalse(vm.searchSession.value.isWaitingDebounce)
        assertTrue(vm.searchSession.value.results.totalCount > 0)
    }

    @Test
    fun searchScreen_typingWaits1500msDebounceBeforeSearching() {
        val app = ApplicationProvider.getApplicationContext<Application>()
        val vm = GrammarViewModel(app)
        PersistentSearchIndex.forceRebuildingForTest = true

        composeTestRule.setContent {
            KoreanGrammarTheme {
                SearchScreen(
                    viewModel = vm,
                    onNavigateToGrammarDetail = {},
                    onBackClick = {}
                )
            }
        }
        composeTestRule.waitForIdle()

        composeTestRule.runOnUiThread { vm.updateSearchQuery("달력") }
        composeTestRule.mainClock.advanceTimeBy(1000L)
        composeTestRule.waitForIdle()

        assertTrue("Expected search to still wait on 1.5s debounce at 1000ms", vm.searchSession.value.isWaitingDebounce)
        assertEquals("", vm.searchSession.value.committedQuery)

        composeTestRule.mainClock.advanceTimeBy(600L)
        composeTestRule.waitUntil(timeoutMillis = 10_000L) {
            vm.searchSession.value.committedQuery == "달력" &&
                !vm.searchSession.value.isWaitingDebounce &&
                !vm.searchSession.value.isSearching &&
                vm.searchSession.value.results.totalCount > 0
        }

        assertEquals("달력", vm.searchSession.value.committedQuery)
        assertTrue(vm.searchSession.value.results.totalCount > 0)
    }
}
