package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.LocalExtendedColors
import com.example.ui.theme.MinimalTextMuted

@Composable
fun GlobalSearchBarTrigger(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String = "Search every word (सबै खोज्नुहोस्)...",
    testTag: String = "global_search_bar_trigger"
) {
    val ext = LocalExtendedColors.current
    val shape = RoundedCornerShape(14.dp)
    val interactionSource = remember { MutableInteractionSource() }
    val borderMod = when {
        ext.isMulticolor && ext.disableGradients -> Modifier.border(
            width = 1.5.dp,
            color = ext.accentAt(2),
            shape = shape
        )
        ext.isMulticolor -> Modifier.border(
            width = 1.3.dp,
            brush = Brush.horizontalGradient(ext.gradientStops(0, 4)),
            shape = shape
        )
        else -> Modifier.border(BorderStroke(1.dp, MaterialTheme.colorScheme.outline), shape)
    }
    Surface(
        shape = shape,
        color = if (ext.isMulticolor) ext.listRowTintFor(2, MaterialTheme.colorScheme.surface) else MaterialTheme.colorScheme.surface,
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 50.dp)
            .pressScale(interactionSource, pressedScale = 0.955f)
            .clip(shape)
            .then(borderMod)
            .clickable(
                interactionSource = interactionSource,
                indication = LocalIndication.current,
                onClick = onClick
            )
            .testTag(testTag)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 13.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Default.Search,
                contentDescription = "Search",
                tint = ext.iconAccentFor(2, MaterialTheme.colorScheme.onSurfaceVariant),
                modifier = Modifier.size(19.dp)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Text(
                text = placeholder,
                fontSize = 13.5.sp,
                color = MinimalTextMuted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
        }
    }
}
