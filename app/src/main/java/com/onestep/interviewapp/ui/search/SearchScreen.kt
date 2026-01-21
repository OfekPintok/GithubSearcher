package com.onestep.interviewapp.ui.search

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.koin.androidx.compose.koinViewModel
import com.onestep.interviewapp.domain.model.Owner
import com.onestep.interviewapp.domain.model.Repository
import com.onestep.interviewapp.ui.components.ErrorView
import com.onestep.interviewapp.ui.components.LoadingView
import com.onestep.interviewapp.ui.search.components.EmptyState
import com.onestep.interviewapp.ui.search.components.RepositoryListItem
import com.onestep.interviewapp.ui.search.components.SearchBar
import com.onestep.interviewapp.ui.theme.InterviewAppTheme

@Composable
fun SearchScreen(
    onRepositoryClick: (Long, String, String) -> Unit,
    viewModel: SearchViewModel = koinViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    SearchScreenContent(
        uiState = uiState,
        onRepositoryClick = onRepositoryClick,
        onSearch = { query -> viewModel.search(query) },
        onRefresh = { viewModel.refresh() }
    )
}

// Stateless version for previews
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SearchScreenContent(
    uiState: SearchUiState,
    onRepositoryClick: (Long, String, String) -> Unit,
    onSearch: (String) -> Unit,
    onRefresh: () -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("GitHub Repo Explorer") },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                ),
                actions = {
                    if (uiState is SearchUiState.Success) {
                        IconButton(onClick = onRefresh) {
                            Icon(
                                imageVector = Icons.Default.Refresh,
                                contentDescription = "Refresh"
                            )
                        }
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            SearchBar(onSearch = onSearch)

            when (val state = uiState) {
                is SearchUiState.Initial -> {
                    EmptyState()
                }
                is SearchUiState.Loading -> {
                    LoadingView()
                }
                is SearchUiState.Empty -> {
                    EmptyState()
                }
                is SearchUiState.Success -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize()
                    ) {
                        items(state.repositories, key = { it.id }) { repository ->
                            RepositoryListItem(
                                repository = repository,
                                onClick = {
                                    val parts = repository.fullName.split("/")
                                    if (parts.size == 2) {
                                        onRepositoryClick(
                                            repository.id,
                                            parts[0],
                                            parts[1]
                                        )
                                    }
                                }
                            )
                        }
                    }
                }
                is SearchUiState.Error -> {
                    ErrorView(
                        message = state.message,
                        onRetry = onRefresh
                    )
                }
            }
        }
    }
}

// Preview data
private val sampleRepositories = listOf(
    Repository(
        id = 1,
        name = "kotlin",
        fullName = "JetBrains/kotlin",
        description = "The Kotlin Programming Language",
        stars = 45000,
        forks = 5600,
        openIssues = 180,
        language = "Kotlin",
        updatedAt = "2024-01-15T10:30:00Z",
        owner = Owner(
            login = "JetBrains",
            avatarUrl = "https://avatars.githubusercontent.com/u/878437"
        )
    ),
    Repository(
        id = 2,
        name = "compose-samples",
        fullName = "android/compose-samples",
        description = "Official Jetpack Compose samples",
        stars = 18000,
        forks = 4200,
        openIssues = 45,
        language = "Kotlin",
        updatedAt = "2024-01-14T15:20:00Z",
        owner = Owner(
            login = "android",
            avatarUrl = "https://avatars.githubusercontent.com/u/32689599"
        )
    ),
    Repository(
        id = 3,
        name = "okhttp",
        fullName = "square/okhttp",
        description = "Square's meticulous HTTP client for the JVM, Android, and GraalVM",
        stars = 44000,
        forks = 9100,
        openIssues = 120,
        language = "Kotlin",
        updatedAt = "2024-01-13T08:45:00Z",
        owner = Owner(
            login = "square",
            avatarUrl = "https://avatars.githubusercontent.com/u/82592"
        )
    )
)

@Preview(showBackground = true)
@Composable
private fun SearchScreenInitialPreview() {
    InterviewAppTheme {
        SearchScreenContent(
            uiState = SearchUiState.Initial,
            onRepositoryClick = { _, _, _ -> },
            onSearch = {},
            onRefresh = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun SearchScreenLoadingPreview() {
    InterviewAppTheme {
        SearchScreenContent(
            uiState = SearchUiState.Loading,
            onRepositoryClick = { _, _, _ -> },
            onSearch = {},
            onRefresh = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun SearchScreenSuccessPreview() {
    InterviewAppTheme {
        SearchScreenContent(
            uiState = SearchUiState.Success(sampleRepositories),
            onRepositoryClick = { _, _, _ -> },
            onSearch = {},
            onRefresh = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun SearchScreenEmptyPreview() {
    InterviewAppTheme {
        SearchScreenContent(
            uiState = SearchUiState.Empty,
            onRepositoryClick = { _, _, _ -> },
            onSearch = {},
            onRefresh = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun SearchScreenErrorPreview() {
    InterviewAppTheme {
        SearchScreenContent(
            uiState = SearchUiState.Error("Network error: Unable to fetch repositories"),
            onRepositoryClick = { _, _, _ -> },
            onSearch = {},
            onRefresh = {}
        )
    }
}
