package com.example.util

import android.content.Context
import com.example.data.AuxiliaryVerbsGuideLoader
import com.example.data.BookMeaningsDataLoader
import com.example.data.ConfusingGrammarLoader
import com.example.data.DailyHomeworkRepository
import com.example.data.ExtendedWordsDataLoader
import com.example.data.GrammarAssetDataLoader
import com.example.data.HonorificsGuideLoader
import com.example.data.IndirectSpeechGuideLoader
import com.example.data.NegationGuideLoader
import com.example.data.NuanceEndingsGuideLoader
import com.example.data.OthersContentLoader
import com.example.data.ParticlesGuideLoader
import com.example.data.PhrasesDataLoader
import com.example.data.QuestionsGuideLoader
import com.example.data.ShadowingPassagesRepository
import com.example.data.SpokenFillersGuideLoader
import com.example.data.StudyProgressStore
import com.example.data.TenseBlock
import com.example.data.TenseDataLoader
import com.example.data.VocabularyData
import com.example.data.WordStudyLoader
import com.example.model.BookWord
import com.example.model.GrammarItem
import java.security.SecureRandom
import java.util.Calendar
import java.util.Locale
import kotlin.random.Random
import kotlin.random.asKotlinRandom

data class DailyLessonNotification(
    val title: String,
    val summary: String,
    val bigText: String,
    val lessonType: String = LESSON_TYPE_WORD,
    val lessonKey: String = ""
) {
    companion object {
        const val LESSON_TYPE_WORD = "word"
        const val LESSON_TYPE_GRAMMAR = "grammar"
    }
}

data class DailyLessonExample(
    val korean: String,
    val nepali: String = "",
    val english: String = "",
    val source: String = ""
)

data class DailyLessonDetail(
    val lessonType: String,
    val lessonKey: String,
    val headerLabel: String,
    val categoryLabel: String,
    val koreanTitle: String,
    val englishMeanings: List<String>,
    val nepaliMeanings: List<String>,
    val nepaliDefinitions: List<String>,
    val notes: String = "",
    val synonyms: List<String> = emptyList(),
    val antonyms: List<String> = emptyList(),
    val relatedWords: List<String> = emptyList(),
    val examples: List<DailyLessonExample> = emptyList(),
    val grammarItemId: String = ""
)

object DailyStudyContentPicker {

    private const val KEY_WOTD_DATE = "wotd_date_key"
    private const val KEY_WOTD_WORD = "wotd_selected_word"
    private const val KEY_WOTD_RECENT = "wotd_recent_words"

    private const val KEY_GOTD_DATE = "gotd_date_key"
    private const val KEY_GOTD_ID = "gotd_selected_id"
    private const val KEY_GOTD_RECENT = "gotd_recent_ids"

    private const val MAX_DIALOG_EXAMPLES = 12
    private val NON_HANGUL_REGEX = Regex("[^\\uAC00-\\uD7A3]")
    private val SENTENCE_SPLIT_REGEX = Regex("(?<=[.?!])\\s+")

    private val secureRandom by lazy { SecureRandom() }

    fun dayOfYearSeed(nowMillis: Long = System.currentTimeMillis()): Int {
        val cal = Calendar.getInstance().apply { timeInMillis = nowMillis }
        return cal.get(Calendar.YEAR) * 366 + cal.get(Calendar.DAY_OF_YEAR)
    }

