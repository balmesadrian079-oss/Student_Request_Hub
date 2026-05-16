package com.example.studentrequesthub.ui

import android.widget.Toast
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import com.example.studentrequesthub.models.Screen
import com.example.studentrequesthub.models.User
import com.example.studentrequesthub.models.UserRole
import com.example.studentrequesthub.ui.screens.*

typealias ScreenContent = @Composable (ScreenContext) -> Unit

val ScreenRegistry: Map<Screen, ScreenContent> = mapOf(
    Screen.Splash to { SplashScreen() },
    
    Screen.RoleSelection to { context ->
        RoleSelectionScreen { context.mainViewModel.currentScreen = it }
    },
    
    Screen.StudentLogin to { context ->
        AuthScreen(
            title = "Student Login",
            subtitle = "Access your portal",
            onBack = { context.mainViewModel.currentScreen = Screen.RoleSelection },
            onAuth = { email, p ->
                context.authViewModel.signIn(email, p) { success ->
                    if (!success) Toast.makeText(context.context, "Login failed", Toast.LENGTH_SHORT).show()
                }
            },
            onSecondaryAction = { context.mainViewModel.currentScreen = Screen.StudentRegister },
            secondaryText = "New user? Create account"
        )
    },
    
    Screen.StudentRegister to { context ->
        RegisterScreen(
            onBack = { context.mainViewModel.currentScreen = Screen.StudentLogin },
            onRegister = { email, s, p ->
                val newUser = User(
                    email = email,
                    studentId = s,
                    role = UserRole.STUDENT,
                    name = email.substringBefore("@"),
                    department = "General",
                    status = "Verified Student"
                )
                context.authViewModel.signUp(email, p, newUser) { success ->
                    if (success) {
                        context.mainViewModel.currentScreen = Screen.StudentLogin
                        Toast.makeText(context.context, "Account Created!", Toast.LENGTH_SHORT).show()
                    }
                }
            }
        )
    },
    
    Screen.AdminLogin to { context ->
        AuthScreen(
            title = "Admin Portal",
            subtitle = "System access only",
            onBack = { context.mainViewModel.currentScreen = Screen.RoleSelection },
            onAuth = { email, p ->
                context.authViewModel.signIn(email, p) { success ->
                    if (!success) Toast.makeText(context.context, "Login failed", Toast.LENGTH_SHORT).show()
                }
            },
            onSecondaryAction = { context.mainViewModel.currentScreen = Screen.AdminRegister },
            secondaryText = "New Admin? Register",
            isAdmin = true
        )
    },
    
    Screen.AdminRegister to { context ->
        AdminRegisterScreen(
            onBack = { context.mainViewModel.currentScreen = Screen.AdminLogin },
            onRegister = { email, p ->
                val newAdmin = User(
                    email = email,
                    role = UserRole.ADMIN,
                    name = "Administrator"
                )
                context.authViewModel.signUp(email, p, newAdmin) { success ->
                    if (success) {
                        context.mainViewModel.currentScreen = Screen.AdminLogin
                    }
                }
            }
        )
    },
    
    Screen.StudentDashboard to { context ->
        val user = context.userDetails ?: User(name = "Student")
        StudentDashboard(
            user = user,
            requests = context.studentRequestViewModel.requests,
            onNavigate = { 
                if (it == Screen.Chat) {
                    context.chattingWithId.value = "support"
                    context.chattingWithName.value = "System Support"
                }
                context.mainViewModel.currentScreen = it 
            }
        )
    },
    
    Screen.CreateRequest to { context ->
        CreateRequestScreen(
            onBack = { context.mainViewModel.currentScreen = Screen.StudentDashboard },
            onSubmit = { desc, office, priority, type, _ ->
                context.studentRequestViewModel.submitRequest(
                    context.currentUser,
                    context.userDetails,
                    desc,
                    office,
                    priority,
                    type
                )
                context.mainViewModel.currentScreen = Screen.StudentDashboard
            }
        )
    },
    
    Screen.MyRequests to { context ->
        MyRequestsScreen(context.studentRequestViewModel.requests)
    },
    
    Screen.Profile to { context ->
        context.userDetails?.let { user ->
            ProfileScreen(
                user = user,
                onLogout = { context.authViewModel.signOut { context.mainViewModel.currentScreen = Screen.RoleSelection } },
                onUpdateProfile = { updatedUser ->
                    context.profileViewModel.updateProfile(
                        context.currentUser,
                        context.userDetails,
                        context.mainViewModel.userRole.value,
                        updatedUser.name,
                        updatedUser.studentId,
                        updatedUser.department,
                        updatedUser.status,
                        updatedUser.photoUrl
                    )
                }
            )
        }
    },
    
    Screen.AdminDashboard to { context ->
        AdminDashboard(
            requests = context.adminRequestViewModel.requests,
            onLogout = { context.authViewModel.signOut { context.mainViewModel.currentScreen = Screen.RoleSelection } },
            onOfficeClick = { 
                context.selectedOffice.value = it
                context.mainViewModel.currentScreen = Screen.AdminOfficeRequests 
            },
            onArchivesClick = { context.mainViewModel.currentScreen = Screen.AdminArchives },
            onMessagesClick = { context.mainViewModel.currentScreen = Screen.AdminChatList }
        )
    },
    
    Screen.AdminOfficeRequests to { context ->
        AdminOfficeRequestsScreen(
            office = context.selectedOffice.value,
            requests = context.adminRequestViewModel.requests,
            onBack = { context.mainViewModel.currentScreen = Screen.AdminDashboard },
            onUpdateStatus = { id, status, remarks ->
                context.adminRequestViewModel.updateRequestStatus(id, status, remarks)
            },
            onAttach = { id, uri ->
                context.adminRequestViewModel.attachResult(id, uri)
            }
        )
    },
    
    Screen.AdminArchives to { context ->
        AdminArchivesScreen(
            requests = context.adminRequestViewModel.requests,
            onBack = { context.mainViewModel.currentScreen = Screen.AdminDashboard },
            onDelete = { id -> context.adminRequestViewModel.deleteRequest(id) }
        )
    },
    
    Screen.AdminChatList to { context ->
        AdminChatListScreen(
            onBack = { context.mainViewModel.currentScreen = Screen.AdminDashboard },
            onChatClick = { id, name -> 
                context.chattingWithId.value = id
                context.chattingWithName.value = name
                context.mainViewModel.currentScreen = Screen.Chat
            },
            chatUsers = context.chatViewModel.chatUsers
        )
    },
    
    Screen.Chat to { context ->
        val userRole = context.mainViewModel.userRole.value
        val chatId = if (userRole == UserRole.ADMIN) "${context.chattingWithId.value}_support" else "${context.currentUser?.uid}_support"
        val receiverId = if (userRole == UserRole.ADMIN) context.chattingWithId.value else "support"
        
        DisposableEffect(chatId) {
            context.chatViewModel.observeMessages(chatId)
            onDispose { context.chatViewModel.stopObservingMessages() }
        }
        
        ChatScreen(
            currentUserId = context.currentUser?.uid ?: "",
            currentUserRole = userRole,
            receiverId = receiverId,
            receiverName = context.chattingWithName.value,
            onBack = { context.mainViewModel.currentScreen = if (userRole == UserRole.ADMIN) Screen.AdminChatList else Screen.StudentDashboard },
            messages = context.chatViewModel.messages,
            onSendMessage = { text -> 
                context.chatViewModel.sendMessage(
                    chatId,
                    text,
                    receiverId,
                    context.currentUser,
                    userRole
                ) 
            }
        )
    },
    
    Screen.Notifications to { NotificationsScreen() }
)
