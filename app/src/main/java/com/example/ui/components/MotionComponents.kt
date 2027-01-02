package com.example.ui.components

import android.animation.ValueAnimator
import android.content.Context
import android.database.ContentObserver
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.BoundsTransform
import androidx.compose.animation.ContentTransform
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.AnimationSpec
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.SpringSpec
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.snap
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
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.InteractionSource
import androidx.compose.foundation.interaction.PressInteraction
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.grid.LazyGridState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.hapticfeedback.HapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

/**
 * CompositionLocal reflecting Android's system reduced-motion / animator-scale accessibility setting.
 */
val LocalReduceMotion = compositionLocalOf { false }

fun isSystemReduceMotionEnabled(context: Context): Boolean {
    val scale = runCatching {
        Settings.Global.getFloat(
            context.contentResolver,
            Settings.Global.ANIMATOR_DURATION_SCALE,
            1f
        )
    }.getOrDefault(1f)
    val animatorsOff = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
        !runCatching { ValueAnimator.areAnimatorsEnabled() }.getOrDefault(true)
    } else {
        false
    }
    return scale <= 0f || animatorsOff
}

@Composable
fun rememberSystemReduceMotion(): Boolean {
    val context = LocalContext.current
    var reduceMotion by remember(context) {
        mutableStateOf(isSystemReduceMotionEnabled(context))
    }
    DisposableEffect(context) {
        val resolver = context.contentResolver
        val observer = object : ContentObserver(Handler(Looper.getMainLooper())) {
            override fun onChange(selfChange: Boolean) {
                reduceMotion = isSystemReduceMotionEnabled(context)
            }
        }
        val uri = Settings.Global.getUriFor(Settings.Global.ANIMATOR_DURATION_SCALE)
        if (uri != null) {
            runCatching { resolver.registerContentObserver(uri, false, observer) }
        }
        reduceMotion = isSystemReduceMotionEnabled(context)
        onDispose {
            runCatching { resolver.unregisterContentObserver(observer) }
        }
    }
    return reduceMotion
}

@Immutable
class AppHaptics(private val haptic: HapticFeedback) {
    fun tap() {
        runCatching { haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove) }
    }

    fun tick() {
        runCatching { haptic.performHapticFeedback(HapticFeedbackType.LongPress) }
    }

    operator fun invoke(type: HapticFeedbackType) {
        runCatching { haptic.performHapticFeedback(type) }
    }
}

@Composable
fun rememberAppHaptics(): AppHaptics {
    val haptic = LocalHapticFeedback.current
    return remember(haptic) { AppHaptics(haptic) }
}

@OptIn(ExperimentalSharedTransitionApi::class)
val LocalSharedTransitionScope = compositionLocalOf<SharedTransitionScope?> { null }

val LocalAnimatedVisibilityScope = compositionLocalOf<AnimatedVisibilityScope?> { null }

object SharedMotionKeys {
    const val SEARCH_BAR = "shared_global_search_bar"
    const val HANGUL_HERO = "shared_hangul_hero"
}

/**
 * Unified iPhone-inspired spring physics specs across the entire app:
 * critically-damped or subtly buoyant springs with natural acceleration and settling.
 */
object AppSprings {
    val snappyDetent: SpringSpec<Float> = spring(dampingRatio = 0.78f, stiffness = 460f)
    val pressRelease: SpringSpec<Float> = spring(dampingRatio = 0.56f, stiffness = 310f)
    val colorSnappyDetent: SpringSpec<Color> = spring(dampingRatio = 0.82f, stiffness = 440f)
    val spatialPush: SpringSpec<Float> = spring(dampingRatio = 0.80f, stiffness = 260f)
    val spatialOffset: SpringSpec<IntOffset> = spring(dampingRatio = 0.86f, stiffness = 290f)
    val spatialRect: SpringSpec<Rect> = spring(dampingRatio = 0.84f, stiffness = 320f)
    val sheetSettle: SpringSpec<Float> = spring(dampingRatio = 0.76f, stiffness = 310f)
    val sheetOffset: SpringSpec<IntOffset> = spring(dampingRatio = 0.78f, stiffness = 320f)
    val cardDragRelease: SpringSpec<Float> = spring(dampingRatio = 0.68f, stiffness = 320f)
    val subtleBounce: SpringSpec<Float> = spring(dampingRatio = 0.58f, stiffness = 340f)
    val progressSmooth: SpringSpec<Float> = spring(dampingRatio = 0.82f, stiffness = 260f)

