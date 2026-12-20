package com.example.ui.screens

import android.app.Activity
import androidx.compose.animation.AnimatedContent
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
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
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
    val brandScale = remember { Animatable(0.84f) }
    val progressAnim = remember { Animatable(0f) }
    val auraBloom = remember { Animatable(0f) }
    var stageIndex by remember { mutableIntStateOf(0) }

    val stages = remember {
        listOf("Loading", "Preparing Hangul", "Ready")
    }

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
    val ringSpin by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "ring_spin"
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

    LaunchedEffect(Unit) {
        launch {
            contentReveal.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 540, easing = FastOutSlowInEasing)
            )
        }
        launch {
            brandScale.animateTo(
                targetValue = 1f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessLow
                )
            )
        }
        launch {
            progressAnim.animateTo(
                targetValue = 0.56f,
                animationSpec = tween(durationMillis = 720, easing = FastOutSlowInEasing)
            )
            stageIndex = 1
            progressAnim.animateTo(
                targetValue = 0.92f,
                animationSpec = tween(durationMillis = 680, easing = FastOutSlowInEasing)
            )
            stageIndex = 2
            progressAnim.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 280, easing = FastOutSlowInEasing)
            )
        }
        delay(1520)
        auraBloom.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 360, easing = FastOutSlowInEasing)
        )
        onFinishSplash()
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

            // Subtle deep obsidian-indigo atmospheric sky wash
            drawRect(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF05050A),
                        Color(0xFF0B0B1B),
                        Color(0xFF101325),
                        Color(0xFF050508)
                    )
                )
            )

            // 5 drifting liquid-color orbs merging via Screen blend mode
            val orbSpecs = listOf(
                Triple(
                    Offset(
                        w * (0.28f + 0.16f * cos(driftPhase)),
                        h * (0.42f + 0.11f * sin(driftPhase * 1.0f))
                    ),
                    w * (0.64f + bloomBoost * 0.4f),
                    AuroraPalette.Indigo.copy(alpha = (0.44f + bloomBoost).coerceAtMost(0.7f))
                ),
                Triple(
                    Offset(
                        w * (0.72f + 0.16f * sin(driftPhase + 1.1f)),
                        h * (0.46f + 0.10f * cos(driftPhase + 0.8f))
                    ),
                    w * (0.62f + bloomBoost * 0.4f),
                    AuroraPalette.Cyan.copy(alpha = (0.38f + bloomBoost).coerceAtMost(0.65f))
                ),
                Triple(
                    Offset(
                        w * (0.50f + 0.18f * cos(driftPhase + 2.4f)),
                        h * (0.56f + 0.08f * sin(driftPhase * 2f + 0.5f))
                    ),
                    w * (0.58f + bloomBoost * 0.35f),
                    AuroraPalette.Violet.copy(alpha = (0.40f + bloomBoost).coerceAtMost(0.66f))
                ),
                Triple(
                    Offset(
                        w * (0.60f + 0.15f * sin(driftPhase + 3.6f)),
                        h * (0.68f + 0.06f * cos(driftPhase + 2.0f))
                    ),
                    w * (0.50f + bloomBoost * 0.3f),
                    AuroraPalette.Rose.copy(alpha = (0.30f + bloomBoost * 0.8f).coerceAtMost(0.55f))
                ),
                Triple(
                    Offset(
                        w * (0.44f + 0.12f * cos(driftPhase + 4.8f)),
                        h * (0.74f + 0.05f * sin(driftPhase + 1.7f))
                    ),
                    w * (0.42f + bloomBoost * 0.3f),
                    AuroraPalette.SoftGold.copy(alpha = (0.18f + bloomBoost * 0.5f).coerceAtMost(0.36f))
                )
            )

            orbSpecs.forEach { (center, radius, color) ->
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(color, color.copy(alpha = color.alpha * 0.32f), Color.Transparent),
                        center = center,
                        radius = radius
                    ),
                    radius = radius,
                    center = center,
                    blendMode = BlendMode.Screen
                )
            }

            // Rising twilight dust motes
            motes.forEach { mote ->
                val yTravel = ((driftPhase / (2f * PI.toFloat())) * mote.speed + mote.phaseOffset) % 1f
                val mx = w * (mote.xFraction + 0.018f * sin(driftPhase + mote.phaseOffset * 2f))
                val my = h * (mote.baseYFraction - yTravel * 0.24f)
                val twinkle = 0.28f + 0.62f * ((sin(driftPhase * 2f + mote.phaseOffset * 3f) + 1f) * 0.5f)
                drawCircle(
                    color = mote.color.copy(alpha = twinkle * contentReveal.value),
                    radius = mote.radiusDp.dp.toPx(),
                    center = Offset(mx, my),
                    blendMode = BlendMode.Screen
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

        // Subtle vignette so the brand mark pops cleanly
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawRect(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color(0x8805050A),
                        Color(0x2205050A),
                        Color(0xAA050508)
                    )
                )
            )
        }

        // 3. Center Emblem + Color-Merge Wordmark + Glowing Progress Beam
        Column(
            modifier = Modifier
                .align(Alignment.Center)
                .navigationBarsPadding()
                .padding(bottom = 76.dp)
                .graphicsLayer {
                    val reveal = contentReveal.value
                    val exitFade = 1f - auraBloom.value * 0.85f
                    alpha = (reveal * exitFade).coerceIn(0f, 1f)
                    val s = brandScale.value + auraBloom.value * 0.09f
                    scaleX = s
                    scaleY = s
                    translationY = (1f - reveal) * 28.dp.toPx() - auraBloom.value * 18.dp.toPx()
                },
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // Glowing Liquid Color-Merge Crest Ring
            Box(
                modifier = Modifier.size(88.dp),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val center = Offset(size.width / 2f, size.height / 2f)
                    val r = size.minDimension * 0.44f

                    // Soft radial core glow behind emblem
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                AuroraPalette.Indigo.copy(alpha = 0.38f),
                                AuroraPalette.Cyan.copy(alpha = 0.22f),
                                Color.Transparent
                            ),
                            center = center,
                            radius = size.minDimension * 0.62f
                        ),
                        radius = size.minDimension * 0.62f,
                        center = center,
                        blendMode = BlendMode.Screen
                    )

                    // Spinning merged-color halo ring
                    rotate(degrees = ringSpin, pivot = center) {
                        drawCircle(
                            brush = Brush.sweepGradient(
                                colors = listOf(
                                    AuroraPalette.Indigo,
                                    AuroraPalette.Cyan,
                                    AuroraPalette.Violet,
                                    AuroraPalette.Rose,
                                    AuroraPalette.SoftGold,
                                    AuroraPalette.Indigo
                                ),
                                center = center
                            ),
                            radius = r,
                            center = center,
                            style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round)
                        )
                    }

                    // Inner subtle glass backing
                    drawCircle(
                        color = Color(0xCC0D0E16),
                        radius = r - 3.dp.toPx(),
                        center = center
                    )
                }

                Text(
                    text = "한",
                    fontSize = 32.sp,
                    fontWeight = FontWeight.Bold,
                    style = TextStyle(
                        brush = Brush.linearGradient(
                            colors = listOf(
                                Color.White,
                                AuroraPalette.Cyan,
                                AuroraPalette.Violet,
                                Color.White
                            ),
                            start = Offset(shimmerShift * 140f, 0f),
                            end = Offset((shimmerShift + 0.9f) * 140f, 120f)
                        )
                    )
                )
            }

            Spacer(modifier = Modifier.height(22.dp))

            // Shimmering Brand Wordmark
            Text(
                text = "Yaru",
                fontSize = 34.sp,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = (1.5f + (1f - contentReveal.value) * 6f).sp,
                style = TextStyle(
                    brush = Brush.linearGradient(
                        colors = listOf(
                            Color(0xFFFFFFFF),
                            Color(0xFFC4B5FD),
                            Color(0xFF67E8F9),
                            Color(0xFFFDA4AF),
                            Color(0xFFFFFFFF)
                        ),
                        start = Offset(shimmerShift * 260f - 80f, 0f),
                        end = Offset(shimmerShift * 260f + 180f, 40f)
                    )
                )
            )

            Spacer(modifier = Modifier.height(8.dp))

            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(Color(0x33FFFFFF))
                    .border(
                        width = 1.dp,
                        brush = Brush.horizontalGradient(
                            colors = listOf(
                                AuroraPalette.Indigo.copy(alpha = 0.65f),
                                AuroraPalette.Cyan.copy(alpha = 0.65f),
                                AuroraPalette.Rose.copy(alpha = 0.55f)
                            )
                        ),
                        shape = RoundedCornerShape(50)
                    )
                    .padding(horizontal = 14.dp, vertical = 4.dp)
            ) {
                Text(
                    text = "한국어 · नेपाली",
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 0.8.sp,
                    color = Color(0xFFE4E4F0)
                )
            }

            Spacer(modifier = Modifier.height(34.dp))

            // Sleek Glowing Color-Merge Progress Beam
            Canvas(
                modifier = Modifier
                    .width(196.dp)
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

                // Soft bloom under progress fill
                drawRoundRect(
                    brush = beamBrush,
                    size = Size(fillW, trackH * 1.9f),
                    topLeft = Offset(0f, -trackH * 0.45f),
                    cornerRadius = CornerRadius(trackH, trackH),
                    alpha = 0.32f,
                    blendMode = BlendMode.Screen
                )

                drawRoundRect(
                    brush = beamBrush,
                    size = Size(fillW, trackH),
                    cornerRadius = corner
                )

                // Bright spark head at progress tip
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color.White, AuroraPalette.Cyan.copy(alpha = 0.55f), Color.Transparent),
                        center = Offset(fillW - trackH / 2f, trackH / 2f),
                        radius = trackH * 2.2f
                    ),
                    radius = trackH * 2.2f,
                    center = Offset(fillW - trackH / 2f, trackH / 2f),
                    blendMode = BlendMode.Screen
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            AnimatedContent(
                targetState = stages[stageIndex],
                transitionSpec = {
                    (fadeIn(tween(240)) + slideInVertically(tween(240)) { it / 2 })
                        .togetherWith(fadeOut(tween(160)) + slideOutVertically(tween(160)) { -it / 2 })
                },
                label = "splash_stage_text"
            ) { label ->
                Text(
                    text = label,
                    fontSize = 12.5.sp,
                    fontWeight = FontWeight.Medium,
                    letterSpacing = 0.9.sp,
                    color = Color(0xFFC8CAD8)
                )
            }
        }
    }
}
