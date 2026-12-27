package com.example.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp

enum class AppThemeCategory(val label: String) {
    ALL("All"),
    DARK("Dark"),
    LIGHT("Light"),
    AMOLED("AMOLED"),
    WARM("Warm"),
    NATURE("Nature"),
    CALM("Calm"),
    VIBRANT("Vibrant")
}

@Immutable
data class AppThemePreset(
    val id: String,
    val name: String,
    val subtitle: String,
    val isDark: Boolean,
    val categories: Set<AppThemeCategory>,
    val background: Color,
    val surface: Color,
    val primary: Color,
    val onPrimary: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val border: Color,
    val surfaceHigh: Color,
    val surfaceVariant: Color,
    val borderSubtle: Color,
    val mutedText: Color,
    val highlightBg: Color,
    val highlightText: Color,
    val error: Color
) {
    fun toColorScheme(): ColorScheme {
        val primaryContainer = if (isDark) {
            lerp(surface, primary, 0.22f)
        } else {
            lerp(surface, primary, 0.14f)
        }
        val onPrimaryContainer = if (isDark) {
            lerp(textPrimary, primary, 0.18f)
        } else {
            lerp(textPrimary, primary, 0.28f)
        }
        val secondary = if (isDark) lerp(textPrimary, primary, 0.35f) else lerp(primary, textPrimary, 0.2f)
        return if (isDark) {
            darkColorScheme(
                primary = primary,
                onPrimary = onPrimary,
                primaryContainer = primaryContainer,
                onPrimaryContainer = onPrimaryContainer,
                secondary = secondary,
                onSecondary = onPrimary,
                secondaryContainer = surfaceHigh,
                onSecondaryContainer = textPrimary,
                tertiary = textSecondary,
                onTertiary = onPrimary,
                background = background,
                onBackground = textPrimary,
                surface = surface,
                onSurface = textPrimary,
                surfaceVariant = surfaceVariant,
                onSurfaceVariant = textSecondary,
                surfaceContainerLow = surface,
                surfaceContainer = surface,
                surfaceContainerHigh = surfaceHigh,
                surfaceContainerHighest = surfaceVariant,
                outline = border,
                outlineVariant = borderSubtle,
                error = error,
                onError = Color(0xFF111112)
            )
        } else {
            lightColorScheme(
                primary = primary,
                onPrimary = onPrimary,
                primaryContainer = primaryContainer,
                onPrimaryContainer = onPrimaryContainer,
                secondary = secondary,
                onSecondary = onPrimary,
                secondaryContainer = surfaceHigh,
                onSecondaryContainer = textPrimary,
                tertiary = textSecondary,
                onTertiary = onPrimary,
                background = background,
                onBackground = textPrimary,
                surface = surface,
                onSurface = textPrimary,
                surfaceVariant = surfaceVariant,
                onSurfaceVariant = textSecondary,
                surfaceContainerLow = surface,
                surfaceContainer = surface,
                surfaceContainerHigh = surfaceHigh,
                surfaceContainerHighest = surfaceVariant,
                outline = border,
                outlineVariant = borderSubtle,
                error = error,
                onError = Color.White
            )
        }
    }

    fun toExtendedColors(): MonochromeExtendedColors {
        val altRow = if (isDark) lerp(background, surface, 0.55f) else lerp(background, border, 0.3f)
        val green = if (isDark) Color(0xFF22C55E) else Color(0xFF16A34A)
        val greenBg = if (isDark) lerp(surface, green, 0.16f) else lerp(surface, green, 0.11f)
        val amber = if (isDark) Color(0xFFF59E0B) else Color(0xFFEA580C)
        val noteBg = if (isDark) lerp(surface, amber, 0.12f) else lerp(surface, amber, 0.08f)
        val noteBorder = if (isDark) lerp(border, amber, 0.35f) else lerp(border, amber, 0.35f)
        val noteText = if (isDark) lerp(textPrimary, amber, 0.35f) else lerp(textPrimary, amber, 0.45f)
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
            phoneticPillText = textPrimary
        )
    }
}

