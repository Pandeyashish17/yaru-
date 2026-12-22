package com.example.data

import android.content.Context
import com.example.model.AntonymPair
import com.example.model.BatchimRule
import com.example.model.BatchimWord
import com.example.model.BookChapter
import com.example.model.BookWord
import com.example.model.EverydayWord
import com.example.model.ExtendedVerb
import com.example.model.GrammarItem
import com.example.model.HomonymGroup
import com.example.model.IrregularException
import com.example.model.IrregularVerbCategory
import com.example.model.IrregularVerbConjugation
import com.example.model.MultiMeaningWord
import com.example.model.PhraseItem
import com.example.model.SynonymGroup
import com.example.model.VocabularyWord
import com.example.util.PdfTextExtractor
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray

data class BookChapterRef(
    val chapterNumber: Int?,
    val chapterTitle: String
)

data class BookWordSearchHit(
    val word: BookWord,
    val chapterNumber: Int?,
    val chapterTitle: String,
    val foundInChapters: List<BookChapterRef> = emptyList()
)

data class BookPdfSearchHit(
    val chapter: BookChapter,
    val isDownloaded: Boolean,
    val pageNumber: Int?,
    val snippet: String,
    val matchedInTitleOnly: Boolean
)

data class PhraseSearchHit(
    val phrase: PhraseItem,
    val categoryTitle: String,
    val categoryFilename: String
)

data class IrregularSearchHit(
    val category: IrregularVerbCategory,
    val verb: IrregularVerbConjugation? = null,
    val exception: IrregularException? = null,
    val ruleNoteMatch: String? = null
)

data class CounterSearchHit(
    val item: CounterItem? = null,
    val quickMapPair: Pair<String, String>? = null
)

data class BatchimSearchHit(
    val rule: BatchimRule,
    val groupConsonant: String? = null,
    val word: BatchimWord? = null,
    val ruleSnippet: String? = null
)

data class HangulSearchHit(
    val consonant: HangulConsonant? = null,
    val vowel: HangulVowel? = null,
    val combination: HangulSyllableCombination? = null
)

data class BasicMeaningSearchHit(
    val entry: BasicMeaningEntry
)

data class ConfusingGrammarSearchHit(
    val chapter: TenseChapter,
    val snippet: String
)

data class TenseChapterSearchHit(
    val chapter: TenseChapter,
    val snippet: String
)

data class QuestionChapterSearchHit(
    val chapter: TenseChapter,
    val snippet: String
)

data class ParticleChapterSearchHit(
    val chapter: TenseChapter,
    val snippet: String
)

data class NegationChapterSearchHit(
    val chapter: TenseChapter,
    val snippet: String
)

data class HonorificChapterSearchHit(
    val chapter: TenseChapter,
    val snippet: String
)

data class SpokenFillersSearchHit(
    val item: SpokenFillerItem
)

data class MimeticIdiomsChapterSearchHit(
    val item: MimeticIdiomItem
)

data class IndirectSpeechSearchHit(
    val chapter: TenseChapter,
    val snippet: String
)

data class NuanceEndingsSearchHit(
    val chapter: TenseChapter,
    val snippet: String
)

data class AuxiliaryVerbsSearchHit(
    val chapter: TenseChapter,
    val snippet: String
)

data class AddressTermsSearchHit(
    val chapter: TenseChapter,
    val snippet: String
)

data class PassiveCausativeSearchHit(
    val item: PassiveCausativeItem
)

data class SurvivalGuideSearchHit(
    val category: SurvivalGuideCategory,
    val scenarioTitle: String,
    val phrase: SurvivalPhrase
)

data class TextingShorthandSearchHit(
    val entry: TextingShorthandEntry
)

data class ProverbSearchHit(
    val entry: ProverbEntry
)

data class StudyWordSearchHit(
    val entry: StudyWordEntry,
    val isConnector: Boolean
)

data class SpeechLevelSearchHit(
    val section: SpeechLevelSection,
    val itemIndex: Int,
    val item: SpeechLevelItem? = null
)

data class ShortenedWordSearchHit(
    val category: ShortenedWordCategory,
    val itemIndex: Int,
    val item: ShortenedWordItem? = null
)

data class HanjaRootSearchHit(
    val root: HanjaRootEntry,
    val matchedWord: HanjaDerivedWord? = null
)

data class CollocationSearchHit(
    val group: CollocationGroup,
    val itemIndex: Int,
    val item: CollocationItem? = null
)

data class SpacingRuleSearchHit(
    val ruleIndex: Int,
    val rule: SpacingRuleEntry,
    val snippet: String
)

data class NounModifyingSearchHit(
    val patternIndex: Int,
    val pattern: NounModifyingPattern,
    val snippet: String
)

data class DemonstrativeSearchHit(
    val groupIndex: Int,
    val group: DemonstrativeQuestionGroup,
    val item: DemonstrativeQuestionItem? = null
)

data class LoanwordSearchHit(
    val categoryIndex: Int,
    val category: LoanwordCategory,
    val item: LoanwordItem
)

data class SentenceBuildingSearchHit(
    val indexAll: Int,
    val exercise: SentenceBuildingExercise
)

data class DialogueSearchHit(
    val entry: DialoguePassageEntry,
    val snippet: String
)

data class GrammarQuizSearchHit(
    val questionIndex: Int,
    val question: GrammarQuizQuestion
)

data class EarTrainingSearchHit(
    val group: EarPairGroup,
    val matchedItem: EarPairItem
)

data class SafetySignSearchHit(
    val sign: SafetySign
)

data class RealLifeLabelSearchHit(
    val document: RealLifeDocument,
    val matchedLine: DocumentLine?
)

data class HelplineSearchHit(
    val entry: KoreanHelplineEntry,
    val matchedScript: HelplineScript?
)

data class VerbTransformerSearchHit(
    val verbIndex: Int,
    val verb: BeginnerVerbEntry,
    val matchedEnding: VerbEndingType,
    val matchedForm: VerbFormDisplay
)

data class PronounUsageSearchHit(
    val chapterIndex: Int,
    val chapter: PronounLessonChapter,
    val snippet: String
)

data class ListeningConversationSearchHit(
    val chapterNumber: Int,
    val pageNumber: Int,
    val lessonTitle: String,
    val pageLabel: String,
    val matchedLine: ConversationLine?,
    val totalLines: Int
)

data class VoiceShadowingSearchHit(
    val passage: ShadowingPassage,
    val snippet: String
)

