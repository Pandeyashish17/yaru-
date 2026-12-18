package com.example

import android.content.Context
import androidx.core.content.FileProvider
import androidx.test.core.app.ApplicationProvider
import com.example.data.LibraryBooksRepository
import com.example.data.OthersContentLoader
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.File

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class SentenceBuildingAndLibraryExpansionTest {

    @Test
    fun sentenceBuilding_loadsCuratedAndGrammarExamplesWithValidTokens() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val exercises = OthersContentLoader.loadSentenceBuilding(context)

        assertTrue("Expected > 5000 sentence building exercises, got ${exercises.size}", exercises.size > 5000)
        assertTrue(exercises.any { it.id.startsWith("sb_") && !it.id.startsWith("sb_gram_") })
        assertTrue(exercises.any { it.id.startsWith("sb_gram_") })

        val levels = exercises.groupBy { it.level }
        assertTrue((levels["Beginner"]?.size ?: 0) > 500)
        assertTrue((levels["Elementary"]?.size ?: 0) > 500)
        assertTrue((levels["Intermediate"]?.size ?: 0) > 500)

        val uniqueIds = exercises.map { it.id }.toSet()
        assertEquals(exercises.size, uniqueIds.size)

        exercises.forEach { ex ->
            assertTrue("Missing Nepali prompt for ${ex.id}", ex.nepaliPrompt.isNotBlank())
            assertTrue("Expected >= 2 tokens for ${ex.id}", ex.tokens.size >= 2)
            assertEquals(
                "Tokens mismatch for ${ex.id}",
                ex.answer.trimEnd('.', '?', '!', ' ').trim(),
                ex.tokens.joinToString(" ")
            )
            assertFalse("Unexpected slash in ${ex.id}", ex.answer.contains("/"))
        }
    }

    @Test
    fun libraryBooks_loadsAll103BooksInExpectedGroupsAndOrder() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val books = LibraryBooksRepository.loadBooks(context)

        assertEquals(103, books.size)
        assertEquals(books.size, books.map { it.id }.toSet().size)
        books.forEach { b ->
            assertTrue("Blank title for ${b.id}", b.title.isNotBlank())
            assertTrue("Invalid url for ${b.id}", b.url.startsWith("https://"))
            assertTrue("Blank category for ${b.id}", b.category.isNotBlank())
        }

        val ttmik1Idx = books.indexOfFirst { it.title == "Talk To Me In Korean Level 1" }
        assertTrue(ttmik1Idx >= 0)
        assertEquals("Talk To Me In Korean Level 2", books[ttmik1Idx + 1].title)
        assertEquals("Talk To Me In Korean Level 4", books[ttmik1Idx + 2].title)
        assertEquals("Talk To Me In Korean Level 5", books[ttmik1Idx + 3].title)
        assertEquals("Talk To Me In Korean Level 8", books[ttmik1Idx + 4].title)

        val group6Books = books.filter { it.category.startsWith("6.") }
        val realLifeCopies = group6Books.count { it.title == "Real Life Korean Conversations for Beginners" }
        assertEquals(2, realLifeCopies)

        val group7Last = books.last { it.category.startsWith("7.") }
        assertEquals("Learn with One Book Korean Dictionary", group7Last.title)

        val group8Last = books.last { it.category.startsWith("8.") }
        assertEquals("Learning Easy Korean by the Culture 2", group8Last.title)
    }

    @Test
    fun fileProvider_resolvesUriForOfflineLibraryBookPdfAndEpub() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val dir = LibraryBooksRepository.getBooksDir(context)

        val pdfFile = File(dir, "test_share_book.pdf").apply {
            writeBytes("%PDF-1.4\n1 0 obj\n<<>>\nendobj\n".padEnd(300, ' ').toByteArray(Charsets.US_ASCII))
        }
        val epubFile = File(dir, "test_share_book.epub").apply {
            writeBytes(("PK" + " ".repeat(300)).toByteArray(Charsets.US_ASCII))
        }

        try {
            val pdfUri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", pdfFile)
            val epubUri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", epubFile)
            assertNotNull(pdfUri)
            assertNotNull(epubUri)
            assertFalse(LibraryBooksRepository.isFileEpub(pdfFile))
            assertTrue(LibraryBooksRepository.isFileEpub(epubFile))
        } finally {
            pdfFile.delete()
            epubFile.delete()
        }
    }
}
