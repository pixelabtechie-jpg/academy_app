package com.academymanager.shared.presentation.students

import com.academymanager.core.common.currentTimeMillis

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.academymanager.domain.model.Batch
import com.academymanager.domain.model.FeeInvoice
import com.academymanager.domain.model.Student
import com.academymanager.domain.repository.BatchRepository
import com.academymanager.domain.repository.FeeRepository
import com.academymanager.domain.repository.StudentRepository
import com.academymanager.domain.usecase.GetCurrentUserProfileUseCase
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class StudentListUiState(
    val isLoading: Boolean = true,
    val isRefreshing: Boolean = false,
    val students: List<Student> = emptyList(),
    val filteredStudents: List<Student> = emptyList(),
    val batches: List<Batch> = emptyList(),
    val searchQuery: String = "",
    val selectedBatchId: String? = null,
    val error: String? = null
)

data class StudentDetailUiState(
    val isLoading: Boolean = true,
    val student: Student? = null,
    val enrolledBatches: List<Batch> = emptyList(),
    val feeInvoices: List<FeeInvoice> = emptyList(),
    val error: String? = null,
    val isDeleting: Boolean = false,
    val deleteSuccess: Boolean = false
)

data class AddEditStudentUiState(
    val isLoading: Boolean = false,
    val isSaving: Boolean = false,
    val saveSuccess: Boolean = false,
    val error: String? = null,
    val isEditMode: Boolean = false,
    val studentId: String? = null,
    val name: String = "",
    val phone: String = "",
    val dob: String = "",
    val emergencyContact: String = "",
    val residentialAddress: String = "",
    val photoUrl: String = "",
    val selectedBatchIds: Set<String> = emptySet(),
    val availableBatches: List<Batch> = emptyList(),
    val existingJoinDate: Long? = null,
    val nameError: String? = null,
    val phoneError: String? = null
)

