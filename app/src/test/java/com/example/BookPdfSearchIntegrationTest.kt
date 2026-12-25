package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.BookPdfPageMapper
import com.example.data.BookPdfTextIndexRepository
import com.example.data.DeepSearchEngine
import com.example.data.DeepSearchResults
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class BookPdfSearchIntegrationTest {

    private val context: Context by lazy { ApplicationProvider.getApplicationContext() }

    private fun runDeepSearch(query: String): DeepSearchResults = runBlocking {
        DeepSearchEngine.search(
            context = context,
            rawQuery = query,
            allVocabulary = emptyList(),
            allGrammar = emptyList(),
            everydayWordsInput = emptyList(),
            antonymsInput = emptyList(),
            synonymsInput = emptyList(),
            homonymsInput = emptyList(),
            multiMeaningsInput = emptyList(),
            extendedVerbsInput = emptyList()
        )
    }

    @Test
    fun printedBookPageMapperComputesExactRangesAcrossBook1AndBook2() {
        // Book 1: Chapter 1 (50..59), Chapter 2 (60..69), Chapter 3 (70..79), Chapter 30 (340..349)
        for (p in 1..10) {
            assertEquals(49 + p, BookPdfPageMapper.toPrintedPage(1, p))
            assertEquals(59 + p, BookPdfPageMapper.toPrintedPage(2, p))
            assertEquals(69 + p, BookPdfPageMapper.toPrintedPage(3, p))
            assertEquals(339 + p, BookPdfPageMapper.toPrintedPage(30, p))
            assertEquals(1, BookPdfPageMapper.bookNumberForChapter(1))
            assertEquals(1, BookPdfPageMapper.bookNumberForChapter(30))
        }

        // Book 2: Chapter 31 (16..25), Chapter 32 (26..35), Chapter 60 (306..315)
        for (p in 1..10) {
            assertEquals(15 + p, BookPdfPageMapper.toPrintedPage(31, p))
            assertEquals(25 + p, BookPdfPageMapper.toPrintedPage(32, p))
            assertEquals(305 + p, BookPdfPageMapper.toPrintedPage(60, p))
            assertEquals(2, BookPdfPageMapper.bookNumberForChapter(31))
            assertEquals(2, BookPdfPageMapper.bookNumberForChapter(60))
        }
    }

    @Test
    fun offlineJsonLoadsAll60ChaptersAnd600PagesAndUsesLazyCache() {
        val firstLoad = BookPdfTextIndexRepository.loadAllParagraphs(context)
        assertTrue("Expected offline textbook paragraphs", firstLoad.isNotEmpty())

        val chaptersCovered = firstLoad.map { it.chapterNumber }.toSet()
        assertEquals((1..60).toSet(), chaptersCovered)

        val uniqueChapterPages = firstLoad.map { it.chapterNumber to it.pdfPageNumber }.toSet()
        assertEquals("Expected all 60 chapters x 10 pages = 600 pages", 600, uniqueChapterPages.size)

        val ch1Pages = firstLoad.filter { it.chapterNumber == 1 }.map { it.printedPageNumber }.toSet()
        assertEquals((50..59).toSet(), ch1Pages)

        val ch31Pages = firstLoad.filter { it.chapterNumber == 31 }.map { it.printedPageNumber }.toSet()
        assertEquals((16..25).toSet(), ch31Pages)

        val ch60Pages = firstLoad.filter { it.chapterNumber == 60 }.map { it.printedPageNumber }.toSet()
        assertEquals((306..315).toSet(), ch60Pages)

        val secondLoad = BookPdfTextIndexRepository.loadAllParagraphs(context)
        assertEquals("Streaming loads must return consistent paragraph counts", firstLoad.size, secondLoad.size)
        assertEquals(firstLoad.first(), secondLoad.first())
    }

    @Test
    fun exactKoreanAndEnglishQueriesReturnPrintedPageAndHighlightedSnippet() = runBlocking {
        DeepSearchEngine.warmUp(
            context = context,
            allVocabulary = emptyList(),
            allGrammar = emptyList(),
            everydayWordsInput = emptyList(),
            antonymsInput = emptyList(),
            synonymsInput = emptyList(),
            homonymsInput = emptyList(),
            multiMeaningsInput = emptyList(),
            extendedVerbsInput = emptyList()
        )

        val agungHits = runDeepSearch("Hello, I am Agung").bookPdfs
        assertTrue("Expected textbook hit for Agung dialogue", agungHits.isNotEmpty())
        val ch1P4Hit = agungHits.firstOrNull { it.chapter.chapterNumber == 1 && it.printedPageNumber == 53 }
        assertTrue(
            "Expected Ch. 1 PDF p.4 to report printed page 53, got ${agungHits.take(5).map { it.chapter.chapterNumber to it.printedPageNumber }}",
            ch1P4Hit != null
        )
        assertEquals(1, ch1P4Hit!!.bookNumber)
        assertEquals(4, ch1P4Hit.pageNumber)
        assertFalse(ch1P4Hit.matchedInTitleOnly)
        assertTrue(ch1P4Hit.snippet.contains("Agung"))

        val book2Hits = runDeepSearch("항상 성실하게 일해서").bookPdfs
        val ch31Hit = book2Hits.firstOrNull { it.chapter.chapterNumber == 31 }
        assertTrue("Expected Ch. 31 hit in Book 2", ch31Hit != null)
        assertEquals(2, ch31Hit!!.bookNumber)
        val ch31PrintedPage = ch31Hit.printedPageNumber
        assertTrue(
            "Expected printed page in Book 2 Ch.31 range (16..25), got $ch31PrintedPage",
            ch31PrintedPage != null && ch31PrintedPage in 16..25
        )
        assertFalse(ch31Hit.matchedInTitleOnly)
    }

    @Test
    fun fuzzyTyposAndIncompleteJamoMatchBookPdfParagraphs() {
        val fuzzyEnglishHits = runDeepSearch("Attir Work Atitude").bookPdfs
        assertTrue(
            "Expected fuzzy typo query to match Chapter 31 textbook paragraph",
            fuzzyEnglishHits.any { it.chapter.chapterNumber == 31 && !it.matchedInTitleOnly }
        )

        val singleTypoHits = runDeepSearch("East Timro").bookPdfs
        assertTrue(
            "Expected single-word English typo to match Chapter 1 dialogue",
            singleTypoHits.any { it.chapter.chapterNumber == 1 && it.printedPageNumber == 53 }
        )

        val jamoHits = runDeepSearch("동티ㅁ").bookPdfs
        assertTrue(
            "Expected incomplete Hangul Jamo prefix query to match Chapter 1 dialogue",
            jamoHits.any { it.chapter.chapterNumber == 1 && it.printedPageNumber == 53 && !it.matchedInTitleOnly }
        )

        val jamoFourHits = runDeepSearch("동티모ㄹ").bookPdfs
        assertTrue(
            "Expected 4-syllable incomplete Hangul Jamo query to match Chapter 1 dialogue",
            jamoFourHits.any { it.chapter.chapterNumber == 1 && it.printedPageNumber == 53 && !it.matchedInTitleOnly }
        )

        val ch60Hits = runDeepSearch("칼로 씨가 했어요").bookPdfs
        val ch60P10 = ch60Hits.firstOrNull { it.chapter.chapterNumber == 60 && it.printedPageNumber == 315 }
        assertTrue("Expected Ch. 60 PDF p.10 to report Book 2 printed page 315", ch60P10 != null)
        assertEquals(2, ch60P10!!.bookNumber)
        assertFalse(ch60P10.matchedInTitleOnly)
    }

    @Test
    fun footerAndControlCharsAreStrippedAndResultsDeduplicatedPerPage() {
        val paragraphs = BookPdfTextIndexRepository.loadAllParagraphs(context)
        assertTrue(
            "Control char 0x1A should be stripped from indexed paragraphs",
            paragraphs.none { it.text.contains('\u001A') }
        )
        assertTrue(
            "Running footer '한국어 표준교재' should be stripped",
            paragraphs.none { it.text.contains("한국어 표준교재") }
        )
        assertTrue(
            "Spaced chapter footer 'C H A P T E R' should be stripped",
            paragraphs.none { it.text.contains("C H A P T E R") }
        )

        val hits = runDeepSearch("일하다").bookPdfs
        assertTrue("Expected textbook hits for common verb", hits.isNotEmpty())
        val uniquePageKeys = hits.map { it.chapter.chapterNumber to it.pageNumber }.toSet()
        assertEquals(
            "Each chapter/page should appear at most once in search results",
            uniquePageKeys.size,
            hits.size
        )
    }
}
