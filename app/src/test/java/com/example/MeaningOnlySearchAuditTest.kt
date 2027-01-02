package com.example

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import androidx.test.core.app.ApplicationProvider
import com.example.data.AppIndexManager
import com.example.data.BasicMeaningsData
import com.example.data.BookMeaningsDataLoader
import com.example.data.CountersData
import com.example.data.CultureInfoRepository
import com.example.data.DeepSearchEngine
import com.example.data.DeepSearchResults
import com.example.data.ExtendedWordsDataLoader
import com.example.data.GrammarAssetDataLoader
import com.example.data.LiterateDictionaryRepository
import com.example.data.MimeticIdiomsGuideLoader
import com.example.data.OthersContentLoader
import com.example.data.PersistentSearchIndex
import com.example.data.ProverbCategory
import com.example.data.ProverbsRepository
import com.example.data.RelatedWordsRepository
import com.example.data.SearchSortMode
import com.example.data.SpokenFillersGuideLoader
import com.example.data.TextingShorthandRepository
import com.example.data.VocabularyData
import com.example.data.WordStudyLoader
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
@Config(sdk = [36])
class MeaningOnlySearchAuditTest {

    private lateinit var context: Context

    @Before
    fun setUp() {
        context = ApplicationProvider.getApplicationContext()
        DeepSearchEngine.testSourceHook = null
        DeepSearchEngine.perSourceTimeoutMs = 12_000L
        AppIndexManager.resetMemoryStateKeepDisk()
        PersistentSearchIndex.resetMemoryStateKeepDisk()
        LiterateDictionaryRepository.resetInMemoryForTest()
    }

    private suspend fun runSearch(query: String): DeepSearchResults {
        return DeepSearchEngine.search(
            context = context,
            rawQuery = query,
            allVocabulary = VocabularyData.allWords,
            allGrammar = GrammarAssetDataLoader.loadAllGrammarData(context),
            everydayWordsInput = ExtendedWordsDataLoader.loadEverydayWords(context),
            antonymsInput = ExtendedWordsDataLoader.loadAntonyms(context),
            synonymsInput = ExtendedWordsDataLoader.loadSynonyms(context),
            homonymsInput = ExtendedWordsDataLoader.loadHomonyms(context),
            multiMeaningsInput = ExtendedWordsDataLoader.loadMultiMeanings(context),
            extendedVerbsInput = ExtendedWordsDataLoader.loadVerbs(context),
            sortMode = SearchSortMode.RELEVANCE
        )
    }

    private fun assertAllExcludedEmpty(label: String, results: DeepSearchResults) {
        assertTrue("$label: bookPdfs must be empty", results.bookPdfs.isEmpty())
        assertTrue("$label: phrases must be empty", results.phrases.isEmpty())
        assertTrue("$label: irregularVerbs must be empty", results.irregularVerbs.isEmpty())
        assertTrue("$label: batchim must be empty", results.batchim.isEmpty())
        assertTrue("$label: hangul must be empty", results.hangul.isEmpty())
        assertTrue("$label: confusingGrammar must be empty", results.confusingGrammar.isEmpty())
        assertTrue("$label: tenseChapters must be empty", results.tenseChapters.isEmpty())
        assertTrue("$label: questionChapters must be empty", results.questionChapters.isEmpty())
        assertTrue("$label: particleChapters must be empty", results.particleChapters.isEmpty())
        assertTrue("$label: negationChapters must be empty", results.negationChapters.isEmpty())
        assertTrue("$label: honorificChapters must be empty", results.honorificChapters.isEmpty())
        assertTrue("$label: indirectSpeechChapters must be empty", results.indirectSpeechChapters.isEmpty())
        assertTrue("$label: nuanceEndingsChapters must be empty", results.nuanceEndingsChapters.isEmpty())
        assertTrue("$label: auxiliaryVerbsChapters must be empty", results.auxiliaryVerbsChapters.isEmpty())
        assertTrue("$label: addressTermsChapters must be empty", results.addressTermsChapters.isEmpty())
        assertTrue("$label: passiveCausativeItems must be empty", results.passiveCausativeItems.isEmpty())
        assertTrue("$label: survivalGuides must be empty", results.survivalGuides.isEmpty())
        assertTrue("$label: speechLevels must be empty", results.speechLevels.isEmpty())
        assertTrue("$label: spacingRules must be empty", results.spacingRules.isEmpty())
        assertTrue("$label: nounModifying must be empty", results.nounModifying.isEmpty())
        assertTrue("$label: demonstratives must be empty", results.demonstratives.isEmpty())
        assertTrue("$label: sentenceBuilding must be empty", results.sentenceBuilding.isEmpty())
        assertTrue("$label: dialoguesPassages must be empty", results.dialoguesPassages.isEmpty())
        assertTrue("$label: grammarQuiz must be empty", results.grammarQuiz.isEmpty())
        assertTrue("$label: earTraining must be empty", results.earTraining.isEmpty())
        assertTrue("$label: safetySigns must be empty", results.safetySigns.isEmpty())
        assertTrue("$label: realLifeLabels must be empty", results.realLifeLabels.isEmpty())
        assertTrue("$label: helplines must be empty", results.helplines.isEmpty())
        assertTrue("$label: verbTransformer must be empty", results.verbTransformer.isEmpty())
        assertTrue("$label: pronounUsage must be empty", results.pronounUsage.isEmpty())
        assertTrue("$label: listeningConversations must be empty", results.listeningConversations.isEmpty())
        assertTrue("$label: voiceShadowing must be empty", results.voiceShadowing.isEmpty())
        assertTrue("$label: sentenceLibrary must be empty", results.sentenceLibrary.isEmpty())
        assertTrue("$label: conversations must be empty", results.conversations.isEmpty())
        assertTrue("$label: verbCombinations must be empty", results.verbCombinations.isEmpty())
        assertTrue("$label: practiceRankedResults must be empty", results.practiceRankedResults.isEmpty())
        assertTrue("$label: generatedRankedResults must be empty", results.generatedRankedResults.isEmpty())
    }

