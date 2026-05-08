package com.jeff.eduguide.data.user

import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import com.jeff.eduguide.models.Programme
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
class UserRepositoryImpl @Inject constructor(
    private val firestore: FirebaseFirestore
) : UserRepository {

    override suspend fun getUserProfile(uid: String): Result<UserProfile> {
        return try {
            val doc = firestore.collection("users").document(uid).get().await()
            val profile = doc.toObject(UserProfile::class.java)
            if (profile != null) {
                Result.Success(profile)
            } else {
                Result.Error("User profile not found")
            }
        } catch (e: Exception) {
            Result.Error(e.localizedMessage ?: "Failed to fetch user profile")
        }
    }

    override suspend fun updateUserProfile(uid: String, updates: Map<String, Any>): Result<Unit> {
        return try {
            firestore.collection("users").document(uid).update(updates).await()
            Result.Success(Unit)
        } catch (e: Exception) {
            Result.Error(e.localizedMessage ?: "Failed to update profile")
        }
    }

    override suspend fun toggleBookmark(uid: String, programmeId: String): Result<Boolean> {
        return try {
            val userRef = firestore.collection("users").document(uid)
            val bookmarkRef = userRef.collection("bookmarks").document(programmeId)
            
            val doc = bookmarkRef.get().await()
            if (doc.exists()) {
                bookmarkRef.delete().await()
                Result.Success(false)
            } else {
                val progDoc = firestore.collection("programmes").document(programmeId).get().await()
                val progData = progDoc.data ?: return Result.Error("Programme not found")
                val bookmarkData = mapOf(
                    "programmeId" to programmeId,
                    "programmeName" to (progData["name"] as? String ?: ""),
                    "institutionName" to (progData["institution"] as? String ?: ""),
                    "cutoffPoints" to ((progData["cutoff2023"] as? Number)?.toDouble() ?: 0.0),
                    "savedAt" to FieldValue.serverTimestamp()
                )
                bookmarkRef.set(bookmarkData).await()
                Result.Success(true)
            }
        } catch (e: Exception) {
            Result.Error(e.localizedMessage ?: "Failed to toggle bookmark")
        }
    }

    override fun getBookmarkedProgrammes(uid: String): Flow<Result<List<Programme>>> = callbackFlow {
        trySend(Result.Loading)
        val listener = firestore.collection("users").document(uid)
            .collection("bookmarks")
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    trySend(Result.Error(error.localizedMessage ?: "Failed to listen to bookmarks"))
                    return@addSnapshotListener
                }

                val programmes = snapshot?.documents?.map { doc ->
                    Programme(
                        id = doc.getString("programmeId") ?: doc.id,
                        name = doc.getString("programmeName") ?: "",
                        institution = doc.getString("institutionName") ?: "",
                        cutoff2023 = doc.getDouble("cutoffPoints") ?: 0.0
                    )
                } ?: emptyList()
                trySend(Result.Success(programmes))
            }
        awaitClose { listener.remove() }
    }

    override suspend fun deductConsultationCredit(uid: String): Result<Int> {
        return try {
            val userRef = firestore.collection("users").document(uid)
            val profile = userRef.get().await().toObject(UserProfile::class.java) ?: return Result.Error("User not found")
            
            if (profile.consultationCredits > 0) {
                userRef.update("consultationCredits", FieldValue.increment(-1)).await()
                Result.Success(profile.consultationCredits - 1)
            } else {
                Result.Error("No credits left")
            }
        } catch (e: Exception) {
            Result.Error(e.localizedMessage ?: "Failed to deduct credit")
        }
    }

    override suspend fun getUserSubscriptionTier(uid: String): Result<SubscriptionTier> {
        return try {
            val profile = firestore.collection("users").document(uid).get().await().toObject(UserProfile::class.java)
            Result.Success(profile?.subscriptionTier ?: SubscriptionTier.EXPLORER)
        } catch (e: Exception) {
            Result.Error(e.localizedMessage ?: "Failed to fetch tier")
        }
    }

    override suspend fun completeOnboarding(uid: String): Result<Unit> {
        return try {
            firestore.collection("users").document(uid).update("onboardingComplete", true).await()
            Result.Success(Unit)
        } catch (e: Exception) {
            Result.Error(e.localizedMessage ?: "Failed to complete onboarding")
        }
    }

    override suspend fun addToCourseList(uid: String, programme: Programme): Result<Unit> {
        return try {
            firestore.collection("users").document(uid)
                .collection("courseList").document(programme.id)
                .set(
                    mapOf(
                        "programmeId" to programme.id,
                        "programmeName" to programme.name,
                        "institutionName" to programme.institution,
                        "cutoffPoints" to programme.cutoff2023,
                        "clusterGroup" to programme.cluster,
                        "addedAt" to FieldValue.serverTimestamp(),
                        "notes" to ""
                    )
                ).await()
            Result.Success(Unit)
        } catch (e: Exception) {
            Result.Error(e.localizedMessage ?: "Failed to add to course list")
        }
    }

    override suspend fun removeFromCourseList(uid: String, programmeId: String): Result<Unit> {
        return try {
            firestore.collection("users").document(uid)
                .collection("courseList").document(programmeId)
                .delete().await()
            Result.Success(Unit)
        } catch (e: Exception) {
            Result.Error(e.localizedMessage ?: "Failed to remove from course list")
        }
    }

    override suspend fun isInCourseList(uid: String, programmeId: String): Result<Boolean> {
        return try {
            val exists = firestore.collection("users").document(uid)
                .collection("courseList").document(programmeId)
                .get().await().exists()
            Result.Success(exists)
        } catch (e: Exception) {
            Result.Error(e.localizedMessage ?: "Failed to check course list")
        }
    }

    override fun observeCourseList(uid: String): Flow<Result<List<Programme>>> = callbackFlow {
        trySend(Result.Loading)
        val listener = firestore.collection("users").document(uid)
            .collection("courseList")
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    trySend(Result.Error(error.localizedMessage ?: "Failed to observe course list"))
                    return@addSnapshotListener
                }
                val programmes = snapshot?.documents?.map { doc ->
                    Programme(
                        id = doc.getString("programmeId") ?: doc.id,
                        name = doc.getString("programmeName") ?: "",
                        institution = doc.getString("institutionName") ?: "",
                        cutoff2023 = doc.getDouble("cutoffPoints") ?: 0.0,
                        cluster = doc.getString("clusterGroup") ?: ""
                    )
                } ?: emptyList()
                trySend(Result.Success(programmes))
            }
        awaitClose { listener.remove() }
    }

    override suspend fun saveSubjectsAndCompleteOnboarding(uid: String, subjects: Map<String, String>): Result<Unit> {
        return try {
            val userRef = firestore.collection("users").document(uid)
            firestore.runBatch { batch ->
                subjects.forEach { (subject, grade) ->
                    batch.set(
                        userRef.collection("subjects").document(subject.lowercase().replace(" ", "_")),
                        mapOf("subject" to subject, "grade" to grade)
                    )
                }
                batch.set(userRef, mapOf("onboardingComplete" to true), SetOptions.merge())
            }.await()
            Result.Success(Unit)
        } catch (e: Exception) {
            Result.Error(e.localizedMessage ?: "Failed to save KCSE profile")
        }
    }
}
