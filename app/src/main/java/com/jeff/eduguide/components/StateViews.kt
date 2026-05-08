package com.jeff.eduguide.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jeff.eduguide.ui.theme.*
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Search

@Composable
fun EmptyStateView(
    icon: ImageVector,
    title: String,
    subtitle: String,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(Spacing.xxl),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .size(96.dp)
                .clip(RoundedCornerShape(24.dp))
                .background(LightGreen.copy(alpha = 0.3f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MidGreen,
                modifier = Modifier.size(48.dp)
            )
        }
        Spacer(modifier = Modifier.height(Spacing.md))
        Text(
            text = title,
            fontFamily = DmSerifDisplay,
            fontSize = 20.sp,
            color = InkBlack,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(Spacing.sm))
        Text(
            text = subtitle,
            fontFamily = PlusJakartaSans,
            fontSize = 14.sp,
            color = MutedText,
            textAlign = TextAlign.Center
        )
        if (actionLabel != null && onAction != null) {
            Spacer(modifier = Modifier.height(Spacing.lg))
            Button(
                onClick = onAction,
                colors = ButtonDefaults.buttonColors(containerColor = DeepGreen),
                shape = RoundedCornerShape(16.dp)
            ) {
                Text(actionLabel, color = PureWhite, fontFamily = PlusJakartaSans, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}

@Composable
fun LoadingStateView(label: String? = null, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.fillMaxWidth().padding(Spacing.xxl),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        CircularProgressIndicator(color = DeepGreen, strokeWidth = 3.dp)
        if (label != null) {
            Spacer(modifier = Modifier.height(Spacing.md))
            Text(text = label, fontFamily = PlusJakartaSans, fontSize = 14.sp, color = MutedText)
        }
    }
}

@Preview(showBackground = true)
@Composable
fun EmptyStateViewPreview() {
    EduGuideTheme {
        EmptyStateView(
            icon = Icons.Outlined.Search,
            title = "No Results Found",
            subtitle = "Try searching for a different course or university.",
            actionLabel = "Browse All",
            onAction = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
fun LoadingStateViewPreview() {
    EduGuideTheme {
        LoadingStateView(label = "Searching for courses...")
    }
}
