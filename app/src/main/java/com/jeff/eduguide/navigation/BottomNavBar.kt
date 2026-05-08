package com.jeff.eduguide.navigation

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import androidx.navigation.compose.currentBackStackEntryAsState
import com.jeff.eduguide.ui.theme.*

data class BottomNavItem(
    val label: String,
    val route: String,
    val icon: ImageVector,
    val selectedIcon: ImageVector = icon
)

val bottomNavItems = listOf(
    BottomNavItem("Home", Screen.Home.route, Icons.Outlined.Home, Icons.Filled.Home),
    BottomNavItem("Explore", "explore", Icons.Outlined.Search),
    BottomNavItem("Consult", Screen.Consultation.route, Icons.Outlined.Forum),
    BottomNavItem("Profile", Screen.Profile.route, Icons.Outlined.Person, Icons.Filled.Person)
)

val mainScreenRoutes = setOf(
    Screen.Home.route,
    "explore",
    Screen.AiGuide.route,
    Screen.Consultation.route,
    Screen.Profile.route
)

@Composable
fun UniGuideBottomBar(
    navController: NavHostController,
    modifier: Modifier = Modifier
) {
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route
    val normalizedRoute = when {
        currentRoute == null -> null
        currentRoute.startsWith("explore") -> "explore"
        else -> currentRoute
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(100.dp)
    ) {
        // Background bar - ensure it fills the height to meet the content above
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(),
            color = PureWhite,
            shadowElevation = 16.dp,
            tonalElevation = 0.dp
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .height(84.dp)
                    .align(Alignment.BottomCenter),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Left 2 items
                bottomNavItems.take(2).forEach { item ->
                    BottomNavItemView(
                        item = item,
                        isSelected = normalizedRoute == item.route,
                        onClick = {
                            if (normalizedRoute != item.route) {
                                val destination = if (item.route == "explore") Screen.Explore.createRoute() else item.route
                                navController.navigate(destination) {
                                    popUpTo(Screen.Home.route) { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            }
                        }
                    )
                }

                // Centre FAB placeholder space
                Spacer(modifier = Modifier.width(72.dp))

                // Right 2 items
                bottomNavItems.takeLast(2).forEach { item ->
                    BottomNavItemView(
                        item = item,
                        isSelected = normalizedRoute == item.route,
                        onClick = {
                            if (normalizedRoute != item.route) {
                                val destination = if (item.route == "explore") Screen.Explore.createRoute() else item.route
                                navController.navigate(destination) {
                                    popUpTo(Screen.Home.route) { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            }
                        }
                    )
                }
            }
        }

        // Centre AI Guide FAB
        val isAiSelected = currentRoute == Screen.AiGuide.route
        val fabScale by animateFloatAsState(
            targetValue = if (isAiSelected) 1.1f else 1f,
            animationSpec = spring(),
            label = "fabScale"
        )
        val fabBg by animateColorAsState(
            targetValue = if (isAiSelected) MidGreen else DeepGreen,
            label = "fabBg"
        )

        Box(
            modifier = Modifier
                .size(64.dp)
                .align(Alignment.TopCenter)
                .scale(fabScale)
                .shadow(12.dp, CircleShape)
                .clip(CircleShape)
                .background(fabBg)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null
                ) {
                    navController.navigate(Screen.AiGuide.route) {
                        popUpTo(Screen.Home.route) { saveState = true }
                        launchSingleTop = true
                        restoreState = true
                    }
                },
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(
                    imageVector = Icons.Outlined.AutoAwesome,
                    contentDescription = "AI Guide",
                    tint = PureWhite,
                    modifier = Modifier.size(26.dp)
                )
                Text(
                    text = "AI",
                    color = PureWhite,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = PlusJakartaSans
                )
            }
        }
    }
}

@Composable
private fun BottomNavItemView(
    item: BottomNavItem,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val scale by animateFloatAsState(
        targetValue = if (isSelected) 1.12f else 1f,
        animationSpec = spring(dampingRatio = 0.6f),
        label = "itemScale"
    )
    val tint by animateColorAsState(
        targetValue = if (isSelected) DeepGreen else MutedText,
        label = "itemTint"
    )

    Column(
        modifier = Modifier
            .width(64.dp)
            .scale(scale)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick
            ),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = if (isSelected) item.selectedIcon else item.icon,
            contentDescription = item.label,
            tint = tint,
            modifier = Modifier.size(26.dp)
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = item.label,
            color = tint,
            fontSize = 10.sp,
            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
            fontFamily = PlusJakartaSans
        )
        if (isSelected) {
            Spacer(modifier = Modifier.height(3.dp))
            Box(
                modifier = Modifier
                    .size(4.dp)
                    .clip(CircleShape)
                    .background(DeepGreen)
            )
        }
    }
}