    private fun extractKoreanTokens(text: String): List<String> =
        Regex("[가-힣]{3,}").findAll(text).map { it.value }.toList()

    private fun findExampleOnlyToken(
        allowedTexts: List<String>,
        excludedTexts: List<String>
    ): String? {
        val allowedCombined = allowedTexts.joinToString("\n").lowercase()
        val candidates = excludedTexts
            .flatMap { extractKoreanTokens(it) }
            .distinct()
        return candidates.firstOrNull { token ->
            val low = token.lowercase()
            !allowedCombined.contains(low) &&
                !allowedTexts.any { it.contains(token) } &&
                low.length >= 3
        }
    }

    @Test
    fun activeSchemaAndRegistryContainOnly20AllowedDatasets() = runBlocking {
        assertTrue(AppIndexManager.ensureAllIndexed(context))
        assertEquals(20, AppIndexManager.allDescriptors.size)

        val records = PersistentSearchIndex.readAllDatasetRecords(context)
        assertEquals(19, records.size)
        val expectedSources = AppIndexManager.allDescriptors
            .map { it.id }
            .filter { it != AppIndexManager.DATASET_DICTIONARY }
            .toSet()
        assertEquals(expectedSources, records.keys)

        val db = SQLiteDatabase.openDatabase(
            context.getDatabasePath("global_search_index.db").absolutePath,
            null,
            SQLiteDatabase.OPEN_READONLY
        )
        try {
            val distinctSources = HashSet<String>()
            db.rawQuery("SELECT DISTINCT source FROM search_docs", null).use { c ->
                while (c.moveToNext()) distinctSources.add(c.getString(0))
            }
            assertEquals("search_docs must contain only active sources", expectedSources, distinctSources)

            val forbiddenGuides = db.rawQuery(
                "SELECT COUNT(*) FROM search_docs WHERE source = ? AND extra_text NOT IN ('filler', 'mimetic')",
                arrayOf(PersistentSearchIndex.SRC_GUIDES)
            ).use { c -> if (c.moveToFirst()) c.getInt(0) else 0 }
            assertEquals("guides must contain only filler and mimetic", 0, forbiddenGuides)

            val forbiddenCatalogs = db.rawQuery(
                "SELECT COUNT(*) FROM search_docs WHERE source = ? AND extra_text NOT IN ('basic', 'counter')",
                arrayOf(PersistentSearchIndex.SRC_BUILTIN_CATALOGS)
            ).use { c -> if (c.moveToFirst()) c.getInt(0) else 0 }
            assertEquals("builtin_catalogs must contain only basic and counter", 0, forbiddenCatalogs)

            val exampleBasics = db.rawQuery(
                "SELECT COUNT(*) FROM search_docs WHERE source_key LIKE 'cat:basic:%' AND body LIKE '%Examples%'",
                null
            ).use { c -> if (c.moveToFirst()) c.getInt(0) else 0 }
            assertEquals("basic meanings must exclude * Examples rows", 0, exampleBasics)

            val nonIdiomProverbs = db.rawQuery(
                "SELECT COUNT(*) FROM search_docs WHERE source = ? AND extra_text != ?",
                arrayOf(PersistentSearchIndex.SRC_PROVERB, ProverbCategory.IDIOM.name)
            ).use { c -> if (c.moveToFirst()) c.getInt(0) else 0 }
            assertEquals("proverbs source must contain only IDIOM entries", 0, nonIdiomProverbs)
        } finally {
            db.close()
        }
    }

