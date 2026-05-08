package com.jeff.eduguide.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jeff.eduguide.components.*
import com.jeff.eduguide.data.FakeData
import com.jeff.eduguide.models.Programme
import com.jeff.eduguide.ui.theme.*
import androidx.compose.ui.tooling.preview.Preview

import androidx.hilt.navigation.compose.hiltViewModel
import com.jeff.eduguide.data.programme.ProgrammeViewModel
import com.jeff.eduguide.models.CourseCategory
import com.jeff.eduguide.user.UserViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExploreScreen(
    initialCategory: String?,
    onProgrammeClick: (String) -> Unit,
    onBack: () -> Unit,
    programmeViewModel: ProgrammeViewModel = hiltViewModel(),
    userViewModel: UserViewModel = hiltViewModel()
) {
    val searchQuery by programmeViewModel.searchQuery.collectAsState()
    val selectedFilter by programmeViewModel.selectedCategory.collectAsState()
    
    val filtered by programmeViewModel.filteredProgrammes.collectAsState()
    val bookmarkedIds by userViewModel.bookmarkedProgrammeIds.collectAsState()

    LaunchedEffect(initialCategory) {
        CourseCategory.fromFirestoreValue(initialCategory)?.let { category ->
            programmeViewModel.onCategorySelected(category.legacyFilterValue)
        }
    }

    ExploreContent(
        searchQuery = searchQuery,
        selectedFilter = selectedFilter,
        filteredProgrammes = filtered,
        bookmarkedIds = bookmarkedIds,
        onSearchQueryChange = programmeViewModel::onSearchQueryChange,
        onCategorySelected = programmeViewModel::onCategorySelected,
        onProgrammeClick = onProgrammeClick,
        onBookmarkToggle = userViewModel::toggleBookmark,
        onBack = onBack
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExploreContent(
    searchQuery: String,
    selectedFilter: String,
    filteredProgrammes: List<Programme>,
    bookmarkedIds: Set<String>,
    onSearchQueryChange: (String) -> Unit,
    onCategorySelected: (String) -> Unit,
    onProgrammeClick: (String) -> Unit,
    onBookmarkToggle: (String) -> Unit,
    onBack: () -> Unit
) {
    val filters = listOf("All", "Medicine", "Engineering", "Law", "Business", "Education", "Agriculture", "Sciences")
    var showFilterSheet by remember { mutableStateOf(false) }
    var cutoffRange by remember { mutableStateOf(0f..100f) }
    var sortBy by remember { mutableStateOf("Most Competitive") }

    Scaffold(
        topBar = {
            Column {
                UniGuideTopBar(
                    title = "Explore",
                    onBack = onBack,
                    actions = {
                        IconButton(onClick = { showFilterSheet = true }) {
                            BadgedBox(
                                badge = {
                                    if (cutoffRange != (0f..100f) || sortBy != "Most Competitive") {
                                        Badge { Text("1") }
                                    }
                                }
                            ) {
                                Icon(Icons.Outlined.FilterList, "Filter", tint = InkBlack)
                            }
                        }
                    }
                )
                // Search bar
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = onSearchQueryChange,
                    placeholder = { Text("Search programmes or institutions…", fontFamily = PlusJakartaSans, fontSize = 14.sp) },
                    leadingIcon = { Icon(Icons.Outlined.Search, null, tint = MutedText) },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) IconButton(onClick = { onSearchQueryChange("") }) {
                            Icon(Icons.Outlined.Clear, null, tint = MutedText)
                        }
                    },
                    modifier = Modifier.fillMaxWidth().padding(horizontal = Spacing.md).padding(bottom = Spacing.sm),
                    shape = RoundedCornerShape(50.dp),
                    colors = uniGuideTextFieldColors(),
                    singleLine = true
                )
                // Filter chips
                ScrollableTabRow(
                    selectedTabIndex = filters.indexOf(selectedFilter).coerceAtLeast(0),
                    edgePadding = Spacing.md,
                    containerColor = Creamy,
                    contentColor = DeepGreen,
                    indicator = {},
                    divider = {}
                ) {
                    filters.forEach { f ->
                        val isSelected = f == selectedFilter
                        FilterChip(
                            selected = isSelected,
                            onClick = { onCategorySelected(f) },
                            label = { Text(f, fontFamily = PlusJakartaSans, fontSize = 13.sp, fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal) },
                            modifier = Modifier.padding(end = 6.dp),
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = LightGreen,
                                selectedLabelColor = DeepGreen,
                                containerColor = PureWhite,
                                labelColor = SoftBlack
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true, selected = isSelected,
                                selectedBorderColor = MidGreen,
                                borderColor = CreamBorder
                            )
                        )
                    }
                }
                Spacer(modifier = Modifier.height(Spacing.sm))
            }
        },
        containerColor = Creamy
    ) { padding ->
        val displayList = filteredProgrammes
            .filter { it.cutoff2023 in cutoffRange.start.toDouble()..cutoffRange.endInclusive.toDouble() }
            .let { list ->
                when (sortBy) {
                    "Cut-off High→Low" -> list.sortedByDescending { it.cutoff2023 }
                    "Cut-off Low→High" -> list.sortedBy { it.cutoff2023 }
                    "Name A–Z" -> list.sortedBy { it.name }
                    else -> list.sortedByDescending { it.cutoff2023 }
                }
            }
        if (displayList.isEmpty()) {
            EmptyStateView(
                icon = Icons.Outlined.SearchOff,
                title = "No programmes found",
                subtitle = "Try a different search or filter",
                modifier = Modifier.padding(padding)
            )
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(padding),
                contentPadding = PaddingValues(bottom = 100.dp)
            ) {
                item {
                    Text(
                        "Showing ${displayList.size} programmes",
                        fontFamily = PlusJakartaSans,
                        fontSize = 12.sp,
                        color = MutedText,
                        modifier = Modifier.padding(horizontal = Spacing.md, vertical = Spacing.sm)
                    )
                }
                items(displayList) { programme ->
                    ProgrammeListItem(
                        programme = programme,
                        isBookmarked = bookmarkedIds.contains(programme.id),
                        onBookmarkToggle = {
                            onBookmarkToggle(programme.id)
                        },
                        onClick = { onProgrammeClick(programme.id) }
                    )
                    HorizontalDivider(color = CreamBorder, thickness = 0.5.dp, modifier = Modifier.padding(horizontal = Spacing.md))
                }
            }
        }

        if (showFilterSheet) {
            ModalBottomSheet(onDismissRequest = { showFilterSheet = false }) {
                Column(modifier = Modifier.padding(Spacing.md), verticalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                    Text("Cut-off Range", fontFamily = PlusJakartaSans, fontWeight = FontWeight.SemiBold)
                    RangeSlider(
                        value = cutoffRange,
                        onValueChange = { cutoffRange = it },
                        valueRange = 0f..100f
                    )
                    Text("Sort By", fontFamily = PlusJakartaSans, fontWeight = FontWeight.SemiBold)
                    listOf("Most Competitive", "Least Competitive", "Cut-off High→Low", "Cut-off Low→High", "Name A–Z").forEach { option ->
                        Row(
                            modifier = Modifier.fillMaxWidth().clickable { sortBy = option },
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(option, fontFamily = PlusJakartaSans)
                            if (sortBy == option) Icon(Icons.Outlined.Check, contentDescription = null)
                        }
                    }
                    Button(onClick = { showFilterSheet = false }, modifier = Modifier.fillMaxWidth()) { Text("Apply Filters") }
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun ExploreScreenPreview() {
    EduGuideTheme {
        ExploreContent(
            searchQuery = "",
            selectedFilter = "All",
            filteredProgrammes = FakeData.programmes,
            bookmarkedIds = emptySet(),
            onSearchQueryChange = {},
            onCategorySelected = {},
            onProgrammeClick = {},
            onBookmarkToggle = {},
            onBack = {}
        )
    }
}
