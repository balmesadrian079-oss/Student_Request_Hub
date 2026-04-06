package com.example.studentrequesthub

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.webkit.MimeTypeMap
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.*
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import java.text.SimpleDateFormat
import java.util.*

// --- DATA MODELS ---
data class StudentRequest(
    val id: Int,
    val studentId: String,
    val studentNumber: String,
    val description: String,
    val status: String = "Pending",
    val office: String = "General",
    val priority: String = "Normal",
    val requestType: String = "General",
    val hasAttachment: Boolean = false,
    val responseUri: String? = null,
    val timestamp: Long = System.currentTimeMillis()
)

data class Announcement(
    val title: String,
    val content: String,
    val date: String,
    val icon: ImageVector,
    val color: Color
)

enum class Screen {
    Splash, RoleSelection, StudentLogin, StudentRegister, AdminLogin,
    StudentDashboard, AdminDashboard, CreateRequest, MyRequests, Profile,
    AdminOfficeRequests, AdminArchives, Notifications
}

// --- APP THEME COLORS ---
object AppTheme {
    val Primary = Color(0xFF4F46E5) // Indigo 600
    val Secondary = Color(0xFF7C3AED) // Violet 600
    val Tertiary = Color(0xFF10B981) // Emerald 500
    val Background = Color(0xFFF9FAFB) // Gray 50
    val Surface = Color.White
    val TextMain = Color(0xFF111827) // Gray 900
    val TextSub = Color(0xFF6B7280) // Gray 500
    val Danger = Color(0xFFEF4444) // Red 500
    val Warning = Color(0xFFF59E0B) // Amber 500

    val Gradient = Brush.linearGradient(listOf(Primary, Secondary))
    val SoftGradient = Brush.linearGradient(listOf(Color(0xFFEEF2FF), Color(0xFFF5F3FF)))
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            StudentHubApp()
        }
    }
}

