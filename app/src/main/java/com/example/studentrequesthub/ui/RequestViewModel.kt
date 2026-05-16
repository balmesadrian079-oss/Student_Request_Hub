package com.example.studentrequesthub.ui

import androidx.compose.runtime.mutableStateListOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.studentrequesthub.data.RequestRepository
import com.example.studentrequesthub.models.RequestStatus
import com.example.studentrequesthub.models.StudentRequest
import com.example.studentrequesthub.models.User
import com.google.firebase.auth.FirebaseUser
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class RequestViewModel(
    private val requestRepository: RequestRepository
) : ViewModel() {

    val requests = mutableStateListOf<StudentRequest>()
    private var requestsJob: Job? = null

    fun observeRequests(role: String?, email: String?) {
        requestsJob?.cancel()
        requestsJob = viewModelScope.launch {
            requestRepository.getRequests(role ?: "student", email).collectLatest { list ->
                requests.clear()
                requests.addAll(list)
            }
        }
    }

    fun submitRequest(
        currentUser: FirebaseUser?,
        userDetails: User?,
        desc: String,
        office: String,
        priority: String,
        type: String
    ) {
        viewModelScope.launch {
            val request = StudentRequest(
                studentId = currentUser?.email ?: "",
                studentNumber = userDetails?.studentId ?: "",
                description = desc,
                office = office,
                priority = priority,
                requestType = type,
                status = RequestStatus.PENDING,
                timestamp = System.currentTimeMillis()
            )
            requestRepository.submitRequest(request)
        }
    }

    fun updateRequestStatus(id: String, status: RequestStatus, remarks: String?) {
        viewModelScope.launch {
            requestRepository.updateRequestStatus(id, status, remarks)
        }
    }

    fun attachResult(id: String, uri: String) {
        viewModelScope.launch {
            requestRepository.attachResultToRequest(id, uri)
        }
    }

    fun deleteRequest(id: String) {
        viewModelScope.launch {
            requestRepository.deleteRequest(id)
        }
    }

    override fun onCleared() {
        super.onCleared()
        requestsJob?.cancel()
    }
}
