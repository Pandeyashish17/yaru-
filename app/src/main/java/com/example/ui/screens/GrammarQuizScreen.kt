package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.snap
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.GrammarQuizQuestion
import com.example.data.GrammarQuizRepository
import com.example.ui.GrammarViewModel
import com.example.ui.components.AppMotionSpecs
import com.example.ui.components.AppSprings
import com.example.ui.components.LocalReduceMotion
import com.example.ui.components.depthScrollItem
import com.example.ui.components.depthScrollViewport
import com.example.ui.components.pressScale
import com.example.ui.components.rememberAppHaptics
import com.example.ui.components.rememberDepthScrollViewport
import com.example.ui.components.rememberPersistentScrollState
import com.example.ui.theme.MasteredGreen
import com.example.ui.theme.MasteredGreenBg
import com.example.ui.theme.MinimalBorderSubtle
import com.example.ui.theme.MinimalTextMuted
import com.example.ui.theme.MinimalTextSecondary
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

private val hangulRegex = Regex("[\\uAC00-\\uD7A3]")

@Composable
fun GrammarQuizScreen(
    viewModel: GrammarViewModel,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler { onBackClick() }
    val context = LocalContext.current
    val reduceMotion = LocalReduceMotion.current
    val appHaptics = rememberAppHaptics()

    val allQuestions by produceState<List<GrammarQuizQuestion>?>(initialValue = null, context) {
        value = withContext(Dispatchers.IO) { GrammarQuizRepository.loadQuestions(context) }
    }

    var currentIndex by remember {
        mutableIntStateOf(GrammarQuizRepository.getLastQuestionIndex(context))
    }

    val questions = allQuestions.orEmpty()

    LaunchedEffect(questions.size) {
        if (questions.isNotEmpty()) {
            val saved = GrammarQuizRepository.getLastQuestionIndex(context)
            currentIndex = saved.coerceIn(0, questions.lastIndex)
        }
    }

    val selectedAnswers = remember {
        mutableStateMapOf<String, Int>().apply {
            putAll(GrammarQuizRepository.getSelectedAnswers(context))
        }
    }
    var correctCount by remember { mutableIntStateOf(GrammarQuizRepository.getCorrectCount(context)) }
    var attemptedCount by remember { mutableIntStateOf(GrammarQuizRepository.getAttemptedCount(context)) }
    var showJumpDialog by remember { mutableStateOf(false) }

    val navigateToIndex: (Int) -> Unit = { target ->
        if (questions.isNotEmpty()) {
            val clamped = target.coerceIn(0, questions.lastIndex)
            currentIndex = clamped
            GrammarQuizRepository.saveLastQuestionIndex(context, clamped)
        }
    }

    val currentQuestion = questions.getOrNull(
        currentIndex.coerceIn(0, (questions.size - 1).coerceAtLeast(0))
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .navigationBarsPadding()
    ) {
        MinimalOthersTopBar(
            title = "Grammar Quiz",
            onBackClick = onBackClick,
            backTestTag = "quiz_back_btn"
        ) {
            if (questions.isNotEmpty()) {
                TextButton(
                    onClick = { showJumpDialog = true },
                    modifier = Modifier
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("quiz_jump_btn")
                ) {
                    Text(
                        text = "#${currentIndex + 1}",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
        HorizontalDivider(color = MinimalBorderSubtle, thickness = 1.dp)

        if (allQuestions == null) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
            }
        } else if (currentQuestion != null) {
            val chosenOption = selectedAnswers[currentQuestion.id]

            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.TopCenter
            ) {
                val quizScroll = rememberPersistentScrollState(
                    key = "grammar_quiz_$currentIndex",
                    isReady = true
                )
                val depthHost = rememberDepthScrollViewport(quizScroll)
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = 720.dp)
                        .depthScrollViewport(depthHost)
                        .verticalScroll(quizScroll)
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    if (currentIndex == 0) {
                        SectionIntroCard(
                            spec = SectionIntroSpec(
                                summaryNepali = "यो बहुवैकल्पिक अभ्यास (Multiple-Choice Quiz) ले तपाईंले सिकेको कोरियाली व्याकरण (Grammar), कण (Particles) र शब्दको अर्थ जाँच गर्छ। प्रश्नमा दिइएको वाक्यको खाली ठाउँ वा नेपाली अर्थ ध्यान दिएर पढ्नुहोस्, चारवटा विकल्प (A, B, C, D) मध्ये सही उत्तर छान्नुहोस् र तुरुन्तै तल आउने व्याख्या (Explanation) पढ्नुहोस्। यो परिचय पहिलो प्रश्नमा मात्र देखिन्छ; अर्को प्रश्नमा जाँदा स्वतः हट्छ।",
                                examples = listOf(
                                    SectionIntroExample("학교___ 가요. → 에", "दिशा वा जाने ठाउँ जनाउन '에' कण लाग्छ (म स्कूल जान्छु)।"),
                                    SectionIntroExample("밥___ 먹어요. → 을", "कर्म (Object) जनाउन batchim भएको शब्दमा '을' लाग्छ (भात खान्छु)।"),
                                    SectionIntroExample("비가 와___ 안 나갔어요. → 서", "कारण जनाउन '-아서/어서' लाग्छ (पानी परेर बाहिर गइनँ)।"),
                                    SectionIntroExample("어제 영화를 ___. → 봤어요", "भूतकाल (Past Tense) जनाउने शब्द '어제 (हिजो)' भएकाले '봤어요 (हेरेँ)' हुन्छ।")
                                ),
                                testTag = "grammar_quiz_intro_card"
                            ),
                            modifier = Modifier.depthScrollItem(depthHost)
                        )
                    }

                    // Minimalist Question Card
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                        modifier = Modifier
                            .fillMaxWidth()
                            .depthScrollItem(depthHost)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "${currentIndex + 1} / ${questions.size}",
                                    fontSize = 12.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MinimalTextMuted,
                                    modifier = Modifier.testTag("quiz_counter_label")
                                )
                                if (attemptedCount > 0) {
                                    Text(
                                        text = "$correctCount / $attemptedCount",
                                        fontSize = 12.5.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = MinimalTextMuted
                                    )
                                }
                            }

                            if (currentQuestion.mode == "meaning") {
                                Text(
                                    text = currentQuestion.questionNepali,
                                    fontSize = 13.sp,
                                    color = MinimalTextMuted,
                                    modifier = Modifier.testTag("quiz_question_nepali")
                                )
                                Text(
                                    text = currentQuestion.questionKorean,
                                    fontSize = 21.sp,
                                    lineHeight = 29.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.testTag("quiz_question_korean")
                                )
                            } else {
                                Text(
                                    text = currentQuestion.questionKorean,
                                    fontSize = 20.sp,
                                    lineHeight = 28.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.testTag("quiz_question_korean")
                                )
                                Text(
                                    text = currentQuestion.questionNepali,
                                    fontSize = 14.5.sp,
                                    lineHeight = 20.sp,
                                    color = MinimalTextSecondary,
                                    modifier = Modifier.testTag("quiz_question_nepali")
                                )
                            }
                        }
                    }

                    // 4 Multiple Choice Options
                    val optionLetters = listOf("A", "B", "C", "D")
                    currentQuestion.options.forEachIndexed { optIdx, optionText ->
                        val isPicked = chosenOption == optIdx
                        val isRight = optIdx == currentQuestion.correctIndex

                        val targetBg = when {
                            chosenOption == null -> MaterialTheme.colorScheme.surface
                            isRight -> MasteredGreenBg
                            isPicked -> MaterialTheme.colorScheme.error.copy(alpha = 0.14f)
                            else -> MaterialTheme.colorScheme.surface
                        }
                        val targetBorderColor = when {
                            chosenOption == null -> MaterialTheme.colorScheme.outline
                            isRight -> MasteredGreen
                            isPicked -> MaterialTheme.colorScheme.error
                            else -> MinimalBorderSubtle
                        }
                        val bg by animateColorAsState(
                            targetValue = targetBg,
                            animationSpec = AppSprings.colorDetent(reduceMotion),
                            label = "quiz_opt_bg_$optIdx"
                        )
                        val borderColor by animateColorAsState(
                            targetValue = targetBorderColor,
                            animationSpec = AppSprings.colorDetent(reduceMotion),
                            label = "quiz_opt_border_$optIdx"
                        )
                        val optionInteraction = remember(currentQuestion.id, optIdx) { MutableInteractionSource() }

                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = bg,
                            border = BorderStroke(1.dp, borderColor),
                            modifier = Modifier
                                .fillMaxWidth()
                                .depthScrollItem(depthHost)
                                .defaultMinSize(minHeight = 52.dp)
                                .then(
                                    if (chosenOption == null) {
                                        Modifier.pressScale(optionInteraction, pressedScale = 0.98f)
                                    } else {
                                        Modifier
                                    }
                                )
                                .clip(RoundedCornerShape(14.dp))
                                .clickable(
                                    interactionSource = optionInteraction,
                                    indication = LocalIndication.current
                                ) {
                                    if (chosenOption == null) {
                                        appHaptics(HapticFeedbackType.TextHandleMove)
                                        selectedAnswers[currentQuestion.id] = optIdx
                                        attemptedCount += 1
                                        val isRightAnswer = optIdx == currentQuestion.correctIndex
                                        if (isRightAnswer) {
                                            correctCount += 1
                                        }
                                        GrammarQuizRepository.saveSelectedAnswers(context, selectedAnswers.toMap())
                                        GrammarQuizRepository.saveScore(context, correctCount, attemptedCount)
                                        GrammarQuizRepository.saveLastQuestionIndex(
                                            context,
                                            currentIndex
                                        )
                                    }
                                }
                                .testTag("quiz_option_$optIdx")
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Text(
                                    text = optionLetters.getOrElse(optIdx) { "" },
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (chosenOption != null && isRight) MasteredGreen else MinimalTextMuted
                                )
                                Text(
                                    text = optionText,
                                    fontSize = 15.5.sp,
                                    fontWeight = if (isPicked || (chosenOption != null && isRight)) FontWeight.Bold else FontWeight.Medium,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }

                    // Explanation & Audio Playback after answering
                    AnimatedVisibility(
                        visible = chosenOption != null,
                        enter = AppMotionSpecs.expandFadeIn(reduceMotion),
                        exit = AppMotionSpecs.shrinkFadeOut(reduceMotion),
                        modifier = Modifier.depthScrollItem(depthHost)
                    ) {
                        val isCorrect = chosenOption == currentQuestion.correctIndex
                        val answerText = currentQuestion.options.getOrNull(currentQuestion.correctIndex).orEmpty()
                        val spokenSentence = remember(currentQuestion) {
                            if (currentQuestion.mode == "meaning") {
                                if (hangulRegex.containsMatchIn(currentQuestion.questionKorean)) {
                                    currentQuestion.questionKorean
                                } else {
                                    answerText
                                }
                            } else {
                                currentQuestion.questionKorean.replace("_____", answerText)
                            }
                        }
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = if (isCorrect) MasteredGreenBg else MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, if (isCorrect) MasteredGreen else MaterialTheme.colorScheme.outline),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.Top,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = if (isCorrect) "सही छ! (Correct)" else "सही उत्तर: $answerText",
                                        fontSize = 13.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isCorrect) MasteredGreen else MaterialTheme.colorScheme.onSurface
                                    )
                                    if (currentQuestion.explanationNepali.isNotBlank()) {
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            text = currentQuestion.explanationNepali,
                                            fontSize = 12.5.sp,
                                            color = MinimalTextSecondary
                                        )
                                    }
                                }
                                if (hangulRegex.containsMatchIn(spokenSentence)) {
                                    IconButton(
                                        onClick = { viewModel.speakKorean(spokenSentence) },
                                        modifier = Modifier
                                            .size(48.dp)
                                            .testTag("quiz_speak_btn")
                                    ) {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                                            contentDescription = "Listen Korean",
                                            tint = MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Bottom Previous / Next Navigation Bar
            HorizontalDivider(color = MinimalBorderSubtle, thickness = 1.dp)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surface),
                contentAlignment = Alignment.Center
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 720.dp)
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedButton(
                        onClick = {
                            appHaptics(HapticFeedbackType.TextHandleMove)
                            navigateToIndex(currentIndex - 1)
                        },
                        enabled = currentIndex > 0,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .defaultMinSize(minHeight = 48.dp)
                            .testTag("quiz_prev_btn")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Previous",
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    Button(
                        onClick = {
                            appHaptics(HapticFeedbackType.TextHandleMove)
                            IntroAutoHideBus.dismissPermanently(context, "grammar_quiz_intro_card")
                            IntroAutoHideBus.notifyNextClicked()
                            val nextIdx = if (currentIndex + 1 < questions.size) currentIndex + 1 else 0
                            navigateToIndex(nextIdx)
                        },
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .defaultMinSize(minHeight = 48.dp)
                            .testTag("quiz_next_btn")
                    ) {
                        Text(
                            text = if (currentIndex + 1 < questions.size) "Next" else "Restart",
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    }

    if (showJumpDialog && questions.isNotEmpty()) {
        var jumpInput by remember(currentIndex) { mutableStateOf("${currentIndex + 1}") }
        AlertDialog(
            onDismissRequest = { showJumpDialog = false },
            title = { Text("Jump to Question", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Enter question number (1 – ${questions.size})",
                        fontSize = 13.sp,
                        color = MinimalTextSecondary
                    )
                    OutlinedTextField(
                        value = jumpInput,
                        onValueChange = { txt -> jumpInput = txt.filter { it.isDigit() } },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth().testTag("quiz_jump_input")
                    )
                    if (attemptedCount > 0 || currentIndex > 0) {
                        TextButton(
                            onClick = {
                                GrammarQuizRepository.clearQuizProgress(context)
                                selectedAnswers.clear()
                                correctCount = 0
                                attemptedCount = 0
                                currentIndex = 0
                                showJumpDialog = false
                            },
                            modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                        ) {
                            Text(
                                text = "Reset Quiz Progress",
                                color = MaterialTheme.colorScheme.error,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val num = jumpInput.toIntOrNull()
                        if (num != null) {
                            navigateToIndex((num - 1).coerceIn(0, questions.lastIndex))
                        }
                        showJumpDialog = false
                    }
                ) {
                    Text("Go")
                }
            },
            dismissButton = {
                TextButton(onClick = { showJumpDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}
