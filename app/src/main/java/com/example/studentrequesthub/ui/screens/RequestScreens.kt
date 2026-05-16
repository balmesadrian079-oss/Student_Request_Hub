package com.example.studentrequesthub.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.studentrequesthub.models.StudentRequest
import com.example.studentrequesthub.ui.theme.AppTheme
import com.example.studentrequesthub.ui.components.CommonHeader
import com.example.studentrequesthub.ui.components.openFile
import com.example.studentrequesthub.ui.components.getStatusColor
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateRequestScreen(onBack: () -> Unit, onSubmit: (String, String, String, String, String?) -> Unit) {
    var desc by remember { mutableStateOf("") }
    var office by remember { mutableStateOf("Registrar Office") }
    var priority by remember { mutableStateOf("Normal") }
    var type by remember { mutableStateOf("Document Request") }
    
    val offices = listOf("Registrar Office", "Accounting Office", "Dean's Office")
    val requestTypes = listOf("Document Request", "General Inquiry")

    Scaffold(topBar = { CommonHeader("New Request", onBack) }) { padding ->
        Column(modifier = Modifier.padding(padding).fillMaxSize().padding(24.dp).verticalScroll(rememberScrollState())) {
            Text("Request Information", fontWeight = FontWeight.Bold, fontSize = 20.sp, color = AppTheme.TextMain)
            Text("Your request will be sent to an administrator for processing.", color = AppTheme.TextSub, fontSize = 14.sp)
            
            Spacer(Modifier.height(24.dp))

            Text("Request Type", fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
            Row(Modifier.fillMaxWidth().padding(vertical = 8.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                requestTypes.forEach { t ->
                    FilterChip(
                        selected = type == t,
                        onClick = { type = t },
                        label = { Text(t) }
                    )
                }
            }

            Spacer(Modifier.height(16.dp))

            Text("Target Office", fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
            Row(Modifier.fillMaxWidth().padding(vertical = 8.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                offices.forEach { o ->
                    FilterChip(
                        selected = office == o,
                        onClick = { office = o },
                        label = { Text(o.replace(" Office", "")) }
                    )
                }
            }

            Spacer(Modifier.height(24.dp))

            OutlinedTextField(
                value = desc,
                onValueChange = { desc = it },
                modifier = Modifier.fillMaxWidth().height(150.dp),
                label = { Text("Details of your request") },
                placeholder = { Text("e.g., I am requesting a copy of my TOR for scholarship purposes...") },
                shape = RoundedCornerShape(16.dp)
            )
            
            Spacer(Modifier.height(24.dp))
            
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = AppTheme.Primary.copy(alpha = 0.1f),
                border = BorderStroke(1.dp, AppTheme.Primary.copy(alpha = 0.2f))
            ) {
                Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Info, null, tint = AppTheme.Primary)
                    Spacer(Modifier.width(12.dp))
                    Text(
                        "Once submitted, an administrator will review your request. If approved, they will upload the requested documents which you can then download from your 'My Requests' timeline.",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                        lineHeight = 18.sp
                    )
                }
            }
            
            Spacer(Modifier.height(32.dp))
            
            Button(
                onClick = { if(desc.isNotBlank()) onSubmit(desc, office, priority, type, null) },
                modifier = Modifier.fillMaxWidth().height(56.dp),
                shape = RoundedCornerShape(16.dp)
            ) {
                Text("Submit to Administrator", fontSize = 18.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
fun MyRequestsScreen(requests: List<StudentRequest>) {
    val context = LocalContext.current
    Scaffold(
        topBar = {
            Column(Modifier.padding(24.dp)) {
                Text("Timeline", fontSize = 32.sp, fontWeight = FontWeight.Black, color = AppTheme.TextMain)
                Text("History of your submissions", color = AppTheme.TextSub)
            }
        }
    ) { p ->
        if (requests.isEmpty()) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("No requests found", color = AppTheme.TextSub)
            }
        } else {
            LazyColumn(modifier = Modifier.padding(p).fillMaxSize().padding(horizontal = 24.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                items(requests) { req ->
                    Surface(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(24.dp), color = Color.White, shadowElevation = 4.dp) {
                        Column(Modifier.padding(24.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(req.status.name, fontSize = 12.sp, fontWeight = FontWeight.Black, color = getStatusColor(req.status))
                                Spacer(Modifier.weight(1f))
                                Text(SimpleDateFormat("MMM dd, yyyy", Locale.US).format(Date(req.timestamp)), fontSize = 12.sp, color = AppTheme.TextSub)
                            }
                            Spacer(Modifier.height(8.dp))
                            Text(req.office, fontWeight = FontWeight.ExtraBold, fontSize = 20.sp, color = AppTheme.TextMain)
                            Text(req.description, fontSize = 14.sp, color = AppTheme.TextSub, maxLines = 2, overflow = TextOverflow.Ellipsis)
                            
                            if (req.adminRemarks != null) {
                                Text("Remarks: ${req.adminRemarks}", color = AppTheme.Primary, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 8.dp))
                            }
                            
                            if (req.hasAttachment && req.responseUri != null) {
                                Spacer(Modifier.height(16.dp))
                                Button(
                                    onClick = { openFile(context, req.responseUri) },
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = ButtonDefaults.buttonColors(containerColor = AppTheme.Tertiary)
                                ) {
                                    Icon(Icons.Default.Download, null)
                                    Spacer(Modifier.width(8.dp))
                                    Text("Download Admin File")
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
