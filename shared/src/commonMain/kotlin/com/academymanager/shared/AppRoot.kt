package com.academymanager.shared

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.academymanager.core.ui.theme.AcademyTheme
import com.academymanager.core.ui.theme.ThemeController
import com.academymanager.shared.navigation.AcademyNavHost

@Composable
fun AppRoot() {
    AcademyTheme(darkTheme = ThemeController.isDarkMode) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background
        ) {
            AcademyNavHost()
        }
    }
}
