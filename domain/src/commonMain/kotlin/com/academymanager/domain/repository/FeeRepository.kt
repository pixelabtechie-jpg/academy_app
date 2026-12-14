package com.academymanager.domain.repository

import com.academymanager.domain.model.FeeInvoice
import com.academymanager.domain.model.FeeStatus
import kotlinx.coroutines.flow.Flow

interface FeeRepository {
    fun getFeeInvoices(academyId: String): Flow<List<FeeInvoice>>
    fun getFeeInvoicesByStudent(academyId: String, studentId: String): Flow<List<FeeInvoice>>
    fun getFeeInvoicesByStatus(academyId: String, status: FeeStatus): Flow<List<FeeInvoice>>
    suspend fun getFeeInvoice(academyId: String, feeId: String): Result<FeeInvoice>
    suspend fun createFeeInvoice(invoice: FeeInvoice): Result<String>
    suspend fun updateFeeInvoice(academyId: String, invoice: FeeInvoice): Result<Unit>
    suspend fun markAsPaid(academyId: String, feeId: String, paymentMethod: String? = null, reference: String? = null): Result<Unit>
}
