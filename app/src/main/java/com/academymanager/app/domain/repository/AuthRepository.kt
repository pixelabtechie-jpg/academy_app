package com.academymanager.app.domain.repository

import com.academymanager.app.domain.model.UserProfile
import kotlinx.coroutines.flow.Flow

interface AuthRepository {
    fun getCurrentUser(): Flow<UserProfile?>
    suspend fun signInWithPhoneCredential(verificationId: String, otp: String): Result<UserProfile>
    suspend fun sendOtp(phoneNumber: String): Result<String>
    suspend fun signOut()
    suspend fun getUserProfile(uid: String): Result<UserProfile>
    suspend fun saveUserProfile(profile: UserProfile): Result<Unit>
    fun isLoggedIn(): Boolean
    fun getCurrentUid(): String?
}
