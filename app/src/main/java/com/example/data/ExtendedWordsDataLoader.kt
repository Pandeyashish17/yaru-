package com.example.data

import android.content.Context
import com.example.model.AntonymPair
import com.example.model.EverydayWord
import com.example.model.ExtendedVerb
import com.example.model.HomonymGroup
import com.example.model.HomonymMeaning
import com.example.model.MultiMeaningExample
import com.example.model.MultiMeaningSub
import com.example.model.MultiMeaningWord
import com.example.model.SynonymGroup
import org.json.JSONArray
import org.json.JSONObject

object ExtendedWordsDataLoader {

    private val CHOSUNG_LIST = listOf("ㄱ", "ㄲ", "ㄴ", "ㄷ", "ㄸ", "ㄹ", "ㅁ", "ㅂ", "ㅃ", "ㅅ", "ㅆ", "ㅇ", "ㅈ", "ㅉ", "ㅊ", "ㅋ", "ㅌ", "ㅍ", "ㅎ")

    @Volatile private var cachedAntonyms: List<AntonymPair>? = null
    @Volatile private var cachedSynonyms: List<SynonymGroup>? = null
    @Volatile private var cachedHomonyms: List<HomonymGroup>? = null
    @Volatile private var cachedMultiMeanings: List<MultiMeaningWord>? = null
    @Volatile private var cachedVerbs: List<ExtendedVerb>? = null
    @Volatile private var cachedEverydayWords: List<EverydayWord>? = null

    fun getInitialConsonant(word: String): String {
        val trimmed = word.trim()
        if (trimmed.isEmpty()) return "#"
        val ch = trimmed[0]
        if (ch in '\uac00'..'\ud7a3') {
            val code = ch.code - 0xac00
            val chosungIndex = code / (21 * 28)
            if (chosungIndex in CHOSUNG_LIST.indices) {
                return CHOSUNG_LIST[chosungIndex]
            }
        }
        return "#"
    }

    fun loadAntonyms(context: Context): List<AntonymPair> {
        cachedAntonyms?.let { return it }
        synchronized(this) {
            cachedAntonyms?.let { return it }
            val loaded = parseAntonyms(context.applicationContext)
            if (loaded.isNotEmpty()) cachedAntonyms = loaded
            return loaded
        }
    }

