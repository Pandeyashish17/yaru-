package com.example.data

import android.content.Context
import com.example.model.GrammarItem
import org.json.JSONArray
import org.json.JSONObject
import java.security.SecureRandom
import java.util.Calendar
import java.util.Locale
import kotlin.random.Random
import kotlin.random.asKotlinRandom

enum class HomeworkCategory(
    val label: String,
    val badge: String,
    val dailyQuota: Int
) {
    VERBS(label = "Verbs", badge = "동사", dailyQuota = 3),
    BASIC_VOCAB(label = "Basic Vocabulary", badge = "어휘", dailyQuota = 4),
    ADVERBS(label = "Adverbs", badge = "부사", dailyQuota = 2),
    CONNECTORS(label = "Connectors", badge = "접속사", dailyQuota = 2),
    VERB_ATTACHMENTS(label = "Verb Attachments", badge = "동사 문법", dailyQuota = 3),
    NOUN_ATTACHMENTS(label = "Noun Attachments", badge = "명사 문법", dailyQuota = 3),
    OTHER_GRAMMAR(label = "Other Grammar", badge = "기타 문법", dailyQuota = 3);

    companion object {
        fun fromName(name: String): HomeworkCategory =
            entries.firstOrNull { it.name == name } ?: BASIC_VOCAB
    }
}

data class HomeworkItem(
    val id: String,
    val category: HomeworkCategory,
    val korean: String,
    val englishMeaning: String,
    val nepaliMeaning: String,
    val explanation: String = "",
    val exampleKorean: String = "",
    val exampleNepali: String = ""
) {
    fun primaryMeaningLabel(): String {
        val ne = nepaliMeaning.trim()
        val en = englishMeaning.trim()
        return when {
            ne.isNotBlank() && en.isNotBlank() -> "$ne · $en"
            ne.isNotBlank() -> ne
            else -> en
        }
    }

    fun compactMeaningLabel(maxLen: Int = 160): String {
        val label = primaryMeaningLabel()
        return if (label.length <= maxLen) label else label.take(maxLen - 1).trimEnd() + "…"
    }
}

data class DailyHomeworkState(
    val dateKey: String,
    val items: List<HomeworkItem>,
    val studiedIds: Set<String>,
    val testCompleted: Boolean,
    val testLastScore: Int,
    val testBestScore: Int
) {
    val totalCount: Int get() = items.size
    val studiedCount: Int get() = items.count { it.id in studiedIds }
    val allStudied: Boolean get() = totalCount > 0 && studiedCount >= totalCount
}

enum class HomeworkQuestionDirection {
    KOREAN_TO_MEANING,
    MEANING_TO_KOREAN
}

data class HomeworkTestQuestion(
    val id: String,
    val item: HomeworkItem,
    val direction: HomeworkQuestionDirection,
    val prompt: String,
    val categoryLabel: String,
    val options: List<String>,
    val correctIndex: Int
)

object DailyHomeworkRepository {

    const val DAILY_ITEM_COUNT = 20

    private const val KEY_DATE = "hw_date_key"
    private const val KEY_ITEMS_JSON = "hw_items_json"
    private const val KEY_STUDIED_IDS = "hw_studied_ids"
    private const val KEY_TEST_COMPLETED = "hw_test_completed"
    private const val KEY_TEST_LAST_SCORE = "hw_test_last_score"
    private const val KEY_TEST_BEST_SCORE = "hw_test_best_score"
    private const val KEY_RECENT_PREFIX = "hw_recent_"

    private val secureRandom by lazy { SecureRandom() }

    @Volatile
    private var cachedPools: Map<HomeworkCategory, List<HomeworkItem>>? = null

    @Volatile
    private var cachedState: DailyHomeworkState? = null

    fun todayDateKey(nowMillis: Long = System.currentTimeMillis()): String {
        val cal = Calendar.getInstance().apply { timeInMillis = nowMillis }
        val year = cal.get(Calendar.YEAR)
        val month = cal.get(Calendar.MONTH) + 1
        val day = cal.get(Calendar.DAY_OF_MONTH)
        return String.format(Locale.US, "%04d-%02d-%02d", year, month, day)
    }

