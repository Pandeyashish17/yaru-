package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.StudyProgressStore
import com.example.data.UniversalSavedItem
import com.example.ui.components.AppMotionSpecs
import com.example.ui.components.LiquidColorMergeLoader
import com.example.ui.components.pressScale
import com.example.ui.components.quickSaveClickable
import com.example.ui.components.rememberQuickSaveHandler
import com.example.ui.components.subtleScrollSpring
import com.example.ui.theme.LocalExtendedColors
import com.example.ui.theme.MinimalBorderSubtle
import com.example.ui.theme.MinimalTextMuted
import com.example.ui.theme.MinimalTextSecondary
import com.example.ui.theme.bestReadableOnColor

internal data class SectionIntroExample(
    val korean: String,
    val meaning: String
)

internal data class SectionIntroSpec(
    val summaryNepali: String,
    val examples: List<SectionIntroExample> = emptyList(),
    val badge: String = "के हो? · What is this?",
    val testTag: String? = null
)

internal object IntroAutoHideBus {
    val nextTick = mutableIntStateOf(0)

    fun notifyNextClicked() {
        nextTick.intValue++
    }

    fun dismissKey(testTag: String): String = "intro_hidden_$testTag"

    fun dismissPermanently(context: android.content.Context, testTag: String) {
        StudyProgressStore.putBoolean(context, dismissKey(testTag), true)
    }
}

