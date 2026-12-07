package com.academymanager.app.domain.model

import com.google.firebase.Timestamp

data class Academy(
    val id: String = "",
    val name: String = "",
    val logoUrl: String = "",
    val sports: List<String> = emptyList(),
    val createdAt: Timestamp = Timestamp.now()
)
