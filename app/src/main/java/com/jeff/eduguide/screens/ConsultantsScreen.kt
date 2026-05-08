package com.jeff.eduguide.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Event
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jeff.eduguide.components.*
import com.jeff.eduguide.data.FakeData
import com.jeff.eduguide.ui.theme.*
import androidx.compose.ui.tooling.preview.Preview

@Composable
fun ConsultantsScreen() {
    var searchQuery by remember { mutableStateOf("") }
    val consultants = FakeData.consultants.filter {
        it.name.contains(searchQuery, ignoreCase = true) || 
        it.role.contains(searchQuery, ignoreCase = true) ||
        it.specialties.any { s -> s.contains(searchQuery, ignoreCase = true) }
    }

    Scaffold(
        topBar = {
            Column {
                UniGuideTopBar(
                    title = "Consultants",
                    actions = {
                        IconButton(onClick = {}) {
                            Icon(Icons.Outlined.Event, "My Bookings", tint = InkBlack)
                        }
                    }
                )
                // Search bar
                Box(modifier = Modifier.padding(horizontal = Spacing.md, vertical = Spacing.sm)) {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        placeholder = { Text("Search by name or specialty...", fontFamily = PlusJakartaSans, fontSize = 14.sp) },
                        leadingIcon = { Icon(Icons.Outlined.Search, null, tint = MutedText) },
                        modifier = Modifier.fillMaxWidth(),
                        shape = androidx.compose.foundation.shape.RoundedCornerShape(50.dp),
                        colors = uniGuideTextFieldColors(),
                        singleLine = true
                    )
                }
            }
        },
        containerColor = Creamy
    ) { padding ->
        if (consultants.isEmpty()) {
            EmptyStateView(
                icon = Icons.Outlined.Search,
                title = "No consultants found",
                subtitle = "Try searching for a different specialty like 'Medicine' or 'Tech'",
                modifier = Modifier.padding(padding)
            )
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentPadding = PaddingValues(Spacing.md),
                verticalArrangement = Arrangement.spacedBy(Spacing.md)
            ) {
                item {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        color = LightGreen.copy(alpha = 0.4f),
                        shape = androidx.compose.foundation.shape.RoundedCornerShape(16.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(Spacing.md),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Outlined.Event, null, tint = DeepGreen)
                            Spacer(modifier = Modifier.width(Spacing.sm))
                            Text(
                                "Book a 1-on-1 session with our experts for personalized guidance.",
                                fontFamily = PlusJakartaSans,
                                fontSize = 12.sp,
                                color = DeepGreen,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
                items(consultants) { consultant ->
                    ConsultantCard(
                        consultant = consultant,
                        onBook = { /* Action handled later */ }
                    )
                }
                item {
                    Spacer(modifier = Modifier.height(100.dp))
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun ConsultantsScreenPreview() {
    EduGuideTheme {
        ConsultantsScreen()
    }
}
