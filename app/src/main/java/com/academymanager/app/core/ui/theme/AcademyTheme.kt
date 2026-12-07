package com.academymanager.app.core.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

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
    primaryContainer = AcademyBlue,
    onPrimaryContainer = AcademyBlueLight,
    secondary = AcademyGreenDarkTheme,
    onSecondary = AcademyGreenDark,
    secondaryContainer = AcademyGreenDark,
    onSecondaryContainer = AcademyGreenDarkTheme,
    tertiary = AcademyOrange,
    onTertiary = AcademyOnPrimary,
    error = AcademyRed,
    onError = AcademyOnPrimary,
    background = AcademySurfaceDark,
    onBackground = AcademyOnSurfaceDark,
    surface = AcademySurfaceDark,
    onSurface = AcademyOnSurfaceDark
)

@Composable
fun AcademyTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val view = LocalView.current

    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = colorScheme.primary.toArgb()
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !darkTheme
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = AcademyTypography,
        content = content
    )
}
