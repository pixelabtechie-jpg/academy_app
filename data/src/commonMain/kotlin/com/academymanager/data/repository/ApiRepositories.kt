package com.academymanager.data.repository

import com.academymanager.core.common.currentTimeMillis
import com.academymanager.core.common.isSameDay
import com.academymanager.core.common.toFormattedDate
import com.academymanager.data.remote.AcademyApiClient
import com.academymanager.data.remote.TokenStore
import com.academymanager.data.remote.dto.ApiResponse
import com.academymanager.data.remote.dto.AttendanceDto
import com.academymanager.data.remote.dto.BatchAttendanceSheetDto
import com.academymanager.data.remote.dto.BatchDto
import com.academymanager.data.remote.dto.CoachContextDto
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
import com.academymanager.data.remote.dto.PortalFeeDto
import com.academymanager.data.remote.dto.PortalFeesDto
import com.academymanager.data.remote.dto.PortalProfileDto
import com.academymanager.data.remote.dto.RecordPaymentDto
import com.academymanager.data.remote.dto.StudentAttendanceHistoryDto
import com.academymanager.data.remote.dto.StudentDto
import com.academymanager.data.remote.dto.StudentLedgerDto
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
import com.academymanager.domain.model.CreatedStudent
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
import io.ktor.client.request.forms.formData
import io.ktor.client.request.forms.submitFormWithBinaryData
import io.ktor.client.request.get
import io.ktor.client.request.parameter
import io.ktor.client.request.post
import io.ktor.client.request.put
import io.ktor.client.request.setBody
import io.ktor.http.Headers
import io.ktor.http.HttpHeaders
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
import com.academymanager.core.common.isoToEpochMillis
import kotlinx.coroutines.withTimeoutOrNull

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
            // /auth/me failed (offline, server down): keep the signed-in user on the stored role.
            emit(
                parseRoleOrNull(tokenStore.getRole())?.let { role ->
                    UserProfile(
                        uid = uid,
                        role = role,
                        academyId = tokenStore.getAcademyId().orEmpty().ifBlank { "default_academy" }
                    )
                }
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
        val role = parseRoleOrNull(rawRole) ?: run {
            tokenStore.clear()
            api.clearCaches()
            error("This account type isn't supported in the mobile app. Please contact your academy.")
        }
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
        val response = api.http.post("/api/v1/public/enquiries") {
            setBody(enquiry.toJsonObject())
        }
        api.requireSuccess(response)
        Unit
    }

    override suspend fun signOut() {
        // Best effort: signing out on this device must not wait on an unreachable server.
        runCatching { withTimeoutOrNull(3_000) { api.http.post("/api/v1/auth/logout") } }
        api.clearCaches()
        tokenStore.clear()
    }

    override suspend fun getUserProfile(uid: String): Result<UserProfile> = runCatching {
        val resp: ApiResponse<UserResponseDto> = api.requireSuccess(api.http.get("/api/v1/auth/me")).body()
        val user = resp.data ?: error(resp.message ?: "Profile not found")
        UserProfile(
            uid = user.id.ifBlank { uid },
            role = parseRoleOrNull(user.primaryRole ?: user.role)
                ?: error("This account type isn't supported in the mobile app."),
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
        val students = api.getAllPages<StudentDto>("/api/v1/students")
        val batches = fetchBatches()
        students.map { it.toDomain(academyId, batches) }
    }

    override suspend fun getStudent(academyId: String, studentId: String): Result<Student> = runCatching {
        val resp: ApiResponse<StudentDto> = api.requireSuccess(
            api.http.get("/api/v1/students/$studentId")
        ).body()
        resp.data?.toDomain(academyId, fetchBatches()) ?: error(resp.message ?: "Student not found")
    }

    private val uuidRegex = Regex("^[0-9a-fA-F]{8}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{12}$")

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

    private suspend fun fetchBatches(): List<BatchDto> = runCatching {
        api.getAllPages<BatchDto>("/api/v1/batches")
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
        batchIds = batchIds,
        alternatePhone = alternatePhone.trim().ifBlank { null },
        photoUrl = photoUrl.trim().ifBlank { null },
        rfidUid = rfidUid.trim().ifBlank { null }
    )

    /** A student can only join batches of their own branch, so the chosen batches decide the branch. */
    private suspend fun branchForNewStudent(student: Student): String {
        student.subAcademyId.takeIf { uuidRegex.matches(it) }?.let { return it }
        if (student.batchIds.isEmpty()) return api.resolveDefaultSubAcademyId()
        val branches = fetchBatches()
            .filter { it.id in student.batchIds || it.name in student.batchIds }
            .mapNotNull { it.subAcademyId }
            .distinct()
        if (branches.size > 1) error("The selected batches are in different branches. Choose batches from one branch.")
        return branches.firstOrNull() ?: api.resolveDefaultSubAcademyId()
    }

    override suspend fun addStudent(student: Student): Result<CreatedStudent> = runCatching {
        val subAcademyId = branchForNewStudent(student)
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
        val created = resp.data?.takeIf { it.id.isNotBlank() } ?: error(resp.message ?: "Failed to create student")
        refreshTrigger.tryEmit(Unit)
        CreatedStudent(
            id = created.id,
            // Sign-in accepts a phone number or email only, not the generated usernames.
            studentLogin = created.phone.orEmpty().ifBlank { created.email.orEmpty() },
            studentPassword = created.generatedCredentials?.studentTemporaryPassword.orEmpty(),
            parentLogin = created.parentPhone.orEmpty().ifBlank { created.parentEmail.orEmpty() },
            parentPassword = created.generatedCredentials?.parentTemporaryPassword.orEmpty()
        )
    }

    override suspend fun updateStudent(student: Student): Result<Unit> = runCatching {
        // PUT replaces the whole profile, so start from the server copy for fields the app may not carry.
        val existing: StudentDto = api.requireSuccess(api.http.get("/api/v1/students/${student.id}"))
            .body<ApiResponse<StudentDto>>().data ?: error("Student not found")
        val allBatches = fetchBatches()
        val currentSubAcademyId = student.subAcademyId.takeIf { uuidRegex.matches(it) }
            ?: existing.subAcademyId?.takeIf { it.isNotBlank() }
            ?: api.resolveDefaultSubAcademyId()
        val admissionNo = student.admissionNumber.ifBlank { existing.admissionNumber.orEmpty() }
            .ifBlank { "ADM-${student.id.take(8)}" }

        val requestedBatchIds = batchIdsForSave(student, currentSubAcademyId)
        val batchBranches = allBatches
            .filter { it.id in requestedBatchIds }
            .mapNotNull { it.subAcademyId?.takeIf { id -> id.isNotBlank() } }
            .distinct()
        if (batchBranches.size > 1) {
            error("The selected batches are in different branches. Choose batches from one branch.")
        }
        val subAcademyId = if (existing.batchNames.isNullOrEmpty() && batchBranches.size == 1) {
            batchBranches.first()
        } else {
            currentSubAcademyId
        }
        val currentBatchIds = resolveBatchIds(existing.batchNames.orEmpty(), subAcademyId, allBatches)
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
        val resp: ApiResponse<List<StudentDto>> =
            api.requireSuccess(api.http.get("/api/v1/batches/$batchId/students")).body()
        val batches = fetchBatches()
        emit(
            resp.data.orEmpty().map { dto ->
                val student = dto.toDomain(academyId, batches)
                if (batchId in student.batchIds) student else student.copy(batchIds = student.batchIds + batchId)
            }
        )
    }

    private fun StudentDto.toDomain(fallbackAcademyId: String, batches: List<BatchDto>): Student = Student(
        id = id,
        academyId = academyId ?: fallbackAcademyId,
        name = fullName,
        phone = phone.orEmpty(),
        dob = isoToDisplayDate(dateOfBirth),
        photoUrl = photoUrl.orEmpty(),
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
        alternatePhone = alternatePhone.orEmpty(),
        rfidUid = rfidUid.orEmpty(),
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
        api.getAllPages<BatchDto>("/api/v1/batches").map { it.toDomain(academyId) }
    }

    override suspend fun getBatch(academyId: String, batchId: String): Result<Batch> = runCatching {
        api.getAllPages<BatchDto>("/api/v1/batches").firstOrNull { it.id == batchId }?.toDomain(academyId) ?: error("Batch not found")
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
                        daysOfWeek = batch.schedule.days.joinToString(",") { it.name }.ifBlank { null },
                        startDate = batch.startDate.ifBlank { null },
                        endDate = batch.endDate.ifBlank { null },
                        status = batch.status.ifBlank { "ACTIVE" }
                    )
                )
            }
        ).body()
        resp.data?.id?.also { refreshTrigger.tryEmit(Unit) } ?: error(resp.message ?: "Failed to create batch")
    }

    override suspend fun updateBatch(batch: Batch): Result<Unit> = runCatching {
        val existing = api.getAllPages<BatchDto>("/api/v1/batches").firstOrNull { it.id == batch.id }
        val subAcademyId = batch.courtId.ifBlank { existing?.subAcademyId ?: api.resolveDefaultSubAcademyId() }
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
                        startDate = batch.startDate.ifBlank { existing?.startDate },
                        endDate = batch.endDate.ifBlank { existing?.endDate },
                        status = batch.status.ifBlank { existing?.status ?: "ACTIVE" }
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
        // `batch.coachId` is the coach record's id, which is not the signed-in user's id.
        // A coach's own record id comes from their attendance context.
        val ownCoachId = runCatching {
            val resp: ApiResponse<CoachContextDto> =
                api.requireSuccess(api.http.get("/api/v1/coach-attendance/context")).body()
            resp.data?.coachId
        }.getOrNull()
        val coachIds = setOfNotNull(coachId, ownCoachId)
        emit(
            api.getAllPages<BatchDto>("/api/v1/batches")
                .map { it.toDomain(academyId) }
                .filter { it.coachId in coachIds }
        )
    }

    private fun BatchDto.toDomain(fallbackAcademyId: String): Batch = Batch(
        id = id,
        academyId = academyId ?: fallbackAcademyId,
        name = name,
        sport = sport.orEmpty(),
        coachId = coachId.orEmpty(),
        courtId = subAcademyId.orEmpty(),
        branchName = branchName.orEmpty(),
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
        feeAmount = defaultFee ?: 0.0,
        startDate = startDate.orEmpty(),
        endDate = endDate.orEmpty(),
        status = status.orEmpty().ifBlank { "ACTIVE" }
    )
}

