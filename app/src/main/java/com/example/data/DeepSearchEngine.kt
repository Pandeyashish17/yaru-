package com.example.data

import android.content.Context
import com.example.data.DeepSearchIndex.WHITESPACE_REGEX
import com.example.data.DeepSearchIndex.allTokensPresent
import com.example.data.DeepSearchIndex.buildIndexedEntry
import com.example.data.DeepSearchIndex.extractExactSentence
import com.example.data.DeepSearchIndex.fieldMatchesLower
import com.example.data.DeepSearchIndex.findHiddenMatchSnippet
import com.example.data.DeepSearchIndex.scoreAndUnwrap
import com.example.data.DeepSearchIndex.scoreEntry
import com.example.data.DeepSearchIndex.unwrapSorted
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
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import org.json.JSONArray
import java.util.concurrent.ConcurrentHashMap

data class BookChapterRef(
    val chapterNumber: Int?,
    val chapterTitle: String
)

data class BookWordSearchHit(
    val word: BookWord,
    val chapterNumber: Int?,
    val chapterTitle: String,
    val foundInChapters: List<BookChapterRef> = emptyList(),
    val matchSnippet: String? = null
)

data class BookPdfSearchHit(
    val chapter: BookChapter,
    val isDownloaded: Boolean,
    val pageNumber: Int?,
    val snippet: String,
    val matchedInTitleOnly: Boolean,
    val printedPageNumber: Int? = BookPdfPageMapper.toPrintedPageOrNull(chapter.chapterNumber, pageNumber),
    val bookNumber: Int = BookPdfPageMapper.bookNumberForChapter(chapter.chapterNumber),
    val paragraphIndex: Int = 0
)

data class PhraseSearchHit(
    val phrase: PhraseItem,
    val categoryTitle: String,
    val categoryFilename: String,
    val matchSnippet: String? = null
)

data class IrregularSearchHit(
    val category: IrregularVerbCategory,
    val verb: IrregularVerbConjugation? = null,
    val exception: IrregularException? = null,
    val ruleNoteMatch: String? = null
)

data class CounterSearchHit(
    val item: CounterItem? = null,
    val quickMapPair: Pair<String, String>? = null,
    val matchSnippet: String? = null
)

data class BatchimSearchHit(
    val rule: BatchimRule,
    val groupConsonant: String? = null,
    val word: BatchimWord? = null,
    val ruleSnippet: String? = null,
    val matchSnippet: String? = null
)

data class HangulSearchHit(
    val consonant: HangulConsonant? = null,
    val vowel: HangulVowel? = null,
    val combination: HangulSyllableCombination? = null
)

data class BasicMeaningSearchHit(
    val entry: BasicMeaningEntry,
    val matchSnippet: String? = null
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
    val item: SpokenFillerItem,
    val matchSnippet: String? = null
)

data class MimeticIdiomsChapterSearchHit(
    val item: MimeticIdiomItem,
    val matchSnippet: String? = null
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
    val item: PassiveCausativeItem,
    val matchSnippet: String? = null
)

data class SurvivalGuideSearchHit(
    val category: SurvivalGuideCategory,
    val scenarioTitle: String,
    val phrase: SurvivalPhrase,
    val matchSnippet: String? = null
)

data class TextingShorthandSearchHit(
    val entry: TextingShorthandEntry,
    val matchSnippet: String? = null
)

data class ProverbSearchHit(
    val entry: ProverbEntry,
    val matchSnippet: String? = null
)

data class StudyWordSearchHit(
    val entry: StudyWordEntry,
    val isConnector: Boolean,
    val matchSnippet: String? = null
)

data class SpeechLevelSearchHit(
    val section: SpeechLevelSection,
    val itemIndex: Int,
    val item: SpeechLevelItem? = null,
    val matchSnippet: String? = null
)

data class ShortenedWordSearchHit(
    val category: ShortenedWordCategory,
    val itemIndex: Int,
    val item: ShortenedWordItem? = null,
    val matchSnippet: String? = null
)

data class HanjaRootSearchHit(
    val root: HanjaRootEntry,
    val matchedWord: HanjaDerivedWord? = null,
    val matchSnippet: String? = null
)

data class CollocationSearchHit(
    val group: CollocationGroup,
    val itemIndex: Int,
    val item: CollocationItem? = null,
    val matchSnippet: String? = null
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
    val item: DemonstrativeQuestionItem? = null,
    val matchSnippet: String? = null
)

data class LoanwordSearchHit(
    val categoryIndex: Int,
    val category: LoanwordCategory,
    val item: LoanwordItem,
    val matchSnippet: String? = null
)

data class SentenceBuildingSearchHit(
    val indexAll: Int,
    val exercise: SentenceBuildingExercise,
    val matchSnippet: String? = null
)

data class DialogueSearchHit(
    val entry: DialoguePassageEntry,
    val snippet: String
)

data class GrammarQuizSearchHit(
    val questionIndex: Int,
    val question: GrammarQuizQuestion,
    val matchSnippet: String? = null
)

data class EarTrainingSearchHit(
    val group: EarPairGroup,
    val matchedItem: EarPairItem,
    val matchSnippet: String? = null
)

data class SafetySignSearchHit(
    val sign: SafetySign,
    val matchSnippet: String? = null
)

data class RealLifeLabelSearchHit(
    val document: RealLifeDocument,
    val matchedLine: DocumentLine?,
    val matchSnippet: String? = null
)

data class HelplineSearchHit(
    val entry: KoreanHelplineEntry,
    val matchedScript: HelplineScript?,
    val matchSnippet: String? = null
)

data class VerbTransformerSearchHit(
    val verbIndex: Int,
    val verb: BeginnerVerbEntry,
    val matchedEnding: VerbEndingType,
    val matchedForm: VerbFormDisplay,
    val matchSnippet: String? = null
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
    val totalLines: Int,
    val matchSnippet: String? = null
)

data class VoiceShadowingSearchHit(
    val passage: ShadowingPassage,
    val snippet: String
)

data class CultureInfoSearchHit(
    val chapterNumber: Int,
    val title: String,
    val titleNepali: String,
    val titleEnglish: String,
    val wordCount: Int,
    val snippet: String
)

data class SentenceLibrarySearchHit(
    val id: String,
    val level: String,
    val korean: String,
    val english: String,
    val nepali: String,
    val grammar: String = ""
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
    val cultureInfo: List<CultureInfoSearchHit> = emptyList(),
    val sentenceLibrary: List<SentenceLibrarySearchHit> = emptyList(),
    val vocabMatchSnippets: Map<String, String> = emptyMap(),
    val grammarMatchSnippets: Map<String, String> = emptyMap(),
    val extendedVerbMatchSnippets: Map<String, String> = emptyMap(),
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
            voiceShadowing.size +
            cultureInfo.size +
            sentenceLibrary.size
}

object DeepSearchEngine {

    /** Independent per-dataset lock + value container so parallel jobs never block each other. */
    private class IndexSlot<T> {
        private val lock = Any()
        @Volatile var value: T? = null

        inline fun getOrBuild(build: () -> T): T {
            value?.let { return it }
            synchronized(lock) {
                value?.let { return it }
                return build().also { value = it }
            }
        }
    }

    // Dynamic source-tracked caches (rebuilt only when list reference changes)
    private val vocabLock = Any()
    @Volatile private var cachedVocabSource: List<VocabularyWord>? = null
    @Volatile private var cachedVocabIndex: List<IndexedEntry<VocabularyWord>>? = null

    private val grammarLock = Any()
    @Volatile private var cachedGrammarSource: List<GrammarItem>? = null
    @Volatile private var cachedGrammarIndex: List<IndexedEntry<GrammarItem>>? = null

    // Extended words bundle caches (independent locks)
    private val everydaySlot = IndexSlot<Pair<Int, List<IndexedEntry<EverydayWord>>>>()
    private val antonymSlot = IndexSlot<Pair<Int, List<IndexedEntry<AntonymPair>>>>()
    private val synonymSlot = IndexSlot<Pair<Int, List<IndexedEntry<SynonymGroup>>>>()
    private val homonymSlot = IndexSlot<Pair<Int, List<IndexedEntry<HomonymGroup>>>>()
    private val multiMeaningSlot = IndexSlot<Pair<Int, List<IndexedEntry<MultiMeaningWord>>>>()
    private val extVerbSlot = IndexSlot<Pair<Int, List<IndexedEntry<ExtendedVerb>>>>()

    // Core JSON & asset slots
    private val bookWordSlot = IndexSlot<List<IndexedEntry<BookWordSearchHit>>>()
    private val phraseSlot = IndexSlot<Pair<Int, List<IndexedEntry<PhraseSearchHit>>>>()
    private val basicMeaningSlot = IndexSlot<List<IndexedEntry<BasicMeaningSearchHit>>>()
    private val hangulSlot = IndexSlot<List<IndexedEntry<HangulSearchHit>>>()
    private val shadowingSlot = IndexSlot<List<IndexedEntry<ShadowingPassage>>>()
    private val safetySignSlot = IndexSlot<List<IndexedEntry<SafetySign>>>()
    private val survivalSlot = IndexSlot<List<IndexedEntry<SurvivalGuideSearchHit>>>()
    private val textingSlot = IndexSlot<List<IndexedEntry<TextingShorthandEntry>>>()
    private val proverbSlot = IndexSlot<List<IndexedEntry<ProverbEntry>>>()
    private val adverbSlot = IndexSlot<List<IndexedEntry<StudyWordEntry>>>()
    private val connectorSlot = IndexSlot<List<IndexedEntry<StudyWordEntry>>>()
    private val earTrainingSlot = IndexSlot<Pair<List<IndexedEntry<Pair<EarPairGroup, EarPairItem>>>, List<IndexedEntry<EarPairGroup>>>>()
    private val listeningSlot = IndexSlot<List<IndexedListeningPage>>()
    private val spokenFillersSlot = IndexSlot<List<IndexedEntry<SpokenFillerItem>>>()
    private val mimeticSlot = IndexSlot<List<IndexedEntry<MimeticIdiomItem>>>()
    private val passiveSlot = IndexSlot<List<IndexedEntry<PassiveCausativeItem>>>()

    // Reference & markdown guide slots
    private class IndexedIrregularGroup(
        val category: IrregularVerbCategory,
        val verbs: List<IndexedEntry<IrregularVerbConjugation>>,
        val exceptions: List<IndexedEntry<IrregularException>>,
        val ruleEntry: IndexedEntry<IrregularVerbCategory>,
        val ruleCandidates: List<Pair<String, String>>
    )

    private class IndexedBatchimGroup(
        val rule: BatchimRule,
        val words: List<IndexedEntry<Pair<String, BatchimWord>>>,
        val ruleEntry: IndexedEntry<BatchimRule>,
        val ruleCandidates: List<Pair<String, String>>
    )

    private class IndexedCounterBundle(
        val itemEntries: List<IndexedEntry<CounterItem>>,
        val quickMapEntries: List<IndexedEntry<Pair<String, String>>>
    )

    private class IndexedSpeechGroup(
        val section: SpeechLevelSection,
        val items: List<IndexedEntry<Pair<Int, SpeechLevelItem>>>,
        val sectionEntry: IndexedEntry<SpeechLevelSection>
    )

    private class IndexedShortenedGroup(
        val category: ShortenedWordCategory,
        val items: List<IndexedEntry<Pair<Int, ShortenedWordItem>>>,
        val categoryEntry: IndexedEntry<ShortenedWordCategory>
    )

    private class IndexedHanjaGroup(
        val root: HanjaRootEntry,
        val words: List<IndexedEntry<HanjaDerivedWord>>,
        val rootEntry: IndexedEntry<HanjaRootEntry>
    )

    private class IndexedCollocationGroup(
        val group: CollocationGroup,
        val items: List<IndexedEntry<Pair<Int, CollocationItem>>>,
        val groupEntry: IndexedEntry<CollocationGroup>
    )

    private class IndexedDemonstrativeGroup(
        val groupIndex: Int,
        val group: DemonstrativeQuestionGroup,
        val items: List<IndexedEntry<DemonstrativeQuestionItem>>,
        val groupEntry: IndexedEntry<DemonstrativeQuestionGroup>
    )

    private class IndexedDialogueWrapper(
        val entry: DialoguePassageEntry,
        val docEntry: IndexedEntry<DialoguePassageEntry>
    )

    private class IndexedLabelWrapper(
        val doc: RealLifeDocument,
        val docEntry: IndexedEntry<RealLifeDocument>
    )

    private class IndexedHelplineWrapper(
        val entry: KoreanHelplineEntry,
        val docEntry: IndexedEntry<KoreanHelplineEntry>
    )

    private class IndexedVerbTransformerWrapper(
        val verbIndex: Int,
        val verb: BeginnerVerbEntry,
        val overallEntry: IndexedEntry<BeginnerVerbEntry>
    )

    private class IndexedListeningPage(
        val chapterNumber: Int,
        val pageNumber: Int,
        val lessonTitle: String,
        val pageLabel: String,
        val lines: List<ConversationLine>,
        val bookChapter: BookChapter?,
        val pageEntry: IndexedEntry<Int>
    )

    private class IndexedPronounChapter(
        val chapterIndex: Int,
        val chapter: PronounLessonChapter,
        val segments: List<String>,
        val fullEntry: IndexedEntry<Int>
    )

    private val irregularSlot = IndexSlot<List<IndexedIrregularGroup>>()
    private val counterSlot = IndexSlot<IndexedCounterBundle>()
    private val batchimSlot = IndexSlot<List<IndexedBatchimGroup>>()
    private val pronounSlot = IndexSlot<List<IndexedPronounChapter>>()
    private val tenseGuideCache = ConcurrentHashMap<String, List<IndexedEntry<TenseChapter>>>()

    private val speechLevelSlot = IndexSlot<List<IndexedSpeechGroup>>()
    private val shortenedSlot = IndexSlot<List<IndexedShortenedGroup>>()
    private val hanjaSlot = IndexSlot<List<IndexedHanjaGroup>>()
    private val collocationSlot = IndexSlot<List<IndexedCollocationGroup>>()
    private val spacingSlot = IndexSlot<List<IndexedEntry<Pair<Int, SpacingRuleEntry>>>>()
    private val nounModSlot = IndexSlot<List<IndexedEntry<Pair<Int, NounModifyingPattern>>>>()
    private val demonstrativeSlot = IndexSlot<List<IndexedDemonstrativeGroup>>()
    private val loanwordSlot = IndexSlot<List<IndexedEntry<LoanwordSearchHit>>>()
    private val sentenceBuildSlot = IndexSlot<List<IndexedEntry<Pair<Int, SentenceBuildingExercise>>>>()
    private val dialogueSlot = IndexSlot<List<IndexedDialogueWrapper>>()
    private val grammarQuizSlot = IndexSlot<List<IndexedEntry<Pair<Int, GrammarQuizQuestion>>>>()
    private val realLifeLabelSlot = IndexSlot<List<IndexedLabelWrapper>>()
    private val helplineSlot = IndexSlot<List<IndexedHelplineWrapper>>()
    private val verbTransformerSlot = IndexSlot<List<IndexedVerbTransformerWrapper>>()

    private class IndexedBookPdfBundle(
        val chaptersByNumber: Map<Int, BookChapter>,
        val chapterTitleEntries: List<IndexedEntry<BookChapter>>,
        val paragraphEntries: List<IndexedEntry<BookPdfParagraphRecord>>
    )

    private val bookPdfSlot = IndexSlot<IndexedBookPdfBundle>()

