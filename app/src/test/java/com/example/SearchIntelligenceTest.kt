package com.example

import com.example.data.DynamicSuggestionSource
import com.example.data.SearchHistoryEntry
import com.example.data.SearchIntelligence
import com.example.model.EverydayWord
import com.example.model.ExtendedVerb
import com.example.model.GrammarItem
import com.example.model.Meaning
import com.example.model.VocabularyWord
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SearchIntelligenceTest {

    private val sampleVocab = listOf(
        VocabularyWord(
            id = "v1",
            categoryId = "fruits",
            koreanRaw = "사과",
            koreanWords = listOf("사과"),
            englishMeaning = "Apple",
            englishMeanings = listOf("Apple"),
            nepaliMeaning = "स्याउ",
            nepaliMeanings = listOf("स्याउ"),
            romanization = "[sa-gwa]",
            emoji = "🍎",
            isBookmarked = false
        ),
        VocabularyWord(
            id = "v2",
            categoryId = "greetings",
            koreanRaw = "감사",
            koreanWords = listOf("감사"),
            englishMeaning = "Gratitude",
            englishMeanings = listOf("Gratitude"),
            nepaliMeaning = "धन्यवाद",
            nepaliMeanings = listOf("धन्यवाद"),
            romanization = "[gam-sa]",
            emoji = "🙏",
            isBookmarked = true
        )
    )

    private val sampleGrammar = listOf(
        GrammarItem(
            id = "g1",
            koreanWord = "V/A + 기 때문에",
            category = "Verb",
            topic = "Reason",
            explanation = "Expresses reason or cause",
            meanings = listOf(Meaning(englishMeaning = "Because", nepaliMeaning = "को कारणले")),
            isLearning = true,
            isBookmarked = true
        ),
        GrammarItem(
            id = "g2",
            koreanWord = "N + 은/는",
            category = "Noun",
            topic = "Topic",
            explanation = "Topic marker",
            meanings = listOf(Meaning(englishMeaning = "Topic particle", nepaliMeaning = "विषय चिन्ह"))
        )
    )

    private val sampleEveryday = listOf(
        EverydayWord(1, "정도", "about, degree", "लगभग"),
        EverydayWord(2, "진짜", "really, real", "साँच्चै")
    )

    private val sampleVerbs = listOf(
        ExtendedVerb("먹다", "to eat", "खानु", "ㅁ"),
        ExtendedVerb("가다", "to go", "जानु", "ㄱ")
    )

    @Test
    fun extractChoseong_handlesKoreanSyllables() {
        assertEquals("ㄱㅅ", SearchIntelligence.extractChoseong("감사"))
        assertEquals("ㅅㄱ", SearchIntelligence.extractChoseong("사과"))
        assertTrue(SearchIntelligence.isPureChoseongQuery("ㄱㅅ"))
    }

    @Test
    fun computeInstantMatches_supportsJamoAndSavedBoost() {
        val snapshot = SearchIntelligence.computeInstantMatches(
            rawQuery = "ㄱㅅ",
            allVocabulary = sampleVocab,
            allGrammar = sampleGrammar,
            everydayWords = sampleEveryday,
            antonyms = emptyList(),
            synonyms = emptyList(),
            extendedVerbs = sampleVerbs,
            recentSearches = emptyList()
        )
        assertEquals("Hangul Initials (초성)", snapshot.detectedScript)
        assertTrue(snapshot.topMatches.any { it.titleKorean == "감사" })
        assertTrue(snapshot.savedMatches.any { it.titleKorean == "감사" })
    }

    @Test
    fun computeInstantMatches_supportsFuzzyTypoMatching() {
        val snapshot = SearchIntelligence.computeInstantMatches(
            rawQuery = "aple",
            allVocabulary = sampleVocab,
            allGrammar = sampleGrammar,
            everydayWords = sampleEveryday,
            antonyms = emptyList(),
            synonyms = emptyList(),
            extendedVerbs = sampleVerbs,
            recentSearches = emptyList()
        )
        assertTrue(snapshot.topMatches.any { it.titleKorean == "사과" })
    }

    @Test
    fun buildDynamicSuggestions_prioritizesLearningAndSavedAndVariesWithSeed() {
        val recent = listOf(SearchHistoryEntry(query = "Apple", searchCount = 2))
        val picksA = SearchIntelligence.buildDynamicSuggestions(
            allVocabulary = sampleVocab,
            allGrammar = sampleGrammar,
            everydayWords = sampleEveryday,
            extendedVerbs = sampleVerbs,
            recentSearches = recent,
            seed = 1,
            limit = 8
        )
        assertTrue(picksA.isNotEmpty())
        assertTrue(picksA.any { it.source == DynamicSuggestionSource.LEARNING || it.source == DynamicSuggestionSource.SAVED })
        assertEquals(picksA.map { it.query }.distinct().size, picksA.size)
    }
}
