package com.example.studentrequesthub.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.studentrequesthub.data.IdentityRepository
import com.example.studentrequesthub.models.User
import com.google.firebase.auth.FirebaseUser
import kotlinx.coroutines.launch

class AuthViewModel(
    private val identityRepository: IdentityRepository
) : ViewModel() {

    val currentUser: FirebaseUser?
        get() = identityRepository.currentUser

    fun signIn(email: String, pass: String, onResult: (Boolean) -> Unit) {
        viewModelScope.launch {
            identityRepository.signIn(email, pass).onSuccess {
                onResult(true)
            }.onFailure {
                onResult(false)
            }
        }
    }

    fun signUp(email: String, pass: String, user: User, onResult: (Boolean) -> Unit) {
        viewModelScope.launch {
            identityRepository.signUp(email, pass, user).onSuccess {
                onResult(true)
            }.onFailure {
                onResult(false)
            }
        }
    }

    fun signOut(onComplete: () -> Unit) {
        identityRepository.signOut()
        onComplete()
    }
}
