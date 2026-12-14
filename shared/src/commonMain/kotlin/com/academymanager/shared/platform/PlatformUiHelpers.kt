package com.academymanager.shared.platform

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

@Composable
expect fun rememberPlatformActivityRef(): Any?

interface PlatformNavigator {
    fun openDialer(phone: String)
    fun openUrl(url: String)
    fun openEmail(email: String)
}

@Composable
expect fun rememberPlatformNavigator(): PlatformNavigator

interface PlatformLocationFetcher {
    fun fetchCurrentLocation(
        onSuccess: (latitude: Double, longitude: Double) -> Unit,
        onError: (String) -> Unit
    )
}

@Composable
expect fun rememberPlatformLocationFetcher(): PlatformLocationFetcher

@Composable
expect fun AcademyAvatarImage(
    url: String,
    contentDescription: String?,
    modifier: Modifier = Modifier
)
