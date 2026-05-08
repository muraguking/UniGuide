package com.jeff.eduguide.data.programme

import com.jeff.eduguide.models.Programme
import com.jeff.eduguide.utils.Result
import kotlinx.coroutines.flow.Flow

interface ProgrammeRepository {
    fun getAllProgrammes(): Flow<Result<List<Programme>>>
    fun getProgrammesByCategory(category: String): Flow<Result<List<Programme>>>
    fun searchProgrammes(query: String): Flow<Result<List<Programme>>>
    fun searchProgrammes(query: String, category: String): Flow<Result<List<Programme>>>
    suspend fun getProgrammeById(id: String): Result<Programme>
    fun getTrendingProgrammes(): Flow<Result<List<Programme>>>
    fun getProgrammesForUser(clusterWeights: Map<String, Double>): Flow<Result<List<Programme>>>
    suspend fun getProgrammeStats(): Result<Map<String, Any>>
    suspend fun getTotalCount(): Int
    suspend fun getInstitutionCount(): Int
    suspend fun syncIfNeeded(): Result<Int>
}