    private fun parseAntonyms(context: Context): List<AntonymPair> {
        val list = mutableListOf<AntonymPair>()
        try {
            val jsonString = context.assets.open("words/antonyms.json").bufferedReader().use { it.readText() }
            val array = JSONArray(jsonString)
            for (i in 0 until array.length()) {
                val obj = array.optJSONObject(i) ?: continue
                val id = obj.optInt("id", i + 1)
                val firstObj = obj.optJSONObject("first") ?: JSONObject()
                val secondObj = obj.optJSONObject("second") ?: JSONObject()

                list.add(
                    AntonymPair(
                        id = id,
                        firstWord = firstObj.optString("korean", "").trim(),
                        firstEnglish = firstObj.optString("english", "").trim(),
                        firstNepali = firstObj.optString("nepali", "").trim(),
                        secondWord = secondObj.optString("korean", "").trim(),
                        secondEnglish = secondObj.optString("english", "").trim(),
                        secondNepali = secondObj.optString("nepali", "").trim()
                    )
                )
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return list
    }

    fun loadSynonyms(context: Context): List<SynonymGroup> {
        cachedSynonyms?.let { return it }
        synchronized(this) {
            cachedSynonyms?.let { return it }
            val loaded = parseSynonyms(context.applicationContext)
            if (loaded.isNotEmpty()) cachedSynonyms = loaded
            return loaded
        }
    }

    private fun parseSynonyms(context: Context): List<SynonymGroup> {
        val list = mutableListOf<SynonymGroup>()
        try {
            val jsonString = context.assets.open("words/synonyms.json").bufferedReader().use { it.readText() }
            val array = JSONArray(jsonString)
            for (i in 0 until array.length()) {
                val obj = array.optJSONObject(i) ?: continue
                val id = obj.optInt("id", i + 1)
                val eng = obj.optString("english", "").trim()
                val nep = obj.optString("nepali", "").trim()
                val synArray = obj.optJSONArray("synonyms")
                val synList = mutableListOf<String>()
                if (synArray != null) {
                    for (j in 0 until synArray.length()) {
                        val s = synArray.optString(j, "").trim()
                        if (s.isNotEmpty()) synList.add(s)
                    }
                }
                list.add(
                    SynonymGroup(
                        id = id,
                        synonyms = synList,
                        english = eng,
                        nepali = nep
                    )
                )
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return list
    }

    fun loadHomonyms(context: Context): List<HomonymGroup> {
        cachedHomonyms?.let { return it }
        synchronized(this) {
            cachedHomonyms?.let { return it }
            val loaded = parseHomonyms(context.applicationContext)
            if (loaded.isNotEmpty()) cachedHomonyms = loaded
            return loaded
        }
    }

    private fun parseHomonyms(context: Context): List<HomonymGroup> {
        val list = mutableListOf<HomonymGroup>()
        try {
            val jsonString = context.assets.open("words/homonyms.json").bufferedReader().use { it.readText() }
            val array = JSONArray(jsonString)
            for (i in 0 until array.length()) {
                val subArray = array.optJSONArray(i) ?: continue
                val meanings = mutableListOf<HomonymMeaning>()
                val wordsSet = linkedSetOf<String>()
                for (j in 0 until subArray.length()) {
                    val item = subArray.optJSONObject(j) ?: continue
                    val kr = item.optString("korean", "").trim()
                    val en = item.optString("english", "").trim()
                    val np = item.optString("nepali", "").trim()
                    if (kr.isNotEmpty()) {
                        wordsSet.add(kr)
                    }
                    meanings.add(HomonymMeaning(korean = kr, english = en, nepali = np))
                }
                if (meanings.isNotEmpty()) {
                    val distinctWords = wordsSet.toList()
                    val headerWord = distinctWords.joinToString(" / ")
                    list.add(HomonymGroup(word = headerWord, words = distinctWords, meanings = meanings))
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return list
    }

    fun loadMultiMeanings(context: Context): List<MultiMeaningWord> {
        cachedMultiMeanings?.let { return it }
        synchronized(this) {
            cachedMultiMeanings?.let { return it }
            val loaded = parseMultiMeanings(context.applicationContext)
            if (loaded.isNotEmpty()) cachedMultiMeanings = loaded
            return loaded
        }
    }

    private fun parseMultiMeanings(context: Context): List<MultiMeaningWord> {
        val list = mutableListOf<MultiMeaningWord>()
        try {
            val jsonString = context.assets.open("words/multi_meanings.json").bufferedReader().use { it.readText() }
            val array = JSONArray(jsonString)
            for (i in 0 until array.length()) {
                val obj = array.optJSONObject(i) ?: continue
                val word = obj.optString("word", "").trim()
                if (word.isEmpty()) continue
                val initial = obj.optString("initial", "").trim().ifEmpty { getInitialConsonant(word) }
                val meaningsArray = obj.optJSONArray("meanings")
                val subMeanings = mutableListOf<MultiMeaningSub>()
                if (meaningsArray != null) {
                    for (j in 0 until meaningsArray.length()) {
                        val mObj = meaningsArray.optJSONObject(j) ?: continue
                        val en = mObj.optString("english", "").trim()
                        val np = mObj.optString("nepali", "").trim()
                        val baseForm = mObj.optString("base_form", "").trim()
                        val ctx = mObj.optString("context", "").trim()
                        val note = mObj.optString("note", "").trim()
                        val examplesArray = mObj.optJSONArray("examples")
                        val examples = mutableListOf<MultiMeaningExample>()
                        if (examplesArray != null) {
                            for (k in 0 until examplesArray.length()) {
                                val eObj = examplesArray.optJSONObject(k) ?: continue
                                val ko = eObj.optString("korean", "").trim()
                                val eEn = eObj.optString("english", "").trim()
                                val eNp = eObj.optString("nepali", "").trim()
                                if (ko.isNotEmpty() || eEn.isNotEmpty() || eNp.isNotEmpty()) {
                                    examples.add(MultiMeaningExample(korean = ko, english = eEn, nepali = eNp))
                                }
                            }
                        }
                        subMeanings.add(
                            MultiMeaningSub(
                                english = en,
                                nepali = np,
                                baseForm = baseForm,
                                context = ctx,
                                note = note,
                                examples = examples
                            )
                        )
                    }
                }
                if (subMeanings.isNotEmpty()) {
                    list.add(
                        MultiMeaningWord(
                            word = word,
                            meanings = subMeanings,
                            initialConsonant = initial
                        )
                    )
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return list
    }

    fun loadVerbs(context: Context): List<ExtendedVerb> {
        cachedVerbs?.let { return it }
        synchronized(this) {
            cachedVerbs?.let { return it }
            val loaded = parseVerbs(context.applicationContext)
            if (loaded.isNotEmpty()) cachedVerbs = loaded
            return loaded
        }
    }

    private fun parseVerbs(context: Context): List<ExtendedVerb> {
        val list = mutableListOf<ExtendedVerb>()
        try {
            val jsonString = context.assets.open("words/verbs.json").bufferedReader().use { it.readText() }
            val array = JSONArray(jsonString)
            for (i in 0 until array.length()) {
                val obj = array.optJSONObject(i) ?: continue
                val kr = obj.optString("korean", "").trim()
                val en = obj.optString("english", "").trim()
                val np = obj.optString("nepali", "").trim()
                if (kr.isNotEmpty()) {
                    list.add(
                        ExtendedVerb(
                            korean = kr,
                            english = en,
                            nepali = np,
                            initialConsonant = getInitialConsonant(kr)
                        )
                    )
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return list
    }

    fun loadEverydayWords(context: Context): List<EverydayWord> {
        cachedEverydayWords?.let { return it }
        synchronized(this) {
            cachedEverydayWords?.let { return it }
            val loaded = parseEverydayWords(context.applicationContext)
            if (loaded.isNotEmpty()) cachedEverydayWords = loaded
            return loaded
        }
    }

    private fun parseEverydayWords(context: Context): List<EverydayWord> {
        val list = mutableListOf<EverydayWord>()
        try {
            val jsonString = context.assets.open("words/everyday_words.json").bufferedReader().use { it.readText() }
            val array = JSONArray(jsonString)
            for (i in 0 until array.length()) {
                val obj = array.optJSONObject(i) ?: continue
                val kr = obj.optString("korean", "").trim()
                val en = obj.optString("english", "").trim()
                val np = obj.optString("nepali", "").trim()
                if (kr.isNotEmpty()) {
                    list.add(
                        EverydayWord(
                            id = i + 1,
                            korean = kr,
                            english = en,
                            nepali = np
                        )
                    )
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return list
    }
}
