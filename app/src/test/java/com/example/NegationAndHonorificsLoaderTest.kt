package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.HonorificsGuideLoader
import com.example.data.NegationGuideLoader
import com.example.data.TenseBlock
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class NegationAndHonorificsLoaderTest {

    private val context: Context by lazy { ApplicationProvider.getApplicationContext() }

    @Test
    fun negationGuideParsesAllTwentyPartsCleanly() {
        val guide = NegationGuideLoader.loadGuide(context)
        assertEquals("Expected 20 negation parts", 20, guide.chapters.size)
        assertEquals("Part 1", guide.chapters.first().badge)
        assertEquals("Part 20", guide.chapters.last().badge)

        var totalTables = 0
        for (chapter in guide.chapters) {
            assertTrue("Chapter ${chapter.badge} should have blocks", chapter.blocks.isNotEmpty())
            assertFalse(
                "No raw bold markers leaked in title of ${chapter.badge}: ${chapter.title}",
                chapter.title.contains("**")
            )
            for (block in chapter.blocks) {
                when (block) {
                    is TenseBlock.TableBlock -> {
                        totalTables++
                        assertTrue("Table in ${chapter.badge} should have headers", block.headers.isNotEmpty())
                        assertTrue("Table in ${chapter.badge} should have rows", block.rows.isNotEmpty())
                        val allCells = block.headers + block.rows.flatten()
                        assertTrue(
                            "No Pandoc dash rule leaked into table in ${chapter.badge}",
                            allCells.none { it.matches(Regex("^-+$")) }
                        )
                        assertTrue(
                            "No raw bold markers leaked in table in ${chapter.badge}",
                            allCells.none { it.contains("**") }
                        )
                    }
                    is TenseBlock.ParagraphBlock -> {
                        assertFalse(
                            "No raw bold markers leaked in paragraph of ${chapter.badge}: ${block.text}",
                            block.text.contains("**")
                        )
                    }
                    is TenseBlock.SubHeading -> {
                        assertFalse(
                            "No raw bold markers leaked in subheading of ${chapter.badge}: ${block.text}",
                            block.text.contains("**")
                        )
                    }
                    is TenseBlock.BulletGroupBlock -> {
                        assertTrue(block.items.isNotEmpty())
                        assertTrue(
                            "No raw bold markers leaked in bullets of ${chapter.badge}",
                            block.items.none { it.contains("**") }
                        )
                    }
                    else -> Unit
                }
            }
        }
        assertTrue("Expected Pandoc tables to be parsed across negation guide", totalTables >= 5)

        val part19 = guide.chapters[18]
        assertTrue("Part 19 should contain practice or answer content", part19.rawText.contains("Practice", ignoreCase = true) || part19.rawText.contains("Answer", ignoreCase = true))
    }

    @Test
    fun honorificsGuideParsesFiveChaptersAndAllFortyEntries() {
        val guide = HonorificsGuideLoader.loadGuide(context)
        assertEquals("Expected 5 chapters (Intro, Verbs, Nouns, Phrases, Summary)", 5, guide.chapters.size)
        assertEquals(listOf("Intro", "Verbs", "Nouns", "Phrases", "Summary"), guide.chapters.map { it.badge })

        val numberedEntryHeaders = guide.chapters
            .flatMap { it.blocks }
            .filterIsInstance<TenseBlock.SubHeading>()
            .filter { Regex("^\\d+\\.\\s+").containsMatchIn(it.text) }

        assertEquals("Expected all 40 numbered special honorific entries", 40, numberedEntryHeaders.size)

        val exampleBlocks = guide.chapters
            .flatMap { it.blocks }
            .filterIsInstance<TenseBlock.ExampleBlock>()

        assertTrue(
            "Expected Normal/Honorific/Humble example blocks",
            exampleBlocks.any { it.numberPrefix == "Normal" } &&
                exampleBlocks.any { it.numberPrefix == "Honorific" } &&
                exampleBlocks.any { it.numberPrefix == "Humble" }
        )

        for (chapter in guide.chapters) {
            assertTrue("Chapter ${chapter.badge} should have blocks", chapter.blocks.isNotEmpty())
            assertTrue(
                "No raw bold markers leaked in ${chapter.badge}",
                chapter.blocks.none { blk ->
                    when (blk) {
                        is TenseBlock.ParagraphBlock -> blk.text.contains("**")
                        is TenseBlock.SubHeading -> blk.text.contains("**")
                        is TenseBlock.BulletGroupBlock -> blk.items.any { it.contains("**") }
                        is TenseBlock.NoteBlock -> blk.body.contains("**")
                        else -> false
                    }
                }
            )
        }
    }
}
