package com.dev.gymnestic.domain.usecase

import com.dev.gymnestic.domain.model.DailyGoal
import com.dev.gymnestic.domain.model.ProgressStats
import com.dev.gymnestic.domain.repository.GymnesticRepository
import kotlinx.coroutines.flow.Flow

class GetDailyGoalsUseCase(
    private val repository: GymnesticRepository
) {
    operator fun invoke(): Flow<List<DailyGoal>> = repository.getDailyGoals()
}

class ToggleGoalUseCase(
    private val repository: GymnesticRepository
) {
    suspend operator fun invoke(goalId: Int) = repository.toggleGoalCompletion(goalId)
}

class GetProgressStatsUseCase(
    private val repository: GymnesticRepository
) {
    operator fun invoke(): Flow<ProgressStats> = repository.getProgressStats()
}

class AddDailyGoalUseCase(
    private val repository: GymnesticRepository
) {
    suspend operator fun invoke(time: String, task: String) {
        if (time.isNotBlank() && task.isNotBlank()) {
            repository.addDailyGoal(time.trim(), task.trim())
        }
    }
}

