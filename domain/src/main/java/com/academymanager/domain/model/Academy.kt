package com.academymanager.domain.model

data class Academy(
    val id: String = "",
    val name: String = "",
    val logoUrl: String = "",
    val sports: List<String> = emptyList(),
    val createdAt: Long = System.currentTimeMillis()
)
