package com.example.studyflow.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val LightColorScheme = lightColorScheme(
    primary = Violet,
    onPrimary = White,
    primaryContainer = VioletContainer,
    onPrimaryContainer = VioletDeep,
    secondary = Coral,
    onSecondary = CoralDeep,
    secondaryContainer = CoralContainer,
    onSecondaryContainer = CoralDeep,
    tertiary = Coral,
    onTertiary = CoralDeep,
    background = Lilac,
    onBackground = Ink,
    surface = Lilac,
    onSurface = Ink,
    surfaceVariant = LilacCard,
    onSurfaceVariant = Muted,
    surfaceContainerLowest = White,
    surfaceContainerLow = Lilac,
    surfaceContainer = LilacCard,
    surfaceContainerHigh = LilacHigh,
    surfaceContainerHighest = LilacHigh,
    outline = Outline,
    outlineVariant = OutlineSoft,
    error = ErrorLight
)

private val DarkColorScheme = darkColorScheme(
    primary = VioletLight,
    onPrimary = VioletOnDark,
    primaryContainer = VioletDarkContainer,
    onPrimaryContainer = VioletContainer,
    secondary = CoralLight,
    onSecondary = CoralOnDark,
    secondaryContainer = CoralDarkContainer,
    onSecondaryContainer = CoralContainer,
    tertiary = CoralLight,
    onTertiary = CoralOnDark,
    background = Night,
    onBackground = NightText,
    surface = Night,
    onSurface = NightText,
    surfaceVariant = NightCard,
    onSurfaceVariant = NightMuted,
    surfaceContainerLowest = Night,
    surfaceContainerLow = Night,
    surfaceContainer = NightCard,
    surfaceContainerHigh = NightHigh,
    surfaceContainerHighest = NightHigh,
    outline = NightOutline,
    outlineVariant = NightOutlineSoft,
    error = ErrorDark
)

@Composable
fun StudyFlowTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme,
        typography = Typography,
        shapes = Shapes,
        content = content
    )
}
