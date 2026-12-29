package com.example.ui.components

import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.interaction.InteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

object AuroraPalette {
    val Indigo = Color(0xFF6366F1)
    val Violet = Color(0xFFA855F7)
    val Cyan = Color(0xFF06B6D4)
    val Rose = Color(0xFFF43F5E)
    val Amber = Color(0xFFF59E0B)
    val SoftGold = Color(0xFFFDE68A)

    val GradientList = listOf(Indigo, Violet, Rose, Cyan, Indigo)
}

/**
 * Shared silky directional transitions for NavHost across the entire app.
 */
object AppNavTransitions {
    private const val ENTER_MS = 115
    private const val EXIT_MS = 90

    val forwardEnter: EnterTransition =
        fadeIn(tween(ENTER_MS, easing = FastOutSlowInEasing)) +
            slideInHorizontally(
                animationSpec = tween(ENTER_MS, easing = FastOutSlowInEasing),
                initialOffsetX = { (it * 0.04f).toInt() }
            )

    val forwardExit: ExitTransition =
        fadeOut(tween(EXIT_MS, easing = FastOutSlowInEasing))

    val popEnter: EnterTransition =
        fadeIn(tween(ENTER_MS, easing = FastOutSlowInEasing))

    val popExit: ExitTransition =
        fadeOut(tween(EXIT_MS, easing = FastOutSlowInEasing)) +
            slideOutHorizontally(
                animationSpec = tween(EXIT_MS, easing = FastOutSlowInEasing),
                targetOffsetX = { (it * 0.04f).toInt() }
            )

    val splashExit: ExitTransition =
        fadeOut(tween(150, easing = FastOutSlowInEasing))

    val homeEnterFromSplash: EnterTransition =
        fadeIn(tween(150, easing = FastOutSlowInEasing))
}

/**
 * Zero-overhead modifier kept for API compatibility.
 * Previously used composed + collectIsPressedAsState + animateFloatAsState + graphicsLayer,
 * which triggered recomposition and spring animations on every list scroll touch/cancel.
 */
@Suppress("UNUSED_PARAMETER")
fun Modifier.pressScale(
    interactionSource: InteractionSource,
    pressedScale: Float = 0.972f
): Modifier = this

/**
 * Smooth staggered entrance animation for list/home cards.
 * Caps delay so long scrolling lists always feel instant.
 */
fun Modifier.staggeredReveal(
    index: Int,
    key: Any = Unit,
    baseDelayMs: Int = 16,
    maxDelayMs: Int = 120,
    translationDp: Float = 10f
): Modifier = composed {
    val progress = remember(key) { Animatable(0f) }
    LaunchedEffect(key) {
        val wait = (index * baseDelayMs).coerceAtMost(maxDelayMs).toLong()
        if (wait > 0L) delay(wait)
        progress.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 220, easing = FastOutSlowInEasing)
        )
    }
    this.graphicsLayer {
        val p = progress.value
        alpha = p
        translationY = (1f - p) * translationDp * density
    }
}

/**
 * Draws a subtle drifting aurora color-merge sheen over any surface.
 */
fun Modifier.auroraShimmerOverlay(
    alpha: Float = 0.16f,
    durationMs: Int = 4600
): Modifier = composed {
    if (com.example.ui.theme.LocalExtendedColors.current.disableGradients) return@composed this
    val transition = rememberInfiniteTransition(label = "aurora_shimmer")
    val shift by transition.animateFloat(
        initialValue = -0.6f,
        targetValue = 1.6f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMs, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "shimmer_shift"
    )
    this.drawWithContent {
        drawContent()
        val w = size.width
        val h = size.height
        val brush = Brush.linearGradient(
            colors = listOf(
                Color.Transparent,
                AuroraPalette.Indigo.copy(alpha = alpha * 0.7f),
                AuroraPalette.Cyan.copy(alpha = alpha),
                AuroraPalette.Violet.copy(alpha = alpha * 0.75f),
                Color.Transparent
            ),
            start = Offset((shift - 0.55f) * w, 0f),
            end = Offset((shift + 0.15f) * w, h)
        )
        drawRect(brush = brush, blendMode = BlendMode.SrcAtop)
    }
}

/**
 * Draws a soft breathing color-merge halo behind floating action buttons or focal icons.
 */
fun Modifier.auroraGlowHalo(
    alpha: Float = 0.52f,
    scaleMultiplier: Float = 1.38f,
    durationMs: Int = 3400
): Modifier = composed {
    if (com.example.ui.theme.LocalExtendedColors.current.disableGradients) return@composed this
    val transition = rememberInfiniteTransition(label = "aurora_fab_halo")
    val angle by transition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMs, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "halo_angle"
    )
    val pulse by transition.animateFloat(
        initialValue = 0.92f,
        targetValue = 1.08f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMs / 2, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "halo_pulse"
    )
    this.drawBehind {
        val baseRadius = size.minDimension * 0.5f * scaleMultiplier * pulse
        val center = Offset(size.width / 2f, size.height / 2f)
        rotate(degrees = angle, pivot = center) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        AuroraPalette.Indigo.copy(alpha = alpha),
                        AuroraPalette.Cyan.copy(alpha = alpha * 0.55f),
                        Color.Transparent
                    ),
                    center = Offset(center.x - size.minDimension * 0.12f, center.y - size.minDimension * 0.08f),
                    radius = baseRadius
                ),
                radius = baseRadius,
                center = center
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        AuroraPalette.Violet.copy(alpha = alpha * 0.9f),
                        AuroraPalette.Rose.copy(alpha = alpha * 0.45f),
                        Color.Transparent
                    ),
                    center = Offset(center.x + size.minDimension * 0.12f, center.y + size.minDimension * 0.08f),
                    radius = baseRadius * 0.92f
                ),
                radius = baseRadius * 0.92f,
                center = center
            )
        }
    }
}

