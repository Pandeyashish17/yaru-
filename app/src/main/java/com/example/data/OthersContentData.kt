package com.example.data

import android.content.Context
import com.squareup.moshi.JsonClass
import com.squareup.moshi.Moshi

@JsonClass(generateAdapter = true)
data class KoreanNepaliExample(
    val korean: String = "",
    val nepali: String = ""
)

@JsonClass(generateAdapter = true)
data class SpacingPair(
    val wrong: String = "",
    val right: String = "",
    val nepali: String = ""
)

@JsonClass(generateAdapter = true)
data class SpacingRuleEntry(
    val id: String = "",
    val title: String = "",
    val ruleNepali: String = "",
    val pairs: List<SpacingPair> = emptyList(),
    val examples: List<KoreanNepaliExample> = emptyList()
)

@JsonClass(generateAdapter = true)
internal data class SpacingRulesRoot(
    val rules: List<SpacingRuleEntry> = emptyList()
)

@JsonClass(generateAdapter = true)
data class NounModifyingTransform(
    val base: String = "",
    val modified: String = "",
    val nepali: String = ""
)

@JsonClass(generateAdapter = true)
data class NounModifyingPattern(
    val id: String = "",
    val title: String = "",
    val subtitle: String = "",
    val ruleNepali: String = "",
    val transforms: List<NounModifyingTransform> = emptyList(),
    val examples: List<KoreanNepaliExample> = emptyList()
)

@JsonClass(generateAdapter = true)
internal data class NounModifyingRoot(
    val patterns: List<NounModifyingPattern> = emptyList()
)

@JsonClass(generateAdapter = true)
data class DemonstrativeQuestionItem(
    val korean: String = "",
    val nepali: String = "",
    val exampleKorean: String = "",
    val exampleNepali: String = ""
)

@JsonClass(generateAdapter = true)
data class DemonstrativeQuestionGroup(
    val id: String = "",
    val title: String = "",
    val ruleNepali: String = "",
    val items: List<DemonstrativeQuestionItem> = emptyList()
)

@JsonClass(generateAdapter = true)
internal data class DemonstrativesQuestionsRoot(
    val groups: List<DemonstrativeQuestionGroup> = emptyList()
)

@JsonClass(generateAdapter = true)
data class LoanwordItem(
    val korean: String = "",
    val origin: String = "",
    val nepali: String = "",
    val exampleKorean: String = "",
    val exampleNepali: String = ""
)

@JsonClass(generateAdapter = true)
data class LoanwordCategory(
    val id: String = "",
    val title: String = "",
    val items: List<LoanwordItem> = emptyList()
)

@JsonClass(generateAdapter = true)
internal data class LoanwordsRoot(
    val categories: List<LoanwordCategory> = emptyList()
)

@JsonClass(generateAdapter = true)
data class SentenceBuildingExercise(
    val id: String = "",
    val level: String = "Beginner",
    val nepaliPrompt: String = "",
    val hint: String = "",
    val tokens: List<String> = emptyList(),
    val answer: String = ""
)

@JsonClass(generateAdapter = true)
internal data class SentenceBuildingRoot(
    val exercises: List<SentenceBuildingExercise> = emptyList()
)

@JsonClass(generateAdapter = true)
data class DialogueLine(
    val speaker: String = "",
    val korean: String = "",
    val nepali: String = ""
)

@JsonClass(generateAdapter = true)
data class DialogueVocabItem(
    val korean: String = "",
    val nepali: String = ""
)

@JsonClass(generateAdapter = true)
data class ComprehensionQuestion(
    val questionNepali: String = "",
    val options: List<String> = emptyList(),
    val correctIndex: Int = 0
)

@JsonClass(generateAdapter = true)
data class DialoguePassageEntry(
    val id: String = "",
    val type: String = "dialogue",
    val level: String = "Beginner",
    val title: String = "",
    val titleNepali: String = "",
    val lines: List<DialogueLine> = emptyList(),
    val keyVocab: List<DialogueVocabItem> = emptyList(),
    val questions: List<ComprehensionQuestion> = emptyList()
)

@JsonClass(generateAdapter = true)
internal data class DialoguesPassagesRoot(
    val items: List<DialoguePassageEntry> = emptyList()
)

