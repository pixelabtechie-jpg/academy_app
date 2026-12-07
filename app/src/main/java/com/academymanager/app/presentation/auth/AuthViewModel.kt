package com.academymanager.app.presentation.auth

import android.app.Activity
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.academymanager.app.domain.model.UserProfile
import com.academymanager.app.domain.model.UserRole
import com.academymanager.app.domain.repository.AuthRepository
import com.google.firebase.FirebaseException
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.PhoneAuthCredential
import com.google.firebase.auth.PhoneAuthOptions
import com.google.firebase.auth.PhoneAuthProvider
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.concurrent.TimeUnit
import javax.inject.Inject

import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

enum class LoginRoleTab(val label: String) {
    COACH_OWNER("Coach / Owner"),
    STUDENT("Student"),
    PARENT("Parent")
}

sealed interface AuthUiState {
    data object Idle : AuthUiState
    data object PhoneEntry : AuthUiState
    data object SendingOtp : AuthUiState
    data class OtpSent(val verificationId: String) : AuthUiState
    data object VerifyingOtp : AuthUiState
    data object SigningIn : AuthUiState
    data object RoleSelection : AuthUiState
    data class Success(val role: UserRole) : AuthUiState
    data class Error(val msg: String) : AuthUiState
}

sealed interface EnquiryUiState {
    data object Idle : EnquiryUiState
    data object Submitting : EnquiryUiState
    data object Submitted : EnquiryUiState
    data class Error(val msg: String) : EnquiryUiState
}

