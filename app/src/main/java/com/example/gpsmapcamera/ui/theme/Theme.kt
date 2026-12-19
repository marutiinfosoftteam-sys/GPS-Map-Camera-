package com.example.gpsmapcamera.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import com.example.gpsmapcamera.data.model.AppThemeMode

private val BrandLightColorScheme = lightColorScheme(
    primary = BrandYellow,
    onPrimary = OnBrandYellow,
    secondary = OnBrandYellow,
    onSecondary = Color.White,
    tertiary = LinkBlue,
    background = Color(0xFFF7FAFD),
    onBackground = OnBrandYellow,
    surface = Color.White,
    onSurface = OnBrandYellow,
    surfaceVariant = Color(0xFFF3F5F8),
    onSurfaceVariant = Color(0xFF5B6478),
    outline = Color(0xFFE6EAF0),
    error = DestructiveRed,
    onError = Color.White
)

private val BrandDarkColorScheme = darkColorScheme(
    primary = BrandYellow,
    onPrimary = OnBrandYellow,
    secondary = BrandYellow,
    onSecondary = OnBrandYellow,
    tertiary = LinkBlue,
    background = Color(0xFF0E131E),
    onBackground = Color.White,
    surface = Color(0xFF151C2B),
    onSurface = Color.White,
    surfaceVariant = Color(0xFF1E273B),
    onSurfaceVariant = Color(0xFFCBD5E1),
    outline = Color(0xFF2E384D),
    surfaceContainerHigh = Color(0xFF1A2233),
    surfaceContainer = Color(0xFF151C2B),
    surfaceContainerLow = Color(0xFF151C2B),
    error = DestructiveRed,
    onError = Color.White
)

@Composable
fun GpsMapCameraTheme(
    themeMode: AppThemeMode = AppThemeMode.LIGHT,
    content: @Composable () -> Unit
) {
    val dark = when (themeMode) {
        AppThemeMode.DARK -> true
        AppThemeMode.LIGHT -> false
        AppThemeMode.SYSTEM -> isSystemInDarkTheme()
    }
    isDarkPalette = dark
    MaterialTheme(
        colorScheme = if (dark) BrandDarkColorScheme else BrandLightColorScheme,
        typography = Typography,
        content = content
    )
}
