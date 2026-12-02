package com.farmconnect.app.data.repository.impl

import android.content.Context
import android.net.Uri
import com.farmconnect.app.data.model.Category
import com.farmconnect.app.data.model.ListingStatus
import com.farmconnect.app.data.model.Product
import com.farmconnect.app.data.model.QualityGrade
import com.farmconnect.app.data.model.UserRole
import com.farmconnect.app.data.remote.cloudinary.CloudinaryUploader
import com.farmconnect.app.data.repository.ProductRepository
import com.farmconnect.app.di.AppContainer
import com.farmconnect.app.utils.toMap
import com.farmconnect.app.utils.toProduct
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.storage.FirebaseStorage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ProductRepositoryImpl @Inject constructor(
    private val firestore: FirebaseFirestore?,
    private val storage: FirebaseStorage?,
    private val context: Context? = null
) : ProductRepository {

    private val _products = MutableStateFlow<List<Product>>(emptyList())
    private val _favourites = MutableStateFlow<Map<String, Set<String>>>(emptyMap()) // userId -> set of productIds

    init {
        if (firestore != null) {
            try {
                firestore.collection("products").addSnapshotListener { snapshot, error ->
                    if (error != null) {
                        android.util.Log.e("ProductRepository", "Snapshot listener error: ${error.message}", error)
                        return@addSnapshotListener
                    }
                    if (snapshot != null) {
                        val firestoreProducts = snapshot.documents.mapNotNull { it.toProduct() }
                        _products.value = firestoreProducts.distinctBy { it.id }.sortedByDescending { it.createdAt }
                    }
                }
            } catch (e: Exception) {
                android.util.Log.e("ProductRepository", "Init error: ${e.message}", e)
            }
        }
    }

    override suspend fun createProduct(product: Product, imageUris: List<Uri>): Result<String> {
        return try {
            val id = "prod_${System.currentTimeMillis()}"
            val uploadedImageUrls = mutableListOf<String>()

            val ctx = context ?: AppContainer.appContext
            if (ctx != null && imageUris.isNotEmpty()) {
                val cloudinaryResult = CloudinaryUploader.uploadImages(ctx, imageUris, folder = "products")
                if (cloudinaryResult.isSuccess) {
                    uploadedImageUrls.addAll(cloudinaryResult.getOrThrow())
                } else if (storage != null) {
                    for ((index, uri) in imageUris.withIndex()) {
                        val ref = storage.reference.child("products/$id/image_$index.jpg")
                        ref.putFile(uri)
                        val downloadUrl = ref.downloadUrl
                        uploadedImageUrls.add(downloadUrl.toString())
                    }
                } else {
                    uploadedImageUrls.addAll(imageUris.map { it.toString() })
                }
            } else if (imageUris.isNotEmpty()) {
                uploadedImageUrls.addAll(imageUris.map { it.toString() })
            } else {
                uploadedImageUrls.add("https://images.unsplash.com/photo-1592924357228-91a4daadcfea?auto=format&fit=crop&q=80&w=400")
            }

            val newProduct = product.copy(
                id = id,
                images = uploadedImageUrls,
                createdAt = System.currentTimeMillis(),
                updatedAt = System.currentTimeMillis()
            )

            if (firestore != null) {
                try {
                    firestore.collection("products").document(id).set(newProduct.toMap()).await()
                } catch (e: Exception) {
                    firestore.collection("products").document(id).set(newProduct.toMap())
                }
            }

            val currentList = _products.value.toMutableList()
            currentList.add(0, newProduct)
            _products.value = currentList.distinctBy { it.id }.sortedByDescending { it.createdAt }
            Result.success(id)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun updateProduct(product: Product, newImageUris: List<Uri>): Result<Unit> {
        return try {
            val uploadedImageUrls = product.images.toMutableList()
            val ctx = context ?: AppContainer.appContext
            if (ctx != null && newImageUris.isNotEmpty()) {
                val uploadResult = CloudinaryUploader.uploadImages(ctx, newImageUris, folder = "products")
                if (uploadResult.isSuccess) {
                    uploadedImageUrls.addAll(uploadResult.getOrThrow())
                } else {
                    uploadedImageUrls.addAll(newImageUris.map { it.toString() })
                }
            }
            val finalProduct = product.copy(images = uploadedImageUrls, updatedAt = System.currentTimeMillis())
            val updatedList = _products.value.map {
                if (it.id == product.id) finalProduct else it
            }
            _products.value = updatedList
            firestore?.collection("products")?.document(product.id)?.set(finalProduct.toMap())
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun deleteProduct(productId: String): Result<Unit> {
        return try {
            _products.value = _products.value.filterNot { it.id == productId }
            firestore?.collection("products")?.document(productId)?.delete()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun updateListingStatus(productId: String, status: ListingStatus): Result<Unit> {
        return try {
            _products.value = _products.value.map {
                if (it.id == productId) it.copy(status = status, updatedAt = System.currentTimeMillis()) else it
            }
            firestore?.collection("products")?.document(productId)?.update("status", status.name)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override fun getAllActiveProducts(): Flow<List<Product>> {
        return getActiveProducts()
    }

    override fun getMyProducts(sellerId: String): Flow<List<Product>> {
        return getSellerProducts(sellerId)
    }

    override fun getProductsByCategory(category: Category): Flow<List<Product>> {
        return getActiveProducts(category = category)
    }

    override fun getProductById(productId: String): Flow<Product?> {
        return getProduct(productId)
    }

    override fun searchProducts(query: String): Flow<List<Product>> {
        return getActiveProducts(query = query)
    }

    override fun getProduct(productId: String): Flow<Product?> {
        return _products.map { list ->
            list.find { it.id == productId || it.id.equals(productId, ignoreCase = true) }
        }
    }

    override fun getActiveProducts(
        category: Category?,
        minPrice: Double?,
        maxPrice: Double?,
        qualityGrade: QualityGrade?,
        minQuantity: Double?,
        organicOnly: Boolean,
        negotiableOnly: Boolean,
        query: String,
        sortBy: String
    ): Flow<List<Product>> {
        return _products.map { list ->
            list.filter { p ->
                p.status == ListingStatus.ACTIVE &&
                        (category == null || p.category == category) &&
                        (minPrice == null || p.pricePerUnit >= minPrice) &&
                        (maxPrice == null || p.pricePerUnit <= maxPrice) &&
                        (qualityGrade == null || p.qualityGrade == qualityGrade) &&
                        (minQuantity == null || p.availableQuantity >= minQuantity) &&
                        (!organicOnly || p.isOrganic) &&
                        (!negotiableOnly || p.isNegotiable) &&
                        (query.isBlank() || p.name.contains(query, ignoreCase = true) || p.description.contains(query, ignoreCase = true) || p.district.contains(query, ignoreCase = true))
            }.let { filtered ->
                when (sortBy) {
                    "PRICE_LOW_HIGH" -> filtered.sortedBy { it.pricePerUnit }
                    "PRICE_HIGH_LOW" -> filtered.sortedByDescending { it.pricePerUnit }
                    else -> filtered.sortedByDescending { it.createdAt }
                }
            }
        }
    }

    override fun getSellerProducts(sellerId: String): Flow<List<Product>> {
        return _products.map { list -> list.filter { it.sellerId == sellerId } }
    }

    override fun getFeaturedProducts(): Flow<List<Product>> {
        return _products.map { list -> list.filter { it.status == ListingStatus.ACTIVE }.take(5) }
    }

    override fun getNearbyProducts(state: String, district: String): Flow<List<Product>> {
        return _products.map { list ->
            list.filter { p ->
                p.status == ListingStatus.ACTIVE && (p.district.equals(district, ignoreCase = true) || p.state.equals(state, ignoreCase = true))
            }
        }
    }

    override suspend fun toggleFavourite(userId: String, productId: String): Result<Boolean> {
        return try {
            val userFavs = _favourites.value[userId]?.toMutableSet() ?: mutableSetOf()
            val isNowFav = if (userFavs.contains(productId)) {
                userFavs.remove(productId)
                false
            } else {
                userFavs.add(productId)
                true
            }
            val updatedMap = _favourites.value.toMutableMap()
            updatedMap[userId] = userFavs
            _favourites.value = updatedMap
            Result.success(isNowFav)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override fun getFavouriteProductIds(userId: String): Flow<Set<String>> {
        return _favourites.map { map -> map[userId] ?: emptySet() }
    }

    override fun getFavouriteProducts(userId: String): Flow<List<Product>> {
        return _products.map { products ->
            val favIds = _favourites.value[userId] ?: emptySet()
            products.filter { it.id in favIds }
        }
    }

    override suspend fun refreshProducts(): Result<Unit> = withContext(Dispatchers.IO) {
        return@withContext try {
            if (firestore != null) {
                val snapshot = firestore.collection("products").get().await()
                val firestoreProducts = snapshot.documents.mapNotNull { it.toProduct() }
                val currentLocal = _products.value
                val combinedMap = mutableMapOf<String, Product>()
                currentLocal.forEach { combinedMap[it.id] = it }
                firestoreProducts.forEach { combinedMap[it.id] = it }
                _products.value = combinedMap.values.sortedByDescending { it.createdAt }
            }
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
