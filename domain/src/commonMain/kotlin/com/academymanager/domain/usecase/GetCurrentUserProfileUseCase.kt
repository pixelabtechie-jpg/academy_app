package com.academymanager.domain.usecase

import com.academymanager.domain.model.UserProfile
import com.academymanager.domain.repository.AuthRepository
import kotlinx.coroutines.flow.Flow

class GetCurrentUserProfileUseCase(
    private val authRepository: AuthRepository
) {
    operator fun invoke(): Flow<UserProfile?> = authRepository.getCurrentUser()
}
