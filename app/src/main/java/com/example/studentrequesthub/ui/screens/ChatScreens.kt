package com.example.studentrequesthub.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.studentrequesthub.models.ChatMessage
import com.example.studentrequesthub.models.User
import com.example.studentrequesthub.models.UserRole
import com.example.studentrequesthub.ui.theme.AppTheme
import com.example.studentrequesthub.ui.components.CommonHeader
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun AdminChatListScreen(
    onBack: () -> Unit,
    onChatClick: (String, String) -> Unit,
    chatUsers: List<User>
) {
    Scaffold(topBar = { CommonHeader("Messages", onBack) }) { padding ->
        if (chatUsers.isEmpty()) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("No students found", color = AppTheme.TextSub)
            }
        } else {
            LazyColumn(modifier = Modifier.padding(padding).fillMaxSize()) {
                items(chatUsers) { user ->
                    ListItem(
                        headlineContent = { Text(user.name, fontWeight = FontWeight.SemiBold) },
                        modifier = Modifier.clickable { onChatClick(user.uid, user.name) },
                        leadingContent = {
                            AsyncImage(
                                model = if (user.photoUrl.isNotEmpty()) user.photoUrl else "https://ui-avatars.com/api/?name=${user.name}&background=6366F1&color=fff",
                                contentDescription = null,
                                modifier = Modifier.size(44.dp).clip(CircleShape),
                                contentScale = ContentScale.Crop
                            )
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun ChatScreen(
    currentUserId: String,
    currentUserRole: UserRole?,
    receiverId: String,
    receiverName: String,
    onBack: () -> Unit,
    messages: List<ChatMessage>,
    onSendMessage: (String) -> Unit
) {
    var messageText by remember { mutableStateOf("") }
    Scaffold(
        topBar = { CommonHeader(receiverName, onBack) },
        bottomBar = {
            Surface(color = Color.White, tonalElevation = 8.dp) {
                Row(
                    modifier = Modifier
                        .padding(16.dp)
                        .navigationBarsPadding()
                        .imePadding(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = messageText,
                        onValueChange = { messageText = it },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(24.dp),
                        placeholder = { Text("Message...") }
                    )
                    Spacer(Modifier.width(8.dp))
                    IconButton(
                        onClick = {
                            if (messageText.isNotBlank()) {
                                onSendMessage(messageText)
                                messageText = ""
                            }
                        },
                        modifier = Modifier.background(AppTheme.Primary, CircleShape)
                    ) {
                        Icon(Icons.AutoMirrored.Filled.Send, null, tint = Color.White)
                    }
                }
            }
        }
    ) { padding ->
        Column(modifier = Modifier.padding(padding).fillMaxSize().background(Color(0xFFF1F5F9))) {
            LazyColumn(
                modifier = Modifier.weight(1f).padding(horizontal = 16.dp),
                reverseLayout = true,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(messages.reversed()) { msg ->
                    ChatBubble(msg, msg.senderId == currentUserId)
                }
            }
        }
    }
}

@Composable
fun ChatBubble(message: ChatMessage, isCurrentUser: Boolean) {
    Column(
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
        horizontalAlignment = if (isCurrentUser) Alignment.End else Alignment.Start
    ) {
        Surface(
            color = if (isCurrentUser) AppTheme.Primary else Color.White,
            shape = RoundedCornerShape(
                topStart = 16.dp,
                topEnd = 16.dp,
                bottomStart = if (isCurrentUser) 16.dp else 0.dp,
                bottomEnd = if (isCurrentUser) 0.dp else 16.dp
            ),
            shadowElevation = 2.dp
        ) {
            Column(Modifier.padding(12.dp)) {
                Text(text = message.message, color = if (isCurrentUser) Color.White else Color.Black)
                Text(
                    text = SimpleDateFormat("HH:mm", Locale.US).format(Date(message.timestamp)),
                    fontSize = 10.sp,
                    color = (if (isCurrentUser) Color.White else Color.Gray).copy(alpha = 0.7f),
                    modifier = Modifier.align(Alignment.End)
                )
            }
        }
    }
}
