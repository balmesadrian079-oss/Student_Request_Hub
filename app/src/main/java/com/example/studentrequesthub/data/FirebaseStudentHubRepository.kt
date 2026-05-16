package com.example.studentrequesthub.data

import com.example.studentrequesthub.models.ChatMessage
import com.example.studentrequesthub.models.StudentRequest
import com.example.studentrequesthub.models.User
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

class FirebaseStudentHubRepository(
    private val auth: FirebaseAuth,
    private val db: FirebaseFirestore
) : StudentHubRepository {

    override val currentUser: FirebaseUser?
        get() = auth.currentUser

    override val currentUserRole: Flow<String?> = callbackFlow {
        val user = auth.currentUser
        if (user == null) {
            trySend(null)
            close()
            return@callbackFlow
        }
        val listener = db.collection("users").document(user.uid)
            .addSnapshotListener { snapshot, error ->
                if (error != null) return@addSnapshotListener
                trySend(snapshot?.getString("role"))
            }
        awaitClose { listener.remove() }
    }

    override suspend fun signIn(email: String, pass: String): Result<FirebaseUser> = try {
        val result = auth.signInWithEmailAndPassword(email, pass).await()
        Result.success(result.user!!)
    } catch (e: Exception) {
        Result.failure(e)
    }

    override suspend fun signUp(email: String, pass: String, user: User): Result<FirebaseUser> = try {
        val result = auth.createUserWithEmailAndPassword(email, pass).await()
        val uid = result.user!!.uid
        db.collection("users").document(uid).set(user.copy(uid = uid)).await()
        Result.success(result.user!!)
    } catch (e: Exception) {
        Result.failure(e)
    }

    override fun signOut() {
        auth.signOut()
    }

    override fun getRequests(role: String, email: String?): Flow<List<StudentRequest>> = callbackFlow {
        val query = if (role == "admin") {
            db.collection("requests")
        } else {
            db.collection("requests").whereEqualTo("studentId", email)
        }

        val listener = query.addSnapshotListener { snapshot, error ->
            if (error != null) return@addSnapshotListener
            val list = snapshot?.documents?.mapNotNull { doc ->
                doc.toObject(StudentRequest::class.java)?.copy(id = doc.id)
            } ?: emptyList()
            trySend(list)
        }
        awaitClose { listener.remove() }
    }

    override suspend fun submitRequest(request: StudentRequest): Result<Unit> = try {
        db.collection("requests").add(request).await()
        Result.success(Unit)
    } catch (e: Exception) {
        Result.failure(e)
    }

    override suspend fun updateRequestStatus(id: String, status: String, remarks: String?): Result<Unit> = try {
        db.collection("requests").document(id).update(mapOf("status" to status, "adminRemarks" to remarks)).await()
        Result.success(Unit)
    } catch (e: Exception) {
        Result.failure(e)
    }

    override suspend fun attachResultToRequest(id: String, uri: String): Result<Unit> = try {
        db.collection("requests").document(id).update(mapOf("status" to "Approved", "hasAttachment" to true, "responseUri" to uri)).await()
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

    override fun getChatMessages(chatId: String): Flow<List<ChatMessage>> = callbackFlow {
        val listener = db.collection("chats").document(chatId)
            .collection("messages").orderBy("timestamp", Query.Direction.ASCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) return@addSnapshotListener
                val list = snapshot?.documents?.mapNotNull { it.toObject(ChatMessage::class.java) } ?: emptyList()
                trySend(list)
            }
        awaitClose { listener.remove() }
    }

    override suspend fun sendMessage(chatId: String, message: ChatMessage): Result<Unit> = try {
        db.collection("chats").document(chatId).collection("messages").document(message.id).set(message).await()
        Result.success(Unit)
    } catch (e: Exception) {
        Result.failure(e)
    }

    override fun getStudentUsers(): Flow<List<User>> = callbackFlow {
        val listener = db.collection("users").whereEqualTo("role", "student")
            .addSnapshotListener { snapshot, error ->
                if (error != null) return@addSnapshotListener
                val list = snapshot?.documents?.mapNotNull { doc ->
                    doc.toObject(User::class.java)?.copy(uid = doc.id)
                } ?: emptyList()
                trySend(list)
            }
        awaitClose { listener.remove() }
    }

    override suspend fun updateProfile(uid: String, updates: User): Result<Unit> = try {
        db.collection("users").document(uid).set(updates).await()
        Result.success(Unit)
    } catch (e: Exception) {
        Result.failure(e)
    }
}