data class DeepSearchResults(
    val query: String = "",
    val vocabularyWords: List<VocabularyWord> = emptyList(),
    val everydayWords: List<EverydayWord> = emptyList(),
    val bookWords: List<BookWordSearchHit> = emptyList(),
    val bookPdfs: List<BookPdfSearchHit> = emptyList(),
    val grammarItems: List<GrammarItem> = emptyList(),
    val phrases: List<PhraseSearchHit> = emptyList(),
    val irregularVerbs: List<IrregularSearchHit> = emptyList(),
    val counters: List<CounterSearchHit> = emptyList(),
    val batchim: List<BatchimSearchHit> = emptyList(),
    val antonyms: List<AntonymPair> = emptyList(),
    val synonyms: List<SynonymGroup> = emptyList(),
    val homonyms: List<HomonymGroup> = emptyList(),
    val multiMeanings: List<MultiMeaningWord> = emptyList(),
    val extendedVerbs: List<ExtendedVerb> = emptyList(),
    val basicMeanings: List<BasicMeaningSearchHit> = emptyList(),
    val hangul: List<HangulSearchHit> = emptyList(),
    val confusingGrammar: List<ConfusingGrammarSearchHit> = emptyList(),
    val tenseChapters: List<TenseChapterSearchHit> = emptyList(),
    val questionChapters: List<QuestionChapterSearchHit> = emptyList(),
    val particleChapters: List<ParticleChapterSearchHit> = emptyList(),
    val negationChapters: List<NegationChapterSearchHit> = emptyList(),
    val honorificChapters: List<HonorificChapterSearchHit> = emptyList(),
    val spokenFillersChapters: List<SpokenFillersSearchHit> = emptyList(),
    val mimeticIdiomsChapters: List<MimeticIdiomsChapterSearchHit> = emptyList(),
    val indirectSpeechChapters: List<IndirectSpeechSearchHit> = emptyList(),
    val nuanceEndingsChapters: List<NuanceEndingsSearchHit> = emptyList(),
    val auxiliaryVerbsChapters: List<AuxiliaryVerbsSearchHit> = emptyList(),
    val addressTermsChapters: List<AddressTermsSearchHit> = emptyList(),
    val passiveCausativeItems: List<PassiveCausativeSearchHit> = emptyList(),
    val survivalGuides: List<SurvivalGuideSearchHit> = emptyList(),
    val textingShorthand: List<TextingShorthandSearchHit> = emptyList(),
    val proverbs: List<ProverbSearchHit> = emptyList(),
    val adverbs: List<StudyWordSearchHit> = emptyList(),
    val connectors: List<StudyWordSearchHit> = emptyList(),
    val speechLevels: List<SpeechLevelSearchHit> = emptyList(),
    val shortenedWords: List<ShortenedWordSearchHit> = emptyList(),
    val hanjaRoots: List<HanjaRootSearchHit> = emptyList(),
    val collocations: List<CollocationSearchHit> = emptyList(),
    val spacingRules: List<SpacingRuleSearchHit> = emptyList(),
    val nounModifying: List<NounModifyingSearchHit> = emptyList(),
    val demonstratives: List<DemonstrativeSearchHit> = emptyList(),
    val loanwords: List<LoanwordSearchHit> = emptyList(),
    val sentenceBuilding: List<SentenceBuildingSearchHit> = emptyList(),
    val dialoguesPassages: List<DialogueSearchHit> = emptyList(),
    val grammarQuiz: List<GrammarQuizSearchHit> = emptyList(),
    val earTraining: List<EarTrainingSearchHit> = emptyList(),
    val safetySigns: List<SafetySignSearchHit> = emptyList(),
    val realLifeLabels: List<RealLifeLabelSearchHit> = emptyList(),
    val helplines: List<HelplineSearchHit> = emptyList(),
    val verbTransformer: List<VerbTransformerSearchHit> = emptyList(),
    val pronounUsage: List<PronounUsageSearchHit> = emptyList(),
    val listeningConversations: List<ListeningConversationSearchHit> = emptyList(),
    val voiceShadowing: List<VoiceShadowingSearchHit> = emptyList(),
    val scannedSourcesCount: Int = 0
) {
    val totalCount: Int
        get() = vocabularyWords.size +
            everydayWords.size +
            bookWords.size +
            bookPdfs.size +
            grammarItems.size +
            phrases.size +
            irregularVerbs.size +
            counters.size +
            batchim.size +
            antonyms.size +
            synonyms.size +
            homonyms.size +
            multiMeanings.size +
            extendedVerbs.size +
            basicMeanings.size +
            hangul.size +
            confusingGrammar.size +
            tenseChapters.size +
            questionChapters.size +
            particleChapters.size +
            negationChapters.size +
            honorificChapters.size +
            spokenFillersChapters.size +
            mimeticIdiomsChapters.size +
            indirectSpeechChapters.size +
            nuanceEndingsChapters.size +
            auxiliaryVerbsChapters.size +
            addressTermsChapters.size +
            passiveCausativeItems.size +
            survivalGuides.size +
            textingShorthand.size +
            proverbs.size +
            adverbs.size +
            connectors.size +
            speechLevels.size +
            shortenedWords.size +
            hanjaRoots.size +
            collocations.size +
            spacingRules.size +
            nounModifying.size +
            demonstratives.size +
            loanwords.size +
            sentenceBuilding.size +
            dialoguesPassages.size +
            grammarQuiz.size +
            earTraining.size +
            safetySigns.size +
            realLifeLabels.size +
            helplines.size +
            verbTransformer.size +
            pronounUsage.size +
            listeningConversations.size +
            voiceShadowing.size
}

object DeepSearchEngine {

    private var cachedBookWordHits: List<BookWordSearchHit>? = null
    private var cachedPhraseHits: List<PhraseSearchHit>? = null

    private fun getAllBookWordsWithChapters(context: Context): List<BookWordSearchHit> {
        cachedBookWordHits?.let { return it }
        val result = mutableListOf<BookWordSearchHit>()
        val seenKeys = HashSet<String>(8192)
        val chaptersByNum = BookMeaningsDataLoader.chapters.associateBy { it.chapterNumber }

        for (chNum in 1..60) {
            val ch = chaptersByNum[chNum]
            val title = ch?.let { "Ch. ${it.chapterNumber}: ${it.koreanTitle}" } ?: "Chapter $chNum"
            val words = BookMeaningsDataLoader.loadChapterWords(context, chNum)
            for (w in words) {
                result.add(BookWordSearchHit(word = w, chapterNumber = chNum, chapterTitle = title))
                seenKeys.add("${w.korean.trim()}|${w.english.trim()}")
            }
        }

        // Also scan words/new.json so any extra master vocabulary words not inside 1..60 are included
        try {
            val jsonString = context.assets.open("words/new.json").bufferedReader().use { it.readText() }
            val array = JSONArray(jsonString)
            for (i in 0 until array.length()) {
                val obj = array.optJSONObject(i) ?: continue
                val kr = obj.optString("korean", "").trim()
                val en = obj.optString("english", "").trim()
                val np = obj.optString("nepali", "").trim()
                val key = "$kr|$en"
                if (kr.isNotEmpty() && !seenKeys.contains(key)) {
                    seenKeys.add(key)
                    result.add(
                        BookWordSearchHit(
                            word = BookWord(id = obj.optInt("id", i + 1), korean = kr, english = en, nepali = np),
                            chapterNumber = null,
                            chapterTitle = "Master Book Vocabulary"
                        )
                    )
                }
            }
        } catch (_: Exception) {
        }

        cachedBookWordHits = result
        return result
    }

    private fun getAllPhrasesWithCategories(context: Context): List<PhraseSearchHit> {
        cachedPhraseHits?.let { return it }
        val result = mutableListOf<PhraseSearchHit>()
        val categories = PhrasesDataLoader.getCategories(context)
        for (cat in categories) {
            if (cat.isBadWords) continue
            val items = PhrasesDataLoader.getPhrasesForCategory(context, cat.filename)
            for (p in items) {
                result.add(PhraseSearchHit(phrase = p, categoryTitle = cat.title, categoryFilename = cat.filename))
            }
        }
        cachedPhraseHits = result
        return result
    }

    private fun matchesDeep(
        qLower: String,
        tokens: List<String>,
        vararg fields: String
    ): Boolean = matchesDeepWithChoseong(qLower, tokens, "", *fields)

    private fun matchesDeepWithChoseong(
        qLower: String,
        tokens: List<String>,
        qChoseong: String,
        vararg fields: String
    ): Boolean {
        for (f in fields) {
            if (f.isNotEmpty() && f.lowercase().contains(qLower)) return true
        }
        if (qChoseong.isNotEmpty()) {
            for (f in fields) {
                if (f.isNotEmpty()) {
                    val ch = SearchIntelligence.extractChoseong(f)
                    if (ch.contains(qChoseong)) return true
                }
            }
        }
        if (tokens.size > 1) {
            val combined = buildString {
                for (f in fields) {
                    if (f.isNotEmpty()) {
                        append(f.lowercase()).append(' ')
                    }
                }
            }
            if (tokens.all { combined.contains(it) }) return true
        }
        return false
    }

