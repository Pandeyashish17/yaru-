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
    val useAuroraOrbs: Boolean = false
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
            id = "cat_mascot",
            title = "Yaru Cat",
            subtitle = "Mascot",
            aliasClassName = "com.example.LauncherCatMascot",
            bgColor = Color(0xFFFFF3D6),
            previewRes = R.drawable.img_mascot_icon,
            isRasterFullBleed = true
        ),
        AppLogoOption(
            id = "bubble_mascot",
            title = "Hello Yaru",
            subtitle = "Mascot",
            aliasClassName = "com.example.LauncherBubbleMascot",
            bgColor = Color(0xFFFDF6E8),
            previewRes = R.drawable.ic_yaru_mascot_1791192541835,
            isRasterFullBleed = true
        ),
        AppLogoOption(
            id = "indigo_book",
            title = "Study Book",
            subtitle = "Classic",
            aliasClassName = "com.example.LauncherIndigoBook",
            bgColor = Color(0xFF2A2696),
            previewRes = R.drawable.img_app_icon_1785466722998,
            isRasterFullBleed = true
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

    val splashSceneOptions: List<SplashSceneOption> = listOf(
        SplashSceneOption(
            id = "aurora_mountains",
            title = "Aurora Night",
            bgColor = Color(0xFF050508),
            fgColor = Color(0xFFF3F4F8),
            accentColor = Color(0xFF7C8CFF),
            bgImageRes = R.drawable.splash_mountains,
            useAuroraOrbs = true
        ),
        SplashSceneOption(
            id = "minimal_theme",
            title = "Theme Minimal",
            bgColor = Color(0xFF121216),
            fgColor = Color(0xFFFFFFFF),
            accentColor = Color(0xFF6366F1),
            bgImageRes = null,
            useAuroraOrbs = false
        ),
        SplashSceneOption(
            id = "obsidian_dark",
            title = "Obsidian",
            bgColor = Color(0xFF0B0B0F),
            fgColor = Color(0xFFF8FAFC),
            accentColor = Color(0xFF38BDF8),
            bgImageRes = null,
            useAuroraOrbs = false
        ),
        SplashSceneOption(
            id = "cream_paper",
            title = "Warm Cream",
            bgColor = Color(0xFFFAF6EE),
            fgColor = Color(0xFF1E1B16),
            accentColor = Color(0xFFD97706),
            bgImageRes = null,
            useAuroraOrbs = false
        ),
        SplashSceneOption(
            id = "starry_night",
            title = "Starry Night",
            bgColor = Color(0xFF070B19),
            fgColor = Color(0xFFF8FAFC),
            accentColor = Color(0xFF818CF8),
            bgImageRes = R.drawable.img_wp_starry_night
        ),
        SplashSceneOption(
            id = "cherry_blossoms",
            title = "Blossoms",
            bgColor = Color(0xFF2B1220),
            fgColor = Color(0xFFFFFFFF),
            accentColor = Color(0xFFF472B6),
            bgImageRes = R.drawable.img_wp_cherry_blossoms
        ),
        SplashSceneOption(
            id = "alpine_lake",
            title = "Alpine Lake",
            bgColor = Color(0xFF0A1D26),
            fgColor = Color(0xFFFFFFFF),
            accentColor = Color(0xFF2DD4BF),
            bgImageRes = R.drawable.img_wp_alpine_lake
        ),
        SplashSceneOption(
            id = "bamboo_mist",
            title = "Bamboo Mist",
            bgColor = Color(0xFF0E1F18),
            fgColor = Color(0xFFFFFFFF),
            accentColor = Color(0xFF34D399),
            bgImageRes = R.drawable.img_wp_bamboo_mist
        ),
        SplashSceneOption(
            id = "sunset_sea",
            title = "Sunset Sea",
            bgColor = Color(0xFF261210),
            fgColor = Color(0xFFFFFFFF),
            accentColor = Color(0xFFFB923C),
            bgImageRes = R.drawable.img_wp_sunset_sea
        ),
        SplashSceneOption(
            id = "autumn_forest",
            title = "Autumn",
            bgColor = Color(0xFF24140B),
            fgColor = Color(0xFFFFFFFF),
            accentColor = Color(0xFFF59E0B),
            bgImageRes = R.drawable.img_wp_autumn_forest
        ),
        SplashSceneOption(
            id = "moonlit_ocean",
            title = "Moonlit Sea",
            bgColor = Color(0xFF07111F),
            fgColor = Color(0xFFFFFFFF),
            accentColor = Color(0xFF60A5FA),
            bgImageRes = R.drawable.img_wp_moonlit_ocean
        ),
        SplashSceneOption(
            id = "meadow_sky",
            title = "Meadow Sky",
            bgColor = Color(0xFF10212D),
            fgColor = Color(0xFFFFFFFF),
            accentColor = Color(0xFF4ADE80),
            bgImageRes = R.drawable.img_wp_meadow_sky
        )
    )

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
        _selectedSplashSceneId.value = if (splashSceneOptions.any { it.id == savedScene }) savedScene else DEFAULT_SPLASH_SCENE_ID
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
        if (splashSceneOptions.none { it.id == sceneId }) return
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

    fun resolveSplashLogo(logoId: String, splashIconId: String): AppLogoOption? {
        val iconOpt = splashIconOptions.firstOrNull { it.id == splashIconId } ?: return logoById(logoId)
        return when (iconOpt.mode) {
            SplashIconMode.NONE -> null
            SplashIconMode.MATCH_LOGO -> logoById(logoId)
            SplashIconMode.FIXED_LOGO -> logoById(iconOpt.logoId ?: logoId)
        }
    }
}
