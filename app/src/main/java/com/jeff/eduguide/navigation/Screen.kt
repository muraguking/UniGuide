package com.jeff.eduguide.navigation

import android.net.Uri

sealed class Screen(val route: String) {
    // Auth Flow
    object Splash : Screen("splash")
    object DataSync : Screen("data_sync")
    object Onboarding : Screen("onboarding")
    object Login : Screen("login")
    object Register : Screen("register")
    object ForgotPassword : Screen("forgot_password")

    // Main Flow
    object Home : Screen("home")
    object Explore : Screen("explore?category={category}") {
        fun createRoute(category: String? = null): String =
            if (category.isNullOrBlank()) "explore" else "explore?category=$category"
    }
    object AiGuide : Screen("ai_guide?programmeName={programmeName}&institutionName={institutionName}&clusterGroup={clusterGroup}&minimumRequirements={minimumRequirements}") {
        fun createRoute(
            programmeName: String? = null,
            institutionName: String? = null,
            clusterGroup: String? = null,
            minimumRequirements: String? = null
        ): String {
            if (programmeName == null && institutionName == null && clusterGroup == null && minimumRequirements == null) return "ai_guide"
            return "ai_guide?programmeName=${Uri.encode(programmeName ?: "")}&institutionName=${Uri.encode(institutionName ?: "")}&clusterGroup=${Uri.encode(clusterGroup ?: "")}&minimumRequirements=${Uri.encode(minimumRequirements ?: "")}"
        }
    }
    object Consultation : Screen("consultation")
    object Profile : Screen("profile")

    // Secondary
    object Subscription : Screen("subscription")
    object ProgrammeDetail : Screen("programme_detail/{programmeId}") {
        fun createRoute(programmeId: String) = "programme_detail/$programmeId"
    }
    object InstitutionDetail : Screen("institution_detail/{institutionId}") {
        fun createRoute(institutionId: String) = "institution_detail/$institutionId"
    }
    object MyShortlist : Screen("shortlist")
    object Notifications : Screen("notifications")
    object Settings : Screen("settings")
    object Help : Screen("help")
    object About : Screen("about")
    object Terms : Screen("terms")
    object Privacy : Screen("privacy")
    object InternationalUniversities : Screen("international_universities")
    object ChangePassword : Screen("change_password")
    object ChangeEmail : Screen("change_email")
}
