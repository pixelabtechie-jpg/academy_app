package com.academymanager.shared.presentation.auth


import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.academymanager.domain.model.UserProfile
import com.academymanager.domain.model.UserRole
import com.academymanager.domain.repository.AuthRepository
import com.academymanager.domain.repository.OtpEvent
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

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

class AuthViewModel constructor(
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<AuthUiState>(AuthUiState.PhoneEntry)
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    private val _selectedTab = MutableStateFlow(LoginRoleTab.COACH_OWNER)
    val selectedTab: StateFlow<LoginRoleTab> = _selectedTab.asStateFlow()

    private val _enquiryState = MutableStateFlow<EnquiryUiState>(EnquiryUiState.Idle)
    val enquiryState: StateFlow<EnquiryUiState> = _enquiryState.asStateFlow()

    private var currentVerificationId: String? = null
    private var lastPhoneNumber: String = ""
    private var otpJob: Job? = null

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
            LoginRoleTab.STUDENT -> UserRole.STUDENT
            LoginRoleTab.PARENT -> UserRole.PARENT
        }

        // Dev/demo login for Student & Parent tabs only
        if (tab != LoginRoleTab.COACH_OWNER &&
            (trimmedPass == DEV_BYPASS_PIN || (tab == LoginRoleTab.PARENT && trimmedPass == trimmedId))
        ) {
            _uiState.value = AuthUiState.Success(targetRole)
            return
        }

        _uiState.value = AuthUiState.SigningIn
        viewModelScope.launch {
            authRepository.signInWithEmailAndPassword(trimmedId, trimmedPass).fold(
                onSuccess = { profile ->
                    _uiState.value = AuthUiState.Success(
                        if (profile != null && profile.academyId.isNotBlank()) profile.role else targetRole
                    )
                },
                onFailure = { e ->
                    _uiState.value = AuthUiState.Error(
                        e.message ?: "Login failed. Check your credentials or use OTP."
                    )
                }
            )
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
            // Backend EnquiryRequest has fullName, phone, email, sport (single), source and notes;
            // the rest of the form goes into notes.
            val notes = listOfNotNull(
                "Academy: ${academyName.trim()}",
                city.trim().takeIf { it.isNotEmpty() }?.let { "City: $it" },
                sports.takeIf { it.size > 1 }?.let { "Sports: ${it.joinToString()}" },
                studentCountTier.takeIf { it.isNotBlank() }?.let { "Students: $it" },
                referralSource.takeIf { it.isNotBlank() }?.let { "Heard via: $it" },
                message.trim().takeIf { it.isNotEmpty() }
            ).joinToString("\n")
            val payload = buildMap<String, Any> {
                put("fullName", fullName.trim())
                put("phone", phone.trim())
                if (email.isNotBlank()) put("email", email.trim())
                sports.firstOrNull()?.let { put("sport", it) }
                put("source", "Get Started")
                put("status", "NEW")
                put("notes", notes)
            }
            _enquiryState.value = authRepository.submitAcademyEnquiry(payload).fold(
                onSuccess = { EnquiryUiState.Submitted },
                onFailure = { e -> EnquiryUiState.Error(e.message ?: "Failed to send enquiry") }
            )
        }
    }

    fun resetEnquiryState() {
        _enquiryState.value = EnquiryUiState.Idle
    }

    fun sendOtp(phone: String, activityRef: Any, isResend: Boolean = false) {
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

        otpJob?.cancel()
        otpJob = viewModelScope.launch {
            authRepository.sendPhoneOtp(formattedPhone, activityRef, isResend).collect { event ->
                when (event) {
                    is OtpEvent.CodeSent -> {
                        currentVerificationId = event.verificationId
                        _uiState.value = AuthUiState.OtpSent(event.verificationId)
                    }
                    is OtpEvent.AutoVerified -> {
                        _uiState.value = if (event.profile.academyId.isNotBlank()) {
                            AuthUiState.Success(event.profile.role)
                        } else {
                            AuthUiState.RoleSelection
                        }
                    }
                    is OtpEvent.Error -> {
                        _uiState.value = AuthUiState.Error(event.message)
                    }
                }
            }
        }
    }

    fun resendOtp(activityRef: Any) {
        if (lastPhoneNumber.isBlank()) {
            _uiState.value = AuthUiState.Error("Phone number is missing. Please go back and enter it.")
            return
        }
        sendOtp(lastPhoneNumber, activityRef, isResend = true)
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
                        error.message ?: "Invalid OTP. Please try again."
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
                            error.message ?: "Failed to save role. Please try again."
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

    companion object {
        const val DEV_BYPASS_PIN = "123456"
        private const val DEFAULT_ACADEMY_ID = "default_academy"
    }
}
