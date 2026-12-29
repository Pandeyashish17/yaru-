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
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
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
    val grammar: String = "",
    val topic: String = "",
    val matchSnippet: String? = null
)

data class ConversationSearchHit(
    val id: String,
    val situationNumber: Int,
    val situationCategory: String,
    val titleKorean: String,
    val titleEnglish: String,
    val titleNepali: String,
    val speechLevel: String,
    val level: String,
    val exchangeCount: Int,
    val matchSnippet: String? = null
)

data class VerbCombinationSearchHit(
    val verbId: String,
    val verbDictionary: String,
    val verbNepali: String,
    val grammarIndex: Int,
    val grammarPattern: String,
    val combinedKo: String,
    val nepaliMeaning: String,
    val englishMeaning: String,
    val matchSnippet: String? = null
)

data class RelatedWordSearchHit(
    val entry: RelatedWordEntry,
    val matchSnippet: String? = null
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
    val conversations: List<ConversationSearchHit> = emptyList(),
    val verbCombinations: List<VerbCombinationSearchHit> = emptyList(),
    val relatedWords: List<RelatedWordSearchHit> = emptyList(),
    val vocabMatchSnippets: Map<String, String> = emptyMap(),
    val grammarMatchSnippets: Map<String, String> = emptyMap(),
    val extendedVerbMatchSnippets: Map<String, String> = emptyMap(),
    val scannedSourcesCount: Int = 0,
    val allRankedResults: List<UnifiedSearchResult> = emptyList(),
    val practiceRankedResults: List<UnifiedSearchResult> = emptyList(),
    val generatedRankedResults: List<UnifiedSearchResult> = emptyList()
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
            sentenceLibrary.size +
            conversations.size +
            verbCombinations.size +
            relatedWords.size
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
    private val verbCombinationsSlot = IndexSlot<List<IndexedVerbComboRecord>>()
    private val relatedWordsSlot = IndexSlot<List<IndexedRelatedWordRecord>>()

    private class IndexedVerbComboRecord(
        val verbId: String,
        val verbDictionary: String,
        val verbNepali: String,
        val verbEnglishLower: String,
        val verbNepaliLower: String,
        val grammarIndex: Int,
        val grammarPattern: String,
        val patternLower: String,
        val combinedKo: String,
        val nepaliMeaning: String,
        val englishMeaning: String,
        val nepaliLower: String,
        val englishLower: String,
        val combinedChoseong: String,
        val irregularLabelLower: String
    )

    private class IndexedRelatedWordRecord(
        val entry: RelatedWordEntry,
        val answerKoLower: String,
        val answerEnLower: String,
        val answerNeLower: String,
        val clueKoList: List<String>,
        val searchLower: String,
        val choseong: String
    )

    private fun chapterPageKey(chapterNumber: Int, pdfPageNumber: Int): Long =
        (chapterNumber.toLong() shl 32) or (pdfPageNumber.toLong() and 0xFFFFFFFFL)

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
                        primaryLength = w.korean.length,
                        englishRaw = w.english,
                        nepaliRaw = w.nepali
                    )
                )
                seenKeys.add("${w.korean.trim()}|${w.english.trim()}")
            }
        }

        for (w in BookMeaningsDataLoader.loadAllUniqueBookWords(context)) {
            val kr = w.korean.trim()
            val en = w.english.trim()
            val np = w.nepali.trim()
            val key = "$kr|$en"
            if (kr.isNotEmpty() && seenKeys.add(key)) {
                val hit = BookWordSearchHit(
                    word = w,
                    chapterNumber = null,
                    chapterTitle = "Master Book Vocabulary"
                )
                result.add(
                    buildIndexedEntry(
                        item = hit,
                        primaryRaw = kr,
                        secondaryRaw = "$en\n$np",
                        primaryLength = kr.length,
                        englishRaw = en,
                        nepaliRaw = np
                    )
                )
            }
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
                        primaryLength = p.korean.length,
                        englishRaw = p.english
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
                primaryLength = entry.korean.length,
                englishRaw = entry.english,
                nepaliRaw = entry.nepali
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
                    choseongSource = "",
                    englishRaw = c.soundEnglish,
                    nepaliRaw = c.soundNepali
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
                    choseongSource = "",
                    englishRaw = v.soundEnglish,
                    nepaliRaw = v.soundNepali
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
                    choseongSource = "",
                    englishRaw = combo.englishPronunciation,
                    nepaliRaw = combo.nepaliPronunciation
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
                extraAllRaw = p.countryTag.orEmpty(),
                primaryLength = p.title.length,
                choseongSource = p.title,
                englishRaw = p.english,
                nepaliRaw = p.nepali
            )
        }
    }

    private fun getSafetySignIndex(): List<IndexedEntry<SafetySign>> = safetySignSlot.getOrBuild {
        SafetySignsRepository.getAllSigns().map { s ->
            buildIndexedEntry(
                item = s,
                primaryRaw = "${s.shortKo}\n${s.shortEn}",
                secondaryRaw = "${s.shortNe}\n${s.descEn}",
                extraAllRaw = "${s.descKo}\n${s.descNe}\n${s.badgeText}",
                primaryLength = s.shortKo.length,
                choseongSource = s.shortKo,
                englishRaw = "${s.shortEn}\n${s.descEn}",
                nepaliRaw = s.shortNe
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
                extraAllRaw = "${e.literalMeaning}\n${e.nepaliMessage}\n$exL",
                primaryLength = e.korean.length,
                choseongSource = e.korean,
                englishRaw = e.englishMeaning,
                nepaliRaw = e.nepaliMeaning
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
                choseongSource = e.fullForm,
                englishRaw = e.english,
                nepaliRaw = e.nepali
            )
        }
    }

    private fun getSurvivalIndex(context: Context): List<IndexedEntry<SurvivalGuideSearchHit>> = survivalSlot.getOrBuild {
        val out = ArrayList<IndexedEntry<SurvivalGuideSearchHit>>(1200)
        for (cat in SurvivalGuidesRepository.loadCategories(context)) {
            for (scen in cat.scenarios) {
                for (phrase in scen.items) {
                    out.add(
                        buildIndexedEntry(
                            item = SurvivalGuideSearchHit(cat, scen.title, phrase),
                            primaryRaw = phrase.korean,
                            secondaryRaw = "${phrase.nepali}\n${phrase.english}",
                            extraAllRaw = phrase.tip,
                            primaryLength = phrase.korean.length,
                            choseongSource = phrase.korean,
                            englishRaw = phrase.english,
                            nepaliRaw = phrase.nepali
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
                    choseongSource = "$lessonTitle $extraLines",
                    englishRaw = bookCh?.englishTitle.orEmpty(),
                    nepaliRaw = bookCh?.nepaliTitle.orEmpty()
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
                        choseongSource = item.korean,
                        englishRaw = item.english,
                        nepaliRaw = item.nepali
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
                extraAllRaw = item.searchableText,
                primaryLength = item.expression.length,
                choseongSource = item.expression,
                englishRaw = item.english,
                nepaliRaw = item.nepali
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
                extraAllRaw = "${item.situation}\n$exL",
                primaryLength = item.expression.length,
                choseongSource = item.expression,
                englishRaw = item.english,
                nepaliRaw = item.nepali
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
                choseongSource = item.derivedVerb,
                englishRaw = "${item.derivedEnglish}\n${item.baseEnglish}",
                nepaliRaw = "${item.derivedNepali}\n${item.baseNepali}"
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
            choseongSource = entry.korean,
            nepaliRaw = entry.nepaliMeaning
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
                extraAllRaw = "$formsJoined\n$exampleText\n${c.specialNote}",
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
                    choseongSource = "${item.form} ${item.exampleKorean}",
                    nepaliRaw = item.nepali
                )
            }
            val secEntry = buildIndexedEntry(
                item = sec,
                primaryRaw = sec.title,
                secondaryRaw = sec.nepaliTitle,
                extraAllRaw = sec.ruleNepali,
                primaryLength = sec.title.length,
                choseongSource = sec.title,
                nepaliRaw = sec.nepaliTitle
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
                    choseongSource = "${item.fullForm} ${item.shortForm}",
                    nepaliRaw = item.nepali
                )
            }
            val catEntry = buildIndexedEntry(
                item = cat,
                primaryRaw = cat.title,
                secondaryRaw = cat.nepaliTitle,
                primaryLength = cat.title.length,
                choseongSource = cat.title,
                nepaliRaw = cat.nepaliTitle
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
                    choseongSource = dw.korean,
                    nepaliRaw = dw.nepali
                )
            }
            val rootEntry = buildIndexedEntry(
                item = root,
                primaryRaw = "${root.syllable}\n${root.hanja}",
                secondaryRaw = "${root.meaningEnglish}\n${root.meaningNepali}",
                primaryLength = root.syllable.length,
                choseongSource = root.syllable,
                englishRaw = root.meaningEnglish,
                nepaliRaw = root.meaningNepali
            )
            IndexedHanjaGroup(root, words, rootEntry)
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
                        extraAllRaw = "${item.exampleKorean}\n${item.exampleNepali}",
                        primaryLength = item.korean.length,
                        choseongSource = item.korean,
                        englishRaw = item.origin,
                        nepaliRaw = item.nepali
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
            val docEntry = buildIndexedEntry(
                item = entry,
                primaryRaw = entry.title,
                secondaryRaw = entry.titleNepali,
                extraAllRaw = "$lineText\n$vocabText",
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
                extraAllRaw = opts,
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
                extraAllRaw = "${doc.summaryKo}\n${doc.summaryEn}\n${doc.summaryNe}\n${doc.sampleHeader}\n$lineText",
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
                extraAllRaw = "${entry.descKo}\n${entry.descNe}\n${entry.languages}\n$scText",
                primaryLength = entry.titleKo.length,
                choseongSource = "${entry.titleKo} $scText",
                englishRaw = "${entry.titleEn}\n${entry.descEn}",
                nepaliRaw = entry.titleNe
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

    private fun getVerbCombinationsIndex(context: Context): List<IndexedVerbComboRecord> =
        verbCombinationsSlot.getOrBuild {
            val out = ArrayList<IndexedVerbComboRecord>(DailyVerbCatalog.verbs.size * 128)
            for (verb in DailyVerbCatalog.verbs) {
                val combos = DailyVerbCombinationsRepository.getCombinationsForVerb(context, verb.id)
                val verbEnLower = verb.englishMeaning.lowercase()
                val verbNeLower = verb.nepaliMeaning.lowercase()
                val irregLower = "${verb.irregularType.labelKo} ${verb.irregularType.labelNe} ${verb.irregularType.shortBadge}".lowercase()
                for (c in combos) {
                    out.add(
                        IndexedVerbComboRecord(
                            verbId = verb.id,
                            verbDictionary = verb.dictionary,
                            verbNepali = verb.nepaliMeaning,
                            verbEnglishLower = verbEnLower,
                            verbNepaliLower = verbNeLower,
                            grammarIndex = c.grammarIndex,
                            grammarPattern = c.grammarPattern,
                            patternLower = c.grammarPattern.lowercase(),
                            combinedKo = c.combinedKo,
                            nepaliMeaning = c.nepaliMeaning,
                            englishMeaning = c.englishMeaning,
                            nepaliLower = c.nepaliMeaning.lowercase(),
                            englishLower = c.englishMeaning.lowercase(),
                            combinedChoseong = SearchIntelligence.extractChoseong("${c.combinedKo} ${verb.dictionary}"),
                            irregularLabelLower = irregLower
                        )
                    )
                }
            }
            out
        }

    private suspend fun getRelatedWordsIndex(context: Context): List<IndexedRelatedWordRecord> {
        relatedWordsSlot.value?.let { return it }
        val entries = RelatedWordsRepository.loadAll(context)
        return relatedWordsSlot.getOrBuild {
            entries.map { entry ->
                val allKo = buildString {
                    append(entry.correctAnswer.korean)
                    for (w in entry.words) {
                        append(' ').append(w.korean)
                        w.phrase?.let { append(' ').append(it.korean) }
                    }
                }
                IndexedRelatedWordRecord(
                    entry = entry,
                    answerKoLower = entry.correctAnswer.korean.lowercase(),
                    answerEnLower = entry.correctAnswer.english.lowercase(),
                    answerNeLower = entry.correctAnswer.nepali.lowercase(),
                    clueKoList = entry.words.map { it.korean.lowercase() },
                    searchLower = entry.searchLower,
                    choseong = SearchIntelligence.extractChoseong(allKo)
                )
            }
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
        val normQ = plan.qGeneralNorm

        for (f in fields) {
            if (f.isNotEmpty() && (f.lowercase().contains(qLower) ||
                    (normQ.isNotEmpty() && SearchTextMatcher.normalizeGeneral(f).contains(normQ)))) return true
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

    private class TieredHit<T>(
        val tier: SearchMatchTier,
        val score: Int,
        val tieLen: Int,
        val item: T,
        val unified: UnifiedSearchResult
    )

    private fun <T> unwrapTiered(
        hits: MutableList<TieredHit<T>>
    ): Pair<List<T>, List<UnifiedSearchResult>> {
        if (hits.isEmpty()) return emptyList<T>() to emptyList()
        hits.sortWith { a, b ->
            val t = b.tier.priority.compareTo(a.tier.priority)
            if (t != 0) return@sortWith t
            val s = b.score.compareTo(a.score)
            if (s != 0) return@sortWith s
            a.tieLen.compareTo(b.tieLen)
        }
        val itemsOut = ArrayList<T>(hits.size)
        val unifiedOut = ArrayList<UnifiedSearchResult>(hits.size)
        for (i in hits.indices) {
            itemsOut.add(hits[i].item)
            unifiedOut.add(hits[i].unified)
        }
        return itemsOut to unifiedOut
    }

    private inline fun <T, R> scoreWithUnified(
        indexed: List<IndexedEntry<T>>,
        plan: SearchQueryPlan,
        sortMode: SearchSortMode,
        defaultImportance: Int,
        usageKey: (IndexedEntry<T>, R) -> String,
        buildResult: (IndexedEntry<T>) -> R,
        buildUnified: (IndexedEntry<T>, R, SearchMatchTier, Int, Int) -> UnifiedSearchResult
    ): Pair<List<R>, List<UnifiedSearchResult>> {
        val hits = ArrayList<TieredHit<R>>(32)
        var directCount = 0
        var fuzzyCount = 0
        for (i in indexed.indices) {
            val entry = indexed[i]
            val base = scoreEntry(entry, plan)
            if (base > 0) {
                val tier = SearchMatchTier.fromBaseScore(base)
                if (tier.priority >= SearchMatchTier.MULTI_WORD.priority) directCount++ else fuzzyCount++
                val built = buildResult(entry)
                val ranked = applyRankingBoost(base, usageKey(entry, built), defaultImportance, sortMode)
                val unified = buildUnified(entry, built, tier, ranked, hits.size)
                hits.add(TieredHit(tier, ranked, entry.primaryLength, built, unified))
            }
        }
        val filtered = if (directCount >= 5 && fuzzyCount > 18) {
            val trimmed = ArrayList<TieredHit<R>>(directCount + 18)
            var keptFuzzy = 0
            for (h in hits) {
                if (h.tier.priority >= SearchMatchTier.MULTI_WORD.priority) {
                    trimmed.add(h)
                } else if (keptFuzzy < 18) {
                    trimmed.add(h)
                    keptFuzzy++
                }
            }
            trimmed
        } else {
            hits
        }
        return unwrapTiered(filtered)
    }

    private suspend fun <T> searchTenseGuide(
        key: String,
        chapters: List<TenseChapter>,
        plan: SearchQueryPlan,
        sortMode: SearchSortMode,
        defaultImportance: Int = 72,
        wrap: (TenseChapter, String) -> T,
        wrapUnified: (T, SearchMatchTier, Int, Int) -> UnifiedSearchResult
    ): Pair<List<T>, List<UnifiedSearchResult>> {
        val indexed = getTenseGuideIndex(key, chapters)
        currentCoroutineContext().ensureActive()
        return scoreWithUnified(
            indexed = indexed,
            plan = plan,
            sortMode = sortMode,
            defaultImportance = defaultImportance,
            usageKey = { e, _ -> "guide:$key:${e.item.index}" },
            buildResult = { e -> wrap(e.item, extractSnippetForChapter(e.item, plan.qLower, plan.tokens)) },
            buildUnified = { _, item, tier, sc, order -> wrapUnified(item, tier, sc, order) }
        )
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
        // Prioritize the shared single-flight persistent SQLite FTS4 index warm-up first.
        SearchPreparationCoordinator.ensurePrepared(appContext)
        currentCoroutineContext().ensureActive()
        if (allVocabulary.isNotEmpty()) getVocabIndex(allVocabulary)
        currentCoroutineContext().ensureActive()
        if (allGrammar.isNotEmpty()) getGrammarIndex(allGrammar)
        currentCoroutineContext().ensureActive()

        // Skip parsing heavy multi-MB JSON indexes when already persisted in SQLite.
        if (!PersistentSearchIndex.hasPersistedSource(appContext, PersistentSearchIndex.SRC_BOOK_WORD)) {
            getBookWordIndex(appContext)
            currentCoroutineContext().ensureActive()
        }
        if (!PersistentSearchIndex.hasPersistedSource(appContext, PersistentSearchIndex.SRC_PHRASE)) {
            getPhraseIndex(appContext)
            currentCoroutineContext().ensureActive()
        }
        getSurvivalIndex(appContext)
        currentCoroutineContext().ensureActive()
        getProverbIndex(appContext)
        currentCoroutineContext().ensureActive()
        getListeningIndex(appContext)
        currentCoroutineContext().ensureActive()

        if (everydayWordsInput.isNotEmpty()) {
            everydaySlot.getOrBuild {
                everydayWordsInput.size to everydayWordsInput.map { w ->
                    buildIndexedEntry(
                        w, w.korean, "${w.english}\n${w.nepali}",
                        primaryLength = w.korean.length,
                        englishRaw = w.english,
                        nepaliRaw = w.nepali
                    )
                }
            }
        }
        if (extendedVerbsInput.isNotEmpty()) {
            extVerbSlot.getOrBuild {
                extendedVerbsInput.size to extendedVerbsInput.map { v ->
                    buildIndexedEntry(
                        v, v.korean, "${v.english}\n${v.nepali}",
                        extraAllRaw = v.initialConsonant,
                        primaryLength = v.korean.length,
                        englishRaw = v.english,
                        nepaliRaw = v.nepali
                    )
                }
            }
        }
        if (antonymsInput.isNotEmpty()) {
            antonymSlot.getOrBuild {
                antonymsInput.size to antonymsInput.map { p ->
                    buildIndexedEntry(
                        p, "${p.firstWord} ${p.secondWord}", "${p.firstEnglish} ${p.secondEnglish}\n${p.firstNepali} ${p.secondNepali}",
                        englishRaw = "${p.firstEnglish}\n${p.secondEnglish}",
                        nepaliRaw = "${p.firstNepali}\n${p.secondNepali}"
                    )
                }
            }
        }
        if (synonymsInput.isNotEmpty()) {
            synonymSlot.getOrBuild {
                synonymsInput.size to synonymsInput.map { g ->
                    buildIndexedEntry(
                        g, g.synonyms.joinToString(" "), "${g.english}\n${g.nepali}",
                        englishRaw = g.english,
                        nepaliRaw = g.nepali
                    )
                }
            }
        }
        if (homonymsInput.isNotEmpty()) {
            homonymSlot.getOrBuild {
                homonymsInput.size to homonymsInput.map { g ->
                    buildIndexedEntry(
                        g, "${g.word} ${g.words.joinToString(" ")}",
                        g.meanings.joinToString("\n") { "${it.korean} ${it.english} ${it.nepali}" },
                        primaryLength = g.word.length,
                        choseongSource = g.word,
                        englishRaw = g.meanings.joinToString("\n") { it.english },
                        nepaliRaw = g.meanings.joinToString("\n") { it.nepali }
                    )
                }
            }
        }
        if (multiMeaningsInput.isNotEmpty()) {
            multiMeaningSlot.getOrBuild {
                multiMeaningsInput.size to multiMeaningsInput.map { m ->
                    buildIndexedEntry(
                        m, m.word, m.meanings.joinToString("\n") { "${it.english} ${it.nepali}" },
                        primaryLength = m.word.length,
                        englishRaw = m.meanings.joinToString("\n") { it.english },
                        nepaliRaw = m.meanings.joinToString("\n") { it.nepali }
                    )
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
        getSpacingIndex(appContext)
        getNounModIndex(appContext)
        getDemonstrativeIndex(appContext)
        getLoanwordIndex(appContext)
        getDialogueIndex(appContext)
        getRealLifeLabelIndex()
        getHelplineIndex()
        getVerbTransformerIndex()
        // Prepare all reusable practice/generated indexes as well so first search is instant.
        getShadowingIndex()
        currentCoroutineContext().ensureActive()
        getQuizIndex(appContext)
        currentCoroutineContext().ensureActive()
        getSentenceBuildingIndex(appContext)
        currentCoroutineContext().ensureActive()
        getEarTrainingIndex(appContext)
        Unit
    }

    /**
     * Warms up all reusable in-memory search indexes off the main thread for the shared
     * single-flight [SearchPreparationCoordinator]. Skips parsing heavy book-word/phrase JSON
     * when those datasets are already persisted in SQLite.
     */
    internal suspend fun warmUpAllReusableIndexes(context: Context) {
        val appContext = context.applicationContext
        val grammar = try {
            if (cachedGrammarIndex == null) GrammarAssetDataLoader.loadAllGrammarData(appContext) else emptyList()
        } catch (_: Exception) {
            emptyList()
        }
        val vocab = if (cachedVocabIndex == null) VocabularyData.allWords else emptyList()
        warmUp(
            context = appContext,
            allVocabulary = vocab,
            allGrammar = grammar
        )
    }

    internal fun areCoreInMemoryIndexesWarm(): Boolean =
        survivalSlot.value != null &&
            proverbSlot.value != null &&
            listeningSlot.value != null &&
            shadowingSlot.value != null &&
            grammarQuizSlot.value != null &&
            sentenceBuildSlot.value != null &&
            earTrainingSlot.value != null &&
            verbTransformerSlot.value != null

    private fun applyRankingBoost(
        baseScore: Int,
        usageKey: String,
        importance: Int,
        sortMode: SearchSortMode
    ): Int {
        if (baseScore <= 0) return 0
        return when (sortMode) {
            SearchSortMode.RELEVANCE -> {
                // Strictly bounded tie-breaker (0..4) — never overrides match-quality step gaps (15..20)
                baseScore + SearchUsageStore.tieBreakBoost(usageKey).coerceIn(0, 4)
            }
            SearchSortMode.IMPORTANCE -> {
                // Meaningful importance tie-breaker (0..10) — stays strictly within match-quality band
                val impBonus = (importance / 10).coerceIn(0, 10)
                baseScore + impBonus + SearchUsageStore.tieBreakBoost(usageKey).coerceIn(0, 4)
            }
            SearchSortMode.POPULARITY -> {
                // Bounded popularity boost (0..40) — breaks ties among similarly relevant matches
                val popBonus = (SearchUsageStore.popularityScore(usageKey) * 18.0).toInt().coerceIn(0, 40)
                baseScore + popBonus
            }
        }
    }

    private fun scorePersistedDocBase(
        doc: PersistedSearchDoc,
        plan: SearchQueryPlan
    ): Int {
        val qLower = plan.qLower
        val tL = doc.titleLower
        val sL = doc.subtitleLower
        val bL = doc.bodyLower
        if (plan.qChoseong.isNotEmpty()) {
            return when {
                doc.choseong == plan.qChoseong -> 755
                doc.choseong.startsWith(plan.qChoseong) -> 730
                doc.choseong.contains(plan.qChoseong) -> 700
                else -> 0
            }
        }

        val sentenceEnglish = if (doc.source == PersistentSearchIndex.SRC_SENTENCE) {
            doc.extraText.substringBefore('|')
        } else {
            ""
        }
        val (englishSub, nepaliSub) = when (doc.source) {
            PersistentSearchIndex.SRC_SENTENCE -> sentenceEnglish to doc.subtitle
            PersistentSearchIndex.SRC_PHRASE -> doc.subtitle to ""
            PersistentSearchIndex.SRC_BOOK_WORD -> {
                val t1 = doc.extraText.indexOf('\t')
                val t2 = if (t1 >= 0) doc.extraText.indexOf('\t', t1 + 1) else -1
                val enPart = if (t1 >= 0) doc.extraText.substring(0, t1) else doc.subtitle.substringBefore(" • ", doc.subtitle)
                val nePart = when {
                    t1 >= 0 && t2 > t1 -> doc.extraText.substring(t1 + 1, t2)
                    t1 >= 0 -> doc.extraText.substring(t1 + 1)
                    else -> doc.subtitle.substringAfter(" • ", "")
                }
                enPart to nePart
            }
            PersistentSearchIndex.SRC_CULTURE, PersistentSearchIndex.SRC_PDF -> {
                val nePart = doc.subtitle.substringBefore(" • ", "")
                val enPart = doc.subtitle.substringAfter(" • ", doc.subtitle)
                enPart to nePart
            }
            else -> "" to doc.subtitle
        }

        val qGenNorm = plan.qGeneralNorm
        val qEnNorm = plan.qEnglishNorm
        val qNepClean = plan.qNepaliClean

        // Tier 1: Exact Korean title / sentence
        if (tL == qLower ||
            (plan.hasHangul && qGenNorm.isNotEmpty() && SearchTextMatcher.matchesExactNormalizedSegment(doc.title, qGenNorm))
        ) {
            return 1000
        }
        // Tier 2: Exact English match (full field beats multi-meaning comma segment)
        if (qEnNorm.isNotEmpty() && englishSub.isNotEmpty() &&
            SearchTextMatcher.matchesExactNormalizedSegment(englishSub, qEnNorm, isEnglish = true)
        ) {
            val fullMatch = SearchTextMatcher.normalizeEnglish(englishSub) == qEnNorm
            return if (fullMatch) 965 else 950
        }
        // Tier 3: Exact Nepali match (full field beats multi-meaning comma segment)
        if (qNepClean.isNotEmpty() && nepaliSub.isNotEmpty() &&
            SearchTextMatcher.matchesExactNormalizedSegment(nepaliSub, qNepClean, isNepali = true)
        ) {
            val fullMatch = SearchTextMatcher.normalizeNepaliMeaning(nepaliSub) == qNepClean
            return if (fullMatch) 915 else 900
        }
        // Tier 4: Exact whole-word/phrase token inside title, meaning, or paragraph body
        val tokTerm = when {
            qEnNorm.isNotEmpty() -> qEnNorm
            qNepClean.isNotEmpty() -> qNepClean
            else -> qGenNorm
        }
        if (tokTerm.isNotEmpty()) {
            if (SearchTextMatcher.matchesWholeWordToken(doc.title, qGenNorm)) return 860
            if (qEnNorm.isNotEmpty() && englishSub.isNotEmpty() &&
                SearchTextMatcher.matchesWholeWordToken(englishSub, qEnNorm, isEnglish = true)
            ) {
                return 855
            }
            if (qNepClean.isNotEmpty() && nepaliSub.isNotEmpty() &&
                SearchTextMatcher.matchesWholeWordToken(nepaliSub, qNepClean, isNepali = true)
            ) {
                return 850
            }
            if (tokTerm.length >= 2 && SearchTextMatcher.matchesWholeWordToken(
                    doc.body,
                    tokTerm,
                    isEnglish = qEnNorm.isNotEmpty(),
                    isNepali = qNepClean.isNotEmpty()
                )
            ) {
                return 840
            }
        }

        // Tier 5: Strong partial / choseong / Jamo (including punctuation-normalized forms)
        val tNorm = SearchTextMatcher.normalizeGeneral(tL)
        val sNorm = SearchTextMatcher.normalizeGeneral(sL)
        val bNorm = SearchTextMatcher.normalizeGeneral(bL)
        val normQuery = qEnNorm.ifEmpty { qNepClean.ifEmpty { qGenNorm } }

        if (tL.startsWith(qLower) || (qGenNorm.isNotEmpty() && tNorm.startsWith(qGenNorm))) return 760
        if (sL.startsWith(qLower) || (normQuery.isNotEmpty() && sNorm.startsWith(normQuery))) return 740
        if (tL.contains(qLower) || (normQuery.isNotEmpty() && tNorm.contains(normQuery))) return 720
        if (sL.contains(qLower) || (normQuery.isNotEmpty() && sNorm.contains(normQuery))) return 700
        if (bL.contains(qLower) || (normQuery.isNotEmpty() && bNorm.contains(normQuery))) return 680

        if (plan.hasDevanagari && plan.qNepaliNorm.isNotEmpty()) {
            val subNorm = FuzzyTextMatcher.normalizeNepaliPreservingLength(sL)
            if (subNorm.contains(plan.qNepaliNorm)) return 695
            val bodyNorm = FuzzyTextMatcher.normalizeNepaliPreservingLength(bL)
            if (bodyNorm.contains(plan.qNepaliNorm)) return 675
        }

        if (plan.tokens.size > 1 && allTokensPresent("$tL\n$sL\n$bL", plan.tokens, "$tNorm $sNorm $bNorm")) return 520

        if (plan.hasIncompleteJamo && plan.qJamo.length >= 2) {
            return when {
                FuzzyTextMatcher.matchesIncompleteHangulJamo(doc.title, plan.qJamo) -> 725
                FuzzyTextMatcher.matchesIncompleteHangulJamo(doc.subtitle, plan.qJamo) -> 685
                FuzzyTextMatcher.matchesIncompleteHangulJamo(doc.body, plan.qJamo) -> 655
                else -> 0
            }
        }

        if (plan.allowEditFuzzy) {
            val candTokens = FuzzyTextMatcher.extractFuzzyTokens(tL, "$sL $bL", maxTokens = 72)
            return if (plan.tokens.size <= 1) {
                var best = 0
                for (ct in candTokens) {
                    val q = FuzzyTextMatcher.fuzzyTokenQuality(qLower, ct)
                    if (q == 1) {
                        best = 250
                        break
                    } else if (q == 2 && best == 0) {
                        best = 200
                    }
                }
                best
            } else {
                val allHit = plan.tokens.indices.all { i ->
                    FuzzyTextMatcher.tokenMatchesAnySmart(
                        qToken = plan.tokens[i],
                        qJamo = plan.tokenJamos[i],
                        qNepaliNorm = plan.tokenNepaliNorms[i],
                        candTokens = candTokens,
                        allLower = "$tL\n$sL\n$bL",
                        nepaliAllNorm = ""
                    ) > 0
                }
                if (allHit) 250 else 0
            }
        }
        return 0
    }

    private fun scorePersistedDoc(
        doc: PersistedSearchDoc,
        plan: SearchQueryPlan,
        sortMode: SearchSortMode
    ): Int {
        val base = scorePersistedDocBase(doc, plan)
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
        sortMode: SearchSortMode = SearchSortMode.RELEVANCE,
        onPartialResult: ((DeepSearchResults) -> Unit)? = null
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
                val scored = ArrayList<Triple<SearchMatchTier, ScoredHit<VocabularyWord>, Unit>>(64)
                for (i in indexed.indices) {
                    if ((i and 511) == 0) currentCoroutineContext().ensureActive()
                    val entry = indexed[i]
                    val base = scoreEntry(entry, plan)
                    if (base > 0) {
                        val w = entry.item
                        val tier = SearchMatchTier.fromBaseScore(base)
                        val ranked = applyRankingBoost(base, "vocab:${w.id}", 90, sortMode)
                        scored.add(Triple(tier, ScoredHit(ranked, entry.primaryLength, w), Unit))
                    }
                }
                scored.sortWith { a, b ->
                    val tc = b.first.priority.compareTo(a.first.priority)
                    if (tc != 0) return@sortWith tc
                    val sc = b.second.score.compareTo(a.second.score)
                    if (sc != 0) return@sortWith sc
                    a.second.tieLen.compareTo(b.second.tieLen)
                }
                val sorted = scored.mapTo(ArrayList(scored.size)) { it.second.item }
                val snippets = HashMap<String, String>()
                for (i in sorted.indices) {
                    val w = sorted[i]
                    val visible = "${w.koreanRaw} ${w.nepaliMeaning} ${w.englishMeaning}"
                    if (visible.lowercase().contains(qLower)) continue
                    findHiddenMatchSnippet(
                        visibleText = visible,
                        qLower = qLower,
                        tokens = tokens,
                        candidates = listOf(
                            "Roman" to w.romanization,
                            "Note" to w.notes
                        )
                    )?.let { snippets[w.id] = it }
                }
                val unified = scored.mapIndexed { idx, t ->
                    val w = t.second.item
                    UnifiedSearchResult.Vocab(
                        word = w,
                        matchSnippet = snippets[w.id],
                        stableKey = "voc_${w.id}",
                        matchTier = t.first,
                        score = t.second.score,
                        originalOrder = idx
                    )
                }
                Triple(sorted, snippets, unified)
            }

            val grammarJob = async {
                val indexed = getGrammarIndex(allGrammar)
                val scored = ArrayList<Triple<SearchMatchTier, ScoredHit<GrammarItem>, Unit>>(64)
                for (i in indexed.indices) {
                    if ((i and 511) == 0) currentCoroutineContext().ensureActive()
                    val entry = indexed[i]
                    val base = scoreEntry(entry, plan)
                    if (base > 0) {
                        val item = entry.item
                        val tier = SearchMatchTier.fromBaseScore(base)
                        val ranked = applyRankingBoost(base, "grammar:${item.id}", 92, sortMode)
                        scored.add(Triple(tier, ScoredHit(ranked, entry.primaryLength, item), Unit))
                    }
                }
                scored.sortWith { a, b ->
                    val tc = b.first.priority.compareTo(a.first.priority)
                    if (tc != 0) return@sortWith tc
                    val sc = b.second.score.compareTo(a.second.score)
                    if (sc != 0) return@sortWith sc
                    a.second.tieLen.compareTo(b.second.tieLen)
                }
                val sorted = scored.mapTo(ArrayList(scored.size)) { it.second.item }
                val snippets = HashMap<String, String>()
                for (i in sorted.indices) {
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
                    findHiddenMatchSnippet(visible, qLower, tokens, candidates)?.let { snippets[item.id] = it }
                }
                val unified = scored.mapIndexed { idx, t ->
                    val item = t.second.item
                    UnifiedSearchResult.Grammar(
                        item = item,
                        matchSnippet = snippets[item.id],
                        stableKey = "grm_${item.id}",
                        matchTier = t.first,
                        score = t.second.score,
                        originalOrder = idx
                    )
                }
                Triple(sorted, snippets, unified)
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
                        buildIndexedEntry(w, w.korean, "${w.english}\n${w.nepali}", primaryLength = w.korean.length, englishRaw = w.english, nepaliRaw = w.nepali)
                    }).also { everydaySlot.value = it }

                val antPair = antonymSlot.value?.takeIf { it.first == antonyms.size }
                    ?: (antonyms.size to antonyms.map { p ->
                        buildIndexedEntry(p, "${p.firstWord} ${p.secondWord}", "${p.firstEnglish} ${p.secondEnglish}\n${p.firstNepali} ${p.secondNepali}", englishRaw = "${p.firstEnglish}\n${p.secondEnglish}", nepaliRaw = "${p.firstNepali}\n${p.secondNepali}")
                    }).also { antonymSlot.value = it }

                val synPair = synonymSlot.value?.takeIf { it.first == synonyms.size }
                    ?: (synonyms.size to synonyms.map { g ->
                        buildIndexedEntry(g, g.synonyms.joinToString(" "), "${g.english}\n${g.nepali}", englishRaw = g.english, nepaliRaw = g.nepali)
                    }).also { synonymSlot.value = it }

                val homPair = homonymSlot.value?.takeIf { it.first == homonyms.size }
                    ?: (homonyms.size to homonyms.map { g ->
                        buildIndexedEntry(g, "${g.word} ${g.words.joinToString(" ")}", g.meanings.joinToString("\n") { "${it.korean} ${it.english} ${it.nepali}" }, primaryLength = g.word.length, choseongSource = g.word, englishRaw = g.meanings.joinToString("\n") { it.english }, nepaliRaw = g.meanings.joinToString("\n") { it.nepali })
                    }).also { homonymSlot.value = it }

                val mulPair = multiMeaningSlot.value?.takeIf { it.first == multiMeanings.size }
                    ?: (multiMeanings.size to multiMeanings.map { m ->
                        buildIndexedEntry(m, m.word, m.meanings.joinToString("\n") { "${it.english} ${it.nepali}" }, primaryLength = m.word.length, englishRaw = m.meanings.joinToString("\n") { it.english }, nepaliRaw = m.meanings.joinToString("\n") { it.nepali })
                    }).also { multiMeaningSlot.value = it }

                val verbPair = extVerbSlot.value?.takeIf { it.first == extVerbs.size }
                    ?: (extVerbs.size to extVerbs.map { v ->
                        buildIndexedEntry(v, v.korean, "${v.english}\n${v.nepali}", extraAllRaw = v.initialConsonant, primaryLength = v.korean.length, englishRaw = v.english, nepaliRaw = v.nepali)
                    }).also { extVerbSlot.value = it }

                val (evOut, evU) = scoreWithUnified(
                    evPair.second, plan, sortMode, defaultImportance = 78,
                    usageKey = { _, w -> "everyday:${w.id}" },
                    buildResult = { it.item },
                    buildUnified = { _, w, tier, sc, ord -> UnifiedSearchResult.Everyday(w, "ev_${w.id}_${w.korean}_$ord", tier, sc, ord) }
                )
                val (antOut, antU) = scoreWithUnified(
                    antPair.second, plan, sortMode, defaultImportance = 68,
                    usageKey = { _, p -> "antonym:${p.id}" },
                    buildResult = { it.item },
                    buildUnified = { _, p, tier, sc, ord -> UnifiedSearchResult.Antonym(p, "ant_${p.id}_${p.firstWord}_$ord", tier, sc, ord) }
                )
                val (synOut, synU) = scoreWithUnified(
                    synPair.second, plan, sortMode, defaultImportance = 68,
                    usageKey = { _, g -> "synonym:${g.id}" },
                    buildResult = { it.item },
                    buildUnified = { _, g, tier, sc, ord -> UnifiedSearchResult.Synonym(g, "syn_${g.id}_${g.english}_$ord", tier, sc, ord) }
                )
                val (homOut, homU) = scoreWithUnified(
                    homPair.second, plan, sortMode, defaultImportance = 68,
                    usageKey = { _, g -> "homonym:${g.word}" },
                    buildResult = { it.item },
                    buildUnified = { _, g, tier, sc, ord -> UnifiedSearchResult.Homonym(g, "hom_${g.word}_$ord", tier, sc, ord) }
                )
                val (mulOut, mulU) = scoreWithUnified(
                    mulPair.second, plan, sortMode, defaultImportance = 68,
                    usageKey = { _, m -> "multi:${m.word}" },
                    buildResult = { it.item },
                    buildUnified = { _, m, tier, sc, ord -> UnifiedSearchResult.MultiMeaning(m, "mul_${m.word}_$ord", tier, sc, ord) }
                )
                val verbSnippets = HashMap<String, String>()
                val (verbOut, verbU) = scoreWithUnified(
                    verbPair.second, plan, sortMode, defaultImportance = 76,
                    usageKey = { _, v -> "verb:${v.korean}" },
                    buildResult = { e ->
                        val v = e.item
                        findHiddenMatchSnippet(
                            "${v.korean} ${v.nepali} ${v.english}",
                            qLower, tokens,
                            listOf("Consonant" to v.initialConsonant)
                        )?.let { verbSnippets["${v.korean}|${v.english}"] = it }
                        v
                    },
                    buildUnified = { _, v, tier, sc, ord ->
                        val snip = verbSnippets["${v.korean}|${v.english}"]
                        UnifiedSearchResult.ExtVerb(v, snip, "evb_${v.korean}_${v.english}_$ord", tier, sc, ord)
                    }
                )

                val allExtU = ArrayList<UnifiedSearchResult>(evU.size + antU.size + synU.size + homU.size + mulU.size + verbU.size).apply {
                    addAll(evU); addAll(antU); addAll(synU); addAll(homU); addAll(mulU); addAll(verbU)
                }
                ExtWordsBundle(evOut, antOut, synOut, homOut, mulOut, verbOut, verbSnippets, allExtU)
            }

            val bookWordsJob = async(Dispatchers.IO) {
                val grouped = LinkedHashMap<String, Pair<Int, MutableList<BookWordSearchHit>>>()
                if (PersistentSearchIndex.hasPersistedSource(appContext, PersistentSearchIndex.SRC_BOOK_WORD)) {
                    val docs = PersistentSearchIndex.searchSourceWithFallback(
                        appContext, PersistentSearchIndex.SRC_BOOK_WORD, plan, limit = 180
                    )
                    for (i in docs.indices) {
                        if ((i and 63) == 0) currentCoroutineContext().ensureActive()
                        val d = docs[i]
                        val sc = scorePersistedDocBase(d, plan)
                        if (sc <= 0) continue
                        val parts = d.extraText.split('\t')
                        val en = parts.getOrNull(0).orEmpty()
                        val np = parts.getOrNull(1).orEmpty()
                        val refsRaw = parts.getOrNull(2).orEmpty()
                        val parsedRefs = if (refsRaw.isNotBlank()) {
                            refsRaw.split(";;").mapNotNull { seg ->
                                val sep = seg.indexOf("::")
                                if (sep < 0) return@mapNotNull null
                                val chNum = seg.substring(0, sep).toIntOrNull()?.takeIf { it > 0 }
                                val chTitle = seg.substring(sep + 2)
                                BookChapterRef(chNum, chTitle)
                            }
                        } else {
                            emptyList()
                        }
                        val word = BookWord(id = d.extraIntB, korean = d.title, nepali = np, english = en)
                        val key = d.titleLower.trim()
                        val refsToAdd = if (parsedRefs.isNotEmpty()) {
                            parsedRefs.map { ref ->
                                BookWordSearchHit(
                                    word = word,
                                    chapterNumber = ref.chapterNumber,
                                    chapterTitle = ref.chapterTitle
                                )
                            }
                        } else {
                            listOf(
                                BookWordSearchHit(
                                    word = word,
                                    chapterNumber = null,
                                    chapterTitle = "Master Book Vocabulary"
                                )
                            )
                        }
                        val existing = grouped[key]
                        if (existing == null) {
                            grouped[key] = sc to refsToAdd.toMutableList()
                        } else {
                            existing.second.addAll(refsToAdd)
                            if (sc > existing.first) grouped[key] = sc to existing.second
                        }
                    }
                } else {
                    val indexed = getBookWordIndex(appContext)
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
                }
                val scored = ArrayList<Triple<SearchMatchTier, ScoredHit<BookWordSearchHit>, String>>(grouped.size)
                var directCount = 0
                var fuzzyCount = 0
                for ((baseScore, group) in grouped.values) {
                    if (baseScore >= 300) directCount++ else fuzzyCount++
                    val preferredFirst = group.firstOrNull { it.chapterNumber != null } ?: group.first()
                    val tier = SearchMatchTier.fromBaseScore(baseScore)
                    val ranked = applyRankingBoost(baseScore, "bookword:${preferredFirst.word.korean}", 84, sortMode)
                    val chapterRefs = group
                        .asSequence()
                        .map { BookChapterRef(it.chapterNumber, it.chapterTitle) }
                        .distinctBy { it.chapterNumber to it.chapterTitle }
                        .let { refs ->
                            val realChapters = refs.filter { it.chapterNumber != null }.toList()
                            realChapters.ifEmpty { refs.toList() }
                        }
                    val copied = preferredFirst.copy(foundInChapters = chapterRefs, matchSnippet = null)
                    scored.add(
                        Triple(
                            tier,
                            ScoredHit(ranked, preferredFirst.word.korean.length, copied),
                            "bw_${copied.chapterNumber ?: 0}_${copied.word.id}_${copied.word.korean}_${copied.word.english}"
                        )
                    )
                }
                val filteredTriples = if (directCount >= 5 && fuzzyCount > 18) {
                    val trimmed = ArrayList<Triple<SearchMatchTier, ScoredHit<BookWordSearchHit>, String>>(directCount + 18)
                    var keptFuzzy = 0
                    for (t in scored) {
                        if (t.first.priority >= SearchMatchTier.MULTI_WORD.priority) trimmed.add(t)
                        else if (keptFuzzy < 18) {
                            trimmed.add(t)
                            keptFuzzy++
                        }
                    }
                    trimmed
                } else {
                    scored
                }
                filteredTriples.sortWith { a, b ->
                    val tc = b.first.priority.compareTo(a.first.priority)
                    if (tc != 0) return@sortWith tc
                    val sc = b.second.score.compareTo(a.second.score)
                    if (sc != 0) return@sortWith sc
                    a.second.tieLen.compareTo(b.second.tieLen)
                }
                val out = filteredTriples.mapTo(ArrayList(filteredTriples.size)) { it.second.item }
                for (i in out.indices) {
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
                val unified = out.mapIndexed { idx, h ->
                    val triple = filteredTriples[idx]
                    UnifiedSearchResult.BookWord(
                        hit = h,
                        stableKey = "${triple.third}_$idx",
                        matchTier = triple.first,
                        score = triple.second.score,
                        originalOrder = idx
                    )
                }
                out to unified
            }

            // Single PDF search implementation: persistent SQLite index sourced strictly from epstopik_index.json.
            // Never extracts from PDF files and has no duplicate in-memory PDF cache or fallback.
            val pdfJob = async(Dispatchers.IO) {
                currentCoroutineContext().ensureActive()
                if (!SearchPreparationCoordinator.isReady(appContext)) {
                    SearchPreparationCoordinator.ensurePrepared(appContext)
                }
                currentCoroutineContext().ensureActive()
                val docs = PersistentSearchIndex.searchTextbookJson(appContext, plan, limit = 160)
                val chMap = chapters.associateBy { it.chapterNumber }
                val bestPerPage = HashMap<Long, Triple<SearchMatchTier, ScoredHit<BookPdfSearchHit>, String>>(32)
                for (i in docs.indices) {
                    if ((i and 31) == 0) currentCoroutineContext().ensureActive()
                    val d = docs[i]
                    val chNum = d.extraIntA
                    val pdfPage = d.extraIntB
                    val ch = chMap[chNum] ?: continue
                    val base = scorePersistedDocBase(d, plan)
                    if (base <= 0) continue
                    val tier = SearchMatchTier.fromBaseScore(base)
                    val sc = applyRankingBoost(base, "${d.source}:${d.sourceKey}", d.importance, sortMode)
                    val key = chapterPageKey(chNum, pdfPage)
                    val existing = bestPerPage[key]
                    if (existing == null || tier.priority > existing.first.priority || (tier == existing.first && sc > existing.second.score)) {
                        val parts = d.extraText.split("|")
                        val printedPage = parts.getOrNull(0)?.toIntOrNull()
                            ?: BookPdfPageMapper.toPrintedPageOrNull(chNum, pdfPage)
                        val bookNum = parts.getOrNull(1)?.toIntOrNull()
                            ?: BookPdfPageMapper.bookNumberForChapter(chNum)
                        val snippet = extractExactSentence(d.body, qLower, tokens, maxChars = 190)
                        val hit = BookPdfSearchHit(
                            chapter = ch,
                            isDownloaded = chNum in 1..60 && BookMeaningsDataLoader.isPdfDownloaded(appContext, chNum),
                            pageNumber = pdfPage,
                            snippet = snippet,
                            matchedInTitleOnly = false,
                            printedPageNumber = printedPage,
                            bookNumber = bookNum,
                            paragraphIndex = d.extraIntC
                        )
                        bestPerPage[key] = Triple(
                            tier,
                            ScoredHit(sc, (chNum shl 10) + (printedPage ?: pdfPage), hit),
                            "pdf_${chNum}_${pdfPage}_${d.extraIntC}"
                        )
                    }
                }
                val list = bestPerPage.values.toMutableList()
                list.sortWith { a, b ->
                    val tc = b.first.priority.compareTo(a.first.priority)
                    if (tc != 0) return@sortWith tc
                    val sc = b.second.score.compareTo(a.second.score)
                    if (sc != 0) return@sortWith sc
                    a.second.tieLen.compareTo(b.second.tieLen)
                }
                val items = list.map { it.second.item }
                val unified = list.mapIndexed { idx, t ->
                    UnifiedSearchResult.BookPdf(
                        hit = t.second.item,
                        stableKey = "${t.third}_$idx",
                        matchTier = t.first,
                        score = t.second.score,
                        originalOrder = idx
                    )
                }
                Triple(items, chapters.size.coerceAtLeast(1), unified)
            }

            val phrasesJob = async(Dispatchers.IO) {
                if (PersistentSearchIndex.hasPersistedSource(appContext, PersistentSearchIndex.SRC_PHRASE)) {
                    val docs = PersistentSearchIndex.searchSourceWithFallback(
                        appContext, PersistentSearchIndex.SRC_PHRASE, plan, limit = 180
                    )
                    val scored = ArrayList<TieredHit<PhraseSearchHit>>(docs.size)
                    for (i in docs.indices) {
                        if ((i and 63) == 0) currentCoroutineContext().ensureActive()
                        val d = docs[i]
                        val base = scorePersistedDocBase(d, plan)
                        if (base <= 0) continue
                        val tier = SearchMatchTier.fromBaseScore(base)
                        val sc = applyRankingBoost(base, "phrase:${d.sourceKey}", d.importance, sortMode)
                        val parts = d.extraText.split('\t')
                        val catFile = parts.getOrNull(0).orEmpty()
                        val catTitle = parts.getOrNull(1).orEmpty()
                        val pNepali = parts.getOrNull(2).orEmpty()
                        val hit = PhraseSearchHit(
                            phrase = PhraseItem(id = d.extraIntA, korean = d.title, english = d.subtitle, nepali = pNepali),
                            categoryTitle = catTitle,
                            categoryFilename = catFile
                        )
                        scored.add(
                            TieredHit(
                                tier, sc, d.title.length, hit,
                                UnifiedSearchResult.Phrase(hit, "phr_${catFile}_${d.extraIntA}_${scored.size}", tier, sc, scored.size)
                            )
                        )
                    }
                    val (sorted, sortedU) = unwrapTiered(scored)
                    Triple(sorted, PersistentSearchIndex.getPersistedSourceCount(appContext, PersistentSearchIndex.SRC_PHRASE), sortedU)
                } else {
                    val (phraseCatCount, indexed) = getPhraseIndex(appContext)
                    val (sorted, sortedU) = scoreWithUnified(
                        indexed, plan, sortMode, defaultImportance = 74,
                        usageKey = { _, h -> "phrase:${h.categoryFilename}:${h.phrase.id}" },
                        buildResult = { it.item },
                        buildUnified = { _, h, tier, sc, ord ->
                            UnifiedSearchResult.Phrase(h, "phr_${h.categoryFilename}_${h.phrase.id}_$ord", tier, sc, ord)
                        }
                    )
                    Triple(sorted, phraseCatCount, sortedU)
                }
            }

            // Culture & Information (60 chapters) via persistent SQLite index (zero JSON re-parse on reopen!)
            val cultureJob = async(Dispatchers.IO) {
                val seenChapters = HashSet<Int>(32)
                val scored = ArrayList<TieredHit<CultureInfoSearchHit>>(16)
                if (PersistentSearchIndex.isIndexBuilt(appContext)) {
                    val docs = PersistentSearchIndex.querySource(appContext, PersistentSearchIndex.SRC_CULTURE, q, limit = 60)
                    for (d in docs) {
                        if (!seenChapters.add(d.extraIntA)) continue
                        val base = scorePersistedDocBase(d, plan)
                        if (base > 0) {
                            val tier = SearchMatchTier.fromBaseScore(base)
                            val sc = applyRankingBoost(base, "${d.source}:${d.sourceKey}", d.importance, sortMode)
                            val snippet = extractExactSentence(d.body.ifBlank { d.extraText }, qLower, tokens, maxChars = 180)
                            val parts = d.subtitle.split(" • ")
                            val hit = CultureInfoSearchHit(
                                chapterNumber = d.extraIntA,
                                title = d.title,
                                titleNepali = parts.getOrNull(0).orEmpty(),
                                titleEnglish = parts.getOrNull(1).orEmpty(),
                                wordCount = d.extraIntB,
                                snippet = snippet
                            )
                            scored.add(
                                TieredHit(
                                    tier, sc, d.extraIntA, hit,
                                    UnifiedSearchResult.CultureInfo(hit, "cult_${hit.chapterNumber}", tier, sc, scored.size)
                                )
                            )
                        }
                    }
                } else {
                    val summaries = CultureInfoRepository.loadIndex(appContext)
                    for (s in summaries) {
                        if (!seenChapters.add(s.chapterNumber)) continue
                        val hay = "${s.title} ${s.titleNepali} ${s.titleEnglish} ${s.preview}".lowercase()
                        val hayNorm = SearchTextMatcher.normalizeGeneral(hay)
                        val titleNorm = SearchTextMatcher.normalizeGeneral(s.title)
                        val cho = if (plan.qChoseong.isNotEmpty()) SearchIntelligence.extractChoseong("${s.title} ${s.preview}") else ""
                        val base = when {
                            plan.qChoseong.isNotEmpty() -> if (cho.contains(plan.qChoseong)) 700 else 0
                            s.title.lowercase() == qLower ||
                                (plan.hasHangul && plan.qGeneralNorm.isNotEmpty() && titleNorm == plan.qGeneralNorm) -> 1000
                            plan.isLatinOnlyQuery && s.titleEnglish.isNotBlank() &&
                                SearchTextMatcher.matchesExactNormalizedSegment(s.titleEnglish, plan.qEnglishNorm, isEnglish = true) -> 950
                            plan.hasDevanagari && s.titleNepali.isNotBlank() &&
                                SearchTextMatcher.matchesExactNormalizedSegment(s.titleNepali, plan.qNepaliClean, isNepali = true) -> 900
                            plan.isLatinOnlyQuery && s.titleEnglish.isNotBlank() &&
                                SearchTextMatcher.matchesWholeWordToken(s.titleEnglish, plan.qEnglishNorm, isEnglish = true) -> 855
                            s.title.lowercase().contains(qLower) ||
                                (plan.qGeneralNorm.isNotEmpty() && titleNorm.contains(plan.qGeneralNorm)) -> 720
                            hay.contains(qLower) ||
                                (plan.qGeneralNorm.isNotEmpty() && hayNorm.contains(plan.qGeneralNorm)) -> 680
                            plan.tokens.size > 1 && allTokensPresent(hay, plan.tokens, hayNorm) -> 500
                            else -> 0
                        }
                        if (base > 0) {
                            val tier = SearchMatchTier.fromBaseScore(base)
                            val ranked = applyRankingBoost(base, "culture:${s.chapterNumber}", 76, sortMode)
                            val hit = CultureInfoSearchHit(
                                chapterNumber = s.chapterNumber,
                                title = s.title,
                                titleNepali = s.titleNepali,
                                titleEnglish = s.titleEnglish,
                                wordCount = s.wordCount,
                                snippet = s.preview
                            )
                            scored.add(
                                TieredHit(
                                    tier, ranked, s.chapterNumber, hit,
                                    UnifiedSearchResult.CultureInfo(hit, "cult_${hit.chapterNumber}", tier, ranked, scored.size)
                                )
                            )
                        }
                    }
                }
                unwrapTiered(scored)
            }

            // Sentence Library (1,122 sentences) via persistent SQLite index (zero JSON re-parse on reopen!)
            val sentenceLibJob = async(Dispatchers.IO) {
                val seenIds = HashSet<String>(64)
                val scored = ArrayList<TieredHit<SentenceLibrarySearchHit>>(32)
                if (PersistentSearchIndex.isIndexBuilt(appContext)) {
                    val docs = PersistentSearchIndex.querySource(appContext, PersistentSearchIndex.SRC_SENTENCE, q, limit = 80)
                    for (d in docs) {
                        if (!seenIds.add(d.sourceKey)) continue
                        val base = scorePersistedDocBase(d, plan)
                        if (base > 0) {
                            val tier = SearchMatchTier.fromBaseScore(base)
                            val sc = applyRankingBoost(base, "${d.source}:${d.sourceKey}", d.importance, sortMode)
                            val meta = d.extraText.split("|")
                            val sEnglish = meta.getOrNull(0).orEmpty()
                            val sLevel = meta.getOrNull(1).orEmpty()
                            val sGrammar = meta.getOrNull(2).orEmpty()
                            val sTopic = meta.getOrNull(3).orEmpty()
                            val snippet = findHiddenMatchSnippet(
                                visibleText = "${d.title} ${d.subtitle} $sEnglish",
                                qLower = qLower,
                                tokens = tokens,
                                candidates = listOf(
                                    "Grammar" to sGrammar,
                                    "Topic" to sTopic,
                                    "Level" to sLevel
                                )
                            )
                            val hit = SentenceLibrarySearchHit(
                                id = d.sourceKey,
                                level = sLevel,
                                korean = d.title,
                                english = sEnglish,
                                nepali = d.subtitle,
                                grammar = sGrammar,
                                topic = sTopic,
                                matchSnippet = snippet
                            )
                            scored.add(
                                TieredHit(
                                    tier, sc, d.title.length, hit,
                                    UnifiedSearchResult.SentenceLibrary(hit, "slib_${hit.id}", tier, sc, scored.size)
                                )
                            )
                        }
                    }
                } else {
                    val summaries = SentenceLibraryRepository.loadSummaries(appContext)
                    for (s in summaries) {
                        if (!seenIds.add(s.id)) continue
                        val base = when {
                            plan.qChoseong.isNotEmpty() -> {
                                val cho = SearchIntelligence.extractChoseong(s.korean)
                                if (cho.contains(plan.qChoseong)) 700 else 0
                            }
                            s.korean.lowercase() == qLower ||
                                (plan.hasHangul && plan.qGeneralNorm.isNotEmpty() &&
                                    SearchTextMatcher.matchesExactNormalizedSegment(s.korean, plan.qGeneralNorm)) -> 1000
                            plan.isLatinOnlyQuery && SearchTextMatcher.matchesExactNormalizedSegment(s.english, plan.qEnglishNorm, isEnglish = true) -> 950
                            plan.hasDevanagari && SearchTextMatcher.matchesExactNormalizedSegment(s.nepali, plan.qNepaliClean, isNepali = true) -> 900
                            plan.isLatinOnlyQuery && SearchTextMatcher.matchesWholeWordToken(s.english, plan.qEnglishNorm, isEnglish = true) -> 855
                            plan.hasDevanagari && SearchTextMatcher.matchesWholeWordToken(s.nepali, plan.qNepaliClean, isNepali = true) -> 850
                            s.korean.lowercase().startsWith(qLower) ||
                                (plan.qGeneralNorm.isNotEmpty() && SearchTextMatcher.normalizeGeneral(s.korean).startsWith(plan.qGeneralNorm)) -> 760
                            s.korean.lowercase().contains(qLower) ||
                                (plan.qGeneralNorm.isNotEmpty() && SearchTextMatcher.normalizeGeneral(s.korean).contains(plan.qGeneralNorm)) -> 720
                            s.nepali.lowercase().contains(qLower) -> 700
                            s.searchLower.contains(qLower) ||
                                (plan.qGeneralNorm.isNotEmpty() && SearchTextMatcher.normalizeGeneral(s.searchLower).contains(plan.qGeneralNorm)) -> 680
                            plan.tokens.size > 1 && allTokensPresent(s.searchLower, plan.tokens, SearchTextMatcher.normalizeGeneral(s.searchLower)) -> 500
                            else -> 0
                        }
                        if (base > 0) {
                            val tier = SearchMatchTier.fromBaseScore(base)
                            val ranked = applyRankingBoost(base, "sentence:${s.id}", 82, sortMode)
                            val snippet = findHiddenMatchSnippet(
                                visibleText = "${s.korean} ${s.nepali} ${s.english}",
                                qLower = qLower,
                                tokens = tokens,
                                candidates = listOf(
                                    "Grammar" to s.grammar,
                                    "Topic" to s.topic,
                                    "Level" to s.level
                                )
                            )
                            val hit = SentenceLibrarySearchHit(
                                id = s.id,
                                level = s.level,
                                korean = s.korean,
                                english = s.english,
                                nepali = s.nepali,
                                grammar = s.grammar,
                                topic = s.topic,
                                matchSnippet = snippet
                            )
                            scored.add(
                                TieredHit(
                                    tier, ranked, s.korean.length, hit,
                                    UnifiedSearchResult.SentenceLibrary(hit, "slib_${hit.id}", tier, ranked, scored.size)
                                )
                            )
                        }
                    }
                }
                unwrapTiered(scored)
            }

            // Realistic Korean Conversation Collections (17 situations across 4 speech levels)
            val conversationsJob = async(Dispatchers.IO) {
                val entries = ConversationCollectionsRepository.loadAll(appContext)
                val scored = ArrayList<TieredHit<ConversationSearchHit>>(entries.size.coerceAtMost(24))
                for (c in entries) {
                    currentCoroutineContext().ensureActive()
                    val titleKoLower = c.titleKorean.lowercase()
                    val titleEnLower = c.titleEnglish.lowercase()
                    val titleNeLower = c.titleNepali.lowercase()
                    val visibleCombined = "${c.titleKorean} ${c.titleNepali} ${c.titleEnglish} ${c.situationCategory} ${c.speechLevel}"
                    val exchangeJoined = c.exchanges.joinToString("\n") { "${it.korean} ${it.english} ${it.nepali}" }
                    val vocabJoined = c.vocabulary.joinToString("\n") { "${it.korean} ${it.english} ${it.nepali}" }
                    val grammarJoined = c.grammarNotes.joinToString("\n") { "${it.pattern} ${it.meaningEnglish} ${it.meaningNepali} ${it.explanationNepali}" }
                    val contextJoined = "${c.contextNoteEnglish} ${c.contextNoteNepali}"
                    val fullLower = c.searchLower
                    val fullNorm = SearchTextMatcher.normalizeGeneral(fullLower)

                    val base = when {
                        plan.qChoseong.isNotEmpty() -> {
                            val cho = SearchIntelligence.extractChoseong("${c.titleKorean} $exchangeJoined")
                            if (cho.contains(plan.qChoseong)) 700 else 0
                        }
                        titleKoLower == qLower ||
                            (plan.hasHangul && plan.qGeneralNorm.isNotEmpty() &&
                                SearchTextMatcher.matchesExactNormalizedSegment(c.titleKorean, plan.qGeneralNorm)) -> 1000
                        plan.isLatinOnlyQuery && SearchTextMatcher.matchesExactNormalizedSegment(c.titleEnglish, plan.qEnglishNorm, isEnglish = true) -> 950
                        plan.hasDevanagari && SearchTextMatcher.matchesExactNormalizedSegment(c.titleNepali, plan.qNepaliClean, isNepali = true) -> 900
                        plan.isLatinOnlyQuery && SearchTextMatcher.matchesWholeWordToken(c.titleEnglish, plan.qEnglishNorm, isEnglish = true) -> 855
                        plan.hasDevanagari && SearchTextMatcher.matchesWholeWordToken(c.titleNepali, plan.qNepaliClean, isNepali = true) -> 850
                        plan.hasHangul && c.exchanges.any {
                            SearchTextMatcher.matchesWholeWordToken(it.korean, plan.qGeneralNorm)
                        } -> 845
                        plan.isLatinOnlyQuery && c.exchanges.any {
                            SearchTextMatcher.matchesWholeWordToken(it.english, plan.qEnglishNorm, isEnglish = true)
                        } -> 840
                        plan.hasDevanagari && c.exchanges.any {
                            SearchTextMatcher.matchesWholeWordToken(it.nepali, plan.qNepaliClean, isNepali = true)
                        } -> 840
                        titleKoLower.startsWith(qLower) || titleEnLower.startsWith(qLower) -> 760
                        titleKoLower.contains(qLower) || titleEnLower.contains(qLower) || titleNeLower.contains(qLower) -> 720
                        fullLower.contains(qLower) ||
                            (plan.qGeneralNorm.isNotEmpty() && fullNorm.contains(plan.qGeneralNorm)) -> 680
                        plan.tokens.size > 1 && allTokensPresent(fullLower, plan.tokens, fullNorm) -> 500
                        plan.hasDevanagari && plan.qNepaliNorm.isNotEmpty() &&
                            FuzzyTextMatcher.normalizeNepaliPreservingLength(fullLower).contains(plan.qNepaliNorm) -> 665
                        plan.hasIncompleteJamo && plan.qJamo.length >= 2 &&
                            FuzzyTextMatcher.matchesIncompleteHangulJamo("${c.titleKorean} $exchangeJoined", plan.qJamo) -> 660
                        else -> 0
                    }

                    if (base > 0) {
                        val tier = SearchMatchTier.fromBaseScore(base)
                        val sc = applyRankingBoost(base, "conv:${c.id}", 78, sortMode)
                        val matchedExchange = c.exchanges.firstOrNull { ex ->
                            matchFields(plan, ex.korean, ex.english, ex.nepali)
                        }
                        val matchedVocab = c.vocabulary.firstOrNull { v ->
                            matchFields(plan, v.korean, v.english, v.nepali)
                        }
                        val matchedGrammar = c.grammarNotes.firstOrNull { g ->
                            matchFields(plan, g.pattern, g.meaningEnglish, g.meaningNepali, g.explanationNepali)
                        }
                        val snippet = findHiddenMatchSnippet(
                            visibleText = visibleCombined,
                            qLower = qLower,
                            tokens = tokens,
                            candidates = listOf(
                                "Dialogue" to (matchedExchange?.let { "${it.speaker}: ${it.korean} — ${it.nepali}" } ?: ""),
                                "Vocab" to (matchedVocab?.let { "${it.korean} (${it.nepali} · ${it.english})" } ?: ""),
                                "Grammar" to (matchedGrammar?.let { "${it.pattern}: ${it.meaningNepali}" } ?: ""),
                                "Note" to contextJoined,
                                "Dialogue" to exchangeJoined,
                                "Vocab" to vocabJoined,
                                "Grammar" to grammarJoined
                            )
                        )
                        val hit = ConversationSearchHit(
                            id = c.id,
                            situationNumber = c.situationNumber,
                            situationCategory = c.situationCategory,
                            titleKorean = c.titleKorean,
                            titleEnglish = c.titleEnglish,
                            titleNepali = c.titleNepali,
                            speechLevel = c.speechLevel,
                            level = c.level,
                            exchangeCount = c.exchanges.size,
                            matchSnippet = snippet
                        )
                        scored.add(
                            TieredHit(
                                tier, sc, c.titleKorean.length, hit,
                                UnifiedSearchResult.Conversation(hit, "conv_${hit.id}", tier, sc, scored.size)
                            )
                        )
                    }
                }
                unwrapTiered(scored)
            }

            val referenceJob = async {
                // Irregular verbs (pre-indexed)
                val irregularScored = ArrayList<TieredHit<IrregularSearchHit>>()
                for (grp in getIrregularIndex()) {
                    var matchedChild = false
                    for (ve in grp.verbs) {
                        val base = scoreEntry(ve, plan)
                        if (base > 0) {
                            val hit = IrregularSearchHit(category = grp.category, verb = ve.item)
                            val tier = SearchMatchTier.fromBaseScore(base)
                            val sc = applyRankingBoost(base, "irregular:${grp.category.id}:${ve.item.base}", 74, sortMode)
                            irregularScored.add(
                                TieredHit(tier, sc, ve.primaryLength, hit, UnifiedSearchResult.Irregular(hit, "irr_${grp.category.id}_v_${ve.item.base}_${irregularScored.size}", tier, sc, irregularScored.size))
                            )
                            matchedChild = true
                        }
                    }
                    for (ee in grp.exceptions) {
                        val base = scoreEntry(ee, plan)
                        if (base > 0) {
                            val hit = IrregularSearchHit(category = grp.category, exception = ee.item)
                            val tier = SearchMatchTier.fromBaseScore(base)
                            val sc = applyRankingBoost(base, "irregular:${grp.category.id}:ex:${ee.item.base}", 74, sortMode)
                            irregularScored.add(
                                TieredHit(tier, sc, ee.primaryLength, hit, UnifiedSearchResult.Irregular(hit, "irr_${grp.category.id}_e_${ee.item.base}_${irregularScored.size}", tier, sc, irregularScored.size))
                            )
                            matchedChild = true
                        }
                    }
                    if (!matchedChild) {
                        val base = scoreEntry(grp.ruleEntry, plan)
                        if (base > 0) {
                            val cat = grp.category
                            val snippet = findHiddenMatchSnippet(
                                "${cat.koreanTitle} ${cat.shortExample} ${cat.fullRuleNepali}",
                                qLower, tokens, grp.ruleCandidates
                            ) ?: cat.summaryRule
                            val hit = IrregularSearchHit(category = cat, ruleNoteMatch = snippet)
                            val tier = SearchMatchTier.fromBaseScore(base)
                            val sc = applyRankingBoost(base, "irregular:${cat.id}", 74, sortMode)
                            irregularScored.add(
                                TieredHit(tier, sc, cat.koreanTitle.length, hit, UnifiedSearchResult.Irregular(hit, "irr_${cat.id}_r_${irregularScored.size}", tier, sc, irregularScored.size))
                            )
                        }
                    }
                }

                // Counters (pre-indexed)
                val counterBundle = getCounterIndex()
                val counterScored = ArrayList<TieredHit<CounterSearchHit>>()
                for (ce in counterBundle.itemEntries) {
                    val base = scoreEntry(ce, plan)
                    if (base > 0) {
                        val c = ce.item
                        val formsJoined = c.forms.joinToString(" • ")
                        val exampleText = c.examples.joinToString("\n") { "${it.first} — ${it.second}" }
                        val visible = "${c.unit} ${c.title} ${c.ruleDescription} ${c.forms.take(3).joinToString(" ")}"
                        val snippet = findHiddenMatchSnippet(
                            visible, qLower, tokens,
                            listOf(
                                "Example" to exampleText,
                                "Note" to c.specialNote,
                                "Forms" to formsJoined
                            )
                        )
                        val hit = CounterSearchHit(item = c, matchSnippet = snippet)
                        val tier = SearchMatchTier.fromBaseScore(base)
                        val sc = applyRankingBoost(base, "counter:${c.id}", 74, sortMode)
                        counterScored.add(
                            TieredHit(tier, sc, c.unit.length, hit, UnifiedSearchResult.Counter(hit, "cnt_${c.id}_${c.unit}_${counterScored.size}", tier, sc, counterScored.size))
                        )
                    }
                }
                for (qme in counterBundle.quickMapEntries) {
                    val base = scoreEntry(qme, plan)
                    if (base > 0) {
                        val hit = CounterSearchHit(quickMapPair = qme.item)
                        val tier = SearchMatchTier.fromBaseScore(base)
                        val sc = applyRankingBoost(base, "counter:qm:${qme.item.first}", 74, sortMode)
                        counterScored.add(
                            TieredHit(tier, sc, qme.primaryLength, hit, UnifiedSearchResult.Counter(hit, "cnt_qm_${qme.item.first}_${counterScored.size}", tier, sc, counterScored.size))
                        )
                    }
                }

                // Batchim (pre-indexed)
                val batchimScored = ArrayList<TieredHit<BatchimSearchHit>>()
                for (bg in getBatchimIndex()) {
                    var matchedWord = false
                    for (we in bg.words) {
                        val base = scoreEntry(we, plan)
                        if (base > 0) {
                            val (grpLabel, word) = we.item
                            val snippet = findHiddenMatchSnippet(
                                "${word.korean} ${word.pronounced} ${word.nepali} ${word.english}",
                                qLower, tokens,
                                listOf("Note" to word.note, "Group" to grpLabel)
                            )
                            val hit = BatchimSearchHit(rule = bg.rule, groupConsonant = grpLabel, word = word, matchSnippet = snippet)
                            val tier = SearchMatchTier.fromBaseScore(base)
                            val sc = applyRankingBoost(base, "batchim:${bg.rule.id}:${word.korean}", 74, sortMode)
                            batchimScored.add(
                                TieredHit(tier, sc, word.korean.length, hit, UnifiedSearchResult.Batchim(hit, "bat_${bg.rule.id}_${word.korean}_${batchimScored.size}", tier, sc, batchimScored.size))
                            )
                            matchedWord = true
                        }
                    }
                    if (!matchedWord) {
                        val base = scoreEntry(bg.ruleEntry, plan)
                        if (base > 0) {
                            val rule = bg.rule
                            val snippet = findHiddenMatchSnippet(
                                "${rule.title} ${rule.koreanBadge} ${rule.summary}",
                                qLower, tokens, bg.ruleCandidates
                            ) ?: rule.summary
                            val hit = BatchimSearchHit(rule = rule, ruleSnippet = snippet)
                            val tier = SearchMatchTier.fromBaseScore(base)
                            val sc = applyRankingBoost(base, "batchim:${rule.id}", 74, sortMode)
                            batchimScored.add(
                                TieredHit(tier, sc, rule.title.length, hit, UnifiedSearchResult.Batchim(hit, "bat_${rule.id}_r_${batchimScored.size}", tier, sc, batchimScored.size))
                            )
                        }
                    }
                }

                // Basic meanings & Hangul
                val (basicOut, basicU) = scoreWithUnified(
                    getBasicMeaningIndex(), plan, sortMode, defaultImportance = 76,
                    usageKey = { _, h -> "basic:${h.entry.categoryId}:${h.entry.korean}" },
                    buildResult = { e ->
                        val entry = e.item.entry
                        val snippet = findHiddenMatchSnippet(
                            "${entry.korean} ${entry.nepali} ${entry.english}",
                            qLower, tokens,
                            listOf("Section" to entry.sectionTitle)
                        )
                        e.item.copy(matchSnippet = snippet)
                    },
                    buildUnified = { _, h, tier, sc, ord ->
                        UnifiedSearchResult.BasicMeaning(h, "bas_${h.entry.categoryId}_${h.entry.korean}_$ord", tier, sc, ord)
                    }
                )
                val (hangulOut, hangulU) = scoreWithUnified(
                    getHangulIndex(), plan, sortMode, defaultImportance = 76,
                    usageKey = { e, h -> "hangul:${h.consonant?.char ?: h.vowel?.char ?: h.combination?.syllable ?: e.primaryRaw}" },
                    buildResult = { it.item },
                    buildUnified = { _, h, tier, sc, ord ->
                        UnifiedSearchResult.Hangul(h, "hng_${h.consonant?.char ?: h.vowel?.char ?: h.combination?.syllable ?: ord}_$ord", tier, sc, ord)
                    }
                )

                val (irrOut, irrU) = unwrapTiered(irregularScored)
                val (cntOut, cntU) = unwrapTiered(counterScored)
                val (batOut, batU) = unwrapTiered(batchimScored)
                val allRefU = ArrayList<UnifiedSearchResult>(irrU.size + cntU.size + batU.size + basicU.size + hangulU.size).apply {
                    addAll(irrU); addAll(cntU); addAll(batU); addAll(basicU); addAll(hangulU)
                }
                ReferenceBundle(irrOut, cntOut, batOut, basicOut, hangulOut, allRefU)
            }

            val markdownGuidesJob = async(Dispatchers.IO) {
                val (confusing, confU) = searchTenseGuide("confusing", ConfusingGrammarLoader.loadGuide(appContext).chapters, plan, sortMode, 72, ::ConfusingGrammarSearchHit) { h, tier, sc, ord ->
                    UnifiedSearchResult.ConfusingGrammar(h, "cfg_${h.chapter.index}_$ord", tier, sc, ord)
                }
                val (tense, tnsU) = searchTenseGuide("tense", TenseDataLoader.loadGuide(appContext).chapters, plan, sortMode, 72, ::TenseChapterSearchHit) { h, tier, sc, ord ->
                    UnifiedSearchResult.Tense(h, "tns_${h.chapter.index}_$ord", tier, sc, ord)
                }
                val (questions, qstU) = searchTenseGuide("questions", QuestionsGuideLoader.loadGuide(appContext).chapters, plan, sortMode, 72, ::QuestionChapterSearchHit) { h, tier, sc, ord ->
                    UnifiedSearchResult.Question(h, "qst_${h.chapter.index}_$ord", tier, sc, ord)
                }
                val (particles, prtU) = searchTenseGuide("particles", ParticlesGuideLoader.loadGuide(appContext).chapters, plan, sortMode, 72, ::ParticleChapterSearchHit) { h, tier, sc, ord ->
                    UnifiedSearchResult.Particle(h, "prt_${h.chapter.index}_$ord", tier, sc, ord)
                }
                val (negation, negU) = searchTenseGuide("negation", NegationGuideLoader.loadGuide(appContext).chapters, plan, sortMode, 72, ::NegationChapterSearchHit) { h, tier, sc, ord ->
                    UnifiedSearchResult.Negation(h, "neg_${h.chapter.index}_$ord", tier, sc, ord)
                }
                val (honorifics, honU) = searchTenseGuide("honorifics", HonorificsGuideLoader.loadGuide(appContext).chapters, plan, sortMode, 72, ::HonorificChapterSearchHit) { h, tier, sc, ord ->
                    UnifiedSearchResult.Honorific(h, "hon_${h.chapter.index}_$ord", tier, sc, ord)
                }
                val (indirect, indU) = searchTenseGuide("indirect", IndirectSpeechGuideLoader.loadGuide(appContext).chapters, plan, sortMode, 72, ::IndirectSpeechSearchHit) { h, tier, sc, ord ->
                    UnifiedSearchResult.IndirectSpeech(h, "ind_${h.chapter.index}_$ord", tier, sc, ord)
                }
                val (nuance, nueU) = searchTenseGuide("nuance", NuanceEndingsGuideLoader.loadGuide(appContext).chapters, plan, sortMode, 72, ::NuanceEndingsSearchHit) { h, tier, sc, ord ->
                    UnifiedSearchResult.Nuance(h, "nue_${h.chapter.index}_$ord", tier, sc, ord)
                }
                val (auxiliary, auxU) = searchTenseGuide("auxiliary", AuxiliaryVerbsGuideLoader.loadGuide(appContext).chapters, plan, sortMode, 72, ::AuxiliaryVerbsSearchHit) { h, tier, sc, ord ->
                    UnifiedSearchResult.Auxiliary(h, "aux_${h.chapter.index}_$ord", tier, sc, ord)
                }
                val (address, adrU) = searchTenseGuide("address", AddressTermsGuideLoader.loadGuide(appContext).chapters, plan, sortMode, 72, ::AddressTermsSearchHit) { h, tier, sc, ord ->
                    UnifiedSearchResult.AddressTerms(h, "adr_${h.chapter.index}_$ord", tier, sc, ord)
                }

                val pronounScored = ArrayList<TieredHit<PronounUsageSearchHit>>()
                for (pc in getPronounIndex()) {
                    val base = scoreEntry(pc.fullEntry, plan)
                    if (base > 0) {
                        val matchedSeg = pc.segments.drop(2).firstOrNull { matchFields(plan, it) }
                        val snippet = matchedSeg?.let { extractExactSentence(it, qLower, tokens, maxChars = 220) }
                            ?: pc.chapter.subtitleNe
                        val hit = PronounUsageSearchHit(pc.chapterIndex, pc.chapter, snippet)
                        val tier = SearchMatchTier.fromBaseScore(base)
                        val sc = applyRankingBoost(base, "pronoun:${pc.chapter.number}", 72, sortMode)
                        pronounScored.add(
                            TieredHit(tier, sc, pc.chapter.titleNe.length, hit, UnifiedSearchResult.PronounUsage(hit, "prn_${pc.chapter.number}", tier, sc, pronounScored.size))
                        )
                    }
                }
                val (pronouns, prnU) = unwrapTiered(pronounScored)
                val allMdU = ArrayList<UnifiedSearchResult>().apply {
                    addAll(confU); addAll(tnsU); addAll(qstU); addAll(prtU); addAll(negU)
                    addAll(honU); addAll(indU); addAll(nueU); addAll(auxU); addAll(adrU); addAll(prnU)
                }

                MarkdownGuidesBundle(
                    confusing, tense, questions, particles, negation, honorifics,
                    indirect, nuance, auxiliary, address, pronouns, allMdU
                )
            }

            val practicalJob = async(Dispatchers.IO) {
                val (fillers, flU) = scoreWithUnified(
                    getSpokenFillersIndex(appContext), plan, sortMode, defaultImportance = 66,
                    usageKey = { _, h -> "guide:fillers:${h.item.id}" },
                    buildResult = { e ->
                        val item = e.item
                        val snippet = findHiddenMatchSnippet(
                            "${item.expression} ${item.nepali} ${item.english}",
                            qLower, tokens,
                            listOf("Context" to item.searchableText)
                        )
                        SpokenFillersSearchHit(item, snippet)
                    },
                    buildUnified = { _, h, tier, sc, ord -> UnifiedSearchResult.SpokenFillers(h, "spk_${h.item.id}_$ord", tier, sc, ord) }
                )

                val (mimetics, mimU) = scoreWithUnified(
                    getMimeticIndex(appContext), plan, sortMode, defaultImportance = 64,
                    usageKey = { _, h -> "guide:mimetic:${h.item.id}" },
                    buildResult = { e ->
                        val item = e.item
                        val cands = buildList {
                            for (ex in item.examples) add("Example" to "${ex.korean} — ${ex.nepali} (${ex.english})")
                            add("Situation" to item.situation)
                        }
                        val snippet = findHiddenMatchSnippet(
                            "${item.expression} ${item.nepali} ${item.english}",
                            qLower, tokens, cands
                        )
                        MimeticIdiomsChapterSearchHit(item, snippet)
                    },
                    buildUnified = { _, h, tier, sc, ord -> UnifiedSearchResult.Mimetic(h, "mim_${h.item.id}_$ord", tier, sc, ord) }
                )

                val (passive, pcU) = scoreWithUnified(
                    getPassiveIndex(appContext), plan, sortMode, defaultImportance = 72,
                    usageKey = { _, h -> "guide:passive:${h.item.id}" },
                    buildResult = { e ->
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
                    },
                    buildUnified = { _, h, tier, sc, ord -> UnifiedSearchResult.PassiveCausative(h, "pc_${h.item.id}_$ord", tier, sc, ord) }
                )

                val (survival, svU) = scoreWithUnified(
                    getSurvivalIndex(appContext), plan, sortMode, defaultImportance = 80,
                    usageKey = { _, h -> "survival:${h.category.id}:${h.phrase.korean}" },
                    buildResult = { e ->
                        val h = e.item
                        val p = h.phrase
                        val snippet = findHiddenMatchSnippet(
                            "${p.korean} ${p.nepali} ${p.english} ${h.category.badge} ${h.scenarioTitle}",
                            qLower, tokens,
                            listOf("Tip" to p.tip, "Guide" to h.category.title)
                        )
                        h.copy(matchSnippet = snippet)
                    },
                    buildUnified = { _, h, tier, sc, ord -> UnifiedSearchResult.Survival(h, "sv_${h.category.id}_${h.phrase.korean}_$ord", tier, sc, ord) }
                )

                val (texting, tsU) = scoreWithUnified(
                    getTextingIndex(appContext), plan, sortMode, defaultImportance = 64,
                    usageKey = { _, h -> "texting:${h.entry.shorthand}" },
                    buildResult = { e ->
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
                    },
                    buildUnified = { _, h, tier, sc, ord -> UnifiedSearchResult.Texting(h, "ts_${h.entry.shorthand}_$ord", tier, sc, ord) }
                )

                val (proverbs, prvU) = scoreWithUnified(
                    getProverbIndex(appContext), plan, sortMode, defaultImportance = 66,
                    usageKey = { _, h -> "proverb:${h.entry.number}" },
                    buildResult = { e ->
                        val entry = e.item
                        val cands = buildList {
                            if (entry.literalMeaning.isNotBlank()) add("Literal" to entry.literalMeaning)
                            if (entry.nepaliMessage.isNotBlank()) add("Note" to entry.nepaliMessage)
                            for (ex in entry.examples) add("Example" to "${ex.korean} — ${ex.english} (${ex.nepali})")
                        }
                        val snippet = findHiddenMatchSnippet(
                            "${entry.number}. ${entry.korean} ${entry.englishMeaning} ${entry.nepaliMeaning}",
                            qLower, tokens, cands
                        )
                        ProverbSearchHit(entry, snippet)
                    },
                    buildUnified = { _, h, tier, sc, ord -> UnifiedSearchResult.Proverb(h, "prv_${h.entry.number}_$ord", tier, sc, ord) }
                )

                val (adverbs, advU) = scoreWithUnified(
                    getAdverbIndex(appContext), plan, sortMode, defaultImportance = 72,
                    usageKey = { _, h -> "study:adverbs:${h.entry.korean}" },
                    buildResult = { e ->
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
                    },
                    buildUnified = { _, h, tier, sc, ord -> UnifiedSearchResult.Adverb(h, "adv_${h.entry.korean}_$ord", tier, sc, ord) }
                )

                val (connectors, conU) = scoreWithUnified(
                    getConnectorIndex(appContext), plan, sortMode, defaultImportance = 74,
                    usageKey = { _, h -> "study:connectors:${h.entry.korean}" },
                    buildResult = { e ->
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
                    },
                    buildUnified = { _, h, tier, sc, ord -> UnifiedSearchResult.Connector(h, "con_${h.entry.korean}_$ord", tier, sc, ord) }
                )

                val allPracU = ArrayList<UnifiedSearchResult>().apply {
                    addAll(flU); addAll(mimU); addAll(pcU); addAll(svU)
                    addAll(tsU); addAll(prvU); addAll(advU); addAll(conU)
                }
                PracticalBundle(fillers, mimetics, passive, survival, texting, proverbs, adverbs, connectors, allPracU)
            }

            val othersJob = async(Dispatchers.IO) {
                currentCoroutineContext().ensureActive()

                // Speech levels
                val speechScored = ArrayList<TieredHit<SpeechLevelSearchHit>>()
                for (grp in getSpeechLevelIndex(appContext)) {
                    var matchedItem = false
                    for (ie in grp.items) {
                        val base = scoreEntry(ie, plan)
                        if (base > 0) {
                            val (idx, item) = ie.item
                            val exText = item.examples.joinToString("\n") { "${it.korean} — ${it.nepali}" }
                            val vis = "${item.label} ${item.form} ${item.nepali} ${item.situation} ${item.exampleKorean} ${item.exampleNepali}"
                            val snippet = findHiddenMatchSnippet(vis, qLower, tokens, listOf("Example" to exText, "Rule" to grp.section.ruleNepali))
                            val hit = SpeechLevelSearchHit(grp.section, idx, item, snippet)
                            val tier = SearchMatchTier.fromBaseScore(base)
                            val sc = applyRankingBoost(base, "speech:${grp.section.id}:$idx", 72, sortMode)
                            speechScored.add(
                                TieredHit(tier, sc, item.label.length, hit, UnifiedSearchResult.SpeechLevel(hit, "spl_${grp.section.id}_${idx}_${speechScored.size}", tier, sc, speechScored.size))
                            )
                            matchedItem = true
                        }
                    }
                    if (!matchedItem) {
                        val base = scoreEntry(grp.sectionEntry, plan)
                        if (base > 0) {
                            val first = grp.section.items.firstOrNull()
                            val snippet = findHiddenMatchSnippet(
                                "${first?.label.orEmpty()} ${first?.nepali.orEmpty()} ${grp.section.title} ${grp.section.nepaliTitle}",
                                qLower, tokens, listOf("Rule" to grp.section.ruleNepali)
                            )
                            val hit = SpeechLevelSearchHit(grp.section, 0, first, snippet)
                            val tier = SearchMatchTier.fromBaseScore(base)
                            val sc = applyRankingBoost(base, "speech:${grp.section.id}", 72, sortMode)
                            speechScored.add(
                                TieredHit(tier, sc, grp.section.title.length, hit, UnifiedSearchResult.SpeechLevel(hit, "spl_${grp.section.id}_sec_${speechScored.size}", tier, sc, speechScored.size))
                            )
                        }
                    }
                }

                // Shortened words
                val shortenedScored = ArrayList<TieredHit<ShortenedWordSearchHit>>()
                for (grp in getShortenedIndex(appContext)) {
                    var matchedItem = false
                    for (ie in grp.items) {
                        val base = scoreEntry(ie, plan)
                        if (base > 0) {
                            val (idx, item) = ie.item
                            val exText = item.examples.joinToString("\n") { "${it.korean} — ${it.nepali}" }
                            val vis = "${item.fullForm} ${item.shortForm} ${item.nepali} ${item.exampleKorean} ${item.exampleNepali}"
                            val snippet = findHiddenMatchSnippet(vis, qLower, tokens, listOf("Example" to exText))
                            val hit = ShortenedWordSearchHit(grp.category, idx, item, snippet)
                            val tier = SearchMatchTier.fromBaseScore(base)
                            val sc = applyRankingBoost(base, "shortened:${grp.category.id}:$idx", 64, sortMode)
                            shortenedScored.add(
                                TieredHit(tier, sc, item.shortForm.length, hit, UnifiedSearchResult.Shortened(hit, "shr_${grp.category.id}_${idx}_${shortenedScored.size}", tier, sc, shortenedScored.size))
                            )
                            matchedItem = true
                        }
                    }
                }

                // Hanja roots
                val hanjaScored = ArrayList<TieredHit<HanjaRootSearchHit>>()
                for (grp in getHanjaIndex(appContext)) {
                    var matchedDerived = false
                    for (we in grp.words) {
                        val base = scoreEntry(we, plan)
                        if (base > 0) {
                            val hit = HanjaRootSearchHit(grp.root, we.item)
                            val tier = SearchMatchTier.fromBaseScore(base)
                            val sc = applyRankingBoost(base, "hanja_word:${grp.root.syllable}:${we.item.korean}", 64, sortMode)
                            hanjaScored.add(
                                TieredHit(tier, sc, we.item.korean.length, hit, UnifiedSearchResult.Hanja(hit, "hnj_${grp.root.syllable}_${we.item.korean}_${hanjaScored.size}", tier, sc, hanjaScored.size))
                            )
                            matchedDerived = true
                        }
                    }
                    if (!matchedDerived) {
                        val base = scoreEntry(grp.rootEntry, plan)
                        if (base > 0) {
                            val hit = HanjaRootSearchHit(grp.root, null)
                            val tier = SearchMatchTier.fromBaseScore(base)
                            val sc = applyRankingBoost(base, "hanja:${grp.root.syllable}", 64, sortMode)
                            hanjaScored.add(
                                TieredHit(tier, sc, grp.root.syllable.length, hit, UnifiedSearchResult.Hanja(hit, "hnj_${grp.root.syllable}_${hanjaScored.size}", tier, sc, hanjaScored.size))
                            )
                        }
                    }
                }

                // Spacing rules
                val (spacingOut, spcU) = scoreWithUnified(
                    getSpacingIndex(appContext), plan, sortMode, defaultImportance = 70,
                    usageKey = { _, h -> "spacing:${h.ruleIndex}" },
                    buildResult = { e ->
                        val (idx, rule) = e.item
                        val firstPair = rule.pairs.firstOrNull { matchFields(plan, it.wrong, it.right, it.nepali) }
                        val firstEx = rule.examples.firstOrNull { matchFields(plan, it.korean, it.nepali) }
                        val snippet = firstPair?.let { "${it.right} (${it.nepali})" }
                            ?: firstEx?.let { "${it.korean} — ${it.nepali}" }
                            ?: extractExactSentence(rule.ruleNepali, qLower, tokens)
                        SpacingRuleSearchHit(idx, rule, snippet)
                    },
                    buildUnified = { _, h, tier, sc, ord -> UnifiedSearchResult.SpacingRule(h, "spc_${h.ruleIndex}_$ord", tier, sc, ord) }
                )

                // Noun modifying
                val (nounModOut, nmdU) = scoreWithUnified(
                    getNounModIndex(appContext), plan, sortMode, defaultImportance = 72,
                    usageKey = { _, h -> "nounmod:${h.patternIndex}" },
                    buildResult = { e ->
                        val (idx, pat) = e.item
                        val matchedTr = pat.transforms.firstOrNull { matchFields(plan, it.base, it.modified, it.nepali) }
                        val matchedEx = pat.examples.firstOrNull { matchFields(plan, it.korean, it.nepali) }
                        val snippet = matchedTr?.let { "${it.base} → ${it.modified} (${it.nepali})" }
                            ?: matchedEx?.let { "${it.korean} — ${it.nepali}" }
                            ?: extractExactSentence(pat.ruleNepali, qLower, tokens)
                        NounModifyingSearchHit(idx, pat, snippet)
                    },
                    buildUnified = { _, h, tier, sc, ord -> UnifiedSearchResult.NounMod(h, "nmd_${h.patternIndex}_$ord", tier, sc, ord) }
                )

                // Demonstratives
                val demoScored = ArrayList<TieredHit<DemonstrativeSearchHit>>()
                for (grp in getDemonstrativeIndex(appContext)) {
                    var matchedItem = false
                    for (ie in grp.items) {
                        val base = scoreEntry(ie, plan)
                        if (base > 0) {
                            val hit = DemonstrativeSearchHit(grp.groupIndex, grp.group, ie.item)
                            val tier = SearchMatchTier.fromBaseScore(base)
                            val sc = applyRankingBoost(base, "demo:${grp.groupIndex}:${ie.item.korean}", 72, sortMode)
                            demoScored.add(
                                TieredHit(tier, sc, ie.primaryLength, hit, UnifiedSearchResult.Demonstrative(hit, "dem_${grp.groupIndex}_${ie.item.korean}_${demoScored.size}", tier, sc, demoScored.size))
                            )
                            matchedItem = true
                        }
                    }
                    if (!matchedItem) {
                        val base = scoreEntry(grp.groupEntry, plan)
                        if (base > 0) {
                            val first = grp.group.items.firstOrNull()
                            val snippet = findHiddenMatchSnippet(
                                "${first?.korean.orEmpty()} ${first?.nepali.orEmpty()} ${grp.group.title}",
                                qLower, tokens, listOf("Rule" to grp.group.ruleNepali)
                            )
                            val hit = DemonstrativeSearchHit(grp.groupIndex, grp.group, first, snippet)
                            val tier = SearchMatchTier.fromBaseScore(base)
                            val sc = applyRankingBoost(base, "demo:${grp.groupIndex}", 72, sortMode)
                            demoScored.add(
                                TieredHit(tier, sc, grp.group.title.length, hit, UnifiedSearchResult.Demonstrative(hit, "dem_${grp.groupIndex}_g_${demoScored.size}", tier, sc, demoScored.size))
                            )
                        }
                    }
                }

                // Loanwords
                val (loanwordsOut, lnwU) = scoreWithUnified(
                    getLoanwordIndex(appContext), plan, sortMode, defaultImportance = 64,
                    usageKey = { _, h -> "loanword:${h.categoryIndex}:${h.item.korean}" },
                    buildResult = { e ->
                        val h = e.item
                        val vis = "${h.item.korean} ${h.item.origin} ${h.item.nepali} ${h.item.exampleKorean} ${h.item.exampleNepali}"
                        h.copy(matchSnippet = findHiddenMatchSnippet(vis, qLower, tokens, emptyList()))
                    },
                    buildUnified = { _, h, tier, sc, ord -> UnifiedSearchResult.Loanword(h, "lnw_${h.categoryIndex}_${h.item.korean}_$ord", tier, sc, ord) }
                )

                // Sentence building
                val (sbOut, sbU) = scoreWithUnified(
                    getSentenceBuildingIndex(appContext), plan, sortMode, defaultImportance = 68,
                    usageKey = { _, h -> "sbuild:${h.indexAll}" },
                    buildResult = { e ->
                        val (idx, ex) = e.item
                        val toks = ex.tokens.joinToString(" · ")
                        val vis = "${ex.answer} ${ex.nepaliPrompt} ${ex.hint}"
                        val snippet = findHiddenMatchSnippet(vis, qLower, tokens, listOf("Tokens" to toks, "Level" to ex.level))
                        SentenceBuildingSearchHit(idx, ex, snippet)
                    },
                    buildUnified = { _, h, tier, sc, ord -> UnifiedSearchResult.SentenceBuilding(h, "sbd_${h.indexAll}_$ord", tier, sc, ord) }
                )

                // Dialogues & passages (two-stage prefilter!)
                val dialogueScored = ArrayList<TieredHit<DialogueSearchHit>>()
                for (wrapper in getDialogueIndex(appContext)) {
                    val base = scoreEntry(wrapper.docEntry, plan)
                    if (base > 0) {
                        val entry = wrapper.entry
                        val lineMatch = entry.lines.firstOrNull { matchFields(plan, it.speaker, it.korean, it.nepali) }
                        val vocabMatch = entry.keyVocab.firstOrNull { matchFields(plan, it.korean, it.nepali) }
                        val snippet = lineMatch?.let { "${it.korean} — ${it.nepali}" }
                            ?: vocabMatch?.let { "Vocab: ${it.korean} — ${it.nepali}" }
                            ?: entry.titleNepali
                        val hit = DialogueSearchHit(entry, snippet)
                        val tier = SearchMatchTier.fromBaseScore(base)
                        val sc = applyRankingBoost(base, "dp_line:${entry.id}", 70, sortMode)
                        dialogueScored.add(
                            TieredHit(tier, sc, entry.title.length, hit, UnifiedSearchResult.Dialogue(hit, "dlg_${entry.id}_${dialogueScored.size}", tier, sc, dialogueScored.size))
                        )
                    }
                }

                // Grammar quiz
                val (quizOut, quizU) = scoreWithUnified(
                    getQuizIndex(appContext), plan, sortMode, defaultImportance = 62,
                    usageKey = { _, h -> "quiz:${h.questionIndex}" },
                    buildResult = { e ->
                        val (idx, qItem) = e.item
                        val opts = qItem.options.joinToString(" / ")
                        val vis = "${qItem.pattern} ${qItem.questionKorean} ${qItem.questionNepali} ${qItem.explanationNepali}"
                        val snippet = findHiddenMatchSnippet(vis, qLower, tokens, listOf("Options" to opts))
                        GrammarQuizSearchHit(idx, qItem, snippet)
                    },
                    buildUnified = { _, h, tier, sc, ord -> UnifiedSearchResult.GrammarQuiz(h, "qiz_${h.questionIndex}_$ord", tier, sc, ord) }
                )

                val (spOut, spU) = unwrapTiered(speechScored)
                val (shOut, shU) = unwrapTiered(shortenedScored)
                val (hnOut, hnU) = unwrapTiered(hanjaScored)
                val (dmOut, dmU) = unwrapTiered(demoScored)
                val (dlOut, dlU) = unwrapTiered(dialogueScored)
                val allOthersU = ArrayList<UnifiedSearchResult>().apply {
                    addAll(spU); addAll(shU); addAll(hnU); addAll(spcU)
                    addAll(nmdU); addAll(dmU); addAll(lnwU); addAll(sbU); addAll(dlU); addAll(quizU)
                }

                OthersBundle(
                    spOut, shOut, hnOut, spacingOut, nounModOut,
                    dmOut, loanwordsOut, sbOut, dlOut, quizOut, allOthersU
                )
            }

            val mediaAndSafetyJob = async(Dispatchers.IO) {
                currentCoroutineContext().ensureActive()

                // Ear training (pre-indexed items + pre-indexed group tips)
                val (earItemIdx, earGroupIdx) = getEarTrainingIndex(appContext)
                val earScored = ArrayList<TieredHit<EarTrainingSearchHit>>()
                val matchedGroups = HashSet<String>()
                for (i in earItemIdx.indices) {
                    if ((i and 511) == 0) currentCoroutineContext().ensureActive()
                    val e = earItemIdx[i]
                    val base = scoreEntry(e, plan)
                    if (base > 0) {
                        val (grp, item) = e.item
                        matchedGroups.add(grp.id)
                        val vis = "${item.korean} ${item.spoken} ${grp.title} ${item.english} ${item.nepali} ${item.exampleKo} ${item.exampleEn}"
                        val snippet = findHiddenMatchSnippet(
                            vis, qLower, tokens,
                            listOf("Roman" to item.roman, "Example" to item.exampleNe, "Contrast" to grp.contrastLabel)
                        )
                        val hit = EarTrainingSearchHit(grp, item, snippet)
                        val tier = SearchMatchTier.fromBaseScore(base)
                        val sc = applyRankingBoost(base, "ear:${grp.id}:${item.korean}", 68, sortMode)
                        earScored.add(
                            TieredHit(tier, sc, e.primaryLength, hit, UnifiedSearchResult.EarTraining(hit, "ear_${grp.id}_${item.korean}_${earScored.size}", tier, sc, earScored.size))
                        )
                    }
                }
                for (ge in earGroupIdx) {
                    val grp = ge.item
                    if (grp.id !in matchedGroups) {
                        val base = scoreEntry(ge, plan)
                        if (base > 0) {
                            val snippet = findHiddenMatchSnippet(
                                grp.title, qLower, tokens,
                                listOf("Tip" to grp.tipEnglish, "Tip" to grp.tipNepali, "Contrast" to grp.contrastLabel)
                            )
                            val hit = EarTrainingSearchHit(grp, grp.items.first(), snippet)
                            val tier = SearchMatchTier.fromBaseScore(base)
                            val sc = applyRankingBoost(base, "ear:${grp.id}", 68, sortMode)
                            earScored.add(
                                TieredHit(tier, sc, grp.title.length, hit, UnifiedSearchResult.EarTraining(hit, "ear_g_${grp.id}_${earScored.size}", tier, sc, earScored.size))
                            )
                        }
                    }
                }

                // Safety signs
                val (signScored, signU) = scoreWithUnified(
                    getSafetySignIndex(), plan, sortMode, defaultImportance = 78,
                    usageKey = { _, h -> "sign:${h.sign.id}" },
                    buildResult = { e ->
                        val s = e.item
                        val vis = "${s.shortKo} ${s.shortEn} ${s.shortNe} ${s.descEn}"
                        val snippet = findHiddenMatchSnippet(
                            vis, qLower, tokens,
                            listOf(
                                "Desc" to s.descKo,
                                "Desc" to s.descNe,
                                "Badge" to s.badgeText
                            )
                        )
                        SafetySignSearchHit(s, snippet)
                    },
                    buildUnified = { _, h, tier, sc, ord -> UnifiedSearchResult.SafetySign(h, "sign_${h.sign.id}", tier, sc, ord) }
                )

                // Real-life labels (two-stage prefilter!)
                val labelScored = ArrayList<TieredHit<RealLifeLabelSearchHit>>()
                for (wrapper in getRealLifeLabelIndex()) {
                    val base = scoreEntry(wrapper.docEntry, plan)
                    if (base > 0) {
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
                        val hit = RealLifeLabelSearchHit(doc, line, snippet)
                        val tier = SearchMatchTier.fromBaseScore(base)
                        val sc = applyRankingBoost(base, "label_doc:${doc.id}", 76, sortMode)
                        labelScored.add(
                            TieredHit(tier, sc, doc.titleKo.length, hit, UnifiedSearchResult.RealLifeLabel(hit, "lbl_${doc.id}", tier, sc, labelScored.size))
                        )
                    }
                }

                // Helplines (two-stage prefilter!)
                val helplineScored = ArrayList<TieredHit<HelplineSearchHit>>()
                for (wrapper in getHelplineIndex()) {
                    val base = scoreEntry(wrapper.docEntry, plan)
                    if (base > 0) {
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
                        val hit = HelplineSearchHit(entry, script, snippet)
                        val tier = SearchMatchTier.fromBaseScore(base)
                        val sc = applyRankingBoost(base, "helpline:${entry.id}", 78, sortMode)
                        helplineScored.add(
                            TieredHit(tier, sc, entry.titleKo.length, hit, UnifiedSearchResult.Helpline(hit, "hlp_${entry.id}", tier, sc, helplineScored.size))
                        )
                    }
                }

                // Verb transformer (two-stage prefilter!)
                val vtScored = ArrayList<TieredHit<VerbTransformerSearchHit>>()
                for (vw in getVerbTransformerIndex()) {
                    val base = scoreEntry(vw.overallEntry, plan)
                    if (base > 0) {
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
                        val hit = VerbTransformerSearchHit(vw.verbIndex, verb, ending, form, snippet)
                        val tier = SearchMatchTier.fromBaseScore(base)
                        val overallScore = applyRankingBoost(base, "vtrans:${verb.id}", 74, sortMode)
                        vtScored.add(
                            TieredHit(tier, overallScore, verb.dictionary.length, hit, UnifiedSearchResult.VerbTransformer(hit, "vtr_${verb.id}", tier, overallScore, vtScored.size))
                        )
                    }
                }

                // Listening conversations (two-stage prefilter!)
                val listeningScored = ArrayList<TieredHit<ListeningConversationSearchHit>>()
                for (page in getListeningIndex(appContext)) {
                    currentCoroutineContext().ensureActive()
                    val base = scoreEntry(page.pageEntry, plan)
                    if (base > 0) {
                        val matchedLine = page.lines.firstOrNull { matchFields(plan, it.speaker, it.korean, it.english) }
                        val line = matchedLine ?: page.lines.firstOrNull()
                        val bookCh = page.bookChapter
                        val snippet = if (matchedLine == null) {
                            listOfNotNull(bookCh?.englishTitle?.takeIf { it.isNotBlank() }, bookCh?.nepaliTitle?.takeIf { it.isNotBlank() }).joinToString(" • ").takeIf { it.isNotBlank() }
                        } else null
                        val hit = ListeningConversationSearchHit(page.chapterNumber, page.pageNumber, page.lessonTitle, page.pageLabel, line, page.lines.size, snippet)
                        val tier = SearchMatchTier.fromBaseScore(base)
                        val sc = applyRankingBoost(base, "listening:${page.chapterNumber}:${page.pageNumber}", 70, sortMode)
                        listeningScored.add(
                            TieredHit(tier, sc, page.chapterNumber, hit, UnifiedSearchResult.Listening(hit, "lst_${page.chapterNumber}_${page.pageNumber}", tier, sc, listeningScored.size))
                        )
                    }
                }

                // Voice shadowing
                val (shadowOut, shadowU) = scoreWithUnified(
                    getShadowingIndex(), plan, sortMode, defaultImportance = 68,
                    usageKey = { _, h -> "shadow:${h.passage.id}" },
                    buildResult = { e ->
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
                    },
                    buildUnified = { _, h, tier, sc, ord -> UnifiedSearchResult.VoiceShadowing(h, "vsh_${h.passage.id}", tier, sc, ord) }
                )

                val (earOut, earU) = unwrapTiered(earScored)
                val (lblOut, lblU) = unwrapTiered(labelScored)
                val (hlpOut, hlpU) = unwrapTiered(helplineScored)
                val (vtOut, vtU) = unwrapTiered(vtScored)
                val (lstOut, lstU) = unwrapTiered(listeningScored)
                val allMediaU = ArrayList<UnifiedSearchResult>().apply {
                    addAll(earU); addAll(signU); addAll(lblU); addAll(hlpU)
                    addAll(vtU); addAll(lstU); addAll(shadowU)
                }

                MediaSafetyBundle(earOut, signScored, lblOut, hlpOut, vtOut, lstOut, shadowOut, allMediaU)
            }

            // Verb Combinations (100 daily verbs × 156 grammar patterns from verb_grammar.json)
            val verbCombinationsJob = async(Dispatchers.IO) {
                if (qLower.length == 1 && !plan.hasHangul && !plan.hasDevanagari) {
                    return@async emptyList<VerbCombinationSearchHit>() to emptyList<UnifiedSearchResult>()
                }
                val records = getVerbCombinationsIndex(appContext)
                val scored = ArrayList<TieredHit<VerbCombinationSearchHit>>(64)
                val perVerbExactBypass = HashMap<String, Int>(64)
                for (i in records.indices) {
                    if ((i and 1023) == 0) currentCoroutineContext().ensureActive()
                    val r = records[i]
                    val exactKoForm = r.combinedKo == qLower || r.combinedKo.lowercase() == qLower
                    val exactDict = r.verbDictionary == qLower
                    val verbHitCount = perVerbExactBypass[r.verbId] ?: 0
                    if (!exactKoForm && verbHitCount >= 3) continue

                    val base = when {
                        exactKoForm -> 1000
                        exactDict -> 990 - r.grammarIndex.coerceAtMost(80)
                        plan.qChoseong.isNotEmpty() -> {
                            if (r.combinedChoseong.contains(plan.qChoseong)) 700 else 0
                        }
                        plan.isLatinOnlyQuery && (r.englishLower == qLower || r.verbEnglishLower == qLower) -> 945
                        plan.hasDevanagari && (r.nepaliLower == qLower || r.verbNepaliLower == qLower) -> 905
                        r.combinedKo.contains(qLower) -> 760
                        r.verbDictionary.contains(qLower) -> 720 - r.grammarIndex.coerceAtMost(60)
                        r.patternLower.contains(qLower) -> 680
                        plan.hasDevanagari && (r.nepaliLower.contains(qLower) || r.verbNepaliLower.contains(qLower)) -> 690
                        plan.isLatinOnlyQuery && (r.englishLower.contains(qLower) || r.verbEnglishLower.contains(qLower)) -> 670
                        tokens.size > 1 && tokens.all { t ->
                            r.combinedKo.contains(t) || r.verbDictionary.contains(t) ||
                                r.nepaliLower.contains(t) || r.englishLower.contains(t) ||
                                r.patternLower.contains(t) || r.irregularLabelLower.contains(t)
                        } -> 520
                        else -> 0
                    }
                    if (base > 0) {
                        if (!exactKoForm) perVerbExactBypass[r.verbId] = verbHitCount + 1
                        val tier = SearchMatchTier.fromBaseScore(base)
                        val ranked = applyRankingBoost(base, "vcombo:${r.verbId}_${r.grammarIndex}", 66, sortMode)
                        val hit = VerbCombinationSearchHit(
                            verbId = r.verbId,
                            verbDictionary = r.verbDictionary,
                            verbNepali = r.verbNepali,
                            grammarIndex = r.grammarIndex,
                            grammarPattern = r.grammarPattern,
                            combinedKo = r.combinedKo,
                            nepaliMeaning = r.nepaliMeaning,
                            englishMeaning = r.englishMeaning
                        )
                        scored.add(
                            TieredHit(
                                tier, ranked, r.combinedKo.length, hit,
                                UnifiedSearchResult.VerbCombination(hit, "vc_${r.verbId}_g${r.grammarIndex}", tier, ranked, scored.size)
                            )
                        )
                    }
                }
                val (items, unified) = unwrapTiered(scored)
                val limitedItems = if (items.size > 60) items.take(60) else items
                val limitedUnified = if (unified.size > 60) unified.take(60) else unified
                limitedItems to limitedUnified
            }

            // 관계 있는 / Related Words (694 EPS-TOPIK word association sets)
            val relatedWordsJob = async(Dispatchers.IO) {
                val records = getRelatedWordsIndex(appContext)
                val scored = ArrayList<TieredHit<RelatedWordSearchHit>>(32)
                for (i in records.indices) {
                    if ((i and 255) == 0) currentCoroutineContext().ensureActive()
                    val r = records[i]
                    val e = r.entry
                    val numStr = e.number.toString()
                    val base = when {
                        r.answerKoLower == qLower || r.clueKoList.any { it == qLower } -> 1000
                        plan.isLatinOnlyQuery && r.answerEnLower == qLower -> 950
                        plan.hasDevanagari && r.answerNeLower == qLower -> 900
                        qLower == numStr || qLower == "#$numStr" -> 860
                        plan.qChoseong.isNotEmpty() -> {
                            if (r.choseong.contains(plan.qChoseong)) 700 else 0
                        }
                        r.searchLower.contains(qLower) -> 710
                        tokens.size > 1 && tokens.all { r.searchLower.contains(it) } -> 520
                        else -> 0
                    }
                    if (base > 0) {
                        val visible = "#${e.number} ${e.correctAnswer.korean} ${e.correctAnswer.nepali} ${e.correctAnswer.english} " +
                            e.words.joinToString(" ") { "${it.korean} ${it.nepali}" }
                        val snippet = findHiddenMatchSnippet(
                            visibleText = visible,
                            qLower = qLower,
                            tokens = tokens,
                            candidates = e.words.flatMap { w ->
                                buildList {
                                    if (w.english.isNotBlank()) add("${w.korean} (EN)" to w.english)
                                    w.phrase?.let { p ->
                                        add("Phrase" to "${p.korean} — ${p.nepali.ifBlank { p.english }}")
                                    }
                                }
                            }
                        )
                        val tier = SearchMatchTier.fromBaseScore(base)
                        val ranked = applyRankingBoost(base, "related:${e.number}", 74, sortMode)
                        val hit = RelatedWordSearchHit(e, snippet)
                        scored.add(
                            TieredHit(
                                tier, ranked, e.correctAnswer.korean.length, hit,
                                UnifiedSearchResult.RelatedWord(hit, "rel_${e.number}", tier, ranked, scored.size)
                            )
                        )
                    }
                }
                val (items, unified) = unwrapTiered(scored)
                val limitedItems = if (items.size > 60) items.take(60) else items
                val limitedUnified = if (unified.size > 60) unified.take(60) else unified
                limitedItems to limitedUnified
            }

            if (onPartialResult != null) {
                val acc = ProgressiveResultsAccumulator(q, onPartialResult)
                launch { val r = vocabJob.await(); if (isActive) acc.update { vocab = r } }
                launch { val r = grammarJob.await(); if (isActive) acc.update { grammar = r } }
                launch { val r = extWordsJob.await(); if (isActive) acc.update { ext = r } }
                launch { val r = bookWordsJob.await(); if (isActive) acc.update { bookWords = r } }
                launch { val r = pdfJob.await(); if (isActive) acc.update { pdf = r } }
                launch { val r = phrasesJob.await(); if (isActive) acc.update { phrases = r } }
                launch { val r = cultureJob.await(); if (isActive) acc.update { culture = r } }
                launch { val r = sentenceLibJob.await(); if (isActive) acc.update { sentenceLib = r } }
                launch { val r = conversationsJob.await(); if (isActive) acc.update { conversations = r } }
                launch { val r = verbCombinationsJob.await(); if (isActive) acc.update { verbCombos = r } }
                launch { val r = relatedWordsJob.await(); if (isActive) acc.update { relatedWords = r } }
                launch { val r = referenceJob.await(); if (isActive) acc.update { ref = r } }
                launch { val r = markdownGuidesJob.await(); if (isActive) acc.update { md = r } }
                launch { val r = practicalJob.await(); if (isActive) acc.update { practical = r } }
                launch { val r = othersJob.await(); if (isActive) acc.update { others = r } }
                launch { val r = mediaAndSafetyJob.await(); if (isActive) acc.update { media = r } }
            }

            val (vocabMatches, vocabSnippets, vocabU) = vocabJob.await()
            val (grammarMatches, grammarSnippets, grammarU) = grammarJob.await()
            val extBundle = extWordsJob.await()
            val (bookWordMatches, bookWordU) = bookWordsJob.await()
            val (pdfHits, pdfCount, pdfU) = pdfJob.await()
            val (phraseMatches, phraseCount, phraseU) = phrasesJob.await()
            val (cultureMatches, cultureU) = cultureJob.await()
            val (sentenceLibMatches, sentenceLibU) = sentenceLibJob.await()
            val (convMatches, convU) = conversationsJob.await()
            val (verbComboMatches, verbComboU) = verbCombinationsJob.await()
            val (relatedWordMatches, relatedWordU) = relatedWordsJob.await()
            val refBundle = referenceJob.await()
            val mdBundle = markdownGuidesJob.await()
            val practicalBundle = practicalJob.await()
            val othersBundle = othersJob.await()
            val mediaBundle = mediaAndSafetyJob.await()

            val mergedUnified = ArrayList<UnifiedSearchResult>(
                vocabU.size + grammarU.size + extBundle.unified.size + bookWordU.size +
                    pdfU.size + phraseU.size + cultureU.size + sentenceLibU.size + convU.size +
                    verbComboU.size + relatedWordU.size +
                    refBundle.unified.size + mdBundle.unified.size + practicalBundle.unified.size +
                    othersBundle.unified.size + mediaBundle.unified.size
            ).apply {
                addAll(vocabU)
                addAll(grammarU)
                addAll(extBundle.unified)
                addAll(bookWordU)
                addAll(pdfU)
                addAll(phraseU)
                addAll(cultureU)
                addAll(sentenceLibU)
                addAll(convU)
                addAll(verbComboU)
                addAll(relatedWordU)
                addAll(refBundle.unified)
                addAll(mdBundle.unified)
                addAll(practicalBundle.unified)
                addAll(othersBundle.unified)
                addAll(mediaBundle.unified)
            }
            mergedUnified.sortWith(UnifiedSearchResult.GLOBAL_COMPARATOR)
            val seenStableKeys = HashSet<String>(mergedUnified.size)
            val allRankedResults = ArrayList<UnifiedSearchResult>(mergedUnified.size)
            val practiceRankedResults = ArrayList<UnifiedSearchResult>(64)
            val generatedRankedResults = ArrayList<UnifiedSearchResult>(32)
            for (u in mergedUnified) {
                if (seenStableKeys.add(u.stableKey)) {
                    allRankedResults.add(u)
                    when (u.contentClass) {
                        SearchContentClass.PRACTICE -> practiceRankedResults.add(u)
                        SearchContentClass.GENERATED -> generatedRankedResults.add(u)
                        SearchContentClass.REFERENCE -> Unit
                    }
                }
            }

            val sourcesScanned = 2 + 2 + 5 + 61 + pdfCount + phraseCount + 5 + 11 + 8 + 11 + 7 + 3 + 2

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
                conversations = convMatches,
                verbCombinations = verbComboMatches,
                relatedWords = relatedWordMatches,
                vocabMatchSnippets = vocabSnippets,
                grammarMatchSnippets = grammarSnippets,
                extendedVerbMatchSnippets = extBundle.verbSnippets,
                scannedSourcesCount = sourcesScanned,
                allRankedResults = allRankedResults,
                practiceRankedResults = practiceRankedResults,
                generatedRankedResults = generatedRankedResults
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
        val verbSnippets: Map<String, String>,
        val unified: List<UnifiedSearchResult>
    )

    private class ReferenceBundle(
        val irregular: List<IrregularSearchHit>,
        val counters: List<CounterSearchHit>,
        val batchim: List<BatchimSearchHit>,
        val basic: List<BasicMeaningSearchHit>,
        val hangul: List<HangulSearchHit>,
        val unified: List<UnifiedSearchResult>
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
        val pronouns: List<PronounUsageSearchHit>,
        val unified: List<UnifiedSearchResult>
    )

    private class PracticalBundle(
        val fillers: List<SpokenFillersSearchHit>,
        val mimetics: List<MimeticIdiomsChapterSearchHit>,
        val passive: List<PassiveCausativeSearchHit>,
        val survival: List<SurvivalGuideSearchHit>,
        val texting: List<TextingShorthandSearchHit>,
        val proverbs: List<ProverbSearchHit>,
        val adverbs: List<StudyWordSearchHit>,
        val connectors: List<StudyWordSearchHit>,
        val unified: List<UnifiedSearchResult>
    )

    private class OthersBundle(
        val speech: List<SpeechLevelSearchHit>,
        val shortened: List<ShortenedWordSearchHit>,
        val hanja: List<HanjaRootSearchHit>,
        val spacing: List<SpacingRuleSearchHit>,
        val nounMod: List<NounModifyingSearchHit>,
        val demonstratives: List<DemonstrativeSearchHit>,
        val loanwords: List<LoanwordSearchHit>,
        val sentenceBuilding: List<SentenceBuildingSearchHit>,
        val dialogues: List<DialogueSearchHit>,
        val quiz: List<GrammarQuizSearchHit>,
        val unified: List<UnifiedSearchResult>
    )

    private class MediaSafetyBundle(
        val ear: List<EarTrainingSearchHit>,
        val signs: List<SafetySignSearchHit>,
        val labels: List<RealLifeLabelSearchHit>,
        val helplines: List<HelplineSearchHit>,
        val verbTransformer: List<VerbTransformerSearchHit>,
        val listening: List<ListeningConversationSearchHit>,
        val shadowing: List<VoiceShadowingSearchHit>,
        val unified: List<UnifiedSearchResult>
    )

    private class ProgressiveResultsAccumulator(
        private val query: String,
        private val onPartialResult: (DeepSearchResults) -> Unit
    ) {
        private val lock = Any()
        private var lastEmitNs = 0L
        private var emittedNonEmpty = false

        var vocab: Triple<ArrayList<VocabularyWord>, HashMap<String, String>, List<UnifiedSearchResult>>? = null
        var grammar: Triple<ArrayList<GrammarItem>, HashMap<String, String>, List<UnifiedSearchResult>>? = null
        var ext: ExtWordsBundle? = null
        var bookWords: Pair<List<BookWordSearchHit>, List<UnifiedSearchResult>>? = null
        var pdf: Triple<List<BookPdfSearchHit>, Int, List<UnifiedSearchResult>>? = null
        var phrases: Triple<List<PhraseSearchHit>, Int, List<UnifiedSearchResult>>? = null
        var culture: Pair<List<CultureInfoSearchHit>, List<UnifiedSearchResult>>? = null
        var sentenceLib: Pair<List<SentenceLibrarySearchHit>, List<UnifiedSearchResult>>? = null
        var conversations: Pair<List<ConversationSearchHit>, List<UnifiedSearchResult>>? = null
        var verbCombos: Pair<List<VerbCombinationSearchHit>, List<UnifiedSearchResult>>? = null
        var relatedWords: Pair<List<RelatedWordSearchHit>, List<UnifiedSearchResult>>? = null
        var ref: ReferenceBundle? = null
        var md: MarkdownGuidesBundle? = null
        var practical: PracticalBundle? = null
        var others: OthersBundle? = null
        var media: MediaSafetyBundle? = null

        fun update(applyChange: ProgressiveResultsAccumulator.() -> Unit) {
            val snapshot = synchronized(lock) {
                applyChange()
                val merged = ArrayList<UnifiedSearchResult>(128).apply {
                    vocab?.let { addAll(it.third) }
                    grammar?.let { addAll(it.third) }
                    ext?.let { addAll(it.unified) }
                    bookWords?.let { addAll(it.second) }
                    pdf?.let { addAll(it.third) }
                    phrases?.let { addAll(it.third) }
                    culture?.let { addAll(it.second) }
                    sentenceLib?.let { addAll(it.second) }
                    conversations?.let { addAll(it.second) }
                    verbCombos?.let { addAll(it.second) }
                    relatedWords?.let { addAll(it.second) }
                    ref?.let { addAll(it.unified) }
                    md?.let { addAll(it.unified) }
                    practical?.let { addAll(it.unified) }
                    others?.let { addAll(it.unified) }
                    media?.let { addAll(it.unified) }
                }
                if (merged.isEmpty()) return
                val nowNs = System.nanoTime()
                val shouldEmit = !emittedNonEmpty || (nowNs - lastEmitNs) >= 45_000_000L
                if (!shouldEmit) return
                emittedNonEmpty = true
                lastEmitNs = nowNs

                merged.sortWith(UnifiedSearchResult.GLOBAL_COMPARATOR)
                val seen = HashSet<String>(merged.size)
                val allRanked = ArrayList<UnifiedSearchResult>(merged.size)
                val practiceRanked = ArrayList<UnifiedSearchResult>(32)
                val generatedRanked = ArrayList<UnifiedSearchResult>(16)
                for (u in merged) {
                    if (seen.add(u.stableKey)) {
                        allRanked.add(u)
                        when (u.contentClass) {
                            SearchContentClass.PRACTICE -> practiceRanked.add(u)
                            SearchContentClass.GENERATED -> generatedRanked.add(u)
                            SearchContentClass.REFERENCE -> Unit
                        }
                    }
                }
                DeepSearchResults(
                    query = query,
                    vocabularyWords = vocab?.first ?: emptyList(),
                    everydayWords = ext?.everyday ?: emptyList(),
                    bookWords = bookWords?.first ?: emptyList(),
                    bookPdfs = pdf?.first ?: emptyList(),
                    grammarItems = grammar?.first ?: emptyList(),
                    phrases = phrases?.first ?: emptyList(),
                    irregularVerbs = ref?.irregular ?: emptyList(),
                    counters = ref?.counters ?: emptyList(),
                    batchim = ref?.batchim ?: emptyList(),
                    antonyms = ext?.antonyms ?: emptyList(),
                    synonyms = ext?.synonyms ?: emptyList(),
                    homonyms = ext?.homonyms ?: emptyList(),
                    multiMeanings = ext?.multiMeanings ?: emptyList(),
                    extendedVerbs = ext?.extVerbs ?: emptyList(),
                    basicMeanings = ref?.basic ?: emptyList(),
                    hangul = ref?.hangul ?: emptyList(),
                    confusingGrammar = md?.confusing ?: emptyList(),
                    tenseChapters = md?.tense ?: emptyList(),
                    questionChapters = md?.questions ?: emptyList(),
                    particleChapters = md?.particles ?: emptyList(),
                    negationChapters = md?.negation ?: emptyList(),
                    honorificChapters = md?.honorifics ?: emptyList(),
                    spokenFillersChapters = practical?.fillers ?: emptyList(),
                    mimeticIdiomsChapters = practical?.mimetics ?: emptyList(),
                    indirectSpeechChapters = md?.indirect ?: emptyList(),
                    nuanceEndingsChapters = md?.nuance ?: emptyList(),
                    auxiliaryVerbsChapters = md?.auxiliary ?: emptyList(),
                    addressTermsChapters = md?.address ?: emptyList(),
                    passiveCausativeItems = practical?.passive ?: emptyList(),
                    survivalGuides = practical?.survival ?: emptyList(),
                    textingShorthand = practical?.texting ?: emptyList(),
                    proverbs = practical?.proverbs ?: emptyList(),
                    adverbs = practical?.adverbs ?: emptyList(),
                    connectors = practical?.connectors ?: emptyList(),
                    speechLevels = others?.speech ?: emptyList(),
                    shortenedWords = others?.shortened ?: emptyList(),
                    hanjaRoots = others?.hanja ?: emptyList(),
                    spacingRules = others?.spacing ?: emptyList(),
                    nounModifying = others?.nounMod ?: emptyList(),
                    demonstratives = others?.demonstratives ?: emptyList(),
                    loanwords = others?.loanwords ?: emptyList(),
                    sentenceBuilding = others?.sentenceBuilding ?: emptyList(),
                    dialoguesPassages = others?.dialogues ?: emptyList(),
                    grammarQuiz = others?.quiz ?: emptyList(),
                    earTraining = media?.ear ?: emptyList(),
                    safetySigns = media?.signs ?: emptyList(),
                    realLifeLabels = media?.labels ?: emptyList(),
                    helplines = media?.helplines ?: emptyList(),
                    verbTransformer = media?.verbTransformer ?: emptyList(),
                    pronounUsage = md?.pronouns ?: emptyList(),
                    listeningConversations = media?.listening ?: emptyList(),
                    voiceShadowing = media?.shadowing ?: emptyList(),
                    cultureInfo = culture?.first ?: emptyList(),
                    sentenceLibrary = sentenceLib?.first ?: emptyList(),
                    conversations = conversations?.first ?: emptyList(),
                    verbCombinations = verbCombos?.first ?: emptyList(),
                    relatedWords = relatedWords?.first ?: emptyList(),
                    vocabMatchSnippets = vocab?.second ?: emptyMap(),
                    grammarMatchSnippets = grammar?.second ?: emptyMap(),
                    extendedVerbMatchSnippets = ext?.verbSnippets ?: emptyMap(),
                    scannedSourcesCount = 0,
                    allRankedResults = allRanked,
                    practiceRankedResults = practiceRanked,
                    generatedRankedResults = generatedRanked
                )
            }
            onPartialResult(snapshot)
        }
    }
}
