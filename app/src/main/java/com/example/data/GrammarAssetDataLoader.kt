package com.example.data

import android.content.Context
import com.example.model.Example
import com.example.model.GrammarItem
import com.example.model.Meaning
import org.json.JSONArray
import org.json.JSONObject

object GrammarAssetDataLoader {

    fun loadAllGrammarData(context: Context): List<GrammarItem> {
        val nounItems = loadFromFile(context, "grammar/noun_grammar.json", "Noun (नामसँग जोडिने)")
        val verbItems = loadFromFile(context, "grammar/verb_grammar.json", "Verb / Adjective (क्रियासँग जोडिने)")
        return nounItems + verbItems
    }

    private fun loadFromFile(context: Context, assetPath: String, categoryName: String): List<GrammarItem> {
        val list = mutableListOf<GrammarItem>()
        try {
            val jsonString = context.assets.open(assetPath).bufferedReader().use { it.readText() }
            val root = JSONObject(jsonString)
            val vocabArray = root.optJSONArray("vocabulary") ?: JSONArray()

            for (i in 0 until vocabArray.length()) {
                val obj = vocabArray.optJSONObject(i) ?: continue
                processJsonObject(obj, categoryName, list)
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return list
    }

    private fun processJsonObject(obj: JSONObject, categoryName: String, list: MutableList<GrammarItem>) {
        if (obj.has("korean_word")) {
            val item = parseGrammarItem(obj, categoryName, list.size + 1)
            if (item != null) {
                list.add(item)
            }
        }
        if (obj.has("vocabulary")) {
            val nestedArray = obj.optJSONArray("vocabulary")
            if (nestedArray != null) {
                for (j in 0 until nestedArray.length()) {
                    val subObj = nestedArray.optJSONObject(j) ?: continue
                    processJsonObject(subObj, categoryName, list)
                }
            }
        }
    }

    private fun parseGrammarItem(obj: JSONObject, categoryName: String, index: Int): GrammarItem? {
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
                if (kr.isNotEmpty() || np.isNotEmpty()) {
                    examples.add(Example(korean = kr, nepali = np))
                }
            }
        }

        val meanings = mutableListOf<Meaning>()
        val meanArray = obj.optJSONArray("meanings")
        if (meanArray != null) {
            for (i in 0 until meanArray.length()) {
                val mObj = meanArray.optJSONObject(i) ?: continue
                val eng = mObj.optString("english_meaning", "").trim()
                val nep = mObj.optString("nepali_meaning", "").trim()
                val def = mObj.optString("nepali_definition", "").trim()

                val relWords = mutableListOf<String>()
                val relArray = mObj.optJSONArray("related_words")
                if (relArray != null) {
                    for (r in 0 until relArray.length()) {
                        val rw = relArray.optString(r, "").trim()
                        if (rw.isNotEmpty()) relWords.add(rw)
                    }
                }

                meanings.add(
                    Meaning(
                        englishMeaning = eng,
                        nepaliMeaning = nep,
                        nepaliDefinition = def,
                        relatedWords = relWords
                    )
                )
            }
        }

        val id = generateUniqueId(categoryName, koreanWord, index)
        val topic = deriveTopic(categoryName, koreanWord, meanings, explanation)

        return GrammarItem(
            id = id,
            koreanWord = koreanWord,
            category = categoryName,
            topic = topic,
            explanation = explanation,
            synonyms = synonyms,
            antonyms = antonyms,
            examples = examples,
            meanings = meanings
        )
    }

    private fun generateUniqueId(category: String, koreanWord: String, index: Int): String {
        val catPrefix = if (category.contains("Noun")) "noun" else "verb"
        val sanitizedWord = koreanWord.replace(Regex("[^a-zA-Z0-9가-힣]"), "_")
        return "${catPrefix}_${sanitizedWord}_$index"
    }

    private fun deriveTopic(category: String, word: String, meanings: List<Meaning>, explanation: String): String {
        val nepaliDef = meanings.firstOrNull()?.nepaliDefinition ?: ""
        val nepaliMeaning = meanings.firstOrNull()?.nepaliMeaning ?: ""
        val engMeaning = meanings.firstOrNull()?.englishMeaning ?: ""
        val fullSearchable = "$word $nepaliMeaning $nepaliDef $engMeaning $explanation".lowercase()

        return when {
            fullSearchable.contains("कारण") || fullSearchable.contains("because") || fullSearchable.contains("due to") -> "Cause & Reason (कारण)"
            fullSearchable.contains("समय") || fullSearchable.contains("स्थान") || fullSearchable.contains("time") || fullSearchable.contains("location") -> "Time & Location (समय/स्थान)"
            fullSearchable.contains("इच्छा") || fullSearchable.contains("योजना") || fullSearchable.contains("want") || fullSearchable.contains("plan") || fullSearchable.contains("intent") -> "Intent & Desire (इच्छा/योजना)"
            fullSearchable.contains("तुलना") || fullSearchable.contains("विपरीत") || fullSearchable.contains("but") || fullSearchable.contains("contrast") || fullSearchable.contains("compare") -> "Contrast & Comparison (तुलना)"
            fullSearchable.contains("इरहेको") || fullSearchable.contains("निरन्तर") || fullSearchable.contains("progressive") || fullSearchable.contains("-ing") -> "Progressive & Tense (काल/निरन्तरता)"
            fullSearchable.contains("शर्त") || fullSearchable.contains("यदि") || fullSearchable.contains("if") || fullSearchable.contains("condition") -> "Condition & Connective (शर्त/संयोजक)"
            fullSearchable.contains("अनुमति") || fullSearchable.contains("मनाही") || fullSearchable.contains("must") || fullSearchable.contains("should") || fullSearchable.contains("allowed") -> "Obligation & Permission (कर्तव्य/अनुमति)"
            category.contains("Noun") -> "Particles & Markers (कण)"
            else -> "General Grammar (सामान्य)"
        }
    }
}
