package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val WinDarkColorScheme = darkColorScheme(
    primary = WinAccentCyan,
    onPrimary = WinCanvasDeep,
    primaryContainer = WinAccentBlue,
    onPrimaryContainer = WinTextPrimary,
    secondary = WinAccentIndigo,
    onSecondary = WinTextPrimary,
    background = WinCanvasDeep,
    onBackground = WinTextPrimary,
    surface = WinSurfaceMicaSolid,
    onSurface = WinTextPrimary,
    surfaceVariant = WinSurfaceElevated,
    onSurfaceVariant = WinTextSecondary,
    outline = WinBorderStrong,
    outlineVariant = WinBorderSubtle,
    error = WinDanger,
    onError = WinCanvasDeep,
)

private val WinShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(12.dp),
    large = RoundedCornerShape(16.dp),
    extraLarge = RoundedCornerShape(22.dp),
)

@Composable
fun Win11DesktopTheme(
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = WinDarkColorScheme,
        typography = WinTypography,
        shapes = WinShapes,
        content = content,
    )
}
