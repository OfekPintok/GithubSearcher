package com.onestep.interviewapp.data.repository

import com.onestep.interviewapp.data.local.dao.RepositoryDao
import com.onestep.interviewapp.data.local.dao.StarredRepositoryDao
import com.onestep.interviewapp.data.local.entity.StarredRepositoryEntity
import com.onestep.interviewapp.data.mapper.RepositoryMapper
import com.onestep.interviewapp.data.remote.GitHubApiClient
import com.onestep.interviewapp.data.remote.NetworkResult
import com.onestep.interviewapp.data.remote.safeApiCall
import com.onestep.interviewapp.domain.model.Repository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.withContext

class GitHubRepositoryImpl(
    private val apiClient: GitHubApiClient,
    private val repositoryDao: RepositoryDao,
    private val starredDao: StarredRepositoryDao,
    private val mapper: RepositoryMapper
) : GitHubRepository {

    override fun searchRepositories(query: String, forceRefresh: Boolean): Flow<NetworkResult<List<Repository>>> = flow {
        // Emit cached data first if available
        val cachedResults = repositoryDao.searchRepositories(query).firstOrNull()

        if (!cachedResults.isNullOrEmpty() && !forceRefresh) {
            // Decide whether to serve cached results or fetch fresh data.

            emit(NetworkResult.Success(mapper.toDomainList(cachedResults)))
            return@flow
        }

        // Fetch from network
        val result = safeApiCall { apiClient.searchRepositories(query) }
        when (result) {
            is NetworkResult.Success -> {
                val currentTime = System.currentTimeMillis()
                val entities = mapper.toEntityList(result.data.items, currentTime)
                repositoryDao.insertRepositories(entities)
                emit(NetworkResult.Success(mapper.toDomainList(entities)))
            }
            is NetworkResult.Error -> emit(result)
        }
    }

    override fun getRepositoryDetails(owner: String, repo: String, forceRefresh: Boolean): Flow<NetworkResult<Repository>> = flow {
        val fullName = "$owner/$repo"

        // Try to get from cache first
        val cachedRepo = repositoryDao.getRepositoryByFullName(fullName).firstOrNull()

        if (cachedRepo != null && !forceRefresh) {
            // Decide whether to serve cached results or fetch fresh data.

            emit(NetworkResult.Success(mapper.toDomain(cachedRepo)))
            return@flow
        }

        // Fetch from network
        val result = safeApiCall { apiClient.getRepository(owner, repo) }
        when (result) {
            is NetworkResult.Success -> {
                val currentTime = System.currentTimeMillis()
                val entity = mapper.toEntity(result.data, currentTime)
                repositoryDao.insertRepository(entity)
                emit(NetworkResult.Success(mapper.toDomain(entity)))
            }
            is NetworkResult.Error -> emit(result)
        }
    }

    override fun isRepositoryStarred(repositoryId: Long): Flow<Boolean> {
        return starredDao.isStarred(repositoryId)
    }

    override suspend fun toggleStar(repositoryId: Long) {
        withContext(Dispatchers.IO) {
            val isCurrentlyStarred = starredDao.isStarred(repositoryId).firstOrNull() ?: false
            if (isCurrentlyStarred) {
                starredDao.unstar(repositoryId)
            } else {
                starredDao.star(StarredRepositoryEntity(repositoryId, System.currentTimeMillis()))
            }
        }
    }

    private fun isCacheStale(cachedAt: Long): Boolean {
        // Determines whether cached data should be treated as invalid.
        return false
    }
}
