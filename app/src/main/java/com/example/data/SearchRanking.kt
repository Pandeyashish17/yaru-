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
 * Polymorphic globally-ranked item rendered directly inside Search's unified "All" tab.
 */
@Immutable
sealed class UnifiedSearchResult {
    abstract val stableKey: String
    abstract val sectionTag: String
    abstract val matchTier: SearchMatchTier
    abstract val score: Int
    abstract val originalOrder: Int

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

    data class Collocation(
        val hit: CollocationSearchHit,
        override val stableKey: String,
        override val matchTier: SearchMatchTier,
        override val score: Int,
        override val originalOrder: Int
    ) : UnifiedSearchResult() {
        override val sectionTag: String get() = "collocation"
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
    }

    data class EarTraining(
        val hit: EarTrainingSearchHit,
        override val stableKey: String,
        override val matchTier: SearchMatchTier,
        override val score: Int,
        override val originalOrder: Int
    ) : UnifiedSearchResult() {
        override val sectionTag: String get() = "ear"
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
}

/**
 * Deterministic punctuation normalization and whole-word/token exact-match evaluators
 * used across in-memory indexes and SQLite persisted docs.
 */
object SearchTextMatcher {

    private val MULTI_SPACE_REGEX = Regex("\\s+")
    private val SEGMENT_SPLIT_REGEX = Regex("[,/;·•\\n]+")
    private val ENGLISH_PUNCT_REGEX = Regex("[()\\[\\]{}<>\"'“”‘’`.,!?:;\\-_~+=*#@&|\\\\]+")
    private val GENERAL_EDGE_PUNCT_REGEX = Regex("^[()\\[\\]{}<>\"'“”‘’`.,!?:;\\-_~+=*#@।|\\\\\\s]+|[()\\[\\]{}<>\"'“”‘’`.,!?:;\\-_~+=*#@।|\\\\\\s]+$")

    /**
     * Normalizes an English query or meaning for exact comparison:
     * lowercases, turns punctuation (quotes, parens, periods, etc.) into spaces, collapses whitespace.
     * Example: `"(culture)."` -> `"culture"`, `"Culture"` -> `"culture"`.
     */
    fun normalizeEnglish(raw: String): String {
        if (raw.isBlank()) return ""
        val noPunct = ENGLISH_PUNCT_REGEX.replace(raw.lowercase(), " ")
        return MULTI_SPACE_REGEX.replace(noPunct, " ").trim()
    }

    /**
     * Normalizes Korean or Nepali phrases cleanly without breaking Hangul or Devanagari syllables:
     * trims, collapses repeated whitespace, lowercases ASCII, and strips surrounding punctuation.
     */
    fun normalizeGeneral(raw: String): String {
        if (raw.isBlank()) return ""
        val collapsed = MULTI_SPACE_REGEX.replace(raw.lowercase().trim(), " ")
        return GENERAL_EDGE_PUNCT_REGEX.replace(collapsed, "").trim()
    }

    /**
     * Normalizes Nepali meaning using both general cleaning and orthographic equivalence folding.
     */
    fun normalizeNepaliMeaning(raw: String): String {
        val gen = normalizeGeneral(raw)
        if (gen.isEmpty()) return ""
        return FuzzyTextMatcher.normalizeNepaliPreservingLength(gen).ifEmpty { gen }
    }

    /**
     * Splits a meaning string into normalized segments on common delimiters (`,`, `/`, `;`, `·`, `•`, `\n`).
     * Returns true if ANY normalized segment equals [queryNorm].
     */
    fun matchesExactNormalizedSegment(
        text: String,
        queryNorm: String,
        isEnglish: Boolean = false,
        isNepali: Boolean = false
    ): Boolean {
        if (text.isBlank() || queryNorm.isEmpty()) return false
        val wholeNorm = when {
            isEnglish -> normalizeEnglish(text)
            isNepali -> normalizeNepaliMeaning(text)
            else -> normalizeGeneral(text)
        }
        if (wholeNorm == queryNorm) return true
        val segments = text.split(SEGMENT_SPLIT_REGEX)
        for (i in segments.indices) {
            val segNorm = when {
                isEnglish -> normalizeEnglish(segments[i])
                isNepali -> normalizeNepaliMeaning(segments[i])
                else -> normalizeGeneral(segments[i])
            }
            if (segNorm == queryNorm) return true
        }
        return false
    }

    /**
     * Returns true when [queryNorm] appears as a complete space/punctuation-delimited word or phrase
     * inside [text].
     *
     * Examples with `queryNorm = "culture"`:
     * - `"traditional culture"` -> `true` (`EXACT_TOKEN`)
     * - `"Korean culture & lifestyle"` -> `true` (`EXACT_TOKEN`)
     * - `"agriculture"` -> `false` (substring only -> `STRONG_PARTIAL`)
     * - `"aquaculture industry"` -> `false` (substring only -> `STRONG_PARTIAL`)
     */
    fun matchesWholeWordToken(
        text: String,
        queryNorm: String,
        isEnglish: Boolean = false,
        isNepali: Boolean = false
    ): Boolean {
        if (text.isBlank() || queryNorm.isEmpty()) return false
        val normText = when {
            isEnglish -> normalizeEnglish(text)
            isNepali -> normalizeNepaliMeaning(text)
            else -> normalizeGeneral(ENGLISH_PUNCT_REGEX.replace(text, " "))
        }
        if (normText.isEmpty()) return false
        if (normText == queryNorm) return true

        val idx = normText.indexOf(queryNorm)
        var pos = idx
        val qLen = queryNorm.length
        val tLen = normText.length
        while (pos >= 0) {
            val beforeOk = pos == 0 || normText[pos - 1] == ' '
            val afterPos = pos + qLen
            val afterOk = afterPos == tLen || normText[afterPos] == ' '
            if (beforeOk && afterOk) return true
            pos = normText.indexOf(queryNorm, pos + 1)
        }
        return false
    }
}
