package com.onestep.interviewapp.data.remote

import com.onestep.interviewapp.data.remote.dto.RepositoryDto
import com.onestep.interviewapp.data.remote.dto.SearchResponse
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.parameter

class GitHubApiClient(private val httpClient: HttpClient) {

    suspend fun searchRepositories(
        query: String,
        sort: String = "stars",
        order: String = "desc"
    ): SearchResponse {
        return httpClient.get("search/repositories") {
            parameter("q", query)
            parameter("sort", sort)
            parameter("order", order)
        }.body()
    }

    suspend fun getRepository(
        owner: String,
        repo: String
    ): RepositoryDto {
        return httpClient.get("repos/$owner/$repo").body()
    }
}
