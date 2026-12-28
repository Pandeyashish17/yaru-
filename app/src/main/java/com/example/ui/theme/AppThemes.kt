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
    val bgGradientEnd: Color? = null
) {
    val hasGradient: Boolean
        get() = bgGradientStart != null && bgGradientEnd != null

    fun toColorScheme(): ColorScheme {
        val primaryContainer = if (isDark) {
            lerp(surface, primary, 0.24f)
        } else {
            lerp(surface, primary, 0.18f)
        }
        val onPrimaryContainer = if (isDark) {
            lerp(textPrimary, primary, 0.22f)
        } else {
            lerp(textPrimary, primary, 0.28f)
        }
        val secondaryContainer = if (isDark) {
            lerp(surface, secondary, 0.24f)
        } else {
            lerp(surface, secondary, 0.18f)
        }
        val onSecondaryContainer = if (isDark) {
            lerp(textPrimary, secondary, 0.18f)
        } else {
            lerp(textPrimary, secondary, 0.24f)
        }
        val tertiaryContainer = if (isDark) {
            lerp(surface, tertiary, 0.22f)
        } else {
            lerp(surface, tertiary, 0.16f)
        }
        val onTertiaryContainer = if (isDark) {
            lerp(textPrimary, tertiary, 0.18f)
        } else {
            lerp(textPrimary, tertiary, 0.24f)
        }
        val surfaceLowest = if (isDark) lerp(background, Color.Black, 0.18f) else lerp(surface, Color.White, 0.35f)
        val surfaceLow = lerp(background, surface, 0.65f)
        val surfaceHighTone = surfaceHigh
        val surfaceHighestTone = surfaceVariant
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
                surfaceContainerHigh = surfaceHighTone,
                surfaceContainerHighest = surfaceHighestTone,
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
                surfaceContainerHigh = surfaceHighTone,
                surfaceContainerHighest = surfaceHighestTone,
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
        val altRow = if (isDark) lerp(background, surface, 0.52f) else lerp(background, surface, 0.42f)
        val green = if (isDark) Color(0xFF4ADE80) else Color(0xFF15803D)
        val greenBg = if (isDark) lerp(surface, green, 0.18f) else lerp(surface, green, 0.13f)
        val amber = if (isDark) Color(0xFFFBBF24) else Color(0xFFC2410C)
        val noteBg = if (isDark) lerp(surface, amber, 0.14f) else lerp(surface, amber, 0.11f)
        val noteBorder = lerp(border, amber, 0.40f)
        val noteText = if (isDark) lerp(textPrimary, amber, 0.28f) else lerp(textPrimary, amber, 0.35f)
        return MonochromeExtendedColors(
            isDark = isDark,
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
            phoneticPillBg = surfaceVariant,
            phoneticPillBorder = border,
            phoneticPillText = textPrimary,
            bgGradientStart = bgGradientStart,
            bgGradientEnd = bgGradientEnd,
            secondaryAccent = secondary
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

private fun makeVariant(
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
    bgGradStart: Long? = null,
    bgGradEnd: Long? = null,
    highlightBg: Long = if (isDark) 0xFFFACC15 else 0xFFFFEB3B,
    highlightText: Long = 0xFF111112,
    error: Long = if (isDark) 0xFFFCA5A5 else 0xFFB91C1C
): AppThemePreset {
    val bgC = Color(bg)
    val surfC = Color(surface)
    val borderC = Color(border)
    val textC = Color(text)
    val textSecC = Color(textSec)
    val surfaceHigh = if (isDark) lerp(surfC, textC, 0.08f) else lerp(bgC, surfC, 0.35f)
    val surfaceVariant = if (isDark) lerp(surfC, textC, 0.13f) else lerp(bgC, borderC, 0.36f)
    val borderSubtle = if (isDark) lerp(surfC, borderC, 0.68f) else lerp(surfC, borderC, 0.62f)
    val muted = lerp(textSecC, surfC, 0.24f)
    return AppThemePreset(
        id = id,
        familyId = familyId,
        familyName = familyName,
        name = variantName,
        subtitle = subtitle,
        isDark = isDark,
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
        bgGradientEnd = bgGradEnd?.let { Color(it) }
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
        // 1. Default Monochrome (Obsidian / Porcelain)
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

        // 2. Royal Purple
        family(
            "royal_purple", "Royal Purple", "Amethyst & regal violet",
            AppThemeCategory.VIBRANT,
            light = { cats ->
                makeVariant(
                    "royal_purple_light", "royal_purple", "Royal Purple", "Royal Purple", "Bright amethyst & plum",
                    isDark = false, categories = cats,
                    bg = 0xFFE5D2FF, surface = 0xFFF2E8FF,
                    primary = 0xFF6D28D9, onPrimary = 0xFFFFFFFF,
                    secondary = 0xFFA21CAF, onSecondary = 0xFFFFFFFF,
                    tertiary = 0xFF4338CA, onTertiary = 0xFFFFFFFF,
                    text = 0xFF21093D, textSec = 0xFF4E2A75, border = 0xFFC09BF2
                )
            },
            dark = { cats ->
                makeVariant(
                    "royal_purple_dark", "royal_purple", "Royal Purple", "Royal Purple", "Deep velvet amethyst",
                    isDark = true, categories = cats,
                    bg = 0xFF1D0E36, surface = 0xFF2C174F,
                    primary = 0xFFC084FC, onPrimary = 0xFF1B0730,
                    secondary = 0xFFF0ABFC, onSecondary = 0xFF2A0930,
                    tertiary = 0xFF93C5FD, onTertiary = 0xFF0A1D3D,
                    text = 0xFFF6EEFF, textSec = 0xFFC9B2EB, border = 0xFF533387
                )
            }
        ),

        // 3. Lavender Dream
        family(
            "lavender", "Lavender Dream", "Soft lilac & periwinkle",
            AppThemeCategory.PASTEL,
            light = { cats ->
                makeVariant(
                    "lavender_light", "lavender", "Lavender Dream", "Lavender Dream", "Soft lilac canvas",
                    isDark = false, categories = cats,
                    bg = 0xFFEDE2FC, surface = 0xFFF7F0FF,
                    primary = 0xFF5B3CE0, onPrimary = 0xFFFFFFFF,
                    secondary = 0xFF8B5CF6, onSecondary = 0xFFFFFFFF,
                    tertiary = 0xFF6366F1, onTertiary = 0xFFFFFFFF,
                    text = 0xFF211338, textSec = 0xFF513E73, border = 0xFFCEB8F5,
                    bgGradStart = 0xFFE9DAFF, bgGradEnd = 0xFFF5E6FA
                )
            },
            dark = { cats ->
                makeVariant(
                    "lavender_dark", "lavender", "Lavender Dream", "Lavender Dream", "Dusk lilac & violet",
                    isDark = true, categories = cats,
                    bg = 0xFF1A1433, surface = 0xFF271F4A,
                    primary = 0xFFC4B5FD, onPrimary = 0xFF1A1138,
                    secondary = 0xFFA5B4FC, onSecondary = 0xFF12183B,
                    tertiary = 0xFFE9D5FF, onTertiary = 0xFF241038,
                    text = 0xFFF4F0FF, textSec = 0xFFBDB2E6, border = 0xFF493C7D,
                    bgGradStart = 0xFF1D1538, bgGradEnd = 0xFF26183D
                )
            }
        ),

        // 4. Sakura Pink
        family(
            "sakura", "Sakura Pink", "Cherry blossom & rose",
            AppThemeCategory.PASTEL, AppThemeCategory.VIBRANT,
            light = { cats ->
                makeVariant(
                    "sakura_light", "sakura", "Sakura Pink", "Sakura Pink", "Blossom pink canvas",
                    isDark = false, categories = cats,
                    bg = 0xFFFCDDE8, surface = 0xFFFFEEF4,
                    primary = 0xFFC2185B, onPrimary = 0xFFFFFFFF,
                    secondary = 0xFFD81B60, onSecondary = 0xFFFFFFFF,
                    tertiary = 0xFF9C27B0, onTertiary = 0xFFFFFFFF,
                    text = 0xFF38091C, textSec = 0xFF6B2945, border = 0xFFF0ACC6,
                    bgGradStart = 0xFFFBD4E3, bgGradEnd = 0xFFFFE6DC
                )
            },
            dark = { cats ->
                makeVariant(
                    "sakura_dark", "sakura", "Sakura Pink", "Sakura Pink", "Twilight plum blossom",
                    isDark = true, categories = cats,
                    bg = 0xFF2E0F1D, surface = 0xFF42182B,
                    primary = 0xFFFF85B3, onPrimary = 0xFF2E0718,
                    secondary = 0xFFF9A8D4, onSecondary = 0xFF2B0A1B,
                    tertiary = 0xFFFDA4AF, onTertiary = 0xFF2E0910,
                    text = 0xFFFFEFF5, textSec = 0xFFE5AEC5, border = 0xFF702D4B,
                    bgGradStart = 0xFF331120, bgGradEnd = 0xFF241129
                )
            }
        ),

        // 5. Bubblegum Berry
        family(
            "berry", "Bubblegum Berry", "Vibrant magenta & berry",
            AppThemeCategory.VIBRANT,
            light = { cats ->
                makeVariant(
                    "berry_light", "berry", "Bubblegum Berry", "Bubblegum Berry", "Vivid berry & orchid",
                    isDark = false, categories = cats,
                    bg = 0xFFFAD8F3, surface = 0xFFFEEBFF,
                    primary = 0xFF9D177B, onPrimary = 0xFFFFFFFF,
                    secondary = 0xFFC026D3, onSecondary = 0xFFFFFFFF,
                    tertiary = 0xFF7E22CE, onTertiary = 0xFFFFFFFF,
                    text = 0xFF33072A, textSec = 0xFF69295B, border = 0xFFECA8DE
                )
            },
            dark = { cats ->
                makeVariant(
                    "berry_dark", "berry", "Bubblegum Berry", "Bubblegum Berry", "Neon berry noir",
                    isDark = true, categories = cats,
                    bg = 0xFF290D2B, surface = 0xFF3D1640,
                    primary = 0xFFF472D0, onPrimary = 0xFF290420,
                    secondary = 0xFFE879F9, onSecondary = 0xFF240529,
                    tertiary = 0xFFC084FC, onTertiary = 0xFF1A072E,
                    text = 0xFFFFEDFA, textSec = 0xFFE0B0D5, border = 0xFF6A2B70
                )
            }
        ),

        // 6. Ocean Blue
        family(
            "ocean", "Ocean Blue", "Deep sapphire & marine cyan",
            AppThemeCategory.NATURE, AppThemeCategory.VIBRANT,
            light = { cats ->
                makeVariant(
                    "ocean_light", "ocean", "Ocean Blue", "Ocean Blue", "Breezy marine blue",
                    isDark = false, categories = cats,
                    bg = 0xFFD4ECFF, surface = 0xFFE8F5FF,
                    primary = 0xFF0353A4, onPrimary = 0xFFFFFFFF,
                    secondary = 0xFF0284C7, onSecondary = 0xFFFFFFFF,
                    tertiary = 0xFF0E7490, onTertiary = 0xFFFFFFFF,
                    text = 0xFF041E3A, textSec = 0xFF1E4C78, border = 0xFF93C5F2,
                    bgGradStart = 0xFFCBE8FF, bgGradEnd = 0xFFD6F4F7
                )
            },
            dark = { cats ->
                makeVariant(
                    "ocean_dark", "ocean", "Ocean Blue", "Ocean Blue", "Abyssal sapphire sea",
                    isDark = true, categories = cats,
                    bg = 0xFF071F3A, surface = 0xFF0E3057,
                    primary = 0xFF38BDF8, onPrimary = 0xFF031A2C,
                    secondary = 0xFF60A5FA, onSecondary = 0xFF051833,
                    tertiary = 0xFF22D3EE, onTertiary = 0xFF031E24,
                    text = 0xFFEBF6FF, textSec = 0xFF9FC8EB, border = 0xFF1F538C,
                    bgGradStart = 0xFF062140, bgGradEnd = 0xFF0A2E3D
                )
            }
        ),

        // 7. Turquoise Lagoon
        family(
            "turquoise", "Turquoise Lagoon", "Tropical aqua & sea glass",
            AppThemeCategory.NATURE, AppThemeCategory.VIBRANT,
            light = { cats ->
                makeVariant(
                    "turquoise_light", "turquoise", "Turquoise Lagoon", "Turquoise Lagoon", "Bright aqua lagoon",
                    isDark = false, categories = cats,
                    bg = 0xFFC4F5F0, surface = 0xFFE0FBF8,
                    primary = 0xFF006E67, onPrimary = 0xFFFFFFFF,
                    secondary = 0xFF0284A8, onSecondary = 0xFFFFFFFF,
                    tertiary = 0xFF0F766E, onTertiary = 0xFFFFFFFF,
                    text = 0xFF032926, textSec = 0xFF16544F, border = 0xFF7AD8CE,
                    bgGradStart = 0xFFBBF4EE, bgGradEnd = 0xFFD1F2FA
                )
            },
            dark = { cats ->
                makeVariant(
                    "turquoise_dark", "turquoise", "Turquoise Lagoon", "Turquoise Lagoon", "Deep coral lagoon",
                    isDark = true, categories = cats,
                    bg = 0xFF06292B, surface = 0xFF0C3D40,
                    primary = 0xFF2DD4BF, onPrimary = 0xFF02211E,
                    secondary = 0xFF38BDF8, onSecondary = 0xFF031B29,
                    tertiary = 0xFF5EEAD4, onTertiary = 0xFF042420,
                    text = 0xFFE6FFFC, textSec = 0xFF99DCD4, border = 0xFF1E6669,
                    bgGradStart = 0xFF052B2E, bgGradEnd = 0xFF092A3D
                )
            }
        ),

        // 8. Mint Green
        family(
            "mint", "Mint Green", "Fresh spearmint & jade",
            AppThemeCategory.NATURE, AppThemeCategory.PASTEL,
            light = { cats ->
                makeVariant(
                    "mint_light", "mint", "Mint Green", "Mint Green", "Cool spearmint breeze",
                    isDark = false, categories = cats,
                    bg = 0xFFCEF5DF, surface = 0xFFE6FBF0,
                    primary = 0xFF0A7347, onPrimary = 0xFFFFFFFF,
                    secondary = 0xFF0D9488, onSecondary = 0xFFFFFFFF,
                    tertiary = 0xFF15803D, onTertiary = 0xFFFFFFFF,
                    text = 0xFF062B1A, textSec = 0xFF1D593E, border = 0xFF84D6AB
                )
            },
            dark = { cats ->
                makeVariant(
                    "mint_dark", "mint", "Mint Green", "Mint Green", "Midnight mint leaf",
                    isDark = true, categories = cats,
                    bg = 0xFF08291A, surface = 0xFF103D28,
                    primary = 0xFF4ADE80, onPrimary = 0xFF04210F,
                    secondary = 0xFF2DD4BF, onSecondary = 0xFF021F1C,
                    tertiary = 0xFF86EFAC, onTertiary = 0xFF052611,
                    text = 0xFFE8FFF2, textSec = 0xFFA1DBB9, border = 0xFF206645
                )
            }
        ),

        // 9. Emerald Forest
        family(
            "emerald", "Emerald Forest", "Lush botanical & pine",
            AppThemeCategory.NATURE,
            light = { cats ->
                makeVariant(
                    "emerald_light", "emerald", "Emerald Forest", "Emerald Forest", "Garden emerald canvas",
                    isDark = false, categories = cats,
                    bg = 0xFFCDEBD7, surface = 0xFFE3F5E9,
                    primary = 0xFF0F6B3E, onPrimary = 0xFFFFFFFF,
                    secondary = 0xFF047857, onSecondary = 0xFFFFFFFF,
                    tertiary = 0xFF3F6212, onTertiary = 0xFFFFFFFF,
                    text = 0xFF0B2918, textSec = 0xFF26543A, border = 0xFF8BC9A0
                )
            },
            dark = { cats ->
                makeVariant(
                    "emerald_dark", "emerald", "Emerald Forest", "Emerald Forest", "Deep pine canopy",
                    isDark = true, categories = cats,
                    bg = 0xFF0B2418, surface = 0xFF143625,
                    primary = 0xFF34D399, onPrimary = 0xFF032116,
                    secondary = 0xFF6EE7B7, onSecondary = 0xFF052419,
                    tertiary = 0xFFA3E635, onTertiary = 0xFF162403,
                    text = 0xFFECFAF2, textSec = 0xFF9ECDB5, border = 0xFF285C42
                )
            }
        ),

        // 10. Matcha Sage
        family(
            "matcha", "Matcha Sage", "Earthy tea green & moss",
            AppThemeCategory.NATURE, AppThemeCategory.PASTEL,
            light = { cats ->
                makeVariant(
                    "matcha_light", "matcha", "Matcha Sage", "Matcha Sage", "Warm matcha & linen",
                    isDark = false, categories = cats,
                    bg = 0xFFDCE8CE, surface = 0xFFEDF4E5,
                    primary = 0xFF3E6327, onPrimary = 0xFFFFFFFF,
                    secondary = 0xFF5D7A36, onSecondary = 0xFFFFFFFF,
                    tertiary = 0xFF4D6B53, onTertiary = 0xFFFFFFFF,
                    text = 0xFF1C2912, textSec = 0xFF425732, border = 0xFFB0C799
                )
            },
            dark = { cats ->
                makeVariant(
                    "matcha_dark", "matcha", "Matcha Sage", "Matcha Sage", "Moss forest evening",
                    isDark = true, categories = cats,
                    bg = 0xFF182414, surface = 0xFF24361F,
                    primary = 0xFFA3D977, onPrimary = 0xFF162609,
                    secondary = 0xFFBEF264, onSecondary = 0xFF1B2605,
                    tertiary = 0xFF9CC5A1, onTertiary = 0xFF0F2112,
                    text = 0xFFF2F8EC, textSec = 0xFFB8CFA8, border = 0xFF3F5937
                )
            }
        ),

        // 11. Sunset Coral (Gradient!)
        family(
            "sunset", "Sunset Coral", "Warm coral-to-rose sunset",
            AppThemeCategory.WARM, AppThemeCategory.VIBRANT,
            light = { cats ->
                makeVariant(
                    "sunset_light", "sunset", "Sunset Coral", "Sunset Coral", "Golden coral sunset",
                    isDark = false, categories = cats,
                    bg = 0xFFFFDACB, surface = 0xFFFFEEE6,
                    primary = 0xFFC93B2B, onPrimary = 0xFFFFFFFF,
                    secondary = 0xFFC2185B, onSecondary = 0xFFFFFFFF,
                    tertiary = 0xFFD97706, onTertiary = 0xFFFFFFFF,
                    text = 0xFF3B100A, textSec = 0xFF702C24, border = 0xFFF5A993,
                    bgGradStart = 0xFFFFDFC4, bgGradEnd = 0xFFFFCCE0
                )
            },
            dark = { cats ->
                makeVariant(
                    "sunset_dark", "sunset", "Sunset Coral", "Sunset Coral", "Twilight dusk gradient",
                    isDark = true, categories = cats,
                    bg = 0xFF2E121B, surface = 0xFF421C29,
                    primary = 0xFFFF8A65, onPrimary = 0xFF2E0D05,
                    secondary = 0xFFF472B6, onSecondary = 0xFF2E081B,
                    tertiary = 0xFFFBBF24, onTertiary = 0xFF291A02,
                    text = 0xFFFFEFEA, textSec = 0xFFE6B1A8, border = 0xFF753546,
                    bgGradStart = 0xFF3B1818, bgGradEnd = 0xFF241236
                )
            }
        ),

        // 12. Tangerine Orange
        family(
            "tangerine", "Tangerine", "Energetic orange & apricot",
            AppThemeCategory.WARM, AppThemeCategory.VIBRANT,
            light = { cats ->
                makeVariant(
                    "tangerine_light", "tangerine", "Tangerine", "Tangerine", "Bright citrus orange",
                    isDark = false, categories = cats,
                    bg = 0xFFFFE0BA, surface = 0xFFFFF0DB,
                    primary = 0xFFB84700, onPrimary = 0xFFFFFFFF,
                    secondary = 0xFFCC5803, onSecondary = 0xFFFFFFFF,
                    tertiary = 0xFFB45309, onTertiary = 0xFFFFFFFF,
                    text = 0xFF381600, textSec = 0xFF6E3810, border = 0xFFF2B370,
                    bgGradStart = 0xFFFFDCB0, bgGradEnd = 0xFFFFE9C7
                )
            },
            dark = { cats ->
                makeVariant(
                    "tangerine_dark", "tangerine", "Tangerine", "Tangerine", "Warm ember & amber",
                    isDark = true, categories = cats,
                    bg = 0xFF2E1605, surface = 0xFF42220B,
                    primary = 0xFFFFA94D, onPrimary = 0xFF2E1400,
                    secondary = 0xFFFB923C, onSecondary = 0xFF2E1202,
                    tertiary = 0xFFFCD34D, onTertiary = 0xFF291C02,
                    text = 0xFFFFF4E8, textSec = 0xFFE8BC92, border = 0xFF75401A
                )
            }
        ),

        // 13. Golden Honey
        family(
            "honey", "Golden Honey", "Sunlit amber & warm gold",
            AppThemeCategory.WARM,
            light = { cats ->
                makeVariant(
                    "honey_light", "honey", "Golden Honey", "Golden Honey", "Sunlit cream & gold",
                    isDark = false, categories = cats,
                    bg = 0xFFFAEBBA, surface = 0xFFFFF6D6,
                    primary = 0xFF945200, onPrimary = 0xFFFFFFFF,
                    secondary = 0xFFB45309, onSecondary = 0xFFFFFFFF,
                    tertiary = 0xFF854D0E, onTertiary = 0xFFFFFFFF,
                    text = 0xFF301C00, textSec = 0xFF664616, border = 0xFFE6C873
                )
            },
            dark = { cats ->
                makeVariant(
                    "honey_dark", "honey", "Golden Honey", "Golden Honey", "Midnight honey gold",
                    isDark = true, categories = cats,
                    bg = 0xFF261C06, surface = 0xFF382A0C,
                    primary = 0xFFFACC15, onPrimary = 0xFF241A02,
                    secondary = 0xFFFBBF24, onSecondary = 0xFF261802,
                    tertiary = 0xFFFDE68A, onTertiary = 0xFF291F05,
                    text = 0xFFFFF9E6, textSec = 0xFFE0CB8B, border = 0xFF69501C
                )
            }
        ),

        // 14. Crimson Rose
        family(
            "crimson", "Crimson Rose", "Bold ruby & velvet wine",
            AppThemeCategory.VIBRANT, AppThemeCategory.WARM,
            light = { cats ->
                makeVariant(
                    "crimson_light", "crimson", "Crimson Rose", "Crimson Rose", "Ruby blush & wine",
                    isDark = false, categories = cats,
                    bg = 0xFFFAD4DC, surface = 0xFFFFE9EE,
                    primary = 0xFFA61238, onPrimary = 0xFFFFFFFF,
                    secondary = 0xFFBE123C, onSecondary = 0xFFFFFFFF,
                    tertiary = 0xFF881337, onTertiary = 0xFFFFFFFF,
                    text = 0xFF360814, textSec = 0xFF6B2437, border = 0xFFEB9EB0
                )
            },
            dark = { cats ->
                makeVariant(
                    "crimson_dark", "crimson", "Crimson Rose", "Crimson Rose", "Deep ruby noir",
                    isDark = true, categories = cats,
                    bg = 0xFF2B0B14, surface = 0xFF3F1320,
                    primary = 0xFFFB7185, onPrimary = 0xFF2E050D,
                    secondary = 0xFFFDA4AF, onSecondary = 0xFF2E0710,
                    tertiary = 0xFFF43F5E, onTertiary = 0xFFFFFFFF,
                    text = 0xFFFFEDF1, textSec = 0xFFE6A8B6, border = 0xFF70283B
                )
            }
        ),

        // 15. Sky Horizon
        family(
            "sky", "Sky Horizon", "Crisp azure & cloud blue",
            AppThemeCategory.PASTEL, AppThemeCategory.NATURE,
            light = { cats ->
                makeVariant(
                    "sky_light", "sky", "Sky Horizon", "Sky Horizon", "Clear morning sky",
                    isDark = false, categories = cats,
                    bg = 0xFFD6E9FF, surface = 0xFFEBF4FF,
                    primary = 0xFF1D4ED8, onPrimary = 0xFFFFFFFF,
                    secondary = 0xFF0284C7, onSecondary = 0xFFFFFFFF,
                    tertiary = 0xFF4338CA, onTertiary = 0xFFFFFFFF,
                    text = 0xFF0A1D42, textSec = 0xFF29467A, border = 0xFF9AC2F5
                )
            },
            dark = { cats ->
                makeVariant(
                    "sky_dark", "sky", "Sky Horizon", "Sky Horizon", "Starlit cobalt night",
                    isDark = true, categories = cats,
                    bg = 0xFF0D1B3B, surface = 0xFF162A57,
                    primary = 0xFF60A5FA, onPrimary = 0xFF051836,
                    secondary = 0xFF38BDF8, onSecondary = 0xFF031A29,
                    tertiary = 0xFF818CF8, onTertiary = 0xFF0D1038,
                    text = 0xFFEDF4FF, textSec = 0xFFA6C0EB, border = 0xFF2D4C8A
                )
            }
        ),

        // 16. Midnight Indigo (Gradient!)
        family(
            "indigo", "Midnight Indigo", "Electric indigo & periwinkle",
            AppThemeCategory.VIBRANT,
            light = { cats ->
                makeVariant(
                    "indigo_light", "indigo", "Midnight Indigo", "Midnight Indigo", "Bright periwinkle blue",
                    isDark = false, categories = cats,
                    bg = 0xFFD9DEFF, surface = 0xFFECEFFF,
                    primary = 0xFF3730A3, onPrimary = 0xFFFFFFFF,
                    secondary = 0xFF4F46E5, onSecondary = 0xFFFFFFFF,
                    tertiary = 0xFF6D28D9, onTertiary = 0xFFFFFFFF,
                    text = 0xFF111342, textSec = 0xFF323675, border = 0xFFA5B0F5,
                    bgGradStart = 0xFFD2DAFF, bgGradEnd = 0xFFE3D4FF
                )
            },
            dark = { cats ->
                makeVariant(
                    "indigo_dark", "indigo", "Midnight Indigo", "Midnight Indigo", "Indigo starlight gradient",
                    isDark = true, categories = cats,
                    bg = 0xFF12153B, surface = 0xFF1D2157,
                    primary = 0xFF818CF8, onPrimary = 0xFF0B0D33,
                    secondary = 0xFFA78BFA, onSecondary = 0xFF170B33,
                    tertiary = 0xFF60A5FA, onTertiary = 0xFF051836,
                    text = 0xFFEEEFFF, textSec = 0xFFADB2ED, border = 0xFF393E87,
                    bgGradStart = 0xFF0E183D, bgGradEnd = 0xFF241342
                )
            }
        ),

        // 17. Aurora Borealis (Gradient!)
        family(
            "aurora", "Aurora", "Northern lights teal & violet",
            AppThemeCategory.VIBRANT, AppThemeCategory.NATURE,
            light = { cats ->
                makeVariant(
                    "aurora_light", "aurora", "Aurora", "Aurora", "Aqua-to-lilac glow",
                    isDark = false, categories = cats,
                    bg = 0xFFCEF2F5, surface = 0xFFE6FAFC,
                    primary = 0xFF0F6B7A, onPrimary = 0xFFFFFFFF,
                    secondary = 0xFF6D28D9, onSecondary = 0xFFFFFFFF,
                    tertiary = 0xFF047857, onTertiary = 0xFFFFFFFF,
                    text = 0xFF092530, textSec = 0xFF294E66, border = 0xFF8ED4E0,
                    bgGradStart = 0xFFC2F5E9, bgGradEnd = 0xFFE2D4FF
                )
            },
            dark = { cats ->
                makeVariant(
                    "aurora_dark", "aurora", "Aurora", "Aurora", "Arctic teal & violet sky",
                    isDark = true, categories = cats,
                    bg = 0xFF0B2230, surface = 0xFF143347,
                    primary = 0xFF2DD4BF, onPrimary = 0xFF03211E,
                    secondary = 0xFFC084FC, onSecondary = 0xFF1E0836,
                    tertiary = 0xFF38BDF8, onTertiary = 0xFF041C2E,
                    text = 0xFFEBFCFF, textSec = 0xFFA2D1E0, border = 0xFF265773,
                    bgGradStart = 0xFF062E2B, bgGradEnd = 0xFF24143D
                )
            }
        ),

        // 18. Peach Blossom (Gradient!)
        family(
            "peach", "Peach Blossom", "Soft apricot & blush cream",
            AppThemeCategory.PASTEL, AppThemeCategory.WARM,
            light = { cats ->
                makeVariant(
                    "peach_light", "peach", "Peach Blossom", "Peach Blossom", "Apricot-to-pink pastel",
                    isDark = false, categories = cats,
                    bg = 0xFFFFE0CE, surface = 0xFFFFF0E7,
                    primary = 0xFFB84323, onPrimary = 0xFFFFFFFF,
                    secondary = 0xFFC24168, onSecondary = 0xFFFFFFFF,
                    tertiary = 0xFFC2640A, onTertiary = 0xFFFFFFFF,
                    text = 0xFF36170E, textSec = 0xFF6B392B, border = 0xFFF2B699,
                    bgGradStart = 0xFFFFE3C7, bgGradEnd = 0xFFFFD6DF
                )
            },
            dark = { cats ->
                makeVariant(
                    "peach_dark", "peach", "Peach Blossom", "Peach Blossom", "Warm dusk apricot",
                    isDark = true, categories = cats,
                    bg = 0xFF2B1714, surface = 0xFF3D221E,
                    primary = 0xFFFFA07A, onPrimary = 0xFF2E0F05,
                    secondary = 0xFFF9A8D4, onSecondary = 0xFF2B0A1B,
                    tertiary = 0xFFFDBA74, onTertiary = 0xFF291402,
                    text = 0xFFFFF0EB, textSec = 0xFFE6B7A8, border = 0xFF6E3F38,
                    bgGradStart = 0xFF301915, bgGradEnd = 0xFF2E1422
                )
            }
        ),

        // 19. Teal Slate
        family(
            "teal_slate", "Fjord Teal", "Cool fjord teal & seafoam",
            AppThemeCategory.NATURE, AppThemeCategory.MINIMAL,
            light = { cats ->
                makeVariant(
                    "teal_slate_light", "teal_slate", "Fjord Teal", "Fjord Teal", "Nordic seafoam slate",
                    isDark = false, categories = cats,
                    bg = 0xFFD2E6E6, surface = 0xFFE6F2F2,
                    primary = 0xFF155E63, onPrimary = 0xFFFFFFFF,
                    secondary = 0xFF0E7490, onSecondary = 0xFFFFFFFF,
                    tertiary = 0xFF3B6E68, onTertiary = 0xFFFFFFFF,
                    text = 0xFF0E2626, textSec = 0xFF315454, border = 0xFF9AC2C2
                )
            },
            dark = { cats ->
                makeVariant(
                    "teal_slate_dark", "teal_slate", "Fjord Teal", "Fjord Teal", "Moody northern fjord",
                    isDark = true, categories = cats,
                    bg = 0xFF0E2124, surface = 0xFF173338,
                    primary = 0xFF5EEAD4, onPrimary = 0xFF052420,
                    secondary = 0xFF67E8F9, onSecondary = 0xFF042229,
                    tertiary = 0xFF99F6E4, onTertiary = 0xFF072621,
                    text = 0xFFEBFAF8, textSec = 0xFF9FC7C5, border = 0xFF2B545C
                )
            }
        ),

        // 20. Desert Terracotta
        family(
            "terracotta", "Terracotta", "Warm canyon clay & sand",
            AppThemeCategory.WARM, AppThemeCategory.NATURE,
            light = { cats ->
                makeVariant(
                    "terracotta_light", "terracotta", "Terracotta", "Terracotta", "Sun-baked clay & sand",
                    isDark = false, categories = cats,
                    bg = 0xFFF2D8CA, surface = 0xFFFAECE4,
                    primary = 0xFF9C3D24, onPrimary = 0xFFFFFFFF,
                    secondary = 0xFF8C5327, onSecondary = 0xFFFFFFFF,
                    tertiary = 0xFF7C4A33, onTertiary = 0xFFFFFFFF,
                    text = 0xFF2E150E, textSec = 0xFF633A2E, border = 0xFFDBAD95
                )
            },
            dark = { cats ->
                makeVariant(
                    "terracotta_dark", "terracotta", "Terracotta", "Terracotta", "Canyon dusk & copper",
                    isDark = true, categories = cats,
                    bg = 0xFF261510, surface = 0xFF382019,
                    primary = 0xFFF09673, onPrimary = 0xFF2B0E06,
                    secondary = 0xFFE2B088, onSecondary = 0xFF291607,
                    tertiary = 0xFFFBBF24, onTertiary = 0xFF261902,
                    text = 0xFFFAF0EB, textSec = 0xFFDAB4A5, border = 0xFF663B2F
                )
            }
        ),

        // 21. Coffee Sepia
        family(
            "sepia", "Coffee Sepia", "Espresso roast & book paper",
            AppThemeCategory.WARM, AppThemeCategory.MINIMAL,
            light = { cats ->
                makeVariant(
                    "sepia_light", "sepia", "Coffee Sepia", "Coffee Sepia", "Classic warm parchment",
                    isDark = false, categories = cats,
                    bg = 0xFFEDE0C8, surface = 0xFFF7EFE0,
                    primary = 0xFF5C3A1E, onPrimary = 0xFFFCF7EE,
                    secondary = 0xFF7A5029, onSecondary = 0xFFFCF7EE,
                    tertiary = 0xFF6E5835, onTertiary = 0xFFFCF7EE,
                    text = 0xFF2B1C0E, textSec = 0xFF5E4730, border = 0xFFD1BC97
                )
            },
            dark = { cats ->
                makeVariant(
                    "sepia_dark", "sepia", "Coffee Sepia", "Coffee Sepia", "Dark roast & latte gold",
                    isDark = true, categories = cats,
                    bg = 0xFF211812, surface = 0xFF30231B,
                    primary = 0xFFE0B489, onPrimary = 0xFF24160A,
                    secondary = 0xFFD4A373, onSecondary = 0xFF241608,
                    tertiary = 0xFFE9C46A, onTertiary = 0xFF241B05,
                    text = 0xFFF7EFE6, textSec = 0xFFD1BCA7, border = 0xFF574031
                )
            }
        ),

        // 22. Lemon Lime
        family(
            "citrus_lime", "Lemon Lime", "Zesty lime & sunlit leaf",
            AppThemeCategory.VIBRANT, AppThemeCategory.NATURE,
            light = { cats ->
                makeVariant(
                    "citrus_lime_light", "citrus_lime", "Lemon Lime", "Lemon Lime", "Crisp zesty citrus",
                    isDark = false, categories = cats,
                    bg = 0xFFE1F5BE, surface = 0xFFF1FCDA,
                    primary = 0xFF3E6B00, onPrimary = 0xFFFFFFFF,
                    secondary = 0xFF15803D, onSecondary = 0xFFFFFFFF,
                    tertiary = 0xFF65A30D, onTertiary = 0xFF111F00,
                    text = 0xFF1A2903, textSec = 0xFF425918, border = 0xFFB8DB7F
                )
            },
            dark = { cats ->
                makeVariant(
                    "citrus_lime_dark", "citrus_lime", "Lemon Lime", "Lemon Lime", "Electric lime night",
                    isDark = true, categories = cats,
                    bg = 0xFF172408, surface = 0xFF24360E,
                    primary = 0xFFBEF264, onPrimary = 0xFF192602,
                    secondary = 0xFF4ADE80, onSecondary = 0xFF04210F,
                    tertiary = 0xFFFDE047, onTertiary = 0xFF241E02,
                    text = 0xFFF4FFE6, textSec = 0xFFC2DC9C, border = 0xFF43611B
                )
            }
        ),

        // 23. Plum Velvet (Gradient!)
        family(
            "plum", "Plum Velvet", "Moody plum & dusty mauve",
            AppThemeCategory.PASTEL, AppThemeCategory.WARM,
            light = { cats ->
                makeVariant(
                    "plum_light", "plum", "Plum Velvet", "Plum Velvet", "Dusty mauve & fig",
                    isDark = false, categories = cats,
                    bg = 0xFFEAD4E8, surface = 0xFFF5E8F4,
                    primary = 0xFF7A266A, onPrimary = 0xFFFFFFFF,
                    secondary = 0xFF9333EA, onSecondary = 0xFFFFFFFF,
                    tertiary = 0xFF9D174D, onTertiary = 0xFFFFFFFF,
                    text = 0xFF2E0F29, textSec = 0xFF61325A, border = 0xFFD4A8D0,
                    bgGradStart = 0xFFE8D1EB, bgGradEnd = 0xFFF5D4DE
                )
            },
            dark = { cats ->
                makeVariant(
                    "plum_dark", "plum", "Plum Velvet", "Plum Velvet", "Velvet wine & mauve",
                    isDark = true, categories = cats,
                    bg = 0xFF261229, surface = 0xFF381C3D,
                    primary = 0xFFE89AE0, onPrimary = 0xFF290926,
                    secondary = 0xFFC084FC, onSecondary = 0xFF1E0836,
                    tertiary = 0xFFF9A8D4, onTertiary = 0xFF2B0A1B,
                    text = 0xFFF9EDFA, textSec = 0xFFD6B0D9, border = 0xFF63336B,
                    bgGradStart = 0xFF2B122B, bgGradEnd = 0xFF1F1230
                )
            }
        ),

        // 24. Nordic Glacier
        family(
            "glacier", "Nordic Glacier", "Arctic frost & steel blue",
            AppThemeCategory.PASTEL, AppThemeCategory.MINIMAL,
            light = { cats ->
                makeVariant(
                    "glacier_light", "glacier", "Nordic Glacier", "Nordic Glacier", "Crisp frost & slate",
                    isDark = false, categories = cats,
                    bg = 0xFFD7E6EE, surface = 0xFFEBF4F8,
                    primary = 0xFF1E5270, onPrimary = 0xFFFFFFFF,
                    secondary = 0xFF2563EB, onSecondary = 0xFFFFFFFF,
                    tertiary = 0xFF336578, onTertiary = 0xFFFFFFFF,
                    text = 0xFF10232E, textSec = 0xFF355366, border = 0xFFA2C2D4
                )
            },
            dark = { cats ->
                makeVariant(
                    "glacier_dark", "glacier", "Nordic Glacier", "Nordic Glacier", "Arctic slate & ice",
                    isDark = true, categories = cats,
                    bg = 0xFF13202B, surface = 0xFF1E3040,
                    primary = 0xFF7DD3FC, onPrimary = 0xFF071E2E,
                    secondary = 0xFF93C5FD, onSecondary = 0xFF0A1D3D,
                    tertiary = 0xFF67E8F9, onTertiary = 0xFF042229,
                    text = 0xFFEDF6FC, textSec = 0xFFA8C6DB, border = 0xFF335169
                )
            }
        )
    )

    val all: List<AppThemePreset> = families.flatMap { listOf(it.light, it.dark) }

    private val byId: Map<String, AppThemePreset> = all.associateBy { it.id }
    private val familyById: Map<String, AppThemeFamily> = families.associateBy { it.id }

    private val legacyIdMap: Map<String, String> = mapOf(
        "amoled_pure" to DEFAULT_DARK_ID,
        "graphite" to "glacier_dark",
        "paper_ink" to "sepia_light",
        "nord_dark" to "glacier_dark",
        "lavender_mist" to "lavender_light",
        "sage_linen" to "matcha_light",
        "sky_cloud" to "sky_light",
        "blush_petal" to "sakura_light",
        "cream_matcha" to "matcha_light",
        "sand_dune" to "terracotta_light",
        "peach_sorbet" to "peach_light",
        "mint_breeze" to "mint_light",
        "sepia_book" to "sepia_light",
        "kindle_warm" to "sepia_light",
        "espresso_dark" to "sepia_dark",
        "honey_amber" to "honey_light",
        "mocha_night" to "sepia_dark",
        "autumn_leaf" to "terracotta_dark",
        "candlelight" to "honey_dark",
        "forest_night" to "emerald_dark",
        "ocean_abyss" to "ocean_dark",
        "botanical_light" to "emerald_light",
        "fjord_teal" to "teal_slate_dark",
        "desert_night" to "peach_dark",
        "moss_stone" to "matcha_dark",
        "sakura_night" to "sakura_dark",
        "midnight_indigo" to "indigo_dark",
        "cyber_teal" to "turquoise_dark",
        "tokyo_night" to "indigo_dark",
        "dracula" to "royal_purple_dark",
        "gruvbox_dark" to "honey_dark",
        "sunset_coral" to "sunset_dark",
        "emerald_pro" to "emerald_dark",
        "crimson_noir" to "crimson_dark",
        "royal_cobalt" to "sky_dark",
        "gold_luxury" to "honey_dark",
        "cobalt_light" to "sky_light",
        "teal_light" to "turquoise_light",
        "amber_light" to "honey_light",
        "hanok_jade" to "teal_slate_light"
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
