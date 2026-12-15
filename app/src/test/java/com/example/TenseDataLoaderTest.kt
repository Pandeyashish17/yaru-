package com.example

import com.example.data.TenseBlock
import com.example.data.TenseDataLoader
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class TenseDataLoaderTest {

    @Test
    fun parseFullTenseGuide_loadsAll20ChaptersAndSummary() {
        val assetFile = listOf(
            File("app/src/main/assets/grammar/tense_guide.txt"),
            File("src/main/assets/grammar/tense_guide.txt")
        ).first { it.exists() }

        val guide = TenseDataLoader.parseGuide(assetFile.readText(Charsets.UTF_8))
        assertEquals(21, guide.chapters.size)
        assertEquals("अध्याय १", guide.chapters.first().badge)
        assertEquals("अध्याय २०", guide.chapters[19].badge)
        assertEquals("सारांश", guide.chapters[20].badge)

        // Ensure every chapter has parsed content blocks
        guide.chapters.forEach { chapter ->
            assertTrue("Chapter ${chapter.badge} should have blocks", chapter.blocks.isNotEmpty())
        }

        // Verify tables and examples are parsed in Chapter 1, Chapter 4, and Chapter 8
        val ch1Tables = guide.chapters[0].blocks.filterIsInstance<TenseBlock.TableBlock>()
        assertTrue(ch1Tables.size >= 2)
        val ch4Examples = guide.chapters[3].blocks.filterIsInstance<TenseBlock.ExampleBlock>()
        assertTrue(ch4Examples.isNotEmpty())
        val ch8Subheadings = guide.chapters[7].blocks.filterIsInstance<TenseBlock.SubHeading>().map { it.text }
        assertTrue(ch8Subheadings.any { it.contains("-겠어요") })
        assertTrue(ch8Subheadings.any { it.contains("-(으)ㄹ게요") })
        assertTrue(ch8Subheadings.any { it.contains("-(으)ㄹ래요") })
        assertTrue(ch8Subheadings.any { it.contains("-(으)려고 해요") })
        assertTrue(ch8Subheadings.any { it.contains("-기로 했어요") })
        assertTrue(ch8Subheadings.any { it.contains("-(으)ㄹ 예정이에요") })
        val ch8Tables = guide.chapters[7].blocks.filterIsInstance<TenseBlock.TableBlock>()
        assertTrue(ch8Tables.size >= 4)
    }

    @Test
    fun extractSpeakableKorean_removesNepaliAndSymbols() {
        assertEquals("밥을 먹어요.", TenseDataLoader.extractSpeakableKorean("밥을 먹어요. — म खाना खान्छु।"))
        assertEquals("가다, 갈 거예요.", TenseDataLoader.extractSpeakableKorean("가다 → 갈 거예요."))
        assertEquals("먹다", TenseDataLoader.extractSpeakableKorean("먹다 (खानु)"))
        assertEquals("", TenseDataLoader.extractSpeakableKorean("म खाना खान्छु।"))
    }
}
