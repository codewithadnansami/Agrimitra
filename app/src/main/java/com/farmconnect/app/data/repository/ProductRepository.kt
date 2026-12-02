package com.farmconnect.app.data.repository

import android.net.Uri
import com.farmconnect.app.data.model.Category
import com.farmconnect.app.data.model.ListingStatus
import com.farmconnect.app.data.model.Product
import com.farmconnect.app.data.model.QualityGrade
import kotlinx.coroutines.flow.Flow

interface ProductRepository {
    fun getAllActiveProducts(): Flow<List<Product>>
    fun getMyProducts(sellerId: String): Flow<List<Product>>
    fun getProductsByCategory(category: Category): Flow<List<Product>>
    fun getProductById(productId: String): Flow<Product?>
    fun searchProducts(query: String): Flow<List<Product>>

    suspend fun createProduct(product: Product, imageUris: List<Uri>): Result<String>
    suspend fun updateProduct(product: Product, newImageUris: List<Uri>): Result<Unit>
    suspend fun deleteProduct(productId: String): Result<Unit>
    suspend fun updateListingStatus(productId: String, status: ListingStatus): Result<Unit>
    fun getProduct(productId: String): Flow<Product?>
    fun getActiveProducts(
        category: Category? = null,
        minPrice: Double? = null,
        maxPrice: Double? = null,
        qualityGrade: QualityGrade? = null,
        minQuantity: Double? = null,
        organicOnly: Boolean = false,
        negotiableOnly: Boolean = false,
        query: String = "",
        sortBy: String = "RECENT"
    ): Flow<List<Product>>
    fun getSellerProducts(sellerId: String): Flow<List<Product>>
    fun getFeaturedProducts(): Flow<List<Product>>
    fun getNearbyProducts(state: String, district: String): Flow<List<Product>>
    suspend fun toggleFavourite(userId: String, productId: String): Result<Boolean>
    fun getFavouriteProductIds(userId: String): Flow<Set<String>>
    fun getFavouriteProducts(userId: String): Flow<List<Product>>
    suspend fun refreshProducts(): Result<Unit>
}
