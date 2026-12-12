package com.academymanager.data.repository

import com.academymanager.core.common.currentTimeMillis
import com.academymanager.core.common.epochMillisForDate
import com.academymanager.core.common.toFormattedDate
import com.academymanager.data.remote.AcademyApiClient
import com.academymanager.data.remote.TokenStore
import com.academymanager.data.remote.dto.ApiResponse
import com.academymanager.data.remote.dto.AttendanceDto
import com.academymanager.data.remote.dto.BatchAttendanceSheetDto
import com.academymanager.data.remote.dto.BatchDto
import com.academymanager.data.remote.dto.CoachDto
import com.academymanager.data.remote.dto.CreateBatchDto
import com.academymanager.data.remote.dto.CreateCoachDto
import com.academymanager.data.remote.dto.CreateFeeDto
import com.academymanager.data.remote.dto.CreateNotificationDto
import com.academymanager.data.remote.dto.FeeDto
import com.academymanager.data.remote.dto.LoginRequestDto
import com.academymanager.data.remote.dto.LoginResponseDto
import com.academymanager.data.remote.dto.MarkAttendanceItemDto
import com.academymanager.data.remote.dto.MarkAttendanceRequestDto
import com.academymanager.data.remote.dto.NotificationDto
import com.academymanager.data.remote.dto.PagedResponse
import com.academymanager.data.remote.dto.RecordPaymentDto
import com.academymanager.data.remote.dto.StudentAttendanceHistoryDto
import com.academymanager.data.remote.dto.StudentDto
import com.academymanager.data.remote.dto.StudentUpsertDto
import com.academymanager.data.remote.dto.UpdateFeeDto
import com.academymanager.data.remote.dto.UserResponseDto
import com.academymanager.domain.model.AppNotification
import com.academymanager.domain.model.AttendanceRecord
import com.academymanager.domain.model.AttendanceSession
import com.academymanager.domain.model.AttendanceStatus
import com.academymanager.domain.model.Batch
import com.academymanager.domain.model.BatchSchedule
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
import io.ktor.client.call.body
import io.ktor.client.request.delete
import io.ktor.client.request.get
import io.ktor.client.request.parameter
import io.ktor.client.request.post
import io.ktor.client.request.put
import io.ktor.client.request.setBody
import io.ktor.http.HttpStatusCode
import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.datetime.DayOfWeek
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.booleanOrNull
import kotlinx.serialization.json.doubleOrNull
import kotlinx.serialization.json.longOrNull

private fun parseRole(role: String?): UserRole = when (role?.trim()?.uppercase()?.removePrefix("ROLE_")) {
    "OWNER", "ACADEMY_OWNER", "ACADEMIC_ADMIN", "ACADEMY_ADMIN", "ADMIN", "SUPER_ADMIN" -> UserRole.OWNER
    "COACH", "HEAD_COACH", "ASSISTANT_COACH" -> UserRole.COACH
    "STUDENT" -> UserRole.STUDENT
    "PARENT" -> UserRole.PARENT
    else -> UserRole.PARENT
}

private fun JsonElement.toAnyOrNull(): Any? = when (this) {
    is JsonNull -> null
    is JsonPrimitive -> when {
        isString -> content
        booleanOrNull != null -> booleanOrNull
        longOrNull != null -> longOrNull
        doubleOrNull != null -> doubleOrNull
        else -> content
    }
    is JsonArray -> map { it.toAnyOrNull() }
    is JsonObject -> mapValues { it.value.toAnyOrNull() }
}

private fun Map<String, Any>.toJsonObject(): JsonObject = JsonObject(
    mapValues { (_, v) -> v.toJsonElement() }
)

private fun Any?.toJsonElement(): JsonElement = when (this) {
    null -> JsonNull
    is String -> JsonPrimitive(this)
    is Number -> JsonPrimitive(this)
    is Boolean -> JsonPrimitive(this)
    is Iterable<*> -> JsonArray(map { it.toJsonElement() })
    is Map<*, *> -> JsonObject(entries.associate { (k, v) -> k.toString() to v.toJsonElement() })
    else -> JsonPrimitive(toString())
}

