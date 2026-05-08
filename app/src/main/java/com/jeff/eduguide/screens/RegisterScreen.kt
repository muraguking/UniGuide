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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import com.jeff.eduguide.components.UniGuideTopBar
import com.jeff.eduguide.ui.theme.*
import androidx.compose.ui.tooling.preview.Preview

import androidx.hilt.navigation.compose.hiltViewModel
import com.jeff.eduguide.R
import com.jeff.eduguide.auth.AuthViewModel
import com.jeff.eduguide.auth.GoogleAuthUiClient

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RegisterScreen(
    onRegisterSuccess: (Boolean) -> Unit,
    onNavigateToLogin: () -> Unit,
    onBack: () -> Unit,
    viewModel: AuthViewModel = hiltViewModel()
) {
    var step by remember { mutableIntStateOf(0) }
    var fullName by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    var kcseYearExpanded by remember { mutableStateOf(false) }
    var selectedYear by remember { mutableStateOf("2024") }
    var gradeExpanded by remember { mutableStateOf(false) }
    var selectedGrade by remember { mutableStateOf("B+") }
    var agreedToTerms by remember { mutableStateOf(false) }
    var fullNameError by remember { mutableStateOf<String?>(null) }
    var emailError by remember { mutableStateOf<String?>(null) }
    var phoneError by remember { mutableStateOf<String?>(null) }
    var passwordError by remember { mutableStateOf<String?>(null) }
    var confirmPasswordError by remember { mutableStateOf<String?>(null) }
    
    val registerState by viewModel.registerUiState.collectAsState()
    val context = LocalContext.current
    val googleAuthUiClient = remember(context) {
        GoogleAuthUiClient(
            context = context,
            webClientId = context.getString(R.string.default_web_client_id)
        )
    }
    val googleSignInLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        googleAuthUiClient.getIdTokenFromIntent(result.data)?.let { token ->
            viewModel.signInWithGoogle(token, isRegisterFlow = true)
        }
    }

    LaunchedEffect(registerState.isSuccess) {
        if (registerState.isSuccess) {
            onRegisterSuccess(registerState.onboardingComplete)
        }
    }


    val years = (2018..2025).map { it.toString() }.reversed()
    val grades = listOf("A", "A-", "B+", "B", "B-", "C+", "C", "C-", "D+", "D", "D-", "E")
    val stepTitles = listOf("Personal Info", "Academic Info", "Security")

    Scaffold(
        topBar = { UniGuideTopBar(title = "Create Account", onBack = if (step == 0) onBack else ({ step-- ; Unit })) }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Creamy)
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = Spacing.lg)
        ) {
            Spacer(modifier = Modifier.height(Spacing.md))
            // Progress bar
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                stepTitles.forEachIndexed { i, title ->
                    Column(modifier = Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                        LinearProgressIndicator(
                            progress = { if (i <= step) 1f else 0f },
                            modifier = Modifier.fillMaxWidth().height(4.dp),
                            color = DeepGreen,
                            trackColor = CreamBorder
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = title,
                            fontFamily = PlusJakartaSans,
                            fontSize = 10.sp,
                            color = if (i <= step) DeepGreen else MutedText
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(Spacing.lg))

            AnimatedContent(targetState = step, label = "stepContent",
                transitionSpec = { fadeIn(tween(300)) togetherWith fadeOut(tween(300)) }) { currentStep ->
                Column(verticalArrangement = Arrangement.spacedBy(Spacing.md)) {
                    when (currentStep) {
                        0 -> {
                            OutlinedTextField(
                                value = fullName,
                                onValueChange = { 
                                    fullName = it
                                    fullNameError = if (it.isBlank()) "Name cannot be empty" else null
                                },
                                label = { Text("Full Name") },
                                isError = fullNameError != null,
                                supportingText = { fullNameError?.let { Text(it) } },
                                leadingIcon = { Icon(Icons.Outlined.Person, null, tint = if (fullNameError != null) MaterialTheme.colorScheme.error else MutedText) },
                                modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp), colors = uniGuideTextFieldColors())

                            OutlinedTextField(
                                value = email,
                                onValueChange = { 
                                    email = it
                                    emailError = if (!android.util.Patterns.EMAIL_ADDRESS.matcher(it).matches()) "Invalid email address" else null
                                },
                                label = { Text("Email Address") },
                                isError = emailError != null,
                                supportingText = { emailError?.let { Text(it) } },
                                leadingIcon = { Icon(Icons.Outlined.Email, null, tint = if (emailError != null) MaterialTheme.colorScheme.error else MutedText) },
                                modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp), colors = uniGuideTextFieldColors(),
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email))

                            OutlinedTextField(
                                value = phone,
                                onValueChange = { 
                                    if (it.length <= 9) {
                                        phone = it
                                        phoneError = if (it.length < 9) "Phone must be 9 digits" else null
                                    }
                                },
                                label = { Text("Phone Number") },
                                isError = phoneError != null,
                                supportingText = { phoneError?.let { Text(it) } },
                                leadingIcon = { Icon(Icons.Outlined.Phone, null, tint = if (phoneError != null) MaterialTheme.colorScheme.error else MutedText) },
                                prefix = { Text("+254 ", fontFamily = PlusJakartaSans, color = DeepGreen, fontWeight = FontWeight.Medium) },
                                modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp), colors = uniGuideTextFieldColors(),
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone))

                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                                HorizontalDivider(modifier = Modifier.weight(1f), color = CreamBorder)
                                Text("  or  ", fontFamily = PlusJakartaSans, fontSize = 12.sp, color = MutedText)
                                HorizontalDivider(modifier = Modifier.weight(1f), color = CreamBorder)
                            }

                            GoogleSignInButton(
                                enabled = !registerState.isLoading,
                                onClick = { googleSignInLauncher.launch(googleAuthUiClient.signInIntent) }
                            )

                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
                                Text("Already have an account? ", fontFamily = PlusJakartaSans, fontSize = 14.sp, color = SoftBlack)
                                Text("Sign In", fontFamily = PlusJakartaSans, fontSize = 14.sp, color = MidGreen,
                                    fontWeight = FontWeight.SemiBold, modifier = Modifier.clickable(onClick = onNavigateToLogin))
                            }
                        }
                        1 -> {
                            ExposedDropdownMenuBox(expanded = kcseYearExpanded, onExpandedChange = { kcseYearExpanded = it }) {
                                OutlinedTextField(value = selectedYear, onValueChange = {}, readOnly = true, label = { Text("KCSE Year") },
                                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = kcseYearExpanded) },
                                    modifier = Modifier.menuAnchor().fillMaxWidth(), shape = RoundedCornerShape(16.dp), colors = uniGuideTextFieldColors())
                                ExposedDropdownMenu(expanded = kcseYearExpanded, onDismissRequest = { kcseYearExpanded = false }) {
                                    years.forEach { y -> DropdownMenuItem(text = { Text(y, fontFamily = PlusJakartaSans) },
                                        onClick = { selectedYear = y; kcseYearExpanded = false }) }
                                }
                            }
                            ExposedDropdownMenuBox(expanded = gradeExpanded, onExpandedChange = { gradeExpanded = it }) {
                                OutlinedTextField(value = selectedGrade, onValueChange = {}, readOnly = true, label = { Text("Mean Grade") },
                                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = gradeExpanded) },
                                    modifier = Modifier.menuAnchor().fillMaxWidth(), shape = RoundedCornerShape(16.dp), colors = uniGuideTextFieldColors())
                                ExposedDropdownMenu(expanded = gradeExpanded, onDismissRequest = { gradeExpanded = false }) {
                                    grades.forEach { g -> DropdownMenuItem(text = { Text(g, fontFamily = PlusJakartaSans) },
                                        onClick = { selectedGrade = g; gradeExpanded = false }) }
                                }
                            }
                        }
                        2 -> {
                            OutlinedTextField(
                                value = password,
                                onValueChange = { 
                                    password = it
                                    passwordError = if (it.length < 6) "Password must be at least 6 characters" else null
                                },
                                label = { Text("Password") },
                                isError = passwordError != null,
                                supportingText = { passwordError?.let { Text(it) } },
                                leadingIcon = { Icon(Icons.Outlined.Lock, null, tint = if (passwordError != null) MaterialTheme.colorScheme.error else MutedText) },
                                trailingIcon = { IconButton(onClick = { passwordVisible = !passwordVisible }) {
                                    Icon(if (passwordVisible) Icons.Outlined.Visibility else Icons.Outlined.VisibilityOff, null, tint = MutedText) } },
                                visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                                modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp), colors = uniGuideTextFieldColors())

                            OutlinedTextField(
                                value = confirmPassword,
                                onValueChange = { 
                                    confirmPassword = it
                                    confirmPasswordError = if (it != password) "Passwords do not match" else null
                                },
                                label = { Text("Confirm Password") },
                                isError = confirmPasswordError != null,
                                supportingText = { confirmPasswordError?.let { Text(it) } },
                                leadingIcon = { Icon(Icons.Outlined.Lock, null, tint = if (confirmPasswordError != null) MaterialTheme.colorScheme.error else MutedText) },
                                visualTransformation = PasswordVisualTransformation(),
                                modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp), colors = uniGuideTextFieldColors())
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Checkbox(checked = agreedToTerms, onCheckedChange = { agreedToTerms = it },
                                    colors = CheckboxDefaults.colors(checkedColor = DeepGreen))
                                Text("I agree to the ", fontFamily = PlusJakartaSans, fontSize = 13.sp, color = SoftBlack)
                                Text("Terms of Service", fontFamily = PlusJakartaSans, fontSize = 13.sp, color = MidGreen)
                                Text(" and ", fontFamily = PlusJakartaSans, fontSize = 13.sp, color = SoftBlack)
                                Text("Privacy Policy", fontFamily = PlusJakartaSans, fontSize = 13.sp, color = MidGreen)
                            }
                        }
                    }
                }
            }

            registerState.error?.let { message ->
                Text(
                    text = message,
                    color = Color.Red,
                    fontSize = 12.sp,
                    fontFamily = PlusJakartaSans,
                    modifier = Modifier.padding(top = Spacing.md)
                )
            }

            Spacer(modifier = Modifier.height(Spacing.xl))
            Button(
                onClick = { 
                    when (step) {
                        0 -> {
                            val isNameValid = fullName.isNotBlank()
                            val isEmailValid = android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()
                            val isPhoneValid = phone.length == 9
                            
                            fullNameError = if (!isNameValid) "Name cannot be empty" else null
                            emailError = if (!isEmailValid) "Invalid email address" else null
                            phoneError = if (!isPhoneValid) "Phone must be 9 digits" else null
                            
                            if (isNameValid && isEmailValid && isPhoneValid) step++
                        }
                        1 -> step++
                        2 -> {
                            val isPasswordValid = password.length >= 6
                            val isConfirmValid = password == confirmPassword
                            
                            passwordError = if (!isPasswordValid) "Password must be at least 6 characters" else null
                            confirmPasswordError = if (!isConfirmValid) "Passwords do not match" else null
                            
                            if (isPasswordValid && isConfirmValid && agreedToTerms) {
                                viewModel.register(fullName, email, password, phone, selectedYear.toIntOrNull() ?: 2024, selectedGrade)
                            }
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth().height(52.dp),
                colors = ButtonDefaults.buttonColors(containerColor = DeepGreen),
                shape = RoundedCornerShape(16.dp),
                enabled = !registerState.isLoading
            ) {
                if (registerState.isLoading) {
                    CircularProgressIndicator(color = PureWhite, modifier = Modifier.size(24.dp))
                } else {
                    Text(if (step < 2) "Next Step" else "Create Account", color = PureWhite, fontFamily = PlusJakartaSans,
                        fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
                }
            }
            Spacer(modifier = Modifier.height(Spacing.xl))
        }
    }
}

@Preview(showBackground = true)
@Composable
fun RegisterScreenPreview() {
    EduGuideTheme {
        RegisterScreen(onRegisterSuccess = {}, onNavigateToLogin = {}, onBack = {})
    }
}
