package com.example.data

import androidx.compose.runtime.Immutable
import com.example.model.AntonymPair
import com.example.model.EverydayWord
import com.example.model.ExtendedVerb
import com.example.model.GrammarItem
import com.example.model.HomonymGroup
import com.example.model.MultiMeaningWord
import com.example.model.SynonymGroup
import com.example.model.VocabularyWord

/**
 * Strict 7-tier relevance hierarchy for global search ranking across all modules.
 * Every exact match tier strictly outranks partial, multi-word, and fuzzy matches,
 * regardless of which section the result came from.
 */
enum class SearchMatchTier(val priority: Int, val label: String) {
    EXACT_KOREAN(1000, "Exact Korean match"),
    EXACT_ENGLISH(950, "Exact English match"),
    EXACT_NEPALI(900, "Exact Nepali match"),
    EXACT_TOKEN(850, "Exact phrase match"),
    STRONG_PARTIAL(700, "Partial match"),
    MULTI_WORD(500, "Multi-word match"),
    FUZZY(250, "Fuzzy match");

    companion object {
        fun fromBaseScore(baseScore: Int): SearchMatchTier = when {
            baseScore >= 1000 -> EXACT_KOREAN
            baseScore >= 950 -> EXACT_ENGLISH
            baseScore >= 900 -> EXACT_NEPALI
            baseScore >= 840 -> EXACT_TOKEN
            baseScore >= 640 -> STRONG_PARTIAL
            baseScore >= 480 -> MULTI_WORD
            else -> FUZZY
        }
    }
}

/**
 * Content classification distinguishing genuine reference learning materials from
 * practice drills/exercises and dynamically generated content.
 */
enum class SearchContentClass {
    REFERENCE,
    PRACTICE,
    GENERATED
}

/**
 * App-wide global relevance hierarchy used by the unified `All` tab:
 * 1. Exact single-word/reference meaning matches (Korean, English, Nepali)
 * 2. Perfect/exact sentence matches from the Sentence Library
 * 3. Strong partial / exact phrase-token / multi-word reference matches
 * 4. Fuzzy and typo-tolerant reference matches
 * 5. Practice and generated activities (voice shadowing, sentence building, quizzes, ear training, conjugation)
 */
enum class GlobalRankBucket(val priority: Int, val label: String) {
    EXACT_WORD_MEANING(500, "Exact meaning match"),
    EXACT_SENTENCE(400, "Exact sentence match"),
    STRONG_PARTIAL(300, "Partial match"),
    FUZZY(200, "Fuzzy match"),
    PRACTICE_GENERATED(100, "Practice & generated")
}

/**
 * Polymorphic globally-ranked item rendered inside Search tabs.
 * `All` contains EVERY matching result across all searchable categories globally ranked
 * by [globalRankBucket], [matchTier], and match quality [score].
 * `Practice`, `Generated`, and individual category tabs remain independently filterable.
 */
@Immutable
sealed class UnifiedSearchResult {
    abstract val stableKey: String
    abstract val sectionTag: String
    abstract val matchTier: SearchMatchTier
    abstract val score: Int
    abstract val originalOrder: Int
    open val contentClass: SearchContentClass get() = SearchContentClass.REFERENCE

    val globalRankBucket: GlobalRankBucket
        get() = when {
            contentClass == SearchContentClass.PRACTICE || contentClass == SearchContentClass.GENERATED ->
                GlobalRankBucket.PRACTICE_GENERATED
            this is SentenceLibrary && (
                matchTier == SearchMatchTier.EXACT_KOREAN ||
                    matchTier == SearchMatchTier.EXACT_ENGLISH ||
                    matchTier == SearchMatchTier.EXACT_NEPALI
                ) -> GlobalRankBucket.EXACT_SENTENCE
            matchTier == SearchMatchTier.EXACT_KOREAN ||
                matchTier == SearchMatchTier.EXACT_ENGLISH ||
                matchTier == SearchMatchTier.EXACT_NEPALI ->
                GlobalRankBucket.EXACT_WORD_MEANING
            matchTier == SearchMatchTier.EXACT_TOKEN ||
                matchTier == SearchMatchTier.STRONG_PARTIAL ||
                matchTier == SearchMatchTier.MULTI_WORD ->
                GlobalRankBucket.STRONG_PARTIAL
            else -> GlobalRankBucket.FUZZY
        }

