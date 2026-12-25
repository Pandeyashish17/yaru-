package com.example.data

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray

data class SentenceLibraryEntry(
    val id: String,
    val level: String = "",
    val korean: String,
    val english: String,
    val nepali: String,
    val markdown: String,
    val category: String = "",
    val topic: String = "",
    val grammar: String = ""
)

/**
 * Offline-first repository for the pre-written Korean Sentence Library
 * stored in the unified single JSON asset: assets/sentence_library.json.
 */
object SentenceLibraryRepository {
    private const val ASSET_FILE = "sentence_library.json"

    @Volatile
    private var cachedEntries: List<SentenceLibraryEntry>? = null

    private val entryById = HashMap<String, SentenceLibraryEntry>(2048)

    suspend fun loadAll(context: Context): List<SentenceLibraryEntry> = withContext(Dispatchers.IO) {
        cachedEntries?.let { return@withContext it }
        val parsed = try {
            val raw = context.assets.open(ASSET_FILE).bufferedReader().use { it.readText() }
            parseJson(raw)
        } catch (_: Exception) {
            emptyList()
        }
        synchronized(this@SentenceLibraryRepository) {
            cachedEntries?.let { return@withContext it }
            if (parsed.isNotEmpty()) {
                entryById.clear()
                parsed.forEach { entryById[it.id] = it }
                cachedEntries = parsed
            }
        }
        parsed
    }

    suspend fun findById(context: Context, id: String): SentenceLibraryEntry? =
        withContext(Dispatchers.IO) {
            synchronized(this@SentenceLibraryRepository) {
                entryById[id]?.let { return@withContext it }
            }
            loadAll(context)
            synchronized(this@SentenceLibraryRepository) {
                entryById[id]
            }
        }

    fun searchInList(entries: List<SentenceLibraryEntry>, query: String): List<SentenceLibraryEntry> {
        val q = query.trim().lowercase()
        if (q.isEmpty()) return entries
        return entries.filter { item ->
            item.korean.lowercase().contains(q) ||
                item.nepali.lowercase().contains(q) ||
                item.english.lowercase().contains(q) ||
                item.level.lowercase().contains(q) ||
                item.grammar.lowercase().contains(q) ||
                item.topic.lowercase().contains(q)
        }
    }

    fun parseJson(rawJson: String): List<SentenceLibraryEntry> {
        val arr = JSONArray(rawJson)
        val out = ArrayList<SentenceLibraryEntry>(arr.length())
        for (i in 0 until arr.length()) {
            val o = arr.optJSONObject(i) ?: continue
            val id = o.optString("id").trim()
            val ko = o.optString("korean").trim()
            if (id.isEmpty() || ko.isEmpty()) continue
            out.add(
                SentenceLibraryEntry(
                    id = id,
                    level = o.optString("level").trim(),
                    korean = ko,
                    english = o.optString("english").trim(),
                    nepali = o.optString("nepali").trim(),
                    markdown = o.optString("markdown").trim(),
                    category = o.optString("category").trim(),
                    topic = o.optString("topic").trim(),
                    grammar = o.optString("grammar").trim()
                )
            )
        }
        return out
    }
}
