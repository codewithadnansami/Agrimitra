package com.farmconnect.app.data.repository

import com.farmconnect.app.data.model.Chat
import com.farmconnect.app.data.model.Message
import kotlinx.coroutines.flow.Flow

interface ChatRepository {
    suspend fun getOrCreateChat(
        productId: String,
        productName: String,
        productImage: String,
        buyerId: String,
        buyerName: String,
        sellerId: String,
        sellerName: String
    ): Result<String>

    suspend fun sendMessage(
        chatId: String,
        senderId: String,
        senderName: String,
        text: String,
        attachedProductId: String? = null,
        attachedOfferId: String? = null
    ): Result<Unit>

    fun getMessages(chatId: String): Flow<List<Message>>
    fun getUserChats(userId: String): Flow<List<Chat>>
    fun getChat(chatId: String): Flow<Chat?>
    suspend fun markMessagesAsRead(chatId: String, userId: String): Result<Unit>
    suspend fun deleteChat(chatId: String): Result<Unit>
}
