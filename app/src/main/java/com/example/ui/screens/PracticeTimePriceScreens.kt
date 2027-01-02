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
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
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
import com.example.data.KoreanPriceHelper
import com.example.data.KoreanTimeHelper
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

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PracticeTimeScreen(
    viewModel: GrammarViewModel,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler { onBackClick() }

    val context = LocalContext.current
    var includeAmPm by remember { mutableStateOf(StudyProgressStore.getBoolean(context, "pt_ampm", false)) }
    var prompt by remember {
        val savedHour = StudyProgressStore.getInt(context, "pt_hour", -1)
        val savedMin = StudyProgressStore.getInt(context, "pt_min", -1)
        if (savedHour in 1..12 && savedMin in 0..59) {
            val pKo = StudyProgressStore.getStringOrNull(context, "pt_period_ko")
            val pEn = StudyProgressStore.getStringOrNull(context, "pt_period_en")
            mutableStateOf(KoreanTimeHelper.TimePrompt(savedHour, savedMin, pKo, pEn))
        } else {
            val fresh = KoreanTimeHelper.randomTime(includeAmPm)
            StudyProgressStore.putInt(context, "pt_hour", fresh.hour)
            StudyProgressStore.putInt(context, "pt_min", fresh.minute)
            if (fresh.periodKorean != null) StudyProgressStore.putString(context, "pt_period_ko", fresh.periodKorean) else StudyProgressStore.remove(context, "pt_period_ko")
            if (fresh.periodEnglish != null) StudyProgressStore.putString(context, "pt_period_en", fresh.periodEnglish) else StudyProgressStore.remove(context, "pt_period_en")
            mutableStateOf(fresh)
        }
    }
    var userInput by remember { mutableStateOf(StudyProgressStore.getString(context, "pt_input", "")) }
    var checkedCorrect by remember {
        val v = StudyProgressStore.getInt(context, "pt_checked", -1)
        mutableStateOf(when (v) { 1 -> true; 0 -> false; else -> null })
    }
    var revealedAnswer by remember { mutableStateOf(StudyProgressStore.getBoolean(context, "pt_revealed", false)) }
    var showHintRule by remember { mutableStateOf(StudyProgressStore.getBoolean(context, "pt_hint", false)) }
    var correctCount by remember { mutableIntStateOf(StudyProgressStore.getInt(context, "pt_correct", 0)) }
    var attemptCount by remember { mutableIntStateOf(StudyProgressStore.getInt(context, "pt_attempt", 0)) }

    fun savePromptState(p: KoreanTimeHelper.TimePrompt) {
        StudyProgressStore.putInt(context, "pt_hour", p.hour)
        StudyProgressStore.putInt(context, "pt_min", p.minute)
        if (p.periodKorean != null) StudyProgressStore.putString(context, "pt_period_ko", p.periodKorean) else StudyProgressStore.remove(context, "pt_period_ko")
        if (p.periodEnglish != null) StudyProgressStore.putString(context, "pt_period_en", p.periodEnglish) else StudyProgressStore.remove(context, "pt_period_en")
    }

    val nextChallenge: (Boolean) -> Unit = { amPm ->
        val fresh = KoreanTimeHelper.randomTime(amPm)
        prompt = fresh
        savePromptState(fresh)
        userInput = ""
        checkedCorrect = null
        revealedAnswer = false
        StudyProgressStore.putString(context, "pt_input", "")
        StudyProgressStore.putInt(context, "pt_checked", -1)
        StudyProgressStore.putBoolean(context, "pt_revealed", false)
    }

    val quickChips = remember(includeAmPm) {
        val base = mutableListOf(
            "한", "두", "세", "네", "다섯", "여섯", "일곱", "여덟", "아홉", "열", "열한", "열두",
            "시", "십", "이십", "삼십", "사십", "오십",
            "일", "이", "삼", "사", "오", "육", "칠", "팔", "구",
            "분", "반"
        )
        if (includeAmPm) {
            base.add(0, "오후")
            base.add(0, "오전")
        }
        base
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .navigationBarsPadding()
    ) {
        MinimalOthersTopBar(
            title = "Practice Time",
            onBackClick = onBackClick,
            backTestTag = "practice_time_back_btn"
        ) {
            TextButton(
                onClick = {
                    val nextAmPm = !includeAmPm
                    includeAmPm = nextAmPm
                    StudyProgressStore.putBoolean(context, "pt_ampm", nextAmPm)
                    nextChallenge(nextAmPm)
                },
                modifier = Modifier
                    .defaultMinSize(minHeight = 48.dp)
                    .testTag("practice_time_ampm_toggle")
            ) {
                Text(
                    text = if (includeAmPm) "AM/PM: On" else "AM/PM: Off",
                    fontSize = 12.5.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
        HorizontalDivider(color = MinimalBorderSubtle, thickness = 1.dp)

        val timeScrollState = rememberPersistentScrollState("practice_time", isReady = true)
        val timeDepthHost = rememberDepthScrollViewport(timeScrollState)
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 700.dp)
                    .depthScrollViewport(timeDepthHost)
                    .verticalScroll(timeScrollState)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Digital Time Prompt Card
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    modifier = Modifier
                        .fillMaxWidth()
                        .depthScrollItem(timeDepthHost)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = KoreanTimeHelper.formatDigital(prompt),
                            fontSize = 44.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.testTag("practice_time_display")
                        )
                        if (prompt.periodKorean != null) {
                            Text(
                                text = if (prompt.periodKorean == "오전") "बिहान (오전)" else "दिउँसो / बेलुका (오후)",
                                fontSize = 13.sp,
                                color = MinimalTextMuted
                            )
                        }
                    }
                }

                // Input Field
                OutlinedTextField(
                    value = userInput,
                    onValueChange = {
                        userInput = it
                        StudyProgressStore.putString(context, "pt_input", it)
                        if (checkedCorrect != null) {
                            checkedCorrect = null
                            StudyProgressStore.putInt(context, "pt_checked", -1)
                        }
                    },
                    label = { Text("Korean Time") },
                    placeholder = { Text("예: 세 시 반 / 네 시 이십 분") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .depthScrollItem(timeDepthHost)
                        .testTag("practice_time_input")
                )

                // Action Row
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .depthScrollItem(timeDepthHost),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Button(
                        onClick = {
                            val ok = KoreanTimeHelper.matchesTimeAnswer(userInput, prompt)
                            if (checkedCorrect == null && !revealedAnswer) {
                                attemptCount += 1
                                StudyProgressStore.putInt(context, "pt_attempt", attemptCount)
                                if (ok) {
                                    correctCount += 1
                                    StudyProgressStore.putInt(context, "pt_correct", correctCount)
                                }
                            }
                            checkedCorrect = ok
                            StudyProgressStore.putInt(context, "pt_checked", if (ok) 1 else 0)
                        },
                        enabled = userInput.isNotBlank(),
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .defaultMinSize(minHeight = 48.dp)
                            .testTag("practice_time_check_btn")
                    ) {
                        Text("Check", fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }

                    OutlinedButton(
                        onClick = {
                            revealedAnswer = true
                            checkedCorrect = null
                            StudyProgressStore.putBoolean(context, "pt_revealed", true)
                            StudyProgressStore.putInt(context, "pt_checked", -1)
                        },
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                        modifier = Modifier
                            .defaultMinSize(minHeight = 48.dp)
                            .testTag("practice_time_reveal_btn")
                    ) {
                        Text("Answer", maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }

                    OutlinedButton(
                        onClick = { nextChallenge(includeAmPm) },
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                        modifier = Modifier
                            .defaultMinSize(minHeight = 48.dp)
                            .testTag("practice_time_next_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = "New random time",
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("New", maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }

                // Feedback Card
                val expectedList = remember(prompt) { KoreanTimeHelper.expectedAnswers(prompt) }
                if (checkedCorrect != null || revealedAnswer) {
                    val isOk = checkedCorrect == true
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = if (isOk) MasteredGreenBg else MaterialTheme.colorScheme.surface,
                        border = BorderStroke(
                            1.dp,
                            if (isOk) MasteredGreen else MaterialTheme.colorScheme.outline
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .depthScrollItem(timeDepthHost)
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
                                        revealedAnswer -> "सही उत्तर (Answer)"
                                        else -> "फेरि प्रयास गर्नुहोस् (Not quite)"
                                    },
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isOk) MasteredGreen else MaterialTheme.colorScheme.onSurface
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = expectedList.joinToString("  /  "),
                                    fontSize = 17.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                            IconButton(
                                onClick = { viewModel.speakKorean(expectedList.first()) },
                                modifier = Modifier.size(48.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                                    contentDescription = "Listen",
                                    tint = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }

                // Quick-Tap Hangul Builder Chips
                FlowRow(
                    modifier = Modifier
                        .fillMaxWidth()
                        .depthScrollItem(timeDepthHost),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    quickChips.forEach { token ->
                        QuickTokenChip(
                            label = token,
                            onClick = {
                                val nextVal = appendKoreanToken(userInput, token)
                                userInput = nextVal
                                checkedCorrect = null
                                StudyProgressStore.putString(context, "pt_input", nextVal)
                                StudyProgressStore.putInt(context, "pt_checked", -1)
                            }
                        )
                    }
                    QuickTokenChip(
                        label = "Space",
                        onClick = {
                            val nextVal = "$userInput "
                            userInput = nextVal
                            StudyProgressStore.putString(context, "pt_input", nextVal)
                        }
                    )
                    QuickTokenChip(
                        label = "⌫",
                        onClick = {
                            if (userInput.isNotEmpty()) {
                                val nextVal = userInput.dropLast(1)
                                userInput = nextVal
                                checkedCorrect = null
                                StudyProgressStore.putString(context, "pt_input", nextVal)
                                StudyProgressStore.putInt(context, "pt_checked", -1)
                            }
                        }
                    )
                    QuickTokenChip(
                        label = "Clear",
                        onClick = {
                            userInput = ""
                            checkedCorrect = null
                            StudyProgressStore.putString(context, "pt_input", "")
                            StudyProgressStore.putInt(context, "pt_checked", -1)
                        }
                    )
                }

                // Compact Rule Helper Toggle
                TextButton(
                    onClick = {
                        val next = !showHintRule
                        showHintRule = next
                        StudyProgressStore.putBoolean(context, "pt_hint", next)
                    },
                    modifier = Modifier
                        .depthScrollItem(timeDepthHost)
                        .defaultMinSize(minHeight = 48.dp)
                ) {
                    Text(if (showHintRule) "Hide Rule" else "Show Time Rule (नेपाली)")
                }
                val reduceMotion = LocalReduceMotion.current
                AnimatedVisibility(
                    visible = showHintRule,
                    enter = AppMotionSpecs.expandFadeIn(reduceMotion),
                    exit = AppMotionSpecs.shrinkFadeOut(reduceMotion),
                    modifier = Modifier.depthScrollItem(timeDepthHost)
                ) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MinimalBorderSubtle),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "• घण्टा (시) = मौलिक संख्या (한, 두, 세, 네, 다섯, 여섯, 일곱, 여덟, 아홉, 열, 열한, 열두)\n" +
                                "• मिनेट (분) = चिनियाँ संख्या (일, 이, 삼... 십, 이십...)\n" +
                                "• ३० मिनेट = '삼십 분' वा '반' दुवै सही हुन्छ।",
                            fontSize = 13.sp,
                            lineHeight = 19.sp,
                            color = MinimalTextSecondary,
                            modifier = Modifier.padding(14.dp)
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PracticePriceScreen(
    viewModel: GrammarViewModel,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler { onBackClick() }

    val context = LocalContext.current
    var selectedRange by remember {
        val raw = StudyProgressStore.getString(context, "pp_range", KoreanPriceHelper.PriceRange.ALL.name)
        mutableStateOf(KoreanPriceHelper.PriceRange.entries.firstOrNull { it.name == raw } ?: KoreanPriceHelper.PriceRange.ALL)
    }
    var currentPrice by remember {
        val saved = StudyProgressStore.getInt(context, "pp_price", -1)
        if (saved > 0) {
            mutableIntStateOf(saved)
        } else {
            val fresh = KoreanPriceHelper.randomPrice(selectedRange)
            StudyProgressStore.putInt(context, "pp_price", fresh)
            mutableIntStateOf(fresh)
        }
    }
    var userInput by remember { mutableStateOf(StudyProgressStore.getString(context, "pp_input", "")) }
    var checkedCorrect by remember {
        val v = StudyProgressStore.getInt(context, "pp_checked", -1)
        mutableStateOf(when (v) { 1 -> true; 0 -> false; else -> null })
    }
    var revealedAnswer by remember { mutableStateOf(StudyProgressStore.getBoolean(context, "pp_revealed", false)) }
    var showHintRule by remember { mutableStateOf(StudyProgressStore.getBoolean(context, "pp_hint", false)) }
    var correctCount by remember { mutableIntStateOf(StudyProgressStore.getInt(context, "pp_correct", 0)) }
    var attemptCount by remember { mutableIntStateOf(StudyProgressStore.getInt(context, "pp_attempt", 0)) }

    val nextPrice: (KoreanPriceHelper.PriceRange) -> Unit = { range ->
        val fresh = KoreanPriceHelper.randomPrice(range)
        currentPrice = fresh
        StudyProgressStore.putInt(context, "pp_price", fresh)
        userInput = ""
        checkedCorrect = null
        revealedAnswer = false
        StudyProgressStore.putString(context, "pp_input", "")
        StudyProgressStore.putInt(context, "pp_checked", -1)
        StudyProgressStore.putBoolean(context, "pp_revealed", false)
    }

    val quickChips = remember {
        listOf("일", "이", "삼", "사", "오", "육", "칠", "팔", "구", "십", "백", "천", "만", "원")
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .navigationBarsPadding()
    ) {
        MinimalOthersTopBar(
            title = "Practice Price",
            onBackClick = onBackClick,
            backTestTag = "practice_price_back_btn"
        )
        HorizontalDivider(color = MinimalBorderSubtle, thickness = 1.dp)

        val priceScrollState = rememberPersistentScrollState("practice_price", isReady = true)
        val priceDepthHost = rememberDepthScrollViewport(priceScrollState)
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 700.dp)
                    .depthScrollViewport(priceDepthHost)
                    .verticalScroll(priceScrollState)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Range Selector Chips
                FlowRow(
                    modifier = Modifier.depthScrollItem(priceDepthHost),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    KoreanPriceHelper.PriceRange.entries.forEach { range ->
                        val isSelected = range == selectedRange
                        val rangeInteraction = remember { MutableInteractionSource() }
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, if (isSelected) MaterialTheme.colorScheme.primary else MinimalBorderSubtle),
                            modifier = Modifier
                                .defaultMinSize(minHeight = 48.dp)
                                .pressScale(rangeInteraction, pressedScale = 0.94f)
                                .clip(RoundedCornerShape(18.dp))
                                .clickable(
                                    interactionSource = rangeInteraction,
                                    indication = LocalIndication.current
                                ) {
                                    selectedRange = range
                                    StudyProgressStore.putString(context, "pp_range", range.name)
                                    nextPrice(range)
                                }
                                .testTag("price_range_${range.name.lowercase()}")
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                            ) {
                                Text(
                                    text = range.label,
                                    fontSize = 12.5.sp,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                    color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }

                // Price Prompt Card
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    modifier = Modifier
                        .fillMaxWidth()
                        .depthScrollItem(priceDepthHost)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = KoreanPriceHelper.formatWon(currentPrice),
                            fontSize = 40.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.testTag("practice_price_display")
                        )
                    }
                }

                // Input Field
                OutlinedTextField(
                    value = userInput,
                    onValueChange = {
                        userInput = it
                        StudyProgressStore.putString(context, "pp_input", it)
                        if (checkedCorrect != null) {
                            checkedCorrect = null
                            StudyProgressStore.putInt(context, "pp_checked", -1)
                        }
                    },
                    label = { Text("Korean Price") },
                    placeholder = { Text("예: 이만 사천오백 원") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .depthScrollItem(priceDepthHost)
                        .testTag("practice_price_input")
                )

                // Action Row
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .depthScrollItem(priceDepthHost),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Button(
                        onClick = {
                            val ok = KoreanPriceHelper.matchesPriceAnswer(userInput, currentPrice)
                            if (checkedCorrect == null && !revealedAnswer) {
                                attemptCount += 1
                                StudyProgressStore.putInt(context, "pp_attempt", attemptCount)
                                if (ok) {
                                    correctCount += 1
                                    StudyProgressStore.putInt(context, "pp_correct", correctCount)
                                }
                            }
                            checkedCorrect = ok
                            StudyProgressStore.putInt(context, "pp_checked", if (ok) 1 else 0)
                        },
                        enabled = userInput.isNotBlank(),
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .defaultMinSize(minHeight = 48.dp)
                            .testTag("practice_price_check_btn")
                    ) {
                        Text("Check", fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }

                    OutlinedButton(
                        onClick = {
                            revealedAnswer = true
                            checkedCorrect = null
                            StudyProgressStore.putBoolean(context, "pp_revealed", true)
                            StudyProgressStore.putInt(context, "pp_checked", -1)
                        },
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                        modifier = Modifier
                            .defaultMinSize(minHeight = 48.dp)
                            .testTag("practice_price_reveal_btn")
                    ) {
                        Text("Answer", maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }

                    OutlinedButton(
                        onClick = { nextPrice(selectedRange) },
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                        modifier = Modifier
                            .defaultMinSize(minHeight = 48.dp)
                            .testTag("practice_price_next_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = "New random price",
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("New", maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }

                // Feedback Card
                val expectedKorean = remember(currentPrice) { KoreanPriceHelper.priceToKorean(currentPrice) }
                if (checkedCorrect != null || revealedAnswer) {
                    val isOk = checkedCorrect == true
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = if (isOk) MasteredGreenBg else MaterialTheme.colorScheme.surface,
                        border = BorderStroke(
                            1.dp,
                            if (isOk) MasteredGreen else MaterialTheme.colorScheme.outline
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .depthScrollItem(priceDepthHost)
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
                                        revealedAnswer -> "सही उत्तर (Answer)"
                                        else -> "फेरि प्रयास गर्नुहोस् (Not quite)"
                                    },
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isOk) MasteredGreen else MaterialTheme.colorScheme.onSurface
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = expectedKorean,
                                    fontSize = 17.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                            IconButton(
                                onClick = { viewModel.speakKorean(expectedKorean) },
                                modifier = Modifier.size(48.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                                    contentDescription = "Listen",
                                    tint = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }

                // Quick-Tap Chips
                FlowRow(
                    modifier = Modifier
                        .fillMaxWidth()
                        .depthScrollItem(priceDepthHost),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    quickChips.forEach { token ->
                        QuickTokenChip(
                            label = token,
                            onClick = {
                                val nextVal = if (token == "원" && userInput.isNotEmpty() && !userInput.endsWith(" ")) {
                                    "$userInput 원"
                                } else {
                                    "$userInput$token"
                                }
                                userInput = nextVal
                                checkedCorrect = null
                                StudyProgressStore.putString(context, "pp_input", nextVal)
                                StudyProgressStore.putInt(context, "pp_checked", -1)
                            }
                        )
                    }
                    QuickTokenChip(
                        label = "Space",
                        onClick = {
                            val nextVal = "$userInput "
                            userInput = nextVal
                            StudyProgressStore.putString(context, "pp_input", nextVal)
                        }
                    )
                    QuickTokenChip(
                        label = "⌫",
                        onClick = {
                            if (userInput.isNotEmpty()) {
                                val nextVal = userInput.dropLast(1)
                                userInput = nextVal
                                checkedCorrect = null
                                StudyProgressStore.putString(context, "pp_input", nextVal)
                                StudyProgressStore.putInt(context, "pp_checked", -1)
                            }
                        }
                    )
                    QuickTokenChip(
                        label = "Clear",
                        onClick = {
                            userInput = ""
                            checkedCorrect = null
                            StudyProgressStore.putString(context, "pp_input", "")
                            StudyProgressStore.putInt(context, "pp_checked", -1)
                        }
                    )
                }

                TextButton(
                    onClick = {
                        val next = !showHintRule
                        showHintRule = next
                        StudyProgressStore.putBoolean(context, "pp_hint", next)
                    },
                    modifier = Modifier
                        .depthScrollItem(priceDepthHost)
                        .defaultMinSize(minHeight = 48.dp)
                ) {
                    Text(if (showHintRule) "Hide Rule" else "Show Price Rule (नेपाली)")
                }
                val reduceMotion = LocalReduceMotion.current
                AnimatedVisibility(
                    visible = showHintRule,
                    enter = AppMotionSpecs.expandFadeIn(reduceMotion),
                    exit = AppMotionSpecs.shrinkFadeOut(reduceMotion),
                    modifier = Modifier.depthScrollItem(priceDepthHost)
                ) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MinimalBorderSubtle),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "• मूल्यमा सधैँ चिनियाँ संख्या (일, 이, 삼...) + 원 प्रयोग हुन्छ।\n" +
                                "• 10 = 십, 100 = 백, 1,000 = 천, 10,000 = 만 ('일' अगाडि राखिँदैन)।\n" +
                                "• 100,000 = 십만, 1,000,000 = 백만।",
                            fontSize = 13.sp,
                            lineHeight = 19.sp,
                            color = MinimalTextSecondary,
                            modifier = Modifier.padding(14.dp)
                        )
                    }
                }
            }
        }
    }
}

private fun appendKoreanToken(current: String, token: String): String {
    val trimmed = current.trimEnd()
    return if (trimmed.isEmpty()) token else "$trimmed $token"
}

@Composable
private fun QuickTokenChip(
    label: String,
    onClick: () -> Unit
) {
    val chipInteraction = remember { MutableInteractionSource() }
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = MaterialTheme.colorScheme.surfaceVariant,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = Modifier
            .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
            .pressScale(chipInteraction, pressedScale = 0.92f)
            .clip(RoundedCornerShape(10.dp))
            .clickable(
                interactionSource = chipInteraction,
                indication = LocalIndication.current,
                onClick = onClick
            )
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
        ) {
            Text(
                text = label,
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}
