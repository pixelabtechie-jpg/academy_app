package com.academymanager.shared.platform

import android.Manifest
import android.annotation.SuppressLint
import android.app.Activity
import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Color as AndroidColor
import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.media.MediaMetadataRetriever
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.os.Looper
import android.provider.MediaStore
import android.provider.OpenableColumns
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import coil.compose.AsyncImage
import com.academymanager.data.remote.defaultApiBaseUrl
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
    val resolvedUrl = remember(url) {
        val trimmed = url.trim()
        when {
            trimmed.startsWith("/") -> defaultApiBaseUrl().trimEnd('/') + trimmed
            trimmed.startsWith("http://localhost:") -> trimmed.replaceFirst("http://localhost:", "http://127.0.0.1:")
            else -> trimmed
        }
    }
    AsyncImage(
        model = resolvedUrl,
        contentDescription = contentDescription,
        contentScale = ContentScale.Crop,
        modifier = modifier
    )
}

@Composable
actual fun rememberPlatformMediaPicker(
    onPicked: (List<PickedMediaFile>) -> Unit,
    onError: (String) -> Unit
): PlatformMediaPicker {
    val context = LocalContext.current
    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickMultipleVisualMedia(10)
    ) { uris ->
        if (uris.isEmpty()) return@rememberLauncherForActivityResult
        val resolver = context.contentResolver
        val results = mutableListOf<PickedMediaFile>()
        val errors = mutableListOf<String>()
        for (uri in uris) {
            val mimeType = resolver.getType(uri) ?: "image/jpeg"
            val isVideo = mimeType.startsWith("video/")
            var durationSec: Int? = null
            if (isVideo) {
                val retriever = MediaMetadataRetriever()
                val durationMs = try {
                    retriever.setDataSource(context, uri)
                    retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)?.toLongOrNull() ?: 0L
                } catch (_: Exception) {
                    0L
                } finally {
                    runCatching { retriever.release() }
                }
                if (durationMs <= 0L) {
                    errors += "Could not read video duration"
                    continue
                }
                if (durationMs >= 60_000L) {
                    errors += "Video must be less than 1 minute (${durationMs / 1000}s selected)"
                    continue
                }
                durationSec = (durationMs / 1000L).toInt().coerceAtLeast(1)
            }

            val bytes = runCatching {
                resolver.openInputStream(uri)?.use { it.readBytes() }
            }.getOrNull()
            if (bytes == null || bytes.isEmpty()) {
                errors += "Could not read selected file"
                continue
            }
            if (bytes.size > 8 * 1024 * 1024) {
                errors += "File exceeds 8 MB limit"
                continue
            }

            var displayName: String? = null
            runCatching {
                resolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { cursor ->
                    if (cursor.moveToFirst()) {
                        val idx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                        if (idx >= 0) displayName = cursor.getString(idx)
                    }
                }
            }
            val fallbackExt = when {
                mimeType.contains("png") -> "png"
                mimeType.contains("webp") -> "webp"
                mimeType.contains("mp4") -> "mp4"
                isVideo -> "mp4"
                else -> "jpg"
            }
            val fileName = displayName?.takeIf { it.isNotBlank() }
                ?: "update_${System.currentTimeMillis()}.$fallbackExt"

            results += PickedMediaFile(
                bytes = bytes,
                fileName = fileName,
                mimeType = mimeType,
                isVideo = isVideo,
                durationSeconds = durationSec,
                previewUri = uri.toString()
            )
        }
        if (errors.isNotEmpty()) {
            onError(errors.first())
        }
        if (results.isNotEmpty()) {
            onPicked(results)
        }
    }

    return remember(launcher) {
        object : PlatformMediaPicker {
            override fun pickImageOrVideo() {
                launcher.launch(
                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageAndVideo)
                )
            }
        }
    }
}

private fun buildPdfBytes(title: String, textContent: String): ByteArray {
    val pdf = PdfDocument()
    val pageWidth = 595
    val pageHeight = 842
    val margin = 36f
    val lineHeight = 16f
    val lines = textContent.lines()

    val titlePaint = Paint().apply {
        color = AndroidColor.rgb(30, 64, 175)
        textSize = 15f
        isFakeBoldText = true
    }
    val bodyPaint = Paint().apply {
        color = AndroidColor.rgb(15, 23, 42)
        textSize = 10.5f
    }

    var pageNumber = 1
    var pageInfo = PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNumber).create()
    var page = pdf.startPage(pageInfo)
    var canvas = page.canvas
    var y = margin + 16f

    canvas.drawText(title, margin, y, titlePaint)
    y += 24f

    lines.forEach { raw ->
        if (y > pageHeight - margin) {
            pdf.finishPage(page)
            pageNumber++
            pageInfo = PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNumber).create()
            page = pdf.startPage(pageInfo)
            canvas = page.canvas
            y = margin + 16f
        }
        val clipped = if (raw.length > 92) raw.take(89) + "..." else raw
        canvas.drawText(clipped, margin, y, bodyPaint)
        y += lineHeight
    }
    pdf.finishPage(page)

    val out = java.io.ByteArrayOutputStream()
    pdf.writeTo(out)
    pdf.close()
    return out.toByteArray()
}

@Composable
actual fun rememberPlatformFileExporter(): PlatformFileExporter {
    val context = LocalContext.current
    return remember(context) {
        object : PlatformFileExporter {
            override fun exportAndShare(
                fileName: String,
                mimeType: String,
                content: String,
                onResult: (ok: Boolean, message: String) -> Unit
            ) {
                runCatching {
                    val bytes = if (mimeType == "application/pdf") {
                        buildPdfBytes(fileName.substringBeforeLast("."), content)
                    } else {
                        content.toByteArray(Charsets.UTF_8)
                    }

                    val savedUri: Uri? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                        val values = ContentValues().apply {
                            put(MediaStore.MediaColumns.DISPLAY_NAME, fileName)
                            put(MediaStore.MediaColumns.MIME_TYPE, mimeType)
                            put(MediaStore.MediaColumns.RELATIVE_PATH, "${Environment.DIRECTORY_DOWNLOADS}/AcademyManager")
                        }
                        val resolver = context.contentResolver
                        val uri = resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values)
                        if (uri != null) {
                            resolver.openOutputStream(uri)?.use { it.write(bytes) }
                        }
                        uri
                    } else {
                        val dir = java.io.File(
                            context.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS),
                            "AcademyManager"
                        ).apply { mkdirs() }
                        val file = java.io.File(dir, fileName)
                        file.writeBytes(bytes)
                        Uri.fromFile(file)
                    }

                    val shareIntent = Intent(Intent.ACTION_SEND).apply {
                        type = if (savedUri != null) mimeType else "text/plain"
                        if (savedUri != null) {
                            putExtra(Intent.EXTRA_STREAM, savedUri)
                            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                        } else {
                            putExtra(Intent.EXTRA_TEXT, content)
                        }
                        putExtra(Intent.EXTRA_SUBJECT, fileName)
                    }
                    context.startActivity(Intent.createChooser(shareIntent, "Export $fileName"))
                }.onSuccess {
                    onResult(true, "Saved $fileName to Downloads/AcademyManager")
                }.onFailure { err ->
                    onResult(false, err.message ?: "Export failed")
                }
            }
        }
    }
}
