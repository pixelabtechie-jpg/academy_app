package com.academymanager.domain.model

import com.academymanager.core.common.currentTimeMillis

data class Academy(
    val id: String = "",
    val name: String = "",
    val logoUrl: String = "",
    val sports: List<String> = emptyList(),
    val createdAt: Long = currentTimeMillis()
)
