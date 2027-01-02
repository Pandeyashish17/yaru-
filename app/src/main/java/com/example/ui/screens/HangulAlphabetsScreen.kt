package com.example.ui.screens

import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.HangulAlphabetData
import com.example.data.HangulConsonant
import com.example.data.HangulVowel
import com.example.data.StudyProgressStore
import com.example.data.UniversalSavedItem
import com.example.ui.GrammarViewModel
import com.example.ui.components.GlobalSearchBarTrigger
import com.example.ui.components.depthScrollEffect
import com.example.ui.components.pressScale
import com.example.ui.components.quickSaveClickable
import com.example.ui.components.rememberQuickSaveHandler
import com.example.ui.components.rememberPersistentLazyListState
import com.example.ui.components.rememberPersistentScrollState
import com.example.ui.components.subtleScrollSpring
import com.example.ui.theme.MinimalBorder
import com.example.ui.theme.MinimalBorderSubtle
import com.example.ui.theme.MinimalTextMuted
import com.example.ui.theme.MinimalTextSecondary
import kotlinx.coroutines.launch

@Composable
fun HangulAlphabetsScreen(
    viewModel: GrammarViewModel,
    onNavigateToSearch: () -> Unit = {},
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler { onBackClick() }

    val context = LocalContext.current
    val clipboardManager = LocalClipboardManager.current
    val coroutineScope = rememberCoroutineScope()
    val listState = rememberPersistentLazyListState(
        key = "hangul_alphabets_list",
        isReady = true,
        itemCount = 6
    )

    var activeQuickJump by remember {
        mutableStateOf(StudyProgressStore.getString(context, "hangul_quick_jump", "consonants"))
    }

    val consonants = HangulAlphabetData.CONSONANTS
    val basicVowels = HangulAlphabetData.BASIC_VOWELS
    val combinedVowels = HangulAlphabetData.COMBINED_VOWELS

    // Item index mapping for quick-jump scrolling:
    // Index 0: Section Intro Card
    // Index 1: Consonants Table (19)
    // Index 2: Basic Vowels Table (10)
    // Index 3: Combined Vowels Table (11)
    // Index 4: Basic Vowels Table (19 Consonants x 10 Basic Vowels)
    // Index 5: Combined Vowels Table (19 Consonants x 11 Combined Vowels)

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .navigationBarsPadding()
    ) {
        // 1. Top App Bar
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MinimalBorderSubtle)
        ) {
            Column(modifier = Modifier.statusBarsPadding()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        IconButton(
                            onClick = onBackClick,
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("hangul_back_btn")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Back",
                                tint = MaterialTheme.colorScheme.onSurface
                            )
                        }

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "한글",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "19 consonants · 10 basic · 11 combined vowels",
                                fontSize = 12.sp,
                                color = MinimalTextSecondary,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        // Search Button
                        IconButton(
                            onClick = onNavigateToSearch,
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("hangul_top_search_btn")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Search,
                                contentDescription = "Search",
                                tint = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.size(20.dp)
                            )
                        }

                        // Copy All Button
                        IconButton(
                            onClick = {
                                val text = copyAllHangulGuideText()
                                clipboardManager.setText(AnnotatedString(text))
                                Toast.makeText(context, "Copied Hangul tables to clipboard!", Toast.LENGTH_SHORT).show()
                            },
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("hangul_copy_btn")
                        ) {
                            Icon(
                                imageVector = Icons.Default.ContentCopy,
                                contentDescription = "Copy all",
                                tint = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }

                // Single Search Trigger -> Navigate to Deep Search Page
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 4.dp)
                ) {
                    GlobalSearchBarTrigger(
                        onClick = onNavigateToSearch,
                        placeholder = "Search Hangul sounds, syllables & words...",
                        testTag = "hangul_search_trigger"
                    )
                }

                // 2. Seamless Quick-Jump Anchor Bar
                // Allows user to instantly jump to any section without leaving the screen!
                LazyRow(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    item {
                        QuickJumpChip(
                            label = "19 Consonants",
                            isSelected = activeQuickJump == "consonants",
                            onClick = {
                                activeQuickJump = "consonants"
                                StudyProgressStore.putString(context, "hangul_quick_jump", "consonants")
                                coroutineScope.launch { listState.animateScrollToItem(1) }
                            }
                        )
                    }
                    item {
                        QuickJumpChip(
                            label = "10 Basic Vowels",
                            isSelected = activeQuickJump == "basic_vowels",
                            onClick = {
                                activeQuickJump = "basic_vowels"
                                StudyProgressStore.putString(context, "hangul_quick_jump", "basic_vowels")
                                coroutineScope.launch { listState.animateScrollToItem(2) }
                            }
                        )
                    }
                    item {
                        QuickJumpChip(
                            label = "11 Combined Vowels",
                            isSelected = activeQuickJump == "combined_vowels",
                            onClick = {
                                activeQuickJump = "combined_vowels"
                                StudyProgressStore.putString(context, "hangul_quick_jump", "combined_vowels")
                                coroutineScope.launch { listState.animateScrollToItem(3) }
                            }
                        )
                    }
                    item {
                        QuickJumpChip(
                            label = "Basic Vowels Table",
                            isSelected = activeQuickJump == "table_basic",
                            onClick = {
                                activeQuickJump = "table_basic"
                                StudyProgressStore.putString(context, "hangul_quick_jump", "table_basic")
                                coroutineScope.launch { listState.animateScrollToItem(4) }
                            }
                        )
                    }
                    item {
                        QuickJumpChip(
                            label = "Combined Vowels Table",
                            isSelected = activeQuickJump == "table_combined",
                            onClick = {
                                activeQuickJump = "table_combined"
                                StudyProgressStore.putString(context, "hangul_quick_jump", "table_combined")
                                coroutineScope.launch { listState.animateScrollToItem(5) }
                            }
                        )
                    }
                }
            }
        }

        // UNIFIED CONTINUOUS FLOW
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentAlignment = Alignment.TopCenter
        ) {
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 760.dp)
                    .padding(horizontal = 14.dp),
                contentPadding = PaddingValues(top = 12.dp, bottom = 48.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
            item(key = "hangul_intro") {
                Box(modifier = Modifier.fillMaxWidth().depthScrollEffect(listState, "hangul_intro")) {
                    SectionIntroCard(
                        spec = SectionIntroSpec(
                            summaryNepali = "कोरियाली अक्षर (Hangul — 한글) पढ्न र लेख्न सिक्ने पहिलो आधारभूत पाइला। यहाँ १९ व्यञ्जन (१४ आधारभूत + ५ संयुक्त Consonants), १० आधारभूत स्वर (Basic Vowels) र ११ मिश्रित स्वर (Combined Vowels) को सही आकार, नेपाली उच्चारण र आवाज सुन्दै अभ्यास गर्न सकिन्छ।",
                            examples = listOf(
                                SectionIntroExample("ㄱ + ㅏ = 가 (गा/का)", "व्यञ्जन (Consonant) + स्वर (Vowel) मिलेर एउटा अक्षर बन्छ।"),
                                SectionIntroExample("ㄴ + ㅏ + ㅁ = 남 (नाम)", "अक्षरको तल झुन्डिएर आउने व्यञ्जनलाई Batchim (받침) भनिन्छ।"),
                                SectionIntroExample("ㄲ · ㄸ · ㅃ · ㅆ · ㅉ", "५ वटा कडा/संयुक्त व्यञ्जन (Double/Tense Consonants)।"),
                                SectionIntroExample("ㅐ · ㅔ · ㅘ · ㅝ", "दुईवटा स्वर मिलेर बनेका संयुक्त स्वर (Combined Vowels)।")
                            ),
                            testTag = "hangul_intro_card"
                        )
                    )
                }
            }

            // Item 1: 19 Korean Consonants Table
            item(key = "consonants_section") {
                Box(modifier = Modifier.fillMaxWidth().depthScrollEffect(listState, "consonants_section").subtleScrollSpring(key = "hangul_consonants")) {
                    ConsonantsUnifiedCard(
                        consonants = consonants,
                        onSpeak = { viewModel.speakKorean(it) }
                    )
                }
            }

            // Item 1: 10 Basic Vowels Table
            item(key = "basic_vowels_section") {
                Box(modifier = Modifier.fillMaxWidth().depthScrollEffect(listState, "basic_vowels_section").subtleScrollSpring(key = "hangul_basic_vowels")) {
                    BasicVowelsUnifiedCard(
                        basicVowels = basicVowels,
                        onSpeak = { viewModel.speakKorean(it) }
                    )
                }
            }

            // Item 2: 11 Combined Vowels Table
            item(key = "combined_vowels_section") {
                Box(modifier = Modifier.fillMaxWidth().depthScrollEffect(listState, "combined_vowels_section").subtleScrollSpring(key = "hangul_combined_vowels")) {
                    CombinedVowelsUnifiedCard(
                        combinedVowels = combinedVowels,
                        onSpeak = { viewModel.speakKorean(it) }
                    )
                }
            }

            // Item 3: Interactive Table (19 Consonants x 10 Basic Vowels)
            item(key = "table_basic_section") {
                Box(modifier = Modifier.fillMaxWidth().depthScrollEffect(listState, "table_basic_section").subtleScrollSpring(key = "hangul_table_basic")) {
                    HangulTableCard(
                        title = "10 Basic Vowels Table",
                        subtitle = "Tap any cell to listen · Scroll horizontally",
                        consonants = consonants,
                        vowels = basicVowels,
                        isCombinedVowels = false,
                        onSpeak = { viewModel.speakKorean(it) }
                    )
                }
            }

            // Item 4: Interactive Table (19 Consonants x 11 Combined Vowels)
            item(key = "table_combined_section") {
                Box(modifier = Modifier.fillMaxWidth().depthScrollEffect(listState, "table_combined_section").subtleScrollSpring(key = "hangul_table_combined")) {
                    HangulTableCard(
                        title = "11 Combined Vowels Table",
                        subtitle = "Tap any cell to listen · Scroll horizontally",
                        consonants = consonants,
                        vowels = combinedVowels,
                        isCombinedVowels = true,
                        onSpeak = { viewModel.speakKorean(it) }
                    )
                }
            }
        }
        }
    }
}

