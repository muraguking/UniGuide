package com.jeff.eduguide.navigation

import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.ui.Modifier
import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.jeff.eduguide.screens.*

@Composable
fun UniGuideNavGraph(
    navController: NavHostController,
    modifier: Modifier = Modifier
) {
    NavHost(
        navController = navController,
        startDestination = Screen.Splash.route,
        modifier = modifier,
        enterTransition = {
            slideInHorizontally(animationSpec = tween(300), initialOffsetX = { it }) + fadeIn(animationSpec = tween(300))
        },
        exitTransition = { slideOutHorizontally(animationSpec = tween(250), targetOffsetX = { -it }) + fadeOut(animationSpec = tween(200)) },
        popEnterTransition = { slideInHorizontally(animationSpec = tween(300), initialOffsetX = { -it }) + fadeIn(animationSpec = tween(300)) },
        popExitTransition = { slideOutHorizontally(animationSpec = tween(250), targetOffsetX = { it }) + fadeOut(animationSpec = tween(200)) }
    ) {
        // ── Auth Flow ──────────────────────────────────────────
        composable(Screen.Splash.route) {
            SplashScreen(
                onNavigateToLogin = {
                    navController.navigate(Screen.Login.route) {
                        popUpTo(Screen.Splash.route) { inclusive = true }
                    }
                },
                onNavigateToOnboarding = {
                    navController.navigate(Screen.Onboarding.route) {
                        popUpTo(Screen.Splash.route) { inclusive = true }
                    }
                },
                onNavigateToHome = {
                    navController.navigate(Screen.DataSync.route) {
                        popUpTo(Screen.Splash.route) { inclusive = true }
                    }
                }
            )
        }
        composable(Screen.DataSync.route) {
            DataSyncScreen(
                onSyncComplete = {
                    navController.navigate(Screen.Home.route) {
                        popUpTo(Screen.DataSync.route) { inclusive = true }
                    }
                }
            )
        }
        composable(Screen.Onboarding.route) {
            OnboardingScreen(
                onGetStarted = {
                    navController.navigate(Screen.DataSync.route) {
                        popUpTo(Screen.Onboarding.route) { inclusive = true }
                    }
                },
                onSkip = {
                    navController.navigate(Screen.DataSync.route) {
                        popUpTo(Screen.Onboarding.route) { inclusive = true }
                    }
                }
            )
        }
        composable(Screen.Login.route) {
            LoginScreen(
                onLoginSuccess = { onboardingComplete ->
                    val destination = if (onboardingComplete) Screen.DataSync.route else Screen.Onboarding.route
                    navController.navigate(destination) {
                        popUpTo(Screen.Login.route) { inclusive = true }
                    }
                },
                onNavigateToRegister = { navController.navigate(Screen.Register.route) },
                onForgotPassword = { navController.navigate(Screen.ForgotPassword.route) }
            )
        }
        composable(Screen.Register.route) {
            RegisterScreen(
                onRegisterSuccess = { onboardingComplete ->
                    val destination = if (onboardingComplete) Screen.DataSync.route else Screen.Onboarding.route
                    navController.navigate(destination) {
                        popUpTo(Screen.Register.route) { inclusive = true }
                    }
                },
                onNavigateToLogin = { navController.navigate(Screen.Login.route) },
                onBack = { navController.popBackStack() }
            )
        }
        composable(Screen.ForgotPassword.route) {
            ForgotPasswordScreen(onBack = { navController.popBackStack() })
        }

        // ── Main Flow ──────────────────────────────────────────
        composable(Screen.Home.route) {
            HomeScreen(
                onNotifications = { navController.navigate(Screen.Notifications.route) },
                onSearch = { navController.navigate(Screen.Explore.createRoute()) },
                onCategoryClick = { category ->
                    navController.navigate(Screen.Explore.createRoute(category.firestoreValue))
                },
                onInternationalUniversitiesClick = { navController.navigate(Screen.InternationalUniversities.route) },
                onInstitutionClick = { institutionId ->
                    navController.navigate(Screen.InstitutionDetail.createRoute(institutionId))
                },
                onProgrammeClick = { id -> navController.navigate(Screen.ProgrammeDetail.createRoute(id)) },
                onSeeAllProgrammes = { navController.navigate(Screen.Explore.createRoute()) },
                onSubscribe = { navController.navigate(Screen.Subscription.route) }
            )
        }
        composable(
            route = Screen.Explore.route,
            arguments = listOf(
                navArgument("category") {
                    type = NavType.StringType
                    nullable = true
                    defaultValue = null
                }
            )
        ) { backStackEntry ->
            val initialCategory = backStackEntry.arguments?.getString("category")
            ExploreScreen(
                initialCategory = initialCategory,
                onProgrammeClick = { id -> navController.navigate(Screen.ProgrammeDetail.createRoute(id)) },
                onBack = { navController.popBackStack() }
            )
        }
        composable(
            route = Screen.AiGuide.route,
            arguments = listOf(
                navArgument("programmeName") { type = NavType.StringType; nullable = true; defaultValue = null },
                navArgument("institutionName") { type = NavType.StringType; nullable = true; defaultValue = null },
                navArgument("clusterGroup") { type = NavType.StringType; nullable = true; defaultValue = null },
                navArgument("minimumRequirements") { type = NavType.StringType; nullable = true; defaultValue = null }
            )
        ) { backStackEntry ->
            ChatScreen(
                navController = navController,
                programmeName = backStackEntry.arguments?.getString("programmeName"),
                institutionName = backStackEntry.arguments?.getString("institutionName"),
                clusterGroup = backStackEntry.arguments?.getString("clusterGroup"),
                minimumRequirements = backStackEntry.arguments?.getString("minimumRequirements")
            )
        }
        composable(Screen.Consultation.route) {
            ConsultantsScreen()
        }
        composable(Screen.Profile.route) {
            ProfileScreen(
                onNavigateToSubscription = { navController.navigate(Screen.Subscription.route) },
                onNavigateToSettings = { navController.navigate(Screen.Settings.route) },
                onLogout = {
                    navController.navigate(Screen.Login.route) {
                        popUpTo(0) { inclusive = true }
                    }
                }
            )
        }

        // ── Secondary Screens ──────────────────────────────────
        composable(Screen.Subscription.route) {
            SubscriptionScreen(onBack = { navController.popBackStack() })
        }
        composable(
            route = Screen.ProgrammeDetail.route,
            arguments = listOf(navArgument("programmeId") { type = NavType.StringType })
        ) { backStackEntry ->
            val programmeId = backStackEntry.arguments?.getString("programmeId") ?: ""
            ProgrammeDetailScreen(
                programmeId = programmeId,
                onBack = { navController.popBackStack() },
                onOpenAiGuide = { programmeName, institutionName, clusterGroup, minimumRequirements ->
                    navController.navigate(
                        Screen.AiGuide.createRoute(
                            programmeName = programmeName,
                            institutionName = institutionName,
                            clusterGroup = clusterGroup,
                            minimumRequirements = minimumRequirements
                        )
                    )
                }
            )
        }
        composable(
            route = Screen.InstitutionDetail.route,
            arguments = listOf(navArgument("institutionId") { type = NavType.StringType })
        ) { backStackEntry ->
            val institutionId = backStackEntry.arguments?.getString("institutionId").orEmpty()
            InstitutionDetailScreen(
                institutionId = institutionId,
                onBack = { navController.popBackStack() },
                onProgrammeClick = { id -> navController.navigate(Screen.ProgrammeDetail.createRoute(id)) }
            )
        }
        composable(Screen.MyShortlist.route) {
            BookmarksScreen(
                onProgrammeClick = { id -> navController.navigate(Screen.ProgrammeDetail.createRoute(id)) }
            )
        }
        composable(Screen.Notifications.route) {
            NotificationsScreen(onBack = { navController.popBackStack() })
        }
        composable(Screen.Settings.route) {
            SettingsScreen(
                onBack = { navController.popBackStack() },
                onNavigateToChangePassword = { navController.navigate(Screen.ChangePassword.route) },
                onNavigateToChangeEmail = { navController.navigate(Screen.ChangeEmail.route) },
                onNavigateToAbout = { navController.navigate(Screen.About.route) },
                onNavigateToTerms = { navController.navigate(Screen.Terms.route) },
                onNavigateToPrivacy = { navController.navigate(Screen.Privacy.route) }
            )
        }
        composable(Screen.ChangePassword.route) {
            ChangePasswordScreen(onBack = { navController.popBackStack() })
        }
        composable(Screen.ChangeEmail.route) {
            ChangeEmailScreen(onBack = { navController.popBackStack() })
        }
        composable(Screen.Help.route) {
            HelpScreen(onBack = { navController.popBackStack() })
        }
        composable(Screen.InternationalUniversities.route) {
            InternationalUniversitiesScreen(onBack = { navController.popBackStack() })
        }
        composable(Screen.About.route) {
            AboutScreen(onBack = { navController.popBackStack() })
        }
        composable(Screen.Terms.route) {
            TermsOfServiceScreen(onBack = { navController.popBackStack() })
        }
        composable(Screen.Privacy.route) {
            PrivacyPolicyScreen(onBack = { navController.popBackStack() })
        }
    }
}