    /**
     * Content-type tie-breaker within each [globalRankBucket]:
     * 3 = Single-word / word→meaning lexical datasets (Vocabulary, Basic Meanings, Adverbs, Connectors, etc.)
     * 2 = Grammar patterns, rules, and structured verb references
     * 1 = Longer sentences, dialogues, passages, proverbs, phrases, culture, PDFs, guides, and signs
     */
    val lexicalPriority: Int
        get() = when (this) {
            is Vocab,
            is Everyday,
            is BookWord,
            is BasicMeaning,
            is Adverb,
            is Connector,
            is Counter,
            is ExtVerb,
            is Antonym,
            is Synonym,
            is Homonym,
            is MultiMeaning,
            is Hanja,
            is Loanword,
            is Shortened,
            is Texting,
            is RelatedWord,
            is PronounUsage -> 3

            is Grammar,
            is ConfusingGrammar,
            is Tense,
            is Question,
            is Particle,
            is Negation,
            is Honorific,
            is IndirectSpeech,
            is Nuance,
            is Auxiliary,
            is AddressTerms,
            is PassiveCausative,
            is SpeechLevel,
            is SpacingRule,
            is NounMod,
            is Demonstrative,
            is Irregular,
            is VerbCombination -> 2

            else -> 1
        }

    companion object {
        val GLOBAL_COMPARATOR: Comparator<UnifiedSearchResult> = Comparator { a, b ->
            val bucketCmp = b.globalRankBucket.priority.compareTo(a.globalRankBucket.priority)
            if (bucketCmp != 0) return@Comparator bucketCmp
            val lexCmp = b.lexicalPriority.compareTo(a.lexicalPriority)
            if (lexCmp != 0) return@Comparator lexCmp
            val tierCmp = b.matchTier.priority.compareTo(a.matchTier.priority)
            if (tierCmp != 0) return@Comparator tierCmp
            val scoreCmp = b.score.compareTo(a.score)
            if (scoreCmp != 0) return@Comparator scoreCmp
            a.originalOrder.compareTo(b.originalOrder)
        }
    }

    data class Vocab(
        val word: VocabularyWord,
        val matchSnippet: String?,
        override val stableKey: String,
        override val matchTier: SearchMatchTier,
        override val score: Int,
        override val originalOrder: Int
    ) : UnifiedSearchResult() {
        override val sectionTag: String get() = "vocab"
    }

    data class Grammar(
        val item: GrammarItem,
        val matchSnippet: String?,
        override val stableKey: String,
        override val matchTier: SearchMatchTier,
        override val score: Int,
        override val originalOrder: Int
    ) : UnifiedSearchResult() {
        override val sectionTag: String get() = "grammar"
    }

    data class BookWord(
        val hit: BookWordSearchHit,
        override val stableKey: String,
        override val matchTier: SearchMatchTier,
        override val score: Int,
        override val originalOrder: Int
    ) : UnifiedSearchResult() {
        override val sectionTag: String get() = "book_word"
    }

    data class BookPdf(
        val hit: BookPdfSearchHit,
        override val stableKey: String,
        override val matchTier: SearchMatchTier,
        override val score: Int,
        override val originalOrder: Int
    ) : UnifiedSearchResult() {
        override val sectionTag: String get() = "book_pdf"
    }

    data class Phrase(
        val hit: PhraseSearchHit,
        override val stableKey: String,
        override val matchTier: SearchMatchTier,
        override val score: Int,
        override val originalOrder: Int
    ) : UnifiedSearchResult() {
        override val sectionTag: String get() = "phrase"
    }

    data class Irregular(
        val hit: IrregularSearchHit,
        override val stableKey: String,
        override val matchTier: SearchMatchTier,
        override val score: Int,
        override val originalOrder: Int
    ) : UnifiedSearchResult() {
        override val sectionTag: String get() = "irregular"
    }

    data class Counter(
        val hit: CounterSearchHit,
        override val stableKey: String,
        override val matchTier: SearchMatchTier,
        override val score: Int,
        override val originalOrder: Int
    ) : UnifiedSearchResult() {
        override val sectionTag: String get() = "counter"
    }

