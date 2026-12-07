package com.academymanager.app.domain.model

import com.google.firebase.Timestamp

data class Student(
    val id: String = "",
    val academyId: String = "",
    val name: String = "",
    val phone: String = "",
    val dob: String = "",
    val photoUrl: String = "",
    val batchIds: List<String> = emptyList(),
    val emergencyContact: String = "",
    val joinDate: Timestamp = Timestamp.now()
)
