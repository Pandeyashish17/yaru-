package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import kotlin.math.max
import kotlin.math.min

// Monochrome Dark Palette (Obsidian / Graphite + Crisp White Accent) — DO NOT CHANGE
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

// Monochrome Light Palette (Crisp Porcelain + Obsidian Ink Accent) — DO NOT CHANGE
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

private fun positiveMod(index: Int, size: Int): Int {
    val r = index % size
    return if (r < 0) r + size else r
}

fun contrastRatioBetween(a: Color, b: Color): Float {
    val l1 = a.luminance()
    val l2 = b.luminance()
    return (max(l1, l2) + 0.05f) / (min(l1, l2) + 0.05f)
}

fun bestReadableOnColor(bg: Color): Color {
    val darkInk = Color(0xFF0E0E14)
    val lightInk = Color(0xFFFFFFFF)
    return if (contrastRatioBetween(bg, darkInk) >= contrastRatioBetween(bg, lightInk)) {
        darkInk
    } else {
        lightInk
    }
}

@Immutable
data class MonochromeExtendedColors(
    val isDark: Boolean = true,
    val isMulticolor: Boolean = false,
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
    val bgGradientMid: Color? = null,
    val bgGradientEnd: Color? = null,
    val secondaryAccent: Color = MonoDarkPrimary,
    val accentPalette: List<Color> = emptyList(),
    val cardPalette: List<Color> = emptyList(),
    val boldSaturated: Boolean = false,
    val solidColorfulButtons: Boolean = false,
    val disableGradients: Boolean = false
) {
    fun accentAt(index: Int, fallback: Color = secondaryAccent): Color {
        if (!isMulticolor || accentPalette.isEmpty()) return fallback
        return accentPalette[positiveMod(index, accentPalette.size)]
    }

    /**
     * Distinct card surface for numbered cards, category tiles, and list items.
     * On solid colorful button themes, returns the full solid saturated accent color.
     * On Obsidian (isMulticolor == false), returns baseSurface unchanged.
     */
    fun cardSurfaceFor(index: Int, baseSurface: Color): Color {
        if (!isMulticolor || accentPalette.isEmpty()) return baseSurface
        if (solidColorfulButtons) return accentAt(index)
        if (cardPalette.isNotEmpty()) {
            return cardPalette[positiveMod(index, cardPalette.size)]
        }
        val accent = accentAt(index)
        return lerp(baseSurface, accent, if (isDark) 0.16f else 0.15f)
    }

    /**
     * Readable primary text color placed on top of cardSurfaceFor(index, ...).
     */
    fun cardContentFor(index: Int, fallback: Color): Color {
        if (!solidColorfulButtons || !isMulticolor || accentPalette.isEmpty()) return fallback
        return bestReadableOnColor(accentAt(index))
    }

    /**
     * Readable secondary text color placed on top of cardSurfaceFor(index, ...).
     */
    fun cardSecondaryContentFor(index: Int, fallback: Color): Color {
        if (!solidColorfulButtons || !isMulticolor || accentPalette.isEmpty()) return fallback
        return bestReadableOnColor(accentAt(index)).copy(alpha = 0.88f)
    }

    /**
     * Readable icon tint placed on top of cardSurfaceFor(index, ...).
     */
    fun cardIconFor(index: Int, fallback: Color): Color {
        if (!solidColorfulButtons || !isMulticolor || accentPalette.isEmpty()) {
            return iconAccentFor(index, fallback)
        }
        return bestReadableOnColor(accentAt(index))
    }

    /**
     * Subtle distinct row wash for list screens (Grammar list, Saved, Search, etc.).
     */
    fun listRowTintFor(index: Int, baseSurface: Color): Color {
        if (!isMulticolor || accentPalette.isEmpty()) return baseSurface
        val accent = accentAt(index)
        return lerp(baseSurface, accent, if (isDark) 0.11f else 0.10f)
    }

    /**
     * Crisp accent-tinted card border.
     * On Obsidian, returns baseBorder unchanged.
     */
    fun cardBorderFor(index: Int, baseBorder: Color): Color {
        if (!isMulticolor || accentPalette.isEmpty()) return baseBorder
        val accent = accentAt(index)
        if (solidColorfulButtons) {
            return if (isDark) lerp(accent, Color.White, 0.18f) else lerp(accent, Color.Black, 0.18f)
        }
        if (boldSaturated) {
            return if (isDark) accent.copy(alpha = 0.85f) else accent
        }
        return lerp(baseBorder, accent, if (isDark) 0.44f else 0.46f)
    }

    /**
     * Vibrant circular number badge fill.
     * On solid colorful button themes, uses crisp high-contrast white/dark pill inside the button.
     * On Obsidian, returns baseSurfaceVariant unchanged.
     */
    fun circleBgFor(index: Int, baseSurfaceVariant: Color): Color {
        if (!isMulticolor || accentPalette.isEmpty()) return baseSurfaceVariant
        val accent = accentAt(index)
        if (solidColorfulButtons) return bestReadableOnColor(accent)
        if (boldSaturated) return accent
        return if (isDark) {
            lerp(baseSurfaceVariant, accent, 0.34f)
        } else {
            accent
        }
    }

    /**
     * Border color for circular number badges.
     */
    fun circleBorderFor(index: Int, baseBorder: Color): Color {
        if (!isMulticolor || accentPalette.isEmpty()) return baseBorder
        val accent = accentAt(index)
        if (solidColorfulButtons) return bestReadableOnColor(accent)
        if (boldSaturated) {
            return if (isDark) accent else lerp(accent, Color.Black, 0.14f).copy(alpha = 0.40f)
        }
        return if (isDark) {
            lerp(accent, Color.White, 0.15f).copy(alpha = 0.78f)
        } else {
            lerp(accent, Color.Black, 0.12f).copy(alpha = 0.35f)
        }
    }

    /**
     * Readable text color placed inside circleBgFor(index, ...).
     */
    fun circleTextFor(index: Int, fallback: Color, baseSurfaceVariant: Color): Color {
        if (!isMulticolor || accentPalette.isEmpty()) return fallback
        val accent = accentAt(index)
        if (solidColorfulButtons) {
            val badgeBg = bestReadableOnColor(accent)
            return when {
                contrastRatioBetween(badgeBg, accent) >= 4.2f -> accent
                badgeBg == Color.White -> lerp(accent, Color.Black, 0.28f)
                else -> lerp(accent, Color.White, 0.25f)
            }
        }
        if (boldSaturated) return bestReadableOnColor(accent)
        return if (isDark) {
            lerp(accent, Color.White, 0.58f)
        } else {
            bestReadableOnColor(circleBgFor(index, baseSurfaceVariant))
        }
    }

    /**
     * Vibrant icon/arrow tint for cards and navigation elements.
     */
    fun iconAccentFor(index: Int, fallback: Color): Color {
        if (!isMulticolor || accentPalette.isEmpty()) return fallback
        val accent = accentAt(index)
        if (boldSaturated) {
            return if (!isDark && accent.luminance() > 0.45f) {
                lerp(accent, Color(0xFF78350F), 0.38f)
            } else {
                accent
            }
        }
        return if (isDark) lerp(accent, Color.White, 0.22f) else lerp(accent, Color.Black, 0.20f)
    }

    /**
     * Readable accent text color for section headings, badges, and counts.
     */
    fun textAccentFor(index: Int, fallback: Color): Color {
        if (!isMulticolor || accentPalette.isEmpty()) return fallback
        val accent = accentAt(index)
        if (boldSaturated) {
            return if (!isDark && accent.luminance() > 0.42f) {
                lerp(accent, Color(0xFF78350F), 0.42f)
            } else if (!isDark) {
                lerp(accent, Color.Black, 0.12f)
            } else {
                accent
            }
        }
        return if (isDark) lerp(accent, Color.White, 0.28f) else lerp(accent, Color.Black, 0.34f)
    }

    /**
     * Pill background placed inside a card (high-contrast translucent pill on solid buttons).
     */
    fun cardPillBgFor(index: Int, baseSurfaceVariant: Color): Color {
        if (solidColorfulButtons && isMulticolor && accentPalette.isNotEmpty()) {
            return bestReadableOnColor(accentAt(index)).copy(alpha = 0.20f)
        }
        return pillBgFor(index, baseSurfaceVariant)
    }

    /**
     * Pill text color placed inside cardPillBgFor(index, ...).
     */
    fun cardPillTextFor(index: Int, fallback: Color): Color {
        if (solidColorfulButtons && isMulticolor && accentPalette.isNotEmpty()) {
            return bestReadableOnColor(accentAt(index))
        }
        return textAccentFor(index, fallback)
    }

    /**
     * Gradient stops for featured banners, pills, progress bars, and FAB.
     */
    fun gradientStops(
        startIndex: Int = 0,
        count: Int = 3,
        fallback: Color = secondaryAccent
    ): List<Color> {
        if (!isMulticolor || accentPalette.isEmpty()) return listOf(fallback, fallback)
        if (disableGradients) {
            val solid = accentAt(startIndex, fallback)
            return listOf(solid, solid)
        }
        return List(count.coerceAtLeast(2)) { offset ->
            accentAt(startIndex + offset, fallback)
        }
    }

    /**
     * Compact pill background & border using a chosen accent index.
     */
    fun pillBgFor(index: Int, baseSurfaceVariant: Color): Color {
        if (!isMulticolor || accentPalette.isEmpty()) return baseSurfaceVariant
        val accent = accentAt(index)
        return lerp(baseSurfaceVariant, accent, if (isDark) 0.26f else 0.22f)
    }
}

val DarkExtendedColors = MonochromeExtendedColors(
    isDark = true,
    isMulticolor = false,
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
    isMulticolor = false,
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

// Theme-reactive semantic aliases so existing screens adapt automatically across all 10 themes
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