    data class Batchim(
        val hit: BatchimSearchHit,
        override val stableKey: String,
        override val matchTier: SearchMatchTier,
        override val score: Int,
        override val originalOrder: Int
    ) : UnifiedSearchResult() {
        override val sectionTag: String get() = "batchim"
    }

    data class Everyday(
        val word: EverydayWord,
        override val stableKey: String,
        override val matchTier: SearchMatchTier,
        override val score: Int,
        override val originalOrder: Int
    ) : UnifiedSearchResult() {
        override val sectionTag: String get() = "everyday"
    }

    data class Antonym(
        val pair: AntonymPair,
        override val stableKey: String,
        override val matchTier: SearchMatchTier,
        override val score: Int,
        override val originalOrder: Int
    ) : UnifiedSearchResult() {
        override val sectionTag: String get() = "antonym"
    }

    data class Synonym(
        val group: SynonymGroup,
        override val stableKey: String,
        override val matchTier: SearchMatchTier,
        override val score: Int,
        override val originalOrder: Int
    ) : UnifiedSearchResult() {
        override val sectionTag: String get() = "synonym"
    }

    data class Homonym(
        val group: HomonymGroup,
        override val stableKey: String,
        override val matchTier: SearchMatchTier,
        override val score: Int,
        override val originalOrder: Int
    ) : UnifiedSearchResult() {
        override val sectionTag: String get() = "homonym"
    }

    data class MultiMeaning(
        val item: MultiMeaningWord,
        override val stableKey: String,
        override val matchTier: SearchMatchTier,
        override val score: Int,
        override val originalOrder: Int
    ) : UnifiedSearchResult() {
        override val sectionTag: String get() = "multi_meaning"
    }

    data class ExtVerb(
        val verb: ExtendedVerb,
        val matchSnippet: String?,
        override val stableKey: String,
        override val matchTier: SearchMatchTier,
        override val score: Int,
        override val originalOrder: Int
    ) : UnifiedSearchResult() {
        override val sectionTag: String get() = "ext_verb"
    }

    data class BasicMeaning(
        val hit: BasicMeaningSearchHit,
        override val stableKey: String,
        override val matchTier: SearchMatchTier,
        override val score: Int,
        override val originalOrder: Int
    ) : UnifiedSearchResult() {
        override val sectionTag: String get() = "basic"
    }

    data class Hangul(
        val hit: HangulSearchHit,
        override val stableKey: String,
        override val matchTier: SearchMatchTier,
        override val score: Int,
        override val originalOrder: Int
    ) : UnifiedSearchResult() {
        override val sectionTag: String get() = "hangul"
    }

    data class ConfusingGrammar(
        val hit: ConfusingGrammarSearchHit,
        override val stableKey: String,
        override val matchTier: SearchMatchTier,
        override val score: Int,
        override val originalOrder: Int
    ) : UnifiedSearchResult() {
        override val sectionTag: String get() = "confusing"
    }

    data class Tense(
        val hit: TenseChapterSearchHit,
        override val stableKey: String,
        override val matchTier: SearchMatchTier,
        override val score: Int,
        override val originalOrder: Int
    ) : UnifiedSearchResult() {
        override val sectionTag: String get() = "tense"
    }

    data class Question(
        val hit: QuestionChapterSearchHit,
        override val stableKey: String,
        override val matchTier: SearchMatchTier,
        override val score: Int,
        override val originalOrder: Int
    ) : UnifiedSearchResult() {
        override val sectionTag: String get() = "question"
    }

    data class Particle(
        val hit: ParticleChapterSearchHit,
        override val stableKey: String,
        override val matchTier: SearchMatchTier,
        override val score: Int,
        override val originalOrder: Int
    ) : UnifiedSearchResult() {
        override val sectionTag: String get() = "particle"
    }

    data class Negation(
        val hit: NegationChapterSearchHit,
        override val stableKey: String,
        override val matchTier: SearchMatchTier,
        override val score: Int,
        override val originalOrder: Int
    ) : UnifiedSearchResult() {
        override val sectionTag: String get() = "negation"
    }

    data class Honorific(
        val hit: HonorificChapterSearchHit,
        override val stableKey: String,
        override val matchTier: SearchMatchTier,
        override val score: Int,
        override val originalOrder: Int
    ) : UnifiedSearchResult() {
        override val sectionTag: String get() = "honorific"
    }