    fun pickWordOfTheDay(
        context: Context,
        nowMillis: Long = System.currentTimeMillis(),
        forceFresh: Boolean = false,
        random: Random = secureRandom.asKotlinRandom()
    ): DailyLessonNotification {
        val appContext = context.applicationContext
        val grammarItems = GrammarAssetDataLoader.loadAllGrammarData(appContext)
        val pool = loadWordPool(appContext)
        if (pool.isEmpty()) {
            return DailyLessonNotification(
                title = "Word of the Day · 안녕하세요",
                summary = "Hello • नमस्ते",
                bigText = "English: Hello\nनेपाली: नमस्ते\n\nExample: 안녕하세요, 만나서 반가워요.\nनमस्ते, भेटेर खुसी लाग्यो।",
                lessonType = DailyLessonNotification.LESSON_TYPE_WORD,
                lessonKey = normalizeKey("안녕하세요")
            )
        }

        val today = DailyHomeworkRepository.todayDateKey(nowMillis)
        val savedDate = StudyProgressStore.getString(appContext, KEY_WOTD_DATE, "")
        val savedKey = StudyProgressStore.getString(appContext, KEY_WOTD_WORD, "")

        val selectedWord = if (!forceFresh && savedDate == today && savedKey.isNotBlank()) {
            pool.firstOrNull { normalizeKey(it.korean) == savedKey }
        } else {
            null
        } ?: run {
            val recent = StudyProgressStore.getStringSet(appContext, KEY_WOTD_RECENT).toMutableSet()
            val candidates = pool.filter { normalizeKey(it.korean) !in recent }
            val drawPool = if (candidates.isNotEmpty()) {
                candidates
            } else {
                recent.clear()
                pool
            }
            val picked = drawPool[random.nextInt(drawPool.size)]
            val pickedKey = normalizeKey(picked.korean)
            recent.add(pickedKey)
            StudyProgressStore.putStringSet(appContext, KEY_WOTD_RECENT, recent)
            if (!forceFresh || savedDate != today) {
                StudyProgressStore.putString(appContext, KEY_WOTD_DATE, today)
                StudyProgressStore.putString(appContext, KEY_WOTD_WORD, pickedKey)
            }
            picked
        }

        val examplePair = findExampleContainingWord(selectedWord.korean, grammarItems)
        return formatWordNotification(selectedWord, examplePair)
    }

    fun pickGrammarOfTheDay(
        context: Context,
        nowMillis: Long = System.currentTimeMillis(),
        forceFresh: Boolean = false,
        random: Random = secureRandom.asKotlinRandom()
    ): DailyLessonNotification {
        val appContext = context.applicationContext
        val grammarItems = GrammarAssetDataLoader.loadAllGrammarData(appContext)
            .filter {
                it.koreanWord.isNotBlank() &&
                    (it.primaryEnglishMeaning.isNotBlank() || it.primaryNepaliMeaning.isNotBlank())
            }

        if (grammarItems.isEmpty()) {
            return DailyLessonNotification(
                title = "Grammar of the Day · V/A + 아요/어요/해요",
                summary = "Polite present tense • विनम्र वर्तमान काल",
                bigText = "English: Polite present tense\nनेपाली: विनम्र वर्तमान काल\n\nExample: 저는 매일 한국어를 공부해요.\nम हरेक दिन कोरियन भाषा पढ्छु।",
                lessonType = DailyLessonNotification.LESSON_TYPE_GRAMMAR,
                lessonKey = ""
            )
        }

        val today = DailyHomeworkRepository.todayDateKey(nowMillis)
        val savedDate = StudyProgressStore.getString(appContext, KEY_GOTD_DATE, "")
        val savedId = StudyProgressStore.getString(appContext, KEY_GOTD_ID, "")

        val selected = if (!forceFresh && savedDate == today && savedId.isNotBlank()) {
            grammarItems.firstOrNull { grammarKey(it) == savedId }
        } else {
            null
        } ?: run {
            val recent = StudyProgressStore.getStringSet(appContext, KEY_GOTD_RECENT).toMutableSet()
            val candidates = grammarItems.filter { grammarKey(it) !in recent }
            val drawPool = if (candidates.isNotEmpty()) {
                candidates
            } else {
                recent.clear()
                grammarItems
            }
            val picked = drawPool[random.nextInt(drawPool.size)]
            val pickedId = grammarKey(picked)
            recent.add(pickedId)
            StudyProgressStore.putStringSet(appContext, KEY_GOTD_RECENT, recent)
            if (!forceFresh || savedDate != today) {
                StudyProgressStore.putString(appContext, KEY_GOTD_DATE, today)
                StudyProgressStore.putString(appContext, KEY_GOTD_ID, pickedId)
            }
            picked
        }

        return formatGrammarNotification(selected)
    }

    fun loadLessonDetail(
        context: Context,
        lessonType: String,
        lessonKey: String = ""
    ): DailyLessonDetail {
        val appContext = context.applicationContext
        return if (lessonType == DailyLessonNotification.LESSON_TYPE_GRAMMAR) {
            loadGrammarDetail(appContext, lessonKey)
        } else {
            loadWordDetail(appContext, lessonKey)
        }
    }

