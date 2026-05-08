package com.jeff.eduguide.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jeff.eduguide.BuildConfig
import com.jeff.eduguide.components.UniGuideTopBar
import com.jeff.eduguide.ui.theme.Creamy
import com.jeff.eduguide.ui.theme.DeepGreen
import com.jeff.eduguide.ui.theme.PlusJakartaSans
import com.jeff.eduguide.ui.theme.Spacing

@Composable
fun AboutScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    Scaffold(
        topBar = {
            UniGuideTopBar(
                title = "About UniGuide",
                onBack = onBack,
                actions = {
                    IconButton(onClick = {
                        val intent = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(Intent.EXTRA_TEXT, "About UniGuide - Available on the UniGuide app")
                        }
                        context.startActivity(Intent.createChooser(intent, "Share via"))
                    }) {
                        Icon(Icons.Outlined.Share, contentDescription = "Share")
                    }
                }
            )
        },
        containerColor = Creamy
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(Spacing.md),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Outlined.Info, contentDescription = null, tint = DeepGreen)
                    Text(
                        text = "UniGuide v${BuildConfig.VERSION_NAME}",
                        fontFamily = PlusJakartaSans,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 18.sp,
                        modifier = Modifier.padding(start = 8.dp)
                    )
                }
            }
            item {
                Text(
                    text = "Empowering Kenyan students to make informed university and career choices through data and AI.",
                    fontFamily = PlusJakartaSans
                )
            }
            item { SectionText("What We Do", "UniGuide helps learners discover university programmes, compare cut-off trends, and shortlist realistic options aligned to KCSE performance.") }
            item { SectionText("AI Guidance", "Our AI assistant explains admission competitiveness, career paths, and alternatives using Kenya-specific context and KUCCPS terminology.") }
            item { SectionText("Planning Tools", "Students can bookmark courses, build personal course lists, and track decisions in one place before making final KUCCPS choices.") }
            item { SectionText("Our Data", "Cut-off points are sourced from official KUCCPS releases and updated annually.") }
            item {
                Text(
                    text = "Contact: support@uniguide.co.ke",
                    fontFamily = PlusJakartaSans,
                    color = DeepGreen,
                    textDecoration = TextDecoration.Underline,
                    modifier = Modifier
                        .padding(top = 4.dp)
                        .clickable {
                            val intent = Intent(Intent.ACTION_SENDTO).apply {
                                data = Uri.parse("mailto:support@uniguide.co.ke")
                            }
                            context.startActivity(intent)
                        }
                )
            }
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(16.dp), modifier = Modifier.fillMaxWidth()) {
                    listOf(
                        "Instagram" to "https://instagram.com",
                        "Twitter/X" to "https://x.com",
                        "LinkedIn" to "https://linkedin.com",
                        "TikTok" to "https://tiktok.com"
                    ).forEach { (label, url) ->
                        Text(
                            text = label,
                            color = DeepGreen,
                            textDecoration = TextDecoration.Underline,
                            fontFamily = PlusJakartaSans,
                            modifier = Modifier
                                .padding(vertical = 6.dp)
                                .clickable {
                                    context.startActivity(
                                        Intent(Intent.ACTION_VIEW, Uri.parse(url))
                                    )
                                }
                        )
                    }
                }
            }
            item {
                Text(
                    text = "Powered by Firebase",
                    style = MaterialTheme.typography.bodySmall,
                    fontFamily = PlusJakartaSans
                )
            }
        }
    }
}

@Composable
fun TermsOfServiceScreen(onBack: () -> Unit) {
    StaticLegalScreen(
        title = "Terms of Service",
        lastUpdated = "Last Updated: 2026-05-07",
        sections = listOf(
            "Acceptance of Terms",
            "Use of Service",
            "User Accounts",
            "Prohibited Activities",
            "Intellectual Property",
            "Disclaimer of Warranties",
            "Limitation of Liability",
            "Changes to Terms",
            "Governing Law (Kenya)",
            "Contact"
        ),
        onBack = onBack
    )
}

@Composable
fun PrivacyPolicyScreen(onBack: () -> Unit) {
    StaticLegalScreen(
        title = "Privacy Policy",
        lastUpdated = "Last Updated: 2026-05-07",
        sections = listOf(
            "Information We Collect",
            "How We Use It",
            "Firebase as Data Processor",
            "Data Sharing",
            "Your Rights",
            "Data Security",
            "Cookies & Analytics",
            "Changes to Policy",
            "Compliance with Kenya Data Protection Act 2019",
            "Contact"
        ),
        onBack = onBack
    )
}

@Composable
private fun StaticLegalScreen(
    title: String,
    lastUpdated: String,
    sections: List<String>,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    Scaffold(
        topBar = {
            UniGuideTopBar(
                title = title,
                onBack = onBack,
                actions = {
                    IconButton(onClick = {
                        val intent = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(Intent.EXTRA_TEXT, "$title - Available on the UniGuide app")
                        }
                        context.startActivity(Intent.createChooser(intent, "Share via"))
                    }) {
                        Icon(Icons.Outlined.Share, contentDescription = "Share")
                    }
                }
            )
        },
        containerColor = Creamy
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(Spacing.md),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Text(text = lastUpdated, fontFamily = PlusJakartaSans, fontWeight = FontWeight.Medium)
            }
            items(sections) { section ->
                SectionText(section, "This section describes how UniGuide handles $section in a clear, user-friendly way for students using the platform.")
            }
        }
    }
}

@Composable
private fun SectionText(title: String, body: String) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(text = title, fontFamily = PlusJakartaSans, fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
        Text(text = body, fontFamily = PlusJakartaSans)
    }
}
