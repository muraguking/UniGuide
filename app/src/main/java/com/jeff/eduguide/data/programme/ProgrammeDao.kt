package com.jeff.eduguide.data.programme

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface ProgrammeDao {

    @Upsert
    suspend fun upsertAll(programmes: List<ProgrammeEntity>)

    @Query("SELECT COUNT(*) FROM programmes")
    suspend fun count(): Int

    @Query("SELECT * FROM programmes ORDER BY cutoff2023 DESC")
    fun getAllProgrammes(): Flow<List<ProgrammeEntity>>

    @Query("""
        SELECT * FROM programmes 
        WHERE (:category = 'All' OR category = :category)
        AND (name LIKE '%' || :query || '%' 
             OR institution LIKE '%' || :query || '%'
             OR category LIKE '%' || :query || '%'
             OR searchKeywords LIKE '%' || :query || '%')
        ORDER BY cutoff2023 DESC
    """)
    fun searchAndFilter(query: String, category: String): Flow<List<ProgrammeEntity>>

    @Query("SELECT * FROM programmes WHERE category = :category ORDER BY cutoff2023 DESC")
    fun getByCategory(category: String): Flow<List<ProgrammeEntity>>

    @Query("""
        SELECT * FROM programmes 
        WHERE name LIKE '%' || :query || '%' 
           OR institution LIKE '%' || :query || '%'
           OR category LIKE '%' || :query || '%'
           OR searchKeywords LIKE '%' || :query || '%'
        ORDER BY cutoff2023 DESC
    """)
    fun search(query: String): Flow<List<ProgrammeEntity>>

    @Query("SELECT * FROM programmes WHERE trendDelta > 1.5 ORDER BY trendDelta DESC LIMIT 10")
    fun getTrendingProgrammes(): Flow<List<ProgrammeEntity>>

    @Query("SELECT * FROM programmes WHERE id = :id LIMIT 1")
    suspend fun getProgrammeById(id: String): ProgrammeEntity?

    @Query("SELECT * FROM programmes WHERE id = :id LIMIT 1")
    suspend fun getById(id: String): ProgrammeEntity?

    @Query("SELECT DISTINCT institution FROM programmes ORDER BY institution ASC")
    fun getAllInstitutions(): Flow<List<String>>

    @Query("SELECT COUNT(DISTINCT institution) FROM programmes")
    suspend fun getInstitutionCount(): Int

    @Query("SELECT * FROM programmes WHERE institution = :institution ORDER BY cutoff2023 DESC")
    fun getProgrammesByInstitution(institution: String): Flow<List<ProgrammeEntity>>

    @Query("""
        SELECT * FROM programmes 
        WHERE cutoff2023 BETWEEN :minScore AND :maxScore
        ORDER BY cutoff2023 DESC
    """)
    fun getProgrammesInScoreRange(minScore: Double, maxScore: Double): Flow<List<ProgrammeEntity>>

    @Query("SELECT * FROM programmes WHERE isGovernmentSponsored = 1 ORDER BY cutoff2023 DESC")
    fun getGovernmentSponsored(): Flow<List<ProgrammeEntity>>

    @Query("DELETE FROM programmes")
    suspend fun clearAll()
}
