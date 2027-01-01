package com.example.data

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.media.ExifInterface
import android.net.Uri
import androidx.annotation.DrawableRes
import androidx.annotation.FontRes
import androidx.compose.ui.graphics.Color
import com.example.R
import java.io.File
import java.util.concurrent.ConcurrentHashMap
import kotlin.random.Random

enum class WallpaperCategory(val label: String) {
    ALL("All"),
    PHOTOS("Photos"),
    PASTEL("Pastel"),
    DARK("Dark")
}

enum class WallpaperTextTone(val id: String, val label: String) {
    AUTO("auto", "Auto"),
    DARK("dark", "Dark text"),
    LIGHT("light", "Light text");

    companion object {
        fun fromId(id: String): WallpaperTextTone =
            entries.firstOrNull { it.id == id } ?: AUTO
    }
}

enum class WallpaperFontOption(
    val id: String,
    val label: String,
    val koreanSample: String,
    @FontRes val fontRes: Int,
    val scaleFactor: Float
) {
    SOBOKHEE_REGULAR(
        id = "sobokhee_regular",
        label = "Sobokhee",
        koreanSample = "마음",
        fontRes = R.font.griun_sobokhee_rg,
        scaleFactor = 1.06f
    ),
    SOBOKHEE_LIGHT(
        id = "sobokhee_light",
        label = "Sobokhee Light",
        koreanSample = "바다",
        fontRes = R.font.griun_sobokhee_lg,
        scaleFactor = 1.06f
    ),
    SOBOKHEE_BOLD(
        id = "sobokhee_bold",
        label = "Sobokhee Bold",
        koreanSample = "구름",
        fontRes = R.font.griun_sobokhee_bd,
        scaleFactor = 1.05f
    ),
    NANUM_PEN(
        id = "nanum_pen",
        label = "Nanum Pen",
        koreanSample = "하늘",
        fontRes = R.font.nanum_pen_script,
        scaleFactor = 1.24f
    ),
    GAEGU(
        id = "gaegu",
        label = "Gaegu",
        koreanSample = "바람",
        fontRes = R.font.gaegu,
        scaleFactor = 1.04f
    ),
    GAMJA_FLOWER(
        id = "gamja_flower",
        label = "Gamja Flower",
        koreanSample = "햇살",
        fontRes = R.font.gamja_flower,
        scaleFactor = 1.10f
    );

    companion object {
        fun fromId(id: String): WallpaperFontOption =
            entries.firstOrNull { it.id == id } ?: SOBOKHEE_REGULAR
    }
}

enum class WallpaperSourceFilter(val id: String, val label: String) {
    ALL("ALL", "All"),
    BASIC_MEANINGS("BASIC_MEANINGS", "Basic Meanings"),
    BOOK_WORDS("BOOK_WORDS", "Book Meanings"),
    VERBS_ADJECTIVES("VERBS_ADJECTIVES", "Verbs & Adjectives"),
    ADVERBS("ADVERBS", "Adverbs"),
    CONNECTORS("CONNECTORS", "Connectors");

    companion object {
        fun fromId(id: String): WallpaperSourceFilter =
            entries.firstOrNull { it.id == id } ?: ALL
    }
}

enum class WallpaperChangeInterval(
    val id: String,
    val label: String,
    val minElapsedMs: Long
) {
    ON_HOME("ON_HOME", "Every unlock", 3_000L),
    EVERY_30_MIN("EVERY_30_MIN", "Every 30 min", 30L * 60_000L),
    EVERY_HOUR("EVERY_HOUR", "Every hour", 60L * 60_000L),
    DAILY("DAILY", "Daily", 24L * 60L * 60_000L);

    companion object {
        fun fromId(id: String): WallpaperChangeInterval =
            entries.firstOrNull { it.id == id } ?: ON_HOME
    }
}

data class WallpaperWordEntry(
    val korean: String,
    val english: String,
    val nepali: String,
    val sourceLabel: String,
    val exampleKorean: String = "",
    val exampleNepali: String = ""
)

data class WallpaperTheme(
    val id: String,
    val name: String,
    val category: WallpaperCategory = WallpaperCategory.PASTEL,
    @DrawableRes val imageRes: Int? = null,
    val isCustomGallery: Boolean = false,
    val gradientColors: List<Long> = emptyList(),
    val cloudColor: Long = 0x38FFFFFF,
    val overlayColor: Long = 0x00000000,
    val isDarkText: Boolean = true,
    val textColor: Long = 0xFF142130,
    val secondaryTextColor: Long = 0xFF2D4356,
    val dividerColor: Long = 0x55142130,
    val drawClouds: Boolean = true
) {
    val composeTextColor: Color get() = Color(textColor)
    val composeSecondaryTextColor: Color get() = Color(secondaryTextColor)
    val composeDividerColor: Color get() = Color(dividerColor)
    val composeOverlayColor: Color get() = Color(overlayColor)
    val composeCloudColor: Color get() = Color(cloudColor)
}

object WallpaperThemes {

    const val CUSTOM_THEME_ID = "custom_gallery"

