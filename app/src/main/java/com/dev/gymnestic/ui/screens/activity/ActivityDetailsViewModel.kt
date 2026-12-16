package com.dev.gymnestic.ui.screens.activity

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dev.gymnestic.domain.model.DailyGoal
import com.dev.gymnestic.domain.model.Gender
import com.dev.gymnestic.domain.usecase.AddDailyGoalUseCase
import com.dev.gymnestic.domain.usecase.GetDailyGoalsUseCase
import com.dev.gymnestic.domain.usecase.ToggleGoalUseCase
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

data class ActivityDetailsUiState(
    val programTitle: String = "Build your Body",
    val subtitle: String = "Biceps and Triceps Training",
    val selectedGender: Gender = Gender.MALE,
    val goals: List<DailyGoal> = emptyList(),
    val timerSeconds: Int = 30,
    val isTimerRunning: Boolean = false,
    val isAddDialogVisible: Boolean = false
)

class ActivityDetailsViewModel(
    getDailyGoalsUseCase: GetDailyGoalsUseCase,
    private val toggleGoalUseCase: ToggleGoalUseCase,
    private val addDailyGoalUseCase: AddDailyGoalUseCase
) : ViewModel() {

    private val _programTitle = MutableStateFlow("Build your Body")
    private val _selectedGender = MutableStateFlow(Gender.MALE)
    private val _timerSeconds = MutableStateFlow(30)
    private val _isTimerRunning = MutableStateFlow(false)
    private val _isAddDialogVisible = MutableStateFlow(false)

    private var timerJob: Job? = null

    val uiState: StateFlow<ActivityDetailsUiState> = combine(
        _programTitle,
        _selectedGender,
        getDailyGoalsUseCase(),
        _timerSeconds,
        _isTimerRunning,
        _isAddDialogVisible
    ) { values ->
        @Suppress("UNCHECKED_CAST")
        ActivityDetailsUiState(
            programTitle = values[0] as String,
            selectedGender = values[1] as Gender,
            goals = values[2] as List<DailyGoal>,
            timerSeconds = values[3] as Int,
            isTimerRunning = values[4] as Boolean,
            isAddDialogVisible = values[5] as Boolean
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
        viewModelScope.launch { toggleGoalUseCase(goalId) }
    }

    fun showAddDialog(show: Boolean) {
        _isAddDialogVisible.value = show
    }

    fun addNewGoal(time: String, task: String) {
        viewModelScope.launch {
            addDailyGoalUseCase(time, task)
            _isAddDialogVisible.value = false
        }
    }

    fun toggleTimer() {
        if (_isTimerRunning.value) {
            timerJob?.cancel()
            _isTimerRunning.value = false
        } else {
            if (_timerSeconds.value == 0) _timerSeconds.value = 30
            _isTimerRunning.value = true
            timerJob = viewModelScope.launch {
                while (_timerSeconds.value > 0 && _isTimerRunning.value) {
                    delay(1000L)
                    _timerSeconds.update { (it - 1).coerceAtLeast(0) }
                }
                _isTimerRunning.value = false
            }
        }
    }

    fun resetTimer() {
        timerJob?.cancel()
        _isTimerRunning.value = false
        _timerSeconds.value = 30
    }
}
