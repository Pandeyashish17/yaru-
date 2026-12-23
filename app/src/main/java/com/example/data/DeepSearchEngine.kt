package com.example.data

import android.content.Context
import com.example.data.DeepSearchIndex.WHITESPACE_REGEX
import com.example.data.DeepSearchIndex.allTokensPresent
import com.example.data.DeepSearchIndex.extractExactSentence
import com.example.data.DeepSearchIndex.fieldMatchesLower
import com.example.data.DeepSearchIndex.findHiddenMatchSnippet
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
import com.example.util.PdfTextExtractor
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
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
    val matchedInTitleOnly: Boolean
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
            voiceShadowing.size
}

object DeepSearchEngine {

    // Cached static pre-indexed datasets (zero repeated lowercase / join / choseong per query!)
    @Volatile private var cachedVocabSource: List<VocabularyWord>? = null
    @Volatile private var cachedVocabIndex: List<IndexedEntry<VocabularyWord>>? = null
    @Volatile private var cachedGrammarSource: List<GrammarItem>? = null
    @Volatile private var cachedGrammarIndex: List<IndexedEntry<GrammarItem>>? = null

    @Volatile private var cachedEverydayIndex: List<IndexedEntry<EverydayWord>>? = null
    @Volatile private var cachedAntonymIndex: List<IndexedEntry<AntonymPair>>? = null
    @Volatile private var cachedSynonymIndex: List<IndexedEntry<SynonymGroup>>? = null
    @Volatile private var cachedHomonymIndex: List<IndexedEntry<HomonymGroup>>? = null
    @Volatile private var cachedMultiMeaningIndex: List<IndexedEntry<MultiMeaningWord>>? = null
    @Volatile private var cachedExtVerbIndex: List<IndexedEntry<ExtendedVerb>>? = null

    @Volatile private var cachedBookWordIndex: List<IndexedEntry<BookWordSearchHit>>? = null
    @Volatile private var cachedPhraseIndex: List<IndexedEntry<PhraseSearchHit>>? = null
    @Volatile private var cachedPhraseCategoryCount: Int = 0
    @Volatile private var cachedIrregularIndex: List<IndexedEntry<IrregularSearchHit>>? = null
    @Volatile private var cachedCounterIndex: List<IndexedEntry<CounterSearchHit>>? = null
    @Volatile private var cachedBatchimIndex: List<IndexedEntry<BatchimSearchHit>>? = null
    @Volatile private var cachedBasicMeaningIndex: List<IndexedEntry<BasicMeaningSearchHit>>? = null
    @Volatile private var cachedHangulIndex: List<IndexedEntry<HangulSearchHit>>? = null
    @Volatile private var cachedShadowingIndex: List<IndexedEntry<ShadowingPassage>>? = null
    @Volatile private var cachedSafetySignIndex: List<IndexedEntry<SafetySign>>? = null
    @Volatile private var cachedSurvivalIndex: List<IndexedEntry<SurvivalGuideSearchHit>>? = null
    @Volatile private var cachedTextingIndex: List<IndexedEntry<TextingShorthandEntry>>? = null
    @Volatile private var cachedProverbIndex: List<IndexedEntry<ProverbEntry>>? = null
    @Volatile private var cachedAdverbIndex: List<IndexedEntry<StudyWordEntry>>? = null
    @Volatile private var cachedConnectorIndex: List<IndexedEntry<StudyWordEntry>>? = null
    @Volatile private var cachedEarTrainingIndex: List<IndexedEntry<Pair<EarPairGroup, EarPairItem>>>? = null
    @Volatile private var cachedListeningIndex: List<IndexedEntry<ListeningConversationSearchHit>>? = null
    @Volatile private var cachedListeningRaw: Map<Int, Map<Int, List<ConversationLine>>>? = null
    @Volatile private var cachedSpokenFillersIndex: List<IndexedEntry<SpokenFillerItem>>? = null
    @Volatile private var cachedMimeticIndex: List<IndexedEntry<MimeticIdiomItem>>? = null
    @Volatile private var cachedPassiveIndex: List<IndexedEntry<PassiveCausativeItem>>? = null
    @Volatile private var cachedVerbTransformerIndex: List<IndexedEntry<Pair<Int, BeginnerVerbEntry>>>? = null
    @Volatile private var cachedPronounChapters: List<Pair<Int, List<String>>>? = null

    private val pdfLowerTextCache = ConcurrentHashMap<String, List<Triple<Int, String, String>>>()

