package com.academymanager.data.remote.dto

import kotlinx.serialization.Serializable

@Serializable
data class ApiResponse<T>(
    val success: Boolean = false,
    val message: String? = null,
    val data: T? = null
)

@Serializable
data class PagedResponse<T>(
    val items: List<T> = emptyList(),
    val page: Int = 0,
    val size: Int = 0,
    val totalElements: Long = 0,
    val totalPages: Int = 0
)

@Serializable
data class LoginRequestDto(
    val identifier: String? = null,
    val email: String? = null,
    val password: String,
    val deviceInfo: String? = "Mobile App"
)

@Serializable
data class UserResponseDto(
    val id: String = "",
    val fullName: String? = null,
    val username: String? = null,
    val email: String? = null,
    val phone: String? = null,
    val role: String? = null,
    val primaryRole: String? = null,
    val academyId: String? = null,
    val academyName: String? = null,
    val academyLogoUrl: String? = null,
    val coachId: String? = null,
    val studentId: String? = null
)

@Serializable
data class LoginResponseDto(
    val accessToken: String = "",
    val expiresInSeconds: Long = 0,
    val user: UserResponseDto = UserResponseDto()
)

/** Mirrors backend `StudentDtos.StudentResponse`. */
@Serializable
data class StudentDto(
    val id: String = "",
    val academyId: String? = null,
    val subAcademyId: String? = null,
    val branchName: String? = null,
    val userId: String? = null,
    val parentUserId: String? = null,
    val studentUsername: String? = null,
    val parentUsername: String? = null,
    val admissionNumber: String? = null,
    val fullName: String = "",
    val email: String? = null,
    val phone: String? = null,
    val dateOfBirth: String? = null,
    val status: String? = null,
    val gender: String? = null,
    val monthlyFee: Double? = null,
    val nextFeeDueDate: String? = null,
    val joiningDate: String? = null,
    val bloodGroup: String? = null,
    val residentialAddress: String? = null,
    val medicalInfo: String? = null,
    val additionalInfo: String? = null,
    val parentName: String? = null,
    val parentPhone: String? = null,
    val parentEmail: String? = null,
    val enrolledAt: String? = null,
    val createdAt: String? = null,
    val batchNames: List<String>? = null,
    val pendingFeeAmount: Double? = null,
    val generatedCredentials: GeneratedCredentialsDto? = null,
    val alternatePhone: String? = null,
    val photoUrl: String? = null,
    val rfidUid: String? = null
)

@Serializable
data class GeneratedCredentialsDto(
    val studentUsername: String? = null,
    val studentTemporaryPassword: String? = null,
    val parentUsername: String? = null,
    val parentTemporaryPassword: String? = null
)

/**
 * Mirrors backend `StudentDtos.StudentUpsertRequest` (POST and PUT /api/v1/students).
 * PUT overwrites every profile field with what is sent, so updates must send the full record.
 * `batchIds = null` leaves batch enrollments untouched; a list replaces them.
 */
@Serializable
data class StudentUpsertDto(
    val subAcademyId: String,
    val admissionNumber: String,
    val fullName: String,
    val email: String? = null,
    val phone: String? = null,
    val dateOfBirth: String? = null,
    val status: String? = null,
    val gender: String? = null,
    val monthlyFee: Double? = null,
    val nextFeeDueDate: String? = null,
    val joiningDate: String? = null,
    val bloodGroup: String? = null,
    val residentialAddress: String? = null,
    val medicalInfo: String? = null,
    val additionalInfo: String? = null,
    val parentName: String? = null,
    val parentPhone: String? = null,
    val parentEmail: String? = null,
    val batchIds: List<String>? = null,
    val alternatePhone: String? = null,
    val photoUrl: String? = null,
    val rfidUid: String? = null,
    val coachNotes: List<String>? = null
)

@Serializable
data class BatchDto(
    val id: String = "",
    val academyId: String? = null,
    val name: String = "",
    val code: String? = null,
    val courseId: String? = null,
    val sport: String? = null,
    val coachId: String? = null,
    val subAcademyId: String? = null,
    val branchName: String? = null,
    val capacity: Int? = null,
    val defaultFee: Double? = null,
    val startTime: String? = null,
    val endTime: String? = null,
    val daysOfWeek: String? = null,
    val startDate: String? = null,
    val endDate: String? = null,
    val status: String? = null
)

/** PUT /batches/{id} sets startDate/endDate to whatever is sent (null clears them). */
@Serializable
data class CreateBatchDto(
    val subAcademyId: String,
    val courseId: String,
    val code: String,
    val name: String,
    val sport: String? = null,
    val coachId: String? = null,
    val capacity: Int = 20,
    val defaultFee: Double = 0.0,
    val startTime: String = "09:00",
    val endTime: String = "10:00",
    val daysOfWeek: String? = null,
    val startDate: String? = null,
    val endDate: String? = null,
    val status: String? = null
)

@Serializable
data class AttendanceDto(
    val id: String = "",
    val batchId: String = "",
    val studentId: String = "",
    val attendanceDate: String = "",
    val status: String? = null,
    val remarks: String? = null
)

@Serializable
data class BatchRosterStudentDto(
    val studentId: String = "",
    val admissionNumber: String? = null,
    val fullName: String? = null,
    val attendanceId: String? = null,
    val status: String? = null,
    val remarks: String? = null
)

@Serializable
data class BatchAttendanceSheetDto(
    val batchId: String = "",
    val batchName: String? = null,
    val subAcademyId: String? = null,
    val attendanceDate: String? = null,
    val students: List<BatchRosterStudentDto> = emptyList()
)

