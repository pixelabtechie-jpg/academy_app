package com.arenaflow.academy.domain.usecase

import com.arenaflow.academy.domain.repository.FeeRepository
import javax.inject.Inject

class RecordFeePaymentUseCase @Inject constructor(
    private val feeRepository: FeeRepository
) {
    suspend operator fun invoke(academyId: String, feeId: String): Result<Unit> {
        return feeRepository.markAsPaid(academyId, feeId)
    }
}
