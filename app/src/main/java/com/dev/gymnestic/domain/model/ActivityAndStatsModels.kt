package com.dev.gymnestic.domain.model

enum class Gender { MALE, FEMALE }

data class DailyGoal(
    val id: Int,
    val time: String,
    val task: String,
    val isCompleted: Boolean
)

data class DailyBarStat(
    val day: String,
    val value: Float, // 0f to 1f
    val labelValue: Int? = null,
    val isHighlighted: Boolean = false
)

data class ProgressStats(
    val percentage: Int,
    val completedActivities: Int,
    val totalActivities: Int,
    val totalCalories: Int,
    val distanceDone: Int,
    val distanceGoal: Int,
    val distanceCalories: Int,
    val sleepHours: Int,
    val sleepGoal: Int,
    val sleepCalories: Int,
    val weeklyBars: List<DailyBarStat>
)
