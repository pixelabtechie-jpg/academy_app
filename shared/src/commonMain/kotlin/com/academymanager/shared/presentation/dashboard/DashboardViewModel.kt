package com.academymanager.shared.presentation.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.academymanager.core.common.toFormattedDate
import com.academymanager.domain.model.AppNotification
import com.academymanager.domain.model.Batch
import com.academymanager.domain.model.Coach
import com.academymanager.domain.model.FeeInvoice
import com.academymanager.domain.model.FeeStatus
import com.academymanager.domain.model.UserProfile
import com.academymanager.domain.model.UserRole
import com.academymanager.domain.repository.AuthRepository
import com.academymanager.domain.repository.BatchRepository
import com.academymanager.domain.repository.CoachRepository
import com.academymanager.domain.repository.FeeRepository
import com.academymanager.domain.repository.NotificationRepository
import com.academymanager.domain.repository.OperationsRepository
import com.academymanager.domain.usecase.DashboardStats
import com.academymanager.domain.usecase.GetCurrentUserProfileUseCase
import com.academymanager.domain.usecase.GetDashboardStatsUseCase
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import com.academymanager.core.common.currentTimeMillis
import com.academymanager.core.common.dayOfWeekOfMillis
import com.academymanager.core.common.hourOfMillis

enum class ActivityType {
    PAYMENT,
    OVERDUE,
    NOTIFICATION
}

data class DashboardActivity(
    val id: String,
    val title: String,
    val subtitle: String,
    val timestampMillis: Long,
    val formattedTime: String,
    val type: ActivityType
)

data class DashboardUiState(
    val isLoading: Boolean = true,
    val isRefreshing: Boolean = false,
    val errorMessage: String? = null,
    val userRole: UserRole = UserRole.OWNER,
    val academyId: String = DEFAULT_ACADEMY_ID,
    val greeting: String = computeTimeGreeting(),
    val stats: DashboardStats = DashboardStats(),
    val totalRevenue: Double = 0.0,
    val pendingDuesAmount: Double = 0.0,
    val pendingDuesCount: Int = 0,
    val todayBatches: List<Batch> = emptyList(),
    val recentActivities: List<DashboardActivity> = emptyList(),
    val unreadNotificationCount: Int = 0,
    val coaches: List<Coach> = emptyList(),
    val locations: List<String> = listOf("All"),
    val selectedLocation: String = "All",
    val isCheckedIn: Boolean = false,
    val checkInTime: String? = null,
    val showSetupChecklist: Boolean = true,
    val currentDateFormatted: String = currentTimeMillis().toFormattedDate("EEEE, dd MMMM")
) {
    companion object {
        const val DEFAULT_ACADEMY_ID = "default_academy"

        fun computeTimeGreeting(): String {
            val hour = hourOfMillis(currentTimeMillis())
            return when {
                hour < 12 -> "Good Morning"
                hour < 17 -> "Good Afternoon"
                else -> "Good Evening"
            }
        }
    }
}

