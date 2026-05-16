package com.example.studentrequesthub.models

enum class UserRole {
    STUDENT, ADMIN;

    companion object {
        fun fromString(role: String?): UserRole = when (role?.lowercase()) {
            "admin" -> ADMIN
            else -> STUDENT
        }
    }

    override fun toString(): String = name.lowercase()
}
