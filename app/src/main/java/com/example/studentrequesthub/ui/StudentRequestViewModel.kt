package com.example.studentrequesthub.ui

import androidx.compose.runtime.mutableStateListOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.studentrequesthub.data.SessionManager
import com.example.studentrequesthub.data.StudentRequestRepository
import com.example.studentrequesthub.models.RequestStatus
import com.example.studentrequesthub.models.StudentRequest
import com.example.studentrequesthub.models.User
import com.example.studentrequesthub.models.UserRole
import com.google.firebase.auth.FirebaseUser
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class StudentRequestViewModel(
    private val studentRequestRepository: StudentRequestRepository,
    private val sessionManager: SessionManager
) : ViewModel() {

    val requests = mutableStateListOf<StudentRequest>()
    private var requestsJob: Job? = null

    init {
        observeSession()
    }

    private fun observeSession() {
        viewModelScope.launch {
            sessionManager.currentUser.collectLatest { user ->
                if (user != null && sessionManager.userRole.value == UserRole.STUDENT) {
                    observeRequests(user.email)
                } else {
                    stopObserving()
                }
            }
        }
    }

    private fun observeRequests(email: String?) {
        requestsJob?.cancel()
        requestsJob = viewModelScope.launch {
            studentRequestRepository.getStudentRequests(email).collectLatest { list ->
                requests.clear()
                requests.addAll(list)
            }
        }
    }

    private fun stopObserving() {
        requestsJob?.cancel()
        requestsJob = null
        requests.clear()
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
            studentRequestRepository.submitRequest(request)
        }
    }

    override fun onCleared() {
        super.onCleared()
        requestsJob?.cancel()
    }
}
