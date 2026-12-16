package com.dev.gymnestic

import com.dev.gymnestic.data.repository.AuthRepositoryImpl
import com.dev.gymnestic.data.repository.GymnesticRepositoryImpl
import com.dev.gymnestic.di.appModules
import com.dev.gymnestic.domain.model.AuthResult
import com.dev.gymnestic.domain.usecase.GetHomeDashboardUseCase
import com.dev.gymnestic.domain.usecase.LoginUseCase
import com.dev.gymnestic.domain.usecase.ToggleGoalUseCase
import kotlinx.coroutines.flow.first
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
        // Verifies all Koin DI bindings compile and resolve cleanly
        appModules.verifyAll()
    }

    @Test
    fun loginUseCase_withValidCredentials_returnsSuccess() = runTest {
        val loginUseCase = LoginUseCase(AuthRepositoryImpl())
        val result = loginUseCase("Roberto", "123456")
        assertTrue(result is AuthResult.Success)
    }

    @Test
    fun loginUseCase_withBlankUsername_returnsError() = runTest {
        val loginUseCase = LoginUseCase(AuthRepositoryImpl())
        val result = loginUseCase("", "123456")
        assertTrue(result is AuthResult.Error)
    }

    @Test
    fun homeDashboardUseCase_returnsExpectedUserAndPrograms() = runTest {
        val useCase = GetHomeDashboardUseCase(GymnesticRepositoryImpl())
        val dashboard = useCase().first()
        assertEquals("Roberto", dashboard.userName)
        assertEquals(3, dashboard.programs.size)
    }

    @Test
    fun toggleGoalUseCase_updatesCompletionStatus() = runTest {
        val repo = GymnesticRepositoryImpl()
        val toggleUseCase = ToggleGoalUseCase(repo)
        val initialGoal = repo.getDailyGoals().first().first { it.id == 4 }
        assertEquals(false, initialGoal.isCompleted)

        toggleUseCase(4)
        val updatedGoal = repo.getDailyGoals().first().first { it.id == 4 }
        assertEquals(true, updatedGoal.isCompleted)
    }
}
