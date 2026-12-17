package com.academymanager.shared.presentation.batches

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.academymanager.core.common.currentTimeMillis
import com.academymanager.domain.model.Batch
import com.academymanager.domain.model.BatchSchedule
import com.academymanager.domain.model.Coach
import com.academymanager.domain.model.FeeInvoice
import com.academymanager.domain.model.FeeStatus
import com.academymanager.domain.model.Sport
import com.academymanager.domain.model.Student
import com.academymanager.domain.model.UserRole
import com.academymanager.domain.repository.BatchRepository
import com.academymanager.domain.repository.CoachRepository
import com.academymanager.domain.repository.FeeRepository
import com.academymanager.domain.repository.OperationsRepository
import com.academymanager.domain.repository.StudentRepository
import com.academymanager.domain.usecase.GetCurrentUserProfileUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.isoDayNumber

data class BatchListUiState(
    val isLoading: Boolean = true,
    val isRefreshing: Boolean = false,
    val batches: List<Batch> = emptyList(),
    val coaches: Map<String, Coach> = emptyMap(),
    val studentCountsByBatch: Map<String, Int> = emptyMap(),
    val selectedSportFilter: String? = null,
    val searchQuery: String = "",
    val error: String? = null,
    val userRole: UserRole = UserRole.OWNER,
    val academyId: String = ""
) {
    val filteredBatches: List<Batch>
        get() = batches.filter { batch ->
            val matchesSport = selectedSportFilter == null ||
                batch.sport.equals(selectedSportFilter, ignoreCase = true)
            val matchesQuery = searchQuery.isBlank() ||
                batch.name.contains(searchQuery, ignoreCase = true) ||
                batch.sport.contains(searchQuery, ignoreCase = true) ||
                batch.branchName.contains(searchQuery, ignoreCase = true) ||
                batch.courtId.contains(searchQuery, ignoreCase = true) ||
                (coaches[batch.coachId]?.name?.contains(searchQuery, ignoreCase = true) == true)
            matchesSport && matchesQuery
        }
}

data class BatchDetailUiState(
    val isLoading: Boolean = true,
    val batch: Batch? = null,
    val coach: Coach? = null,
    val enrolledStudents: List<Student> = emptyList(),
    val allStudents: List<Student> = emptyList(),
    val feeInvoices: List<FeeInvoice> = emptyList(),
    val markingFeeStudentId: String? = null,
    val error: String? = null,
    val isDeleting: Boolean = false,
    val deleteSuccess: Boolean = false,
    val actionMessage: String? = null
)

data class BatchLocationOption(
    val id: String,
    val name: String,
    val city: String = ""
)

data class AddEditBatchUiState(
    val isLoading: Boolean = false,
    val isSaving: Boolean = false,
    val isEditMode: Boolean = false,
    val batchId: String = "",
    val name: String = "",
    val sport: String = Sport.CRICKET.name,
    val coachId: String = "",
    val courtId: String = "",
    val selectedDays: List<DayOfWeek> = listOf(
        DayOfWeek.MONDAY,
        DayOfWeek.WEDNESDAY,
        DayOfWeek.FRIDAY
    ),
    val startTime: String = "09:00",
    val endTime: String = "10:00",
    val capacity: String = "20",
    val feeAmount: String = "",
    val coaches: List<Coach> = emptyList(),
    val locations: List<BatchLocationOption> = emptyList(),
    val validationError: String? = null,
    val saveSuccess: Boolean = false,
    val error: String? = null
)

