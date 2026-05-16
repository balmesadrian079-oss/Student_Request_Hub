package com.example.studentrequesthub.ui

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.studentrequesthub.models.*
import com.example.studentrequesthub.data.AuthRepository
import com.example.studentrequesthub.data.ChatRepository
import com.example.studentrequesthub.data.RequestRepository
import com.google.firebase.auth.FirebaseUser
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch
import java.util.*

class StudentHubViewModel(
    private val authRepository: AuthRepository,
    private val requestRepository: RequestRepository,
    private val chatRepository: ChatRepository
) : ViewModel() {

    var currentScreen by mutableStateOf(Screen.Splash)
    var currentUser by mutableStateOf<FirebaseUser?>(authRepository.currentUser)
    var userRole by mutableStateOf<UserRole?>(null)
    var userDetails by mutableStateOf<User?>(null)

    val requests = mutableStateListOf<StudentRequest>()
    val messages = mutableStateListOf<ChatMessage>()
    val chatUsers = mutableStateListOf<User>()

    private var authJob: Job? = null
    private var userDetailsJob: Job? = null
    private var requestsJob: Job? = null
    private var chatUsersJob: Job? = null
    private var messagesJob: Job? = null

    init {
        checkAuth()
    }

    private fun checkAuth() {
        authJob?.cancel()
        authJob = viewModelScope.launch {
            authRepository.currentUserRole
                .distinctUntilChanged()
                .collectLatest { role ->
                    userRole = role
                    currentUser = authRepository.currentUser
                    
                    if (currentUser != null) {
                        observeUserDetails(currentUser!!.uid)
                        if (userRole != null) {
                            if (currentScreen == Screen.Splash || currentScreen == Screen.StudentLogin || 
                                currentScreen == Screen.AdminLogin || currentScreen == Screen.RoleSelection) {
                                currentScreen = if (userRole == UserRole.ADMIN) Screen.AdminDashboard else Screen.StudentDashboard
                            }
                            observeRequests()
                        }
                    } else {
                        stopAllObservations()
                        if (currentScreen == Screen.Splash) {
                            currentScreen = Screen.RoleSelection
                        }
                    }
                }
        }
    }

    private fun observeUserDetails(uid: String) {
        userDetailsJob?.cancel()
        userDetailsJob = viewModelScope.launch {
            authRepository.getUserDetails(uid).collectLatest { details ->
                userDetails = details
            }
        }
    }

    private fun observeRequests() {
        requestsJob?.cancel()
        requestsJob = viewModelScope.launch {
            val roleStr = userRole?.toString() ?: "student"
            requestRepository.getRequests(roleStr, currentUser?.email).collectLatest { list ->
                requests.clear()
                requests.addAll(list)
            }
        }
    }

    private fun stopAllObservations() {
        userDetailsJob?.cancel()
        requestsJob?.cancel()
        chatUsersJob?.cancel()
        messagesJob?.cancel()
        userDetailsJob = null
        requestsJob = null
        chatUsersJob = null
        messagesJob = null
    }

    fun signIn(email: String, pass: String, onResult: (Boolean) -> Unit) {
        viewModelScope.launch {
            authRepository.signIn(email, pass).onSuccess {
                currentUser = it
                onResult(true)
            }.onFailure {
                onResult(false)
            }
        }
    }

    fun signUp(email: String, pass: String, user: User, onResult: (Boolean) -> Unit) {
        viewModelScope.launch {
            authRepository.signUp(email, pass, user).onSuccess {
                currentUser = authRepository.currentUser
                onResult(true)
            }.onFailure {
                onResult(false)
            }
        }
    }

    fun signOut() {
        authRepository.signOut()
        currentUser = null
        userRole = null
        userDetails = null
        currentScreen = Screen.RoleSelection
        stopAllObservations()
        requests.clear()
        messages.clear()
        chatUsers.clear()
    }

    fun submitRequest(desc: String, office: String, priority: String, type: String) {
        viewModelScope.launch {
            val request = StudentRequest(
                studentId = currentUser?.email ?: "",
                studentNumber = userDetails?.studentId ?: "",
                description = desc,
                office = office,
                priority = priority,
                requestType = type,
                status = RequestStatus.PENDING,
                timestamp = System.currentTimeMillis()
            )
            requestRepository.submitRequest(request)
        }
    }

    fun updateRequestStatus(id: String, status: RequestStatus, remarks: String?) {
        viewModelScope.launch {
            requestRepository.updateRequestStatus(id, status, remarks)
        }
    }

    fun attachResult(id: String, uri: String) {
        viewModelScope.launch {
            requestRepository.attachResultToRequest(id, uri)
        }
    }

    fun deleteRequest(id: String) {
        viewModelScope.launch {
            requestRepository.deleteRequest(id)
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

    fun sendMessage(chatId: String, text: String, receiverId: String) {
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

    fun observeChatUsers() {
        chatUsersJob?.cancel()
        chatUsersJob = viewModelScope.launch {
            chatRepository.getStudentUsers().collectLatest { list ->
                chatUsers.clear()
                chatUsers.addAll(list)
            }
        }
    }

    fun stopObservingChatUsers() {
        chatUsersJob?.cancel()
        chatUsersJob = null
        chatUsers.clear()
    }

    fun updateProfile(name: String, studentId: String, dept: String, status: String, photoUrl: String) {
        viewModelScope.launch {
            val updatedUser = userDetails?.copy(
                name = name,
                studentId = studentId,
                department = dept,
                status = status,
                photoUrl = photoUrl
            ) ?: User(
                uid = currentUser?.uid ?: "",
                name = name,
                email = currentUser?.email ?: "",
                studentId = studentId,
                department = dept,
                status = status,
                photoUrl = photoUrl,
                role = userRole ?: UserRole.STUDENT
            )
            authRepository.updateProfile(currentUser?.uid ?: "", updatedUser)
        }
    }
}