    @Test
    fun everyRequestedActiveCategoryMatchesByMeaning() = runBlocking {
        assertTrue(AppIndexManager.ensureAllIndexed(context))
        assertTrue(LiterateDictionaryRepository.ensureReady(context))

        // 1. Dictionary
        val dictHits = LiterateDictionaryRepository.searchIfCachedOrReady(context, "물", limit = 5)
        assertTrue("Dictionary must match 물", dictHits.isNotEmpty())

        // 2. Basic Meanings (non-example)
        val basicEntry = BasicMeaningsData.allSearchEntries.first { !it.sectionTitle.endsWith("Examples") && it.korean.isNotBlank() }
        assertTrue(
            "Basic meanings must match ${basicEntry.korean}",
            runSearch(basicEntry.korean).basicMeanings.isNotEmpty()
        )

        // 3. Everyday Words
        val ev = ExtendedWordsDataLoader.loadEverydayWords(context).first()
        assertTrue("Everyday words must match ${ev.korean}", runSearch(ev.korean).everydayWords.isNotEmpty())

        // 4. Verbs & Adjectives (Vocabulary + ExtendedVerbs)
        val voc = VocabularyData.allWords.first { it.koreanWords.isNotEmpty() }
        val vocWord = voc.koreanWords.first()
        assertTrue("Vocabulary must match $vocWord", runSearch(vocWord).vocabularyWords.isNotEmpty())
        val extVerb = ExtendedWordsDataLoader.loadVerbs(context).first()
        assertTrue("Extended verbs must match ${extVerb.korean}", runSearch(extVerb.korean).extendedVerbs.isNotEmpty())

        // 5. Grammar
        val gr = GrammarAssetDataLoader.loadAllGrammarData(context).first { it.koreanWord.isNotBlank() }
        assertTrue("Grammar must match ${gr.koreanWord}", runSearch(gr.koreanWord).grammarItems.isNotEmpty())

        // 6. Counters
        val counter = CountersData.allCounters.first()
        assertTrue("Counters must match ${counter.title}", runSearch(counter.title).counters.isNotEmpty())

        // 7. Connectors
        val conn = WordStudyLoader.loadConnectors(context).first()
        assertTrue("Connectors must match ${conn.korean}", runSearch(conn.korean).connectors.isNotEmpty())

        // 8. Adverbs
        val adv = WordStudyLoader.loadAdverbs(context).first()
        assertTrue("Adverbs must match ${adv.korean}", runSearch(adv.korean).adverbs.isNotEmpty())

        // 9. Book Words
        val bw = BookMeaningsDataLoader.loadAllUniqueBookWords(context).first()
        assertTrue("Book words must match ${bw.korean}", runSearch(bw.korean).bookWords.isNotEmpty())

        // 10. Culture & Information (by chapter word meaning)
        val culture = CultureInfoRepository.loadAll(context).first { it.words.isNotEmpty() }
        val cultWord = culture.words.first { it.word.isNotBlank() }
        assertTrue("Culture info must match ${cultWord.word}", runSearch(cultWord.word).cultureInfo.isNotEmpty())

        // 11. Antonyms
        val ant = ExtendedWordsDataLoader.loadAntonyms(context).first()
        assertTrue("Antonyms must match ${ant.firstWord}", runSearch(ant.firstWord).antonyms.isNotEmpty())

        // 12. Synonyms
        val syn = ExtendedWordsDataLoader.loadSynonyms(context).first()
        assertTrue("Synonyms must match ${syn.synonyms.first()}", runSearch(syn.synonyms.first()).synonyms.isNotEmpty())

        // 13. Homonyms
        val hom = ExtendedWordsDataLoader.loadHomonyms(context).first()
        assertTrue("Homonyms must match ${hom.word}", runSearch(hom.word).homonyms.isNotEmpty())

        // 14. Multiple Meanings
        val mm = ExtendedWordsDataLoader.loadMultiMeanings(context).first()
        assertTrue("Multi-meanings must match ${mm.word}", runSearch(mm.word).multiMeanings.isNotEmpty())

        // 15. Related Words
        val rw = RelatedWordsRepository.loadAll(context).first()
        assertTrue("Related words must match ${rw.correctAnswer.korean}", runSearch(rw.correctAnswer.korean).relatedWords.isNotEmpty())

        // 16. Fillers
        val filler = SpokenFillersGuideLoader.loadItems(context).first()
        assertTrue("Fillers must match ${filler.expression}", runSearch(filler.expression).spokenFillersChapters.isNotEmpty())

        // 17. Mimetic
        val mim = MimeticIdiomsGuideLoader.loadItems(context).first()
        assertTrue("Mimetic must match ${mim.expression}", runSearch(mim.expression).mimeticIdiomsChapters.isNotEmpty())

        // 18. Idioms ONLY (no PROVERB)
        val idiom = ProverbsRepository.loadEntries(context).first { it.category == ProverbCategory.IDIOM }
        val idiomRes = runSearch(idiom.korean)
        assertTrue("Idioms must match ${idiom.korean}", idiomRes.proverbs.isNotEmpty())
        assertTrue(
            "Proverb results must contain ONLY IDIOM category entries",
            idiomRes.proverbs.all { it.entry.category == ProverbCategory.IDIOM }
        )

        // 19. Loanwords & Konglish
        val lw = OthersContentLoader.loadLoanwords(context).first { it.items.isNotEmpty() }.items.first()
        assertTrue("Loanwords must match ${lw.korean}", runSearch(lw.korean).loanwords.isNotEmpty())

        // 20. Shortened Words
        val sh = OthersContentLoader.loadShortenedWords(context).first { it.items.isNotEmpty() }.items.first()
        assertTrue("Shortened words must match ${sh.shortForm}", runSearch(sh.shortForm).shortenedWords.isNotEmpty())

        // 21. Texting Shorthand
        val txt = TextingShorthandRepository.loadEntries(context).first { it.fullForm.isNotBlank() }
        assertTrue("Texting shorthand must match ${txt.fullForm}", runSearch(txt.fullForm).textingShorthand.isNotEmpty())

        // 22. Hanja Roots
        val hj = OthersContentLoader.loadHanjaRoots(context).first { it.words.isNotEmpty() }
        val hjQuery = hj.words.first().korean
        assertTrue("Hanja roots must match $hjQuery", runSearch(hjQuery).hanjaRoots.isNotEmpty())
    }

