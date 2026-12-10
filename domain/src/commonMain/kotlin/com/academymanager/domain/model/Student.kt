package com.academymanager.domain.model

import com.academymanager.core.common.currentTimeMillis

data class Student(
    val id: String = "",
    val academyId: String = "",
    val name: String = "",
    val phone: String = "",
    val dob: String = "",
    val photoUrl: String = "",
    val batchIds: List<String> = emptyList(),
    val emergencyContact: String = "",
    val residentialAddress: String = "",
    val joinDate: Long = currentTimeMillis()
)
