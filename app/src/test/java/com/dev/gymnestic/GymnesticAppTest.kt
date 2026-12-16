package com.dev.gymnestic

import android.app.Application
import android.content.Context
import com.dev.gymnestic.di.appModules
import com.dev.gymnestic.domain.model.*
import com.dev.gymnestic.domain.repository.AuthRepository
import com.dev.gymnestic.domain.repository.GymnesticRepository
import com.dev.gymnestic.domain.usecase.AddDailyGoalUseCase
import com.dev.gymnestic.domain.usecase.GetHomeDashboardUseCase
import com.dev.gymnestic.domain.usecase.LoginUseCase
import com.dev.gymnestic.domain.usecase.ToggleGoalUseCase
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.koin.core.annotation.KoinExperimentalAPI
import org.koin.test.verify.verifyAll

class GymnesticAppTest {



    @OptIn(KoinExperimentalAPI::class)
    @Test
    fun verifyKoinDependencyGraph() {
        appModules.verifyAll(
            extraTypes = listOf(
                android.content.Context::class,
                android.app.Application::class,
                com.dev.gymnestic.data.local.SessionManager::class,
                com.dev.gymnestic.data.local.GymnesticDao::class,
                com.dev.gymnestic.data.sensor.StepSensorManager::class
            )
        )
    }



    @Test
    fun loginUseCase_withValidCredentials_returnsSuccess() = runTest {
        val loginUseCase = LoginUseCase(FakeAuthRepository())
        val result = loginUseCase("Roberto", "123456")
        assertTrue(result is AuthResult.Success)
    }

    @Test
    fun loginUseCase_withBlankUsername_returnsError() = runTest {
        val loginUseCase = LoginUseCase(FakeAuthRepository())
        val result = loginUseCase("", "123456")
        assertTrue(result is AuthResult.Error)
    }

    @Test
    fun homeDashboardUseCase_returnsExpectedUserAndPrograms() = runTest {
        val useCase = GetHomeDashboardUseCase(FakeGymnesticRepository())
        val dashboard = useCase().first()
        assertEquals("Roberto", dashboard.userName)
        assertEquals(3, dashboard.programs.size)
    }

    @Test
    fun toggleAndAddGoalUseCase_updatesGoalsList() = runTest {
        val fakeRepo = FakeGymnesticRepository()
        val toggleUseCase = ToggleGoalUseCase(fakeRepo)
        val addGoalUseCase = AddDailyGoalUseCase(fakeRepo)

        // Toggle goal id = 4
        toggleUseCase(4)
        val toggledGoal = fakeRepo.getDailyGoals().first().first { it.id == 4 }
        assertTrue(toggledGoal.isCompleted)

        // Add a new custom goal
        addGoalUseCase("15:00", "100 Squats")
        val allGoals = fakeRepo.getDailyGoals().first()
        assertTrue(allGoals.any { it.task == "100 Squats" })
    }


}

// Clean Architecture Fake Repositories for Fast Unit Testing
private class FakeAuthRepository : AuthRepository {
    override suspend fun login(email: String, password: String): AuthResult {
        return AuthResult.Success(AuthUser("1", email, email))
    }

    override suspend fun signUp(fullName: String, email: String, password: String): AuthResult {
        return AuthResult.Success(AuthUser("2", fullName, email))
    }
}

private class FakeGymnesticRepository : GymnesticRepository {
    private val goals = MutableStateFlow(
        listOf(
            DailyGoal(1, "07:10", "Push up 20 times", true),
            DailyGoal(4, "11:45", "Push up 50 times", false)
        )
    )

    override fun getHomeDashboard(): Flow<HomeDashboard> = flowOf(
        HomeDashboard(
            userName = "Roberto",
            currentDate = "Monday, 21 August 2020",
            statusPoints = listOf(0.2f, 0.5f, 0.8f),
            bpm = 78,
            kkal = 340,
            weight = 68,
            programs = listOf(
                ActivityProgram("1", "Beginner", 1, 0),
                ActivityProgram("2", "Build Body", 2, 0),
                ActivityProgram("3", "Running", 3, 0)
            )
        )
    )

    override fun getDailyGoals(): Flow<List<DailyGoal>> = goals

    override suspend fun toggleGoalCompletion(goalId: Int) {
        goals.update { list ->
            list.map { if (it.id == goalId) it.copy(isCompleted = !it.isCompleted) else it }
        }
    }

    override suspend fun addDailyGoal(time: String, task: String) {
        goals.update { it + DailyGoal(it.size + 10, time, task, false) }
    }

    override fun getProgressStats(): Flow<ProgressStats> = flowOf()
    override fun getArticles(): Flow<List<ArticleItem>> = flowOf(emptyList())
    override suspend fun toggleArticleLike(articleId: String) {}
    override fun getUserProfile(): Flow<UserProfile> = flowOf()
    override suspend fun updateUserProfile(fullName: String, role: String, aboutMe: String, weightKg: Int, heightCm: Float) {}
    override fun getFoodAnalyticsList(): Flow<List<FoodItem>> = flowOf(emptyList())
}
