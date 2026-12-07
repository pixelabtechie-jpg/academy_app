package com.academymanager.app.domain.model

import com.google.firebase.Timestamp

data class AppNotification(
    val id: String = "",
    val title: String = "",
    val body: String = "",
    val timestamp: Timestamp = Timestamp.now(),
    val targetRole: String = "",
    val academyId: String = ""
)
