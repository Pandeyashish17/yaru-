package com.example.ui.screens

import android.app.Activity
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.AppBrandingStore
import com.example.data.AppLogoOption
import com.example.data.WallpaperRepository
import com.example.ui.components.AuroraPalette
import com.example.ui.components.LocalReduceMotion
import com.example.ui.components.WallpaperBackground
import com.example.ui.theme.LocalExtendedColors
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private data class StarMote(
    val xFraction: Float,
    val baseYFraction: Float,
    val radiusDp: Float,
    val speed: Float,
    val phaseOffset: Float,
    val color: Color
)

@Composable
fun AppLogoBadge(
    logo: AppLogoOption,
    size: Dp,
    cornerRadius: Dp = size * 0.24f,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(cornerRadius),
        color = logo.bgColor,
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.14f)),
        modifier = modifier.size(size)
    ) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Image(
                painter = painterResource(id = logo.previewRes),
                contentDescription = logo.title,
                contentScale = if (logo.isRasterFullBleed) ContentScale.Crop else ContentScale.Fit,
                modifier = if (logo.isRasterFullBleed) {
                    Modifier
                        .fillMaxSize()
                        .clip(RoundedCornerShape(cornerRadius))
                } else {
                    Modifier.fillMaxSize()
                }
            )
        }
    }
}

