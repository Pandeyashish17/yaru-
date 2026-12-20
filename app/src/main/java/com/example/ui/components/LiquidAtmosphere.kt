package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.example.R
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private data class WaterRipple(
    val id: Long,
    val center: Offset,
    val createdAtMs: Long
)

private data class WaterBubble(
    val xFrac: Float,
    val yOffset: Float,
    val radiusDp: Float,
    val speed: Float,
    val wobblePhase: Float
)

/**
 * Full-strength atmospheric monochrome liquid-water backdrop for hub screens (Home, Library, Search).
 * Preserves the signature monochrome palette while adding living depth:
 * - soft monochrome mountain horizon silhouette (echoing the splash screen)
 * - drifting morphing liquid-ink & pearl water orbs
 * - 3 layered flowing sine-wave water tides with luminous crests
 * - drifting moonlight caustic light ribbons
 * - subtle rising water micro-bubbles
 */
@Composable
fun LiquidWaterBackdrop(
    isDark: Boolean,
    modifier: Modifier = Modifier,
    showMountains: Boolean = true
) {
    val transition = rememberInfiniteTransition(label = "liquid_water_backdrop")
    val wavePhase by transition.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 12000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "wave_phase"
    )
    val blobPhase by transition.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 16000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "blob_phase"
    )

    val bubbles = remember {
        listOf(
            WaterBubble(0.10f, 0.12f, 2.2f, 0.55f, 0.4f),
            WaterBubble(0.22f, 0.65f, 3.0f, 0.38f, 1.7f),
            WaterBubble(0.36f, 0.30f, 1.8f, 0.64f, 2.5f),
            WaterBubble(0.49f, 0.82f, 2.6f, 0.45f, 0.9f),
            WaterBubble(0.63f, 0.48f, 2.0f, 0.58f, 3.2f),
            WaterBubble(0.76f, 0.18f, 3.2f, 0.34f, 1.1f),
            WaterBubble(0.88f, 0.72f, 1.9f, 0.62f, 2.8f),
            WaterBubble(0.17f, 0.91f, 2.4f, 0.41f, 4.1f),
            WaterBubble(0.55f, 0.06f, 1.7f, 0.52f, 5.0f),
            WaterBubble(0.81f, 0.44f, 2.5f, 0.47f, 3.9f)
        )
    }

    val invertedLightFilter = remember {
        ColorFilter.colorMatrix(
            ColorMatrix(
                floatArrayOf(
                    -1f, 0f, 0f, 0f, 255f,
                    0f, -1f, 0f, 0f, 255f,
                    0f, 0f, -1f, 0f, 255f,
                    0f, 0f, 0f, 1f, 0f
                )
            )
        )
    }

    val baseBgTop = if (isDark) Color(0xFF0A0A0E) else Color(0xFFF3F4F8)
    val baseBgMid = if (isDark) Color(0xFF101118) else Color(0xFFFAFAFC)
    val baseBgBot = if (isDark) Color(0xFF0D0E14) else Color(0xFFECEEF5)

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(listOf(baseBgTop, baseBgMid, baseBgBot))
            )
    ) {
        if (showMountains) {
            Image(
                painter = painterResource(id = R.drawable.splash_mountains),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                alignment = Alignment.BottomCenter,
                colorFilter = if (isDark) null else invertedLightFilter,
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        alpha = if (isDark) 0.24f else 0.08f
                    }
            )
        }

        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val blend = if (isDark) BlendMode.Screen else BlendMode.Multiply

            // 1. Drifting liquid-ink / moonlight water metaball glows
            val orbSpecs = if (isDark) {
                listOf(
                    Triple(
                        Offset(w * (0.20f + 0.16f * cos(blobPhase)), h * (0.18f + 0.09f * sin(blobPhase))),
                        w * 0.68f,
                        Color(0xFF94A3B8).copy(alpha = 0.16f)
                    ),
                    Triple(
                        Offset(w * (0.82f + 0.15f * sin(blobPhase + 1.4f)), h * (0.34f + 0.11f * cos(blobPhase + 0.7f))),
                        w * 0.74f,
                        Color(0xFF64748B).copy(alpha = 0.17f)
                    ),
                    Triple(
                        Offset(w * (0.42f + 0.20f * cos(blobPhase + 2.6f)), h * (0.58f + 0.09f * sin(blobPhase * 2f))),
                        w * 0.66f,
                        Color(0xFFCBD5E1).copy(alpha = 0.11f)
                    ),
                    Triple(
                        Offset(w * (0.72f + 0.18f * sin(blobPhase + 3.9f)), h * (0.82f + 0.07f * cos(blobPhase + 1.8f))),
                        w * 0.62f,
                        Color(0xFF818CF8).copy(alpha = 0.10f)
                    ),
                    Triple(
                        Offset(w * (0.26f + 0.15f * sin(blobPhase + 5.1f)), h * (0.78f + 0.08f * cos(blobPhase + 3.1f))),
                        w * 0.56f,
                        Color(0xFF38BDF8).copy(alpha = 0.08f)
                    )
                )
            } else {
                listOf(
                    Triple(
                        Offset(w * (0.20f + 0.16f * cos(blobPhase)), h * (0.20f + 0.09f * sin(blobPhase))),
                        w * 0.68f,
                        Color(0xFFCBD5E1).copy(alpha = 0.28f)
                    ),
                    Triple(
                        Offset(w * (0.82f + 0.15f * sin(blobPhase + 1.4f)), h * (0.36f + 0.11f * cos(blobPhase + 0.7f))),
                        w * 0.72f,
                        Color(0xFF94A3B8).copy(alpha = 0.20f)
                    ),
                    Triple(
                        Offset(w * (0.46f + 0.20f * cos(blobPhase + 2.6f)), h * (0.64f + 0.09f * sin(blobPhase * 2f))),
                        w * 0.66f,
                        Color(0xFFE2E8F0).copy(alpha = 0.34f)
                    ),
                    Triple(
                        Offset(w * (0.74f + 0.16f * sin(blobPhase + 3.9f)), h * (0.86f + 0.06f * cos(blobPhase + 1.8f))),
                        w * 0.58f,
                        Color(0xFFC7D2FE).copy(alpha = 0.18f)
                    )
                )
            }

            orbSpecs.forEach { (center, radius, color) ->
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(color, color.copy(alpha = color.alpha * 0.35f), Color.Transparent),
                        center = center,
                        radius = radius
                    ),
                    radius = radius,
                    center = center,
                    blendMode = blend
                )
            }

            // 2. Drifting diagonal water caustic ribbons
            val causticColor = if (isDark) Color(0xFFFFFFFF).copy(alpha = 0.045f) else Color(0xFF64748B).copy(alpha = 0.055f)
            repeat(3) { i ->
                val sway = sin(wavePhase + i * 2.1f) * w * 0.16f
                val baseX = w * (0.18f + i * 0.32f) + sway
                val path = Path().apply {
                    moveTo(baseX - w * 0.10f, 0f)
                    cubicTo(
                        baseX + w * 0.08f, h * 0.28f,
                        baseX - w * 0.14f, h * 0.62f,
                        baseX + w * 0.06f, h
                    )
                    lineTo(baseX + w * 0.22f, h)
                    cubicTo(
                        baseX + w * 0.02f, h * 0.62f,
                        baseX + w * 0.24f, h * 0.28f,
                        baseX + w * 0.06f, 0f
                    )
                    close()
                }
                drawPath(
                    path = path,
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            Color.Transparent,
                            causticColor,
                            causticColor.copy(alpha = causticColor.alpha * 0.6f),
                            Color.Transparent
                        )
                    ),
                    blendMode = blend
                )
            }

            // 3. Three overlapping liquid-water silk waves with soft luminous crests
            fun drawWaterWave(
                baseYFrac: Float,
                ampDp: Float,
                freq: Float,
                phaseShift: Float,
                speedMult: Float,
                fillTop: Color,
                fillBot: Color,
                crestColor: Color
            ) {
                val baseY = h * baseYFrac
                val amp = ampDp.dp.toPx()
                val steps = 42
                val dx = w / steps
                val wavePath = Path()
                val crestPath = Path()
                for (i in 0..steps) {
                    val x = i * dx
                    val norm = x / w
                    val y = baseY +
                        sin(norm * freq * 2f * PI.toFloat() + wavePhase * speedMult + phaseShift) * amp +
                        cos(norm * (freq * 1.6f) * 2f * PI.toFloat() - wavePhase * speedMult * 0.6f + phaseShift) * (amp * 0.35f)
                    if (i == 0) {
                        wavePath.moveTo(x, y)
                        crestPath.moveTo(x, y)
                    } else {
                        wavePath.lineTo(x, y)
                        crestPath.lineTo(x, y)
                    }
                }
                wavePath.lineTo(w, h)
                wavePath.lineTo(0f, h)
                wavePath.close()

                drawPath(
                    path = wavePath,
                    brush = Brush.verticalGradient(
                        colors = listOf(fillTop, fillBot),
                        startY = baseY - amp * 2f,
                        endY = h
                    )
                )
                drawPath(
                    path = crestPath,
                    color = crestColor,
                    style = Stroke(width = 1.4.dp.toPx(), cap = StrokeCap.Round)
                )
            }

            if (isDark) {
                drawWaterWave(
                    baseYFrac = 0.62f,
                    ampDp = 18f,
                    freq = 1.15f,
                    phaseShift = 0.0f,
                    speedMult = 1f,
                    fillTop = Color(0x2294A3B8),
                    fillBot = Color(0x0A0F172A),
                    crestColor = Color(0x33CBD5E1)
                )
                drawWaterWave(
                    baseYFrac = 0.72f,
                    ampDp = 22f,
                    freq = 0.95f,
                    phaseShift = 2.1f,
                    speedMult = 1.5f,
                    fillTop = Color(0x2864748B),
                    fillBot = Color(0x1609090D),
                    crestColor = Color(0x3AE2E8F0)
                )
                drawWaterWave(
                    baseYFrac = 0.84f,
                    ampDp = 16f,
                    freq = 1.35f,
                    phaseShift = 4.2f,
                    speedMult = 2f,
                    fillTop = Color(0x30334155),
                    fillBot = Color(0x45050508),
                    crestColor = Color(0x48F8FAFC)
                )
            } else {
                drawWaterWave(
                    baseYFrac = 0.64f,
                    ampDp = 18f,
                    freq = 1.1f,
                    phaseShift = 0.0f,
                    speedMult = 1f,
                    fillTop = Color(0x22CBD5E1),
                    fillBot = Color(0x0894A3B8),
                    crestColor = Color(0x4464748B)
                )
                drawWaterWave(
                    baseYFrac = 0.75f,
                    ampDp = 20f,
                    freq = 0.92f,
                    phaseShift = 2.2f,
                    speedMult = 1.5f,
                    fillTop = Color(0x2C94A3B8),
                    fillBot = Color(0x14E2E8F0),
                    crestColor = Color(0x3E475569)
                )
                drawWaterWave(
                    baseYFrac = 0.86f,
                    ampDp = 15f,
                    freq = 1.3f,
                    phaseShift = 4.4f,
                    speedMult = 2f,
                    fillTop = Color(0x2864748B),
                    fillBot = Color(0x26E2E8F0),
                    crestColor = Color(0x52334155)
                )
            }

            // 4. Rising translucent water micro-bubbles
            val bubbleBase = if (isDark) Color(0xFFE2E8F0) else Color(0xFF475569)
            bubbles.forEach { b ->
                val progress = ((wavePhase / (2f * PI.toFloat())) * b.speed + b.yOffset) % 1f
                val bx = w * b.xFrac + sin(wavePhase * 2f + b.wobblePhase) * 14.dp.toPx()
                val by = h * (1.02f - progress * 1.06f)
                val fade = sin(progress * PI.toFloat()).coerceIn(0f, 1f)
                val r = b.radiusDp.dp.toPx()
                drawCircle(
                    color = bubbleBase.copy(alpha = fade * (if (isDark) 0.24f else 0.16f)),
                    radius = r,
                    center = Offset(bx, by),
                    style = Stroke(width = 1.dp.toPx())
                )
                drawCircle(
                    color = Color.White.copy(alpha = fade * (if (isDark) 0.30f else 0.24f)),
                    radius = r * 0.35f,
                    center = Offset(bx - r * 0.28f, by - r * 0.28f)
                )
            }
        }
    }
}

