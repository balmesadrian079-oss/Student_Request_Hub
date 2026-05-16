package com.example.studentrequesthub.models

data class StudentRequest(
    val id: String = "",
    val studentId: String = "",
    val studentNumber: String = "",
    val description: String = "",
    val status: RequestStatus = RequestStatus.PENDING,
    val office: String = "Main Office",
    val priority: String = "Normal",
    val requestType: String = "General",
    val hasAttachment: Boolean = false,
    val responseUri: String? = null,
    val timestamp: Long = System.currentTimeMillis(),
    val studentAttachmentUri: String? = null,
    val hasStudentAttachment: Boolean = false,
    val adminRemarks: String? = null
)
