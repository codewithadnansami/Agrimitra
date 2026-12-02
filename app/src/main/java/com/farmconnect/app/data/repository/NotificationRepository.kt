package com.farmconnect.app.data.repository

import kotlinx.coroutines.flow.Flow

data class NotificationItem(
    val id: String = "",
    val userId: String = "",
    val title: String = "",
    val message: String = "",
    val timestamp: Long = System.currentTimeMillis(),
    val isRead: Boolean = false,
    val type: String = "INFO",
    val targetId: String? = null
)

interface NotificationRepository {
    fun getUserNotifications(userId: String): Flow<List<NotificationItem>>
    suspend fun markAsRead(notificationId: String): Result<Unit>
    suspend fun sendNotification(userId: String, title: String, message: String, type: String, targetId: String? = null): Result<Unit>
}