    private fun loadWordDetail(context: Context, lessonKey: String): DailyLessonDetail {
        val pool = loadWordPool(context)
        val normalizedTarget = normalizeKey(lessonKey)
        val fallbackKey = normalizeKey(StudyProgressStore.getString(context, KEY_WOTD_WORD, ""))

        val word = pool.firstOrNull { normalizeKey(it.korean) == normalizedTarget }
            ?: pool.firstOrNull { normalizeKey(it.korean) == fallbackKey }
            ?: run {
                val picked = pickWordOfTheDay(context)
                pool.firstOrNull { normalizeKey(it.korean) == normalizeKey(picked.lessonKey) }
                    ?: BookWord(id = 0, korean = "안녕하세요", english = "Hello", nepali = "नमस्ते")
            }

        val vocabMatch = VocabularyData.allWords.firstOrNull {
            normalizeKey(it.koreanRaw) == normalizeKey(word.korean) ||
                it.koreanWords.any { token -> normalizeKey(token) == normalizeKey(word.korean) }
        }
        val categoryLabel = vocabMatch?.let { v ->
            VocabularyData.categories.firstOrNull { it.id == v.categoryId }?.let { cat ->
                "${cat.englishTitle} · ${cat.nepaliTitle}"
            }
        } ?: "Vocabulary"

        val enList = word.english.split('/').map { it.trim() }.filter { it.isNotBlank() }.distinct()
        val neList = word.nepali.split('/').map { it.trim() }.filter { it.isNotBlank() }.distinct()
        val richExamples = collectRichExamplesForWord(context, word.korean)

        return DailyLessonDetail(
            lessonType = DailyLessonNotification.LESSON_TYPE_WORD,
            lessonKey = normalizeKey(word.korean),
            headerLabel = "Word of the Day",
            categoryLabel = categoryLabel,
            koreanTitle = word.korean,
            englishMeanings = enList,
            nepaliMeanings = neList,
            nepaliDefinitions = emptyList(),
            notes = vocabMatch?.notes.orEmpty(),
            examples = richExamples
        )
    }

    private fun loadGrammarDetail(context: Context, lessonKey: String): DailyLessonDetail {
        val grammarItems = GrammarAssetDataLoader.loadAllGrammarData(context)
            .filter {
                it.koreanWord.isNotBlank() &&
                    (it.primaryEnglishMeaning.isNotBlank() || it.primaryNepaliMeaning.isNotBlank())
            }
        val normalizedTarget = lessonKey.trim()
        val savedKey = StudyProgressStore.getString(context, KEY_GOTD_ID, "")

        val item = grammarItems.firstOrNull { grammarKey(it) == normalizedTarget }
            ?: grammarItems.firstOrNull { grammarKey(it) == savedKey }
            ?: run {
                val picked = pickGrammarOfTheDay(context)
                grammarItems.firstOrNull { grammarKey(it) == picked.lessonKey } ?: grammarItems.firstOrNull()
            }

        if (item == null) {
            return DailyLessonDetail(
                lessonType = DailyLessonNotification.LESSON_TYPE_GRAMMAR,
                lessonKey = "",
                headerLabel = "Grammar of the Day",
                categoryLabel = "Korean Grammar",
                koreanTitle = "V/A + 아요/어요/해요",
                englishMeanings = listOf("Polite present tense"),
                nepaliMeanings = listOf("विनम्र वर्तमान काल"),
                nepaliDefinitions = listOf("दैनिक कुराकानीमा सबैभन्दा बढी प्रयोग हुने विनम्र वर्तमान काल।"),
                examples = listOf(
                    DailyLessonExample(
                        korean = "저는 매일 한국어를 공부해요.",
                        nepali = "म हरेक दिन कोरियन भाषा पढ्छु।"
                    )
                )
            )
        }

        val englishMeanings = item.meanings
            .map { it.englishMeaning.trim() }
            .filter { it.isNotBlank() }
            .distinct()
        val nepaliMeanings = item.meanings
            .map { it.nepaliMeaning.trim() }
            .filter { it.isNotBlank() }
            .distinct()
        val nepaliDefs = item.meanings
            .map { it.nepaliDefinition.trim() }
            .filter { it.isNotBlank() }
            .distinct()
            .ifEmpty {
                listOfNotNull(item.explanation.trim().takeIf { it.isNotBlank() })
            }

        val categoryParts = listOf(item.category.trim(), item.topic.trim())
            .filter { it.isNotBlank() }
            .distinct()
            .joinToString(" · ")

        val examples = collectRichExamplesForGrammar(context, item)

        return DailyLessonDetail(
            lessonType = DailyLessonNotification.LESSON_TYPE_GRAMMAR,
            lessonKey = grammarKey(item),
            headerLabel = "Grammar of the Day",
            categoryLabel = categoryParts.ifBlank { "Korean Grammar" },
            koreanTitle = item.koreanWord,
            englishMeanings = englishMeanings,
            nepaliMeanings = nepaliMeanings,
            nepaliDefinitions = nepaliDefs,
            synonyms = item.synonyms,
            antonyms = item.antonyms,
            relatedWords = item.allRelatedWords,
            examples = examples,
            grammarItemId = item.id
        )
    }

