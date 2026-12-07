package com.academymanager.shared.platform

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import platform.Foundation.NSURL
import platform.UIKit.UIApplication

@Composable
actual fun rememberPlatformActivityRef(): Any? = Unit

@Composable
actual fun rememberPlatformNavigator(): PlatformNavigator = remember {
    object : PlatformNavigator {
        override fun openDialer(phone: String) {
            NSURL.URLWithString("tel:$phone")?.let { UIApplication.sharedApplication.openURL(it) }
        }

        override fun openUrl(url: String) {
            NSURL.URLWithString(url)?.let { UIApplication.sharedApplication.openURL(it) }
        }

        override fun openEmail(email: String) {
            NSURL.URLWithString("mailto:$email")?.let { UIApplication.sharedApplication.openURL(it) }
        }
    }
}

@Composable
actual fun AcademyAvatarImage(
    url: String,
    contentDescription: String?,
    modifier: Modifier
) {
    Box(
        modifier = modifier.background(MaterialTheme.colorScheme.primaryContainer),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = Icons.Default.Person,
            contentDescription = contentDescription,
            tint = MaterialTheme.colorScheme.onPrimaryContainer
        )
    }
}
