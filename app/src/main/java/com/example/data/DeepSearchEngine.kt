package com.example.data

import android.content.Context
import com.example.model.AntonymPair
import com.example.model.BatchimRule
import com.example.model.BatchimWord
import com.example.model.BookChapter
import com.example.model.BookWord
import com.example.model.EverydayWord
import com.example.model.ExtendedVerb
import com.example.model.GrammarItem
import com.example.model.HomonymGroup
import com.example.model.IrregularException
import com.example.model.IrregularVerbCategory
import com.example.model.IrregularVerbConjugation
import com.example.model.MultiMeaningWord
import com.example.model.PhraseItem
import com.example.model.SynonymGroup
import com.example.model.VocabularyWord
import com.example.util.PdfTextExtractor
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray

data class BookChapterRef(
    val chapterNumber: Int?,
    val chapterTitle: String
)

data class BookWordSearchHit(
    val word: BookWord,
    val chapterNumber: Int?,
    val chapterTitle: String,
    val foundInChapters: List<BookChapterRef> = emptyList()
)

data class BookPdfSearchHit(
    val chapter: BookChapter,
    val isDownloaded: Boolean,
    val pageNumber: Int?,
    val snippet: String,
    val matchedInTitleOnly: Boolean
)

data class PhraseSearchHit(
    val phrase: PhraseItem,
    val categoryTitle: String,
    val categoryFilename: String
)

data class IrregularSearchHit(
    val category: IrregularVerbCategory,
    val verb: IrregularVerbConjugation? = null,
    val exception: IrregularException? = null,
    val ruleNoteMatch: String? = null
)

data class CounterSearchHit(
    val item: CounterItem? = null,
    val quickMapPair: Pair<String, String>? = null
)

data class BatchimSearchHit(
    val rule: BatchimRule,
    val groupConsonant: String? = null,
    val word: BatchimWord? = null,
    val ruleSnippet: String? = null
)

data class HangulSearchHit(
    val consonant: HangulConsonant? = null,
    val vowel: HangulVowel? = null,
    val combination: HangulSyllableCombination? = null
)

data class BasicMeaningSearchHit(
    val entry: BasicMeaningEntry
)

data class DeepSearchResults(
    val query: String = "",
    val vocabularyWords: List<VocabularyWord> = emptyList(),
    val everydayWords: List<EverydayWord> = emptyList(),
    val bookWords: List<BookWordSearchHit> = emptyList(),
    val bookPdfs: List<BookPdfSearchHit> = emptyList(),
    val grammarItems: List<GrammarItem> = emptyList(),
    val phrases: List<PhraseSearchHit> = emptyList(),
    val irregularVerbs: List<IrregularSearchHit> = emptyList(),
    val counters: List<CounterSearchHit> = emptyList(),
    val batchim: List<BatchimSearchHit> = emptyList(),
    val antonyms: List<AntonymPair> = emptyList(),
    val synonyms: List<SynonymGroup> = emptyList(),
    val homonyms: List<HomonymGroup> = emptyList(),
    val multiMeanings: List<MultiMeaningWord> = emptyList(),
    val extendedVerbs: List<ExtendedVerb> = emptyList(),
    val basicMeanings: List<BasicMeaningSearchHit> = emptyList(),
    val hangul: List<HangulSearchHit> = emptyList(),
    val scannedSourcesCount: Int = 0
) {
    val totalCount: Int
        get() = vocabularyWords.size +
            everydayWords.size +
            bookWords.size +
            bookPdfs.size +
            grammarItems.size +
            phrases.size +
            irregularVerbs.size +
            counters.size +
            batchim.size +
            antonyms.size +
            synonyms.size +
            homonyms.size +
            multiMeanings.size +
            extendedVerbs.size +
            basicMeanings.size +
            hangul.size
}

object DeepSearchEngine {

    private var cachedBookWordHits: List<BookWordSearchHit>? = null
    private var cachedPhraseHits: List<PhraseSearchHit>? = null

