package com.example.ui.screens

import android.app.Activity
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat
import com.example.R
import com.example.ui.components.AuroraPalette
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
fun SplashScreen(
    onFinishSplash: () -> Unit,
    modifier: Modifier = Modifier
) {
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
            StarMote(0.88f, 0.75f, 1.9f, 0.44f, 0.5f, Color.White),
            StarMote(0.19f, 0.40f, 1.4f, 0.27f, 4.0f, AuroraPalette.Violet),
            StarMote(0.74f, 0.38f, 1.5f, 0.29f, 2.1f, AuroraPalette.SoftGold),
            StarMote(0.52f, 0.30f, 1.6f, 0.25f, 5.2f, Color.White),
            StarMote(0.41f, 0.48f, 1.8f, 0.33f, 3.7f, AuroraPalette.Cyan)
        )
    }

    val infiniteTransition = rememberInfiniteTransition(label = "splash_aurora_loop")
    val driftPhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 5600, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "drift_phase"
    )
    val shimmerShift by infiniteTransition.animateFloat(
        initialValue = -0.3f,
        targetValue = 1.3f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "shimmer_shift"
    )

    val view = LocalView.current
    if (!view.isInEditMode) {
        DisposableEffect(view) {
            val window = (view.context as? Activity)?.window
            val controller = window?.let { WindowCompat.getInsetsController(it, view) }
            val prevLightStatus = controller?.isAppearanceLightStatusBars
            val prevLightNav = controller?.isAppearanceLightNavigationBars
            controller?.isAppearanceLightStatusBars = false
            controller?.isAppearanceLightNavigationBars = false
            onDispose {
                if (prevLightStatus != null) controller.isAppearanceLightStatusBars = prevLightStatus
                if (prevLightNav != null) controller.isAppearanceLightNavigationBars = prevLightNav
            }
        }
    }

    val skyBrush = remember {
        Brush.verticalGradient(
            colors = listOf(
                Color(0xFF05050A),
                Color(0xFF0B0B1B),
                Color(0xFF101325),
                Color(0xFF050508)
            )
        )
    }
    val vignetteBrush = remember {
        Brush.verticalGradient(
            colors = listOf(
                Color(0x8805050A),
                Color(0x2205050A),
                Color(0xAA050508)
            )
        )
    }
    val orbBrushes = remember {
        listOf(
            AuroraPalette.Indigo,
            AuroraPalette.Cyan,
            AuroraPalette.Violet,
            AuroraPalette.Rose,
            AuroraPalette.SoftGold
        ).map { baseColor ->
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

    LaunchedEffect(Unit) {
        launch {
            contentReveal.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 280, easing = FastOutSlowInEasing)
            )
        }
        launch {
            progressAnim.animateTo(
                targetValue = 0.68f,
                animationSpec = tween(durationMillis = 320, easing = FastOutSlowInEasing)
            )
            progressAnim.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 300, easing = FastOutSlowInEasing)
            )
        }
        delay(620)
        auraBloom.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 190, easing = FastOutSlowInEasing)
        )
        onFinishSplash()
    }

    val extSplash = com.example.ui.theme.LocalExtendedColors.current
    if (extSplash.disableGradients) {
        val bgColor = androidx.compose.material3.MaterialTheme.colorScheme.background
        val fgColor = androidx.compose.material3.MaterialTheme.colorScheme.onBackground
        val flatColors = if (extSplash.accentPalette.isNotEmpty()) {
            extSplash.accentPalette
        } else {
            listOf(androidx.compose.material3.MaterialTheme.colorScheme.primary)
        }
        Box(
            modifier = modifier
                .fillMaxSize()
                .background(bgColor)
                .testTag("splash_screen_root"),
            contentAlignment = Alignment.Center
        ) {
            Column(
                modifier = Modifier.navigationBarsPadding(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Canvas(
                    modifier = Modifier
                        .width(204.dp)
                        .height(8.dp)
                ) {
                    val trackH = size.height
                    val corner = CornerRadius(trackH / 2f, trackH / 2f)
                    drawRoundRect(
                        color = fgColor.copy(alpha = 0.12f),
                        size = Size(size.width, trackH),
                        cornerRadius = corner
                    )
                    val totalFillW = size.width * progressAnim.value.coerceIn(0f, 1f)
                    val segW = totalFillW / flatColors.size.coerceAtLeast(1)
                    flatColors.forEachIndexed { idx, segColor ->
                        drawRect(
                            color = segColor,
                            topLeft = Offset(idx * segW, 0f),
                            size = Size(segW + 0.5f, trackH)
                        )
                    }
                }
                Text(
                    text = "Loading...",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 0.9.sp,
                    color = fgColor.copy(alpha = 0.72f)
                )
            }
        }
        return
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFF050508))
            .testTag("splash_screen_root")
    ) {
        // 1. Living Color-Merge Aurora Sky behind mountains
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

            // Orb 0: Indigo
            withTransform({
                translate(w * (0.28f + 0.16f * cos(driftPhase)), h * (0.42f + 0.11f * sin(driftPhase * 1.0f)))
                val r = w * (0.64f + bloomBoost * 0.4f)
                scale(r, r, Offset.Zero)
            }) {
                drawCircle(brush = orbBrushes[0], radius = 1f, center = Offset.Zero, alpha = (0.44f + bloomBoost).coerceAtMost(0.7f))
            }

            // Orb 1: Cyan
            withTransform({
                translate(w * (0.72f + 0.16f * sin(driftPhase + 1.1f)), h * (0.46f + 0.10f * cos(driftPhase + 0.8f)))
                val r = w * (0.62f + bloomBoost * 0.4f)
                scale(r, r, Offset.Zero)
            }) {
                drawCircle(brush = orbBrushes[1], radius = 1f, center = Offset.Zero, alpha = (0.38f + bloomBoost).coerceAtMost(0.65f))
            }

            // Orb 2: Violet
            withTransform({
                translate(w * (0.50f + 0.18f * cos(driftPhase + 2.4f)), h * (0.56f + 0.08f * sin(driftPhase * 2f + 0.5f)))
                val r = w * (0.58f + bloomBoost * 0.35f)
                scale(r, r, Offset.Zero)
            }) {
                drawCircle(brush = orbBrushes[2], radius = 1f, center = Offset.Zero, alpha = (0.40f + bloomBoost).coerceAtMost(0.66f))
            }

            // Orb 3: Rose
            withTransform({
                translate(w * (0.60f + 0.15f * sin(driftPhase + 3.6f)), h * (0.68f + 0.06f * cos(driftPhase + 2.0f)))
                val r = w * (0.50f + bloomBoost * 0.3f)
                scale(r, r, Offset.Zero)
            }) {
                drawCircle(brush = orbBrushes[3], radius = 1f, center = Offset.Zero, alpha = (0.30f + bloomBoost * 0.8f).coerceAtMost(0.55f))
            }

            // Orb 4: SoftGold
            withTransform({
                translate(w * (0.44f + 0.12f * cos(driftPhase + 4.8f)), h * (0.74f + 0.05f * sin(driftPhase + 1.7f)))
                val r = w * (0.42f + bloomBoost * 0.3f)
                scale(r, r, Offset.Zero)
            }) {
                drawCircle(brush = orbBrushes[4], radius = 1f, center = Offset.Zero, alpha = (0.18f + bloomBoost * 0.5f).coerceAtMost(0.36f))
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

        // 2. Monochrome Mountain Silhouette blended smoothly into the glowing color-merge sky
        Image(
            painter = painterResource(id = R.drawable.splash_mountains),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            alignment = Alignment.BottomCenter,
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    alpha = 0.66f
                    val s = 1f + auraBloom.value * 0.05f
                    scaleX = s
                    scaleY = s
                }
        )

        // Subtle vignette
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawRect(brush = vignetteBrush)
        }

        // 3. Glowing Progress Beam + Loading Text Only (no logo, no title/subtitle text)
        Column(
            modifier = Modifier
                .align(Alignment.Center)
                .navigationBarsPadding()
                .padding(top = 48.dp)
                .graphicsLayer {
                    val reveal = contentReveal.value
                    val exitFade = 1f - auraBloom.value * 0.85f
                    alpha = (reveal * exitFade).coerceIn(0f, 1f)
                    translationY = (1f - reveal) * 20.dp.toPx() - auraBloom.value * 14.dp.toPx()
                },
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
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
                    colors = listOf(
                        AuroraPalette.Indigo,
                        AuroraPalette.Violet,
                        AuroraPalette.Rose,
                        AuroraPalette.Cyan
                    ),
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
                    drawCircle(
                        brush = sparkBrush,
                        radius = 1f,
                        center = Offset.Zero
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = "Loading...",
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium,
                letterSpacing = 0.9.sp,
                color = Color(0xFFD6D8E4)
            )
        }
    }
}