/**
 * Ultra-subtle liquid water caustic silk layer drawn over the entire NavHost so EVERY screen
 * in the app (all 45+ screens) has living liquid motion instead of flat solid black/white,
 * while preserving 100% razor-sharp text readability.
 */
@Composable
fun AmbientLiquidScreenOverlay(
    isDark: Boolean,
    modifier: Modifier = Modifier
) {
    val transition = rememberInfiniteTransition(label = "ambient_liquid_overlay")
    val phase by transition.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 14000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "ambient_phase"
    )

    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        val blend = if (isDark) BlendMode.Screen else BlendMode.Multiply
        val alphaScale = if (isDark) 1f else 0.45f

        // Two drifting silk mist pools
        val p1 = Offset(w * (0.25f + 0.22f * cos(phase)), h * (0.14f + 0.08f * sin(phase)))
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    (if (isDark) Color(0xFFB8C4D9) else Color(0xFF94A3B8)).copy(alpha = 0.085f * alphaScale),
                    Color.Transparent
                ),
                center = p1,
                radius = w * 0.72f
            ),
            radius = w * 0.72f,
            center = p1,
            blendMode = blend
        )

        val p2 = Offset(w * (0.78f + 0.18f * sin(phase + 1.8f)), h * (0.84f + 0.08f * cos(phase + 1.2f)))
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    (if (isDark) Color(0xFF8DA2C7) else Color(0xFF64748B)).copy(alpha = 0.075f * alphaScale),
                    Color.Transparent
                ),
                center = p2,
                radius = w * 0.68f
            ),
            radius = w * 0.68f,
            center = p2,
            blendMode = blend
        )

        // Delicate flowing bottom water sheen wave across every screen
        val steps = 32
        val dx = w / steps
        val baseY = h * 0.90f
        val amp = 12.dp.toPx()
        val crest = Path()
        for (i in 0..steps) {
            val x = i * dx
            val norm = x / w
            val y = baseY + sin(norm * 2.2f * PI.toFloat() + phase * 2f) * amp
            if (i == 0) crest.moveTo(x, y) else crest.lineTo(x, y)
        }
        drawPath(
            path = crest,
            color = (if (isDark) Color(0xFFFFFFFF) else Color(0xFF334155)).copy(alpha = 0.055f * alphaScale),
            style = Stroke(width = 1.6.dp.toPx(), cap = StrokeCap.Round),
            blendMode = blend
        )
    }
}

