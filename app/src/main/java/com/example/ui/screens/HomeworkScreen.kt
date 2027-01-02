package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.snap
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.ExpandLess
import androidx.compose.material.icons.outlined.ExpandMore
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
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.DailyHomeworkRepository
import com.example.data.DailyHomeworkState
import com.example.data.HomeworkItem
import com.example.data.HomeworkTestQuestion
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.lazy.LazyListState
import com.example.ui.components.AppMotionSpecs
import com.example.ui.components.AppSprings
import com.example.ui.components.LocalReduceMotion
import com.example.ui.components.VoiceSpeedTopButton
import com.example.ui.components.depthScrollEffect
import com.example.ui.components.depthScrollItem
import com.example.ui.components.depthScrollViewport
import com.example.ui.components.pressScale
import com.example.ui.components.rememberAppHaptics
import com.example.ui.components.rememberDepthScrollViewport
import com.example.ui.components.subtleScrollSpring
import com.example.ui.theme.MasteredGreen
import com.example.ui.theme.MasteredGreenBg
import com.example.ui.theme.MinimalBorderSubtle
import com.example.ui.theme.MinimalTextMuted
import com.example.ui.theme.MinimalTextSecondary
import com.example.util.KoreanTTS
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private enum class HomeworkMode {
    STUDY,
    TEST
}