    data class SpokenFillers(
        val hit: SpokenFillersSearchHit,
        override val stableKey: String,
        override val matchTier: SearchMatchTier,
        override val score: Int,
        override val originalOrder: Int
    ) : UnifiedSearchResult() {
        override val sectionTag: String get() = "fillers"
    }

    data class Mimetic(
        val hit: MimeticIdiomsChapterSearchHit,
        override val stableKey: String,
        override val matchTier: SearchMatchTier,
        override val score: Int,
        override val originalOrder: Int
    ) : UnifiedSearchResult() {
        override val sectionTag: String get() = "mimetic"
    }

    data class IndirectSpeech(
        val hit: IndirectSpeechSearchHit,
        override val stableKey: String,
        override val matchTier: SearchMatchTier,
        override val score: Int,
        override val originalOrder: Int
    ) : UnifiedSearchResult() {
        override val sectionTag: String get() = "indirect"
    }

    data class Nuance(
        val hit: NuanceEndingsSearchHit,
        override val stableKey: String,
        override val matchTier: SearchMatchTier,
        override val score: Int,
        override val originalOrder: Int
    ) : UnifiedSearchResult() {
        override val sectionTag: String get() = "nuance"
    }

    data class Auxiliary(
        val hit: AuxiliaryVerbsSearchHit,
        override val stableKey: String,
        override val matchTier: SearchMatchTier,
        override val score: Int,
        override val originalOrder: Int
    ) : UnifiedSearchResult() {
        override val sectionTag: String get() = "auxiliary"
    }

    data class AddressTerms(
        val hit: AddressTermsSearchHit,
        override val stableKey: String,
        override val matchTier: SearchMatchTier,
        override val score: Int,
        override val originalOrder: Int
    ) : UnifiedSearchResult() {
        override val sectionTag: String get() = "address"
    }

    data class PassiveCausative(
        val hit: PassiveCausativeSearchHit,
        override val stableKey: String,
        override val matchTier: SearchMatchTier,
        override val score: Int,
        override val originalOrder: Int
    ) : UnifiedSearchResult() {
        override val sectionTag: String get() = "passive"
    }

    data class Survival(
        val hit: SurvivalGuideSearchHit,
        override val stableKey: String,
        override val matchTier: SearchMatchTier,
        override val score: Int,
        override val originalOrder: Int
    ) : UnifiedSearchResult() {
        override val sectionTag: String get() = "survival"
    }

    data class Texting(
        val hit: TextingShorthandSearchHit,
        override val stableKey: String,
        override val matchTier: SearchMatchTier,
        override val score: Int,
        override val originalOrder: Int
    ) : UnifiedSearchResult() {
        override val sectionTag: String get() = "texting"
    }

    data class Proverb(
        val hit: ProverbSearchHit,
        override val stableKey: String,
        override val matchTier: SearchMatchTier,
        override val score: Int,
        override val originalOrder: Int
    ) : UnifiedSearchResult() {
        override val sectionTag: String get() = "proverb"
    }

    data class Adverb(
        val hit: StudyWordSearchHit,
        override val stableKey: String,
        override val matchTier: SearchMatchTier,
        override val score: Int,
        override val originalOrder: Int
    ) : UnifiedSearchResult() {
        override val sectionTag: String get() = "adverb"
    }

    data class Connector(
        val hit: StudyWordSearchHit,
        override val stableKey: String,
        override val matchTier: SearchMatchTier,
        override val score: Int,
        override val originalOrder: Int
    ) : UnifiedSearchResult() {
        override val sectionTag: String get() = "connector"
    }

    data class SpeechLevel(
        val hit: SpeechLevelSearchHit,
        override val stableKey: String,
        override val matchTier: SearchMatchTier,
        override val score: Int,
        override val originalOrder: Int
    ) : UnifiedSearchResult() {
        override val sectionTag: String get() = "speech_level"
    }

    data class Shortened(
        val hit: ShortenedWordSearchHit,
        override val stableKey: String,
        override val matchTier: SearchMatchTier,
        override val score: Int,
        override val originalOrder: Int
    ) : UnifiedSearchResult() {
        override val sectionTag: String get() = "shortened"
    }

    data class Hanja(
        val hit: HanjaRootSearchHit,
        override val stableKey: String,
        override val matchTier: SearchMatchTier,
        override val score: Int,
        override val originalOrder: Int
    ) : UnifiedSearchResult() {
        override val sectionTag: String get() = "hanja"
    }