    private fun getVocabIndex(words: List<VocabularyWord>): List<IndexedEntry<VocabularyWord>> {
        val src = cachedVocabSource
        val idx = cachedVocabIndex
        if (src === words && idx != null && src.size == words.size) return idx
        return synchronized(this) {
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
        return synchronized(this) {
            if (cachedGrammarSource === items && cachedGrammarIndex != null) return cachedGrammarIndex!!
            val built = DeepSearchIndex.buildGrammarIndex(items)
            cachedGrammarSource = items
            cachedGrammarIndex = built
            built
        }
    }

    private fun getBookWordIndex(context: Context): List<IndexedEntry<BookWordSearchHit>> {
        cachedBookWordIndex?.let { return it }
        synchronized(this) {
            cachedBookWordIndex?.let { return it }
            val result = ArrayList<IndexedEntry<BookWordSearchHit>>(8192)
            val seenKeys = HashSet<String>(8192)
            val chaptersByNum = BookMeaningsDataLoader.chapters.associateBy { it.chapterNumber }

            for (chNum in 1..60) {
                val ch = chaptersByNum[chNum]
                val title = ch?.let { "Ch. ${it.chapterNumber}: ${it.koreanTitle}" } ?: "Chapter $chNum"
                val titleLower = title.lowercase()
                val words = BookMeaningsDataLoader.loadChapterWords(context, chNum)
                for (w in words) {
                    val hit = BookWordSearchHit(word = w, chapterNumber = chNum, chapterTitle = title)
                    val pL = w.korean.lowercase()
                    val sL = "${w.english.lowercase()}\n${w.nepali.lowercase()}"
                    result.add(
                        IndexedEntry(
                            item = hit,
                            primaryLower = pL,
                            secondaryLower = sL,
                            allLower = "$pL\n$sL\n$titleLower",
                            primaryLength = w.korean.length,
                            choseongLower = SearchIntelligence.extractChoseong(w.korean)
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
                        val pL = kr.lowercase()
                        val sL = "${en.lowercase()}\n${np.lowercase()}"
                        result.add(
                            IndexedEntry(
                                item = hit,
                                primaryLower = pL,
                                secondaryLower = sL,
                                allLower = "$pL\n$sL\nmaster book vocabulary",
                                primaryLength = kr.length,
                                choseongLower = SearchIntelligence.extractChoseong(kr)
                            )
                        )
                    }
                }
            } catch (_: Exception) {
            }

            cachedBookWordIndex = result
            return result
        }
    }

    private fun getPhraseIndex(context: Context): List<IndexedEntry<PhraseSearchHit>> {
        cachedPhraseIndex?.let { return it }
        synchronized(this) {
            cachedPhraseIndex?.let { return it }
            val result = ArrayList<IndexedEntry<PhraseSearchHit>>(4096)
            val categories = PhrasesDataLoader.getCategories(context)
            var count = 0
            for (cat in categories) {
                if (cat.isBadWords) continue
                count++
                val catLower = cat.title.lowercase()
                val items = PhrasesDataLoader.getPhrasesForCategory(context, cat.filename)
                for (p in items) {
                    val pL = p.korean.lowercase()
                    val sL = p.english.lowercase()
                    result.add(
                        IndexedEntry(
                            item = PhraseSearchHit(phrase = p, categoryTitle = cat.title, categoryFilename = cat.filename),
                            primaryLower = pL,
                            secondaryLower = sL,
                            allLower = "$pL\n$sL\n$catLower",
                            primaryLength = p.korean.length,
                            choseongLower = SearchIntelligence.extractChoseong(p.korean)
                        )
                    )
                }
            }
            cachedPhraseCategoryCount = count
            cachedPhraseIndex = result
            return result
        }
    }

    private fun getBasicMeaningIndex(): List<IndexedEntry<BasicMeaningSearchHit>> {
        cachedBasicMeaningIndex?.let { return it }
        synchronized(this) {
            cachedBasicMeaningIndex?.let { return it }
            val out = BasicMeaningsData.allSearchEntries.map { entry ->
                val pL = entry.korean.lowercase()
                val sL = "${entry.english.lowercase()}\n${entry.nepali.lowercase()}"
                IndexedEntry(
                    item = BasicMeaningSearchHit(entry),
                    primaryLower = pL,
                    secondaryLower = sL,
                    allLower = "$pL\n$sL\n${entry.sectionTitle.lowercase()}\n${entry.categoryId.lowercase()}",
                    primaryLength = entry.korean.length,
                    choseongLower = SearchIntelligence.extractChoseong(entry.korean)
                )
            }
            cachedBasicMeaningIndex = out
            return out
        }
    }

    private fun getHangulIndex(): List<IndexedEntry<HangulSearchHit>> {
        cachedHangulIndex?.let { return it }
        synchronized(this) {
            cachedHangulIndex?.let { return it }
            val out = ArrayList<IndexedEntry<HangulSearchHit>>(460)
            for (c in HangulAlphabetData.CONSONANTS) {
                val pL = c.char.lowercase()
                val sL = "${c.soundEnglish.lowercase()}\n${c.soundNepali.lowercase()}"
                out.add(
                    IndexedEntry(
                        item = HangulSearchHit(consonant = c),
                        primaryLower = pL,
                        secondaryLower = sL,
                        allLower = "$pL\n$sL\n${c.pronunciationSyllable.lowercase()}\n${c.nameKorean.lowercase()}\n${c.nameEnglish.lowercase()}",
                        primaryLength = c.char.length
                    )
                )
            }
            for (v in HangulAlphabetData.ALL_VOWELS) {
                val pL = v.char.lowercase()
                val sL = "${v.soundEnglish.lowercase()}\n${v.soundNepali.lowercase()}"
                out.add(
                    IndexedEntry(
                        item = HangulSearchHit(vowel = v),
                        primaryLower = pL,
                        secondaryLower = sL,
                        allLower = "$pL\n$sL\n${v.formation.lowercase()}",
                        primaryLength = v.char.length
                    )
                )
            }
            for (combo in HangulAlphabetData.ALL_COMBINATIONS) {
                val pL = combo.syllable.lowercase()
                val sL = "${combo.englishPronunciation.lowercase()}\n${combo.nepaliPronunciation.lowercase()}"
                out.add(
                    IndexedEntry(
                        item = HangulSearchHit(combination = combo),
                        primaryLower = pL,
                        secondaryLower = sL,
                        allLower = "$pL\n$sL\n${combo.consonantChar.lowercase()}\n${combo.vowelChar.lowercase()}\n${combo.formation.lowercase()}",
                        primaryLength = combo.syllable.length
                    )
                )
            }
            cachedHangulIndex = out
            return out
        }
    }

    private fun getShadowingIndex(): List<IndexedEntry<ShadowingPassage>> {
        cachedShadowingIndex?.let { return it }
        synchronized(this) {
            cachedShadowingIndex?.let { return it }
            val out = ShadowingPassagesRepository.getAllPassages().map { p ->
                val pL = p.title.lowercase()
                val sL = "${p.korean.lowercase()}\n${p.english.lowercase()}\n${p.nepali.lowercase()}"
                val extra = "${p.countryTag.orEmpty().lowercase()}\n${p.category.label.lowercase()}\n${p.category.koreanLabel.lowercase()}"
                IndexedEntry(
                    item = p,
                    primaryLower = pL,
                    secondaryLower = sL,
                    allLower = "$pL\n$sL\n$extra",
                    primaryLength = p.title.length,
                    choseongLower = SearchIntelligence.extractChoseong(p.title)
                )
            }
            cachedShadowingIndex = out
            return out
        }
    }

    private fun getSafetySignIndex(): List<IndexedEntry<SafetySign>> {
        cachedSafetySignIndex?.let { return it }
        synchronized(this) {
            cachedSafetySignIndex?.let { return it }
            val out = SafetySignsRepository.getAllSigns().map { s ->
                val pL = "${s.shortKo.lowercase()}\n${s.shortEn.lowercase()}"
                val sL = "${s.shortNe.lowercase()}\n${s.descEn.lowercase()}"
                val all = buildString {
                    append(pL).append('\n').append(sL)
                    append('\n').append(s.id.lowercase())
                    append('\n').append(s.descKo.lowercase())
                    append('\n').append(s.descNe.lowercase())
                    append('\n').append(s.badgeText.lowercase())
                    append('\n').append(s.category.label.lowercase())
                    append('\n').append(s.category.koreanLabel.lowercase())
                    append('\n').append(s.category.nepaliLabel.lowercase())
                }
                IndexedEntry(
                    item = s,
                    primaryLower = pL,
                    secondaryLower = sL,
                    allLower = all,
                    primaryLength = s.shortKo.length,
                    choseongLower = SearchIntelligence.extractChoseong(s.shortKo)
                )
            }
            cachedSafetySignIndex = out
            return out
        }
    }

    private fun getProverbIndex(context: Context): List<IndexedEntry<ProverbEntry>> {
        cachedProverbIndex?.let { return it }
        synchronized(this) {
            cachedProverbIndex?.let { return it }
            val out = ProverbsRepository.loadEntries(context).map { e ->
                val pL = e.korean.lowercase()
                val sL = "${e.englishMeaning.lowercase()}\n${e.nepaliMeaning.lowercase()}"
                val exL = e.examples.joinToString("\n") { "${it.korean} ${it.english} ${it.nepali}".lowercase() }
                val all = "$pL\n$sL\n${e.literalMeaning.lowercase()}\n${e.nepaliMessage.lowercase()}\n${e.category.label.lowercase()}\n$exL"
                IndexedEntry(
                    item = e,
                    primaryLower = pL,
                    secondaryLower = sL,
                    allLower = all,
                    primaryLength = e.korean.length,
                    choseongLower = SearchIntelligence.extractChoseong(e.korean)
                )
            }
            cachedProverbIndex = out
            return out
        }
    }

    private fun getTextingIndex(context: Context): List<IndexedEntry<TextingShorthandEntry>> {
        cachedTextingIndex?.let { return it }
        synchronized(this) {
            cachedTextingIndex?.let { return it }
            val out = TextingShorthandRepository.loadEntries(context).map { e ->
                val pL = "${e.shorthand.lowercase()}\n${e.fullForm.lowercase()}"
                val sL = "${e.english.lowercase()}\n${e.nepali.lowercase()}"
                val exL = e.examples.joinToString("\n") { "${it.korean} ${it.english}".lowercase() }
                IndexedEntry(
                    item = e,
                    primaryLower = pL,
                    secondaryLower = sL,
                    allLower = "$pL\n$sL\n${e.note.lowercase()}\n$exL",
                    primaryLength = e.shorthand.length,
                    choseongLower = SearchIntelligence.extractChoseong(e.fullForm)
                )
            }
            cachedTextingIndex = out
            return out
        }
    }

    private fun getSurvivalIndex(context: Context): List<IndexedEntry<SurvivalGuideSearchHit>> {
        cachedSurvivalIndex?.let { return it }
        synchronized(this) {
            cachedSurvivalIndex?.let { return it }
            val out = ArrayList<IndexedEntry<SurvivalGuideSearchHit>>(1200)
            for (cat in SurvivalGuidesRepository.loadCategories(context)) {
                val catMeta = "${cat.title.lowercase()}\n${cat.badge.lowercase()}"
                for (scen in cat.scenarios) {
                    val scenLower = scen.title.lowercase()
                    for (phrase in scen.items) {
                        val pL = phrase.korean.lowercase()
                        val sL = "${phrase.nepali.lowercase()}\n${phrase.english.lowercase()}"
                        out.add(
                            IndexedEntry(
                                item = SurvivalGuideSearchHit(cat, scen.title, phrase),
                                primaryLower = pL,
                                secondaryLower = sL,
                                allLower = "$pL\n$sL\n${phrase.tip.lowercase()}\n$scenLower\n$catMeta",
                                primaryLength = phrase.korean.length,
                                choseongLower = SearchIntelligence.extractChoseong(phrase.korean)
                            )
                        )
                    }
                }
            }
            cachedSurvivalIndex = out
            return out
        }
    }

    private fun getListeningMap(context: Context): Map<Int, Map<Int, List<ConversationLine>>> {
        cachedListeningRaw?.let { return it }
        return ListeningConversationRepository.getAllConversations(context).also {
            cachedListeningRaw = it
        }
    }

    private fun getEarTrainingIndex(context: Context): List<IndexedEntry<Pair<EarPairGroup, EarPairItem>>> {
        cachedEarTrainingIndex?.let { return it }
        synchronized(this) {
            cachedEarTrainingIndex?.let { return it }
            val out = ArrayList<IndexedEntry<Pair<EarPairGroup, EarPairItem>>>(1250)
            for (group in EarTrainingRepository.loadGroups(context)) {
                val gMeta = "${group.title.lowercase()}\n${group.contrastLabel.lowercase()}"
                for (item in group.items) {
                    val pL = "${item.korean.lowercase()}\n${item.spoken.lowercase()}"
                    val sL = "${item.english.lowercase()}\n${item.nepali.lowercase()}"
                    val all = "$pL\n$sL\n${item.roman.lowercase()}\n${item.exampleKo.lowercase()}\n${item.exampleEn.lowercase()}\n${item.exampleNe.lowercase()}\n$gMeta"
                    out.add(
                        IndexedEntry(
                            item = group to item,
                            primaryLower = pL,
                            secondaryLower = sL,
                            allLower = all,
                            primaryLength = item.korean.length,
                            choseongLower = SearchIntelligence.extractChoseong(item.korean)
                        )
                    )
                }
            }
            cachedEarTrainingIndex = out
            return out
        }
    }

    private fun getSpokenFillersIndex(context: Context): List<IndexedEntry<SpokenFillerItem>> {
        cachedSpokenFillersIndex?.let { return it }
        synchronized(this) {
            cachedSpokenFillersIndex?.let { return it }
            val out = SpokenFillersGuideLoader.loadItems(context).map { item ->
                val pL = item.expression.lowercase()
                val sL = "${item.nepali.lowercase()}\n${item.english.lowercase()}"
                IndexedEntry(
                    item = item,
                    primaryLower = pL,
                    secondaryLower = sL,
                    allLower = "$pL\n$sL\n${item.category.lowercase()}\n${item.searchableText.lowercase()}",
                    primaryLength = item.expression.length,
                    choseongLower = SearchIntelligence.extractChoseong(item.expression)
                )
            }
            cachedSpokenFillersIndex = out
            return out
        }
    }

    private fun getMimeticIndex(context: Context): List<IndexedEntry<MimeticIdiomItem>> {
        cachedMimeticIndex?.let { return it }
        synchronized(this) {
            cachedMimeticIndex?.let { return it }
            val out = MimeticIdiomsGuideLoader.loadItems(context).map { item ->
                val pL = item.expression.lowercase()
                val sL = "${item.nepali.lowercase()}\n${item.english.lowercase()}"
                val exL = item.examples.joinToString("\n") { "${it.korean} ${it.english} ${it.nepali}".lowercase() }
                IndexedEntry(
                    item = item,
                    primaryLower = pL,
                    secondaryLower = sL,
                    allLower = "$pL\n$sL\n${item.category.lowercase()}\n${item.situation.lowercase()}\n$exL",
                    primaryLength = item.expression.length,
                    choseongLower = SearchIntelligence.extractChoseong(item.expression)
                )
            }
            cachedMimeticIndex = out
            return out
        }
    }

    private fun getPassiveIndex(context: Context): List<IndexedEntry<PassiveCausativeItem>> {
        cachedPassiveIndex?.let { return it }
        synchronized(this) {
            cachedPassiveIndex?.let { return it }
            val out = PassiveCausativeGuideLoader.loadItems(context).map { item ->
                val pL = "${item.displayTitle.lowercase()}\n${item.baseVerb.lowercase()}\n${item.derivedVerb.lowercase()}"
                val sL = "${item.baseNepali.lowercase()}\n${item.derivedNepali.lowercase()}\n${item.derivedEnglish.lowercase()}"
                val exL = item.examples.joinToString("\n") { "${it.korean} ${it.english} ${it.nepali}".lowercase() }
                IndexedEntry(
                    item = item,
                    primaryLower = pL,
                    secondaryLower = sL,
                    allLower = "$pL\n$sL\n${item.type.lowercase()}\n${item.baseEnglish.lowercase()}\n$exL",
                    primaryLength = item.displayTitle.length,
                    choseongLower = SearchIntelligence.extractChoseong(item.derivedVerb)
                )
            }
            cachedPassiveIndex = out
            return out
        }
    }

    private fun getAdverbIndex(context: Context): List<IndexedEntry<StudyWordEntry>> {
        cachedAdverbIndex?.let { return it }
        synchronized(this) {
            cachedAdverbIndex?.let { return it }
            val out = WordStudyLoader.loadAdverbs(context).map { buildStudyWordIndex(it) }
            cachedAdverbIndex = out
            return out
        }
    }

    private fun getConnectorIndex(context: Context): List<IndexedEntry<StudyWordEntry>> {
        cachedConnectorIndex?.let { return it }
        synchronized(this) {
            cachedConnectorIndex?.let { return it }
            val out = WordStudyLoader.loadConnectors(context).map { buildStudyWordIndex(it) }
            cachedConnectorIndex = out
            return out
        }
    }

    private fun buildStudyWordIndex(entry: StudyWordEntry): IndexedEntry<StudyWordEntry> {
        val pL = entry.korean.lowercase()
        val sL = entry.nepaliMeaning.lowercase()
        val exL = entry.examples.joinToString("\n") { "${it.korean} ${it.nepali}".lowercase() }
        return IndexedEntry(
            item = entry,
            primaryLower = pL,
            secondaryLower = sL,
            allLower = "$pL\n$sL\n${entry.explanationNepali.lowercase()}\n$exL",
            primaryLength = entry.korean.length,
            choseongLower = SearchIntelligence.extractChoseong(entry.korean)
        )
    }

    private fun getPronounSegments(): List<Pair<Int, List<String>>> {
        cachedPronounChapters?.let { return it }
        synchronized(this) {
            cachedPronounChapters?.let { return it }
            val out = PronounUsageRepository.chapters.mapIndexed { chIdx, chapter ->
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
                chIdx to segs
            }
            cachedPronounChapters = out
            return out
        }
    }

    private fun matchFields(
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
                if (f.isNotEmpty() && SearchIntelligence.extractChoseong(f).contains(qChoseong)) return true
            }
        }
        if (tokens.size > 1) {
            val combined = buildString {
                for (f in fields) {
                    if (f.isNotEmpty()) append(f.lowercase()).append(' ')
                }
            }
            if (allTokensPresent(combined, tokens)) return true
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

    private fun <T> searchTenseGuide(
        chapters: List<TenseChapter>,
        qLower: String,
        tokens: List<String>,
        qChoseong: String,
        wrap: (TenseChapter, String) -> T
    ): List<T> {
        val scored = ArrayList<ScoredHit<T>>()
        for (ch in chapters) {
            val pL = ch.title.lowercase()
            val sL = ch.preview.lowercase()
            val rawL = ch.rawText.lowercase()
            val bL = ch.badge.lowercase()
            val allL = "$pL\n$bL\n$sL\n$rawL"
            val score = scoreEntry(
                IndexedEntry(ch, pL, sL, allL, ch.title.length, SearchIntelligence.extractChoseong(ch.title)),
                qLower, tokens, qChoseong
            )
            if (score > 0) {
                val snippet = extractSnippetForChapter(ch, qLower, tokens)
                scored.add(ScoredHit(score, ch.title.length, wrap(ch, snippet)))
            }
        }
        return unwrapSorted(scored)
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
    ): DeepSearchResults = withContext(Dispatchers.Default) {
        val q = rawQuery.trim()
        if (q.isEmpty()) return@withContext DeepSearchResults()
        val qLower = q.lowercase()
        val tokens = qLower.split(WHITESPACE_REGEX).filter { it.isNotBlank() }.distinct()
        val qChoseong = if (SearchIntelligence.isPureChoseongQuery(q)) q.replace(" ", "") else ""

        // Parallel search across all study datasets (excluding Library Books & Practice Time/Price)
        val appContext = context.applicationContext
        val chapters = BookMeaningsDataLoader.chapters

        coroutineScope {
            val vocabJob = async {
                val indexed = getVocabIndex(allVocabulary)
                val scored = ArrayList<ScoredHit<VocabularyWord>>()
                val snippets = HashMap<String, String>()
                for (entry in indexed) {
                    val sc = scoreEntry(entry, qLower, tokens, qChoseong)
                    if (sc > 0) {
                        val w = entry.item
                        scored.add(ScoredHit(sc, entry.primaryLength, w))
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
                }
                unwrapSorted(scored) to snippets
            }

            val grammarJob = async {
                val indexed = getGrammarIndex(allGrammar)
                val scored = ArrayList<ScoredHit<GrammarItem>>()
                val snippets = HashMap<String, String>()
                for (entry in indexed) {
                    val sc = scoreEntry(entry, qLower, tokens, qChoseong)
                    if (sc > 0) {
                        val item = entry.item
                        scored.add(ScoredHit(sc, entry.primaryLength, item))
                        val visible = "${item.koreanWord} ${item.primaryNepaliMeaning} ${item.primaryEnglishMeaning}"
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
                }
                unwrapSorted(scored) to snippets
            }

            val extWordsJob = async {
                val everyday = everydayWordsInput.ifEmpty { ExtendedWordsDataLoader.loadEverydayWords(appContext) }
                val antonyms = antonymsInput.ifEmpty { ExtendedWordsDataLoader.loadAntonyms(appContext) }
                val synonyms = synonymsInput.ifEmpty { ExtendedWordsDataLoader.loadSynonyms(appContext) }
                val homonyms = homonymsInput.ifEmpty { ExtendedWordsDataLoader.loadHomonyms(appContext) }
                val multiMeanings = multiMeaningsInput.ifEmpty { ExtendedWordsDataLoader.loadMultiMeanings(appContext) }
                val extVerbs = extendedVerbsInput.ifEmpty { ExtendedWordsDataLoader.loadVerbs(appContext) }

                val evIdx = cachedEverydayIndex?.takeIf { it.size == everyday.size } ?: everyday.map { w ->
                    val pL = w.korean.lowercase()
                    val sL = "${w.english.lowercase()}\n${w.nepali.lowercase()}"
                    IndexedEntry(w, pL, sL, "$pL\n$sL", w.korean.length, SearchIntelligence.extractChoseong(w.korean))
                }.also { cachedEverydayIndex = it }

                val antIdx = cachedAntonymIndex?.takeIf { it.size == antonyms.size } ?: antonyms.map { p ->
                    val pL = "${p.firstWord.lowercase()} ${p.secondWord.lowercase()}"
                    val sL = "${p.firstEnglish.lowercase()} ${p.secondEnglish.lowercase()}\n${p.firstNepali.lowercase()} ${p.secondNepali.lowercase()}"
                    IndexedEntry(p, pL, sL, "$pL\n$sL", pL.length, SearchIntelligence.extractChoseong(pL))
                }.also { cachedAntonymIndex = it }

                val synIdx = cachedSynonymIndex?.takeIf { it.size == synonyms.size } ?: synonyms.map { g ->
                    val pL = g.synonyms.joinToString(" ").lowercase()
                    val sL = "${g.english.lowercase()}\n${g.nepali.lowercase()}"
                    IndexedEntry(g, pL, sL, "$pL\n$sL", pL.length, SearchIntelligence.extractChoseong(pL))
                }.also { cachedSynonymIndex = it }

                val homIdx = cachedHomonymIndex?.takeIf { it.size == homonyms.size } ?: homonyms.map { g ->
                    val pL = "${g.word.lowercase()} ${g.words.joinToString(" ").lowercase()}"
                    val sL = g.meanings.joinToString("\n") { "${it.korean} ${it.english} ${it.nepali}".lowercase() }
                    IndexedEntry(g, pL, sL, "$pL\n$sL", g.word.length, SearchIntelligence.extractChoseong(g.word))
                }.also { cachedHomonymIndex = it }

                val mulIdx = cachedMultiMeaningIndex?.takeIf { it.size == multiMeanings.size } ?: multiMeanings.map { m ->
                    val pL = m.word.lowercase()
                    val sL = m.meanings.joinToString("\n") { "${it.english} ${it.nepali}".lowercase() }
                    IndexedEntry(m, pL, sL, "$pL\n$sL", m.word.length, SearchIntelligence.extractChoseong(m.word))
                }.also { cachedMultiMeaningIndex = it }

                val verbIdx = cachedExtVerbIndex?.takeIf { it.size == extVerbs.size } ?: extVerbs.map { v ->
                    val pL = v.korean.lowercase()
                    val sL = "${v.english.lowercase()}\n${v.nepali.lowercase()}"
                    IndexedEntry(v, pL, sL, "$pL\n$sL\n${v.initialConsonant.lowercase()}", v.korean.length, SearchIntelligence.extractChoseong(v.korean))
                }.also { cachedExtVerbIndex = it }

                val evOut = unwrapSorted(evIdx.mapNotNull { e -> scoreEntry(e, qLower, tokens, qChoseong).takeIf { it > 0 }?.let { ScoredHit(it, e.primaryLength, e.item) } })
                val antOut = unwrapSorted(antIdx.mapNotNull { e -> scoreEntry(e, qLower, tokens, qChoseong).takeIf { it > 0 }?.let { ScoredHit(it, e.primaryLength, e.item) } })
                val synOut = unwrapSorted(synIdx.mapNotNull { e -> scoreEntry(e, qLower, tokens, qChoseong).takeIf { it > 0 }?.let { ScoredHit(it, e.primaryLength, e.item) } })
                val homOut = unwrapSorted(homIdx.mapNotNull { e -> scoreEntry(e, qLower, tokens, qChoseong).takeIf { it > 0 }?.let { ScoredHit(it, e.primaryLength, e.item) } })
                val mulOut = unwrapSorted(mulIdx.mapNotNull { e -> scoreEntry(e, qLower, tokens, qChoseong).takeIf { it > 0 }?.let { ScoredHit(it, e.primaryLength, e.item) } })
                val verbSnippets = HashMap<String, String>()
                val verbOut = unwrapSorted(verbIdx.mapNotNull { e ->
                    scoreEntry(e, qLower, tokens, qChoseong).takeIf { it > 0 }?.let { sc ->
                        val v = e.item
                        findHiddenMatchSnippet(
                            "${v.korean} ${v.nepali} ${v.english}",
                            qLower, tokens,
                            listOf("Consonant" to v.initialConsonant)
                        )?.let { verbSnippets["${v.korean}|${v.english}"] = it }
                        ScoredHit(sc, e.primaryLength, v)
                    }
                })

                ExtWordsBundle(evOut, antOut, synOut, homOut, mulOut, verbOut, verbSnippets)
            }

            val bookWordsJob = async(Dispatchers.IO) {
                val indexed = getBookWordIndex(appContext)
                val grouped = LinkedHashMap<String, Pair<Int, MutableList<BookWordSearchHit>>>()
                for (e in indexed) {
                    val sc = scoreEntry(e, qLower, tokens, qChoseong)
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
                for ((sc, group) in grouped.values) {
                    val preferredFirst = group.firstOrNull { it.chapterNumber != null } ?: group.first()
                    val chapterRefs = group
                        .asSequence()
                        .map { BookChapterRef(it.chapterNumber, it.chapterTitle) }
                        .distinctBy { it.chapterNumber to it.chapterTitle }
                        .let { refs ->
                            val realChapters = refs.filter { it.chapterNumber != null }.toList()
                            realChapters.ifEmpty { refs.toList() }
                        }
                    val snippet = findHiddenMatchSnippet(
                        "${preferredFirst.word.korean} ${preferredFirst.word.nepali} ${preferredFirst.word.english}",
                        qLower, tokens,
                        chapterRefs.map { "Chapter" to it.chapterTitle }
                    )
                    scored.add(
                        ScoredHit(
                            sc,
                            preferredFirst.word.korean.length,
                            preferredFirst.copy(foundInChapters = chapterRefs, matchSnippet = snippet)
                        )
                    )
                }
                unwrapSorted(scored)
            }

            val pdfJob = async(Dispatchers.IO) {
                val pdfHits = ArrayList<ScoredHit<BookPdfSearchHit>>()
                var downloadedCount = 0
                for (ch in chapters) {
                    val isDownloaded = BookMeaningsDataLoader.isPdfDownloaded(appContext, ch.chapterNumber)
                    if (isDownloaded) downloadedCount++
                    val titleMatched = matchFields(
                        qLower, tokens, qChoseong,
                        "Chapter ${ch.chapterNumber}", ch.koreanTitle, ch.englishTitle, ch.nepaliTitle, ch.pdfFileName
                    )
                    var foundInsidePdf = false
                    if (isDownloaded) {
                        val pdfFile = BookMeaningsDataLoader.getLocalPdfFile(appContext, ch.chapterNumber)
                        val key = "${pdfFile.absolutePath}:${pdfFile.length()}:${pdfFile.lastModified()}"
                        val pagesLower = pdfLowerTextCache[key] ?: PdfTextExtractor.extractPages(pdfFile).map { p ->
                            Triple(p.pageNumber, p.text, p.text.lowercase())
                        }.also { pdfLowerTextCache[key] = it }
                        var pageMatchCount = 0
                        for ((pageNum, pageText, pageLower) in pagesLower) {
                            if (fieldMatchesLower(pageLower, qLower, tokens)) {
                                foundInsidePdf = true
                                pdfHits.add(
                                    ScoredHit(
                                        score = if (titleMatched) 90 else 48,
                                        tieLen = ch.chapterNumber,
                                        item = BookPdfSearchHit(
                                            chapter = ch,
                                            isDownloaded = true,
                                            pageNumber = pageNum,
                                            snippet = extractExactSentence(pageText, qLower, tokens, maxChars = 220),
                                            matchedInTitleOnly = false
                                        )
                                    )
                                )
                                pageMatchCount++
                                if (pageMatchCount >= 4) break
                            }
                        }
                    }
                    if (!foundInsidePdf && titleMatched) {
                        pdfHits.add(
                            ScoredHit(
                                score = 70,
                                tieLen = ch.chapterNumber,
                                item = BookPdfSearchHit(
                                    chapter = ch,
                                    isDownloaded = isDownloaded,
                                    pageNumber = null,
                                    snippet = "${ch.nepaliTitle} • ${ch.englishTitle}",
                                    matchedInTitleOnly = true
                                )
                            )
                        )
                    }
                }
                unwrapSorted(pdfHits) to downloadedCount.coerceAtLeast(1)
            }

            val phrasesJob = async(Dispatchers.IO) {
                val indexed = getPhraseIndex(appContext)
                val scored = ArrayList<ScoredHit<PhraseSearchHit>>()
                for (e in indexed) {
                    val sc = scoreEntry(e, qLower, tokens, qChoseong)
                    if (sc > 0) {
                        val h = e.item
                        val snippet = findHiddenMatchSnippet(
                            "${h.phrase.korean} ${h.phrase.english}",
                            qLower, tokens,
                            listOf("Topic" to h.categoryTitle)
                        )
                        scored.add(ScoredHit(sc, e.primaryLength, h.copy(matchSnippet = snippet)))
                    }
                }
                unwrapSorted(scored) to cachedPhraseCategoryCount
            }

            val referenceJob = async {
                // Irregular verbs
                val irregularScored = ArrayList<ScoredHit<IrregularSearchHit>>()
                for (cat in IrregularVerbsData.CATEGORIES) {
                    var matchedChild = false
                    for (v in cat.verbs) {
                        val pL = v.base.lowercase()
                        val sL = "${v.meaning.lowercase()} ${v.informal.lowercase()} ${v.formal.lowercase()} ${v.cause.lowercase()} ${v.past.lowercase()} ${v.future.lowercase()}"
                        val sc = scoreEntry(IndexedEntry(v, pL, sL, "$pL\n$sL", v.base.length, SearchIntelligence.extractChoseong(v.base)), qLower, tokens, qChoseong)
                        if (sc > 0) {
                            irregularScored.add(ScoredHit(sc, v.base.length, IrregularSearchHit(category = cat, verb = v)))
                            matchedChild = true
                        }
                    }
                    for (ex in cat.exceptions) {
                        val pL = ex.base.lowercase()
                        val sL = "${ex.meaning.lowercase()} ${ex.informal.lowercase()} ${ex.note.lowercase()}"
                        val sc = scoreEntry(IndexedEntry(ex, pL, sL, "$pL\n$sL", ex.base.length, SearchIntelligence.extractChoseong(ex.base)), qLower, tokens, qChoseong)
                        if (sc > 0) {
                            irregularScored.add(ScoredHit(sc, ex.base.length, IrregularSearchHit(category = cat, exception = ex)))
                            matchedChild = true
                        }
                    }
                    if (!matchedChild) {
                        val candidates = listOf(
                            "Rule" to cat.summaryRule,
                            "Rule" to cat.fullRuleNepali,
                            "When changes" to cat.whenChanges.joinToString("\n"),
                            "Unchanged" to cat.whenNotChanges.joinToString("\n"),
                            "Steps" to cat.steps.joinToString("\n"),
                            "Example" to cat.examplesExplained.joinToString("\n"),
                            "Note" to cat.notes.joinToString("\n")
                        )
                        val allL = buildString {
                            append(cat.koreanTitle.lowercase()).append('\n').append(cat.nepaliTitle.lowercase())
                            append('\n').append(cat.shortExample.lowercase())
                            candidates.forEach { append('\n').append(it.second.lowercase()) }
                        }
                        val sc = scoreEntry(IndexedEntry(cat, cat.koreanTitle.lowercase(), cat.shortExample.lowercase(), allL, cat.koreanTitle.length), qLower, tokens, qChoseong)
                        if (sc > 0) {
                            val snippet = findHiddenMatchSnippet(
                                "${cat.koreanTitle} ${cat.shortExample} ${cat.fullRuleNepali}",
                                qLower, tokens, candidates
                            ) ?: cat.summaryRule
                            irregularScored.add(ScoredHit(sc, cat.koreanTitle.length, IrregularSearchHit(category = cat, ruleNoteMatch = snippet)))
                        }
                    }
                }

                // Counters
                val counterScored = ArrayList<ScoredHit<CounterSearchHit>>()
                for (c in CountersData.allCounters) {
                    val formsJoined = c.forms.joinToString(" • ")
                    val exampleText = c.examples.joinToString("\n") { "${it.first} — ${it.second}" }
                    val pL = "${c.unit.lowercase()} ${c.title.lowercase()}"
                    val sL = c.ruleDescription.lowercase()
                    val allL = "$pL\n$sL\n${c.category.lowercase()}\n${formsJoined.lowercase()}\n${exampleText.lowercase()}\n${c.specialNote.lowercase()}"
                    val sc = scoreEntry(IndexedEntry(c, pL, sL, allL, c.unit.length, SearchIntelligence.extractChoseong(c.unit)), qLower, tokens, qChoseong)
                    if (sc > 0) {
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
                for (qm in CountersData.quickMapRules) {
                    val pL = "${qm.first.lowercase()} ${qm.second.lowercase()}"
                    val sc = scoreEntry(IndexedEntry(qm, pL, "", pL, qm.first.length), qLower, tokens, qChoseong)
                    if (sc > 0) counterScored.add(ScoredHit(sc, qm.first.length, CounterSearchHit(quickMapPair = qm)))
                }

                // Batchim
                val batchimScored = ArrayList<ScoredHit<BatchimSearchHit>>()
                for (rule in BatchimData.rules) {
                    var matchedWord = false
                    for (group in rule.consonantGroups) {
                        val grpLabel = "${group.consonant} (${group.nepaliSound})"
                        for (word in group.words) {
                            val pL = "${word.korean.lowercase()} ${word.pronounced.lowercase()}"
                            val sL = "${word.nepali.lowercase()} ${word.english.lowercase()}"
                            val allL = "$pL\n$sL\n${word.note.lowercase()}\n${grpLabel.lowercase()}"
                            val sc = scoreEntry(IndexedEntry(word, pL, sL, allL, word.korean.length, SearchIntelligence.extractChoseong(word.korean)), qLower, tokens, qChoseong)
                            if (sc > 0) {
                                val snippet = findHiddenMatchSnippet(
                                    "${word.korean} ${word.pronounced} ${word.nepali} ${word.english}",
                                    qLower, tokens,
                                    listOf("Note" to word.note, "Group" to grpLabel)
                                )
                                batchimScored.add(
                                    ScoredHit(
                                        sc,
                                        word.korean.length,
                                        BatchimSearchHit(rule = rule, groupConsonant = grpLabel, word = word, matchSnippet = snippet)
                                    )
                                )
                                matchedWord = true
                            }
                        }
                    }
                    if (!matchedWord) {
                        val mappingStr = rule.soundMappings.joinToString("\n") { "${it.first} → ${it.second}" }
                        val candidates = listOf(
                            "Explanation" to rule.fullExplanation,
                            "English" to rule.englishExplanation,
                            "Formula" to rule.formula,
                            "Sound" to mappingStr,
                            "Note" to rule.notes,
                            "Rule" to rule.summary
                        )
                        val allL = buildString {
                            append(rule.koreanBadge.lowercase()).append('\n').append(rule.title.lowercase())
                            append('\n').append(rule.nepaliTitle.lowercase()).append('\n').append(rule.summary.lowercase())
                            candidates.forEach { append('\n').append(it.second.lowercase()) }
                        }
                        val sc = scoreEntry(IndexedEntry(rule, rule.title.lowercase(), rule.summary.lowercase(), allL, rule.title.length), qLower, tokens, qChoseong)
                        if (sc > 0) {
                            val snippet = findHiddenMatchSnippet(
                                "${rule.title} ${rule.koreanBadge} ${rule.summary}",
                                qLower, tokens, candidates
                            ) ?: rule.summary
                            batchimScored.add(ScoredHit(sc, rule.title.length, BatchimSearchHit(rule = rule, ruleSnippet = snippet)))
                        }
                    }
                }

                // Basic meanings & Hangul
                val basicOut = unwrapSorted(getBasicMeaningIndex().mapNotNull { e ->
                    scoreEntry(e, qLower, tokens, qChoseong).takeIf { it > 0 }?.let { sc ->
                        val entry = e.item.entry
                        val snippet = findHiddenMatchSnippet(
                            "${entry.korean} ${entry.nepali} ${entry.english}",
                            qLower, tokens,
                            listOf("Section" to entry.sectionTitle)
                        )
                        ScoredHit(sc, e.primaryLength, e.item.copy(matchSnippet = snippet))
                    }
                })
                val hangulOut = unwrapSorted(getHangulIndex().mapNotNull { e ->
                    scoreEntry(e, qLower, tokens, qChoseong).takeIf { it > 0 }?.let { ScoredHit(it, e.primaryLength, e.item) }
                })

                ReferenceBundle(
                    unwrapSorted(irregularScored),
                    unwrapSorted(counterScored),
                    unwrapSorted(batchimScored),
                    basicOut,
                    hangulOut
                )
            }

            val markdownGuidesJob = async(Dispatchers.IO) {
                val confusing = searchTenseGuide(ConfusingGrammarLoader.loadGuide(appContext).chapters, qLower, tokens, qChoseong, ::ConfusingGrammarSearchHit)
                val tense = searchTenseGuide(TenseDataLoader.loadGuide(appContext).chapters, qLower, tokens, qChoseong, ::TenseChapterSearchHit)
                val questions = searchTenseGuide(QuestionsGuideLoader.loadGuide(appContext).chapters, qLower, tokens, qChoseong, ::QuestionChapterSearchHit)
                val particles = searchTenseGuide(ParticlesGuideLoader.loadGuide(appContext).chapters, qLower, tokens, qChoseong, ::ParticleChapterSearchHit)
                val negation = searchTenseGuide(NegationGuideLoader.loadGuide(appContext).chapters, qLower, tokens, qChoseong, ::NegationChapterSearchHit)
                val honorifics = searchTenseGuide(HonorificsGuideLoader.loadGuide(appContext).chapters, qLower, tokens, qChoseong, ::HonorificChapterSearchHit)
                val indirect = searchTenseGuide(IndirectSpeechGuideLoader.loadGuide(appContext).chapters, qLower, tokens, qChoseong, ::IndirectSpeechSearchHit)
                val nuance = searchTenseGuide(NuanceEndingsGuideLoader.loadGuide(appContext).chapters, qLower, tokens, qChoseong, ::NuanceEndingsSearchHit)
                val auxiliary = searchTenseGuide(AuxiliaryVerbsGuideLoader.loadGuide(appContext).chapters, qLower, tokens, qChoseong, ::AuxiliaryVerbsSearchHit)
                val address = searchTenseGuide(AddressTermsGuideLoader.loadGuide(appContext).chapters, qLower, tokens, qChoseong, ::AddressTermsSearchHit)

                val pronounScored = ArrayList<ScoredHit<PronounUsageSearchHit>>()
                val pronounSegs = getPronounSegments()
                for ((chIdx, segments) in pronounSegs) {
                    val chapter = PronounUsageRepository.chapters[chIdx]
                    val matchedSeg = segments.drop(2).firstOrNull { matchFields(qLower, tokens, qChoseong, it) }
                    val metaMatched = matchFields(qLower, tokens, qChoseong, chapter.titleNe, chapter.subtitleNe)
                    if (matchedSeg != null || metaMatched) {
                        val snippet = matchedSeg?.let { extractExactSentence(it, qLower, tokens, maxChars = 220) }
                            ?: chapter.subtitleNe
                        val sc = if (metaMatched) 82 else 36
                        pronounScored.add(ScoredHit(sc, chapter.titleNe.length, PronounUsageSearchHit(chIdx, chapter, snippet)))
                    }
                }

                MarkdownGuidesBundle(
                    confusing, tense, questions, particles, negation, honorifics,
                    indirect, nuance, auxiliary, address, unwrapSorted(pronounScored)
                )
            }

            val practicalJob = async(Dispatchers.IO) {
                // Spoken fillers
                val fillers = unwrapSorted(getSpokenFillersIndex(appContext).mapNotNull { e ->
                    scoreEntry(e, qLower, tokens, qChoseong).takeIf { it > 0 }?.let { sc ->
                        val item = e.item
                        val snippet = findHiddenMatchSnippet(
                            "${item.expression} ${item.nepali} ${item.english}",
                            qLower, tokens,
                            listOf("Context" to item.searchableText, "Category" to item.category)
                        )
                        ScoredHit(sc, e.primaryLength, SpokenFillersSearchHit(item, snippet))
                    }
                })

                // Mimetic idioms
                val mimetics = unwrapSorted(getMimeticIndex(appContext).mapNotNull { e ->
                    scoreEntry(e, qLower, tokens, qChoseong).takeIf { it > 0 }?.let { sc ->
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
                        ScoredHit(sc, e.primaryLength, MimeticIdiomsChapterSearchHit(item, snippet))
                    }
                })

                // Passive & causative
                val passive = unwrapSorted(getPassiveIndex(appContext).mapNotNull { e ->
                    scoreEntry(e, qLower, tokens, qChoseong).takeIf { it > 0 }?.let { sc ->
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
                        ScoredHit(sc, e.primaryLength, PassiveCausativeSearchHit(item, snippet))
                    }
                })

                // Survival guides
                val survival = unwrapSorted(getSurvivalIndex(appContext).mapNotNull { e ->
                    scoreEntry(e, qLower, tokens, qChoseong).takeIf { it > 0 }?.let { sc ->
                        val h = e.item
                        val p = h.phrase
                        val snippet = findHiddenMatchSnippet(
                            "${p.korean} ${p.nepali} ${p.english} ${h.category.badge} ${h.scenarioTitle}",
                            qLower, tokens,
                            listOf("Tip" to p.tip, "Guide" to h.category.title)
                        )
                        ScoredHit(sc, e.primaryLength, h.copy(matchSnippet = snippet))
                    }
                })

                // Texting shorthand
                val texting = unwrapSorted(getTextingIndex(appContext).mapNotNull { e ->
                    scoreEntry(e, qLower, tokens, qChoseong).takeIf { it > 0 }?.let { sc ->
                        val entry = e.item
                        val cands = buildList {
                            add("Note" to entry.note)
                            for (ex in entry.examples) add("Example" to "${ex.korean} — ${ex.english}")
                        }
                        val snippet = findHiddenMatchSnippet(
                            "${entry.shorthand} ${entry.fullForm} ${entry.english} ${entry.nepali}",
                            qLower, tokens, cands
                        )
                        ScoredHit(sc, e.primaryLength, TextingShorthandSearchHit(entry, snippet))
                    }
                })

                // Proverbs & idioms (EXACT fix for user's "dog" screenshot!)
                val proverbs = unwrapSorted(getProverbIndex(appContext).mapNotNull { e ->
                    scoreEntry(e, qLower, tokens, qChoseong).takeIf { it > 0 }?.let { sc ->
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
                        ScoredHit(sc, e.primaryLength, ProverbSearchHit(entry, snippet))
                    }
                })

                // Adverbs & connectors
                val adverbs = unwrapSorted(getAdverbIndex(appContext).mapNotNull { e ->
                    scoreEntry(e, qLower, tokens, qChoseong).takeIf { it > 0 }?.let { sc ->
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
                        ScoredHit(sc, e.primaryLength, StudyWordSearchHit(entry, isConnector = false, matchSnippet = snippet))
                    }
                })
                val connectors = unwrapSorted(getConnectorIndex(appContext).mapNotNull { e ->
                    scoreEntry(e, qLower, tokens, qChoseong).takeIf { it > 0 }?.let { sc ->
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
                        ScoredHit(sc, e.primaryLength, StudyWordSearchHit(entry, isConnector = true, matchSnippet = snippet))
                    }
                })

                PracticalBundle(fillers, mimetics, passive, survival, texting, proverbs, adverbs, connectors)
            }

            val othersJob = async(Dispatchers.IO) {
                // Speech levels
                val speechScored = ArrayList<ScoredHit<SpeechLevelSearchHit>>()
                for (sec in OthersContentLoader.loadSpeechLevels(appContext)) {
                    var matchedItem = false
                    sec.items.forEachIndexed { idx, item ->
                        val exText = item.examples.joinToString("\n") { "${it.korean} — ${it.nepali}" }
                        if (matchFields(qLower, tokens, qChoseong, item.label, item.form, item.situation, item.nepali, item.exampleKorean, item.exampleNepali, exText)) {
                            val vis = "${item.label} ${item.form} ${item.nepali} ${item.situation} ${item.exampleKorean} ${item.exampleNepali}"
                            val snippet = findHiddenMatchSnippet(vis, qLower, tokens, listOf("Example" to exText, "Rule" to sec.ruleNepali))
                            speechScored.add(ScoredHit(if (matchFields(qLower, tokens, qChoseong, item.label, item.form)) 86 else 52, item.label.length, SpeechLevelSearchHit(sec, idx, item, snippet)))
                            matchedItem = true
                        }
                    }
                    if (!matchedItem && matchFields(qLower, tokens, qChoseong, sec.title, sec.nepaliTitle, sec.ruleNepali)) {
                        val first = sec.items.firstOrNull()
                        val snippet = findHiddenMatchSnippet(
                            "${first?.label.orEmpty()} ${first?.nepali.orEmpty()} ${sec.title} ${sec.nepaliTitle}",
                            qLower, tokens, listOf("Rule" to sec.ruleNepali)
                        )
                        speechScored.add(ScoredHit(36, sec.title.length, SpeechLevelSearchHit(sec, 0, first, snippet)))
                    }
                }

                // Shortened words
                val shortenedScored = ArrayList<ScoredHit<ShortenedWordSearchHit>>()
                for (cat in OthersContentLoader.loadShortenedWords(appContext)) {
                    var matchedItem = false
                    cat.items.forEachIndexed { idx, item ->
                        val exText = item.examples.joinToString("\n") { "${it.korean} — ${it.nepali}" }
                        if (matchFields(qLower, tokens, qChoseong, item.fullForm, item.shortForm, item.nepali, item.exampleKorean, item.exampleNepali, exText)) {
                            val vis = "${item.fullForm} ${item.shortForm} ${item.nepali} ${item.exampleKorean} ${item.exampleNepali}"
                            val snippet = findHiddenMatchSnippet(vis, qLower, tokens, listOf("Example" to exText))
                            shortenedScored.add(ScoredHit(if (matchFields(qLower, tokens, qChoseong, item.fullForm, item.shortForm)) 90 else 54, item.shortForm.length, ShortenedWordSearchHit(cat, idx, item, snippet)))
                            matchedItem = true
                        }
                    }
                    if (!matchedItem && matchFields(qLower, tokens, qChoseong, cat.title, cat.nepaliTitle)) {
                        shortenedScored.add(ScoredHit(34, cat.title.length, ShortenedWordSearchHit(cat, 0, cat.items.firstOrNull(), findHiddenMatchSnippet("", qLower, tokens, listOf("Category" to "${cat.title} — ${cat.nepaliTitle}")))))
                    }
                }

                // Hanja roots
                val hanjaScored = ArrayList<ScoredHit<HanjaRootSearchHit>>()
                for (root in OthersContentLoader.loadHanjaRoots(appContext)) {
                    var matchedDerived = false
                    for (dw in root.words) {
                        if (matchFields(qLower, tokens, qChoseong, dw.korean, dw.nepali)) {
                            val sc = if (dw.korean.lowercase() == qLower) 130 else if (dw.korean.lowercase().contains(qLower)) 82 else 56
                            hanjaScored.add(ScoredHit(sc, dw.korean.length, HanjaRootSearchHit(root, dw)))
                            matchedDerived = true
                        }
                    }
                    if (!matchedDerived && matchFields(qLower, tokens, qChoseong, root.syllable, root.hanja, root.meaningNepali, root.meaningEnglish)) {
                        hanjaScored.add(ScoredHit(72, root.syllable.length, HanjaRootSearchHit(root, null)))
                    }
                }

                // Collocations
                val collocationScored = ArrayList<ScoredHit<CollocationSearchHit>>()
                for (grp in OthersContentLoader.loadCollocations(appContext)) {
                    var matchedItem = false
                    grp.items.forEachIndexed { idx, item ->
                        val exText = item.examples.joinToString("\n") { "${it.korean} — ${it.nepali}" }
                        if (matchFields(qLower, tokens, qChoseong, item.phrase, item.nepali, item.english, item.exampleKorean, item.exampleNepali, exText, grp.verb)) {
                            val vis = "${item.phrase} ${item.nepali} ${item.english} ${item.exampleKorean}"
                            val snippet = findHiddenMatchSnippet(vis, qLower, tokens, listOf("Example" to item.exampleNepali, "Example" to exText, "Verb" to grp.verb))
                            collocationScored.add(ScoredHit(if (item.phrase.lowercase().contains(qLower)) 84 else 52, item.phrase.length, CollocationSearchHit(grp, idx, item, snippet)))
                            matchedItem = true
                        }
                    }
                    if (!matchedItem && matchFields(qLower, tokens, qChoseong, grp.verb, grp.nepaliTitle)) {
                        collocationScored.add(ScoredHit(44, grp.verb.length, CollocationSearchHit(grp, 0, grp.items.firstOrNull())))
                    }
                }

                // Spacing rules
                val spacingScored = ArrayList<ScoredHit<SpacingRuleSearchHit>>()
                OthersContentLoader.loadSpacingRules(appContext).forEachIndexed { idx, rule ->
                    val pairText = rule.pairs.joinToString("\n") { "${it.wrong} / ${it.right} (${it.nepali})" }
                    val exText = rule.examples.joinToString("\n") { "${it.korean} — ${it.nepali}" }
                    if (matchFields(qLower, tokens, qChoseong, rule.title, rule.ruleNepali, pairText, exText)) {
                        val firstPair = rule.pairs.firstOrNull { matchFields(qLower, tokens, qChoseong, it.wrong, it.right, it.nepali) }
                        val firstEx = rule.examples.firstOrNull { matchFields(qLower, tokens, qChoseong, it.korean, it.nepali) }
                        val snippet = firstPair?.let { "${it.right} (${it.nepali})" }
                            ?: firstEx?.let { "${it.korean} — ${it.nepali}" }
                            ?: extractExactSentence(rule.ruleNepali, qLower, tokens)
                        spacingScored.add(ScoredHit(if (rule.title.lowercase().contains(qLower)) 80 else 44, rule.title.length, SpacingRuleSearchHit(idx, rule, snippet)))
                    }
                }

                // Noun modifying
                val nounModScored = ArrayList<ScoredHit<NounModifyingSearchHit>>()
                OthersContentLoader.loadNounModifying(appContext).forEachIndexed { idx, pat ->
                    val trText = pat.transforms.joinToString("\n") { "${it.base} → ${it.modified} (${it.nepali})" }
                    val exText = pat.examples.joinToString("\n") { "${it.korean} — ${it.nepali}" }
                    if (matchFields(qLower, tokens, qChoseong, pat.title, pat.subtitle, pat.ruleNepali, trText, exText)) {
                        val matchedTr = pat.transforms.firstOrNull { matchFields(qLower, tokens, qChoseong, it.base, it.modified, it.nepali) }
                        val matchedEx = pat.examples.firstOrNull { matchFields(qLower, tokens, qChoseong, it.korean, it.nepali) }
                        val snippet = matchedTr?.let { "${it.base} → ${it.modified} (${it.nepali})" }
                            ?: matchedEx?.let { "${it.korean} — ${it.nepali}" }
                            ?: extractExactSentence(pat.ruleNepali, qLower, tokens)
                        nounModScored.add(ScoredHit(if (pat.title.lowercase().contains(qLower)) 80 else 44, pat.title.length, NounModifyingSearchHit(idx, pat, snippet)))
                    }
                }

                // Demonstratives
                val demoScored = ArrayList<ScoredHit<DemonstrativeSearchHit>>()
                OthersContentLoader.loadDemonstrativesQuestions(appContext).forEachIndexed { idx, grp ->
                    var matchedItem = false
                    for (item in grp.items) {
                        if (matchFields(qLower, tokens, qChoseong, item.korean, item.nepali, item.exampleKorean, item.exampleNepali)) {
                            demoScored.add(ScoredHit(if (item.korean.lowercase().contains(qLower)) 88 else 52, item.korean.length, DemonstrativeSearchHit(idx, grp, item)))
                            matchedItem = true
                        }
                    }
                    if (!matchedItem && matchFields(qLower, tokens, qChoseong, grp.title, grp.ruleNepali)) {
                        val first = grp.items.firstOrNull()
                        val snippet = findHiddenMatchSnippet(
                            "${first?.korean.orEmpty()} ${first?.nepali.orEmpty()} ${grp.title}",
                            qLower, tokens, listOf("Rule" to grp.ruleNepali)
                        )
                        demoScored.add(ScoredHit(36, grp.title.length, DemonstrativeSearchHit(idx, grp, first, snippet)))
                    }
                }

                // Loanwords
                val loanwordScored = ArrayList<ScoredHit<LoanwordSearchHit>>()
                OthersContentLoader.loadLoanwords(appContext).forEachIndexed { catIdx, cat ->
                    for (item in cat.items) {
                        if (matchFields(qLower, tokens, qChoseong, item.korean, item.origin, item.nepali, item.exampleKorean, item.exampleNepali, cat.title)) {
                            val vis = "${item.korean} ${item.origin} ${item.nepali} ${item.exampleKorean} ${item.exampleNepali}"
                            val snippet = findHiddenMatchSnippet(vis, qLower, tokens, listOf("Category" to cat.title))
                            loanwordScored.add(ScoredHit(if (item.korean.lowercase().contains(qLower) || item.origin.lowercase().contains(qLower)) 86 else 48, item.korean.length, LoanwordSearchHit(catIdx, cat, item, snippet)))
                        }
                    }
                }

                // Sentence building
                val sbScored = ArrayList<ScoredHit<SentenceBuildingSearchHit>>()
                OthersContentLoader.loadSentenceBuilding(appContext).forEachIndexed { idx, ex ->
                    val toks = ex.tokens.joinToString(" · ")
                    if (matchFields(qLower, tokens, qChoseong, ex.answer, ex.nepaliPrompt, ex.hint, ex.level, toks)) {
                        val vis = "${ex.answer} ${ex.nepaliPrompt} ${ex.hint}"
                        val snippet = findHiddenMatchSnippet(vis, qLower, tokens, listOf("Tokens" to toks, "Level" to ex.level))
                        sbScored.add(ScoredHit(if (ex.answer.lowercase().contains(qLower)) 84 else 48, ex.answer.length, SentenceBuildingSearchHit(idx, ex, snippet)))
                    }
                }

                // Dialogues & passages
                val dialogueScored = ArrayList<ScoredHit<DialogueSearchHit>>()
                for (entry in OthersContentLoader.loadDialoguesPassages(appContext)) {
                    val lineMatch = entry.lines.firstOrNull { matchFields(qLower, tokens, qChoseong, it.speaker, it.korean, it.nepali) }
                    val vocabMatch = entry.keyVocab.firstOrNull { matchFields(qLower, tokens, qChoseong, it.korean, it.nepali) }
                    val qMatch = entry.questions.firstOrNull { matchFields(qLower, tokens, qChoseong, it.questionNepali, it.options.joinToString(" ")) }
                    val metaMatch = matchFields(qLower, tokens, qChoseong, entry.title, entry.titleNepali, entry.level, entry.type)
                    if (lineMatch != null || vocabMatch != null || qMatch != null || metaMatch) {
                        val snippet = lineMatch?.let { "${it.korean} — ${it.nepali}" }
                            ?: vocabMatch?.let { "Vocab: ${it.korean} — ${it.nepali}" }
                            ?: qMatch?.let { "Q: ${it.questionNepali} (${it.options.joinToString(" / ")})" }
                            ?: entry.titleNepali
                        dialogueScored.add(ScoredHit(if (metaMatch) 78 else 46, entry.title.length, DialogueSearchHit(entry, snippet)))
                    }
                }

                // Grammar quiz
                val quizScored = ArrayList<ScoredHit<GrammarQuizSearchHit>>()
                GrammarQuizRepository.loadQuestions(appContext).forEachIndexed { idx, qItem ->
                    val opts = qItem.options.joinToString(" / ")
                    if (matchFields(qLower, tokens, qChoseong, qItem.pattern, qItem.category, qItem.mode, qItem.questionKorean, qItem.questionNepali, qItem.explanationNepali, opts)) {
                        val vis = "${qItem.pattern} ${qItem.questionKorean} ${qItem.questionNepali} ${qItem.explanationNepali}"
                        val snippet = findHiddenMatchSnippet(vis, qLower, tokens, listOf("Options" to opts, "Category" to qItem.category))
                        quizScored.add(ScoredHit(if (qItem.pattern.lowercase().contains(qLower)) 82 else 46, qItem.pattern.length, GrammarQuizSearchHit(idx, qItem, snippet)))
                    }
                }

                OthersBundle(
                    unwrapSorted(speechScored), unwrapSorted(shortenedScored), unwrapSorted(hanjaScored),
                    unwrapSorted(collocationScored), unwrapSorted(spacingScored), unwrapSorted(nounModScored),
                    unwrapSorted(demoScored), unwrapSorted(loanwordScored), unwrapSorted(sbScored),
                    unwrapSorted(dialogueScored), unwrapSorted(quizScored)
                )
            }

            val mediaAndSafetyJob = async(Dispatchers.IO) {
                // Ear training
                val earIdx = getEarTrainingIndex(appContext)
                val earScored = ArrayList<ScoredHit<EarTrainingSearchHit>>()
                val matchedGroups = HashSet<String>()
                for (e in earIdx) {
                    val sc = scoreEntry(e, qLower, tokens, qChoseong)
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
                for (grp in EarTrainingRepository.loadGroups(appContext)) {
                    if (grp.id !in matchedGroups && matchFields(qLower, tokens, qChoseong, grp.title, grp.contrastLabel, grp.tipEnglish, grp.tipNepali)) {
                        val snippet = findHiddenMatchSnippet(
                            grp.title, qLower, tokens,
                            listOf("Tip" to grp.tipEnglish, "Tip" to grp.tipNepali, "Contrast" to grp.contrastLabel)
                        )
                        earScored.add(ScoredHit(34, grp.title.length, EarTrainingSearchHit(grp, grp.items.first(), snippet)))
                    }
                }

                // Safety signs
                val signScored = unwrapSorted(getSafetySignIndex().mapNotNull { e ->
                    scoreEntry(e, qLower, tokens, qChoseong).takeIf { it > 0 }?.let { sc ->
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
                        ScoredHit(sc, e.primaryLength, SafetySignSearchHit(s, snippet))
                    }
                })

                // Real-life labels
                val labelScored = ArrayList<ScoredHit<RealLifeLabelSearchHit>>()
                for (doc in RealLifeLabelsRepository.getAllDocuments()) {
                    val matchedLine = doc.lines.firstOrNull { line ->
                        matchFields(qLower, tokens, qChoseong, line.code, line.korean, line.sampleValue, line.english, line.nepali, line.noteEn, line.noteNe)
                    }
                    val docMatched = matchFields(qLower, tokens, qChoseong, doc.id, doc.titleKo, doc.titleEn, doc.titleNe, doc.summaryKo, doc.summaryEn, doc.summaryNe, doc.sampleHeader, doc.category.label, doc.category.koreanLabel)
                    if (matchedLine != null || docMatched) {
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
                        labelScored.add(ScoredHit(if (docMatched) 76 else 52, doc.titleKo.length, RealLifeLabelSearchHit(doc, line, snippet)))
                    }
                }

                // Helplines
                val helplineScored = ArrayList<ScoredHit<HelplineSearchHit>>()
                for (entry in HelplinesRepository.getAllEntries()) {
                    val matchedScript = entry.scripts.firstOrNull { sc ->
                        matchFields(qLower, tokens, qChoseong, sc.situationKo, sc.situationEn, sc.situationNe, sc.scriptKo, sc.scriptRoman, sc.scriptEn, sc.scriptNe)
                    }
                    val entryMatched = matchFields(qLower, tokens, qChoseong, entry.id, entry.number, entry.titleKo, entry.titleEn, entry.titleNe, entry.descKo, entry.descEn, entry.descNe, entry.languages, entry.category.label, entry.category.koreanLabel)
                    if (matchedScript != null || entryMatched) {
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
                        helplineScored.add(ScoredHit(if (entryMatched) 78 else 52, entry.titleKo.length, HelplineSearchHit(entry, script, snippet)))
                    }
                }

                // Verb transformer
                val endingSearchOrder = listOf(
                    VerbEndingType.PRESENT, VerbEndingType.PAST, VerbEndingType.FUTURE, VerbEndingType.WANT,
                    VerbEndingType.PLEASE, VerbEndingType.DONT, VerbEndingType.CAN, VerbEndingType.CANT,
                    VerbEndingType.SHALL_WE, VerbEndingType.BASE
                )
                val vtScored = ArrayList<ScoredHit<VerbTransformerSearchHit>>()
                VerbTransformerRepository.verbs.forEachIndexed { verbIdx, verb ->
                    var matchedPair: Pair<VerbEndingType, VerbFormDisplay>? = null
                    var bestScore = 0
                    for (ending in endingSearchOrder) {
                        val form = verb.formFor(ending)
                        if (matchFields(qLower, tokens, qChoseong, form.fullForm, form.nepali, form.exampleKo, form.exampleNe, form.grammarNoteNe, ending.shortLabelNe, ending.pattern, ending.descNe)) {
                            matchedPair = ending to form
                            bestScore = if (form.fullForm.lowercase().contains(qLower)) 92 else 54
                            break
                        }
                    }
                    if (matchedPair == null && matchFields(qLower, tokens, qChoseong, verb.dictionary, verb.stem, verb.baseMeaningNe, verb.contextObjectKo, verb.contextObjectNe, verb.specialNoteNe)) {
                        matchedPair = VerbEndingType.PRESENT to verb.formFor(VerbEndingType.PRESENT)
                        bestScore = if (verb.dictionary.lowercase() == qLower) 130 else 80
                    }
                    if (matchedPair != null) {
                        val (ending, form) = matchedPair
                        val vis = "${verb.dictionary} ${verb.baseMeaningNe} ${form.fullForm} ${ending.shortLabelNe} ${ending.pattern} ${form.nepali} ${form.exampleKo} ${form.exampleNe}"
                        val snippet = findHiddenMatchSnippet(
                            vis, qLower, tokens,
                            listOf("Note" to form.grammarNoteNe, "Rule" to ending.descNe, "Note" to verb.specialNoteNe, "Context" to "${verb.contextObjectKo} ${verb.contextObjectNe}")
                        )
                        vtScored.add(ScoredHit(bestScore, verb.dictionary.length, VerbTransformerSearchHit(verbIdx, verb, ending, form, snippet)))
                    }
                }

                // Listening conversations
                val chaptersByNumber = chapters.associateBy { it.chapterNumber }
                val listeningScored = ArrayList<ScoredHit<ListeningConversationSearchHit>>()
                val allListening = getListeningMap(appContext)
                for (chNum in allListening.keys.sorted()) {
                    val pageMap = allListening[chNum] ?: continue
                    val bookCh = chaptersByNumber[chNum]
                    val lessonTitle = bookCh?.let { "Lesson $chNum: ${it.koreanTitle}" } ?: "Lesson $chNum"
                    for (spec in ListeningPracticeRepository.pageSpecs) {
                        val lines = pageMap[spec.pageNumber] ?: continue
                        val matchedLine = lines.firstOrNull { matchFields(qLower, tokens, qChoseong, it.speaker, it.korean, it.english) }
                        val metaMatched = matchFields(qLower, tokens, qChoseong, lessonTitle, "Chapter $chNum", spec.koreanLabel, bookCh?.englishTitle.orEmpty(), bookCh?.nepaliTitle.orEmpty())
                        if (matchedLine != null || metaMatched) {
                            val line = matchedLine ?: lines.firstOrNull()
                            val snippet = if (matchedLine == null && metaMatched) {
                                listOfNotNull(bookCh?.englishTitle?.takeIf { it.isNotBlank() }, bookCh?.nepaliTitle?.takeIf { it.isNotBlank() }).joinToString(" • ").takeIf { it.isNotBlank() }
                            } else null
                            listeningScored.add(
                                ScoredHit(
                                    if (metaMatched) 72 else 46,
                                    chNum,
                                    ListeningConversationSearchHit(chNum, spec.pageNumber, lessonTitle, spec.koreanLabel, line, lines.size, snippet)
                                )
                            )
                        }
                    }
                }

                // Voice shadowing
                val shadowScored = ArrayList<ScoredHit<VoiceShadowingSearchHit>>()
                for (e in getShadowingIndex()) {
                    val sc = scoreEntry(e, qLower, tokens, qChoseong)
                    if (sc > 0) {
                        val p = e.item
                        val snippetSource = when {
                            p.korean.lowercase().contains(qLower) -> p.korean
                            p.nepali.lowercase().contains(qLower) -> p.nepali
                            p.english.lowercase().contains(qLower) -> p.english
                            tokens.size > 1 && tokens.any { p.korean.lowercase().contains(it) } -> p.korean
                            tokens.size > 1 && tokens.any { p.nepali.lowercase().contains(it) } -> p.nepali
                            tokens.size > 1 && tokens.any { p.english.lowercase().contains(it) } -> p.english
                            else -> p.korean
                        }
                        shadowScored.add(
                            ScoredHit(
                                sc,
                                e.primaryLength,
                                VoiceShadowingSearchHit(p, extractExactSentence(snippetSource, qLower, tokens, maxChars = 220))
                            )
                        )
                    }
                }

                MediaSafetyBundle(
                    unwrapSorted(earScored), signScored, unwrapSorted(labelScored),
                    unwrapSorted(helplineScored), unwrapSorted(vtScored),
                    unwrapSorted(listeningScored), unwrapSorted(shadowScored)
                )
            }

            val (vocabMatches, vocabSnippets) = vocabJob.await()
            val (grammarMatches, grammarSnippets) = grammarJob.await()
            val extBundle = extWordsJob.await()
            val bookWordMatches = bookWordsJob.await()
            val (pdfHits, pdfCount) = pdfJob.await()
            val (phraseMatches, phraseCount) = phrasesJob.await()
            val refBundle = referenceJob.await()
            val mdBundle = markdownGuidesJob.await()
            val practicalBundle = practicalJob.await()
            val othersBundle = othersJob.await()
            val mediaBundle = mediaAndSafetyJob.await()

            val sourcesScanned = 2 + 2 + 5 + 61 + pdfCount + phraseCount + 5 + 11 + 8 + 11 + 7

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
