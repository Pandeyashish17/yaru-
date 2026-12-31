package com.example.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp

enum class AppThemeCategory(val label: String) {
    ALL("All"),
    VIBRANT("Vibrant"),
    PASTEL("Pastel"),
    NATURE("Ocean & Nature"),
    WARM("Warm & Sunset"),
    MINIMAL("Minimal")
}

@Immutable
data class AppThemePreset(
    val id: String,
    val familyId: String,
    val familyName: String,
    val name: String,
    val subtitle: String,
    val isDark: Boolean,
    val isMulticolor: Boolean,
    val categories: Set<AppThemeCategory>,
    val background: Color,
    val surface: Color,
    val primary: Color,
    val onPrimary: Color,
    val secondary: Color,
    val onSecondary: Color,
    val tertiary: Color,
    val onTertiary: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val border: Color,
    val surfaceHigh: Color,
    val surfaceVariant: Color,
    val borderSubtle: Color,
    val mutedText: Color,
    val highlightBg: Color,
    val highlightText: Color,
    val error: Color,
    val bgGradientStart: Color? = null,
    val bgGradientMid: Color? = null,
    val bgGradientEnd: Color? = null,
    val accentPalette: List<Color> = emptyList(),
    val cardPalette: List<Color> = emptyList(),
    val boldSaturated: Boolean = false,
    val solidColorfulButtons: Boolean = false,
    val disableGradients: Boolean = false
) {
    val hasGradient: Boolean
        get() = bgGradientStart != null && bgGradientEnd != null

    fun toColorScheme(): ColorScheme {
        val primaryContainer = if (isDark) {
            lerp(surface, primary, 0.28f)
        } else {
            lerp(surface, primary, 0.20f)
        }
        val onPrimaryContainer = if (isDark) {
            lerp(textPrimary, primary, 0.24f)
        } else {
            lerp(textPrimary, primary, 0.28f)
        }
        val secondaryContainer = if (isDark) {
            lerp(surface, secondary, 0.28f)
        } else {
            lerp(surface, secondary, 0.20f)
        }
        val onSecondaryContainer = if (isDark) {
            lerp(textPrimary, secondary, 0.22f)
        } else {
            lerp(textPrimary, secondary, 0.26f)
        }
        val tertiaryContainer = if (isDark) {
            lerp(surface, tertiary, 0.26f)
        } else {
            lerp(surface, tertiary, 0.18f)
        }
        val onTertiaryContainer = if (isDark) {
            lerp(textPrimary, tertiary, 0.22f)
        } else {
            lerp(textPrimary, tertiary, 0.26f)
        }
        val surfaceLowest = if (isDark) lerp(background, Color.Black, 0.18f) else lerp(surface, Color.White, 0.35f)
        val surfaceLow = lerp(background, surface, 0.65f)
        val inverseSurface = textPrimary
        val inverseOnSurface = background
        val inversePrimary = if (isDark) lerp(primary, Color.Black, 0.45f) else lerp(primary, Color.White, 0.45f)

        return if (isDark) {
            darkColorScheme(
                primary = primary,
                onPrimary = onPrimary,
                primaryContainer = primaryContainer,
                onPrimaryContainer = onPrimaryContainer,
                secondary = secondary,
                onSecondary = onSecondary,
                secondaryContainer = secondaryContainer,
                onSecondaryContainer = onSecondaryContainer,
                tertiary = tertiary,
                onTertiary = onTertiary,
                tertiaryContainer = tertiaryContainer,
                onTertiaryContainer = onTertiaryContainer,
                background = background,
                onBackground = textPrimary,
                surface = surface,
                onSurface = textPrimary,
                surfaceVariant = surfaceVariant,
                onSurfaceVariant = textSecondary,
                surfaceContainerLowest = surfaceLowest,
                surfaceContainerLow = surfaceLow,
                surfaceContainer = surface,
                surfaceContainerHigh = surfaceHigh,
                surfaceContainerHighest = surfaceVariant,
                outline = border,
                outlineVariant = borderSubtle,
                inverseSurface = inverseSurface,
                inverseOnSurface = inverseOnSurface,
                inversePrimary = inversePrimary,
                error = error,
                onError = Color(0xFF1A0707)
            )
        } else {
            lightColorScheme(
                primary = primary,
                onPrimary = onPrimary,
                primaryContainer = primaryContainer,
                onPrimaryContainer = onPrimaryContainer,
                secondary = secondary,
                onSecondary = onSecondary,
                secondaryContainer = secondaryContainer,
                onSecondaryContainer = onSecondaryContainer,
                tertiary = tertiary,
                onTertiary = onTertiary,
                tertiaryContainer = tertiaryContainer,
                onTertiaryContainer = onTertiaryContainer,
                background = background,
                onBackground = textPrimary,
                surface = surface,
                onSurface = textPrimary,
                surfaceVariant = surfaceVariant,
                onSurfaceVariant = textSecondary,
                surfaceContainerLowest = surfaceLowest,
                surfaceContainerLow = surfaceLow,
                surfaceContainer = surface,
                surfaceContainerHigh = surfaceHigh,
                surfaceContainerHighest = surfaceVariant,
                outline = border,
                outlineVariant = borderSubtle,
                inverseSurface = inverseSurface,
                inverseOnSurface = inverseOnSurface,
                inversePrimary = inversePrimary,
                error = error,
                onError = Color.White
            )
        }
    }

    fun toExtendedColors(): MonochromeExtendedColors {
        val altRow = if (isDark) lerp(background, surface, 0.56f) else lerp(background, surface, 0.48f)
        val green = if (isDark) Color(0xFF4ADE80) else Color(0xFF15803D)
        val greenBg = if (isDark) lerp(surface, green, 0.20f) else lerp(surface, green, 0.14f)
        val amber = if (isMulticolor && accentPalette.size >= 4) {
            if (isDark) lerp(accentPalette[3], Color.White, 0.10f) else lerp(accentPalette[3], Color.Black, 0.25f)
        } else if (isDark) {
            Color(0xFFFBBF24)
        } else {
            Color(0xFFC2410C)
        }
        val noteBg = if (isDark) lerp(surface, amber, 0.16f) else lerp(surface, amber, 0.12f)
        val noteBorder = lerp(border, amber, 0.42f)
        val noteText = if (isDark) lerp(textPrimary, amber, 0.28f) else lerp(textPrimary, amber, 0.35f)
        return MonochromeExtendedColors(
            isDark = isDark,
            isMulticolor = isMulticolor,
            mutedText = mutedText,
            subtleBorder = borderSubtle,
            alternatingRow = altRow,
            highlightBg = highlightBg,
            highlightText = highlightText,
            downloadedGreen = green,
            downloadedGreenBg = greenBg,
            masteredGreen = green,
            learningAmber = amber,
            noteBannerBg = noteBg,
            noteBannerBorder = noteBorder,
            noteBannerText = noteText,
            phoneticPillBg = if (isMulticolor && accentPalette.size >= 2) lerp(surfaceVariant, accentPalette[1], if (isDark) 0.22f else 0.16f) else surfaceVariant,
            phoneticPillBorder = if (isMulticolor && accentPalette.size >= 2) lerp(border, accentPalette[1], 0.40f) else border,
            phoneticPillText = textPrimary,
            bgGradientStart = bgGradientStart,
            bgGradientMid = bgGradientMid,
            bgGradientEnd = bgGradientEnd,
            secondaryAccent = secondary,
            accentPalette = accentPalette,
            cardPalette = cardPalette,
            boldSaturated = boldSaturated,
            solidColorfulButtons = solidColorfulButtons,
            disableGradients = disableGradients
        )
    }
}

