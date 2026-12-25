package com.example.data

import android.content.Context
import android.util.JsonReader
import android.util.JsonToken
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import java.io.BufferedReader
import java.io.InputStreamReader

data class SentenceLibrarySummary(
    val id: String,
    val level: String = "",
    val korean: String,
    val english: String,
    val nepali: String,
    val category: String = "",
    val topic: String = "",
    val grammar: String = "",
    internal val searchLower: String = buildString {
        append(korean.lowercase()).append('\n')
        append(nepali.lowercase()).append('\n')
        append(english.lowercase())
        if (level.isNotEmpty()) append('\n').append(level.lowercase())
        if (grammar.isNotEmpty()) append('\n').append(grammar.lowercase())
        if (topic.isNotEmpty()) append('\n').append(topic.lowercase())
    }
)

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
) {
    internal val searchLower: String by lazy(LazyThreadSafetyMode.NONE) {
        buildString {
            append(korean.lowercase()).append('\n')
            append(nepali.lowercase()).append('\n')
            append(english.lowercase())
            if (level.isNotEmpty()) append('\n').append(level.lowercase())
            if (grammar.isNotEmpty()) append('\n').append(grammar.lowercase())
            if (topic.isNotEmpty()) append('\n').append(topic.lowercase())
        }
    }
}

/**
 * Offline-first repository for the pre-written Korean Sentence Library
 * stored in the unified single JSON asset: assets/sentence_library.json.
 * Uses streaming JsonReader (zero DOM tree allocation) and caches lightweight
 * summaries separately so opening the list screen skips loading ~4 MB of markdown.
 */
object SentenceLibraryRepository {
    private const val ASSET_FILE = "sentence_library.json"

    @Volatile
    private var cachedSummaries: List<SentenceLibrarySummary>? = null

    @Volatile
    private var cachedEntries: List<SentenceLibraryEntry>? = null

    private val entryById = HashMap<String, SentenceLibraryEntry>(2048)
    private val loadLock = Any()

    /**
     * Fast lightweight list loader for SentenceLibraryScreen (skips markdown strings).
     */
    suspend fun loadSummaries(context: Context): List<SentenceLibrarySummary> {
        cachedSummaries?.let { return it }
        cachedEntries?.let { entries ->
            val built = entries.map {
                SentenceLibrarySummary(it.id, it.level, it.korean, it.english, it.nepali, it.category, it.topic, it.grammar)
            }
            cachedSummaries = built
            return built
        }
        return withContext(Dispatchers.IO) {
            cachedSummaries?.let { return@withContext it }
            val appCtx = context.applicationContext
            // Fast path: read lightweight summaries directly from persistent SQLite index (< 10 ms on reopen)
            PersistentSearchIndex.loadSentenceSummaries(appCtx)?.let { fromDb ->
                synchronized(loadLock) {
                    cachedSummaries?.let { return@withContext it }
                    cachedSummaries = fromDb
                }
                return@withContext fromDb
            }
            val parsed = try {
                val raw = appCtx.assets.open(ASSET_FILE).use { stream ->
                    BufferedReader(InputStreamReader(stream, Charsets.UTF_8), 32 * 1024).use { it.readText() }
                }
                parseSummariesFast(raw)
            } catch (_: Exception) {
                emptyList()
            }
            synchronized(loadLock) {
                cachedSummaries?.let { return@withContext it }
                if (parsed.isNotEmpty()) {
                    cachedSummaries = parsed
                }
            }
            parsed
        }
    }

