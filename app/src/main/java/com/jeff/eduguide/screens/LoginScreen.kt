package com.jeff.eduguide.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.*
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jeff.eduguide.ui.theme.*
import androidx.compose.ui.tooling.preview.Preview

import androidx.hilt.navigation.compose.hiltViewModel
import com.jeff.eduguide.auth.AuthViewModel

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import com.jeff.eduguide.R
import com.jeff.eduguide.auth.GoogleAuthUiClient

@Composable
fun LoginScreen(
    onLoginSuccess: (Boolean) -> Unit,
    onNavigateToRegister: () -> Unit,
    onForgotPassword: () -> Unit,
    viewModel: AuthViewModel = hiltViewModel()
) {
    val loginState by viewModel.loginUiState.collectAsState()

    LaunchedEffect(loginState.isSuccess) {
        if (loginState.isSuccess) {
            onLoginSuccess(loginState.onboardingComplete)
        }
    }

    LoginScreenContent(
        loginState = loginState,
        onSignIn = { email, password -> viewModel.signIn(email, password) },
        onGoogleSignIn = { token -> viewModel.signInWithGoogle(token) },
        onNavigateToRegister = onNavigateToRegister,
        onForgotPassword = onForgotPassword
    )
}

@Composable
fun LoginScreenContent(
    loginState: AuthViewModel.AuthUiState,
    onSignIn: (String, String) -> Unit,
    onGoogleSignIn: (String) -> Unit,
    onNavigateToRegister: () -> Unit,
    onForgotPassword: () -> Unit
) {
    val context = LocalContext.current
    val googleAuthUiClient = remember(context) {
        GoogleAuthUiClient(
            context = context,
            webClientId = context.getString(R.string.default_web_client_id)
        )
    }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    var visible by remember { mutableStateOf(false) }

    val googleSignInLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        googleAuthUiClient.getIdTokenFromIntent(result.data)?.let(onGoogleSignIn)
    }

    LaunchedEffect(Unit) { visible = true }

    Box(modifier = Modifier.fillMaxSize().background(Creamy)) {
        AnimatedVisibility(
            visible = visible,
            enter = fadeIn(tween(400)) + slideInVertically(tween(400)) { it / 8 }
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = Spacing.lg, vertical = Spacing.xxl),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Spacer(modifier = Modifier.height(Spacing.lg))
                // Logo + wordmark
                Icon(imageVector = Icons.Outlined.AutoAwesome, contentDescription = null, tint = DeepGreen, modifier = Modifier.size(48.dp))
                Spacer(modifier = Modifier.height(Spacing.sm))
                Text("UniGuide", fontFamily = DmSerifDisplay, fontSize = 24.sp, color = DeepGreen)
                Spacer(modifier = Modifier.height(Spacing.xl))

                Text("Welcome back", fontFamily = DmSerifDisplay, fontSize = 28.sp, color = InkBlack)
                Spacer(modifier = Modifier.height(Spacing.xs))
                Text("Sign in to continue your journey", fontFamily = PlusJakartaSans, fontSize = 14.sp, color = MutedText)
                Spacer(modifier = Modifier.height(Spacing.xl))

                loginState.error?.let { message ->
                    Text(
                        text = message,
                        color = Color.Red,
                        fontSize = 12.sp,
                        fontFamily = PlusJakartaSans,
                        modifier = Modifier.padding(bottom = Spacing.md)
                    )
                }

                // Email
                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it },
                    label = { Text("Email", fontFamily = PlusJakartaSans) },
                    leadingIcon = { Icon(Icons.Outlined.Email, null, tint = MutedText) },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = uniGuideTextFieldColors(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email)
                )
                Spacer(modifier = Modifier.height(Spacing.md))

                // Password
                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it },
                    label = { Text("Password", fontFamily = PlusJakartaSans) },
                    leadingIcon = { Icon(Icons.Outlined.Lock, null, tint = MutedText) },
                    trailingIcon = {
                        IconButton(onClick = { passwordVisible = !passwordVisible }) {
                            Icon(if (passwordVisible) Icons.Outlined.Visibility else Icons.Outlined.VisibilityOff, null, tint = MutedText)
                        }
                    },
                    visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = uniGuideTextFieldColors()
                )

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    TextButton(onClick = onForgotPassword) {
                        Text("Forgot Password?", color = MidGreen, fontFamily = PlusJakartaSans, fontSize = 13.sp)
                    }
                }
                Spacer(modifier = Modifier.height(Spacing.sm))

                Button(
                    onClick = { onSignIn(email, password) },
                    modifier = Modifier.fillMaxWidth().height(52.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = DeepGreen),
                    shape = RoundedCornerShape(16.dp),
                    enabled = !loginState.isLoading
                ) {
                    if (loginState.isLoading) {
                        CircularProgressIndicator(color = PureWhite, modifier = Modifier.size(24.dp))
                    } else {
                        Text("Sign In", color = PureWhite, fontFamily = PlusJakartaSans, fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
                    }
                }
                Spacer(modifier = Modifier.height(Spacing.lg))

                // Divider
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                    HorizontalDivider(modifier = Modifier.weight(1f), color = CreamBorder)
                    Text("  or continue with  ", fontFamily = PlusJakartaSans, fontSize = 12.sp, color = MutedText)
                    HorizontalDivider(modifier = Modifier.weight(1f), color = CreamBorder)
                }
                Spacer(modifier = Modifier.height(Spacing.lg))

                // Google
                GoogleSignInButton(
                    enabled = !loginState.isLoading,
                    onClick = { googleSignInLauncher.launch(googleAuthUiClient.signInIntent) }
                )
                Spacer(modifier = Modifier.height(Spacing.xl))

                Row {
                    Text("Don't have an account? ", fontFamily = PlusJakartaSans, fontSize = 14.sp, color = SoftBlack)
                    Text(
                        "Sign Up",
                        fontFamily = PlusJakartaSans,
                        fontSize = 14.sp,
                        color = MidGreen,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.clickable(onClick = onNavigateToRegister)
                    )
                }
            }
        }
    }
}

@Composable
fun uniGuideTextFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = DeepGreen,
    unfocusedBorderColor = CreamBorder,
    focusedLabelColor = DeepGreen,
    unfocusedLabelColor = MutedText,
    cursorColor = DeepGreen,
    focusedContainerColor = PureWhite,
    unfocusedContainerColor = PureWhite
)

@Preview(showBackground = true)
@Composable
fun LoginScreenPreview() {
    EduGuideTheme {
        LoginScreenContent(
            loginState = AuthViewModel.AuthUiState(),
            onSignIn = { _, _ -> },
            onGoogleSignIn = {},
            onNavigateToRegister = {},
            onForgotPassword = {}
        )
    }
}

@Composable
fun GoogleSignInButton(
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    OutlinedButton(
        onClick = onClick,
        modifier = modifier.fillMaxWidth().height(52.dp),
        shape = RoundedCornerShape(50.dp),
        border = BorderStroke(1.dp, MidGreen),
        colors = ButtonDefaults.outlinedButtonColors(containerColor = PureWhite),
        enabled = enabled
    ) {
        Text("G", color = Color(0xFF4285F4), fontWeight = FontWeight.Bold, fontSize = 18.sp)
        Spacer(modifier = Modifier.width(Spacing.sm))
        Text("Continue with Google", fontFamily = PlusJakartaSans, fontSize = 15.sp, color = DeepGreen)
    }
}
