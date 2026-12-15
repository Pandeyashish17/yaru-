package com.example.data

import android.content.Context
import com.squareup.moshi.JsonClass
import com.squareup.moshi.Moshi

@JsonClass(generateAdapter = true)
data class StudyWordExample(
    val korean: String = "",
    val nepali: String = ""
)

@JsonClass(generateAdapter = true)
data class StudyWordEntry(
    val id: String = "",
    val korean: String = "",
    val nepaliMeaning: String = "",
    val explanationNepali: String = "",
    val examples: List<StudyWordExample> = emptyList()
)

@JsonClass(generateAdapter = true)
internal data class StudyWordListRoot(
    val items: List<StudyWordEntry> = emptyList()
)

object WordStudyLoader {

    @Volatile
    private var cachedAdverbs: List<StudyWordEntry>? = null

    @Volatile
    private var cachedConnectors: List<StudyWordEntry>? = null

    private val moshi: Moshi by lazy { Moshi.Builder().build() }
    private val adapter by lazy { moshi.adapter(StudyWordListRoot::class.java) }

    fun loadAdverbs(context: Context): List<StudyWordEntry> {
        cachedAdverbs?.let { return it }
        synchronized(this) {
            cachedAdverbs?.let { return it }
            val json = context.assets.open("grammar/adverbs.json")
                .bufferedReader(Charsets.UTF_8)
                .use { it.readText() }
            val parsed = parseJson(json)
            cachedAdverbs = parsed
            return parsed
        }
    }

    fun loadConnectors(context: Context): List<StudyWordEntry> {
        cachedConnectors?.let { return it }
        synchronized(this) {
            cachedConnectors?.let { return it }
            val json = context.assets.open("grammar/connectors.json")
                .bufferedReader(Charsets.UTF_8)
                .use { it.readText() }
            val parsed = parseJson(json)
            cachedConnectors = parsed
            return parsed
        }
    }

    internal fun parseJson(rawJson: String): List<StudyWordEntry> {
        val root = adapter.fromJson(rawJson) ?: return emptyList()
        return root.items.filter { it.id.isNotBlank() && it.korean.isNotBlank() }
    }
}