    @Test
    fun noExampleSentencesOrExcludedEntriesLeakIntoSearchResults() = runBlocking {
        assertTrue(AppIndexManager.ensureAllIndexed(context))

        // Common queries must never populate excluded lists
        for (q in listOf("물", "하다", "가다")) {
            assertAllExcludedEmpty(q, runSearch(q))
        }

        // Grammar: example-only token
        val grammarItems = GrammarAssetDataLoader.loadAllGrammarData(context)
        val grammarExToken = findExampleOnlyToken(
            allowedTexts = grammarItems.flatMap { g ->
                listOf(g.koreanWord, g.topic, g.category) +
                    g.meanings.flatMap { listOf(it.nepaliMeaning, it.englishMeaning) } +
                    g.synonyms + g.antonyms + g.allRelatedWords
            },
            excludedTexts = grammarItems.flatMap { g ->
                listOf(g.explanation) + g.examples.flatMap { listOf(it.korean, it.nepali) }
            }
        )
        assertNotNull("Expected a real grammar example-only token", grammarExToken)
        assertTrue(
            "Grammar must NOT match example-only token '$grammarExToken'",
            runSearch(grammarExToken!!).grammarItems.isEmpty()
        )

        // Multi-meanings: example-only token
        val mms = ExtendedWordsDataLoader.loadMultiMeanings(context)
        val mmExToken = findExampleOnlyToken(
            allowedTexts = mms.flatMap { w ->
                listOf(w.word, w.initialConsonant) +
                    w.meanings.flatMap { listOf(it.english, it.nepali, it.baseForm, it.context) }
            },
            excludedTexts = mms.flatMap { w ->
                w.meanings.flatMap { m -> listOf(m.note) + m.examples.flatMap { listOf(it.korean, it.english, it.nepali) } }
            }
        )
        if (mmExToken != null) {
            assertTrue(
                "Multi-meanings must NOT match example-only token '$mmExToken'",
                runSearch(mmExToken).multiMeanings.isEmpty()
            )
        }

        // Adverbs: example-only token
        val adverbs = WordStudyLoader.loadAdverbs(context)
        val advExToken = findExampleOnlyToken(
            allowedTexts = adverbs.flatMap { listOf(it.korean, it.nepaliMeaning) },
            excludedTexts = adverbs.flatMap { listOf(it.explanationNepali) + it.examples.flatMap { e -> listOf(e.korean, e.nepali) } }
        )
        assertNotNull("Expected a real adverb example-only token", advExToken)
        assertTrue("Adverbs must NOT match example-only token '$advExToken'", runSearch(advExToken!!).adverbs.isEmpty())

        // Connectors: example-only token
        val connectors = WordStudyLoader.loadConnectors(context)
        val conExToken = findExampleOnlyToken(
            allowedTexts = connectors.flatMap { listOf(it.korean, it.nepaliMeaning) },
            excludedTexts = connectors.flatMap { listOf(it.explanationNepali) + it.examples.flatMap { e -> listOf(e.korean, e.nepali) } }
        )
        assertNotNull("Expected a real connector example-only token", conExToken)
        assertTrue("Connectors must NOT match example-only token '$conExToken'", runSearch(conExToken!!).connectors.isEmpty())

        // Idioms: PROVERB entries must NOT match
        val allProverbs = ProverbsRepository.loadEntries(context)
        val idioms = allProverbs.filter { it.category == ProverbCategory.IDIOM }
        val nonIdioms = allProverbs.filter { it.category != ProverbCategory.IDIOM }
        val proverbOnlyToken = findExampleOnlyToken(
            allowedTexts = idioms.flatMap { listOf(it.korean, it.englishMeaning, it.nepaliMeaning, it.literalMeaning) },
            excludedTexts = nonIdioms.map { it.korean }
        )
        if (proverbOnlyToken != null) {
            assertTrue(
                "Idioms search must NOT match PROVERB-only token '$proverbOnlyToken'",
                runSearch(proverbOnlyToken).proverbs.isEmpty()
            )
        }
        val idiomExToken = findExampleOnlyToken(
            allowedTexts = idioms.flatMap { listOf(it.korean, it.englishMeaning, it.nepaliMeaning, it.literalMeaning) },
            excludedTexts = idioms.flatMap { listOf(it.nepaliMessage) + it.examples.flatMap { e -> listOf(e.korean, e.english, e.nepali) } }
        )
        if (idiomExToken != null) {
            assertTrue("Idioms must NOT match example-only token '$idiomExToken'", runSearch(idiomExToken).proverbs.isEmpty())
        }

        // Related Words: phrase-only token
        val rwEntries = RelatedWordsRepository.loadAll(context)
        val rwPhraseToken = findExampleOnlyToken(
            allowedTexts = rwEntries.flatMap { e ->
                listOf(e.correctAnswer.korean, e.correctAnswer.english, e.correctAnswer.nepali) +
                    e.words.flatMap { listOf(it.korean, it.english, it.nepali) }
            },
            excludedTexts = rwEntries.flatMap { e ->
                e.words.mapNotNull { it.phrase }.flatMap { listOf(it.korean, it.english, it.nepali) }
            }
        )
        if (rwPhraseToken != null) {
            assertTrue(
                "Related words must NOT match phrase-only token '$rwPhraseToken'",
                runSearch(rwPhraseToken).relatedWords.isEmpty()
            )
        }

        // Fillers: conversation-only token
        val fillers = SpokenFillersGuideLoader.loadItems(context)
        val fillerConvToken = findExampleOnlyToken(
            allowedTexts = fillers.flatMap { listOf(it.expression, it.english, it.nepali, it.category) },
            excludedTexts = fillers.flatMap { it.conversations.flatMap { c -> listOf(c.title) + c.lines.map { l -> l.korean } } }
        )
        if (fillerConvToken != null) {
            assertTrue(
                "Fillers must NOT match conversation-only token '$fillerConvToken'",
                runSearch(fillerConvToken).spokenFillersChapters.isEmpty()
            )
        }

        // Mimetic: example-only token
        val mimetics = MimeticIdiomsGuideLoader.loadItems(context)
        val mimExToken = findExampleOnlyToken(
            allowedTexts = mimetics.flatMap { listOf(it.expression, it.english, it.nepali, it.category) },
            excludedTexts = mimetics.flatMap { listOf(it.situation) + it.examples.flatMap { e -> listOf(e.korean, e.english, e.nepali) } }
        )
        if (mimExToken != null) {
            assertTrue("Mimetic must NOT match example-only token '$mimExToken'", runSearch(mimExToken).mimeticIdiomsChapters.isEmpty())
        }

        // Texting Shorthand: example-only token
        val texting = TextingShorthandRepository.loadEntries(context)
        val txtExToken = findExampleOnlyToken(
            allowedTexts = texting.flatMap { listOf(it.shorthand, it.fullForm, it.english, it.nepali) },
            excludedTexts = texting.flatMap { listOf(it.note) + it.examples.flatMap { e -> listOf(e.korean, e.english) } }
        )
        if (txtExToken != null) {
            assertTrue("Texting must NOT match example-only token '$txtExToken'", runSearch(txtExToken).textingShorthand.isEmpty())
        }

        // Counters: example-only token
        val counters = CountersData.allCounters
        val cntExToken = findExampleOnlyToken(
            allowedTexts = counters.flatMap { listOf(it.unit, it.title, it.category, it.ruleDescription) + it.forms },
            excludedTexts = counters.flatMap { listOf(it.specialNote) + it.examples.flatMap { e -> listOf(e.first, e.second) } }
        )
        if (cntExToken != null) {
            assertTrue("Counters must NOT match example-only token '$cntExToken'", runSearch(cntExToken).counters.isEmpty())
        }

        // Basic Meanings: * Examples sentence leak check
        assertTrue(
            "Basic Meanings must NOT match example sentence '오늘은 무슨 요일이에요'",
            runSearch("오늘은 무슨 요일이에요").basicMeanings.isEmpty()
        )

        // Culture Info: passage-only token
        val cultures = CultureInfoRepository.loadAll(context)
        val cultPassageToken = findExampleOnlyToken(
            allowedTexts = cultures.flatMap { ch ->
                listOf(ch.title, ch.titleNepali, ch.titleEnglish) +
                    ch.words.flatMap { listOf(it.word, it.base, it.nepali, it.english, it.baseNepali, it.baseEnglish) }
            },
            excludedTexts = cultures.flatMap { ch ->
                listOf(ch.koreanPassage, ch.nepaliTranslation, ch.englishTranslation) +
                    ch.sentences.flatMap { listOf(it.korean, it.english, it.nepali) }
            }
        )
        if (cultPassageToken != null) {
            assertTrue(
                "Culture Info must NOT match passage-only token '$cultPassageToken'",
                runSearch(cultPassageToken).cultureInfo.isEmpty()
            )
        }
    }

    @Test
    fun inMemoryFallbackAlsoSkipsExampleSentences() = runBlocking {
        val dbFile = context.getDatabasePath("global_search_index.db")
        if (dbFile.exists()) dbFile.delete()
        File(dbFile.parentFile, "global_search_index.db-wal").delete()
        File(dbFile.parentFile, "global_search_index.db-shm").delete()
        AppIndexManager.resetMemoryStateKeepDisk()
        PersistentSearchIndex.resetMemoryStateKeepDisk()
        assertFalse(PersistentSearchIndex.isIndexBuilt(context))

        val fallbackBasic = runSearch("오늘은 무슨 요일이에요")
        assertTrue("Fallback basic meanings must skip example sentences", fallbackBasic.basicMeanings.isEmpty())
        assertAllExcludedEmpty("fallback_basic", fallbackBasic)

        val fallbackGrammar = runSearch("달력")
        assertTrue("Fallback grammar must skip example sentences", fallbackGrammar.grammarItems.isEmpty())
        assertAllExcludedEmpty("fallback_grammar", fallbackGrammar)
    }
}
