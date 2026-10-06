package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.ExtendedWordsDataLoader
import com.example.data.GrammarRepository
import com.example.data.VocabularyData
import com.example.data.local.GrammarDatabase
import com.example.model.AntonymPair
import com.example.model.ExtendedVerb
import com.example.model.FilterStatus
import com.example.model.GrammarItem
import com.example.model.HomonymGroup
import com.example.model.MultiMeaningWord
import com.example.model.SynonymGroup
import com.example.model.VocabularyCategory
import com.example.model.VocabularyWord
import com.example.util.KoreanTTS
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class GrammarViewModel(application: Application) : AndroidViewModel(application) {

    private val db = GrammarDatabase.getDatabase(application)
    val repository = GrammarRepository(application, db.grammarDao())
    private val tts = KoreanTTS(application)

    // ==========================================
    // EXTENDED OFFLINE WORDS (Antonyms, Synonyms, Homonyms, Multi-meanings, Verbs)
    // ==========================================
    val antonymsList = MutableStateFlow<List<AntonymPair>>(emptyList())
    val synonymsList = MutableStateFlow<List<SynonymGroup>>(emptyList())
    val homonymsList = MutableStateFlow<List<HomonymGroup>>(emptyList())
    val multiMeaningsList = MutableStateFlow<List<MultiMeaningWord>>(emptyList())
    val verbsList = MutableStateFlow<List<ExtendedVerb>>(emptyList())

    init {
        viewModelScope.launch(Dispatchers.IO) {
            antonymsList.value = ExtendedWordsDataLoader.loadAntonyms(application)
            synonymsList.value = ExtendedWordsDataLoader.loadSynonyms(application)
            homonymsList.value = ExtendedWordsDataLoader.loadHomonyms(application)
            multiMeaningsList.value = ExtendedWordsDataLoader.loadMultiMeanings(application)
            verbsList.value = ExtendedWordsDataLoader.loadVerbs(application)
        }
    }

    // ==========================================
    // 1. VOCABULARY / WORD MEANINGS STATE
    // ==========================================

    val vocabularyCategories: List<VocabularyCategory> = VocabularyData.categories

    val allVocabularyWords: StateFlow<List<VocabularyWord>> = repository.allVocabularyWords
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = VocabularyData.allWords
        )

    val vocabSearchQuery = MutableStateFlow("")
    val selectedVocabCategory = MutableStateFlow("all") // "all", "fruits", "vegetables", "animals"
    val showOnlyBookmarkedVocab = MutableStateFlow(false)

    val filteredVocabularyWords: StateFlow<List<VocabularyWord>> = combine(
        allVocabularyWords,
        vocabSearchQuery,
        selectedVocabCategory,
        showOnlyBookmarkedVocab
    ) { words, query, category, onlyBookmarked ->
        val q = query.trim().lowercase()
        words.filter { word ->
            val matchesCategory = (category == "all" || word.categoryId == category)
            val matchesBookmark = !onlyBookmarked || word.isBookmarked

            val matchesQuery = if (q.isEmpty()) {
                true
            } else {
                word.koreanRaw.lowercase().contains(q) ||
                word.koreanWords.any { it.lowercase().contains(q) } ||
                word.englishMeaning.lowercase().contains(q) ||
                word.englishMeanings.any { it.lowercase().contains(q) } ||
                word.nepaliMeaning.lowercase().contains(q) ||
                word.nepaliMeanings.any { it.lowercase().contains(q) } ||
                word.romanization.lowercase().contains(q) ||
                word.notes.lowercase().contains(q)
            }

            matchesCategory && matchesBookmark && matchesQuery
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = VocabularyData.allWords
    )

    val selectedVocabWord = MutableStateFlow<VocabularyWord?>(null)

    fun selectVocabWordForDetail(word: VocabularyWord?) {
        selectedVocabWord.value = word
    }

    fun setSelectedVocabCategory(categoryId: String) {
        selectedVocabCategory.value = categoryId
    }

    fun toggleWordBookmark(word: VocabularyWord) {
        viewModelScope.launch {
            repository.toggleWordBookmark(word.id, word.isBookmarked)
        }
    }

    fun speakKorean(text: String) {
        tts.speak(text)
    }

    // ==========================================
    // 2. GRAMMAR & PATTERNS STATE
    // ==========================================

    val allItems: StateFlow<List<GrammarItem>> = repository.allGrammarItems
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

    override fun onCleared() {
        super.onCleared()
        tts.shutdown()
    }
}
