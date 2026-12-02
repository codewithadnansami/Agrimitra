package com.farmconnect.app.data.model

data class Question(
    val id: String = "",
    val productId: String = "",
    val buyerId: String = "",
    val buyerName: String = "",
    val questionText: String = "",
    val answerText: String? = null,
    val answeredAt: Long? = null,
    val createdAt: Long = System.currentTimeMillis(),
    val isReported: Boolean = false
)
