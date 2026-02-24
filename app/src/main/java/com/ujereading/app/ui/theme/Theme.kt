package com.ujereading.app.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val LightColorScheme = lightColorScheme(
    primary = CaramelPrimary,
    onPrimary = Color.White,
    primaryContainer = CreamPrimaryContainer,
    onPrimaryContainer = OnCreamPrimaryContainer,
    secondary = PrimaryHover,
    onSecondary = Color.White,
    secondaryContainer = LatteSecondaryVariant,
    onSecondaryContainer = TextPrimary,
    tertiary = HighlightLatte,
    onTertiary = Color.White,
    tertiaryContainer = SurfaceLight,
    onTertiaryContainer = TextPrimary,
    background = WarmCreamBackground,
    onBackground = TextPrimary,
    surface = GlassSurfaceWhite,
    onSurface = TextPrimary,
    surfaceVariant = LatteSecondaryVariant,
    onSurfaceVariant = TextMuted,
    outline = GlassBorderLight,
    outlineVariant = GlassBorderVibrant
)

private val DarkColorScheme = darkColorScheme(
    primary = Primary,
    onPrimary = Color.White,
    primaryContainer = HighlightLatte,
    onPrimaryContainer = Color.White,
    secondary = PrimaryCoffee,
    onSecondary = Color.White,
    secondaryContainer = SurfaceDark,
    onSecondaryContainer = TextOnDark,
    tertiary = HighlightLatte,
    onTertiary = Color.White,
    tertiaryContainer = SurfaceDark,
    onTertiaryContainer = TextOnDark,
    background = BackgroundDark,
    onBackground = TextOnDark,
    surface = GlassSurfaceDark,
    onSurface = TextOnDark,
    surfaceVariant = SurfaceDark,
    onSurfaceVariant = TextOnDarkMuted,
    outline = GlassBorderDark,
    outlineVariant = Color(0xFF35302C)
)

val LocalAppThemeIsDark = androidx.compose.runtime.staticCompositionLocalOf { false }

@Composable
fun RuangKGNTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = Color.Transparent.toArgb()
            window.navigationBarColor = Color.Transparent.toArgb()
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !darkTheme
            WindowCompat.getInsetsController(window, view).isAppearanceLightNavigationBars = !darkTheme
        }
    }

    androidx.compose.runtime.CompositionLocalProvider(LocalAppThemeIsDark provides darkTheme) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            content = content
        )
    }
}