private fun preset(
    id: String,
    name: String,
    subtitle: String,
    isDark: Boolean,
    vararg cats: AppThemeCategory,
    bg: Long,
    surface: Long,
    primary: Long,
    onPrimary: Long,
    text: Long,
    textSec: Long,
    border: Long,
    highlightBg: Long = if (isDark) 0xFFFACC15 else 0xFFFFEB3B,
    highlightText: Long = 0xFF111112,
    error: Long = if (isDark) 0xFFF87171 else 0xFFDC2626
): AppThemePreset {
    val bgC = Color(bg)
    val surfC = Color(surface)
    val borderC = Color(border)
    val textC = Color(text)
    val textSecC = Color(textSec)
    val surfaceHigh = if (isDark) lerp(surfC, textC, 0.06f) else lerp(bgC, borderC, 0.45f)
    val surfaceVariant = if (isDark) lerp(surfC, textC, 0.10f) else lerp(bgC, borderC, 0.62f)
    val borderSubtle = if (isDark) lerp(surfC, borderC, 0.65f) else lerp(surfC, borderC, 0.58f)
    val muted = lerp(textSecC, bgC, 0.32f)
    val catSet = buildSet {
        add(if (isDark) AppThemeCategory.DARK else AppThemeCategory.LIGHT)
        addAll(cats)
    }
    return AppThemePreset(
        id = id,
        name = name,
        subtitle = subtitle,
        isDark = isDark,
        categories = catSet,
        background = bgC,
        surface = surfC,
        primary = Color(primary),
        onPrimary = Color(onPrimary),
        textPrimary = textC,
        textSecondary = textSecC,
        border = borderC,
        surfaceHigh = surfaceHigh,
        surfaceVariant = surfaceVariant,
        borderSubtle = borderSubtle,
        mutedText = muted,
        highlightBg = Color(highlightBg),
        highlightText = Color(highlightText),
        error = Color(error)
    )
}

object AppThemes {
    const val DEFAULT_DARK_ID = "mono_dark"
    const val DEFAULT_LIGHT_ID = "mono_light"

