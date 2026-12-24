package com.example

import com.example.data.BookPdfPageMapper
import com.example.data.CultureInfoRepository
import com.example.data.GrammarAssetDataLoader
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
    fun sentenceLibrary_hasAtLeast200UniqueCompleteLessonsWithSectionsAToI() = runBlocking {
        val context = RuntimeEnvironment.getApplication()
        val all = SentenceLibraryRepository.loadAll(context)
        assertTrue("Expected at least 200 sentences, got ${all.size}", all.size >= 200)

        val punct = Regex("[\\s.,!?;:\"'`()\\[\\]{}~…·—–\\-“”‘’]")
        val seen = HashSet<String>(all.size)
        val requiredSections = listOf(
            "### A.", "### B.", "### C.", "### D.",
            "### E.", "### F.", "### G.", "### H.", "### I."
        )
        for (item in all) {
            val key = punct.replace(item.korean, "")
            assertTrue("Duplicate sentence found: ${item.korean}", seen.add(key))
            val words = item.korean.trim().split(Regex("\\s+"))
            assertTrue("Sentence too short/fragment: ${item.korean}", words.size >= 4)
            assertTrue("Missing Nepali meaning for ${item.id}", item.nepali.isNotBlank())
            assertTrue("Missing English meaning for ${item.id}", item.english.isNotBlank())
            for (sec in requiredSections) {
                assertTrue("Missing $sec in ${item.id}", item.markdown.contains(sec))
            }
        }

        val hits = SentenceLibraryRepository.searchInList(all, "공부해요")
        assertTrue("Expected search hits for 공부해요", hits.isNotEmpty())
    }

    @Test
    fun bookPdfPageMapper_preservesPrintedBookPageNumbers() {
        assertEquals(50, BookPdfPageMapper.toPrintedPageOrNull(1, 1))
        assertEquals(59, BookPdfPageMapper.toPrintedPageOrNull(1, 10))
        assertEquals(60, BookPdfPageMapper.toPrintedPageOrNull(2, 1))
        assertEquals(69, BookPdfPageMapper.toPrintedPageOrNull(2, 10))
        assertEquals(70, BookPdfPageMapper.toPrintedPageOrNull(3, 1))
        assertEquals(79, BookPdfPageMapper.toPrintedPageOrNull(3, 10))
        assertEquals(16, BookPdfPageMapper.toPrintedPageOrNull(31, 1))
        assertEquals(25, BookPdfPageMapper.toPrintedPageOrNull(31, 10))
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

    @Test
    fun cultureInfo_all60ChaptersValidWithGrammarLinks() = runBlocking {
        val context = RuntimeEnvironment.getApplication()
        val chapters = CultureInfoRepository.loadAll(context)
        assertEquals(60, chapters.size)

        val allGrammarIds = GrammarAssetDataLoader.loadAllGrammarData(context).map { it.id }.toSet()
        assertTrue(allGrammarIds.isNotEmpty())

        var linkedParticles = 0
        var linkedGrammars = 0
        for ((index, ch) in chapters.withIndex()) {
            assertEquals(index + 1, ch.chapterNumber)
            assertTrue("Empty passage in Ch ${ch.chapterNumber}", ch.koreanPassage.length >= 200)
            assertFalse("Header leaked in Ch ${ch.chapterNumber}", ch.koreanPassage.contains("문화와 정보"))
            assertFalse("Footer leaked in Ch ${ch.chapterNumber}", ch.koreanPassage.contains("확인해요"))
            assertFalse("English footer leaked in Ch ${ch.chapterNumber}", ch.koreanPassage.contains("self assessment", ignoreCase = true))
            assertTrue("Empty translation in Ch ${ch.chapterNumber}", ch.nepaliTranslation.isNotBlank())
            assertTrue("Too few words in Ch ${ch.chapterNumber}", ch.words.size >= 30)

            for (w in ch.words) {
                assertTrue("Empty word token in Ch ${ch.chapterNumber}", w.word.isNotBlank())
                if (w.particleGrammarId.isNotBlank()) {
                    assertTrue(
                        "Invalid particleGrammarId ${w.particleGrammarId} in Ch ${ch.chapterNumber}",
                        w.particleGrammarId in allGrammarIds
                    )
                    linkedParticles++
                }
                if (w.grammarId.isNotBlank()) {
                    assertTrue(
                        "Invalid grammarId ${w.grammarId} in Ch ${ch.chapterNumber}",
                        w.grammarId in allGrammarIds
                    )
                    linkedGrammars++
                }
            }
        }
        assertTrue("Expected >1000 linked particles, got $linkedParticles", linkedParticles > 1000)
        assertTrue("Expected >1000 linked grammars, got $linkedGrammars", linkedGrammars > 1000)
    }
}
