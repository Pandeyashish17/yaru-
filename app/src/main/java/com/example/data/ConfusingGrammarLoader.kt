package com.example.data

import android.content.Context
import com.squareup.moshi.JsonClass
import com.squareup.moshi.Moshi

@JsonClass(generateAdapter = true)
data class ConfusingGrammarExample(
    val korean: String = "",
    val nepali: String = ""
)

@JsonClass(generateAdapter = true)
data class ConfusingGrammarPatternItem(
    val pattern: String = "",
    val meaningNepali: String = "",
    val whenToUseNepali: String = "",
    val examples: List<ConfusingGrammarExample> = emptyList()
)

@JsonClass(generateAdapter = true)
data class ConfusingGrammarCommonMistake(
    val wrongKorean: String = "",
    val rightKorean: String = "",
    val explanationNepali: String = ""
)

@JsonClass(generateAdapter = true)
data class ConfusingGrammarComparison(
    val id: String = "",
    val category: String = "",
    val title: String = "",
    val nepaliSubtitle: String = "",
    val summaryRule: String = "",
    val items: List<ConfusingGrammarPatternItem> = emptyList(),
    val keyDifferences: List<String> = emptyList(),
    val commonMistake: ConfusingGrammarCommonMistake? = null
)

@JsonClass(generateAdapter = true)
internal data class ConfusingGrammarRoot(
    val comparisons: List<ConfusingGrammarComparison> = emptyList()
)

object ConfusingGrammarLoader {

    @Volatile
    private var cachedComparisons: List<ConfusingGrammarComparison>? = null

    private val moshi: Moshi by lazy { Moshi.Builder().build() }
    private val adapter by lazy { moshi.adapter(ConfusingGrammarRoot::class.java) }

    fun loadComparisons(context: Context): List<ConfusingGrammarComparison> {
        cachedComparisons?.let { return it }
        synchronized(this) {
            cachedComparisons?.let { return it }
            val json = context.assets.open("grammar/confusing_grammar.json")
                .bufferedReader(Charsets.UTF_8)
                .use { it.readText() }
            val parsed = parseJson(json)
            cachedComparisons = parsed
            return parsed
        }
    }

    internal fun parseJson(rawJson: String): List<ConfusingGrammarComparison> {
        val root = adapter.fromJson(rawJson) ?: return emptyList()
        return root.comparisons.filter { it.id.isNotBlank() && it.title.isNotBlank() }
    }
}
