package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.DailyVerbCatalog
import com.example.model.GrammarItem
import com.example.ui.GrammarViewModel
import com.example.ui.components.GlobalSearchBarTrigger
import com.example.ui.components.depthScrollItem
import com.example.ui.components.depthScrollViewport
import com.example.ui.components.pressScale
import com.example.ui.components.rememberDepthScrollViewport
import com.example.ui.components.rememberNavScrollState
import com.example.ui.components.staggeredReveal
import com.example.ui.theme.LocalExtendedColors
import com.example.ui.theme.MinimalBorderSubtle
import com.example.ui.theme.MinimalTextMuted
import com.example.ui.theme.MinimalTextSecondary

@Composable
fun GrammarHubScreen(
    viewModel: GrammarViewModel,
    onNavigateToNounList: () -> Unit,
    onNavigateToParticles: () -> Unit = {},
    onNavigateToVerbList: () -> Unit,
    onNavigateToDailyVerbCombinations: () -> Unit = {},
    onNavigateToDetail: (GrammarItem) -> Unit,
    onNavigateToSearch: () -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler { onBackClick() }

    androidx.compose.runtime.LaunchedEffect(Unit) { viewModel.ensureGrammarLoaded() }

    val allGrammar by viewModel.allItems.collectAsStateWithLifecycle()
    val isGrammarLoaded by viewModel.isGrammarLoaded.collectAsStateWithLifecycle()

    val nounItems = remember(allGrammar) {
        allGrammar.filter { it.category.contains("Noun") }
    }
    val verbItems = remember(allGrammar) {
        allGrammar.filter { !it.category.contains("Noun") }
    }

    val ext = LocalExtendedColors.current
    Column(
        modifier = modifier
            .fillMaxSize()
            .navigationBarsPadding()
    ) {
        // Single, Clean Top Bar (White background, black text)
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
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("grammar_hub_back_btn")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = ext.iconAccentFor(0, MaterialTheme.colorScheme.onSurface)
                        )
                    }

                    Spacer(modifier = Modifier.width(4.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "문법",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "${allGrammar.size} patterns total",
                            fontSize = 12.sp,
                            color = MinimalTextSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                // Search Icon Button -> Opens dedicated search page
                IconButton(
                    onClick = onNavigateToSearch,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("grammar_hub_search_btn")
                ) {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = "Search all grammar",
                        tint = ext.iconAccentFor(2, MaterialTheme.colorScheme.onSurface),
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }

        com.example.ui.theme.ThemeAccentDivider(
            height = 1.5.dp,
            fallbackColor = MinimalBorderSubtle
        )

        // Main Content Area: Search trigger + Noun, Particles, and Verb cards
        val hubScrollState = rememberNavScrollState("grammar_hub_scroll")
        val depthHost = rememberDepthScrollViewport(hubScrollState)
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 760.dp)
                    .depthScrollViewport(depthHost)
                    .verticalScroll(hubScrollState)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
            // Full-width, clean Search Trigger -> goes to SearchScreen
            Box(modifier = Modifier.fillMaxWidth().depthScrollItem(depthHost)) {
                GlobalSearchBarTrigger(
                    onClick = onNavigateToSearch,
                    placeholder = "Search all patterns (은/는, 이/가, 기 때문에)...",
                    testTag = "grammar_hub_search_trigger"
                )
            }

            // Noun Card
            val nounSaved = nounItems.count { it.isBookmarked }
            Box(modifier = Modifier.fillMaxWidth().depthScrollItem(depthHost)) {
                GrammarCategoryCard(
                    title = "Noun",
                    subtitle = "नामसँग जोडिने कणहरू (N + 이/가, N + 은/는...)",
                    countText = when {
                        !isGrammarLoaded -> "Loading..."
                        nounSaved > 0 -> "${nounItems.size} patterns · $nounSaved saved"
                        else -> "${nounItems.size} patterns"
                    },
                    accentIndex = 0,
                    onClick = onNavigateToNounList,
                    testTag = "grammar_card_noun"
                )
            }

            // Particles Card (directly after Noun)
            Box(modifier = Modifier.fillMaxWidth().depthScrollItem(depthHost)) {
                GrammarCategoryCard(
                    title = "Particles",
                    subtitle = "पूर्ण कण मार्गदर्शिका (은/는, 이/가, 을/를, 에, 에서...)",
                    countText = "41 parts",
                    accentIndex = 1,
                    onClick = onNavigateToParticles,
                    testTag = "grammar_card_particles"
                )
            }

            // Verb Card
            val verbSaved = verbItems.count { it.isBookmarked }
            Box(modifier = Modifier.fillMaxWidth().depthScrollItem(depthHost)) {
                GrammarCategoryCard(
                    title = "Verb",
                    subtitle = "क्रियासँग जोडिने रूपहरू (V + 아/어/여요, 기 때문에...)",
                    countText = when {
                        !isGrammarLoaded -> "Loading..."
                        verbSaved > 0 -> "${verbItems.size} patterns · $verbSaved saved"
                        else -> "${verbItems.size} patterns"
                    },
                    accentIndex = 2,
                    onClick = onNavigateToVerbList,
                    testTag = "grammar_card_verb"
                )
            }

            // Verb Combinations Card (directly below Verb)
            Box(modifier = Modifier.fillMaxWidth().depthScrollItem(depthHost)) {
                GrammarCategoryCard(
                    title = "Verb Combinations",
                    subtitle = "१०० दैनिक क्रिया × सबै मिल्ने व्याकरण रूप र उदाहरण (규칙 · 불규칙)",
                    countText = "${DailyVerbCatalog.verbs.size} verbs · ${if (isGrammarLoaded) "${verbItems.size}" else "185"} patterns",
                    accentIndex = 3,
                    onClick = onNavigateToDailyVerbCombinations,
                    testTag = "grammar_card_daily_verbs"
                )
            }

            Spacer(modifier = Modifier.height(12.dp))
            }
        }
    }
}

