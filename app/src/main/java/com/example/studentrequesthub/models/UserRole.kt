package com.example.studentrequesthub.models

import com.google.firebase.firestore.PropertyName

enum class UserRole {
    @PropertyName("student")
    STUDENT,
    @PropertyName("admin")
    ADMIN;

    companion object {
        fun fromString(role: String?): UserRole = when (role?.lowercase()) {
            "admin" -> ADMIN
            else -> STUDENT
        }
    }

    override fun toString(): String = name.lowercase()
}
