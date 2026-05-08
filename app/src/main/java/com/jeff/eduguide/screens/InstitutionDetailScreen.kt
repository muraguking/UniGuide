package com.jeff.eduguide.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import com.jeff.eduguide.components.ProgrammeListItem
import com.jeff.eduguide.components.UniGuideTopBar
import com.jeff.eduguide.data.programme.ProgrammeViewModel
import com.jeff.eduguide.ui.theme.Creamy
import com.jeff.eduguide.ui.theme.PlusJakartaSans
import com.jeff.eduguide.ui.theme.Spacing

@Composable
fun InstitutionDetailScreen(
    institutionId: String,
    onBack: () -> Unit,
    onProgrammeClick: (String) -> Unit,
    programmeViewModel: ProgrammeViewModel = hiltViewModel()
) {
    val uiState by programmeViewModel.uiState.collectAsState()
    val programmes = uiState.programmes.filter { it.institution.equals(institutionId, ignoreCase = true) }
        .sortedByDescending { it.competitivenessScore }
    var tab by remember { mutableIntStateOf(0) }
    val tabs = listOf("Courses", "About", "Campus Life")

    Scaffold(
        topBar = { UniGuideTopBar(title = institutionId, onBack = onBack) },
        containerColor = Creamy
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding)) {
            TabRow(selectedTabIndex = tab) {
                tabs.forEachIndexed { index, title ->
                    Tab(selected = tab == index, onClick = { tab = index }, text = { Text(title) })
                }
            }
            when (tab) {
                0 -> LazyColumn(modifier = Modifier.fillMaxSize()) {
                    items(programmes) { programme ->
                        ProgrammeListItem(
                            programme = programme,
                            isBookmarked = false,
                            onBookmarkToggle = {},
                            onClick = { onProgrammeClick(programme.id) }
                        )
                    }
                }
                1 -> Column(modifier = Modifier.padding(Spacing.md), verticalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                    Text("Location: Kenya", fontFamily = PlusJakartaSans)
                    Text("This institution offers a wide range of competitive programmes and student support services.", fontFamily = PlusJakartaSans)
                }
                else -> Column(modifier = Modifier.padding(Spacing.md)) {
                    Text("Campus life content coming soon.", fontFamily = PlusJakartaSans)
                }
            }
        }
    }
}