@Composable
fun HomeworkScreen(
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier,
    onOpenGrammarDetail: ((String) -> Unit)? = null
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val tts = remember(context) { KoreanTTS(context) }
    DisposableEffect(tts) {
        onDispose { tts.shutdown() }
    }

    var mode by remember { mutableStateOf(HomeworkMode.STUDY) }
    var homeworkState by remember { mutableStateOf<DailyHomeworkState?>(null) }
    var expandedItemId by remember { mutableStateOf<String?>(null) }

    var testQuestions by remember { mutableStateOf<List<HomeworkTestQuestion>>(emptyList()) }
    var testAttemptNonce by remember { mutableIntStateOf(0) }
    var currentQuestionIdx by remember { mutableIntStateOf(0) }
    val selectedAnswers = remember { mutableStateMapOf<Int, Int>() }
    var testFinished by remember { mutableStateOf(false) }

    BackHandler {
        if (mode == HomeworkMode.TEST) {
            mode = HomeworkMode.STUDY
        } else {
            onBackClick()
        }
    }

    LaunchedEffect(Unit) {
        homeworkState = withContext(Dispatchers.IO) {
            DailyHomeworkRepository.getTodayHomework(context)
        }
    }

    LaunchedEffect(mode, testAttemptNonce, homeworkState?.dateKey) {
        if (mode == HomeworkMode.TEST) {
            val items = homeworkState?.items.orEmpty()
            if (items.isNotEmpty()) {
                val generated = withContext(Dispatchers.IO) {
                    DailyHomeworkRepository.generateTestQuestions(context, items)
                }
                testQuestions = generated
                currentQuestionIdx = 0
                selectedAnswers.clear()
                testFinished = false
            }
        }
    }

    val startOrRestartTest: () -> Unit = {
        mode = HomeworkMode.TEST
        testAttemptNonce += 1
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .navigationBarsPadding()
    ) {
        MinimalOthersTopBar(
            title = "Daily Homework",
            onBackClick = {
                if (mode == HomeworkMode.TEST) {
                    mode = HomeworkMode.STUDY
                } else {
                    onBackClick()
                }
            },
            backTestTag = "homework_back_btn"
        ) {
            val state = homeworkState
            if (state != null) {
                Text(
                    text = "${state.studiedCount}/${state.totalCount}",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = MinimalTextMuted,
                    modifier = Modifier
                        .padding(end = 2.dp)
                        .testTag("homework_progress_label")
                )
            }
            VoiceSpeedTopButton(testTag = "homework_speed_btn")
        }
        HorizontalDivider(color = MinimalBorderSubtle, thickness = 1.dp)

        val currentState = homeworkState
        if (currentState == null) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
            }
        } else {
            // Minimal Study / Test toggle
            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.TopCenter
            ) {
                HomeworkModeSwitcher(
                    mode = mode,
                    onSelectMode = { chosen ->
                        if (chosen == HomeworkMode.TEST && mode != HomeworkMode.TEST) {
                            startOrRestartTest()
                        } else {
                            mode = chosen
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 760.dp)
                        .padding(horizontal = 16.dp, vertical = 10.dp)
                )
            }

            when (mode) {
                HomeworkMode.STUDY -> {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth(),
                        contentAlignment = Alignment.TopCenter
                    ) {
                        val studyListState = rememberLazyListState()
                        LazyColumn(
                            state = studyListState,
                            modifier = Modifier
                                .fillMaxSize()
                                .widthIn(max = 760.dp),
                            contentPadding = PaddingValues(bottom = 12.dp)
                        ) {
                            itemsIndexed(
                                items = currentState.items,
                                key = { _, item -> item.id },
                                contentType = { _, _ -> "homework_study_row" }
                            ) { idx, item ->
                                val isStudied = item.id in currentState.studiedIds
                                val isExpanded = expandedItemId == item.id

                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .depthScrollEffect(studyListState, item.id)
                                ) {
                                    HomeworkStudyRow(
                                        number = idx + 1,
                                        item = item,
                                        isStudied = isStudied,
                                        isExpanded = isExpanded,
                                        onToggleExpand = {
                                            expandedItemId = if (isExpanded) null else item.id
                                        },
                                        onToggleStudied = {
                                            scope.launch {
                                                homeworkState = withContext(Dispatchers.IO) {
                                                    DailyHomeworkRepository.setItemStudied(
                                                        context = context,
                                                        itemId = item.id,
                                                        studied = !isStudied
                                                    )
                                                }
                                            }
                                        },
                                        onSpeak = { text -> tts.speak(text) },
                                        onOpenGrammarDetail = onOpenGrammarDetail
                                    )
                                    if (idx < currentState.items.lastIndex) {
                                        HorizontalDivider(
                                            color = MinimalBorderSubtle,
                                            thickness = 1.dp,
                                            modifier = Modifier.padding(horizontal = 16.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    HorizontalDivider(color = MinimalBorderSubtle, thickness = 1.dp)
                    Box(
                        modifier = Modifier.fillMaxWidth(),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .widthIn(max = 760.dp)
                                .padding(horizontal = 16.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            if (!currentState.allStudied) {
                                TextButton(
                                    onClick = {
                                        scope.launch {
                                            homeworkState = withContext(Dispatchers.IO) {
                                                DailyHomeworkRepository.markAllStudied(context)
                                            }
                                        }
                                    },
                                    modifier = Modifier
                                        .defaultMinSize(minHeight = 48.dp)
                                        .testTag("homework_mark_all_btn")
                                ) {
                                    Text(
                                        text = "Mark all",
                                        fontSize = 13.5.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        maxLines = 1
                                    )
                                }
                            }

                            Button(
                                onClick = startOrRestartTest,
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MaterialTheme.colorScheme.primary,
                                    contentColor = MaterialTheme.colorScheme.onPrimary
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .defaultMinSize(minHeight = 48.dp)
                                    .testTag("homework_start_test_btn")
                            ) {
                                Text(
                                    text = if (currentState.testCompleted) "Retake Test" else "Take Test",
                                    fontSize = 14.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }

                HomeworkMode.TEST -> {
                    if (testQuestions.isEmpty()) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth(),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                        }
                    } else if (testFinished) {
                        val correctCount = remember(testQuestions, selectedAnswers.size) {
                            testQuestions.indices.count { i ->
                                selectedAnswers[i] == testQuestions[i].correctIndex
                            }
                        }
                        HomeworkTestResultsView(
                            questions = testQuestions,
                            selectedAnswers = selectedAnswers,
                            correctCount = correctCount,
                            onSpeak = { tts.speak(it) },
                            onBackToStudy = { mode = HomeworkMode.STUDY },
                            onRetakeTest = startOrRestartTest,
                            modifier = Modifier.weight(1f)
                        )
                    } else {
                        val question = testQuestions[currentQuestionIdx.coerceIn(0, testQuestions.lastIndex)]
                        val chosenOpt = selectedAnswers[currentQuestionIdx]
                        val correctSoFar = selectedAnswers.entries.count { (qIdx, ansIdx) ->
                            testQuestions.getOrNull(qIdx)?.correctIndex == ansIdx
                        }

                        HomeworkTestQuestionView(
                            questionIndex = currentQuestionIdx,
                            totalQuestions = testQuestions.size,
                            correctSoFar = correctSoFar,
                            question = question,
                            chosenOption = chosenOpt,
                            onSelectOption = { optIdx ->
                                if (chosenOpt == null) {
                                    selectedAnswers[currentQuestionIdx] = optIdx
                                }
                            },
                            onSpeak = { tts.speak(it) },
                            onNextOrFinish = {
                                if (currentQuestionIdx < testQuestions.lastIndex) {
                                    currentQuestionIdx += 1
                                } else {
                                    val finalScore = testQuestions.indices.count { i ->
                                        selectedAnswers[i] == testQuestions[i].correctIndex
                                    }
                                    testFinished = true
                                    scope.launch {
                                        homeworkState = withContext(Dispatchers.IO) {
                                            DailyHomeworkRepository.saveTestResult(context, finalScore)
                                        }
                                    }
                                }
                            },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun HomeworkModeSwitcher(
    mode: HomeworkMode,
    onSelectMode: (HomeworkMode) -> Unit,
    modifier: Modifier = Modifier
) {
    val reduceMotion = LocalReduceMotion.current
    val appHaptics = rememberAppHaptics()
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = modifier
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(3.dp),
            horizontalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            listOf(
                HomeworkMode.STUDY to "Study",
                HomeworkMode.TEST to "Test"
            ).forEach { (tabMode, label) ->
                val selected = mode == tabMode
                val tabInteraction = remember { MutableInteractionSource() }
                val containerColor by animateColorAsState(
                    targetValue = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface,
                    animationSpec = AppSprings.colorDetent(reduceMotion),
                    label = "homework_tab_bg"
                )
                val labelColor by animateColorAsState(
                    targetValue = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                    animationSpec = AppSprings.colorDetent(reduceMotion),
                    label = "homework_tab_fg"
                )
                Surface(
                    onClick = {
                        appHaptics.tap()
                        onSelectMode(tabMode)
                    },
                    interactionSource = tabInteraction,
                    shape = RoundedCornerShape(9.dp),
                    color = containerColor,
                    modifier = Modifier
                        .weight(1f)
                        .defaultMinSize(minHeight = 48.dp)
                        .pressScale(tabInteraction, pressedScale = 0.96f)
                        .testTag(
                            if (tabMode == HomeworkMode.STUDY) "homework_tab_study" else "homework_tab_test"
                        )
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = label,
                            fontSize = 13.5.sp,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                            color = labelColor,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun HomeworkStudyRow(
    number: Int,
    item: HomeworkItem,
    isStudied: Boolean,
    isExpanded: Boolean,
    onToggleExpand: () -> Unit,
    onToggleStudied: () -> Unit,
    onSpeak: (String) -> Unit,
    onOpenGrammarDetail: ((String) -> Unit)? = null
) {
    val hasDetails = item.explanation.isNotBlank() || item.exampleKorean.isNotBlank()
    val reduceMotion = LocalReduceMotion.current
    val appHaptics = rememberAppHaptics()
    val rowInteraction = remember { MutableInteractionSource() }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .subtleScrollSpring(key = "hw_${item.id}")
            .pressScale(rowInteraction, pressedScale = 0.955f)
            .clickable(
                enabled = hasDetails,
                interactionSource = rowInteraction,
                indication = LocalIndication.current,
                onClick = onToggleExpand
            )
            .padding(start = 16.dp, end = 4.dp, top = 12.dp, bottom = 12.dp)
            .testTag("homework_study_card_${item.id}")
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "$number",
                fontSize = 12.5.sp,
                fontWeight = FontWeight.Medium,
                color = MinimalTextMuted,
                modifier = Modifier.width(24.dp)
            )

            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(end = 4.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = item.korean,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    lineHeight = 22.sp,
                    color = MaterialTheme.colorScheme.onSurface
                )
                if (item.nepaliMeaning.isNotBlank()) {
                    Text(
                        text = item.nepaliMeaning,
                        fontSize = 13.5.sp,
                        lineHeight = 19.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                if (item.englishMeaning.isNotBlank()) {
                    Text(
                        text = item.englishMeaning,
                        fontSize = 12.5.sp,
                        lineHeight = 17.sp,
                        color = MinimalTextMuted
                    )
                }
            }

            if (hasDetails) {
                Icon(
                    imageVector = if (isExpanded) Icons.Outlined.ExpandLess else Icons.Outlined.ExpandMore,
                    contentDescription = if (isExpanded) "Collapse example" else "Expand example",
                    tint = MinimalTextMuted,
                    modifier = Modifier.size(18.dp)
                )
            }

            IconButton(
                onClick = { onSpeak(item.korean) },
                modifier = Modifier
                    .size(48.dp)
                    .testTag("homework_speak_btn_${item.id}")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                    contentDescription = "Listen to ${item.korean}",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(19.dp)
                )
            }

            IconButton(
                onClick = {
                    appHaptics.tick()
                    onToggleStudied()
                },
                modifier = Modifier
                    .size(48.dp)
                    .testTag("homework_studied_btn_${item.id}")
            ) {
                Icon(
                    imageVector = if (isStudied) Icons.Filled.CheckCircle else Icons.Outlined.CheckCircle,
                    contentDescription = if (isStudied) "Marked as studied" else "Mark as studied",
                    tint = if (isStudied) MasteredGreen else MinimalTextMuted,
                    modifier = Modifier.size(20.dp)
                )
            }
        }

        AnimatedVisibility(
            visible = isExpanded && hasDetails,
            enter = AppMotionSpecs.expandFadeIn(reduceMotion),
            exit = AppMotionSpecs.shrinkFadeOut(reduceMotion)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 24.dp, end = 12.dp, top = 8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                if (item.explanation.isNotBlank()) {
                    if (com.example.ui.components.looksLikeMarkdown(item.explanation)) {
                        com.example.ui.components.GrammarMarkdownView(
                            markdown = item.explanation,
                            compact = true,
                            onSpeakKorean = onSpeak
                        )
                    } else {
                        Text(
                            text = item.explanation,
                            fontSize = 12.5.sp,
                            lineHeight = 18.sp,
                            color = MinimalTextSecondary
                        )
                    }
                }
                if (item.exampleKorean.isNotBlank()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Text(
                                text = item.exampleKorean,
                                fontSize = 13.5.sp,
                                fontWeight = FontWeight.Medium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            if (item.exampleNepali.isNotBlank()) {
                                Text(
                                    text = item.exampleNepali,
                                    fontSize = 12.5.sp,
                                    color = MinimalTextSecondary
                                )
                            }
                        }
                        IconButton(
                            onClick = { onSpeak(item.exampleKorean) },
                            modifier = Modifier.size(48.dp)
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                                contentDescription = "Listen to example sentence",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
                if (item.id.startsWith("gram_") && onOpenGrammarDetail != null) {
                    TextButton(
                        onClick = { onOpenGrammarDetail(item.id.removePrefix("gram_")) },
                        contentPadding = PaddingValues(horizontal = 0.dp, vertical = 4.dp),
                        modifier = Modifier
                            .defaultMinSize(minHeight = 48.dp)
                            .testTag("homework_open_full_guide_${item.id}")
                    ) {
                        Text(
                            text = "Open full guide →",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun HomeworkTestQuestionView(
    questionIndex: Int,
    totalQuestions: Int,
    correctSoFar: Int,
    question: HomeworkTestQuestion,
    chosenOption: Int?,
    onSelectOption: (Int) -> Unit,
    onSpeak: (String) -> Unit,
    onNextOrFinish: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxWidth()) {
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentAlignment = Alignment.TopCenter
        ) {
            val qScrollState = rememberScrollState()
            val qDepthHost = rememberDepthScrollViewport(qScrollState)
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 720.dp)
                    .depthScrollViewport(qDepthHost)
                    .verticalScroll(qScrollState)
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .depthScrollItem(qDepthHost),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${questionIndex + 1} / $totalQuestions",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = MinimalTextMuted,
                        modifier = Modifier.testTag("homework_test_counter")
                    )
                    Text(
                        text = "$correctSoFar correct",
                        fontSize = 13.sp,
                        color = MinimalTextMuted
                    )
                }

                Spacer(modifier = Modifier.height(2.dp))

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .depthScrollItem(qDepthHost),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = question.prompt,
                        fontSize = 21.sp,
                        lineHeight = 28.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("homework_test_prompt")
                    )
                    if (question.direction == com.example.data.HomeworkQuestionDirection.KOREAN_TO_MEANING || chosenOption != null) {
                        IconButton(
                            onClick = { onSpeak(question.item.korean) },
                            modifier = Modifier.size(48.dp)
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                                contentDescription = "Listen to ${question.item.korean}",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(21.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                question.options.forEachIndexed { optIdx, optionText ->
                    val isAnswered = chosenOption != null
                    val isSelected = chosenOption == optIdx
                    val isCorrect = optIdx == question.correctIndex

                    val bgColor = when {
                        !isAnswered -> MaterialTheme.colorScheme.surface
                        isCorrect -> MasteredGreenBg
                        isSelected && !isCorrect -> MaterialTheme.colorScheme.errorContainer
                        else -> MaterialTheme.colorScheme.surface
                    }
                    val borderColor = when {
                        !isAnswered -> MaterialTheme.colorScheme.outline
                        isCorrect -> MasteredGreen
                        isSelected && !isCorrect -> MaterialTheme.colorScheme.error
                        else -> MinimalBorderSubtle
                    }
                    val textColor = when {
                        !isAnswered -> MaterialTheme.colorScheme.onSurface
                        isCorrect -> MasteredGreen
                        isSelected && !isCorrect -> MaterialTheme.colorScheme.onErrorContainer
                        else -> MinimalTextSecondary
                    }

                    val optInteraction = remember { MutableInteractionSource() }
                    Surface(
                        onClick = { onSelectOption(optIdx) },
                        enabled = !isAnswered,
                        interactionSource = optInteraction,
                        shape = RoundedCornerShape(12.dp),
                        color = bgColor,
                        border = BorderStroke(1.dp, borderColor),
                        modifier = Modifier
                            .fillMaxWidth()
                            .depthScrollItem(qDepthHost)
                            .defaultMinSize(minHeight = 48.dp)
                            .pressScale(optInteraction, pressedScale = 0.955f)
                            .testTag("homework_test_option_$optIdx")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text(
                                text = "${'A' + optIdx}",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = textColor
                            )
                            Text(
                                text = optionText,
                                fontSize = 14.5.sp,
                                lineHeight = 20.sp,
                                fontWeight = if (isSelected || (isAnswered && isCorrect)) FontWeight.SemiBold else FontWeight.Normal,
                                color = textColor,
                                modifier = Modifier.weight(1f)
                            )
                            if (isAnswered && isCorrect) {
                                Icon(
                                    imageVector = Icons.Filled.Check,
                                    contentDescription = "Correct option",
                                    tint = MasteredGreen,
                                    modifier = Modifier.size(18.dp)
                                )
                            } else if (isAnswered && isSelected) {
                                Icon(
                                    imageVector = Icons.Filled.Close,
                                    contentDescription = "Incorrect selection",
                                    tint = MaterialTheme.colorScheme.error,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }

                val reduceMotion = LocalReduceMotion.current
                AnimatedVisibility(
                    visible = chosenOption != null && question.item.exampleKorean.isNotBlank(),
                    enter = AppMotionSpecs.expandFadeIn(reduceMotion),
                    exit = AppMotionSpecs.shrinkFadeOut(reduceMotion)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        HorizontalDivider(color = MinimalBorderSubtle, thickness = 1.dp)
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = question.item.exampleKorean,
                            fontSize = 13.5.sp,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        if (question.item.exampleNepali.isNotBlank()) {
                            Text(
                                text = question.item.exampleNepali,
                                fontSize = 12.5.sp,
                                color = MinimalTextMuted
                            )
                        }
                    }
                }
            }
        }

        HorizontalDivider(color = MinimalBorderSubtle, thickness = 1.dp)
        Box(
            modifier = Modifier.fillMaxWidth(),
            contentAlignment = Alignment.Center
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 720.dp)
                    .padding(horizontal = 16.dp, vertical = 10.dp)
            ) {
                Button(
                    onClick = onNextOrFinish,
                    enabled = chosenOption != null,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("homework_test_next_btn")
                ) {
                    Text(
                        text = if (questionIndex < totalQuestions - 1) "Next" else "Finish",
                        fontSize = 14.5.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
private fun HomeworkTestResultsView(
    questions: List<HomeworkTestQuestion>,
    selectedAnswers: Map<Int, Int>,
    correctCount: Int,
    onSpeak: (String) -> Unit,
    onBackToStudy: () -> Unit,
    onRetakeTest: () -> Unit,
    modifier: Modifier = Modifier
) {
    val total = questions.size.coerceAtLeast(1)
    val percent = (correctCount * 100) / total
    val missedItems = remember(questions, selectedAnswers.size) {
        questions.mapIndexedNotNull { idx, q ->
            if (selectedAnswers[idx] != q.correctIndex) q.item else null
        }
    }
    val rememberedItems = remember(questions, selectedAnswers.size) {
        questions.mapIndexedNotNull { idx, q ->
            if (selectedAnswers[idx] == q.correctIndex) q.item else null
        }
    }

    Column(modifier = modifier.fillMaxWidth()) {
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentAlignment = Alignment.TopCenter
        ) {
            val resultsListState = rememberLazyListState()
            LazyColumn(
                state = resultsListState,
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 760.dp),
                contentPadding = PaddingValues(vertical = 12.dp)
            ) {
                item(key = "hw_result_summary") {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .depthScrollEffect(resultsListState, "hw_result_summary")
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 10.dp)
                                .testTag("homework_result_summary"),
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Text(
                                text = "$correctCount / $total  ($percent%)",
                                fontSize = 26.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = if (missedItems.isEmpty()) "All remembered." else "${missedItems.size} missed",
                                fontSize = 13.5.sp,
                                color = MinimalTextSecondary
                            )
                        }
                        HorizontalDivider(
                            color = MinimalBorderSubtle,
                            thickness = 1.dp,
                            modifier = Modifier.padding(top = 6.dp)
                        )
                    }
                }

                if (missedItems.isNotEmpty()) {
                    item(key = "hw_missed_hdr") {
                        Text(
                            text = "Missed",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onBackground,
                            modifier = Modifier
                                .fillMaxWidth()
                                .depthScrollEffect(resultsListState, "hw_missed_hdr")
                                .padding(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 4.dp)
                        )
                    }
                    itemsIndexed(missedItems, key = { _, item -> "missed_${item.id}" }) { idx, item ->
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .depthScrollEffect(resultsListState, "missed_${item.id}")
                        ) {
                            HomeworkReviewRow(item = item, remembered = false, onSpeak = onSpeak)
                            if (idx < missedItems.lastIndex) {
                                HorizontalDivider(
                                    color = MinimalBorderSubtle,
                                    thickness = 1.dp,
                                    modifier = Modifier.padding(horizontal = 16.dp)
                                )
                            }
                        }
                    }
                }

                if (rememberedItems.isNotEmpty()) {
                    item(key = "hw_remembered_hdr") {
                        Text(
                            text = "Remembered",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = MasteredGreen,
                            modifier = Modifier
                                .fillMaxWidth()
                                .depthScrollEffect(resultsListState, "hw_remembered_hdr")
                                .padding(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 4.dp)
                        )
                    }
                    itemsIndexed(rememberedItems, key = { _, item -> "ok_${item.id}" }) { idx, item ->
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .depthScrollEffect(resultsListState, "ok_${item.id}")
                        ) {
                            HomeworkReviewRow(item = item, remembered = true, onSpeak = onSpeak)
                            if (idx < rememberedItems.lastIndex) {
                                HorizontalDivider(
                                    color = MinimalBorderSubtle,
                                    thickness = 1.dp,
                                    modifier = Modifier.padding(horizontal = 16.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        HorizontalDivider(color = MinimalBorderSubtle, thickness = 1.dp)
        Box(
            modifier = Modifier.fillMaxWidth(),
            contentAlignment = Alignment.Center
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 760.dp)
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = onBackToStudy,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    modifier = Modifier
                        .weight(1f)
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("homework_result_study_btn")
                ) {
                    Text("Study", fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                }
                Button(
                    onClick = onRetakeTest,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("homework_result_retake_btn")
                ) {
                    Text("Retake", fontSize = 14.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun HomeworkReviewRow(
    item: HomeworkItem,
    remembered: Boolean,
    onSpeak: (String) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 16.dp, end = 4.dp, top = 8.dp, bottom = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = item.korean,
                fontSize = 15.5.sp,
                fontWeight = FontWeight.SemiBold,
                color = if (remembered) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.error
            )
            Text(
                text = item.primaryMeaningLabel(),
                fontSize = 12.5.sp,
                color = MinimalTextSecondary
            )
        }
        IconButton(
            onClick = { onSpeak(item.korean) },
            modifier = Modifier.size(48.dp)
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                contentDescription = "Listen to ${item.korean}",
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(19.dp)
            )
        }
    }
}