    val all: List<AppThemePreset> = listOf(
        // --- Core & Minimal (6) ---
        AppThemePreset(
            id = DEFAULT_DARK_ID,
            name = "Obsidian",
            subtitle = "Signature monochrome dark",
            isDark = true,
            categories = setOf(AppThemeCategory.DARK, AppThemeCategory.CALM),
            background = MonoDarkBg,
            surface = MonoDarkSurface,
            primary = MonoDarkPrimary,
            onPrimary = MonoDarkOnPrimary,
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
        ),
        AppThemePreset(
            id = DEFAULT_LIGHT_ID,
            name = "Porcelain",
            subtitle = "Signature monochrome light",
            isDark = false,
            categories = setOf(AppThemeCategory.LIGHT, AppThemeCategory.CALM),
            background = MonoLightBg,
            surface = MonoLightSurface,
            primary = MonoLightPrimary,
            onPrimary = MonoLightOnPrimary,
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
        preset("amoled_pure", "Pure AMOLED", "True pitch black", true, AppThemeCategory.AMOLED,
            bg = 0xFF000000, surface = 0xFF0A0A0C, primary = 0xFFFFFFFF, onPrimary = 0xFF000000,
            text = 0xFFF7F7FA, textSec = 0xFF9C9CA6, border = 0xFF232328),
        preset("graphite", "Graphite", "Cool studio slate", true, AppThemeCategory.CALM,
            bg = 0xFF16181D, surface = 0xFF1F2229, primary = 0xFFD4D8E2, onPrimary = 0xFF121418,
            text = 0xFFF1F3F7, textSec = 0xFF9CA3B2, border = 0xFF323742),
        preset("paper_ink", "Paper & Ink", "Warm editorial off-white", false, AppThemeCategory.WARM, AppThemeCategory.CALM,
            bg = 0xFFF6F4EF, surface = 0xFFFFFEFB, primary = 0xFF22201C, onPrimary = 0xFFFDFCF9,
            text = 0xFF1E1C18, textSec = 0xFF666055, border = 0xFFE3DED4),
        preset("nord_dark", "Nordic Frost", "Arctic slate & ice blue", true, AppThemeCategory.CALM, AppThemeCategory.NATURE,
            bg = 0xFF242933, surface = 0xFF2E3440, primary = 0xFF88C0D0, onPrimary = 0xFF1A222B,
            text = 0xFFECEFF4, textSec = 0xFFAAB4C4, border = 0xFF3E4656),

        // --- Calm & Pastel Light (8) ---
        preset("lavender_mist", "Lavender Mist", "Soft lilac & violet ink", false, AppThemeCategory.CALM,
            bg = 0xFFF6F3FB, surface = 0xFFFFFFFF, primary = 0xFF6D4AFF, onPrimary = 0xFFFFFFFF,
            text = 0xFF1E192E, textSec = 0xFF625B78, border = 0xFFE3DCF2),
        preset("sage_linen", "Sage Linen", "Pale sage & forest ink", false, AppThemeCategory.CALM, AppThemeCategory.NATURE,
            bg = 0xFFF2F5F1, surface = 0xFFFCFDFB, primary = 0xFF2F5D46, onPrimary = 0xFFFFFFFF,
            text = 0xFF1B2721, textSec = 0xFF56685F, border = 0xFFD9E2D7),
        preset("sky_cloud", "Sky Cloud", "Airy blue & deep navy", false, AppThemeCategory.CALM,
            bg = 0xFFF2F7FC, surface = 0xFFFFFFFF, primary = 0xFF1D64B0, onPrimary = 0xFFFFFFFF,
            text = 0xFF142132, textSec = 0xFF51657E, border = 0xFFD7E4F1),
        preset("blush_petal", "Blush Petal", "Soft rose & plum ink", false, AppThemeCategory.CALM, AppThemeCategory.WARM,
            bg = 0xFFFBF3F5, surface = 0xFFFFFFFF, primary = 0xFFBE3460, onPrimary = 0xFFFFFFFF,
            text = 0xFF2B1720, textSec = 0xFF755764, border = 0xFFEDD8DF),
        preset("cream_matcha", "Cream Matcha", "Warm ivory & tea green", false, AppThemeCategory.CALM, AppThemeCategory.NATURE,
            bg = 0xFFF7F6EC, surface = 0xFFFFFEF8, primary = 0xFF4C6E3B, onPrimary = 0xFFFFFFFF,
            text = 0xFF222619, textSec = 0xFF606650, border = 0xFFE2E1CE),
        preset("sand_dune", "Sand Dune", "Quiet desert beige", false, AppThemeCategory.WARM, AppThemeCategory.CALM,
            bg = 0xFFF5EFE6, surface = 0xFFFDFBF7, primary = 0xFF7A5638, onPrimary = 0xFFFFFFFF,
            text = 0xFF292018, textSec = 0xFF6E5D4E, border = 0xFFE4D8C7),
        preset("peach_sorbet", "Peach Sorbet", "Apricot cream & sienna", false, AppThemeCategory.WARM,
            bg = 0xFFFCF3EC, surface = 0xFFFFFFFF, primary = 0xFFC75B33, onPrimary = 0xFFFFFFFF,
            text = 0xFF2B1D16, textSec = 0xFF765D51, border = 0xFFEFDDD0),
        preset("mint_breeze", "Mint Breeze", "Cool mint & deep teal", false, AppThemeCategory.CALM, AppThemeCategory.NATURE,
            bg = 0xFFEFF8F6, surface = 0xFFFFFFFF, primary = 0xFF0F766E, onPrimary = 0xFFFFFFFF,
            text = 0xFF132624, textSec = 0xFF4F6B68, border = 0xFFD2E8E3),

        // --- Warm, Cozy & Reading (8) ---
        preset("sepia_book", "Sepia Classic", "Aged book parchment", false, AppThemeCategory.WARM,
            bg = 0xFFF4EBD9, surface = 0xFFFBF5E8, primary = 0xFF5B3F28, onPrimary = 0xFFFCF8F0,
            text = 0xFF2E2115, textSec = 0xFF6E5844, border = 0xFFDFD0B4),
        preset("kindle_warm", "Soft E-Ink", "Gentle paper eye-care", false, AppThemeCategory.WARM, AppThemeCategory.CALM,
            bg = 0xFFEAE8E1, surface = 0xFFF4F2EC, primary = 0xFF2C2B28, onPrimary = 0xFFF4F2EC,
            text = 0xFF23221F, textSec = 0xFF5C5951, border = 0xFFD4D0C5),
        preset("espresso_dark", "Espresso", "Dark roast & latte gold", true, AppThemeCategory.WARM,
            bg = 0xFF1A1411, surface = 0xFF241C18, primary = 0xFFD9B28C, onPrimary = 0xFF1E1510,
            text = 0xFFF4ECE5, textSec = 0xFFAD9A8A, border = 0xFF3A2E27),
        preset("honey_amber", "Honey Amber", "Sunlit cream & ochre", false, AppThemeCategory.WARM,
            bg = 0xFFFCF7EB, surface = 0xFFFFFFFF, primary = 0xFFB4690E, onPrimary = 0xFFFFFFFF,
            text = 0xFF291F10, textSec = 0xFF6F5C3F, border = 0xFFECE0C3),
        preset("terracotta_light", "Terracotta", "Warm linen & brick clay", false, AppThemeCategory.WARM,
            bg = 0xFFF7F0EC, surface = 0xFFFFFCFA, primary = 0xFFA6462E, onPrimary = 0xFFFFFFFF,
            text = 0xFF2A1B17, textSec = 0xFF705851, border = 0xFFE5D4CC),
        preset("mocha_night", "Mocha Night", "Rich cocoa & caramel", true, AppThemeCategory.WARM,
            bg = 0xFF1E1816, surface = 0xFF28201D, primary = 0xFFE2A878, onPrimary = 0xFF1D1512,
            text = 0xFFF5EDE9, textSec = 0xFFB39E94, border = 0xFF3E322D),
        preset("autumn_leaf", "Autumn Maple", "Warm umber & copper", true, AppThemeCategory.WARM, AppThemeCategory.NATURE,
            bg = 0xFF1B1310, surface = 0xFF261B16, primary = 0xFFF08A4B, onPrimary = 0xFF1C1009,
            text = 0xFFF6ECE6, textSec = 0xFFB59B8C, border = 0xFF3F2E26),
        preset("candlelight", "Candlelight", "Deep ink & warm gold", true, AppThemeCategory.WARM, AppThemeCategory.AMOLED,
            bg = 0xFF0E0C08, surface = 0xFF17140E, primary = 0xFFF2C96B, onPrimary = 0xFF181206,
            text = 0xFFF5EFE0, textSec = 0xFFAA9F86, border = 0xFF2F2A1F),

        // --- Nature & Earth (8) ---
        preset("forest_night", "Deep Forest", "Pine dark & mint leaf", true, AppThemeCategory.NATURE,
            bg = 0xFF0E1612, surface = 0xFF15201B, primary = 0xFF6EE7B7, onPrimary = 0xFF0C1C15,
            text = 0xFFECF5F0, textSec = 0xFF93ACA0, border = 0xFF26382F),
        preset("ocean_abyss", "Ocean Abyss", "Marine navy & aqua", true, AppThemeCategory.NATURE,
            bg = 0xFF0B1420, surface = 0xFF121E2E, primary = 0xFF38BDF8, onPrimary = 0xFF061A26,
            text = 0xFFECF4FA, textSec = 0xFF8EA7BE, border = 0xFF22344A),
        preset("botanical_light", "Botanical", "Crisp garden emerald", false, AppThemeCategory.NATURE,
            bg = 0xFFF4F8F5, surface = 0xFFFFFFFF, primary = 0xFF1B7A4B, onPrimary = 0xFFFFFFFF,
            text = 0xFF14241B, textSec = 0xFF4F695B, border = 0xFFD5E3DA),
        preset("fjord_teal", "Fjord Teal", "Dark sea & pale foam", true, AppThemeCategory.NATURE, AppThemeCategory.CALM,
            bg = 0xFF0F1B1D, surface = 0xFF172629, primary = 0xFF5EEAD4, onPrimary = 0xFF09201D,
            text = 0xFFECF6F5, textSec = 0xFF8FAFA9, border = 0xFF273E42),
        preset("desert_night", "Desert Dusk", "Twilight slate & peach", true, AppThemeCategory.NATURE, AppThemeCategory.WARM,
            bg = 0xFF1A191F, surface = 0xFF24222B, primary = 0xFFF2B89B, onPrimary = 0xFF21140E,
            text = 0xFFF5F1F3, textSec = 0xFFAFA6B0, border = 0xFF383442),
        preset("moss_stone", "Moss & Stone", "Olive dark & soft sage", true, AppThemeCategory.NATURE, AppThemeCategory.CALM,
            bg = 0xFF151813, surface = 0xFF1E221B, primary = 0xFFA3B899, onPrimary = 0xFF141A12,
            text = 0xFFEFF2EC, textSec = 0xFF9EA697, border = 0xFF31382C),
        preset("glacier_light", "Glacier Ice", "Pale cyan & steel blue", false, AppThemeCategory.NATURE, AppThemeCategory.CALM,
            bg = 0xFFF2F8FA, surface = 0xFFFFFFFF, primary = 0xFF0E6A8A, onPrimary = 0xFFFFFFFF,
            text = 0xFF12232B, textSec = 0xFF4D6A77, border = 0xFFD3E4EA),
        preset("sakura_night", "Sakura Night", "Twilight plum & blossom", true, AppThemeCategory.NATURE, AppThemeCategory.VIBRANT,
            bg = 0xFF181119, surface = 0xFF221924, primary = 0xFFF9A8D4, onPrimary = 0xFF260D1B,
            text = 0xFFF7EEF4, textSec = 0xFFB59BAE, border = 0xFF3B2B3D),

        // --- Vibrant & Modern Dark (10) ---
        preset("midnight_indigo", "Midnight Indigo", "Deep indigo & periwinkle", true, AppThemeCategory.VIBRANT,
            bg = 0xFF0F1020, surface = 0xFF171830, primary = 0xFF818CF8, onPrimary = 0xFF0D0F24,
            text = 0xFFEEEEFA, textSec = 0xFF9A9EC2, border = 0xFF2B2D4E),
        preset("cyber_teal", "Cyber Teal", "Charcoal & vivid cyan", true, AppThemeCategory.VIBRANT, AppThemeCategory.AMOLED,
            bg = 0xFF090D0E, surface = 0xFF11181A, primary = 0xFF2DD4BF, onPrimary = 0xFF04201C,
            text = 0xFFEDF7F6, textSec = 0xFF8DA5A3, border = 0xFF203034),
        preset("tokyo_night", "Tokyo Night", "City blue-black & lilac", true, AppThemeCategory.VIBRANT,
            bg = 0xFF16161E, surface = 0xFF1F2335, primary = 0xFF7AA2F7, onPrimary = 0xFF0F1629,
            text = 0xFFC0CAF5, textSec = 0xFF8690B8, border = 0xFF333952),
        preset("dracula", "Twilight Violet", "Rich purple & orchid", true, AppThemeCategory.VIBRANT,
            bg = 0xFF1B1926, surface = 0xFF252233, primary = 0xFFC084FC, onPrimary = 0xFF1D0C2E,
            text = 0xFFF4F1FA, textSec = 0xFFA9A0C0, border = 0xFF3B3650),
        preset("gruvbox_dark", "Retro Amber", "Warm olive & goldenrod", true, AppThemeCategory.WARM, AppThemeCategory.VIBRANT,
            bg = 0xFF1D2021, surface = 0xFF282828, primary = 0xFFFABD2F, onPrimary = 0xFF1D180A,
            text = 0xFFEBDBB2, textSec = 0xFFA89984, border = 0xFF3C3836),
        preset("sunset_coral", "Sunset Coral", "Plum slate & warm coral", true, AppThemeCategory.VIBRANT, AppThemeCategory.WARM,
            bg = 0xFF171318, surface = 0xFF211B23, primary = 0xFFFB7185, onPrimary = 0xFF260A0F,
            text = 0xFFF8EFF1, textSec = 0xFFB09BA3, border = 0xFF392E3B),
        preset("emerald_pro", "Emerald Pro", "Dark carbon & bright jade", true, AppThemeCategory.VIBRANT, AppThemeCategory.AMOLED,
            bg = 0xFF080D0A, surface = 0xFF101814, primary = 0xFF34D399, onPrimary = 0xFF062016,
            text = 0xFFECF7F2, textSec = 0xFF8DA699, border = 0xFF1F3027),
        preset("crimson_noir", "Crimson Noir", "Obsidian & rose crimson", true, AppThemeCategory.VIBRANT, AppThemeCategory.AMOLED,
            bg = 0xFF0E0A0C, surface = 0xFF181114, primary = 0xFFF43F5E, onPrimary = 0xFFFFFFFF,
            text = 0xFFF8EFF1, textSec = 0xFFAE969C, border = 0xFF322328),
        preset("royal_cobalt", "Royal Cobalt", "Sapphire dark & sky blue", true, AppThemeCategory.VIBRANT,
            bg = 0xFF0B1120, surface = 0xFF121C33, primary = 0xFF60A5FA, onPrimary = 0xFF07172E,
            text = 0xFFEEF4FC, textSec = 0xFF91A6C5, border = 0xFF243454),
        preset("gold_luxury", "Obsidian Gold", "Pitch dark & champagne", true, AppThemeCategory.AMOLED, AppThemeCategory.WARM,
            bg = 0xFF050505, surface = 0xFF101012, primary = 0xFFE5C07B, onPrimary = 0xFF171207,
            text = 0xFFF7F4EC, textSec = 0xFFA59E8E, border = 0xFF2C271E),

        // --- Crisp & Bold Light (8) ---
        preset("cobalt_light", "Electric Cobalt", "Pure white & cobalt", false, AppThemeCategory.VIBRANT,
            bg = 0xFFF7F9FC, surface = 0xFFFFFFFF, primary = 0xFF2563EB, onPrimary = 0xFFFFFFFF,
            text = 0xFF101828, textSec = 0xFF4F5D75, border = 0xFFDCE3EF),
        preset("emerald_light", "Fresh Emerald", "Clean white & emerald", false, AppThemeCategory.VIBRANT, AppThemeCategory.NATURE,
            bg = 0xFFF5FAF7, surface = 0xFFFFFFFF, primary = 0xFF059669, onPrimary = 0xFFFFFFFF,
            text = 0xFF0F221A, textSec = 0xFF4C685C, border = 0xFFD5E6DE),
        preset("crimson_light", "Seoul Red", "Crisp white & hanbok red", false, AppThemeCategory.VIBRANT,
            bg = 0xFFFAF6F6, surface = 0xFFFFFFFF, primary = 0xFFBE123C, onPrimary = 0xFFFFFFFF,
            text = 0xFF221316, textSec = 0xFF6D5258, border = 0xFFEBDBDE),
        preset("indigo_light", "Ink Indigo", "White & royal indigo", false, AppThemeCategory.VIBRANT,
            bg = 0xFFF6F7FC, surface = 0xFFFFFFFF, primary = 0xFF4F46E5, onPrimary = 0xFFFFFFFF,
            text = 0xFF15162E, textSec = 0xFF56597C, border = 0xFFDDE0F0),
        preset("teal_light", "Clean Teal", "Crisp white & ocean teal", false, AppThemeCategory.VIBRANT, AppThemeCategory.NATURE,
            bg = 0xFFF4F9F9, surface = 0xFFFFFFFF, primary = 0xFF0D9488, onPrimary = 0xFFFFFFFF,
            text = 0xFF112423, textSec = 0xFF4F6B69, border = 0xFFD5E6E4),
        preset("amber_light", "Solar Amber", "Warm white & rich gold", false, AppThemeCategory.WARM, AppThemeCategory.VIBRANT,
            bg = 0xFFFCF9F2, surface = 0xFFFFFFFF, primary = 0xFFD97706, onPrimary = 0xFFFFFFFF,
            text = 0xFF261C0E, textSec = 0xFF6E5A40, border = 0xFFEDE2CC),
        preset("berry_light", "Berry Pop", "Clean white & plum berry", false, AppThemeCategory.VIBRANT,
            bg = 0xFFFAF5F9, surface = 0xFFFFFFFF, primary = 0xFFA21CAF, onPrimary = 0xFFFFFFFF,
            text = 0xFF251428, textSec = 0xFF6C5470, border = 0xFFE9D9EC),
        preset("hanok_jade", "Hanok Jade", "Rice paper & celadon", false, AppThemeCategory.NATURE, AppThemeCategory.CALM,
            bg = 0xFFF3F6F4, surface = 0xFFFCFEFD, primary = 0xFF3E7A74, onPrimary = 0xFFFFFFFF,
            text = 0xFF1A2524, textSec = 0xFF536664, border = 0xFFD8E2E0)
    )

    private val byId: Map<String, AppThemePreset> = all.associateBy { it.id }

    fun findById(id: String?): AppThemePreset = byId[id] ?: byId.getValue(DEFAULT_DARK_ID)

    fun filter(category: AppThemeCategory): List<AppThemePreset> =
        if (category == AppThemeCategory.ALL) all else all.filter { category in it.categories }
}