class BatchViewModel constructor(
    private val batchRepository: BatchRepository,
    private val coachRepository: CoachRepository,
    private val studentRepository: StudentRepository,
    private val feeRepository: FeeRepository,
    private val operationsRepository: OperationsRepository,
    private val getCurrentUserProfileUseCase: GetCurrentUserProfileUseCase
) : ViewModel() {

    private val _listState = MutableStateFlow(BatchListUiState())
    val listState: StateFlow<BatchListUiState> = _listState.asStateFlow()

    private val _detailState = MutableStateFlow(BatchDetailUiState())
    val detailState: StateFlow<BatchDetailUiState> = _detailState.asStateFlow()

    private val _formState = MutableStateFlow(AddEditBatchUiState())
    val formState: StateFlow<AddEditBatchUiState> = _formState.asStateFlow()

    private var currentAcademyId: String = ""

    init {
        observeCurrentUserAndLoad()
    }

    private fun observeCurrentUserAndLoad() {
        viewModelScope.launch {
            getCurrentUserProfileUseCase()
                .catch { e ->
                    _listState.update {
                        it.copy(
                            isLoading = false,
                            error = e.message ?: "Failed to load user profile"
                        )
                    }
                }
                .collect { profile ->
                    val resolvedAcademyId = profile?.academyId?.takeIf { it.isNotBlank() } ?: "default_academy"
                    val resolvedRole = profile?.role ?: UserRole.OWNER
                    currentAcademyId = resolvedAcademyId
                    _listState.update {
                        it.copy(
                            userRole = resolvedRole,
                            academyId = resolvedAcademyId
                        )
                    }
                    loadBatches()
                }
        }
    }

    fun refresh() {
        _listState.update { it.copy(isRefreshing = true, error = null) }
        loadBatches(isRefresh = true)
    }

    fun loadBatches(isRefresh: Boolean = false) {
        val academyId = currentAcademyId
        if (academyId.isBlank()) {
            _listState.update { it.copy(isRefreshing = false) }
            return
        }

        viewModelScope.launch {
            if (!isRefresh) {
                _listState.update { it.copy(isLoading = true, error = null) }
            }
            try {
                val batches = batchRepository.getBatches(academyId).firstOrNull() ?: emptyList()

                val coachesList = coachRepository.getCoaches(academyId)
                    .catch { emit(emptyList()) }
                    .firstOrNull() ?: emptyList()

                val studentsList = studentRepository.getStudents(academyId)
                    .catch { emit(emptyList()) }
                    .firstOrNull() ?: emptyList()

                val countsMap = mutableMapOf<String, Int>()
                studentsList.forEach { student ->
                    student.batchIds.forEach { bId ->
                        countsMap[bId] = (countsMap[bId] ?: 0) + 1
                    }
                }

                _listState.update {
                    it.copy(
                        isLoading = false,
                        isRefreshing = false,
                        batches = batches,
                        coaches = coachesList.associateBy { coach -> coach.id },
                        studentCountsByBatch = countsMap,
                        error = null
                    )
                }
                _formState.update { it.copy(coaches = coachesList) }
            } catch (e: Exception) {
                _listState.update {
                    it.copy(
                        isLoading = false,
                        isRefreshing = false,
                        error = e.message ?: "Failed to load batches"
                    )
                }
            }
        }
    }

    fun onSearchQueryChange(query: String) {
        _listState.update { it.copy(searchQuery = query) }
    }

    fun onSportFilterSelected(sport: String?) {
        _listState.update { it.copy(selectedSportFilter = sport) }
    }

    fun loadBatchDetail(batchId: String) {
        viewModelScope.launch {
            _detailState.update {
                it.copy(isLoading = true, error = null, deleteSuccess = false, actionMessage = null)
            }
            val academyId = resolveAcademyId()
            if (academyId.isBlank()) {
                _detailState.update {
                    it.copy(isLoading = false, error = "Academy ID not available")
                }
                return@launch
            }

            val batchResult = batchRepository.getBatch(academyId, batchId)
            batchResult.onSuccess { batch ->
                val coach = if (batch.coachId.isNotBlank()) {
                    coachRepository.getCoach(academyId, batch.coachId).getOrNull()
                } else {
                    null
                }

                val enrolledStudents = studentRepository.getStudentsByBatch(academyId, batchId)
                    .catch { emit(emptyList()) }
                    .firstOrNull() ?: emptyList()

                val allStudents = studentRepository.getStudents(academyId)
                    .catch { emit(emptyList()) }
                    .firstOrNull() ?: emptyList()

                val feeInvoices = feeRepository.getFeeInvoices(academyId)
                    .catch { emit(emptyList()) }
                    .firstOrNull() ?: emptyList()

                _detailState.update {
                    it.copy(
                        isLoading = false,
                        batch = batch,
                        coach = coach,
                        enrolledStudents = enrolledStudents,
                        allStudents = allStudents,
                        feeInvoices = feeInvoices,
                        error = null
                    )
                }
            }.onFailure { e ->
                _detailState.update {
                    it.copy(
                        isLoading = false,
                        error = e.message ?: "Failed to load batch details"
                    )
                }
            }
        }
    }

    fun enrollStudentInBatch(student: Student, batchId: String) {
        if (student.batchIds.contains(batchId)) return
        val batchBranchId = _detailState.value.batch?.courtId.orEmpty()
        viewModelScope.launch {
            val updatedStudent = student.copy(
                batchIds = (student.batchIds + batchId).distinct(),
                subAcademyId = if (student.batchIds.isEmpty() && batchBranchId.isNotBlank()) {
                    batchBranchId
                } else {
                    student.subAcademyId
                }
            )
            studentRepository.updateStudent(updatedStudent)
                .onSuccess {
                    _detailState.update {
                        it.copy(actionMessage = "${student.name} enrolled in batch")
                    }
                    loadBatchDetail(batchId)
                    loadBatches()
                }
                .onFailure { e ->
                    _detailState.update {
                        it.copy(actionMessage = e.message ?: "Failed to enroll student")
                    }
                }
        }
    }

    fun removeStudentFromBatch(student: Student, batchId: String) {
        viewModelScope.launch {
            val updatedStudent = student.copy(
                batchIds = student.batchIds.filterNot { it == batchId }
            )
            studentRepository.updateStudent(updatedStudent)
                .onSuccess {
                    _detailState.update {
                        it.copy(actionMessage = "${student.name} removed from batch")
                    }
                    loadBatchDetail(batchId)
                    loadBatches()
                }
                .onFailure { e ->
                    _detailState.update {
                        it.copy(actionMessage = e.message ?: "Failed to remove student")
                    }
                }
        }
    }

    fun deleteBatch(batchId: String) {
        viewModelScope.launch {
            _detailState.update { it.copy(isDeleting = true, error = null) }
            val academyId = resolveAcademyId()
            batchRepository.deleteBatch(academyId, batchId)
                .onSuccess {
                    _detailState.update {
                        it.copy(isDeleting = false, deleteSuccess = true)
                    }
                    loadBatches()
                }
                .onFailure { e ->
                    _detailState.update {
                        it.copy(
                            isDeleting = false,
                            actionMessage = e.message ?: "Failed to delete batch"
                        )
                    }
                }
        }
    }

    fun initAddEditBatch(batchId: String?) {
        viewModelScope.launch {
            val academyId = resolveAcademyId()
            val coachesList = if (academyId.isNotBlank()) {
                coachRepository.getCoaches(academyId)
                    .catch { emit(emptyList()) }
                    .firstOrNull() ?: emptyList()
            } else {
                emptyList()
            }
            val locationsList = if (academyId.isNotBlank()) {
                operationsRepository.getCollectionItems(academyId, "locations")
                    .getOrDefault(emptyList())
                    .mapNotNull { item ->
                        val id = (item["id"] as? String)?.trim().orEmpty()
                        val name = (item["name"] as? String)?.trim().orEmpty()
                        if (id.isBlank() || name.isBlank()) return@mapNotNull null
                        BatchLocationOption(
                            id = id,
                            name = name,
                            city = (item["city"] as? String)?.trim().orEmpty()
                        )
                    }
            } else {
                emptyList()
            }

            if (batchId.isNullOrBlank()) {
                _formState.value = AddEditBatchUiState(
                    isEditMode = false,
                    coaches = coachesList,
                    locations = locationsList
                )
            } else {
                _formState.value = AddEditBatchUiState(
                    isLoading = true,
                    isEditMode = true,
                    batchId = batchId,
                    coaches = coachesList,
                    locations = locationsList
                )
                batchRepository.getBatch(academyId, batchId)
                    .onSuccess { batch ->
                        _formState.update {
                            it.copy(
                                isLoading = false,
                                isEditMode = true,
                                batchId = batch.id,
                                name = batch.name,
                                sport = batch.sport.ifBlank { Sport.CRICKET.name },
                                coachId = batch.coachId,
                                courtId = batch.courtId,
                                selectedDays = batch.schedule.days,
                                startTime = batch.schedule.startTime,
                                endTime = batch.schedule.endTime,
                                capacity = batch.capacity.toString(),
                                feeAmount = if (batch.feeAmount > 0) batch.feeAmount.toInt().toString() else "",
                                coaches = coachesList,
                                locations = locationsList,
                                error = null
                            )
                        }
                    }
                    .onFailure { e ->
                        _formState.update {
                            it.copy(
                                isLoading = false,
                                error = e.message ?: "Failed to load batch"
                            )
                        }
                    }
            }
        }
    }

    fun onNameChange(value: String) {
        _formState.update { it.copy(name = value, validationError = null) }
    }

    fun onSportChange(value: String) {
        _formState.update { it.copy(sport = value, validationError = null) }
    }

    fun onCoachChange(coachId: String) {
        _formState.update { it.copy(coachId = coachId, validationError = null) }
    }

    fun onCourtChange(value: String) {
        _formState.update { it.copy(courtId = value, validationError = null) }
    }

    fun onToggleDay(day: DayOfWeek) {
        _formState.update { state ->
            val updated = if (state.selectedDays.contains(day)) {
                state.selectedDays - day
            } else {
                (state.selectedDays + day).sortedBy { it.isoDayNumber }
            }
            state.copy(selectedDays = updated, validationError = null)
        }
    }

    fun onStartTimeChange(time: String) {
        _formState.update { it.copy(startTime = time, validationError = null) }
    }

    fun onEndTimeChange(time: String) {
        _formState.update { it.copy(endTime = time, validationError = null) }
    }

    fun onCapacityChange(value: String) {
        val filtered = value.filter { it.isDigit() }
        _formState.update { it.copy(capacity = filtered, validationError = null) }
    }

    fun onFeeAmountChange(value: String) {
        val filtered = value.filter { it.isDigit() || it == '.' }
        _formState.update { it.copy(feeAmount = filtered, validationError = null) }
    }

    fun saveBatch() {
        val state = _formState.value
        val trimmedName = state.name.trim()
        val parsedCapacity = state.capacity.toIntOrNull()
        val parsedFee = state.feeAmount.toDoubleOrNull() ?: 0.0

        val validationMsg = when {
            trimmedName.isBlank() -> "Batch name is required"
            state.sport.isBlank() -> "Please select a sport"
            state.selectedDays.isEmpty() -> "Select at least one training day"
            state.startTime >= state.endTime -> "End time must be after start time"
            parsedCapacity == null || parsedCapacity <= 0 -> "Enter a valid capacity greater than 0"
            parsedFee < 0.0 -> "Fee amount cannot be negative"
            else -> null
        }

        if (validationMsg != null) {
            _formState.update { it.copy(validationError = validationMsg) }
            return
        }

        viewModelScope.launch {
            _formState.update { it.copy(isSaving = true, validationError = null, error = null) }
            val academyId = resolveAcademyId()
            if (academyId.isBlank()) {
                _formState.update {
                    it.copy(isSaving = false, error = "Academy ID not found")
                }
                return@launch
            }

            val batch = Batch(
                id = if (state.isEditMode) state.batchId else "",
                academyId = academyId,
                name = trimmedName,
                sport = state.sport,
                coachId = state.coachId,
                courtId = state.courtId.trim(),
                schedule = BatchSchedule(
                    days = state.selectedDays,
                    startTime = state.startTime,
                    endTime = state.endTime
                ),
                capacity = parsedCapacity ?: 20,
                feeAmount = parsedFee
            )

            val result = if (state.isEditMode) {
                batchRepository.updateBatch(batch).map { batch.id }
            } else {
                batchRepository.addBatch(batch)
            }

            result.onSuccess {
                _formState.update { it.copy(isSaving = false, saveSuccess = true) }
                loadBatches()
            }.onFailure { e ->
                _formState.update {
                    it.copy(
                        isSaving = false,
                        error = e.message ?: "Failed to save batch"
                    )
                }
            }
        }
    }

    fun clearActionMessage() {
        _detailState.update { it.copy(actionMessage = null) }
    }

    fun markStudentFeePaid(student: Student, batch: Batch) {
        viewModelScope.launch {
            val academyId = resolveAcademyId()
            if (academyId.isBlank()) {
                _detailState.update { it.copy(actionMessage = "Academy ID not available") }
                return@launch
            }
            _detailState.update { it.copy(markingFeeStudentId = student.id, actionMessage = null) }

            val pendingInvoice = _detailState.value.feeInvoices
                .filter { it.studentId == student.id && (it.status == FeeStatus.PENDING || it.status == FeeStatus.OVERDUE) }
                .maxByOrNull { it.dueDate }

            val result = if (pendingInvoice != null) {
                feeRepository.markAsPaid(
                    academyId = academyId,
                    feeId = pendingInvoice.id,
                    paymentMethod = "CASH"
                )
            } else {
                val amount = student.monthlyFee?.takeIf { it > 0.0 } ?: batch.feeAmount
                if (amount <= 0.0) {
                    Result.failure(IllegalStateException("Fee amount is ₹0"))
                } else {
                    feeRepository.createFeeInvoice(
                        FeeInvoice(
                            academyId = academyId,
                            studentId = student.id,
                            title = "Monthly Fee - ${batch.name}",
                            amount = amount,
                            dueDate = currentTimeMillis(),
                            status = FeeStatus.PAID,
                            paidAt = currentTimeMillis(),
                            paymentMode = "CASH",
                            markPaidNow = true
                        )
                    ).map { Unit }
                }
            }

            result.onSuccess {
                val refreshedFees = feeRepository.getFeeInvoices(academyId)
                    .catch { emit(_detailState.value.feeInvoices) }
                    .firstOrNull() ?: _detailState.value.feeInvoices
                _detailState.update {
                    it.copy(
                        feeInvoices = refreshedFees,
                        markingFeeStudentId = null,
                        actionMessage = "Marked ${student.name}'s fee as paid"
                    )
                }
            }.onFailure { err ->
                _detailState.update {
                    it.copy(
                        markingFeeStudentId = null,
                        actionMessage = err.message ?: "Failed to mark fee as paid"
                    )
                }
            }
        }
    }

    fun resetSaveSuccess() {
        _formState.update { it.copy(saveSuccess = false) }
    }

    fun resetDeleteSuccess() {
        _detailState.update { it.copy(deleteSuccess = false) }
    }

    private suspend fun resolveAcademyId(): String {
        if (currentAcademyId.isNotBlank()) return currentAcademyId
        val profile = getCurrentUserProfileUseCase().firstOrNull()
        currentAcademyId = profile?.academyId?.takeIf { it.isNotBlank() } ?: "default_academy"
        return currentAcademyId
    }
}
