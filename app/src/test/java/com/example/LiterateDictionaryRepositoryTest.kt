package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.LiterateDictionaryRepository
import com.example.data.StudyProgressStore
import com.example.data.UniversalSavedItem
import com.example.data.UniversalSavedStore
import com.example.ui.navigation.SavedItemNavigator
import com.example.ui.navigation.Screen
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class LiterateDictionaryRepositoryTest {

    private lateinit var context: Context

    @Before
    fun setUp() {
        context = ApplicationProvider.getApplicationContext()
    }

    @Test
    fun buildCacheReuseSearchRandomAndPreservesUserData() = runBlocking {
        // Seed existing user data to verify dictionary setup never deletes/overwrites it
        val sentinelKey = "user_sentinel_keep_me"
        StudyProgressStore.putString(context, sentinelKey, "preserved_value")
        val sentinelItem = UniversalSavedItem(
            id = "custom:sentinel",
            sourceLabel = "Custom",
            primaryKo = "안녕하세요",
            meaningEn = "Hello"
        )
        UniversalSavedStore.save(context, sentinelItem)

        // Fresh cold build
        LiterateDictionaryRepository.resetInMemoryForTest()
        context.deleteDatabase(LiterateDictionaryRepository.DB_NAME)
        val rebuildsBefore = LiterateDictionaryRepository.rebuildCount.get()

        val coldStartNs = System.nanoTime()
        val ready = LiterateDictionaryRepository.ensureReady(context)
        val coldMs = (System.nanoTime() - coldStartNs) / 1_000_000.0
        assertTrue("Dictionary index must build cleanly, got: ${LiterateDictionaryRepository.indexState.value}", ready)
        assertEquals(1, LiterateDictionaryRepository.rebuildCount.get() - rebuildsBefore)

        val state = LiterateDictionaryRepository.indexState.value
        assertTrue(state is LiterateDictionaryRepository.IndexState.Ready)
        val entryCount = (state as LiterateDictionaryRepository.IndexState.Ready).entryCount
        assertEquals("Bundled dictionary must contain all 49,849 entries", 49849, entryCount)

        // Simulate restart keeping SQLite DB on disk -> must reuse cache with 0 rebuilds
        LiterateDictionaryRepository.resetInMemoryForTest()
        val warmRebuildsBefore = LiterateDictionaryRepository.rebuildCount.get()
        val warmStartNs = System.nanoTime()
        assertTrue(LiterateDictionaryRepository.ensureReady(context))
        val warmMs = (System.nanoTime() - warmStartNs) / 1_000_000.0
        assertEquals(
            "Warm restart must not rebuild cached dictionary index",
            0,
            LiterateDictionaryRepository.rebuildCount.get() - warmRebuildsBefore
        )

        // Verify random word & exclusion
        val r1 = LiterateDictionaryRepository.getRandomEntry(context)
        assertNotNull(r1)
        assertTrue(r1!!.word.isNotBlank() && r1.shortDefinition.isNotBlank())
        val r2 = LiterateDictionaryRepository.getRandomEntry(context, excludeId = r1.id)
        assertNotNull(r2)
        assertNotEquals(r1.id, r2!!.id)

        // Verify detail lookup by id
        val byId = LiterateDictionaryRepository.getEntryById(context, r1.id)
        assertNotNull(byId)
        assertEquals(r1.word, byId!!.word)

        // Verify Korean & English searches + measure warm timings
        val queries = listOf("학교", "먹다", "물", "사랑", "school", "water", "eat")
        for (q in queries) {
            val t0 = System.nanoTime()
            val hits = LiterateDictionaryRepository.search(context, q, limit = 25)
            val ms = (System.nanoTime() - t0) / 1_000_000.0
            println("DICT_PERF query='$q' timeMs=${"%.2f".format(ms)} hits=${hits.size} top='${hits.firstOrNull()?.word}'")
            assertTrue("Expected dictionary hits for '$q'", hits.isNotEmpty())
        }

        // Exact Korean match must rank first
        assertEquals("학교", LiterateDictionaryRepository.search(context, "학교", 10).first().word)
        assertEquals("물", LiterateDictionaryRepository.search(context, "물", 10).first().word)

        // Saved item route resolves back to dictionary detail
        val dictSaved = UniversalSavedItem(
            id = "dict:${r1.id}",
            sourceLabel = "Dictionary",
            primaryKo = r1.word,
            meaningEn = r1.shortDefinition
        )
        assertEquals(Screen.Dictionary.createRoute(r1.id), SavedItemNavigator.resolveRouteForItem(dictSaved))

        // Confirm existing user data was untouched
        assertEquals("preserved_value", StudyProgressStore.getStringOrNull(context, sentinelKey))
        assertTrue(UniversalSavedStore.isSaved(context, sentinelItem.id))

        println("DICT_PERF_INIT coldBuildMs=${"%.2f".format(coldMs)} warmReopenMs=${"%.2f".format(warmMs)} entries=$entryCount")
    }
}
