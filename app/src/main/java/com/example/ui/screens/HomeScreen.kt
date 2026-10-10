package com.example.ui.screens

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
import androidx.compose.foundation.Image
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import com.example.R
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Forum
import androidx.compose.material.icons.filled.Hearing
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Spellcheck
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.GrammarViewModel
import com.example.ui.components.AppFooter
import com.example.ui.theme.MinimalBorderSubtle
import com.example.ui.theme.MinimalTextMuted
import com.example.ui.theme.MinimalTextSecondary

@Composable
fun HomeScreen(
    viewModel: GrammarViewModel,
    onNavigateToWords: () -> Unit,
    onNavigateToGrammar: () -> Unit,
    onNavigateToBasicMeanings: () -> Unit,
    onNavigateToBatchim: () -> Unit,
    onNavigateToCounters: () -> Unit,
    onNavigateToBookMeanings: () -> Unit,
    onNavigateToBooks: () -> Unit,
    onNavigateToPhrases: () -> Unit,
    onNavigateToIrregularVerbs: () -> Unit,
    onNavigateToSaved: () -> Unit,
    onNavigateToSearch: () -> Unit,
    modifier: Modifier = Modifier
) {
    val words by viewModel.allVocabularyWords.collectAsStateWithLifecycle()
    val grammarItems by viewModel.allItems.collectAsStateWithLifecycle()

    val savedWordsCount = words.count { it.isBookmarked }
    val savedGrammarCount = grammarItems.count { it.isBookmarked }
    val totalSaved = savedWordsCount + savedGrammarCount

    val scrollState = rememberScrollState()

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .padding(start = 20.dp, end = 20.dp, top = 20.dp, bottom = 12.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .verticalScroll(scrollState),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // 1. Top Header Area
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "안녕하세요 👋",
                        fontSize = 13.sp,
                        color = MinimalTextSecondary,
                        fontWeight = FontWeight.Medium
                    )

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        // Search Shortcut
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            border = BorderStroke(1.dp, MinimalBorderSubtle),
                            modifier = Modifier
                                .clip(RoundedCornerShape(20.dp))
                                .clickable(onClick = onNavigateToSearch)
                                .testTag("home_search_shortcut_btn")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Search,
                                    contentDescription = "Search",
                                    tint = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.size(15.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "Search",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }

                        // Saved Bookmark Shortcut with count
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            border = BorderStroke(1.dp, MinimalBorderSubtle),
                            modifier = Modifier
                                .clip(RoundedCornerShape(20.dp))
                                .clickable(onClick = onNavigateToSaved)
                                .testTag("home_saved_button")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = if (totalSaved > 0) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                                    contentDescription = "Saved Items",
                                    tint = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.size(15.dp)
                                )
                                if (totalSaved > 0) {
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = "$totalSaved",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "무엇을 배울까요?",
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Text(
                            text = "야르! कोरियाली भाषा अध्ययन",
                            fontSize = 12.sp,
                            color = MinimalTextSecondary
                        )
                    }

                    Surface(
                        modifier = Modifier.size(52.dp),
                        shape = CircleShape,
                        color = Color.White,
                        border = BorderStroke(1.5.dp, Color(0xFFFFD54F)),
                        shadowElevation = 3.dp
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.img_mascot_logo),
                            contentDescription = "야르! Mascot",
                            modifier = Modifier
                                .fillMaxSize()
                                .clip(CircleShape),
                            contentScale = ContentScale.Crop
                        )
                    }
                }
            }

            // 2. Dedicated Search Bar Button
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .clickable(onClick = onNavigateToSearch)
                    .testTag("home_search_bar_btn")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = "Search",
                        tint = MinimalTextSecondary,
                        modifier = Modifier.size(19.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = "Search all words & grammar (सबै खोज्नुहोस्)...",
                        fontSize = 13.sp,
                        color = MinimalTextMuted
                    )
                }
            }

            // 1. Book (교재) Card
            HomeStudyCard(
                title = "Book (교재)",
                icon = Icons.Default.PictureAsPdf,
                onClick = onNavigateToBooks,
                testTag = "home_card_books"
            )

            // 2. Batchim (받침) Card
            HomeStudyCard(
                title = "Batchim (받침)",
                icon = Icons.Default.Hearing,
                onClick = onNavigateToBatchim,
                testTag = "home_card_batchim"
            )

            // 3. Basic Meanings Card
            HomeStudyCard(
                title = "Basic Meanings (기초 표현)",
                icon = Icons.Default.DateRange,
                onClick = onNavigateToBasicMeanings,
                testTag = "home_card_basic_meanings"
            )

            // 3. Words Card
            HomeStudyCard(
                title = "Words (단어)",
                icon = Icons.Default.Translate,
                onClick = onNavigateToWords,
                testTag = "home_card_words"
            )

            // 4. Grammar Card
            HomeStudyCard(
                title = "Grammar (문법)",
                icon = Icons.AutoMirrored.Filled.MenuBook,
                onClick = onNavigateToGrammar,
                testTag = "home_card_grammar"
            )

            // 5. Book Meanings Card
            HomeStudyCard(
                title = "Book Meanings (교재 단어)",
                icon = Icons.Default.AutoStories,
                onClick = onNavigateToBookMeanings,
                testTag = "home_card_book_meanings"
            )

            // 6. Counters Card
            HomeStudyCard(
                title = "काउन्टर (Counters / 단위 명사)",
                icon = Icons.Default.Calculate,
                onClick = onNavigateToCounters,
                testTag = "home_card_counters"
            )

            // 7. Irregular Verbs (불규칙 동사) Card
            HomeStudyCard(
                title = "Irregular Verbs (불규칙 동사)",
                icon = Icons.Default.Spellcheck,
                onClick = onNavigateToIrregularVerbs,
                testTag = "home_card_irregular_verbs"
            )

            // 8. Phrases (वाक्यांशहरू) Card
            HomeStudyCard(
                title = "Phrases (वाक्यांशहरू)",
                icon = Icons.Default.Forum,
                onClick = onNavigateToPhrases,
                testTag = "home_card_phrases"
            )

            Spacer(modifier = Modifier.height(16.dp))
        }

        // Clean Footer pinned to bottom
        AppFooter()
    }
}

@Composable
private fun HomeStudyCard(
    title: String,
    icon: ImageVector,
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
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                Text(
                    text = title,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                contentDescription = null,
                tint = MinimalTextMuted,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}
