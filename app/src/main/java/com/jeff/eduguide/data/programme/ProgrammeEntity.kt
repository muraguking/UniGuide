package com.jeff.eduguide.data.programme

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "programmes")
data class ProgrammeEntity(
    @PrimaryKey val id: String,
    val name: String,
    val institution: String,
    val institutionCode: String,
    val cluster: String,
    val category: String,
    val durationYears: Int,
    val isGovernmentSponsored: Boolean,
    val location: String,

    val subject1: String,
    val subject2: String,
    val subject3: String,
    val subject4: String,

    // Cut-off history
    val cutoff2023: Double,
    val cutoff2022: Double,
    val cutoff2021: Double,
    val cutoff2020: Double,
    val cutoff2019: Double,
    val cutoff2018: Double,
    val cutoff2017: Double,
    val cutoff2016: Double,
    val cutoff2015: Double,
    val cutoff2014: Double,
    val cutoff2013: Double,

    // Computed fields stored for fast querying
    val trendDirection: String,      // "RISING", "FALLING", "STABLE"
    val trendDelta: Double,          // cutoff2023 - cutoff2021
    val tier: String,                // "SAFE", "COMPETITIVE", "REACH"
    val searchKeywords: String
)
