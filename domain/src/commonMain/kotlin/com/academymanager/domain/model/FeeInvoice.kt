package com.academymanager.domain.model

import com.academymanager.core.common.currentTimeMillis

enum class FeeStatus {
    PAID, PENDING, OVERDUE
}

data class FeeInvoice(
    val id: String = "",
    val academyId: String = "",
    val studentId: String = "",
    val amount: Double = 0.0,
    val dueDate: Long = currentTimeMillis(),
    val status: FeeStatus = FeeStatus.PENDING,
    val paidAt: Long? = null
)
