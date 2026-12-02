package com.farmconnect.app.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.farmconnect.app.data.model.Category
import com.farmconnect.app.data.model.Product
import com.farmconnect.app.data.model.User
import com.farmconnect.app.data.repository.AuthRepository
import com.farmconnect.app.data.repository.ProductRepository
import com.farmconnect.app.di.AppContainer
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch

data class HomeUiState(
    val currentUser: User? = null,
    val detectedLocation: String = "",
    val featuredProducts: List<Product> = emptyList(),
    val nearbyProducts: List<Product> = emptyList(),
    val activeListings: List<Product> = emptyList(),
    val favouriteProductIds: Set<String> = emptySet(),
    val selectedCategory: Category? = null,
    val isLoading: Boolean = false,
    val isRefreshing: Boolean = false,
    val error: String? = null
)

class HomeViewModel(
    private val productRepository: ProductRepository = AppContainer.productRepository,
    private val authRepository: AuthRepository = AppContainer.authRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(HomeUiState(isLoading = true))
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    init {
        loadData()
    }

    fun loadData() {
        viewModelScope.launch {
            val user = authRepository.currentUser.value
            val userId = user?.id ?: "guest"

            combine(
                productRepository.getActiveProducts(),
                productRepository.getFavouriteProductIds(userId),
                authRepository.currentUser
            ) { products, favIds, currentUser ->
                val nearby = if (currentUser?.district.isNullOrBlank()) {
                    products
                } else {
                    val filtered = products.filter { it.district.equals(currentUser?.district, ignoreCase = true) }
                    if (filtered.isNotEmpty()) filtered else products
                }
                HomeUiState(
                    currentUser = currentUser,
                    featuredProducts = products.take(4),
                    nearbyProducts = nearby,
                    activeListings = products,
                    favouriteProductIds = favIds,
                    isLoading = false
                )
            }.collect { newState ->
                _uiState.value = newState
            }
        }
    }

    fun refreshData() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isRefreshing = true)
            productRepository.refreshProducts()
            _uiState.value = _uiState.value.copy(isRefreshing = false)
        }
    }

    fun updateDetectedLocation(state: String, district: String) {
        val user = authRepository.currentUser.value
        if (user != null) {
            val updated = user.copy(state = state, district = district)
            viewModelScope.launch {
                authRepository.updateProfile(updated)
            }
        } else {
            val locStr = listOf(district, state).filter { it.isNotBlank() }.joinToString(", ")
            _uiState.value = _uiState.value.copy(detectedLocation = locStr)
        }
    }

    fun toggleFavourite(product: Product) {
        val user = authRepository.currentUser.value ?: return
        viewModelScope.launch {
            productRepository.toggleFavourite(user.id, product.id)
        }
    }
}
