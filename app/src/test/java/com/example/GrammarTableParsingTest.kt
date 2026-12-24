package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.AddressTermsGuideLoader
import com.example.data.ConfusingGrammarLoader
import com.example.data.IndirectSpeechGuideLoader
import com.example.data.NegationGuideLoader
import com.example.data.ParticlesGuideLoader
import com.example.data.QuestionsGuideLoader
import com.example.data.TenseBlock
import com.example.data.TenseDataLoader
import com.example.data.TenseGuide
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class GrammarTableParsingTest {

    private val context: Context by lazy { ApplicationProvider.getApplicationContext() }

    @Test
    fun negationPart1TableSplitsAllColumnsWithoutBreakingWords() {
        val guide = NegationGuideLoader.loadGuide(context)
        val part1Tables = guide.chapters.first().blocks.filterIsInstance<TenseBlock.TableBlock>()
        assertTrue("Expected Part 1 overview table", part1Tables.isNotEmpty())

        val table = part1Tables.first()
        assertEquals(
            listOf("नेपालीमा भन्न खोजेको कुरा", "Korean grammar", "English"),
            table.headers
        )
        assertEquals(11, table.rows.size)

        val expectedPairs = listOf(
            "안 + Verb" to "don't",
            "못 + Verb" to "cannot",
            "Verb-지 않다" to "do not",
            "Verb-지 못하다" to "cannot",
            "Verb-지 말다" to "please don't",
            "Noun + 이/가 아니다" to "is/am/are not",
            "Noun + 이/가 없다" to "do not have / there is no",
            "-(으)면 안 되다" to "must not",
            "-(으)ㄹ 필요 없다" to "don't need to",
            "안 해도 되다" to "don't have to",
            "-고 싶지 않다" to "don't want to"
        )

        expectedPairs.forEachIndexed { idx, (ko, en) ->
            assertEquals("Row $idx Korean mismatch", ko, table.rows[idx][1])
            assertEquals("Row $idx English mismatch", en, table.rows[idx][2])
        }
    }

    @Test
    fun allNegationTablesHaveNoEmptyCellsOrMidWordSplits() {
        val guide = NegationGuideLoader.loadGuide(context)
        val tables = guide.chapters.flatMap { ch ->
            ch.blocks.filterIsInstance<TenseBlock.TableBlock>()
        }
        assertEquals("Expected all 34 negation tables", 34, tables.size)

        tables.forEachIndexed { tIdx, table ->
            val colCount = table.headers.size
            assertTrue("Table $tIdx must have >= 2 columns", colCount >= 2)
            assertTrue("Table $tIdx must have rows", table.rows.isNotEmpty())
            table.rows.forEachIndexed { rIdx, row ->
                assertEquals("Table $tIdx row $rIdx column count", colCount, row.size)
                row.forEachIndexed { cIdx, cell ->
                    assertTrue(
                        "Table $tIdx row $rIdx col $cIdx unexpectedly blank: $row",
                        cell.isNotBlank()
                    )
                    assertFalse(
                        "Table $tIdx row $rIdx col $cIdx starts with broken apostrophe: $cell",
                        cell.startsWith("'")
                    )
                    if (cIdx > 0) {
                        assertFalse(
                            "Table $tIdx row $rIdx col $cIdx starts with broken slash: $cell",
                            cell.startsWith("/")
                        )
                    }
                }
            }
        }
    }

    @Test
    fun allGrammarGuideTablesHaveConsistentColumnsAndNoSeparatorRows() {
        val guides: List<Pair<String, TenseGuide>> = listOf(
            "Tense" to TenseDataLoader.loadGuide(context),
            "Particles" to ParticlesGuideLoader.loadGuide(context),
            "Questions" to QuestionsGuideLoader.loadGuide(context),
            "Confusing" to ConfusingGrammarLoader.loadGuide(context),
            "AddressTerms" to AddressTermsGuideLoader.loadGuide(context),
            "IndirectSpeech" to IndirectSpeechGuideLoader.loadGuide(context),
            "Negation" to NegationGuideLoader.loadGuide(context)
        )

        val sepRegex = Regex("^[\\s:|=-]+$")
        for ((name, guide) in guides) {
            val tables = guide.chapters.flatMap { it.blocks.filterIsInstance<TenseBlock.TableBlock>() }
            assertTrue("Expected tables in $name guide", tables.isNotEmpty())
            tables.forEachIndexed { tIdx, table ->
                val expectedCols = table.headers.size
                assertTrue("$name table $tIdx should have >= 2 columns", expectedCols >= 2)
                table.rows.forEachIndexed { rIdx, row ->
                    assertEquals(
                        "$name table $tIdx row $rIdx col mismatch: headers=${table.headers} row=$row",
                        expectedCols,
                        row.size
                    )
                    assertFalse(
                        "$name table $tIdx row $rIdx leaked separator row: $row",
                        row.all { it.isBlank() || sepRegex.matches(it) }
                    )
                }
            }
        }
    }
}
