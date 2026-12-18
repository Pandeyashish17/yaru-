package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.ConfusingGrammarLoader
import com.example.data.DeepSearchEngine
import com.example.data.DeepSearchResults
import com.example.data.GrammarQuizRepository
import com.example.data.LibraryBooksRepository
import com.example.data.OthersContentLoader
import com.example.data.QuestionsGuideLoader
import com.example.data.TenseDataLoader
import com.example.data.WordStudyLoader
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class DeepSearchAllModulesTest {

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
    fun libraryBooksAreStrictlyExcludedFromDeepSearch() {
        val books = LibraryBooksRepository.loadBooks(context)
        assertTrue("Library books asset should load", books.isNotEmpty())

        val uniqueTitle = "Learn to Read Korean in 60 Minutes"
        assertTrue(books.any { it.title == uniqueTitle })

        val results = runDeepSearch(uniqueTitle)
        assertEquals(0, results.totalCount)
    }

    @Test
    fun hangulChoseongQueryMatchesKoreanAcrossStudyModules() {
        val results = runDeepSearch("ㅅㄱ")
        assertTrue("Expected bookWords hits for choseong ㅅㄱ", results.bookWords.isNotEmpty())
        assertTrue(
            "Expected Choseong match to include 사과",
            results.bookWords.any { it.word.korean == "사과" }
        )
    }

    @Test
    fun deepSearchFindsHitsAcrossAllStudyModules() {
        val confusingQuery = ConfusingGrammarLoader.loadComparisons(context).first().title
        assertTrue(
            "Confusing grammar hit expected",
            runDeepSearch(confusingQuery).confusingGrammar.isNotEmpty()
        )

        val tenseQuery = TenseDataLoader.loadGuide(context).chapters.first().title
        assertTrue(
            "Tense chapter hit expected",
            runDeepSearch(tenseQuery).tenseChapters.isNotEmpty()
        )

        val questionsQuery = QuestionsGuideLoader.loadGuide(context).chapters[1].title
        assertTrue(
            "Questions guide chapter hit expected",
            runDeepSearch(questionsQuery).questionChapters.isNotEmpty()
        )

        val adverbQuery = WordStudyLoader.loadAdverbs(context).first().korean
        assertTrue(
            "Adverb hit expected",
            runDeepSearch(adverbQuery).adverbs.isNotEmpty()
        )

        val connectorQuery = WordStudyLoader.loadConnectors(context).first().korean
        assertTrue(
            "Connector hit expected",
            runDeepSearch(connectorQuery).connectors.isNotEmpty()
        )

        val speechQuery = OthersContentLoader.loadSpeechLevels(context).first().items.first().form
        assertTrue(
            "Speech level hit expected",
            runDeepSearch(speechQuery).speechLevels.isNotEmpty()
        )

        val shortenedQuery = OthersContentLoader.loadShortenedWords(context).first().items.first().shortForm
        assertTrue(
            "Shortened word hit expected",
            runDeepSearch(shortenedQuery).shortenedWords.isNotEmpty()
        )

        val hanjaQuery = OthersContentLoader.loadHanjaRoots(context).first().hanja
        assertTrue(
            "Hanja root hit expected",
            runDeepSearch(hanjaQuery).hanjaRoots.isNotEmpty()
        )

        val collocationQuery = OthersContentLoader.loadCollocations(context).first().items.first().phrase
        assertTrue(
            "Collocation hit expected",
            runDeepSearch(collocationQuery).collocations.isNotEmpty()
        )

        val spacingQuery = OthersContentLoader.loadSpacingRules(context).first().title
        assertTrue(
            "Spacing rule hit expected",
            runDeepSearch(spacingQuery).spacingRules.isNotEmpty()
        )

        val nounModQuery = OthersContentLoader.loadNounModifying(context).first().title
        assertTrue(
            "Noun modifying hit expected",
            runDeepSearch(nounModQuery).nounModifying.isNotEmpty()
        )

        val demonstrativeQuery = OthersContentLoader.loadDemonstrativesQuestions(context).first().items.first().korean
        assertTrue(
            "Demonstrative hit expected",
            runDeepSearch(demonstrativeQuery).demonstratives.isNotEmpty()
        )

        val loanwordQuery = OthersContentLoader.loadLoanwords(context).first().items.first().korean
        assertTrue(
            "Loanword hit expected",
            runDeepSearch(loanwordQuery).loanwords.isNotEmpty()
        )

        val sentenceQuery = OthersContentLoader.loadSentenceBuilding(context).first().answer
        assertTrue(
            "Sentence building hit expected",
            runDeepSearch(sentenceQuery).sentenceBuilding.isNotEmpty()
        )

        val dialogueQuery = OthersContentLoader.loadDialoguesPassages(context).first().title
        assertTrue(
            "Dialogue/passage hit expected",
            runDeepSearch(dialogueQuery).dialoguesPassages.isNotEmpty()
        )

        val quizQuery = GrammarQuizRepository.loadQuestions(context).first().questionKorean
        assertTrue(
            "Grammar quiz hit expected",
            runDeepSearch(quizQuery).grammarQuiz.isNotEmpty()
        )
    }
}
