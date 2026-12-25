package com.example.data

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import java.io.FileNotFoundException

data class CultureMorpheme(
    val token: String,
    val meaning: String = "",
    val explanation: String = "",
    val grammarId: String = "",
    val grammarTitle: String = "",
    val canonicalMeaning: String = "",
    val isParticle: Boolean = false,
    val isGrammar: Boolean = false
)

data class CultureSentence(
    val index: Int,
    val korean: String,
    val nepali: String = "",
    val english: String = ""
)

data class CultureWordBreakdown(
    val word: String,
    val base: String,
    val nepali: String,
    val particle: String,
    val particleNote: String,
    val particleGrammarId: String,
    val particleGrammarTitle: String,
    val grammar: String,
    val grammarNote: String,
    val grammarId: String,
    val grammarTitle: String,
    val english: String = "",
    val baseNepali: String = "",
    val baseEnglish: String = "",
    val sentenceIndex: Int = 0,
    val note: String = "",
    val morphemes: List<CultureMorpheme> = emptyList()
)

data class CultureInfoChapter(
    val chapterNumber: Int,
    val title: String,
    val koreanPassage: String,
    val nepaliTranslation: String,
    val wordCount: Int,
    val words: List<CultureWordBreakdown>,
    val titleNepali: String = "",
    val titleEnglish: String = "",
    val wordByWordNepali: String = "",
    val englishTranslation: String = "",
    val sentences: List<CultureSentence> = emptyList()
)

object CultureInfoRepository {

    private const val ASSET_FILE = "culture_info.json"

    @Volatile
    private var cachedChapters: List<CultureInfoChapter>? = null

    suspend fun loadAll(context: Context): List<CultureInfoChapter> {
        cachedChapters?.let { return it }
        return withContext(Dispatchers.IO) {
            cachedChapters?.let { return@withContext it }
            val parsed = try {
                val raw = context.applicationContext.assets.open(ASSET_FILE).bufferedReader().use { it.readText() }
                parseChapters(JSONArray(raw))
            } catch (_: FileNotFoundException) {
                emptyList()
            } catch (_: Exception) {
                emptyList()
            }
            if (parsed.isNotEmpty()) {
                cachedChapters = parsed
            }
            parsed
        }
    }

    suspend fun findChapter(context: Context, chapterNumber: Int): CultureInfoChapter? {
        return loadAll(context).firstOrNull { it.chapterNumber == chapterNumber }
    }

    private fun parseChapters(arr: JSONArray): List<CultureInfoChapter> {
        val list = ArrayList<CultureInfoChapter>(arr.length())
        for (i in 0 until arr.length()) {
            val obj = arr.optJSONObject(i) ?: continue

            val sentsArr = obj.optJSONArray("sentences")
            val sentences = if (sentsArr != null && sentsArr.length() > 0) {
                ArrayList<CultureSentence>(sentsArr.length()).apply {
                    for (s in 0 until sentsArr.length()) {
                        val sObj = sentsArr.optJSONObject(s) ?: continue
                        add(
                            CultureSentence(
                                index = sObj.optInt("index", s + 1),
                                korean = sObj.optString("korean", ""),
                                nepali = sObj.optString("nepali", ""),
                                english = sObj.optString("english", "")
                            )
                        )
                    }
                }
            } else {
                emptyList()
            }

            val wordsArr = obj.optJSONArray("words") ?: JSONArray()
            val words = ArrayList<CultureWordBreakdown>(wordsArr.length())
            for (j in 0 until wordsArr.length()) {
                val wObj = wordsArr.optJSONObject(j) ?: continue
                val morphArr = wObj.optJSONArray("morphemes")
                val morphemes = if (morphArr != null && morphArr.length() > 0) {
                    ArrayList<CultureMorpheme>(morphArr.length()).apply {
                        for (k in 0 until morphArr.length()) {
                            val mObj = morphArr.optJSONObject(k) ?: continue
                            add(
                                CultureMorpheme(
                                    token = mObj.optString("token", ""),
                                    meaning = mObj.optString("meaning", ""),
                                    explanation = mObj.optString("explanation", ""),
                                    grammarId = mObj.optString("grammarId", ""),
                                    grammarTitle = mObj.optString("grammarTitle", ""),
                                    canonicalMeaning = mObj.optString("canonicalMeaning", ""),
                                    isParticle = mObj.optBoolean("isParticle", false),
                                    isGrammar = mObj.optBoolean("isGrammar", false)
                                )
                            )
                        }
                    }
                } else {
                    emptyList()
                }
                words.add(
                    CultureWordBreakdown(
                        word = wObj.optString("word", ""),
                        base = wObj.optString("base", ""),
                        nepali = wObj.optString("nepali", ""),
                        particle = wObj.optString("particle", ""),
                        particleNote = wObj.optString("particleNote", ""),
                        particleGrammarId = wObj.optString("particleGrammarId", ""),
                        particleGrammarTitle = wObj.optString("particleGrammarTitle", ""),
                        grammar = wObj.optString("grammar", ""),
                        grammarNote = wObj.optString("grammarNote", ""),
                        grammarId = wObj.optString("grammarId", ""),
                        grammarTitle = wObj.optString("grammarTitle", ""),
                        english = wObj.optString("english", ""),
                        baseNepali = wObj.optString("baseNepali", ""),
                        baseEnglish = wObj.optString("baseEnglish", ""),
                        sentenceIndex = wObj.optInt("sentenceIndex", 0),
                        note = wObj.optString("note", ""),
                        morphemes = morphemes
                    )
                )
            }
            list.add(
                CultureInfoChapter(
                    chapterNumber = obj.optInt("chapterNumber", i + 1),
                    title = obj.optString("title", ""),
                    koreanPassage = obj.optString("koreanPassage", ""),
                    nepaliTranslation = obj.optString("nepaliTranslation", ""),
                    wordCount = obj.optInt("wordCount", words.size),
                    words = words,
                    titleNepali = obj.optString("titleNepali", ""),
                    titleEnglish = obj.optString("titleEnglish", ""),
                    wordByWordNepali = obj.optString("wordByWordNepali", ""),
                    englishTranslation = obj.optString("englishTranslation", ""),
                    sentences = sentences
                )
            )
        }
        return list.sortedBy { it.chapterNumber }
    }
}