    private fun chapterPageKey(chapterNumber: Int, pdfPageNumber: Int): Long =
        (chapterNumber.toLong() shl 32) or (pdfPageNumber.toLong() and 0xFFFFFFFFL)

    private fun getBookPdfIndex(context: Context): IndexedBookPdfBundle = bookPdfSlot.getOrBuild {
        val chaptersList = BookMeaningsDataLoader.chapters
        val chaptersByNumber = chaptersList.associateBy { it.chapterNumber }
        val chapterTitleEntries = chaptersList.map { ch ->
            buildIndexedEntry(
                item = ch,
                primaryRaw = "${ch.koreanTitle}\n${ch.englishTitle}",
                secondaryRaw = ch.nepaliTitle,
                extraAllRaw = "Chapter ${ch.chapterNumber}\n${ch.pdfFileName}",
                primaryLength = ch.chapterNumber,
                choseongSource = ch.koreanTitle
            )
        }
        val records = BookPdfTextIndexRepository.loadAllParagraphs(context)
        val paragraphEntries = ArrayList<IndexedEntry<BookPdfParagraphRecord>>(records.size)
        for (rec in records) {
            paragraphEntries.add(
                buildIndexedEntry(
                    item = rec,
                    primaryRaw = rec.text,
                    secondaryRaw = "",
                    extraAllRaw = "",
                    primaryLength = (rec.chapterNumber shl 10) + rec.printedPageNumber,
                    choseongSource = rec.text,
                    maxFuzzyTokens = 72
                )
            )
        }
        IndexedBookPdfBundle(
            chaptersByNumber = chaptersByNumber,
            chapterTitleEntries = chapterTitleEntries,
            paragraphEntries = paragraphEntries
        )
    }

    private fun getVocabIndex(words: List<VocabularyWord>): List<IndexedEntry<VocabularyWord>> {
        val src = cachedVocabSource
        val idx = cachedVocabIndex
        if (src === words && idx != null && src.size == words.size) return idx
        return synchronized(vocabLock) {
            if (cachedVocabSource === words && cachedVocabIndex != null) return cachedVocabIndex!!
            val built = DeepSearchIndex.buildVocabIndex(words)
            cachedVocabSource = words
            cachedVocabIndex = built
            built
        }
    }

    private fun getGrammarIndex(items: List<GrammarItem>): List<IndexedEntry<GrammarItem>> {
        val src = cachedGrammarSource
        val idx = cachedGrammarIndex
        if (src === items && idx != null && src.size == items.size) return idx
        return synchronized(grammarLock) {
            if (cachedGrammarSource === items && cachedGrammarIndex != null) return cachedGrammarIndex!!
            val built = DeepSearchIndex.buildGrammarIndex(items)
            cachedGrammarSource = items
            cachedGrammarIndex = built
            built
        }
    }

    private fun getBookWordIndex(context: Context): List<IndexedEntry<BookWordSearchHit>> = bookWordSlot.getOrBuild {
        val result = ArrayList<IndexedEntry<BookWordSearchHit>>(8192)
        val seenKeys = HashSet<String>(8192)
        val chaptersByNum = BookMeaningsDataLoader.chapters.associateBy { it.chapterNumber }

        for (chNum in 1..60) {
            val ch = chaptersByNum[chNum]
            val title = ch?.let { "Ch. ${it.chapterNumber}: ${it.koreanTitle}" } ?: "Chapter $chNum"
            val words = BookMeaningsDataLoader.loadChapterWords(context, chNum)
            for (w in words) {
                val hit = BookWordSearchHit(word = w, chapterNumber = chNum, chapterTitle = title)
                result.add(
                    buildIndexedEntry(
                        item = hit,
                        primaryRaw = w.korean,
                        secondaryRaw = "${w.english}\n${w.nepali}",
                        extraAllRaw = title,
                        primaryLength = w.korean.length
                    )
                )
                seenKeys.add("${w.korean.trim()}|${w.english.trim()}")
            }
        }

        try {
            val jsonString = context.assets.open("words/new.json").bufferedReader().use { it.readText() }
            val array = JSONArray(jsonString)
            for (i in 0 until array.length()) {
                val obj = array.optJSONObject(i) ?: continue
                val kr = obj.optString("korean", "").trim()
                val en = obj.optString("english", "").trim()
                val np = obj.optString("nepali", "").trim()
                val key = "$kr|$en"
                if (kr.isNotEmpty() && seenKeys.add(key)) {
                    val hit = BookWordSearchHit(
                        word = BookWord(id = obj.optInt("id", i + 1), korean = kr, english = en, nepali = np),
                        chapterNumber = null,
                        chapterTitle = "Master Book Vocabulary"
                    )
                    result.add(
                        buildIndexedEntry(
                            item = hit,
                            primaryRaw = kr,
                            secondaryRaw = "$en\n$np",
                            extraAllRaw = "Master Book Vocabulary",
                            primaryLength = kr.length
                        )
                    )
                }
            }
        } catch (_: Exception) {
        }
        result
    }

    private fun getPhraseIndex(context: Context): Pair<Int, List<IndexedEntry<PhraseSearchHit>>> = phraseSlot.getOrBuild {
        val result = ArrayList<IndexedEntry<PhraseSearchHit>>(4096)
        val categories = PhrasesDataLoader.getCategories(context)
        var count = 0
        for (cat in categories) {
            if (cat.isBadWords) continue
            count++
            val items = PhrasesDataLoader.getPhrasesForCategory(context, cat.filename)
            for (p in items) {
                result.add(
                    buildIndexedEntry(
                        item = PhraseSearchHit(phrase = p, categoryTitle = cat.title, categoryFilename = cat.filename),
                        primaryRaw = p.korean,
                        secondaryRaw = p.english,
                        extraAllRaw = cat.title,
                        primaryLength = p.korean.length
                    )
                )
            }
        }
        count to result
    }

    private fun getBasicMeaningIndex(): List<IndexedEntry<BasicMeaningSearchHit>> = basicMeaningSlot.getOrBuild {
        BasicMeaningsData.allSearchEntries.map { entry ->
            buildIndexedEntry(
                item = BasicMeaningSearchHit(entry),
                primaryRaw = entry.korean,
                secondaryRaw = "${entry.english}\n${entry.nepali}",
                extraAllRaw = "${entry.sectionTitle}\n${entry.categoryId}",
                primaryLength = entry.korean.length
            )
        }
    }

    private fun getHangulIndex(): List<IndexedEntry<HangulSearchHit>> = hangulSlot.getOrBuild {
        val out = ArrayList<IndexedEntry<HangulSearchHit>>(460)
        for (c in HangulAlphabetData.CONSONANTS) {
            out.add(
                buildIndexedEntry(
                    item = HangulSearchHit(consonant = c),
                    primaryRaw = c.char,
                    secondaryRaw = "${c.soundEnglish}\n${c.soundNepali}",
                    extraAllRaw = "${c.pronunciationSyllable}\n${c.nameKorean}\n${c.nameEnglish}",
                    primaryLength = c.char.length,
                    choseongSource = ""
                )
            )
        }
        for (v in HangulAlphabetData.ALL_VOWELS) {
            out.add(
                buildIndexedEntry(
                    item = HangulSearchHit(vowel = v),
                    primaryRaw = v.char,
                    secondaryRaw = "${v.soundEnglish}\n${v.soundNepali}",
                    extraAllRaw = v.formation,
                    primaryLength = v.char.length,
                    choseongSource = ""
                )
            )
        }
        for (combo in HangulAlphabetData.ALL_COMBINATIONS) {
            out.add(
                buildIndexedEntry(
                    item = HangulSearchHit(combination = combo),
                    primaryRaw = combo.syllable,
                    secondaryRaw = "${combo.englishPronunciation}\n${combo.nepaliPronunciation}",
                    extraAllRaw = "${combo.consonantChar}\n${combo.vowelChar}\n${combo.formation}",
                    primaryLength = combo.syllable.length,
                    choseongSource = ""
                )
            )
        }
        out
    }

    private fun getShadowingIndex(): List<IndexedEntry<ShadowingPassage>> = shadowingSlot.getOrBuild {
        ShadowingPassagesRepository.getAllPassages().map { p ->
            buildIndexedEntry(
                item = p,
                primaryRaw = p.title,
                secondaryRaw = "${p.korean}\n${p.english}\n${p.nepali}",
                extraAllRaw = "${p.countryTag.orEmpty()}\n${p.category.label}\n${p.category.koreanLabel}",
                primaryLength = p.title.length,
                choseongSource = p.title
            )
        }
    }

    private fun getSafetySignIndex(): List<IndexedEntry<SafetySign>> = safetySignSlot.getOrBuild {
        SafetySignsRepository.getAllSigns().map { s ->
            buildIndexedEntry(
                item = s,
                primaryRaw = "${s.shortKo}\n${s.shortEn}",
                secondaryRaw = "${s.shortNe}\n${s.descEn}",
                extraAllRaw = "${s.id}\n${s.descKo}\n${s.descNe}\n${s.badgeText}\n${s.category.label}\n${s.category.koreanLabel}\n${s.category.nepaliLabel}",
                primaryLength = s.shortKo.length,
                choseongSource = s.shortKo
            )
        }
    }

    private fun getProverbIndex(context: Context): List<IndexedEntry<ProverbEntry>> = proverbSlot.getOrBuild {
        ProverbsRepository.loadEntries(context).map { e ->
            val exL = e.examples.joinToString("\n") { "${it.korean} ${it.english} ${it.nepali}" }
            buildIndexedEntry(
                item = e,
                primaryRaw = e.korean,
                secondaryRaw = "${e.englishMeaning}\n${e.nepaliMeaning}",
                extraAllRaw = "${e.literalMeaning}\n${e.nepaliMessage}\n${e.category.label}\n$exL",
                primaryLength = e.korean.length,
                choseongSource = e.korean
            )
        }
    }

    private fun getTextingIndex(context: Context): List<IndexedEntry<TextingShorthandEntry>> = textingSlot.getOrBuild {
        TextingShorthandRepository.loadEntries(context).map { e ->
            val exL = e.examples.joinToString("\n") { "${it.korean} ${it.english}" }
            buildIndexedEntry(
                item = e,
                primaryRaw = "${e.shorthand}\n${e.fullForm}",
                secondaryRaw = "${e.english}\n${e.nepali}",
                extraAllRaw = "${e.note}\n$exL",
                primaryLength = e.shorthand.length,
                choseongSource = e.fullForm
            )
        }
    }

    private fun getSurvivalIndex(context: Context): List<IndexedEntry<SurvivalGuideSearchHit>> = survivalSlot.getOrBuild {
        val out = ArrayList<IndexedEntry<SurvivalGuideSearchHit>>(1200)
        for (cat in SurvivalGuidesRepository.loadCategories(context)) {
            val catMeta = "${cat.title}\n${cat.badge}"
            for (scen in cat.scenarios) {
                for (phrase in scen.items) {
                    out.add(
                        buildIndexedEntry(
                            item = SurvivalGuideSearchHit(cat, scen.title, phrase),
                            primaryRaw = phrase.korean,
                            secondaryRaw = "${phrase.nepali}\n${phrase.english}",
                            extraAllRaw = "${phrase.tip}\n${scen.title}\n$catMeta",
                            primaryLength = phrase.korean.length,
                            choseongSource = phrase.korean
                        )
                    )
                }
            }
        }
        out
    }

    private fun getListeningIndex(context: Context): List<IndexedListeningPage> = listeningSlot.getOrBuild {
        val chaptersByNumber = BookMeaningsDataLoader.chapters.associateBy { it.chapterNumber }
        val allListening = ListeningConversationRepository.getAllConversations(context)
        val out = ArrayList<IndexedListeningPage>(320)
        for (chNum in allListening.keys.sorted()) {
            val pageMap = allListening[chNum] ?: continue
            val bookCh = chaptersByNumber[chNum]
            val lessonTitle = bookCh?.let { "Lesson $chNum: ${it.koreanTitle}" } ?: "Lesson $chNum"
            for (spec in ListeningPracticeRepository.pageSpecs) {
                val lines = pageMap[spec.pageNumber] ?: continue
                val extraLines = lines.joinToString("\n") { "${it.speaker} ${it.korean} ${it.english}" }
                val entry = buildIndexedEntry(
                    item = chNum,
                    primaryRaw = "$lessonTitle\nChapter $chNum\n${spec.koreanLabel}",
                    secondaryRaw = "${bookCh?.englishTitle.orEmpty()}\n${bookCh?.nepaliTitle.orEmpty()}",
                    extraAllRaw = extraLines,
                    primaryLength = chNum,
                    choseongSource = "$lessonTitle $extraLines"
                )
                out.add(
                    IndexedListeningPage(
                        chapterNumber = chNum,
                        pageNumber = spec.pageNumber,
                        lessonTitle = lessonTitle,
                        pageLabel = spec.koreanLabel,
                        lines = lines,
                        bookChapter = bookCh,
                        pageEntry = entry
                    )
                )
            }
        }
        out
    }

    private fun getEarTrainingIndex(
        context: Context
    ): Pair<List<IndexedEntry<Pair<EarPairGroup, EarPairItem>>>, List<IndexedEntry<EarPairGroup>>> = earTrainingSlot.getOrBuild {
        val groups = EarTrainingRepository.loadGroups(context)
        val itemOut = ArrayList<IndexedEntry<Pair<EarPairGroup, EarPairItem>>>(1250)
        val groupOut = ArrayList<IndexedEntry<EarPairGroup>>(groups.size)
        for (group in groups) {
            val gMeta = "${group.title}\n${group.contrastLabel}"
            groupOut.add(
                buildIndexedEntry(
                    item = group,
                    primaryRaw = group.title,
                    secondaryRaw = group.contrastLabel,
                    extraAllRaw = "${group.tipEnglish}\n${group.tipNepali}",
                    primaryLength = group.title.length,
                    choseongSource = group.title
                )
            )
            for (item in group.items) {
                itemOut.add(
                    buildIndexedEntry(
                        item = group to item,
                        primaryRaw = "${item.korean}\n${item.spoken}",
                        secondaryRaw = "${item.english}\n${item.nepali}",
                        extraAllRaw = "${item.roman}\n${item.exampleKo}\n${item.exampleEn}\n${item.exampleNe}\n$gMeta",
                        primaryLength = item.korean.length,
                        choseongSource = item.korean
                    )
                )
            }
        }
        itemOut to groupOut
    }

    private fun getSpokenFillersIndex(context: Context): List<IndexedEntry<SpokenFillerItem>> = spokenFillersSlot.getOrBuild {
        SpokenFillersGuideLoader.loadItems(context).map { item ->
            buildIndexedEntry(
                item = item,
                primaryRaw = item.expression,
                secondaryRaw = "${item.nepali}\n${item.english}",
                extraAllRaw = "${item.category}\n${item.searchableText}",
                primaryLength = item.expression.length,
                choseongSource = item.expression
            )
        }
    }

    private fun getMimeticIndex(context: Context): List<IndexedEntry<MimeticIdiomItem>> = mimeticSlot.getOrBuild {
        MimeticIdiomsGuideLoader.loadItems(context).map { item ->
            val exL = item.examples.joinToString("\n") { "${it.korean} ${it.english} ${it.nepali}" }
            buildIndexedEntry(
                item = item,
                primaryRaw = item.expression,
                secondaryRaw = "${item.nepali}\n${item.english}",
                extraAllRaw = "${item.category}\n${item.situation}\n$exL",
                primaryLength = item.expression.length,
                choseongSource = item.expression
            )
        }
    }

