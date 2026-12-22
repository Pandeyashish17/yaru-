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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.BasicMeaningsCatalog
import com.example.ui.GrammarViewModel
import com.example.ui.components.rememberPersistentLazyListState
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
    val listState = rememberPersistentLazyListState(
        key = "basic_meanings_hub",
        isReady = true,
        itemCount = 13 + BasicMeaningsCatalog.CATEGORIES.size + wordCategories.size
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .navigationBarsPadding()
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
                    .padding(start = 8.dp, end = 12.dp, top = 12.dp, bottom = 10.dp),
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
                            .testTag("basic_meanings_hub_back_btn")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = MaterialTheme.colorScheme.onSurface
                        )
                    }

                    Text(
                        text = "Basic Meaning (기초 표현)",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                }

                IconButton(
                    onClick = onNavigateToSearch,
                    modifier = Modifier.size(48.dp)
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
            item(key = "basic_meanings_intro") {
                SectionIntroCard(
                    spec = SectionIntroSpec(
                        summaryNepali = "कोरियाली भाषा सुरु गर्दा र दैनिक जीवनमा सबैभन्दा पहिले चाहिने आधारभूत शब्द र तालिकाहरू (Basic Expressions & Vocabulary) यहाँ एकै ठाउँमा राखिएका छन्। बार, महिना, संख्या, समय, परिवार, क्रिया, समानार्थी शब्द (Synonyms), विपरीतार्थी शब्द (Antonyms) र सामान गन्ने एकाइ (Counters) सजिलै छानेर उच्चारण सुन्दै सिक्न सक्नुहुन्छ।",
                        examples = listOf(
                            SectionIntroExample("월요일 · 화요일 · 수요일", "सोमबार · मङ्गलबार · बुधबार (बार र समयका शब्द)।"),
                            SectionIntroExample("하나 / 일 · 둘 / 이", "Pure Korean र Sino-Korean दुवै संख्या प्रणाली।"),
                            SectionIntroExample("사다 ↔ 팔다", "किन्नु ↔ बेच्नु (दैनिक विपरीतार्थी शब्दजोडी)।"),
                            SectionIntroExample("한 개 · 두 명 · 세 잔", "१ वटा · २ जना · ३ कप (गन्ने एकाइ — Counters)।")
                        ),
                        testTag = "basic_meanings_intro_card"
                    )
                )
            }

            // Section 1: Core Basic Meanings
            item(key = "header_core_basic_meanings") {
                SectionLabel(text = "Basic Expressions (기초 필수 표현)")
            }

            item(key = "basic_batchim_card") {
                CategoryRowCard(
                    title = "받침 발음 규칙 (Batchim Rules)",
                    subtitle = "7 final consonant rules",
                    onClick = onNavigateToBatchim,
                    testTag = "basic_category_card_batchim"
                )
            }

            items(BasicMeaningsCatalog.CATEGORIES, key = { "basic_${it.id}" }) { category ->
                CategoryRowCard(
                    title = category.title,
                    subtitle = category.subtitle,
                    onClick = { onSelectBasicMeaningCategory(category.id) },
                    testTag = "basic_category_card_${category.id}"
                )
            }

            // Section 2: Topic Vocabulary Categories
            item(key = "header_word_categories") {
                Spacer(modifier = Modifier.height(8.dp))
                SectionLabel(text = "Topic Vocabulary (주제별 단어)")
            }

            items(wordCategories, key = { "word_cat_${it.id}" }) { cat ->
                CategoryRowCard(
                    title = "${cat.koreanTitle} (${cat.englishTitle})",
                    subtitle = cat.nepaliTitle,
                    onClick = { onSelectWordCategory(cat.id) },
                    testTag = "word_category_card_${cat.id}"
                )
            }

            // Section 3: Extended Vocabulary
            item(key = "header_extended_categories") {
                Spacer(modifier = Modifier.height(8.dp))
                SectionLabel(text = "Extended Vocabulary (विस्तृत शब्दावली)")
            }

            item(key = "category_everyday_words") {
                CategoryRowCard(
                    title = "दैनिक शब्दहरू (Everyday Words)",
                    onClick = onNavigateToEverydayWords,
                    testTag = "category_card_everyday_words"
                )
            }

            item(key = "category_antonyms") {
                CategoryRowCard(
                    title = "반대말 (Antonyms)",
                    onClick = onNavigateToAntonyms,
                    testTag = "category_card_antonyms"
                )
            }

            item(key = "category_synonyms") {
                CategoryRowCard(
                    title = "유의어 / 동의어 (Synonyms)",
                    onClick = onNavigateToSynonyms,
                    testTag = "category_card_synonyms"
                )
            }

            item(key = "category_verbs") {
                CategoryRowCard(
                    title = "동사 (Verbs)",
                    onClick = onNavigateToVerbs,
                    testTag = "category_card_verbs"
                )
            }

            item(key = "category_homonyms") {
                CategoryRowCard(
                    title = "동음이의어 (Homonyms)",
                    onClick = onNavigateToHomonyms,
                    testTag = "category_card_homonyms"
                )
            }

            item(key = "category_multi_meanings") {
                CategoryRowCard(
                    title = "다의어 (Multiple Meanings)",
                    onClick = onNavigateToMultiMeanings,
                    testTag = "category_card_multi_meanings"
                )
            }

            item(key = "category_korean_counters") {
                CategoryRowCard(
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
private fun SectionLabel(text: String) {
    Text(
        text = text,
        fontSize = 13.sp,
        fontWeight = FontWeight.SemiBold,
        color = MinimalTextSecondary,
        modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
    )
}

@Composable
private fun CategoryRowCard(
    title: String,
    subtitle: String = "",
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
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    fontSize = 15.5.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                if (subtitle.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = subtitle,
                        fontSize = 12.sp,
                        color = MinimalTextSecondary,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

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
