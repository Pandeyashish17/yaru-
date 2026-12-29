package com.example

import android.app.Application
import android.app.NotificationManager
import android.content.Context
import android.os.Build
import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToIndex
import androidx.test.core.app.ApplicationProvider
import androidx.work.ListenableWorker
import androidx.work.testing.TestListenableWorkerBuilder
import com.example.data.DeepSearchEngine
import com.example.data.DeepSearchResults
import com.example.data.DictionaryIndexWorker
import com.example.data.LiterateDictionaryRepository
import com.example.data.SearchSortMode
import com.example.ui.GrammarViewModel
import com.example.ui.components.ThreeDotWaveLoader
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.delay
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
import java.io.File
import java.util.concurrent.CopyOnWriteArrayList

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class DictionaryWorkerAndProgressiveSearchTest {

    @get:Rule
    val composeRule = createComposeRule()

    private lateinit var app: Application
    private lateinit var context: Context

    @Before
    fun setUp() {
        app = ApplicationProvider.getApplicationContext()
        context = app
    }

    @Test
    fun dictionaryWorker_firstTimeBuildReportsProgressCreatesChannelAndReusesCache() = runBlocking {
        LiterateDictionaryRepository.resetInMemoryForTest()
        context.deleteDatabase(LiterateDictionaryRepository.DB_NAME)

        val dbFile = context.getDatabasePath(LiterateDictionaryRepository.DB_NAME)
        val tmpFile = File(dbFile.parentFile, "${LiterateDictionaryRepository.DB_NAME}.tmp")
        // Simulate stale temp file left behind after an interrupted previous run
        dbFile.parentFile?.mkdirs()
        tmpFile.writeBytes(ByteArray(2048) { 7 })
        assertTrue(tmpFile.exists())

        val progressEvents = mutableListOf<Triple<Int, Int, Int>>()
        val rebuildsBefore = LiterateDictionaryRepository.rebuildCount.get()

        val built = LiterateDictionaryRepository.ensureReady(context) { count, total, percent, _ ->
            progressEvents.add(Triple(count, total, percent))
        }
        assertTrue(built)
        assertEquals(1, LiterateDictionaryRepository.rebuildCount.get() - rebuildsBefore)
        assertFalse("Temp file must be cleaned up after atomic build", tmpFile.exists())
        assertTrue("Progress must include intermediate updates", progressEvents.size >= 5)
        assertTrue("Final progress must reach 100%", progressEvents.last().third == 100)
        assertTrue(
            "Percentages must be non-decreasing",
            progressEvents.zipWithNext().all { (a, b) -> b.third >= a.third }
        )

        // Simulate app restart with valid DB on disk: Worker must reuse cache with 0 rebuilds
        LiterateDictionaryRepository.resetInMemoryForTest()
        val warmBefore = LiterateDictionaryRepository.rebuildCount.get()
        val worker = TestListenableWorkerBuilder<DictionaryIndexWorker>(context).build()
        val result = worker.doWork()
        assertEquals(ListenableWorker.Result.success(), result)
        assertEquals(
            "Worker must skip rebuild when valid DB already exists",
            0,
            LiterateDictionaryRepository.rebuildCount.get() - warmBefore
        )

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            DictionaryIndexWorker.ensureNotificationChannel(context)
            val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            val ch = nm.getNotificationChannel(DictionaryIndexWorker.CHANNEL_ID)
            assertTrue("Dictionary indexing notification channel must exist", ch != null)
        }
    }

    @Test
    fun dictionary_corruptedDatabaseIsRejectedAndRebuiltSafely() = runBlocking {
        LiterateDictionaryRepository.resetInMemoryForTest()
        val dbFile = context.getDatabasePath(LiterateDictionaryRepository.DB_NAME)
        dbFile.parentFile?.mkdirs()
        // Write corrupt bytes larger than 100KB to verify integrity check catches it
        dbFile.writeBytes(ByteArray(150_000) { 0x5A })

        assertFalse(
            "Corrupted DB must not be treated as valid cache",
            LiterateDictionaryRepository.tryOpenCachedIfExists(context)
        )
        assertTrue(
            "searchIfCachedOrReady must return empty without crashing on corrupt DB",
            LiterateDictionaryRepository.searchIfCachedOrReady(context, "물").isEmpty()
        )

        // Cold rebuild must cleanly replace corrupted file
        assertTrue(LiterateDictionaryRepository.ensureReady(context))
        val hits = LiterateDictionaryRepository.searchIfCachedOrReady(context, "물", limit = 5)
        assertTrue("Rebuilt DB must return valid search hits", hits.isNotEmpty())
        assertEquals("물", hits.first().word)
    }

    @Test
    fun dictionary_cancellationDuringBuildCleansTmpAndAllowsCleanRetry() = runBlocking {
        LiterateDictionaryRepository.resetInMemoryForTest()
        context.deleteDatabase(LiterateDictionaryRepository.DB_NAME)

        val dbFile = context.getDatabasePath(LiterateDictionaryRepository.DB_NAME)
        val tmpFile = File(dbFile.parentFile, "${LiterateDictionaryRepository.DB_NAME}.tmp")

        val job = async(Dispatchers.IO) {
            LiterateDictionaryRepository.ensureReady(context)
        }
        delay(80L)
        job.cancel(CancellationException("Simulated interruption"))
        runCatching { job.await() }

        // Wait briefly for IO cleanup
        delay(120L)
        assertFalse("Interrupted build must never leave a .tmp file", tmpFile.exists())
        // Retry must succeed cleanly
        assertTrue(LiterateDictionaryRepository.ensureReady(context))
        assertTrue(LiterateDictionaryRepository.isReadyInMemory())
    }

    @Test
    fun deepSearch_progressivePartialsMatchFinalAndViewModelDropsStaleQuery() = runBlocking {
        // Ensure persistent search index is built before comparing baseline vs progressive equality
        com.example.data.SearchPreparationCoordinator.ensurePrepared(context)
        val partials = CopyOnWriteArrayList<DeepSearchResults>()
        val finalWithProgressive = DeepSearchEngine.search(
            context = context,
            rawQuery = "water",
            allVocabulary = emptyList(),
            allGrammar = emptyList(),
            everydayWordsInput = emptyList(),
            antonymsInput = emptyList(),
            synonymsInput = emptyList(),
            homonymsInput = emptyList(),
            multiMeaningsInput = emptyList(),
            extendedVerbsInput = emptyList(),
            sortMode = SearchSortMode.RELEVANCE,
            onPartialResult = { partial -> partials.add(partial) }
        )
        val finalBaseline = DeepSearchEngine.search(
            context = context,
            rawQuery = "water",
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

        assertTrue("Expected at least one progressive partial emission", partials.isNotEmpty())
        assertTrue("All partials must carry exact query", partials.all { it.query == "water" })
        assertEquals(
            "Progressive mode must preserve exact final ranked keys",
            finalBaseline.allRankedResults.map { it.stableKey },
            finalWithProgressive.allRankedResults.map { it.stableKey }
        )

        // Verify ViewModel rejects stale partial snapshots from an older query
        val vm = GrammarViewModel(app)
        vm.commitSearchQuery("water")
        vm.setSearchSearching(true)
        vm.updatePartialSearchResults(
            results = DeepSearchResults(query = "old_query"),
            sortMode = SearchSortMode.RELEVANCE,
            wordCount = 0,
            grammarCount = 0
        )
        assertTrue(
            "Stale query partial must be ignored",
            vm.searchSession.value.results.query != "old_query"
        )
        vm.updatePartialSearchResults(
            results = partials.first(),
            sortMode = SearchSortMode.RELEVANCE,
            wordCount = 0,
            grammarCount = 0
        )
        assertEquals("water", vm.searchSession.value.results.query)
        assertTrue("isSearching must remain true during partial updates", vm.searchSession.value.isSearching)
    }

    @Test
    fun threeDotWaveLoader_rendersThreeAnimatedDots() {
        composeRule.setContent {
            MaterialTheme {
                ThreeDotWaveLoader()
            }
        }
        composeRule.onNodeWithTag("deep_search_wave_loader").assertIsDisplayed()
        composeRule.onNodeWithTag("deep_search_wave_dot_0", useUnmergedTree = true).assertIsDisplayed()
        composeRule.onNodeWithTag("deep_search_wave_dot_1", useUnmergedTree = true).assertIsDisplayed()
        composeRule.onNodeWithTag("deep_search_wave_dot_2", useUnmergedTree = true).assertIsDisplayed()
    }

    @Test
    fun dictionaryScreen_showsRandomWordsListWithoutSearchTips(): Unit = runBlocking {
        val batch1 = LiterateDictionaryRepository.getRandomEntries(context, limit = 15)
        assertEquals(15, batch1.size)
        assertEquals(15, batch1.map { it.id }.distinct().size)

        val vm = GrammarViewModel(app)
        composeRule.setContent {
            MaterialTheme {
                com.example.ui.screens.DictionaryScreen(
                    viewModel = vm,
                    onBackClick = {}
                )
            }
        }

        composeRule.waitUntil(timeoutMillis = 8000L) {
            composeRule.onAllNodes(hasText("Random Words")).fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("dictionary_home_list").assertIsDisplayed()
        composeRule.onNodeWithTag("dictionary_random_btn").assertIsDisplayed()

        // Search Tips must be completely removed
        assertTrue(
            "Search Tips must not appear on DictionaryScreen",
            composeRule.onAllNodes(hasText("Search Tips")).fetchSemanticsNodes().isEmpty()
        )

        // Multiple random word rows must render initially and scroll across the full list of random words
        val dictCardMatcher = androidx.compose.ui.test.SemanticsMatcher("dict_result_tag") { node ->
            val tag = node.config.getOrElseNullable(androidx.compose.ui.semantics.SemanticsProperties.TestTag) { null }
            tag != null && tag.startsWith("dictionary_result_")
        }
        val visibleWordCards = composeRule.onAllNodes(dictCardMatcher).fetchSemanticsNodes()
        assertTrue("Expected multiple random word cards visible, got ${visibleWordCards.size}", visibleWordCards.size >= 3)

        // Scroll to the end of the 15-item random list (header = 0, items = 1..15)
        composeRule.onNodeWithTag("dictionary_home_list").performScrollToIndex(15)
        composeRule.waitForIdle()
        val endWordCards = composeRule.onAllNodes(dictCardMatcher).fetchSemanticsNodes()
        assertTrue("Expected random word cards at bottom of list", endWordCards.isNotEmpty())

        // Scroll back to header and tap shuffle to refresh the list cleanly
        composeRule.onNodeWithTag("dictionary_home_list").performScrollToIndex(0)
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("dictionary_random_btn").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("dictionary_home_list").assertIsDisplayed()
    }
}
