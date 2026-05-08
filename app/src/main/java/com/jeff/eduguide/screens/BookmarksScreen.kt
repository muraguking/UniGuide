package com.jeff.eduguide.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.jeff.eduguide.components.*
import com.jeff.eduguide.data.FakeData
import com.jeff.eduguide.ui.theme.*
import androidx.compose.ui.tooling.preview.Preview

import androidx.hilt.navigation.compose.hiltViewModel
import com.jeff.eduguide.data.programme.ProgrammeViewModel
import com.jeff.eduguide.user.UserViewModel

@Composable
fun BookmarksScreen(
    onProgrammeClick: (String) -> Unit,
    userViewModel: UserViewModel = hiltViewModel(),
    programmeViewModel: ProgrammeViewModel = hiltViewModel()
) {
    val bookmarkedProgrammes by userViewModel.bookmarkedProgrammes.collectAsState()
    val isLoading by userViewModel.isLoading.collectAsState()

    BookmarksContent(
        bookmarkedProgrammes = bookmarkedProgrammes,
        isLoading = isLoading,
        onBookmarkToggle = { userViewModel.toggleBookmark(it) },
        onProgrammeClick = onProgrammeClick
    )
}

@Composable
fun BookmarksContent(
    bookmarkedProgrammes: List<com.jeff.eduguide.models.Programme>,
    isLoading: Boolean = false,
    onBookmarkToggle: (String) -> Unit,
    onProgrammeClick: (String) -> Unit
) {
    Scaffold(
        topBar = { UniGuideTopBar(title = "My Bookmarks") },
        containerColor = Creamy
    ) { padding ->
        if (isLoading) {
            Box(modifier = Modifier.fillMaxSize().padding(padding), contentAlignment = androidx.compose.ui.Alignment.Center) {
                CircularProgressIndicator(color = DeepGreen)
            }
        } else if (bookmarkedProgrammes.isEmpty()) {
            EmptyStateView(
                icon = Icons.Outlined.BookmarkBorder,
                title = "No bookmarks yet",
                subtitle = "Save programmes you're interested in to see them here.",
                modifier = Modifier.padding(padding)
            )
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentPadding = PaddingValues(bottom = 100.dp)
            ) {
                items(bookmarkedProgrammes) { programme ->
                    ProgrammeListItem(
                        programme = programme,
                        isBookmarked = true,
                        onBookmarkToggle = { onBookmarkToggle(programme.id) },
                        onClick = { onProgrammeClick(programme.id) }
                    )
                    HorizontalDivider(color = CreamBorder, thickness = 0.5.dp, modifier = Modifier.padding(horizontal = Spacing.md))
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun BookmarksScreenPreview() {
    EduGuideTheme {
        BookmarksContent(
            bookmarkedProgrammes = FakeData.programmes.take(2),
            onBookmarkToggle = {},
            onProgrammeClick = {}
        )
    }
}