@JsonClass(generateAdapter = true)
data class SpeechLevelItem(
    val label: String = "",
    val form: String = "",
    val situation: String = "",
    val nepali: String = "",
    val exampleKorean: String = "",
    val exampleNepali: String = "",
    val examples: List<KoreanNepaliExample> = emptyList()
)

@JsonClass(generateAdapter = true)
data class SpeechLevelSection(
    val id: String = "",
    val title: String = "",
    val nepaliTitle: String = "",
    val ruleNepali: String = "",
    val items: List<SpeechLevelItem> = emptyList()
)

@JsonClass(generateAdapter = true)
internal data class SpeechLevelsRoot(
    val sections: List<SpeechLevelSection> = emptyList()
)

@JsonClass(generateAdapter = true)
data class ShortenedWordItem(
    val fullForm: String = "",
    val shortForm: String = "",
    val nepali: String = "",
    val exampleKorean: String = "",
    val exampleNepali: String = "",
    val examples: List<KoreanNepaliExample> = emptyList()
)

@JsonClass(generateAdapter = true)
data class ShortenedWordCategory(
    val id: String = "",
    val title: String = "",
    val nepaliTitle: String = "",
    val items: List<ShortenedWordItem> = emptyList()
)

@JsonClass(generateAdapter = true)
internal data class ShortenedWordsRoot(
    val categories: List<ShortenedWordCategory> = emptyList()
)

@JsonClass(generateAdapter = true)
data class HanjaDerivedWord(
    val korean: String = "",
    val nepali: String = ""
)

@JsonClass(generateAdapter = true)
data class HanjaRootEntry(
    val id: String = "",
    val syllable: String = "",
    val hanja: String = "",
    val meaningNepali: String = "",
    val meaningEnglish: String = "",
    val words: List<HanjaDerivedWord> = emptyList()
)

@JsonClass(generateAdapter = true)
internal data class HanjaRootsRoot(
    val roots: List<HanjaRootEntry> = emptyList()
)

@JsonClass(generateAdapter = true)
data class CollocationItem(
    val phrase: String = "",
    val nepali: String = "",
    val english: String = "",
    val exampleKorean: String = "",
    val exampleNepali: String = "",
    val examples: List<KoreanNepaliExample> = emptyList()
)

@JsonClass(generateAdapter = true)
data class CollocationGroup(
    val id: String = "",
    val verb: String = "",
    val nepaliTitle: String = "",
    val items: List<CollocationItem> = emptyList()
)

@JsonClass(generateAdapter = true)
internal data class CollocationsRoot(
    val groups: List<CollocationGroup> = emptyList()
)

object OthersContentLoader {

    private val moshi: Moshi by lazy { Moshi.Builder().build() }

    @Volatile private var cachedSpacing: List<SpacingRuleEntry>? = null
    @Volatile private var cachedNounModifying: List<NounModifyingPattern>? = null
    @Volatile private var cachedDemonstratives: List<DemonstrativeQuestionGroup>? = null
    @Volatile private var cachedLoanwords: List<LoanwordCategory>? = null
    @Volatile private var cachedSentenceBuilding: List<SentenceBuildingExercise>? = null
    @Volatile private var cachedDialoguesPassages: List<DialoguePassageEntry>? = null
    @Volatile private var cachedSpeechLevels: List<SpeechLevelSection>? = null
    @Volatile private var cachedShortenedWords: List<ShortenedWordCategory>? = null
    @Volatile private var cachedHanjaRoots: List<HanjaRootEntry>? = null
    @Volatile private var cachedCollocations: List<CollocationGroup>? = null

    fun loadSpacingRules(context: Context): List<SpacingRuleEntry> {
        cachedSpacing?.let { return it }
        synchronized(this) {
            cachedSpacing?.let { return it }
            val json = readAsset(context, "grammar/spacing_rules.json")
            return parseSpacingRules(json).also { cachedSpacing = it }
        }
    }

    fun loadNounModifying(context: Context): List<NounModifyingPattern> {
        cachedNounModifying?.let { return it }
        synchronized(this) {
            cachedNounModifying?.let { return it }
            val json = readAsset(context, "grammar/noun_modifying.json")
            return parseNounModifying(json).also { cachedNounModifying = it }
        }
    }

    fun loadDemonstrativesQuestions(context: Context): List<DemonstrativeQuestionGroup> {
        cachedDemonstratives?.let { return it }
        synchronized(this) {
            cachedDemonstratives?.let { return it }
            val json = readAsset(context, "grammar/demonstratives_questions.json")
            return parseDemonstrativesQuestions(json).also { cachedDemonstratives = it }
        }
    }

