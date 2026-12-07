package com.academymanager.app.data.repository

import com.academymanager.app.data.remote.FirebaseDataSource
import com.academymanager.app.domain.model.UserProfile
import com.academymanager.app.domain.model.UserRole
import com.academymanager.app.domain.repository.AuthRepository
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.PhoneAuthProvider
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AuthRepositoryImpl @Inject constructor(
    private val firebaseDataSource: FirebaseDataSource,
    private val auth: FirebaseAuth
) : AuthRepository {

    override fun getCurrentUser(): Flow<UserProfile?> = callbackFlow {
        val uid = auth.currentUser?.uid
        if (uid == null) {
            trySend(null)
            close()
            return@callbackFlow
        }
        val result = runCatching { firebaseDataSource.getUserProfile(uid) }
        val data = result.getOrNull()
        if (data != null) {
            val profile = UserProfile(
                uid = uid,
                role = UserRole.valueOf(data["role"] as? String ?: "PARENT"),
                academyId = data["academyId"] as? String ?: "",
                studentId = data["studentId"] as? String
            )
            trySend(profile)
        } else {
            trySend(null)
        }
        awaitClose()
    }

    override suspend fun signInWithPhoneCredential(verificationId: String, otp: String): Result<UserProfile> {
        return try {
            val credential = PhoneAuthProvider.getCredential(verificationId, otp)
            val result = firebaseDataSource.signInWithCredential(credential)
            val uid = result.user?.uid ?: return Result.failure(Exception("No user after sign in"))
            val profileData = firebaseDataSource.getUserProfile(uid)
            if (profileData != null) {
                Result.success(
                    UserProfile(
                        uid = uid,
                        role = UserRole.valueOf(profileData["role"] as? String ?: "PARENT"),
                        academyId = profileData["academyId"] as? String ?: "",
                        studentId = profileData["studentId"] as? String
                    )
                )
            } else {
                val newProfile = UserProfile(uid = uid, role = UserRole.PARENT, academyId = "")
                Result.success(newProfile)
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun sendOtp(phoneNumber: String): Result<String> {
        // OTP sending is handled via PhoneAuthProvider callbacks in UI layer
        return Result.success(phoneNumber)
    }

    override suspend fun signOut() {
        firebaseDataSource.signOut()
    }

    override suspend fun getUserProfile(uid: String): Result<UserProfile> {
        return try {
            val data = firebaseDataSource.getUserProfile(uid)
                ?: return Result.failure(Exception("Profile not found"))
            Result.success(
                UserProfile(
                    uid = uid,
                    role = UserRole.valueOf(data["role"] as? String ?: "PARENT"),
                    academyId = data["academyId"] as? String ?: "",
                    studentId = data["studentId"] as? String
                )
            )
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun saveUserProfile(profile: UserProfile): Result<Unit> {
        return try {
            val data = buildMap<String, Any> {
                put("role", profile.role.name)
                put("academyId", profile.academyId)
                profile.studentId?.let { put("studentId", it) }
            }
            firebaseDataSource.saveUserProfile(profile.uid, data)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override fun isLoggedIn(): Boolean = auth.currentUser != null

    override fun getCurrentUid(): String? = auth.currentUser?.uid
}
