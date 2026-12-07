package com.academymanager.app.core.ui.theme

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

/**
 * App-wide light/dark mode switch.
 *
 * Backed by Compose snapshot state so every composable that reads a theme-aware color
 * (MaterialTheme or [com.academymanager.app.core.ui.components.GlassPalette]) recomposes
 * when the mode flips. The choice is persisted in SharedPreferences and restored on launch.
 */
object ThemeController {
    private const val PREFS_NAME = "academy_ui_prefs"
    private const val KEY_DARK_MODE = "dark_mode"

    var isDarkMode by mutableStateOf(false)
        private set

    /** Restore the saved mode. Call before setContent to avoid a light-mode flash. */
    fun init(context: Context) {
        isDarkMode = prefs(context).getBoolean(KEY_DARK_MODE, false)
    }

    fun setDarkMode(context: Context, dark: Boolean) {
        if (isDarkMode == dark) return
        isDarkMode = dark
        prefs(context).edit().putBoolean(KEY_DARK_MODE, dark).apply()
    }

    private fun prefs(context: Context) =
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
}
