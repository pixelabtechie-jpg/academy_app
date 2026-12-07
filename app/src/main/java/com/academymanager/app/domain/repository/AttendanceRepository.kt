package com.academymanager.app.domain.repository

import com.academymanager.app.domain.model.AttendanceSession
import kotlinx.coroutines.flow.Flow

interface AttendanceRepository {
    fun getAttendanceSessions(academyId: String, batchId: String): Flow<List<AttendanceSession>>
    suspend fun getSession(academyId: String, sessionId: String): Result<AttendanceSession>
    suspend fun saveSession(academyId: String, session: AttendanceSession): Result<String>
    suspend fun updateSession(academyId: String, session: AttendanceSession): Result<Unit>
    fun getStudentAttendanceHistory(academyId: String, studentId: String): Flow<List<AttendanceSession>>
}
