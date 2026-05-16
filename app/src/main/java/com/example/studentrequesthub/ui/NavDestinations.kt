package com.example.studentrequesthub.ui

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.automirrored.outlined.List
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.outlined.AccountCircle
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.ui.graphics.vector.ImageVector
import com.example.studentrequesthub.models.Screen

data class NavDestination(
    val screen: Screen,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

val StudentBottomNavItems = listOf(
    NavDestination(
        Screen.StudentDashboard, 
        "Home", 
        Icons.Filled.Home, 
        Icons.Outlined.Home
    ),
    NavDestination(
        Screen.MyRequests, 
        "Timeline", 
        Icons.AutoMirrored.Filled.List, 
        Icons.AutoMirrored.Outlined.List
    ),
    NavDestination(
        Screen.Notifications, 
        "Alerts", 
        Icons.Filled.Notifications, 
        Icons.Outlined.Notifications
    ),
    NavDestination(
        Screen.Profile, 
        "Profile", 
        Icons.Filled.AccountCircle, 
        Icons.Outlined.AccountCircle
    )
)
