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
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.HomeWorkspaceStore
import com.example.data.ReviewRating
import com.example.data.SmartReviewStore
import com.example.ui.GrammarViewModel
import com.example.util.KoreanVoiceRuntime

/**
 * Minimal SM-2-lite Smart Review screen.
 * Brings back previously missed or due vocabulary, grammar, sentences, and dictation items.
 * Zero daily stats, streaks, or clutter.
 */
@Composable
fun SmartReviewScreen(
    viewModel: GrammarViewModel,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    BackHandler { onBackClick() }

    LaunchedEffect(Unit) {
        SmartReviewStore.ensureLoaded(context)
        HomeWorkspaceStore.recordActivity(
            context = context,
            id = "mod_smart_review",
            title = "Smart Review",
            subtitle = "Review",
            routeKey = "smart_review"
        )
    }

    DisposableEffect(Unit) {
        onDispose { KoreanVoiceRuntime.stopAudio() }
    }

    val allItems by SmartReviewStore.items.collectAsStateWithLifecycle()
    val allWords by viewModel.allVocabularyWords.collectAsStateWithLifecycle()
    val allGrammar by viewModel.allItems.collectAsStateWithLifecycle()

    // Auto-seed saved bookmarks into the review queue if user hasn't added any yet
    LaunchedEffect(allWords, allGrammar) {
        val bookmarkedWords = allWords.filter { it.isBookmarked }.take(40)
        val bookmarkedGrammar = allGrammar.filter { it.isBookmarked }.take(40)
        bookmarkedWords.forEach { w ->
            SmartReviewStore.ensureQueued(
                context = context,
                id = "vocab:${w.id}",
                type = "vocab",
                korean = w.primaryKoreanWord,
                answer = w.nepaliMeaning.ifBlank { w.englishMeaning },
                secondary = w.englishMeaning
            )
        }
        bookmarkedGrammar.forEach { g ->
            SmartReviewStore.ensureQueued(
                context = context,
                id = "grammar:${g.id}",
                type = "grammar",
                korean = g.koreanWord,
                answer = g.primaryNepaliMeaning.ifBlank { g.primaryEnglishMeaning.ifBlank { g.explanation.take(180) } },
                secondary = g.topic
            )
        }
    }

    val dueQueue = remember(allItems) { SmartReviewStore.dueItems(allItems) }
    val currentItem = dueQueue.firstOrNull()
    var revealed by remember(currentItem?.id) { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onBackClick,
                modifier = Modifier
                    .size(48.dp)
                    .testTag("smart_review_back_btn")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back",
                    tint = MaterialTheme.colorScheme.onBackground
                )
            }
            Text(
                text = "Smart Review",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            if (dueQueue.isNotEmpty()) {
                Text(
                    text = "${dueQueue.size} due",
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(end = 16.dp)
                )
            }
        }

        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant, thickness = 0.8.dp)

        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentAlignment = Alignment.Center
        ) {
            if (currentItem == null) {
                Column(
                    modifier = Modifier
                        .widthIn(max = 420.dp)
                        .padding(28.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = if (allItems.isEmpty()) "Nothing to review yet" else "All caught up",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = if (allItems.isEmpty()) {
                            "Bookmark words or grammar, take a quiz, or practice dictation."
                        } else {
                            "Items will return automatically when it is time to review them."
                        },
                        fontSize = 13.5.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                    if (allItems.isEmpty() && allWords.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(6.dp))
                        OutlinedButton(
                            onClick = {
                                allWords.take(20).forEach { w ->
                                    SmartReviewStore.ensureQueued(
                                        context = context,
                                        id = "vocab:${w.id}",
                                        type = "vocab",
                                        korean = w.primaryKoreanWord,
                                        answer = w.nepaliMeaning.ifBlank { w.englishMeaning },
                                        secondary = w.englishMeaning
                                    )
                                }
                            },
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .defaultMinSize(minHeight = 48.dp)
                                .testTag("smart_review_seed_btn")
                        ) {
                            Text("Add 20 starter words")
                        }
                    }
                }
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = 620.dp)
                        .clickable { revealed = !revealed }
                        .padding(horizontal = 24.dp, vertical = 32.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = currentItem.type.uppercase() +
                            if (currentItem.wrongCount > 0) " · Missed ${currentItem.wrongCount}×" else "",
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Spacer(modifier = Modifier.height(18.dp))

                    Text(
                        text = currentItem.korean,
                        fontSize = 26.sp,
                        lineHeight = 36.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground,
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    IconButton(
                        onClick = { KoreanVoiceRuntime.speak(context, currentItem.korean) },
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("smart_review_speak_btn")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                            contentDescription = "Listen",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }

                    Spacer(modifier = Modifier.height(22.dp))

                    if (revealed) {
                        HorizontalDivider(
                            color = MaterialTheme.colorScheme.outlineVariant,
                            modifier = Modifier.widthIn(max = 260.dp)
                        )
                        Spacer(modifier = Modifier.height(18.dp))
                        Text(
                            text = currentItem.answer,
                            fontSize = 18.sp,
                            lineHeight = 26.sp,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.onBackground,
                            textAlign = TextAlign.Center
                        )
                        if (currentItem.secondary.isNotBlank() && currentItem.secondary != currentItem.answer) {
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = currentItem.secondary,
                                fontSize = 13.5.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center
                            )
                        }
                    } else {
                        Text(
                            text = "Tap to show meaning",
                            fontSize = 13.5.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                        )
                    }
                }
            }
        }

        if (currentItem != null) {
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant, thickness = 0.8.dp)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surface)
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (!revealed) {
                    Surface(
                        onClick = { revealed = true },
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("smart_review_reveal_btn")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = "Show Answer",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onPrimary
                            )
                        }
                    }
                } else {
                    ReviewActionButton(
                        label = "Again",
                        container = MaterialTheme.colorScheme.errorContainer,
                        content = MaterialTheme.colorScheme.onErrorContainer,
                        onClick = {
                            SmartReviewStore.recordResult(
                                context = context,
                                id = currentItem.id,
                                type = currentItem.type,
                                korean = currentItem.korean,
                                answer = currentItem.answer,
                                rating = ReviewRating.AGAIN,
                                secondary = currentItem.secondary
                            )
                            revealed = false
                        },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("smart_review_again_btn")
                    )
                    ReviewActionButton(
                        label = "Good",
                        container = MaterialTheme.colorScheme.primary,
                        content = MaterialTheme.colorScheme.onPrimary,
                        onClick = {
                            SmartReviewStore.recordResult(
                                context = context,
                                id = currentItem.id,
                                type = currentItem.type,
                                korean = currentItem.korean,
                                answer = currentItem.answer,
                                rating = ReviewRating.GOOD,
                                secondary = currentItem.secondary
                            )
                            revealed = false
                        },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("smart_review_good_btn")
                    )
                    ReviewActionButton(
                        label = "Easy",
                        container = MaterialTheme.colorScheme.surfaceVariant,
                        content = MaterialTheme.colorScheme.onSurfaceVariant,
                        onClick = {
                            SmartReviewStore.recordResult(
                                context = context,
                                id = currentItem.id,
                                type = currentItem.type,
                                korean = currentItem.korean,
                                answer = currentItem.answer,
                                rating = ReviewRating.EASY,
                                secondary = currentItem.secondary
                            )
                            revealed = false
                        },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("smart_review_easy_btn")
                    )
                }
            }
        }
    }
}

@Composable
private fun ReviewActionButton(
    label: String,
    container: androidx.compose.ui.graphics.Color,
    content: androidx.compose.ui.graphics.Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        color = container,
        border = BorderStroke(0.dp, container),
        modifier = modifier
            .height(48.dp)
            .clip(RoundedCornerShape(12.dp))
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = label,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                color = content
            )
        }
    }
}
