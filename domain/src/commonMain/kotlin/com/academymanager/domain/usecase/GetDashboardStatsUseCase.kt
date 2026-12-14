package com.academymanager.domain.usecase

import com.academymanager.domain.model.FeeStatus
import com.academymanager.domain.repository.BatchRepository
import com.academymanager.domain.repository.FeeRepository
import com.academymanager.domain.repository.StudentRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.catch

data class DashboardStats(
    val totalStudents: Int = 0,
    val totalBatches: Int = 0,
    val pendingFees: Int = 0,
    val overdueFees: Int = 0,
    val todayBatchCount: Int = 0
)

class GetDashboardStatsUseCase(
    private val studentRepository: StudentRepository,
    private val batchRepository: BatchRepository,
    private val feeRepository: FeeRepository
) {
    operator fun invoke(academyId: String): Flow<DashboardStats> {
        // One list being unavailable (for example, no permission) must not blank the other counts.
        return combine(
            studentRepository.getStudents(academyId).catch { emit(emptyList()) },
            batchRepository.getBatches(academyId).catch { emit(emptyList()) },
            feeRepository.getFeeInvoices(academyId).catch { emit(emptyList()) }
        ) { students, batches, invoices ->
            DashboardStats(
                totalStudents = students.size,
                totalBatches = batches.size,
                pendingFees = invoices.count { it.status == FeeStatus.PENDING },
                overdueFees = invoices.count { it.status == FeeStatus.OVERDUE },
                todayBatchCount = batches.size
            )
        }
    }
}
