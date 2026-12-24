package com.example.data

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import java.io.FileNotFoundException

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
    val grammarTitle: String
)

data class CultureInfoChapter(
    val chapterNumber: Int,
    val title: String,
    val koreanPassage: String,
    val nepaliTranslation: String,
    val wordCount: Int,
    val words: List<CultureWordBreakdown>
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
            val wordsArr = obj.optJSONArray("words") ?: JSONArray()
            val words = ArrayList<CultureWordBreakdown>(wordsArr.length())
            for (j in 0 until wordsArr.length()) {
                val wObj = wordsArr.optJSONObject(j) ?: continue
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
                        grammarTitle = wObj.optString("grammarTitle", "")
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
                    words = words
                )
            )
        }
        return list.sortedBy { it.chapterNumber }
    }
}
