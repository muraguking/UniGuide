package com.jeff.eduguide.models

enum class CourseCategory(val displayName: String, val firestoreValue: String, val legacyFilterValue: String) {
    MEDICINE_HEALTH("Medicine & Health", "medicine_health", "Medicine"),
    ENGINEERING_TECH("Engineering & Tech", "engineering_tech", "Engineering"),
    BUSINESS_ECONOMICS("Business & Economics", "business_economics", "Business"),
    LAW_SOCIAL("Law & Social Sciences", "law_social", "Law"),
    EDUCATION("Education", "education", "Education"),
    AGRICULTURE_ENV("Agriculture & Environment", "agriculture_env", "Agriculture");

    companion object {
        fun fromFirestoreValue(value: String?): CourseCategory? =
            entries.firstOrNull { it.firestoreValue.equals(value, ignoreCase = true) }
    }
}
