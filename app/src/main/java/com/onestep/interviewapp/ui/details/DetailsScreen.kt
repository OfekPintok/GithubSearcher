package com.onestep.interviewapp.ui.details

import android.util.Log
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.koin.androidx.compose.koinViewModel
import com.onestep.interviewapp.ui.components.ErrorView
import com.onestep.interviewapp.ui.components.LoadingView
import com.onestep.interviewapp.domain.model.Owner
import com.onestep.interviewapp.domain.model.Repository
import com.onestep.interviewapp.ui.details.components.OwnerSection
import com.onestep.interviewapp.ui.details.components.RepositoryHeader
import com.onestep.interviewapp.ui.details.components.RepositoryStats
import com.onestep.interviewapp.ui.theme.InterviewAppTheme
import com.onestep.interviewapp.util.DateFormatter

@Composable
fun DetailsScreen(
    onNavigateBack: () -> Unit,
    viewModel: DetailsViewModel = koinViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val isStarred by viewModel.isStarred.collectAsStateWithLifecycle()

    LaunchedEffect(isStarred) {
        Log.d("Zivi", "$isStarred")
    }

    DetailsScreenContent(
        uiState = uiState,
        isStarred = isStarred,
        onNavigateBack = onNavigateBack,
        onRefresh = { viewModel.refresh() },
        onStarClick = { viewModel.toggleStar() }
    )
}

// Stateless version for previews
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DetailsScreenContent(
    uiState: DetailsUiState,
    isStarred: Boolean,
    onNavigateBack: () -> Unit,
    onRefresh: () -> Unit,
    onStarClick: () -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Repository Details") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back"
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                ),
                actions = {
                    if (uiState is DetailsUiState.Success) {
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
            when (val state = uiState) {
                is DetailsUiState.Loading -> {
                    LoadingView()
                }
                is DetailsUiState.Success -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                    ) {
                        RepositoryHeader(
                            name = state.repository.name,
                            description = state.repository.description,
                            isStarred = isStarred,
                            onStarClick = onStarClick
                        )
                        RepositoryStats(
                            stars = state.repository.stars,
                            forks = state.repository.forks,
                            openIssues = state.repository.openIssues,
                            language = state.repository.language
                        )
                        OwnerSection(
                            owner = state.repository.owner,
                            updatedAt = DateFormatter.formatRelativeTime(state.repository.updatedAt)
                        )
                    }
                }
                is DetailsUiState.Error -> {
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
private val sampleRepository = Repository(
    id = 1,
    name = "kotlin",
    fullName = "JetBrains/kotlin",
    description = "The Kotlin Programming Language. A modern, concise, and safe programming language that makes developers happier.",
    stars = 45000,
    forks = 5600,
    openIssues = 180,
    language = "Kotlin",
    updatedAt = "2024-01-15T10:30:00Z",
    owner = Owner(
        login = "JetBrains",
        avatarUrl = "https://avatars.githubusercontent.com/u/878437"
    )
)

@Preview(showBackground = true)
@Composable
private fun DetailsScreenLoadingPreview() {
    InterviewAppTheme {
        DetailsScreenContent(
            uiState = DetailsUiState.Loading,
            isStarred = false,
            onNavigateBack = {},
            onRefresh = {},
            onStarClick = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun DetailsScreenSuccessPreview() {
    InterviewAppTheme {
        DetailsScreenContent(
            uiState = DetailsUiState.Success(sampleRepository),
            isStarred = false,
            onNavigateBack = {},
            onRefresh = {},
            onStarClick = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun DetailsScreenSuccessStarredPreview() {
    InterviewAppTheme {
        DetailsScreenContent(
            uiState = DetailsUiState.Success(sampleRepository),
            isStarred = true,
            onNavigateBack = {},
            onRefresh = {},
            onStarClick = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun DetailsScreenErrorPreview() {
    InterviewAppTheme {
        DetailsScreenContent(
            uiState = DetailsUiState.Error("Failed to load repository details. Please check your internet connection."),
            isStarred = false,
            onNavigateBack = {},
            onRefresh = {},
            onStarClick = {}
        )
    }
}
