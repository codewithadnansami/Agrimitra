package com.farmconnect.app.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.farmconnect.app.data.model.Order
import com.farmconnect.app.data.model.OrderStatus
import com.farmconnect.app.data.model.Review
import com.farmconnect.app.data.repository.AuthRepository
import com.farmconnect.app.data.repository.OrderRepository
import com.farmconnect.app.data.repository.ReviewRepository
import com.farmconnect.app.di.AppContainer
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class OrdersUiState(
    val orders: List<Order> = emptyList(),
    val currentUserId: String = "",
    val isLoading: Boolean = true
)

class OrderViewModel(
    private val orderRepository: OrderRepository = AppContainer.orderRepository,
    private val reviewRepository: ReviewRepository = AppContainer.reviewRepository,
    private val authRepository: AuthRepository = AppContainer.authRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(OrdersUiState())
    val uiState: StateFlow<OrdersUiState> = _uiState.asStateFlow()

    init {
        loadOrders()
    }

    fun loadOrders() {
        val user = authRepository.currentUser.value ?: return
        viewModelScope.launch {
            orderRepository.getUserOrders(user.id).collect { orders ->
                _uiState.value = OrdersUiState(
                    orders = orders,
                    currentUserId = user.id,
                    isLoading = false
                )
            }
        }
    }

    fun updateOrderStatus(orderId: String, status: OrderStatus) {
        viewModelScope.launch {
            orderRepository.updateOrderStatus(orderId, status)
        }
    }

    fun submitReview(orderId: String, targetUserId: String, rating: Int, comment: String) {
        val user = authRepository.currentUser.value ?: return
        viewModelScope.launch {
            val review = Review(
                orderId = orderId,
                reviewerId = user.id,
                reviewerName = user.name,
                targetUserId = targetUserId,
                rating = rating,
                comment = comment
            )
            reviewRepository.submitReview(review)
        }
    }
}
