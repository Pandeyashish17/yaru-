package com.example.data

import android.content.Context
import com.example.data.local.GrammarDao
import com.example.data.local.GrammarEntity
import com.example.data.local.QuizHistoryEntity
import com.example.data.local.VocabularyBookmarkEntity
import com.example.model.GrammarItem
import com.example.model.QuizQuestion
import com.example.model.QuizSummary
import com.example.model.QuizType
import com.example.model.VocabularyWord
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.random.Random

class GrammarRepository(
    private val context: Context,
    private val grammarDao: GrammarDao
) {
    private val _rawItems = MutableStateFlow<List<GrammarItem>>(emptyList())
    private val _isGrammarLoaded = MutableStateFlow(false)
    val isGrammarLoaded: kotlinx.coroutines.flow.StateFlow<Boolean> = _isGrammarLoaded.asStateFlow()
    private val _isGrammarLoading = MutableStateFlow(false)
    val isGrammarLoading: kotlinx.coroutines.flow.StateFlow<Boolean> = _isGrammarLoading.asStateFlow()
    private val loadLock = Any()

    val bookmarkedGrammarCount: Flow<Int> = grammarDao.getBookmarkedGrammarCount()
    val bookmarkedWordCount: Flow<Int> = grammarDao.getBookmarkedWordCount()

    suspend fun ensureGrammarLoaded() {
        if (_isGrammarLoaded.value) return
        val shouldStart = synchronized(loadLock) {
            if (_isGrammarLoaded.value || _isGrammarLoading.value) {
                false
            } else {
                _isGrammarLoading.value = true
                true
            }
        }
        if (!shouldStart) return
        withContext(Dispatchers.IO) {
            try {
                val loaded = GrammarAssetDataLoader.loadAllGrammarData(context)
                _rawItems.value = loaded
                _isGrammarLoaded.value = true
            } finally {
                _isGrammarLoading.value = false
            }
        }
    }

    val allGrammarItems: Flow<List<GrammarItem>> = combine(
        _rawItems,
        grammarDao.getAllProgress()
    ) { items, progressEntities ->
        if (items.isEmpty()) return@combine emptyList()
        if (progressEntities.isEmpty()) return@combine items
        val progressMap = progressEntities.associateBy { it.id }
        items.map { item ->
            val prog = progressMap[item.id]
            if (prog != null) {
                item.copy(
                    isKnown = prog.isKnown,
                    isLearning = prog.isLearning,
                    isBookmarked = prog.isBookmarked,
                    timesReviewed = prog.timesReviewed,
                    lastReviewedAt = prog.lastReviewedAt
                )
            } else {
                item
            }
        }
    }.flowOn(Dispatchers.Default)

    val wordBookmarkTimestamps: Flow<Map<String, Long>> = grammarDao.getAllWordBookmarks().map { rows ->
        if (rows.isEmpty()) emptyMap()
        else rows.associate { it.wordId to it.bookmarkedAt }
    }.flowOn(Dispatchers.Default)

    val allVocabularyWords: Flow<List<VocabularyWord>> = grammarDao.getAllBookmarkedWordIds().map { bookmarkedIds ->
        if (bookmarkedIds.isEmpty()) return@map VocabularyData.allWords
        val bookmarkSet = bookmarkedIds.toSet()
        VocabularyData.allWords.map { word ->
            val bookmarked = bookmarkSet.contains(word.id)
            if (word.isBookmarked == bookmarked) word else word.copy(isBookmarked = bookmarked)
        }
    }.flowOn(Dispatchers.Default)

    suspend fun toggleWordBookmark(wordId: String, currentBookmarked: Boolean) {
        if (currentBookmarked) {
            grammarDao.deleteWordBookmark(wordId)
        } else {
            grammarDao.insertWordBookmark(VocabularyBookmarkEntity(wordId = wordId))
        }
    }

    suspend fun updateKnownStatus(itemId: String, isKnown: Boolean, isLearning: Boolean) {
        val timestamp = System.currentTimeMillis()
        val existing = grammarDao.getProgressById(itemId)
        if (existing == null) {
            grammarDao.upsertProgress(
                GrammarEntity(
                    id = itemId,
                    isKnown = isKnown,
                    isLearning = isLearning,
                    timesReviewed = 1,
                    lastReviewedAt = timestamp
                )
            )
        } else {
            grammarDao.updateKnownStatus(itemId, isKnown, isLearning, timestamp)
        }
    }

    suspend fun toggleBookmark(itemId: String, currentBookmarked: Boolean) {
        val existing = grammarDao.getProgressById(itemId)
        val newStatus = !currentBookmarked
        if (newStatus) {
            SmartSortStore.recordGrammarBookmarkTime(context, itemId)
        } else {
            SmartSortStore.removeGrammarBookmarkTime(context, itemId)
        }
        if (existing == null) {
            grammarDao.upsertProgress(
                GrammarEntity(
                    id = itemId,
                    isBookmarked = newStatus
                )
            )
        } else {
            grammarDao.updateBookmarkStatus(itemId, newStatus)
        }
    }

    suspend fun generateQuiz(
        allItems: List<GrammarItem>,
        categoryFilter: String = "All",
        questionCount: Int = 10
    ): List<QuizQuestion> = withContext(Dispatchers.Default) {
        val candidatePool = if (categoryFilter == "All") {
            allItems
        } else {
            allItems.filter { it.category == categoryFilter || it.topic == categoryFilter }
        }.ifEmpty { allItems }

        if (candidatePool.isEmpty()) return@withContext emptyList()

        val selectedTargets = candidatePool.shuffled().take(questionCount)
        val questions = mutableListOf<QuizQuestion>()

        selectedTargets.forEachIndexed { index, target ->
            val type = when (Random.nextInt(3)) {
                0 -> QuizType.KOREAN_TO_MEANING
                1 -> QuizType.MEANING_TO_KOREAN
                else -> if (target.examples.isNotEmpty()) QuizType.FILL_IN_BLANK else QuizType.KOREAN_TO_MEANING
            }

            val question = createQuestionForItem(target, type, allItems, "q_$index")
            if (question != null) {
                questions.add(question)
            }
        }

        questions
    }

    private fun createQuestionForItem(
        target: GrammarItem,
        type: QuizType,
        allItems: List<GrammarItem>,
        qId: String
    ): QuizQuestion? {
        val correctAnswerString: String
        val promptText: String
        var subPromptText: String? = null

        when (type) {
            QuizType.KOREAN_TO_MEANING -> {
                promptText = target.koreanWord
                subPromptText = "यसको सही अर्थ रोज्नुहोस् (Select correct meaning)"
                correctAnswerString = target.primaryNepaliMeaning.ifEmpty { target.primaryEnglishMeaning }
            }
            QuizType.MEANING_TO_KOREAN -> {
                promptText = target.primaryNepaliMeaning.ifEmpty { target.primaryEnglishMeaning }
                subPromptText = "यस अर्थसँग मिल्ने कोरियाली व्याकरण रोज्नुहोस्"
                correctAnswerString = target.koreanWord
            }
            QuizType.FILL_IN_BLANK -> {
                val example = target.examples.randomOrNull() ?: return createQuestionForItem(target, QuizType.KOREAN_TO_MEANING, allItems, qId)
                val kr = example.korean
                val patternRaw = target.koreanWord.replace(Regex("[N+V\\s]"), "")
                val blankedKr = if (patternRaw.length > 1 && kr.contains(patternRaw)) {
                    kr.replace(patternRaw, " [ ___ ] ")
                } else {
                    "$kr ( [ ___ ] )"
                }
                promptText = blankedKr
                subPromptText = example.nepali
                correctAnswerString = target.koreanWord
            }
        }

        if (correctAnswerString.isBlank()) return null

        // Build plausible distractors:
        // Prioritize synonyms, antonyms, or items in same topic
        val distractorCandidates = mutableListOf<String>()

        if (type == QuizType.MEANING_TO_KOREAN || type == QuizType.FILL_IN_BLANK) {
            // Distractors should be Korean words/patterns
            distractorCandidates.addAll(target.synonyms)
            distractorCandidates.addAll(target.antonyms)

            val sameTopicOrCategory = allItems.filter {
                it.id != target.id && (it.topic == target.topic || it.category == target.category)
            }.map { it.koreanWord }

            distractorCandidates.addAll(sameTopicOrCategory)
            distractorCandidates.addAll(allItems.filter { it.id != target.id }.map { it.koreanWord })
        } else {
            // Distractors should be Nepali/English meanings
            val sameTopicOrCategoryMeanings = allItems.filter {
                it.id != target.id && (it.topic == target.topic || it.category == target.category)
            }.map { it.primaryNepaliMeaning.ifEmpty { it.primaryEnglishMeaning } }

            distractorCandidates.addAll(sameTopicOrCategoryMeanings)
            distractorCandidates.addAll(allItems.filter { it.id != target.id }.map { it.primaryNepaliMeaning.ifEmpty { it.primaryEnglishMeaning } })
        }

        val uniqueDistractors = distractorCandidates
            .map { it.trim() }
            .filter { it.isNotEmpty() && it != correctAnswerString }
            .distinct()
            .shuffled()
            .take(3)

        if (uniqueDistractors.size < 3) return null

        val options = (uniqueDistractors + correctAnswerString).shuffled()
        val correctIndex = options.indexOf(correctAnswerString)

        return QuizQuestion(
            id = qId,
            type = type,
            targetItem = target,
            promptText = promptText,
            subPromptText = subPromptText,
            options = options,
            correctAnswerIndex = correctIndex
        )
    }

    suspend fun saveQuizResult(summary: QuizSummary, categoryFilter: String) {
        grammarDao.insertQuizHistory(
            QuizHistoryEntity(
                timestamp = summary.timestamp,
                totalQuestions = summary.totalQuestions,
                correctCount = summary.correctCount,
                categoryFilter = categoryFilter
            )
        )

        // Increment miss stats for incorrect questions
        summary.questions.forEach { q ->
            if (!q.isCorrect) {
                grammarDao.incrementQuizMiss(q.targetItem.id)
            }
        }
    }

    fun getQuizHistory(): Flow<List<QuizHistoryEntity>> = grammarDao.getQuizHistory()

    suspend fun resetAllProgress() {
        grammarDao.clearAllProgress()
    }
}
