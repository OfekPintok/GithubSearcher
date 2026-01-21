package com.onestep.interviewapp.ui.search

import app.cash.turbine.test
import com.google.common.truth.Truth.assertThat
import com.onestep.interviewapp.data.remote.NetworkResult
import com.onestep.interviewapp.data.repository.GitHubRepository
import com.onestep.interviewapp.domain.model.Owner
import com.onestep.interviewapp.domain.model.Repository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.Before
import org.junit.Test
import org.mockito.Mock
import org.mockito.Mockito.`when`
import org.mockito.MockitoAnnotations

@OptIn(ExperimentalCoroutinesApi::class)
class SearchViewModelTest {

    @Mock
    private lateinit var repository: GitHubRepository

    private lateinit var viewModel: SearchViewModel

    private val testDispatcher = StandardTestDispatcher()

    @Before
    fun setup() {
        MockitoAnnotations.openMocks(this)
        Dispatchers.setMain(testDispatcher)
        viewModel = SearchViewModel(repository)
    }

    @Test
    fun `initial state is Initial`() = runTest(testDispatcher) {
        // Given/When
        viewModel.uiState.test {
            // Then
            assertThat(awaitItem()).isInstanceOf(SearchUiState.Initial::class.java)
        }
    }

    @Test
    fun `search with blank query sets Initial state`() = runTest(testDispatcher) {
        // When
        viewModel.search("")

        // Then
        viewModel.uiState.test {
            assertThat(awaitItem()).isInstanceOf(SearchUiState.Initial::class.java)
        }
    }

    @Test
    fun `search with valid query shows Loading then Success`() = runTest(testDispatcher) {
        // Given
        val query = "android"
        val testRepo = createTestRepository()
        `when`(repository.searchRepositories(query, false))
            .thenReturn(flowOf(NetworkResult.Success(listOf(testRepo))))

        // When/Then
        viewModel.uiState.test {
            // Initial state
            assertThat(awaitItem()).isInstanceOf(SearchUiState.Initial::class.java)

            // Trigger search
            viewModel.search(query)

            // Advance the dispatcher to execute coroutines
            testDispatcher.scheduler.advanceUntilIdle()

            // Loading state
            val loadingState = awaitItem()
            assertThat(loadingState).isInstanceOf(SearchUiState.Loading::class.java)

            // Success state
            val successState = awaitItem()
            assertThat(successState).isInstanceOf(SearchUiState.Success::class.java)
            assertThat((successState as SearchUiState.Success).repositories).hasSize(1)

            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `search with empty results shows Empty state`() = runTest(testDispatcher) {
        // Given
        val query = "android"
        `when`(repository.searchRepositories(query, false))
            .thenReturn(flowOf(NetworkResult.Success(emptyList())))

        // When/Then
        viewModel.uiState.test {
            // Initial state
            assertThat(awaitItem()).isInstanceOf(SearchUiState.Initial::class.java)

            // Trigger search
            viewModel.search(query)

            // Advance the dispatcher to execute coroutines
            testDispatcher.scheduler.advanceUntilIdle()

            // Loading state
            val loadingState = awaitItem()
            assertThat(loadingState).isInstanceOf(SearchUiState.Loading::class.java)

            // Empty state
            val emptyState = awaitItem()
            assertThat(emptyState).isInstanceOf(SearchUiState.Empty::class.java)

            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `search with network error shows Error state`() = runTest(testDispatcher) {
        // Given
        val query = "android"
        val errorMessage = "Network error"
        `when`(repository.searchRepositories(query, false))
            .thenReturn(flowOf(NetworkResult.Error.NetworkError(java.io.IOException(errorMessage))))

        // When/Then
        viewModel.uiState.test {
            // Initial state
            assertThat(awaitItem()).isInstanceOf(SearchUiState.Initial::class.java)

            // Trigger search
            viewModel.search(query)

            // Advance the dispatcher to execute coroutines
            testDispatcher.scheduler.advanceUntilIdle()

            // Loading state
            val loadingState = awaitItem()
            assertThat(loadingState).isInstanceOf(SearchUiState.Loading::class.java)

            // Error state
            val errorState = awaitItem()
            assertThat(errorState).isInstanceOf(SearchUiState.Error::class.java)

            cancelAndIgnoreRemainingEvents()
        }
    }

    private fun createTestRepository(): Repository {
        return Repository(
            id = 1L,
            name = "test-repo",
            fullName = "owner/test-repo",
            description = "Test description",
            stars = 100,
            forks = 50,
            openIssues = 10,
            language = "Kotlin",
            updatedAt = "2024-01-01T00:00:00Z",
            owner = Owner(
                login = "owner",
                avatarUrl = "https://example.com/avatar.png"
            )
        )
    }
}
