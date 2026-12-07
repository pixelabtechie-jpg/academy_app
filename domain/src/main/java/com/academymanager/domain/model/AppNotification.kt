package com.academymanager.domain.model

data class AppNotification(
    val id: String = "",
    val title: String = "",
    val body: String = "",
    val timestamp: Long = System.currentTimeMillis(),
    val targetRole: String = "",
    val academyId: String = ""
)
