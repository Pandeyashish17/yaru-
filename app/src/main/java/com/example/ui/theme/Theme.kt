package com.example.ui.theme

import android.app.Activity
import androidx.compose.foundation.background
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

@Composable
fun KoreanGrammarTheme(
    themeId: String = AppThemes.DEFAULT_DARK_ID,
    darkTheme: Boolean? = null,
    content: @Composable () -> Unit
) {
    val preset = remember(themeId, darkTheme) {
        if (darkTheme != null && themeId == AppThemes.DEFAULT_DARK_ID && !darkTheme) {
            AppThemes.findById(AppThemes.DEFAULT_LIGHT_ID)
        } else {
            AppThemes.findById(themeId)
        }
    }
    val colorScheme = remember(preset) { preset.toColorScheme() }
    val extendedColors = remember(preset) { preset.toExtendedColors() }
    val isDark = preset.isDark

    val view = LocalView.current
    if (!view.isInEditMode) {
        LaunchedEffect(isDark, view) {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                @Suppress("DEPRECATION")
                window.statusBarColor = Color.Transparent.toArgb()
                @Suppress("DEPRECATION")
                window.navigationBarColor = Color.Transparent.toArgb()
                val insetsController = WindowCompat.getInsetsController(window, view)
                insetsController.isAppearanceLightStatusBars = !isDark
                insetsController.isAppearanceLightNavigationBars = !isDark
            }
        }
    }

    CompositionLocalProvider(LocalExtendedColors provides extendedColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            content = content
        )
    }
}

@Composable
fun Modifier.appThemeBackground(): Modifier {
    val ext = LocalExtendedColors.current
    val bg = MaterialTheme.colorScheme.background
    val start = ext.bgGradientStart
    val mid = ext.bgGradientMid ?: bg
    val end = ext.bgGradientEnd
    return if (ext.isMulticolor && ext.boldSaturated && start != null && end != null) {
        this.background(
            brush = Brush.verticalGradient(
                colors = listOf(start, mid, end)
            )
        )
    } else if (ext.isMulticolor && start != null && end != null) {
        val glowA = ext.accentAt(0).copy(alpha = if (ext.isDark) 0.14f else 0.22f)
        val glowB = ext.accentAt(2).copy(alpha = if (ext.isDark) 0.12f else 0.20f)
        val glowC = ext.accentAt(4).copy(alpha = if (ext.isDark) 0.11f else 0.18f)
        this
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(start, mid, end)
                )
            )
            .drawBehind {
                val maxDim = maxOf(size.width, size.height).coerceAtLeast(1f)
                drawRect(
                    brush = Brush.radialGradient(
                        colors = listOf(glowA, Color.Transparent),
                        center = Offset(size.width * 0.12f, size.height * 0.14f),
                        radius = maxDim * 0.58f
                    )
                )
                drawRect(
                    brush = Brush.radialGradient(
                        colors = listOf(glowB, Color.Transparent),
                        center = Offset(size.width * 0.92f, size.height * 0.45f),
                        radius = maxDim * 0.55f
                    )
                )
                drawRect(
                    brush = Brush.radialGradient(
                        colors = listOf(glowC, Color.Transparent),
                        center = Offset(size.width * 0.25f, size.height * 0.88f),
                        radius = maxDim * 0.55f
                    )
                )
            }
    } else if (start != null && end != null) {
        this.background(
            brush = Brush.verticalGradient(
                colors = listOf(start, bg, end)
            )
        )
    } else {
        this.background(bg)
    }
}
