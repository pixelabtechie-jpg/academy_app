package com.academymanager.domain.repository

import com.academymanager.domain.model.Student
import kotlinx.coroutines.flow.Flow
import com.academymanager.domain.model.CreatedStudent

interface StudentRepository {
    fun getStudents(academyId: String): Flow<List<Student>>
    suspend fun getStudent(academyId: String, studentId: String): Result<Student>
    suspend fun addStudent(student: Student): Result<CreatedStudent>
    suspend fun updateStudent(student: Student): Result<Unit>
    suspend fun deleteStudent(academyId: String, studentId: String): Result<Unit>
    fun getStudentsByBatch(academyId: String, batchId: String): Flow<List<Student>>
}
