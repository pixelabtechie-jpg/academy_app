package com.academymanager.app.data.repository

import com.academymanager.app.data.remote.FirebaseDataSource
import com.academymanager.app.domain.model.AppNotification
import com.academymanager.app.domain.repository.NotificationRepository
import com.google.firebase.Timestamp
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class NotificationRepositoryImpl @Inject constructor(
    private val firebaseDataSource: FirebaseDataSource
) : NotificationRepository {

    override fun getNotifications(academyId: String): Flow<List<AppNotification>> = flow {
        val data = firebaseDataSource.getNotifications(academyId)
        emit(data.map { it.toNotification() })
    }

    override suspend fun sendNotification(notification: AppNotification): Result<String> {
        return try {
            val id = firebaseDataSource.sendNotification(notification.academyId, notification.toMap())
            Result.success(id)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun deleteNotification(academyId: String, notifId: String): Result<Unit> {
        return try {
            firebaseDataSource.deleteNotification(academyId, notifId)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private fun Map<String, Any?>.toNotification(): AppNotification = AppNotification(
        id = this["id"] as? String ?: "",
        title = this["title"] as? String ?: "",
        body = this["body"] as? String ?: "",
        timestamp = this["timestamp"] as? Timestamp ?: Timestamp.now(),
        targetRole = this["targetRole"] as? String ?: "",
        academyId = this["academyId"] as? String ?: ""
    )

    private fun AppNotification.toMap(): Map<String, Any> = mapOf(
        "title" to title,
        "body" to body,
        "timestamp" to timestamp,
        "targetRole" to targetRole,
        "academyId" to academyId
    )
}
