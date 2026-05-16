package com.example.studentrequesthub.data

import com.example.studentrequesthub.models.ChatMessage
import com.example.studentrequesthub.models.User
import kotlinx.coroutines.flow.Flow

interface ChatRepository {
    fun getChatMessages(chatId: String): Flow<List<ChatMessage>>
    suspend fun sendMessage(chatId: String, message: ChatMessage): Result<Unit>
    fun getStudentUsers(): Flow<List<User>>
}