class DashboardViewModel constructor(
    private val getDashboardStatsUseCase: GetDashboardStatsUseCase,
    private val getCurrentUserProfileUseCase: GetCurrentUserProfileUseCase,
    private val batchRepository: BatchRepository,
    private val feeRepository: FeeRepository,
    private val notificationRepository: NotificationRepository,
    private val coachRepository: CoachRepository,
    private val authRepository: AuthRepository,
    private val operationsRepository: OperationsRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(DashboardUiState())
    val uiState: StateFlow<DashboardUiState> = _uiState.asStateFlow()

    private var dashboardJob: Job? = null

    init {
        loadDashboard()
    }

    fun selectLocation(location: String) {
        _uiState.update { it.copy(selectedLocation = location) }
    }

    fun toggleCheckIn() {
        val nowTime = currentTimeMillis().toFormattedDate("hh:mm a")
        _uiState.update { current ->
            val nextCheckedIn = !current.isCheckedIn
            current.copy(
                isCheckedIn = nextCheckedIn,
                checkInTime = if (nextCheckedIn) nowTime else null
            )
        }
    }

    fun hideSetupChecklist() {
        _uiState.update { it.copy(showSetupChecklist = false) }
    }

    fun signOut() {
        viewModelScope.launch {
            authRepository.signOut()
        }
    }

    fun refresh() {
        _uiState.value = _uiState.value.copy(
            isRefreshing = true,
            errorMessage = null,
            greeting = DashboardUiState.computeTimeGreeting()
        )
        loadDashboard()
    }

    @OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
    private fun loadDashboard() {
        dashboardJob?.cancel()
        dashboardJob = getCurrentUserProfileUseCase()
            .flatMapLatest { profile ->
                val resolvedProfile = profile ?: UserProfile(
                    uid = "",
                    role = UserRole.OWNER,
                    academyId = DashboardUiState.DEFAULT_ACADEMY_ID
                )
                val academyId = resolvedProfile.academyId.ifBlank {
                    DashboardUiState.DEFAULT_ACADEMY_ID
                }

                val batchesFlow = when (resolvedProfile.role) {
                    UserRole.COACH -> {
                        if (resolvedProfile.uid.isNotBlank()) {
                            batchRepository.getBatchesByCoach(academyId, resolvedProfile.uid)
                        } else {
                            batchRepository.getBatches(academyId)
                        }
                    }
                    else -> batchRepository.getBatches(academyId)
                }

                val feesFlow = when (resolvedProfile.role) {
                    UserRole.PARENT -> {
                        val studentId = resolvedProfile.studentId
                        if (!studentId.isNullOrBlank()) {
                            feeRepository.getFeeInvoicesByStudent(academyId, studentId)
                        } else {
                            feeRepository.getFeeInvoices(academyId)
                        }
                    }
                    else -> feeRepository.getFeeInvoices(academyId)
                }

                val locationsFlow = flow {
                    val items = operationsRepository.getCollectionItems(academyId, "locations").getOrDefault(emptyList())
                    emit(items.mapNotNull { (it["name"] as? String)?.trim()?.takeIf(String::isNotBlank) }.distinct())
                }

                val coreFlow = combine(
                    getDashboardStatsUseCase(academyId),
                    batchesFlow,
                    feesFlow,
                    notificationRepository.getNotifications(academyId),
                    coachRepository.getCoaches(academyId).catch { emit(emptyList()) }
                ) { stats, batches, invoices, notifications, coaches ->
                    buildUiState(
                        profile = resolvedProfile.copy(academyId = academyId),
                        stats = stats,
                        batches = batches,
                        invoices = invoices,
                        notifications = notifications,
                        coaches = coaches
                    )
                }

                combine(coreFlow, locationsFlow) { state, branchNames ->
                    val resolvedLocations = branchNames.ifEmpty {
                        state.locations.filter { it != "All" }
                    }
                    state.copy(locations = listOf("All") + resolvedLocations)
                }
            }
            .onEach { newState ->
                _uiState.value = newState
            }
            .catch { throwable ->
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    errorMessage = throwable.localizedMessage ?: "Failed to load dashboard data."
                )
            }
            .launchIn(viewModelScope)
    }

    private fun buildUiState(
        profile: UserProfile,
        stats: DashboardStats,
        batches: List<Batch>,
        invoices: List<FeeInvoice>,
        notifications: List<AppNotification>,
        coaches: List<Coach>
    ): DashboardUiState {
        val paidInvoices = invoices.filter { it.status == FeeStatus.PAID }
        val pendingInvoices = invoices.filter {
            it.status == FeeStatus.PENDING || it.status == FeeStatus.OVERDUE
        }

        val totalRevenue = paidInvoices.sumOf { it.amount }
        val pendingDuesAmount = pendingInvoices.sumOf { it.amount }
        val todayBatches = filterTodayBatches(batches)
        val activities = buildRecentActivities(notifications, invoices)
        val derivedLocations = listOf("All") + batches.map { it.courtId }.filter { it.isNotBlank() }.distinct()

        return _uiState.value.copy(
            isLoading = false,
            isRefreshing = false,
            errorMessage = null,
            userRole = profile.role,
            academyId = profile.academyId,
            greeting = DashboardUiState.computeTimeGreeting(),
            stats = stats.copy(
                todayBatchCount = todayBatches.size
            ),
            totalRevenue = totalRevenue,
            pendingDuesAmount = pendingDuesAmount,
            pendingDuesCount = pendingInvoices.size,
            todayBatches = todayBatches,
            recentActivities = activities,
            unreadNotificationCount = notifications.size,
            coaches = coaches,
            locations = derivedLocations
        )
    }

    private fun filterTodayBatches(batches: List<Batch>): List<Batch> {
        if (batches.isEmpty()) return emptyList()
        val todayName = currentDayOfWeekName()
        val matchingToday = batches.filter { batch ->
            batch.schedule.days.isEmpty() ||
                batch.schedule.days.any { it.name.equals(todayName, ignoreCase = true) }
        }
        return matchingToday.ifEmpty { batches }
    }

    private fun currentDayOfWeekName(): String =
        dayOfWeekOfMillis(currentTimeMillis()).name

    private fun buildRecentActivities(
        notifications: List<AppNotification>,
        invoices: List<FeeInvoice>
    ): List<DashboardActivity> {
        val notificationActivities = notifications.map { notif ->
            val millis = notif.timestamp
            DashboardActivity(
                id = "notif_${notif.id}",
                title = notif.title.ifBlank { "Announcement" },
                subtitle = notif.body,
                timestampMillis = millis,
                formattedTime = notif.timestamp.toFormattedDate("dd MMM, hh:mm a"),
                type = ActivityType.NOTIFICATION
            )
        }

        val feeActivities = invoices
            .filter { it.status == FeeStatus.PAID || it.status == FeeStatus.OVERDUE }
            .map { invoice ->
                val activeTimestamp = invoice.paidAt ?: invoice.dueDate
                val millis = activeTimestamp
                val isPaid = invoice.status == FeeStatus.PAID
                DashboardActivity(
                    id = "fee_${invoice.id}",
                    title = if (isPaid) "Fee Payment Received" else "Overdue Fee Reminder",
                    subtitle = "₹${invoice.amount.toInt()} • Student ${invoice.studentId.take(8)}",
                    timestampMillis = millis,
                    formattedTime = activeTimestamp.toFormattedDate("dd MMM, hh:mm a"),
                    type = if (isPaid) ActivityType.PAYMENT else ActivityType.OVERDUE
                )
            }

        return (notificationActivities + feeActivities)
            .sortedByDescending { it.timestampMillis }
            .take(10)
    }
}
