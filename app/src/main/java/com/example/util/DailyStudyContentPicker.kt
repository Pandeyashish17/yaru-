package com.example.util

import android.content.Context
import com.example.data.BookMeaningsDataLoader
import com.example.data.GrammarAssetDataLoader
import com.example.model.BookWord
import com.example.model.GrammarItem
import java.util.Calendar

data class DailyLessonNotification(
    val title: String,
    val summary: String,
    val bigText: String
)

object DailyStudyContentPicker {

    fun dayOfYearSeed(nowMillis: Long = System.currentTimeMillis()): Int {
        val cal = Calendar.getInstance().apply { timeInMillis = nowMillis }
        return cal.get(Calendar.YEAR) * 366 + cal.get(Calendar.DAY_OF_YEAR)
    }

    fun pickWordOfTheDay(
        context: Context,
        daySeed: Int = dayOfYearSeed()
    ): DailyLessonNotification {
        val words = BookMeaningsDataLoader.loadAllUniqueBookWords(context.applicationContext)
            .filter { it.korean.isNotBlank() && (it.english.isNotBlank() || it.nepali.isNotBlank()) }

        val grammarItems = GrammarAssetDataLoader.loadAllGrammarData(context.applicationContext)
        val selectedWord = pickRichWord(words, daySeed)
            ?: return DailyLessonNotification(
                title = "Word of the Day · 안녕하세요",
                summary = "Hello • नमस्ते",
                bigText = "English: Hello\nनेपाली: नमस्ते\n\nExample: 안녕하세요, 만나서 반가워요.\nनमस्ते, भेटेर खुसी लाग्यो।"
            )

        val examplePair = findExampleContainingWord(selectedWord.korean, grammarItems)
        return formatWordNotification(selectedWord, examplePair)
    }

    fun pickGrammarOfTheDay(
        context: Context,
        daySeed: Int = dayOfYearSeed()
    ): DailyLessonNotification {
        val grammarItems = GrammarAssetDataLoader.loadAllGrammarData(context.applicationContext)
            .filter {
                it.koreanWord.isNotBlank() &&
                    (it.primaryEnglishMeaning.isNotBlank() || it.primaryNepaliMeaning.isNotBlank())
            }

        val selected = if (grammarItems.isNotEmpty()) {
            grammarItems[daySeed.mod(grammarItems.size)]
        } else {
            return DailyLessonNotification(
                title = "Grammar of the Day · V/A + 아요/어요/해요",
                summary = "Polite present tense • विनम्र वर्तमान काल",
                bigText = "English: Polite present tense\nनेपाली: विनम्र वर्तमान काल\n\nExample: 저는 매일 한국어를 공부해요.\nम हरेक दिन कोरियन भाषा पढ्छु।"
            )
        }

        return formatGrammarNotification(selected)
    }

    internal fun formatWordNotification(
        word: BookWord,
        example: Pair<String, String>?
    ): DailyLessonNotification {
        val en = word.english.ifBlank { "—" }
        val ne = word.nepali.ifBlank { "—" }
        val summary = buildSummary(word.english, word.nepali)
        val bigText = buildString {
            append("English: ").append(en)
            append("\nनेपाली: ").append(ne)
            if (example != null && example.first.isNotBlank()) {
                append("\n\nExample: ").append(example.first)
                if (example.second.isNotBlank()) {
                    append("\n").append(example.second)
                }
            }
        }
        return DailyLessonNotification(
            title = "Word of the Day · ${word.korean}",
            summary = summary,
            bigText = bigText
        )
    }

    internal fun formatGrammarNotification(item: GrammarItem): DailyLessonNotification {
        val en = item.primaryEnglishMeaning.ifBlank { "—" }
        val ne = item.primaryNepaliMeaning.ifBlank { "—" }
        val summary = buildSummary(item.primaryEnglishMeaning, item.primaryNepaliMeaning)
        val example = item.examples.firstOrNull { it.korean.isNotBlank() }
        val bigText = buildString {
            append("English: ").append(en)
            append("\nनेपाली: ").append(ne)
            if (example != null) {
                append("\n\nExample: ").append(example.korean)
                if (example.nepali.isNotBlank()) {
                    append("\n").append(example.nepali)
                }
            }
        }
        return DailyLessonNotification(
            title = "Grammar of the Day · ${item.koreanWord}",
            summary = summary,
            bigText = bigText
        )
    }

    private fun buildSummary(en: String, ne: String): String {
        return when {
            en.isNotBlank() && ne.isNotBlank() -> "$en • $ne"
            en.isNotBlank() -> en
            else -> ne
        }
    }

    private fun pickRichWord(words: List<BookWord>, daySeed: Int): BookWord? {
        if (words.isEmpty()) return null
        val preferred = words.filter { it.english.isNotBlank() && it.nepali.isNotBlank() && it.korean.length in 1..6 }
        val pool = preferred.ifEmpty { words }
        return pool[daySeed.mod(pool.size)]
    }

    private fun findExampleContainingWord(
        koreanWord: String,
        grammarItems: List<GrammarItem>
    ): Pair<String, String>? {
        val needle = koreanWord.trim().removeSuffix("다")
        if (needle.length < 2) return null
        for (item in grammarItems) {
            for (ex in item.examples) {
                if (ex.korean.contains(needle) && ex.korean.length <= 72) {
                    return ex.korean to ex.nepali
                }
            }
        }
        return null
    }
}
