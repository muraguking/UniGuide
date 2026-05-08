package com.jeff.eduguide.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.lazy.grid.*
import com.valentinilk.shimmer.shimmer
import com.jeff.eduguide.components.*
import com.jeff.eduguide.ui.theme.*
import androidx.compose.ui.tooling.preview.Preview
import androidx.hilt.navigation.compose.hiltViewModel
import com.jeff.eduguide.user.UserViewModel
import com.jeff.eduguide.data.programme.ProgrammeViewModel
import com.jeff.eduguide.models.*

private data class CategoryItem(
    val category: CourseCategory,
    val icon: ImageVector,
    val color: Color
)

private val categories = listOf(
    CategoryItem(CourseCategory.MEDICINE_HEALTH, Icons.Outlined.HealthAndSafety, CategoryMedicine),
    CategoryItem(CourseCategory.ENGINEERING_TECH, Icons.Outlined.Construction, CategoryEngineering),
    CategoryItem(CourseCategory.BUSINESS_ECONOMICS, Icons.Outlined.TrendingUp, CategoryBusiness),
    CategoryItem(CourseCategory.LAW_SOCIAL, Icons.Outlined.Gavel, CategoryLaw),
    CategoryItem(CourseCategory.EDUCATION, Icons.Outlined.School, CategoryEducation),
    CategoryItem(CourseCategory.AGRICULTURE_ENV, Icons.Outlined.Nature, CategoryAgriculture)
)

@Composable
fun HomeScreen(
    onNotifications: () -> Unit,
    onSearch: () -> Unit,
    onCategoryClick: (CourseCategory) -> Unit,
    onInternationalUniversitiesClick: () -> Unit,
    onInstitutionClick: (String) -> Unit,
    onProgrammeClick: (String) -> Unit,
    onSeeAllProgrammes: () -> Unit,
    onSubscribe: () -> Unit,
    userViewModel: UserViewModel = hiltViewModel(),
    programmeViewModel: ProgrammeViewModel = hiltViewModel()
) {
    val userProfile by userViewModel.userProfile.collectAsState()
    val uiState by programmeViewModel.uiState.collectAsState()

    HomeScreenContent(
        userProfile = userProfile,
        uiState = uiState,
        onNotifications = onNotifications,
        onSearch = onSearch,
        onCategoryClick = onCategoryClick,
        onInternationalUniversitiesClick = onInternationalUniversitiesClick,
        onInstitutionClick = onInstitutionClick,
        onProgrammeClick = onProgrammeClick,
        onSeeAllProgrammes = onSeeAllProgrammes,
        onSubscribe = onSubscribe
    )
}

/**
 * A stateless version of the HomeScreen that takes state parameters directly.
 * This resolves render issues in Previews since ViewModels cannot be instantiated there.
 */