class ApiAuthRepository(
    private val api: AcademyApiClient,
    private val tokenStore: TokenStore
) : AuthRepository {

    override fun getCurrentUser(): Flow<UserProfile?> = flow {
        val uid = tokenStore.getUserId()
        val token = tokenStore.getAccessToken()
        if (uid == null || token.isNullOrBlank()) {
            emit(null)
            return@flow
        }
        val profile = getUserProfile(uid).getOrNull()
        if (profile != null) {
            emit(profile)
        } else if (!tokenStore.getAccessToken().isNullOrBlank()) {
            emit(
                UserProfile(
                    uid = uid,
                    role = parseRole(tokenStore.getRole()),
                    academyId = tokenStore.getAcademyId().orEmpty().ifBlank { "default_academy" }
                )
            )
        } else {
            emit(null)
        }
    }

    override suspend fun signInWithEmailAndPassword(
        email: String,
        password: String
    ): Result<UserProfile?> = runCatching {
        val resp: ApiResponse<LoginResponseDto> = api.requireSuccess(
            api.http.post("/api/v1/auth/login") {
                setBody(LoginRequestDto(identifier = email, email = null, password = password))
            }
        ).body()
        if (!resp.success || resp.data == null) {
            error(resp.message ?: "Login failed")
        }
        val login = resp.data
        val rawRole = (login.user.primaryRole ?: login.user.role)?.trim()?.uppercase()?.removePrefix("ROLE_")
        if (rawRole == "SUPER_ADMIN") {
            tokenStore.clear()
            api.clearCaches()
            error("Super Admin accounts are not supported in the mobile app. Please sign in as an Academy Owner or Coach.")
        }
        val role = parseRole(rawRole)
        val academyId = login.user.academyId.orEmpty().ifBlank { "default_academy" }
        tokenStore.saveSession(
            accessToken = login.accessToken,
            userId = login.user.id,
            role = role.name,
            academyId = academyId
        )
        UserProfile(
            uid = login.user.id,
            role = role,
            academyId = academyId
        )
    }

    override suspend fun signInWithPhoneCredential(verificationId: String, otp: String): Result<UserProfile> =
        Result.failure(UnsupportedOperationException("Phone OTP endpoints are not available on backend; use email/password login."))

    override suspend fun sendOtp(phoneNumber: String): Result<String> =
        Result.failure(UnsupportedOperationException("Phone OTP endpoints are not available on backend."))

    override fun sendPhoneOtp(phoneNumber: String, activityRef: Any, isResend: Boolean): Flow<OtpEvent> =
        flowOf(OtpEvent.Error("Phone OTP endpoints are not available on backend; use email/password login."))

    // Note: the backend only accepts this with a logged-in user; there is no public enquiry endpoint yet.
    override suspend fun submitAcademyEnquiry(enquiry: Map<String, Any>): Result<Unit> = runCatching {
        val response = api.http.post("/api/v1/enquiries") {
            setBody(enquiry.toJsonObject())
        }
        if (response.status == HttpStatusCode.Unauthorized || response.status == HttpStatusCode.Forbidden) {
            error("Online enquiries aren't available yet. Please call or email us instead.")
        }
        api.requireSuccess(response)
        Unit
    }

    override suspend fun signOut() {
        runCatching { api.http.post("/api/v1/auth/logout") }
        api.clearCaches()
        tokenStore.clear()
    }

    override suspend fun getUserProfile(uid: String): Result<UserProfile> = runCatching {
        val resp: ApiResponse<UserResponseDto> = api.http.get("/api/v1/auth/me").body()
        val user = resp.data ?: error(resp.message ?: "Profile not found")
        UserProfile(
            uid = user.id.ifBlank { uid },
            role = parseRole(user.primaryRole ?: user.role),
            academyId = user.academyId.orEmpty().ifBlank { "default_academy" }
        )
    }

    override suspend fun saveUserProfile(profile: UserProfile): Result<Unit> = runCatching {
        tokenStore.saveSession(
            accessToken = tokenStore.getAccessToken().orEmpty(),
            userId = profile.uid,
            role = profile.role.name,
            academyId = profile.academyId
        )
    }

    override fun isLoggedIn(): Boolean = !tokenStore.getAccessToken().isNullOrBlank()

    override fun getCurrentUid(): String? = tokenStore.getUserId()
}

