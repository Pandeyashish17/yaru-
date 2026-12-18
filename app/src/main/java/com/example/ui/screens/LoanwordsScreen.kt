package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.LoanwordCategory
import com.example.data.OthersContentLoader
import com.example.data.StudyProgressStore
import com.example.ui.GrammarViewModel
import com.example.ui.components.rememberPersistentLazyListState
import com.example.ui.theme.MinimalBorderSubtle
import com.example.ui.theme.MinimalTextSecondary
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

private fun cleanSpeakableKorean(raw: String): String {
    return raw.substringBefore("/").substringBefore("(").trim()
}

@Composable
fun LoanwordsScreen(
    viewModel: GrammarViewModel,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler { onBackClick() }
    val context = LocalContext.current
    val categories by produceState<List<LoanwordCategory>?>(initialValue = null, context) {
        value = withContext(Dispatchers.IO) { OthersContentLoader.loadLoanwords(context) }
    }
    var searchOpen by remember {
        mutableStateOf(StudyProgressStore.getBoolean(context, "loan_search_open", false))
    }
    var searchQuery by remember {
        mutableStateOf(StudyProgressStore.getString(context, "loan_query", ""))
    }
    var selectedCatId by remember {
        mutableStateOf(StudyProgressStore.getString(context, "loan_selected_cat", "all").ifBlank { "all" })
    }
    var expandedKey by remember {
        val saved = StudyProgressStore.getStringOrNull(context, "loan_expanded")
        mutableStateOf(saved?.takeIf { it.isNotEmpty() })
    }

    val filterTabs = remember {
        listOf(
            "all" to "All",
            "lk_food" to "Food",
            "lk_transport_places" to "Places",
            "lk_tech_home" to "Tech",
            "lk_tricky_konglish" to "Konglish",
            "lk_clothes_daily" to "Daily",
            "lk_work_office" to "Work",
            "lk_health_sports" to "Sports"
        )
    }

    val displayedItems = remember(categories, selectedCatId, searchQuery) {
        val list = categories ?: return@remember emptyList()
        val catFiltered = if (selectedCatId == "all") list else list.filter { it.id == selectedCatId }
        val q = searchQuery.trim().lowercase()
        catFiltered.flatMap { cat ->
            cat.items.filter {
                q.isEmpty() ||
                    it.korean.lowercase().contains(q) ||
                    it.origin.lowercase().contains(q) ||
                    it.nepali.lowercase().contains(q)
            }.map { cat.id to it }
        }
    }

    val listState = rememberPersistentLazyListState(
        key = "loan_list_$selectedCatId",
        isReady = categories != null,
        itemCount = displayedItems.size
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .navigationBarsPadding()
    ) {
        MinimalOthersTopBar(
            title = "Loanwords & Konglish (외래어)",
            onBackClick = onBackClick,
            backTestTag = "loanwords_back_btn"
        ) {
            IconButton(
                onClick = {
                    val nextOpen = !searchOpen
                    if (!nextOpen) {
                        searchQuery = ""
                        StudyProgressStore.putString(context, "loan_query", "")
                    }
                    searchOpen = nextOpen
                    StudyProgressStore.putBoolean(context, "loan_search_open", nextOpen)
                },
                modifier = Modifier
                    .size(48.dp)
                    .testTag("loanwords_search_toggle")
            ) {
                Icon(
                    imageVector = if (searchOpen) Icons.Default.Close else Icons.Default.Search,
                    contentDescription = "Search loanwords",
                    tint = MaterialTheme.colorScheme.onSurface
                )
            }
        }

        AnimatedVisibility(visible = searchOpen) {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = {
                    searchQuery = it
                    StudyProgressStore.putString(context, "loan_query", it)
                },
                placeholder = { Text("Search e.g. 커피, 노트북, 원룸") },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
                    .testTag("loanwords_search_input")
            )
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            filterTabs.forEach { (id, label) ->
                val isSelected = selectedCatId == id
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, if (isSelected) MaterialTheme.colorScheme.primary else MinimalBorderSubtle),
                    modifier = Modifier
                        .defaultMinSize(minHeight = 48.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .clickable {
                            selectedCatId = id
                            StudyProgressStore.putString(context, "loan_selected_cat", id)
                        }
                        .testTag("loanword_filter_$id")
                ) {
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
                        Text(
                            text = label,
                            fontSize = 13.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                            color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }
        HorizontalDivider(color = MinimalBorderSubtle, thickness = 1.dp)

        if (categories == null) {
            CenteredLoader(Modifier.weight(1f))
        } else {
            Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.TopCenter) {
                LazyColumn(
                    state = listState,
                    modifier = Modifier.fillMaxSize().widthIn(max = 760.dp),
                    contentPadding = PaddingValues(bottom = 24.dp)
                ) {
                    items(displayedItems, key = { (catId, item) -> "${catId}_${item.korean}" }) { (catId, item) ->
                        val rowKey = "${catId}_${item.korean}"
                        val isExpanded = expandedKey == rowKey
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(MaterialTheme.colorScheme.surface)
                                .clickable {
                                    val nextExpanded = if (isExpanded) null else rowKey
                                    expandedKey = nextExpanded
                                    StudyProgressStore.putString(context, "loan_expanded", nextExpanded ?: "")
                                }
                                .padding(start = 20.dp, end = 8.dp, top = 14.dp, bottom = 14.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "${item.korean} · ${item.origin}",
                                        fontSize = 16.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = item.nepali,
                                        fontSize = 13.5.sp,
                                        color = MinimalTextSecondary
                                    )
                                }
                                IconButton(
                                    onClick = { viewModel.speakKorean(cleanSpeakableKorean(item.korean)) },
                                    modifier = Modifier.size(48.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                                        contentDescription = "Speak word",
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }

                            AnimatedVisibility(visible = isExpanded) {
                                Column(modifier = Modifier.padding(top = 10.dp)) {
                                    HorizontalDivider(color = MinimalBorderSubtle)
                                    Spacer(modifier = Modifier.height(4.dp))
                                    CleanExampleRow(
                                        korean = item.exampleKorean,
                                        nepali = item.exampleNepali,
                                        onSpeak = { viewModel.speakKorean(item.exampleKorean) }
                                    )
                                }
                            }
                        }
                        HorizontalDivider(color = MinimalBorderSubtle, thickness = 1.dp)
                    }
                }
            }
        }
    }
}
