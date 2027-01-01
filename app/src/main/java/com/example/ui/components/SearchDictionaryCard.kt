package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.LiterateDictEntry
import com.example.ui.theme.LocalExtendedColors
import com.example.ui.theme.MinimalBorderSubtle
import com.example.ui.theme.MinimalTextMuted
import com.example.ui.theme.MinimalTextSecondary

@Composable
fun SearchDictionaryCard(
    entry: LiterateDictEntry,
    colorIndex: Int = 0,
    onSpeak: (String) -> Unit,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val ext = LocalExtendedColors.current
    val cardInteraction = remember { MutableInteractionSource() }
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = ext.cardSurfaceFor(colorIndex, MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, ext.cardBorderFor(colorIndex, MinimalBorderSubtle)),
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp)
            .pressScale(cardInteraction, pressedScale = 0.985f)
            .clip(RoundedCornerShape(14.dp))
            .clickable(
                interactionSource = cardInteraction,
                indication = LocalIndication.current,
                onClick = onClick
            )
            .testTag("search_dict_card_${entry.id}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 14.dp, end = 4.dp, top = 10.dp, bottom = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = entry.word,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = ext.cardContentFor(colorIndex, MaterialTheme.colorScheme.onSurface),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (entry.hasDistinctPronunciation) {
                        Text(
                            text = "[${entry.pronunciation}]",
                            fontSize = 12.sp,
                            color = ext.cardSecondaryContentFor(colorIndex, MinimalTextMuted),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = if (ext.solidColorfulButtons) {
                            ext.cardPillBgFor(colorIndex, MaterialTheme.colorScheme.surfaceVariant)
                        } else {
                            ext.accentAt(colorIndex).copy(alpha = 0.14f)
                        }
                    ) {
                        Text(
                            text = entry.posLabel,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = if (ext.solidColorfulButtons) {
                                ext.cardPillTextFor(colorIndex, MaterialTheme.colorScheme.onSurfaceVariant)
                            } else {
                                ext.iconAccentFor(colorIndex, MaterialTheme.colorScheme.onSurfaceVariant)
                            },
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }
                Text(
                    text = entry.shortDefinition,
                    fontSize = 13.sp,
                    color = ext.cardSecondaryContentFor(colorIndex, MinimalTextSecondary),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    lineHeight = 18.sp
                )
            }
            IconButton(
                onClick = { onSpeak(entry.speakText) },
                modifier = Modifier.size(48.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.VolumeUp,
                    contentDescription = "Listen ${entry.word}",
                    tint = ext.cardIconFor(colorIndex, MaterialTheme.colorScheme.onSurfaceVariant),
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}
