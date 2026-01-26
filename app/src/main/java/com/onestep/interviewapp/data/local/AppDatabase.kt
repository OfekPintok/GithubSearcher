package com.onestep.interviewapp.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.onestep.interviewapp.data.local.dao.RepositoryDao
import com.onestep.interviewapp.data.local.dao.StarredRepositoryDao
import com.onestep.interviewapp.data.local.entity.RepositoryEntity
import com.onestep.interviewapp.data.local.entity.StarredRepositoryEntity

@Database(
    entities = [RepositoryEntity::class, StarredRepositoryEntity::class],
    version = 2,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun repositoryDao(): RepositoryDao
    abstract fun starredRepositoryDao(): StarredRepositoryDao
}

val MIGRATION_1_2 = object : Migration(1, 2) {
    override fun migrate(db: SupportSQLiteDatabase) {
        // Add searchQuery column with empty string as default for existing rows
        db.execSQL("ALTER TABLE repositories ADD COLUMN searchQuery TEXT NOT NULL DEFAULT ''")
    }
}
