package com.dev.gymnestic.domain.repository

import com.dev.gymnestic.domain.model.ArticleItem
import com.dev.gymnestic.domain.model.DailyGoal
import com.dev.gymnestic.domain.model.FoodItem
import com.dev.gymnestic.domain.model.HomeDashboard
import com.dev.gymnestic.domain.model.ProgressStats
import com.dev.gymnestic.domain.model.UserProfile
import kotlinx.coroutines.flow.Flow

interface GymnesticRepository {
    fun getHomeDashboard(): Flow<HomeDashboard>
    fun getDailyGoals(): Flow<List<DailyGoal>>
    suspend fun toggleGoalCompletion(goalId: Int)
    suspend fun addDailyGoal(time: String, task: String)
    fun getProgressStats(): Flow<ProgressStats>
    fun getArticles(): Flow<List<ArticleItem>>
    suspend fun toggleArticleLike(articleId: String)
    fun getUserProfile(): Flow<UserProfile>
    suspend fun updateUserProfile(
        fullName: String,
        role: String,
        aboutMe: String,
        weightKg: Int,
        heightCm: Float
    )
    fun getFoodAnalyticsList(): Flow<List<FoodItem>>
}
