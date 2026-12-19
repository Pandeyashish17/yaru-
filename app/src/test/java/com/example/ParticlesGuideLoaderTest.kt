package com.example

import com.example.data.ParticlesGuideLoader
import com.example.data.TenseBlock
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class ParticlesGuideLoaderTest {

    private fun assetFile(relativePath: String): File {
        return listOf(
            File("app/src/main/assets/$relativePath"),
            File("src/main/assets/$relativePath")
        ).first { it.exists() }
    }

    @Test
    fun parseParticlesGuide_loadsAll41PartsWithTablesAndExamples() {
        val raw = assetFile("grammar/particles_guide.txt").readText(Charsets.UTF_8)
        val guide = ParticlesGuideLoader.parseGuide(raw)

        assertEquals("Expected all 41 particle parts", 41, guide.chapters.size)
        assertEquals("Part 1", guide.chapters.first().badge)
        assertEquals("Part 41", guide.chapters.last().badge)

        guide.chapters.forEachIndexed { idx, ch ->
            assertEquals("Part ${idx + 1}", ch.badge)
            assertTrue("Blank title for ${ch.badge}", ch.title.isNotBlank())
            assertTrue("Empty blocks for ${ch.badge}", ch.blocks.isNotEmpty())
            assertTrue("Empty rawText for ${ch.badge}", ch.rawText.isNotBlank())
        }

        val allTables = guide.chapters.flatMap { it.blocks }.filterIsInstance<TenseBlock.TableBlock>()
        assertTrue("Expected particle comparison tables", allTables.size >= 10)

        val part39Tables = guide.chapters[38].blocks.filterIsInstance<TenseBlock.TableBlock>()
        assertTrue("Expected master frequency table in Part 39", part39Tables.isNotEmpty())
        assertTrue("Master table should have >= 25 rows", part39Tables.first().rows.size >= 25)

        val part40Examples = guide.chapters[39].blocks.filterIsInstance<TenseBlock.ExampleBlock>()
        assertTrue("Expected practice questions & answers in Part 40", part40Examples.size >= 10)
    }
}
