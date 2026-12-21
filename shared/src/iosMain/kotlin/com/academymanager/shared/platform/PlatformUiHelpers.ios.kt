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
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.useContents
import platform.CoreLocation.CLLocationManager
import platform.CoreLocation.kCLAuthorizationStatusAuthorizedAlways
import platform.CoreLocation.kCLAuthorizationStatusAuthorizedWhenInUse
import platform.CoreLocation.kCLAuthorizationStatusNotDetermined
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

@OptIn(ExperimentalForeignApi::class)
@Composable
actual fun rememberPlatformLocationFetcher(): PlatformLocationFetcher = remember {
    object : PlatformLocationFetcher {
        private val manager = CLLocationManager()

        override fun fetchCurrentLocation(
            onSuccess: (latitude: Double, longitude: Double) -> Unit,
            onError: (String) -> Unit
        ) {
            when (CLLocationManager.authorizationStatus()) {
                kCLAuthorizationStatusNotDetermined -> {
                    manager.requestWhenInUseAuthorization()
                    onError("Please allow location access and tap Use Current Location again")
                }
                kCLAuthorizationStatusAuthorizedWhenInUse,
                kCLAuthorizationStatusAuthorizedAlways -> {
                    val loc = manager.location
                    if (loc != null) {
                        loc.coordinate.useContents {
                            onSuccess(latitude, longitude)
                        }
                    } else {
                        manager.startUpdatingLocation()
                        onError("Fetching GPS fix, please tap again")
                    }
                }
                else -> onError("Location permission denied")
            }
        }
    }
}

@Composable
actual fun rememberPlatformRazorpayLauncher(): PlatformRazorpayLauncher = remember {
    object : PlatformRazorpayLauncher {
        override fun startCheckout(
            request: RazorpayCheckoutRequest,
            onSuccess: (paymentId: String, orderId: String, signature: String) -> Unit,
            onFailure: (code: Int, description: String, cancelled: Boolean) -> Unit
        ) {
            onFailure(-1, "Razorpay iOS checkout is not configured yet", false)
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

@Composable
actual fun rememberPlatformMediaPicker(
    onPicked: (List<PickedMediaFile>) -> Unit,
    onError: (String) -> Unit
): PlatformMediaPicker = remember {
    object : PlatformMediaPicker {
        override fun pickImageOrVideo() {
            onError("Media picker is not configured on iOS yet")
        }
    }
}

@Composable
actual fun rememberPlatformFileExporter(): PlatformFileExporter = remember {
    object : PlatformFileExporter {
        override fun exportAndShare(
            fileName: String,
            mimeType: String,
            content: String,
            onResult: (ok: Boolean, message: String) -> Unit
        ) {
            onResult(false, "File export is currently supported on Android")
        }
    }
}
