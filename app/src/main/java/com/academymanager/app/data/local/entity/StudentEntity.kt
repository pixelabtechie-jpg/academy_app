package com.academymanager.app.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "students")
data class StudentEntity(
    @PrimaryKey val id: String,
    val academyId: String,
    val name: String,
    val phone: String,
    val dob: String,
    val photoUrl: String,
    val batchIds: String, // JSON serialized list
    val emergencyContact: String,
    val joinDate: Long
)
