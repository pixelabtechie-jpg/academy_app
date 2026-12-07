package com.academymanager.app.presentation.attendance

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.academymanager.app.domain.model.AttendanceRecord
import com.academymanager.app.domain.model.AttendanceSession
import com.academymanager.app.domain.model.AttendanceStatus
import com.academymanager.app.domain.model.Batch
import com.academymanager.app.domain.model.Student
import com.academymanager.app.domain.repository.AttendanceRepository
import com.academymanager.app.domain.repository.BatchRepository
import com.academymanager.app.domain.repository.StudentRepository
import com.academymanager.app.domain.usecase.GetCurrentUserProfileUseCase
import com.academymanager.app.domain.usecase.MarkAttendanceUseCase
import com.google.firebase.Timestamp
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.Calendar
import java.util.Date
import javax.inject.Inject

data class AttendanceMarkingUiState(
    val isLoading: Boolean = true,
    val isSaving: Boolean = false,
    val batch: Batch? = null,
    val students: List<Student> = emptyList(),
    val selectedDateMillis: Long = System.currentTimeMillis(),
    val attendanceMap: Map<String, AttendanceStatus> = emptyMap(),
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
        get() {
            val now = Calendar.getInstance()
            return when (selectedFilter) {
                HistoryFilter.ALL -> sessions
                HistoryFilter.THIS_WEEK -> {
                    val weekAgo = (now.clone() as Calendar).apply {
                        add(Calendar.DAY_OF_YEAR, -7)
                    }.timeInMillis
                    sessions.filter { it.date.toDate().time >= weekAgo }
                }
                HistoryFilter.THIS_MONTH -> {
                    val monthStart = (now.clone() as Calendar).apply {
                        set(Calendar.DAY_OF_MONTH, 1)
                        set(Calendar.HOUR_OF_DAY, 0)
                        set(Calendar.MINUTE, 0)
                        set(Calendar.SECOND, 0)
                        set(Calendar.MILLISECOND, 0)
                    }.timeInMillis
                    sessions.filter { it.date.toDate().time >= monthStart }
                }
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

@HiltViewModel
class AttendanceViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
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
    private var cachedSessions: List<AttendanceSession> = emptyList()
    private var markingJob: Job? = null

    init {
        val initialBatchId = savedStateHandle.get<String>("batchId")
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
                        error = batchResult.exceptionOrNull()?.localizedMessage ?: "Failed to load batch details."
                    )
                }
                return@launch
            }

            combine(
                studentRepository.getStudentsByBatch(academyId, batchId),
                attendanceRepository.getAttendanceSessions(academyId, batchId)
            ) { students, sessions ->
                students to sessions
            }
                .catch { e ->
                    _markingState.update {
                        it.copy(
                            isLoading = false,
                            error = e.localizedMessage ?: "Failed to load students."
                        )
                    }
                }
                .collect { (students, sessions) ->
                    cachedSessions = sessions
                    val sortedStudents = students.sortedBy { it.name.lowercase() }
                    val selectedDate = _markingState.value.selectedDateMillis
                    val existingSession = findSessionForDate(sessions, selectedDate)
                    val initialMap = buildAttendanceMap(sortedStudents, existingSession)

                    _markingState.update {
                        it.copy(
                            isLoading = false,
                            batch = batch,
                            students = sortedStudents,
                            attendanceMap = initialMap,
                            existingSessionId = existingSession?.id,
                            error = null
                        )
                    }
                }
        }
    }

    fun onDateSelected(dateMillis: Long) {
        val students = _markingState.value.students
        val existingSession = findSessionForDate(cachedSessions, dateMillis)
        val updatedMap = buildAttendanceMap(students, existingSession)

        _markingState.update {
            it.copy(
                selectedDateMillis = dateMillis,
                attendanceMap = updatedMap,
                existingSessionId = existingSession?.id,
                saveSuccess = false
            )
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
                val current = updated[student.id]
                if (current == null || current == AttendanceStatus.ABSENT) {
                    updated[student.id] = AttendanceStatus.ABSENT
                }
            }
            state.copy(attendanceMap = updated, saveSuccess = false)
        }
    }

    fun saveAttendance() {
        val currentState = _markingState.value
        val batch = currentState.batch ?: return
        if (currentState.students.isEmpty() || currentState.isSaving) return

        viewModelScope.launch {
            _markingState.update { it.copy(isSaving = true, error = null, saveSuccess = false) }
            val academyId = resolveAcademyId()
            if (academyId == null) {
                _markingState.update {
                    it.copy(isSaving = false, error = "Unable to resolve academy ID.")
                }
                return@launch
            }

            val records = currentState.students.map { student ->
                AttendanceRecord(
                    studentId = student.id,
                    status = currentState.attendanceMap[student.id] ?: AttendanceStatus.PRESENT
                )
            }

            val session = AttendanceSession(
                id = currentState.existingSessionId.orEmpty(),
                batchId = batch.id,
                date = Timestamp(Date(currentState.selectedDateMillis)),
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
                        error = result.exceptionOrNull()?.localizedMessage ?: "Failed to save attendance."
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
                            error = e.localizedMessage ?: "Failed to load attendance history."
                        )
                    }
                }
                .collect { (sessions, students) ->
                    val sortedSessions = sessions.sortedByDescending { it.date.toDate().time }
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

    private fun findSessionForDate(
        sessions: List<AttendanceSession>,
        targetMillis: Long
    ): AttendanceSession? {
        val targetCal = Calendar.getInstance().apply { timeInMillis = targetMillis }
        return sessions.firstOrNull { session ->
            val sessionCal = Calendar.getInstance().apply { time = session.date.toDate() }
            targetCal.get(Calendar.YEAR) == sessionCal.get(Calendar.YEAR) &&
                targetCal.get(Calendar.DAY_OF_YEAR) == sessionCal.get(Calendar.DAY_OF_YEAR)
        }
    }

    private fun buildAttendanceMap(
        students: List<Student>,
        existingSession: AttendanceSession?
    ): Map<String, AttendanceStatus> {
        val existingRecords = existingSession?.records?.associate { it.studentId to it.status }.orEmpty()
        return students.mapNotNull { student ->
            existingRecords[student.id]?.let { student.id to it }
        }.toMap()
    }
}
