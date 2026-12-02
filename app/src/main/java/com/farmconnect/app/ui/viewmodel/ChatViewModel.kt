package com.farmconnect.app.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.farmconnect.app.data.model.Chat
import com.farmconnect.app.data.model.Message
import com.farmconnect.app.data.model.User
import com.farmconnect.app.data.repository.AuthRepository
import com.farmconnect.app.data.repository.ChatRepository
import com.farmconnect.app.di.AppContainer
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

data class ChatListUiState(
    val chats: List<Chat> = emptyList(),
    val currentUserId: String = "",
    val participantProfiles: Map<String, User> = emptyMap(),
    val isLoading: Boolean = true
)

data class IndividualChatUiState(
    val chat: Chat? = null,
    val otherUser: User? = null,
    val messages: List<Message> = emptyList(),
    val messageInput: String = "",
    val currentUserId: String = "",
    val isLoading: Boolean = true
)

@OptIn(ExperimentalCoroutinesApi::class)
class ChatViewModel(
    private val chatRepository: ChatRepository = AppContainer.chatRepository,
    private val authRepository: AuthRepository = AppContainer.authRepository
) : ViewModel() {

    private val _chatListUiState = MutableStateFlow(ChatListUiState())
    val chatListUiState: StateFlow<ChatListUiState> = _chatListUiState.asStateFlow()

    private val _activeChatId = MutableStateFlow<String?>(null)
    private val _messageInput = MutableStateFlow("")

    private val _individualChatUiState = MutableStateFlow(IndividualChatUiState())
    val individualChatUiState: StateFlow<IndividualChatUiState> = _individualChatUiState.asStateFlow()

    init {
        viewModelScope.launch {
            authRepository.currentUser.flatMapLatest { user ->
                val userId = user?.id ?: ""
                if (userId.isNotBlank()) {
                    chatRepository.getUserChats(userId).map { chats ->
                        val currentProfiles = _chatListUiState.value.participantProfiles.toMutableMap()
                        chats.forEach { chat ->
                            val otherId = chat.participantIds.firstOrNull { it != userId }
                            if (!otherId.isNullOrBlank() && !currentProfiles.containsKey(otherId)) {
                                viewModelScope.launch {
                                    authRepository.getUserProfile(otherId).onSuccess { pUser ->
                                        val updatedMap = _chatListUiState.value.participantProfiles.toMutableMap()
                                        updatedMap[otherId] = pUser
                                        _chatListUiState.value = _chatListUiState.value.copy(participantProfiles = updatedMap)
                                    }
                                }
                            }
                        }
                        ChatListUiState(
                            chats = chats,
                            currentUserId = userId,
                            participantProfiles = currentProfiles,
                            isLoading = false
                        )
                    }
                } else {
                    flowOf(ChatListUiState(isLoading = false))
                }
            }.collect { state ->
                _chatListUiState.value = state
            }
        }
    }

    fun selectChat(chatId: String) {
        _activeChatId.value = chatId
        viewModelScope.launch {
            val user = authRepository.currentUser.value
            val userId = user?.id ?: ""

            if (userId.isNotBlank()) {
                chatRepository.markMessagesAsRead(chatId, userId)
            }

            combine(
                chatRepository.getChat(chatId),
                chatRepository.getMessages(chatId),
                _messageInput
            ) { chat, messages, input ->
                val otherId = chat?.participantIds?.firstOrNull { it != userId } ?: ""
                val cachedOther = if (otherId.isNotBlank()) _chatListUiState.value.participantProfiles[otherId] else null

                if (otherId.isNotBlank() && cachedOther == null) {
                    viewModelScope.launch {
                        authRepository.getUserProfile(otherId).onSuccess { fetched ->
                            _individualChatUiState.value = _individualChatUiState.value.copy(otherUser = fetched)
                        }
                    }
                }

                IndividualChatUiState(
                    chat = chat,
                    otherUser = cachedOther ?: _individualChatUiState.value.otherUser,
                    messages = messages,
                    messageInput = input,
                    currentUserId = userId,
                    isLoading = false
                )
            }.collect { newState ->
                _individualChatUiState.value = newState
            }
        }
    }

    fun onMessageInputChanged(text: String) {
        _messageInput.value = text
    }

    fun sendMessage() {
        val chatId = _activeChatId.value ?: return
        val text = _messageInput.value
        val user = authRepository.currentUser.value ?: return
        if (text.isBlank()) return

        viewModelScope.launch {
            chatRepository.sendMessage(
                chatId = chatId,
                senderId = user.id,
                senderName = user.name,
                text = text
            )
            _messageInput.value = ""
        }
    }

    fun deleteChat(chatId: String) {
        if (chatId.isBlank()) return
        viewModelScope.launch {
            chatRepository.deleteChat(chatId)
        }
    }
}
