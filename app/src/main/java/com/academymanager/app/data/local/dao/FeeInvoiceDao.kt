package com.academymanager.app.data.local.dao

import androidx.room.*
import com.academymanager.app.data.local.entity.FeeInvoiceEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface FeeInvoiceDao {
    @Query("SELECT * FROM fee_invoices WHERE academyId = :academyId")
    fun getFeeInvoices(academyId: String): Flow<List<FeeInvoiceEntity>>

    @Query("SELECT * FROM fee_invoices WHERE studentId = :studentId")
    fun getFeeInvoicesByStudent(studentId: String): Flow<List<FeeInvoiceEntity>>

    @Query("SELECT * FROM fee_invoices WHERE academyId = :academyId AND status = :status")
    fun getFeeInvoicesByStatus(academyId: String, status: String): Flow<List<FeeInvoiceEntity>>

    @Query("SELECT * FROM fee_invoices WHERE id = :feeId")
    suspend fun getFeeInvoice(feeId: String): FeeInvoiceEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFeeInvoice(invoice: FeeInvoiceEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFeeInvoices(invoices: List<FeeInvoiceEntity>)

    @Update
    suspend fun updateFeeInvoice(invoice: FeeInvoiceEntity)
}
