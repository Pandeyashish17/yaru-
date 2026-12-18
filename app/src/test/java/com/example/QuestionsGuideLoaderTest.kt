package com.example

import com.example.data.QuestionsGuideLoader
import com.example.data.TenseBlock
import com.example.data.TenseDataLoader
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class QuestionsGuideLoaderTest {

    @Test
    fun parseFullQuestionsGuide_loadsIntroAndAll36Parts() {
        val assetFile = listOf(
            File("app/src/main/assets/grammar/questions_guide.txt"),
            File("src/main/assets/grammar/questions_guide.txt")
        ).first { it.exists() }

        val guide = QuestionsGuideLoader.parseGuide(assetFile.readText(Charsets.UTF_8))
        assertEquals(37, guide.chapters.size)
        assertEquals("Intro", guide.chapters.first().badge)
        assertEquals("Part 1", guide.chapters[1].badge)
        assertEquals("Part 36", guide.chapters[36].badge)

        guide.chapters.forEach { chapter ->
            assertTrue("Chapter ${chapter.badge} should have blocks", chapter.blocks.isNotEmpty())
        }

        // Intro has a table and numbered summary points
        val introTables = guide.chapters[0].blocks.filterIsInstance<TenseBlock.TableBlock>()
        assertEquals(1, introTables.size)
        assertEquals(2, introTables[0].headers.size)

        // Part 2 has 3.1..3.20 subheadings and paired Korean+Nepali examples
        val part2Subheadings = guide.chapters[2].blocks.filterIsInstance<TenseBlock.SubHeading>().map { it.text }
        assertTrue(part2Subheadings.any { it.startsWith("3.1 ") })
        assertTrue(part2Subheadings.any { it.startsWith("3.20 ") })
        val part2Examples = guide.chapters[2].blocks.filterIsInstance<TenseBlock.ExampleBlock>()
        assertTrue(part2Examples.any { it.korean == "뭐예요?" && it.nepaliMeaning == "के हो?" })

        // Part 4 has 2 honorific tables and " = " glossary pairs
        val part4Tables = guide.chapters[4].blocks.filterIsInstance<TenseBlock.TableBlock>()
        assertEquals(2, part4Tables.size)
        val part4Examples = guide.chapters[4].blocks.filterIsInstance<TenseBlock.ExampleBlock>()
        assertTrue(part4Examples.any { it.korean == "가세요?" && it.nepaliMeaning == "जानुहुन्छ? (Honorific + polite)" })

        // Part 7 has weekdays table & time glossary pairs
        val part7Tables = guide.chapters[7].blocks.filterIsInstance<TenseBlock.TableBlock>()
        assertEquals(1, part7Tables.size)
        assertEquals(7, part7Tables[0].rows.size)

        // Part 30 has 5 honorific level comparison tables
        val part30Tables = guide.chapters[30].blocks.filterIsInstance<TenseBlock.TableBlock>()
        assertEquals(5, part30Tables.size)

        // Part 31 keeps formula equations intact and pairs them with Nepali translation
        val part31Subheadings = guide.chapters[31].blocks.filterIsInstance<TenseBlock.SubHeading>().map { it.text }
        assertTrue(part31Subheadings.any { it.startsWith("Formula 1:") })
        assertTrue(part31Subheadings.any { it.startsWith("Formula 6:") })
        val part31Examples = guide.chapters[31].blocks.filterIsInstance<TenseBlock.ExampleBlock>()
        assertTrue(part31Examples.any { it.korean == "어디 + 가요 = 어디 가요?" && it.nepaliMeaning == "कहाँ जानुहुन्छ?" })

        // Part 33 captures sequential numbered headings 59..63
        val part33Subheadings = guide.chapters[33].blocks.filterIsInstance<TenseBlock.SubHeading>().map { it.text }
        assertTrue(part33Subheadings.any { it.startsWith("59.") })
        assertTrue(part33Subheadings.any { it.startsWith("63.") })

        // Part 34 and Part 35 have Exercise 1..4 subheadings
        val part34Subheadings = guide.chapters[34].blocks.filterIsInstance<TenseBlock.SubHeading>().map { it.text }
        val part35Subheadings = guide.chapters[35].blocks.filterIsInstance<TenseBlock.SubHeading>().map { it.text }
        assertEquals(4, part34Subheadings.count { it.startsWith("Exercise ") })
        assertEquals(4, part35Subheadings.count { it.startsWith("Exercise ") })

        // Part 36 has numbered rules 1..15
        val part36Numbered = guide.chapters[36].blocks.filterIsInstance<TenseBlock.ExampleBlock>()
            .mapNotNull { it.numberPrefix?.toIntOrNull() }
        assertTrue((1..15).all { it in part36Numbered })
    }

    @Test
    fun extractSpeakableKorean_stripsBlankPlaceholders() {
        assertEquals("가요?", TenseDataLoader.extractSpeakableKorean("______ 가요?"))
    }
}
