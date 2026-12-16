package com.dev.gymnestic.domain.repository

import com.dev.gymnestic.data.model.HomeDashboardData
import com.dev.gymnestic.data.model.OnboardingPage

interface GymRepository {
    fun getOnboardingPages(): List<OnboardingPage>
    fun getHomeDashboardData(): HomeDashboardData
}


