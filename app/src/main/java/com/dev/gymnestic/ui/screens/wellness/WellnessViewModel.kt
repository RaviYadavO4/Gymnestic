package com.dev.gymnestic.ui.screens.wellness

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dev.gymnestic.data.sensor.StepSensorManager
import com.dev.gymnestic.domain.model.FoodItem
import com.dev.gymnestic.domain.usecase.GetFoodAnalyticsUseCase
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

data class WellnessUiState(
    val foodItems: List<FoodItem> = emptyList(),
    val selectedFoodIndex: Int = 0,
    val isPlaying: Boolean = true,
    val elapsedSeconds: Int = 182,
    val totalSeconds: Int = 354,
    val searchDestination: String = "",
    val selectedMetricTab: Int = 0, // 0 = bpm, 1 = steps
    val isRunningActive: Boolean = false,
    val liveSteps: Int = 700,
    val liveBpm: Int = 120,
    val distanceKm: Float = 0.54f
)

class WellnessViewModel(
    getFoodAnalyticsUseCase: GetFoodAnalyticsUseCase,
    private val stepSensorManager: StepSensorManager
) : ViewModel() {

    private val _selectedFoodIndex = MutableStateFlow(0)
    private val _isPlaying = MutableStateFlow(true)
    private val _elapsedSeconds = MutableStateFlow(182)
    private val _selectedMetricTab = MutableStateFlow(0)
    private val _isRunningActive = MutableStateFlow(false)
    private val _liveSteps = MutableStateFlow(700)

    private var sensorJob: Job? = null

    val uiState: StateFlow<WellnessUiState> = combine(
        getFoodAnalyticsUseCase(),
        _selectedFoodIndex,
        _isPlaying,
        _elapsedSeconds,
        _selectedMetricTab,
        _isRunningActive,
        _liveSteps
    ) { values ->
        @Suppress("UNCHECKED_CAST")
        val foods = values[0] as List<FoodItem>
        val foodIdx = values[1] as Int
        val playing = values[2] as Boolean
        val elapsed = values[3] as Int
        val metricTab = values[4] as Int
        val running = values[5] as Boolean
        val steps = values[6] as Int

        val calculatedBpm = if (running) (120 + (steps % 18)).coerceAtMost(155) else 120
        val calculatedKm = ((steps * 0.00078f) * 100f).roundToInt() / 100f

        WellnessUiState(
            foodItems = foods,
            selectedFoodIndex = foodIdx,
            isPlaying = playing,
            elapsedSeconds = elapsed,
            selectedMetricTab = metricTab,
            isRunningActive = running,
            liveSteps = steps,
            liveBpm = calculatedBpm,
            distanceKm = calculatedKm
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

    fun toggleRunningSession() {
        val nextState = !_isRunningActive.value
        _isRunningActive.value = nextState
        sensorJob?.cancel()

        if (nextState) {
            val baseSteps = _liveSteps.value
            sensorJob = viewModelScope.launch {
                stepSensorManager.observeSessionSteps(true).collect { deltaSteps ->
                    _liveSteps.value = baseSteps + deltaSteps
                }
            }
        }
    }

    fun selectFood(index: Int) { _selectedFoodIndex.value = index }

    fun compareNextFood() {
        val size = uiState.value.foodItems.size
        if (size > 0) _selectedFoodIndex.update { (it + 1) % size }
    }

    fun togglePlayPause() { _isPlaying.update { !it } }
    fun seekTo(fraction: Float) { _elapsedSeconds.value = (fraction * 354).toInt().coerceIn(0, 354) }
    fun skipForward() { _elapsedSeconds.update { (it + 15).coerceAtMost(354) } }
    fun skipBackward() { _elapsedSeconds.update { (it - 15).coerceAtLeast(0) } }
    fun selectMetricTab(index: Int) { _selectedMetricTab.value = index }
}