// ==========================================
// QUICK-JUMP CHIP
// ==========================================

@Composable
private fun QuickJumpChip(
    label: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val chipInteraction = remember { MutableInteractionSource() }
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
        border = BorderStroke(1.dp, if (isSelected) MaterialTheme.colorScheme.primary else MinimalBorder),
        modifier = Modifier
            .pressScale(chipInteraction, pressedScale = 0.93f)
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(16.dp))
            .clickable(
                interactionSource = chipInteraction,
                indication = LocalIndication.current
            ) { onClick() }
    ) {
        Text(
            text = label,
            fontSize = 12.sp,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
            color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
        )
    }
}

// ==========================================
// 1. CONSONANTS TABLE (All 19 in One Table)
// ==========================================

@Composable
private fun ConsonantsUnifiedCard(
    consonants: List<HangulConsonant>,
    onSpeak: (String) -> Unit
) {
    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.5.dp, MinimalBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column {
            // Header
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surfaceVariant)
                    .padding(horizontal = 14.dp, vertical = 10.dp)
            ) {
                Text(
                    text = "19 Consonants",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            HorizontalDivider(color = MinimalBorder, thickness = 1.dp)

            // Table Columns Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f)),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .width(86.dp)
                        .padding(vertical = 9.dp, horizontal = 4.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Korean",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                Box(modifier = Modifier.width(1.dp).height(34.dp).background(MinimalBorder))

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .padding(vertical = 9.dp, horizontal = 8.dp),
                    contentAlignment = Alignment.CenterStart
                ) {
                    Text(
                        text = "English",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                Box(modifier = Modifier.width(1.dp).height(34.dp).background(MinimalBorder))

                Box(
                    modifier = Modifier
                        .weight(1.1f)
                        .padding(vertical = 9.dp, horizontal = 8.dp),
                    contentAlignment = Alignment.CenterStart
                ) {
                    Text(
                        text = "Nepali",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }

            HorizontalDivider(color = MinimalBorder, thickness = 1.dp)

            // Consonants Rows
            val onQuickSave = rememberQuickSaveHandler()
            consonants.forEachIndexed { index, c ->
                val rowBg = if (index % 2 == 1) com.example.ui.theme.LocalExtendedColors.current.alternatingRow else MaterialTheme.colorScheme.surface
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(rowBg)
                        .quickSaveClickable(
                            onClick = { onSpeak(c.pronunciationSyllable) },
                            onLongClick = {
                                onQuickSave(
                                    UniversalSavedItem(
                                        id = "hangul_c:${c.char}",
                                        sourceLabel = "Hangul Consonant",
                                        primaryKo = "${c.char} (${c.pronunciationSyllable})",
                                        meaningEn = c.soundEnglish,
                                        meaningNe = c.soundNepali,
                                        speakText = c.pronunciationSyllable
                                    )
                                )
                            }
                        ),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Cell 1: Korean Letter + Clickable Audio Icon (pronounces phonetic pronunciation)
                    Box(
                        modifier = Modifier
                            .width(86.dp)
                            .padding(vertical = 4.dp, horizontal = 2.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Text(
                                text = c.char,
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            IconButton(
                                onClick = { onSpeak(c.pronunciationSyllable) },
                                modifier = Modifier.size(48.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.VolumeUp,
                                    contentDescription = "Speak ${c.char}",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(17.dp)
                                )
                            }
                        }
                    }
                    Box(modifier = Modifier.width(1.dp).height(36.dp).background(MinimalBorderSubtle))

                    // Cell 2: English Pronunciation
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .padding(vertical = 8.dp, horizontal = 8.dp),
                        contentAlignment = Alignment.CenterStart
                    ) {
                        Text(
                            text = c.soundEnglish,
                            fontSize = 13.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    Box(modifier = Modifier.width(1.dp).height(36.dp).background(MinimalBorderSubtle))

                    // Cell 3: Nepali Pronunciation
                    Box(
                        modifier = Modifier
                            .weight(1.1f)
                            .padding(vertical = 8.dp, horizontal = 6.dp),
                        contentAlignment = Alignment.CenterStart
                    ) {
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = com.example.ui.theme.LocalExtendedColors.current.phoneticPillBg,
                            border = BorderStroke(1.dp, com.example.ui.theme.LocalExtendedColors.current.phoneticPillBorder)
                        ) {
                            Text(
                                text = c.soundNepali,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = com.example.ui.theme.LocalExtendedColors.current.phoneticPillText,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                }

                if (index < consonants.size - 1) {
                    HorizontalDivider(color = MinimalBorderSubtle, thickness = 1.dp)
                }
            }
        }
    }
}

// ==========================================
// 3. BASIC VOWELS TABLE (10 Basic Vowels)
// ==========================================

@Composable
private fun BasicVowelsUnifiedCard(
    basicVowels: List<HangulVowel>,
    onSpeak: (String) -> Unit
) {
    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.5.dp, MinimalBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column {
            // Header
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surfaceVariant)
                    .padding(horizontal = 14.dp, vertical = 10.dp)
            ) {
                Text(
                    text = "10 Basic Vowels",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "ㅏ · ㅑ · ㅓ · ㅕ · ㅗ · ㅛ · ㅜ · ㅠ · ㅡ · ㅣ",
                    fontSize = 12.sp,
                    color = MinimalTextSecondary
                )
            }

            HorizontalDivider(color = MinimalBorder, thickness = 1.dp)

            // Table Columns Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f)),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .width(86.dp)
                        .padding(vertical = 9.dp, horizontal = 4.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Korean",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                Box(modifier = Modifier.width(1.dp).height(34.dp).background(MinimalBorder))

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .padding(vertical = 9.dp, horizontal = 8.dp),
                    contentAlignment = Alignment.CenterStart
                ) {
                    Text(
                        text = "English",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                Box(modifier = Modifier.width(1.dp).height(34.dp).background(MinimalBorder))

                Box(
                    modifier = Modifier
                        .weight(1.1f)
                        .padding(vertical = 9.dp, horizontal = 8.dp),
                    contentAlignment = Alignment.CenterStart
                ) {
                    Text(
                        text = "Nepali",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }

            HorizontalDivider(color = MinimalBorder, thickness = 1.dp)

            val onQuickSave = rememberQuickSaveHandler()
            basicVowels.forEachIndexed { index, v ->
                val rowBg = if (index % 2 == 1) com.example.ui.theme.LocalExtendedColors.current.alternatingRow else MaterialTheme.colorScheme.surface
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(rowBg)
                        .quickSaveClickable(
                            onClick = { onSpeak(v.char) },
                            onLongClick = {
                                onQuickSave(
                                    UniversalSavedItem(
                                        id = "hangul_v:${v.char}",
                                        sourceLabel = "Basic Vowel",
                                        primaryKo = v.char,
                                        meaningEn = v.soundEnglish,
                                        meaningNe = v.soundNepali,
                                        speakText = v.char
                                    )
                                )
                            }
                        ),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Cell 1: Korean Vowel + Clickable Audio Icon
                    Box(
                        modifier = Modifier
                            .width(86.dp)
                            .padding(vertical = 4.dp, horizontal = 2.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Text(
                                text = v.char,
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            IconButton(
                                onClick = { onSpeak(v.char) },
                                modifier = Modifier.size(48.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.VolumeUp,
                                    contentDescription = "Speak ${v.char}",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(17.dp)
                                )
                            }
                        }
                    }
                    Box(modifier = Modifier.width(1.dp).height(36.dp).background(MinimalBorderSubtle))

                    // Cell 2: English Pronunciation
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .padding(vertical = 8.dp, horizontal = 8.dp),
                        contentAlignment = Alignment.CenterStart
                    ) {
                        Text(
                            text = v.soundEnglish,
                            fontSize = 13.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    Box(modifier = Modifier.width(1.dp).height(36.dp).background(MinimalBorderSubtle))

                    // Cell 3: Nepali Pronunciation
                    Box(
                        modifier = Modifier
                            .weight(1.1f)
                            .padding(vertical = 8.dp, horizontal = 6.dp),
                        contentAlignment = Alignment.CenterStart
                    ) {
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = com.example.ui.theme.LocalExtendedColors.current.phoneticPillBg,
                            border = BorderStroke(1.dp, com.example.ui.theme.LocalExtendedColors.current.phoneticPillBorder)
                        ) {
                            Text(
                                text = v.soundNepali,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = com.example.ui.theme.LocalExtendedColors.current.phoneticPillText,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                }

                if (index < basicVowels.size - 1) {
                    HorizontalDivider(color = MinimalBorderSubtle, thickness = 1.dp)
                }
            }
        }
    }
}

// ==========================================
// 3. COMBINED VOWELS TABLE (11 Combined Vowels)
// ==========================================

@Composable
private fun CombinedVowelsUnifiedCard(
    combinedVowels: List<HangulVowel>,
    onSpeak: (String) -> Unit
) {
    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.5.dp, MinimalBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column {
            // Header
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surfaceVariant)
                    .padding(horizontal = 14.dp, vertical = 10.dp)
            ) {
                Text(
                    text = "11 Combined Vowels",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "ㅐ · ㅒ · ㅔ · ㅖ · ㅘ · ㅙ · ㅚ · ㅝ · ㅞ · ㅟ · ㅢ",
                    fontSize = 12.sp,
                    color = MinimalTextSecondary
                )
            }

            HorizontalDivider(color = MinimalBorder, thickness = 1.dp)

            // Table Columns Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f)),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .width(86.dp)
                        .padding(vertical = 9.dp, horizontal = 4.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Korean",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                Box(modifier = Modifier.width(1.dp).height(34.dp).background(MinimalBorder))

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .padding(vertical = 9.dp, horizontal = 8.dp),
                    contentAlignment = Alignment.CenterStart
                ) {
                    Text(
                        text = "English",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                Box(modifier = Modifier.width(1.dp).height(34.dp).background(MinimalBorder))

                Box(
                    modifier = Modifier
                        .weight(1.1f)
                        .padding(vertical = 9.dp, horizontal = 8.dp),
                    contentAlignment = Alignment.CenterStart
                ) {
                    Text(
                        text = "Nepali",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }

            HorizontalDivider(color = MinimalBorder, thickness = 1.dp)

            val onQuickSave = rememberQuickSaveHandler()
            combinedVowels.forEachIndexed { index, v ->
                val rowBg = if (index % 2 == 1) com.example.ui.theme.LocalExtendedColors.current.alternatingRow else MaterialTheme.colorScheme.surface
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(rowBg)
                        .quickSaveClickable(
                            onClick = { onSpeak(v.char) },
                            onLongClick = {
                                onQuickSave(
                                    UniversalSavedItem(
                                        id = "hangul_cv:${v.char}",
                                        sourceLabel = "Combined Vowel",
                                        primaryKo = v.char,
                                        meaningEn = v.soundEnglish,
                                        meaningNe = v.soundNepali,
                                        speakText = v.char
                                    )
                                )
                            }
                        ),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Cell 1: Korean Vowel + Clickable Audio Icon
                    Box(
                        modifier = Modifier
                            .width(86.dp)
                            .padding(vertical = 4.dp, horizontal = 2.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Text(
                                text = v.char,
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            IconButton(
                                onClick = { onSpeak(v.char) },
                                modifier = Modifier.size(48.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.VolumeUp,
                                    contentDescription = "Speak ${v.char}",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(17.dp)
                                )
                            }
                        }
                    }
                    Box(modifier = Modifier.width(1.dp).height(36.dp).background(MinimalBorderSubtle))

                    // Cell 2: English Pronunciation
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .padding(vertical = 8.dp, horizontal = 8.dp),
                        contentAlignment = Alignment.CenterStart
                    ) {
                        Text(
                            text = v.soundEnglish,
                            fontSize = 13.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    Box(modifier = Modifier.width(1.dp).height(36.dp).background(MinimalBorderSubtle))

                    // Cell 3: Nepali Pronunciation
                    Box(
                        modifier = Modifier
                            .weight(1.1f)
                            .padding(vertical = 8.dp, horizontal = 6.dp),
                        contentAlignment = Alignment.CenterStart
                    ) {
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = com.example.ui.theme.LocalExtendedColors.current.phoneticPillBg,
                            border = BorderStroke(1.dp, com.example.ui.theme.LocalExtendedColors.current.phoneticPillBorder)
                        ) {
                            Text(
                                text = v.soundNepali,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = com.example.ui.theme.LocalExtendedColors.current.phoneticPillText,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                }

                if (index < combinedVowels.size - 1) {
                    HorizontalDivider(color = MinimalBorderSubtle, thickness = 1.dp)
                }
            }
        }
    }
}

// ==========================================
// 4. INTERACTIVE SYLLABLE TABLES (Basic Vowels & Combined Vowels)
// ==========================================

@Composable
private fun HangulTableCard(
    title: String,
    subtitle: String,
    consonants: List<HangulConsonant>,
    vowels: List<HangulVowel>,
    isCombinedVowels: Boolean,
    onSpeak: (String) -> Unit
) {
    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.5.dp, MinimalBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column {
            // Header
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surfaceVariant)
                    .padding(horizontal = 14.dp, vertical = 10.dp)
            ) {
                Text(
                    text = title,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = subtitle,
                    fontSize = 11.5.sp,
                    color = MinimalTextSecondary,
                    lineHeight = 16.sp
                )
            }

            HorizontalDivider(color = MinimalBorder, thickness = 1.dp)

            // Horizontal Scrollable Grid Table
            val horizontalScrollState = rememberPersistentScrollState("hangul_table_hscroll_$isCombinedVowels")
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(horizontalScrollState)
            ) {
                Column {
                    // Header Row: Top-left corner + Vowels
                    Row(
                        modifier = Modifier
                            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.85f)),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Corner cell: Consonant / Vowel label
                        Box(
                            modifier = Modifier
                                .width(84.dp)
                                .height(78.dp)
                                .padding(4.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = "व्यञ्जन \\ स्वर",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = "Consonant \\ Vowel",
                                    fontSize = 8.5.sp,
                                    color = MinimalTextMuted
                                )
                            }
                        }

                        // Vowel Column Headers
                        vowels.forEach { v ->
                            Box(modifier = Modifier.width(1.dp).height(78.dp).background(MinimalBorder))
                            Box(
                                modifier = Modifier
                                    .width(86.dp)
                                    .height(78.dp)
                                    .clickable { onSpeak(v.char) }
                                    .padding(vertical = 4.dp, horizontal = 2.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Center
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(
                                            text = v.char,
                                            fontSize = 17.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                        Spacer(modifier = Modifier.width(2.dp))
                                        Icon(
                                            imageVector = Icons.Default.VolumeUp,
                                            contentDescription = "Speak ${v.char}",
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(13.dp)
                                        )
                                    }
                                    Text(
                                        text = v.soundEnglish,
                                        fontSize = 10.5.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Surface(
                                        shape = RoundedCornerShape(4.dp),
                                        color = com.example.ui.theme.LocalExtendedColors.current.phoneticPillBg,
                                        border = BorderStroke(0.5.dp, com.example.ui.theme.LocalExtendedColors.current.phoneticPillBorder)
                                    ) {
                                        Text(
                                            text = v.soundNepali,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = com.example.ui.theme.LocalExtendedColors.current.phoneticPillText,
                                            textAlign = TextAlign.Center,
                                            modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    HorizontalDivider(color = MinimalBorder, thickness = 1.dp)

                    // 19 Consonant Rows
                    consonants.forEachIndexed { cIdx, c ->
                        val rowBg = if (cIdx % 2 == 1) com.example.ui.theme.LocalExtendedColors.current.alternatingRow else MaterialTheme.colorScheme.surface
                        Row(
                            modifier = Modifier.background(rowBg),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // Row Header: Consonant Info
                            Box(
                                modifier = Modifier
                                    .width(84.dp)
                                    .height(86.dp)
                                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                                    .clickable { onSpeak(c.pronunciationSyllable) }
                                    .padding(vertical = 4.dp, horizontal = 2.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Center
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(
                                            text = c.char,
                                            fontSize = 17.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                        Spacer(modifier = Modifier.width(2.dp))
                                        Icon(
                                            imageVector = Icons.Default.VolumeUp,
                                            contentDescription = "Speak ${c.char}",
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(13.dp)
                                        )
                                    }
                                    Text(
                                        text = c.soundEnglish,
                                        fontSize = 10.5.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Surface(
                                        shape = RoundedCornerShape(4.dp),
                                        color = com.example.ui.theme.LocalExtendedColors.current.phoneticPillBg,
                                        border = BorderStroke(0.5.dp, com.example.ui.theme.LocalExtendedColors.current.phoneticPillBorder)
                                    ) {
                                        Text(
                                            text = c.soundNepali,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = com.example.ui.theme.LocalExtendedColors.current.phoneticPillText,
                                            textAlign = TextAlign.Center,
                                            modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                                        )
                                    }
                                }
                            }

                            // Syllable Cells for this consonant
                            val (basicList, combinedList) = HangulAlphabetData.getCombinationsForConsonant(c.char)
                            val activeCombList = if (isCombinedVowels) combinedList else basicList
                            vowels.forEach { v ->
                                val comb = activeCombList.firstOrNull { it.vowelChar == v.char }
                                Box(modifier = Modifier.width(1.dp).height(86.dp).background(MinimalBorderSubtle))
                                Box(
                                    modifier = Modifier
                                        .width(86.dp)
                                        .height(86.dp)
                                        .clickable {
                                            if (comb != null) onSpeak(comb.syllable)
                                        }
                                        .padding(vertical = 4.dp, horizontal = 2.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (comb != null) {
                                        Column(
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            verticalArrangement = Arrangement.Center
                                        ) {
                                            // 1. Syllable + Speaker Audio Icon
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Text(
                                                    text = comb.syllable,
                                                    fontSize = 17.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = MaterialTheme.colorScheme.primary
                                                )
                                                Spacer(modifier = Modifier.width(2.dp))
                                                Icon(
                                                    imageVector = Icons.Default.VolumeUp,
                                                    contentDescription = "Speak ${comb.syllable}",
                                                    tint = MaterialTheme.colorScheme.primary,
                                                    modifier = Modifier.size(13.dp)
                                                )
                                            }
                                            // 2. English Pronunciation
                                            Text(
                                                text = comb.englishPronunciation,
                                                fontSize = 10.5.sp,
                                                fontWeight = FontWeight.Medium,
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                            Spacer(modifier = Modifier.height(2.dp))
                                            // 3. Exact Nepali Pronunciation (Prominent High-Contrast Blue Badge)
                                            Surface(
                                                shape = RoundedCornerShape(4.dp),
                                                color = com.example.ui.theme.LocalExtendedColors.current.phoneticPillBg,
                                                border = BorderStroke(1.dp, com.example.ui.theme.LocalExtendedColors.current.phoneticPillBorder)
                                            ) {
                                                Text(
                                                    text = comb.nepaliPronunciation,
                                                    fontSize = 12.5.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = com.example.ui.theme.LocalExtendedColors.current.phoneticPillText,
                                                    textAlign = TextAlign.Center,
                                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.5.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        if (cIdx < consonants.size - 1) {
                            HorizontalDivider(color = MinimalBorderSubtle, thickness = 1.dp)
                        }
                    }
                }
            }
        }
    }
}

// ==========================================
// 5. COPY TO CLIPBOARD HELPER
// ==========================================

private fun copyAllHangulGuideText(): String {
    val sb = StringBuilder()
    sb.append("=== KOREAN CONSONANTS ===\n")
    for (c in HangulAlphabetData.CONSONANTS) {
        sb.append("${c.char} - ${c.soundEnglish} - ${c.soundNepali}\n")
    }

    sb.append("\n=== 10 BASIC VOWELS ===\n")
    for (v in HangulAlphabetData.BASIC_VOWELS) {
        sb.append("${v.char} - ${v.soundEnglish} - ${v.soundNepali}\n")
    }

    sb.append("\n=== 11 COMBINED VOWELS ===\n")
    for (v in HangulAlphabetData.COMBINED_VOWELS) {
        sb.append("${v.char} - ${v.soundEnglish} - ${v.soundNepali}\n")
    }

    return sb.toString().trimEnd()
}
