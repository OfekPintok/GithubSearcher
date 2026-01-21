package com.onestep.interviewapp.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "starred_repositories")
data class StarredRepositoryEntity(
    @PrimaryKey val repositoryId: Long,
    val starredAt: Long
)
