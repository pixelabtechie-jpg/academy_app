package com.academymanager.data.repository

import android.app.Activity
import com.academymanager.data.remote.FirebaseDataSource
import com.academymanager.domain.model.UserProfile
import com.academymanager.domain.model.UserRole
import com.academymanager.domain.repository.AuthRepository
import com.academymanager.domain.repository.OtpEvent
import com.google.firebase.FirebaseException
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.PhoneAuthCredential
import com.google.firebase.auth.PhoneAuthOptions
import com.google.firebase.auth.PhoneAuthProvider
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AuthRepositoryImpl @Inject constructor(
    private val firebaseDataSource: FirebaseDataSource,
    private val auth: FirebaseAuth,
    private val firestore: FirebaseFirestore
) : AuthRepository {

    private var resendToken: PhoneAuthProvider.ForceResendingToken? = null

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

    override suspend fun signInWithEmailAndPassword(
        email: String,
        password: String
    ): Result<UserProfile?> {
        return try {
            val result = auth.signInWithEmailAndPassword(email, password).await()
            val uid = result.user?.uid ?: return Result.success(null)
            val profile = getUserProfile(uid).getOrNull()
            Result.success(profile)
        } catch (e: Exception) {
            Result.failure(e)
        }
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
        return Result.success(phoneNumber)
    }

    override fun sendPhoneOtp(
        phoneNumber: String,
        activityRef: Any,
        isResend: Boolean
    ): Flow<OtpEvent> = callbackFlow {
        val activity = activityRef as? Activity
        if (activity == null) {
            trySend(OtpEvent.Error("Activity reference is required for phone verification."))
            close()
            return@callbackFlow
        }

        val callbacks = object : PhoneAuthProvider.OnVerificationStateChangedCallbacks() {
            override fun onVerificationCompleted(credential: PhoneAuthCredential) {
                CoroutineScope(Dispatchers.IO).launch {
                    try {
                        val result = firebaseDataSource.signInWithCredential(credential)
                        val uid = result.user?.uid
                        if (uid != null) {
                            val profile = getUserProfile(uid).getOrNull()
                                ?: UserProfile(uid = uid, role = UserRole.PARENT, academyId = "")
                            trySend(OtpEvent.AutoVerified(profile))
                        } else {
                            trySend(OtpEvent.AutoVerified(UserProfile(uid = "", role = UserRole.PARENT, academyId = "")))
                        }
                    } catch (e: Exception) {
                        trySend(
                            OtpEvent.Error(
                                e.localizedMessage ?: "Auto-verification failed. Enter OTP manually."
                            )
                        )
                    }
                }
            }

            override fun onVerificationFailed(e: FirebaseException) {
                trySend(
                    OtpEvent.Error(
                        e.localizedMessage ?: "Failed to send OTP. Please try again."
                    )
                )
            }

            override fun onCodeSent(
                verificationId: String,
                token: PhoneAuthProvider.ForceResendingToken
            ) {
                resendToken = token
                trySend(OtpEvent.CodeSent(verificationId))
            }
        }

        val optionsBuilder = PhoneAuthOptions.newBuilder(auth)
            .setPhoneNumber(phoneNumber)
            .setTimeout(60L, TimeUnit.SECONDS)
            .setActivity(activity)
            .setCallbacks(callbacks)

        if (isResend) {
            resendToken?.let { optionsBuilder.setForceResendingToken(it) }
        }

        PhoneAuthProvider.verifyPhoneNumber(optionsBuilder.build())
        awaitClose()
    }

    override suspend fun submitAcademyEnquiry(enquiry: Map<String, Any>): Result<Unit> {
        return try {
            firestore.collection("enquiries").add(enquiry).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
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