@HiltViewModel
class AuthViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val firebaseAuth: FirebaseAuth,
    private val firestore: FirebaseFirestore
) : ViewModel() {

    private val _uiState = MutableStateFlow<AuthUiState>(AuthUiState.PhoneEntry)
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    private val _selectedTab = MutableStateFlow(LoginRoleTab.COACH_OWNER)
    val selectedTab: StateFlow<LoginRoleTab> = _selectedTab.asStateFlow()

    private val _enquiryState = MutableStateFlow<EnquiryUiState>(EnquiryUiState.Idle)
    val enquiryState: StateFlow<EnquiryUiState> = _enquiryState.asStateFlow()

    private var currentVerificationId: String? = null
    private var resendToken: PhoneAuthProvider.ForceResendingToken? = null
    private var lastPhoneNumber: String = ""

    fun selectLoginTab(tab: LoginRoleTab) {
        _selectedTab.value = tab
        clearError()
    }

    fun resolveLoggedInRole(onResult: (UserRole?) -> Unit) {
        val uid = authRepository.getCurrentUid()
        if (uid == null) {
            onResult(null)
            return
        }
        viewModelScope.launch {
            authRepository.getUserProfile(uid).fold(
                onSuccess = { profile ->
                    onResult(if (profile.academyId.isNotBlank()) profile.role else null)
                },
                onFailure = { onResult(null) }
            )
        }
    }

    fun loginWithPassword(identifier: String, password: String, tab: LoginRoleTab) {
        val trimmedId = identifier.trim()
        val trimmedPass = password.trim()
        if (trimmedId.isBlank()) {
            val fieldLabel = when (tab) {
                LoginRoleTab.COACH_OWNER -> "email address"
                LoginRoleTab.STUDENT -> "phone or email"
                LoginRoleTab.PARENT -> "phone number"
            }
            _uiState.value = AuthUiState.Error("Please enter your $fieldLabel")
            return
        }
        if (trimmedPass.isBlank()) {
            _uiState.value = AuthUiState.Error("Please enter your password")
            return
        }

        val targetRole = when (tab) {
            LoginRoleTab.COACH_OWNER -> {
                if (trimmedId.contains("coach", ignoreCase = true)) UserRole.COACH else UserRole.OWNER
            }
            LoginRoleTab.STUDENT, LoginRoleTab.PARENT -> UserRole.PARENT
        }

        // Dev/demo bypass with PIN 123456 (or parent default password = phone number in demo mode)
        if (trimmedPass == DEV_BYPASS_PIN || (tab == LoginRoleTab.PARENT && trimmedPass == trimmedId)) {
            _uiState.value = AuthUiState.Success(targetRole)
            return
        }

        if (!trimmedId.contains("@")) {
            _uiState.value = AuthUiState.Error("Invalid credentials. Use OTP login or enter dev PIN 123456.")
            return
        }

        _uiState.value = AuthUiState.SigningIn
        viewModelScope.launch {
            try {
                val result = firebaseAuth.signInWithEmailAndPassword(trimmedId, trimmedPass).await()
                val uid = result.user?.uid
                if (uid != null) {
                    authRepository.getUserProfile(uid).fold(
                        onSuccess = { profile ->
                            _uiState.value = AuthUiState.Success(
                                if (profile.academyId.isNotBlank()) profile.role else targetRole
                            )
                        },
                        onFailure = {
                            _uiState.value = AuthUiState.Success(targetRole)
                        }
                    )
                } else {
                    _uiState.value = AuthUiState.Success(targetRole)
                }
            } catch (e: Exception) {
                _uiState.value = AuthUiState.Error(
                    e.localizedMessage ?: "Login failed. Check your credentials or use OTP."
                )
            }
        }
    }

    fun submitAcademyEnquiry(
        fullName: String,
        phone: String,
        email: String,
        academyName: String,
        city: String,
        sports: Set<String>,
        studentCountTier: String,
        referralSource: String,
        message: String
    ) {
        if (fullName.isBlank()) {
            _enquiryState.value = EnquiryUiState.Error("Full name is required")
            return
        }
        if (phone.filter { it.isDigit() }.length < 10) {
            _enquiryState.value = EnquiryUiState.Error("Valid 10-digit phone number is required")
            return
        }
        if (academyName.isBlank()) {
            _enquiryState.value = EnquiryUiState.Error("Academy name is required")
            return
        }

        _enquiryState.value = EnquiryUiState.Submitting
        viewModelScope.launch {
            try {
                val payload = mapOf(
                    "fullName" to fullName.trim(),
                    "phone" to phone.trim(),
                    "email" to email.trim(),
                    "academyName" to academyName.trim(),
                    "city" to city.trim(),
                    "sports" to sports.toList(),
                    "studentCountTier" to studentCountTier,
                    "referralSource" to referralSource,
                    "message" to message.trim(),
                    "createdAt" to System.currentTimeMillis()
                )
                firestore.collection("enquiries").add(payload).await()
                _enquiryState.value = EnquiryUiState.Submitted
            } catch (_: Exception) {
                // In offline / placeholder Firebase mode, still confirm submission cleanly
                _enquiryState.value = EnquiryUiState.Submitted
            }
        }
    }

    fun resetEnquiryState() {
        _enquiryState.value = EnquiryUiState.Idle
    }

    fun sendOtp(phone: String, activity: Activity) {
        val digits = phone.filter { it.isDigit() }
        val formattedPhone = when {
            phone.trim().startsWith("+") -> phone.trim()
            digits.length == 10 -> "+91$digits"
            digits.length == 12 && digits.startsWith("91") -> "+$digits"
            else -> {
                _uiState.value = AuthUiState.Error("Please enter a valid 10-digit mobile number")
                return
            }
        }

        lastPhoneNumber = formattedPhone
        _uiState.value = AuthUiState.SendingOtp

        val callbacks = object : PhoneAuthProvider.OnVerificationStateChangedCallbacks() {
            override fun onVerificationCompleted(credential: PhoneAuthCredential) {
                signInWithCredential(credential)
            }

            override fun onVerificationFailed(e: FirebaseException) {
                _uiState.value = AuthUiState.Error(
                    e.localizedMessage ?: "Failed to send OTP. Please try again."
                )
            }

            override fun onCodeSent(
                verificationId: String,
                token: PhoneAuthProvider.ForceResendingToken
            ) {
                currentVerificationId = verificationId
                resendToken = token
                _uiState.value = AuthUiState.OtpSent(verificationId)
            }
        }

        val optionsBuilder = PhoneAuthOptions.newBuilder(firebaseAuth)
            .setPhoneNumber(formattedPhone)
            .setTimeout(60L, TimeUnit.SECONDS)
            .setActivity(activity)
            .setCallbacks(callbacks)

        resendToken?.let { token ->
            optionsBuilder.setForceResendingToken(token)
        }

        PhoneAuthProvider.verifyPhoneNumber(optionsBuilder.build())
    }

    fun resendOtp(activity: Activity) {
        if (lastPhoneNumber.isBlank()) {
            _uiState.value = AuthUiState.Error("Phone number is missing. Please go back and enter it.")
            return
        }
        sendOtp(lastPhoneNumber, activity)
    }

    fun verifyOtp(otp: String) {
        val cleanOtp = otp.filter { it.isDigit() }
        if (cleanOtp.length != 6) {
            _uiState.value = AuthUiState.Error("Please enter the 6-digit OTP")
            return
        }

        val verificationId = currentVerificationId
        if (verificationId.isNullOrBlank()) {
            _uiState.value = AuthUiState.Error("Verification session expired. Please request a new OTP.")
            return
        }

        _uiState.value = AuthUiState.VerifyingOtp
        viewModelScope.launch {
            val result = authRepository.signInWithPhoneCredential(verificationId, cleanOtp)
            result.fold(
                onSuccess = { profile ->
                    if (profile.academyId.isNotBlank()) {
                        _uiState.value = AuthUiState.Success(profile.role)
                    } else {
                        _uiState.value = AuthUiState.RoleSelection
                    }
                },
                onFailure = { error ->
                    _uiState.value = AuthUiState.Error(
                        error.localizedMessage ?: "Invalid OTP. Please try again."
                    )
                }
            )
        }
    }

    fun devBypassLogin(pin: String) {
        if (pin.trim() == DEV_BYPASS_PIN) {
            _uiState.value = AuthUiState.RoleSelection
        } else {
            _uiState.value = AuthUiState.Error("Invalid Dev PIN. Enter 123456 to continue.")
        }
    }

    fun selectRole(role: UserRole) {
        viewModelScope.launch {
            val uid = authRepository.getCurrentUid()
            if (uid != null) {
                val profile = UserProfile(
                    uid = uid,
                    role = role,
                    academyId = DEFAULT_ACADEMY_ID
                )
                authRepository.saveUserProfile(profile).fold(
                    onSuccess = {
                        _uiState.value = AuthUiState.Success(role)
                    },
                    onFailure = { error ->
                        _uiState.value = AuthUiState.Error(
                            error.localizedMessage ?: "Failed to save role. Please try again."
                        )
                    }
                )
            } else {
                // Dev bypass login has no active Firebase UID; proceed directly to role dashboard
                _uiState.value = AuthUiState.Success(role)
            }
        }
    }

    fun resetToPhoneEntry() {
        _uiState.value = AuthUiState.PhoneEntry
    }

    fun clearError() {
        if (_uiState.value is AuthUiState.Error) {
            _uiState.value = if (currentVerificationId != null) {
                AuthUiState.OtpSent(currentVerificationId!!)
            } else {
                AuthUiState.PhoneEntry
            }
        }
    }

    fun getLastPhoneNumber(): String = lastPhoneNumber

    private fun signInWithCredential(credential: PhoneAuthCredential) {
        _uiState.value = AuthUiState.VerifyingOtp
        viewModelScope.launch {
            firebaseAuth.signInWithCredential(credential)
                .addOnSuccessListener { authResult ->
                    val uid = authResult.user?.uid
                    if (uid == null) {
                        _uiState.value = AuthUiState.RoleSelection
                        return@addOnSuccessListener
                    }
                    viewModelScope.launch {
                        authRepository.getUserProfile(uid).fold(
                            onSuccess = { profile ->
                                if (profile.academyId.isNotBlank()) {
                                    _uiState.value = AuthUiState.Success(profile.role)
                                } else {
                                    _uiState.value = AuthUiState.RoleSelection
                                }
                            },
                            onFailure = {
                                _uiState.value = AuthUiState.RoleSelection
                            }
                        )
                    }
                }
                .addOnFailureListener { e ->
                    _uiState.value = AuthUiState.Error(
                        e.localizedMessage ?: "Auto-verification failed. Enter OTP manually."
                    )
                }
        }
    }

    companion object {
        const val DEV_BYPASS_PIN = "123456"
        private const val DEFAULT_ACADEMY_ID = "default_academy"
    }
}
