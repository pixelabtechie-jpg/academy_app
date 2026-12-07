package com.academymanager.app.domain.repository

import com.academymanager.app.domain.model.AppNotification
import kotlinx.coroutines.flow.Flow

interface NotificationRepository {
    fun getNotifications(academyId: String): Flow<List<AppNotification>>
    suspend fun sendNotification(notification: AppNotification): Result<String>
    suspend fun deleteNotification(academyId: String, notifId: String): Result<Unit>
}
