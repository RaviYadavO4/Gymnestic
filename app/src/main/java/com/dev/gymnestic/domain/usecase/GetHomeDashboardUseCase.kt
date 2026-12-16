package com.dev.gymnestic.domain.usecase

import com.dev.gymnestic.domain.model.HomeDashboard
import com.dev.gymnestic.domain.repository.GymnesticRepository
import kotlinx.coroutines.flow.Flow

class GetHomeDashboardUseCase(
    private val repository: GymnesticRepository
) {
    operator fun invoke(): Flow<HomeDashboard> = repository.getHomeDashboard()
}
