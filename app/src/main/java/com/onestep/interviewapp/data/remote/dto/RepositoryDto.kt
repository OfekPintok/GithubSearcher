package com.onestep.interviewapp.data.remote.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class RepositoryDto(
    @SerialName("id")
    val id: Long,
    @SerialName("name")
    val name: String,
    @SerialName("full_name")
    val fullName: String,
    @SerialName("description")
    val description: String? = null,
    @SerialName("stargazers_count")
    val stars: Int,
    @SerialName("forks_count")
    val forks: Int,
    @SerialName("open_issues_count")
    val openIssues: Int,
    @SerialName("language")
    val language: String? = null,
    @SerialName("updated_at")
    val updatedAt: String,
    @SerialName("owner")
    val owner: OwnerDto
)
