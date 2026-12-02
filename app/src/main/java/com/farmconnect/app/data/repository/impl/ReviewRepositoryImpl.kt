package com.farmconnect.app.data.repository.impl

import com.farmconnect.app.data.model.Review
import com.farmconnect.app.data.repository.ReviewRepository
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ReviewRepositoryImpl @Inject constructor(
    private val firestore: FirebaseFirestore?
) : ReviewRepository {

    private val _reviews = MutableStateFlow<List<Review>>(createInitialReviews())

    override suspend fun submitReview(review: Review): Result<Unit> {
        return try {
            val id = "rev_${System.currentTimeMillis()}"
            val newRev = review.copy(id = id, createdAt = System.currentTimeMillis())
            firestore?.collection("reviews")?.document(id)?.set(newRev)
            val list = _reviews.value.toMutableList()
            list.add(0, newRev)
            _reviews.value = list
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override fun getUserReviews(userId: String): Flow<List<Review>> {
        return _reviews.map { list -> list.filter { it.targetUserId == userId } }
    }

    private fun createInitialReviews(): List<Review> {
        return listOf(
            Review(
                id = "rev_1",
                orderId = "ord_401",
                reviewerId = "user_buyer_2",
                reviewerName = "Kisan Retail Co.",
                targetUserId = "user_demo_farmer",
                rating = 5,
                comment = "Extremely high quality tomatoes delivered right on time! Very honest farmer.",
                createdAt = System.currentTimeMillis() - 604800000
            )
        )
    }
}
