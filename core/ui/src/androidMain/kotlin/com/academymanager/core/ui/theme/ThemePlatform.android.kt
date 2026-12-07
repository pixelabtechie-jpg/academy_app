package com.academymanager.core.ui.theme

import android.app.Activity
import android.content.Context
import android.os.Build
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

actual object ThemeStorage {
    private const val PREFS_NAME = "academy_ui_prefs"
    private const val KEY_DARK_MODE = "dark_mode"
    private var appContext: Context? = null

    fun init(context: Context) {
        appContext = context.applicationContext
    }

    actual fun loadDarkMode(): Boolean {
        val ctx = appContext ?: return false
        return ctx.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getBoolean(KEY_DARK_MODE, false)
    }

    actual fun saveDarkMode(dark: Boolean) {
        val ctx = appContext ?: return
        ctx.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putBoolean(KEY_DARK_MODE, dark)
            .apply()
    }
}

@Composable
actual fun PlatformSystemBarSync(
    darkTheme: Boolean,
    backgroundColor: Color,
    primaryColor: Color
) {
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window ?: return@SideEffect
            @Suppress("DEPRECATION")
            window.statusBarColor = (if (darkTheme) backgroundColor else primaryColor).toArgb()
            window.decorView.setBackgroundColor(backgroundColor.toArgb())
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !darkTheme
        }
    }
}

actual fun supportsBlurEffect(): Boolean = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
