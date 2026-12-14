package com.academymanager.shared.presentation.attendance

import com.academymanager.core.common.currentTimeMillis

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.academymanager.domain.model.AttendanceRecord
import com.academymanager.domain.model.AttendanceSession
import com.academymanager.domain.model.AttendanceStatus
import com.academymanager.domain.model.Batch
import com.academymanager.domain.model.Student
import com.academymanager.domain.repository.AttendanceRepository
import com.academymanager.domain.repository.BatchRepository
import com.academymanager.domain.repository.StudentRepository
import com.academymanager.domain.usecase.GetCurrentUserProfileUseCase
import com.academymanager.domain.usecase.MarkAttendanceUseCase
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import com.academymanager.core.common.daysAgoMillis
import com.academymanager.core.common.startOfCurrentMonthMillis

data class AttendanceMarkingUiState(
    val isLoading: Boolean = true,
    val isSaving: Boolean = false,
    val batch: Batch? = null,
    val students: List<Student> = emptyList(),
    val selectedDateMillis: Long = currentTimeMillis(),
    /** Only students who are marked; anyone missing here hasn't been marked for the selected date. */
    val attendanceMap: Map<String, AttendanceStatus> = emptyMap(),
    val remarksMap: Map<String, String> = emptyMap(),
    /** False until the selected date's attendance has loaded; saving before that could overwrite it. */
    val isDateLoaded: Boolean = false,
    val existingSessionId: String? = null,
    val saveSuccess: Boolean = false,
    val error: String? = null
) {
    val presentCount: Int
        get() = attendanceMap.values.count { it == AttendanceStatus.PRESENT }
    val absentCount: Int
        get() = attendanceMap.values.count { it == AttendanceStatus.ABSENT }
    val lateCount: Int
        get() = attendanceMap.values.count { it == AttendanceStatus.LATE }
    val totalCount: Int
        get() = students.size
}

enum class HistoryFilter(val label: String) {
    ALL("All"),
    THIS_WEEK("This Week"),
    THIS_MONTH("This Month")
}

data class AttendanceHistoryUiState(
    val isLoading: Boolean = true,
    val batch: Batch? = null,
    val sessions: List<AttendanceSession> = emptyList(),
    val studentNameMap: Map<String, String> = emptyMap(),
    val selectedFilter: HistoryFilter = HistoryFilter.ALL,
    val error: String? = null
) {
    val filteredSessions: List<AttendanceSession>
        get() = when (selectedFilter) {
            HistoryFilter.ALL -> sessions
            HistoryFilter.THIS_WEEK -> {
                val weekAgo = daysAgoMillis(7)
                sessions.filter { it.date >= weekAgo }
            }
            HistoryFilter.THIS_MONTH -> {
                val monthStart = startOfCurrentMonthMillis()
                sessions.filter { it.date >= monthStart }
            }
        }

    val totalSessions: Int
        get() = filteredSessions.size

    val totalPresent: Int
        get() = filteredSessions.sumOf { session ->
            session.records.count { it.status == AttendanceStatus.PRESENT }
        }

    val totalLate: Int
        get() = filteredSessions.sumOf { session ->
            session.records.count { it.status == AttendanceStatus.LATE }
        }

    val totalAbsent: Int
        get() = filteredSessions.sumOf { session ->
            session.records.count { it.status == AttendanceStatus.ABSENT }
        }

    val averageAttendancePercent: Int
        get() {
            val totalRecords = filteredSessions.sumOf { it.records.size }
            if (totalRecords == 0) return 0
            return ((totalPresent + totalLate) * 100) / totalRecords
        }
}

