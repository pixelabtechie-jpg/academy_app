package com.academymanager.domain.model

data class Student(
    val id: String = "",
    val academyId: String = "",
    val name: String = "",
    val phone: String = "",
    val dob: String = "",
    val photoUrl: String = "",
    val batchIds: List<String> = emptyList(),
    val emergencyContact: String = "",
    val joinDate: Long = System.currentTimeMillis()
)
