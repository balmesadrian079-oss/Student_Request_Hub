package com.example.studentrequesthub.data

import com.example.studentrequesthub.models.User
import com.example.studentrequesthub.models.UserRole
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

class FirebaseAuthRepository(
    private val auth: FirebaseAuth,
    private val db: FirebaseFirestore
) : AuthRepository {

    override val currentUser: FirebaseUser?
        get() = auth.currentUser

    override val currentUserRole: Flow<UserRole?> = callbackFlow {
        var snapshotListener: ListenerRegistration? = null
        
        val authListener = FirebaseAuth.AuthStateListener { firebaseAuth ->
            val user = firebaseAuth.currentUser
            snapshotListener?.remove()
            
            if (user == null) {
                trySend(null)
            } else {
                snapshotListener = db.collection("users").document(user.uid)
                    .addSnapshotListener { snapshot, error ->
                        if (error != null) return@addSnapshotListener
                        val roleStr = snapshot?.getString("role")
                        trySend(UserRole.fromString(roleStr))
                    }
            }
        }
        
        auth.addAuthStateListener(authListener)
        awaitClose { 
            auth.removeAuthStateListener(authListener)
            snapshotListener?.remove()
        }
    }

    override fun getUserDetails(uid: String): Flow<User?> = callbackFlow {
        val listener = db.collection("users").document(uid)
            .addSnapshotListener { snapshot, error ->
                if (error != null) return@addSnapshotListener
                val user = snapshot?.toObject(User::class.java)?.copy(uid = snapshot.id)
                trySend(user)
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
        val userMap = mapOf(
            "email" to user.email,
            "name" to user.name,
            "studentId" to user.studentId,
            "role" to user.role.toString(),
            "department" to user.department,
            "status" to user.status,
            "photoUrl" to user.photoUrl
        )
        db.collection("users").document(uid).set(userMap).await()
        Result.success(result.user!!)
    } catch (e: Exception) {
        Result.failure(e)
    }

    override fun signOut() {
        auth.signOut()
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
}
