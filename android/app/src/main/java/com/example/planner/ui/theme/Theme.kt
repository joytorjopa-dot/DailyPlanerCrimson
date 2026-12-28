package com.example.planner.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val P = ActivePalette

private val PlannerColorScheme = lightColorScheme(
    primary = P.primary,
    onPrimary = P.onPrimary,
    primaryContainer = P.primaryContainer,
    onPrimaryContainer = P.primary,
    secondary = P.accent,
    onSecondary = P.onPrimary,
    secondaryContainer = P.primaryContainer,
    onSecondaryContainer = P.primary,
    tertiary = P.accent,
    background = P.background,
    onBackground = P.textPrimary,
    surface = P.surface,
    onSurface = P.textPrimary,
    surfaceVariant = P.primaryContainer,
    onSurfaceVariant = P.textSecondary,
    surfaceTint = Color.Transparent,
    outline = P.outlineStrong,
    outlineVariant = P.outline,
    error = P.danger,
    surfaceContainerLowest = P.surface,
    surfaceContainerLow = P.surface,
    surfaceContainer = P.surface,
    surfaceContainerHigh = P.surface,
    surfaceContainerHighest = P.primaryContainer
)

@Composable
fun PlannerTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = PlannerColorScheme,
        typography = PlannerTypography,
        content = content
    )
}
