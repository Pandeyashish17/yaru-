package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.GrammarViewModel
import com.example.ui.theme.MinimalBorderSubtle
import com.example.ui.theme.MinimalTextSecondary

@Composable
fun WordCategoriesScreen(
    viewModel: GrammarViewModel,
    onSelectCategory: (String) -> Unit,
    onNavigateToBasicMeanings: () -> Unit,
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

    val allWords by viewModel.allVocabularyWords.collectAsStateWithLifecycle()
    val categories = viewModel.vocabularyCategories
    val antonyms by viewModel.antonymsList.collectAsStateWithLifecycle()
    val synonyms by viewModel.synonymsList.collectAsStateWithLifecycle()
    val verbs by viewModel.verbsList.collectAsStateWithLifecycle()
    val homonyms by viewModel.homonymsList.collectAsStateWithLifecycle()
    val multiMeanings by viewModel.multiMeaningsList.collectAsStateWithLifecycle()

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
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
                        modifier = Modifier.testTag("word_categories_back_btn")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = MaterialTheme.colorScheme.onSurface
                        )
                    }

                    Spacer(modifier = Modifier.width(4.dp))

                    Column {
                        Text(
                            text = "Words (단어 카테고리)",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "${categories.size + 6} categories • ${allWords.size + verbs.size} words",
                            fontSize = 12.sp,
                            color = MinimalTextSecondary
                        )
                    }
                }

                IconButton(
                    onClick = onNavigateToSearch,
                    modifier = Modifier
                        .size(38.dp)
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
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Featured "Basic Meanings" category card
            item(key = "category_basic_meanings") {
                CategoryLargeCard(
                    emoji = "⭐",
                    title = "기초 표현 (Basic Meanings)",
                    nepaliTitle = "दिन, बार, १-१००, १ लाख-१० करोड, समय",
                    countText = "विशेष संकलन",
                    progressHint = "दिन / नम्बर / समय",
                    onClick = onNavigateToBasicMeanings,
                    testTag = "category_card_basic_meanings"
                )
            }

            // Standard categorized vocabulary
            items(categories, key = { it.id }) { cat ->
                val categoryWords = allWords.filter { it.categoryId == cat.id }
                val savedCount = categoryWords.count { it.isBookmarked }
                val totalCount = categoryWords.size

                CategoryLargeCard(
                    emoji = cat.emoji,
                    title = "${cat.koreanTitle} (${cat.englishTitle})",
                    nepaliTitle = cat.nepaliTitle,
                    countText = "$totalCount words",
                    progressHint = "$savedCount / $totalCount saved",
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

            // 1. Antonyms (반대말)
            item(key = "category_antonyms") {
                CategoryLargeCard(
                    emoji = "🔄",
                    title = "반대말 (Antonyms)",
                    nepaliTitle = "विपरीतार्थक शब्दहरू (उल्टो अर्थ दिने शब्द)",
                    countText = "${antonyms.size} pairs",
                    progressHint = "가다 ↔ 오다",
                    onClick = onNavigateToAntonyms,
                    testTag = "category_card_antonyms"
                )
            }

            // 2. Synonyms (유의어 / 동의어)
            item(key = "category_synonyms") {
                CategoryLargeCard(
                    emoji = "🤝",
                    title = "유의어 / 동의어 (Synonyms)",
                    nepaliTitle = "समानार्थक शब्दहरू (उस्तै अर्थ दिने शब्द)",
                    countText = "${synonyms.size} groups",
                    progressHint = "먹다 = 드시다",
                    onClick = onNavigateToSynonyms,
                    testTag = "category_card_synonyms"
                )
            }

            // 3. Verbs (동사 - Alphabetical order)
            item(key = "category_verbs") {
                CategoryLargeCard(
                    emoji = "🏃",
                    title = "동사 (Verbs Alphabetical)",
                    nepaliTitle = "क्रियाहरूको वर्णमाला सूची (ㄱ ~ ㅎ छनोट)",
                    countText = "${verbs.size} verbs",
                    progressHint = "वर्णमाला क्रम",
                    onClick = onNavigateToVerbs,
                    testTag = "category_card_verbs"
                )
            }

            // 4. Homonyms (동음이의어)
            item(key = "category_homonyms") {
                CategoryLargeCard(
                    emoji = "🎭",
                    title = "동음이의어 (Homonyms)",
                    nepaliTitle = "उस्तै सुनिने तर बिल्कुलै भिन्न अर्थ हुने शब्दहरू (जस्तै: 사다 = किन्नु / 싸다 = सस्तो हुनु / प्याक गर्नु, 배 = पेट / नाशपाती / जहाज)",
                    countText = "${homonyms.size} groups",
                    progressHint = "समान/उस्तै उच्चारण",
                    onClick = onNavigateToHomonyms,
                    testTag = "category_card_homonyms"
                )
            }

            // 5. Multiple Meanings (다의어)
            item(key = "category_multi_meanings") {
                CategoryLargeCard(
                    emoji = "📖",
                    title = "다의어 (Multiple Meanings)",
                    nepaliTitle = "एउटै शब्दका बहुअर्थ तथा प्रयोगका सन्दर्भहरू",
                    countText = "${multiMeanings.size} words",
                    progressHint = "विभिन्न सन्दर्भ",
                    onClick = onNavigateToMultiMeanings,
                    testTag = "category_card_multi_meanings"
                )
            }

            item {
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}

@Composable
private fun CategoryLargeCard(
    emoji: String,
    title: String,
    nepaliTitle: String,
    countText: String,
    progressHint: String,
    onClick: () -> Unit,
    testTag: String
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .testTag(testTag),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier.size(42.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(text = emoji, fontSize = 20.sp)
                    }
                }

                Column {
                    Text(
                        text = title,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "$nepaliTitle • $countText",
                        fontSize = 12.sp,
                        color = MinimalTextSecondary
                    )
                }
            }

            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surfaceVariant
            ) {
                Text(
                    text = progressHint,
                    fontSize = 11.sp,
                    color = MinimalTextSecondary,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                )
            }
        }
    }
}
