package com.farmconnect.app.ui.viewmodel

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.farmconnect.app.data.model.Product
import com.farmconnect.app.data.model.Question
import com.farmconnect.app.data.model.User
import com.farmconnect.app.data.repository.AuthRepository
import com.farmconnect.app.data.repository.ChatRepository
import com.farmconnect.app.data.repository.ProductRepository
import com.farmconnect.app.data.repository.QuestionRepository
import com.farmconnect.app.di.AppContainer
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch

data class ProductDetailUiState(
    val product: Product? = null,
    val questions: List<Question> = emptyList(),
    val isFavourite: Boolean = false,
    val currentUser: User? = null,
    val isLoading: Boolean = true,
    val isCreatingChat: Boolean = false,
    val userNotLoggedIn: Boolean = false,
    val questionInput: String = "",
    val error: String? = null
)

class ProductDetailViewModel(
    savedStateHandle: SavedStateHandle = SavedStateHandle(),
    private val productRepository: ProductRepository = AppContainer.productRepository,
    private val questionRepository: QuestionRepository = AppContainer.questionRepository,
    private val chatRepository: ChatRepository = AppContainer.chatRepository,
    private val authRepository: AuthRepository = AppContainer.authRepository
) : ViewModel() {

    private val navProductId: String = savedStateHandle.get<String>("productId") ?: ""
    private val _productId = MutableStateFlow<String>(navProductId)
    private val _questionInput = MutableStateFlow("")
    private val _uiState = MutableStateFlow(ProductDetailUiState(isLoading = true))
    val uiState: StateFlow<ProductDetailUiState> = _uiState.asStateFlow()

    fun loadProduct(id: String) {
        if (id.isNotBlank() && _productId.value != id) {
            _productId.value = id
        }
    }

    init {
        viewModelScope.launch {
            _productId.collect { currentId ->
                if (currentId.isBlank()) return@collect
                val user = authRepository.currentUser.value
                val userId = user?.id ?: "guest"

                combine(
                    productRepository.getProduct(currentId),
                    questionRepository.getQuestionsForProduct(currentId),
                    productRepository.getFavouriteProductIds(userId),
                    authRepository.currentUser,
                    _questionInput
                ) { product, questions, favIds, currentUser, qInput ->
                    ProductDetailUiState(
                        product = product,
                        questions = questions,
                        isFavourite = product?.id in favIds,
                        currentUser = currentUser,
                        isLoading = false,
                        questionInput = qInput
                    )
                }.collect { newState ->
                    _uiState.value = newState
                }
            }
        }
    }

    fun onQuestionInputChanged(text: String) {
        _questionInput.value = text
    }

    fun submitQuestion() {
        val input = _questionInput.value
        val user = authRepository.currentUser.value ?: return
        val prod = _uiState.value.product ?: return
        if (input.isBlank()) return

        viewModelScope.launch {
            questionRepository.askQuestion(
                productId = prod.id,
                buyerId = user.id,
                buyerName = user.name,
                questionText = input
            )
            _questionInput.value = ""
        }
    }

    fun answerQuestion(questionId: String, answerText: String) {
        if (answerText.isBlank()) return
        viewModelScope.launch {
            questionRepository.answerQuestion(questionId, answerText)
        }
    }

    fun toggleFavourite() {
        val prod = _uiState.value.product ?: return
        val user = authRepository.currentUser.value ?: return
        viewModelScope.launch {
            productRepository.toggleFavourite(user.id, prod.id)
        }
    }

    fun startChatWithSeller(
        onRequireLogin: () -> Unit,
        onChatCreated: (String) -> Unit
    ) {
        val prod = _uiState.value.product
        if (prod == null) {
            _uiState.value = _uiState.value.copy(error = "Product information unavailable")
            return
        }

        val user = authRepository.currentUser.value
        if (user == null) {
            _uiState.value = _uiState.value.copy(userNotLoggedIn = true)
            onRequireLogin()
            return
        }

        if (user.id == prod.sellerId) {
            _uiState.value = _uiState.value.copy(error = "You cannot chat with yourself on your own listing")
            return
        }

        if (prod.sellerId.isBlank()) {
            _uiState.value = _uiState.value.copy(error = "Seller account information is missing")
            return
        }

        if (_uiState.value.isCreatingChat) return

        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isCreatingChat = true, error = null)
            val result = chatRepository.getOrCreateChat(
                productId = prod.id,
                productName = prod.name,
                productImage = prod.primaryImage,
                buyerId = user.id,
                buyerName = user.name,
                sellerId = prod.sellerId,
                sellerName = prod.sellerName
            )
            result.onSuccess { chatId ->
                _uiState.value = _uiState.value.copy(isCreatingChat = false)
                onChatCreated(chatId)
            }.onFailure { err ->
                _uiState.value = _uiState.value.copy(
                    isCreatingChat = false,
                    error = err.localizedMessage ?: "Failed to start conversation with seller"
                )
            }
        }
    }

    fun deleteProduct(onDeleted: () -> Unit) {
        val prod = _uiState.value.product ?: return
        val user = authRepository.currentUser.value ?: return

        if (user.id != prod.sellerId) {
            _uiState.value = _uiState.value.copy(error = "Unauthorized: Only the listing owner can delete this product")
            return
        }

        viewModelScope.launch {
            val result = productRepository.deleteProduct(prod.id)
            result.onSuccess {
                onDeleted()
            }.onFailure { err ->
                _uiState.value = _uiState.value.copy(error = err.localizedMessage ?: "Failed to delete listing")
            }
        }
    }

    fun clearError() {
        _uiState.value = _uiState.value.copy(error = null)
    }
}
