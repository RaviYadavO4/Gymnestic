package com.dev.gymnestic.ui.screens.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dev.gymnestic.domain.model.HomeDashboard
import com.dev.gymnestic.domain.usecase.GetHomeDashboardUseCase
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn

class HomeViewModel(
    getHomeDashboardUseCase: GetHomeDashboardUseCase
) : ViewModel() {

    val uiState: StateFlow<HomeDashboard?> = getHomeDashboardUseCase()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = null
        )
}