class ApiStudentRepository(
    private val api: AcademyApiClient
) : StudentRepository {

    private val refreshTrigger = MutableSharedFlow<Unit>(
        replay = 1,
        onBufferOverflow = BufferOverflow.DROP_OLDEST
    ).apply { tryEmit(Unit) }

    override fun getStudents(academyId: String): Flow<List<Student>> = refreshTrigger.map {
        runCatching {
            val resp: ApiResponse<PagedResponse<StudentDto>> = api.http.get("/api/v1/students") {
                parameter("page", 0)
                parameter("size", 200)
            }.body()
            val batches = fetchBatches()
            resp.data?.items.orEmpty().map { it.toDomain(academyId, batches) }
        }.getOrDefault(emptyList())
    }

    override suspend fun getStudent(academyId: String, studentId: String): Result<Student> = runCatching {
        val resp: ApiResponse<StudentDto> = api.requireSuccess(
            api.http.get("/api/v1/students/$studentId")
        ).body()
        resp.data?.toDomain(academyId, fetchBatches()) ?: error(resp.message ?: "Student not found")
    }

    private val uuidRegex = Regex("^[0-9a-fA-F]{8}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{12}$")
    private val isoDateRegex = Regex("^\\d{4}-\\d{2}-\\d{2}")

    /** Accepts dd/MM/yyyy, dd-MM-yyyy or yyyy-MM-dd; returns yyyy-MM-dd for the backend. */
    private fun normalizeDateOrNull(raw: String): String? {
        val trimmed = raw.trim()
        if (trimmed.isBlank()) return null
        if (Regex("^\\d{4}-\\d{2}-\\d{2}$").matches(trimmed)) return trimmed
        val parts = trimmed.split("/", "-")
        if (parts.size == 3 && parts[2].length == 4) {
            return "${parts[2]}-${parts[1].padStart(2, '0')}-${parts[0].padStart(2, '0')}"
        }
        return null
    }

    /** yyyy-MM-dd (or an ISO instant) -> dd/MM/yyyy for the form. */
    private fun isoToDisplayDate(raw: String?): String {
        val iso = raw?.trim()?.takeIf { isoDateRegex.containsMatchIn(it) }?.take(10) ?: return raw.orEmpty()
        val (y, m, d) = iso.split("-")
        return "$d/$m/$y"
    }

    private fun isoToEpochMillis(raw: String?): Long? {
        val iso = raw?.trim()?.takeIf { isoDateRegex.containsMatchIn(it) }?.take(10) ?: return null
        val (y, m, d) = iso.split("-").map { it.toIntOrNull() ?: return null }
        return runCatching { epochMillisForDate(y, m, d) }.getOrNull()
    }

    private suspend fun fetchBatches(): List<BatchDto> = runCatching {
        api.http.get("/api/v1/batches") { parameter("size", 200) }
            .body<ApiResponse<PagedResponse<BatchDto>>>().data?.items.orEmpty()
    }.getOrDefault(emptyList())

    /**
     * The student response carries batch names only; map them back to batch ids, preferring
     * batches of the student's own branch. Names that can't be matched are kept as-is.
     */
    private fun resolveBatchIds(names: List<String>, subAcademyId: String?, batches: List<BatchDto>): List<String> =
        names.map { name ->
            val matches = batches.filter { it.name.equals(name, ignoreCase = true) }
            (matches.firstOrNull { it.subAcademyId == subAcademyId } ?: matches.firstOrNull())?.id ?: name
        }.distinct()

    /**
     * Batch ids to send on save. Unresolved names are retried against a fresh batch list; if any
     * still can't be matched we refuse rather than send a partial list, which would unenroll the student.
     */
    private suspend fun batchIdsForSave(student: Student, subAcademyId: String): List<String> {
        if (student.batchIds.all { uuidRegex.matches(it) }) return student.batchIds.distinct()
        val resolved = resolveBatchIds(student.batchIds, subAcademyId, fetchBatches())
        val unresolved = resolved.filterNot { uuidRegex.matches(it) }
        if (unresolved.isNotEmpty()) error("Could not find batch: ${unresolved.joinToString()}")
        return resolved
    }

    private fun Student.toUpsertDto(
        subAcademyId: String,
        admissionNumber: String,
        status: String?,
        batchIds: List<String>?
    ) = StudentUpsertDto(
        subAcademyId = subAcademyId,
        admissionNumber = admissionNumber,
        fullName = name.trim(),
        email = email.trim().ifBlank { null },
        phone = phone.trim().ifBlank { null },
        dateOfBirth = normalizeDateOrNull(dob),
        status = status,
        gender = gender.trim().ifBlank { null }?.uppercase(),
        monthlyFee = monthlyFee?.coerceAtLeast(0.0),
        nextFeeDueDate = normalizeDateOrNull(nextFeeDueDate),
        joiningDate = normalizeDateOrNull(joiningDate),
        bloodGroup = bloodGroup.trim().ifBlank { null },
        residentialAddress = residentialAddress.trim().ifBlank { null },
        medicalInfo = medicalInfo.trim().ifBlank { null },
        additionalInfo = additionalInfo.trim().ifBlank { null },
        parentName = parentName.trim().ifBlank { null },
        parentPhone = emergencyContact.trim().ifBlank { null },
        parentEmail = parentEmail.trim().ifBlank { null },
        batchIds = batchIds
    )

    override suspend fun addStudent(student: Student): Result<String> = runCatching {
        val subAcademyId = student.subAcademyId.takeIf { uuidRegex.matches(it) }
            ?: api.resolveDefaultSubAcademyId()
        val admissionNo = student.admissionNumber.trim().ifBlank { "ADM-${currentTimeMillis() % 1_000_000}" }
        val resp: ApiResponse<StudentDto> = api.requireSuccess(
            api.http.post("/api/v1/students") {
                setBody(
                    student.toUpsertDto(
                        subAcademyId = subAcademyId,
                        admissionNumber = admissionNo,
                        status = student.status.ifBlank { "ACTIVE" },
                        batchIds = batchIdsForSave(student, subAcademyId)
                    )
                )
            }
        ).body()
        resp.data?.id?.also { refreshTrigger.tryEmit(Unit) } ?: error(resp.message ?: "Failed to create student")
    }

    override suspend fun updateStudent(student: Student): Result<Unit> = runCatching {
        // PUT replaces the whole profile, so start from the server copy for fields the app may not carry.
        val existing: StudentDto = api.requireSuccess(api.http.get("/api/v1/students/${student.id}"))
            .body<ApiResponse<StudentDto>>().data ?: error("Student not found")
        val subAcademyId = student.subAcademyId.takeIf { uuidRegex.matches(it) }
            ?: existing.subAcademyId?.takeIf { it.isNotBlank() }
            ?: api.resolveDefaultSubAcademyId()
        val admissionNo = student.admissionNumber.ifBlank { existing.admissionNumber.orEmpty() }
            .ifBlank { "ADM-${student.id.take(8)}" }

        val requestedBatchIds = batchIdsForSave(student, subAcademyId)
        val currentBatchIds = resolveBatchIds(existing.batchNames.orEmpty(), subAcademyId, fetchBatches())
        // null = leave enrollments untouched; only send a list when they actually changed.
        val batchIds = requestedBatchIds.takeIf { it.toSet() != currentBatchIds.toSet() }

        api.requireSuccess(
            api.http.put("/api/v1/students/${student.id}") {
                setBody(
                    student.toUpsertDto(
                        subAcademyId = subAcademyId,
                        admissionNumber = admissionNo,
                        status = student.status.ifBlank { existing.status.orEmpty() }.ifBlank { null },
                        batchIds = batchIds
                    )
                )
            }
        )
        refreshTrigger.tryEmit(Unit)
        Unit
    }

    override suspend fun deleteStudent(academyId: String, studentId: String): Result<Unit> = runCatching {
        api.requireSuccess(api.http.delete("/api/v1/students/$studentId"))
        refreshTrigger.tryEmit(Unit)
        Unit
    }

    override fun getStudentsByBatch(academyId: String, batchId: String): Flow<List<Student>> = flow {
        val list = runCatching {
            val resp: ApiResponse<List<StudentDto>> = api.http.get("/api/v1/batches/$batchId/students").body()
            val batches = fetchBatches()
            resp.data.orEmpty().map { dto ->
                val student = dto.toDomain(academyId, batches)
                if (batchId in student.batchIds) student else student.copy(batchIds = student.batchIds + batchId)
            }
        }.getOrDefault(emptyList())
        emit(list)
    }

    private fun StudentDto.toDomain(fallbackAcademyId: String, batches: List<BatchDto>): Student = Student(
        id = id,
        academyId = academyId ?: fallbackAcademyId,
        name = fullName,
        phone = phone.orEmpty(),
        dob = isoToDisplayDate(dateOfBirth),
        photoUrl = "",
        batchIds = resolveBatchIds(batchNames.orEmpty(), subAcademyId, batches),
        emergencyContact = parentPhone.orEmpty(),
        residentialAddress = residentialAddress.orEmpty(),
        joinDate = isoToEpochMillis(joiningDate) ?: isoToEpochMillis(enrolledAt)
            ?: isoToEpochMillis(createdAt) ?: currentTimeMillis(),
        subAcademyId = subAcademyId.orEmpty(),
        branchName = branchName.orEmpty(),
        admissionNumber = admissionNumber.orEmpty(),
        email = email.orEmpty(),
        gender = gender.orEmpty(),
        status = status.orEmpty(),
        monthlyFee = monthlyFee,
        nextFeeDueDate = nextFeeDueDate.orEmpty(),
        joiningDate = isoToDisplayDate(joiningDate),
        bloodGroup = bloodGroup.orEmpty(),
        medicalInfo = medicalInfo.orEmpty(),
        additionalInfo = additionalInfo.orEmpty(),
        parentName = parentName.orEmpty(),
        parentEmail = parentEmail.orEmpty(),
        batchNames = batchNames.orEmpty(),
        pendingFeeAmount = pendingFeeAmount ?: 0.0,
        studentUsername = studentUsername.orEmpty(),
        parentUsername = parentUsername.orEmpty()
    )
}

