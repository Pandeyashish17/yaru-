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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.KoreanPriceHelper
import com.example.data.KoreanTimeHelper
import com.example.ui.GrammarViewModel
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

    var includeAmPm by rememberSaveable { mutableStateOf(false) }
    var prompt by remember { mutableStateOf(KoreanTimeHelper.randomTime(includeAmPm)) }
    var userInput by rememberSaveable { mutableStateOf("") }
    var checkedCorrect by remember { mutableStateOf<Boolean?>(null) }
    var revealedAnswer by remember { mutableStateOf(false) }
    var showHintRule by rememberSaveable { mutableStateOf(false) }
    var correctCount by rememberSaveable { mutableIntStateOf(0) }
    var attemptCount by rememberSaveable { mutableIntStateOf(0) }

    val nextChallenge: (Boolean) -> Unit = { amPm ->
        prompt = KoreanTimeHelper.randomTime(amPm)
        userInput = ""
        checkedCorrect = null
        revealedAnswer = false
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
            title = "Practice Time (시간 연습)",
            subtitle = "Score: $correctCount / $attemptCount",
            onBackClick = onBackClick,
            backTestTag = "practice_time_back_btn"
        ) {
            TextButton(
                onClick = {
                    val nextAmPm = !includeAmPm
                    includeAmPm = nextAmPm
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

        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 700.dp)
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Digital Time Prompt Card
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "अहिले कति बज्यो? (Write in Korean)",
                            fontSize = 13.sp,
                            color = MinimalTextSecondary
                        )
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
                        if (checkedCorrect != null) checkedCorrect = null
                    },
                    label = { Text("Korean Time") },
                    placeholder = { Text("예: 세 시 반 / 네 시 이십 분") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("practice_time_input")
                )

                // Action Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Button(
                        onClick = {
                            val ok = KoreanTimeHelper.matchesTimeAnswer(userInput, prompt)
                            if (checkedCorrect == null && !revealedAnswer) {
                                attemptCount += 1
                                if (ok) correctCount += 1
                            }
                            checkedCorrect = ok
                        },
                        enabled = userInput.isNotBlank(),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .defaultMinSize(minHeight = 48.dp)
                            .testTag("practice_time_check_btn")
                    ) {
                        Text("Check", fontWeight = FontWeight.Bold)
                    }

                    OutlinedButton(
                        onClick = {
                            revealedAnswer = true
                            checkedCorrect = null
                        },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .defaultMinSize(minHeight = 48.dp)
                            .testTag("practice_time_reveal_btn")
                    ) {
                        Text("Answer")
                    }

                    OutlinedButton(
                        onClick = { nextChallenge(includeAmPm) },
                        shape = RoundedCornerShape(12.dp),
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
                        Text("New")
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
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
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
                Text(
                    text = "Quick Tap Chips",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = MinimalTextSecondary
                )
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    quickChips.forEach { token ->
                        QuickTokenChip(
                            label = token,
                            onClick = {
                                userInput = appendKoreanToken(userInput, token)
                                checkedCorrect = null
                            }
                        )
                    }
                    QuickTokenChip(
                        label = "Space",
                        onClick = { userInput = "$userInput " }
                    )
                    QuickTokenChip(
                        label = "⌫",
                        onClick = {
                            if (userInput.isNotEmpty()) {
                                userInput = userInput.dropLast(1)
                                checkedCorrect = null
                            }
                        }
                    )
                    QuickTokenChip(
                        label = "Clear",
                        onClick = {
                            userInput = ""
                            checkedCorrect = null
                        }
                    )
                }

                // Compact Rule Helper Toggle
                TextButton(
                    onClick = { showHintRule = !showHintRule },
                    modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                ) {
                    Text(if (showHintRule) "Hide Rule" else "Show Time Rule (नेपाली)")
                }
                AnimatedVisibility(visible = showHintRule) {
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

    var selectedRange by remember { mutableStateOf(KoreanPriceHelper.PriceRange.ALL) }
    var currentPrice by rememberSaveable { mutableIntStateOf(KoreanPriceHelper.randomPrice(selectedRange)) }
    var userInput by rememberSaveable { mutableStateOf("") }
    var checkedCorrect by remember { mutableStateOf<Boolean?>(null) }
    var revealedAnswer by remember { mutableStateOf(false) }
    var showHintRule by rememberSaveable { mutableStateOf(false) }
    var correctCount by rememberSaveable { mutableIntStateOf(0) }
    var attemptCount by rememberSaveable { mutableIntStateOf(0) }

    val nextPrice: (KoreanPriceHelper.PriceRange) -> Unit = { range ->
        currentPrice = KoreanPriceHelper.randomPrice(range)
        userInput = ""
        checkedCorrect = null
        revealedAnswer = false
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
            title = "Practice Price (가격 연습)",
            subtitle = "Score: $correctCount / $attemptCount",
            onBackClick = onBackClick,
            backTestTag = "practice_price_back_btn"
        )
        HorizontalDivider(color = MinimalBorderSubtle, thickness = 1.dp)

        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 700.dp)
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Range Selector Chips
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    KoreanPriceHelper.PriceRange.entries.forEach { range ->
                        val isSelected = range == selectedRange
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, if (isSelected) MaterialTheme.colorScheme.primary else MinimalBorderSubtle),
                            modifier = Modifier
                                .defaultMinSize(minHeight = 48.dp)
                                .clip(RoundedCornerShape(18.dp))
                                .clickable {
                                    selectedRange = range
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
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "얼마예요? (Write price in Korean)",
                            fontSize = 13.sp,
                            color = MinimalTextSecondary
                        )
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
                        if (checkedCorrect != null) checkedCorrect = null
                    },
                    label = { Text("Korean Price") },
                    placeholder = { Text("예: 이만 사천오백 원") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("practice_price_input")
                )

                // Action Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Button(
                        onClick = {
                            val ok = KoreanPriceHelper.matchesPriceAnswer(userInput, currentPrice)
                            if (checkedCorrect == null && !revealedAnswer) {
                                attemptCount += 1
                                if (ok) correctCount += 1
                            }
                            checkedCorrect = ok
                        },
                        enabled = userInput.isNotBlank(),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .defaultMinSize(minHeight = 48.dp)
                            .testTag("practice_price_check_btn")
                    ) {
                        Text("Check", fontWeight = FontWeight.Bold)
                    }

                    OutlinedButton(
                        onClick = {
                            revealedAnswer = true
                            checkedCorrect = null
                        },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .defaultMinSize(minHeight = 48.dp)
                            .testTag("practice_price_reveal_btn")
                    ) {
                        Text("Answer")
                    }

                    OutlinedButton(
                        onClick = { nextPrice(selectedRange) },
                        shape = RoundedCornerShape(12.dp),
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
                        Text("New")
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
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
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
                Text(
                    text = "Quick Tap Chips",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = MinimalTextSecondary
                )
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    quickChips.forEach { token ->
                        QuickTokenChip(
                            label = token,
                            onClick = {
                                userInput = if (token == "원" && userInput.isNotEmpty() && !userInput.endsWith(" ")) {
                                    "$userInput 원"
                                } else {
                                    "$userInput$token"
                                }
                                checkedCorrect = null
                            }
                        )
                    }
                    QuickTokenChip(
                        label = "Space",
                        onClick = { userInput = "$userInput " }
                    )
                    QuickTokenChip(
                        label = "⌫",
                        onClick = {
                            if (userInput.isNotEmpty()) {
                                userInput = userInput.dropLast(1)
                                checkedCorrect = null
                            }
                        }
                    )
                    QuickTokenChip(
                        label = "Clear",
                        onClick = {
                            userInput = ""
                            checkedCorrect = null
                        }
                    )
                }

                TextButton(
                    onClick = { showHintRule = !showHintRule },
                    modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                ) {
                    Text(if (showHintRule) "Hide Rule" else "Show Price Rule (नेपाली)")
                }
                AnimatedVisibility(visible = showHintRule) {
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
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = MaterialTheme.colorScheme.surfaceVariant,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = Modifier
            .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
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
