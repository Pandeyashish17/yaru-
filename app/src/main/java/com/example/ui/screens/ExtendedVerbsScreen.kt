package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.StudyProgressStore
import com.example.data.UniversalSavedItem
import com.example.model.ExtendedVerb
import com.example.ui.GrammarViewModel
import com.example.ui.components.GlobalSearchBarTrigger
import com.example.ui.components.SavedBookmarkIconButton
import com.example.ui.components.depthScrollEffect
import com.example.ui.components.pressScale
import com.example.ui.components.quickSaveClickable
import com.example.ui.components.rememberQuickSaveHandler
import com.example.ui.components.rememberPersistentLazyListState
import com.example.ui.components.subtleScrollSpring
import com.example.ui.theme.MinimalBorderSubtle
import com.example.ui.theme.MinimalTextSecondary

@Composable
fun ExtendedVerbsScreen(
    viewModel: GrammarViewModel,
    onNavigateToSearch: () -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler { onBackClick() }

    androidx.compose.runtime.LaunchedEffect(Unit) { viewModel.ensureVerbsLoaded() }

    val context = LocalContext.current
    val allVerbs by viewModel.verbsList.collectAsStateWithLifecycle()
    var selectedConsonant by remember {
        mutableStateOf(StudyProgressStore.getString(context, "extended_verbs_consonant", "ALL"))
    }

    // Distinct initial consonants sorted in Korean alphabetical order (ㄱ, ㄴ, ㄷ ...)
    val chosungOrder = listOf("ㄱ", "ㄲ", "ㄴ", "ㄷ", "ㄸ", "ㄹ", "ㅁ", "ㅂ", "ㅃ", "ㅅ", "ㅆ", "ㅇ", "ㅈ", "ㅉ", "ㅊ", "ㅋ", "ㅌ", "ㅍ", "ㅎ")
    val availableConsonants = remember(allVerbs) {
        val present = allVerbs.map { it.initialConsonant }.distinct()
        listOf("ALL") + chosungOrder.filter { present.contains(it) }
    }

    // Filter verbs by selected consonant with memoization
    val filteredVerbs = remember(allVerbs, selectedConsonant) {
        if (selectedConsonant == "ALL") {
            allVerbs
        } else {
            allVerbs.filter { it.initialConsonant == selectedConsonant }
        }
    }
    val listState = rememberPersistentLazyListState(
        key = "extended_verbs_list_$selectedConsonant",
        isReady = filteredVerbs.isNotEmpty(),
        itemCount = filteredVerbs.size + 1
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
                                .testTag("verbs_back_btn")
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
                                text = "동사 · 형용사",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "क्रिया र विशेषण संकलन • ${filteredVerbs.size}",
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
                        val clipboardManager = LocalClipboardManager.current
                        IconButton(
                            onClick = {
                                if (filteredVerbs.isNotEmpty()) {
                                    val text = filteredVerbs.joinToString("\n") { item ->
                                        "${item.korean} - English: ${item.english}, Nepali: ${item.nepali}"
                                    }
                                    clipboardManager.setText(AnnotatedString(text))
                                    Toast.makeText(context, "Copied ${filteredVerbs.size} verbs!", Toast.LENGTH_SHORT).show()
                                }
                            },
                            modifier = Modifier.size(48.dp).testTag("verbs_copy_btn")
                        ) {
                            Icon(
                                imageVector = Icons.Default.ContentCopy,
                                contentDescription = "Copy all verbs",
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
                    placeholder = "Search verbs, grammar & vocabulary...",
                    testTag = "verbs_search_trigger"
                )
            }
        }

        HorizontalDivider(color = MinimalBorderSubtle, thickness = 1.dp)

        // Alphabetical Tab Picker (ㄱ, ㄴ, ㄷ, ㄹ, ㅁ, ㅂ, ㅅ, ㅇ, ㅈ...)
        LazyRow(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp),
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            items(availableConsonants) { consonant ->
                val isSelected = selectedConsonant == consonant
                val count = if (consonant == "ALL") allVerbs.size else allVerbs.count { it.initialConsonant == consonant }
                val chipInteraction = remember { MutableInteractionSource() }

                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                    border = BorderStroke(1.dp, if (isSelected) MaterialTheme.colorScheme.primary else MinimalBorderSubtle),
                    modifier = Modifier
                        .pressScale(chipInteraction, pressedScale = 0.93f)
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(16.dp))
                        .clickable(
                            interactionSource = chipInteraction,
                            indication = LocalIndication.current
                        ) {
                            selectedConsonant = consonant
                            StudyProgressStore.putString(context, "extended_verbs_consonant", consonant)
                        }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (consonant == "ALL") "All (सबै)" else "$consonant",
                            fontSize = 13.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                            color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "($count)",
                            fontSize = 11.sp,
                            color = if (isSelected) MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.8f) else MinimalTextSecondary
                        )
                    }
                }
            }
        }

        HorizontalDivider(color = MinimalBorderSubtle, thickness = 1.dp)

        if (filteredVerbs.isEmpty()) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(32.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Loading verbs...",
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
                    contentPadding = PaddingValues(top = 8.dp, bottom = 24.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    item(key = "extended_verbs_intro") {
                        SectionIntroCard(
                            spec = SectionIntroSpec(
                                summaryNepali = "काम/गतिविधि बुझाउने शब्दलाई क्रिया (Verbs — जस्तै 가다, 먹다) र अवस्था/गुण बुझाउने शब्दलाई विशेषण (Adjectives — जस्तै 크다, 예쁘다) भनिन्छ। कोरियालीमा दुवैको मूल रूप '-다' मा टुङ्गिन्छ। माथि ㄱ देखि ㅎ सम्मका अक्षर छानेर शब्द छिटो खोज्न र उच्चारण सुन्न सक्नुहुन्छ।",
                                examples = listOf(
                                    SectionIntroExample("가다 / 오다 (Verb)", "जानु / आउनु (गति वा काम बुझाउने क्रिया)।"),
                                    SectionIntroExample("먹다 / 마시다 (Verb)", "खानु / पिउनु (दैनिक क्रिया)।"),
                                    SectionIntroExample("크다 / 작다 (Adjective)", "ठूलो हुनु / सानो हुनु (आकार वा गुण बुझाउने)।"),
                                    SectionIntroExample("예쁘다 / 좋다 (Adjective)", "सुन्दर हुनु / राम्रो हुनु (अवस्था वा भावना बुझाउने)।")
                                ),
                                testTag = "extended_verbs_intro_card"
                            )
                        )
                    }

                    items(filteredVerbs, key = { it.korean + it.english }) { verb ->
                        VerbCardItem(
                            verb = verb,
                            onSpeak = { viewModel.speakKorean(it) },
                            modifier = Modifier
                                .depthScrollEffect(listState, verb.korean + verb.english)
                                .subtleScrollSpring(key = "verb_${verb.korean}_${verb.english}")
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun VerbCardItem(
    verb: ExtendedVerb,
    onSpeak: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val onQuickSave = rememberQuickSaveHandler()
    Card(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .quickSaveClickable(
                onClick = { onSpeak(verb.korean) },
                onLongClick = {
                    onQuickSave(
                        UniversalSavedItem(
                            id = "verb:${verb.korean}:${verb.english}",
                            sourceLabel = "Verb (${verb.initialConsonant})",
                            primaryKo = verb.korean,
                            meaningEn = verb.english,
                            meaningNe = verb.nepali,
                            speakText = verb.korean
                        )
                    )
                }
            ),
        shape = RoundedCornerShape(10.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MinimalBorderSubtle),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = verb.korean,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = verb.nepali,
                    fontSize = 13.5.sp,
                    lineHeight = 19.sp,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (verb.english.isNotEmpty()) {
                    Text(
                        text = verb.english,
                        fontSize = 11.5.sp,
                        lineHeight = 16.sp,
                        color = MinimalTextSecondary
                    )
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                SavedBookmarkIconButton(
                    item = UniversalSavedItem(
                        id = "verb:${verb.korean}:${verb.english}",
                        sourceLabel = "Verb (${verb.initialConsonant})",
                        primaryKo = verb.korean,
                        meaningEn = verb.english,
                        meaningNe = verb.nepali,
                        speakText = verb.korean
                    ),
                    testTag = "verb_bookmark_${verb.korean}"
                )
                IconButton(
                    onClick = { onSpeak(verb.korean) },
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
    }
}
