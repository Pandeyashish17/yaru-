package com.example

import com.example.data.EarMinimalPairMatcher
import com.example.data.EarPairGroup
import com.example.data.EarPairItem
import com.example.data.EarTrainingCategory
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class EarMinimalPairMatcherTest {

    private fun item(id: String, ko: String, spoken: String = "[$ko]") = EarPairItem(
        id = id,
        korean = ko,
        spoken = spoken,
        roman = "",
        english = ko,
        nepali = ko,
        exampleKo = "",
        exampleEn = "",
        exampleNe = ""
    )

    @Test
    fun soundDistanceRejectsDifferentLengthsAndUnrelatedWords() {
        assertTrue(EarMinimalPairMatcher.soundDistance("달", "탈") <= 2)
        assertTrue(EarMinimalPairMatcher.soundDistance("달", "딸") <= 2)
        assertTrue(EarMinimalPairMatcher.soundDistance("사다", "싸다") <= 2)
        assertTrue(EarMinimalPairMatcher.soundDistance("개", "게") <= 2)
        assertTrue(EarMinimalPairMatcher.soundDistance("사람", "사랑") <= 2)
        assertTrue(EarMinimalPairMatcher.soundDistance("엄마", "얼마") <= 2)
        assertEquals(99, EarMinimalPairMatcher.soundDistance("달", "타이어"))
        assertEquals(99, EarMinimalPairMatcher.soundDistance("귀", "방귀를 뀌다"))
        assertEquals(99, EarMinimalPairMatcher.soundDistance("사다", "김치"))
    }

    @Test
    fun buildCloseOptionsNeverInjectsUnrelatedWords() {
        val target = item("1", "사다")
        val twin = item("2", "싸다")
        val unrelated = item("3", "병원")
        val group = EarPairGroup(
            id = "g1",
            number = 1,
            category = EarTrainingCategory.PLAIN_ASP_TENSE,
            contrastLabel = "ㅅ · ㅆ",
            title = "사다 vs 싸다",
            tipEnglish = "",
            tipNepali = "",
            items = listOf(target, twin)
        )
        val extraReal = listOf(target, twin, unrelated, item("4", "자다"))
        val opts = EarMinimalPairMatcher.buildCloseOptions(target, group, extraReal, Random(7))
        assertTrue("Options must contain target", opts.any { it.korean == "사다" })
        assertTrue("Options must contain minimal pair twin 싸다", opts.any { it.korean == "싸다" })
        assertTrue("Options must NEVER contain unrelated 병원", opts.none { it.korean == "병원" })
    }

    @Test
    fun soundChangeGeneratesExactPronunciationTrap() {
        val target = item("sc1", "국물", spoken = "[궁물]")
        val group = EarPairGroup(
            id = "sc_g",
            number = 1,
            category = EarTrainingCategory.SOUND_CHANGE,
            contrastLabel = "ㄱ+ㅁ → ㅇ",
            title = "국물",
            tipEnglish = "",
            tipNepali = "",
            items = listOf(target, item("sc2", "박물관", spoken = "[방물관]"))
        )
        val opts = EarMinimalPairMatcher.buildCloseOptions(target, group, emptyList(), Random(3))
        assertEquals("Expected 4 identical-looking options", 4, opts.size)
        assertTrue("Must include target 국물", opts.any { it.korean == "국물" })
        assertTrue("Must include spoken trap 궁물", opts.any { it.korean == "궁물" })
        assertTrue("Must NOT include unrelated 박물관", opts.none { it.korean == "박물관" })
        opts.forEach { o ->
            assertEquals("All options must have same 2-syllable length", 2, o.korean.length)
        }
    }
}
