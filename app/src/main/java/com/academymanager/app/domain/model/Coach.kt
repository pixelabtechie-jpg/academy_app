package com.academymanager.app.domain.model

data class Coach(
    val id: String = "",
    val academyId: String = "",
    val name: String = "",
    val phone: String = "",
    val batchIds: List<String> = emptyList(),
    val salary: Double = 0.0
)
