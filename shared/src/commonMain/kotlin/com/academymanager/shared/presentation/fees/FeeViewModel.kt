package com.academymanager.shared.presentation.fees

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.academymanager.domain.model.FeeInvoice
import com.academymanager.domain.model.FeeStatus
import com.academymanager.domain.model.Student
import com.academymanager.domain.model.UserRole
import com.academymanager.domain.repository.FeeRepository
import com.academymanager.domain.repository.OperationsRepository
import com.academymanager.domain.repository.StudentRepository
import com.academymanager.domain.usecase.GetCurrentUserProfileUseCase
import com.academymanager.domain.usecase.RecordFeePaymentUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.launch
import com.academymanager.core.common.currentTimeMillis

enum class PaymentMethod(val label: String, val icon: String, val subtitle: String) {
    UPI("UPI", "📱", "GPay, PhonePe, Paytm or any UPI app"),
    CARD("Card", "💳", "Credit or Debit Card"),
    CASH("Cash", "💵", "Cash collected at academy desk"),
    CHEQUE("Cheque", "🏦", "Bank cheque payment")
}

sealed interface PaymentState {
    data object Idle : PaymentState
    data class Processing(val method: PaymentMethod) : PaymentState
    data class Success(val method: PaymentMethod) : PaymentState
    data class Error(val message: String) : PaymentState
}

sealed interface FeeListUiState {
    data object Loading : FeeListUiState
    data class Success(
        val allInvoices: List<FeeInvoice>,
        val filteredInvoices: List<FeeInvoice>,
        val studentsMap: Map<String, Student>,
        val selectedFilter: FeeStatus? = null,
        val searchQuery: String = "",
        val totalCollected: Double = 0.0,
        val totalPending: Double = 0.0,
        val totalOverdue: Double = 0.0,
        val isOwner: Boolean = true
    ) : FeeListUiState

    data class Error(val message: String) : FeeListUiState
}

sealed interface FeeDetailUiState {
    data object Loading : FeeDetailUiState
    data class Loaded(
        val invoice: FeeInvoice,
        val student: Student?,
        val paymentState: PaymentState = PaymentState.Idle,
        val canPay: Boolean = false
    ) : FeeDetailUiState

    data class Error(val message: String) : FeeDetailUiState
}

