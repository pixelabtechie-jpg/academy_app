package com.academymanager.app.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "batches")
data class BatchEntity(
    @PrimaryKey val id: String,
    val academyId: String,
    val name: String,
    val sport: String,
    val coachId: String,
    val courtId: String,
    val scheduleDays: String, // JSON serialized
    val scheduleStartTime: String,
    val scheduleEndTime: String,
    val capacity: Int,
    val feeAmount: Double
)
