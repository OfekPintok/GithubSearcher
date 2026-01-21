package com.onestep.interviewapp.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.onestep.interviewapp.data.local.entity.RepositoryEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface RepositoryDao {
    @Query("SELECT * FROM repositories WHERE fullName LIKE '%' || :query || '%' OR name LIKE '%' || :query || '%'")
    fun searchRepositories(query: String): Flow<List<RepositoryEntity>>

    @Query("SELECT * FROM repositories WHERE id = :id")
    fun getRepositoryById(id: Long): Flow<RepositoryEntity?>

    @Query("SELECT * FROM repositories WHERE fullName = :fullName")
    fun getRepositoryByFullName(fullName: String): Flow<RepositoryEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRepositories(repositories: List<RepositoryEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRepository(repository: RepositoryEntity)

    @Query("DELETE FROM repositories")
    suspend fun clearAll()
}