class ApiAttendanceRepository(
    private val api: AcademyApiClient
) : AttendanceRepository {

    private fun parseStatus(raw: String?): AttendanceStatus? =
        raw?.trim()?.uppercase()?.let { value -> AttendanceStatus.entries.firstOrNull { it.name == value } }

    private suspend fun fetchSheet(batchId: String, date: String): BatchAttendanceSheetDto {
        val resp: ApiResponse<BatchAttendanceSheetDto> = api.requireSuccess(
            api.http.get("/api/v1/attendance/batch/$batchId") { parameter("date", date) }
        ).body()
        return resp.data ?: error(resp.message ?: "Attendance could not be loaded")
    }

    /** Past sessions of a batch, newest first, one per date. */
    override fun getAttendanceSessions(academyId: String, batchId: String): Flow<List<AttendanceSession>> = flow {
        val rows = api.getAllPages<AttendanceDto>("/api/v1/attendance") { parameter("batchId", batchId) }
        emit(rows.toSessions { date -> "${batchId}_$date" })
    }

    private fun List<AttendanceDto>.toSessions(idFor: (String) -> String): List<AttendanceSession> =
        groupBy { it.attendanceDate }
            .mapNotNull { (date, rows) ->
                val millis = isoToEpochMillis(date) ?: return@mapNotNull null
                AttendanceSession(
                    id = idFor(date),
                    batchId = rows.first().batchId,
                    date = millis,
                    records = rows.mapNotNull { row ->
                        parseStatus(row.status)?.let { AttendanceRecord(row.studentId, it, row.remarks.orEmpty()) }
                    }
                )
            }
            .sortedByDescending { it.date }

    /** Students the coach hasn't marked yet have no record, so callers can tell them from absentees. */
    override suspend fun getSessionForDate(
        academyId: String,
        batchId: String,
        dateMillis: Long
    ): Result<AttendanceSession> = runCatching {
        val date = dateMillis.toFormattedDate("yyyy-MM-dd")
        val records = fetchSheet(batchId, date).students.mapNotNull { row ->
            parseStatus(row.status)?.let { AttendanceRecord(row.studentId, it, row.remarks.orEmpty()) }
        }
        AttendanceSession(
            id = if (records.isEmpty()) "" else "${batchId}_$date",
            batchId = batchId,
            date = dateMillis,
            records = records
        )
    }

    override suspend fun getSession(academyId: String, sessionId: String): Result<AttendanceSession> {
        val millis = isoToEpochMillis(sessionId.substringAfter("_", ""))
            ?: return Result.failure(IllegalArgumentException("Attendance session not found"))
        return getSessionForDate(academyId, sessionId.substringBefore("_"), millis)
    }

    override suspend fun saveSession(academyId: String, session: AttendanceSession): Result<String> = runCatching {
        val date = session.date.toFormattedDate("yyyy-MM-dd")
        api.requireSuccess(
            api.http.post("/api/v1/attendance/students/mark") {
                setBody(
                    MarkAttendanceRequestDto(
                        // Left out on purpose: the backend takes the branch from the batch and rejects a mismatch.
                        subAcademyId = null,
                        batchId = session.batchId,
                        attendanceDate = date,
                        items = session.records.map {
                            MarkAttendanceItemDto(
                                studentId = it.studentId,
                                status = it.status.name,
                                remarks = it.remarks.ifBlank { null }
                            )
                        },
                        allowUpdate = true
                    )
                )
            }
        )
        "${session.batchId}_$date"
    }

    override suspend fun updateSession(academyId: String, session: AttendanceSession): Result<Unit> =
        saveSession(academyId, session).map { }

    override fun getStudentAttendanceHistory(academyId: String, studentId: String): Flow<List<AttendanceSession>> = flow {
        val resp: ApiResponse<StudentAttendanceHistoryDto> =
            api.requireSuccess(api.http.get("/api/v1/attendance/students/$studentId")).body()
        emit(resp.data?.records.orEmpty().toSessions { date -> "${studentId}_$date" })
    }
}