@Composable
fun StudentHubApp() {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("HUB_PREMIUM_DATA_V2", Context.MODE_PRIVATE) }

    // Using rememberSaveable to ensure state is kept even during transitions
    var currentScreen by rememberSaveable { mutableStateOf(Screen.Splash) }
    var currentUser by rememberSaveable { mutableStateOf<String?>(null) }
    var selectedOffice by rememberSaveable { mutableStateOf("General") }

    val users = remember { mutableStateMapOf<String, Pair<String, String>>() }
    val requests = remember { mutableStateListOf<StudentRequest>() }
    var requestIdCounter by remember { mutableIntStateOf(1) }

    // Load Data
    LaunchedEffect(Unit) {
        prefs.getStringSet("users", null)?.forEach { entry ->
            val parts = entry.split(":::")
            if (parts.size == 3) users[parts[0]] = Pair(parts[1], parts[2])
        }
        prefs.getStringSet("requests", null)?.map { entry ->
            val parts = entry.split(":::")
            if (parts.size >= 11) {
                val req = StudentRequest(
                    parts[0].toInt(), parts[1], parts[2], parts[3], parts[4], parts[5],
                    parts[6], parts[7], parts[8].toBoolean(), if (parts[9] == "null") null else parts[9],
                    parts[10].toLong()
                )
                requests.add(req)
                if (req.id >= requestIdCounter) requestIdCounter = req.id + 1
            } else if (parts.size == 10) {
                val req = StudentRequest(
                    parts[0].toInt(), parts[1], parts[2], parts[3], parts[4], parts[5],
                    parts[6], parts[7], parts[8].toBoolean(), if (parts[9] == "null") null else parts[9],
                    System.currentTimeMillis()
                )
                requests.add(req)
                if (req.id >= requestIdCounter) requestIdCounter = req.id + 1
            }
        }
        if (currentScreen == Screen.Splash) {
            kotlinx.coroutines.delay(2000)
            currentScreen = Screen.RoleSelection
        }
    }

    val saveData = {
        val userEntries = users.map { "${it.key}:::${it.value.first}:::${it.value.second}" }
        val reqEntries = requests.map { "${it.id}:::${it.studentId}:::${it.studentNumber}:::${it.description}:::${it.status}:::${it.office}:::${it.priority}:::${it.requestType}:::${it.hasAttachment}:::${it.responseUri ?: "null"}:::${it.timestamp}" }
        prefs.edit().putStringSet("users", userEntries.toSet()).putStringSet("requests", reqEntries.toSet()).apply()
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
        val studentScreens = listOf(Screen.StudentDashboard, Screen.MyRequests, Screen.Notifications, Screen.Profile)

        Scaffold(
            containerColor = AppTheme.Background,
            bottomBar = {
                if (currentScreen in studentScreens) {
                    NavigationBar(containerColor = Color.White, tonalElevation = 8.dp) {
                        NavigationBarItem(
                            selected = currentScreen == Screen.StudentDashboard,
                            onClick = { currentScreen = Screen.StudentDashboard },
                            icon = { Icon(Icons.Default.Home, null) },
                            label = { Text("Home") }
                        )
                        NavigationBarItem(
                            selected = currentScreen == Screen.MyRequests,
                            onClick = { currentScreen = Screen.MyRequests },
                            icon = { Icon(Icons.AutoMirrored.Filled.List, null) },
                            label = { Text("Timeline") }
                        )
                        NavigationBarItem(
                            selected = currentScreen == Screen.Notifications,
                            onClick = { currentScreen = Screen.Notifications },
                            icon = { Icon(Icons.Default.Notifications, null) },
                            label = { Text("Alerts") }
                        )
                        NavigationBarItem(
                            selected = currentScreen == Screen.Profile,
                            onClick = { currentScreen = Screen.Profile },
                            icon = { Icon(Icons.Default.AccountCircle, null) },
                            label = { Text("Profile") }
                        )
                    }
                }
            }
        ) { padding ->
            Box(modifier = Modifier.fillMaxSize().padding(padding)) {
                AnimatedContent(
                    targetState = currentScreen,
                    transitionSpec = {
                        fadeIn(tween(400)) + scaleIn(initialScale = 0.98f) togetherWith fadeOut(tween(300))
                    },
                    label = "ScreenNavigation"
                ) { screen ->
                    when (screen) {
                        Screen.Splash -> SplashScreen()
                        Screen.RoleSelection -> RoleSelectionScreen { currentScreen = it }
                        Screen.StudentLogin -> AuthScreen(
                            title = "Student Login",
                            subtitle = "Access your academic portal",
                            onBack = { currentScreen = Screen.RoleSelection },
                            onAuth = { u, p ->
                                if (users[u]?.first == p) {
                                    currentUser = u
                                    currentScreen = Screen.StudentDashboard
                                } else Toast.makeText(context, "Invalid credentials", Toast.LENGTH_SHORT).show()
                            },
                            onSecondaryAction = { currentScreen = Screen.StudentRegister },
                            secondaryText = "New user? Register now"
                        )
                        Screen.StudentRegister -> RegisterScreen(
                            onBack = { currentScreen = Screen.StudentLogin },
                            onRegister = { u, s, p ->
                                if (users.containsKey(u)) {
                                    Toast.makeText(context, "User already exists", Toast.LENGTH_SHORT).show()
                                } else {
                                    users[u] = Pair(p, s)
                                    saveData()
                                    currentScreen = Screen.StudentLogin
                                    Toast.makeText(context, "Account Created!", Toast.LENGTH_SHORT).show()
                                }
                            }
                        )
                        Screen.AdminLogin -> AuthScreen(
                            title = "Admin Portal",
                            subtitle = "Authorized system access only",
                            onBack = { currentScreen = Screen.RoleSelection },
                            onAuth = { u, p ->
                                if (u == "admin" && p == "admin123") currentScreen = Screen.AdminDashboard
                                else Toast.makeText(context, "Unauthorized access", Toast.LENGTH_SHORT).show()
                            },
                            isAdmin = true
                        )
                        Screen.StudentDashboard -> StudentDashboard(
                            user = currentUser ?: "",
                            requests = requests.filter { it.studentId == currentUser },
                            onNavigate = { currentScreen = it }
                        )
                        Screen.CreateRequest -> CreateRequestScreen(
                            onBack = { currentScreen = Screen.StudentDashboard },
                            onSubmit = { desc, office, priority, type ->
                                requests.add(StudentRequest(requestIdCounter++, currentUser!!, users[currentUser!!]?.second ?: "", desc, office = office, priority = priority, requestType = type))
                                saveData()
                                currentScreen = Screen.StudentDashboard
                                Toast.makeText(context, "Request Submitted Successfully", Toast.LENGTH_LONG).show()
                            }
                        )
                        Screen.MyRequests -> MyRequestsScreen(
                            requests = requests.filter { it.studentId == currentUser }.sortedByDescending { it.timestamp }
                        )
                        Screen.Profile -> ProfileScreen(
                            user = currentUser ?: "",
                            studentNum = if (currentUser != null) users[currentUser!!]?.second ?: "" else "",
                            onLogout = {
                                currentUser = null
                                currentScreen = Screen.RoleSelection
                            },
                            onUpdateProfile = { newName, newNum ->
                                val oldPass = users[currentUser!!]?.first ?: ""
                                users[currentUser!!] = Pair(oldPass, newNum)
                                saveData()
                                Toast.makeText(context, "Profile Synchronized", Toast.LENGTH_SHORT).show()
                            }
                        )
                        Screen.AdminDashboard -> AdminDashboard(
                            requests = requests,
                            onLogout = { currentScreen = Screen.RoleSelection },
                            onOfficeClick = { selectedOffice = it; currentScreen = Screen.AdminOfficeRequests },
                            onArchivesClick = { currentScreen = Screen.AdminArchives }
                        )
                        Screen.AdminOfficeRequests -> AdminOfficeRequestsScreen(
                            office = selectedOffice,
                            requests = requests,
                            onBack = { currentScreen = Screen.AdminDashboard },
                            onUpdateStatus = { id, status ->
                                val index = requests.indexOfFirst { it.id == id }
                                if (index != -1) {
                                    requests[index] = requests[index].copy(status = status)
                                    saveData()
                                }
                            },
                            onAttach = { id, uri ->
                                val index = requests.indexOfFirst { it.id == id }
                                if (index != -1) {
                                    requests[index] = requests[index].copy(status = "Processed", hasAttachment = true, responseUri = uri)
                                    saveData()
                                }
                            }
                        )
                        Screen.AdminArchives -> AdminArchivesScreen(
                            requests = requests,
                            onBack = { currentScreen = Screen.AdminDashboard },
                            onDelete = { id ->
                                requests.removeIf { r -> r.id == id }
                                saveData()
                            }
                        )
                        Screen.Notifications -> NotificationsScreen()
                    }
                }
            }
        }
    }
}

// --- CORE SCREENS ---

