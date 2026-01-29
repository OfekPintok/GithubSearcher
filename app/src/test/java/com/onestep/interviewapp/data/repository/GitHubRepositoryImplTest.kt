package com.onestep.interviewapp.data.repository

import app.cash.turbine.test
import com.google.common.truth.Truth.assertThat
import com.onestep.interviewapp.data.local.dao.RepositoryDao
import com.onestep.interviewapp.data.local.dao.StarredRepositoryDao
import com.onestep.interviewapp.data.local.entity.OwnerEntity
import com.onestep.interviewapp.data.local.entity.RepositoryEntity
import com.onestep.interviewapp.data.local.entity.StarredRepositoryEntity
import com.onestep.interviewapp.data.mapper.RepositoryMapper
import com.onestep.interviewapp.data.remote.GitHubApiClient
import com.onestep.interviewapp.data.remote.NetworkResult
import com.onestep.interviewapp.data.remote.dto.OwnerDto
import com.onestep.interviewapp.data.remote.dto.RepositoryDto
import com.onestep.interviewapp.data.remote.dto.SearchResponse
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Before
import org.junit.Test
import org.mockito.Mock
import org.mockito.Mockito.verify
import org.mockito.Mockito.`when`
import org.mockito.MockitoAnnotations
import org.mockito.kotlin.any
import org.mockito.kotlin.never

class GitHubRepositoryImplTest {

    @Mock
    private lateinit var apiClient: GitHubApiClient

    @Mock
    private lateinit var repositoryDao: RepositoryDao

    @Mock
    private lateinit var starredDao: StarredRepositoryDao

    private lateinit var repository: GitHubRepositoryImpl
    private val mapper = RepositoryMapper()

    @Before
    fun setup() {
        MockitoAnnotations.openMocks(this)
        repository = GitHubRepositoryImpl(apiClient, repositoryDao, starredDao, mapper)
    }

    @Test
    fun `searchRepositories returns cached data when available`() = runTest {
        // Given
        val query = "android"
        val cachedEntity = createRepositoryEntity(
            id = 1L,
            name = "test",
            cachedAt = System.currentTimeMillis()
        )
        `when`(repositoryDao.searchRepositories(query)).thenReturn(flowOf(listOf(cachedEntity)))

        // When
        repository.searchRepositories(query, forceRefresh = false).test {
            val result = awaitItem()

            // Then
            assertThat(result).isInstanceOf(NetworkResult.Success::class.java)
            val data = (result as NetworkResult.Success).data
            assertThat(data).hasSize(1)
            assertThat(data[0].name).isEqualTo("test")
            verify(apiClient, never()).searchRepositories(any(), any(), any())
            awaitComplete()
        }
    }

    @Test
    fun `searchRepositories fetches from network when cache is empty`() = runTest {
        // Given
        val query = "android"
        `when`(repositoryDao.searchRepositories(query)).thenReturn(flowOf(emptyList()))

        val dto = createRepositoryDto(1L, "test")
        val searchResponse = SearchResponse(totalCount = 1, incompleteResults = false, items = listOf(dto))
        `when`(apiClient.searchRepositories(query, "stars", "desc")).thenReturn(searchResponse)

        // When
        repository.searchRepositories(query, forceRefresh = false).test {
            val result = awaitItem()

            // Then
            assertThat(result).isInstanceOf(NetworkResult.Success::class.java)
            verify(apiClient).searchRepositories(query, "stars", "desc")
            verify(repositoryDao).insertRepositories(any())
            awaitComplete()
        }
    }

    @Test
    fun `forceRefresh fetches from network even with cached data`() = runTest {
        // Given
        val query = "android"
        val cachedEntity = createRepositoryEntity(1L, "old-data", System.currentTimeMillis())
        `when`(repositoryDao.searchRepositories(query)).thenReturn(flowOf(listOf(cachedEntity)))

        val dto = createRepositoryDto(1L, "new-data")
        val searchResponse = SearchResponse(totalCount = 1, incompleteResults = false, items = listOf(dto))
        `when`(apiClient.searchRepositories(query, "stars", "desc")).thenReturn(searchResponse)

        // When
        repository.searchRepositories(query, forceRefresh = true).test {
            // First item: cached data
            assertThat((awaitItem() as NetworkResult.Success).data[0].name).isEqualTo("old-data")
            // Second item: network data
            assertThat((awaitItem() as NetworkResult.Success).data[0].name).isEqualTo("new-data")

            // Then - Should fetch from network
            verify(apiClient).searchRepositories(query, "stars", "desc")
            awaitComplete()
        }
    }