@Composable
fun SplashScreen(
    onFinishSplash: () -> Unit,
    modifier: Modifier = Modifier,
    durationMs: Long = 620L,
    previewLogoId: String? = null,
    previewSceneId: String? = null,
    previewIconId: String? = null
) {
    val context = LocalContext.current
    LaunchedEffect(context) { AppBrandingStore.init(context) }

    val savedLogoId by AppBrandingStore.selectedLogoId.collectAsStateWithLifecycle()
    val savedSceneId by AppBrandingStore.selectedSplashSceneId.collectAsStateWithLifecycle()
    val savedIconId by AppBrandingStore.selectedSplashIconId.collectAsStateWithLifecycle()

    val activeLogoId = previewLogoId ?: savedLogoId
    val activeScene = AppBrandingStore.resolveScene(context, previewSceneId ?: savedSceneId)
    val customBgVersion = WallpaperRepository.getCustomBackgroundVersion(context)
    val wpTheme = activeScene.wallpaperTheme
    val activeSplashLogo = AppBrandingStore.resolveSplashLogo(
        logoId = activeLogoId,
        splashIconId = previewIconId ?: savedIconId
    )

    val extSplash = LocalExtendedColors.current
    val isMinimalThemeScene = activeScene.id == "minimal_theme"
    val isLightSplash = when {
        isMinimalThemeScene -> !extSplash.isDark
        wpTheme != null -> wpTheme.isDarkText
        activeScene.id == "cream_paper" -> true
        else -> false
    }
    val effectiveBgColor = if (isMinimalThemeScene) {
        MaterialTheme.colorScheme.background
    } else {
        activeScene.bgColor
    }
    val effectiveFgColor = when {
        isMinimalThemeScene -> MaterialTheme.colorScheme.onBackground
        wpTheme != null -> wpTheme.composeTextColor
        else -> activeScene.fgColor
    }
    val useFlatProgress = extSplash.disableGradients || activeScene.id != "aurora_mountains"

    val contentReveal = remember { Animatable(0f) }
    val progressAnim = remember { Animatable(0f) }
    val auraBloom = remember { Animatable(0f) }

    val motes = remember {
        listOf(
            StarMote(0.14f, 0.72f, 2.2f, 0.42f, 0.1f, AuroraPalette.Cyan),
            StarMote(0.24f, 0.54f, 1.8f, 0.31f, 1.2f, Color.White),
            StarMote(0.35f, 0.66f, 2.6f, 0.38f, 2.3f, AuroraPalette.Violet),
            StarMote(0.47f, 0.78f, 2.0f, 0.46f, 0.7f, AuroraPalette.SoftGold),
            StarMote(0.58f, 0.60f, 2.4f, 0.34f, 3.1f, AuroraPalette.Indigo),
            StarMote(0.69f, 0.70f, 1.7f, 0.49f, 1.9f, AuroraPalette.Rose),
            StarMote(0.79f, 0.56f, 2.3f, 0.36f, 2.8f, AuroraPalette.Cyan),
            StarMote(0.88f, 0.75f, 1.9f, 0.44f, 0.5f, Color.White)
        )
    }

    val reduceMotion = LocalReduceMotion.current
    val runAuroraLoop = !reduceMotion && wpTheme == null && activeScene.useAuroraOrbs && !extSplash.disableGradients
    val driftPhase: Float
    val shimmerShift: Float
    if (runAuroraLoop) {
        val infiniteTransition = rememberInfiniteTransition(label = "splash_aurora_loop")
        driftPhase = infiniteTransition.animateFloat(
            initialValue = 0f,
            targetValue = (2f * PI).toFloat(),
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 5600, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "drift_phase"
        ).value
        shimmerShift = infiniteTransition.animateFloat(
            initialValue = -0.3f,
            targetValue = 1.3f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 2200, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "shimmer_shift"
        ).value
    } else {
        driftPhase = 0f
        shimmerShift = 0.2f
    }

    val view = LocalView.current
    if (!view.isInEditMode) {
        DisposableEffect(view, isLightSplash) {
            val window = (view.context as? Activity)?.window
            val controller = window?.let { WindowCompat.getInsetsController(it, view) }
            val prevLightStatus = controller?.isAppearanceLightStatusBars
            val prevLightNav = controller?.isAppearanceLightNavigationBars
            controller?.isAppearanceLightStatusBars = isLightSplash
            controller?.isAppearanceLightNavigationBars = isLightSplash
            onDispose {
                if (prevLightStatus != null) controller.isAppearanceLightStatusBars = prevLightStatus
                if (prevLightNav != null) controller.isAppearanceLightNavigationBars = prevLightNav
            }
        }
    }

    val skyBrush = remember {
        Brush.verticalGradient(
            colors = listOf(Color(0xFF05050A), Color(0xFF0B0B1B), Color(0xFF101325), Color(0xFF050508))
        )
    }
    val vignetteBrush = remember {
        Brush.verticalGradient(
            colors = listOf(Color(0x8805050A), Color(0x2205050A), Color(0xAA050508))
        )
    }
    val orbBrushes = remember {
        listOf(AuroraPalette.Indigo, AuroraPalette.Cyan, AuroraPalette.Violet, AuroraPalette.Rose, AuroraPalette.SoftGold)
            .map { baseColor ->
                Brush.radialGradient(
                    colors = listOf(baseColor, baseColor.copy(alpha = 0.30f), Color.Transparent),
                    center = Offset.Zero,
                    radius = 1f
                )
            }
    }
    val sparkBrush = remember {
        Brush.radialGradient(
            colors = listOf(Color.White, AuroraPalette.Cyan.copy(alpha = 0.55f), Color.Transparent),
            center = Offset.Zero,
            radius = 1f
        )
    }

    val beamColors = remember {
        listOf(AuroraPalette.Indigo, AuroraPalette.Violet, AuroraPalette.Rose, AuroraPalette.Cyan)
    }

    LaunchedEffect(durationMs, reduceMotion) {
        launch {
            if (reduceMotion) {
                contentReveal.snapTo(1f)
            } else {
                contentReveal.animateTo(
                    targetValue = 1f,
                    animationSpec = tween(durationMillis = 280, easing = FastOutSlowInEasing)
                )
            }
        }
        launch {
            val half = (durationMs * 0.52f).toInt().coerceAtLeast(180)
            if (reduceMotion) {
                progressAnim.animateTo(
                    targetValue = 1f,
                    animationSpec = tween(durationMillis = durationMs.toInt().coerceAtLeast(120), easing = LinearEasing)
                )
            } else {
                progressAnim.animateTo(
                    targetValue = 0.68f,
                    animationSpec = tween(durationMillis = half, easing = FastOutSlowInEasing)
                )
                progressAnim.animateTo(
                    targetValue = 1f,
                    animationSpec = tween(durationMillis = half, easing = FastOutSlowInEasing)
                )
            }
        }
        delay(durationMs)
        if (!reduceMotion) {
            auraBloom.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 190, easing = FastOutSlowInEasing)
            )
        }
        onFinishSplash()
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(effectiveBgColor)
            .testTag("splash_screen_root")
    ) {
        if (wpTheme != null) {
            WallpaperBackground(
                theme = wpTheme,
                customBgVersion = customBgVersion,
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        val s = 1f + auraBloom.value * 0.05f
                        scaleX = s
                        scaleY = s
                    }
            )
        } else {
            if (activeScene.useAuroraOrbs && !extSplash.disableGradients) {
                Canvas(
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer {
                            val scale = 1f + auraBloom.value * 0.24f
                            scaleX = scale
                            scaleY = scale
                        }
                ) {
                    val w = size.width
                    val h = size.height
                    val bloomBoost = auraBloom.value * 0.25f
                    drawRect(brush = skyBrush)

                    withTransform({
                        translate(w * (0.28f + 0.16f * cos(driftPhase)), h * (0.42f + 0.11f * sin(driftPhase)))
                        val r = w * (0.64f + bloomBoost * 0.4f)
                        scale(r, r, Offset.Zero)
                    }) {
                        drawCircle(brush = orbBrushes[0], radius = 1f, center = Offset.Zero, alpha = (0.44f + bloomBoost).coerceAtMost(0.7f))
                    }
                    withTransform({
                        translate(w * (0.72f + 0.16f * sin(driftPhase + 1.1f)), h * (0.46f + 0.10f * cos(driftPhase + 0.8f)))
                        val r = w * (0.62f + bloomBoost * 0.4f)
                        scale(r, r, Offset.Zero)
                    }) {
                        drawCircle(brush = orbBrushes[1], radius = 1f, center = Offset.Zero, alpha = (0.38f + bloomBoost).coerceAtMost(0.65f))
                    }
                    withTransform({
                        translate(w * (0.50f + 0.18f * cos(driftPhase + 2.4f)), h * (0.56f + 0.08f * sin(driftPhase * 2f + 0.5f)))
                        val r = w * (0.58f + bloomBoost * 0.35f)
                        scale(r, r, Offset.Zero)
                    }) {
                        drawCircle(brush = orbBrushes[2], radius = 1f, center = Offset.Zero, alpha = (0.40f + bloomBoost).coerceAtMost(0.66f))
                    }

                    motes.forEach { mote ->
                        val yTravel = ((driftPhase / (2f * PI.toFloat())) * mote.speed + mote.phaseOffset) % 1f
                        val mx = w * (mote.xFraction + 0.018f * sin(driftPhase + mote.phaseOffset * 2f))
                        val my = h * (mote.baseYFraction - yTravel * 0.24f)
                        val twinkle = 0.28f + 0.62f * ((sin(driftPhase * 2f + mote.phaseOffset * 3f) + 1f) * 0.5f)
                        drawCircle(
                            color = mote.color.copy(alpha = twinkle * contentReveal.value),
                            radius = mote.radiusDp.dp.toPx(),
                            center = Offset(mx, my)
                        )
                    }
                }
            }

            activeScene.bgImageRes?.let { resId ->
                Image(
                    painter = painterResource(id = resId),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    alignment = Alignment.BottomCenter,
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer {
                            alpha = if (activeScene.useAuroraOrbs) 0.72f else 0.88f
                            val s = 1f + auraBloom.value * 0.05f
                            scaleX = s
                            scaleY = s
                        }
                )
                if (activeScene.useAuroraOrbs && !extSplash.disableGradients) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        drawRect(brush = vignetteBrush)
                    }
                } else {
                    // Flat scrim for crisp legibility on photo/mountain scenes
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color.Black.copy(alpha = if (activeScene.useAuroraOrbs) 0.24f else 0.38f))
                    )
                }
            }
        }

        Column(
            modifier = Modifier
                .align(Alignment.Center)
                .navigationBarsPadding()
                .padding(horizontal = 24.dp)
                .graphicsLayer {
                    val reveal = contentReveal.value
                    val exitFade = 1f - auraBloom.value * 0.85f
                    alpha = (reveal * exitFade).coerceIn(0f, 1f)
                    translationY = (1f - reveal) * 18.dp.toPx() - auraBloom.value * 14.dp.toPx()
                },
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            if (activeSplashLogo != null) {
                AppLogoBadge(
                    logo = activeSplashLogo,
                    size = 96.dp,
                    cornerRadius = 24.dp
                )
                Spacer(modifier = Modifier.height(26.dp))
            }

            if (useFlatProgress) {
                val flatColors = if (extSplash.disableGradients && extSplash.accentPalette.isNotEmpty()) {
                    extSplash.accentPalette
                } else {
                    listOf(activeScene.accentColor)
                }
                Canvas(
                    modifier = Modifier
                        .width(204.dp)
                        .height(7.dp)
                ) {
                    val trackH = size.height
                    val corner = CornerRadius(trackH / 2f, trackH / 2f)
                    drawRoundRect(
                        color = effectiveFgColor.copy(alpha = 0.18f),
                        size = Size(size.width, trackH),
                        cornerRadius = corner
                    )
                    val totalFillW = (size.width * progressAnim.value.coerceIn(0f, 1f)).coerceAtLeast(trackH)
                    val segW = totalFillW / flatColors.size.coerceAtLeast(1)
                    flatColors.forEachIndexed { idx, segColor ->
                        drawRoundRect(
                            color = segColor,
                            topLeft = Offset(idx * segW, 0f),
                            size = Size(segW + 0.5f, trackH),
                            cornerRadius = if (flatColors.size == 1) corner else CornerRadius.Zero
                        )
                    }
                }
            } else {
                Canvas(
                    modifier = Modifier
                        .width(204.dp)
                        .height(6.dp)
                ) {
                    val trackH = size.height
                    val fillW = (size.width * progressAnim.value.coerceIn(0f, 1f)).coerceAtLeast(trackH)
                    val corner = CornerRadius(trackH / 2f, trackH / 2f)

                    drawRoundRect(
                        color = Color(0x2EFFFFFF),
                        size = Size(size.width, trackH),
                        cornerRadius = corner
                    )

                    val beamBrush = Brush.horizontalGradient(
                        colors = beamColors,
                        startX = shimmerShift * size.width * 0.4f - 40f,
                        endX = size.width + shimmerShift * size.width * 0.3f
                    )

                    drawRoundRect(
                        brush = beamBrush,
                        size = Size(fillW, trackH * 1.9f),
                        topLeft = Offset(0f, -trackH * 0.45f),
                        cornerRadius = CornerRadius(trackH, trackH),
                        alpha = 0.28f
                    )
                    drawRoundRect(
                        brush = beamBrush,
                        size = Size(fillW, trackH),
                        cornerRadius = corner
                    )
                    withTransform({
                        translate(fillW - trackH / 2f, trackH / 2f)
                        val sparkRadius = trackH * 2.2f
                        scale(sparkRadius, sparkRadius, Offset.Zero)
                    }) {
                        drawCircle(brush = sparkBrush, radius = 1f, center = Offset.Zero)
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = "Loading...",
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium,
                letterSpacing = 0.9.sp,
                color = effectiveFgColor.copy(alpha = 0.78f)
            )
        }
    }
}
