package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.BookChapter
import com.example.ui.GrammarViewModel
import com.example.ui.components.GlobalSearchBarTrigger
import com.example.ui.components.depthScrollEffect
import com.example.ui.components.pressScale
import com.example.ui.components.rememberAppHaptics
import com.example.ui.components.rememberPersistentLazyListState
import com.example.ui.components.subtleScrollSpring
import com.example.ui.theme.LocalExtendedColors
import com.example.ui.theme.MinimalBorderSubtle
import com.example.ui.theme.MinimalTextSecondary

@Composable
fun BookMeaningsScreen(
    viewModel: GrammarViewModel,
    onSelectChapter: (Int) -> Unit,
    onNavigateToSearch: () -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler { onBackClick() }

    val chapters = viewModel.bookChapters
    val listState = rememberPersistentLazyListState(
        key = "book_meanings_list",
        isReady = chapters.isNotEmpty(),
        itemCount = chapters.size + 1
    )

    val ext = LocalExtendedColors.current
    Column(
        modifier = modifier
            .fillMaxSize()
            .navigationBarsPadding()
    ) {
        // Top Bar
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = MaterialTheme.colorScheme.surface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(start = 12.dp, end = 12.dp, top = 16.dp, bottom = 12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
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
                                .testTag("book_meanings_back_btn")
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
                                text = "교재 단어",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "६० वटा पाठका शब्दावली",
                                fontSize = 12.sp,
                                color = MinimalTextSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Unified Search Trigger -> navigates to global SearchScreen
                GlobalSearchBarTrigger(
                    onClick = onNavigateToSearch,
                    placeholder = "Search all book words, chapters & PDFs...",
                    testTag = "book_meanings_search_trigger"
                )
            }
        }

        com.example.ui.theme.ThemeAccentDivider(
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
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(
                    items = chapters,
                    key = { it.chapterNumber },
                    contentType = { "book_chapter" }
                ) { ch ->
                    ChapterCard(
                        chapter = ch,
                        listState = listState,
                        onClick = { onSelectChapter(ch.chapterNumber) }
                    )
                }
            }
        }
    }
}

@Composable
private fun ChapterCard(
    chapter: BookChapter,
    listState: LazyListState,
    onClick: () -> Unit
) {
    val ext = LocalExtendedColors.current
    val haptics = rememberAppHaptics()
    val interaction = remember { MutableInteractionSource() }
    val idx = (chapter.chapterNumber - 1).coerceAtLeast(0)
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .depthScrollEffect(listState = listState, itemKey = chapter.chapterNumber)
            .subtleScrollSpring(key = "book_ch_${chapter.chapterNumber}")
            .pressScale(interaction, pressedScale = 0.945f)
            .clip(RoundedCornerShape(16.dp))
            .clickable(
                interactionSource = interaction,
                indication = androidx.compose.foundation.LocalIndication.current
            ) {
                haptics.tap()
                onClick()
            }
            .testTag("chapter_card_${chapter.chapterNumber}"),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = ext.cardSurfaceFor(idx, MaterialTheme.colorScheme.surface)
        ),
        border = BorderStroke(
            if (ext.isMulticolor) 1.2.dp else 1.dp,
            ext.cardBorderFor(idx, MaterialTheme.colorScheme.outline.copy(alpha = 0.85f))
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = ext.circleBgFor(idx, MaterialTheme.colorScheme.surfaceVariant),
                    border = if (ext.isMulticolor) BorderStroke(1.dp, ext.circleBorderFor(idx, MinimalBorderSubtle)) else null,
                    modifier = Modifier.size(42.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = "${chapter.chapterNumber}",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = ext.circleTextFor(idx, MaterialTheme.colorScheme.onSurface, MaterialTheme.colorScheme.surfaceVariant)
                        )
                    }
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Chapter ${chapter.chapterNumber} · ${chapter.koreanTitle}",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = ext.cardContentFor(idx, MaterialTheme.colorScheme.onSurface),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = chapter.nepaliTitle,
                        fontSize = 12.sp,
                        color = ext.cardSecondaryContentFor(idx, MinimalTextSecondary),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = chapter.englishTitle,
                        fontSize = 11.sp,
                        color = ext.cardSecondaryContentFor(idx, MinimalTextSecondary.copy(alpha = 0.8f)),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Spacer(modifier = Modifier.width(8.dp))

            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                contentDescription = null,
                tint = ext.cardIconFor(idx, MinimalTextSecondary),
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

@Composable
private fun HighlightedText(
    text: String,
    query: String,
    fontSize: androidx.compose.ui.unit.TextUnit,
    fontWeight: FontWeight,
    defaultColor: Color,
    modifier: Modifier = Modifier
) {
    val q = query.trim()
    val extColors = com.example.ui.theme.LocalExtendedColors.current
    val highlightBg = extColors.highlightBg
    val highlightText = extColors.highlightText
    val annotated = remember(text, q, highlightBg, highlightText) {
        if (q.isEmpty() || !text.contains(q, ignoreCase = true)) {
            null
        } else {
            buildAnnotatedString {
                val lowerText = text.lowercase()
                val lowerQuery = q.lowercase()
                var startIndex = 0

                while (startIndex < text.length) {
                    val matchIndex = lowerText.indexOf(lowerQuery, startIndex)
                    if (matchIndex == -1) {
                        append(text.substring(startIndex))
                        break
                    } else {
                        if (matchIndex > startIndex) {
                            append(text.substring(startIndex, matchIndex))
                        }
                        withStyle(
                            SpanStyle(
                                background = highlightBg,
                                color = highlightText,
                                fontWeight = FontWeight.Bold
                            )
                        ) {
                            append(text.substring(matchIndex, matchIndex + q.length))
                        }
                        startIndex = matchIndex + q.length
                    }
                }
            }
        }
    }

    if (annotated == null) {
        Text(
            text = text,
            fontSize = fontSize,
            fontWeight = fontWeight,
            color = defaultColor,
            lineHeight = (fontSize.value * 1.3f).sp,
            modifier = modifier
        )
    } else {
        Text(
            text = annotated,
            fontSize = fontSize,
            fontWeight = fontWeight,
            color = defaultColor,
            lineHeight = (fontSize.value * 1.3f).sp,
            modifier = modifier
        )
    }
}
