package com.example.ui.theme

import android.app.Activity
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val MonoDarkColorScheme = darkColorScheme(
    primary = MonoDarkPrimary,
    onPrimary = MonoDarkOnPrimary,
    primaryContainer = MonoDarkSurfaceVariant,
    onPrimaryContainer = MonoDarkTextPrimary,
    secondary = Color(0xFFE4E4E7),
    onSecondary = MonoDarkOnPrimary,
    secondaryContainer = MonoDarkSurfaceHigh,
    onSecondaryContainer = MonoDarkTextPrimary,
    tertiary = MonoDarkTextSecondary,
    onTertiary = MonoDarkOnPrimary,
    background = MonoDarkBg,
    onBackground = MonoDarkTextPrimary,
    surface = MonoDarkSurface,
    onSurface = MonoDarkTextPrimary,
    surfaceVariant = MonoDarkSurfaceVariant,
    onSurfaceVariant = MonoDarkTextSecondary,
    surfaceContainerLow = MonoDarkSurface,
    surfaceContainer = MonoDarkSurface,
    surfaceContainerHigh = MonoDarkSurfaceHigh,
    surfaceContainerHighest = MonoDarkSurfaceVariant,
    outline = MonoDarkBorder,
    outlineVariant = MonoDarkBorderSubtle,
    error = Color(0xFFF87171),
    onError = MonoDarkOnPrimary
)

private val MonoLightColorScheme = lightColorScheme(
    primary = MonoLightPrimary,
    onPrimary = MonoLightOnPrimary,
    primaryContainer = MonoLightSurfaceVariant,
    onPrimaryContainer = MonoLightTextPrimary,
    secondary = MonoLightPrimary,
    onSecondary = MonoLightOnPrimary,
    secondaryContainer = MonoLightSurfaceHigh,
    onSecondaryContainer = MonoLightTextPrimary,
    tertiary = MonoLightTextSecondary,
    onTertiary = MonoLightOnPrimary,
    background = MonoLightBg,
    onBackground = MonoLightTextPrimary,
    surface = MonoLightSurface,
    onSurface = MonoLightTextPrimary,
    surfaceVariant = MonoLightSurfaceVariant,
    onSurfaceVariant = MonoLightTextSecondary,
    surfaceContainerLow = MonoLightSurface,
    surfaceContainer = MonoLightSurface,
    surfaceContainerHigh = MonoLightSurfaceHigh,
    surfaceContainerHighest = MonoLightSurfaceVariant,
    outline = MonoLightBorder,
    outlineVariant = MonoLightBorderSubtle,
    error = Color(0xFFDC2626),
    onError = Color.White
)

@Composable
fun KoreanGrammarTheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) MonoDarkColorScheme else MonoLightColorScheme
    val extendedColors = if (darkTheme) DarkExtendedColors else LightExtendedColors

    val view = LocalView.current
    if (!view.isInEditMode) {
        androidx.compose.runtime.LaunchedEffect(darkTheme, view) {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                @Suppress("DEPRECATION")
                window.statusBarColor = Color.Transparent.toArgb()
                @Suppress("DEPRECATION")
                window.navigationBarColor = Color.Transparent.toArgb()
                val insetsController = WindowCompat.getInsetsController(window, view)
                insetsController.isAppearanceLightStatusBars = !darkTheme
                insetsController.isAppearanceLightNavigationBars = !darkTheme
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
