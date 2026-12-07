package com.academymanager.shared.platform

import android.app.Activity
import android.content.Intent
import android.net.Uri
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import coil.compose.AsyncImage

@Composable
actual fun rememberPlatformActivityRef(): Any? {
    val context = LocalContext.current
    return remember(context) { context as? Activity }
}

@Composable
actual fun rememberPlatformNavigator(): PlatformNavigator {
    val context = LocalContext.current
    return remember(context) {
        object : PlatformNavigator {
            override fun openDialer(phone: String) {
                runCatching {
                    context.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:$phone")))
                }
            }

            override fun openUrl(url: String) {
                runCatching {
                    context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
                }
            }

            override fun openEmail(email: String) {
                runCatching {
                    context.startActivity(Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:$email")))
                }
            }
        }
    }
}

@Composable
actual fun AcademyAvatarImage(
    url: String,
    contentDescription: String?,
    modifier: Modifier
) {
    AsyncImage(
        model = url,
        contentDescription = contentDescription,
        contentScale = ContentScale.Crop,
        modifier = modifier
    )
}