    data class SpacingRule(
        val hit: SpacingRuleSearchHit,
        override val stableKey: String,
        override val matchTier: SearchMatchTier,
        override val score: Int,
        override val originalOrder: Int
    ) : UnifiedSearchResult() {
        override val sectionTag: String get() = "spacing"
    }

    data class NounMod(
        val hit: NounModifyingSearchHit,
        override val stableKey: String,
        override val matchTier: SearchMatchTier,
        override val score: Int,
        override val originalOrder: Int
    ) : UnifiedSearchResult() {
        override val sectionTag: String get() = "noun_mod"
    }

    data class Demonstrative(
        val hit: DemonstrativeSearchHit,
        override val stableKey: String,
        override val matchTier: SearchMatchTier,
        override val score: Int,
        override val originalOrder: Int
    ) : UnifiedSearchResult() {
        override val sectionTag: String get() = "demonstrative"
    }

    data class Loanword(
        val hit: LoanwordSearchHit,
        override val stableKey: String,
        override val matchTier: SearchMatchTier,
        override val score: Int,
        override val originalOrder: Int
    ) : UnifiedSearchResult() {
        override val sectionTag: String get() = "loanword"
    }

    data class SentenceBuilding(
        val hit: SentenceBuildingSearchHit,
        override val stableKey: String,
        override val matchTier: SearchMatchTier,
        override val score: Int,
        override val originalOrder: Int
    ) : UnifiedSearchResult() {
        override val sectionTag: String get() = "sentence_building"
        override val contentClass: SearchContentClass get() = SearchContentClass.PRACTICE
    }

    data class Dialogue(
        val hit: DialogueSearchHit,
        override val stableKey: String,
        override val matchTier: SearchMatchTier,
        override val score: Int,
        override val originalOrder: Int
    ) : UnifiedSearchResult() {
        override val sectionTag: String get() = "dialogue"
    }

    data class GrammarQuiz(
        val hit: GrammarQuizSearchHit,
        override val stableKey: String,
        override val matchTier: SearchMatchTier,
        override val score: Int,
        override val originalOrder: Int
    ) : UnifiedSearchResult() {
        override val sectionTag: String get() = "quiz"
        override val contentClass: SearchContentClass get() = SearchContentClass.PRACTICE
    }

    data class EarTraining(
        val hit: EarTrainingSearchHit,
        override val stableKey: String,
        override val matchTier: SearchMatchTier,
        override val score: Int,
        override val originalOrder: Int
    ) : UnifiedSearchResult() {
        override val sectionTag: String get() = "ear"
        override val contentClass: SearchContentClass get() = SearchContentClass.PRACTICE
    }

    data class SafetySign(
        val hit: SafetySignSearchHit,
        override val stableKey: String,
        override val matchTier: SearchMatchTier,
        override val score: Int,
        override val originalOrder: Int
    ) : UnifiedSearchResult() {
        override val sectionTag: String get() = "safety_sign"
    }

    data class RealLifeLabel(
        val hit: RealLifeLabelSearchHit,
        override val stableKey: String,
        override val matchTier: SearchMatchTier,
        override val score: Int,
        override val originalOrder: Int
    ) : UnifiedSearchResult() {
        override val sectionTag: String get() = "real_life_label"
    }

    data class Helpline(
        val hit: HelplineSearchHit,
        override val stableKey: String,
        override val matchTier: SearchMatchTier,
        override val score: Int,
        override val originalOrder: Int
    ) : UnifiedSearchResult() {
        override val sectionTag: String get() = "helpline"
    }

    data class VerbTransformer(
        val hit: VerbTransformerSearchHit,
        override val stableKey: String,
        override val matchTier: SearchMatchTier,
        override val score: Int,
        override val originalOrder: Int
    ) : UnifiedSearchResult() {
        override val sectionTag: String get() = "verb_transformer"
        override val contentClass: SearchContentClass get() = SearchContentClass.GENERATED
    }

    data class PronounUsage(
        val hit: PronounUsageSearchHit,
        override val stableKey: String,
        override val matchTier: SearchMatchTier,
        override val score: Int,
        override val originalOrder: Int
    ) : UnifiedSearchResult() {
        override val sectionTag: String get() = "pronoun"
    }

