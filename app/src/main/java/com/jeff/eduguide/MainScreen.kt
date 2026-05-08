package com.jeff.eduguide

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.jeff.eduguide.navigation.Screen
import com.jeff.eduguide.navigation.UniGuideBottomBar
import com.jeff.eduguide.navigation.UniGuideNavGraph
import androidx.compose.ui.tooling.preview.Preview
import com.jeff.eduguide.ui.theme.EduGuideTheme

@Composable
fun MainScreen() {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route
    val normalizedRoute = when {
        currentRoute == null -> null
        currentRoute.startsWith("explore") -> "explore"
        else -> currentRoute
    }

    // Screens that should show the bottom bar
    val bottomBarScreens = listOf(
        Screen.Home.route,
        "explore",
        Screen.AiGuide.route,
        Screen.Consultation.route,
        Screen.Profile.route
    )

    val showBottomBar = normalizedRoute in bottomBarScreens

    Scaffold(
        bottomBar = {
            AnimatedVisibility(
                visible = showBottomBar,
                enter = slideInVertically(initialOffsetY = { it }),
                exit = slideOutVertically(targetOffsetY = { it })
            ) {
                UniGuideBottomBar(
                    navController = navController
                )
            }
        }
    ) { innerPadding ->
        UniGuideNavGraph(
            navController = navController,
            modifier = Modifier.padding(innerPadding)
        )
    }
}

@Preview(showBackground = true)
@Composable
fun MainScreenPreview() {
    EduGuideTheme {
        MainScreen()
    }
}
