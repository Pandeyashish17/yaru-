package com.example.ui.theme

import android.app.Activity
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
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

    val reduceMotion = com.example.ui.components.rememberSystemReduceMotion()

    CompositionLocalProvider(
        LocalExtendedColors provides extendedColors,
        com.example.ui.components.LocalReduceMotion provides reduceMotion
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            content = content
        )
    }
}

@Composable
fun Modifier.appThemeBackground(): Modifier =
    this.background(MaterialTheme.colorScheme.background)

/**
 * Header accent divider: crisp 6-block flat solid color strip on multicolor themes,
 * or plain divider on monochrome Obsidian.
 */
@Composable
fun ThemeAccentDivider(
    height: Dp = 1.5.dp,
    fallbackColor: Color = MaterialTheme.colorScheme.outlineVariant,
    modifier: Modifier = Modifier
) {
    val ext = LocalExtendedColors.current
    if (ext.isMulticolor && ext.accentPalette.isNotEmpty()) {
        Row(
            modifier = modifier
                .fillMaxWidth()
                .height(height.coerceAtLeast(2.dp))
        ) {
            ext.accentPalette.forEach { blockColor ->
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .background(blockColor)
                )
            }
        }
    } else {
        HorizontalDivider(
            modifier = modifier,
            color = fallbackColor,
            thickness = 1.dp
        )
    }
}
