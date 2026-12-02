package com.farmconnect.app.data.repository

import com.farmconnect.app.data.model.Order
import com.farmconnect.app.data.model.OrderStatus
import kotlinx.coroutines.flow.Flow

interface OrderRepository {
    suspend fun createOrder(order: Order): Result<String>
    suspend fun updateOrderStatus(orderId: String, status: OrderStatus): Result<Unit>
    fun getUserOrders(userId: String): Flow<List<Order>>
    fun getOrder(orderId: String): Flow<Order?>
}
