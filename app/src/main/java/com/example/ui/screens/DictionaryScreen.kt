package com.example.ui.screens

import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.DictionaryIndexScheduler
import com.example.data.HomeWorkspaceStore
import com.example.data.LiterateDictEntry
import com.example.data.LiterateDictionaryRepository
import com.example.data.UniversalSavedItem
import com.example.data.UniversalSavedStore
import com.example.ui.GrammarViewModel
import com.example.ui.navigation.Screen
import com.example.ui.theme.LocalExtendedColors
import com.example.ui.theme.MinimalBorderSubtle
import com.example.ui.theme.MinimalTextMuted
import com.example.ui.theme.MinimalTextSecondary
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DictionaryScreen(
    viewModel: GrammarViewModel,
    initialWordId: Int = -1,
    initialQuery: String = "",
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val keyboard = LocalSoftwareKeyboardController.current
    val ext = LocalExtendedColors.current

    val indexState by LiterateDictionaryRepository.indexState.collectAsStateWithLifecycle()
    val savedItems by UniversalSavedStore.savedItems.collectAsStateWithLifecycle()
    val savedIds = remember(savedItems) { savedItems.map { it.id }.toHashSet() }

    var searchQuery by remember(initialQuery) { mutableStateOf(initialQuery) }
    var searchResults by remember { mutableStateOf<List<LiterateDictEntry>>(emptyList()) }
    var isSearching by remember { mutableStateOf(false) }
    var randomEntries by remember { mutableStateOf<List<LiterateDictEntry>>(emptyList()) }
    var selectedEntry by remember { mutableStateOf<LiterateDictEntry?>(null) }

    BackHandler {
        if (selectedEntry != null) {
            selectedEntry = null
        } else {
            onBackClick()
        }
    }

    LaunchedEffect(Unit) {
        HomeWorkspaceStore.recordActivity(
            context = context,
            id = "mod_dictionary",
            title = "Dictionary",
            subtitle = "사전 · Korean & English",
            routeKey = "dictionary"
        )
    }

    // Reuse cached DB immediately if present; otherwise let single-flight background worker build it.
    LaunchedEffect(Unit) {
        if (!LiterateDictionaryRepository.tryOpenCachedIfExists(context)) {
            DictionaryIndexScheduler.enqueueIfNeeded(context)
            // Fallback wait so the screen never stalls if WorkManager is deferred by OEM battery limits.
            delay(300L)
            if (!LiterateDictionaryRepository.isReadyInMemory()) {
                LiterateDictionaryRepository.ensureReady(context)
            }
        }
    }

    // Automatically populate random words list / deep link entry as soon as indexing finishes.
    LaunchedEffect(indexState, initialWordId) {
        if (indexState is LiterateDictionaryRepository.IndexState.Ready) {
            if (initialWordId > 0 && selectedEntry == null) {
                selectedEntry = LiterateDictionaryRepository.getEntryById(context, initialWordId)
            }
            if (randomEntries.isEmpty()) {
                randomEntries = LiterateDictionaryRepository.getRandomEntries(context, limit = 15)
            }
        }
    }

    // Debounced Korean/English search on IO thread
    LaunchedEffect(searchQuery, indexState) {
        val trimmed = searchQuery.trim()
        if (trimmed.isEmpty()) {
            searchResults = emptyList()
            isSearching = false
            return@LaunchedEffect
        }
        if (indexState !is LiterateDictionaryRepository.IndexState.Ready) {
            return@LaunchedEffect
        }
        isSearching = true
        delay(130L)
        searchResults = LiterateDictionaryRepository.search(context, trimmed, limit = 50)
        isSearching = false
    }

    val toggleBookmark: (LiterateDictEntry) -> Unit = { entry ->
        val item = UniversalSavedItem(
            id = "dict:${entry.id}",
            sourceLabel = "Dictionary",
            primaryKo = entry.word,
            meaningEn = entry.shortDefinition,
            extraNote = buildString {
                if (entry.hasDistinctPronunciation) append("Pron: ${entry.pronunciation}")
                if (entry.posLabel.isNotBlank()) {
                    if (isNotEmpty()) append(" · ")
                    append(entry.posLabel)
                }
                if (entry.origin.isNotBlank()) {
                    if (isNotEmpty()) append(" · ")
                    append(entry.origin)
                }
            },
            speakText = entry.speakText,
            routeKey = Screen.Dictionary.createRoute(entry.id),
            targetId = entry.id.toString()
        )
        val nowSaved = UniversalSavedStore.toggleSave(context, item)
        Toast.makeText(
            context,
            if (nowSaved) "Saved to bookmarks" else "Removed from bookmarks",
            Toast.LENGTH_SHORT
        ).show()
    }

    val subtitleText = when (val st = indexState) {
        is LiterateDictionaryRepository.IndexState.Ready ->
            "사전 · ${"%,d".format(st.entryCount)} words"
        is LiterateDictionaryRepository.IndexState.Building ->
            "Indexing · ${st.progressPercent}%"
        is LiterateDictionaryRepository.IndexState.Error ->
            "Offline dictionary unavailable"
        LiterateDictionaryRepository.IndexState.Idle ->
            "사전 · Korean & English"
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .navigationBarsPadding()
    ) {
        MinimalOthersTopBar(
            title = "Dictionary",
            subtitle = subtitleText,
            onBackClick = onBackClick,
            backTestTag = "dictionary_back_btn"
        )

        // Search Bar
        Box(
            modifier = Modifier.fillMaxWidth(),
            contentAlignment = Alignment.Center
        ) {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = {
                    Text(
                        "Search Korean or English…",
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = "Search dictionary"
                    )
                },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(
                            onClick = { searchQuery = "" },
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("dictionary_clear_search_btn")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Clear search"
                            )
                        }
                    }
                },
                singleLine = true,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                keyboardActions = KeyboardActions(onSearch = { keyboard?.hide() }),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 760.dp)
                    .padding(horizontal = 16.dp, vertical = 10.dp)
                    .testTag("dictionary_search_input")
            )
        }

        HorizontalDivider(color = MinimalBorderSubtle, thickness = 1.dp)

        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentAlignment = Alignment.TopCenter
        ) {
            when (val st = indexState) {
                LiterateDictionaryRepository.IndexState.Idle,
                is LiterateDictionaryRepository.IndexState.Building -> {
                    val building = st as? LiterateDictionaryRepository.IndexState.Building
                    val count = building?.progressCount ?: 0
                    val total = building?.totalExpected ?: LiterateDictionaryRepository.EXPECTED_ENTRY_COUNT
                    val percent = (building?.progressPercent ?: 0).coerceIn(0, 100)
                    val phase = building?.phase ?: "Starting background indexing"
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .widthIn(max = 420.dp)
                            .padding(24.dp)
                            .testTag("dictionary_indexing_progress_view"),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "$percent%",
                            fontSize = 28.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.testTag("dictionary_indexing_percent")
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        LinearProgressIndicator(
                            progress = { percent / 100f },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(RoundedCornerShape(999.dp))
                                .testTag("dictionary_indexing_progress_bar")
                        )
                        Spacer(modifier = Modifier.height(14.dp))
                        Text(
                            text = phase,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "${"%,d".format(count)} / ${"%,d".format(total)} entries processed",
                            fontSize = 13.sp,
                            color = MinimalTextSecondary,
                            modifier = Modifier.testTag("dictionary_indexing_count")
                        )
                    }
                }

                is LiterateDictionaryRepository.IndexState.Error -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(24.dp),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "Could not open offline dictionary",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = st.message,
                            fontSize = 13.sp,
                            color = MinimalTextSecondary
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Button(
                            onClick = {
                                DictionaryIndexScheduler.enqueueIfNeeded(context, forceRetry = true)
                                scope.launch {
                                    if (LiterateDictionaryRepository.ensureReady(context)) {
                                        randomEntries = LiterateDictionaryRepository.getRandomEntries(context, limit = 15)
                                    }
                                }
                            },
                            modifier = Modifier.testTag("dictionary_retry_btn")
                        ) {
                            Text("Retry")
                        }
                    }
                }

                is LiterateDictionaryRepository.IndexState.Ready -> {
                    val trimmed = searchQuery.trim()
                    if (trimmed.isEmpty()) {
                        LazyColumn(
                            modifier = Modifier
                                .fillMaxSize()
                                .widthIn(max = 760.dp)
                                .testTag("dictionary_home_list"),
                            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            item(key = "random_words_header") {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 4.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "Random Words",
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = MinimalTextSecondary
                                    )
                                    IconButton(
                                        onClick = {
                                            val currentIds = randomEntries.mapTo(HashSet()) { it.id }
                                            scope.launch {
                                                val refreshed = LiterateDictionaryRepository.getRandomEntries(
                                                    context = context,
                                                    limit = 15,
                                                    excludeIds = currentIds
                                                )
                                                if (refreshed.isNotEmpty()) {
                                                    randomEntries = refreshed
                                                }
                                            }
                                        },
                                        modifier = Modifier
                                            .size(48.dp)
                                            .testTag("dictionary_random_btn")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Shuffle,
                                            contentDescription = "Shuffle random words",
                                            tint = ext.iconAccentFor(0, MaterialTheme.colorScheme.onSurfaceVariant),
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                }
                            }

                            itemsIndexed(
                                items = randomEntries,
                                key = { _, item -> "rnd_${item.id}" }
                            ) { idx, entry ->
                                DictionaryResultRow(
                                    entry = entry,
                                    colorIndex = idx,
                                    isSaved = "dict:${entry.id}" in savedIds,
                                    onSpeak = { viewModel.speakKorean(entry.speakText) },
                                    onToggleSave = { toggleBookmark(entry) },
                                    onClick = { selectedEntry = entry }
                                )
                            }
                        }
                    } else if (isSearching && searchResults.isEmpty()) {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator(modifier = Modifier.size(32.dp))
                        }
                    } else if (searchResults.isEmpty()) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(24.dp),
                            verticalArrangement = Arrangement.Center,
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "No dictionary matches for \"$trimmed\"",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Medium,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "Try a shorter Korean stem or English keyword.",
                                fontSize = 13.sp,
                                color = MinimalTextSecondary
                            )
                        }
                    } else {
                        LazyColumn(
                            modifier = Modifier
                                .fillMaxSize()
                                .widthIn(max = 760.dp)
                                .testTag("dictionary_results_list"),
                            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            item(key = "results_count") {
                                Text(
                                    text = "${searchResults.size}${if (searchResults.size >= 50) "+" else ""} results",
                                    fontSize = 12.sp,
                                    color = MinimalTextMuted,
                                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
                                )
                            }
                            itemsIndexed(
                                items = searchResults,
                                key = { _, item -> item.id }
                            ) { idx, entry ->
                                DictionaryResultRow(
                                    entry = entry,
                                    colorIndex = idx,
                                    isSaved = "dict:${entry.id}" in savedIds,
                                    onSpeak = { viewModel.speakKorean(entry.speakText) },
                                    onToggleSave = { toggleBookmark(entry) },
                                    onClick = { selectedEntry = entry }
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    // Word detail modal sheet
    val detail = selectedEntry
    if (detail != null) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { selectedEntry = null },
            sheetState = sheetState,
            containerColor = MaterialTheme.colorScheme.surface
        ) {
            DictionaryDetailSheetContent(
                entry = detail,
                isSaved = "dict:${detail.id}" in savedIds,
                onSpeak = { viewModel.speakKorean(detail.speakText) },
                onToggleSave = { toggleBookmark(detail) },
                onSearchTerm = { term ->
                    selectedEntry = null
                    searchQuery = term
                },
                onClose = { selectedEntry = null }
            )
        }
    }
}

@Composable
private fun DictionaryResultRow(
    entry: LiterateDictEntry,
    colorIndex: Int,
    isSaved: Boolean,
    onSpeak: () -> Unit,
    onToggleSave: () -> Unit,
    onClick: () -> Unit
) {
    val ext = LocalExtendedColors.current
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = ext.cardSurfaceFor(colorIndex, MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, ext.cardBorderFor(colorIndex, MinimalBorderSubtle)),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .testTag("dictionary_result_${entry.id}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 14.dp, end = 6.dp, top = 10.dp, bottom = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = entry.word,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold,
                        color = ext.cardContentFor(colorIndex, MaterialTheme.colorScheme.onSurface),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    if (entry.hasDistinctPronunciation) {
                        Text(
                            text = "[${entry.pronunciation}]",
                            fontSize = 12.sp,
                            color = ext.cardSecondaryContentFor(colorIndex, MinimalTextMuted),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = if (ext.solidColorfulButtons) {
                            ext.cardPillBgFor(colorIndex, MaterialTheme.colorScheme.surfaceVariant)
                        } else {
                            ext.accentAt(colorIndex).copy(alpha = 0.14f)
                        }
                    ) {
                        Text(
                            text = entry.posLabel,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = if (ext.solidColorfulButtons) {
                                ext.cardPillTextFor(colorIndex, MaterialTheme.colorScheme.onSurfaceVariant)
                            } else {
                                ext.iconAccentFor(colorIndex, MaterialTheme.colorScheme.onSurfaceVariant)
                            },
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }
                Text(
                    text = entry.shortDefinition,
                    fontSize = 13.5.sp,
                    color = ext.cardSecondaryContentFor(colorIndex, MinimalTextSecondary),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    lineHeight = 18.sp
                )
            }

            IconButton(
                onClick = onSpeak,
                modifier = Modifier.size(48.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.VolumeUp,
                    contentDescription = "Listen ${entry.word}",
                    tint = ext.cardIconFor(colorIndex, MaterialTheme.colorScheme.onSurfaceVariant),
                    modifier = Modifier.size(20.dp)
                )
            }
            IconButton(
                onClick = onToggleSave,
                modifier = Modifier.size(48.dp)
            ) {
                Icon(
                    imageVector = if (isSaved) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                    contentDescription = if (isSaved) "Remove bookmark" else "Bookmark word",
                    tint = if (ext.solidColorfulButtons) {
                        ext.cardContentFor(colorIndex, MaterialTheme.colorScheme.onSurface)
                    } else if (isSaved) {
                        ext.iconAccentFor(colorIndex, MaterialTheme.colorScheme.primary)
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    },
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun DictionaryDetailSheetContent(
    entry: LiterateDictEntry,
    isSaved: Boolean,
    onSpeak: () -> Unit,
    onToggleSave: () -> Unit,
    onSearchTerm: (String) -> Unit,
    onClose: () -> Unit
) {
    val ext = LocalExtendedColors.current
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp)
            .padding(bottom = 28.dp)
            .testTag("dictionary_detail_sheet"),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = entry.word,
                        fontSize = 32.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    if (entry.hom != null && entry.hom > 0) {
                        Text(
                            text = "${entry.hom}",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = MinimalTextMuted
                        )
                    }
                }
                if (entry.hasDistinctPronunciation) {
                    Text(
                        text = "[${entry.pronunciation}]",
                        fontSize = 15.sp,
                        color = MinimalTextSecondary
                    )
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    onClick = onSpeak,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("dictionary_detail_speak_btn")
                ) {
                    Icon(
                        imageVector = Icons.Default.VolumeUp,
                        contentDescription = "Listen pronunciation",
                        tint = ext.iconAccentFor(0, MaterialTheme.colorScheme.primary)
                    )
                }
                IconButton(
                    onClick = onToggleSave,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("dictionary_detail_save_btn")
                ) {
                    Icon(
                        imageVector = if (isSaved) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                        contentDescription = if (isSaved) "Remove bookmark" else "Save word",
                        tint = if (isSaved) ext.iconAccentFor(0, MaterialTheme.colorScheme.primary) else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            DictMetaChip(label = entry.posLabel, colorIndex = 0)
            entry.levelLabel?.let { DictMetaChip(label = it, colorIndex = 1) }
            if (entry.nrank != null) {
                DictMetaChip(label = "Rank #${entry.nrank}", colorIndex = 2)
            }
            if (entry.origin.isNotBlank()) {
                val kind = if (entry.originKind.isNotBlank()) "${entry.originKind}: " else ""
                DictMetaChip(label = "$kind${entry.origin}", colorIndex = 3)
            }
        }

        HorizontalDivider(color = MinimalBorderSubtle)

        DetailBlock(title = "Meaning") {
            Text(
                text = entry.definition.ifBlank { entry.krdictDefinition },
                fontSize = 16.sp,
                color = MaterialTheme.colorScheme.onSurface,
                lineHeight = 24.sp
            )
        }

        if (entry.krdictDefinition.isNotBlank() && entry.krdictDefinition != entry.definition) {
            DetailBlock(title = "Full Dictionary Definition") {
                Text(
                    text = entry.krdictDefinition,
                    fontSize = 14.sp,
                    color = MinimalTextSecondary,
                    lineHeight = 21.sp
                )
            }
        }

        if (entry.formsList.isNotEmpty()) {
            DetailBlock(title = "Forms & Variations") {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    entry.formsList.forEachIndexed { i, form ->
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = ext.cardSurfaceFor(i, MaterialTheme.colorScheme.surfaceVariant),
                            border = BorderStroke(1.dp, ext.cardBorderFor(i, MinimalBorderSubtle)),
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { onSearchTerm(form) }
                        ) {
                            Text(
                                text = form,
                                fontSize = 13.sp,
                                fontWeight = if (ext.solidColorfulButtons) FontWeight.SemiBold else FontWeight.Normal,
                                color = ext.cardContentFor(i, MaterialTheme.colorScheme.onSurface),
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                    }
                }
            }
        }

        if (entry.grammarPoint.isNotBlank()) {
            DetailBlock(title = "Grammar Note") {
                Text(
                    text = entry.grammarPoint,
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.onSurface,
                    lineHeight = 20.sp
                )
            }
        }

        if (entry.see.isNotBlank()) {
            DetailBlock(title = "See Also") {
                Text(
                    text = entry.see,
                    fontSize = 14.sp,
                    color = ext.iconAccentFor(0, MaterialTheme.colorScheme.primary),
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier.clickable { onSearchTerm(entry.see.substringBefore(',').trim()) }
                )
            }
        }

        Spacer(modifier = Modifier.height(4.dp))

        OutlinedButton(
            onClick = onClose,
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
        ) {
            Text("Close")
        }
    }
}

@Composable
private fun DetailBlock(
    title: String,
    content: @Composable () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(
            text = title,
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
            color = MinimalTextMuted
        )
        content()
    }
}

@Composable
private fun DictMetaChip(
    label: String,
    colorIndex: Int
) {
    val ext = LocalExtendedColors.current
    Surface(
        shape = RoundedCornerShape(8.dp),
        color = ext.accentAt(colorIndex).copy(alpha = 0.14f)
    ) {
        Text(
            text = label,
            fontSize = 11.5.sp,
            fontWeight = FontWeight.SemiBold,
            color = ext.iconAccentFor(colorIndex, MaterialTheme.colorScheme.onSurfaceVariant),
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
        )
    }
}
