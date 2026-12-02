package com.arenaflow.academy.domain.usecase

import com.arenaflow.academy.domain.model.UserProfile
import com.arenaflow.academy.domain.repository.AuthRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetCurrentUserProfileUseCase @Inject constructor(
    private val authRepository: AuthRepository
) {
    operator fun invoke(): Flow<UserProfile?> = authRepository.getCurrentUser()
}