class StudentViewModel constructor(
    private val studentRepository: StudentRepository,
    private val batchRepository: BatchRepository,
    private val feeRepository: FeeRepository,
    private val getCurrentUserProfileUseCase: GetCurrentUserProfileUseCase
) : ViewModel() {

    private val _listState = MutableStateFlow(StudentListUiState())
    val listState: StateFlow<StudentListUiState> = _listState.asStateFlow()

    private val _detailState = MutableStateFlow(StudentDetailUiState())
    val detailState: StateFlow<StudentDetailUiState> = _detailState.asStateFlow()

    private val _formState = MutableStateFlow(AddEditStudentUiState())
    val formState: StateFlow<AddEditStudentUiState> = _formState.asStateFlow()

    private var currentAcademyId: String = ""
    private var studentsJob: Job? = null
    private var batchesJob: Job? = null
    private var feeInvoicesJob: Job? = null

    init {
        loadInitialData()
    }

    private fun loadInitialData() {
        viewModelScope.launch {
            val profile = getCurrentUserProfileUseCase().firstOrNull()
            currentAcademyId = profile?.academyId?.takeIf { it.isNotBlank() } ?: "default_academy"
            observeBatches(currentAcademyId)
            observeStudents(currentAcademyId)
        }
    }

    private suspend fun ensureAcademyId(): String {
        if (currentAcademyId.isBlank()) {
            val profile = getCurrentUserProfileUseCase().firstOrNull()
            currentAcademyId = profile?.academyId?.takeIf { it.isNotBlank() } ?: "default_academy"
        }
        return currentAcademyId
    }

    fun refreshStudents() {
        viewModelScope.launch {
            _listState.update { it.copy(isRefreshing = true) }
            val academyId = ensureAcademyId()
            observeBatches(academyId)
            observeStudents(academyId, isRefresh = true)
        }
    }

    private fun observeStudents(academyId: String, isRefresh: Boolean = false) {
        studentsJob?.cancel()
        studentsJob = viewModelScope.launch {
            if (!isRefresh) {
                _listState.update { it.copy(isLoading = true, error = null) }
            }
            studentRepository.getStudents(academyId)
                .catch { e ->
                    _listState.update {
                        it.copy(
                            isLoading = false,
                            isRefreshing = false,
                            error = e.localizedMessage ?: "Failed to load students"
                        )
                    }
                }
                .collect { students ->
                    _listState.update { state ->
                        val sorted = students.sortedBy { it.name.lowercase() }
                        state.copy(
                            isLoading = false,
                            isRefreshing = false,
                            students = sorted,
                            filteredStudents = filterStudents(
                                students = sorted,
                                query = state.searchQuery,
                                batchId = state.selectedBatchId
                            ),
                            error = null
                        )
                    }
                }
        }
    }

    private fun observeBatches(academyId: String) {
        batchesJob?.cancel()
        batchesJob = viewModelScope.launch {
            batchRepository.getBatches(academyId)
                .catch { /* Keep existing batches if batch fetch fails */ }
                .collect { batches ->
                    val sorted = batches.sortedBy { it.name.lowercase() }
                    _listState.update { it.copy(batches = sorted) }
                    _formState.update { it.copy(availableBatches = sorted) }
                    val currentStudent = _detailState.value.student
                    if (currentStudent != null) {
                        _detailState.update { state ->
                            state.copy(
                                enrolledBatches = sorted.filter { it.id in currentStudent.batchIds }
                            )
                        }
                    }
                }
        }
    }

    fun onSearchQueryChange(query: String) {
        _listState.update { state ->
            state.copy(
                searchQuery = query,
                filteredStudents = filterStudents(
                    students = state.students,
                    query = query,
                    batchId = state.selectedBatchId
                )
            )
        }
    }

    fun onBatchFilterSelected(batchId: String?) {
        _listState.update { state ->
            val nextBatchId = if (state.selectedBatchId == batchId) null else batchId
            state.copy(
                selectedBatchId = nextBatchId,
                filteredStudents = filterStudents(
                    students = state.students,
                    query = state.searchQuery,
                    batchId = nextBatchId
                )
            )
        }
    }

    private fun filterStudents(
        students: List<Student>,
        query: String,
        batchId: String?
    ): List<Student> {
        val trimmedQuery = query.trim().lowercase()
        return students.filter { student ->
            val matchesQuery = trimmedQuery.isEmpty() ||
                student.name.lowercase().contains(trimmedQuery) ||
                student.phone.lowercase().contains(trimmedQuery)
            val matchesBatch = batchId == null || student.batchIds.contains(batchId)
            matchesQuery && matchesBatch
        }
    }

    fun loadStudentDetail(studentId: String) {
        viewModelScope.launch {
            _detailState.update {
                StudentDetailUiState(isLoading = true)
            }
            val academyId = ensureAcademyId()
            if (_listState.value.batches.isEmpty()) {
                observeBatches(academyId)
            }

            studentRepository.getStudent(academyId, studentId)
                .onSuccess { student ->
                    val batches = _listState.value.batches
                    val enrolled = batches.filter { it.id in student.batchIds }
                    _detailState.update { state ->
                        state.copy(
                            isLoading = false,
                            student = student,
                            enrolledBatches = enrolled,
                            error = null
                        )
                    }
                    observeStudentFees(academyId, studentId)
                }
                .onFailure { e ->
                    _detailState.update { state ->
                        state.copy(
                            isLoading = false,
                            error = e.localizedMessage ?: "Failed to load student details"
                        )
                    }
                }
        }
    }

    private fun observeStudentFees(academyId: String, studentId: String) {
        feeInvoicesJob?.cancel()
        feeInvoicesJob = viewModelScope.launch {
            feeRepository.getFeeInvoicesByStudent(academyId, studentId)
                .catch { /* Keep detail visible even if fee history fails */ }
                .collect { invoices ->
                    _detailState.update { state ->
                        state.copy(
                            feeInvoices = invoices.sortedByDescending { it.dueDate }
                        )
                    }
                }
        }
    }

    fun deleteStudent(studentId: String) {
        viewModelScope.launch {
            _detailState.update { it.copy(isDeleting = true, error = null) }
            val academyId = ensureAcademyId()
            studentRepository.deleteStudent(academyId, studentId)
                .onSuccess {
                    _detailState.update {
                        it.copy(isDeleting = false, deleteSuccess = true)
                    }
                    observeStudents(academyId)
                }
                .onFailure { e ->
                    _detailState.update {
                        it.copy(
                            isDeleting = false,
                            error = e.localizedMessage ?: "Failed to delete student"
                        )
                    }
                }
        }
    }

    fun resetDeleteState() {
        _detailState.update { it.copy(deleteSuccess = false, error = null) }
    }

    fun initAddStudent(preselectedBatchId: String? = null) {
        viewModelScope.launch {
            val academyId = ensureAcademyId()
            if (_listState.value.batches.isEmpty()) {
                observeBatches(academyId)
            }
            _formState.value = AddEditStudentUiState(
                isEditMode = false,
                selectedBatchIds = if (!preselectedBatchId.isNullOrBlank()) setOf(preselectedBatchId) else emptySet(),
                availableBatches = _listState.value.batches
            )
        }
    }

    fun loadStudentForEdit(studentId: String) {
        viewModelScope.launch {
            val academyId = ensureAcademyId()
            if (_listState.value.batches.isEmpty()) {
                observeBatches(academyId)
            }
            _formState.update {
                it.copy(
                    isLoading = true,
                    isEditMode = true,
                    studentId = studentId,
                    error = null,
                    availableBatches = _listState.value.batches
                )
            }

            studentRepository.getStudent(academyId, studentId)
                .onSuccess { student ->
                    _formState.update { state ->
                        state.copy(
                            isLoading = false,
                            isEditMode = true,
                            studentId = student.id,
                            name = student.name,
                            phone = student.phone,
                            dob = student.dob,
                            emergencyContact = student.emergencyContact,
                            residentialAddress = student.residentialAddress,
                            photoUrl = student.photoUrl,
                            selectedBatchIds = student.batchIds.toSet(),
                            availableBatches = _listState.value.batches,
                            existingJoinDate = student.joinDate,
                            error = null
                        )
                    }
                }
                .onFailure { e ->
                    _formState.update { state ->
                        state.copy(
                            isLoading = false,
                            error = e.localizedMessage ?: "Failed to load student"
                        )
                    }
                }
        }
    }

    fun onNameChange(value: String) {
        _formState.update { it.copy(name = value, nameError = null, error = null) }
    }

    fun onPhoneChange(value: String) {
        _formState.update { it.copy(phone = value, phoneError = null, error = null) }
    }

    fun onDobChange(value: String) {
        _formState.update { it.copy(dob = value, error = null) }
    }

    fun onEmergencyContactChange(value: String) {
        _formState.update { it.copy(emergencyContact = value, error = null) }
    }

    fun onResidentialAddressChange(value: String) {
        _formState.update { it.copy(residentialAddress = value, error = null) }
    }

    fun onPhotoUrlChange(value: String) {
        _formState.update { it.copy(photoUrl = value, error = null) }
    }

    fun toggleBatchSelection(batchId: String) {
        _formState.update { state ->
            val updated = state.selectedBatchIds.toMutableSet()
            if (!updated.add(batchId)) {
                updated.remove(batchId)
            }
            state.copy(selectedBatchIds = updated)
        }
    }

    fun saveStudent() {
        val current = _formState.value
        val trimmedName = current.name.trim()
        val trimmedPhone = current.phone.trim()

        var nameError: String? = null
        var phoneError: String? = null

        if (trimmedName.isBlank()) {
            nameError = "Student name is required"
        }
        val phoneDigits = trimmedPhone.filter { it.isDigit() }
        if (phoneDigits.length < 10) {
            phoneError = "Enter a valid phone number (at least 10 digits)"
        }

        if (nameError != null || phoneError != null) {
            _formState.update { it.copy(nameError = nameError, phoneError = phoneError) }
            return
        }

        viewModelScope.launch {
            _formState.update { it.copy(isSaving = true, error = null) }
            val academyId = ensureAcademyId()

            val student = Student(
                id = current.studentId ?: "",
                academyId = academyId,
                name = trimmedName,
                phone = trimmedPhone,
                dob = current.dob.trim(),
                photoUrl = current.photoUrl.trim(),
                batchIds = current.selectedBatchIds.toList(),
                emergencyContact = current.emergencyContact.trim(),
                residentialAddress = current.residentialAddress.trim(),
                joinDate = current.existingJoinDate ?: currentTimeMillis()
            )

            val result = if (current.isEditMode && !current.studentId.isNullOrBlank()) {
                studentRepository.updateStudent(student).map { current.studentId }
            } else {
                studentRepository.addStudent(student)
            }

            result
                .onSuccess {
                    _formState.update { it.copy(isSaving = false, saveSuccess = true) }
                    observeStudents(academyId)
                }
                .onFailure { e ->
                    _formState.update {
                        it.copy(
                            isSaving = false,
                            error = e.localizedMessage ?: "Failed to save student"
                        )
                    }
                }
        }
    }

    fun resetSaveState() {
        _formState.update { it.copy(saveSuccess = false, error = null) }
    }
}