    private fun getAllBookWordsWithChapters(context: Context): List<BookWordSearchHit> {
        cachedBookWordHits?.let { return it }
        val result = mutableListOf<BookWordSearchHit>()
        val seenKeys = HashSet<String>(8192)
        val chaptersByNum = BookMeaningsDataLoader.chapters.associateBy { it.chapterNumber }

        for (chNum in 1..60) {
            val ch = chaptersByNum[chNum]
            val title = ch?.let { "Ch. ${it.chapterNumber}: ${it.koreanTitle}" } ?: "Chapter $chNum"
            val words = BookMeaningsDataLoader.loadChapterWords(context, chNum)
            for (w in words) {
                result.add(BookWordSearchHit(word = w, chapterNumber = chNum, chapterTitle = title))
                seenKeys.add("${w.korean.trim()}|${w.english.trim()}")
            }
        }

        // Also scan words/new.json so any extra master vocabulary words not inside 1..60 are included
        try {
            val jsonString = context.assets.open("words/new.json").bufferedReader().use { it.readText() }
            val array = JSONArray(jsonString)
            for (i in 0 until array.length()) {
                val obj = array.optJSONObject(i) ?: continue
                val kr = obj.optString("korean", "").trim()
                val en = obj.optString("english", "").trim()
                val np = obj.optString("nepali", "").trim()
                val key = "$kr|$en"
                if (kr.isNotEmpty() && !seenKeys.contains(key)) {
                    seenKeys.add(key)
                    result.add(
                        BookWordSearchHit(
                            word = BookWord(id = obj.optInt("id", i + 1), korean = kr, english = en, nepali = np),
                            chapterNumber = null,
                            chapterTitle = "Master Book Vocabulary"
                        )
                    )
                }
            }
        } catch (_: Exception) {
        }

        cachedBookWordHits = result
        return result
    }

    private fun getAllPhrasesWithCategories(context: Context): List<PhraseSearchHit> {
        cachedPhraseHits?.let { return it }
        val result = mutableListOf<PhraseSearchHit>()
        val categories = PhrasesDataLoader.getCategories(context)
        for (cat in categories) {
            if (cat.isBadWords) continue
            val items = PhrasesDataLoader.getPhrasesForCategory(context, cat.filename)
            for (p in items) {
                result.add(PhraseSearchHit(phrase = p, categoryTitle = cat.title, categoryFilename = cat.filename))
            }
        }
        cachedPhraseHits = result
        return result
    }

    private fun matchesDeep(qLower: String, tokens: List<String>, vararg fields: String): Boolean {
        for (f in fields) {
            if (f.isNotEmpty() && f.lowercase().contains(qLower)) return true
        }
        if (tokens.size > 1) {
            val combined = buildString {
                for (f in fields) {
                    if (f.isNotEmpty()) {
                        append(f.lowercase()).append(' ')
                    }
                }
            }
            if (tokens.all { combined.contains(it) }) return true
        }
        return false
    }

    private fun extractSnippet(text: String, qLower: String, tokens: List<String>): String {
        val lower = text.lowercase()
        var idx = lower.indexOf(qLower)
        if (idx < 0 && tokens.isNotEmpty()) {
            for (t in tokens) {
                val ti = lower.indexOf(t)
                if (ti >= 0) {
                    idx = ti
                    break
                }
            }
        }
        if (idx < 0) return text.take(160).replace('\n', ' ').trim()
        val start = (idx - 55).coerceAtLeast(0)
        val end = (idx + qLower.length + 105).coerceAtMost(text.length)
        val prefix = if (start > 0) "…" else ""
        val suffix = if (end < text.length) "…" else ""
        return prefix + text.substring(start, end).replace(Regex("\\s+"), " ").trim() + suffix
    }

