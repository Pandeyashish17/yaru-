package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.ExtendedWordsDataLoader
import com.example.data.GrammarRepository
import com.example.data.VocabularyData
import com.example.data.local.GrammarDatabase
import com.example.model.AntonymPair
import com.example.model.EverydayWord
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
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class SearchSessionState(
    val query: String = "",
    val committedQuery: String = "",
    val selectedTabName: String = "ALL",
    val sortMode: com.example.data.SearchSortMode = com.example.data.SearchSortMode.RELEVANCE,
    val results: com.example.data.DeepSearchResults = com.example.data.DeepSearchResults(),
    val resultsSortMode: com.example.data.SearchSortMode = com.example.data.SearchSortMode.RELEVANCE,
    val resultsWordCount: Int = -1,
    val resultsGrammarCount: Int = -1,
    val isWaitingDebounce: Boolean = false,
    val isSearching: Boolean = false,
    val scrollQuery: String = "",
    val scrollTabName: String = "ALL",
    val scrollIndex: Int = 0,
    val scrollOffset: Int = 0
)

class GrammarViewModel(application: Application) : AndroidViewModel(application) {

    private val db = GrammarDatabase.getDatabase(application)
    val repository = GrammarRepository(application, db.grammarDao())
    @Volatile
    private var ttsInstance: KoreanTTS? = null
    private fun getTts(): KoreanTTS {
        return ttsInstance ?: synchronized(this) {
            ttsInstance ?: KoreanTTS(getApplication()).also { ttsInstance = it }
        }
    }
    private val themePrefs = application.getSharedPreferences("yaru_ui_prefs", android.content.Context.MODE_PRIVATE)
    private val searchPrefs = application.getSharedPreferences("yaru_search_prefs", android.content.Context.MODE_PRIVATE)

    private val initialDarkFlag = themePrefs.getBoolean("is_dark_theme", true)
    private val initialThemeId = themePrefs.getString("selected_theme_id", null)
        ?.takeIf { it.isNotBlank() }
        ?: if (initialDarkFlag) com.example.ui.theme.AppThemes.DEFAULT_DARK_ID else com.example.ui.theme.AppThemes.DEFAULT_LIGHT_ID
    private val initialPreset = com.example.ui.theme.AppThemes.findById(initialThemeId)

    val selectedThemeId = MutableStateFlow(initialPreset.id)
    val isDarkTheme = MutableStateFlow(initialPreset.isDark)

    private var lastDarkThemeId: String = themePrefs.getString(
        "last_dark_theme_id",
        if (initialPreset.isDark) initialPreset.id else com.example.ui.theme.AppThemes.DEFAULT_DARK_ID
    ) ?: com.example.ui.theme.AppThemes.DEFAULT_DARK_ID

    private var lastLightThemeId: String = themePrefs.getString(
        "last_light_theme_id",
        if (!initialPreset.isDark) initialPreset.id else com.example.ui.theme.AppThemes.DEFAULT_LIGHT_ID
    ) ?: com.example.ui.theme.AppThemes.DEFAULT_LIGHT_ID

    fun selectTheme(themeId: String) {
        val preset = com.example.ui.theme.AppThemes.findById(themeId)
        selectedThemeId.value = preset.id
        isDarkTheme.value = preset.isDark
        val editor = themePrefs.edit()
            .putString("selected_theme_id", preset.id)
            .putBoolean("is_dark_theme", preset.isDark)
        if (preset.isDark) {
            lastDarkThemeId = preset.id
            editor.putString("last_dark_theme_id", preset.id)
        } else {
            lastLightThemeId = preset.id
            editor.putString("last_light_theme_id", preset.id)
        }
        editor.apply()
    }

    fun setThemeMode(isDark: Boolean) {
        val target = com.example.ui.theme.AppThemes.variantFor(selectedThemeId.value, isDark)
        selectTheme(target.id)
    }

    fun toggleTheme() {
        val target = com.example.ui.theme.AppThemes.toggledVariant(selectedThemeId.value)
        selectTheme(target.id)
    }

    // ==========================================
    // SIMPLE PREVIOUS SEARCHES (Persistent offline list, deduplicated, no counts/timestamps/limits)
    // ==========================================
    val recentSearches = MutableStateFlow<List<String>>(loadPreviousSearchesSync())

    // ==========================================
    // ACTIVE SEARCH SESSION (Survives navigation + process recreation)
    // ==========================================
    val searchSession = MutableStateFlow(loadPersistedSearchSession(application))

    val universalSavedItems: StateFlow<List<com.example.data.UniversalSavedItem>> =
        com.example.data.UniversalSavedStore.savedItems

