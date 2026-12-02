package com.farmconnect.app.data.repository.impl

import com.farmconnect.app.data.repository.NotificationItem
import com.farmconnect.app.data.repository.NotificationRepository
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class NotificationRepositoryImpl @Inject constructor(
    private val firestore: FirebaseFirestore?
) : NotificationRepository {

    private val _notifications = MutableStateFlow<List<NotificationItem>>(createInitialNotifications())

    override fun getUserNotifications(userId: String): Flow<List<NotificationItem>> {
        return _notifications.map { list -> list.filter { it.userId == userId || it.userId == "all" } }
    }

    override suspend fun markAsRead(notificationId: String): Result<Unit> {
        return try {
            val updated = _notifications.value.map { item ->
                if (item.id == notificationId) item.copy(isRead = true) else item
            }
            _notifications.value = updated
            firestore?.collection("notifications")?.document(notificationId)?.update("isRead", true)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun sendNotification(
        userId: String,
        title: String,
        message: String,
        type: String,
        targetId: String?
    ): Result<Unit> {
        return try {
            val item = NotificationItem(
                id = "notif_${System.currentTimeMillis()}",
                userId = userId,
                title = title,
                message = message,
                timestamp = System.currentTimeMillis(),
                isRead = false,
                type = type,
                targetId = targetId
            )
            firestore?.collection("notifications")?.document(item.id)?.set(item)
            val list = _notifications.value.toMutableList()
            list.add(0, item)
            _notifications.value = list
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private fun createInitialNotifications(): List<NotificationItem> {
        return listOf(
            NotificationItem(
                id = "n_1",
                userId = "user_demo_farmer",
                title = "New Offer Received!",
                message = "Sunil Agro Pvt Ltd offered ₹1,650/qtl for 20 quintals of Fresh Organic Tomatoes.",
                timestamp = System.currentTimeMillis() - 3600000,
                isRead = false,
                type = "OFFER",
                targetId = "offer_101"
            ),
            NotificationItem(
                id = "n_2",
                userId = "user_demo_farmer",
                title = "New Product Question",
                message = "Vikram Singh asked a question on your Fresh Organic Tomatoes listing.",
                timestamp = System.currentTimeMillis() - 14400000,
                isRead = true,
                type = "QUESTION",
                targetId = "prod_1"
            )
        )
    }
}
