package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

// Monochrome Dark Palette (Obsidian / Graphite + Crisp White Accent)
val MonoDarkBg = Color(0xFF0F0F10)
val MonoDarkSurface = Color(0xFF171719)
val MonoDarkSurfaceHigh = Color(0xFF1E1E22)
val MonoDarkSurfaceVariant = Color(0xFF232328)
val MonoDarkBorder = Color(0xFF2E2E34)
val MonoDarkBorderSubtle = Color(0xFF242429)
val MonoDarkTextPrimary = Color(0xFFF5F5F7)
val MonoDarkTextSecondary = Color(0xFF9E9EA7)
val MonoDarkTextMuted = Color(0xFF6E6E77)
val MonoDarkPrimary = Color(0xFFFFFFFF)
val MonoDarkOnPrimary = Color(0xFF111112)

// Monochrome Light Palette (Crisp Porcelain + Obsidian Ink Accent)
val MonoLightBg = Color(0xFFFAFAFA)
val MonoLightSurface = Color(0xFFFFFFFF)
val MonoLightSurfaceHigh = Color(0xFFF3F3F6)
val MonoLightSurfaceVariant = Color(0xFFF0F0F4)
val MonoLightBorder = Color(0xFFE4E4EA)
val MonoLightBorderSubtle = Color(0xFFEEEEF2)
val MonoLightTextPrimary = Color(0xFF111112)
val MonoLightTextSecondary = Color(0xFF5F5F68)
val MonoLightTextMuted = Color(0xFF8B8B94)
val MonoLightPrimary = Color(0xFF111112)
val MonoLightOnPrimary = Color(0xFFFFFFFF)

@Immutable
data class MonochromeExtendedColors(
    val isDark: Boolean = true,
    val mutedText: Color = MonoDarkTextMuted,
    val subtleBorder: Color = MonoDarkBorderSubtle,
    val alternatingRow: Color = Color(0xFF141416),
    val highlightBg: Color = Color(0xFFFACC15),
    val highlightText: Color = Color(0xFF111112),
    val downloadedGreen: Color = Color(0xFF22C55E),
    val downloadedGreenBg: Color = Color(0xFF12281B),
    val masteredGreen: Color = Color(0xFF22C55E),
    val learningAmber: Color = Color(0xFFF59E0B),
    val noteBannerBg: Color = Color(0xFF211E14),
    val noteBannerBorder: Color = Color(0xFF4B4021),
    val noteBannerText: Color = Color(0xFFF5E6B8),
    val phoneticPillBg: Color = Color(0xFF232328),
    val phoneticPillBorder: Color = Color(0xFF34343B),
    val phoneticPillText: Color = Color(0xFFF5F5F7),
    val bgGradientStart: Color? = null,
    val bgGradientEnd: Color? = null,
    val secondaryAccent: Color = MonoDarkPrimary
)

val DarkExtendedColors = MonochromeExtendedColors(
    isDark = true,
    mutedText = MonoDarkTextMuted,
    subtleBorder = MonoDarkBorderSubtle,
    alternatingRow = Color(0xFF141416),
    highlightBg = Color(0xFFFACC15),
    highlightText = Color(0xFF111112),
    downloadedGreen = Color(0xFF22C55E),
    downloadedGreenBg = Color(0xFF132A1C),
    masteredGreen = Color(0xFF22C55E),
    learningAmber = Color(0xFFF59E0B),
    noteBannerBg = Color(0xFF211E14),
    noteBannerBorder = Color(0xFF4B4021),
    noteBannerText = Color(0xFFF5E6B8),
    phoneticPillBg = Color(0xFF232328),
    phoneticPillBorder = Color(0xFF34343B),
    phoneticPillText = Color(0xFFF5F5F7)
)

val LightExtendedColors = MonochromeExtendedColors(
    isDark = false,
    mutedText = MonoLightTextMuted,
    subtleBorder = MonoLightBorderSubtle,
    alternatingRow = Color(0xFFF6F6F9),
    highlightBg = Color(0xFFFFEB3B),
    highlightText = Color(0xFF111112),
    downloadedGreen = Color(0xFF16A34A),
    downloadedGreenBg = Color(0xFFECFDF3),
    masteredGreen = Color(0xFF16A34A),
    learningAmber = Color(0xFFEA580C),
    noteBannerBg = Color(0xFFFFFBEB),
    noteBannerBorder = Color(0xFFFDE68A),
    noteBannerText = Color(0xFF5D4037),
    phoneticPillBg = Color(0xFFF1F1F5),
    phoneticPillBorder = Color(0xFFDCDCE3),
    phoneticPillText = Color(0xFF111112)
)

val LocalExtendedColors = staticCompositionLocalOf { DarkExtendedColors }

// Theme-reactive semantic aliases so existing screens adapt automatically between Dark & Light monochrome
val MinimalBg: Color
    @Composable @ReadOnlyComposable get() = MaterialTheme.colorScheme.background

val MinimalSurface: Color
    @Composable @ReadOnlyComposable get() = MaterialTheme.colorScheme.surface

val MinimalSurfaceVariant: Color
    @Composable @ReadOnlyComposable get() = MaterialTheme.colorScheme.surfaceVariant

val MinimalBorder: Color
    @Composable @ReadOnlyComposable get() = MaterialTheme.colorScheme.outline

val MinimalBorderSubtle: Color
    @Composable @ReadOnlyComposable get() = LocalExtendedColors.current.subtleBorder

val MinimalTextPrimary: Color
    @Composable @ReadOnlyComposable get() = MaterialTheme.colorScheme.onSurface

val MinimalTextSecondary: Color
    @Composable @ReadOnlyComposable get() = MaterialTheme.colorScheme.onSurfaceVariant

val MinimalTextMuted: Color
    @Composable @ReadOnlyComposable get() = LocalExtendedColors.current.mutedText

val MinimalPrimary: Color
    @Composable @ReadOnlyComposable get() = MaterialTheme.colorScheme.primary

val MinimalAccent: Color
    @Composable @ReadOnlyComposable get() = MaterialTheme.colorScheme.primary

val MinimalAccentLight: Color
    @Composable @ReadOnlyComposable get() = MaterialTheme.colorScheme.surfaceVariant

val MinimalAccentDark: Color
    @Composable @ReadOnlyComposable get() = MaterialTheme.colorScheme.onSurface

val MasteredGreen: Color
    @Composable @ReadOnlyComposable get() = LocalExtendedColors.current.masteredGreen

val MasteredGreenBg: Color
    @Composable @ReadOnlyComposable get() = LocalExtendedColors.current.downloadedGreenBg

val LearningOrange: Color
    @Composable @ReadOnlyComposable get() = LocalExtendedColors.current.learningAmber

val LearningOrangeBg: Color
    @Composable @ReadOnlyComposable get() = LocalExtendedColors.current.noteBannerBg

val KoreanCardBg: Color
    @Composable @ReadOnlyComposable get() = MaterialTheme.colorScheme.surface

val NepaliCardBg: Color
    @Composable @ReadOnlyComposable get() = MaterialTheme.colorScheme.surface