@Immutable
data class AppThemeFamily(
    val id: String,
    val name: String,
    val subtitle: String,
    val categories: Set<AppThemeCategory>,
    val light: AppThemePreset,
    val dark: AppThemePreset
) {
    fun variant(isDark: Boolean): AppThemePreset = if (isDark) dark else light
}

private fun makeMulticolorVariant(
    id: String,
    familyId: String,
    familyName: String,
    variantName: String,
    subtitle: String,
    isDark: Boolean,
    categories: Set<AppThemeCategory>,
    bg: Long,
    surface: Long,
    primary: Long,
    onPrimary: Long,
    secondary: Long,
    onSecondary: Long,
    tertiary: Long,
    onTertiary: Long,
    text: Long,
    textSec: Long,
    border: Long,
    bgGradStart: Long?,
    bgGradMid: Long?,
    bgGradEnd: Long?,
    accents: List<Long>,
    highlightBg: Long = if (isDark) 0xFFFACC15 else 0xFFFFEB3B,
    highlightText: Long = 0xFF111112,
    error: Long = if (isDark) 0xFFFF8A8A else 0xFFC62828,
    boldSaturated: Boolean = false,
    solidColorfulButtons: Boolean = false,
    disableGradients: Boolean = false
): AppThemePreset {
    val bgC = Color(bg)
    val surfC = Color(surface)
    val borderC = Color(border)
    val textC = Color(text)
    val textSecC = Color(textSec)
    val accentColors = accents.map { Color(it) }
    val cardTints = accentColors.map { accent ->
        when {
            solidColorfulButtons -> accent
            boldSaturated && isDark -> lerp(surfC, accent, 0.14f)
            boldSaturated && !isDark -> lerp(surfC, accent, 0.04f)
            isDark -> lerp(surfC, accent, 0.20f)
            else -> lerp(Color.White, accent, 0.24f)
        }
    }
    val surfaceHigh = if (isDark) lerp(surfC, textC, 0.09f) else lerp(bgC, surfC, 0.42f)
    val surfaceVariant = when {
        boldSaturated && isDark -> lerp(surfC, accentColors[2], 0.14f)
        boldSaturated && !isDark -> lerp(surfC, accentColors[2], 0.06f)
        isDark -> lerp(surfC, accentColors[1], 0.16f)
        else -> lerp(Color.White, accentColors[1], 0.20f)
    }
    val borderSubtle = if (isDark) lerp(surfC, borderC, 0.72f) else lerp(surfC, borderC, 0.65f)
    val muted = lerp(textSecC, surfC, 0.16f)
    return AppThemePreset(
        id = id,
        familyId = familyId,
        familyName = familyName,
        name = variantName,
        subtitle = subtitle,
        isDark = isDark,
        isMulticolor = true,
        categories = categories,
        background = bgC,
        surface = surfC,
        primary = Color(primary),
        onPrimary = Color(onPrimary),
        secondary = Color(secondary),
        onSecondary = Color(onSecondary),
        tertiary = Color(tertiary),
        onTertiary = Color(onTertiary),
        textPrimary = textC,
        textSecondary = textSecC,
        border = borderC,
        surfaceHigh = surfaceHigh,
        surfaceVariant = surfaceVariant,
        borderSubtle = borderSubtle,
        mutedText = muted,
        highlightBg = Color(highlightBg),
        highlightText = Color(highlightText),
        error = Color(error),
        bgGradientStart = bgGradStart?.let { Color(it) },
        bgGradientMid = bgGradMid?.let { Color(it) },
        bgGradientEnd = bgGradEnd?.let { Color(it) },
        accentPalette = accentColors,
        cardPalette = cardTints,
        boldSaturated = boldSaturated,
        solidColorfulButtons = solidColorfulButtons,
        disableGradients = disableGradients
    )
}

private fun family(
    id: String,
    name: String,
    subtitle: String,
    vararg cats: AppThemeCategory,
    light: (Set<AppThemeCategory>) -> AppThemePreset,
    dark: (Set<AppThemeCategory>) -> AppThemePreset
): AppThemeFamily {
    val catSet = cats.toSet()
    return AppThemeFamily(
        id = id,
        name = name,
        subtitle = subtitle,
        categories = catSet,
        light = light(catSet),
        dark = dark(catSet)
    )
}

