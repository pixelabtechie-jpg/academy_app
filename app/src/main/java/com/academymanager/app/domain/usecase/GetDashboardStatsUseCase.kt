package com.academymanager.app.domain.usecase

import com.academymanager.app.domain.model.FeeStatus
import com.academymanager.app.domain.repository.BatchRepository
import com.academymanager.app.domain.repository.FeeRepository
import com.academymanager.app.domain.repository.StudentRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import javax.inject.Inject

data class DashboardStats(
    val totalStudents: Int = 0,
    val totalBatches: Int = 0,
    val pendingFees: Int = 0,
    val overdueFees: Int = 0,
    val todayBatchCount: Int = 0
)

class GetDashboardStatsUseCase @Inject constructor(
    private val studentRepository: StudentRepository,
    private val batchRepository: BatchRepository,
    private val feeRepository: FeeRepository
) {
    operator fun invoke(academyId: String): Flow<DashboardStats> {
        return combine(
            studentRepository.getStudents(academyId),
            batchRepository.getBatches(academyId),
            feeRepository.getFeeInvoicesByStatus(academyId, FeeStatus.PENDING),
            feeRepository.getFeeInvoicesByStatus(academyId, FeeStatus.OVERDUE)
        ) { students, batches, pendingInvoices, overdueInvoices ->
            DashboardStats(
                totalStudents = students.size,
                totalBatches = batches.size,
                pendingFees = pendingInvoices.size,
                overdueFees = overdueInvoices.size,
                todayBatchCount = batches.size
            )
        }
    }
}
