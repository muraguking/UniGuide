package com.jeff.eduguide.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.google.firebase.auth.EmailAuthProvider
import com.google.firebase.auth.ktx.auth
import com.google.firebase.firestore.SetOptions
import com.google.firebase.firestore.ktx.firestore
import com.google.firebase.ktx.Firebase
import com.jeff.eduguide.components.UniGuideTopBar
import com.jeff.eduguide.ui.theme.Creamy
import com.jeff.eduguide.ui.theme.Spacing
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

@Composable
fun ChangePasswordScreen(onBack: () -> Unit) {
    val snackbar = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    var currentPassword by remember { mutableStateOf("") }
    var newPassword by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }

    Scaffold(
        topBar = { UniGuideTopBar(title = "Change Password", onBack = onBack) },
        containerColor = Creamy,
        snackbarHost = { SnackbarHost(hostState = snackbar) }
    ) { padding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(padding).padding(Spacing.md),
            verticalArrangement = Arrangement.spacedBy(Spacing.md)
        ) {
            OutlinedTextField(value = currentPassword, onValueChange = { currentPassword = it }, label = { Text("Confirm Current Password") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = newPassword, onValueChange = { newPassword = it }, label = { Text("New Password") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = confirmPassword, onValueChange = { confirmPassword = it }, label = { Text("Confirm Password") }, modifier = Modifier.fillMaxWidth())
            Button(onClick = {
                scope.launch {
                    val user = Firebase.auth.currentUser
                    val email = user?.email
                    if (user == null || email.isNullOrBlank()) {
                        snackbar.showSnackbar("No authenticated email/password user found.")
                        return@launch
                    }
                    if (newPassword.length < 8) {
                        snackbar.showSnackbar("Password must be at least 8 characters.")
                        return@launch
                    }
                    if (newPassword != confirmPassword) {
                        snackbar.showSnackbar("Passwords do not match.")
                        return@launch
                    }
                    val providerId = user.providerData.firstOrNull { it.providerId != "firebase" }?.providerId
                    if (providerId == "google.com") {
                        snackbar.showSnackbar("Your account uses Google Sign-In. Password is managed by Google.")
                        return@launch
                    }
                    runCatching {
                        val credential = EmailAuthProvider.getCredential(email, currentPassword)
                        user.reauthenticate(credential).await()
                        user.updatePassword(newPassword).await()
                    }.onSuccess {
                        snackbar.showSnackbar("Password changed successfully.")
                    }.onFailure {
                        snackbar.showSnackbar(it.localizedMessage ?: "Failed to change password.")
                    }
                }
            }, modifier = Modifier.fillMaxWidth()) {
                Text("Update Password")
            }
        }
    }
}

@Composable
fun ChangeEmailScreen(onBack: () -> Unit) {
    val snackbar = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    var currentPassword by remember { mutableStateOf("") }
    var newEmail by remember { mutableStateOf("") }

    Scaffold(
        topBar = { UniGuideTopBar(title = "Change Email", onBack = onBack) },
        containerColor = Creamy,
        snackbarHost = { SnackbarHost(hostState = snackbar) }
    ) { padding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(padding).padding(Spacing.md),
            verticalArrangement = Arrangement.spacedBy(Spacing.md)
        ) {
            OutlinedTextField(value = currentPassword, onValueChange = { currentPassword = it }, label = { Text("Confirm Current Password") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = newEmail, onValueChange = { newEmail = it }, label = { Text("New Email Address") }, modifier = Modifier.fillMaxWidth())
            Button(onClick = {
                scope.launch {
                    val user = Firebase.auth.currentUser
                    val email = user?.email
                    if (user == null || email.isNullOrBlank()) {
                        snackbar.showSnackbar("No authenticated email/password user found.")
                        return@launch
                    }
                    val providerId = user.providerData.firstOrNull { it.providerId != "firebase" }?.providerId
                    if (providerId == "google.com") {
                        snackbar.showSnackbar("Your email is managed by Google and cannot be changed here.")
                        return@launch
                    }
                    runCatching {
                        val credential = EmailAuthProvider.getCredential(email, currentPassword)
                        user.reauthenticate(credential).await()
                        user.verifyBeforeUpdateEmail(newEmail).await()
                        Firebase.firestore.collection("users").document(user.uid)
                            .set(mapOf("email" to newEmail), SetOptions.merge()).await()
                    }.onSuccess {
                        snackbar.showSnackbar("Verification link sent to $newEmail.")
                    }.onFailure {
                        snackbar.showSnackbar(it.localizedMessage ?: "Failed to update email.")
                    }
                }
            }, modifier = Modifier.fillMaxWidth()) {
                Text("Update Email")
            }
        }
    }
}
