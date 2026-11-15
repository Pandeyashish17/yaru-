package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.DeepSearchEngine
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class DeepSearchBookGroupingTest {

    @Test
    fun bookMeaningsSearchGroupsDuplicatesAndListsAllChapters() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val results = DeepSearchEngine.search(
            context = context,
            rawQuery = "사과",
            allVocabulary = emptyList(),
            allGrammar = emptyList(),
            everydayWordsInput = emptyList(),
            antonymsInput = emptyList(),
            synonymsInput = emptyList(),
            homonymsInput = emptyList(),
            multiMeaningsInput = emptyList(),
            extendedVerbsInput = emptyList()
        )

        val appleHits = results.bookWords.filter { it.word.korean == "사과" }
        assertEquals(1, appleHits.size)

        val hit = appleHits.firstOrNull()
        assertNotNull(hit)
        assertEquals(4, hit!!.chapterNumber)
        assertEquals("apple", hit.word.english)
        assertEquals(listOf(4, 8, 9, 10, 15, 31, 34, 45), hit.foundInChapters.mapNotNull { it.chapterNumber })
    }
}
