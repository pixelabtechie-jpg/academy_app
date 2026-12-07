package com.academymanager.app.domain.usecase

import com.academymanager.app.domain.model.UserProfile
import com.academymanager.app.domain.repository.AuthRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetCurrentUserProfileUseCase @Inject constructor(
    private val authRepository: AuthRepository
) {
    operator fun invoke(): Flow<UserProfile?> = authRepository.getCurrentUser()
}
