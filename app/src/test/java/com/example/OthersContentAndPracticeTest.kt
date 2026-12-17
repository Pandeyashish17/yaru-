package com.example

import com.example.data.GrammarQuizRepository
import com.example.data.KoreanPriceHelper
import com.example.data.KoreanTimeHelper
import com.example.data.OthersContentLoader
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class OthersContentAndPracticeTest {

    private fun assetFile(relativePath: String): File {
        return listOf(
            File("app/src/main/assets/$relativePath"),
            File("src/main/assets/$relativePath")
        ).first { it.exists() }
    }

    @Test
    fun spacingRules_loadsAllRulesWithCleanExamples() {
        val rules = OthersContentLoader.parseSpacingRules(
            assetFile("grammar/spacing_rules.json").readText(Charsets.UTF_8)
        )
        assertEquals(18, rules.size)
        rules.forEach { rule ->
            assertTrue(rule.ruleNepali.isNotBlank())
            assertTrue(rule.pairs.isNotEmpty())
            assertTrue(rule.examples.isNotEmpty())
            rule.examples.forEach { ex ->
                assertFalse("Slash in spacing example: ${ex.korean}", ex.korean.contains("/"))
            }
        }
    }

    @Test
    fun nounModifying_loadsAllPatternsWithTransformsAndExamples() {
        val patterns = OthersContentLoader.parseNounModifying(
            assetFile("grammar/noun_modifying.json").readText(Charsets.UTF_8)
        )
        assertEquals(12, patterns.size)
        patterns.forEach { p ->
            assertTrue(p.ruleNepali.isNotBlank())
            assertTrue(p.transforms.isNotEmpty())
            assertTrue(p.examples.isNotEmpty())
            p.examples.forEach { ex ->
                assertFalse("Slash in noun modifying example: ${ex.korean}", ex.korean.contains("/"))
            }
        }
    }

    @Test
    fun demonstrativesAndLoanwords_loadCleanExamples() {
        val groups = OthersContentLoader.parseDemonstrativesQuestions(
            assetFile("grammar/demonstratives_questions.json").readText(Charsets.UTF_8)
        )
        assertEquals(12, groups.size)
        groups.forEach { g ->
            assertTrue(g.items.isNotEmpty())
            g.items.forEach { item ->
                assertFalse("Slash in demonstrative example: ${item.exampleKorean}", item.exampleKorean.contains("/"))
            }
        }

        val categories = OthersContentLoader.parseLoanwords(
            assetFile("grammar/loanwords_konglish.json").readText(Charsets.UTF_8)
        )
        assertEquals(7, categories.size)
        val totalItems = categories.sumOf { it.items.size }
        assertTrue("Expected at least 100 loanwords, got $totalItems", totalItems >= 100)
        categories.forEach { cat ->
            cat.items.forEach { item ->
                assertFalse("Slash in loanword example: ${item.exampleKorean}", item.exampleKorean.contains("/"))
            }
        }
    }

    @Test
    fun sentenceBuilding_all300ExercisesMatchTokensExactly() {
        val exercises = OthersContentLoader.parseSentenceBuilding(
            assetFile("grammar/sentence_building.json").readText(Charsets.UTF_8)
        )
        assertEquals(300, exercises.size)
        val levels = exercises.groupBy { it.level }
        assertTrue((levels["Beginner"]?.size ?: 0) >= 100)
        assertTrue((levels["Elementary"]?.size ?: 0) >= 100)
        assertTrue((levels["Intermediate"]?.size ?: 0) >= 100)

        exercises.forEach { ex ->
            assertTrue("Missing Nepali prompt for ${ex.id}", ex.nepaliPrompt.isNotBlank())
            val joined = ex.tokens.joinToString(" ")
            val expected = ex.answer.trimEnd('.', '?', '!')
            assertEquals("Tokens mismatch for ${ex.id}", expected, joined)
            assertFalse("Slash in answer ${ex.id}", ex.answer.contains("/"))
        }
    }

    @Test
    fun dialoguesAndPassages_load48ValidGradedItems() {
        val items = OthersContentLoader.parseDialoguesPassages(
            assetFile("grammar/dialogues_passages.json").readText(Charsets.UTF_8)
        )
        assertEquals(48, items.size)
        assertEquals(28, items.count { it.type == "dialogue" })
        assertEquals(20, items.count { it.type == "passage" })

        items.forEach { item ->
            assertTrue("Missing lines for ${item.id}", item.lines.size >= 3)
            assertTrue("Missing keyVocab for ${item.id}", item.keyVocab.isNotEmpty())
            assertTrue("Missing questions for ${item.id}", item.questions.isNotEmpty())
            item.lines.forEach { line ->
                assertFalse("Slash in line for ${item.id}: ${line.korean}", line.korean.contains("/"))
            }
            item.questions.forEach { q ->
                assertTrue("Invalid correctIndex in ${item.id}", q.correctIndex in q.options.indices)
            }
        }
    }

    @Test
    fun timeHelper_generatesExpectedStringsAndMatchesVariants() {
        val t330 = KoreanTimeHelper.TimePrompt(hour = 3, minute = 30)
        assertEquals(listOf("세 시 반", "세 시 삼십 분"), KoreanTimeHelper.expectedAnswers(t330))
        assertTrue(KoreanTimeHelper.matchesTimeAnswer("세 시 반", t330))
        assertTrue(KoreanTimeHelper.matchesTimeAnswer("세시반", t330))
        assertTrue(KoreanTimeHelper.matchesTimeAnswer("세 시 삼십 분", t330))
        assertTrue(KoreanTimeHelper.matchesTimeAnswer("세시삼십분이에요.", t330))
        assertFalse(KoreanTimeHelper.matchesTimeAnswer("네 시 반", t330))

        val t1205Pm = KoreanTimeHelper.TimePrompt(hour = 12, minute = 5, periodKorean = "오후", periodEnglish = "PM")
        assertEquals("PM 12:05", KoreanTimeHelper.formatDigital(t1205Pm))
        assertTrue(KoreanTimeHelper.matchesTimeAnswer("오후 열두 시 오 분", t1205Pm))
        assertTrue(KoreanTimeHelper.matchesTimeAnswer("오후열두시오분", t1205Pm))

        val t800 = KoreanTimeHelper.TimePrompt(hour = 8, minute = 0)
        assertTrue(KoreanTimeHelper.matchesTimeAnswer("여덟 시", t800))
        assertTrue(KoreanTimeHelper.matchesTimeAnswer("여덟 시 정각", t800))
    }

    @Test
    fun priceHelper_formatsAndMatchesKoreanWonAccurately() {
        assertEquals("오백 원", KoreanPriceHelper.priceToKorean(500))
        assertEquals("천 원", KoreanPriceHelper.priceToKorean(1000))
        assertEquals("천백십 원", KoreanPriceHelper.priceToKorean(1110))
        assertEquals("만 원", KoreanPriceHelper.priceToKorean(10000))
        assertEquals("만 일 원", KoreanPriceHelper.priceToKorean(10001))
        assertEquals("이만 사천오백 원", KoreanPriceHelper.priceToKorean(24500))
        assertEquals("십만 원", KoreanPriceHelper.priceToKorean(100000))
        assertEquals("백오만 원", KoreanPriceHelper.priceToKorean(1050000))
        assertEquals("이백삼십사만 오백 원", KoreanPriceHelper.priceToKorean(2340500))

        assertTrue(KoreanPriceHelper.matchesPriceAnswer("이만 사천오백 원", 24500))
        assertTrue(KoreanPriceHelper.matchesPriceAnswer("이만사천오백원", 24500))
        assertTrue(KoreanPriceHelper.matchesPriceAnswer("이만사천오백", 24500))
        assertFalse(KoreanPriceHelper.matchesPriceAnswer("삼만 원", 24500))
    }

    @Test
    fun grammarQuiz_loadsAtLeast3000CleanFourOptionQuestions() {
        val raw = assetFile("grammar/grammar_quiz.json").readText(Charsets.UTF_8)
        val questions = GrammarQuizRepository.parseJson(raw)

        assertTrue("Expected at least 5000 questions, got ${questions.size}", questions.size >= 5000)
        assertEquals(5500, questions.size)

        val blankCount = questions.count { it.mode == "blank" }
        val meaningCount = questions.count { it.mode == "meaning" }
        val nounCount = questions.count { it.category == "noun" }
        val verbCount = questions.count { it.category == "verb" }

        assertTrue("Expected >= 3500 blank questions, got $blankCount", blankCount >= 3500)
        assertTrue("Expected >= 400 meaning questions, got $meaningCount", meaningCount >= 400)
        assertTrue("Expected >= 1000 noun questions, got $nounCount", nounCount >= 1000)
        assertTrue("Expected >= 2000 verb questions, got $verbCount", verbCount >= 2000)

        // Ensure questions are shuffled across categories and modes (not grouped)
        val first50 = questions.take(50)
        assertTrue("Expected mixed noun/verb in first 50", first50.any { it.category == "noun" } && first50.any { it.category == "verb" })
        assertTrue("Expected mixed blank/meaning in first 50", first50.any { it.mode == "blank" } && first50.any { it.mode == "meaning" })

        questions.forEach { q ->
            assertTrue("Unexpected mode ${q.mode} in ${q.id}", q.mode == "blank" || q.mode == "meaning")
            if (q.mode == "blank") {
                assertTrue("Expected blank placeholder _____ in ${q.id}", q.questionKorean.contains("_____"))
            }
            assertTrue("Blank Korean prompt in ${q.id}", q.questionKorean.isNotBlank())
            assertTrue("Blank Nepali prompt in ${q.id}", q.questionNepali.isNotBlank())
            assertEquals("Expected 4 options in ${q.id}", 4, q.options.size)
            assertEquals("Expected 4 distinct options in ${q.id}", 4, q.options.toSet().size)
            assertTrue("Invalid correctIndex in ${q.id}", q.correctIndex in 0..3)
            assertFalse("Slash in questionKorean ${q.id}", q.questionKorean.contains("/"))
        }
    }

    @Test
    fun newOthersTopics_loadCleanCompleteData() {
        val speechSections = OthersContentLoader.parseSpeechLevels(
            assetFile("grammar/speech_levels.json").readText(Charsets.UTF_8)
        )
        assertEquals(8, speechSections.size)
        speechSections.forEach { sec ->
            assertTrue("Missing items in ${sec.id}", sec.items.isNotEmpty())
            sec.items.forEach { item ->
                assertTrue(item.label.isNotBlank())
                assertTrue(item.nepali.isNotBlank())
                assertFalse("Slash in exampleKorean ${item.label}", item.exampleKorean.contains("/"))
                item.examples.forEach { ex ->
                    assertFalse("Slash in extra exampleKorean ${item.label}", ex.korean.contains("/"))
                }
            }
        }

        val shortenedCats = OthersContentLoader.parseShortenedWords(
            assetFile("grammar/shortened_words.json").readText(Charsets.UTF_8)
        )
        assertEquals(6, shortenedCats.size)
        val totalShortened = shortenedCats.sumOf { it.items.size }
        assertTrue("Expected >= 90 shortened words, got $totalShortened", totalShortened >= 90)
        shortenedCats.forEach { cat ->
            cat.items.forEach { item ->
                assertTrue(item.fullForm.isNotBlank() && item.shortForm.isNotBlank())
                assertFalse("Slash in shortened example ${item.shortForm}", item.exampleKorean.contains("/"))
                item.examples.forEach { ex ->
                    assertFalse("Slash in extra shortened example ${item.shortForm}", ex.korean.contains("/"))
                }
            }
        }

        val hanjaRoots = OthersContentLoader.parseHanjaRoots(
            assetFile("grammar/hanja_roots.json").readText(Charsets.UTF_8)
        )
        assertTrue("Expected >= 100 hanja roots, got ${hanjaRoots.size}", hanjaRoots.size >= 100)
        hanjaRoots.forEach { root ->
            assertTrue(root.hanja.isNotBlank() && root.meaningNepali.isNotBlank())
            assertTrue("Missing derived words for ${root.id}", root.words.size >= 4)
            root.words.forEach { w ->
                assertFalse("Slash in hanja word ${w.korean}", w.korean.contains("/"))
            }
        }

        val collocations = OthersContentLoader.parseCollocations(
            assetFile("grammar/collocations.json").readText(Charsets.UTF_8)
        )
        assertTrue("Expected >= 18 collocation groups, got ${collocations.size}", collocations.size >= 18)
        val totalCollocations = collocations.sumOf { it.items.size }
        assertTrue("Expected >= 120 collocation pairs, got $totalCollocations", totalCollocations >= 120)
        assertTrue(collocations.any { grp -> grp.items.any { it.phrase == "시험을 보다" } })
        collocations.forEach { grp ->
            grp.items.forEach { item ->
                assertTrue(item.phrase.isNotBlank() && item.nepali.isNotBlank())
                assertFalse("Slash in collocation example ${item.phrase}", item.exampleKorean.contains("/"))
                item.examples.forEach { ex ->
                    assertFalse("Slash in extra collocation example ${item.phrase}", ex.korean.contains("/"))
                }
            }
        }
    }
}
