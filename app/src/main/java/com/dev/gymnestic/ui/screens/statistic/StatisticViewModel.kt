package com.dev.gymnestic.ui.screens.statistic

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dev.gymnestic.domain.model.ProgressStats
import com.dev.gymnestic.domain.usecase.GetProgressStatsUseCase
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn

class StatisticViewModel(
    getProgressStatsUseCase: GetProgressStatsUseCase
) : ViewModel() {

    val uiState: StateFlow<ProgressStats?> = getProgressStatsUseCase()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = null
        )
}
