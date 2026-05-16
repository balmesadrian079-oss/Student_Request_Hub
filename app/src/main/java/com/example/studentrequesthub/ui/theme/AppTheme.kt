package com.example.studentrequesthub.ui.theme

import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

object AppTheme {
    val Primary = Color(0xFF6366F1) // Modern Indigo
    val Secondary = Color(0xFF8B5CF6) // Modern Violet
    val Tertiary = Color(0xFF10B981) // Emerald 500
    val Background = Color(0xFFF8FAFC) // Slate 50
    val Surface = Color.White
    val TextMain = Color(0xFF0F172A) // Slate 900
    val TextSub = Color(0xFF64748B) // Slate 500
    val Danger = Color(0xFFEF4444) // Red 500
    val Warning = Color(0xFFF59E0B) // Amber 500

    val GradientPrimary = Brush.linearGradient(listOf(Primary, Secondary))
}