@Serializable
data class StudentAttendanceHistoryDto(
    val studentId: String = "",
    val studentName: String? = null,
    val records: List<AttendanceDto> = emptyList()
)

@Serializable
data class MarkAttendanceItemDto(
    val studentId: String,
    val status: String,
    val remarks: String? = null
)

@Serializable
data class MarkAttendanceRequestDto(
    val subAcademyId: String? = null,
    val batchId: String,
    val attendanceDate: String,
    val items: List<MarkAttendanceItemDto>,
    val allowUpdate: Boolean = true
)

@Serializable
data class FeeDto(
    val id: String = "",
    val academyId: String? = null,
    val subAcademyId: String? = null,
    val studentId: String = "",
    val title: String? = null,
    val amount: Double = 0.0,
    val dueDate: String? = null,
    val status: String = "PENDING",
    val paidAt: String? = null,
    val paymentDurationMonths: Int? = null,
    val paymentMode: String? = null,
    val feeType: String? = null,
    val notes: String? = null,
    val billingFrequency: String? = null,
    val totalAmount: Double? = null,
    val paidAmount: Double? = null,
    val remainingAmount: Double? = null,
    val paymentStatus: String? = null
)

@Serializable
data class CreateFeeDto(
    val subAcademyId: String,
    val studentId: String,
    val title: String = "Monthly Fee",
    val amount: Double,
    val dueDate: String,
    val paymentDurationMonths: Int? = null,
    val paymentMode: String? = null,
    val feeType: String? = null,
    val notes: String? = null,
    val markPaidNow: Boolean? = null,
    val billingFrequency: String? = null
)

@Serializable
data class UpdateFeeDto(
    val title: String = "Monthly Fee",
    val amount: Double,
    val dueDate: String,
    val status: String? = null,
    val notes: String? = null
)

@Serializable
data class RecordPaymentDto(
    val amountPaid: Double,
    val paymentMethod: String = "CASH",
    val referenceNo: String? = null,
    val notes: String? = null,
    val receivedOn: String? = null
)

@Serializable
data class CoachDto(
    val id: String = "",
    val userId: String? = null,
    val academyId: String? = null,
    val subAcademyId: String? = null,
    val fullName: String = "",
    val phone: String? = null,
    val email: String? = null,
    val sports: String? = null,
    val title: String? = null,
    val gender: String? = null,
    val assignedBatchNames: List<String>? = null,
    val specialization: String? = null,
    val status: String? = null,
    val dateOfBirth: String? = null,
    val joiningDate: String? = null,
    val salary: Double? = null,
    val rfidUid: String? = null,
    val assignedLocationIds: List<String>? = null,
    val allLocations: Boolean? = null
)

@Serializable
data class CreateCoachDto(
    val subAcademyId: String,
    val fullName: String,
    val phone: String? = null,
    val email: String? = null,
    val password: String? = null,
    val title: String? = null,
    val gender: String? = null,
    val sports: String? = null,
    val specialization: String? = null,
    val status: String? = "ACTIVE",
    /** PUT /coaches/{id} sets dateOfBirth to whatever is sent (null clears it). */
    val dateOfBirth: String? = null,
    val joiningDate: String? = null,
    val salary: Double? = null,
    val rfidUid: String? = null,
    val assignedLocationIds: List<String>? = null,
    val allLocations: Boolean? = null
)

@Serializable
data class BranchDto(
    val id: String = "",
    val academyId: String? = null,
    val name: String = "",
    val code: String? = null,
    val status: String? = null
)

@Serializable
data class CourseDto(
    val id: String = "",
    val academyId: String? = null,
    val name: String = "",
    val code: String? = null
)

@Serializable
data class CreateCourseDto(
    val name: String,
    val code: String
)

@Serializable
data class NotificationDto(
    val id: String = "",
    val academyId: String? = null,
    val title: String = "",
    val message: String = "",
    val audience: String? = null,
    val createdAt: String? = null
)

@Serializable
data class CreateNotificationDto(
    val title: String,
    val message: String,
    val audience: String = "ALL",
    val channel: String? = null,
    val updateType: String? = null,
    val pinned: Boolean? = null,
    val important: Boolean? = null,
    val youtubeUrl: String? = null,
    val targetType: String? = null,
    val recipientUserId: String? = null,
    val academyId: String? = null,
    val actionUrl: String? = null
)

/** The part of GET /api/v1/coach-attendance/context needed to find a coach's own record. */
@Serializable
data class CoachContextDto(
    val coachId: String? = null
)

@Serializable
data class StudentLedgerDto(
    val fees: List<LedgerFeeDto> = emptyList()
)

@Serializable
data class LedgerFeeDto(
    val feeId: String = "",
    val remaining: Double = 0.0
)

/** GET /api/parent/students items and the `profile` of the portal responses. */
@Serializable
data class PortalProfileDto(
    val studentId: String = "",
    val fullName: String? = null
)

/** GET /api/student/fees and /api/parent/students/{id}/fees. */
@Serializable
data class PortalFeesDto(
    val profile: PortalProfileDto? = null,
    val allFees: List<PortalFeeDto> = emptyList()
)

@Serializable
data class PortalFeeDto(
    val id: String = "",
    val title: String? = null,
    val feeType: String? = null,
    val amount: Double = 0.0,
    val dueDate: String? = null,
    val status: String = "PENDING",
    val paymentMode: String? = null,
    val notes: String? = null,
    val paidAt: String? = null
)
