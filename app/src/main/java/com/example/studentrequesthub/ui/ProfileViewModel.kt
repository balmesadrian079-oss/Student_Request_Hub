package com.example.studentrequesthub.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.studentrequesthub.data.UserRepository
import com.example.studentrequesthub.models.User
import com.example.studentrequesthub.models.UserRole
import com.google.firebase.auth.FirebaseUser
import kotlinx.coroutines.launch

class ProfileViewModel(
    private val userRepository: UserRepository
) : ViewModel() {

    fun updateProfile(
        currentUser: FirebaseUser?,
        userDetails: User?,
        userRole: UserRole?,
        name: String,
        studentId: String,
        dept: String,
        status: String,
        photoUrl: String
    ) {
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
            userRepository.updateProfile(currentUser?.uid ?: "", updatedUser)
        }
    }
}