    fun formatDateDisplay(dateKey: String): String {
        val parts = dateKey.split("-")
        if (parts.size != 3) return dateKey
        val monthNum = parts[1].toIntOrNull() ?: return dateKey
        val dayNum = parts[2].toIntOrNull() ?: return dateKey
        val monthNames = listOf(
            "Jan", "Feb", "Mar", "Apr", "May", "Jun",
            "Jul", "Aug", "Sep", "Oct", "Nov", "Dec"
        )
        val monthName = monthNames.getOrNull(monthNum - 1) ?: return dateKey
        return "$monthName $dayNum"
    }

    fun getTodayHomework(
        context: Context,
        nowMillis: Long = System.currentTimeMillis(),
        random: Random = secureRandom.asKotlinRandom()
    ): DailyHomeworkState {
        val appContext = context.applicationContext
        val today = todayDateKey(nowMillis)
        cachedState?.let { hit ->
            if (hit.dateKey == today && hit.items.size == DAILY_ITEM_COUNT) {
                return hit
            }
        }
        val savedDate = StudyProgressStore.getString(appContext, KEY_DATE, "")
        val savedItems = if (savedDate == today) {
            decodeItems(StudyProgressStore.getString(appContext, KEY_ITEMS_JSON, ""))
        } else {
            emptyList()
        }

        if (savedDate == today && savedItems.size == DAILY_ITEM_COUNT) {
            val repairedItems = repairTruncatedGrammarExplanations(appContext, savedItems)
            if (repairedItems !== savedItems) {
                StudyProgressStore.putString(appContext, KEY_ITEMS_JSON, encodeItems(repairedItems))
            }
            return DailyHomeworkState(
                dateKey = today,
                items = repairedItems,
                studiedIds = StudyProgressStore.getStringSet(appContext, KEY_STUDIED_IDS),
                testCompleted = StudyProgressStore.getBoolean(appContext, KEY_TEST_COMPLETED, false),
                testLastScore = StudyProgressStore.getInt(appContext, KEY_TEST_LAST_SCORE, 0),
                testBestScore = StudyProgressStore.getInt(appContext, KEY_TEST_BEST_SCORE, 0)
            ).also { cachedState = it }
        }

        val freshItems = selectFreshDailyItems(appContext, random)
        StudyProgressStore.putString(appContext, KEY_DATE, today)
        StudyProgressStore.putString(appContext, KEY_ITEMS_JSON, encodeItems(freshItems))
        StudyProgressStore.putStringSet(appContext, KEY_STUDIED_IDS, emptySet())
        StudyProgressStore.putBoolean(appContext, KEY_TEST_COMPLETED, false)
        StudyProgressStore.putInt(appContext, KEY_TEST_LAST_SCORE, 0)
        StudyProgressStore.putInt(appContext, KEY_TEST_BEST_SCORE, 0)

        return DailyHomeworkState(
            dateKey = today,
            items = freshItems,
            studiedIds = emptySet(),
            testCompleted = false,
            testLastScore = 0,
            testBestScore = 0
        ).also { cachedState = it }
    }

    private fun repairTruncatedGrammarExplanations(
        appContext: Context,
        items: List<HomeworkItem>
    ): List<HomeworkItem> {
        val hasTruncated = items.any { it.id.startsWith("gram_") && it.explanation.length in 235..241 }
        if (!hasTruncated) return items
        val grammarById = GrammarAssetDataLoader.loadAllGrammarData(appContext)
            .associateBy { "gram_${it.id}" }
        var changed = false
        val fixed = items.map { hw ->
            if (hw.id.startsWith("gram_") && hw.explanation.length in 235..241) {
                val full = grammarById[hw.id]?.primaryNepaliDefinition?.trim()
                if (!full.isNullOrBlank() && full.length > hw.explanation.length) {
                    changed = true
                    hw.copy(explanation = full)
                } else hw
            } else hw
        }
        return if (changed) fixed else items
    }

    fun getHomeHomeworkSummary(
        context: Context,
        nowMillis: Long = System.currentTimeMillis()
    ): DailyHomeworkState = getTodayHomework(context, nowMillis)

    fun setItemStudied(
        context: Context,
        itemId: String,
        studied: Boolean,
        nowMillis: Long = System.currentTimeMillis()
    ): DailyHomeworkState {
        val appContext = context.applicationContext
        val current = getTodayHomework(appContext, nowMillis)
        val updated = if (studied) {
            current.studiedIds + itemId
        } else {
            current.studiedIds - itemId
        }
        StudyProgressStore.putStringSet(appContext, KEY_STUDIED_IDS, updated)
        return current.copy(studiedIds = updated).also { cachedState = it }
    }

