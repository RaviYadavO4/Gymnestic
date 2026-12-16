package com.dev.gymnestic.domain.repository

import com.dev.gymnestic.domain.model.*
import kotlinx.coroutines.flow.Flow

interface GymnesticRepository {
    fun getHomeDashboard(): Flow<HomeDashboard>
    fun getDailyGoals(): Flow<List<DailyGoal>>
    suspend fun toggleGoalCompletion(goalId: Int)
    fun getProgressStats(): Flow<ProgressStats>
    fun getArticles(): Flow<List<ArticleItem>>
    suspend fun toggleArticleLike(articleId: String)
    fun getUserProfile(): Flow<UserProfile>
    fun getFoodAnalyticsList(): Flow<List<FoodItem>>

    suspend fun addDailyGoal(time: String, task: String)

}
