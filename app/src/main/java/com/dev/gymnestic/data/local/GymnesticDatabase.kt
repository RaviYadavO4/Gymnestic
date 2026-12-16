package com.dev.gymnestic.data.local

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(
    entities = [DailyGoalEntity::class, LikedArticleEntity::class],
    version = 1,
    exportSchema = false
)
abstract class GymnesticDatabase : RoomDatabase() {
    abstract fun gymnesticDao(): GymnesticDao
}
