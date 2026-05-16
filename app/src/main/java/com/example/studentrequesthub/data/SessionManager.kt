package com.example.studentrequesthub.data

import com.example.studentrequesthub.models.User
import com.example.studentrequesthub.models.UserRole
import com.google.firebase.auth.FirebaseUser
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

interface SessionManager {
    val currentUser: StateFlow<FirebaseUser?>
    val userRole: StateFlow<UserRole?>
    val userDetails: StateFlow<User?>
    
    fun updateSession(user: FirebaseUser?, role: UserRole?, details: User?)
    fun clearSession()
}

class DefaultSessionManager : SessionManager {
    private val _currentUser = MutableStateFlow<FirebaseUser?>(null)
    override val currentUser = _currentUser.asStateFlow()

    private val _userRole = MutableStateFlow<UserRole?>(null)
    override val userRole = _userRole.asStateFlow()

    private val _userDetails = MutableStateFlow<User?>(null)
    override val userDetails = _userDetails.asStateFlow()

    override fun updateSession(user: FirebaseUser?, role: UserRole?, details: User?) {
        _currentUser.value = user
        _userRole.value = role
        _userDetails.value = details
    }

    override fun clearSession() {
        _currentUser.value = null
        _userRole.value = null
        _userDetails.value = null
    }
}