    fun markAllStudied(
        context: Context,
        nowMillis: Long = System.currentTimeMillis()
    ): DailyHomeworkState {
        val appContext = context.applicationContext
        val current = getTodayHomework(appContext, nowMillis)
        val allIds = current.items.mapTo(LinkedHashSet(current.items.size)) { it.id }
        StudyProgressStore.putStringSet(appContext, KEY_STUDIED_IDS, allIds)
        return current.copy(studiedIds = allIds).also { cachedState = it }
    }

    fun saveTestResult(
        context: Context,
        score: Int,
        nowMillis: Long = System.currentTimeMillis()
    ): DailyHomeworkState {
        val appContext = context.applicationContext
        val current = getTodayHomework(appContext, nowMillis)
        val clamped = score.coerceIn(0, current.totalCount.coerceAtLeast(DAILY_ITEM_COUNT))
        val best = maxOf(current.testBestScore, clamped)
        StudyProgressStore.putBoolean(appContext, KEY_TEST_COMPLETED, true)
        StudyProgressStore.putInt(appContext, KEY_TEST_LAST_SCORE, clamped)
        StudyProgressStore.putInt(appContext, KEY_TEST_BEST_SCORE, best)
        return current.copy(
            testCompleted = true,
            testLastScore = clamped,
            testBestScore = best
        ).also { cachedState = it }
    }

    fun generateTestQuestions(
        context: Context,
        homeworkItems: List<HomeworkItem>,
        random: Random = secureRandom.asKotlinRandom()
    ): List<HomeworkTestQuestion> {
        if (homeworkItems.isEmpty()) return emptyList()
        val pools = loadCategoryPools(context.applicationContext)
        val allPoolItems = pools.values.flatten()
        val orderedItems = homeworkItems.shuffled(random)

        return orderedItems.mapIndexed { idx, item ->
            val canUseMeaningToKorean = item.korean.length <= 30 && item.primaryMeaningLabel().isNotBlank()
            val direction = if (canUseMeaningToKorean && idx % 2 == 1) {
                HomeworkQuestionDirection.MEANING_TO_KOREAN
            } else {
                HomeworkQuestionDirection.KOREAN_TO_MEANING
            }

            val sameCategoryPool = pools[item.category].orEmpty()
            when (direction) {
                HomeworkQuestionDirection.KOREAN_TO_MEANING -> {
                    val correctText = item.compactMeaningLabel()
                    val distractors = pickDistractorTexts(
                        target = item,
                        sameCategoryPool = sameCategoryPool,
                        fallbackPool = allPoolItems,
                        extractText = { it.compactMeaningLabel() },
                        correctText = correctText,
                        random = random
                    )
                    val combined = (distractors + correctText).shuffled(random)
                    HomeworkTestQuestion(
                        id = "q_${item.id}_$idx",
                        item = item,
                        direction = direction,
                        prompt = item.korean,
                        categoryLabel = "${item.category.label} (${item.category.badge})",
                        options = combined,
                        correctIndex = combined.indexOf(correctText).coerceAtLeast(0)
                    )
                }

                HomeworkQuestionDirection.MEANING_TO_KOREAN -> {
                    val correctText = item.korean
                    val distractors = pickDistractorTexts(
                        target = item,
                        sameCategoryPool = sameCategoryPool,
                        fallbackPool = allPoolItems,
                        extractText = { it.korean },
                        correctText = correctText,
                        random = random
                    )
                    val combined = (distractors + correctText).shuffled(random)
                    HomeworkTestQuestion(
                        id = "q_${item.id}_$idx",
                        item = item,
                        direction = direction,
                        prompt = item.compactMeaningLabel(120),
                        categoryLabel = "${item.category.label} (${item.category.badge})",
                        options = combined,
                        correctIndex = combined.indexOf(correctText).coerceAtLeast(0)
                    )
                }
            }
        }
    }

