package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.StudyProgressStore
import com.example.data.StudyWordEntry
import com.example.data.WordStudyLoader
import com.example.ui.GrammarViewModel
import com.example.ui.components.rememberPersistentLazyListState
import com.example.ui.theme.MinimalBorderSubtle
import com.example.ui.theme.MinimalTextMuted
import com.example.ui.theme.MinimalTextSecondary
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@Composable
fun AdverbsScreen(
    viewModel: GrammarViewModel,
    onOpenDetail: (String) -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    WordStudyListScreen(
        studyType = "adverbs",
        title = "Adverbs",
        searchPlaceholder = "Search e.g. 아주, 빨리, 아직",
        viewModel = viewModel,
        onOpenDetail = onOpenDetail,
        onBackClick = onBackClick,
        modifier = modifier
    )
}

@Composable
fun ConnectorsScreen(
    viewModel: GrammarViewModel,
    onOpenDetail: (String) -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    WordStudyListScreen(
        studyType = "connectors",
        title = "Connectors",
        searchPlaceholder = "Search e.g. 그리고, 그래서, 근데, 하지만",
        viewModel = viewModel,
        onOpenDetail = onOpenDetail,
        onBackClick = onBackClick,
        modifier = modifier
    )
}

@Composable
private fun WordStudyListScreen(
    studyType: String,
    title: String,
    searchPlaceholder: String,
    viewModel: GrammarViewModel,
    onOpenDetail: (String) -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler { onBackClick() }

    val context = LocalContext.current
    val entries by produceState<List<StudyWordEntry>?>(initialValue = null, context, studyType) {
        value = withContext(Dispatchers.IO) {
            if (studyType == "connectors") {
                WordStudyLoader.loadConnectors(context)
            } else {
                WordStudyLoader.loadAdverbs(context)
            }
        }
    }

    var showSearch by remember(studyType) {
        mutableStateOf(StudyProgressStore.getBoolean(context, "${studyType}_search_open", false))
    }
    var searchQuery by remember(studyType) {
        mutableStateOf(StudyProgressStore.getString(context, "${studyType}_query", ""))
    }

    val allItems = entries.orEmpty()
    val filteredItems = remember(allItems, searchQuery) {
        val q = searchQuery.trim()
        if (q.isEmpty()) {
            allItems
        } else {
            allItems.filter { item ->
                item.korean.contains(q, ignoreCase = true) ||
                    item.nepaliMeaning.contains(q, ignoreCase = true) ||
                    item.explanationNepali.contains(q, ignoreCase = true)
            }
        }
    }

    val listState = rememberPersistentLazyListState(
        key = "${studyType}_list",
        isReady = entries != null,
        itemCount = if (filteredItems.isEmpty()) 1 else filteredItems.size
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .navigationBarsPadding()
    ) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = MaterialTheme.colorScheme.surface
        ) {
            Column(modifier = Modifier.fillMaxWidth().statusBarsPadding()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        IconButton(
                            onClick = onBackClick,
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("${studyType}_back_btn")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Back",
                                tint = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = title,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    IconButton(
                        onClick = {
                            val nextOpen = !showSearch
                            if (!nextOpen) {
                                searchQuery = ""
                                StudyProgressStore.putString(context, "${studyType}_query", "")
                            }
                            showSearch = nextOpen
                            StudyProgressStore.putBoolean(context, "${studyType}_search_open", nextOpen)
                        },
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("${studyType}_search_toggle_btn")
                    ) {
                        Icon(
                            imageVector = if (showSearch) Icons.Default.Close else Icons.Default.Search,
                            contentDescription = if (showSearch) "Close search" else "Search",
                            tint = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                AnimatedVisibility(visible = showSearch) {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = {
                            searchQuery = it
                            StudyProgressStore.putString(context, "${studyType}_query", it)
                        },
                        placeholder = { Text(searchPlaceholder, fontSize = 14.sp) },
                        singleLine = true,
                        trailingIcon = {
                            if (searchQuery.isNotEmpty()) {
                                IconButton(onClick = {
                                    searchQuery = ""
                                    StudyProgressStore.putString(context, "${studyType}_query", "")
                                }) {
                                    Icon(Icons.Default.Close, contentDescription = "Clear search")
                                }
                            }
                        },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 16.dp, end = 16.dp, bottom = 12.dp)
                            .testTag("${studyType}_search_input")
                    )
                }
            }
        }

        HorizontalDivider(color = MinimalBorderSubtle, thickness = 1.dp)

        if (entries == null) {
            Box(
                modifier = Modifier.weight(1f).fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(32.dp)
                )
            }
        } else {
            Box(
                modifier = Modifier.weight(1f).fillMaxWidth(),
                contentAlignment = Alignment.TopCenter
            ) {
                LazyColumn(
                    state = listState,
                    modifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = 760.dp),
                    contentPadding = PaddingValues(bottom = 24.dp)
                ) {
                    if (filteredItems.isEmpty()) {
                        item(key = "${studyType}_empty") {
                            Text(
                                text = "कुनै शब्द भेटिएन।",
                                fontSize = 15.sp,
                                color = MinimalTextSecondary,
                                modifier = Modifier.padding(24.dp)
                            )
                        }
                    } else {
                        items(filteredItems, key = { it.id }) { item ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(MaterialTheme.colorScheme.surface)
                                    .clickable { onOpenDetail(item.id) }
                                    .padding(start = 20.dp, end = 8.dp, top = 16.dp, bottom = 16.dp)
                                    .testTag("${studyType}_row_${item.id}"),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = item.korean,
                                        fontSize = 19.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Spacer(modifier = Modifier.height(3.dp))
                                    Text(
                                        text = item.nepaliMeaning,
                                        fontSize = 14.sp,
                                        color = MinimalTextSecondary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }

                                IconButton(
                                    onClick = { viewModel.speakKorean(item.korean) },
                                    modifier = Modifier
                                        .size(48.dp)
                                        .testTag("${studyType}_speak_${item.id}")
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                                        contentDescription = "Speak ${item.korean}",
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                            HorizontalDivider(color = MinimalBorderSubtle, thickness = 1.dp)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun WordStudyDetailScreen(
    studyType: String,
    itemId: String,
    viewModel: GrammarViewModel,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler { onBackClick() }

    val context = LocalContext.current
    val entries by produceState<List<StudyWordEntry>?>(initialValue = null, context, studyType) {
        value = withContext(Dispatchers.IO) {
            if (studyType == "connectors") {
                WordStudyLoader.loadConnectors(context)
            } else {
                WordStudyLoader.loadAdverbs(context)
            }
        }
    }

    val item = remember(entries, itemId) {
        entries?.firstOrNull { it.id == itemId }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .navigationBarsPadding()
    ) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = MaterialTheme.colorScheme.surface
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 8.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onBackClick,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("${studyType}_detail_back_btn")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = MaterialTheme.colorScheme.onSurface
                    )
                }
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = item?.korean ?: if (studyType == "connectors") "Connector" else "Adverb",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        HorizontalDivider(color = MinimalBorderSubtle, thickness = 1.dp)

        if (entries == null) {
            Box(
                modifier = Modifier.weight(1f).fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(32.dp)
                )
            }
        } else if (item == null) {
            Box(
                modifier = Modifier.weight(1f).fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "शब्द भेटिएन।",
                    fontSize = 15.sp,
                    color = MinimalTextSecondary
                )
            }
        } else {
            val detailListState = rememberPersistentLazyListState(
                key = "${studyType}_detail_$itemId",
                isReady = true,
                itemCount = 2 + item.examples.size
            )
            Box(
                modifier = Modifier.weight(1f).fillMaxWidth(),
                contentAlignment = Alignment.TopCenter
            ) {
                LazyColumn(
                    state = detailListState,
                    modifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = 760.dp),
                    contentPadding = PaddingValues(bottom = 32.dp)
                ) {
                    item(key = "word_header") {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(MaterialTheme.colorScheme.surface)
                                .padding(horizontal = 20.dp, vertical = 22.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = item.korean,
                                    fontSize = 30.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.weight(1f)
                                )
                                IconButton(
                                    onClick = { viewModel.speakKorean(item.korean) },
                                    modifier = Modifier
                                        .size(48.dp)
                                        .testTag("${studyType}_detail_speak_word")
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                                        contentDescription = "Speak ${item.korean}",
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(24.dp)
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(6.dp))

                            Text(
                                text = item.nepaliMeaning,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurface
                            )

                            if (item.explanationNepali.isNotBlank()) {
                                Spacer(modifier = Modifier.height(10.dp))
                                Text(
                                    text = item.explanationNepali,
                                    fontSize = 15.sp,
                                    lineHeight = 23.sp,
                                    color = MinimalTextSecondary
                                )
                            }
                        }
                        HorizontalDivider(color = MinimalBorderSubtle, thickness = 1.dp)
                    }

                    if (item.examples.isNotEmpty()) {
                        item(key = "examples_label") {
                            Text(
                                text = "उदाहरणहरू (Examples)",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = MinimalTextMuted,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 20.dp, vertical = 12.dp)
                            )
                            HorizontalDivider(color = MinimalBorderSubtle, thickness = 1.dp)
                        }

                        items(item.examples, key = { it.korean }) { ex ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(MaterialTheme.colorScheme.surface)
                                    .clickable { viewModel.speakKorean(ex.korean) }
                                    .padding(start = 20.dp, end = 8.dp, top = 14.dp, bottom = 14.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = ex.korean,
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.Medium,
                                        lineHeight = 23.sp,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    if (ex.nepali.isNotBlank()) {
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            text = ex.nepali,
                                            fontSize = 13.5.sp,
                                            lineHeight = 20.sp,
                                            color = MinimalTextSecondary
                                        )
                                    }
                                }

                                IconButton(
                                    onClick = { viewModel.speakKorean(ex.korean) },
                                    modifier = Modifier.size(48.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                                        contentDescription = "Speak ${ex.korean}",
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                            HorizontalDivider(color = MinimalBorderSubtle, thickness = 1.dp)
                        }
                    }
                }
            }
        }
    }
}
