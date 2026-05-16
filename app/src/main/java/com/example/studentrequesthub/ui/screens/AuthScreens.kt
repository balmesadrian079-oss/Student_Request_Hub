package com.example.studentrequesthub.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.studentrequesthub.models.Screen
import com.example.studentrequesthub.ui.theme.AppTheme
import com.example.studentrequesthub.ui.components.CustomTextField
import com.example.studentrequesthub.ui.components.SelectionCard

@Composable
fun RoleSelectionScreen(onNavigate: (Screen) -> Unit) {
    Column(modifier = Modifier.fillMaxSize().padding(32.dp), verticalArrangement = Arrangement.Center) {
        Text("I am a...", fontSize = 48.sp, fontWeight = FontWeight.Black, color = AppTheme.TextMain)
        Spacer(modifier = Modifier.height(48.dp))
        SelectionCard("Student", "Submit requests and track status", Icons.Default.Person, AppTheme.Primary) { onNavigate(Screen.StudentLogin) }
        Spacer(modifier = Modifier.height(24.dp))
        SelectionCard("Administrator", "Review and process system requests", Icons.Default.Settings, AppTheme.Secondary) { onNavigate(Screen.AdminLogin) }
    }
}

@Composable
fun AuthScreen(title: String, subtitle: String, onBack: () -> Unit, onAuth: (String, String) -> Unit, onSecondaryAction: (() -> Unit)? = null, secondaryText: String? = null, isAdmin: Boolean = false) {
    var e by remember { mutableStateOf("") }
    var p by remember { mutableStateOf("") }
    Column(modifier = Modifier.fillMaxSize().padding(32.dp), verticalArrangement = Arrangement.Center) {
        IconButton(onClick = onBack, modifier = Modifier.offset(x = (-12).dp)) { Icon(Icons.AutoMirrored.Filled.ArrowBack, null) }
        Text(title, fontSize = 36.sp, fontWeight = FontWeight.Black, color = if(isAdmin) Color.Black else AppTheme.Primary)
        Text(subtitle, color = AppTheme.TextSub, modifier = Modifier.padding(bottom = 40.dp))
        CustomTextField(e, { e = it }, "Email Address", Icons.Default.Email)
        Spacer(modifier = Modifier.height(16.dp))
        CustomTextField(p, { p = it }, "Password", Icons.Default.Lock, true)
        Spacer(modifier = Modifier.height(32.dp))
        Button(onClick = { if(e.isNotBlank() && p.isNotBlank()) onAuth(e, p) }, modifier = Modifier.fillMaxWidth().height(60.dp), shape = RoundedCornerShape(16.dp), colors = ButtonDefaults.buttonColors(containerColor = if(isAdmin) Color.Black else AppTheme.Primary)) { Text("Access Portal", fontSize = 18.sp, fontWeight = FontWeight.Bold) }
        if (onSecondaryAction != null) { TextButton(onClick = onSecondaryAction, modifier = Modifier.align(Alignment.CenterHorizontally).padding(top = 16.dp)) { Text(secondaryText ?: "", color = if(isAdmin) Color.Black else AppTheme.Primary, fontWeight = FontWeight.SemiBold) } }
    }
}

@Composable
fun RegisterScreen(onBack: () -> Unit, onRegister: (String, String, String) -> Unit) {
    var email by remember { mutableStateOf("") }
    var s by remember { mutableStateOf("") }
    var p by remember { mutableStateOf("") }
    Column(modifier = Modifier.fillMaxSize().padding(32.dp).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.Center) {
        IconButton(onClick = onBack, modifier = Modifier.offset(x = (-12).dp)) { Icon(Icons.AutoMirrored.Filled.ArrowBack, null) }
        Text("Create Account", fontSize = 36.sp, fontWeight = FontWeight.Black, color = AppTheme.Primary)
        Spacer(Modifier.height(40.dp))
        CustomTextField(email, { email = it }, "Email Address", Icons.Default.Email)
        Spacer(modifier = Modifier.height(16.dp))
        CustomTextField(s, { s = it }, "Student ID Number", Icons.Default.Badge)
        Spacer(modifier = Modifier.height(16.dp))
        CustomTextField(p, { p = it }, "Create Password", Icons.Default.Lock, true)
        Spacer(modifier = Modifier.height(48.dp))
        Button(onClick = { if(email.isNotBlank() && s.isNotBlank() && p.isNotBlank()) onRegister(email, s, p) }, modifier = Modifier.fillMaxWidth().height(60.dp), shape = RoundedCornerShape(16.dp)) { Text("Register Account", fontSize = 18.sp, fontWeight = FontWeight.Bold) }
    }
}

@Composable
fun AdminRegisterScreen(onBack: () -> Unit, onRegister: (String, String) -> Unit) {
    var email by remember { mutableStateOf("") }
    var p by remember { mutableStateOf("") }
    Column(modifier = Modifier.fillMaxSize().padding(32.dp), verticalArrangement = Arrangement.Center) {
        IconButton(onClick = onBack, modifier = Modifier.offset(x = (-12).dp)) { Icon(Icons.AutoMirrored.Filled.ArrowBack, null) }
        Text("Admin Setup", fontSize = 36.sp, fontWeight = FontWeight.Black, color = Color.Black)
        Spacer(modifier = Modifier.height(40.dp))
        CustomTextField(email, { email = it }, "Admin Email", Icons.Default.Email)
        Spacer(modifier = Modifier.height(16.dp))
        CustomTextField(p, { p = it }, "Password", Icons.Default.Lock, true)
        Spacer(modifier = Modifier.height(48.dp))
        Button(onClick = { if(email.isNotBlank() && p.isNotBlank()) onRegister(email, p) }, modifier = Modifier.fillMaxWidth().height(64.dp), shape = RoundedCornerShape(16.dp), colors = ButtonDefaults.buttonColors(containerColor = Color.Black)) { Text("Create Administrator", fontSize = 18.sp, fontWeight = FontWeight.Bold) }
    }
}