    val all: List<WallpaperTheme> = listOf(
        // ─── Scenic Photo Wallpapers (16) ───────────────────────────────
        WallpaperTheme(
            id = "ocean_clouds",
            name = "Ocean Clouds",
            category = WallpaperCategory.PHOTOS,
            imageRes = R.drawable.img_wp_ocean_clouds,
            overlayColor = 0x26FFFFFF,
            isDarkText = true,
            textColor = 0xFF0E2338,
            secondaryTextColor = 0xFF1E3A54,
            dividerColor = 0x550E2338,
            drawClouds = false
        ),
        WallpaperTheme(
            id = "alpine_lake",
            name = "Alpine Lake",
            category = WallpaperCategory.PHOTOS,
            imageRes = R.drawable.img_wp_alpine_lake,
            overlayColor = 0x1EFFFFFF,
            isDarkText = true,
            textColor = 0xFF132638,
            secondaryTextColor = 0xFF2A455C,
            dividerColor = 0x4D132638,
            drawClouds = false
        ),
        WallpaperTheme(
            id = "cherry_blossoms",
            name = "Blossom Sky",
            category = WallpaperCategory.PHOTOS,
            imageRes = R.drawable.img_wp_cherry_blossoms,
            overlayColor = 0x18FFFFFF,
            isDarkText = true,
            textColor = 0xFF193047,
            secondaryTextColor = 0xFF334E68,
            dividerColor = 0x48193047,
            drawClouds = false
        ),
        WallpaperTheme(
            id = "sunset_sea",
            name = "Sunset Sea",
            category = WallpaperCategory.PHOTOS,
            imageRes = R.drawable.img_wp_sunset_sea,
            overlayColor = 0x28FFF6F0,
            isDarkText = true,
            textColor = 0xFF2B2136,
            secondaryTextColor = 0xFF4B3857,
            dividerColor = 0x502B2136,
            drawClouds = false
        ),
        WallpaperTheme(
            id = "autumn_forest",
            name = "Autumn Mist",
            category = WallpaperCategory.PHOTOS,
            imageRes = R.drawable.img_wp_autumn_forest,
            overlayColor = 0x18FFF9F0,
            isDarkText = true,
            textColor = 0xFF33261A,
            secondaryTextColor = 0xFF574230,
            dividerColor = 0x4D33261A,
            drawClouds = false
        ),
        WallpaperTheme(
            id = "bamboo_mist",
            name = "Bamboo Mist",
            category = WallpaperCategory.PHOTOS,
            imageRes = R.drawable.img_wp_bamboo_mist,
            overlayColor = 0x18F7FAF7,
            isDarkText = true,
            textColor = 0xFF1B332A,
            secondaryTextColor = 0xFF355447,
            dividerColor = 0x4A1B332A,
            drawClouds = false
        ),
        WallpaperTheme(
            id = "misty_coast",
            name = "Jeju Mist",
            category = WallpaperCategory.PHOTOS,
            imageRes = R.drawable.img_wp_misty_coast,
            overlayColor = 0x24F0F5F9,
            isDarkText = true,
            textColor = 0xFF172736,
            secondaryTextColor = 0xFF2D4254,
            dividerColor = 0x4D172736,
            drawClouds = false
        ),
        WallpaperTheme(
            id = "meadow_sky",
            name = "Meadow Sky",
            category = WallpaperCategory.PHOTOS,
            imageRes = R.drawable.img_wp_meadow_sky,
            overlayColor = 0x20F5FAFF,
            isDarkText = true,
            textColor = 0xFF102A3A,
            secondaryTextColor = 0xFF244354,
            dividerColor = 0x4D102A3A,
            drawClouds = false
        ),
        WallpaperTheme(
            id = "moonlit_ocean",
            name = "Moonlit Sea",
            category = WallpaperCategory.PHOTOS,
            imageRes = R.drawable.img_wp_moonlit_ocean,
            overlayColor = 0x2E06101F,
            isDarkText = false,
            textColor = 0xFFF7FAFF,
            secondaryTextColor = 0xFFD9E6F5,
            dividerColor = 0x59FFFFFF,
            drawClouds = false
        ),
        WallpaperTheme(
            id = "starry_night",
            name = "Starry Sea",
            category = WallpaperCategory.PHOTOS,
            imageRes = R.drawable.img_wp_starry_night,
            overlayColor = 0x1F050B16,
            isDarkText = false,
            textColor = 0xFFF4F8FF,
            secondaryTextColor = 0xFFCFDEF0,
            dividerColor = 0x59FFFFFF,
            drawClouds = false
        ),
        WallpaperTheme(
            id = "azure_dusk",
            name = "Azure Dusk",
            category = WallpaperCategory.PHOTOS,
            imageRes = R.drawable.img_wp_ocean_clouds,
            overlayColor = 0x7A0B2545,
            isDarkText = false,
            textColor = 0xFFFFFFFF,
            secondaryTextColor = 0xFFE3EEF8,
            dividerColor = 0x60FFFFFF,
            drawClouds = false
        ),
        WallpaperTheme(
            id = "rose_horizon",
            name = "Rose Horizon",
            category = WallpaperCategory.PHOTOS,
            imageRes = R.drawable.img_wp_sunset_sea,
            overlayColor = 0x7535203B,
            isDarkText = false,
            textColor = 0xFFFFF8FA,
            secondaryTextColor = 0xFFF2E2EA,
            dividerColor = 0x59FFFFFF,
            drawClouds = false
        ),
        WallpaperTheme(
            id = "alpine_twilight",
            name = "Alpine Dusk",
            category = WallpaperCategory.PHOTOS,
            imageRes = R.drawable.img_wp_alpine_lake,
            overlayColor = 0x78132236,
            isDarkText = false,
            textColor = 0xFFF7FAFF,
            secondaryTextColor = 0xFFDCE6F4,
            dividerColor = 0x55FFFFFF,
            drawClouds = false
        ),
        WallpaperTheme(
            id = "blossom_dusk",
            name = "Sakura Dusk",
            category = WallpaperCategory.PHOTOS,
            imageRes = R.drawable.img_wp_cherry_blossoms,
            overlayColor = 0x6E3D2638,
            isDarkText = false,
            textColor = 0xFFFFF9FB,
            secondaryTextColor = 0xFFF2E1E8,
            dividerColor = 0x55FFFFFF,
            drawClouds = false
        ),
        WallpaperTheme(
            id = "autumn_ember",
            name = "Amber Ridge",
            category = WallpaperCategory.PHOTOS,
            imageRes = R.drawable.img_wp_autumn_forest,
            overlayColor = 0x72332215,
            isDarkText = false,
            textColor = 0xFFFFF9F2,
            secondaryTextColor = 0xFFF0DFCE,
            dividerColor = 0x55FFFFFF,
            drawClouds = false
        ),
        WallpaperTheme(
            id = "bamboo_night",
            name = "Jade Mist",
            category = WallpaperCategory.PHOTOS,
            imageRes = R.drawable.img_wp_bamboo_mist,
            overlayColor = 0x7C122621,
            isDarkText = false,
            textColor = 0xFFF4FBF8,
            secondaryTextColor = 0xFFD2E8E1,
            dividerColor = 0x55FFFFFF,
            drawClouds = false
        ),

        // ─── Soft Pastel & Light Minimalist Gradients (12) ──────────────
        WallpaperTheme(
            id = "cotton_sky",
            name = "Cotton Sky",
            category = WallpaperCategory.PASTEL,
            gradientColors = listOf(0xFFBBD9F2, 0xFFDCEBF8, 0xFFF2F7FC, 0xFFE0ECF5),
            cloudColor = 0x66FFFFFF,
            isDarkText = true,
            textColor = 0xFF132A40,
            secondaryTextColor = 0xFF2E4D69,
            dividerColor = 0x45132A40,
            drawClouds = true
        ),
        WallpaperTheme(
            id = "seafoam_calm",
            name = "Seafoam Calm",
            category = WallpaperCategory.PASTEL,
            gradientColors = listOf(0xFFBDDBD7, 0xFFDCEEEB, 0xFFF0F7F5, 0xFFCAE1DE),
            cloudColor = 0x59FFFFFF,
            isDarkText = true,
            textColor = 0xFF14312E,
            secondaryTextColor = 0xFF2B524E,
            dividerColor = 0x4514312E,
            drawClouds = true
        ),
        WallpaperTheme(
            id = "lavender_tide",
            name = "Lavender Tide",
            category = WallpaperCategory.PASTEL,
            gradientColors = listOf(0xFFC2C0E3, 0xFFDDD8EE, 0xFFF2EBF4, 0xFFD5D4EC),
            cloudColor = 0x52FFFFFF,
            isDarkText = true,
            textColor = 0xFF221E42,
            secondaryTextColor = 0xFF423B69,
            dividerColor = 0x45221E42,
            drawClouds = true
        ),
        WallpaperTheme(
            id = "golden_tide",
            name = "Golden Tide",
            category = WallpaperCategory.PASTEL,
            gradientColors = listOf(0xFFF3DBC1, 0xFFF7E9D7, 0xFFEED7C4, 0xFFD7C2AD),
            cloudColor = 0x4DFFF9F2,
            isDarkText = true,
            textColor = 0xFF33261C,
            secondaryTextColor = 0xFF574333,
            dividerColor = 0x4533261C,
            drawClouds = true
        ),
        WallpaperTheme(
            id = "sakura_breeze",
            name = "Sakura Breeze",
            category = WallpaperCategory.PASTEL,
            gradientColors = listOf(0xFFF4D6DE, 0xFFFBE9EE, 0xFFF1F0F7, 0xFFDCE7F3),
            cloudColor = 0x62FFFFFF,
            isDarkText = true,
            textColor = 0xFF3A2230,
            secondaryTextColor = 0xFF5E3B4E,
            dividerColor = 0x453A2230,
            drawClouds = true
        ),
        WallpaperTheme(
            id = "warm_linen",
            name = "Warm Linen",
            category = WallpaperCategory.PASTEL,
            gradientColors = listOf(0xFFF7F4EE, 0xFFEDE6DA, 0xFFE3DACC, 0xFFDAD0C2),
            cloudColor = 0x40FFFFFF,
            isDarkText = true,
            textColor = 0xFF2D2721,
            secondaryTextColor = 0xFF594F44,
            dividerColor = 0x402D2721,
            drawClouds = false
        ),
        WallpaperTheme(
            id = "peach_horizon",
            name = "Peach Dawn",
            category = WallpaperCategory.PASTEL,
            gradientColors = listOf(0xFFFDE5D8, 0xFFF9D1C0, 0xFFF1C0C5, 0xFFDDC8DF),
            cloudColor = 0x55FFFFFF,
            isDarkText = true,
            textColor = 0xFF3C232A,
            secondaryTextColor = 0xFF633E47,
            dividerColor = 0x423C232A,
            drawClouds = true
        ),
        WallpaperTheme(
            id = "matcha_cream",
            name = "Matcha Cream",
            category = WallpaperCategory.PASTEL,
            gradientColors = listOf(0xFFEDF2E6, 0xFFDDE7D3, 0xFFC8D7BD, 0xFFB8C9AE),
            cloudColor = 0x4AFFFFFF,
            isDarkText = true,
            textColor = 0xFF22301E,
            secondaryTextColor = 0xFF42553B,
            dividerColor = 0x4222301E,
            drawClouds = true
        ),
        WallpaperTheme(
            id = "arctic_ice",
            name = "Arctic Ice",
            category = WallpaperCategory.PASTEL,
            gradientColors = listOf(0xFFF0F5FA, 0xFFDCE8F2, 0xFFC9DCEA, 0xFFB8CFE0),
            cloudColor = 0x58FFFFFF,
            isDarkText = true,
            textColor = 0xFF13293D,
            secondaryTextColor = 0xFF314F69,
            dividerColor = 0x4213293D,
            drawClouds = true
        ),
        WallpaperTheme(
            id = "apricot_milk",
            name = "Apricot Milk",
            category = WallpaperCategory.PASTEL,
            gradientColors = listOf(0xFFFCF3E3, 0xFFF7E5C8, 0xFFEED3AE, 0xFFE3C099),
            cloudColor = 0x40FFFFFF,
            isDarkText = true,
            textColor = 0xFF36271A,
            secondaryTextColor = 0xFF5F4733,
            dividerColor = 0x4236271A,
            drawClouds = false
        ),
        WallpaperTheme(
            id = "mist_lilac",
            name = "Mist Lilac",
            category = WallpaperCategory.PASTEL,
            gradientColors = listOf(0xFFF4F1F8, 0xFFE5DFEE, 0xFFD5CDE3, 0xFFC5BCD6),
            cloudColor = 0x4CFFFFFF,
            isDarkText = true,
            textColor = 0xFF2B243B,
            secondaryTextColor = 0xFF4E4366,
            dividerColor = 0x422B243B,
            drawClouds = false
        ),
        WallpaperTheme(
            id = "paper_white",
            name = "Pure Paper",
            category = WallpaperCategory.PASTEL,
            gradientColors = listOf(0xFFFAFAFA, 0xFFF2F2F2, 0xFFEAEAEA),
            cloudColor = 0x00000000,
            isDarkText = true,
            textColor = 0xFF1A1A1A,
            secondaryTextColor = 0xFF525252,
            dividerColor = 0x351A1A1A,
            drawClouds = false
        ),

        // ─── Dark & Moody Minimalist Gradients (12) ─────────────────────
        WallpaperTheme(
            id = "deep_pacific",
            name = "Deep Pacific",
            category = WallpaperCategory.DARK,
            gradientColors = listOf(0xFF0B253A, 0xFF16425B, 0xFF2F6690, 0xFF669BBC),
            cloudColor = 0x22FFFFFF,
            isDarkText = false,
            textColor = 0xFFF8FBFF,
            secondaryTextColor = 0xFFD8E9F7,
            dividerColor = 0x55FFFFFF,
            drawClouds = true
        ),
        WallpaperTheme(
            id = "eucalyptus_fog",
            name = "Eucalyptus",
            category = WallpaperCategory.DARK,
            gradientColors = listOf(0xFF1B3336, 0xFF2C4D50, 0xFF496B6B, 0xFF72918E),
            cloudColor = 0x20EAF4F2,
            isDarkText = false,
            textColor = 0xFFF5FAF8,
            secondaryTextColor = 0xFFD6E6E2,
            dividerColor = 0x55FFFFFF,
            drawClouds = true
        ),
        WallpaperTheme(
            id = "midnight_velvet",
            name = "Night Velvet",
            category = WallpaperCategory.DARK,
            gradientColors = listOf(0xFF0A0F1D, 0xFF16243B, 0xFF263E5B, 0xFF3E5C76),
            cloudColor = 0x1AFFFFFF,
            isDarkText = false,
            textColor = 0xFFF4F7FC,
            secondaryTextColor = 0xFFCFDBEC,
            dividerColor = 0x55FFFFFF,
            drawClouds = true
        ),
        WallpaperTheme(
            id = "obsidian_pure",
            name = "Obsidian",
            category = WallpaperCategory.DARK,
            gradientColors = listOf(0xFF09090B, 0xFF111114, 0xFF18181C),
            cloudColor = 0x00000000,
            isDarkText = false,
            textColor = 0xFFF5F5F7,
            secondaryTextColor = 0xFFB8B8C2,
            dividerColor = 0x45FFFFFF,
            drawClouds = false
        ),
        WallpaperTheme(
            id = "pine_shadow",
            name = "Pine Night",
            category = WallpaperCategory.DARK,
            gradientColors = listOf(0xFF0C1A15, 0xFF162B23, 0xFF234237, 0xFF345E4E),
            cloudColor = 0x18FFFFFF,
            isDarkText = false,
            textColor = 0xFFF2FAF6,
            secondaryTextColor = 0xFFCAE0D6,
            dividerColor = 0x4DFFFFFF,
            drawClouds = true
        ),
        WallpaperTheme(
            id = "plum_eclipse",
            name = "Plum Dusk",
            category = WallpaperCategory.DARK,
            gradientColors = listOf(0xFF1A1024, 0xFF2D1C3D, 0xFF472C59, 0xFF6B4275),
            cloudColor = 0x1CFFFFFF,
            isDarkText = false,
            textColor = 0xFFFBF5FF,
            secondaryTextColor = 0xFFE3D0EB,
            dividerColor = 0x4DFFFFFF,
            drawClouds = true
        ),
        WallpaperTheme(
            id = "espresso_dark",
            name = "Espresso",
            category = WallpaperCategory.DARK,
            gradientColors = listOf(0xFF17110E, 0xFF291F1A, 0xFF3F3028, 0xFF5C463B),
            cloudColor = 0x14FFFFFF,
            isDarkText = false,
            textColor = 0xFFFBF5EE,
            secondaryTextColor = 0xFFE0CFC0,
            dividerColor = 0x4DFFFFFF,
            drawClouds = false
        ),
        WallpaperTheme(
            id = "graphite_slate",
            name = "Graphite",
            category = WallpaperCategory.DARK,
            gradientColors = listOf(0xFF171A1F, 0xFF232830, 0xFF323945, 0xFF465060),
            cloudColor = 0x16FFFFFF,
            isDarkText = false,
            textColor = 0xFFF4F6FA,
            secondaryTextColor = 0xFFCDD5E0,
            dividerColor = 0x4DFFFFFF,
            drawClouds = false
        ),
        WallpaperTheme(
            id = "aurora_teal",
            name = "Aurora Teal",
            category = WallpaperCategory.DARK,
            gradientColors = listOf(0xFF061A21, 0xFF0B3540, 0xFF155863, 0xFF2D858C),
            cloudColor = 0x1EFFFFFF,
            isDarkText = false,
            textColor = 0xFFF0FCFC,
            secondaryTextColor = 0xFFC7E8EA,
            dividerColor = 0x4DFFFFFF,
            drawClouds = true
        ),
        WallpaperTheme(
            id = "crimson_dusk",
            name = "Wine Velvet",
            category = WallpaperCategory.DARK,
            gradientColors = listOf(0xFF1E0D14, 0xFF361623, 0xFF542235, 0xFF78344B),
            cloudColor = 0x16FFFFFF,
            isDarkText = false,
            textColor = 0xFFFFF5F7,
            secondaryTextColor = 0xFFEDD0D8,
            dividerColor = 0x4DFFFFFF,
            drawClouds = false
        ),
        WallpaperTheme(
            id = "indigo_storm",
            name = "Indigo Haze",
            category = WallpaperCategory.DARK,
            gradientColors = listOf(0xFF11152C, 0xFF1E264D, 0xFF303B73, 0xFF4B5999),
            cloudColor = 0x1EFFFFFF,
            isDarkText = false,
            textColor = 0xFFF4F6FF,
            secondaryTextColor = 0xFFD2DAFA,
            dividerColor = 0x4DFFFFFF,
            drawClouds = true
        ),
        WallpaperTheme(
            id = "charcoal_rain",
            name = "Rain Slate",
            category = WallpaperCategory.DARK,
            gradientColors = listOf(0xFF1A2024, 0xFF2B343A, 0xFF414E57, 0xFF5D6D78),
            cloudColor = 0x1AFFFFFF,
            isDarkText = false,
            textColor = 0xFFF5F8FA,
            secondaryTextColor = 0xFFD1DCE3,
            dividerColor = 0x4DFFFFFF,
            drawClouds = true
        )
    )

