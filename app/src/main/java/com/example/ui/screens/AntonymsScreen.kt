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
import androidx.compose.material.icons.automirrored.filled.CompareArrows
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.UniversalSavedItem
import com.example.model.AntonymPair
import com.example.ui.GrammarViewModel
import com.example.ui.components.GlobalSearchBarTrigger
import com.example.ui.components.LongPressSaveTip
import com.example.ui.components.depthScrollEffect
import com.example.ui.components.quickSaveClickable
import com.example.ui.components.rememberQuickSaveHandler
import com.example.ui.components.rememberPersistentLazyListState
import com.example.ui.components.subtleScrollSpring
import com.example.ui.theme.MinimalBorderSubtle
import com.example.ui.theme.MinimalTextSecondary

@Composable
fun AntonymsScreen(
    viewModel: GrammarViewModel,
    onNavigateToSearch: () -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler { onBackClick() }

    androidx.compose.runtime.LaunchedEffect(Unit) { viewModel.ensureAntonymsLoaded() }

    val allAntonyms by viewModel.antonymsList.collectAsStateWithLifecycle()
    val listState = rememberPersistentLazyListState(
        key = "antonyms_list",
        isReady = allAntonyms.isNotEmpty(),
        itemCount = allAntonyms.size + 1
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
                                .testTag("antonyms_back_btn")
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
                                text = "반대말",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "विपरीतार्थक शब्दहरू • ${allAntonyms.size}",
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
                                if (allAntonyms.isNotEmpty()) {
                                    val text = allAntonyms.joinToString("\n\n") { item ->
                                        "${item.firstWord} (${item.firstEnglish} / ${item.firstNepali}) ↔ ${item.secondWord} (${item.secondEnglish} / ${item.secondNepali})"
                                    }
                                    clipboardManager.setText(AnnotatedString(text))
                                    Toast.makeText(context, "Copied ${allAntonyms.size} antonym pairs!", Toast.LENGTH_SHORT).show()
                                }
                            },
                            modifier = Modifier.size(48.dp).testTag("antonyms_copy_btn")
                        ) {
                            Icon(
                                imageVector = Icons.Default.ContentCopy,
                                contentDescription = "Copy all antonyms",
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
                    placeholder = "Search antonyms & everything...",
                    testTag = "antonyms_search_trigger"
                )
            }
        }

        HorizontalDivider(color = MinimalBorderSubtle, thickness = 1.dp)

        LongPressSaveTip(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 2.dp)
        )

        if (allAntonyms.isEmpty()) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(32.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Loading antonyms...",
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
                    item(key = "antonyms_intro") {
                        SectionIntroCard(
                            spec = SectionIntroSpec(
                                summaryNepali = "एक-अर्काको ठीक उल्टो अर्थ दिने शब्दजोडीलाई Antonyms (반대말 — विपरीतार्थी शब्द) भनिन्छ। एउटा शब्द पढ्दा त्यसको उल्टो शब्द पनि सँगै याद गर्नाले शब्दभण्डार (Vocabulary) दोब्बर छिटो बढ्छ र EPS-TOPIK परीक्षामा उल्टो अर्थ सोध्ने प्रश्न हल गर्न धेरै सजिलो हुन्छ। कुनै शब्दमा थिचेर कोरियाली उच्चारण सुन्न सकिन्छ।",
                                examples = listOf(
                                    SectionIntroExample("크다 ↔ 작다", "ठूलो हुनु ↔ सानो हुनु (Big ↔ Small)।"),
                                    SectionIntroExample("덥다 ↔ 춥다", "गर्मी हुनु ↔ जाडो हुनु (Hot ↔ Cold)।"),
                                    SectionIntroExample("열다 ↔ 닫다", "खोल्नु (ढोका/झ्याल) ↔ बन्द गर्नु (Open ↔ Close)।"),
                                    SectionIntroExample("빠르다 ↔ 느리다", "छिटो हुनु ↔ ढिलो हुनु (Fast ↔ Slow)।")
                                ),
                                testTag = "antonyms_intro_card"
                            )
                        )
                    }

                    items(allAntonyms, key = { it.id }) { pair ->
                        AntonymCardItem(
                            pair = pair,
                            onSpeak = { viewModel.speakKorean(it) },
                            modifier = Modifier
                                .depthScrollEffect(listState, pair.id)
                                .subtleScrollSpring(key = "ant_${pair.id}")
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AntonymCardItem(
    pair: AntonymPair,
    onSpeak: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val onQuickSave = rememberQuickSaveHandler()
    val pairSaved = UniversalSavedItem(
        id = "antonym:${pair.id}",
        sourceLabel = "Antonym Pair",
        primaryKo = "${pair.firstWord} ↔ ${pair.secondWord}",
        meaningEn = "${pair.firstEnglish} ↔ ${pair.secondEnglish}".trim(' ', '↔'),
        meaningNe = "${pair.firstNepali} ↔ ${pair.secondNepali}",
        speakText = "${pair.firstWord}, ${pair.secondWord}"
    )
    Card(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .quickSaveClickable(onClick = {}, onLongClick = { onQuickSave(pairSaved) }),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MinimalBorderSubtle),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top
            ) {
                // First Word
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(8.dp))
                        .quickSaveClickable(
                            onClick = { onSpeak(pair.firstWord) },
                            onLongClick = {
                                onQuickSave(
                                    UniversalSavedItem(
                                        id = "antonym_w1:${pair.id}",
                                        sourceLabel = "Antonym (↔ ${pair.secondWord})",
                                        primaryKo = pair.firstWord,
                                        meaningEn = pair.firstEnglish,
                                        meaningNe = pair.firstNepali,
                                        extraNote = "Opposite: ${pair.secondWord} (${pair.secondNepali})",
                                        speakText = pair.firstWord
                                    )
                                )
                            }
                        )
                        .padding(4.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = pair.firstWord,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Icon(
                            imageVector = Icons.Default.Mic,
                            contentDescription = "Pronounce",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(15.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = pair.firstNepali,
                        fontSize = 12.5.sp,
                        lineHeight = 17.sp,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    if (pair.firstEnglish.isNotEmpty()) {
                        Text(
                            text = pair.firstEnglish,
                            fontSize = 11.5.sp,
                            lineHeight = 16.sp,
                            color = MinimalTextSecondary
                        )
                    }
                }

                // Middle VS / Contrast indicator
                Box(
                    modifier = Modifier
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                        .size(32.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.CompareArrows,
                        contentDescription = "opposite",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(16.dp)
                    )
                }

                // Second Word
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(8.dp))
                        .quickSaveClickable(
                            onClick = { onSpeak(pair.secondWord) },
                            onLongClick = {
                                onQuickSave(
                                    UniversalSavedItem(
                                        id = "antonym_w2:${pair.id}",
                                        sourceLabel = "Antonym (↔ ${pair.firstWord})",
                                        primaryKo = pair.secondWord,
                                        meaningEn = pair.secondEnglish,
                                        meaningNe = pair.secondNepali,
                                        extraNote = "Opposite: ${pair.firstWord} (${pair.firstNepali})",
                                        speakText = pair.secondWord
                                    )
                                )
                            }
                        )
                        .padding(4.dp),
                    horizontalAlignment = Alignment.End
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Mic,
                            contentDescription = "Pronounce",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = pair.secondWord,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                            textAlign = TextAlign.End,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                    }
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = pair.secondNepali,
                        fontSize = 12.5.sp,
                        lineHeight = 17.sp,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.End
                    )
                    if (pair.secondEnglish.isNotEmpty()) {
                        Text(
                            text = pair.secondEnglish,
                            fontSize = 11.5.sp,
                            lineHeight = 16.sp,
                            color = MinimalTextSecondary,
                            textAlign = TextAlign.End
                        )
                    }
                }
            }
        }
    }
}
