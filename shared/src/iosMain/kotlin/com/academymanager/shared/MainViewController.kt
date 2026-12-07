package com.academymanager.shared

import androidx.compose.ui.window.ComposeUIViewController
import com.academymanager.core.ui.theme.ThemeController
import com.academymanager.shared.di.initKoin
import platform.UIKit.UIViewController

fun initIosApp() {
    ThemeController.init()
    initKoin()
}

fun MainViewController(): UIViewController = ComposeUIViewController {
    AppRoot()
}
