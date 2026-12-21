package com.academymanager.shared.presentation.students

import com.academymanager.core.common.currentTimeMillis
import com.academymanager.core.common.toFormattedDate
import com.academymanager.shared.presentation.uniforms.UniformConfigStore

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
import com.academymanager.domain.model.CreatedStudent
import com.academymanager.domain.repository.OperationsRepository

enum class StudentStatusFilter(val label: String) {
    ACTIVE("Active"),
    INACTIVE("Inactive"),
    DROPOUT("Dropout"),
    ALL("All")
}

data class StudentListUiState(
    val isLoading: Boolean = true,
    val isRefreshing: Boolean = false,
    val students: List<Student> = emptyList(),
    val filteredStudents: List<Student> = emptyList(),
    val batches: List<Batch> = emptyList(),
    val searchQuery: String = "",
    val selectedStatusFilter: StudentStatusFilter = StudentStatusFilter.ACTIVE,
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
    val availableBranches: List<Pair<String, String>> = emptyList(),
    val selectedSubAcademyId: String = "",
    val existingJoinDate: Long? = null,
    val email: String = "",
    val gender: String = "",
    val bloodGroup: String = "",
    val parentName: String = "",
    val parentEmail: String = "",
    val monthlyFee: String = "",
    val joiningDate: String = "",
    val medicalInfo: String = "",
    val additionalInfo: String = "",
    val alternatePhone: String = "",
    val rfidUid: String = "",
    val admissionNumber: String = "",
    val nextFeeDueDate: String = "",
    val status: String = "ACTIVE",
    /** Server copy being edited; carries fields the form doesn't show. */
    val originalStudent: Student? = null,
    val nameError: String? = null,
    val phoneError: String? = null,
    val emailError: String? = null,
    val monthlyFeeError: String? = null,
    val addressError: String? = null,
    val parentNameError: String? = null,
    val parentPhoneError: String? = null,
    /** Optional password chosen by staff for the student's own sign-in. */
    val loginPassword: String = "",
    val loginPasswordError: String? = null,
    /** Sign-in details of the student just created; the backend returns the passwords only once. */
    val createdLogin: CreatedStudent? = null,
    val assignUniformFee: Boolean = true,
    val uniformAmount: String = UniformConfigStore.defaultFeeAmount.toString(),
    val uniformSize: String = "M",
    val uniformPaidNow: Boolean = false,
    val uniformPaymentMode: String = "UPI"
)