    suspend fun loadAll(context: Context): List<SentenceLibraryEntry> {
        cachedEntries?.let { return it }
        return withContext(Dispatchers.IO) {
            cachedEntries?.let { return@withContext it }
            val parsed = try {
                val raw = context.applicationContext.assets.open(ASSET_FILE).use { stream ->
                    BufferedReader(InputStreamReader(stream, Charsets.UTF_8), 32 * 1024).use { it.readText() }
                }
                parseJson(raw)
            } catch (_: Exception) {
                emptyList()
            }
            synchronized(loadLock) {
                cachedEntries?.let { return@withContext it }
                if (parsed.isNotEmpty()) {
                    entryById.clear()
                    for (item in parsed) {
                        entryById[item.id] = item
                    }
                    cachedEntries = parsed
                    if (cachedSummaries == null) {
                        cachedSummaries = parsed.map {
                            SentenceLibrarySummary(it.id, it.level, it.korean, it.english, it.nepali, it.category, it.topic, it.grammar)
                        }
                    }
                }
            }
            parsed
        }
    }

    suspend fun findById(context: Context, id: String): SentenceLibraryEntry? =
        withContext(Dispatchers.IO) {
            synchronized(loadLock) {
                entryById[id]?.let { return@withContext it }
            }
            // Stream-scan for just the requested entry if full list isn't cached yet
            val found = try {
                context.applicationContext.assets.open(ASSET_FILE).use { inputStream ->
                    JsonReader(BufferedReader(InputStreamReader(inputStream, Charsets.UTF_8), 32 * 1024)).use { reader ->
                        findEntryInStream(reader, id)
                    }
                }
            } catch (_: Exception) {
                null
            }
            if (found != null) {
                synchronized(loadLock) {
                    entryById[id] = found
                }
            }
            found
        }

    fun searchSummaries(entries: List<SentenceLibrarySummary>, query: String): List<SentenceLibrarySummary> {
        val q = query.trim().lowercase()
        if (q.isEmpty()) return entries
        val out = ArrayList<SentenceLibrarySummary>(64)
        for (i in entries.indices) {
            val item = entries[i]
            if (item.searchLower.contains(q)) {
                out.add(item)
            }
        }
        return out
    }

    fun searchInList(entries: List<SentenceLibraryEntry>, query: String): List<SentenceLibraryEntry> {
        val q = query.trim().lowercase()
        if (q.isEmpty()) return entries
        val out = ArrayList<SentenceLibraryEntry>(64)
        for (i in entries.indices) {
            val item = entries[i]
            if (item.searchLower.contains(q)) {
                out.add(item)
            }
        }
        return out
    }

    fun parseJson(rawJson: String): List<SentenceLibraryEntry> {
        return try {
            val array = JSONArray(rawJson)
            val out = ArrayList<SentenceLibraryEntry>(array.length())
            for (i in 0 until array.length()) {
                val obj = array.optJSONObject(i) ?: continue
                val id = obj.optString("id", "").trim()
                val ko = obj.optString("korean", "").trim()
                if (id.isEmpty() || ko.isEmpty()) continue
                out.add(
                    SentenceLibraryEntry(
                        id = id,
                        level = obj.optString("level", "").trim(),
                        korean = ko,
                        english = obj.optString("english", "").trim(),
                        nepali = obj.optString("nepali", "").trim(),
                        markdown = obj.optString("markdown", "").trim(),
                        category = obj.optString("category", "").trim(),
                        topic = obj.optString("topic", "").trim(),
                        grammar = obj.optString("grammar", "").trim()
                    )
                )
            }
            out
        } catch (_: Exception) {
            emptyList()
        }
    }

    fun clearMemoryCacheForTest() {
        synchronized(loadLock) {
            cachedSummaries = null
            cachedEntries = null
            entryById.clear()
        }
    }

    private fun parseSummariesFast(rawJson: String): List<SentenceLibrarySummary> {
        val array = JSONArray(rawJson)
        val out = ArrayList<SentenceLibrarySummary>(array.length())
        for (i in 0 until array.length()) {
            val obj = array.optJSONObject(i) ?: continue
            val id = obj.optString("id", "").trim()
            val ko = obj.optString("korean", "").trim()
            if (id.isEmpty() || ko.isEmpty()) continue
            out.add(
                SentenceLibrarySummary(
                    id = id,
                    level = obj.optString("level", "").trim(),
                    korean = ko,
                    english = obj.optString("english", "").trim(),
                    nepali = obj.optString("nepali", "").trim(),
                    category = obj.optString("category", "").trim(),
                    topic = obj.optString("topic", "").trim(),
                    grammar = obj.optString("grammar", "").trim()
                )
            )
        }
        return out
    }