    data class Listening(
        val hit: ListeningConversationSearchHit,
        override val stableKey: String,
        override val matchTier: SearchMatchTier,
        override val score: Int,
        override val originalOrder: Int
    ) : UnifiedSearchResult() {
        override val sectionTag: String get() = "listening"
    }

    data class VoiceShadowing(
        val hit: VoiceShadowingSearchHit,
        override val stableKey: String,
        override val matchTier: SearchMatchTier,
        override val score: Int,
        override val originalOrder: Int
    ) : UnifiedSearchResult() {
        override val sectionTag: String get() = "voice_shadowing"
        override val contentClass: SearchContentClass get() = SearchContentClass.PRACTICE
    }

    data class CultureInfo(
        val hit: CultureInfoSearchHit,
        override val stableKey: String,
        override val matchTier: SearchMatchTier,
        override val score: Int,
        override val originalOrder: Int
    ) : UnifiedSearchResult() {
        override val sectionTag: String get() = "culture_info"
    }

    data class SentenceLibrary(
        val hit: SentenceLibrarySearchHit,
        override val stableKey: String,
        override val matchTier: SearchMatchTier,
        override val score: Int,
        override val originalOrder: Int
    ) : UnifiedSearchResult() {
        override val sectionTag: String get() = "sentence_lib"
    }

    data class Conversation(
        val hit: ConversationSearchHit,
        override val stableKey: String,
        override val matchTier: SearchMatchTier,
        override val score: Int,
        override val originalOrder: Int
    ) : UnifiedSearchResult() {
        override val sectionTag: String get() = "conversation"
    }

    data class VerbCombination(
        val hit: VerbCombinationSearchHit,
        override val stableKey: String,
        override val matchTier: SearchMatchTier,
        override val score: Int,
        override val originalOrder: Int
    ) : UnifiedSearchResult() {
        override val sectionTag: String get() = "verb_combination"
    }

    data class RelatedWord(
        val hit: RelatedWordSearchHit,
        override val stableKey: String,
        override val matchTier: SearchMatchTier,
        override val score: Int,
        override val originalOrder: Int
    ) : UnifiedSearchResult() {
        override val sectionTag: String get() = "related_word"
    }
}

/**
 * Deterministic punctuation normalization and whole-word/token exact-match evaluators
 * used across in-memory indexes and SQLite persisted docs.
 */
object SearchTextMatcher {

    internal val SEARCH_PUNCT_REGEX = Regex("[()\\[\\]{}<>\"'“”‘’`.,!?;:/\\-_–—~+=*#@&|\\\\·•।॥…]+")
    private const val SEARCH_PUNCT_CHARS = "()[]{}<>\"'“”‘’`.,!?;:/-_–—~+=*#@&|\\·•।॥…"

    fun isSearchPunctChar(ch: Char): Boolean = SEARCH_PUNCT_CHARS.indexOf(ch) >= 0

    private fun isClauseDelimiter(ch: Char): Boolean =
        ch == ',' || ch == ';' || ch == '·' || ch == '•' || ch == '\n'

    private fun isSegmentDelimiter(ch: Char): Boolean =
        ch == ',' || ch == '/' || ch == ';' || ch == '·' || ch == '•' || ch == '\n'

    /**
     * Single-pass zero-regex normalizer: lowercases characters, converts punctuation
     * separators into spaces, and collapses consecutive whitespace.
     */
    private fun normalizeRange(raw: String, start: Int = 0, end: Int = raw.length): String {
        if (start >= end) return ""
        val sb = StringBuilder(end - start)
        var pendingSpace = false
        for (i in start until end) {
            val ch = raw[i]
            if (ch.isWhitespace() || isSearchPunctChar(ch)) {
                if (sb.isNotEmpty()) pendingSpace = true
            } else {
                if (pendingSpace) {
                    sb.append(' ')
                    pendingSpace = false
                }
                sb.append(ch.lowercaseChar())
            }
        }
        return sb.toString()
    }

    /**
     * Normalizes an English query or meaning for exact comparison:
     * lowercases, turns punctuation (slashes, hyphens, quotes, parens, periods, etc.)
     * into spaces, and collapses repeated whitespace.
     */
    fun normalizeEnglish(raw: String): String = normalizeRange(raw)

