package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Shuffle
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
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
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
import com.example.data.VerbEndingType
import com.example.data.VerbExercise
import com.example.data.VerbExerciseMode
import com.example.data.VerbTransformerRepository
import com.example.ui.theme.MasteredGreen
import com.example.ui.theme.MasteredGreenBg
import com.example.ui.theme.MinimalBorderSubtle
import com.example.ui.theme.MinimalTextMuted
import com.example.ui.theme.MinimalTextSecondary
import com.example.util.KoreanTTS
import kotlin.random.Random

private enum class VerbTab {
    TRANSFORMER,
    PRACTICE
}

private enum class VerbQuizFilter(val labelNe: String) {
    ALL("सबै"),
    DECODE("अर्थ"),
    TRANSFORM("रूप बनाउनु"),
    LISTEN("सुनेर")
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

    val allExercises = remember { VerbTransformerRepository.buildPracticeDeck() }
    var selectedTab by rememberSaveable { mutableStateOf(VerbTab.TRANSFORMER) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .navigationBarsPadding()
    ) {
        MinimalOthersTopBar(
            title = "क्रिया रूपान्तरण (동사 활용)",
            onBackClick = onBackClick,
            backTestTag = "verb_transformer_back_btn"
        )
        HorizontalDivider(color = MinimalBorderSubtle, thickness = 1.dp)

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.surface)
                .padding(horizontal = 16.dp, vertical = 10.dp),
            contentAlignment = Alignment.Center
        ) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surfaceVariant,
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 760.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    VerbTabPill(
                        label = "रूपान्तरण",
                        selected = selectedTab == VerbTab.TRANSFORMER,
                        onClick = { selectedTab = VerbTab.TRANSFORMER },
                        testTag = "verb_tab_transformer",
                        modifier = Modifier.weight(1f)
                    )
                    VerbTabPill(
                        label = "अभ्यास (${allExercises.size})",
                        selected = selectedTab == VerbTab.PRACTICE,
                        onClick = { selectedTab = VerbTab.PRACTICE },
                        testTag = "verb_tab_practice",
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
        HorizontalDivider(color = MinimalBorderSubtle, thickness = 1.dp)

        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentAlignment = Alignment.TopCenter
        ) {
            when (selectedTab) {
                VerbTab.TRANSFORMER -> VerbPlaygroundContent(
                    totalExercises = allExercises.size,
                    onSpeak = { tts.speak(it) },
                    onStartPractice = { selectedTab = VerbTab.PRACTICE }
                )

                VerbTab.PRACTICE -> VerbPracticeContent(
                    allExercises = allExercises,
                    onSpeak = { tts.speak(it) }
                )
            }
        }
    }
}

