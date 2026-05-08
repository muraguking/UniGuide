package com.jeff.eduguide.screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.material3.Text
import coil.compose.AsyncImage
import com.jeff.eduguide.ui.theme.*
import kotlinx.coroutines.delay
import androidx.compose.ui.tooling.preview.Preview

import androidx.hilt.navigation.compose.hiltViewModel

@Composable
fun SplashScreen(
    onNavigateToLogin: () -> Unit,
    onNavigateToOnboarding: () -> Unit,
    onNavigateToHome: () -> Unit,
    viewModel: SplashViewModel = hiltViewModel()
) {
    val navigationState by viewModel.navigationState.collectAsState()

    LaunchedEffect(navigationState) {
        when (navigationState) {
            is SplashViewModel.SplashNavigationState.NavigateToLogin -> onNavigateToLogin()
            is SplashViewModel.SplashNavigationState.NavigateToOnboarding -> onNavigateToOnboarding()
            is SplashViewModel.SplashNavigationState.NavigateToHome -> onNavigateToHome()
            else -> {}
        }
    }


    Box(
        modifier = Modifier.fillMaxSize().background(Creamy),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            AsyncImage(
                model = "file:///android_asset/ic_launcher_image.png",
                contentDescription = "UniGuide Logo",
                modifier = Modifier.size(96.dp)
            )
            Spacer(modifier = Modifier.height(Spacing.md))
            Text(
                text = "UniGuide",
                fontFamily = DmSerifDisplay,
                fontSize = 32.sp,
                color = DeepGreen
            )
            Spacer(modifier = Modifier.height(Spacing.xs))
            Text(
                text = "Your path to the right university",
                fontFamily = PlusJakartaSans,
                fontSize = 14.sp,
                color = MutedText
            )
            Spacer(modifier = Modifier.height(Spacing.xxl))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                repeat(3) { i ->
                    val delay = i * 200
                    val dotScale by rememberInfiniteTransition(label = "dot$i").animateFloat(
                        initialValue = 0.7f,
                        targetValue = 1.2f,
                        animationSpec = infiniteRepeatable(tween(600, delayMillis = delay), RepeatMode.Reverse),
                        label = "dotScale$i"
                    )
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .scale(dotScale)
                            .clip(CircleShape)
                            .background(MidGreen)
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun SplashScreenPreview() {
    EduGuideTheme {
        SplashScreen(onNavigateToLogin = {}, onNavigateToOnboarding = {}, onNavigateToHome = {})
    }
}
