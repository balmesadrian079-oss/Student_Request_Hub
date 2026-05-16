package com.example.studentrequesthub.models

data class User(
    val uid: String = "",
    val name: String = "",
    val email: String = "",
    val studentId: String = "",
    val department: String = "General",
    val status: String = "Verified Student",
    val photoUrl: String = "",
    val role: UserRole = UserRole.STUDENT
) {
    val isAdmin: Boolean get() = role == UserRole.ADMIN
    val isStudent: Boolean get() = role == UserRole.STUDENT
}
