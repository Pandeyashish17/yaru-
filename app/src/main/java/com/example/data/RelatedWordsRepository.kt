package com.example.data

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader
import kotlin.random.Random

data class RelatedPhrase(
    val korean: String,
    val english: String,
    val nepali: String
)

data class RelatedWordClue(
    val korean: String,
    val english: String,
    val nepali: String,
    val phrase: RelatedPhrase? = null
)

data class RelatedAnswer(
    val korean: String,
    val english: String,
    val nepali: String
)

data class RelatedWordEntry(
    val number: Int,
    val words: List<RelatedWordClue>,
    val correctAnswer: RelatedAnswer
) {
    val hasPhrases: Boolean
        get() = words.any { it.phrase != null }

    internal val searchLower: String by lazy(LazyThreadSafetyMode.NONE) {
        buildString {
            append(number).append('\n')
            append(correctAnswer.korean.lowercase()).append('\n')
            append(correctAnswer.english.lowercase()).append('\n')
            append(correctAnswer.nepali.lowercase()).append('\n')
            for (w in words) {
                append(w.korean.lowercase()).append('\n')
                append(w.english.lowercase()).append('\n')
                append(w.nepali.lowercase()).append('\n')
                w.phrase?.let { p ->
                    append(p.korean.lowercase()).append('\n')
                    append(p.english.lowercase()).append('\n')
                    append(p.nepali.lowercase()).append('\n')
                }
            }
        }
    }
}

enum class RelatedWordFilter(val label: String) {
    ALL("All"),
    COLLOCATIONS("Collocations"),
    CATEGORIES("Meaning Groups")
}

/**
 * Offline-first repository for the 694-set EPS-TOPIK "관계 있는" (Related Words & Associations)
 * dataset stored in `assets/gwange_related_words.json`.
 */
object RelatedWordsRepository {
    private const val ASSET_FILE = "gwange_related_words.json"

    @Volatile
    private var cachedEntries: List<RelatedWordEntry>? = null
    private val loadLock = Any()

    suspend fun loadAll(context: Context): List<RelatedWordEntry> {
        cachedEntries?.let { return it }
        return withContext(Dispatchers.IO) {
            cachedEntries?.let { return@withContext it }
            val appCtx = context.applicationContext
            val parsed = try {
                val raw = appCtx.assets.open(ASSET_FILE).use { stream ->
                    BufferedReader(InputStreamReader(stream, Charsets.UTF_8), 32 * 1024).use { it.readText() }
                }
                parseJson(raw)
            } catch (_: Exception) {
                emptyList()
            }
            synchronized(loadLock) {
                cachedEntries?.let { return@withContext it }
                if (parsed.isNotEmpty()) {
                    cachedEntries = parsed
                }
            }
            parsed
        }
    }

    fun filterEntries(
        entries: List<RelatedWordEntry>,
        filter: RelatedWordFilter,
        query: String
    ): List<RelatedWordEntry> {
        val typeFiltered = when (filter) {
            RelatedWordFilter.ALL -> entries
            RelatedWordFilter.COLLOCATIONS -> entries.filter { it.hasPhrases }
            RelatedWordFilter.CATEGORIES -> entries.filter { !it.hasPhrases }
        }
        val q = query.trim().lowercase()
        if (q.isEmpty()) return typeFiltered
        val numQuery = q.removePrefix("#").toIntOrNull()
        return typeFiltered.filter { entry ->
            (numQuery != null && entry.number == numQuery) || entry.searchLower.contains(q)
        }
    }

    /**
     * Generates 4 distinct Korean answer options for [target], preferring distractors from the
     * same association style (collocation vs meaning group) for authentic EPS-TOPIK drills.
     */
    fun generateQuizOptions(
        target: RelatedWordEntry,
        allEntries: List<RelatedWordEntry>,
        seed: Long
    ): List<RelatedAnswer> {
        val rng = Random(seed)
        val sameType = allEntries
            .asSequence()
            .filter { it.hasPhrases == target.hasPhrases && !it.correctAnswer.korean.equals(target.correctAnswer.korean, ignoreCase = true) }
            .distinctBy { it.correctAnswer.korean }
            .toMutableList()
            .apply { shuffle(rng) }

        val distractors = ArrayList<RelatedAnswer>(3)
        for (candidate in sameType) {
            if (distractors.size >= 3) break
            distractors.add(candidate.correctAnswer)
        }

        if (distractors.size < 3) {
            val seenKo = (distractors.map { it.korean } + target.correctAnswer.korean).toHashSet()
            val fallback = allEntries
                .asSequence()
                .filter { seenKo.add(it.correctAnswer.korean) }
                .toMutableList()
                .apply { shuffle(rng) }
            for (candidate in fallback) {
                if (distractors.size >= 3) break
                distractors.add(candidate.correctAnswer)
            }
        }

        val options = ArrayList<RelatedAnswer>(4)
        options.add(target.correctAnswer)
        options.addAll(distractors.take(3))
        options.shuffle(rng)
        return options
    }

    fun parseJson(rawJson: String): List<RelatedWordEntry> {
        return try {
            val arr = JSONArray(rawJson)
            val out = ArrayList<RelatedWordEntry>(arr.length())
            for (i in 0 until arr.length()) {
                val obj = arr.optJSONObject(i) ?: continue
                parseEntry(obj, i + 1)?.let { out.add(it) }
            }
            out
        } catch (_: Exception) {
            emptyList()
        }
    }

    fun clearMemoryCacheForTest() {
        synchronized(loadLock) {
            cachedEntries = null
        }
    }

    private fun parseEntry(obj: JSONObject, fallbackNumber: Int): RelatedWordEntry? {
        val answerObj = obj.optJSONObject("correct_answer") ?: return null
        val answerKo = answerObj.optString("korean", "").trim()
        if (answerKo.isEmpty()) return null

        val wordsArr = obj.optJSONArray("words") ?: return null
        val words = ArrayList<RelatedWordClue>(wordsArr.length())
        for (i in 0 until wordsArr.length()) {
            val w = wordsArr.optJSONObject(i) ?: continue
            val ko = w.optString("korean", "").trim()
            if (ko.isEmpty()) continue
            val phraseObj = w.optJSONObject("phrase")
            val phrase = if (phraseObj != null) {
                val pKo = phraseObj.optString("korean", "").trim()
                if (pKo.isNotEmpty()) {
                    RelatedPhrase(
                        korean = pKo,
                        english = phraseObj.optString("english", "").trim(),
                        nepali = phraseObj.optString("nepali", "").trim()
                    )
                } else {
                    null
                }
            } else {
                null
            }
            words.add(
                RelatedWordClue(
                    korean = ko,
                    english = w.optString("english", "").trim(),
                    nepali = w.optString("nepali", "").trim(),
                    phrase = phrase
                )
            )
        }
        if (words.isEmpty()) return null

        return RelatedWordEntry(
            number = obj.optInt("number", fallbackNumber),
            words = words,
            correctAnswer = RelatedAnswer(
                korean = answerKo,
                english = answerObj.optString("english", "").trim(),
                nepali = answerObj.optString("nepali", "").trim()
            )
        )
    }
}
