package com.example

import com.example.data.ConfusingGrammarLoader
import com.example.data.LibraryBooksRepository
import com.example.data.WordStudyLoader
import com.squareup.moshi.Moshi
import com.squareup.moshi.Types
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class GrammarExtrasLoaderTest {

    private fun assetFile(relativePath: String): File {
        return listOf(
            File("app/src/main/assets/$relativePath"),
            File("src/main/assets/$relativePath")
        ).first { it.exists() }
    }

    @Test
    fun parseConfusingGrammar_loadsAll34PartsAndClosingSectionsCleanly() {
        val raw = assetFile("grammar/confusing_grammar_guide.txt").readText(Charsets.UTF_8)
        val guide = ConfusingGrammarLoader.parseGuide(raw)

        assertEquals(37, guide.chapters.size)
        assertEquals("Part 1", guide.chapters.first().badge)
        assertTrue(guide.chapters.first().title.contains("에 vs 에서"))
        assertEquals("Part 34", guide.chapters[33].badge)
        assertEquals("Summary", guide.chapters.last().badge)

        guide.chapters.forEach { ch ->
            assertTrue("Blank title for ${ch.badge}", ch.title.isNotBlank())
            assertTrue("Empty blocks for ${ch.badge}", ch.blocks.isNotEmpty())
            assertTrue("Empty rawText for ${ch.badge}", ch.rawText.isNotBlank())
            ch.blocks.forEach { block ->
                if (block is com.example.data.TenseBlock.SubHeading) {
                    assertFalse("Markdown hash leaked into SubHeading: ${block.text}", block.text.startsWith("#"))
                }
                if (block is com.example.data.TenseBlock.TableBlock) {
                    block.rows.forEach { row ->
                        assertFalse(
                            "Table separator row leaked into ${ch.badge}: $row",
                            row.all { cell -> cell.matches(Regex("^[:\\-\\s]+$")) }
                        )
                    }
                }
            }
        }
    }

    @Test
    fun parseAdverbs_loadsRichCleanExamples() {
        val raw = assetFile("grammar/adverbs.json").readText(Charsets.UTF_8)
        val adverbs = WordStudyLoader.parseJson(raw)

        assertTrue("Expected at least 140 adverbs", adverbs.size >= 140)
        assertEquals("Duplicate adverb IDs found", adverbs.size, adverbs.map { it.id }.toSet().size)

        val words = adverbs.flatMap { it.korean.split("/") }.map { it.trim() }.toSet()
        listOf(
            "아주", "너무", "정말", "많이", "조금", "빨리", "잘", "못", "항상", "아직", "벌써", "이미",
            "지금", "이제", "언제나", "늘", "조만간", "한편", "아쉽게도", "안타깝게도",
            "불행히", "그러므로", "따라서", "도저히", "심지어", "차라리", "의외로"
        ).forEach { expected ->
            assertTrue("Expected '$expected' in adverbs", words.contains(expected))
        }

        adverbs.forEach { entry ->
            assertTrue("Missing Nepali meaning for ${entry.korean}", entry.nepaliMeaning.isNotBlank())
            assertTrue("Missing Nepali explanation for ${entry.korean}", entry.explanationNepali.isNotBlank())
            assertTrue("Expected at least 5 examples for ${entry.korean}", entry.examples.size >= 5)
            assertEquals(
                "Duplicate example keys found in ${entry.id}",
                entry.examples.size,
                entry.examples.map { it.korean }.toSet().size
            )
            entry.examples.forEach { ex ->
                assertTrue("Missing Korean example for ${entry.korean}", ex.korean.isNotBlank())
                assertTrue("Missing Nepali example for ${entry.korean}", ex.nepali.isNotBlank())
                assertFalse("Korean TTS example should not contain '/': ${ex.korean}", ex.korean.contains("/"))
            }
        }
    }

    @Test
    fun parseConnectors_loadsComprehensiveSentenceConnectorsWithRichExamples() {
        val raw = assetFile("grammar/connectors.json").readText(Charsets.UTF_8)
        val connectors = WordStudyLoader.parseJson(raw)

        assertTrue("Expected at least 65 sentence connectors", connectors.size >= 65)
        val words = connectors.map { it.korean }.toSet()
        listOf(
            "그리고", "그래서", "그런데", "근데", "하지만", "그러나", "그렇지만",
            "그래도", "그러니까", "그러므로", "따라서", "왜냐하면", "덕분에",
            "그 바람에", "게다가", "먼저", "그 다음에", "그러고 나서", "마지막으로",
            "그러면", "그럼", "그렇지 않으면", "아니면", "반면에", "오히려",
            "예를 들면", "즉", "결국", "어쨌든", "아무튼", "사실은"
        ).forEach { expected ->
            assertTrue("Expected '$expected' in connectors", words.contains(expected))
        }

        connectors.forEach { entry ->
            assertTrue("Missing Nepali meaning for ${entry.korean}", entry.nepaliMeaning.isNotBlank())
            assertTrue("Missing Nepali explanation for ${entry.korean}", entry.explanationNepali.isNotBlank())
            assertTrue("Expected at least 5 examples for ${entry.korean}", entry.examples.size >= 5)
            entry.examples.forEach { ex ->
                assertTrue("Missing Korean example for ${entry.korean}", ex.korean.isNotBlank())
                assertTrue("Missing Nepali example for ${entry.korean}", ex.nepali.isNotBlank())
                assertFalse("Korean TTS example should not contain '/': ${ex.korean}", ex.korean.contains("/"))
            }
        }
    }

    @Test
    fun parseLibraryBooks_loadsAll120BooksWithValidUrlsCoversAndPracticeLinks() {
        val raw = assetFile("books/library_books.json").readText(Charsets.UTF_8)
        val books = LibraryBooksRepository.parseJson(raw)

        assertEquals(120, books.size)
        assertEquals(120, books.map { it.id }.toSet().size)
        assertEquals(120, books.map { it.url }.toSet().size)

        val epubTitles = books.filter { it.isEpub() }.map { it.title }.toSet()
        assertEquals(
            setOf(
                "Korean Made Simple (epub, same book as the PDF)",
                "Essential Korean Vocabulary (epub, same book as the PDF)",
                "Korean Conversation Made Natural",
                "Learn Korean with 10 Best Tales of Korea (epub)"
            ),
            epubTitles
        )

        assertTrue(books.none { it.category.contains("Intermediate", ignoreCase = true) })

        val categories = books.map { it.category }.distinct()
        assertEquals(
            listOf(
                "1. Start Here: Hangul (Korean Alphabet)",
                "2. Beginner Textbooks and Courses",
                "3. Grammar",
                "4. Numbers and Counters",
                "5. Vocabulary and Word Lists",
                "6. Phrases and Conversation",
                "7. Dictionaries",
                "8. Reading Practice and Culture",
                "9. EPS TOPIK Exam Preparation",
                "10. Not Korean (English Books)"
            ),
            categories
        )

        val titles = books.map { it.title }
        assertEquals(
            titles.indexOf("Learn to Read Korean in 60 Minutes") + 1,
            titles.indexOf("Korean Hangeul for Beginners Say it Like a Korean")
        )
        assertEquals(
            titles.indexOf("Korean Made Simple") + 1,
            titles.indexOf("Korean Made Simple (epub, same book as the PDF)")
        )
        assertEquals(
            titles.indexOf("Fluent Korean from K-Pop and K-Drama") + 1,
            titles.indexOf("Hello Korean Volume 1 The Language Study Guide for K-Pop and K-Drama Fans")
        )
        assertEquals(
            titles.indexOf("How to Study Korean Unit 1 Lesson 5") + 1,
            titles.indexOf("How to Study Korean Unit 1 to 5 Workbook")
        )
        assertEquals(
            titles.indexOf("Changing Action Verbs to Adjectives") + 1,
            titles.indexOf("Verbs Conjugation")
        )
        assertEquals(
            titles.indexOf("Common Mistakes Korean Learners Make 100 Ways to Sound More Natural in Korean") + 1,
            titles.indexOf("Korean Grammar Language Study Card")
        )
        assertEquals(
            titles.indexOf("Korean Grammar Language Study Card") + 1,
            titles.indexOf("Lets Study Korean Complete Practice Work Book for Grammar, Spelling, Vocabulary and Reading Comprehension")
        )
        assertEquals(
            titles.indexOf("TOPIK Korean Language Learning Book for Beginners") + 1,
            titles.indexOf("TOPIK Korean Vocabulary 40 for Beginner Hangul Study Book")
        )
        assertEquals(
            titles.indexOf("TOPIK Korean Vocabulary 40 for Beginner Hangul Study Book") + 1,
            titles.indexOf("Korean Vocabulary Language Study Card")
        )
        assertEquals(
            titles.indexOf("Learn Korean with 10 Best Tales of Korea (epub)") + 1,
            titles.indexOf("Learn Korean Parallel Text Easy Stories")
        )
        assertEquals(
            titles.indexOf("Short Stories in Korean for Intermediate Learners") - 1,
            titles.indexOf("Learn Korean Parallel Text Easy Stories")
        )
        assertEquals(
            titles.indexOf("1000 Key Korean Idioms and Proverbs") + 1,
            titles.indexOf("100 Korean Idioms and Slang")
        )
        assertEquals(
            titles.indexOf("Korean Slang As Much as a Rats Tail") + 1,
            titles.indexOf("As Much as a Rats Tail Korean Slang (Bilingual Edition)")
        )
        assertEquals(
            titles.indexOf("Korean Slang Expressions") + 1,
            titles.indexOf("Korean Slang Expressions Vol 2")
        )
        assertEquals(
            titles.indexOf("Korean Slang Expressions Vol 2") + 1,
            titles.indexOf("Korean Slang and Colloquial Expressions")
        )
        assertEquals(
            titles.indexOf("Korean Slang and Colloquial Expressions") + 1,
            titles.indexOf("Dirty Korean Everyday Slang from Whats Up to F Off")
        )

        val epsBooks = books.filter { it.category == "9. EPS TOPIK Exam Preparation" }
        assertEquals(
            listOf(
                "EPS TOPIK 1 Revised Edition Textbook",
                "EPS TOPIK 2 Revised Edition Textbook",
                "EPS TOPIK Reading 1 Korean Language Test",
                "EPS TOPIK Reading 2 Korean Language Test",
                "EPS TOPIK Listening 1 Korean Language Test",
                "EPS TOPIK Listening 2 Korean Language Test"
            ),
            epsBooks.map { it.title }
        )

        books.forEach { book ->
            assertTrue("Blank title for ${book.id}", book.title.isNotBlank())
            assertTrue("Blank url for ${book.id}", book.url.startsWith("https://"))
            assertTrue("Missing coverAsset for ${book.id}", book.coverAsset.isNotBlank())
            val coverFile = assetFile(book.coverAsset)
            assertTrue("Missing cover image ${book.coverAsset}", coverFile.exists() && coverFile.length() > 500L)
        }

        val practiceLinks = LibraryBooksRepository.questionsPracticeLinks
        assertEquals(4, practiceLinks.size)
        assertEquals(
            listOf("Ashish language institute", "Ganada language institute", "Lotus institute", "Sets"),
            practiceLinks.map { it.title }
        )
        assertTrue(practiceLinks.all { it.url.startsWith("https://drive.google.com/drive/folders/") })
    }

    @Suppress("UNCHECKED_CAST")
    private fun parseGrammarVocabulary(relativePath: String): List<Map<String, Any?>> {
        val raw = assetFile(relativePath).readText(Charsets.UTF_8)
        val moshi = Moshi.Builder().build()
        val mapType = Types.newParameterizedType(Map::class.java, String::class.java, Any::class.java)
        val adapter = moshi.adapter<Map<String, Any?>>(mapType)
        val root = adapter.fromJson(raw)!!
        return root["vocabulary"] as List<Map<String, Any?>>
    }

    @Suppress("UNCHECKED_CAST")
    @Test
    fun nounAndVerbGrammar_haveExpandedCleanExamples() {
        val nouns = parseGrammarVocabulary("grammar/noun_grammar.json")
        assertEquals(115, nouns.size)
        nouns.forEach { item ->
            val word = item["korean_word"] as String
            val examples = item["examples"] as List<Map<String, Any?>>
            assertTrue("Noun '$word' has only ${examples.size} examples", examples.size >= 22)
            examples.forEach { ex ->
                val ko = (ex["korean"] as String).trim()
                val ne = (ex["nepali"] as String).trim()
                assertTrue("Blank Korean example in noun '$word'", ko.isNotBlank())
                assertTrue("Blank Nepali example in noun '$word'", ne.isNotBlank())
                assertFalse("Slash found in noun '$word' example: $ko", ko.contains("/"))
            }
        }

        val verbs = parseGrammarVocabulary("grammar/verb_grammar.json")
        assertEquals(156, verbs.size)
        verbs.forEach { item ->
            val word = item["korean_word"] as String
            val examples = item["examples"] as List<Map<String, Any?>>
            assertTrue("Verb '$word' has only ${examples.size} examples", examples.size >= 28)
            examples.forEach { ex ->
                val ko = (ex["korean"] as String).trim()
                val ne = (ex["nepali"] as String).trim()
                assertTrue("Blank Korean example in verb '$word'", ko.isNotBlank())
                assertTrue("Blank Nepali example in verb '$word'", ne.isNotBlank())
                assertFalse("Slash found in verb '$word' example: $ko", ko.contains("/"))
            }
        }
    }
}
