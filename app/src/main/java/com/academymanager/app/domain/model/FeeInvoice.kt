package com.academymanager.app.domain.model

import com.google.firebase.Timestamp

enum class FeeStatus {
    PAID, PENDING, OVERDUE
}

data class FeeInvoice(
    val id: String = "",
    val academyId: String = "",
    val studentId: String = "",
    val amount: Double = 0.0,
    val dueDate: Timestamp = Timestamp.now(),
    val status: FeeStatus = FeeStatus.PENDING,
    val paidAt: Timestamp? = null
)
