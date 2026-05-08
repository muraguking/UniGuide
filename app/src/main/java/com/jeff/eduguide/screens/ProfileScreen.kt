package com.jeff.eduguide.screens

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jeff.eduguide.components.*
import com.jeff.eduguide.data.FakeData
import com.jeff.eduguide.models.SubscriptionTier
import com.jeff.eduguide.ui.theme.*
import androidx.compose.ui.tooling.preview.Preview

import androidx.hilt.navigation.compose.hiltViewModel
import com.jeff.eduguide.user.UserViewModel
import com.jeff.eduguide.auth.AuthViewModel

@Composable
fun ProfileScreen(
    onNavigateToSubscription: () -> Unit,
    onNavigateToSettings: () -> Unit,
    onLogout: () -> Unit,
    userViewModel: UserViewModel = hiltViewModel(),
    authViewModel: AuthViewModel = hiltViewModel()
) {
    val userProfile by userViewModel.userProfile.collectAsState()
    val bookmarkedProgrammes by userViewModel.bookmarkedProgrammes.collectAsState()
    val courseListProgrammes by userViewModel.courseListProgrammes.collectAsState()
    val isPremium = userProfile?.subscriptionTier != SubscriptionTier.EXPLORER

    val name = userProfile?.name ?: "User"
    val email = userProfile?.email ?: ""
    val initials = name.split(" ").filter { it.isNotEmpty() }.take(2).joinToString("") { it.take(1) }.uppercase()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Creamy)
            .verticalScroll(rememberScrollState())
    ) {
        // Header
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(DeepGreen, RoundedCornerShape(bottomStart = 32.dp, bottomEnd = 32.dp))
                .padding(Spacing.xl),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Box(
                    modifier = Modifier
                        .size(100.dp)
                        .clip(CircleShape)
                        .background(LightGreen),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = initials,
                        fontFamily = PlusJakartaSans,
                        fontSize = 32.sp,
                        fontWeight = FontWeight.Bold,
                        color = DeepGreen
                    )
                }
                Spacer(modifier = Modifier.height(Spacing.md))
                Text(
                    text = name,
                    fontFamily = DmSerifDisplay,
                    fontSize = 24.sp,
                    color = PureWhite
                )
                Text(
                    text = email,
                    fontFamily = PlusJakartaSans,
                    fontSize = 14.sp,
                    color = PureWhite.copy(alpha = 0.7f)
                )
                Spacer(modifier = Modifier.height(Spacing.md))
                Surface(
                    shape = RoundedCornerShape(50.dp),
                    color = if (isPremium) MidGreen else Color.Gray.copy(alpha = 0.3f)
                ) {
                    Text(
                        text = (userProfile?.subscriptionTier ?: SubscriptionTier.EXPLORER).name.lowercase().replaceFirstChar { it.uppercase() },
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp),
                        fontFamily = PlusJakartaSans,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = PureWhite
                    )
                }
            }
        }

        // Academic Info Card
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(Spacing.md),
            shape = RoundedCornerShape(20.dp),
            color = PureWhite,
            shadowElevation = 2.dp
        ) {
            Row(
                modifier = Modifier.padding(Spacing.md),
                horizontalArrangement = Arrangement.SpaceAround
            ) {
                AcademicStat(label = "Mean Grade", value = userProfile?.meanGrade ?: "-")
                Box(modifier = Modifier.width(1.dp).height(40.dp).background(CreamBorder))
                AcademicStat(label = "KCSE Year", value = userProfile?.kcseYear?.toString() ?: "-")
                Box(modifier = Modifier.width(1.dp).height(40.dp).background(CreamBorder))
                AcademicStat(label = "Bookmarks", value = bookmarkedProgrammes.size.toString())
            }
        }

        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = Spacing.md),
            shape = RoundedCornerShape(20.dp),
            color = PureWhite,
            shadowElevation = 2.dp
        ) {
            Column(modifier = Modifier.padding(Spacing.md)) {
                Text(
                    text = "My Bookmarks",
                    fontFamily = PlusJakartaSans,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 16.sp,
                    color = InkBlack
                )
                Spacer(modifier = Modifier.height(Spacing.sm))
                if (bookmarkedProgrammes.isEmpty()) {
                    Text("No bookmarks yet.", fontFamily = PlusJakartaSans, fontSize = 13.sp, color = MutedText)
                } else {
                    bookmarkedProgrammes.take(5).forEach { programme ->
                        Text(
                            text = "• ${programme.name} — ${programme.institution}",
                            fontFamily = PlusJakartaSans,
                            fontSize = 13.sp,
                            color = SoftBlack,
                            modifier = Modifier.padding(vertical = 2.dp)
                        )
                    }
                }
            }
        }

        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = Spacing.md, vertical = Spacing.md),
            shape = RoundedCornerShape(20.dp),
            color = PureWhite,
            shadowElevation = 2.dp
        ) {
            Column(modifier = Modifier.padding(Spacing.md)) {
                Text(
                    text = "My Course List",
                    fontFamily = PlusJakartaSans,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 16.sp,
                    color = InkBlack
                )
                Spacer(modifier = Modifier.height(Spacing.sm))
                if (courseListProgrammes.isEmpty()) {
                    Text("No courses added yet.", fontFamily = PlusJakartaSans, fontSize = 13.sp, color = MutedText)
                } else {
                    courseListProgrammes.take(5).forEach { programme ->
                        Text(
                            text = "• ${programme.name} — ${programme.institution} (${programme.cutoff2023})",
                            fontFamily = PlusJakartaSans,
                            fontSize = 13.sp,
                            color = SoftBlack,
                            modifier = Modifier.padding(vertical = 2.dp)
                        )
                    }
                }
            }
        }

        // Menu Items
        Column(modifier = Modifier.padding(horizontal = Spacing.md)) {
            ProfileMenuItem(
                icon = Icons.Outlined.Star,
                title = "Upgrade to Premium",
                subtitle = "Unlock AI guide and expert consultants",
                showBadge = !isPremium,
                onClick = onNavigateToSubscription
            )
            ProfileMenuItem(
                icon = Icons.Outlined.Person,
                title = "Edit Profile",
                onClick = {}
            )
            ProfileMenuItem(
                icon = Icons.Outlined.Notifications,
                title = "Notifications",
                onClick = {}
            )
            ProfileMenuItem(
                icon = Icons.Outlined.Settings,
                title = "Settings",
                onClick = onNavigateToSettings
            )
            ProfileMenuItem(
                icon = Icons.Outlined.HelpOutline,
                title = "Help & Support",
                onClick = {}
            )
            
            Spacer(modifier = Modifier.height(Spacing.lg))
            
            Surface(
                onClick = { 
                    authViewModel.signOut()
                    onLogout()
                },
                modifier = Modifier.fillMaxWidth(),
                color = Color.Transparent
            ) {
                Row(
                    modifier = Modifier.padding(Spacing.md),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Outlined.Logout, null, tint = Color.Red)
                    Spacer(modifier = Modifier.width(Spacing.md))
                    Text("Logout", fontFamily = PlusJakartaSans, color = Color.Red, fontWeight = FontWeight.Medium)
                }
            }
        }
        
        Spacer(modifier = Modifier.height(120.dp))
    }
}

@Composable
private fun AcademicStat(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(text = label, fontFamily = PlusJakartaSans, fontSize = 11.sp, color = MutedText)
        Text(text = value, fontFamily = JetBrainsMono, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = InkBlack)
    }
}

@Preview(showBackground = true)
@Composable
fun ProfileScreenPreview() {
    EduGuideTheme {
        ProfileScreen(onNavigateToSubscription = {}, onNavigateToSettings = {}, onLogout = {})
    }
}
