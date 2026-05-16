package com.example.studentrequesthub.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.studentrequesthub.models.User
import com.example.studentrequesthub.ui.components.CustomTextField
import com.example.studentrequesthub.ui.theme.AppTheme

@Composable
fun ProfileScreen(
    user: User,
    onLogout: () -> Unit,
    onUpdateProfile: (User) -> Unit
) {
    var isEditing by remember { mutableStateOf(false) }
    var name by remember { mutableStateOf(user.name) }
    var studentId by remember { mutableStateOf(user.studentId) }
    var photoUrl by remember { mutableStateOf(user.photoUrl) }
    
    val photoLauncher = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        uri?.let { photoUrl = it.toString() }
    }

    Column(modifier = Modifier.fillMaxSize().padding(32.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Text("My Account", fontSize = 28.sp, fontWeight = FontWeight.Black, color = AppTheme.TextMain)
        Spacer(Modifier.height(32.dp))
        
        Box {
            AsyncImage(
                model = if (photoUrl.isNotEmpty()) photoUrl else "https://ui-avatars.com/api/?name=${user.name}&background=6366F1&color=fff&size=200",
                contentDescription = null,
                modifier = Modifier.size(120.dp).clip(CircleShape).border(2.dp, AppTheme.Primary, CircleShape),
                contentScale = ContentScale.Crop
            )
            if (isEditing) {
                IconButton(
                    onClick = { photoLauncher.launch("image/*") },
                    modifier = Modifier.align(Alignment.BottomEnd).background(AppTheme.Primary, CircleShape).size(36.dp)
                ) {
                    Icon(Icons.Default.CameraAlt, null, tint = Color.White, modifier = Modifier.size(20.dp))
                }
            }
        }
        
        Spacer(Modifier.height(24.dp))
        if (isEditing) {
            CustomTextField(name, { name = it }, "Full Name", Icons.Default.Person)
            Spacer(Modifier.height(12.dp))
            CustomTextField(studentId, { studentId = it }, "Student ID", Icons.Default.Badge)
            Spacer(Modifier.height(24.dp))
            Button(
                onClick = {
                    onUpdateProfile(user.copy(name = name, studentId = studentId, photoUrl = photoUrl))
                    isEditing = false
                },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("Save Changes")
            }
            TextButton(onClick = { isEditing = false; name = user.name; studentId = user.studentId; photoUrl = user.photoUrl }) { Text("Cancel") }
        } else {
            Text(user.name, fontSize = 24.sp, fontWeight = FontWeight.Bold, color = AppTheme.TextMain)
            Text(user.studentId, color = AppTheme.TextSub)
            Spacer(Modifier.height(16.dp))
            Surface(color = AppTheme.Tertiary.copy(0.1f), shape = RoundedCornerShape(12.dp)) {
                Text(user.status, color = AppTheme.Tertiary, modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp), fontWeight = FontWeight.Bold, fontSize = 12.sp)
            }
            Spacer(Modifier.height(32.dp))
            OutlinedButton(onClick = { isEditing = true }, modifier = Modifier.fillMaxWidth().height(56.dp), shape = RoundedCornerShape(12.dp)) {
                Icon(Icons.Default.Edit, null)
                Spacer(Modifier.width(8.dp))
                Text("Edit Profile")
            }
        }
        Spacer(Modifier.weight(1f))
        TextButton(onClick = onLogout) { Text("Sign Out", color = AppTheme.Danger, fontWeight = FontWeight.Bold) }
    }
}
