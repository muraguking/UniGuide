package com.jeff.eduguide.models

data class Programme(
    val id: String = "",
    val name: String = "",
    val institution: String = "",
    val institutionCode: String = "",
    val cluster: String = "",
    val cutoff2023: Double = 0.0,
    val cutoff2022: Double = 0.0,
    val cutoff2021: Double = 0.0,
    val cutoff2020: Double = 0.0,
    val cutoff2019: Double = 0.0,
    val cutoff2018: Double = 0.0,
    val cutoff2017: Double = 0.0,
    val cutoff2016: Double = 0.0,
    val cutoff2015: Double = 0.0,
    val cutoff2014: Double = 0.0,
    val cutoff2013: Double = 0.0,
    val category: String = "",
    val duration: String = "",
    val durationYears: Int = 0,
    val isGovernmentSponsored: Boolean = true,
    val location: String = "",
    val tier: TierType = TierType.COMPETITIVE,
    val trendDirection: String = "STABLE",
    val trendDelta: Double = 0.0,
    val description: String = "",
    val careerPaths: List<String> = emptyList(),
    val requiredSubjects: List<String> = emptyList(),
    val searchKeywords: List<String> = emptyList()
    ,
    val competitivenessScore: Double = 0.0,
    val competitivenessTier: String = "Less Competitive",
    val institutionId: String = "",
    val minimumRequirements: String = "",
    val minimumClusterPoints: Double = 0.0
) {
    val cutoffHistory: List<Pair<Int, Double>> get() = listOf(
        2013 to cutoff2013,
        2014 to cutoff2014,
        2015 to cutoff2015,
        2016 to cutoff2016,
        2017 to cutoff2017,
        2018 to cutoff2018,
        2019 to cutoff2019,
        2020 to cutoff2020,
        2021 to cutoff2021,
        2022 to cutoff2022,
        2023 to cutoff2023
    ).filter { it.second > 0.0 }

    val latestCutoff: Double get() = cutoff2023.takeIf { it > 0.0 } ?: cutoff2022
    val trendSymbol: String get() = when (trendDirection) {
        "RISING" -> "↑"
        "FALLING" -> "↓"
        else -> "→"
    }
}

data class Institution(
    val id: String,
    val name: String,
    val shortName: String,
    val type: String,
    val location: String,
    val programmeCount: Int
)

data class Consultant(
    val id: String,
    val name: String,
    val role: String,
    val specialties: List<String>,
    val rating: Float,
    val reviewCount: Int,
    val availability: String,
    val priceInCredits: Int,
    val initials: String
)

data class ConsultationSession(
    val id: String,
    val consultant: Consultant,
    val dateTime: String,
    val status: SessionStatus,
    val type: String
)

data class ChatMessage(
    val id: String,
    val content: String,
    val isAi: Boolean,
    val timestamp: Long
)

data class UserProfile(
    val uid: String = "",
    val name: String = "",
    val email: String = "",
    val phone: String = "",
    val kcseYear: Int = 0,
    val meanGrade: String = "",
    val subscriptionTier: SubscriptionTier = SubscriptionTier.EXPLORER,
    val consultationCredits: Int = 0,
    val createdAt: Long = System.currentTimeMillis(),
    val subscriptionStartDate: Long? = null,
    val subscriptionPlan: String? = null,
    val bookmarkedProgrammeIds: List<String> = emptyList(),
    val onboardingComplete: Boolean = false,
    val darkMode: Boolean = false,
    val photoUrl: String? = null,
    val tier: String = "EXPLORER",
    val displayName: String? = null
)


data class Notification(
    val id: String,
    val title: String,
    val body: String,
    val timestamp: String,
    val isRead: Boolean,
    val colorHex: Long
)

enum class TierType { SAFE, COMPETITIVE, REACH }
enum class SessionStatus { UPCOMING, COMPLETED, CANCELLED }
enum class SubscriptionTier { EXPLORER, SCHOLAR, ELITE }
enum class Category {
    ALL, MEDICINE, ENGINEERING, LAW, BUSINESS, EDUCATION, AGRICULTURE, SCIENCES
}
