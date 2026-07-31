package com.example.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

private val LightColorScheme = lightColorScheme(
    primary = IndigoPrimary,
    onPrimary = Color.White,
    primaryContainer = IndigoPrimaryLight,
    onPrimaryContainer = IndigoPrimaryDark,
    secondary = TealSecondary,
    onSecondary = Color.White,
    secondaryContainer = TealSecondaryLight,
    tertiary = AmberTertiary,
    tertiaryContainer = AmberTertiaryLight,
    background = SurfaceLight,
    surface = Color.White,
    surfaceVariant = SurfaceContainerLight,
    onBackground = Color(0xFF1A1C1E),
    onSurface = Color(0xFF1A1C1E)
)

private val DarkColorScheme = darkColorScheme(
    primary = Color(0xFFB3C5FF),
    onPrimary = IndigoPrimaryDark,
    primaryContainer = IndigoPrimary,
    secondary = Color(0xFF80CBC4),
    tertiary = Color(0xFFFFB74D),
    background = Color(0xFF121318),
    surface = Color(0xFF1C1D24),
    surfaceVariant = Color(0xFF282A36),
    onBackground = Color(0xFFE2E2E9),
    onSurface = Color(0xFFE2E2E9)
)

@Composable
fun KoreanGrammarTheme(
    darkTheme: Boolean = false,
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
