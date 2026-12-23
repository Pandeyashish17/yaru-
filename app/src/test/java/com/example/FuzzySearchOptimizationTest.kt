package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.DeepSearchEngine
import com.example.data.DeepSearchIndex
import com.example.data.FuzzyTextMatcher
import com.example.data.ScoredHit
import com.example.model.VocabularyWord
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class FuzzySearchOptimizationTest {

    private val context: Context by lazy { ApplicationProvider.getApplicationContext() }

    @Test
    fun englishTypoMatchingRecognizesMisspellingsAndGuardsNoise() {
        assertTrue(FuzzyTextMatcher.fuzzyTokenQuality("aple", "apple") > 0)
        assertTrue(FuzzyTextMatcher.fuzzyTokenQuality("appel", "apple") > 0)
        assertTrue(FuzzyTextMatcher.fuzzyTokenQuality("gramar", "grammar") > 0)
        assertTrue(FuzzyTextMatcher.fuzzyTokenQuality("wrok", "work") > 0)
        assertTrue(FuzzyTextMatcher.fuzzyTokenQuality("dgo", "dog") > 0)

        // Noise guards: 3-char and 4-char substitution noise should stay suppressed
        assertEquals(0, FuzzyTextMatcher.fuzzyTokenQuality("dog", "fog"))
        assertEquals(0, FuzzyTextMatcher.fuzzyTokenQuality("dog", "dig"))
        assertEquals(0, FuzzyTextMatcher.fuzzyTokenQuality("book", "look"))
        assertEquals(0, FuzzyTextMatcher.fuzzyTokenQuality("book", "cook"))
    }

    @Test
    fun hangulIncompleteJamoAndTyposMatchAccurately() {
        val gamsaJamo = FuzzyTextMatcher.decomposeHangulToJamo("감ㅅ")
        assertTrue(FuzzyTextMatcher.matchesIncompleteHangulJamo("감사합니다", gamsaJamo))
        assertTrue(FuzzyTextMatcher.matchesIncompleteHangulJamo("감삼다 감사합니다", gamsaJamo))

        val hangukJamo = FuzzyTextMatcher.decomposeHangulToJamo("한ㄱ")
        assertTrue(FuzzyTextMatcher.matchesIncompleteHangulJamo("한국어 공부", hangukJamo))

        // Syllable boundary guard: "가" alone should NOT match inside incomplete Jamo flow
        assertFalse(FuzzyTextMatcher.matchesIncompleteHangulJamo("강물", FuzzyTextMatcher.decomposeHangulToJamo("강ㅎ")))

        // Hangul typo tolerance
        assertTrue(FuzzyTextMatcher.fuzzyTokenQuality("감서", "감사") > 0)
        assertTrue(FuzzyTextMatcher.fuzzyTokenQuality("사가", "사과") > 0)
        assertTrue(FuzzyTextMatcher.fuzzyTokenQuality("감사함니다", "감사합니다") > 0)
        assertEquals(0, FuzzyTextMatcher.fuzzyTokenQuality("가다", "거다"))
    }

    @Test
    fun nepaliNormalizationHandlesCommonSpellingVariationsAndPreservesLength() {
        val q = "पानि"
        val orig = "पानी"
        assertEquals(orig.length, FuzzyTextMatcher.normalizeNepaliPreservingLength(orig).length)
        assertEquals(
            FuzzyTextMatcher.normalizeNepaliPreservingLength(q),
            FuzzyTextMatcher.normalizeNepaliPreservingLength(orig)
        )
        assertEquals(
            FuzzyTextMatcher.normalizeNepaliPreservingLength("सान्ति"),
            FuzzyTextMatcher.normalizeNepaliPreservingLength("शान्ति")
        )
        assertEquals(
            FuzzyTextMatcher.normalizeNepaliPreservingLength("धन्यबाद"),
            FuzzyTextMatcher.normalizeNepaliPreservingLength("धन्यवाद")
        )
    }

    @Test
    fun bucketSortMatchesStandardDescendingScoreThenTieLength() {
        val items = (0 until 320).map { i ->
            val score = (i * 17) % 140
            val tieLen = (i * 31) % 50
            ScoredHit(score = score, tieLen = tieLen, item = i)
        }

        val bucketSorted = DeepSearchIndex.unwrapSorted(items.toMutableList())
        val standardSorted = items
            .sortedWith(compareByDescending<ScoredHit<Int>> { it.score }.thenBy { it.tieLen })
            .map { it.item }

        assertEquals(standardSorted.size, bucketSorted.size)
        for (i in standardSorted.indices) {
            assertEquals(items[standardSorted[i]].score, items[bucketSorted[i]].score)
            assertEquals(items[standardSorted[i]].tieLen, items[bucketSorted[i]].tieLen)
        }
    }

    private fun runDeep(query: String, sampleVocab: List<VocabularyWord>) = runBlocking {
        DeepSearchEngine.search(
            context = context,
            rawQuery = query,
            allVocabulary = sampleVocab,
            allGrammar = emptyList(),
            everydayWordsInput = emptyList(),
            antonymsInput = emptyList(),
            synonymsInput = emptyList(),
            homonymsInput = emptyList(),
            multiMeaningsInput = emptyList(),
            extendedVerbsInput = emptyList()
        )
    }

    @Test
    fun deepSearchEngineFindsTyposIncompleteHangulAndNepaliVariantsWhilePrioritizingExact() {
        val sampleVocab = listOf(
            VocabularyWord(
                id = "v_apple",
                categoryId = "fruits",
                koreanRaw = "사과",
                koreanWords = listOf("사과"),
                englishMeaning = "Apple",
                englishMeanings = listOf("Apple"),
                nepaliMeaning = "स्याउ",
                nepaliMeanings = listOf("स्याउ"),
                romanization = "[sa-gwa]",
                emoji = "🍎"
            ),
            VocabularyWord(
                id = "v_water",
                categoryId = "drinks",
                koreanRaw = "물",
                koreanWords = listOf("물"),
                englishMeaning = "Water",
                englishMeanings = listOf("Water"),
                nepaliMeaning = "पानी",
                nepaliMeanings = listOf("पानी"),
                romanization = "[mul]",
                emoji = "💧"
            ),
            VocabularyWord(
                id = "v_thanks",
                categoryId = "greetings",
                koreanRaw = "감사합니다",
                koreanWords = listOf("감사합니다"),
                englishMeaning = "Thank you",
                englishMeanings = listOf("Thank you"),
                nepaliMeaning = "धन्यवाद",
                nepaliMeanings = listOf("धन्यवाद"),
                romanization = "[gam-sa-ham-ni-da]",
                emoji = "🙏"
            ),
            VocabularyWord(
                id = "v_maple",
                categoryId = "nature",
                koreanRaw = "단풍",
                koreanWords = listOf("단풍"),
                englishMeaning = "Maple",
                englishMeanings = listOf("Maple"),
                nepaliMeaning = "मेपल",
                nepaliMeanings = listOf("मेपल"),
                romanization = "[dan-pung]",
                emoji = "🍁"
            )
        )

        val typoRes = runDeep("aple", sampleVocab)
        assertTrue("Expected Apple hit for typo 'aple'", typoRes.vocabularyWords.any { it.id == "v_apple" })

        val exactApple = runDeep("Apple", sampleVocab)
        assertEquals("v_apple", exactApple.vocabularyWords.firstOrNull()?.id)

        val incompleteJamoRes = runDeep("감ㅅ", sampleVocab)
        assertTrue("Expected 감사합니다 for incomplete '감ㅅ'", incompleteJamoRes.vocabularyWords.any { it.id == "v_thanks" })

        val nepaliVariantRes = runDeep("पानि", sampleVocab)
        assertTrue("Expected पानी for 'पानि'", nepaliVariantRes.vocabularyWords.any { it.id == "v_water" })

        // Library book exclusion still strictly preserved even with fuzzy enabled
        val excludedBookRes = runDeep("Ashish language institute", sampleVocab)
        assertEquals(0, excludedBookRes.totalCount)
    }
}
