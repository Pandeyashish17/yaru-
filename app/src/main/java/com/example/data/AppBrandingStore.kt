package com.example.data

import android.content.ComponentName
import android.content.Context
import android.content.pm.PackageManager
import androidx.annotation.DrawableRes
import androidx.compose.ui.graphics.Color
import com.example.R
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class AppLogoOption(
    val id: String,
    val title: String,
    val subtitle: String,
    val aliasClassName: String,
    val bgColor: Color,
    @DrawableRes val previewRes: Int,
    val isRasterFullBleed: Boolean = false
)

enum class SplashIconMode {
    MATCH_LOGO,
    NONE,
    FIXED_LOGO
}

data class SplashIconOption(
    val id: String,
    val title: String,
    val mode: SplashIconMode,
    val logoId: String? = null
)

data class SplashSceneOption(
    val id: String,
    val title: String,
    val bgColor: Color,
    val fgColor: Color,
    val accentColor: Color,
    @DrawableRes val bgImageRes: Int? = null,
    val useAuroraOrbs: Boolean = false,
    val wallpaperTheme: WallpaperTheme? = null,
    val category: WallpaperCategory? = null
)

object AppBrandingStore {
    private const val PREFS_NAME = "app_branding_prefs"
    private const val KEY_LOGO_ID = "selected_logo_id"
    private const val KEY_SPLASH_SCENE_ID = "selected_splash_scene_id"
    private const val KEY_SPLASH_ICON_ID = "selected_splash_icon_id"

    const val DEFAULT_LOGO_ID = "yaru_ink"
    const val DEFAULT_SPLASH_SCENE_ID = "aurora_mountains"
    const val DEFAULT_SPLASH_ICON_ID = "match_logo"

    val logoOptions: List<AppLogoOption> = listOf(
        AppLogoOption(
            id = "yaru_ink",
            title = "Yaru Ink",
            subtitle = "Default",
            aliasClassName = "com.example.LauncherDefault",
            bgColor = Color(0xFF000000),
            previewRes = R.drawable.img_yaru_app_icon,
            isRasterFullBleed = true
        ),
        AppLogoOption(
            id = "seoul_tower",
            title = "Namsan",
            subtitle = "Seoul",
            aliasClassName = "com.example.LauncherSeoulTower",
            bgColor = Color(0xFF0F172A),
            previewRes = R.drawable.ic_logo_seoul_tower_fg
        ),
        AppLogoOption(
            id = "wave_sound",
            title = "Sound Wave",
            subtitle = "Speak",
            aliasClassName = "com.example.LauncherWaveSound",
            bgColor = Color(0xFF312E81),
            previewRes = R.drawable.ic_logo_wave_sound_fg
        ),
        AppLogoOption(
            id = "peak_star",
            title = "Peak Star",
            subtitle = "Summit",
            aliasClassName = "com.example.LauncherPeakStar",
            bgColor = Color(0xFF064E3B),
            previewRes = R.drawable.ic_logo_peak_star_fg
        ),
        AppLogoOption(
            id = "han_crimson",
            title = "Han Crimson",
            subtitle = "한 · Seal",
            aliasClassName = "com.example.LauncherHanCrimson",
            bgColor = Color(0xFF991B1B),
            previewRes = R.drawable.ic_logo_han_crimson_fg
        ),
        AppLogoOption(
            id = "ga_cobalt",
            title = "Ga Cobalt",
            subtitle = "가 · Bold",
            aliasClassName = "com.example.LauncherGaCobalt",
            bgColor = Color(0xFF1D4ED8),
            previewRes = R.drawable.ic_logo_ga_cobalt_fg
        ),
        AppLogoOption(
            id = "geul_emerald",
            title = "Geul Forest",
            subtitle = "글 · Calm",
            aliasClassName = "com.example.LauncherGeulEmerald",
            bgColor = Color(0xFF065F46),
            previewRes = R.drawable.ic_logo_geul_emerald_fg
        ),
        AppLogoOption(
            id = "taegeuk_navy",
            title = "Taegeuk",
            subtitle = "Heritage",
            aliasClassName = "com.example.LauncherTaegeukNavy",
            bgColor = Color(0xFF0F172A),
            previewRes = R.drawable.ic_logo_taegeuk_navy_fg
        ),
        AppLogoOption(
            id = "sakura_blossom",
            title = "Blossom",
            subtitle = "Spring",
            aliasClassName = "com.example.LauncherSakuraBlossom",
            bgColor = Color(0xFFFCE7F3),
            previewRes = R.drawable.ic_logo_sakura_blossom_fg
        ),
        AppLogoOption(
            id = "seoul_mountain",
            title = "Twin Peaks",
            subtitle = "NP · KR",
            aliasClassName = "com.example.LauncherSeoulMountain",
            bgColor = Color(0xFF111827),
            previewRes = R.drawable.ic_logo_seoul_mountain_fg
        ),
        AppLogoOption(
            id = "golden_moon",
            title = "Night Moon",
            subtitle = "Focus",
            aliasClassName = "com.example.LauncherGoldenMoon",
            bgColor = Color(0xFF1E1B4B),
            previewRes = R.drawable.ic_logo_golden_moon_fg
        ),
        AppLogoOption(
            id = "sun_amber",
            title = "Morning Sun",
            subtitle = "Daily",
            aliasClassName = "com.example.LauncherSunAmber",
            bgColor = Color(0xFFB45309),
            previewRes = R.drawable.ic_logo_sun_amber_fg
        ),
        AppLogoOption(
            id = "open_book_teal",
            title = "Teal Reader",
            subtitle = "Grammar",
            aliasClassName = "com.example.LauncherOpenBookTeal",
            bgColor = Color(0xFF0F766E),
            previewRes = R.drawable.ic_logo_open_book_teal_fg
        ),
        AppLogoOption(
            id = "lantern_coral",
            title = "Lantern",
            subtitle = "Seoul",
            aliasClassName = "com.example.LauncherLanternCoral",
            bgColor = Color(0xFFC2410C),
            previewRes = R.drawable.ic_logo_lantern_coral_fg
        ),
        AppLogoOption(
            id = "speech_violet",
            title = "Speak Wave",
            subtitle = "Audio",
            aliasClassName = "com.example.LauncherSpeechViolet",
            bgColor = Color(0xFF6D28D9),
            previewRes = R.drawable.ic_logo_speech_violet_fg
        ),
        AppLogoOption(
            id = "lotus_plum",
            title = "Royal Lotus",
            subtitle = "Peace",
            aliasClassName = "com.example.LauncherLotusPlum",
            bgColor = Color(0xFF581C87),
            previewRes = R.drawable.ic_logo_lotus_plum_fg
        ),
        AppLogoOption(
            id = "mono_minimal",
            title = "Pure Mono",
            subtitle = "Grid",
            aliasClassName = "com.example.LauncherMonoMinimal",
            bgColor = Color(0xFF18181B),
            previewRes = R.drawable.ic_logo_mono_minimal_fg
        ),
        AppLogoOption(
            id = "mint_spark",
            title = "Fresh Spark",
            subtitle = "Bright",
            aliasClassName = "com.example.LauncherMintSpark",
            bgColor = Color(0xFF047857),
            previewRes = R.drawable.ic_logo_mint_spark_fg
        )
    )