    private fun collectRichExamplesForWord(
        context: Context,
        koreanWord: String
    ): List<DailyLessonExample> {
        val searchNeedles = extractWordNeedles(koreanWord)
        if (searchNeedles.isEmpty()) return emptyList()

        val collected = ArrayList<DailyLessonExample>(MAX_DIALOG_EXAMPLES * 2)
        val seenKorean = HashSet<String>(MAX_DIALOG_EXAMPLES * 3)

        fun tryAdd(korean: String, nepali: String = "", english: String = "", source: String = "") {
            if (collected.size >= MAX_DIALOG_EXAMPLES * 2) return
            val ko = korean.trim()
            if (ko.isBlank() || ko.length > 120) return
            if (nepali.isBlank() && english.isBlank()) return
            if (!matchesAnyNeedle(ko, searchNeedles)) return
            val norm = normalizeKey(ko)
            if (seenKorean.add(norm)) {
                collected.add(
                    DailyLessonExample(
                        korean = ko,
                        nepali = nepali.trim(),
                        english = english.trim(),
                        source = source
                    )
                )
            }
        }

        runCatching {
            GrammarAssetDataLoader.loadAllGrammarData(context).forEach { g ->
                g.examples.forEach { ex ->
                    tryAdd(ex.korean, nepali = ex.nepali, source = g.koreanWord)
                }
            }
        }
        runCatching {
            WordStudyLoader.loadAdverbs(context).forEach { entry ->
                entry.examples.forEach { ex -> tryAdd(ex.korean, nepali = ex.nepali, source = "Adverbs") }
            }
            WordStudyLoader.loadConnectors(context).forEach { entry ->
                entry.examples.forEach { ex -> tryAdd(ex.korean, nepali = ex.nepali, source = "Connectors") }
            }
        }
        runCatching {
            OthersContentLoader.loadDialoguesPassages(context).forEach { dlg ->
                dlg.lines.forEach { line ->
                    tryAdd(line.korean, nepali = line.nepali, source = "Dialogue")
                }
            }
        }
        runCatching {
            listOf(
                { ParticlesGuideLoader.loadGuide(context) },
                { TenseDataLoader.loadGuide(context) },
                { NegationGuideLoader.loadGuide(context) },
                { AuxiliaryVerbsGuideLoader.loadGuide(context) },
                { NuanceEndingsGuideLoader.loadGuide(context) },
                { ConfusingGrammarLoader.loadGuide(context) },
                { HonorificsGuideLoader.loadGuide(context) },
                { IndirectSpeechGuideLoader.loadGuide(context) },
                { QuestionsGuideLoader.loadGuide(context) }
            ).forEach { loader ->
                runCatching {
                    loader().chapters.forEach { ch ->
                        ch.blocks.filterIsInstance<TenseBlock.ExampleBlock>().forEach { ex ->
                            tryAdd(ex.korean, nepali = ex.nepaliMeaning.orEmpty(), source = ch.title)
                        }
                    }
                }
            }
        }
        runCatching {
            SpokenFillersGuideLoader.loadItems(context).forEach { sf ->
                sf.conversations.forEach { conv ->
                    conv.lines.forEach { line ->
                        tryAdd(line.korean, nepali = line.meaning.orEmpty(), source = "Spoken")
                    }
                }
            }
        }
        runCatching {
            PhrasesDataLoader.getAllPhrases(context).forEach { phrase ->
                tryAdd(phrase.korean, english = phrase.english, source = "Phrases")
            }
        }
        if (collected.size < 6) {
            runCatching {
                ShadowingPassagesRepository.getAllPassages().forEach { passage ->
                    if (collected.size >= MAX_DIALOG_EXAMPLES * 2) return@forEach
                    val koSentences = passage.korean.split(SENTENCE_SPLIT_REGEX)
                    val enSentences = passage.english.split(SENTENCE_SPLIT_REGEX)
                    val neSentences = passage.nepali.split(SENTENCE_SPLIT_REGEX)
                    koSentences.forEachIndexed { idx, koSent ->
                        val enSent = enSentences.getOrElse(idx) { "" }
                        val neSent = neSentences.getOrElse(idx) { "" }
                        tryAdd(koSent, nepali = neSent, english = enSent, source = "Reading")
                    }
                }
            }
        }

        return collected
            .sortedWith(
                compareByDescending<DailyLessonExample> { it.nepali.isNotBlank() && it.english.isNotBlank() }
                    .thenByDescending { it.nepali.isNotBlank() }
                    .thenBy { it.korean.length }
            )
            .take(MAX_DIALOG_EXAMPLES)
    }

