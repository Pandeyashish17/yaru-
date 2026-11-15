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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.BasicMeaningsCatalog
import com.example.model.BasicMeaningCategory
import com.example.ui.GrammarViewModel
import com.example.ui.theme.MinimalBorderSubtle
import com.example.ui.theme.MinimalTextSecondary

@Composable
fun BasicMeaningsCategoriesScreen(
    viewModel: GrammarViewModel,
    onNavigateToBatchim: () -> Unit,
    onSelectBasicMeaningCategory: (String) -> Unit,
    onSelectWordCategory: (String) -> Unit,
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

    val wordCategories = viewModel.vocabularyCategories

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Top Bar
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = MaterialTheme.colorScheme.surface
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(start = 12.dp, end = 12.dp, top = 16.dp, bottom = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    IconButton(
                        onClick = onBackClick,
                        modifier = Modifier.testTag("basic_meanings_hub_back_btn")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = MaterialTheme.colorScheme.onSurface
                        )
                    }

                    Text(
                        text = "기초 표현 (Basic Meanings)",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                IconButton(
                    onClick = onNavigateToSearch,
                    modifier = Modifier.size(38.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = "Search",
                        tint = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }

        HorizontalDivider(color = MinimalBorderSubtle, thickness = 1.dp)

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // ==========================================
            // SECTION 1: CORE BASIC MEANINGS (Batchim + Days, Numbers, Months, Dates, Time)
            // ==========================================
            item(key = "header_core_basic_meanings") {
                Text(
                    text = "기초 필수 표현 (Basic Expressions)",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 4.dp)
                )
            }

            // Batchim at the top of Basic Meanings
            item(key = "basic_batchim_card") {
                CategoryRowCard(
                    emoji = "🔤",
                    title = "받침 발음 규칙 (Batchim Rules)",
                    subtitle = "कोरियन अन्तिम व्यञ्जन (हल्न्त) उच्चारणका ७ मुख्य नियमहरू",
                    onClick = onNavigateToBatchim,
                    testTag = "basic_category_card_batchim"
                )
            }

            items(BasicMeaningsCatalog.CATEGORIES, key = { "basic_${it.id}" }) { category ->
                CategoryRowCard(
                    emoji = category.emoji,
                    title = category.title,
                    subtitle = category.subtitle,
                    onClick = { onSelectBasicMeaningCategory(category.id) },
                    testTag = "basic_category_card_${category.id}"
                )
            }

            // ==========================================
            // SECTION 2: TOPICAL WORD CATEGORIES (Subcategories from Words)
            // ==========================================
            item(key = "header_word_categories") {
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "주제별 단어 (Topic Vocabulary)",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 4.dp)
                )
            }

            items(wordCategories, key = { "word_cat_${it.id}" }) { cat ->
                CategoryRowCard(
                    emoji = cat.emoji,
                    title = "${cat.koreanTitle} (${cat.englishTitle})",
                    subtitle = cat.nepaliTitle,
                    onClick = { onSelectWordCategory(cat.id) },
                    testTag = "word_category_card_${cat.id}"
                )
            }

            // ==========================================
            // SECTION 3: EXTENDED WORD SUB-CATEGORIES
            // ==========================================
            item(key = "header_extended_categories") {
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "विस्तृत शब्दावली (Extended Vocabulary)",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 4.dp)
                )
            }

            // 0. Everyday Words (दैनिक शब्दहरू)
            item(key = "category_everyday_words") {
                CategoryRowCard(
                    emoji = "💬",
                    title = "दैनिक शब्दहरू (Everyday Words)",
                    onClick = onNavigateToEverydayWords,
                    testTag = "category_card_everyday_words"
                )
            }

            // 1. Antonyms (반대말)
            item(key = "category_antonyms") {
                CategoryRowCard(
                    emoji = "🔄",
                    title = "반대말 (Antonyms)",
                    onClick = onNavigateToAntonyms,
                    testTag = "category_card_antonyms"
                )
            }

            // 2. Synonyms (유의어 / 동의어)
            item(key = "category_synonyms") {
                CategoryRowCard(
                    emoji = "🤝",
                    title = "유의어 / 동의어 (Synonyms)",
                    onClick = onNavigateToSynonyms,
                    testTag = "category_card_synonyms"
                )
            }

            // 3. Verbs (동사 - Alphabetical order)
            item(key = "category_verbs") {
                CategoryRowCard(
                    emoji = "🏃",
                    title = "동사 (Verbs)",
                    onClick = onNavigateToVerbs,
                    testTag = "category_card_verbs"
                )
            }

            // 4. Homonyms (동음이의어)
            item(key = "category_homonyms") {
                CategoryRowCard(
                    emoji = "🎭",
                    title = "동음이의어 (Homonyms)",
                    onClick = onNavigateToHomonyms,
                    testTag = "category_card_homonyms"
                )
            }

            // 5. Multiple Meanings (다의어)
            item(key = "category_multi_meanings") {
                CategoryRowCard(
                    emoji = "📖",
                    title = "다의어 (Multiple Meanings)",
                    onClick = onNavigateToMultiMeanings,
                    testTag = "category_card_multi_meanings"
                )
            }

            // 6. Korean Counters (단위 명사)
            item(key = "category_korean_counters") {
                CategoryRowCard(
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

@Composable
private fun CategoryRowCard(
    emoji: String,
    title: String,
    subtitle: String = "",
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

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = title,
                        fontSize = 15.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    if (subtitle.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = subtitle,
                            fontSize = 12.sp,
                            color = MinimalTextSecondary
                        )
                    }
                }
            }

            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                contentDescription = null,
                tint = MinimalTextSecondary,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}
