package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.AppIndexManager
import com.example.data.DatasetIndexStatus
import com.example.data.DeepSearchEngine
import com.example.data.LiterateDictionaryRepository
import com.example.data.MultilingualTextNormalizer
import com.example.data.PersistentSearchIndex
import com.example.data.SearchQueryPlan
import com.example.data.SearchSortMode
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
import java.io.File

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class AppWideIndexingTest {

    private lateinit var context: Context

    @Before
    fun setUp() {
        context = ApplicationProvider.getApplicationContext()
        AppIndexManager.resetMemoryStateKeepDisk()
        PersistentSearchIndex.resetMemoryStateKeepDisk()
        LiterateDictionaryRepository.resetInMemoryForTest()
    }

    @Test
    fun registryCoversAllDatasetsAndCoordinatesFullPersistentBuildWithBenchmarks() = runBlocking {
        // Delete existing DB files to measure true cold initial indexing
        deleteDbFiles("global_search_index.db")
        deleteDbFiles(LiterateDictionaryRepository.DB_NAME)
        PersistentSearchIndex.datasetRebuildCounts.clear()
        PersistentSearchIndex.rebuildExecutionCount.set(0)

        assertEquals("Expected 20 registered datasets (1 dict + 19 Deep Search)", 20, AppIndexManager.allDescriptors.size)

        val heapBeforeMb = usedHeapMb()
        val t0 = System.nanoTime()
        val built = AppIndexManager.ensureAllIndexed(context)
        val totalIndexMs = (System.nanoTime() - t0) / 1_000_000L
        val heapAfterMb = usedHeapMb()
        assertTrue("Coordinated indexing must succeed", built)

        val deepDbBytes = PersistentSearchIndex.getDatabaseSizeBytes(context)
        val dictDbFile = context.getDatabasePath(LiterateDictionaryRepository.DB_NAME)
        val dictDbBytes = dictDbFile.length()

        // Verify every Deep Search dataset is recorded INDEXED in dataset_registry
        val records = PersistentSearchIndex.readAllDatasetRecords(context)
        assertEquals("dataset_registry must contain exactly 19 persisted Deep Search datasets", 19, records.size)
        for (removedId in listOf("pdf", "phrase", "sentence_lib", "conversation", "speech_level", "spacing", "noun_mod", "demonstrative", "dialogue", "listening", "survival", "sentence_build", "grammar_quiz", "ear_training", "book_audio_meta")) {
            assertFalse("Excluded dataset '$removedId' must NOT be in dataset_registry", records.containsKey(removedId))
        }
        for (desc in AppIndexManager.allDescriptors) {
            if (desc.id == AppIndexManager.DATASET_DICTIONARY) continue
            val rec = records[desc.id]
            assertNotNull("Missing dataset_registry entry for ${desc.id}", rec)
            assertEquals("Dataset ${desc.id} should be INDEXED", DatasetIndexStatus.INDEXED, rec!!.status)
            if (desc.requiredForDeepSearch) {
                assertTrue("Required dataset ${desc.id} must have docCount > 0 (was ${rec.docCount})", rec.docCount > 0)
            }
        }

        // Verify removed builtin catalog prefixes are absent and only basic + counter are present in search_docs
        val deepDb = android.database.sqlite.SQLiteDatabase.openDatabase(
            context.getDatabasePath("global_search_index.db").absolutePath,
            null,
            android.database.sqlite.SQLiteDatabase.OPEN_READONLY
        )
        try {
            fun countPrefix(prefix: String): Int {
                deepDb.rawQuery("SELECT COUNT(*) FROM search_docs WHERE source_key LIKE ?", arrayOf("$prefix%")).use { c ->
                    return if (c.moveToFirst()) c.getInt(0) else 0
                }
            }
            for (removedPrefix in listOf("cat:label:", "cat:help:", "cat:hangul_c:", "cat:hangul_v:", "cat:batchim:", "cat:shadow:", "cat:sign:", "cat:irreg:", "cat:pronoun:", "cat:vtrans:")) {
                assertEquals("Removed prefix '$removedPrefix' must have 0 indexed rows", 0, countPrefix(removedPrefix))
            }
            for (keptPrefix in listOf("cat:counter:", "cat:basic:")) {
                assertTrue("Kept prefix '$keptPrefix' must have indexed rows > 0", countPrefix(keptPrefix) > 0)
            }
            val unexpectedBuiltin = deepDb.rawQuery(
                "SELECT COUNT(*) FROM search_docs WHERE source = ? AND source_key NOT LIKE 'cat:counter:%' AND source_key NOT LIKE 'cat:basic:%'",
                arrayOf(PersistentSearchIndex.SRC_BUILTIN_CATALOGS)
            ).use { c -> if (c.moveToFirst()) c.getInt(0) else 0 }
            assertEquals("No unexpected rows should exist in builtin_catalogs", 0, unexpectedBuiltin)
        } finally {
            deepDb.close()
        }

        // Verify warm restart skips rebuilding completely
        val rebuildsBeforeRestart = PersistentSearchIndex.rebuildExecutionCount.get()
        AppIndexManager.resetMemoryStateKeepDisk()
        PersistentSearchIndex.resetMemoryStateKeepDisk()
        LiterateDictionaryRepository.resetInMemoryForTest()

        val warmStart = System.nanoTime()
        val warmOk = AppIndexManager.ensureAllIndexed(context)
        val warmCheckMs = (System.nanoTime() - warmStart) / 1_000_000L
        assertTrue("Warm restart check must succeed", warmOk)
        assertEquals(
            "Warm restart must NOT rebuild global_search_index.db",
            rebuildsBeforeRestart,
            PersistentSearchIndex.rebuildExecutionCount.get()
        )

        // Verify incremental single-dataset rebuild touches ONLY adverb
        val beforeGrammar = PersistentSearchIndex.datasetRebuildCounts[PersistentSearchIndex.SRC_GRAMMAR]?.get() ?: 0
        val beforeBook = PersistentSearchIndex.datasetRebuildCounts[PersistentSearchIndex.SRC_BOOK_WORD]?.get() ?: 0
        val beforeAdverb = PersistentSearchIndex.datasetRebuildCounts[PersistentSearchIndex.SRC_ADVERB]?.get() ?: 0

        val incOk = PersistentSearchIndex.rebuildSingleDataset(context, PersistentSearchIndex.SRC_ADVERB)
        assertTrue("Single dataset incremental rebuild must succeed", incOk)

        val afterGrammar = PersistentSearchIndex.datasetRebuildCounts[PersistentSearchIndex.SRC_GRAMMAR]?.get() ?: 0
        val afterBook = PersistentSearchIndex.datasetRebuildCounts[PersistentSearchIndex.SRC_BOOK_WORD]?.get() ?: 0
        val afterAdverb = PersistentSearchIndex.datasetRebuildCounts[PersistentSearchIndex.SRC_ADVERB]?.get() ?: 0

        assertEquals("Only adverb should increment", beforeAdverb + 1, afterAdverb)
        assertEquals("Grammar must NOT rebuild", beforeGrammar, afterGrammar)
        assertEquals("Book words must NOT rebuild", beforeBook, afterBook)

        // Verify Dictionary v2 Choseong B-tree search returns accurate Korean results
        val dictChoStart = System.nanoTime()
        val choResults = LiterateDictionaryRepository.search(context, "ㅎㄱ", limit = 20)
        val dictChoMs = (System.nanoTime() - dictChoStart) / 1_000_000L
        assertTrue("Dictionary Choseong search for ㅎㄱ should return results", choResults.isNotEmpty())
        assertTrue(
            "Choseong hits must match ㅎㄱ prefix",
            choResults.any { MultilingualTextNormalizer.extractChoseong(it.word).startsWith("ㅎㄱ") }
        )

        // Verify Deep Search candidate retrieval via persistent SQLite (FTS4 + Choseong + n-gram)
        val plan = SearchQueryPlan("공장")
        val candGrammar = PersistentSearchIndex.searchSourceCandidates(context, PersistentSearchIndex.SRC_GRAMMAR, plan)
        assertNotNull("Persisted grammar candidates should be non-null", candGrammar)

        val dsColdStart = System.nanoTime()
        val dsCold = DeepSearchEngine.search(
            context = context,
            rawQuery = "공장",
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
        val dsColdMs = (System.nanoTime() - dsColdStart) / 1_000_000L

        val dsWarmStart = System.nanoTime()
        val dsWarm = DeepSearchEngine.search(
            context = context,
            rawQuery = "공장",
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
        val dsWarmMs = (System.nanoTime() - dsWarmStart) / 1_000_000L
        assertTrue("Deep search for 공장 should return results", dsCold.totalCount > 0 && dsWarm.totalCount > 0)

        // Verify excluded sections are never emitted by Deep Search
        for (res in listOf(dsCold, dsWarm)) {
            assertTrue("voiceShadowing must be empty", res.voiceShadowing.isEmpty())
            assertTrue("sentenceBuilding must be empty", res.sentenceBuilding.isEmpty())
            assertTrue("grammarQuiz must be empty", res.grammarQuiz.isEmpty())
            assertTrue("earTraining must be empty", res.earTraining.isEmpty())
            assertTrue("realLifeLabels must be empty", res.realLifeLabels.isEmpty())
            assertTrue("helplines must be empty", res.helplines.isEmpty())
            assertTrue("batchim must be empty", res.batchim.isEmpty())
            assertTrue("hangul must be empty", res.hangul.isEmpty())
            assertTrue("bookPdfs must be empty", res.bookPdfs.isEmpty())
            assertTrue("phrases must be empty", res.phrases.isEmpty())
            assertTrue("sentenceLibrary must be empty", res.sentenceLibrary.isEmpty())
            assertTrue("conversations must be empty", res.conversations.isEmpty())
            assertTrue("irregularVerbs must be empty", res.irregularVerbs.isEmpty())
            assertTrue("speechLevels must be empty", res.speechLevels.isEmpty())
            assertTrue("safetySigns must be empty", res.safetySigns.isEmpty())
            assertTrue("verbTransformer must be empty", res.verbTransformer.isEmpty())
            assertTrue("verbCombinations must be empty", res.verbCombinations.isEmpty())
            assertTrue("listeningConversations must be empty", res.listeningConversations.isEmpty())
        }

        // Verify broad common query also emits zero hits from removed/excluded sections
        val broad = DeepSearchEngine.search(
            context = context,
            rawQuery = "가",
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
        assertTrue("voiceShadowing must be empty for '가'", broad.voiceShadowing.isEmpty())
        assertTrue("sentenceBuilding must be empty for '가'", broad.sentenceBuilding.isEmpty())
        assertTrue("grammarQuiz must be empty for '가'", broad.grammarQuiz.isEmpty())
        assertTrue("earTraining must be empty for '가'", broad.earTraining.isEmpty())
        assertTrue("realLifeLabels must be empty for '가'", broad.realLifeLabels.isEmpty())
        assertTrue("helplines must be empty for '가'", broad.helplines.isEmpty())
        assertTrue("batchim must be empty for '가'", broad.batchim.isEmpty())
        assertTrue("hangul must be empty for '가'", broad.hangul.isEmpty())
        assertTrue("bookPdfs must be empty for '가'", broad.bookPdfs.isEmpty())
        assertTrue("phrases must be empty for '가'", broad.phrases.isEmpty())
        assertTrue("sentenceLibrary must be empty for '가'", broad.sentenceLibrary.isEmpty())
        assertTrue("conversations must be empty for '가'", broad.conversations.isEmpty())
        assertTrue("irregularVerbs must be empty for '가'", broad.irregularVerbs.isEmpty())
        assertTrue("speechLevels must be empty for '가'", broad.speechLevels.isEmpty())
        assertTrue("safetySigns must be empty for '가'", broad.safetySigns.isEmpty())
        assertTrue("verbTransformer must be empty for '가'", broad.verbTransformer.isEmpty())
        assertTrue("verbCombinations must be empty for '가'", broad.verbCombinations.isEmpty())
        assertTrue("listeningConversations must be empty for '가'", broad.listeningConversations.isEmpty())

        println(
            """
            === YARU APP-WIDE INDEXING BENCHMARK ===
            Registered datasets: ${AppIndexManager.allDescriptors.size} (persisted in dataset_registry: ${records.size})
            Initial coordinated indexing (Deep Search + Dictionary): ${totalIndexMs}ms
            Warm restart check (zero rebuild): ${warmCheckMs}ms
            Deep Search DB size (global_search_index.db): ${"%.2f".format(deepDbBytes / (1024.0 * 1024.0))} MB
            Dictionary DB size (yaru_literate_dict_v1.db): ${"%.2f".format(dictDbBytes / (1024.0 * 1024.0))} MB
            Dictionary Choseong query ('ㅎㄱ'): ${dictChoMs}ms (${choResults.size} hits)
            Deep Search cold query ('공장'): ${dsColdMs}ms (${dsCold.totalCount} hits)
            Deep Search warm query ('공장'): ${dsWarmMs}ms (${dsWarm.totalCount} hits)
            Heap delta during indexing: ${"%.1f".format(heapAfterMb - heapBeforeMb)} MB
            ========================================
            """.trimIndent()
        )
    }

    @Test
    fun normalizerHandlesKoreanEnglishAndNepaliEquivalence() {
        assertEquals("ㄱㅅ", MultilingualTextNormalizer.extractChoseong("감사합니다").take(2))
        assertTrue(MultilingualTextNormalizer.isPureChoseong("ㄱㅅ"))
        assertFalse(MultilingualTextNormalizer.isPureChoseong("감사"))

        val n1 = MultilingualTextNormalizer.normalize("  Hello,   World! ")
        assertEquals("hello world", n1)

        val np1 = MultilingualTextNormalizer.normalize("स्कूल")
        val np2 = MultilingualTextNormalizer.normalize("स्कुल")
        assertEquals("Devanagari vowel folding should match", np1, np2)

        val grams = MultilingualTextNormalizer.extractQueryNgrams("공장")
        assertTrue("Korean bigram should be extracted", grams.contains("공장"))
    }

    @Test
    fun corruptDatabaseRecoversSafelyWithoutCrash() = runBlocking {
        val dbFile = context.getDatabasePath("global_search_index.db")
        dbFile.parentFile?.mkdirs()
        dbFile.writeBytes("corrupted-garbage-bytes".toByteArray())
        PersistentSearchIndex.resetMemoryStateKeepDisk()
        AppIndexManager.resetMemoryStateKeepDisk()

        // Should detect corruption gracefully and NOT crash
        assertFalse(PersistentSearchIndex.isIndexBuilt(context))
        val rebuilt = PersistentSearchIndex.ensureBuilt(context)
        assertTrue("Corrupt DB must recover and rebuild cleanly", rebuilt)
        assertTrue(PersistentSearchIndex.isIndexBuilt(context))
    }

    private fun deleteDbFiles(name: String) {
        val f = context.getDatabasePath(name)
        f.delete()
        File(f.absolutePath + "-wal").delete()
        File(f.absolutePath + "-shm").delete()
        File(f.absolutePath + "-journal").delete()
    }

    private fun usedHeapMb(): Double {
        val rt = Runtime.getRuntime()
        return (rt.totalMemory() - rt.freeMemory()) / (1024.0 * 1024.0)
    }
}
