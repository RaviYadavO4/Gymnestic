package com.dev.gymnestic.data.repository

import com.dev.gymnestic.R
import com.dev.gymnestic.data.local.DailyGoalEntity
import com.dev.gymnestic.data.local.GymnesticDao
import com.dev.gymnestic.data.local.LikedArticleEntity
import com.dev.gymnestic.data.local.SessionManager
import com.dev.gymnestic.domain.model.*
import com.dev.gymnestic.domain.repository.GymnesticRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

class GymnesticRepositoryImpl(
    private val dao: GymnesticDao,
    private val sessionManager: SessionManager
) : GymnesticRepository {

    init {
        // Seed initial daily goals into Room Database only on first launch
        CoroutineScope(Dispatchers.IO).launch {
            if (dao.getGoalsCount() == 0) {
                dao.insertGoals(
                    listOf(
                        DailyGoalEntity(1, "07:10", "Push up 20 times", true),
                        DailyGoalEntity(2, "08:10", "Breakfast cereal with milk", true),
                        DailyGoalEntity(3, "09:20", "Have a bowl of ice cream", true),
                        DailyGoalEntity(4, "11:45", "Push up 50 times", false),
                        DailyGoalEntity(5, "12:55", "Have milk before taking a nap", false)
                    )
                )
            }
        }
    }

    override fun getHomeDashboard(): Flow<HomeDashboard> = sessionManager.profileData.map { stored ->
        HomeDashboard(
            userName = stored.fullName.substringBefore(" "),
            currentDate = "Monday, 21 August 2020",
            statusPoints = listOf(0.2f, 0.55f, 0.25f, 0.75f, 0.85f),
            bpm = 78,
            kkal = 340,
            weight = stored.weightKg, // Syncs automatically when updated in Profile
            programs = listOf(
                ActivityProgram("1", "Training for\nBeginner", 1, R.drawable.img_activity_beginner),
                ActivityProgram("2", "Build Your\nBody", 2, R.drawable.img_activity_build),
                ActivityProgram("3", "Running\nMonitor", 3, R.drawable.img_activity_running)
            )
        )
    }

    override fun getDailyGoals(): Flow<List<DailyGoal>> = dao.observeDailyGoals().map { entities ->
        entities.map { DailyGoal(it.id, it.time, it.task, it.isCompleted) }
    }

    override suspend fun toggleGoalCompletion(goalId: Int) {
        dao.toggleGoal(goalId)
    }

    override suspend fun addDailyGoal(time: String, task: String) {
        dao.insertSingleGoal(
            DailyGoalEntity(
                time = time,
                task = task,
                isCompleted = false
            )
        )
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

    override fun getArticles(): Flow<List<ArticleItem>> = dao.observeLikedArticles().map { likedList ->
        val likedMap = likedList.associate { it.articleId to it.isLiked }
        baseArticles().map { article ->
            article.copy(isLiked = likedMap[article.id] ?: article.isLiked)
        }
    }

    override suspend fun toggleArticleLike(articleId: String) {
        val currentLiked = getArticles().first().find { it.id == articleId }?.isLiked ?: false
        dao.upsertArticleLike(LikedArticleEntity(articleId, !currentLiked))
    }

    override fun getUserProfile(): Flow<UserProfile> = sessionManager.profileData.map { stored ->
        val heightMeters = (stored.heightCm / 100f).coerceAtLeast(0.5f)
        val rawBmi = stored.weightKg / (heightMeters * heightMeters)
        val bmiRounded = (rawBmi * 10f).roundToInt() / 10f
        val category = when {
            bmiRounded < 18.5f -> "Underweight"
            bmiRounded < 25.0f -> "Healthy / Normal"
            bmiRounded < 30.0f -> "Overweight"
            else -> "Obese"
        }

        UserProfile(
            fullName = stored.fullName,
            role = stored.role,
            phone = "+62 883 098 267 980",
            level = "BEGINNER",
            avatarRes = R.drawable.img_profile_avatar,
            aboutMe = stored.aboutMe,
            weightKg = stored.weightKg,
            heightCm = stored.heightCm,
            bmiScore = bmiRounded,
            bmiCategory = category,
            skills = listOf("Sprint", "Weighlifting", "Barbell", "Cabble"),
            facebookHandle = "@RobertoLuigi",
            twitterHandle = "@Roberto123",
            youtubeHandle = "Gymwithme"
        )
    }

    override suspend fun updateUserProfile(
        fullName: String,
        role: String,
        aboutMe: String,
        weightKg: Int,
        heightCm: Float
    ) {
        sessionManager.updateProfileDetails(fullName, role, aboutMe, weightKg, heightCm)
    }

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

    private fun baseArticles() = listOf(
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
            fullContent = "I am alone, and feel the charm of existence in this spot, which was created for the bliss of souls like mine."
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
            summary = "A wonderful serenity has taken possession of my entire soul, like these sweet mornings of spring.",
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
}
