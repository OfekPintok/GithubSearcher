package com.onestep.interviewapp.data.local.entity

import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "repositories")
data class RepositoryEntity(
    @PrimaryKey val id: Long,
    val name: String,
    val fullName: String,
    val description: String?,
    val stars: Int,
    val forks: Int,
    val openIssues: Int,
    val language: String?,
    val updatedAt: String,
    @Embedded(prefix = "owner_") val owner: OwnerEntity,
    val cachedAt: Long, // Timestamp for cache - IMPORTANT for the gap!
    val searchQuery: String // The search query that returned this repository
)

data class OwnerEntity(
    val login: String,
    val avatarUrl: String
)