    fun colorDetent(reduceMotion: Boolean): AnimationSpec<Color> =
        if (reduceMotion) snap() else colorSnappyDetent
}

@OptIn(ExperimentalSharedTransitionApi::class)
fun Modifier.appSharedBounds(
    key: String,
    scaleToBounds: Boolean = true
): Modifier = composed {
    if (LocalReduceMotion.current) return@composed this
    val sharedScope = LocalSharedTransitionScope.current ?: return@composed this
    val visScope = LocalAnimatedVisibilityScope.current ?: return@composed this
    val boundsTransform = remember {
        BoundsTransform { _, _ -> AppSprings.spatialRect }
    }
    val resizeMode = remember(scaleToBounds) {
        if (scaleToBounds) {
            SharedTransitionScope.ResizeMode.ScaleToBounds()
        } else {
            SharedTransitionScope.ResizeMode.RemeasureToBounds
        }
    }
    with(sharedScope) {
        this@composed.sharedBounds(
            sharedContentState = rememberSharedContentState(key = key),
            animatedVisibilityScope = visScope,
            boundsTransform = boundsTransform,
            resizeMode = resizeMode
        )
    }
}

@Composable
fun AppSheetDragHandle(modifier: Modifier = Modifier) {
    val ext = com.example.ui.theme.LocalExtendedColors.current
    Box(
        modifier = modifier
            .padding(top = 10.dp, bottom = 6.dp)
            .width(40.dp)
            .height(4.dp)
            .clip(RoundedCornerShape(2.dp))
            .then(
                when {
                    ext.isMulticolor && ext.disableGradients -> Modifier.background(ext.accentAt(0))
                    ext.isMulticolor -> Modifier.background(
                        Brush.horizontalGradient(ext.gradientStops(0, 4))
                    )
                    else -> Modifier.background(MaterialTheme.colorScheme.outline.copy(alpha = 0.72f))
                }
            )
    )
}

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
                dampingRatio = 0.78f,
                stiffness = 340f
            )
        ) + fadeIn(tween(240, easing = FastOutSlowInEasing))

    val shrinkFadeOut: ExitTransition =
        shrinkVertically(
            animationSpec = spring(
                dampingRatio = 0.88f,
                stiffness = 380f
            )
        ) + fadeOut(tween(180, easing = FastOutSlowInEasing))

    val tabContentTransform: ContentTransform =
        (fadeIn(tween(240, easing = FastOutSlowInEasing)) +
            scaleIn(
                initialScale = 0.955f,
                animationSpec = AppSprings.spatialPush
            )).togetherWith(
            fadeOut(tween(170, easing = FastOutSlowInEasing)) +
                scaleOut(
                    targetScale = 0.97f,
                    animationSpec = tween(170, easing = FastOutSlowInEasing)
                )
        )

    val cardSwapForwardTransform: ContentTransform = cardSwapTransform(forward = true, reduceMotion = false)
    val cardSwapBackwardTransform: ContentTransform = cardSwapTransform(forward = false, reduceMotion = false)

    fun expandFadeIn(reduceMotion: Boolean): EnterTransition =
        if (reduceMotion) EnterTransition.None else expandFadeIn

    fun shrinkFadeOut(reduceMotion: Boolean): ExitTransition =
        if (reduceMotion) ExitTransition.None else shrinkFadeOut

    fun tabContentTransform(reduceMotion: Boolean): ContentTransform =
        if (reduceMotion) EnterTransition.None.togetherWith(ExitTransition.None) else tabContentTransform

    fun cardSwapTransform(forward: Boolean, reduceMotion: Boolean): ContentTransform {
        if (reduceMotion) {
            return fadeIn(tween(80)).togetherWith(fadeOut(tween(60)))
        }
        val sign = if (forward) 1 else -1
        return (fadeIn(tween(240, easing = FastOutSlowInEasing)) +
            slideInHorizontally(
                animationSpec = spring(dampingRatio = 0.80f, stiffness = 320f),
                initialOffsetX = { (it * 0.28f * sign).toInt() }
            ) +
            scaleIn(
                initialScale = 0.94f,
                animationSpec = AppSprings.spatialPush
            )).togetherWith(
            fadeOut(tween(180, easing = FastOutSlowInEasing)) +
                slideOutHorizontally(
                    animationSpec = tween(180, easing = FastOutSlowInEasing),
                    targetOffsetX = { -(it * 0.16f * sign).toInt() }
                ) +
                scaleOut(
                    targetScale = 0.95f,
                    animationSpec = tween(180, easing = FastOutSlowInEasing)
                )
        )
    }
}