@Composable
fun SplashScreen() {
    val infiniteTransition = rememberInfiniteTransition(label = "pulse")
    val scale by infiniteTransition.animateFloat(initialValue = 1f, targetValue = 1.1f, animationSpec = infiniteRepeatable(tween(1200), RepeatMode.Reverse), label = "pulse")

    Box(modifier = Modifier.fillMaxSize().background(AppTheme.Gradient), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Box(modifier = Modifier.size(160.dp).background(Color.White.copy(0.15f), CircleShape), contentAlignment = Alignment.Center) {
                Icon(Icons.AutoMirrored.Filled.Send, contentDescription = null, tint = Color.White, modifier = Modifier.size(80.dp).alpha(scale))
            }
            Spacer(modifier = Modifier.height(32.dp))
            Text("StudentHub", color = Color.White, fontSize = 48.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = (-1).sp)
            Text("Connecting Campus Services", color = Color.White.copy(0.8f), fontSize = 18.sp, fontWeight = FontWeight.Medium)
        }
        CircularProgressIndicator(modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 64.dp), color = Color.White.copy(0.5f))
    }
}

@Composable
fun RoleSelectionScreen(onNavigate: (Screen) -> Unit) {
    Column(modifier = Modifier.fillMaxSize().padding(horizontal = 32.dp, vertical = 64.dp)) {
        Text("Welcome to\nStudentHub", fontSize = 42.sp, fontWeight = FontWeight.Black, color = AppTheme.TextMain, lineHeight = 48.sp)
        Text("Streamline your academic requests with ease.", color = AppTheme.TextSub, fontSize = 18.sp, modifier = Modifier.padding(top = 16.dp, bottom = 64.dp))

        SelectionCard("Student Portal", "Submit & track your requests", Icons.Default.Person, AppTheme.Primary) { onNavigate(Screen.StudentLogin) }
        Spacer(modifier = Modifier.height(24.dp))
        SelectionCard("Admin Portal", "Review & manage system logs", Icons.Default.Settings, AppTheme.TextMain) { onNavigate(Screen.AdminLogin) }

        Spacer(modifier = Modifier.weight(1f))
        Text("© 2024 Academic Solutions Inc.", modifier = Modifier.align(Alignment.CenterHorizontally), color = AppTheme.TextSub, fontSize = 12.sp)
    }
}

@Composable
fun SelectionCard(title: String, desc: String, icon: ImageVector, color: Color, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(24.dp),
        color = Color.White,
        shadowElevation = 8.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(modifier = Modifier.padding(24.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(modifier = Modifier.size(64.dp).background(color.copy(0.1f), CircleShape), contentAlignment = Alignment.Center) {
                Icon(icon, null, tint = color, modifier = Modifier.size(32.dp))
            }
            Spacer(modifier = Modifier.width(20.dp))
            Column {
                Text(title, fontWeight = FontWeight.Bold, fontSize = 20.sp, color = AppTheme.TextMain)
                Text(desc, fontSize = 14.sp, color = AppTheme.TextSub)
            }
            Spacer(modifier = Modifier.weight(1f))
            Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, null, tint = Color.LightGray)
        }
    }
}

@Composable
fun AuthScreen(title: String, subtitle: String, onBack: () -> Unit, onAuth: (String, String) -> Unit, onSecondaryAction: (() -> Unit)? = null, secondaryText: String? = null, isAdmin: Boolean = false) {
    var u by remember { mutableStateOf("") }
    var p by remember { mutableStateOf("") }

    Column(modifier = Modifier.fillMaxSize().padding(32.dp), verticalArrangement = Arrangement.Center) {
        IconButton(onClick = onBack, modifier = Modifier.offset(x = (-12).dp)) { Icon(Icons.AutoMirrored.Filled.ArrowBack, null) }
        Spacer(modifier = Modifier.height(32.dp))
        Text(title, fontSize = 36.sp, fontWeight = FontWeight.Black, color = if(isAdmin) Color.Black else AppTheme.Primary)
        Text(subtitle, color = AppTheme.TextSub, modifier = Modifier.padding(top = 8.dp, bottom = 48.dp))

        CustomTextField(value = u, onValueChange = { u = it }, label = "Username", icon = Icons.Default.Person)
        Spacer(modifier = Modifier.height(20.dp))
        CustomTextField(value = p, onValueChange = { p = it }, label = "Password", icon = Icons.Default.Lock, isPassword = true)

        Spacer(modifier = Modifier.height(48.dp))
        Button(
            onClick = { if(u.isNotBlank() && p.isNotBlank()) onAuth(u, p) },
            modifier = Modifier.fillMaxWidth().height(64.dp),
            shape = RoundedCornerShape(20.dp),
            colors = ButtonDefaults.buttonColors(containerColor = if(isAdmin) Color.Black else AppTheme.Primary)
        ) { Text("Sign In", fontWeight = FontWeight.Bold, fontSize = 18.sp) }

        if (onSecondaryAction != null) {
            TextButton(onClick = onSecondaryAction, modifier = Modifier.align(Alignment.CenterHorizontally).padding(top = 16.dp)) { Text(secondaryText ?: "", color = AppTheme.Primary) }
        }
    }
}

