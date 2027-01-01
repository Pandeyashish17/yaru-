package com.example.ui.components

import android.graphics.RenderEffect
import android.graphics.Shader
import android.os.Build
import androidx.compose.animation.ContentTransform
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.interaction.InteractionSource
import androidx.compose.foundation.interaction.PressInteraction
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyListState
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
import androidx.compose.ui.graphics.asComposeRenderEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.roundToInt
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
 * Shared spring & fade motion presets used across cards, expandable rows, tabs, and flashcards.
 */
object AppMotionSpecs {
    val expandFadeIn: EnterTransition =
        expandVertically(
            animationSpec = spring(
                dampingRatio = 0.82f,
                stiffness = 430f
            )
        ) + fadeIn(tween(190, easing = FastOutSlowInEasing))

    val shrinkFadeOut: ExitTransition =
        shrinkVertically(
            animationSpec = spring(
                dampingRatio = 0.94f,
                stiffness = 480f
            )
        ) + fadeOut(tween(145, easing = FastOutSlowInEasing))

    val tabContentTransform: ContentTransform =
        (fadeIn(tween(200, easing = FastOutSlowInEasing)) +
            scaleIn(
                initialScale = 0.985f,
                animationSpec = spring(dampingRatio = 0.86f, stiffness = 440f)
            )).togetherWith(
            fadeOut(tween(130, easing = FastOutSlowInEasing))
        )

    val cardSwapForwardTransform: ContentTransform =
        (fadeIn(tween(210, easing = FastOutSlowInEasing)) +
            slideInHorizontally(
                animationSpec = spring(dampingRatio = 0.82f, stiffness = 400f),
                initialOffsetX = { (it * 0.09f).toInt() }
            ) +
            scaleIn(
                initialScale = 0.968f,
                animationSpec = spring(dampingRatio = 0.82f, stiffness = 400f)
            )).togetherWith(
            fadeOut(tween(150, easing = FastOutSlowInEasing)) +
                slideOutHorizontally(
                    animationSpec = tween(150, easing = FastOutSlowInEasing),
                    targetOffsetX = { -(it * 0.05f).toInt() }
                ) +
                scaleOut(
                    targetScale = 0.975f,
                    animationSpec = tween(150, easing = FastOutSlowInEasing)
                )
        )
}

/**
 * Shared silky spring + fade transitions for NavHost page-in / page-out across the entire app.
 */
object AppNavTransitions {
    private const val FADE_ENTER_MS = 215
    private const val FADE_EXIT_MS = 165
    private val navSlideSpring = spring<IntOffset>(
        dampingRatio = 0.86f,
        stiffness = 420f
    )
    private val navScaleSpring = spring<Float>(
        dampingRatio = 0.86f,
        stiffness = 420f
    )

    val forwardEnter: EnterTransition =
        fadeIn(tween(FADE_ENTER_MS, easing = FastOutSlowInEasing)) +
            slideInHorizontally(
                animationSpec = navSlideSpring,
                initialOffsetX = { (it * 0.085f).toInt() }
            ) +
            scaleIn(
                initialScale = 0.968f,
                animationSpec = navScaleSpring
            )

    val forwardExit: ExitTransition =
        fadeOut(tween(FADE_EXIT_MS, easing = FastOutSlowInEasing)) +
            slideOutHorizontally(
                animationSpec = navSlideSpring,
                targetOffsetX = { -(it * 0.035f).toInt() }
            ) +
            scaleOut(
                targetScale = 0.985f,
                animationSpec = navScaleSpring
            )

    val popEnter: EnterTransition =
        fadeIn(tween(FADE_ENTER_MS, easing = FastOutSlowInEasing)) +
            slideInHorizontally(
                animationSpec = navSlideSpring,
                initialOffsetX = { -(it * 0.045f).toInt() }
            ) +
            scaleIn(
                initialScale = 0.984f,
                animationSpec = navScaleSpring
            )

    val popExit: ExitTransition =
        fadeOut(tween(FADE_EXIT_MS, easing = FastOutSlowInEasing)) +
            slideOutHorizontally(
                animationSpec = navSlideSpring,
                targetOffsetX = { (it * 0.085f).toInt() }
            ) +
            scaleOut(
                targetScale = 0.968f,
                animationSpec = navScaleSpring
            )

    val splashExit: ExitTransition =
        fadeOut(tween(260, easing = FastOutSlowInEasing)) +
            scaleOut(
                targetScale = 1.035f,
                animationSpec = tween(260, easing = FastOutSlowInEasing)
            )

    val homeEnterFromSplash: EnterTransition =
        fadeIn(tween(280, easing = FastOutSlowInEasing)) +
            scaleIn(
                initialScale = 0.955f,
                animationSpec = spring(dampingRatio = 0.82f, stiffness = 360f)
            )
}

/**
 * Zero-recomposition tactile spring press modifier.
 * Collects PressInteraction directly into an Animatable read only inside graphicsLayer,
 * giving a subtle bouncy dip/rebound on taps without recomposing list rows.
 */
