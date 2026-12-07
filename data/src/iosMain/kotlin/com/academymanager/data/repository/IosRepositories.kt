package com.academymanager.data.repository

import com.academymanager.core.common.randomUuid
import com.academymanager.domain.model.AppNotification
import com.academymanager.domain.model.AttendanceSession
import com.academymanager.domain.model.Batch
import com.academymanager.domain.model.Coach
import com.academymanager.domain.model.FeeInvoice
import com.academymanager.domain.model.FeeStatus
import com.academymanager.domain.model.Student
import com.academymanager.domain.model.UserProfile
import com.academymanager.domain.model.UserRole
import com.academymanager.domain.repository.AttendanceRepository
import com.academymanager.domain.repository.AuthRepository
import com.academymanager.domain.repository.BatchRepository
import com.academymanager.domain.repository.CoachRepository
import com.academymanager.domain.repository.FeeRepository
import com.academymanager.domain.repository.NotificationRepository
import com.academymanager.domain.repository.OperationsRepository
import com.academymanager.domain.repository.OtpEvent
import com.academymanager.domain.repository.StudentRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map

class IosAuthRepository : AuthRepository {
    private val currentProfile = MutableStateFlow<UserProfile?>(null)

    override fun getCurrentUser(): Flow<UserProfile?> = currentProfile

    override suspend fun signInWithEmailAndPassword(email: String, password: String): Result<UserProfile?> {
        val role = if (email.contains("coach", ignoreCase = true)) UserRole.COACH else UserRole.OWNER
        val profile = UserProfile(uid = "ios_user", role = role, academyId = "default_academy")
        currentProfile.value = profile
        return Result.success(profile)
    }

    override suspend fun signInWithPhoneCredential(verificationId: String, otp: String): Result<UserProfile> {
        val profile = UserProfile(uid = "ios_user", role = UserRole.OWNER, academyId = "default_academy")
        currentProfile.value = profile
        return Result.success(profile)
    }

    override suspend fun sendOtp(phoneNumber: String): Result<String> = Result.success(phoneNumber)

    override fun sendPhoneOtp(phoneNumber: String, activityRef: Any, isResend: Boolean): Flow<OtpEvent> =
        flowOf(OtpEvent.CodeSent("ios_mock_verification_id"))

    override suspend fun submitAcademyEnquiry(enquiry: Map<String, Any>): Result<Unit> = Result.success(Unit)

    override suspend fun signOut() {
        currentProfile.value = null
    }

    override suspend fun getUserProfile(uid: String): Result<UserProfile> =
        Result.success(currentProfile.value ?: UserProfile(uid = uid, role = UserRole.OWNER, academyId = "default_academy"))

    override suspend fun saveUserProfile(profile: UserProfile): Result<Unit> {
        currentProfile.value = profile
        return Result.success(Unit)
    }

    override fun isLoggedIn(): Boolean = currentProfile.value != null

    override fun getCurrentUid(): String? = currentProfile.value?.uid
}

class IosStudentRepository : StudentRepository {
    private val students = MutableStateFlow<List<Student>>(emptyList())
    override fun getStudents(academyId: String): Flow<List<Student>> = students
    override suspend fun getStudent(academyId: String, studentId: String): Result<Student> =
        students.value.firstOrNull { it.id == studentId }?.let { Result.success(it) }
            ?: Result.failure(NoSuchElementException("Student not found"))
    override suspend fun addStudent(student: Student): Result<String> {
        val id = student.id.ifBlank { randomUuid() }
        students.value = students.value + student.copy(id = id)
        return Result.success(id)
    }
    override suspend fun updateStudent(student: Student): Result<Unit> {
        students.value = students.value.map { if (it.id == student.id) student else it }
        return Result.success(Unit)
    }
    override suspend fun deleteStudent(academyId: String, studentId: String): Result<Unit> {
        students.value = students.value.filterNot { it.id == studentId }
        return Result.success(Unit)
    }
    override fun getStudentsByBatch(academyId: String, batchId: String): Flow<List<Student>> =
        students.map { list -> list.filter { it.batchIds.contains(batchId) } }
}

class IosBatchRepository : BatchRepository {
    private val batches = MutableStateFlow<List<Batch>>(emptyList())
    override fun getBatches(academyId: String): Flow<List<Batch>> = batches
    override suspend fun getBatch(academyId: String, batchId: String): Result<Batch> =
        batches.value.firstOrNull { it.id == batchId }?.let { Result.success(it) }
            ?: Result.failure(NoSuchElementException("Batch not found"))
    override suspend fun addBatch(batch: Batch): Result<String> {
        val id = batch.id.ifBlank { randomUuid() }
        batches.value = batches.value + batch.copy(id = id)
        return Result.success(id)
    }
    override suspend fun updateBatch(batch: Batch): Result<Unit> {
        batches.value = batches.value.map { if (it.id == batch.id) batch else it }
        return Result.success(Unit)
    }
    override suspend fun deleteBatch(academyId: String, batchId: String): Result<Unit> {
        batches.value = batches.value.filterNot { it.id == batchId }
        return Result.success(Unit)
    }
}