    suspend fun search(
        context: Context,
        rawQuery: String,
        allVocabulary: List<VocabularyWord>,
        allGrammar: List<GrammarItem>,
        everydayWordsInput: List<EverydayWord>,
        antonymsInput: List<AntonymPair>,
        synonymsInput: List<SynonymGroup>,
        homonymsInput: List<HomonymGroup>,
        multiMeaningsInput: List<MultiMeaningWord>,
        extendedVerbsInput: List<ExtendedVerb>,
        onProgress: (String) -> Unit = {}
    ): DeepSearchResults = withContext(Dispatchers.IO) {
        val q = rawQuery.trim()
        if (q.isEmpty()) return@withContext DeepSearchResults()
        val qLower = q.lowercase()
        val tokens = qLower.split(Regex("\\s+")).filter { it.isNotBlank() }.distinct()
        var sourcesScanned = 0

        // 1. Vocabulary & Everyday Words
        onProgress("Scanning core vocabulary & everyday words...")
        val everyday = everydayWordsInput.ifEmpty { ExtendedWordsDataLoader.loadEverydayWords(context) }
        val vocabMatches = allVocabulary.filter { w ->
            matchesDeep(
                qLower, tokens,
                w.koreanRaw, w.englishMeaning, w.nepaliMeaning, w.romanization, w.notes, w.categoryId
            ) || w.koreanWords.any { it.lowercase().contains(qLower) } ||
                w.englishMeanings.any { it.lowercase().contains(qLower) } ||
                w.nepaliMeanings.any { it.lowercase().contains(qLower) }
        }
        sourcesScanned++

        val everydayMatches = everyday.filter { w ->
            matchesDeep(qLower, tokens, w.korean, w.english, w.nepali)
        }
        sourcesScanned++

        // 2. Grammar JSONs (Noun + Verb Grammar)
        onProgress("Scanning noun & verb grammar explanations, synonyms & examples...")
        val grammarMatches = allGrammar.filter { item ->
            val inPrimary = matchesDeep(
                qLower, tokens,
                item.koreanWord, item.category, item.topic, item.explanation,
                item.primaryNepaliMeaning, item.primaryEnglishMeaning, item.primaryNepaliDefinition
            )
            val inRelations = item.synonyms.any { it.lowercase().contains(qLower) } ||
                item.antonyms.any { it.lowercase().contains(qLower) } ||
                item.allRelatedWords.any { it.lowercase().contains(qLower) }
            val inMeanings = item.meanings.any { m ->
                matchesDeep(
                    qLower, tokens,
                    m.englishMeaning, m.nepaliMeaning, m.nepaliDefinition,
                    m.relatedWords.joinToString(" ")
                )
            }
            val inExamples = item.examples.any { ex ->
                matchesDeep(qLower, tokens, ex.korean, ex.nepali)
            }
            inPrimary || inRelations || inMeanings || inExamples
        }
        sourcesScanned += 2

        // 3. Extended Vocabulary JSONs (antonyms, synonyms, homonyms, multi_meanings, verbs)
        onProgress("Scanning antonyms, synonyms, homonyms, multi-meanings & verbs...")
        val antonyms = antonymsInput.ifEmpty { ExtendedWordsDataLoader.loadAntonyms(context) }
        val synonyms = synonymsInput.ifEmpty { ExtendedWordsDataLoader.loadSynonyms(context) }
        val homonyms = homonymsInput.ifEmpty { ExtendedWordsDataLoader.loadHomonyms(context) }
        val multiMeanings = multiMeaningsInput.ifEmpty { ExtendedWordsDataLoader.loadMultiMeanings(context) }
        val extVerbs = extendedVerbsInput.ifEmpty { ExtendedWordsDataLoader.loadVerbs(context) }

        val antonymMatches = antonyms.filter { p ->
            matchesDeep(
                qLower, tokens,
                p.firstWord, p.firstEnglish, p.firstNepali,
                p.secondWord, p.secondEnglish, p.secondNepali
            )
        }
        val synonymMatches = synonyms.filter { g ->
            matchesDeep(qLower, tokens, g.synonyms.joinToString(" "), g.english, g.nepali)
        }
        val homonymMatches = homonyms.filter { g ->
            matchesDeep(qLower, tokens, g.word, g.words.joinToString(" ")) ||
                g.meanings.any { m -> matchesDeep(qLower, tokens, m.korean, m.english, m.nepali) }
        }
        val multiMeaningMatches = multiMeanings.filter { m ->
            matchesDeep(qLower, tokens, m.word) ||
                m.meanings.any { sub -> matchesDeep(qLower, tokens, m.word, sub.english, sub.nepali) }
        }
        val extVerbMatches = extVerbs.filter { v ->
            matchesDeep(qLower, tokens, v.korean, v.english, v.nepali, v.initialConsonant)
        }
        sourcesScanned += 5

        // 4. All 60 Book Chapter JSONs + words/new.json (deduplicated per word, listing all chapters found)
        onProgress("Deep-scanning all 60 book meaning chapters & master list...")
        val allBookWords = getAllBookWordsWithChapters(context)
        val rawBookWordMatches = allBookWords.filter { hit ->
            matchesDeep(qLower, tokens, hit.word.korean, hit.word.english, hit.word.nepali, hit.chapterTitle)
        }
        val groupedBookWordMap = LinkedHashMap<String, MutableList<BookWordSearchHit>>()
        for (hit in rawBookWordMatches) {
            val groupKey = hit.word.korean.trim().lowercase()
            groupedBookWordMap.getOrPut(groupKey) { mutableListOf() }.add(hit)
        }
        val bookWordMatches = groupedBookWordMap.values.map { group ->
            val preferredFirst = group.firstOrNull { it.chapterNumber != null } ?: group.first()
            val chapterRefs = group
                .asSequence()
                .map { BookChapterRef(it.chapterNumber, it.chapterTitle) }
                .distinctBy { it.chapterNumber to it.chapterTitle }
                .let { refs ->
                    val realChapters = refs.filter { it.chapterNumber != null }.toList()
                    realChapters.ifEmpty { refs.toList() }
                }
            preferredFirst.copy(foundInChapters = chapterRefs)
        }
        sourcesScanned += 61

        // 5. Downloaded PDFs + 60 Book Chapters Metadata
        val chapters = BookMeaningsDataLoader.chapters
        val downloadedCount = chapters.count { BookMeaningsDataLoader.isPdfDownloaded(context, it.chapterNumber) }
        onProgress(
            if (downloadedCount > 0) "Deep-scanning $downloadedCount downloaded book PDFs & 60 chapter indexes..."
            else "Scanning 60 book PDF chapter indexes..."
        )
        val pdfHits = mutableListOf<BookPdfSearchHit>()
        for (ch in chapters) {
            val isDownloaded = BookMeaningsDataLoader.isPdfDownloaded(context, ch.chapterNumber)
            val titleMatched = matchesDeep(
                qLower, tokens,
                "Chapter ${ch.chapterNumber}", ch.koreanTitle, ch.englishTitle, ch.nepaliTitle, ch.pdfFileName
            )
            var foundInsidePdf = false
            if (isDownloaded) {
                val pdfFile = BookMeaningsDataLoader.getLocalPdfFile(context, ch.chapterNumber)
                val pages = PdfTextExtractor.extractPages(pdfFile)
                var pageMatchCount = 0
                for (page in pages) {
                    if (matchesDeep(qLower, tokens, page.text)) {
                        foundInsidePdf = true
                        pdfHits.add(
                            BookPdfSearchHit(
                                chapter = ch,
                                isDownloaded = true,
                                pageNumber = page.pageNumber,
                                snippet = extractSnippet(page.text, qLower, tokens),
                                matchedInTitleOnly = false
                            )
                        )
                        pageMatchCount++
                        if (pageMatchCount >= 4) break
                    }
                }
            }
            if (!foundInsidePdf && titleMatched) {
                pdfHits.add(
                    BookPdfSearchHit(
                        chapter = ch,
                        isDownloaded = isDownloaded,
                        pageNumber = null,
                        snippet = "${ch.nepaliTitle} • ${ch.englishTitle}",
                        matchedInTitleOnly = true
                    )
                )
            }
        }
        sourcesScanned += downloadedCount.coerceAtLeast(1)

        // 6. All Phrase JSON files (56 unlocked phrase JSON files)
        onProgress("Deep-scanning all phrase JSON files...")
        val allPhrases = getAllPhrasesWithCategories(context)
        val phraseMatches = allPhrases.filter { hit ->
            matchesDeep(qLower, tokens, hit.phrase.korean, hit.phrase.english, hit.categoryTitle)
        }
        sourcesScanned += PhrasesDataLoader.getCategories(context).count { !it.isBadWords }

        // 7. Irregular Verbs (conjugations, exceptions, rules & notes)
        onProgress("Scanning irregular verb conjugations, exceptions & rules...")
        val irregularMatches = mutableListOf<IrregularSearchHit>()
        for (cat in IrregularVerbsData.CATEGORIES) {
            var matchedChild = false
            for (v in cat.verbs) {
                if (matchesDeep(qLower, tokens, v.base, v.meaning, v.formal, v.informal, v.cause, v.past, v.future)) {
                    irregularMatches.add(IrregularSearchHit(category = cat, verb = v))
                    matchedChild = true
                }
            }
            for (ex in cat.exceptions) {
                if (matchesDeep(qLower, tokens, ex.base, ex.meaning, ex.informal, ex.note)) {
                    irregularMatches.add(IrregularSearchHit(category = cat, exception = ex))
                    matchedChild = true
                }
            }
            val ruleTextMatched = matchesDeep(
                qLower, tokens,
                cat.koreanTitle, cat.nepaliTitle, cat.summaryRule, cat.shortExample, cat.fullRuleNepali,
                cat.whenChanges.joinToString(" "), cat.whenNotChanges.joinToString(" "),
                cat.steps.joinToString(" "), cat.examplesExplained.joinToString(" "),
                cat.notes.joinToString(" ")
            )
            if (ruleTextMatched && !matchedChild) {
                irregularMatches.add(
                    IrregularSearchHit(
                        category = cat,
                        ruleNoteMatch = cat.summaryRule
                    )
                )
            }
        }
        sourcesScanned++

        // 8. Korean Counters (53 counters + quick map rules)
        onProgress("Scanning Korean counters, forms, notes & batchim rules...")
        val counterMatches = mutableListOf<CounterSearchHit>()
        for (c in CountersData.allCounters) {
            val exampleText = c.examples.joinToString(" ") { "${it.first} ${it.second}" }
            if (matchesDeep(
                    qLower, tokens,
                    c.unit, c.title, c.category, c.ruleDescription,
                    c.forms.joinToString(" "), exampleText, c.specialNote
                )
            ) {
                counterMatches.add(CounterSearchHit(item = c))
            }
        }
        for (qm in CountersData.quickMapRules) {
            if (matchesDeep(qLower, tokens, qm.first, qm.second)) {
                counterMatches.add(CounterSearchHit(quickMapPair = qm))
            }
        }
        sourcesScanned++

        // 9. Batchim Rules & Example Words
        val batchimMatches = mutableListOf<BatchimSearchHit>()
        for (rule in BatchimData.rules) {
            var matchedWordInRule = false
            for (group in rule.consonantGroups) {
                for (word in group.words) {
                    if (matchesDeep(
                            qLower, tokens,
                            word.korean, word.english, word.nepali, group.consonant, group.nepaliSound
                        )
                    ) {
                        batchimMatches.add(
                            BatchimSearchHit(
                                rule = rule,
                                groupConsonant = "${group.consonant} (${group.nepaliSound})",
                                word = word
                            )
                        )
                        matchedWordInRule = true
                    }
                }
            }
            val ruleMetaMatched = matchesDeep(
                qLower, tokens,
                rule.title, rule.summary, rule.fullExplanation, rule.notes,
                rule.soundMappings.joinToString(" ") { "${it.first} ${it.second}" }
            )
            if (ruleMetaMatched && !matchedWordInRule) {
                batchimMatches.add(
                    BatchimSearchHit(
                        rule = rule,
                        ruleSnippet = rule.summary
                    )
                )
            }
        }
        sourcesScanned++

        // 10. Basic Meanings (Days, Numbers, Months, Dates, Time)
        onProgress("Scanning numbers, days, months, dates, time & Hangul charts...")
        val basicMeaningMatches = BasicMeaningsData.allSearchEntries
            .filter { entry ->
                matchesDeep(qLower, tokens, entry.sectionTitle, entry.korean, entry.english, entry.nepali, entry.categoryId)
            }
            .map { BasicMeaningSearchHit(it) }
        sourcesScanned++

        // 11. Hangul Alphabets (19 consonants + 21 vowels + 399 syllable combinations)
        val hangulMatches = mutableListOf<HangulSearchHit>()
        for (c in HangulAlphabetData.CONSONANTS) {
            if (matchesDeep(
                    qLower, tokens,
                    c.char, c.soundEnglish, c.soundNepali, c.pronunciationSyllable, c.nameKorean, c.nameEnglish
                )
            ) {
                hangulMatches.add(HangulSearchHit(consonant = c))
            }
        }
        for (v in HangulAlphabetData.ALL_VOWELS) {
            if (matchesDeep(qLower, tokens, v.char, v.soundEnglish, v.soundNepali, v.formation)) {
                hangulMatches.add(HangulSearchHit(vowel = v))
            }
        }
        for (combo in HangulAlphabetData.ALL_COMBINATIONS) {
            if (matchesDeep(
                    qLower, tokens,
                    combo.syllable, combo.consonantChar, combo.vowelChar,
                    combo.englishPronunciation, combo.nepaliPronunciation, combo.formation
                )
            ) {
                hangulMatches.add(HangulSearchHit(combination = combo))
            }
        }
        sourcesScanned++

        DeepSearchResults(
            query = q,
            vocabularyWords = vocabMatches,
            everydayWords = everydayMatches,
            bookWords = bookWordMatches,
            bookPdfs = pdfHits,
            grammarItems = grammarMatches,
            phrases = phraseMatches,
            irregularVerbs = irregularMatches,
            counters = counterMatches,
            batchim = batchimMatches,
            antonyms = antonymMatches,
            synonyms = synonymMatches,
            homonyms = homonymMatches,
            multiMeanings = multiMeaningMatches,
            extendedVerbs = extVerbMatches,
            basicMeanings = basicMeaningMatches,
            hangul = hangulMatches,
            scannedSourcesCount = sourcesScanned
        )
    }
}