@Composable
internal fun SectionIntroCard(
    spec: SectionIntroSpec,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val dismissKey = remember(spec.testTag, spec.badge, spec.summaryNepali) {
        val raw = spec.testTag ?: "${spec.badge}_${spec.summaryNepali.hashCode()}"
        "intro_hidden_$raw"
    }
    var isDismissed by remember(dismissKey) {
        mutableStateOf(StudyProgressStore.getBoolean(context, dismissKey, false))
    }
    val initialNextTick = remember(dismissKey) { IntroAutoHideBus.nextTick.intValue }
    val currentNextTick = IntroAutoHideBus.nextTick.intValue
    LaunchedEffect(currentNextTick) {
        if (!isDismissed &&
            currentNextTick > initialNextTick &&
            lifecycleOwner.lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED)
        ) {
            isDismissed = true
            StudyProgressStore.putBoolean(context, dismissKey, true)
        }
    }

    val ext = LocalExtendedColors.current
    val introBg = if (ext.isMulticolor) {
        ext.listRowTintFor(2, MaterialTheme.colorScheme.surface)
    } else {
        MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
    }
    val introBorder = if (ext.isMulticolor) {
        ext.accentAt(2).copy(alpha = if (ext.isDark) 0.7f else 0.65f)
    } else {
        MinimalBorderSubtle
    }
    val introExampleBg = if (ext.isMulticolor) {
        MaterialTheme.colorScheme.surface
    } else {
        MaterialTheme.colorScheme.surface
    }
    val reduceMotion = com.example.ui.components.LocalReduceMotion.current
    AnimatedVisibility(
        visible = !isDismissed,
        exit = AppMotionSpecs.shrinkFadeOut(reduceMotion)
    ) {
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = introBg,
            border = BorderStroke(if (ext.isMulticolor) 1.2.dp else 1.dp, introBorder),
            modifier = modifier
                .fillMaxWidth()
                .subtleScrollSpring(key = spec.testTag ?: "intro_${spec.summaryNepali.hashCode()}")
                .let { base ->
                    val tag = spec.testTag
                    if (tag != null) base.testTag(tag) else base
                }
        ) {
            Column(
                modifier = Modifier.padding(start = 14.dp, end = 6.dp, top = 4.dp, bottom = 13.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = spec.badge,
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = ext.textAccentFor(2, MaterialTheme.colorScheme.primary),
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(
                        onClick = {
                            isDismissed = true
                            StudyProgressStore.putBoolean(context, dismissKey, true)
                        },
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("${spec.testTag ?: "section_intro"}_close_btn")
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            modifier = Modifier.size(30.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = "Hide description forever",
                                    tint = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
                }
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(end = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(9.dp)
                ) {
                    Text(
                        text = spec.summaryNepali,
                        fontSize = 13.5.sp,
                        lineHeight = 20.5.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    if (spec.examples.isNotEmpty()) {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                text = "उदाहरणहरू (Examples):",
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(top = 2.dp)
                            )
                            spec.examples.forEach { ex ->
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = introExampleBg,
                                    border = BorderStroke(
                                        0.9.dp,
                                        if (ext.isMulticolor) ext.accentAt(2).copy(alpha = 0.35f) else MinimalBorderSubtle
                                    ),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 11.dp, vertical = 8.dp),
                                        verticalArrangement = Arrangement.spacedBy(2.dp)
                                    ) {
                                        Text(
                                            text = ex.korean,
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            lineHeight = 18.5.sp,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = ex.meaning,
                                            fontSize = 12.2.sp,
                                            lineHeight = 17.5.sp,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

private val TRAILING_PAREN_TITLE_REGEX = Regex("^(.+?)\\s+\\(([^()]{2,})\\)$")

internal fun splitBracketedTitle(raw: String): Pair<String, String?> {
    val trimmed = raw.trim()
    val match = TRAILING_PAREN_TITLE_REGEX.matchEntire(trimmed) ?: return trimmed to null
    val primary = match.groupValues[1].trim()
    val secondary = match.groupValues[2].trim()
    if (primary.isBlank() || primary.endsWith("-")) return trimmed to null
    return primary to secondary
}

internal fun stripEnglishFromDualTitle(raw: String): String {
    val trimmed = raw.trim()
    val hasNonAscii = trimmed.any { it.code > 127 }
    if (!hasNonAscii) return trimmed
    val match = TRAILING_PAREN_TITLE_REGEX.matchEntire(trimmed) ?: return trimmed
    val primary = match.groupValues[1].trim()
    val secondary = match.groupValues[2].trim()
    if (primary.isBlank() || primary.endsWith("-")) return trimmed
    val primaryHasNonAscii = primary.any { it.code > 127 }
    val secondaryHasNonAscii = secondary.any { it.code > 127 }
    return when {
        primaryHasNonAscii && !secondaryHasNonAscii -> primary
        !primaryHasNonAscii && secondaryHasNonAscii -> secondary
        else -> trimmed
    }
}

@Composable
internal fun MinimalOthersTopBar(
    title: String,
    subtitle: String? = null,
    onBackClick: () -> Unit,
    backTestTag: String,
    trailingContent: @Composable RowScope.() -> Unit = {}
) {
    val ext = LocalExtendedColors.current
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.surface
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 8.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onBackClick,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag(backTestTag)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = ext.iconAccentFor(0, MaterialTheme.colorScheme.onSurface)
                    )
                }
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 4.dp)
                ) {
                    Text(
                        text = title,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold,
                        lineHeight = 21.sp,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (!subtitle.isNullOrBlank()) {
                        Text(
                            text = subtitle,
                            fontSize = 12.sp,
                            lineHeight = 16.sp,
                            color = MinimalTextSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                trailingContent()
            }
            if (ext.isMulticolor) {
                com.example.ui.theme.ThemeAccentDivider(height = 1.5.dp)
            }
        }
    }
}

@Composable
internal fun MinimalListNavigationRow(
    title: String,
    secondary: String,
    testTag: String,
    colorIndex: Int = 0,
    onClick: () -> Unit
) {
    val ext = LocalExtendedColors.current
    val rowInteraction = remember { MutableInteractionSource() }
    if (ext.solidColorfulButtons && ext.isMulticolor) {
        val shape = RoundedCornerShape(14.dp)
        Surface(
            onClick = onClick,
            interactionSource = rowInteraction,
            shape = shape,
            color = ext.cardSurfaceFor(colorIndex, MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, ext.cardBorderFor(colorIndex, MinimalBorderSubtle)),
            modifier = Modifier
                .fillMaxWidth()
                .subtleScrollSpring(key = testTag)
                .pressScale(rowInteraction, pressedScale = 0.945f)
                .padding(horizontal = 16.dp, vertical = 5.dp)
                .testTag(testTag)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 13.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = title,
                        fontSize = 15.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        lineHeight = 21.sp,
                        color = ext.cardContentFor(colorIndex, MaterialTheme.colorScheme.onSurface)
                    )
                    if (secondary.isNotBlank()) {
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = secondary,
                            fontSize = 13.sp,
                            lineHeight = 18.sp,
                            color = ext.cardSecondaryContentFor(colorIndex, MinimalTextSecondary),
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                Spacer(modifier = Modifier.width(8.dp))
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                    contentDescription = null,
                    tint = ext.cardIconFor(colorIndex, MinimalTextMuted),
                    modifier = Modifier.size(20.dp)
                )
            }
        }
        return
    }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .subtleScrollSpring(key = testTag)
            .pressScale(rowInteraction, pressedScale = 0.95f)
            .background(ext.listRowTintFor(colorIndex, MaterialTheme.colorScheme.surface))
            .clickable(
                interactionSource = rowInteraction,
                indication = LocalIndication.current,
                onClick = onClick
            )
            .padding(horizontal = 16.dp, vertical = 13.dp)
            .testTag(testTag),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                fontSize = 15.5.sp,
                fontWeight = FontWeight.SemiBold,
                lineHeight = 21.sp,
                color = MaterialTheme.colorScheme.onSurface
            )
            if (secondary.isNotBlank()) {
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = secondary,
                    fontSize = 13.sp,
                    lineHeight = 18.sp,
                    color = MinimalTextSecondary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
        Spacer(modifier = Modifier.width(8.dp))
        Icon(
            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
            contentDescription = null,
            tint = ext.iconAccentFor(colorIndex, MinimalTextMuted),
            modifier = Modifier.size(20.dp)
        )
    }
    HorizontalDivider(color = ext.cardBorderFor(colorIndex, MinimalBorderSubtle), thickness = 1.dp)
}

@Composable
internal fun CenteredLoader(modifier: Modifier = Modifier) {
    val isDark = LocalExtendedColors.current.isDark
    Box(modifier = modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
        LiquidColorMergeLoader(
            size = 48.dp,
            isDarkSurface = isDark
        )
    }
}

@Composable
internal fun CleanProgressHeader(
    currentIndex: Int,
    total: Int,
    label: String? = null
) {
    if (total <= 0) return
    val reduceMotion = com.example.ui.components.LocalReduceMotion.current
    val rawProgress = ((currentIndex + 1).toFloat() / total.toFloat()).coerceIn(0f, 1f)
    val animatedProgress by animateFloatAsState(
        targetValue = rawProgress,
        animationSpec = if (reduceMotion) androidx.compose.animation.core.snap() else com.example.ui.components.AppSprings.progressSmooth,
        label = "clean_progress_header"
    )
    val ext = LocalExtendedColors.current
    Column(modifier = Modifier.fillMaxWidth()) {
        if (ext.isMulticolor) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(4.dp)
                    .background(MinimalBorderSubtle)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(animatedProgress)
                        .height(4.dp)
                        .then(
                            if (ext.disableGradients) {
                                Modifier.background(ext.accentAt(0))
                            } else {
                                Modifier.background(Brush.horizontalGradient(ext.gradientStops(0, 4)))
                            }
                        )
                )
            }
        } else {
            LinearProgressIndicator(
                progress = { animatedProgress },
                color = MaterialTheme.colorScheme.primary,
                trackColor = MinimalBorderSubtle,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(3.dp)
            )
        }
        Box(
            modifier = Modifier.fillMaxWidth(),
            contentAlignment = Alignment.Center
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 760.dp)
                    .padding(horizontal = 18.dp, vertical = 9.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${currentIndex + 1} / $total",
                    fontSize = 12.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = ext.textAccentFor(0, MinimalTextMuted)
                )
                if (!label.isNullOrBlank()) {
                    Text(
                        text = label,
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = ext.textAccentFor(2, MaterialTheme.colorScheme.primary),
                        textAlign = TextAlign.End,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier
                            .weight(1f)
                            .padding(start = 12.dp)
                    )
                }
            }
        }
    }
}

