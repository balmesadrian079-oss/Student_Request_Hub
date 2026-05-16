package com.example.studentrequesthub.data

import com.example.studentrequesthub.models.ChatMessage
import com.example.studentrequesthub.models.StudentRequest
import com.example.studentrequesthub.models.User
import com.google.firebase.auth.FirebaseUser
import kotlinx.coroutines.flow.Flow

interface StudentHubRepository {
    val currentUser: FirebaseUser?
    val currentUserRole: Flow<String?>
    
    suspend fun signIn(email: String, pass: String): Result<FirebaseUser>
    suspend fun signUp(email: String, pass: String, user: User): Result<FirebaseUser>
    fun signOut()
    
    fun getRequests(role: String, email: String?): Flow<List<StudentRequest>>
    suspend fun submitRequest(request: StudentRequest): Result<Unit>
    suspend fun updateRequestStatus(id: String, status: String, remarks: String?): Result<Unit>
    suspend fun attachResultToRequest(id: String, uri: String): Result<Unit>
    suspend fun deleteRequest(id: String): Result<Unit>
    
    fun getChatMessages(chatId: String): Flow<List<ChatMessage>>
    suspend fun sendMessage(chatId: String, message: ChatMessage): Result<Unit>
    fun getStudentUsers(): Flow<List<User>>
    
    suspend fun updateProfile(uid: String, updates: User): Result<Unit>
}