fun Modifier.pressScale(
    interactionSource: InteractionSource,
    pressedScale: Float = 0.972f
): Modifier = composed {
    val scale = remember(interactionSource) { Animatable(1f) }
    LaunchedEffect(interactionSource) {
        interactionSource.interactions.collect { interaction ->
            when (interaction) {
                is PressInteraction.Press -> {
                    launch {
                        scale.animateTo(
                            targetValue = pressedScale,
                            animationSpec = spring(
                                dampingRatio = 0.74f,
                                stiffness = 620f
                            )
                        )
                    }
                }
                is PressInteraction.Release,
                is PressInteraction.Cancel -> {
                    launch {
                        scale.animateTo(
                            targetValue = 1f,
                            animationSpec = spring(
                                dampingRatio = 0.56f,
                                stiffness = 430f
                            )
                        )
                    }
                }
            }
        }
    }
    this.graphicsLayer {
        val s = scale.value
        scaleX = s
        scaleY = s
    }
}

/**
 * Subtle scroll-into-view spring reveal for list cards & rows.
 * Uses high initial alpha/scale so fast flings never flash blank while normal scrolling feels silky.
 */
fun Modifier.subtleScrollSpring(
    key: Any = Unit,
    translationDp: Float = 12f,
    initialScale: Float = 0.972f,
    initialAlpha: Float = 0.78f
): Modifier = composed {
    val progress = remember(key) { Animatable(0f) }
    LaunchedEffect(key) {
        progress.animateTo(
            targetValue = 1f,
            animationSpec = spring(
                dampingRatio = 0.78f,
                stiffness = 410f
            )
        )
    }
    this.graphicsLayer {
        val p = progress.value
        val clampedAlpha = p.coerceIn(0f, 1f)
        alpha = initialAlpha + (1f - initialAlpha) * clampedAlpha
        val s = initialScale + (1f - initialScale) * p
        scaleX = s
        scaleY = s
        translationY = (1f - p) * translationDp * density
    }
}

/**
 * Smooth staggered spring entrance animation for list/home cards.
 * Caps delay so long scrolling lists always feel instant.
 */
fun Modifier.staggeredReveal(
    index: Int,
    key: Any = Unit,
    baseDelayMs: Int = 14,
    maxDelayMs: Int = 100,
    translationDp: Float = 12f
): Modifier = composed {
    val progress = remember(key) { Animatable(0f) }
    LaunchedEffect(key) {
        val wait = (index * baseDelayMs).coerceAtMost(maxDelayMs).toLong()
        if (wait > 0L) delay(wait)
        progress.animateTo(
            targetValue = 1f,
            animationSpec = spring(
                dampingRatio = 0.78f,
                stiffness = 390f
            )
        )
    }
    this.graphicsLayer {
        val p = progress.value
        alpha = (0.70f + 0.30f * p).coerceIn(0f, 1f)
        val s = 0.968f + 0.032f * p
        scaleX = s
        scaleY = s
        translationY = (1f - p) * translationDp * density
    }
}

private fun depthSmoothstep(edge0: Float, edge1: Float, x: Float): Float {
    val span = (edge1 - edge0).coerceAtLeast(0.0001f)
    val t = ((x - edge0) / span).coerceIn(0f, 1f)
    return t * t * (3f - 2f * t)
}

private object DepthBlurBucketCache {
    private const val BUCKET_COUNT = 8
    private val cache = HashMap<Int, List<androidx.compose.ui.graphics.RenderEffect>>()

    fun getBuckets(maxBlurPx: Float): List<androidx.compose.ui.graphics.RenderEffect>? {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S || maxBlurPx <= 0.35f) return null
        val quantizedMaxPx = (maxBlurPx * 2f).roundToInt().coerceAtLeast(1)
        synchronized(cache) {
            cache[quantizedMaxPx]?.let { return it }
            val actualMax = quantizedMaxPx / 2f
            val list = ArrayList<androidx.compose.ui.graphics.RenderEffect>(BUCKET_COUNT)
            for (i in 1..BUCKET_COUNT) {
                val r = (actualMax * i / BUCKET_COUNT).coerceAtLeast(0.5f)
                list.add(
                    RenderEffect.createBlurEffect(r, r, Shader.TileMode.DECAL).asComposeRenderEffect()
                )
            }
            cache[quantizedMaxPx] = list
            return list
        }
    }
}

internal data class DepthScrollMetrics(
    val scale: Float,
    val alpha: Float,
    val blurFraction: Float
)

