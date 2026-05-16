package com.example.studentrequesthub.ui

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.studentrequesthub.data.IdentityRepository
import com.example.studentrequesthub.data.UserRepository
import com.example.studentrequesthub.data.SessionManager
import com.example.studentrequesthub.models.Screen
import com.example.studentrequesthub.models.User
import com.example.studentrequesthub.models.UserRole
import com.google.firebase.auth.FirebaseUser
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch

class MainViewModel(
    private val identityRepository: IdentityRepository,
    private val userRepository: UserRepository,
    private val sessionManager: SessionManager
) : ViewModel() {

    var currentScreen by mutableStateOf(Screen.Splash)
    
    // UI can now observe these directly from sessionManager or we can mirror them for convenience
    val currentUser = sessionManager.currentUser
    val userRole = sessionManager.userRole
    val userDetails = sessionManager.userDetails

    private var authJob: Job? = null
    private var userDetailsJob: Job? = null

    init {
        checkAuth()
    }

    private fun checkAuth() {
        authJob?.cancel()
        authJob = viewModelScope.launch {
            identityRepository.currentUserRole
                .distinctUntilChanged()
                .collectLatest { role ->
                    val user = identityRepository.currentUser
                    
                    if (user != null) {
                        observeUserDetails(user.uid)
                        // We update the session manager, which will notify other ViewModels
                        sessionManager.updateSession(user, role, sessionManager.userDetails.value)
                        
                        if (role != null) {
                            if (currentScreen == Screen.Splash || currentScreen == Screen.StudentLogin || 
                                currentScreen == Screen.AdminLogin || currentScreen == Screen.RoleSelection) {
                                currentScreen = if (role == UserRole.ADMIN) Screen.AdminDashboard else Screen.StudentDashboard
                            }
                        }
                    } else {
                        userDetailsJob?.cancel()
                        sessionManager.clearSession()
                        
                        val publicScreens = listOf(
                            Screen.RoleSelection, 
                            Screen.StudentLogin, 
                            Screen.AdminLogin, 
                            Screen.StudentRegister, 
                            Screen.AdminRegister
                        )
                        if (currentScreen !in publicScreens) {
                            currentScreen = Screen.RoleSelection
                        }
                    }
                }
        }
    }

    private fun observeUserDetails(uid: String) {
        userDetailsJob?.cancel()
        userDetailsJob = viewModelScope.launch {
            userRepository.getUserDetails(uid).collectLatest { details ->
                sessionManager.updateSession(
                    identityRepository.currentUser,
                    sessionManager.userRole.value,
                    details
                )
            }
        }
    }
}