object AppThemes {
    const val DEFAULT_DARK_ID = "mono_dark"
    const val DEFAULT_LIGHT_ID = "mono_light"

    val families: List<AppThemeFamily> = listOf(
        // 1. Obsidian (Default — EXACTLY UNCHANGED crisp monochrome)
        AppThemeFamily(
            id = "obsidian",
            name = "Obsidian",
            subtitle = "Default crisp monochrome",
            categories = setOf(AppThemeCategory.MINIMAL),
            light = AppThemePreset(
                id = DEFAULT_LIGHT_ID,
                familyId = "obsidian",
                familyName = "Obsidian",
                name = "Porcelain",
                subtitle = "Crisp minimal light",
                isDark = false,
                isMulticolor = false,
                categories = setOf(AppThemeCategory.MINIMAL),
                background = MonoLightBg,
                surface = MonoLightSurface,
                primary = MonoLightPrimary,
                onPrimary = MonoLightOnPrimary,
                secondary = Color(0xFF42424A),
                onSecondary = Color.White,
                tertiary = Color(0xFF6B6B76),
                onTertiary = Color.White,
                textPrimary = MonoLightTextPrimary,
                textSecondary = MonoLightTextSecondary,
                border = MonoLightBorder,
                surfaceHigh = MonoLightSurfaceHigh,
                surfaceVariant = MonoLightSurfaceVariant,
                borderSubtle = MonoLightBorderSubtle,
                mutedText = MonoLightTextMuted,
                highlightBg = Color(0xFFFFEB3B),
                highlightText = Color(0xFF111112),
                error = Color(0xFFDC2626)
            ),
            dark = AppThemePreset(
                id = DEFAULT_DARK_ID,
                familyId = "obsidian",
                familyName = "Obsidian",
                name = "Obsidian",
                subtitle = "Signature monochrome dark",
                isDark = true,
                isMulticolor = false,
                categories = setOf(AppThemeCategory.MINIMAL),
                background = MonoDarkBg,
                surface = MonoDarkSurface,
                primary = MonoDarkPrimary,
                onPrimary = MonoDarkOnPrimary,
                secondary = Color(0xFFD4D4DC),
                onSecondary = Color(0xFF111112),
                tertiary = Color(0xFFA0A0AA),
                onTertiary = Color(0xFF111112),
                textPrimary = MonoDarkTextPrimary,
                textSecondary = MonoDarkTextSecondary,
                border = MonoDarkBorder,
                surfaceHigh = MonoDarkSurfaceHigh,
                surfaceVariant = MonoDarkSurfaceVariant,
                borderSubtle = MonoDarkBorderSubtle,
                mutedText = MonoDarkTextMuted,
                highlightBg = Color(0xFFFACC15),
                highlightText = Color(0xFF111112),
                error = Color(0xFFF87171)
            )
        ),

        // 2. Creamy Vibrant — Clean creamy-white background with bold, fully saturated colors
        family(
            "creamy_vibrant", "Creamy Vibrant", "Cream canvas with bold primary colors",
            AppThemeCategory.VIBRANT, AppThemeCategory.WARM,
            light = { cats ->
                makeMulticolorVariant(
                    "creamy_vibrant_light", "creamy_vibrant", "Creamy Vibrant", "Creamy Vibrant", "Bold colors on warm cream",
                    isDark = false, categories = cats,
                    bg = 0xFFF8F1E3, surface = 0xFFFFFCF5,
                    primary = 0xFF2563EB, onPrimary = 0xFFFFFFFF,
                    secondary = 0xFFD92626, onSecondary = 0xFFFFFFFF,
                    tertiary = 0xFF7C3AED, onTertiary = 0xFFFFFFFF,
                    text = 0xFF1A1410, textSec = 0xFF473D34, border = 0xFFD8CBB4,
                    bgGradStart = null, bgGradMid = null, bgGradEnd = null,
                    accents = listOf(
                        0xFFE11D2E, // vibrant red
                        0xFF16A34A, // vibrant green
                        0xFF2563EB, // vibrant blue
                        0xFFEAB308, // vibrant yellow
                        0xFFEA580C, // vibrant orange
                        0xFF7C3AED  // vibrant purple
                    ),
                    boldSaturated = true,
                    disableGradients = true
                )
            },
            dark = { cats ->
                makeMulticolorVariant(
                    "creamy_vibrant_dark", "creamy_vibrant", "Creamy Vibrant", "Creamy Vibrant", "Bold colors on warm espresso",
                    isDark = true, categories = cats,
                    bg = 0xFF17130F, surface = 0xFF231D17,
                    primary = 0xFF2563EB, onPrimary = 0xFFFFFFFF,
                    secondary = 0xFFE11D2E, onSecondary = 0xFFFFFFFF,
                    tertiary = 0xFF7C3AED, onTertiary = 0xFFFFFFFF,
                    text = 0xFFFFF8EC, textSec = 0xFFD6CBB8, border = 0xFF4D4236,
                    bgGradStart = null, bgGradMid = null, bgGradEnd = null,
                    accents = listOf(
                        0xFFEF4444, // vibrant red
                        0xFF22C55E, // vibrant green
                        0xFF3B82F6, // vibrant blue
                        0xFFFACC15, // vibrant yellow
                        0xFFF97316, // vibrant orange
                        0xFF9333EA  // vibrant purple
                    ),
                    boldSaturated = true,
                    disableGradients = true
                )
            }
        ),

        // 3. Color Pop — Pure white background with solid colorful buttons and zero gradients
        family(
            "color_pop", "Color Pop", "Pure white, solid buttons, no gradients",
            AppThemeCategory.VIBRANT,
            light = { cats ->
                makeMulticolorVariant(
                    "color_pop_light", "color_pop", "Color Pop", "Color Pop", "Flat bold colors on pure white",
                    isDark = false, categories = cats,
                    bg = 0xFFFFFFFF, surface = 0xFFFFFFFF,
                    primary = 0xFF2563EB, onPrimary = 0xFFFFFFFF,
                    secondary = 0xFFE11D48, onSecondary = 0xFFFFFFFF,
                    tertiary = 0xFF15803D, onTertiary = 0xFFFFFFFF,
                    text = 0xFF0E0E14, textSec = 0xFF3A3A48, border = 0xFFD4D4DE,
                    bgGradStart = null, bgGradMid = null, bgGradEnd = null,
                    accents = listOf(
                        0xFFE11D48, // crimson rose
                        0xFF2563EB, // royal blue
                        0xFF16A34A, // emerald green
                        0xFFFACC15, // sunny yellow
                        0xFFEA580C, // vivid orange
                        0xFF7C3AED  // bold violet
                    ),
                    boldSaturated = true,
                    solidColorfulButtons = true,
                    disableGradients = true
                )
            },
            dark = { cats ->
                makeMulticolorVariant(
                    "color_pop_dark", "color_pop", "Color Pop", "Color Pop", "Flat bold colors on charcoal",
                    isDark = true, categories = cats,
                    bg = 0xFF14141B, surface = 0xFF1E1E28,
                    primary = 0xFF60A5FA, onPrimary = 0xFF0E0E14,
                    secondary = 0xFFFB7185, onSecondary = 0xFF0E0E14,
                    tertiary = 0xFF4ADE80, onTertiary = 0xFF0E0E14,
                    text = 0xFFFFFFFF, textSec = 0xFFD6D6E4, border = 0xFF3A3A4A,
                    bgGradStart = null, bgGradMid = null, bgGradEnd = null,
                    accents = listOf(
                        0xFFE11D48, // crimson rose
                        0xFF2563EB, // royal blue
                        0xFF16A34A, // emerald green
                        0xFFFACC15, // sunny yellow
                        0xFFEA580C, // vivid orange
                        0xFF7C3AED  // bold violet
                    ),
                    boldSaturated = true,
                    solidColorfulButtons = true,
                    disableGradients = true
                )
            }
        ),

        // 4. Candy Pop — Bubblegum pink, lavender, baby blue, peach, mint, coral
        family(
            "candy_pop", "Candy Pop", "Pink, lavender, sky, peach & mint",
            AppThemeCategory.PASTEL, AppThemeCategory.VIBRANT,
            light = { cats ->
                makeMulticolorVariant(
                    "candy_pop_light", "candy_pop", "Candy Pop", "Candy Pop", "Sweet multicolor pastel",
                    isDark = false, categories = cats,
                    bg = 0xFFFFEEF8, surface = 0xFFFFF8FC,
                    primary = 0xFFD81B7A, onPrimary = 0xFFFFFFFF,
                    secondary = 0xFF7C3AED, onSecondary = 0xFFFFFFFF,
                    tertiary = 0xFF0284C7, onTertiary = 0xFFFFFFFF,
                    text = 0xFF28102A, textSec = 0xFF5E3361, border = 0xFFECBCE0,
                    bgGradStart = 0xFFFFDCF0, bgGradMid = 0xFFEEE4FF, bgGradEnd = 0xFFD8F3FF,
                    accents = listOf(
                        0xFFFF79B8, // bubblegum pink
                        0xFFB39DFF, // lavender
                        0xFF69C6FF, // baby blue
                        0xFFFFB48A, // peach
                        0xFF6CE5BA, // mint
                        0xFFFF8282  // coral
                    )
                )
            },
            dark = { cats ->
                makeMulticolorVariant(
                    "candy_pop_dark", "candy_pop", "Candy Pop", "Candy Pop", "Neon candy twilight",
                    isDark = true, categories = cats,
                    bg = 0xFF181128, surface = 0xFF231938,
                    primary = 0xFFFF79C6, onPrimary = 0xFF240619,
                    secondary = 0xFF9DE2FF, onSecondary = 0xFF042233,
                    tertiary = 0xFF7BF2C8, onTertiary = 0xFF032619,
                    text = 0xFFFFF4FB, textSec = 0xFFD8C2E6, border = 0xFF4A366E,
                    bgGradStart = 0xFF2A122E, bgGradMid = 0xFF181533, bgGradEnd = 0xFF102436,
                    accents = listOf(
                        0xFFFF6FB5, // bubblegum pink
                        0xFFBC9BFF, // lavender
                        0xFF66CFFF, // baby blue
                        0xFFFFAC7A, // peach
                        0xFF64E8B6, // mint
                        0xFFFF7C7C  // coral
                    )
                )
            }
        ),

        // 3. Tropical Paradise — Turquoise, ocean blue, coral, sunny yellow, tropical green, pink
        family(
            "tropical_paradise", "Tropical Paradise", "Turquoise, coral, sun & jungle green",
            AppThemeCategory.NATURE, AppThemeCategory.VIBRANT,
            light = { cats ->
                makeMulticolorVariant(
                    "tropical_paradise_light", "tropical_paradise", "Tropical Paradise", "Tropical Paradise", "Sunlit island colors",
                    isDark = false, categories = cats,
                    bg = 0xFFDFFBF7, surface = 0xFFF4FFFD,
                    primary = 0xFF007A73, onPrimary = 0xFFFFFFFF,
                    secondary = 0xFFE0484D, onSecondary = 0xFFFFFFFF,
                    tertiary = 0xFF0369A1, onTertiary = 0xFFFFFFFF,
                    text = 0xFF07292D, textSec = 0xFF1F5861, border = 0xFF8EDBD3,
                    bgGradStart = 0xFFC5F7EE, bgGradMid = 0xFFFFF4C8, bgGradEnd = 0xFFFFE0E8,
                    accents = listOf(
                        0xFF2AD9C6, // turquoise
                        0xFF38A8FF, // ocean blue
                        0xFFFF7A66, // coral
                        0xFFFFD84D, // sunny yellow
                        0xFF44D67A, // tropical green
                        0xFFFF74B2  // hibiscus pink
                    )
                )
            },
            dark = { cats ->
                makeMulticolorVariant(
                    "tropical_paradise_dark", "tropical_paradise", "Tropical Paradise", "Tropical Paradise", "Lagoon glow at dusk",
                    isDark = true, categories = cats,
                    bg = 0xFF08222B, surface = 0xFF10313D,
                    primary = 0xFF2CE6CF, onPrimary = 0xFF03211E,
                    secondary = 0xFFFF866B, onSecondary = 0xFF2E0B05,
                    tertiary = 0xFFFEDB47, onTertiary = 0xFF261D00,
                    text = 0xFFEDFFFD, textSec = 0xFFA4D6DC, border = 0xFF24596B,
                    bgGradStart = 0xFF072C33, bgGradMid = 0xFF0A2438, bgGradEnd = 0xFF29142B,
                    accents = listOf(
                        0xFF2CE6CF, // turquoise
                        0xFF47B3FF, // ocean blue
                        0xFFFF7D6B, // coral
                        0xFFFFD94A, // sunny yellow
                        0xFF4AE685, // tropical green
                        0xFFFF75BA  // hibiscus pink
                    )
                )
            }
        ),

        // 4. Aurora — Violet, electric blue, teal, emerald, pink, cyan
        family(
            "aurora", "Aurora", "Violet, electric blue, teal & pink",
            AppThemeCategory.VIBRANT, AppThemeCategory.NATURE,
            light = { cats ->
                makeMulticolorVariant(
                    "aurora_light", "aurora", "Aurora", "Aurora", "Northern lights prism",
                    isDark = false, categories = cats,
                    bg = 0xFFE6F4FF, surface = 0xFFF6FAFF,
                    primary = 0xFF5B21B6, onPrimary = 0xFFFFFFFF,
                    secondary = 0xFF0F766E, onSecondary = 0xFFFFFFFF,
                    tertiary = 0xFFDB2777, onTertiary = 0xFFFFFFFF,
                    text = 0xFF121836, textSec = 0xFF354270, border = 0xFFAED0F5,
                    bgGradStart = 0xFFE8DAFF, bgGradMid = 0xFFD0F4FF, bgGradEnd = 0xFFCFFCE8,
                    accents = listOf(
                        0xFFA46DFF, // violet
                        0xFF4A94FF, // electric blue
                        0xFF2CD4C7, // teal
                        0xFF3CD993, // emerald
                        0xFFFF6EB4, // aurora pink
                        0xFF36D7F7  // cyan
                    )
                )
            },
            dark = { cats ->
                makeMulticolorVariant(
                    "aurora_dark", "aurora", "Aurora", "Aurora", "Arctic sky ribbons",
                    isDark = true, categories = cats,
                    bg = 0xFF0C152B, surface = 0xFF152240,
                    primary = 0xFF2EE6CE, onPrimary = 0xFF03211E,
                    secondary = 0xFFB78BFF, onSecondary = 0xFF1A0738,
                    tertiary = 0xFFFF72C6, onTertiary = 0xFF2E051E,
                    text = 0xFFF0F9FF, textSec = 0xFFACC6E6, border = 0xFF2A4473,
                    bgGradStart = 0xFF1C103A, bgGradMid = 0xFF0A2036, bgGradEnd = 0xFF072B29,
                    accents = listOf(
                        0xFFB37AFF, // violet
                        0xFF549BFF, // electric blue
                        0xFF2CE0D1, // teal
                        0xFF3DE89E, // emerald
                        0xFFFF72BE, // aurora pink
                        0xFF40DDFC  // cyan
                    )
                )
            }
        ),

        // 5. Sunset Festival — Orange, coral, magenta, golden yellow, rose, purple
        family(
            "sunset_festival", "Sunset Festival", "Orange, magenta, gold & purple",
            AppThemeCategory.WARM, AppThemeCategory.VIBRANT,
            light = { cats ->
                makeMulticolorVariant(
                    "sunset_festival_light", "sunset_festival", "Sunset Festival", "Sunset Festival", "Golden hour carnival",
                    isDark = false, categories = cats,
                    bg = 0xFFFFE7D9, surface = 0xFFFFF6F0,
                    primary = 0xFFC83E10, onPrimary = 0xFFFFFFFF,
                    secondary = 0xFFAE1B7E, onSecondary = 0xFFFFFFFF,
                    tertiary = 0xFF6D28D9, onTertiary = 0xFFFFFFFF,
                    text = 0xFF341016, textSec = 0xFF692D36, border = 0xFFF2B2A2,
                    bgGradStart = 0xFFFFE8AD, bgGradMid = 0xFFFFD0BF, bgGradEnd = 0xFFF0C7FF,
                    accents = listOf(
                        0xFFFF9242, // tangerine orange
                        0xFFFF6E6E, // warm coral
                        0xFFE855C4, // magenta
                        0xFFFFCA45, // golden yellow
                        0xFFFF6B9E, // festival rose
                        0xFF9F6EFF  // twilight purple
                    )
                )
            },
            dark = { cats ->
                makeMulticolorVariant(
                    "sunset_festival_dark", "sunset_festival", "Sunset Festival", "Sunset Festival", "Amber dusk & neon rose",
                    isDark = true, categories = cats,
                    bg = 0xFF241126, surface = 0xFF331936,
                    primary = 0xFFFF984F, onPrimary = 0xFF2E1100,
                    secondary = 0xFFFF68BD, onSecondary = 0xFF2E041D,
                    tertiary = 0xFFFFD24D, onTertiary = 0xFF291D00,
                    text = 0xFFFFF2F0, textSec = 0xFFE3B8C8, border = 0xFF66325C,
                    bgGradStart = 0xFF361B12, bgGradMid = 0xFF2B122E, bgGradEnd = 0xFF1E1038,
                    accents = listOf(
                        0xFFFF9447, // orange
                        0xFFFF706B, // coral
                        0xFFED5CC9, // magenta
                        0xFFFFCF4A, // golden yellow
                        0xFFFF6BA3, // rose
                        0xFFA97AFF  // purple
                    )
                )
            }
        ),

        // 6. Ocean Reef — Deep blue, aqua, turquoise, seafoam green, coral, sand
        family(
            "ocean_reef", "Ocean Reef", "Sapphire, aqua, coral & warm sand",
            AppThemeCategory.NATURE,
            light = { cats ->
                makeMulticolorVariant(
                    "ocean_reef_light", "ocean_reef", "Ocean Reef", "Ocean Reef", "Coral reef daylight",
                    isDark = false, categories = cats,
                    bg = 0xFFD9F0FF, surface = 0xFFF2FAFF,
                    primary = 0xFF0B4F9E, onPrimary = 0xFFFFFFFF,
                    secondary = 0xFF007A82, onSecondary = 0xFFFFFFFF,
                    tertiary = 0xFFC94436, onTertiary = 0xFFFFFFFF,
                    text = 0xFF082238, textSec = 0xFF234D6E, border = 0xFF9ACAE8,
                    bgGradStart = 0xFFC7E6FF, bgGradMid = 0xFFD1FAF5, bgGradEnd = 0xFFFFEBD6,
                    accents = listOf(
                        0xFF3B82F6, // deep blue
                        0xFF2DD4F7, // aqua
                        0xFF2AD1C9, // turquoise
                        0xFF5AE0A8, // seafoam green
                        0xFFFF826E, // reef coral
                        0xFFF0C684  // warm sand
                    )
                )
            },
            dark = { cats ->
                makeMulticolorVariant(
                    "ocean_reef_dark", "ocean_reef", "Ocean Reef", "Ocean Reef", "Bioluminescent reef",
                    isDark = true, categories = cats,
                    bg = 0xFF081D33, surface = 0xFF102C47,
                    primary = 0xFF47C5FF, onPrimary = 0xFF031B2B,
                    secondary = 0xFFFF8770, onSecondary = 0xFF2E0B05,
                    tertiary = 0xFF5FE8B0, onTertiary = 0xFF042618,
                    text = 0xFFEDF8FF, textSec = 0xFFA2C9E0, border = 0xFF234E73,
                    bgGradStart = 0xFF061B38, bgGradMid = 0xFF082D3B, bgGradEnd = 0xFF291D1A,
                    accents = listOf(
                        0xFF4D94FF, // deep blue
                        0xFF38D9FA, // aqua
                        0xFF2CE0D1, // turquoise
                        0xFF5CEBA8, // seafoam green
                        0xFFFF856E, // reef coral
                        0xFFF2C98A  // warm sand
                    )
                )
            }
        ),

        // 7. Sakura Garden — Cherry blossom pink, rose, peach, cream, soft purple, mint
        family(
            "sakura_garden", "Sakura Garden", "Blossom pink, peach, lilac & mint",
            AppThemeCategory.PASTEL, AppThemeCategory.NATURE,
            light = { cats ->
                makeMulticolorVariant(
                    "sakura_garden_light", "sakura_garden", "Sakura Garden", "Sakura Garden", "Spring petal breeze",
                    isDark = false, categories = cats,
                    bg = 0xFFFFE6EE, surface = 0xFFFFF8FA,
                    primary = 0xFFBE185D, onPrimary = 0xFFFFFFFF,
                    secondary = 0xFF7E43B8, onSecondary = 0xFFFFFFFF,
                    tertiary = 0xFF0D7A5F, onTertiary = 0xFFFFFFFF,
                    text = 0xFF301020, textSec = 0xFF66314A, border = 0xFFF0B6CB,
                    bgGradStart = 0xFFFFD8E6, bgGradMid = 0xFFFFF3E0, bgGradEnd = 0xFFE3F9EC,
                    accents = listOf(
                        0xFFFF91BA, // cherry blossom pink
                        0xFFFC6F92, // petal rose
                        0xFFFFBA94, // soft peach
                        0xFFF7E0B0, // warm cream
                        0xFFC3A3F5, // soft purple
                        0xFF7FE0B8  // garden mint
                    )
                )
            },
            dark = { cats ->
                makeMulticolorVariant(
                    "sakura_garden_dark", "sakura_garden", "Sakura Garden", "Sakura Garden", "Moonlit cherry garden",
                    isDark = true, categories = cats,
                    bg = 0xFF241221, surface = 0xFF321B2E,
                    primary = 0xFFFF94C2, onPrimary = 0xFF2E0718,
                    secondary = 0xFFD0AEFF, onSecondary = 0xFF1F0A38,
                    tertiary = 0xFF7CE8BE, onTertiary = 0xFF042619,
                    text = 0xFFFFF2F7, textSec = 0xFFE3BBD0, border = 0xFF63375A,
                    bgGradStart = 0xFF2E1220, bgGradMid = 0xFF211630, bgGradEnd = 0xFF112622,
                    accents = listOf(
                        0xFFFF91C0, // cherry blossom pink
                        0xFFFF6E91, // petal rose
                        0xFFFFB48A, // soft peach
                        0xFFF5DFB3, // warm cream
                        0xFFC4A1FF, // soft purple
                        0xFF78E6B8  // garden mint
                    )
                )
            }
        ),

        // 8. Citrus Pop — Lemon yellow, tangerine, lime green, coral, turquoise, white
        family(
            "citrus_pop", "Citrus Pop", "Lemon, tangerine, lime & turquoise",
            AppThemeCategory.VIBRANT, AppThemeCategory.WARM,
            light = { cats ->
                makeMulticolorVariant(
                    "citrus_pop_light", "citrus_pop", "Citrus Pop", "Citrus Pop", "Zesty fresh splash",
                    isDark = false, categories = cats,
                    bg = 0xFFFFF7CC, surface = 0xFFFFFEF7,
                    primary = 0xFFC04200, onPrimary = 0xFFFFFFFF,
                    secondary = 0xFF007B83, onSecondary = 0xFFFFFFFF,
                    tertiary = 0xFF3C7A00, onTertiary = 0xFFFFFFFF,
                    text = 0xFF261B05, textSec = 0xFF57441A, border = 0xFFE8D17B,
                    bgGradStart = 0xFFFFF2A6, bgGradMid = 0xFFE6FAD0, bgGradEnd = 0xFFD6F7F7,
                    accents = listOf(
                        0xFFFFDD33, // lemon yellow
                        0xFFFF9336, // tangerine
                        0xFF7ED936, // lime green
                        0xFFFF7666, // coral
                        0xFF2CD4CC, // turquoise
                        0xFFEAF3FF  // crisp ice white
                    )
                )
            },
            dark = { cats ->
                makeMulticolorVariant(
                    "citrus_pop_dark", "citrus_pop", "Citrus Pop", "Citrus Pop", "Electric citrus night",
                    isDark = true, categories = cats,
                    bg = 0xFF171F14, surface = 0xFF222E1E,
                    primary = 0xFFFFE047, onPrimary = 0xFF241D00,
                    secondary = 0xFF35E0D5, onSecondary = 0xFF03211E,
                    tertiary = 0xFFFF9245, onTertiary = 0xFF2E1200,
                    text = 0xFFFFFDF0, textSec = 0xFFC7D9B4, border = 0xFF455E3A,
                    bgGradStart = 0xFF26210C, bgGradMid = 0xFF142416, bgGradEnd = 0xFF0C2629,
                    accents = listOf(
                        0xFFFFDF38, // lemon yellow
                        0xFFFF9438, // tangerine
                        0xFF8BE83C, // lime green
                        0xFFFF7866, // coral
                        0xFF30E0D5, // turquoise
                        0xFFF0F4FA  // crisp white
                    )
                )
            }
        ),

        // 9. Retro Arcade — Electric purple, neon pink, cyan, royal blue, orange, yellow
        family(
            "retro_arcade", "Retro Arcade", "Neon purple, pink, cyan & gold",
            AppThemeCategory.VIBRANT,
            light = { cats ->
                makeMulticolorVariant(
                    "retro_arcade_light", "retro_arcade", "Retro Arcade", "Retro Arcade", "80s pop poster energy",
                    isDark = false, categories = cats,
                    bg = 0xFFE9E2FF, surface = 0xFFFAF8FF,
                    primary = 0xFF6D28D9, onPrimary = 0xFFFFFFFF,
                    secondary = 0xFFD9147A, onSecondary = 0xFFFFFFFF,
                    tertiary = 0xFF0369A1, onTertiary = 0xFFFFFFFF,
                    text = 0xFF170B36, textSec = 0xFF452E78, border = 0xFFC1AEF5,
                    bgGradStart = 0xFFE0D1FF, bgGradMid = 0xFFD4F1FF, bgGradEnd = 0xFFFFD8EC,
                    accents = listOf(
                        0xFF9C5CFF, // electric purple
                        0xFFFF4DA6, // neon pink
                        0xFF21D4F0, // arcade cyan
                        0xFF437BFF, // royal blue
                        0xFFFF8F33, // arcade orange
                        0xFFFFD429  // coin yellow
                    )
                )
            },
            dark = { cats ->
                makeMulticolorVariant(
                    "retro_arcade_dark", "retro_arcade", "Retro Arcade", "Retro Arcade", "Midnight cabinet glow",
                    isDark = true, categories = cats,
                    bg = 0xFF110E28, surface = 0xFF1B163D,
                    primary = 0xFFFF4EB8, onPrimary = 0xFF29021A,
                    secondary = 0xFF33E8FF, onSecondary = 0xFF00242B,
                    tertiary = 0xFFFFD83B, onTertiary = 0xFF241D00,
                    text = 0xFFF7F2FF, textSec = 0xFFC4B5ED, border = 0xFF3F337A,
                    bgGradStart = 0xFF220E38, bgGradMid = 0xFF101336, bgGradEnd = 0xFF09243A,
                    accents = listOf(
                        0xFFB06BFF, // electric purple
                        0xFFFF4EB8, // neon pink
                        0xFF2EE8FF, // cyan
                        0xFF5C8CFF, // royal blue
                        0xFFFF9638, // orange
                        0xFFFFDB3D  // yellow
                    )
                )
            }
        ),

        // 10. Rainbow Pastel — Baby pink, sky blue, lilac, mint, butter yellow, peach
        family(
            "rainbow_pastel", "Rainbow Pastel", "Pink, sky, lilac, mint, butter & peach",
            AppThemeCategory.PASTEL,
            light = { cats ->
                makeMulticolorVariant(
                    "rainbow_pastel_light", "rainbow_pastel", "Rainbow Pastel", "Rainbow Pastel", "Soft dreamy rainbow",
                    isDark = false, categories = cats,
                    bg = 0xFFF4ECFF, surface = 0xFFFFFDFF,
                    primary = 0xFF7B4EC9, onPrimary = 0xFFFFFFFF,
                    secondary = 0xFF1976A8, onSecondary = 0xFFFFFFFF,
                    tertiary = 0xFFC94A7B, onTertiary = 0xFFFFFFFF,
                    text = 0xFF241933, textSec = 0xFF57446E, border = 0xFFD9C7ED,
                    bgGradStart = 0xFFFFE0EC, bgGradMid = 0xFFE3F2FF, bgGradEnd = 0xFFFFF4D1,
                    accents = listOf(
                        0xFFFFA3C7, // baby pink
                        0xFF87CCFF, // sky blue
                        0xFFC5A3FF, // lilac
                        0xFF86E8C2, // mint
                        0xFFFFE380, // butter yellow
                        0xFFFFB994  // peach
                    )
                )
            },
            dark = { cats ->
                makeMulticolorVariant(
                    "rainbow_pastel_dark", "rainbow_pastel", "Rainbow Pastel", "Rainbow Pastel", "Soft glowing macaron",
                    isDark = true, categories = cats,
                    bg = 0xFF1A1726, surface = 0xFF252136,
                    primary = 0xFFFFA6C9, onPrimary = 0xFF290817,
                    secondary = 0xFF8AD1FF, onSecondary = 0xFF062133,
                    tertiary = 0xFF8CEBC6, onTertiary = 0xFF052418,
                    text = 0xFFFCF7FF, textSec = 0xFFD1C5E3, border = 0xFF4A4269,
                    bgGradStart = 0xFF291A2B, bgGradMid = 0xFF181E30, bgGradEnd = 0xFF1C2926,
                    accents = listOf(
                        0xFFFFA3C7, // baby pink
                        0xFF8AD1FF, // sky blue
                        0xFFC9A8FF, // lilac
                        0xFF8CEBC6, // mint
                        0xFFFFE685, // butter yellow
                        0xFFFFBE99  // peach
                    )
                )
            }
        )
    )