class FeeViewModel constructor(
    private val feeRepository: FeeRepository,
    private val studentRepository: StudentRepository,
    private val recordFeePaymentUseCase: RecordFeePaymentUseCase,
    private val getCurrentUserProfileUseCase: GetCurrentUserProfileUseCase,
    private val operationsRepository: OperationsRepository
) : ViewModel() {

    private val _listUiState = MutableStateFlow<FeeListUiState>(FeeListUiState.Loading)
    val listUiState: StateFlow<FeeListUiState> = _listUiState.asStateFlow()

    private val _detailUiState = MutableStateFlow<FeeDetailUiState>(FeeDetailUiState.Loading)
    val detailUiState: StateFlow<FeeDetailUiState> = _detailUiState.asStateFlow()

    private val _selectedFilter = MutableStateFlow<FeeStatus?>(null)
    private val _searchQuery = MutableStateFlow("")
    private val _isRefreshing = MutableStateFlow(false)
    val isRefreshing: StateFlow<Boolean> = _isRefreshing.asStateFlow()

    private val _isSendingReminder = MutableStateFlow(false)
    val isSendingReminder: StateFlow<Boolean> = _isSendingReminder.asStateFlow()

    private var cachedAcademyId: String? = null
    private var cachedRole: UserRole = UserRole.OWNER
    private var cachedStudentId: String? = null
    private var allInvoicesCache: List<FeeInvoice> = emptyList()
    private var studentsMapCache: Map<String, Student> = emptyMap()

    init {
        loadFees()
    }

    fun refresh() {
        _isRefreshing.value = true
        loadFees(isRefresh = true)
    }

    fun loadFees(isRefresh: Boolean = false) {
        viewModelScope.launch {
            if (!isRefresh) {
                _listUiState.value = FeeListUiState.Loading
            }
            try {
                val profile = getCurrentUserProfileUseCase().firstOrNull()
                val resolvedAcademyId = profile?.academyId?.takeIf { it.isNotBlank() } ?: "default_academy"
                val resolvedRole = profile?.role ?: UserRole.OWNER
                val resolvedStudentId = profile?.studentId

                cachedAcademyId = resolvedAcademyId
                cachedRole = resolvedRole
                cachedStudentId = resolvedStudentId

                val invoicesFlow = if (resolvedRole == UserRole.PARENT && !resolvedStudentId.isNullOrBlank()) {
                    feeRepository.getFeeInvoicesByStudent(resolvedAcademyId, resolvedStudentId)
                } else {
                    feeRepository.getFeeInvoices(resolvedAcademyId)
                }

                // Names are a nicety; the fee list must still load without them.
                val studentsFlow = studentRepository.getStudents(resolvedAcademyId).catch { emit(emptyList()) }

                combine(
                    invoicesFlow,
                    studentsFlow,
                    _selectedFilter,
                    _searchQuery
                ) { invoices, students, filter, query ->
                    allInvoicesCache = invoices.sortedByDescending { it.dueDate }
                    studentsMapCache = students.associateBy { it.id }

                    val filtered = applyFilters(allInvoicesCache, studentsMapCache, filter, query)
                    FeeListUiState.Success(
                        allInvoices = allInvoicesCache,
                        filteredInvoices = filtered,
                        studentsMap = studentsMapCache,
                        selectedFilter = filter,
                        searchQuery = query,
                        totalCollected = allInvoicesCache
                            .filter { it.status == FeeStatus.PAID }
                            .sumOf { it.amount },
                        totalPending = allInvoicesCache
                            .filter { it.status == FeeStatus.PENDING }
                            .sumOf { it.amount },
                        totalOverdue = allInvoicesCache
                            .filter { it.status == FeeStatus.OVERDUE }
                            .sumOf { it.amount },
                        isOwner = resolvedRole == UserRole.OWNER
                    )
                }.catch { e ->
                    _isRefreshing.value = false
                    _listUiState.value = FeeListUiState.Error(e.message ?: "Failed to load fee invoices")
                }.collect { state ->
                    _isRefreshing.value = false
                    _listUiState.value = state
                }
            } catch (e: Exception) {
                _isRefreshing.value = false
                _listUiState.value = FeeListUiState.Error(e.message ?: "Failed to load fee invoices")
            }
        }
    }

    fun onFilterSelected(status: FeeStatus?) {
        _selectedFilter.value = status
    }

    fun onSearchQueryChanged(query: String) {
        _searchQuery.value = query
    }

    fun sendWhatsAppFeeReminders(
        studentIds: List<String>,
        onResult: (String) -> Unit,
        onFallbackOpenWhatsApp: (() -> Unit)? = null
    ) {
        val distinctIds = studentIds.filter { it.isNotBlank() }.distinct()
        if (distinctIds.isEmpty()) {
            onResult("No pending students to remind")
            return
        }
        viewModelScope.launch {
            _isSendingReminder.value = true
            operationsRepository.postPath(
                "/api/v1/whatsapp/quick-actions",
                mapOf(
                    "action" to "FEE_PENDING_REMINDER",
                    "studentIds" to distinctIds,
                    "recipientType" to "BOTH"
                )
            ).onSuccess {
                _isSendingReminder.value = false
                onResult("WhatsApp reminder sent to ${distinctIds.size} student(s)")
            }.onFailure { err ->
                val msg = err.message.orEmpty()
                val notConfigured = msg.contains("not configured", ignoreCase = true) ||
                    msg.contains("WHATSAPP", ignoreCase = true)
                if (notConfigured && onFallbackOpenWhatsApp != null) {
                    _isSendingReminder.value = false
                    onFallbackOpenWhatsApp()
                } else if (notConfigured) {
                    operationsRepository.postPath("/api/v1/fees/pending/remind-all", emptyMap())
                        .onSuccess {
                            _isSendingReminder.value = false
                            onResult("Fee reminders sent to ${distinctIds.size} student(s)")
                        }
                        .onFailure { fallbackErr ->
                            _isSendingReminder.value = false
                            onResult(fallbackErr.message ?: "Unable to send fee reminders")
                        }
                } else {
                    _isSendingReminder.value = false
                    onResult(msg.ifBlank { "Unable to send WhatsApp reminders" })
                }
            }
        }
    }

    fun generateMonthlyFees(
        month: String,
        onResult: (ok: Boolean, message: String) -> Unit
    ) {
        val trimmed = month.trim()
        if (!Regex("^\\d{4}-\\d{2}$").matches(trimmed)) {
            onResult(false, "Enter month in YYYY-MM format")
            return
        }
        viewModelScope.launch {
            operationsRepository.postPath(
                "/api/v1/fees/generate-monthly",
                mapOf("month" to trimmed)
            ).onSuccess { res ->
                val generated = (res["generated"] as? Number)?.toInt() ?: 0
                val skipped = (res["skipped"] as? Number)?.toInt() ?: 0
                val failed = (res["failed"] as? Number)?.toInt() ?: 0
                loadFees()
                onResult(true, "$trimmed: $generated generated, $skipped skipped, $failed failed")
            }.onFailure { err ->
                onResult(false, err.message ?: "Failed to generate monthly fees")
            }
        }
    }

    fun loadGenerationRuns(onLoaded: (List<Map<String, Any?>>) -> Unit) {
        viewModelScope.launch {
            operationsRepository.getPath("/api/v1/fees/generation-runs?limit=5")
                .onSuccess { res ->
                    @Suppress("UNCHECKED_CAST")
                    val list = (res["items"] as? List<Map<String, Any?>>)
                        ?: (res["data"] as? List<Map<String, Any?>>)
                        ?: emptyList()
                    onLoaded(list)
                }
                .onFailure { onLoaded(emptyList()) }
        }
    }

    fun createFeeInvoice(studentId: String, amount: Double, dueInDays: Int) {
        viewModelScope.launch {
            val academyId = cachedAcademyId
                ?: getCurrentUserProfileUseCase().firstOrNull()?.academyId
                ?: return@launch

            val dueMillis = currentTimeMillis() + dueInDays * 24L * 60L * 60L * 1000L
            val invoice = FeeInvoice(
                academyId = academyId,
                studentId = studentId,
                amount = amount,
                dueDate = dueMillis,
                status = FeeStatus.PENDING,
                paidAt = null
            )
            feeRepository.createFeeInvoice(invoice).onSuccess {
                loadFees()
            }
        }
    }

    fun loadFeeDetail(feeId: String) {
        viewModelScope.launch {
            _detailUiState.value = FeeDetailUiState.Loading
            try {
                val academyId = cachedAcademyId ?: run {
                    val profile = getCurrentUserProfileUseCase().firstOrNull()
                    if (profile == null || profile.academyId.isBlank()) {
                        _detailUiState.value = FeeDetailUiState.Error("No academy profile found.")
                        return@launch
                    }
                    cachedAcademyId = profile.academyId
                    cachedRole = profile.role
                    profile.academyId
                }

                val invoiceResult = feeRepository.getFeeInvoice(academyId, feeId)
                invoiceResult.onSuccess { invoice ->
                    val student = studentsMapCache[invoice.studentId]
                        ?: studentRepository.getStudent(academyId, invoice.studentId).getOrNull()
                    _detailUiState.value = FeeDetailUiState.Loaded(
                        invoice = invoice,
                        student = student,
                        paymentState = PaymentState.Idle,
                        canPay = cachedRole == UserRole.PARENT
                    )
                }.onFailure { e ->
                    _detailUiState.value = FeeDetailUiState.Error(
                        e.message ?: "Unable to load invoice details"
                    )
                }
            } catch (e: Exception) {
                _detailUiState.value = FeeDetailUiState.Error(
                    e.message ?: "Unable to load invoice details"
                )
            }
        }
    }

    /** Records money already received; the app doesn't take online payments. */
    fun recordPayment(feeId: String, method: PaymentMethod, reference: String = "") {
        val currentState = _detailUiState.value as? FeeDetailUiState.Loaded ?: return
        if (currentState.paymentState is PaymentState.Processing) return

        viewModelScope.launch {
            _detailUiState.value = currentState.copy(
                paymentState = PaymentState.Processing(method)
            )

            val academyId = cachedAcademyId ?: currentState.invoice.academyId
            val result = recordFeePaymentUseCase(academyId, feeId, method.name, reference)
            result.onSuccess {
                val updatedInvoice = feeRepository.getFeeInvoice(academyId, feeId)
                    .getOrElse {
                        currentState.invoice.copy(
                            status = FeeStatus.PAID,
                            paidAt = currentTimeMillis()
                        )
                    }
                _detailUiState.value = currentState.copy(
                    invoice = updatedInvoice,
                    paymentState = PaymentState.Success(method = method)
                )
                loadFees()
            }.onFailure { e ->
                _detailUiState.value = currentState.copy(
                    paymentState = PaymentState.Error(
                        e.message ?: "Payment failed. Please try again."
                    )
                )
            }
        }
    }

    fun resetPaymentState() {
        val currentState = _detailUiState.value as? FeeDetailUiState.Loaded ?: return
        _detailUiState.value = currentState.copy(paymentState = PaymentState.Idle)
    }

    private fun applyFilters(
        invoices: List<FeeInvoice>,
        studentsMap: Map<String, Student>,
        filter: FeeStatus?,
        query: String
    ): List<FeeInvoice> {
        val byStatus = if (filter == null) invoices else invoices.filter { it.status == filter }
        if (query.isBlank()) return byStatus
        val q = query.trim().lowercase()
        return byStatus.filter { invoice ->
            val studentName = studentsMap[invoice.studentId]?.name?.lowercase().orEmpty()
            studentName.contains(q) || invoice.id.lowercase().contains(q)
        }
    }
}