@Composable
internal fun FocusedPagerFooter(
    currentIndex: Int,
    total: Int,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
    prevTag: String = "pager_prev_btn",
    nextTag: String = "pager_next_btn"
) {
    val ext = LocalExtendedColors.current
    val nextBg = if (ext.isMulticolor) ext.accentAt(0) else MaterialTheme.colorScheme.primary
    val nextFg = if (ext.isMulticolor) bestReadableOnColor(nextBg) else MaterialTheme.colorScheme.onPrimary
    val prevBorderColor = if (ext.isMulticolor && currentIndex > 0) ext.accentAt(1) else MaterialTheme.colorScheme.outline
    HorizontalDivider(color = if (ext.isMulticolor) ext.cardBorderFor(1, MinimalBorderSubtle) else MinimalBorderSubtle, thickness = 1.dp)
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surface),
        contentAlignment = Alignment.Center
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 760.dp)
                .padding(horizontal = 16.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            val haptics = com.example.ui.components.rememberAppHaptics()
            val prevInteraction = remember { MutableInteractionSource() }
            val nextInteraction = remember { MutableInteractionSource() }
            OutlinedButton(
                onClick = {
                    haptics.tap()
                    onPrevious()
                },
                enabled = currentIndex > 0,
                interactionSource = prevInteraction,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, if (currentIndex > 0) prevBorderColor else MinimalBorderSubtle),
                colors = ButtonDefaults.outlinedButtonColors(
                    contentColor = if (ext.isMulticolor) ext.textAccentFor(1, MaterialTheme.colorScheme.onSurface) else MaterialTheme.colorScheme.primary
                ),
                modifier = Modifier
                    .weight(1f)
                    .defaultMinSize(minHeight = 48.dp)
                    .pressScale(prevInteraction, pressedScale = 0.94f)
                    .testTag(prevTag)
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text("Previous", fontWeight = FontWeight.SemiBold)
            }

            Button(
                onClick = {
                    haptics.tap()
                    IntroAutoHideBus.notifyNextClicked()
                    onNext()
                },
                enabled = currentIndex < total - 1,
                interactionSource = nextInteraction,
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = nextBg,
                    contentColor = nextFg
                ),
                modifier = Modifier
                    .weight(1f)
                    .defaultMinSize(minHeight = 48.dp)
                    .pressScale(nextInteraction, pressedScale = 0.94f)
                    .testTag(nextTag)
            ) {
                Text("Next", fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.width(6.dp))
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

@Composable
internal fun CleanExampleRow(
    korean: String,
    nepali: String,
    onSpeak: () -> Unit
) {
    val onQuickSave = rememberQuickSaveHandler()
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .quickSaveClickable(
                onClick = onSpeak,
                onLongClick = {
                    onQuickSave(
                        UniversalSavedItem(
                            id = "example:${korean.hashCode()}:${nepali.hashCode()}",
                            sourceLabel = "Example Sentence",
                            primaryKo = korean,
                            meaningEn = "",
                            meaningNe = nepali,
                            speakText = korean
                        )
                    )
                }
            )
            .padding(start = 12.dp, end = 2.dp, top = 8.dp, bottom = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Top
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(top = 4.dp, end = 4.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = korean,
                fontSize = 15.5.sp,
                fontWeight = FontWeight.Medium,
                lineHeight = 22.sp,
                color = MaterialTheme.colorScheme.onSurface
            )
            if (nepali.isNotBlank()) {
                Text(
                    text = nepali,
                    fontSize = 13.5.sp,
                    lineHeight = 19.sp,
                    color = MinimalTextSecondary
                )
            }
        }
        IconButton(
            onClick = onSpeak,
            modifier = Modifier.size(48.dp)
        ) {
            val ext = LocalExtendedColors.current
            Icon(
                imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                contentDescription = "Listen",
                tint = ext.iconAccentFor(2, MaterialTheme.colorScheme.primary),
                modifier = Modifier.size(20.dp)
            )
        }
    }
}