    private fun pickDistractorTexts(
        target: HomeworkItem,
        sameCategoryPool: List<HomeworkItem>,
        fallbackPool: List<HomeworkItem>,
        extractText: (HomeworkItem) -> String,
        correctText: String,
        random: Random
    ): List<String> {
        val chosen = LinkedHashSet<String>(3)
        val normCorrect = normalizeKey(correctText)

        fun tryAddFrom(pool: List<HomeworkItem>) {
            if (chosen.size >= 3 || pool.isEmpty()) return
            // Sample random probes first for speed on multi-thousand-item pools
            val maxProbes = minOf(pool.size * 2, 160)
            for (attempt in 0 until maxProbes) {
                if (chosen.size >= 3) break
                val candidate = pool[random.nextInt(pool.size)]
                if (candidate.id == target.id) continue
                if (normalizeKey(candidate.korean) == normalizeKey(target.korean)) continue
                val candidateText = extractText(candidate).trim()
                if (candidateText.isBlank()) continue
                val normCand = normalizeKey(candidateText)
                if (normCand == normCorrect) continue
                if (chosen.none { normalizeKey(it) == normCand }) {
                    chosen.add(candidateText)
                }
            }
            if (chosen.size < 3) {
                for (candidate in pool.shuffled(random)) {
                    if (chosen.size >= 3) break
                    if (candidate.id == target.id) continue
                    val candidateText = extractText(candidate).trim()
                    if (candidateText.isBlank()) continue
                    val normCand = normalizeKey(candidateText)
                    if (normCand != normCorrect && chosen.none { normalizeKey(it) == normCand }) {
                        chosen.add(candidateText)
                    }
                }
            }
        }

        tryAddFrom(sameCategoryPool)
        if (chosen.size < 3) {
            tryAddFrom(fallbackPool)
        }
        return chosen.take(3)
    }

    internal fun selectFreshDailyItems(
        context: Context,
        random: Random = secureRandom.asKotlinRandom()
    ): List<HomeworkItem> {
        val pools = loadCategoryPools(context)
        val selected = ArrayList<HomeworkItem>(DAILY_ITEM_COUNT)
        val selectedKoreanKeys = HashSet<String>(DAILY_ITEM_COUNT * 2)

        for (category in HomeworkCategory.entries) {
            val pool = pools[category].orEmpty()
            if (pool.isEmpty()) continue

            val recentKey = "$KEY_RECENT_PREFIX${category.name}"
            val recentIds = StudyProgressStore.getStringSet(context, recentKey).toMutableSet()
            val quota = category.dailyQuota

            val unvisited = pool.filter {
                it.id !in recentIds && normalizeKey(it.korean) !in selectedKoreanKeys
            }.shuffled(random)

            val pickedForCategory = ArrayList<HomeworkItem>(quota)
            for (candidate in unvisited) {
                if (pickedForCategory.size >= quota) break
                val normKo = normalizeKey(candidate.korean)
                if (selectedKoreanKeys.add(normKo)) {
                    pickedForCategory.add(candidate)
                }
            }

            if (pickedForCategory.size < quota) {
                // Pool exhausted: reset recent history for this category while keeping today's items
                recentIds.clear()
                val alreadyPickedIds = pickedForCategory.mapTo(HashSet()) { it.id }
                val remainder = pool.filter {
                    it.id !in alreadyPickedIds && normalizeKey(it.korean) !in selectedKoreanKeys
                }.shuffled(random)
                for (candidate in remainder) {
                    if (pickedForCategory.size >= quota) break
                    val normKo = normalizeKey(candidate.korean)
                    if (selectedKoreanKeys.add(normKo)) {
                        pickedForCategory.add(candidate)
                    }
                }
            }

            pickedForCategory.forEach { recentIds.add(it.id) }
            StudyProgressStore.putStringSet(context, recentKey, recentIds)
            selected.addAll(pickedForCategory)
        }

        // Safety top-up if any pool were ever unexpectedly short
        if (selected.size < DAILY_ITEM_COUNT) {
            val allRemaining = pools.values.flatten()
                .filter { normalizeKey(it.korean) !in selectedKoreanKeys }
                .shuffled(random)
            for (candidate in allRemaining) {
                if (selected.size >= DAILY_ITEM_COUNT) break
                if (selectedKoreanKeys.add(normalizeKey(candidate.korean))) {
                    selected.add(candidate)
                }
            }
        }

        return selected.take(DAILY_ITEM_COUNT).shuffled(random)
    }

    internal fun loadCategoryPools(context: Context): Map<HomeworkCategory, List<HomeworkItem>> {
        cachedPools?.let { return it }
        synchronized(this) {
            cachedPools?.let { return it }
            val appContext = context.applicationContext
            val built = buildCategoryPools(appContext)
            cachedPools = built
            return built
        }
    }

