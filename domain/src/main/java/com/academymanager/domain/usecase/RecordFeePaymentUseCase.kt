package com.academymanager.domain.usecase

import com.academymanager.domain.repository.FeeRepository
import javax.inject.Inject

class RecordFeePaymentUseCase @Inject constructor(
    private val feeRepository: FeeRepository
) {
    suspend operator fun invoke(academyId: String, feeId: String): Result<Unit> {
        return feeRepository.markAsPaid(academyId, feeId)
    }
}
