package com.example.studentrequesthub.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.studentrequesthub.data.AuthRepository
import com.example.studentrequesthub.data.ChatRepository
import com.example.studentrequesthub.data.RequestRepository

class StudentHubViewModelFactory(
    private val authRepository: AuthRepository,
    private val requestRepository: RequestRepository,
    private val chatRepository: ChatRepository
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(StudentHubViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return StudentHubViewModel(authRepository, requestRepository, chatRepository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
