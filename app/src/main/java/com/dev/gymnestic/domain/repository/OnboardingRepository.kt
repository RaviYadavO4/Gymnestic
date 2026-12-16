package com.dev.gymnestic.domain.repository

import com.dev.gymnestic.domain.model.OnboardingPage

interface OnboardingRepository {
    fun getOnboardingPages(): List<OnboardingPage>
}
