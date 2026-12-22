package com.example.ui.screens

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import android.widget.Toast
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.UniversalSavedItem
import com.example.model.MultiMeaningWord
import com.example.ui.GrammarViewModel
import com.example.ui.components.GlobalSearchBarTrigger
import com.example.ui.components.LongPressSaveTip
import com.example.ui.components.SavedBookmarkIconButton
import com.example.ui.components.quickSaveClickable
import com.example.ui.components.rememberQuickSaveHandler
import com.example.ui.components.rememberPersistentLazyListState
import com.example.ui.theme.MinimalBorderSubtle
import com.example.ui.theme.MinimalTextSecondary

@Composable
fun MultiMeaningsScreen(
    viewModel: GrammarViewModel,
    onNavigateToSearch: () -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler { onBackClick() }

    androidx.compose.runtime.LaunchedEffect(Unit) { viewModel.ensureMultiMeaningsLoaded() }

    val allMulti by viewModel.multiMeaningsList.collectAsStateWithLifecycle()
    val listState = rememberPersistentLazyListState(
        key = "multi_meanings_list",
        isReady = allMulti.isNotEmpty(),
        itemCount = allMulti.size + 1
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .navigationBarsPadding()
    ) {
        // Top Bar
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = MaterialTheme.colorScheme.surface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(start = 12.dp, end = 12.dp, top = 16.dp, bottom = 10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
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
                                .testTag("multi_meanings_back_btn")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Back",
                                tint = MaterialTheme.colorScheme.onSurface
                            )
                        }

                        Spacer(modifier = Modifier.width(4.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "다의어 (Multiple Meanings)",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "एउटै शब्दका बहुअर्थहरू • ${allMulti.size} words",
                                fontSize = 12.sp,
                                color = MinimalTextSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        val context = LocalContext.current
                        val clipboardManager = LocalClipboardManager.current
                        IconButton(
                            onClick = {
                                if (allMulti.isNotEmpty()) {
                                    val text = allMulti.joinToString("\n\n") { item ->
                                        "${item.word}:\n" + item.meanings.mapIndexed { idx, m ->
                                            "${idx + 1}. English: ${m.english}, Nepali: ${m.nepali}"
                                        }.joinToString("\n")
                                    }
                                    clipboardManager.setText(AnnotatedString(text))
                                    Toast.makeText(context, "Copied ${allMulti.size} multiple meanings!", Toast.LENGTH_SHORT).show()
                                }
                            },
                            modifier = Modifier.size(48.dp).testTag("multi_meanings_copy_btn")
                        ) {
                            Icon(
                                imageVector = Icons.Default.ContentCopy,
                                contentDescription = "Copy all multiple meanings",
                                tint = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.size(20.dp)
                            )
                        }

                        IconButton(
                            onClick = onNavigateToSearch,
                            modifier = Modifier.size(48.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Search,
                                contentDescription = "Search",
                                tint = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Single Search Trigger -> Navigate to Deep Search Page
                GlobalSearchBarTrigger(
                    onClick = onNavigateToSearch,
                    placeholder = "Search multi-meanings & everything...",
                    testTag = "multi_meanings_search_trigger"
                )
            }
        }

        HorizontalDivider(color = MinimalBorderSubtle, thickness = 1.dp)

        LongPressSaveTip(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 2.dp)
        )

        if (allMulti.isEmpty()) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(32.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Loading multiple meanings...",
                    fontSize = 14.sp,
                    color = MinimalTextSecondary
                )
            }
        } else {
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
                        .padding(horizontal = 16.dp),
                    contentPadding = PaddingValues(top = 10.dp, bottom = 24.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    item(key = "multi_meanings_intro") {
                        SectionIntroCard(
                            spec = SectionIntroSpec(
                                summaryNepali = "एउटै कोरियाली शब्दको हिज्जे र उच्चारण उस्तै भए पनि वाक्यको प्रसंग (Context) अनुसार फरक-फरक अर्थ लाग्छ — यसलाई Multiple Meanings (다의어 — बहुअर्थी शब्द) भनिन्छ। परीक्षामा र कुराकानीमा गलत अर्थ नबुझ्न एउटै शब्दका सबै मुख्य प्रयोग उदाहरणसहित यहाँ हेर्न सकिन्छ।",
                                examples = listOf(
                                    SectionIntroExample("손", "हात (Hand) · काम गर्ने मान्छे (일손) · सहायता।"),
                                    SectionIntroExample("타다", "गाडी चढ्नु (Ride) · तलब/पैसा पाउनु · घामले डढ्नु · चिया घोल्नु।"),
                                    SectionIntroExample("쓰다", "लेख्नु (Write) · टोपी/चस्मा लगाउनु · पैसा खर्च गर्नु · तीतो हुनु।"),
                                    SectionIntroExample("눈", "आँखा (Eye) · हिउँ (Snow) — वाक्य हेरेर अर्थ छुट्टिन्छ।")
                                ),
                                testTag = "multi_meanings_intro_card"
                            )
                        )
                    }

                    items(allMulti, key = { it.word }) { item ->
                        MultiMeaningCardItem(
                            item = item,
                            onSpeak = { viewModel.speakKorean(it) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MultiMeaningCardItem(
    item: MultiMeaningWord,
    onSpeak: (String) -> Unit
) {
    val onQuickSave = rememberQuickSaveHandler()
    val savedItem = UniversalSavedItem(
        id = "multi:${item.word}",
        sourceLabel = "Multiple Meanings",
        primaryKo = item.word,
        meaningEn = item.meanings.mapNotNull { it.english.takeIf { s -> s.isNotBlank() } }.joinToString(" / "),
        meaningNe = item.meanings.joinToString(" / ") { it.nepali },
        speakText = item.word
    )
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .quickSaveClickable(
                onClick = { onSpeak(item.word) },
                onLongClick = { onQuickSave(savedItem) }
            ),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MinimalBorderSubtle),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            // Word header with audio
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Text(
                    text = item.word,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f)
                )

                Row(verticalAlignment = Alignment.CenterVertically) {
                    SavedBookmarkIconButton(
                        item = savedItem,
                        testTag = "multi_bookmark_${item.word}"
                    )
                    IconButton(
                        onClick = { onSpeak(item.word) },
                        modifier = Modifier.size(48.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Mic,
                            contentDescription = "Pronounce",
                            tint = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
            HorizontalDivider(color = MinimalBorderSubtle, thickness = 0.5.dp)
            Spacer(modifier = Modifier.height(8.dp))

            // Sub meanings
            item.meanings.forEachIndexed { index, sub ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Box(
                        modifier = Modifier
                            .padding(top = 2.dp)
                            .size(20.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "${index + 1}",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Spacer(modifier = Modifier.width(10.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = sub.nepali,
                            fontSize = 13.5.sp,
                            lineHeight = 19.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        if (sub.english.isNotEmpty()) {
                            Text(
                                text = sub.english,
                                fontSize = 11.5.sp,
                                lineHeight = 16.sp,
                                color = MinimalTextSecondary
                            )
                        }
                    }
                }
            }
        }
    }
}
