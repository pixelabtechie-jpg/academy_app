package com.academymanager.core.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import platform.Foundation.NSUserDefaults

actual object ThemeStorage {
    private const val KEY_DARK_MODE = "dark_mode"

    actual fun loadDarkMode(): Boolean =
        NSUserDefaults.standardUserDefaults.boolForKey(KEY_DARK_MODE)

    actual fun saveDarkMode(dark: Boolean) {
        NSUserDefaults.standardUserDefaults.setBool(dark, forKey = KEY_DARK_MODE)
    }
}

@Composable
actual fun PlatformSystemBarSync(
    darkTheme: Boolean,
    backgroundColor: Color,
    primaryColor: Color
) {
    // Handled by UIViewController / SwiftUI host on iOS
}

actual fun supportsBlurEffect(): Boolean = true