    private fun getPassiveIndex(context: Context): List<IndexedEntry<PassiveCausativeItem>> = passiveSlot.getOrBuild {
        PassiveCausativeGuideLoader.loadItems(context).map { item ->
            val exL = item.examples.joinToString("\n") { "${it.korean} ${it.english} ${it.nepali}" }
            buildIndexedEntry(
                item = item,
                primaryRaw = "${item.displayTitle}\n${item.baseVerb}\n${item.derivedVerb}",
                secondaryRaw = "${item.baseNepali}\n${item.derivedNepali}\n${item.derivedEnglish}",
                extraAllRaw = "${item.type}\n${item.baseEnglish}\n$exL",
                primaryLength = item.displayTitle.length,
                choseongSource = item.derivedVerb
            )
        }
    }

    private fun getAdverbIndex(context: Context): List<IndexedEntry<StudyWordEntry>> = adverbSlot.getOrBuild {
        WordStudyLoader.loadAdverbs(context).map { buildStudyWordIndex(it) }
    }

    private fun getConnectorIndex(context: Context): List<IndexedEntry<StudyWordEntry>> = connectorSlot.getOrBuild {
        WordStudyLoader.loadConnectors(context).map { buildStudyWordIndex(it) }
    }

    private fun buildStudyWordIndex(entry: StudyWordEntry): IndexedEntry<StudyWordEntry> {
        val exL = entry.examples.joinToString("\n") { "${it.korean} ${it.nepali}" }
        return buildIndexedEntry(
            item = entry,
            primaryRaw = entry.korean,
            secondaryRaw = entry.nepaliMeaning,
            extraAllRaw = "${entry.explanationNepali}\n$exL",
            primaryLength = entry.korean.length,
            choseongSource = entry.korean
        )
    }

    private fun getIrregularIndex(): List<IndexedIrregularGroup> = irregularSlot.getOrBuild {
        IrregularVerbsData.CATEGORIES.map { cat ->
            val verbEntries = cat.verbs.map { v ->
                buildIndexedEntry(
                    item = v,
                    primaryRaw = v.base,
                    secondaryRaw = "${v.meaning} ${v.informal} ${v.formal} ${v.cause} ${v.past} ${v.future}",
                    primaryLength = v.base.length,
                    choseongSource = v.base
                )
            }
            val exEntries = cat.exceptions.map { ex ->
                buildIndexedEntry(
                    item = ex,
                    primaryRaw = ex.base,
                    secondaryRaw = "${ex.meaning} ${ex.informal} ${ex.note}",
                    primaryLength = ex.base.length,
                    choseongSource = ex.base
                )
            }
            val candidates = listOf(
                "Rule" to cat.summaryRule,
                "Rule" to cat.fullRuleNepali,
                "When changes" to cat.whenChanges.joinToString("\n"),
                "Unchanged" to cat.whenNotChanges.joinToString("\n"),
                "Steps" to cat.steps.joinToString("\n"),
                "Example" to cat.examplesExplained.joinToString("\n"),
                "Note" to cat.notes.joinToString("\n")
            )
            val ruleEntry = buildIndexedEntry(
                item = cat,
                primaryRaw = cat.koreanTitle,
                secondaryRaw = "${cat.shortExample}\n${cat.nepaliTitle}",
                extraAllRaw = candidates.joinToString("\n") { it.second },
                primaryLength = cat.koreanTitle.length,
                choseongSource = cat.koreanTitle
            )
            IndexedIrregularGroup(cat, verbEntries, exEntries, ruleEntry, candidates)
        }
    }

    private fun getCounterIndex(): IndexedCounterBundle = counterSlot.getOrBuild {
        val items = CountersData.allCounters.map { c ->
            val formsJoined = c.forms.joinToString(" • ")
            val exampleText = c.examples.joinToString("\n") { "${it.first} — ${it.second}" }
            buildIndexedEntry(
                item = c,
                primaryRaw = "${c.unit} ${c.title}",
                secondaryRaw = c.ruleDescription,
                extraAllRaw = "${c.category}\n$formsJoined\n$exampleText\n${c.specialNote}",
                primaryLength = c.unit.length,
                choseongSource = c.unit
            )
        }
        val quick = CountersData.quickMapRules.map { qm ->
            buildIndexedEntry(
                item = qm,
                primaryRaw = "${qm.first} ${qm.second}",
                secondaryRaw = "",
                primaryLength = qm.first.length,
                choseongSource = qm.first
            )
        }
        IndexedCounterBundle(items, quick)
    }

    private fun getBatchimIndex(): List<IndexedBatchimGroup> = batchimSlot.getOrBuild {
        BatchimData.rules.map { rule ->
            val words = buildList {
                for (group in rule.consonantGroups) {
                    val grpLabel = "${group.consonant} (${group.nepaliSound})"
                    for (word in group.words) {
                        add(
                            buildIndexedEntry(
                                item = grpLabel to word,
                                primaryRaw = "${word.korean} ${word.pronounced}",
                                secondaryRaw = "${word.nepali} ${word.english}",
                                extraAllRaw = "${word.note}\n$grpLabel",
                                primaryLength = word.korean.length,
                                choseongSource = word.korean
                            )
                        )
                    }
                }
            }
            val mappingStr = rule.soundMappings.joinToString("\n") { "${it.first} → ${it.second}" }
            val candidates = listOf(
                "Explanation" to rule.fullExplanation,
                "English" to rule.englishExplanation,
                "Formula" to rule.formula,
                "Sound" to mappingStr,
                "Note" to rule.notes,
                "Rule" to rule.summary
            )
            val ruleEntry = buildIndexedEntry(
                item = rule,
                primaryRaw = "${rule.title}\n${rule.koreanBadge}",
                secondaryRaw = "${rule.summary}\n${rule.nepaliTitle}",
                extraAllRaw = candidates.joinToString("\n") { it.second },
                primaryLength = rule.title.length,
                choseongSource = "${rule.koreanBadge} ${rule.title}"
            )
            IndexedBatchimGroup(rule, words, ruleEntry, candidates)
        }
    }