    private fun collectRichExamplesForGrammar(
        context: Context,
        item: GrammarItem
    ): List<DailyLessonExample> {
        val collected = ArrayList<DailyLessonExample>(MAX_DIALOG_EXAMPLES)
        val seen = HashSet<String>(MAX_DIALOG_EXAMPLES * 2)

        item.examples.forEach { ex ->
            val ko = ex.korean.trim()
            if (ko.isNotBlank() && seen.add(normalizeKey(ko))) {
                collected.add(
                    DailyLessonExample(
                        korean = ko,
                        nepali = ex.nepali.trim(),
                        source = item.koreanWord
                    )
                )
            }
        }

        if (collected.size < 8) {
            val patternNeedles = extractGrammarNeedles(item.koreanWord)
            if (patternNeedles.isNotEmpty()) {
                val otherGrammar = runCatching {
                    GrammarAssetDataLoader.loadAllGrammarData(context)
                }.getOrDefault(emptyList())

                for (other in otherGrammar) {
                    if (collected.size >= MAX_DIALOG_EXAMPLES) break
                    if (other.id == item.id) continue
                    for (ex in other.examples) {
                        if (collected.size >= MAX_DIALOG_EXAMPLES) break
                        val ko = ex.korean.trim()
                        if (ko.isBlank() || ko.length > 95) continue
                        if (patternNeedles.any { needle -> ko.contains(needle) } && seen.add(normalizeKey(ko))) {
                            collected.add(
                                DailyLessonExample(
                                    korean = ko,
                                    nepali = ex.nepali.trim(),
                                    source = other.koreanWord
                                )
                            )
                        }
                    }
                }
            }
        }

        return collected.take(MAX_DIALOG_EXAMPLES)
    }

    private data class WordNeedle(
        val text: String,
        val allowSubstring: Boolean
    )

    private fun extractWordNeedles(koreanWord: String): List<WordNeedle> {
        val cleaned = koreanWord
            .replace(Regex("\\([^)]*\\)"), " ")
            .split('/', ',', '~', '·')
            .map { it.trim() }
            .filter { it.isNotBlank() }

        val needles = ArrayList<WordNeedle>(4)
        for (chunk in cleaned) {
            val base = chunk.replace(NON_HANGUL_REGEX, "")
            if (base.isBlank()) continue
            if (base.length >= 2) {
                needles.add(WordNeedle(base, allowSubstring = true))
            } else {
                needles.add(WordNeedle(base, allowSubstring = false))
            }
            if (base.endsWith("다") && base.length >= 3) {
                val stem = base.removeSuffix("다")
                needles.add(WordNeedle(stem, allowSubstring = stem.length >= 2))
                if (stem.endsWith("하") && stem.length >= 3) {
                    needles.add(WordNeedle("${stem.removeSuffix("하")}해", allowSubstring = true))
                }
            }
        }
        return needles.distinct()
    }

    private fun matchesAnyNeedle(sentence: String, needles: List<WordNeedle>): Boolean {
        val tokens = sentence.split(Regex("\\s+"))
            .map { it.replace(NON_HANGUL_REGEX, "") }
            .filter { it.isNotBlank() }
        return needles.any { needle ->
            if (needle.allowSubstring) {
                sentence.contains(needle.text)
            } else {
                tokens.any { it == needle.text }
            }
        }
    }

    private fun extractGrammarNeedles(koreanPattern: String): List<String> {
        return koreanPattern
            .replace(Regex("[A-Za-z+/()-]"), " ")
            .split('/', ',', '·', ' ')
            .map { it.replace(NON_HANGUL_REGEX, "") }
            .filter { it.length >= 2 }
            .distinct()
    }

