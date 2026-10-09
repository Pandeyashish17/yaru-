package com.example.data

import android.content.Context
import com.example.model.PhraseCategory
import com.example.model.PhraseItem
import org.json.JSONArray
import java.io.File

object PhrasesDataLoader {

    private val categoryCache = mutableListOf<PhraseCategory>()
    private val phrasesCache = mutableMapOf<String, List<PhraseItem>>()

    fun getCategories(context: Context): List<PhraseCategory> {
        if (categoryCache.isNotEmpty()) return categoryCache

        try {
            val list = context.assets.list("phrases") ?: emptyArray()
            val sortedList = list.filter { it.endsWith(".json") }.sorted()

            val result = sortedList.map { filename ->
                val base = filename.removeSuffix(".json")
                // remove leading numbers like "01_"
                val clean = base.replace(Regex("^\\d+_"), "")
                val words = clean.split("_").joinToString(" ") { word ->
                    word.replaceFirstChar { if (it.isLowerCase()) it.titlecase() else it.toString() }
                }

                val isBad = filename.contains("bad_words", ignoreCase = true) || filename.contains("swearing", ignoreCase = true)

                // Quick count items
                val count = try {
                    val jsonStr = context.assets.open("phrases/$filename").bufferedReader().use { it.readText() }
                    val jsonArray = JSONArray(jsonStr)
                    jsonArray.length()
                } catch (e: Exception) {
                    0
                }

                PhraseCategory(
                    filename = filename,
                    title = words,
                    itemCount = count,
                    isBadWords = isBad
                )
            }

            categoryCache.clear()
            categoryCache.addAll(result)
        } catch (e: Exception) {
            e.printStackTrace()
        }

        return categoryCache
    }

    fun getPhrasesForCategory(context: Context, filename: String): List<PhraseItem> {
        phrasesCache[filename]?.let { return it }

        val list = mutableListOf<PhraseItem>()
        try {
            val jsonStr = context.assets.open("phrases/$filename").bufferedReader().use { it.readText() }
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
