package com.jeff.eduguide.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jeff.eduguide.components.ProfileMenuItem
import com.jeff.eduguide.components.SectionHeader
import com.jeff.eduguide.components.UniGuideTopBar
import com.jeff.eduguide.ui.theme.*
import androidx.compose.ui.tooling.preview.Preview

import androidx.hilt.navigation.compose.hiltViewModel

@Composable
fun SettingsScreen(
    onBack: () -> Unit,
    onNavigateToChangePassword: () -> Unit,
    onNavigateToChangeEmail: () -> Unit,
    onNavigateToAbout: () -> Unit,
    onNavigateToTerms: () -> Unit,
    onNavigateToPrivacy: () -> Unit,
    viewModel: SettingsViewModel = hiltViewModel()
) {
    var notificationsEnabled by remember { mutableStateOf(true) }
    val darkModeEnabled by viewModel.darkModeEnabled.collectAsState()

    Scaffold(
        topBar = { UniGuideTopBar(title = "Settings", onBack = onBack) },
        containerColor = Creamy
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = Spacing.md)
        ) {
            Spacer(modifier = Modifier.height(Spacing.md))
            SectionHeader("Account Settings", showSeeAll = false)
            ProfileMenuItem(icon = Icons.Outlined.Lock, title = "Change Password", onClick = onNavigateToChangePassword)
            ProfileMenuItem(icon = Icons.Outlined.Email, title = "Change Email", onClick = onNavigateToChangeEmail)
            ProfileMenuItem(icon = Icons.Outlined.Language, title = "Language", subtitle = "English (Kenya)", onClick = {})

            Spacer(modifier = Modifier.height(Spacing.lg))
            SectionHeader("App Preferences", showSeeAll = false)
            
            Row(
                modifier = Modifier.fillMaxWidth().padding(Spacing.md),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = androidx.compose.ui.Alignment.CenterVertically
            ) {
                Column {
                    Text("Push Notifications", fontFamily = PlusJakartaSans, fontSize = 16.sp, color = InkBlack)
                    Text("Receive updates about courses", fontFamily = PlusJakartaSans, fontSize = 12.sp, color = MutedText)
                }
                Switch(
                    checked = notificationsEnabled,
                    onCheckedChange = { notificationsEnabled = it },
                    colors = SwitchDefaults.colors(checkedThumbColor = PureWhite, checkedTrackColor = DeepGreen)
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth().padding(Spacing.md),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = androidx.compose.ui.Alignment.CenterVertically
            ) {
                Column {
                    Text("Dark Mode", fontFamily = PlusJakartaSans, fontSize = 16.sp, color = InkBlack)
                    Text("Enable dark theme for the app", fontFamily = PlusJakartaSans, fontSize = 12.sp, color = MutedText)
                }
                Switch(
                    checked = darkModeEnabled,
                    onCheckedChange = { viewModel.onDarkModeToggled(it) },
                    colors = SwitchDefaults.colors(checkedThumbColor = PureWhite, checkedTrackColor = DeepGreen)
                )
            }

            Spacer(modifier = Modifier.height(Spacing.lg))
            SectionHeader("Legal & Info", showSeeAll = false)
            ProfileMenuItem(icon = Icons.Outlined.Info, title = "About UniGuide", onClick = onNavigateToAbout)
            ProfileMenuItem(icon = Icons.Outlined.Description, title = "Terms of Service", onClick = onNavigateToTerms)
            ProfileMenuItem(icon = Icons.Outlined.PrivacyTip, title = "Privacy Policy", onClick = onNavigateToPrivacy)
            
            Spacer(modifier = Modifier.height(Spacing.lg))
            Text(
                "Version 1.0.0 (Production Build)",
                fontFamily = PlusJakartaSans,
                fontSize = 12.sp,
                color = MutedText,
                modifier = Modifier.padding(Spacing.md)
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun SettingsScreenPreview() {
    EduGuideTheme {
        SettingsScreen(
            onBack = {},
            onNavigateToChangePassword = {},
            onNavigateToChangeEmail = {},
            onNavigateToAbout = {},
            onNavigateToTerms = {},
            onNavigateToPrivacy = {}
        )
    }
}
