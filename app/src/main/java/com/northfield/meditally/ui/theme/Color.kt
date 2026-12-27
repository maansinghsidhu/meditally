package com.northfield.meditally.ui.theme

import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color

// Light Mode — Swiss Clinical Ledger Paper (>= 4.5:1 WCAG AA verified)
val LightBackground = Color(0xFFF4F9F9)
val LightSurface = Color(0xFFF4F9F9)
val LightSurfaceLowest = Color(0xFFFFFFFF)
val LightSurfaceLow = Color(0xFFEAF2F2)
val LightSurfaceContainer = Color(0xFFE1ECEC)
val LightSurfaceHigh = Color(0xFFD6E4E4)
val LightOnSurface = Color(0xFF0F1B1D)
val LightOnSurfaceVariant = Color(0xFF384D50)

val LightPrimary = Color(0xFF0F766E)
val LightOnPrimary = Color(0xFFFFFFFF)
val LightPrimaryContainer = Color(0xFFCCFBF1)
val LightOnPrimaryContainer = Color(0xFF0B4F4A)

val LightSecondary = Color(0xFFC2410C)
val LightOnSecondary = Color(0xFFFFFFFF)
val LightSecondaryContainer = Color(0xFFFFEDD5)
val LightOnSecondaryContainer = Color(0xFF7C2D12)

val LightTertiary = Color(0xFF1D4ED8)
val LightOnTertiary = Color(0xFFFFFFFF)
val LightTertiaryContainer = Color(0xFFDBEAFE)
val LightOnTertiaryContainer = Color(0xFF1E3A8A)

val LightError = Color(0xFFB91C1C)
val LightOnError = Color(0xFFFFFFFF)
val LightErrorContainer = Color(0xFFFEE2E2)
val LightOnErrorContainer = Color(0xFF7F1D1D)

val LightOutline = Color(0xFF647A7D)
val LightOutlineVariant = Color(0xFFC4D5D6)

// Dark Mode — Night-Shift Audit Slate (>= 4.5:1 WCAG AA verified)
val DarkBackground = Color(0xFF0D1518)
val DarkSurface = Color(0xFF0D1518)
val DarkSurfaceLowest = Color(0xFF080E10)
val DarkSurfaceLow = Color(0xFF142024)
val DarkSurfaceContainer = Color(0xFF1A282D)
val DarkSurfaceHigh = Color(0xFF223238)
val DarkOnSurface = Color(0xFFE8F1F2)
val DarkOnSurfaceVariant = Color(0xFFA8C0C3)

val DarkPrimary = Color(0xFF2DD4BF)
val DarkOnPrimary = Color(0xFF042F2E)
val DarkPrimaryContainer = Color(0xFF115E59)
val DarkOnPrimaryContainer = Color(0xFFCCFBF1)

val DarkSecondary = Color(0xFFFB923C)
val DarkOnSecondary = Color(0xFF3B1202)
val DarkSecondaryContainer = Color(0xFF7C2D12)
val DarkOnSecondaryContainer = Color(0xFFFFEDD5)

val DarkTertiary = Color(0xFF60A5FA)
val DarkOnTertiary = Color(0xFF0A2259)
val DarkTertiaryContainer = Color(0xFF1E3A8A)
val DarkOnTertiaryContainer = Color(0xFFDBEAFE)

val DarkError = Color(0xFFFCA5A5)
val DarkOnError = Color(0xFF450A0A)
val DarkErrorContainer = Color(0xFF7F1D1D)
val DarkOnErrorContainer = Color(0xFFFEE2E2)

val DarkOutline = Color(0xFF526B6E)
val DarkOutlineVariant = Color(0xFF2A3E42)

val MediTallyLightColorScheme = lightColorScheme(
    primary = LightPrimary,
    onPrimary = LightOnPrimary,
    primaryContainer = LightPrimaryContainer,
    onPrimaryContainer = LightOnPrimaryContainer,
    secondary = LightSecondary,
    onSecondary = LightOnSecondary,
    secondaryContainer = LightSecondaryContainer,
    onSecondaryContainer = LightOnSecondaryContainer,
    tertiary = LightTertiary,
    onTertiary = LightOnTertiary,
    tertiaryContainer = LightTertiaryContainer,
    onTertiaryContainer = LightOnTertiaryContainer,
    error = LightError,
    onError = LightOnError,
    errorContainer = LightErrorContainer,
    onErrorContainer = LightOnErrorContainer,
    background = LightBackground,
    onBackground = LightOnSurface,
    surface = LightSurface,
    onSurface = LightOnSurface,
    surfaceVariant = LightSurfaceContainer,
    onSurfaceVariant = LightOnSurfaceVariant,
    surfaceContainerLowest = LightSurfaceLowest,
    surfaceContainerLow = LightSurfaceLow,
    surfaceContainer = LightSurfaceContainer,
    surfaceContainerHigh = LightSurfaceHigh,
    outline = LightOutline,
    outlineVariant = LightOutlineVariant,
)

val MediTallyDarkColorScheme = darkColorScheme(
    primary = DarkPrimary,
    onPrimary = DarkOnPrimary,
    primaryContainer = DarkPrimaryContainer,
    onPrimaryContainer = DarkOnPrimaryContainer,
    secondary = DarkSecondary,
    onSecondary = DarkOnSecondary,
    secondaryContainer = DarkSecondaryContainer,
    onSecondaryContainer = DarkOnSecondaryContainer,
    tertiary = DarkTertiary,
    onTertiary = DarkOnTertiary,
    tertiaryContainer = DarkTertiaryContainer,
    onTertiaryContainer = DarkOnTertiaryContainer,
    error = DarkError,
    onError = DarkOnError,
    errorContainer = DarkErrorContainer,
    onErrorContainer = DarkOnErrorContainer,
    background = DarkBackground,
    onBackground = DarkOnSurface,
    surface = DarkSurface,
    onSurface = DarkOnSurface,
    surfaceVariant = DarkSurfaceContainer,
    onSurfaceVariant = DarkOnSurfaceVariant,
    surfaceContainerLowest = DarkSurfaceLowest,
    surfaceContainerLow = DarkSurfaceLow,
    surfaceContainer = DarkSurfaceContainer,
    surfaceContainerHigh = DarkSurfaceHigh,
    outline = DarkOutline,
    outlineVariant = DarkOutlineVariant,
)
