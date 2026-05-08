package com.jeff.eduguide.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jeff.eduguide.models.Programme
import com.jeff.eduguide.models.TierType
import com.jeff.eduguide.ui.theme.*
import androidx.compose.ui.tooling.preview.Preview
import com.jeff.eduguide.data.FakeData

private val categoryColors = mapOf(
    "Medicine & Health" to CategoryMedicine,
    "Medicine" to CategoryMedicine,
    "Engineering & Tech" to CategoryEngineering,
    "Engineering" to CategoryEngineering,
    "Business & Economics" to CategoryBusiness,
    "Business" to CategoryBusiness,
    "Law & Social Sciences" to CategoryLaw,
    "Law" to CategoryLaw,
    "Education" to CategoryEducation,
    "Agriculture & Environment" to CategoryAgriculture,
    "Agriculture" to CategoryAgriculture,
    "Sciences" to MidGreen
)

@Composable
fun ProgrammeCardSmall(
    programme: Programme,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val stripColor = categoryColors[programme.category] ?: DeepGreen
    Surface(
        onClick = onClick,
        modifier = modifier.size(width = 180.dp, height = 220.dp),
        shape = RoundedCornerShape(20.dp),
        color = PureWhite,
        shadowElevation = 4.dp,
        tonalElevation = 0.dp
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Category strip
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .background(stripColor)
            )
            Column(modifier = Modifier.padding(Spacing.md).fillMaxSize(), verticalArrangement = Arrangement.SpaceBetween) {
                Column {
                    Text(
                        text = programme.name,
                        fontFamily = PlusJakartaSans,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 13.sp,
                        color = InkBlack,
                        maxLines = 3,
                        overflow = TextOverflow.Ellipsis,
                        lineHeight = 18.sp
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = programme.institution,
                        fontFamily = PlusJakartaSans,
                        fontSize = 11.sp,
                        color = MutedText,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Column {
                    // Score badge
                    Box(
                        modifier = Modifier
                            .background(LightGreen, RoundedCornerShape(20.dp))
                            .padding(horizontal = 8.dp, vertical = 3.dp)
                    ) {
                        Text(
                            text = programme.cutoff2023.toString(),
                            fontFamily = JetBrainsMono,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            color = DeepGreen
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    TierBadge(tier = programme.tier)
                }
            }
        }
    }
}

@Composable
fun ProgrammeListItem(
    programme: Programme,
    isBookmarked: Boolean = false,
    onBookmarkToggle: () -> Unit = {},
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val dotColor = categoryColors[programme.category] ?: DeepGreen
    Surface(
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
        color = Color.Transparent
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = Spacing.md, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Category dot
            Box(
                modifier = Modifier
                    .size(10.dp)
                    .clip(RoundedCornerShape(50))
                    .background(dotColor)
            )
            Spacer(modifier = Modifier.width(Spacing.md))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = programme.name,
                    fontFamily = PlusJakartaSans,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 15.sp,
                    color = InkBlack,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(text = programme.institution, fontFamily = PlusJakartaSans, fontSize = 12.sp, color = MutedText)
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = programme.cutoff2023.toString(),
                    fontFamily = JetBrainsMono,
                    fontSize = 13.sp,
                    color = DeepGreen,
                    fontWeight = FontWeight.Medium
                )
            }
            Spacer(modifier = Modifier.width(Spacing.sm))
            IconButton(onClick = onBookmarkToggle) {
                Icon(
                    imageVector = if (isBookmarked) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                    contentDescription = "Bookmark",
                    tint = if (isBookmarked) DeepGreen else MutedText
                )
            }
        }
    }
}

@Composable
fun ConsultantCard(
    consultant: com.jeff.eduguide.models.Consultant,
    onBook: () -> Unit,
    modifier: Modifier = Modifier
) {
    val initials = consultant.initials
    val avatarColors = listOf(
        Color(0xFF2D6A4F), Color(0xFF1A3C2E), Color(0xFF4A7C59), Color(0xFF3B6E52)
    )
    val avatarColor = avatarColors[consultant.id.hashCode().mod(avatarColors.size).coerceAtLeast(0)]

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = PureWhite,
        shadowElevation = 3.dp
    ) {
        Column(modifier = Modifier.padding(Spacing.md)) {
            Row(verticalAlignment = Alignment.Top) {
                // Avatar
                Box(
                    modifier = Modifier
                        .size(52.dp)
                        .clip(RoundedCornerShape(50))
                        .background(avatarColor),
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = initials, color = PureWhite, fontFamily = PlusJakartaSans, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                }
                Spacer(modifier = Modifier.width(Spacing.md))
                Column(modifier = Modifier.weight(1f)) {
                    Text(text = consultant.name, fontFamily = PlusJakartaSans, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = InkBlack)
                    Text(text = consultant.role, fontFamily = PlusJakartaSans, fontSize = 12.sp, color = MutedText)
                }
            }
            Spacer(modifier = Modifier.height(Spacing.sm))
            // Specialties
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                consultant.specialties.take(2).forEach { s ->
                    Box(modifier = Modifier.background(LightGreen, RoundedCornerShape(20.dp)).padding(horizontal = 8.dp, vertical = 3.dp)) {
                        Text(text = s, fontFamily = PlusJakartaSans, fontSize = 11.sp, color = DeepGreen)
                    }
                }
            }
            Spacer(modifier = Modifier.height(Spacing.sm))
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                Column {
                    Text(text = "⭐ ${consultant.rating} (${consultant.reviewCount} reviews)", fontFamily = PlusJakartaSans, fontSize = 12.sp, color = SoftBlack)
                    Spacer(modifier = Modifier.height(2.dp))
                    val isAvailableToday = consultant.availability == "Available Today"
                    Text(
                        text = consultant.availability,
                        fontFamily = PlusJakartaSans,
                        fontSize = 12.sp,
                        color = if (isAvailableToday) SuccessGreen else WarnAmber,
                        fontWeight = FontWeight.Medium
                    )
                }
                OutlinedButton(
                    onClick = onBook,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, DeepGreen)
                ) {
                    Text("Book", color = DeepGreen, fontFamily = PlusJakartaSans, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}

@Composable
fun ShimmerEffect(modifier: Modifier = Modifier) {
    val transition = rememberInfiniteTransition(label = "shimmer")
    val shimmerX by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1000f,
        animationSpec = infiniteRepeatable(tween(1200, easing = LinearEasing)),
        label = "shimmerX"
    )
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(
                Brush.linearGradient(
                    colors = listOf(
                        CreamBorder.copy(alpha = 0.6f),
                        PureWhite.copy(alpha = 0.9f),
                        CreamBorder.copy(alpha = 0.6f)
                    ),
                    start = Offset(shimmerX - 300f, 0f),
                    end = Offset(shimmerX, 0f)
                )
            )
    )
}

@Preview(showBackground = true)
@Composable
fun ProgrammeCardSmallPreview() {
    EduGuideTheme {
        Box(modifier = Modifier.padding(16.dp)) {
            ProgrammeCardSmall(programme = FakeData.programmes[0], onClick = {})
        }
    }
}

@Preview(showBackground = true)
@Composable
fun ProgrammeListItemPreview() {
    EduGuideTheme {
        Box(modifier = Modifier.padding(16.dp)) {
            ProgrammeListItem(programme = FakeData.programmes[0], onClick = {})
        }
    }
}

@Preview(showBackground = true)
@Composable
fun ConsultantCardPreview() {
    EduGuideTheme {
        Box(modifier = Modifier.padding(16.dp)) {
            ConsultantCard(consultant = FakeData.consultants[0], onBook = {})
        }
    }
}
