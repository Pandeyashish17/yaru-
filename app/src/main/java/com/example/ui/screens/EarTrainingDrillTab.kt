package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.EarDrillFilter
import com.example.data.EarDrillQuestion
import com.example.data.EarTrainingRepository
import com.example.data.StudyProgressStore
import com.example.ui.GrammarViewModel
import com.example.ui.theme.MasteredGreen
import com.example.ui.theme.MasteredGreenBg
import com.example.ui.theme.MinimalBorder
import com.example.ui.components.depthScrollItem
import com.example.ui.components.depthScrollViewport
import com.example.ui.components.rememberDepthScrollViewport
import com.example.ui.components.rememberNavScrollState
import com.example.ui.components.rememberNavState
import com.example.ui.theme.MinimalBorderSubtle
import com.example.ui.theme.MinimalTextMuted
import com.example.ui.theme.MinimalTextSecondary

@Composable
internal fun EarTrainingDrillTab(
    viewModel: GrammarViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val keyboardController = LocalSoftwareKeyboardController.current

    var selectedFilter by rememberNavState("ear_drill_filter") { EarDrillFilter.ALL }
    var drillSeed by remember { mutableIntStateOf(0) }
    val questions = remember(selectedFilter, drillSeed) {
        EarTrainingRepository.buildDrillQueue(context, selectedFilter, count = 25)
    }

    var currentIdx by remember { mutableIntStateOf(0) }
    var correctCount by remember { mutableIntStateOf(0) }
    var attemptedCount by remember { mutableIntStateOf(0) }

    val speeds = remember { listOf(0.75f, 1.0f, 1.3f) }
    var drillSpeed by remember { mutableFloatStateOf(1.0f) }

    var selectedOptionIdx by remember { mutableStateOf<Int?>(null) }
    var dictationInput by remember { mutableStateOf("") }
    var dictationSubmitted by remember { mutableStateOf(false) }
    var dictationCorrect by remember { mutableStateOf(false) }

    fun resetQuestionUi() {
        selectedOptionIdx = null
        dictationInput = ""
        dictationSubmitted = false
        dictationCorrect = false
    }

    fun cycleSpeed() {
        val idx = speeds.indexOfFirst { kotlin.math.abs(it - drillSpeed) < 0.05f }
        drillSpeed = speeds[(idx + 1) % speeds.size]
    }

    val safeIndex = currentIdx.coerceIn(0, (questions.size - 1).coerceAtLeast(0))
    val question: EarDrillQuestion? = questions.getOrNull(safeIndex)
    val isAnswered = question != null && (
        if (question.isDictationInput) dictationSubmitted else selectedOptionIdx != null
    )

    Column(modifier = modifier.fillMaxSize()) {
        // Minimal single filter chip row
        LazyRow(
            modifier = Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(EarDrillFilter.entries, key = { it.name }) { filter ->
                val isSelected = filter == selectedFilter
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface,
                    border = BorderStroke(
                        1.dp,
                        if (isSelected) MaterialTheme.colorScheme.primary else MinimalBorderSubtle
                    ),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .defaultMinSize(minHeight = 36.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .clickable {
                            selectedFilter = filter
                            currentIdx = 0
                            resetQuestionUi()
                        }
                        .testTag("ear_drill_filter_${filter.name.lowercase()}")
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                    ) {
                        Text(
                            text = filter.label,
                            fontSize = 12.5.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                            color = if (isSelected) {
                                MaterialTheme.colorScheme.onPrimary
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            }
                        )
                    }
                }
            }
        }

        HorizontalDivider(color = MinimalBorderSubtle, thickness = 0.8.dp)

        if (question == null) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("No drills available.", color = MinimalTextSecondary)
            }
            return
        }

        val drillScrollState = rememberNavScrollState("ear_drill_scroll")
        val depthHost = rememberDepthScrollViewport(drillScrollState)
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 560.dp)
                    .depthScrollViewport(depthHost)
                    .verticalScroll(drillScrollState)
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Quiet progress line
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .depthScrollItem(depthHost),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${safeIndex + 1} / ${questions.size}",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                        color = MinimalTextMuted,
                        modifier = Modifier.testTag("ear_drill_counter")
                    )

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        if (attemptedCount > 0) {
                            Text(
                                text = "$correctCount / $attemptedCount",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                        }
                        IconButton(
                            onClick = {
                                drillSeed += 1
                                currentIdx = 0
                                correctCount = 0
                                attemptedCount = 0
                                resetQuestionUi()
                            },
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("ear_new_set_btn")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Refresh,
                                contentDescription = "New drill set",
                                tint = MinimalTextMuted,
                                modifier = Modifier.size(19.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(22.dp))

                // Single clean center Play circle
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier
                        .depthScrollItem(depthHost)
                        .size(84.dp)
                        .clip(CircleShape)
                        .clickable(
                            onClick = {
                                viewModel.speakKoreanAtSpeed(question.listenWordKorean, drillSpeed)
                            }
                        )
                        .testTag("ear_listen_word_btn")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                            contentDescription = "Play word",
                            tint = MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier.size(34.dp)
                        )
                    }
                }

                // Minimal tap-to-cycle speed control
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .depthScrollItem(depthHost)
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(10.dp))
                        .clickable(onClick = {
                            cycleSpeed()
                            viewModel.speakKoreanAtSpeed(question.listenWordKorean, drillSpeed)
                        })
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = if (drillSpeed == 1.0f) "1× speed" else "${drillSpeed}× speed",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        color = MinimalTextMuted
                    )
                }

                Spacer(modifier = Modifier.height(22.dp))

                // Choices OR simple type-in input
                if (!question.isDictationInput) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        question.options.forEachIndexed { idx, opt ->
                            val picked = selectedOptionIdx == idx
                            val isRight = idx == question.correctOptionIndex

                            val bgColor = when {
                                !isAnswered -> MaterialTheme.colorScheme.surface
                                isRight -> MasteredGreenBg
                                picked -> MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.55f)
                                else -> MaterialTheme.colorScheme.surface
                            }
                            val borderColor = when {
                                !isAnswered -> MinimalBorder
                                isRight -> MasteredGreen
                                picked -> MaterialTheme.colorScheme.error
                                else -> MinimalBorderSubtle
                            }

                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = bgColor,
                                border = BorderStroke(
                                    width = if (isAnswered && (isRight || picked)) 1.5.dp else 1.dp,
                                    color = borderColor
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .depthScrollItem(depthHost)
                                    .clip(RoundedCornerShape(16.dp))
                                    .clickable {
                                        if (!isAnswered) {
                                            selectedOptionIdx = idx
                                            attemptedCount += 1
                                            if (isRight) correctCount += 1
                                        } else {
                                            viewModel.speakKoreanAtSpeed(opt.korean, drillSpeed)
                                        }
                                    }
                                    .testTag("ear_option_$idx")
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 14.dp, vertical = 14.dp)
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .align(Alignment.Center)
                                            .padding(horizontal = 24.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(3.dp)
                                    ) {
                                        Text(
                                            text = opt.korean,
                                            fontSize = 23.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            textAlign = TextAlign.Center
                                        )
                                        if (isAnswered) {
                                            Text(
                                                text = opt.english,
                                                fontSize = 12.5.sp,
                                                color = MinimalTextSecondary,
                                                textAlign = TextAlign.Center,
                                                maxLines = 2,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }

                                    if (isAnswered && isRight) {
                                        Icon(
                                            imageVector = Icons.Default.Check,
                                            contentDescription = "Correct",
                                            tint = MasteredGreen,
                                            modifier = Modifier
                                                .align(Alignment.CenterEnd)
                                                .size(20.dp)
                                        )
                                    } else if (isAnswered && picked) {
                                        Icon(
                                            imageVector = Icons.Default.Close,
                                            contentDescription = "Incorrect",
                                            tint = MaterialTheme.colorScheme.error,
                                            modifier = Modifier
                                                .align(Alignment.CenterEnd)
                                                .size(20.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                } else {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .depthScrollItem(depthHost),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        OutlinedTextField(
                            value = dictationInput,
                            onValueChange = { if (!isAnswered) dictationInput = it },
                            placeholder = { Text("Type what you heard...", fontSize = 15.sp) },
                            singleLine = true,
                            enabled = !isAnswered,
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                            keyboardActions = KeyboardActions(
                                onDone = {
                                    keyboardController?.hide()
                                    if (!isAnswered && dictationInput.isNotBlank()) {
                                        val ok = EarTrainingRepository.matchesDictationInput(
                                            dictationInput,
                                            question.targetItem
                                        )
                                        dictationCorrect = ok
                                        dictationSubmitted = true
                                        attemptedCount += 1
                                        if (ok) correctCount += 1
                                    }
                                }
                            ),
                            shape = RoundedCornerShape(14.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = MaterialTheme.colorScheme.primary,
                                unfocusedBorderColor = MinimalBorder
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("ear_dictation_input")
                        )

                        if (!isAnswered) {
                            Button(
                                onClick = {
                                    keyboardController?.hide()
                                    val ok = EarTrainingRepository.matchesDictationInput(
                                        dictationInput,
                                        question.targetItem
                                    )
                                    dictationCorrect = ok
                                    dictationSubmitted = true
                                    attemptedCount += 1
                                    if (ok) correctCount += 1
                                },
                                enabled = dictationInput.isNotBlank(),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .defaultMinSize(minHeight = 50.dp)
                                    .testTag("ear_dictation_check_btn")
                            ) {
                                Text("Check", fontSize = 15.sp, fontWeight = FontWeight.Bold)
                            }
                        } else {
                            Text(
                                text = "${question.targetItem.korean}  ·  ${question.targetItem.english}",
                                fontSize = 17.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (dictationCorrect) MasteredGreen else MaterialTheme.colorScheme.error,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                AnimatedVisibility(
                    visible = isAnswered,
                    enter = fadeIn(),
                    exit = fadeOut()
                ) {
                    Button(
                        onClick = {
                            if (safeIndex < questions.lastIndex) {
                                currentIdx = safeIndex + 1
                            } else {
                                drillSeed += 1
                                currentIdx = 0
                            }
                            resetQuestionUi()
                        },
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .depthScrollItem(depthHost)
                            .defaultMinSize(minHeight = 52.dp)
                            .testTag("ear_next_btn")
                    ) {
                        Text(
                            text = if (safeIndex < questions.lastIndex) "Next" else "New Set",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(Modifier.width(6.dp))
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }
}