    private fun buildCategoryPools(context: Context): Map<HomeworkCategory, List<HomeworkItem>> {
        val grammarItems = runCatching {
            GrammarAssetDataLoader.loadAllGrammarData(context)
        }.getOrDefault(emptyList())

        val exampleLookup = buildWordExampleLookup(grammarItems)

        // 1. Verbs
        val verbsPool = ArrayList<HomeworkItem>(1400)
        val seenVerbs = HashSet<String>()
        runCatching {
            ExtendedWordsDataLoader.loadVerbs(context).forEachIndexed { idx, v ->
                val ko = v.korean.trim()
                val en = v.english.trim()
                val ne = v.nepali.trim()
                if (ko.isNotBlank() && (en.isNotBlank() || ne.isNotBlank()) && seenVerbs.add(normalizeKey(ko))) {
                    val ex = findExample(ko, exampleLookup)
                    verbsPool.add(
                        HomeworkItem(
                            id = "verb_${idx}_${ko}",
                            category = HomeworkCategory.VERBS,
                            korean = ko,
                            englishMeaning = en,
                            nepaliMeaning = ne,
                            exampleKorean = ex?.first.orEmpty(),
                            exampleNepali = ex?.second.orEmpty()
                        )
                    )
                }
            }
        }

        // 2. Basic Vocabulary (VocabularyData + EverydayWords + BookMeanings + BasicMeanings)
        val vocabPool = ArrayList<HomeworkItem>(3600)
        val seenVocab = HashSet<String>()

        fun addVocab(id: String, koRaw: String, enRaw: String, neRaw: String, note: String = "") {
            val ko = koRaw.trim()
            val en = enRaw.trim()
            val ne = neRaw.trim()
            if (ko.isBlank() || ko.length > 30) return
            if (en.isBlank() && ne.isBlank()) return
            if (!seenVocab.add(normalizeKey(ko))) return
            val ex = findExample(ko, exampleLookup)
            vocabPool.add(
                HomeworkItem(
                    id = id,
                    category = HomeworkCategory.BASIC_VOCAB,
                    korean = ko,
                    englishMeaning = en,
                    nepaliMeaning = ne,
                    explanation = note.trim(),
                    exampleKorean = ex?.first.orEmpty(),
                    exampleNepali = ex?.second.orEmpty()
                )
            )
        }

        runCatching {
            VocabularyData.allWords.forEach { w ->
                if (w.categoryId != "emergency_numbers") {
                    addVocab("vocab_std_${w.id}", w.koreanRaw, w.englishMeaning, w.nepaliMeaning, w.notes)
                }
            }
        }
        runCatching {
            ExtendedWordsDataLoader.loadEverydayWords(context).forEach { w ->
                addVocab("vocab_day_${w.id}", w.korean, w.english, w.nepali)
            }
        }
        runCatching {
            BookMeaningsDataLoader.loadAllUniqueBookWords(context).forEachIndexed { idx, w ->
                addVocab("vocab_book_${idx}_${w.korean}", w.korean, w.english, w.nepali)
            }
        }
        runCatching {
            BasicMeaningsData.days.forEachIndexed { idx, (ko, en, ne) ->
                addVocab("vocab_bm_day_$idx", ko, en, ne)
            }
            BasicMeaningsData.dayWords.forEachIndexed { idx, (ko, en, ne) ->
                addVocab("vocab_bm_dw_$idx", ko, en, ne)
            }
            BasicMeaningsData.timeTerms.forEachIndexed { idx, (ko, en, ne) ->
                if (!ko.contains("=")) {
                    addVocab("vocab_bm_tt_$idx", ko, en, ne)
                }
            }
        }

        // 3. Adverbs
        val adverbsPool = ArrayList<HomeworkItem>(128)
        runCatching {
            WordStudyLoader.loadAdverbs(context).forEach { entry ->
                val ko = entry.korean.trim()
                val ne = entry.nepaliMeaning.trim()
                if (ko.isNotBlank() && ne.isNotBlank()) {
                    val ex = entry.examples.firstOrNull()
                    adverbsPool.add(
                        HomeworkItem(
                            id = "adv_${entry.id.ifBlank { ko }}",
                            category = HomeworkCategory.ADVERBS,
                            korean = ko,
                            englishMeaning = "",
                            nepaliMeaning = ne,
                            explanation = entry.explanationNepali.trim(),
                            exampleKorean = ex?.korean.orEmpty(),
                            exampleNepali = ex?.nepali.orEmpty()
                        )
                    )
                }
            }
        }

        // 4. Connectors
        val connectorsPool = ArrayList<HomeworkItem>(128)
        runCatching {
            WordStudyLoader.loadConnectors(context).forEach { entry ->
                val ko = entry.korean.trim()
                val ne = entry.nepaliMeaning.trim()
                if (ko.isNotBlank() && ne.isNotBlank()) {
                    val ex = entry.examples.firstOrNull()
                    connectorsPool.add(
                        HomeworkItem(
                            id = "conn_${entry.id.ifBlank { ko }}",
                            category = HomeworkCategory.CONNECTORS,
                            korean = ko,
                            englishMeaning = "",
                            nepaliMeaning = ne,
                            explanation = entry.explanationNepali.trim(),
                            exampleKorean = ex?.korean.orEmpty(),
                            exampleNepali = ex?.nepali.orEmpty()
                        )
                    )
                }
            }
        }

        // 5 & 6. Verb Attachments & Noun Attachments
        val verbAttachmentsPool = ArrayList<HomeworkItem>(260)
        val nounAttachmentsPool = ArrayList<HomeworkItem>(160)
        for (item in grammarItems) {
            val ko = item.koreanWord.trim()
            val en = item.primaryEnglishMeaning.trim()
            val ne = item.primaryNepaliMeaning.trim()
            if (ko.isBlank() || (en.isBlank() && ne.isBlank())) continue
            val ex = item.examples.firstOrNull { it.korean.isNotBlank() }
            val isNoun = item.category.contains("Noun", ignoreCase = true)
            val hwCat = if (isNoun) HomeworkCategory.NOUN_ATTACHMENTS else HomeworkCategory.VERB_ATTACHMENTS
            val hw = HomeworkItem(
                id = "gram_${item.id}",
                category = hwCat,
                korean = ko,
                englishMeaning = en,
                nepaliMeaning = ne,
                explanation = item.primaryNepaliDefinition.trim(),
                exampleKorean = ex?.korean.orEmpty(),
                exampleNepali = ex?.nepali.orEmpty()
            )
            if (isNoun) {
                nounAttachmentsPool.add(hw)
            } else {
                verbAttachmentsPool.add(hw)
            }
        }

        // 7. Other Grammar Points (Passive/Causative, Irregular Verbs, Noun-Modifying, Speech Levels,
        //    Spoken Fillers, Particles, Tenses, Negation, Auxiliaries, Nuance Endings, Confusing Grammar,
        //    Honorifics, Indirect Speech)
        val otherGrammarPool = buildOtherGrammarPool(context)

        return mapOf(
            HomeworkCategory.VERBS to verbsPool,
            HomeworkCategory.BASIC_VOCAB to vocabPool,
            HomeworkCategory.ADVERBS to adverbsPool,
            HomeworkCategory.CONNECTORS to connectorsPool,
            HomeworkCategory.VERB_ATTACHMENTS to verbAttachmentsPool,
            HomeworkCategory.NOUN_ATTACHMENTS to nounAttachmentsPool,
            HomeworkCategory.OTHER_GRAMMAR to otherGrammarPool
        )
    }