class ApiBatchRepository(
    private val api: AcademyApiClient
) : BatchRepository {

    private val refreshTrigger = MutableSharedFlow<Unit>(
        replay = 1,
        onBufferOverflow = BufferOverflow.DROP_OLDEST
    ).apply { tryEmit(Unit) }

    override fun getBatches(academyId: String): Flow<List<Batch>> = refreshTrigger.map {
        runCatching {
            val resp: ApiResponse<PagedResponse<BatchDto>> = api.http.get("/api/v1/batches") {
                parameter("size", 200)
            }.body()
            resp.data?.items.orEmpty().map { it.toDomain(academyId) }
        }.getOrDefault(emptyList())
    }

    override suspend fun getBatch(academyId: String, batchId: String): Result<Batch> = runCatching {
        val list = runCatching {
            val resp: ApiResponse<PagedResponse<BatchDto>> = api.http.get("/api/v1/batches") {
                parameter("size", 200)
            }.body()
            resp.data?.items.orEmpty()
        }.getOrDefault(emptyList())
        list.firstOrNull { it.id == batchId }?.toDomain(academyId) ?: error("Batch not found")
    }

    override suspend fun addBatch(batch: Batch): Result<String> = runCatching {
        val subAcademyId = batch.courtId.ifBlank { api.resolveDefaultSubAcademyId() }
        val courseId = api.resolveDefaultCourseId()
        val codePrefix = batch.name.uppercase().replace(Regex("[^A-Z0-9]"), "").take(6).ifBlank { "BAT" }
        val code = "$codePrefix-${currentTimeMillis() % 1000}"
        val resp: ApiResponse<BatchDto> = api.requireSuccess(
            api.http.post("/api/v1/batches") {
                setBody(
                    CreateBatchDto(
                        subAcademyId = subAcademyId,
                        courseId = courseId,
                        code = code,
                        name = batch.name,
                        sport = batch.sport.ifBlank { null },
                        coachId = batch.coachId.ifBlank { null },
                        capacity = batch.capacity,
                        defaultFee = batch.feeAmount,
                        startTime = batch.schedule.startTime,
                        endTime = batch.schedule.endTime,
                        daysOfWeek = batch.schedule.days.joinToString(",") { it.name }.ifBlank { null }
                    )
                )
            }
        ).body()
        resp.data?.id?.also { refreshTrigger.tryEmit(Unit) } ?: error(resp.message ?: "Failed to create batch")
    }

    override suspend fun updateBatch(batch: Batch): Result<Unit> = runCatching {
        val existing = runCatching {
            val resp: ApiResponse<PagedResponse<BatchDto>> = api.http.get("/api/v1/batches") {
                parameter("size", 200)
            }.body()
            resp.data?.items.orEmpty().firstOrNull { it.id == batch.id }
        }.getOrNull()
        val subAcademyId = existing?.subAcademyId ?: batch.courtId.ifBlank { api.resolveDefaultSubAcademyId() }
        val courseId = existing?.courseId ?: api.resolveDefaultCourseId()
        val code = existing?.code ?: "BAT-${batch.id.take(6).ifBlank { "001" }}"
        api.requireSuccess(
            api.http.put("/api/v1/batches/${batch.id}") {
                setBody(
                    CreateBatchDto(
                        subAcademyId = subAcademyId,
                        courseId = courseId,
                        code = code,
                        name = batch.name,
                        sport = batch.sport.ifBlank { null },
                        coachId = batch.coachId.ifBlank { null },
                        capacity = batch.capacity,
                        defaultFee = batch.feeAmount,
                        startTime = batch.schedule.startTime,
                        endTime = batch.schedule.endTime,
                        daysOfWeek = batch.schedule.days.joinToString(",") { it.name }.ifBlank { null },
                        // Not edited in the app; keep the server's values so the PUT doesn't clear them.
                        startDate = existing?.startDate,
                        endDate = existing?.endDate,
                        status = existing?.status
                    )
                )
            }
        )
        refreshTrigger.tryEmit(Unit)
        Unit
    }

    override suspend fun deleteBatch(academyId: String, batchId: String): Result<Unit> = runCatching {
        api.requireSuccess(api.http.delete("/api/v1/batches/$batchId"))
        refreshTrigger.tryEmit(Unit)
        Unit
    }

    override fun getBatchesByCoach(academyId: String, coachId: String): Flow<List<Batch>> = flow {
        val list = runCatching {
            val resp: ApiResponse<PagedResponse<BatchDto>> = api.http.get("/api/v1/batches") {
                parameter("size", 200)
            }.body()
            resp.data?.items.orEmpty().map { it.toDomain(academyId) }.filter { it.coachId == coachId }
        }.getOrDefault(emptyList())
        emit(list)
    }

    private fun BatchDto.toDomain(fallbackAcademyId: String): Batch = Batch(
        id = id,
        academyId = academyId ?: fallbackAcademyId,
        name = name,
        sport = sport.orEmpty(),
        coachId = coachId.orEmpty(),
        courtId = subAcademyId.orEmpty(),
        schedule = BatchSchedule(
            days = daysOfWeek.orEmpty()
                .split(",", " ")
                .mapNotNull { day ->
                    val normalized = day.trim().uppercase()
                    if (normalized.isBlank()) null
                    else DayOfWeek.entries.firstOrNull {
                        it.name == normalized || it.name.startsWith(normalized.take(3))
                    }
                },
            startTime = startTime ?: "09:00",
            endTime = endTime ?: "10:00"
        ),
        capacity = capacity ?: 20,
        feeAmount = defaultFee ?: 0.0
    )
}

