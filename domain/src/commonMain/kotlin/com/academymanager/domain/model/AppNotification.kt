package com.academymanager.domain.model

import com.academymanager.core.common.currentTimeMillis

data class AppNotification(
    val id: String = "",
    val title: String = "",
    val body: String = "",
    val timestamp: Long = currentTimeMillis(),
    val targetRole: String = "",
    val academyId: String = "",
    val channel: String = "IN_APP",
    val updateType: String = "ANNOUNCEMENT",
    val pinned: Boolean = false,
    val important: Boolean = false,
    val youtubeUrl: String = "",
    val targetType: String = "",
    val recipientUserId: String = "",
    val actionUrl: String = ""
)
