package com.jeff.eduguide.auth

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import com.jeff.eduguide.models.SubscriptionTier
import com.jeff.eduguide.models.UserProfile
import com.jeff.eduguide.utils.Result
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AuthRepositoryImpl @Inject constructor(
    private val auth: FirebaseAuth,
    private val firestore: FirebaseFirestore
) : AuthRepository {

    override val currentUser: FirebaseUser?
        get() = auth.currentUser

    override val isLoggedIn: Boolean
        get() = auth.currentUser != null

    override suspend fun signInWithEmail(email: String, password: String): Result<FirebaseUser> {
        return try {
            val result = auth.signInWithEmailAndPassword(email, password).await()
            result.user?.let {
                upsertBasicProfile(it)
                Result.Success(it)
            } ?: Result.Error("Sign in failed: User is null")
        } catch (e: Exception) {
            Result.Error(e.localizedMessage ?: "Unknown error occurred during sign in")
        }
    }

    override suspend fun registerWithEmail(
        email: String,
        password: String,
        name: String,
        phone: String,
        kcseYear: Int,
        meanGrade: String
    ): Result<FirebaseUser> {
        return try {
            val result = auth.createUserWithEmailAndPassword(email, password).await()
            val user = result.user ?: return Result.Error("Registration failed: User is null")
            
            val profile = UserProfile(
                uid = user.uid,
                name = name,
                email = email,
                phone = phone,
                kcseYear = kcseYear,
                meanGrade = meanGrade,
                subscriptionTier = SubscriptionTier.EXPLORER,
                consultationCredits = 0,
                createdAt = System.currentTimeMillis()
            )
            
            firestore.collection("users").document(user.uid).set(profile, SetOptions.merge()).await()
            upsertBasicProfile(user)
            
            Result.Success(user)
        } catch (e: Exception) {
            Result.Error(e.localizedMessage ?: "Unknown error occurred during registration")
        }
    }

    override suspend fun signInWithGoogle(idToken: String): Result<FirebaseUser> {
        return try {
            val credential = GoogleAuthProvider.getCredential(idToken, null)
            val result = auth.signInWithCredential(credential).await()
            val user = result.user ?: return Result.Error("Google sign in failed: User is null")
            
            upsertBasicProfile(user)
            
            Result.Success(user)
        } catch (e: Exception) {
            Result.Error(e.localizedMessage ?: "Unknown error occurred during Google sign in")
        }
    }

    override suspend fun isOnboardingComplete(uid: String): Boolean {
        return try {
            firestore.collection("users").document(uid).get().await()
                .getBoolean("onboardingComplete") == true
        } catch (_: Exception) {
            false
        }
    }

    override suspend fun sendPasswordResetEmail(email: String): Result<Unit> {
        return try {
            auth.sendPasswordResetEmail(email).await()
            Result.Success(Unit)
        } catch (e: Exception) {
            Result.Error(e.localizedMessage ?: "Unknown error occurred while sending reset email")
        }
    }

    override suspend fun signOut() {
        auth.signOut()
    }

    override fun getAuthStateFlow(): Flow<FirebaseUser?> = callbackFlow {
        val listener = FirebaseAuth.AuthStateListener {
            trySend(it.currentUser)
        }
        auth.addAuthStateListener(listener)
        awaitClose { auth.removeAuthStateListener(listener) }
    }

    private suspend fun upsertBasicProfile(user: FirebaseUser) {
        val userRef = firestore.collection("users").document(user.uid)
        val existing = userRef.get().await()
        val profile = mutableMapOf<String, Any?>(
            "uid" to user.uid,
            "email" to (user.email ?: ""),
            "displayName" to (user.displayName ?: existing.getString("displayName") ?: existing.getString("name") ?: ""),
            "photoUrl" to user.photoUrl?.toString(),
            "onboardingComplete" to (existing.getBoolean("onboardingComplete") ?: false),
            "tier" to (existing.getString("tier") ?: "free")
        )

        if (!existing.exists() || !existing.contains("createdAt")) {
            profile["createdAt"] = System.currentTimeMillis()
        }

        userRef.set(profile, SetOptions.merge()).await()
    }
}
