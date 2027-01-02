package com.example.ui.screens

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.HonorificPairItem
import com.example.data.HonorificsGuideLoader
import com.example.ui.GrammarViewModel
import com.example.ui.components.depthScrollEffect
import com.example.ui.theme.MinimalBorderSubtle
import com.example.ui.theme.MinimalTextMuted
import com.example.ui.theme.MinimalTextSecondary

@Composable
fun SpecialHonorificsListScreen(
    viewModel: GrammarViewModel,
    onNavigateToSearch: () -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler { onBackClick() }

    val context = LocalContext.current
    val items = remember(context) {
        HonorificsGuideLoader.loadFlatEntries(context)
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .navigationBarsPadding()
    ) {
        MinimalOthersTopBar(
            title = "특수 높임말",
            onBackClick = onBackClick,
            backTestTag = "honorifics_back_btn",
            trailingContent = {
                IconButton(
                    onClick = onNavigateToSearch,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("honorifics_search_btn")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Search,
                        contentDescription = "Search",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(21.dp)
                    )
                }
            }
        )

        HorizontalDivider(color = MinimalBorderSubtle, thickness = 1.dp)

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            contentAlignment = Alignment.TopCenter
        ) {
            val listState = rememberLazyListState()
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 760.dp)
                    .testTag("honorifics_flat_list"),
                contentPadding = PaddingValues(top = 6.dp, bottom = 36.dp)
            ) {
                itemsIndexed(
                    items = items,
                    key = { _, item -> "hon_pair_${item.number}" }
                ) { index, item ->
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .depthScrollEffect(listState, "hon_pair_${item.number}")
                    ) {
                        HonorificFlatRow(
                            item = item,
                            onSpeak = { viewModel.speakKorean(it) }
                        )
                        if (index < items.lastIndex) {
                            HorizontalDivider(
                                color = MinimalBorderSubtle.copy(alpha = 0.6f),
                                thickness = 0.75.dp,
                                modifier = Modifier.padding(horizontal = 20.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun HonorificFlatRow(
    item: HonorificPairItem,
    onSpeak: (String) -> Unit
) {
    val speakTarget = remember(item.honorific) {
        item.honorific.substringBefore("/").trim()
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 14.dp)
            .testTag("honorifics_item_${item.number}")
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = item.normal,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Normal,
                        color = MinimalTextSecondary
                    )
                    Text(
                        text = "→",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Medium,
                        color = MinimalTextMuted
                    )
                    Text(
                        text = item.honorific,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }

                if (item.nepali.isNotBlank() || item.english.isNotBlank()) {
                    Spacer(modifier = Modifier.height(3.dp))
                    Text(
                        text = listOf(item.nepali, item.english)
                            .filter { it.isNotBlank() }
                            .joinToString("  ·  "),
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        lineHeight = 18.sp
                    )
                }
            }

            Spacer(modifier = Modifier.width(4.dp))

            IconButton(
                onClick = { onSpeak(speakTarget) },
                modifier = Modifier
                    .size(48.dp)
                    .testTag("honorifics_speak_${item.number}")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                    contentDescription = "Listen to ${item.honorific}",
                    tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.85f),
                    modifier = Modifier.size(20.dp)
                )
            }
        }

        if (item.examples.isNotEmpty()) {
            Spacer(modifier = Modifier.height(8.dp))
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    item.examples.forEach { ex ->
                        val isNormal = ex.label.equals("Normal", ignoreCase = true)
                        Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = ex.label,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = if (isNormal) MinimalTextMuted else MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.widthIn(min = 58.dp)
                                )
                                Text(
                                    text = ex.korean,
                                    fontSize = 14.sp,
                                    fontWeight = if (isNormal) FontWeight.Normal else FontWeight.Medium,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    lineHeight = 20.sp
                                )
                            }
                            if (ex.nepali.isNotBlank()) {
                                Text(
                                    text = ex.nepali,
                                    fontSize = 12.5.sp,
                                    color = MinimalTextSecondary,
                                    lineHeight = 17.sp,
                                    modifier = Modifier.padding(start = 66.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
