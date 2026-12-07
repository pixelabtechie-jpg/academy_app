package com.academymanager.app.data.repository

import com.academymanager.app.data.remote.FirebaseDataSource
import com.academymanager.app.domain.model.Batch
import com.academymanager.app.domain.model.BatchSchedule
import com.academymanager.app.domain.repository.BatchRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import java.time.DayOfWeek
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class BatchRepositoryImpl @Inject constructor(
    private val firebaseDataSource: FirebaseDataSource
) : BatchRepository {

    override fun getBatches(academyId: String): Flow<List<Batch>> = flow {
        val data = firebaseDataSource.getBatches(academyId)
        emit(data.map { it.toBatch() })
    }

    override suspend fun getBatch(academyId: String, batchId: String): Result<Batch> {
        return try {
            val data = firebaseDataSource.getBatch(academyId, batchId)
                ?: return Result.failure(Exception("Batch not found"))
            Result.success(data.toBatch())
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun addBatch(batch: Batch): Result<String> {
        return try {
            val id = firebaseDataSource.addBatch(batch.academyId, batch.toMap())
            Result.success(id)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun updateBatch(batch: Batch): Result<Unit> {
        return try {
            firebaseDataSource.updateBatch(batch.academyId, batch.id, batch.toMap())
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun deleteBatch(academyId: String, batchId: String): Result<Unit> {
        return try {
            firebaseDataSource.deleteBatch(academyId, batchId)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override fun getBatchesByCoach(academyId: String, coachId: String): Flow<List<Batch>> = flow {
        val data = firebaseDataSource.getBatches(academyId)
        emit(data.map { it.toBatch() }.filter { it.coachId == coachId })
    }

    @Suppress("UNCHECKED_CAST")
    private fun Map<String, Any?>.toBatch(): Batch {
        val scheduleMap = this["schedule"] as? Map<String, Any?> ?: emptyMap()
        val dayStrings = (scheduleMap["days"] as? List<String>) ?: emptyList()
        val schedule = BatchSchedule(
            days = dayStrings.mapNotNull { runCatching { DayOfWeek.valueOf(it) }.getOrNull() },
            startTime = scheduleMap["startTime"] as? String ?: "09:00",
            endTime = scheduleMap["endTime"] as? String ?: "10:00"
        )
        return Batch(
            id = this["id"] as? String ?: "",
            academyId = this["academyId"] as? String ?: "",
            name = this["name"] as? String ?: "",
            sport = this["sport"] as? String ?: "",
            coachId = this["coachId"] as? String ?: "",
            courtId = this["courtId"] as? String ?: "",
            schedule = schedule,
            capacity = (this["capacity"] as? Long)?.toInt() ?: 20,
            feeAmount = (this["feeAmount"] as? Double) ?: 0.0
        )
    }

    private fun Batch.toMap(): Map<String, Any> = mapOf(
        "academyId" to academyId,
        "name" to name,
        "sport" to sport,
        "coachId" to coachId,
        "courtId" to courtId,
        "schedule" to mapOf(
            "days" to schedule.days.map { it.name },
            "startTime" to schedule.startTime,
            "endTime" to schedule.endTime
        ),
        "capacity" to capacity,
        "feeAmount" to feeAmount
    )
}
