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

object OthersContentLoader {

    private val moshi: Moshi by lazy { Moshi.Builder().build() }

    @Volatile private var cachedSpacing: List<SpacingRuleEntry>? = null
    @Volatile private var cachedNounModifying: List<NounModifyingPattern>? = null
    @Volatile private var cachedDemonstratives: List<DemonstrativeQuestionGroup>? = null
    @Volatile private var cachedLoanwords: List<LoanwordCategory>? = null
    @Volatile private var cachedSentenceBuilding: List<SentenceBuildingExercise>? = null
    @Volatile private var cachedDialoguesPassages: List<DialoguePassageEntry>? = null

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
            return parseSentenceBuilding(json).also { cachedSentenceBuilding = it }
        }
    }

    fun loadDialoguesPassages(context: Context): List<DialoguePassageEntry> {
        cachedDialoguesPassages?.let { return it }
        synchronized(this) {
            cachedDialoguesPassages?.let { return it }
            val json = readAsset(context, "grammar/dialogues_passages.json")
            return parseDialoguesPassages(json).also { cachedDialoguesPassages = it }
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
}
