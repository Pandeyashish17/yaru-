package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.AddressTermsGuideLoader
import com.example.data.AuxiliaryVerbsGuideLoader
import com.example.data.BatchimData
import com.example.data.EarDrillFilter
import com.example.data.EarTrainingCategory
import com.example.data.EarTrainingRepository
import com.example.data.IndirectSpeechGuideLoader
import com.example.data.NuanceEndingsGuideLoader
import com.example.data.PassiveCausativeGuideLoader
import com.example.data.ProverbCategory
import com.example.data.ProverbsRepository
import com.example.data.SurvivalGuidesRepository
import com.example.data.TenseBlock
import com.example.data.TextingShorthandRepository
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class NewGrammarAndOthersLoadersTest {

    private val context: Context by lazy { ApplicationProvider.getApplicationContext() }

    @Test
    fun passiveCausativeGuideParsesAll68EntriesWithExamples() {
        val items = PassiveCausativeGuideLoader.loadItems(context)
        assertEquals("Expected all 68 passive & causative entries", 68, items.size)

        items.forEachIndexed { idx, item ->
            assertEquals("Sequential index expected", idx, item.index)
            assertTrue("Display title non-blank at $idx", item.displayTitle.isNotBlank())
            assertTrue(
                "Valid type expected for ${item.displayTitle}",
                item.type in setOf("Passive", "Causative", "Both")
            )
            assertTrue("Examples expected for #${item.number} ${item.displayTitle}", item.examples.isNotEmpty())
            assertTrue(
                "All examples have Korean, Nepali, English for #${item.number}",
                item.examples.all { it.korean.isNotBlank() && it.nepali.isNotBlank() && it.english.isNotBlank() }
            )
        }

        // Verify entry 3 is Both (Passive / Causative)
        val entry3 = items.first { it.number == 3 }
        assertEquals("Both", entry3.type)
        assertEquals(3, entry3.examples.size)

        // Verify entry 68 parsed cleanly
        val entry68 = items.first { it.number == 68 }
        assertEquals("Causative", entry68.type)
        assertEquals("없어지다", entry68.baseVerb)
        assertEquals("없애다", entry68.derivedVerb)
    }

    @Test
    fun unifiedBatchimRulesContainAllTwelveRulesWithExamples() {
        val rules = BatchimData.rules
        assertEquals("Expected 12 unified Batchim & pronunciation rules", 12, rules.size)
        assertEquals(rules.size, rules.map { it.id }.toSet().size)
        assertEquals(
            listOf("초성", "7 받침", "겹받침", "연음", "비음화", "경음화", "ㄹ 경음", "구개음화", "격음화", "유음화", "ㅎ 탈락", "ㄹ → ㄴ"),
            rules.map { it.koreanBadge }
        )
        rules.forEachIndexed { idx, rule ->
            assertEquals(idx + 1, rule.ruleNumber)
            assertTrue("Title non-blank for ${rule.id}", rule.title.isNotBlank())
            assertTrue("Formula non-blank for ${rule.id}", rule.formula.isNotBlank())
            assertTrue("Explanation non-blank for ${rule.id}", rule.fullExplanation.isNotBlank())
            assertTrue("English explanation non-blank for ${rule.id}", rule.englishExplanation.isNotBlank())
            val wordCount = rule.consonantGroups.sumOf { it.words.size }
            assertTrue("At least 8 examples expected for ${rule.koreanBadge}", wordCount >= 8)
        }
    }

    @Test
    fun indirectSpeechGuideParsesAll32PartsAndTablesCleanly() {
        val guide = IndirectSpeechGuideLoader.loadGuide(context)
        assertEquals("Expected 32 parts in Indirect Speech guide", 32, guide.chapters.size)
        assertEquals("Part 1", guide.chapters.first().badge)
        assertEquals("Part 32", guide.chapters.last().badge)

        // Verify pipe table parsed in Part 2
        val part2Tables = guide.chapters[1].blocks.filterIsInstance<TenseBlock.TableBlock>()
        assertTrue("Expected markdown pipe table parsed in Part 2", part2Tables.isNotEmpty())
        assertEquals(3, part2Tables.first().headers.size)
        assertEquals(4, part2Tables.first().rows.size)

        // Verify no leaked ** bold markers in any block across all 32 parts
        guide.chapters.forEach { ch ->
            assertTrue("Chapter ${ch.badge} should have blocks", ch.blocks.isNotEmpty())
            val leaked = ch.blocks.any { blk ->
                when (blk) {
                    is TenseBlock.ParagraphBlock -> blk.text.contains("**")
                    is TenseBlock.SubHeading -> blk.text.contains("**")
                    is TenseBlock.NoteBlock -> blk.body.contains("**")
                    is TenseBlock.ExampleBlock -> blk.korean.contains("**") || (blk.nepaliMeaning?.contains("**") == true)
                    is TenseBlock.BulletGroupBlock -> blk.items.any { it.contains("**") }
                    is TenseBlock.TableBlock -> blk.headers.any { it.contains("**") } || blk.rows.any { r -> r.any { it.contains("**") } }
                }
            }
            assertTrue("No raw ** markers expected in ${ch.badge}", !leaked)
        }
    }

    @Test
    fun survivalGuidesLoadAllFourteenCategoriesAndOver1000Phrases() {
        val categories = SurvivalGuidesRepository.loadCategories(context)
        assertEquals("Expected 14 survival guide categories", 14, categories.size)
        assertEquals(categories.size, categories.map { it.id }.toSet().size)

        val totalScenarios = categories.sumOf { it.scenarios.size }
        val totalPhrases = categories.sumOf { cat -> cat.scenarios.sumOf { it.items.size } }

        assertEquals("Expected 70 mini-scenarios across 14 categories", 70, totalScenarios)
        assertTrue("Expected 1,000+ survival phrases, got $totalPhrases", totalPhrases >= 1000)
        assertEquals(totalPhrases, SurvivalGuidesRepository.totalEntryCount(context))

        categories.forEach { cat ->
            assertTrue("Category title non-blank for ${cat.id}", cat.title.isNotBlank())
            assertTrue("Category badge non-blank for ${cat.id}", cat.badge.isNotBlank())
            assertTrue("Category nepali title non-blank for ${cat.id}", cat.nepaliTitle.isNotBlank())
            assertTrue("Category subtitle non-blank for ${cat.id}", cat.subtitle.isNotBlank())
            assertTrue("Category scenarios non-empty for ${cat.id}", cat.scenarios.isNotEmpty())
            cat.scenarios.forEach { scenario ->
                assertTrue("Scenario title non-blank for ${scenario.id}", scenario.title.isNotBlank())
                assertTrue("Scenario items non-empty for ${scenario.id}", scenario.items.isNotEmpty())
                scenario.items.forEach { phrase ->
                    assertTrue("Korean non-blank in ${scenario.id}", phrase.korean.isNotBlank())
                    assertTrue("Nepali non-blank in ${scenario.id}", phrase.nepali.isNotBlank())
                    assertTrue("English non-blank in ${scenario.id}", phrase.english.isNotBlank())
                }
            }
        }
    }

    @Test
    fun textingShorthandLoadsAll150EntriesCleanly() {
        val entries = TextingShorthandRepository.loadEntries(context)
        assertEquals("Expected all 150 texting shorthand entries", 150, entries.size)
        assertEquals(entries.size, entries.map { it.id }.toSet().size)

        entries.forEachIndexed { idx, entry ->
            assertEquals(idx + 1, entry.number)
            assertTrue("Shorthand non-blank at ${entry.id}", entry.shorthand.isNotBlank())
            assertTrue("English non-blank at ${entry.id}", entry.english.isNotBlank())
            assertTrue("Nepali non-blank at ${entry.id}", entry.nepali.isNotBlank())
        }

        val entry1 = entries.first { it.number == 1 }
        assertEquals("ㅋㅋ", entry1.shorthand)
        assertEquals("크크", entry1.fullForm)
        assertEquals("크크", entry1.speakableText)
        assertEquals(5, entry1.examples.size)

        val entry146 = entries.first { it.number == 146 }
        assertTrue("Note parsed cleanly on #146", entry146.note.contains("sarcastic"))
        assertEquals(3, entry146.examples.size)

        val entry150 = entries.first { it.number == 150 }
        assertTrue("Usage note parsed cleanly on #150", entry150.note.isNotBlank())
    }

    @Test
    fun addressTermsGuideParsesAll17PartsAndTablesCleanly() {
        val guide = AddressTermsGuideLoader.loadGuide(context)
        assertEquals("Expected 16 parts + Final Note (17 chapters)", 17, guide.chapters.size)
        assertEquals("Part 1", guide.chapters.first().badge)
        assertEquals("Part 16", guide.chapters[15].badge)
        assertEquals("Final Note", guide.chapters.last().badge)

        // Verify Part 2 comparison table parsed cleanly
        val part2Tables = guide.chapters[1].blocks.filterIsInstance<TenseBlock.TableBlock>()
        assertEquals(1, part2Tables.size)
        assertEquals(3, part2Tables.first().headers.size)
        assertEquals(4, part2Tables.first().rows.size)

        // Verify wrapped dashed header in Part 6 ("39. 작업반장님 ... — Work-team Foreman") joined cleanly
        val part6SubHeadings = guide.chapters[5].blocks.filterIsInstance<TenseBlock.SubHeading>().map { it.text }
        assertTrue(
            "Expected wrapped dashed header #39 joined in Part 6",
            part6SubHeadings.any { it.contains("39. 작업반장님") && it.contains("Work-team Foreman") }
        )

        // Verify Part 12 numbered terms parsed cleanly (46..60)
        val part12Examples = guide.chapters[11].blocks.filterIsInstance<TenseBlock.ExampleBlock>()
        assertTrue(
            "Expected numbered term #46 in Part 12",
            part12Examples.any { it.numberPrefix == "46" && it.korean.contains("교수님") && !it.nepaliMeaning.isNullOrBlank() }
        )

        // Verify Part 15 Quick Reference Dictionary table parsed cleanly without markdown separator
        val part15Tables = guide.chapters[14].blocks.filterIsInstance<TenseBlock.TableBlock>()
        assertEquals(1, part15Tables.size)
        assertEquals(listOf("Korean", "नेपाली अर्थ", "English"), part15Tables.first().headers)
        assertEquals(52, part15Tables.first().rows.size)

        // Verify no raw ===== or ----- divider lines leaked into rendered blocks
        guide.chapters.forEach { ch ->
            assertTrue("${ch.badge} should contain blocks", ch.blocks.isNotEmpty())
            val leakedDivider = ch.blocks.any { blk ->
                when (blk) {
                    is TenseBlock.SubHeading -> blk.text.startsWith("---") || blk.text.startsWith("===")
                    is TenseBlock.ParagraphBlock -> blk.text.startsWith("---") || blk.text.startsWith("===")
                    is TenseBlock.NoteBlock -> blk.body.startsWith("---") || blk.body.startsWith("===")
                    else -> false
                }
            }
            assertTrue("No raw divider lines expected in ${ch.badge}", !leakedDivider)
        }
    }

    @Test
    fun nuanceEndingsGuideParsesAll11PartsAndExamplesCleanly() {
        val guide = NuanceEndingsGuideLoader.loadGuide(context)
        assertEquals("Expected 10 parts + Final Note (11 chapters)", 11, guide.chapters.size)
        assertEquals("Part 1", guide.chapters.first().badge)
        assertEquals("Part 10", guide.chapters[9].badge)
        assertEquals("Final Note", guide.chapters.last().badge)

        // Verify Part 1 (-네요 / -군요 / -더라고요) has SubHeading and ExampleBlocks with Situation explanations
        val part1 = guide.chapters[0]
        val part1SubHeadings = part1.blocks.filterIsInstance<TenseBlock.SubHeading>().map { it.text }
        assertTrue("Expected -네요 subheading in Part 1", part1SubHeadings.any { it.contains("-네요") })
        val part1Examples = part1.blocks.filterIsInstance<TenseBlock.ExampleBlock>()
        assertTrue(
            "Expected Part 1 examples with Hangul, Nepali/English, and Situation",
            part1Examples.any { ex ->
                ex.korean.isNotBlank() &&
                    !ex.nepaliMeaning.isNullOrBlank() &&
                    !ex.explanation.isNullOrBlank()
            }
        )

        // Verify Part 2 has ExampleBlocks with Hangul and Nepali/English meanings
        val part2Examples = guide.chapters[1].blocks.filterIsInstance<TenseBlock.ExampleBlock>()
        assertTrue(
            "Expected Part 2 examples with Hangul and Nepali/English meanings",
            part2Examples.any { ex -> ex.korean.isNotBlank() && !ex.nepaliMeaning.isNullOrBlank() }
        )

        // Verify Part 9 (Same Verb Comparison) parsed VERB 1: 가다 and numbered forms cleanly
        val part9 = guide.chapters[8]
        val part9SubHeadings = part9.blocks.filterIsInstance<TenseBlock.SubHeading>().map { it.text }
        assertTrue(
            "Expected VERB 1: 가다 in Part 9",
            part9SubHeadings.any { it.contains("VERB 1") && it.contains("가다") }
        )
        val part9Examples = part9.blocks.filterIsInstance<TenseBlock.ExampleBlock>()
        assertTrue(
            "Expected indented verb comparison examples in Part 9",
            part9Examples.any { it.korean.contains("가네요") && !it.nepaliMeaning.isNullOrBlank() }
        )

        // Verify no raw ===== or ----- divider lines leaked into rendered blocks
        guide.chapters.forEach { ch ->
            assertTrue("${ch.badge} should contain blocks", ch.blocks.isNotEmpty())
            val leakedDivider = ch.blocks.any { blk ->
                when (blk) {
                    is TenseBlock.SubHeading -> blk.text.startsWith("---") || blk.text.startsWith("===")
                    is TenseBlock.ParagraphBlock -> blk.text.startsWith("---") || blk.text.startsWith("===")
                    is TenseBlock.NoteBlock -> blk.body.startsWith("---") || blk.body.startsWith("===")
                    else -> false
                }
            }
            assertTrue("No raw divider lines expected in ${ch.badge}", !leakedDivider)
        }
    }

    @Test
    fun proverbsAndIdiomsLoadAll150EntriesCleanly() {
        val entries = ProverbsRepository.loadEntries(context)
        assertEquals("Expected 100 proverbs + 50 idioms = 150 entries", 150, entries.size)
        assertEquals(entries.size, entries.map { it.id }.toSet().size)

        val proverbs = entries.filter { it.category == ProverbCategory.PROVERB }
        val idioms = entries.filter { it.category == ProverbCategory.IDIOM }
        assertEquals(100, proverbs.size)
        assertEquals(50, idioms.size)

        proverbs.forEachIndexed { idx, entry ->
            assertEquals("Sequential proverb number expected", idx + 1, entry.number)
            assertTrue("Korean proverb non-blank at #${entry.number}", entry.korean.isNotBlank())
            assertTrue("Literal meaning non-blank at #${entry.number}", entry.literalMeaning.isNotBlank())
            assertTrue("Nepali meaning non-blank at #${entry.number}", entry.nepaliMeaning.isNotBlank())
            assertTrue("Nepali message non-blank at #${entry.number}", entry.nepaliMessage.isNotBlank())
            assertTrue("English meaning non-blank at #${entry.number}", entry.englishMeaning.isNotBlank())
            assertTrue("Examples non-empty at #${entry.number}", entry.examples.isNotEmpty())
            assertTrue(
                "All examples have Korean and English at #${entry.number}",
                entry.examples.all { it.korean.isNotBlank() && it.english.isNotBlank() }
            )
            val leakedBold = entry.literalMeaning.contains("**") ||
                entry.nepaliMeaning.contains("**") ||
                entry.nepaliMessage.contains("**") ||
                entry.englishMeaning.contains("**")
            assertTrue("No leaked ** markers at #${entry.number}", !leakedBold)
        }

        idioms.forEachIndexed { idx, entry ->
            assertEquals("Sequential idiom number expected", idx + 1, entry.number)
            assertTrue("Korean idiom non-blank at #${entry.number}", entry.korean.isNotBlank())
            assertTrue("Idiom literal meaning non-blank at #${entry.number}", entry.literalMeaning.isNotBlank())
            assertTrue("Idiom Nepali meaning non-blank at #${entry.number}", entry.nepaliMeaning.isNotBlank())
            assertTrue("Idiom English meaning non-blank at #${entry.number}", entry.englishMeaning.isNotBlank())
            assertEquals("Expected 4 examples at idiom #${entry.number}", 4, entry.examples.size)
            assertTrue(
                "All idiom examples have Korean, English, and Nepali at #${entry.number}",
                entry.examples.all { it.korean.isNotBlank() && it.english.isNotBlank() && it.nepali.isNotBlank() }
            )
        }

        val entry1 = proverbs.first()
        assertEquals("장님 코끼리 만지기", entry1.korean)
        assertEquals(4, entry1.examples.size)

        val entry100 = proverbs.last()
        assertEquals(100, entry100.number)
        assertEquals("웃는 얼굴에 침 못 뱉는다", entry100.korean)
        assertEquals(4, entry100.examples.size)

        val idiom1 = idioms.first()
        assertEquals("고진감래", idiom1.korean)
        val idiom50 = idioms.last()
        assertEquals(50, idiom50.number)
        assertEquals("십시일반", idiom50.korean)
    }

    @Test
    fun auxiliaryVerbsGuideParsesAll20PartsCleanly() {
        val guide = AuxiliaryVerbsGuideLoader.loadGuide(context)
        assertEquals("Expected 20 parts in Auxiliary Verbs guide", 20, guide.chapters.size)
        assertEquals("Part 1", guide.chapters.first().badge)
        assertEquals("Part 20", guide.chapters.last().badge)

        val part2 = guide.chapters[1]
        assertTrue("Expected -아/어 보다 in Part 2 title", part2.title.contains("-아/어 보다"))
        val part2Examples = part2.blocks.filterIsInstance<TenseBlock.ExampleBlock>()
        assertTrue(
            "Expected Part 2 examples with Nepali, English, and Explanation",
            part2Examples.any { ex ->
                ex.korean.contains("먹어 봤어요") &&
                    !ex.nepaliMeaning.isNullOrBlank() &&
                    !ex.explanation.isNullOrBlank()
            }
        )

        val part20 = guide.chapters.last()
        val part20Notes = part20.blocks.filterIsInstance<TenseBlock.NoteBlock>()
        assertTrue(
            "Expected IMPORTANT GRAMMAR NOTE NoteBlock in Part 20",
            part20Notes.any { it.label.contains("IMPORTANT GRAMMAR NOTE", ignoreCase = true) && it.body.isNotBlank() }
        )

        guide.chapters.forEach { ch ->
            assertTrue("${ch.badge} should contain blocks", ch.blocks.isNotEmpty())
            val leakedMarker = ch.blocks.any { blk ->
                when (blk) {
                    is TenseBlock.SubHeading -> blk.text.startsWith("---") || blk.text.startsWith("===")
                    is TenseBlock.ParagraphBlock -> blk.text.startsWith("---") || blk.text.startsWith("===") || blk.text.equals("END OF PART 1", ignoreCase = true)
                    is TenseBlock.NoteBlock -> blk.body.startsWith("---") || blk.body.startsWith("===")
                    else -> false
                }
            }
            assertTrue("No raw divider lines expected in ${ch.badge}", !leakedMarker)
        }
    }

    @Test
    fun earTrainingLoadsOver1000PairsAndBuildsDrillsCleanly() {
        val groups = EarTrainingRepository.loadGroups(context)
        assertTrue("Expected at least 380 minimal-pair groups, got ${groups.size}", groups.size >= 380)
        assertEquals("Unique group IDs expected", groups.size, groups.map { it.id }.toSet().size)

        val totalWords = EarTrainingRepository.totalWordCount(context)
        assertTrue("Expected >= 1,000 ear-training words & examples, got $totalWords", totalWords >= 1000)

        EarTrainingCategory.entries.forEach { cat ->
            assertTrue(
                "Expected groups in category ${cat.name}",
                groups.any { it.category == cat }
            )
        }

        groups.forEach { g ->
            assertTrue("Title non-blank for ${g.id}", g.title.isNotBlank())
            assertTrue("Contrast non-blank for ${g.id}", g.contrastLabel.isNotBlank())
            assertTrue("Tip English non-blank for ${g.id}", g.tipEnglish.isNotBlank())
            assertTrue("Tip Nepali non-blank for ${g.id}", g.tipNepali.isNotBlank())
            assertTrue("At least 2 items per contrast group in ${g.id}", g.items.size >= 2)
            g.items.forEach { item ->
                assertTrue("Korean non-blank in ${g.id}", item.korean.isNotBlank())
                assertTrue("Spoken non-blank in ${g.id}", item.spoken.isNotBlank())
                assertTrue("English non-blank in ${g.id}", item.english.isNotBlank())
                assertTrue("Nepali non-blank in ${g.id}", item.nepali.isNotBlank())
                assertTrue("Example KO non-blank in ${g.id}", item.exampleKo.isNotBlank())
                assertTrue("Example EN non-blank in ${g.id}", item.exampleEn.isNotBlank())
                assertTrue("Example NE non-blank in ${g.id}", item.exampleNe.isNotBlank())
            }
        }

        EarDrillFilter.entries.forEach { filter ->
            val queue = EarTrainingRepository.buildDrillQueue(context, filter, count = 15)
            assertEquals("Expected 15 drill questions for $filter", 15, queue.size)
            queue.forEach { q ->
                assertTrue("Listen word non-blank", q.listenWordKorean.isNotBlank())
                assertTrue("Listen sentence non-blank", q.listenSentenceKorean.isNotBlank())
                if (filter == EarDrillFilter.DICTATION) {
                    assertTrue("Dictation drill should enable input mode", q.isDictationInput)
                } else {
                    assertTrue("MC drill should have >= 2 options", q.options.size >= 2)
                    assertTrue("Valid correctOptionIndex", q.correctOptionIndex in q.options.indices)
                }
            }
        }

        val sampleGroup = groups.first { g -> g.items.any { it.korean == "십육" } }
        val sipnyuk = sampleGroup.items.first { it.korean == "십육" }
        assertTrue(EarTrainingRepository.matchesDictationInput("십육", sipnyuk))
        assertTrue(EarTrainingRepository.matchesDictationInput("심뉵", sipnyuk))
    }
}