class IosAttendanceRepository : AttendanceRepository {
    private val sessions = MutableStateFlow<List<AttendanceSession>>(emptyList())
    override fun getSessionsByBatch(academyId: String, batchId: String): Flow<List<AttendanceSession>> =
        sessions.map { list -> list.filter { it.batchId == batchId } }
    override suspend fun saveSession(academyId: String, session: AttendanceSession): Result<String> {
        val id = session.id.ifBlank { randomUuid() }
        sessions.value = sessions.value + session.copy(id = id)
        return Result.success(id)
    }
    override suspend fun updateSession(academyId: String, session: AttendanceSession): Result<Unit> {
        sessions.value = sessions.value.map { if (it.id == session.id) session else it }
        return Result.success(Unit)
    }
    override fun getStudentAttendanceHistory(academyId: String, studentId: String): Flow<List<AttendanceSession>> =
        sessions.map { list -> list.filter { s -> s.records.any { it.studentId == studentId } } }
}

class IosFeeRepository : FeeRepository {
    private val invoices = MutableStateFlow<List<FeeInvoice>>(emptyList())
    override fun getFeeInvoices(academyId: String): Flow<List<FeeInvoice>> = invoices
    override fun getFeeInvoicesByStatus(academyId: String, status: FeeStatus): Flow<List<FeeInvoice>> =
        invoices.map { list -> list.filter { it.status == status } }
    override fun getFeeInvoicesByStudent(academyId: String, studentId: String): Flow<List<FeeInvoice>> =
        invoices.map { list -> list.filter { it.studentId == studentId } }
    override suspend fun getFeeInvoice(academyId: String, feeId: String): Result<FeeInvoice> =
        invoices.value.firstOrNull { it.id == feeId }?.let { Result.success(it) }
            ?: Result.failure(NoSuchElementException("Invoice not found"))
    override suspend fun createFeeInvoice(invoice: FeeInvoice): Result<String> {
        val id = invoice.id.ifBlank { randomUuid() }
        invoices.value = invoices.value + invoice.copy(id = id)
        return Result.success(id)
    }
    override suspend fun markAsPaid(academyId: String, feeId: String): Result<Unit> {
        invoices.value = invoices.value.map {
            if (it.id == feeId) it.copy(status = FeeStatus.PAID) else it
        }
        return Result.success(Unit)
    }
}

class IosCoachRepository : CoachRepository {
    private val coaches = MutableStateFlow<List<Coach>>(emptyList())
    override fun getCoaches(academyId: String): Flow<List<Coach>> = coaches
    override suspend fun addCoach(coach: Coach): Result<String> {
        val id = coach.id.ifBlank { randomUuid() }
        coaches.value = coaches.value + coach.copy(id = id)
        return Result.success(id)
    }
    override suspend fun updateCoach(coach: Coach): Result<Unit> {
        coaches.value = coaches.value.map { if (it.id == coach.id) coach else it }
        return Result.success(Unit)
    }
    override suspend fun deleteCoach(academyId: String, coachId: String): Result<Unit> {
        coaches.value = coaches.value.filterNot { it.id == coachId }
        return Result.success(Unit)
    }
}

class IosNotificationRepository : NotificationRepository {
    private val notifications = MutableStateFlow<List<AppNotification>>(emptyList())
    override fun getNotifications(academyId: String): Flow<List<AppNotification>> = notifications
    override suspend fun sendNotification(notification: AppNotification): Result<String> {
        val id = notification.id.ifBlank { randomUuid() }
        notifications.value = notifications.value + notification.copy(id = id)
        return Result.success(id)
    }
    override suspend fun deleteNotification(academyId: String, notificationId: String): Result<Unit> {
        notifications.value = notifications.value.filterNot { it.id == notificationId }
        return Result.success(Unit)
    }
}

class IosOperationsRepository : OperationsRepository {
    private val collections = mutableMapOf<String, MutableList<Map<String, Any?>>>()
    override suspend fun saveAcademySettings(academyId: String, settings: Map<String, Any>): Result<Unit> =
        Result.success(Unit)
    override suspend fun getCollectionItems(academyId: String, collection: String): Result<List<Map<String, Any?>>> =
        Result.success(collections["$academyId/$collection"].orEmpty())
    override suspend fun addCollectionItem(academyId: String, collection: String, item: Map<String, Any>): Result<String> {
        val id = randomUuid()
        val list = collections.getOrPut("$academyId/$collection") { mutableListOf() }
        list.add(item.toMutableMap<String, Any?>().apply { put("id", id) })
        return Result.success(id)
    }
    override suspend fun updateCollectionItem(academyId: String, collection: String, id: String, item: Map<String, Any>): Result<Unit> =
        Result.success(Unit)
    override suspend fun deleteCollectionItem(academyId: String, collection: String, id: String): Result<Unit> {
        collections["$academyId/$collection"]?.removeAll { it["id"] == id }
        return Result.success(Unit)
    }
}
