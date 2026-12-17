package com.academymanager.domain.model

data class Coach(
    val id: String = "",
    val userId: String = "",
    val academyId: String = "",
    val name: String = "",
    val phone: String = "",
    val batchIds: List<String> = emptyList(),
    val salary: Double = 0.0,
    val email: String = "",
    val password: String = "",
    val title: String = "",
    val gender: String = "",
    val sports: String = "",
    val specialization: String = "",
    val dateOfBirth: String = "",
    val joiningDate: String = "",
    val rfidUid: String = "",
    val assignedLocationIds: List<String> = emptyList(),
    val allLocations: Boolean = true
)
