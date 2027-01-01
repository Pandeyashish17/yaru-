package com.example.ui.components

import android.content.Context
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.UniversalSavedItem
import com.example.data.UniversalSavedStore
import com.example.ui.theme.MinimalTextMuted

private var activeSaveToast: Toast? = null

fun toggleSaveWithFeedback(
    context: Context,
    item: UniversalSavedItem
): Boolean {
    val added = UniversalSavedStore.toggleSave(context, item)
    activeSaveToast?.cancel()
    val preview = item.primaryKo.take(28).let { if (item.primaryKo.length > 28) "$it…" else it }
    val msg = if (added) "Saved to Study Deck: $preview" else "Removed from Saved: $preview"
    activeSaveToast = Toast.makeText(context, msg, Toast.LENGTH_SHORT).also { it.show() }
    return added
}

@Composable
fun rememberQuickSaveHandler(): (UniversalSavedItem) -> Unit {
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    return remember(context, haptic) {
        { item: UniversalSavedItem ->
            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
            toggleSaveWithFeedback(context, item)
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
fun Modifier.quickSaveClickable(
    onClick: () -> Unit,
    onLongClick: () -> Unit
): Modifier = composed {
    val interactionSource = remember { MutableInteractionSource() }
    this
        .pressScale(interactionSource, pressedScale = 0.985f)
        .combinedClickable(
            interactionSource = interactionSource,
            indication = LocalIndication.current,
            onClick = onClick,
            onLongClick = onLongClick
        )
}

@Composable
fun SavedBookmarkIconButton(
    item: UniversalSavedItem,
    modifier: Modifier = Modifier,
    testTag: String = "bookmark_toggle_${item.id}"
) {
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    LaunchedEffect(context) {
        UniversalSavedStore.init(context)
    }
    val savedList by UniversalSavedStore.savedItems.collectAsStateWithLifecycle()
    val isSaved = remember(savedList, item.id) { savedList.any { it.id == item.id } }
    val reduceMotion = LocalReduceMotion.current
    val popScale = remember { Animatable(1f) }
    var wasSaved by remember(item.id) { mutableStateOf(isSaved) }
    LaunchedEffect(isSaved, reduceMotion) {
        if (isSaved != wasSaved) {
            wasSaved = isSaved
            if (reduceMotion) {
                popScale.snapTo(1f)
            } else {
                popScale.snapTo(if (isSaved) 0.76f else 0.88f)
                popScale.animateTo(
                    targetValue = 1f,
                    animationSpec = AppSprings.subtleBounce
                )
            }
        }
    }

    IconButton(
        onClick = {
            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
            toggleSaveWithFeedback(context, item)
        },
        modifier = modifier
            .size(48.dp)
            .testTag(testTag)
    ) {
        Icon(
            imageVector = if (isSaved) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
            contentDescription = if (isSaved) "Remove ${item.primaryKo} from saved" else "Save ${item.primaryKo} to Study Deck",
            tint = if (isSaved) MaterialTheme.colorScheme.onSurface else MinimalTextMuted,
            modifier = Modifier
                .size(19.dp)
                .graphicsLayer {
                    val s = popScale.value
                    scaleX = s
                    scaleY = s
                }
        )
    }
}

@Composable
fun LongPressSaveTip(
    modifier: Modifier = Modifier,
    text: String = "Press & hold any item to save"
) {
    val reduceMotion = LocalReduceMotion.current
    var hiddenForVisit by remember { mutableStateOf(false) }

    AnimatedVisibility(
        visible = !hiddenForVisit,
        enter = AppMotionSpecs.expandFadeIn(reduceMotion),
        exit = AppMotionSpecs.shrinkFadeOut(reduceMotion),
        modifier = modifier
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 4.dp)
                .testTag("long_press_save_tip"),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Outlined.BookmarkBorder,
                    contentDescription = null,
                    tint = MinimalTextMuted,
                    modifier = Modifier.size(14.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = text,
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.Normal,
                    color = MinimalTextMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            IconButton(
                onClick = { hiddenForVisit = true },
                modifier = Modifier
                    .size(48.dp)
                    .testTag("long_press_save_tip_dismiss")
            ) {
                Icon(
                    imageVector = Icons.Rounded.Close,
                    contentDescription = "Hide tip",
                    tint = MinimalTextMuted.copy(alpha = 0.75f),
                    modifier = Modifier.size(15.dp)
                )
            }
        }
    }
}


