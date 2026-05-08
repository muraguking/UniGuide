package com.jeff.eduguide.auth

import com.google.firebase.auth.FirebaseUser
import com.jeff.eduguide.utils.Result
import kotlinx.coroutines.flow.Flow

interface AuthRepository {
    val currentUser: FirebaseUser?
    val isLoggedIn: Boolean
    suspend fun signInWithEmail(email: String, password: String): Result<FirebaseUser>
    suspend fun registerWithEmail(email: String, password: String, name: String, phone: String, kcseYear: Int, meanGrade: String): Result<FirebaseUser>
    suspend fun signInWithGoogle(idToken: String): Result<FirebaseUser>
    suspend fun isOnboardingComplete(uid: String): Boolean
    suspend fun sendPasswordResetEmail(email: String): Result<Unit>
    suspend fun signOut()
    fun getAuthStateFlow(): Flow<FirebaseUser?>
}
