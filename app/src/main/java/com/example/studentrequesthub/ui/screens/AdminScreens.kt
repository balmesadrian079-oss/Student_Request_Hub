package com.example.studentrequesthub.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AttachFile
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.History
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.studentrequesthub.models.RequestStatus
import com.example.studentrequesthub.models.StudentRequest
import com.example.studentrequesthub.ui.theme.AppTheme
import com.example.studentrequesthub.ui.components.CommonHeader
import com.example.studentrequesthub.ui.components.getStatusColor

@Composable
fun AdminOfficeRequestsScreen(
    office: String,
    requests: List<StudentRequest>,
    onBack: () -> Unit,
    onUpdateStatus: (String, RequestStatus, String?) -> Unit,
    onAttach: (String, String) -> Unit
) {
    Scaffold(topBar = { CommonHeader(office, onBack) }) { p ->
        val pending = requests.filter { it.status == RequestStatus.PENDING }
        if (pending.isEmpty()) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("No pending tasks", color = AppTheme.TextSub)
            }
        } else {
            LazyColumn(
                Modifier
                    .padding(p)
                    .fillMaxSize()
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                items(pending, key = { it.id }) { req ->
                    var selectedUri by rememberSaveable(req.id) { mutableStateOf<String?>(null) }
                    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
                        uri?.let { selectedUri = it.toString() }
                    }
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(24.dp),
                        shadowElevation = 4.dp,
                        color = Color.White
                    ) {
                        Column(Modifier.padding(20.dp)) {
                            Text(req.studentId, fontWeight = FontWeight.Bold, color = AppTheme.Primary)
                            Spacer(Modifier.height(8.dp))
                            Text(req.description, color = AppTheme.TextMain)
                            Spacer(Modifier.height(16.dp))
                            
                            Surface(
                                onClick = { launcher.launch(arrayOf("*/*")) },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp),
                                color = Color(0xFFF1F5F9),
                                border = BorderStroke(1.dp, if(selectedUri == null) Color.LightGray else AppTheme.Tertiary)
                            ) {
                                Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        if(selectedUri == null) Icons.Default.AttachFile else Icons.Default.Check,
                                        null,
                                        tint = if(selectedUri == null) AppTheme.Primary else AppTheme.Tertiary
                                    )
                                    Spacer(Modifier.width(12.dp))
                                    Text(if(selectedUri == null) "Attach Result File" else "File Attached", fontSize = 14.sp)
                                }
                            }
                            
                            Spacer(Modifier.height(16.dp))
                            
                            Row {
                                Button(
                                    onClick = { 
                                        if (selectedUri != null) onAttach(req.id, selectedUri!!)
                                        else onUpdateStatus(req.id, RequestStatus.APPROVED, "OK") 
                                    }, 
                                    modifier = Modifier.weight(1f), 
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Text("Approve")
                                }
                                Spacer(Modifier.width(8.dp))
                                OutlinedButton(
                                    onClick = { onUpdateStatus(req.id, RequestStatus.REJECTED, "Denied") },
                                    modifier = Modifier.weight(1f),
                                    shape = RoundedCornerShape(12.dp),
                                    colors = ButtonDefaults.outlinedButtonColors(contentColor = AppTheme.Danger)
                                ) {
                                    Text("Reject")
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AdminArchivesScreen(
    requests: List<StudentRequest>,
    onBack: () -> Unit,
    onDelete: (String) -> Unit
) {
    Scaffold(topBar = { CommonHeader("Archives", onBack) }) { p ->
        if (requests.isEmpty()) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("Archive is empty", color = AppTheme.TextSub)
            }
        } else {
            LazyColumn(Modifier.padding(p).padding(20.dp)) {
                items(requests) { req ->
                    ListItem(
                        headlineContent = { Text(req.studentId, fontWeight = FontWeight.Bold) },
                        supportingContent = { 
                            Text(req.status.toString(), color = getStatusColor(req.status))
                        },
                        trailingContent = {
                            IconButton(onClick = { onDelete(req.id) }) {
                                Icon(Icons.Default.Delete, null, tint = AppTheme.Danger)
                            }
                        },
                        leadingContent = { Icon(Icons.Default.History, null) }
                    )
                }
            }
        }
    }
}