    fun loadLoanwords(context: Context): List<LoanwordCategory> {
        cachedLoanwords?.let { return it }
        synchronized(this) {
            cachedLoanwords?.let { return it }
            val json = readAsset(context, "grammar/loanwords_konglish.json")
            return parseLoanwords(json).also { cachedLoanwords = it }
        }
    }

    fun loadSentenceBuilding(context: Context): List<SentenceBuildingExercise> {
        cachedSentenceBuilding?.let { return it }
        synchronized(this) {
            cachedSentenceBuilding?.let { return it }
            val json = readAsset(context, "grammar/sentence_building.json")
            val baseExercises = parseSentenceBuilding(json)
            val generated = buildGrammarExampleExercises(context, baseExercises)
            return (baseExercises + generated).also { cachedSentenceBuilding = it }
        }
    }

    private fun buildGrammarExampleExercises(
        context: Context,
        baseExercises: List<SentenceBuildingExercise>
    ): List<SentenceBuildingExercise> {
        val allGrammar = GrammarAssetDataLoader.loadAllGrammarData(context)
        if (allGrammar.isEmpty()) return emptyList()

        val seenAnswers = HashSet<String>(baseExercises.size + allGrammar.size * 8)
        for (ex in baseExercises) {
            seenAnswers.add(ex.answer.trim().replace(Regex("\\s+"), " ").trimEnd('.', '?', '!', ' '))
        }

        val nounItems = allGrammar.filter { it.category.contains("Noun", ignoreCase = true) }
        val verbItems = allGrammar.filter { !it.category.contains("Noun", ignoreCase = true) }
        val interleavedItems = buildList(allGrammar.size) {
            val maxPairs = maxOf(nounItems.size, verbItems.size)
            for (i in 0 until maxPairs) {
                if (i < nounItems.size) add(nounItems[i])
                if (i < verbItems.size) add(verbItems[i])
            }
        }

        val maxExamplesPerItem = interleavedItems.maxOfOrNull { it.examples.size } ?: 0
        val result = ArrayList<SentenceBuildingExercise>(allGrammar.size * 6)

        for (exIdx in 0 until maxExamplesPerItem) {
            for (item in interleavedItems) {
                val ex = item.examples.getOrNull(exIdx) ?: continue
                val cleanKorean = ex.korean.trim().replace(Regex("\\s+"), " ")
                val cleanNepali = ex.nepali.trim().replace(Regex("\\s+"), " ")
                if (cleanKorean.isEmpty() || cleanNepali.isEmpty()) continue

                val body = cleanKorean.trimEnd('.', '?', '!', ' ').trim()
                if (body.isEmpty() || !seenAnswers.add(body)) continue

                val tokens = body.split(' ').filter { it.isNotBlank() }
                if (tokens.size < 2) continue

                val level = when {
                    tokens.size <= 3 -> "Beginner"
                    tokens.size == 4 -> "Elementary"
                    else -> "Intermediate"
                }
                val meaningHint = item.primaryNepaliMeaning
                    .ifBlank { item.primaryEnglishMeaning }
                    .trim()
                val hint = if (meaningHint.isNotBlank()) {
                    "व्याकरण: ${item.koreanWord} ($meaningHint)"
                } else {
                    "व्याकरण: ${item.koreanWord}"
                }

                result.add(
                    SentenceBuildingExercise(
                        id = "sb_gram_${item.id}_$exIdx",
                        level = level,
                        nepaliPrompt = cleanNepali,
                        hint = hint,
                        tokens = tokens,
                        answer = cleanKorean
                    )
                )
            }
        }
        return result
    }

    fun loadDialoguesPassages(context: Context): List<DialoguePassageEntry> {
        cachedDialoguesPassages?.let { return it }
        synchronized(this) {
            cachedDialoguesPassages?.let { return it }
            val json = readAsset(context, "grammar/dialogues_passages.json")
            return parseDialoguesPassages(json).also { cachedDialoguesPassages = it }
        }
    }

    fun loadSpeechLevels(context: Context): List<SpeechLevelSection> {
        cachedSpeechLevels?.let { return it }
        synchronized(this) {
            cachedSpeechLevels?.let { return it }
            val json = readAsset(context, "grammar/speech_levels.json")
            return parseSpeechLevels(json).also { cachedSpeechLevels = it }
        }
    }