    val defaultTheme: WallpaperTheme = all.first()

    fun byId(id: String): WallpaperTheme =
        all.firstOrNull { it.id == id } ?: defaultTheme
}

object WallpaperRepository {

    private const val KEY_THEME_ID = "wp_theme_id"
    private const val KEY_FONT_ID = "wp_font_id"
    private const val KEY_FONT_SIZE_PERCENT = "wp_font_size_percent"
    private const val KEY_SOURCE_ID = "wp_source_filter"
    private const val KEY_SHOW_ENGLISH = "wp_show_english"
    private const val KEY_SHOW_NEPALI = "wp_show_nepali"
    private const val KEY_SHOW_EXAMPLE = "wp_show_example"
    private const val KEY_CHANGE_INTERVAL = "wp_change_interval"
    private const val KEY_LAST_KO = "wp_last_ko"
    private const val KEY_LAST_EN = "wp_last_en"
    private const val KEY_LAST_NE = "wp_last_ne"
    private const val KEY_LAST_SOURCE = "wp_last_source"
    private const val KEY_LAST_EX_KO = "wp_last_ex_ko"
    private const val KEY_LAST_EX_NE = "wp_last_ex_ne"
    private const val KEY_LAST_CHANGE_MS = "wp_last_change_ms"
    private const val KEY_SETTINGS_VERSION = "wp_settings_version"
    private const val KEY_CUSTOM_BG_VERSION = "wp_custom_bg_version"
    private const val KEY_CUSTOM_BG_DARK_TEXT = "wp_custom_bg_dark_text"
    private const val KEY_CUSTOM_TEXT_TONE = "wp_custom_text_tone"