class ApiAttendanceRepository(
    private val api: AcademyApiClient
) : AttendanceRepository {

    override fun getAttendanceSessions(academyId: String, batchId: String): Flow<List<AttendanceSession>> = flow {
        val sessions = runCatching {
            val resp: ApiResponse<BatchAttendanceSheetDto> = api.http.get("/api/v1/attendance/batch/$batchId").body()
            val sheet = resp.data
            if (sheet == null || sheet.students.isEmpty()) {
                emptyList()
            } else {
                val dateStr = sheet.attendanceDate.orEmpty().ifBlank { currentTimeMillis().toFormattedDate("yyyy-MM-dd") }
                listOf(
                    AttendanceSession(
                        id = "${batchId}_$dateStr",
                        batchId = batchId,
                        date = currentTimeMillis(),
                        records = sheet.students.map { r ->
                            AttendanceRecord(
                                studentId = r.studentId,
                                status = runCatching {
                                    AttendanceStatus.valueOf((r.status ?: "ABSENT").uppercase())
                                }.getOrDefault(AttendanceStatus.ABSENT)
                            )
                        }
                    )
                )
            }
        }.getOrDefault(emptyList())
        emit(sessions)
    }

    override suspend fun getSession(academyId: String, sessionId: String): Result<AttendanceSession> = runCatching {
        val batchId = sessionId.substringBefore("_", "")
        val resp: ApiResponse<BatchAttendanceSheetDto> = api.http.get("/api/v1/attendance/batch/$batchId").body()
        val records = resp.data?.students.orEmpty().map { r ->
            AttendanceRecord(
                studentId = r.studentId,
                status = runCatching {
                    AttendanceStatus.valueOf((r.status ?: "ABSENT").uppercase())
                }.getOrDefault(AttendanceStatus.ABSENT)
            )
        }
        AttendanceSession(
            id = sessionId,
            batchId = batchId,
            date = currentTimeMillis(),
            records = records
        )
    }

    override suspend fun saveSession(academyId: String, session: AttendanceSession): Result<String> = runCatching {
        val subAcademyId = runCatching { api.resolveDefaultSubAcademyId() }.getOrNull()
        api.requireSuccess(
            api.http.post("/api/v1/attendance/students/mark") {
                setBody(
                    MarkAttendanceRequestDto(
                        subAcademyId = subAcademyId,
                        batchId = session.batchId,
                        attendanceDate = session.date.toFormattedDate("yyyy-MM-dd"),
                        items = session.records.map { MarkAttendanceItemDto(it.studentId, it.status.name) },
                        allowUpdate = true
                    )
                )
            }
        )
        session.id.ifBlank { "${session.batchId}_${session.date}" }
    }

    override suspend fun updateSession(academyId: String, session: AttendanceSession): Result<Unit> =
        saveSession(academyId, session).map { }

    override fun getStudentAttendanceHistory(academyId: String, studentId: String): Flow<List<AttendanceSession>> = flow {
        val sessions = runCatching {
            val resp: ApiResponse<StudentAttendanceHistoryDto> =
                api.http.get("/api/v1/attendance/students/$studentId").body()
            resp.data?.records.orEmpty()
                .groupBy { it.attendanceDate }
                .map { (dateStr, records) ->
                    AttendanceSession(
                        id = "${studentId}_$dateStr",
                        batchId = records.firstOrNull()?.batchId.orEmpty(),
                        date = currentTimeMillis(),
                        records = records.map { r ->
                            AttendanceRecord(
                                studentId = r.studentId,
                                status = runCatching { AttendanceStatus.valueOf(r.status.uppercase()) }
                                    .getOrDefault(AttendanceStatus.ABSENT)
                            )
                        }
                    )
                }
        }.getOrDefault(emptyList())
        emit(sessions)
    }
}

