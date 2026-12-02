package com.farmconnect.app.data.repository.impl

import com.farmconnect.app.data.model.Order
import com.farmconnect.app.data.model.OrderStatus
import com.farmconnect.app.data.model.QuantityUnit
import com.farmconnect.app.data.repository.OrderRepository
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class OrderRepositoryImpl @Inject constructor(
    private val firestore: FirebaseFirestore?
) : OrderRepository {

    private val _orders = MutableStateFlow<List<Order>>(createInitialOrders())

    override suspend fun createOrder(order: Order): Result<String> {
        return try {
            val id = "ord_${System.currentTimeMillis()}"
            val newOrder = order.copy(
                id = id,
                createdAt = System.currentTimeMillis(),
                updatedAt = System.currentTimeMillis()
            )
            firestore?.collection("orders")?.document(id)?.set(newOrder)
            val list = _orders.value.toMutableList()
            list.add(0, newOrder)
            _orders.value = list
            Result.success(id)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun updateOrderStatus(orderId: String, status: OrderStatus): Result<Unit> {
        return try {
            val updated = _orders.value.map { order ->
                if (order.id == orderId) {
                    order.copy(status = status, updatedAt = System.currentTimeMillis())
                } else order
            }
            _orders.value = updated
            firestore?.collection("orders")?.document(orderId)?.update(
                mapOf(
                    "status" to status.name,
                    "updatedAt" to System.currentTimeMillis()
                )
            )
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override fun getUserOrders(userId: String): Flow<List<Order>> {
        return _orders.map { list ->
            list.filter { it.buyerId == userId || it.sellerId == userId }
        }
    }

    override fun getOrder(orderId: String): Flow<Order?> {
        return _orders.map { list -> list.find { it.id == orderId } }
    }

    private fun createInitialOrders(): List<Order> {
        return listOf(
            Order(
                id = "ord_501",
                offerId = "offer_101",
                productId = "prod_1",
                productName = "Fresh Organic Tomatoes",
                productImage = "https://images.unsplash.com/photo-1592924357228-91a4daadcfea?auto=format&fit=crop&q=80&w=400",
                buyerId = "user_buyer_1",
                buyerName = "Sunil Agro Pvt Ltd",
                buyerPhone = "+91 98111 22233",
                sellerId = "user_demo_farmer",
                sellerName = "Ramesh Kumar",
                sellerPhone = "+91 98765 43210",
                agreedPricePerUnit = 1650.0,
                quantity = 20.0,
                unit = QuantityUnit.QUINTAL,
                totalAmount = 33000.0,
                deliveryType = "Delivery to Mandi",
                status = OrderStatus.CONFIRMED,
                notes = "Delivery scheduled for 22nd Feb morning.",
                createdAt = System.currentTimeMillis() - 86400000
            )
        )
    }
}
