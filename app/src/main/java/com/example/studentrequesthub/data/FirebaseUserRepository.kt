package com.example.studentrequesthub.data

import com.example.studentrequesthub.models.User
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

class FirebaseUserRepository(
    private val db: FirebaseFirestore
) : UserRepository {

    override fun getUserDetails(uid: String): Flow<User?> = callbackFlow {
        val listener = db.collection("users").document(uid)
            .addSnapshotListener { snapshot, error ->
                if (error != null) return@addSnapshotListener
                val user = snapshot?.toObject(User::class.java)?.copy(uid = snapshot.id)
                trySend(user)
            }
        awaitClose { listener.remove() }
    }

    override suspend fun updateProfile(uid: String, updates: User): Result<Unit> = try {
        val userMap = mapOf(
            "email" to updates.email,
            "name" to updates.name,
            "studentId" to updates.studentId,
            "role" to updates.role.toString(),
            "department" to updates.department,
            "status" to updates.status,
            "photoUrl" to updates.photoUrl
        )
        db.collection("users").document(uid).set(userMap).await()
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
}
