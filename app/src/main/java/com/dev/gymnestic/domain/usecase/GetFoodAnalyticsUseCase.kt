package com.dev.gymnestic.domain.usecase

import com.dev.gymnestic.domain.model.FoodItem
import com.dev.gymnestic.domain.repository.GymnesticRepository
import kotlinx.coroutines.flow.Flow

class GetFoodAnalyticsUseCase(
    private val repository: GymnesticRepository
) {
    operator fun invoke(): Flow<List<FoodItem>> = repository.getFoodAnalyticsList()
}