    private fun loadWordPool(context: Context): List<BookWord> {
        val seen = HashSet<String>(4096)
        val combined = ArrayList<BookWord>(4096)

        fun addCandidate(koRaw: String, enRaw: String, neRaw: String) {
            val ko = koRaw.trim()
            val en = enRaw.trim()
            val ne = neRaw.trim()
            if (ko.isBlank() || ko.length > 20) return
            if (en.isBlank() && ne.isBlank()) return
            if (seen.add(normalizeKey(ko))) {
                combined.add(BookWord(id = combined.size + 1, korean = ko, english = en, nepali = ne))
            }
        }

        runCatching {
            BookMeaningsDataLoader.loadAllUniqueBookWords(context).forEach { w ->
                addCandidate(w.korean, w.english, w.nepali)
            }
        }
        runCatching {
            VocabularyData.allWords.forEach { w ->
                if (w.categoryId != "emergency_numbers") {
                    addCandidate(w.koreanRaw, w.englishMeaning, w.nepaliMeaning)
                }
            }
        }
        runCatching {
            ExtendedWordsDataLoader.loadEverydayWords(context).forEach { w ->
                addCandidate(w.korean, w.english, w.nepali)
            }
        }
        runCatching {
            ExtendedWordsDataLoader.loadVerbs(context).forEach { v ->
                addCandidate(v.korean, v.english, v.nepali)
            }
        }

        val richPreferred = combined.filter {
            it.english.isNotBlank() && it.nepali.isNotBlank()
        }
        return richPreferred.ifEmpty { combined }
    }

    private fun grammarKey(item: GrammarItem): String =
        "${item.id}:${normalizeKey(item.koreanWord)}"

    private fun normalizeKey(raw: String): String =
        raw.trim().lowercase(Locale.ROOT).replace(Regex("\\s+"), " ")

    internal fun formatWordNotification(
        word: BookWord,
        example: Pair<String, String>?
    ): DailyLessonNotification {
        val en = word.english.ifBlank { "—" }
        val ne = word.nepali.ifBlank { "—" }
        val summary = buildSummary(word.english, word.nepali)
        val bigText = buildString {
            append("English: ").append(en)
            append("\nनेपाली: ").append(ne)
            if (example != null && example.first.isNotBlank()) {
                append("\n\nExample: ").append(example.first)
                if (example.second.isNotBlank()) {
                    append("\n").append(example.second)
                }
            }
        }
        return DailyLessonNotification(
            title = "Word of the Day · ${word.korean}",
            summary = summary,
            bigText = bigText,
            lessonType = DailyLessonNotification.LESSON_TYPE_WORD,
            lessonKey = normalizeKey(word.korean)
        )
    }

    internal fun formatGrammarNotification(item: GrammarItem): DailyLessonNotification {
        val en = item.primaryEnglishMeaning.ifBlank { "—" }
        val ne = item.primaryNepaliMeaning.ifBlank { "—" }
        val summary = buildSummary(item.primaryEnglishMeaning, item.primaryNepaliMeaning)
        val example = item.examples.firstOrNull { it.korean.isNotBlank() }
        val bigText = buildString {
            append("English: ").append(en)
            append("\nनेपाली: ").append(ne)
            if (example != null) {
                append("\n\nExample: ").append(example.korean)
                if (example.nepali.isNotBlank()) {
                    append("\n").append(example.nepali)
                }
            }
        }
        return DailyLessonNotification(
            title = "Grammar of the Day · ${item.koreanWord}",
            summary = summary,
            bigText = bigText,
            lessonType = DailyLessonNotification.LESSON_TYPE_GRAMMAR,
            lessonKey = grammarKey(item)
        )
    }

    private fun buildSummary(en: String, ne: String): String {
        return when {
            en.isNotBlank() && ne.isNotBlank() -> "$en • $ne"
            en.isNotBlank() -> en
            else -> ne
        }
    }

    private fun findExampleContainingWord(
        koreanWord: String,
        grammarItems: List<GrammarItem>
    ): Pair<String, String>? {
        val needle = koreanWord.trim().removeSuffix("다")
        if (needle.length < 2) return null
        for (item in grammarItems) {
            for (ex in item.examples) {
                if (ex.korean.contains(needle) && ex.korean.length <= 72) {
                    return ex.korean to ex.nepali
                }
            }
        }
        return null
    }
}
