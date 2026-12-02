package com.farmconnect.app.data.repository.impl

import com.farmconnect.app.data.model.Question
import com.farmconnect.app.data.repository.QuestionRepository
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class QuestionRepositoryImpl @Inject constructor(
    private val firestore: FirebaseFirestore?
) : QuestionRepository {

    private val _questions = MutableStateFlow<List<Question>>(createInitialQuestions())

    override suspend fun askQuestion(
        productId: String,
        buyerId: String,
        buyerName: String,
        questionText: String
    ): Result<Unit> {
        return try {
            val q = Question(
                id = "q_${System.currentTimeMillis()}",
                productId = productId,
                buyerId = buyerId,
                buyerName = buyerName,
                questionText = questionText,
                createdAt = System.currentTimeMillis()
            )
            firestore?.collection("questions")?.document(q.id)?.set(q)
            val list = _questions.value.toMutableList()
            list.add(0, q)
            _questions.value = list
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun answerQuestion(questionId: String, answerText: String): Result<Unit> {
        return try {
            val updated = _questions.value.map { q ->
                if (q.id == questionId) {
                    q.copy(answerText = answerText, answeredAt = System.currentTimeMillis())
                } else q
            }
            _questions.value = updated
            firestore?.collection("questions")?.document(questionId)?.update(
                mapOf(
                    "answerText" to answerText,
                    "answeredAt" to System.currentTimeMillis()
                )
            )
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override fun getQuestionsForProduct(productId: String): Flow<List<Question>> {
        return _questions.map { list -> list.filter { it.productId == productId && !it.isReported } }
    }

    override suspend fun reportQuestion(questionId: String, reporterId: String, reason: String): Result<Unit> {
        return try {
            _questions.value = _questions.value.map { q ->
                if (q.id == questionId) q.copy(isReported = true) else q
            }
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private fun createInitialQuestions(): List<Question> {
        return listOf(
            Question(
                id = "q_1",
                productId = "prod_1",
                buyerId = "user_buyer_1",
                buyerName = "Vikram Singh",
                questionText = "What is the expected shelf life of these tomatoes during transport?",
                answerText = "These are firm Hybrid Red tomatoes harvested yesterday. They easily stay fresh for 5-7 days under normal ventilated transport.",
                answeredAt = System.currentTimeMillis() - 7200000,
                createdAt = System.currentTimeMillis() - 14400000
            )
        )
    }
}
