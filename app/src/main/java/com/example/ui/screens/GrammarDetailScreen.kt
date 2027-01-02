package com.example.ui.screens

import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.GrammarViewModel
import com.example.ui.components.ExampleSentenceCard
import com.example.ui.components.GrammarMarkdownView
import com.example.ui.components.InteractiveChipGroup
import com.example.ui.components.PersonalNoteSection
import com.example.ui.components.depthScrollEffect
import com.example.ui.components.rememberPersistentLazyListState
import com.example.ui.theme.MinimalBorderSubtle
import com.example.ui.theme.MinimalTextSecondary

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GrammarDetailScreen(
    viewModel: GrammarViewModel,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    LaunchedEffect(Unit) { viewModel.ensureGrammarLoaded() }
    val currentItemState by viewModel.selectedDetailItem.collectAsStateWithLifecycle()
    val item = currentItemState ?: return

    val context = LocalContext.current
    val listState = rememberPersistentLazyListState(
        key = "grammar_detail_${item.id}",
        isReady = true
    )

    val handleBack = {
        if (!viewModel.navigateBackInDetailHistory()) {
            onBackClick()
        }
    }
    BackHandler { handleBack() }

    androidx.compose.runtime.LaunchedEffect(item.id) {
        com.example.data.StudyProgressStore.saveLastVisitedSection(context, "grammar_detail", item.id)
    }

    val onChipClicked: (String) -> Unit = { chipText ->
        val opened = viewModel.openLinkedGrammar(chipText, item)
        if (!opened) {
            Toast.makeText(context, "'$chipText' को छुट्टै व्याकरण पृष्ठ उपलब्ध छैन", Toast.LENGTH_SHORT).show()
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = item.koreanWord,
                        fontWeight = FontWeight.Bold,
                        fontSize = 17.sp,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                },
                navigationIcon = {
                    IconButton(
                        onClick = handleBack,
                        modifier = Modifier.size(48.dp)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = MaterialTheme.colorScheme.onSurface
                        )
                    }
                },
                actions = {
                    IconButton(
                        onClick = {
                            val cleanKo = item.koreanWord
                                .replace(GRAMMAR_POS_PREFIX_REGEX, "")
                                .trim()
                            viewModel.speakKorean(cleanKo.ifBlank { item.koreanWord })
                        },
                        modifier = Modifier.size(48.dp)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                            contentDescription = "Pronounce",
                            tint = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.size(21.dp)
                        )
                    }
                    IconButton(
                        onClick = { viewModel.toggleBookmark(item) },
                        modifier = Modifier.size(48.dp)
                    ) {
                        Icon(
                            imageVector = if (item.isBookmarked) Icons.Filled.Star else Icons.Outlined.StarBorder,
                            contentDescription = "Bookmark",
                            tint = if (item.isBookmarked) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            }
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        }
    ) { innerPadding ->
        Box(
            modifier = modifier
                .fillMaxSize()
                .padding(innerPadding)
                .navigationBarsPadding()
                .background(MaterialTheme.colorScheme.background),
            contentAlignment = Alignment.TopCenter
        ) {
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 780.dp),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp)
            ) {
                // Clean open Header block
                item(key = "header_${item.id}") {
                    Column(modifier = Modifier.fillMaxWidth().depthScrollEffect(listState, "header_${item.id}")) {
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = item.koreanWord,
                                fontWeight = FontWeight.Bold,
                                fontSize = 28.sp,
                                lineHeight = 36.sp,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                            if (item.primaryNepaliMeaning.isNotBlank()) {
                                Text(
                                    text = item.primaryNepaliMeaning,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 18.sp,
                                    lineHeight = 26.sp,
                                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.92f)
                                )
                            }
                            if (item.primaryEnglishMeaning.isNotBlank()) {
                                Text(
                                    text = item.primaryEnglishMeaning,
                                    fontSize = 13.5.sp,
                                    lineHeight = 19.sp,
                                    color = MinimalTextSecondary
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(18.dp))
                        HorizontalDivider(color = MinimalBorderSubtle, thickness = 1.dp)
                    }
                }

                // Rendered Markdown: Nepali Definition & Rule Guide
                if (item.primaryNepaliDefinition.isNotBlank()) {
                    item(key = "primary_def_${item.id}") {
                        Column(modifier = Modifier.fillMaxWidth().depthScrollEffect(listState, "primary_def_${item.id}")) {
                            Spacer(modifier = Modifier.height(18.dp))
                            GrammarMarkdownView(
                                markdown = item.primaryNepaliDefinition,
                                onSpeakKorean = { text -> viewModel.speakKorean(text) }
                            )
                        }
                    }
                }

                // Rendered Markdown: Full Detailed Explanation
                if (item.explanation.isNotBlank() && item.explanation != item.primaryNepaliDefinition) {
                    item(key = "explanation_${item.id}") {
                        Column(modifier = Modifier.fillMaxWidth().depthScrollEffect(listState, "explanation_${item.id}")) {
                            Spacer(modifier = Modifier.height(18.dp))
                            HorizontalDivider(color = MinimalBorderSubtle, thickness = 1.dp)
                            Spacer(modifier = Modifier.height(18.dp))
                            GrammarMarkdownView(
                                markdown = item.explanation,
                                onSpeakKorean = { text -> viewModel.speakKorean(text) }
                            )
                        }
                    }
                }

                // Additional Meanings (if item has multiple distinct meanings)
                if (item.meanings.size > 1) {
                    item(key = "extra_meanings_hdr_${item.id}") {
                        Spacer(modifier = Modifier.height(18.dp))
                        HorizontalDivider(color = MinimalBorderSubtle, thickness = 1.dp)
                        Spacer(modifier = Modifier.height(18.dp))
                        Text(
                            text = "अन्य अर्थहरू (More Meanings)",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                    }
                    itemsIndexed(
                        items = item.meanings.drop(1),
                        key = { idx, _ -> "extra_meaning_${item.id}_$idx" }
                    ) { idx, extra ->
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .depthScrollEffect(listState, "extra_meaning_${item.id}_$idx")
                                .padding(top = 14.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = "${idx + 2}. ${extra.nepaliMeaning.ifBlank { extra.englishMeaning }}",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                            if (extra.englishMeaning.isNotBlank() && extra.nepaliMeaning.isNotBlank()) {
                                Text(
                                    text = "(${extra.englishMeaning})",
                                    fontSize = 13.sp,
                                    color = MinimalTextSecondary
                                )
                            }
                            if (extra.nepaliDefinition.isNotBlank()) {
                                GrammarMarkdownView(
                                    markdown = extra.nepaliDefinition,
                                    onSpeakKorean = { text -> viewModel.speakKorean(text) }
                                )
                            }
                        }
                    }
                }

                // Synonyms / Antonyms / Related Chips
                if (item.synonyms.isNotEmpty() || item.antonyms.isNotEmpty() || item.allRelatedWords.isNotEmpty()) {
                    item(key = "related_${item.id}") {
                        Column(modifier = Modifier.fillMaxWidth().depthScrollEffect(listState, "related_${item.id}")) {
                        Spacer(modifier = Modifier.height(18.dp))
                        HorizontalDivider(color = MinimalBorderSubtle, thickness = 1.dp)
                        Spacer(modifier = Modifier.height(18.dp))
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Text(
                                text = "सम्बन्धित र मिल्दाजुल्दा रूपहरू",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onBackground
                            )

                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, MinimalBorderSubtle),
                                color = MaterialTheme.colorScheme.surface
                            ) {
                                Column(
                                    modifier = Modifier.padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    if (item.synonyms.isNotEmpty()) {
                                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                            Text(
                                                text = "मिल्दाजुल्दा (Synonyms)",
                                                fontSize = 12.5.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = MinimalTextSecondary
                                            )
                                            InteractiveChipGroup(
                                                title = "Synonyms",
                                                chips = item.synonyms,
                                                onChipClick = onChipClicked,
                                                isLinked = { word -> viewModel.isGrammarLinkAvailable(word, item.id) },
                                                chipColor = MaterialTheme.colorScheme.surfaceVariant,
                                                contentColor = MaterialTheme.colorScheme.onSurface
                                            )
                                        }
                                    }
                                    if (item.antonyms.isNotEmpty()) {
                                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                            Text(
                                                text = "विपरीत (Antonyms)",
                                                fontSize = 12.5.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = MinimalTextSecondary
                                            )
                                            InteractiveChipGroup(
                                                title = "Antonyms",
                                                chips = item.antonyms,
                                                onChipClick = onChipClicked,
                                                isLinked = { word -> viewModel.isGrammarLinkAvailable(word, item.id) },
                                                chipColor = MaterialTheme.colorScheme.surfaceVariant,
                                                contentColor = MaterialTheme.colorScheme.onSurface
                                            )
                                        }
                                    }
                                    if (item.allRelatedWords.isNotEmpty()) {
                                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                            Text(
                                                text = "सम्बन्धित शब्दहरू",
                                                fontSize = 12.5.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = MinimalTextSecondary
                                            )
                                            InteractiveChipGroup(
                                                title = "Related Words",
                                                chips = item.allRelatedWords,
                                                onChipClick = onChipClicked,
                                                isLinked = { word -> viewModel.isGrammarLinkAvailable(word, item.id) },
                                                chipColor = MaterialTheme.colorScheme.surfaceVariant,
                                                contentColor = MaterialTheme.colorScheme.onSurface
                                            )
                                        }
                                    }
                                }
                            }
                        }
                        }
                    }
                }

                // Example Sentences Section
                if (item.examples.isNotEmpty()) {
                    item(key = "examples_hdr_${item.id}") {
                        Spacer(modifier = Modifier.height(18.dp))
                        HorizontalDivider(color = MinimalBorderSubtle, thickness = 1.dp)
                        Spacer(modifier = Modifier.height(18.dp))
                        Text(
                            text = "उदाहरणहरू",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onBackground,
                            modifier = Modifier.padding(bottom = 4.dp)
                        )
                    }
                    itemsIndexed(
                        items = item.examples,
                        key = { idx, _ -> "example_${item.id}_$idx" },
                        contentType = { _, _ -> "grammar_example_row" }
                    ) { idx, ex ->
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .depthScrollEffect(listState, "example_${item.id}_$idx")
                        ) {
                            ExampleSentenceCard(
                                example = ex,
                                onSpeak = { viewModel.speakKorean(ex.korean) }
                            )
                            if (idx < item.examples.lastIndex) {
                                HorizontalDivider(
                                    color = MinimalBorderSubtle.copy(alpha = 0.6f),
                                    thickness = 0.75.dp
                                )
                            }
                        }
                    }
                }

                item(key = "personal_note_${item.id}") {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .depthScrollEffect(listState, "personal_note_${item.id}")
                    ) {
                        Spacer(modifier = Modifier.height(12.dp))
                        PersonalNoteSection(noteKey = "grammar:${item.id}")
                    }
                }

                item(key = "bottom_spacer_${item.id}") {
                    Spacer(modifier = Modifier.height(24.dp))
                }
            }
        }
    }
}

private val GRAMMAR_POS_PREFIX_REGEX = Regex("^(V/A|N/V/A|V|A|N)\\s*\\+\\s*")
