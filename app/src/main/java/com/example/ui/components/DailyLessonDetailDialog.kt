package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.ui.theme.MinimalBorderSubtle
import com.example.ui.theme.MinimalTextMuted
import com.example.ui.theme.MinimalTextSecondary
import com.example.util.DailyLessonDetail
import com.example.util.KoreanTTS

@Composable
fun DailyLessonDetailDialog(
    detail: DailyLessonDetail?,
    isLoading: Boolean,
    onDismiss: () -> Unit,
    onOpenGrammarDetail: ((String) -> Unit)? = null
) {
    val context = LocalContext.current
    val tts = remember(context) { KoreanTTS(context) }
    DisposableEffect(tts) {
        onDispose { tts.shutdown() }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            tonalElevation = 2.dp,
            modifier = Modifier
                .fillMaxWidth(0.92f)
                .widthIn(max = 560.dp)
                .heightIn(max = 680.dp)
                .testTag("daily_lesson_dialog")
        ) {
            if (isLoading || detail == null) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 48.dp),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                }
            } else {
                Column(modifier = Modifier.fillMaxWidth()) {
                    // Minimal header
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 18.dp, end = 6.dp, top = 8.dp, bottom = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = detail.headerLabel,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.weight(1f)
                        )
                        IconButton(
                            onClick = onDismiss,
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("daily_lesson_dialog_close_btn")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = "Close",
                                tint = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }

                    HorizontalDivider(color = MinimalBorderSubtle, thickness = 1.dp)

                    // Scrollable flat body (no nested card soup)
                    Column(
                        modifier = Modifier
                            .weight(1f, fill = false)
                            .fillMaxWidth()
                            .verticalScroll(rememberScrollState())
                            .padding(horizontal = 18.dp, vertical = 14.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // Korean title + speaker
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = detail.koreanTitle,
                                fontSize = 23.sp,
                                lineHeight = 30.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("daily_lesson_dialog_korean_title")
                            )
                            IconButton(
                                onClick = { tts.speak(detail.koreanTitle) },
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("daily_lesson_dialog_speak_title_btn")
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                                    contentDescription = "Listen to ${detail.koreanTitle}",
                                    tint = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }

                        // Meanings
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            if (detail.nepaliMeanings.isNotEmpty()) {
                                Text(
                                    text = detail.nepaliMeanings.joinToString(" · "),
                                    fontSize = 15.5.sp,
                                    lineHeight = 22.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.testTag("daily_lesson_dialog_nepali")
                                )
                            }
                            if (detail.englishMeanings.isNotEmpty()) {
                                Text(
                                    text = detail.englishMeanings.joinToString(" · "),
                                    fontSize = 14.sp,
                                    lineHeight = 20.sp,
                                    color = MinimalTextSecondary,
                                    modifier = Modifier.testTag("daily_lesson_dialog_english")
                                )
                            }
                        }

                        // Usage / explanation
                        if (detail.nepaliDefinitions.isNotEmpty() || detail.notes.isNotBlank()) {
                            HorizontalDivider(color = MinimalBorderSubtle, thickness = 1.dp)
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                detail.nepaliDefinitions.forEach { def ->
                                    if (looksLikeMarkdown(def)) {
                                        GrammarMarkdownView(
                                            markdown = def,
                                            compact = true,
                                            onSpeakKorean = { tts.speak(it) }
                                        )
                                    } else {
                                        Text(
                                            text = def,
                                            fontSize = 13.5.sp,
                                            lineHeight = 20.sp,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                }
                                if (detail.notes.isNotBlank()) {
                                    if (looksLikeMarkdown(detail.notes)) {
                                        GrammarMarkdownView(
                                            markdown = detail.notes,
                                            compact = true,
                                            onSpeakKorean = { tts.speak(it) }
                                        )
                                    } else {
                                        Text(
                                            text = detail.notes,
                                            fontSize = 13.sp,
                                            lineHeight = 19.sp,
                                            color = MinimalTextSecondary
                                        )
                                    }
                                }
                            }
                        }

                        // Synonyms / antonyms / related as clean text lines
                        if (detail.synonyms.isNotEmpty() || detail.antonyms.isNotEmpty() || detail.relatedWords.isNotEmpty()) {
                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                if (detail.synonyms.isNotEmpty()) {
                                    Text(
                                        text = "Similar: ${detail.synonyms.joinToString(", ")}",
                                        fontSize = 12.5.sp,
                                        color = MinimalTextMuted
                                    )
                                }
                                if (detail.antonyms.isNotEmpty()) {
                                    Text(
                                        text = "Opposite: ${detail.antonyms.joinToString(", ")}",
                                        fontSize = 12.5.sp,
                                        color = MinimalTextMuted
                                    )
                                }
                                if (detail.relatedWords.isNotEmpty()) {
                                    Text(
                                        text = "Related: ${detail.relatedWords.take(4).joinToString(", ")}",
                                        fontSize = 12.5.sp,
                                        color = MinimalTextMuted
                                    )
                                }
                            }
                        }

                        // Examples
                        if (detail.examples.isNotEmpty()) {
                            HorizontalDivider(color = MinimalBorderSubtle, thickness = 1.dp)
                            Text(
                                text = "Examples",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = MinimalTextMuted
                            )
                            detail.examples.forEachIndexed { idx, ex ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("daily_lesson_example_card_$idx"),
                                    verticalAlignment = Alignment.Top
                                ) {
                                    Column(
                                        modifier = Modifier.weight(1f),
                                        verticalArrangement = Arrangement.spacedBy(2.dp)
                                    ) {
                                        Text(
                                            text = ex.korean,
                                            fontSize = 15.sp,
                                            lineHeight = 22.sp,
                                            fontWeight = FontWeight.Medium,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        if (ex.nepali.isNotBlank()) {
                                            Text(
                                                text = ex.nepali,
                                                fontSize = 13.5.sp,
                                                lineHeight = 19.sp,
                                                color = MinimalTextSecondary
                                            )
                                        }
                                        if (ex.english.isNotBlank()) {
                                            Text(
                                                text = ex.english,
                                                fontSize = 13.sp,
                                                lineHeight = 18.sp,
                                                color = MinimalTextMuted
                                            )
                                        }
                                    }
                                    IconButton(
                                        onClick = { tts.speak(ex.korean) },
                                        modifier = Modifier
                                            .size(48.dp)
                                            .testTag("daily_lesson_example_speak_$idx")
                                    ) {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                                            contentDescription = "Listen to example ${idx + 1}",
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.size(19.dp)
                                        )
                                    }
                                }
                                if (idx < detail.examples.lastIndex) {
                                    HorizontalDivider(color = MinimalBorderSubtle, thickness = 1.dp)
                                }
                            }
                        }
                    }

                    HorizontalDivider(color = MinimalBorderSubtle, thickness = 1.dp)

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 18.dp, vertical = 10.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        if (detail.grammarItemId.isNotBlank() && onOpenGrammarDetail != null) {
                            TextButton(
                                onClick = { onOpenGrammarDetail(detail.grammarItemId) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .defaultMinSize(minHeight = 48.dp)
                                    .testTag("daily_lesson_open_full_guide_btn")
                            ) {
                                Text(
                                    text = "Open full guide →",
                                    fontSize = 13.5.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                        Button(
                            onClick = onDismiss,
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.primary,
                                contentColor = MaterialTheme.colorScheme.onPrimary
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .defaultMinSize(minHeight = 48.dp)
                                .testTag("daily_lesson_dialog_done_btn")
                        ) {
                            Text(
                                text = "Done",
                                fontSize = 14.5.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    }
}
