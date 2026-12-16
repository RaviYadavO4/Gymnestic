package com.dev.gymnestic.domain.usecase

import com.dev.gymnestic.domain.model.OnboardingPage
import com.dev.gymnestic.domain.repository.OnboardingRepository

class GetOnboardingPagesUseCase(
    private val repository: OnboardingRepository
) {
    operator fun invoke(): List<OnboardingPage> = repository.getOnboardingPages()
}
