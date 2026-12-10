package com.academymanager.data.remote

import platform.Foundation.NSUserDefaults

actual class TokenStore {
    private val defaults = NSUserDefaults.standardUserDefaults

    actual fun getAccessToken(): String? = defaults.stringForKey("academy_access_token")

    actual fun saveSession(accessToken: String, userId: String, role: String, academyId: String) {
        defaults.setObject(accessToken, forKey = "academy_access_token")
        defaults.setObject(userId, forKey = "academy_user_id")
        defaults.setObject(role, forKey = "academy_role")
        defaults.setObject(academyId, forKey = "academy_id")
    }

    actual fun getUserId(): String? = defaults.stringForKey("academy_user_id")

    actual fun getRole(): String? = defaults.stringForKey("academy_role")

    actual fun getAcademyId(): String? = defaults.stringForKey("academy_id")

    actual fun saveRefreshCookie(cookie: String) {
        defaults.setObject(cookie, forKey = "academy_refresh_cookie")
    }

    actual fun getRefreshCookie(): String? = defaults.stringForKey("academy_refresh_cookie")

    actual fun clear() {
        defaults.removeObjectForKey("academy_access_token")
        defaults.removeObjectForKey("academy_user_id")
        defaults.removeObjectForKey("academy_role")
        defaults.removeObjectForKey("academy_id")
        defaults.removeObjectForKey("academy_refresh_cookie")
    }
}

actual fun defaultApiBaseUrl(): String = "http://localhost:8083"
