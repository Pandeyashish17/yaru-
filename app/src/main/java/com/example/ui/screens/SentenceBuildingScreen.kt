package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.OthersContentLoader
import com.example.data.SentenceBuildingExercise
import com.example.data.StudyProgressStore
import com.example.ui.GrammarViewModel
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.interaction.MutableInteractionSource
import com.example.ui.components.AppMotionSpecs
import com.example.ui.components.LocalReduceMotion
import com.example.ui.components.depthScrollItem
import com.example.ui.components.depthScrollViewport
import com.example.ui.components.pressScale
import com.example.ui.components.rememberDepthScrollViewport
import com.example.ui.components.rememberPersistentScrollState
import com.example.ui.theme.MasteredGreen
import com.example.ui.theme.MasteredGreenBg
import com.example.ui.theme.MinimalBorderSubtle
import com.example.ui.theme.MinimalTextMuted
import com.example.ui.theme.MinimalTextSecondary
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlin.random.Random

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SentenceBuildingScreen(
    viewModel: GrammarViewModel,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler { onBackClick() }
    val context = LocalContext.current
    val allExercises by produceState<List<SentenceBuildingExercise>?>(initialValue = null, context) {
        value = withContext(Dispatchers.IO) { OthersContentLoader.loadSentenceBuilding(context) }
    }

    val levels = listOf("All", "Beginner", "Elementary", "Intermediate")
    var selectedLevel by remember {
        val saved = StudyProgressStore.getString(context, "sb_level", "All")
        mutableStateOf(if (saved in levels) saved else "All")
    }
    var currentIndex by remember {
        mutableIntStateOf(StudyProgressStore.getInt(context, "sb_idx_${selectedLevel.lowercase()}", 0))
    }
    var correctCount by remember { mutableIntStateOf(StudyProgressStore.getInt(context, "sb_correct", 0)) }
    var attemptedCount by remember { mutableIntStateOf(StudyProgressStore.getInt(context, "sb_attempted", 0)) }
    var streak by remember { mutableIntStateOf(StudyProgressStore.getInt(context, "sb_streak", 0)) }

    val levelCounts = remember(allExercises) {
        val list = allExercises ?: return@remember emptyMap<String, Int>()
        buildMap {
            put("All", list.size)
            for (lvl in levels.drop(1)) {
                put(lvl, list.count { it.level.equals(lvl, ignoreCase = true) })
            }
        }
    }
    val filteredExercises = remember(allExercises, selectedLevel) {
        val list = allExercises ?: return@remember emptyList()
        if (selectedLevel == "All") list else list.filter { it.level.equals(selectedLevel, ignoreCase = true) }
    }

    LaunchedEffect(filteredExercises.size, selectedLevel) {
        if (filteredExercises.isNotEmpty()) {
            val saved = StudyProgressStore.getInt(context, "sb_idx_${selectedLevel.lowercase()}", 0)
            currentIndex = saved.coerceIn(0, filteredExercises.lastIndex)
        }
    }

    val safeIndex = currentIndex.coerceIn(0, (filteredExercises.size - 1).coerceAtLeast(0))
    val currentExercise = filteredExercises.getOrNull(safeIndex)

    val selectedIndices = remember(currentExercise?.id) {
        mutableStateListOf<Int>().apply {
            val ex = currentExercise
            if (ex != null) {
                addAll(
                    StudyProgressStore.getIntList(context, "sb_tokens_${ex.id}")
                        .filter { it in ex.tokens.indices }
                )
            }
        }
    }
    var showHint by remember(currentExercise?.id) {
        mutableStateOf(
            currentExercise?.let { StudyProgressStore.getBoolean(context, "sb_hint_${it.id}", false) } ?: false
        )
    }
    var checkedCorrect by remember(currentExercise?.id) {
        val stored = currentExercise?.let { StudyProgressStore.getInt(context, "sb_checked_${it.id}", -1) } ?: -1
        mutableStateOf(when (stored) { 1 -> true; 0 -> false; else -> null })
    }
    var revealed by remember(currentExercise?.id) {
        mutableStateOf(
            currentExercise?.let { StudyProgressStore.getBoolean(context, "sb_revealed_${it.id}", false) } ?: false
        )
    }

    fun updateIndex(newIdx: Int) {
        if (filteredExercises.isEmpty()) return
        val clamped = newIdx.coerceIn(0, filteredExercises.lastIndex)
        currentIndex = clamped
        StudyProgressStore.putInt(context, "sb_idx_${selectedLevel.lowercase()}", clamped)
    }

    fun persistTokens(exId: String) {
        StudyProgressStore.putIntList(context, "sb_tokens_$exId", selectedIndices.toList())
    }

    fun persistChecked(exId: String, state: Boolean?) {
        val v = when (state) { true -> 1; false -> 0; null -> -1 }
        StudyProgressStore.putInt(context, "sb_checked_$exId", v)
    }

    val shuffledOrder = remember(currentExercise?.id) {
        val ex = currentExercise ?: return@remember emptyList<Int>()
        val indices = ex.tokens.indices.toList()
        if (indices.size <= 1) indices
        else {
            val seed = ex.id.hashCode()
            var candidate = indices.shuffled(Random(seed))
            if (candidate == indices) candidate = indices.reversed()
            candidate
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .navigationBarsPadding()
    ) {
        MinimalOthersTopBar(
            title = "Sentence Building",
            onBackClick = onBackClick,
            backTestTag = "sentence_building_back_btn"
        ) {
            if (streak > 0) {
                Text(
                    text = "🔥 $streak",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(end = 12.dp)
                )
            }
        }
        HorizontalDivider(color = MinimalBorderSubtle, thickness = 1.dp)

        if (allExercises == null) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
            }
        } else {
            CleanProgressHeader(
                currentIndex = safeIndex,
                total = filteredExercises.size,
                label = if (attemptedCount > 0) "$correctCount / $attemptedCount correct" else currentExercise?.level
            )

            Box(
                modifier = Modifier.weight(1f).fillMaxWidth(),
                contentAlignment = Alignment.TopCenter
            ) {
                val scrollState = rememberPersistentScrollState(
                    key = "sentence_building_${selectedLevel.lowercase()}_${currentExercise?.id ?: "none"}",
                    isReady = allExercises != null
                )
                val depthHost = rememberDepthScrollViewport(scrollState)
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = 720.dp)
                        .depthScrollViewport(depthHost)
                        .verticalScroll(scrollState)
                        .padding(horizontal = 16.dp, vertical = 6.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    // Level Selector
                    FlowRow(
                        modifier = Modifier.depthScrollItem(depthHost),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        levels.forEach { lvl ->
                            val isSelected = selectedLevel == lvl
                            val lvlInteraction = remember { MutableInteractionSource() }
                            Surface(
                                shape = RoundedCornerShape(18.dp),
                                color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface,
                                border = BorderStroke(1.dp, if (isSelected) MaterialTheme.colorScheme.primary else MinimalBorderSubtle),
                                modifier = Modifier
                                    .defaultMinSize(minHeight = 48.dp)
                                    .pressScale(lvlInteraction, pressedScale = 0.93f)
                                    .clip(RoundedCornerShape(18.dp))
                                    .clickable(
                                        interactionSource = lvlInteraction,
                                        indication = LocalIndication.current
                                    ) {
                                        selectedLevel = lvl
                                        StudyProgressStore.putString(context, "sb_level", lvl)
                                        currentIndex = StudyProgressStore.getInt(context, "sb_idx_${lvl.lowercase()}", 0)
                                    }
                                    .testTag("sb_level_${lvl.lowercase()}")
                            ) {
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                                ) {
                                    val count = levelCounts[lvl] ?: 0
                                    Text(
                                        text = if (count > 0) "$lvl ($count)" else lvl,
                                        fontSize = 12.5.sp,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                        color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                        }
                    }

                    if (currentExercise != null) {
                        // Prompt Card
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, MinimalBorderSubtle),
                            modifier = Modifier
                                .fillMaxWidth()
                                .depthScrollItem(depthHost)
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = currentExercise.level,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = MinimalTextMuted,
                                        modifier = Modifier.weight(1f)
                                    )
                                    TextButton(
                                        onClick = {
                                            val next = !showHint
                                            showHint = next
                                            StudyProgressStore.putBoolean(context, "sb_hint_${currentExercise.id}", next)
                                        },
                                        modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                                    ) {
                                        Text(if (showHint) "Hide Hint" else "Hint", fontSize = 12.5.sp)
                                    }
                                }
                                Text(
                                    text = currentExercise.nepaliPrompt,
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.testTag("sb_nepali_prompt")
                                )
                                val reduceMotion = LocalReduceMotion.current
                                AnimatedVisibility(
                                    visible = showHint && currentExercise.hint.isNotBlank(),
                                    enter = AppMotionSpecs.expandFadeIn(reduceMotion),
                                    exit = AppMotionSpecs.shrinkFadeOut(reduceMotion)
                                ) {
                                    Text(
                                        text = currentExercise.hint,
                                        fontSize = 13.sp,
                                        color = MinimalTextSecondary
                                    )
                                }
                            }
                        }

                        // Answer Tray
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                            modifier = Modifier
                                .fillMaxWidth()
                                .depthScrollItem(depthHost)
                                .defaultMinSize(minHeight = 76.dp)
                        ) {
                            Box(
                                modifier = Modifier.padding(14.dp),
                                contentAlignment = Alignment.CenterStart
                            ) {
                                if (selectedIndices.isEmpty()) {
                                    Text(
                                        text = "तलका शब्दहरू ट्याप गरेर वाक्य बनाउनुहोस्...",
                                        fontSize = 13.5.sp,
                                        color = MinimalTextMuted
                                    )
                                } else {
                                    FlowRow(
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        selectedIndices.forEachIndexed { pos, tokenIdx ->
                                            val word = currentExercise.tokens[tokenIdx]
                                            val trayInteraction = remember { MutableInteractionSource() }
                                            Surface(
                                                shape = RoundedCornerShape(10.dp),
                                                color = MaterialTheme.colorScheme.primary,
                                                modifier = Modifier
                                                    .defaultMinSize(minHeight = 48.dp)
                                                    .pressScale(trayInteraction, pressedScale = 0.92f)
                                                    .clip(RoundedCornerShape(10.dp))
                                                    .clickable(
                                                        interactionSource = trayInteraction,
                                                        indication = LocalIndication.current
                                                    ) {
                                                        selectedIndices.removeAt(pos)
                                                        checkedCorrect = null
                                                        persistTokens(currentExercise.id)
                                                        persistChecked(currentExercise.id, null)
                                                    }
                                            ) {
                                                Box(
                                                    contentAlignment = Alignment.Center,
                                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                                                ) {
                                                    Text(
                                                        text = word,
                                                        fontSize = 15.sp,
                                                        fontWeight = FontWeight.SemiBold,
                                                        color = MaterialTheme.colorScheme.onPrimary
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        // Available Token Pool
                        FlowRow(
                            modifier = Modifier
                                .fillMaxWidth()
                                .depthScrollItem(depthHost),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            shuffledOrder.forEach { tokenIdx ->
                                val isUsed = selectedIndices.contains(tokenIdx)
                                val word = currentExercise.tokens[tokenIdx]
                                val poolInteraction = remember { MutableInteractionSource() }
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = if (isUsed) MaterialTheme.colorScheme.background else MaterialTheme.colorScheme.surfaceVariant,
                                    border = BorderStroke(
                                        1.dp,
                                        if (isUsed) MinimalBorderSubtle else MaterialTheme.colorScheme.outline
                                    ),
                                    modifier = Modifier
                                        .defaultMinSize(minHeight = 48.dp)
                                        .pressScale(poolInteraction, pressedScale = 0.92f)
                                        .clip(RoundedCornerShape(10.dp))
                                        .clickable(
                                            enabled = !isUsed,
                                            interactionSource = poolInteraction,
                                            indication = LocalIndication.current
                                        ) {
                                            selectedIndices.add(tokenIdx)
                                            checkedCorrect = null
                                            persistTokens(currentExercise.id)
                                            persistChecked(currentExercise.id, null)
                                        }
                                        .testTag("sb_token_$tokenIdx")
                                ) {
                                    Box(
                                        contentAlignment = Alignment.Center,
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                                    ) {
                                        Text(
                                            text = word,
                                            fontSize = 15.sp,
                                            fontWeight = FontWeight.Medium,
                                            color = if (isUsed) MinimalTextMuted.copy(alpha = 0.35f) else MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                }
                            }
                        }

                        // Action Buttons
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .depthScrollItem(depthHost),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            OutlinedButton(
                                onClick = {
                                    selectedIndices.clear()
                                    checkedCorrect = null
                                    persistTokens(currentExercise.id)
                                    persistChecked(currentExercise.id, null)
                                },
                                enabled = selectedIndices.isNotEmpty(),
                                shape = RoundedCornerShape(12.dp),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                                modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                            ) {
                                Text("Clear", maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }

                            Button(
                                onClick = {
                                    val built = selectedIndices.joinToString(" ") { currentExercise.tokens[it] }
                                    val expected = currentExercise.answer.trimEnd('.', '?', '!', ' ').trim()
                                    val ok = built == expected
                                    if (checkedCorrect == null && !revealed) {
                                        attemptedCount += 1
                                        StudyProgressStore.putInt(context, "sb_attempted", attemptedCount)
                                        if (ok) {
                                            correctCount += 1
                                            streak += 1
                                            StudyProgressStore.putInt(context, "sb_correct", correctCount)
                                        } else {
                                            streak = 0
                                        }
                                        StudyProgressStore.putInt(context, "sb_streak", streak)
                                    }
                                    checkedCorrect = ok
                                    persistChecked(currentExercise.id, ok)
                                    if (ok) {
                                        viewModel.speakKorean(currentExercise.answer)
                                    }
                                },
                                enabled = selectedIndices.size == currentExercise.tokens.size,
                                shape = RoundedCornerShape(12.dp),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MaterialTheme.colorScheme.primary,
                                    contentColor = MaterialTheme.colorScheme.onPrimary
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .defaultMinSize(minHeight = 48.dp)
                                    .testTag("sb_check_btn")
                            ) {
                                Text("Check", fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }

                            OutlinedButton(
                                onClick = {
                                    revealed = true
                                    checkedCorrect = null
                                    selectedIndices.clear()
                                    selectedIndices.addAll(currentExercise.tokens.indices)
                                    StudyProgressStore.putBoolean(context, "sb_revealed_${currentExercise.id}", true)
                                    persistTokens(currentExercise.id)
                                    persistChecked(currentExercise.id, null)
                                },
                                shape = RoundedCornerShape(12.dp),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                                modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                            ) {
                                Text("Answer", maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                        }

                        // Feedback Banner
                        if (checkedCorrect != null || revealed) {
                            val isOk = checkedCorrect == true
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = if (isOk) MasteredGreenBg else MaterialTheme.colorScheme.surface,
                                border = BorderStroke(1.dp, if (isOk) MasteredGreen else MaterialTheme.colorScheme.outline),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .depthScrollItem(depthHost)
                            ) {
                                Row(
                                    modifier = Modifier.padding(14.dp),
                                    verticalAlignment = Alignment.Top,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = when {
                                                isOk -> "सही छ! (Correct)"
                                                revealed -> "सही वाक्य (Answer)"
                                                else -> "शब्दको क्रम मिलाउनुहोस् (Check order)"
                                            },
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (isOk) MasteredGreen else MaterialTheme.colorScheme.onSurface
                                        )
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            text = currentExercise.answer,
                                            fontSize = 16.5.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                    IconButton(
                                        onClick = { viewModel.speakKorean(currentExercise.answer) },
                                        modifier = Modifier.size(48.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                                            contentDescription = "Speak answer",
                                            tint = MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                }
                            }
                        }

                        // Prev / Next Navigation
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .depthScrollItem(depthHost),
                            horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterHorizontally)
                        ) {
                            OutlinedButton(
                                onClick = {
                                    if (currentIndex > 0) updateIndex(currentIndex - 1)
                                },
                                enabled = currentIndex > 0,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .defaultMinSize(minHeight = 48.dp)
                            ) {
                                Text("Previous", maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                            Button(
                                onClick = {
                                    val nextIdx = if (currentIndex + 1 < filteredExercises.size) currentIndex + 1 else 0
                                    updateIndex(nextIdx)
                                },
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MaterialTheme.colorScheme.primary,
                                    contentColor = MaterialTheme.colorScheme.onPrimary
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .defaultMinSize(minHeight = 48.dp)
                                    .testTag("sb_next_btn")
                            ) {
                                Text(
                                    if (currentIndex + 1 < filteredExercises.size) "Next" else "Restart",
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
