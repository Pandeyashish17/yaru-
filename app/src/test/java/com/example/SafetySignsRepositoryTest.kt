package com.example

import com.example.data.SafetySignCategory
import com.example.data.SafetySignsRepository
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SafetySignsRepositoryTest {

    @Test
    fun allSignsAreUniqueAndCompleteInThreeLanguages() {
        val signs = SafetySignsRepository.getAllSigns()
        assertTrue("Expected at least 260 signs, found ${signs.size}", signs.size >= 260)

        val uniqueIds = signs.map { it.id }.toSet()
        assertEquals("Sign IDs must be unique", signs.size, uniqueIds.size)

        for (sign in signs) {
            assertTrue("Blank shortKo for ${sign.id}", sign.shortKo.isNotBlank())
            assertTrue("Blank shortEn for ${sign.id}", sign.shortEn.isNotBlank())
            assertTrue("Blank shortNe for ${sign.id}", sign.shortNe.isNotBlank())
            assertTrue("Blank descKo for ${sign.id}", sign.descKo.isNotBlank())
            assertTrue("Blank descEn for ${sign.id}", sign.descEn.isNotBlank())
            assertTrue("Blank descNe for ${sign.id}", sign.descNe.isNotBlank())
        }
    }

    @Test
    fun allCategoriesHaveSignsAndSearchWorksInAllLanguages() {
        for (cat in SafetySignCategory.entries) {
            val count = SafetySignsRepository.countByCategory(cat)
            assertTrue("Category $cat should have signs", count > 0)
        }

        // English search
        assertTrue(SafetySignsRepository.searchSigns("smoking").any { it.id == "PRO-01" })
        assertTrue(SafetySignsRepository.searchSigns("fragile").any { it.shortEn.contains("Fragile") })

        // Korean search
        assertTrue(SafetySignsRepository.searchSigns("비상구").any { it.category == SafetySignCategory.EMERGENCY })
        assertTrue(SafetySignsRepository.searchSigns("안전모").any { it.category == SafetySignCategory.MANDATORY })

        // Nepali search
        assertTrue(SafetySignsRepository.searchSigns("धुम्रपान").any { it.id == "PRO-01" })
        assertTrue(SafetySignsRepository.searchSigns("आगो").isNotEmpty())
    }
}
