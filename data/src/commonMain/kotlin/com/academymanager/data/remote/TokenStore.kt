package com.academymanager.data.remote

expect class TokenStore {
    fun getAccessToken(): String?
    fun saveSession(accessToken: String, userId: String, role: String, academyId: String)
    fun getUserId(): String?
    fun getRole(): String?
    fun getAcademyId(): String?
    fun saveRefreshCookie(cookie: String)
    fun getRefreshCookie(): String?
    fun clear()
}

expect fun defaultApiBaseUrl(): String
