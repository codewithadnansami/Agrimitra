package com.farmconnect.app.data.repository

import com.farmconnect.app.data.model.Review
import kotlinx.coroutines.flow.Flow

interface ReviewRepository {
    suspend fun submitReview(review: Review): Result<Unit>
    fun getUserReviews(userId: String): Flow<List<Review>>
}
