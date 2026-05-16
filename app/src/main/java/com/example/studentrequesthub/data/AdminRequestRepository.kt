package com.example.studentrequesthub.data

import com.example.studentrequesthub.models.RequestStatus
import com.example.studentrequesthub.models.StudentRequest
import kotlinx.coroutines.flow.Flow

interface AdminRequestRepository {
    fun getAllRequests(): Flow<List<StudentRequest>>
    suspend fun updateRequestStatus(id: String, status: RequestStatus, remarks: String?): Result<Unit>
    suspend fun attachResultToRequest(id: String, uri: String): Result<Unit>
    suspend fun deleteRequest(id: String): Result<Unit>
}
