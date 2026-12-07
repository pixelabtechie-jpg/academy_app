package com.academymanager.app.data.repository

import com.academymanager.app.data.remote.FirebaseDataSource
import com.academymanager.app.domain.model.Coach
import com.academymanager.app.domain.repository.CoachRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class CoachRepositoryImpl @Inject constructor(
    private val firebaseDataSource: FirebaseDataSource
) : CoachRepository {

    override fun getCoaches(academyId: String): Flow<List<Coach>> = flow {
        val data = firebaseDataSource.getCoaches(academyId)
        emit(data.map { it.toCoach() })
    }

    override suspend fun getCoach(academyId: String, coachId: String): Result<Coach> {
        return try {
            val data = firebaseDataSource.getCoach(academyId, coachId)
                ?: return Result.failure(Exception("Coach not found"))
            Result.success(data.toCoach())
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun addCoach(coach: Coach): Result<String> {
        return try {
            val id = firebaseDataSource.addCoach(coach.academyId, coach.toMap())
            Result.success(id)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun updateCoach(coach: Coach): Result<Unit> {
        return try {
            firebaseDataSource.updateCoach(coach.academyId, coach.id, coach.toMap())
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun deleteCoach(academyId: String, coachId: String): Result<Unit> {
        return try {
            firebaseDataSource.deleteCoach(academyId, coachId)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    @Suppress("UNCHECKED_CAST")
    private fun Map<String, Any?>.toCoach(): Coach = Coach(
        id = this["id"] as? String ?: "",
        academyId = this["academyId"] as? String ?: "",
        name = this["name"] as? String ?: "",
        phone = this["phone"] as? String ?: "",
        batchIds = (this["batchIds"] as? List<String>) ?: emptyList(),
        salary = (this["salary"] as? Double) ?: 0.0
    )

    private fun Coach.toMap(): Map<String, Any> = mapOf(
        "academyId" to academyId,
        "name" to name,
        "phone" to phone,
        "batchIds" to batchIds,
        "salary" to salary
    )
}
