package com.jeff.eduguide.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jeff.eduguide.components.UniGuideTopBar
import com.jeff.eduguide.ui.theme.*
import androidx.compose.ui.tooling.preview.Preview

@Composable
fun ForgotPasswordScreen(onBack: () -> Unit) {
    var email by remember { mutableStateOf("") }
    var sent by remember { mutableStateOf(false) }

    Scaffold(topBar = { UniGuideTopBar(title = "Reset Password", onBack = onBack) }) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Creamy)
                .padding(padding)
                .padding(Spacing.lg),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(Spacing.xl))
            if (!sent) {
                Text("Forgot your password?", fontFamily = DmSerifDisplay, fontSize = 26.sp, color = InkBlack, textAlign = TextAlign.Center)
                Spacer(modifier = Modifier.height(Spacing.sm))
                Text("Enter your email and we'll send you a reset link.", fontFamily = PlusJakartaSans, fontSize = 14.sp, color = MutedText, textAlign = TextAlign.Center)
                Spacer(modifier = Modifier.height(Spacing.xl))
                OutlinedTextField(
                    value = email, onValueChange = { email = it },
                    label = { Text("Email Address") },
                    leadingIcon = { Icon(Icons.Outlined.Email, null, tint = MutedText) },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = uniGuideTextFieldColors()
                )
                Spacer(modifier = Modifier.height(Spacing.xl))
                Button(
                    onClick = { sent = true },
                    modifier = Modifier.fillMaxWidth().height(52.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = DeepGreen),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Text("Send Reset Link", color = PureWhite, fontFamily = PlusJakartaSans, fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
                }
            } else {
                Spacer(modifier = Modifier.height(Spacing.xxl))
                Text("✉️", fontSize = 64.sp, textAlign = TextAlign.Center)
                Spacer(modifier = Modifier.height(Spacing.lg))
                Text("Check your inbox", fontFamily = DmSerifDisplay, fontSize = 26.sp, color = InkBlack, textAlign = TextAlign.Center)
                Spacer(modifier = Modifier.height(Spacing.sm))
                Text("We've sent a password reset link to\n$email", fontFamily = PlusJakartaSans, fontSize = 14.sp, color = MutedText, textAlign = TextAlign.Center)
                Spacer(modifier = Modifier.height(Spacing.xl))
                OutlinedButton(onClick = onBack, modifier = Modifier.fillMaxWidth().height(52.dp), shape = RoundedCornerShape(16.dp)) {
                    Text("Back to Sign In", color = DeepGreen, fontFamily = PlusJakartaSans, fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun ForgotPasswordScreenPreview() {
    EduGuideTheme {
        ForgotPasswordScreen(onBack = {})
    }
}
