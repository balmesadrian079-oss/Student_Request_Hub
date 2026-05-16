package com.example.studentrequesthub

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.automirrored.outlined.List
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.outlined.AccountCircle
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.studentrequesthub.data.FirebaseAuthRepository
import com.example.studentrequesthub.data.FirebaseChatRepository
import com.example.studentrequesthub.data.FirebaseRequestRepository
import com.example.studentrequesthub.models.*
import com.example.studentrequesthub.ui.StudentHubViewModel
import com.example.studentrequesthub.ui.StudentHubViewModelFactory
import com.example.studentrequesthub.ui.screens.*
import com.example.studentrequesthub.ui.theme.AppTheme
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class MainActivity : ComponentActivity() {
    private val viewModel: StudentHubViewModel by viewModels {
        val db = FirebaseFirestore.getInstance()
        val auth = FirebaseAuth.getInstance()
        val authRepo = FirebaseAuthRepository(auth, db)
        val requestRepo = FirebaseRequestRepository(db)
        val chatRepo = FirebaseChatRepository(db)
        StudentHubViewModelFactory(authRepo, requestRepo, chatRepo)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            StudentHubApp(viewModel)
        }
    }
}

@Composable
fun StudentHubApp(viewModel: StudentHubViewModel) {
    val context = LocalContext.current
    var chattingWithId by rememberSaveable { mutableStateOf("") }
    var chattingWithName by rememberSaveable { mutableStateOf("") }
    var selectedOffice by rememberSaveable { mutableStateOf("Main Office") }

    val studentScreens = remember { 
        listOf(Screen.StudentDashboard, Screen.MyRequests, Screen.Notifications, Screen.Profile) 
    }

    MaterialTheme(
        colorScheme = lightColorScheme(
            primary = AppTheme.Primary,
            secondary = AppTheme.Secondary,
            background = AppTheme.Background,
            surface = AppTheme.Surface,
            error = AppTheme.Danger
        )
    ) {
        Scaffold(
            containerColor = AppTheme.Background,
            bottomBar = {
                if (viewModel.currentScreen in studentScreens && viewModel.userRole == UserRole.STUDENT) {
                    NavigationBar(
                        containerColor = Color.White.copy(alpha = 0.95f),
                        tonalElevation = 8.dp,
                        modifier = Modifier.clip(RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp))
                    ) {
                        NavigationBarItem(
                            selected = viewModel.currentScreen == Screen.StudentDashboard,
                            onClick = { viewModel.currentScreen = Screen.StudentDashboard },
                            icon = { Icon(if (viewModel.currentScreen == Screen.StudentDashboard) Icons.Filled.Home else Icons.Outlined.Home, null) },
                            label = { Text("Home") }
                        )
                        NavigationBarItem(
                            selected = viewModel.currentScreen == Screen.MyRequests,
                            onClick = { viewModel.currentScreen = Screen.MyRequests },
                            icon = { Icon(if (viewModel.currentScreen == Screen.MyRequests) Icons.AutoMirrored.Filled.List else Icons.AutoMirrored.Outlined.List, null) },
                            label = { Text("Timeline") }
                        )
                        NavigationBarItem(
                            selected = viewModel.currentScreen == Screen.Notifications,
                            onClick = { viewModel.currentScreen = Screen.Notifications },
                            icon = { Icon(if (viewModel.currentScreen == Screen.Notifications) Icons.Filled.Notifications else Icons.Outlined.Notifications, null) },
                            label = { Text("Alerts") }
                        )
                        NavigationBarItem(
                            selected = viewModel.currentScreen == Screen.Profile,
                            onClick = { viewModel.currentScreen = Screen.Profile },
                            icon = { Icon(if (viewModel.currentScreen == Screen.Profile) Icons.Filled.AccountCircle else Icons.Outlined.AccountCircle, null) },
                            label = { Text("Profile") }
                        )
                    }
                }
            }
        ) { padding ->
            Box(modifier = Modifier.fillMaxSize().padding(padding)) {
                Crossfade(
                    targetState = viewModel.currentScreen,
                    animationSpec = tween(500),
                    label = "Nav"
                ) { screen ->
                    when (screen) {
                        Screen.Splash -> SplashScreen()
                        Screen.RoleSelection -> RoleSelectionScreen { viewModel.currentScreen = it }
                        Screen.StudentLogin -> AuthScreen(
                            title = "Student Login",
                            subtitle = "Access your portal",
                            onBack = { viewModel.currentScreen = Screen.RoleSelection },
                            onAuth = { email, p ->
                                viewModel.signIn(email, p) { success ->
                                    if (!success) Toast.makeText(context, "Login failed", Toast.LENGTH_SHORT).show()
                                }
                            },
                            onSecondaryAction = { viewModel.currentScreen = Screen.StudentRegister },
                            secondaryText = "New user? Create account"
                        )
                        Screen.StudentRegister -> RegisterScreen(
                            onBack = { viewModel.currentScreen = Screen.StudentLogin },
                            onRegister = { email, s, p ->
                                val newUser = User(
                                    email = email,
                                    studentId = s,
                                    role = UserRole.STUDENT,
                                    name = email.substringBefore("@"),
                                    department = "General",
                                    status = "Verified Student"
                                )
                                viewModel.signUp(email, p, newUser) { success ->
                                    if (success) {
                                        viewModel.currentScreen = Screen.StudentLogin
                                        Toast.makeText(context, "Account Created!", Toast.LENGTH_SHORT).show()
                                    }
                                }
                            }
                        )
                        Screen.AdminLogin -> AuthScreen(
                            title = "Admin Portal",
                            subtitle = "System access only",
                            onBack = { viewModel.currentScreen = Screen.RoleSelection },
                            onAuth = { email, p ->
                                viewModel.signIn(email, p) { success ->
                                    if (!success) Toast.makeText(context, "Login failed", Toast.LENGTH_SHORT).show()
                                }
                            },
                            onSecondaryAction = { viewModel.currentScreen = Screen.AdminRegister },
                            secondaryText = "New Admin? Register",
                            isAdmin = true
                        )
                        Screen.AdminRegister -> AdminRegisterScreen(
                            onBack = { viewModel.currentScreen = Screen.AdminLogin },
                            onRegister = { email, p ->
                                val newAdmin = User(
                                    email = email,
                                    role = UserRole.ADMIN,
                                    name = "Administrator"
                                )
                                viewModel.signUp(email, p, newAdmin) { success ->
                                    if (success) {
                                        viewModel.currentScreen = Screen.AdminLogin
                                    }
                                }
                            }
                        )
                        Screen.StudentDashboard -> {
                            val user = viewModel.userDetails ?: User(name = "Student")
                            StudentDashboard(
                                user = user,
                                requests = viewModel.requests,
                                onNavigate = { 
                                    if (it == Screen.Chat) {
                                        chattingWithId = "support"
                                        chattingWithName = "System Support"
                                    }
                                    viewModel.currentScreen = it 
                                }
                            )
                        }
                        Screen.CreateRequest -> CreateRequestScreen(
                            onBack = { viewModel.currentScreen = Screen.StudentDashboard },
                            onSubmit = { desc, office, priority, type, _ ->
                                viewModel.submitRequest(desc, office, priority, type)
                                viewModel.currentScreen = Screen.StudentDashboard
                            }
                        )
                        Screen.MyRequests -> MyRequestsScreen(viewModel.requests)
                        Screen.Profile -> {
                            viewModel.userDetails?.let { user ->
                                ProfileScreen(
                                    user = user,
                                    onLogout = { viewModel.signOut() },
                                    onUpdateProfile = { updatedUser ->
                                        viewModel.updateProfile(
                                            updatedUser.name,
                                            updatedUser.studentId,
                                            updatedUser.department,
                                            updatedUser.status,
                                            updatedUser.photoUrl
                                        )
                                    }
                                )
                            }
                        }
                        Screen.AdminDashboard -> AdminDashboard(
                            requests = viewModel.requests,
                            onLogout = { viewModel.signOut() },
                            onOfficeClick = { 
                                selectedOffice = it
                                viewModel.currentScreen = Screen.AdminOfficeRequests 
                            },
                            onArchivesClick = { viewModel.currentScreen = Screen.AdminArchives },
                            onMessagesClick = { viewModel.currentScreen = Screen.AdminChatList }
                        )
                        Screen.AdminOfficeRequests -> AdminOfficeRequestsScreen(
                            office = selectedOffice,
                            requests = viewModel.requests,
                            onBack = { viewModel.currentScreen = Screen.AdminDashboard },
                            onUpdateStatus = { id, status, remarks ->
                                viewModel.updateRequestStatus(id, status, remarks)
                            },
                            onAttach = { id, uri ->
                                viewModel.attachResult(id, uri)
                            }
                        )
                        Screen.AdminArchives -> AdminArchivesScreen(
                            requests = viewModel.requests,
                            onBack = { viewModel.currentScreen = Screen.AdminDashboard },
                            onDelete = { id -> viewModel.deleteRequest(id) }
                        )
                        Screen.AdminChatList -> {
                            DisposableEffect(Unit) {
                                viewModel.observeChatUsers()
                                onDispose { viewModel.stopObservingChatUsers() }
                            }
                            AdminChatListScreen(
                                onBack = { viewModel.currentScreen = Screen.AdminDashboard },
                                onChatClick = { id, name -> 
                                    chattingWithId = id
                                    chattingWithName = name
                                    viewModel.currentScreen = Screen.Chat
                                },
                                chatUsers = viewModel.chatUsers
                            )
                        }
                        Screen.Chat -> {
                            val chatId = if (viewModel.userRole == UserRole.ADMIN) "${chattingWithId}_support" else "${viewModel.currentUser?.uid}_support"
                            val receiverId = if (viewModel.userRole == UserRole.ADMIN) chattingWithId else "support"
                            
                            DisposableEffect(chatId) {
                                viewModel.observeMessages(chatId)
                                onDispose { viewModel.stopObservingMessages() }
                            }
                            
                            ChatScreen(
                                currentUserId = viewModel.currentUser?.uid ?: "",
                                currentUserRole = viewModel.userRole,
                                receiverId = receiverId,
                                receiverName = chattingWithName,
                                onBack = { viewModel.currentScreen = if (viewModel.userRole == UserRole.ADMIN) Screen.AdminChatList else Screen.StudentDashboard },
                                messages = viewModel.messages,
                                onSendMessage = { text -> viewModel.sendMessage(chatId, text, receiverId) }
                            )
                        }
                        Screen.Notifications -> NotificationsScreen()
                    }
                }
            }
        }
    }
}
