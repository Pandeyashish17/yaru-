package com.example.ui.screens

import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.HangulAlphabetData
import com.example.data.HangulConsonant
import com.example.data.HangulSyllableCombination
import com.example.data.HangulVowel
import com.example.ui.GrammarViewModel
import com.example.ui.theme.MinimalBorder
import com.example.ui.theme.MinimalBorderSubtle
import com.example.ui.theme.MinimalTextMuted
import com.example.ui.theme.MinimalTextSecondary
import kotlinx.coroutines.launch

@Composable
fun HangulAlphabetsScreen(
    viewModel: GrammarViewModel,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler { onBackClick() }

    val context = LocalContext.current
    val clipboardManager = LocalClipboardManager.current
    val keyboardController = LocalSoftwareKeyboardController.current
    val coroutineScope = rememberCoroutineScope()
    val listState = rememberLazyListState()

    var searchQuery by remember { mutableStateOf("") }
    var isSearchActive by remember { mutableStateOf(false) }
    var activeQuickJump by remember { mutableStateOf("consonants") }

    val consonants = HangulAlphabetData.CONSONANTS
    val basicVowels = HangulAlphabetData.BASIC_VOWELS
    val combinedVowels = HangulAlphabetData.COMBINED_VOWELS
    val allCombinations = HangulAlphabetData.ALL_COMBINATIONS

    // Item index mapping for quick-jump scrolling:
    // Index 0: Overview Header
    // Index 1: Consonants Table (19)
    // Index 2: Basic Vowels Table (10)
    // Index 3: Combined Vowels Table (11)
    // Index 4: Combinations Header Intro
    // Index 5 + i: Consonant i combinations (ㄱ = 5, ㄴ = 6, ..., ㅉ = 23)

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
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
                            modifier = Modifier.testTag("hangul_back_btn")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Back",
                                tint = MaterialTheme.colorScheme.onSurface
                            )
                        }

                        Column {
                            Text(
                                text = "Korean Alphabets (한글)",
                                fontSize = 17.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "हङ्गुल वर्णमाला र सबै ३९९ संयोजन",
                                fontSize = 12.sp,
                                color = MinimalTextSecondary
                            )
                        }
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        // Search Button
                        IconButton(
                            onClick = {
                                isSearchActive = !isSearchActive
                                if (!isSearchActive) searchQuery = ""
                            },
                            modifier = Modifier.size(38.dp)
                        ) {
                            Icon(
                                imageVector = if (isSearchActive) Icons.Default.Clear else Icons.Default.Search,
                                contentDescription = "Search",
                                tint = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.size(20.dp)
                            )
                        }

                        // Copy All Button
                        IconButton(
                            onClick = {
                                val text = copyAllHangulGuideText(allCombinations)
                                clipboardManager.setText(AnnotatedString(text))
                                Toast.makeText(context, "Copied full Hangul guide to clipboard!", Toast.LENGTH_SHORT).show()
                            },
                            modifier = Modifier
                                .size(38.dp)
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

                // Search field
                AnimatedVisibility(visible = isSearchActive) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 6.dp)
                    ) {
                        OutlinedTextField(
                            value = searchQuery,
                            onValueChange = { searchQuery = it },
                            placeholder = { Text("Search (e.g. ga, गा, geu, गु, 가...)", fontSize = 13.sp) },
                            singleLine = true,
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Default.Search,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                            },
                            trailingIcon = {
                                if (searchQuery.isNotEmpty()) {
                                    IconButton(onClick = { searchQuery = "" }) {
                                        Icon(
                                            imageVector = Icons.Default.Clear,
                                            contentDescription = "Clear",
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }
                            },
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = MaterialTheme.colorScheme.primary,
                                unfocusedBorderColor = MinimalBorder,
                                focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                                unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant
                            ),
                            shape = RoundedCornerShape(10.dp),
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                            keyboardActions = KeyboardActions(onSearch = { keyboardController?.hide() }),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                        )
                    }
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
                                coroutineScope.launch { listState.animateScrollToItem(3) }
                            }
                        )
                    }

                    // Direct jump to any consonant's 21 combinations
                    consonants.forEachIndexed { idx, c ->
                        item {
                            QuickJumpChip(
                                label = "${c.char} (${c.soundNepali})",
                                isSelected = activeQuickJump == c.char,
                                onClick = {
                                    activeQuickJump = c.char
                                    coroutineScope.launch { listState.animateScrollToItem(5 + idx) }
                                }
                            )
                        }
                    }
                }
            }
        }

        // Search Results Mode
        if (searchQuery.trim().isNotEmpty()) {
            val query = searchQuery.trim().lowercase()
            val filteredCombinations = remember(query) {
                allCombinations.filter {
                    it.syllable.contains(query, ignoreCase = true) ||
                    it.englishPronunciation.lowercase().contains(query) ||
                    it.nepaliPronunciation.contains(query) ||
                    it.formation.contains(query)
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 14.dp, vertical = 10.dp)
            ) {
                Text(
                    text = "${filteredCombinations.size} results for \"$searchQuery\"",
                    fontSize = 13.sp,
                    color = MinimalTextSecondary,
                    modifier = Modifier.padding(bottom = 8.dp)
                )

                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(bottom = 32.dp)
                ) {
                    items(filteredCombinations) { item ->
                        SearchSyllableRow(
                            item = item,
                            onSpeak = { viewModel.speakKorean(it) }
                        )
                    }
                }
            }
        } else {
            // UNIFIED CONTINUOUS FLOW (No separate tabs to click back and forth!)
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 14.dp),
                contentPadding = PaddingValues(top = 12.dp, bottom = 48.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Item 0: Overview Header
                item(key = "overview_header") {
                    OverviewHeroCard()
                }

                // Item 1: 19 Korean Consonants Table (All 19 in one table)
                item(key = "consonants_section") {
                    ConsonantsUnifiedCard(
                        consonants = consonants,
                        onSpeak = { viewModel.speakKorean(it) }
                    )
                }

                // Item 2: 10 Basic Vowels Table
                item(key = "basic_vowels_section") {
                    BasicVowelsUnifiedCard(
                        basicVowels = basicVowels,
                        onSpeak = { viewModel.speakKorean(it) }
                    )
                }

                // Item 3: 11 Combined Vowels Table
                item(key = "combined_vowels_section") {
                    CombinedVowelsUnifiedCard(
                        combinedVowels = combinedVowels,
                        onSpeak = { viewModel.speakKorean(it) }
                    )
                }

                // Item 4: Combinations Section Intro Banner
                item(key = "combinations_intro") {
                    CombinationsIntroBanner()
                }

                // Items 5..23: Consonant + Vowel Combinations for each of the 19 consonants
                // Covers all 399 combinations without skipping any!
                consonants.forEachIndexed { index, c ->
                    item(key = "consonant_comb_${c.char}") {
                        ConsonantFullCombinationsBlock(
                            consonant = c,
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
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
        border = BorderStroke(1.dp, if (isSelected) MaterialTheme.colorScheme.primary else MinimalBorder),
        modifier = Modifier.clickable { onClick() }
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
// 1. OVERVIEW HERO
// ==========================================

@Composable
private fun OverviewHeroCard() {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceVariant,
        border = BorderStroke(1.dp, MinimalBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(
                text = "हङ्गुल (Hangul) - कोरियन वर्णमाला",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "कोरियन भाषामा जम्मा १९ वटा व्यञ्जन (Consonants) र २१ वटा स्वर (Vowels) हुन्छन्। यी दुवै मिलेर ३९९ वटा अक्षर संयोजन (Syllables) बन्दछन्। तल सबै वर्ण र संयोजनहरू क्रमैसँग पढ्न सक्नुहुन्छ।",
                fontSize = 12.5.sp,
                color = MinimalTextSecondary,
                lineHeight = 18.sp
            )
        }
    }
}

// ==========================================
// 2. CONSONANTS TABLE (All 19 in One Table)
// ==========================================

@Composable
private fun ConsonantsUnifiedCard(
    consonants: List<HangulConsonant>,
    onSpeak: (String) -> Unit
) {
    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MinimalBorder),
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
                    text = "१. Korean Consonants (१९ व्यञ्जन वर्णहरू)",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "१४ आधारभूत (Basic) + ५ मिश्रित/कडा (Double) व्यञ्जनहरू",
                    fontSize = 12.sp,
                    color = MinimalTextSecondary
                )
            }

            HorizontalDivider(color = MinimalBorder)

            // Table Columns
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Letter",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.width(60.dp)
                )
                Text(
                    text = "English",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    text = "Nepali",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    text = "Name",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.width(76.dp)
                )
            }

            HorizontalDivider(color = MinimalBorderSubtle)

            // Consonants Rows
            consonants.forEachIndexed { index, c ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onSpeak(c.char) }
                        .padding(horizontal = 12.dp, vertical = 9.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.width(60.dp)
                    ) {
                        Text(
                            text = c.char,
                            fontSize = 19.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Icon(
                            imageVector = Icons.Default.VolumeUp,
                            contentDescription = "Speak",
                            tint = MinimalTextMuted,
                            modifier = Modifier.size(13.dp)
                        )
                    }

                    Text(
                        text = c.soundEnglish,
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.weight(1f)
                    )

                    Text(
                        text = c.soundNepali,
                        fontSize = 13.5.sp,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.weight(1f)
                    )

                    Text(
                        text = "${c.char} (${c.nameKorean})",
                        fontSize = 11.5.sp,
                        color = MinimalTextSecondary,
                        modifier = Modifier.width(76.dp)
                    )
                }

                if (index < consonants.size - 1) {
                    HorizontalDivider(color = MinimalBorderSubtle)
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
        border = BorderStroke(1.dp, MinimalBorder),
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
                    text = "२ (क). Korean Basic Vowels (१० आधारभूत स्वरहरू)",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "ㅏ, ㅑ, ㅓ, ㅕ, ㅗ, ㅛ, ㅜ, ㅠ, ㅡ, ㅣ",
                    fontSize = 12.sp,
                    color = MinimalTextSecondary
                )
            }

            HorizontalDivider(color = MinimalBorder)

            // Column Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Vowel", fontSize = 12.sp, fontWeight = FontWeight.Bold, modifier = Modifier.width(60.dp))
                Text("English", fontSize = 12.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                Text("Nepali", fontSize = 12.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1.2f))
            }

            HorizontalDivider(color = MinimalBorderSubtle)

            basicVowels.forEachIndexed { index, v ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onSpeak(v.char) }
                        .padding(horizontal = 12.dp, vertical = 9.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.width(60.dp)
                    ) {
                        Text(
                            text = v.char,
                            fontSize = 19.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Icon(
                            imageVector = Icons.Default.VolumeUp,
                            contentDescription = "Speak",
                            tint = MinimalTextMuted,
                            modifier = Modifier.size(13.dp)
                        )
                    }

                    Text(
                        text = v.soundEnglish,
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.weight(1f)
                    )

                    Text(
                        text = v.soundNepali,
                        fontSize = 13.5.sp,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.weight(1.2f)
                    )
                }

                if (index < basicVowels.size - 1) {
                    HorizontalDivider(color = MinimalBorderSubtle)
                }
            }
        }
    }
}

