package com.academymanager.domain.repository

import com.academymanager.domain.model.UserProfile
import kotlinx.coroutines.flow.Flow

sealed interface OtpEvent {
    data class CodeSent(val verificationId: String) : OtpEvent
    data class AutoVerified(val profile: UserProfile) : OtpEvent
    data class Error(val message: String) : OtpEvent
}

interface AuthRepository {
    fun getCurrentUser(): Flow<UserProfile?>
    suspend fun signInWithEmailAndPassword(email: String, password: String): Result<UserProfile?>
    suspend fun signInWithPhoneCredential(verificationId: String, otp: String): Result<UserProfile>
    suspend fun sendOtp(phoneNumber: String): Result<String>
    fun sendPhoneOtp(phoneNumber: String, activityRef: Any, isResend: Boolean = false): Flow<OtpEvent>
    suspend fun submitAcademyEnquiry(enquiry: Map<String, Any>): Result<Unit>
    suspend fun signOut()
    suspend fun getUserProfile(uid: String): Result<UserProfile>
    suspend fun saveUserProfile(profile: UserProfile): Result<Unit>
    fun isLoggedIn(): Boolean
    fun getCurrentUid(): String?
}
