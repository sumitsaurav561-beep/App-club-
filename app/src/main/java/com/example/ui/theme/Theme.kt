package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val LightStudioColorScheme = lightColorScheme(
    primary = StudioViolet,
    onPrimary = Color.White,
    primaryContainer = StudioVioletContainer,
    onPrimaryContainer = StudioOnVioletContainer,
    secondary = StudioCoral,
    onSecondary = Color.White,
    secondaryContainer = StudioCoralContainer,
    onSecondaryContainer = StudioOnCoralContainer,
    tertiary = StudioCyan,
    onTertiary = Color.White,
    tertiaryContainer = StudioCyanContainer,
    onTertiaryContainer = StudioOnCyanContainer,
    background = StudioBgLight,
    onBackground = StudioInk,
    surface = StudioSurfaceLight,
    onSurface = StudioInk,
    surfaceVariant = StudioSurfaceVariantLight,
    onSurfaceVariant = StudioInkMuted,
    outline = StudioOutlineLight,
    error = StudioError,
    onError = Color.White,
)

private val DarkStudioColorScheme = darkColorScheme(
    primary = StudioVioletDark,
    onPrimary = Color(0xFF1A0061),
    primaryContainer = StudioVioletContainerDark,
    onPrimaryContainer = Color(0xFFECE6FF),
    secondary = StudioCoralDark,
    onSecondary = Color(0xFF470020),
    secondaryContainer = StudioCoralContainerDark,
    onSecondaryContainer = Color(0xFFFFD8E7),
    tertiary = StudioCyanDark,
    onTertiary = Color(0xFF00363E),
    tertiaryContainer = StudioCyanContainerDark,
    onTertiaryContainer = Color(0xFFC2F7FD),
    background = StudioBgDark,
    onBackground = StudioOnDark,
    surface = StudioSurfaceDark,
    onSurface = StudioOnDark,
    surfaceVariant = StudioSurfaceVariantDark,
    onSurfaceVariant = StudioOnDarkMuted,
    outline = StudioOutlineDark,
    error = Color(0xFFFF6B82),
    onError = Color(0xFF4B0010),
)

private val IconCraftShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(28.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

@Composable
fun IconCraftTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkStudioColorScheme else LightStudioColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = IconCraftTypography,
        shapes = IconCraftShapes,
        content = content
    )
}