    const val MIN_FONT_SIZE_PERCENT = 70
    const val MAX_FONT_SIZE_PERCENT = 145
    const val DEFAULT_FONT_SIZE_PERCENT = 100

    private const val CUSTOM_BG_FILE_NAME = "custom_wallpaper_bg.jpg"

    private val sourceCache = ConcurrentHashMap<WallpaperSourceFilter, List<WallpaperWordEntry>>()

    fun getCustomBackgroundFile(context: Context): File =
        File(context.applicationContext.filesDir, CUSTOM_BG_FILE_NAME)

    fun hasCustomBackground(context: Context): Boolean {
        val file = getCustomBackgroundFile(context)
        return file.exists() && file.length() > 1024L
    }

    fun getCustomBackgroundVersion(context: Context): Long =
        StudyProgressStore.getLong(context, KEY_CUSTOM_BG_VERSION, 0L)

    fun getCustomTextTone(context: Context): WallpaperTextTone {
        val id = StudyProgressStore.getString(context, KEY_CUSTOM_TEXT_TONE, WallpaperTextTone.AUTO.id)
        return WallpaperTextTone.fromId(id)
    }

    fun setCustomTextTone(context: Context, tone: WallpaperTextTone) {
        StudyProgressStore.putString(context, KEY_CUSTOM_TEXT_TONE, tone.id)
        bumpSettingsVersion(context)
    }