// ==========================================
// 4. COMBINED VOWELS TABLE (11 Combined Vowels)
// ==========================================

@Composable
private fun CombinedVowelsUnifiedCard(
    combinedVowels: List<HangulVowel>,
    onSpeak: (String) -> Unit
) {
    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MinimalBorder),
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
                    text = "२ (ख). Korean Combined Vowels (११ मिश्रित स्वरहरू)",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "ㅐ, ㅒ, ㅔ, ㅖ, ㅘ, ㅙ, ㅚ, ㅝ, ㅞ, ㅟ, ㅢ",
                    fontSize = 12.sp,
                    color = MinimalTextSecondary
                )
            }

            HorizontalDivider(color = MinimalBorder)

            // Column Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Vowel", fontSize = 12.sp, fontWeight = FontWeight.Bold, modifier = Modifier.width(55.dp))
                Text("English", fontSize = 12.sp, fontWeight = FontWeight.Bold, modifier = Modifier.width(65.dp))
                Text("Nepali", fontSize = 12.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                Text("Formation", fontSize = 12.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1.1f))
            }

            HorizontalDivider(color = MinimalBorderSubtle)

            combinedVowels.forEachIndexed { index, v ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onSpeak(v.char) }
                        .padding(horizontal = 12.dp, vertical = 9.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.width(55.dp)
                    ) {
                        Text(
                            text = v.char,
                            fontSize = 19.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Icon(
                            imageVector = Icons.Default.VolumeUp,
                            contentDescription = "Speak",
                            tint = MinimalTextMuted,
                            modifier = Modifier.size(13.dp)
                        )
                    }

                    Text(
                        text = v.soundEnglish,
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.width(65.dp)
                    )

                    Text(
                        text = v.soundNepali,
                        fontSize = 13.5.sp,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.weight(1f)
                    )

                    Text(
                        text = v.formation,
                        fontSize = 11.5.sp,
                        color = MinimalTextSecondary,
                        modifier = Modifier.weight(1.1f)
                    )
                }

                if (index < combinedVowels.size - 1) {
                    HorizontalDivider(color = MinimalBorderSubtle)
                }
            }
        }
    }
}

