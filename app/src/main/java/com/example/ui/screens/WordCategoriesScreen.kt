package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.GrammarViewModel
import com.example.ui.components.rememberPersistentLazyListState
import com.example.ui.theme.MinimalBorderSubtle
import com.example.ui.theme.MinimalTextSecondary

@Composable
fun WordCategoriesScreen(
    viewModel: GrammarViewModel,
    onSelectCategory: (String) -> Unit,
    onNavigateToBasicMeanings: () -> Unit,
    onNavigateToCounters: () -> Unit,
    onNavigateToEverydayWords: () -> Unit,
    onNavigateToAntonyms: () -> Unit,
    onNavigateToSynonyms: () -> Unit,
    onNavigateToVerbs: () -> Unit,
    onNavigateToHomonyms: () -> Unit,
    onNavigateToMultiMeanings: () -> Unit,
    onNavigateToSearch: () -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler { onBackClick() }

    androidx.compose.runtime.LaunchedEffect(Unit) { viewModel.ensureAllExtendedWordsLoaded() }

    val allWords by viewModel.allVocabularyWords.collectAsStateWithLifecycle()
    val categories = viewModel.vocabularyCategories
    val antonyms by viewModel.antonymsList.collectAsStateWithLifecycle()
    val synonyms by viewModel.synonymsList.collectAsStateWithLifecycle()
    val verbs by viewModel.verbsList.collectAsStateWithLifecycle()
    val homonyms by viewModel.homonymsList.collectAsStateWithLifecycle()
    val multiMeanings by viewModel.multiMeaningsList.collectAsStateWithLifecycle()

    val listState = rememberPersistentLazyListState(
        key = "word_categories_list",
        isReady = categories.isNotEmpty(),
        itemCount = 10 + categories.size
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .navigationBarsPadding()
    ) {
        // Top Bar with Back Arrow & Search Icon
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = MaterialTheme.colorScheme.surface
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(start = 12.dp, end = 12.dp, top = 16.dp, bottom = 10.dp),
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
                            .testTag("word_categories_back_btn")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = MaterialTheme.colorScheme.onSurface
                        )
                    }

                    Spacer(modifier = Modifier.width(4.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Words (단어 카테고리)",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                IconButton(
                    onClick = onNavigateToSearch,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("word_categories_search_btn")
                ) {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = "Search all words & grammar",
                        tint = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }

        HorizontalDivider(color = MinimalBorderSubtle, thickness = 1.dp)

        // Category Cards List
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentAlignment = Alignment.TopCenter
        ) {
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 760.dp),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
            // Featured "Basic Meanings" category card
            item(key = "category_basic_meanings") {
                CategoryLargeCard(
                    emoji = "⭐",
                    title = "기초 표현 (Basic Meanings)",
                    onClick = onNavigateToBasicMeanings,
                    testTag = "category_card_basic_meanings"
                )
            }

            // Standard categorized vocabulary
            items(categories, key = { it.id }) { cat ->
                CategoryLargeCard(
                    emoji = cat.emoji,
                    title = "${cat.koreanTitle} (${cat.englishTitle})",
                    onClick = { onSelectCategory(cat.id) },
                    testTag = "category_card_${cat.id}"
                )
            }

            // ==========================================
            // EXTENDED WORD CATEGORIES (After All Categories)
            // ==========================================
            item(key = "header_extended_categories") {
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 4.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "विस्तृत शब्दावली (Extended Vocabulary)",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }

            // 0. Everyday Words (दैनिक शब्दहरू)
            item(key = "category_everyday_words") {
                CategoryLargeCard(
                    emoji = "💬",
                    title = "दैनिक शब्दहरू (Everyday Words)",
                    onClick = onNavigateToEverydayWords,
                    testTag = "category_card_everyday_words"
                )
            }

            // 1. Antonyms (반대말)
            item(key = "category_antonyms") {
                CategoryLargeCard(
                    emoji = "🔄",
                    title = "반대말 (Antonyms)",
                    onClick = onNavigateToAntonyms,
                    testTag = "category_card_antonyms"
                )
            }

            // 2. Synonyms (유의어 / 동의어)
            item(key = "category_synonyms") {
                CategoryLargeCard(
                    emoji = "🤝",
                    title = "유의어 / 동의어 (Synonyms)",
                    onClick = onNavigateToSynonyms,
                    testTag = "category_card_synonyms"
                )
            }

            // 3. Verbs (동사 - Alphabetical order)
            item(key = "category_verbs") {
                CategoryLargeCard(
                    emoji = "🏃",
                    title = "동사 (Verbs)",
                    onClick = onNavigateToVerbs,
                    testTag = "category_card_verbs"
                )
            }

            // 4. Homonyms (동음이의어)
            item(key = "category_homonyms") {
                CategoryLargeCard(
                    emoji = "🎭",
                    title = "동음이의어 (Homonyms)",
                    onClick = onNavigateToHomonyms,
                    testTag = "category_card_homonyms"
                )
            }

            // 5. Multiple Meanings (다의어)
            item(key = "category_multi_meanings") {
                CategoryLargeCard(
                    emoji = "📖",
                    title = "다의어 (Multiple Meanings)",
                    onClick = onNavigateToMultiMeanings,
                    testTag = "category_card_multi_meanings"
                )
            }

            // 6. Korean Counters (단위 명사) - Separate Category
            item(key = "category_korean_counters") {
                CategoryLargeCard(
                    emoji = "🔢",
                    title = "단위 명사 (Counters)",
                    onClick = onNavigateToCounters,
                    testTag = "category_card_counters"
                )
            }

            item {
                Spacer(modifier = Modifier.height(16.dp))
            }
            }
        }
    }
}

@Composable
private fun CategoryLargeCard(
    @Suppress("UNUSED_PARAMETER") emoji: String,
    title: String,
    onClick: () -> Unit,
    testTag: String
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .testTag(testTag),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.9f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 13.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = title,
                fontSize = 15.5.sp,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )

            Spacer(modifier = Modifier.width(8.dp))

            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                contentDescription = null,
                tint = MinimalTextSecondary,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}
