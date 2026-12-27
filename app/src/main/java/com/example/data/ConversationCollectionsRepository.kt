package com.example.data

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader

data class ConversationExchange(
    val speaker: String,
    val roleNepali: String,
    val speechLevelTag: String,
    val korean: String,
    val english: String,
    val nepali: String
)

data class ConversationVocabularyItem(
    val korean: String,
    val english: String,
    val nepali: String,
    val note: String = ""
)

data class ConversationGrammarNote(
    val pattern: String,
    val speechLevelTag: String,
    val meaningNepali: String,
    val meaningEnglish: String,
    val explanationNepali: String,
    val exampleKorean: String,
    val exampleNepali: String
)

data class ConversationCollectionEntry(
    val id: String,
    val situationNumber: Int,
    val situationCategory: String,
    val titleKorean: String,
    val titleEnglish: String,
    val titleNepali: String,
    val speechLevel: String,
    val level: String,
    val contextNoteEnglish: String,
    val contextNoteNepali: String,
    val exchanges: List<ConversationExchange>,
    val vocabulary: List<ConversationVocabularyItem>,
    val grammarNotes: List<ConversationGrammarNote>
) {
    internal val searchLower: String by lazy(LazyThreadSafetyMode.NONE) {
        buildString {
            append(titleKorean.lowercase()).append('\n')
            append(titleEnglish.lowercase()).append('\n')
            append(titleNepali.lowercase()).append('\n')
            append(situationCategory.lowercase()).append('\n')
            append(speechLevel.lowercase()).append('\n')
            append(level.lowercase()).append('\n')
            append(contextNoteEnglish.lowercase()).append('\n')
            append(contextNoteNepali.lowercase()).append('\n')
            for (ex in exchanges) {
                append(ex.korean.lowercase()).append('\n')
                append(ex.english.lowercase()).append('\n')
                append(ex.nepali.lowercase()).append('\n')
            }
            for (v in vocabulary) {
                append(v.korean.lowercase()).append('\n')
                append(v.english.lowercase()).append('\n')
                append(v.nepali.lowercase()).append('\n')
            }
            for (g in grammarNotes) {
                append(g.pattern.lowercase()).append('\n')
                append(g.meaningNepali.lowercase()).append('\n')
                append(g.meaningEnglish.lowercase()).append('\n')
            }
        }
    }
}

/**
 * Offline-first repository for multi-turn Korean Conversation Collections stored in
 * `assets/conversation_collections.json`.
 */
object ConversationCollectionsRepository {
    private const val ASSET_FILE = "conversation_collections.json"

    val speechLevelOptions: List<String> = listOf(
        "All",
        "Formal (합쇼체)",
        "Polite (해요체)",
        "Casual (반말)",
        "Workplace"
    )

    @Volatile
    private var cachedEntries: List<ConversationCollectionEntry>? = null
    private val loadLock = Any()

    suspend fun loadAll(context: Context): List<ConversationCollectionEntry> {
        cachedEntries?.let { return it }
        return withContext(Dispatchers.IO) {
            cachedEntries?.let { return@withContext it }
            val appCtx = context.applicationContext
            val parsed = try {
                val raw = appCtx.assets.open(ASSET_FILE).use { stream ->
                    BufferedReader(InputStreamReader(stream, Charsets.UTF_8), 32 * 1024).use { it.readText() }
                }
                parseJson(raw)
            } catch (_: Exception) {
                emptyList()
            }
            synchronized(loadLock) {
                cachedEntries?.let { return@withContext it }
                if (parsed.isNotEmpty()) {
                    cachedEntries = parsed
                }
            }
            parsed
        }
    }

    suspend fun findById(context: Context, id: String): ConversationCollectionEntry? {
        if (id.isBlank()) return null
        return loadAll(context).firstOrNull { it.id == id }
    }

    fun filterEntries(
        entries: List<ConversationCollectionEntry>,
        speechLevelFilter: String,
        query: String
    ): List<ConversationCollectionEntry> {
        val q = query.trim().lowercase()
        val levelFiltered = if (speechLevelFilter == "All" || speechLevelFilter.isBlank()) {
            entries
        } else {
            entries.filter {
                it.speechLevel.equals(speechLevelFilter, ignoreCase = true) ||
                    it.exchanges.any { ex ->
                        when (speechLevelFilter) {
                            "Formal (합쇼체)" -> ex.speechLevelTag.contains("합쇼체")
                            "Polite (해요체)" -> ex.speechLevelTag.contains("해요체")
                            "Casual (반말)" -> ex.speechLevelTag.contains("반말")
                            "Workplace" -> ex.speechLevelTag.contains("Workplace", ignoreCase = true)
                            else -> false
                        }
                    }
            }
        }
        if (q.isEmpty()) return levelFiltered
        return levelFiltered.filter { it.searchLower.contains(q) }
    }