// ==========================================
// 5. COMBINATIONS INTRO BANNER
// ==========================================

@Composable
private fun CombinationsIntroBanner() {
    Column(modifier = Modifier.padding(top = 8.dp)) {
        Text(
            text = "३. All 399 Combinations (व्यञ्जन + स्वरको संयोजन)",
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
        )
        Text(
            text = "प्रत्येक १९ वटा व्यञ्जनलाई पहिले १० आधारभूत स्वरहरूसँग (Table A) र त्यसपछि ११ मिश्रित स्वरहरूसँग (Table B) मिलाएर बनाइएको पूर्ण तालिका।",
            fontSize = 12.5.sp,
            color = MinimalTextSecondary,
            lineHeight = 17.sp
        )
    }
}

// ==========================================
// 6. SINGLE CONSONANT FULL COMBINATIONS BLOCK
// (Table A: 10 Basic + Table B: 11 Combined)
// ==========================================

@Composable
private fun ConsonantFullCombinationsBlock(
    consonant: HangulConsonant,
    onSpeak: (String) -> Unit
) {
    val (basicList, combinedList) = HangulAlphabetData.getCombinationsForConsonant(consonant.char)

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        // Consonant Title Card
        Surface(
            color = MaterialTheme.colorScheme.surfaceVariant,
            shape = RoundedCornerShape(10.dp),
            border = BorderStroke(1.dp, MinimalBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = consonant.char,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "${consonant.nameKorean} (${consonant.nameEnglish}) - नेपाली: ${consonant.soundNepali}",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Sound: ${consonant.soundEnglish} | ${if (consonant.isDouble) "Double Consonant (मिश्रित व्यञ्जन)" else "Basic Consonant (आधारभूत व्यञ्जन)"}",
                            fontSize = 11.5.sp,
                            color = MinimalTextSecondary
                        )
                    }
                }

                IconButton(
                    onClick = { onSpeak(consonant.char) },
                    modifier = Modifier.size(34.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.VolumeUp,
                        contentDescription = "Speak ${consonant.char}",
                        tint = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }

        // Table A: 10 Basic Vowels
        CombinationFourColumnTable(
            title = "Table A: 10 basic vowels (${consonant.char} + १० आधारभूत स्वर)",
            subtitle = "ㅏ, ㅑ, ㅓ, ㅕ, ㅗ, ㅛ, ㅜ, ㅠ, ㅡ, ㅣ",
            combinations = basicList,
            onSpeak = onSpeak
        )

        // Table B: 11 Combined Vowels
        CombinationFourColumnTable(
            title = "Table B: 11 combined vowels (${consonant.char} + ११ मिश्रित स्वर)",
            subtitle = "ㅐ, ㅒ, ㅔ, ㅖ, ㅘ, ㅙ, ㅚ, ㅝ, ㅞ, ㅟ, ㅢ",
            combinations = combinedList,
            onSpeak = onSpeak
        )
    }
}

