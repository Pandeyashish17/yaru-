package com.example.data

import android.content.Context
import com.example.model.Example
import com.example.model.GrammarItem
import com.example.model.Meaning
import org.json.JSONArray
import org.json.JSONObject

object GrammarAssetDataLoader {

    private val SANITIZE_REGEX = Regex("[^a-zA-Z0-9가-힣]")

    @Volatile
    private var cachedItems: List<GrammarItem>? = null

    fun loadAllGrammarData(context: Context): List<GrammarItem> {
        cachedItems?.let { return it }
        synchronized(this) {
            cachedItems?.let { return it }
            val appContext = context.applicationContext
            val nounItems = loadFromFile(appContext, "grammar/noun_grammar.json", "Noun (नामसँग जोडिने)")
            val verbItems = loadFromFile(appContext, "grammar/verb_grammar.json", "Verb / Adjective (क्रियासँग जोडिने)")
            val combined = nounItems + verbItems
            cachedItems = combined
            return combined
        }
    }

    private fun loadFromFile(context: Context, relativePath: String, categoryName: String): List<GrammarItem> {
        val list = mutableListOf<GrammarItem>()
        try {
            val jsonString = context.assets.open(relativePath).bufferedReader().use { it.readText() }
            val jsonObject = JSONObject(jsonString)
            val jsonArray = jsonObject.optJSONArray("vocabulary") ?: JSONArray()
            for (i in 0 until jsonArray.length()) {
                val itemObj = jsonArray.optJSONObject(i) ?: continue
                val item = parseItem(itemObj, categoryName, i)
                if (item != null) {
                    list.add(item)
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return list
    }

    private fun parseItem(obj: JSONObject, categoryName: String, index: Int): GrammarItem? {
        val koreanWord = obj.optString("korean_word", "").trim()
        if (koreanWord.isEmpty()) return null
        val explanation = obj.optString("explanation", "").trim()

        val synonyms = mutableListOf<String>()
        val synArray = obj.optJSONArray("synonyms")
        if (synArray != null) {
            for (i in 0 until synArray.length()) {
                val s = synArray.optString(i, "").trim()
                if (s.isNotEmpty()) synonyms.add(s)
            }
        }

        val antonyms = mutableListOf<String>()
        val antArray = obj.optJSONArray("antonyms")
        if (antArray != null) {
            for (i in 0 until antArray.length()) {
                val a = antArray.optString(i, "").trim()
                if (a.isNotEmpty()) antonyms.add(a)
            }
        }

        val examples = mutableListOf<Example>()
        val exArray = obj.optJSONArray("examples")
        if (exArray != null) {
            for (i in 0 until exArray.length()) {
                val exObj = exArray.optJSONObject(i) ?: continue
                val kr = exObj.optString("korean", "").trim()
                val np = exObj.optString("nepali", "").trim()
                if (kr.isNotEmpty()) {
                    examples.add(Example(korean = kr, nepali = np))
                }
            }
        }

        val meanings = mutableListOf<Meaning>()
        val mArray = obj.optJSONArray("meanings")
        if (mArray != null) {
            for (i in 0 until mArray.length()) {
                val mObj = mArray.optJSONObject(i) ?: continue
                val eng = mObj.optString("english_meaning", "").trim()
                val nepM = mObj.optString("nepali_meaning", "").trim()
                val nepD = mObj.optString("nepali_definition", "").trim()

                val relWords = mutableListOf<String>()
                val relArray = mObj.optJSONArray("related_words")
                if (relArray != null) {
                    for (j in 0 until relArray.length()) {
                        val rw = relArray.optString(j, "").trim()
                        if (rw.isNotEmpty()) relWords.add(rw)
                    }
                }

                meanings.add(
                    Meaning(
                        englishMeaning = eng,
                        nepaliMeaning = nepM,
                        nepaliDefinition = nepD,
                        relatedWords = relWords
                    )
                )
            }
        }

        val id = generateUniqueId(categoryName, koreanWord, index)

        return GrammarItem(
            id = id,
            koreanWord = koreanWord,
            category = categoryName,
            topic = categoryName,
            explanation = explanation,
            synonyms = synonyms,
            antonyms = antonyms,
            examples = examples,
            meanings = meanings
        )
    }

    private fun generateUniqueId(category: String, koreanWord: String, index: Int): String {
        val catPrefix = if (category.contains("Noun")) "noun" else "verb"
        val sanitizedWord = koreanWord.replace(SANITIZE_REGEX, "_")
        return "${catPrefix}_${sanitizedWord}_$index"
    }
}
