package com.example.studentrequesthub.data

import com.example.studentrequesthub.models.User
import com.example.studentrequesthub.models.UserRole
import com.google.firebase.auth.FirebaseUser
import kotlinx.coroutines.flow.Flow

interface IdentityRepository {
    val currentUser: FirebaseUser?
    val currentUserRole: Flow<UserRole?>
    suspend fun signIn(email: String, pass: String): Result<FirebaseUser>
    suspend fun signUp(email: String, pass: String, user: User): Result<FirebaseUser>
    fun signOut()
}
