package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection

private val LisanDarkColorScheme = darkColorScheme(
    primary = CyanAccent,
    onPrimary = NavyDeep,
    primaryContainer = Color(0xFF0C4A6E),
    onPrimaryContainer = CyanSoft,
    secondary = VioletBright,
    onSecondary = Color.White,
    secondaryContainer = VioletDeep,
    onSecondaryContainer = VioletSoft,
    tertiary = EmeraldSuccess,
    onTertiary = NavyDeep,
    background = NavyDeep,
    onBackground = DarkOnSurface,
    surface = NavySurface,
    onSurface = DarkOnSurface,
    surfaceVariant = NavyCard,
    onSurfaceVariant = DarkOnSurfaceMuted,
    outline = NavyBorder,
    outlineVariant = Color(0xFF1F2B4D),
    error = RoseError,
    onError = Color.White,
    errorContainer = Color(0xFF450A0A),
    onErrorContainer = RoseSoft
)

private val LisanLightColorScheme = lightColorScheme(
    primary = CyanDeep,
    onPrimary = Color.White,
    primaryContainer = CyanSoft,
    onPrimaryContainer = NavyDeep,
    secondary = VioletPrimary,
    onSecondary = Color.White,
    secondaryContainer = VioletSoft,
    onSecondaryContainer = VioletDeep,
    tertiary = EmeraldSuccess,
    onTertiary = Color.White,
    background = LightBackground,
    onBackground = LightOnSurface,
    surface = LightSurface,
    onSurface = LightOnSurface,
    surfaceVariant = LightSurfaceVariant,
    onSurfaceVariant = LightOnSurfaceMuted,
    outline = LightBorder,
    outlineVariant = Color(0xFFE2E8F0),
    error = RoseError,
    onError = Color.White,
    errorContainer = RoseSoft,
    onErrorContainer = Color(0xFF7F1D1D)
)

@Composable
fun LisanTheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) LisanDarkColorScheme else LisanLightColorScheme

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = LisanTypography,
            shapes = LisanShapes,
            content = content
        )
    }
}
