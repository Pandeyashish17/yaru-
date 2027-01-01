package com.example.ui.components

import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.VocabularyWord
import com.example.ui.theme.MinimalTextMuted
import com.example.ui.theme.MinimalTextSecondary

private data class QuadrupleWords(
    val korean: List<String>,
    val english: List<String>,
    val nepali: List<String>,
    val maxCount: Int
)

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun MinimalWordItem(
    word: VocabularyWord,
    isExpanded: Boolean,
    onToggleExpand: () -> Unit,
    onSpeak: (String) -> Unit,
    onToggleBookmark: (VocabularyWord) -> Unit,
    modifier: Modifier = Modifier,
    isHighlighted: Boolean = false
) {
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    val rowBg = if (isHighlighted) {
        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
    } else {
        MaterialTheme.colorScheme.surface
    }
    val rowInteraction = remember { MutableInteractionSource() }
    Column(
        modifier = modifier
            .fillMaxWidth()
            .subtleScrollSpring(key = word.id, translationDp = 10f)
            .pressScale(rowInteraction, pressedScale = 0.985f)
            .background(rowBg)
            .combinedClickable(
                interactionSource = rowInteraction,
                indication = LocalIndication.current,
                onClick = onToggleExpand,
                onLongClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    onToggleBookmark(word)
                    val msg = if (!word.isBookmarked) {
                        "Saved to Study Deck: ${word.koreanRaw}"
                    } else {
                        "Removed from Saved: ${word.koreanRaw}"
                    }
                    Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                }
            )
            .padding(start = 16.dp, end = 8.dp, top = 8.dp, bottom = 8.dp)
            .semantics {
                if (isHighlighted) stateDescription = "Highlighted"
            }
            .testTag("word_item_${word.id}")
    ) {
        val reduceMotion = LocalReduceMotion.current
        val chevronRotation by animateFloatAsState(
            targetValue = if (isExpanded) 180f else 0f,
            animationSpec = if (reduceMotion) androidx.compose.animation.core.snap() else AppSprings.snappyDetent,
            label = "word_chevron_rotation"
        )
        // Main row: Korean word + speaker & expand indicator
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.Top
        ) {
            Text(
                text = word.koreanRaw,
                fontSize = 19.sp,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier
                    .weight(1f)
                    .padding(top = 10.dp)
            )

            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    onClick = { onSpeak(word.koreanRaw) },
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("speak_${word.id}")
                ) {
                    Icon(
                        imageVector = Icons.Default.VolumeUp,
                        contentDescription = "Listen",
                        tint = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.size(19.dp)
                    )
                }

                Spacer(modifier = Modifier.width(2.dp))

                Icon(
                    imageVector = Icons.Default.KeyboardArrowDown,
                    contentDescription = if (isExpanded) "Collapse" else "Expand",
                    tint = MinimalTextMuted,
                    modifier = Modifier
                        .padding(end = 6.dp)
                        .size(20.dp)
                        .graphicsLayer { rotationZ = chevronRotation }
                )
            }
        }

        // Expanded meaning view (only English and Nepali, NO romanization)
        AnimatedVisibility(
            visible = isExpanded,
            enter = AppMotionSpecs.expandFadeIn(reduceMotion),
            exit = AppMotionSpecs.shrinkFadeOut(reduceMotion)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    val (kWords, eWords, nWords, maxCount) = remember(
                        word.id,
                        word.koreanRaw,
                        word.englishMeaning,
                        word.nepaliMeaning,
                        word.koreanWords,
                        word.englishMeanings,
                        word.nepaliMeanings
                    ) {
                        val k = word.koreanWords.ifEmpty { listOf(word.koreanRaw) }
                        val e = word.englishMeanings.ifEmpty { listOf(word.englishMeaning) }
                        val n = word.nepaliMeanings.ifEmpty { listOf(word.nepaliMeaning) }
                        QuadrupleWords(k, e, n, maxOf(k.size, e.size, n.size))
                    }

                    Column(modifier = Modifier.weight(1f)) {
                        if (maxCount > 1) {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                for (i in 0 until maxCount) {
                                    val kw = if (i < kWords.size) kWords[i] else kWords.last()
                                    val ew = if (i < eWords.size) eWords[i] else eWords.last()
                                    val nw = if (i < nWords.size) nWords[i] else nWords.last()

                                    Column(modifier = Modifier.fillMaxWidth()) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            verticalAlignment = Alignment.Top,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Text(
                                                text = "${i + 1}. $kw",
                                                fontSize = 15.sp,
                                                fontWeight = FontWeight.SemiBold,
                                                color = MaterialTheme.colorScheme.primary,
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .padding(top = 12.dp)
                                            )
                                            IconButton(
                                                onClick = { onSpeak(kw) },
                                                modifier = Modifier.size(48.dp)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.VolumeUp,
                                                    contentDescription = "Speak",
                                                    tint = MaterialTheme.colorScheme.onSurface,
                                                    modifier = Modifier.size(16.dp)
                                                )
                                            }
                                        }
                                        Spacer(modifier = Modifier.height(2.dp))
                                        Text(
                                            text = "English: $ew",
                                            fontSize = 13.sp,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Spacer(modifier = Modifier.height(2.dp))
                                        Text(
                                            text = "नेपाली: $nw",
                                            fontSize = 13.5.sp,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        } else {
                            // Normal format for single word
                            Column {
                                Text(
                                    text = "English: ${word.englishMeaning}",
                                    fontSize = 13.sp,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Spacer(modifier = Modifier.height(3.dp))
                                Text(
                                    text = "नेपाली: ${word.nepaliMeaning}",
                                    fontSize = 14.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }

                    val bookmarkScale = remember { Animatable(1f) }
                    var wasBookmarked by remember(word.id) { mutableStateOf(word.isBookmarked) }
                    LaunchedEffect(word.isBookmarked, reduceMotion) {
                        if (word.isBookmarked != wasBookmarked) {
                            wasBookmarked = word.isBookmarked
                            if (reduceMotion) {
                                bookmarkScale.snapTo(1f)
                            } else {
                                bookmarkScale.snapTo(if (word.isBookmarked) 0.76f else 0.88f)
                                bookmarkScale.animateTo(
                                    targetValue = 1f,
                                    animationSpec = AppSprings.subtleBounce
                                )
                            }
                        }
                    }
                    IconButton(
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onToggleBookmark(word)
                        },
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("bookmark_${word.id}")
                    ) {
                        Icon(
                            imageVector = if (word.isBookmarked) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                            contentDescription = "Bookmark",
                            tint = if (word.isBookmarked) MaterialTheme.colorScheme.onSurface else MinimalTextMuted,
                            modifier = Modifier
                                .size(18.dp)
                                .graphicsLayer {
                                    val s = bookmarkScale.value
                                    scaleX = s
                                    scaleY = s
                                }
                        )
                    }
                }

                if (word.notes.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "ℹ️ ${word.notes}",
                        fontSize = 12.sp,
                        color = MinimalTextSecondary
                    )
                }
            }
        }
    }
}