class ApiFeeRepository(
    private val api: AcademyApiClient
) : FeeRepository {

    private val refreshTrigger = MutableSharedFlow<Unit>(
        replay = 1,
        onBufferOverflow = BufferOverflow.DROP_OLDEST
    ).apply { tryEmit(Unit) }

    override fun getFeeInvoices(academyId: String): Flow<List<FeeInvoice>> = refreshTrigger.map {
        runCatching {
            val resp: ApiResponse<PagedResponse<FeeDto>> = api.http.get("/api/v1/fees") {
                parameter("size", 200)
            }.body()
            resp.data?.items.orEmpty().map { it.toDomain(academyId) }
        }.getOrDefault(emptyList())
    }

    override fun getFeeInvoicesByStatus(academyId: String, status: FeeStatus): Flow<List<FeeInvoice>> = flow {
        val list = runCatching {
            val resp: ApiResponse<PagedResponse<FeeDto>> = api.http.get("/api/v1/fees") {
                parameter("status", status.name)
                parameter("size", 200)
            }.body()
            resp.data?.items.orEmpty().map { it.toDomain(academyId) }
        }.getOrDefault(emptyList())
        emit(list)
    }

    override fun getFeeInvoicesByStudent(academyId: String, studentId: String): Flow<List<FeeInvoice>> = flow {
        val list = runCatching {
            val resp: ApiResponse<PagedResponse<FeeDto>> = api.http.get("/api/v1/fees") {
                parameter("studentId", studentId)
                parameter("size", 200)
            }.body()
            resp.data?.items.orEmpty().map { it.toDomain(academyId) }
        }.getOrDefault(emptyList())
        emit(list)
    }

    override suspend fun getFeeInvoice(academyId: String, feeId: String): Result<FeeInvoice> = runCatching {
        val resp: ApiResponse<PagedResponse<FeeDto>> = api.http.get("/api/v1/fees") {
            parameter("size", 200)
        }.body()
        resp.data?.items.orEmpty().firstOrNull { it.id == feeId }?.toDomain(academyId)
            ?: error("Invoice not found")
    }

    override suspend fun createFeeInvoice(invoice: FeeInvoice): Result<String> = runCatching {
        val subAcademyId = api.resolveDefaultSubAcademyId()
        val resp: ApiResponse<FeeDto> = api.requireSuccess(
            api.http.post("/api/v1/fees") {
                setBody(
                    CreateFeeDto(
                        subAcademyId = subAcademyId,
                        studentId = invoice.studentId,
                        amount = invoice.amount,
                        dueDate = invoice.dueDate.toFormattedDate("yyyy-MM-dd")
                    )
                )
            }
        ).body()
        resp.data?.id?.also { refreshTrigger.tryEmit(Unit) } ?: error(resp.message ?: "Failed to create invoice")
    }

    override suspend fun updateFeeInvoice(academyId: String, invoice: FeeInvoice): Result<Unit> = runCatching {
        api.requireSuccess(
            api.http.put("/api/v1/fees/${invoice.id}") {
                setBody(
                    UpdateFeeDto(
                        amount = invoice.amount,
                        dueDate = invoice.dueDate.toFormattedDate("yyyy-MM-dd"),
                        status = invoice.status.name
                    )
                )
            }
        )
        refreshTrigger.tryEmit(Unit)
        Unit
    }

    override suspend fun markAsPaid(academyId: String, feeId: String): Result<Unit> = runCatching {
        val invoice = getFeeInvoice(academyId, feeId).getOrNull()
        val amountPaid = invoice?.amount?.takeIf { it > 0.0 } ?: 1.0
        api.requireSuccess(
            api.http.post("/api/v1/fees/$feeId/pay") {
                setBody(RecordPaymentDto(amountPaid = amountPaid, paymentMethod = "CASH"))
            }
        )
        refreshTrigger.tryEmit(Unit)
        Unit
    }

    private fun FeeDto.toDomain(fallbackAcademyId: String): FeeInvoice = FeeInvoice(
        id = id,
        academyId = academyId ?: fallbackAcademyId,
        studentId = studentId,
        amount = amount,
        dueDate = currentTimeMillis(),
        status = runCatching { FeeStatus.valueOf(status.uppercase()) }.getOrDefault(FeeStatus.PENDING),
        paidAt = if (paidAt != null) currentTimeMillis() else null
    )
}