@Composable
private fun GrammarCategoryCard(
    title: String,
    subtitle: String,
    countText: String,
    accentIndex: Int = 0,
    onClick: () -> Unit,
    testTag: String
) {
    val ext = LocalExtendedColors.current
    val cardInteraction = remember { MutableInteractionSource() }
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .staggeredReveal(index = accentIndex, key = testTag)
            .pressScale(cardInteraction, pressedScale = 0.978f)
            .clip(RoundedCornerShape(16.dp))
            .clickable(
                interactionSource = cardInteraction,
                indication = LocalIndication.current,
                onClick = onClick
            )
            .testTag(testTag),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = ext.cardSurfaceFor(accentIndex, MaterialTheme.colorScheme.surface)
        ),
        border = BorderStroke(
            if (ext.isMulticolor) 1.2.dp else 1.dp,
            ext.cardBorderFor(accentIndex, MaterialTheme.colorScheme.outline.copy(alpha = 0.9f))
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = ext.cardContentFor(accentIndex, MaterialTheme.colorScheme.onSurface)
                )

                Spacer(modifier = Modifier.height(4.dp))

                if (ext.isMulticolor) {
                    Surface(
                        color = ext.cardPillBgFor(accentIndex, MaterialTheme.colorScheme.surfaceVariant),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = countText,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = ext.cardPillTextFor(accentIndex, MinimalTextMuted),
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                        )
                    }
                } else {
                    Text(
                        text = countText,
                        fontSize = 12.5.sp,
                        color = MinimalTextMuted
                    )
                }

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = subtitle,
                    fontSize = 13.sp,
                    color = ext.cardSecondaryContentFor(accentIndex, MinimalTextSecondary),
                    lineHeight = 18.sp
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                contentDescription = null,
                tint = ext.cardIconFor(accentIndex, MinimalTextMuted),
                modifier = Modifier.size(18.dp)
            )
        }
    }
}
