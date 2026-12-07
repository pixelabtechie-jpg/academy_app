package com.academymanager.data.repository

import com.academymanager.data.remote.FirebaseDataSource
import com.academymanager.domain.model.Student
import com.academymanager.domain.repository.StudentRepository
import com.google.firebase.Timestamp
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class StudentRepositoryImpl @Inject constructor(
    private val firebaseDataSource: FirebaseDataSource
) : StudentRepository {

    override fun getStudents(academyId: String): Flow<List<Student>> = flow {
        val data = firebaseDataSource.getStudents(academyId)
        emit(data.map { it.toStudent() })
    }

    override suspend fun getStudent(academyId: String, studentId: String): Result<Student> {
        return try {
            val data = firebaseDataSource.getStudent(academyId, studentId)
                ?: return Result.failure(Exception("Student not found"))
            Result.success(data.toStudent())
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun addStudent(student: Student): Result<String> {
        return try {
            val data = student.toMap()
            val id = firebaseDataSource.addStudent(student.academyId, data)
            Result.success(id)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun updateStudent(student: Student): Result<Unit> {
        return try {
            firebaseDataSource.updateStudent(student.academyId, student.id, student.toMap())
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun deleteStudent(academyId: String, studentId: String): Result<Unit> {
        return try {
            firebaseDataSource.deleteStudent(academyId, studentId)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override fun getStudentsByBatch(academyId: String, batchId: String): Flow<List<Student>> = flow {
        val data = firebaseDataSource.getStudents(academyId)
        emit(data.map { it.toStudent() }.filter { it.batchIds.contains(batchId) })
    }

    @Suppress("UNCHECKED_CAST")
    private fun Map<String, Any?>.toStudent(): Student = Student(
        id = this["id"] as? String ?: "",
        academyId = this["academyId"] as? String ?: "",
        name = this["name"] as? String ?: "",
        phone = this["phone"] as? String ?: "",
        dob = this["dob"] as? String ?: "",
        photoUrl = this["photoUrl"] as? String ?: "",
        batchIds = (this["batchIds"] as? List<String>) ?: emptyList(),
        emergencyContact = this["emergencyContact"] as? String ?: "",
        joinDate = (this["joinDate"] as? Timestamp)?.toDate()?.time
            ?: (this["joinDate"] as? Number)?.toLong()
            ?: System.currentTimeMillis()
    )

    private fun Student.toMap(): Map<String, Any> = mapOf(
        "academyId" to academyId,
        "name" to name,
        "phone" to phone,
        "dob" to dob,
        "photoUrl" to photoUrl,
        "batchIds" to batchIds,
        "emergencyContact" to emergencyContact,
        "joinDate" to Timestamp(java.util.Date(joinDate))
    )
}
