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
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import com.academymanager.core.common.currentTimeMillis
import com.academymanager.core.common.dayOfWeekOfMillis
import com.academymanager.core.common.hourOfMillis
import kotlinx.coroutines.flow.Flow
import com.academymanager.core.common.isoToLocalLabel
import com.academymanager.shared.util.child
import com.academymanager.shared.util.rows
import com.academymanager.shared.util.text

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

data class AcademyUpdatePreview(
    val title: String,
    val dateLabel: String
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
    val latestUpdates: List<AcademyUpdatePreview> = emptyList(),
    /** Lists that failed to load, so zeros on the dashboard aren't mistaken for real figures. */
    val unavailable: List<String> = emptyList(),
    /** Coaches only: today's geofenced check-in as recorded by the backend. */
    val isCheckedIn: Boolean = false,
    val checkInTime: String? = null,
    val showSetupChecklist: Boolean = true,
    val currentDateFormatted: String = currentTimeMillis().toFormattedDate("EEEE, dd MMMM"),
    val permissions: Map<String, Set<String>> = emptyMap(),
    val permissionsLoaded: Boolean = false
) {
    fun hasPermission(resource: String, action: String = "VIEW"): Boolean {
        if (permissionsLoaded) {
            val actions = permissions[resource.uppercase()] ?: return false
            return action.uppercase() in actions
        }
        return when (userRole) {
            UserRole.OWNER -> true
            UserRole.COACH -> resource.uppercase() in setOf("BATCHES", "STUDENTS", "ATTENDANCE", "NOTIFICATIONS") && action.uppercase() == "VIEW"
            else -> false
        }
    }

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

    fun hideSetupChecklist() {
        _uiState.update { it.copy(showSetupChecklist = false) }
    }

    fun signOut(onSignedOut: () -> Unit) {
        viewModelScope.launch {
            authRepository.signOut()
            onSignedOut()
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

                val permissionsFlow = flow {
                    val items = operationsRepository.getCollectionItems(academyId, "auth/me/permissions")
                        .getOrNull()
                    if (items == null) {
                        emit(false to emptyMap<String, Set<String>>())
                    } else {
                        val map = linkedMapOf<String, MutableSet<String>>()
                        items.forEach { item ->
                            val allowed = (item["allowed"] as? Boolean) ?: false
                            if (allowed) {
                                val res = item.text("resource").uppercase()
                                val act = item.text("action").uppercase()
                                if (res.isNotBlank() && act.isNotBlank()) {
                                    map.getOrPut(res) { linkedSetOf() }.add(act)
                                }
                            }
                        }
                        emit(true to map.mapValues { it.value.toSet() })
                    }
                }

                permissionsFlow.flatMapLatest { (permsLoaded, permsMap) ->
                    fun canView(resource: String): Boolean =
                        !permsLoaded || (permsMap[resource.uppercase()]?.contains("VIEW") == true)

                    val batchesFlow = when {
                        !canView("BATCHES") -> flowOf(emptyList())
                        resolvedProfile.role == UserRole.COACH -> {
                            if (resolvedProfile.uid.isNotBlank()) {
                                batchRepository.getBatchesByCoach(academyId, resolvedProfile.uid)
                            } else {
                                batchRepository.getBatches(academyId)
                            }
                        }
                        else -> batchRepository.getBatches(academyId)
                    }

                    val feesFlow = if (canView("FEES")) {
                        feeRepository.getFeeInvoices(academyId)
                    } else {
                        flowOf(emptyList())
                    }

                    val notificationsFlow = if (canView("NOTIFICATIONS")) {
                        notificationRepository.getNotifications(academyId)
                    } else {
                        flowOf(emptyList())
                    }

                    val coachesFlow = if (canView("COACHES")) {
                        coachRepository.getCoaches(academyId)
                    } else {
                        flowOf(emptyList())
                    }

                    // One list failing (for example, a manager without fee access) must not take down the rest.
                    val failures = linkedMapOf<String, String>()
                    var attemptedCount = 0
                    fun <T> Flow<List<T>>.orEmptyOnFailure(label: String, enabled: Boolean): Flow<List<T>> {
                        if (!enabled) return this
                        attemptedCount++
                        return catch { e ->
                            val msg = e.message ?: "Failed to load $label."
                            val isPermissionGap = msg.contains("Missing permission", ignoreCase = true) ||
                                msg.contains("FORBIDDEN", ignoreCase = true) ||
                                msg.contains("403")
                            if (!isPermissionGap) {
                                failures[label] = msg
                            }
                            emit(emptyList())
                        }
                    }

                    val summaryFlow = flow {
                        emit(operationsRepository.getPath("/api/v1/dashboard/summary").getOrNull())
                    }

                    val locationsFlow = flow {
                        val items = if (canView("LOCATIONS") || canView("SUB_ACADEMIES")) {
                            operationsRepository.getCollectionItems(academyId, "locations").getOrDefault(emptyList())
                        } else {
                            emptyList()
                        }
                        emit(items.mapNotNull { (it["name"] as? String)?.trim()?.takeIf(String::isNotBlank) }.distinct())
                    }

                    val coreFlow = combine(
                        getDashboardStatsUseCase(academyId),
                        batchesFlow.orEmptyOnFailure("batches", canView("BATCHES")),
                        feesFlow.orEmptyOnFailure("fees", canView("FEES")),
                        notificationsFlow.orEmptyOnFailure("notifications", canView("NOTIFICATIONS")),
                        coachesFlow.orEmptyOnFailure("coaches", canView("COACHES"))
                    ) { stats, batches, invoices, notifications, coaches ->
                        // Everything attempted failed: that's a connection or sign-in problem, not a permission gap.
                        if (attemptedCount > 0 && failures.size == attemptedCount) {
                            error(failures.values.first())
                        }
                        buildUiState(
                            profile = resolvedProfile.copy(academyId = academyId),
                            stats = stats,
                            batches = batches,
                            invoices = invoices,
                            notifications = notifications,
                            coaches = coaches
                        )
                    }

                    val updatesFlow = flow {
                        val items = operationsRepository.getCollectionItems(academyId, "updates").getOrDefault(emptyList())
                        emit(
                            items.sortedByDescending { it.text("createdAt") }.take(3).map {
                                AcademyUpdatePreview(it.text("title"), isoToLocalLabel(it.text("createdAt"), "dd/MM/yyyy"))
                            }
                        )
                    }

                    val checkInFlow = flow {
                        val checkInAt = if (resolvedProfile.role == UserRole.COACH) {
                            operationsRepository.getPath("/api/v1/coach-attendance/context").getOrNull()
                                .child("todayRecord").text("checkInAt")
                        } else {
                            ""
                        }
                        emit(isoToLocalLabel(checkInAt, "hh:mm a").ifBlank { null })
                    }

                    combine(coreFlow, locationsFlow, updatesFlow, checkInFlow, summaryFlow) { state, branchNames, updates, checkedInAt, summaryMap ->
                        val summaryBranches = (summaryMap?.get("branchNames") as? List<*>)
                            ?.mapNotNull { (it as? String)?.trim()?.takeIf(String::isNotBlank) }
                            .orEmpty()
                        val resolvedLocations = branchNames.ifEmpty {
                            summaryBranches.ifEmpty { state.locations.filter { it != "All" } }
                        }
                        val summaryActivities = if (state.recentActivities.isEmpty() && summaryMap != null) {
                            summaryMap.rows("recentActivities").take(5).mapIndexed { idx, act ->
                                DashboardActivity(
                                    id = act.text("id").ifBlank { "act_$idx" },
                                    title = act.text("eventType").replace('_', ' ').lowercase()
                                        .replaceFirstChar { it.uppercase() }.ifBlank { "Activity" },
                                    subtitle = act.text("description"),
                                    timestampMillis = 0L,
                                    formattedTime = isoToLocalLabel(act.text("createdAt"), "dd MMM, hh:mm a"),
                                    type = ActivityType.NOTIFICATION
                                )
                            }
                        } else {
                            state.recentActivities
                        }
                        state.copy(
                            locations = listOf("All") + resolvedLocations,
                            latestUpdates = updates,
                            recentActivities = summaryActivities,
                            isCheckedIn = checkedInAt != null,
                            checkInTime = checkedInAt,
                            unavailable = failures.keys.toList(),
                            permissions = permsMap,
                            permissionsLoaded = permsLoaded
                        )
                    }
                }
            }
            .onEach { newState ->
                _uiState.value = newState
            }
            .catch { throwable ->
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    isRefreshing = false,
                    errorMessage = throwable.message ?: "Failed to load dashboard data."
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
                    subtitle = "₹${invoice.amount.toInt()} · ${invoice.title}",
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
