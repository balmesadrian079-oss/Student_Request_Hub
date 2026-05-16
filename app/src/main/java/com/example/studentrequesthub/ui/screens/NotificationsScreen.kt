package com.example.studentrequesthub.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.studentrequesthub.models.Announcement
import com.example.studentrequesthub.ui.theme.AppTheme

@Composable
fun NotificationsScreen() {
    val dummyAnnouncements = listOf(
        Announcement(
            "System Update",
            "The Student Request Hub has been updated to version 1.0. New features include real-time chat with admins.",
            "Oct 24, 2023",
            Icons.Default.Info,
            AppTheme.Primary
        ),
        Announcement(
            "Maintenance Notice",
            "The system will be under maintenance on Sunday from 2:00 AM to 4:00 AM.",
            "Oct 22, 2023",
            Icons.Default.Campaign,
            AppTheme.Warning
        ),
        Announcement(
            "Welcome!",
            "Welcome to the new Student Request Hub! You can now easily submit and track your document requests.",
            "Oct 20, 2023",
            Icons.Default.Notifications,
            AppTheme.Tertiary
        )
    )

    Scaffold(
        topBar = {
            Column(Modifier.padding(24.dp)) {
                Text("Alerts", fontSize = 32.sp, fontWeight = FontWeight.Black, color = AppTheme.TextMain)
                Text("Latest announcements and updates", color = AppTheme.TextSub)
            }
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .padding(horizontal = 24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            items(dummyAnnouncements) { announcement ->
                AnnouncementCard(announcement)
            }
        }
    }
}

@Composable
fun AnnouncementCard(announcement: Announcement) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        color = Color.White,
        shadowElevation = 2.dp
    ) {
        Row(
            modifier = Modifier.padding(20.dp),
            verticalAlignment = Alignment.Top
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .background(announcement.color.copy(alpha = 0.1f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(announcement.icon, null, tint = announcement.color)
            }
            Spacer(Modifier.width(16.dp))
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        announcement.title,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        color = AppTheme.TextMain
                    )
                    Text(
                        announcement.date,
                        fontSize = 12.sp,
                        color = AppTheme.TextSub
                    )
                }
                Spacer(Modifier.height(8.dp))
                Text(
                    announcement.content,
                    fontSize = 14.sp,
                    color = AppTheme.TextSub,
                    lineHeight = 20.sp
                )
            }
        }
    }
}
