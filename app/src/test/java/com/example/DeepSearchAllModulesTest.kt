package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.ConfusingGrammarLoader
import com.example.data.DeepSearchEngine
import com.example.data.DeepSearchResults
import com.example.data.GrammarQuizRepository
import com.example.data.HonorificsGuideLoader
import com.example.data.LibraryBooksRepository
import com.example.data.NegationGuideLoader
import com.example.data.OthersContentLoader
import com.example.data.ParticlesGuideLoader
import com.example.data.ProverbCategory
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

        val epsTitle = "EPS TOPIK 1 Revised Edition Textbook"
        assertTrue(books.any { it.title == epsTitle })
        assertEquals(0, runDeepSearch(epsTitle).totalCount)

        assertEquals(0, runDeepSearch("Ashish language institute").totalCount)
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
        val confusingQuery = ConfusingGrammarLoader.loadGuide(context).chapters.first().title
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

        val particlesQuery = ParticlesGuideLoader.loadGuide(context).chapters[2].title
        assertTrue(
            "Particles guide chapter hit expected",
            runDeepSearch(particlesQuery).particleChapters.isNotEmpty()
        )

        val negationQuery = NegationGuideLoader.loadGuide(context).chapters.first().title
        assertTrue(
            "Negation guide chapter hit expected",
            runDeepSearch(negationQuery).negationChapters.isNotEmpty()
        )

        val honorificsQuery = "잡수시다"
        assertTrue(
            "Special honorifics guide hit expected",
            runDeepSearch(honorificsQuery).honorificChapters.isNotEmpty()
        )

        val fillersQuery = "그니까"
        assertTrue(
            "Spoken fillers guide hit expected",
            runDeepSearch(fillersQuery).spokenFillersChapters.isNotEmpty()
        )

        val mimeticQuery = "두근두근"
        val mimeticHits = runDeepSearch(mimeticQuery).mimeticIdiomsChapters
        assertTrue("Mimetic words guide hit expected", mimeticHits.isNotEmpty())
        assertEquals("두근두근", mimeticHits.first().item.expression)

        val indirectSpeechQuery = "먹는다고"
        assertTrue(
            "Indirect speech hit expected",
            runDeepSearch(indirectSpeechQuery).indirectSpeechChapters.isNotEmpty()
        )

        val nuanceEndingsQuery = "맛있더라고요"
        val nuanceHits = runDeepSearch(nuanceEndingsQuery).nuanceEndingsChapters
        assertTrue("Nuance endings hit expected", nuanceHits.isNotEmpty())

        val auxiliaryQuery = "먹어 봤어요"
        val auxiliaryHits = runDeepSearch(auxiliaryQuery).auxiliaryVerbsChapters
        assertTrue("Auxiliary verbs hit expected", auxiliaryHits.isNotEmpty())

        val passiveCausativeQuery = "잠재우다"
        assertTrue(
            "Passive & Causative hit expected",
            runDeepSearch(passiveCausativeQuery).passiveCausativeItems.isNotEmpty()
        )

        val pronunciationQuery = "국물"
        assertTrue(
            "Unified Batchim & pronunciation rule hit expected",
            runDeepSearch(pronunciationQuery).batchim.isNotEmpty()
        )

        val survivalQuery = "처방전"
        assertTrue(
            "Survival guide hit expected",
            runDeepSearch(survivalQuery).survivalGuides.isNotEmpty()
        )

        val textingQuery = "읽씹"
        assertTrue(
            "Texting shorthand hit expected",
            runDeepSearch(textingQuery).textingShorthand.isNotEmpty()
        )

        val addressTermsQuery = "작업반장님"
        val addressHits = runDeepSearch(addressTermsQuery).addressTermsChapters
        assertTrue("Address terms hit expected", addressHits.isNotEmpty())
        assertTrue("Address terms hit includes Part 6", addressHits.any { it.chapter.badge == "Part 6" })

        val proverbQuery = "장님 코끼리 만지기"
        val proverbHits = runDeepSearch(proverbQuery).proverbs
        assertTrue("Proverbs hit expected", proverbHits.isNotEmpty())
        assertEquals(1, proverbHits.first().entry.number)

        val idiomQuery = "고진감래"
        val idiomHits = runDeepSearch(idiomQuery).proverbs
        assertTrue(
            "Korean idiom hit expected inside Proverbs & Idioms",
            idiomHits.any { it.entry.category == ProverbCategory.IDIOM && it.entry.korean == "고진감래" }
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

        val earTrainingResults = runDeepSearch("십육")
        assertTrue(
            "Ear-Training minimal pair hit expected",
            earTrainingResults.earTraining.isNotEmpty()
        )

        val verbTransformerResults = runDeepSearch("먹고 싶어요")
        assertTrue(
            "Verb Transformer hit expected",
            verbTransformerResults.verbTransformer.isNotEmpty()
        )

        val pronounUsageResults = runDeepSearch("सर्वनाम (Pronouns)")
        assertTrue(
            "Pronoun Usage hit expected",
            pronounUsageResults.pronounUsage.isNotEmpty()
        )

        val listeningResults = runDeepSearch("동티모르 사람입니다")
        assertTrue(
            "Listening Practice conversation hit expected",
            listeningResults.listeningConversations.isNotEmpty()
        )

        val shadowingResults = runDeepSearch("에베레스트산")
        assertTrue(
            "Voice Shadowing passage hit expected",
            shadowingResults.voiceShadowing.isNotEmpty()
        )
    }

    @Test
    fun verbCombinationsAndRelatedWordsAreSearchable() {
        // Verb Combinations: exact conjugated forms from original & newly added verbs
        assertTrue("Expected Verb Combo hit for 구워요", runDeepSearch("구워요").verbCombinations.any { it.verbDictionary == "굽다" && it.combinedKo == "구워요" })
        assertTrue("Expected Verb Combo hit for 꺼냈어요", runDeepSearch("꺼냈어요").verbCombinations.any { it.verbDictionary == "꺼내다" && it.combinedKo == "꺼냈어요" })
        assertTrue("Expected Verb Combo hit for 청소 안 해요", runDeepSearch("청소 안 해요").verbCombinations.any { it.verbDictionary == "청소하다" && it.combinedKo == "청소 안 해요" })
        assertTrue("Expected Verb Combo hit for 들으면", runDeepSearch("들으면").verbCombinations.any { it.verbDictionary == "듣다" && it.combinedKo == "들으면" })
        assertTrue("Expected Verb Combo hit for 씻으세요", runDeepSearch("씻으세요").verbCombinations.any { it.verbDictionary == "씻다" && it.combinedKo == "씻으세요" })
        assertTrue("Expected Verb Combo hit for Nepali meaning सेक्नु", runDeepSearch("सेक्नु").verbCombinations.any { it.verbDictionary == "굽다" })
        assertTrue("Expected Verb Combo hit for replacement verb 잊다", runDeepSearch("잊다").verbCombinations.any { it.verbDictionary == "잊다" })

        // Verify unified All tab contains VerbCombination results
        val comboAll = runDeepSearch("꺼냈어요").allRankedResults
        assertTrue(
            "Expected VerbCombination in unified All tab",
            comboAll.any { it is com.example.data.UnifiedSearchResult.VerbCombination }
        )

        // Related Words (관계 있는): load a real entry and search by answer KO, clue KO, EN, and number
        val relatedEntries = runBlocking { com.example.data.RelatedWordsRepository.loadAll(context) }
        assertTrue("Expected Related Words dataset to load", relatedEntries.isNotEmpty())
        val first = relatedEntries.first()
        assertTrue(
            "Expected RelatedWord hit for answer Korean '${first.correctAnswer.korean}'",
            runDeepSearch(first.correctAnswer.korean).relatedWords.any { it.entry.number == first.number }
        )
        val clueKo = first.words.first().korean
        assertTrue(
            "Expected RelatedWord hit for clue Korean '$clueKo'",
            runDeepSearch(clueKo).relatedWords.any { it.entry.number == first.number }
        )
        assertTrue(
            "Expected RelatedWord hit for set number '#${first.number}'",
            runDeepSearch("#${first.number}").relatedWords.any { it.entry.number == first.number }
        )
        assertTrue(
            "Expected RelatedWord in unified All tab",
            runDeepSearch(first.correctAnswer.korean).allRankedResults.any { it is com.example.data.UnifiedSearchResult.RelatedWord }
        )
    }
}
