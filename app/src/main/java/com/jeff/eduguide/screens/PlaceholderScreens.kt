package com.jeff.eduguide.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.HelpOutline
import androidx.compose.material.icons.outlined.NotificationsNone
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.jeff.eduguide.components.EmptyStateView
import com.jeff.eduguide.components.UniGuideTopBar
import com.jeff.eduguide.ui.theme.*
import androidx.compose.ui.tooling.preview.Preview

@Composable
fun NotificationsScreen(onBack: () -> Unit) {
    Scaffold(
        topBar = { UniGuideTopBar(title = "Notifications", onBack = onBack) },
        containerColor = Creamy
    ) { padding ->
        EmptyStateView(
            icon = Icons.Outlined.NotificationsNone,
            title = "No notifications",
            subtitle = "We'll notify you about deadline updates and new programmes.",
            modifier = Modifier.padding(padding)
        )
    }
}

@Composable
fun HelpScreen(onBack: () -> Unit) {
    Scaffold(
        topBar = { UniGuideTopBar(title = "Help & Support", onBack = onBack) },
        containerColor = Creamy
    ) { padding ->
        EmptyStateView(
            icon = Icons.Outlined.HelpOutline,
            title = "How can we help?",
            subtitle = "Support chat and FAQ documentation are coming soon.",
            modifier = Modifier.padding(padding)
        )
    }
}

@Preview(showBackground = true)
@Composable
fun NotificationsScreenPreview() {
    EduGuideTheme {
        NotificationsScreen(onBack = {})
    }
}

@Preview(showBackground = true)
@Composable
fun HelpScreenPreview() {
    EduGuideTheme {
        HelpScreen(onBack = {})
    }
}
