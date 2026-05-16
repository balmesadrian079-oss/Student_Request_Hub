package com.example.studentrequesthub

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import com.example.studentrequesthub.models.*
import com.example.studentrequesthub.ui.*
import com.example.studentrequesthub.ui.theme.AppTheme

class MainActivity : ComponentActivity() {
    private val factory by lazy {
        val container = (application as StudentHubApplication).container
        val creators = mapOf<Class<out ViewModel>, () -> ViewModel>(
            MainViewModel::class.java to { MainViewModel(container.identityRepository, container.userRepository, container.sessionManager) },
            AuthViewModel::class.java to { AuthViewModel(container.identityRepository) },
            StudentRequestViewModel::class.java to { StudentRequestViewModel(container.studentRequestRepository, container.sessionManager) },
            AdminRequestViewModel::class.java to { AdminRequestViewModel(container.adminRequestRepository, container.sessionManager) },
            ChatViewModel::class.java to { ChatViewModel(container.chatRepository, container.userRepository, container.sessionManager) },
            ProfileViewModel::class.java to { ProfileViewModel(container.userRepository) }
        )
        StudentHubViewModelFactory(creators)
    }

    private val mainViewModel: MainViewModel by viewModels { factory }
    private val authViewModel: AuthViewModel by viewModels { factory }
    private val studentRequestViewModel: StudentRequestViewModel by viewModels { factory }
    private val adminRequestViewModel: AdminRequestViewModel by viewModels { factory }
    private val chatViewModel: ChatViewModel by viewModels { factory }
    private val profileViewModel: ProfileViewModel by viewModels { factory }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            StudentHubApp(
                mainViewModel,
                authViewModel,
                studentRequestViewModel,
                adminRequestViewModel,
                chatViewModel,
                profileViewModel
            )
        }
    }
}

@Composable
fun StudentHubApp(
    mainViewModel: MainViewModel,
    authViewModel: AuthViewModel,
    studentRequestViewModel: StudentRequestViewModel,
    adminRequestViewModel: AdminRequestViewModel,
    chatViewModel: ChatViewModel,
    profileViewModel: ProfileViewModel
) {
    val context = LocalContext.current
    val chattingWithId = rememberSaveable { mutableStateOf("") }
    val chattingWithName = rememberSaveable { mutableStateOf("") }
    val selectedOffice = rememberSaveable { mutableStateOf("Main Office") }

    val currentUser by mainViewModel.currentUser.collectAsState()
    val userRole by mainViewModel.userRole.collectAsState()
    val userDetails by mainViewModel.userDetails.collectAsState()

    val screenContext = ScreenContext(
        mainViewModel = mainViewModel,
        authViewModel = authViewModel,
        studentRequestViewModel = studentRequestViewModel,
        adminRequestViewModel = adminRequestViewModel,
        chatViewModel = chatViewModel,
        profileViewModel = profileViewModel,
        chattingWithId = chattingWithId,
        chattingWithName = chattingWithName,
        selectedOffice = selectedOffice,
        currentUser = currentUser,
        userDetails = userDetails,
        context = context
    )

    val studentScreens = remember { StudentBottomNavItems.map { it.screen } }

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
                if (mainViewModel.currentScreen in studentScreens && userRole == UserRole.STUDENT) {
                    NavigationBar(
                        containerColor = Color.White.copy(alpha = 0.95f),
                        tonalElevation = 8.dp,
                        modifier = Modifier.clip(RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp))
                    ) {
                        StudentBottomNavItems.forEach { destination ->
                            val isSelected = mainViewModel.currentScreen == destination.screen
                            NavigationBarItem(
                                selected = isSelected,
                                onClick = { mainViewModel.currentScreen = destination.screen },
                                icon = { 
                                    Icon(
                                        if (isSelected) destination.selectedIcon else destination.unselectedIcon, 
                                        contentDescription = destination.label
                                    ) 
                                },
                                label = { Text(destination.label) }
                            )
                        }
                    }
                }
            }
        ) { padding ->
            Box(modifier = Modifier.fillMaxSize().padding(padding)) {
                Crossfade(
                    targetState = mainViewModel.currentScreen,
                    animationSpec = tween(500),
                    label = "Nav"
                ) { screen ->
                    ScreenRegistry[screen]?.invoke(screenContext)
                }
            }
        }
    }
}
