package com.example.studentrequesthub.data

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

interface AppContainer {
    val identityRepository: IdentityRepository
    val userRepository: UserRepository
    val studentRequestRepository: StudentRequestRepository
    val adminRequestRepository: AdminRequestRepository
    val chatRepository: ChatRepository
    val sessionManager: SessionManager
}

class DefaultAppContainer : AppContainer {
    private val db: FirebaseFirestore by lazy { FirebaseFirestore.getInstance() }
    private val auth: FirebaseAuth by lazy { FirebaseAuth.getInstance() }

    override val sessionManager: SessionManager by lazy {
        DefaultSessionManager()
    }

    override val identityRepository: IdentityRepository by lazy {
        FirebaseIdentityRepository(auth, db)
    }

    override val userRepository: UserRepository by lazy {
        FirebaseUserRepository(db)
    }

    override val studentRequestRepository: StudentRequestRepository by lazy {
        FirebaseRequestRepository(db)
    }

    override val adminRequestRepository: AdminRequestRepository by lazy {
        FirebaseRequestRepository(db)
    }

    override val chatRepository: ChatRepository by lazy {
        FirebaseChatRepository(db)
    }
}
