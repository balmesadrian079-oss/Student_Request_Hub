package com.example.studentrequesthub.models

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector

data class Announcement(
    val title: String,
    val content: String,
    val date: String,
    val icon: ImageVector,
    val color: Color
)
