package com.example.studentrequesthub.ui.screens

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.automirrored.filled.Message
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.studentrequesthub.models.Screen
import com.example.studentrequesthub.models.StudentRequest
import com.example.studentrequesthub.models.RequestStatus
import com.example.studentrequesthub.models.User
import com.example.studentrequesthub.ui.theme.AppTheme
import com.example.studentrequesthub.ui.components.getStatusColor
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun StudentDashboard(user: User, requests: List<StudentRequest>, onNavigate: (Screen) -> Unit) {
    val recentRequests = remember(requests) {
        requests.sortedByDescending { it.timestamp }.take(3)
    }

    Column(modifier = Modifier.fillMaxSize().background(AppTheme.Background).verticalScroll(rememberScrollState())) {
        Box(modifier = Modifier.fillMaxWidth().background(AppTheme.GradientPrimary, RoundedCornerShape(bottomStart = 32.dp, bottomEnd = 32.dp)).padding(32.dp)) {
            Column { 
                Text("Good day,", color = Color.White.copy(alpha = 0.8f), fontSize = 14.sp)
                Text(user.name.ifEmpty { "STUDENT" }.uppercase(), color = Color.White, fontSize = 28.sp, fontWeight = FontWeight.Black) 
            }
        }
        Column(modifier = Modifier.padding(24.dp)) {
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                QuickActionCard("New Request", Icons.Default.Add, AppTheme.Primary, Modifier.weight(1f)) { onNavigate(Screen.CreateRequest) }
                QuickActionCard("History", Icons.Default.History, AppTheme.Tertiary, Modifier.weight(1f)) { onNavigate(Screen.MyRequests) }
                QuickActionCard("Support", Icons.AutoMirrored.Filled.Message, AppTheme.Warning, Modifier.weight(1f)) { onNavigate(Screen.Chat) }
            }
            Spacer(modifier = Modifier.height(40.dp))
            Text("Recent Activity", fontWeight = FontWeight.Bold, fontSize = 20.sp, color = AppTheme.TextMain)
            Spacer(modifier = Modifier.height(16.dp))
            
            if (requests.isEmpty()) { 
                Surface(modifier = Modifier.fillMaxWidth().height(150.dp), shape = RoundedCornerShape(24.dp), color = Color.White, border = BorderStroke(1.dp, Color.LightGray.copy(0.2f))) { 
                    Box(contentAlignment = Alignment.Center) { Text("No active requests", color = AppTheme.TextSub) } 
                } 
            } else { 
                recentRequests.forEach { DashboardRequestItem(it) } 
            }
        }
    }
}

@Composable
fun AdminDashboard(requests: List<StudentRequest>, onLogout: () -> Unit, onOfficeClick: (String) -> Unit, onArchivesClick: () -> Unit, onMessagesClick: () -> Unit) {
    val pendingCount = remember(requests) {
        requests.count { it.status == RequestStatus.PENDING }
    }

    Column(modifier = Modifier.fillMaxSize().background(AppTheme.Background)) {
        Box(modifier = Modifier.fillMaxWidth().background(Color.Black).padding(32.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) { 
                    Text("Control Panel", color = Color.White.copy(0.6f), fontSize = 14.sp)
                    Text("ADMIN HUB", color = Color.White, fontSize = 28.sp, fontWeight = FontWeight.Black) 
                }
                IconButton(onClick = onLogout, modifier = Modifier.background(Color.White.copy(0.1f), CircleShape)) { 
                    Icon(Icons.AutoMirrored.Filled.Logout, null, tint = Color.White) 
                }
            }
        }
        Column(modifier = Modifier.padding(24.dp)) {
            AdminOfficeRow("Communication", 0, Icons.AutoMirrored.Filled.Message) { onMessagesClick() }
            AdminOfficeRow("Processing Queue", pendingCount, Icons.Default.PendingActions) { onOfficeClick("Main Office") }
            Spacer(modifier = Modifier.height(32.dp))
            Button(onClick = onArchivesClick, modifier = Modifier.fillMaxWidth().height(56.dp), shape = RoundedCornerShape(16.dp), colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1E293B))) { 
                Icon(Icons.Default.Inventory, null)
                Spacer(Modifier.width(8.dp))
                Text("System Archives") 
            }
        }
    }
}

@Composable
fun QuickActionCard(label: String, icon: ImageVector, color: Color, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Surface(onClick = onClick, shape = RoundedCornerShape(24.dp), color = Color.White, shadowElevation = 4.dp, modifier = modifier) {
        Column(modifier = Modifier.padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Box(modifier = Modifier.size(48.dp).background(color.copy(0.1f), CircleShape), contentAlignment = Alignment.Center) { 
                Icon(icon, null, tint = color) 
            }
            Spacer(modifier = Modifier.height(12.dp))
            Text(label, fontWeight = FontWeight.Bold, fontSize = 12.sp, color = AppTheme.TextMain)
        }
    }
}

@Composable
fun DashboardRequestItem(req: StudentRequest) {
    Surface(modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp), shape = RoundedCornerShape(20.dp), color = Color.White, border = BorderStroke(1.dp, Color.LightGray.copy(0.2f))) {
        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(modifier = Modifier.size(40.dp).background(getStatusColor(req.status).copy(0.1f), CircleShape), contentAlignment = Alignment.Center) { 
                Icon(Icons.Default.Description, null, tint = getStatusColor(req.status), modifier = Modifier.size(20.dp)) 
            }
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) { 
                Text(req.office, fontWeight = FontWeight.Bold, color = AppTheme.TextMain)
                Text(req.status.toString(), fontSize = 12.sp, color = getStatusColor(req.status), fontWeight = FontWeight.Medium)
            }
            val dateStr = remember(req.timestamp) {
                SimpleDateFormat("MMM dd", Locale.US).format(Date(req.timestamp))
            }
            Text(dateStr, fontSize = 12.sp, color = AppTheme.TextSub)
        }
    }
}

@Composable
fun AdminOfficeRow(title: String, count: Int, icon: ImageVector, onClick: () -> Unit) {
    Surface(onClick = onClick, modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp), shape = RoundedCornerShape(20.dp), color = Color.White, shadowElevation = 2.dp) {
        Row(modifier = Modifier.padding(20.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(modifier = Modifier.size(40.dp).background(AppTheme.Primary.copy(0.1f), CircleShape), contentAlignment = Alignment.Center) { 
                Icon(icon, null, tint = AppTheme.Primary, modifier = Modifier.size(20.dp)) 
            }
            Spacer(Modifier.width(16.dp))
            Text(title, fontWeight = FontWeight.Bold, color = AppTheme.TextMain, modifier = Modifier.weight(1f))
            if (count > 0) { 
                Badge(containerColor = AppTheme.Danger) { Text(count.toString(), color = Color.White) }
                Spacer(Modifier.width(12.dp)) 
            }
            Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, null, tint = Color.LightGray)
        }
    }
}