class ApiFeeRepository(
    private val api: AcademyApiClient,
    private val tokenStore: TokenStore
) : FeeRepository {

    private val refreshTrigger = MutableSharedFlow<Unit>(
        replay = 1,
        onBufferOverflow = BufferOverflow.DROP_OLDEST
    ).apply { tryEmit(Unit) }

    /**
     * Students and parents read their own fees from the portal endpoints: GET /api/v1/fees ignores
     * family links and would return the whole academy's invoices to a parent.
     */
    private suspend fun fetchInvoices(academyId: String): List<FeeInvoice> =
        when (parseRoleOrNull(tokenStore.getRole())) {
            UserRole.STUDENT -> fetchPortalInvoices(academyId, "/api/student/fees")
            UserRole.PARENT -> {
                val children: ApiResponse<List<PortalProfileDto>> =
                    api.requireSuccess(api.http.get("/api/parent/students")).body()
                children.data.orEmpty()
                    .flatMap { fetchPortalInvoices(academyId, "/api/parent/students/${it.studentId}/fees") }
            }
            else -> api.getAllPages<FeeDto>("/api/v1/fees").map { it.toDomain(academyId) }
        }

    private suspend fun fetchPortalInvoices(academyId: String, path: String): List<FeeInvoice> {
        val resp: ApiResponse<PortalFeesDto> = api.requireSuccess(api.http.get(path)).body()
        val studentId = resp.data?.profile?.studentId.orEmpty()
        return resp.data?.allFees.orEmpty().map { it.toDomain(academyId, studentId) }
    }

    override fun getFeeInvoices(academyId: String): Flow<List<FeeInvoice>> =
        refreshTrigger.map { fetchInvoices(academyId) }

    // Overdue is worked out from the due date (the backend leaves late fees as PENDING), and there is
    // no studentId filter on GET /api/v1/fees, so both are filtered here.
    override fun getFeeInvoicesByStatus(academyId: String, status: FeeStatus): Flow<List<FeeInvoice>> =
        getFeeInvoices(academyId).map { list -> list.filter { it.status == status } }

    override fun getFeeInvoicesByStudent(academyId: String, studentId: String): Flow<List<FeeInvoice>> =
        refreshTrigger.map {
            when (parseRoleOrNull(tokenStore.getRole())) {
                UserRole.STUDENT, UserRole.PARENT -> fetchInvoices(academyId).filter { it.studentId == studentId }
                else -> api.getAllPages<FeeDto>("/api/v1/fees") { parameter("studentId", studentId) }
                    .map { it.toDomain(academyId) }
            }
        }

    override suspend fun getFeeInvoice(academyId: String, feeId: String): Result<FeeInvoice> = runCatching {
        fetchInvoices(academyId).firstOrNull { it.id == feeId } ?: error("Invoice not found")
    }

    override suspend fun createFeeInvoice(invoice: FeeInvoice): Result<String> = runCatching {
        // A fee belongs to its student's branch.
        val student: ApiResponse<StudentDto> =
            api.requireSuccess(api.http.get("/api/v1/students/${invoice.studentId}")).body()
        val subAcademyId = student.data?.subAcademyId?.takeIf { it.isNotBlank() } ?: api.resolveDefaultSubAcademyId()
        val resp: ApiResponse<FeeDto> = api.requireSuccess(
            api.http.post("/api/v1/fees") {
                setBody(
                    CreateFeeDto(
                        subAcademyId = subAcademyId,
                        studentId = invoice.studentId,
                        title = invoice.title.ifBlank { "Monthly Fee" },
                        amount = invoice.amount,
                        dueDate = invoice.dueDate.toFormattedDate("yyyy-MM-dd"),
                        paymentDurationMonths = invoice.paymentDurationMonths,
                        paymentMode = invoice.paymentMode.ifBlank { null },
                        feeType = invoice.feeType.ifBlank { null },
                        notes = invoice.notes.ifBlank { null },
                        markPaidNow = invoice.markPaidNow.takeIf { it },
                        billingFrequency = invoice.billingFrequency.ifBlank { null }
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
                        title = invoice.title.ifBlank { "Monthly Fee" },
                        amount = invoice.amount,
                        dueDate = invoice.dueDate.toFormattedDate("yyyy-MM-dd"),
                        // OVERDUE is only derived in the app; the backend stores PENDING and PAID.
                        status = if (invoice.status == FeeStatus.PAID) "PAID" else "PENDING",
                        notes = invoice.notes.ifBlank { null }
                    )
                )
            }
        )
        refreshTrigger.tryEmit(Unit)
        Unit
    }

    override suspend fun markAsPaid(
        academyId: String,
        feeId: String,
        paymentMethod: String?,
        reference: String?
    ): Result<Unit> = runCatching {
        val invoice = getFeeInvoice(academyId, feeId).getOrThrow()
        // Part of the fee may already be paid; sending the full amount would be booked as advance credit.
        val ledger: ApiResponse<StudentLedgerDto> = api.requireSuccess(
            api.http.get("/api/v1/fees/students/${invoice.studentId}/ledger")
        ).body()
        val due = ledger.data?.fees.orEmpty().firstOrNull { it.feeId == feeId }?.remaining ?: invoice.amount
        if (due <= 0.0) error("This fee is already paid.")
        api.requireSuccess(
            api.http.post("/api/v1/fees/$feeId/pay") {
                setBody(
                    RecordPaymentDto(
                        amountPaid = due,
                        paymentMethod = paymentMethod?.ifBlank { null } ?: invoice.paymentMode.ifBlank { "CASH" },
                        referenceNo = reference?.ifBlank { null } ?: invoice.referenceNo.ifBlank { null },
                        notes = invoice.notes.ifBlank { null }
                    )
                )
            }
        )
        refreshTrigger.tryEmit(Unit)
        Unit
    }

    private fun feeStatus(raw: String, dueMillis: Long?): FeeStatus {
        val now = currentTimeMillis()
        return when {
            raw.equals("PAID", ignoreCase = true) -> FeeStatus.PAID
            raw.equals("OVERDUE", ignoreCase = true) -> FeeStatus.OVERDUE
            dueMillis != null && dueMillis < now && !isSameDay(dueMillis, now) -> FeeStatus.OVERDUE
            else -> FeeStatus.PENDING
        }
    }

    private fun FeeDto.toDomain(fallbackAcademyId: String): FeeInvoice {
        val due = isoToEpochMillis(dueDate)
        return FeeInvoice(
            id = id,
            academyId = academyId ?: fallbackAcademyId,
            studentId = studentId,
            amount = amount,
            dueDate = due ?: currentTimeMillis(),
            status = feeStatus(paymentStatus?.takeIf { it.isNotBlank() } ?: status, due),
            paidAt = isoToEpochMillis(paidAt),
            title = title.orEmpty().ifBlank { "Monthly Fee" },
            paymentDurationMonths = paymentDurationMonths,
            paymentMode = paymentMode.orEmpty(),
            feeType = feeType.orEmpty(),
            notes = notes.orEmpty(),
            billingFrequency = billingFrequency.orEmpty()
        )
    }

    private fun PortalFeeDto.toDomain(academyId: String, studentId: String): FeeInvoice {
        val due = isoToEpochMillis(dueDate)
        return FeeInvoice(
            id = id,
            academyId = academyId,
            studentId = studentId,
            amount = amount,
            dueDate = due ?: currentTimeMillis(),
            status = feeStatus(status, due),
            paidAt = isoToEpochMillis(paidAt),
            title = title.orEmpty().ifBlank { "Monthly Fee" },
            paymentMode = paymentMode.orEmpty(),
            feeType = feeType.orEmpty(),
            notes = notes.orEmpty()
        )
    }
}

