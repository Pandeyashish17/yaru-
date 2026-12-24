package com.example

import com.example.data.HomeWorkspaceStore
import com.example.data.PersonalNotesStore
import com.example.data.ReviewRating
import com.example.data.SentenceLibraryRepository
import com.example.data.SmartReviewStore
import com.example.ui.components.DictationWordResult
import com.example.ui.components.computeDictationDiff
import com.example.ui.components.isDictationExactMatch
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment

@RunWith(RobolectricTestRunner::class)
class LearningFeaturesTest {

    @Test
    fun sentenceLibrary_hasAllBatchesNoDuplicatesAndValidMarkdown() = runBlocking {
        val context = RuntimeEnvironment.getApplication()
        val batches = SentenceLibraryRepository.getBatches(context)
        assertTrue("Expected organized sentence batches", batches.size >= 6)

        val all = SentenceLibraryRepository.loadAll(context)
        assertTrue("Expected thousands of sentences, got ${all.size}", all.size >= 5000)

        val punct = Regex("[\\s.,!?;:\"'`()\\[\\]{}~…·—–\\-“”‘’]")
        val seen = HashSet<String>(all.size)
        for (item in all) {
            val key = punct.replace(item.korean, "")
            assertTrue("Duplicate sentence found: ${item.korean}", seen.add(key))
            assertTrue("Missing Nepali meaning for ${item.id}", item.nepali.isNotBlank())
            assertTrue("Missing meaning section in ${item.id}", item.markdown.contains("### अर्थ"))
            assertTrue("Missing grammar section in ${item.id}", item.markdown.contains("### व्याकरण र शैली"))
            assertTrue("Missing structure section in ${item.id}", item.markdown.contains("### वाक्य बनोट"))
        }

        val hits = SentenceLibraryRepository.searchInList(all, "공부해요")
        assertTrue("Expected search hits for 공부해요", hits.isNotEmpty())
    }

    @Test
    fun dictationDiff_detectsExactMissingWrongAndExtraWords() {
        assertTrue(isDictationExactMatch("저는 한국어를 공부해요.", "저는 한국어를 공부해요"))
        assertFalse(isDictationExactMatch("저는 한국어를 공부해요.", "저는 영어를 공부해요."))

        val diff = computeDictationDiff("저는 한국어를 공부해요", "저는 영어를 공부해요")
        assertTrue(diff.any { it.status == DictationWordResult.Status.CORRECT && it.word == "저는" })
        assertTrue(diff.any { it.status == DictationWordResult.Status.WRONG })

        val missing = computeDictationDiff("오늘 집에 가요", "오늘 가요")
        assertTrue(missing.any { it.status == DictationWordResult.Status.MISSING && it.word == "집에" })
    }

    @Test
    fun smartReview_prioritizesMissedItemsAndAdvancesIntervals() {
        val context = RuntimeEnvironment.getApplication()
        SmartReviewStore.recordResult(context, "t_good", "vocab", "사과", "स्याउ", ReviewRating.GOOD)
        SmartReviewStore.recordResult(context, "t_wrong", "vocab", "배", "नाशपाती", ReviewRating.AGAIN)
        SmartReviewStore.ensureQueued(context, "t_new", "sentence", "안녕하세요", "नमस्ते")

        val all = SmartReviewStore.items.value
        val wrongItem = all.first { it.id == "t_wrong" }
        val goodItem = all.first { it.id == "t_good" }
        assertEquals(1, wrongItem.wrongCount)
        assertTrue(goodItem.intervalDays >= 1)

        // With future clock, missed item ranks ahead of due new item
        val futureDue = SmartReviewStore.dueItems(all, now = System.currentTimeMillis() + 60L * 60L * 1000L)
        assertEquals("t_wrong", futureDue.first().id)

        SmartReviewStore.removeItem(context, "t_good")
        SmartReviewStore.removeItem(context, "t_wrong")
        SmartReviewStore.removeItem(context, "t_new")
    }

    @Test
    fun personalNotes_andHomeWorkspace_persistCleanly() {
        val context = RuntimeEnvironment.getApplication()
        PersonalNotesStore.saveNote(context, "grammar:test_note", "Remember polite ending")
        assertEquals("Remember polite ending", PersonalNotesStore.getNote(context, "grammar:test_note"))
        PersonalNotesStore.saveNote(context, "grammar:test_note", "")
        assertEquals("", PersonalNotesStore.getNote(context, "grammar:test_note"))

        HomeWorkspaceStore.togglePin(context, "home_card_smart_review")
        assertTrue("home_card_smart_review" in HomeWorkspaceStore.pinnedIds.value)
        HomeWorkspaceStore.togglePin(context, "home_card_smart_review")
        assertFalse("home_card_smart_review" in HomeWorkspaceStore.pinnedIds.value)

        HomeWorkspaceStore.recordActivity(context, "r1", "Lesson 1", "", "listening_conv:1:4")
        HomeWorkspaceStore.recordActivity(context, "r2", "Sentence Library", "", "sentence_library")
        assertEquals("r2", HomeWorkspaceStore.recentEntries.value.first().id)
    }
}
