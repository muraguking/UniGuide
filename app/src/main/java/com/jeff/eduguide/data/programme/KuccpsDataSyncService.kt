package com.jeff.eduguide.data.programme

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import com.google.firebase.ktx.Firebase
import com.google.firebase.storage.ktx.storage
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.jeff.eduguide.utils.Result
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import javax.inject.Inject

class KuccpsDataSyncService @Inject constructor(
    private val programmeDao: ProgrammeDao,
    private val dataStore: DataStore<Preferences>,
    private val gson: Gson
) {
    companion object {
        private val LAST_SYNC_KEY = longPreferencesKey("kuccps_last_sync")
        private val DATA_VERSION_KEY = stringPreferencesKey("kuccps_data_version")
        private const val SYNC_INTERVAL_MS = 7 * 24 * 60 * 60 * 1000L // 7 days
    }

    suspend fun isSyncNeeded(): Boolean {
        val count = programmeDao.count()
        if (count == 0) return true

        val lastSync = dataStore.data.first()[LAST_SYNC_KEY] ?: 0L
        val now = System.currentTimeMillis()
        return (now - lastSync) > SYNC_INTERVAL_MS
    }

    suspend fun syncDataIfEmpty(): Result<Int> {
        return if (programmeDao.count() == 0) syncProgrammes() else Result.Success(programmeDao.count())
    }

    suspend fun syncProgrammes(): Result<Int> = withContext(Dispatchers.IO) {
        try {
            val storageRef = Firebase.storage.getReferenceFromUrl(
                "gs://eduguide-254.firebasestorage.app/kuccps_master.json"
            )

            val bytes = storageRef.getBytes(10 * 1024 * 1024).await()
            val jsonString = String(bytes, Charsets.UTF_8)

            // The JSON has a wrapper object: { "meta": {...}, "programmes": [...] }
            // So we need to parse it as a map or specific wrapper object
            val wrapperType = object : TypeToken<Map<String, Any>>() {}.type
            val wrapper: Map<String, Any> = gson.fromJson(jsonString, wrapperType)
            
            val programmesJson = gson.toJson(wrapper["programmes"])
            val type = object : TypeToken<List<KuccpsProgrammeJson>>() {}.type
            val rawProgrammes: List<KuccpsProgrammeJson> = gson.fromJson(programmesJson, type)

            val entities = rawProgrammes.mapIndexed { index, raw ->
                val id = raw.progCode ?: generateId(raw, index)
                val cutoff23 = parseCutoff(raw.cutoff2023)
                val cutoff21 = parseCutoff(raw.cutoff2021)
                val delta = cutoff23 - cutoff21
                val trend = when {
                    delta > 0.5 -> "RISING"
                    delta < -0.5 -> "FALLING"
                    else -> "STABLE"
                }

                // Extract institution code from progCode (usually the part before the last 3 digits, or similar)
                val instCode = raw.progCode?.take(raw.progCode.length - 3) ?: ""

                // Try to guess category based on name
                val nameLower = raw.programmeName?.lowercase() ?: ""
                val category = when {
                    nameLower.contains("medicine") || nameLower.contains("nursing") || nameLower.contains("health") || nameLower.contains("clinical") || nameLower.contains("surgery") || nameLower.contains("pharmacy") -> "Medicine"
                    nameLower.contains("engineering") || nameLower.contains("technology") || nameLower.contains("computer") || nameLower.contains("software") || nameLower.contains("it") -> "Engineering"
                    nameLower.contains("law") || nameLower.contains("legal") -> "Law"
                    nameLower.contains("business") || nameLower.contains("commerce") || nameLower.contains("economics") || nameLower.contains("finance") || nameLower.contains("accounting") -> "Business"
                    nameLower.contains("education") || nameLower.contains("teaching") -> "Education"
                    nameLower.contains("agriculture") || nameLower.contains("food") || nameLower.contains("animal") -> "Agriculture"
                    nameLower.contains("science") || nameLower.contains("biology") || nameLower.contains("chemistry") || nameLower.contains("physics") || nameLower.contains("mathematics") -> "Sciences"
                    nameLower.contains("arts") || nameLower.contains("humanities") || nameLower.contains("social") -> "Arts & Humanities"
                    else -> "General"
                }

                val keywords = listOfNotNull(
                    raw.programmeName,
                    raw.institution,
                    category
                ).joinToString(",")

                ProgrammeEntity(
                    id = id,
                    name = raw.programmeName ?: "Unknown Programme",
                    institution = raw.institution ?: "Unknown Institution",
                    institutionCode = instCode,
                    cluster = "", // Not in this JSON dataset
                    category = category,
                    durationYears = 4, // Default
                    isGovernmentSponsored = true, // Default
                    location = "", // Not in this JSON dataset
                    subject1 = raw.subject1 ?: "",
                    subject2 = raw.subject2 ?: "",
                    subject3 = raw.subject3 ?: "",
                    subject4 = raw.subject4 ?: "",
                    cutoff2023 = cutoff23,
                    cutoff2022 = parseCutoff(raw.cutoff2022),
                    cutoff2021 = cutoff21,
                    cutoff2020 = parseCutoff(raw.cutoff2020),
                    cutoff2019 = parseCutoff(raw.cutoff2019),
                    cutoff2018 = parseCutoff(raw.cutoff2018),
                    cutoff2017 = parseCutoff(raw.cutoff2017),
                    cutoff2016 = parseCutoff(raw.cutoff2016),
                    cutoff2015 = parseCutoff(raw.cutoff2015),
                    cutoff2014 = parseCutoff(raw.cutoff2014),
                    cutoff2013 = parseCutoff(raw.cutoff2013),
                    trendDirection = trend,
                    trendDelta = delta,
                    tier = "COMPETITIVE",
                    searchKeywords = keywords
                )
            }

            entities.chunked(500).forEach { chunk ->
                programmeDao.upsertAll(chunk)
            }

            dataStore.edit { prefs ->
                prefs[LAST_SYNC_KEY] = System.currentTimeMillis()
                prefs[DATA_VERSION_KEY] = "2023"
            }

            Result.Success(entities.size)

        } catch (e: Exception) {
            Result.Error("Failed to sync KUCCPS data: ${e.message}", e)
        }
    }

    private fun parseCutoff(value: String?): Double {
        if (value.isNullOrBlank() || value == "-") return 0.0
        return value.toDoubleOrNull() ?: 0.0
    }

    private fun generateId(raw: KuccpsProgrammeJson, index: Int): String {
        val base = "${raw.institution}_${raw.programmeName}"
            .lowercase()
            .replace(Regex("[^a-z0-9]"), "_")
            .replace(Regex("_+"), "_")
            .trim('_')
        return if (base.length > 80) base.take(80) else base.ifEmpty { "programme_$index" }
    }
}
