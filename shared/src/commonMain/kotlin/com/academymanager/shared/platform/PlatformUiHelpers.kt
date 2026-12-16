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

data class RazorpayCheckoutRequest(
    val keyId: String,
    val orderId: String,
    val amountInPaise: Long,
    val currency: String = "INR",
    val name: String = "Academy Manager",
    val description: String = "",
    val prefillName: String = "",
    val prefillEmail: String = "",
    val prefillContact: String = ""
)

interface PlatformRazorpayLauncher {
    fun startCheckout(
        request: RazorpayCheckoutRequest,
        onSuccess: (paymentId: String, orderId: String, signature: String) -> Unit,
        onFailure: (code: Int, description: String, cancelled: Boolean) -> Unit
    )
}

@Composable
expect fun rememberPlatformRazorpayLauncher(): PlatformRazorpayLauncher

@Composable
expect fun AcademyAvatarImage(
    url: String,
    contentDescription: String?,
    modifier: Modifier = Modifier
)