    val splashIconOptions: List<SplashIconOption> = buildList {
        add(SplashIconOption(id = "match_logo", title = "Match Logo", mode = SplashIconMode.MATCH_LOGO))
        add(SplashIconOption(id = "none", title = "No Icon", mode = SplashIconMode.NONE))
        logoOptions.forEach { logo ->
            add(
                SplashIconOption(
                    id = logo.id,
                    title = logo.title,
                    mode = SplashIconMode.FIXED_LOGO,
                    logoId = logo.id
                )
            )
        }
    }

    val splashSceneOptions: List<SplashSceneOption> = buildList {
        add(
            SplashSceneOption(
                id = "aurora_mountains",
                title = "Aurora Night",
                bgColor = Color(0xFF050508),
                fgColor = Color(0xFFF3F4F8),
                accentColor = Color(0xFF7C8CFF),
                bgImageRes = R.drawable.splash_mountains,
                useAuroraOrbs = true,
                category = WallpaperCategory.PHOTOS
            )
        )
        add(
            SplashSceneOption(
                id = "minimal_theme",
                title = "Theme Minimal",
                bgColor = Color(0xFF121216),
                fgColor = Color(0xFFFFFFFF),
                accentColor = Color(0xFF6366F1),
                bgImageRes = null,
                useAuroraOrbs = false,
                category = null
            )
        )
        add(
            SplashSceneOption(
                id = "obsidian_dark",
                title = "Obsidian",
                bgColor = Color(0xFF0B0B0F),
                fgColor = Color(0xFFF8FAFC),
                accentColor = Color(0xFF38BDF8),
                bgImageRes = null,
                useAuroraOrbs = false,
                category = WallpaperCategory.DARK
            )
        )
        add(
            SplashSceneOption(
                id = "cream_paper",
                title = "Warm Cream",
                bgColor = Color(0xFFFAF6EE),
                fgColor = Color(0xFF1E1B16),
                accentColor = Color(0xFFD97706),
                bgImageRes = null,
                useAuroraOrbs = false,
                category = WallpaperCategory.PASTEL
            )
        )
        WallpaperThemes.all.forEach { wp ->
            val bgColor = when {
                wp.gradientColors.isNotEmpty() -> Color(wp.gradientColors.first())
                wp.isDarkText -> Color(0xFF162231)
                else -> Color(0xFF0B111C)
            }
            val fgColor = wp.composeTextColor
            val accentColor = if (wp.isDarkText) Color(0xFF2563EB) else Color(0xFF7DD3FC)
            add(
                SplashSceneOption(
                    id = wp.id,
                    title = wp.name,
                    bgColor = bgColor,
                    fgColor = fgColor,
                    accentColor = accentColor,
                    bgImageRes = wp.imageRes,
                    useAuroraOrbs = false,
                    wallpaperTheme = wp,
                    category = wp.category
                )
            )
        }
    }

