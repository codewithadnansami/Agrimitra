package com.farmconnect.app.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.farmconnect.app.data.model.Category
import com.farmconnect.app.data.model.Product
import com.farmconnect.app.data.model.QualityGrade
import com.farmconnect.app.data.repository.AuthRepository
import com.farmconnect.app.data.repository.ProductRepository
import com.farmconnect.app.di.AppContainer
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch

data class ExploreUiState(
    val products: List<Product> = emptyList(),
    val favouriteProductIds: Set<String> = emptySet(),
    val searchQuery: String = "",
    val selectedCategory: Category? = null,
    val selectedQuality: QualityGrade? = null,
    val minPrice: Double? = null,
    val maxPrice: Double? = null,
    val minQuantity: Double? = null,
    val organicOnly: Boolean = false,
    val negotiableOnly: Boolean = false,
    val sortBy: String = "RECENT",
    val isLoading: Boolean = false
)

class ExploreViewModel(
    private val productRepository: ProductRepository = AppContainer.productRepository,
    private val authRepository: AuthRepository = AppContainer.authRepository
) : ViewModel() {

    private val _searchQuery = MutableStateFlow("")
    private val _selectedCategory = MutableStateFlow<Category?>(null)
    private val _selectedQuality = MutableStateFlow<QualityGrade?>(null)
    private val _minPrice = MutableStateFlow<Double?>(null)
    private val _maxPrice = MutableStateFlow<Double?>(null)
    private val _organicOnly = MutableStateFlow(false)
    private val _negotiableOnly = MutableStateFlow(false)
    private val _sortBy = MutableStateFlow("RECENT")

    private val _uiState = MutableStateFlow(ExploreUiState(isLoading = true))
    val uiState: StateFlow<ExploreUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            val user = authRepository.currentUser.value
            val userId = user?.id ?: "guest"

            combine(
                productRepository.getActiveProducts(),
                productRepository.getFavouriteProductIds(userId),
                _searchQuery,
                _selectedCategory,
                _selectedQuality,
                _minPrice,
                _maxPrice,
                _organicOnly,
                _negotiableOnly,
                _sortBy
            ) { flowArray ->
                @Suppress("UNCHECKED_CAST")
                val products = flowArray[0] as List<Product>
                @Suppress("UNCHECKED_CAST")
                val favIds = flowArray[1] as Set<String>
                val query = flowArray[2] as String
                val cat = flowArray[3] as Category?
                val quality = flowArray[4] as QualityGrade?
                val minP = flowArray[5] as Double?
                val maxP = flowArray[6] as Double?
                val organic = flowArray[7] as Boolean
                val negotiable = flowArray[8] as Boolean
                val sort = flowArray[9] as String

                val filtered = products.filter { p ->
                    (cat == null || p.category == cat) &&
                            (quality == null || p.qualityGrade == quality) &&
                            (minP == null || p.pricePerUnit >= minP) &&
                            (maxP == null || p.pricePerUnit <= maxP) &&
                            (!organic || p.isOrganic) &&
                            (!negotiable || p.isNegotiable) &&
                            (query.isBlank() || p.name.contains(query, ignoreCase = true) || p.description.contains(query, ignoreCase = true) || p.district.contains(query, ignoreCase = true))
                }.let { list ->
                    when (sort) {
                        "PRICE_LOW_HIGH" -> list.sortedBy { it.pricePerUnit }
                        "PRICE_HIGH_LOW" -> list.sortedByDescending { it.pricePerUnit }
                        else -> list.sortedByDescending { it.createdAt }
                    }
                }

                ExploreUiState(
                    products = filtered,
                    favouriteProductIds = favIds,
                    searchQuery = query,
                    selectedCategory = cat,
                    selectedQuality = quality,
                    minPrice = minP,
                    maxPrice = maxP,
                    organicOnly = organic,
                    negotiableOnly = negotiable,
                    sortBy = sort,
                    isLoading = false
                )
            }.collect { newState ->
                _uiState.value = newState
            }
        }
    }

    fun onSearchQueryChanged(query: String) {
        _searchQuery.value = query
    }

    fun onCategorySelected(category: Category?) {
        _selectedCategory.value = if (_selectedCategory.value == category) null else category
    }

    fun onQualitySelected(quality: QualityGrade?) {
        _selectedQuality.value = if (_selectedQuality.value == quality) null else quality
    }

    fun onPriceRangeChanged(min: Double?, max: Double?) {
        _minPrice.value = min
        _maxPrice.value = max
    }

    fun toggleOrganic(organic: Boolean) {
        _organicOnly.value = organic
    }

    fun toggleNegotiable(negotiable: Boolean) {
        _negotiableOnly.value = negotiable
    }

    fun setSortBy(sort: String) {
        _sortBy.value = sort
    }

    fun toggleFavourite(product: Product) {
        val user = authRepository.currentUser.value ?: return
        viewModelScope.launch {
            productRepository.toggleFavourite(user.id, product.id)
        }
    }

    fun clearFilters() {
        _searchQuery.value = ""
        _selectedCategory.value = null
        _selectedQuality.value = null
        _minPrice.value = null
        _maxPrice.value = null
        _organicOnly.value = false
        _negotiableOnly.value = false
        _sortBy.value = "RECENT"
    }
}