/**
 * Interactive touch water ripples: tapping anywhere spawns delicate concentric liquid ripple rings
 * expanding smoothly from the fingertip. Uses PointerEventPass.Initial without consuming events,
 * so every click, scroll, and gesture works identically underneath.
 */
fun Modifier.liquidTouchRipples(isDark: Boolean): Modifier = composed {
    val ripples = remember { mutableStateListOf<WaterRipple>() }
    var nextId by remember { mutableLongStateOf(0L) }
    var nowMs by remember { mutableLongStateOf(0L) }

    LaunchedEffect(ripples.isNotEmpty()) {
        while (ripples.isNotEmpty()) {
            withFrameNanos { frameNanos ->
                val current = frameNanos / 1_000_000L
                nowMs = current
                ripples.removeAll { current - it.createdAtMs > 820L }
            }
        }
    }

    this
        .pointerInput(Unit) {
            awaitPointerEventScope {
                while (true) {
                    val event = awaitPointerEvent(PointerEventPass.Initial)
                    event.changes.forEach { change ->
                        if (change.pressed && !change.previousPressed) {
                            val t = System.nanoTime() / 1_000_000L
                            nowMs = t
                            if (ripples.size > 6) ripples.removeAt(0)
                            ripples.add(
                                WaterRipple(
                                    id = nextId++,
                                    center = change.position,
                                    createdAtMs = t
                                )
                            )
                        }
                    }
                }
            }
        }
        .drawWithContent {
            drawContent()
            if (ripples.isNotEmpty()) {
                val baseColor = if (isDark) Color(0xFFE2E8F0) else Color(0xFF334155)
                val blend = if (isDark) BlendMode.Screen else BlendMode.SrcOver
                ripples.forEach { ripple ->
                    val elapsed = (nowMs - ripple.createdAtMs).coerceAtLeast(0L).toFloat()
                    val t = (elapsed / 820f).coerceIn(0f, 1f)
                    val eased = 1f - (1f - t) * (1f - t) * (1f - t)
                    val fade = (1f - t) * (1f - t)

                    // Outer primary water wave ring
                    val r1 = 10.dp.toPx() + eased * 78.dp.toPx()
                    drawCircle(
                        color = baseColor.copy(alpha = fade * (if (isDark) 0.42f else 0.28f)),
                        radius = r1,
                        center = ripple.center,
                        style = Stroke(width = (2.2f * (1f - t * 0.6f)).dp.toPx()),
                        blendMode = blend
                    )

                    // Trailing inner concentric ripple ring
                    val t2 = ((elapsed - 110f) / 700f).coerceIn(0f, 1f)
                    if (t2 > 0f) {
                        val e2 = 1f - (1f - t2) * (1f - t2)
                        val f2 = (1f - t2) * (1f - t2)
                        val r2 = 6.dp.toPx() + e2 * 52.dp.toPx()
                        drawCircle(
                            color = baseColor.copy(alpha = f2 * (if (isDark) 0.26f else 0.18f)),
                            radius = r2,
                            center = ripple.center,
                            style = Stroke(width = 1.1.dp.toPx()),
                            blendMode = blend
                        )
                    }

                    // Soft splash droplet core highlight
                    if (t < 0.35f) {
                        val coreAlpha = (1f - t / 0.35f) * (if (isDark) 0.22f else 0.14f)
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(baseColor.copy(alpha = coreAlpha), Color.Transparent),
                                center = ripple.center,
                                radius = 26.dp.toPx()
                            ),
                            radius = 26.dp.toPx(),
                            center = ripple.center,
                            blendMode = blend
                        )
                    }
                }
            }
        }
}

