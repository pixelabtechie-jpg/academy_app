package com.academymanager.domain.repository

import com.academymanager.domain.model.Coach
import kotlinx.coroutines.flow.Flow

interface CoachRepository {
    fun getCoaches(academyId: String): Flow<List<Coach>>
    suspend fun getCoach(academyId: String, coachId: String): Result<Coach>
    suspend fun addCoach(coach: Coach): Result<String>
    suspend fun updateCoach(coach: Coach): Result<Unit>
    suspend fun deleteCoach(academyId: String, coachId: String): Result<Unit>
}
