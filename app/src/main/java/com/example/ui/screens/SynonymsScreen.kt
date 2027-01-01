package com.example.ui.screens

import androidx.activity.compose.BackHandler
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
import androidx.compose.material3.minimumInteractiveComponentSize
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
import com.example.model.SynonymGroup
import com.example.ui.GrammarViewModel
import com.example.ui.components.GlobalSearchBarTrigger
import com.example.ui.components.SavedBookmarkIconButton
import com.example.ui.components.depthScrollEffect
import com.example.ui.components.quickSaveClickable
import com.example.ui.components.rememberQuickSaveHandler
import com.example.ui.components.rememberPersistentLazyListState
import com.example.ui.components.subtleScrollSpring
import com.example.ui.theme.MinimalBorderSubtle
import com.example.ui.theme.MinimalTextSecondary

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SynonymsScreen(
    viewModel: GrammarViewModel,
    onNavigateToSearch: () -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler { onBackClick() }

    androidx.compose.runtime.LaunchedEffect(Unit) { viewModel.ensureSynonymsLoaded() }

    val allSynonyms by viewModel.synonymsList.collectAsStateWithLifecycle()
    val listState = rememberPersistentLazyListState(
        key = "synonyms_list",
        isReady = allSynonyms.isNotEmpty(),
        itemCount = allSynonyms.size + 1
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
                                .testTag("synonyms_back_btn")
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
                                text = "비슷한말",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "समानार्थक शब्दहरू • ${allSynonyms.size}",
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
                                if (allSynonyms.isNotEmpty()) {
                                    val text = allSynonyms.joinToString("\n\n") { item ->
                                        "${item.nepali} (${item.english}):\n" + item.synonyms.joinToString(", ")
                                    }
                                    clipboardManager.setText(AnnotatedString(text))
                                    Toast.makeText(context, "Copied ${allSynonyms.size} synonym groups!", Toast.LENGTH_SHORT).show()
                                }
                            },
                            modifier = Modifier.size(48.dp).testTag("synonyms_copy_btn")
                        ) {
                            Icon(
                                imageVector = Icons.Default.ContentCopy,
                                contentDescription = "Copy all synonyms",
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
                    placeholder = "Search synonyms & everything...",
                    testTag = "synonyms_search_trigger"
                )
            }
        }

        HorizontalDivider(color = MinimalBorderSubtle, thickness = 1.dp)

        if (allSynonyms.isEmpty()) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(32.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Loading synonyms...",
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
                    item(key = "synonyms_intro") {
                        SectionIntroCard(
                            spec = SectionIntroSpec(
                                summaryNepali = "अलग-अलग शब्द भए पनि उस्तै वा मिल्दोजुल्दो अर्थ दिने शब्दहरूलाई Synonyms (비슷한말 — समानार्थी शब्द) भनिन्छ। EPS-TOPIK परीक्षामा 'यही अर्थ दिने अर्को शब्द कुन हो?' भन्ने प्रश्न हल गर्न र एउटै वाक्यलाई फरक शब्दमा भन्न यो भाग एकदमै उपयोगी हुन्छ।",
                                examples = listOf(
                                    SectionIntroExample("시작하다 ≈ 출발하다", "सुरु गर्नु / प्रस्थान गर्नु (To start / depart)।"),
                                    SectionIntroExample("조용하다 ≈ 고요하다", "शान्त हुनु (To be quiet / calm)।"),
                                    SectionIntroExample("가게 ≈ 상점", "पसल (Shop / Store — बोलचाल र औपचारिक रूप)।"),
                                    SectionIntroExample("고치다 ≈ 수리하다", "मर्मत गर्नु / सुधार्नु (To fix / repair)।")
                                ),
                                testTag = "synonyms_intro_card"
                            )
                        )
                    }

                    items(allSynonyms, key = { it.id }) { group ->
                        SynonymCardItem(
                            group = group,
                            onSpeak = { viewModel.speakKorean(it) },
                            modifier = Modifier
                                .depthScrollEffect(listState, group.id)
                                .subtleScrollSpring(key = "syn_${group.id}")
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SynonymCardItem(
    group: SynonymGroup,
    onSpeak: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val onQuickSave = rememberQuickSaveHandler()
    val groupSaved = UniversalSavedItem(
        id = "synonym:${group.id}",
        sourceLabel = "Synonym Group",
        primaryKo = group.synonyms.joinToString(" · "),
        meaningEn = group.english,
        meaningNe = group.nepali,
        speakText = group.synonyms.firstOrNull().orEmpty()
    )
    Card(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .quickSaveClickable(onClick = {}, onLongClick = { onQuickSave(groupSaved) }),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MinimalBorderSubtle),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            // Meaning Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = group.nepali,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    if (group.english.isNotEmpty()) {
                        Text(
                            text = group.english,
                            fontSize = 12.sp,
                            color = MinimalTextSecondary
                        )
                    }
                }
                SavedBookmarkIconButton(
                    item = groupSaved,
                    testTag = "synonym_bookmark_${group.id}"
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Synonym chips in flow row
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                group.synonyms.forEach { word ->
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                        border = BorderStroke(1.dp, MinimalBorderSubtle),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(8.dp))
                            .quickSaveClickable(
                                onClick = { onSpeak(word) },
                                onLongClick = {
                                    onQuickSave(
                                        UniversalSavedItem(
                                            id = "synonym_word:${group.id}:$word",
                                            sourceLabel = "Synonym",
                                            primaryKo = word,
                                            meaningEn = group.english,
                                            meaningNe = group.nepali,
                                            extraNote = "Synonyms: ${group.synonyms.joinToString(", ")}",
                                            speakText = word
                                        )
                                    )
                                }
                            )
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = word,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Icon(
                                imageVector = Icons.Default.Mic,
                                contentDescription = "Pronounce",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(15.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}