    @Test
    fun `refreshes when cached data is stale`() = runTest {
        // Given
        val query = "android"
        val staleTime = System.currentTimeMillis() - (15 * 60 * 1000L) // 15 mins ago (stale)
        val cachedEntity = createRepositoryEntity(1L, "stale-data", staleTime)
        `when`(repositoryDao.searchRepositories(query)).thenReturn(flowOf(listOf(cachedEntity)))

        val dto = createRepositoryDto(1L, "fresh-data")
        val searchResponse = SearchResponse(totalCount = 1, incompleteResults = false, items = listOf(dto))
        `when`(apiClient.searchRepositories(query, "stars", "desc")).thenReturn(searchResponse)

        // When
        repository.searchRepositories(query, forceRefresh = false).test {
            // Should emit stale cache then fetch from network
            assertThat((awaitItem() as NetworkResult.Success).data[0].name).isEqualTo("stale-data")
            assertThat((awaitItem() as NetworkResult.Success).data[0].name).isEqualTo("fresh-data")

            verify(apiClient).searchRepositories(query, "stars", "desc")
            awaitComplete()
        }
    }

    @Test
    fun `uses cache when cached data is fresh`() = runTest {
        // Given
        val query = "android"
        val freshTime = System.currentTimeMillis() - (2 * 60 * 1000L) // 2 mins ago (fresh)
        val cachedEntity = createRepositoryEntity(1L, "fresh-cache", freshTime)
        `when`(repositoryDao.searchRepositories(query)).thenReturn(flowOf(listOf(cachedEntity)))

        // When
        repository.searchRepositories(query, forceRefresh = false).test {
            val result = awaitItem()
            assertThat((result as NetworkResult.Success).data[0].name).isEqualTo("fresh-cache")

            // Should NOT call network
            verify(apiClient, never()).searchRepositories(any(), any(), any())
            awaitComplete()
        }
    }

    @Test
    fun `forceRefresh bypasses cache`() = runTest {
        // Given
        val query = "android"
        val cachedEntity = createRepositoryEntity(1L, "old-data", System.currentTimeMillis())
        `when`(repositoryDao.searchRepositories(query)).thenReturn(flowOf(listOf(cachedEntity)))

        val dto = createRepositoryDto(1L, "new-data")
        val searchResponse = SearchResponse(totalCount = 1, incompleteResults = false, items = listOf(dto))
        `when`(apiClient.searchRepositories(query, "stars", "desc")).thenReturn(searchResponse)

        // When
        repository.searchRepositories(query, forceRefresh = true).test {
            awaitItem() // Skip cached emission
            val networkResult = awaitItem()
            assertThat((networkResult as NetworkResult.Success).data[0].name).isEqualTo("new-data")

            verify(apiClient).searchRepositories(query, "stars", "desc")
            awaitComplete()
        }
    }

    @Test
    fun `toggleStar adds repository to starred when not starred`() = runTest {
        // Given
        val repositoryId = 1L
        `when`(starredDao.isStarred(repositoryId)).thenReturn(flowOf(false))

        // When
        repository.toggleStar(repositoryId)

        // Then
        verify(starredDao).star(any())
        verify(starredDao, never()).unstar(any())
    }

    @Test
    fun `toggleStar removes repository from starred when already starred`() = runTest {
        // Given
        val repositoryId = 1L
        `when`(starredDao.isStarred(repositoryId)).thenReturn(flowOf(true))

        // When
        repository.toggleStar(repositoryId)

        // Then
        verify(starredDao).unstar(repositoryId)
        verify(starredDao, never()).star(any())
    }

    @Test
    fun `isRepositoryStarred returns starred state`() = runTest {
        // Given
        val repositoryId = 1L
        `when`(starredDao.isStarred(repositoryId)).thenReturn(flowOf(true))

        // When
        repository.isRepositoryStarred(repositoryId).test {
            val result = awaitItem()

            // Then
            assertThat(result).isTrue()
            awaitComplete()
        }
    }

    // Helper functions
    private fun createRepositoryEntity(
        id: Long,
        name: String,
        cachedAt: Long
    ): RepositoryEntity {
        return RepositoryEntity(
            id = id,
            name = name,
            fullName = "owner/$name",
            description = "Test description",
            stars = 100,
            forks = 50,
            openIssues = 10,
            language = "Kotlin",
            updatedAt = "2024-01-01T00:00:00Z",
            owner = OwnerEntity(
                login = "owner",
                avatarUrl = "https://example.com/avatar.png"
            ),
            cachedAt = cachedAt,
            searchQuery = "android"
        )
    }

    private fun createRepositoryDto(id: Long, name: String): RepositoryDto {
        return RepositoryDto(
            id = id,
            name = name,
            fullName = "owner/$name",
            description = "Test description",
            stars = 100,
            forks = 50,
            openIssues = 10,
            language = "Kotlin",
            updatedAt = "2024-01-01T00:00:00Z",
            owner = OwnerDto(
                login = "owner",
                avatarUrl = "https://example.com/avatar.png"
            )
        )
    }
}