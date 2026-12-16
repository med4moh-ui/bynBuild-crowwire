package com.crowwire.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.platform.LocalLayoutDirection

private val CrowColors = darkColorScheme(
    primary = CrowWireColors.Cyan400,
    onPrimary = CrowWireColors.Navy950,
    primaryContainer = CrowWireColors.Cyan600,
    secondary = CrowWireColors.Emerald500,
    background = CrowWireColors.Navy900,
    onBackground = CrowWireColors.TextPrimary,
    surface = CrowWireColors.Navy850,
    onSurface = CrowWireColors.TextPrimary,
    surfaceVariant = CrowWireColors.Navy800,
    onSurfaceVariant = CrowWireColors.TextSecondary,
    outline = CrowWireColors.Navy700,
    error = CrowWireColors.Red500
)

@Composable
fun CrowWireTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        MaterialTheme(colorScheme = CrowColors, typography = CrowTypography, content = content)
    }
}