class AttendanceViewModel constructor(
    savedStateHandle: SavedStateHandle? = null,
    private val getCurrentUserProfileUseCase: GetCurrentUserProfileUseCase,
    private val batchRepository: BatchRepository,
    private val studentRepository: StudentRepository,
    private val attendanceRepository: AttendanceRepository,
    private val markAttendanceUseCase: MarkAttendanceUseCase
) : ViewModel() {

    private val _markingState = MutableStateFlow(AttendanceMarkingUiState())
    val markingState: StateFlow<AttendanceMarkingUiState> = _markingState.asStateFlow()

    private val _historyState = MutableStateFlow(AttendanceHistoryUiState())
    val historyState: StateFlow<AttendanceHistoryUiState> = _historyState.asStateFlow()

    private var cachedAcademyId: String? = null
    private var dateJob: Job? = null
    private var markingJob: Job? = null

    init {
        val initialBatchId = savedStateHandle?.get<String>("batchId")
        if (!initialBatchId.isNullOrBlank()) {
            loadBatchForMarking(initialBatchId)
        }
    }

    private suspend fun resolveAcademyId(): String {
        cachedAcademyId?.let { if (it.isNotBlank()) return it }
        val profile = getCurrentUserProfileUseCase().firstOrNull()
        val id = profile?.academyId?.takeIf { it.isNotBlank() } ?: "default_academy"
        cachedAcademyId = id
        return id
    }

    fun loadBatchForMarking(batchId: String) {
        markingJob?.cancel()
        markingJob = viewModelScope.launch {
            _markingState.update { it.copy(isLoading = true, error = null, saveSuccess = false) }
            val academyId = resolveAcademyId()

            val batchResult = batchRepository.getBatch(academyId, batchId)
            val batch = batchResult.getOrNull()
            if (batchResult.isFailure || batch == null) {
                _markingState.update {
                    it.copy(
                        isLoading = false,
                        error = batchResult.exceptionOrNull()?.message ?: "Failed to load batch details."
                    )
                }
                return@launch
            }

            studentRepository.getStudentsByBatch(academyId, batchId)
                .catch { e ->
                    _markingState.update {
                        it.copy(
                            isLoading = false,
                            error = e.message ?: "Failed to load students."
                        )
                    }
                }
                .collect { students ->
                    _markingState.update {
                        it.copy(batch = batch, students = students.sortedBy { s -> s.name.lowercase() })
                    }
                    loadDate(academyId, batchId, _markingState.value.selectedDateMillis)
                    _markingState.update { it.copy(isLoading = false) }
                }
        }
    }

    fun onDateSelected(dateMillis: Long) {
        val batchId = _markingState.value.batch?.id
        _markingState.update {
            it.copy(
                selectedDateMillis = dateMillis,
                attendanceMap = emptyMap(),
                remarksMap = emptyMap(),
                existingSessionId = null,
                isDateLoaded = false,
                saveSuccess = false,
                error = null
            )
        }
        if (batchId == null) return
        dateJob?.cancel()
        dateJob = viewModelScope.launch { loadDate(resolveAcademyId(), batchId, dateMillis) }
    }

    private suspend fun loadDate(academyId: String, batchId: String, dateMillis: Long) {
        val result = attendanceRepository.getSessionForDate(academyId, batchId, dateMillis)
        // A newer date may have been picked while this one was loading.
        if (_markingState.value.selectedDateMillis != dateMillis) return
        result
            .onSuccess { session ->
                _markingState.update {
                    it.copy(
                        attendanceMap = session.records.associate { r -> r.studentId to r.status },
                        remarksMap = session.records.associate { r -> r.studentId to r.remarks },
                        existingSessionId = session.id.ifBlank { null },
                        isDateLoaded = true
                    )
                }
            }
            .onFailure { e ->
                _markingState.update {
                    it.copy(
                        isDateLoaded = false,
                        error = "Couldn't load attendance for this date. ${e.message.orEmpty()}".trim()
                    )
                }
            }
    }

    fun markStudentStatus(studentId: String, status: AttendanceStatus) {
        _markingState.update { state ->
            state.copy(
                attendanceMap = state.attendanceMap.toMutableMap().apply {
                    put(studentId, status)
                },
                saveSuccess = false
            )
        }
    }

    fun markAll(status: AttendanceStatus) {
        _markingState.update { state ->
            val updated = state.students.associate { it.id to status }
            state.copy(attendanceMap = updated, saveSuccess = false)
        }
    }

    fun markRemainingAbsent() {
        _markingState.update { state ->
            val updated = state.attendanceMap.toMutableMap()
            state.students.forEach { student ->
                if (updated[student.id] == null) updated[student.id] = AttendanceStatus.ABSENT
            }
            state.copy(attendanceMap = updated, saveSuccess = false)
        }
    }

    fun saveAttendance() {
        val currentState = _markingState.value
        val batch = currentState.batch ?: return
        if (currentState.students.isEmpty() || currentState.isSaving) return
        if (!currentState.isDateLoaded) {
            _markingState.update {
                it.copy(error = "This date's attendance hasn't loaded yet. Pick the date again to retry.")
            }
            return
        }
        if (currentState.attendanceMap.isEmpty()) {
            _markingState.update { it.copy(error = "Mark at least one student before saving.") }
            return
        }

        viewModelScope.launch {
            _markingState.update { it.copy(isSaving = true, error = null, saveSuccess = false) }
            val academyId = resolveAcademyId()
            if (academyId == null) {
                _markingState.update {
                    it.copy(isSaving = false, error = "Unable to resolve academy ID.")
                }
                return@launch
            }

            // Students nobody marked stay unmarked instead of being counted as present.
            val records = currentState.students.mapNotNull { student ->
                currentState.attendanceMap[student.id]?.let { status ->
                    AttendanceRecord(
                        studentId = student.id,
                        status = status,
                        remarks = currentState.remarksMap[student.id].orEmpty()
                    )
                }
            }

            val session = AttendanceSession(
                id = currentState.existingSessionId.orEmpty(),
                batchId = batch.id,
                date = currentState.selectedDateMillis,
                records = records
            )

            val result = markAttendanceUseCase(academyId, session)
            if (result.isSuccess) {
                val savedId = result.getOrNull() ?: currentState.existingSessionId
                _markingState.update {
                    it.copy(
                        isSaving = false,
                        existingSessionId = savedId,
                        saveSuccess = true,
                        error = null
                    )
                }
            } else {
                _markingState.update {
                    it.copy(
                        isSaving = false,
                        error = result.exceptionOrNull()?.message ?: "Failed to save attendance."
                    )
                }
            }
        }
    }

    fun clearSaveSuccess() {
        _markingState.update { it.copy(saveSuccess = false) }
    }

    fun clearMarkingError() {
        _markingState.update { it.copy(error = null) }
    }

    fun loadAttendanceHistory(batchId: String) {
        viewModelScope.launch {
            _historyState.update { it.copy(isLoading = true, error = null) }
            val academyId = resolveAcademyId()
            if (academyId == null) {
                _historyState.update {
                    it.copy(isLoading = false, error = "Unable to load academy profile. Please sign in again.")
                }
                return@launch
            }

            val batch = batchRepository.getBatch(academyId, batchId).getOrNull()

            combine(
                attendanceRepository.getAttendanceSessions(academyId, batchId),
                studentRepository.getStudentsByBatch(academyId, batchId)
            ) { sessions, students ->
                sessions to students
            }
                .catch { e ->
                    _historyState.update {
                        it.copy(
                            isLoading = false,
                            error = e.message ?: "Failed to load attendance history."
                        )
                    }
                }
                .collect { (sessions, students) ->
                    val sortedSessions = sessions.sortedByDescending { it.date }
                    val nameMap = students.associate { it.id to it.name }
                    _historyState.update {
                        it.copy(
                            isLoading = false,
                            batch = batch,
                            sessions = sortedSessions,
                            studentNameMap = nameMap,
                            error = null
                        )
                    }
                }
        }
    }

    fun setHistoryFilter(filter: HistoryFilter) {
        _historyState.update { it.copy(selectedFilter = filter) }
    }
}
