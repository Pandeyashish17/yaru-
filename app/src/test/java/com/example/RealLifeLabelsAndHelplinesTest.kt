package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.DeepSearchEngine
import com.example.data.HelplineCategory
import com.example.data.HelplinesRepository
import com.example.data.RealLifeLabelCategory
import com.example.data.RealLifeLabelsRepository
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class RealLifeLabelsAndHelplinesTest {

    private val context: Context by lazy { ApplicationProvider.getApplicationContext() }

    @Test
    fun realLifeDocumentsAreUniqueCompleteAndSearchableInThreeLanguages() {
        val docs = RealLifeLabelsRepository.getAllDocuments()
        assertTrue("Expected at least 10 documents", docs.size >= 10)
        assertEquals("Document IDs must be unique", docs.size, docs.map { it.id }.toSet().size)

        for (category in RealLifeLabelCategory.entries) {
            assertTrue(
                "Category $category should have documents",
                RealLifeLabelsRepository.countByCategory(category) > 0
            )
        }

        for (doc in docs) {
            assertTrue("Blank titleKo in ${doc.id}", doc.titleKo.isNotBlank())
            assertTrue("Blank titleEn in ${doc.id}", doc.titleEn.isNotBlank())
            assertTrue("Blank titleNe in ${doc.id}", doc.titleNe.isNotBlank())
            assertTrue("Blank sampleHeader in ${doc.id}", doc.sampleHeader.isNotBlank())
            assertTrue("Document ${doc.id} must have lines", doc.lines.isNotEmpty())
            for (line in doc.lines) {
                assertTrue("Blank line code in ${doc.id}", line.code.isNotBlank())
                assertTrue("Blank line korean in ${doc.id}", line.korean.isNotBlank())
                assertTrue("Blank line english in ${doc.id}", line.english.isNotBlank())
                assertTrue("Blank line nepali in ${doc.id}", line.nepali.isNotBlank())
            }
        }

        // Verify user-highlighted terms across medicine, pay stubs, bills, and bank forms
        assertTrue(RealLifeLabelsRepository.searchDocuments("식후 30분").isNotEmpty())
        assertTrue(RealLifeLabelsRepository.searchDocuments("1일 3회").isNotEmpty())
        assertTrue(RealLifeLabelsRepository.searchDocuments("실수령액").isNotEmpty())
        assertTrue(RealLifeLabelsRepository.searchDocuments("연장수당").isNotEmpty())
        assertTrue(RealLifeLabelsRepository.searchDocuments("기본급").isNotEmpty())
        assertTrue(RealLifeLabelsRepository.searchDocuments("공제").isNotEmpty())
        assertTrue(RealLifeLabelsRepository.searchDocuments("remittance").isNotEmpty())
    }

    @Test
    fun helplinesAreUniqueCompleteAndSearchableWithScripts() {
        val entries = HelplinesRepository.getAllEntries()
        assertTrue("Expected at least 10 helplines", entries.size >= 10)
        assertEquals("Helpline IDs must be unique", entries.size, entries.map { it.id }.toSet().size)

        for (category in HelplineCategory.entries) {
            assertTrue(
                "Category $category should have entries",
                HelplinesRepository.countByCategory(category) > 0
            )
        }

        for (entry in entries) {
            assertTrue("Blank number in ${entry.id}", entry.number.isNotBlank())
            assertTrue("Blank titleKo in ${entry.id}", entry.titleKo.isNotBlank())
            assertTrue("Blank titleEn in ${entry.id}", entry.titleEn.isNotBlank())
            assertTrue("Blank titleNe in ${entry.id}", entry.titleNe.isNotBlank())
            assertTrue("Blank hours in ${entry.id}", entry.hours.isNotBlank())
            assertTrue("Blank languages in ${entry.id}", entry.languages.isNotBlank())
            assertTrue("Helpline ${entry.id} must have scripts", entry.scripts.isNotEmpty())
            for (script in entry.scripts) {
                assertTrue("Blank situationEn in ${entry.id}", script.situationEn.isNotBlank())
                assertTrue("Blank scriptKo in ${entry.id}", script.scriptKo.isNotBlank())
                assertTrue("Blank scriptRoman in ${entry.id}", script.scriptRoman.isNotBlank())
                assertTrue("Blank scriptEn in ${entry.id}", script.scriptEn.isNotBlank())
                assertTrue("Blank scriptNe in ${entry.id}", script.scriptNe.isNotBlank())
            }
        }

        assertTrue(HelplinesRepository.searchEntries("119").any { it.number == "119" })
        assertTrue(HelplinesRepository.searchEntries("1345").any { it.number == "1345" })
        assertTrue(HelplinesRepository.searchEntries("1350").any { it.number == "1350" })
        assertNotNull(HelplinesRepository.findById("HLP-119"))
    }

    @Test
    fun deepSearchIncludesRealLifeLabelsAndHelplines() = runBlocking {
        val labelResults = DeepSearchEngine.search(
            context = context,
            rawQuery = "실수령액",
            allVocabulary = emptyList(),
            allGrammar = emptyList(),
            everydayWordsInput = emptyList(),
            antonymsInput = emptyList(),
            synonymsInput = emptyList(),
            homonymsInput = emptyList(),
            multiMeaningsInput = emptyList(),
            extendedVerbsInput = emptyList()
        )
        assertTrue(
            "DeepSearch should find real-life label hits for 실수령액",
            labelResults.realLifeLabels.isNotEmpty()
        )

        val helplineResults = DeepSearchEngine.search(
            context = context,
            rawQuery = "1350",
            allVocabulary = emptyList(),
            allGrammar = emptyList(),
            everydayWordsInput = emptyList(),
            antonymsInput = emptyList(),
            synonymsInput = emptyList(),
            homonymsInput = emptyList(),
            multiMeaningsInput = emptyList(),
            extendedVerbsInput = emptyList()
        )
        assertTrue(
            "DeepSearch should find helpline hits for 1350",
            helplineResults.helplines.any { it.entry.number == "1350" }
        )
    }
}
