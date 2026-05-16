package com.example.studentrequesthub.models

import androidx.compose.ui.graphics.Color
import com.example.studentrequesthub.ui.theme.AppTheme

enum class RequestStatus {
    PENDING, APPROVED, COMPLETED, REJECTED;

    fun getColor(): Color = when (this) {
        PENDING -> AppTheme.Warning
        APPROVED -> AppTheme.Primary
        COMPLETED -> AppTheme.Tertiary
        REJECTED -> AppTheme.Danger
    }

    override fun toString(): String = name.lowercase().replaceFirstChar { it.uppercase() }

    companion object {
        fun fromString(status: String?): RequestStatus = when (status?.lowercase()) {
            "approved" -> APPROVED
            "completed" -> COMPLETED
            "rejected" -> REJECTED
            else -> PENDING
        }
    }
}