internal fun computeDepthScrollMetrics(
    itemCenterY: Float,
    viewportHeight: Float,
    firstVisibleItemIndex: Int,
    firstVisibleItemScrollOffset: Int,
    canScrollForward: Boolean,
    lastVisibleItemIndex: Int?,
    lastVisibleItemBottom: Int?,
    totalItemsCount: Int,
    maxContentBottom: Float,
    minScale: Float = 0.946f,
    maxScale: Float = 1.022f,
    minAlpha: Float = 0.75f,
    centerOffsetFraction: Float = 0.46f
): DepthScrollMetrics {
    if (viewportHeight <= 1f) {
        return DepthScrollMetrics(scale = 1f, alpha = 1f, blurFraction = 0f)
    }

    val focalCenterY = viewportHeight * centerOffsetFraction
    val halfSpan = (viewportHeight * 0.54f).coerceAtLeast(1f)
    val rampSpan = (viewportHeight * 0.28f).coerceAtLeast(1f)

    // Top edge: 0 when resting at the very top of the page, ramping smoothly to 1 as user scrolls down.
    val topDepthStrength = if (firstVisibleItemIndex > 0) {
        1f
    } else {
        depthSmoothstep(0f, rampSpan, firstVisibleItemScrollOffset.toFloat().coerceAtLeast(0f))
    }

    // Bottom edge: 0 when resting at the very end of the list, ramping smoothly to 1 when scrolling above end.
    val bottomDepthStrength = when {
        !canScrollForward -> 0f
        lastVisibleItemIndex == null || lastVisibleItemBottom == null || totalItemsCount <= 0 -> 1f
        lastVisibleItemIndex < totalItemsCount - 1 -> 1f
        else -> {
            val remainingPx = (lastVisibleItemBottom.toFloat() - maxContentBottom).coerceAtLeast(0f)
            depthSmoothstep(0f, rampSpan, remainingPx)
        }
    }

    val edgeWeight = if (itemCenterY < focalCenterY) topDepthStrength else bottomDepthStrength
    val rawDistRatio = (abs(itemCenterY - focalCenterY) / halfSpan).coerceIn(0f, 1f)
    val distRatio = rawDistRatio * edgeWeight

    val focus = 1f - depthSmoothstep(0.08f, 1.0f, distRatio)
    val activeMaxScale = 1f + (maxScale - 1f) * (topDepthStrength * bottomDepthStrength)
    val scale = minScale + (activeMaxScale - minScale) * focus
    val alpha = (minAlpha + (1f - minAlpha) * focus).coerceIn(0f, 1f)
    val blurFraction = depthSmoothstep(0.20f, 1.0f, distRatio)

    return DepthScrollMetrics(
        scale = scale,
        alpha = alpha,
        blurFraction = blurFraction
    )
}

/**
 * Lightweight, zero-recomposition Depth Scroll Effect for LazyColumn items.
 *
 * Cards closest to the focal center appear slightly larger, sharper, and at full opacity,
 * while cards farther away gently scale down, soften with subtle optical blur (API 31+),
 * and fade slightly in prominence without altering layout bounds.
 * Top items stay completely crisp, full-size, and unblurred until the user scrolls down.
 */
fun Modifier.depthScrollEffect(
    listState: LazyListState,
    itemKey: Any,
    minScale: Float = 0.946f,
    maxScale: Float = 1.022f,
    minAlpha: Float = 0.75f,
    maxBlurDp: Float = 1.8f,
    centerOffsetFraction: Float = 0.46f
): Modifier = composed {
    val maxBlurPx = with(LocalDensity.current) { maxBlurDp.dp.toPx() }
    val blurBuckets = remember(maxBlurPx) {
        DepthBlurBucketCache.getBuckets(maxBlurPx)
    }
    this.graphicsLayer {
        val info = listState.layoutInfo
        val viewportHeight = (info.viewportEndOffset - info.viewportStartOffset).toFloat()
        val itemInfo = if (viewportHeight > 1f) {
            info.visibleItemsInfo.firstOrNull { it.key == itemKey }
        } else {
            null
        }
        if (itemInfo != null && viewportHeight > 1f) {
            val itemCenterY = (itemInfo.offset - info.viewportStartOffset) + itemInfo.size * 0.5f
            val lastVisible = info.visibleItemsInfo.lastOrNull()
            val metrics = computeDepthScrollMetrics(
                itemCenterY = itemCenterY,
                viewportHeight = viewportHeight,
                firstVisibleItemIndex = listState.firstVisibleItemIndex,
                firstVisibleItemScrollOffset = listState.firstVisibleItemScrollOffset,
                canScrollForward = listState.canScrollForward,
                lastVisibleItemIndex = lastVisible?.index,
                lastVisibleItemBottom = lastVisible?.let { it.offset + it.size },
                totalItemsCount = info.totalItemsCount,
                maxContentBottom = (info.viewportEndOffset - info.afterContentPadding).toFloat(),
                minScale = minScale,
                maxScale = maxScale,
                minAlpha = minAlpha,
                centerOffsetFraction = centerOffsetFraction
            )

            scaleX = metrics.scale
            scaleY = metrics.scale
            alpha = metrics.alpha

            if (blurBuckets != null) {
                val bucketIndex = (metrics.blurFraction * blurBuckets.size).roundToInt().coerceIn(0, blurBuckets.size)
                renderEffect = if (bucketIndex == 0) null else blurBuckets[bucketIndex - 1]
            }
        }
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
