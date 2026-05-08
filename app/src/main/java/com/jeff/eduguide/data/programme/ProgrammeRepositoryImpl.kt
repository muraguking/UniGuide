package com.jeff.eduguide.data.programme

import com.jeff.eduguide.models.Programme
import com.jeff.eduguide.models.TierType
import com.jeff.eduguide.utils.Result
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ProgrammeRepositoryImpl @Inject constructor(
    private val dao: ProgrammeDao,
    private val syncService: KuccpsDataSyncService
) : ProgrammeRepository {

    override fun getAllProgrammes(): Flow<Result<List<Programme>>> =
        dao.getAllProgrammes()
            .map { entities -> Result.Success(entities.map { it.toDomain() }) as Result<List<Programme>> }
            .catch { emit(Result.Error(it.message ?: "Failed to load programmes", it)) }

    override fun getProgrammesByCategory(category: String): Flow<Result<List<Programme>>> =
        (if (category == "All") dao.getAllProgrammes() else dao.getByCategory(category))
            .map { entities -> Result.Success(entities.map { it.toDomain() }) as Result<List<Programme>> }
            .catch { emit(Result.Error(it.message ?: "Failed to load programmes", it)) }

    override fun searchProgrammes(query: String): Flow<Result<List<Programme>>> =
        dao.search(query.trim())
            .map { entities -> Result.Success(entities.map { it.toDomain() }) as Result<List<Programme>> }
            .catch { emit(Result.Error(it.message ?: "Failed to search programmes", it)) }

    override fun searchProgrammes(query: String, category: String): Flow<Result<List<Programme>>> =
        dao.searchAndFilter(query.trim(), category)
            .map { entities -> Result.Success(entities.map { it.toDomain() }) as Result<List<Programme>> }
            .catch { emit(Result.Error(it.message ?: "Failed to search programmes", it)) }

    override suspend fun getProgrammeById(id: String): Result<Programme> = try {
        dao.getProgrammeById(id)?.let { Result.Success(it.toDomain()) }
            ?: Result.Error("Programme not found locally")
    } catch (e: Exception) {
        Result.Error(e.localizedMessage ?: "Unknown error", e)
    }

    override fun getTrendingProgrammes(): Flow<Result<List<Programme>>> =
        dao.getTrendingProgrammes()
            .map { entities -> Result.Success(entities.map { it.toDomain() }) as Result<List<Programme>> }
            .catch { emit(Result.Error(it.message ?: "Failed to load trending programmes", it)) }

    override fun getProgrammesForUser(clusterWeights: Map<String, Double>): Flow<Result<List<Programme>>> =
        dao.getAllProgrammes()
            .map { entities ->
                val matches = entities.map { it.toDomain() }.filter { programme ->
                    val userWeight = clusterWeights[programme.cluster] ?: 0.0
                    kotlin.math.abs(programme.cutoff2023 - userWeight) <= 3.0
                }
                Result.Success(matches) as Result<List<Programme>>
            }
            .catch { emit(Result.Error(it.message ?: "Failed to rank programmes", it)) }

    override suspend fun getProgrammeStats(): Result<Map<String, Any>> = try {
        Result.Success(
            mapOf(
                "totalProgrammes" to dao.count(),
                "totalInstitutions" to dao.getInstitutionCount()
            )
        )
    } catch (e: Exception) {
        Result.Error(e.localizedMessage ?: "Failed to fetch stats", e)
    }

    override suspend fun getTotalCount(): Int = dao.count()

    override suspend fun getInstitutionCount(): Int = dao.getInstitutionCount()

    override suspend fun syncIfNeeded(): Result<Int> =
        if (syncService.isSyncNeeded()) syncService.syncProgrammes() else Result.Success(dao.count())

    private fun ProgrammeEntity.toDomain() = Programme(
        id = id,
        name = name,
        institution = institution,
        institutionCode = institutionCode,
        cluster = cluster,
        cutoff2023 = cutoff2023,
        cutoff2022 = cutoff2022,
        cutoff2021 = cutoff2021,
        cutoff2020 = cutoff2020,
        cutoff2019 = cutoff2019,
        cutoff2018 = cutoff2018,
        cutoff2017 = cutoff2017,
        cutoff2016 = cutoff2016,
        cutoff2015 = cutoff2015,
        cutoff2014 = cutoff2014,
        cutoff2013 = cutoff2013,
        category = category,
        durationYears = durationYears,
        duration = if (durationYears > 0) "$durationYears Years" else "",
        isGovernmentSponsored = isGovernmentSponsored,
        location = location,
        tier = runCatching { TierType.valueOf(tier) }.getOrDefault(TierType.COMPETITIVE),
        requiredSubjects = listOf(subject1, subject2, subject3, subject4).filter { it.isNotBlank() && it != "-" },
        searchKeywords = searchKeywords.split(",").filter { it.isNotEmpty() },
        trendDirection = trendDirection,
        trendDelta = trendDelta
    )
}
