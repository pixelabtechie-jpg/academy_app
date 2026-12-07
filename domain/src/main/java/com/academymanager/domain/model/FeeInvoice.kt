package com.academymanager.domain.model

enum class FeeStatus {
    PAID, PENDING, OVERDUE
}

data class FeeInvoice(
    val id: String = "",
    val academyId: String = "",
    val studentId: String = "",
    val amount: Double = 0.0,
    val dueDate: Long = System.currentTimeMillis(),
    val status: FeeStatus = FeeStatus.PENDING,
    val paidAt: Long? = null
)