@Composable
fun RegisterScreen(onBack: () -> Unit, onRegister: (String, String, String) -> Unit) {
    var u by remember { mutableStateOf("") }
    var s by remember { mutableStateOf("") }
    var p by remember { mutableStateOf("") }

    Column(modifier = Modifier.fillMaxSize().padding(32.dp), verticalArrangement = Arrangement.Center) {
        IconButton(onClick = onBack, modifier = Modifier.offset(x = (-12).dp)) { Icon(Icons.AutoMirrored.Filled.ArrowBack, null) }
        Spacer(modifier = Modifier.height(32.dp))
        Text("Join Us", fontSize = 36.sp, fontWeight = FontWeight.Black, color = AppTheme.Primary)
        Text("Create your unique student identity", color = AppTheme.TextSub, modifier = Modifier.padding(top = 8.dp, bottom = 40.dp))

        CustomTextField(u, { u = it }, "Username", Icons.Default.Person)
        Spacer(modifier = Modifier.height(16.dp))
        CustomTextField(s, { s = it }, "Student ID Number", Icons.Default.Info)
        Spacer(modifier = Modifier.height(16.dp))
        CustomTextField(p, { p = it }, "Security Password", Icons.Default.Lock, isPassword = true)

        Spacer(modifier = Modifier.height(48.dp))
        Button(onClick = { if(u.isNotBlank() && s.isNotBlank() && p.isNotBlank()) onRegister(u, s, p) }, modifier = Modifier.fillMaxWidth().height(64.dp), shape = RoundedCornerShape(20.dp)) {
            Text("Create Account", fontWeight = FontWeight.Bold, fontSize = 18.sp)
        }
    }
}

@Composable
fun CustomTextField(value: String, onValueChange: (String) -> Unit, label: String, icon: ImageVector, isPassword: Boolean = false) {
    OutlinedTextField(
        value = value, onValueChange = onValueChange,
        label = { Text(label) },
        leadingIcon = { Icon(icon, null, tint = AppTheme.Primary) },
        modifier = Modifier.fillMaxWidth(),
        singleLine = true,
        shape = RoundedCornerShape(20.dp),
        visualTransformation = if (isPassword) PasswordVisualTransformation() else androidx.compose.ui.text.input.VisualTransformation.None,
        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = AppTheme.Primary, unfocusedBorderColor = Color.LightGray)
    )
}

@Composable
fun StudentDashboard(user: String, requests: List<StudentRequest>, onNavigate: (Screen) -> Unit) {
    Column(modifier = Modifier.fillMaxSize().padding(horizontal = 24.dp).verticalScroll(rememberScrollState())) {
        Spacer(modifier = Modifier.height(32.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
                Text("Hello,", color = AppTheme.TextSub, fontSize = 14.sp)
                Text(user.uppercase(), fontSize = 28.sp, fontWeight = FontWeight.Black, color = AppTheme.TextMain)
            }
            Surface(
                onClick = { onNavigate(Screen.CreateRequest) },
                shape = CircleShape,
                color = AppTheme.Primary,
                contentColor = Color.White,
                shadowElevation = 4.dp
            ) {
                Icon(Icons.Default.Add, null, modifier = Modifier.padding(12.dp))
            }
        }

        Spacer(modifier = Modifier.height(32.dp))
        AnnouncementBanner()

        Spacer(modifier = Modifier.height(40.dp))
        SectionTitle("Quick Services")
        Spacer(modifier = Modifier.height(16.dp))
        LazyRow(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            item { QuickActionCard("New Request", Icons.Default.Create, AppTheme.Primary) { onNavigate(Screen.CreateRequest) } }
            item { QuickActionCard("Track Status", Icons.AutoMirrored.Filled.Send, AppTheme.Tertiary) { onNavigate(Screen.MyRequests) } }
            item { QuickActionCard("Contact Support", Icons.Default.Email, AppTheme.Warning) { } }
        }

        Spacer(modifier = Modifier.height(40.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            SectionTitle("Recent Activity")
            Spacer(modifier = Modifier.weight(1f))
            TextButton(onClick = { onNavigate(Screen.MyRequests) }) { Text("View All", color = AppTheme.Primary) }
        }

        if (requests.isEmpty()) {
            EmptyActivityState()
        } else {
            requests.sortedByDescending { it.timestamp }.take(3).forEach { req ->
                DashboardRequestItem(req)
            }
        }
        Spacer(modifier = Modifier.height(32.dp))
    }
}

@Composable
fun AnnouncementBanner() {
    val announcements = listOf(
        Announcement("Campus Maintenance", "Library will be closed this Sunday.", "Oct 24", Icons.Default.Info, AppTheme.Warning),
        Announcement("New Document Types", "Transcript requests are now available.", "Oct 22", Icons.Default.Star, AppTheme.Tertiary)
    )

    LazyRow(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
        items(announcements) { item ->
            Surface(modifier = Modifier.width(300.dp), shape = RoundedCornerShape(28.dp), color = item.color.copy(0.1f)) {
                Row(modifier = Modifier.padding(20.dp), verticalAlignment = Alignment.CenterVertically) {
                    Box(modifier = Modifier.size(48.dp).background(item.color.copy(0.2f), CircleShape), contentAlignment = Alignment.Center) {
                        Icon(item.icon, null, tint = item.color)
                    }
                    Spacer(modifier = Modifier.width(16.dp))
                    Column {
                        Text(item.title, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = item.color)
                        Text(item.content, fontSize = 12.sp, color = AppTheme.TextMain.copy(0.7f), maxLines = 1)
                    }
                }
            }
        }
    }
}

@Composable
fun QuickActionCard(label: String, icon: ImageVector, color: Color, onClick: () -> Unit) {
    Surface(onClick = onClick, shape = RoundedCornerShape(24.dp), color = Color.White, shadowElevation = 2.dp, modifier = Modifier.size(140.dp)) {
        Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally) {
            Box(modifier = Modifier.size(56.dp).background(color.copy(0.1f), CircleShape), contentAlignment = Alignment.Center) {
                Icon(icon, null, tint = color, modifier = Modifier.size(28.dp))
            }
            Spacer(modifier = Modifier.height(16.dp))
            Text(label, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = AppTheme.TextMain, textAlign = TextAlign.Center)
        }
    }
}

