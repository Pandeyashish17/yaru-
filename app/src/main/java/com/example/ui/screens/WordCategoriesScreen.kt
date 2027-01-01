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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.GrammarViewModel
import com.example.ui.components.depthScrollEffect
import com.example.ui.components.pressScale
import com.example.ui.components.rememberAppHaptics
import com.example.ui.components.rememberPersistentLazyListState
import com.example.ui.components.subtleScrollSpring
import com.example.ui.theme.LocalExtendedColors
import com.example.ui.theme.MinimalBorderSubtle
import com.example.ui.theme.MinimalTextSecondary

@Composable
fun WordCategoriesScreen(
    viewModel: GrammarViewModel,
    onSelectCategory: (String) -> Unit,
    onNavigateToBasicMeanings: () -> Unit,
    onNavigateToSearch: () -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler { onBackClick() }

    val categories = viewModel.vocabularyCategories

    val listState = rememberPersistentLazyListState(
        key = "word_categories_list",
        isReady = categories.isNotEmpty(),
        itemCount = 2 + categories.size
    )

    val ext = LocalExtendedColors.current
    Column(
        modifier = modifier
            .fillMaxSize()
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
                            text = "단어 카테고리",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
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

        com.example.ui.theme.ThemeAccentDivider(
            height = 1.5.dp,
            fallbackColor = MinimalBorderSubtle
        )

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
            item(key = "category_basic_meanings", contentType = "featured_category") {
                CategoryLargeCard(
                    emoji = "⭐",
                    title = "기초 표현",
                    colorIndex = 0,
                    listState = listState,
                    itemKey = "category_basic_meanings",
                    onClick = onNavigateToBasicMeanings,
                    testTag = "category_card_basic_meanings"
                )
            }

            // Standard categorized vocabulary
            itemsIndexed(
                items = categories,
                key = { _, cat -> cat.id },
                contentType = { _, _ -> "category_card" }
            ) { idx, cat ->
                CategoryLargeCard(
                    emoji = cat.emoji,
                    title = cat.koreanTitle,
                    colorIndex = idx + 1,
                    listState = listState,
                    itemKey = cat.id,
                    onClick = { onSelectCategory(cat.id) },
                    testTag = "category_card_${cat.id}"
                )
            }

            item(key = "categories_bottom_spacer", contentType = "spacer") {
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
    colorIndex: Int = 0,
    listState: LazyListState,
    itemKey: Any,
    onClick: () -> Unit,
    testTag: String
) {
    val ext = LocalExtendedColors.current
    val appHaptics = rememberAppHaptics()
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
                indication = LocalIndication.current
            ) {
                appHaptics(HapticFeedbackType.TextHandleMove)
                onClick()
            }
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
            Text(
                text = title,
                fontSize = 15.5.sp,
                fontWeight = FontWeight.SemiBold,
                color = ext.cardContentFor(colorIndex, MaterialTheme.colorScheme.onSurface),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )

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