/**
 * Unified horizontal page-slide transitions (slide right-to-left on open, left-to-right on back)
 * shared consistently across every screen in the app.
 */
object AppNavTransitions {
    private const val PARALLAX_FADE_MS = 280
    private val pageSlideSpring: SpringSpec<IntOffset> = spring(
        dampingRatio = 0.92f,
        stiffness = 380f
    )

    val forwardEnter: EnterTransition =
        slideInHorizontally(
            animationSpec = pageSlideSpring,
            initialOffsetX = { fullWidth -> fullWidth }
        )

    val forwardExit: ExitTransition =
        slideOutHorizontally(
            animationSpec = pageSlideSpring,
            targetOffsetX = { fullWidth -> -(fullWidth * 0.28f).toInt() }
        ) + fadeOut(
            animationSpec = tween(PARALLAX_FADE_MS, easing = FastOutSlowInEasing),
            targetAlpha = 0.85f
        )

    val popEnter: EnterTransition =
        slideInHorizontally(
            animationSpec = pageSlideSpring,
            initialOffsetX = { fullWidth -> -(fullWidth * 0.28f).toInt() }
        ) + fadeIn(
            animationSpec = tween(PARALLAX_FADE_MS, easing = FastOutSlowInEasing),
            initialAlpha = 0.85f
        )

    val popExit: ExitTransition =
        slideOutHorizontally(
            animationSpec = pageSlideSpring,
            targetOffsetX = { fullWidth -> fullWidth }
        )

    val splashExit: ExitTransition =
        fadeOut(tween(300, easing = FastOutSlowInEasing)) +
            scaleOut(
                targetScale = 1.04f,
                animationSpec = tween(300, easing = FastOutSlowInEasing)
            )

    val homeEnterFromSplash: EnterTransition =
        fadeIn(tween(300, easing = FastOutSlowInEasing))

    fun forwardEnter(reduceMotion: Boolean): EnterTransition =
        if (reduceMotion) EnterTransition.None else forwardEnter

    fun forwardExit(reduceMotion: Boolean): ExitTransition =
        if (reduceMotion) ExitTransition.None else forwardExit

    fun popEnter(reduceMotion: Boolean): EnterTransition =
        if (reduceMotion) EnterTransition.None else popEnter

    fun popExit(reduceMotion: Boolean): ExitTransition =
        if (reduceMotion) ExitTransition.None else popExit

    fun splashExit(reduceMotion: Boolean): ExitTransition =
        if (reduceMotion) ExitTransition.None else splashExit

    fun homeEnterFromSplash(reduceMotion: Boolean): EnterTransition =
        if (reduceMotion) EnterTransition.None else homeEnterFromSplash
}

/**
 * Zero-recomposition tactile spring press modifier.
 * Collects PressInteraction directly into an Animatable read only inside graphicsLayer,
 * giving a subtle natural press dip & spring release without recomposing list rows.
 */
