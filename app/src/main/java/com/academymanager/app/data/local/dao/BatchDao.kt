package com.academymanager.app.data.local.dao

import androidx.room.*
import com.academymanager.app.data.local.entity.BatchEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface BatchDao {
    @Query("SELECT * FROM batches WHERE academyId = :academyId")
    fun getBatches(academyId: String): Flow<List<BatchEntity>>

    @Query("SELECT * FROM batches WHERE id = :batchId")
    suspend fun getBatch(batchId: String): BatchEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBatch(batch: BatchEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBatches(batches: List<BatchEntity>)

    @Update
    suspend fun updateBatch(batch: BatchEntity)

    @Query("DELETE FROM batches WHERE id = :batchId")
    suspend fun deleteBatch(batchId: String)
}
