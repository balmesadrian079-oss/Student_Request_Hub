package com.example.studentrequesthub.data

import com.example.studentrequesthub.models.RequestStatus
import com.example.studentrequesthub.models.StudentRequest
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

class FirebaseRequestRepository(
    private val db: FirebaseFirestore
) : StudentRequestRepository, AdminRequestRepository {

    override fun getStudentRequests(email: String?): Flow<List<StudentRequest>> = callbackFlow {
        val listener = db.collection("requests")
            .whereEqualTo("studentId", email)
            .addSnapshotListener { snapshot, error ->
                if (error != null) return@addSnapshotListener
                val list = snapshot?.documents?.map { doc -> mapDocumentToRequest(doc) } ?: emptyList()
                trySend(list)
            }
        awaitClose { listener.remove() }
    }

    override fun getAllRequests(): Flow<List<StudentRequest>> = callbackFlow {
        val listener = db.collection("requests")
            .addSnapshotListener { snapshot, error ->
                if (error != null) return@addSnapshotListener
                val list = snapshot?.documents?.map { doc -> mapDocumentToRequest(doc) } ?: emptyList()
                trySend(list)
            }
        awaitClose { listener.remove() }
    }

    private fun mapDocumentToRequest(doc: com.google.firebase.firestore.DocumentSnapshot): StudentRequest {
        return StudentRequest(
            id = doc.id,
            studentId = doc.getString("studentId") ?: "",
            studentNumber = doc.getString("studentNumber") ?: "",
            description = doc.getString("description") ?: "",
            status = RequestStatus.fromString(doc.getString("status")),
            office = doc.getString("office") ?: "Main Office",
            priority = doc.getString("priority") ?: "Normal",
            requestType = doc.getString("requestType") ?: "General",
            hasAttachment = doc.getBoolean("hasAttachment") ?: false,
            responseUri = doc.getString("responseUri"),
            timestamp = doc.getLong("timestamp") ?: System.currentTimeMillis(),
            studentAttachmentUri = doc.getString("studentAttachmentUri"),
            hasStudentAttachment = doc.getBoolean("hasStudentAttachment") ?: false,
            adminRemarks = doc.getString("adminRemarks")
        )
    }

    override suspend fun submitRequest(request: StudentRequest): Result<Unit> = try {
        val map = mapOf(
            "studentId" to request.studentId,
            "studentNumber" to request.studentNumber,
            "description" to request.description,
            "status" to request.status.toString().lowercase(),
            "office" to request.office,
            "priority" to request.priority,
            "requestType" to request.requestType,
            "timestamp" to request.timestamp,
            "hasAttachment" to request.hasAttachment,
            "hasStudentAttachment" to request.hasStudentAttachment
        )
        db.collection("requests").add(map).await()
        Result.success(Unit)
    } catch (e: Exception) {
        Result.failure(e)
    }

    override suspend fun updateRequestStatus(id: String, status: RequestStatus, remarks: String?): Result<Unit> = try {
        db.collection("requests").document(id).update(
            mapOf(
                "status" to status.toString().lowercase(),
                "adminRemarks" to remarks
            )
        ).await()
        Result.success(Unit)
    } catch (e: Exception) {
        Result.failure(e)
    }

    override suspend fun attachResultToRequest(id: String, uri: String): Result<Unit> = try {
        db.collection("requests").document(id).update(
            mapOf(
                "status" to RequestStatus.APPROVED.toString().lowercase(),
                "hasAttachment" to true,
                "responseUri" to uri
            )
        ).await()
        Result.success(Unit)
    } catch (e: Exception) {
        Result.failure(e)
    }

    override suspend fun deleteRequest(id: String): Result<Unit> = try {
        db.collection("requests").document(id).delete().await()
        Result.success(Unit)
    } catch (e: Exception) {
        Result.failure(e)
    }
}
