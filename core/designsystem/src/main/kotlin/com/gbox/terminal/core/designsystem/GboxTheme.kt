package com.gbox.terminal.core.designsystem

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

object GboxColors {
    val AmoledBlack = Color(0xFF000000)
    val SurfaceDark = Color(0xFF0A0A10)
    val SurfaceElevated = Color(0xFF141122)
    val NeonPurple = Color(0xFFA855F7)
    val NeonMagenta = Color(0xFFD946EF)
    val NeonGlow = Color(0xFFC084FC)
    val TerminalGreen = Color(0xFF22C55E)
    val ErrorRed = Color(0xFFEF4444)
    val TextPrimary = Color(0xFFF5F3FF)
    val TextSecondary = Color(0xFFA1A1AA)
    val BorderDim = Color(0xFF271F3A)
}

private val GboxDarkScheme = darkColorScheme(
    primary = GboxColors.NeonPurple,
    secondary = GboxColors.NeonMagenta,
    tertiary = GboxColors.NeonGlow,
    background = GboxColors.AmoledBlack,
    surface = GboxColors.SurfaceDark,
    surfaceVariant = GboxColors.SurfaceElevated,
    onPrimary = GboxColors.AmoledBlack,
    onBackground = GboxColors.TextPrimary,
    onSurface = GboxColors.TextPrimary,
    onSurfaceVariant = GboxColors.TextSecondary,
    error = GboxColors.ErrorRed
)

@Composable
fun GboxTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = GboxDarkScheme,
        content = content
    )
}
