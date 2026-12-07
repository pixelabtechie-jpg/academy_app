package com.academymanager.core.ui.theme

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

expect object ThemeStorage {
    fun loadDarkMode(): Boolean
    fun saveDarkMode(dark: Boolean)
}

/**
 * App-wide light/dark mode switch.
 *
 * Backed by Compose snapshot state so every composable that reads a theme-aware color
 * (MaterialTheme or [com.academymanager.core.ui.components.GlassPalette]) recomposes
 * when the mode flips. The choice is persisted via [ThemeStorage] and restored on launch.
 */
object ThemeController {
    private var _isDarkMode by mutableStateOf(false)
    val isDarkMode: Boolean get() = _isDarkMode

    fun init() {
        _isDarkMode = ThemeStorage.loadDarkMode()
    }

    fun setDarkMode(dark: Boolean) {
        if (_isDarkMode == dark) return
        _isDarkMode = dark
        ThemeStorage.saveDarkMode(dark)
    }
}
