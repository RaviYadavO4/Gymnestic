package com.dev.gymnestic.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface GymnesticDao {

    // Daily Goals Queries
    @Query("SELECT * FROM daily_goals ORDER BY id ASC")
    fun observeDailyGoals(): Flow<List<DailyGoalEntity>>

    @Query("SELECT COUNT(*) FROM daily_goals")
    suspend fun getGoalsCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSingleGoal(goal: DailyGoalEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertGoals(goals: List<DailyGoalEntity>)

    @Query("UPDATE daily_goals SET isCompleted = NOT isCompleted WHERE id = :goalId")
    suspend fun toggleGoal(goalId: Int)

    // Article Likes Queries
    @Query("SELECT * FROM liked_articles")
    fun observeLikedArticles(): Flow<List<LikedArticleEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertArticleLike(like: LikedArticleEntity)
}