    fun loadShortenedWords(context: Context): List<ShortenedWordCategory> {
        cachedShortenedWords?.let { return it }
        synchronized(this) {
            cachedShortenedWords?.let { return it }
            val json = readAsset(context, "grammar/shortened_words.json")
            return parseShortenedWords(json).also { cachedShortenedWords = it }
        }
    }

    fun loadHanjaRoots(context: Context): List<HanjaRootEntry> {
        cachedHanjaRoots?.let { return it }
        synchronized(this) {
            cachedHanjaRoots?.let { return it }
            val json = readAsset(context, "grammar/hanja_roots.json")
            return parseHanjaRoots(json).also { cachedHanjaRoots = it }
        }
    }

    fun loadCollocations(context: Context): List<CollocationGroup> {
        cachedCollocations?.let { return it }
        synchronized(this) {
            cachedCollocations?.let { return it }
            val json = readAsset(context, "grammar/collocations.json")
            return parseCollocations(json).also { cachedCollocations = it }
        }
    }

    private fun readAsset(context: Context, path: String): String {
        return context.assets.open(path).bufferedReader(Charsets.UTF_8).use { it.readText() }
    }

    internal fun parseSpacingRules(rawJson: String): List<SpacingRuleEntry> {
        return moshi.adapter(SpacingRulesRoot::class.java).fromJson(rawJson)?.rules
            ?.filter { it.id.isNotBlank() && it.title.isNotBlank() } ?: emptyList()
    }

    internal fun parseNounModifying(rawJson: String): List<NounModifyingPattern> {
        return moshi.adapter(NounModifyingRoot::class.java).fromJson(rawJson)?.patterns
            ?.filter { it.id.isNotBlank() && it.title.isNotBlank() } ?: emptyList()
    }

    internal fun parseDemonstrativesQuestions(rawJson: String): List<DemonstrativeQuestionGroup> {
        return moshi.adapter(DemonstrativesQuestionsRoot::class.java).fromJson(rawJson)?.groups
            ?.filter { it.id.isNotBlank() && it.title.isNotBlank() } ?: emptyList()
    }

    internal fun parseLoanwords(rawJson: String): List<LoanwordCategory> {
        return moshi.adapter(LoanwordsRoot::class.java).fromJson(rawJson)?.categories
            ?.filter { it.id.isNotBlank() && it.title.isNotBlank() } ?: emptyList()
    }

    internal fun parseSentenceBuilding(rawJson: String): List<SentenceBuildingExercise> {
        return moshi.adapter(SentenceBuildingRoot::class.java).fromJson(rawJson)?.exercises
            ?.filter { it.id.isNotBlank() && it.tokens.isNotEmpty() && it.answer.isNotBlank() } ?: emptyList()
    }

    internal fun parseDialoguesPassages(rawJson: String): List<DialoguePassageEntry> {
        return moshi.adapter(DialoguesPassagesRoot::class.java).fromJson(rawJson)?.items
            ?.filter { it.id.isNotBlank() && it.title.isNotBlank() } ?: emptyList()
    }

    internal fun parseSpeechLevels(rawJson: String): List<SpeechLevelSection> {
        return moshi.adapter(SpeechLevelsRoot::class.java).fromJson(rawJson)?.sections
            ?.filter { it.id.isNotBlank() && it.title.isNotBlank() } ?: emptyList()
    }

    internal fun parseShortenedWords(rawJson: String): List<ShortenedWordCategory> {
        return moshi.adapter(ShortenedWordsRoot::class.java).fromJson(rawJson)?.categories
            ?.filter { it.id.isNotBlank() && it.title.isNotBlank() } ?: emptyList()
    }

    internal fun parseHanjaRoots(rawJson: String): List<HanjaRootEntry> {
        return moshi.adapter(HanjaRootsRoot::class.java).fromJson(rawJson)?.roots
            ?.filter { it.id.isNotBlank() && it.syllable.isNotBlank() } ?: emptyList()
    }

    internal fun parseCollocations(rawJson: String): List<CollocationGroup> {
        return moshi.adapter(CollocationsRoot::class.java).fromJson(rawJson)?.groups
            ?.filter { it.id.isNotBlank() && it.verb.isNotBlank() } ?: emptyList()
    }
}
