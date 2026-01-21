package com.onestep.interviewapp.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.onestep.interviewapp.data.local.entity.StarredRepositoryEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface StarredRepositoryDao {
    @Query("SELECT repositoryId FROM starred_repositories")
    fun getStarredIds(): Flow<List<Long>>

    @Query("SELECT EXISTS(SELECT 1 FROM starred_repositories WHERE repositoryId = :id)")
    fun isStarred(id: Long): Flow<Boolean>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun star(starred: StarredRepositoryEntity)

    @Query("DELETE FROM starred_repositories WHERE repositoryId = :id")
    suspend fun unstar(id: Long)
}
