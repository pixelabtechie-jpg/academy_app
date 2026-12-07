package com.academymanager.core.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

@Composable
expect fun PlatformSystemBarSync(
    darkTheme: Boolean,
    backgroundColor: Color,
    primaryColor: Color
)

expect fun supportsBlurEffect(): Boolean

private val LightColorScheme = lightColorScheme(
    primary = AcademyBlue,
    onPrimary = AcademyOnPrimary,
    primaryContainer = AcademyBlueLight,
    onPrimaryContainer = AcademyBlueDark,
    secondary = AcademyGreen,
    onSecondary = AcademyOnPrimary,
    secondaryContainer = AcademyGreenDark,
    onSecondaryContainer = AcademyOnPrimary,
    tertiary = AcademyOrange,
    onTertiary = AcademyOnPrimary,
    error = AcademyRed,
    onError = AcademyOnPrimary,
    background = AcademySurface,
    onBackground = AcademyOnSurface,
    surface = AcademySurface,
    onSurface = AcademyOnSurface,
    outline = AcademyOutline
)

private val DarkColorScheme = darkColorScheme(
    primary = AcademyBlueDarkTheme,
    onPrimary = AcademyBlueDark,
    primaryContainer = AcademyBlueContainerDark,
    onPrimaryContainer = AcademyOnBlueContainerDark,
    secondary = AcademyGreenDarkTheme,
    onSecondary = AcademyGreenContainerDark,
    secondaryContainer = AcademyGreenContainerDark,
    onSecondaryContainer = AcademyGreenDarkTheme,
    tertiary = AcademyOrangeDarkTheme,
    onTertiary = AcademyOnSurface,
    error = AcademyRedDarkTheme,
    onError = AcademyOnSurface,
    background = AcademyBackgroundDark,
    onBackground = AcademyOnSurfaceDark,
    surface = AcademySurfaceDark,
    onSurface = AcademyOnSurfaceDark,
    surfaceVariant = AcademySurfaceVariantDark,
    onSurfaceVariant = AcademyOnSurfaceVariantDark,
    surfaceContainerLowest = AcademyBackgroundDark,
    surfaceContainerLow = AcademySurfaceContainerLowDark,
    surfaceContainer = AcademySurfaceContainerDark,
    surfaceContainerHigh = AcademySurfaceContainerHighDark,
    surfaceContainerHighest = AcademySurfaceContainerHighestDark,
    outline = AcademyOutlineDark,
    outlineVariant = AcademyOutlineVariantDark
)

@Composable
fun AcademyTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    PlatformSystemBarSync(
        darkTheme = darkTheme,
        backgroundColor = colorScheme.background,
        primaryColor = colorScheme.primary
    )

    MaterialTheme(
        colorScheme = colorScheme,
        typography = AcademyTypography,
        content = content
    )
}
