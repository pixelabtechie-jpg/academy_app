package com.academymanager.domain.model

import com.academymanager.core.common.currentTimeMillis

enum class AttendanceStatus {
    PRESENT, ABSENT, LATE, LEAVE, EXCUSED
}

data class AttendanceRecord(
    val studentId: String = "",
    val status: AttendanceStatus = AttendanceStatus.ABSENT,
    val remarks: String = ""
)

data class AttendanceSession(
    val id: String = "",
    val batchId: String = "",
    val date: Long = currentTimeMillis(),
    val records: List<AttendanceRecord> = emptyList()
)
