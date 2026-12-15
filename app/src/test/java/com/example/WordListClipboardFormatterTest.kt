package com.example

import com.example.data.VocabularyData
import com.example.model.VocabularyWord
import com.example.ui.screens.formatWordsForClipboard
import org.junit.Assert.assertEquals
import org.junit.Test

class WordListClipboardFormatterTest {

    @Test
    fun formatWordsForClipboard_writesMultiMeaningWordsOncePerLine() {
        val sample = VocabularyData.body.filter {
            it.id in setOf("bd_4", "bd_13", "bd_15", "bd_16", "bd_23", "bd_24")
        }

        val formatted = formatWordsForClipboard(sample)
        val expected = listOf(
            "얼굴 / 낯 - face - अनुहार",
            "목 - neck / throat - घाँटी",
            "가슴 - chest / breast - छाती",
            "등 - back - ढाड / पिठ्युँ",
            "배 - abdomen / belly - पेट",
            "허리 - waist / lower back - कम्मर"
        ).joinToString("\n")

        assertEquals(expected, formatted)
    }

    @Test
    fun formatWordsForClipboard_mergesDuplicateKoreanEntriesWithoutRepeatingWord() {
        val words = listOf(
            VocabularyWord(
                id = "w1",
                categoryId = "body",
                koreanRaw = "배",
                koreanWords = listOf("배"),
                englishMeaning = "abdomen",
                englishMeanings = listOf("abdomen"),
                nepaliMeaning = "पेट",
                nepaliMeanings = listOf("पेट"),
                romanization = "",
                emoji = ""
            ),
            VocabularyWord(
                id = "w2",
                categoryId = "body",
                koreanRaw = "배",
                koreanWords = listOf("배"),
                englishMeaning = "belly",
                englishMeanings = listOf("belly"),
                nepaliMeaning = "पेट / भुँडी",
                nepaliMeanings = listOf("पेट", "भुँडी"),
                romanization = "",
                emoji = ""
            )
        )

        assertEquals("배 - abdomen / belly - पेट / भुँडी", formatWordsForClipboard(words))
    }

    @Test
    fun formatWordsForClipboard_bodyCategoryHasExactSingleLinePerBodyWord() {
        val lines = formatWordsForClipboard(VocabularyData.body).lines()
        assertEquals(VocabularyData.body.size, lines.size)
        assertEquals(1, lines.count { it.startsWith("목 - ") })
        assertEquals(1, lines.count { it.startsWith("등 - ") })
    }
}
