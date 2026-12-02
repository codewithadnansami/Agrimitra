package com.farmconnect.app.data.repository.impl

import com.farmconnect.app.data.model.Chat
import com.farmconnect.app.data.model.Message
import com.farmconnect.app.data.repository.ChatRepository
import com.farmconnect.app.utils.toChat
import com.farmconnect.app.utils.toMessage
import com.farmconnect.app.utils.toMap
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ChatRepositoryImpl @Inject constructor(
    private val firestore: FirebaseFirestore?,
    private val auth: FirebaseAuth? = null
) : ChatRepository {

    private val _localMessages = MutableStateFlow<Map<String, List<Message>>>(emptyMap())
    private val _localChats = MutableStateFlow<List<Chat>>(emptyList())
    private val _deletedChatIds = MutableStateFlow<Set<String>>(emptySet())

    override suspend fun getOrCreateChat(
        productId: String,
        productName: String,
        productImage: String,
        buyerId: String,
        buyerName: String,
        sellerId: String,
        sellerName: String
    ): Result<String> = withContext(Dispatchers.IO) {
        try {
            if (buyerId == sellerId) {
                return@withContext Result.failure(Exception("Cannot start conversation with yourself"))
            }

            val currentUid = auth?.currentUser?.uid ?: buyerId
            if (currentUid != buyerId && currentUid != sellerId) {
                return@withContext Result.failure(Exception("Unauthorized: Must be a participant"))
            }

            // Deterministic Chat ID: chat_{productId}_{minUid}_{maxUid}
            val sortedUids = listOf(buyerId, sellerId).sorted()
            val chatId = "chat_${productId}_${sortedUids[0]}_${sortedUids[1]}"
            val now = System.currentTimeMillis()

            // If previously deleted locally, restore it
            _deletedChatIds.value = _deletedChatIds.value - chatId

            val newChat = Chat(
                id = chatId,
                productId = productId,
                productName = productName,
                productImage = productImage,
                buyerId = buyerId,
                sellerId = sellerId,
                participantIds = listOf(buyerId, sellerId),
                participantNames = mapOf(buyerId to buyerName, sellerId to sellerName),
                lastMessage = "Conversation started",
                lastMessageTimestamp = now,
                unreadCount = mapOf(buyerId to 0, sellerId to 0),
                createdAt = now,
                updatedAt = now
            )

            // Add to local chats flow
            val updatedLocal = _localChats.value.filterNot { it.id == chatId }.toMutableList()
            updatedLocal.add(0, newChat)
            _localChats.value = updatedLocal

            if (firestore != null) {
                try {
                    val docRef = firestore.collection("chats").document(chatId)
                    val doc = docRef.get().await()

                    if (!doc.exists()) {
                        docRef.set(newChat.toMap()).await()
                    }
                } catch (e: Exception) {
                    android.util.Log.e("ChatRepository", "Firestore chat doc setup exception: ${e.message}", e)
                    firestore.collection("chats").document(chatId).set(newChat.toMap())
                }
            }
            Result.success(chatId)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun sendMessage(
        chatId: String,
        senderId: String,
        senderName: String,
        text: String,
        attachedProductId: String?,
        attachedOfferId: String?
    ): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            if (text.isBlank()) return@withContext Result.success(Unit)

            val currentUid = auth?.currentUser?.uid ?: senderId
            if (currentUid != senderId) {
                return@withContext Result.failure(Exception("Unauthorized message sender"))
            }

            val now = System.currentTimeMillis()
            val msgId = "msg_${now}_${senderId.takeLast(4)}"
            val message = Message(
                id = msgId,
                chatId = chatId,
                senderId = senderId,
                senderName = senderName,
                text = text.trim(),
                timestamp = now,
                isRead = false,
                attachedProductId = attachedProductId,
                attachedOfferId = attachedOfferId
            )

            // 1. Immediately store in local messages flow so UI displays it without waiting
            val currentMap = _localMessages.value.toMutableMap()
            val currentList = (currentMap[chatId] ?: emptyList()).toMutableList()
            currentList.add(message)
            currentMap[chatId] = currentList
            _localMessages.value = currentMap

            // Update local chat last message & restore if previously deleted
            _deletedChatIds.value = _deletedChatIds.value - chatId
            _localChats.value = _localChats.value.map { chat ->
                if (chat.id == chatId) {
                    chat.copy(
                        lastMessage = text.trim(),
                        lastMessageTimestamp = now,
                        updatedAt = now
                    )
                } else chat
            }

            // 2. Write to Firestore
            if (firestore != null) {
                try {
                    firestore.collection("chats").document(chatId)
                        .collection("messages").document(msgId)
                        .set(message.toMap()).await()

                    firestore.collection("chats").document(chatId).update(
                        mapOf(
                            "lastMessage" to text.trim(),
                            "lastMessageTimestamp" to now,
                            "updatedAt" to now
                        )
                    )
                } catch (e: Exception) {
                    android.util.Log.e("ChatRepository", "SendMessage Firestore exception: ${e.message}", e)
                    firestore.collection("chats").document(chatId)
                        .collection("messages").document(msgId)
                        .set(message.toMap())
                }
            }
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override fun getMessages(chatId: String): Flow<List<Message>> {
        val remoteFlow: Flow<List<Message>> = callbackFlow {
            if (firestore == null || chatId.isBlank()) {
                trySend(emptyList())
                close()
                return@callbackFlow
            }

            val listener = firestore.collection("chats").document(chatId)
                .collection("messages")
                .addSnapshotListener { snapshot, error ->
                    if (error != null) {
                        android.util.Log.e("ChatRepository", "Messages snapshot error: ${error.message}", error)
                        trySend(emptyList())
                        return@addSnapshotListener
                    }
                    if (snapshot != null) {
                        val messages = snapshot.documents.mapNotNull { it.toMessage() }
                        trySend(messages)
                    }
                }

            awaitClose { listener.remove() }
        }

        return combine(remoteFlow, _localMessages) { remoteList, localMap ->
            val localList = localMap[chatId] ?: emptyList()
            val combinedMap = mutableMapOf<String, Message>()
            remoteList.forEach { combinedMap[it.id] = it }
            localList.forEach { combinedMap[it.id] = it }
            combinedMap.values.sortedBy { it.timestamp }
        }
    }

    override fun getUserChats(userId: String): Flow<List<Chat>> {
        val remoteFlow: Flow<List<Chat>> = callbackFlow {
            if (firestore == null || userId.isBlank()) {
                trySend(emptyList())
                close()
                return@callbackFlow
            }

            val listener = firestore.collection("chats")
                .whereArrayContains("participantIds", userId)
                .addSnapshotListener { snapshot, error ->
                    if (error != null) {
                        android.util.Log.e("ChatRepository", "UserChats snapshot error: ${error.message}", error)
                        trySend(emptyList())
                        return@addSnapshotListener
                    }
                    if (snapshot != null) {
                        val chats = snapshot.documents.mapNotNull { it.toChat() }
                        trySend(chats)
                    }
                }

            awaitClose { listener.remove() }
        }

        return combine(remoteFlow, _localChats, _deletedChatIds) { remoteList, localList, deletedIds ->
            val userLocal = localList.filter { userId in it.participantIds && it.id !in deletedIds }
            val combinedMap = mutableMapOf<String, Chat>()
            remoteList.filterNot { it.id in deletedIds }.forEach { combinedMap[it.id] = it }
            userLocal.forEach { combinedMap[it.id] = it }
            combinedMap.values.sortedByDescending { it.updatedAt }
        }
    }

    override fun getChat(chatId: String): Flow<Chat?> {
        val remoteFlow: Flow<Chat?> = callbackFlow {
            if (firestore == null || chatId.isBlank()) {
                trySend(null)
                close()
                return@callbackFlow
            }

            val listener = firestore.collection("chats").document(chatId)
                .addSnapshotListener { snapshot, error ->
                    if (error != null) {
                        android.util.Log.e("ChatRepository", "GetChat snapshot error: ${error.message}", error)
                        trySend(null)
                        return@addSnapshotListener
                    }
                    if (snapshot != null && snapshot.exists()) {
                        trySend(snapshot.toChat())
                    } else {
                        trySend(null)
                    }
                }

            awaitClose { listener.remove() }
        }

        return combine(remoteFlow, _localChats, _deletedChatIds) { remoteChat, localList, deletedIds ->
            if (chatId in deletedIds) {
                null
            } else {
                remoteChat ?: localList.find { it.id == chatId }
            }
        }
    }

    override suspend fun markMessagesAsRead(chatId: String, userId: String): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            if (firestore != null && chatId.isNotBlank() && userId.isNotBlank()) {
                try {
                    val chatDoc = firestore.collection("chats").document(chatId).get().await()
                    val chat = chatDoc.toChat()
                    if (chat != null) {
                        val updatedUnread = chat.unreadCount.toMutableMap()
                        updatedUnread[userId] = 0

                        firestore.collection("chats").document(chatId).update(
                            "unreadCount", updatedUnread
                        ).await()
                    }
                } catch (e: Exception) {
                    // Safe fallback
                }
            }
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun deleteChat(chatId: String): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            if (chatId.isBlank()) return@withContext Result.success(Unit)

            // 1. Immediately mark as deleted locally so flow emits updated list instantly
            _deletedChatIds.value = _deletedChatIds.value + chatId
            _localChats.value = _localChats.value.filterNot { it.id == chatId }

            // 2. Delete messages subcollection and chat document in Firestore
            if (firestore != null) {
                try {
                    val messagesQuery = firestore.collection("chats").document(chatId)
                        .collection("messages").get().await()
                    for (doc in messagesQuery.documents) {
                        doc.reference.delete()
                    }
                    firestore.collection("chats").document(chatId).delete().await()
                } catch (e: Exception) {
                    android.util.Log.e("ChatRepository", "Firestore chat delete exception: ${e.message}", e)
                    firestore.collection("chats").document(chatId).delete()
                }
            }
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