/**
 * Fluid liquid color-merge orb loader: 4 luminous droplets orbit, breathe, and blend together
 * inside a sleek glowing arc ring.
 */
@Composable
fun LiquidColorMergeLoader(
    modifier: Modifier = Modifier,
    size: Dp = 54.dp,
    isDarkSurface: Boolean = true
) {
    val transition = rememberInfiniteTransition(label = "liquid_merge_loader")
    val phase by transition.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "orb_phase"
    )
    val arcRotation by transition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1900, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "ring_rotation"
    )

    val disableGradients = com.example.ui.theme.LocalExtendedColors.current.disableGradients
    val extColors = com.example.ui.theme.LocalExtendedColors.current
    val blendMode = if (isDarkSurface) BlendMode.Screen else BlendMode.SrcOver
    val dropletColors = remember(disableGradients, extColors.accentPalette) {
        if (disableGradients && extColors.accentPalette.size >= 4) {
            extColors.accentPalette.take(4)
        } else {
            listOf(
                AuroraPalette.Indigo,
                AuroraPalette.Cyan,
                AuroraPalette.Violet,
                AuroraPalette.Rose
            )
        }
    }

    Canvas(modifier = modifier.size(size)) {
        val center = Offset(this.size.width / 2f, this.size.height / 2f)
        val outerR = this.size.minDimension * 0.46f
        val orbitR = this.size.minDimension * 0.19f
        val strokeW = this.size.minDimension * 0.055f

        if (disableGradients) {
            // Flat solid rotating outer arc (zero gradients)
            rotate(degrees = arcRotation, pivot = center) {
                drawArc(
                    color = dropletColors.first(),
                    startAngle = 0f,
                    sweepAngle = 220f,
                    useCenter = false,
                    topLeft = Offset(center.x - outerR, center.y - outerR),
                    size = androidx.compose.ui.geometry.Size(outerR * 2f, outerR * 2f),
                    style = Stroke(width = strokeW, cap = StrokeCap.Round)
                )
            }
            dropletColors.forEachIndexed { index, color ->
                val offsetAngle = phase + (index * (PI / 2.0)).toFloat()
                val dx = cos(offsetAngle) * orbitR
                val dy = sin(offsetAngle) * orbitR
                drawCircle(
                    color = color,
                    radius = this.size.minDimension * 0.12f,
                    center = Offset(center.x + dx, center.y + dy)
                )
            }
            return@Canvas
        }

        // Soft rotating color-merge outer arc
        rotate(degrees = arcRotation, pivot = center) {
            drawArc(
                brush = Brush.sweepGradient(
                    colors = listOf(
                        Color.Transparent,
                        AuroraPalette.Indigo.copy(alpha = 0.35f),
                        AuroraPalette.Cyan,
                        AuroraPalette.Violet,
                        AuroraPalette.Rose.copy(alpha = 0.85f),
                        Color.Transparent
                    ),
                    center = center
                ),
                startAngle = 0f,
                sweepAngle = 290f,
                useCenter = false,
                topLeft = Offset(center.x - outerR, center.y - outerR),
                size = androidx.compose.ui.geometry.Size(outerR * 2f, outerR * 2f),
                style = Stroke(width = strokeW, cap = StrokeCap.Round)
            )
        }

        // 4 drifting merging color orbs
        dropletColors.forEachIndexed { index, color ->
            val offsetAngle = phase + (index * (PI / 2.0)).toFloat()
            val wobble = 0.65f + 0.35f * sin(phase * 2f + index * 1.4f)
            val dx = cos(offsetAngle) * orbitR * wobble
            val dy = sin(offsetAngle * 1.0f + sin(phase + index) * 0.5f) * orbitR * wobble
            val orbCenter = Offset(center.x + dx, center.y + dy)
            val orbRadius = this.size.minDimension * (0.21f + 0.04f * sin(phase * 3f + index))
            val orbAlpha = if (isDarkSurface) 0.78f else 0.62f

            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        color.copy(alpha = orbAlpha),
                        color.copy(alpha = orbAlpha * 0.35f),
                        Color.Transparent
                    ),
                    center = orbCenter,
                    radius = orbRadius
                ),
                radius = orbRadius,
                center = orbCenter,
                blendMode = blendMode
            )
        }

        // Crisp luminous core highlight
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    Color.White.copy(alpha = if (isDarkSurface) 0.75f else 0.4f),
                    Color.Transparent
                ),
                center = center,
                radius = this.size.minDimension * 0.14f
            ),
            radius = this.size.minDimension * 0.14f,
            center = center,
            blendMode = blendMode
        )
    }
}
