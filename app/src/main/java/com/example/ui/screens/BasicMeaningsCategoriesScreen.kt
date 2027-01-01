package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.itemsIndexed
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
import androidx.compose.runtime.remember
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
import com.example.ui.components.depthScrollEffect
import com.example.ui.components.pressScale
import com.example.ui.components.rememberPersistentLazyListState
import com.example.ui.components.subtleScrollSpring
import com.example.ui.theme.LocalExtendedColors
import com.example.ui.theme.MinimalBorderSubtle
import com.example.ui.theme.MinimalTextSecondary
import com.example.ui.theme.ThemeAccentDivider
import com.example.ui.theme.appThemeBackground

@Composable
fun BasicMeaningsCategoriesScreen(
    viewModel: GrammarViewModel,
    onSelectBasicMeaningCategory: (String) -> Unit,
    onSelectWordCategory: (String) -> Unit,
    onNavigateToSearch: () -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler { onBackClick() }

    val wordCategories = viewModel.vocabularyCategories
    val listState = rememberPersistentLazyListState(
        key = "basic_meanings_hub",
        isReady = true,
        itemCount = 4 + BasicMeaningsCatalog.CATEGORIES.size + wordCategories.size
    )

    val ext = LocalExtendedColors.current
    Column(
        modifier = modifier
            .fillMaxSize()
            .appThemeBackground()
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
                            tint = ext.iconAccentFor(0, MaterialTheme.colorScheme.onSurface)
                        )
                    }

                    Text(
                        text = "기초 표현",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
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
                            tint = ext.iconAccentFor(2, MaterialTheme.colorScheme.onSurface),
                            modifier = Modifier.size(20.dp)
                        )
                }
            }
        }

        ThemeAccentDivider(
            height = 1.5.dp,
            fallbackColor = MinimalBorderSubtle
        )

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
                        summaryNepali = "कोरियाली भाषा सुरु गर्दा र दैनिक जीवनमा सबैभन्दा पहिले चाहिने आधारभूत अभिव्यक्ति र विषयगत शब्दहरू (Basic Expressions & Topic Vocabulary) यहाँ एकै ठाउँमा राखिएका छन्। बार, महिना, संख्या, समय र दैनिक विषयका शब्दहरू सजिलै छानेर उच्चारण सुन्दै सिक्न सक्नुहुन्छ।",
                        examples = listOf(
                            SectionIntroExample("월요일 · 화요일 · 수요일", "सोमबार · मङ्गलबार · बुधबार (बार र समयका शब्द)।"),
                            SectionIntroExample("하나 / 일 · 둘 / 이", "Pure Korean र Sino-Korean दुवै संख्या प्रणाली।")
                        ),
                        testTag = "basic_meanings_intro_card"
                    )
                )
            }

            // Section 1: Core Basic Meanings
            item(key = "header_core_basic_meanings") {
                SectionLabel(text = "기초 필수 표현", accentIndex = 0)
            }

            itemsIndexed(BasicMeaningsCatalog.CATEGORIES, key = { _, it -> "basic_${it.id}" }) { idx, category ->
                CategoryRowCard(
                    title = category.koreanTitle,
                    subtitle = category.subtitle,
                    colorIndex = idx,
                    listState = listState,
                    itemKey = "basic_${category.id}",
                    onClick = { onSelectBasicMeaningCategory(category.id) },
                    testTag = "basic_category_card_${category.id}"
                )
            }

            // Section 2: Topic Vocabulary Categories
            item(key = "header_word_categories") {
                Spacer(modifier = Modifier.height(8.dp))
                SectionLabel(text = "주제별 단어", accentIndex = 3)
            }

            itemsIndexed(wordCategories, key = { _, it -> "word_cat_${it.id}" }) { idx, cat ->
                CategoryRowCard(
                    title = cat.koreanTitle,
                    subtitle = cat.nepaliTitle,
                    colorIndex = BasicMeaningsCatalog.CATEGORIES.size + idx,
                    listState = listState,
                    itemKey = "word_cat_${cat.id}",
                    onClick = { onSelectWordCategory(cat.id) },
                    testTag = "word_category_card_${cat.id}"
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
private fun SectionLabel(
    text: String,
    accentIndex: Int = 0
) {
    val ext = LocalExtendedColors.current
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
    ) {
        if (ext.isMulticolor) {
            Box(
                modifier = Modifier
                    .width(4.dp)
                    .height(14.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(ext.accentAt(accentIndex))
            )
        }
        Text(
            text = text,
            fontSize = 13.5.sp,
            fontWeight = FontWeight.Bold,
            color = ext.textAccentFor(accentIndex, MinimalTextSecondary)
        )
    }
}

@Composable
private fun CategoryRowCard(
    title: String,
    subtitle: String = "",
    colorIndex: Int = 0,
    listState: LazyListState,
    itemKey: Any,
    onClick: () -> Unit,
    testTag: String
) {
    val ext = LocalExtendedColors.current
    val cardInteraction = remember { MutableInteractionSource() }
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .depthScrollEffect(listState = listState, itemKey = itemKey)
            .subtleScrollSpring(key = testTag)
            .pressScale(cardInteraction, pressedScale = 0.945f)
            .clip(RoundedCornerShape(16.dp))
            .clickable(
                interactionSource = cardInteraction,
                indication = LocalIndication.current,
                onClick = onClick
            )
            .testTag(testTag),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = ext.cardSurfaceFor(colorIndex, MaterialTheme.colorScheme.surface)
        ),
        border = BorderStroke(
            if (ext.isMulticolor) 1.2.dp else 1.dp,
            ext.cardBorderFor(colorIndex, MaterialTheme.colorScheme.outline.copy(alpha = 0.9f))
        ),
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
                    color = ext.cardContentFor(colorIndex, MaterialTheme.colorScheme.onSurface),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                if (subtitle.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = subtitle,
                        fontSize = 12.sp,
                        color = ext.cardSecondaryContentFor(colorIndex, MinimalTextSecondary),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Spacer(modifier = Modifier.width(8.dp))

            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                contentDescription = null,
                tint = ext.cardIconFor(colorIndex, MinimalTextSecondary),
                modifier = Modifier.size(18.dp)
            )
        }
    }
}
