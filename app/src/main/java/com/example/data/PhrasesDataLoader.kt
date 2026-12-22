package com.example.data

import android.content.Context
import com.example.model.PhraseCategory
import com.example.model.PhraseItem
import org.json.JSONArray
import java.util.concurrent.ConcurrentHashMap

object PhrasesDataLoader {

    private val LEADING_NUMBER_REGEX = Regex("^\\d+_")

    @Volatile
    private var categoryCache: List<PhraseCategory>? = null
    private val phrasesCache = ConcurrentHashMap<String, List<PhraseItem>>()

    fun getCategories(context: Context): List<PhraseCategory> {
        categoryCache?.let { return it }
        synchronized(this) {
            categoryCache?.let { return it }
            val appContext = context.applicationContext
            val result = try {
                val list = appContext.assets.list("phrases") ?: emptyArray()
                list.filter { it.endsWith(".json") }
                    .sorted()
                    .map { filename ->
                        val base = filename.removeSuffix(".json")
                        val clean = base.replace(LEADING_NUMBER_REGEX, "")
                        val words = clean.split("_").joinToString(" ") { word ->
                            word.replaceFirstChar { if (it.isLowerCase()) it.titlecase() else it.toString() }
                        }
                        val isBad = filename.contains("bad_words", ignoreCase = true) ||
                            filename.contains("swearing", ignoreCase = true)
                        // Populate phrasesCache once while counting so opening a category is instant.
                        val loaded = getPhrasesForCategory(appContext, filename)
                        PhraseCategory(
                            filename = filename,
                            title = words,
                            itemCount = loaded.size,
                            isBadWords = isBad
                        )
                    }
            } catch (e: Exception) {
                e.printStackTrace()
                emptyList()
            }
            if (result.isNotEmpty()) {
                categoryCache = result
            }
            return result
        }
    }

    fun getPhrasesForCategory(context: Context, filename: String): List<PhraseItem> {
        phrasesCache[filename]?.let { return it }

        val list = mutableListOf<PhraseItem>()
        try {
            val jsonStr = context.applicationContext.assets
                .open("phrases/$filename")
                .bufferedReader()
                .use { it.readText() }
            val jsonArray = JSONArray(jsonStr)
            for (i in 0 until jsonArray.length()) {
                val obj = jsonArray.getJSONObject(i)
                val id = obj.optInt("id", i + 1)
                val korean = obj.optString("korean", "")
                val english = obj.optString("english", "")
                if (korean.isNotEmpty() || english.isNotEmpty()) {
                    list.add(PhraseItem(id = id, korean = korean, english = english))
                }
            }
            phrasesCache[filename] = list
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return list
    }

    fun getAllPhrases(context: Context, includeBadWords: Boolean = false): List<PhraseItem> {
        val categories = getCategories(context)
        val all = mutableListOf<PhraseItem>()
        for (cat in categories) {
            if (!includeBadWords && cat.isBadWords) continue
            all.addAll(getPhrasesForCategory(context, cat.filename))
        }
        return all
    }
}
