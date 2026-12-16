package com.dev.gymnestic.data.repository

import com.dev.gymnestic.R
import com.dev.gymnestic.domain.model.*
import com.dev.gymnestic.domain.repository.GymnesticRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.update

class GymnesticRepositoryImpl : GymnesticRepository {

    private val goalsFlow = MutableStateFlow(
        listOf(
            DailyGoal(1, "07:10", "Push up 20 times", true),
            DailyGoal(2, "08:10", "Breakfast cereal with milk", true),
            DailyGoal(3, "09:20", "Have a bowl of ice cream", true),
            DailyGoal(4, "11:45", "Push up 50 times", false),
            DailyGoal(5, "12:55", "Have milk before taking a nap", false)
        )
    )

    override fun getHomeDashboard(): Flow<HomeDashboard> = flowOf(
        HomeDashboard(
            userName = "Roberto",
            currentDate = "Monday, 21 August 2020",
            statusPoints = listOf(0.2f, 0.55f, 0.25f, 0.75f, 0.85f),
            bpm = 78,
            kkal = 340,
            weight = 120,
            programs = listOf(
                ActivityProgram("1", "Training for\nBeginner", 1, R.drawable.img_activity_beginner),
                ActivityProgram("2", "Build Your\nBody", 2, R.drawable.img_activity_build),
                ActivityProgram("3", "Running\nMonitor", 3, R.drawable.img_activity_running)
            )
        )
    )

    override fun getDailyGoals(): Flow<List<DailyGoal>> = goalsFlow

    override suspend fun toggleGoalCompletion(goalId: Int) {
        goalsFlow.update { list ->
            list.map { goal ->
                if (goal.id == goalId) goal.copy(isCompleted = !goal.isCompleted) else goal
            }
        }
    }

    override fun getProgressStats(): Flow<ProgressStats> = flowOf(
        ProgressStats(
            percentage = 89,
            completedActivities = 15,
            totalActivities = 20,
            totalCalories = 50,
            distanceDone = 45,
            distanceGoal = 60,
            distanceCalories = 25,
            sleepHours = 21,
            sleepGoal = 25,
            sleepCalories = 25,
            weeklyBars = listOf(
                DailyBarStat("Mon", 0.72f, labelValue = 80, isHighlighted = true),
                DailyBarStat("Tue", 0.85f),
                DailyBarStat("Wed", 0.38f),
                DailyBarStat("Thu", 0.90f),
                DailyBarStat("Fri", 0.48f),
                DailyBarStat("Sat", 0.90f)
            )
        )
    )

    private val articlesFlow = MutableStateFlow(
        listOf(
            ArticleItem(
                id = "1",
                title = "10 Principels to\nPack on Muscle",
                author = "@authorName",
                views = "546 view",
                date = "06 August 2020",
                isLiked = true,
                thumbnailRes = R.drawable.img_article_1,
                headerImageRes = R.drawable.img_article_header,
                summary = "A wonderful serenity has taken possession of my entire soul, like these sweet mornings of spring which I enjoy with my whole heart.",
                fullContent = "I am alone, and feel the charm of existence in this spot, which was created for the bliss of souls like mine. I am so happy, my dear friend, so absorbed in the exquisite sense of mere tranquil existence, that I neglect my talents."
            ),
            ArticleItem(
                id = "2",
                title = "The Way to Make\nYour Dream",
                author = "@authorName",
                views = "812 view",
                date = "10 August 2020",
                isLiked = false,
                thumbnailRes = R.drawable.img_article_2,
                headerImageRes = R.drawable.img_article_header,
                summary = "A wonderful serenity has taken possession of my entire soul, like these sweet mornings of spring which I enjoy with my whole heart.",
                fullContent = "I am alone, and feel the charm of existence in this spot, which was created for the bliss of souls like mine."
            ),
            ArticleItem(
                id = "3",
                title = "Best Breakfast to\nBuild Body",
                author = "@authorName",
                views = "1.2k view",
                date = "15 August 2020",
                isLiked = true,
                thumbnailRes = R.drawable.img_article_3,
                headerImageRes = R.drawable.img_article_header,
                summary = "Start your morning with high protein and balanced nutrition for muscle recovery.",
                fullContent = "I am alone, and feel the charm of existence in this spot, which was created for the bliss of souls like mine."
            )
        )
    )

    override fun getArticles(): Flow<List<ArticleItem>> = articlesFlow

    override suspend fun toggleArticleLike(articleId: String) {
        articlesFlow.update { list ->
            list.map { if (it.id == articleId) it.copy(isLiked = !it.isLiked) else it }
        }
    }

    override fun getUserProfile(): Flow<UserProfile> = flowOf(
        UserProfile(
            fullName = "Roberto Luigie",
            role = "UI/UX Designer",
            phone = "+62 883 098 267 980",
            level = "BEGINNER",
            avatarRes = R.drawable.img_profile_avatar,
            aboutMe = "A wonderful serenity has taken possession of my entire soul, like these sweet mornings of spring which I enjoy whole heart with entire soul.",
            skills = listOf("Sprint", "Weighlifting", "Barbell", "Cabble"),
            facebookHandle = "@RobertoLuigi",
            twitterHandle = "@Roberto123",
            youtubeHandle = "Gymwithme"
        )
    )


    override fun getFoodAnalyticsList(): Flow<List<FoodItem>> = flowOf(
        listOf(
            FoodItem(
                name = "Strawberry",
                status = "GOOD",
                imageRes = R.drawable.img_food_strawberry,
                leftNutrients = listOf("Vitamin C", "32 calories", "0.7 gram protein", "4.9 gram sugar", "2 gram fiber"),
                rightNutrients = listOf("Vitamin C", "32 calories", "0.7 gram protein")
            ),
            FoodItem(
                name = "Kiwi",
                status = "GOOD",
                imageRes = R.drawable.img_food_kiwi,
                leftNutrients = listOf("Vitamin C", "32 calories", "0.7 gram protein", "4.9 gram sugar", "2 gram fiber"),
                rightNutrients = listOf("Vitamin C", "32 calories", "0.7 gram protein", "4.9 gram sugar", "2 gram fiber")
            ),
            FoodItem(
                name = "Tomato",
                status = "BAD",
                imageRes = R.drawable.img_food_tomato,
                leftNutrients = listOf("Vitamin C", "32 calories", "0.7 gram protein", "4.9 gram sugar", "2 gram fiber"),
                rightNutrients = listOf("Vitamin C", "32 calories", "0.7 gram protein")
            )
        )
    )
}
