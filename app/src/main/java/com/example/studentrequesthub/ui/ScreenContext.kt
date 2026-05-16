package com.example.studentrequesthub.ui

import android.content.Context
import androidx.compose.runtime.MutableState
import com.example.studentrequesthub.models.User
import com.google.firebase.auth.FirebaseUser

data class ScreenContext(
    val mainViewModel: MainViewModel,
    val authViewModel: AuthViewModel,
    val studentRequestViewModel: StudentRequestViewModel,
    val adminRequestViewModel: AdminRequestViewModel,
    val chatViewModel: ChatViewModel,
    val profileViewModel: ProfileViewModel,
    val chattingWithId: MutableState<String>,
    val chattingWithName: MutableState<String>,
    val selectedOffice: MutableState<String>,
    val currentUser: FirebaseUser?,
    val userDetails: User?,
    val context: Context
)