class StudentViewModel constructor(
    private val studentRepository: StudentRepository,
    private val batchRepository: BatchRepository,
    private val feeRepository: FeeRepository,
    private val getCurrentUserProfileUseCase: GetCurrentUserProfileUseCase,
    private val operationsRepository: OperationsRepository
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
                            error = e.message ?: "Failed to load students"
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
                                statusFilter = state.selectedStatusFilter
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
                    statusFilter = state.selectedStatusFilter
                )
            )
        }
    }

    fun onStatusFilterSelected(filter: StudentStatusFilter) {
        _listState.update { state ->
            state.copy(
                selectedStatusFilter = filter,
                filteredStudents = filterStudents(
                    students = state.students,
                    query = state.searchQuery,
                    statusFilter = filter
                )
            )
        }
    }

    private fun filterStudents(
        students: List<Student>,
        query: String,
        statusFilter: StudentStatusFilter
    ): List<Student> {
        val trimmedQuery = query.trim().lowercase()
        return students.filter { student ->
            val matchesQuery = trimmedQuery.isEmpty() ||
                student.name.lowercase().contains(trimmedQuery) ||
                student.phone.lowercase().contains(trimmedQuery)
            val status = student.status.trim().uppercase()
            val matchesStatus = when (statusFilter) {
                StudentStatusFilter.ACTIVE -> status.isEmpty() || status == "ACTIVE"
                StudentStatusFilter.INACTIVE -> status == "INACTIVE"
                StudentStatusFilter.DROPOUT -> status == "DROPOUT" || status == "DROPPED"
                StudentStatusFilter.ALL -> true
            }
            matchesQuery && matchesStatus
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
                            error = e.message ?: "Failed to load student details"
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
                            error = e.message ?: "Failed to delete student"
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
            operationsRepository.getAcademySettings(academyId).onSuccess { settings ->
                val saved = (settings["defaultUniformFee"] as? Number)?.toLong()
                if (saved != null && saved > 0L) {
                    UniformConfigStore.defaultFeeAmount = saved
                }
            }
            var branches = emptyList<Pair<String, String>>()
            operationsRepository.getCollectionItems(academyId, "locations").onSuccess { items ->
                branches = items.mapNotNull { item ->
                    val id = (item["id"] as? String).orEmpty()
                    val name = (item["name"] as? String).orEmpty()
                    if (id.isNotBlank() && name.isNotBlank()) id to name else null
                }
            }
            val preselectedBranch = if (!preselectedBatchId.isNullOrBlank()) {
                _listState.value.batches.firstOrNull { it.id == preselectedBatchId }?.courtId.orEmpty()
            } else {
                ""
            }
            val defaultBranch = preselectedBranch.ifBlank { branches.firstOrNull()?.first.orEmpty() }
            _formState.value = AddEditStudentUiState(
                isEditMode = false,
                selectedBatchIds = if (!preselectedBatchId.isNullOrBlank()) setOf(preselectedBatchId) else emptySet(),
                availableBatches = _listState.value.batches,
                availableBranches = branches,
                selectedSubAcademyId = defaultBranch,
                uniformAmount = UniformConfigStore.defaultFeeAmount.toString()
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

            var branches = emptyList<Pair<String, String>>()
            operationsRepository.getCollectionItems(academyId, "locations").onSuccess { items ->
                branches = items.mapNotNull { item ->
                    val id = (item["id"] as? String).orEmpty()
                    val name = (item["name"] as? String).orEmpty()
                    if (id.isNotBlank() && name.isNotBlank()) id to name else null
                }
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
                            availableBranches = branches,
                            selectedSubAcademyId = student.subAcademyId.ifBlank { branches.firstOrNull()?.first.orEmpty() },
                            existingJoinDate = student.joinDate,
                            email = student.email,
                            gender = student.gender,
                            bloodGroup = student.bloodGroup,
                            parentName = student.parentName,
                            parentEmail = student.parentEmail,
                            monthlyFee = student.monthlyFee?.let { fee ->
                                if (fee % 1.0 == 0.0) fee.toLong().toString() else fee.toString()
                            }.orEmpty(),
                            joiningDate = student.joiningDate,
                            medicalInfo = student.medicalInfo,
                            additionalInfo = student.additionalInfo,
                            alternatePhone = student.alternatePhone,
                            rfidUid = student.rfidUid,
                            admissionNumber = student.admissionNumber,
                            nextFeeDueDate = student.nextFeeDueDate,
                            status = student.status.ifBlank { "ACTIVE" },
                            originalStudent = student,
                            error = null
                        )
                    }
                }
                .onFailure { e ->
                    _formState.update { state ->
                        state.copy(
                            isLoading = false,
                            error = e.message ?: "Failed to load student"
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
        _formState.update { it.copy(emergencyContact = value, parentPhoneError = null, error = null) }
    }

    fun onResidentialAddressChange(value: String) {
        _formState.update { it.copy(residentialAddress = value, addressError = null, error = null) }
    }

    fun onEmailChange(value: String) {
        _formState.update { it.copy(email = value, emailError = null, error = null) }
    }

    fun onGenderChange(value: String) {
        _formState.update { it.copy(gender = value, error = null) }
    }

    fun onBloodGroupChange(value: String) {
        _formState.update { it.copy(bloodGroup = value.take(12), error = null) }
    }

    fun onParentNameChange(value: String) {
        _formState.update { it.copy(parentName = value, parentNameError = null, error = null) }
    }

    fun onLoginPasswordChange(value: String) {
        _formState.update { it.copy(loginPassword = value, loginPasswordError = null, error = null) }
    }

    fun onParentEmailChange(value: String) {
        _formState.update { it.copy(parentEmail = value, emailError = null, error = null) }
    }

    fun onMonthlyFeeChange(value: String) {
        val cleaned = value.filter { it.isDigit() || it == '.' }
        _formState.update { it.copy(monthlyFee = cleaned, monthlyFeeError = null, error = null) }
    }

    fun onJoiningDateChange(value: String) {
        _formState.update { it.copy(joiningDate = value, error = null) }
    }

    fun onMedicalInfoChange(value: String) {
        _formState.update { it.copy(medicalInfo = value, error = null) }
    }

    fun onAdditionalInfoChange(value: String) {
        _formState.update { it.copy(additionalInfo = value, error = null) }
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

    /** Backend rule: letters, spaces, dots, hyphens and apostrophes, starting with a letter. */
    private fun nameProblem(value: String, label: String): String? = when {
        value.isBlank() -> "$label is required"
        value.length < 2 || value.length > 150 || !value.first().isLetter() ||
            !value.all { it.isLetter() || it.isWhitespace() || it in ".'-" } ->
            "$label can only contain letters, spaces, dots, hyphens and apostrophes"
        else -> null
    }

    /** The backend wants exactly 10 digits, so drop spacing and an Indian country code. */
    private fun tenDigitPhone(value: String): String {
        val digits = value.filter { it.isDigit() }
        return if (digits.length == 12 && digits.startsWith("91")) digits.drop(2) else digits
    }

    fun onAlternatePhoneChange(value: String) {
        _formState.update { it.copy(alternatePhone = value.filter { c -> c.isDigit() }.take(10), error = null) }
    }

    fun onRfidUidChange(value: String) {
        _formState.update { it.copy(rfidUid = value, error = null) }
    }

    fun updateStudentRfid(student: Student, rfidUid: String, onDone: (String?) -> Unit) {
        viewModelScope.launch {
            studentRepository.updateStudent(student.copy(rfidUid = rfidUid.trim()))
                .onSuccess {
                    loadStudentDetail(student.id)
                    onDone(null)
                }
                .onFailure { e -> onDone(e.message ?: "Failed to update RFID card") }
        }
    }

    fun saveStudent() {
        val current = _formState.value
        val trimmedName = current.name.trim()
        val trimmedPhone = tenDigitPhone(current.phone)
        val parentPhone = tenDigitPhone(current.emergencyContact)
        val parentName = current.parentName.trim()
        val address = current.residentialAddress.trim()
        val loginPassword = current.loginPassword.trim()

        val nameError = nameProblem(trimmedName, "Student name")
        val phoneError = if (trimmedPhone.length != 10) "Enter a 10-digit phone number" else null
        val parentNameError = nameProblem(parentName, "Parent name")
        val parentPhoneError = if (parentPhone.length != 10) "Enter the parent's 10-digit phone number" else null
        val addressError = if (address.length !in 5..1000) "Enter the full address (at least 5 characters)" else null
        val loginPasswordError = if (loginPassword.isNotEmpty() && loginPassword.length < 8) {
            "Use at least 8 characters"
        } else {
            null
        }

        val emailRegex = Regex("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$")
        val emailError = listOf(current.email, current.parentEmail)
            .map { it.trim() }
            .firstOrNull { it.isNotEmpty() && !emailRegex.matches(it) }
            ?.let { "Enter a valid email address" }
        val feeText = current.monthlyFee.trim()
        val monthlyFee = feeText.toDoubleOrNull()
        val monthlyFeeError = if (feeText.isNotEmpty() && monthlyFee == null) "Enter a valid amount" else null

        val problems = listOfNotNull(
            nameError, phoneError, addressError, parentNameError, parentPhoneError,
            emailError, monthlyFeeError, loginPasswordError
        )
        if (problems.isNotEmpty()) {
            _formState.update {
                it.copy(
                    nameError = nameError,
                    phoneError = phoneError,
                    emailError = emailError,
                    monthlyFeeError = monthlyFeeError,
                    addressError = addressError,
                    parentNameError = parentNameError,
                    parentPhoneError = parentPhoneError,
                    loginPasswordError = loginPasswordError,
                    // The form is long; repeat the problems next to the save button.
                    error = problems.joinToString("\n")
                )
            }
            return
        }

        viewModelScope.launch {
            _formState.update { it.copy(isSaving = true, error = null) }
            val academyId = ensureAcademyId()

            val student = (current.originalStudent ?: Student()).copy(
                id = current.studentId ?: "",
                academyId = academyId,
                name = trimmedName,
                phone = trimmedPhone,
                dob = current.dob.trim(),
                photoUrl = current.photoUrl.trim(),
                batchIds = current.selectedBatchIds.toList(),
                emergencyContact = parentPhone,
                residentialAddress = address,
                joinDate = current.existingJoinDate ?: currentTimeMillis(),
                subAcademyId = current.selectedSubAcademyId.ifBlank { current.originalStudent?.subAcademyId.orEmpty() },
                email = current.email.trim(),
                gender = current.gender.trim(),
                bloodGroup = current.bloodGroup.trim(),
                parentName = parentName,
                parentEmail = current.parentEmail.trim(),
                monthlyFee = monthlyFee,
                joiningDate = current.joiningDate.trim(),
                medicalInfo = current.medicalInfo.trim(),
                additionalInfo = current.additionalInfo.trim(),
                alternatePhone = current.alternatePhone.trim(),
                rfidUid = current.rfidUid.trim(),
                admissionNumber = current.admissionNumber.trim().ifBlank { current.originalStudent?.admissionNumber.orEmpty() },
                nextFeeDueDate = current.nextFeeDueDate.trim(),
                status = current.status.ifBlank { "ACTIVE" }
            )

            val result = if (current.isEditMode && !current.studentId.isNullOrBlank()) {
                studentRepository.updateStudent(student).map { CreatedStudent(id = current.studentId) }
            } else {
                studentRepository.addStudent(student)
            }

            result
                .onSuccess { saved ->
                    var login = saved
                    var passwordProblem: String? = null
                    if (loginPassword.isNotEmpty()) {
                        operationsRepository.postPath(
                            "/api/v1/students/${saved.id}/reset-student-password",
                            mapOf("generateTemporary" to false, "newPassword" to loginPassword)
                        )
                            .onSuccess { login = saved.copy(studentPassword = loginPassword) }
                            .onFailure { e ->
                                passwordProblem = "The student was saved, but the password wasn't set: ${e.message.orEmpty()}"
                            }
                    }
                    if (!current.isEditMode && current.assignUniformFee) {
                        val uniformAmt = current.uniformAmount.toDoubleOrNull() ?: 0.0
                        if (uniformAmt > 0.0 && saved.id.isNotBlank()) {
                            val branchFromBatch = current.availableBatches
                                .firstOrNull { batch -> batch.id in current.selectedBatchIds }
                                ?.courtId
                                ?.takeIf { id -> id.isNotBlank() }
                            val subId = current.selectedSubAcademyId.takeIf { id -> id.isNotBlank() }
                                ?: branchFromBatch
                                ?: operationsRepository.getCollectionItems(academyId, "locations")
                                    .getOrNull()
                                    ?.firstOrNull()
                                    ?.get("id") as? String
                            if (!subId.isNullOrBlank()) {
                                val todayIso = currentTimeMillis().toFormattedDate("yyyy-MM-dd")
                                val issueTag = if (current.uniformPaidNow) "Issued" else "Pending issue"
                                val feeBody = buildMap<String, Any> {
                                    put("subAcademyId", subId)
                                    put("studentId", saved.id)
                                    put("title", "Academy Uniform")
                                    put("amount", uniformAmt)
                                    put("dueDate", todayIso)
                                    put("feeType", "UNIFORM")
                                    put("billingFrequency", "ONE_TIME")
                                    put("notes", "Size: ${current.uniformSize} | Qty: 1 | $issueTag")
                                    put("markPaidNow", current.uniformPaidNow)
                                    if (current.uniformPaidNow) put("paymentMode", current.uniformPaymentMode)
                                }
                                operationsRepository.postPath("/api/v1/fees", feeBody)
                            }
                        }
                    }
                    val showLogin = !current.isEditMode &&
                        (login.studentPassword.isNotBlank() || login.parentPassword.isNotBlank())
                    _formState.update {
                        it.copy(
                            isSaving = false,
                            // From here on the form edits the saved student, so a retry can't create a duplicate.
                            isEditMode = true,
                            studentId = saved.id,
                            createdLogin = login.takeIf { showLogin },
                            error = passwordProblem,
                            saveSuccess = !showLogin && passwordProblem == null
                        )
                    }
                    observeStudents(academyId)
                }
                .onFailure { e ->
                    _formState.update {
                        it.copy(
                            isSaving = false,
                            error = e.message ?: "Failed to save student"
                        )
                    }
                }
        }
    }

    fun onAdmissionNumberChange(value: String) { _formState.update { it.copy(admissionNumber = value.take(64)) } }
    fun onBranchSelected(branchId: String) { _formState.update { it.copy(selectedSubAcademyId = branchId, error = null) } }
    fun onNextFeeDueDateChange(value: String) { _formState.update { it.copy(nextFeeDueDate = value.take(10)) } }
    fun onStatusChange(value: String) { _formState.update { it.copy(status = value) } }

    fun onAssignUniformFeeChange(value: Boolean) { _formState.update { it.copy(assignUniformFee = value) } }
    fun onUniformAmountChange(value: String) { _formState.update { it.copy(uniformAmount = value.filter { ch -> ch.isDigit() }) } }
    fun onUniformSizeChange(value: String) { _formState.update { it.copy(uniformSize = value) } }
    fun onUniformPaidNowChange(value: Boolean) { _formState.update { it.copy(uniformPaidNow = value) } }
    fun onUniformPaymentModeChange(value: String) { _formState.update { it.copy(uniformPaymentMode = value) } }

    fun sendFilterAnnouncement(
        students: List<Student>,
        customMessage: String,
        onResult: (ok: Boolean, message: String) -> Unit
    ) {
        val distinctIds = students.map { it.id }.filter { it.isNotBlank() }.distinct()
        if (distinctIds.isEmpty()) {
            onResult(false, "No students in this filter")
            return
        }
        viewModelScope.launch {
            operationsRepository.postPath(
                "/api/v1/whatsapp/messages/bulk",
                mapOf(
                    "studentIds" to distinctIds,
                    "messageType" to "CUSTOM",
                    "customMessage" to customMessage.trim()
                )
            ).onSuccess {
                onResult(true, "Announcement sent to ${distinctIds.size} student(s)")
            }.onFailure { err ->
                onResult(false, err.message ?: "Failed to send announcement")
            }
        }
    }

    fun dismissCreatedLogin() {
        _formState.update { it.copy(createdLogin = null, saveSuccess = it.error == null) }
    }

    fun resetSaveState() {
        _formState.update { it.copy(saveSuccess = false, error = null) }
    }
}
