package com.dev.gymnestic.ui.screens.wellness

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dev.gymnestic.domain.model.FoodItem
import com.dev.gymnestic.domain.usecase.GetFoodAnalyticsUseCase
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

data class WellnessUiState(
    val foodItems: List<FoodItem> = emptyList(),
    val selectedFoodIndex: Int = 0,
    val isPlaying: Boolean = true,
    val elapsedSeconds: Int = 182, // 03:02
    val totalSeconds: Int = 354,   // 05:54
    val searchDestination: String = "",
    val selectedMetricTab: Int = 0 // 0 = 120 bpm, 1 = 700 step
)

class WellnessViewModel(
    getFoodAnalyticsUseCase: GetFoodAnalyticsUseCase
) : ViewModel() {

    private val _selectedFoodIndex = MutableStateFlow(0)
    private val _isPlaying = MutableStateFlow(true)
    private val _elapsedSeconds = MutableStateFlow(182)
    private val _searchDestination = MutableStateFlow("")
    private val _selectedMetricTab = MutableStateFlow(0)

    val uiState: StateFlow<WellnessUiState> = combine(
        getFoodAnalyticsUseCase(),
        _selectedFoodIndex,
        _isPlaying,
        _elapsedSeconds,
        _selectedMetricTab
    ) { foods, foodIdx, playing, elapsed, metricTab ->
        WellnessUiState(
            foodItems = foods,
            selectedFoodIndex = foodIdx,
            isPlaying = playing,
            elapsedSeconds = elapsed,
            searchDestination = _searchDestination.value,
            selectedMetricTab = metricTab
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = WellnessUiState()
    )

    init {
        viewModelScope.launch {
            while (true) {
                delay(1000L)
                if (_isPlaying.value && _elapsedSeconds.value < 354) {
                    _elapsedSeconds.update { it + 1 }
                }
            }
        }
    }

    fun selectFood(index: Int) {
        _selectedFoodIndex.value = index
    }

    fun compareNextFood() {
        val size = uiState.value.foodItems.size
        if (size > 0) {
            _selectedFoodIndex.update { (it + 1) % size }
        }
    }

    fun togglePlayPause() {
        _isPlaying.update { !it }
    }

    fun seekTo(fraction: Float) {
        _elapsedSeconds.value = (fraction * 354).toInt().coerceIn(0, 354)
    }

    fun skipForward() {
        _elapsedSeconds.update { (it + 15).coerceAtMost(354) }
    }

    fun skipBackward() {
        _elapsedSeconds.update { (it - 15).coerceAtLeast(0) }
    }

    fun selectMetricTab(index: Int) {
        _selectedMetricTab.value = index
    }
}