// ==========================================
// 7. CLEAN FOUR-COLUMN COMBINATION TABLE
// ==========================================

@Composable
private fun CombinationFourColumnTable(
    title: String,
    subtitle: String,
    combinations: List<HangulSyllableCombination>,
    onSpeak: (String) -> Unit
) {
    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MinimalBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column {
            // Table Header Banner
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surfaceVariant)
                    .padding(horizontal = 12.dp, vertical = 9.dp)
            ) {
                Text(
                    text = title,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = subtitle,
                    fontSize = 11.sp,
                    color = MinimalTextSecondary
                )
            }

            HorizontalDivider(color = MinimalBorder)

            // Columns Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Korean",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.width(62.dp)
                )
                Text(
                    text = "English",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    text = "Nepali",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1.3f)
                )
                Text(
                    text = "Formation",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.width(72.dp)
                )
            }

            HorizontalDivider(color = MinimalBorderSubtle)

            // Rows
            combinations.forEachIndexed { index, item ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onSpeak(item.syllable) }
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // 1. Korean syllable
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.width(62.dp)
                    ) {
                        Text(
                            text = item.syllable,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Icon(
                            imageVector = Icons.Default.VolumeUp,
                            contentDescription = "Speak ${item.syllable}",
                            tint = MinimalTextMuted,
                            modifier = Modifier.size(13.dp)
                        )
                    }

                    // 2. English pronunciation
                    Text(
                        text = item.englishPronunciation,
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.weight(1f)
                    )

                    // 3. Nepali pronunciation
                    Text(
                        text = item.nepaliPronunciation,
                        fontSize = 13.5.sp,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.weight(1.3f)
                    )

                    // 4. Formation explanation
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        border = BorderStroke(1.dp, MinimalBorderSubtle),
                        modifier = Modifier.width(72.dp)
                    ) {
                        Text(
                            text = item.formation,
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Medium,
                            color = MinimalTextSecondary,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(horizontal = 4.dp, vertical = 3.dp)
                        )
                    }
                }

                if (index < combinations.size - 1) {
                    HorizontalDivider(color = MinimalBorderSubtle)
                }
            }
        }
    }
}

