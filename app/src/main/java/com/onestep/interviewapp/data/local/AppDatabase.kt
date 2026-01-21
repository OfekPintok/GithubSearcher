package com.onestep.interviewapp.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.onestep.interviewapp.data.local.dao.RepositoryDao
import com.onestep.interviewapp.data.local.dao.StarredRepositoryDao
import com.onestep.interviewapp.data.local.entity.RepositoryEntity
import com.onestep.interviewapp.data.local.entity.StarredRepositoryEntity

@Database(
    entities = [RepositoryEntity::class, StarredRepositoryEntity::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun repositoryDao(): RepositoryDao
    abstract fun starredRepositoryDao(): StarredRepositoryDao
}
