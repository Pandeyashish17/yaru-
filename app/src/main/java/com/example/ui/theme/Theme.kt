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

private const val THEME_MERGE_DURATION_MS = 380

@Composable
private fun animateThemeColor(target: Color, label: String): Color =
    animateColorAsState(
        targetValue = target,
        animationSpec = tween(durationMillis = THEME_MERGE_DURATION_MS, easing = FastOutSlowInEasing),
        label = label
    ).value

@Composable
private fun rememberAnimatedColorScheme(target: ColorScheme): ColorScheme {
    val surface = animateThemeColor(target.surface, "theme_surface")
    val onSurface = animateThemeColor(target.onSurface, "theme_on_surface")
    val primary = animateThemeColor(target.primary, "theme_primary")
    val onPrimary = animateThemeColor(target.onPrimary, "theme_on_primary")
    val surfaceVariant = animateThemeColor(target.surfaceVariant, "theme_surface_variant")
    val onSurfaceVariant = animateThemeColor(target.onSurfaceVariant, "theme_on_surface_variant")
    val surfaceHigh = animateThemeColor(target.surfaceContainerHigh, "theme_surface_high")
    val background = animateThemeColor(target.background, "theme_background")
    val outline = animateThemeColor(target.outline, "theme_outline")
    val outlineVariant = animateThemeColor(target.outlineVariant, "theme_outline_variant")
    val error = animateThemeColor(target.error, "theme_error")
    return target.copy(
        primary = primary,
        onPrimary = onPrimary,
        primaryContainer = surfaceVariant,
        onPrimaryContainer = onSurface,
        secondary = animateThemeColor(target.secondary, "theme_secondary"),
        onSecondary = onPrimary,
        secondaryContainer = surfaceHigh,
        onSecondaryContainer = onSurface,
        tertiary = onSurfaceVariant,
        onTertiary = onPrimary,
        background = background,
        onBackground = onSurface,
        surface = surface,
        onSurface = onSurface,
        surfaceVariant = surfaceVariant,
        onSurfaceVariant = onSurfaceVariant,
        surfaceContainerLow = surface,
        surfaceContainer = surface,
        surfaceContainerHigh = surfaceHigh,
        surfaceContainerHighest = surfaceVariant,
        outline = outline,
        outlineVariant = outlineVariant,
        error = error
    )
}

@Composable
private fun rememberAnimatedExtendedColors(target: MonochromeExtendedColors): MonochromeExtendedColors =
    MonochromeExtendedColors(
        isDark = target.isDark,
        mutedText = animateThemeColor(target.mutedText, "ext_muted"),
        subtleBorder = animateThemeColor(target.subtleBorder, "ext_subtle_border"),
        alternatingRow = animateThemeColor(target.alternatingRow, "ext_alt_row"),
        highlightBg = animateThemeColor(target.highlightBg, "ext_hl_bg"),
        highlightText = animateThemeColor(target.highlightText, "ext_hl_text"),
        downloadedGreen = animateThemeColor(target.downloadedGreen, "ext_green"),
        downloadedGreenBg = animateThemeColor(target.downloadedGreenBg, "ext_green_bg"),
        masteredGreen = animateThemeColor(target.masteredGreen, "ext_mastered"),
        learningAmber = animateThemeColor(target.learningAmber, "ext_amber"),
        noteBannerBg = animateThemeColor(target.noteBannerBg, "ext_note_bg"),
        noteBannerBorder = animateThemeColor(target.noteBannerBorder, "ext_note_border"),
        noteBannerText = animateThemeColor(target.noteBannerText, "ext_note_text"),
        phoneticPillBg = animateThemeColor(target.phoneticPillBg, "ext_pill_bg"),
        phoneticPillBorder = animateThemeColor(target.phoneticPillBorder, "ext_pill_border"),
        phoneticPillText = animateThemeColor(target.phoneticPillText, "ext_pill_text")
    )

@Composable
fun KoreanGrammarTheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit
) {
    val targetScheme = if (darkTheme) MonoDarkColorScheme else MonoLightColorScheme
    val targetExtended = if (darkTheme) DarkExtendedColors else LightExtendedColors
    val colorScheme = rememberAnimatedColorScheme(targetScheme)
    val extendedColors = rememberAnimatedExtendedColors(targetExtended)

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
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
