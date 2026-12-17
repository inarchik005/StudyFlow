package com.example.studyflow.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf

val LocalDarkTheme = staticCompositionLocalOf { false }

private val LightColorScheme = lightColorScheme(
    primary = Accent,
    onPrimary = White,
    primaryContainer = AccentSoft,
    onPrimaryContainer = AccentDeep,
    secondary = InkMuted,
    onSecondary = White,
    secondaryContainer = Sand,
    onSecondaryContainer = Ink,
    tertiary = Gold,
    onTertiary = Ink,
    background = Paper,
    onBackground = Ink,
    surface = Paper,
    onSurface = Ink,
    surfaceVariant = Sand,
    onSurfaceVariant = InkMuted,
    surfaceContainerLowest = CardWhite,
    surfaceContainerLow = CardWhite,
    surfaceContainer = CardWhite,
    surfaceContainerHigh = PaperHigh,
    surfaceContainerHighest = Sand,
    outline = Outline,
    outlineVariant = Line,
    error = Terracotta,
    onError = White,
    errorContainer = TerracottaSoft,
    onErrorContainer = TerracottaDeep
)

private val DarkColorScheme = darkColorScheme(
    primary = AccentDark,
    onPrimary = AccentDarkOn,
    primaryContainer = AccentDarkContainer,
    onPrimaryContainer = AccentDarkOnContainer,
    secondary = NightSecondary,
    onSecondary = Night,
    secondaryContainer = NightSecondaryContainer,
    onSecondaryContainer = NightText,
    tertiary = GoldDark,
    onTertiary = Night,
    background = Night,
    onBackground = NightText,
    surface = Night,
    onSurface = NightText,
    surfaceVariant = NightHighest,
    onSurfaceVariant = NightMuted,
    surfaceContainerLowest = NightCard,
    surfaceContainerLow = NightCard,
    surfaceContainer = NightCard,
    surfaceContainerHigh = NightHigh,
    surfaceContainerHighest = NightHighest,
    outline = NightOutline,
    outlineVariant = NightLine,
    error = NightError,
    onError = Night,
    errorContainer = NightErrorContainer,
    onErrorContainer = NightOnErrorContainer
)

@Composable
fun StudyFlowTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    CompositionLocalProvider(LocalDarkTheme provides darkTheme) {
        MaterialTheme(
            colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme,
            typography = Typography,
            shapes = Shapes,
            content = content
        )
    }
}