class ApiCoachRepository(
    private val api: AcademyApiClient
) : CoachRepository {

    private val refreshTrigger = MutableSharedFlow<Unit>(
        replay = 1,
        onBufferOverflow = BufferOverflow.DROP_OLDEST
    ).apply { tryEmit(Unit) }

    override fun getCoaches(academyId: String): Flow<List<Coach>> = refreshTrigger.map {
        runCatching {
            val resp: ApiResponse<PagedResponse<CoachDto>> = api.http.get("/api/v1/coaches") {
                parameter("size", 200)
            }.body()
            resp.data?.items.orEmpty().map { it.toDomain(academyId) }
        }.getOrDefault(emptyList())
    }

    override suspend fun getCoach(academyId: String, coachId: String): Result<Coach> = runCatching {
        val resp: ApiResponse<PagedResponse<CoachDto>> = api.http.get("/api/v1/coaches") {
            parameter("size", 200)
        }.body()
        resp.data?.items.orEmpty().firstOrNull { it.id == coachId }?.toDomain(academyId)
            ?: error("Coach not found")
    }

    override suspend fun addCoach(coach: Coach): Result<String> = runCatching {
        val subAcademyId = api.resolveDefaultSubAcademyId()
        val sanitizedName = coach.name.lowercase().replace(Regex("[^a-z0-9]+"), ".").trim('.').ifBlank { "coach" }
        val resp: ApiResponse<CoachDto> = api.requireSuccess(
            api.http.post("/api/v1/coaches") {
                setBody(
                    CreateCoachDto(
                        subAcademyId = subAcademyId,
                        fullName = coach.name,
                        phone = coach.phone.ifBlank { null },
                        email = coach.email.ifBlank { "$sanitizedName.${currentTimeMillis() % 10000}@academy.app" },
                        password = coach.password.ifBlank { null },
                        title = coach.title.ifBlank { null },
                        gender = coach.gender.ifBlank { null },
                        sports = coach.sports.ifBlank { null }
                    )
                )
            }
        ).body()
        val id = resp.data?.id ?: error(resp.message ?: "Failed to create coach")
        refreshTrigger.tryEmit(Unit)
        id
    }

    override suspend fun updateCoach(coach: Coach): Result<Unit> = runCatching {
        val existing = runCatching {
            val resp: ApiResponse<PagedResponse<CoachDto>> = api.http.get("/api/v1/coaches") {
                parameter("size", 200)
            }.body()
            resp.data?.items.orEmpty().firstOrNull { it.id == coach.id }
        }.getOrNull()
        val subAcademyId = existing?.subAcademyId ?: api.resolveDefaultSubAcademyId()
        api.requireSuccess(
            api.http.put("/api/v1/coaches/${coach.id}") {
                setBody(
                    CreateCoachDto(
                        subAcademyId = subAcademyId,
                        fullName = coach.name,
                        phone = coach.phone.ifBlank { null },
                        email = coach.email.ifBlank { existing?.email },
                        title = coach.title.ifBlank { existing?.title },
                        gender = coach.gender.ifBlank { existing?.gender },
                        sports = coach.sports.ifBlank { existing?.sports },
                        specialization = existing?.specialization,
                        // Not edited in the app; keep the server's values so the PUT doesn't clear them.
                        status = existing?.status ?: "ACTIVE",
                        dateOfBirth = existing?.dateOfBirth,
                        joiningDate = existing?.joiningDate
                    )
                )
            }
        )
        refreshTrigger.tryEmit(Unit)
        Unit
    }

    override suspend fun deleteCoach(academyId: String, coachId: String): Result<Unit> = runCatching {
        api.requireSuccess(api.http.delete("/api/v1/coaches/$coachId"))
        refreshTrigger.tryEmit(Unit)
        Unit
    }

    private fun CoachDto.toDomain(fallbackAcademyId: String): Coach = Coach(
        id = id,
        academyId = academyId ?: fallbackAcademyId,
        name = fullName,
        phone = phone.orEmpty(),
        batchIds = assignedBatchNames.orEmpty(),
        salary = 0.0,
        email = email.orEmpty(),
        title = title.orEmpty(),
        gender = gender.orEmpty(),
        sports = sports.orEmpty()
    )
}

class ApiNotificationRepository(
    private val api: AcademyApiClient
) : NotificationRepository {

    private val refreshTrigger = MutableSharedFlow<Unit>(
        replay = 1,
        onBufferOverflow = BufferOverflow.DROP_OLDEST
    ).apply { tryEmit(Unit) }

    override fun getNotifications(academyId: String): Flow<List<AppNotification>> = refreshTrigger.map {
        runCatching {
            val resp: ApiResponse<PagedResponse<NotificationDto>> = api.http.get("/api/v1/notifications") {
                parameter("size", 100)
            }.body()
            resp.data?.items.orEmpty().map {
                AppNotification(
                    id = it.id,
                    title = it.title,
                    body = it.message,
                    timestamp = currentTimeMillis(),
                    targetRole = it.audience.orEmpty(),
                    academyId = it.academyId ?: academyId
                )
            }
        }.getOrDefault(emptyList())
    }

    override suspend fun sendNotification(notification: AppNotification): Result<String> = runCatching {
        val resp: ApiResponse<NotificationDto> = api.requireSuccess(
            api.http.post("/api/v1/notifications") {
                setBody(
                    CreateNotificationDto(
                        title = notification.title,
                        message = notification.body,
                        audience = notification.targetRole.ifBlank { "ALL" }
                    )
                )
            }
        ).body()
        resp.data?.id?.also { refreshTrigger.tryEmit(Unit) } ?: error(resp.message ?: "Failed to send notification")
    }

    override suspend fun deleteNotification(academyId: String, notificationId: String): Result<Unit> = runCatching {
        api.requireSuccess(api.http.delete("/api/v1/notifications/$notificationId"))
        refreshTrigger.tryEmit(Unit)
        Unit
    }
}

