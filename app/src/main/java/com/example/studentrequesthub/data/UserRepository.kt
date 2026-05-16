package com.example.studentrequesthub.data

import com.example.studentrequesthub.models.User
import kotlinx.coroutines.flow.Flow

interface UserRepository {
    fun getUserDetails(uid: String): Flow<User?>
    suspend fun updateProfile(uid: String, updates: User): Result<Unit>
    fun getStudentUsers(): Flow<List<User>>
}
