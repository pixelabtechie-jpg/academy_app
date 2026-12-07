package com.academymanager.app.domain.model

import com.google.firebase.Timestamp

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
    val date: Timestamp = Timestamp.now(),
    val records: List<AttendanceRecord> = emptyList()
)