class ApiOperationsRepository(
    private val api: AcademyApiClient
) : OperationsRepository {

    private fun endpointFor(collection: String): String = when (collection) {
        "enquiries" -> "/api/v1/enquiries"
        "locations" -> "/api/v1/sub-academies"
        "operations_managers" -> "/api/v1/managers"
        "updates" -> "/api/v1/updates"
        "tournament_fees" -> "/api/v1/fees/tournament-allocations"
        "outreach_messages" -> "/api/v1/outreach/messages"
        "billing_invoices" -> "/api/v1/billing/invoices"
        else -> "/api/v1/$collection"
    }

    override suspend fun getAcademySettings(academyId: String): Result<Map<String, Any?>> = runCatching {
        val elem: JsonElement = api.requireSuccess(api.http.get("/api/v1/settings")).body()
        ((elem as? JsonObject)?.get("data") as? JsonObject).orEmpty().mapValues { it.value.toAnyOrNull() }
    }

    /**
     * PUT /api/v1/settings requires timezone, currency and attendanceMode, and resets
     * allowParentPortal when it's missing, so start from the current settings.
     * App keys are mapped to backend names; keys the backend has no field for (dueDay, sports) are dropped.
     */
    override suspend fun saveAcademySettings(academyId: String, settings: Map<String, Any>): Result<Unit> = runCatching {
        val currentElem: JsonElement = api.requireSuccess(api.http.get("/api/v1/settings")).body()
        val current = ((currentElem as? JsonObject)?.get("data") as? JsonObject).orEmpty()
        val keyMap = mapOf(
            "name" to "academyName",
            "phone" to "contactPhone",
            "email" to "contactEmail"
        )
        val allowed = setOf(
            "timezone", "currency", "attendanceMode", "allowParentPortal", "academyName", "contactPhone",
            "contactEmail", "address", "billingName", "billingAddress", "receiptFooter", "durationDiscountsJson",
            "paymentGatewayEnabled", "razorpayKeyId", "razorpayKeySecret", "webhookSecret"
        )
        val payload = buildMap<String, Any> {
            // Secrets come back masked; never echo them. Leaving them out keeps the stored ones.
            current.forEach { (k, v) ->
                if (k in allowed && k != "razorpayKeySecret" && k != "webhookSecret") v.toAnyOrNull()?.let { put(k, it) }
            }
            settings.forEach { (k, v) ->
                val key = keyMap[k] ?: k
                if (key in allowed) put(key, v)
            }
            if ("timezone" !in this) put("timezone", "Asia/Kolkata")
            if ("currency" !in this) put("currency", "INR")
            if ("attendanceMode" !in this) put("attendanceMode", "MANUAL")
        }
        api.requireSuccess(
            api.http.put("/api/v1/settings") {
                setBody(payload.toJsonObject())
            }
        )
        Unit
    }

    override suspend fun getCollectionItems(
        academyId: String,
        collection: String
    ): Result<List<Map<String, Any?>>> = runCatching {
        val elem: JsonElement = api.requireSuccess(api.http.get(endpointFor(collection))).body()
        val dataElem = (elem as? JsonObject)?.get("data") ?: elem
        val arr = when (dataElem) {
            is JsonArray -> dataElem
            is JsonObject -> dataElem["items"] as? JsonArray ?: JsonArray(emptyList())
            else -> JsonArray(emptyList())
        }
        arr.mapNotNull { item ->
            (item as? JsonObject)?.mapValues { it.value.toAnyOrNull() }
        }
    }

    override suspend fun addCollectionItem(
        academyId: String,
        collection: String,
        item: Map<String, Any>
    ): Result<String> = runCatching {
        val elem: JsonElement = api.requireSuccess(
            api.http.post(endpointFor(collection)) {
                setBody(item.toJsonObject())
            }
        ).body()
        val dataObj = (elem as? JsonObject)?.get("data") as? JsonObject
        (dataObj?.get("id") as? JsonPrimitive)?.content.orEmpty()
    }

    override suspend fun updateCollectionItem(
        academyId: String,
        collection: String,
        id: String,
        item: Map<String, Any>
    ): Result<Unit> = runCatching {
        api.requireSuccess(
            api.http.put("${endpointFor(collection)}/$id") {
                setBody(item.toJsonObject())
            }
        )
        Unit
    }

    override suspend fun deleteCollectionItem(
        academyId: String,
        collection: String,
        id: String
    ): Result<Unit> = runCatching {
        api.requireSuccess(api.http.delete("${endpointFor(collection)}/$id"))
        Unit
    }

    override suspend fun toggleUpdatePin(id: String): Result<Unit> = runCatching {
        api.requireSuccess(api.http.post("/api/v1/notifications/$id/toggle-pin"))
        Unit
    }

    private fun JsonElement.unwrapDataMap(): Map<String, Any?> {
        val dataElem = (this as? JsonObject)?.get("data") ?: this
        return when (dataElem) {
            is JsonObject -> dataElem.mapValues { it.value.toAnyOrNull() }
            is JsonArray -> mapOf("items" to dataElem.map { it.toAnyOrNull() })
            else -> emptyMap()
        }
    }

    override suspend fun getPath(path: String): Result<Map<String, Any?>> = runCatching {
        val elem: JsonElement = api.requireSuccess(api.http.get(path)).body()
        elem.unwrapDataMap()
    }

    override suspend fun postPath(path: String, body: Map<String, Any>): Result<Map<String, Any?>> = runCatching {
        val elem: JsonElement = api.requireSuccess(
            api.http.post(path) {
                setBody(body.toJsonObject())
            }
        ).body()
        elem.unwrapDataMap()
    }

    override suspend fun putPath(path: String, body: Map<String, Any>): Result<Map<String, Any?>> = runCatching {
        val elem: JsonElement = api.requireSuccess(
            api.http.put(path) {
                setBody(body.toJsonObject())
            }
        ).body()
        elem.unwrapDataMap()
    }

    override suspend fun deletePath(path: String): Result<Unit> = runCatching {
        api.requireSuccess(api.http.delete(path))
        Unit
    }
}