    // Lightweight SQL COUNT(*) badge for HomeScreen — zero JSON parsing or full-list allocation
    val savedBadgeCount: StateFlow<Int> = combine(
        repository.bookmarkedWordCount,
        repository.bookmarkedGrammarCount,
        universalSavedItems
    ) { wordCount, grammarCount, universal ->
        wordCount + grammarCount + universal.size
    }.flowOn(Dispatchers.Default)
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = 0
        )

    val wordBookmarkTimestamps: StateFlow<Map<String, Long>> = repository.wordBookmarkTimestamps
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyMap()
        )

    init {
        viewModelScope.launch(Dispatchers.IO) {
            com.example.data.UniversalSavedStore.init(application)
            val legacyRaw = searchPrefs.getString("search_history_json", null).orEmpty()
            if (legacyRaw.isNotBlank() && recentSearches.value.isNotEmpty()) {
                persistPreviousSearchesSync(recentSearches.value)
            }
            searchPrefs.edit()
                .remove("search_history_json")
                .remove("active_search_query")
                .remove("active_search_committed_query")
                .remove("active_search_tab")
                .remove("active_search_scroll_index")
                .remove("active_search_scroll_offset")
                .apply()
        }
    }

    private fun loadPreviousSearchesSync(): List<String> {
        val raw = searchPrefs.getString("previous_searches_json", null).orEmpty()
        if (raw.isNotBlank()) {
            return parseUniqueQueries(raw)
        }
        // One-time migration from legacy array if present: keep only unique query strings, strip counters/timestamps
        val legacyRaw = searchPrefs.getString("search_history_json", null).orEmpty()
        if (legacyRaw.isBlank()) return emptyList()
        return try {
            val arr = org.json.JSONArray(legacyRaw)
            val seen = HashSet<String>()
            buildList {
                for (i in 0 until arr.length()) {
                    val obj = arr.optJSONObject(i) ?: continue
                    val q = obj.optString("q").trim()
                    if (q.isNotEmpty() && seen.add(q.lowercase())) {
                        add(q)
                    }
                }
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    private fun parseUniqueQueries(raw: String): List<String> {
        return try {
            val arr = org.json.JSONArray(raw)
            val seen = HashSet<String>()
            buildList(arr.length()) {
                for (i in 0 until arr.length()) {
                    val q = arr.optString(i).trim()
                    if (q.isNotEmpty() && seen.add(q.lowercase())) {
                        add(q)
                    }
                }
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    private fun persistPreviousSearchesSync(list: List<String>) {
        try {
            val arr = org.json.JSONArray()
            list.forEach { query -> arr.put(query) }
            searchPrefs.edit().putString("previous_searches_json", arr.toString()).apply()
        } catch (_: Exception) {
        }
    }

    fun recordSearchQuery(rawQuery: String) {
        val cleaned = rawQuery.trim()
        if (cleaned.isEmpty()) return
        val current = recentSearches.value
        val updated = listOf(cleaned) + current.filterNot { it.equals(cleaned, ignoreCase = true) }
        recentSearches.value = updated
        persistPreviousSearchesSync(updated)
    }

    fun removeRecentSearch(query: String) {
        val updated = recentSearches.value.filterNot { it.equals(query, ignoreCase = true) }
        recentSearches.value = updated
        persistPreviousSearchesSync(updated)
    }

    fun clearRecentSearches() {
        recentSearches.value = emptyList()
        searchPrefs.edit()
            .remove("previous_searches_json")
            .remove("search_history_json")
            .apply()
    }

    private fun loadPersistedSearchSession(application: Application): SearchSessionState {
        val sortName = searchPrefs.getString("active_search_sort", null)
        val sortMode = com.example.data.SearchSortMode.entries.firstOrNull { it.name == sortName }
            ?: com.example.data.SearchUsageStore.getSortMode(application)
        return SearchSessionState(
            query = "",
            committedQuery = "",
            selectedTabName = "ALL",
            sortMode = sortMode,
            scrollQuery = "",
            scrollTabName = "ALL",
            scrollIndex = 0,
            scrollOffset = 0
        )
    }

    private fun persistActiveSearchSessionMeta(state: SearchSessionState) {
        // Persist only sort preference; never restore previous search query/tab when reopening Search Home.
        searchPrefs.edit()
            .putString("active_search_sort", state.sortMode.name)
            .apply()
    }

    fun updateSearchQuery(newQuery: String) {
        val cur = searchSession.value
        if (cur.query == newQuery) return
        searchSession.value = cur.copy(query = newQuery)
    }

    fun setSearchWaitingDebounce(waiting: Boolean) {
        val cur = searchSession.value
        if (cur.isWaitingDebounce != waiting) {
            searchSession.value = cur.copy(isWaitingDebounce = waiting)
        }
    }

    private val searchGeneration = java.util.concurrent.atomic.AtomicInteger(0)

    fun nextSearchGeneration(): Int = searchGeneration.incrementAndGet()

    fun currentSearchGeneration(): Int = searchGeneration.get()

    fun setSearchSearching(searching: Boolean, generation: Int? = null) {
        if (generation != null && generation != searchGeneration.get()) return
        val cur = searchSession.value
        if (cur.isSearching != searching) {
            searchSession.value = cur.copy(isSearching = searching)
        }
    }

    fun commitSearchQuery(trimmedQuery: String) {
        val cur = searchSession.value
        val changed = !cur.committedQuery.equals(trimmedQuery, ignoreCase = true)
        searchSession.value = cur.copy(
            query = if (cur.query.trim().equals(trimmedQuery, ignoreCase = true)) cur.query else trimmedQuery,
            committedQuery = trimmedQuery,
            isWaitingDebounce = false,
            scrollQuery = if (changed) trimmedQuery else cur.scrollQuery,
            scrollIndex = if (changed) 0 else cur.scrollIndex,
            scrollOffset = if (changed) 0 else cur.scrollOffset
        )
    }

    fun updateSearchResults(
        results: com.example.data.DeepSearchResults,
        sortMode: com.example.data.SearchSortMode,
        wordCount: Int,
        grammarCount: Int,
        generation: Int? = null
    ) {
        if (generation != null && generation != searchGeneration.get()) return
        val cur = searchSession.value
        if (results.query.isNotEmpty() &&
            cur.committedQuery.isNotEmpty() &&
            !results.query.equals(cur.committedQuery, ignoreCase = true)
        ) return
        val next = cur.copy(
            results = results,
            resultsSortMode = sortMode,
            resultsWordCount = wordCount,
            resultsGrammarCount = grammarCount,
            isSearching = false
        )
        searchSession.value = next
    }

    /**
     * Streams intermediate progressive results while Deep Search is still scanning remaining
     * sources. Drops any snapshot that does not match the active generation or currently
     * committed query so older searches can never bleed into newer ones.
     */
    fun updatePartialSearchResults(
        results: com.example.data.DeepSearchResults,
        sortMode: com.example.data.SearchSortMode,
        wordCount: Int,
        grammarCount: Int,
        generation: Int? = null
    ) {
        if (generation != null && generation != searchGeneration.get()) return
        val cur = searchSession.value
        if (!cur.isSearching) return
        if (!results.query.equals(cur.committedQuery, ignoreCase = true)) return
        if (results.totalCount == 0 &&
            cur.results.query.equals(cur.committedQuery, ignoreCase = true) &&
            cur.results.totalCount > 0
        ) return
        searchSession.value = cur.copy(
            results = results,
            resultsSortMode = sortMode,
            resultsWordCount = wordCount,
            resultsGrammarCount = grammarCount,
            isSearching = true
        )
    }

    fun updateSearchTab(tabName: String) {
        val cur = searchSession.value
        if (cur.selectedTabName == tabName) return
        searchSession.value = cur.copy(
            selectedTabName = tabName,
            scrollQuery = cur.results.query,
            scrollTabName = tabName,
            scrollIndex = 0,
            scrollOffset = 0
        )
    }

    fun updateSearchSortMode(sortMode: com.example.data.SearchSortMode) {
        val cur = searchSession.value
        if (cur.sortMode == sortMode) return
        com.example.data.SearchUsageStore.setSortMode(getApplication(), sortMode)
        val next = cur.copy(
            sortMode = sortMode,
            scrollIndex = 0,
            scrollOffset = 0
        )
        searchSession.value = next
        persistActiveSearchSessionMeta(next)
    }

    fun updateSearchScroll(query: String, tabName: String, index: Int, offset: Int) {
        val cur = searchSession.value
        if (cur.scrollQuery.equals(query, ignoreCase = true) &&
            cur.scrollTabName == tabName &&
            cur.scrollIndex == index &&
            cur.scrollOffset == offset
        ) return
        val next = cur.copy(
            scrollQuery = query,
            scrollTabName = tabName,
            scrollIndex = index.coerceAtLeast(0),
            scrollOffset = offset.coerceAtLeast(0)
        )
        searchSession.value = next
    }

    fun clearSearchSession() {
        searchGeneration.incrementAndGet()
        val sortMode = com.example.data.SearchUsageStore.getSortMode(getApplication())
        searchSession.value = SearchSessionState(sortMode = sortMode)
        searchPrefs.edit()
            .remove("active_search_query")
            .remove("active_search_committed_query")
            .remove("active_search_tab")
            .remove("active_search_sort")
            .remove("active_search_scroll_index")
            .remove("active_search_scroll_offset")
            .apply()
    }

    // ==========================================
    // EXTENDED OFFLINE WORDS — TRUE LAZY LOAD ON CLICK
    // ==========================================
    val antonymsList = MutableStateFlow<List<AntonymPair>>(emptyList())
    val synonymsList = MutableStateFlow<List<SynonymGroup>>(emptyList())
    val homonymsList = MutableStateFlow<List<HomonymGroup>>(emptyList())
    val multiMeaningsList = MutableStateFlow<List<MultiMeaningWord>>(emptyList())
    val verbsList = MutableStateFlow<List<ExtendedVerb>>(emptyList())
    val everydayWordsList = MutableStateFlow<List<EverydayWord>>(emptyList())

    @Volatile private var everydayLoaded = false
    @Volatile private var antonymsLoaded = false
    @Volatile private var synonymsLoaded = false
    @Volatile private var homonymsLoaded = false
    @Volatile private var multiMeaningsLoaded = false
    @Volatile private var verbsLoaded = false

    fun ensureEverydayWordsLoaded() {
        if (everydayLoaded) return
        everydayLoaded = true
        viewModelScope.launch(Dispatchers.IO) {
            everydayWordsList.value = ExtendedWordsDataLoader.loadEverydayWords(getApplication())
        }
    }

    fun ensureAntonymsLoaded() {
        if (antonymsLoaded) return
        antonymsLoaded = true
        viewModelScope.launch(Dispatchers.IO) {
            antonymsList.value = ExtendedWordsDataLoader.loadAntonyms(getApplication())
        }
    }

    fun ensureSynonymsLoaded() {
        if (synonymsLoaded) return
        synonymsLoaded = true
        viewModelScope.launch(Dispatchers.IO) {
            synonymsList.value = ExtendedWordsDataLoader.loadSynonyms(getApplication())
        }
    }

    fun ensureHomonymsLoaded() {
        if (homonymsLoaded) return
        homonymsLoaded = true
        viewModelScope.launch(Dispatchers.IO) {
            homonymsList.value = ExtendedWordsDataLoader.loadHomonyms(getApplication())
        }
    }

    fun ensureMultiMeaningsLoaded() {
        if (multiMeaningsLoaded) return
        multiMeaningsLoaded = true
        viewModelScope.launch(Dispatchers.IO) {
            multiMeaningsList.value = ExtendedWordsDataLoader.loadMultiMeanings(getApplication())
        }
    }

    fun ensureVerbsLoaded() {
        if (verbsLoaded) return
        verbsLoaded = true
        viewModelScope.launch(Dispatchers.IO) {
            verbsList.value = ExtendedWordsDataLoader.loadVerbs(getApplication())
        }
    }

    fun ensureAllExtendedWordsLoaded() {
        ensureEverydayWordsLoaded()
        ensureAntonymsLoaded()
        ensureSynonymsLoaded()
        ensureHomonymsLoaded()
        ensureMultiMeaningsLoaded()
        ensureVerbsLoaded()
    }

    // ==========================================
    // 1. VOCABULARY / WORD MEANINGS STATE
    // ==========================================

    val vocabularyCategories: List<VocabularyCategory> = VocabularyData.categories

    val allVocabularyWords: StateFlow<List<VocabularyWord>> = repository.allVocabularyWords
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val vocabSearchQuery = MutableStateFlow("")
    val selectedVocabCategory = MutableStateFlow(
        com.example.data.StudyProgressStore.getString(application, "vocab_selected_cat", "all")
    ) // "all", "fruits", "vegetables", "animals"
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
    }.flowOn(Dispatchers.Default)
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val selectedVocabWord = MutableStateFlow<VocabularyWord?>(null)

    fun selectVocabWordForDetail(word: VocabularyWord?) {
        selectedVocabWord.value = word
    }

    fun setSelectedVocabCategory(categoryId: String) {
        selectedVocabCategory.value = categoryId
        com.example.data.StudyProgressStore.putString(getApplication(), "vocab_selected_cat", categoryId)
    }

    fun toggleWordBookmark(word: VocabularyWord) {
        viewModelScope.launch {
            repository.toggleWordBookmark(word.id, word.isBookmarked)
        }
    }

    // ==========================================
    // KOREAN VOICE SPEED & PHONE TTS PLAYBACK
    // ==========================================
    val voiceSettingsState: StateFlow<com.example.model.VoiceSettingsUiState> =
        com.example.util.KoreanVoiceRuntime.uiState

    fun refreshVoiceSettings() {
        com.example.util.KoreanVoiceRuntime.init(getApplication())
    }

    fun setVoiceSpeed(speed: Float) {
        com.example.util.KoreanVoiceRuntime.setSpeakingSpeed(getApplication(), speed)
    }

    fun testVoicePlayback() {
        com.example.util.KoreanVoiceRuntime.testVoice(getApplication())
    }

    fun stopVoicePlayback() {
        com.example.util.KoreanVoiceRuntime.stopAudio()
    }

    fun speakKorean(text: String) {
        getTts().speak(text)
    }

    fun speakKoreanAtSpeed(text: String, speed: Float) {
        getTts().speakAtSpeed(text, speed)
    }

    // ==========================================
    // 2. GRAMMAR & PATTERNS STATE — TRUE LAZY LOAD ON CLICK
    // ==========================================

    val isGrammarLoaded: StateFlow<Boolean> = repository.isGrammarLoaded
    val isGrammarLoading: StateFlow<Boolean> = repository.isGrammarLoading

    fun ensureGrammarLoaded() {
        viewModelScope.launch(Dispatchers.IO) {
            repository.ensureGrammarLoaded()
        }
    }

    val allItems: StateFlow<List<GrammarItem>> = repository.allGrammarItems
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val searchQuery = MutableStateFlow("")
    val selectedCategory = MutableStateFlow(
        com.example.data.StudyProgressStore.getString(application, "grammar_selected_cat", "All")
    )
    val selectedTopic = MutableStateFlow("All")
    val selectedStatusFilter = MutableStateFlow(FilterStatus.ALL)

    fun setSelectedCategory(category: String) {
        selectedCategory.value = category
        com.example.data.StudyProgressStore.putString(getApplication(), "grammar_selected_cat", category)
    }

    @OptIn(kotlinx.coroutines.FlowPreview::class)
    val filteredItems: StateFlow<List<GrammarItem>> = combine(
        allItems,
        searchQuery
            .debounce { if (it.isBlank()) 0L else 120L }
            .distinctUntilChanged(),
        selectedCategory,
        selectedTopic,
        selectedStatusFilter
    ) { items, query, category, topic, status ->
        val q = query.trim()
        items.filter { item ->
            val matchesCategory = (category == "All" || item.category == category)
            if (!matchesCategory) return@filter false
            val matchesTopic = (topic == "All" || item.topic == topic)
            if (!matchesTopic) return@filter false

            val matchesStatus = when (status) {
                FilterStatus.ALL -> true
                FilterStatus.KNOWN -> item.isKnown
                FilterStatus.LEARNING -> item.isLearning
                FilterStatus.UNREVIEWED -> !item.isKnown && !item.isLearning
                FilterStatus.BOOKMARKED -> item.isBookmarked
            }
            if (!matchesStatus) return@filter false

            q.isEmpty() ||
                item.koreanWord.contains(q, ignoreCase = true) ||
                item.primaryNepaliMeaning.contains(q, ignoreCase = true) ||
                item.primaryEnglishMeaning.contains(q, ignoreCase = true) ||
                item.category.contains(q, ignoreCase = true) ||
                item.topic.contains(q, ignoreCase = true) ||
                item.primaryNepaliDefinition.contains(q, ignoreCase = true) ||
                item.explanation.contains(q, ignoreCase = true) ||
                item.synonyms.any { it.contains(q, ignoreCase = true) } ||
                item.antonyms.any { it.contains(q, ignoreCase = true) } ||
                item.allRelatedWords.any { it.contains(q, ignoreCase = true) } ||
                item.meanings.any { m ->
                    m.englishMeaning.contains(q, ignoreCase = true) ||
                    m.nepaliMeaning.contains(q, ignoreCase = true) ||
                    m.nepaliDefinition.contains(q, ignoreCase = true) ||
                    m.relatedWords.any { rw -> rw.contains(q, ignoreCase = true) }
                } ||
                item.examples.any { ex ->
                    ex.korean.contains(q, ignoreCase = true) ||
                    ex.nepali.contains(q, ignoreCase = true)
                }
        }
    }.flowOn(Dispatchers.Default)
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    // Detail view selection
    private val selectedDetailItemId = MutableStateFlow<String?>(
        com.example.data.StudyProgressStore.getStringOrNull(application, "grammar_selected_detail_id")
    )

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

    private val detailHistory = com.example.data.StudyProgressStore
        .getStringList(application, "grammar_detail_history")
        .toMutableList()

    private fun persistDetailState() {
        val ctx = getApplication<Application>()
        val id = selectedDetailItemId.value
        if (id != null) {
            com.example.data.StudyProgressStore.putString(ctx, "grammar_selected_detail_id", id)
        } else {
            com.example.data.StudyProgressStore.remove(ctx, "grammar_selected_detail_id")
        }
        com.example.data.StudyProgressStore.putStringList(ctx, "grammar_detail_history", detailHistory)
    }

    private fun cleanGrammarPattern(s: String): String {
        return s.replace(GRAMMAR_PREFIX_REGEX, "")
            .replace(GRAMMAR_PARENS_REGEX, "")
            .replace(GRAMMAR_PUNCT_REGEX, "")
            .lowercase()
            .trim()
    }

    private fun getGrammarParts(s: String): List<String> {
        return s.split(GRAMMAR_PARTS_SPLIT_REGEX)
            .map { cleanGrammarPattern(it) }
            .filter { it.isNotEmpty() }
    }

    private companion object {
        val GRAMMAR_PREFIX_REGEX = Regex("^(N\\s*\\+|\\s*V/A\\s*\\+|\\s*V\\s*\\+|\\s*A\\s*\\+)\\s*")
        val GRAMMAR_PARENS_REGEX = Regex("\\s*\\([^)]*\\)")
        val GRAMMAR_PUNCT_REGEX = Regex("[?!\\s~]")
        val GRAMMAR_PARTS_SPLIT_REGEX = Regex("[/~,]")
    }

    fun resolveGrammarItemForChip(chipText: String, currentItemId: String? = null): GrammarItem? {
        val cChip = cleanGrammarPattern(chipText)
        if (cChip.isEmpty()) return null
        val chipParts = getGrammarParts(chipText)
        val items = allItems.value

        // Filter out current item to prevent self-linking
        val candidates = if (currentItemId != null) {
            items.filter { it.id != currentItemId }
        } else {
            items
        }

        // 1. Exact clean match
        for (item in candidates) {
            if (cleanGrammarPattern(item.koreanWord) == cChip) {
                return item
            }
        }

        // 2. Part match (e.g. "ㅂ니다/습니다" matches "V/A + ㅂ니다/습니다")
        for (item in candidates) {
            val itemParts = getGrammarParts(item.koreanWord)
            for (cp in chipParts) {
                if (itemParts.contains(cp)) {
                    return item
                }
            }
        }

        // 3. Partial part match
        for (item in candidates) {
            val itemParts = getGrammarParts(item.koreanWord)
            for (cp in chipParts) {
                for (ip in itemParts) {
                    if (cp.length >= 2 && (cp == ip || cp in ip || ip in cp)) {
                        return item
                    }
                }
            }
        }

        // 4. Substring match
        if (cChip.length >= 2) {
            for (item in candidates) {
                val cItem = cleanGrammarPattern(item.koreanWord)
                if (cChip in cItem || cItem in cChip) {
                    return item
                }
            }
        }

        return null
    }

    fun isGrammarLinkAvailable(chipText: String, currentItemId: String? = null): Boolean {
        return resolveGrammarItemForChip(chipText, currentItemId) != null
    }

    fun selectItemForDetail(item: GrammarItem?) {
        detailHistory.clear()
        if (item != null) {
            detailHistory.add(item.id)
        }
        selectedDetailItemId.value = item?.id
        persistDetailState()
    }

    fun openGrammarById(id: String) {
        val cleanId = id.trim()
        if (cleanId.isEmpty()) return
        ensureGrammarLoaded()
        detailHistory.clear()
        detailHistory.add(cleanId)
        selectedDetailItemId.value = cleanId
        persistDetailState()
    }

    fun openLinkedGrammar(chipText: String, currentItem: GrammarItem? = null): Boolean {
        val target = resolveGrammarItemForChip(chipText, currentItem?.id)
        if (target != null) {
            detailHistory.add(target.id)
            selectedDetailItemId.value = target.id
            persistDetailState()
            return true
        }
        return false
    }

    fun navigateBackInDetailHistory(): Boolean {
        if (detailHistory.size > 1) {
            detailHistory.removeAt(detailHistory.lastIndex)
            selectedDetailItemId.value = detailHistory.last()
            persistDetailState()
            return true
        }
        return false
    }

    fun findAndSelectByWord(wordOrPattern: String) {
        val target = resolveGrammarItemForChip(wordOrPattern, selectedDetailItemId.value)
        if (target != null) {
            detailHistory.add(target.id)
            selectedDetailItemId.value = target.id
            persistDetailState()
            return
        }
        val q = wordOrPattern.trim().lowercase()
        val found = allItems.value.firstOrNull { item ->
            item.id != selectedDetailItemId.value && (
                item.koreanWord.lowercase() == q ||
                item.koreanWord.lowercase().contains(q) ||
                item.meanings.any { m ->
                    m.englishMeaning.lowercase().contains(q) ||
                    m.nepaliMeaning.lowercase().contains(q)
                }
            )
        }
        if (found != null) {
            detailHistory.add(found.id)
            selectedDetailItemId.value = found.id
            persistDetailState()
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

    // ==========================================
    // BOOK MEANINGS & PDF DOWNLOAD STATE
    // ==========================================
    val bookChapters get() = com.example.data.BookMeaningsDataLoader.chapters

    // Chapter Number -> List<BookWord> cache
    private val _chapterWordsCache = MutableStateFlow<Map<Int, List<com.example.model.BookWord>>>(emptyMap())
    val chapterWordsCache: StateFlow<Map<Int, List<com.example.model.BookWord>>> = _chapterWordsCache

    // Download state for PDFs: Set of downloaded chapter numbers
    val downloadedPdfs = MutableStateFlow<Set<Int>>(emptySet())
    val isDownloadingAllPdfs = MutableStateFlow<Boolean>(false)
    val downloadAllProgress = MutableStateFlow<Float>(0f) // 0f to 1f
    val downloadStatusMessage = MutableStateFlow<String>("")

    // ==========================================
    // BOOK AUDIO TRACKS (299 tracks across 60 chapters)
    // ==========================================
    private val audioPlayerController = com.example.util.BookAudioPlayerController(
        context = application,
        scope = viewModelScope
    )
    val audioPlayerState: StateFlow<com.example.model.AudioPlayerUiState> = audioPlayerController.uiState

    val allAudioTracks: List<com.example.model.BookAudioTrack> by lazy {
        com.example.data.BookAudioRepository.getAllTracks(getApplication())
    }

    val downloadedAudioTracks = MutableStateFlow<Set<Int>>(emptySet())
    val downloadingAudioTracks = MutableStateFlow<Set<Int>>(emptySet())
    val isDownloadingAllAudio = MutableStateFlow(false)
    val audioDownloadProgress = MutableStateFlow(0f)
    val audioDownloadStatus = MutableStateFlow("")

    // ==========================================
    // LISTENING PRACTICE PAGES (60 lessons x pages 4 & 7)
    // ==========================================
    val cachedListeningPages = MutableStateFlow<Set<String>>(emptySet())
    val downloadingListeningChapters = MutableStateFlow<Set<Int>>(emptySet())
    val isDownloadingAllListeningPages = MutableStateFlow(false)
    val listeningDownloadProgress = MutableStateFlow(0f)
    val listeningDownloadStatus = MutableStateFlow("")
    private var listeningDownloadAllJob: kotlinx.coroutines.Job? = null

    val allListeningAudioTracks: List<com.example.model.BookAudioTrack> by lazy {
        com.example.data.ListeningPracticeRepository.getAllListeningTracks(getApplication())
    }
    val isDownloadingListeningAudio = MutableStateFlow(false)
    val listeningAudioDownloadProgress = MutableStateFlow(0f)
    val listeningAudioDownloadStatus = MutableStateFlow("")
    private var listeningAudioDownloadAllJob: kotlinx.coroutines.Job? = null

    val isOfflineBooksStatusLoaded = MutableStateFlow(false)
    val isListeningCacheStatusLoaded = MutableStateFlow(false)

    fun ensureOfflineBooksStatusLoaded() {
        if (isOfflineBooksStatusLoaded.value) return
        viewModelScope.launch(Dispatchers.IO) {
            if (isOfflineBooksStatusLoaded.value) return@launch
            val pdfSet = mutableSetOf<Int>()
            for (ch in bookChapters) {
                if (com.example.data.BookMeaningsDataLoader.isPdfDownloaded(getApplication(), ch.chapterNumber)) {
                    pdfSet.add(ch.chapterNumber)
                }
            }
            downloadedPdfs.value = pdfSet
            downloadedAudioTracks.value = com.example.data.BookAudioRepository.getDownloadedTrackNumbers(getApplication())
            isOfflineBooksStatusLoaded.value = true
        }
    }

    fun ensureListeningCacheStatusLoaded() {
        if (isListeningCacheStatusLoaded.value) return
        viewModelScope.launch(Dispatchers.IO) {
            if (isListeningCacheStatusLoaded.value) return@launch
            cachedListeningPages.value = com.example.data.ListeningPracticeRepository.getCachedPageKeys(getApplication())
            isListeningCacheStatusLoaded.value = true
        }
    }

    fun refreshCachedListeningPages() {
        viewModelScope.launch(Dispatchers.IO) {
            cachedListeningPages.value = com.example.data.ListeningPracticeRepository
                .getCachedPageKeys(getApplication())
        }
    }

    fun downloadListeningChapter(
        chapterNumber: Int,
        onComplete: (Boolean) -> Unit = {}
    ) {
        val ch = bookChapters.firstOrNull { it.chapterNumber == chapterNumber } ?: run {
            onComplete(false)
            return
        }
        if (downloadingListeningChapters.value.contains(chapterNumber)) return
        viewModelScope.launch(Dispatchers.IO) {
            downloadingListeningChapters.value = downloadingListeningChapters.value + chapterNumber
            val ok = com.example.data.ListeningPracticeRepository.ensureChapterPagesCached(
                context = getApplication(),
                chapter = ch
            )
            if (ok) {
                val updated = cachedListeningPages.value.toMutableSet()
                for (spec in com.example.data.ListeningPracticeRepository.pageSpecs) {
                    if (com.example.data.ListeningPracticeRepository.isPageCached(getApplication(), chapterNumber, spec.pageNumber)) {
                        updated.add(com.example.data.ListeningPracticeRepository.pageKey(chapterNumber, spec.pageNumber))
                    }
                }
                cachedListeningPages.value = updated
            }
            downloadingListeningChapters.value = downloadingListeningChapters.value - chapterNumber
            kotlinx.coroutines.withContext(Dispatchers.Main) {
                onComplete(ok)
            }
        }
    }

    fun downloadAllListeningPages() {
        if (isDownloadingAllListeningPages.value) return
        listeningDownloadAllJob = viewModelScope.launch(Dispatchers.IO) {
            isDownloadingAllListeningPages.value = true
            listeningDownloadProgress.value = 0f
            val total = bookChapters.size
            var processed = 0
            try {
                for (ch in bookChapters) {
                    if (!kotlinx.coroutines.currentCoroutineContext()[kotlinx.coroutines.Job]!!.isActive) break
                    val alreadyDone = com.example.data.ListeningPracticeRepository.isChapterCached(getApplication(), ch.chapterNumber)
                    if (!alreadyDone) {
                        downloadingListeningChapters.value = downloadingListeningChapters.value + ch.chapterNumber
                        val ok = com.example.data.ListeningPracticeRepository.ensureChapterPagesCached(
                            context = getApplication(),
                            chapter = ch,
                            onStageChange = { msg -> listeningDownloadStatus.value = msg }
                        )
                        if (ok) {
                            val updated = cachedListeningPages.value.toMutableSet()
                            for (spec in com.example.data.ListeningPracticeRepository.pageSpecs) {
                                if (com.example.data.ListeningPracticeRepository.isPageCached(getApplication(), ch.chapterNumber, spec.pageNumber)) {
                                    updated.add(com.example.data.ListeningPracticeRepository.pageKey(ch.chapterNumber, spec.pageNumber))
                                }
                            }
                            cachedListeningPages.value = updated
                        }
                        downloadingListeningChapters.value = downloadingListeningChapters.value - ch.chapterNumber
                    }
                    processed++
                    listeningDownloadProgress.value = processed.toFloat() / total.toFloat()
                    listeningDownloadStatus.value = "Prepared $processed / $total lessons (${cachedListeningPages.value.size} / 120 pages)"
                }
            } finally {
                refreshCachedListeningPages()
                isDownloadingAllListeningPages.value = false
                listeningDownloadAllJob = null
                val totalSaved = cachedListeningPages.value.size
                listeningDownloadStatus.value = if (totalSaved >= 120) {
                    "All 120 pages ready offline."
                } else {
                    "$totalSaved / 120 pages saved offline."
                }
            }
        }
    }

    fun cancelDownloadAllListeningPages() {
        listeningDownloadAllJob?.cancel()
        listeningDownloadAllJob = null
        isDownloadingAllListeningPages.value = false
        downloadingListeningChapters.value = emptySet()
    }

    fun refreshDownloadedPdfs() {
        viewModelScope.launch(Dispatchers.IO) {
            val set = mutableSetOf<Int>()
            for (ch in bookChapters) {
                if (com.example.data.BookMeaningsDataLoader.isPdfDownloaded(getApplication(), ch.chapterNumber)) {
                    set.add(ch.chapterNumber)
                }
            }
            downloadedPdfs.value = set
        }
    }

    fun refreshDownloadedAudio() {
        viewModelScope.launch(Dispatchers.IO) {
            downloadedAudioTracks.value = com.example.data.BookAudioRepository.getDownloadedTrackNumbers(getApplication())
        }
    }

    fun getAudioTracksForChapter(chapterNumber: Int): List<com.example.model.BookAudioTrack> {
        return com.example.data.BookAudioRepository.getTracksForChapter(getApplication(), chapterNumber)
    }

    fun downloadSingleAudioTrack(
        track: com.example.model.BookAudioTrack,
        onComplete: (Boolean) -> Unit = {}
    ) {
        if (downloadingAudioTracks.value.contains(track.trackNumber)) return
        viewModelScope.launch(Dispatchers.IO) {
            downloadingAudioTracks.value = downloadingAudioTracks.value + track.trackNumber
            val success = com.example.data.BookAudioRepository.downloadTrack(getApplication(), track)
            if (success) {
                downloadedAudioTracks.value = downloadedAudioTracks.value + track.trackNumber
            }
            downloadingAudioTracks.value = downloadingAudioTracks.value - track.trackNumber
            kotlinx.coroutines.withContext(Dispatchers.Main) {
                onComplete(success)
            }
        }
    }

    fun downloadChapterAudio(
        chapterNumber: Int,
        onComplete: (Int, Int) -> Unit = { _, _ -> }
    ) {
        val tracks = getAudioTracksForChapter(chapterNumber)
        if (tracks.isEmpty()) return
        viewModelScope.launch(Dispatchers.IO) {
            var successCount = 0
            for (track in tracks) {
                if (downloadedAudioTracks.value.contains(track.trackNumber)) {
                    successCount++
                    continue
                }
                downloadingAudioTracks.value = downloadingAudioTracks.value + track.trackNumber
                val ok = com.example.data.BookAudioRepository.downloadTrack(getApplication(), track)
                if (ok) {
                    downloadedAudioTracks.value = downloadedAudioTracks.value + track.trackNumber
                    successCount++
                }
                downloadingAudioTracks.value = downloadingAudioTracks.value - track.trackNumber
            }
            kotlinx.coroutines.withContext(Dispatchers.Main) {
                onComplete(successCount, tracks.size)
            }
        }
    }

    fun downloadAllBookAudio() {
        if (isDownloadingAllAudio.value) return
        viewModelScope.launch(Dispatchers.IO) {
            val tracks = allAudioTracks
            if (tracks.isEmpty()) return@launch
            isDownloadingAllAudio.value = true
            audioDownloadProgress.value = 0f
            audioDownloadStatus.value = "Preparing ${tracks.size} audio tracks..."
            var processed = 0
            for (track in tracks) {
                if (!downloadedAudioTracks.value.contains(track.trackNumber)) {
                    audioDownloadStatus.value = "Downloading Ch ${track.chapterNumber} • ${track.title}..."
                    downloadingAudioTracks.value = downloadingAudioTracks.value + track.trackNumber
                    val ok = com.example.data.BookAudioRepository.downloadTrack(getApplication(), track)
                    if (ok) {
                        downloadedAudioTracks.value = downloadedAudioTracks.value + track.trackNumber
                    }
                    downloadingAudioTracks.value = downloadingAudioTracks.value - track.trackNumber
                }
                processed++
                audioDownloadProgress.value = processed.toFloat() / tracks.size.toFloat()
            }
            refreshDownloadedAudio()
            isDownloadingAllAudio.value = false
            audioDownloadStatus.value = "Saved ${downloadedAudioTracks.value.size} / ${tracks.size} tracks offline."
        }
    }

    fun downloadAllListeningAudio() {
        if (isDownloadingListeningAudio.value || isDownloadingAllAudio.value) return
        listeningAudioDownloadAllJob = viewModelScope.launch(Dispatchers.IO) {
            val tracks = allListeningAudioTracks
            if (tracks.isEmpty()) return@launch
            // Refresh disk state first so already-saved tracks are skipped accurately.
            downloadedAudioTracks.value = com.example.data.BookAudioRepository.getDownloadedTrackNumbers(getApplication())
            isDownloadingListeningAudio.value = true
            listeningAudioDownloadProgress.value = 0f
            listeningAudioDownloadStatus.value = "Preparing ${tracks.size} audio tracks..."
            var processed = 0
            for (track in tracks) {
                if (!downloadedAudioTracks.value.contains(track.trackNumber)) {
                    listeningAudioDownloadStatus.value = "Downloading Lesson ${track.chapterNumber} • ${track.title}..."
                    downloadingAudioTracks.value = downloadingAudioTracks.value + track.trackNumber
                    val ok = com.example.data.BookAudioRepository.downloadTrack(getApplication(), track)
                    if (ok) {
                        downloadedAudioTracks.value = downloadedAudioTracks.value + track.trackNumber
                    }
                    downloadingAudioTracks.value = downloadingAudioTracks.value - track.trackNumber
                }
                processed++
                listeningAudioDownloadProgress.value = processed.toFloat() / tracks.size.toFloat()
            }
            refreshDownloadedAudio()
            val savedCount = tracks.count { downloadedAudioTracks.value.contains(it.trackNumber) }
            isDownloadingListeningAudio.value = false
            listeningAudioDownloadStatus.value = "Saved $savedCount / ${tracks.size} listening tracks offline."
        }
    }

    fun deleteAudioTrack(track: com.example.model.BookAudioTrack) {
        viewModelScope.launch(Dispatchers.IO) {
            if (com.example.data.BookAudioRepository.deleteTrack(getApplication(), track)) {
                downloadedAudioTracks.value = downloadedAudioTracks.value - track.trackNumber
            }
        }
    }

    fun playBookAudioTrack(
        track: com.example.model.BookAudioTrack,
        singleTrackOnly: Boolean = false
    ) {
        val playlist = if (singleTrackOnly) {
            listOf(track)
        } else {
            getAudioTracksForChapter(track.chapterNumber)
        }
        audioPlayerController.playTrack(track, playlist)
    }

    fun toggleAudioPlayPause() {
        audioPlayerController.togglePlayPause()
    }

    fun playNextAudioTrack() {
        audioPlayerController.playNext()
    }

    fun playPreviousAudioTrack() {
        audioPlayerController.playPrevious()
    }

    fun seekAudioTo(positionMs: Long) {
        audioPlayerController.seekTo(positionMs)
    }

    fun skipAudioBy(deltaMs: Long) {
        audioPlayerController.skipBy(deltaMs)
    }

    fun setAudioSpeed(speed: Float) {
        audioPlayerController.setPlaybackSpeed(speed)
    }

    fun cycleAudioSpeed() {
        audioPlayerController.cyclePlaybackSpeed()
    }

    fun toggleAudioLoop() {
        audioPlayerController.toggleLoop()
    }

    fun dismissAudioPlayer() {
        audioPlayerController.stopAndDismiss()
    }

    fun getChapterWords(chapterNumber: Int): List<com.example.model.BookWord> {
        val cached = _chapterWordsCache.value[chapterNumber]
        if (cached != null) return cached
        val words = com.example.data.BookMeaningsDataLoader.loadChapterWords(getApplication(), chapterNumber)
        _chapterWordsCache.value = _chapterWordsCache.value + (chapterNumber to words)
        return words
    }

    private val _allUniqueBookWords = MutableStateFlow<List<com.example.model.BookWord>>(emptyList())
    val allUniqueBookWords: StateFlow<List<com.example.model.BookWord>> = _allUniqueBookWords

    fun getAllUniqueBookWords(): List<com.example.model.BookWord> {
        if (_allUniqueBookWords.value.isNotEmpty()) return _allUniqueBookWords.value
        val list = com.example.data.BookMeaningsDataLoader.loadAllUniqueBookWords(getApplication())
        _allUniqueBookWords.value = list
        return list
    }

    fun downloadSinglePdf(chapterNumber: Int, onComplete: (Boolean) -> Unit = {}) {
        viewModelScope.launch(Dispatchers.IO) {
            val ch = bookChapters.firstOrNull { it.chapterNumber == chapterNumber }
            if (ch == null) {
                kotlinx.coroutines.withContext(Dispatchers.Main) {
                    onComplete(false)
                }
                return@launch
            }
            var ok = false
            val destFile = com.example.data.BookMeaningsDataLoader.getLocalPdfFile(getApplication(), chapterNumber)
            val tmpFile = java.io.File(destFile.parentFile, "${destFile.name}.part")
            try {
                if (tmpFile.exists()) tmpFile.delete()
                val url = java.net.URL(ch.pdfRawUrl)
                val conn = (url.openConnection() as java.net.HttpURLConnection).apply {
                    instanceFollowRedirects = true
                    connectTimeout = 15000
                    readTimeout = 25000
                    setRequestProperty("User-Agent", "Mozilla/5.0")
                }
                if (conn.responseCode in 200..299) {
                    conn.inputStream.use { input ->
                        tmpFile.outputStream().use { output ->
                            input.copyTo(output)
                        }
                    }
                    if (tmpFile.exists() && tmpFile.length() >= 100L) {
                        if (destFile.exists()) destFile.delete()
                        if (!tmpFile.renameTo(destFile)) {
                            tmpFile.copyTo(destFile, overwrite = true)
                            tmpFile.delete()
                        }
                        downloadedPdfs.value = downloadedPdfs.value + chapterNumber
                        ok = true
                    } else {
                        tmpFile.delete()
                    }
                }
                conn.disconnect()
            } catch (e: Exception) {
                e.printStackTrace()
                if (tmpFile.exists()) tmpFile.delete()
            }
            kotlinx.coroutines.withContext(Dispatchers.Main) {
                onComplete(ok)
            }
        }
    }

    fun downloadAllPdfs() {
        if (isDownloadingAllPdfs.value) return
        viewModelScope.launch(Dispatchers.IO) {
            isDownloadingAllPdfs.value = true
            downloadStatusMessage.value = "Starting download of 60 PDFs..."
            val total = bookChapters.size
            var completed = 0

            for (ch in bookChapters) {
                downloadStatusMessage.value = "Downloading Chapter ${ch.chapterNumber} / $total..."
                try {
                    val destFile = com.example.data.BookMeaningsDataLoader.getLocalPdfFile(getApplication(), ch.chapterNumber)
                    val url = java.net.URL(ch.pdfRawUrl)
                    val conn = url.openConnection() as java.net.HttpURLConnection
                    conn.connectTimeout = 15000
                    conn.readTimeout = 25000
                    conn.setRequestProperty("User-Agent", "Mozilla/5.0")
                    if (conn.responseCode == 200) {
                        conn.inputStream.use { input ->
                            destFile.outputStream().use { output ->
                                input.copyTo(output)
                            }
                        }
                        downloadedPdfs.value = downloadedPdfs.value + ch.chapterNumber
                    }
                } catch (e: Exception) {
                    e.printStackTrace()
                }
                completed++
                downloadAllProgress.value = completed.toFloat() / total.toFloat()
            }

            isDownloadingAllPdfs.value = false
            downloadStatusMessage.value = "All downloads finished! ${downloadedPdfs.value.size} / $total available offline."
            refreshDownloadedPdfs()
        }
    }

    // ==========================================
    // PHRASES (57 Categories)
    // ==========================================
    fun getPhraseCategories(): List<com.example.model.PhraseCategory> {
        return com.example.data.PhrasesDataLoader.getCategories(getApplication())
    }

    fun getPhrasesForCategory(filename: String): List<com.example.model.PhraseItem> {
        return com.example.data.PhrasesDataLoader.getPhrasesForCategory(getApplication(), filename)
    }

    fun getAllPhrases(includeBadWords: Boolean = false): List<com.example.model.PhraseItem> {
        return com.example.data.PhrasesDataLoader.getAllPhrases(getApplication(), includeBadWords)
    }

    override fun onCleared() {
        super.onCleared()
        ttsInstance?.shutdown()
        audioPlayerController.release()
    }
}