    fun buildCustomTheme(context: Context): WallpaperTheme {
        val tone = getCustomTextTone(context)
        val autoDark = StudyProgressStore.getBoolean(context, KEY_CUSTOM_BG_DARK_TEXT, false)
        val useDarkText = when (tone) {
            WallpaperTextTone.AUTO -> autoDark
            WallpaperTextTone.DARK -> true
            WallpaperTextTone.LIGHT -> false
        }
        return WallpaperTheme(
            id = WallpaperThemes.CUSTOM_THEME_ID,
            name = "My Photo",
            category = WallpaperCategory.PHOTOS,
            isCustomGallery = true,
            overlayColor = if (useDarkText) 0x36FFFFFF else 0x47070D18,
            isDarkText = useDarkText,
            textColor = if (useDarkText) 0xFF101B26 else 0xFFF7FAFF,
            secondaryTextColor = if (useDarkText) 0xFF28394A else 0xFFDFE9F5,
            dividerColor = if (useDarkText) 0x50101B26 else 0x5EFFFFFF,
            drawClouds = false
        )
    }

    /**
     * Copies a photo picked with the zero-permission Android Photo Picker into internal app storage,
     * applies EXIF rotation, downsamples safely, and detects upper-center brightness so text stays legible.
     */
    fun saveCustomBackgroundFromUri(
        context: Context,
        uri: Uri,
        selectWallpaperTheme: Boolean = true
    ): Boolean {
        val appContext = context.applicationContext
        val resolver = appContext.contentResolver
        return runCatching {
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            resolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, bounds) }
            if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return@runCatching false

            val maxDim = 1920
            var sampleSize = 1
            while ((bounds.outWidth / sampleSize) > maxDim * 2 || (bounds.outHeight / sampleSize) > maxDim * 2) {
                sampleSize *= 2
            }

            val decodeOpts = BitmapFactory.Options().apply {
                inSampleSize = sampleSize
                inPreferredConfig = Bitmap.Config.ARGB_8888
            }
            var decoded = resolver.openInputStream(uri)?.use {
                BitmapFactory.decodeStream(it, null, decodeOpts)
            } ?: return@runCatching false

            // Respect EXIF orientation so portrait photos never rotate sideways
            val orientation = runCatching {
                resolver.openInputStream(uri)?.use { stream ->
                    ExifInterface(stream).getAttributeInt(
                        ExifInterface.TAG_ORIENTATION,
                        ExifInterface.ORIENTATION_NORMAL
                    )
                } ?: ExifInterface.ORIENTATION_NORMAL
            }.getOrDefault(ExifInterface.ORIENTATION_NORMAL)

            val degrees = when (orientation) {
                ExifInterface.ORIENTATION_ROTATE_90 -> 90f
                ExifInterface.ORIENTATION_ROTATE_180 -> 180f
                ExifInterface.ORIENTATION_ROTATE_270 -> 270f
                else -> 0f
            }
            if (degrees != 0f) {
                val matrix = Matrix().apply { postRotate(degrees) }
                val rotated = Bitmap.createBitmap(decoded, 0, 0, decoded.width, decoded.height, matrix, true)
                if (rotated != decoded) {
                    decoded.recycle()
                    decoded = rotated
                }
            }

            // Downscale further if still huge
            val longest = maxOf(decoded.width, decoded.height)
            if (longest > maxDim) {
                val scale = maxDim.toFloat() / longest.toFloat()
                val targetW = (decoded.width * scale).toInt().coerceAtLeast(1)
                val targetH = (decoded.height * scale).toInt().coerceAtLeast(1)
                val scaled = Bitmap.createScaledBitmap(decoded, targetW, targetH, true)
                if (scaled != decoded) {
                    decoded.recycle()
                    decoded = scaled
                }
            }