    fun parseJson(rawJson: String): List<ConversationCollectionEntry> {
        return try {
            val arr = JSONArray(rawJson)
            val out = ArrayList<ConversationCollectionEntry>(arr.length())
            for (i in 0 until arr.length()) {
                val obj = arr.optJSONObject(i) ?: continue
                val entry = parseEntry(obj) ?: continue
                out.add(entry)
            }
            out
        } catch (_: Exception) {
            emptyList()
        }
    }

    fun clearMemoryCacheForTest() {
        synchronized(loadLock) {
            cachedEntries = null
        }
    }

    private fun parseEntry(obj: JSONObject): ConversationCollectionEntry? {
        val id = obj.optString("id", "").trim()
        val titleKo = obj.optString("titleKorean", "").trim()
        if (id.isEmpty() || titleKo.isEmpty()) return null

        val exchangesArr = obj.optJSONArray("exchanges")
        val exchanges = mutableListOf<ConversationExchange>()
        if (exchangesArr != null) {
            for (i in 0 until exchangesArr.length()) {
                val e = exchangesArr.optJSONObject(i) ?: continue
                val ko = e.optString("korean", "").trim()
                if (ko.isEmpty()) continue
                exchanges.add(
                    ConversationExchange(
                        speaker = e.optString("speaker", "").trim(),
                        roleNepali = e.optString("roleNepali", "").trim(),
                        speechLevelTag = e.optString("speechLevelTag", "").trim(),
                        korean = ko,
                        english = e.optString("english", "").trim(),
                        nepali = e.optString("nepali", "").trim()
                    )
                )
            }
        }

        val vocabArr = obj.optJSONArray("vocabulary")
        val vocabulary = mutableListOf<ConversationVocabularyItem>()
        if (vocabArr != null) {
            for (i in 0 until vocabArr.length()) {
                val v = vocabArr.optJSONObject(i) ?: continue
                val ko = v.optString("korean", "").trim()
                if (ko.isEmpty()) continue
                vocabulary.add(
                    ConversationVocabularyItem(
                        korean = ko,
                        english = v.optString("english", "").trim(),
                        nepali = v.optString("nepali", "").trim(),
                        note = v.optString("note", "").trim()
                    )
                )
            }
        }

        val gramArr = obj.optJSONArray("grammarNotes")
        val grammarNotes = mutableListOf<ConversationGrammarNote>()
        if (gramArr != null) {
            for (i in 0 until gramArr.length()) {
                val g = gramArr.optJSONObject(i) ?: continue
                val pattern = g.optString("pattern", "").trim()
                if (pattern.isEmpty()) continue
                grammarNotes.add(
                    ConversationGrammarNote(
                        pattern = pattern,
                        speechLevelTag = g.optString("speechLevelTag", "").trim(),
                        meaningNepali = g.optString("meaningNepali", "").trim(),
                        meaningEnglish = g.optString("meaningEnglish", "").trim(),
                        explanationNepali = g.optString("explanationNepali", "").trim(),
                        exampleKorean = g.optString("exampleKorean", "").trim(),
                        exampleNepali = g.optString("exampleNepali", "").trim()
                    )
                )
            }
        }

        return ConversationCollectionEntry(
            id = id,
            situationNumber = obj.optInt("situationNumber", 0),
            situationCategory = obj.optString("situationCategory", "").trim(),
            titleKorean = titleKo,
            titleEnglish = obj.optString("titleEnglish", "").trim(),
            titleNepali = obj.optString("titleNepali", "").trim(),
            speechLevel = obj.optString("speechLevel", "").trim(),
            level = obj.optString("level", "").trim(),
            contextNoteEnglish = obj.optString("contextNoteEnglish", "").trim(),
            contextNoteNepali = obj.optString("contextNoteNepali", "").trim(),
            exchanges = exchanges,
            vocabulary = vocabulary,
            grammarNotes = grammarNotes
        )
    }
}