@Composable
private fun VerbTabPill(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(9.dp),
        color = if (selected) MaterialTheme.colorScheme.surface else MaterialTheme.colorScheme.surfaceVariant,
        shadowElevation = if (selected) 1.dp else 0.dp,
        modifier = modifier
            .defaultMinSize(minHeight = 48.dp)
            .clip(RoundedCornerShape(9.dp))
            .clickable(onClick = onClick)
            .testTag(testTag)
    ) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)) {
            Text(
                text = label,
                fontSize = 14.sp,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                color = if (selected) MaterialTheme.colorScheme.onSurface else MinimalTextSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun VerbPlaygroundContent(
    totalExercises: Int,
    onSpeak: (String) -> Unit,
    onStartPractice: () -> Unit
) {
    val verbs = VerbTransformerRepository.verbs
    val context = LocalContext.current
    var selectedVerbIndex by rememberSaveable { mutableIntStateOf(0) }
    var selectedEnding by rememberSaveable { mutableStateOf(VerbEndingType.PRESENT) }

    LaunchedEffect(Unit) {
        val targetIdx = com.example.data.StudyProgressStore.getInt(context, "verb_transformer_target_idx", -1)
        val targetEndingName = com.example.data.StudyProgressStore.getStringOrNull(context, "verb_transformer_target_ending")
        if (targetIdx in verbs.indices) {
            selectedVerbIndex = targetIdx
            com.example.data.StudyProgressStore.remove(context, "verb_transformer_target_idx")
        }
        if (!targetEndingName.isNullOrBlank()) {
            VerbEndingType.entries.firstOrNull { it.name == targetEndingName }?.let {
                selectedEnding = it
            }
            com.example.data.StudyProgressStore.remove(context, "verb_transformer_target_ending")
        }
    }

    val activeVerb = verbs[selectedVerbIndex.coerceIn(0, verbs.lastIndex)]
    val activeForm = remember(activeVerb.id, selectedEnding) { activeVerb.formFor(selectedEnding) }

    val selectableEndings = remember {
        listOf(
            VerbEndingType.PRESENT,
            VerbEndingType.PAST,
            VerbEndingType.FUTURE,
            VerbEndingType.WANT,
            VerbEndingType.PLEASE,
            VerbEndingType.DONT,
            VerbEndingType.CAN,
            VerbEndingType.CANT,
            VerbEndingType.SHALL_WE,
            VerbEndingType.BASE
        )
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .widthIn(max = 760.dp),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        item(key = "verb_selector") {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "१. क्रिया छान्नुहोस् (${verbs.size})",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = MinimalTextMuted
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    verbs.forEachIndexed { idx, verb ->
                        val active = idx == selectedVerbIndex
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface,
                            border = BorderStroke(
                                1.dp,
                                if (active) MaterialTheme.colorScheme.primary else MinimalBorderSubtle
                            ),
                            modifier = Modifier
                                .defaultMinSize(minHeight = 48.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { selectedVerbIndex = idx }
                                .testTag("verb_chip_${verb.id}")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 13.dp, vertical = 10.dp),
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = verb.dictionary,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (active) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = verb.baseMeaningNe,
                                    fontSize = 12.5.sp,
                                    color = if (active) {
                                        MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.85f)
                                    } else {
                                        MinimalTextSecondary
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }

        item(key = "ending_selector") {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "२. प्रत्यय छान्नुहोस् (कस्तो अर्थ बनाउने?)",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = MinimalTextMuted
                )

                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    selectableEndings.forEach { ending ->
                        val active = ending == selectedEnding
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface,
                            border = BorderStroke(
                                1.dp,
                                if (active) MaterialTheme.colorScheme.primary else MinimalBorderSubtle
                            ),
                            modifier = Modifier
                                .defaultMinSize(minHeight = 48.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .clickable {
                                    selectedEnding = ending
                                    onSpeak(activeVerb.formFor(ending).fullForm)
                                }
                                .testTag("ending_chip_${ending.name.lowercase()}")
                        ) {
                            Column(
                                modifier = Modifier.padding(horizontal = 13.dp, vertical = 8.dp),
                                verticalArrangement = Arrangement.spacedBy(1.dp)
                            ) {
                                Text(
                                    text = ending.shortLabelNe,
                                    fontSize = 13.sp,
                                    fontWeight = if (active) FontWeight.Bold else FontWeight.SemiBold,
                                    color = if (active) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = ending.pattern,
                                    fontSize = 11.sp,
                                    color = if (active) {
                                        MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.85f)
                                    } else {
                                        MinimalTextMuted
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }

        item(key = "hero_result") {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MinimalBorderSubtle),
                modifier = Modifier.fillMaxWidth()
            ) {
                AnimatedContent(
                    targetState = Triple(activeVerb.id, selectedEnding, activeForm),
                    transitionSpec = { fadeIn(tween(150)).togetherWith(fadeOut(tween(100))) },
                    label = "verb_form_hero"
                ) { (_, ending, form) ->
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = "${activeVerb.dictionary} (${activeVerb.baseMeaningNe})  ·  ${ending.pattern}",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MinimalTextMuted
                                )
                                Text(
                                    text = form.fullForm,
                                    fontSize = 30.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.testTag("verb_result_korean")
                                )
                                Text(
                                    text = form.nepali,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.92f)
                                )
                            }

                            IconButton(
                                onClick = { onSpeak(form.fullForm) },
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("verb_result_speak_btn")
                            ) {
                                Surface(
                                    shape = CircleShape,
                                    color = MaterialTheme.colorScheme.surfaceVariant,
                                    modifier = Modifier.size(42.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                                            contentDescription = "सुन्नुहोस्",
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(21.dp)
                                        )
                                    }
                                }
                            }
                        }

                        HorizontalDivider(color = MinimalBorderSubtle, thickness = 1.dp)

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                Text(
                                    text = "बोलीचालीको वाक्यमा",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MinimalTextMuted
                                )
                                Text(
                                    text = form.exampleKo,
                                    fontSize = 17.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = form.exampleNe,
                                    fontSize = 14.sp,
                                    color = MinimalTextSecondary
                                )
                            }
                            IconButton(
                                onClick = { onSpeak(form.exampleKo) },
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("verb_example_speak_btn")
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                                    contentDescription = "उदाहरण सुन्नुहोस्",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }

                        HorizontalDivider(color = MinimalBorderSubtle, thickness = 1.dp)

                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = ending.ruleSummaryNe,
                                fontSize = 13.sp,
                                lineHeight = 19.sp,
                                color = MinimalTextSecondary
                            )
                            if (form.grammarNoteNe.isNotBlank()) {
                                Text(
                                    text = form.grammarNoteNe,
                                    fontSize = 12.5.sp,
                                    lineHeight = 18.5.sp,
                                    color = MinimalTextMuted
                                )
                            }
                        }
                    }
                }
            }
        }

        item(key = "practice_cta") {
            Button(
                onClick = onStartPractice,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 52.dp)
                    .testTag("verb_start_practice_btn")
            ) {
                Text(
                    text = "$totalExercises अभ्यास सुरु गर्नुहोस्",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.width(8.dp))
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

@Composable
private fun VerbPracticeContent(
    allExercises: List<VerbExercise>,
    onSpeak: (String) -> Unit
) {
    var filter by rememberSaveable { mutableStateOf(VerbQuizFilter.ALL) }
    var shuffleSeed by rememberSaveable { mutableIntStateOf(0) }

    val filtered = remember(filter, shuffleSeed, allExercises) {
        val base = when (filter) {
            VerbQuizFilter.ALL -> allExercises
            VerbQuizFilter.DECODE -> allExercises.filter { it.mode == VerbExerciseMode.DECODE }
            VerbQuizFilter.TRANSFORM -> allExercises.filter { it.mode == VerbExerciseMode.TRANSFORM }
            VerbQuizFilter.LISTEN -> allExercises.filter { it.mode == VerbExerciseMode.LISTEN }
        }
        if (shuffleSeed == 0) base else base.shuffled(Random(shuffleSeed))
    }

    var currentIndex by rememberSaveable(filter, shuffleSeed) { mutableIntStateOf(0) }
    val selectedAnswers = remember(filter, shuffleSeed) { mutableStateMapOf<String, Int>() }

    val safeIndex = currentIndex.coerceIn(0, (filtered.lastIndex).coerceAtLeast(0))
    val currentQuestion = filtered.getOrNull(safeIndex)
    val answeredCount = selectedAnswers.size
    val correctCount = remember(selectedAnswers.size, filter, shuffleSeed) {
        filtered.count { ex -> selectedAnswers[ex.id] == ex.correctIndex }
    }

    LaunchedEffect(currentQuestion?.id) {
        if (currentQuestion?.mode == VerbExerciseMode.LISTEN) {
            onSpeak(currentQuestion.speakText)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .widthIn(max = 760.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                modifier = Modifier
                    .weight(1f)
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                VerbQuizFilter.entries.forEach { item ->
                    val active = item == filter
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface,
                        border = BorderStroke(
                            1.dp,
                            if (active) MaterialTheme.colorScheme.primary else MinimalBorderSubtle
                        ),
                        modifier = Modifier
                            .defaultMinSize(minHeight = 48.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { filter = item }
                            .testTag("verb_filter_${item.name.lowercase()}")
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier.padding(horizontal = 13.dp, vertical = 10.dp)
                        ) {
                            Text(
                                text = item.labelNe,
                                fontSize = 13.sp,
                                fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                                color = if (active) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
            IconButton(
                onClick = { shuffleSeed += 1 },
                modifier = Modifier
                    .size(48.dp)
                    .testTag("verb_shuffle_btn")
            ) {
                Icon(
                    imageVector = Icons.Default.Shuffle,
                    contentDescription = "प्रश्नहरू मिश्रण गर्नुहोस्",
                    tint = MaterialTheme.colorScheme.onSurface
                )
            }
        }

        if (currentQuestion != null) {
            val progress = (safeIndex + 1).toFloat() / filtered.size.toFloat()
            LinearProgressIndicator(
                progress = { progress },
                color = MaterialTheme.colorScheme.primary,
                trackColor = MinimalBorderSubtle,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(3.dp)
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${safeIndex + 1} / ${filtered.size}  ·  ${currentQuestion.mode.labelNe}",
                    fontSize = 12.5.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = MinimalTextMuted
                )
                Text(
                    text = "अंक: $correctCount / $answeredCount",
                    fontSize = 12.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 6.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MinimalBorderSubtle),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Text(
                                text = currentQuestion.promptMain,
                                fontSize = 22.sp,
                                fontWeight = FontWeight.Bold,
                                lineHeight = 29.sp,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = currentQuestion.promptSubNe,
                                fontSize = 13.5.sp,
                                lineHeight = 19.sp,
                                color = MinimalTextSecondary
                            )
                        }
                        IconButton(
                            onClick = { onSpeak(currentQuestion.speakText) },
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("verb_quiz_speak_btn")
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.surfaceVariant,
                                modifier = Modifier.size(40.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                                        contentDescription = "सुन्नुहोस्",
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                val picked = selectedAnswers[currentQuestion.id]
                val hasAnswered = picked != null

                Column(verticalArrangement = Arrangement.spacedBy(9.dp)) {
                    currentQuestion.options.forEachIndexed { optIdx, optText ->
                        val isPicked = picked == optIdx
                        val isCorrect = optIdx == currentQuestion.correctIndex

                        val borderColor = when {
                            !hasAnswered -> MinimalBorderSubtle
                            isCorrect -> MasteredGreen
                            isPicked && !isCorrect -> MaterialTheme.colorScheme.error
                            else -> MinimalBorderSubtle
                        }
                        val bgColor = when {
                            !hasAnswered -> MaterialTheme.colorScheme.surface
                            isCorrect -> MasteredGreenBg
                            isPicked && !isCorrect -> MaterialTheme.colorScheme.error.copy(alpha = 0.08f)
                            else -> MaterialTheme.colorScheme.surface
                        }

                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = bgColor,
                            border = BorderStroke(
                                if (hasAnswered && (isCorrect || isPicked)) 1.5.dp else 1.dp,
                                borderColor
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .defaultMinSize(minHeight = 52.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .clickable(enabled = !hasAnswered) {
                                    selectedAnswers[currentQuestion.id] = optIdx
                                    if (currentQuestion.mode == VerbExerciseMode.TRANSFORM ||
                                        optIdx == currentQuestion.correctIndex
                                    ) {
                                        onSpeak(currentQuestion.speakText)
                                    }
                                }
                                .testTag("verb_quiz_option_$optIdx")
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = optText,
                                    fontSize = 15.sp,
                                    fontWeight = if (hasAnswered && isCorrect) FontWeight.Bold else FontWeight.Medium,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.weight(1f)
                                )
                                if (hasAnswered && isCorrect) {
                                    Icon(
                                        imageVector = Icons.Default.Check,
                                        contentDescription = "सही",
                                        tint = MasteredGreen,
                                        modifier = Modifier.size(20.dp)
                                    )
                                } else if (hasAnswered && isPicked) {
                                    Icon(
                                        imageVector = Icons.Default.Close,
                                        contentDescription = "गलत",
                                        tint = MaterialTheme.colorScheme.error,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                AnimatedVisibility(visible = hasAnswered) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                        border = BorderStroke(1.dp, MinimalBorderSubtle),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = currentQuestion.explanationNe,
                            fontSize = 13.5.sp,
                            lineHeight = 19.5.sp,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.padding(14.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))
            }

            HorizontalDivider(color = MinimalBorderSubtle, thickness = 1.dp)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surface)
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = { if (safeIndex > 0) currentIndex = safeIndex - 1 },
                    enabled = safeIndex > 0,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("verb_quiz_prev_btn")
                ) {
                    Text("अघिल्लो", fontWeight = FontWeight.SemiBold)
                }

                if (safeIndex < filtered.lastIndex) {
                    Button(
                        onClick = { currentIndex = safeIndex + 1 },
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .defaultMinSize(minHeight = 48.dp)
                            .testTag("verb_quiz_next_btn")
                    ) {
                        Text("अर्को", fontWeight = FontWeight.Bold)
                    }
                } else {
                    Button(
                        onClick = {
                            selectedAnswers.clear()
                            currentIndex = 0
                        },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .defaultMinSize(minHeight = 48.dp)
                            .testTag("verb_quiz_restart_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("फेरि सुरु", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}
