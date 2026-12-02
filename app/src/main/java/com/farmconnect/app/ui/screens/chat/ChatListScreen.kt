package com.farmconnect.app.ui.screens.chat

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.farmconnect.app.data.model.Chat
import com.farmconnect.app.ui.components.EmptyStateView
import com.farmconnect.app.ui.components.FullScreenLoading
import com.farmconnect.app.ui.theme.ForestGreenPrimary
import com.farmconnect.app.ui.viewmodel.ChatViewModel

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun ChatListScreen(
    viewModel: ChatViewModel,
    onChatSelected: (String) -> Unit
) {
    val uiState by viewModel.chatListUiState.collectAsState()
    var selectedChatToDelete by remember { mutableStateOf<Chat?>(null) }

    if (uiState.isLoading) {
        FullScreenLoading()
        return
    }

    val activeDeleteTarget = selectedChatToDelete
    if (activeDeleteTarget != null) {
        val otherId = activeDeleteTarget.participantIds.firstOrNull { it != uiState.currentUserId } ?: ""
        val otherUser = uiState.participantProfiles[otherId]
        val otherName = otherUser?.name
            ?: activeDeleteTarget.participantNames[otherId]
            ?: activeDeleteTarget.participantNames.filterKeys { it != uiState.currentUserId }.values.firstOrNull()
            ?: "this user"

        AlertDialog(
            onDismissRequest = { selectedChatToDelete = null },
            title = { Text(text = "Delete Conversation?", fontWeight = FontWeight.Bold) },
            text = { Text(text = "Are you sure you want to delete your chat discussion with $otherName? This action cannot be undone.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        val cid = activeDeleteTarget.id
                        selectedChatToDelete = null
                        viewModel.deleteChat(cid)
                    }
                ) {
                    Text(text = "Delete", color = Color.Red, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { selectedChatToDelete = null }) {
                    Text(text = "Cancel")
                }
            }
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp)
    ) {
        Text(
            text = "Messages & Discussions",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = ForestGreenPrimary
        )

        Spacer(modifier = Modifier.height(10.dp))

        if (uiState.chats.isEmpty()) {
            EmptyStateView(
                title = "No Conversations Yet",
                description = "Enquire on crop listings or accept buyer offers to start chatting directly!",
                icon = Icons.Default.Chat
            )
        } else {
            LazyColumn(verticalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(8.dp)) {
                items(uiState.chats, key = { item -> item.id }) { chatItem ->
                    val otherId = chatItem.participantIds.firstOrNull { it != uiState.currentUserId } ?: ""
                    val otherUser = uiState.participantProfiles[otherId]
                    val otherParticipantName = otherUser?.name
                        ?: chatItem.participantNames[otherId]
                        ?: chatItem.participantNames.filterKeys { it != uiState.currentUserId }.values.firstOrNull()
                        ?: "Marketplace User"
                    val avatarUrl = otherUser?.profileImageUrl?.ifBlank { chatItem.productImage } ?: chatItem.productImage
                    val unread = chatItem.unreadCount[uiState.currentUserId] ?: 0

                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .combinedClickable(
                                onClick = { onChatSelected(chatItem.id) },
                                onLongClick = { selectedChatToDelete = chatItem }
                            ),
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            AsyncImage(
                                model = avatarUrl,
                                contentDescription = null,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(CircleShape)
                            )

                            Spacer(modifier = Modifier.width(12.dp))

                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = otherParticipantName,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "Product: ${chatItem.productName}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = ForestGreenPrimary,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = chatItem.lastMessage,
                                    style = MaterialTheme.typography.bodyMedium,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }

                            if (unread > 0) {
                                Box(
                                    modifier = Modifier
                                        .size(22.dp)
                                        .background(ForestGreenPrimary, CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = unread.toString(),
                                        color = Color.White,
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
