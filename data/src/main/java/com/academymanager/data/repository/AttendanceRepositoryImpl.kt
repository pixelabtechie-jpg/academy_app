package com.academymanager.data.repository

import com.academymanager.data.remote.FirebaseDataSource
import com.academymanager.domain.model.AttendanceRecord
import com.academymanager.domain.model.AttendanceSession
import com.academymanager.domain.model.AttendanceStatus
import com.academymanager.domain.repository.AttendanceRepository
import com.google.firebase.Timestamp
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AttendanceRepositoryImpl @Inject constructor(
    private val firebaseDataSource: FirebaseDataSource
) : AttendanceRepository {

    override fun getAttendanceSessions(academyId: String, batchId: String): Flow<List<AttendanceSession>> = flow {
        val data = firebaseDataSource.getAttendanceSessions(academyId, batchId)
        emit(data.map { it.toSession() })
    }

    override suspend fun getSession(academyId: String, sessionId: String): Result<AttendanceSession> {
        return try {
            val data = firebaseDataSource.getAttendanceSession(academyId, sessionId)
                ?: return Result.failure(Exception("Session not found"))
            Result.success(data.toSession())
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun saveSession(academyId: String, session: AttendanceSession): Result<String> {
        return try {
            val id = firebaseDataSource.saveAttendanceSession(academyId, session.toMap())
            Result.success(id)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun updateSession(academyId: String, session: AttendanceSession): Result<Unit> {
        return try {
            firebaseDataSource.updateAttendanceSession(academyId, session.id, session.toMap())
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override fun getStudentAttendanceHistory(academyId: String, studentId: String): Flow<List<AttendanceSession>> = flow {
        // For a real implementation, query all sessions and filter by studentId in records
        emit(emptyList())
    }

    @Suppress("UNCHECKED_CAST")
    private fun Map<String, Any?>.toSession(): AttendanceSession {
        val recordsList = (this["records"] as? List<Map<String, Any?>>) ?: emptyList()
        return AttendanceSession(
            id = this["id"] as? String ?: "",
            batchId = this["batchId"] as? String ?: "",
            date = (this["date"] as? Timestamp)?.toDate()?.time
                ?: (this["date"] as? Number)?.toLong()
                ?: System.currentTimeMillis(),
            records = recordsList.map { r ->
                AttendanceRecord(
                    studentId = r["studentId"] as? String ?: "",
                    status = AttendanceStatus.valueOf(r["status"] as? String ?: "ABSENT")
                )
            }
        )
    }

    private fun AttendanceSession.toMap(): Map<String, Any> = mapOf(
        "batchId" to batchId,
        "date" to Timestamp(java.util.Date(date)),
        "records" to records.map { mapOf("studentId" to it.studentId, "status" to it.status.name) }
    )
}