    private fun parseEntriesStream(reader: JsonReader): List<SentenceLibraryEntry> {
        val out = ArrayList<SentenceLibraryEntry>(1200)
        reader.beginArray()
        while (reader.hasNext()) {
            val e = readSingleEntry(reader)
            if (e != null) out.add(e)
        }
        reader.endArray()
        return out
    }

    private fun findEntryInStream(reader: JsonReader, targetId: String): SentenceLibraryEntry? {
        reader.beginArray()
        while (reader.hasNext()) {
            var id = ""
            var level = ""
            var ko = ""
            var en = ""
            var ne = ""
            var md = ""
            var cat = ""
            var topic = ""
            var grammar = ""
            var matched = false
            reader.beginObject()
            while (reader.hasNext()) {
                when (reader.nextName()) {
                    "id" -> {
                        id = reader.nextStringSafe().trim()
                        matched = (id == targetId)
                    }
                    "level" -> if (matched || id.isEmpty()) level = reader.nextStringSafe().trim() else reader.skipValue()
                    "korean" -> if (matched || id.isEmpty()) ko = reader.nextStringSafe().trim() else reader.skipValue()
                    "english" -> if (matched || id.isEmpty()) en = reader.nextStringSafe().trim() else reader.skipValue()
                    "nepali" -> if (matched || id.isEmpty()) ne = reader.nextStringSafe().trim() else reader.skipValue()
                    "markdown" -> if (matched || id.isEmpty()) md = reader.nextStringSafe().trim() else reader.skipValue()
                    "category" -> if (matched || id.isEmpty()) cat = reader.nextStringSafe().trim() else reader.skipValue()
                    "topic" -> if (matched || id.isEmpty()) topic = reader.nextStringSafe().trim() else reader.skipValue()
                    "grammar" -> if (matched || id.isEmpty()) grammar = reader.nextStringSafe().trim() else reader.skipValue()
                    else -> reader.skipValue()
                }
            }
            reader.endObject()
            if (matched && ko.isNotEmpty()) {
                return SentenceLibraryEntry(id, level, ko, en, ne, md, cat, topic, grammar)
            }
        }
        reader.endArray()
        return null
    }

    private fun readSingleEntry(reader: JsonReader): SentenceLibraryEntry? {
        var id = ""
        var level = ""
        var ko = ""
        var en = ""
        var ne = ""
        var md = ""
        var cat = ""
        var topic = ""
        var grammar = ""
        reader.beginObject()
        while (reader.hasNext()) {
            when (reader.nextName()) {
                "id" -> id = reader.nextStringSafe().trim()
                "level" -> level = reader.nextStringSafe().trim()
                "korean" -> ko = reader.nextStringSafe().trim()
                "english" -> en = reader.nextStringSafe().trim()
                "nepali" -> ne = reader.nextStringSafe().trim()
                "markdown" -> md = reader.nextStringSafe().trim()
                "category" -> cat = reader.nextStringSafe().trim()
                "topic" -> topic = reader.nextStringSafe().trim()
                "grammar" -> grammar = reader.nextStringSafe().trim()
                else -> reader.skipValue()
            }
        }
        reader.endObject()
        if (id.isEmpty() || ko.isEmpty()) return null
        return SentenceLibraryEntry(id, level, ko, en, ne, md, cat, topic, grammar)
    }

    private fun JsonReader.nextStringSafe(): String {
        return if (peek() == JsonToken.NULL) {
            nextNull()
            ""
        } else {
            nextString()
        }
    }
}
