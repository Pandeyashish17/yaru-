package com.example.ui.theme

import android.app.Activity
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

// Pure white background and black text
val PureWhite = Color(0xFFFFFFFF)
val PureBlack = Color(0xFF000000)
val DarkText = Color(0xFF111111)
val GrayText = Color(0xFF555555)
val LightGrayBorder = Color(0xFFE5E5E5)
val SubtleGray = Color(0xFFF7F7F7)

private val PureWhiteColorScheme = lightColorScheme(
    primary = PureBlack,
    onPrimary = PureWhite,
    primaryContainer = SubtleGray,
    onPrimaryContainer = DarkText,
    secondary = PureBlack,
    onSecondary = PureWhite,
    secondaryContainer = SubtleGray,
    onSecondaryContainer = DarkText,
    tertiary = GrayText,
    onTertiary = PureWhite,
    background = PureWhite,
    surface = PureWhite,
    surfaceVariant = SubtleGray,
    onBackground = DarkText,
    onSurface = DarkText,
    onSurfaceVariant = GrayText,
    outline = LightGrayBorder,
    outlineVariant = LightGrayBorder
)

@Composable
fun KoreanGrammarTheme(
    darkTheme: Boolean = false, // Always false: strictly pure white background & black text
    content: @Composable () -> Unit
) {
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                window.statusBarColor = Color.White.toArgb()
                window.navigationBarColor = Color.White.toArgb()
                val insetsController = WindowCompat.getInsetsController(window, view)
                insetsController.isAppearanceLightStatusBars = true
                insetsController.isAppearanceLightNavigationBars = true
            }
        }
    }

    MaterialTheme(
        colorScheme = PureWhiteColorScheme,
        typography = Typography,
        content = content
    )
}
