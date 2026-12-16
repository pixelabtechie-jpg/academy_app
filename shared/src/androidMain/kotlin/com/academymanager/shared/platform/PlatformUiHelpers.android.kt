package com.academymanager.shared.platform

import android.Manifest
import android.annotation.SuppressLint
import android.app.Activity
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.net.Uri
import android.os.Build
import android.os.Looper
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import coil.compose.AsyncImage
import com.razorpay.Checkout
import org.json.JSONObject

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
actual fun rememberPlatformLocationFetcher(): PlatformLocationFetcher {
    val context = LocalContext.current
    val pendingCallbacks = remember {
        mutableListOf<Pair<(Double, Double) -> Unit, (String) -> Unit>>()
    }

    @SuppressLint("MissingPermission")
    fun resolveCurrentLocation(
        onSuccess: (Double, Double) -> Unit,
        onError: (String) -> Unit
    ) {
        val locationManager = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager
        if (locationManager == null) {
            onError("Location service is unavailable")
            return
        }

        val gpsEnabled = runCatching { locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER) }.getOrDefault(false)
        val networkEnabled = runCatching { locationManager.isProviderEnabled(LocationManager.NETWORK_PROVIDER) }.getOrDefault(false)
        if (!gpsEnabled && !networkEnabled) {
            onError("Please turn on device location (GPS)")
            return
        }

        val lastKnown = listOf(
            LocationManager.GPS_PROVIDER,
            LocationManager.NETWORK_PROVIDER,
            LocationManager.PASSIVE_PROVIDER
        ).mapNotNull { provider ->
            runCatching { locationManager.getLastKnownLocation(provider) }.getOrNull()
        }.maxByOrNull { it.time }

        val preferredProvider = if (gpsEnabled) LocationManager.GPS_PROVIDER else LocationManager.NETWORK_PROVIDER

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            try {
                locationManager.getCurrentLocation(
                    preferredProvider,
                    null,
                    ContextCompat.getMainExecutor(context)
                ) { location ->
                    val resolved = location ?: lastKnown
                    if (resolved != null) {
                        onSuccess(resolved.latitude, resolved.longitude)
                    } else {
                        onError("Unable to determine current location")
                    }
                }
            } catch (e: SecurityException) {
                onError("Location permission denied")
            }
        } else {
            if (lastKnown != null) {
                onSuccess(lastKnown.latitude, lastKnown.longitude)
                return
            }
            try {
                val listener = object : LocationListener {
                    override fun onLocationChanged(location: Location) {
                        locationManager.removeUpdates(this)
                        onSuccess(location.latitude, location.longitude)
                    }
                }
                @Suppress("DEPRECATION")
                locationManager.requestSingleUpdate(preferredProvider, listener, Looper.getMainLooper())
            } catch (e: SecurityException) {
                onError("Location permission denied")
            } catch (e: Exception) {
                onError(e.message ?: "Unable to fetch current location")
            }
        }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val granted = permissions[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            permissions[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        val callbacks = pendingCallbacks.toList()
        pendingCallbacks.clear()
        callbacks.forEach { (onSuccess, onError) ->
            if (granted) {
                resolveCurrentLocation(onSuccess, onError)
            } else {
                onError("Location permission is required to use current location")
            }
        }
    }

    return remember(context, permissionLauncher) {
        object : PlatformLocationFetcher {
            override fun fetchCurrentLocation(
                onSuccess: (latitude: Double, longitude: Double) -> Unit,
                onError: (String) -> Unit
            ) {
                val fineGranted = ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.ACCESS_FINE_LOCATION
                ) == PackageManager.PERMISSION_GRANTED
                val coarseGranted = ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                ) == PackageManager.PERMISSION_GRANTED

                if (fineGranted || coarseGranted) {
                    resolveCurrentLocation(onSuccess, onError)
                } else {
                    pendingCallbacks.add(onSuccess to onError)
                    permissionLauncher.launch(
                        arrayOf(
                            Manifest.permission.ACCESS_FINE_LOCATION,
                            Manifest.permission.ACCESS_COARSE_LOCATION
                        )
                    )
                }
            }
        }
    }
}

object RazorpayCallbackBridge {
    private var activeOrderId: String = ""
    private var onSuccessCallback: ((String, String, String) -> Unit)? = null
    private var onFailureCallback: ((Int, String, Boolean) -> Unit)? = null

    fun register(
        orderId: String,
        onSuccess: (String, String, String) -> Unit,
        onFailure: (Int, String, Boolean) -> Unit
    ) {
        activeOrderId = orderId
        onSuccessCallback = onSuccess
        onFailureCallback = onFailure
    }

    fun dispatchSuccess(paymentId: String?, orderId: String?, signature: String?) {
        val cb = onSuccessCallback
        val fallbackOrderId = activeOrderId
        clear()
        cb?.invoke(
            paymentId.orEmpty(),
            orderId?.takeIf { it.isNotBlank() } ?: fallbackOrderId,
            signature.orEmpty()
        )
    }

    fun dispatchFailure(code: Int, description: String?) {
        val cb = onFailureCallback
        clear()
        val cancelled = code == Checkout.PAYMENT_CANCELED
        cb?.invoke(
            code,
            description?.takeIf { it.isNotBlank() }
                ?: if (cancelled) "Payment cancelled" else "Payment failed",
            cancelled
        )
    }

    private fun clear() {
        activeOrderId = ""
        onSuccessCallback = null
        onFailureCallback = null
    }
}

@Composable
actual fun rememberPlatformRazorpayLauncher(): PlatformRazorpayLauncher {
    val context = LocalContext.current
    return remember(context) {
        object : PlatformRazorpayLauncher {
            override fun startCheckout(
                request: RazorpayCheckoutRequest,
                onSuccess: (paymentId: String, orderId: String, signature: String) -> Unit,
                onFailure: (code: Int, description: String, cancelled: Boolean) -> Unit
            ) {
                val activity = context as? Activity
                if (activity == null) {
                    onFailure(-1, "Unable to open Razorpay checkout from this context", false)
                    return
                }
                RazorpayCallbackBridge.register(request.orderId, onSuccess, onFailure)
                try {
                    val checkout = Checkout()
                    checkout.setKeyID(request.keyId)
                    val options = JSONObject().apply {
                        put("name", request.name.ifBlank { "Academy Manager" })
                        if (request.description.isNotBlank()) put("description", request.description)
                        put("order_id", request.orderId)
                        put("currency", request.currency.ifBlank { "INR" })
                        put("amount", request.amountInPaise)
                        val prefill = JSONObject().apply {
                            if (request.prefillName.isNotBlank()) put("name", request.prefillName)
                            if (request.prefillEmail.isNotBlank()) put("email", request.prefillEmail)
                            if (request.prefillContact.isNotBlank()) put("contact", request.prefillContact)
                        }
                        if (prefill.length() > 0) put("prefill", prefill)
                    }
                    checkout.open(activity, options)
                } catch (e: Exception) {
                    RazorpayCallbackBridge.dispatchFailure(-1, e.message ?: "Failed to launch Razorpay checkout")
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
