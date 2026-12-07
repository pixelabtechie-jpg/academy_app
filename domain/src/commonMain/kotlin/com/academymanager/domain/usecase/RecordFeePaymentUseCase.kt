package com.academymanager.domain.usecase

import com.academymanager.domain.repository.FeeRepository

class RecordFeePaymentUseCase(
    private val feeRepository: FeeRepository
) {
    suspend operator fun invoke(academyId: String, feeId: String): Result<Unit> {
        return feeRepository.markAsPaid(academyId, feeId)
    }
}
