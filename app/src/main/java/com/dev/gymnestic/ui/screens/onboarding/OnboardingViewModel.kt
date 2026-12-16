package com.dev.gymnestic.ui.screens.onboarding

import androidx.lifecycle.ViewModel
import com.dev.gymnestic.domain.model.OnboardingPage
import com.dev.gymnestic.domain.usecase.GetOnboardingPagesUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class OnboardingViewModel(
    getOnboardingPagesUseCase: GetOnboardingPagesUseCase
) : ViewModel() {

    private val _pages = MutableStateFlow(getOnboardingPagesUseCase())
    val pages: StateFlow<List<OnboardingPage>> = _pages.asStateFlow()
}
