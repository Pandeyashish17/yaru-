package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.UniversalSavedItem
import com.example.model.BookWord
import com.example.ui.theme.MinimalBorder
import com.example.ui.theme.MinimalBorderSubtle
import com.example.ui.theme.MinimalTextMuted
import com.example.ui.theme.MinimalTextSecondary

@Composable
fun BookSearchTableHeader() {
    Surface(
        color = MaterialTheme.colorScheme.surfaceVariant,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Min)
            ) {
                // Col 1: Korean
                Box(
                    modifier = Modifier
                        .weight(1.05f)
                        .padding(horizontal = 10.dp, vertical = 9.dp),
                    contentAlignment = Alignment.CenterStart
                ) {
                    Text(
                        text = "शब्द (Korean)",
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                // Vertical Column Border
                Box(
                    modifier = Modifier
                        .fillMaxHeight()
                        .width(1.dp)
                        .background(MinimalBorder)
                )

                // Col 2: Nepali Meaning
                Box(
                    modifier = Modifier
                        .weight(1.3f)
                        .padding(horizontal = 10.dp, vertical = 9.dp),
                    contentAlignment = Alignment.CenterStart
                ) {
                    Text(
                        text = "नेपाली अर्थ",
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                // Vertical Column Border
                Box(
                    modifier = Modifier
                        .fillMaxHeight()
                        .width(1.dp)
                        .background(MinimalBorder)
                )

                // Col 3: English Meaning
                Box(
                    modifier = Modifier
                        .weight(1.1f)
                        .padding(horizontal = 10.dp, vertical = 9.dp),
                    contentAlignment = Alignment.CenterStart
                ) {
                    Text(
                        text = "English",
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }

            HorizontalDivider(color = MinimalBorder, thickness = 1.2.dp)
        }
    }
}

@Composable
fun BookSearchTableRow(
    item: BookWord,
    searchQuery: String,
    isEven: Boolean,
    onSpeak: (String) -> Unit
) {
    val rowBackground = if (isEven) {
        MaterialTheme.colorScheme.surface
    } else {
        MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.25f)
    }

    val onQuickSave = rememberQuickSaveHandler()
    val savedItem = UniversalSavedItem(
        id = "bookword:${item.id}:${item.korean}",
        sourceLabel = "Book Word",
        primaryKo = item.korean,
        meaningEn = item.english,
        meaningNe = item.nepali,
        speakText = item.korean
    )

    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(rowBackground)
                .quickSaveClickable(
                    onClick = { onSpeak(item.korean) },
                    onLongClick = { onQuickSave(savedItem) }
                )
                .height(IntrinsicSize.Min)
        ) {
            // Col 1: Korean Word with Audio Icon
            Row(
                modifier = Modifier
                    .weight(1.05f)
                    .padding(horizontal = 8.dp, vertical = 8.dp),
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                HighlightedText(
                    text = item.korean,
                    query = searchQuery,
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    ),
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.weight(1f)
                )

                Spacer(modifier = Modifier.width(4.dp))

                Icon(
                    imageVector = Icons.Default.VolumeUp,
                    contentDescription = "Speak",
                    tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.8f),
                    modifier = Modifier.size(16.dp)
                )
            }

            // Vertical Column Border
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .width(1.dp)
                    .background(MinimalBorderSubtle)
            )

            // Col 2: Nepali Meaning
            Box(
                modifier = Modifier
                    .weight(1.3f)
                    .padding(horizontal = 8.dp, vertical = 8.dp),
                contentAlignment = Alignment.TopStart
            ) {
                HighlightedText(
                    text = item.nepali,
                    query = searchQuery,
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium
                    ),
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            // Vertical Column Border
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .width(1.dp)
                    .background(MinimalBorderSubtle)
            )

            // Col 3: English Meaning
            Box(
                modifier = Modifier
                    .weight(1.1f)
                    .padding(horizontal = 8.dp, vertical = 8.dp),
                contentAlignment = Alignment.TopStart
            ) {
                HighlightedText(
                    text = if (item.english.isNotEmpty()) item.english else "—",
                    query = searchQuery,
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Normal
                    ),
                    color = if (item.english.isNotEmpty()) MinimalTextSecondary else MinimalTextMuted
                )
            }
        }

        HorizontalDivider(color = MinimalBorderSubtle, thickness = 0.8.dp)
    }
}
