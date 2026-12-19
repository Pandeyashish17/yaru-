package com.example.ui.screens

import android.widget.Toast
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Style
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
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.PhraseItem
import com.example.ui.GrammarViewModel
import com.example.ui.components.rememberPersistentLazyListState
import com.example.ui.theme.MinimalBorder
import com.example.ui.theme.MinimalBorderSubtle
import com.example.ui.theme.MinimalTextMuted
import com.example.ui.theme.MinimalTextSecondary

@Composable
fun PhrasesDetailScreen(
    filename: String,
    viewModel: GrammarViewModel,
    onNavigateToFlashcard: (String) -> Unit,
    onNavigateToSearch: () -> Unit = {},
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler { onBackClick() }

    val context = LocalContext.current
    val clipboardManager = LocalClipboardManager.current
    val allPhrases = remember(filename) { viewModel.getPhrasesForCategory(filename) }
    val category = remember(filename) {
        viewModel.getPhraseCategories().firstOrNull { it.filename == filename }
    }
    val title = category?.title ?: filename.removeSuffix(".json").replace("_", " ").titlecaseWords()

    var showFilterBox by rememberSaveable(filename) { mutableStateOf(false) }
    var filterQuery by rememberSaveable(filename) { mutableStateOf("") }

    val visiblePhrases = remember(allPhrases, filterQuery) {
        val q = filterQuery.trim().lowercase()
        if (q.isEmpty()) allPhrases
        else allPhrases.filter {
            it.korean.lowercase().contains(q) || it.english.lowercase().contains(q)
        }
    }

    val listState = rememberPersistentLazyListState(
        key = "phrases_detail_$filename",
        isReady = visiblePhrases.isNotEmpty(),
        itemCount = visiblePhrases.size
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .navigationBarsPadding()
    ) {
        MinimalOthersTopBar(
            title = title,
            onBackClick = onBackClick,
            backTestTag = "phrases_detail_back_btn"
        ) {
            IconButton(
                onClick = { onNavigateToFlashcard(filename) },
                modifier = Modifier
                    .size(48.dp)
                    .testTag("phrases_detail_flashcard_btn")
            ) {
                Icon(
                    imageVector = Icons.Default.Style,
                    contentDescription = "Practice flashcards",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp)
                )
            }
            IconButton(
                onClick = {
                    showFilterBox = !showFilterBox
                    if (!showFilterBox) filterQuery = ""
                },
                modifier = Modifier
                    .size(48.dp)
                    .testTag("phrases_detail_filter_toggle_btn")
            ) {
                Icon(
                    imageVector = if (showFilterBox) Icons.Default.Close else Icons.Default.Search,
                    contentDescription = if (showFilterBox) "Close filter" else "Filter phrases",
                    tint = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.size(20.dp)
                )
            }
        }

        HorizontalDivider(color = MinimalBorderSubtle, thickness = 1.dp)

        if (showFilterBox) {
            OutlinedTextField(
                value = filterQuery,
                onValueChange = { filterQuery = it },
                placeholder = { Text("Filter in $title...", fontSize = 13.5.sp) },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                    unfocusedBorderColor = MinimalBorder
                ),
                trailingIcon = {
                    if (filterQuery.isNotEmpty()) {
                        IconButton(
                            onClick = { filterQuery = "" },
                            modifier = Modifier.size(48.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Clear filter",
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
                    .testTag("phrases_detail_filter_input")
            )
        }

        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentAlignment = Alignment.TopCenter
        ) {
            if (visiblePhrases.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "No matching phrases found.",
                        fontSize = 14.5.sp,
                        color = MinimalTextSecondary
                    )
                }
            } else {
                LazyColumn(
                    state = listState,
                    modifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = 720.dp),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    item(key = "count_lbl") {
                        Text(
                            text = "${visiblePhrases.size} phrases",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            color = MinimalTextMuted,
                            modifier = Modifier.padding(horizontal = 2.dp, vertical = 2.dp)
                        )
                    }

                    itemsIndexed(visiblePhrases, key = { idx, item -> "${item.id}_$idx" }) { _, item ->
                        CleanTopicPhraseCard(
                            item = item,
                            onSpeak = { viewModel.speakKorean(item.korean) },
                            onCopy = {
                                clipboardManager.setText(
                                    AnnotatedString("${item.korean}\n${item.english}")
                                )
                                Toast.makeText(context, "Copied!", Toast.LENGTH_SHORT).show()
                            }
                        )
                    }

                    item(key = "bottom_spacer") {
                        Spacer(modifier = Modifier.height(16.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun CleanTopicPhraseCard(
    item: PhraseItem,
    onSpeak: () -> Unit,
    onCopy: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MinimalBorder),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onSpeak)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 14.dp, end = 2.dp, top = 12.dp, bottom = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = item.korean,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    lineHeight = 22.sp,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = item.english,
                    fontSize = 13.5.sp,
                    lineHeight = 19.sp,
                    color = MinimalTextSecondary
                )
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                IconButton(
                    onClick = onSpeak,
                    modifier = Modifier.size(48.dp)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                        contentDescription = "Listen to ${item.korean}",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(19.dp)
                    )
                }
                IconButton(
                    onClick = onCopy,
                    modifier = Modifier.size(48.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.ContentCopy,
                        contentDescription = "Copy phrase",
                        tint = MinimalTextMuted,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }
    }
}

private fun String.titlecaseWords(): String {
    return this.split(" ").joinToString(" ") { it.replaceFirstChar { char -> char.titlecase() } }
}
