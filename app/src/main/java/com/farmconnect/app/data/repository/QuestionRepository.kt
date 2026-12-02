package com.farmconnect.app.data.repository

import com.farmconnect.app.data.model.Question
import kotlinx.coroutines.flow.Flow

interface QuestionRepository {
    suspend fun askQuestion(productId: String, buyerId: String, buyerName: String, questionText: String): Result<Unit>
    suspend fun answerQuestion(questionId: String, answerText: String): Result<Unit>
    fun getQuestionsForProduct(productId: String): Flow<List<Question>>
    suspend fun reportQuestion(questionId: String, reporterId: String, reason: String): Result<Unit>
}
