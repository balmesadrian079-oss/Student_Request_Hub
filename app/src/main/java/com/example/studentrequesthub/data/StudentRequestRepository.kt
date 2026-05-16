package com.example.studentrequesthub.data

import com.example.studentrequesthub.models.StudentRequest
import kotlinx.coroutines.flow.Flow

interface StudentRequestRepository {
    fun getStudentRequests(email: String?): Flow<List<StudentRequest>>
    suspend fun submitRequest(request: StudentRequest): Result<Unit>
}
