package com.example

import com.example.data.ShadowingCategory
import com.example.data.ShadowingPassagesRepository
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class ShadowingPassagesRepositoryTest {

    @Test
    fun generatesOverTwoThousandFourHundredUniqueBigPassages() {
        val all = ShadowingPassagesRepository.getAllPassages()
        assertTrue("Expected >= 2,400 passages, got ${all.size}", all.size >= 2400)

        val uniqueIds = all.map { it.id }.toSet()
        assertEquals("Passage IDs must be unique", all.size, uniqueIds.size)

        all.forEachIndexed { idx, p ->
            assertEquals("Numbering should stay sequential", idx + 1, p.number)
            assertTrue("Korean text blank for ${p.id}", p.korean.isNotBlank())
            assertTrue("English text blank for ${p.id}", p.english.isNotBlank())
            assertTrue("Nepali text blank for ${p.id}", p.nepali.isNotBlank())
            assertTrue("Expected multi-sentence passage for ${p.id}", p.sentences.size >= 4)
        }
    }

    @Test
    fun coversFiftyCountriesAndSupportsSearch() {
        val countries = ShadowingPassagesRepository.getByCategory(ShadowingCategory.COUNTRIES)
        val distinctCountries = countries.mapNotNull { it.countryTag }.toSet()
        assertEquals("Expected 50 distinct countries", 50, distinctCountries.size)

        val nepalMatches = ShadowingPassagesRepository.searchPassages("Nepal", ShadowingCategory.COUNTRIES)
        assertTrue("Expected 18 Nepal passages, got ${nepalMatches.size}", nepalMatches.size == 18)

        val japanMatches = ShadowingPassagesRepository.searchPassages("일본")
        assertTrue("Expected Japanese search matches", japanMatches.isNotEmpty())
    }

    @Test
    fun randomPassageNeverRepeatsExcludedId() {
        val rng = Random(42)
        val first = ShadowingPassagesRepository.getRandomPassage(ShadowingCategory.INTRODUCTIONS, random = rng)
        repeat(30) {
            val next = ShadowingPassagesRepository.getRandomPassage(
                category = ShadowingCategory.INTRODUCTIONS,
                excludeId = first.id,
                random = rng
            )
            assertNotEquals("Random passage must exclude current id", first.id, next.id)
            assertEquals(ShadowingCategory.INTRODUCTIONS, next.category)
        }
    }

    @Test
    fun avoidsDoubleTopicParticleOrInvalidEulReulE() {
        val all = ShadowingPassagesRepository.getAllPassages()
        for (p in all) {
            assertFalse("Found를에 particle glitch in ${p.id}", p.korean.contains("를에"))
            assertFalse("Found을에 particle glitch in ${p.id}", p.korean.contains("을에"))
            assertFalse("Found 고향은 ... 은 glitch in ${p.id}", p.korean.contains("고향은 ") && p.korean.contains("은 자연이"))
        }
    }
}