/**
 * Animated liquid water wave rolling gently inside a hero card or featured banner.
 */
fun Modifier.liquidWaveBannerOverlay(
    waveColor: Color,
    durationMs: Int = 5200
): Modifier = composed {
    val transition = rememberInfiniteTransition(label = "liquid_banner_wave")
    val phase by transition.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMs, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "banner_wave_phase"
    )
    this.drawWithContent {
        drawContent()
        val w = size.width
        val h = size.height
        val steps = 28
        val dx = w / steps
        val baseY = h * 0.72f
        val amp = 6.dp.toPx()

        val p1 = Path()
        val p2 = Path()
        for (i in 0..steps) {
            val x = i * dx
            val norm = x / w
            val y1 = baseY + sin(norm * 2.1f * PI.toFloat() + phase) * amp
            val y2 = baseY + 5.dp.toPx() + sin(norm * 2.8f * PI.toFloat() - phase + 1.4f) * (amp * 0.75f)
            if (i == 0) {
                p1.moveTo(x, y1)
                p2.moveTo(x, y2)
            } else {
                p1.lineTo(x, y1)
                p2.lineTo(x, y2)
            }
        }
        p1.lineTo(w, h)
        p1.lineTo(0f, h)
        p1.close()
        p2.lineTo(w, h)
        p2.lineTo(0f, h)
        p2.close()

        drawPath(path = p1, color = waveColor.copy(alpha = 0.09f))
        drawPath(path = p2, color = waveColor.copy(alpha = 0.14f))
    }
}

/**
 * Expanding concentric water ripple rings radiating smoothly behind a FAB.
 */
fun Modifier.expandingWaterPulseRings(
    color: Color,
    durationMs: Int = 2600
): Modifier = composed {
    val transition = rememberInfiniteTransition(label = "fab_water_pulse")
    val p1 by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMs, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "ring_1"
    )
    this.drawBehind {
        val center = Offset(size.width / 2f, size.height / 2f)
        val baseR = size.minDimension * 0.48f
        listOf(p1, (p1 + 0.5f) % 1f).forEach { progress ->
            val r = baseR + progress * size.minDimension * 0.52f
            val alpha = (1f - progress) * (1f - progress) * 0.48f
            drawCircle(
                color = color.copy(alpha = alpha),
                radius = r,
                center = center,
                style = Stroke(width = 1.6.dp.toPx())
            )
        }
    }
}
