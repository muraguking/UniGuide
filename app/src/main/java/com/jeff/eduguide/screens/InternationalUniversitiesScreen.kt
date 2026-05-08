package com.jeff.eduguide.screens

import android.util.Patterns
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Public
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.firebase.Timestamp
import com.google.firebase.auth.ktx.auth
import com.google.firebase.firestore.ktx.firestore
import com.google.firebase.ktx.Firebase
import com.jeff.eduguide.components.UniGuideTopBar
import com.jeff.eduguide.ui.theme.Creamy
import com.jeff.eduguide.ui.theme.DeepGreen
import com.jeff.eduguide.ui.theme.PlusJakartaSans
import com.jeff.eduguide.ui.theme.Spacing
import kotlinx.coroutines.launch

@Composable
fun InternationalUniversitiesScreen(onBack: () -> Unit) {
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    var email by remember { mutableStateOf("") }

    val teasers = listOf(
        "🏆 Global Rankings Explorer",
        "🌍 Country Explorer",
        "🎓 Scholarship Database",
        "🛂 Student VISA Guide",
        "📊 Grade Converter",
        "💰 Cost of Living Calculator",
        "📅 Application Deadlines Calendar",
        "✍️ AI Personal Statement Helper",
        "🇰🇪 Kenyan Alumni Abroad Network",
        "✅ Degree Accreditation Checker"
    )

    Scaffold(
        topBar = { UniGuideTopBar(title = "International Universities", onBack = onBack) },
        containerColor = Creamy,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(Spacing.md),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Text("🌍 International Universities", fontFamily = PlusJakartaSans, fontWeight = FontWeight.Bold, fontSize = 22.sp, color = DeepGreen)
            }
            item {
                Text(
                    "We're curating a database of top global universities, scholarships, and admission guides for Kenyan students. Stay tuned!",
                    fontFamily = PlusJakartaSans
                )
            }
            item {
                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it.trim() },
                    label = { Text("Email for waitlist") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
            }
            item {
                Button(
                    onClick = {
                        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                            scope.launch { snackbarHostState.showSnackbar("Please enter a valid email address.") }
                            return@Button
                        }
                        val uid = Firebase.auth.currentUser?.uid
                        Firebase.firestore.collection("waitlist").document(email).set(
                            mapOf(
                                "email" to email,
                                "uid" to uid,
                                "signedUpAt" to Timestamp.now()
                            )
                        ).addOnSuccessListener {
                            scope.launch {
                                snackbarHostState.showSnackbar("You're on the list! We'll notify you at $email when we launch 🚀")
                            }
                        }.addOnFailureListener {
                            scope.launch { snackbarHostState.showSnackbar("Failed to join waitlist. Please try again.") }
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Notify Me")
                }
            }

            items(teasers) { teaser ->
                Text(
                    text = teaser,
                    fontFamily = PlusJakartaSans,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp)
                )
            }
        }
    }
}