            // Sample upper-center region brightness to pick crisp auto text contrast
            val isBright = estimateUpperCenterLuminance(decoded) > 0.56f

            val dest = getCustomBackgroundFile(appContext)
            val tmp = File(appContext.filesDir, "$CUSTOM_BG_FILE_NAME.part")
            if (tmp.exists()) tmp.delete()
            tmp.outputStream().use { out ->
                decoded.compress(Bitmap.CompressFormat.JPEG, 90, out)
            }
            decoded.recycle()

            if (dest.exists()) dest.delete()
            if (!tmp.renameTo(dest)) {
                tmp.copyTo(dest, overwrite = true)
                tmp.delete()
            }

            StudyProgressStore.putBoolean(appContext, KEY_CUSTOM_BG_DARK_TEXT, isBright)
            StudyProgressStore.putLong(appContext, KEY_CUSTOM_BG_VERSION, System.currentTimeMillis())
            if (selectWallpaperTheme) {
                StudyProgressStore.putString(appContext, KEY_THEME_ID, WallpaperThemes.CUSTOM_THEME_ID)
            }
            bumpSettingsVersion(appContext)
            true
        }.getOrDefault(false)
    }

    private fun estimateUpperCenterLuminance(bitmap: Bitmap): Float {
        val w = bitmap.width
        val h = bitmap.height
        val xStart = (w * 0.20f).toInt().coerceIn(0, w - 1)
        val xEnd = (w * 0.80f).toInt().coerceIn(xStart + 1, w)
        val yStart = (h * 0.20f).toInt().coerceIn(0, h - 1)
        val yEnd = (h * 0.62f).toInt().coerceIn(yStart + 1, h)
        val steps = 16
        var sum = 0f
        var count = 0
        for (yi in 0 until steps) {
            val y = yStart + ((yEnd - yStart - 1) * yi) / (steps - 1).coerceAtLeast(1)
            for (xi in 0 until steps) {
                val x = xStart + ((xEnd - xStart - 1) * xi) / (steps - 1).coerceAtLeast(1)
                val px = bitmap.getPixel(x, y)
                val r = ((px shr 16) and 0xFF) / 255f
                val g = ((px shr 8) and 0xFF) / 255f
                val b = (px and 0xFF) / 255f
                sum += 0.2126f * r + 0.7152f * g + 0.0722f * b
                count++
            }
        }
        return if (count > 0) sum / count else 0.4f
    }

    fun getSelectedTheme(context: Context): WallpaperTheme {
        val id = StudyProgressStore.getString(context, KEY_THEME_ID, WallpaperThemes.defaultTheme.id)
        if (id == WallpaperThemes.CUSTOM_THEME_ID && hasCustomBackground(context)) {
            return buildCustomTheme(context)
        }
        return WallpaperThemes.byId(id)
    }

    fun setSelectedTheme(context: Context, themeId: String) {
        StudyProgressStore.putString(context, KEY_THEME_ID, themeId)
        bumpSettingsVersion(context)
    }

    fun getSelectedFont(context: Context): WallpaperFontOption {
        val id = StudyProgressStore.getString(context, KEY_FONT_ID, WallpaperFontOption.SOBOKHEE_REGULAR.id)
        return WallpaperFontOption.fromId(id)
    }

    fun setSelectedFont(context: Context, font: WallpaperFontOption) {
        StudyProgressStore.putString(context, KEY_FONT_ID, font.id)
        bumpSettingsVersion(context)
    }

    fun getFontSizePercent(context: Context): Int =
        StudyProgressStore.getInt(context, KEY_FONT_SIZE_PERCENT, DEFAULT_FONT_SIZE_PERCENT)
            .coerceIn(MIN_FONT_SIZE_PERCENT, MAX_FONT_SIZE_PERCENT)

    fun setFontSizePercent(context: Context, percent: Int) {
        val clamped = percent.coerceIn(MIN_FONT_SIZE_PERCENT, MAX_FONT_SIZE_PERCENT)
        StudyProgressStore.putInt(context, KEY_FONT_SIZE_PERCENT, clamped)
        bumpSettingsVersion(context)
    }

    fun getFontScale(context: Context): Float =
        getFontSizePercent(context) / 100f

    fun getSelectedSource(context: Context): WallpaperSourceFilter {
        val id = StudyProgressStore.getString(context, KEY_SOURCE_ID, WallpaperSourceFilter.ALL.id)
        return WallpaperSourceFilter.fromId(id)
    }

    fun setSelectedSource(context: Context, filter: WallpaperSourceFilter) {
        StudyProgressStore.putString(context, KEY_SOURCE_ID, filter.id)
        bumpSettingsVersion(context)
    }

    fun getShowEnglish(context: Context): Boolean =
        StudyProgressStore.getBoolean(context, KEY_SHOW_ENGLISH, true)

    fun setShowEnglish(context: Context, show: Boolean) {
        StudyProgressStore.putBoolean(context, KEY_SHOW_ENGLISH, show)
        bumpSettingsVersion(context)
    }

    fun getShowNepali(context: Context): Boolean =
        StudyProgressStore.getBoolean(context, KEY_SHOW_NEPALI, true)

    fun setShowNepali(context: Context, show: Boolean) {
        StudyProgressStore.putBoolean(context, KEY_SHOW_NEPALI, show)
        bumpSettingsVersion(context)
    }

    fun getShowExample(context: Context): Boolean =
        StudyProgressStore.getBoolean(context, KEY_SHOW_EXAMPLE, false)

    fun setShowExample(context: Context, show: Boolean) {
        StudyProgressStore.putBoolean(context, KEY_SHOW_EXAMPLE, show)
        bumpSettingsVersion(context)
    }

    fun getChangeInterval(context: Context): WallpaperChangeInterval {
        val id = StudyProgressStore.getString(context, KEY_CHANGE_INTERVAL, WallpaperChangeInterval.ON_HOME.id)
        return WallpaperChangeInterval.fromId(id)
    }

    fun setChangeInterval(context: Context, interval: WallpaperChangeInterval) {
        StudyProgressStore.putString(context, KEY_CHANGE_INTERVAL, interval.id)
        bumpSettingsVersion(context)
    }

    fun getSettingsVersion(context: Context): Long =
        StudyProgressStore.getLong(context, KEY_SETTINGS_VERSION, 0L)

    private fun bumpSettingsVersion(context: Context) {
        StudyProgressStore.putLong(context, KEY_SETTINGS_VERSION, System.currentTimeMillis())
    }

    fun saveLastEntry(context: Context, entry: WallpaperWordEntry) {
        StudyProgressStore.putString(context, KEY_LAST_KO, entry.korean)
        StudyProgressStore.putString(context, KEY_LAST_EN, entry.english)
        StudyProgressStore.putString(context, KEY_LAST_NE, entry.nepali)
        StudyProgressStore.putString(context, KEY_LAST_SOURCE, entry.sourceLabel)
        StudyProgressStore.putString(context, KEY_LAST_EX_KO, entry.exampleKorean)
        StudyProgressStore.putString(context, KEY_LAST_EX_NE, entry.exampleNepali)
        StudyProgressStore.putLong(context, KEY_LAST_CHANGE_MS, System.currentTimeMillis())
    }

    fun getLastEntry(context: Context): WallpaperWordEntry? {
        val rawKo = StudyProgressStore.getString(context, KEY_LAST_KO, "")
        if (rawKo.isBlank()) return null
        val ko = rawKo
            .substringBefore(" · ")
            .let { splitAlternativeKoreanWords(it).firstOrNull() ?: it }
            .trim()
        if (ko.isBlank()) return null
        return WallpaperWordEntry(
            korean = ko,
            english = StudyProgressStore.getString(context, KEY_LAST_EN, ""),
            nepali = StudyProgressStore.getString(context, KEY_LAST_NE, ""),
            sourceLabel = StudyProgressStore.getString(context, KEY_LAST_SOURCE, ""),
            exampleKorean = StudyProgressStore.getString(context, KEY_LAST_EX_KO, ""),
            exampleNepali = StudyProgressStore.getString(context, KEY_LAST_EX_NE, "")
        )
    }

    fun getLastChangeTimeMs(context: Context): Long =
        StudyProgressStore.getLong(context, KEY_LAST_CHANGE_MS, 0L)

    fun getQuickRandomEntry(
        context: Context,
        filter: WallpaperSourceFilter = getSelectedSource(context),
        excludeKorean: String? = null
    ): WallpaperWordEntry? {
        val appContext = context.applicationContext
        if (filter != WallpaperSourceFilter.ALL) {
            return getRandomEntry(appContext, filter, excludeKorean)
        }

        val cachedPool = sourceCache.values.filter { it.isNotEmpty() }
        if (cachedPool.size >= 4) {
            val chosenList = cachedPool[Random.nextInt(cachedPool.size)]
            return pickRandom(chosenList, excludeKorean)
        }

        val fastBuckets = listOf(
            WallpaperSourceFilter.BASIC_MEANINGS,
            WallpaperSourceFilter.VERBS_ADJECTIVES,
            WallpaperSourceFilter.ADVERBS,
            WallpaperSourceFilter.CONNECTORS
        )
        val bucket = fastBuckets[Random.nextInt(fastBuckets.size)]
        val entries = getEntries(appContext, bucket)
        if (entries.isNotEmpty()) {
            return pickRandom(entries, excludeKorean)
        }
        return getRandomEntry(appContext, WallpaperSourceFilter.BOOK_WORDS, excludeKorean)
    }

    fun getRandomEntry(
        context: Context,
        filter: WallpaperSourceFilter,
        excludeKorean: String? = null
    ): WallpaperWordEntry? {
        val appContext = context.applicationContext
        if (filter == WallpaperSourceFilter.ALL) {
            val nonAllFilters = WallpaperSourceFilter.entries.filter { it != WallpaperSourceFilter.ALL }
            val shuffled = nonAllFilters.shuffled()
            for (f in shuffled) {
                val list = getEntries(appContext, f)
                if (list.isNotEmpty()) {
                    val picked = pickRandom(list, excludeKorean)
                    if (picked != null) return picked
                }
            }
            return null
        }
        val list = getEntries(appContext, filter)
        return pickRandom(list, excludeKorean)
    }

    fun getEntries(
        context: Context,
        filter: WallpaperSourceFilter
    ): List<WallpaperWordEntry> {
        val appContext = context.applicationContext
        if (filter == WallpaperSourceFilter.ALL) {
            return WallpaperSourceFilter.entries
                .filter { it != WallpaperSourceFilter.ALL }
                .flatMap { getEntries(appContext, it) }
        }
        sourceCache[filter]?.let { return it }
        val loaded = loadBucket(appContext, filter)
        if (loaded.isNotEmpty()) {
            sourceCache[filter] = loaded
        }
        return loaded
    }

    private fun pickRandom(
        list: List<WallpaperWordEntry>,
        excludeKorean: String?
    ): WallpaperWordEntry? {
        if (list.isEmpty()) return null
        if (list.size == 1 || excludeKorean.isNullOrBlank()) {
            return list[Random.nextInt(list.size)]
        }
        repeat(6) {
            val candidate = list[Random.nextInt(list.size)]
            if (candidate.korean != excludeKorean) return candidate
        }
        return list[Random.nextInt(list.size)]
    }

    private fun loadBucket(
        context: Context,
        filter: WallpaperSourceFilter
    ): List<WallpaperWordEntry> {
        val out = ArrayList<WallpaperWordEntry>(256)
        when (filter) {
            WallpaperSourceFilter.BASIC_MEANINGS -> {
                runCatching {
                    BasicMeaningsData.allSearchEntries.forEach { entry ->
                        addSplitEntries(out, entry.korean, entry.english, entry.nepali, "Basic Meaning")
                    }
                }
                runCatching {
                    VocabularyData.allWords.forEach { w ->
                        if (w.categoryId != "emergency_numbers") {
                            val singleWords = splitAlternativeKoreanWords(w.koreanRaw)
                            singleWords.forEachIndexed { idx, ko ->
                                val en = if (singleWords.size > 1 && w.englishMeanings.size == singleWords.size) {
                                    w.englishMeanings[idx]
                                } else {
                                    w.englishMeaning
                                }
                                val ne = if (singleWords.size > 1 && w.nepaliMeanings.size == singleWords.size) {
                                    w.nepaliMeanings[idx]
                                } else {
                                    w.nepaliMeaning
                                }
                                addIfValid(out, ko, en, ne, "Basic Meaning")
                            }
                        }
                    }
                }
                runCatching {
                    ExtendedWordsDataLoader.loadEverydayWords(context).forEach { w ->
                        addSplitEntries(out, w.korean, w.english, w.nepali, "Everyday Word")
                    }
                }
                runCatching {
                    ExtendedWordsDataLoader.loadAntonyms(context).forEach { pair ->
                        addSplitEntries(out, pair.firstWord, pair.firstEnglish, pair.firstNepali, "Antonym")
                        addSplitEntries(out, pair.secondWord, pair.secondEnglish, pair.secondNepali, "Antonym")
                    }
                }
                runCatching {
                    ExtendedWordsDataLoader.loadSynonyms(context).forEach { group ->
                        // Emit each synonym individually so wallpapers show one Korean word at a time
                        group.synonyms.forEach { syn ->
                            addSplitEntries(out, syn, group.english, group.nepali, "Synonym")
                        }
                    }
                }
                runCatching {
                    ExtendedWordsDataLoader.loadHomonyms(context).forEach { group ->
                        group.meanings.forEach { m ->
                            addSplitEntries(out, m.korean, m.english, m.nepali, "Homonym")
                        }
                    }
                }
                runCatching {
                    ExtendedWordsDataLoader.loadMultiMeanings(context).forEach { word ->
                        val en = word.meanings.take(2).mapNotNull { it.english.takeIf(String::isNotBlank) }.joinToString(" · ")
                        val ne = word.meanings.take(2).mapNotNull { it.nepali.takeIf(String::isNotBlank) }.joinToString(" · ")
                        addSplitEntries(out, word.word, en, ne, "Multi-meaning")
                    }
                }
                runCatching {
                    CountersData.allCounters.forEach { c ->
                        val ex = c.examples.firstOrNull()
                        addSplitEntries(
                            target = out,
                            korean = c.unit,
                            english = c.category,
                            nepali = c.title,
                            sourceLabel = "Counter",
                            exampleKorean = ex?.first.orEmpty(),
                            exampleNepali = ex?.second.orEmpty()
                        )
                    }
                }
            }

            WallpaperSourceFilter.BOOK_WORDS -> {
                runCatching {
                    BookMeaningsDataLoader.loadAllUniqueBookWords(context).forEach { w ->
                        addSplitEntries(out, w.korean, w.english, w.nepali, "Book Meaning")
                    }
                }
            }

            WallpaperSourceFilter.VERBS_ADJECTIVES -> {
                runCatching {
                    ExtendedWordsDataLoader.loadVerbs(context).forEach { v ->
                        addSplitEntries(out, v.korean, v.english, v.nepali, "Verb / Adjective")
                    }
                }
            }

            WallpaperSourceFilter.ADVERBS -> {
                runCatching {
                    WordStudyLoader.loadAdverbs(context).forEach { entry ->
                        val ex = entry.examples.firstOrNull()
                        addSplitEntries(
                            target = out,
                            korean = entry.korean,
                            english = "",
                            nepali = entry.nepaliMeaning,
                            sourceLabel = "Adverb",
                            exampleKorean = ex?.korean.orEmpty(),
                            exampleNepali = ex?.nepali.orEmpty()
                        )
                    }
                }
            }

            WallpaperSourceFilter.CONNECTORS -> {
                runCatching {
                    WordStudyLoader.loadConnectors(context).forEach { entry ->
                        val ex = entry.examples.firstOrNull()
                        addSplitEntries(
                            target = out,
                            korean = entry.korean,
                            english = "",
                            nepali = entry.nepaliMeaning,
                            sourceLabel = "Connector",
                            exampleKorean = ex?.korean.orEmpty(),
                            exampleNepali = ex?.nepali.orEmpty()
                        )
                    }
                }
            }

            WallpaperSourceFilter.ALL -> Unit
        }
        return out
    }

    private fun splitAlternativeKoreanWords(raw: String): List<String> {
        val trimmed = raw.trim()
        if (trimmed.isEmpty()) return emptyList()
        if (trimmed.startsWith("-") || trimmed.contains("(으)") || trimmed.contains("=")) {
            return listOf(trimmed)
        }
        if (trimmed.contains(" / ")) {
            val parts = trimmed.split(" / ")
                .map { it.trim() }
                .filter { it.isNotEmpty() }
            if (parts.isNotEmpty()) return parts.distinct()
        }
        if (trimmed.contains("/")) {
            val parts = trimmed.split("/")
                .map { it.trim() }
                .filter { it.isNotEmpty() }
            if (parts.size > 1 && parts.all { it.length >= 2 }) {
                return parts.distinct()
            }
        }
        return listOf(trimmed)
    }

    private fun addSplitEntries(
        target: MutableList<WallpaperWordEntry>,
        korean: String,
        english: String,
        nepali: String,
        sourceLabel: String,
        exampleKorean: String = "",
        exampleNepali: String = ""
    ) {
        splitAlternativeKoreanWords(korean).forEach { singleKo ->
            addIfValid(
                target = target,
                korean = singleKo,
                english = english,
                nepali = nepali,
                sourceLabel = sourceLabel,
                exampleKorean = exampleKorean,
                exampleNepali = exampleNepali
            )
        }
    }

    private fun addIfValid(
        target: MutableList<WallpaperWordEntry>,
        korean: String,
        english: String,
        nepali: String,
        sourceLabel: String,
        exampleKorean: String = "",
        exampleNepali: String = ""
    ) {
        val ko = korean.trim()
        val en = english.trim()
        val ne = nepali.trim()
        if (ko.isBlank()) return
        if (en.isBlank() && ne.isBlank()) return
        if (ko.length > 48) return
        target.add(
            WallpaperWordEntry(
                korean = ko,
                english = en.take(120),
                nepali = ne.take(140),
                sourceLabel = sourceLabel,
                exampleKorean = exampleKorean.trim().take(120),
                exampleNepali = exampleNepali.trim().take(140)
            )
        )
    }
}
