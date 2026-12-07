package com.academymanager.domain.model

enum class AttendanceStatus {
    PRESENT, ABSENT, LATE
}

data class AttendanceRecord(
    val studentId: String = "",
    val status: AttendanceStatus = AttendanceStatus.ABSENT
)

data class AttendanceSession(
    val id: String = "",
    val batchId: String = "",
    val date: Long = System.currentTimeMillis(),
    val records: List<AttendanceRecord> = emptyList()
)
