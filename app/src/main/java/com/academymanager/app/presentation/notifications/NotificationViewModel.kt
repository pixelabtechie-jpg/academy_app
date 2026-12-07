package com.academymanager.app.presentation.notifications

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.academymanager.app.domain.model.AppNotification
import com.academymanager.app.domain.model.UserRole
import com.academymanager.app.domain.repository.NotificationRepository
import com.academymanager.app.domain.usecase.GetCurrentUserProfileUseCase
import com.google.firebase.Timestamp
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class NotificationUiState(
    val isLoading: Boolean = true,
    val notifications: List<AppNotification> = emptyList(),
    val userRole: UserRole = UserRole.PARENT,
    val academyId: String = "",
    val selectedRoleFilter: String = "ALL",
    val isSending: Boolean = false,
    val error: String? = null,
    val actionMessage: String? = null
) {
    val filteredNotifications: List<AppNotification>
        get() {
            val baseList = if (userRole == UserRole.OWNER) {
                if (selectedRoleFilter == "ALL") {
                    notifications
                } else {
                    notifications.filter {
                        it.targetRole.equals(selectedRoleFilter, ignoreCase = true) ||
                            it.targetRole.equals("ALL", ignoreCase = true) ||
                            it.targetRole.isBlank()
                    }
                }
            } else {
                notifications.filter {
                    it.targetRole.isBlank() ||
                        it.targetRole.equals("ALL", ignoreCase = true) ||
                        it.targetRole.equals(userRole.name, ignoreCase = true)
                }
            }
            return baseList.sortedByDescending { it.timestamp.seconds }
        }
}

@HiltViewModel
class NotificationViewModel @Inject constructor(
    private val notificationRepository: NotificationRepository,
    private val getCurrentUserProfileUseCase: GetCurrentUserProfileUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(NotificationUiState())
    val uiState: StateFlow<NotificationUiState> = _uiState.asStateFlow()

    init {
        observeUserProfile()
    }

    private fun observeUserProfile() {
        viewModelScope.launch {
            getCurrentUserProfileUseCase()
                .catch { e ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            error = e.localizedMessage ?: "Failed to load user profile"
                        )
                    }
                }
                .collect { profile ->
                    if (profile == null || profile.academyId.isBlank()) {
                        _uiState.update {
                            it.copy(
                                isLoading = false,
                                error = if (profile == null) "User not signed in" else null
                            )
                        }
                    } else {
                        _uiState.update {
                            it.copy(
                                userRole = profile.role,
                                academyId = profile.academyId
                            )
                        }
                        loadNotifications(profile.academyId)
                    }
                }
        }
    }

    fun refresh() {
        val academyId = _uiState.value.academyId
        if (academyId.isNotBlank()) {
            loadNotifications(academyId)
        } else {
            observeUserProfile()
        }
    }

    private fun loadNotifications(academyId: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            notificationRepository.getNotifications(academyId)
                .catch { e ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            error = e.localizedMessage ?: "Failed to load notifications"
                        )
                    }
                }
                .collect { list ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            notifications = list.sortedByDescending { notif -> notif.timestamp.seconds },
                            error = null
                        )
                    }
                }
        }
    }

    fun setRoleFilter(role: String) {
        _uiState.update { it.copy(selectedRoleFilter = role) }
    }

    fun sendNotification(
        title: String,
        body: String,
        targetRole: String,
        onSuccess: () -> Unit = {}
    ) {
        val academyId = _uiState.value.academyId
        if (academyId.isBlank()) {
            _uiState.update { it.copy(error = "Academy ID not available") }
            return
        }
        if (title.isBlank() || body.isBlank()) {
            _uiState.update { it.copy(error = "Title and message cannot be empty") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isSending = true, error = null) }
            val notification = AppNotification(
                title = title.trim(),
                body = body.trim(),
                timestamp = Timestamp.now(),
                targetRole = targetRole,
                academyId = academyId
            )
            notificationRepository.sendNotification(notification)
                .onSuccess {
                    _uiState.update {
                        it.copy(
                            isSending = false,
                            actionMessage = "Notification sent"
                        )
                    }
                    onSuccess()
                    loadNotifications(academyId)
                }
                .onFailure { e ->
                    _uiState.update {
                        it.copy(
                            isSending = false,
                            error = e.localizedMessage ?: "Failed to send notification"
                        )
                    }
                }
        }
    }

    fun deleteNotification(notifId: String) {
        val academyId = _uiState.value.academyId
        if (academyId.isBlank() || notifId.isBlank()) return

        viewModelScope.launch {
            notificationRepository.deleteNotification(academyId, notifId)
                .onSuccess {
                    _uiState.update { state ->
                        state.copy(
                            notifications = state.notifications.filterNot { it.id == notifId },
                            actionMessage = "Notification deleted"
                        )
                    }
                }
                .onFailure { e ->
                    _uiState.update {
                        it.copy(error = e.localizedMessage ?: "Failed to delete notification")
                    }
                }
        }
    }

    fun clearError() {
        _uiState.update { it.copy(error = null) }
    }

    fun clearActionMessage() {
        _uiState.update { it.copy(actionMessage = null) }
    }
}
