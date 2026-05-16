package com.example.studentrequesthub.ui

import androidx.compose.runtime.mutableStateListOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.studentrequesthub.data.AdminRequestRepository
import com.example.studentrequesthub.data.SessionManager
import com.example.studentrequesthub.models.RequestStatus
import com.example.studentrequesthub.models.StudentRequest
import com.example.studentrequesthub.models.UserRole
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class AdminRequestViewModel(
    private val adminRequestRepository: AdminRequestRepository,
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
                if (user != null && sessionManager.userRole.value == UserRole.ADMIN) {
                    observeAllRequests()
                } else {
                    stopObserving()
                }
            }
        }
    }

    private fun observeAllRequests() {
        requestsJob?.cancel()
        requestsJob = viewModelScope.launch {
            adminRequestRepository.getAllRequests().collectLatest { list ->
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

    fun updateRequestStatus(id: String, status: RequestStatus, remarks: String?) {
        viewModelScope.launch {
            adminRequestRepository.updateRequestStatus(id, status, remarks)
        }
    }

    fun attachResult(id: String, uri: String) {
        viewModelScope.launch {
            adminRequestRepository.attachResultToRequest(id, uri)
        }
    }

    fun deleteRequest(id: String) {
        viewModelScope.launch {
            adminRequestRepository.deleteRequest(id)
        }
    }

    override fun onCleared() {
        super.onCleared()
        requestsJob?.cancel()
    }
}
