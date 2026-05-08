package com.jeff.eduguide.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.tooling.preview.Preview
import com.jeff.eduguide.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UniGuideTopBar(
    title: String,
    onBack: (() -> Unit)? = null,
    actions: @Composable RowScope.() -> Unit = {},
    backgroundColor: Color = Creamy,
    contentColor: Color = InkBlack
) {
    TopAppBar(
        title = {
            Text(
                text = title,
                fontFamily = PlusJakartaSans,
                fontWeight = FontWeight.SemiBold,
                fontSize = 18.sp,
                color = contentColor
            )
        },
        navigationIcon = {
            if (onBack != null) {
                IconButton(onClick = onBack) {
                    Icon(
                        imageVector = Icons.Outlined.ArrowBack,
                        contentDescription = "Back",
                        tint = contentColor
                    )
                }
            }
        },
        actions = actions,
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = backgroundColor,
            titleContentColor = contentColor
        )
    )
}

@Composable
fun SectionHeader(
    title: String,
    onSeeAll: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
    showSeeAll: Boolean = true
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = Spacing.md),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            fontFamily = DmSerifDisplay,
            fontSize = 20.sp,
            color = InkBlack
        )
        if (showSeeAll && onSeeAll != null) {
            TextButton(onClick = onSeeAll) {
                Text(
                    text = "See all",
                    fontFamily = PlusJakartaSans,
                    fontSize = 13.sp,
                    color = MidGreen,
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }
}

@Composable
fun ScoreDisplay(score: String, label: String, modifier: Modifier = Modifier) {
    Column(modifier = modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = score,
            fontFamily = JetBrainsMono,
            fontSize = 20.sp,
            fontWeight = FontWeight.Medium,
            color = DeepGreen
        )
        Text(
            text = label,
            fontFamily = PlusJakartaSans,
            fontSize = 11.sp,
            color = MutedText
        )
    }
}

@Composable
fun TierBadge(tier: com.jeff.eduguide.models.TierType, modifier: Modifier = Modifier) {
    val (label, bg, textColor) = when (tier) {
        com.jeff.eduguide.models.TierType.SAFE -> Triple("Safe", SuccessGreen.copy(alpha = 0.15f), SuccessGreen)
        com.jeff.eduguide.models.TierType.COMPETITIVE -> Triple("Competitive", WarnAmber.copy(alpha = 0.15f), WarnAmber)
        com.jeff.eduguide.models.TierType.REACH -> Triple("Reach", ErrorRed.copy(alpha = 0.15f), ErrorRed)
    }
    Box(
        modifier = modifier
            .background(bg, RoundedCornerShape(20.dp))
            .padding(horizontal = 10.dp, vertical = 4.dp)
    ) {
        Text(text = label, fontFamily = PlusJakartaSans, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = textColor)
    }
}

@Composable
fun ProfileMenuItem(
    icon: ImageVector,
    title: String,
    subtitle: String? = null,
    showBadge: Boolean = false,
    badgeText: String = "PRO",
    isLocked: Boolean = false,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
        color = Color.Transparent
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = Spacing.md, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(if (isLocked) CreamBorder else LightGreen.copy(alpha = 0.4f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = if (isLocked) MutedText else DeepGreen,
                    modifier = Modifier.size(20.dp)
                )
            }
            Spacer(modifier = Modifier.width(Spacing.md))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    fontFamily = PlusJakartaSans,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Medium,
                    color = if (isLocked) MutedText else SoftBlack
                )
                if (subtitle != null) {
                    Text(
                        text = subtitle,
                        fontFamily = PlusJakartaSans,
                        fontSize = 12.sp,
                        color = MutedText
                    )
                }
            }
            if (showBadge) {
                Surface(
                    color = DeepGreen,
                    shape = RoundedCornerShape(50.dp)
                ) {
                    Text(
                        text = badgeText,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                        fontFamily = PlusJakartaSans,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = PureWhite
                    )
                }
                Spacer(modifier = Modifier.width(Spacing.sm))
            }
            Icon(
                imageVector = if (isLocked) Icons.Outlined.Lock else Icons.Outlined.ChevronRight,
                contentDescription = null,
                tint = MutedText,
                modifier = Modifier.size(16.dp)
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun UniGuideTopBarPreview() {
    EduGuideTheme {
        UniGuideTopBar(title = "Preview Title", onBack = {})
    }
}

@Preview(showBackground = true)
@Composable
fun SectionHeaderPreview() {
    EduGuideTheme {
        SectionHeader(title = "Trending Now", onSeeAll = {})
    }
}

@Preview(showBackground = true)
@Composable
fun TierBadgePreview() {
    EduGuideTheme {
        Row(modifier = Modifier.padding(16.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            TierBadge(tier = com.jeff.eduguide.models.TierType.SAFE)
            TierBadge(tier = com.jeff.eduguide.models.TierType.COMPETITIVE)
            TierBadge(tier = com.jeff.eduguide.models.TierType.REACH)
        }
    }
}

@Preview(showBackground = true)
@Composable
fun ProfileMenuItemPreview() {
    EduGuideTheme {
        Column {
            ProfileMenuItem(
                icon = Icons.Outlined.Person,
                title = "Edit Profile",
                subtitle = "Update your personal info",
                onClick = {}
            )
            ProfileMenuItem(
                icon = Icons.Outlined.Star,
                title = "Premium Plan",
                subtitle = "Manage your subscription",
                showBadge = true,
                onClick = {}
            )
        }
    }
}