    private fun buildOtherGrammarPool(context: Context): List<HomeworkItem> {
        val list = ArrayList<HomeworkItem>(512)
        val seenKeys = HashSet<String>()

        fun addOther(
            id: String,
            korean: String,
            english: String,
            nepali: String,
            explanation: String = "",
            exKo: String = "",
            exNe: String = ""
        ) {
            val ko = korean.trim()
            val en = english.trim()
            val ne = nepali.trim()
            if (ko.isBlank() || (en.isBlank() && ne.isBlank())) return
            if (!seenKeys.add(normalizeKey(ko))) return
            list.add(
                HomeworkItem(
                    id = id,
                    category = HomeworkCategory.OTHER_GRAMMAR,
                    korean = ko,
                    englishMeaning = en,
                    nepaliMeaning = ne,
                    explanation = explanation.trim().take(260),
                    exampleKorean = exKo.trim(),
                    exampleNepali = exNe.trim()
                )
            )
        }

        // Passive & Causative
        runCatching {
            PassiveCausativeGuideLoader.loadItems(context).forEach { item ->
                val ex = item.examples.firstOrNull()
                val titleKo = if (item.baseVerb.isNotBlank() && item.derivedVerb.isNotBlank()) {
                    "${item.baseVerb} → ${item.derivedVerb}"
                } else {
                    item.displayTitle
                }
                addOther(
                    id = "other_pc_${item.id}",
                    korean = titleKo,
                    english = item.derivedEnglish.ifBlank { item.baseEnglish },
                    nepali = item.derivedNepali.ifBlank { item.baseNepali },
                    explanation = "${item.type}: ${item.baseVerb} (${item.baseNepali}) → ${item.derivedVerb} (${item.derivedNepali})",
                    exKo = ex?.korean.orEmpty(),
                    exNe = ex?.nepali.orEmpty()
                )
            }
        }

        // Irregular Verbs
        runCatching {
            IrregularVerbsData.CATEGORIES.forEach { cat ->
                cat.verbs.forEachIndexed { idx, v ->
                    addOther(
                        id = "other_irr_${cat.id}_$idx",
                        korean = "${v.base} → ${v.informal}",
                        english = cat.koreanTitle,
                        nepali = "${v.meaning} (${cat.nepaliTitle})",
                        explanation = cat.summaryRule,
                        exKo = "औपचारिक: ${v.formal} · भूत: ${v.past} · भविष्य: ${v.future}",
                        exNe = v.meaning
                    )
                }
            }
        }

        // Noun-Modifying Forms
        runCatching {
            OthersContentLoader.loadNounModifying(context).forEach { pat ->
                val firstEx = pat.examples.firstOrNull()
                val sampleTransform = pat.transforms.firstOrNull()
                val koreanTitle = pat.title.ifBlank { sampleTransform?.modified.orEmpty() }
                addOther(
                    id = "other_nm_${pat.id}",
                    korean = koreanTitle,
                    english = pat.subtitle,
                    nepali = sampleTransform?.nepali?.ifBlank { pat.ruleNepali.take(80) } ?: pat.ruleNepali.take(80),
                    explanation = pat.ruleNepali,
                    exKo = firstEx?.korean.orEmpty(),
                    exNe = firstEx?.nepali.orEmpty()
                )
            }
        }

        // Speech Levels
        runCatching {
            OthersContentLoader.loadSpeechLevels(context).forEach { sec ->
                sec.items.forEachIndexed { idx, item ->
                    val ex = item.examples.firstOrNull()
                    addOther(
                        id = "other_sl_${sec.id}_$idx",
                        korean = item.form.ifBlank { item.label },
                        english = item.situation,
                        nepali = item.nepali,
                        explanation = "${sec.title}: ${sec.ruleNepali}",
                        exKo = item.exampleKorean.ifBlank { ex?.korean.orEmpty() },
                        exNe = item.exampleNepali.ifBlank { ex?.nepali.orEmpty() }
                    )
                }
            }
        }

        // Spoken Fillers & Natural Endings
        runCatching {
            SpokenFillersGuideLoader.loadItems(context).forEach { item ->
                val firstLine = item.conversations.firstOrNull()?.lines?.firstOrNull()
                addOther(
                    id = "other_sf_${item.id}",
                    korean = item.expression,
                    english = item.english,
                    nepali = item.nepali,
                    explanation = item.usageOrNote.orEmpty(),
                    exKo = firstLine?.korean.orEmpty(),
                    exNe = firstLine?.meaning.orEmpty()
                )
            }
        }

        // Guide-based Grammar Points (Particles, Tense, Negation, Auxiliaries, Nuance, Confusing, Honorifics, Indirect Speech)
        val guides: List<Pair<String, () -> TenseGuide>> = listOf(
            "particles" to { ParticlesGuideLoader.loadGuide(context) },
            "tense" to { TenseDataLoader.loadGuide(context) },
            "negation" to { NegationGuideLoader.loadGuide(context) },
            "aux" to { AuxiliaryVerbsGuideLoader.loadGuide(context) },
            "nuance" to { NuanceEndingsGuideLoader.loadGuide(context) },
            "confusing" to { ConfusingGrammarLoader.loadGuide(context) },
            "honorifics" to { HonorificsGuideLoader.loadGuide(context) },
            "indirect" to { IndirectSpeechGuideLoader.loadGuide(context) }
        )

        guides.forEach { (tag, loader) ->
            runCatching {
                val guide = loader()
                guide.chapters.forEach { chapter ->
                    val examples = chapter.blocks.filterIsInstance<TenseBlock.ExampleBlock>()
                        .filter { it.korean.isNotBlank() && !it.nepaliMeaning.isNullOrBlank() }
                    val noteText = chapter.blocks.filterIsInstance<TenseBlock.NoteBlock>()
                        .firstOrNull()?.body
                        ?: chapter.blocks.filterIsInstance<TenseBlock.ParagraphBlock>()
                            .firstOrNull()?.text.orEmpty()

                    val chapterKo = extractKoreanFromChapterTitle(chapter.title)
                    val firstEx = examples.firstOrNull()
                    if (chapterKo.isNotBlank() && (firstEx != null || noteText.isNotBlank())) {
                        val nepaliTitlePart = stripKoreanFromTitle(chapter.title).ifBlank {
                            firstEx?.nepaliMeaning.orEmpty()
                        }
                        addOther(
                            id = "other_${tag}_ch_${chapter.index}",
                            korean = chapterKo,
                            english = guide.title.substringBefore("(").trim(),
                            nepali = nepaliTitlePart,
                            explanation = noteText.ifBlank { chapter.preview },
                            exKo = firstEx?.korean.orEmpty(),
                            exNe = firstEx?.nepaliMeaning.orEmpty()
                        )
                    }
                }
            }
        }

        return list
    }

