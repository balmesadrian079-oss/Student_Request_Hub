package com.example.studentrequesthub.ui

import androidx.compose.runtime.mutableStateListOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.studentrequesthub.data.ChatRepository
import com.example.studentrequesthub.data.UserRepository
import com.example.studentrequesthub.data.SessionManager
import com.example.studentrequesthub.models.ChatMessage
import com.example.studentrequesthub.models.User
import com.example.studentrequesthub.models.UserRole
import com.google.firebase.auth.FirebaseUser
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import java.util.*

class ChatViewModel(
    private val chatRepository: ChatRepository,
    private val userRepository: UserRepository,
    private val sessionManager: SessionManager
) : ViewModel() {

    val messages = mutableStateListOf<ChatMessage>()
    val chatUsers = mutableStateListOf<User>()

    private var messagesJob: Job? = null
    private var chatUsersJob: Job? = null

    init {
        observeSession()
    }

    private fun observeSession() {
        viewModelScope.launch {
            sessionManager.userRole.collectLatest { role ->
                if (role == UserRole.ADMIN) {
                    observeChatUsers()
                } else {
                    stopObservingChatUsers()
                }
            }
        }
    }

    fun observeMessages(chatId: String) {
        messagesJob?.cancel()
        messagesJob = viewModelScope.launch {
            chatRepository.getChatMessages(chatId).collectLatest { list ->
                messages.clear()
                messages.addAll(list)
            }
        }
    }

    fun stopObservingMessages() {
        messagesJob?.cancel()
        messagesJob = null
        messages.clear()
    }

    fun sendMessage(chatId: String, text: String, receiverId: String, currentUser: FirebaseUser?, userRole: UserRole?) {
        viewModelScope.launch {
            val msg = ChatMessage(
                id = UUID.randomUUID().toString(),
                chatId = chatId,
                senderId = currentUser?.uid ?: "",
                receiverId = receiverId,
                message = text,
                timestamp = System.currentTimeMillis()
            )
            chatRepository.sendMessage(chatId, msg)
            
            if (userRole == UserRole.STUDENT) {
                val replyText = if (text.contains("hi", true)) "Hello! How can we help you?" else "An administrator has been notified."
                val reply = ChatMessage(
                    id = UUID.randomUUID().toString(),
                    chatId = chatId,
                    senderId = "system_bot",
                    receiverId = currentUser?.uid ?: "",
                    message = "[BOT]: $replyText",
                    timestamp = System.currentTimeMillis() + 500
                )
                chatRepository.sendMessage(chatId, reply)
            }
        }
    }

    private fun observeChatUsers() {
        chatUsersJob?.cancel()
        chatUsersJob = viewModelScope.launch {
            userRepository.getStudentUsers().collectLatest { list ->
                chatUsers.clear()
                chatUsers.addAll(list)
            }
        }
    }

    private fun stopObservingChatUsers() {
        chatUsersJob?.cancel()
        chatUsersJob = null
        chatUsers.clear()
    }

    override fun onCleared() {
        super.onCleared()
        messagesJob?.cancel()
        chatUsersJob?.cancel()
    }
}
