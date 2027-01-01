package com.example

import android.app.Application
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import androidx.test.core.app.ApplicationProvider
import com.example.data.AppIndexManager
import com.example.data.DatasetIndexStatus
import com.example.data.DeepSearchEngine
import com.example.data.DeepSearchResults
import com.example.data.IrregularVerbsData
import com.example.data.LiterateDictionaryRepository
import com.example.data.PersistentSearchIndex
import com.example.data.PronounUsageRepository
import com.example.data.SearchSortMode
import com.example.data.VerbEndingType
import com.example.data.VerbTransformerRepository
import com.example.ui.GrammarViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.File
import java.util.concurrent.CopyOnWriteArrayList

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class DeepSearchReliabilityAndIndexingTest {

    private lateinit var app: Application
    private lateinit var context: Context

    @Before
    fun setUp() {
        app = ApplicationProvider.getApplicationContext()
        context = app
        DeepSearchEngine.testSourceHook = null
        DeepSearchEngine.perSourceTimeoutMs = 12_000L
        AppIndexManager.resetMemoryStateKeepDisk()
        PersistentSearchIndex.resetMemoryStateKeepDisk()
        LiterateDictionaryRepository.resetInMemoryForTest()
    }

    @After
    fun tearDown() {
        DeepSearchEngine.testSourceHook = null
        DeepSearchEngine.perSourceTimeoutMs = 12_000L
    }

    @Test
    fun truthfulFailureStatusAndSelectiveRetryRecoverWithoutRebuildingHealthyDatasets() = runBlocking {
        assertTrue("Initial index build must succeed", AppIndexManager.ensureAllIndexed(context))
        val healthyRecords = PersistentSearchIndex.readAllDatasetRecords(context)
        assertEquals(30, healthyRecords.size)
        assertEquals(0, AppIndexManager.state.value.failedDatasetsCount)

        // Simulate a single FAILED dataset row with doc_count = 0 in dataset_registry
        val dbFile = context.getDatabasePath("global_search_index.db")
        val db = SQLiteDatabase.openDatabase(dbFile.absolutePath, null, SQLiteDatabase.OPEN_READWRITE)
        try {
            db.execSQL(
                "UPDATE dataset_registry SET status = ?, doc_count = 0, last_error = ? WHERE dataset_id = ?",
                arrayOf(DatasetIndexStatus.FAILED.name, "Simulated dataset failure", PersistentSearchIndex.SRC_SPEECH_LEVEL)
            )
        } finally {
            db.close()
        }

        AppIndexManager.resetMemoryStateKeepDisk()
        PersistentSearchIndex.resetMemoryStateKeepDisk()
        AppIndexManager.refreshSnapshotFromDisk(context)
        val refreshed = AppIndexManager.state.value
        assertEquals("Failed dataset must be counted truthfully", 1, refreshed.failedDatasetsCount)
        assertFalse("Overall index must NOT report isAllReady when a dataset failed", refreshed.isAllReady)
        assertEquals("Speech Levels: Simulated dataset failure", refreshed.lastError)

        val beforeSpeech = PersistentSearchIndex.datasetRebuildCounts[PersistentSearchIndex.SRC_SPEECH_LEVEL]?.get() ?: 0
        val beforeGrammar = PersistentSearchIndex.datasetRebuildCounts[PersistentSearchIndex.SRC_GRAMMAR]?.get() ?: 0
        val beforeSentence = PersistentSearchIndex.datasetRebuildCounts[PersistentSearchIndex.SRC_SENTENCE]?.get() ?: 0

        val recovered = AppIndexManager.retryFailedDatasets(context)
        assertTrue("retryFailedDatasets must recover the failed dataset", recovered)

        val afterSpeech = PersistentSearchIndex.datasetRebuildCounts[PersistentSearchIndex.SRC_SPEECH_LEVEL]?.get() ?: 0
        val afterGrammar = PersistentSearchIndex.datasetRebuildCounts[PersistentSearchIndex.SRC_GRAMMAR]?.get() ?: 0
        val afterSentence = PersistentSearchIndex.datasetRebuildCounts[PersistentSearchIndex.SRC_SENTENCE]?.get() ?: 0

        assertEquals("Failed dataset should rebuild exactly once", beforeSpeech + 1, afterSpeech)
        assertEquals("Healthy grammar dataset must NOT rebuild", beforeGrammar, afterGrammar)
        assertEquals("Healthy sentence_lib dataset must NOT rebuild", beforeSentence, afterSentence)
        assertEquals(0, AppIndexManager.state.value.failedDatasetsCount)
        val afterRecord = PersistentSearchIndex.readAllDatasetRecords(context)[PersistentSearchIndex.SRC_SPEECH_LEVEL]
        assertEquals(DatasetIndexStatus.INDEXED, afterRecord?.status)
        assertTrue("Recovered dataset must have docCount > 0", (afterRecord?.docCount ?: 0) > 0)
    }

    @Test
    fun richEducationalContentIsIndexedInBuiltinCatalogs() = runBlocking {
        assertTrue(AppIndexManager.ensureAllIndexed(context))
        val db = SQLiteDatabase.openDatabase(
            context.getDatabasePath("global_search_index.db").absolutePath,
            null,
            SQLiteDatabase.OPEN_READONLY
        )
        try {
            // Irregular verb exception & rule text must be present in cat:irreg: body
            val sampleException = IrregularVerbsData.CATEGORIES.firstOrNull { it.exceptions.isNotEmpty() }?.exceptions?.first()
            if (sampleException != null) {
                val foundException = db.rawQuery(
                    "SELECT COUNT(*) FROM search_docs WHERE source_key LIKE 'cat:irreg:%' AND body LIKE ?",
                    arrayOf("%${sampleException.base}%")
                ).use { c -> if (c.moveToFirst()) c.getInt(0) else 0 }
                assertTrue("Irregular verb exception '${sampleException.base}' must be indexed", foundException > 0)
            }

            // Pronoun chapters must have non-empty body extracted from PronounContentBlocks
            val nonEmptyPronouns = db.rawQuery(
                "SELECT COUNT(*) FROM search_docs WHERE source_key LIKE 'cat:pronoun:%' AND length(trim(body)) > 20",
                null
            ).use { c -> if (c.moveToFirst()) c.getInt(0) else 0 }
            assertEquals(
                "Every PronounUsageRepository chapter must have rich indexed body text",
                PronounUsageRepository.chapters.size,
                nonEmptyPronouns
            )

            // Verb transformer must index conjugated forms from VerbEndingType
            val sampleVerb = VerbTransformerRepository.verbs.first()
            val pastForm = sampleVerb.formFor(VerbEndingType.PAST).fullForm
            if (pastForm.isNotBlank()) {
                val foundPast = db.rawQuery(
                    "SELECT COUNT(*) FROM search_docs WHERE source_key LIKE 'cat:vtrans:%' AND body LIKE ?",
                    arrayOf("%$pastForm%")
                ).use { c -> if (c.moveToFirst()) c.getInt(0) else 0 }
                assertTrue("Verb transformer past form '$pastForm' must be indexed", foundPast > 0)
            }

            // Culture chapters must have substantial indexed bodies including sentences/morphemes
            val richCulture = db.rawQuery(
                "SELECT COUNT(*) FROM search_docs WHERE source = ? AND length(trim(body)) > 40",
                arrayOf(PersistentSearchIndex.SRC_CULTURE)
            ).use { c -> if (c.moveToFirst()) c.getInt(0) else 0 }
            assertTrue("Culture chapters must index detailed content", richCulture > 0)
        } finally {
            db.close()
        }
    }

    @Test
    fun searchWorksImmediatelyWithoutBlockingWhenDeepSearchIndexIsMissing() = runBlocking {
        deleteDbFiles("global_search_index.db")
        AppIndexManager.resetMemoryStateKeepDisk()
        PersistentSearchIndex.resetMemoryStateKeepDisk()

        assertFalse("Index should not exist before search", PersistentSearchIndex.isIndexBuilt(context))
        val results = DeepSearchEngine.search(
            context = context,
            rawQuery = "물",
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
        assertEquals("물", results.query)
        assertTrue("Search must return results from in-memory/fallback sources even without SQLite index", results.totalCount > 0)
    }

    @Test
    fun failingSourceDoesNotCancelHealthySiblingSources() = runBlocking {
        DeepSearchEngine.testSourceHook = { sourceName ->
            if (sourceName == "culture" || sourceName == "sentence_lib" || sourceName == "pdf") {
                throw IllegalStateException("Simulated failure in $sourceName")
            }
        }
        val partials = CopyOnWriteArrayList<DeepSearchResults>()
        val results = DeepSearchEngine.search(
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
            onPartialResult = { partials.add(it) }
        )
        assertEquals("water", results.query)
        assertTrue("Healthy sources must still return results despite sibling failures", results.totalCount > 0)
        assertTrue("Failing culture source should yield empty list safely", results.cultureInfo.isEmpty())
        assertTrue("Failing pdf source should yield empty list safely", results.bookPdfs.isEmpty())
        assertTrue("Progressive accumulator must flush final results", partials.isNotEmpty())
        assertEquals(
            "Final flushed progressive snapshot must match final totalCount",
            results.totalCount,
            partials.last().totalCount
        )
    }

    @Test
    fun hangingSourceTimesOutCleanlyAndSearchReachesTerminalState() = runBlocking {
        DeepSearchEngine.perSourceTimeoutMs = 150L
        DeepSearchEngine.testSourceHook = { sourceName ->
            if (sourceName == "pdf") {
                delay(5_000L)
            }
        }
        val t0 = System.nanoTime()
        val results = DeepSearchEngine.search(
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
        val elapsedMs = (System.nanoTime() - t0) / 1_000_000L
        assertTrue("Search must not hang for the full 5s delay (took ${elapsedMs}ms)", elapsedMs < 4_000L)
        assertEquals("water", results.query)
        assertTrue("Healthy sibling sources must still return results after timeout", results.totalCount > 0)
    }

    @Test
    fun viewModelGenerationIdBlocksStaleCallbacksAndPreservesNonEmptyPartial() {
        val vm = GrammarViewModel(app)
        val gen1 = vm.nextSearchGeneration()
        vm.commitSearchQuery("first")
        vm.setSearchSearching(true, generation = gen1)

        // Move to a newer search generation
        val gen2 = vm.nextSearchGeneration()
        vm.commitSearchQuery("second")
        vm.setSearchSearching(true, generation = gen2)

        // Stale partial, final, and loading callbacks from gen1 must all be discarded
        vm.updatePartialSearchResults(DeepSearchResults(query = "second"), SearchSortMode.RELEVANCE, 0, 0, generation = gen1)
        vm.updateSearchResults(DeepSearchResults(query = "first"), SearchSortMode.RELEVANCE, 0, 0, generation = gen1)
        vm.setSearchSearching(false, generation = gen1)

        assertTrue("Stale setSearchSearching(false) must not stop active gen2 search", vm.searchSession.value.isSearching)
        assertNotEquals("Stale final result must not overwrite gen2", "first", vm.searchSession.value.results.query)

        // Accepting valid gen2 final result clears isSearching
        vm.updateSearchResults(DeepSearchResults(query = "second"), SearchSortMode.RELEVANCE, 0, 0, generation = gen2)
        assertEquals("second", vm.searchSession.value.results.query)
        assertFalse("Accepted final result must clear isSearching", vm.searchSession.value.isSearching)

        // Clearing search session bumps generation so in-flight gen2 callback is rejected
        vm.clearSearchSession()
        vm.updateSearchResults(DeepSearchResults(query = "second"), SearchSortMode.RELEVANCE, 0, 0, generation = gen2)
        assertEquals("", vm.searchSession.value.results.query)
    }

    @Test
    fun dictionarySearchRemainsIndependentOfDeepSearchIndex() = runBlocking {
        deleteDbFiles("global_search_index.db")
        AppIndexManager.resetMemoryStateKeepDisk()
        PersistentSearchIndex.resetMemoryStateKeepDisk()

        assertTrue(LiterateDictionaryRepository.ensureReady(context))
        val hits = LiterateDictionaryRepository.searchIfCachedOrReady(context, "물", limit = 5)
        assertFalse("Deep search DB is still absent", PersistentSearchIndex.isIndexBuilt(context))
        assertTrue("Dictionary search must still work independently", hits.isNotEmpty())
        assertEquals("물", hits.first().word)
    }

    private fun deleteDbFiles(name: String) {
        val f = context.getDatabasePath(name)
        if (f.exists()) f.delete()
        File(f.parentFile, "$name-wal").delete()
        File(f.parentFile, "$name-shm").delete()
        File(f.parentFile, "$name-journal").delete()
        File(f.parentFile, "$name.tmp").delete()
    }
}
