package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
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
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.DailyVerbCombinationsRepository
import com.example.data.StudyProgressStore
import com.example.data.VerbEndingType
import com.example.data.VerbPracticeQuestion
import com.example.data.VerbTransformerRepository
import com.example.ui.components.depthScrollItem
import com.example.ui.components.depthScrollViewport
import com.example.ui.components.rememberDepthScrollViewport
import com.example.ui.components.rememberNavScrollState
import com.example.ui.components.rememberNavState
import com.example.ui.theme.MasteredGreen
import com.example.ui.theme.MasteredGreenBg
import com.example.ui.theme.MinimalBorderSubtle
import com.example.ui.theme.MinimalTextMuted
import com.example.ui.theme.MinimalTextSecondary
import com.example.util.KoreanTTS
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private const val ROUND_SIZE = 15
private const val KEY_TARGET_VERB_IDX = "verb_transformer_target_idx"
private const val KEY_TARGET_ENDING = "verb_transformer_target_ending"

private fun endingToGrammarIndex(endingName: String?): Int? {
    val ending = endingName?.let { name ->
        VerbEndingType.entries.firstOrNull { it.name == name }
    } ?: return null
    return when (ending) {
        VerbEndingType.PRESENT -> 0
        VerbEndingType.PAST -> 5
        VerbEndingType.FUTURE -> 8
        VerbEndingType.WANT -> 42
        VerbEndingType.PLEASE -> 15
        VerbEndingType.DONT -> 21
        VerbEndingType.CAN -> 25
        VerbEndingType.CANT -> 26
        VerbEndingType.SHALL_WE -> 19
        VerbEndingType.BASE -> 0
    }
}

