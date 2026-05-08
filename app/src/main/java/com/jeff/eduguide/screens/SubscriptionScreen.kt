package com.jeff.eduguide.screens

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jeff.eduguide.components.UniGuideTopBar
import com.jeff.eduguide.ui.theme.*
import androidx.compose.ui.tooling.preview.Preview

import androidx.hilt.navigation.compose.hiltViewModel
import com.jeff.eduguide.payment.MpesaViewModel
import com.jeff.eduguide.payment.PaymentStatus
import com.jeff.eduguide.user.UserViewModel
import com.jeff.eduguide.models.SubscriptionTier
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.ErrorOutline

@Composable
fun SubscriptionScreen(
    onBack: () -> Unit,
    userViewModel: UserViewModel = hiltViewModel(),
    mpesaViewModel: MpesaViewModel = hiltViewModel()
) {
    val userProfile by userViewModel.userProfile.collectAsState()
    val paymentState by mpesaViewModel.uiState.collectAsState()
    
    val currentTier = userProfile?.subscriptionTier ?: SubscriptionTier.EXPLORER

    LaunchedEffect(paymentState.isSuccess) {
        if (paymentState.isSuccess) {
            // Refresh user profile after success
            userViewModel.loadUserProfile()
        }
    }

    Scaffold(
        topBar = { UniGuideTopBar(title = "Go Premium", onBack = onBack) },
        containerColor = Creamy
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(Spacing.md)
        ) {
            Text(
                "Choose the right plan for your future",
                fontFamily = DmSerifDisplay,
                fontSize = 26.sp,
                color = InkBlack,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(Spacing.xl))

            SubscriptionTierCard(
                tier = "Explorer",
                price = "Free",
                description = "Get started with the basics",
                features = listOf("Browse all programmes", "Basic search", "Save 5 bookmarks"),
                color = Color.Gray,
                isCurrent = currentTier == SubscriptionTier.EXPLORER,
                onClick = {}
            )
            
            Spacer(modifier = Modifier.height(Spacing.md))

            SubscriptionTierCard(
                tier = "Scholar",
                price = "KES 499",
                period = "/month",
                description = "Unlock the full power of AI guidance",
                features = listOf(
                    "Unlimited AI Guide interviews",
                    "Advanced cluster weight calculator",
                    "Priority search results",
                    "Unlimited bookmarks"
                ),
                color = DeepGreen,
                isCurrent = currentTier == SubscriptionTier.SCHOLAR,
                isPopular = true,
                onClick = { mpesaViewModel.initiatePayment(userProfile?.phone ?: "", "Scholar") }
            )

            Spacer(modifier = Modifier.height(Spacing.md))

            SubscriptionTierCard(
                tier = "Elite",
                price = "KES 1,499",
                period = "/one-time",
                description = "Full guidance plus expert support",
                features = listOf(
                    "Everything in Scholar",
                    "2x 1-on-1 sessions with consultants",
                    "Application review support",
                    "Lifetime access"
                ),
                color = Color(0xFFC5A059),
                isCurrent = currentTier == SubscriptionTier.ELITE,
                onClick = { mpesaViewModel.initiatePayment(userProfile?.phone ?: "", "Elite") }
            )
            
            Spacer(modifier = Modifier.height(Spacing.xxl))
        }

        // Payment status overlay
        if (paymentState.isLoading || paymentState.isSuccess || paymentState.error != null) {
            Box(
                modifier = Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.5f)),
                contentAlignment = Alignment.Center
            ) {
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = PureWhite,
                    modifier = Modifier.padding(Spacing.xl).fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(Spacing.xl),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        if (paymentState.isLoading) {
                            CircularProgressIndicator(color = DeepGreen)
                            Spacer(modifier = Modifier.height(Spacing.md))
                            Text("Processing payment...", fontFamily = PlusJakartaSans, fontWeight = FontWeight.Medium)
                            Text("Please check your phone for the STK prompt", fontSize = 12.sp, color = MutedText, textAlign = TextAlign.Center)
                        } else if (paymentState.isSuccess) {
                            Icon(Icons.Outlined.CheckCircle, null, tint = SuccessGreen, modifier = Modifier.size(48.dp))
                            Spacer(modifier = Modifier.height(Spacing.md))
                            Text("Payment Successful!", fontFamily = DmSerifDisplay, fontSize = 20.sp)
                            Text("Your plan has been upgraded.", fontSize = 14.sp, color = MutedText)
                            Spacer(modifier = Modifier.height(Spacing.lg))
                            Button(onClick = { mpesaViewModel.resetState(); onBack() }, colors = ButtonDefaults.buttonColors(DeepGreen)) {
                                Text("Start Exploring")
                            }
                        } else if (paymentState.error != null) {
                            Icon(Icons.Outlined.ErrorOutline, null, tint = Color.Red, modifier = Modifier.size(48.dp))
                            Spacer(modifier = Modifier.height(Spacing.md))
                            Text("Payment Failed", fontFamily = DmSerifDisplay, fontSize = 20.sp)
                            Text(paymentState.error ?: "Unknown error", fontSize = 14.sp, color = MutedText, textAlign = TextAlign.Center)
                            Spacer(modifier = Modifier.height(Spacing.lg))
                            Button(onClick = { mpesaViewModel.resetState() }, colors = ButtonDefaults.buttonColors(DeepGreen)) {
                                Text("Try Again")
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SubscriptionTierCard(
    tier: String,
    price: String,
    period: String = "",
    description: String,
    features: List<String>,
    color: Color,
    isCurrent: Boolean,
    isPopular: Boolean = false,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        color = PureWhite,
        border = if (isPopular) BorderStroke(2.dp, color) else null,
        shadowElevation = if (isPopular) 8.dp else 2.dp
    ) {
        Column(modifier = Modifier.padding(Spacing.lg)) {
            if (isPopular) {
                Surface(
                    color = color,
                    shape = RoundedCornerShape(50.dp),
                    modifier = Modifier.padding(bottom = Spacing.sm)
                ) {
                    Text(
                        "MOST POPULAR",
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        fontFamily = PlusJakartaSans,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = PureWhite
                    )
                }
            }
            
            Text(tier, fontFamily = PlusJakartaSans, fontWeight = FontWeight.Bold, fontSize = 18.sp, color = color)
            Row(verticalAlignment = Alignment.Bottom) {
                Text(price, fontFamily = JetBrainsMono, fontWeight = FontWeight.Bold, fontSize = 28.sp, color = InkBlack)
                Text(period, fontFamily = PlusJakartaSans, fontSize = 14.sp, color = MutedText, modifier = Modifier.padding(bottom = 4.dp))
            }
            Text(description, fontFamily = PlusJakartaSans, fontSize = 14.sp, color = MutedText)
            
            Spacer(modifier = Modifier.height(Spacing.lg))
            HorizontalDivider(color = CreamBorder)
            Spacer(modifier = Modifier.height(Spacing.lg))
            
            features.forEach { feature ->
                Row(modifier = Modifier.padding(vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Outlined.Check, null, tint = color, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(Spacing.sm))
                    Text(feature, fontFamily = PlusJakartaSans, fontSize = 14.sp, color = SoftBlack)
                }
            }
            
            Spacer(modifier = Modifier.height(Spacing.lg))
            
            Button(
                onClick = onClick,
                modifier = Modifier.fillMaxWidth().height(52.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isCurrent) CreamBorder else color,
                    contentColor = if (isCurrent) MutedText else PureWhite
                ),
                shape = RoundedCornerShape(16.dp),
                enabled = !isCurrent
            ) {
                Text(
                    if (isCurrent) "Current Plan" else "Upgrade Now",
                    fontFamily = PlusJakartaSans,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun SubscriptionScreenPreview() {
    EduGuideTheme {
        SubscriptionScreen(onBack = {})
    }
}
