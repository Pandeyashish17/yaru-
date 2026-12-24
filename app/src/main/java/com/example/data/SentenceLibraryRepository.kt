package com.example.data

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject

data class SentenceBatchInfo(
    val id: String,
    val title: String,
    val nepaliTitle: String,
    val file: String,
    val count: Int
)

data class SentenceLibraryEntry(
    val id: String,
    val category: String,
    val topic: String,
    val korean: String,
    val nepali: String,
    val english: String,
    val grammar: String,
    val markdown: String,
    val level: String = ""
)

/**
 * Offline-first repository for the pre-written Korean Sentence Library
 * stored in organized JSON batches under assets/sentence_library/.
 */
object SentenceLibraryRepository {
    private const val DIR = "sentence_library"

    @Volatile
    private var cachedBatches: List<SentenceBatchInfo>? = null

    @Volatile
    private var cachedTotalCount: Int = 0

    private val batchCache = LinkedHashMap<String, List<SentenceLibraryEntry>>()
    private val entryById = HashMap<String, SentenceLibraryEntry>()

    @Synchronized
    fun getBatches(context: Context): List<SentenceBatchInfo> {
        cachedBatches?.let { return it }
        return try {
            val raw = context.assets.open("$DIR/index.json").bufferedReader().use { it.readText() }
            val obj = JSONObject(raw)
            cachedTotalCount = obj.optInt("total", 0)
            val arr = obj.optJSONArray("batches") ?: JSONArray()
            val list = buildList {
                for (i in 0 until arr.length()) {
                    val b = arr.optJSONObject(i) ?: continue
                    val file = b.optString("file").trim()
                    if (file.isEmpty()) continue
                    add(
                        SentenceBatchInfo(
                            id = b.optString("id"),
                            title = b.optString("title"),
                            nepaliTitle = b.optString("nepaliTitle"),
                            file = file,
                            count = b.optInt("count", 0)
                        )
                    )
                }
            }
            cachedBatches = list
            list
        } catch (_: Exception) {
            emptyList()
        }
    }

    fun getTotalCount(context: Context): Int {
        getBatches(context)
        return cachedTotalCount
    }

    suspend fun loadBatch(context: Context, batchFile: String): List<SentenceLibraryEntry> =
        withContext(Dispatchers.IO) {
            synchronized(this@SentenceLibraryRepository) {
                batchCache[batchFile]?.let { return@withContext it }
            }
            val parsed = try {
                val raw = context.assets.open("$DIR/$batchFile").bufferedReader().use { it.readText() }
                parseBatchJson(raw)
            } catch (_: Exception) {
                emptyList()
            }
            synchronized(this@SentenceLibraryRepository) {
                batchCache[batchFile] = parsed
                parsed.forEach { entryById[it.id] = it }
            }
            parsed
        }

    suspend fun loadAll(context: Context): List<SentenceLibraryEntry> = withContext(Dispatchers.IO) {
        val batches = getBatches(context)
        val combined = ArrayList<SentenceLibraryEntry>(cachedTotalCount.coerceAtLeast(16))
        for (batch in batches) {
            combined.addAll(loadBatch(context, batch.file))
        }
        combined
    }

    suspend fun findById(context: Context, id: String): SentenceLibraryEntry? =
        withContext(Dispatchers.IO) {
            synchronized(this@SentenceLibraryRepository) {
                entryById[id]?.let { return@withContext it }
            }
            val batches = getBatches(context)
            for (batch in batches) {
                val entries = loadBatch(context, batch.file)
                val hit = entries.firstOrNull { it.id == id }
                if (hit != null) return@withContext hit
            }
            null
        }

    fun searchInList(entries: List<SentenceLibraryEntry>, query: String): List<SentenceLibraryEntry> {
        val q = query.trim().lowercase()
        if (q.isEmpty()) return entries
        return entries.filter { item ->
            item.korean.lowercase().contains(q) ||
                item.nepali.lowercase().contains(q) ||
                item.english.lowercase().contains(q) ||
                item.grammar.lowercase().contains(q) ||
                item.topic.lowercase().contains(q)
        }
    }

    fun parseBatchJson(rawJson: String): List<SentenceLibraryEntry> {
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
                    category = o.optString("category"),
                    topic = o.optString("topic"),
                    korean = ko,
                    nepali = o.optString("nepali"),
                    english = o.optString("english"),
                    grammar = o.optString("grammar"),
                    markdown = o.optString("markdown"),
                    level = o.optString("level")
                )
            )
        }
        return out
    }
}