    private fun extractKoreanFromChapterTitle(title: String): String {
        val cleaned = title.trim()
        // If title contains Hangul, pull concise Hangul expression/heading
        if (!TenseDataLoader.containsHangul(cleaned)) return ""
        return cleaned.take(44).trim()
    }

    private fun stripKoreanFromTitle(title: String): String {
        val withoutHangul = title.replace(Regex("[\\uAC00-\\uD7A3\\u3131-\\u318E]+"), " ")
            .replace(Regex("[()\\[\\]·:/]+"), " ")
            .replace(Regex("\\s+"), " ")
            .trim()
        return withoutHangul
    }

    private fun buildWordExampleLookup(
        grammarItems: List<GrammarItem>
    ): Map<String, Pair<String, String>> {
        val map = HashMap<String, Pair<String, String>>(1024)
        for (item in grammarItems) {
            for (ex in item.examples) {
                if (ex.korean.isBlank() || ex.nepali.isBlank() || ex.korean.length > 72) continue
                val tokens = ex.korean.split(' ')
                for (tok in tokens) {
                    val clean = tok.replace(Regex("[^가-힣]"), "")
                    if (clean.length >= 2 && !map.containsKey(clean)) {
                        map[clean] = ex.korean to ex.nepali
                    }
                }
            }
        }
        return map
    }