    private fun extractSnippet(text: String, qLower: String, tokens: List<String>): String {
        val lower = text.lowercase()
        var idx = lower.indexOf(qLower)
        if (idx < 0 && tokens.isNotEmpty()) {
            for (t in tokens) {
                val ti = lower.indexOf(t)
                if (ti >= 0) {
                    idx = ti
                    break
                }
            }
        }
        if (idx < 0) return text.take(160).replace('\n', ' ').trim()
        val start = (idx - 55).coerceAtLeast(0)
        val end = (idx + qLower.length + 105).coerceAtMost(text.length)
        val prefix = if (start > 0) "…" else ""
        val suffix = if (end < text.length) "…" else ""
        return prefix + text.substring(start, end).replace(Regex("\\s+"), " ").trim() + suffix
    }

    suspend fun search(
        context: Context,
        rawQuery: String,
        allVocabulary: List<VocabularyWord>,
        allGrammar: List<GrammarItem>,
        everydayWordsInput: List<EverydayWord>,
        antonymsInput: List<AntonymPair>,
        synonymsInput: List<SynonymGroup>,
        homonymsInput: List<HomonymGroup>,
        multiMeaningsInput: List<MultiMeaningWord>,
        extendedVerbsInput: List<ExtendedVerb>,
        onProgress: (String) -> Unit = {}
    ): DeepSearchResults = withContext(Dispatchers.IO) {
        val q = rawQuery.trim()
        if (q.isEmpty()) return@withContext DeepSearchResults()
        val qLower = q.lowercase()
        val tokens = qLower.split(Regex("\\s+")).filter { it.isNotBlank() }.distinct()
        val qChoseong = if (SearchIntelligence.isPureChoseongQuery(q)) q.replace(" ", "") else ""
        var sourcesScanned = 0
        fun match(vararg fields: String): Boolean = matchesDeepWithChoseong(qLower, tokens, qChoseong, *fields)

        // 1. Vocabulary & Everyday Words
        onProgress("Scanning core vocabulary & everyday words...")
        val everyday = everydayWordsInput.ifEmpty { ExtendedWordsDataLoader.loadEverydayWords(context) }
        val vocabMatches = allVocabulary.filter { w ->
            match(
                w.koreanRaw, w.englishMeaning, w.nepaliMeaning, w.romanization, w.notes, w.categoryId
            ) || w.koreanWords.any { match(it) } ||
                w.englishMeanings.any { it.lowercase().contains(qLower) } ||
                w.nepaliMeanings.any { it.lowercase().contains(qLower) }
        }
        sourcesScanned++

        val everydayMatches = everyday.filter { w ->
            match(w.korean, w.english, w.nepali)
        }
        sourcesScanned++

        // 2. Grammar JSONs (Noun + Verb Grammar)
        onProgress("Scanning noun & verb grammar explanations, synonyms & examples...")
        val grammarMatches = allGrammar.filter { item ->
            val inPrimary = match(
                item.koreanWord, item.category, item.topic, item.explanation,
                item.primaryNepaliMeaning, item.primaryEnglishMeaning, item.primaryNepaliDefinition
            )
            val inRelations = item.synonyms.any { match(it) } ||
                item.antonyms.any { match(it) } ||
                item.allRelatedWords.any { match(it) }
            val inMeanings = item.meanings.any { m ->
                match(
                    m.englishMeaning, m.nepaliMeaning, m.nepaliDefinition,
                    m.relatedWords.joinToString(" ")
                )
            }
            val inExamples = item.examples.any { ex ->
                match(ex.korean, ex.nepali)
            }
            inPrimary || inRelations || inMeanings || inExamples
        }
        sourcesScanned += 2

        // 3. Extended Vocabulary JSONs (antonyms, synonyms, homonyms, multi_meanings, verbs)
        onProgress("Scanning antonyms, synonyms, homonyms, multi-meanings & verbs...")
        val antonyms = antonymsInput.ifEmpty { ExtendedWordsDataLoader.loadAntonyms(context) }
        val synonyms = synonymsInput.ifEmpty { ExtendedWordsDataLoader.loadSynonyms(context) }
        val homonyms = homonymsInput.ifEmpty { ExtendedWordsDataLoader.loadHomonyms(context) }
        val multiMeanings = multiMeaningsInput.ifEmpty { ExtendedWordsDataLoader.loadMultiMeanings(context) }
        val extVerbs = extendedVerbsInput.ifEmpty { ExtendedWordsDataLoader.loadVerbs(context) }

        val antonymMatches = antonyms.filter { p ->
            match(
                p.firstWord, p.firstEnglish, p.firstNepali,
                p.secondWord, p.secondEnglish, p.secondNepali
            )
        }
        val synonymMatches = synonyms.filter { g ->
            match(g.synonyms.joinToString(" "), g.english, g.nepali)
        }
        val homonymMatches = homonyms.filter { g ->
            match(g.word, g.words.joinToString(" ")) ||
                g.meanings.any { m -> match(m.korean, m.english, m.nepali) }
        }
        val multiMeaningMatches = multiMeanings.filter { m ->
            match(m.word) ||
                m.meanings.any { sub -> match(m.word, sub.english, sub.nepali) }
        }
        val extVerbMatches = extVerbs.filter { v ->
            match(v.korean, v.english, v.nepali, v.initialConsonant)
        }
        sourcesScanned += 5

        // 4. All 60 Book Chapter JSONs + words/new.json (deduplicated per word, listing all chapters found)
        onProgress("Deep-scanning all 60 book meaning chapters & master list...")
        val allBookWords = getAllBookWordsWithChapters(context)
        val rawBookWordMatches = allBookWords.filter { hit ->
            match(hit.word.korean, hit.word.english, hit.word.nepali, hit.chapterTitle)
        }
        val groupedBookWordMap = LinkedHashMap<String, MutableList<BookWordSearchHit>>()
        for (hit in rawBookWordMatches) {
            val groupKey = hit.word.korean.trim().lowercase()
            groupedBookWordMap.getOrPut(groupKey) { mutableListOf() }.add(hit)
        }
        val bookWordMatches = groupedBookWordMap.values.map { group ->
            val preferredFirst = group.firstOrNull { it.chapterNumber != null } ?: group.first()
            val chapterRefs = group
                .asSequence()
                .map { BookChapterRef(it.chapterNumber, it.chapterTitle) }
                .distinctBy { it.chapterNumber to it.chapterTitle }
                .let { refs ->
                    val realChapters = refs.filter { it.chapterNumber != null }.toList()
                    realChapters.ifEmpty { refs.toList() }
                }
            preferredFirst.copy(foundInChapters = chapterRefs)
        }
        sourcesScanned += 61

        // 5. Downloaded PDFs + 60 Book Chapters Metadata
        val chapters = BookMeaningsDataLoader.chapters
        val downloadedCount = chapters.count { BookMeaningsDataLoader.isPdfDownloaded(context, it.chapterNumber) }
        onProgress(
            if (downloadedCount > 0) "Deep-scanning $downloadedCount downloaded book PDFs & 60 chapter indexes..."
            else "Scanning 60 book PDF chapter indexes..."
        )
        val pdfHits = mutableListOf<BookPdfSearchHit>()
        for (ch in chapters) {
            val isDownloaded = BookMeaningsDataLoader.isPdfDownloaded(context, ch.chapterNumber)
            val titleMatched = matchesDeep(
                qLower, tokens,
                "Chapter ${ch.chapterNumber}", ch.koreanTitle, ch.englishTitle, ch.nepaliTitle, ch.pdfFileName
            )
            var foundInsidePdf = false
            if (isDownloaded) {
                val pdfFile = BookMeaningsDataLoader.getLocalPdfFile(context, ch.chapterNumber)
                val pages = PdfTextExtractor.extractPages(pdfFile)
                var pageMatchCount = 0
                for (page in pages) {
                    if (matchesDeep(qLower, tokens, page.text)) {
                        foundInsidePdf = true
                        pdfHits.add(
                            BookPdfSearchHit(
                                chapter = ch,
                                isDownloaded = true,
                                pageNumber = page.pageNumber,
                                snippet = extractSnippet(page.text, qLower, tokens),
                                matchedInTitleOnly = false
                            )
                        )
                        pageMatchCount++
                        if (pageMatchCount >= 4) break
                    }
                }
            }
            if (!foundInsidePdf && titleMatched) {
                pdfHits.add(
                    BookPdfSearchHit(
                        chapter = ch,
                        isDownloaded = isDownloaded,
                        pageNumber = null,
                        snippet = "${ch.nepaliTitle} • ${ch.englishTitle}",
                        matchedInTitleOnly = true
                    )
                )
            }
        }
        sourcesScanned += downloadedCount.coerceAtLeast(1)

        // 6. All Phrase JSON files (56 unlocked phrase JSON files)
        onProgress("Deep-scanning all phrase JSON files...")
        val allPhrases = getAllPhrasesWithCategories(context)
        val phraseMatches = allPhrases.filter { hit ->
            match(hit.phrase.korean, hit.phrase.english, hit.categoryTitle)
        }
        sourcesScanned += PhrasesDataLoader.getCategories(context).count { !it.isBadWords }

        // 7. Irregular Verbs (conjugations, exceptions, rules & notes)
        onProgress("Scanning irregular verb conjugations, exceptions & rules...")
        val irregularMatches = mutableListOf<IrregularSearchHit>()
        for (cat in IrregularVerbsData.CATEGORIES) {
            var matchedChild = false
            for (v in cat.verbs) {
                if (match(v.base, v.meaning, v.formal, v.informal, v.cause, v.past, v.future)) {
                    irregularMatches.add(IrregularSearchHit(category = cat, verb = v))
                    matchedChild = true
                }
            }
            for (ex in cat.exceptions) {
                if (match(ex.base, ex.meaning, ex.informal, ex.note)) {
                    irregularMatches.add(IrregularSearchHit(category = cat, exception = ex))
                    matchedChild = true
                }
            }
            val ruleTextMatched = match(
                cat.koreanTitle, cat.nepaliTitle, cat.summaryRule, cat.shortExample, cat.fullRuleNepali,
                cat.whenChanges.joinToString(" "), cat.whenNotChanges.joinToString(" "),
                cat.steps.joinToString(" "), cat.examplesExplained.joinToString(" "),
                cat.notes.joinToString(" ")
            )
            if (ruleTextMatched && !matchedChild) {
                irregularMatches.add(
                    IrregularSearchHit(
                        category = cat,
                        ruleNoteMatch = cat.summaryRule
                    )
                )
            }
        }
        sourcesScanned++

        // 8. Korean Counters (53 counters + quick map rules)
        onProgress("Scanning Korean counters, forms, notes & batchim rules...")
        val counterMatches = mutableListOf<CounterSearchHit>()
        for (c in CountersData.allCounters) {
            val exampleText = c.examples.joinToString(" ") { "${it.first} ${it.second}" }
            if (match(
                    c.unit, c.title, c.category, c.ruleDescription,
                    c.forms.joinToString(" "), exampleText, c.specialNote
                )
            ) {
                counterMatches.add(CounterSearchHit(item = c))
            }
        }
        for (qm in CountersData.quickMapRules) {
            if (match(qm.first, qm.second)) {
                counterMatches.add(CounterSearchHit(quickMapPair = qm))
            }
        }
        sourcesScanned++

        // 9. Batchim & Pronunciation Rules & Example Words
        val batchimMatches = mutableListOf<BatchimSearchHit>()
        for (rule in BatchimData.rules) {
            var matchedWordInRule = false
            for (group in rule.consonantGroups) {
                for (word in group.words) {
                    if (match(word.korean, word.pronounced, word.english, word.nepali, word.note, group.consonant, group.nepaliSound)) {
                        batchimMatches.add(
                            BatchimSearchHit(
                                rule = rule,
                                groupConsonant = "${group.consonant} (${group.nepaliSound})",
                                word = word
                            )
                        )
                        matchedWordInRule = true
                    }
                }
            }
            val ruleMetaMatched = match(
                rule.koreanBadge, rule.title, rule.nepaliTitle, rule.summary, rule.formula,
                rule.fullExplanation, rule.englishExplanation, rule.notes,
                rule.soundMappings.joinToString(" ") { "${it.first} ${it.second}" }
            )
            if (ruleMetaMatched && !matchedWordInRule) {
                batchimMatches.add(
                    BatchimSearchHit(
                        rule = rule,
                        ruleSnippet = rule.summary
                    )
                )
            }
        }
        sourcesScanned++

        // 10. Basic Meanings (Days, Numbers, Months, Dates, Time)
        onProgress("Scanning numbers, days, months, dates, time & Hangul charts...")
        val basicMeaningMatches = BasicMeaningsData.allSearchEntries
            .filter { entry ->
                match(entry.sectionTitle, entry.korean, entry.english, entry.nepali, entry.categoryId)
            }
            .map { BasicMeaningSearchHit(it) }
        sourcesScanned++

        // 11. Hangul Alphabets (19 consonants + 21 vowels + 399 syllable combinations)
        val hangulMatches = mutableListOf<HangulSearchHit>()
        for (c in HangulAlphabetData.CONSONANTS) {
            if (matchesDeep(
                    qLower, tokens,
                    c.char, c.soundEnglish, c.soundNepali, c.pronunciationSyllable, c.nameKorean, c.nameEnglish
                )
            ) {
                hangulMatches.add(HangulSearchHit(consonant = c))
            }
        }
        for (v in HangulAlphabetData.ALL_VOWELS) {
            if (matchesDeep(qLower, tokens, v.char, v.soundEnglish, v.soundNepali, v.formation)) {
                hangulMatches.add(HangulSearchHit(vowel = v))
            }
        }
        for (combo in HangulAlphabetData.ALL_COMBINATIONS) {
            if (matchesDeep(
                    qLower, tokens,
                    combo.syllable, combo.consonantChar, combo.vowelChar,
                    combo.englishPronunciation, combo.nepaliPronunciation, combo.formation
                )
            ) {
                hangulMatches.add(HangulSearchHit(combination = combo))
            }
        }
        sourcesScanned++

        // 12. Confusing Grammar Guide Parts
        onProgress("Scanning confusing grammar guide...")
        val confusingMatches = mutableListOf<ConfusingGrammarSearchHit>()
        val confusingGuide = ConfusingGrammarLoader.loadGuide(context)
        for (ch in confusingGuide.chapters) {
            if (match(ch.title, ch.badge, ch.preview, ch.rawText)) {
                val snippet = extractSnippet(ch.rawText, qLower, tokens)
                confusingMatches.add(ConfusingGrammarSearchHit(chapter = ch, snippet = snippet))
            }
        }
        sourcesScanned++

        // 13. Korean Tense Guide Chapters
        onProgress("Scanning Korean tense chapters...")
        val tenseMatches = mutableListOf<TenseChapterSearchHit>()
        val tenseGuide = TenseDataLoader.loadGuide(context)
        for (ch in tenseGuide.chapters) {
            if (match(ch.title, ch.badge, ch.preview, ch.rawText)) {
                val snippet = extractSnippet(ch.rawText, qLower, tokens)
                tenseMatches.add(TenseChapterSearchHit(chapter = ch, snippet = snippet))
            }
        }
        sourcesScanned++

        // 13b. How to Ask Questions Guide Parts
        onProgress("Scanning How to Ask Questions guide...")
        val questionMatches = mutableListOf<QuestionChapterSearchHit>()
        val questionsGuide = QuestionsGuideLoader.loadGuide(context)
        for (ch in questionsGuide.chapters) {
            if (match(ch.title, ch.badge, ch.preview, ch.rawText)) {
                val snippet = extractSnippet(ch.rawText, qLower, tokens)
                questionMatches.add(QuestionChapterSearchHit(chapter = ch, snippet = snippet))
            }
        }
        sourcesScanned++

        // 13c. Korean Particles (조사) Guide Parts
        onProgress("Scanning Korean particles guide...")
        val particleMatches = mutableListOf<ParticleChapterSearchHit>()
        val particlesGuide = ParticlesGuideLoader.loadGuide(context)
        for (ch in particlesGuide.chapters) {
            if (match(ch.title, ch.badge, ch.preview, ch.rawText)) {
                val snippet = extractSnippet(ch.rawText, qLower, tokens)
                particleMatches.add(ParticleChapterSearchHit(chapter = ch, snippet = snippet))
            }
        }
        sourcesScanned++

        // 13d. Negation & Polite Refusals Guide Parts
        onProgress("Scanning negation & polite refusals guide...")
        val negationMatches = mutableListOf<NegationChapterSearchHit>()
        val negationGuide = NegationGuideLoader.loadGuide(context)
        for (ch in negationGuide.chapters) {
            if (match(ch.title, ch.badge, ch.preview, ch.rawText)) {
                val snippet = extractSnippet(ch.rawText, qLower, tokens)
                negationMatches.add(NegationChapterSearchHit(chapter = ch, snippet = snippet))
            }
        }
        sourcesScanned++

        // 13e. Korean Special Honorific Vocabulary Guide
        onProgress("Scanning special honorifics guide...")
        val honorificMatches = mutableListOf<HonorificChapterSearchHit>()
        val honorificsGuide = HonorificsGuideLoader.loadGuide(context)
        for (ch in honorificsGuide.chapters) {
            if (match(ch.title, ch.badge, ch.preview, ch.rawText)) {
                val snippet = extractSnippet(ch.rawText, qLower, tokens)
                honorificMatches.add(HonorificChapterSearchHit(chapter = ch, snippet = snippet))
            }
        }
        sourcesScanned++

        // 13f. Korean Spoken Expressions (Fillers, Reactions, Softeners, Endings)
        onProgress("Scanning fillers & spoken expressions...")
        val spokenFillersMatches = mutableListOf<SpokenFillersSearchHit>()
        for (item in SpokenFillersGuideLoader.loadItems(context)) {
            if (match(item.expression, item.category, item.nepali, item.english, item.searchableText)) {
                spokenFillersMatches.add(SpokenFillersSearchHit(item = item))
            }
        }
        sourcesScanned++

        // 13g. Korean Mimetic Words & Body Idioms Guide (item-level direct jump)
        onProgress("Scanning mimetic words & body idioms...")
        val mimeticIdiomsMatches = mutableListOf<MimeticIdiomsChapterSearchHit>()
        for (item in MimeticIdiomsGuideLoader.loadItems(context)) {
            val exText = item.examples.joinToString(" ") { "${it.korean} ${it.english} ${it.nepali}" }
            if (match(item.expression, item.category, item.english, item.nepali, item.situation, exText)) {
                mimeticIdiomsMatches.add(MimeticIdiomsChapterSearchHit(item = item))
            }
        }
        sourcesScanned++

        // 13h. Indirect / Reported Speech Guide (32 parts)
        onProgress("Scanning indirect speech guide...")
        val indirectSpeechMatches = mutableListOf<IndirectSpeechSearchHit>()
        val indirectSpeechGuide = IndirectSpeechGuideLoader.loadGuide(context)
        for (ch in indirectSpeechGuide.chapters) {
            if (match(ch.title, ch.badge, ch.preview, ch.rawText)) {
                val snippet = extractSnippet(ch.rawText, qLower, tokens)
                indirectSpeechMatches.add(IndirectSpeechSearchHit(chapter = ch, snippet = snippet))
            }
        }
        sourcesScanned++

        // 13h1b. Nuance & Emotion Endings Guide (11 parts)
        onProgress("Scanning nuance & emotion endings guide...")
        val nuanceEndingsMatches = mutableListOf<NuanceEndingsSearchHit>()
        val nuanceEndingsGuide = NuanceEndingsGuideLoader.loadGuide(context)
        for (ch in nuanceEndingsGuide.chapters) {
            if (match(ch.title, ch.badge, ch.preview, ch.rawText)) {
                val snippet = extractSnippet(ch.rawText, qLower, tokens)
                nuanceEndingsMatches.add(NuanceEndingsSearchHit(chapter = ch, snippet = snippet))
            }
        }
        sourcesScanned++

        // 13h1c. Auxiliary Verbs Guide (20 parts)
        onProgress("Scanning auxiliary verbs guide...")
        val auxiliaryVerbsMatches = mutableListOf<AuxiliaryVerbsSearchHit>()
        val auxiliaryVerbsGuide = AuxiliaryVerbsGuideLoader.loadGuide(context)
        for (ch in auxiliaryVerbsGuide.chapters) {
            if (match(ch.title, ch.badge, ch.preview, ch.rawText)) {
                val snippet = extractSnippet(ch.rawText, qLower, tokens)
                auxiliaryVerbsMatches.add(AuxiliaryVerbsSearchHit(chapter = ch, snippet = snippet))
            }
        }
        sourcesScanned++

        // 13h2. Korean Address Terms & Hierarchy Guide (17 parts)
        onProgress("Scanning address terms & hierarchy guide...")
        val addressTermsMatches = mutableListOf<AddressTermsSearchHit>()
        val addressTermsGuide = AddressTermsGuideLoader.loadGuide(context)
        for (ch in addressTermsGuide.chapters) {
            if (match(ch.title, ch.badge, ch.preview, ch.rawText)) {
                val snippet = extractSnippet(ch.rawText, qLower, tokens)
                addressTermsMatches.add(AddressTermsSearchHit(chapter = ch, snippet = snippet))
            }
        }
        sourcesScanned++

        // 13i. Passive & Causative Verbs (68 entries)
        onProgress("Scanning passive & causative verbs...")
        val passiveCausativeMatches = mutableListOf<PassiveCausativeSearchHit>()
        for (item in PassiveCausativeGuideLoader.loadItems(context)) {
            val exText = item.examples.joinToString(" ") { "${it.korean} ${it.english} ${it.nepali}" }
            if (match(item.displayTitle, item.type, item.baseVerb, item.derivedVerb, item.baseNepali, item.baseEnglish, item.derivedNepali, item.derivedEnglish, exText)) {
                passiveCausativeMatches.add(PassiveCausativeSearchHit(item = item))
            }
        }
        sourcesScanned++

        // 13k. Real-Life Survival Guides (14 guides, 1,124 phrases)
        onProgress("Scanning real-life survival guides...")
        val survivalMatches = mutableListOf<SurvivalGuideSearchHit>()
        for (cat in SurvivalGuidesRepository.loadCategories(context)) {
            for (scen in cat.scenarios) {
                for (phrase in scen.items) {
                    if (match(phrase.korean, phrase.nepali, phrase.english, phrase.tip, scen.title, cat.title, cat.badge)) {
                        survivalMatches.add(
                            SurvivalGuideSearchHit(
                                category = cat,
                                scenarioTitle = scen.title,
                                phrase = phrase
                            )
                        )
                    }
                }
            }
        }
        sourcesScanned++

        // 13l. Korean Texting Shorthand Dictionary (150 entries)
        onProgress("Scanning texting shorthand...")
        val textingShorthandMatches = mutableListOf<TextingShorthandSearchHit>()
        for (entry in TextingShorthandRepository.loadEntries(context)) {
            val exText = entry.examples.joinToString(" ") { "${it.korean} ${it.english}" }
            if (match(entry.shorthand, entry.fullForm, entry.english, entry.nepali, entry.note, exText)) {
                textingShorthandMatches.add(TextingShorthandSearchHit(entry = entry))
            }
        }
        sourcesScanned++

        // 13m. Korean Proverbs & Idioms (150 entries)
        onProgress("Scanning Korean proverbs & idioms...")
        val proverbMatches = mutableListOf<ProverbSearchHit>()
        for (entry in ProverbsRepository.loadEntries(context)) {
            val exText = entry.examples.joinToString(" ") { "${it.korean} ${it.english} ${it.nepali}" }
            if (match(entry.korean, entry.literalMeaning, entry.nepaliMeaning, entry.nepaliMessage, entry.englishMeaning, entry.category.label, exText)) {
                proverbMatches.add(ProverbSearchHit(entry = entry))
            }
        }
        sourcesScanned++

        // 14 & 15. Adverbs & Sentence Connectors
        onProgress("Scanning adverbs and sentence connectors...")
        val adverbMatches = WordStudyLoader.loadAdverbs(context)
            .filter { entry ->
                match(
                    entry.korean, entry.nepaliMeaning, entry.explanationNepali,
                    entry.examples.joinToString(" ") { "${it.korean} ${it.nepali}" }
                )
            }
            .map { StudyWordSearchHit(entry = it, isConnector = false) }
        sourcesScanned++

        val connectorMatches = WordStudyLoader.loadConnectors(context)
            .filter { entry ->
                match(
                    entry.korean, entry.nepaliMeaning, entry.explanationNepali,
                    entry.examples.joinToString(" ") { "${it.korean} ${it.nepali}" }
                )
            }
            .map { StudyWordSearchHit(entry = it, isConnector = true) }
        sourcesScanned++

        // 16. Speech Levels
        onProgress("Scanning speech levels, shortened words, hanja & collocations...")
        val speechLevelMatches = mutableListOf<SpeechLevelSearchHit>()
        for (sec in OthersContentLoader.loadSpeechLevels(context)) {
            var matchedItem = false
            sec.items.forEachIndexed { idx, item ->
                val exText = item.examples.joinToString(" ") { "${it.korean} ${it.nepali}" }
                if (match(item.label, item.form, item.situation, item.nepali, item.exampleKorean, item.exampleNepali, exText)) {
                    speechLevelMatches.add(SpeechLevelSearchHit(section = sec, itemIndex = idx, item = item))
                    matchedItem = true
                }
            }
            if (!matchedItem && match(sec.title, sec.nepaliTitle, sec.ruleNepali)) {
                speechLevelMatches.add(SpeechLevelSearchHit(section = sec, itemIndex = 0, item = sec.items.firstOrNull()))
            }
        }
        sourcesScanned++

        // 17. Shortened Words
        val shortenedMatches = mutableListOf<ShortenedWordSearchHit>()
        for (cat in OthersContentLoader.loadShortenedWords(context)) {
            var matchedItem = false
            cat.items.forEachIndexed { idx, item ->
                val exText = item.examples.joinToString(" ") { "${it.korean} ${it.nepali}" }
                if (match(item.fullForm, item.shortForm, item.nepali, item.exampleKorean, item.exampleNepali, exText)) {
                    shortenedMatches.add(ShortenedWordSearchHit(category = cat, itemIndex = idx, item = item))
                    matchedItem = true
                }
            }
            if (!matchedItem && match(cat.title, cat.nepaliTitle)) {
                shortenedMatches.add(ShortenedWordSearchHit(category = cat, itemIndex = 0, item = cat.items.firstOrNull()))
            }
        }
        sourcesScanned++

        // 18. Hanja Roots
        val hanjaMatches = mutableListOf<HanjaRootSearchHit>()
        for (root in OthersContentLoader.loadHanjaRoots(context)) {
            var matchedDerived = false
            for (dw in root.words) {
                if (match(dw.korean, dw.nepali)) {
                    hanjaMatches.add(HanjaRootSearchHit(root = root, matchedWord = dw))
                    matchedDerived = true
                }
            }
            if (!matchedDerived && match(root.syllable, root.hanja, root.meaningNepali, root.meaningEnglish)) {
                hanjaMatches.add(HanjaRootSearchHit(root = root, matchedWord = null))
            }
        }
        sourcesScanned++

        // 19. Verb Collocations
        val collocationMatches = mutableListOf<CollocationSearchHit>()
        for (grp in OthersContentLoader.loadCollocations(context)) {
            var matchedItem = false
            grp.items.forEachIndexed { idx, item ->
                val exText = item.examples.joinToString(" ") { "${it.korean} ${it.nepali}" }
                if (match(item.phrase, item.nepali, item.english, item.exampleKorean, item.exampleNepali, exText, grp.verb)) {
                    collocationMatches.add(CollocationSearchHit(group = grp, itemIndex = idx, item = item))
                    matchedItem = true
                }
            }
            if (!matchedItem && match(grp.verb, grp.nepaliTitle)) {
                collocationMatches.add(CollocationSearchHit(group = grp, itemIndex = 0, item = grp.items.firstOrNull()))
            }
        }
        sourcesScanned++

        // 20. Spacing Rules
        onProgress("Scanning spacing rules, noun modifying, demonstratives & loanwords...")
        val spacingMatches = mutableListOf<SpacingRuleSearchHit>()
        OthersContentLoader.loadSpacingRules(context).forEachIndexed { idx, rule ->
            val pairText = rule.pairs.joinToString(" ") { "${it.wrong} ${it.right} ${it.nepali}" }
            val exText = rule.examples.joinToString(" ") { "${it.korean} ${it.nepali}" }
            val combined = "${rule.title} ${rule.ruleNepali} $pairText $exText"
            if (match(rule.title, rule.ruleNepali, pairText, exText)) {
                val firstPair = rule.pairs.firstOrNull { match(it.wrong, it.right, it.nepali) }
                val snippet = firstPair?.let { "${it.right} (${it.nepali})" }
                    ?: extractSnippet(combined, qLower, tokens)
                spacingMatches.add(SpacingRuleSearchHit(ruleIndex = idx, rule = rule, snippet = snippet))
            }
        }
        sourcesScanned++

        // 21. Noun Modifying
        val nounModMatches = mutableListOf<NounModifyingSearchHit>()
        OthersContentLoader.loadNounModifying(context).forEachIndexed { idx, pat ->
            val trText = pat.transforms.joinToString(" ") { "${it.base} ${it.modified} ${it.nepali}" }
            val exText = pat.examples.joinToString(" ") { "${it.korean} ${it.nepali}" }
            if (match(pat.title, pat.subtitle, pat.ruleNepali, trText, exText)) {
                val matchedTr = pat.transforms.firstOrNull { match(it.base, it.modified, it.nepali) }
                val snippet = matchedTr?.let { "${it.base} → ${it.modified} (${it.nepali})" }
                    ?: pat.ruleNepali
                nounModMatches.add(NounModifyingSearchHit(patternIndex = idx, pattern = pat, snippet = snippet))
            }
        }
        sourcesScanned++

        // 22. Demonstratives & Questions
        val demonstrativeMatches = mutableListOf<DemonstrativeSearchHit>()
        OthersContentLoader.loadDemonstrativesQuestions(context).forEachIndexed { idx, grp ->
            var matchedItem = false
            for (item in grp.items) {
                if (match(item.korean, item.nepali, item.exampleKorean, item.exampleNepali)) {
                    demonstrativeMatches.add(DemonstrativeSearchHit(groupIndex = idx, group = grp, item = item))
                    matchedItem = true
                }
            }
            if (!matchedItem && match(grp.title, grp.ruleNepali)) {
                demonstrativeMatches.add(DemonstrativeSearchHit(groupIndex = idx, group = grp, item = grp.items.firstOrNull()))
            }
        }
        sourcesScanned++

        // 23. Loanwords & Konglish
        val loanwordMatches = mutableListOf<LoanwordSearchHit>()
        OthersContentLoader.loadLoanwords(context).forEachIndexed { catIdx, cat ->
            for (item in cat.items) {
                if (match(item.korean, item.origin, item.nepali, item.exampleKorean, item.exampleNepali, cat.title)) {
                    loanwordMatches.add(LoanwordSearchHit(categoryIndex = catIdx, category = cat, item = item))
                }
            }
        }
        sourcesScanned++

        // 24. Sentence Building Exercises
        onProgress("Scanning sentence building, dialogues & grammar quiz...")
        val sentenceBuildingMatches = mutableListOf<SentenceBuildingSearchHit>()
        OthersContentLoader.loadSentenceBuilding(context).forEachIndexed { idx, ex ->
            if (match(ex.answer, ex.nepaliPrompt, ex.hint, ex.level, ex.tokens.joinToString(" "))) {
                sentenceBuildingMatches.add(SentenceBuildingSearchHit(indexAll = idx, exercise = ex))
            }
        }
        sourcesScanned++

        // 25. Dialogues & Passages
        val dialogueMatches = mutableListOf<DialogueSearchHit>()
        for (entry in OthersContentLoader.loadDialoguesPassages(context)) {
            val lineText = entry.lines.joinToString(" ") { "${it.speaker} ${it.korean} ${it.nepali}" }
            val vocabText = entry.keyVocab.joinToString(" ") { "${it.korean} ${it.nepali}" }
            val qText = entry.questions.joinToString(" ") { "${it.questionNepali} ${it.options.joinToString(" ")}" }
            if (match(entry.title, entry.titleNepali, entry.level, entry.type, lineText, vocabText, qText)) {
                val matchedLine = entry.lines.firstOrNull { match(it.korean, it.nepali) }
                val snippet = matchedLine?.let { "${it.korean} — ${it.nepali}" }
                    ?: entry.titleNepali
                dialogueMatches.add(DialogueSearchHit(entry = entry, snippet = snippet))
            }
        }
        sourcesScanned++

        // 26. Grammar Quiz Questions
        val quizMatches = mutableListOf<GrammarQuizSearchHit>()
        GrammarQuizRepository.loadQuestions(context).forEachIndexed { idx, qItem ->
            if (match(
                    qItem.pattern, qItem.category, qItem.mode, qItem.questionKorean,
                    qItem.questionNepali, qItem.explanationNepali, qItem.options.joinToString(" ")
                )
            ) {
                quizMatches.add(GrammarQuizSearchHit(questionIndex = idx, question = qItem))
            }
        }
        sourcesScanned++

        // 27. Active Ear-Training & Minimal Pairs (1,170 words & listening examples)
        onProgress("Scanning ear-training minimal pairs...")
        val earTrainingMatches = mutableListOf<EarTrainingSearchHit>()
        for (group in EarTrainingRepository.loadGroups(context)) {
            var matchedAnyItem = false
            for (item in group.items) {
                if (match(
                        item.korean, item.spoken, item.roman, item.english, item.nepali,
                        item.exampleKo, item.exampleEn, item.exampleNe, group.title, group.contrastLabel
                    )
                ) {
                    earTrainingMatches.add(EarTrainingSearchHit(group = group, matchedItem = item))
                    matchedAnyItem = true
                }
            }
            if (!matchedAnyItem && match(group.title, group.contrastLabel, group.tipEnglish, group.tipNepali)) {
                earTrainingMatches.add(EarTrainingSearchHit(group = group, matchedItem = group.items.first()))
            }
        }
        sourcesScanned++

        // 28. Safety Signs & Symbols (268 ISO/KOSHA/Traffic/Public/Care symbols)
        onProgress("Scanning safety signs & symbols...")
        val safetySignMatches = SafetySignsRepository.getAllSigns()
            .filter { sign ->
                match(
                    sign.id,
                    sign.shortKo,
                    sign.shortEn,
                    sign.shortNe,
                    sign.descKo,
                    sign.descEn,
                    sign.descNe,
                    sign.badgeText,
                    sign.category.label,
                    sign.category.koreanLabel,
                    sign.category.nepaliLabel
                )
            }
            .map { SafetySignSearchHit(sign = it) }
        sourcesScanned++

        // 29. Real-Life Korean Labels & Slips (medicine packets, pay stubs, bills, bank forms)
        onProgress("Scanning real-life labels & slips...")
        val realLifeLabelMatches = RealLifeLabelsRepository.getAllDocuments()
            .mapNotNull { doc ->
                val matchedLine = doc.lines.firstOrNull { line ->
                    match(
                        line.code,
                        line.korean,
                        line.sampleValue,
                        line.english,
                        line.nepali,
                        line.noteEn,
                        line.noteNe
                    )
                }
                val docMatched = match(
                    doc.id,
                    doc.titleKo,
                    doc.titleEn,
                    doc.titleNe,
                    doc.summaryKo,
                    doc.summaryEn,
                    doc.summaryNe,
                    doc.sampleHeader,
                    doc.category.label,
                    doc.category.koreanLabel
                )
                if (matchedLine != null || docMatched) {
                    RealLifeLabelSearchHit(
                        document = doc,
                        matchedLine = matchedLine ?: doc.lines.firstOrNull()
                    )
                } else {
                    null
                }
            }
        sourcesScanned++

        // 30. Korean Helplines & Emergency Scripts
        onProgress("Scanning Korean helplines & emergency scripts...")
        val helplineMatches = HelplinesRepository.getAllEntries()
            .mapNotNull { entry ->
                val matchedScript = entry.scripts.firstOrNull { script ->
                    match(
                        script.situationKo,
                        script.situationEn,
                        script.situationNe,
                        script.scriptKo,
                        script.scriptRoman,
                        script.scriptEn,
                        script.scriptNe
                    )
                }
                val entryMatched = match(
                    entry.id,
                    entry.number,
                    entry.titleKo,
                    entry.titleEn,
                    entry.titleNe,
                    entry.descKo,
                    entry.descEn,
                    entry.descNe,
                    entry.languages,
                    entry.category.label,
                    entry.category.koreanLabel
                )
                if (matchedScript != null || entryMatched) {
                    HelplineSearchHit(
                        entry = entry,
                        matchedScript = matchedScript ?: entry.scripts.firstOrNull()
                    )
                } else {
                    null
                }
            }
        sourcesScanned++

        // 31. Verb Transformer (20 verbs x 10 conjugated forms & Nepali notes)
        onProgress("Scanning verb transformer conjugations...")
        val endingSearchOrder = listOf(
            VerbEndingType.PRESENT,
            VerbEndingType.PAST,
            VerbEndingType.FUTURE,
            VerbEndingType.WANT,
            VerbEndingType.PLEASE,
            VerbEndingType.DONT,
            VerbEndingType.CAN,
            VerbEndingType.CANT,
            VerbEndingType.SHALL_WE,
            VerbEndingType.BASE
        )
        val verbTransformerMatches = mutableListOf<VerbTransformerSearchHit>()
        VerbTransformerRepository.verbs.forEachIndexed { verbIdx, verb ->
            var matchedPair: Pair<VerbEndingType, VerbFormDisplay>? = null
            for (ending in endingSearchOrder) {
                val form = verb.formFor(ending)
                if (match(
                        form.fullForm, form.nepali, form.exampleKo, form.exampleNe,
                        form.grammarNoteNe, ending.shortLabelNe, ending.pattern, ending.descNe
                    )
                ) {
                    matchedPair = ending to form
                    break
                }
            }
            if (matchedPair == null && match(
                    verb.dictionary, verb.stem, verb.baseMeaningNe,
                    verb.contextObjectKo, verb.contextObjectNe, verb.specialNoteNe
                )
            ) {
                matchedPair = VerbEndingType.PRESENT to verb.formFor(VerbEndingType.PRESENT)
            }
            if (matchedPair != null) {
                verbTransformerMatches.add(
                    VerbTransformerSearchHit(
                        verbIndex = verbIdx,
                        verb = verb,
                        matchedEnding = matchedPair.first,
                        matchedForm = matchedPair.second
                    )
                )
            }
        }
        sourcesScanned++

        // 32. Pronouns & Subject Drop (25-chapter Nepali guide)
        onProgress("Scanning pronouns & subject drop chapters...")
        val pronounUsageMatches = mutableListOf<PronounUsageSearchHit>()
        PronounUsageRepository.chapters.forEachIndexed { chIdx, chapter ->
            val segmentTexts = buildList {
                add(chapter.titleNe)
                add(chapter.subtitleNe)
                for (block in chapter.blocks) {
                    when (block) {
                        is PronounContentBlock.Paragraph -> add(block.text)
                        is PronounContentBlock.SubHeading -> add(block.text)
                        is PronounContentBlock.HighlightNote -> {
                            add(block.title)
                            add(block.text)
                        }
                        is PronounContentBlock.ExamplePair -> {
                            if (block.label.isNotBlank()) add(block.label)
                            add("${block.korean} — ${block.nepali}")
                        }
                        is PronounContentBlock.DialogueTurn -> {
                            add("${block.speaker}: ${block.korean} — ${block.nepali}")
                        }
                        is PronounContentBlock.TableBlock -> {
                            add(block.headers.joinToString(" · "))
                            for (row in block.rows) {
                                add(row.joinToString(" · "))
                            }
                        }
                    }
                }
            }
            if (segmentTexts.any { match(it) }) {
                val matchedSegment = segmentTexts.drop(1).firstOrNull { match(it) }
                    ?: segmentTexts.firstOrNull().orEmpty()
                val snippet = extractSnippet(matchedSegment, qLower, tokens)
                pronounUsageMatches.add(
                    PronounUsageSearchHit(
                        chapterIndex = chIdx,
                        chapter = chapter,
                        snippet = snippet
                    )
                )
            }
        }
        sourcesScanned++

        // 33. Listening Practice Conversations (60 lessons x pages 4 & 7)
        onProgress("Scanning listening practice conversations...")
        val chaptersByNumber = chapters.associateBy { it.chapterNumber }
        val listeningConvMatches = mutableListOf<ListeningConversationSearchHit>()
        val allListeningConvs = ListeningConversationRepository.getAllConversations(context)
        for (chNum in allListeningConvs.keys.sorted()) {
            val pageMap = allListeningConvs[chNum] ?: continue
            val bookChapter = chaptersByNumber[chNum]
            val lessonTitle = bookChapter?.let { "Lesson $chNum: ${it.koreanTitle}" } ?: "Lesson $chNum"
            for (spec in ListeningPracticeRepository.pageSpecs) {
                val lines = pageMap[spec.pageNumber] ?: continue
                val matchedLine = lines.firstOrNull { line ->
                    match(line.speaker, line.korean, line.english)
                }
                val metaMatched = match(
                    lessonTitle,
                    "Chapter $chNum",
                    spec.koreanLabel,
                    bookChapter?.englishTitle.orEmpty(),
                    bookChapter?.nepaliTitle.orEmpty()
                )
                if (matchedLine != null || metaMatched) {
                    listeningConvMatches.add(
                        ListeningConversationSearchHit(
                            chapterNumber = chNum,
                            pageNumber = spec.pageNumber,
                            lessonTitle = lessonTitle,
                            pageLabel = spec.koreanLabel,
                            matchedLine = matchedLine ?: lines.firstOrNull(),
                            totalLines = lines.size
                        )
                    )
                }
            }
        }
        sourcesScanned++

        // 34. Voice Shadowing Passages (2,600+ passages)
        onProgress("Scanning voice shadowing passages...")
        val voiceShadowingMatches = mutableListOf<VoiceShadowingSearchHit>()
        for (passage in ShadowingPassagesRepository.getAllPassages()) {
            val country = passage.countryTag.orEmpty()
            if (match(
                    passage.title,
                    country,
                    passage.category.label,
                    passage.category.koreanLabel,
                    passage.korean,
                    passage.english,
                    passage.nepali
                )
            ) {
                val snippetSource = when {
                    match(passage.korean) -> passage.korean
                    match(passage.nepali) -> passage.nepali
                    match(passage.english) -> passage.english
                    else -> passage.korean
                }
                voiceShadowingMatches.add(
                    VoiceShadowingSearchHit(
                        passage = passage,
                        snippet = extractSnippet(snippetSource, qLower, tokens)
                    )
                )
            }
        }
        sourcesScanned++

        DeepSearchResults(
            query = q,
            vocabularyWords = vocabMatches,
            everydayWords = everydayMatches,
            bookWords = bookWordMatches,
            bookPdfs = pdfHits,
            grammarItems = grammarMatches,
            phrases = phraseMatches,
            irregularVerbs = irregularMatches,
            counters = counterMatches,
            batchim = batchimMatches,
            antonyms = antonymMatches,
            synonyms = synonymMatches,
            homonyms = homonymMatches,
            multiMeanings = multiMeaningMatches,
            extendedVerbs = extVerbMatches,
            basicMeanings = basicMeaningMatches,
            hangul = hangulMatches,
            confusingGrammar = confusingMatches,
            tenseChapters = tenseMatches,
            questionChapters = questionMatches,
            particleChapters = particleMatches,
            negationChapters = negationMatches,
            honorificChapters = honorificMatches,
            spokenFillersChapters = spokenFillersMatches,
            mimeticIdiomsChapters = mimeticIdiomsMatches,
            indirectSpeechChapters = indirectSpeechMatches,
            nuanceEndingsChapters = nuanceEndingsMatches,
            auxiliaryVerbsChapters = auxiliaryVerbsMatches,
            addressTermsChapters = addressTermsMatches,
            passiveCausativeItems = passiveCausativeMatches,
            survivalGuides = survivalMatches,
            textingShorthand = textingShorthandMatches,
            proverbs = proverbMatches,
            adverbs = adverbMatches,
            connectors = connectorMatches,
            speechLevels = speechLevelMatches,
            shortenedWords = shortenedMatches,
            hanjaRoots = hanjaMatches,
            collocations = collocationMatches,
            spacingRules = spacingMatches,
            nounModifying = nounModMatches,
            demonstratives = demonstrativeMatches,
            loanwords = loanwordMatches,
            sentenceBuilding = sentenceBuildingMatches,
            dialoguesPassages = dialogueMatches,
            grammarQuiz = quizMatches,
            earTraining = earTrainingMatches,
            safetySigns = safetySignMatches,
            realLifeLabels = realLifeLabelMatches,
            helplines = helplineMatches,
            verbTransformer = verbTransformerMatches,
            pronounUsage = pronounUsageMatches,
            listeningConversations = listeningConvMatches,
            voiceShadowing = voiceShadowingMatches,
            scannedSourcesCount = sourcesScanned
        )
    }
}