// ==========================================
// 8. SEARCH SYLLABLE ROW
// ==========================================

@Composable
private fun SearchSyllableRow(
    item: HangulSyllableCombination,
    onSpeak: (String) -> Unit
) {
    Card(
        shape = RoundedCornerShape(10.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MinimalBorder),
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onSpeak(item.syllable) }
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = item.syllable,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.width(14.dp))
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = item.englishPronunciation,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "•",
                            fontSize = 12.sp,
                            color = MinimalTextMuted
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = item.nepaliPronunciation,
                            fontSize = 14.5.sp,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    Text(
                        text = "Formation: ${item.formation} (${if (item.isCombinedVowel) "मिश्रित स्वर" else "आधारभूत स्वर"})",
                        fontSize = 12.sp,
                        color = MinimalTextSecondary
                    )
                }
            }

            IconButton(
                onClick = { onSpeak(item.syllable) },
                modifier = Modifier.size(32.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.VolumeUp,
                    contentDescription = "Speak",
                    tint = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}

// ==========================================
// 9. COPY TO CLIPBOARD HELPER
// ==========================================

private fun copyAllHangulGuideText(allCombinations: List<HangulSyllableCombination>): String {
    val sb = StringBuilder()
    sb.append("=== KOREAN CONSONANTS (१९ व्यञ्जन वर्णहरू) ===\n")
    for (c in HangulAlphabetData.CONSONANTS) {
        sb.append("${c.char} - ${c.soundEnglish} - ${c.soundNepali} (${c.nameKorean})\n")
    }

    sb.append("\n=== KOREAN BASIC VOWELS (१० आधारभूत स्वरहरू) ===\n")
    for (v in HangulAlphabetData.BASIC_VOWELS) {
        sb.append("${v.char} - ${v.soundEnglish} - ${v.soundNepali}\n")
    }

    sb.append("\n=== KOREAN COMBINED VOWELS (११ मिश्रित स्वरहरू) ===\n")
    for (v in HangulAlphabetData.COMBINED_VOWELS) {
        sb.append("${v.char} - ${v.soundEnglish} - ${v.soundNepali} (${v.formation})\n")
    }

    sb.append("\n=== ALL 399 COMBINATIONS (व्यञ्जन र स्वरको संयोजन) ===\n")
    sb.append("Korean | English | Nepali | Formation\n")
    for (item in allCombinations) {
        sb.append("${item.syllable} | ${item.englishPronunciation} | ${item.nepaliPronunciation} | ${item.formation}\n")
    }

    return sb.toString().trimEnd()
}
