package com.academymanager.domain.model

import com.academymanager.core.common.currentTimeMillis

data class AppNotification(
    val id: String = "",
    val title: String = "",
    val body: String = "",
    val timestamp: Long = currentTimeMillis(),
    val targetRole: String = "",
    val academyId: String = ""
)
