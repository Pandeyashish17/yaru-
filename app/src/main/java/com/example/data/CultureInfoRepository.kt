package com.example.data

import android.content.Context
import android.util.JsonReader
import android.util.LruCache
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.FileNotFoundException
import java.io.InputStreamReader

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

data class CultureChapterSummary(
    val chapterNumber: Int,
    val title: String,
    val titleNepali: String = "",
    val titleEnglish: String = "",
    val wordCount: Int = 0,
    val preview: String = ""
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

    private const val INDEX_ASSET = "culture_info_index.json"
    private const val CHAPTER_DIR = "culture"

    @Volatile
    private var cachedIndex: List<CultureChapterSummary>? = null

    @Volatile
    private var cachedAllChapters: List<CultureInfoChapter>? = null

    private val chapterCache = object : LruCache<Int, CultureInfoChapter>(16) {}

    /**
     * Ultra-fast lightweight index (~21 KB) for the Culture & Information chapter list screen.
     * Avoids parsing 6.7 MB of word-by-word breakdowns just to show 60 titles.
     */
    suspend fun loadIndex(context: Context): List<CultureChapterSummary> {
        cachedIndex?.let { return it }
        return withContext(Dispatchers.IO) {
            cachedIndex?.let { return@withContext it }
            val parsed = try {
                context.applicationContext.assets.open(INDEX_ASSET).use { stream ->
                    JsonReader(InputStreamReader(stream, Charsets.UTF_8)).use { reader ->
                        parseIndex(reader)
                    }
                }
            } catch (_: FileNotFoundException) {
                emptyList()
            } catch (_: Exception) {
                emptyList()
            }
            if (parsed.isNotEmpty()) {
                cachedIndex = parsed
            }
            parsed
        }
    }

    /**
     * Loads a single chapter JSON (~100 KB) on demand with streaming JsonReader + LRU cache.
     */
    suspend fun findChapter(context: Context, chapterNumber: Int): CultureInfoChapter? {
        synchronized(chapterCache) { chapterCache.get(chapterNumber) }?.let { return it }
        cachedAllChapters?.firstOrNull { it.chapterNumber == chapterNumber }?.let { ch ->
            synchronized(chapterCache) { chapterCache.put(chapterNumber, ch) }
            return ch
        }
        return withContext(Dispatchers.IO) {
            synchronized(chapterCache) { chapterCache.get(chapterNumber) }?.let { return@withContext it }
            val parsed = try {
                context.applicationContext.assets.open("$CHAPTER_DIR/ch_$chapterNumber.json").use { stream ->
                    JsonReader(InputStreamReader(stream, Charsets.UTF_8)).use { reader ->
                        parseSingleChapter(reader, chapterNumber)
                    }
                }
            } catch (_: FileNotFoundException) {
                null
            } catch (_: Exception) {
                null
            }
            if (parsed != null) {
                synchronized(chapterCache) { chapterCache.put(chapterNumber, parsed) }
            }
            parsed
        }
    }

    /**
     * Loads all 60 chapters (used by background search indexing and validation tests).
     * UI list/detail screens should prefer [loadIndex] and [findChapter].
     */
    suspend fun loadAll(context: Context): List<CultureInfoChapter> {
        cachedAllChapters?.let { return it }
        return withContext(Dispatchers.IO) {
            cachedAllChapters?.let { return@withContext it }
            val appCtx = context.applicationContext
            val idxList = cachedIndex ?: try {
                appCtx.assets.open(INDEX_ASSET).use { stream ->
                    JsonReader(InputStreamReader(stream, Charsets.UTF_8)).use { parseIndex(it) }
                }.also { if (it.isNotEmpty()) cachedIndex = it }
            } catch (_: Exception) {
                emptyList()
            }

            val nums = if (idxList.isNotEmpty()) idxList.map { it.chapterNumber } else (1..60).toList()
            val out = ArrayList<CultureInfoChapter>(nums.size)
            for (n in nums) {
                val cached = synchronized(chapterCache) { chapterCache.get(n) }
                if (cached != null) {
                    out.add(cached)
                    continue
                }
                val ch = try {
                    appCtx.assets.open("$CHAPTER_DIR/ch_$n.json").use { stream ->
                        JsonReader(InputStreamReader(stream, Charsets.UTF_8)).use { parseSingleChapter(it, n) }
                    }
                } catch (_: Exception) {
                    null
                }
                if (ch != null) {
                    out.add(ch)
                }
            }
            val sorted = out.sortedBy { it.chapterNumber }
            if (sorted.isNotEmpty()) {
                cachedAllChapters = sorted
            }
            sorted
        }
    }

    private fun parseIndex(reader: JsonReader): List<CultureChapterSummary> {
        val list = ArrayList<CultureChapterSummary>(60)
        reader.beginArray()
        while (reader.hasNext()) {
            var num = 0
            var title = ""
            var titleNepali = ""
            var titleEnglish = ""
            var wordCount = 0
            var preview = ""
            reader.beginObject()
            while (reader.hasNext()) {
                when (reader.nextName()) {
                    "chapterNumber" -> num = reader.nextInt()
                    "title" -> title = reader.nextStringSafe()
                    "titleNepali" -> titleNepali = reader.nextStringSafe()
                    "titleEnglish" -> titleEnglish = reader.nextStringSafe()
                    "wordCount" -> wordCount = reader.nextInt()
                    "preview" -> preview = reader.nextStringSafe()
                    else -> reader.skipValue()
                }
            }
            reader.endObject()
            if (num > 0) {
                list.add(
                    CultureChapterSummary(
                        chapterNumber = num,
                        title = title,
                        titleNepali = titleNepali,
                        titleEnglish = titleEnglish,
                        wordCount = wordCount,
                        preview = preview
                    )
                )
            }
        }
        reader.endArray()
        return list.sortedBy { it.chapterNumber }
    }

    private fun parseSingleChapter(reader: JsonReader, fallbackNumber: Int): CultureInfoChapter {
        var chapterNumber = fallbackNumber
        var title = ""
        var titleNepali = ""
        var titleEnglish = ""
        var koreanPassage = ""
        var nepaliTranslation = ""
        var englishTranslation = ""
        var wordByWordNepali = ""
        var wordCount = -1
        var sentences: List<CultureSentence> = emptyList()
        var words: List<CultureWordBreakdown> = emptyList()

        reader.beginObject()
        while (reader.hasNext()) {
            when (reader.nextName()) {
                "chapterNumber" -> chapterNumber = reader.nextInt()
                "title" -> title = reader.nextStringSafe()
                "titleNepali" -> titleNepali = reader.nextStringSafe()
                "titleEnglish" -> titleEnglish = reader.nextStringSafe()
                "koreanPassage" -> koreanPassage = reader.nextStringSafe()
                "nepaliTranslation" -> nepaliTranslation = reader.nextStringSafe()
                "englishTranslation" -> englishTranslation = reader.nextStringSafe()
                "wordByWordNepali" -> wordByWordNepali = reader.nextStringSafe()
                "wordCount" -> wordCount = reader.nextInt()
                "sentences" -> sentences = parseSentences(reader)
                "words" -> words = parseWords(reader)
                else -> reader.skipValue()
            }
        }
        reader.endObject()

        return CultureInfoChapter(
            chapterNumber = chapterNumber,
            title = title,
            koreanPassage = koreanPassage,
            nepaliTranslation = nepaliTranslation,
            wordCount = if (wordCount >= 0) wordCount else words.size,
            words = words,
            titleNepali = titleNepali,
            titleEnglish = titleEnglish,
            wordByWordNepali = wordByWordNepali,
            englishTranslation = englishTranslation,
            sentences = sentences
        )
    }

    private fun parseSentences(reader: JsonReader): List<CultureSentence> {
        val list = ArrayList<CultureSentence>(8)
        reader.beginArray()
        var idxCounter = 0
        while (reader.hasNext()) {
            idxCounter++
            var index = idxCounter
            var korean = ""
            var nepali = ""
            var english = ""
            reader.beginObject()
            while (reader.hasNext()) {
                when (reader.nextName()) {
                    "index" -> index = reader.nextInt()
                    "korean" -> korean = reader.nextStringSafe()
                    "nepali" -> nepali = reader.nextStringSafe()
                    "english" -> english = reader.nextStringSafe()
                    else -> reader.skipValue()
                }
            }
            reader.endObject()
            list.add(CultureSentence(index = index, korean = korean, nepali = nepali, english = english))
        }
        reader.endArray()
        return list
    }

    private fun parseWords(reader: JsonReader): List<CultureWordBreakdown> {
        val list = ArrayList<CultureWordBreakdown>(96)
        reader.beginArray()
        while (reader.hasNext()) {
            var word = ""
            var base = ""
            var nepali = ""
            var particle = ""
            var particleNote = ""
            var particleGrammarId = ""
            var particleGrammarTitle = ""
            var grammar = ""
            var grammarNote = ""
            var grammarId = ""
            var grammarTitle = ""
            var english = ""
            var baseNepali = ""
            var baseEnglish = ""
            var sentenceIndex = 0
            var note = ""
            var morphemes: List<CultureMorpheme> = emptyList()
            reader.beginObject()
            while (reader.hasNext()) {
                when (reader.nextName()) {
                    "word" -> word = reader.nextStringSafe()
                    "base" -> base = reader.nextStringSafe()
                    "nepali" -> nepali = reader.nextStringSafe()
                    "particle" -> particle = reader.nextStringSafe()
                    "particleNote" -> particleNote = reader.nextStringSafe()
                    "particleGrammarId" -> particleGrammarId = reader.nextStringSafe()
                    "particleGrammarTitle" -> particleGrammarTitle = reader.nextStringSafe()
                    "grammar" -> grammar = reader.nextStringSafe()
                    "grammarNote" -> grammarNote = reader.nextStringSafe()
                    "grammarId" -> grammarId = reader.nextStringSafe()
                    "grammarTitle" -> grammarTitle = reader.nextStringSafe()
                    "english" -> english = reader.nextStringSafe()
                    "baseNepali" -> baseNepali = reader.nextStringSafe()
                    "baseEnglish" -> baseEnglish = reader.nextStringSafe()
                    "sentenceIndex" -> sentenceIndex = reader.nextInt()
                    "note" -> note = reader.nextStringSafe()
                    "morphemes" -> morphemes = parseMorphemes(reader)
                    else -> reader.skipValue()
                }
            }
            reader.endObject()
            list.add(
                CultureWordBreakdown(
                    word = word,
                    base = base,
                    nepali = nepali,
                    particle = particle,
                    particleNote = particleNote,
                    particleGrammarId = particleGrammarId,
                    particleGrammarTitle = particleGrammarTitle,
                    grammar = grammar,
                    grammarNote = grammarNote,
                    grammarId = grammarId,
                    grammarTitle = grammarTitle,
                    english = english,
                    baseNepali = baseNepali,
                    baseEnglish = baseEnglish,
                    sentenceIndex = sentenceIndex,
                    note = note,
                    morphemes = morphemes
                )
            )
        }
        reader.endArray()
        return list
    }

    private fun parseMorphemes(reader: JsonReader): List<CultureMorpheme> {
        val list = ArrayList<CultureMorpheme>(4)
        reader.beginArray()
        while (reader.hasNext()) {
            var token = ""
            var meaning = ""
            var explanation = ""
            var grammarId = ""
            var grammarTitle = ""
            var canonicalMeaning = ""
            var isParticle = false
            var isGrammar = false
            reader.beginObject()
            while (reader.hasNext()) {
                when (reader.nextName()) {
                    "token" -> token = reader.nextStringSafe()
                    "meaning" -> meaning = reader.nextStringSafe()
                    "explanation" -> explanation = reader.nextStringSafe()
                    "grammarId" -> grammarId = reader.nextStringSafe()
                    "grammarTitle" -> grammarTitle = reader.nextStringSafe()
                    "canonicalMeaning" -> canonicalMeaning = reader.nextStringSafe()
                    "isParticle" -> isParticle = reader.nextBooleanSafe()
                    "isGrammar" -> isGrammar = reader.nextBooleanSafe()
                    else -> reader.skipValue()
                }
            }
            reader.endObject()
            list.add(
                CultureMorpheme(
                    token = token,
                    meaning = meaning,
                    explanation = explanation,
                    grammarId = grammarId,
                    grammarTitle = grammarTitle,
                    canonicalMeaning = canonicalMeaning,
                    isParticle = isParticle,
                    isGrammar = isGrammar
                )
            )
        }
        reader.endArray()
        return list
    }

    private fun JsonReader.nextStringSafe(): String {
        return when (peek()) {
            android.util.JsonToken.NULL -> {
                nextNull()
                ""
            }
            else -> nextString()
        }
    }

    private fun JsonReader.nextBooleanSafe(): Boolean {
        return when (peek()) {
            android.util.JsonToken.BOOLEAN -> nextBoolean()
            android.util.JsonToken.NULL -> {
                nextNull()
                false
            }
            else -> {
                skipValue()
                false
            }
        }
    }
}
