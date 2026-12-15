package com.academymanager.data.remote

import android.content.Context
import android.os.Build
import com.academymanager.data.BuildConfig

actual class TokenStore(context: Context) {
    private val prefs = context.applicationContext.getSharedPreferences("academy_auth_prefs", Context.MODE_PRIVATE)

    actual fun getAccessToken(): String? = prefs.getString("access_token", null)

    actual fun saveSession(accessToken: String, userId: String, role: String, academyId: String) {
        prefs.edit()
            .putString("access_token", accessToken)
            .putString("user_id", userId)
            .putString("role", role)
            .putString("academy_id", academyId)
            .apply()
    }

    actual fun getUserId(): String? = prefs.getString("user_id", null)

    actual fun getRole(): String? = prefs.getString("role", null)

    actual fun getAcademyId(): String? = prefs.getString("academy_id", null)

    actual fun saveRefreshCookie(cookie: String) {
        prefs.edit().putString("refresh_cookie", cookie).apply()
    }

    actual fun getRefreshCookie(): String? = prefs.getString("refresh_cookie", null)

    actual fun clear() {
        prefs.edit().clear().apply()
    }
}

actual fun defaultApiBaseUrl(): String {
    val isEmulator = Build.FINGERPRINT.startsWith("generic") ||
        Build.FINGERPRINT.startsWith("unknown") ||
        Build.MODEL.contains("google_sdk") ||
        Build.MODEL.contains("Emulator") ||
        Build.MODEL.contains("Android SDK built for x86") ||
        Build.MODEL.contains("sdk_gphone") ||
        Build.PRODUCT.contains("sdk_gphone") ||
        Build.HARDWARE.contains("goldfish") ||
        Build.HARDWARE.contains("ranchu") ||
        Build.MANUFACTURER.contains("Genymotion") ||
        (Build.BRAND.startsWith("generic") && Build.DEVICE.startsWith("generic")) ||
        Build.PRODUCT == "google_sdk"
    return if (isEmulator) "http://10.0.2.2:8083" else BuildConfig.API_BASE_URL
}