fun Modifier.pressScale(
    interactionSource: InteractionSource,
    pressedScale: Float = 0.945f
): Modifier = composed {
    if (LocalReduceMotion.current) return@composed this
    val targetDip = pressedScale.coerceAtMost(0.955f)
    val scale = remember(interactionSource) { Animatable(1f) }
    LaunchedEffect(interactionSource, targetDip) {
        var activeAnim: Job? = null
        interactionSource.interactions.collect { interaction ->
            when (interaction) {
                is PressInteraction.Press -> {
                    activeAnim?.cancel()
                    activeAnim = launch {
                        scale.animateTo(
                            targetValue = targetDip,
                            animationSpec = AppSprings.snappyDetent
                        )
                    }
                }
                is PressInteraction.Release,
                is PressInteraction.Cancel -> {
                    activeAnim?.cancel()
                    activeAnim = launch {
                        if (scale.value > (1f + targetDip) * 0.52f) {
                            scale.animateTo(
                                targetValue = targetDip,
                                animationSpec = tween(durationMillis = 60, easing = FastOutSlowInEasing)
                            )
                        }
                        scale.animateTo(
                            targetValue = 1f,
                            animationSpec = AppSprings.pressRelease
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
 * Kept as a pass-through so every screen opens identically with the unified horizontal page-slide
 * transition instead of mixing vertical bounce/alpha reveals across different pages.
 */
fun Modifier.subtleScrollSpring(
    @Suppress("UNUSED_PARAMETER") key: Any = Unit,
    @Suppress("UNUSED_PARAMETER") translationDp: Float = 22f,
    @Suppress("UNUSED_PARAMETER") initialScale: Float = 0.945f,
    @Suppress("UNUSED_PARAMETER") initialAlpha: Float = 0.55f
): Modifier = this

/**
 * Kept as a pass-through so every screen opens identically with the unified horizontal page-slide
 * transition instead of mixing staggered card bounces across different pages.
 */
fun Modifier.staggeredReveal(
    @Suppress("UNUSED_PARAMETER") index: Int,
    @Suppress("UNUSED_PARAMETER") key: Any = Unit,
    @Suppress("UNUSED_PARAMETER") baseDelayMs: Int = 28,
    @Suppress("UNUSED_PARAMETER") maxDelayMs: Int = 190,
    @Suppress("UNUSED_PARAMETER") translationDp: Float = 22f
): Modifier = this

private fun depthSmoothstep(edge0: Float, edge1: Float, x: Float): Float {
    val span = (edge1 - edge0).coerceAtLeast(0.0001f)
    val t = ((x - edge0) / span).coerceIn(0f, 1f)
    return t * t * (3f - 2f * t)
}

internal data class DepthScrollMetrics(
    val scale: Float,
    val alpha: Float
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
    minScale: Float = 0.955f,
    maxScale: Float = 1.012f,
    minAlpha: Float = 0.80f,
    centerOffsetFraction: Float = 0.45f,
    activity: Float = 1f
): DepthScrollMetrics {
    val clampedActivity = activity.coerceIn(0f, 1f)
    if (viewportHeight <= 1f || clampedActivity <= 0.0001f) {
        return DepthScrollMetrics(scale = 1f, alpha = 1f)
    }

    val focalCenterY = viewportHeight * centerOffsetFraction
    val halfSpan = (viewportHeight * 0.52f).coerceAtLeast(1f)
    val rampSpan = (viewportHeight * 0.24f).coerceAtLeast(1f)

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

    val focus = 1f - depthSmoothstep(0.06f, 1.0f, distRatio)
    val activeMaxScale = 1f + (maxScale - 1f) * (topDepthStrength * bottomDepthStrength)
    val targetScale = minScale + (activeMaxScale - minScale) * focus
    val targetAlpha = (minAlpha + (1f - minAlpha) * focus).coerceIn(0f, 1f)

    return DepthScrollMetrics(
        scale = 1f + (targetScale - 1f) * clampedActivity,
        alpha = (1f + (targetAlpha - 1f) * clampedActivity).coerceIn(0f, 1f)
    )
}

/**
 * Lightweight, zero-recomposition Depth Scroll Effect for LazyColumn items.
 *
 * Activates only while the list is actively scrolling (up or down). When scrolling stops,
 * all cards smoothly settle back to normal scale (1f) and full opacity (1f).
 */
fun Modifier.depthScrollEffect(
    listState: LazyListState,
    itemKey: Any,
    minScale: Float = 0.955f,
    maxScale: Float = 1.012f,
    minAlpha: Float = 0.80f,
    centerOffsetFraction: Float = 0.45f
): Modifier = composed {
    if (LocalReduceMotion.current) return@composed this
    val isScrolling by remember(listState) {
        derivedStateOf { listState.isScrollInProgress }
    }
    val depthActivity = remember(listState) {
        Animatable(if (listState.isScrollInProgress) 1f else 0f)
    }
    LaunchedEffect(depthActivity, isScrolling) {
        if (isScrolling) {
            depthActivity.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 120, easing = FastOutSlowInEasing)
            )
        } else {
            depthActivity.animateTo(
                targetValue = 0f,
                animationSpec = tween(durationMillis = 280, easing = FastOutSlowInEasing)
            )
        }
    }
    this.graphicsLayer {
        val activity = depthActivity.value
        if (activity <= 0.001f) {
            scaleX = 1f
            scaleY = 1f
            alpha = 1f
            return@graphicsLayer
        }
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
                centerOffsetFraction = centerOffsetFraction,
                activity = activity
            )

            scaleX = metrics.scale
            scaleY = metrics.scale
            alpha = metrics.alpha
        } else {
            scaleX = 1f
            scaleY = 1f
            alpha = 1f
        }
    }
}

/**
 * Companion Depth Scroll Effect for LazyVerticalGrid items.
 * Reuses the exact same [computeDepthScrollMetrics] and scroll-activity fade as LazyColumn.
 */
fun Modifier.depthScrollEffect(
    gridState: LazyGridState,
    itemKey: Any,
    minScale: Float = 0.955f,
    maxScale: Float = 1.012f,
    minAlpha: Float = 0.80f,
    centerOffsetFraction: Float = 0.45f
): Modifier = composed {
    if (LocalReduceMotion.current) return@composed this
    val isScrolling by remember(gridState) {
        derivedStateOf { gridState.isScrollInProgress }
    }
    val depthActivity = remember(gridState) {
        Animatable(if (gridState.isScrollInProgress) 1f else 0f)
    }
    LaunchedEffect(depthActivity, isScrolling) {
        if (isScrolling) {
            depthActivity.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 120, easing = FastOutSlowInEasing)
            )
        } else {
            depthActivity.animateTo(
                targetValue = 0f,
                animationSpec = tween(durationMillis = 280, easing = FastOutSlowInEasing)
            )
        }
    }
    this.graphicsLayer {
        val activity = depthActivity.value
        if (activity <= 0.001f) {
            scaleX = 1f
            scaleY = 1f
            alpha = 1f
            return@graphicsLayer
        }
        val info = gridState.layoutInfo
        val viewportHeight = (info.viewportEndOffset - info.viewportStartOffset).toFloat()
        val itemInfo = if (viewportHeight > 1f) {
            info.visibleItemsInfo.firstOrNull { it.key == itemKey }
        } else {
            null
        }
        if (itemInfo != null && viewportHeight > 1f) {
            val itemCenterY = (itemInfo.offset.y - info.viewportStartOffset) + itemInfo.size.height * 0.5f
            val lastVisible = info.visibleItemsInfo.lastOrNull()
            val metrics = computeDepthScrollMetrics(
                itemCenterY = itemCenterY,
                viewportHeight = viewportHeight,
                firstVisibleItemIndex = gridState.firstVisibleItemIndex,
                firstVisibleItemScrollOffset = gridState.firstVisibleItemScrollOffset,
                canScrollForward = gridState.canScrollForward,
                lastVisibleItemIndex = lastVisible?.index,
                lastVisibleItemBottom = lastVisible?.let { it.offset.y + it.size.height },
                totalItemsCount = info.totalItemsCount,
                maxContentBottom = (info.viewportEndOffset - info.afterContentPadding).toFloat(),
                minScale = minScale,
                maxScale = maxScale,
                minAlpha = minAlpha,
                centerOffsetFraction = centerOffsetFraction,
                activity = activity
            )

            scaleX = metrics.scale
            scaleY = metrics.scale
            alpha = metrics.alpha
        } else {
            scaleX = 1f
            scaleY = 1f
            alpha = 1f
        }
    }
}

/**
 * Coordinates holder for applying the exact same depth scroll effect inside `verticalScroll(scrollState)` containers.
 */
class DepthScrollViewportState(val scrollState: ScrollState) {
    internal var viewportCoords: LayoutCoordinates? = null
    internal var viewportHeightPx: Float = 0f
}

@Composable
fun rememberDepthScrollViewport(scrollState: ScrollState): DepthScrollViewportState =
    remember(scrollState) { DepthScrollViewportState(scrollState) }

/**
 * Place right BEFORE `.verticalScroll(scrollState)` on the scrolling container.
 */
fun Modifier.depthScrollViewport(host: DepthScrollViewportState): Modifier =
    this.onGloballyPositioned { coords ->
        host.viewportCoords = coords
        host.viewportHeightPx = coords.size.height.toFloat()
    }

private class DepthScrollItemBounds {
    var coords: LayoutCoordinates? = null
    var baseTopPx: Float = Float.NaN
    var heightPx: Float = 0f
}

/**
 * Applies the exact same scroll-only depth effect to children inside a [depthScrollViewport] container.
 */
fun Modifier.depthScrollItem(
    host: DepthScrollViewportState,
    minScale: Float = 0.955f,
    maxScale: Float = 1.012f,
    minAlpha: Float = 0.80f,
    centerOffsetFraction: Float = 0.45f
): Modifier = composed {
    if (LocalReduceMotion.current) return@composed this
    val scrollState = host.scrollState
    val isScrolling by remember(scrollState) {
        derivedStateOf { scrollState.isScrollInProgress }
    }
    val depthActivity = remember(scrollState) {
        Animatable(if (scrollState.isScrollInProgress) 1f else 0f)
    }
    LaunchedEffect(depthActivity, isScrolling) {
        if (isScrolling) {
            depthActivity.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 120, easing = FastOutSlowInEasing)
            )
        } else {
            depthActivity.animateTo(
                targetValue = 0f,
                animationSpec = tween(durationMillis = 280, easing = FastOutSlowInEasing)
            )
        }
    }
    val bounds = remember { DepthScrollItemBounds() }
    this
        .onGloballyPositioned { coords ->
            bounds.coords = coords
            bounds.heightPx = coords.size.height.toFloat()
            val vp = host.viewportCoords
            if (vp != null && vp.isAttached && coords.isAttached) {
                bounds.baseTopPx = vp.localPositionOf(coords, Offset.Zero).y + scrollState.value
            }
        }
        .graphicsLayer {
            val activity = depthActivity.value
            if (activity <= 0.001f) {
                scaleX = 1f
                scaleY = 1f
                alpha = 1f
                return@graphicsLayer
            }
            val viewportHeight = host.viewportHeightPx
            if (bounds.baseTopPx.isNaN()) {
                val vp = host.viewportCoords
                val c = bounds.coords
                if (vp != null && c != null && vp.isAttached && c.isAttached) {
                    bounds.baseTopPx = vp.localPositionOf(c, Offset.Zero).y + scrollState.value
                }
            }
            if (!bounds.baseTopPx.isNaN() && bounds.heightPx > 1f && viewportHeight > 1f) {
                val scrollY = scrollState.value
                val itemCenterY = (bounds.baseTopPx - scrollY) + bounds.heightPx * 0.5f
                val metrics = computeDepthScrollMetrics(
                    itemCenterY = itemCenterY,
                    viewportHeight = viewportHeight,
                    firstVisibleItemIndex = 0,
                    firstVisibleItemScrollOffset = scrollY,
                    canScrollForward = scrollState.canScrollForward,
                    lastVisibleItemIndex = 0,
                    lastVisibleItemBottom = scrollState.maxValue,
                    totalItemsCount = 1,
                    maxContentBottom = scrollY.toFloat(),
                    minScale = minScale,
                    maxScale = maxScale,
                    minAlpha = minAlpha,
                    centerOffsetFraction = centerOffsetFraction,
                    activity = activity
                )
                scaleX = metrics.scale
                scaleY = metrics.scale
                alpha = metrics.alpha
            } else {
                scaleX = 1f
                scaleY = 1f
                alpha = 1f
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
    if (LocalReduceMotion.current || com.example.ui.theme.LocalExtendedColors.current.disableGradients) {
        return@composed this
    }
    val shimmerColors = remember(alpha) {
        listOf(
            Color.Transparent,
            AuroraPalette.Indigo.copy(alpha = alpha * 0.7f),
            AuroraPalette.Cyan.copy(alpha = alpha),
            AuroraPalette.Violet.copy(alpha = alpha * 0.75f),
            Color.Transparent
        )
    }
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
            colors = shimmerColors,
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
    if (LocalReduceMotion.current || com.example.ui.theme.LocalExtendedColors.current.disableGradients) {
        return@composed this
    }
    val primaryColors = remember(alpha) {
        listOf(
            AuroraPalette.Indigo.copy(alpha = alpha),
            AuroraPalette.Cyan.copy(alpha = alpha * 0.55f),
            Color.Transparent
        )
    }
    val secondaryColors = remember(alpha) {
        listOf(
            AuroraPalette.Violet.copy(alpha = alpha * 0.9f),
            AuroraPalette.Rose.copy(alpha = alpha * 0.45f),
            Color.Transparent
        )
    }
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
                    colors = primaryColors,
                    center = Offset(center.x - size.minDimension * 0.12f, center.y - size.minDimension * 0.08f),
                    radius = baseRadius
                ),
                radius = baseRadius,
                center = center
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = secondaryColors,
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
 * inside a sleek glowing arc ring. Automatically rests cleanly when reduced motion is enabled.
 */
@Composable
fun LiquidColorMergeLoader(
    modifier: Modifier = Modifier,
    size: Dp = 54.dp,
    isDarkSurface: Boolean = true
) {
    val reduceMotion = LocalReduceMotion.current
    val phase: Float
    val arcRotation: Float
    if (reduceMotion) {
        phase = 0.8f
        arcRotation = 45f
    } else {
        val transition = rememberInfiniteTransition(label = "liquid_merge_loader")
        phase = transition.animateFloat(
            initialValue = 0f,
            targetValue = (2f * PI).toFloat(),
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 2200, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "orb_phase"
        ).value
        arcRotation = transition.animateFloat(
            initialValue = 0f,
            targetValue = 360f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 1900, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "ring_rotation"
        ).value
    }

    val extColors = com.example.ui.theme.LocalExtendedColors.current
    val disableGradients = extColors.disableGradients
    val blendMode = if (isDarkSurface) BlendMode.Screen else BlendMode.SrcOver
    val orbAlpha = if (isDarkSurface) 0.78f else 0.62f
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
    val orbColorStops = remember(dropletColors, orbAlpha) {
        dropletColors.map { color ->
            listOf(
                color.copy(alpha = orbAlpha),
                color.copy(alpha = orbAlpha * 0.35f),
                Color.Transparent
            )
        }
    }
    val sweepColors = remember {
        listOf(
            Color.Transparent,
            AuroraPalette.Indigo.copy(alpha = 0.35f),
            AuroraPalette.Cyan,
            AuroraPalette.Violet,
            AuroraPalette.Rose.copy(alpha = 0.85f),
            Color.Transparent
        )
    }
    val coreHighlightColors = remember(isDarkSurface) {
        listOf(
            Color.White.copy(alpha = if (isDarkSurface) 0.75f else 0.4f),
            Color.Transparent
        )
    }

    Canvas(modifier = modifier.size(size)) {
        val center = Offset(this.size.width / 2f, this.size.height / 2f)
        val outerR = this.size.minDimension * 0.46f
        val orbitR = this.size.minDimension * 0.19f
        val strokeW = this.size.minDimension * 0.055f

        if (disableGradients) {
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

        rotate(degrees = arcRotation, pivot = center) {
            drawArc(
                brush = Brush.sweepGradient(colors = sweepColors, center = center),
                startAngle = 0f,
                sweepAngle = 290f,
                useCenter = false,
                topLeft = Offset(center.x - outerR, center.y - outerR),
                size = androidx.compose.ui.geometry.Size(outerR * 2f, outerR * 2f),
                style = Stroke(width = strokeW, cap = StrokeCap.Round)
            )
        }

        orbColorStops.forEachIndexed { index, colors ->
            val offsetAngle = phase + (index * (PI / 2.0)).toFloat()
            val wobble = 0.65f + 0.35f * sin(phase * 2f + index * 1.4f)
            val dx = cos(offsetAngle) * orbitR * wobble
            val dy = sin(offsetAngle * 1.0f + sin(phase + index) * 0.5f) * orbitR * wobble
            val orbCenter = Offset(center.x + dx, center.y + dy)
            val orbRadius = this.size.minDimension * (0.21f + 0.04f * sin(phase * 3f + index))

            drawCircle(
                brush = Brush.radialGradient(
                    colors = colors,
                    center = orbCenter,
                    radius = orbRadius
                ),
                radius = orbRadius,
                center = orbCenter,
                blendMode = blendMode
            )
        }

        drawCircle(
            brush = Brush.radialGradient(
                colors = coreHighlightColors,
                center = center,
                radius = this.size.minDimension * 0.14f
            ),
            radius = this.size.minDimension * 0.14f,
            center = center,
            blendMode = blendMode
        )
    }
}
