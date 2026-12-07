package com.academymanager.app.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "fee_invoices")
data class FeeInvoiceEntity(
    @PrimaryKey val id: String,
    val academyId: String,
    val studentId: String,
    val amount: Double,
    val dueDate: Long,
    val status: String,
    val paidAt: Long?
)
