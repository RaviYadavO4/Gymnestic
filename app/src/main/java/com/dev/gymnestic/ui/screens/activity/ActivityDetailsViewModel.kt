package com.dev.gymnestic.ui.screens.activity

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dev.gymnestic.domain.model.DailyGoal
import com.dev.gymnestic.domain.model.Gender
import com.dev.gymnestic.domain.usecase.GetDailyGoalsUseCase
import com.dev.gymnestic.domain.usecase.ToggleGoalUseCase
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

data class ActivityDetailsUiState(
    val programTitle: String = "Build your Body",
    val subtitle: String = "Biceps and Triceps Training",
    val selectedGender: Gender = Gender.MALE,
    val goals: List<DailyGoal> = emptyList()
)

class ActivityDetailsViewModel(
    getDailyGoalsUseCase: GetDailyGoalsUseCase,
    private val toggleGoalUseCase: ToggleGoalUseCase
) : ViewModel() {

    private val _programTitle = MutableStateFlow("Build your Body")
    private val _selectedGender = MutableStateFlow(Gender.MALE)

    val uiState: StateFlow<ActivityDetailsUiState> = combine(
        _programTitle,
        _selectedGender,
        getDailyGoalsUseCase()
    ) { title, gender, goals ->
        ActivityDetailsUiState(
            programTitle = title,
            selectedGender = gender,
            goals = goals
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = ActivityDetailsUiState()
    )

    fun setProgramTitle(title: String) {
        if (title.isNotBlank()) _programTitle.value = title
    }

    fun selectGender(gender: Gender) {
        _selectedGender.value = gender
    }

    fun toggleGoal(goalId: Int) {
        viewModelScope.launch {
            toggleGoalUseCase(goalId)
        }
    }
}