class ApiCoachRepository(
    private val api: AcademyApiClient
) : CoachRepository {

    private val refreshTrigger = MutableSharedFlow<Unit>(
        replay = 1,
        onBufferOverflow = BufferOverflow.DROP_OLDEST
    ).apply { tryEmit(Unit) }

    override fun getCoaches(academyId: String): Flow<List<Coach>> = refreshTrigger.map {
        api.getAllPages<CoachDto>("/api/v1/coaches").map { it.toDomain(academyId) }
    }

    override suspend fun getCoach(academyId: String, coachId: String): Result<Coach> = runCatching {
        api.getAllPages<CoachDto>("/api/v1/coaches").firstOrNull { it.id == coachId }?.toDomain(academyId)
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
                        sports = coach.sports.ifBlank { null },
                        specialization = coach.specialization.ifBlank { null },
                        dateOfBirth = coach.dateOfBirth.ifBlank { null },
                        joiningDate = coach.joiningDate.ifBlank { null },
                        salary = coach.salary.takeIf { it > 0.0 },
                        rfidUid = coach.rfidUid.trim().ifBlank { null },
                        assignedLocationIds = coach.assignedLocationIds.takeIf { !coach.allLocations && it.isNotEmpty() },
                        allLocations = coach.allLocations
                    )
                )
            }
        ).body()
        val id = resp.data?.id ?: error(resp.message ?: "Failed to create coach")
        refreshTrigger.tryEmit(Unit)
        id
    }

    override suspend fun updateCoach(coach: Coach): Result<Unit> = runCatching {
        val existing = api.getAllPages<CoachDto>("/api/v1/coaches").firstOrNull { it.id == coach.id }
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
                        specialization = coach.specialization.ifBlank { existing?.specialization },
                        // Not edited in the app; keep the server's values so the PUT doesn't clear them.
                        status = existing?.status ?: "ACTIVE",
                        dateOfBirth = coach.dateOfBirth.ifBlank { existing?.dateOfBirth },
                        joiningDate = coach.joiningDate.ifBlank { existing?.joiningDate },
                        salary = coach.salary.takeIf { it > 0.0 } ?: existing?.salary,
                        rfidUid = coach.rfidUid.trim().ifBlank { null },
                        assignedLocationIds = coach.assignedLocationIds.takeIf { !coach.allLocations && it.isNotEmpty() },
                        allLocations = coach.allLocations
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
        userId = userId.orEmpty(),
        academyId = academyId ?: fallbackAcademyId,
        name = fullName,
        phone = phone.orEmpty(),
        batchIds = assignedBatchNames.orEmpty(),
        salary = salary ?: 0.0,
        email = email.orEmpty(),
        title = title.orEmpty(),
        gender = gender.orEmpty(),
        sports = sports.orEmpty(),
        specialization = specialization.orEmpty(),
        dateOfBirth = dateOfBirth.orEmpty(),
        joiningDate = joiningDate.orEmpty(),
        rfidUid = rfidUid.orEmpty(),
        assignedLocationIds = assignedLocationIds.orEmpty(),
        allLocations = allLocations ?: true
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
        api.getAllPages<NotificationDto>("/api/v1/notifications").map {
            AppNotification(
                id = it.id,
                title = it.title,
                body = it.message,
                timestamp = isoToEpochMillis(it.createdAt) ?: currentTimeMillis(),
                targetRole = it.audience.orEmpty(),
                academyId = it.academyId ?: academyId
            )
        }
    }

    override suspend fun sendNotification(notification: AppNotification): Result<String> = runCatching {
        val resp: ApiResponse<NotificationDto> = api.requireSuccess(
            api.http.post("/api/v1/notifications") {
                setBody(
                    CreateNotificationDto(
                        title = notification.title,
                        message = notification.body,
                        audience = notification.targetRole.ifBlank { "ALL" },
                        channel = notification.channel.ifBlank { null },
                        updateType = notification.updateType.ifBlank { null },
                        pinned = notification.pinned.takeIf { it },
                        important = notification.important.takeIf { it },
                        youtubeUrl = notification.youtubeUrl.ifBlank { null },
                        targetType = notification.targetType.ifBlank { null },
                        recipientUserId = notification.recipientUserId.ifBlank { null },
                        academyId = notification.academyId.ifBlank { null },
                        actionUrl = notification.actionUrl.ifBlank { null }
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
        "fee_transactions" -> "/api/v1/fees/transactions"
        "batch_signups" -> "/api/v1/batch-signups"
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
            "paymentGatewayEnabled", "razorpayKeyId", "razorpayKeySecret", "webhookSecret",
            "dueDay", "sports"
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
        val all = mutableListOf<JsonElement>()
        var page = 0
        while (true) {
            val elem: JsonElement = api.requireSuccess(
                api.http.get(endpointFor(collection)) {
                    parameter("page", page)
                    parameter("size", API_PAGE_SIZE)
                }
            ).body()
            val data = (elem as? JsonObject)?.get("data") ?: elem
            if (data is JsonArray) {
                // Plain lists aren't paged.
                all.addAll(data)
                break
            }
            val paged = data as? JsonObject ?: break
            val items = paged["items"] as? JsonArray ?: break
            all.addAll(items)
            page++
            val totalPages = (paged["totalPages"] as? JsonPrimitive)?.longOrNull ?: 1L
            if (items.isEmpty() || page >= totalPages) break
        }
        all.mapNotNull { item ->
            (item as? JsonObject)?.mapValues { it.value.toAnyOrNull() }
        }
    }

    private suspend fun enrichSubAcademyIfNeeded(collection: String, item: Map<String, Any>): Map<String, Any> {
        if (collection in setOf("enquiries", "dropouts", "operations_managers") && !item.containsKey("subAcademyId")) {
            val subAcademyId = runCatching { api.resolveDefaultSubAcademyId() }.getOrNull()
            if (!subAcademyId.isNullOrBlank()) {
                return item + ("subAcademyId" to subAcademyId)
            }
        }
        return item
    }

    override suspend fun addCollectionItem(
        academyId: String,
        collection: String,
        item: Map<String, Any>
    ): Result<String> = runCatching {
        val enriched = enrichSubAcademyIfNeeded(collection, item)
        val elem: JsonElement = api.requireSuccess(
            api.http.post(endpointFor(collection)) {
                setBody(enriched.toJsonObject())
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
        val enriched = enrichSubAcademyIfNeeded(collection, item)
        api.requireSuccess(
            api.http.put("${endpointFor(collection)}/$id") {
                setBody(enriched.toJsonObject())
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

    override suspend fun uploadFile(
        path: String,
        bytes: ByteArray,
        fileName: String,
        mimeType: String,
        fieldName: String
    ): Result<Map<String, Any?>> = runCatching {
        val elem: JsonElement = api.requireSuccess(
            api.http.submitFormWithBinaryData(
                url = path,
                formData = formData {
                    append(
                        key = fieldName,
                        value = bytes,
                        headers = Headers.build {
                            append(HttpHeaders.ContentType, mimeType)
                            append(HttpHeaders.ContentDisposition, "filename=\"$fileName\"")
                        }
                    )
                }
            )
        ).body()
        elem.unwrapDataMap()
    }

    override suspend fun submitMultipartJson(
        path: String,
        data: Map<String, Any>,
        fileFieldName: String,
        bytes: ByteArray,
        fileName: String,
        mimeType: String
    ): Result<Map<String, Any?>> = runCatching {
        val jsonBody = data.toJsonObject().toString()
        val elem: JsonElement = api.requireSuccess(
            api.http.submitFormWithBinaryData(
                url = path,
                formData = formData {
                    append(
                        key = "data",
                        value = jsonBody,
                        headers = Headers.build {
                            append(HttpHeaders.ContentType, "application/json")
                        }
                    )
                    append(
                        key = fileFieldName,
                        value = bytes,
                        headers = Headers.build {
                            append(HttpHeaders.ContentType, mimeType)
                            append(HttpHeaders.ContentDisposition, "filename=\"$fileName\"")
                        }
                    )
                }
            )
        ).body()
        elem.unwrapDataMap()
    }
}
