package com.arenaflow.academy.domain.repository

import com.arenaflow.academy.domain.model.Batch
import kotlinx.coroutines.flow.Flow

interface BatchRepository {
    fun getBatches(academyId: String): Flow<List<Batch>>
    suspend fun getBatch(academyId: String, batchId: String): Result<Batch>
    suspend fun addBatch(batch: Batch): Result<String>
    suspend fun updateBatch(batch: Batch): Result<Unit>
    suspend fun deleteBatch(academyId: String, batchId: String): Result<Unit>
    fun getBatchesByCoach(academyId: String, coachId: String): Flow<List<Batch>>
}