@Composable
fun VerbTransformerScreen(
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler { onBackClick() }

    val context = LocalContext.current
    val tts = remember(context) { KoreanTTS(context) }
    DisposableEffect(tts) {
        onDispose { tts.shutdown() }
    }

    // Consume optional one-shot deep-link target from Global Search into in-memory nav state
    var priorityTarget by rememberNavState<Pair<String, Int?>?>("vt_priority_target_v2") {
        val rawIdx = StudyProgressStore.getInt(context, KEY_TARGET_VERB_IDX, -1)
        val rawEnding = StudyProgressStore.getStringOrNull(context, KEY_TARGET_ENDING)
        if (rawIdx >= 0 || rawEnding != null) {
            StudyProgressStore.remove(context, KEY_TARGET_VERB_IDX)
            StudyProgressStore.remove(context, KEY_TARGET_ENDING)
        }
        val verbDict = VerbTransformerRepository.verbs.getOrNull(rawIdx)?.dictionary
        if (verbDict != null) {
            verbDict to endingToGrammarIndex(rawEnding)
        } else {
            null
        }
    }

    var pool by remember { mutableStateOf<List<VerbPracticeQuestion>>(emptyList()) }
    var isPoolLoaded by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        val loaded = withContext(Dispatchers.Default) {
            DailyVerbCombinationsRepository.getExpandedPracticePool(context)
        }
        pool = loaded
        isPoolLoaded = true
    }

    var roundSeed by rememberNavState("vt_round_seed") { 0 }
    var currentIndex by rememberNavState("vt_current_index") { 0 }
    var selectedAnswers by rememberNavState<Map<String, Int>>("vt_selected_answers") { emptyMap() }
    var isFinished by rememberNavState("vt_is_finished") { false }

    val cards = remember(pool, roundSeed, priorityTarget) {
        DailyVerbCombinationsRepository.buildPracticeRound(
            pool = pool,
            seed = roundSeed,
            roundSize = ROUND_SIZE,
            priorityVerbDict = priorityTarget?.first,
            priorityGrammarIndex = priorityTarget?.second
        )
    }

    val safeIndex = currentIndex.coerceIn(0, (cards.size - 1).coerceAtLeast(0))
    val currentCard = cards.getOrNull(safeIndex)
    val selectedOption = currentCard?.let { selectedAnswers[it.id] }
    val hasAnswered = selectedOption != null

    val answeredCount = remember(cards, selectedAnswers) {
        cards.count { selectedAnswers.containsKey(it.id) }
    }
    val correctCount = remember(cards, selectedAnswers) {
        cards.count { card -> selectedAnswers[card.id] == card.correctIndex }
    }

    val scrollState = rememberNavScrollState("vt_card_scroll")
    val coroutineScope = rememberCoroutineScope()

    fun startFreshRound() {
        priorityTarget = null
        roundSeed += 1
        currentIndex = 0
        selectedAnswers = emptyMap()
        isFinished = false
        coroutineScope.launch { scrollState.scrollTo(0) }
    }

    fun advanceToNext() {
        if (safeIndex + 1 >= cards.size) {
            isFinished = true
        } else {
            currentIndex = safeIndex + 1
        }
        coroutineScope.launch { scrollState.scrollTo(0) }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .navigationBarsPadding()
    ) {
        MinimalOthersTopBar(
            title = "동사 활용",
            onBackClick = onBackClick,
            backTestTag = "verb_transformer_back_btn",
            trailingContent = {
                if (answeredCount > 0 && !isFinished) {
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .padding(end = 8.dp)
                            .testTag("verb_score_badge")
                    ) {
                        Text(
                            text = "$correctCount/$answeredCount",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                    }
                }
            }
        )

        if (!isFinished && cards.isNotEmpty()) {
            val progress = (safeIndex + 1).toFloat() / cards.size.toFloat()
            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(3.dp),
                color = MaterialTheme.colorScheme.primary,
                trackColor = MaterialTheme.colorScheme.surfaceVariant
            )
        } else {
            HorizontalDivider(color = MinimalBorderSubtle, thickness = 1.dp)
        }

        if (!isPoolLoaded) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Preparing practice round...",
                    fontSize = 14.sp,
                    color = MinimalTextMuted
                )
            }
        } else if (isFinished || currentCard == null) {
            VerbRoundSummary(
                correctCount = correctCount,
                answeredCount = answeredCount,
                totalCards = cards.size,
                poolSize = pool.size,
                onPracticeAgain = ::startFreshRound,
                modifier = Modifier.weight(1f)
            )
        } else {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.TopCenter
            ) {
                val depthHost = rememberDepthScrollViewport(scrollState)
                Column(
                    modifier = Modifier
                        .widthIn(max = 640.dp)
                        .fillMaxSize()
                        .depthScrollViewport(depthHost)
                        .verticalScroll(scrollState)
                        .padding(horizontal = 20.dp, vertical = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .depthScrollItem(depthHost),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "${safeIndex + 1} / ${cards.size}",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium,
                            color = MinimalTextMuted
                        )
                        Text(
                            text = "${pool.size} forms",
                            fontSize = 12.sp,
                            color = MinimalTextMuted
                        )
                    }

                    AnimatedContent(
                        targetState = currentCard,
                        transitionSpec = {
                            fadeIn(tween(180)) togetherWith fadeOut(tween(140))
                        },
                        label = "verb_card_transition"
                    ) { card ->
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(modifier = Modifier.fillMaxWidth().depthScrollItem(depthHost)) {
                                VerbPromptCard(
                                    card = card,
                                    hasAnswered = selectedAnswers.containsKey(card.id),
                                    onSpeakClick = {
                                        val text = if (selectedAnswers.containsKey(card.id)) {
                                            card.answerKo
                                        } else {
                                            card.verb.dictionary
                                        }
                                        tts.speak(text)
                                    }
                                )
                            }

                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                verticalArrangement = Arrangement.spacedBy(9.dp)
                            ) {
                                val cardSelection = selectedAnswers[card.id]
                                val cardAnswered = cardSelection != null

                                card.options.forEachIndexed { index, optionText ->
                                    VerbOptionButton(
                                        optionText = optionText,
                                        isCorrect = index == card.correctIndex,
                                        isSelected = index == cardSelection,
                                        isLocked = cardAnswered,
                                        onClick = {
                                            if (!cardAnswered) {
                                                selectedAnswers = selectedAnswers + (card.id to index)
                                                tts.speak(card.answerKo)
                                            }
                                        },
                                        modifier = Modifier
                                            .depthScrollItem(depthHost)
                                            .testTag("verb_option_$index")
                                    )
                                }
                            }

                            AnimatedVisibility(
                                visible = selectedAnswers.containsKey(card.id),
                                enter = fadeIn(tween(180)) + expandVertically(tween(220)),
                                exit = fadeOut(tween(120)) + shrinkVertically(tween(160)),
                                modifier = Modifier.depthScrollItem(depthHost)
                            ) {
                                val isRight = selectedAnswers[card.id] == card.correctIndex
                                VerbFeedbackCard(
                                    card = card,
                                    isRight = isRight,
                                    onSpeakExample = { tts.speak(card.exampleKo) }
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                }
            }

            HorizontalDivider(color = MinimalBorderSubtle, thickness = 1.dp)

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.background),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .widthIn(max = 640.dp)
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 14.dp)
                ) {
                    if (hasAnswered) {
                        Button(
                            onClick = ::advanceToNext,
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.primary,
                                contentColor = MaterialTheme.colorScheme.onPrimary
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp)
                                .testTag("verb_next_btn")
                        ) {
                            Text(
                                text = if (safeIndex + 1 >= cards.size) "Finish" else "Next",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    } else {
                        OutlinedButton(
                            onClick = ::advanceToNext,
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, MinimalBorderSubtle),
                            colors = ButtonDefaults.outlinedButtonColors(
                                contentColor = MinimalTextSecondary
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp)
                                .testTag("verb_skip_btn")
                        ) {
                            Text(
                                text = "Skip",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun VerbPromptCard(
    card: VerbPracticeQuestion,
    hasAnswered: Boolean,
    onSpeakClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MinimalBorderSubtle),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("verb_prompt_card")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = card.verb.dictionary,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "·",
                        fontSize = 16.sp,
                        color = MinimalTextMuted
                    )
                    Text(
                        text = card.verb.nepaliMeaning,
                        fontSize = 14.sp,
                        color = MinimalTextSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                IconButton(
                    onClick = onSpeakClick,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("verb_prompt_speak_btn")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                        contentDescription = if (hasAnswered) {
                            "Listen to ${card.answerKo}"
                        } else {
                            "Listen to ${card.verb.dictionary}"
                        },
                        tint = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                Text(
                    text = card.targetMeaningNe,
                    fontSize = 26.sp,
                    lineHeight = 34.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = if (hasAnswered) {
                        card.grammarPattern
                    } else {
                        card.englishHint
                    },
                    fontSize = 13.sp,
                    color = MinimalTextMuted,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun VerbOptionButton(
    optionText: String,
    isCorrect: Boolean,
    isSelected: Boolean,
    isLocked: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val errorColor = MaterialTheme.colorScheme.error
    val containerColor: Color
    val borderColor: Color
    val contentColor: Color

    when {
        isLocked && isCorrect -> {
            containerColor = MasteredGreenBg
            borderColor = MasteredGreen
            contentColor = MaterialTheme.colorScheme.onSurface
        }
        isLocked && isSelected && !isCorrect -> {
            containerColor = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.45f)
            borderColor = errorColor
            contentColor = MaterialTheme.colorScheme.onSurface
        }
        isLocked -> {
            containerColor = MaterialTheme.colorScheme.surface
            borderColor = MinimalBorderSubtle
            contentColor = MinimalTextMuted
        }
        else -> {
            containerColor = MaterialTheme.colorScheme.surface
            borderColor = MinimalBorderSubtle
            contentColor = MaterialTheme.colorScheme.onSurface
        }
    }

    Surface(
        onClick = onClick,
        enabled = !isLocked,
        shape = RoundedCornerShape(14.dp),
        color = containerColor,
        border = BorderStroke(if (isLocked && (isCorrect || isSelected)) 1.5.dp else 1.dp, borderColor),
        modifier = modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 54.dp)
            .clip(RoundedCornerShape(14.dp))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 13.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = optionText,
                fontSize = 17.5.sp,
                fontWeight = FontWeight.SemiBold,
                color = contentColor,
                modifier = Modifier.weight(1f)
            )
            if (isLocked && isCorrect) {
                Spacer(modifier = Modifier.width(12.dp))
                Icon(
                    imageVector = Icons.Default.Check,
                    contentDescription = "Correct answer",
                    tint = MasteredGreen,
                    modifier = Modifier.size(20.dp)
                )
            } else if (isLocked && isSelected && !isCorrect) {
                Spacer(modifier = Modifier.width(12.dp))
                Icon(
                    imageVector = Icons.Default.Close,
                    contentDescription = "Incorrect answer",
                    tint = errorColor,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

@Composable
private fun VerbFeedbackCard(
    card: VerbPracticeQuestion,
    isRight: Boolean,
    onSpeakExample: () -> Unit
) {
    val accentColor = if (isRight) MasteredGreen else MaterialTheme.colorScheme.error
    val headline = if (isRight) "Correct" else "Answer"

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
        border = BorderStroke(1.dp, accentColor.copy(alpha = 0.35f)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("verb_feedback_card")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = headline,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = accentColor
                )
                Text(
                    text = "·",
                    fontSize = 13.sp,
                    color = MinimalTextMuted
                )
                Text(
                    text = "${card.verb.dictionary} → ${card.answerKo}",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
            }

            HorizontalDivider(color = MinimalBorderSubtle, thickness = 1.dp)

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Text(
                        text = card.exampleKo,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = card.exampleNe,
                        fontSize = 13.sp,
                        color = MinimalTextSecondary
                    )
                    Text(
                        text = card.exampleEn,
                        fontSize = 12.sp,
                        color = MinimalTextMuted
                    )
                }
                IconButton(
                    onClick = onSpeakExample,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("verb_example_speak_btn")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                        contentDescription = "Listen to example sentence",
                        tint = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            Text(
                text = card.ruleTipNe,
                fontSize = 13.sp,
                lineHeight = 19.sp,
                color = MinimalTextMuted
            )
        }
    }
}

@Composable
private fun VerbRoundSummary(
    correctCount: Int,
    answeredCount: Int,
    totalCards: Int,
    poolSize: Int,
    onPracticeAgain: () -> Unit,
    modifier: Modifier = Modifier
) {
    val accuracy = if (totalCards > 0) (correctCount * 100) / totalCards else 0
    val message = when {
        accuracy >= 90 -> "Excellent fluency"
        accuracy >= 70 -> "Strong round"
        accuracy >= 45 -> "Good progress"
        else -> "Keep practicing"
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .testTag("verb_round_summary"),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 420.dp)
                .fillMaxWidth()
                .padding(horizontal = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "$correctCount / $totalCards",
                fontSize = 44.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = message,
                fontSize = 18.sp,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center
            )
            Text(
                text = if (answeredCount < totalCards) {
                    "$answeredCount answered · $accuracy% accuracy"
                } else {
                    "$accuracy% accuracy"
                },
                fontSize = 14.sp,
                color = MinimalTextSecondary,
                textAlign = TextAlign.Center
            )
            if (poolSize > 0) {
                Text(
                    text = "Practicing from $poolSize daily verb-grammar combinations",
                    fontSize = 12.sp,
                    color = MinimalTextMuted,
                    textAlign = TextAlign.Center
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = onPracticeAgain,
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("verb_practice_again_btn")
            ) {
                Icon(
                    imageVector = Icons.Default.Refresh,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Practice Again",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}