    private fun getPronounIndex(): List<IndexedPronounChapter> = pronounSlot.getOrBuild {
        PronounUsageRepository.chapters.mapIndexed { chIdx, chapter ->
            val segs = buildList {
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
                            for (row in block.rows) add(row.joinToString(" · "))
                        }
                    }
                }
            }
            val fullEntry = buildIndexedEntry(
                item = chIdx,
                primaryRaw = chapter.titleNe,
                secondaryRaw = chapter.subtitleNe,
                extraAllRaw = segs.drop(2).joinToString("\n"),
                primaryLength = chapter.titleNe.length,
                choseongSource = segs.joinToString(" ")
            )
            IndexedPronounChapter(chIdx, chapter, segs, fullEntry)
        }
    }

    private fun getSpeechLevelIndex(context: Context): List<IndexedSpeechGroup> = speechLevelSlot.getOrBuild {
        OthersContentLoader.loadSpeechLevels(context).map { sec ->
            val itemEntries = sec.items.mapIndexed { idx, item ->
                val exText = item.examples.joinToString("\n") { "${it.korean} — ${it.nepali}" }
                buildIndexedEntry(
                    item = idx to item,
                    primaryRaw = "${item.label}\n${item.form}",
                    secondaryRaw = "${item.nepali}\n${item.situation}",
                    extraAllRaw = "${item.exampleKorean}\n${item.exampleNepali}\n$exText",
                    primaryLength = item.label.length,
                    choseongSource = "${item.form} ${item.exampleKorean}"
                )
            }
            val secEntry = buildIndexedEntry(
                item = sec,
                primaryRaw = sec.title,
                secondaryRaw = sec.nepaliTitle,
                extraAllRaw = sec.ruleNepali,
                primaryLength = sec.title.length,
                choseongSource = sec.title
            )
            IndexedSpeechGroup(sec, itemEntries, secEntry)
        }
    }

    private fun getShortenedIndex(context: Context): List<IndexedShortenedGroup> = shortenedSlot.getOrBuild {
        OthersContentLoader.loadShortenedWords(context).map { cat ->
            val itemEntries = cat.items.mapIndexed { idx, item ->
                val exText = item.examples.joinToString("\n") { "${it.korean} — ${it.nepali}" }
                buildIndexedEntry(
                    item = idx to item,
                    primaryRaw = "${item.fullForm}\n${item.shortForm}",
                    secondaryRaw = item.nepali,
                    extraAllRaw = "${item.exampleKorean}\n${item.exampleNepali}\n$exText",
                    primaryLength = item.shortForm.length,
                    choseongSource = "${item.fullForm} ${item.shortForm}"
                )
            }
            val catEntry = buildIndexedEntry(
                item = cat,
                primaryRaw = cat.title,
                secondaryRaw = cat.nepaliTitle,
                primaryLength = cat.title.length,
                choseongSource = cat.title
            )
            IndexedShortenedGroup(cat, itemEntries, catEntry)
        }
    }

    private fun getHanjaIndex(context: Context): List<IndexedHanjaGroup> = hanjaSlot.getOrBuild {
        OthersContentLoader.loadHanjaRoots(context).map { root ->
            val words = root.words.map { dw ->
                buildIndexedEntry(
                    item = dw,
                    primaryRaw = dw.korean,
                    secondaryRaw = dw.nepali,
                    primaryLength = dw.korean.length,
                    choseongSource = dw.korean
                )
            }
            val rootEntry = buildIndexedEntry(
                item = root,
                primaryRaw = "${root.syllable}\n${root.hanja}",
                secondaryRaw = "${root.meaningEnglish}\n${root.meaningNepali}",
                primaryLength = root.syllable.length,
                choseongSource = root.syllable
            )
            IndexedHanjaGroup(root, words, rootEntry)
        }
    }

    private fun getCollocationIndex(context: Context): List<IndexedCollocationGroup> = collocationSlot.getOrBuild {
        OthersContentLoader.loadCollocations(context).map { grp ->
            val itemEntries = grp.items.mapIndexed { idx, item ->
                val exText = item.examples.joinToString("\n") { "${it.korean} — ${it.nepali}" }
                buildIndexedEntry(
                    item = idx to item,
                    primaryRaw = item.phrase,
                    secondaryRaw = "${item.nepali}\n${item.english}",
                    extraAllRaw = "${item.exampleKorean}\n${item.exampleNepali}\n$exText\n${grp.verb}",
                    primaryLength = item.phrase.length,
                    choseongSource = item.phrase
                )
            }
            val grpEntry = buildIndexedEntry(
                item = grp,
                primaryRaw = grp.verb,
                secondaryRaw = grp.nepaliTitle,
                primaryLength = grp.verb.length,
                choseongSource = grp.verb
            )
            IndexedCollocationGroup(grp, itemEntries, grpEntry)
        }
    }

    private fun getSpacingIndex(context: Context): List<IndexedEntry<Pair<Int, SpacingRuleEntry>>> = spacingSlot.getOrBuild {
        OthersContentLoader.loadSpacingRules(context).mapIndexed { idx, rule ->
            val pairText = rule.pairs.joinToString("\n") { "${it.wrong} / ${it.right} (${it.nepali})" }
            val exText = rule.examples.joinToString("\n") { "${it.korean} — ${it.nepali}" }
            buildIndexedEntry(
                item = idx to rule,
                primaryRaw = rule.title,
                secondaryRaw = rule.ruleNepali,
                extraAllRaw = "$pairText\n$exText",
                primaryLength = rule.title.length,
                choseongSource = "${rule.title} $pairText"
            )
        }
    }

    private fun getNounModIndex(context: Context): List<IndexedEntry<Pair<Int, NounModifyingPattern>>> = nounModSlot.getOrBuild {
        OthersContentLoader.loadNounModifying(context).mapIndexed { idx, pat ->
            val trText = pat.transforms.joinToString("\n") { "${it.base} → ${it.modified} (${it.nepali})" }
            val exText = pat.examples.joinToString("\n") { "${it.korean} — ${it.nepali}" }
            buildIndexedEntry(
                item = idx to pat,
                primaryRaw = "${pat.title}\n${pat.subtitle}",
                secondaryRaw = pat.ruleNepali,
                extraAllRaw = "$trText\n$exText",
                primaryLength = pat.title.length,
                choseongSource = "${pat.title} $trText"
            )
        }
    }

    private fun getDemonstrativeIndex(context: Context): List<IndexedDemonstrativeGroup> = demonstrativeSlot.getOrBuild {
        OthersContentLoader.loadDemonstrativesQuestions(context).mapIndexed { idx, grp ->
            val items = grp.items.map { item ->
                buildIndexedEntry(
                    item = item,
                    primaryRaw = item.korean,
                    secondaryRaw = item.nepali,
                    extraAllRaw = "${item.exampleKorean}\n${item.exampleNepali}",
                    primaryLength = item.korean.length,
                    choseongSource = item.korean
                )
            }
            val grpEntry = buildIndexedEntry(
                item = grp,
                primaryRaw = grp.title,
                secondaryRaw = grp.ruleNepali,
                primaryLength = grp.title.length,
                choseongSource = grp.title
            )
            IndexedDemonstrativeGroup(idx, grp, items, grpEntry)
        }
    }

    private fun getLoanwordIndex(context: Context): List<IndexedEntry<LoanwordSearchHit>> = loanwordSlot.getOrBuild {
        val out = ArrayList<IndexedEntry<LoanwordSearchHit>>(400)
        OthersContentLoader.loadLoanwords(context).forEachIndexed { catIdx, cat ->
            for (item in cat.items) {
                out.add(
                    buildIndexedEntry(
                        item = LoanwordSearchHit(catIdx, cat, item),
                        primaryRaw = "${item.korean}\n${item.origin}",
                        secondaryRaw = item.nepali,
                        extraAllRaw = "${item.exampleKorean}\n${item.exampleNepali}\n${cat.title}",
                        primaryLength = item.korean.length,
                        choseongSource = item.korean
                    )
                )
            }
        }
        out
    }

    private fun getSentenceBuildingIndex(context: Context): List<IndexedEntry<Pair<Int, SentenceBuildingExercise>>> = sentenceBuildSlot.getOrBuild {
        OthersContentLoader.loadSentenceBuilding(context).mapIndexed { idx, ex ->
            val toks = ex.tokens.joinToString(" · ")
            buildIndexedEntry(
                item = idx to ex,
                primaryRaw = ex.answer,
                secondaryRaw = "${ex.nepaliPrompt}\n${ex.hint}",
                extraAllRaw = "$toks\n${ex.level}",
                primaryLength = ex.answer.length,
                choseongSource = ex.answer
            )
        }
    }

    private fun getDialogueIndex(context: Context): List<IndexedDialogueWrapper> = dialogueSlot.getOrBuild {
        OthersContentLoader.loadDialoguesPassages(context).map { entry ->
            val lineText = entry.lines.joinToString("\n") { "${it.speaker} ${it.korean} ${it.nepali}" }
            val vocabText = entry.keyVocab.joinToString("\n") { "${it.korean} ${it.nepali}" }
            val qText = entry.questions.joinToString("\n") { "${it.questionNepali} ${it.options.joinToString(" ")}" }
            val docEntry = buildIndexedEntry(
                item = entry,
                primaryRaw = entry.title,
                secondaryRaw = entry.titleNepali,
                extraAllRaw = "${entry.level}\n${entry.type}\n$lineText\n$vocabText\n$qText",
                primaryLength = entry.title.length,
                choseongSource = "${entry.title} $lineText $vocabText"
            )
            IndexedDialogueWrapper(entry, docEntry)
        }
    }

    private fun getQuizIndex(context: Context): List<IndexedEntry<Pair<Int, GrammarQuizQuestion>>> = grammarQuizSlot.getOrBuild {
        GrammarQuizRepository.loadQuestions(context).mapIndexed { idx, qItem ->
            val opts = qItem.options.joinToString(" / ")
            buildIndexedEntry(
                item = idx to qItem,
                primaryRaw = "${qItem.pattern}\n${qItem.questionKorean}",
                secondaryRaw = "${qItem.questionNepali}\n${qItem.explanationNepali}",
                extraAllRaw = "${qItem.category}\n${qItem.mode}\n$opts",
                primaryLength = qItem.pattern.length,
                choseongSource = "${qItem.pattern} ${qItem.questionKorean}"
            )
        }
    }

    private fun getRealLifeLabelIndex(): List<IndexedLabelWrapper> = realLifeLabelSlot.getOrBuild {
        RealLifeLabelsRepository.getAllDocuments().map { doc ->
            val lineText = doc.lines.joinToString("\n") {
                "${it.code} ${it.korean} ${it.sampleValue} ${it.english} ${it.nepali} ${it.noteEn} ${it.noteNe}"
            }
            val docEntry = buildIndexedEntry(
                item = doc,
                primaryRaw = "${doc.titleKo}\n${doc.titleEn}",
                secondaryRaw = doc.titleNe,
                extraAllRaw = "${doc.id}\n${doc.summaryKo}\n${doc.summaryEn}\n${doc.summaryNe}\n${doc.sampleHeader}\n${doc.category.label}\n${doc.category.koreanLabel}\n$lineText",
                primaryLength = doc.titleKo.length,
                choseongSource = "${doc.titleKo} $lineText"
            )
            IndexedLabelWrapper(doc, docEntry)
        }
    }

    private fun getHelplineIndex(): List<IndexedHelplineWrapper> = helplineSlot.getOrBuild {
        HelplinesRepository.getAllEntries().map { entry ->
            val scText = entry.scripts.joinToString("\n") {
                "${it.situationKo} ${it.situationEn} ${it.situationNe} ${it.scriptKo} ${it.scriptRoman} ${it.scriptEn} ${it.scriptNe}"
            }
            val docEntry = buildIndexedEntry(
                item = entry,
                primaryRaw = "${entry.number}\n${entry.titleKo}\n${entry.titleEn}",
                secondaryRaw = "${entry.descEn}\n${entry.titleNe}",
                extraAllRaw = "${entry.id}\n${entry.descKo}\n${entry.descNe}\n${entry.languages}\n${entry.category.label}\n${entry.category.koreanLabel}\n$scText",
                primaryLength = entry.titleKo.length,
                choseongSource = "${entry.titleKo} $scText"
            )
            IndexedHelplineWrapper(entry, docEntry)
        }
    }

    private val endingSearchOrder = listOf(
        VerbEndingType.PRESENT, VerbEndingType.PAST, VerbEndingType.FUTURE, VerbEndingType.WANT,
        VerbEndingType.PLEASE, VerbEndingType.DONT, VerbEndingType.CAN, VerbEndingType.CANT,
        VerbEndingType.SHALL_WE, VerbEndingType.BASE
    )

    private fun getVerbTransformerIndex(): List<IndexedVerbTransformerWrapper> = verbTransformerSlot.getOrBuild {
        VerbTransformerRepository.verbs.mapIndexed { idx, verb ->
            val formsText = endingSearchOrder.joinToString("\n") { ending ->
                val form = verb.formFor(ending)
                "${form.fullForm} ${form.nepali} ${form.exampleKo} ${form.exampleNe} ${form.grammarNoteNe} ${ending.shortLabelNe} ${ending.pattern} ${ending.descNe}"
            }
            val overallEntry = buildIndexedEntry(
                item = verb,
                primaryRaw = "${verb.dictionary}\n${verb.stem}",
                secondaryRaw = verb.baseMeaningNe,
                extraAllRaw = "${verb.contextObjectKo}\n${verb.contextObjectNe}\n${verb.specialNoteNe}\n$formsText",
                primaryLength = verb.dictionary.length,
                choseongSource = "${verb.dictionary} $formsText"
            )
            IndexedVerbTransformerWrapper(idx, verb, overallEntry)
        }
    }

    private fun getTenseGuideIndex(key: String, chapters: List<TenseChapter>): List<IndexedEntry<TenseChapter>> {
        tenseGuideCache[key]?.let { return it }
        val built = chapters.map { ch ->
            buildIndexedEntry(
                item = ch,
                primaryRaw = ch.title,
                secondaryRaw = ch.preview,
                extraAllRaw = "${ch.badge}\n${ch.rawText}",
                primaryLength = ch.title.length,
                choseongSource = "${ch.title} ${ch.rawText}"
            )
        }
        return tenseGuideCache.putIfAbsent(key, built) ?: built
    }

    /**
     * Checks whether any of [fields] matches [plan] (exact/substring, Choseong, multi-token,
     * incomplete Hangul Jamo, Nepali orthographic normalization, or fuzzy typo).
     */
    private fun matchFields(
        plan: SearchQueryPlan,
        vararg fields: String
    ): Boolean {
        val qLower = plan.qLower
        val qChoseong = plan.qChoseong
        val tokens = plan.tokens

        for (f in fields) {
            if (f.isNotEmpty() && f.lowercase().contains(qLower)) return true
        }
        if (qChoseong.isNotEmpty()) {
            for (f in fields) {
                if (f.isNotEmpty() && SearchIntelligence.extractChoseong(f).contains(qChoseong)) return true
            }
            return false
        }
        if (plan.hasIncompleteJamo && plan.qJamo.length >= 2) {
            for (f in fields) {
                if (f.isNotEmpty() && FuzzyTextMatcher.matchesIncompleteHangulJamo(f, plan.qJamo)) return true
            }
        }
        if (plan.qNepaliNorm.isNotEmpty()) {
            for (f in fields) {
                if (f.isNotEmpty() && FuzzyTextMatcher.hasDevanagari(f)) {
                    if (FuzzyTextMatcher.normalizeNepaliPreservingLength(f).contains(plan.qNepaliNorm)) return true
                }
            }
        }
        if (tokens.size > 1) {
            val combined = buildString {
                for (f in fields) {
                    if (f.isNotEmpty()) append(f).append(' ')
                }
            }
            val combLower = combined.lowercase()
            if (allTokensPresent(combLower, tokens)) return true
            if (plan.allowEditFuzzy && FuzzyTextMatcher.containsSmartMatch(combined, qLower, tokens)) return true
        } else if (plan.allowEditFuzzy) {
            for (f in fields) {
                if (f.isNotEmpty() && FuzzyTextMatcher.containsSmartMatch(f, qLower, tokens)) return true
            }
        }
        return false
    }

    private fun extractSnippetForChapter(
        ch: TenseChapter,
        qLower: String,
        tokens: List<String>
    ): String {
        val visible = "${ch.badge}: ${ch.title}"
        val rawBest = extractExactSentence(ch.rawText, qLower, tokens, maxChars = 220)
        if (rawBest.isNotBlank() && !ch.rawText.equals(visible, ignoreCase = true)) {
            return rawBest
        }
        return ch.preview.ifBlank { extractExactSentence(ch.rawText, qLower, tokens, maxChars = 200) }
    }

    private suspend fun <T> searchTenseGuide(
        key: String,
        chapters: List<TenseChapter>,
        plan: SearchQueryPlan,
        wrap: (TenseChapter, String) -> T
    ): List<T> {
        val indexed = getTenseGuideIndex(key, chapters)
        return scoreAndUnwrap(indexed, plan) { e, _ ->
            wrap(e.item, extractSnippetForChapter(e.item, plan.qLower, plan.tokens))
        }
    }

    /**
     * Pre-warms heavy JSON, grammar, vocabulary, and guide search indexes in the background
     * (e.g. while the user opens Search or types during the 3s debounce) with cooperative cancellation.
     */
    suspend fun warmUp(
        context: Context,
        allVocabulary: List<VocabularyWord>,
        allGrammar: List<GrammarItem>,
        everydayWordsInput: List<EverydayWord> = emptyList(),
        antonymsInput: List<AntonymPair> = emptyList(),
        synonymsInput: List<SynonymGroup> = emptyList(),
        homonymsInput: List<HomonymGroup> = emptyList(),
        multiMeaningsInput: List<MultiMeaningWord> = emptyList(),
        extendedVerbsInput: List<ExtendedVerb> = emptyList()
    ) = withContext(Dispatchers.IO) {
        val appContext = context.applicationContext
        currentCoroutineContext().ensureActive()
        if (allVocabulary.isNotEmpty()) getVocabIndex(allVocabulary)
        currentCoroutineContext().ensureActive()
        if (allGrammar.isNotEmpty()) getGrammarIndex(allGrammar)
        currentCoroutineContext().ensureActive()

        getBookWordIndex(appContext)
        currentCoroutineContext().ensureActive()
        getBookPdfIndex(appContext)
        currentCoroutineContext().ensureActive()
        getPhraseIndex(appContext)
        currentCoroutineContext().ensureActive()
        getShadowingIndex()
        currentCoroutineContext().ensureActive()
        getSurvivalIndex(appContext)
        currentCoroutineContext().ensureActive()
        getProverbIndex(appContext)
        currentCoroutineContext().ensureActive()
        getEarTrainingIndex(appContext)
        currentCoroutineContext().ensureActive()
        getListeningIndex(appContext)
        currentCoroutineContext().ensureActive()

        if (everydayWordsInput.isNotEmpty()) {
            everydaySlot.getOrBuild {
                everydayWordsInput.size to everydayWordsInput.map { w ->
                    buildIndexedEntry(w, w.korean, "${w.english}\n${w.nepali}", primaryLength = w.korean.length)
                }
            }
        }
        if (extendedVerbsInput.isNotEmpty()) {
            extVerbSlot.getOrBuild {
                extendedVerbsInput.size to extendedVerbsInput.map { v ->
                    buildIndexedEntry(v, v.korean, "${v.english}\n${v.nepali}", extraAllRaw = v.initialConsonant, primaryLength = v.korean.length)
                }
            }
        }
        if (antonymsInput.isNotEmpty()) {
            antonymSlot.getOrBuild {
                antonymsInput.size to antonymsInput.map { p ->
                    buildIndexedEntry(p, "${p.firstWord} ${p.secondWord}", "${p.firstEnglish} ${p.secondEnglish}\n${p.firstNepali} ${p.secondNepali}")
                }
            }
        }
        if (synonymsInput.isNotEmpty()) {
            synonymSlot.getOrBuild {
                synonymsInput.size to synonymsInput.map { g ->
                    buildIndexedEntry(g, g.synonyms.joinToString(" "), "${g.english}\n${g.nepali}")
                }
            }
        }
        if (homonymsInput.isNotEmpty()) {
            homonymSlot.getOrBuild {
                homonymsInput.size to homonymsInput.map { g ->
                    buildIndexedEntry(g, "${g.word} ${g.words.joinToString(" ")}", g.meanings.joinToString("\n") { "${it.korean} ${it.english} ${it.nepali}" }, primaryLength = g.word.length, choseongSource = g.word)
                }
            }
        }
        if (multiMeaningsInput.isNotEmpty()) {
            multiMeaningSlot.getOrBuild {
                multiMeaningsInput.size to multiMeaningsInput.map { m ->
                    buildIndexedEntry(m, m.word, m.meanings.joinToString("\n") { "${it.english} ${it.nepali}" }, primaryLength = m.word.length)
                }
            }
        }
        currentCoroutineContext().ensureActive()

        getSafetySignIndex()
        getTextingIndex(appContext)
        getAdverbIndex(appContext)
        getConnectorIndex(appContext)
        getSpokenFillersIndex(appContext)
        getMimeticIndex(appContext)
        getPassiveIndex(appContext)
        getBasicMeaningIndex()
        getHangulIndex()
        getIrregularIndex()
        getCounterIndex()
        getBatchimIndex()
        getPronounIndex()
        getSpeechLevelIndex(appContext)
        getShortenedIndex(appContext)
        getHanjaIndex(appContext)
        getCollocationIndex(appContext)
        getSpacingIndex(appContext)
        getNounModIndex(appContext)
        getDemonstrativeIndex(appContext)
        getLoanwordIndex(appContext)
        getSentenceBuildingIndex(appContext)
        getDialogueIndex(appContext)
        getQuizIndex(appContext)
        getRealLifeLabelIndex()
        getHelplineIndex()
        getVerbTransformerIndex()
        // Build persistent SQLite FTS4 search index once on disk for instant cross-restart searches
        currentCoroutineContext().ensureActive()
        PersistentSearchIndex.ensureBuilt(appContext)
        Unit
    }

    private fun applyRankingBoost(
        baseScore: Int,
        usageKey: String,
        importance: Int,
        sortMode: SearchSortMode
    ): Int {
        if (baseScore <= 0) return 0
        return when (sortMode) {
            SearchSortMode.RELEVANCE -> {
                // Bounded tie-breaker (0..8) — popularity never outranks a higher relevance tier
                baseScore + SearchUsageStore.tieBreakBoost(usageKey)
            }
            SearchSortMode.IMPORTANCE -> {
                // Keeps relevance tier sanity while elevating core textbook/vocab/grammar items
                val impBonus = (importance / 3).coerceIn(0, 35)
                baseScore + impBonus + SearchUsageStore.tieBreakBoost(usageKey)
            }
            SearchSortMode.POPULARITY -> {
                // Prioritizes frequently/recently opened items among matched results only
                val popBonus = (SearchUsageStore.popularityScore(usageKey) * 18.0).toInt().coerceIn(0, 120)
                baseScore + popBonus
            }
        }
    }

    private fun scorePersistedDoc(
        doc: PersistedSearchDoc,
        plan: SearchQueryPlan,
        sortMode: SearchSortMode
    ): Int {
        val qLower = plan.qLower
        val tL = doc.title.lowercase()
        val sL = doc.subtitle.lowercase()
        var base = when {
            plan.qChoseong.isNotEmpty() -> when {
                doc.choseong == plan.qChoseong -> 96
                doc.choseong.startsWith(plan.qChoseong) -> 86
                doc.choseong.contains(plan.qChoseong) -> 68
                else -> 0
            }
            tL == qLower -> 140
            sL == qLower -> 118
            tL.startsWith(qLower) -> 108
            sL.startsWith(qLower) -> 92
            tL.contains(qLower) -> 80
            sL.contains(qLower) -> 64
            doc.body.lowercase().contains(qLower) -> 38
            plan.tokens.size > 1 && allTokensPresent("$tL\n$sL\n${doc.body.lowercase()}", plan.tokens) -> 28
            else -> 18 // matched by FTS4 prefix token
        }
        if (base <= 0) return 0
        val usageKey = "${doc.source}:${doc.sourceKey}"
        return applyRankingBoost(base, usageKey, doc.importance, sortMode)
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
        onProgress: (String) -> Unit = {},
        sortMode: SearchSortMode = SearchSortMode.RELEVANCE
    ): DeepSearchResults = withContext(Dispatchers.Default) {
        val plan = SearchQueryPlan(rawQuery)
        val q = plan.qRaw
        if (q.isEmpty()) return@withContext DeepSearchResults()
        SearchUsageStore.ensureLoaded(context)
        val qLower = plan.qLower
        val tokens = plan.tokens

        // Parallel search across all study datasets (excluding Library Books & Practice Time/Price)
        val appContext = context.applicationContext
        val chapters = BookMeaningsDataLoader.chapters

        coroutineScope {
            val vocabJob = async {
                val indexed = getVocabIndex(allVocabulary)
                val scored = ArrayList<ScoredHit<VocabularyWord>>(64)
                for (i in indexed.indices) {
                    if ((i and 511) == 0) currentCoroutineContext().ensureActive()
                    val entry = indexed[i]
                    val base = scoreEntry(entry, plan)
                    if (base > 0) {
                        val w = entry.item
                        val ranked = applyRankingBoost(base, "vocab:${w.id}", 90, sortMode)
                        scored.add(ScoredHit(ranked, entry.primaryLength, w))
                    }
                }
                val sorted = unwrapSorted(scored)
                val snippets = HashMap<String, String>()
                val limit = sorted.size.coerceAtMost(40)
                for (i in 0 until limit) {
                    val w = sorted[i]
                    val visible = "${w.koreanRaw} ${w.nepaliMeaning} ${w.englishMeaning}"
                    findHiddenMatchSnippet(
                        visibleText = visible,
                        qLower = qLower,
                        tokens = tokens,
                        candidates = listOf(
                            "Roman" to w.romanization,
                            "Note" to w.notes,
                            "Category" to w.categoryId
                        )
                    )?.let { snippets[w.id] = it }
                }
                sorted to snippets
            }

            val grammarJob = async {
                val indexed = getGrammarIndex(allGrammar)
                val scored = ArrayList<ScoredHit<GrammarItem>>(64)
                for (i in indexed.indices) {
                    if ((i and 511) == 0) currentCoroutineContext().ensureActive()
                    val entry = indexed[i]
                    val base = scoreEntry(entry, plan)
                    if (base > 0) {
                        val item = entry.item
                        val ranked = applyRankingBoost(base, "grammar:${item.id}", 92, sortMode)
                        scored.add(ScoredHit(ranked, entry.primaryLength, item))
                    }
                }
                val sorted = unwrapSorted(scored)
                val snippets = HashMap<String, String>()
                val limit = sorted.size.coerceAtMost(40)
                for (i in 0 until limit) {
                    val item = sorted[i]
                    val visible = "${item.koreanWord} ${item.primaryNepaliMeaning} ${item.primaryEnglishMeaning}"
                    if (visible.lowercase().contains(qLower)) continue
                    val candidates = ArrayList<Pair<String, String>>(10)
                    for (ex in item.examples) {
                        if (ex.korean.isNotBlank() || ex.nepali.isNotBlank()) {
                            candidates.add("Example" to "${ex.korean} — ${ex.nepali}")
                        }
                    }
                    if (item.synonyms.isNotEmpty()) candidates.add("Similar" to item.synonyms.joinToString(", "))
                    if (item.antonyms.isNotEmpty()) candidates.add("Opposite" to item.antonyms.joinToString(", "))
                    if (item.allRelatedWords.isNotEmpty()) candidates.add("Related" to item.allRelatedWords.joinToString(", "))
                    for (m in item.meanings) {
                        if (m.nepaliMeaning.isNotBlank()) candidates.add("Meaning" to m.nepaliMeaning)
                        if (m.englishMeaning.isNotBlank()) candidates.add("Meaning" to m.englishMeaning)
                        if (m.nepaliDefinition.isNotBlank()) candidates.add("Guide" to m.nepaliDefinition)
                    }
                    if (item.primaryNepaliDefinition.isNotBlank()) candidates.add("Guide" to item.primaryNepaliDefinition)
                    if (item.explanation.isNotBlank()) candidates.add("Explanation" to item.explanation)
                    if (item.topic.isNotBlank()) candidates.add("Topic" to item.topic)
                    if (item.category.isNotBlank()) candidates.add("Category" to item.category)
                    findHiddenMatchSnippet(visible, qLower, tokens, candidates)?.let { snippets[item.id] = it }
                }
                sorted to snippets
            }

            val extWordsJob = async {
                val everyday = everydayWordsInput.ifEmpty { ExtendedWordsDataLoader.loadEverydayWords(appContext) }
                val antonyms = antonymsInput.ifEmpty { ExtendedWordsDataLoader.loadAntonyms(appContext) }
                val synonyms = synonymsInput.ifEmpty { ExtendedWordsDataLoader.loadSynonyms(appContext) }
                val homonyms = homonymsInput.ifEmpty { ExtendedWordsDataLoader.loadHomonyms(appContext) }
                val multiMeanings = multiMeaningsInput.ifEmpty { ExtendedWordsDataLoader.loadMultiMeanings(appContext) }
                val extVerbs = extendedVerbsInput.ifEmpty { ExtendedWordsDataLoader.loadVerbs(appContext) }

                val evPair = everydaySlot.value?.takeIf { it.first == everyday.size }
                    ?: (everyday.size to everyday.map { w ->
                        buildIndexedEntry(w, w.korean, "${w.english}\n${w.nepali}", primaryLength = w.korean.length)
                    }).also { everydaySlot.value = it }

                val antPair = antonymSlot.value?.takeIf { it.first == antonyms.size }
                    ?: (antonyms.size to antonyms.map { p ->
                        buildIndexedEntry(p, "${p.firstWord} ${p.secondWord}", "${p.firstEnglish} ${p.secondEnglish}\n${p.firstNepali} ${p.secondNepali}")
                    }).also { antonymSlot.value = it }

                val synPair = synonymSlot.value?.takeIf { it.first == synonyms.size }
                    ?: (synonyms.size to synonyms.map { g ->
                        buildIndexedEntry(g, g.synonyms.joinToString(" "), "${g.english}\n${g.nepali}")
                    }).also { synonymSlot.value = it }

                val homPair = homonymSlot.value?.takeIf { it.first == homonyms.size }
                    ?: (homonyms.size to homonyms.map { g ->
                        buildIndexedEntry(g, "${g.word} ${g.words.joinToString(" ")}", g.meanings.joinToString("\n") { "${it.korean} ${it.english} ${it.nepali}" }, primaryLength = g.word.length, choseongSource = g.word)
                    }).also { homonymSlot.value = it }

                val mulPair = multiMeaningSlot.value?.takeIf { it.first == multiMeanings.size }
                    ?: (multiMeanings.size to multiMeanings.map { m ->
                        buildIndexedEntry(m, m.word, m.meanings.joinToString("\n") { "${it.english} ${it.nepali}" }, primaryLength = m.word.length)
                    }).also { multiMeaningSlot.value = it }

                val verbPair = extVerbSlot.value?.takeIf { it.first == extVerbs.size }
                    ?: (extVerbs.size to extVerbs.map { v ->
                        buildIndexedEntry(v, v.korean, "${v.english}\n${v.nepali}", extraAllRaw = v.initialConsonant, primaryLength = v.korean.length)
                    }).also { extVerbSlot.value = it }

                val evOut = scoreAndUnwrap(evPair.second, plan) { e, _ -> e.item }
                val antOut = scoreAndUnwrap(antPair.second, plan) { e, _ -> e.item }
                val synOut = scoreAndUnwrap(synPair.second, plan) { e, _ -> e.item }
                val homOut = scoreAndUnwrap(homPair.second, plan) { e, _ -> e.item }
                val mulOut = scoreAndUnwrap(mulPair.second, plan) { e, _ -> e.item }
                val verbSnippets = HashMap<String, String>()
                val verbOut = scoreAndUnwrap(verbPair.second, plan) { e, _ ->
                    val v = e.item
                    findHiddenMatchSnippet(
                        "${v.korean} ${v.nepali} ${v.english}",
                        qLower, tokens,
                        listOf("Consonant" to v.initialConsonant)
                    )?.let { verbSnippets["${v.korean}|${v.english}"] = it }
                    v
                }

                ExtWordsBundle(evOut, antOut, synOut, homOut, mulOut, verbOut, verbSnippets)
            }

            val bookWordsJob = async(Dispatchers.IO) {
                val indexed = getBookWordIndex(appContext)
                val grouped = LinkedHashMap<String, Pair<Int, MutableList<BookWordSearchHit>>>()
                for (i in indexed.indices) {
                    if ((i and 511) == 0) currentCoroutineContext().ensureActive()
                    val e = indexed[i]
                    val sc = scoreEntry(e, plan)
                    if (sc > 0) {
                        val hit = e.item
                        val key = hit.word.korean.trim().lowercase()
                        val existing = grouped[key]
                        if (existing == null) {
                            grouped[key] = sc to mutableListOf(hit)
                        } else {
                            existing.second.add(hit)
                            if (sc > existing.first) grouped[key] = sc to existing.second
                        }
                    }
                }
                val scored = ArrayList<ScoredHit<BookWordSearchHit>>(grouped.size)
                var directCount = 0
                var fuzzyCount = 0
                for ((sc, group) in grouped.values) {
                    if (sc >= 23) directCount++ else fuzzyCount++
                    val preferredFirst = group.firstOrNull { it.chapterNumber != null } ?: group.first()
                    val ranked = applyRankingBoost(sc, "bookword:${preferredFirst.word.korean}", 84, sortMode)
                    val chapterRefs = group
                        .asSequence()
                        .map { BookChapterRef(it.chapterNumber, it.chapterTitle) }
                        .distinctBy { it.chapterNumber to it.chapterTitle }
                        .let { refs ->
                            val realChapters = refs.filter { it.chapterNumber != null }.toList()
                            realChapters.ifEmpty { refs.toList() }
                        }
                    scored.add(
                        ScoredHit(
                            ranked,
                            preferredFirst.word.korean.length,
                            preferredFirst.copy(foundInChapters = chapterRefs, matchSnippet = null)
                        )
                    )
                }
                val sorted = if (directCount >= 5 && fuzzyCount > 18) {
                    val trimmed = ArrayList<ScoredHit<BookWordSearchHit>>(directCount + 18)
                    var keptFuzzy = 0
                    for (h in scored) {
                        if (h.score >= 23) trimmed.add(h)
                        else if (keptFuzzy < 18) {
                            trimmed.add(h)
                            keptFuzzy++
                        }
                    }
                    unwrapSorted(trimmed)
                } else {
                    unwrapSorted(scored)
                }
                // Populate hidden chapter match snippets only for top 32 visible hits
                if (sorted.isEmpty()) sorted else {
                    val out = sorted.toMutableList()
                    val limit = out.size.coerceAtMost(32)
                    for (i in 0 until limit) {
                        val h = out[i]
                        val visible = "${h.word.korean} ${h.word.nepali} ${h.word.english}"
                        if (!visible.lowercase().contains(qLower)) {
                            val snippet = findHiddenMatchSnippet(
                                visible, qLower, tokens,
                                h.foundInChapters.map { "Chapter" to it.chapterTitle }
                            )
                            if (snippet != null) out[i] = h.copy(matchSnippet = snippet)
                        }
                    }
                    out
                }
            }

            val pdfJob = async(Dispatchers.IO) {
                // Fast persistent disk path right after app reopen (zero epstopik_index.json re-parsing!)
                if (bookPdfSlot.value == null && PersistentSearchIndex.isIndexBuilt(appContext) && !plan.hasIncompleteJamo) {
                    val docs = PersistentSearchIndex.querySource(appContext, PersistentSearchIndex.SRC_PDF, q, limit = 120)
                    val chMap = chapters.associateBy { it.chapterNumber }
                    val bestPerPage = HashMap<Long, ScoredHit<BookPdfSearchHit>>(32)
                    for (d in docs) {
                        val chNum = d.extraIntA
                        val pdfPage = d.extraIntB
                        val ch = chMap[chNum] ?: continue
                        val sc = scorePersistedDoc(d, plan, sortMode)
                        if (sc <= 0) continue
                        val key = chapterPageKey(chNum, pdfPage)
                        val existing = bestPerPage[key]
                        if (existing == null || sc > existing.score) {
                            val parts = d.extraText.split("|")
                            val printedPage = parts.getOrNull(0)?.toIntOrNull()
                                ?: BookPdfPageMapper.toPrintedPageOrNull(chNum, pdfPage)
                            val bookNum = parts.getOrNull(1)?.toIntOrNull()
                                ?: BookPdfPageMapper.bookNumberForChapter(chNum)
                            val snippet = extractExactSentence(d.body, qLower, tokens, maxChars = 190)
                            bestPerPage[key] = ScoredHit(
                                score = sc,
                                tieLen = d.title.length,
                                item = BookPdfSearchHit(
                                    chapter = ch,
                                    isDownloaded = chNum in 1..60 && BookMeaningsDataLoader.isPdfDownloaded(appContext, chNum),
                                    pageNumber = pdfPage,
                                    snippet = snippet,
                                    matchedInTitleOnly = false,
                                    printedPageNumber = printedPage,
                                    bookNumber = bookNum,
                                    paragraphIndex = d.extraIntC
                                )
                            )
                        }
                    }
                    return@async unwrapSorted(bestPerPage.values.toMutableList()) to chapters.size.coerceAtLeast(1)
                }
                val bundle = getBookPdfIndex(appContext)
                val titleScores = HashMap<Int, Int>()
                for (te in bundle.chapterTitleEntries) {
                    val sc = scoreEntry(te, plan)
                    if (sc > 0) titleScores[te.item.chapterNumber] = sc
                }

                val downloadedFlags = BooleanArray(61)
                var downloadedCount = 0
                for (ch in chapters) {
                    val num = ch.chapterNumber
                    if (num in 1..60 && BookMeaningsDataLoader.isPdfDownloaded(appContext, num)) {
                        downloadedFlags[num] = true
                        downloadedCount++
                    }
                }

                val bestPerPage = HashMap<Long, ScoredHit<BookPdfSearchHit>>(64)
                val matchedChapters = HashSet<Int>()
                val fuzzyThreshold = 23

                val pEntries = bundle.paragraphEntries
                for (i in pEntries.indices) {
                    if ((i and 511) == 0) currentCoroutineContext().ensureActive()
                    val entry = pEntries[i]
                    val sc = scoreEntry(entry, plan)
                    if (sc > 0) {
                        val rec = entry.item
                        val ch = bundle.chaptersByNumber[rec.chapterNumber] ?: continue
                        val titleMatched = titleScores.containsKey(rec.chapterNumber)
                        val finalScore = if (titleMatched) sc + 20 else sc
                        val pageKey = chapterPageKey(rec.chapterNumber, rec.pdfPageNumber)
                        val existing = bestPerPage[pageKey]
                        if (existing == null || finalScore > existing.score) {
                            matchedChapters.add(rec.chapterNumber)
                            val snippet = extractExactSentence(rec.text, qLower, tokens, maxChars = 190)
                            bestPerPage[pageKey] = ScoredHit(
                                score = finalScore,
                                tieLen = entry.primaryLength,
                                item = BookPdfSearchHit(
                                    chapter = ch,
                                    isDownloaded = rec.chapterNumber in 1..60 && downloadedFlags[rec.chapterNumber],
                                    pageNumber = rec.pdfPageNumber,
                                    snippet = snippet,
                                    matchedInTitleOnly = false,
                                    printedPageNumber = rec.printedPageNumber,
                                    bookNumber = rec.bookNumber,
                                    paragraphIndex = rec.paragraphIndex
                                )
                            )
                        }
                    }
                }

                val pdfHits = ArrayList<ScoredHit<BookPdfSearchHit>>(bestPerPage.size + 8)
                var directCount = 0
                var fuzzyCount = 0
                for (hit in bestPerPage.values) {
                    if (hit.score >= fuzzyThreshold) directCount++ else fuzzyCount++
                    pdfHits.add(hit)
                }

                // Search PDF content strictly via the prebuilt offline epstopik_index.json index.
                // Never perform live PDF text extraction; silently skip any pages absent from the index.
                for (ch in chapters) {
                    currentCoroutineContext().ensureActive()
                    val chNum = ch.chapterNumber
                    val isDownloaded = chNum in 1..60 && downloadedFlags[chNum]
                    val titleScore = titleScores[chNum]
                    if (titleScore != null && chNum !in matchedChapters) {
                        if (titleScore >= fuzzyThreshold) directCount++ else fuzzyCount++
                        pdfHits.add(
                            ScoredHit(
                                score = if (titleScore >= fuzzyThreshold) 70 else titleScore,
                                tieLen = chNum shl 10,
                                item = BookPdfSearchHit(
                                    chapter = ch,
                                    isDownloaded = isDownloaded,
                                    pageNumber = null,
                                    snippet = "${ch.nepaliTitle} • ${ch.englishTitle}",
                                    matchedInTitleOnly = true,
                                    printedPageNumber = null,
                                    bookNumber = BookPdfPageMapper.bookNumberForChapter(chNum)
                                )
                            )
                        )
                    }
                }

                val sortedHits = if (directCount >= 5 && fuzzyCount > 18) {
                    val trimmed = ArrayList<ScoredHit<BookPdfSearchHit>>(directCount + 18)
                    var keptFuzzy = 0
                    for (h in pdfHits) {
                        if (h.score >= fuzzyThreshold) {
                            trimmed.add(h)
                        } else if (keptFuzzy < 18) {
                            trimmed.add(h)
                            keptFuzzy++
                        }
                    }
                    unwrapSorted(trimmed)
                } else {
                    unwrapSorted(pdfHits)
                }
                sortedHits to bundle.chapterTitleEntries.size.coerceAtLeast(downloadedCount).coerceAtLeast(1)
            }

            val phrasesJob = async(Dispatchers.IO) {
                val (phraseCatCount, indexed) = getPhraseIndex(appContext)
                val sorted = scoreAndUnwrap(indexed, plan) { e, _ -> e.item }
                val limit = sorted.size.coerceAtMost(32)
                val out = if (sorted.isEmpty()) sorted else {
                    val m = sorted.toMutableList()
                    for (i in 0 until limit) {
                        val h = m[i]
                        val vis = "${h.phrase.korean} ${h.phrase.english}"
                        if (!vis.lowercase().contains(qLower)) {
                            val snippet = findHiddenMatchSnippet(vis, qLower, tokens, listOf("Topic" to h.categoryTitle))
                            if (snippet != null) m[i] = h.copy(matchSnippet = snippet)
                        }
                    }
                    m
                }
                out to phraseCatCount
            }

            // Culture & Information (60 chapters) via persistent SQLite index (zero JSON re-parse on reopen!)
            val cultureJob = async(Dispatchers.IO) {
                val scored = ArrayList<ScoredHit<CultureInfoSearchHit>>(16)
                if (PersistentSearchIndex.isIndexBuilt(appContext)) {
                    val docs = PersistentSearchIndex.querySource(appContext, PersistentSearchIndex.SRC_CULTURE, q, limit = 60)
                    for (d in docs) {
                        val sc = scorePersistedDoc(d, plan, sortMode)
                        if (sc > 0) {
                            val snippet = extractExactSentence(d.body.ifBlank { d.extraText }, qLower, tokens, maxChars = 180)
                            val parts = d.subtitle.split(" • ")
                            scored.add(
                                ScoredHit(
                                    sc,
                                    d.extraIntA,
                                    CultureInfoSearchHit(
                                        chapterNumber = d.extraIntA,
                                        title = d.title,
                                        titleNepali = parts.getOrNull(0).orEmpty(),
                                        titleEnglish = parts.getOrNull(1).orEmpty(),
                                        wordCount = d.extraIntB,
                                        snippet = snippet
                                    )
                                )
                            )
                        }
                    }
                } else {
                    // Fallback before first index build completes: search lightweight index JSON + matching passages
                    val summaries = CultureInfoRepository.loadIndex(appContext)
                    for (s in summaries) {
                        val hay = "${s.title} ${s.titleNepali} ${s.titleEnglish} ${s.preview}".lowercase()
                        val cho = if (plan.qChoseong.isNotEmpty()) SearchIntelligence.extractChoseong("${s.title} ${s.preview}") else ""
                        val sc = when {
                            plan.qChoseong.isNotEmpty() -> if (cho.contains(plan.qChoseong)) 72 else 0
                            hay.contains(qLower) -> if (s.title.lowercase().contains(qLower)) 96 else 64
                            plan.tokens.size > 1 && allTokensPresent(hay, plan.tokens) -> 40
                            else -> 0
                        }
                        if (sc > 0) {
                            val ranked = applyRankingBoost(sc, "culture:${s.chapterNumber}", 76, sortMode)
                            scored.add(
                                ScoredHit(
                                    ranked,
                                    s.chapterNumber,
                                    CultureInfoSearchHit(
                                        chapterNumber = s.chapterNumber,
                                        title = s.title,
                                        titleNepali = s.titleNepali,
                                        titleEnglish = s.titleEnglish,
                                        wordCount = s.wordCount,
                                        snippet = s.preview
                                    )
                                )
                            )
                        }
                    }
                }
                unwrapSorted(scored)
            }

            // Sentence Library (1,122 sentences) via persistent SQLite index (zero JSON re-parse on reopen!)
            val sentenceLibJob = async(Dispatchers.IO) {
                val scored = ArrayList<ScoredHit<SentenceLibrarySearchHit>>(32)
                if (PersistentSearchIndex.isIndexBuilt(appContext)) {
                    val docs = PersistentSearchIndex.querySource(appContext, PersistentSearchIndex.SRC_SENTENCE, q, limit = 80)
                    for (d in docs) {
                        val sc = scorePersistedDoc(d, plan, sortMode)
                        if (sc > 0) {
                            val meta = d.extraText.split("|")
                            scored.add(
                                ScoredHit(
                                    sc,
                                    d.title.length,
                                    SentenceLibrarySearchHit(
                                        id = d.sourceKey,
                                        level = meta.getOrNull(1).orEmpty(),
                                        korean = d.title,
                                        english = meta.getOrNull(0).orEmpty(),
                                        nepali = d.subtitle,
                                        grammar = meta.getOrNull(2).orEmpty()
                                    )
                                )
                            )
                        }
                    }
                } else {
                    val summaries = SentenceLibraryRepository.loadSummaries(appContext)
                    for (s in summaries) {
                        val sc = when {
                            plan.qChoseong.isNotEmpty() -> {
                                val cho = SearchIntelligence.extractChoseong(s.korean)
                                if (cho.contains(plan.qChoseong)) 72 else 0
                            }
                            s.searchLower.contains(qLower) -> when {
                                s.korean.lowercase() == qLower -> 140
                                s.korean.lowercase().startsWith(qLower) -> 104
                                s.korean.lowercase().contains(qLower) -> 80
                                s.nepali.lowercase().contains(qLower) -> 66
                                else -> 50
                            }
                            plan.tokens.size > 1 && allTokensPresent(s.searchLower, plan.tokens) -> 36
                            else -> 0
                        }
                        if (sc > 0) {
                            val ranked = applyRankingBoost(sc, "sentence:${s.id}", 82, sortMode)
                            scored.add(
                                ScoredHit(
                                    ranked,
                                    s.korean.length,
                                    SentenceLibrarySearchHit(
                                        id = s.id,
                                        level = s.level,
                                        korean = s.korean,
                                        english = s.english,
                                        nepali = s.nepali,
                                        grammar = s.grammar
                                    )
                                )
                            )
                        }
                    }
                }
                unwrapSorted(scored)
            }

            val referenceJob = async {
                // Irregular verbs (pre-indexed)
                val irregularScored = ArrayList<ScoredHit<IrregularSearchHit>>()
                for (grp in getIrregularIndex()) {
                    var matchedChild = false
                    for (ve in grp.verbs) {
                        val sc = scoreEntry(ve, plan)
                        if (sc > 0) {
                            irregularScored.add(ScoredHit(sc, ve.primaryLength, IrregularSearchHit(category = grp.category, verb = ve.item)))
                            matchedChild = true
                        }
                    }
                    for (ee in grp.exceptions) {
                        val sc = scoreEntry(ee, plan)
                        if (sc > 0) {
                            irregularScored.add(ScoredHit(sc, ee.primaryLength, IrregularSearchHit(category = grp.category, exception = ee.item)))
                            matchedChild = true
                        }
                    }
                    if (!matchedChild) {
                        val sc = scoreEntry(grp.ruleEntry, plan)
                        if (sc > 0) {
                            val cat = grp.category
                            val snippet = findHiddenMatchSnippet(
                                "${cat.koreanTitle} ${cat.shortExample} ${cat.fullRuleNepali}",
                                qLower, tokens, grp.ruleCandidates
                            ) ?: cat.summaryRule
                            irregularScored.add(ScoredHit(sc, cat.koreanTitle.length, IrregularSearchHit(category = cat, ruleNoteMatch = snippet)))
                        }
                    }
                }

                // Counters (pre-indexed)
                val counterBundle = getCounterIndex()
                val counterScored = ArrayList<ScoredHit<CounterSearchHit>>()
                for (ce in counterBundle.itemEntries) {
                    val sc = scoreEntry(ce, plan)
                    if (sc > 0) {
                        val c = ce.item
                        val formsJoined = c.forms.joinToString(" • ")
                        val exampleText = c.examples.joinToString("\n") { "${it.first} — ${it.second}" }
                        val visible = "${c.unit} ${c.title} ${c.ruleDescription} ${c.forms.take(3).joinToString(" ")}"
                        val snippet = findHiddenMatchSnippet(
                            visible, qLower, tokens,
                            listOf(
                                "Example" to exampleText,
                                "Note" to c.specialNote,
                                "Forms" to formsJoined,
                                "Category" to c.category
                            )
                        )
                        counterScored.add(ScoredHit(sc, c.unit.length, CounterSearchHit(item = c, matchSnippet = snippet)))
                    }
                }
                for (qme in counterBundle.quickMapEntries) {
                    val sc = scoreEntry(qme, plan)
                    if (sc > 0) counterScored.add(ScoredHit(sc, qme.primaryLength, CounterSearchHit(quickMapPair = qme.item)))
                }

                // Batchim (pre-indexed)
                val batchimScored = ArrayList<ScoredHit<BatchimSearchHit>>()
                for (bg in getBatchimIndex()) {
                    var matchedWord = false
                    for (we in bg.words) {
                        val sc = scoreEntry(we, plan)
                        if (sc > 0) {
                            val (grpLabel, word) = we.item
                            val snippet = findHiddenMatchSnippet(
                                "${word.korean} ${word.pronounced} ${word.nepali} ${word.english}",
                                qLower, tokens,
                                listOf("Note" to word.note, "Group" to grpLabel)
                            )
                            batchimScored.add(
                                ScoredHit(
                                    sc,
                                    word.korean.length,
                                    BatchimSearchHit(rule = bg.rule, groupConsonant = grpLabel, word = word, matchSnippet = snippet)
                                )
                            )
                            matchedWord = true
                        }
                    }
                    if (!matchedWord) {
                        val sc = scoreEntry(bg.ruleEntry, plan)
                        if (sc > 0) {
                            val rule = bg.rule
                            val snippet = findHiddenMatchSnippet(
                                "${rule.title} ${rule.koreanBadge} ${rule.summary}",
                                qLower, tokens, bg.ruleCandidates
                            ) ?: rule.summary
                            batchimScored.add(ScoredHit(sc, rule.title.length, BatchimSearchHit(rule = rule, ruleSnippet = snippet)))
                        }
                    }
                }

                // Basic meanings & Hangul
                val basicOut = scoreAndUnwrap(getBasicMeaningIndex(), plan) { e, _ ->
                    val entry = e.item.entry
                    val snippet = findHiddenMatchSnippet(
                        "${entry.korean} ${entry.nepali} ${entry.english}",
                        qLower, tokens,
                        listOf("Section" to entry.sectionTitle)
                    )
                    e.item.copy(matchSnippet = snippet)
                }
                val hangulOut = scoreAndUnwrap(getHangulIndex(), plan) { e, _ -> e.item }

                ReferenceBundle(
                    unwrapSorted(irregularScored),
                    unwrapSorted(counterScored),
                    unwrapSorted(batchimScored),
                    basicOut,
                    hangulOut
                )
            }

            val markdownGuidesJob = async(Dispatchers.IO) {
                val confusing = searchTenseGuide("confusing", ConfusingGrammarLoader.loadGuide(appContext).chapters, plan, ::ConfusingGrammarSearchHit)
                val tense = searchTenseGuide("tense", TenseDataLoader.loadGuide(appContext).chapters, plan, ::TenseChapterSearchHit)
                val questions = searchTenseGuide("questions", QuestionsGuideLoader.loadGuide(appContext).chapters, plan, ::QuestionChapterSearchHit)
                val particles = searchTenseGuide("particles", ParticlesGuideLoader.loadGuide(appContext).chapters, plan, ::ParticleChapterSearchHit)
                val negation = searchTenseGuide("negation", NegationGuideLoader.loadGuide(appContext).chapters, plan, ::NegationChapterSearchHit)
                val honorifics = searchTenseGuide("honorifics", HonorificsGuideLoader.loadGuide(appContext).chapters, plan, ::HonorificChapterSearchHit)
                val indirect = searchTenseGuide("indirect", IndirectSpeechGuideLoader.loadGuide(appContext).chapters, plan, ::IndirectSpeechSearchHit)
                val nuance = searchTenseGuide("nuance", NuanceEndingsGuideLoader.loadGuide(appContext).chapters, plan, ::NuanceEndingsSearchHit)
                val auxiliary = searchTenseGuide("auxiliary", AuxiliaryVerbsGuideLoader.loadGuide(appContext).chapters, plan, ::AuxiliaryVerbsSearchHit)
                val address = searchTenseGuide("address", AddressTermsGuideLoader.loadGuide(appContext).chapters, plan, ::AddressTermsSearchHit)

                val pronounScored = ArrayList<ScoredHit<PronounUsageSearchHit>>()
                for (pc in getPronounIndex()) {
                    val sc = scoreEntry(pc.fullEntry, plan)
                    if (sc > 0) {
                        val matchedSeg = pc.segments.drop(2).firstOrNull { matchFields(plan, it) }
                        val snippet = matchedSeg?.let { extractExactSentence(it, qLower, tokens, maxChars = 220) }
                            ?: pc.chapter.subtitleNe
                        pronounScored.add(ScoredHit(sc, pc.chapter.titleNe.length, PronounUsageSearchHit(pc.chapterIndex, pc.chapter, snippet)))
                    }
                }

                MarkdownGuidesBundle(
                    confusing, tense, questions, particles, negation, honorifics,
                    indirect, nuance, auxiliary, address, unwrapSorted(pronounScored)
                )
            }

            val practicalJob = async(Dispatchers.IO) {
                val fillers = scoreAndUnwrap(getSpokenFillersIndex(appContext), plan) { e, _ ->
                    val item = e.item
                    val snippet = findHiddenMatchSnippet(
                        "${item.expression} ${item.nepali} ${item.english}",
                        qLower, tokens,
                        listOf("Context" to item.searchableText, "Category" to item.category)
                    )
                    SpokenFillersSearchHit(item, snippet)
                }

                val mimetics = scoreAndUnwrap(getMimeticIndex(appContext), plan) { e, _ ->
                    val item = e.item
                    val cands = buildList {
                        for (ex in item.examples) add("Example" to "${ex.korean} — ${ex.nepali} (${ex.english})")
                        add("Situation" to item.situation)
                        add("Category" to item.category)
                    }
                    val snippet = findHiddenMatchSnippet(
                        "${item.expression} ${item.nepali} ${item.english}",
                        qLower, tokens, cands
                    )
                    MimeticIdiomsChapterSearchHit(item, snippet)
                }

                val passive = scoreAndUnwrap(getPassiveIndex(appContext), plan) { e, _ ->
                    val item = e.item
                    val cands = buildList {
                        for (ex in item.examples) add("Example" to "${ex.korean} — ${ex.nepali} (${ex.english})")
                        add("Base" to item.baseEnglish)
                        add("Type" to item.type)
                    }
                    val snippet = findHiddenMatchSnippet(
                        "${item.displayTitle} ${item.baseNepali} ${item.derivedNepali} ${item.derivedEnglish}",
                        qLower, tokens, cands
                    )
                    PassiveCausativeSearchHit(item, snippet)
                }

                val survival = scoreAndUnwrap(getSurvivalIndex(appContext), plan) { e, _ ->
                    val h = e.item
                    val p = h.phrase
                    val snippet = findHiddenMatchSnippet(
                        "${p.korean} ${p.nepali} ${p.english} ${h.category.badge} ${h.scenarioTitle}",
                        qLower, tokens,
                        listOf("Tip" to p.tip, "Guide" to h.category.title)
                    )
                    h.copy(matchSnippet = snippet)
                }

                val texting = scoreAndUnwrap(getTextingIndex(appContext), plan) { e, _ ->
                    val entry = e.item
                    val cands = buildList {
                        add("Note" to entry.note)
                        for (ex in entry.examples) add("Example" to "${ex.korean} — ${ex.english}")
                    }
                    val snippet = findHiddenMatchSnippet(
                        "${entry.shorthand} ${entry.fullForm} ${entry.english} ${entry.nepali}",
                        qLower, tokens, cands
                    )
                    TextingShorthandSearchHit(entry, snippet)
                }

                val proverbs = scoreAndUnwrap(getProverbIndex(appContext), plan) { e, _ ->
                    val entry = e.item
                    val cands = buildList {
                        if (entry.literalMeaning.isNotBlank()) add("Literal" to entry.literalMeaning)
                        if (entry.nepaliMessage.isNotBlank()) add("Note" to entry.nepaliMessage)
                        for (ex in entry.examples) add("Example" to "${ex.korean} — ${ex.english} (${ex.nepali})")
                        add("Category" to entry.category.label)
                    }
                    val snippet = findHiddenMatchSnippet(
                        "${entry.number}. ${entry.korean} ${entry.englishMeaning} ${entry.nepaliMeaning}",
                        qLower, tokens, cands
                    )
                    ProverbSearchHit(entry, snippet)
                }

                val adverbs = scoreAndUnwrap(getAdverbIndex(appContext), plan) { e, _ ->
                    val entry = e.item
                    val firstEx = entry.examples.firstOrNull()?.let { "${it.korean} — ${it.nepali}" } ?: entry.explanationNepali
                    val cands = buildList {
                        for (ex in entry.examples) add("Example" to "${ex.korean} — ${ex.nepali}")
                        add("Note" to entry.explanationNepali)
                    }
                    val snippet = findHiddenMatchSnippet(
                        "${entry.korean} ${entry.nepaliMeaning} $firstEx",
                        qLower, tokens, cands
                    )
                    StudyWordSearchHit(entry, isConnector = false, matchSnippet = snippet)
                }

                val connectors = scoreAndUnwrap(getConnectorIndex(appContext), plan) { e, _ ->
                    val entry = e.item
                    val firstEx = entry.examples.firstOrNull()?.let { "${it.korean} — ${it.nepali}" } ?: entry.explanationNepali
                    val cands = buildList {
                        for (ex in entry.examples) add("Example" to "${ex.korean} — ${ex.nepali}")
                        add("Note" to entry.explanationNepali)
                    }
                    val snippet = findHiddenMatchSnippet(
                        "${entry.korean} ${entry.nepaliMeaning} $firstEx",
                        qLower, tokens, cands
                    )
                    StudyWordSearchHit(entry, isConnector = true, matchSnippet = snippet)
                }

                PracticalBundle(fillers, mimetics, passive, survival, texting, proverbs, adverbs, connectors)
            }

            val othersJob = async(Dispatchers.IO) {
                currentCoroutineContext().ensureActive()

                // Speech levels
                val speechScored = ArrayList<ScoredHit<SpeechLevelSearchHit>>()
                for (grp in getSpeechLevelIndex(appContext)) {
                    var matchedItem = false
                    for (ie in grp.items) {
                        val sc = scoreEntry(ie, plan)
                        if (sc > 0) {
                            val (idx, item) = ie.item
                            val exText = item.examples.joinToString("\n") { "${it.korean} — ${it.nepali}" }
                            val vis = "${item.label} ${item.form} ${item.nepali} ${item.situation} ${item.exampleKorean} ${item.exampleNepali}"
                            val snippet = findHiddenMatchSnippet(vis, qLower, tokens, listOf("Example" to exText, "Rule" to grp.section.ruleNepali))
                            speechScored.add(ScoredHit(sc, item.label.length, SpeechLevelSearchHit(grp.section, idx, item, snippet)))
                            matchedItem = true
                        }
                    }
                    if (!matchedItem) {
                        val sc = scoreEntry(grp.sectionEntry, plan)
                        if (sc > 0) {
                            val first = grp.section.items.firstOrNull()
                            val snippet = findHiddenMatchSnippet(
                                "${first?.label.orEmpty()} ${first?.nepali.orEmpty()} ${grp.section.title} ${grp.section.nepaliTitle}",
                                qLower, tokens, listOf("Rule" to grp.section.ruleNepali)
                            )
                            speechScored.add(ScoredHit(sc, grp.section.title.length, SpeechLevelSearchHit(grp.section, 0, first, snippet)))
                        }
                    }
                }

                // Shortened words
                val shortenedScored = ArrayList<ScoredHit<ShortenedWordSearchHit>>()
                for (grp in getShortenedIndex(appContext)) {
                    var matchedItem = false
                    for (ie in grp.items) {
                        val sc = scoreEntry(ie, plan)
                        if (sc > 0) {
                            val (idx, item) = ie.item
                            val exText = item.examples.joinToString("\n") { "${it.korean} — ${it.nepali}" }
                            val vis = "${item.fullForm} ${item.shortForm} ${item.nepali} ${item.exampleKorean} ${item.exampleNepali}"
                            val snippet = findHiddenMatchSnippet(vis, qLower, tokens, listOf("Example" to exText))
                            shortenedScored.add(ScoredHit(sc, item.shortForm.length, ShortenedWordSearchHit(grp.category, idx, item, snippet)))
                            matchedItem = true
                        }
                    }
                    if (!matchedItem) {
                        val sc = scoreEntry(grp.categoryEntry, plan)
                        if (sc > 0) {
                            shortenedScored.add(
                                ScoredHit(
                                    sc, grp.category.title.length,
                                    ShortenedWordSearchHit(grp.category, 0, grp.category.items.firstOrNull(), findHiddenMatchSnippet("", qLower, tokens, listOf("Category" to "${grp.category.title} — ${grp.category.nepaliTitle}")))
                                )
                            )
                        }
                    }
                }

                // Hanja roots
                val hanjaScored = ArrayList<ScoredHit<HanjaRootSearchHit>>()
                for (grp in getHanjaIndex(appContext)) {
                    var matchedDerived = false
                    for (we in grp.words) {
                        val sc = scoreEntry(we, plan)
                        if (sc > 0) {
                            hanjaScored.add(ScoredHit(sc, we.item.korean.length, HanjaRootSearchHit(grp.root, we.item)))
                            matchedDerived = true
                        }
                    }
                    if (!matchedDerived) {
                        val sc = scoreEntry(grp.rootEntry, plan)
                        if (sc > 0) hanjaScored.add(ScoredHit(sc, grp.root.syllable.length, HanjaRootSearchHit(grp.root, null)))
                    }
                }

                // Collocations
                val collocationScored = ArrayList<ScoredHit<CollocationSearchHit>>()
                for (grp in getCollocationIndex(appContext)) {
                    var matchedItem = false
                    for (ie in grp.items) {
                        val sc = scoreEntry(ie, plan)
                        if (sc > 0) {
                            val (idx, item) = ie.item
                            val exText = item.examples.joinToString("\n") { "${it.korean} — ${it.nepali}" }
                            val vis = "${item.phrase} ${item.nepali} ${item.english} ${item.exampleKorean}"
                            val snippet = findHiddenMatchSnippet(vis, qLower, tokens, listOf("Example" to item.exampleNepali, "Example" to exText, "Verb" to grp.group.verb))
                            collocationScored.add(ScoredHit(sc, item.phrase.length, CollocationSearchHit(grp.group, idx, item, snippet)))
                            matchedItem = true
                        }
                    }
                    if (!matchedItem) {
                        val sc = scoreEntry(grp.groupEntry, plan)
                        if (sc > 0) {
                            collocationScored.add(ScoredHit(sc, grp.group.verb.length, CollocationSearchHit(grp.group, 0, grp.group.items.firstOrNull())))
                        }
                    }
                }

                // Spacing rules
                val spacingOut = scoreAndUnwrap(getSpacingIndex(appContext), plan) { e, _ ->
                    val (idx, rule) = e.item
                    val firstPair = rule.pairs.firstOrNull { matchFields(plan, it.wrong, it.right, it.nepali) }
                    val firstEx = rule.examples.firstOrNull { matchFields(plan, it.korean, it.nepali) }
                    val snippet = firstPair?.let { "${it.right} (${it.nepali})" }
                        ?: firstEx?.let { "${it.korean} — ${it.nepali}" }
                        ?: extractExactSentence(rule.ruleNepali, qLower, tokens)
                    SpacingRuleSearchHit(idx, rule, snippet)
                }

                // Noun modifying
                val nounModOut = scoreAndUnwrap(getNounModIndex(appContext), plan) { e, _ ->
                    val (idx, pat) = e.item
                    val matchedTr = pat.transforms.firstOrNull { matchFields(plan, it.base, it.modified, it.nepali) }
                    val matchedEx = pat.examples.firstOrNull { matchFields(plan, it.korean, it.nepali) }
                    val snippet = matchedTr?.let { "${it.base} → ${it.modified} (${it.nepali})" }
                        ?: matchedEx?.let { "${it.korean} — ${it.nepali}" }
                        ?: extractExactSentence(pat.ruleNepali, qLower, tokens)
                    NounModifyingSearchHit(idx, pat, snippet)
                }

                // Demonstratives
                val demoScored = ArrayList<ScoredHit<DemonstrativeSearchHit>>()
                for (grp in getDemonstrativeIndex(appContext)) {
                    var matchedItem = false
                    for (ie in grp.items) {
                        val sc = scoreEntry(ie, plan)
                        if (sc > 0) {
                            demoScored.add(ScoredHit(sc, ie.primaryLength, DemonstrativeSearchHit(grp.groupIndex, grp.group, ie.item)))
                            matchedItem = true
                        }
                    }
                    if (!matchedItem) {
                        val sc = scoreEntry(grp.groupEntry, plan)
                        if (sc > 0) {
                            val first = grp.group.items.firstOrNull()
                            val snippet = findHiddenMatchSnippet(
                                "${first?.korean.orEmpty()} ${first?.nepali.orEmpty()} ${grp.group.title}",
                                qLower, tokens, listOf("Rule" to grp.group.ruleNepali)
                            )
                            demoScored.add(ScoredHit(sc, grp.group.title.length, DemonstrativeSearchHit(grp.groupIndex, grp.group, first, snippet)))
                        }
                    }
                }

                // Loanwords
                val loanwordsOut = scoreAndUnwrap(getLoanwordIndex(appContext), plan) { e, _ ->
                    val h = e.item
                    val vis = "${h.item.korean} ${h.item.origin} ${h.item.nepali} ${h.item.exampleKorean} ${h.item.exampleNepali}"
                    val snippet = findHiddenMatchSnippet(vis, qLower, tokens, listOf("Category" to h.category.title))
                    h.copy(matchSnippet = snippet)
                }

                // Sentence building
                val sbOut = scoreAndUnwrap(getSentenceBuildingIndex(appContext), plan) { e, _ ->
                    val (idx, ex) = e.item
                    val toks = ex.tokens.joinToString(" · ")
                    val vis = "${ex.answer} ${ex.nepaliPrompt} ${ex.hint}"
                    val snippet = findHiddenMatchSnippet(vis, qLower, tokens, listOf("Tokens" to toks, "Level" to ex.level))
                    SentenceBuildingSearchHit(idx, ex, snippet)
                }

                // Dialogues & passages (two-stage prefilter!)
                val dialogueScored = ArrayList<ScoredHit<DialogueSearchHit>>()
                for (wrapper in getDialogueIndex(appContext)) {
                    val sc = scoreEntry(wrapper.docEntry, plan)
                    if (sc > 0) {
                        val entry = wrapper.entry
                        val lineMatch = entry.lines.firstOrNull { matchFields(plan, it.speaker, it.korean, it.nepali) }
                        val vocabMatch = entry.keyVocab.firstOrNull { matchFields(plan, it.korean, it.nepali) }
                        val qMatch = entry.questions.firstOrNull { matchFields(plan, it.questionNepali, it.options.joinToString(" ")) }
                        val snippet = lineMatch?.let { "${it.korean} — ${it.nepali}" }
                            ?: vocabMatch?.let { "Vocab: ${it.korean} — ${it.nepali}" }
                            ?: qMatch?.let { "Q: ${it.questionNepali} (${it.options.joinToString(" / ")})" }
                            ?: entry.titleNepali
                        dialogueScored.add(ScoredHit(sc, entry.title.length, DialogueSearchHit(entry, snippet)))
                    }
                }

                // Grammar quiz
                val quizOut = scoreAndUnwrap(getQuizIndex(appContext), plan) { e, _ ->
                    val (idx, qItem) = e.item
                    val opts = qItem.options.joinToString(" / ")
                    val vis = "${qItem.pattern} ${qItem.questionKorean} ${qItem.questionNepali} ${qItem.explanationNepali}"
                    val snippet = findHiddenMatchSnippet(vis, qLower, tokens, listOf("Options" to opts, "Category" to qItem.category))
                    GrammarQuizSearchHit(idx, qItem, snippet)
                }

                OthersBundle(
                    unwrapSorted(speechScored), unwrapSorted(shortenedScored), unwrapSorted(hanjaScored),
                    unwrapSorted(collocationScored), spacingOut, nounModOut,
                    unwrapSorted(demoScored), loanwordsOut, sbOut,
                    unwrapSorted(dialogueScored), quizOut
                )
            }

            val mediaAndSafetyJob = async(Dispatchers.IO) {
                currentCoroutineContext().ensureActive()

                // Ear training (pre-indexed items + pre-indexed group tips)
                val (earItemIdx, earGroupIdx) = getEarTrainingIndex(appContext)
                val earScored = ArrayList<ScoredHit<EarTrainingSearchHit>>()
                val matchedGroups = HashSet<String>()
                for (i in earItemIdx.indices) {
                    if ((i and 511) == 0) currentCoroutineContext().ensureActive()
                    val e = earItemIdx[i]
                    val sc = scoreEntry(e, plan)
                    if (sc > 0) {
                        val (grp, item) = e.item
                        matchedGroups.add(grp.id)
                        val vis = "${item.korean} ${item.spoken} ${grp.title} ${item.english} ${item.nepali} ${item.exampleKo} ${item.exampleEn}"
                        val snippet = findHiddenMatchSnippet(
                            vis, qLower, tokens,
                            listOf("Roman" to item.roman, "Example" to item.exampleNe, "Contrast" to grp.contrastLabel)
                        )
                        earScored.add(ScoredHit(sc, e.primaryLength, EarTrainingSearchHit(grp, item, snippet)))
                    }
                }
                for (ge in earGroupIdx) {
                    val grp = ge.item
                    if (grp.id !in matchedGroups) {
                        val sc = scoreEntry(ge, plan)
                        if (sc > 0) {
                            val snippet = findHiddenMatchSnippet(
                                grp.title, qLower, tokens,
                                listOf("Tip" to grp.tipEnglish, "Tip" to grp.tipNepali, "Contrast" to grp.contrastLabel)
                            )
                            earScored.add(ScoredHit(sc, grp.title.length, EarTrainingSearchHit(grp, grp.items.first(), snippet)))
                        }
                    }
                }

                // Safety signs
                val signScored = scoreAndUnwrap(getSafetySignIndex(), plan) { e, _ ->
                    val s = e.item
                    val vis = "${s.shortKo} ${s.shortEn} ${s.shortNe} ${s.descEn}"
                    val snippet = findHiddenMatchSnippet(
                        vis, qLower, tokens,
                        listOf(
                            "Desc" to s.descKo,
                            "Desc" to s.descNe,
                            "Badge" to s.badgeText,
                            "Category" to "${s.category.label} (${s.category.koreanLabel})"
                        )
                    )
                    SafetySignSearchHit(s, snippet)
                }

                // Real-life labels (two-stage prefilter!)
                val labelScored = ArrayList<ScoredHit<RealLifeLabelSearchHit>>()
                for (wrapper in getRealLifeLabelIndex()) {
                    val sc = scoreEntry(wrapper.docEntry, plan)
                    if (sc > 0) {
                        val doc = wrapper.doc
                        val matchedLine = doc.lines.firstOrNull { line ->
                            matchFields(plan, line.code, line.korean, line.sampleValue, line.english, line.nepali, line.noteEn, line.noteNe)
                        }
                        val line = matchedLine ?: doc.lines.firstOrNull()
                        val vis = if (line != null) {
                            "${doc.titleKo} ${line.korean} ${line.english} ${line.nepali} ${doc.titleEn}"
                        } else {
                            "${doc.titleKo} ${doc.titleEn} ${doc.titleNe}"
                        }
                        val snippet = findHiddenMatchSnippet(
                            vis, qLower, tokens,
                            listOf(
                                "Note" to (line?.noteEn.orEmpty()),
                                "Note" to (line?.noteNe.orEmpty()),
                                "Value" to (line?.sampleValue.orEmpty()),
                                "Summary" to doc.summaryEn,
                                "Summary" to doc.summaryNe,
                                "Summary" to doc.summaryKo,
                                "Header" to doc.sampleHeader
                            )
                        )
                        labelScored.add(ScoredHit(sc, doc.titleKo.length, RealLifeLabelSearchHit(doc, line, snippet)))
                    }
                }

                // Helplines (two-stage prefilter!)
                val helplineScored = ArrayList<ScoredHit<HelplineSearchHit>>()
                for (wrapper in getHelplineIndex()) {
                    val sc = scoreEntry(wrapper.docEntry, plan)
                    if (sc > 0) {
                        val entry = wrapper.entry
                        val matchedScript = entry.scripts.firstOrNull { scItem ->
                            matchFields(plan, scItem.situationKo, scItem.situationEn, scItem.situationNe, scItem.scriptKo, scItem.scriptRoman, scItem.scriptEn, scItem.scriptNe)
                        }
                        val script = matchedScript ?: entry.scripts.firstOrNull()
                        val vis = if (script != null) {
                            "${entry.number} ${entry.titleKo} ${entry.titleEn} ${script.situationEn} ${script.scriptKo} ${script.scriptNe}"
                        } else {
                            "${entry.number} ${entry.titleKo} ${entry.titleEn} ${entry.descEn} ${entry.titleNe}"
                        }
                        val snippet = findHiddenMatchSnippet(
                            vis, qLower, tokens,
                            listOf(
                                "Script" to (script?.scriptEn.orEmpty()),
                                "Situation" to (script?.situationKo.orEmpty()),
                                "Situation" to (script?.situationNe.orEmpty()),
                                "Roman" to (script?.scriptRoman.orEmpty()),
                                "Desc" to entry.descKo,
                                "Desc" to entry.descNe,
                                "Languages" to entry.languages
                            )
                        )
                        helplineScored.add(ScoredHit(sc, entry.titleKo.length, HelplineSearchHit(entry, script, snippet)))
                    }
                }

                // Verb transformer (two-stage prefilter!)
                val vtScored = ArrayList<ScoredHit<VerbTransformerSearchHit>>()
                for (vw in getVerbTransformerIndex()) {
                    val overallScore = scoreEntry(vw.overallEntry, plan)
                    if (overallScore > 0) {
                        val verb = vw.verb
                        var matchedPair: Pair<VerbEndingType, VerbFormDisplay>? = null
                        for (ending in endingSearchOrder) {
                            val form = verb.formFor(ending)
                            if (matchFields(plan, form.fullForm, form.nepali, form.exampleKo, form.exampleNe, form.grammarNoteNe, ending.shortLabelNe, ending.pattern, ending.descNe)) {
                                matchedPair = ending to form
                                break
                            }
                        }
                        val (ending, form) = matchedPair ?: (VerbEndingType.PRESENT to verb.formFor(VerbEndingType.PRESENT))
                        val vis = "${verb.dictionary} ${verb.baseMeaningNe} ${form.fullForm} ${ending.shortLabelNe} ${ending.pattern} ${form.nepali} ${form.exampleKo} ${form.exampleNe}"
                        val snippet = findHiddenMatchSnippet(
                            vis, qLower, tokens,
                            listOf("Note" to form.grammarNoteNe, "Rule" to ending.descNe, "Note" to verb.specialNoteNe, "Context" to "${verb.contextObjectKo} ${verb.contextObjectNe}")
                        )
                        vtScored.add(ScoredHit(overallScore, verb.dictionary.length, VerbTransformerSearchHit(vw.verbIndex, verb, ending, form, snippet)))
                    }
                }

                // Listening conversations (two-stage prefilter!)
                val listeningScored = ArrayList<ScoredHit<ListeningConversationSearchHit>>()
                for (page in getListeningIndex(appContext)) {
                    currentCoroutineContext().ensureActive()
                    val sc = scoreEntry(page.pageEntry, plan)
                    if (sc > 0) {
                        val matchedLine = page.lines.firstOrNull { matchFields(plan, it.speaker, it.korean, it.english) }
                        val line = matchedLine ?: page.lines.firstOrNull()
                        val bookCh = page.bookChapter
                        val snippet = if (matchedLine == null) {
                            listOfNotNull(bookCh?.englishTitle?.takeIf { it.isNotBlank() }, bookCh?.nepaliTitle?.takeIf { it.isNotBlank() }).joinToString(" • ").takeIf { it.isNotBlank() }
                        } else null
                        listeningScored.add(
                            ScoredHit(
                                sc,
                                page.chapterNumber,
                                ListeningConversationSearchHit(page.chapterNumber, page.pageNumber, page.lessonTitle, page.pageLabel, line, page.lines.size, snippet)
                            )
                        )
                    }
                }

                // Voice shadowing
                val shadowOut = scoreAndUnwrap(getShadowingIndex(), plan) { e, _ ->
                    val p = e.item
                    val snippetSource = when {
                        p.korean.lowercase().contains(qLower) -> p.korean
                        p.nepali.lowercase().contains(qLower) -> p.nepali
                        p.english.lowercase().contains(qLower) -> p.english
                        FuzzyTextMatcher.hasDevanagari(qLower) && FuzzyTextMatcher.normalizeNepaliPreservingLength(p.nepali).contains(plan.qNepaliNorm) -> p.nepali
                        plan.hasIncompleteJamo && FuzzyTextMatcher.matchesIncompleteHangulJamo(p.korean, plan.qJamo) -> p.korean
                        tokens.size > 1 && tokens.any { p.korean.lowercase().contains(it) } -> p.korean
                        tokens.size > 1 && tokens.any { p.nepali.lowercase().contains(it) } -> p.nepali
                        tokens.size > 1 && tokens.any { p.english.lowercase().contains(it) } -> p.english
                        else -> p.korean
                    }
                    VoiceShadowingSearchHit(p, extractExactSentence(snippetSource, qLower, tokens, maxChars = 220))
                }

                MediaSafetyBundle(
                    unwrapSorted(earScored), signScored, unwrapSorted(labelScored),
                    unwrapSorted(helplineScored), unwrapSorted(vtScored),
                    unwrapSorted(listeningScored), shadowOut
                )
            }

            val (vocabMatches, vocabSnippets) = vocabJob.await()
            val (grammarMatches, grammarSnippets) = grammarJob.await()
            val extBundle = extWordsJob.await()
            val bookWordMatches = bookWordsJob.await()
            val (pdfHits, pdfCount) = pdfJob.await()
            val (phraseMatches, phraseCount) = phrasesJob.await()
            val cultureMatches = cultureJob.await()
            val sentenceLibMatches = sentenceLibJob.await()
            val refBundle = referenceJob.await()
            val mdBundle = markdownGuidesJob.await()
            val practicalBundle = practicalJob.await()
            val othersBundle = othersJob.await()
            val mediaBundle = mediaAndSafetyJob.await()

            val sourcesScanned = 2 + 2 + 5 + 61 + pdfCount + phraseCount + 5 + 11 + 8 + 11 + 7 + 2

            DeepSearchResults(
                query = q,
                vocabularyWords = vocabMatches,
                everydayWords = extBundle.everyday,
                bookWords = bookWordMatches,
                bookPdfs = pdfHits,
                grammarItems = grammarMatches,
                phrases = phraseMatches,
                irregularVerbs = refBundle.irregular,
                counters = refBundle.counters,
                batchim = refBundle.batchim,
                antonyms = extBundle.antonyms,
                synonyms = extBundle.synonyms,
                homonyms = extBundle.homonyms,
                multiMeanings = extBundle.multiMeanings,
                extendedVerbs = extBundle.extVerbs,
                basicMeanings = refBundle.basic,
                hangul = refBundle.hangul,
                confusingGrammar = mdBundle.confusing,
                tenseChapters = mdBundle.tense,
                questionChapters = mdBundle.questions,
                particleChapters = mdBundle.particles,
                negationChapters = mdBundle.negation,
                honorificChapters = mdBundle.honorifics,
                spokenFillersChapters = practicalBundle.fillers,
                mimeticIdiomsChapters = practicalBundle.mimetics,
                indirectSpeechChapters = mdBundle.indirect,
                nuanceEndingsChapters = mdBundle.nuance,
                auxiliaryVerbsChapters = mdBundle.auxiliary,
                addressTermsChapters = mdBundle.address,
                passiveCausativeItems = practicalBundle.passive,
                survivalGuides = practicalBundle.survival,
                textingShorthand = practicalBundle.texting,
                proverbs = practicalBundle.proverbs,
                adverbs = practicalBundle.adverbs,
                connectors = practicalBundle.connectors,
                speechLevels = othersBundle.speech,
                shortenedWords = othersBundle.shortened,
                hanjaRoots = othersBundle.hanja,
                collocations = othersBundle.collocations,
                spacingRules = othersBundle.spacing,
                nounModifying = othersBundle.nounMod,
                demonstratives = othersBundle.demonstratives,
                loanwords = othersBundle.loanwords,
                sentenceBuilding = othersBundle.sentenceBuilding,
                dialoguesPassages = othersBundle.dialogues,
                grammarQuiz = othersBundle.quiz,
                earTraining = mediaBundle.ear,
                safetySigns = mediaBundle.signs,
                realLifeLabels = mediaBundle.labels,
                helplines = mediaBundle.helplines,
                verbTransformer = mediaBundle.verbTransformer,
                pronounUsage = mdBundle.pronouns,
                listeningConversations = mediaBundle.listening,
                voiceShadowing = mediaBundle.shadowing,
                cultureInfo = cultureMatches,
                sentenceLibrary = sentenceLibMatches,
                vocabMatchSnippets = vocabSnippets,
                grammarMatchSnippets = grammarSnippets,
                extendedVerbMatchSnippets = extBundle.verbSnippets,
                scannedSourcesCount = sourcesScanned
            )
        }
    }

    private class ExtWordsBundle(
        val everyday: List<EverydayWord>,
        val antonyms: List<AntonymPair>,
        val synonyms: List<SynonymGroup>,
        val homonyms: List<HomonymGroup>,
        val multiMeanings: List<MultiMeaningWord>,
        val extVerbs: List<ExtendedVerb>,
        val verbSnippets: Map<String, String>
    )

    private class ReferenceBundle(
        val irregular: List<IrregularSearchHit>,
        val counters: List<CounterSearchHit>,
        val batchim: List<BatchimSearchHit>,
        val basic: List<BasicMeaningSearchHit>,
        val hangul: List<HangulSearchHit>
    )

    private class MarkdownGuidesBundle(
        val confusing: List<ConfusingGrammarSearchHit>,
        val tense: List<TenseChapterSearchHit>,
        val questions: List<QuestionChapterSearchHit>,
        val particles: List<ParticleChapterSearchHit>,
        val negation: List<NegationChapterSearchHit>,
        val honorifics: List<HonorificChapterSearchHit>,
        val indirect: List<IndirectSpeechSearchHit>,
        val nuance: List<NuanceEndingsSearchHit>,
        val auxiliary: List<AuxiliaryVerbsSearchHit>,
        val address: List<AddressTermsSearchHit>,
        val pronouns: List<PronounUsageSearchHit>
    )

    private class PracticalBundle(
        val fillers: List<SpokenFillersSearchHit>,
        val mimetics: List<MimeticIdiomsChapterSearchHit>,
        val passive: List<PassiveCausativeSearchHit>,
        val survival: List<SurvivalGuideSearchHit>,
        val texting: List<TextingShorthandSearchHit>,
        val proverbs: List<ProverbSearchHit>,
        val adverbs: List<StudyWordSearchHit>,
        val connectors: List<StudyWordSearchHit>
    )

    private class OthersBundle(
        val speech: List<SpeechLevelSearchHit>,
        val shortened: List<ShortenedWordSearchHit>,
        val hanja: List<HanjaRootSearchHit>,
        val collocations: List<CollocationSearchHit>,
        val spacing: List<SpacingRuleSearchHit>,
        val nounMod: List<NounModifyingSearchHit>,
        val demonstratives: List<DemonstrativeSearchHit>,
        val loanwords: List<LoanwordSearchHit>,
        val sentenceBuilding: List<SentenceBuildingSearchHit>,
        val dialogues: List<DialogueSearchHit>,
        val quiz: List<GrammarQuizSearchHit>
    )

    private class MediaSafetyBundle(
        val ear: List<EarTrainingSearchHit>,
        val signs: List<SafetySignSearchHit>,
        val labels: List<RealLifeLabelSearchHit>,
        val helplines: List<HelplineSearchHit>,
        val verbTransformer: List<VerbTransformerSearchHit>,
        val listening: List<ListeningConversationSearchHit>,
        val shadowing: List<VoiceShadowingSearchHit>
    )
}
