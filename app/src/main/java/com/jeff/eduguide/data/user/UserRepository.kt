package com.jeff.eduguide.data.user

import com.jeff.eduguide.models.Programme
import com.jeff.eduguide.models.SubscriptionTier
import com.jeff.eduguide.models.UserProfile
import com.jeff.eduguide.utils.Result
import kotlinx.coroutines.flow.Flow

interface UserRepository {
    suspend fun getUserProfile(uid: String): Result<UserProfile>
    suspend fun updateUserProfile(uid: String, updates: Map<String, Any>): Result<Unit>
    suspend fun toggleBookmark(uid: String, programmeId: String): Result<Boolean>
    fun getBookmarkedProgrammes(uid: String): Flow<Result<List<Programme>>>
    suspend fun deductConsultationCredit(uid: String): Result<Int>
    suspend fun getUserSubscriptionTier(uid: String): Result<SubscriptionTier>
    suspend fun completeOnboarding(uid: String): Result<Unit>
    suspend fun addToCourseList(uid: String, programme: Programme): Result<Unit>
    suspend fun removeFromCourseList(uid: String, programmeId: String): Result<Unit>
    suspend fun isInCourseList(uid: String, programmeId: String): Result<Boolean>
    fun observeCourseList(uid: String): Flow<Result<List<Programme>>>
    suspend fun saveSubjectsAndCompleteOnboarding(uid: String, subjects: Map<String, String>): Result<Unit>
}