    private val _selectedLogoId = MutableStateFlow(DEFAULT_LOGO_ID)
    val selectedLogoId: StateFlow<String> = _selectedLogoId.asStateFlow()

    private val _selectedSplashSceneId = MutableStateFlow(DEFAULT_SPLASH_SCENE_ID)
    val selectedSplashSceneId: StateFlow<String> = _selectedSplashSceneId.asStateFlow()

    private val _selectedSplashIconId = MutableStateFlow(DEFAULT_SPLASH_ICON_ID)
    val selectedSplashIconId: StateFlow<String> = _selectedSplashIconId.asStateFlow()

    @Volatile
    private var initialized = false

    fun init(context: Context) {
        if (initialized) return
        val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val savedLogo = prefs.getString(KEY_LOGO_ID, DEFAULT_LOGO_ID) ?: DEFAULT_LOGO_ID
        val savedScene = prefs.getString(KEY_SPLASH_SCENE_ID, DEFAULT_SPLASH_SCENE_ID) ?: DEFAULT_SPLASH_SCENE_ID
        val savedIcon = prefs.getString(KEY_SPLASH_ICON_ID, DEFAULT_SPLASH_ICON_ID) ?: DEFAULT_SPLASH_ICON_ID
        _selectedLogoId.value = if (logoOptions.any { it.id == savedLogo }) savedLogo else DEFAULT_LOGO_ID
        _selectedSplashSceneId.value = when {
            savedScene == WallpaperThemes.CUSTOM_THEME_ID && WallpaperRepository.hasCustomBackground(context) -> savedScene
            splashSceneOptions.any { it.id == savedScene } -> savedScene
            else -> DEFAULT_SPLASH_SCENE_ID
        }
        _selectedSplashIconId.value = if (splashIconOptions.any { it.id == savedIcon }) savedIcon else DEFAULT_SPLASH_ICON_ID
        initialized = true
    }

    fun selectLogo(context: Context, logoId: String): Boolean {
        val target = logoOptions.firstOrNull { it.id == logoId } ?: return false
        val appCtx = context.applicationContext
        appCtx.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_LOGO_ID, target.id)
            .apply()
        _selectedLogoId.value = target.id

        return runCatching {
            val pm = appCtx.packageManager
            val pkg = appCtx.packageName
            // Enable the new alias first so the app always has an active launcher component.
            pm.setComponentEnabledSetting(
                ComponentName(pkg, target.aliasClassName),
                PackageManager.COMPONENT_ENABLED_STATE_ENABLED,
                PackageManager.DONT_KILL_APP
            )
            logoOptions.forEach { option ->
                if (option.id != target.id) {
                    pm.setComponentEnabledSetting(
                        ComponentName(pkg, option.aliasClassName),
                        PackageManager.COMPONENT_ENABLED_STATE_DISABLED,
                        PackageManager.DONT_KILL_APP
                    )
                }
            }
            true
        }.getOrDefault(false)
    }

    fun selectSplashScene(context: Context, sceneId: String) {
        val valid = sceneId == WallpaperThemes.CUSTOM_THEME_ID || splashSceneOptions.any { it.id == sceneId }
        if (!valid) return
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_SPLASH_SCENE_ID, sceneId)
            .apply()
        _selectedSplashSceneId.value = sceneId
    }

    fun selectSplashIcon(context: Context, iconId: String) {
        if (splashIconOptions.none { it.id == iconId }) return
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_SPLASH_ICON_ID, iconId)
            .apply()
        _selectedSplashIconId.value = iconId
    }

    fun logoById(id: String): AppLogoOption =
        logoOptions.firstOrNull { it.id == id } ?: logoOptions.first()

    fun sceneById(id: String): SplashSceneOption =
        splashSceneOptions.firstOrNull { it.id == id } ?: splashSceneOptions.first()

    fun resolveScene(context: Context, id: String): SplashSceneOption {
        if (id == WallpaperThemes.CUSTOM_THEME_ID && WallpaperRepository.hasCustomBackground(context)) {
            val customWp = WallpaperRepository.buildCustomTheme(context)
            return SplashSceneOption(
                id = customWp.id,
                title = customWp.name,
                bgColor = Color(0xFF101824),
                fgColor = customWp.composeTextColor,
                accentColor = if (customWp.isDarkText) Color(0xFF2563EB) else Color(0xFF7DD3FC),
                wallpaperTheme = customWp,
                category = WallpaperCategory.PHOTOS
            )
        }
        return sceneById(id)
    }

    fun resolveSplashLogo(logoId: String, splashIconId: String): AppLogoOption? {
        val iconOpt = splashIconOptions.firstOrNull { it.id == splashIconId } ?: return logoById(logoId)
        return when (iconOpt.mode) {
            SplashIconMode.NONE -> null
            SplashIconMode.MATCH_LOGO -> logoById(logoId)
            SplashIconMode.FIXED_LOGO -> logoById(iconOpt.logoId ?: logoId)
        }
    }
}