    /**
     * Normalizes Korean, Nepali, or mixed phrases bidirectionally without breaking
     * Hangul syllables or Devanagari vowel signs/conjuncts:
     * lowercases ASCII, turns punctuation separators (`/`, `,`, `-`, `.`, `।`, parens, etc.)
     * into spaces, and collapses repeated whitespace.
     * Example: `"은/는"` -> `"은 는"`, `"은  는"` -> `"은 는"`.
     */
    fun normalizeGeneral(raw: String): String = normalizeRange(raw)

    /**
     * Normalizes Nepali meaning using both general cleaning and orthographic equivalence folding.
     */
    fun normalizeNepaliMeaning(raw: String): String {
        val gen = normalizeRange(raw)
        if (gen.isEmpty()) return ""
        return FuzzyTextMatcher.normalizeNepaliPreservingLength(gen).ifEmpty { gen }
    }

    private fun normalizeByScript(
        raw: String,
        isEnglish: Boolean,
        isNepali: Boolean,
        start: Int = 0,
        end: Int = raw.length
    ): String = when {
        isEnglish -> normalizeRange(raw, start, end)
        isNepali -> {
            val gen = normalizeRange(raw, start, end)
            if (gen.isEmpty()) "" else FuzzyTextMatcher.normalizeNepaliPreservingLength(gen).ifEmpty { gen }
        }
        else -> normalizeRange(raw, start, end)
    }

    /**
     * Splits a meaning string into normalized segments on common delimiters (`,`, `/`, `;`, `·`, `•`, `\n`).
     * Normalizes both [text] and [queryNorm] identically so queries with or without punctuation
     * match symmetrically (e.g. `"은/는"` <-> `"은 는"`, `"culture,"` <-> `"culture"`,
     * `"art/culture"` <-> `"culture"`).
     */
    fun matchesExactNormalizedSegment(
        text: String,
        queryNorm: String,
        isEnglish: Boolean = false,
        isNepali: Boolean = false
    ): Boolean {
        if (text.isEmpty() || queryNorm.isEmpty()) return false
        val qNorm = normalizeByScript(queryNorm, isEnglish, isNepali)
        if (qNorm.isEmpty()) return false
        val fullNorm = normalizeByScript(text, isEnglish, isNepali)
        if (fullNorm == qNorm) return true
        if (fullNorm.length < qNorm.length) return false

        val len = text.length
        var start = 0
        var hasClauseOrSeg = false
        for (i in 0..len) {
            if (i == len || isSegmentDelimiter(text[i])) {
                if (i < len) hasClauseOrSeg = true
                if (i > start) {
                    val segNorm = normalizeByScript(text, isEnglish, isNepali, start, i)
                    if (segNorm == qNorm) return true
                }
                start = i + 1
            }
        }
        if (!hasClauseOrSeg) return false
        // Also check clause boundaries that retain '/' (e.g. "은/는" inside "은/는, 이/가")
        start = 0
        for (i in 0..len) {
            if (i == len || isClauseDelimiter(text[i])) {
                if (i > start) {
                    val clauseNorm = normalizeByScript(text, isEnglish, isNepali, start, i)
                    if (clauseNorm == qNorm) return true
                }
                start = i + 1
            }
        }
        return false
    }

    /**
     * Returns true when [queryNorm] appears as a complete space/punctuation-delimited word or phrase
     * inside [text], normalizing both sides identically.
     */
    fun matchesWholeWordToken(
        text: String,
        queryNorm: String,
        isEnglish: Boolean = false,
        isNepali: Boolean = false
    ): Boolean {
        if (text.isEmpty() || queryNorm.isEmpty()) return false
        val qNorm = normalizeByScript(queryNorm, isEnglish, isNepali)
        val normText = normalizeByScript(text, isEnglish, isNepali)
        if (qNorm.isEmpty() || normText.isEmpty()) return false
        if (normText == qNorm) return true

        val qLen = qNorm.length
        val tLen = normText.length
        var pos = normText.indexOf(qNorm)
        while (pos >= 0) {
            val beforeOk = pos == 0 || normText[pos - 1] == ' '
            val afterPos = pos + qLen
            val afterOk = afterPos == tLen || normText[afterPos] == ' '
            if (beforeOk && afterOk) return true
            pos = normText.indexOf(qNorm, pos + 1)
        }
        return false
    }
}