    val all: List<AppThemePreset> = families.flatMap { listOf(it.light, it.dark) }

    private val byId: Map<String, AppThemePreset> = all.associateBy { it.id }
    private val familyById: Map<String, AppThemeFamily> = families.associateBy { it.id }

    private val legacyIdMap: Map<String, String> = mapOf(
        "amoled_pure" to DEFAULT_DARK_ID,
        "graphite" to DEFAULT_DARK_ID,
        "paper_ink" to DEFAULT_LIGHT_ID,
        "nord_dark" to "aurora_dark",
        "glacier_dark" to "aurora_dark",
        "glacier_light" to "aurora_light",
        "royal_purple_dark" to "retro_arcade_dark",
        "royal_purple_light" to "retro_arcade_light",
        "lavender_mist" to "rainbow_pastel_light",
        "lavender_light" to "rainbow_pastel_light",
        "lavender_dark" to "rainbow_pastel_dark",
        "berry_light" to "candy_pop_light",
        "berry_dark" to "candy_pop_dark",
        "sage_linen" to "rainbow_pastel_light",
        "sky_cloud" to "rainbow_pastel_light",
        "sky_light" to "ocean_reef_light",
        "sky_dark" to "ocean_reef_dark",
        "blush_petal" to "sakura_garden_light",
        "sakura_light" to "sakura_garden_light",
        "sakura_dark" to "sakura_garden_dark",
        "sakura_night" to "sakura_garden_dark",
        "cream_matcha" to "sakura_garden_light",
        "matcha_light" to "sakura_garden_light",
        "matcha_dark" to "sakura_garden_dark",
        "sand_dune" to "ocean_reef_light",
        "peach_sorbet" to "rainbow_pastel_light",
        "peach_light" to "rainbow_pastel_light",
        "peach_dark" to "rainbow_pastel_dark",
        "mint_breeze" to "tropical_paradise_light",
        "mint_light" to "tropical_paradise_light",
        "mint_dark" to "tropical_paradise_dark",
        "emerald_light" to "tropical_paradise_light",
        "emerald_dark" to "tropical_paradise_dark",
        "emerald_pro" to "tropical_paradise_dark",
        "forest_night" to "tropical_paradise_dark",
        "botanical_light" to "tropical_paradise_light",
        "turquoise_light" to "tropical_paradise_light",
        "turquoise_dark" to "tropical_paradise_dark",
        "teal_slate_light" to "ocean_reef_light",
        "teal_slate_dark" to "ocean_reef_dark",
        "fjord_teal" to "ocean_reef_dark",
        "ocean_light" to "ocean_reef_light",
        "ocean_dark" to "ocean_reef_dark",
        "ocean_abyss" to "ocean_reef_dark",
        "sunset_light" to "sunset_festival_light",
        "sunset_dark" to "sunset_festival_dark",
        "sunset_coral" to "sunset_festival_dark",
        "tangerine_light" to "citrus_pop_light",
        "tangerine_dark" to "citrus_pop_dark",
        "honey_light" to "citrus_pop_light",
        "honey_dark" to "citrus_pop_dark",
        "honey_amber" to "citrus_pop_light",
        "citrus_lime_light" to "citrus_pop_light",
        "citrus_lime_dark" to "citrus_pop_dark",
        "crimson_light" to "sunset_festival_light",
        "crimson_dark" to "sunset_festival_dark",
        "crimson_noir" to "sunset_festival_dark",
        "indigo_light" to "retro_arcade_light",
        "indigo_dark" to "retro_arcade_dark",
        "midnight_indigo" to "retro_arcade_dark",
        "tokyo_night" to "retro_arcade_dark",
        "dracula" to "retro_arcade_dark",
        "cyber_teal" to "aurora_dark",
        "plum_light" to "candy_pop_light",
        "plum_dark" to "candy_pop_dark",
        "sepia_light" to DEFAULT_LIGHT_ID,
        "sepia_dark" to DEFAULT_DARK_ID,
        "terracotta_light" to "sunset_festival_light",
        "terracotta_dark" to "sunset_festival_dark",
        "terracotta" to "sunset_festival_dark"
    )

    fun findById(id: String?): AppThemePreset {
        if (id == null) return byId.getValue(DEFAULT_DARK_ID)
        byId[id]?.let { return it }
        val mapped = legacyIdMap[id]
        return if (mapped != null) byId[mapped] ?: byId.getValue(DEFAULT_DARK_ID)
        else byId.getValue(DEFAULT_DARK_ID)
    }

    fun findFamily(familyId: String?): AppThemeFamily =
        familyById[familyId] ?: familyById.getValue("obsidian")

    fun variantFor(currentId: String?, isDark: Boolean): AppThemePreset {
        val current = findById(currentId)
        val fam = findFamily(current.familyId)
        return fam.variant(isDark)
    }

    fun toggledVariant(currentId: String?): AppThemePreset {
        val current = findById(currentId)
        return findFamily(current.familyId).variant(!current.isDark)
    }

    fun filter(category: AppThemeCategory): List<AppThemePreset> =
        if (category == AppThemeCategory.ALL) all else all.filter { category in it.categories }

    fun filterFamilies(category: AppThemeCategory): List<AppThemeFamily> =
        if (category == AppThemeCategory.ALL) families else families.filter { category in it.categories }
}
