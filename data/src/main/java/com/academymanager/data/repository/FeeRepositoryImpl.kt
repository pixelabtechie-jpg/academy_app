package com.academymanager.data.repository

import com.academymanager.data.remote.FirebaseDataSource
import com.academymanager.domain.model.FeeInvoice
import com.academymanager.domain.model.FeeStatus
import com.academymanager.domain.repository.FeeRepository
import com.google.firebase.Timestamp
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class FeeRepositoryImpl @Inject constructor(
    private val firebaseDataSource: FirebaseDataSource
) : FeeRepository {

    override fun getFeeInvoices(academyId: String): Flow<List<FeeInvoice>> = flow {
        val data = firebaseDataSource.getFeeInvoices(academyId)
        emit(data.map { it.toFeeInvoice() })
    }

    override fun getFeeInvoicesByStudent(academyId: String, studentId: String): Flow<List<FeeInvoice>> = flow {
        val data = firebaseDataSource.getFeeInvoices(academyId)
        emit(data.map { it.toFeeInvoice() }.filter { it.studentId == studentId })
    }

    override fun getFeeInvoicesByStatus(academyId: String, status: FeeStatus): Flow<List<FeeInvoice>> = flow {
        val data = firebaseDataSource.getFeeInvoices(academyId)
        emit(data.map { it.toFeeInvoice() }.filter { it.status == status })
    }

    override suspend fun getFeeInvoice(academyId: String, feeId: String): Result<FeeInvoice> {
        return try {
            val data = firebaseDataSource.getFeeInvoice(academyId, feeId)
                ?: return Result.failure(Exception("Fee invoice not found"))
            Result.success(data.toFeeInvoice())
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun createFeeInvoice(invoice: FeeInvoice): Result<String> {
        return try {
            val id = firebaseDataSource.createFeeInvoice(invoice.academyId, invoice.toMap())
            Result.success(id)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun updateFeeInvoice(academyId: String, invoice: FeeInvoice): Result<Unit> {
        return try {
            firebaseDataSource.updateFeeInvoice(academyId, invoice.id, invoice.toMap())
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun markAsPaid(academyId: String, feeId: String): Result<Unit> {
        return try {
            val data = mapOf(
                "status" to FeeStatus.PAID.name,
                "paidAt" to Timestamp.now()
            )
            firebaseDataSource.updateFeeInvoice(academyId, feeId, data)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private fun Map<String, Any?>.toFeeInvoice(): FeeInvoice = FeeInvoice(
        id = this["id"] as? String ?: "",
        academyId = this["academyId"] as? String ?: "",
        studentId = this["studentId"] as? String ?: "",
        amount = (this["amount"] as? Double) ?: 0.0,
        dueDate = (this["dueDate"] as? Timestamp)?.toDate()?.time
            ?: (this["dueDate"] as? Number)?.toLong()
            ?: System.currentTimeMillis(),
        status = FeeStatus.valueOf(this["status"] as? String ?: "PENDING"),
        paidAt = (this["paidAt"] as? Timestamp)?.toDate()?.time
            ?: (this["paidAt"] as? Number)?.toLong()
    )

    private fun FeeInvoice.toMap(): Map<String, Any> {
        val map = mutableMapOf<String, Any>(
            "academyId" to academyId,
            "studentId" to studentId,
            "amount" to amount,
            "dueDate" to Timestamp(java.util.Date(dueDate)),
            "status" to status.name
        )
        paidAt?.let { map["paidAt"] = Timestamp(java.util.Date(it)) }
        return map
    }
}
