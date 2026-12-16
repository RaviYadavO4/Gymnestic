package com.dev.gymnestic.data.repository

import com.dev.gymnestic.R
import com.dev.gymnestic.domain.model.OnboardingPage
import com.dev.gymnestic.domain.repository.OnboardingRepository

class OnboardingRepositoryImpl : OnboardingRepository {
    override fun getOnboardingPages(): List<OnboardingPage> = listOf(
        OnboardingPage(
            pageIndex = 0,
            title = "Get Stronger for\nPreparation",
            subtitle = "Be an inspiration",
            imageRes = R.drawable.img_onboarding_1,
            buttonText = "Next",
            isPrimaryButton = false,
            showBackArrow = false
        ),
        OnboardingPage(
            pageIndex = 1,
            title = "Build Your Mind\nand Body",
            subtitle = "Be an inspiration",
            imageRes = R.drawable.img_onboarding_2,
            buttonText = "Next",
            isPrimaryButton = false,
            showBackArrow = true
        ),
        OnboardingPage(
            pageIndex = 2,
            title = "Running to Your\nDream",
            subtitle = "Be an inspiration",
            imageRes = R.drawable.img_onboarding_3,
            buttonText = "Get Started",
            isPrimaryButton = true,
            showBackArrow = true
        )
    )
}
