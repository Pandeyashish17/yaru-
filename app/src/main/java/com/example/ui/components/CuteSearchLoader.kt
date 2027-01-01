package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.SearchOff
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.theme.LocalExtendedColors
import com.example.ui.theme.MinimalBorder
import com.example.ui.theme.MinimalTextMuted
import kotlinx.coroutines.launch

@Composable
fun CuteSearchLoader(
    modifier: Modifier = Modifier
) {
    val isDark = LocalExtendedColors.current.isDark
    val reduceMotion = LocalReduceMotion.current
    val textAlpha = if (reduceMotion) {
        0.85f
    } else {
        val infiniteTransition = rememberInfiniteTransition(label = "search_loader_pulse")
        infiniteTransition.animateFloat(
            initialValue = 0.55f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 1000, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "text_pulse"
        ).value
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp)
            .testTag("deep_search_loader_card"),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            LiquidColorMergeLoader(
                size = 58.dp,
                isDarkSurface = isDark
            )
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = stringResource(R.string.search_loading),
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium,
                color = MinimalTextMuted,
                modifier = Modifier.graphicsLayer { alpha = textAlpha }
            )
        }
    }
}

/**
 * Small, smooth three-dot wave indicator displayed directly below instant dictionary results
 * while Deep Search finishes scanning remaining app sources.
 */
@Composable
fun ThreeDotWaveLoader(
    modifier: Modifier = Modifier
) {
    val dotColor = MaterialTheme.colorScheme.primary
    val reduceMotion = LocalReduceMotion.current
    val phase = if (reduceMotion) {
        0f
    } else {
        val transition = rememberInfiniteTransition(label = "three_dot_wave")
        transition.animateFloat(
            initialValue = 0f,
            targetValue = (2.0 * Math.PI).toFloat(),
            animationSpec = infiniteRepeatable(
                animation = tween(
                    durationMillis = 900,
                    easing = androidx.compose.animation.core.LinearEasing
                ),
                repeatMode = RepeatMode.Restart
            ),
            label = "wave_phase"
        ).value
    }
    val density = androidx.compose.ui.platform.LocalDensity.current
    val amplitudePx = with(density) { 4.dp.toPx() }

    Box(
        modifier = modifier
            .testTag("deep_search_wave_loader"),
        contentAlignment = Alignment.Center
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(7.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            repeat(3) { index ->
                val offset = index * 0.9f
                val wave = if (reduceMotion) 0f else kotlin.math.sin((phase - offset).toDouble()).toFloat()
                Box(
                    modifier = Modifier
                        .size(7.dp)
                        .graphicsLayer {
                            translationY = -wave * amplitudePx
                            alpha = if (reduceMotion) 0.72f else 0.45f + 0.55f * ((wave + 1f) * 0.5f)
                        }
                        .clip(CircleShape)
                        .background(dotColor)
                        .testTag("deep_search_wave_dot_$index")
                )
            }
        }
    }
}

@Composable
fun SearchEmptyResultsView(
    query: String,
    onClearQuery: () -> Unit,
    modifier: Modifier = Modifier
) {
    val reduceMotion = LocalReduceMotion.current
    val revealAlpha = remember { Animatable(if (reduceMotion) 1f else 0f) }
    val revealScale = remember { Animatable(if (reduceMotion) 1f else 0.94f) }

    LaunchedEffect(query, reduceMotion) {
        if (reduceMotion) {
            revealAlpha.snapTo(1f)
            revealScale.snapTo(1f)
        } else {
            launch {
                revealAlpha.animateTo(1f, tween(240, easing = FastOutSlowInEasing))
            }
            launch {
                revealScale.animateTo(
                    1f,
                    AppSprings.sheetSettle
                )
            }
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 24.dp)
            .graphicsLayer {
                alpha = revealAlpha.value
                scaleX = revealScale.value
                scaleY = revealScale.value
            },
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier.widthIn(max = 320.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = Icons.Rounded.SearchOff,
                contentDescription = null,
                tint = MinimalTextMuted,
                modifier = Modifier.size(38.dp)
            )
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = "No results for \"$query\"",
                fontSize = 15.5.sp,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(14.dp))
            val clearInteraction = remember { MutableInteractionSource() }
            Surface(
                shape = RoundedCornerShape(50),
                color = MaterialTheme.colorScheme.surfaceVariant,
                border = BorderStroke(1.dp, MinimalBorder),
                modifier = Modifier
                    .defaultMinSize(minHeight = 48.dp)
                    .pressScale(clearInteraction, pressedScale = 0.94f)
                    .clip(RoundedCornerShape(50))
                    .clickable(
                        interactionSource = clearInteraction,
                        indication = LocalIndication.current,
                        onClick = onClearQuery
                    )
                    .testTag("empty_results_clear_button")
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp)
                ) {
                    Text(
                        text = "Clear search",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }
    }
}
