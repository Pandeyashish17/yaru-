package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.MimeticIdiomsGuideLoader
import com.example.data.SpokenFillersGuideLoader
import com.example.data.TenseBlock
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class SpokenFillersAndMimeticIdiomsLoaderTest {

    private val context: Context by lazy { ApplicationProvider.getApplicationContext() }

    @Test
    fun spokenFillersGuideParsesAll123ItemsWithConversationsAndCleanText() {
        val items = SpokenFillersGuideLoader.loadItems(context)
        assertEquals("Expected all 123 spoken expressions", 123, items.size)

        assertEquals(36, items.count { it.category == "Fillers" })
        assertEquals(35, items.count { it.category == "Reactions" })
        assertEquals(26, items.count { it.category == "Softeners" })
        assertEquals(26, items.count { it.category == "Endings" })

        items.forEachIndexed { idx, item ->
            assertEquals("Sequential global index expected", idx, item.index)
            assertTrue("Expression should not be blank at $idx", item.expression.isNotBlank())
            assertTrue("Nepali meaning expected for ${item.expression}", item.nepali.isNotBlank())
            assertTrue("English meaning expected for ${item.expression}", item.english.isNotBlank())
            assertTrue("Conversations/examples expected for ${item.expression}", item.conversations.isNotEmpty())
            assertTrue(
                "No raw bold markers leaked in ${item.expression}",
                !item.expression.contains("**") &&
                    !item.nepali.contains("**") &&
                    !item.english.contains("**") &&
                    (item.usageOrNote?.contains("**") != true) &&
                    item.conversations.all { c ->
                        !c.title.contains("**") && c.lines.all { l ->
                            !l.korean.contains("**") && (l.meaning?.contains("**") != true)
                        }
                    }
            )
        }

        // Verify Part 4 #25 inline A/B conversation splits cleanly into separate speaker lines
        val item25 = items.first { it.category == "Endings" && it.number == 25 }
        assertTrue(
            "Expected speaker A and B lines in Endings #25",
            item25.conversations.flatMap { it.lines }.any { it.speaker == "A" } &&
                item25.conversations.flatMap { it.lines }.any { it.speaker == "B" }
        )
    }

    @Test
    fun mimeticIdiomsGuideParsesAll45ItemsWithFourExamplesEach() {
        val items = MimeticIdiomsGuideLoader.loadItems(context)
        assertEquals("Expected 45 total entries", 45, items.size)
        assertEquals("Expected 25 mimetic entries", 25, items.count { it.category == "Mimetic" })
        assertEquals("Expected 20 body idiom entries", 20, items.count { it.category == "Idioms" })

        items.forEachIndexed { idx, item ->
            assertEquals("Sequential global index expected", idx, item.index)
            assertTrue("Expression should not be blank at $idx", item.expression.isNotBlank())
            assertTrue("Nepali meaning expected for ${item.expression}", item.nepali.isNotBlank())
            assertTrue("English meaning expected for ${item.expression}", item.english.isNotBlank())
            assertEquals("Expected 4 examples for ${item.expression}", 4, item.examples.size)
            assertTrue(
                "No raw bold markers leaked in ${item.expression}",
                !item.expression.contains("**") &&
                    !item.nepali.contains("**") &&
                    !item.english.contains("**") &&
                    !item.situation.contains("**") &&
                    item.examples.all { ex ->
                        !ex.korean.contains("**") && !ex.nepali.contains("**") && !ex.english.contains("**")
                    }
            )
        }
    }
}
