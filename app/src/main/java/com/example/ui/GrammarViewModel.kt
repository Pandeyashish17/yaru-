package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.GrammarRepository
import com.example.data.local.GrammarDatabase
import com.example.data.local.QuizHistoryEntity
import com.example.model.FilterStatus
import com.example.model.GrammarItem
import com.example.model.QuizQuestion
import com.example.model.QuizSummary
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class GrammarViewModel(application: Application) : AndroidViewModel(application) {

    private val db = GrammarDatabase.getDatabase(application)
    val repository = GrammarRepository(application, db.grammarDao())

    val allItems: StateFlow<List<GrammarItem>> = repository.allGrammarItems
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val quizHistory: StateFlow<List<QuizHistoryEntity>> = repository.getQuizHistory()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val searchQuery = MutableStateFlow("")
    val selectedCategory = MutableStateFlow("All")
    val selectedTopic = MutableStateFlow("All")
    val selectedStatusFilter = MutableStateFlow(FilterStatus.ALL)

    val filteredItems: StateFlow<List<GrammarItem>> = combine(
        allItems,
        searchQuery,
        selectedCategory,
        selectedTopic,
        selectedStatusFilter
    ) { items, query, category, topic, status ->
        items.filter { item ->
            val matchesCategory = (category == "All" || item.category == category)
            val matchesTopic = (topic == "All" || item.topic == topic)

            val matchesStatus = when (status) {
                FilterStatus.ALL -> true
                FilterStatus.KNOWN -> item.isKnown
                FilterStatus.LEARNING -> item.isLearning
                FilterStatus.UNREVIEWED -> !item.isKnown && !item.isLearning
                FilterStatus.BOOKMARKED -> item.isBookmarked
            }

            val q = query.trim().lowercase()
            val matchesQuery = q.isEmpty() ||
                    item.koreanWord.lowercase().contains(q) ||
                    item.category.lowercase().contains(q) ||
                    item.topic.lowercase().contains(q) ||
                    item.explanation.lowercase().contains(q) ||
                    item.primaryNepaliMeaning.lowercase().contains(q) ||
                    item.primaryEnglishMeaning.lowercase().contains(q) ||
                    item.primaryNepaliDefinition.lowercase().contains(q) ||
                    item.synonyms.any { it.lowercase().contains(q) } ||
                    item.antonyms.any { it.lowercase().contains(q) } ||
                    item.allRelatedWords.any { it.lowercase().contains(q) } ||
                    item.meanings.any { m ->
                        m.englishMeaning.lowercase().contains(q) ||
                        m.nepaliMeaning.lowercase().contains(q) ||
                        m.nepaliDefinition.lowercase().contains(q) ||
                        m.relatedWords.any { rw -> rw.lowercase().contains(q) }
                    } ||
                    item.examples.any { ex ->
                        ex.korean.lowercase().contains(q) ||
                        ex.nepali.lowercase().contains(q)
                    }

            matchesCategory && matchesTopic && matchesStatus && matchesQuery
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    // Detail view selection
    private val selectedDetailItemId = MutableStateFlow<String?>(null)

    val selectedDetailItem: StateFlow<GrammarItem?> = combine(
        allItems,
        selectedDetailItemId
    ) { items, id ->
        if (id == null) null else items.firstOrNull { it.id == id }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = null
    )

    fun selectItemForDetail(item: GrammarItem?) {
        selectedDetailItemId.value = item?.id
    }

    fun findAndSelectByWord(wordOrPattern: String) {
        val q = wordOrPattern.trim().lowercase()
        val found = allItems.value.firstOrNull { item ->
            item.koreanWord.lowercase() == q ||
                    item.koreanWord.lowercase().contains(q) ||
                    item.synonyms.any { it.lowercase().contains(q) } ||
                    item.antonyms.any { it.lowercase().contains(q) } ||
                    item.allRelatedWords.any { it.lowercase().contains(q) } ||
                    item.meanings.any { m ->
                        m.englishMeaning.lowercase().contains(q) ||
                        m.nepaliMeaning.lowercase().contains(q) ||
                        m.nepaliDefinition.lowercase().contains(q)
                    } ||
                    item.examples.any { ex ->
                        ex.korean.lowercase().contains(q) ||
                        ex.nepali.lowercase().contains(q)
                    }
        }
        if (found != null) {
            selectedDetailItemId.value = found.id
        }
    }

    // Toggle Known / Learning / Bookmark / Unmark (None)
    fun markAsKnown(item: GrammarItem) {
        viewModelScope.launch {
            val newKnown = !item.isKnown
            val newLearning = if (newKnown) false else item.isLearning
            repository.updateKnownStatus(item.id, isKnown = newKnown, isLearning = newLearning)
        }
    }

    fun markAsStillLearning(item: GrammarItem) {
        viewModelScope.launch {
            val newLearning = !item.isLearning
            val newKnown = if (newLearning) false else item.isKnown
            repository.updateKnownStatus(item.id, isKnown = newKnown, isLearning = newLearning)
        }
    }

    fun markAsNone(item: GrammarItem) {
        viewModelScope.launch {
            repository.updateKnownStatus(item.id, isKnown = false, isLearning = false)
        }
    }

    fun toggleBookmark(item: GrammarItem) {
        viewModelScope.launch {
            repository.toggleBookmark(item.id, item.isBookmarked)
        }
    }

    // Flashcard State
    val flashcardDeck = MutableStateFlow<List<GrammarItem>>(emptyList())
    val currentFlashcardIndex = MutableStateFlow(0)
    val isFlashcardFlipped = MutableStateFlow(false)

    fun initFlashcards(sourceItems: List<GrammarItem>? = null) {
        val list = sourceItems ?: filteredItems.value.ifEmpty { allItems.value }
        flashcardDeck.value = list.shuffled()
        currentFlashcardIndex.value = 0
        isFlashcardFlipped.value = false
    }

    fun flipFlashcard() {
        isFlashcardFlipped.value = !isFlashcardFlipped.value
    }

    fun nextFlashcard(markedAsKnown: Boolean? = null) {
        val deck = flashcardDeck.value
        val currentIndex = currentFlashcardIndex.value
        if (deck.isNotEmpty() && currentIndex < deck.size) {
            val currentItem = deck[currentIndex]
            if (markedAsKnown == true) {
                markAsKnown(currentItem)
            } else if (markedAsKnown == false) {
                markAsStillLearning(currentItem)
            }
        }

        if (currentIndex + 1 < deck.size) {
            currentFlashcardIndex.value = currentIndex + 1
            isFlashcardFlipped.value = false
        } else {
            // Deck complete
            currentFlashcardIndex.value = deck.size
        }
    }

    fun shuffleFlashcards() {
        flashcardDeck.value = flashcardDeck.value.shuffled()
        currentFlashcardIndex.value = 0
        isFlashcardFlipped.value = false
    }

    // Quiz State
    val quizQuestions = MutableStateFlow<List<QuizQuestion>>(emptyList())
    val currentQuizIndex = MutableStateFlow(0)
    val isQuizActive = MutableStateFlow(false)
    val isQuizFinished = MutableStateFlow(false)
    val quizSummary = MutableStateFlow<QuizSummary?>(null)
    val quizCategoryFilter = MutableStateFlow("All")

    fun startQuiz(categoryFilter: String = "All", count: Int = 10) {
        viewModelScope.launch {
            quizCategoryFilter.value = categoryFilter
            val questions = repository.generateQuiz(allItems.value, categoryFilter, count)
            quizQuestions.value = questions
            currentQuizIndex.value = 0
            isQuizActive.value = true
            isQuizFinished.value = false
            quizSummary.value = null
        }
    }

    fun selectQuizOption(questionIndex: Int, optionIndex: Int) {
        val currentQuestions = quizQuestions.value
        if (questionIndex in currentQuestions.indices) {
            val updatedQuestions = currentQuestions.mapIndexed { idx, q ->
                if (idx == questionIndex) {
                    q.copy(userSelectedIndex = optionIndex)
                } else {
                    q
                }
            }
            quizQuestions.value = updatedQuestions
        }
    }

    fun nextQuizQuestion() {
        val questions = quizQuestions.value
        val index = currentQuizIndex.value
        if (index + 1 < questions.size) {
            currentQuizIndex.value = index + 1
        } else {
            finishQuiz()
        }
    }

    private fun finishQuiz() {
        val questions = quizQuestions.value
        val correctCount = questions.count { it.isCorrect }
        val summary = QuizSummary(
            totalQuestions = questions.size,
            correctCount = correctCount,
            questions = questions
        )
        quizSummary.value = summary
        isQuizActive.value = false
        isQuizFinished.value = true

        viewModelScope.launch {
            repository.saveQuizResult(summary, quizCategoryFilter.value)
        }
    }

    fun restartQuizWithMissedQuestions() {
        val missed = quizSummary.value?.questions?.filter { !it.isCorrect } ?: emptyList()
        if (missed.isNotEmpty()) {
            val resetQuestions = missed.map { q ->
                q.copy(userSelectedIndex = null)
            }
            quizQuestions.value = resetQuestions
            currentQuizIndex.value = 0
            isQuizActive.value = true
            isQuizFinished.value = false
            quizSummary.value = null
        }
    }

    fun resetAllProgress() {
        viewModelScope.launch {
            repository.resetAllProgress()
        }
    }
}