    private fun findExample(
        korean: String,
        lookup: Map<String, Pair<String, String>>
    ): Pair<String, String>? {
        val base = korean.split('/').firstOrNull()?.trim().orEmpty()
        if (base.isBlank()) return null
        lookup[base]?.let { return it }
        val stem = base.removeSuffix("다")
        if (stem.length >= 2) {
            lookup[stem]?.let { return it }
        }
        return null
    }

    private fun normalizeKey(raw: String): String =
        raw.trim().lowercase(Locale.ROOT).replace(Regex("\\s+"), " ")

    private fun encodeItems(items: List<HomeworkItem>): String {
        val arr = JSONArray()
        for (item in items) {
            arr.put(
                JSONObject().apply {
                    put("id", item.id)
                    put("cat", item.category.name)
                    put("ko", item.korean)
                    put("en", item.englishMeaning)
                    put("ne", item.nepaliMeaning)
                    put("ex", item.explanation)
                    put("exKo", item.exampleKorean)
                    put("exNe", item.exampleNepali)
                }
            )
        }
        return arr.toString()
    }

    private fun decodeItems(raw: String): List<HomeworkItem> {
        if (raw.isBlank()) return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            buildList(arr.length()) {
                for (i in 0 until arr.length()) {
                    val obj = arr.optJSONObject(i) ?: continue
                    val id = obj.optString("id", "").trim()
                    val ko = obj.optString("ko", "").trim()
                    if (id.isBlank() || ko.isBlank()) continue
                    add(
                        HomeworkItem(
                            id = id,
                            category = HomeworkCategory.fromName(obj.optString("cat")),
                            korean = ko,
                            englishMeaning = obj.optString("en", ""),
                            nepaliMeaning = obj.optString("ne", ""),
                            explanation = obj.optString("ex", ""),
                            exampleKorean = obj.optString("exKo", ""),
                            exampleNepali = obj.optString("exNe", "")
                        )
                    )
                }
            }
        }.getOrDefault(emptyList())
    }
}
