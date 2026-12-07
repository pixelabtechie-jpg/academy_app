package com.academymanager.app.core.util

import androidx.compose.ui.graphics.Color
import com.academymanager.domain.model.AttendanceStatus
import com.academymanager.domain.model.FeeStatus

fun FeeStatus.toColor(): Color = when (this) {
    FeeStatus.PAID -> Color(0xFF00C853)
    FeeStatus.PENDING -> Color(0xFFFF6D00)
    FeeStatus.OVERDUE -> Color(0xFFB00020)
}

fun FeeStatus.toLabel(): String = when (this) {
    FeeStatus.PAID -> "Paid"
    FeeStatus.PENDING -> "Pending"
    FeeStatus.OVERDUE -> "Overdue"
}

fun AttendanceStatus.toColor(): Color = when (this) {
    AttendanceStatus.PRESENT -> Color(0xFF00C853)
    AttendanceStatus.ABSENT -> Color(0xFFB00020)
    AttendanceStatus.LATE -> Color(0xFFFF6D00)
}

fun AttendanceStatus.toLabel(): String = when (this) {
    AttendanceStatus.PRESENT -> "Present"
    AttendanceStatus.ABSENT -> "Absent"
    AttendanceStatus.LATE -> "Late"
}
