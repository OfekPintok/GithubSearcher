package com.onestep.interviewapp.data.repository

import com.onestep.interviewapp.data.remote.NetworkResult
import com.onestep.interviewapp.domain.model.Repository
import kotlinx.coroutines.flow.Flow

interface GitHubRepository {
    fun searchRepositories(query: String, forceRefresh: Boolean = false): Flow<NetworkResult<List<Repository>>>
    fun getRepositoryDetails(owner: String, repo: String, forceRefresh: Boolean = false): Flow<NetworkResult<Repository>>
    fun isRepositoryStarred(repositoryId: Long): Flow<Boolean>
    suspend fun toggleStar(repositoryId: Long)
}
