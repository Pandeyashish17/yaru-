package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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

    var selectedFilter by remember {
        val raw = StudyProgressStore.getString(context, "ear_drill_filter", EarDrillFilter.ALL.name)
        mutableStateOf(EarDrillFilter.entries.firstOrNull { it.name == raw } ?: EarDrillFilter.ALL)
    }
    var drillSeed by remember { mutableIntStateOf(0) }
    val questions = remember(selectedFilter, drillSeed) {
        EarTrainingRepository.buildDrillQueue(context, selectedFilter, count = 25)
    }

    var currentIdx by remember { mutableIntStateOf(0) }
    var correctCount by remember { mutableIntStateOf(0) }
    var attemptedCount by remember { mutableIntStateOf(0) }

    var drillSpeed by remember { mutableFloatStateOf(1.0f) }
    var selectedOptionIdx by remember { mutableStateOf<Int?>(null) }
    var dictationInput by remember { mutableStateOf("") }
    var dictationSubmitted by remember { mutableStateOf(false) }
    var dictationCorrect by remember { mutableStateOf(false) }
    var showMeaningClue by remember { mutableStateOf(false) }
    var showFirstLetterClue by remember { mutableStateOf(false) }

    fun resetQuestionUi() {
        selectedOptionIdx = null
        dictationInput = ""
        dictationSubmitted = false
        dictationCorrect = false
        showMeaningClue = false
        showFirstLetterClue = false
    }

    val safeIndex = currentIdx.coerceIn(0, (questions.size - 1).coerceAtLeast(0))
    val question: EarDrillQuestion? = questions.getOrNull(safeIndex)
    val isAnswered = question != null && (
        if (question.isDictationInput) dictationSubmitted else selectedOptionIdx != null
    )

    Column(modifier = modifier.fillMaxSize()) {
        // Horizontal Filter Pills
        LazyRow(
            modifier = Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(EarDrillFilter.entries, key = { it.name }) { filter ->
                val isSelected = filter == selectedFilter
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface,
                    border = BorderStroke(
                        1.dp,
                        if (isSelected) MaterialTheme.colorScheme.primary else MinimalBorder
                    ),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .defaultMinSize(minHeight = 36.dp)
                        .clip(RoundedCornerShape(20.dp))
                        .clickable {
                            selectedFilter = filter
                            currentIdx = 0
                            resetQuestionUi()
                            StudyProgressStore.putString(context, "ear_drill_filter", filter.name)
                        }
                        .testTag("ear_drill_filter_${filter.name.lowercase()}")
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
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

        HorizontalDivider(color = MinimalBorderSubtle, thickness = 1.dp)

        if (question == null) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("No drills available.", color = MinimalTextSecondary)
            }
            return
        }

        val scrollState = rememberScrollState()
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 720.dp)
                    .verticalScroll(scrollState)
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Status + Score + New Set Bar
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Drill ${safeIndex + 1} / ${questions.size}" +
                            if (attemptedCount > 0) "  ·  Score $correctCount/$attemptedCount" else "",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = MinimalTextMuted,
                        modifier = Modifier.testTag("ear_drill_counter")
                    )
                    TextButton(
                        onClick = {
                            drillSeed += 1
                            currentIdx = 0
                            correctCount = 0
                            attemptedCount = 0
                            resetQuestionUi()
                        },
                        modifier = Modifier
                            .defaultMinSize(minHeight = 48.dp)
                            .testTag("ear_new_set_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text("New Set", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                    }
                }

                // Blind Listening Prompt Card (Hangul hidden until answered)
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant
                            ) {
                                Text(
                                    text = question.promptTypeLabel,
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                                )
                            }

                            Text(
                                text = if (isAnswered) "Revealed" else "Blind Ear Test",
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = if (isAnswered) MasteredGreen else MinimalTextMuted
                            )
                        }

                        Text(
                            text = if (question.isDictationInput) {
                                "Listen first without seeing Hangul, then type the Korean word or phrase."
                            } else {
                                "Listen first without seeing the answer, then pick the exact Korean you heard."
                            },
                            fontSize = 13.5.sp,
                            lineHeight = 19.sp,
                            color = MinimalTextSecondary
                        )

                        // Speed Selector (0.7x Slow / 1.0x Normal / 1.35x Fast)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            listOf(
                                0.70f to "0.7× Slow",
                                1.00f to "1.0× Normal",
                                1.35f to "1.35× Fast"
                            ).forEach { (spd, lbl) ->
                                val active = kotlin.math.abs(drillSpeed - spd) < 0.05f
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                                    modifier = Modifier
                                        .weight(1f)
                                        .minimumInteractiveComponentSize()
                                        .defaultMinSize(minHeight = 40.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .clickable {
                                            drillSpeed = spd
                                            viewModel.speakKoreanAtSpeed(question.listenWordKorean, spd)
                                        }
                                        .testTag("ear_speed_${spd}")
                                ) {
                                    Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(vertical = 8.dp)) {
                                        Text(
                                            text = lbl,
                                            fontSize = 12.sp,
                                            fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                                            color = if (active) {
                                                MaterialTheme.colorScheme.onPrimary
                                            } else {
                                                MaterialTheme.colorScheme.onSurfaceVariant
                                            }
                                        )
                                    }
                                }
                            }
                        }

                        // Primary Listen Word + Listen Sentence Buttons
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Button(
                                onClick = { viewModel.speakKoreanAtSpeed(question.listenWordKorean, drillSpeed) },
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MaterialTheme.colorScheme.primary,
                                    contentColor = MaterialTheme.colorScheme.onPrimary
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .defaultMinSize(minHeight = 50.dp)
                                    .testTag("ear_listen_word_btn")
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                                    contentDescription = "Listen to target word",
                                    modifier = Modifier.size(19.dp)
                                )
                                Spacer(Modifier.width(6.dp))
                                Text("Play Word", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            }

                            OutlinedButton(
                                onClick = { viewModel.speakKoreanAtSpeed(question.listenSentenceKorean, drillSpeed) },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .defaultMinSize(minHeight = 50.dp)
                                    .testTag("ear_listen_sentence_btn")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.GraphicEq,
                                    contentDescription = "Listen in sentence context",
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(Modifier.width(6.dp))
                                Text("In Sentence", fontWeight = FontWeight.SemiBold, fontSize = 13.5.sp)
                            }
                        }

                        // Optional Meaning Clue (without revealing Hangul!)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            TextButton(
                                onClick = { showMeaningClue = !showMeaningClue },
                                modifier = Modifier
                                    .defaultMinSize(minHeight = 48.dp)
                                    .testTag("ear_clue_toggle_btn")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Visibility,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(Modifier.width(5.dp))
                                Text(
                                    text = if (showMeaningClue) "Hide Meaning Clue" else "Show Meaning Clue",
                                    fontSize = 12.5.sp
                                )
                            }

                            if (question.isDictationInput && !isAnswered) {
                                TextButton(
                                    onClick = { showFirstLetterClue = !showFirstLetterClue },
                                    modifier = Modifier
                                        .defaultMinSize(minHeight = 48.dp)
                                        .testTag("ear_first_letter_btn")
                                ) {
                                    Text(
                                        text = if (showFirstLetterClue) {
                                            "Starts with: ${question.targetItem.korean.take(1)}…"
                                        } else {
                                            "First Syllable Hint"
                                        },
                                        fontSize = 12.5.sp
                                    )
                                }
                            }
                        }

                        AnimatedVisibility(visible = showMeaningClue) {
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(3.dp)
                                ) {
                                    Text(
                                        text = "Meaning Clue (EN): ${question.targetItem.english}",
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = "अर्थ संकेत (NE): ${question.targetItem.nepali}",
                                        fontSize = 13.sp,
                                        color = MinimalTextSecondary
                                    )
                                }
                            }
                        }
                    }
                }

                // Answer Area: Multiple Choice vs Dictation Type-In
                if (!question.isDictationInput) {
                    val letters = listOf("A", "B", "C", "D")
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
                            shape = RoundedCornerShape(14.dp),
                            color = bgColor,
                            border = BorderStroke(if (isAnswered && (isRight || picked)) 1.5.dp else 1.dp, borderColor),
                            modifier = Modifier
                                .fillMaxWidth()
                                .defaultMinSize(minHeight = 54.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .clickable(enabled = !isAnswered) {
                                    selectedOptionIdx = idx
                                    attemptedCount += 1
                                    if (isRight) correctCount += 1
                                }
                                .testTag("ear_option_$idx")
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 14.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text(
                                        text = letters.getOrElse(idx) { "${idx + 1}" },
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MinimalTextMuted
                                    )
                                    Column {
                                        Text(
                                            text = opt.korean,
                                            fontSize = 18.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        if (isAnswered) {
                                            Text(
                                                text = "${opt.spoken} · ${opt.english} · ${opt.nepali}",
                                                fontSize = 12.5.sp,
                                                color = MinimalTextSecondary
                                            )
                                        }
                                    }
                                }

                                if (isAnswered) {
                                    if (isRight) {
                                        Icon(
                                            imageVector = Icons.Default.Check,
                                            contentDescription = "Correct",
                                            tint = MasteredGreen,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    } else if (picked) {
                                        Icon(
                                            imageVector = Icons.Default.Close,
                                            contentDescription = "Incorrect",
                                            tint = MaterialTheme.colorScheme.error,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                } else {
                    // Dictation (받아쓰기) Input Card
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MinimalBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OutlinedTextField(
                                value = dictationInput,
                                onValueChange = { if (!isAnswered) dictationInput = it },
                                label = { Text("Type Korean Hangul (받아쓰기)") },
                                placeholder = { Text("e.g. 달 or 십육 일") },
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
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                                    unfocusedBorderColor = MinimalBorder
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("ear_dictation_input")
                            )

                            if (!isAnswered) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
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
                                        shape = RoundedCornerShape(10.dp),
                                        modifier = Modifier
                                            .weight(1f)
                                            .defaultMinSize(minHeight = 48.dp)
                                            .testTag("ear_dictation_check_btn")
                                    ) {
                                        Text("Check Answer", fontWeight = FontWeight.Bold)
                                    }

                                    OutlinedButton(
                                        onClick = {
                                            keyboardController?.hide()
                                            dictationCorrect = false
                                            dictationSubmitted = true
                                            attemptedCount += 1
                                        },
                                        shape = RoundedCornerShape(10.dp),
                                        modifier = Modifier
                                            .defaultMinSize(minHeight = 48.dp)
                                            .testTag("ear_dictation_reveal_btn")
                                    ) {
                                        Text("Reveal")
                                    }
                                }
                            } else {
                                Text(
                                    text = if (dictationCorrect) {
                                        "Correct! Exact ear match."
                                    } else {
                                        "Target Answer: ${question.targetItem.korean}"
                                    },
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (dictationCorrect) MasteredGreen else MaterialTheme.colorScheme.error
                                )
                            }
                        }
                    }
                }

                // Detailed Reveal Card after Answering
                AnimatedVisibility(
                    visible = isAnswered,
                    enter = expandVertically() + fadeIn(),
                    exit = shrinkVertically() + fadeOut()
                ) {
                    val target = question.targetItem
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("ear_reveal_card")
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
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "${target.korean}  ${target.spoken}",
                                        fontSize = 20.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = "${target.roman}  ·  ${target.english}",
                                        fontSize = 13.5.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = MinimalTextSecondary
                                    )
                                    Text(
                                        text = target.nepali,
                                        fontSize = 13.5.sp,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }

                                IconButton(
                                    onClick = { viewModel.speakKoreanAtSpeed(target.korean, drillSpeed) },
                                    modifier = Modifier.size(48.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                                        contentDescription = "Replay ${target.korean}",
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }

                            HorizontalDivider(color = MinimalBorderSubtle)

                            // Listening Tip
                            Text(
                                text = "Ear Tip: ${question.tipEnglish}\n${question.tipNepali}",
                                fontSize = 12.5.sp,
                                lineHeight = 18.sp,
                                color = MinimalTextSecondary
                            )

                            // Contextual Example Sentence
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable { viewModel.speakKoreanAtSpeed(target.exampleKo, drillSpeed) }
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(start = 12.dp, end = 4.dp, top = 10.dp, bottom = 10.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(
                                        modifier = Modifier.weight(1f),
                                        verticalArrangement = Arrangement.spacedBy(3.dp)
                                    ) {
                                        Text(
                                            text = target.exampleKo,
                                            fontSize = 15.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = target.exampleEn,
                                            fontSize = 12.5.sp,
                                            color = MinimalTextSecondary
                                        )
                                        Text(
                                            text = target.exampleNe,
                                            fontSize = 12.5.sp,
                                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.85f)
                                        )
                                    }
                                    IconButton(
                                        onClick = { viewModel.speakKoreanAtSpeed(target.exampleKo, drillSpeed) },
                                        modifier = Modifier.size(48.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                                            contentDescription = "Listen to example sentence",
                                            tint = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                }
                            }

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
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .defaultMinSize(minHeight = 48.dp)
                                    .testTag("ear_next_btn")
                            ) {
                                Text(
                                    text = if (safeIndex < questions.lastIndex) "Next Drill" else "Start Fresh Drill Set",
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
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}
