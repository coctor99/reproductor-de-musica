package com.personal.musicplayer.ui.theme

import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// Dark color scheme (principal)
val DarkColorScheme = darkColorScheme(
    primary = Color(0xFF34D399),      // emerald_400
    onPrimary = Color.Black,
    primaryContainer = Color(0xFF064E3B), // emerald_900
    onPrimaryContainer = Color(0xFFD1FAE5), // emerald_100

    secondary = Color(0xFF67E8F9),    // cyan_300
    onSecondary = Color.Black,
    secondaryContainer = Color(0xFF164E63), // cyan_900
    onSecondaryContainer = Color(0xFFCFFAFE), // cyan_100

    tertiary = Color(0xFFA7F3D0),     // emerald_200
    onTertiary = Color.Black,
    tertiaryContainer = Color(0xFF022C22), // emerald_950
    onTertiaryContainer = Color(0xFFECFDF5), // emerald_50

    error = Color(0xFFF87171),        // red_400
    onError = Color.White,
    errorContainer = Color(0xFF7F1D1D), // red_900
    onErrorContainer = Color(0xFFFEE2E2), // red_100

    background = Color(0xFF121212),   // background_dark
    onBackground = Color.White,

    surface = Color(0xFF1E1E1E),      // surface_dark
    onSurface = Color.White,

    surfaceVariant = Color(0xFF2A2A2A), // surface_variant_dark
    onSurfaceVariant = Color(0xFFB0B0B0), // on_surface_variant_dark

    outline = Color(0xFF444444),      // outline_dark
    outlineVariant = Color(0xFF333333), // outline_variant_dark

    scrim = Color(0xFF000000),
    inverseSurface = Color.White,
    inverseOnSurface = Color.Black,
    inversePrimary = Color(0xFF059669) // emerald_600
)

// Light color scheme (fallback)
val LightColorScheme = lightColorScheme(
    primary = Color(0xFF059669),      // emerald_600
    onPrimary = Color.White,
    primaryContainer = Color(0xFFD1FAE5), // emerald_100
    onPrimaryContainer = Color(0xFF064E3B), // emerald_900

    secondary = Color(0xFF0891B2),    // cyan_600
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFCFFAFE), // cyan_100
    onSecondaryContainer = Color(0xFF164E63), // cyan_900

    tertiary = Color(0xFF059669),     // emerald_600
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFD1FAE5), // emerald_100
    onTertiaryContainer = Color(0xFF064E3B), // emerald_900

    error = Color(0xFFDC2626),
    onError = Color.White,
    errorContainer = Color(0xFFFEE2E2),
    onErrorContainer = Color(0xFF7F1D1D),

    background = Color(0xFFFAFAFA),
    onBackground = Color(0xFF121212),

    surface = Color.White,
    onSurface = Color(0xFF121212),

    surfaceVariant = Color(0xFFE0E0E0),
    onSurfaceVariant = Color(0xFF444444),

    outline = Color(0xFF757575),
    outlineVariant = Color(0xFFBDBDBD),

    scrim = Color.Black,
    inverseSurface = Color(0xFF121212),
    inverseOnSurface = Color.White,
    inversePrimary = Color(0xFF34D399) // emerald_400
)

@Composable
fun provideColorScheme(content: @Composable () -> Unit) {
    val darkColors = DarkColorScheme
    val lightColors = LightColorScheme

    androidx.compose.material3.MaterialTheme(
        colorScheme = darkColors, // Forzamos dark theme
        typography = Typography,
        shapes = Shapes,
        content = content
    )
}