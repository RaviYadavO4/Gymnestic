package com.dev.gymnestic.domain.model

data class OnboardingPage(
    val pageIndex: Int,
    val title: String,
    val subtitle: String,
    val imageRes: Int,
    val buttonText: String,
    val isPrimaryButton: Boolean,
    val showBackArrow: Boolean
)