@Composable
fun DashboardRequestItem(req: StudentRequest) {
    Surface(modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp), shape = RoundedCornerShape(20.dp), color = Color.White, border = BorderStroke(1.dp, Color.LightGray.copy(0.2f))) {
        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(modifier = Modifier.size(40.dp).background(AppTheme.Primary.copy(0.1f), CircleShape), contentAlignment = Alignment.Center) {
                Icon(Icons.Default.Description, null, tint = AppTheme.Primary, modifier = Modifier.size(20.dp))
            }
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(req.office, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                Text(req.status, fontSize = 12.sp, color = if(req.status == "Pending") AppTheme.Warning else AppTheme.Tertiary)
            }
            Text(SimpleDateFormat("MMM dd", Locale.US).format(Date(req.timestamp)), fontSize = 12.sp, color = AppTheme.TextSub)
        }
    }
}

@Composable
fun EmptyActivityState() {
    Column(modifier = Modifier.fillMaxWidth().padding(vertical = 40.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Icon(Icons.Default.Refresh, null, modifier = Modifier.size(64.dp), tint = Color.LightGray.copy(0.5f))
        Spacer(modifier = Modifier.height(16.dp))
        Text("No recent activity yet.", color = AppTheme.TextSub)
    }
}

@Composable
fun CreateRequestScreen(onBack: () -> Unit, onSubmit: (String, String, String, String) -> Unit) {
    var desc by remember { mutableStateOf("") }
    var office by remember { mutableStateOf("Registrar") }
    var priority by remember { mutableStateOf("Normal") }
    var type by remember { mutableStateOf("Document Request") }

    val offices = listOf("Registrar", "Finance", "Dean", "Library", "Guidance")
    val priorities = listOf("Normal", "Urgent")
    val types = listOf("Document Request", "Inquiry", "Complaint", "Appointment")

    Scaffold(
        containerColor = AppTheme.Background,
        topBar = { CommonHeader("Submit New Request", onBack) }
    ) { padding ->
        Column(modifier = Modifier.padding(padding).padding(24.dp).verticalScroll(rememberScrollState())) {
            SectionTitle("Select Department")
            Spacer(modifier = Modifier.height(12.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(offices) { item ->
                    FilterChip(selected = office == item, onClick = { office = item }, label = { Text(item) })
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
            SectionTitle("Request Type")
            Spacer(modifier = Modifier.height(12.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(types) { item ->
                    FilterChip(selected = type == item, onClick = { type = item }, label = { Text(item) })
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
            SectionTitle("Priority")
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.padding(top = 12.dp)) {
                priorities.forEach { item ->
                    Surface(
                        onClick = { priority = item },
                        shape = RoundedCornerShape(12.dp),
                        color = if(priority == item) AppTheme.Primary else Color.White,
                        modifier = Modifier.weight(1f).height(48.dp),
                        border = BorderStroke(1.dp, if(priority == item) AppTheme.Primary else Color.LightGray)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(item, color = if(priority == item) Color.White else AppTheme.TextMain, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(32.dp))
            SectionTitle("Request Details")
            OutlinedTextField(
                value = desc, onValueChange = { desc = it },
                modifier = Modifier.fillMaxWidth().height(180.dp).padding(top = 12.dp),
                shape = RoundedCornerShape(20.dp),
                placeholder = { Text("Describe your requirements in detail...") },
                colors = OutlinedTextFieldDefaults.colors(
                    unfocusedBorderColor = Color.Transparent,
                    focusedBorderColor = AppTheme.Primary,
                    focusedContainerColor = Color.White,
                    unfocusedContainerColor = Color.White
                )
            )

            Spacer(modifier = Modifier.height(48.dp))
            Button(
                onClick = { if(desc.isNotBlank()) onSubmit(desc, office, priority, type) },
                modifier = Modifier.fillMaxWidth().height(64.dp),
                shape = RoundedCornerShape(20.dp),
                elevation = ButtonDefaults.buttonElevation(defaultElevation = 8.dp)
            ) {
                Icon(Icons.Default.Check, null)
                Spacer(Modifier.width(8.dp))
                Text("Confirm Submission", fontWeight = FontWeight.Bold, fontSize = 18.sp)
            }
            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}

@Composable
fun MyRequestsScreen(requests: List<StudentRequest>) {
    var search by remember { mutableStateOf("") }
    val filtered = requests.filter { it.description.contains(search, true) || it.office.contains(search, true) }

    Column(modifier = Modifier.fillMaxSize().padding(horizontal = 24.dp)) {
        Row(modifier = Modifier.fillMaxWidth().padding(vertical = 16.dp), verticalAlignment = Alignment.CenterVertically) {
            Text("My Timeline", fontSize = 24.sp, fontWeight = FontWeight.Black)
        }
        OutlinedTextField(
            value = search, onValueChange = { search = it },
            modifier = Modifier.fillMaxWidth().padding(vertical = 16.dp),
            placeholder = { Text("Search history...") },
            shape = RoundedCornerShape(50.dp),
            leadingIcon = { Icon(Icons.Default.Search, null) },
            colors = OutlinedTextFieldDefaults.colors(focusedContainerColor = Color.White, unfocusedContainerColor = Color.White, unfocusedBorderColor = Color.Transparent)
        )

        if (filtered.isEmpty()) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { Text("No requests found.", color = AppTheme.TextSub) }
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(16.dp), modifier = Modifier.fillMaxSize()) {
                items(filtered) { RequestDetailCard(it) }
            }
        }
    }
}

@Composable
fun RequestDetailCard(req: StudentRequest) {
    val context = LocalContext.current
    Surface(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(28.dp), color = Color.White, shadowElevation = 4.dp) {
        Column(modifier = Modifier.padding(24.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(modifier = Modifier.size(48.dp).background(AppTheme.Primary.copy(0.1f), CircleShape), contentAlignment = Alignment.Center) {
                    Icon(Icons.Default.Business, null, tint = AppTheme.Primary)
                }
                Spacer(modifier = Modifier.width(16.dp))
                Column {
                    Text(req.office, fontWeight = FontWeight.Black, fontSize = 18.sp)
                    Text(req.requestType, fontSize = 12.sp, color = AppTheme.TextSub)
                }
                Spacer(modifier = Modifier.weight(1f))
                StatusLabel(req.status)
            }

            Spacer(modifier = Modifier.height(20.dp))
            Text(req.description, color = AppTheme.TextMain, fontSize = 16.sp, lineHeight = 24.sp)

            Spacer(modifier = Modifier.height(24.dp))
            HorizontalDivider(color = Color.LightGray.copy(0.3f))
            Spacer(modifier = Modifier.height(16.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.AccessTime, null, modifier = Modifier.size(16.dp), tint = AppTheme.TextSub)
                Text(SimpleDateFormat("MMM dd, yyyy HH:mm", Locale.US).format(Date(req.timestamp)), fontSize = 12.sp, color = AppTheme.TextSub, modifier = Modifier.padding(start = 6.dp))
                if(req.priority == "Urgent") {
                    Spacer(modifier = Modifier.weight(1f))
                    Surface(color = AppTheme.Danger.copy(0.1f), shape = RoundedCornerShape(8.dp)) {
                        Text("URGENT", color = AppTheme.Danger, fontWeight = FontWeight.Bold, fontSize = 10.sp, modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp))
                    }
                }
            }

            if (req.hasAttachment && req.responseUri != null) {
                Spacer(modifier = Modifier.height(20.dp))
                Button(
                    onClick = { openFile(context, req.responseUri) },
                    modifier = Modifier.fillMaxWidth().height(56.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = AppTheme.Tertiary),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Icon(Icons.Default.Download, null)
                    Spacer(Modifier.width(8.dp))
                    Text("Download Attached Result")
                }
            }
        }
    }
}

@Composable
fun StatusLabel(status: String) {
    val color = when(status) {
        "Pending" -> AppTheme.Warning
        "Processed" -> AppTheme.Tertiary
        else -> AppTheme.TextSub
    }
    Surface(color = color.copy(0.12f), shape = RoundedCornerShape(12.dp)) {
        Row(modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(modifier = Modifier.size(6.dp).background(color, CircleShape))
            Spacer(modifier = Modifier.width(8.dp))
            Text(status, color = color, fontSize = 12.sp, fontWeight = FontWeight.Bold)
        }
    }
}

// --- ADMIN ---

@Composable
fun AdminDashboard(requests: List<StudentRequest>, onLogout: () -> Unit, onOfficeClick: (String) -> Unit, onArchivesClick: () -> Unit) {
    val offices = listOf("Registrar", "Finance", "Dean", "Library", "Guidance")

    Scaffold(
        containerColor = AppTheme.Background,
        topBar = {
            Row(modifier = Modifier.fillMaxWidth().padding(24.dp, 64.dp, 24.dp, 16.dp), verticalAlignment = Alignment.CenterVertically) {
                Text("Admin Hub", fontSize = 32.sp, fontWeight = FontWeight.Black, modifier = Modifier.weight(1f))
                IconButton(onClick = onLogout, modifier = Modifier.background(Color.White, CircleShape)) { Icon(Icons.AutoMirrored.Filled.ExitToApp, null, tint = AppTheme.Danger) }
            }
        }
    ) { padding ->
        Column(modifier = Modifier.padding(padding).padding(horizontal = 24.dp).verticalScroll(rememberScrollState())) {
            Spacer(modifier = Modifier.height(16.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                StatCard("Pending", requests.count { it.status == "Pending" }, AppTheme.Warning, Modifier.weight(1f))
                StatCard("Processed", requests.count { it.status == "Processed" }, AppTheme.Tertiary, Modifier.weight(1f))
            }

            Spacer(modifier = Modifier.height(40.dp))
            SectionTitle("Department Queues")
            Spacer(modifier = Modifier.height(16.dp))

            offices.forEach { office ->
                val count = requests.count { it.office == office && it.status == "Pending" }
                AdminOfficeRow(office, count) { onOfficeClick(office) }
            }

            Spacer(modifier = Modifier.height(24.dp))
            Surface(onClick = onArchivesClick, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(24.dp), color = AppTheme.TextMain) {
                Row(modifier = Modifier.padding(24.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Storage, null, tint = Color.White)
                    Spacer(modifier = Modifier.width(16.dp))
                    Text("View Full System Archives", color = Color.White, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.weight(1f))
                    Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, null, tint = Color.White.copy(0.5f))
                }
            }
            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}

@Composable
fun StatCard(label: String, value: Int, color: Color, modifier: Modifier) {
    Surface(modifier = modifier, shape = RoundedCornerShape(28.dp), color = Color.White, shadowElevation = 4.dp) {
        Column(modifier = Modifier.padding(24.dp)) {
            Text(value.toString(), fontSize = 36.sp, fontWeight = FontWeight.Black, color = color)
            Text(label, fontSize = 14.sp, color = AppTheme.TextSub)
        }
    }
}

@Composable
fun AdminOfficeRow(title: String, count: Int, onClick: () -> Unit) {
    Surface(onClick = onClick, modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp), shape = RoundedCornerShape(20.dp), color = Color.White) {
        Row(modifier = Modifier.padding(20.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(modifier = Modifier.size(44.dp).background(AppTheme.Primary.copy(0.1f), CircleShape), contentAlignment = Alignment.Center) {
                Icon(Icons.Default.Folder, null, tint = AppTheme.Primary)
            }
            Spacer(modifier = Modifier.width(16.dp))
            Text(title, fontWeight = FontWeight.Bold, fontSize = 18.sp, modifier = Modifier.weight(1f))
            if (count > 0) {
                Surface(color = AppTheme.Danger, shape = CircleShape) {
                    Text(count.toString(), modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp), color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }
            Spacer(modifier = Modifier.width(16.dp))
            Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, null, tint = Color.LightGray)
        }
    }
}

@Composable
fun AdminOfficeRequestsScreen(office: String, requests: List<StudentRequest>, onBack: () -> Unit, onUpdateStatus: (Int, String) -> Unit, onAttach: (Int, String) -> Unit) {
    val filtered = requests.filter { it.office == office }.sortedByDescending { it.timestamp }

    Scaffold(containerColor = AppTheme.Background, topBar = { CommonHeader(office, onBack) }) { padding ->
        if (filtered.isEmpty()) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { Text("Queue is empty", color = AppTheme.TextSub) }
        } else {
            LazyColumn(modifier = Modifier.padding(padding).padding(20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                items(filtered) { req ->
                    AdminActionCard(req, onUpdateStatus, onAttach)
                }
            }
        }
    }
}

@Composable
fun AdminActionCard(req: StudentRequest, onUpdateStatus: (Int, String) -> Unit, onAttach: (Int, String) -> Unit) {
    val context = LocalContext.current
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        uri?.let {
            try {
                context.contentResolver.takePersistableUriPermission(it, Intent.FLAG_GRANT_READ_URI_PERMISSION)
                onAttach(req.id, it.toString())
            } catch (e: Exception) {
                Toast.makeText(context, "Failed to persist permission: ${e.message}", Toast.LENGTH_SHORT).show()
                onAttach(req.id, it.toString())
            }
        }
    }

    Surface(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(28.dp), color = Color.White, shadowElevation = 2.dp) {
        Column(modifier = Modifier.padding(24.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(req.studentId.uppercase(), fontWeight = FontWeight.Black, color = AppTheme.Primary)
                Spacer(modifier = Modifier.weight(1f))
                if(req.priority == "Urgent") Text("URGENT", color = AppTheme.Danger, fontWeight = FontWeight.Bold, fontSize = 11.sp)
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text("Type: ${req.requestType}", fontSize = 12.sp, fontWeight = FontWeight.Medium, color = AppTheme.TextSub)
            Spacer(modifier = Modifier.height(16.dp))
            Text(req.description, fontSize = 15.sp, color = AppTheme.TextMain)

            Spacer(modifier = Modifier.height(24.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                if(req.status == "Pending") {
                    Button(onClick = { onUpdateStatus(req.id, "Processed") }, modifier = Modifier.weight(1f), shape = RoundedCornerShape(14.dp), colors = ButtonDefaults.buttonColors(containerColor = AppTheme.Tertiary)) {
                        Text("Approve")
                    }
                    OutlinedButton(onClick = { launcher.launch(arrayOf("image/*", "application/pdf")) }, modifier = Modifier.weight(1.2f), shape = RoundedCornerShape(14.dp)) {
                        Icon(Icons.Default.AttachFile, null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Attach & Sign")
                    }
                } else {
                    Surface(color = AppTheme.Tertiary.copy(0.1f), shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
                        Text("PROCESSED & COMPLETED", modifier = Modifier.padding(12.dp), textAlign = TextAlign.Center, fontWeight = FontWeight.Bold, color = AppTheme.Tertiary, fontSize = 12.sp)
                    }
                }
            }
        }
    }
}

@Composable
fun AdminArchivesScreen(requests: List<StudentRequest>, onBack: () -> Unit, onDelete: (Int) -> Unit) {
    var search by remember { mutableStateOf("") }
    val filtered = requests.filter { it.studentId.contains(search, true) || it.office.contains(search, true) }

    Scaffold(containerColor = AppTheme.Background, topBar = { CommonHeader("Full Archives", onBack) }) { padding ->
        Column(modifier = Modifier.padding(padding).padding(20.dp)) {
            OutlinedTextField(
                value = search, onValueChange = { search = it },
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text("Search by Student ID or Office") },
                shape = RoundedCornerShape(50.dp),
                leadingIcon = { Icon(Icons.Default.Search, null) },
                colors = OutlinedTextFieldDefaults.colors(focusedContainerColor = Color.White, unfocusedContainerColor = Color.White, unfocusedBorderColor = Color.Transparent)
            )
            Spacer(modifier = Modifier.height(24.dp))
            LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                items(filtered) { req ->
                    Surface(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(20.dp), color = Color.White) {
                        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(req.studentId.uppercase(), fontWeight = FontWeight.Bold)
                                Text("${req.office} • ${req.status}", fontSize = 12.sp, color = AppTheme.TextSub)
                            }
                            IconButton(onClick = { onDelete(req.id) }) { Icon(Icons.Default.Delete, null, tint = AppTheme.Danger) }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ProfileScreen(user: String, studentNum: String, onLogout: () -> Unit, onUpdateProfile: (String, String) -> Unit) {
    var isEditing by remember { mutableStateOf(false) }
    var editedNum by remember { mutableStateOf(studentNum) }

    Column(modifier = Modifier.fillMaxSize().padding(horizontal = 32.dp).verticalScroll(rememberScrollState()), horizontalAlignment = Alignment.CenterHorizontally) {
        Row(modifier = Modifier.fillMaxWidth().padding(top = 16.dp), verticalAlignment = Alignment.CenterVertically) {
            Text("My Profile", fontSize = 24.sp, fontWeight = FontWeight.Black, modifier = Modifier.weight(1f))
            Surface(onClick = onLogout, shape = CircleShape, color = Color.White, shadowElevation = 4.dp) {
                Icon(Icons.AutoMirrored.Filled.ExitToApp, null, modifier = Modifier.padding(12.dp), tint = AppTheme.Danger)
            }
        }

        Spacer(modifier = Modifier.height(32.dp))
        Box {
            AsyncImage(
                model = "https://ui-avatars.com/api/?name=$user&background=4F46E5&color=fff&size=256",
                contentDescription = null,
                modifier = Modifier.size(140.dp).clip(CircleShape).border(4.dp, Color.White, CircleShape),
                contentScale = ContentScale.Crop
            )
            Surface(modifier = Modifier.align(Alignment.BottomEnd), shape = CircleShape, color = AppTheme.Primary, shadowElevation = 4.dp) {
                Icon(Icons.Default.CameraAlt, null, tint = Color.White, modifier = Modifier.padding(10.dp).size(20.dp))
            }
        }

        Spacer(modifier = Modifier.height(40.dp))
        ProfileInfoRow("Full Registered Name", user)

        if (isEditing) {
            Column(modifier = Modifier.fillMaxWidth().padding(vertical = 14.dp)) {
                Text("Official Student ID", color = AppTheme.TextSub, fontSize = 13.sp)
                OutlinedTextField(value = editedNum, onValueChange = { editedNum = it }, modifier = Modifier.fillMaxWidth().padding(top = 8.dp), shape = RoundedCornerShape(12.dp), singleLine = true)
            }
        } else {
            ProfileInfoRow("Official Student ID", studentNum)
        }

        ProfileInfoRow("Account Status", "Verified Student")
        ProfileInfoRow("Department", "College of Engineering")

        Spacer(modifier = Modifier.height(48.dp))
        if (isEditing) {
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                Button(onClick = { onUpdateProfile(user, editedNum); isEditing = false }, modifier = Modifier.weight(1f).height(56.dp), shape = RoundedCornerShape(16.dp)) { Text("Save Changes") }
                OutlinedButton(onClick = { isEditing = false; editedNum = studentNum }, modifier = Modifier.weight(1f).height(56.dp), shape = RoundedCornerShape(16.dp)) { Text("Discard") }
            }
        } else {
            Button(onClick = { isEditing = true }, modifier = Modifier.fillMaxWidth().height(56.dp), shape = RoundedCornerShape(16.dp)) {
                Icon(Icons.Default.Edit, null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text("Update Information")
            }
        }
        Spacer(modifier = Modifier.height(32.dp))
    }
}

@Composable
fun NotificationsScreen() {
    Column(modifier = Modifier.fillMaxSize().padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Row(modifier = Modifier.fillMaxWidth().padding(vertical = 16.dp), verticalAlignment = Alignment.CenterVertically) {
            Text("Alerts", fontSize = 24.sp, fontWeight = FontWeight.Black)
        }
        Spacer(modifier = Modifier.weight(1f))
        Icon(Icons.Default.NotificationsNone, null, modifier = Modifier.size(80.dp), tint = Color.LightGray)
        Spacer(modifier = Modifier.height(16.dp))
        Text("You're all caught up!", fontWeight = FontWeight.Bold, fontSize = 18.sp)
        Text("No new system alerts at this time.", color = AppTheme.TextSub)
        Spacer(modifier = Modifier.weight(1.2f))
    }
}

@Composable
fun ProfileInfoRow(l: String, v: String) {
    Column(modifier = Modifier.fillMaxWidth().padding(vertical = 14.dp)) {
        Text(l, color = AppTheme.TextSub, fontSize = 13.sp)
        Text(v, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = AppTheme.TextMain)
        HorizontalDivider(modifier = Modifier.padding(top = 12.dp), color = Color.LightGray.copy(0.2f))
    }
}

// --- SHARED UI ---

@Composable
fun CommonHeader(title: String, onBack: () -> Unit) {
    Row(modifier = Modifier.fillMaxWidth().padding(vertical = 16.dp), verticalAlignment = Alignment.CenterVertically) {
        Surface(onClick = onBack, shape = CircleShape, color = Color.White, shadowElevation = 2.dp) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, null, modifier = Modifier.padding(10.dp), tint = AppTheme.TextMain)
        }
        Text(title, fontSize = 24.sp, fontWeight = FontWeight.Black, modifier = Modifier.padding(start = 20.dp))
    }
}

@Composable
fun SectionTitle(text: String) {
    Text(text, fontSize = 20.sp, fontWeight = FontWeight.Black, color = AppTheme.TextMain)
}

fun openFile(context: Context, uriString: String) {
    try {
        val uri = Uri.parse(uriString)

        // Use Android's MimeTypeMap for better detection if content resolver fails
        val contentResolver = context.contentResolver
        val mimeType = contentResolver.getType(uri)
            ?: MimeTypeMap.getSingleton().getMimeTypeFromExtension(
                MimeTypeMap.getFileExtensionFromUrl(uriString)
            ) ?: "*/*"

        val intent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(uri, mimeType)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }

        val chooser = Intent.createChooser(intent, "Open with")
        chooser.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        context.startActivity(chooser)
    } catch (e: Exception) {
        Toast.makeText(context, "Cannot open: ${e.localizedMessage}", Toast.LENGTH_LONG).show()
    }
}