@Composable
fun HomeScreenContent(
    userProfile: UserProfile?,
    uiState: ProgrammeViewModel.ProgrammeUiState,
    onNotifications: () -> Unit,
    onSearch: () -> Unit,
    onCategoryClick: (CourseCategory) -> Unit,
    onInternationalUniversitiesClick: () -> Unit,
    onInstitutionClick: (String) -> Unit,
    onProgrammeClick: (String) -> Unit,
    onSeeAllProgrammes: () -> Unit,
    onSubscribe: () -> Unit
) {
    var visible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { visible = true }
    
    val trendingProgrammes = uiState.trendingProgrammes

    if (userProfile == null) {
        Column(modifier = Modifier.fillMaxSize().padding(Spacing.md), verticalArrangement = Arrangement.spacedBy(Spacing.md)) {
            repeat(6) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(80.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(PureWhite)
                        .shimmer()
                )
            }
        }
        return
    }

    val user = userProfile
    val isSubscribed = user.subscriptionTier != SubscriptionTier.EXPLORER
    val meanGradePoints = mapOf("A" to 12.0, "A-" to 11.0, "B+" to 10.0, "B" to 9.0, "B-" to 8.0, "C+" to 7.0, "C" to 6.0, "C-" to 5.0, "D+" to 4.0, "D" to 3.0, "D-" to 2.0, "E" to 1.0)[user.meanGrade] ?: 0.0
    val qualifiedProgrammes = trendingProgrammes.filter { it.minimumClusterPoints <= meanGradePoints }.take(10)


    AnimatedVisibility(visible = visible, enter = fadeIn(tween(350)) + slideInVertically(tween(350)) { it / 10 }) {
        LazyColumn(
            modifier = Modifier.fillMaxSize().background(Creamy),
            contentPadding = PaddingValues(bottom = 100.dp)
        ) {
            // ── Hero Header ──────────────────────────────────
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(DeepGreen, RoundedCornerShape(bottomStart = 28.dp, bottomEnd = 28.dp))
                        .padding(Spacing.md)
                ) {
                    Column {
                        // Top bar
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Outlined.AutoAwesome, null, tint = LightGreen, modifier = Modifier.size(22.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("UniGuide", fontFamily = DmSerifDisplay, fontSize = 18.sp, color = PureWhite)
                            }
                            IconButton(onClick = onNotifications) {
                                Icon(Icons.Outlined.Notifications, "Notifications", tint = PureWhite)
                            }
                        }
                        Spacer(modifier = Modifier.height(Spacing.md))
                        Text("Good morning, ${user.name.split(" ").first()} 👋", fontFamily = DmSerifDisplay, fontSize = 22.sp, color = PureWhite, lineHeight = 28.sp)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text("Your KCSE grade: ${user.meanGrade} · ${user.kcseYear}", fontFamily = PlusJakartaSans, fontSize = 14.sp, color = PureWhite.copy(alpha = 0.8f))
                        Spacer(modifier = Modifier.height(Spacing.md))
                        // Search bar
                        Surface(onClick = onSearch, shape = RoundedCornerShape(50.dp), color = PureWhite, modifier = Modifier.fillMaxWidth()) {
                            Row(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Outlined.Search, null, tint = MutedText, modifier = Modifier.size(20.dp))
                                Spacer(modifier = Modifier.width(Spacing.sm))
                                Text("Search programmes or institutions…", fontFamily = PlusJakartaSans, fontSize = 14.sp, color = MutedText)
                            }
                        }
                        Spacer(modifier = Modifier.height(Spacing.md))
                    }
                }
            }

            // ── Quick Stats ───────────────────────────────────
            item {
                val totalProgrammes = uiState.stats["totalProgrammes"]?.toString() ?: "..."
                val totalInstitutions = uiState.stats["totalInstitutions"]?.toString() ?: "..."
                Row(modifier = Modifier.fillMaxWidth().padding(Spacing.md), horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                    listOf(Triple(totalProgrammes, "Programmes", JetBrainsMono), Triple(totalInstitutions, "Institutions", JetBrainsMono), Triple("10 Yrs", "Data", JetBrainsMono))
                        .forEach { (num, label, _) ->
                            Surface(modifier = Modifier.weight(1f), shape = RoundedCornerShape(16.dp), color = PureWhite, shadowElevation = 2.dp) {
                                Column(modifier = Modifier.padding(Spacing.md), horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(num, fontFamily = JetBrainsMono, fontSize = 18.sp, fontWeight = FontWeight.Medium, color = DeepGreen)
                                    Text(label, fontFamily = PlusJakartaSans, fontSize = 11.sp, color = MutedText, textAlign = TextAlign.Center)
                                }
                            }
                        }
                }
            }

            // ── AI Match Card ─────────────────────────────────
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = Spacing.md),
                    shape = RoundedCornerShape(20.dp),
                    color = LightGreen.copy(alpha = 0.5f)
                ) {
                    Row(modifier = Modifier.padding(Spacing.md), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Outlined.AutoAwesome, null, tint = DeepGreen, modifier = Modifier.size(36.dp))
                        Spacer(modifier = Modifier.width(Spacing.md))
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Complete your AI interview", fontFamily = PlusJakartaSans, fontWeight = FontWeight.SemiBold, fontSize = 14.sp, color = DeepGreen)
                            Text("See your top programme matches", fontFamily = PlusJakartaSans, fontSize = 12.sp, color = MidGreen)
                        }
                        TextButton(onClick = onSubscribe) {
                            Text("Start →", color = DeepGreen, fontFamily = PlusJakartaSans, fontWeight = FontWeight.Bold)
                        }
                    }
                }
                Spacer(modifier = Modifier.height(Spacing.lg))
            }

            // ── Trending Programmes ───────────────────────────
            item { SectionHeader("Courses You Qualify For") }
            item {
                if (qualifiedProgrammes.isEmpty()) {
                    Surface(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = Spacing.md),
                        shape = RoundedCornerShape(16.dp),
                        color = PureWhite
                    ) {
                        Text(
                            "Complete your KCSE profile to see personalised recommendations →",
                            modifier = Modifier.padding(Spacing.md),
                            fontFamily = PlusJakartaSans,
                            color = MutedText
                        )
                    }
                } else {
                    LazyRow(contentPadding = PaddingValues(horizontal = Spacing.md, vertical = Spacing.sm), horizontalArrangement = Arrangement.spacedBy(Spacing.md)) {
                        items(qualifiedProgrammes) { p ->
                            ProgrammeCardSmall(programme = p, onClick = { onProgrammeClick(p.id) })
                        }
                    }
                }
            }
            // ── Trending Programmes ───────────────────────────
            item { SectionHeader("Trending Programmes", onSeeAll = onSeeAllProgrammes) }
            item {
                LazyRow(contentPadding = PaddingValues(horizontal = Spacing.md, vertical = Spacing.sm), horizontalArrangement = Arrangement.spacedBy(Spacing.md)) {
                    items(trendingProgrammes.take(6)) { p ->
                        ProgrammeCardSmall(programme = p, onClick = { onProgrammeClick(p.id) })
                    }
                }
                Spacer(modifier = Modifier.height(Spacing.lg))
            }

            // ── Browse by Category ────────────────────────────
            item { SectionHeader("Browse by Category") }
            item {
                LazyVerticalGrid(
                    columns = androidx.compose.foundation.lazy.grid.GridCells.Fixed(3),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(200.dp)
                        .padding(horizontal = Spacing.md),
                    horizontalArrangement = Arrangement.spacedBy(Spacing.sm),
                    verticalArrangement = Arrangement.spacedBy(Spacing.sm),
                    userScrollEnabled = false
                ) {
                    items(categories.size) { i ->
                        val cat = categories[i]
                        Surface(
                            onClick = { onCategoryClick(cat.category) },
                            shape = RoundedCornerShape(16.dp),
                            color = PureWhite,
                            shadowElevation = 2.dp
                        ) {
                            Column(modifier = Modifier.padding(Spacing.sm), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                                Icon(cat.icon, null, tint = cat.color, modifier = Modifier.size(22.dp))
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(cat.category.displayName, fontFamily = PlusJakartaSans, fontSize = 10.sp, color = SoftBlack, textAlign = TextAlign.Center, lineHeight = 14.sp)
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(Spacing.lg))
            }

            // ── Top Institutions ──────────────────────────────
            item { SectionHeader("Top Institutions") }
            item {
                val topInstitutions = trendingProgrammes
                    .map { it.institution to it.institutionCode }
                    .distinct()
                    .take(6)
                
                LazyRow(contentPadding = PaddingValues(horizontal = Spacing.md, vertical = Spacing.sm), horizontalArrangement = Arrangement.spacedBy(Spacing.md)) {
                    items(topInstitutions) { (name, code) ->
                        Surface(
                            onClick = { onInstitutionClick(name) },
                            shape = RoundedCornerShape(16.dp),
                            color = PureWhite,
                            shadowElevation = 2.dp,
                            modifier = Modifier.width(160.dp).height(185.dp)
                        ) {
                            Column(modifier = Modifier.padding(Spacing.md), horizontalAlignment = Alignment.CenterHorizontally) {
                                Box(
                                    modifier = Modifier.size(48.dp).clip(CircleShape).background(DeepGreen),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(name.take(2).uppercase(), color = PureWhite, fontFamily = PlusJakartaSans, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                }
                                Spacer(modifier = Modifier.height(Spacing.sm))
                                Text(name, fontFamily = PlusJakartaSans, fontSize = 11.sp, color = InkBlack, textAlign = TextAlign.Center, maxLines = 2, lineHeight = 14.sp)
                                Spacer(modifier = Modifier.height(4.dp))
                                Box(modifier = Modifier.background(LightGreen, RoundedCornerShape(20.dp)).padding(horizontal = 6.dp, vertical = 2.dp)) {
                                    Text(code.takeIf { it.isNotBlank() } ?: "Univ", fontFamily = PlusJakartaSans, fontSize = 10.sp, color = DeepGreen)
                                }
                            }
                        }
                    }
                }
            }

            item {
                Spacer(modifier = Modifier.height(Spacing.md))
                Surface(
                    onClick = onInternationalUniversitiesClick,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = Spacing.md),
                    shape = RoundedCornerShape(16.dp),
                    color = PureWhite,
                    shadowElevation = 2.dp
                ) {
                    Text(
                        text = "🌍 International Universities — Coming Soon",
                        fontFamily = PlusJakartaSans,
                        fontWeight = FontWeight.SemiBold,
                        color = DeepGreen,
                        modifier = Modifier.padding(Spacing.md)
                    )
                }
            }

        }
    }
}

@Preview(showBackground = true)
@Composable
fun HomeScreenPreview() {
    EduGuideTheme {
        HomeScreenContent(
            userProfile = UserProfile(
                name = "Jeff Muragu",
                meanGrade = "A-",
                kcseYear = 2023,
                subscriptionTier = SubscriptionTier.EXPLORER
            ),
            uiState = ProgrammeViewModel.ProgrammeUiState(
                trendingProgrammes = listOf(
                    Programme(id = "1", name = "Computer Science", institution = "University of Nairobi", institutionCode = "UON", minimumClusterPoints = 10.0),
                    Programme(id = "2", name = "Medicine", institution = "Kenyatta University", institutionCode = "KU", minimumClusterPoints = 12.0)
                ),
                stats = mapOf("totalProgrammes" to 1240, "totalInstitutions" to 68)
            ),
            onNotifications = {},
            onSearch = {},
            onCategoryClick = {},
            onInternationalUniversitiesClick = {},
            onInstitutionClick = {},
            onProgrammeClick = {},
            onSeeAllProgrammes = {},
            onSubscribe = {}
        )
    }
}
